package com.sysadmindoc.ruledeck.standby

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class KanjiClockVariablesTest {
    private fun at(hour: Int, minute: Int, battery: Int = 74, charging: Boolean = false) =
        StandbyKanji.variables(LocalDateTime.of(2026, 12, 28, hour, minute), battery, charging)

    /** What the tasks had stored on the phone on 2026-12-28 at 12:39 with 74 % — read from the export. */
    @Test fun `the step stores what the tasks stored`() {
        val expected = linkedMapOf(
            "DT_Hourn" to "〇",
            "DT_Hourhybrid" to "〇時",
            "DT_Minuten" to "三十九",
            "DT_Hoursn" to "〇時",
            "DT_Minutesn" to "三十九分",
            "DT_Timen" to "〇時三十九分",
            "DT_Ampmn" to "午後",
            "DT_Dayn" to "二十八",
            "DT_Monthn" to "十二",
            "DT_Erayearn" to "令和八年",
            "DT_Weekshort" to "月",
            "DT_Weekdayn" to "月曜日",
            "DT_Daten" to "十二月二十八日",
            "DT_Monthline" to "十二月",
            "DT_Dayline" to "二十八日",
            "ST_Batt" to "七割四分",
            "ST_BattShort" to "七四",
            "ST_BattChg" to "",
        )
        assertEquals(expected, at(12, 39))
        assertEquals(expected.keys.toList(), at(12, 39).keys.toList())
    }

    @Test fun `midnight and noon have their names only at the full and the half hour`() {
        assertEquals("正子丁度", at(0, 0)["DT_Timen"])
        assertEquals("午前", at(0, 0)["DT_Ampmn"])
        assertEquals("〇時", at(0, 0)["DT_Hourhybrid"])
        assertEquals("〇", at(0, 0)["DT_Minuten"])
        assertEquals("正午半", at(12, 30)["DT_Timen"])
        assertEquals("午後", at(12, 30)["DT_Ampmn"])
        assertEquals("〇時一分", at(12, 1)["DT_Timen"])
    }

    @Test fun `eleven is a bare number for the widgets and an hour for the clock`() {
        val v = at(23, 5)
        assertEquals("十一", v["DT_Hourn"])
        assertEquals("十一", v["DT_Hourhybrid"])
        assertEquals("十一時", v["DT_Hoursn"])
        assertEquals("十一時五分", v["DT_Timen"])
        assertEquals("十時", at(10, 5)["DT_Hourhybrid"])
    }

    @Test fun `the battery in its long and short text, and the charger`() {
        fun batt(percent: Int) = at(9, 9, percent).let { it["ST_Batt"] to it["ST_BattShort"] }
        assertEquals("全" to "全", batt(100))
        assertEquals("七割" to "七割", batt(70))
        assertEquals("五分" to "五", batt(5))
        assertEquals("〇分" to "〇", batt(0))
        assertEquals("一割五分" to "一五", batt(15))
        assertEquals("充電", at(9, 9, charging = true)["ST_BattChg"])
    }
}
