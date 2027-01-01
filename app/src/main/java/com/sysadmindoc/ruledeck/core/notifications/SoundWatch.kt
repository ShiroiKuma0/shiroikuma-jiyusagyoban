package com.sysadmindoc.ruledeck.core.notifications

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.Handler
import android.os.Looper
import com.sysadmindoc.ruledeck.core.contexts.NotificationContextEvents
import com.sysadmindoc.ruledeck.core.engine.RunTrace
import com.sysadmindoc.ruledeck.core.shizuku.ShizukuShell
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Hears the sounds that call for attention — notification sounds, ringtones, alarms — whoever
 * plays them, and raises the event `sound` for each, so that a task of the project 通知履歴 can
 * write it down (白い熊, 2026-12-31: “I hear an audio notification sound — I want to look later
 * what happened”).
 *
 * Two steps, because Android tells an ordinary app only half of it:
 *
 * 1. The audio manager's playback callback says THAT a player of such a kind has started. It
 *    names nobody: for an app without system rights the owner is blanked out.
 * 2. A moment later the audio service's own report (`dumpsys audio`, through Shizuku or root)
 *    is read. It lists every start with the process that held the player — and, for the sound
 *    the system plays for a notification, the app it was played for.
 *
 * Without a privileged shell the sound is still reported, with nobody named. The watch runs only
 * while the project has switched it on (`notify.history.config sounds=on`), and costs nothing
 * while no such sound plays: music and key clicks are not looked at.
 */
object SoundWatch {
    private const val K_ON = "sounds"

    /** After the start of a sound: long enough for a short one to have ended, so its length is known. */
    private const val READ_AFTER_MS = 1_500L
    private const val READ_AGAIN_MS = 3_000L

    /** A sound still playing after this long is reported as it is, without its length. */
    private const val GIVE_UP_MS = 12_000L
    private const val REMEMBERED = 300

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val reading = Mutex()
    private val pending = AtomicBoolean(false)

    @Volatile
    private var callback: AudioManager.AudioPlaybackCallback? = null

    /** Nothing that started before this is reported: the watch does not tell old stories. */
    @Volatile
    private var since = 0L

    private val reported = object : LinkedHashMap<String, Boolean>(64, 0.75f, false) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Boolean>?): Boolean = size > REMEMBERED
    }

    @Volatile
    private var shellMissingSaid = false

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(NotificationHistory.PREFS, Context.MODE_PRIVATE)

    fun isOn(context: Context): Boolean = prefs(context).getBoolean(K_ON, false)

    /** The project's switch — `notify.history.config sounds=…`. */
    fun set(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(K_ON, on).apply()
        if (on) start(context) else stop(context)
    }

    /** After a start of the app: go on watching when the project had switched it on. */
    fun resume(context: Context) {
        if (isOn(context)) start(context)
    }

    private fun start(context: Context) {
        if (callback != null) return
        val app = context.applicationContext
        val audio = app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        val made = object : AudioManager.AudioPlaybackCallback() {
            override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
                if (configs.orEmpty().any { calls(it.audioAttributes?.usage ?: AudioAttributes.USAGE_UNKNOWN) }) later(app, READ_AFTER_MS)
            }
        }
        since = System.currentTimeMillis()
        runCatching { audio.registerAudioPlaybackCallback(made, Handler(Looper.getMainLooper())) }
            .onSuccess {
                callback = made
                RunTrace.line("sound watch: on")
            }
            .onFailure { RunTrace.line("sound watch: could not start — ${it::class.java.simpleName}: ${it.message}") }
    }

    private fun stop(context: Context) {
        val had = callback ?: return
        callback = null
        val audio = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        runCatching { audio?.unregisterAudioPlaybackCallback(had) }
        RunTrace.line("sound watch: off")
    }

    /** A usage that calls for attention; music, speech, navigation and key clicks do not. */
    internal fun calls(usage: Int): Boolean = when (usage) {
        AudioAttributes.USAGE_NOTIFICATION, AudioAttributes.USAGE_NOTIFICATION_RINGTONE,
        AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_REQUEST, AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT,
        AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_DELAYED, AudioAttributes.USAGE_NOTIFICATION_EVENT,
        AudioAttributes.USAGE_ALARM,
        -> true
        else -> false
    }

    private fun later(app: Context, afterMs: Long) {
        if (!pending.compareAndSet(false, true)) return
        val heardAt = System.currentTimeMillis()
        scope.launch {
            delay(afterMs)
            pending.set(false)
            runCatching { reading.withLock { read(app, heardAt) } }
                .onFailure { RunTrace.line("sound watch: read failed — ${it::class.java.simpleName}: ${it.message}") }
        }
    }

    private fun read(app: Context, heardAt: Long) {
        if (callback == null) return
        val now = System.currentTimeMillis()
        if (!ShizukuShell.available()) {
            if (!shellMissingSaid) {
                shellMissingSaid = true
                RunTrace.line("sound watch: no privileged shell — sounds are recorded without their owner")
            }
            // Nobody to ask: one row for what was heard, with nobody named.
            if (heardAt > since) {
                since = heardAt
                publish(app, pkg = "android", by = "", play = null, heardAt = heardAt)
            }
            return
        }
        shellMissingSaid = false
        val shell = ShizukuShell.exec("dumpsys audio")
        if (shell.exitCode != 0) {
            RunTrace.line("sound watch: dumpsys audio exit ${shell.exitCode} — ${shell.stderr.trim().take(120)}")
            return
        }
        var again = false
        var newest = since
        for (play in SoundReport.plays(shell.stdout, now)) {
            if (play.kind == null || play.startedAt <= since) continue
            val isNew = synchronized(reported) { !reported.containsKey(play.key) }
            if (!isNew) continue
            // Still playing: come back for its length, but not for ever.
            if (play.stoppedAt == 0L && now - play.startedAt < GIVE_UP_MS) {
                again = true
                continue
            }
            synchronized(reported) { reported[play.key] = true }
            if (play.startedAt > newest) newest = play.startedAt
            val forApp = play.forUid > 0
            publish(app, packageOf(app, if (forApp) play.forUid else play.uid), packageOf(app, play.uid), play, play.startedAt)
        }
        // Only past what is finished: a sound that is still playing must not be stepped over.
        if (!again) since = newest
        if (again) later(app, READ_AGAIN_MS)
    }

    private fun packageOf(app: Context, uid: Int): String = when {
        uid == android.os.Process.SYSTEM_UID -> "android"
        else -> runCatching { app.packageManager.getPackagesForUid(uid)?.firstOrNull() }.getOrNull() ?: "android"
    }

    private fun publish(app: Context, pkg: String, by: String, play: SoundPlay?, heardAt: Long) {
        val facts = SoundFacts(
            kind = play?.kind ?: "notification",
            player = play?.player.orEmpty(),
            durationMs = play?.durationMs ?: 0L,
            by = by,
            system = play != null && play.forUid > 0,
            known = play != null,
        )
        NotificationContextEvents.publishSound(
            packageName = pkg,
            kind = facts.kind,
            vars = mapOf(
                // The app the sound belongs to: the one that played it, or the one the system played it for.
                "SOUND_PACKAGE" to pkg,
                "SOUND_APP" to NotificationHistoryRecorder.appLabel(app, pkg),
                // notification, ringtone or alarm.
                "SOUND_KIND" to facts.kind,
                "SOUND_PLAYER" to facts.player,
                // When it started, UTC milliseconds, and how long it played (0 = not known).
                "SOUND_TIME" to heardAt.toString(),
                "SOUND_MS" to facts.durationMs.toString(),
                // The package whose process played it — the system's, for the sound of a notification.
                "SOUND_BY" to by,
                "SOUND_SYSTEM" to facts.system.toString(),
                // false: nobody could say who played it.
                "SOUND_KNOWN" to facts.known.toString(),
                // What a history row of it is filed under, and the facts as the row keeps them.
                "SOUND_KEY" to (play?.key ?: "sound|0|$heardAt"),
                "SOUND_FACTS" to facts.encode(),
            ),
        )
        RunTrace.line("sound watch: ${facts.kind} by ${by.ifEmpty { "?" }} for $pkg, ${facts.durationMs} ms")
    }
}
