package com.sysadmindoc.ruledeck.ui.charts

import java.util.Locale

/**
 * The Czech locale, for the dates and names the 「健康」 window formats itself when
 * [BandLanguage.CS] is chosen (weekdays, months). Java has no constant for it.
 */
val CZECH: Locale = Locale.forLanguageTag("cs-CZ")

/**
 * The short name of a weekday ([dayOfWeek] 1 = Monday … 7 = Sunday) in the WINDOW's language: 月,
 * Mon, po. Spelled out rather than asked of a `Locale`, so that the phone, the JVM of a unit test
 * and every Android release write the same thing — and Czech stays lower-case, as Czech writes it.
 */
fun weekdayShort(dayOfWeek: Int, lang: BandLanguage): String = when (lang) {
    BandLanguage.EN -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    BandLanguage.CS -> listOf("po", "út", "st", "čt", "pá", "so", "ne")
    BandLanguage.JA -> listOf("月", "火", "水", "木", "金", "土", "日")
}[(dayOfWeek - 1).mod(7)]

/** As [weekdayShort], for a moment in the phone's own time zone. */
fun weekdayShort(epochMillis: Long, lang: BandLanguage): String {
    val calendar = java.util.Calendar.getInstance().apply { timeInMillis = epochMillis }
    // Calendar counts from Sunday = 1.
    return weekdayShort((calendar.get(java.util.Calendar.DAY_OF_WEEK) + 5) % 7 + 1, lang)
}

/**
 * Czech in the health windows follows the APP's language (白い熊, 2026-12-10): while the app is in
 * Czech the windows show Czech; in any other language they show the stored `%Huawei_Language`, and a
 * stored `cs-CZ` shows English there.
 *
 * The language pill that could override this per window belonged to the Hume report and went with
 * it (2026-12-11), so nothing is stored here any more.
 */
object CzechDisplay {
    fun appIsCzech(): Boolean = Locale.getDefault().language == "cs"

    /** The language a health window shows, given its [stored] setting. */
    fun shown(stored: String?): BandLanguage {
        if (appIsCzech()) return BandLanguage.CS
        return BandLanguage.parse(stored).let { if (it == BandLanguage.CS) BandLanguage.EN else it }
    }
}
