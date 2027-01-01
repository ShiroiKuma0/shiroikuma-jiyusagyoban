package com.sysadmindoc.ruledeck.core.actions

import org.junit.Assert.assertEquals
import org.junit.Test

class AppCycleTest {
    private val self = "own"

    private fun AppCycle.go(mru: List<String>, forward: Boolean = false): AppCycle.Step =
        step(mru, self, forward).also { if (it is AppCycle.Step.To) launched(it.app) }

    @Test
    fun previousAndNextStepThroughTheApps() {
        val cycle = AppCycle()
        assertEquals(AppCycle.Step.To("b"), cycle.go(listOf("a", "b", "c")))
        // the launch put b in front; the snapshot stays, so the next step goes on to c
        assertEquals(AppCycle.Step.To("c"), cycle.go(listOf("b", "a", "c")))
        assertEquals(AppCycle.Step.To("b"), cycle.go(listOf("c", "b", "a"), forward = true))
    }

    @Test
    fun aSwipeWithOneAppKnownDoesNotStickToIt() {
        val cycle = AppCycle()
        // just after a start of the app: only the app in front is known
        assertEquals(AppCycle.Step.Nothing, cycle.go(listOf("a")))
        // other apps were opened, and the swipe is made in the first app again
        assertEquals(AppCycle.Step.To("b"), cycle.go(listOf("a", "b", "c")))
    }

    @Test
    fun aSnapshotOfOneAppIsRenewed() {
        val cycle = AppCycle()
        // our own app in front and one other known: the swipe goes there
        assertEquals(AppCycle.Step.To("a"), cycle.go(listOf(self, "a")))
        // a is in front and was launched by the cycle; more apps are known now
        assertEquals(AppCycle.Step.To("b"), cycle.go(listOf("a", "b", "c")))
    }

    @Test
    fun theEndOfTheListIsNoSwitchAndNoError() {
        val cycle = AppCycle()
        assertEquals(AppCycle.Step.AtEnd, cycle.go(listOf("a", "b"), forward = true))
        assertEquals(AppCycle.Step.Nothing, cycle.go(emptyList()))
        assertEquals(AppCycle.Step.Nothing, cycle.go(listOf(self)))
    }
}
