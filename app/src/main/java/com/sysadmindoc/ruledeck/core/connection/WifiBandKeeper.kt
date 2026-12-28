package com.sysadmindoc.ruledeck.core.connection

import android.content.Context
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiManager
import android.os.PowerManager
import android.os.SystemClock
import com.sysadmindoc.ruledeck.core.engine.RunTrace
import com.sysadmindoc.ruledeck.i18n.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * “Automatic (prefer 5 GHz)” for the networks 白い熊 marked in the connection panel (2026-12-06).
 *
 * The phone's own choice follows the stronger signal, and so sat on 2.4 GHz at −55 dBm beside a
 * 5 GHz access point at −70 that carries several times the data. A fixed hold is the other extreme:
 * it cannot fall back when 5 GHz really fades. This keeper decides in between:
 *
 * - on 5 GHz it stays while the link is usable; only a link that has been BAD for a minute
 *   (signal under [BAD_5], or a link rate that has collapsed) goes to 2.4 GHz — and only when a
 *   2.4 GHz access point of the same network is clearly stronger;
 * - on 2.4 GHz it goes back once 5 GHz has been heard GOOD (at [GOOD_5] or better) for three minutes.
 *   The gap between the two limits is what keeps it from flapping;
 * - a change costs about a second without Wi-Fi and tears every open connection, so there is at
 *   most one in ten minutes, none during a call, and none while the screen is off (nothing is
 *   waiting for throughput then, and scanning would only cost battery).
 *
 * The network stays tied to the access point chosen (as with a hold), so the phone does not undo the
 * decision. The net under that: tied to an access point that is gone while the network is still
 * heard elsewhere → freed and reconnected; not heard at all for a while → freed, so that nothing
 * stays tied when the place is left.
 *
 * - a link that DROPS is bad whatever its figures say: two losses of the Wi-Fi within three minutes on
 *   5 GHz go to 2.4 GHz at once (not held back by the ten-minute rule, and with the screen off too),
 *   and 5 GHz is then left alone for fifteen minutes. Seen 2026-12-06 01:19: tied to 5 GHz at
 *   −77 dBm and 30 Mb/s — "usable" by the figures — the link fell every 48 seconds.
 *
 * - a HOLD made by hand (“Use 5 GHz” in the panel) has the same net (2026-12-08): two losses within
 *   three minutes free the network, and so does a minute without it. Seen that day: held on 5 GHz
 *   at −75 to −81 dBm, the phone roamed to the strong 2.4 GHz access point, was pulled back by the
 *   tie, and fell off every 25–40 seconds for an hour.
 * - the automatic choice never leaves the network tied to an access point of ANOTHER band than the
 *   one it is on (a hold left over when “Automatic” was switched on): it is tied where it is.
 *
 * Needs the Shizuku bridge (the Master); without it the keeper does nothing.
 */
object WifiBandKeeper {
    const val BAD_5 = -80
    const val GOOD_5 = -74
    private const val STRONGER_BY = 10
    private const val BAD_FOR_MS = 60_000L
    private const val GOOD_FOR_MS = 180_000L
    private const val BETWEEN_SWITCHES_MS = 600_000L
    private const val LOST_FOR_MS = 60_000L
    private const val TICK_MS = 30_000L
    private const val DROPS_WITHIN_MS = 180_000L
    private const val AVOID_5_MS = 900_000L
    private const val PREFS = "wifi_band_keeper"
    private const val KEY = "auto_ssids"
    private const val KEY_HELD = "held_ssids"
    private const val KEY_AVOID = "avoid_5_until_wall_ms"
    private const val KEY_AVOID_STEP = "avoid_5_step"

    private var job: Job? = null
    private var badSince = 0L
    private var goodSince = 0L
    private var lostSince = 0L
    private var lastSwitch = 0L
    private var lastScan = 0L
    private var avoid5Until = 0L
    private val drops = java.util.concurrent.ConcurrentLinkedDeque<Long>()
    private var watching = false

    /** Set by a choice in the panel: act at the next look. A restart of the engine does not set it. */
    @Volatile private var eager = false
    private var avoidStep = 0

    fun autoSsids(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(KEY, emptySet()).orEmpty().toSet()

    fun isAuto(context: Context, ssid: String) = ssid in autoSsids(context)

    /** The networks 白い熊 holds on one band by hand; the keeper only watches that the hold does no harm. */
    fun heldSsids(context: Context): Set<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getStringSet(KEY_HELD, emptySet()).orEmpty().toSet()

    fun setHeld(context: Context, ssid: String, on: Boolean) {
        val now = heldSsids(context)
        if ((ssid in now) == on) return
        val next = if (on) now + ssid else now - ssid
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(KEY_HELD, next).apply()
        if (on) {
            drops.clear()
            lostSince = 0L
        }
    }

    /** Told to 白い熊 when the keeper undoes a hold (the panel's record and a flash). */
    @Volatile var tell: ((Context, String) -> Unit)? = null

    fun setAuto(context: Context, ssid: String, on: Boolean) {
        val now = autoSsids(context)
        val next = if (on) now + ssid else now - ssid
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putStringSet(KEY, next).apply()
        RunTrace.line("wifi-band: automatic ${if (on) "on" else "off"} for \"$ssid\"")
        badSince = 0L
        goodSince = 0L
        lostSince = 0L
        avoid5Until = 0L
        drops.clear()
        avoidStep = 0
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY_AVOID).apply()
        // A choice just made by hand is acted on at the next look, not ten minutes later.
        eager = on
        if (on) lastSwitch = 0L
    }

    /** Engine start. One loop per process. */
    fun start(context: Context, scope: CoroutineScope) {
        if (job?.isActive == true) return
        val app = context.applicationContext
        if (!watching) {
            watching = true
            runCatching {
                val manager = app.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
                val request = NetworkRequest.Builder().addTransportType(NetworkCapabilities.TRANSPORT_WIFI).build()
                manager.registerNetworkCallback(
                    request,
                    object : ConnectivityManager.NetworkCallback() {
                        override fun onLost(network: Network) {
                            drops.add(SystemClock.elapsedRealtime())
                            while (drops.size > 20) drops.pollFirst()
                        }
                    },
                )
            }.onFailure { watching = false }
        }
        // What an earlier process had learned about this place's 5 GHz still counts.
        app.getSharedPreferences(PREFS, Context.MODE_PRIVATE).let { prefs ->
            val left = prefs.getLong(KEY_AVOID, 0L) - System.currentTimeMillis()
            if (left > 0 && left <= AVOID_5_MS * 8) {
                avoid5Until = SystemClock.elapsedRealtime() + left
                avoidStep = prefs.getInt(KEY_AVOID_STEP, 0)
            }
        }
        job = scope.launch(Dispatchers.Default) {
            delay(20_000)
            while (isActive) {
                runCatching { tick(app) }.onFailure { RunTrace.line("wifi-band: ${it.javaClass.simpleName} ${it.message}") }
                delay(TICK_MS)
            }
        }
    }

    /** Whether a Wi-Fi network is connected, by the system's own list of networks. */
    @Suppress("DEPRECATION")
    private fun wifiConnected(context: Context): Boolean = runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm.allNetworks.any { network ->
            cm.getNetworkCapabilities(network)?.let {
                it.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) && !it.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
            } == true
        }
    }.getOrDefault(false)

    private suspend fun tick(context: Context) {
        val auto = autoSsids(context)
        val held = heldSsids(context) - auto
        if (auto.isEmpty() && held.isEmpty()) return
        val power = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        val wifi = context.getSystemService(Context.WIFI_SERVICE) as WifiManager
        if (!wifi.isWifiEnabled) return
        val elapsed = SystemClock.elapsedRealtime()
        val recentDrops = drops.count { elapsed - it <= DROPS_WITHIN_MS }
        // Screen off: nobody waits for throughput, so nothing is tuned — but a falling link is
        // still rescued, and so is a network tied to an access point that is gone.
        // Whether Wi-Fi is connected is asked of the system here, not of a shell: this line runs
        // every half minute all night, and the shell call behind `wifiNow` started a process each time.
        if (!power.isInteractive && recentDrops < 2 && wifiConnected(context)) return
        val now = withContext(Dispatchers.IO) { ConnectionBridge.wifiNow() }
        if (elapsed - lastScan >= 60_000L) {
            lastScan = elapsed
            withContext(Dispatchers.IO) { ConnectionBridge.startScan() }
        }
        val points = ConnectionBridge.accessPoints(context)

        if (now == null || now.ssid.isEmpty()) {
            // Not connected. Is one of ours tied to an access point that is gone?
            if (lostSince == 0L) lostSince = elapsed
            if (elapsed - lostSince < LOST_FOR_MS) return
            lostSince = elapsed
            val saved = withContext(Dispatchers.IO) { ConnectionBridge.savedNetworks() }.orEmpty()
            for (network in saved.filter { it.ssid in auto || it.ssid in held }) {
                if (ConnectionBridge.wifiPinned(context, network.id).isEmpty()) {
                    setHeld(context, network.ssid, false)
                    continue
                }
                ConnectionBridge.wifiRelease(context, network.id)
                val heard = points.any { it.ssid == network.ssid }
                RunTrace.line("wifi-band: \"${network.ssid}\" freed (not connected for a minute, ${if (heard) "still heard → reconnecting" else "not heard"})")
                if (network.ssid in held) {
                    setHeld(context, network.ssid, false)
                    if (heard) tell?.invoke(context, "⚠ " + tr("%1\$s: the hold was removed — the phone could not stay connected. The phone chooses the band again.", network.ssid))
                }
                if (heard) ConnectionBridge.wifiConnect(context, network.id)
            }
            return
        }
        lostSince = 0L
        if (now.ssid in held) {
            // A hold made by hand: nothing is tuned, but a hold on which the link keeps falling is undone.
            if (recentDrops >= 2) {
                drops.clear()
                val failure = ConnectionBridge.wifiRelease(context, now.networkId)
                RunTrace.line("wifi-band: \"${now.ssid}\" hold removed — $recentDrops losses of the Wi-Fi in three minutes${failure?.let { " (freeing: $it)" }.orEmpty()}")
                if (failure == null) {
                    setHeld(context, now.ssid, false)
                    tell?.invoke(context, "⚠ " + tr("%1\$s: the hold was removed — the Wi-Fi fell %2\$d times in three minutes. The phone chooses the band again.", now.ssid, recentDrops))
                }
            } else if (power.isInteractive && ConnectionBridge.wifiPinned(context, now.networkId).isEmpty()) {
                setHeld(context, now.ssid, false)
            }
            return
        }
        if (now.ssid !in auto) {
            badSince = 0L
            goodSince = 0L
            return
        }
        val band = WifiBand.of(now.frequency)
        val own = points.filter { it.ssid == now.ssid }
        val best5 = own.filter { it.band == WifiBand.GHZ_5 || it.band == WifiBand.GHZ_6 }.maxByOrNull { it.level }
        val best24 = own.filter { it.band == WifiBand.GHZ_2_4 }.maxByOrNull { it.level }
        @Suppress("DEPRECATION")
        val info = wifi.connectionInfo
        val rssi = info?.rssi ?: -127
        val rate = info?.linkSpeed ?: -1
        val calling = (context.getSystemService(Context.AUDIO_SERVICE) as AudioManager).mode != AudioManager.MODE_NORMAL
        val mayChange = !calling && (lastSwitch == 0L || elapsed - lastSwitch >= BETWEEN_SWITCHES_MS)

        if (band != WifiBand.GHZ_2_4 && recentDrops >= 2) {
            drops.clear()
            // 15 min, then 30, 60, 120: a place where 5 GHz keeps falling is not tried every quarter
            // of an hour all night. Kept across a restart of the engine (wall clock).
            val pause = AVOID_5_MS shl minOf(avoidStep, 3)
            avoidStep++
            avoid5Until = elapsed + pause
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
                .putLong(KEY_AVOID, System.currentTimeMillis() + pause).putInt(KEY_AVOID_STEP, avoidStep).apply()
            if (best24 != null && !calling) {
                change(context, now, best24, "$recentDrops losses of the Wi-Fi in three minutes on ${band.label} at $rssi dBm; 5 GHz left alone for ${pause / 60_000} min")
            } else {
                // No 2.4 GHz to go to (or a call): at least untie it, so the phone may roam.
                ConnectionBridge.wifiRelease(context, now.networkId)
                RunTrace.line("wifi-band: \"${now.ssid}\" freed — $recentDrops losses in three minutes on ${band.label} at $rssi dBm, ${if (calling) "in a call" else "no 2.4 GHz heard"}")
            }
            return
        }
        if (!power.isInteractive) return

        // Tied to an access point of another band than the one it is on (a hold left over when
        // “Automatic” was switched on, or the phone roamed away from it): the tie would pull the
        // phone back and forth. Tie it where it is; nothing to tie to → free it.
        val pinned = ConnectionBridge.wifiPinned(context, now.networkId)
        if (pinned.isNotEmpty() && own.firstOrNull { it.bssid.equals(pinned, ignoreCase = true) }?.band != band) {
            val at = own.filter { it.band == band }.maxByOrNull { it.level }
            if (at != null) ConnectionBridge.wifiConnectAt(context, now.networkId, at.bssid) else ConnectionBridge.wifiRelease(context, now.networkId)
            RunTrace.line("wifi-band: \"${now.ssid}\" was tied to an access point of another band than ${band.label} — ${if (at != null) "tied here" else "freed"}")
        }

        if (band == WifiBand.GHZ_2_4) {
            badSince = 0L
            val good = best5 != null && best5.level >= GOOD_5 && elapsed >= avoid5Until
            if (!good) {
                goodSince = 0L
                return
            }
            if (goodSince == 0L) goodSince = elapsed
            // A choice made a moment ago (lastSwitch reset) goes over at once; otherwise 5 GHz must hold.
            val held = elapsed - goodSince >= GOOD_FOR_MS || eager
            if (held && mayChange) change(context, now, best5!!, "5 GHz heard at ${best5.level} dBm, on 2.4 GHz at $rssi dBm")
        } else {
            goodSince = 0L
            val bad = rssi < BAD_5 || rate in 1..12
            val better = best24 != null && best24.level >= rssi + STRONGER_BY
            if (!(bad && better)) {
                badSince = 0L
                // Tied to nothing yet (the mode was just switched on while on 5 GHz) → tie it here.
                if (eager) {
                    eager = false
                    lastSwitch = elapsed - BETWEEN_SWITCHES_MS
                    val at = own.filter { it.band == band }.maxByOrNull { it.level }
                    if (at != null && ConnectionBridge.wifiPinned(context, now.networkId).isEmpty()) {
                        // Saved through a connect the system ignores for the network it is on: no drop.
                        ConnectionBridge.wifiConnectAt(context, now.networkId, at.bssid)
                        RunTrace.line("wifi-band: \"${now.ssid}\" kept on ${band.label} ($rssi dBm, $rate Mb/s)")
                    }
                }
                return
            }
            if (badSince == 0L) badSince = elapsed
            if (elapsed - badSince >= BAD_FOR_MS && mayChange) {
                change(context, now, best24!!, "${band.label} at $rssi dBm, $rate Mb/s; 2.4 GHz heard at ${best24.level} dBm")
            }
        }
    }

    private suspend fun change(context: Context, now: WifiNow, target: AccessPoint, why: String) {
        val elapsed = SystemClock.elapsedRealtime()
        lastSwitch = elapsed
        eager = false
        badSince = 0L
        goodSince = 0L
        RunTrace.line("wifi-band: \"${now.ssid}\" → ${target.band.label} ($why)")
        val t0 = SystemClock.elapsedRealtime()
        // First tie the saved network to the target (while connected the system only stores this), THEN
        // leave: a network still tied to the old access point is rejoined there within a second, and
        // the join request after it is ignored as "already on this network" (seen 2026-12-06 00:40).
        withContext(Dispatchers.IO) { ConnectionBridge.wifiConnectAt(context, now.networkId, target.bssid) }
        val left = withContext(Dispatchers.IO) { ConnectionBridge.wifiDisconnect(context) }
        val gone = await(6_000) {
            val at = ConnectionBridge.wifiNow()
            at?.ssid != now.ssid || WifiBand.of(at.frequency) == target.band
        }
        val t1 = SystemClock.elapsedRealtime()
        val failure = withContext(Dispatchers.IO) { ConnectionBridge.wifiConnectAt(context, now.networkId, target.bssid) }
        val done = failure == null && await(25_000) {
            val at = ConnectionBridge.wifiNow()
            at?.ssid == now.ssid && WifiBand.of(at.frequency) == target.band
        }
        val t2 = SystemClock.elapsedRealtime()
        RunTrace.line(
            "wifi-band: steps — leave ${left ?: "accepted"}, gone=$gone after ${(t1 - t0) / 1000} s; " +
                "join ${target.bssid.takeLast(5)} ${failure ?: "accepted"}, reached=$done after ${(t2 - t1) / 1000} s",
        )
        if (!done) {
            // Never without the network: free it and let whichever access point answers take it.
            ConnectionBridge.wifiRelease(context, now.networkId)
            ConnectionBridge.wifiConnect(context, now.networkId)
            RunTrace.line("wifi-band: \"${now.ssid}\" did not reach ${target.band.label}${failure?.let { " — $it" }.orEmpty()}; freed and reconnected")
        } else {
            RunTrace.line("wifi-band: \"${now.ssid}\" is on ${target.band.label}")
        }
        // The losses this change itself caused are not the link's.
        delay(2_000)
        drops.clear()
    }

    private suspend fun await(timeoutMs: Long, reached: () -> Boolean): Boolean {
        val end = SystemClock.elapsedRealtime() + timeoutMs
        while (true) {
            if (withContext(Dispatchers.IO) { runCatching { reached() }.getOrDefault(false) }) return true
            if (SystemClock.elapsedRealtime() >= end) return false
            delay(1_000)
        }
    }
}
