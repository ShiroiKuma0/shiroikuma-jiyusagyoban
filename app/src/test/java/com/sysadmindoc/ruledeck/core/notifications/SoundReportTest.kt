package com.sysadmindoc.ruledeck.core.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

/** The playback part of `dumpsys audio`, as the Mate XT wrote it on 2026-12-31. */
class SoundReportTest {
    private val zone = ZoneId.of("Europe/Prague")
    private fun at(month: Int, day: Int, h: Int, m: Int, s: Int, ms: Int, year: Int = 2026) =
        LocalDateTime.of(year, month, day, h, m, s, ms * 1_000_000).atZone(zone).toInstant().toEpochMilli()

    private val report = """
        |  players:
        |  AudioPlaybackConfiguration piid:71 deviceId:0 type:android.media.SoundPool u/pid:10071/2601 state:idle attr:AudioAttributes: usage=USAGE_ASSISTANCE_SONIFICATION content=CONTENT_TYPE_SONIFICATION flags=0x800 tags= bundle=null sessionId:0
        |  AudioPlaybackConfiguration piid:96247 deviceId:0 type:android.media.SoundPool u/pid:10230/32450 state:idle attr:AudioAttributes: usage=USAGE_NOTIFICATION content=CONTENT_TYPE_SPEECH flags=0x800 tags= bundle=null sessionId:0
        |
        |Audio event log: playback activity as reported through PlayerBase
        |12-31 16:02:31:974 player piid:71 state:started DeviceId:0
        |12-31 16:20:00:100 player piid:96247 state:started DeviceId:0
        |12-31 16:28:10:676 new player piid:96271 uid/pid:10071/2601 type:android.media.MediaPlayer attr:AudioAttributes: usage=USAGE_UNKNOWN content=CONTENT_TYPE_UNKNOWN flags=0x800 tags= bundle=null session:0
        |12-31 16:28:10:678 player piid:96271 new AudioAttributes:AudioAttributes: usage=USAGE_NOTIFICATION content=CONTENT_TYPE_SONIFICATION flags=0x800 tags=uid_pid=43855911073264;;swing_volume=1.0 bundle=null
        |12-31 16:28:11:220 player piid:96271 state:started DeviceId:0
        |12-31 16:28:11:337 player piid:96271 state:device DeviceId:3
        |12-31 16:28:12:317 player piid:96271 state:stopped DeviceId:0
        |12-31 16:28:12:329 releasing player piid:96271
        |12-31 16:30:00:063 new player piid:96279 uid/pid:10211/13808 type:android.media.MediaPlayer attr:AudioAttributes: usage=USAGE_UNKNOWN content=CONTENT_TYPE_UNKNOWN flags=0x800 tags= bundle=null session:223705
        |12-31 16:30:00:063 player piid:96279 new AudioAttributes:AudioAttributes: usage=USAGE_ALARM content=CONTENT_TYPE_UNKNOWN flags=0x800 tags= bundle=null
        |12-31 16:30:00:085 player piid:96279 state:started DeviceId:0
        |12-31 16:30:01:971 player piid:96279 state:stopped DeviceId:0
        |12-31 16:30:01:988 releasing player piid:96279
        |12-31 16:31:00:000 new player piid:96300 uid/pid:10250/30527 type:android.media.AudioTrack attr:AudioAttributes: usage=USAGE_ALARM content=CONTENT_TYPE_MUSIC flags=0x800 tags= bundle=null session:5
        |12-31 16:31:00:500 player piid:96300 state:started DeviceId:0
    """.trimMargin()

    private val plays = SoundReport.plays(report, at(12, 31, 17, 9, 13, 0), zone)

    @Test
    fun `every start is one play, oldest first`() {
        assertEquals(listOf(71, 96247, 96271, 96279, 96300), plays.map { it.piid })
    }

    @Test
    fun `the system's notification sound names the app it was played for`() {
        val p = plays.first { it.piid == 96271 }
        assertEquals("notification", p.kind)
        assertEquals("MediaPlayer", p.player)
        assertEquals(10071, p.uid)
        // 43855911073264 = 10211 shl 32 or 13808: the uid and the pid of the app that posted.
        assertEquals(10211, p.forUid)
        assertEquals(13808, p.forPid)
        assertEquals(at(12, 31, 16, 28, 11, 220), p.startedAt)
        assertEquals(1097L, p.durationMs)
    }

    @Test
    fun `a player takes the use it had when it started`() {
        val p = plays.first { it.piid == 96279 }
        assertEquals("alarm", p.kind)
        assertEquals(10211, p.uid)
        assertEquals(0, p.forUid)
        assertEquals(1886L, p.durationMs)
    }

    @Test
    fun `a player older than the log is known from the list`() {
        val pool = plays.first { it.piid == 96247 }
        assertEquals("notification", pool.kind)
        assertEquals(10230, pool.uid)
        assertEquals("SoundPool", pool.player)
    }

    @Test
    fun `a key click calls nobody`() {
        assertNull(plays.first { it.piid == 71 }.kind)
        assertNull(SoundReport.kindOf("USAGE_MEDIA"))
        assertEquals("ringtone", SoundReport.kindOf("USAGE_NOTIFICATION_RINGTONE"))
    }

    @Test
    fun `a sound still playing has no end`() {
        val p = plays.first { it.piid == 96300 }
        assertEquals(0L, p.stoppedAt)
        assertEquals(0L, p.durationMs)
    }

    @Test
    fun `a line dated after tomorrow belongs to last year`() {
        // Read on the first of January: the log still holds the evening before.
        val early = SoundReport.plays(report, at(1, 1, 0, 5, 0, 0, year = 2027), zone)
        assertEquals(at(12, 31, 16, 28, 11, 220, year = 2026), early.first { it.piid == 96271 }.startedAt)
    }

    @Test
    fun `the facts of a sound survive the row`() {
        val facts = SoundFacts(kind = "alarm", player = "MediaPlayer", durationMs = 1886, by = "shiroikuma.jiyusagyoban", system = false, known = true)
        assertEquals(facts, SoundFacts.decode(facts.encode()))
        assertTrue(SoundFacts.decode("").known)
        assertEquals("notification", SoundFacts.decode("").kind)
    }
}
