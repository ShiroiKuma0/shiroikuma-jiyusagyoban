package com.sysadmindoc.ruledeck.widget

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TapScreensTest {
    private val own = "shiroikuma.jiyusagyoban"

    @After fun tidy() {
        repeat(4) { TapScreens.left() }
    }

    @Test fun `this app is in front when it was opened`() {
        assertTrue(TapScreens.passesForFront(own, own))
    }

    @Test fun `the screen of a tap does not pass for this app in front`() {
        TapScreens.entered()
        assertFalse(TapScreens.passesForFront(own, own))
        TapScreens.left()
        assertTrue(TapScreens.passesForFront(own, own))
    }

    @Test fun `the screen of a tap is known by its name, up or gone`() {
        assertTrue(TapScreens.isTapScreen(own, "com.opentasker.widget.TaskRunActivity", own))
        assertFalse(TapScreens.isTapScreen(own, "com.opentasker.app.MainActivity", own))
        assertFalse(TapScreens.isTapScreen(own, null, own))
        assertFalse(TapScreens.isTapScreen("shiroikuma.raikidoban", "com.opentasker.widget.TaskRunActivity", own))
        assertEquals(com.opentasker.widget.TaskRunActivity::class.java.name, TapScreens.TAP_SCREEN)
    }

    @Test fun `another app is in front whatever a tap does`() {
        TapScreens.entered()
        assertTrue(TapScreens.passesForFront("shiroikuma.raikidoban", own))
    }

    @Test fun `two taps at once, and one screen more destroyed than created`() {
        TapScreens.entered()
        TapScreens.entered()
        TapScreens.left()
        assertFalse(TapScreens.passesForFront(own, own))
        TapScreens.left()
        TapScreens.left()
        assertTrue(TapScreens.passesForFront(own, own))
        TapScreens.entered()
        assertFalse(TapScreens.passesForFront(own, own))
    }
}
