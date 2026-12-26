package com.sysadmindoc.ruledeck.standby

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.WindowManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

/**
 * The window of 常時表示: a black, full-screen Activity over the lock screen that keeps the screen on
 * for as long as it stands.
 *
 * The recipe is the one that EMUI honours for the wake-and-flash of 通知明滅 (`SceneActivity`):
 * show-when-locked, painted black first, and a `SCREEN_BRIGHT` wakelock acquired a moment later —
 * `FLAG_KEEP_SCREEN_ON` alone does not hold the screen on this phone, and without the wakelock EMUI
 * takes an Activity over the lock screen down after two seconds. Here the wakelock has no time
 * limit; it goes when the window goes.
 *
 * With [EXTRA_SECONDS] the window is a showing for that many seconds (the settings form's “Show
 * now”): no sensors, no panel switching, no reader switching, gone at a touch.
 */
class StandbyActivity : Activity() {
    private val handler = Handler(Looper.getMainLooper())
    private var wakeLock: PowerManager.WakeLock? = null
    private var session: StandbySession? = null
    private lateinit var clock: StandbyClockView
    private var showing = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val config = StandbyConfig.load(this)
        val seconds = intent.getIntExtra(EXTRA_SECONDS, 0)
        showing = seconds > 0

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) setShowWhenLocked(true)
        @Suppress("DEPRECATION")
        window.addFlags(WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED)
        window.setBackgroundDrawable(ColorDrawable(Color.BLACK))
        window.decorView.setBackgroundColor(Color.BLACK)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
        // Into the cut-out strip: with this the window covers the whole panel in every fold state —
        // also the folded cover held upright, where EMUI otherwise lays a full-screen Activity out
        // 105 px down. (The wake-and-flash of 通知明滅 pulls its window up by those 105 px instead;
        // doing both left the bottom 105 px uncovered — seen on the phone, 2026-12-24.)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        // Upright as the phone is built, whichever way it lies — unless the rotation is wanted.
        requestedOrientation =
            if (config.rotate) ActivityInfo.SCREEN_ORIENTATION_SENSOR else ActivityInfo.SCREEN_ORIENTATION_NOSENSOR
        // The dimmest step until the light sensor has spoken: never a bright flash in a dark room.
        setBacklight(config.backlight.first() / 100f)

        clock = StandbyClockView(this).apply {
            this.config = config
            mapWanted = showing && intent.getBooleanExtra(EXTRA_MAP, false)
        }
        setContentView(clock)

        val power = getSystemService(Context.POWER_SERVICE) as PowerManager
        @Suppress("DEPRECATION")
        wakeLock = power.newWakeLock(
            PowerManager.SCREEN_BRIGHT_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "shiroikuma:standby",
        )
        // Let the black window draw over the lock screen before the screen is lit: no flash of it.
        handler.postDelayed({ if (!isFinishing) runCatching { wakeLock?.acquire() } }, WAKE_DELAY_MS)

        StandbyController.onUp(this)
        session = StandbySession(this, clock, if (showing) config.forShowing() else config).also { it.start() }
        if (showing) handler.postDelayed({ leave("showing over") }, seconds * 1000L)
    }

    /** The backlight of this window alone, 0..1; the phone's own brightness is never touched. */
    fun setBacklight(level: Float) {
        val wanted = level.coerceIn(0.004f, 1f)
        val attributes = window.attributes
        if (attributes.screenBrightness == wanted) return
        attributes.screenBrightness = wanted
        window.attributes = attributes
    }

    /**
     * New settings while the clock is up: it takes them where it stands. A showing keeps the ones
     * it was started with.
     */
    fun reconfigure(next: StandbyConfig) {
        if (showing || isFinishing) return
        requestedOrientation =
            if (next.rotate) ActivityInfo.SCREEN_ORIENTATION_SENSOR else ActivityInfo.SCREEN_ORIENTATION_NOSENSOR
        session?.reconfigure(next)
    }

    /** Two taps in the same place, a moment apart, light the clock up; one alone does not. */
    private val taps by lazy {
        GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                session?.onDoubleTap()
                return true
            }
        }, handler)
    }

    /** The finger now down began on 暗 or 明: none of its events is part of a double tap. */
    private var onLevelBox = false

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.actionMasked == MotionEvent.ACTION_DOWN) {
            // 暗 and 明 change the backlight and nothing else; any other touch is a touch.
            val notch = if (showing) 0 else clock.levelTap(event.x, event.y)
            onLevelBox = notch != 0
            when {
                showing -> leave("touch")
                notch != 0 -> session?.onLevel(notch)
                else -> session?.onTouch()
            }
            if (onLevelBox) {
                // A tap beside the box just before is not the first half of a double tap any more.
                val cancel = MotionEvent.obtain(event).apply { action = MotionEvent.ACTION_CANCEL }
                taps.onTouchEvent(cancel)
                cancel.recycle()
            }
        }
        if (!showing && !onLevelBox) taps.onTouchEvent(event)
        return true
    }

    override fun onResume() {
        super.onResume()
        session?.onCovered(false)
    }

    override fun onPause() {
        super.onPause()
        // The reader's blink puts the phone to sleep for an instant; that is not somebody else's window.
        if (!StandbyController.blinking()) session?.onCovered(true)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        clock.invalidate()
    }

    /**
     * Take the layer down now. Everything that keeps the phone busy stops here and not in
     * [onDestroy]: after the power key Android may leave a finished window standing for a while,
     * and until then the sensors and the wakelock would go on.
     */
    fun leave(reason: String) {
        handler.removeCallbacksAndMessages(null)
        session?.stop(reason)
        session = null
        runCatching { wakeLock?.takeIf { it.isHeld }?.release() }
        StandbyController.onGone(this)
        if (!isFinishing) finish()
    }

    override fun onDestroy() {
        leave(if (showing) "showing over" else "window closed")
        super.onDestroy()
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (showing) leave("back")
    }

    companion object {
        const val EXTRA_SECONDS = "seconds"

        /** With [EXTRA_SECONDS]: the wear map in place of the clock. */
        const val EXTRA_MAP = "map"
        private const val WAKE_DELAY_MS = 450L
    }
}

/** A showing is always lit, with the reader left alone and nothing written down. */
private fun StandbyConfig.forShowing(): StandbyConfig = copy(
    mode = StandbyConfig.MODE_ALWAYS, night = false, faceDown = false, pocket = false,
    reader = StandbyConfig.READER_ON, record = false,
)
