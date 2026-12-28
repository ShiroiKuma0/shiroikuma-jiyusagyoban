package com.sysadmindoc.ruledeck.core.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * “Is the app in front on the hide list?” as one comparison in place of a loop over the list —
 * the way 「相撲字時計⇨描画」 asks it since 2026-12-28. The list is stored with spaces between the
 * package names; the task puts a `¦` at both ends and in place of every run of spaces, and then
 * asks `x%fgapp != x && %bl ~ *¦%fgapp¦*`.
 */
class HideListMatchTest {
    private val list = "shiroikuma.sosa shiroikuma.jisho com.flyersoft.moonreaderq  com.flyersoft.moonreaderp\n" +
        "com.ea.game.pvz2_row shiroikuma.raikidoban"

    /** What the task's two steps make of the stored list. */
    private fun joined(stored: String) = "¦$stored¦".replace(Regex("\\s+"), "¦")

    private fun hidden(app: String, stored: String = list): Boolean {
        val store = VariableStore()
        store.set("fgapp", app)
        store.set("bl", joined(stored))
        return store.evaluateCondition("x%fgapp != x && %bl ~ *¦%fgapp¦*")
    }

    @Test fun `the first, a middle and the last entry are found`() {
        assertTrue(hidden("shiroikuma.sosa"))
        assertTrue(hidden("com.flyersoft.moonreaderp"))
        assertTrue(hidden("com.ea.game.pvz2_row"))
        assertTrue(hidden("shiroikuma.raikidoban"))
    }

    @Test fun `an app that is not listed is not found`() {
        assertFalse(hidden("shiroikuma.jiyusagyoban"))
        assertFalse(hidden("com.android.settings"))
    }

    @Test fun `a part of a listed name is not the name`() {
        assertFalse(hidden("com.flyersoft.moonreader"))
        assertFalse(hidden("shiroikuma"))
        assertFalse(hidden("jisho"))
        assertFalse(hidden("shiroikuma.sosa.extra"))
    }

    @Test fun `a dot is a dot, not any character`() {
        assertFalse(hidden("shiroikumaXsosa"))
    }

    @Test fun `no app in front, or an empty list, hides nothing`() {
        assertFalse(hidden(""))
        assertFalse(hidden("", stored = ""))
        assertFalse(hidden("shiroikuma.sosa", stored = ""))
        assertFalse(hidden("shiroikuma.sosa", stored = "   "))
    }

    @Test fun `what 回転 compares before it applies a mode or posts its notification`() {
        val store = VariableStore()
        store.set("Kaiten_Mode", "auto-portrait")
        store.set("Kaiten_Scope", "app")
        store.set("Kaiten_Applied", "auto-portrait")
        store.set("Kaiten_Shown", "auto-portrait¦app")
        assertFalse(store.evaluateCondition("x%Kaiten_Mode != x%Kaiten_Applied"))
        assertFalse(store.evaluateCondition("x%Kaiten_Mode¦%Kaiten_Scope != x%Kaiten_Shown"))
        store.set("Kaiten_Scope", "global")
        assertTrue(store.evaluateCondition("x%Kaiten_Mode¦%Kaiten_Scope != x%Kaiten_Shown"))
        store.set("Kaiten_Applied", "")
        store.set("Kaiten_Shown", "")
        assertTrue(store.evaluateCondition("x%Kaiten_Mode != x%Kaiten_Applied"))
        assertTrue(store.evaluateCondition("x%Kaiten_Mode¦%Kaiten_Scope != x%Kaiten_Shown"))
        assertEquals("auto-portrait¦global", store.expand("%Kaiten_Mode¦%Kaiten_Scope"))
    }

    @Test fun `a list of one entry works`() {
        assertTrue(hidden("shiroikuma.mpvkakucho", stored = "shiroikuma.mpvkakucho"))
        assertTrue(hidden("shiroikuma.mpvkakucho", stored = " shiroikuma.mpvkakucho "))
    }
}
