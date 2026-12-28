package com.sysadmindoc.ruledeck.core.contexts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Test

class EventRouteTest {
    @Test fun `every time event is served by the one clock`() {
        listOf("minute", "clock", "clock_tick", "tick", "sun_tick", "sec_tick", "sunrise", "sunset", "calendar", " MINUTE ")
            .forEach { assertEquals(it, EventRoute.TICK, EventRoute.of(it)) }
    }

    @Test fun `the events 白い熊's profiles wait for each have one source`() {
        assertEquals(EventRoute.HARDWARE_KEY, EventRoute.of("hardware_key"))
        assertEquals(EventRoute.BROADCAST, EventRoute.of("broadcast"))
        assertEquals(EventRoute.APP_FOREGROUND, EventRoute.of("app_foreground"))
        assertEquals(EventRoute.NOTIFICATION, EventRoute.of("notification"))
        assertEquals(EventRoute.NOTIFICATION, EventRoute.of("notification_removed"))
        assertEquals(EventRoute.FILE, EventRoute.of("file"))
        assertEquals(EventRoute.BOOT, EventRoute.of("boot_completed"))
        assertEquals(EventRoute.FOLD, EventRoute.of("fold"))
        assertEquals(EventRoute.SHARE, EventRoute.of("share"))
        assertEquals(EventRoute.ORIENTATION, EventRoute.of("orientation"))
    }

    @Test fun `a condition without an event, or with one the table does not know, hears everything`() {
        listOf(null, "", "  ", "intent", "bluetooth", "package_added", "push", "incoming_call", "tile_clicked", "no_such_event")
            .forEach { assertNull(it, EventRoute.of(it)) }
    }

    @Test fun `the calendar is asked only for a condition that can fire on it`() {
        assertTrue(CalendarSunContextEvents.wantsCalendar("calendar"))
        assertTrue(CalendarSunContextEvents.wantsCalendar(null))
        listOf("minute", "sec_tick", "sunrise", "clock_tick").forEach { assertFalse(it, CalendarSunContextEvents.wantsCalendar(it)) }
    }

    @Test fun `the minute goes to clocks, intervals and the sun, not to seconds or the calendar`() {
        listOf("minute", "clock", "clock_tick", "tick", "sun_tick", "sunrise", "sunset", null, "")
            .forEach { assertTrue(it, CalendarSunContextEvents.wantsMinutes(it)) }
        listOf("sec_tick", "calendar").forEach { assertFalse(it, CalendarSunContextEvents.wantsMinutes(it)) }
    }

    @Test fun `the clock sleeps to the next minute, never long, and to the next second while seconds are wanted`() {
        assertEquals(515L, TickHub.sleepMs(nowMs = 120_500L, everySecond = true))
        assertEquals(1_015L, TickHub.sleepMs(nowMs = 121_000L, everySecond = true))
        assertEquals(5_000L, TickHub.sleepMs(nowMs = 120_500L, everySecond = false))
        assertEquals(2_015L, TickHub.sleepMs(nowMs = 178_000L, everySecond = false))
        assertEquals(5_000L, TickHub.sleepMs(nowMs = 180_000L, everySecond = false))
    }
}
