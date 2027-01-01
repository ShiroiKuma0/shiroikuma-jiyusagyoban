package com.sysadmindoc.ruledeck.scenes

import com.opentasker.scenes.SceneActivity
import com.opentasker.scenes.SceneOverlay
import com.opentasker.scenes.sceneAlignment
import android.content.Context
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.KeyEvent
import android.view.WindowManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.opentasker.core.accessibility.ShiroiKumaAccessibilityService
import com.sysadmindoc.ruledeck.core.engine.executeAndLogTask
import com.sysadmindoc.ruledeck.core.engine.resolveTaskByName
import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import com.sysadmindoc.ruledeck.core.engine.variables.expandAgainstGlobals
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.core.model.Scene
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Shows a [Scene] as a system-wide overlay window (drawn over other apps) using `WindowManager` and a
 * `ComposeView`, rather than the foreground-only [SceneActivity]. Requires the "Display over other
 * apps" permission ([canOverlay]); the `scene.show` action falls back to [SceneActivity] without it.
 *
 * A modal overlay is focusable so buttons/sliders/toggles (and Back to dismiss) work and an EDIT_TEXT
 * can raise the soft keyboard (ADJUST_RESIZE). A non-modal HUD is tap-through (not focusable), so it
 * can't take text input — use a modal scene for fields.
 */
object SceneOverlayManager {
    private const val TAG = "SceneOverlay"
    private val io = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val main = Handler(Looper.getMainLooper())
    private val active = LinkedHashMap<Long, Overlay>()
    private val shownNames = LinkedHashMap<Long, String>() // sceneId -> name, for the monitor view
    private var appContext: Context? = null

    /**
     * Respawn thunks for the overlays an accessibility-service teardown took down with it, kept until
     * the service rebinds. See [onAccessibilityServiceGone].
     */
    private val pendingA11yRespawn = LinkedHashMap<Long, () -> Unit>()

    /**
     * Window alpha for a pass-through overlay when no accessibility service is available to host it as a
     * trusted overlay. Matches Android's `maximum_obscuring_opacity_for_touch` default: the system blocks
     * a touch to the app underneath when an untrusted overlay obscures it at a HIGHER opacity than this,
     * so sitting exactly at the limit is the brightest a plain app overlay can be and still let taps through.
     */
    private const val PASS_THROUGH_ALPHA = 0.8f

    /** The gap a stretched card leaves at each side of the screen, so its border stays visible. */
    private const val STRETCH_MARGIN_DP = 8

    /** Names of the scenes currently displayed as overlays — what's actually on screen right now. */
    fun shownSceneNames(): List<String> = ArrayList(shownNames.values)

    /** The same list keyed by scene id, so the Monitor can offer a per-overlay 停止. */
    fun shownScenes(): List<Pair<Long, String>> = shownNames.entries.map { it.key to it.value }

    private class Overlay(
        val view: ComposeView,
        val owner: OverlayLifecycleOwner,
        val params: WindowManager.LayoutParams,
        val wm: WindowManager,
        val fullscreen: Boolean,
        val heightFraction: Float = 0f,
        val widthFraction: Float = 0f,
        val timeoutMs: Long = 0L,
        /**
         * A stretched card: its width follows the screen, less this margin on each side, and its height
         * is the scene's own unless that does not fit. 0 = not stretched.
         */
        val stretchMarginPx: Int = 0,
        val stretchHeightPx: Int = 0,
        /**
         * Re-runs the original [show] call, verbatim. Non-null only when the window is hosted by the
         * accessibility service — the one host that can take our windows away without telling us.
         */
        val respawn: (() -> Unit)? = null,
        var dismissRunnable: Runnable? = null,
        /** The scene of an edge strip, kept to ask again whether it paints anything. See [UnseenStrip]. */
        val strip: Scene? = null,
        /** "left" or "right" for a side strip that takes touches — the windows a gap is cut into. */
        val edge: String? = null,
        /** The pieces of the window that take touches, in its own pixels; null = all of it. See [cut]. */
        var cut: List<Box>? = null,
        var insetsHooked: Boolean = false,
        var insetsFailed: Boolean = false,
        /** Where the window was before it was split around a gap (the fallback of [cut]). */
        var home: Home? = null,
        /** Builds the scene's view once more, for the second window of a split strip. */
        val another: (() -> Pair<ComposeView, OverlayLifecycleOwner>)? = null,
        var twin: Twin? = null,
    )

    private class Home(val gravity: Int, val y: Int, val height: Int, val frame: Box)

    /** The second window of a strip split around a gap: the part on the other side of it. */
    private class Twin(val view: ComposeView, val owner: OverlayLifecycleOwner, val params: WindowManager.LayoutParams)

    /**
     * Follows the variables for the edge strips: a strip that paints nothing has a window of
     * opacity 0, and gets its opacity back when a variable gives it a colour (the debug colour).
     */
    private var unseenWatch: Job? = null

    private fun ensureUnseenWatch() {
        if (unseenWatch != null) return
        unseenWatch = io.launch {
            PersistentGlobalScope.revision.collectLatest {
                delay(UNSEEN_SETTLE_MS)
                // Under the always-on clock no strip is on screen; they are looked at when it leaves.
                if (!suspended) main.post { refreshUnseen() }
            }
        }
    }

    private fun refreshUnseen() {
        active.values.forEach { ov ->
            val scene = ov.strip ?: return@forEach
            val alpha = stripAlpha(scene)
            if (ov.params.alpha != alpha) {
                ov.params.alpha = alpha
                runCatching { ov.wm.updateViewLayout(ov.view, ov.params) }
            }
            ov.twin?.let { twin ->
                if (twin.params.alpha != alpha) {
                    twin.params.alpha = alpha
                    runCatching { ov.wm.updateViewLayout(twin.view, twin.params) }
                }
            }
        }
    }

    private fun stripAlpha(scene: Scene): Float =
        if (UnseenStrip.paintsNothing(scene, ::expandAgainstGlobals)) 0f else 1f

    /** Variables change in bursts while a task runs; the strips are looked at once the burst is over. */
    private const val UNSEEN_SETTLE_MS = 300L

    /** Restart the auto-dismiss countdown of every timed overlay (called when a panel is interacted with). */
    private fun resetTimeouts() {
        active.values.forEach { ov ->
            val r = ov.dismissRunnable ?: return@forEach
            if (ov.timeoutMs > 0) { main.removeCallbacks(r); main.postDelayed(r, ov.timeoutMs) }
        }
    }

    // Re-size fullscreen overlays when the display geometry changes (fold/unfold, rotation) — they are
    // pinned to an explicit pixel size, so they don't auto-track like MATCH_PARENT would.
    private var displayListener: android.hardware.display.DisplayManager.DisplayListener? = null

    fun canOverlay(context: Context): Boolean = Settings.canDrawOverlays(context.applicationContext)

    private fun realMetrics(wm: WindowManager): android.util.DisplayMetrics =
        android.util.DisplayMetrics().also { @Suppress("DEPRECATION") wm.defaultDisplay.getRealMetrics(it) }

    /**
     * The height a window may use without running under the status bar or off the bottom.
     *
     * A stretched card keeps the scene's height only while that fits: the 884 dp 衛星予測 画面 is
     * 2154 px on a 2232 px screen, and placed below the status bar its bottom border and Close button
     * ran off the screen (白い熊, 2026-10-11).
     */
    private fun usableHeight(wm: WindowManager, real: android.util.DisplayMetrics): Int {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching {
                val m = wm.currentWindowMetrics
                val ins = m.windowInsets.getInsetsIgnoringVisibility(
                    android.view.WindowInsets.Type.systemBars() or android.view.WindowInsets.Type.displayCutout(),
                )
                return m.bounds.height() - ins.top - ins.bottom
            }
        }
        val app = appContext ?: return real.heightPixels
        val id = app.resources.getIdentifier("status_bar_height", "dimen", "android")
        return real.heightPixels - (if (id > 0) app.resources.getDimensionPixelSize(id) else 0)
    }

    private fun resizeDynamicOverlays() {
        val ctx = appContext ?: return
        val wm = ctx.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val real = realMetrics(wm)
        active.values.forEach { ov ->
            when {
                ov.fullscreen ->
                    if (ov.params.width != real.widthPixels || ov.params.height != real.heightPixels) {
                        ov.params.width = real.widthPixels
                        ov.params.height = real.heightPixels
                        runCatching { ov.wm.updateViewLayout(ov.view, ov.params) }
                    }
                // A fraction-height edge strip re-sizes to its fraction of the new screen height.
                // (One split around a gap is put back by [cut] first, when the screen changed.)
                ov.heightFraction > 0f && ov.home == null -> {
                    val h = (ov.heightFraction * real.heightPixels).toInt()
                    if (ov.params.height != h) { ov.params.height = h; runCatching { ov.wm.updateViewLayout(ov.view, ov.params) } }
                }
                // A stretched card takes the new screen width, less its margins.
                ov.stretchMarginPx > 0 -> {
                    val w = real.widthPixels - 2 * ov.stretchMarginPx
                    val h = minOf(ov.stretchHeightPx, usableHeight(ov.wm, real) - 2 * ov.stretchMarginPx)
                    if (ov.params.width != w || ov.params.height != h) {
                        ov.params.width = w
                        ov.params.height = h
                        runCatching { ov.wm.updateViewLayout(ov.view, ov.params) }
                    }
                }
                // A fraction-width (bottom) strip re-sizes to its fraction of the new screen width.
                ov.widthFraction > 0f -> {
                    val w = (ov.widthFraction * real.widthPixels).toInt()
                    if (ov.params.width != w) { ov.params.width = w; runCatching { ov.wm.updateViewLayout(ov.view, ov.params) } }
                }
            }
        }
    }

    private fun ensureDisplayListener(app: Context) {
        if (displayListener != null) return
        val dm = app.getSystemService(android.hardware.display.DisplayManager::class.java) ?: return
        val l = object : android.hardware.display.DisplayManager.DisplayListener {
            override fun onDisplayChanged(displayId: Int) {
                // The metrics can lag the callback slightly on foldables; re-apply now and once more shortly.
                dropGapsOfAnotherScreen()
                resizeDynamicOverlays()
                main.postDelayed({ dropGapsOfAnotherScreen(); resizeDynamicOverlays() }, 150)
            }
            override fun onDisplayAdded(displayId: Int) {}
            override fun onDisplayRemoved(displayId: Int) {}
        }
        dm.registerDisplayListener(l, main)
        displayListener = l
    }

    /**
     * Show [scene] as an overlay (no-op if it's already showing). [modal] dims + blocks the app
     * underneath (focusable, tap scrim/Back to dismiss); non-modal is a tap-through HUD sized to the
     * card and placed by [position] ("top"/"center"/"bottom"). [timeoutMs] > 0 auto-dismisses.
     * Safe to call from any thread.
     */
    fun show(context: Context, scene: Scene, position: String? = null, modal: Boolean = true, timeoutMs: Long = 0L, dismissOnOutside: Boolean = true, fullWidth: Boolean = false, fullscreen: Boolean = false, edgeCenter: Boolean = false, insetDp: Int = 0, heightFraction: Float = 0f, vAlign: String? = null, widthFraction: Float = 0f, hAlign: String? = null, showWhenLocked: Boolean = false, keepScreenOn: Boolean = false, stretch: Boolean = false, xPx: Int? = null, yPx: Int? = null) {
        val app = context.applicationContext
        main.post {
            appContext = app
            if (active.containsKey(scene.id)) return@post
            // A non-modal overlay with NO tappable elements (and no outside-dismiss) is a pure DISPLAY —
            // e.g. the clock strip / battery line / the 通知明滅 frame — so it must pass ALL taps and
            // swipes through to whatever's underneath. Edge strips (fraction) stay touchable on purpose:
            // they catch swipe gestures. dismissOnOutside must stay touchable too (it needs ACTION_OUTSIDE).
            val displayOnly = !dismissOnOutside && scene.elements.none { el ->
                el.tapTaskId != null || el.tapTaskName.isNotBlank() ||
                    el.longPressTaskId != null || el.longPressTaskName.isNotBlank()
            }
            // Exactly the windows that get FLAG_NOT_TOUCHABLE below — kept in one place because the
            // window TYPE now depends on it too (see the trusted-overlay note on the a11y routing).
            // x / y: the card's top-left corner at that screen pixel, whatever [position] says — for a
            // scene put beside something another app shows (自動改名's send button beside the system's
            // screenshot thumbnail, found by `Find on screen`). Only for a plain tap-through card.
            val absolute = xPx != null && yPx != null && !modal && !fullscreen && !fullWidth &&
                heightFraction <= 0f && widthFraction <= 0f && !stretch
            // A side strip with no gesture bound does nothing, so it takes no touches either: its third
            // of the edge belongs to the app below (白い熊, 2026-12-31 — 右上, 左上 and 左下 of 画面操作 made
            // the scroll bar grip of 白い熊 記事 dead there). A bottom strip stays as it is: bound or
            // not, it keeps the system's own gesture off.
            val idleSideStrip = heightFraction > 0f && widthFraction <= 0f && StripBindings.none(scene)
            val passThrough = !modal && when {
                fullscreen -> true
                fullWidth -> displayOnly
                heightFraction > 0f || widthFraction > 0f -> idleSideStrip
                else -> displayOnly
            }
            // The bottom edge bar (widthFraction) is routed through the accessibility service as a
            // TYPE_ACCESSIBILITY_OVERLAY when it's enabled: that captures the bottom system gesture the
            // OS otherwise pilfers WITHOUT taking key focus (so the app's keyboard keeps working). When
            // the service is off, it falls back to a focusable app overlay (captures, but holds focus).
            //
            // Pass-through windows go the same way for a DIFFERENT reason (白い熊, 2026-08-08 — the 通知明滅
            // frame killed every tap on the screen while lit). Since Android 12, FLAG_NOT_TOUCHABLE only
            // stops a window RECEIVING touches; it does nothing about it OBSCURING them. An untrusted
            // overlay covering the touched app blocks the touch outright when its window alpha exceeds
            // `maximum_obscuring_opacity_for_touch` (0.8 by default) — and ours sat at 1.0, fullscreen,
            // so the launcher below received nothing at all. A TYPE_ACCESSIBILITY_OVERLAY is a TRUSTED
            // overlay and is exempt from that check entirely, so the frame keeps full opacity AND lets
            // taps through. Without the service we fall back to capping the alpha (see [PASS_THROUGH_ALPHA]).
            //
            // The side strips, the pills beside a thumbnail and the edge panels go that way for a THIRD
            // reason: an app in front may hide every plain overlay. See [TrustedOverlay].
            val trusted = TrustedOverlay.wanted(modal, passThrough, widthFraction, heightFraction, absolute, dismissOnOutside)
            val a11y = if (trusted) ShiroiKumaAccessibilityService.service else null
            val wm = (a11y ?: app).getSystemService(Context.WINDOW_SERVICE) as WindowManager
            // A function, because a side strip split around a gap needs the same view a second time.
            fun sceneView(owner: OverlayLifecycleOwner) = ComposeView(a11y ?: app).apply {
                setViewTreeLifecycleOwner(owner)
                setViewTreeSavedStateRegistryOwner(owner)
                setViewTreeViewModelStoreOwner(owner)
                if (modal) {
                    isFocusableInTouchMode = true
                    setOnKeyListener { _, keyCode, event ->
                        if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                            hide(scene.id); true
                        } else false
                    }
                } else if (dismissOnOutside) {
                    // A tap-through panel: a tap outside it (delivered via FLAG_WATCH_OUTSIDE_TOUCH as
                    // ACTION_OUTSIDE) closes it. Inside touches are consumed by Compose, so they don't fire here.
                    setOnTouchListener { _, event ->
                        if (event.action == android.view.MotionEvent.ACTION_OUTSIDE) { hide(scene.id); true } else false
                    }
                }
                setContent {
                    val prefs by ThemeStore.state.collectAsState()
                    RuleDeckTheme(prefs) {
                        SceneOverlay(
                            scene = scene,
                            modal = modal,
                            position = sceneAlignment(position),
                            dismissOnOutside = dismissOnOutside,
                            fullWidth = fullWidth,
                            fullscreen = fullscreen,
                            fillHeight = heightFraction > 0f,
                            fillWidth = widthFraction > 0f,
                            stretch = stretch,
                            onDismiss = { hide(scene.id) },
                            onRunTask = { ref -> runTask(ref, scene.projectId) },
                            onSetVar = ::setVar,
                        )
                    }
                }
            }
            val owner = OverlayLifecycleOwner().apply { onCreate() }
            val composeView = sceneView(owner)
            val type = when {
                a11y != null -> WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                else -> @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
            }
            // stretch: the card is as wide as the screen whatever fold state it is in — the scene's
            // widthDp was drawn for the folded cover panel and left half of a part-unfolded screen
            // empty (衛星予測 画面, 白い熊, 2026-10-11). Re-sized on every display change.
            val stretchMarginPx = if (stretch && !modal && !fullscreen && !fullWidth && widthFraction <= 0f)
                (STRETCH_MARGIN_DP * app.resources.displayMetrics.density).toInt() else 0
            val params = if (modal) {
                // Full-screen, focusable: the scrim blocks the app underneath; the card is placed by
                // the composable's [position] alignment. Focusable (no FLAG_NOT_FOCUSABLE) + ADJUST_RESIZE
                // lets an EDIT_TEXT inside the scene raise the soft keyboard and stay visible above it.
                WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    type,
                    WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED,
                    PixelFormat.TRANSLUCENT,
                ).apply {
                    softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                }
            } else {
                // Tap-through HUD: wrap the card, not-focusable so touches outside it reach the app,
                // placed by window gravity.
                // fullscreen: cover the whole screen and pass ALL touches through (a purely visual
                // edge-light); fullWidth: span the screen over the status bar; else wrap the card.
                // [passThrough] (computed above, where the window type needs it) decides this.
                val through = if (passThrough) WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE else 0
                val edgeFlags = when {
                    fullscreen -> WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or through
                    fullWidth -> WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or through
                    // Edge strips (fraction-height side / fraction-width bottom) extend to the TRUE
                    // screen edge — over the status/nav-bar insets — so a swipe right on the edge lands
                    // on the strip, not the app behind it (no mini-gap).
                    heightFraction > 0f || widthFraction > 0f ->
                        WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or through
                    // Absolute x / y are pixels of the whole screen, so the window is laid out in it —
                    // not in the area under the status bar, which would shift it down by the bar's height.
                    absolute -> WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or through
                    else -> through
                }
                // For fullscreen, size to the REAL physical display at (0,0): MATCH_PARENT gives the
                // (mis)reported content area on some foldables (Huawei folded), leaving a gap under the
                // status bar. Pinning TOP|START at the real size covers the whole screen, edge to edge.
                val real = realMetrics(wm)
                // The card's own size in pixels — asked for EXPLICITLY, never WRAP_CONTENT.
                //
                // A WRAP_CONTENT window is not measured at the screen width: ViewRootImpl.measureHierarchy
                // first measures the content against `config_prefDialogWidth` (320dp on this device, the
                // AOSP default) so a dialog does not stretch across a wide screen, and keeps that width
                // unless the view reports MEASURED_STATE_TOO_SMALL. A ComposeView never sets that bit —
                // `Modifier.size()` silently COERCES into the constraints it is handed — so the trial
                // measurement always "fits" and the window stays 320dp wide, whatever the scene asks for.
                // The 380dp 衛星予測 画面 therefore came up as a 320dp card on a 413dp screen: the title
                // sat off-centre, the Generate/Close buttons ran off the right edge, and the WebView's
                // right-aligned progress count (2193/3500) was cut in half by the card's own clip
                // (白い熊, 2026-09-02). The height was never affected — the heuristic is width-only.
                //
                // Every non-modal branch below draws a card of a KNOWN size, so there is nothing to wrap:
                // fullWidth/widthFraction fix the width and keep `heightDp`, heightFraction fixes the
                // height and keeps `widthDp`, and the plain HUD is `Modifier.size(widthDp, heightDp)`.
                val density = app.resources.displayMetrics.density
                val cardW = (scene.widthDp.coerceAtLeast(1) * density).toInt()
                val cardH = (scene.heightDp.coerceAtLeast(1) * density).toInt()
                WindowManager.LayoutParams(
                    when {
                        fullscreen -> real.widthPixels
                        fullWidth -> WindowManager.LayoutParams.MATCH_PARENT
                        widthFraction > 0f -> (widthFraction * real.widthPixels).toInt()
                        stretchMarginPx > 0 -> real.widthPixels - 2 * stretchMarginPx
                        else -> cardW
                    },
                    when {
                        fullscreen -> real.heightPixels
                        heightFraction > 0f -> (heightFraction * real.heightPixels).toInt()
                        stretchMarginPx > 0 -> minOf(cardH, usableHeight(wm, real) - 2 * stretchMarginPx)
                        else -> cardH
                    },
                    type,
                    // On the accessibility overlay the bottom bar stays NOT_FOCUSABLE (it captures the
                    // gesture without holding key focus, so the keyboard works). Without the service it
                    // falls back to a focusable window (NOT_TOUCH_MODAL) — captures, but holds focus.
                    (if (widthFraction > 0f && a11y == null) WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE) or
                        WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED or edgeFlags or
                        // A finger that lands on this window while another finger already rests on
                        // the app behind it is delivered here only if this window takes split touches;
                        // without the flag the input dispatcher drops it. That is why the edge strips'
                        // swipes (画面操作's screenshot swipe) did nothing while one finger held
                        // something on screen (白い熊, 2026-12-25).
                        WindowManager.LayoutParams.FLAG_SPLIT_TOUCH or
                        (if (dismissOnOutside) WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH else 0) or
                        // keepScreenOn: this window blocks the screen timeout while it is shown. The 音楽
                        // 良/削除 HUDs use it — they exist exactly while music plays in the foreground
                        // player, so the display stays on during playback (EMUI ignores the player's own
                        // KEEP_SCREEN_ON when an overlay sits on top).
                        (if (keepScreenOn) WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON else 0),
                    PixelFormat.TRANSLUCENT,
                ).apply {
                    // Fallback for the same Android-12 obscured-touch rule the a11y routing above solves
                    // properly: with no accessibility service to borrow a trusted overlay from, the only
                    // other way to keep taps reaching the app below is to stay at or under the system's
                    // maximum obscuring opacity. Dims the overlay slightly; still far better than a screen
                    // that ignores every tap.
                    if (passThrough && a11y == null) alpha = PASS_THROUGH_ALPHA
                    // An edge strip that paints nothing is no layer for the compositor. See [UnseenStrip].
                    if (heightFraction > 0f || widthFraction > 0f) alpha = stripAlpha(scene)
                    gravity = if (fullscreen) Gravity.TOP or Gravity.START else sceneGravity(position)
                    val pos = position?.trim()?.lowercase()
                    when {
                        fullscreen -> { x = 0; y = 0 }
                        absolute -> {
                            gravity = Gravity.TOP or Gravity.START
                            x = xPx!!.coerceIn(0, (real.widthPixels - cardW).coerceAtLeast(0))
                            y = yPx!!.coerceIn(0, (real.heightPixels - cardH).coerceAtLeast(0))
                        }
                        // Edge HUDs (the music 良/削) sit in the lower-middle, dropping further on the
                        // wider fold states (where the app's controls move down). y is from the v-centre.
                        pos == "left" || pos == "right" -> {
                            // Inset from the very edge (out of the OEM's edge-gesture region, so a slide reaches us).
                            if (insetDp > 0) x = (insetDp * app.resources.displayMetrics.density).toInt()
                            // vAlign places an edge strip in the top / middle / bottom third (its vertical
                            // gravity); keeping the horizontal (left/right) part. Falls back to the legacy
                            // edgeCenter / media-HUD fraction when unset.
                            val horiz = gravity and Gravity.HORIZONTAL_GRAVITY_MASK
                            // Numeric vAlign (0..1): the scene's vertical CENTER sits at that fraction of
                            // the screen height (e.g. 0.8 = centred on the player's progress-bar line) —
                            // fold-state-proportional, unlike the legacy per-width pixel drop below.
                            val vFrac = vAlign?.trim()?.toFloatOrNull()
                            when {
                                vFrac != null -> {
                                    gravity = horiz or Gravity.TOP
                                    val sceneHpx = (scene.heightDp * app.resources.displayMetrics.density).toInt()
                                    y = ((vFrac.coerceIn(0f, 1f) * real.heightPixels).toInt() - sceneHpx / 2)
                                        .coerceIn(0, (real.heightPixels - sceneHpx).coerceAtLeast(0))
                                }
                                vAlign?.trim()?.lowercase() == "top" -> { gravity = horiz or Gravity.TOP; y = 0 }
                                vAlign?.trim()?.lowercase() == "bottom" -> { gravity = horiz or Gravity.BOTTOM; y = 0 }
                                vAlign?.trim()?.lowercase() in setOf("center", "middle") -> { gravity = horiz or Gravity.CENTER_VERTICAL; y = 0 }
                                else -> {
                                    y = if (edgeCenter) 0 else {
                                        val frac = when {
                                            real.widthPixels < 1500 -> 0.06f
                                            real.widthPixels < 2150 -> 0.19f
                                            else -> 0.27f
                                        }
                                        (frac * real.heightPixels).toInt()
                                    }
                                }
                            }
                        }
                        // Bottom or top edge bar: hAlign picks the left / centre / right third (horizontal
                        // gravity); flush at the very edge. The top ones came with the tap that turns the
                        // screen off (白い熊, 2027-01-01).
                        (pos == "bottom" || pos == "top") && (widthFraction > 0f || hAlign != null) -> {
                            val vert = gravity and Gravity.VERTICAL_GRAVITY_MASK
                            gravity = vert or when (hAlign?.trim()?.lowercase()) {
                                "left" -> Gravity.START
                                "right" -> Gravity.END
                                else -> Gravity.CENTER_HORIZONTAL
                            }
                            y = 0
                        }
                        // A full-width bar sits flush over the status bar; a regular HUD gets a small inset.
                        !fullWidth && gravity != Gravity.CENTER -> y = (48 * app.resources.displayMetrics.density).toInt()
                    }
                }
            }
            if (showWhenLocked) {
                // Show over the lockscreen without unlocking (Tasker's wakedance trick). On EMUI the
                // accessibility overlay otherwise sits BELOW the keyguard, so the scene is hidden.
                @Suppress("DEPRECATION")
                params.flags = params.flags or WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
            }
            // Only a window that belongs on the service needs one: the app context outlives every overlay
            // it owns, so an APPLICATION_OVERLAY is never taken away behind our back.
            val respawn: (() -> Unit)? = if (!trusted) null else {
                {
                    show(
                        context = app, scene = scene, position = position, modal = modal, timeoutMs = timeoutMs,
                        dismissOnOutside = dismissOnOutside, fullWidth = fullWidth, fullscreen = fullscreen,
                        edgeCenter = edgeCenter, insetDp = insetDp, heightFraction = heightFraction, vAlign = vAlign,
                        widthFraction = widthFraction, hAlign = hAlign, showWhenLocked = showWhenLocked,
                        keepScreenOn = keepScreenOn, stretch = stretch, xPx = xPx, yPx = yPx,
                    )
                }
            }
            runCatching { wm.addView(composeView, params) }
                .onSuccess {
                    owner.onResume()
                    val overlay = Overlay(composeView, owner, params, wm, fullscreen, heightFraction, widthFraction, timeoutMs, stretchMarginPx = stretchMarginPx,
                        stretchHeightPx = (scene.heightDp.coerceAtLeast(1) * app.resources.displayMetrics.density).toInt(),
                        respawn = respawn.takeIf { a11y != null },
                        strip = scene.takeIf { !modal && (heightFraction > 0f || widthFraction > 0f) },
                        edge = position?.trim()?.lowercase()
                            ?.takeIf { !modal && !passThrough && heightFraction > 0f && it in EdgeGapBook.EDGES },
                        another = { OverlayLifecycleOwner().apply { onCreate() }.let { sceneView(it) to it } })
                    if (overlay.strip != null) ensureUnseenWatch()
                    active[scene.id] = overlay
                    noteStripWidths()
                    // Shown before the service was up (a start, an update): a plain window for now, and
                    // the trusted one takes its place as soon as the service connects.
                    if (a11y == null && respawn != null) pendingA11yRespawn[scene.id] = respawn
                    shownNames[scene.id] = scene.name
                    if (suspended) {
                        composeView.visibility = android.view.View.GONE
                        owner.onStop()
                    }
                    if (fullscreen || heightFraction > 0f || widthFraction > 0f || stretchMarginPx > 0) ensureDisplayListener(app)
                    // Exclude the strip's whole area from the system edge gestures (back swipe, and on
                    // devices that honour it the bottom home/recents swipe) so the slide reaches the
                    // overlay instead of triggering the system gesture. Applied on every layout — a
                    // post{} can run before the view is measured (width/height 0 → an empty, useless rect).
                    if (!modal && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        composeView.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
                            if (v.width > 0 && v.height > 0) {
                                v.systemGestureExclusionRects = listOf(android.graphics.Rect(0, 0, v.width, v.height))
                            }
                        }
                    }
                    // A strip shown while an app's grip is announced gets the gap once it has a place.
                    if (overlay.edge != null) {
                        composeView.addOnLayoutChangeListener { _, l, t, r, b, oldL, oldT, oldR, oldB ->
                            if ((l != oldL || t != oldT || r != oldR || b != oldB) && !gapBook.isEmpty) applyGaps()
                        }
                    }
                    if (timeoutMs > 0) {
                        val r = Runnable { hide(scene.id) }
                        overlay.dismissRunnable = r
                        main.postDelayed(r, timeoutMs)
                    }
                }
                .onFailure {
                    // Was silent, and that is how a missing edge bar stayed a mystery: an a11y-hosted
                    // window whose service has gone throws here, the scene is dropped, and nothing —
                    // no log, no flash, no Monitor entry — says so (白い熊, 2026-09-12).
                    AppLogger.warn(TAG, "overlay ${scene.name}: addView failed (a11y-hosted=${a11y != null})", it)
                    owner.onDestroy()
                }
        }
    }

    private fun sceneGravity(position: String?): Int = when (position?.trim()?.lowercase()) {
        "top" -> Gravity.TOP or Gravity.CENTER_HORIZONTAL
        "bottom" -> Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        "left" -> Gravity.START or Gravity.CENTER_VERTICAL
        "right" -> Gravity.END or Gravity.CENTER_VERTICAL
        else -> Gravity.CENTER
    }

    /**
     * True while 常時表示, the always-on clock layer, stands: every overlay is kept, yet not shown.
     * The layer is a window of its own under the overlays, so the clock strip, the battery line and
     * the notification frame would lie on top of it. They are not dismissed — the projects that own
     * them know nothing of this — only made invisible, and come back as they were.
     *
     * Invisible is not idle: a hidden scene went on expanding its texts at every write of a variable
     * and running its animations frame by frame, for nobody (until 1.7.6+000). So each overlay is
     * also stopped — its lifecycle goes below "started", which halts the frame clock of its
     * composition — and started again when the clock leaves; what changed meanwhile is drawn then.
     */
    @Volatile
    private var suspended = false

    fun setSuspended(on: Boolean) {
        main.post {
            if (suspended == on) return@post
            suspended = on
            // No strip is on screen under the clock, and the app that comes back says anew where its grip is.
            if (on && gapBook.clear()) applyGaps()
            active.values.forEach {
                it.view.visibility = if (on) android.view.View.GONE else android.view.View.VISIBLE
                if (on) it.owner.onStop() else it.owner.onResume()
            }
            if (!on) {
                refreshUnseen()
                // What an app announced while the clock stood.
                if (!gapBook.isEmpty) applyGaps()
            }
        }
    }

    /** Dismiss the overlay for [sceneId], if shown. */
    fun hide(sceneId: Long) { main.post { remove(sceneId) } }

    /** Dismiss every overlay; returns how many were showing. */
    fun hideAll(): Int {
        val n = active.size
        main.post { active.keys.toList().forEach { remove(it) } }
        return n
    }

    private fun remove(sceneId: Long) {
        shownNames.remove(sceneId)
        pendingA11yRespawn.remove(sceneId)
        val overlay = active.remove(sceneId) ?: return
        dropTwin(overlay)
        runCatching { overlay.wm.removeView(overlay.view) }
        overlay.owner.onDestroy()
        if (overlay.edge != null) noteStripWidths()
    }

    // ---------------------------------------------------------------------------------------------
    // Gaps in the side strips for the scroll bar grip of the app in front. The rules are in
    // [EdgeGapBook]; the contract with the apps is docs/sister-app-contract-edge-gap.md.
    // ---------------------------------------------------------------------------------------------

    private val gapBook = EdgeGapBook()

    /** The width of the strips that take touches, per edge — read by the automation door on its own thread. */
    @Volatile
    private var stripWidths: Map<String, Int> = emptyMap()

    /** The app the service named last, so that a repeated name costs the main thread nothing. */
    @Volatile
    private var frontTold: String? = null

    /**
     * How the last gap was cut: "insets" (the window says which pieces take touches), "split" (the
     * strip becomes two windows), or empty while none was cut. The run trace gets a line when it changes.
     */
    @Volatile
    var gapWay: String = ""
        private set

    private fun noteWay(way: String) {
        if (gapWay == way) return
        gapWay = way
        com.sysadmindoc.ruledeck.core.engine.RunTrace.line("edge gap: cut by $way")
    }

    private val touchInsets: TouchInsets? by lazy { TouchInsets.open() }

    private fun noteStripWidths() {
        stripWidths = active.values.filter { it.edge != null }
            .groupBy { it.edge!! }
            .mapValues { (_, strips) -> strips.maxOf { it.params.width } }
    }

    /**
     * [owner] says where its grip is on [edge] in screen pixels, or with a null [box] that it has none.
     * Answers the width of our strip on that edge, 0 when there is none. From any thread.
     */
    internal fun edgeGap(owner: String, edge: String, box: Box?): Int {
        main.post {
            val app = appContext ?: return@post
            val real = realMetrics(app.getSystemService(Context.WINDOW_SERVICE) as WindowManager)
            // Before the first window event of this process the app in front is the last one known.
            if (gapBook.front == null) ShiroiKumaAccessibilityService.recentApps.firstOrNull()?.let { gapBook.front(it, now()) }
            if (gapBook.announce(owner, edge, box, real.widthPixels, real.heightPixels, real.density, now())) applyGaps()
        }
        return stripWidths[edge] ?: 0
    }

    /**
     * [owner] hands back a short swipe in [direction] that began on its grip, [y] screen pixels down
     * the [edge]: the strip at that height runs what it has bound for it, as if it had taken the swipe.
     */
    fun edgeSwipe(owner: String, edge: String, direction: String, y: Int) {
        val key = EdgeGapBook.swipeKey(direction) ?: return
        main.post {
            if (suspended || !gapBook.mayAct(owner, edge)) return@post
            val strip = active.values.firstOrNull { ov ->
                ov.edge == edge && frameOf(ov)?.let { y >= it.top && y < it.bottom } == true
            }?.strip ?: return@post
            StripBindings.task(strip, key)?.let { runTask(it, strip.projectId) }
        }
    }

    /** The accessibility service names the app in front. From any thread, at every change of a window. */
    fun appInFront(pkg: String) {
        if (pkg == frontTold) return
        frontTold = pkg
        main.post { if (gapBook.front(pkg, now())) applyGaps() }
    }

    private fun dropGapsOfAnotherScreen() {
        if (gapBook.isEmpty) return
        val app = appContext ?: return
        val real = realMetrics(app.getSystemService(Context.WINDOW_SERVICE) as WindowManager)
        if (gapBook.screen(real.widthPixels, real.heightPixels)) applyGaps()
    }

    private fun now(): Long = android.os.SystemClock.elapsedRealtime()

    /** Where the window of [ov] lies on the screen — where it lay before it was made shorter. */
    private fun frameOf(ov: Overlay): Box? {
        ov.home?.let { return it.frame }
        val v = ov.view
        if (v.width <= 0 || v.height <= 0) return null
        val at = IntArray(2).also { v.getLocationOnScreen(it) }
        return Box(at[0], at[1], at[0] + v.width, at[1] + v.height)
    }

    private fun applyGaps() {
        active.values.forEach { ov ->
            val edge = ov.edge ?: return@forEach
            val frame = frameOf(ov) ?: return@forEach
            // Under the always-on clock no strip is on screen, and none is cut.
            cut(ov, frame, gapBook.effective(edge)?.takeIf { !suspended }?.intersect(frame))
        }
    }

    /**
     * Takes [hole] (screen pixels, inside [frame]) out of what the window of [ov] takes touches on;
     * null puts the whole window back.
     *
     * The window itself says which pieces of it are touchable where the platform lets us ask it to
     * ([TouchInsets]); the strip then keeps its place and its size. Where it does not — 白い熊's Mate XT
     * refused, 2026-12-31 — the strip is split: its window keeps the longer part, above or below the
     * gap, and a second window of the same scene takes the other part. Nothing but the gap is lost.
     */
    private fun cut(ov: Overlay, frame: Box, hole: Box?) {
        val pieces = hole?.let { h -> frame.minus(h).map { it.shifted(-frame.left, -frame.top) } }
        if (pieces == ov.cut) return
        ov.cut = pieces
        val insets = touchInsets
        if (insets != null && !ov.insetsFailed) {
            if (!ov.insetsHooked) {
                ov.insetsHooked = insets.hook(ov.view, pieces = { ov.cut }, onFault = {
                    main.post {
                        ov.insetsFailed = true
                        val standing = ov.cut
                        ov.cut = null
                        if (standing != null && active.containsValue(ov)) applyGaps()
                    }
                })
                if (!ov.insetsHooked) ov.insetsFailed = true
            }
            if (ov.insetsHooked) {
                if (hole != null) noteWay("insets")
                ov.view.requestLayout()
                return
            }
        }
        if (hole != null) noteWay("split")
        split(ov, frame, hole)
    }

    private fun split(ov: Overlay, frame: Box, hole: Box?) {
        val p = ov.params
        if (hole == null) {
            val home = ov.home ?: return
            dropTwin(ov)
            p.gravity = home.gravity
            p.y = home.y
            p.height = home.height
            ov.home = null
            runCatching { ov.wm.updateViewLayout(ov.view, p) }
            return
        }
        if (ov.home == null) ov.home = Home(p.gravity, p.y, p.height, frame)
        val above = hole.top - frame.top
        val below = frame.bottom - hole.bottom
        val keepsAbove = above >= below
        p.gravity = (p.gravity and Gravity.HORIZONTAL_GRAVITY_MASK) or Gravity.TOP
        p.y = if (keepsAbove) frame.top else hole.bottom
        p.height = maxOf(above, below).coerceAtLeast(1)
        runCatching { ov.wm.updateViewLayout(ov.view, p) }
        val otherY = if (keepsAbove) hole.bottom else frame.top
        val otherTall = minOf(above, below)
        val twin = ov.twin
        when {
            otherTall <= 0 -> dropTwin(ov)
            twin != null -> {
                twin.params.y = otherY
                twin.params.height = otherTall
                runCatching { ov.wm.updateViewLayout(twin.view, twin.params) }
            }
            else -> {
                val (view, owner) = ov.another?.invoke() ?: return
                val params = WindowManager.LayoutParams(p.width, otherTall, p.type, p.flags, p.format).apply {
                    gravity = p.gravity
                    x = p.x
                    y = otherY
                    alpha = p.alpha
                }
                // As for the strip itself: the system's own edge gesture stays off this piece too.
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    view.addOnLayoutChangeListener { v, _, _, _, _, _, _, _, _ ->
                        if (v.width > 0 && v.height > 0) {
                            v.systemGestureExclusionRects = listOf(android.graphics.Rect(0, 0, v.width, v.height))
                        }
                    }
                }
                runCatching { ov.wm.addView(view, params) }
                    .onSuccess { owner.onResume(); ov.twin = Twin(view, owner, params) }
                    .onFailure {
                        AppLogger.warn(TAG, "edge gap: the second window of a split strip could not be added", it)
                        owner.onDestroy()
                    }
            }
        }
    }

    private fun dropTwin(ov: Overlay) {
        val twin = ov.twin ?: return
        ov.twin = null
        runCatching { ov.wm.removeView(twin.view) }
        twin.owner.onDestroy()
    }

    /**
     * The accessibility service is going away — take its overlays off the books.
     *
     * A window added through the service dies with it, and only those windows do: the bottom edge bars
     * (`widthFraction`), the side strips and the other scenes of [TrustedOverlay] are hosted there,
     * everything else by the application context. Nothing used to notice, so [active] kept the dead ids forever and [show]'s
     * "already showing" guard turned every later 辺表示 into a no-op for exactly those scenes — the
     * bottom toolbar was gone until the next reboot and re-running 起動 could not bring it back.
     * The framework rebuilds its accessibility registry on any package install, so this fired often
     * (白い熊's phone, 2026-09-12: three teardowns inside two seconds).
     *
     * Forgetting them is what makes a manual 辺表示 work again — it re-adds them as plain app overlays
     * while the service is away. [onAccessibilityServiceConnected] puts them back properly when it returns.
     */
    fun onAccessibilityServiceGone() {
        main.post {
            val hosted = active.filterValues { it.respawn != null }
            if (hosted.isEmpty()) return@post
            AppLogger.info(TAG, "a11y service gone: releasing ${hosted.size} hosted overlay(s)")
            hosted.forEach { (id, overlay) ->
                val thunk = overlay.respawn ?: return@forEach
                remove(id) // clears pendingA11yRespawn[id] too, hence the re-put below
                pendingA11yRespawn[id] = thunk
            }
        }
    }

    /**
     * The accessibility service has (re)bound — put back the overlays it used to host.
     *
     * Also sweeps anything still sitting in [active] with a respawn thunk: when the service is killed
     * outright neither `onUnbind` nor `onDestroy` runs, so the first we hear of it is this callback and
     * the entry is still there with a window that no longer exists.
     */
    fun onAccessibilityServiceConnected() {
        main.post {
            active.filterValues { it.respawn != null }.forEach { (id, overlay) ->
                val thunk = overlay.respawn ?: return@forEach
                remove(id)
                pendingA11yRespawn[id] = thunk
            }
            if (pendingA11yRespawn.isEmpty()) return@post
            val pending = pendingA11yRespawn.toMap() // remove() below writes to the live map
            pendingA11yRespawn.clear()
            AppLogger.info(TAG, "a11y service back: restoring ${pending.size} hosted overlay(s)")
            pending.forEach { (id, thunk) ->
                // A 辺表示 run while the service was away will have re-added the scene as a plain app
                // overlay: on screen, but UNTRUSTED, so the bottom bar no longer wins the system gesture
                // it exists to catch and show() would refuse the trusted one as "already showing".
                // Drop that window first; the thunk puts the accessibility-hosted one back.
                remove(id)
                thunk()
            }
        }
    }

    private fun runTask(ref: String, projectId: Long?) {
        io.launch {
            val db = RuleDeckApp_NoHilt.db
            // Name-first (the element carries the task NAME; the id is only a legacy fallback).
            val task = resolveTaskByName(db, ref, projectId) ?: return@launch
            executeAndLogTask(appContext ?: return@launch, db, task, source = "Scene")
        }
    }

    /** Mirrors SceneActivity.setVar — case-based scope (%ALLCAPS super-global, else the scene's project). */
    private fun setVar(sceneProjectId: Long?, name: String, value: String) {
        // Dragging a panel slider keeps the panel alive (restarts its auto-dismiss countdown).
        main.post { resetTimeouts() }
        val clean = name.trim().removePrefix("%").ifBlank { return }
        val superGlobal = clean.any { it.isLetter() } && clean == clean.uppercase()
        PersistentGlobalScope.set(if (superGlobal) 0L else (sceneProjectId ?: 0L), clean, value)
    }
}

/** Minimal owner so a [ComposeView] can host Compose outside an Activity (for the overlay window).
 *  Shared with the progress panel overlay (`com.sysadmindoc.ruledeck.progress.ProgressPanelManager`). */
internal class OverlayLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {
    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

    fun onCreate() {
        savedStateController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    fun onResume() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    /** Below "started": the composition's frame clock halts — nothing is recomposed or animated. */
    fun onStop() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }

    fun onDestroy() {
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
    }
}
