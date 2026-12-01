package com.sysadmindoc.ruledeck.core.actions

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * `Busy Dialog — Show`: a small dialog with a turning wheel, for the seconds in which a task works
 * and has nothing to show yet (白い熊, 2026-11-30: a check that takes six seconds looked like nothing
 * was happening at all). The task goes on at once; `Busy Dialog — Hide` takes the dialog down, and
 * what follows — the real window, or the error — takes its place.
 *
 * It is drawn over everything and takes no touches, so a dialog nobody took down can never lock the
 * screen. For the same reason it always goes away by itself: after `timeout` seconds at the latest.
 */
class BusyDialogShowAction : Action {
    override val id = "dialog.busy"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        if (!Settings.canDrawOverlays(ctx.app)) {
            return ActionResult.Failure("the busy dialog needs the “display over other apps” permission")
        }
        val key = args["key"].orEmpty().trim().ifEmpty { BusyDialog.DEFAULT_KEY }
        val seconds = (args["timeout"]?.trim()?.toLongOrNull() ?: BusyDialog.DEFAULT_SECONDS).coerceIn(1L, BusyDialog.MAX_SECONDS)
        val shown = withContext(Dispatchers.Main) {
            BusyDialog.show(ctx.app, key, args["title"].orEmpty().trim(), args["text"].orEmpty().trim(), seconds)
        }
        return if (shown) ActionResult.Success else ActionResult.Failure("the busy dialog could not be shown")
    }
}

/** `Busy Dialog — Hide`: takes the dialog of one key down, or every one when no key is given. */
class BusyDialogHideAction : Action {
    override val id = "dialog.busy.hide"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val key = args["key"].orEmpty().trim()
        withContext(Dispatchers.Main) { BusyDialog.hide(ctx.app, key.ifEmpty { null }) }
        return ActionResult.Success
    }
}

internal object BusyDialog {
    const val DEFAULT_KEY = "busy"
    const val DEFAULT_SECONDS = 60L
    const val MAX_SECONDS = 600L

    private val handler = Handler(Looper.getMainLooper())
    private val shown = HashMap<String, Pair<View, Runnable>>()

    /** Main thread. A dialog already up under [key] is replaced. */
    fun show(context: Context, key: String, title: String, text: String, seconds: Long): Boolean {
        hide(context, key)
        val prefs = ThemeStore.state.value
        val accent = prefs.flashBorder
        val density = context.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val wheel = ProgressBar(context).apply {
            isIndeterminate = true
            indeterminateTintList = ColorStateList.valueOf(accent)
        }
        val words = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            if (title.isNotEmpty()) addView(TextView(context).apply {
                this.text = title
                setTextColor(accent)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                typeface = Typeface.DEFAULT_BOLD
            })
            if (text.isNotEmpty()) addView(TextView(context).apply {
                this.text = text
                setTextColor(prefs.flashText)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            })
        }
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(16))
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = dp(22).toFloat()
                setStroke(dp(2), accent)
            }
            addView(wheel, LinearLayout.LayoutParams(dp(40), dp(40)))
            addView(words, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(16) })
        }
        val width = minOf(context.resources.displayMetrics.widthPixels - dp(48), dp(380))
        val scrim = FrameLayout(context).apply {
            setBackgroundColor(0x66000000)
            addView(panel, FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
            panel.minimumWidth = minOf(width, dp(220))
        }
        (panel.layoutParams as FrameLayout.LayoutParams).apply { leftMargin = dp(24); rightMargin = dp(24) }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            // No touches at all: whatever happens to the task, the screen under it stays usable.
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        )
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return try {
            wm.addView(scrim, params)
            val expire = Runnable { hide(context, key) }
            shown[key] = scrim to expire
            handler.postDelayed(expire, seconds * 1000L)
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Main thread. [key] null takes every busy dialog down. */
    fun hide(context: Context, key: String?) {
        val keys = if (key == null) shown.keys.toList() else listOf(key)
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        keys.forEach { k ->
            val (view, expire) = shown.remove(k) ?: return@forEach
            handler.removeCallbacks(expire)
            runCatching { wm.removeViewImmediate(view) }
        }
    }
}
