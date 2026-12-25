package com.sysadmindoc.ruledeck.standby

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StandbyTintTest {

    private fun rgb(color: Int) = String.format("#%06X", color and 0xFFFFFF)

    @Test
    fun `the yellow of Jami stays as it is`() {
        val tint = StandbyTint.of(0xFFFF00)
        assertEquals("#FFFF00", rgb(tint.color))
        assertFalse(tint.weak)
    }

    @Test
    fun `a dark green is raised to full green and needs no heavy form`() {
        for (dark in listOf(0x006000, 0x003000)) {
            val tint = StandbyTint.of(dark)
            assertEquals("#00FF00", rgb(tint.color))
            assertFalse(tint.weak)
        }
        assertEquals(0.77f, StandbyTint.share(0x00FF00), 0.01f)
    }

    @Test
    fun `red is lifted to half of the yellow and marked weak`() {
        val tint = StandbyTint.of(0xFF0000)
        assertEquals("#FF9898", rgb(tint.color))
        assertTrue(tint.weak)
        assertEquals(StandbyTint.FLOOR, StandbyTint.share(tint.color), 0.01f)
        // A dark red arrives at the same place: only the hue counts.
        assertEquals(StandbyTint.FLOOR, StandbyTint.share(StandbyTint.of(0x8A0303).color), 0.01f)
    }

    @Test
    fun `blue and magenta are weak, cyan and white are not`() {
        assertTrue(StandbyTint.of(0x0000FF).weak)
        assertEquals("#ACACFF", rgb(StandbyTint.of(0x0000FF).color))
        assertTrue(StandbyTint.of(0xFF00FF).weak)
        assertFalse(StandbyTint.of(0x00FFFF).weak)
        assertFalse(StandbyTint.of(0xFFFFFF).weak)
    }

    @Test
    fun `a pale red between the two borders keeps its colour but is weak`() {
        val tint = StandbyTint.of(0xFFA0A0)
        assertEquals("#FFA0A0", rgb(tint.color))
        assertTrue(tint.weak)
    }

    @Test
    fun `no colour ends below the floor, and the alpha byte does not matter`() {
        for (color in listOf(0x000001, 0x010000, 0x007DFF, 0xFF8000, 0x8A0303, 0x123456, 0x000000)) {
            assertTrue(rgb(color), StandbyTint.share(StandbyTint.of(color).color) >= StandbyTint.FLOOR - 0.01f)
        }
        assertEquals(StandbyTint.of(0xFF0000).color, StandbyTint.of(0xFFFF0000.toInt()).color)
        assertEquals("#FFFF00", rgb(StandbyTint.of(0x000000).color))
    }
}
