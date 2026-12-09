package com.sysadmindoc.ruledeck.core.actions

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * `Transfer Dialog`: what a task shows while bytes move — a name, a bar, how much of how much, the
 * speed, the time left, and a Cancel pill. It is a dialog of its own and not the busy dialog with a
 * bar added: "checking the connection" and "sending" are two different things and must look it
 * (白い熊, 2026-12-06 — a file of some hundred megabytes sat for a minute under a wheel that said
 * "Sending…", with nothing to tell a transfer from a hang).
 *
 * The task supplies the two numbers it can measure (bytes done, bytes in all); percentage, speed and
 * time left are worked out here from successive updates, so every task shows them the same way.
 *
 * Several files get a line each under the overall figures — done ones ticked, the one in flight with
 * its own amount and bar, the rest waiting — so that "3 files" is never one anonymous bar (白い熊,
 * 2026-12-06: “we need not just one progress line then”).
 *
 * It is nearly as large as the screen, because it is there to be read: every file with its full name,
 * its own amount and bar, and under the overall bar how many files are through, the time gone and
 * the average speed (白い熊, 2026-12-08). The screen is given back by “Continue in the background”:
 * the window goes, a notification with the same figures takes its place, and a tap on that brings
 * the window back. The transfer itself is the task's and never notices either step.
 *
 * Like the busy dialog it goes away by itself — `timeout` seconds after the LAST update, so a
 * transfer that keeps reporting is never cut off and a task that died leaves nothing behind, neither
 * a window nor a notification.
 */
class TransferDialogShowAction : Action {
    override val id = "dialog.transfer"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        if (!Settings.canDrawOverlays(ctx.app)) {
            return ActionResult.Failure("the transfer dialog needs the “display over other apps” permission")
        }
        val key = args["key"].orEmpty().trim().ifEmpty { TransferDialog.DEFAULT_KEY }
        val seconds = (args["timeout"]?.trim()?.toLongOrNull() ?: TransferDialog.DEFAULT_SECONDS).coerceIn(1L, TransferDialog.MAX_SECONDS)
        val cancelVar = args["cancel_var"]?.trim()?.removePrefix("%").orEmpty()
        // A flag left from an earlier run would cancel this one at its first look.
        if (cancelVar.isNotEmpty()) ctx.variables.set(cancelVar, "")
        val variables = ctx.variables
        val files = args["files"].orEmpty().lines().map { it.trim() }.filter { it.isNotEmpty() }
        val sizes = TransferDialog.numbers(args["sizes"])
        val shown = withContext(Dispatchers.Main) {
            TransferDialog.show(
                ctx.app, key,
                title = args["title"].orEmpty().trim(),
                name = args["name"].orEmpty().trim().ifEmpty {
                    when (files.size) {
                        0 -> ""
                        1 -> files[0]
                        else -> tr("%1\$d files", files.size)
                    }
                },
                total = args["bytes_total"]?.trim()?.toDoubleOrNull()?.toLong()?.takeIf { it > 0 } ?: sizes.sum(),
                files = files,
                sizes = sizes,
                seconds = seconds,
                onCancel = if (cancelVar.isEmpty()) null else ({ variables.set(cancelVar, "1") }),
            )
        }
        return if (shown) ActionResult.Success else ActionResult.Failure("the transfer dialog could not be shown")
    }
}

/** `Transfer Dialog — Update`: the bytes done by now. Dropped quietly when no dialog is up. */
class TransferDialogUpdateAction : Action {
    override val id = "dialog.transfer.update"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val key = args["key"].orEmpty().trim().ifEmpty { TransferDialog.DEFAULT_KEY }
        withContext(Dispatchers.Main) {
            TransferDialog.update(
                key,
                done = args["bytes"]?.trim()?.toDoubleOrNull()?.toLong(),
                total = args["bytes_total"]?.trim()?.toDoubleOrNull()?.toLong(),
                name = args["name"]?.trim()?.takeIf { it.isNotEmpty() },
                note = args["note"]?.trim(),
                fileBytes = args["file_bytes"]?.takeIf { it.isNotBlank() }?.let { TransferDialog.numbers(it) },
            )
        }
        return ActionResult.Success
    }
}

/** `Transfer Dialog — Hide`: takes the dialog of one key down, or every one when no key is given. */
class TransferDialogHideAction : Action {
    override val id = "dialog.transfer.hide"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val key = args["key"].orEmpty().trim()
        withContext(Dispatchers.Main) { TransferDialog.hide(ctx.app, key.ifEmpty { null }) }
        return ActionResult.Success
    }
}

internal object TransferDialog {
    const val DEFAULT_KEY = "transfer"
    const val DEFAULT_SECONDS = 60L
    const val MAX_SECONDS = 600L

    /** The speed is taken over this much of the recent past: steady enough to read, quick to follow. */
    private const val SPEED_WINDOW_MS = 8_000L

    private const val CHANNEL_ID = "opentasker.transfer"
    private const val NOTIFICATION_TAG = "transfer"
    private const val ACTION_RESTORE = "com.sysadmindoc.ruledeck.action.TRANSFER_DIALOG_RESTORE"
    private const val EXTRA_KEY = "key"

    /** “12,0,4096” → the numbers; anything that is no number counts as 0, so positions are kept. */
    fun numbers(text: String?): List<Long> =
        text.orEmpty().split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }.map { it.toDoubleOrNull()?.toLong() ?: 0L }

    /** One file's line in the list: its mark, its amount and its own thin bar. */
    private class Row(val view: View, val mark: TextView, val name: TextView, val amount: TextView, val bar: ProgressBar, val size: Long)

    private class Shown(
        val key: String,
        val title: String,
        val view: View,
        val params: WindowManager.LayoutParams,
        val expire: Runnable,
        val seconds: Long,
        val name: TextView,
        val bar: ProgressBar,
        val figures: TextView,
        val detail: TextView,
        val note: TextView,
        var total: Long,
        val rows: List<Row> = emptyList(),
        val list: android.widget.ScrollView? = null,
        var active: Int = -1,
        var done: Long = 0L,
        var filesDone: Int = 0,
        /** False while it runs in the background: the views live on, only the window is gone. */
        var attached: Boolean = true,
        val startedAt: Long = SystemClock.elapsedRealtime(),
        val startedWall: Long = System.currentTimeMillis(),
        var firstSample: Pair<Long, Long>? = null,
        val samples: ArrayDeque<Pair<Long, Long>> = ArrayDeque(),
    ) {
        /** Redraws the time gone once a second, between the task's reports. */
        var tick: Runnable? = null
    }

    private val handler = Handler(Looper.getMainLooper())
    private val shown = HashMap<String, Shown>()
    private var receiverRegistered = false

    /**
     * Nearly the whole screen. A WRAP_CONTENT overlay is capped at 320 dp wide on this system, and a
     * panel that follows its text would jump as the figures change — so both sides are fixed. Without
     * a list of files there is nothing to fill the height with, and the panel is as high as its text.
     */
    private fun sizeFor(context: Context, withList: Boolean): Pair<Int, Int> {
        val metrics = context.resources.displayMetrics
        fun dp(value: Int) = (value * metrics.density).toInt()
        val width = metrics.widthPixels - dp(24)
        val height = if (withList) metrics.heightPixels - dp(120) else WindowManager.LayoutParams.WRAP_CONTENT
        return width to height
    }

    /** Main thread. A dialog already up under [key] is replaced. */
    fun show(
        context: Context, key: String, title: String, name: String, total: Long, seconds: Long, onCancel: (() -> Unit)?,
        files: List<String> = emptyList(), sizes: List<Long> = emptyList(),
    ): Boolean {
        hide(context, key)
        val app = context.applicationContext
        val prefs = ThemeStore.state.value
        val accent = prefs.flashBorder
        val density = context.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager

        val nameView = TextView(context).apply {
            text = name
            setTextColor(prefs.flashText)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            maxLines = 3
            ellipsize = TextUtils.TruncateAt.END
            visibility = if (name.isEmpty()) View.GONE else View.VISIBLE
        }
        val bar = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 1000
            // Nothing measured yet → the bar runs to and fro; the first update makes it a measure.
            isIndeterminate = true
            indeterminateTintList = ColorStateList.valueOf(accent)
            progressTintList = ColorStateList.valueOf(accent)
            progressBackgroundTintList = ColorStateList.valueOf((accent and 0x00FFFFFF) or 0x55000000)
        }
        val figures = TextView(context).apply {
            setTextColor(prefs.flashText)
            // Always two lines high, so that the panel does not jump when the speed first appears.
            minLines = 2
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.MONOSPACE
        }
        val dim = (prefs.flashText and 0x00FFFFFF) or 0x99000000.toInt()
        val detail = TextView(context).apply {
            setTextColor(dim)
            minLines = 2
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            typeface = Typeface.MONOSPACE
        }
        val note = TextView(context).apply {
            setTextColor(prefs.flashText)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            visibility = View.GONE
        }
        // The list: only for more than one file — a single file is the overall line itself.
        val rows = if (files.size < 2) emptyList() else files.mapIndexed { i, file ->
            val mark = TextView(context).apply {
                setTextColor(accent)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                gravity = Gravity.CENTER
            }
            // The whole name: this is the place where a file is told from its neighbour.
            val label = TextView(context).apply {
                text = file
                setTextColor(dim)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                maxLines = 3
                ellipsize = TextUtils.TruncateAt.END
            }
            val amountView = TextView(context).apply {
                setTextColor(dim)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                typeface = Typeface.MONOSPACE
            }
            val own = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 1000
                progressTintList = ColorStateList.valueOf(accent)
                progressBackgroundTintList = ColorStateList.valueOf((accent and 0x00FFFFFF) or 0x33000000)
            }
            val texts = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(label)
                addView(amountView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(2) })
                addView(own, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(4)).apply { topMargin = dp(4) })
            }
            val box = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                setPadding(0, dp(7), dp(8), dp(7))
                addView(mark, LinearLayout.LayoutParams(dp(22), LinearLayout.LayoutParams.WRAP_CONTENT))
                addView(texts, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(4) })
            }
            Row(box, mark, label, amountView, own, sizes.getOrElse(i) { 0L })
        }
        val list = if (rows.isEmpty()) null else android.widget.ScrollView(context).apply {
            isScrollbarFadingEnabled = false
            isVerticalFadingEdgeEnabled = true
            setFadingEdgeLength(dp(16))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                rows.forEach { addView(it.view) }
            })
        }
        val (width, height) = sizeFor(context, list != null)
        val params = WindowManager.LayoutParams(
            width,
            height,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.CENTER }

        fun pill(label: String, main: Boolean, onClick: (TextView) -> Unit) = TextView(context).apply {
            text = label
            setTextColor(accent)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = if (main) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            gravity = Gravity.CENTER
            // One line, always: a pill short of width must never wrap into a tall oval.
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
            setPadding(dp(22), dp(11), dp(22), dp(11))
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                cornerRadius = dp(100).toFloat()
                // The main action of the block: a thick frame, bold. Every other one: thin, normal.
                setStroke(if (main) dp(3) else maxOf(1, (1.25f * density).toInt()), accent)
            }
            setOnClickListener { onClick(this) }
        }

        // The panel follows a turned or unfolded screen: its size is the screen's, not a constant.
        val panel = object : LinearLayout(context) {
            override fun onConfigurationChanged(newConfig: Configuration?) {
                super.onConfigurationChanged(newConfig)
                val (w, h) = sizeFor(context, list != null)
                if (w == params.width && h == params.height) return
                params.width = w
                params.height = h
                if (isAttachedToWindow) runCatching { wm.updateViewLayout(this, params) }
            }
        }.apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(16))
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = dp(22).toFloat()
                setStroke(dp(2), accent)
            }
            if (title.isNotEmpty()) addView(TextView(context).apply {
                text = title
                setTextColor(accent)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                typeface = Typeface.DEFAULT_BOLD
            })
            addView(nameView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
            addView(bar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(14)).apply { topMargin = dp(12) })
            addView(figures, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
            addView(detail, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(4) })
            addView(note, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
            if (list != null) {
                // The list takes all the height that is left; more files than fit scroll, and the one
                // in flight is kept in view.
                addView(list, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f).apply { topMargin = dp(12) })
            }
            // Going on is what one wants of a running transfer, so this is the main action.
            val goOn = pill(tr("Continue in the background"), main = true) { toBackground(app, key) }
            val cancel = if (onCancel == null) null else pill(tr("Cancel"), main = false) { button ->
                button.isEnabled = false
                button.alpha = 0.5f
                button.text = tr("Cancelling…")
                onCancel()
            }
            addView(
                // One row where both pills fit at their natural width; where they do not (the folded
                // screen), they stack at full width, the main one on top. Decided on every measure, so
                // it follows an unfolded or turned screen and the change of label to "Cancelling…".
                object : LinearLayout(context) {
                    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
                        if (cancel != null && MeasureSpec.getMode(widthSpec) != MeasureSpec.UNSPECIFIED) {
                            val free = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                            goOn.measure(free, free)
                            cancel.measure(free, free)
                            val room = MeasureSpec.getSize(widthSpec) - paddingLeft - paddingRight
                            val row = goOn.measuredWidth + dp(12) + cancel.measuredWidth <= room
                            val across = if (row) LayoutParams.WRAP_CONTENT else LayoutParams.MATCH_PARENT
                            // The params are changed in place: super.onMeasure reads them right below.
                            (goOn.layoutParams as LayoutParams).width = across
                            val below = cancel.layoutParams as LayoutParams
                            below.width = across
                            // leftMargin, never marginStart: a start margin is resolved into the left
                            // one only on a layout request, so one changed here in place stays behind
                            // (the stacked pill then stood 12 dp in and was cut off on the right).
                            below.leftMargin = if (row) dp(12) else 0
                            below.topMargin = if (row) 0 else dp(10)
                            val wanted = if (row) HORIZONTAL else VERTICAL
                            if (orientation != wanted) orientation = wanted
                        }
                        super.onMeasure(widthSpec, heightSpec)
                    }
                }.apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                    addView(goOn, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT))
                    if (cancel != null) {
                        addView(
                            cancel,
                            LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { leftMargin = dp(12) },
                        )
                    }
                },
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(14) },
            )
        }
        return try {
            wm.addView(panel, params)
            val expire = Runnable { hide(app, key) }
            val dialog = Shown(key, title, panel, params, expire, seconds, nameView, bar, figures, detail, note, total, rows, list)
            shown[key] = dialog
            draw(dialog)
            drawRows(dialog, null)
            handler.postDelayed(expire, seconds * 1000L)
            val tick = object : Runnable {
                override fun run() {
                    if (shown[key] !== dialog) return
                    if (dialog.attached) draw(dialog)
                    handler.postDelayed(this, 1000L)
                }
            }
            dialog.tick = tick
            handler.postDelayed(tick, 1000L)
            true
        } catch (_: Exception) {
            false
        }
    }

    /** Main thread. False when no dialog is up under [key]. A null argument leaves that part alone. */
    fun update(key: String, done: Long?, total: Long?, name: String?, note: String?, fileBytes: List<Long>? = null): Boolean {
        val dialog = shown[key] ?: return false
        if (fileBytes != null) drawRows(dialog, fileBytes)
        if (total != null && total > 0) dialog.total = total
        if (name != null) {
            dialog.name.text = name
            dialog.name.visibility = View.VISIBLE
        }
        if (note != null) {
            dialog.note.text = note
            dialog.note.visibility = if (note.isEmpty()) View.GONE else View.VISIBLE
        }
        if (done != null) {
            val now = SystemClock.elapsedRealtime()
            // A count that went DOWN is a new file or a restart: the old samples say nothing about it.
            if (done < dialog.done) {
                dialog.samples.clear()
                dialog.firstSample = null
            }
            dialog.done = done
            if (dialog.firstSample == null) dialog.firstSample = now to done
            dialog.samples.addLast(now to done)
            while (dialog.samples.size > 2 && now - dialog.samples.first().first > SPEED_WINDOW_MS) dialog.samples.removeFirst()
        }
        draw(dialog)
        handler.removeCallbacks(dialog.expire)
        handler.postDelayed(dialog.expire, dialog.seconds * 1000L)
        if (!dialog.attached) notify(dialog.view.context.applicationContext, dialog)
        return true
    }

    private fun draw(dialog: Shown) {
        val total = dialog.total
        val done = if (total > 0) dialog.done.coerceAtMost(total) else dialog.done
        val measured = dialog.samples.isNotEmpty()
        dialog.bar.isIndeterminate = !(measured && total > 0)
        if (measured && total > 0) dialog.bar.progress = (done * 1000L / total).toInt()
        dialog.figures.text = figures(done, total, speed(dialog), measured)
        dialog.detail.text = detail(dialog)
    }

    /**
     * Under the figures, what a glance at the bar does not tell: how many files are through, the time
     * gone, the speed over the whole transfer, and when it began.
     */
    private fun detail(dialog: Shown): String {
        val first = ArrayList<String>()
        if (dialog.rows.isNotEmpty()) first += tr("%1\$d of %2\$d files done", dialog.filesDone, dialog.rows.size)
        first += tr("%1\$s elapsed", clock((SystemClock.elapsedRealtime() - dialog.startedAt) / 1000L))
        val second = ArrayList<String>()
        average(dialog)?.let { second += tr("average %1\$s/s", amount(it.toLong())) }
        second += tr("started %1\$s", java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date(dialog.startedWall)))
        return first.joinToString(" · ") + "\n" + second.joinToString(" · ")
    }

    /**
     * The files' own lines. A file is done when all of it has arrived, in flight when part of it has,
     * and waiting otherwise; with no numbers yet ([bytes] null) every one waits.
     */
    private fun drawRows(dialog: Shown, bytes: List<Long>?) {
        if (dialog.rows.isEmpty()) return
        val accent = ThemeStore.state.value.flashBorder
        val plain = ThemeStore.state.value.flashText
        val dim = (plain and 0x00FFFFFF) or 0x99000000.toInt()
        var active = -1
        var through = 0
        dialog.rows.forEachIndexed { i, row ->
            val got = bytes?.getOrNull(i) ?: 0L
            val done = row.size > 0 && got >= row.size
            val flying = !done && got > 0
            if (done) through++
            if (flying && active < 0) active = i
            row.mark.text = if (done) "✓" else if (flying) "▸" else ""
            row.name.setTextColor(if (flying) accent else if (done) plain else dim)
            row.name.typeface = if (flying) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            row.amount.setTextColor(if (flying) plain else dim)
            row.amount.text = when {
                flying && row.size > 0 -> amountOf(got, row.size) + " · ${got * 100L / row.size} %"
                done -> amount(row.size) + " · " + tr("Done")
                row.size > 0 -> amount(row.size) + " · " + tr("Waiting")
                got > 0 -> amount(got)
                else -> tr("Waiting")
            }
            row.bar.progress = if (done) 1000 else if (row.size > 0) (got.coerceAtMost(row.size) * 1000L / row.size).toInt() else 0
        }
        dialog.filesDone = through
        // Between two files none is in flight for a moment: the view then stays where it is.
        if (active >= 0 && active != dialog.active) {
            dialog.active = active
            val view = dialog.rows[active].view
            dialog.list?.post { dialog.list.smoothScrollTo(0, maxOf(0, view.top - view.height)) }
        }
    }

    /** Bytes a second over the recent window, or null while there is too little to go by. */
    private fun speed(dialog: Shown): Double? {
        if (dialog.samples.size < 2) return null
        val (t0, b0) = dialog.samples.first()
        val (t1, b1) = dialog.samples.last()
        return if (t1 - t0 < 500L) null else (b1 - b0) * 1000.0 / (t1 - t0)
    }

    /** Bytes a second since the first report — the whole transfer, where [speed] is the last seconds. */
    private fun average(dialog: Shown): Double? {
        val (t0, b0) = dialog.firstSample ?: return null
        val (t1, b1) = dialog.samples.lastOrNull() ?: return null
        return if (t1 - t0 < 2_000L || b1 < b0) null else (b1 - b0) * 1000.0 / (t1 - t0)
    }

    /** “110.2 / 262.9 MB · 42 %” over “9.3 MB/s · 0:16 left” — only the parts that are known. */
    internal fun figures(done: Long, total: Long, speed: Double?, measured: Boolean): String {
        val parts = ArrayList<String>()
        when {
            total > 0 && measured -> {
                parts += amountOf(done, total)
                parts += "${done * 100L / total} %"
            }
            total > 0 -> parts += amount(total)
            measured -> parts += amount(done)
        }
        // Two lines by design — how much, then how fast: one long line wrapped in the middle of a
        // figure on a narrow panel.
        val pace = ArrayList<String>()
        if (speed != null && speed >= 0) {
            pace += amount(speed.toLong()) + "/s"
            if (total > 0 && speed > 1.0 && done < total) pace += tr("%1\$s left", clock(((total - done) / speed).toLong()))
        }
        return parts.joinToString(" · ") + "\n" + pace.joinToString(" · ")
    }

    private fun unitOf(bytes: Long) = when {
        bytes >= 1_073_741_824L -> 1_073_741_824.0 to "GB"
        bytes >= 1_048_576L -> 1_048_576.0 to "MB"
        bytes >= 1024L -> 1024.0 to "KB"
        else -> 1.0 to "B"
    }

    private fun amount(bytes: Long): String {
        val (size, unit) = unitOf(bytes)
        return if (size == 1.0) "$bytes B" else String.format(java.util.Locale.US, "%.1f %s", bytes / size, unit)
    }

    /** Both numbers in the unit of the total, so that they can be compared at a glance. */
    private fun amountOf(done: Long, total: Long): String {
        val (size, unit) = unitOf(total)
        return if (size == 1.0) "$done / $total B" else String.format(java.util.Locale.US, "%.1f / %.1f %s", done / size, total / size, unit)
    }

    private fun clock(seconds: Long): String {
        val s = seconds.coerceAtLeast(0)
        return if (s >= 3600) String.format(java.util.Locale.US, "%d:%02d:%02d", s / 3600, s % 3600 / 60, s % 60)
        else String.format(java.util.Locale.US, "%d:%02d", s / 60, s % 60)
    }

    // ── In the background ────────────────────────────────────────────────────────────────────────

    /**
     * Main thread. Takes the window away and leaves a notification that brings it back. The views are
     * kept and go on being written to, so the window returns exactly as far as the transfer has got.
     * Refused when this app may post no notification: the dialog could then never be brought back.
     */
    fun toBackground(app: Context, key: String) {
        val dialog = shown[key] ?: return
        if (!dialog.attached) return
        val nm = app.getSystemService(NotificationManager::class.java)
        if (nm == null || !nm.areNotificationsEnabled()) {
            Toast.makeText(app, tr("Notifications are off for this app, so the dialog could not be brought back. It stays."), Toast.LENGTH_LONG).show()
            return
        }
        registerReceiver(app)
        if (!notify(app, dialog)) return
        val wm = app.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        runCatching { wm.removeViewImmediate(dialog.view) }
        dialog.attached = false
    }

    /** Main thread. The window again, from its notification. */
    fun toForeground(app: Context, key: String) {
        val dialog = shown[key]
        // The transfer ended meanwhile: nothing to show, and a notification left over goes.
        if (dialog == null) {
            cancelNotification(app, key)
            return
        }
        if (dialog.attached) return
        val wm = app.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val (w, h) = sizeFor(app, dialog.list != null)
        dialog.params.width = w
        dialog.params.height = h
        val added = runCatching { wm.addView(dialog.view, dialog.params) }.isSuccess
        if (!added) return
        dialog.attached = true
        draw(dialog)
        cancelNotification(app, key)
    }

    private fun registerReceiver(app: Context) {
        if (receiverRegistered) return
        // Registered at run time, not in the manifest: it is only of use while this process holds a
        // dialog, and its notification goes by itself when the process does (see [notify]).
        ContextCompat.registerReceiver(
            app,
            object : BroadcastReceiver() {
                override fun onReceive(context: Context, intent: Intent) {
                    val key = intent.getStringExtra(EXTRA_KEY) ?: return
                    handler.post { toForeground(app, key) }
                }
            },
            IntentFilter(ACTION_RESTORE),
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        receiverRegistered = true
    }

    private fun notificationId(key: String) = 0x7F5E00 + (key.hashCode() and 0xFF)

    /** The dialog's figures as an ongoing notification. Posted again at every report. */
    private fun notify(app: Context, dialog: Shown): Boolean = runCatching {
        val nm = app.getSystemService(NotificationManager::class.java) ?: return false
        // Silent and low: it is a place to come back from, not news.
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, tr("Transfers"), NotificationManager.IMPORTANCE_LOW).apply { setShowBadge(false) },
        )
        val id = notificationId(dialog.key)
        val restore = PendingIntent.getBroadcast(
            app,
            id,
            Intent(ACTION_RESTORE).setPackage(app.packageName).putExtra(EXTRA_KEY, dialog.key),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val total = dialog.total
        val done = if (total > 0) dialog.done.coerceAtMost(total) else dialog.done
        val measured = dialog.samples.isNotEmpty()
        val lines = figures(done, total, speed(dialog), measured).lines().filter { it.isNotBlank() }
        val builder = NotificationCompat.Builder(app, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(com.sysadmindoc.ruledeck.ui.theme.UiRoles.argb(com.sysadmindoc.ruledeck.ui.theme.UiRole.NOTIFICATION_ACCENT))
            .setContentTitle(dialog.title.ifEmpty { dialog.name.text.toString() })
            .setContentText(lines.joinToString(" · ").ifEmpty { tr("Tap to show the transfer again") })
            .setSubText(tr("Tap to show the transfer again"))
            .setStyle(NotificationCompat.BigTextStyle().bigText((lines + detail(dialog).lines()).joinToString("\n")))
            .setProgress(1000, if (total > 0) (done * 1000L / total).toInt() else 0, !(measured && total > 0))
            .setOngoing(true)
            .setAutoCancel(false)
            .setOnlyAlertOnce(true)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setWhen(dialog.startedWall)
            .setShowWhen(true)
            .setContentIntent(restore)
            // Should this process die with the dialog in the background, nobody is left to take the
            // notification down — so it carries the dialog's own time limit, renewed at every report.
            .setTimeoutAfter(dialog.seconds * 1000L + 5_000L)
        nm.notify(NOTIFICATION_TAG, id, builder.build())
        true
    }.getOrDefault(false)

    private fun cancelNotification(app: Context, key: String) {
        runCatching { app.getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_TAG, notificationId(key)) }
    }

    /** Main thread. [key] null takes every transfer dialog down — window or notification. */
    fun hide(context: Context, key: String?) {
        val keys = if (key == null) shown.keys.toList() else listOf(key)
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        keys.forEach { k ->
            val dialog = shown.remove(k) ?: return@forEach
            handler.removeCallbacks(dialog.expire)
            dialog.tick?.let { handler.removeCallbacks(it) }
            if (dialog.attached) runCatching { wm.removeViewImmediate(dialog.view) }
            else cancelNotification(context.applicationContext, k)
        }
    }
}
