package com.sysadmindoc.ruledeck.core.notifications

import java.time.LocalDateTime
import java.time.ZoneId

/**
 * One sound that was played, as the phone's audio service reports it (`dumpsys audio`, the part
 * "playback activity as reported through PlayerBase").
 *
 * [uid] and [pid] are the process that held the player. The system plays an app's notification
 * sound itself — the player then belongs to the system's own process, and on EMUI its tag names
 * the app the sound was played for: [forUid] and [forPid], 0 when there is no such tag.
 */
data class SoundPlay(
    val piid: Int,
    val uid: Int,
    val pid: Int,
    /** `MediaPlayer`, `SoundPool`, `AudioTrack`, … — the last part of the class name. */
    val player: String,
    /** `USAGE_NOTIFICATION`, `USAGE_ALARM`, … as the report writes it. */
    val usage: String,
    val startedAt: Long,
    /** 0 while it was still playing when the report was written. */
    val stoppedAt: Long,
    val forUid: Int = 0,
    val forPid: Int = 0,
) {
    /** `notification`, `ringtone`, `alarm` — or null for a sound that calls nobody (music, a key click). */
    val kind: String? get() = SoundReport.kindOf(usage)

    /** How long it played, in milliseconds; 0 when the end is not known. */
    val durationMs: Long get() = if (stoppedAt > startedAt) stoppedAt - startedAt else 0L

    /** What tells this play from every other: the player and the moment it started. */
    val key: String get() = "sound|$piid|$startedAt"
}

/**
 * Reads the playback part of `dumpsys audio`. Pure text work, so that it can be tested against a
 * report taken from the phone.
 *
 * The report has two parts that matter. The list `players:` holds every player alive now, with
 * its owner and what it is for. The event log below it holds the last hour or so, one line per
 * event: a new player, a change of what it is for, started, stopped, released. A player that is
 * older than the log — the system's own sound pools — is known from the list alone.
 */
object SoundReport {
    private val STAMP = Regex("""^(\d\d)-(\d\d) (\d\d):(\d\d):(\d\d):(\d\d\d) (.*)$""")
    private val LISTED = Regex("""AudioPlaybackConfiguration piid:(\d+) .*?type:(\S+) u/pid:(\d+)/(\d+) .*?usage=(\w+)(.*)$""")
    private val NEW_PLAYER = Regex("""^new player piid:(\d+) uid/pid:(\d+)/(\d+) type:(\S+) .*?usage=(\w+)(.*)$""")
    private val NEW_ATTRIBUTES = Regex("""^player piid:(\d+) new AudioAttributes:.*?usage=(\w+)(.*)$""")
    private val STATE = Regex("""^player piid:(\d+) state:(\w+)""")
    private val RELEASING = Regex("""^releasing player piid:(\d+)""")
    private val FOR_APP = Regex("""uid_pid=(\d+)""")

    private data class Player(val uid: Int, val pid: Int, val type: String, val usage: String, val forUid: Int, val forPid: Int)

    fun kindOf(usage: String): String? = when (usage) {
        "USAGE_NOTIFICATION", "USAGE_NOTIFICATION_EVENT",
        "USAGE_NOTIFICATION_COMMUNICATION_REQUEST", "USAGE_NOTIFICATION_COMMUNICATION_INSTANT",
        "USAGE_NOTIFICATION_COMMUNICATION_DELAYED",
        -> "notification"
        "USAGE_NOTIFICATION_RINGTONE" -> "ringtone"
        "USAGE_ALARM" -> "alarm"
        else -> null
    }

    /**
     * Every start of a player in [report], oldest first. [nowMs] gives the year: the report
     * writes month and day only, so a line dated later than tomorrow belongs to last year.
     */
    fun plays(report: String, nowMs: Long, zone: ZoneId = ZoneId.systemDefault()): List<SoundPlay> {
        val players = HashMap<Int, Player>()
        val open = HashMap<Int, Int>()
        val out = ArrayList<SoundPlay>()
        val now = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(nowMs), zone)

        fun owner(rest: String): Pair<Int, Int> {
            val packed = FOR_APP.find(rest)?.groupValues?.get(1)?.toLongOrNull() ?: return 0 to 0
            return (packed ushr 32).toInt() to (packed and 0xFFFFFFFFL).toInt()
        }

        fun close(piid: Int, at: Long) {
            val index = open.remove(piid) ?: return
            if (out[index].stoppedAt == 0L) out[index] = out[index].copy(stoppedAt = at)
        }

        for (raw in report.lineSequence()) {
            val line = raw.trim()
            LISTED.find(line)?.let { m ->
                val (forUid, forPid) = owner(m.groupValues[6])
                players.putIfAbsent(
                    m.groupValues[1].toInt(),
                    Player(m.groupValues[3].toInt(), m.groupValues[4].toInt(), m.groupValues[2], m.groupValues[5], forUid, forPid),
                )
            }
            val stamped = STAMP.find(line) ?: continue
            val (month, day, hour, minute, second, milli, event) = stamped.destructured
            val at = runCatching {
                var t = LocalDateTime.of(now.year, month.toInt(), day.toInt(), hour.toInt(), minute.toInt(), second.toInt(), milli.toInt() * 1_000_000)
                if (t.isAfter(now.plusDays(1))) t = t.minusYears(1)
                t.atZone(zone).toInstant().toEpochMilli()
            }.getOrNull() ?: continue

            NEW_PLAYER.find(event)?.let { m ->
                val (forUid, forPid) = owner(m.groupValues[6])
                players[m.groupValues[1].toInt()] =
                    Player(m.groupValues[2].toInt(), m.groupValues[3].toInt(), m.groupValues[4], m.groupValues[5], forUid, forPid)
            }
            NEW_ATTRIBUTES.find(event)?.let { m ->
                val piid = m.groupValues[1].toInt()
                val (forUid, forPid) = owner(m.groupValues[3])
                val known = players[piid]
                players[piid] = Player(known?.uid ?: 0, known?.pid ?: 0, known?.type.orEmpty(), m.groupValues[2], forUid, forPid)
            }
            STATE.find(event)?.let { m ->
                val piid = m.groupValues[1].toInt()
                when (m.groupValues[2]) {
                    "started" -> {
                        close(piid, at)
                        val p = players[piid] ?: return@let
                        open[piid] = out.size
                        out += SoundPlay(piid, p.uid, p.pid, p.type.substringAfterLast('.'), p.usage, at, 0L, p.forUid, p.forPid)
                    }
                    "stopped", "paused", "idle", "released" -> close(piid, at)
                }
            }
            RELEASING.find(event)?.let { m -> close(m.groupValues[1].toInt(), at) }
        }
        return out
    }
}
