package com.sysadmindoc.ruledeck.core.notifications

import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryEntity
import com.sysadmindoc.ruledeck.i18n.tr

/**
 * What 通知履歴 keeps of a sound that came without a notification — the row's `text`, written as
 * `kind=alarm;player=MediaPlayer;ms=1830;by=com.example;system=false;known=true`.
 *
 * The row holds facts, not a sentence: the window and the monitor put them into words where they
 * are shown ([title], [describe]), in the language the app speaks then.
 */
data class SoundFacts(
    /** `notification`, `ringtone` or `alarm`. */
    val kind: String,
    /** `MediaPlayer`, `SoundPool`, … — empty when unknown. */
    val player: String = "",
    /** How long it played; 0 when it was still playing, or unknown. */
    val durationMs: Long = 0L,
    /** The package of the process that played it. */
    val by: String = "",
    /** The system played it for the row's app — the sound of a notification. */
    val system: Boolean = false,
    /** False when nobody could say who played it: no privileged shell to ask the audio service. */
    val known: Boolean = true,
) {
    fun encode(): String = listOf(
        "kind=$kind", "player=$player", "ms=$durationMs", "by=$by", "system=$system", "known=$known",
    ).joinToString(";")

    /** One line for the window and the monitor. */
    fun describe(): String {
        val parts = ArrayList<String>()
        parts += when (kind) {
            "alarm" -> tr("Alarm sound")
            "ringtone" -> tr("Ringtone")
            else -> tr("Notification sound")
        }
        if (durationMs > 0) parts += tr("%1\$s s", "%.1f".format(java.util.Locale.ROOT, durationMs / 1000.0))
        parts += when {
            !known -> tr("who played it is not known — Shizuku is not running")
            system -> tr("played by the system for this app, but no notification of it was recorded")
            else -> tr("played by the app itself")
        }
        if (player.isNotEmpty()) parts += player
        return parts.joinToString(" · ")
    }

    companion object {
        /** The heading of such a row. */
        fun title(): String = tr("Sound without a notification")

        fun decode(text: String): SoundFacts {
            val map = text.split(';').mapNotNull { piece ->
                val at = piece.indexOf('=')
                if (at <= 0) null else piece.substring(0, at) to piece.substring(at + 1)
            }.toMap()
            return SoundFacts(
                kind = map["kind"].orEmpty().ifEmpty { "notification" },
                player = map["player"].orEmpty(),
                durationMs = map["ms"]?.toLongOrNull() ?: 0L,
                by = map["by"].orEmpty(),
                system = map["system"] == "true",
                known = map["known"] != "false",
            )
        }
    }
}

/** The row's title as it is shown: its own, or the heading of a sound that came without a notification. */
fun NotificationHistoryEntity.shownTitle(): String = when {
    state == NotificationHistoryEntity.STATE_SOUND -> SoundFacts.title()
    protectedContent -> tr("Protected notification")
    else -> title
}

/** The row's text as it is shown: its own, or the facts of a sound put into words. */
fun NotificationHistoryEntity.shownText(): String =
    if (state == NotificationHistoryEntity.STATE_SOUND) SoundFacts.decode(text).describe() else text
