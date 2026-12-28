package com.sysadmindoc.ruledeck.standby

import com.sysadmindoc.ruledeck.core.contexts.DeviceStateEvents
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import com.sysadmindoc.ruledeck.core.dialog.FormPreviews
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.scenes.SceneOverlayManager
import java.lang.ref.WeakReference

/**
 * When 常時表示 comes and goes. No task and no profile is involved: while the project is switched on
 * ([StandbyConfig.enabled]) the layer comes up by itself on every screen-off, and
 *
 *  - a screen-off **while the layer is up** is the power key: the layer leaves and the screen is
 *    off for real;
 *  - an unlock (the fingerprint, once armed) closes it;
 *  - a call or an alarm that opens over the lock screen simply covers it.
 *
 * While the layer stands, every scene overlay — the clock strip, the battery line, the frame of
 * 通知明滅 — is hidden and stands still (see [SceneOverlayManager.setSuspended]), and comes back as
 * it was when the layer leaves; the projects that own them are not touched. What is drawn only
 * for the home screen waits likewise ([StandbyHold]).
 *
 * The fingerprint reader (see [IStandbyBridge]): EMUI reads its switch only when the lock screen
 * changes state. So the switch is written "off" at the screen-off, before the layer wakes the
 * screen; armed and disarmed afterwards by a sleep and a wake some 30 ms apart; and written "on"
 * again whenever the layer leaves, is switched off, or the app starts — a phone is never left with
 * its fingerprint disabled.
 *
 * Main thread throughout.
 */
object StandbyController {
    private const val TAG = "Standby"
    private const val READER_SETTING = "fp_keyguard_enable"

    /** How long after a reader blink a screen-off or a pause is taken for the blink's own. */
    private const val BLINK_WINDOW_MS = 2_500L

    private val main = Handler(Looper.getMainLooper())
    private var app: Context? = null
    private var config = StandbyConfig()
    private var listening = false
    private var up: WeakReference<StandbyActivity>? = null
    private var showing = false
    private var blinkUntil = 0L

    private val screen = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> onScreenOff(context)
                Intent.ACTION_USER_PRESENT -> onUnlocked()
            }
        }
    }

    /** At the app's start: take up the stored settings, and never leave the reader switched off. */
    fun init(context: Context) {
        val application = context.applicationContext
        app = application
        config = StandbyConfig.load(application)
        // A phone that was restarted, or an app that died, while the reader was off.
        readerOnDirectly(application)
        StandbyBridge.onBound = { if (activity() == null) StandbyBridge.restore() }
        FormPreviews.register("standby") { StandbyFormPreview(it) }
        follow(application)
    }

    /** New settings from `standby.config`: stored, and handed to a clock that is up at this moment. */
    fun apply(context: Context, next: StandbyConfig) {
        val application = context.applicationContext
        app = application
        config = next
        StandbyConfig.save(application, next)
        main.post {
            follow(application)
            val clock = activity()?.takeUnless { showing }
            if (next.enabled) clock?.reconfigure(next) else clock?.leave("switched off")
        }
    }

    fun config(): StandbyConfig = config

    private fun follow(context: Context) {
        if (config.enabled && !listening) {
            val filter = IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_USER_PRESENT)
            }
            context.registerReceiver(screen, filter)
            listening = true
            StandbyBridge.want(context)
        } else if (!config.enabled && listening) {
            runCatching { context.unregisterReceiver(screen) }
            listening = false
            if (activity() == null) StandbyBridge.release()
            readerOnDirectly(context)
        }
    }

    /** The layer for [seconds], whatever the screen does — the form's “Show now”. */
    fun show(context: Context, seconds: Int, map: Boolean = false) {
        start(context, seconds.coerceIn(1, 600), map)
    }

    /** Take the layer down, whichever kind is up. Returns whether one was. */
    fun hide(): Boolean {
        val activity = activity() ?: return false
        main.post { activity.leave("hidden by a task") }
        return true
    }

    /** The session is about to blink the reader: the sleep that follows is not the power key. */
    fun expectBlink(asleepMs: Long = 0L) {
        val window = BLINK_WINDOW_MS + asleepMs
        blinkUntil = SystemClock.elapsedRealtime() + window
        // A real press of the power key inside that window was passed over with the blink; if the
        // phone is asleep when the window ends, that is what it was.
        main.removeCallbacks(afterBlink)
        main.postDelayed(afterBlink, window + 100)
    }

    private val afterBlink = Runnable {
        val context = app ?: return@Runnable
        val power = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return@Runnable
        if (!power.isInteractive) activity()?.takeUnless { showing }?.leave("power key")
    }

    fun blinking(): Boolean = SystemClock.elapsedRealtime() < blinkUntil

    private fun onScreenOff(context: Context) {
        if (blinking()) return
        val activity = activity()
        if (activity != null) {
            // The power key with the clock up: the screen goes off for real.
            activity.leave("power key")
            return
        }
        if (!config.enabled || inCall(context)) return
        // The reader is left as the lock itself has started it: the phone was in the hand a moment
        // ago, and a finger opens it at once. The session switches it off once its first seconds
        // are over.
        start(context, 0)
    }

    private fun onUnlocked() {
        if (blinking()) return
        activity()?.takeUnless { showing }?.leave("unlocked")
    }

    /**
     * The session has seen the lock screen gone. EMUI does not always send USER_PRESENT when a
     * finger opens the phone behind our window (2026-12-24, 22:07 and 22:14: finger matched, lock
     * screen gone, no broadcast — the clock stayed in front and looked like a failed unlock).
     */
    fun unlockSeen() {
        activity()?.takeUnless { showing }?.leave("unlocked, seen")
    }

    private fun start(context: Context, seconds: Int, map: Boolean = false) {
        val intent = Intent(context, StandbyActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        if (seconds > 0) intent.putExtra(StandbyActivity.EXTRA_SECONDS, seconds)
        if (map) intent.putExtra(StandbyActivity.EXTRA_MAP, true)
        runCatching { context.startActivity(intent) }
            .onFailure { AppLogger.warn(TAG, "the layer would not start: ${it.message}") }
    }

    /** Called by the window when it has come up. */
    fun onUp(activity: StandbyActivity) {
        up = WeakReference(activity)
        showing = activity.intent.getIntExtra(StandbyActivity.EXTRA_SECONDS, 0) > 0
        StandbyHold.enter()
        SceneOverlayManager.setSuspended(true)
        DeviceStateEvents.publishStandby(true)
    }

    /** Called by the window when it has gone, for whatever reason. */
    fun onGone(activity: StandbyActivity) {
        if (up?.get() !== activity) return
        up = null
        SceneOverlayManager.setSuspended(false)
        DeviceStateEvents.publishStandby(false)
        // What waited for the clock to leave (the widgets' redraw) is done now, off this thread.
        val waited = StandbyHold.leave()
        if (waited.isNotEmpty()) {
            Thread({ waited.forEach { runCatching(it) } }, "standby-waited").apply { isDaemon = true }.start()
        }
        if (!showing) {
            // Lit panel and reader on: whatever comes next finds the phone as it should be.
            StandbyBridge.restore()
            if (!config.enabled) StandbyBridge.release()
        }
        showing = false
    }

    private fun activity(): StandbyActivity? = up?.get()?.takeUnless { it.isFinishing || it.isDestroyed }

    /** A call is ringing or running: its own screen handling stays alone. */
    private fun inCall(context: Context): Boolean {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
        return when (audio.mode) {
            AudioManager.MODE_RINGTONE, AudioManager.MODE_IN_CALL, AudioManager.MODE_IN_COMMUNICATION -> true
            else -> false
        }
    }

    /**
     * The reader's switch written by the app itself, where it holds WRITE_SECURE_SETTINGS — the one
     * way that needs neither Shizuku nor the bridge, for the moments when neither may be there.
     */
    private fun readerOnDirectly(context: Context) {
        runCatching {
            val resolver = context.contentResolver
            if (Settings.Secure.getInt(resolver, READER_SETTING, 1) == 0) {
                Settings.Secure.putInt(resolver, READER_SETTING, 1)
            }
        }
    }
}
