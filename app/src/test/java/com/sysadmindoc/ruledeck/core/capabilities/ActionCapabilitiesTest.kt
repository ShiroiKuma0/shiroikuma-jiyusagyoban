package com.sysadmindoc.ruledeck.core.capabilities

import com.sysadmindoc.ruledeck.core.power.ShizukuPowerBackend
import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionCapabilitiesTest {
    @Test
    fun unsupportedActionsCannotBeAddedFromUi() {
        // `wifi.toggle` is NOT in this list any more: the fork drives it through Shizuku, so it is
        // setup-gated and addable. Nor is `reboot` (2026-11-29): the shell user may reboot, so it
        // runs through the plain Shizuku shell. The Quick Settings tile update is unimplemented.
        assertFalse(ActionCapabilityRegistry.get("tile.set").canAdd)
    }

    @Test
    /**
     * The fork ships privileged Shizuku execution (`runElevated`), so these actions are **setup-gated**
     * rather than unsupported: addable, and honest that they need Shizuku installed, running and
     * granted. Upstream's opposite assertion — that this app never ships a privileged transport — is
     * the thing the fork exists to change.
     */
    fun elevatedActionsAreSetupGatedOnShizuku() {
        // The hotspot is a framework call with its own SDK floor; theHotspotActionNeedsAndroidEleven… covers it.
        (ShizukuPowerBackend.elevatedActionIds - ShizukuPowerBackend.frameworkActionIds).forEach { actionId ->
            val capability = ActionCapabilityRegistry.get(actionId)
            assertEquals("$actionId should be setup-gated", CapabilityLevel.RequiresSetup, capability.level)
            assertTrue("$actionId must remain addable", capability.canAdd)
            // Shizuku for most; `screen.off` is driven by the accessibility service's global action
            // instead. Either way the gate must be a real, named requirement the Setup tab can resolve.
            assertTrue(
                "$actionId must name a resolvable requirement",
                capability.requirement in setOf(CapabilityRequirement.Shizuku, CapabilityRequirement.Accessibility),
            )
        }
    }

    @Test
    fun theHotspotActionNeedsAndroidElevenAndThenShizukuSetup() {
        val current = ActionCapabilityRegistry.hotspotCapabilityForSdk(30)
        val old = ActionCapabilityRegistry.hotspotCapabilityForSdk(29)

        assertEquals(CapabilityLevel.RequiresSetup, current.level)
        assertTrue(current.canAdd)
        assertTrue(current.reason.contains("Shizuku"))
        assertEquals(CapabilityLevel.Unsupported, old.level)
        assertFalse(old.canAdd)
        assertTrue(old.reason.contains("Android 11"))
    }

    @Test
    fun rebootIsSetupGatedOnShizukuLikePowerOff() {
        // Marked Unsupported it could not even be run: the pre-flight refuses a task that holds an
        // unsupported step. The shell user may reboot (`svc power reboot`), so Shizuku is enough.
        val capability = ActionCapabilityRegistry.get("reboot")

        assertEquals(CapabilityLevel.RequiresSetup, capability.level)
        assertTrue(capability.canAdd)
        assertEquals(CapabilityRequirement.Shizuku, capability.requirement)
    }

    @Test
    fun termuxScriptActionRequiresSetup() {
        val capability = ActionCapabilityRegistry.get("script.termux.run")

        assertTrue(capability.canAdd)
        assertEquals(CapabilityLevel.RequiresSetup, capability.level)
        assertTrue("Termux" in capability.reason)
    }

    @Test
    fun smsActionsCanBeAddedAndNeedTheSmsPermission() {
        val capability = ActionCapabilityRegistry.get("sms.send")

        assertTrue(capability.canAdd)
        assertTrue("SMS permission" in capability.reason)
    }

    @Test
    fun android17AudioCapabilitiesRemainAddableWithRuntimeEligibilityWarning() {
        val output = ActionCapabilityRegistry.audioOutputCapabilityForSdk(37, "Uses Android TTS.")
        val mediaKey = ActionCapabilityRegistry.mediaKeyCapabilityForSdk(37, "Dispatches a media key.")
        val volume = ActionCapabilityRegistry.volumeCapabilityForSdk(37, "Changes a media stream.")

        assertEquals(CapabilityLevel.RequiresSetup, output.level)
        assertEquals(CapabilityLevel.RequiresSetup, mediaKey.level)
        assertEquals(CapabilityLevel.RequiresSetup, volume.level)
        assertTrue(output.canAdd)
        assertTrue(output.reason.contains("while-in-use eligible foreground service"))
        assertTrue(mediaKey.reason.contains("media-key dispatch"))
        assertTrue(volume.reason.contains("volume changes"))
    }

    @Test
    fun preAndroid17AudioCapabilitiesRemainAvailable() {
        val output = ActionCapabilityRegistry.audioOutputCapabilityForSdk(36, "Uses Android TTS.")
        val mediaKey = ActionCapabilityRegistry.mediaKeyCapabilityForSdk(36, "Dispatches a media key.")
        val volume = ActionCapabilityRegistry.volumeCapabilityForSdk(36, "Changes a media stream.")

        assertEquals(CapabilityLevel.Supported, output.level)
        assertEquals(CapabilityLevel.Supported, mediaKey.level)
        assertEquals(CapabilityLevel.RequiresSetup, volume.level)
        assertTrue(output.canAdd)
        assertTrue(mediaKey.canAdd)
        assertTrue(volume.canAdd)
    }

    @Test
    fun unknownActionsFailClosedUntilClassified() {
        assertFalse(ActionCapabilityRegistry.get("plugin.example").canAdd)
        assertEquals(CapabilityLevel.Unsupported, ActionCapabilityRegistry.get("plugin.example").level)
    }
}
