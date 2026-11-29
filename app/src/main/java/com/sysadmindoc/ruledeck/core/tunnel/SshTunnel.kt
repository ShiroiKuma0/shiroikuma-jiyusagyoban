package com.sysadmindoc.ruledeck.core.tunnel

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.PowerManager
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.net.InetSocketAddress
import java.net.Socket

/**
 * The reverse tunnel to the PC, held by this app itself (白い熊, 2026-11-28).
 *
 * Until then a script in Termux (`sshd.sh`) held it: a supervisor loop around `ssh -N -R …`. When
 * Android killed Termux without a reboot, the supervisor went with it and nothing dialled again —
 * eleven hours on 2026-11-28. Here the supervisor is a thread of this app's own process, which the
 * automation service keeps alive, and what it was asked to do is stored: after the process — or the
 * phone — starts again, [resume] opens the tunnel if it was meant to be up and leaves it closed if
 * it was closed by hand. That stored wish IS the kill switch.
 *
 * A tunnel may also be opened for a while only (the 携帯 Slaves, 白い熊 2026-11-29: raised on demand,
 * never standing). Then the wish carries an end — at that time the app closes the tunnel itself and
 * forgets the wish — and, if asked, the boot it was made in: after a reboot it is not opened again.
 * Inside its time it still returns after a restart of the app, as an update of the app causes one.
 *
 * What the tunnel leads to stays outside: Termux's sshd and the phone's adbd are other programs.
 * A forward whose port nobody answers on is reported by [status] (`local ssh: down`), and a task
 * starts what is missing.
 *
 * Files, all in the app's private storage under `files/tunnel/`: `key` (the private key's seed),
 * `trace.txt` (what the supervisor did), `sessions.tsv` (the session notes, see [TunnelNotes]).
 */
object SshTunnel {
    private const val PREFS = "ssh_tunnel"
    private const val KEY_WANTED = "wanted"
    private const val KEY_CONFIG = "config"
    private const val KEY_UNTIL = "until"
    private const val KEY_BOOT = "boot"
    private const val KEY_SINCE = "since"

    /** The longest time a limit may be: thirty days. A larger number is a mistake, not a wish. */
    const val MAX_LIMIT_MINUTES = 30 * 24 * 60

    enum class Link { DOWN, DIALLING, UP }

    private val lock = Object()
    private var worker: Worker? = null

    private fun dir(context: Context) = File(context.filesDir, "tunnel")
    private fun trace(context: Context) = TunnelTrace(File(dir(context), "trace.txt"))
    internal fun notes(context: Context) = TunnelNotes(File(dir(context), "sessions.tsv"))
    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun wanted(context: Context): Boolean = prefs(context).getBoolean(KEY_WANTED, false)

    // ---- the key ---------------------------------------------------------------------------

    private fun seed(context: Context, create: Boolean): ByteArray? = synchronized(lock) {
        val file = File(dir(context), "key")
        if (file.isFile && file.length() == 32L) return file.readBytes()
        if (!create) return null
        val seed = TunnelKey.newSeed()
        file.parentFile?.mkdirs()
        file.writeBytes(seed)
        file.setReadable(false, false); file.setReadable(true, true)
        file.setWritable(false, false); file.setWritable(true, true)
        trace(context).log("a new key was made: ${TunnelKey.fingerprint(TunnelKey.publicOf(seed))}")
        seed
    }

    /** The public key as a line for the PC's `authorized_keys`; the key is made on first use. */
    fun publicKeyLine(context: Context, comment: String): String =
        TunnelKey.publicLine(TunnelKey.publicOf(seed(context, create = true)!!), comment)

    fun fingerprint(context: Context): String = TunnelKey.fingerprint(TunnelKey.publicOf(seed(context, create = true)!!))

    /**
     * When the tunnel was last asked for (wall clock, 0 = never). It outlives the closing, so that
     * a task can still list what came through a tunnel that has just been closed.
     */
    fun openedAtMs(context: Context): Long = prefs(context).getLong(KEY_SINCE, 0L)

    // ---- open, close, redial ---------------------------------------------------------------

    /**
     * Opens the tunnel and remembers that it is meant to be up. Says what it did.
     *
     * With [untilMs] (a wall-clock time, 0 = no end) the tunnel closes itself then; with
     * [thisBootOnly] a reboot ends the wish as well. Opening again with a new end moves the end and
     * leaves a tunnel that is up alone.
     */
    internal fun open(context: Context, config: TunnelConfig, untilMs: Long = 0L, thisBootOnly: Boolean = false): String {
        val app = context.applicationContext
        seed(app, create = true)
        // When this wish was made. Asking again for a tunnel that is wanted already (a longer time)
        // keeps the first moment, so that “what came through since it was opened” covers it all.
        val since = if (wanted(app)) openedAtMs(app) else System.currentTimeMillis()
        prefs(app).edit().putBoolean(KEY_WANTED, true).putString(KEY_CONFIG, encode(config))
            .putLong(KEY_SINCE, since)
            .putLong(KEY_UNTIL, untilMs.coerceAtLeast(0L))
            .putString(KEY_BOOT, if (thisBootOnly) TunnelBoot.mark(app) else "")
            .apply()
        val said = start(app, config, untilMs.coerceAtLeast(0L))
        return if (untilMs > 0L) "$said — until ${TunnelNotes.stamp(untilMs)}" else said
    }

    /** The kill switch: closes the tunnel and remembers that it is meant to stay closed. */
    fun close(context: Context): String {
        val app = context.applicationContext
        forget(app)
        val old = synchronized(lock) { worker.also { worker = null } }
        if (old == null || !old.isAlive) return "the tunnel was not open"
        old.end()
        old.join(3_000)
        return "the tunnel is closed"
    }

    /** At the start of the app's process: opens the tunnel again if it is meant to be up. */
    fun resume(context: Context) {
        val app = context.applicationContext
        if (!wanted(app)) return
        val config = decode(prefs(app).getString(KEY_CONFIG, null)) ?: return
        val until = prefs(app).getLong(KEY_UNTIL, 0L)
        val reason = TunnelWish.over(
            untilMs = until, nowMs = System.currentTimeMillis(),
            madeInBoot = prefs(app).getString(KEY_BOOT, "").orEmpty(), thisBoot = TunnelBoot.mark(app),
        )
        if (reason != null) {
            forget(app)
            trace(app).log("not opened again: $reason")
            return
        }
        runCatching { start(app, config, until) }
    }

    private fun forget(app: Context) {
        prefs(app).edit().putBoolean(KEY_WANTED, false).remove(KEY_UNTIL).remove(KEY_BOOT).apply()
    }

    /** The end of a tunnel opened for a while: closes it and forgets the wish, unless it was replaced meanwhile. */
    private fun expire(app: Context, w: Worker) {
        synchronized(lock) {
            if (worker !== w) return
            worker = null
        }
        forget(app)
        trace(app).log("the time is over (${TunnelNotes.stamp(w.untilMs)}) — closed")
        w.end()
    }

    /** Redial at once: ends a pause, and gives up a dial that is not through yet. A tunnel that is up is left alone. */
    fun kick(): String {
        val w = synchronized(lock) { worker }
        if (w == null || !w.isAlive) return "the tunnel is closed — nothing to redial"
        return w.kick()
    }

    private fun start(app: Context, config: TunnelConfig, untilMs: Long): String = synchronized(lock) {
        val running = worker
        if (running != null && running.isAlive) {
            if (running.config == config) {
                // The same tunnel asked for again: only its end may have moved.
                running.limit(untilMs)
                return "already open (${running.state.name.lowercase()})"
            }
            running.end()
            running.join(3_000)
        }
        val key = TunnelKey.openSshPrivate(seed(app, create = true)!!, "tunnel")
        worker = Worker(config, key, trace(app), notes(app), untilMs) { expire(app, it) }.also { it.start() }
        watchNetwork(app)
        "the tunnel is opening"
    }

    // ---- the network under the tunnel -------------------------------------------------------

    private var watchingNetwork = false

    /**
     * Tells the supervisor at once when the network under the tunnel changes. Its own keep-alive
     * and timeouts are counted on a clock that stands still while the phone sleeps: measured on
     * 2026-11-29, a tunnel whose Wi-Fi had gone was noticed dead after three and a half minutes and
     * one redial hung for four. A network callback wakes the app, and a short wake lock lets the
     * redial finish. The networks watched are the real ones (not a VPN): an app routed through a
     * VPN keeps that VPN as its network while the Wi-Fi beneath it comes and goes.
     */
    private fun watchNetwork(app: Context) {
        if (watchingNetwork) return
        val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        val power = app.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val wifi = HashMap<Network, Boolean>()
        @Suppress("DEPRECATION")
        val known = runCatching { cm.allNetworks.toHashSet() }.getOrDefault(HashSet())
        fun tell(change: TunnelNet.Change) {
            val w = synchronized(lock) { worker }?.takeIf { it.isAlive } ?: return
            val act = TunnelNet.act(change, up = w.state == Link.UP)
            if (act == TunnelNet.Act.NONE) return
            runCatching {
                power?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "jiyusagyoban:ssh-tunnel-redial")?.acquire(REDIAL_WAKE_MS)
            }
            w.networkChanged(change, drop = act == TunnelNet.Act.DROP)
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                // The networks that were there when the watch began are reported once: no change.
                if (synchronized(wifi) { known.remove(network) }) return
                val isWifi = runCatching {
                    cm.getNetworkCapabilities(network)?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
                }.getOrDefault(false)
                synchronized(wifi) { wifi[network] = isWifi }
                tell(if (isWifi) TunnelNet.Change.WIFI_CAME else TunnelNet.Change.OTHER_CAME)
            }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                synchronized(wifi) { wifi[network] = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) }
            }
            override fun onLost(network: Network) {
                val (wasWifi, none) = synchronized(wifi) {
                    known.remove(network)
                    val was = wifi.remove(network) == true
                    was to wifi.isEmpty()
                }
                tell(when {
                    none -> TunnelNet.Change.ALL_GONE
                    wasWifi -> TunnelNet.Change.WIFI_WENT
                    else -> TunnelNet.Change.OTHER_WENT
                })
            }
        }
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addCapability(NetworkCapabilities.NET_CAPABILITY_NOT_VPN)
            .build()
        watchingNetwork = runCatching { cm.registerNetworkCallback(request, callback) }.isSuccess
    }

    // ---- status ----------------------------------------------------------------------------

    /**
     * The state as lines `name:  value`, for a task to show or to match:
     * `wanted:` yes / no, `tunnel:` up / dialling / down, `since:` when it came up, `until:` when a
     * tunnel opened for a while closes itself, and for every
     * forward `local <name>:` up / down — whether its port on this phone answers ([probe]).
     * With [traceLines] the end of the trace follows after a line `---`.
     */
    fun status(context: Context, probe: Boolean, traceLines: Int, box: Boolean = false): String {
        val app = context.applicationContext
        val w = synchronized(lock) { worker }?.takeIf { it.isAlive }
        val config = w?.config ?: decode(prefs(app).getString(KEY_CONFIG, null))
        if (box) return TunnelBox.status(
            wanted = wanted(app), link = w?.state ?: Link.DOWN,
            sinceMs = if (w != null && w.state == Link.UP) w.upSinceMs else 0L, untilMs = w?.untilMs ?: 0L,
            to = config?.let { "${it.user}@${it.host}:${it.port}" },
            ports = if (probe) config?.forwards.orEmpty().map { Triple(it.kind, "${it.host}:${it.port}", answers(it.host, it.port)) } else emptyList(),
            trace = trace(app).tail(traceLines),
        )
        val out = ArrayList<String>()
        out += "wanted:      " + if (wanted(app)) "yes" else "no"
        out += "tunnel:      " + (w?.state ?: Link.DOWN).name.lowercase()
        if (w != null && w.state == Link.UP) out += "since:       " + TunnelNotes.stamp(w.upSinceMs)
        if (w != null && w.untilMs > 0L) out += "until:       " + TunnelNotes.stamp(w.untilMs)
        if (config != null) {
            out += "to:          ${config.user}@${config.host}:${config.port}"
            if (probe) config.forwards.forEach { f ->
                out += "local ${f.kind}:".padEnd(13) + if (answers(f.host, f.port)) "up" else "down"
            }
        } else {
            out += "to:          (never opened)"
        }
        val tail = trace(app).tail(traceLines)
        if (tail.isNotEmpty()) { out += "---"; out += tail }
        return out.joinToString("\n")
    }

    private fun answers(host: String, port: Int): Boolean = runCatching {
        Socket().use { it.connect(InetSocketAddress(host, port), 400) }
        true
    }.getOrDefault(false)

    // ---- the stored wish -------------------------------------------------------------------

    private fun encode(c: TunnelConfig): String = JSONObject().apply {
        put("host", c.host); put("port", c.port); put("user", c.user); put("hostKey", c.hostKey)
        put("forwards", JSONArray(c.forwards.map { it.toString() }))
    }.toString()

    private fun decode(text: String?): TunnelConfig? = runCatching {
        val o = JSONObject(text ?: return null)
        val f = o.getJSONArray("forwards")
        TunnelConfig(
            o.getString("host"), o.getInt("port"), o.getString("user"), o.getString("hostKey"),
            (0 until f.length()).map { TunnelForward.parse(f.getString(it))!! },
        )
    }.getOrNull()

    // ---- the supervisor --------------------------------------------------------------------

    private class Worker(
        val config: TunnelConfig,
        private val key: ByteArray,
        private val trace: TunnelTrace,
        private val notes: TunnelNotes,
        untilMs: Long,
        private val onLimit: (Worker) -> Unit,
    ) : Thread("ssh-tunnel") {
        /** When this tunnel closes itself (wall clock), 0 = never. */
        @Volatile var untilMs = untilMs
            private set
        private val limitNap = Object()
        @Volatile var state = Link.DOWN
        @Volatile var upSinceMs = 0L
        @Volatile private var ending = false
        @Volatile private var kicked = false
        @Volatile private var link: TunnelLink? = null
        private val nap = Object()
        private val open = HashMap<Int, String>()

        init { isDaemon = true }

        /** Moves the end; 0 takes it away. */
        fun limit(untilMs: Long) {
            if (this.untilMs == untilMs) return
            this.untilMs = untilMs
            trace.log(if (untilMs > 0L) "the end moved to ${TunnelNotes.stamp(untilMs)}" else "the end was taken away")
            synchronized(limitNap) { limitNap.notifyAll() }
        }

        /**
         * Watches the end. The wait is counted on a clock that stands still while the phone sleeps,
         * so the time is asked again at every turn, in steps of at most [LIMIT_STEP_MS]: a phone
         * that slept past the end closes the tunnel within one step of waking.
         */
        private fun watchLimit() = Thread({
            while (!ending) {
                val until = untilMs
                val left = if (until > 0L) until - System.currentTimeMillis() else Long.MAX_VALUE
                if (left <= 0L) {
                    onLimit(this)
                    return@Thread
                }
                try {
                    synchronized(limitNap) { if (!ending && untilMs == until) limitNap.wait(left.coerceAtMost(LIMIT_STEP_MS)) }
                } catch (_: InterruptedException) {
                    return@Thread
                }
            }
        }, "ssh-tunnel-limit").apply { isDaemon = true }.start()

        fun end() {
            ending = true
            link?.abort()
            synchronized(nap) { nap.notifyAll() }
            synchronized(limitNap) { limitNap.notifyAll() }
            // A dial that is still connecting sits in a socket the abort cannot reach.
            interrupt()
        }

        /** The network under the tunnel changed: a tunnel that rode on it is dropped, a waiting one redials now. */
        fun networkChanged(change: TunnelNet.Change, drop: Boolean) {
            trace.log("the network changed (${change.said}) — ${if (drop) "the tunnel is dropped and dialled again" else "redial now"}")
            kicked = true
            link?.abort()
            synchronized(nap) { nap.notifyAll() }
        }

        fun kick(): String {
            kicked = true
            synchronized(nap) { nap.notifyAll() }
            return if (state == Link.UP) "the tunnel is up — left alone" else {
                link?.abort()
                "redialling now"
            }
        }

        override fun run() {
            trace.trim(); notes.trim()
            trace.log("supervising the reverse tunnel (${config.forwards.joinToString(", ")} -> ${config.user}@${config.host})")
            if (notes.heal()) trace.log("the notes ended inside a tunnel (hard kill) — closed it")
            if (untilMs > 0L) trace.log("open until ${TunnelNotes.stamp(untilMs)}")
            watchLimit()
            var lastUpMs = System.currentTimeMillis()
            var quickTries = 0
            while (!ending) {
                kicked = false
                state = Link.DIALLING
                val current = TunnelLink(config, key, object : TunnelLink.Events {
                    override fun trace(line: String) = trace.log(line)
                    override fun up() {
                        upSinceMs = System.currentTimeMillis()
                        state = Link.UP
                        notes.note("tunnel", "up", "-")
                    }
                    override fun sessionOpen(kind: String, id: Int) {
                        synchronized(open) { open[id] = kind }
                        notes.note(kind, "open", id.toString())
                    }
                    override fun sessionClose(kind: String, id: Int) {
                        if (synchronized(open) { open.remove(id) } != null) notes.note(kind, "close", id.toString())
                    }
                })
                link = current
                // Whatever goes wrong inside one dial ends that dial, never the supervisor.
                val outcome = try {
                    current.run()
                } catch (t: Throwable) {
                    TunnelLink.Outcome(false, "${t.javaClass.simpleName}: ${t.message}")
                }
                link = null
                state = Link.DOWN
                // The link is gone: every session still open ended with it.
                val left = synchronized(open) { open.toMap().also { open.clear() } }
                left.forEach { (id, kind) -> notes.note(kind, "close", id.toString()) }
                val now = System.currentTimeMillis()
                if (outcome.wasUp) {
                    notes.note("tunnel", "down", "-")
                    lastUpMs = now
                }
                if (ending) break
                val end = TunnelRedial.classify(outcome.wasUp, outcome.message)
                val pause = TunnelRedial.pauseMs(end, quickTries, now - lastUpMs)
                quickTries = if (end == TunnelRedial.End.FORWARD_REFUSED || end == TunnelRedial.End.ABORTED) quickTries + 1 else 0
                val kickedWhileDialling = kicked && !outcome.wasUp
                when {
                    kickedWhileDialling -> trace.log("dial given up on a kick — redial now")
                    outcome.wasUp -> trace.log("dropped after ${(now - upSinceMs) / 1000} s up (${outcome.message}) — redial in ${pause / 1000} s")
                    else -> trace.log("${TunnelRedial.describe(end)} (${outcome.message}) — retry in ${pause / 1000} s")
                }
                if (kickedWhileDialling) continue
                kicked = false
                try {
                    synchronized(nap) { if (!ending && !kicked) nap.wait(pause) }
                } catch (_: InterruptedException) {
                    break
                }
                if (kicked && !ending) trace.log("kicked — redial now")
            }
            trace.log("stopped (${config.user}@${config.host})")
        }
    }

    private const val LIMIT_STEP_MS = 20_000L
    private const val REDIAL_WAKE_MS = 45_000L
}

/**
 * What a change of the network under the tunnel asks of the supervisor. Kept apart so that it can
 * be tested. Wi-Fi is what the phone prefers whenever it has it, so Wi-Fi coming or going moves the
 * path and a tunnel that is up rides on a dead one; another network coming or going beside a
 * standing Wi-Fi moves nothing.
 */
internal object TunnelNet {
    enum class Change(val said: String) {
        WIFI_CAME("Wi-Fi came"), WIFI_WENT("Wi-Fi went"), OTHER_CAME("another network came"),
        OTHER_WENT("another network went"), ALL_GONE("no network left"),
    }
    enum class Act { NONE, KICK, DROP }

    fun act(change: Change, up: Boolean): Act = when (change) {
        Change.WIFI_CAME, Change.WIFI_WENT, Change.ALL_GONE -> if (up) Act.DROP else Act.KICK
        Change.OTHER_CAME -> if (up) Act.NONE else Act.KICK
        Change.OTHER_WENT -> Act.NONE
    }
}

/** Whether a stored wish for a tunnel still holds when the app starts. Kept apart so that it can be tested. */
internal object TunnelWish {
    /** Null while the wish holds, else why it is over. An empty [madeInBoot] is a wish that survives reboots. */
    fun over(untilMs: Long, nowMs: Long, madeInBoot: String, thisBoot: String): String? = when {
        untilMs > 0L && nowMs >= untilMs -> "its time was over at ${TunnelNotes.stamp(untilMs)}"
        madeInBoot.isNotEmpty() && madeInBoot != thisBoot -> "the phone was restarted since it was opened"
        else -> null
    }
}

/** A mark that is the same for the whole time between two boots of the phone, and differs after a reboot. */
internal object TunnelBoot {
    fun mark(context: Context): String {
        // Android counts its boots; where a phone does not say, the time of the boot, in steps of
        // ten minutes, tells two boots apart well enough (the clock may be set by a few seconds).
        val count = runCatching {
            android.provider.Settings.Global.getInt(context.contentResolver, android.provider.Settings.Global.BOOT_COUNT, 0)
        }.getOrDefault(0)
        if (count > 0) return "boot-$count"
        val bootedAt = System.currentTimeMillis() - android.os.SystemClock.elapsedRealtime()
        return "at-${(bootedAt + 300_000L) / 600_000L}"
    }
}
