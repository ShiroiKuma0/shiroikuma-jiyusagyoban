package com.sysadmindoc.ruledeck.core.connection

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.content.ContextWrapper
import android.net.wifi.ScanResult
import android.net.wifi.WifiConfiguration
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.Looper
import java.lang.reflect.InvocationTargetException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * The privileged half of the connection panel's pickers, running in a Shizuku-spawned process as
 * `shell` (白い熊, 2026-12-03).
 *
 * Why a UserService and not a shell command: `cmd wifi connect-network` makes a NEW network and wants
 * its passphrase, it cannot join a saved one by its id; and Bluetooth has no shell command at all on
 * the Mate XT (`cmd bluetooth_manager` answers “No shell command implementation”). The calls that do
 * it are `IWifiManager.connect` and the Bluetooth connect calls, which the shell user may make and an
 * app may not.
 *
 * Everything is reflective on purpose: the signatures moved between Android 12, 13 and 14, and EMUI
 * 14 sits on the oldest of them. A miss returns a readable reason instead of throwing, so the panel
 * can write it into its record.
 */
@Suppress("DEPRECATION")
@SuppressLint("MissingPermission")
class ConnectionBridgeService : IConnectionBridge.Stub {

    /** This process's own Context, where Shizuku hands one over (13 on); the hands-free profile needs it. */
    private val context: Context?

    @Suppress("unused")
    constructor() : super() {
        context = null
    }

    @Suppress("unused")
    constructor(context: Context) : super() {
        this.context = context
    }

    override fun destroy() {
        System.exit(0)
    }

    // --- Wi-Fi ---------------------------------------------------------------------------------

    override fun wifiConnect(networkId: Int): String {
        if (networkId < 0) return "invalid network id $networkId"
        val wifi = wifiManager() ?: return "the Wi-Fi service is not available"
        val reasons = ArrayList<String>()
        // `connect(config, netId, listener[, package][, extras])` is what the Wi-Fi settings page
        // calls; `enableNetwork(netId, disableOthers, package)` is the older way to the same end.
        for (name in listOf("connect", "enableNetwork")) {
            val method = wifi.javaClass.methods.filter { it.name == name }.maxByOrNull { it.parameterTypes.size }
            if (method == null) {
                reasons += "$name: missing on this build"
                continue
            }
            val args = method.parameterTypes.map { type ->
                when (type) {
                    Int::class.javaPrimitiveType -> networkId
                    Boolean::class.javaPrimitiveType -> true
                    String::class.java -> SHELL_PACKAGE
                    Bundle::class.java -> Bundle()
                    else -> null
                }
            }.toTypedArray()
            try {
                if (method.invoke(wifi, *args) == false) {
                    reasons += "$name: refused"
                    continue
                }
                return ""
            } catch (t: Throwable) {
                reasons += "$name: ${reason(t)}"
            }
        }
        return reasons.joinToString("; ")
    }

    override fun wifiDisconnect(): String {
        val wifi = wifiManager() ?: return "the Wi-Fi service is not available"
        val method = wifi.javaClass.methods.firstOrNull { it.name == "disconnect" }
            ?: return "disconnect: missing on this build"
        val args = method.parameterTypes.map { if (it == String::class.java) SHELL_PACKAGE else null }.toTypedArray()
        return try {
            if (method.invoke(wifi, *args) == false) "disconnect: refused" else ""
        } catch (t: Throwable) {
            "disconnect: ${reason(t)}"
        }
    }

    override fun wifiScan(): String = try {
        val wifi = wifiManager()
        val method = wifi?.javaClass?.methods?.firstOrNull { it.name == "getScanResults" }
        if (wifi == null || method == null) {
            ""
        } else {
            // (callingPackage[, attributionTag]) — the package must be one of this uid's own.
            var packageGiven = false
            val args = method.parameterTypes.map { type ->
                if (type == String::class.java && !packageGiven) {
                    packageGiven = true
                    SHELL_PACKAGE
                } else {
                    null
                }
            }.toTypedArray()
            val answer = method.invoke(wifi, *args)
            // A plain list on Android 12, a ParceledListSlice from 13 on.
            val list = answer as? List<*>
                ?: answer?.javaClass?.methods?.firstOrNull { it.name == "getList" && it.parameterTypes.isEmpty() }
                    ?.invoke(answer) as? List<*>
            list.orEmpty().filterIsInstance<ScanResult>().mapNotNull { result ->
                @Suppress("DEPRECATION")
                val ssid = result.SSID
                if (ssid.isNullOrEmpty()) {
                    null
                } else {
                    val caps = result.capabilities.orEmpty().replace('\t', ' ')
                    "${result.level}\t${result.frequency}\t$caps\t${result.BSSID.orEmpty()}\t${ssid.replace('\n', ' ')}"
                }
            }.joinToString("\n")
        }
    } catch (t: Throwable) {
        ""
    }

    override fun wifiConnectAt(networkId: Int, bssid: String): String {
        val wifi = wifiManager() ?: return "the Wi-Fi service is not available"
        val config = try {
            savedConfig(wifi, networkId)
        } catch (t: Throwable) {
            return "saved networks: ${reason(t)}"
        } ?: return "the saved network $networkId was not found"
        // `connect(config, netId, listener)` with a configuration first updates the saved network and
        // then connects to it. The password comes back masked ("*"), which the service reads as
        // "unchanged", so nothing but the access point is touched.
        return try {
            config.BSSID = bssid
            val method = wifi.javaClass.methods.filter { it.name == "connect" }.maxByOrNull { it.parameterTypes.size }
                ?: return "connect: missing on this build"
            val args = method.parameterTypes.map<Class<*>, Any?> { type ->
                when (type) {
                    WifiConfiguration::class.java -> config
                    Int::class.javaPrimitiveType -> -1
                    String::class.java -> SHELL_PACKAGE
                    Bundle::class.java -> Bundle()
                    else -> null
                }
            }.toTypedArray()
            method.invoke(wifi, *args)
            ""
        } catch (t: Throwable) {
            "connect: ${reason(t)}"
        }
    }

    override fun wifiRelease(networkId: Int): String {
        val wifi = wifiManager() ?: return "the Wi-Fi service is not available"
        return try {
            val config = savedConfig(wifi, networkId) ?: return "the saved network $networkId was not found"
            if (config.BSSID == null || config.BSSID == ANY_BSSID) return ""
            // "any" is the service's own word for "no particular access point".
            config.BSSID = ANY_BSSID
            val method = wifi.javaClass.methods.firstOrNull { it.name == "save" } ?: return "save: missing on this build"
            val args = method.parameterTypes.map<Class<*>, Any?> { type ->
                when (type) {
                    WifiConfiguration::class.java -> config
                    String::class.java -> SHELL_PACKAGE
                    else -> null
                }
            }.toTypedArray()
            method.invoke(wifi, *args)
            ""
        } catch (t: Throwable) {
            "save: ${reason(t)}"
        }
    }

    override fun wifiPinned(networkId: Int): String {
        val wifi = wifiManager() ?: return "!the Wi-Fi service is not available"
        return try {
            val config = savedConfig(wifi, networkId) ?: return "!the saved network $networkId was not found"
            config.BSSID?.takeIf { it != ANY_BSSID }.orEmpty()
        } catch (t: Throwable) {
            "!${reason(t)}"
        }
    }

    override fun wifiPassword(networkId: Int): String {
        val wifi = wifiManager() ?: return "!the Wi-Fi service is not available"
        return try {
            // One saved network can come back once per security type (WPA2 and WPA3 of a network that
            // offers both); they share the id and the password.
            val configs = savedConfigs(wifi, "getPrivilegedConfiguredNetworks").filter { it.networkId == networkId }
            if (configs.isEmpty()) return "!the saved network $networkId was not found"
            val hidden = if (configs.any { it.hiddenSSID }) 1 else 0
            fun has(config: WifiConfiguration, bit: Int) = config.allowedKeyManagement?.get(bit) == true
            val key = configs.firstNotNullOfOrNull { it.preSharedKey?.takeIf(String::isNotEmpty) }
            val wep = configs.firstNotNullOfOrNull { it.wepKeys?.firstOrNull()?.takeIf(String::isNotEmpty) }
            when {
                key == MASKED || wep == MASKED -> "!the phone gave the password masked"
                key != null -> {
                    val kind = if (configs.none { has(it, KEY_MGMT_WPA_PSK) } && configs.any { has(it, KEY_MGMT_SAE) }) "SAE" else "WPA"
                    "$kind\t$hidden\t${unquoted(key)}"
                }
                wep != null -> "WEP\t$hidden\t${unquoted(wep)}"
                configs.any { has(it, KEY_MGMT_WPA_EAP) || has(it, KEY_MGMT_IEEE8021X) } -> "EAP\t$hidden\t"
                else -> "nopass\t$hidden\t"
            }
        } catch (t: Throwable) {
            "!${reason(t)}"
        }
    }

    /** A passphrase is held in double quotes; a raw key (64 hexadecimal digits) is held bare. */
    private fun unquoted(key: String): String =
        if (key.length >= 2 && key.startsWith('"') && key.endsWith('"')) key.substring(1, key.length - 1) else key

    /** The saved network as the service holds it; its password is masked. */
    private fun savedConfig(wifi: Any, networkId: Int): WifiConfiguration? =
        savedConfigs(wifi, "getConfiguredNetworks").firstOrNull { it.networkId == networkId }

    /**
     * The saved networks: `getConfiguredNetworks` masks every password, `getPrivilegedConfiguredNetworks`
     * (READ_WIFI_CREDENTIAL) hands them over.
     */
    private fun savedConfigs(wifi: Any, call: String): List<WifiConfiguration> {
        val method = wifi.javaClass.methods.firstOrNull { it.name == call }
            ?: throw NoSuchMethodException("$call: missing on this build")
        // (callingPackage, featureId[, callerNetworksOnly][, extras]) — the package must be one of this uid's own.
        var packageGiven = false
        val args = method.parameterTypes.map<Class<*>, Any?> { type ->
            when {
                type == String::class.java && !packageGiven -> {
                    packageGiven = true
                    SHELL_PACKAGE
                }
                type == Boolean::class.javaPrimitiveType -> false
                type == Bundle::class.java -> Bundle()
                else -> null
            }
        }.toTypedArray()
        val answer = method.invoke(wifi, *args)
        val list = answer as? List<*>
            ?: answer?.javaClass?.methods?.firstOrNull { it.name == "getList" && it.parameterTypes.isEmpty() }
                ?.invoke(answer) as? List<*>
        return list.orEmpty().filterIsInstance<WifiConfiguration>()
    }

    private fun wifiManager(): Any? = try {
        val binder = Class.forName("android.os.ServiceManager")
            .getMethod("getService", String::class.java)
            .invoke(null, "wifi") as? IBinder
        if (binder == null) {
            null
        } else {
            Class.forName("android.net.wifi.IWifiManager\$Stub")
                .getMethod("asInterface", IBinder::class.java)
                .invoke(null, binder)
        }
    } catch (t: Throwable) {
        null
    }

    // --- Bluetooth -----------------------------------------------------------------------------

    override fun bluetoothDevices(): String = try {
        val adapter = adapter()
        if (adapter == null) {
            "!no Bluetooth adapter"
        } else {
            val isConnected = BluetoothDevice::class.java.getMethod("isConnected")
            adapter.bondedDevices.orEmpty().joinToString("\n") { device ->
                val connected = runCatching { isConnected.invoke(device) == true }.getOrDefault(false)
                val alias = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) runCatching { device.alias }.getOrNull() else null
                val name = alias?.takeIf { it.isNotBlank() }
                    ?: runCatching { device.name }.getOrNull()?.takeIf { it.isNotBlank() }
                    ?: device.address
                "${device.address}\t${if (connected) 1 else 0}\t${name.replace('\n', ' ').replace('\t', ' ')}"
            }
        }
    } catch (t: Throwable) {
        "!${reason(t)}"
    }

    override fun bluetoothConnect(address: String, connect: Boolean): String {
        val adapter = adapter() ?: return "no Bluetooth adapter"
        val device = try {
            adapter.getRemoteDevice(address)
        } catch (t: Throwable) {
            return "invalid address $address"
        }
        val reasons = ArrayList<String>()
        // 1. Every profile at once, as the Bluetooth settings page does it: on the device itself from
        //    Android 14 on, on the adapter before that.
        val all = listOf<Pair<Any, String>>(
            device to (if (connect) "connect" else "disconnect"),
            adapter to (if (connect) "connectAllEnabledProfiles" else "disconnectAllEnabledProfiles"),
        )
        for ((target, name) in all) {
            val method = target.javaClass.methods.firstOrNull {
                it.name == name && (it.parameterTypes.isEmpty() ||
                    (it.parameterTypes.size == 1 && it.parameterTypes[0] == BluetoothDevice::class.java))
            } ?: continue
            try {
                val answer = if (method.parameterTypes.isEmpty()) method.invoke(target) else method.invoke(target, device)
                if (accepted(answer)) return ""
                reasons += "$name: refused ($answer)"
            } catch (t: Throwable) {
                reasons += "$name: ${reason(t)}"
            }
        }
        // 2. The hands-free profile alone. The shell user may always make this call (it asks for
        //    MODIFY_PHONE_STATE, not for the privileged Bluetooth permission), and once one profile
        //    of a headset is up the phone brings up its others by itself.
        try {
            if (viaHeadset(adapter, device, connect)) return ""
            reasons += "headset: refused"
        } catch (t: Throwable) {
            reasons += "headset: ${reason(t)}"
        }
        return reasons.joinToString("; ")
    }

    private fun viaHeadset(adapter: BluetoothAdapter, device: BluetoothDevice, connect: Boolean): Boolean {
        val ready = CountDownLatch(1)
        var proxy: BluetoothProfile? = null
        val listener = object : BluetoothProfile.ServiceListener {
            override fun onServiceConnected(profile: Int, found: BluetoothProfile) {
                proxy = found
                ready.countDown()
            }

            override fun onServiceDisconnected(profile: Int) = Unit
        }
        // The profile reads its Context's application info (an empty wrapper fails there, seen on the
        // Mate XT 2026-12-03), so it gets the one Shizuku made for this process.
        check(adapter.getProfileProxy(context ?: ContextWrapper(null), listener, BluetoothProfile.HEADSET)) { "no hands-free profile" }
        check(ready.await(4, TimeUnit.SECONDS)) { "the hands-free profile did not answer" }
        val headset = proxy ?: return false
        return try {
            val method = headset.javaClass.getMethod(if (connect) "connect" else "disconnect", BluetoothDevice::class.java)
            accepted(method.invoke(headset, device))
        } finally {
            runCatching { adapter.closeProfileProxy(BluetoothProfile.HEADSET, headset) }
        }
    }

    /** `true`, the status 0 (“success”, Android 13 on) or no answer at all (a void call that did not throw). */
    private fun accepted(answer: Any?): Boolean = answer == null || answer == true || answer == 0

    @Suppress("DEPRECATION")
    private fun adapter(): BluetoothAdapter? {
        // The adapter makes a Handler on the main looper; Shizuku's starter prepares one, and where
        // it did not, this thread's will do for that.
        if (Looper.getMainLooper() == null) runCatching { Looper.prepareMainLooper() }
        return runCatching { BluetoothAdapter.getDefaultAdapter() }.getOrNull()
    }

    /** The cause carries the real SecurityException; the reflection wrapper's own message is useless. */
    private fun reason(t: Throwable): String {
        val cause = (t as? InvocationTargetException)?.cause ?: t.cause ?: t
        return "${cause.javaClass.simpleName}: ${cause.message ?: "no detail"}"
    }

    private companion object {
        const val SHELL_PACKAGE = "com.android.shell"
        const val ANY_BSSID = "any"
        const val MASKED = "*"

        // WifiConfiguration.KeyMgmt; SAE is hidden from apps before Android 10's later SDKs.
        const val KEY_MGMT_WPA_PSK = 1
        const val KEY_MGMT_WPA_EAP = 2
        const val KEY_MGMT_IEEE8021X = 3
        const val KEY_MGMT_SAE = 8
    }
}
