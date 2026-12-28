package com.sysadmindoc.ruledeck.standby

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StandbyHoldTest {
    @After
    fun down() {
        StandbyHold.leave()
    }

    @Test
    fun withoutTheClockNothingIsPutAside() {
        var ran = 0
        assertFalse(StandbyHold.putAside("widget.refresh") { ran++ })
        assertTrue(StandbyHold.leave().isEmpty())
        assertEquals(0, ran)
    }

    @Test
    fun underTheClockTheWorkWaitsAndIsHandedOutOnceWhenItLeaves() {
        val ran = ArrayList<String>()
        StandbyHold.enter()
        assertTrue(StandbyHold.up)
        // Sixty minutes under the clock are sixty refreshes asked for — and one made.
        repeat(60) { n -> assertTrue(StandbyHold.putAside("widget.refresh") { ran += "refresh $n" }) }
        assertTrue(StandbyHold.putAside("other") { ran += "other" })
        assertTrue(ran.isEmpty())

        StandbyHold.leave().forEach { it() }
        assertFalse(StandbyHold.up)
        assertEquals(listOf("refresh 59", "other"), ran)
        // Handed out once.
        assertTrue(StandbyHold.leave().isEmpty())
    }

    @Test
    fun workPutAsideByTheWorkItselfIsDoneAtOnce() {
        // The widgets' redraw puts itself aside; run after the clock has left it must not wait again.
        var ran = 0
        fun refresh() {
            if (StandbyHold.putAside("widget.refresh") { refresh() }) return
            ran++
        }
        StandbyHold.enter()
        refresh()
        assertEquals(0, ran)
        StandbyHold.leave().forEach { it() }
        assertEquals(1, ran)
    }

    @Test
    fun aListenerHearsTheClockComeAndGoOnceEach() {
        val heard = ArrayList<Boolean>()
        val listening = StandbyHold.listen { heard += it }
        // No clock, no word: leaving a clock that is not up says nothing.
        StandbyHold.leave()
        StandbyHold.enter()
        StandbyHold.leave()
        StandbyHold.leave()
        assertEquals(listOf(true, false), heard)
        listening.close()
        StandbyHold.enter()
        assertEquals(listOf(true, false), heard)
    }
}
