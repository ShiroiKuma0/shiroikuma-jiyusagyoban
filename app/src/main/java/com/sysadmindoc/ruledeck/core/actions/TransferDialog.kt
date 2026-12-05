package com.sysadmindoc.ruledeck.core.actions

import android.content.Context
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
 * Only the panel is a window: the screen around it stays usable during a long transfer. Like the busy
 * dialog it goes away by itself — `timeout` seconds after the LAST update, so a transfer that keeps
 * reporting is never cut off and a task that died leaves nothing behind.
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

    /** “12,0,4096” → the numbers; anything that is no number counts as 0, so positions are kept. */
    fun numbers(text: String?): List<Long> =
        text.orEmpty().split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }.map { it.toDoubleOrNull()?.toLong() ?: 0L }

    /** One file's line in the list: its mark, its amount and its own thin bar. */
    private class Row(val view: View, val mark: TextView, val name: TextView, val amount: TextView, val bar: ProgressBar, val size: Long)

    private class Shown(
        val view: View,
        val expire: Runnable,
        val seconds: Long,
        val name: TextView,
        val bar: ProgressBar,
        val figures: TextView,
        val note: TextView,
        var total: Long,
        val rows: List<Row> = emptyList(),
        val list: android.widget.ScrollView? = null,
        var active: Int = -1,
        var done: Long = 0L,
        val samples: ArrayDeque<Pair<Long, Long>> = ArrayDeque(),
    )

    private val handler = Handler(Looper.getMainLooper())
    private val shown = HashMap<String, Shown>()

    /** Main thread. A dialog already up under [key] is replaced. */
    fun show(
        context: Context, key: String, title: String, name: String, total: Long, seconds: Long, onCancel: (() -> Unit)?,
        files: List<String> = emptyList(), sizes: List<Long> = emptyList(),
    ): Boolean {
        hide(context, key)
        val prefs = ThemeStore.state.value
        val accent = prefs.flashBorder
        val density = context.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()

        val nameView = TextView(context).apply {
            text = name
            setTextColor(prefs.flashText)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.MIDDLE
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
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            typeface = Typeface.MONOSPACE
        }
        val note = TextView(context).apply {
            setTextColor(prefs.flashText)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            visibility = View.GONE
        }
        // The list: only for more than one file — a single file is the overall line itself.
        val dim = (prefs.flashText and 0x00FFFFFF) or 0x99000000.toInt()
        val rows = if (files.size < 2) emptyList() else files.mapIndexed { i, file ->
            val mark = TextView(context).apply {
                setTextColor(accent)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                gravity = Gravity.CENTER
            }
            val label = TextView(context).apply {
                text = file
                setTextColor(dim)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.MIDDLE
            }
            val amountView = TextView(context).apply {
                setTextColor(dim)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
                typeface = Typeface.MONOSPACE
            }
            val own = ProgressBar(context, null, android.R.attr.progressBarStyleHorizontal).apply {
                max = 1000
                progressTintList = ColorStateList.valueOf(accent)
                progressBackgroundTintList = ColorStateList.valueOf((accent and 0x00FFFFFF) or 0x33000000)
            }
            val line = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(mark, LinearLayout.LayoutParams(dp(18), LinearLayout.LayoutParams.WRAP_CONTENT))
                addView(label, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply { marginStart = dp(4) })
                addView(amountView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(8) })
            }
            val box = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(0, dp(4), 0, dp(4))
                addView(line)
                addView(own, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(4)).apply { topMargin = dp(3); marginStart = dp(22) })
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
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(16), dp(18), dp(14))
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = dp(22).toFloat()
                setStroke(dp(2), accent)
            }
            if (title.isNotEmpty()) addView(TextView(context).apply {
                text = title
                setTextColor(accent)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                typeface = Typeface.DEFAULT_BOLD
            })
            addView(nameView, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(6) })
            addView(bar, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(12)).apply { topMargin = dp(12) })
            addView(figures, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(8) })
            addView(note, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(4) })
            if (list != null) {
                // Up to five files are seen at once; more scroll, and the one in flight is kept in view.
                addView(list, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(34) * minOf(rows.size, 5)).apply { topMargin = dp(10) })
            }
            if (onCancel != null) {
                // Not the main action of anything: a thin frame, normal weight.
                addView(
                    TextView(context).apply {
                        text = tr("Cancel")
                        setTextColor(accent)
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                        gravity = Gravity.CENTER
                        setPadding(dp(22), dp(10), dp(22), dp(10))
                        background = GradientDrawable().apply {
                            setColor(Color.TRANSPARENT)
                            cornerRadius = dp(100).toFloat()
                            setStroke(maxOf(1, (1.25f * density).toInt()), accent)
                        }
                        setOnClickListener {
                            isEnabled = false
                            alpha = 0.5f
                            text = tr("Cancelling…")
                            onCancel()
                        }
                    },
                    LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                        topMargin = dp(12)
                        gravity = Gravity.CENTER_HORIZONTAL
                    },
                )
            }
        }
        // A fixed width: a WRAP_CONTENT overlay is capped at 320 dp on this system, and the figures
        // line would make the panel jump as its numbers change.
        val width = minOf(context.resources.displayMetrics.widthPixels - dp(48), dp(380))
        val touch = if (onCancel == null) WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE else 0
        val params = WindowManager.LayoutParams(
            width,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or touch,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.CENTER }
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return try {
            wm.addView(panel, params)
            val expire = Runnable { hide(context, key) }
            val dialog = Shown(panel, expire, seconds, nameView, bar, figures, note, total, rows, list)
            shown[key] = dialog
            draw(dialog)
            drawRows(dialog, null)
            handler.postDelayed(expire, seconds * 1000L)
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
            if (done < dialog.done) dialog.samples.clear()
            dialog.done = done
            dialog.samples.addLast(now to done)
            while (dialog.samples.size > 2 && now - dialog.samples.first().first > SPEED_WINDOW_MS) dialog.samples.removeFirst()
        }
        draw(dialog)
        handler.removeCallbacks(dialog.expire)
        handler.postDelayed(dialog.expire, dialog.seconds * 1000L)
        return true
    }

    private fun draw(dialog: Shown) {
        val total = dialog.total
        val done = if (total > 0) dialog.done.coerceAtMost(total) else dialog.done
        val measured = dialog.samples.isNotEmpty()
        dialog.bar.isIndeterminate = !(measured && total > 0)
        if (measured && total > 0) dialog.bar.progress = (done * 1000L / total).toInt()
        dialog.figures.text = figures(done, total, speed(dialog), measured)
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
        dialog.rows.forEachIndexed { i, row ->
            val got = bytes?.getOrNull(i) ?: 0L
            val done = row.size > 0 && got >= row.size
            val flying = !done && got > 0
            if (flying && active < 0) active = i
            row.mark.text = if (done) "✓" else if (flying) "▸" else ""
            row.name.setTextColor(if (flying) accent else dim)
            row.name.typeface = if (flying) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            row.amount.setTextColor(if (flying) plain else dim)
            row.amount.text = if (flying && row.size > 0) amountOf(got, row.size) else if (row.size > 0) amount(row.size) else if (got > 0) amount(got) else ""
            row.bar.progress = if (done) 1000 else if (row.size > 0) (got.coerceAtMost(row.size) * 1000L / row.size).toInt() else 0
        }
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

    /** Main thread. [key] null takes every transfer dialog down. */
    fun hide(context: Context, key: String?) {
        val keys = if (key == null) shown.keys.toList() else listOf(key)
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        keys.forEach { k ->
            val dialog = shown.remove(k) ?: return@forEach
            handler.removeCallbacks(dialog.expire)
            runCatching { wm.removeViewImmediate(dialog.view) }
        }
    }
}
