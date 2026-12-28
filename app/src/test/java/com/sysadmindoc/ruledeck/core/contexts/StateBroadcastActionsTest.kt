package com.sysadmindoc.ruledeck.core.contexts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StateBroadcastActionsTest {
    private val battery = "android.intent.action.BATTERY_CHANGED"

    @Test fun `only the battery's conditions hear the battery`() {
        assertEquals(setOf(battery), stateBroadcastActions("charging"))
        assertEquals(setOf(battery), stateBroadcastActions("battery_level"))
        listOf("screen", "unlocked", "headphones", "power_save", "airplane", "standby", "wifi", "vpn", "memo_recording")
            .forEach { assertTrue(it, battery !in stateBroadcastActions(it)) }
    }

    @Test fun `the screen's conditions hear the screen and the unlock`() {
        val screen = setOf("android.intent.action.SCREEN_ON", "android.intent.action.SCREEN_OFF", "android.intent.action.USER_PRESENT")
        assertEquals(screen, stateBroadcastActions("screen"))
        assertEquals(screen, stateBroadcastActions("unlocked"))
    }

    @Test fun `a state the app publishes itself needs no broadcast`() {
        listOf("standby", "memo_recording", "gengoshima_capture", "recording", "wifi", "wifi_connected", "vpn", "proximity", "orientation")
            .forEach { assertTrue(it, stateBroadcastActions(it).isEmpty()) }
    }

    @Test fun `no key, or one that could not be resolved, hears everything`() {
        val all = stateBroadcastActions(null)
        assertEquals(all, stateBroadcastActions(UNRESOLVED_STATE_KEY))
        assertTrue(all.size >= 7)
        assertTrue(all.containsAll(stateBroadcastActions("charging") + stateBroadcastActions("screen") + stateBroadcastActions("airplane")))
    }
}
