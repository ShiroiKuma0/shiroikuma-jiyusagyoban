package com.sysadmindoc.ruledeck.core.actions

import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

/** `Set Locale` must do what a tap in Settings → 言語と地域 does: reorder, never add (2026-11-29). */
class PromoteLocaleTest {
    private fun tags(vararg t: String) = t.map(Locale::forLanguageTag)
    private fun List<Locale>.asTags() = map(Locale::toLanguageTag)

    @Test
    fun theHeldEntryOfThatLanguageMovesToTheTopAsItStands() {
        assertEquals(listOf("en-JP", "ja-JP"), promoteLocale(tags("ja-JP", "en-JP"), Locale.forLanguageTag("en")).asTags())
        assertEquals(listOf("ja-JP", "en-JP"), promoteLocale(tags("en-JP", "ja-JP"), Locale.forLanguageTag("ja")).asTags())
    }

    @Test
    fun aRegionInTheRequestDoesNotAddASecondEntryOfTheLanguage() {
        // The old tasks asked for "en-CZ"; the phone holds "en-JP". Settings would choose en-JP.
        assertEquals(listOf("en-JP", "ja-JP"), promoteLocale(tags("ja-JP", "en-JP"), Locale.forLanguageTag("en-CZ")).asTags())
    }

    @Test
    fun theOthersKeepTheirOrder() {
        assertEquals(
            listOf("cs-CZ", "ja-JP", "en-JP"),
            promoteLocale(tags("ja-JP", "en-JP", "cs-CZ"), Locale.forLanguageTag("cs")).asTags(),
        )
    }

    @Test
    fun aLanguageTheListDoesNotHoldIsPutInFrontAsGiven() {
        assertEquals(listOf("de-DE", "ja-JP", "en-JP"), promoteLocale(tags("ja-JP", "en-JP"), Locale.forLanguageTag("de-DE")).asTags())
    }

    @Test
    fun choosingTheCurrentOneChangesNothing() {
        assertEquals(listOf("ja-JP", "en-JP"), promoteLocale(tags("ja-JP", "en-JP"), Locale.forLanguageTag("ja")).asTags())
    }
}
