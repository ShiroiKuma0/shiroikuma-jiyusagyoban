package com.sysadmindoc.ruledeck.core.time

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import com.sysadmindoc.ruledeck.core.engine.RunTrace
import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.ZonedDateTime

/**
 * 白い熊's own time zone: the zone that was in force where 白い熊 was, instant by instant.
 *
 * 健康 turns stored instants into clock times and dates — is this sleep a night (midpoint between
 * 21:00 and 09:00), which morning does it belong to, which day do these steps count for. Read in the
 * phone's PRESENT zone, a journey rewrites the whole past: on 2026-12-06 in Bali every night slept at
 * home had its midpoint at ten in the morning, was filed as a nap, and the night table stood empty
 * beside its ratings. A night is judged in the zone it was slept in.
 *
 * The record of zones is stitched from
 * - the **home zone** — what held before the first recorded change (`%Health_HomeZone`, default
 *   [DEFAULT_HOME]);
 * - **changes entered by hand** — `%Health_ZoneChanges`, one per line, `yyyy-MM-dd HH:mm Zone/Id`, the
 *   time read in the zone that line switches TO (that is what the phone's clock showed);
 * - **changes the app saw itself** — a line whenever the phone's zone differs from the last one known.
 *
 * One zone object that carries all of this would be the neat way, and the JDK allows it (a
 * `ZoneRulesProvider`); Android keeps that class out of reach of apps — tried 2026-12-06, the phone
 * answered `NoSuchMethodError`. So the screens pass a TOKEN around instead, [MARK], exactly where they
 * used to pass `ZoneId.systemDefault()`, and every place that turns an instant into a clock time asks
 * [atOwn], which resolves the token to the zone that held at that instant. A real zone handed to
 * [atOwn] is used as it is, so tests and callers with a zone of their own are untouched.
 *
 * **Never hand [MARK] to java.time directly** — it is an offset no place on earth has, and a time
 * formatted with it is eighteen hours out. Use [atOwn], [present] or [offsetOf].
 *
 * What talks to a device (the watch's clock, a sync window) keeps using the phone's real zone.
 */
object OwnZone {
    /** The token: “the zone that held at the instant in question”. An offset no place has, so a leak is seen at once. */
    val MARK: ZoneId = ZoneOffset.ofHoursMinutesSeconds(-17, -59, -59)
    const val DEFAULT_HOME = "Europe/Prague"
    const val VAR_HOME = "Health_HomeZone"
    const val VAR_CHANGES = "Health_ZoneChanges"
    private const val PREFS = "own_zone"
    private const val KEY_SEEN = "seen"

    /** One change: from [atMs] on, [zone] holds. */
    data class Change(val atMs: Long, val zone: ZoneId)

    private class Record(val home: ZoneId, val changes: List<Change>)

    @Volatile private var appContext: Context? = null
    @Volatile private var record: Record? = null
    @Volatile private var recordReadAt = 0L
    @Volatile private var notedSystem: String? = null
    @Volatile private var announced = false

    /** Called once from the application: remembers the context and listens for zone changes. */
    fun init(context: Context) {
        val app = context.applicationContext
        appContext = app
        runCatching {
            app.registerReceiver(
                object : BroadcastReceiver() {
                    override fun onReceive(c: Context?, i: Intent?) = noteSystemZone()
                },
                IntentFilter(Intent.ACTION_TIMEZONE_CHANGED),
            )
        }
        noteSystemZone()
    }

    /** What the screens pass around in place of the phone's zone. See [MARK]. */
    fun id(): ZoneId {
        noteSystemZone()
        if (!announced && appContext != null) {
            announced = true
            RunTrace.line("own-zone: " + describe().replace("\n", " → "))
        }
        return MARK
    }

    /** [zone] itself, or — for the token — the zone that held at [ms]. */
    fun real(zone: ZoneId, ms: Long): ZoneId = if (zone == MARK) zoneAt(ms) else zone

    /** The zone that held at [ms]. */
    fun zoneAt(ms: Long): ZoneId = record().let { r -> zoneIn(r.home, r.changes, ms) }

    /** The offset from UTC of [zone] at [ms], in milliseconds — for day arithmetic. */
    fun offsetOf(zone: ZoneId, instant: Instant): ZoneOffset = real(zone, instant.toEpochMilli()).rules.getOffset(instant)

    /**
     * The zone a local date and time belongs to: the newest stretch of the record in which that
     * wall-clock time really occurred. (An hour that occurred twice — flown westwards — goes to the
     * later stretch; one that never occurred falls to the zone of the present.)
     */
    fun zoneOfLocal(local: LocalDateTime): ZoneId {
        val r = record()
        val zones = (listOf(r.home) + r.changes.map { it.zone }).asReversed()
        return zones.firstOrNull { z -> zoneIn(r.home, r.changes, local.atZone(z).toInstant().toEpochMilli()).id == z.id }
            ?: zones.first()
    }

    /** The record as text, oldest first — for a readout. */
    fun describe(): String {
        val f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        val r = record()
        return (listOf("… ${r.home.id}") + r.changes.map {
            "${f.format(Instant.ofEpochMilli(it.atMs).atZone(it.zone))} ${it.zone.id}"
        }).joinToString("\n")
    }

    /** Pure: the zone at [ms] under a given record. */
    fun zoneIn(home: ZoneId, changes: List<Change>, ms: Long): ZoneId =
        changes.lastOrNull { it.atMs <= ms }?.zone ?: home

    private fun record(): Record {
        // Asked at every conversion of an instant; the sources are read again at most every two seconds.
        val now = System.nanoTime() / 1_000_000L
        record?.let { if (now - recordReadAt < 2_000L) return it }
        val home = home()
        return Record(home, changes(home, handLines(), seenLines())).also {
            record = it
            recordReadAt = now
        }
    }

    private fun home(): ZoneId =
        variable(VAR_HOME)?.let { runCatching { ZoneId.of(it) }.getOrNull() } ?: ZoneId.of(DEFAULT_HOME)

    private fun handLines(): String = variable(VAR_CHANGES).orEmpty()

    private fun seenLines(): String =
        appContext?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)?.getString(KEY_SEEN, "").orEmpty()

    private fun variable(name: String): String? =
        runCatching { PersistentGlobalScope.snapshotAll()[name] }.getOrNull()
            ?.trim()?.takeIf { it.isNotEmpty() && !it.startsWith("%") }

    /** The phone's zone differs from the last one on record → one more line, at this instant. */
    private fun noteSystemZone() {
        val app = appContext ?: return
        val system = ZoneId.systemDefault()
        // Asked at every use: the common case — nothing changed — must cost nothing.
        if (system.id == notedSystem) return
        val now = System.currentTimeMillis()
        val before: String
        synchronized(this) {
            notedSystem = system.id
            val home = home()
            before = zoneIn(home, changes(home, handLines(), seenLines()), now).id
            if (before == system.id) return
            val prefs = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val old = prefs.getString(KEY_SEEN, "").orEmpty()
            prefs.edit().putString(KEY_SEEN, (if (old.isBlank()) "" else old.trimEnd() + "\n") + "$now ${system.id}").apply()
            record = null
        }
        RunTrace.line("own-zone: the phone's zone is now ${system.id} (was $before)")
    }

    /**
     * Both sources as one list, oldest first; a line that changes nothing (the same zone as the one
     * before it) is dropped. Pure.
     *
     * @param hand lines `yyyy-MM-dd HH:mm Zone/Id`, the time in the zone named
     * @param seen lines `<epoch ms> Zone/Id`
     */
    fun changes(home: ZoneId, hand: String, seen: String): List<Change> {
        val f = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
        val all = ArrayList<Change>()
        hand.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.forEach { line ->
            runCatching {
                val zone = ZoneId.of(line.substringAfterLast(' ').trim())
                val at = LocalDateTime.parse(line.substringBeforeLast(' ').trim(), f).atZone(zone).toInstant().toEpochMilli()
                all += Change(at, zone)
            }
        }
        seen.lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { line ->
            runCatching { all += Change(line.substringBefore(' ').toLong(), ZoneId.of(line.substringAfter(' ').trim())) }
        }
        val out = ArrayList<Change>()
        var last = home.id
        for (c in all.sortedBy { it.atMs }) {
            if (c.zone.id == last) continue
            out += c
            last = c.zone.id
        }
        return out
    }
}

/** This instant on the clock of the place 白い熊 was in then; a real [zone] is used as it is. */
fun Instant.atOwn(zone: ZoneId): ZonedDateTime = atZone(OwnZone.real(zone, toEpochMilli()))

/** This local date and time as an instant, in the zone it was lived in; a real [zone] is used as it is. */
fun LocalDateTime.atOwn(zone: ZoneId): ZonedDateTime = atZone(if (zone == OwnZone.MARK) OwnZone.zoneOfLocal(this) else zone)

/** For “now” and “today”: the token is the phone's present zone. */
fun ZoneId.present(): ZoneId = if (this == OwnZone.MARK) ZoneId.systemDefault() else this
