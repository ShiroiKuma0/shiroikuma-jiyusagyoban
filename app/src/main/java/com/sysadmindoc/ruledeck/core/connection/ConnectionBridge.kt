package com.sysadmindoc.ruledeck.core.connection

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.net.wifi.WifiManager
import android.os.Build
import android.os.IBinder
import com.sysadmindoc.ruledeck.BuildConfig
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.core.shizuku.ShizukuShell
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import rikka.shizuku.Shizuku

/** A Wi-Fi network the phone has saved. */
data class SavedNetwork(val id: Int, val ssid: String)

/** The Wi-Fi network the phone is connected to right now; [frequency] in MHz, 0 when unknown. */
data class WifiNow(val ssid: String, val networkId: Int, val frequency: Int = 0)

/**
 * The password of a saved network: [kind] is WPA, SAE or WEP, `nopass` for an open network and `EAP`
 * for one without a password of its own. [failure] says why it could not be read.
 */
data class WifiSecret(val kind: String = "", val hidden: Boolean = false, val password: String = "", val failure: String? = null) {
    // A password must not reach a log through a stray string template.
    override fun toString(): String = "WifiSecret($kind)"
}

/** How a network is secured, and the word `cmd wifi connect-network` wants for it (null = it cannot join it). */
enum class WifiSecurity(val shellWord: String?, val needsPassword: Boolean) {
    OPEN("open", false),
    OWE("owe", false),
    WPA2("wpa2", true),
    WPA3("wpa3", true),
    OTHER(null, false),
}

/** One access point in range: a network usually has one per band, a large one many. */
data class AccessPoint(val ssid: String, val bssid: String, val frequency: Int, val level: Int, val capabilities: String) {
    val band: WifiBand get() = WifiBand.of(frequency)
    val security: WifiSecurity get() = ConnectionBridge.securityOf(capabilities)
}

/** The band a frequency lies in. */
enum class WifiBand(val label: String) {
    GHZ_2_4("2.4 GHz"),
    GHZ_5("5 GHz"),
    GHZ_6("6 GHz"),
    UNKNOWN("");

    companion object {
        fun of(frequency: Int): WifiBand = when (frequency) {
            in 2400..2500 -> GHZ_2_4
            in 4900..5900 -> GHZ_5
            in 5925..7125 -> GHZ_6
            else -> UNKNOWN
        }
    }
}

/** A Bluetooth device a search found. */
data class FoundDevice(val address: String, val name: String, val paired: Boolean)

/** A Bluetooth device the phone is paired with. */
data class PairedDevice(val address: String, val name: String, val connected: Boolean)

/**
 * What the connection panel shows and does about the Wi-Fi network and the Bluetooth devices
 * (白い熊, 2026-12-03).
 *
 * Reading goes the cheapest way that answers: the app's own API first, then a shell command (through
 * Shizuku, or root on a rooted phone), then the privileged bridge. Connecting needs the bridge, and
 * so Shizuku itself: root alone cannot make a binder call.
 *
 * Nothing here may run on the main thread.
 */
@SuppressLint("MissingPermission")
object ConnectionBridge {

    private const val TAG = "ConnectionBridge"
    private const val BIND_TIMEOUT_MS = 8_000L
    private const val NEEDS_SHIZUKU = "Shizuku is not running or has not granted access"

    // --- Wi-Fi ---------------------------------------------------------------------------------

    /** The name of the connected network, or "" — for the tile, so the cheap way is tried first. */
    fun wifiName(context: Context): String = localSsid(context) ?: wifiNow()?.ssid.orEmpty()

    /** The app's own answer; null when the system withholds the name (location off or not granted). */
    private fun localSsid(context: Context): String? = runCatching {
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        @Suppress("DEPRECATION")
        val raw = wifi.connectionInfo?.ssid
        if (raw.isNullOrBlank() || raw == WifiManager.UNKNOWN_SSID) null else raw.removeSurrounding("\"")
    }.getOrNull()

    /** The connected network as `cmd wifi status` tells it, or null when there is none or no shell. */
    fun wifiNow(): WifiNow? {
        if (!ShizukuShell.available()) return null
        return runCatching { parseStatus(ShizukuShell.exec("cmd wifi status").stdout) }.getOrNull()
    }

    /** The saved networks, or null when no shell can be asked. */
    fun savedNetworks(): List<SavedNetwork>? {
        if (!ShizukuShell.available()) return null
        return runCatching { parseNetworks(ShizukuShell.exec("cmd wifi list-networks").stdout) }.getOrNull()
    }

    /** Ask for a fresh scan; the results arrive a few seconds later. */
    fun startScan() {
        if (ShizukuShell.available()) runCatching { ShizukuShell.exec("cmd wifi start-scan") }
    }

    /**
     * The access points in range. `cmd wifi list-scan-results` is of no use here: EMUI masks the names
     * and the addresses it prints for the shell.
     */
    suspend fun accessPoints(context: Context): List<AccessPoint> {
        val local = runCatching {
            val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            wifi.scanResults.orEmpty().mapNotNull { result ->
                @Suppress("DEPRECATION")
                val ssid = result.SSID
                if (ssid.isNullOrEmpty()) null else AccessPoint(ssid, result.BSSID.orEmpty(), result.frequency, result.level, result.capabilities.orEmpty())
            }
        }.getOrDefault(emptyList())
        return local.ifEmpty { parseScan(runCatching { bind(context)?.wifiScan() }.getOrNull().orEmpty()) }
    }

    /** The band of the connection, for the tile: the app's own answer first, then the shell's. */
    fun wifiBand(context: Context): WifiBand {
        val local = runCatching {
            val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            @Suppress("DEPRECATION")
            wifi.connectionInfo?.frequency ?: 0
        }.getOrDefault(0)
        return WifiBand.of(if (local > 0) local else wifiNow()?.frequency ?: 0)
    }

    /** The access point of the connection, or null where the system withholds it. */
    fun wifiBssid(context: Context): String? = runCatching {
        val wifi = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        @Suppress("DEPRECATION")
        wifi.connectionInfo?.bssid?.takeIf { it.isNotBlank() && it != "02:00:00:00:00:00" }
    }.getOrNull()

    /**
     * Join a network the phone has not saved: `cmd wifi connect-network` saves it and connects.
     * Returns null when the command was accepted, else what it answered.
     */
    fun wifiJoinNew(ssid: String, security: WifiSecurity, passphrase: String, bssid: String?): String? {
        val word = security.shellWord ?: return "this kind of network cannot be joined from here"
        if (!ShizukuShell.available()) return NEEDS_SHIZUKU
        val command = buildString {
            append("cmd wifi connect-network ").append(quote(ssid)).append(' ').append(word)
            if (security.needsPassword) append(' ').append(quote(passphrase))
            if (!bssid.isNullOrBlank()) append(" -b ").append(quote(bssid))
        }
        val result = runCatching { ShizukuShell.exec(command) }.getOrElse { return it.message ?: it.toString() }
        val said = (result.stdout + "\n" + result.stderr).trim()
        val refused = result.exitCode != 0 || said.contains("invalid", ignoreCase = true) ||
            said.contains("exception", ignoreCase = true) || said.contains("error", ignoreCase = true)
        return if (refused) said.lineSequence().firstOrNull { it.isNotBlank() } ?: "exit ${result.exitCode}" else null
    }

    /** One word for the device's shell, whatever it holds. */
    internal fun quote(text: String): String = "'" + text.replace("'", "'\\''") + "'"

    /** Connect to a saved network through one access point. Returns null when accepted, else a reason. */
    suspend fun wifiConnectAt(context: Context, networkId: Int, bssid: String): String? {
        val bridge = bind(context) ?: return NEEDS_SHIZUKU
        return try {
            bridge.wifiConnectAt(networkId, bssid).takeIf { it.isNotEmpty() }
        } catch (t: Throwable) {
            service = null
            t.message ?: t.toString()
        }
    }

    /** Free a saved network from the access point [wifiConnectAt] tied it to. */
    suspend fun wifiRelease(context: Context, networkId: Int): String? {
        val bridge = bind(context) ?: return NEEDS_SHIZUKU
        return try {
            bridge.wifiRelease(networkId).takeIf { it.isNotEmpty() }
        } catch (t: Throwable) {
            service = null
            t.message ?: t.toString()
        }
    }

    /** The access point a saved network is tied to (see [wifiConnectAt]); "" when free or unreadable. */
    suspend fun wifiPinned(context: Context, networkId: Int): String {
        val bridge = bind(context) ?: return ""
        return try {
            bridge.wifiPinned(networkId).takeIf { !it.startsWith("!") }.orEmpty()
        } catch (t: Throwable) {
            service = null
            ""
        }
    }

    /** Connect to a saved network. Returns null when the call was accepted, else a reason. */
    suspend fun wifiConnect(context: Context, networkId: Int): String? {
        val bridge = bind(context) ?: return NEEDS_SHIZUKU
        return try {
            bridge.wifiConnect(networkId).takeIf { it.isNotEmpty() }
        } catch (t: Throwable) {
            service = null
            t.message ?: t.toString()
        }
    }

    /** Leave the connected network. Returns null when the call was accepted, else a reason. */
    suspend fun wifiDisconnect(context: Context): String? {
        val bridge = bind(context) ?: return NEEDS_SHIZUKU
        return try {
            bridge.wifiDisconnect().takeIf { it.isNotEmpty() }
        } catch (t: Throwable) {
            service = null
            t.message ?: t.toString()
        }
    }

    /** The password of a saved network, or why it could not be read. Never written to a record. */
    suspend fun wifiPassword(context: Context, networkId: Int): WifiSecret {
        val bridge = bind(context) ?: return WifiSecret(failure = NEEDS_SHIZUKU)
        return try {
            parseSecret(bridge.wifiPassword(networkId))
        } catch (t: Throwable) {
            service = null
            WifiSecret(failure = t.message ?: t.toString())
        }
    }

    /** Forget a saved network, its password with it. True when it is no longer among the saved ones. */
    fun wifiForget(networkId: Int): Boolean {
        if (!ShizukuShell.available()) return false
        runCatching { ShizukuShell.exec("cmd wifi forget-network $networkId") }
        return savedNetworks()?.none { it.id == networkId } == true
    }

    // --- Bluetooth -----------------------------------------------------------------------------

    /** The paired devices and whether each is connected; null when they cannot be read at all. */
    suspend fun pairedDevices(context: Context): List<PairedDevice>? = localDevices(context) ?: bridgeDevices(context)

    /** `BluetoothDevice.isConnected` is not in the SDK; where it is withheld from apps the bridge answers. */
    private fun localDevices(context: Context): List<PairedDevice>? = runCatching {
        val adapter = context.getSystemService(BluetoothManager::class.java)?.adapter ?: return null
        val isConnected = BluetoothDevice::class.java.getMethod("isConnected")
        adapter.bondedDevices.orEmpty().map { device ->
            val alias = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) device.alias else null
            PairedDevice(
                address = device.address,
                name = alias?.takeIf { it.isNotBlank() } ?: device.name?.takeIf { it.isNotBlank() } ?: device.address,
                connected = isConnected.invoke(device) == true,
            )
        }
    }.getOrNull()

    private suspend fun bridgeDevices(context: Context): List<PairedDevice>? {
        val text = try {
            bind(context)?.bluetoothDevices()
        } catch (t: Throwable) {
            service = null
            null
        } ?: return null
        return parseDevices(text)
    }

    /** Connect or disconnect a paired device. Returns null when a call was accepted, else the reasons. */
    suspend fun bluetoothConnect(context: Context, address: String, connect: Boolean): String? {
        val bridge = bind(context) ?: return NEEDS_SHIZUKU
        return try {
            bridge.bluetoothConnect(address, connect).takeIf { it.isNotEmpty() }
        } catch (t: Throwable) {
            service = null
            t.message ?: t.toString()
        }
    }

    // --- Bluetooth: searching and pairing ------------------------------------------------------

    private val found = java.util.concurrent.ConcurrentHashMap<String, FoundDevice>()
    private var searchReceiver: android.content.BroadcastReceiver? = null

    @Volatile var searching: Boolean = false
        private set

    /** What the running or the last search has found, paired devices included. */
    fun foundDevices(): List<FoundDevice> = found.values.toList()

    /**
     * Search for devices nearby, as the system's Bluetooth page does (about 12 seconds). The app's
     * own permissions do it; false when the search could not be started.
     */
    fun startSearch(context: Context): Boolean {
        val app = context.applicationContext
        val adapter = app.getSystemService(BluetoothManager::class.java)?.adapter ?: return false
        if (searchReceiver == null) {
            val receiver = object : android.content.BroadcastReceiver() {
                override fun onReceive(c: Context, intent: android.content.Intent) {
                    when (intent.action) {
                        BluetoothDevice.ACTION_FOUND, BluetoothDevice.ACTION_NAME_CHANGED -> {
                            @Suppress("DEPRECATION")
                            val device = intent.getParcelableExtra<BluetoothDevice>(BluetoothDevice.EXTRA_DEVICE) ?: return
                            val name = intent.getStringExtra(BluetoothDevice.EXTRA_NAME)?.takeIf { it.isNotBlank() }
                                ?: runCatching { device.name }.getOrNull()?.takeIf { it.isNotBlank() }
                                ?: found[device.address]?.name.orEmpty()
                            val paired = runCatching { device.bondState == BluetoothDevice.BOND_BONDED }.getOrDefault(false)
                            found[device.address] = FoundDevice(device.address, name, paired)
                        }
                        android.bluetooth.BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> searching = false
                    }
                }
            }
            val filter = android.content.IntentFilter().apply {
                addAction(BluetoothDevice.ACTION_FOUND)
                addAction(BluetoothDevice.ACTION_NAME_CHANGED)
                addAction(android.bluetooth.BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
            }
            // System broadcasts; the flag only says that no other app's broadcast is wanted.
            runCatching { androidx.core.content.ContextCompat.registerReceiver(app, receiver, filter, androidx.core.content.ContextCompat.RECEIVER_EXPORTED) }
                .onFailure { AppLogger.warn(TAG, "search receiver: ${it.message}") }
                .onSuccess { searchReceiver = receiver }
        }
        found.clear()
        runCatching { if (adapter.isDiscovering) adapter.cancelDiscovery() }
        searching = runCatching { adapter.startDiscovery() }.getOrDefault(false)
        return searching
    }

    /** End the search and forget what it found; the panel calls it when its list closes. */
    fun stopSearch(context: Context) {
        val app = context.applicationContext
        runCatching { app.getSystemService(BluetoothManager::class.java)?.adapter?.cancelDiscovery() }
        searchReceiver?.let { runCatching { app.unregisterReceiver(it) } }
        searchReceiver = null
        searching = false
        found.clear()
    }

    /** Ask the system to pair with a device; its own prompt follows. Returns null when it took the request. */
    fun pair(context: Context, address: String): String? = runCatching {
        val adapter = context.applicationContext.getSystemService(BluetoothManager::class.java)?.adapter
            ?: return "no Bluetooth adapter"
        // A search in progress makes pairing slow or fails it.
        runCatching { adapter.cancelDiscovery() }
        if (adapter.getRemoteDevice(address).createBond()) null else "the system refused to pair"
    }.getOrElse { it.message ?: it.toString() }

    // --- parsing -------------------------------------------------------------------------------

    private val NETWORK_LINE = Regex("""^\s*(\d+)\s+(.*\S)\s+(\S+)\s*$""")
    private val CONNECTED_LINE = Regex("""^Wifi is connected to "(.*)"\s*$""")
    private val NETWORK_ID = Regex("""Net ID: (-?\d+)""")
    private val FREQUENCY = Regex("""Frequency: (\d+)MHz""")

    /**
     * `cmd wifi list-networks`: a header, then `<id>  <SSID>  <security type>` — once per security
     * type, so a network saved once shows twice. The SSID may hold spaces; the last column never does.
     */
    internal fun parseNetworks(text: String): List<SavedNetwork> {
        val byId = LinkedHashMap<Int, SavedNetwork>()
        text.lineSequence().forEach { line ->
            val match = NETWORK_LINE.matchEntire(line) ?: return@forEach
            val id = match.groupValues[1].toIntOrNull() ?: return@forEach
            byId.getOrPut(id) { SavedNetwork(id, match.groupValues[2].trim()) }
        }
        return byId.values.toList()
    }

    /** The bridge's answer to wifiPassword: `<kind>\t<1 hidden | 0 not>\t<password>`, or `!` and a reason. */
    internal fun parseSecret(answer: String): WifiSecret {
        if (answer.startsWith("!")) return WifiSecret(failure = answer.drop(1))
        val parts = answer.split('\t', limit = 3)
        if (parts.size < 3) return WifiSecret(failure = "unreadable answer")
        return WifiSecret(kind = parts[0], hidden = parts[1] == "1", password = parts[2])
    }

    /**
     * What a camera reads to join the network: `WIFI:T:WPA;S:<name>;P:<password>;;`, with `\`, `;`,
     * `,`, `:` and `"` escaped. Null for a network that cannot be joined this way.
     */
    internal fun wifiQrText(ssid: String, secret: WifiSecret): String? {
        fun escaped(text: String) = text.replace(Regex("""([\\;,:"])"""), """\\$1""")
        val hidden = if (secret.hidden) "H:true;" else ""
        return when {
            secret.failure != null || secret.kind == "EAP" -> null
            secret.kind == "nopass" -> "WIFI:T:nopass;S:${escaped(ssid)};$hidden;"
            secret.password.isEmpty() -> null
            else -> "WIFI:T:${secret.kind};S:${escaped(ssid)};P:${escaped(secret.password)};$hidden;"
        }
    }

    /** `cmd wifi status`: `Wifi is connected to "<SSID>"`, and `Net ID: <id>` on the WifiInfo line. */
    internal fun parseStatus(text: String): WifiNow? {
        val ssid = text.lineSequence().firstNotNullOfOrNull { CONNECTED_LINE.matchEntire(it.trim())?.groupValues?.get(1) }
            ?: return null
        val id = NETWORK_ID.find(text)?.groupValues?.get(1)?.toIntOrNull() ?: -1
        val frequency = FREQUENCY.find(text)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        return WifiNow(ssid, id, frequency)
    }

    /** The bridge's `<level>\t<frequency>\t<capabilities>\t<BSSID>\t<SSID>` lines. */
    internal fun parseScan(text: String): List<AccessPoint> = text.lines().mapNotNull { line ->
        val parts = line.split('\t', limit = 5)
        if (parts.size < 5 || parts[4].isEmpty()) return@mapNotNull null
        val level = parts[0].toIntOrNull() ?: return@mapNotNull null
        AccessPoint(parts[4], parts[3], parts[1].toIntOrNull() ?: 0, level, parts[2])
    }

    /**
     * What a scan's capability text means for joining: `[WPA2-PSK-CCMP][RSN-PSK+SAE-CCMP][ESS]` and the
     * like. A network that offers both PSK and SAE is joined as WPA2, which every such network accepts.
     */
    internal fun securityOf(capabilities: String): WifiSecurity {
        val caps = capabilities.uppercase()
        return when {
            "EAP" in caps || "WEP" in caps || "WAPI" in caps || "DPP" in caps && "PSK" !in caps && "SAE" !in caps -> WifiSecurity.OTHER
            "PSK" in caps -> WifiSecurity.WPA2
            "SAE" in caps -> WifiSecurity.WPA3
            "OWE" in caps && "OWE_TRANSITION" !in caps -> WifiSecurity.OWE
            else -> WifiSecurity.OPEN
        }
    }

    /** The bridge's `<address>\t<1|0>\t<name>` lines; null for its `!reason` answer. */
    internal fun parseDevices(text: String): List<PairedDevice>? {
        if (text.startsWith("!")) return null
        return text.lines().mapNotNull { line ->
            val parts = line.split('\t', limit = 3)
            if (parts.size < 3) null else PairedDevice(parts[0], parts[2], parts[1] == "1")
        }
    }

    // --- Shizuku UserService plumbing (mirrors DataSimSwitch's) --------------------------------

    @Volatile private var service: IConnectionBridge? = null

    private fun userServiceArgs(ctx: Context): Shizuku.UserServiceArgs =
        Shizuku.UserServiceArgs(ComponentName(ctx.packageName, ConnectionBridgeService::class.java.name))
            .daemon(false)
            .processNameSuffix("connbridge")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)

    private suspend fun bind(context: Context): IConnectionBridge? {
        service?.takeIf { it.asBinder().pingBinder() }?.let { return it }
        // Root stands in for Shizuku's shell, not for its user services.
        if (!ShizukuShell.serviceRunning() || !ShizukuShell.serviceGranted()) return null
        val ready = CompletableDeferred<IConnectionBridge?>()
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
                val bound = binder?.takeIf { it.pingBinder() }?.let(IConnectionBridge.Stub::asInterface)
                service = bound
                if (!ready.isCompleted) ready.complete(bound)
            }

            override fun onServiceDisconnected(name: ComponentName?) {
                service = null
            }
        }
        val started = runCatching { Shizuku.bindUserService(userServiceArgs(context.applicationContext), connection) }
            .onFailure { AppLogger.warn(TAG, "bindUserService failed: ${it.message}") }
            .isSuccess
        if (!started) return null
        return withTimeoutOrNull(BIND_TIMEOUT_MS) { ready.await() }
    }
}
