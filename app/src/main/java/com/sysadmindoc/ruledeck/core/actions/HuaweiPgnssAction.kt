package com.sysadmindoc.ruledeck.core.actions

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.opentasker.core.huawei.AlmanacWatch
import com.opentasker.core.huawei.GnssForecastReminder
import com.sysadmindoc.ruledeck.core.huawei.PanelSay
import com.sysadmindoc.ruledeck.core.huawei.NO_LOC
import com.sysadmindoc.ruledeck.core.huawei.joinLoc
import com.sysadmindoc.ruledeck.core.huawei.of
import com.sysadmindoc.ruledeck.core.huawei.plain
import com.sysadmindoc.ruledeck.core.huawei.pgnss.pgnssDefaultParallelism
import com.sysadmindoc.ruledeck.core.huawei.pgnss.AlmanacCheck
import com.sysadmindoc.ruledeck.core.huawei.pgnss.GalileoAlmanacSchedule
import com.sysadmindoc.ruledeck.core.huawei.pgnss.PgnssSources
import com.sysadmindoc.ruledeck.core.huawei.pgnss.PgnssBuildConfig
import com.sysadmindoc.ruledeck.core.huawei.pgnss.PgnssBuildResult
import com.sysadmindoc.ruledeck.core.huawei.pgnss.PgnssCancelledException
import com.sysadmindoc.ruledeck.core.huawei.pgnss.PgnssProgress
import com.sysadmindoc.ruledeck.core.huawei.pgnss.PgnssStep
import com.sysadmindoc.ruledeck.core.huawei.pgnss.PredictedSet
import com.sysadmindoc.ruledeck.ui.charts.Loc
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

/**
 * `Huawei Band predicted ephemeris` — build the band's 72-hour satellite forecast on the phone.
 *
 * The band fixes in about twenty seconds when it holds a predicted-ephemeris set and takes minutes
 * when it does not. Huawei's own endpoint for that set is signed with a credential issued at
 * runtime to Health's package and certificate, so it cannot be fetched; the set is therefore MADE
 * here, from free orbit products, and written into the same store [HuaweiGnssAction] serves from.
 *
 * All of the arithmetic lives in [PredictedSet] and the package below it. This action is the
 * Android half: a battery gate, a wake lock, a progress contract, and the store path.
 *
 * ## It always downloads
 * There is no cache and no metered-connection special case — 白い熊 decided that explicitly. A
 * cached orbit product is a WRONG orbit product a day later, and the failure that causes is a build
 * that succeeds and produces a plausible file whose window has already closed. That exact failure
 * shipped an expired BeiDou file on 2026-08-30 while reporting success, which is why nothing in
 * this path is allowed to fall back to anything.
 *
 * ## The progress contract
 * Every variable this publishes is specified in `docs/huawei-pgnss-progress-contract.md` and the
 * 衛星 panel binds to those names. Do not rename one without changing both.
 */
class HuaweiPgnssAction : Action {
    override val id = "huawei.pgnss"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val prefix = args["prefix"]?.trim()?.ifEmpty { null } ?: "HUAWEI_"
        val store = args["store"]?.trim()?.ifEmpty { null }
        val panel = Panel(ctx, prefix)
        panel.start()

        // `http.request` confines output_file to the app's own user_files, MIRRORING the path
        // underneath it, and [HuaweiGnssAction] reads that mirror in preference to anything on
        // shared storage. So this writes exactly where that action looks, and the two halves of the
        // feature name the same folder with the same string.
        val dir = args["dir"]?.trim()?.ifEmpty { null } ?: DEFAULT_DIR
        val outDir = File(File(ctx.app.filesDir, "user_files"), dir.trimStart('/', '\\'))
        val workDir = args["work"]?.trim()?.ifEmpty { null }?.let { File(it) }
            ?: File(ctx.app.cacheDir, "pgnss")

        val force = args["force"]?.trim()?.lowercase() in TRUE_WORDS
        val battery = batteryPercent(ctx.app)
        if (!force && battery in 0 until MIN_BATTERY_PERCENT) {
            // Refused on charge, never on CHARGING: this is a ten-minute job on all but two cores
            // and it should not be started on a nearly flat phone by an unattended profile. It does
            // not need a charger, and demanding one would make the refresh a chore that never gets
            // done.
            recordHistory(outDir, "NOT REBUILT · battery at $battery %", ctx.logger)
            return panel.fail(store, 1, PanelSay.whyBattery.of(battery))
        }

        val cancelVar = args["cancel_var"]?.trim()?.ifEmpty { null }
        // A task that tells of a failure itself — the scheduled rebuild, which stays quiet for the
        // first failures and tries again — switches the app's own, loud notification off: one
        // failure, one notification (白い熊, 2026-12-31).
        val announceFailure = args["notify_failure"]?.trim()?.lowercase() !in setOf("false", "0", "off", "no")
        // OFF unless asked for. It was defaulted ON for one evening — the evening the satellite
        // data was broken and every run had to be gradeable without anyone remembering to ask
        // (白い熊, 2026-09-06) — and turned back off the moment the band fixed in 13 s again.
        // Diagnostic machinery that outlives its diagnosis is just litter in the one folder 白い熊
        // actually looks at, at about 800 KB a run. The capability stays: give it a folder and the
        // six files land there stamped, which is what `scripts/pgnss-grade.py` needs.
        val copyTo = args["copy_to"]?.trim()?.ifEmpty { null }
            ?.takeIf { it.lowercase() !in setOf("off", "none", "no", "0", "false") }
        cancelVar?.let { ctx.variables.set(it, "0") }
        // HOW MANY CORES THE ARITHMETIC MAY TAKE. Empty is "all but two", as it always was, and that
        // is right for a run 白い熊 starts and waits for. The scheduled rebuild runs while the phone
        // is in a pocket or in use for something else, and there six busy cores for two minutes
        // were measured at 79–85 °C and raised 応用管理's heavy-load warning (2027-01-01). A task
        // that nobody is waiting for gives `workers` and takes longer, cooler.
        val workers = args["workers"]?.trim()?.toIntOrNull()
            ?.coerceIn(1, pgnssDefaultParallelism())

        val power = ctx.app.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wakeLock = power.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, WAKE_LOCK_TAG)
        // A PARTIAL wake lock, and nothing more: the screen is irrelevant here. Without one the
        // build is a CPU-bound job with no foreground component, so EMUI suspends it the moment the
        // screen goes off and it resumes minutes later having lost nothing except the fresh window
        // it was building. `acquire(ms)` rather than the bare form, so a crash that skipped the
        // `finally` cannot hold the CPU awake until the next reboot.
        wakeLock.setReferenceCounted(false)
        wakeLock.acquire(WAKE_LOCK_MS)
        try {
            val result = coroutineScope {
                // PgnssElapsed is the one value that ticks on a clock rather than on progress: a
                // 25 MB download over a slow FTP mirror reports nothing for minutes and a panel
                // with no moving part in it reads as a hang.
                val ticker = launch { while (isActive) { panel.tick(); delay(TICK_MS) } }
                try {
                    // Our own ceiling, below the engine's, so the message the panel shows is this
                    // one and not `TaskRunner` killing the action where it stands.
                    withTimeout(MAX_RUN_MS) {
                        PredictedSet.build(
                            workDir = workDir,
                            outDir = outDir,
                            config = workers?.let { PgnssBuildConfig(parallelism = it) } ?: PgnssBuildConfig(),
                            dispatcher = Dispatchers.Default,
                            cancelled = {
                                cancelVar != null && ctx.variables.get(cancelVar)?.trim() == "1"
                            },
                            progress = panel::publish,
                        )
                    }
                } finally {
                    ticker.cancel()
                }
            }
            panel.finish(result)
            // A copy where a grader can reach it, when asked for.
            //
            // The set is byte-perfect by construction — `RecordsTest` holds every record and every
            // assembled file identical to Huawei's own capture — and that says nothing about
            // whether the ORBITS in it are right, because the encoder is graded against the
            // reference and the trajectory is not. `scripts/pgnss-grade.py` is the check that
            // bites, and it could not be run at all: the six files land in `user_files`, which no
            // export carries and `adb` cannot read on a release build (白い熊, 2026-09-06, after a
            // walk that waited nineteen minutes for a fix on a set the band accepted as fresh).
            // Recorded on EVERY path, not only this one — see the failure branches below. A run
            // that reports "Build done" and leaves a four-day-old set behind is the fault this
            // whole round exists to stop (白い熊, 2026-09-06), and the panel could not tell the
            // difference because nothing wrote down what had actually been produced.
            PanelSay.set(ctx.variables, "${prefix}PgnssResult", plain(result.summary))
            // Cleared only by a run that really did rebuild. See the failure paths.
            ctx.variables.set("${prefix}PgnssAlert", "")
            ctx.variables.set("${prefix}PgnssAlert${PanelSay.SHOWN}", "")
            store?.let { ctx.variables.set(it, result.summary) }
            recordHistory(outDir, built(result), ctx.logger)
            ctx.variables.set("${prefix}PgnssWindow", windowOf(result))
            // THE ALMANAC'S OWN AGE, said where it can be acted on.
            //
            // It decides which satellites the band looks for and roughly where, and a stale one is
            // the difference between a fix in seconds and no fix at all — measured 2026-09-25, when
            // a three-day-old Galileo almanac put three satellites 2 227 km from where this set's
            // own ephemeris had them, against 96 km for a current one. Until now the age lived in a
            // note inside a summary, which is to say nowhere.
            val ages = result.almanacAgeDays
            // …AND THE DISTANCE BEHIND THE DATE. An age is a proxy; `0d/38 km` is the quantity it
            // was standing in for, measured against CODE's own orbits over the whole window
            // (see AlmanacCheck). A constellation whose almanac cannot be measured that way —
            // GLONASS is not Keplerian — keeps the bare age rather than borrowing another's number.
            val worstKm = result.almanacReadings.associate { it.system to it.worstKm }
            // Only the panel prints this, so it is written in the panel's language.
            ctx.variables.set(
                "${prefix}PgnssAlmanac",
                ages.entries.joinToString(" · ") { (k, v) ->
                    val km = worstKm[k]
                    PanelSay.shown(
                        if (km == null) PanelSay.almanacAge.of(k, v)
                        else PanelSay.almanacAgeKm.of(k, v, "%.0f".format(java.util.Locale.ROOT, km)),
                    )
                },
            )
            val stalest = ages.maxByOrNull { it.value }
            ctx.variables.set("${prefix}PgnssAlmanacDays", (stalest?.value ?: 0L).toString())
            // The date the watch is asked to beat: what the Galileo almanac in THIS set was
            // published on, which is the one whose staleness was measured to cost kilometres.
            val almanacHave = java.time.LocalDate.now(java.time.ZoneOffset.UTC)
                .minusDays(ages["galileo"] ?: 0L)
                .toString()
            ctx.variables.set("${prefix}PgnssAlmanacHave", almanacHave)
            // STALE MEANS A PUBLICATION WAS MISSED, not an age (白い熊, 2026-12-15). Galileo comes
            // out on Tuesdays and Fridays, so three or four days is the ordinary gap; GPS (Navcen)
            // daily; GLONASS (IAC) irregularly, weeks apart, so its age says nothing and only the
            // distance check below can speak for an almanac.
            val today = java.time.LocalDate.now(java.time.ZoneOffset.UTC)
            val galileoHave = java.time.LocalDate.parse(almanacHave)
            val missed = ages.filter { (k, v) ->
                when {
                    k.startsWith("galileo") -> GalileoAlmanacSchedule.missed(galileoHave, today)
                    k.startsWith("gps") -> v > PgnssSources.ALMANAC_STALE_DAYS
                    else -> false
                }
            }
            val expected = GalileoAlmanacSchedule.expected(galileoHave, today).toString()
            if (missed.isNotEmpty()) {
                val which = missed.entries.joinToString(", ") { (k, v) -> "$k ${v} days old" }
                // A WARNING, never a refusal: a stale almanac still beats none (2026-08-29).
                PanelSay.set(
                    ctx.variables, "${prefix}PgnssAlert",
                    PanelSay.alertAlmanacStale.of(
                        missed.entries.map { (k, v) -> PanelSay.almanacDaysOld.of(k, v) }.joinLoc(", "),
                        AlmanacWatch.EVERY_MINUTES,
                        expected,
                    ),
                )
                GnssForecastReminder.staleAlmanac(ctx.app, which, almanacHave, expected)
            } else {
                // A CURRENT ALMANAC CAN STILL BE A BAD ONE, and only the distance can say so.
                // The age gate above would pass a same-day file that places a satellite wrongly —
                // which is precisely the failure it was built to catch, arriving by another door.
                AlmanacCheck.complaint(result.almanacReadings)?.let { complaint ->
                    val loud = result.almanacReadings.any { it.loud }
                    PanelSay.set(
                        ctx.variables, "${prefix}PgnssAlert",
                        PanelSay.alertAlmanacBad.of(
                            if (loud) PanelSay.almanacWrong else PanelSay.almanacOff,
                            complaint,
                        ),
                    )
                    if (loud) GnssForecastReminder.staleAlmanac(ctx.app, complaint, almanacHave, expected)
                }
            }
            ctx.logger("Huawei predicted ephemeris: ${result.summary}")
            for (note in result.notes) ctx.logger("  $note")
            // The next build is planned from this one (and from the watch's next take).
            com.opentasker.core.huawei.GnssRebuildSchedule.built(ctx.app)
            return ActionResult.Success
        } catch (cancelled: PgnssCancelledException) {
            // The panel prints a result only under a finished hand-over, so this one is never shown:
            // its twin carries the same words, and is written so that it cannot go stale.
            PanelSay.set(
                ctx.variables, "${prefix}PgnssResult",
                plain("NOT REBUILT — cancelled at step ${panel.step}"),
            )
            recordHistory(outDir, "NOT REBUILT · cancelled at step ${panel.step}", ctx.logger)
            PanelSay.set(
                ctx.variables, "${prefix}PgnssAlert",
                PanelSay.alertCancelled.of(PanelSay.notRebuilt(HuaweiGnssAction.NOT_REBUILT), panel.step),
            )
            return panel.fail(store, panel.step, PanelSay.whyCancelled)
        } catch (timeout: TimeoutCancellationException) {
            val why = PanelSay.whyGaveUp.of(
                MAX_RUN_MS / 60_000,
                panel.phase.ifEmpty { null }?.let(::plain) ?: PanelSay.noProgress,
            )
            if (announceFailure) GnssForecastReminder.buildFailed(ctx.app, why.en)
            return panel.fail(store, panel.step, why)
        } catch (stopped: CancellationException) {
            // The engine or the user stopped the task. Propagate: a coroutine that swallows its own
            // cancellation goes on running as though nothing happened. The `finally` below is what
            // actually matters, and it must not hop dispatchers to do its work.
            throw stopped
        } catch (error: Throwable) {
            val why = error.message ?: error::class.java.simpleName
            PanelSay.set(ctx.variables, "${prefix}PgnssResult", plain("NOT REBUILT — $why"))
            recordHistory(outDir, "NOT REBUILT · $why", ctx.logger)
            // The loud one. A build that fails leaves the PREVIOUS set on disk and the band goes on
            // being served it — which is exactly how a set from 2026-09-02 survived four days of
            // runs whose panel read "Build done" (白い熊, 2026-09-06). Silence here is the bug.
            PanelSay.set(
                ctx.variables, "${prefix}PgnssAlert",
                PanelSay.alertFailed.of(PanelSay.notRebuilt(HuaweiGnssAction.NOT_REBUILT), why),
            )
            // …and loud where it will actually be SEEN. The banner above is inside a panel; the
            // 2026-09-19 DNS failure sat in it unread for two days while the band's forecast ran
            // out underneath (白い熊, 2026-09-21).
            if (announceFailure) GnssForecastReminder.buildFailed(ctx.app, why)
            return panel.fail(store, panel.step, plain(why))
        } finally {
            // NonCancellable, for the reason spelled out in HuaweiSessionGuard: `withContext` calls
            // `ensureActive()` BEFORE it runs anything, so cleanup that hops dispatchers throws
            // instead of cleaning up once the coroutine has been cancelled — silently, when it is
            // wrapped in runCatching as cleanup usually is.
            withContext(NonCancellable) {
                // The copy lives HERE, not on the success path, because the success path is not
                // where 白い熊 leaves this action.
                //
                // Steps 3 and 4 are the band's, and the band refuses a new set for an hour after
                // taking one — so the ordinary end of a run is 白い熊 CANCELLING at step 3, which
                // threw the finished set away along with the rest of the run (白い熊, 2026-09-06).
                // The bytes exist the moment the build returns; anything after that is the band's
                // business and none of it can make the set less worth grading. NonCancellable is
                // what makes this survive the cancel that is the whole point of it.
                copyTo?.let { dest -> runCatching { copyOut(outDir, dest, ctx.logger) } }
                runCatching { wakeLock.release() }
                // The scratch is deleted every time, success or failure. There is no cache here on
                // purpose, and a 25 MB input left behind is one a future run might be tempted to
                // reuse — which is the whole failure this feature exists to stop.
                runCatching { workDir.deleteRecursively() }
            }
        }
    }

    /** `2026-09-14 07:59 → 2026-09-17 05:59 UTC` — the span the set's own blocks cover. */
    private fun windowOf(result: PgnssBuildResult): String =
        "${utc(PredictedSet.unixMillis(result.windowStartGps))} → " +
            "${utc(PredictedSet.unixMillis(result.windowEndGps))} UTC"

    private fun built(result: PgnssBuildResult): String = buildString {
        append("built · ${windowOf(result)} · ${result.files.size} files, ${result.bytes / 1024} KB")
        // THE ALMANAC BELONGS IN THE LOG TOO, because this is the line read after a bad walk.
        // Every 2026-09-25 built-log entry says "built · window · 6 files, 780 KB" and not one of
        // them could have told anyone that the morning's set went out on a three-day-old Galileo
        // almanac placing a satellite 2 227 km out. Now the line carries both numbers.
        val ages = result.almanacAgeDays
        if (ages.isNotEmpty()) {
            val km = result.almanacReadings.associate { it.system to it.worstKm }
            append(" · almanac ")
            append(
                ages.entries.joinToString(", ") { (k, v) ->
                    val d = km[k]
                    if (d == null) "$k ${v}d" else "$k ${v}d/%.0f km".format(d)
                },
            )
        }
    }

    private fun utc(millis: Long): String = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
        .apply { timeZone = java.util.TimeZone.getTimeZone("UTC") }
        .format(java.util.Date(millis))

    /**
     * One line per run, kept — what was produced and for which window, or why nothing was.
     *
     * **The question this exists to answer is asked afterwards.** On 2026-09-13 白い熊's band got no
     * fix at all and on the 14th, on a freshly built set, it took three minutes; the first thing
     * worth knowing was what window the band had actually been holding on the 13th, and nothing
     * could say. `PgnssResult` and `PgnssSummary` are overwritten by the next run, so the state that
     * explains a bad walk is gone by the time the walk is discussed (白い熊, 2026-09-14).
     *
     * `0fa1a4a3` made "was it rebuilt at all" impossible to fake. This is the same fact one step
     * along: not whether a run rebuilt, but what every run left behind, in order.
     *
     * It lives beside the set rather than in a variable because a variable holds one value and this
     * is a series, and because everything in this folder except the six expiring files travels in
     * the app's own backup — so the history survives a phone.
     */
    private fun recordHistory(outDir: File, what: String, log: (String) -> Unit) {
        runCatching {
            outDir.mkdirs()
            val file = File(outDir, HISTORY_NAME)
            val stamp = utc(System.currentTimeMillis())
            val kept = if (file.isFile) file.readLines().takeLast(HISTORY_LINES - 1) else emptyList()
            file.writeText((kept + "$stamp UTC · $what").joinToString("\n", postfix = "\n"))
        }.onFailure { log("Huawei predicted ephemeris: could not write $HISTORY_NAME — ${it.message}") }
    }

    /**
     * The four steps and ten variables of `docs/huawei-pgnss-progress-contract.md`.
     *
     * Steps 3 (On the band) and 4 (Transferred) belong to `huawei.gnss` and stay `wait` here; this
     * action never moves them, and it never moves a step backwards either.
     */
    internal class Panel(private val ctx: ActionContext, private val prefix: String) {
        private val startedAt = System.currentTimeMillis()
        private val lines = ArrayDeque<String>()

        /** 1 = download, 2 = build. Read by the failure path to mark the right step `fail`. */
        var step: Int = 1
            private set
        var phase: String = ""
            private set

        private var detail = ""
        private var done = 0
        private var total = 0
        private var fraction = 0.0
        private var bytes = 0L
        private var lastPublish = 0L
        private var dirty = false
        private var finished = false

        /**
         * When the build last had something NEW to say — not when the panel last redrew.
         *
         * The difference is the whole point. `PgnssElapsed` has ticked on a clock since 2026-08-30
         * precisely so a long download does not read as a hang, and it was not enough: on
         * 2026-09-21 白い熊 watched `7/11` and one file name for ten minutes with the seconds
         * counting up beside them, and concluded — reasonably — that it was stuck. A clock that
         * moves while nothing else does proves the PANEL is alive; it says nothing about the BUILD.
         * This one does: it is how long the build itself has been silent.
         */
        private var lastProgressAt = System.currentTimeMillis()

        fun start() {
            // The clock belongs to the RUN, not to this action. Steps 3 and 4 are served by
            // `huawei.gnss` in the same task, and it reads this to keep counting from where the
            // build left off instead of restarting the elapsed time at zero halfway through.
            set("PgnssStartedAt", startedAt.toString())
            both("PgnssFailed", NO_LOC)
            both("PgnssResult", NO_LOC)
            set("PgnssLog", "")
            set("PgnssDetail", "")
            set("PgnssCount", "")
            set("PgnssEta", "")
            set("PgnssPct", "0")
            phase = PanelSay.tr("Starting")
            publishNow()
        }

        /**
         * A report from the build. Throttled to about two seconds, because every variable write
         * bumps a revision AND queues a Room upsert, and a scene `vars` change reloads the whole
         * WebView — a 25 MB download reporting every chunk would spend more time redrawing than
         * fetching.
         */
        @Synchronized
        fun publish(p: PgnssProgress) {
            val wanted = if (p.step == PgnssStep.DOWNLOAD) 1 else 2
            val advanced = wanted > step
            if (advanced) step = wanted
            // A blank phase is a report that had nothing new to say about it, not an instruction
            // to clear the line the panel is showing.
            if (p.phase.isNotEmpty()) phase = p.phase
            detail = p.detail
            done = p.done
            total = p.total
            // Clamped monotonic here as well as in the build's own reporter. Workers finish out of
            // order and a bar that goes backwards reads as a failure, so neither side is trusted to
            // be the only one that noticed.
            fraction = maxOf(fraction, p.fraction)
            bytes = p.bytes
            p.line?.let { line ->
                lines.addLast(line)
                while (lines.size > MAX_LOG_LINES) lines.removeFirst()
            }
            dirty = true
            lastProgressAt = System.currentTimeMillis()
            // A step boundary and a log line are worth the write immediately; a tick is not.
            if (advanced || p.line != null) publishNow() else throttled()
        }

        @Synchronized
        fun tick() {
            val now = System.currentTimeMillis()
            set("PgnssHeartbeat", now.toString())
            set("PgnssElapsed", hms((now - startedAt) / 1000))
            eta()?.let { set("PgnssEta", it) }
            // HOW LONG THE BUILD HAS BEEN SILENT, which is the question "is it stuck?" actually asks.
            //
            // Blank until it is worth saying: a download reports every quarter-second while bytes
            // are arriving, so a few seconds of quiet is ordinary and a line that flickered on and
            // off would be worse than none. Past the threshold it is a server that has not answered
            // yet — GSSC and the IAC both take minutes on a bad evening — and naming the wait is
            // what separates that from a hang.
            val quiet = (now - lastProgressAt) / 1000
            set("PgnssQuiet", if (finished || quiet < QUIET_AFTER_SEC) "" else hms(quiet))
            if (dirty) throttled()
        }

        @Synchronized
        fun finish(result: PgnssBuildResult) {
            step = 2
            finished = true
            phase = PanelSay.tr("Built")
            detail = ""
            fraction = 1.0
            for (note in result.notes) {
                lines.addLast(note)
                while (lines.size > MAX_LOG_LINES) lines.removeFirst()
            }
            both("PgnssResult", plain(result.summary))
            publishNow()
            // After publishNow, not before: it writes PgnssSteps and PgnssEta itself, and setting
            // them first left the finished run showing step 2 still running.
            set("PgnssEta", "")
        }

        /** As [fail], for a reason that has no wording of ours — an exception's own message. */
        fun fail(store: String?, atStep: Int, why: String): ActionResult = fail(store, atStep, plain(why))

        /**
         * [said] is the reason in every language. Its English is what is matched, logged, stored
         * and returned; the panel's language goes only into the display twin of `PgnssFailed`.
         */
        @Synchronized
        fun fail(store: String?, atStep: Int, said: Loc): ActionResult {
            val why = said.en
            val steps = List(4) { i ->
                when {
                    i + 1 < atStep -> "done"
                    i + 1 == atStep -> "fail"
                    else -> "wait"
                }
            }
            set("PgnssSteps", steps.joinToString(","))
            both(
                "PgnssFailed",
                Loc(
                    "${STEP_NAMES[atStep - 1]}: $why",
                    PanelSay.failedAt.of(PanelSay.steps[atStep - 1], said).ja,
                    PanelSay.failedAt.of(PanelSay.steps[atStep - 1], said).cs,
                ),
            )
            set("PgnssEta", "")
            set("PgnssPhase", PanelSay.tr("Failed"))
            set("PgnssElapsed", hms((System.currentTimeMillis() - startedAt) / 1000))
            lines.addLast(why)
            while (lines.size > MAX_LOG_LINES) lines.removeFirst()
            set("PgnssLog", lines.joinToString("\n"))
            store?.let { ctx.variables.set(it, why) }
            ctx.logger("Huawei predicted ephemeris failed: $why")
            return ActionResult.Failure(why)
        }

        private fun throttled() {
            val now = System.currentTimeMillis()
            if (now - lastPublish < THROTTLE_MS) return
            publishNow()
        }

        private fun publishNow() {
            lastPublish = System.currentTimeMillis()
            dirty = false
            // A HEARTBEAT, so the panel can tell a live run from a corpse.
            //
            // The panel is a window onto variables and nothing clears them, so after a run was
            // force-stopped it opened showing "3m 4s · Downloading WUM0MGX…" from a build that had
            // not existed for hours (白い熊, 2026-08-30). Clearing the variables when the panel
            // opens is the wrong fix — the whole point is that it can be closed and come back to a
            // run in progress. A timestamp settles it without either side knowing about the other:
            // progress is shown only while this keeps moving, and a killed process stops moving by
            // definition.
            set("PgnssHeartbeat", System.currentTimeMillis().toString())
            set("PgnssSteps", List(4) { i ->
                when {
                    i + 1 < step || (finished && i + 1 == step) -> "done"
                    i + 1 == step -> "run"
                    else -> "wait"
                }
            }.joinToString(","))
            set("PgnssPhase", phase)
            set("PgnssDetail", detail)
            set("PgnssCount", if (total > 0) "$done/$total" else "")
            // Scaled to BUILD_CEILING: steps 3 and 4 are the band's, and a bar that reads 100 %
            // while it is still waiting for 白い熊 to press Update is simply lying.
            set("PgnssPct", (fraction * BUILD_CEILING * 100).toInt().coerceIn(0, 100).toString())
            set("PgnssElapsed", hms((System.currentTimeMillis() - startedAt) / 1000))
            set("PgnssLog", lines.joinToString("\n"))
            eta()?.let { set("PgnssEta", it) }
        }

        /**
         * Time left, or null while it would be a guess.
         *
         * The contract asks for it to stay blank until it can be honest, so nothing is offered
         * until a twentieth of the run is behind us — before that the elapsed time is dominated by
         * whichever host answered first and the extrapolation is nonsense.
         */
        private fun eta(): String? {
            if (fraction < 0.05) return null
            val elapsed = System.currentTimeMillis() - startedAt
            val remaining = (elapsed / fraction - elapsed).toLong()
            if (remaining <= 0 || remaining > 6 * 3600_000L) return null
            return hms(remaining / 1000)
        }

        private fun set(name: String, value: String) = ctx.variables.set("$prefix$name", value)

        /** A matched variable and its display twin, written together — see [PanelSay.set]. */
        private fun both(name: String, loc: Loc) = PanelSay.set(ctx.variables, "$prefix$name", loc)

        /** Elapsed, time left and quiet are only shown, so they are in the panel's language. */
        private fun hms(sec: Long) = PanelSay.shown(PanelSay.duration(sec))
    }

    internal companion object {
        /** The store `huawei.gnss` reads by default. */
        const val DEFAULT_DIR = "gnss"

        /** The kept series: what every run produced, in order. Written beside the set it describes. */
        const val HISTORY_NAME = "built-log.txt"

        /** Months of daily rebuilds, and a few kilobytes. Long enough that a window is still in it. */
        const val HISTORY_LINES = 400

        /** Enough to see what happened, few enough to stay readable on a phone panel. */
        const val MAX_LOG_LINES = 26

        /**
         * How much of the progress bar the download and the build are allowed to fill.
         *
         * The rest belongs to `huawei.gnss` — telling the band, and the transfer itself. Measured
         * rather than chosen: the build is about ten minutes and the band's part is under one.
         */
        const val BUILD_CEILING = 0.9

        /** The contract's four steps, for a failure message that names the one that broke. */
        val STEP_NAMES = listOf("Download", "Build", "On the watch", "Transferred")

        /**
         * The action's own ceiling, below `TaskRunner`'s budget so this one is what fires.
         *
         * A full run used to be about six minutes of downloading — 368 s for 21.3 MB measured
         * 2026-08-30, 299 s of it the BeiDou orbits over Wuhan's FTP at 18 KB/s. Taking those from
         * IGN's mirror instead cut that leg from minutes to seconds, so the download is no longer
         * the long pole; the solve is.
         *
         * Fifty-five minutes stays anyway, and deliberately. The budget exists for the fits, which
         * are the part that cannot be made fast, and the alternative to a generous one is an action
         * killed mid-fit with nothing to say for itself.
         */
        const val MAX_RUN_MS = 55 * 60_000L

        /** Just above [MAX_RUN_MS]: the lock must outlive the work and nothing else. */
        const val WAKE_LOCK_MS = MAX_RUN_MS + 60_000L

        const val WAKE_LOCK_TAG = "shiroikuma:pgnss"

        /** About two seconds, as the contract says. */
        const val THROTTLE_MS = 2_000L

        /**
         * Quiet shorter than this is ordinary and is not reported.
         *
         * Twelve seconds: long enough that the gaps between chunks of a slow transfer never trip it
         * — a download reports four times a second while bytes are moving — and short enough that
         * 白い熊 learns a server has gone silent long before it looks like a hang.
         */
        const val QUIET_AFTER_SEC = 12L

        /** The elapsed clock's own tick. Same cadence, so the two never fight for the store. */
        const val TICK_MS = 2_000L

        /** Below this the build is refused unless `force` is set. Charging is never required. */
        const val MIN_BATTERY_PERCENT = 20

        val TRUE_WORDS = setOf("1", "true", "yes", "on")

        /** Percent, or -1 when the sticky battery broadcast says nothing. */
        fun batteryPercent(app: Context): Int {
            val battery = app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            return if (level >= 0 && scale > 0) level * 100 / scale else -1
        }
    }

    /**
     * Copy the finished set somewhere a grader can read it, under its own datetime stamp.
     *
     * Stamped rather than overwritten because the whole point is comparing one day's set against
     * another's: a run that replaced yesterday's would destroy the only evidence of what changed.
     * Failures are logged and never thrown — a diagnostic copy must not fail a build that
     * succeeded.
     */
    private fun copyOut(outDir: java.io.File, dest: String, logger: (String) -> Unit) {
        runCatching {
            val stamp = java.text.SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", java.util.Locale.US)
                .format(java.util.Date())
            val target = java.io.File(dest.trim(), "pgnss_$stamp")
            target.mkdirs()
            var n = 0
            var bytes = 0L
            outDir.listFiles()?.sortedBy { it.name }?.forEach { f ->
                if (!f.isFile) return@forEach
                f.copyTo(java.io.File(target, f.name), overwrite = true)
                n++
                bytes += f.length()
            }
            // A note beside the bytes saying WHEN the set they came from was built.
            //
            // The copy runs even when the build was cancelled or failed, which is what makes it
            // useful — and also what makes it treacherous: it will happily copy a set from four
            // days ago and look exactly like a fresh one. The window is in the files themselves,
            // so writing it down costs nothing and settles the question the moment the folder is
            // opened (白い熊, 2026-09-06 — two runs whose copies turned out to be the same corpse).
            val window = runCatching {
                java.io.File(target, "HW_PGNSS_GPS").inputStream().use { input ->
                    val head = ByteArray(4)
                    if (input.read(head) != 4) null else {
                        val gps = (head[0].toLong() and 0xFF) or ((head[1].toLong() and 0xFF) shl 8) or
                            ((head[2].toLong() and 0xFF) shl 16) or ((head[3].toLong() and 0xFF) shl 24)
                        val ms = (gps - 18L + 315_964_800L) * 1000L
                        val f = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm 'UTC'", java.util.Locale.US)
                        f.timeZone = java.util.TimeZone.getTimeZone("UTC")
                        f.format(java.util.Date(ms))
                    }
                }
            }.getOrNull() ?: "unknown"
            val age = "copied ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
                .format(java.util.Date())} · window starts $window"
            runCatching { java.io.File(target, "built.txt").writeText(age + "\n") }
            logger("Huawei predicted ephemeris: copied $n file(s), $bytes B to ${target.absolutePath} · $age")
        }.onFailure { logger("Huawei predicted ephemeris: could not copy the set out — ${it.message}") }
    }
}
