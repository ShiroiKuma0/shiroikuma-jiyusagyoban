package com.sysadmindoc.ruledeck.core.files

import com.sysadmindoc.ruledeck.core.engine.VariableStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 自動改名 renames by tasks of the workspace. These are the conditions those tasks carry, read by
 * the engine's own evaluator, on the answer of one pass: “renamed|kept back|still changing”.
 */
class RenameTaskConditionsTest {
    private fun store(answer: List<String>, vararg vars: Pair<String, String>) = VariableStore().apply {
        vars.forEach { (name, value) -> set(name, value) }
        set("km", answer.firstOrNull() ?: "")
        setArray("km", answer)
    }

    private val pass = listOf("63|0|1", "63", "0", "1")

    @Test
    fun theCountOfThePassIsReadFromTheFirstGroup() {
        val s = store(pass, "km_n" to "63", "Kaimei_Flash" to "on")
        assertEquals("63", s.expand("%km(1)"))
        assertEquals("自動改名：63 件を改名しました。", s.expand("自動改名：%km_n 件を改名しました。"))
        assertTrue(s.evaluateCondition("%Kaimei_Flash == on && %km_n > 0"))
        assertFalse(store(pass, "km_n" to "0", "Kaimei_Flash" to "on").evaluateCondition("%Kaimei_Flash == on && %km_n > 0"))
        assertFalse(store(pass, "km_n" to "63", "Kaimei_Flash" to "off").evaluateCondition("%Kaimei_Flash == on && %km_n > 0"))
    }

    private val again = "(%km(3) > 0 || %km_round < 3) && %km_round < 15"

    @Test
    fun aFileStillChangingAsksForAnotherPass() {
        assertTrue(store(pass, "km_round" to "4").evaluateCondition(again))
        assertFalse(store(pass, "km_round" to "15").evaluateCondition(again))
        assertFalse(store(listOf("63|0|0", "63", "0", "0"), "km_round" to "4").evaluateCondition(again))
    }

    /** The camera gives a video its final name only after the task's first look (seen 2026-12-25). */
    @Test
    fun thereAreAtLeastThreePassesEvenWhenNothingIsChanging() {
        val quiet = listOf("1|0|0", "1", "0", "0")
        assertTrue(store(quiet, "km_round" to "1").evaluateCondition(again))
        assertTrue(store(quiet, "km_round" to "2").evaluateCondition(again))
        assertFalse(store(quiet, "km_round" to "3").evaluateCondition(again))
    }

    @Test
    fun noNumbersMeansTheDirectoryWasNotRead() {
        assertTrue(store(emptyList()).evaluateCondition("x%km(1) == x"))
        assertFalse(store(pass).evaluateCondition("x%km(1) == x"))
    }
}
