package com.sysadmindoc.ruledeck.core.actions

import android.animation.ValueAnimator
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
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
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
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
import com.sysadmindoc.ruledeck.i18n.trc
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.UiRoles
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
 * It is there to be read: every file with its full name, its own amount and bar, how many files
 * are through, the time gone and the average speed (白い熊, 2026-12-08). And it is there to be looked
 * at (白い熊, 2026-12-14): the share that is through is a ring with the percentage in it, the speed a
 * graph, the figures tiles with icons, the way a strip from the phone to where the files go, each
 * file a card with the icon of its kind, and the states have colours — green done, red failed, amber
 * waiting. It is as high as its content and no higher. The screen is given back by “Continue in the background”:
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
                route = TransferDialog.route(args["route"]),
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
                route = args["route"]?.trim()?.takeIf { it.isNotEmpty() },
                failed = args["file_failed"]?.takeIf { it.isNotBlank() }?.let { TransferDialog.numbers(it) },
            )
        }
        return ActionResult.Success
    }
}

/**
 * `Transfer Dialog — Hide`: takes the dialog of one key down, or every one when no key is given. A
 * transfer that has gone through shows its finished state for a moment first.
 */
class TransferDialogHideAction : Action {
    override val id = "dialog.transfer.hide"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val key = args["key"].orEmpty().trim()
        withContext(Dispatchers.Main) { TransferDialog.finish(ctx.app, key.ifEmpty { null }) }
        return ActionResult.Success
    }
}

internal object TransferDialog {
    const val DEFAULT_KEY = "transfer"
    const val DEFAULT_SECONDS = 60L
    const val MAX_SECONDS = 600L

    /** The speed is taken over this much of the recent past: steady enough to read, quick to follow. */
    private const val SPEED_WINDOW_MS = 8_000L

    /** Bytes count as moving for this long after the last report that brought more of them. */
    private const val MOVING_MS = 4_000L

    /** How long the finished state stays before the window goes. A tap takes it away at once. */
    private const val FINISH_MS = 2_200L

    private const val CHANNEL_ID = "opentasker.transfer"
    private const val NOTIFICATION_TAG = "transfer"
    private const val ACTION_RESTORE = "com.sysadmindoc.ruledeck.action.TRANSFER_DIALOG_RESTORE"
    private const val EXTRA_KEY = "key"

    private const val WAITING = 0
    private const val FLYING = 1
    private const val DONE = 2
    private const val FAILED = 3

    /** “12,0,4096” → the numbers; anything that is no number counts as 0, so positions are kept. */
    fun numbers(text: String?): List<Long> =
        text.orEmpty().split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }.map { it.toDoubleOrNull()?.toLong() ?: 0L }

    /** “phone direct pc” → the icons of the route's two ends and of the way between them. */
    class Route(val from: TransferIcon?, val way: TransferIcon?, val to: TransferIcon?)

    /** Three words, apart by spaces or “>”. Anything else is no route, and the note stays a plain line. */
    fun route(text: String?): Route? {
        val words = text.orEmpty().split(' ', '>', ',').map { it.trim() }.filter { it.isNotEmpty() }
        return if (words.size != 3) null else Route(TransferIcon.of(words[0]), TransferIcon.of(words[1]), TransferIcon.of(words[2]))
    }

    /** One file's card: its sheet, its name and amount, its own bar, and the mark of its state at the right. */
    private class Row(
        val view: View,
        val frame: GradientDrawable,
        val icon: TransferFileIconView,
        val name: TextView,
        val amount: TextView,
        val bar: TransferBarView,
        val badge: TransferIconView,
        val ring: TransferRingView,
        val size: Long,
    ) {
        var state = -1
    }

    /** The views the figures are written into. */
    private class Ui(
        val name: TextView,
        val headPercent: TextView,
        val ring: TransferRingView,
        val amount: TextView,
        val filesLine: TextView,
        val graph: TransferGraphView,
        val speed: TextView,
        val left: TextView,
        val elapsed: TextView,
        val routeBox: LinearLayout,
        val routeFrame: GradientDrawable,
        val from: TransferIconView,
        val way: TransferIconView,
        val to: TransferIconView,
        val flows: List<TransferFlowView>,
        val note: TextView,
        val body: ScrollView,
        val cards: View?,
    )

    private class Shown(
        val key: String,
        val title: String,
        val view: LinearLayout,
        val params: WindowManager.LayoutParams,
        val expire: Runnable,
        val seconds: Long,
        val ui: Ui,
        var total: Long,
        val rows: List<Row> = emptyList(),
        var route: Route? = null,
        var active: Int = -1,
        var done: Long = 0L,
        var filesDone: Int = 0,
        var fileBytes: List<Long>? = null,
        var failed: Set<Int> = emptySet(),
        /** False while it runs in the background: the views live on, only the window is gone. */
        var attached: Boolean = true,
        val startedAt: Long = SystemClock.elapsedRealtime(),
        val startedWall: Long = System.currentTimeMillis(),
        var movedAt: Long = SystemClock.elapsedRealtime(),
        var firstSample: Pair<Long, Long>? = null,
        val samples: ArrayDeque<Pair<Long, Long>> = ArrayDeque(),
    ) {
        /** Redraws the time gone once a second, between the task's reports. */
        var tick: Runnable? = null

        /** What moves by itself — the dots on the route, the sheen on the bar. Runs only while the window is up. */
        var motion: ValueAnimator? = null
    }

    private val handler = Handler(Looper.getMainLooper())
    private val shown = HashMap<String, Shown>()

    /** Windows that show their finished state and are about to go: key → what takes each down. */
    private val leaving = HashMap<String, Runnable>()
    private var receiverRegistered = false

    /**
     * Nearly the whole width. A WRAP_CONTENT overlay is capped at 320 dp wide on this system, so the
     * width is fixed. The height is the content's: the panel ends under the last file (白い熊,
     * 2026-12-14 — three files used to leave the lower half of the screen an empty black), and is
     * capped by the panel itself, which then scrolls (see the panel's onMeasure).
     */
    private fun widthFor(context: Context): Int {
        val metrics = context.resources.displayMetrics
        return metrics.widthPixels - (24 * metrics.density).toInt()
    }

    /** The panel as built, before it is put on the screen. */
    private class Built(val panel: LinearLayout, val params: WindowManager.LayoutParams, val ui: Ui, val rows: List<Row>, val started: TextView)

    /** Main thread. A dialog already up under [key] is replaced. */
    fun show(
        context: Context, key: String, title: String, name: String, total: Long, seconds: Long, onCancel: (() -> Unit)?,
        files: List<String> = emptyList(), sizes: List<Long> = emptyList(), route: Route? = null,
    ): Boolean {
        hide(context, key)
        val app = context.applicationContext
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return try {
            val built = build(context, key, title, name, onCancel, files, sizes)
            wm.addView(built.panel, built.params)
            val expire = Runnable { hide(app, key) }
            val dialog = Shown(key, title, built.panel, built.params, expire, seconds, built.ui, total, built.rows, route)
            built.started.text = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.US).format(java.util.Date(dialog.startedWall))
            shown[key] = dialog
            drawRoute(dialog)
            drawRows(dialog, null)
            draw(dialog)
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
            startMotion(dialog)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * The panel alone, at a given moment of a transfer and never put on the screen — for the
     * screenshot previews, which is how the dialog gets looked at without the phone. [reports] are
     * the bytes done at one report after another, a second and a half apart.
     */
    internal fun preview(
        context: Context, title: String, name: String, total: Long, files: List<String>, sizes: List<Long>, route: String?, note: String,
        reports: List<Long>, fileBytes: List<Long>?, failed: Set<Int> = emptySet(), finished: Boolean = false,
    ): View {
        val built = build(context, "preview", title, name, {}, files, sizes)
        val dialog = Shown("preview", title, built.panel, built.params, Runnable { }, 60L, built.ui, total, built.rows, route(route))
        built.started.text = "08:23:35"
        built.ui.note.text = note
        dialog.failed = failed
        drawRoute(dialog)
        drawRows(dialog, fileBytes)
        val start = dialog.startedAt - reports.size * 1_500L
        reports.forEachIndexed { i, done -> report(dialog, start + i * 1_500L, done) }
        draw(dialog)
        dialog.ui.flows.forEach {
            it.moving = true
            it.phase = 0.35f
        }
        dialog.rows.getOrNull(dialog.active)?.bar?.let {
            it.moving = true
            it.phase = 0.6f
        }
        if (finished) finished(dialog)
        return built.panel
    }

    private fun build(
        context: Context, key: String, title: String, name: String, onCancel: (() -> Unit)?, files: List<String>, sizes: List<Long>,
    ): Built {
        val app = context.applicationContext
        val prefs = ThemeStore.state.value
        val accent = prefs.flashBorder
        val plain = prefs.flashText
        val density = context.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val dim = (plain and 0x00FFFFFF) or 0x99000000.toInt()
        val faint = TransferLook.alpha(accent, 0x70)
        val wrap = LinearLayout.LayoutParams.WRAP_CONTENT
        val match = LinearLayout.LayoutParams.MATCH_PARENT
        val boldMono = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)

        val nameView = TextView(context).apply {
            text = name
            setTextColor(plain)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            maxLines = 3
            ellipsize = TextUtils.TruncateAt.END
            // With several files the line would only repeat their number, which stands beside the ring.
            visibility = if (name.isEmpty() || files.size > 1) View.GONE else View.VISIBLE
        }
        // The percentage once more, beside the title: only while the ring is scrolled out of sight.
        val headPercent = TextView(context).apply {
            setTextColor(accent)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f)
            typeface = boldMono
            visibility = View.INVISIBLE
        }
        val ring = TransferRingView(context, accent)
        val amountView = TextView(context).apply {
            setTextColor(plain)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
            typeface = boldMono
            gravity = Gravity.CENTER
            maxLines = 1
        }
        val filesLine = TextView(context).apply {
            setTextColor(dim)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            gravity = Gravity.CENTER
            maxLines = 1
            visibility = if (files.size < 2) View.GONE else View.VISIBLE
        }
        val graph = TransferGraphView(context, accent)
        // No panel has height to spare, so the ring always stands at the left with the amount and the
        // speed graph beside it. A narrow panel (the folded screen) has the tiles under that row; a
        // wide one has them at the right of it. Decided when the dialog is built; one unfolded while
        // it is up keeps its arrangement and only grows wider.
        val narrow = widthFor(context) < dp(540)
        val hero = LinearLayout(context).apply {
            if (narrow) {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                amountView.gravity = Gravity.START
                amountView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                filesLine.gravity = Gravity.START
                addView(ring, LinearLayout.LayoutParams(dp(104), dp(104)))
                addView(
                    LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        addView(amountView, LinearLayout.LayoutParams(match, wrap))
                        addView(filesLine, LinearLayout.LayoutParams(match, wrap))
                        addView(graph, LinearLayout.LayoutParams(match, dp(38)).apply { topMargin = dp(6) })
                    },
                    LinearLayout.LayoutParams(0, wrap, 1f).apply { leftMargin = dp(12) },
                )
            } else {
                // The wide panel (白い熊, 2026-12-19): the ring at the left, the amount and the graph
                // beside it, the four tiles two by two at the right — added below, once they exist.
                // Stacked under a ring in the middle, all this left room for one single card.
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                amountView.gravity = Gravity.START
                filesLine.gravity = Gravity.START
                addView(ring, LinearLayout.LayoutParams(dp(108), dp(108)))
                addView(
                    LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        addView(amountView, LinearLayout.LayoutParams(match, wrap))
                        addView(filesLine, LinearLayout.LayoutParams(match, wrap))
                        addView(graph, LinearLayout.LayoutParams(match, dp(40)).apply { topMargin = dp(6) })
                    },
                    LinearLayout.LayoutParams(0, wrap, 1f).apply { leftMargin = dp(16) },
                )
            }
        }

        fun tile(icon: TransferIcon, caption: String): Pair<View, TextView> {
            val value = TextView(context).apply {
                text = "—"
                setTextColor(plain)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                typeface = boldMono
                maxLines = 1
            }
            val box = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(10), dp(8), dp(6), dp(8))
                background = GradientDrawable().apply {
                    setColor(Color.TRANSPARENT)
                    cornerRadius = dp(12).toFloat()
                    setStroke(maxOf(1, density.toInt()), faint)
                }
                addView(TransferIconView(context, icon, accent), LinearLayout.LayoutParams(dp(22), dp(22)))
                addView(
                    LinearLayout(context).apply {
                        orientation = LinearLayout.VERTICAL
                        addView(TextView(context).apply {
                            text = caption
                            setTextColor(dim)
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 11f)
                            maxLines = 1
                        })
                        addView(value)
                    },
                    LinearLayout.LayoutParams(0, wrap, 1f).apply { leftMargin = dp(8) },
                )
            }
            return box to value
        }
        val (speedTile, speedValue) = tile(TransferIcon.GAUGE, trc("transfer", "Speed"))
        val (leftTile, leftValue) = tile(TransferIcon.HOURGLASS, trc("transfer", "Left"))
        val (elapsedTile, elapsedValue) = tile(TransferIcon.STOPWATCH, trc("transfer", "Elapsed"))
        val (startedTile, startedValue) = tile(TransferIcon.CLOCK, trc("transfer", "Started"))
        val tiles = TransferTileGrid(context, dp(8), dp(540)).apply {
            addView(speedTile)
            addView(leftTile)
            addView(elapsedTile)
            addView(startedTile)
        }
        // Beside the ring the grid is narrower than its own limit for four across, so it stands two by two.
        if (!narrow) hero.addView(tiles, LinearLayout.LayoutParams(0, wrap, 1.45f).apply { leftMargin = dp(16) })

        // The route: where from, which way, where to. Without a route it is the plain note line.
        val note = TextView(context).apply {
            setTextColor(plain)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
        }
        val fromIcon = TransferIconView(context, TransferIcon.PHONE, accent)
        val wayIcon = TransferIconView(context, TransferIcon.WIFI, accent)
        val toIcon = TransferIconView(context, TransferIcon.PC, accent)
        val flows = listOf(TransferFlowView(context, accent), TransferFlowView(context, accent))
        val routeFrame = GradientDrawable().apply {
            setColor(Color.TRANSPARENT)
            cornerRadius = dp(100).toFloat()
            setStroke(maxOf(1, density.toInt()), faint)
        }
        val routeBox = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(fromIcon, LinearLayout.LayoutParams(dp(if (narrow) 24 else 28), dp(if (narrow) 24 else 28)))
            addView(flows[0], LinearLayout.LayoutParams(0, dp(12), 1f).apply { leftMargin = dp(6); rightMargin = dp(6) })
            addView(wayIcon, LinearLayout.LayoutParams(dp(20), dp(20)).apply { rightMargin = dp(6) })
            addView(note, LinearLayout.LayoutParams(wrap, wrap))
            addView(flows[1], LinearLayout.LayoutParams(0, dp(12), 1f).apply { leftMargin = dp(6); rightMargin = dp(6) })
            addView(toIcon, LinearLayout.LayoutParams(dp(if (narrow) 24 else 28), dp(if (narrow) 24 else 28)))
        }

        // The cards: only for more than one file — a single file is the overall figures themselves.
        val rows = if (files.size < 2) emptyList() else files.mapIndexed { i, file ->
            val frame = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                cornerRadius = dp(14).toFloat()
            }
            val sheet = TransferFileIconView(context, file, dim)
            // The whole name: this is the place where a file is told from its neighbour.
            val label = TextView(context).apply {
                text = file
                setTextColor(dim)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                // One line, cut in the middle: the beginning and the extension say which file it is,
                // and a card of one line leaves room for more of them (白い熊, 2026-12-19).
                isSingleLine = true
                ellipsize = TextUtils.TruncateAt.MIDDLE
            }
            val amountOfFile = TextView(context).apply {
                setTextColor(dim)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                typeface = Typeface.MONOSPACE
            }
            // Kept in the layout while it is not shown, so that a card is as high in every state.
            val own = TransferBarView(context, accent).apply { visibility = View.INVISIBLE }
            val badge = TransferIconView(context, TransferIcon.WAIT, TransferLook.WAITING)
            val small = TransferRingView(context, accent, withFigure = false).apply { visibility = View.GONE }
            val texts = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(label)
                addView(amountOfFile, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(2) })
                addView(own, LinearLayout.LayoutParams(match, dp(6)).apply { topMargin = dp(5) })
            }
            val box = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(9), dp(12), dp(8))
                background = frame
                addView(sheet, LinearLayout.LayoutParams(dp(30), dp(36)))
                addView(texts, LinearLayout.LayoutParams(0, wrap, 1f).apply { leftMargin = dp(12) })
                addView(
                    FrameLayout(context).apply {
                        addView(badge, FrameLayout.LayoutParams(dp(26), dp(26)))
                        addView(small, FrameLayout.LayoutParams(dp(26), dp(26)))
                    },
                    LinearLayout.LayoutParams(dp(26), dp(26)).apply { leftMargin = dp(10) },
                )
            }
            Row(box, frame, sheet, label, amountOfFile, own, badge, small, sizes.getOrElse(i) { 0L })
        }
        val cards = if (rows.isEmpty()) null else LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            rows.forEachIndexed { i, row -> addView(row.view, LinearLayout.LayoutParams(match, wrap).apply { if (i > 0) topMargin = dp(8) }) }
        }
        // The ring, the figures and the route stand still and only the files scroll under them
        // (白い熊, 2026-12-19: with seven files the card in flight scrolled the whole information
        // away). Only where the screen is too low for that — the folded one turned on its side —
        // does everything between the title and the pills scroll as one; see the panel's arrange().
        val info = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(hero, LinearLayout.LayoutParams(match, wrap))
            if (narrow) addView(tiles, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(10) })
            addView(routeBox, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(10) })
        }
        val scrolled = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            if (cards != null) addView(cards, LinearLayout.LayoutParams(match, wrap))
        }
        val body = ScrollView(context).apply {
            isScrollbarFadingEnabled = false
            isVerticalFadingEdgeEnabled = true
            setFadingEdgeLength(dp(16))
            addView(scrolled)
            setOnScrollChangeListener { _, _, scrollY, _, _ ->
                val gone = info.parent === scrolled && scrollY > hero.top + ring.bottom - dp(24)
                headPercent.visibility = if (gone) View.VISIBLE else View.INVISIBLE
            }
        }
        val params = WindowManager.LayoutParams(
            widthFor(context),
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT,
        ).apply { gravity = Gravity.CENTER }

        // A pill that stops or deletes lends its colour to the frame and the label; never a fill.
        fun pill(label: String, main: Boolean, color: Int = accent, onClick: (TextView) -> Unit) = TextView(context).apply {
            text = label
            setTextColor(color)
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
                setStroke(if (main) dp(3) else maxOf(1, (1.25f * density).toInt()), color)
            }
            setOnClickListener { onClick(this) }
        }

        // The panel follows a turned or unfolded screen: its width is the screen's, not a constant,
        // and it is never higher than the screen less a margin — what does not fit scrolls.
        val panel = object : LinearLayout(context) {
            override fun onConfigurationChanged(newConfig: Configuration?) {
                super.onConfigurationChanged(newConfig)
                val w = widthFor(context)
                if (w != params.width) {
                    params.width = w
                    if (isAttachedToWindow) runCatching { wm.updateViewLayout(this, params) }
                }
                arrange()
            }

            /**
             * Puts the information above the list, standing still, when the screen has the height
             * for it and for two cards under it; into the scrolling body otherwise.
             */
            fun arrange() {
                if (body.parent !== this) return // the finished panel no longer holds them
                val width = MeasureSpec.makeMeasureSpec(maxOf(widthFor(context) - dp(40), 0), MeasureSpec.EXACTLY)
                info.measure(width, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
                val free = resources.displayMetrics.heightPixels - dp(120) - dp(210) - info.measuredHeight
                val still = free >= if (cards == null) 0 else dp(170)
                val home: LinearLayout = if (still) this else scrolled
                if (info.parent !== home) {
                    (info.parent as? ViewGroup)?.removeView(info)
                    if (still) addView(info, indexOfChild(body), LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(8) })
                    else scrolled.addView(info, 0, LinearLayout.LayoutParams(match, wrap))
                    (cards?.layoutParams as? LinearLayout.LayoutParams)?.topMargin = if (still) 0 else dp(12)
                    (body.layoutParams as? LinearLayout.LayoutParams)?.topMargin = if (!still) dp(8) else if (cards == null) 0 else dp(12)
                    headPercent.visibility = View.INVISIBLE
                    body.scrollTo(0, 0)
                }
                info.requestLayout()
            }

            override fun onMeasure(widthSpec: Int, heightSpec: Int) {
                val cap = resources.displayMetrics.heightPixels - dp(120)
                val given = MeasureSpec.getSize(heightSpec)
                val most = if (MeasureSpec.getMode(heightSpec) == MeasureSpec.UNSPECIFIED) cap else minOf(cap, given)
                super.onMeasure(widthSpec, MeasureSpec.makeMeasureSpec(maxOf(most, dp(200)), MeasureSpec.AT_MOST))
            }
        }.apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(18), dp(20), dp(16))
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = dp(22).toFloat()
                setStroke(dp(2), accent)
            }
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(
                    TextView(context).apply {
                        text = title
                        setTextColor(accent)
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
                        typeface = Typeface.DEFAULT_BOLD
                    },
                    LinearLayout.LayoutParams(0, wrap, 1f),
                )
                addView(headPercent, LinearLayout.LayoutParams(wrap, wrap).apply { leftMargin = dp(12) })
            })
            addView(nameView, LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(4) })
            // The weight lets the body give way when the panel has reached its greatest height; while
            // everything fits, it is as high as its content and the panel ends under it.
            addView(body, LinearLayout.LayoutParams(match, wrap, 1f).apply { topMargin = dp(8) })
            arrange()
            // Going on is what one wants of a running transfer, so this is the main action.
            val goOn = pill(tr("Continue in the background"), main = true) { toBackground(app, key) }
            // Cancel stops the transfer and takes the half-written file away, so it is red — the
            // theme's role for what deletes (白い熊, 2026-12-30).
            val cancel = if (onCancel == null) null else pill(tr("Cancel"), main = false, color = UiRoles.argb(UiRole.DELETE, prefs)) { button ->
                button.isEnabled = false
                button.alpha = 0.5f
                button.text = tr("Cancelling…")
                onCancel()
            }
            addView(
                // One row where both pills fit at their natural width: Cancel on the left, the main one
                // on the right. Where they do not fit (the folded screen), they stack at full width in
                // the same order, Cancel on top — the pill under the thumb is then the harmless one
                // (白い熊, 2026-12-30). Decided on every measure, so it follows an unfolded or turned
                // screen and the change of label to "Cancelling…".
                object : LinearLayout(context) {
                    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
                        if (cancel != null && MeasureSpec.getMode(widthSpec) != MeasureSpec.UNSPECIFIED) {
                            val free = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                            goOn.measure(free, free)
                            cancel.measure(free, free)
                            val room = MeasureSpec.getSize(widthSpec) - paddingLeft - paddingRight
                            val row = cancel.measuredWidth + dp(12) + goOn.measuredWidth <= room
                            val across = if (row) LayoutParams.WRAP_CONTENT else LayoutParams.MATCH_PARENT
                            // The params are changed in place: super.onMeasure reads them right below.
                            (cancel.layoutParams as LayoutParams).width = across
                            (goOn.layoutParams as LayoutParams).apply {
                                width = across
                                // leftMargin, never marginStart: a start margin is resolved into the
                                // left one only on a layout request, so one changed here in place stays
                                // behind (the stacked pill then stood 12 dp in and was cut off on the
                                // right).
                                leftMargin = if (row) dp(12) else 0
                                topMargin = if (row) 0 else dp(10)
                            }
                            val wanted = if (row) HORIZONTAL else VERTICAL
                            if (orientation != wanted) orientation = wanted
                        }
                        super.onMeasure(widthSpec, heightSpec)
                    }
                }.apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                    if (cancel != null) addView(cancel, LinearLayout.LayoutParams(wrap, wrap))
                    addView(goOn, LinearLayout.LayoutParams(wrap, wrap).apply { if (cancel != null) leftMargin = dp(12) })
                },
                LinearLayout.LayoutParams(match, wrap).apply { topMargin = dp(14) },
            )
        }
        val ui = Ui(
            nameView, headPercent, ring, amountView, filesLine, graph, speedValue, leftValue, elapsedValue,
            routeBox, routeFrame, fromIcon, wayIcon, toIcon, flows, note, body, cards,
        )
        return Built(panel, params, ui, rows, startedValue)
    }

    /** Main thread. False when no dialog is up under [key]. A null argument leaves that part alone. */
    fun update(
        key: String, done: Long?, total: Long?, name: String?, note: String?, fileBytes: List<Long>? = null,
        route: String? = null, failed: List<Long>? = null,
    ): Boolean {
        val dialog = shown[key] ?: return false
        if (failed != null) dialog.failed = failed.withIndex().filter { it.value != 0L }.map { it.index }.toSet()
        if (fileBytes != null || failed != null) drawRows(dialog, fileBytes ?: dialog.fileBytes)
        if (total != null && total > 0) dialog.total = total
        if (name != null) {
            dialog.ui.name.text = name
            dialog.ui.name.visibility = if (dialog.rows.size > 1) View.GONE else View.VISIBLE
        }
        if (route != null) dialog.route = route(route)
        if (note != null) dialog.ui.note.text = note
        if (note != null || route != null) drawRoute(dialog)
        if (done != null) report(dialog, SystemClock.elapsedRealtime(), done)
        draw(dialog)
        handler.removeCallbacks(dialog.expire)
        handler.postDelayed(dialog.expire, dialog.seconds * 1000L)
        if (!dialog.attached) notify(dialog.view.context.applicationContext, dialog)
        return true
    }

    /** One report of the bytes done, taken at [now]: the samples the speed is worked out from, and the graph. */
    private fun report(dialog: Shown, now: Long, done: Long) {
        // A count that went DOWN is a new file or a restart: the old samples say nothing about it.
        if (done < dialog.done) {
            dialog.samples.clear()
            dialog.firstSample = null
            dialog.ui.graph.clear()
        }
        if (done > dialog.done) dialog.movedAt = now
        dialog.done = done
        if (dialog.firstSample == null) dialog.firstSample = now to done
        dialog.samples.addLast(now to done)
        while (dialog.samples.size > 2 && now - dialog.samples.first().first > SPEED_WINDOW_MS) dialog.samples.removeFirst()
        speed(dialog)?.let { pace ->
            val mean = average(dialog)
            dialog.ui.graph.push(pace.toFloat(), mean?.toFloat(), mean?.let { tr("average %1\$s/s", amount(it.toLong())) }.orEmpty())
        }
    }

    private fun draw(dialog: Shown) {
        val ui = dialog.ui
        val total = dialog.total
        val done = if (total > 0) dialog.done.coerceAtMost(total) else dialog.done
        val measured = dialog.samples.isNotEmpty()
        val known = measured && total > 0
        // Nothing measured yet → a short arc goes round; the first report makes it a measure.
        ui.ring.fraction = if (known) done.toFloat() / total else -1f
        ui.headPercent.text = if (known) "${done * 100L / total} %" else ""
        ui.amount.text = when {
            known -> amountOf(done, total)
            total > 0 -> amount(total)
            measured -> amount(done)
            else -> ""
        }
        if (dialog.rows.isNotEmpty()) ui.filesLine.text = tr("%1\$d of %2\$d files done", dialog.filesDone, dialog.rows.size)
        val pace = speed(dialog)?.takeIf { it >= 0 }
        ui.speed.text = if (pace == null) "—" else amount(pace.toLong()) + "/s"
        ui.left.text = if (pace != null && total > 0 && pace > 1.0 && done < total) clock(((total - done) / pace).toLong()) else "—"
        ui.elapsed.text = clock((SystemClock.elapsedRealtime() - dialog.startedAt) / 1000L)
    }

    /**
     * The route strip. With a route: the two ends as icons, dashes between them, and in the middle the
     * way with the note as its name. Without one the note is a plain line, and with neither there is
     * nothing.
     */
    private fun drawRoute(dialog: Shown) {
        val ui = dialog.ui
        val route = dialog.route
        val words = ui.note.text.isNotEmpty()
        val density = ui.routeBox.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        ui.routeBox.visibility = if (route == null && !words) View.GONE else View.VISIBLE
        ui.routeBox.background = if (route == null) null else ui.routeFrame
        if (route == null) ui.routeBox.setPadding(0, 0, 0, 0) else ui.routeBox.setPadding(dp(16), dp(7), dp(16), dp(7))
        fun put(view: TransferIconView, icon: TransferIcon?) {
            view.visibility = if (route == null || icon == null) View.GONE else View.VISIBLE
            if (icon != null) view.icon = icon
        }
        put(ui.from, route?.from)
        put(ui.way, route?.way)
        put(ui.to, route?.to)
        ui.flows.forEach { it.visibility = if (route == null) View.GONE else View.VISIBLE }
        ui.note.visibility = if (words) View.VISIBLE else View.GONE
    }

    /**
     * Under the figures, what a glance at the bar does not tell: how many files are through, the time
     * gone, the speed over the whole transfer, and when it began. For the notification; the window
     * shows the same in its tiles.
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
     * The files' own cards. A file is done when all of it has arrived, in flight when part of it has,
     * failed when the task said so, and waiting otherwise; with no numbers yet ([bytes] null) every
     * one waits. Each state has its colour AND its own mark and frame, so that none is told by hue
     * alone: done a green tick, in flight a thick frame with a filling ring, failed a red warning
     * triangle, waiting a dim dashed clock.
     */
    private fun drawRows(dialog: Shown, bytes: List<Long>?) {
        if (dialog.rows.isEmpty()) return
        if (bytes != null) dialog.fileBytes = bytes
        val accent = ThemeStore.state.value.flashBorder
        val plain = ThemeStore.state.value.flashText
        val dim = (plain and 0x00FFFFFF) or 0x99000000.toInt()
        val density = dialog.view.resources.displayMetrics.density
        var active = -1
        var through = 0
        dialog.rows.forEachIndexed { i, row ->
            val got = bytes?.getOrNull(i) ?: 0L
            val state = when {
                i in dialog.failed -> FAILED
                row.size > 0 && got >= row.size -> DONE
                got > 0 -> FLYING
                else -> WAITING
            }
            if (state == DONE) through++
            if (state == FLYING && active < 0) active = i
            row.amount.text = when {
                state == FAILED -> (if (row.size > 0) amount(row.size) + " · " else "") + trc("transfer", "Failed")
                state == FLYING && row.size > 0 -> amountOf(got, row.size) + " · ${got * 100L / row.size} %"
                state == DONE -> amount(row.size) + " · " + tr("Done")
                row.size > 0 -> amount(row.size) + " · " + tr("Waiting")
                got > 0 -> amount(got)
                else -> tr("Waiting")
            }
            val share = if (row.size > 0) got.coerceAtMost(row.size).toFloat() / row.size else 0f
            row.bar.fraction = share
            row.ring.fraction = share
            if (state == row.state) return@forEachIndexed
            row.state = state
            val mark = when (state) {
                DONE -> TransferLook.DONE
                FAILED -> TransferLook.FAILED
                FLYING -> accent
                else -> TransferLook.WAITING
            }
            row.frame.setStroke(
                if (state == FLYING) (2.5f * density).toInt() else maxOf(1, (1.25f * density).toInt()),
                if (state == WAITING) TransferLook.alpha(accent, 0x4A) else mark,
            )
            row.icon.color = mark
            row.name.setTextColor(
                when (state) {
                    FLYING -> accent
                    DONE -> plain
                    FAILED -> TransferLook.FAILED
                    else -> dim
                },
            )
            row.name.typeface = if (state == FLYING) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            row.amount.setTextColor(if (state == FLYING) plain else mark)
            row.bar.visibility = if (state == FLYING) View.VISIBLE else View.INVISIBLE
            if (state != FLYING) row.bar.moving = false
            row.ring.visibility = if (state == FLYING) View.VISIBLE else View.GONE
            row.badge.visibility = if (state == FLYING) View.GONE else View.VISIBLE
            row.badge.color = mark
            row.badge.icon = when (state) {
                DONE -> TransferIcon.CHECK
                FAILED -> TransferIcon.FAIL
                else -> TransferIcon.WAIT
            }
        }
        dialog.filesDone = through
        // The card to keep in sight is the first one not through yet — in flight, or next in line:
        // small files are through between two reports and are never seen in flight. Where only the
        // files scroll, that card goes to the top of the list, so that the finished ones leave
        // upwards and the ones to come show under it (白い熊, 2026-12-19). Where the whole body
        // scrolls, it is brought into view by the least scrolling that shows it whole, so that the
        // ring stays in sight for as long as the screen allows.
        val focus = dialog.rows.indices.firstOrNull { dialog.rows[it].state == FLYING }
            ?: dialog.rows.indices.firstOrNull { dialog.rows[it].state == WAITING } ?: -1
        if (focus >= 0 && focus != dialog.active) {
            dialog.active = focus
            val view = dialog.rows[focus].view
            val body = dialog.ui.body
            val cards = dialog.ui.cards
            if (cards != null) body.post {
                val alone = (cards.parent as? ViewGroup)?.childCount == 1
                val top = cards.top + view.top
                val bottom = cards.top + view.bottom + (8 * density).toInt()
                if (alone) body.smoothScrollTo(0, top)
                else if (bottom > body.scrollY + body.height) body.smoothScrollTo(0, bottom - body.height)
                else if (top < body.scrollY) body.smoothScrollTo(0, top)
            }
        }
    }

    /**
     * Starts what moves by itself. At most some thirty frames a second, and only small views are
     * redrawn; the dots and the sheen stand still when no bytes have come for [MOVING_MS], so that a
     * stalled transfer looks stalled.
     */
    private fun startMotion(dialog: Shown) {
        if (dialog.motion != null) return
        dialog.motion = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1_600L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            var last = 0L
            addUpdateListener { animator ->
                val now = SystemClock.uptimeMillis()
                if (now - last < 33L) return@addUpdateListener
                last = now
                val phase = animator.animatedValue as Float
                val moving = SystemClock.elapsedRealtime() - dialog.movedAt < MOVING_MS
                dialog.ui.ring.phase = phase
                dialog.ui.flows.forEach {
                    it.moving = moving
                    it.phase = phase
                }
                dialog.rows.getOrNull(dialog.active)?.let { row ->
                    row.bar.moving = moving && row.state == FLYING
                    row.bar.phase = phase
                }
            }
            start()
        }
    }

    private fun stopMotion(dialog: Shown) {
        dialog.motion?.cancel()
        dialog.motion = null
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
        stopMotion(dialog)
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
        dialog.params.width = widthFor(app)
        val added = runCatching { wm.addView(dialog.view, dialog.params) }.isSuccess
        if (!added) return
        dialog.attached = true
        draw(dialog)
        startMotion(dialog)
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
            .setContentTitle(dialog.title.ifEmpty { dialog.ui.name.text.toString() })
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

    /** Turns the panel into its finished state: a full ring around a tick, and how much went in what time. */
    private fun finished(dialog: Shown) {
        val panel = dialog.view
        val shownContext = panel.context
        val density = shownContext.resources.displayMetrics.density
        fun dp(value: Int) = (value * density).toInt()
        val prefs = ThemeStore.state.value
        val wrap = LinearLayout.LayoutParams.WRAP_CONTENT
        val failures = dialog.failed.size
        // Two short lines, not one long one: beside the ring there is little width on the folded screen.
        val count = if (dialog.rows.isNotEmpty()) tr("%1\$d files", dialog.filesDone) + "\n" else ""
        val parts = ArrayList<String>()
        parts += amount(if (dialog.total > 0) dialog.done.coerceAtMost(dialog.total) else dialog.done)
        parts += clock((SystemClock.elapsedRealtime() - dialog.startedAt) / 1000L)
        panel.removeAllViews()
        panel.orientation = LinearLayout.HORIZONTAL
        panel.gravity = Gravity.CENTER
        panel.addView(
            TransferRingView(shownContext, prefs.flashBorder).apply { doneColor = TransferLook.DONE },
            LinearLayout.LayoutParams(dp(96), dp(96)),
        )
        panel.addView(
            LinearLayout(shownContext).apply {
                orientation = LinearLayout.VERTICAL
                addView(TextView(shownContext).apply {
                    text = tr("Transfer complete")
                    setTextColor(TransferLook.DONE)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f)
                    typeface = Typeface.DEFAULT_BOLD
                })
                addView(TextView(shownContext).apply {
                    text = count + parts.joinToString(" · ")
                    setTextColor(prefs.flashText)
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                    typeface = Typeface.MONOSPACE
                }, LinearLayout.LayoutParams(wrap, wrap).apply { topMargin = dp(4) })
                if (failures > 0) addView(
                    LinearLayout(shownContext).apply {
                        orientation = LinearLayout.HORIZONTAL
                        gravity = Gravity.CENTER_VERTICAL
                        addView(TransferIconView(shownContext, TransferIcon.FAIL, TransferLook.FAILED), LinearLayout.LayoutParams(dp(18), dp(18)))
                        addView(TextView(shownContext).apply {
                            text = tr("%1\$d failed", failures)
                            setTextColor(TransferLook.FAILED)
                            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
                        }, LinearLayout.LayoutParams(wrap, wrap).apply { leftMargin = dp(6) })
                    },
                    LinearLayout.LayoutParams(wrap, wrap).apply { topMargin = dp(4) },
                )
            },
            LinearLayout.LayoutParams(wrap, wrap).apply { leftMargin = dp(20) },
        )
    }

    /** All of it has arrived — or every file is through or has failed, and at least one is through. */
    private fun complete(dialog: Shown): Boolean {
        if (dialog.total > 0 && dialog.done >= dialog.total) return true
        return dialog.rows.isNotEmpty() && dialog.rows.all { it.state == DONE || it.state == FAILED } && dialog.rows.any { it.state == DONE }
    }

    /**
     * Main thread. The end of a transfer, as the task's Hide asks for it: one that has gone through
     * shows its finished state for a moment — a full green ring around a tick, how much went in what
     * time — and goes then, or at a tap. Anything else (cancelled, failed, in the background) goes at
     * once, as with [hide]; what went wrong is the task's to say.
     */
    fun finish(context: Context, key: String?) {
        val keys = if (key == null) shown.keys.toList() else listOf(key)
        keys.forEach { k ->
            val dialog = shown[k]
            if (dialog == null || !dialog.attached || !complete(dialog)) {
                hide(context, k)
                return@forEach
            }
            shown.remove(k)
            handler.removeCallbacks(dialog.expire)
            dialog.tick?.let { handler.removeCallbacks(it) }
            stopMotion(dialog)
            val panel = dialog.view
            finished(dialog)
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
            val leave = object : Runnable {
                override fun run() {
                    if (leaving[k] === this) leaving.remove(k)
                    handler.removeCallbacks(this)
                    runCatching { wm.removeViewImmediate(panel) }
                }
            }
            leaving[k] = leave
            panel.setOnClickListener { leave.run() }
            handler.postDelayed(leave, FINISH_MS)
        }
    }

    /** Main thread. [key] null takes every transfer dialog down — window or notification — at once. */
    fun hide(context: Context, key: String?) {
        val keys = if (key == null) (shown.keys + leaving.keys).toList() else listOf(key)
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        keys.forEach { k ->
            leaving[k]?.run()
            val dialog = shown.remove(k) ?: return@forEach
            handler.removeCallbacks(dialog.expire)
            dialog.tick?.let { handler.removeCallbacks(it) }
            stopMotion(dialog)
            if (dialog.attached) runCatching { wm.removeViewImmediate(dialog.view) }
            else cancelNotification(context.applicationContext, k)
        }
    }
}
