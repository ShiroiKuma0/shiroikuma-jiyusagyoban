package com.sysadmindoc.ruledeck.core.tunnel

import com.jcraft.jsch.JSch
import com.jcraft.jsch.Session
import com.jcraft.jsch.SocketFactory
import java.io.ByteArrayInputStream
import java.io.FilterInputStream
import java.io.InputStream
import java.io.OutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/** One forward: a port the PC listens on ([bindHost]:[bindPort]) that leads to [host]:[port] on this phone. */
internal data class TunnelForward(
    /** Its name in the notes and the status: `ssh`, `adb`. */
    val kind: String,
    val bindHost: String,
    val bindPort: Int,
    val host: String,
    val port: Int,
) {
    override fun toString() = "$kind $bindHost:$bindPort $host:$port"

    companion object {
        /** A line `ssh 127.0.0.1:2222 127.0.0.1:8022`: name, the PC's side, the phone's side. */
        fun parse(line: String): TunnelForward? {
            val parts = line.trim().split(Regex("\\s+"))
            if (parts.size != 3) return null
            val pc = parts[1].substringBeforeLast(':') to (parts[1].substringAfterLast(':').toIntOrNull() ?: return null)
            val here = parts[2].substringBeforeLast(':') to (parts[2].substringAfterLast(':').toIntOrNull() ?: return null)
            if (parts[0].isEmpty() || pc.first.isEmpty() || here.first.isEmpty()) return null
            if (pc.second !in 1..65535 || here.second !in 1..65535) return null
            return TunnelForward(parts[0], pc.first, pc.second, here.first, here.second)
        }

        fun parseAll(text: String): List<TunnelForward>? {
            val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val all = lines.map { parse(it) ?: return null }
            return all.takeIf { it.isNotEmpty() }
        }
    }
}

internal data class TunnelConfig(
    val host: String,
    val port: Int,
    val user: String,
    /** The PC's host key, pinned: one or more lines `ssh-ed25519 AAAA…` (type and key, nothing else). */
    val hostKey: String,
    val forwards: List<TunnelForward>,
) {
    /** The lines of a known_hosts file that make [hostKey] the only key accepted for [host]. */
    fun knownHosts(): String {
        val name = if (port == 22) host else "[$host]:$port"
        return hostKey.lines().map { it.trim() }.filter { it.isNotEmpty() }
            .joinToString("") { "$name ${it.split(Regex("\\s+")).take(2).joinToString(" ")}\n" }
    }
}

/**
 * One dial of the tunnel: log in to the PC, ask it to listen on the forwards, and carry what
 * arrives there to this phone's own ports until the connection ends.
 *
 * The counterpart of `ssh -N -R … -o ExitOnForwardFailure=yes -o ServerAliveInterval=10
 * -o ServerAliveCountMax=3 -o ConnectTimeout=15` — a forward the PC refuses ends the dial. Only the
 * pinned host key is accepted and only the key is offered; there is no password to fall back on.
 */
internal class TunnelLink(
    private val config: TunnelConfig,
    private val privateKey: ByteArray,
    private val events: Events,
) {
    interface Events {
        fun trace(line: String)
        /** The PC has accepted every forward. */
        fun up()
        fun sessionOpen(kind: String, id: Int)
        fun sessionClose(kind: String, id: Int)
    }

    class Outcome(val wasUp: Boolean, val message: String)

    @Volatile private var session: Session? = null
    @Volatile private var aborted = false
    private val ids = AtomicInteger(0)

    /** Blocks until the link is over, and says how it ended. */
    fun run(): Outcome {
        var up = false
        var message = "connection closed"
        try {
            val jsch = JSch()
            jsch.addIdentity("tunnel", privateKey, null, null)
            jsch.setKnownHosts(ByteArrayInputStream(config.knownHosts().toByteArray()))
            val s = jsch.getSession(config.user, config.host, config.port)
            s.setConfig("StrictHostKeyChecking", "yes")
            s.setConfig("PreferredAuthentications", "publickey")
            s.setServerAliveInterval(ALIVE_INTERVAL_MS)
            s.setServerAliveCountMax(ALIVE_COUNT)
            s.setDaemonThread(true)
            session = s
            if (aborted) return Outcome(false, "given up")
            s.connect(CONNECT_TIMEOUT_MS)
            events.trace("ssh: authenticated to ${config.host}:${config.port} as ${config.user}")
            for (f in config.forwards) s.setPortForwardingR(f.bindHost, f.bindPort, f.host, f.port, Tap(f.kind))
            up = true
            events.up()
            while (s.isConnected) Thread.sleep(500)
        } catch (_: InterruptedException) {
            message = "stopped"
        } catch (e: Exception) {
            message = generateSequence<Throwable>(e) { it.cause }.mapNotNull { it.message }.distinct().joinToString(": ")
                .ifEmpty { e.javaClass.simpleName }
        } finally {
            runCatching { session?.disconnect() }
        }
        return Outcome(up, if (aborted && !up) "given up" else message)
    }

    /** Ends the link from another thread — also a dial that is still connecting. */
    fun abort() {
        aborted = true
        runCatching { session?.disconnect() }
    }

    /** Opens the phone-side socket of each arriving connection, and tells when it opens and closes. */
    private inner class Tap(private val kind: String) : SocketFactory {
        override fun createSocket(host: String, port: Int): Socket {
            val id = ids.getAndIncrement()
            val closed = AtomicBoolean(false)
            val socket = object : Socket() {
                override fun close() {
                    val wasOpen = isConnected
                    super.close()
                    if (wasOpen && closed.compareAndSet(false, true)) events.sessionClose(kind, id)
                }
            }
            try {
                socket.connect(InetSocketAddress(host, port), LOCAL_CONNECT_TIMEOUT_MS)
            } catch (e: Exception) {
                runCatching { socket.close() }
                events.trace("$kind: nothing answers on $host:$port (${e.message})")
                throw e
            }
            events.sessionOpen(kind, id)
            return socket
        }

        // The library closes these streams when a connection ends; that has to close the socket.
        override fun getInputStream(socket: Socket): InputStream = object : FilterInputStream(socket.getInputStream()) {
            override fun close() = socket.close()
        }

        override fun getOutputStream(socket: Socket): OutputStream = socket.getOutputStream()
    }

    companion object {
        const val CONNECT_TIMEOUT_MS = 15_000
        const val ALIVE_INTERVAL_MS = 10_000
        const val ALIVE_COUNT = 3
        const val LOCAL_CONNECT_TIMEOUT_MS = 5_000
    }
}
