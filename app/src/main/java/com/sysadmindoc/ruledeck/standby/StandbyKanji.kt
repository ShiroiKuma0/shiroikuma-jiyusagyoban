package com.sysadmindoc.ruledeck.standby

import java.time.LocalDateTime

/**
 * The texts of the kanji clock, for 常時表示.
 *
 * They are the texts the project 「時間と日付」 computes every minute with its tasks `dt.calc.time`,
 * `dt.calc.date` and `dt.batt` (and their helper `dt.numkanji`), written here as plain Kotlin so
 * that the always-on layer can draw them with no task running. Every rule below is the task's rule,
 * with the task it comes from; where a task writes something unexpected, this writes it too.
 *
 * ## Numbers (`dt.numkanji`)
 *
 * A number from 0 to 99 as it is spoken: 〇, 一 … 九, 十, 十一 … 十九, 二十, 二十一 … 九十九. No 〇 for
 * an empty unit (二十, not 二〇) and no 一 before a lone 十 (十, not 一十).
 *
 * ## Hour (`dt.calc.time`, `%DT_Hoursn`)
 *
 * - A twelve-hour clock that counts 0–11: the hours 0 and 12 are both 〇時, 13 is 一時, 23 is 十一時.
 * - At :00 and :30 only, the hour 0 is 正子 and the hour 12 is 正午 (no 時 after either). At any other
 *   minute they are 〇時.
 *
 * The same task also keeps a second hour text, `%DT_Hourhybrid`, which the home-screen widgets
 * show: see [hourHybrid].
 *
 * ## Minute (`dt.calc.time`, `%DT_Minutesn`)
 *
 * - :00 is 丁度 and :30 is 半 (no 分 after either).
 * - Every other minute is the number and 分: 五分, 十分, 五十四分. The minute text is never empty.
 *
 * ## Era year (`dt.calc.date`, `%DT_Erayearn`)
 *
 * 令和, the calendar year minus 2018 as a number, and 年: 令和八年 for 2026. The task knows no other
 * era and does not write 元年, so 2019 is 令和一年 — for the whole of that calendar year. For a year
 * before 2019 or after 2117 the task has no meaningful text; here the difference is then written in
 * digits.
 *
 * ## Month, day, weekday (`dt.calc.date`, `%DT_Monthline`, `%DT_Dayline`, `%DT_Weekdayn`)
 *
 * The number and 月 (十二月), the number and 日 (五日, 十日, 二十四日), and one of 月 火 水 木 金 土 日
 * with 曜日, Monday first.
 *
 * ## Battery (`dt.batt`, `%ST_Batt`)
 *
 * The task reads the charge as two digits (`state.get` hands out "05" for 5) and writes them one by
 * one, tens as 割 and units as 分:
 *
 * - 100 (and anything above) is 全.
 * - A tens digit of 0 leaves only the units: 五分 for 5, 九分 for 9 — and 〇分 for 0.
 * - A units digit of 0 leaves only the tens: 一割 for 10, 七割 for 70.
 * - Anything else is both: 七割三分 for 73, 一割五分 for 15, 九割九分 for 99.
 *
 * The digits are written singly, so there is never a 十 in a battery text. Whether the phone is
 * charging does not change the text: the task keeps that in a variable of its own (`%ST_BattChg`,
 * 充電 or nothing). The shorter text the folded layouts show is [batteryShort].
 */
object StandbyKanji {

    /** One minute's texts. [hour] and [minute] side by side are the task's `%DT_Timen`. */
    data class Texts(
        val hour: String,
        val minute: String,
        val era: String,
        val month: String,
        val day: String,
        val weekday: String,
        val battery: String,
    )

    /** The texts for [now] and a charge of [batteryPercent] (read as 0 below 0 and as 100 above 100). */
    fun texts(now: LocalDateTime, batteryPercent: Int): Texts = Texts(
        hour = hour(now.hour, now.minute),
        minute = minute(now.minute),
        era = "令和" + number(now.year - REIWA_BASE) + "年",
        month = number(now.monthValue) + "月",
        day = number(now.dayOfMonth) + "日",
        weekday = WEEKDAYS[now.dayOfWeek.value - 1] + "曜日",
        battery = battery(batteryPercent),
    )

    /**
     * Every variable the three tasks `dt.calc.time`, `dt.calc.date` and `dt.batt` write in one
     * minute, by its name and in the tasks' order — what the step `datetime.kanji` stores, so that
     * the project 「時間と日付」 needs one step where it ran some 215 interpreted ones.
     *
     * Beyond [texts]: the bare numbers (`DT_Hourn`, `DT_Minuten`, `DT_Dayn`, `DT_Monthn`), the
     * widgets' hour ([hourHybrid]), hour and minute side by side (`DT_Timen`), 午前 up to 11:59 and
     * 午後 from 12:00 (`DT_Ampmn`), the weekday's one character (`DT_Weekshort`), month and day in
     * one text (`DT_Daten`), the short battery text ([batteryShort]) and 充電 while a charger is
     * connected, otherwise nothing (`ST_BattChg`).
     */
    fun variables(now: LocalDateTime, batteryPercent: Int, charging: Boolean): Map<String, String> {
        val t = texts(now, batteryPercent)
        val monthNumber = number(now.monthValue)
        val dayNumber = number(now.dayOfMonth)
        val weekShort = WEEKDAYS[now.dayOfWeek.value - 1]
        return linkedMapOf(
            "DT_Hourn" to number(now.hour % 12),
            "DT_Hourhybrid" to hourHybrid(now),
            "DT_Minuten" to number(now.minute),
            "DT_Hoursn" to t.hour,
            "DT_Minutesn" to t.minute,
            "DT_Timen" to t.hour + t.minute,
            "DT_Ampmn" to if (now.hour <= 11) "午前" else "午後",
            "DT_Dayn" to dayNumber,
            "DT_Monthn" to monthNumber,
            "DT_Erayearn" to t.era,
            "DT_Weekshort" to weekShort,
            "DT_Weekdayn" to t.weekday,
            "DT_Daten" to monthNumber + "月" + dayNumber + "日",
            "DT_Monthline" to t.month,
            "DT_Dayline" to t.day,
            "ST_Batt" to t.battery,
            "ST_BattShort" to batteryShort(batteryPercent),
            "ST_BattChg" to if (charging) "充電" else "",
        )
    }

    /**
     * The hour as the home-screen widgets show it (`dt.calc.time`, `%DT_Hourhybrid`): the number of
     * the twelve-hour clock and 時 — but the bare number 十一, with no 時, at 11 and 23 — and never
     * 正子 or 正午 (0:00 and 12:30 are 〇時 here).
     */
    fun hourHybrid(now: LocalDateTime): String {
        val twelve = now.hour % 12
        return if (twelve <= 10) number(twelve) + "時" else number(twelve)
    }

    /**
     * The short battery text of the folded layouts (`dt.batt`, `%ST_BattShort`): 全 for 100, the
     * tens and 割 for a round value (七割), the units alone below ten (五, and 〇 for 0), and
     * otherwise the two digits with nothing between them (七三).
     */
    fun batteryShort(batteryPercent: Int): String {
        if (batteryPercent >= 100) return "全"
        val percent = batteryPercent.coerceAtLeast(0)
        val tens = DIGITS[percent / 10].toString()
        val units = DIGITS[percent % 10].toString()
        return when {
            percent / 10 == 0 -> units
            percent % 10 == 0 -> tens + "割"
            else -> tens + units
        }
    }

    /**
     * A backlight level in percent, in the reckoning of the battery text taken one unit further
     * down: 割 is 10 %, 分 is 1 %, 厘 is 0.1 % — 四分 (4 %), 二分六厘 (2.6 %), 一割五分 (15 %), 五厘
     * (0.5 %), 全 for 100 %.
     */
    fun level(percent: Float): String {
        val tenths = Math.round(percent.coerceIn(0f, 100f) * 10f)
        if (tenths >= 1000) return "全"
        if (tenths == 0) return "〇"
        return buildString {
            if (tenths / 100 > 0) append(DIGITS[tenths / 100]).append('割')
            if (tenths / 10 % 10 > 0) append(DIGITS[tenths / 10 % 10]).append('分')
            if (tenths % 10 > 0) append(DIGITS[tenths % 10]).append('厘')
        }
    }

    /** 0–99 as `dt.numkanji` writes it; any other number in digits. */
    fun number(n: Int): String {
        if (n !in 0..99) return n.toString()
        if (n == 0) return "〇"
        val tens = n / 10
        val units = n % 10
        return buildString {
            if (tens > 1) append(DIGITS[tens])
            if (tens > 0) append('十')
            if (units > 0) append(DIGITS[units])
        }
    }

    private fun hour(hour: Int, minute: Int): String {
        if (minute == 0 || minute == 30) {
            if (hour == 0) return "正子"
            if (hour == 12) return "正午"
        }
        return number(hour % 12) + "時"
    }

    private fun minute(minute: Int): String = when (minute) {
        0 -> "丁度"
        30 -> "半"
        else -> number(minute) + "分"
    }

    private fun battery(batteryPercent: Int): String {
        if (batteryPercent >= 100) return "全"
        val percent = batteryPercent.coerceAtLeast(0)
        val tens = DIGITS[percent / 10].toString()
        val units = DIGITS[percent % 10].toString()
        return when {
            percent / 10 == 0 -> units + "分"
            percent % 10 == 0 -> tens + "割"
            else -> tens + "割" + units + "分"
        }
    }

    private const val DIGITS = "〇一二三四五六七八九"
    private const val REIWA_BASE = 2018
    private val WEEKDAYS = listOf("月", "火", "水", "木", "金", "土", "日")
}
