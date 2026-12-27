package com.sysadmindoc.ruledeck.core.shot

import android.content.ComponentName
import android.content.Context
import android.media.MediaMetadata
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.SystemClock
import com.opentasker.core.contexts.NotificationTriggerService
import kotlinx.serialization.Serializable

/** The video or music at the moment of the screenshot (`sk:playing`). Times in milliseconds. */
@Serializable
data class ShotPlaying(
    val app: String,
    val label: String? = null,
    val title: String,
    val artist: String? = null,
    val album: String? = null,
    val position: Long? = null,
    val duration: Long? = null,
) {
    companion object {
        /** One player as the system reports it. */
        class Session(val app: String, val active: Boolean, val playing: ShotPlaying?)

        /** The app on the picture first, paused or not; else what is being played behind it. */
        fun choose(sessions: List<Session>, front: String): ShotPlaying? =
            sessions.firstOrNull { it.app == front && it.playing != null }?.playing
                ?: sessions.firstOrNull { it.active && it.playing != null }?.playing

        /** Where the playback is now: the reported place may be minutes old. */
        fun position(reported: Long, reportedAt: Long, speed: Float, running: Boolean, now: Long, duration: Long?): Long? {
            if (reported < 0) return null
            val here = if (running && reportedAt > 0) reported + ((now - reportedAt) * speed).toLong() else reported
            return here.coerceIn(0, duration ?: Long.MAX_VALUE)
        }

        /** Null when nothing plays, or when the app has no access to notifications (it needs it for this). */
        fun now(app: Context, front: String): ShotPlaying? = runCatching {
            val sessions = app.getSystemService(MediaSessionManager::class.java)
                ?.getActiveSessions(ComponentName(app, NotificationTriggerService::class.java)).orEmpty()
            choose(
                sessions.map { c ->
                    val state = c.playbackState
                    val running = state?.state == PlaybackState.STATE_PLAYING
                    val m = c.metadata
                    fun text(vararg keys: String) = keys.firstNotNullOfOrNull { k -> m?.getText(k)?.toString()?.trim()?.ifEmpty { null } }
                    val title = text(MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
                    val duration = m?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.takeIf { it > 0 }
                    // A player that has stopped keeps its last title for hours.
                    val over = state == null || state.state == PlaybackState.STATE_NONE || state.state == PlaybackState.STATE_STOPPED
                    Session(
                        app = c.packageName,
                        active = running || state?.state == PlaybackState.STATE_BUFFERING,
                        playing = if (title == null || over) null else ShotPlaying(
                            app = c.packageName,
                            label = ShotStore.labelOf(app, c.packageName).ifEmpty { null },
                            title = title,
                            artist = text(MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST),
                            album = text(MediaMetadata.METADATA_KEY_ALBUM),
                            position = position(state!!.position, state.lastPositionUpdateTime, state.playbackSpeed, running, SystemClock.elapsedRealtime(), duration),
                            duration = duration,
                        ),
                    )
                },
                front,
            )
        }.getOrNull()
    }
}
