package com.sysadmindoc.ruledeck.scenes

import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.Process
import android.os.SystemClock
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import com.opentasker.core.accessibility.ShiroiKumaAccessibilityService
import com.sysadmindoc.ruledeck.core.engine.RunTrace
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.core.shot.ShotRect
import com.sysadmindoc.ruledeck.core.shot.ShotThumbnail
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicInteger

/**
 * The buttons beside the system's screenshot thumbnail.
 *
 * They were a scene once, drawn on the main thread like every other scene, and came seconds after the
 * thumbnail had gone whenever that thread was busy (白い熊, 2026-12-27, in 地図 and 音楽). So they are
 * plain views on a thread of their own, bound to the thumbnail: they appear as soon as it is in sight, where
 * it came to rest the last time, never without it, and go at once when something else takes its place.
 */
object ShotPills {
    /** One button: its word, its picture, its colour, and what a tap does. */
    class Pill(
        val label: String, val icon: Int,
        /** The colour of its ground, or of its frame and word when it is only outlined. */
        val ground: Int,
        val outlined: Boolean = false, val onTap: () -> Unit,
    )

    class Offer(
        val packageName: String,
        val scrollshot: List<String>,
        val share: List<String>,
        val pills: List<Pill>,
        /** So many of them, the first ones, stand above the place of the others, which do not move for them. */
        val above: Int = 0,
        val gapPx: Int,
        val shiftPx: Int,
        val stayMs: Long,
        /** So many of them, the last ones, stand below the place of the others in the same way. */
        val below: Int = 0,
    )

    /** What became of an offer, and after how long. */
    class Outcome(val shown: Boolean, val why: String, val afterMs: Long)

    private const val LOOK_MS = 60L
    private const val GIVE_UP_MS = 5_000L

    /** Buttons that stand go after so many looks without the word: a scrollshot takes its first frame soon. */
    private const val MISSES = 2

    /** A look that took longer tells of a moment that has passed. */
    private const val STALE_MS = 250L
    private const val W = 160
    private const val H = 60
    private const val BETWEEN = 32

    /** What stays free below the lowest button: the gesture bar of the system. */
    private const val EDGE = 28

    @Volatile private var lastPackage: String? = null

    private val turn = AtomicInteger()
    private val hand by lazy {
        Handler(HandlerThread("shot-pills", Process.THREAD_PRIORITY_DISPLAY).apply { start() }.looper)
    }
    private val looks = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Whether buttons stand beside a thumbnail right now: the picture they are for is not filed meanwhile. */
    @Volatile var showing = false
        private set

    // Touched on [hand] only.
    private var shown: View? = null
    private var shownBy: WindowManager? = null

    /** Shows the buttons when the thumbnail has settled; returns once they are there, or will not come. */
    suspend fun offer(o: Offer): Outcome {
        RunTrace.attach(ShiroiKumaAccessibilityService.service ?: return Outcome(false, "the accessibility service is not running", 0))
        lastPackage = o.packageName
        val mine = turn.incrementAndGet()
        val from = SystemClock.elapsedRealtime()
        fun outcome(shown: Boolean, why: String) = Outcome(shown, why, SystemClock.elapsedRealtime() - from).also {
            RunTrace.line("screenshot buttons: ${if (shown) "shown" else "not shown, $why,"} after ${it.afterMs} ms")
        }
        withContext(Dispatchers.IO) { onHand { remove() } }
        val thumbnail = ShotThumbnail { look(o) }
        while (true) {
            if (turn.get() != mine) return outcome(false, "another screenshot came")
            val service = ShiroiKumaAccessibilityService.service ?: return outcome(false, "the accessibility service is not running")
            val began = SystemClock.elapsedRealtime()
            val state = withContext(Dispatchers.IO) { thumbnail.next(began) }
            val took = SystemClock.elapsedRealtime() - began
            // The flight of the thumbnail takes about a second, and it always ends at the same place: the
            // buttons are there before it, and are only moved when it comes to rest elsewhere.
            val place = (state as? ShotThumbnail.State.Settled)?.place ?: if (thumbnail.seen) restingPlace(service) else null
            when {
                state == ShotThumbnail.State.Gone -> return outcome(false, "the thumbnail had gone, or a scrollshot was started")
                place != null && took < STALE_MS -> {
                    val fault = withContext(Dispatchers.IO) { onHand { show(service, o, place, mine) } }
                    if (fault != null) return outcome(false, fault)
                    looks.launch {
                        if (state is ShotThumbnail.State.Settled) {
                            remember(service, state.place)
                            watch(o, state.window, mine)
                        } else {
                            land(service, o, thumbnail, place, mine)
                        }
                    }
                    return outcome(true, "")
                }
            }
            if (began - from > GIVE_UP_MS) return outcome(false, "there was no thumbnail")
            delay(LOOK_MS)
        }
    }

    /**
     * One button where “Highlight” stands beside the thumbnail, whether that is still there or not. Returns
     * when it has gone: true when it was tapped, null when it could not be shown.
     */
    suspend fun offerMark(label: String, icon: Int, ground: Int, gapPx: Int, shiftPx: Int, stayMs: Long): Boolean? {
        val service = ShiroiKumaAccessibilityService.service ?: return null
        val place = restingPlace(service) ?: return null
        val mine = turn.incrementAndGet()
        val tapped = java.util.concurrent.atomic.AtomicBoolean()
        // It stood above “To PC”, half a step over the middle.
        val up = ((H + BETWEEN) / 2 * service.resources.displayMetrics.density).toInt()
        val offer = Offer("", emptyList(), emptyList(), listOf(Pill(label, icon, ground) { tapped.set(true) }), 0, gapPx, shiftPx - up, stayMs)
        val fault = withContext(Dispatchers.IO) { onHand { show(service, offer, place, mine) } }
        RunTrace.line("whole page: button ${fault ?: "shown"}")
        if (fault != null) return null
        val end = SystemClock.elapsedRealtime() + stayMs
        while (turn.get() == mine && SystemClock.elapsedRealtime() < end) delay(LOOK_MS)
        withContext(Dispatchers.IO) { onHand { if (turn.get() == mine) { turn.incrementAndGet(); remove() } } }
        return tapped.get()
    }

    /** The buttons are there already, at [place]; follows the thumbnail until it lies still, then watches it. */
    private suspend fun land(service: AccessibilityService, o: Offer, thumbnail: ShotThumbnail, place: ShotThumbnail.Place, mine: Int) {
        val from = SystemClock.elapsedRealtime()
        while (turn.get() == mine) {
            delay(LOOK_MS)
            val state = thumbnail.next(SystemClock.elapsedRealtime())
            if (state is ShotThumbnail.State.Settled) {
                if (!state.place.near(place)) {
                    onHand { show(service, o, state.place, mine) }
                    RunTrace.line("screenshot buttons: moved to where the thumbnail came to rest")
                }
                remember(service, state.place)
                return watch(o, state.window, mine)
            }
            if (state == ShotThumbnail.State.Gone || SystemClock.elapsedRealtime() - from > GIVE_UP_MS) {
                hand.post {
                    if (turn.get() != mine) return@post
                    remove()
                    RunTrace.line("screenshot buttons: gone, the thumbnail did not come to rest")
                }
                return
            }
        }
    }

    // Where the thumbnail came to rest last, for each shape of the screen (folded, two panels, fully open).
    private fun places(service: AccessibilityService) = service.getSharedPreferences("shot-pills", Context.MODE_PRIVATE)

    private fun shape(service: AccessibilityService): String = android.graphics.Point().also {
        @Suppress("DEPRECATION")
        service.getSystemService(android.hardware.display.DisplayManager::class.java).getDisplay(android.view.Display.DEFAULT_DISPLAY).getRealSize(it)
    }.let { "${it.x}x${it.y}" }

    private fun restingPlace(service: AccessibilityService): ShotThumbnail.Place? =
        places(service).getString(shape(service), null)?.split(',')?.mapNotNull { it.toIntOrNull() }?.takeIf { it.size == 2 }
            ?.let { ShotThumbnail.Place(it[0], it[1]) }

    private fun remember(service: AccessibilityService, place: ShotThumbnail.Place) =
        places(service).edit().putString(shape(service), "${place.right},${place.middle}").apply()

    /** Whether the screenshot app shows its thumbnail or runs a scrollshot, as far as an offer has named it. */
    fun screenshotRunning(): Boolean =
        lastPackage?.let { ShiroiKumaAccessibilityService.windowsOf(it).orEmpty().isNotEmpty() } ?: false

    fun hide() {
        turn.incrementAndGet()
        hand.post(::remove)
    }

    private fun look(o: Offer): ShotThumbnail.Look? {
        val windows = ShiroiKumaAccessibilityService.windowsOf(o.packageName).orEmpty()
        val looks = windows.map { ShotThumbnail.Look(it.id, it.bounds.plain(), it.place(o.scrollshot)?.plain(), it.place(o.share)?.plain()) }
        return looks.firstOrNull { it.scrollshot != null } ?: looks.firstOrNull()
    }

    private fun Rect.plain() = ShotRect(left, top, right, bottom)

    /**
     * While the buttons stand: the thumbnail may leave — they keep their time — but when its window stays
     * and its words go, a scrollshot has begun, and they must not be in its next frame. An app too busy to
     * answer is taken for that too.
     */
    private suspend fun watch(o: Offer, window: Int, mine: Int) {
        val end = SystemClock.elapsedRealtime() + o.stayMs
        var misses = 0
        while (turn.get() == mine && SystemClock.elapsedRealtime() < end) {
            delay(LOOK_MS)
            val look = looks.async {
                val now = ShiroiKumaAccessibilityService.windowsOf(o.packageName).orEmpty()
                now.isNotEmpty() && now.none { it.id == window && it.place(o.scrollshot) != null }
            }
            when (withTimeoutOrNull(STALE_MS * 2) { look.await() }) {
                false -> misses = 0
                true -> if (++misses >= MISSES) break
                null -> break
            }
        }
        val left = SystemClock.elapsedRealtime() - end
        hand.post {
            if (turn.get() != mine) return@post
            remove()
            RunTrace.line(if (left < 0) "screenshot buttons: gone, a scrollshot has begun" else "screenshot buttons: gone, their time is over")
        }
    }

    /** Runs [work] on the thread of the buttons and waits for it. Called off the main thread. */
    private fun <T> onHand(work: () -> T): T {
        val task = java.util.concurrent.FutureTask(work)
        hand.post(task)
        return task.get()
    }

    private fun remove() {
        val view = shown ?: return
        shown = null
        showing = false
        // The service may have gone, and its windows with it.
        runCatching { shownBy?.removeViewImmediate(view) }
        shownBy = null
    }

    /** Null when they are on screen, else what went wrong. */
    @SuppressLint("ClickableViewAccessibility")
    private fun show(service: AccessibilityService, o: Offer, place: ShotThumbnail.Place, mine: Int): String? {
        remove()
        if (turn.get() != mine) return "another screenshot came"
        val px = service.resources.displayMetrics.density
        val height = ((o.pills.size * (H + BETWEEN) - BETWEEN) * px).toInt()
        val view = column(service, o.pills) { tapped ->
            turn.incrementAndGet()
            remove()
            tapped.onTap()
        }
        view.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_OUTSIDE) {
                turn.incrementAndGet()
                remove()
                RunTrace.line("screenshot buttons: gone, a touch beside them")
            }
            // Everything between them is held, so that a near miss closes nothing.
            true
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) view.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ -> v.systemGestureExclusionRects = listOf(Rect(0, 0, v.width, v.height)) }
        val params = WindowManager.LayoutParams(
            (W * px).toInt(), height,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = place.right + o.gapPx
            val extra = (o.above * (H + BETWEEN) * px).toInt()
            val under = (o.below * (H + BETWEEN) * px).toInt()
            // The buttons in the middle stand level with the thumbnail; the whole column stays on the screen.
            val screen = android.graphics.Point().also {
                @Suppress("DEPRECATION")
                service.getSystemService(android.hardware.display.DisplayManager::class.java).getDisplay(android.view.Display.DEFAULT_DISPLAY).getRealSize(it)
            }
            val lowest = (screen.y - height - (EDGE * px).toInt()).coerceAtLeast(0)
            y = (place.middle + o.shiftPx - (height - extra - under) / 2 - extra).coerceIn(0, lowest)
            title = "Screenshot buttons"
        }
        val wm = service.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return runCatching { wm.addView(view, params) }.fold(
            onSuccess = { shown = view; shownBy = wm; showing = true; null },
            onFailure = {
                AppLogger.warn("ShotPills", "the buttons could not be shown", it)
                "the buttons could not be shown: ${it.message}"
            },
        )
    }

    internal fun column(context: Context, pills: List<Pill>, tapped: (Pill) -> Unit): FrameLayout {
        val px = context.resources.displayMetrics.density
        fun dp(v: Int) = (v * px).toInt()
        return FrameLayout(context).apply {
            pills.forEachIndexed { i, pill ->
                val ink = if (pill.outlined) pill.ground else inkOn(pill.ground)
                val body = FrameLayout(context).apply {
                    val shape = GradientDrawable().apply {
                        setColor(if (pill.outlined) Color.BLACK else pill.ground)
                        cornerRadius = H * px / 2
                        // Black sets a filled button off from a white page.
                        setStroke(dp(if (pill.outlined) 3 else 2), if (pill.outlined) pill.ground else Color.BLACK)
                    }
                    background = RippleDrawable(android.content.res.ColorStateList.valueOf(ink and 0x55FFFFFF), shape, null)
                    contentDescription = pill.label
                    setOnClickListener { tapped(pill) }
                }
                body.addView(ImageView(context).apply {
                    setImageDrawable(context.applicationContext.getDrawable(pill.icon)?.mutate())
                    setColorFilter(ink)
                }, FrameLayout.LayoutParams(dp(34), dp(34), Gravity.START or Gravity.CENTER_VERTICAL).apply { marginStart = dp(16) })
                body.addView(TextView(context).apply {
                    text = pill.label
                    setTextColor(ink)
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    gravity = Gravity.CENTER
                    maxLines = 1
                    includeFontPadding = false
                    setAutoSizeTextTypeUniformWithConfiguration(10, 20, 1, TypedValue.COMPLEX_UNIT_DIP)
                }, FrameLayout.LayoutParams(dp(98), dp(34), Gravity.START or Gravity.CENTER_VERTICAL).apply { marginStart = dp(52) })
                addView(body, FrameLayout.LayoutParams(dp(W), dp(H)).apply { topMargin = dp(i * (H + BETWEEN)) })
            }
        }
    }

    /** Black on a light ground, our yellow on a dark one — the blue “To PC” and “Share” (白い熊, 2027-01-02); it was white. */
    private fun inkOn(ground: Int): Int =
        if (0.299f * Color.red(ground) + 0.587f * Color.green(ground) + 0.114f * Color.blue(ground) > 127.5f) Color.BLACK else 0xFFFFFF00.toInt()
}
