package com.sysadmindoc.ruledeck.core.huawei.pgnss

import java.io.IOException
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

/**
 * A name with several addresses, one of them dead.
 *
 * `ftp.glonass-iac.ru` on 2027-01-01: three addresses, one silent. The client asked the first and
 * gave up, and the GLONASS almanac came from the cache for five days. Here 127.0.0.2 accepts and
 * never says a word — what a dead address looks like through the phone's VPN — and 127.0.0.1 is a
 * small FTP server whose data port exists at its own address only.
 */
class FtpAddressesTest {

    private val live = InetAddress.getByName("127.0.0.1")
    private val dead = InetAddress.getByName("127.0.0.2")
    private lateinit var liveServer: ServerSocket
    private lateinit var deadServer: ServerSocket
    private lateinit var dataServer: ServerSocket
    private val held = ArrayList<Socket>()
    private var savedPort = 0
    private var savedWait = 0
    private lateinit var savedResolver: (String) -> List<InetAddress>

    /** What the server says its data port's address is. */
    @Volatile private var pasvAddress = "127,0,0,1"

    /** The phone's VPN: a stand-in address that is not the server's own. */
    private val standIn = InetAddress.getByName("127.0.0.3")
    private lateinit var standInServer: ServerSocket

    @Before
    fun start() {
        liveServer = ServerSocket(0, 10, live)
        deadServer = ServerSocket(liveServer.localPort, 10, dead)
        dataServer = ServerSocket(0, 10, live)
        thread(isDaemon = true) {
            // Accepts, and keeps silent.
            runCatching { while (true) synchronized(held) { held.add(deadServer.accept()) } }
        }
        thread(isDaemon = true) {
            runCatching { while (true) serve(liveServer.accept()) }
        }
        standInServer = ServerSocket(liveServer.localPort, 10, standIn)
        thread(isDaemon = true) {
            runCatching { while (true) serve(standInServer.accept()) }
        }
        savedPort = Ftp.port
        savedWait = Ftp.addressTimeoutMs
        savedResolver = Ftp.resolver
        Ftp.port = liveServer.localPort
        Ftp.addressTimeoutMs = 400
    }

    @After
    fun stop() {
        Ftp.port = savedPort
        Ftp.addressTimeoutMs = savedWait
        Ftp.resolver = savedResolver
        liveServer.close()
        deadServer.close()
        standInServer.close()
        dataServer.close()
        synchronized(held) { held.forEach { it.close() } }
    }

    private fun serve(control: Socket) = thread(isDaemon = true) {
        control.use {
            val reader = control.getInputStream().bufferedReader(Charsets.ISO_8859_1)
            val out = control.getOutputStream()
            fun say(line: String) {
                out.write((line + "\r\n").toByteArray(Charsets.ISO_8859_1))
                out.flush()
            }
            say("220 ready")
            while (true) {
                val line = reader.readLine() ?: break
                when (line.substringBefore(' ')) {
                    "USER" -> say("331 password")
                    "PASS" -> say("230 in")
                    "TYPE" -> say("200 ok")
                    "SIZE" -> say("213 5")
                    "PASV" -> {
                        val p = dataServer.localPort
                        say("227 Entering Passive Mode ($pasvAddress,${p shr 8},${p and 255})")
                    }
                    "RETR" -> {
                        dataServer.accept().use { data ->
                            say("150 here it comes")
                            data.getOutputStream().write("hello".toByteArray())
                        }
                        say("226 done")
                    }
                    "QUIT" -> {
                        say("221 bye")
                        return@use
                    }
                    else -> say("502 no")
                }
            }
        }
    }

    private fun retrieve(host: String): String {
        var got = ""
        Ftp.retrieve(host, "/x") { data, _ -> got = data.readBytes().toString(Charsets.US_ASCII) }
        return got
    }

    @Test
    fun `a dead first address is passed over and the file comes from the next`() {
        Ftp.resolver = { listOf(dead, live) }
        assertEquals("hello", retrieve("three.example"))
    }

    @Test
    fun `the address that answered is asked first the next time`() {
        Ftp.resolver = { listOf(dead, live) }
        retrieve("again.example")
        val started = System.nanoTime()
        assertEquals("hello", retrieve("again.example"))
        val took = (System.nanoTime() - started) / 1_000_000
        assertTrue("the dead address was waited for again: $took ms", took < Ftp.addressTimeoutMs)
    }

    @Test
    fun `the data connection goes to the address the server names, not to the one the name gave`() {
        // The data port exists at 127.0.0.1 only; the session is at the stand-in 127.0.0.3.
        Ftp.resolver = { listOf(standIn) }
        assertEquals("hello", retrieve("standin.example"))
    }

    @Test
    fun `a server that names an unreachable address is reached at the session's own`() {
        pasvAddress = "127,0,0,9"
        Ftp.resolver = { listOf(live) }
        assertEquals("hello", retrieve("nat.example"))
    }

    @Test
    fun `the address in a passive reply is read, and none is none`() {
        assertEquals(
            InetAddress.getByName("212.15.115.88"),
            Ftp.parsePasvAddress("227 Entering Passive Mode (212,15,115,88,86,211)."),
        )
        assertEquals(null, Ftp.parsePasvAddress("227 Entering Passive Mode (0,0,0,0,80,0)"))
        assertEquals(null, Ftp.parsePasvAddress("227 Entering Passive Mode"))
    }

    @Test
    fun `with every address dead the failure names the host and the address`() {
        Ftp.resolver = { listOf(dead, dead) }
        try {
            retrieve("gone.example")
            fail("a dead host must not produce a file")
        } catch (e: IOException) {
            assertTrue(e.message, e.message!!.startsWith("gone.example at 127.0.0.2: "))
        }
    }
}
