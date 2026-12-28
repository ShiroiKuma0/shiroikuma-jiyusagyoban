package com.sysadmindoc.ruledeck.core.contexts

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SecondTickDemandTest {
    @Test fun `the tick of every second goes to the condition that names it`() {
        assertTrue(CalendarSunContextEvents.wantsSeconds("sec_tick"))
        assertTrue(CalendarSunContextEvents.wantsSeconds(" SEC_TICK "))
    }

    @Test fun `a condition that names no event takes every event, as before`() {
        assertTrue(CalendarSunContextEvents.wantsSeconds(null))
        assertTrue(CalendarSunContextEvents.wantsSeconds(""))
        assertTrue(CalendarSunContextEvents.wantsSeconds("  "))
    }

    @Test fun `no other condition is woken every second`() {
        listOf("minute", "clock_tick", "tick", "broadcast", "hardware_key", "notification", "calendar", "sunrise", "sun_tick")
            .forEach { assertFalse(it, CalendarSunContextEvents.wantsSeconds(it)) }
    }
}
