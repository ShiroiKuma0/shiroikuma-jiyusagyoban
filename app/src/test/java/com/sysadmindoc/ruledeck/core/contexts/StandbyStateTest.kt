package com.sysadmindoc.ruledeck.core.contexts

import com.sysadmindoc.ruledeck.core.model.ContextSpec
import com.sysadmindoc.ruledeck.core.model.ContextType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StandbyStateTest {
    private val whileUp = ContextSpec(ContextType.STATE, mapOf("key" to "standby", "value" to "true"))
    private val notWhileUp = whileUp.copy(invert = true)
    private fun state(up: Boolean) = ContextEvent("state", true, mapOf("standby" to up.toString(), "screen" to "on"))

    @Test fun `the state is its own key`() {
        assertEquals("standby", stateContextKey(whileUp))
    }

    @Test fun `a profile can test that the clock is up`() {
        assertTrue(ContextMatchEvaluator.matches(whileUp, state(up = true)))
        assertFalse(ContextMatchEvaluator.matches(whileUp, state(up = false)))
    }

    @Test fun `the screen is on under the clock, so only this state tells the two apart`() {
        val screenOn = ContextSpec(ContextType.STATE, mapOf("key" to "screen", "value" to "on"))
        assertTrue(ContextMatchEvaluator.matches(screenOn, state(up = true)))
        assertTrue(ContextMatchEvaluator.matches(screenOn, state(up = false)))
    }

    @Test fun `the state is known from the start, as off`() {
        // "Not while the clock is up" must hold on a phone whose clock has never come up.
        assertTrue(stateMatches("standby=false", mapOf("standby" to "false")))
    }
}
