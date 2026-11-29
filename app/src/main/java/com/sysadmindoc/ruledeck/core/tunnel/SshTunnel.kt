package com.sysadmindoc.ruledeck.core.tunnel

import android.content.Context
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

    // ---- open, close, redial ---------------------------------------------------------------

    /** Opens the tunnel and remembers that it is meant to be up. Says what it did. */
    internal fun open(context: Context, config: TunnelConfig): String {
        val app = context.applicationContext
        seed(app, create = true)
        prefs(app).edit().putBoolean(KEY_WANTED, true).putString(KEY_CONFIG, encode(config)).apply()
        return start(app, config)
    }

    /** The kill switch: closes the tunnel and remembers that it is meant to stay closed. */
    fun close(context: Context): String {
        val app = context.applicationContext
        prefs(app).edit().putBoolean(KEY_WANTED, false).apply()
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
        runCatching { start(app, config) }
    }

    /** Redial at once: ends a pause, and gives up a dial that is not through yet. A tunnel that is up is left alone. */
    fun kick(): String {
        val w = synchronized(lock) { worker }
        if (w == null || !w.isAlive) return "the tunnel is closed — nothing to redial"
        return w.kick()
    }

    private fun start(app: Context, config: TunnelConfig): String = synchronized(lock) {
        val running = worker
        if (running != null && running.isAlive) {
            if (running.config == config) return "already open (${running.state.name.lowercase()})"
            running.end()
            running.join(3_000)
        }
        val key = TunnelKey.openSshPrivate(seed(app, create = true)!!, "tunnel")
        worker = Worker(config, key, trace(app), notes(app)).also { it.start() }
        "the tunnel is opening"
    }

    // ---- status ----------------------------------------------------------------------------

    /**
     * The state as lines `name:  value`, for a task to show or to match:
     * `wanted:` yes / no, `tunnel:` up / dialling / down, `since:` when it came up, and for every
     * forward `local <name>:` up / down — whether its port on this phone answers ([probe]).
     * With [traceLines] the end of the trace follows after a line `---`.
     */
    fun status(context: Context, probe: Boolean, traceLines: Int): String {
        val app = context.applicationContext
        val w = synchronized(lock) { worker }?.takeIf { it.isAlive }
        val config = w?.config ?: decode(prefs(app).getString(KEY_CONFIG, null))
        val out = ArrayList<String>()
        out += "wanted:      " + if (wanted(app)) "yes" else "no"
        out += "tunnel:      " + (w?.state ?: Link.DOWN).name.lowercase()
        if (w != null && w.state == Link.UP) out += "since:       " + TunnelNotes.stamp(w.upSinceMs)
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
    ) : Thread("ssh-tunnel") {
        @Volatile var state = Link.DOWN
        @Volatile var upSinceMs = 0L
        @Volatile private var ending = false
        @Volatile private var kicked = false
        @Volatile private var link: TunnelLink? = null
        private val nap = Object()
        private val open = HashMap<Int, String>()

        init { isDaemon = true }

        fun end() {
            ending = true
            link?.abort()
            synchronized(nap) { nap.notifyAll() }
            // A dial that is still connecting sits in a socket the abort cannot reach.
            interrupt()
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
}
