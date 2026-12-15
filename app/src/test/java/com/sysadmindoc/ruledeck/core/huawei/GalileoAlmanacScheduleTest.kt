package com.sysadmindoc.ruledeck.core.huawei

import com.opentasker.core.huawei.AlmanacWatch
import com.sysadmindoc.ruledeck.core.huawei.pgnss.GalileoAlmanacSchedule
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * GSSC publishes the Galileo almanac on Tuesdays and Fridays (measured 2026-12-15). An almanac is
 * stale when a due publication is missing — never for the ordinary three or four days between two.
 */
class GalileoAlmanacScheduleTest {

    private fun d(s: String) = LocalDate.parse(s)

    @Test
    fun `the gap between two publications is not stale`() {
        // 2026-12-11 is a Friday, 2026-12-15 a Tuesday.
        assertFalse(GalileoAlmanacSchedule.missed(d("2026-12-11"), d("2026-12-12")))
        assertFalse(GalileoAlmanacSchedule.missed(d("2026-12-11"), d("2026-12-14")))
        // Tuesday itself: the file may come later in the day.
        assertFalse(GalileoAlmanacSchedule.missed(d("2026-12-11"), d("2026-12-15")))
        // Wednesday without Tuesday's file: missed.
        assertTrue(GalileoAlmanacSchedule.missed(d("2026-12-11"), d("2026-12-16")))
    }

    @Test
    fun `the next publication is the first due day not yet over`() {
        assertEquals(d("2026-12-15"), GalileoAlmanacSchedule.expected(d("2026-12-11"), d("2026-12-15")))
        assertEquals(d("2026-12-15"), GalileoAlmanacSchedule.expected(d("2026-12-11"), d("2026-12-13")))
        // Tuesday's file missing on Wednesday: the next hope is Friday.
        assertEquals(d("2026-12-18"), GalileoAlmanacSchedule.expected(d("2026-12-11"), d("2026-12-16")))
        assertEquals(d("2026-12-18"), GalileoAlmanacSchedule.nextAfter(d("2026-12-15")))
    }

    @Test
    fun `the search lasts until the end of the publication after next`() {
        val now = d("2026-12-15").atTime(1, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
        // Next expected Tuesday 12-15, the one after Friday 12-18: searched until 12-19 00:00 UTC.
        val until = AlmanacWatch.untilMs("2026-12-11", now)
        assertEquals(d("2026-12-19").atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(), until)
    }
}
