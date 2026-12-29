package com.sysadmindoc.ruledeck.core.shot

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.max

/** One line of the pen, in pixels of the picture. */
class ShotStroke(val xs: FloatArray, val ys: FloatArray) {
    val size get() = xs.size
}

/** Everything put on a picture by hand: text marked with the marker, and lines of the pen. */
class ShotDrawing(
    val marks: List<ShotMark> = emptyList(),
    val strokes: List<ShotStroke> = emptyList(),
    /** The words of the picture as the window had them, so that a ring can name what stands inside it. */
    val units: List<ShotUnit> = emptyList(),
    /** The part of the picture that is kept, in its pixels; null is all of it. */
    val crop: ShotRect? = null,
    val note: String = "",
    /** The tags chosen in the window; those of the rules are added to them. */
    val tags: List<String> = emptyList(),
) {
    /** Nothing to paint: a picture that is only cut, noted or tagged is still drawn from its own pixels. */
    val isEmpty get() = marks.isEmpty() && strokes.isEmpty()

    /** Nothing at all was done in the window. */
    val isUntouched get() = isEmpty && crop == null && note.isBlank() && tags.isEmpty()

    /** The marks that lie, at least in part, inside what is kept. */
    fun keptMarks(): List<ShotMark> = if (crop == null) marks else marks.filter { m -> m.shotRects().any { it.right > crop.left && it.left < crop.right && it.bottom > crop.top && it.top < crop.bottom } }
}

/**
 * The pen: a free line with a thin black edge, so that it shows on a light page as well (白い熊,
 * 2026-12-27). A line that goes round something also names the text inside it.
 */
object ShotPen {
    const val DEFAULT_COLOUR = 0xFFFFFF00.toInt()

    /** Thickness in dp, as set in the task. */
    const val DEFAULT_WIDTH = 4f

    /** The same drawing in the window and in the saved picture; [canvas] is in pixels of the picture. */
    fun paint(canvas: Canvas, strokes: List<ShotStroke>, colour: Int, width: Float) {
        if (strokes.isEmpty()) return
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        val paths = strokes.filter { it.size > 1 }.map(::path)
        paint.color = Color.BLACK
        paint.strokeWidth = width + 2 * max(1.5f, width * EDGE)
        paths.forEach { canvas.drawPath(it, paint) }
        paint.color = colour
        paint.strokeWidth = width
        paths.forEach { canvas.drawPath(it, paint) }
    }

    /** Through the middles between the points, so that the line has no corners. */
    private fun path(s: ShotStroke) = Path().apply {
        moveTo(s.xs[0], s.ys[0])
        for (i in 1 until s.size - 1) quadTo(s.xs[i], s.ys[i], (s.xs[i] + s.xs[i + 1]) / 2, (s.ys[i] + s.ys[i + 1]) / 2)
        lineTo(s.xs[s.size - 1], s.ys[s.size - 1])
    }

    /** Whether the line goes round something: seen from its middle it turns by nearly a full circle. */
    fun goesRound(s: ShotStroke): Boolean {
        if (s.size < 4) return false
        val width = s.xs.max() - s.xs.min()
        val height = s.ys.max() - s.ys.min()
        if (width < SMALLEST || height < SMALLEST) return false
        return abs(turn(s, (s.xs.max() + s.xs.min()) / 2, (s.ys.max() + s.ys.min()) / 2, closed = false)) >= NEARLY_ROUND
    }

    /** Whether the point lies inside the line, its ends joined. An overlapping end does no harm. */
    fun holds(s: ShotStroke, x: Float, y: Float): Boolean = abs(turn(s, x, y, closed = true)) > PI

    /** The angle through which the line passes round the point. */
    private fun turn(s: ShotStroke, x: Float, y: Float, closed: Boolean): Double {
        var sum = 0.0
        for (i in 0 until if (closed) s.size else s.size - 1) {
            val j = (i + 1) % s.size
            var step = atan2((s.ys[j] - y).toDouble(), (s.xs[j] - x).toDouble()) - atan2((s.ys[i] - y).toDouble(), (s.xs[i] - x).toDouble())
            if (step > PI) step -= 2 * PI else if (step < -PI) step += 2 * PI
            sum += step
        }
        return sum
    }

    /** The words inside a ring, as runs in reading order. */
    fun inside(units: List<ShotUnit>, s: ShotStroke): List<IntRange> {
        if (!goesRound(s)) return emptyList()
        val runs = ArrayList<IntRange>()
        units.forEachIndexed { i, u ->
            if (!holds(s, (u.rect.left + u.rect.right) / 2f, (u.rect.top + u.rect.bottom) / 2f)) return@forEachIndexed
            val last = runs.lastOrNull()
            if (last != null && last.last == i - 1 && units[i - 1].block == u.block) runs[runs.lastIndex] = last.first..i else runs += i..i
        }
        return runs
    }

    /** What a ring says: the text inside it, and the passage that can lead back to it. */
    class Ring(val mark: ShotMark, val passage: ShotMark?)

    fun ring(units: List<ShotUnit>, s: ShotStroke): Ring? {
        val runs = inside(units, s).ifEmpty { return null }
        val marks = runs.map { ShotMark.of(units, it) }
        val text = buildString {
            runs.forEachIndexed { i, run ->
                if (i > 0) append(if (units[runs[i - 1].last].block == units[run.first].block) " " else "\n")
                append(marks[i].text)
            }
        }
        val longest = runs.indices.maxBy { runs[it].last - runs[it].first }
        // One or two words stand in many places of a page: no passage to go to.
        val passage = marks[longest].takeIf { runs[longest].last - runs[longest].first >= 2 }
        return Ring(ShotMark(text, marks[longest].line, marks[longest].block, marks.flatMap { it.rects }, marks.map { it.paragraph }.distinct().joinToString("\n")), passage)
    }

    private const val EDGE = 0.2f
    private const val SMALLEST = 24f
    private const val NEARLY_ROUND = 300 * PI / 180
}
