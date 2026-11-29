package com.sysadmindoc.ruledeck.core.tunnel

import com.jcraft.jsch.JSch
import com.jcraft.jsch.KeyPair
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayOutputStream
import java.io.File

class TunnelTest {
    @get:Rule val tmp = TemporaryFolder()

    // ---- the key ---------------------------------------------------------------------------

    @Test
    fun theSshLibraryReadsTheKeyWeWrite() {
        val seed = ByteArray(32) { (it * 7 + 1).toByte() }
        val public = TunnelKey.publicOf(seed)
        val loaded = KeyPair.load(JSch(), TunnelKey.openSshPrivate(seed, "tunnel"), null)
        assertEquals(KeyPair.ED25519, loaded.keyType)
        assertFalse("the key must not ask for a passphrase", loaded.isEncrypted)
        val line = ByteArrayOutputStream().also { loaded.writePublicKey(it, "phone") }.toString().trim()
        assertEquals(line, TunnelKey.publicLine(public, "phone"))
        assertTrue(TunnelKey.fingerprint(public).startsWith("SHA256:"))
        assertEquals(50, TunnelKey.fingerprint(public).length)
    }

    @Test
    fun twoSeedsAreTwoKeys() {
        assertFalse(TunnelKey.newSeed().contentEquals(TunnelKey.newSeed()))
        val seed = TunnelKey.newSeed()
        assertArrayEquals(TunnelKey.publicOf(seed), TunnelKey.publicOf(seed.copyOf()))
    }

    // ---- the settings ----------------------------------------------------------------------

    @Test
    fun aForwardIsNamePcSidePhoneSide() {
        assertEquals(TunnelForward("ssh", "127.0.0.1", 2222, "127.0.0.1", 8022), TunnelForward.parse("ssh 127.0.0.1:2222   127.0.0.1:8022"))
        assertNull(TunnelForward.parse("ssh 127.0.0.1:2222"))
        assertNull(TunnelForward.parse("ssh 127.0.0.1:0 127.0.0.1:8022"))
        assertNull(TunnelForward.parse("ssh 127.0.0.1:port 127.0.0.1:8022"))
        assertEquals(2, TunnelForward.parseAll("ssh 127.0.0.1:2222 127.0.0.1:8022\n\n adb 127.0.0.1:15555 127.0.0.1:5555 \n")!!.size)
        assertNull("one bad line spoils the lot", TunnelForward.parseAll("ssh 127.0.0.1:2222 127.0.0.1:8022\nnonsense"))
        assertNull(TunnelForward.parseAll("  \n"))
        val f = TunnelForward("adb", "127.0.0.1", 15555, "127.0.0.1", 5555)
        assertEquals(f, TunnelForward.parse(f.toString()))
    }

    @Test
    fun theHostKeyIsPinnedToTheHost() {
        val key = "ssh-ed25519 AAAAC3Nz some-comment\n\necdsa-sha2-nistp256 AAAAE2Vj"
        assertEquals(
            "10.9.0.2 ssh-ed25519 AAAAC3Nz\n10.9.0.2 ecdsa-sha2-nistp256 AAAAE2Vj\n",
            TunnelConfig("10.9.0.2", 22, "u", key, emptyList()).knownHosts(),
        )
        assertEquals("[10.9.0.2]:2200 ssh-ed25519 AAAA\n", TunnelConfig("10.9.0.2", 2200, "u", "ssh-ed25519 AAAA", emptyList()).knownHosts())
    }

    // ---- redialling ------------------------------------------------------------------------

    @Test
    fun thePauseFollowsWhatHappened() {
        val refused = TunnelRedial.classify(false, "remote port forwarding failed for listen port 2222")
        assertEquals(TunnelRedial.End.FORWARD_REFUSED, refused)
        assertEquals(TunnelRedial.End.DROPPED, TunnelRedial.classify(true, "anything"))
        assertEquals(TunnelRedial.End.ABORTED, TunnelRedial.classify(false, "java.net.SocketException: Software caused connection abort"))
        assertEquals(TunnelRedial.End.UNREACHABLE, TunnelRedial.classify(false, "timeout: socket is not established"))

        assertEquals("a drop is redialled after 2 s, however long ago", 2_000, TunnelRedial.pauseMs(TunnelRedial.End.DROPPED, 0, 3_600_000))
        assertEquals(1_000, TunnelRedial.pauseMs(refused, 0, 0))
        assertEquals(1_000, TunnelRedial.pauseMs(refused, 7, 0))
        assertEquals("after eight quick tries it is an ordinary failure", 5_000, TunnelRedial.pauseMs(refused, 8, 0))
        assertEquals(5_000, TunnelRedial.pauseMs(TunnelRedial.End.UNREACHABLE, 0, 119_000))
        assertEquals(15_000, TunnelRedial.pauseMs(TunnelRedial.End.UNREACHABLE, 0, 120_000))
        assertEquals(15_000, TunnelRedial.pauseMs(TunnelRedial.End.UNREACHABLE, 0, 599_000))
        assertEquals(60_000, TunnelRedial.pauseMs(TunnelRedial.End.UNREACHABLE, 0, 600_000))
    }

    // ---- the session notes -----------------------------------------------------------------

    private fun notes(): Pair<TunnelNotes, File> {
        val file = File(tmp.root, "tunnel/sessions.tsv")
        return TunnelNotes(file, keep = 6) to file
    }

    /** 2026-11-28 12:00:00 in the zone the test runs in, as epoch milliseconds. */
    private val noon: Long = java.util.GregorianCalendar(2026, 10, 28, 12, 0, 0).timeInMillis

    @Test
    fun aNoteHasFiveFieldsAsTheScriptWroteThem() {
        val (notes, file) = notes()
        notes.note("ssh", "open", "3", noon)
        val fields = file.readText().trimEnd('\n').split('\t')
        assertEquals(listOf((noon / 1000).toString(), "2026-11-28 12:00:00", "ssh", "open", "3"), fields)
    }

    @Test
    fun aHardKillIsHealedOnce() {
        val (notes, file) = notes()
        notes.note("tunnel", "up", "-", noon)
        notes.note("ssh", "open", "0", noon + 1_000)
        notes.note("adb", "open", "1", noon + 2_000)
        notes.note("adb", "close", "1", noon + 3_000)
        assertTrue(notes.heal(noon + 60_000))
        val lines = file.readLines()
        assertEquals("ssh\tclose\t0", lines[4].split('\t').drop(2).joinToString("\t"))
        assertEquals("tunnel\tdown\t-", lines[5].split('\t').drop(2).joinToString("\t"))
        assertFalse("nothing is left to heal", notes.heal(noon + 120_000))
        assertEquals(6, file.readLines().size)
    }

    @Test
    fun theListFoldsEachSessionToOneLineNewestFirst() {
        val (notes, _) = notes()
        assertEquals("", notes.list())
        notes.note("tunnel", "up", "-", noon)
        notes.note("ssh", "open", "0", noon + 1_000)
        notes.note("ssh", "close", "0", noon + 31_000)
        notes.note("adb", "open", "1", noon + 40_000)
        notes.note("adb", "close", "1", noon + 400_000)
        notes.note("ssh", "open", "2", noon + 500_000)
        assertEquals(
            listOf(
                "2026-11-28 12:08:20  ssh  …",
                "2026-11-28 12:00:40  adb  6 min",
                "2026-11-28 12:00:01  ssh  30 s",
                "2026-11-28 12:00:00  tunnel up",
            ),
            notes.list().lines(),
        )
        notes.note("tunnel", "down", "-", noon + 600_000)
        assertEquals("2026-11-28 12:08:20  ssh  ?", notes.list().lines()[1])
    }

    @Test
    fun thePatrolCountsSessionsInsideTheHoursAndAfterTheMark() {
        val (notes, _) = notes()
        assertEquals("LAST=0\nN=0", notes.watch(0, "23:00", "8:00"))
        val night = noon + 12 * 3_600_000L // 00:00 the next day
        notes.note("ssh", "open", "0", noon)
        notes.note("ssh", "open", "1", night + 60_000)
        notes.note("adb", "open", "2", night + 120_000)
        val last = (night + 120_000) / 1000
        assertEquals("LAST=$last\nN=2\n11-29 00:01  ssh\n11-29 00:02  adb", notes.watch(0, "23:00", "8:00"))
        assertEquals("only what came after the mark", "LAST=$last\nN=1\n11-29 00:02  adb", notes.watch((night + 60_000) / 1000, "23:00", "08:00"))
        assertEquals("hours that do not run over midnight", "LAST=$last\nN=1\n11-28 12:00  ssh", notes.watch(0, "09:00", "17:00"))
    }

    @Test
    fun theNotesKeepTheirTail() {
        val (notes, file) = notes()
        repeat(10) { notes.note("ssh", "open", it.toString(), noon + it * 1_000L) }
        notes.trim()
        assertEquals((4..9).map { it.toString() }, file.readLines().map { it.split('\t')[4] })
    }

    @Test
    fun theTraceKeepsItsTail() {
        val file = File(tmp.root, "trace.txt")
        val trace = TunnelTrace(file, keep = 3)
        repeat(5) { trace.log("line $it") }
        assertEquals(listOf("line 3", "line 4"), trace.tail(2).map { it.substringAfter("] ") })
        trace.trim()
        assertEquals(3, file.readLines().size)
    }

    // ---- a tunnel opened for a while ---------------------------------------------------------

    @Test
    fun aWishWithoutAnEndHoldsAcrossReboots() {
        assertNull(TunnelWish.over(untilMs = 0L, nowMs = 5_000L, madeInBoot = "", thisBoot = "boot-7"))
    }

    @Test
    fun aWishIsOverWhenItsTimeIs() {
        assertNull(TunnelWish.over(untilMs = 10_000L, nowMs = 9_999L, madeInBoot = "", thisBoot = "boot-7"))
        assertTrue(TunnelWish.over(untilMs = 10_000L, nowMs = 10_000L, madeInBoot = "", thisBoot = "boot-7")!!.startsWith("its time was over"))
    }

    @Test
    fun aWishOfOneBootDoesNotSurviveAReboot() {
        // The app restarted inside the same boot (an update of the app): the tunnel returns.
        assertNull(TunnelWish.over(untilMs = 10_000L, nowMs = 1_000L, madeInBoot = "boot-7", thisBoot = "boot-7"))
        // The phone restarted, still inside the time: it does not.
        assertEquals(
            "the phone was restarted since it was opened",
            TunnelWish.over(untilMs = 10_000L, nowMs = 1_000L, madeInBoot = "boot-7", thisBoot = "boot-8"),
        )
    }

    @Test
    fun theSessionsBoxCountsSessionsNotTheTunnelsOwnLines() {
        com.sysadmindoc.ruledeck.i18n.Translations.forcedLanguage = "en"
        try {
            assertEquals(
                "::: Sessions  （1）\n`2026-11-28 12:00:01  ssh  30 s`\n`2026-11-28 12:00:00  tunnel up`\n:::",
                TunnelBox.sessions("2026-11-28 12:00:01  ssh  30 s\n2026-11-28 12:00:00  tunnel up"),
            )
            assertEquals("::: Sessions\nNothing came through.\n:::", TunnelBox.sessions(""))
        } finally {
            com.sysadmindoc.ruledeck.i18n.Translations.forcedLanguage = null
        }
    }

    @Test
    fun `a change of the network drops a tunnel that rode on it and hurries a waiting one`() {
        // Wi-Fi coming or going moves the path.
        assertEquals(TunnelNet.Act.DROP, TunnelNet.act(TunnelNet.Change.WIFI_WENT, up = true))
        assertEquals(TunnelNet.Act.DROP, TunnelNet.act(TunnelNet.Change.WIFI_CAME, up = true))
        assertEquals(TunnelNet.Act.DROP, TunnelNet.act(TunnelNet.Change.ALL_GONE, up = true))
        assertEquals(TunnelNet.Act.KICK, TunnelNet.act(TunnelNet.Change.WIFI_CAME, up = false))
        assertEquals(TunnelNet.Act.KICK, TunnelNet.act(TunnelNet.Change.ALL_GONE, up = false))
        // Another network beside a standing one moves nothing for a tunnel that is up.
        assertEquals(TunnelNet.Act.NONE, TunnelNet.act(TunnelNet.Change.OTHER_CAME, up = true))
        assertEquals(TunnelNet.Act.KICK, TunnelNet.act(TunnelNet.Change.OTHER_CAME, up = false))
        assertEquals(TunnelNet.Act.NONE, TunnelNet.act(TunnelNet.Change.OTHER_WENT, up = true))
        assertEquals(TunnelNet.Act.NONE, TunnelNet.act(TunnelNet.Change.OTHER_WENT, up = false))
    }
}
