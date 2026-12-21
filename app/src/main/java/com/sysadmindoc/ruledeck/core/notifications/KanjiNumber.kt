package com.sysadmindoc.ruledeck.core.notifications

/** The count of new notifications as it stands on the launcher icon and in the monitor's title. */
object KanjiNumber {
    private val digits = arrayOf("", "一", "二", "三", "四", "五", "六", "七", "八", "九")

    /**
     * [n] in kanji numerals: 一 … 九十九. Nothing for zero and below — the icon shows the Ensō alone —
     * and 百 for a hundred and more, which the icon has no room to spell out.
     */
    fun format(n: Int): String = when {
        n <= 0 -> ""
        n >= 100 -> "百"
        n < 10 -> digits[n]
        else -> (if (n / 10 == 1) "" else digits[n / 10]) + "十" + digits[n % 10]
    }
}
