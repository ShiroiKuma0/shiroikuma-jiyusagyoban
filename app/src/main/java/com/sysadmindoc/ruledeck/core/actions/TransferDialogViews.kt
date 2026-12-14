package com.sysadmindoc.ruledeck.core.actions

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

// What the transfer dialog is drawn with (白い熊, 2026-12-14: “not just yellow text in a sea of
// black”) — a ring, a speed graph, icons, a route strip and a bar with a sheen.
//
// Nothing here blurs. A glow is two wider, fainter strokes under the line; every gradient is made
// once per size and only moved. A blur made per frame once ran the GPU away in this app.

/** The dialog's own colours. The accent is the theme's; the three states are fixed, as data colours are. */
internal object TransferLook {
    const val DONE = 0xFF3DDC84.toInt()
    const val FAILED = 0xFFFF5A4F.toInt()
    const val WAITING = 0xFFC89B00.toInt()

    fun alpha(color: Int, alpha: Int) = (color and 0x00FFFFFF) or (alpha shl 24)

    /** [color] darkened to [share] of its brightness. */
    fun dim(color: Int, share: Float): Int {
        val r = ((color shr 16 and 0xFF) * share).toInt()
        val g = ((color shr 8 and 0xFF) * share).toInt()
        val b = ((color and 0xFF) * share).toInt()
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    /** [color] three quarters of the way to white: the bright head of an arc, the end of a line. */
    fun pale(color: Int): Int {
        fun up(c: Int) = c + (255 - c) * 3 / 4
        return (0xFF shl 24) or (up(color shr 16 and 0xFF) shl 16) or (up(color shr 8 and 0xFF) shl 8) or up(color and 0xFF)
    }
}

internal enum class TransferIcon {
    GAUGE, HOURGLASS, STOPWATCH, CLOCK, PHONE, PC, WIFI, SHIELD, CHECK, WAIT, FAIL;

    companion object {
        /** A word of the `route` argument → its icon; an unknown word has none. */
        fun of(word: String): TransferIcon? = when (word.trim().lowercase()) {
            "phone" -> PHONE
            "pc", "computer" -> PC
            "wifi", "direct", "lan" -> WIFI
            "hub", "vpn", "tunnel", "shield" -> SHIELD
            else -> null
        }
    }
}

/** One line icon, drawn on a 48-unit grid in a single colour. */
internal class TransferIconView(context: Context, icon: TransferIcon, color: Int) : View(context) {
    var icon: TransferIcon = icon
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }
    var color: Int = color
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = 3.5f
    }
    private val path = Path()
    private val rect = RectF()
    private val dashes = DashPathEffect(floatArrayOf(6f, 6f), 0f)

    private fun dot(canvas: Canvas, x: Float, y: Float) {
        paint.style = Paint.Style.FILL
        canvas.drawCircle(x, y, 2.5f, paint)
        paint.style = Paint.Style.STROKE
    }

    override fun onDraw(canvas: Canvas) {
        val scale = min(width, height) / 48f
        if (scale <= 0f) return
        canvas.save()
        canvas.translate((width - 48f * scale) / 2f, (height - 48f * scale) / 2f)
        canvas.scale(scale, scale)
        paint.color = color
        paint.style = Paint.Style.STROKE
        paint.pathEffect = null
        path.rewind()
        when (icon) {
            TransferIcon.GAUGE -> {
                rect.set(6f, 12f, 42f, 48f)
                canvas.drawArc(rect, 180f, 180f, false, paint)
                canvas.drawLine(24f, 30f, 33f, 18f, paint)
                dot(canvas, 24f, 30f)
            }
            TransferIcon.HOURGLASS -> {
                path.moveTo(12f, 6f); path.lineTo(36f, 6f)
                path.moveTo(12f, 42f); path.lineTo(36f, 42f)
                path.moveTo(14f, 6f); path.rCubicTo(0f, 12f, 20f, 12f, 20f, 36f)
                path.moveTo(34f, 6f); path.rCubicTo(0f, 12f, -20f, 12f, -20f, 36f)
                canvas.drawPath(path, paint)
            }
            TransferIcon.STOPWATCH -> {
                canvas.drawCircle(24f, 27f, 15f, paint)
                path.moveTo(24f, 27f); path.lineTo(24f, 17f)
                path.moveTo(20f, 5f); path.lineTo(28f, 5f)
                path.moveTo(24f, 5f); path.lineTo(24f, 12f)
                canvas.drawPath(path, paint)
            }
            TransferIcon.CLOCK -> {
                canvas.drawCircle(24f, 24f, 18f, paint)
                path.moveTo(24f, 12f); path.lineTo(24f, 24f); path.lineTo(32f, 30f)
                canvas.drawPath(path, paint)
            }
            TransferIcon.PHONE -> {
                rect.set(13f, 4f, 35f, 44f)
                canvas.drawRoundRect(rect, 4f, 4f, paint)
                canvas.drawLine(21f, 38f, 27f, 38f, paint)
            }
            TransferIcon.PC -> {
                rect.set(4f, 8f, 44f, 34f)
                canvas.drawRoundRect(rect, 3f, 3f, paint)
                path.moveTo(16f, 42f); path.lineTo(32f, 42f)
                path.moveTo(24f, 34f); path.lineTo(24f, 42f)
                canvas.drawPath(path, paint)
            }
            TransferIcon.WIFI -> {
                for (radius in floatArrayOf(26f, 17.5f, 9f)) {
                    rect.set(24f - radius, 38f - radius, 24f + radius, 38f + radius)
                    canvas.drawArc(rect, 225f, 90f, false, paint)
                }
                dot(canvas, 24f, 39f)
            }
            TransferIcon.SHIELD -> {
                path.moveTo(24f, 4f); path.lineTo(40f, 10f); path.lineTo(40f, 24f)
                path.cubicTo(40f, 34f, 32f, 41f, 24f, 44f)
                path.cubicTo(16f, 41f, 8f, 34f, 8f, 24f)
                path.lineTo(8f, 10f); path.close()
                path.moveTo(24f, 17f); path.lineTo(24f, 29f)
                canvas.drawPath(path, paint)
            }
            TransferIcon.CHECK -> {
                canvas.drawCircle(24f, 24f, 19f, paint)
                path.moveTo(15f, 25f); path.lineTo(22f, 32f); path.lineTo(34f, 18f)
                canvas.drawPath(path, paint)
            }
            TransferIcon.WAIT -> {
                paint.pathEffect = dashes
                path.addCircle(24f, 24f, 19f, Path.Direction.CW)
                canvas.drawPath(path, paint)
                paint.pathEffect = null
                path.rewind()
                path.moveTo(24f, 14f); path.lineTo(24f, 24f); path.lineTo(30f, 29f)
                canvas.drawPath(path, paint)
            }
            TransferIcon.FAIL -> {
                path.moveTo(24f, 5f); path.lineTo(44f, 41f); path.lineTo(4f, 41f); path.close()
                path.moveTo(24f, 19f); path.lineTo(24f, 29f)
                path.moveTo(24f, 34f); path.lineTo(24f, 36f)
                canvas.drawPath(path, paint)
            }
        }
        canvas.restore()
    }
}

/** A sheet of paper with a turned corner and the file's extension written on it. */
internal class TransferFileIconView(context: Context, name: String, color: Int) : View(context) {
    var color: Int = color
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    /** At most five letters: what comes after the last dot, when that looks like an extension. */
    private val label: String = name.substringAfterLast('.', "").takeIf { it.length in 1..5 && it.all(Char::isLetterOrDigit) }?.uppercase().orEmpty()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
        textAlign = Paint.Align.CENTER
        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
    }
    private val path = Path().apply {
        moveTo(6f, 4f); lineTo(48f, 4f); lineTo(70f, 26f); lineTo(70f, 88f); lineTo(6f, 88f); close()
        moveTo(48f, 4f); lineTo(48f, 26f); lineTo(70f, 26f)
    }

    override fun onDraw(canvas: Canvas) {
        val scale = min(width / 76f, height / 92f)
        if (scale <= 0f) return
        canvas.save()
        canvas.translate((width - 76f * scale) / 2f, (height - 92f * scale) / 2f)
        canvas.scale(scale, scale)
        paint.color = color
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 4f
        canvas.drawPath(path, paint)
        if (label.isNotEmpty()) {
            paint.style = Paint.Style.FILL
            paint.textSize = when (label.length) {
                in 1..3 -> 24f
                4 -> 20f
                else -> 16f
            }
            canvas.drawText(label, 38f, 70f, paint)
        }
        canvas.restore()
    }
}

/**
 * The share that is through, as a ring. Not measured yet ([fraction] below 0): a short arc that
 * goes round. Finished ([doneColor] set): a full ring in that colour around a tick.
 */
internal class TransferRingView(context: Context, private val accent: Int, private val withFigure: Boolean = true) : View(context) {
    var fraction: Float = -1f
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }
    var doneColor: Int? = null
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }

    /** 0 to 1, again and again: only the arc that goes round reads it. */
    var phase: Float = 0f
        set(value) {
            field = value
            if (fraction < 0f && doneColor == null) invalidate()
        }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeJoin = Paint.Join.ROUND }
    private val text = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = Typeface.DEFAULT_BOLD }
    private val rect = RectF()
    private val tick = Path()

    override fun onDraw(canvas: Canvas) {
        val size = min(width, height).toFloat()
        if (size <= 0f) return
        val stroke = size * if (withFigure) 0.06f else 0.14f
        // Room for the glow, which is wider than the line.
        val radius = (size - stroke * if (withFigure) 2.4f else 1.2f) / 2f
        val cx = width / 2f
        val cy = height / 2f
        rect.set(cx - radius, cy - radius, cx + radius, cy + radius)
        paint.style = Paint.Style.STROKE
        paint.strokeCap = Paint.Cap.ROUND
        paint.strokeWidth = stroke
        paint.color = TransferLook.alpha(accent, 0x30)
        canvas.drawCircle(cx, cy, radius, paint)

        val done = doneColor
        val color = done ?: accent
        val measured = fraction >= 0f
        val sweep = if (done != null) 360f else if (measured) 360f * fraction.coerceIn(0f, 1f) else 80f
        val start = if (done == null && !measured) -90f + 360f * phase else -90f
        if (sweep > 0f) {
            if (withFigure) {
                paint.strokeWidth = stroke * 2.3f
                paint.color = TransferLook.alpha(color, 0x1E)
                canvas.drawArc(rect, start, sweep, false, paint)
                paint.strokeWidth = stroke * 1.6f
                paint.color = TransferLook.alpha(color, 0x38)
                canvas.drawArc(rect, start, sweep, false, paint)
            }
            paint.strokeWidth = stroke
            paint.color = color
            canvas.drawArc(rect, start, sweep, false, paint)
        }
        if (!withFigure) return
        if (done != null) {
            tick.rewind()
            tick.moveTo(cx - radius * 0.44f, cy + radius * 0.04f)
            tick.lineTo(cx - radius * 0.12f, cy + radius * 0.36f)
            tick.lineTo(cx + radius * 0.46f, cy - radius * 0.34f)
            paint.strokeWidth = stroke * 1.5f
            canvas.drawPath(tick, paint)
            return
        }
        if (!measured) return
        if (fraction > 0f && fraction < 1f) {
            val angle = Math.toRadians((start + sweep).toDouble())
            val hx = cx + radius * cos(angle).toFloat()
            val hy = cy + radius * sin(angle).toFloat()
            val head = TransferLook.pale(accent)
            paint.style = Paint.Style.FILL
            paint.color = TransferLook.alpha(head, 0x50)
            canvas.drawCircle(hx, hy, stroke * 1.15f, paint)
            paint.color = head
            canvas.drawCircle(hx, hy, stroke * 0.72f, paint)
        }
        // “37 %”: the number large, the sign small, the pair centred as one.
        val number = (fraction.coerceIn(0f, 1f) * 100f).toInt().toString()
        text.color = accent
        text.textSize = size * 0.27f
        val numberWidth = text.measureText(number)
        val baseline = cy - (text.descent() + text.ascent()) / 2f
        val signSize = size * 0.12f
        text.textSize = signSize
        val signWidth = text.measureText(" %")
        val left = cx - (numberWidth + signWidth) / 2f
        text.textSize = size * 0.27f
        canvas.drawText(number, left, baseline, text)
        text.textSize = signSize
        canvas.drawText(" %", left + numberWidth, baseline, text)
    }
}

/** A file's own bar: dim to bright along its length, and a sheen that runs over it while bytes move. */
internal class TransferBarView(context: Context, private val accent: Int) : View(context) {
    var fraction: Float = 0f
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }
    var moving: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }
    var phase: Float = 0f
        set(value) {
            field = value
            if (moving && fraction > 0f && visibility == VISIBLE) invalidate()
        }

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rect = RectF()
    private val clip = Path()
    private val move = Matrix()
    private var fill: Shader? = null
    private var sheen: Shader? = null
    private var sheenWidth = 0f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        if (w <= 0) return
        fill = LinearGradient(0f, 0f, w.toFloat(), 0f, TransferLook.dim(accent, 0.45f), accent, Shader.TileMode.CLAMP)
        sheenWidth = h * 7f
        val light = TransferLook.pale(accent)
        sheen = LinearGradient(
            0f, 0f, sheenWidth, 0f,
            intArrayOf(TransferLook.alpha(light, 0), TransferLook.alpha(light, 0xD0), TransferLook.alpha(light, 0)), null, Shader.TileMode.CLAMP,
        )
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val round = h / 2f
        paint.shader = null
        paint.color = TransferLook.alpha(accent, 0x30)
        rect.set(0f, 0f, w, h)
        canvas.drawRoundRect(rect, round, round, paint)
        val reach = w * fraction.coerceIn(0f, 1f)
        if (reach <= 0f) return
        // Never shorter than it is high: a sliver would not be a rounded bar.
        rect.set(0f, 0f, maxOf(reach, h), h)
        paint.color = accent
        paint.shader = fill
        canvas.drawRoundRect(rect, round, round, paint)
        val light = sheen
        if (moving && light != null) {
            clip.rewind()
            clip.addRoundRect(rect, round, round, Path.Direction.CW)
            canvas.save()
            canvas.clipPath(clip)
            val x = -sheenWidth + (rect.right + sheenWidth) * phase
            move.setTranslate(x, 0f)
            light.setLocalMatrix(move)
            paint.shader = light
            canvas.drawRect(x, 0f, x + sheenWidth, h, paint)
            canvas.restore()
        }
        paint.shader = null
    }
}

/** A dashed line from one end of the route to the next, with dots that travel along it while bytes move. */
internal class TransferFlowView(context: Context, private val accent: Int) : View(context) {
    var moving: Boolean = false
        set(value) {
            if (field != value) {
                field = value
                invalidate()
            }
        }
    var phase: Float = 0f
        set(value) {
            field = value
            if (moving) invalidate()
        }

    private val density = context.resources.displayMetrics.density
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f * density
        color = TransferLook.alpha(accent, 0x8C)
        pathEffect = DashPathEffect(floatArrayOf(4f * density, 4f * density), 0f)
    }
    private val dot = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        path.rewind()
        path.moveTo(0f, h / 2f)
        path.lineTo(w.toFloat(), h / 2f)
    }

    override fun onDraw(canvas: Canvas) {
        canvas.drawPath(path, line)
        if (!moving) return
        val y = height / 2f
        // One dot to some forty dp of line: three on a wide panel, one on the folded screen.
        val dots = (width / (40f * density)).toInt().coerceIn(1, 3)
        for (i in 0 until dots) {
            val x = width * ((i + phase) / dots)
            dot.color = TransferLook.alpha(accent, 0x40)
            canvas.drawCircle(x, y, 5f * density, dot)
            dot.color = accent
            canvas.drawCircle(x, y, 2.5f * density, dot)
        }
    }
}

/** The speed over the last reports as a filled line, with the average across it as a dashed one. */
internal class TransferGraphView(context: Context, private val accent: Int) : View(context) {
    private val values = ArrayDeque<Float>()
    private var average: Float? = null
    private var caption = ""

    private val density = context.resources.displayMetrics.density
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }
    private val words = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.RIGHT
        textSize = android.util.TypedValue.applyDimension(android.util.TypedValue.COMPLEX_UNIT_SP, 11f, context.resources.displayMetrics)
        color = TransferLook.alpha(accent, 0xB0)
    }
    private val dashes = DashPathEffect(floatArrayOf(4f * density, 4f * density), 0f)
    private val line = Path()
    private val area = Path()
    private var shade: Shader? = null

    /** One more reading, in bytes a second; [average] and its [caption] are drawn across it. */
    fun push(value: Float, average: Float?, caption: String) {
        values.addLast(value.coerceAtLeast(0f))
        while (values.size > CAPACITY) values.removeFirst()
        this.average = average
        this.caption = caption
        invalidate()
    }

    /** A new file or a restart: what was drawn says nothing about it. */
    fun clear() {
        values.clear()
        average = null
        invalidate()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        if (h > 0) shade = LinearGradient(0f, 0f, 0f, h.toFloat(), TransferLook.alpha(accent, 0x8C), TransferLook.alpha(accent, 0), Shader.TileMode.CLAMP)
    }

    override fun onDraw(canvas: Canvas) {
        val w = width.toFloat()
        val h = height.toFloat()
        val pad = 4f * density
        paint.shader = null
        paint.pathEffect = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = density
        paint.color = TransferLook.alpha(accent, 0x30)
        canvas.drawLine(0f, h - density, w, h - density, paint)
        if (values.size < 2) return
        val mean = average
        val top = maxOf(values.max(), mean ?: 0f, 1f) * 1.18f
        fun y(value: Float) = pad + (h - pad - density) * (1f - value / top)
        val step = (w - pad) / (CAPACITY - 1)
        line.rewind()
        var x = 0f
        values.forEachIndexed { i, value ->
            x = i * step
            if (i == 0) line.moveTo(x, y(value)) else line.lineTo(x, y(value))
        }
        area.set(line)
        area.lineTo(x, h)
        area.lineTo(0f, h)
        area.close()
        paint.style = Paint.Style.FILL
        paint.color = accent
        paint.shader = shade
        canvas.drawPath(area, paint)
        paint.shader = null
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2f * density
        canvas.drawPath(line, paint)
        if (mean != null) {
            val level = y(mean)
            paint.strokeWidth = density
            paint.color = TransferLook.alpha(accent, 0x8C)
            paint.pathEffect = dashes
            line.rewind()
            line.moveTo(0f, level)
            line.lineTo(w, level)
            canvas.drawPath(line, paint)
            paint.pathEffect = null
            // Above the line where there is room for it, else under it.
            val above = level - 3f * density
            canvas.drawText(caption, w, if (above + words.ascent() >= 0f) above else level - words.ascent() + 2f * density, words)
        }
        paint.style = Paint.Style.FILL
        paint.color = TransferLook.pale(accent)
        canvas.drawCircle(x, y(values.last()), 3.5f * density, paint)
    }

    private companion object {
        /** At a report every second and a half, about a minute and a half. */
        const val CAPACITY = 60
    }
}

/** The figure tiles: four side by side where the panel is wide enough for that, else two by two. */
internal class TransferTileGrid(context: Context, private val gap: Int, private val wideFrom: Int) : ViewGroup(context) {
    private var columns = 2
    private var cellWidth = 0
    private var cellHeight = 0

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val width = MeasureSpec.getSize(widthSpec)
        columns = (if (width >= wideFrom) 4 else 2).coerceAtMost(maxOf(1, childCount))
        cellWidth = (width - gap * (columns - 1)) / columns
        val across = MeasureSpec.makeMeasureSpec(cellWidth, MeasureSpec.EXACTLY)
        cellHeight = 0
        for (i in 0 until childCount) {
            val child = getChildAt(i)
            child.measure(across, MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED))
            cellHeight = maxOf(cellHeight, child.measuredHeight)
        }
        // One height for all, so that the frames line up.
        val down = MeasureSpec.makeMeasureSpec(cellHeight, MeasureSpec.EXACTLY)
        for (i in 0 until childCount) getChildAt(i).measure(across, down)
        val rows = (childCount + columns - 1) / columns
        setMeasuredDimension(width, rows * cellHeight + gap * maxOf(0, rows - 1))
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        for (i in 0 until childCount) {
            val left = (i % columns) * (cellWidth + gap)
            val top = (i / columns) * (cellHeight + gap)
            getChildAt(i).layout(left, top, left + cellWidth, top + cellHeight)
        }
    }
}
