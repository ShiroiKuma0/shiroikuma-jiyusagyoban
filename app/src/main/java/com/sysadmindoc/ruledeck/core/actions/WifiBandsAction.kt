package com.sysadmindoc.ruledeck.core.actions

import android.net.wifi.WifiManager
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult

/**
 * Ask the platform which Wi-Fi bands and standards THIS firmware will use — `WifiManager`'s own
 * answers (`is6GHzBandSupported()` and its siblings), which `adb shell` cannot reach.
 *
 * What the chip could do is beside the point: a `false` here means that the firmware never uses that
 * band. Every call is made on its own and caught on its own, so a build that lacks one method (the
 * 2.4 GHz and 60 GHz questions are newer than the 5 and 6 GHz ones, and EMUI under-reports its SDK
 * level, so the level is not asked) answers `unknown` for that one and still answers the others.
 */
class WifiBandsAction : DeclaredAction(ActionCatalog.require("wifi.bands")) {

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val varName = (args["var"] ?: args["variable"])?.trim()?.trimStart('%')?.ifBlank { null } ?: DEFAULT_VARIABLE
        val wifi = ctx.app.applicationContext.getSystemService(WifiManager::class.java)
            ?: return ActionResult.Failure("wifi.bands could not reach the Wi-Fi service")

        val answers = linkedMapOf(
            "24" to ask { wifi.is24GHzBandSupported },
            "5" to ask { wifi.is5GHzBandSupported },
            "6" to ask { wifi.is6GHzBandSupported },
            "60" to ask { wifi.is60GHzBandSupported },
            "ax" to ask { wifi.isWifiStandardSupported(STANDARD_11AX) },
            "be" to ask { wifi.isWifiStandardSupported(STANDARD_11BE) },
        )
        answers.forEach { (key, value) -> ctx.variables.set("${varName}_$key", value) }
        ctx.logger("wifi.bands: " + answers.entries.joinToString { "${it.key}=${it.value}" })
        return ActionResult.Success
    }

    /** `true`, `false`, or `unknown` when this build does not have the method or refuses the call. */
    private inline fun ask(question: () -> Boolean): String = try {
        question().toString()
    } catch (_: Throwable) {
        // NoSuchMethodError on an older build is an Error, not an Exception — hence Throwable.
        UNKNOWN
    }

    companion object {
        const val DEFAULT_VARIABLE = "wifi"
        const val UNKNOWN = "unknown"
        // ScanResult.WIFI_STANDARD_11AX / _11BE, as plain numbers: the second is newer than our minSdk.
        const val STANDARD_11AX = 6
        const val STANDARD_11BE = 8
    }
}
