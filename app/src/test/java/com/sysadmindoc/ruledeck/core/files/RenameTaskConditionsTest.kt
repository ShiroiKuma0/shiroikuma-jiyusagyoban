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

    /** The highlight window hands its picture over as %shot_path; the pill beside the thumbnail hands over nothing. */
    @Test
    fun theSentScreenshotIsTheOneHandedOver() {
        val given = "x%shot_path != x"
        assertTrue(store(emptyList(), "shot_path" to "/storage/emulated/0/Pictures/Screenshots/Screenshot_20261227_194105_a.b.jpg").evaluateCondition(given))
        assertFalse(store(emptyList()).evaluateCondition(given))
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

    /** The directory's name holds brackets, spaces and Japanese; the conditions compare it with nothing. */
    @Test
    fun filingIsOnWhenItsDirectoryIsSet() {
        val dir = "/sdcard/〇/[06] 蔵書/[06][742] 切抜"
        val both = "%kb_mark == 1 && %Kaimei_MarkShow == on && x%Kaimei_RefDir != x && %Kaimei_SendShow == on"
        fun s(d: String, mark: String) = store(emptyList(), "Kaimei_RefDir" to d, "kb_mark" to mark, "Kaimei_MarkShow" to "on", "Kaimei_SendShow" to "on")
        assertTrue(s(dir, "1").evaluateCondition("x%Kaimei_RefDir != x"))
        assertFalse(s("", "1").evaluateCondition("x%Kaimei_RefDir != x"))
        assertTrue(s(dir, "1").evaluateCondition(both))
        assertFalse(s(dir, "0").evaluateCondition(both))
        assertFalse(s("", "1").evaluateCondition(both))
    }

    @Test
    fun aScreenshotStillWaitingAsksForAnotherPass() {
        val condition = "(%ks(3) > 0 || %ks_young > 0) && %ks_round < 15"
        fun s(changing: String, young: String, round: String) = VariableStore().apply {
            setArray("ks", listOf("0|0|$changing", "0", "0", changing))
            set("ks_young", young)
            set("ks_round", round)
        }
        assertTrue(s("0", "1", "2").evaluateCondition(condition))
        assertTrue(s("2", "0", "2").evaluateCondition(condition))
        assertFalse(s("0", "0", "2").evaluateCondition(condition))
        assertFalse(s("0", "1", "15").evaluateCondition(condition))
        assertTrue(s("0", "0", "0").evaluateCondition("x%kr_count == x"))
        assertFalse(s("0", "0", "0").evaluateCondition("%kr_waiting > 0"))
    }

    @Test
    fun theSettingsReachTheActionAsWritten() {
        val s = store(emptyList(), "Kaimei_RefRules" to "本 = kind:book\n他 = *", "Kaimei_RefSkip" to "")
        assertEquals("本 = kind:book\n他 = *", s.expand("%Kaimei_RefRules"))
        assertEquals("", s.expand("%Kaimei_RefSkip"))
    }
}
