package com.sysadmindoc.ruledeck.standby

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StandbyFlashBeatTest {
    @Test
    fun whileTheFrameFlashesTheTimerComesAtEveryHalfFlash() {
        assertEquals(1_005L, flashBeatMs(elapsedMs = 0, flashing = true, apps = 1))
        assertEquals(605L, flashBeatMs(elapsedMs = 12_400, flashing = true, apps = 3))
    }

    @Test
    fun afterTheFlashingOnlyTheTurnsOfSeveralAppsAreKept() {
        // Turns change at every sixth half flash: 60 s, 66 s, 72 s after the newest notification.
        assertEquals(6_005L, flashBeatMs(elapsedMs = 60_000, flashing = false, apps = 2))
        assertEquals(1_005L, flashBeatMs(elapsedMs = 65_000, flashing = false, apps = 2))
    }

    @Test
    fun withOneAppAndNoFlashingTheTimerEnds() {
        assertNull(flashBeatMs(elapsedMs = 60_000, flashing = false, apps = 1))
    }
}
