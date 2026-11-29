package com.sysadmindoc.ruledeck.core.dialog

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.TimeZone

class InfoPileTest {
    private val zone = TimeZone.getDefault()
    private val noon = 1_795_953_600_000L // some day, 12:00:00 UTC

    init { TimeZone.setDefault(TimeZone.getTimeZone("UTC")) }

    @After
    fun tidy() {
        listOf("a", "b").forEach { InfoPile.dismiss(it) }
        TimeZone.setDefault(zone)
    }

    @Test
    fun aSecondMessageJoinsTheFirstNewestFirst() {
        InfoPile.post("a", InfoPile.Look(title = "Tunnel"), "opened", noon)
        InfoPile.post("a", InfoPile.Look(title = "Tunnel"), "closed", noon + 61_000)
        val pile = InfoPile.pile("a")!!
        assertEquals("Tunnel  （2）", InfoPile.title(pile))
        assertEquals("*12:01:01*\nclosed\n---\n*12:00:00*\nopened", InfoPile.body(pile, noon + 120_000))
    }

    @Test
    fun oneMessageHasItsTimeAndNoCount() {
        InfoPile.post("a", InfoPile.Look(title = "Tunnel"), "opened\n", noon)
        val pile = InfoPile.pile("a")!!
        assertEquals("Tunnel", InfoPile.title(pile))
        assertEquals("*12:00:00*\nopened", InfoPile.body(pile, noon))
    }

    @Test
    fun aMessageFromAnotherDayCarriesItsDate() {
        assertTrue(InfoPile.stamp(noon, noon + 24 * 3_600_000L).matches(Regex("""\d{4}-\d\d-\d\d 12:00:00""")))
    }

    @Test
    fun okDismissesOneKeyOnly() {
        InfoPile.post("a", InfoPile.Look(), "one", noon)
        InfoPile.post("b", InfoPile.Look(), "two", noon)
        InfoPile.dismiss("a")
        assertNull(InfoPile.pile("a"))
        assertEquals(1, InfoPile.pile("b")!!.entries.size)
    }

    @Test
    fun aBlankTextAddsNothing() {
        assertFalse("nothing is waiting, so nothing to show", InfoPile.post("a", InfoPile.Look(), "  "))
        InfoPile.post("a", InfoPile.Look(title = "first"), "one", noon)
        assertTrue(InfoPile.post("a", InfoPile.Look(title = "first"), ""))
        assertEquals(1, InfoPile.pile("a")!!.entries.size)
    }

    @Test
    fun theOldestGoWhenThePileIsFull() {
        repeat(InfoPile.MAX_ENTRIES + 5) { InfoPile.post("a", InfoPile.Look(), "m$it", noon + it) }
        val entries = InfoPile.pile("a")!!.entries
        assertEquals(InfoPile.MAX_ENTRIES, entries.size)
        assertEquals("m5", entries.first().text)
    }
}
