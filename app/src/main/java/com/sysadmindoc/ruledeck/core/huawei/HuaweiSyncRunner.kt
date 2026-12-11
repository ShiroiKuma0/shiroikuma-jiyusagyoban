package com.sysadmindoc.ruledeck.core.huawei

import com.opentasker.core.huawei.GnssRebuildSchedule
import android.content.Context
import com.sysadmindoc.ruledeck.core.storage.AppDatabase
import com.sysadmindoc.ruledeck.core.storage.HuaweiBeatEntity
import com.sysadmindoc.ruledeck.core.storage.HuaweiEcgEntity
import com.sysadmindoc.ruledeck.core.storage.HuaweiSampleEntity
import com.sysadmindoc.ruledeck.core.storage.HuaweiSleepEntity
import com.sysadmindoc.ruledeck.core.storage.HuaweiSyncEntity
import com.sysadmindoc.ruledeck.ui.charts.Loc
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.TimeZone
import kotlin.random.Random

/**
 * Driving a whole Huawei sync: connect, handshake, walk the windows, write, disconnect.
 *
 * This file — and not [HuaweiSyncEngine] — is where `Context`, Room and the radio live. The split is
 * deliberate: `HuaweiSyncEngine` holds the record-to-sample conversion, which is the layer that can
 * silently corrupt data, and it stays pure so it can be unit-tested. Folding orchestration into it
 * would produce the shape `BandSyncEngine` has, where the tested logic and the untestable plumbing
 * share one file. `HuaweiSafetyGuardTest` enforces the split.
 *
 * **Every exit path writes the `huawei_syncs` row.** Success, failure, timeout, exception. A row
 * left with `finishedAt = 0` is indistinguishable from a sync still in flight, and the Hume band
 * already taught this lesson expensively: rows were banked and then thrown away, and syncs 28 and 41
 * were lost with nothing on record to say so.
 *
 * **The link is never held.** A standing Bluetooth session on this phone once drained 1322 mAh in a
 * day, and the band is single-connection: while we hold it, nothing else can reach it.
 */
object HuaweiSyncRunner {

    /** Process-wide. A second request is refused outright rather than queued — see [Outcome.Skipped]. */
    private val running = Mutex()

    /** App-scoped, so a sync started from the window survives that window closing. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    data class Request(
        val address: String,
        /** Epoch-second windows, newest first, from [HuaweiSyncArgs.resolve]. */
        val windows: List<LongRange>,
        val timeoutSec: Int,
        val maxRecords: Int = 4096,
        /** "window" · "action" · "pair" — recorded so a surprising row can be traced to its caller. */
        val source: String,
    )

    sealed interface Outcome {
        data class Ok(val syncId: Long, val summary: String, val warning: String?) : Outcome
        data class Skipped(val reason: String) : Outcome
        data class Failed(val reason: String) : Outcome
    }

    /**
     * Serve for at least this long after configuring: the reference run's watch face appeared about
     * ten seconds after the configuration set finished, so leaving earlier risks cutting the setup
     * short even if the band happens to pause.
     */
    /**
     * How far back to ask for sleep, regardless of how little the sample sync is fetching.
     *
     * Three days rather than one so a couple of missed syncs still recover the nights in between,
     * and it is cheap: the band answers with one file per night, not per minute.
     */
    private const val SLEEP_LOOKBACK_SEC = 3L * 86_400

    private const val SERVE_MIN_MS = 20_000L

    /**
     * Treat this much silence as "the band is done with us". The longest gap between messages in
     * the reference run was 9 s, so this clears it without waiting out chatter that is no longer
     * part of setting up.
     */
    private const val SERVE_QUIET_MS = 12_000L

    /** 16 lowercase hex characters, minted once and then reused so the band keeps recognising us. */
    private fun mintAuthId(): String =
        (1..16).map { "0123456789abcdef"[Random.nextInt(16)] }.joinToString("")

    /**
     * Open a session, hand it to [block], and always close it.
     *
     * For diagnostics that need to ask the band things no ordinary sync asks. It takes the same
     * process-wide lock as a sync — the band is single-connection, and a probe racing a scheduled
     * sync would produce garbage in both.
     */
    suspend fun <T> withSession(
        context: Context,
        address: String,
        timeoutMs: Long = SESSION_TIMEOUT_MS,
        /** The opening steps as they happen — `connecting`, `handshake`, `device` — for a caller that shows them. */
        onPhase: (String) -> Unit = {},
        block: suspend (HuaweiSession, HuaweiClient) -> T,
    ): Result<T> {
        val client = HuaweiRfcommClient(context)
        // The lock, the watchdog, the close and the unlock all live in HuaweiSessionGuard — pure
        // Kotlin, so the promises they make can actually be tested against a transport that
        // misbehaves. They were made here, untested, and two of them did not hold.
        return HuaweiSessionGuard.guard(running, client, timeoutMs, scope) {
            // INSIDE the guard, which it used to not be. `connect()` blocks uninterruptibly, so a
            // band that is switched off or already speaking to somebody else parked the session
            // before any watchdog covering the session had been armed.
            onPhase("connecting")
            client.open(address)?.let { throw HuaweiSaidException(it) }
            val session = HuaweiSession(client)
            val api = HuaweiClient(session, HuaweiSettings.accountId(context))
            onPhase("handshake")
            val link = api.linkParams()
            api.deviceStatus()
            val authId = HuaweiSettings.authIdSelf(context, address)
                ?: throw HuaweiSaidException(HuaweiSay.notBound)
            api.securityNegotiation(link.deviceSupportType, authId, android.os.Build.MODEL)
            val token = HuaweiSettings.authToken(context, address)
                ?: throw HuaweiSaidException(HuaweiSay.noToken)
            api.authenticate(authId, token, Random.nextLong(1L, Long.MAX_VALUE))
            // The six Huawei Health sends on EVERY reconnect, without which the band never speaks.
            //
            // Until 2026-08-25 this went straight from authenticate to the work, and in that state
            // the band answers everything we ask and volunteers NOTHING — no weather pull, no
            // satellite request, no RR stream. Every listening window we ran was silent, through a
            // link proven alive each 30 s, while 白い熊 pressed buttons on the band for nothing.
            //
            // Health follows the same handshake with these six and the band's first unsolicited
            // frame lands 104 ms later. Sending them here turned 90 s of silence into 30 frames:
            // 0x0F/0x04 (send me weather) immediately, DataSync, a battery event, and 0x19/0x03 RR
            // intervals every five seconds. That is the band behaving as it does for Health.
            //
            // All six are reads or declarations Health issues on every ordinary connect; none
            // writes a setting, a clock, a language or any wizard state. They cost ~200 ms.
            onPhase("device")
            runCatching { api.announceCompanion() }
                .onSuccess { HuaweiSettings.saveCapabilities(context, it, address) }
            block(session, api)
        }
    }

    /**
     * How long any single session may run before the socket is closed under it.
     *
     * Generous, because a watch face is a megabyte over Bluetooth — but finite, because the failure
     * it guards against is a permanently held lock, which looks like a broken band.
     */
    private const val SESSION_TIMEOUT_MS = 420_000L

    /**
     * Set the language shown ON THE BAND.
     *
     * The band has no language menu of its own — the companion owns the setting — so this command
     * is the only way to change it short of a factory reset, and even that only holds until some
     * companion pushes a locale over it.
     *
     * Stored on success so every later pair re-asserts it. Stored ONLY on success: recording a
     * language the band refused would make the app claim a state the wrist disagrees with, and
     * would keep re-asserting the refusal forever.
     */
    suspend fun setBandLocale(
        context: Context,
        address: String,
        locale: String,
        imperial: Boolean,
    ): Result<Boolean> = withSession(context, address) { _, api ->
        // Through the announce, because a bare push is ACKed and ignored — see
        // [HuaweiClient.pushLocale]. Still stored on the ACK rather than on proof, because there
        // may be no proof to be had: what we store is "the language this phone asked for", and the
        // dialog is careful to present it as exactly that.
        api.pushLocale(HuaweiSettings.deviceName(context, address) ?: "HUAWEI Band", locale, imperial)
            .also { if (it) HuaweiSettings.setBandLocale(context, locale, address) }
    }

    /**
     * Fetch the RR-interval file and store its windows.
     *
     * **Everything the band recorded is stored, including windows Huawei Health would not display.**
     * Discarding at ingest is irreversible, and the count that decides publishability is stored
     * alongside — so the presentation layer can apply Health's threshold while the evidence for
     * revisiting it survives. Doing it the other way round would mean re-wearing the band to change
     * our minds.
     *
     * @return how many windows were written.
     */
    private suspend fun storeRri(
        db: AppDatabase,
        session: HuaweiSession,
        syncId: Long,
        fromSeconds: Long,
        toSeconds: Long,
    ): Int {
        val file = HuaweiFileClient(session).fetch(
            HuaweiFileClient.RRI_DATA, HuaweiFileClient.RRI_TYPE, fromSeconds, toSeconds,
        )
        if (file !is HuaweiFileClient.Result.Data) return 0
        val windows = HuaweiRri.parse(file.bytes)
        if (windows.isEmpty()) return 0
        val rows = windows.flatMap { w ->
            w.raw.map { (field, value) ->
                HuaweiSampleEntity(HuaweiRriKeys.metricFor(field), w.startSeconds, value, syncId)
            }
        }
        rows.chunked(500).forEach { db.huaweiSampleDao().upsert(it) }
        return windows.size
    }

    /**
     * Fetch the per-beat RR series and store its records, plus the statistics derived from them.
     *
     * ## Two things are written, on purpose
     *
     * The raw records go to `huawei_beats` — the evidence, kept because a better estimator arriving
     * later can be run over it and re-wearing the band for a month cannot. The derived statistics go
     * to `huawei_samples` as ordinary metrics, so every chart, query, detail screen and export
     * already reaches them without knowing this table exists.
     *
     * Records already stored are skipped before the blob is even encoded: every sync asks for an
     * overlapping window on purpose, and a night's worth of beats re-encoded each time would be the
     * most expensive thing in the sync for no new data. The statistics are recomputed for the fresh
     * records only, for the same reason.
     *
     * @return how many NEW records were written.
     */
    private suspend fun storeBeats(
        db: AppDatabase,
        session: HuaweiSession,
        syncId: Long,
        fromSeconds: Long,
        toSeconds: Long,
    ): Int {
        val file = HuaweiFileClient(session).fetch(
            HuaweiFileClient.SEQUENCE_DATA, HuaweiFileClient.SEQUENCE_TYPE,
            fromSeconds, toSeconds, id = HuaweiFileClient.BEAT_STREAM_ID,
        )
        if (file !is HuaweiFileClient.Result.Data) return 0
        val records = HuaweiBeats.parse(file.bytes).filter { it.beats.isNotEmpty() }
        if (records.isEmpty()) return 0

        val known = runCatching {
            db.huaweiBeatDao().startsIn(
                records.minOf { it.startSeconds }, records.maxOf { it.startSeconds },
            ).toSet()
        }.getOrDefault(emptySet())
        val fresh = records.filterNot { it.startSeconds in known }

        fresh.chunked(100).forEach { chunk ->
            db.huaweiBeatDao().upsert(
                chunk.map {
                    HuaweiBeatEntity(
                        startSeconds = it.startSeconds,
                        endSeconds = it.endSeconds,
                        beatCount = it.beats.size,
                        exact = it.exact,
                        intervals = HuaweiBeats.encode(it.beats),
                        syncId = syncId,
                    )
                },
            )
        }

        // The statistics are recomputed for EVERY record in the file, not just the new ones — a
        // re-served span costs arithmetic over records already in memory and cannot go stale.
        writeBeatStats(db, records.map { Triple(it.startSeconds, it.beats, it.exact) }, syncId)
        return fresh.size
    }

    /**
     * Write one batch of derived beat statistics, RETRACTING whatever stood at those instants first.
     *
     * The delete is the load-bearing half. `@Insert(REPLACE)` overwrites a value with a value, and
     * an estimator that has stopped being able to produce one writes nothing at all — so the old row
     * survives a repair that reports success. On 2026-09-12 that left the four most artefact-ridden
     * windows of 265 holding the four most absurd RMSSD figures in the series (535, 268, 256, 220 ms
     * against a corrected median of 35), because a window too damaged to compute is precisely a
     * window that used to compute to nonsense.
     */
    private suspend fun writeBeatStats(
        db: AppDatabase,
        records: List<Triple<Long, List<HuaweiBeats.Beat>, Boolean>>,
        syncId: Long,
    ) {
        records.chunked(200).forEach { chunk ->
            runCatching {
                db.huaweiSampleDao().deleteAt(HuaweiRriKeys.BEAT_METRICS, chunk.map { it.first })
            }
            val stats = chunk.flatMap { (start, beats, exact) ->
                beatStats(start, beats, syncId, exact)
            }
            stats.chunked(500).forEach { db.huaweiSampleDao().upsert(it) }
        }
    }

    /**
     * The derived series for one record: the HRV statistics, and the respiratory pair when the
     * record's own arithmetic agrees with its declared span.
     *
     * Two series, deliberately. The time-domain statistics take the artefact-corrected one; the
     * respiratory estimate takes the uncorrected one, because deleting an interval deletes the time
     * it occupied and slides every later beat earlier. See [HuaweiBeatMetrics].
     *
     * A record whose beats do not add up to its span contributes its HRV — computed from the
     * intervals alone, which do not care about the clock — but NOT a respiratory rate, which is a
     * frequency and therefore entirely a claim about time.
     */
    private fun beatStats(
        startSeconds: Long,
        beats: List<HuaweiBeats.Beat>,
        syncId: Long,
        exact: Boolean = true,
    ): List<HuaweiSampleEntity> {
        val usable = HuaweiBeatMetrics.usable(beats)
        val series = HuaweiBeatMetrics.timeSeries(beats)
        return buildList {
            fun put(metric: String, value: Double?) {
                value?.let { add(HuaweiSampleEntity(metric, startSeconds, it, syncId)) }
            }
            put(HuaweiRriKeys.BEAT_SDNN, HuaweiBeatMetrics.sdnn(usable))
            put(HuaweiRriKeys.BEAT_RMSSD, HuaweiBeatMetrics.rmssd(usable))
            put(HuaweiRriKeys.BEAT_PNN50, HuaweiBeatMetrics.pnn50(usable))
            put(HuaweiRriKeys.BEAT_COUNT, usable.size.toDouble())
            if (exact) {
                val peak = HuaweiBeatMetrics.hfPeak(series)
                put(HuaweiRriKeys.BEAT_RESP_BPM, peak?.breathsPerMinute)
                put(HuaweiRriKeys.BEAT_RSA_MS, peak?.amplitudeMs)
            }
        }
    }

    /**
     * Recompute every stored record's statistics when the estimator has changed under them.
     *
     * **This is the repair path, and it exists because "it will heal on the next sync" is false.**
     * The band answers a repeat request for a file it has already served with `0x00023281` rather
     * than with bytes, so a record that arrived under a wrong estimator would keep its wrong figures
     * for as long as the database lived. On 2026-09-12 that was 265 records carrying an RMSSD whose
     * median was 133 ms — four to six times any resting figure the band itself publishes.
     *
     * The stored blobs are the only copy of the evidence, which is the whole reason they are stored:
     * a better estimator can be run over them, and re-wearing the band for three days cannot.
     *
     * Runs once per version bump — the version is recorded only on success, so an interrupted pass
     * is retried rather than silently skipped.
     *
     * **Deliberately NOT part of a sync.** It reads stored blobs and touches no Bluetooth, so making
     * it wait for a session would tie a pure-arithmetic repair to the band being in range, awake and
     * not holding a stale session slot — which is exactly what it did on 2026-09-12, when three
     * consecutive syncs degraded to `Broken pipe` and the repair never ran. It is called from the
     * dashboard instead, where the numbers it fixes are actually read.
     *
     * @return how many records were recomputed, or 0 when nothing was due.
     */
    suspend fun recomputeBeatStats(context: Context, db: AppDatabase): Int {
        if (HuaweiSettings.beatMetricsVersion(context) >= HuaweiBeatMetrics.VERSION) return 0
        val dao = db.huaweiBeatDao()
        val rows = runCatching { dao.window(0L, Long.MAX_VALUE / 2) }.getOrNull() ?: return 0
        if (rows.isEmpty()) {
            // Nothing to repair, but the version is still current from here on.
            HuaweiSettings.setBeatMetricsVersion(context, HuaweiBeatMetrics.VERSION)
            return 0
        }
        // Each row keeps the sync that actually produced its beats, rather than being re-attributed
        // to whatever triggered the repair. Grouped by that sync so the attribution survives.
        rows.groupBy { it.syncId }.forEach { (sid, group) ->
            writeBeatStats(
                db,
                group.map { Triple(it.startSeconds, HuaweiBeats.decode(it.intervals), it.exact) },
                sid,
            )
        }
        HuaweiSettings.setBeatMetricsVersion(context, HuaweiBeatMetrics.VERSION)
        return rows.size
    }


    /**
     * Fetch the night file and store its segments.
     *
     * Stored per SEGMENT, keyed by start time, so re-reading a night the band still holds overwrites
     * it rather than doubling it — which matters because every sync asks for an overlapping window
     * on purpose.
     *
     * @return how many segments were written; 0 when the band held no night for the window.
     */
    private suspend fun storeSleep(
        db: AppDatabase,
        session: HuaweiSession,
        syncId: Long,
        fromSeconds: Long,
        toSeconds: Long,
    ): Int {
        val file = HuaweiFileClient(session).fetch(
            HuaweiFileClient.SEQUENCE_DATA, HuaweiFileClient.SEQUENCE_TYPE,
            fromSeconds, toSeconds, id = HuaweiFileClient.SLEEP_STREAM_ID,
        )
        if (file !is HuaweiFileClient.Result.Data) return 0
        // EVERY night in the file, not the first. The file is append-only, so taking one session
        // pinned the app to the oldest night it had ever seen — see HuaweiSleep.parseAll.
        val nights = HuaweiSleep.parseAll(file.bytes)
        if (nights.isEmpty()) return 0
        nights.forEach { night ->
            db.huaweiSleepDao().upsert(
                night.segments.map {
                    HuaweiSleepEntity(
                        startSeconds = it.startSeconds,
                        durationSeconds = it.durationSeconds,
                        stage = it.stage.code,
                        sessionStart = night.startSeconds,
                        sessionEnd = night.endSeconds,
                        syncId = syncId,
                    )
                },
            )
        }
        return nights.sumOf { it.segments.size }
    }

    /**
     * The Watch D3's data dictionary: blood pressure, skin temperature, arterial stiffness, the
     * per-minute class 200003 and the daily summary, into `huawei_samples` as ordinary metrics.
     * Named fields get their names ([HuaweiDictionary.NAMED]); the rest are kept raw, never dropped.
     *
     * @return how many samples were written.
     */
    private suspend fun storeDictionary(
        context: Context,
        db: AppDatabase,
        session: HuaweiSession,
        syncId: Long,
        address: String,
        nowSeconds: Long,
    ): Loc {
        // From where the last fetch got to; the first time, as far back as sleep looks.
        val since = HuaweiSettings.dictionarySince(context, address)
            .takeIf { it > 0 } ?: ((nowSeconds - SLEEP_LOOKBACK_SEC) * 1000)
        // Health's account steps, which it repeats on every connection and our sync never sent
        // (0x1A/0x05 full form → 0x1A/0x0A country → 0x1A/0x01 account, in Health's order).
        val cfg = HuaweiCommands
        HuaweiSettings.accountId(context)?.let { id ->
            runCatching { session.request(cfg.SVC_ACCOUNT, cfg.ACC_EXTENDED_ACCOUNT, cfg.extendedAccountFull("CZ", "en-US", id), timeoutMs = 3_000) }
            runCatching { session.send(cfg.SVC_ACCOUNT, cfg.ACC_COUNTRY_CODE, cfg.countryCode("CZ", 0x07)) }
            runCatching { session.request(cfg.SVC_ACCOUNT, cfg.ACC_SEND_ACCOUNT, cfg.sendAccount(id), timeoutMs = 3_000) }
        }
        // Health's unprompted setup next; the watch answered none of our queries without it.
        HuaweiCommands.D3.companionHello(System.currentTimeMillis()).forEach { msg ->
            runCatching { session.send(HuaweiCommands.SVC_DATA_SYNC, HuaweiCommands.DATA_SYNC_CONFIG, msg) }
        }
        kotlinx.coroutines.delay(1_500)
        val fetch = HuaweiDictionary.fetch(session, HuaweiDictionary.CLASSES, since)
        val records = fetch.records
        val rows = records.flatMap { r ->
            r.fields.map { (field, value) ->
                HuaweiSampleEntity(HuaweiDictionary.metricFor(r.cls, field), r.epochMs / 1000, value, syncId)
            }
        }
        rows.chunked(500).forEach { db.huaweiSampleDao().upsert(it) }
        // Only moved forward by what actually arrived, so a sync that got nothing asks again.
        records.maxOfOrNull { it.epochMs }?.let { HuaweiSettings.markDictionary(context, it + 1000, address) }
        // The trace is for the day it fails again; a dictionary that answers needs no transcript.
        val heard = when {
            fetch.answered > 0 -> NO_LOC
            fetch.heard.isEmpty() -> HuaweiSay.dictionarySilent
            else -> HuaweiSay.dictionaryHeard.of(fetch.heard.joinToString(" "))
        }
        return HuaweiSay.dictionary.of(rows.size, records.size, fetch.answered, fetch.asked, heard)
    }

    /**
     * The Watch D3's ECG recordings. The file holds EVERY recording on the watch, so it is read whole
     * each time and only recordings not yet stored are written.
     *
     * @return how many NEW recordings were written.
     */
    private suspend fun storeEcg(db: AppDatabase, session: HuaweiSession, syncId: Long, toSeconds: Long): Int {
        val file = HuaweiFileClient(session).fetch(HuaweiEcg.FILE, HuaweiEcg.TYPE, 0L, toSeconds)
        if (file !is HuaweiFileClient.Result.Data) return 0
        val recordings = HuaweiEcg.parse(file.bytes)
        if (recordings.isEmpty()) return 0
        val known = runCatching { db.huaweiEcgDao().starts().toSet() }.getOrDefault(emptySet())
        val fresh = recordings.filterNot { it.startSeconds in known }
        if (fresh.isNotEmpty()) {
            db.huaweiEcgDao().upsert(
                fresh.map {
                    HuaweiEcgEntity(
                        startSeconds = it.startSeconds, endSeconds = it.endSeconds,
                        verdict = it.verdict, meanHr = it.meanHr, analysisVersion = it.analysisVersion,
                        sampleRate = HuaweiEcg.SAMPLE_RATE, sampleCount = it.sampleCount,
                        samples = it.samples, syncId = syncId,
                    )
                },
            )
            // The verdict and mean heart rate also go in as metrics, so the charts reach them.
            db.huaweiSampleDao().upsert(
                fresh.flatMap {
                    listOf(
                        HuaweiSampleEntity("ecg_verdict", it.startSeconds, it.verdict.toDouble(), syncId),
                        HuaweiSampleEntity("ecg_hr", it.startSeconds, it.meanHr.toDouble(), syncId),
                    )
                },
            )
        }
        return fresh.size
    }

    /**
     * Answer the watch's satellite asks on this connection, as Health does on every one.
     *
     * The watch asks by itself right after a companion connects, whenever its data is stale — the
     * broadcast file is good for hours, the forecast for days. The broadcast file is downloaded at
     * the moment of the ask, the forecast is the set 衛星 生成 last built, and the ionosphere ask is
     * declined as Health declines it. Nothing is announced: an ask nobody raised is left alone.
     *
     * @return a line for the sync summary, empty when the watch asked for nothing.
     */
    private suspend fun answerGnss(context: Context, session: HuaweiSession, address: String, waitMs: Long): Loc {
        var predictedUntil = 0L
        val notes = ArrayList<Loc>()
        val rounds = runCatching {
            HuaweiGnssServer.answer(session, address, waitMs, maxMs = GNSS_MAX_MS, supply = { want ->
                withContext(Dispatchers.IO) {
                    when (want) {
                        HuaweiGnssServer.Want.BROADCAST -> HuaweiGnssSupply.broadcast(context)
                        // Only a set built since the watch's last take: handing the same one over
                        // again would restart its 24-hour count from now.
                        HuaweiGnssServer.Want.PREDICTED ->
                            if (!GnssRebuildSchedule.hasUnservedSet(context)) {
                                notes += HuaweiSay.gnssForecastHeld
                                null
                            } else HuaweiGnssSupply.predicted(context)?.also { predictedUntil = it.untilMs }
                        HuaweiGnssServer.Want.OTHER -> null
                    }
                }?.also { notes += it.said }?.files
            })
        }.getOrElse { return plain(" · ") + HuaweiSay.satelliteFailed.of(it.said()) }
        if (rounds.isEmpty()) return NO_LOC
        HuaweiGnssSupply.record(context, rounds, predictedUntil) {}
        val taken = rounds.map { r ->
            val kind = when (r.want) {
                HuaweiGnssServer.Want.BROADCAST -> HuaweiSay.gnssBroadcast
                HuaweiGnssServer.Want.PREDICTED -> HuaweiSay.gnssForecast
                HuaweiGnssServer.Want.OTHER ->
                    r.source?.substringAfterLast('/')?.ifEmpty { null }?.let(::plain) ?: HuaweiSay.gnssOther
            }
            when {
                r.offered.isEmpty() -> HuaweiSay.gnssDeclined.of(kind)
                r.served.isEmpty() -> HuaweiSay.gnssNotTaken.of(kind) +
                    (if (r.note.isEmpty()) NO_LOC else plain(" (") + r.said + ")")
                else -> HuaweiSay.gnssTaken.of(kind, r.bytes / 1024)
            }
        }.joinLoc(", ")
        return plain(" · ") + HuaweiSay.satellite.of(taken) +
            (if (notes.isEmpty()) NO_LOC else plain(" — ") + notes.joinLoc(", "))
    }

    /** Whether [address] is a watch (the D3) rather than the Band — the dictionary and ECG exist only there. */
    private fun isWatch(context: Context, address: String): Boolean =
        HuaweiSettings.deviceName(context, address)?.contains("WATCH", ignoreCase = true) == true

    /**
     * Install a watch face.
     *
     * The name is what the band files it under and Health always uses `<assetId>_<version>`, so the
     * two identifiers are derived from the filename rather than asked for separately — a face called
     * `7185695173_2.1.1.bin` carries everything the band needs.
     */
    /** One recorded walk, with wherever its track was written. */
    data class Walk(
        val summary: HuaweiWorkout.Summary,
        val trackPoints: Int,
        val gpxPath: String?,
        val note: String? = null,
    )

    /**
     * List the band's recorded workouts and, for the outdoor ones, fetch and decode their tracks.
     *
     * One session for all of it: the band serves a single connection, and a walk is a list request,
     * a summary request and a file transfer per workout — three round trips each that would each
     * cost a fresh handshake if this were split up.
     *
     * A workout whose track will not decode still yields its summary. Losing a route is a shame;
     * losing the fact that 白い熊 walked five kilometres because its coordinates would not parse
     * would be worse, and it is the kind of failure that hides.
     */
    suspend fun fetchWorkouts(
        context: Context,
        address: String,
        fromSeconds: Long,
        toSeconds: Long,
        /** Where workouts are stored. Null runs the fetch without keeping anything — tests only. */
        dao: com.sysadmindoc.ruledeck.core.storage.HuaweiWorkoutDao?,
        /** The session's opening steps, then `listing`; see [withSession]. */
        onPhase: (String) -> Unit = {},
        /** Workouts fetched so far out of those listed — called with (0, n) once the list is in. */
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> },
    ): Result<List<Walk>> = withSession(context, address, onPhase = onPhase) { session, _ ->
        val cfg = HuaweiCommands
        onPhase("listing")
        val listReply = session.decrypt(
            session.request(cfg.SVC_WORKOUT, cfg.WORKOUT_LIST, cfg.workoutList(fromSeconds, toSeconds)),
        )
        val listed = HuaweiWorkout.parseList(listReply)
        onProgress(0, listed.size)
        listed.mapIndexed { index, entry ->
            // The summary's whole container, kept as it arrived. Thirty-one tags, twelve understood;
            // the parse below reads those twelve and the bytes stay for the other nineteen.
            val summaryReply = runCatching {
                session.decrypt(
                    session.request(cfg.SVC_WORKOUT, cfg.WORKOUT_TOTALS, cfg.workoutTotals(entry.number)),
                )
            }.getOrNull()
            val summaryRaw = summaryReply?.firstOrNull { it.tag == 0x81 }?.value
            val summary = summaryReply?.let { HuaweiWorkout.parseSummary(it) }
                ?: HuaweiWorkout.Summary(entry.number)

            // The heart rate, block by block. The band caps a block at 136 records, so a
            // forty-minute walk is four requests and asking only for the workout number would
            // return its first eleven minutes — which is why the index is not optional.
            val sampleRaw = ArrayList<ByteArray>(entry.sampleBlocks)
            val blocks = (0 until entry.sampleBlocks).mapNotNull { i ->
                runCatching {
                    val reply = session.decrypt(
                        session.request(cfg.SVC_WORKOUT, cfg.WORKOUT_SAMPLES, cfg.workoutSamples(entry.number, i)),
                    )
                    reply.firstOrNull { it.tag == 0x81 }?.value?.let { sampleRaw += it }
                    HuaweiWorkout.parseSamples(reply)
                }.getOrNull()
            }
            val splits = if (entry.paceBlocks > 0) {
                runCatching {
                    HuaweiWorkout.parsePace(
                        session.decrypt(
                            session.request(cfg.SVC_WORKOUT, cfg.WORKOUT_PACE, cfg.workoutPace(entry.number, 0)),
                        ),
                    )
                }.getOrDefault(emptyList())
            } else {
                emptyList()
            }

            // A workout with no track is still a workout. This used to return early with
            // "no track recorded" and write NOTHING, so every strength session the band had ever
            // recorded was fetched, summarised and thrown away (白い熊, 2026-09-03).
            val file = if (entry.hasTrack) {
                runCatching {
                    HuaweiFileClient(session).fetch(
                        cfg.gpsTrackName(entry.number), HuaweiFileClient.GPS_TYPE, 0, 0,
                    )
                }.getOrNull()
            } else {
                null
            }
            val trackRaw = (file as? HuaweiFileClient.Result.Data)?.bytes
            val track = trackRaw?.let { HuaweiGpsTrack.decode(it) }
            val why = when {
                !entry.hasTrack -> null                      // not a failure: this kind has no route
                trackRaw == null -> "the watch would not send the track"
                track == null -> "${trackRaw.size} B of track that did not decode"
                else -> null
            }

            // The raw bytes are what is stored; everything shown is decoded from them. No GPX is
            // written anywhere — it is a lossy rendering under two unproven constants, and cheap to
            // regenerate whenever something actually asks for a route.
            val start = summary.startSeconds ?: track?.startSeconds
            if (start != null && start > 0 && dao != null) {
                HuaweiWorkoutStore.put(
                    dao = dao,
                    summary = summary,
                    startSeconds = start,
                    sampleBlocks = sampleRaw,
                    splits = splits,
                    summaryRaw = summaryRaw,
                    trackRaw = trackRaw,
                    trackPoints = track?.points?.size ?: 0,
                    sampleCount = blocks.sumOf { it.heart.size },
                    intervalSeconds = blocks.firstOrNull()?.intervalSeconds ?: 0,
                )
            }
            onProgress(index + 1, listed.size)
            Walk(summary, track?.points?.size ?: 0, null, why)
        }
    }

    /**
     * Set the band's own clock.
     *
     * Every session already pushes the phone's time in `announceCompanion`, so this must be sent
     * AFTER that — which it is, being the body of the session rather than part of opening it. The
     * same fact makes it self-healing: the next connection to the band puts the real time back
     * whether or not anyone asks it to.
     */
    suspend fun setBandTime(
        context: Context,
        address: String,
        epochSeconds: Long,
    ): Result<String> = withSession(context, address) { session, _ ->
        val zone = java.util.TimeZone.getDefault()
        val offset = zone.getOffset(epochSeconds * 1000) / 60_000
        session.request(
            HuaweiCommands.SVC_DEVICE_CONFIG, HuaweiCommands.CMD_SET_TIME,
            HuaweiCommands.setTime(epochSeconds, offset / 60, offset % 60),
            timeoutMs = 6_000,
        )
        java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US)
            .format(java.util.Date(epochSeconds * 1000))
    }

    /** What the band is holding, and how much room is left. One short session. */
    suspend fun listWatchFaces(
        context: Context,
        address: String,
    ): Result<HuaweiUploadClient.FaceStore?> = withSession(context, address) { session, _ ->
        HuaweiUploadClient(session).listWatchFaces()
    }

    /**
     * Watch which face the band is showing, while 白い熊 cycles through them ON the band.
     *
     * ## Why a held session and not repeated calls
     *
     * [listWatchFaces] opens a session, asks once and closes. Doing that every two seconds would
     * spend the whole time connecting, and a band being reconnected to twice a minute is exactly
     * the standing-link problem in miniature. So this opens ONE session and asks inside it.
     *
     * ## Why this exists at all
     *
     * The band lists nine of 白い熊's faces as bare ten-digit ids, because Huawei Health installed
     * them and this library has no copy. When the band is full, the picker has to ask which one may
     * go — and answering that from a number alone risks deleting a stock face that cannot be put
     * back (白い熊, 2026-08-30: "I don't want to delete a stock one I like and end up without it").
     * The band already says which face is on screen, so the answer is to read it while he turns the
     * dial: each face announces its own id, and it can then be named.
     *
     * [onShowing] is called with the currently-showing face on every poll, or null when the band
     * reports none. It is called on every poll rather than only on change, so the caller can tell a
     * live watch from a stalled one.
     */
    suspend fun watchShowingFace(
        context: Context,
        address: String,
        pollMs: Long = 2_000,
        maxMs: Long = 10 * 60_000,
        shouldStop: () -> Boolean,
        onShowing: (HuaweiUploadClient.FaceStore?) -> Unit,
    ): Result<Unit> = withSession(context, address) { session, _ ->
        val client = HuaweiUploadClient(session)
        val deadline = System.currentTimeMillis() + maxMs
        while (!shouldStop() && System.currentTimeMillis() < deadline) {
            onShowing(client.listWatchFaces())
            // Sliced, so stopping is felt at once rather than at the end of a poll.
            var slept = 0L
            while (slept < pollMs && !shouldStop()) {
                kotlinx.coroutines.delay(100)
                slept += 100
            }
        }
    }

    /**
     * Remove one face from the band.
     *
     * Returns false rather than throwing when the band still lists the face afterwards — a delete
     * that did not happen is a normal answer here, not an error, and the caller shows the list.
     */
    suspend fun deleteWatchFace(
        context: Context,
        address: String,
        assetId: String,
        version: String,
    ): Result<Boolean> = withSession(context, address) { session, _ ->
        HuaweiUploadClient(session).deleteWatchFace(assetId, version)
    }

    /**
     * Bring a face the band already holds to the front, without sending it again.
     *
     * See `HuaweiUploadClient.activate`: the protocol has no select command, so this is the install
     * command sent for a face already present, and the return value is the band's own list agreeing
     * that the face is now the one on screen.
     */
    suspend fun activateWatchFace(
        context: Context,
        address: String,
        assetId: String,
        version: String,
    ): Result<Boolean> = withSession(context, address) { session, _ ->
        HuaweiUploadClient(session).activate(assetId, version)
    }

    /**
     * @param evict a face to remove first, as (assetId, version) — the band being full is answered
     *   by 白い熊 choosing what to give up, and the removal has to happen in the SAME session as the
     *   install that needs the slot. Two sessions would mean two connections and a window in which
     *   the band is one face lighter for no reason.
     */
    /**
     * Install a face, optionally giving one up to make room.
     *
     * ## The removal is its OWN session, and that is not tidiness
     *
     * Deleting and installing inside one connection does not work: the band accepts the delete,
     * reports the face gone and the slot free, and then refuses the install with **`wf/3
     * r=100007`** — measured on 2026-08-31 at eleven faces with the band's own figure saying
     * eighty-four free, and repeatedly. The same install into the same slot succeeds immediately
     * afterwards over a fresh connection. Whatever the band is doing, it does not consider the
     * removal to have taken effect until the session that performed it has ended.
     *
     * That refusal is indistinguishable from a genuinely full band — both are 100007 — which is
     * exactly why the evict-in-session bug survived: it always looked like the condition it was
     * written to work around.
     */
    suspend fun uploadWatchFace(
        context: Context,
        address: String,
        file: java.io.File,
        evict: Pair<String, String>? = null,
        /**
         * What travels as the face's store record (tag 8 of the announcement):
         *  * `store` — the signed sidecar `<name>.json`, as Health sends it. The only form the Band
         *    has ever been given, and the only one the Watch D3 is known to accept: the D3 checks
         *    the record's hash and device id and refuses anything else with 100014.
         *  * `none` — no tag 8 at all; `empty` — tag 8 present and empty;
         *  * `unsigned` — a record naming this file's own SHA-256, with no signature.
         * The last three exist to probe whether the D3 has a local path for unsigned faces.
         */
        record: String = "store",
        mode: Int = HuaweiCommands.WF_MODE_INSTALL,
        onProgress: (Int) -> Unit = {},
    ): Result<HuaweiUploadClient.Outcome> {
        val name = file.name.removeSuffix(".bin")
        val assetId = name.substringBefore('_')
        val version = name.substringAfter('_', "")
        if (version.isEmpty()) {
            return Result.failure(HuaweiSaidException(HuaweiSay.faceBadName.of(name)))
        }
        // The metadata sidecar is not optional for a store install: the band needs the face's
        // signed store record before it will take, or keep, the bytes.
        val meta = java.io.File(file.parentFile, "$name.json")
        if (record == "store" && !meta.isFile) {
            return Result.failure(
                HuaweiSaidException(HuaweiSay.faceNoRecord.of(meta.name)),
            )
        }
        val bytes = file.readBytes()
        val metaJson: String? = when (record) {
            "store" -> meta.readText()
            "none" -> null
            "empty" -> ""
            "unsigned" -> {
                val hash = java.security.MessageDigest.getInstance("SHA-256").digest(bytes)
                    .joinToString("") { "%02x".format(it) }
                """{"resultinfo":"success","result":{"content":{"hitopId":"$assetId","version":"$version",""" +
                    """"watchContentHash":"$hash","status":"0"}},"resultcode":"0"}"""
            }
            else -> return Result.failure(IllegalArgumentException("record must be store, none, empty or unsigned — not '$record'"))
        }

        if (evict != null) {
            // Refuse to go on if the removal did not take. Installing anyway would hit the same
            // full band, and 白い熊 would have given up a face for nothing.
            val removed = withSession(context, address) { session, _ ->
                HuaweiUploadClient(session).deleteWatchFace(evict.first, evict.second)
            }
            if (removed.getOrNull() != true) {
                return Result.success(
                    HuaweiUploadClient.Outcome(
                        ok = false, bytesSent = 0, blocks = 0,
                        message = HuaweiSay.faceStillThere.of(evict.first),
                        store = null,
                    ),
                )
            }
        }

        return withSession(context, address) { session, _ ->
            HuaweiUploadClient(session).installWatchFace(
                assetId = assetId,
                version = version,
                bytes = bytes,
                metaJson = metaJson,
                mode = mode,
                onProgress = onProgress,
            )
        }
    }

    /**
     * Push weather (and optionally a position) to the band.
     *
     * Both are sends rather than requests: the band displays what it was last told and answers
     * neither reliably, so this reports what it managed to send rather than pretending to a
     * confirmation the protocol does not offer.
     */
    suspend fun pushWeather(
        context: Context,
        address: String,
        place: String,
        temperatureC: Int,
        humidity: Int?,
        highC: Int?,
        lowC: Int?,
        latitude: Double?,
        longitude: Double?,
        uvIndex: Int? = null,
        windKmh: Int? = null,
        /**
         * The hourly series, first entry = the hour we are in.
         *
         * Timestamps are ignored and restamped by [HuaweiCommands.padHours], so a caller assembling
         * these from parallel arrays does not have to know the hour boundary.
         */
        hourlyPoints: List<HuaweiCommands.HourlyPoint> = emptyList(),
        /** Days, starting today. Empty falls back to the single high/low above. */
        dailyDays: List<HuaweiCommands.DailyPoint> = emptyList(),
        /** The first hourly entry's epoch, when the source knows its own alignment better than we do. */
        hourStartOverride: Long? = null,
        /** How many of [hourlyPoints] / [dailyDays] were real rather than carried across a gap. */
        realHourly: Int? = null,
        realDaily: Int? = null,
        rawPayload: ByteArray? = null,
        rawForecast: ByteArray? = null,
        enableFirst: Boolean = false,
        readBack: Boolean = false,
        preReads: Boolean = false,
    ): Result<String> = withSession(context, address) { session, _ ->
        val now = System.currentTimeMillis() / 1000
        if (latitude != null && longitude != null) {
            runCatching {
                session.send(
                    HuaweiCommands.SVC_LOCATION, HuaweiCommands.LOCATION_PUSH,
                    HuaweiCommands.location(now, latitude, longitude),
                )
            }
        }
        // The band's own answer decides this, not the fact that bytes left the phone.
        //
        // This used to send, poll for two seconds, throw away whatever came back and return a
        // summary built from the values it had just SENT — so "Praha 21°C · 39% · 12–23°C" was a
        // restatement of the input dressed as a confirmation, and 白い熊 read "Weather pushed" for
        // two days while the band's screen said "Refreshed: 2026-08-23" and showed no current
        // temperature at all. WEATHER_PUSH is not in FIRE_AND_FORGET: the band is expected to
        // answer, and the comment claiming its silence was normal was contradicted by that list.
        val sent = buildString {
            append("$place ${temperatureC}°C")
            humidity?.let { append(" · ${it}%") }
            if (highC != null && lowC != null) append(" · $lowC–$highC°C")
            if (latitude != null && longitude != null) append(" · position sent")
        }
        // The exact bytes Health sends, when we are replaying rather than composing.
        //
        // Our push differs from Health's captured one in five ways and the capture contains no
        // negative control, so it cannot say which of them costs the record. Composing a "corrected"
        // payload from five simultaneous guesses would repeat this morning's mistake. Replaying
        // Health's own 59 bytes verbatim tests the SHAPE alone; once that is known to land, the
        // fields can be substituted back one at a time.
        // Health's tag 12 is not "now": it is 07:00 local, and it equals daily[0]'s own timestamp
        // exactly, with the following days stepping 86400 s from it. Both are built from this one
        // value so they cannot drift apart.
        val zone = java.time.ZoneId.systemDefault()
        val dayMarker = java.time.LocalDate.now(zone).atStartOfDay(zone).plusHours(7).toEpochSecond()
        val payload = rawPayload ?: HuaweiCommands.weather(
            place, temperatureC, dayMarker, humidity, highC, lowC, uvIndex, windKmh,
        )
        // Health reads three things off the band BEFORE it pushes anything. We never have.
        //
        // Behind a flag, not on by default, because it is a hypothesis: on 2026-08-25 the forecast
        // was found never to have been applied — not once, not even when byte-identical to Health's
        // — while the push beside it always was. A flag lets one build test both orders from the
        // task instead of costing a second build to answer.
        val pre = StringBuilder()
        if (preReads) {
            for (cmd in HuaweiCommands.WEATHER_READS) {
                val r = runCatching {
                    val f = session.request(HuaweiCommands.SVC_WEATHER, cmd, HuaweiProtocol.tlv(1), timeoutMs = 4_000)
                    session.decrypt(f).joinToString(",") { "%d:%s".format(it.tag, HuaweiCrypto.upperHex(it.value)) }
                }.getOrElse { it::class.java.simpleName }
                pre.append(" 0x%02X=%s".format(cmd, r))
            }
        }
        if (enableFirst) {
            runCatching {
                session.send(HuaweiCommands.SVC_WEATHER, HuaweiCommands.WEATHER_DISABLE, HuaweiCommands.weatherEnable())
            }
        }
        val reply = runCatching {
            session.request(
                HuaweiCommands.SVC_WEATHER, HuaweiCommands.WEATHER_PUSH, payload,
            )
        }.getOrElse {
            throw IllegalStateException(
                "$sent — but the watch never answered the push (${it.message ?: it::class.java.simpleName}). " +
                    "Nothing here can say it landed, so this is not reported as sent.",
            )
        }
        // 0x0F/0x02, 0x06 and 0x0A are READS. The earlier sweep called them all "refuses an empty
        // payload" because it sent an empty PAYLOAD; the read form is tag 1 with a zero-length
        // VALUE, which is a different thing on the wire. If any of them reflects what the band is
        // actually holding, it is the oracle that stops this needing 白い熊's eyes on the wrist.
        val reads = StringBuilder()
        if (readBack) {
            for (cmd in listOf(0x02, 0x06, 0x0A)) {
                val r = runCatching {
                    val f = session.request(HuaweiCommands.SVC_WEATHER, cmd, HuaweiProtocol.tlv(1), timeoutMs = 4_000)
                    session.decrypt(f).joinToString(",") { "%d:%s".format(it.tag, HuaweiCrypto.upperHex(it.value)) }
                }.getOrElse { it::class.java.simpleName }
                reads.append(" 0x%02X=%s".format(cmd, r))
            }
        }
        // The forecast, and the little frame Health sends after it.
        //
        // Health sends 0x0F/0x08 within 6 ms of EVERY push — 1290 bytes, two slices, 24 hourly and
        // 15 daily entries — and then 0x0F/0x0B. We have never sent either. With the current-weather
        // push now proven not to land on its own, even byte-for-byte, an incomplete record is the
        // remaining structural difference: the band may simply not show a reading with no forecast
        // behind it.
        // The forecast is not optional: the band draws the current hour out of THIS, not out of the
        // push above. Without it the reading is discarded and the screen keeps whatever it had.
        //
        // We have one reading, so we send one hour and one day. Health sends 24 and 15; padding to
        // match would mean inventing weather. The hour is rounded DOWN to the hour boundary because
        // every entry Health sends sits exactly on one, and the band picks the entry nearest now.
        var realHours = 0
        var realDays = 0
        val builtForecast = rawForecast ?: run {
            val hourStart = hourStartOverride ?: (now / 3600) * 3600
            // Sunrise and sunset are ASTRONOMY, not weather: computed here from the position we
            // were given, by the same calculator the sun contexts use. Whether the band reads them
            // or works them out itself from the position frame is still unknown — the only test of
            // that rode in a forecast the band refused, so it proved nothing either way.
            val today = java.time.LocalDate.now(zone)
            fun sunAt(event: String): Long? {
                if (latitude == null || longitude == null) return null
                val minute = com.sysadmindoc.ruledeck.core.contexts.SunEventCalculator
                    .eventMinuteOfDay(today, latitude, longitude, event, zone) ?: return null
                return today.atStartOfDay(zone).plusMinutes(minute.toLong()).toEpochSecond()
            }
            // With no series we have exactly one reading, and padHours repeats it across the 24
            // the band demands. The band then shows a flat line, which is what a single reading
            // honestly looks like stretched over a day — the fix is a real series, not a curve
            // invented here.
            val known = hourlyPoints.ifEmpty {
                listOf(HuaweiCommands.HourlyPoint(hourStart, temperatureC, uvIndex = uvIndex ?: 0))
            }
            realHours = minOf(realHourly ?: known.size, HuaweiCommands.FORECAST_HOURS)
            val days = dailyDays.ifEmpty {
                if (highC == null || lowC == null) emptyList()
                else listOf(
                    HuaweiCommands.DailyPoint(
                        epochSeconds = dayMarker, highC = highC, lowC = lowC,
                        sunriseSeconds = sunAt("sunrise"), sunsetSeconds = sunAt("sunset"),
                    ),
                )
            }
            if (days.isEmpty()) {
                throw IllegalStateException(
                    "$sent — no high/low, so there is no day to put in the forecast, and a forecast " +
                        "with no days is refused (115001, measured on the Band 11 Pro). Nothing was pushed.",
                )
            }
            realDays = realDaily ?: days.size
            HuaweiCommands.forecast(
                HuaweiCommands.padHours(known, hourStart),
                HuaweiCommands.padDays(days, dayMarker),
            )
        }
        // The forecast's own answer, which this used to throw on the floor.
        //
        // `runCatching { sendLarge(...) }` and nothing else is why a forecast that never applied
        // could look identical to one that did, for two days: the bytes left the phone, the call
        // returned, and no one asked the band what it thought. Whatever it says now travels back in
        // the result string, so the next failure is diagnosable from the task rather than from
        // 白い熊's wrist.
        val forecastCode = runCatching {
            session.sendLarge(HuaweiCommands.SVC_WEATHER, HuaweiCommands.WEATHER_FORECAST, builtForecast)
            session.awaitFrame(HuaweiCommands.SVC_WEATHER, HuaweiCommands.WEATHER_FORECAST, 6_000)
        }.getOrNull()?.let { f ->
            session.decrypt(f).firstOrNull { it.tag == HuaweiProtocol.TAG_RESULT }
                ?.let { HuaweiProtocol.bytesToInt(it.value) }
        }
        runCatching {
            session.send(
                HuaweiCommands.SVC_WEATHER, HuaweiCommands.WEATHER_PUSH_DONE,
                HuaweiCommands.weatherPushDone(),
            )
        }
        val code = session.decrypt(reply)
            .firstOrNull { it.tag == HuaweiProtocol.TAG_RESULT }
            ?.let { HuaweiProtocol.bytesToInt(it.value) }
        when (code) {
            null -> "$sent · the watch answered without a result code"
            // NOT "accepted": 白い熊 confirmed 2026-08-25 that this same success code came back
            // while the band's weather screen stayed blank and dated 2026-08-23. The band
            // acknowledges the FRAME; whether it stored or rendered the reading is not
            // observable from here, and saying otherwise is the same lie in a smaller font.
            HuaweiProtocol.RESULT_SUCCESS ->
                "$sent · frame acknowledged (display is not confirmed)" +
                    " · forecast=" + when (forecastCode) {
                        null -> "no answer"
                        HuaweiProtocol.RESULT_SUCCESS ->
                            if (rawForecast != null) "accepted"
                            // The band takes 24 hours or nothing, and we rarely know 24. Saying how
                            // many were real keeps a flat line from reading as a forecast.
                            else "accepted (${HuaweiCommands.FORECAST_HOURS}h/$realHours real, " +
                                "${maxOf(HuaweiCommands.FORECAST_DAYS_MIN, realDays)}d/$realDays real)"
                        else -> throw IllegalStateException(
                            "$place ${temperatureC}°C — the watch REFUSED the forecast with $forecastCode; " +
                                "on the Band 11 Pro that discarded the reading with it and left the screen unchanged.",
                        )
                    } +
                    (if (pre.isEmpty()) "" else " · pre$pre") +
                    (if (reads.isEmpty()) "" else " · reads$reads")
            else -> throw IllegalStateException("$sent — the watch REFUSED the push with result $code")
        }
    }

    /** What one GNSS serving attempt did. */
    data class GnssOutcome(
        val asked: Boolean,
        val source: String?,
        val served: List<String>,
        val bytes: Int,
        val detail: String,
        /** When the band raised its request, and how long the watch had been waiting by then. */
        val caughtAtMs: Long = 0L,
        val waitedMs: Long = 0L,
    )

    /**
     * Serve the band its GNSS assistance data.
     *
     * **This inverts the usual roles.** Everywhere else in this file we ask and the band answers;
     * here the band asks (`0x1F/0x01`), tells us what it wants, and then drives a pull over `0x1C`
     * whose order we do not choose. So this is a small server, and it runs until the band says the
     * last file is done or goes quiet.
     *
     * We deliberately do **not** fetch what the band names. Its request string points at Huawei's
     * own cloud (`higeo/v1/gnssinfo?...`), and honouring an arbitrary URL a device hands us is the
     * `hw.wearable.httpProxy` hazard in a different costume — it would make this app the band's
     * general HTTP client. Instead the caller supplies files it already has, and the band gets
     * those. What it asked for is reported back so the caller can see it, and ignored.
     *
     * @param files name → contents. The name is what the band sees in the listing and asks for by,
     *   so it must be the band's own (`HW_AGNSS_RTCM_33` and friends).
     */
    suspend fun serveGnss(
        context: Context,
        address: String,
        files: Map<String, ByteArray>,
        waitForAskMs: Long = 20_000,
        announce: Boolean = true,
        /**
         * Called as the work happens, so a scene can show it live.
         *
         * The transfer is minutes of silence otherwise, and the band's own screen sits at 0 % the
         * whole time — 白い熊 needs to see which side is waiting for whom.
         */
        onProgress: (phase: String, line: String?) -> Unit = { _, _ -> },
        /**
         * Every file finished so far, with the running byte total.
         *
         * A completed transfer IS a result, and until this existed the panel had nowhere to put one
         * until the whole action returned — so a finished file sat under a RESULT box still reading
         * "Transferring…". The log's "complete" was true; the box simply had nothing to report yet
         * (白い熊, 2026-08-30).
         */
        onServed: (served: List<String>, bytes: Int) -> Unit = { _, _ -> },
        /**
         * Checked once a second while waiting, so a long watch can be called off.
         *
         * Cooperative rather than an interrupt: the wait is the only place this can stop safely.
         * Aborting mid-transfer would leave the band holding a half-written file it believes is
         * whole, and its CRC check happens at the END — so it would not notice.
         */
        shouldCancel: () -> Boolean = { false },
        /** Once a second while waiting, with how long the watch has been running. */
        onTick: (elapsedMs: Long) -> Unit = {},
    ): Result<GnssOutcome> = withSession(context, address) { session, _ ->
        require(files.isNotEmpty()) { "no files to serve" }
        val log = StringBuilder()
        var source: String? = null

        // The band asks on its own when its data is stale. If it does not ask, `announce` sends the
        // ready signal unprompted — the capture shows the band opening the transfer 24 ms after
        // that signal, so it may be the whole trigger. Untested; hence a flag rather than a claim.
        // Waited in one-second slices rather than one long block, so the countdown on screen is a
        // real clock and not a guess. Same total wait; the only difference is that it can be seen.
        var ask: HuaweiProtocol.Frame? = null
        val deadline = System.currentTimeMillis() + waitForAskMs

        var cancelled = false
        val watchStart = System.currentTimeMillis()
        while (ask == null && System.currentTimeMillis() < deadline) {
            if (shouldCancel()) {
                cancelled = true
                onProgress(PanelSay.tr("Cancelled"), "Called off before the watch asked")
                break
            }
            // Elapsed, not remaining. A countdown implies a deadline matters; what 白い熊 needs to
            // see is how long this has been sitting there, and since when.
            onTick(System.currentTimeMillis() - watchStart)
            onProgress(PanelSay.tr("Waiting for the watch"), null)
            ask = session.awaitFrame(HuaweiCommands.SVC_GNSS_ASK, HuaweiCommands.GNSS_NOTIFY, 1_000)
        }
        if (cancelled) log.append("cancelled; ")
        val caughtAt = if (ask != null) System.currentTimeMillis() else 0L
        if (ask != null) {
            onProgress(PanelSay.tr("The watch asked"), "The watch asked for data")
            log.append("watch asked; ")
            runCatching {
                session.send(
                    HuaweiCommands.SVC_GNSS_ASK, HuaweiCommands.GNSS_NOTIFY,
                    HuaweiProtocol.tlv(HuaweiProtocol.TAG_RESULT, HuaweiProtocol.RESULT_SUCCESS, 4),
                )
            }
            // What it wants. Reported, never fetched — see the note above.
            runCatching {
                val what = session.request(
                    HuaweiCommands.SVC_GNSS_ASK, HuaweiCommands.GNSS_WHAT, HuaweiProtocol.tlv(129),
                    timeoutMs = 6_000,
                )
                source = session.decrypt(what).firstOrNull { it.tag == 129 }?.let { outer ->
                    HuaweiProtocol.parseTlvs(outer.value).firstOrNull { it.tag == 6 }
                        ?.value?.toString(Charsets.UTF_8)
                }
                source?.let { onProgress(PanelSay.tr("The watch asked"), "It wants: $it") }
            }
        } else if (!cancelled) {
            onProgress(PanelSay.tr("The watch never asked"), "The watch never asked — its data is still fresh")
            log.append("watch did not ask; ")
        }

        if (!cancelled && (ask != null || announce)) {
            runCatching {
                session.send(
                    HuaweiCommands.SVC_GNSS_ASK, HuaweiCommands.GNSS_READY,
                    HuaweiProtocol.tlv(1, byteArrayOf(3)),
                )
            }
            log.append("ready sent; ")
        }

        val transfer = HuaweiGnssServer.Transfer(files, HuaweiGnssServer.token(address))
        val served = transfer.served
        // Whether the PREDICTED set is on the table at all, and when the band last said anything.
        // Both feed the decision below about when a quiet line means "over" rather than "waiting".
        val predicted = files.keys.filter { it.startsWith(PGNSS_PREFIX) }
        var lastHeard = System.currentTimeMillis()

        /**
         * Is there anything left worth waiting for?
         *
         * The predicted set being complete IS the update, and the moment it is complete there is
         * nothing else to hold the link open for: the broadcast file is a separate errand the band
         * runs whenever it wants a fix, and waiting on it left the panel spinning on step 4 with
         * Bluetooth up while the band's own screen already said complete (白い熊, 2026-08-30).
         */
        fun done(): Boolean =
            if (predicted.isNotEmpty()) served.containsAll(predicted) else served.size >= files.size

        // The band drives. We answer until it says done, or until it stops talking.
        //
        // **It asks more than once.** Pressing Update on the band raises TWO rounds, not one: the
        // broadcast round first — `type=0x0004/HW_AGNSS`, one 7 KB RTCM file — and then the
        // PREDICTED round, which is the one worth having. They arrive as separate `0x1F/0x01` asks
        // with a lull between them, and this loop only listens on `0x1C`. So it used to serve the
        // 7 KB, see twelve seconds of quiet, and return "done" after eight seconds — while the band
        // moved on to asking for the predicted set with nobody left listening. On the band that
        // looks like a transfer stuck at 0 % until it times out, which is exactly what 白い熊 saw
        // (2026-08-28). A round ending is not the session ending; only the caller's own deadline is.
        loop@ while (!cancelled && System.currentTimeMillis() < deadline) {
            val f = session.awaitService(HuaweiCommands.SVC_GNSS_FILES, 12_000) ?: run {
                if (cancelled || System.currentTimeMillis() >= deadline) return@run null
                val again = session.awaitFrame(
                    HuaweiCommands.SVC_GNSS_ASK, HuaweiCommands.GNSS_NOTIFY, 3_000,
                ) ?: return@run null
                onProgress(PanelSay.tr("The watch asked again"), "Another round — answering")
                log.append("watch asked again; ")
                runCatching {
                    session.send(
                        HuaweiCommands.SVC_GNSS_ASK, HuaweiCommands.GNSS_NOTIFY,
                        HuaweiProtocol.tlv(HuaweiProtocol.TAG_RESULT, HuaweiProtocol.RESULT_SUCCESS, 4),
                    )
                }
                runCatching {
                    val what = session.request(
                        HuaweiCommands.SVC_GNSS_ASK, HuaweiCommands.GNSS_WHAT, HuaweiProtocol.tlv(129),
                        timeoutMs = 6_000,
                    )
                    session.decrypt(what).firstOrNull { it.tag == 129 }?.let { outer ->
                        HuaweiProtocol.parseTlvs(outer.value).firstOrNull { it.tag == 6 }
                            ?.value?.toString(Charsets.UTF_8)
                    }?.let {
                        source = it
                        onProgress(PanelSay.tr("The watch asked again"), "It wants: $it")
                    }
                }
                runCatching {
                    session.send(
                        HuaweiCommands.SVC_GNSS_ASK, HuaweiCommands.GNSS_READY,
                        HuaweiProtocol.tlv(1, byteArrayOf(3)),
                    )
                }
                session.awaitService(HuaweiCommands.SVC_GNSS_FILES, 12_000)
            }
            if (f == null) {
                // A QUIET LINE IS NOT THE END OF THE SESSION.
                //
                // This used to break out of the loop the first time fifteen seconds passed without
                // a frame, and that threw the whole feature away: the band asks for the BROADCAST
                // file on its own whenever it wants a fix, we served that 7 KB in ten seconds, went
                // quiet, and closed Bluetooth — while 白い熊 was still walking to the band to press
                // Update. `wait` was 600 seconds and we used 10 of them (白い熊, 2026-08-30: "it
                // didn't send the data to the band, there was no update").
                //
                // The caller's deadline is the only thing that ends the watch, with two exceptions:
                // everything offered has been taken, or the predicted round has plainly happened
                // and then gone quiet. Before a single predicted file has moved there is nothing to
                // settle and we wait the whole time we were given.
                if (done()) break@loop
                // Cancel, polled BETWEEN rounds only. Mid-transfer it stays ignored on purpose —
                // a half-written file the band believes is whole is worse than a slow exit.
                if (shouldCancel()) {
                    cancelled = true
                    onProgress(PanelSay.tr("Cancelled"), "Stopped between rounds")
                    log.append("cancelled between rounds; ")
                    break@loop
                }
                val predictedStarted = predicted.isEmpty() || served.any { it in predicted }
                if (predictedStarted && System.currentTimeMillis() - lastHeard > SETTLE_MS) break@loop
                continue@loop
            }
            lastHeard = System.currentTimeMillis()
            when (transfer.handle(session, f, onProgress)) {
                HuaweiGnssServer.Transfer.Step.UNKNOWN_FILE -> {
                    log.append("watch picked unknown '${transfer.current}'; ")
                    break@loop
                }
                HuaweiGnssServer.Transfer.Step.FILE_DONE -> {
                    onProgress(
                        if (done()) PanelSay.tr("Done") else PanelSay.tr("Waiting for the watch to ask again"),
                        "${transfer.served.last()} complete",
                    )
                    onServed(served.toList(), transfer.bytes)
                    if (done()) break@loop
                }
                HuaweiGnssServer.Transfer.Step.UNHANDLED -> log.append("unhandled 0x1C/0x%02X; ".format(f.commandId))
                HuaweiGnssServer.Transfer.Step.CONTINUE -> Unit
            }
        }

        GnssOutcome(
            asked = ask != null, source = source, served = served.toList(), bytes = transfer.bytes,
            detail = log.toString().trim().trimEnd(';'),
            caughtAtMs = caughtAt, waitedMs = if (caughtAt == 0L) 0L else caughtAt - watchStart,
        )
    }

    /** How long a sync waits for the watch's first satellite ask; Health's came within a second of connecting. */
    private const val GNSS_FIRST_WAIT_MS = 3_000L

    /** The most one sync spends on satellite rounds — Health moved the 800 KB forecast in 17 s. */
    private const val GNSS_MAX_MS = 120_000L

    /** The predicted set's file names all start with this; the broadcast one does not. */
    const val PGNSS_PREFIX = "HW_PGNSS_"

    /**
     * How long the band may be silent AFTER the predicted round before the watch calls it over.
     *
     * Only applied once a predicted file has actually moved. Before that, silence means the band
     * has not been told to update yet, and the caller's own deadline is what governs.
     */
    private const val SETTLE_MS = 30_000L

    /**
     * One setting the band was asked to change, and what it said.
     *
     * [confirmed] is the third state this needed on 2026-09-12. A write can succeed, fail with a
     * result code — or go out and be met with silence, which is neither. Collapsing silence into
     * either of the other two tells 白い熊 something untrue in one direction or the other.
     */
    data class SettingOutcome(
        val name: String,
        val ok: Boolean,
        val detail: String,
        val confirmed: Boolean = true,
    )

    /**
     * One write that changes what the band records.
     *
     * Carries its own SERVICE because the band has two unrelated ways of being told this. The
     * fitness switches are a byte on `0x07`; the module features — sleep breathing awareness,
     * emotions — are a configuration written to a JS module over DataSync `0x37`, and a module
     * config sent to the fitness service is ACKed with the band's ordinary success code while
     * changing nothing. Putting the service in the row rather than in the function is what stops
     * that from being possible to express.
     */
    data class SettingWrite(
        val name: String,
        val service: Int,
        val command: Int,
        val payload: ByteArray,
        /**
         * How long to wait for the band's acknowledgement.
         *
         * The fitness switches answer well inside the 6 s default; the module writes are a JS module
         * on the band rather than a byte in its settings, so they get longer before silence is
         * called silence.
         */
        val timeoutMs: Long = 6_000,
        /**
         * Whether a TIMEOUT is an acceptable outcome for this write.
         *
         * True only for DataSync, and **the band's silence there is the protocol, not a fault.**
         *
         * On 2026-09-12 every fitness switch in one session was acknowledged and all three module
         * writes timed out at `0x37/0x01` — 18 s of a 20.7 s run, so each waited its full timeout
         * rather than erroring. The frame was byte-identical to the one Huawei Health was captured
         * sending and the session was plainly healthy, so the question was whether the band had
         * ignored the write or merely declined to answer it.
         *
         * **It applies it and does not answer.** Settled the same day the only way it could be — on
         * the band itself, by 白い熊: after these writes the sleep-breathing screen reads *"No
         * abnormalities"* and the stress screen reads *"Neutral"*, both populated where an unset
         * module has nothing to show. The `0x37/0x02` topic-announcement theory is therefore
         * disproven, and is recorded here only so nobody spends an afternoon re-deriving it.
         *
         * So the write goes out — `request` sends before it waits — and a timeout on this service is
         * the expected outcome rather than a failure. [SettingOutcome.confirmed] stays false all the
         * same: the wire genuinely does not confirm it, and the day the band DOES start answering is
         * a day worth noticing rather than one to have papered over.
         */
        val unacknowledged: Boolean = false,
    ) {
        // ByteArray in a data class: the generated equals would compare identity, and these rows are
        // compared in tests.
        override fun equals(other: Any?): Boolean =
            other is SettingWrite && name == other.name && service == other.service &&
                command == other.command && timeoutMs == other.timeoutMs &&
                unacknowledged == other.unacknowledged && payload.contentEquals(other.payload)

        override fun hashCode(): Int {
            var h = ((name.hashCode() * 31 + service) * 31 + command) * 31 + payload.contentHashCode()
            h = 31 * h + timeoutMs.hashCode()
            return 31 * h + unacknowledged.hashCode()
        }
    }

    /**
     * Apply recording switches to the band.
     *
     * Each is sent and answered independently: a band that refuses one setting should still take the
     * others, and a caller needs to know WHICH failed rather than that "settings failed". These
     * decide whether the band records anything at all — a fresh band has continuous heart rate and
     * automatic SpO₂ switched off, which looks exactly like a band that cannot measure them.
     */
    suspend fun applySettings(
        context: Context,
        address: String,
        writes: List<SettingWrite>,
    ): Result<List<SettingOutcome>> = withSession(context, address) { session, _ ->
        writes.map { w ->
            runCatching {
                session.requireOk(w.service, w.command, w.payload, timeoutMs = w.timeoutMs)
                SettingOutcome(w.name, true, "set")
            }.getOrElse { e ->
                // Silence on a write that was never known to answer is not a failure — the frame
                // went out before the wait began. It is also not a success. See [SettingWrite].
                if (w.unacknowledged && e is HuaweiTimeoutException) {
                    // The expected outcome for this service, and the wording says so — "not
                    // acknowledged" alone read as a fault for something that works every time.
                    SettingOutcome(w.name, true, "sent (this service never answers)", confirmed = false)
                } else {
                    SettingOutcome(w.name, false, e.message ?: e::class.java.simpleName)
                }
            }
        }
    }

    /** One file pulled off the band, or the reason there was none. */
    data class FileOutcome(
        val name: String,
        val id: Int?,
        val bytes: Int,
        val path: String?,
        val note: String,
    )

    /**
     * Pull files off the band and write them down, without interpreting them.
     *
     * Deliberately a DUMP rather than a decoder. `sequence_data` is a container and we do not yet
     * know which of its stream ids holds sleep — Huawei Health was seen asking for three — and
     * `rrisqi_data.bin` is intermittent: it returned 312 B on 2026-08-22 and answered
     * `nothing (100004)` when asked for the same span on 2026-08-24. Guessing a layout from a file
     * that may not come back would produce a decoder that cannot be checked against anything.
     * Bytes on disk can be.
     *
     * Each id is tried in turn and the ones holding nothing are reported as such, which is the
     * actual question being asked here: which id is sleep?
     */
    suspend fun fetchFiles(
        context: Context,
        address: String,
        requests: List<Triple<String, Int, Int?>>,
        fromSeconds: Long,
        toSeconds: Long,
        outDir: String,
        stamp: String,
    ): Result<List<FileOutcome>> = withSession(context, address) { session, _ ->
        val files = HuaweiFileClient(session)
        requests.map { (name, type, id) ->
            val label = if (id == null) name else "$name-$id"
            runCatching {
                files.fetch(name, type, fromSeconds, toSeconds, id)
            }.fold(
                onSuccess = { r ->
                    when (r) {
                        is HuaweiFileClient.Result.Empty ->
                            FileOutcome(name, id, 0, null, "nothing (${r.resultCode})")
                        is HuaweiFileClient.Result.Data -> {
                            val f = java.io.File(outDir, "huawei-${label}_$stamp.bin")
                            runCatching { f.parentFile?.mkdirs(); f.writeBytes(r.bytes) }
                            FileOutcome(name, id, r.bytes.size, f.absolutePath, "ok")
                        }
                        // Written, and named so it can never be mistaken for a whole file. What
                        // arrived is real data and throwing it away was the worse error: for a
                        // container of dated records the part that came back is readable on its
                        // own, and it is the only evidence that says whether the declared size is
                        // honest in the first place.
                        is HuaweiFileClient.Result.Partial -> {
                            val f = java.io.File(outDir, "huawei-${label}_$stamp.partial.bin")
                            runCatching { f.parentFile?.mkdirs(); f.writeBytes(r.bytes) }
                            FileOutcome(name, id, r.bytes.size, f.absolutePath, "partial — ${r.summary}")
                        }
                    }
                },
                // One id failing must not cost the others: the whole point is to learn which ones
                // answer, and an exception is itself an answer about that id.
                onFailure = { FileOutcome(name, id, 0, null, it.message ?: it::class.java.simpleName) },
            )
        }
    }

    /**
     * The sync history as a status. With [address], only that device's syncs count — so pairing a
     * second device (the Watch D3) can neither move the Band's next window nor be credited with the
     * Band's last success. Null = every device, as before.
     */
    suspend fun status(db: AppDatabase, address: String? = null): HuaweiStatus {
        val rows = db.huaweiSyncDao().recent(200)
            .filter { address == null || it.address.equals(address.trim(), ignoreCase = true) }
            .map {
            HuaweiStatus.Companion.Row(
                startedAt = it.startedAt,
                finishedAt = it.finishedAt,
                ok = it.ok,
                firmware = it.firmware,
                battery = it.battery,
                requestedTo = it.requestedTo,
                oldestReturnedSeconds = it.oldestReturnedSeconds,
                recordCount = it.recordCount,
                recordsFetched = it.recordsFetched,
            )
        }
        val dao = db.huaweiSampleDao()
        return HuaweiStatus.from(rows, dao.oldestAny(), dao.newestAny())
    }

    /**
     * Provision a band that has just been bonded — the out-of-box path, and ONLY that path.
     *
     * The full configuration set is what a factory-reset band will not leave its wizard without, and
     * it must follow the pairing with no human-speed gap: the band waits only seconds before
     * abandoning its own flow. Re-sending it on an ordinary sync would be wrong and slow.
     */
    /**
     * Pair with the band and provision it in one uninterrupted run.
     *
     * These are deliberately not two steps a human sits between. The band gives a new companion only
     * seconds before abandoning its own flow, so the bond completing has to lead straight into the
     * HiChain bind and the configuration set. Splitting them across two taps is what fails.
     *
     * @param timeoutSec covers the human confirmations too — one on the band, one on the phone —
     *   so it is generous by design, not by accident.
     */
    suspend fun pair(
        context: Context,
        db: AppDatabase,
        address: String,
        deviceName: String?,
        timeoutSec: Int = 180,
        serveSec: Int = 45,
        onPhase: (String) -> Unit = {},
    ): Outcome =
        run(
            context, db,
            Request(address, emptyList(), timeoutSec = timeoutSec, source = "pair"),
            configure = true, bond = true, serveSec = serveSec, onPhase = onPhase,
        ).also {
            if (it is Outcome.Ok && !deviceName.isNullOrBlank()) {
                HuaweiSettings.setDeviceName(context, deviceName, address)
            }
        }

    /** Provision a band that is already bonded — the configuration set without the pairing. */
    suspend fun provision(context: Context, db: AppDatabase, address: String, deviceName: String): Outcome =
        run(context, db, Request(address, emptyList(), timeoutSec = 120, source = "pair"), configure = true)
            .also { if (it is Outcome.Ok) HuaweiSettings.setDeviceName(context, deviceName, address) }

    suspend fun sync(context: Context, db: AppDatabase, request: Request): Outcome =
        run(context, db, request, configure = false)

    private suspend fun run(
        context: Context,
        db: AppDatabase,
        request: Request,
        configure: Boolean,
        bond: Boolean = false,
        serveSec: Int = 0,
        onPhase: (String) -> Unit = {},
    ): Outcome {
        fun phase(name: String, message: Loc = NO_LOC) {
            HuaweiSyncState.phase(name, message)
            // Also into the caller's hands: HuaweiSyncState feeds the UI, but a Task needs the same
            // information in a variable or a failure is unlocatable after the fact.
            onPhase(name)
        }
        // Before the lock and before any Bluetooth: the repair reads stored blobs and needs neither.
        //
        // It lived in the dashboard for one build and that was wrong twice over — a locked phone
        // never runs it, and it made a pure-arithmetic fix wait on someone opening a screen. Inside
        // the session was wrong for the mirror reason: three syncs in a row degraded to a broken
        // pipe and the repair went with them. Here it runs whenever a sync is ATTEMPTED, which is
        // the most often anything happens in this feature, and it costs nothing once the recorded
        // version matches.
        runCatching { recomputeBeatStats(context, db) }
        // A forecast build is running: wait for it, so this connection hands over the new set
        // rather than the one the watch already holds. See GnssRebuildSchedule.
        // Before the lock, so it touches no progress state that may belong to a running sync.
        GnssRebuildSchedule.awaitBuild(context)

        if (!running.tryLock()) {
            // Deliberately NOT touching HuaweiSyncState: the progress on screen belongs to the sync
            // that holds the lock, and resetting it here would blank a run that is still going.
            return Outcome.Skipped(HuaweiSay.huaweiBusy.en)
        }
        val startedAt = System.currentTimeMillis()
        val window = request.windows.firstOrNull()
        // The row is written BEFORE anything can fail, so a crash still leaves a trace.
        val syncId = db.huaweiSyncDao().start(
            HuaweiSyncEntity(
                startedAt = startedAt, finishedAt = 0L, ok = false, address = request.address,
                firmware = null, battery = null,
                requestedFrom = request.windows.minOfOrNull { it.first } ?: 0L,
                requestedTo = window?.last ?: 0L,
                recordCount = 0, recordsFetched = 0, oldestReturnedSeconds = null,
                samplesWritten = 0, source = request.source, message = "",
            ),
        )

        var firmware: String? = null
        var battery: Int? = null
        var recordCount = 0
        var recordsFetched = 0
        var written = 0
        var oldestReturned: Long? = null
        var missing = 0
        var probe = NO_LOC
        var sleepNote = NO_LOC

        // The summary is built in all three languages for the window; the row, the outcome and with
        // them every task variable get the English, which is the wording they have always had.
        suspend fun close(ok: Boolean, said: Loc): Outcome {
            val message = said.en
            db.huaweiSyncDao().finish(
                id = syncId, finishedAt = System.currentTimeMillis(), ok = ok,
                firmware = firmware, battery = battery, recordCount = recordCount,
                recordsFetched = recordsFetched, oldestReturnedSeconds = oldestReturned,
                samplesWritten = written, message = message,
            )
            // The warning rides with the summary on screen exactly as the sync action joins the two
            // for `%HUAWEI_Summary`, so the dialog can show in its language what the task reads.
            val warning = if (ok && missing > 0) HuaweiSay.refusedRecords.of(missing) else null
            HuaweiSyncState.finish(if (warning == null) said else said + " — " + warning, ok)
            return if (ok) {
                Outcome.Ok(syncId, message, warning?.en)
            } else {
                Outcome.Failed(message)
            }
        }

        val client = HuaweiRfcommClient(context)
        try {
            HuaweiSyncState.begin(request.windows.size)
            // A pairing run waits on two human confirmations, so it gets its own, longer ceiling
            // than the sync timeout the settings task configures.
            // A sync also carries the watch's satellite rounds, which it does not schedule: a forecast
            // is 800 KB at the watch's own pace, so it gets [GNSS_MAX_MS] on top.
            val ceilingSec =
                if (bond || configure) request.timeoutSec + 120 + serveSec
                else request.timeoutSec + (GNSS_MAX_MS / 1000).toInt()
            val outcome = withTimeoutOrNull(ceilingSec.coerceIn(10, 1800) * 1000L) {
                if (bond) {
                    // An unbonded band cannot honour a token we stored earlier: the pairing it was
                    // issued under is gone. Clearing it here is what makes a re-pair a genuinely
                    // clean first run rather than a re-auth against a credential the band forgot.
                    if (!client.isBonded(request.address) && HuaweiSettings.isBound(context, request.address)) {
                        HuaweiSettings.clearBind(context, request.address)
                    }
                    phase("pairing", HuaweiSay.acceptOnWatch)
                    client.ensureBonded(request.address, request.timeoutSec * 1000L) { state ->
                        HuaweiSyncState.phase("pairing", state)
                    }?.let { return@withTimeoutOrNull close(false, it) }
                    // A fresh bond and an immediate RFCOMM connect race each other on this stack;
                    // the band needs a moment to start serving the channel it just agreed to.
                    kotlinx.coroutines.delay(1_500)
                }

                phase("connecting")
                client.open(request.address)?.let { return@withTimeoutOrNull close(false, it) }

                val session = HuaweiSession(client)
                val api = HuaweiClient(session, HuaweiSettings.accountId(context))

                phase("handshake")
                val link = api.linkParams()
                api.deviceStatus()
                val authId = HuaweiSettings.authIdSelf(context, request.address) ?: mintAuthId()
                api.securityNegotiation(link.deviceSupportType, authId, android.os.Build.MODEL)

                val requestId = Random.nextLong(1L, Long.MAX_VALUE)
                val storedToken = HuaweiSettings.authToken(context, request.address)
                if (HuaweiSettings.isBound(context, request.address) && storedToken != null) {
                    // A stored token the band no longer honours means it was factory-reset or
                    // handed to another companion.
                    //
                    // The BOND can survive that while the BIND does not — which is exactly what a
                    // trip to another phone leaves behind: RFCOMM still opens, and only the HiChain
                    // identity is dead. So "not bonded" is the wrong test for a stale credential and
                    // the earlier check on it was insufficient.
                    //
                    // On a SYNC this is reported and nothing is touched: dropping a credential is a
                    // state change nobody asked for. On a PAIR run it is re-bound, because being
                    // asked to pair IS the authorisation to replace it — and refusing would leave
                    // the pair task unable to fix the one thing it exists to fix.
                    val reAuth = runCatching { api.authenticate(authId, storedToken, requestId) }
                    if (reAuth.isFailure) {
                        if (!bond) {
                            return@withTimeoutOrNull close(
                                false,
                                HuaweiSay.pairingForgotten,
                            )
                        }
                        phase("handshake", HuaweiSay.rebinding)
                        HuaweiSettings.clearBind(context, request.address)
                        val fresh = api.bind(authId, api.fetchPin(link.authVersion), requestId)
                        HuaweiSettings.saveBind(
                            context, authId, fresh, link.authVersion, link.deviceSupportType,
                            System.currentTimeMillis(), request.address,
                        )
                    }
                } else {
                    val token = api.bind(authId, api.fetchPin(link.authVersion), requestId)
                    HuaweiSettings.saveBind(
                        context, authId, token, link.authVersion, link.deviceSupportType,
                        System.currentTimeMillis(), request.address,
                    )
                }

                phase("device")
                firmware = runCatching { api.identity().firmware }.getOrNull()
                battery = api.battery()

                // The Watch D3 is given Health's whole reconnect before anything is asked of it: its
                // dictionary acknowledged our queries and answered none while that was missing.
                var reconnectNote = NO_LOC
                if (!configure && isWatch(context, request.address)) {
                    phase("device", HuaweiSay.healthReconnect)
                    reconnectNote = runCatching {
                        val r = HuaweiD3Reconnect.run(
                            context, session, api, HuaweiSettings.deviceName(context, request.address) ?: "HUAWEI WATCH D3",
                        )
                        plain(" · ") + HuaweiSay.reconnect.of(r.answered, r.sent, r.feature)
                    }.getOrElse { plain(" · ") + HuaweiSay.reconnectFailed.of(it.said()) }
                }

                // The watch asks for satellite data within seconds of a companion connecting; Health
                // answers at once, and so does this. Asked again at the end for one raised meanwhile.
                var gnssNote = NO_LOC
                if (!configure) {
                    phase("satellite")
                    gnssNote = answerGnss(context, session, request.address, GNSS_FIRST_WAIT_MS)
                }

                if (configure) {
                    phase("configuring")
                    // Offset-encoded exactly as the reference run sends it: whole hours, with a
                    // negative offset carried as 128 + |hours|, and the minutes byte always zero.
                    // Passing the raw quotient and remainder looks equivalent and is not — west of
                    // UTC it puts a negative number in an unsigned byte.
                    val offsetMin = TimeZone.getDefault().getOffset(System.currentTimeMillis()) / 60_000
                    val hours = kotlin.math.abs(offsetMin) / 60
                    val zoneByte = if (offsetMin < 0) 128 + hours else hours
                    val caps = api.configure(
                        HuaweiSettings.deviceName(context, request.address) ?: "HUAWEI Band",
                        System.currentTimeMillis() / 1000, zoneByte, 0,
                        // NO locale. Pairing used to re-assert the stored one, on the reasoning that
                        // any companion which touches the band can push its own language over it.
                        // That is true, and it is still not ours to undo: it made the band's language
                        // a thing that changed as a side effect of connecting. 白い熊 flips it by
                        // hand — 「バンド言語（Huawei） ⇨ 日本語 / ⇨ 英語」 — and nothing else sets it.
                        // The cost is stated rather than hidden: after the band has been to another
                        // phone, it stays in that phone's language until one of those tasks is run.
                        null,
                    )
                    HuaweiSettings.saveCapabilities(context, caps, request.address)

                    // The band is NOT finished when the configuration set is. It carries on asking
                    // — PhoneInfo, permission checks, account commands — for well over a minute, and
                    // a companion that hangs up during that conversation is treated as no companion
                    // at all: the band drops back to its out-of-box wizard even though every command
                    // it received returned success.
                    //
                    // This cost a full pairing run to find. The Python reference logs it plainly:
                    // configuration finished at +10s, the band asked PhoneInfo at +14s, and the run
                    // that produced a working watch face stayed and answered for ninety seconds.
                    // Returning as soon as configure() succeeds looks correct and is not.
                    // Stay while the band is still talking, and leave once it goes quiet.
                    //
                    // Every number here comes from the reference run rather than from caution.
                    // Configuration finished at +10 s; the band's first follow-up — PhoneInfo, the
                    // one a hung-up companion loses — arrived at +14 s; the watch face appeared at
                    // about +20 s. Its later chatter runs on for minutes with gaps of up to 9 s,
                    // but that is ordinary companion traffic, not setup, so waiting it out would
                    // hold the radio for no reason: the band is single-connection, and a standing
                    // Bluetooth session on this phone once cost 1322 mAh in a day.
                    phase("serving", HuaweiSay.stillTalking)
                    var served = 0
                    val startedServing = System.currentTimeMillis()
                    val floor = startedServing + SERVE_MIN_MS
                    val cap = startedServing + serveSec.coerceAtLeast(1) * 1000L
                    var lastHeard = startedServing
                    while (System.currentTimeMillis() < cap) {
                        val round = runCatching { api.pump(2_000) }
                            .getOrDefault(HuaweiClient.ServeResult(0, 0))
                        served += round.answered
                        val now = System.currentTimeMillis()
                        if (round.received > 0) lastHeard = now
                        if (now >= floor && now - lastHeard >= SERVE_QUIET_MS) break
                    }
                    return@withTimeoutOrNull close(
                        true, HuaweiSay.paired.of(served),
                    )
                }

                val samples = ArrayList<HuaweiSyncEngine.Sample>()
                request.windows.forEachIndexed { index, w ->
                    HuaweiSyncState.window(index + 1)
                    val fetch = HuaweiSyncEngine.fetchHistory(
                        session, w.first, w.last, request.maxRecords,
                    ) { done, total -> HuaweiSyncState.record(done, total) }
                    HuaweiSyncState.windowDone()
                    recordCount += fetch.recordCount
                    recordsFetched += fetch.recordsFetched
                    missing += fetch.missing.size
                    // Only when something was actually refused: silence is the expected case, and
                    // a diagnostic that prints on every success stops being read.
                    if (probe.isBlank && fetch.missing.isNotEmpty()) {
                        probe = HuaweiSay.probe.of(
                            fetch.recordCount, fetch.missing.joinToString(","), fetch.returnedIndices.joinToString(","),
                        )
                    }
                    samples += fetch.samples
                    HuaweiSyncState.counted(samples.size, written)
                }

                phase("writing")
                val deduped = HuaweiSyncEngine.dedupe(samples)
                oldestReturned = deduped.minOfOrNull { it.epochSeconds }
                deduped.chunked(500).forEach { chunk ->
                    db.huaweiSampleDao().upsert(
                        chunk.map { HuaweiSampleEntity(it.metric, it.epochSeconds, it.value, syncId) },
                    )
                    written += chunk.size
                    HuaweiSyncState.counted(deduped.size, written)
                }
                // Sleep, while the link is still open. Its own phase because it is a different
                // mechanism entirely — a file fetched by name, not indexed records — and because a
                // reader watching progress should be able to tell which part is slow.
                //
                // Deliberately tolerant: a night that will not parse must not cost the samples that
                // were already fetched and written. It reports, and the sync still succeeds.
                phase("sleep")
                val beats = runCatching {
                    val to = request.windows.first().last
                    storeRri(db, session, syncId, to - SLEEP_LOOKBACK_SEC, to)
                }.getOrElse { 0 }
                // The per-beat series, from the same container as sleep and in the same phase.
                // Tolerant like the other two: a stream that will not parse must not cost the
                // samples already written.
                val beatRecords = runCatching {
                    val to = request.windows.first().last
                    storeBeats(db, session, syncId, to - SLEEP_LOOKBACK_SEC, to)
                }.getOrElse { 0 }
                val nights = runCatching {
                    // Its OWN window, not the sample window.
                    //
                    // A routine sync asks for the little that has happened since the last one — an
                    // hour, often less — and last night falls entirely outside that, so following
                    // the sample window means a sync that "succeeds" and never once brings a night.
                    // Sleep is one record per night, so asking for several days costs nothing.
                    val to = request.windows.first().last
                    storeSleep(db, session, syncId, to - SLEEP_LOOKBACK_SEC, to)
                }.getOrElse { sleepNote = it.said(); 0 }
                // An empty answer while nights this window covers are already stored is the watch
                // holding its sleep file back over an open night — see HuaweiSleepHeld.
                val sleepHeld = nights == 0 && sleepNote.isBlank && runCatching {
                    val to = request.windows.first().last
                    db.huaweiSleepDao().window(to - SLEEP_LOOKBACK_SEC, to).isNotEmpty()
                }.getOrDefault(false)

                // The Watch D3's own data: the dictionary (blood pressure, skin temperature, arterial
                // stiffness, the daily summary) and the ECG file. Tolerant like sleep — none of it may
                // cost what is already written — and only asked of a watch.
                var dictNote = NO_LOC
                var ecgNote = NO_LOC
                if (isWatch(context, request.address)) {
                    phase("dictionary")
                    dictNote = plain(" · ") + runCatching {
                        storeDictionary(db = db, context = context, session = session, syncId = syncId,
                            address = request.address, nowSeconds = request.windows.first().last)
                    }.getOrElse { HuaweiSay.dictionaryFailed.of(it.said()) }
                    phase("ecg")
                    val ecg = runCatching {
                        storeEcg(db, session, syncId, request.windows.first().last)
                    }.getOrElse { ecgNote = plain(" · ") + HuaweiSay.ecgFailed.of(it.said()); 0 }
                    if (ecg > 0) ecgNote = plain(" · ") + HuaweiSay.ecgRecordings.of(ecg)
                }

                gnssNote = gnssNote + answerGnss(context, session, request.address, 0)

                close(
                    true,
                    HuaweiSay.samples.of(written, recordsFetched, recordCount) + " · " +
                        // Always says something about sleep, including when there was none.
                        // Silence here is what hid the first attempt storing nothing at all: the
                        // sync reported success, the count was zero, and nothing said so.
                        (
                            if (!sleepNote.isBlank) HuaweiSay.sleepFailed.of(sleepNote)
                            else if (nights > 0) HuaweiSay.sleepSegments.of(nights)
                            else if (sleepHeld) HuaweiSay.sleepHeld
                            else HuaweiSay.noNight.of(SLEEP_LOOKBACK_SEC / 86_400)
                            ) +
                        (if (beats > 0) plain(" · ") + HuaweiSay.rrWindows.of(beats) else NO_LOC) +
                        (if (beatRecords > 0) plain(" · ") + HuaweiSay.beatRecords.of(beatRecords) else NO_LOC) +
                        reconnectNote + dictNote + ecgNote + gnssNote +
                        if (probe.isBlank) NO_LOC else plain(" | ") + probe,
                )
            }
            return outcome ?: close(false, HuaweiSay.timedOutAfter.of(request.timeoutSec))
        } catch (e: kotlinx.coroutines.CancellationException) {
            // Cancelled from the sync dialog. The row and the progress are still closed — an
            // ordinary suspending write here would be dropped, and the progress left "running"
            // would refuse every sync after it — and the cancellation goes on up.
            withContext(NonCancellable) { close(false, HuaweiSay.cancelled) }
            throw e
        } catch (e: Throwable) {
            return close(false, e.said())
        } finally {
            // Always, on every path — including a cancelled one, which is what NonCancellable buys.
            // Holding the link costs battery and locks out everything else; see the note on
            // HuaweiRfcommClient.close for why a bare `runCatching { close() }` here silently did
            // nothing exactly when the caller had given up.
            withContext(NonCancellable) { runCatching { client.close() } }
            running.unlock()
        }
    }
}
