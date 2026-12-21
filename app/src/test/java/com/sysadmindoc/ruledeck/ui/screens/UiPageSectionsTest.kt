package com.sysadmindoc.ruledeck.ui.screens

import com.sysadmindoc.ruledeck.ui.theme.UiRole
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The section icons of the UI page: seven colours by meaning, and no slabs in the built-in order. */
class UiPageSectionsTest {
    private val seven = setOf(
        UiRole.SECTION_BASE, UiRole.SECTION_CONTROLS, UiRole.SECTION_WORDS, UiRole.SECTION_FRAME,
        UiRole.SECTION_REACH, UiRole.SECTION_WARNING, UiRole.SECTION_FLASH,
    )

    @Test
    fun everySectionTakesOneOfTheSevenColours() {
        PAGE_SECTIONS.forEach { assertTrue("${it.id} has ${it.color}", it.color in seven) }
    }

    @Test
    fun noTwoNeighboursShareAColour() {
        PAGE_SECTIONS.zipWithNext().forEach { (a, b) ->
            assertTrue("${a.id} and ${b.id} are both ${a.color}", a.color != b.color)
        }
    }

    @Test
    fun theFlashColourIsUsedOnceAndTheBaseDoesNotDominate() {
        assertEquals(1, PAGE_SECTIONS.count { it.color == UiRole.SECTION_FLASH })
        assertTrue(PAGE_SECTIONS.count { it.color == UiRole.SECTION_BASE } * 3 <= PAGE_SECTIONS.size)
    }

    @Test
    fun sectionIdsAreUnique() {
        assertEquals(PAGE_SECTIONS.size, PAGE_SECTIONS.map { it.id }.toSet().size)
    }

    @Test
    fun appLanguageIsTheFirstSection() {
        assertEquals(LANGUAGE_SECTION, PAGE_SECTIONS.first().id)
        assertEquals(UiRole.SECTION_WORDS, PAGE_SECTIONS.first().color)
        assertEquals(LANGUAGE_SECTION, sectionOrder("").first().id)
    }

    @Test
    fun anOrderStoredBeforeAppLanguageExistedGetsItFirst() {
        assertEquals(listOf(LANGUAGE_SECTION, "colors", "exim"), sectionOrder("colors,exim").take(3).map { it.id })
    }

    @Test
    fun anOrderThatNamesAppLanguageIsLeftAsDragged() {
        assertEquals(listOf("colors", LANGUAGE_SECTION, "exim"), sectionOrder("colors,language,exim").take(3).map { it.id })
    }

    /** 白い熊, 2026-12-21: a chip and the heading it leads to carry the identical name — always. */
    @Test
    fun everyChipIsNamedExactlyAsItsHeading() {
        PAGE_SECTIONS.forEach { assertEquals("section ${it.id}", it.title, it.chip) }
    }

    /** …and that name has its Japanese and its Czech. */
    @Test
    fun everySectionNameIsTranslated() {
        listOf("ja", "cs").forEach { language ->
            val table = com.sysadmindoc.ruledeck.i18n.Translations.table(language)
            val missing = PAGE_SECTIONS.map { it.title }.filter { it !in table && "role|$it" !in table }
            assertEquals(language, emptyList<String>(), missing)
        }
    }
}
