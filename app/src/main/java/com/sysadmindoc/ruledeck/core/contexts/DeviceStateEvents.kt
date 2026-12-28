package com.sysadmindoc.ruledeck.core.contexts

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Wi-Fi and connectivity facts, published by their monitors and read by every STATE matcher.
 *
 * What is exposed is the *merged* state of both families, not the most recent patch. The two
 * families used to share one replay slot, so a matcher created after both had published saw only
 * whichever spoke last. That is not a rare case: every profile edit, enable, or disable rebuilds
 * all matchers, and both monitors suppress repeats, so a rebuilt `wifi=Home` matcher could read
 * `wifi_connected` as absent and stay unmatched until the next real Wi-Fi transition. Because the
 * engine still believed the profile was matched, the following disconnect produced no exit event
 * and the exit task never ran.
 */
object DeviceStateEvents {
    /**
     * What the app itself decides is known from the first moment: a recorder and the 言語島 capture
     * mode both die with the process, so a fresh process is doing neither. Left out, the two keys
     * did not exist until the first recording and the first capture, and a context on a key that
     * was never read stays unknown — which keeps its inverted form off as well. `NOT recording=true`
     * therefore never held after a restart, and the volume-down single press, which carries both
     * inverted contexts, fired nothing at all (found 2026-12-14 on a doorbell ring).
     */
    internal val initialState: Map<String, String> = mapOf(
        "recording" to "false",
        "gengoshima_capture" to "false",
        "memo_recording" to "false",
        "standby" to "false",
    )

    private val state = MutableStateFlow(initialState)

    /** Everything published so far, so a late collector starts with the full picture. */
    val events: StateFlow<Map<String, String>> = state.asStateFlow()

    /** Private marker explaining why a connected network's name is unknown; blank when it is known. */
    const val WIFI_SSID_SETUP_MARKER = "_setup_wifi_ssid"

    fun publishWifi(
        ssid: String,
        connected: Boolean,
        ssidUnavailableReason: String = "",
    ) = publish(wifiPatch(ssid, connected, ssidUnavailableReason))

    fun publishConnectivity(
        internet: Boolean,
        networkType: String,
        vpn: Boolean,
    ) = publish(connectivityPatch(internet, networkType, vpn))

    private fun publish(patch: Map<String, String>) {
        state.update { current -> current + patch }
    }

    /** Audio-record state, so a profile STATE context can gate on `recording=true` / `recording=false`. */
    fun publishRecording(active: Boolean) = publish(mapOf("recording" to active.toString()))

    /** A voice memo is being recorded (音声覚書), apart from `recording`: `memo_recording=true`. */
    fun publishMemoRecording(active: Boolean) = publish(mapOf("memo_recording" to active.toString()))

    /**
     * The always-on clock of 常時表示 is up: `standby=true`. While it is, the screen counts as on for
     * Android although nobody looks at what lies under the clock, so a profile whose task only
     * redraws something there carries `NOT standby=true` and rests.
     */
    fun publishStandby(up: Boolean) = publish(mapOf("standby" to up.toString()))

    /** 言語島 walk-capture mode, so 物理鍵's profiles can route vol-down singles: `gengoshima_capture=true`. */
    fun publishGengoshimaCapture(active: Boolean) = publish(mapOf("gengoshima_capture" to active.toString()))

    internal fun wifiPatch(
        ssid: String,
        connected: Boolean,
        ssidUnavailableReason: String = "",
    ): Map<String, String> {
        val normalizedSsid = ssid.trim().ifBlank { "Unknown" }
        return mapOf(
            "wifi" to if (connected) normalizedSsid else "disconnected",
            "wifi_ssid" to if (connected) normalizedSsid else "",
            "wifi_connected" to connected.toString(),
            // Written on every patch so a reason from an earlier connection cannot outlive it.
            WIFI_SSID_SETUP_MARKER to if (connected) ssidUnavailableReason else "",
        )
    }

    internal fun connectivityPatch(
        internet: Boolean,
        networkType: String,
        vpn: Boolean,
    ): Map<String, String> = mapOf(
        "internet" to internet.toString(),
        "network_type" to networkType,
        "vpn" to vpn.toString(),
    )
}
