package com.sysadmindoc.ruledeck.core.contexts

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.sysadmindoc.ruledeck.core.engine.EngineHeartbeat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId

object CalendarSunContextEvents {
    /**
     * [requestedEvent] is the event one profile condition waits for. The tick of every second goes
     * only to a condition that can fire on it: one that names `sec_tick`, or one that names no
     * event and takes them all. Until 1.7.5+002 it went to every event condition there is — sixty
     * of them on 白い熊's phone, one of which wanted it — and each of them carried it to the main
     * thread to drop it there: a third of that thread's time with the phone lying still.
     */
    fun events(app: Context, requestedEvent: String? = null): Flow<ContextEvent> = callbackFlow {
        val seconds = wantsSeconds(requestedEvent)
        // Seed with the CURRENT minute so a fresh subscription does NOT emit a sun_tick immediately — the
        // engine re-subscribes on every reloadProfiles (each bundle import, every profile.toggle, every Doze
        // wake / resurrect), and an immediate tick re-fired every minute-pulse profile for the current minute.
        // That double-fired 話す時計 (and the clock/battery ticks, invisibly) when a reload landed on :00/:30.
        // First sun_tick now waits for a real minute boundary — matching Tasker's "every N minutes".
        var lastMinute = System.currentTimeMillis() / MILLIS_PER_MINUTE
        val tickJob = launch(Dispatchers.IO) {
            // One-shot refresh on (re)subscription: updates per-minute consumers (the kanji clock, the
            // 電池線 battery line) immediately, but tagged refresh=true so interval profiles (everyMinutes>1,
            // e.g. 話す時計) ignore it and don't re-fire. Real minute boundaries below emit a normal sun_tick.
            val startMs = System.currentTimeMillis()
            buildCalendarEvent(app, startMs).forEach { trySend(it) }
            trySend(buildSunTick(startMs, refresh = true))
            while (isActive) {
                val now = System.currentTimeMillis()
                if (seconds) trySend(buildSecTick(now)) // per-second tick for sub-minute `interval` event profiles
                val minute = now / MILLIS_PER_MINUTE
                if (minute != lastMinute) {
                    lastMinute = minute
                    buildCalendarEvent(app, now).forEach { trySend(it) }
                    trySend(buildSunTick(now))
                    EngineHeartbeat.markTick(now)
                }
                delay(1_000)
            }
        }

        awaitClose { tickJob.cancel() }
    }

    /** Whether a condition waiting for [requestedEvent] can fire on the tick of every second. */
    internal fun wantsSeconds(requestedEvent: String?): Boolean =
        requestedEvent.isNullOrBlank() || requestedEvent.trim().equals("sec_tick", ignoreCase = true)

    internal fun buildCalendarEvent(app: Context, nowMs: Long): List<ContextEvent> {
        if (!hasCalendarPermission(app)) {
            return listOf(
                ContextEvent(
                    type = "event",
                    matched = false,
                    metadata = mapOf("event" to "calendar", "state" to "permission_denied"),
                ),
            )
        }
        val instances = runCatching { queryCalendarInstances(app, nowMs) }
            .getOrElse {
                return listOf(
                    ContextEvent(
                        type = "event",
                        matched = false,
                        metadata = mapOf("event" to "calendar", "state" to "query_error"),
                    ),
                )
            }
        return listOf(selectCalendarEvent(instances, nowMs))
    }

    internal fun selectCalendarEvent(
        instances: List<CalendarInstance>,
        nowMs: Long,
        beforeWindowMinutes: Int = DEFAULT_BEFORE_WINDOW_MINUTES,
        zone: ZoneId = ZoneId.systemDefault(),
    ): ContextEvent {
        val relevant = instances
            .map { it.withLocalAllDayBounds(zone) }
            .filter { it.endMs > nowMs && it.availability != "free" }
            .sortedBy { it.beginMs }
        val during = relevant.firstOrNull { it.beginMs <= nowMs && it.endMs > nowMs }
        if (during != null) {
            return ContextEvent(
                type = "event",
                matched = true,
                metadata = during.metadata(
                    state = "during",
                    nowMs = nowMs,
                ),
            )
        }

        val upcoming = relevant.firstOrNull {
            val minutesUntilStart = minutesBetween(nowMs, it.beginMs)
            minutesUntilStart in 0..beforeWindowMinutes
        }
        if (upcoming != null) {
            return ContextEvent(
                type = "event",
                matched = true,
                metadata = upcoming.metadata(
                    state = "upcoming",
                    nowMs = nowMs,
                ),
            )
        }

        return ContextEvent(
            type = "event",
            matched = false,
            metadata = mapOf("event" to "calendar", "state" to "idle"),
        )
    }

    internal fun buildSunTick(nowMs: Long, zone: ZoneId = ZoneId.systemDefault(), refresh: Boolean = false): ContextEvent {
        val local = Instant.ofEpochMilli(nowMs).atZone(zone)
        return ContextEvent(
            type = "event",
            matched = true,
            metadata = buildMap {
                put("event", "sun_tick")
                put("date", local.toLocalDate().toString())
                put("time", "%02d:%02d".format(local.hour, local.minute))
                put("zone", zone.id)
                // refresh tick (one-shot on subscription): every-minute consumers take it; interval
                // (everyMinutes>1) profiles ignore it so they don't re-fire on a reload.
                if (refresh) put("refresh", "true")
            },
        )
    }

    /**
     * The provider filters on the raw stored bounds, and an all-day row's are midnight UTC, up to
     * a day away from the local day it means. The window is a day wider on each side so that row
     * still comes back, and [selectCalendarEvent] decides against the local bounds.
     */
    internal fun instanceQueryWindow(nowMs: Long): LongRange =
        (nowMs - MILLIS_PER_MINUTE - MILLIS_PER_DAY)..(nowMs + DEFAULT_LOOKAHEAD_MILLIS + MILLIS_PER_DAY)

    /** Per-second tick carrying the epoch second, for sub-minute `interval` event profiles (the wakedance). */
    internal fun buildSecTick(nowMs: Long): ContextEvent = ContextEvent(
        type = "event",
        matched = true,
        metadata = mapOf("event" to "sec_tick", "epochSecond" to (nowMs / 1000).toString()),
    )

    private fun queryCalendarInstances(app: Context, nowMs: Long): List<CalendarInstance> {
        val window = instanceQueryWindow(nowMs)
        val uriBuilder = CalendarContract.Instances.CONTENT_URI.buildUpon()
        ContentUris.appendId(uriBuilder, window.first)
        ContentUris.appendId(uriBuilder, window.last)

        app.contentResolver.query(
            uriBuilder.build(),
            CALENDAR_PROJECTION,
            null,
            null,
            "${CalendarContract.Instances.BEGIN} ASC",
        ).use { cursor ->
            if (cursor == null) return emptyList()
            val items = mutableListOf<CalendarInstance>()
            while (cursor.moveToNext()) {
                items += CalendarInstance(
                    calendarName = sanitizeCalendarName(cursor.getString(0)),
                    calendarId = cursor.getLong(1),
                    beginMs = cursor.getLong(2),
                    endMs = cursor.getLong(3),
                    allDay = cursor.getInt(4) == 1,
                    availability = availabilityLabel(cursor.getInt(5)),
                )
            }
            return items
        }
    }

    /**
     * CalendarProvider stores all-day instance BEGIN/END as midnight-UTC epoch millis.
     * Comparing those raw values against local wall-clock time shifts every all-day
     * event by the zone offset (e.g. 19:00 the previous day in UTC-5), so convert the
     * bounds to local-midnight before windowing.
     */
    private fun CalendarInstance.withLocalAllDayBounds(zone: ZoneId): CalendarInstance {
        if (!allDay) return this
        return copy(
            beginMs = beginMs - zoneOffsetMillis(zone, beginMs),
            endMs = endMs - zoneOffsetMillis(zone, endMs),
        )
    }

    private fun zoneOffsetMillis(zone: ZoneId, atMs: Long): Long =
        zone.rules.getOffset(Instant.ofEpochMilli(atMs)).totalSeconds * 1_000L

    private fun CalendarInstance.metadata(state: String, nowMs: Long): Map<String, String> = buildMap {
        put("event", "calendar")
        put("state", state)
        // The producer re-emits a matching event every minute for as long as the window lasts.
        // Without a stable identity PulseEventContinuity treats each minute as a fresh pulse, so a
        // 60-minute meeting ran its enter task ~60 times - once per minute - and the shipped
        // meeting-mode template sets no cooldown to blunt it. Identity is the occurrence plus the
        // state, so "upcoming" and "during" still fire once each.
        put("eventId", "$calendarId:$beginMs:$state")
        put("calendar", calendarName)
        put("calendarId", calendarId.toString())
        put("allDay", allDay.toString())
        put("availability", availability)
        put("minutesUntilStart", minutesBetween(nowMs, beginMs).coerceAtLeast(0).toString())
        put("minutesUntilEnd", minutesBetween(nowMs, endMs).coerceAtLeast(0).toString())
    }

    private fun hasCalendarPermission(app: Context): Boolean =
        ContextCompat.checkSelfPermission(app, Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED

    private fun sanitizeCalendarName(value: String?): String =
        value.orEmpty().trim().take(MAX_CALENDAR_NAME_CHARS).ifBlank { "Calendar" }

    private fun availabilityLabel(value: Int): String = when (value) {
        CalendarContract.Events.AVAILABILITY_FREE -> "free"
        CalendarContract.Events.AVAILABILITY_TENTATIVE -> "tentative"
        else -> "busy"
    }

    private fun minutesBetween(startMs: Long, endMs: Long): Int =
        ((endMs - startMs) / MILLIS_PER_MINUTE).toInt()

    private val CALENDAR_PROJECTION = arrayOf(
        CalendarContract.Instances.CALENDAR_DISPLAY_NAME,
        CalendarContract.Instances.CALENDAR_ID,
        CalendarContract.Instances.BEGIN,
        CalendarContract.Instances.END,
        CalendarContract.Instances.ALL_DAY,
        CalendarContract.Instances.AVAILABILITY,
    )

    private const val MILLIS_PER_MINUTE = 60_000L
    private const val MILLIS_PER_DAY = 24L * 60L * MILLIS_PER_MINUTE
    private const val DEFAULT_LOOKAHEAD_MILLIS = MILLIS_PER_DAY
    private const val DEFAULT_BEFORE_WINDOW_MINUTES = 30
    private const val MAX_CALENDAR_NAME_CHARS = 80
}

data class CalendarInstance(
    val calendarName: String,
    val calendarId: Long,
    val beginMs: Long,
    val endMs: Long,
    val allDay: Boolean,
    val availability: String,
)
