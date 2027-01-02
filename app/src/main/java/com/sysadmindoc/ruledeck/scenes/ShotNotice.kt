package com.sysadmindoc.ruledeck.scenes

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.text.InputType
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.opentasker.core.accessibility.ShiroiKumaAccessibilityService
import com.sysadmindoc.ruledeck.core.engine.RunTrace
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.core.shot.ShotAfter
import com.sysadmindoc.ruledeck.core.shot.ShotOptions
import com.sysadmindoc.ruledeck.core.shot.ShotRules
import com.sysadmindoc.ruledeck.core.shot.ShotStore
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.i18n.trc
import com.sysadmindoc.ruledeck.ui.shot.shotFlash
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

/**
 * The bar at the bottom of the screen after every filing (白い熊, 2027-01-02): a thumbnail of the picture,
 * the category it went into and its name, and four buttons — Delete, Rename, Move, OK. It asks for nothing
 * and goes by itself; the line along its top runs out with its time.
 *
 * Plain views in a window of the accessibility service, like [ShotPills]. It takes touches only on itself,
 * and the keyboard only while a name is being written.
 */
object ShotNotice {
    /** What the bar is drawn from. */
    class Look(val accent: Int, val ground: Int) {
        val dim: Int get() = Color.argb(0x8C, Color.red(accent), Color.green(accent), Color.blue(accent))
    }

    /** What a tap on the bar asks for. */
    interface Taps {
        fun delete()
        fun rename()
        fun move()
        fun ok()
    }

    /** The delete role, and the two blues of the save dialog: the name light, the directory heavy. */
    const val DELETE = 0xFFFF0000.toInt()
    const val NAME = 0xFF00B0FF.toInt()
    const val DIRECTORY = 0xFF0066FF.toInt()

    private const val BAR_HEIGHT = 134
    private const val THUMB_HEIGHT = 104
    private const val WIDEST = 420

    /** What stays free between the bar and the edges of the screen. */
    private const val EDGE = 8
    private const val LOOK_MS = 500L
    private const val WAIT_MS = 90_000L

    private val main = Handler(Looper.getMainLooper())

    // Touched on the main thread only.
    private var shown: FrameLayout? = null
    private var shownBy: WindowManager? = null
    private val close = Runnable { remove("its time is over") }

    /** Shows the bar for [files], the parts of one filed picture. Called from any thread. */
    fun show(files: List<File>, o: ShotOptions) {
        val stayMs = (o.noticeSeconds * 1000).toLong()
        if (files.isEmpty() || stayMs <= 0) return
        ShotStore.scope.launch(Dispatchers.IO) {
            // Never into a screenshot that is being taken: a window that comes up over a running scrollshot
            // lies in its next frame and ends it (2026-12-27).
            var waited = 0L
            while (ShotPills.screenshotRunning() && waited < WAIT_MS) {
                delay(LOOK_MS)
                waited += LOOK_MS
            }
            val thumb = runCatching { thumbnail(files.first()) }.getOrNull()
            main.post {
                val service = ShiroiKumaAccessibilityService.service ?: return@post
                if (files.none { it.exists() }) return@post
                runCatching { Session(service, files, o, stayMs, thumb).open() }
                    .onFailure { AppLogger.warn("ShotNotice", "the bar could not be shown", it) }
            }
        }
    }

    /** Before the next screenshot is taken, so that the bar is not in it. */
    fun hide() {
        main.post { remove("a screenshot is being taken") }
    }

    private fun remove(why: String) {
        main.removeCallbacks(close)
        val view = shown ?: return
        shown = null
        runCatching { shownBy?.removeViewImmediate(view) }
        shownBy = null
        RunTrace.line("filing bar: gone, $why")
    }

    /** One bar, from the filing to its end. */
    private class Session(val service: Context, var files: List<File>, val o: ShotOptions, val stayMs: Long, val thumb: Bitmap?) {
        val look = ThemeStore.state.value.let { Look(it.accent, it.background) }
        val root = File(o.directory)
        val wm = service.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val frame = FrameLayout(service)
        val mine get() = shown === frame
        var left = 0

        fun open() {
            remove("another picture was filed")
            val px = service.resources.displayMetrics.density
            val screen = service.resources.displayMetrics.widthPixels
            // On a wide screen it begins where a bar of [WIDEST] in the middle would, and runs almost to the
            // right edge (白い熊, 2027-01-02); on the folded one it fills the width.
            left = maxOf((EDGE * px).toInt(), (screen - (WIDEST * px).toInt()) / 2 + (EDGE * px).toInt())
            val width = screen - left - (EDGE * px).toInt()
            frame.addView(bar(width))
            wm.addView(frame, params(width, writing = false))
            shown = frame
            shownBy = wm
            main.postDelayed(close, stayMs)
            RunTrace.line("filing bar: shown for ${files.first().name}")
        }

        fun params(width: Int, writing: Boolean) = WindowManager.LayoutParams(
            width, WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED or
                if (writing) 0 else WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.START
            x = left
            y = (10 * service.resources.displayMetrics.density).toInt()
            title = "Filing bar"
            if (writing) {
                // Above the keyboard, not under it.
                @Suppress("DEPRECATION")
                softInputMode = WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) fitInsetsTypes = WindowInsets.Type.systemBars() or WindowInsets.Type.ime()
            }
        }

        fun swap(view: View, writing: Boolean) {
            if (!mine) return
            frame.removeAllViews()
            frame.addView(view)
            runCatching { wm.updateViewLayout(frame, params((frame.layoutParams as WindowManager.LayoutParams).width, writing)) }
        }

        /** The bar itself, with its time running from the start. */
        fun back() {
            if (!mine) return
            swap(bar((frame.layoutParams as WindowManager.LayoutParams).width), writing = false)
            main.removeCallbacks(close)
            main.postDelayed(close, stayMs)
        }

        fun bar(width: Int): View {
            val first = files.first()
            val directory = first.parentFile
            val where = if (directory?.parentFile?.canonicalPath == root.canonicalPath) "${ShotRules.plain(root.name)} › ${ShotRules.plain(directory.name)}"
            else ShotRules.plain(directory?.name.orEmpty())
            return bar(service, look, width, tr("Filed in %s", where), first.name, thumb, words(), stayMs, object : Taps {
                override fun delete() = work(tr("The picture could not be deleted: %s")) {
                    ShotAfter.delete(files)
                    main.post { remove("the picture was deleted"); shotFlash(service.applicationContext, tr("Deleted: %s", first.name)) }
                }

                override fun rename() {
                    main.removeCallbacks(close)
                    val parts = ShotAfter.subject(first)
                    swap(renameForm(service, look, width, parts.prefix, parts.subject, parts.tail + "." + first.extension, { back() }) { text ->
                        work(tr("The picture could not be renamed: %s")) {
                            files = ShotAfter.rename(files, text, o.quotesFile)
                            main.post { back() }
                        }
                    }, writing = true)
                }

                override fun move() {
                    main.removeCallbacks(close)
                    val names = ShotRules.parse(o.rules.ifBlank { ShotRules.DEFAULT }).first.names
                    swap(moveForm(service, look, width, names, directory?.name.orEmpty(), { back() }) { name ->
                        work(tr("The picture could not be moved: %s")) {
                            files = ShotAfter.move(files, root, name, o.quotesFile)
                            main.post { back() }
                        }
                    }, writing = false)
                }

                override fun ok() = remove("OK")
            }) { remove("swiped away") }
        }

        /** Runs [what] off the main thread; a fault is said, and the bar comes back. */
        fun work(fault: String, what: () -> Unit) {
            ShotStore.scope.launch(Dispatchers.IO) {
                runCatching(what).onFailure { e ->
                    RunTrace.line("filing bar: ${e.message ?: e.javaClass.simpleName}")
                    main.post { shotFlash(service.applicationContext, String.format(fault, e.message ?: e.javaClass.simpleName)); back() }
                }
            }
        }
    }

    fun words() = listOf(tr("Delete"), trc("shot", "Rename"), trc("shot", "Move"), tr("OK"))

    /** A small copy of the picture; of a very long one its top. */
    private fun thumbnail(file: File): Bitmap? {
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.path, size)
        if (size.outWidth <= 0 || size.outHeight <= 0 || size.outHeight > 16_383 || size.outWidth > 16_383) return null
        var sample = 1
        while (size.outHeight / (sample * 2) >= 320 && size.outWidth / (sample * 2) >= 96) sample *= 2
        val small = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply { inSampleSize = sample }) ?: return null
        val most = small.width * 4
        return if (small.height > most) Bitmap.createBitmap(small, 0, 0, small.width, most) else small
    }

    private fun Context.dp(v: Float) = (v * resources.displayMetrics.density).toInt()

    private fun panel(context: Context, look: Look) = GradientDrawable().apply {
        setColor(look.ground)
        cornerRadius = context.dp(24f).toFloat()
        setStroke(context.dp(1.25f).coerceAtLeast(1), look.accent)
    }

    private fun text(context: Context, word: String, colour: Int, sp: Float, bold: Boolean = false) = TextView(context).apply {
        text = word
        setTextColor(colour)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sp)
        typeface = Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
        maxLines = 1
        ellipsize = TextUtils.TruncateAt.END
        includeFontPadding = false
    }

    /** An outlined pill: its colour is that of frame and word; the main one has the thick frame and bold text. */
    private fun pill(context: Context, look: Look, word: String, colour: Int, main: Boolean = false, onTap: () -> Unit) = TextView(context).apply {
        text = word
        setTextColor(colour)
        typeface = Typeface.create(Typeface.DEFAULT, if (main) Typeface.BOLD else Typeface.NORMAL)
        gravity = Gravity.CENTER
        maxLines = 1
        includeFontPadding = false
        setPadding(context.dp(6f), 0, context.dp(6f), 0)
        setAutoSizeTextTypeUniformWithConfiguration(9, 15, 1, TypedValue.COMPLEX_UNIT_SP)
        val shape = GradientDrawable().apply {
            setColor(look.ground)
            cornerRadius = context.dp(20f).toFloat()
            setStroke(context.dp(if (main) 3f else 1.25f).coerceAtLeast(1), colour)
        }
        background = RippleDrawable(android.content.res.ColorStateList.valueOf(colour and 0x55FFFFFF), shape, null)
        contentDescription = word
        setOnClickListener { onTap() }
    }

    private fun row(context: Context, pills: List<View>, gap: Float) = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        pills.forEachIndexed { i, p ->
            addView(p, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, 1f).apply { if (i > 0) marginStart = context.dp(gap) })
        }
    }

    private fun at(left: Int, top: Int, right: Int, width: Int = FrameLayout.LayoutParams.MATCH_PARENT, height: Int = FrameLayout.LayoutParams.WRAP_CONTENT) =
        FrameLayout.LayoutParams(width, height).apply { leftMargin = left; topMargin = top; rightMargin = right }

    /**
     * The bar: the line of its time, the thumbnail over its whole height, two lines of text and the four
     * buttons. [words] are Delete, Rename, Move, OK in the language shown.
     */
    @SuppressLint("ClickableViewAccessibility")
    fun bar(
        context: Context, look: Look, width: Int, title: String, name: String, thumb: Bitmap?, words: List<String>, stayMs: Long,
        taps: Taps, away: () -> Unit,
    ): View = FrameLayout(context).apply {
        background = panel(context, look)
        val d = { v: Float -> context.dp(v) }
        // The line of the time: it runs out towards the left.
        addView(View(context).apply { setBackgroundColor(Color.argb(0x47, Color.red(look.accent), Color.green(look.accent), Color.blue(look.accent))) }, at(d(24f), d(9f), d(24f), height = d(2f)))
        addView(View(context).apply {
            setBackgroundColor(look.accent)
            pivotX = 0f
            if (stayMs > 0) animate().scaleX(0f).setDuration(stayMs).setInterpolator(LinearInterpolator()).start()
        }, at(d(24f), d(9f), d(24f), height = d(2f)))
        var x = d(18f)
        if (thumb != null) {
            val w = (THUMB_HEIGHT.toFloat() * thumb.width / thumb.height).coerceIn(28f, 72f)
            addView(ImageView(context).apply {
                setImageBitmap(thumb)
                scaleType = ImageView.ScaleType.CENTER_CROP
                clipToOutline = true
                background = GradientDrawable().apply { setColor(Color.BLACK); cornerRadius = d(4f).toFloat() }
                foreground = GradientDrawable().apply { setColor(Color.TRANSPARENT); cornerRadius = d(4f).toFloat(); setStroke(d(1f).coerceAtLeast(1), look.accent) }
            }, at(d(14f), d(20f), 0, width = d(w), height = d(THUMB_HEIGHT.toFloat())))
            x = d(14f + w + 12f)
        }
        addView(text(context, title, look.accent, 15f, bold = true), at(x, d(21f), d(16f)))
        // A long name loses its end (白い熊, 2027-01-02: “Shorten from the end.”).
        addView(text(context, name, look.accent, 12.5f), at(x, d(48f), d(16f)))
        addView(row(context, listOf(
            pill(context, look, words[0], DELETE) { taps.delete() },
            pill(context, look, words[1], NAME) { taps.rename() },
            pill(context, look, words[2], DIRECTORY) { taps.move() },
            pill(context, look, words[3], look.accent, main = true) { taps.ok() },
        ), 6f), at(x, d(80f), d(14f), height = d(40f)))
        minimumHeight = d(BAR_HEIGHT.toFloat())
        // A swipe down sends it away.
        var from = 0f
        setOnTouchListener { _, e ->
            when (e.action) {
                MotionEvent.ACTION_DOWN -> from = e.rawY
                MotionEvent.ACTION_UP -> if (e.rawY - from > d(24f)) away()
            }
            true
        }
    }

    /** “Rename”: only what the name shows is written; the date-time and the tags stand dimmed above the field. */
    fun renameForm(context: Context, look: Look, width: Int, prefix: String, subject: String, tail: String, cancel: () -> Unit, save: (String) -> Unit): View =
        FrameLayout(context).apply {
            background = panel(context, look)
            isClickable = true
            val d = { v: Float -> context.dp(v) }
            addView(text(context, trc("shot", "Rename"), look.accent, 15f, bold = true), at(d(18f), d(16f), d(18f)))
            addView(text(context, prefix.trimEnd(';'), look.dim, 12.5f), at(d(18f), d(42f), width / 2))
            addView(text(context, tail.trim(), look.dim, 12.5f).apply { gravity = Gravity.END; ellipsize = TextUtils.TruncateAt.START }, at(width / 2, d(42f), d(18f)))
            val field = EditText(context).apply {
                setText(subject)
                setSelection(text.length)
                setTextColor(look.accent)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
                imeOptions = EditorInfo.IME_ACTION_DONE or EditorInfo.IME_FLAG_NO_EXTRACT_UI
                maxLines = 1
                setPadding(d(12f), 0, d(12f), 0)
                background = GradientDrawable().apply { setColor(look.ground); cornerRadius = d(14f).toFloat(); setStroke(d(2f), look.accent) }
                setOnEditorActionListener { v, action, _ -> if (action == EditorInfo.IME_ACTION_DONE) { save(v.text.toString()); true } else false }
            }
            addView(field, at(d(14f), d(60f), d(14f), height = d(42f)))
            addView(row(context, listOf(
                pill(context, look, tr("Cancel"), look.accent) { cancel() },
                pill(context, look, tr("Save"), look.accent, main = true) { save(field.text.toString()) },
            ), 8f), at(d(14f), d(112f), d(14f), height = d(40f)))
            minimumHeight = d(164f)
            post {
                field.requestFocus()
                (context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.showSoftInput(field, 0)
            }
        }

    /** “Move”: the directories of the rules as pills, by their words; the one the picture is in has the thick frame. */
    fun moveForm(context: Context, look: Look, width: Int, names: List<String>, present: String, cancel: () -> Unit, move: (String) -> Unit): View =
        FrameLayout(context).apply {
            background = panel(context, look)
            isClickable = true
            val d = { v: Float -> context.dp(v) }
            addView(text(context, tr("Move to"), look.accent, 15f, bold = true), at(d(18f), d(16f), d(18f)))
            val paint = Paint().apply { textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 14f, context.resources.displayMetrics); typeface = Typeface.DEFAULT_BOLD }
            val room = width - d(28f)
            var x = 0
            var y = d(42f)
            names.forEach { name ->
                val word = ShotRules.plain(name)
                val w = minOf(room, paint.measureText(word).toInt() + d(30f))
                if (x > 0 && x + w > room) { x = 0; y += d(42f) }
                addView(pill(context, look, word, look.accent, main = name == present) { if (name == present) cancel() else move(name) }, at(d(14f) + x, y, 0, width = w, height = d(36f)))
                x += w + d(6f)
            }
            y += d(44f)
            val cancelWidth = d(110f)
            addView(pill(context, look, tr("Cancel"), look.accent) { cancel() }, at(width - d(14f) - cancelWidth, y, 0, width = cancelWidth, height = d(40f)))
            minimumHeight = y + d(52f)
        }
}
