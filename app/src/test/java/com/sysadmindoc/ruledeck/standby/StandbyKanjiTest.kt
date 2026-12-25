package com.sysadmindoc.ruledeck.standby

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

/**
 * The texts must be the ones the tasks `dt.calc.time`, `dt.calc.date` and `dt.batt` of the project
 * 「時間と日付」 produce; the expected values here were worked out from those tasks' actions.
 */
class StandbyKanjiTest {

    private fun at(hour: Int, minute: Int): StandbyKanji.Texts =
        StandbyKanji.texts(LocalDateTime.of(2026, 12, 24, hour, minute), 73)

    private fun on(year: Int, month: Int, day: Int): StandbyKanji.Texts =
        StandbyKanji.texts(LocalDateTime.of(year, month, day, 10, 54), 73)

    private fun battery(percent: Int): String =
        StandbyKanji.texts(LocalDateTime.of(2026, 12, 24, 10, 54), percent).battery

    @Test
    fun theReferenceMoment() {
        assertEquals(
            StandbyKanji.Texts(
                hour = "十時",
                minute = "五十四分",
                era = "令和八年",
                month = "十二月",
                day = "二十四日",
                weekday = "木曜日",
                battery = "七割三分",
            ),
            StandbyKanji.texts(LocalDateTime.of(2026, 12, 24, 10, 54), 73),
        )
    }

    @Test
    fun midnightAndNoonHaveTheirWordsAtTheFullAndTheHalfHourOnly() {
        assertEquals("正子", at(0, 0).hour)
        assertEquals("正子", at(0, 30).hour)
        assertEquals("正午", at(12, 0).hour)
        assertEquals("正午", at(12, 30).hour)

        assertEquals("〇時", at(0, 5).hour)
        assertEquals("〇時", at(0, 29).hour)
        assertEquals("〇時", at(12, 5).hour)
        assertEquals("〇時", at(12, 31).hour)
    }

    @Test
    fun theHourCountsFromZeroToEleven() {
        assertEquals("一時", at(1, 0).hour)
        assertEquals("九時", at(9, 15).hour)
        assertEquals("十時", at(10, 54).hour)
        assertEquals("十一時", at(11, 7).hour)
        assertEquals("一時", at(13, 30).hour)
        assertEquals("八時", at(20, 20).hour)
        assertEquals("十時", at(22, 10).hour)
        assertEquals("十一時", at(23, 59).hour)
    }

    @Test
    fun theFullHourIsChoudoAndTheHalfHourIsHan() {
        assertEquals("丁度", at(0, 0).minute)
        assertEquals("丁度", at(1, 0).minute)
        assertEquals("丁度", at(12, 0).minute)
        assertEquals("半", at(0, 30).minute)
        assertEquals("半", at(12, 30).minute)
        assertEquals("半", at(13, 30).minute)
    }

    @Test
    fun everyOtherMinuteIsItsNumberAndFun() {
        assertEquals("一分", at(8, 1).minute)
        assertEquals("五分", at(12, 5).minute)
        assertEquals("七分", at(11, 7).minute)
        assertEquals("十分", at(22, 10).minute)
        assertEquals("十一分", at(8, 11).minute)
        assertEquals("二十分", at(20, 20).minute)
        assertEquals("二十九分", at(0, 29).minute)
        assertEquals("三十一分", at(12, 31).minute)
        assertEquals("五十四分", at(10, 54).minute)
        assertEquals("五十九分", at(23, 59).minute)
    }

    @Test
    fun theTimesOfTheBrief() {
        fun time(hour: Int, minute: Int): String = at(hour, minute).let { it.hour + it.minute }
        assertEquals("正子丁度", time(0, 0))
        assertEquals("正子半", time(0, 30))
        assertEquals("十一時七分", time(11, 7))
        assertEquals("正午丁度", time(12, 0))
        assertEquals("正午半", time(12, 30))
        assertEquals("〇時五分", time(12, 5))
        assertEquals("十一時五十九分", time(23, 59))
        assertEquals("一時丁度", time(1, 0))
    }

    @Test
    fun theWidgetsHourDropsJiAtElevenAndKnowsNoNoonOrMidnight() {
        fun hybrid(hour: Int, minute: Int): String =
            StandbyKanji.hourHybrid(LocalDateTime.of(2026, 12, 24, hour, minute))
        assertEquals("十時", hybrid(10, 54))
        assertEquals("十一", hybrid(11, 7))
        assertEquals("十一", hybrid(23, 59))
        assertEquals("〇時", hybrid(0, 0))
        assertEquals("〇時", hybrid(12, 30))
        assertEquals("一時", hybrid(13, 0))
    }

    @Test
    fun theBatteryIsWrittenDigitByDigit() {
        assertEquals("〇分", battery(0))
        assertEquals("五分", battery(5))
        assertEquals("九分", battery(9))
        assertEquals("一割", battery(10))
        assertEquals("一割五分", battery(15))
        assertEquals("七割", battery(70))
        assertEquals("七割三分", battery(73))
        assertEquals("九割九分", battery(99))
        assertEquals("全", battery(100))
    }

    @Test
    fun aChargeOutsideTheScaleIsReadAsItsEnd() {
        assertEquals("〇分", battery(-1))
        assertEquals("全", battery(101))
    }

    @Test
    fun theShortBatteryText() {
        assertEquals("〇", StandbyKanji.batteryShort(0))
        assertEquals("五", StandbyKanji.batteryShort(5))
        assertEquals("一割", StandbyKanji.batteryShort(10))
        assertEquals("七割", StandbyKanji.batteryShort(70))
        assertEquals("七三", StandbyKanji.batteryShort(73))
        assertEquals("九九", StandbyKanji.batteryShort(99))
        assertEquals("全", StandbyKanji.batteryShort(100))
    }

    @Test
    fun monthsAndDays() {
        on(2026, 1, 5).let {
            assertEquals("一月", it.month)
            assertEquals("五日", it.day)
            assertEquals("月曜日", it.weekday)
        }
        on(2026, 2, 10).let {
            assertEquals("二月", it.month)
            assertEquals("十日", it.day)
            assertEquals("火曜日", it.weekday)
        }
        on(2026, 6, 15).let {
            assertEquals("六月", it.month)
            assertEquals("十五日", it.day)
            assertEquals("月曜日", it.weekday)
        }
        on(2026, 10, 20).let {
            assertEquals("十月", it.month)
            assertEquals("二十日", it.day)
            assertEquals("火曜日", it.weekday)
        }
        on(2026, 11, 30).let {
            assertEquals("十一月", it.month)
            assertEquals("三十日", it.day)
            assertEquals("月曜日", it.weekday)
        }
        on(2026, 12, 31).let {
            assertEquals("十二月", it.month)
            assertEquals("三十一日", it.day)
            assertEquals("木曜日", it.weekday)
        }
    }

    @Test
    fun everyWeekday() {
        assertEquals("月曜日", on(2026, 12, 21).weekday)
        assertEquals("火曜日", on(2026, 12, 22).weekday)
        assertEquals("水曜日", on(2026, 12, 23).weekday)
        assertEquals("木曜日", on(2026, 12, 24).weekday)
        assertEquals("金曜日", on(2026, 12, 25).weekday)
        assertEquals("土曜日", on(2026, 12, 26).weekday)
        assertEquals("日曜日", on(2026, 12, 27).weekday)
    }

    @Test
    fun theEraYearIsTheYearLess2018AndNeverGannen() {
        assertEquals("令和一年", on(2019, 5, 1).era)
        assertEquals("令和八年", on(2026, 1, 1).era)
        assertEquals("令和九年", on(2027, 3, 9).era)
        assertEquals("令和十年", on(2028, 3, 9).era)
        assertEquals("令和二十年", on(2038, 7, 1).era)
        assertEquals("令和二十一年", on(2039, 7, 1).era)
    }

    @Test
    fun numbersAsTheHelperTaskWritesThem() {
        assertEquals("〇", StandbyKanji.number(0))
        assertEquals("一", StandbyKanji.number(1))
        assertEquals("九", StandbyKanji.number(9))
        assertEquals("十", StandbyKanji.number(10))
        assertEquals("十一", StandbyKanji.number(11))
        assertEquals("十九", StandbyKanji.number(19))
        assertEquals("二十", StandbyKanji.number(20))
        assertEquals("四十二", StandbyKanji.number(42))
        assertEquals("九十", StandbyKanji.number(90))
        assertEquals("九十九", StandbyKanji.number(99))
        assertEquals("100", StandbyKanji.number(100))
        assertEquals("-1", StandbyKanji.number(-1))
    }

    @Test
    fun `a backlight level is written in wari, bu and rin`() {
        assertEquals("四分", StandbyKanji.level(4f))
        assertEquals("二分六厘", StandbyKanji.level(2.6f))
        assertEquals("三分二厘", StandbyKanji.level(3.2f))
        assertEquals("五厘", StandbyKanji.level(0.5f))
        assertEquals("一割五分", StandbyKanji.level(15f))
        assertEquals("六割", StandbyKanji.level(60f))
        assertEquals("一割", StandbyKanji.level(10f))
        assertEquals("全", StandbyKanji.level(100f))
        assertEquals("〇", StandbyKanji.level(0f))
    }
}
