package com.sysadmindoc.ruledeck.standby

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.view.View
import java.io.File
import kotlin.math.max
import kotlin.math.min

/**
 * The picture of 常時表示: the kanji time, the date and the battery in the look of the desktop clock,
 * and — while a notification is unread — its sender and text under the clock with a frame in the
 * app's colour around the screen.
 *
 * Drawn on a plain Canvas, with no animation and no redraw of its own: the layer tells it what to
 * show ([texts], [place], [strength], [notice], [frameOn], [blank]) and invalidates it, once a minute
 * while nothing happens, so that the panel has nothing to do in between.
 *
 * Since 2026-12-25 the picture is laid out by [StandbyShift.scatter] ([StandbyConfig.SHIFT_PARTS]):
 * the time, the date, the battery, the brightness control and the notification are five parts that
 * each take a new place, order and size at every move, anywhere on the screen, traced instead of
 * filled — so that no pixel stays lit for long. [renderParts] draws that.
 *
 * The older ways ([StandbyConfig.SHIFT_BLOCK], [StandbyConfig.SHIFT_GROUPS], [StandbyConfig.SHIFT_OFF])
 * keep the three fixed layouts, chosen by the shape of the view:
 *  - folded (narrow): date above, time in the middle, battery below — “framed”;
 *  - half unfolded (about square): the same, the date and the battery narrower;
 *  - fully unfolded or lying on its side (wide): date at the left, time in the middle, battery at the
 *    right, as on the desktop.
 * The first two stack the groups from top to bottom, the third from left to right; apart from that
 * axis the arithmetic is one and the same ([StandbyShift.Place]).
 */
class StandbyClockView(context: Context) : View(context) {

    /** One unread notification, as 通知明滅 keeps it. */
    data class Notice(val packageName: String, val color: Int, val title: String, val body: String)

    /** One line as it was drawn, for the wear record: its ink box on the screen. */
    class Drawn(val text: String, val font: Char, val left: Int, val top: Int, val width: Int, val height: Int)

    var config: StandbyConfig = StandbyConfig()
    var texts: StandbyKanji.Texts = StandbyKanji.Texts("", "", "", "", "", "", "")
    var place: StandbyShift.Place = StandbyShift.STILL

    /** The number of the move, for [StandbyConfig.SHIFT_PARTS]: the same number gives the same picture. */
    var move: Long = 0L

    /** The wear map in place of the clock (“Wear map” in the settings form): read when first drawn. */
    var mapWanted: Boolean = false
    private var map: StandbyDose? = null

    /** How strongly the yellow is drawn, 0..1. */
    var strength: Float = 1f
    var notice: Notice? = null
    var frameOn: Boolean = false

    /** Dark: nothing is drawn at all. */
    var blank: Boolean = false

    /** On the charger: 充電中 stands under the battery, in the clock's yellow (白い熊, 2026-12-24). */
    var charging: Boolean = false

    /** The backlight in force, in percent — shown in the small box between 暗 and 明; 0 = not shown. */
    var level: Float = 0f

    /** Where a tap counts as 暗 and as 明: more than the drawn box, so that a small box is easy to hit. */
    private val darkerZone = RectF()
    private val brighterZone = RectF()

    /** −1 for a tap on 暗, +1 for one on 明, 0 for anywhere else. */
    fun levelTap(x: Float, y: Float): Int = when {
        blank -> 0
        darkerZone.contains(x, y) -> -1
        brighterZone.contains(x, y) -> 1
        else -> 0
    }

    /** What the last pass drew. */
    var drawn: List<Drawn> = emptyList()
        private set

    private val brush: Typeface = brushOverride ?: brushTypeface(context)
    private val serif: Typeface = Typeface.SERIF
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)
    private val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val bounds = Rect()
    private val fits = HashMap<String, Fit>()

    /** The height of the screen being drawn: the view's own, or a preview's. */
    private var screenHeight = 0f

    private class Fit(val size: Float, val left: Int, val top: Int, val width: Int, val height: Int)

    /**
     * One line of a group: its text, its font, the width it is fitted to, the gap below it, its
     * greatest height, and the width of its traced line (0 = from its own size).
     */
    private class Row(
        val text: String, val face: Typeface, val width: Float, val gap: Float, val most: Float = 0f, val stroke: Float = 0f,
    )

    private class Line(val text: String, val face: Typeface, val fit: Fit, val top: Float, val stroke: Float = 0f)

    /** A part of the picture, measured: how large it is and how it is drawn with its top left corner at (x, y). */
    private class Piece(
        val width: Float, val height: Float, val draw: (Canvas, MutableList<Drawn>, Float, Float) -> Unit,
    )

    private class Group(val width: Float, val height: Float, val lines: List<Line>)

    override fun onDraw(canvas: Canvas) {
        canvas.drawColor(Color.BLACK)
        render(canvas, width.toFloat(), height.toFloat())
    }

    /**
     * The picture for a screen of [w] × [h] px, drawn from the canvas's origin. The view draws itself
     * with it; the settings form's preview draws the three fold states with it, scaled down.
     */
    fun render(canvas: Canvas, w: Float, h: Float) {
        val record = ArrayList<Drawn>()
        drawn = record
        darkerZone.setEmpty()
        brighterZone.setEmpty()
        if (blank || w <= 0f || h <= 0f) return
        screenHeight = h
        if (mapWanted) {
            drawMap(canvas, map ?: StandbyDose.open(context, w.toInt(), h.toInt()).also { map = it }, w, h)
            return
        }
        if (config.shift == StandbyConfig.SHIFT_PARTS) {
            renderParts(canvas, record, w, h)
            return
        }
        val unit = min(w, h) / 1008f
        val margin = 50f * unit
        val current = notice
        // The small box of 暗 and 明 has a strip of its own at the bottom.
        // The box has one size on every screen of the phone: the folded cover's.
        val boxUnit = min(unit, max(h / 2232f, 0.6f))
        val strip = if (config.levelBox) max(0.105f * h, 235f * boxUnit) else 0f
        // With a notification at full size the clock keeps the upper three fifths; a smaller box
        // (白い熊, 2026-12-25: half, settable) gives the room it leaves back to the clock.
        val size = config.noticeSize.coerceIn(20, 100) / 100f
        val noticeRoom = max(h * 0.40f - margin - strip, 0f) * size
        val clockHeight = if (current == null) h - strip else h - strip - margin - noticeRoom
        drawClock(canvas, record, w, clockHeight, margin, 80f * unit)
        if (current != null) {
            val shift = (place.cross[0] - 0.5f) * margin
            // Narrower with the size as well, but never narrower than the folded screen is wide:
            // there the text needs the whole width to stay readable.
            val noticeWidth = max((w - 2 * margin) * size, min(w - 2 * margin, 0.40f * h))
            drawNotice(canvas, record, current, (w - noticeWidth) / 2f + shift, clockHeight, noticeWidth, noticeRoom, unit * size)
            if (frameOn && config.frame > 0) drawFrame(canvas, current.color, w, h)
        }
        if (config.levelBox) drawLevel(canvas, record, w, h, boxUnit, margin, strip)
    }

    // ---- every part on its own ---------------------------------------------------------------------

    /**
     * The picture of [StandbyConfig.SHIFT_PARTS]: each part is measured at its full size, handed to
     * [StandbyShift.scatter] with the number of the move, measured again at the scale it was given
     * and drawn where it was put — right up to the edges, clear of the rounded corners only.
     */
    private fun renderParts(canvas: Canvas, record: MutableList<Drawn>, w: Float, h: Float) {
        val columnWidth = w / StandbyShift.columns(w, h)
        val unit = min(columnWidth, h) / 1008f
        val current = notice
        val wanted = buildList {
            add(StandbyShift.TIME)
            if (config.showDate) add(StandbyShift.DATE)
            if (config.showBattery) add(StandbyShift.BATTERY)
            if (config.levelBox) add(StandbyShift.LEVEL)
            if (current != null) add(StandbyShift.NOTICE)
        }
        fun measure(id: Int, scale: Float): Piece = when (id) {
            // The brightness control has one size on every screen of the phone: the folded cover's.
            StandbyShift.LEVEL -> levelPiece(columnWidth, min(unit, max(h / 2232f, 0.6f)))
            StandbyShift.NOTICE -> noticePiece(current!!, columnWidth, scale, unit)
            else -> part(id, columnWidth, scale).let { group -> Piece(group.width, group.height) { c, r, x, y -> drawGroup(c, r, group, x, y) } }
        }
        val parts = wanted.map { id ->
            val piece = measure(id, 1f)
            // The time may shrink a little further than the rest: at its full width it could not
            // move sideways at all, and the upright of 時 drew a line down the night's map.
            val breathe = when (id) { StandbyShift.TIME -> 0.30f; StandbyShift.LEVEL -> 0f; else -> 0.25f }
            StandbyShift.Part(id, piece.width, piece.height, breathe)
        }
        val radius = cornerRadius(w, h, unit)
        for (spot in StandbyShift.scatter(move, w, h, parts, 40f * unit)) {
            val piece = measure(spot.id, spot.scale)
            val y = spot.y.coerceIn(0f, max(h - piece.height, 0f))
            piece.draw(canvas, record, StandbyShift.clearOfCorners(spot.x, y, piece.width, piece.height, w, h, radius), y)
        }
        if (current != null && frameOn && config.frame > 0) drawFrame(canvas, current.color, w, h)
    }

    /** The radius of the panel's rounded corners: what the system says for our own window, else a tenth of the width. */
    private fun cornerRadius(w: Float, h: Float, unit: Float): Float {
        if (w.toInt() == width && h.toInt() == height && android.os.Build.VERSION.SDK_INT >= 31) {
            val told = runCatching {
                rootWindowInsets?.getRoundedCorner(android.view.RoundedCorner.POSITION_TOP_LEFT)?.radius
            }.getOrNull()
            if (told != null && told > 0) return told.toFloat()
        }
        return 100f * unit
    }

    /** The time, the date or the battery for a column of [w] px, at [scale] of its largest size. */
    private fun part(which: Int, w: Float, scale: Float): Group = when (which) {
        StandbyShift.TIME -> {
            val tw = w * config.timeWidth / 100f * scale
            val hour = fit(texts.hour, brush, tw, 0f)
            // The minutes as wide as the hour and in the hour's line (白い熊, 2026-12-25: “Make the
            // minutes bigger — they have room. Also give them a thicker outline.”).
            group(tw, listOf(
                Row(texts.hour, brush, tw, tw * 0.067f),
                Row(texts.minute, brush, tw, 0f, most = hour.height * 0.80f, stroke = max(2f, hour.size * 0.018f)),
            ))
        }
        StandbyShift.DATE -> {
            val dw = w * config.timeWidth / 100f * scale
            group(dw, listOf(
                Row(texts.era, brush, dw * 0.50f, dw * 0.062f),
                Row(texts.month + texts.day, serif, dw, dw * 0.062f),
                Row(texts.weekday, brush, dw * 0.45f, 0f),
            ))
        }
        else -> {
            val bw = w * 0.34f * config.timeWidth / 80f * scale
            // The one character 全 of a full battery would be as wide as the whole group: held down.
            val most = if (texts.battery.length == 1) w * 0.20f * scale else 0f
            if (charging) {
                val percent = fit(texts.battery, brush, bw, most)
                group(bw, listOf(
                    Row(texts.battery, brush, bw, percent.height * 0.34f, most = most),
                    Row(CHARGING, brush, bw * 0.78f, 0f, most = percent.height.toFloat()),
                ))
            } else {
                group(bw, listOf(Row(texts.battery, brush, bw, 0f, most = most)))
            }
        }
    }

    /**
     * 暗, the level now, 明 as one part. Traced, the level is half as large again as it was filled in
     * 1.6.0+007, so that its strokes stay apart; 暗 and 明 keep that build's size and stay filled —
     * in the thin serif they are lines already (白い熊, 2026-12-25).
     */
    private fun levelPiece(w: Float, unit: Float): Piece {
        val traced = config.style == StandbyConfig.STYLE_OUTLINE
        val small = fit(LEVEL_WIDEST, brush, 908f * unit / 3f * 0.84f, 99f * unit)
        val reference = if (traced) fit(LEVEL_WIDEST, brush, small.width * 1.5f, small.height * 1.5f) else small
        val glyph = reference.height.toFloat()
        val darker = fit("暗", serif, 10_000f, small.height.toFloat())
        val brighter = fit("明", serif, 10_000f, small.height.toFloat())
        val pad = glyph * if (traced) 0.45f else 0.63f
        val cell = max(darker.width, brighter.width) + 2f * pad
        val boxWidth = min(2f * cell + reference.width, w)
        val boxHeight = glyph * 2f
        return Piece(boxWidth, boxHeight) { canvas, record, left, top ->
            val ink = yellow()
            fun put(text: String, face: Typeface, fit: Fit, middle: Float, stroke: Boolean) {
                paint.typeface = face
                paint.textSize = fit.size
                paint.color = ink
                if (stroke) {
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = max(2f, fit.size * 0.018f)
                } else {
                    paint.style = Paint.Style.FILL
                }
                val x = middle - fit.width / 2f
                val y = top + (boxHeight - fit.height) / 2f
                canvas.drawText(text, x - fit.left, y - fit.top, paint)
                record += Drawn(text, if (face === serif) 'M' else 'K', x.toInt(), y.toInt(), fit.width, fit.height)
            }
            put("暗", serif, darker, left + cell / 2f, false)
            if (level > 0f) {
                val text = StandbyKanji.level(level)
                put(text, brush, fit(text, brush, reference.width.toFloat(), glyph), left + boxWidth / 2f, traced)
            }
            put("明", serif, brighter, left + boxWidth - cell / 2f, false)
            val reach = 60f * unit
            darkerZone.set(left - reach, top - reach, left + boxWidth * 0.42f, top + boxHeight + reach)
            brighterZone.set(left + boxWidth * 0.58f, top - reach, left + boxWidth + reach, top + boxHeight + reach)
        }
    }

    /**
     * The unread notification as one part: the sender in the brush hand and the text below it, in a
     * rounded border in the app's colour (白い熊, 2026-12-25: “The notification needs a border in
     * haphazard arrangement like this — bring it back.”). The border is a thin line; the sender is
     * traced like the clock; the text stays filled, since it is small and thin already.
     */
    private fun noticePiece(notice: Notice, columnWidth: Float, scale: Float, unit: Float): Piece {
        // A weak colour — red, blue — is given more ink instead of a paler shade: bigger, the sender
        // traced in a thick line (not filled: 白い熊, “make it also traced, but thick lines”), the text
        // bold, the border twice as thick (白い熊, 2026-12-25).
        val shade = StandbyTint.of(notice.color)
        val heavy = shade.weak
        val w = min(columnWidth, columnWidth * 0.775f * config.timeWidth / 100f * config.noticeSize.coerceIn(20, 100) / 50f * (if (heavy) HEAVY_SIZE else 1f)) * scale
        val line = max(3f, 4f * unit) * if (heavy) 2f else 1f
        val pad = w * 0.05f
        val innerW = w - 2f * (line + pad)
        val title = notice.title.trim().ifEmpty { notice.packageName }.let { if (it.length > 16) it.take(15) + "…" else it }
        val body = notice.body.trim().replace('\n', ' ').let { if (it.length > 140) it.take(139) + "…" else it }
        val titleFit = fit(title, brush, innerW, w * 0.16f)
        val gap = titleFit.height * 0.35f
        var text: StaticLayout? = null
        var textSize = 0f
        if (body.isNotEmpty() && innerW > 40f) {
            textPaint.typeface = serif
            textPaint.isFakeBoldText = heavy
            // The text as large as it goes in at most three lines' worth of room.
            val room = titleFit.height * 2.4f
            var low = 14f
            var high = max(titleFit.height * 0.8f, 16f)
            repeat(10) {
                val middle = (low + high) / 2f
                val layout = wrap(body, middle, innerW)
                val cut = layout.lineCount > 0 && layout.getEllipsisCount(layout.lineCount - 1) > 0
                if (layout.height <= room && !cut) low = middle else high = middle
            }
            textSize = low
            text = wrap(body, low, innerW)
            textPaint.isFakeBoldText = false
        }
        val layout = text
        val textHeight = layout?.height?.toFloat() ?: 0f
        val height = 2f * (line + pad) + titleFit.height + if (layout != null) gap + textHeight else 0f
        return Piece(w, height) { canvas, record, x, y ->
            val tint = shaded(shade.color)
            framePaint.strokeWidth = line
            framePaint.color = tint
            val radius = min(w, height) * 0.22f
            canvas.drawRoundRect(RectF(x + line / 2f, y + line / 2f, x + w - line / 2f, y + height - line / 2f), radius, radius, framePaint)
            val innerX = x + line + pad
            val innerY = y + line + pad
            val titleLeft = innerX + (innerW - titleFit.width) / 2f
            // Traced like every glyph of the clock — a weak colour in a line three times as thick.
            ink(brush, titleFit.size, if (heavy) max(HEAVY_LEAST_LINE, titleFit.size * HEAVY_LINE) else 0f)
            paint.color = tint
            canvas.drawText(title, titleLeft - titleFit.left, innerY - titleFit.top, paint)
            record += Drawn(title, 'K', titleLeft.toInt(), innerY.toInt(), titleFit.width, titleFit.height)
            if (layout != null) {
                val top = innerY + titleFit.height + gap
                // The layout draws with the paint as it is now; another measuring may have changed it.
                textPaint.typeface = serif
                textPaint.textSize = textSize
                textPaint.style = Paint.Style.FILL
                textPaint.isFakeBoldText = heavy
                // In the app's colour as the rest of the notification — never the clock's yellow.
                textPaint.color = tint
                canvas.save()
                canvas.translate(innerX, top)
                layout.draw(canvas)
                canvas.restore()
                textPaint.isFakeBoldText = false
                record += Drawn(body.take(40), 'M', innerX.toInt(), top.toInt(), innerW.toInt(), textHeight.toInt())
            }
        }
    }

    // ---- the wear map ------------------------------------------------------------------------------

    /**
     * The picture as the light record sees it: per cell of [cell] × [cell] px how much of it is lit,
     * 0..255, drawn at full strength. Null while nothing is shown.
     */
    fun coverage(cell: Int): ByteArray? {
        val w = width
        val h = height
        if (blank || mapWanted || w <= 0 || h <= 0) return null
        val columns = (w + cell - 1) / cell
        val rows = (h + cell - 1) / cell
        val bitmap = Bitmap.createBitmap(columns, rows, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(1f / cell, 1f / cell)
        val kept = strength
        val lines = drawn
        strength = 1f
        render(canvas, w.toFloat(), h.toFloat())
        strength = kept
        drawn = lines
        val pixels = IntArray(columns * rows)
        bitmap.getPixels(pixels, 0, columns, 0, 0, columns, rows)
        bitmap.recycle()
        return ByteArray(pixels.size) { i ->
            val p = pixels[i]
            maxOf(Color.red(p), Color.green(p), Color.blue(p)).toByte()
        }
    }

    /** The wear map over the whole screen, with its three figures in the middle. */
    private fun drawMap(canvas: Canvas, dose: StandbyDose, w: Float, h: Float) {
        val picture = dose.picture()
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        paint.isFilterBitmap = true
        canvas.drawBitmap(picture, null, RectF(0f, 0f, w, h), paint)
        picture.recycle()
        val summary = dose.summary()
        val lines = listOf(
            com.sysadmindoc.ruledeck.i18n.tr("Lit for %1\$s h", "%.1f".format(summary.minutes / 60f)),
            if (summary.mean > 0f) {
                com.sysadmindoc.ruledeck.i18n.tr("Most-lit area: %1\$s × the mean", "%.1f".format(summary.most / summary.mean))
            } else {
                com.sysadmindoc.ruledeck.i18n.tr("Nothing recorded yet")
            },
            com.sysadmindoc.ruledeck.i18n.tr("Ever lit: %1\$s %% of the screen", "%.0f".format(summary.touched * 100f)),
        )
        val size = min(w, h) * 0.045f
        textPaint.typeface = Typeface.DEFAULT_BOLD
        textPaint.textSize = size
        textPaint.style = Paint.Style.FILL
        val widest = lines.maxOf { textPaint.measureText(it) }
        val top = h / 2f - lines.size * size * 0.75f
        paint.color = Color.argb(200, 0, 0, 0)
        canvas.drawRoundRect(
            RectF((w - widest) / 2f - size, top - size * 0.6f, (w + widest) / 2f + size, top + lines.size * size * 1.5f + size * 0.2f),
            size * 0.6f, size * 0.6f, paint,
        )
        textPaint.color = Color.WHITE
        lines.forEachIndexed { i, line ->
            canvas.drawText(line, (w - textPaint.measureText(line)) / 2f, top + size + i * size * 1.5f, textPaint)
        }
    }

    // ---- the clock ---------------------------------------------------------------------------------

    private fun drawClock(canvas: Canvas, record: MutableList<Drawn>, w: Float, h: Float, margin: Float, least: Float) {
        val vertical = w / screenHeight < WIDE
        val wanted = place.order.filter {
            when (it) {
                StandbyShift.DATE -> config.showDate
                StandbyShift.BATTERY -> config.showBattery
                else -> true
            }
        }
        val main = if (vertical) h else w
        val cross = if (vertical) w else h
        // Everything is made smaller together until it fits: a three-glyph hour, a notification
        // taking its share, a screen of another shape.
        var shrink = place.scale
        var groups: List<Group>
        var free: Float
        while (true) {
            groups = wanted.map { build(it, w, vertical, shrink) }
            free = main - 2 * margin - least * (groups.size - 1) -
                groups.sumOf { (if (vertical) it.height else it.width).toDouble() }.toFloat()
            val widest = groups.maxOf { if (vertical) it.width else it.height }
            if ((free >= 0f && widest <= cross - 2 * margin) || shrink < 0.25f) break
            shrink *= 0.95f
        }
        free = max(free, 0f)
        val parts = place.slack.take(groups.size + 1)
        val total = parts.sum().takeIf { it > 0f } ?: 1f
        val block = groups.maxOf { if (vertical) it.width else it.height }
        var at = margin + free * parts[0] / total
        groups.forEachIndexed { i, group ->
            val length = if (vertical) group.height else group.width
            val across = if (vertical) group.width else group.height
            val side = if (place.together) {
                margin + (cross - 2 * margin - block) * place.cross[0] + (block - across) / 2f
            } else {
                margin + (cross - 2 * margin - across) * place.cross[min(i, place.cross.size - 1)]
            }
            if (vertical) drawGroup(canvas, record, group, side, at) else drawGroup(canvas, record, group, at, side)
            at += length + least + free * parts[i + 1] / total
        }
    }

    private fun build(which: Int, w: Float, vertical: Boolean, scale: Float): Group = when (which) {
        StandbyShift.TIME -> {
            // 80 % of a narrow screen's width; on a wide one the same setting gives the desktop's share.
            val share = if (vertical) config.timeWidth / 100f else 0.534f * config.timeWidth / 80f
            val tw = w * share * scale
            val hour = fit(texts.hour, brush, tw, 0f)
            // The minutes never outgrow the hour.
            group(tw, listOf(
                Row(texts.hour, brush, tw, tw * 0.067f),
                Row(texts.minute, brush, tw * 0.74f, 0f, most = hour.height * 0.56f),
            ))
        }
        StandbyShift.DATE -> if (vertical) {
            val dw = w * 0.80f * side(w) * scale
            group(dw, listOf(
                Row(texts.era, brush, dw * 0.50f, dw * 0.062f),
                Row(texts.month + texts.day, serif, dw, dw * 0.062f),
                Row(texts.weekday, brush, dw * 0.45f, 0f),
            ))
        } else {
            val dw = w * 0.163f * scale
            group(dw, listOf(
                Row(texts.era, brush, dw * 0.86f, dw * 0.16f),
                Row(texts.month, serif, dw * 0.75f, dw * 0.12f),
                Row(texts.day, serif, dw, dw * 0.16f),
                Row(texts.weekday, brush, dw * 0.80f, 0f),
            ))
        }
        else -> {
            val bw = (if (vertical) w * 0.34f * side(w) else w * 0.132f) * scale
            if (charging) {
                val percent = fit(texts.battery, brush, bw, 0f)
                // Never taller than the charge above it, so the two read as one group.
                group(bw, listOf(
                    Row(texts.battery, brush, bw, percent.height * 0.34f),
                    Row(CHARGING, brush, bw * 0.78f, 0f, most = percent.height.toFloat()),
                ))
            } else {
                group(bw, listOf(Row(texts.battery, brush, bw, 0f)))
            }
        }
    }

    /** On the half-unfolded screen the date and the battery take 60 % of what they take folded. */
    private fun side(w: Float): Float = if (w / screenHeight < NARROW) 1f else 0.6f

    private fun group(width: Float, rows: List<Row>): Group {
        val lines = ArrayList<Line>()
        var y = 0f
        var lastGap = 0f
        for (row in rows) {
            if (row.text.isBlank()) continue
            val fit = fit(row.text, row.face, row.width, row.most)
            lines += Line(row.text, row.face, fit, y, row.stroke)
            y += fit.height + row.gap
            lastGap = row.gap
        }
        return Group(width, max(y - lastGap, 0f), lines)
    }

    private fun drawGroup(canvas: Canvas, record: MutableList<Drawn>, group: Group, x: Float, y: Float) {
        for (line in group.lines) {
            val left = x + (group.width - line.fit.width) / 2f
            val top = y + line.top
            ink(line.face, line.fit.size, line.stroke)
            canvas.drawText(line.text, left - line.fit.left, top - line.fit.top, paint)
            record += Drawn(line.text, if (line.face === serif) 'M' else 'K', left.toInt(), top.toInt(), line.fit.width, line.fit.height)
        }
    }

    private fun ink(face: Typeface, size: Float, stroke: Float = 0f) {
        paint.typeface = face
        paint.textSize = size
        paint.color = yellow()
        if (config.style == StandbyConfig.STYLE_OUTLINE) {
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = if (stroke > 0f) stroke else max(2f, size * 0.018f)
        } else {
            paint.style = Paint.Style.FILL
        }
    }

    /** A notification's colour at the strength the clock has now — as strong as the text, never brighter. */
    private fun shaded(color: Int): Int {
        val strong = (strength * 255).toInt().coerceIn(13, 255)
        return Color.rgb(Color.red(color) * strong / 255, Color.green(color) * strong / 255, Color.blue(color) * strong / 255)
    }

    private fun yellow(): Int {
        val level = (255 * strength.coerceIn(0.05f, 1f)).toInt()
        return Color.rgb(level, level, 0)
    }

    /** The largest size at which the ink of [text] is at most [width] wide and, if given, [most] high. */
    private fun fit(text: String, face: Typeface, width: Float, most: Float): Fit {
        val key = "${if (face === serif) 'M' else 'K'}|$text|${width.toInt()}|${most.toInt()}"
        fits[key]?.let { return it }
        if (fits.size > 400) fits.clear()
        paint.typeface = face
        paint.style = Paint.Style.FILL
        var low = 4f
        var high = 2600f
        repeat(14) {
            val middle = (low + high) / 2f
            paint.textSize = middle
            paint.getTextBounds(text, 0, text.length, bounds)
            if (bounds.width() <= width && (most <= 0f || bounds.height() <= most)) low = middle else high = middle
        }
        paint.textSize = low
        paint.getTextBounds(text, 0, text.length, bounds)
        return Fit(low, bounds.left, bounds.top, bounds.width(), bounds.height()).also { fits[key] = it }
    }

    // ---- the notification --------------------------------------------------------------------------

    /**
     * The unread notification in a rounded box of its own, in the app's colour — the colour the frame
     * around the screen flashes in: the sender in the brush hand, the text below it. The box is as
     * tall as what it holds, so a notification without a text is a low box under the clock.
     */
    private fun drawNotice(
        canvas: Canvas, record: MutableList<Drawn>, notice: Notice, x: Float, y: Float, w: Float, h: Float, unit: Float,
    ) {
        val line = max(5f, 12f * unit)
        val pad = 34f * unit
        val innerX = x + line + pad
        val innerY = y + line + pad
        val innerW = w - 2 * (line + pad)
        val innerH = h - 2 * (line + pad)
        if (innerW <= 0f || innerH <= 0f) return
        val ink = shaded(StandbyTint.of(notice.color).color)
        val title = notice.title.trim().ifEmpty { notice.packageName }.let { if (it.length > 16) it.take(15) + "…" else it }
        val body = notice.body.trim().replace('\n', ' ').let { if (it.length > 140) it.take(139) + "…" else it }
        val titleFit = fit(title, brush, innerW, innerH * if (body.isEmpty()) 0.50f else 0.36f)
        val gap = innerH * 0.07f
        val room = innerH - titleFit.height - gap
        var text: StaticLayout? = null
        if (body.isNotEmpty() && room >= 24f) {
            textPaint.typeface = serif
            textPaint.color = ink
            // The text as large as it goes in at most four lines.
            var low = 18f
            var high = max(room * 0.6f, 20f)
            var best = wrap(body, low, innerW)
            repeat(10) {
                val middle = (low + high) / 2f
                val layout = wrap(body, middle, innerW)
                val cut = layout.lineCount > 0 && layout.getEllipsisCount(layout.lineCount - 1) > 0
                if (layout.height <= room && !cut) { low = middle; best = layout } else high = middle
            }
            // The last pass of the search may have left another size in the paint.
            text = wrap(body, low, innerW).takeIf { it.height <= room } ?: best
        }
        val textHeight = text?.let { min(it.height.toFloat(), room) } ?: 0f
        val bottom = innerY + titleFit.height + (if (text != null) gap + textHeight else 0f) + pad + line / 2f

        framePaint.strokeWidth = line
        framePaint.color = ink
        val radius = 46f * unit
        canvas.drawRoundRect(RectF(x + line / 2f, y + line / 2f, x + w - line / 2f, bottom), radius, radius, framePaint)

        val titleLeft = innerX + (innerW - titleFit.width) / 2f
        paint.typeface = brush
        paint.textSize = titleFit.size
        paint.style = Paint.Style.FILL
        paint.color = ink
        canvas.drawText(title, titleLeft - titleFit.left, innerY - titleFit.top, paint)
        record += Drawn(title, 'K', titleLeft.toInt(), innerY.toInt(), titleFit.width, titleFit.height)

        if (text != null) {
            val top = innerY + titleFit.height + gap
            canvas.save()
            canvas.translate(innerX, top)
            text.draw(canvas)
            canvas.restore()
            record += Drawn(body.take(40), 'M', innerX.toInt(), top.toInt(), innerW.toInt(), textHeight.toInt())
        }
    }

    // ---- the brightness box ------------------------------------------------------------------------

    /**
     * 暗, the level now, 明 — in one box under everything else, in the clock's own yellow. It is always there,
     * and moves with the picture.
     */
    private fun drawLevel(canvas: Canvas, record: MutableList<Drawn>, w: Float, h: Float, unit: Float, margin: Float, strip: Float) {
        // The level keeps the size it had when the box filled the folded screen's width
        // (白い熊, 2026-12-25) — measured on a level of four characters, so that nothing changes
        // its size when the level does.
        val reference = fit("二分六厘", brush, min(1320f * unit, w - 2f * margin) / 3f * 0.84f, 99f * unit)
        val glyph = reference.height.toFloat()
        // 暗 and 明 are as tall as the level, in the thin serif of the date: told from the level
        // at a glance, and the two characters that never change light the fewest pixels.
        val darker = fit("暗", serif, 10_000f, glyph)
        val brighter = fit("明", serif, 10_000f, glyph)
        val pad = glyph * 0.63f
        val cell = max(darker.width, brighter.width) + 2f * pad
        // Only as wide as its content needs, so that it has room to travel: a box as wide as the
        // screen kept 暗 and 明 in the same columns all night.
        val boxWidth = min(2f * cell + reference.width, w - 2f * margin)
        val boxHeight = glyph * 2f
        val left = margin + (w - 2f * margin - boxWidth) * place.cross[0].coerceIn(0f, 1f)
        val travel = max(strip - boxHeight - margin * 0.5f, 0f)
        val top = h - strip + travel * place.inset.coerceIn(0f, 1f)
        // The same yellow as the clock: dimmer than the rest it could not be read (白い熊, 2026-12-24).
        val ink = yellow()
        // No line around the three: the serif keys set themselves apart (白い熊, 2026-12-25).
        fun put(text: String, face: Typeface, fit: Fit, middle: Float) {
            paint.typeface = face
            paint.textSize = fit.size
            paint.style = Paint.Style.FILL
            paint.color = ink
            val x = middle - fit.width / 2f
            val y = top + (boxHeight - fit.height) / 2f
            canvas.drawText(text, x - fit.left, y - fit.top, paint)
            record += Drawn(text, if (face === serif) 'M' else 'K', x.toInt(), y.toInt(), fit.width, fit.height)
        }
        put("暗", serif, darker, left + cell / 2f)
        if (level > 0f) {
            val text = StandbyKanji.level(level)
            put(text, brush, fit(text, brush, reference.width.toFloat(), glyph), left + boxWidth / 2f)
        }
        put("明", serif, brighter, left + boxWidth - cell / 2f)
        val reach = 60f * unit
        darkerZone.set(left - reach, top - reach, left + boxWidth * 0.42f, h)
        brighterZone.set(left + boxWidth * 0.58f, top - reach, left + boxWidth + reach, h)
    }

    private fun wrap(text: String, size: Float, width: Float): StaticLayout {
        textPaint.textSize = size
        return StaticLayout.Builder.obtain(text, 0, text.length, textPaint, width.toInt().coerceAtLeast(1))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setMaxLines(4)
            .setEllipsize(TextUtils.TruncateAt.END)
            .build()
    }

    private fun drawFrame(canvas: Canvas, color: Int, w: Float, h: Float) {
        val thick = config.frame * resources.displayMetrics.density
        val inset = thick / 2f + place.inset * thick
        framePaint.strokeWidth = thick
        // As strong as the text and the box, never brighter (白い熊, 2026-12-25).
        framePaint.color = shaded(StandbyTint.of(color).color)
        val radius = 40f * resources.displayMetrics.density
        canvas.drawRoundRect(RectF(inset, inset, w - inset, h - inset), radius, radius, framePaint)
    }

    companion object {
        /** “Charging”, as the desktop clock's task writes it. */
        const val CHARGING = "充電中"

        /** The widest level there is — the brightness control is measured on it, so that it never changes its size. */
        private const val LEVEL_WIDEST = "二分六厘"

        /** How much bigger a notification in a weak colour is drawn. */
        private const val HEAVY_SIZE = 1.25f

        /** The line of a weak colour's sender, as a share of the glyph size (an ordinary one is 0.018), and its least width. */
        private const val HEAVY_LINE = 0.055f
        private const val HEAVY_LEAST_LINE = 5f
        /**
         * The brush font handed in from outside — for the renders on the PC, where the font 白い熊
         * imported on the phone is a file somewhere else. Never set in the app.
         */
        @Volatile
        var brushOverride: Typeface? = null

        /** Width over height: below it the screen is the folded cover. */
        private const val NARROW = 0.6f

        /** Width over height: from here on the groups stand side by side. */
        private const val WIDE = 1.15f

        /**
         * 勘亭流, the hand of the desktop clock: a font 白い熊 imported into the app, found by its name
         * among the imported fonts. Without it the bold default stands in, so the layer still works.
         */
        private fun brushTypeface(context: Context): Typeface {
            val file = File(context.filesDir, "fonts").listFiles()
                ?.firstOrNull { it.isFile && it.name.contains("勘亭流") }
            return file?.let { runCatching { Typeface.createFromFile(it) }.getOrNull() } ?: Typeface.DEFAULT_BOLD
        }
    }
}
