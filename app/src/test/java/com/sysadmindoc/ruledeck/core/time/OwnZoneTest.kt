package com.sysadmindoc.ruledeck.core.time

import com.sysadmindoc.ruledeck.ui.charts.SleepShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant
import java.time.ZoneId

class OwnZoneTest {
    private val home = ZoneId.of("Europe/Prague")
    private val hand = "2026-12-05 19:20 Asia/Makassar"
    private fun local(iso: String, seen: String = ""): String {
        val at = Instant.parse(iso)
        return at.atZone(OwnZone.zoneIn(home, OwnZone.changes(home, hand, seen), at.toEpochMilli())).toLocalDateTime().toString()
    }

    @Test fun aNightAtHomeKeepsItsHomeClock() {
        // Midpoint 03:00 CET; read in Bali it was 10:00 and the night was filed as a nap.
        assertEquals("2026-11-30T03:00", local("2026-11-30T02:00:00Z"))
        val minute = 3 * 60
        assertTrue(SleepShape.isNightMidpoint(minute))
        assertFalse(SleepShape.isNightMidpoint(10 * 60))
    }

    @Test fun summerTimeAtHomeIsKept() {
        assertEquals("2026-07-01T04:00", local("2026-07-01T02:00:00Z"))
    }

    @Test fun theChangeIsAtTheMinuteGiven() {
        assertEquals("2026-12-05T12:19", local("2026-12-05T11:19:00Z"))
        assertEquals("2026-12-05T19:20", local("2026-12-05T11:20:00Z"))
        assertEquals("2026-12-06T03:00", local("2026-12-05T19:00:00Z"))
    }

    @Test fun aLineThatChangesNothingIsDropped() {
        val seen = "${Instant.parse("2026-12-06T05:00:00Z").toEpochMilli()} Asia/Makassar"
        assertEquals(1, OwnZone.changes(home, hand, seen).size)
    }

    @Test fun theWayHomeIsSeenByItself() {
        val seen = "${Instant.parse("2026-12-20T10:00:00Z").toEpochMilli()} Europe/Prague"
        assertEquals("2026-12-20T17:59", local("2026-12-20T09:59:00Z", seen))
        assertEquals("2026-12-20T11:00", local("2026-12-20T10:00:00Z", seen))
        assertEquals("2027-07-01T04:00", local("2027-07-01T02:00:00Z", seen))
    }

    @Test fun aRealZoneIsUsedAsItIs() {
        val tokyo = ZoneId.of("Asia/Tokyo")
        assertEquals("2026-11-30T11:00", Instant.parse("2026-11-30T02:00:00Z").atOwn(tokyo).toLocalDateTime().toString())
        assertEquals(tokyo, tokyo.present())
    }

    @Test fun theTokenIsResolvedPerInstant() {
        // No variables and no record here: the home zone throughout.
        assertEquals("2026-11-30T03:00", Instant.parse("2026-11-30T02:00:00Z").atOwn(OwnZone.MARK).toLocalDateTime().toString())
        assertEquals("2026-07-01T04:00", Instant.parse("2026-07-01T02:00:00Z").atOwn(OwnZone.MARK).toLocalDateTime().toString())
        assertEquals(ZoneId.systemDefault(), OwnZone.MARK.present())
    }
}
