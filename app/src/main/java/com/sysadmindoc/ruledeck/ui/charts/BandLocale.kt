package com.sysadmindoc.ruledeck.ui.charts

import android.content.Context
import java.util.Locale

/**
 * The Czech locale, for the dates and names the 「健康」 window formats itself when
 * [BandLanguage.CS] is chosen (weekdays, months). Java has no constant for it.
 */
val CZECH: Locale = Locale.forLanguageTag("cs-CZ")

/**
 * Czech in the health windows follows the APP's language (白い熊, 2026-12-10): “If the language is set
 * to Czech, display in Czech — but keep the pills to enable display in Japanese and English. If the
 * app language is not Czech, don't add Czech to the language rotation.”
 *
 * - App in Czech: a window opens in Czech. The pill moves Czech → Japanese → English → Czech, and its
 *   choice is kept HERE, not in the settings task — `%Huawei_Language` / `%Band_Language` hold the
 *   language for when the app is not Czech, and stay untouched. Changing the app's language clears it.
 * - App in any other language: exactly as before — the stored language, English ↔ Japanese on the
 *   pill. A stored `cs-CZ` shows English there.
 */
object CzechDisplay {
    private const val PREFS = "health_czech_display"

    /** The window kinds that keep a choice of their own: the Hume report and the Huawei windows. */
    const val BAND = "band"
    const val HUAWEI = "huawei"

    fun appIsCzech(): Boolean = Locale.getDefault().language == "cs"

    /** The language a window of [window] shows, given its [stored] setting. */
    fun shown(context: Context, stored: String?, window: String): BandLanguage {
        if (!appIsCzech()) return BandLanguage.parse(stored).let { if (it == BandLanguage.CS) BandLanguage.EN else it }
        val picked = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(window, null)
        return picked?.let(BandLanguage::parse) ?: BandLanguage.CS
    }

    /** The pill's choice while the app is in Czech. */
    fun choose(context: Context, window: String, language: BandLanguage) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(window, language.tag).apply()
    }

    /** Called when the app's language changes: the windows start from Czech (or their setting) again. */
    fun reset(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}
