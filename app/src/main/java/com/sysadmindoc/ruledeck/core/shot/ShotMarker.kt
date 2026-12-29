package com.sysadmindoc.ruledeck.core.shot

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * The highlight: a swipe of a text marker over each line, its edges uneven as drawn by hand, and the
 * letters under it black. Style 1.5 of the preview 白い熊 chose from (2026-12-27).
 */
object ShotMarker {
    const val DEFAULT_COLOUR = 0xFFFFF000.toInt()
    /** Light blue: beside the yellow it differs in brightness as well as in hue. */
    const val LOOKUP_COLOUR = 0xFF40C4FF.toInt()

    /** Pixels to lay over the picture at [rect]. */
    class Patch(val rect: ShotRect, val pixels: IntArray)

    /**
     * One swipe: for every position along the line, where the ink starts and ends across it.
     * Along = x and across = y for a horizontal line, the other way round for an upright one.
     */
    private class Swipe(val from: Int, val near: FloatArray, val far: FloatArray, val vertical: Boolean, val light: Boolean)

    /**
     * @param lines one rectangle per line, all highlights of the picture together: where two swipes
     *   overlap the letters must be turned over once, not twice
     */
    fun paint(pixels: IntArray, width: Int, height: Int, lines: List<ShotRect>, colour: Int = DEFAULT_COLOUR): List<Patch> =
        paint(width, height, lines, colour) { r ->
            IntArray(r.width * r.height).also { for (y in 0 until r.height) pixels.copyInto(it, y * r.width, (r.top + y) * width + r.left, (r.top + y) * width + r.right) }
        }

    /** @param read the untouched pixels of a rectangle inside the picture, which may be too long to be held as numbers */
    fun paint(width: Int, height: Int, lines: List<ShotRect>, colour: Int, read: (ShotRect) -> IntArray): List<Patch> {
        val swipes = lines.filter { it.width > 0 && it.height > 0 }.map { swipe(it, width, height, read) }
        return swipes.indices.map { patch(swipes, it, width, height, colour, read) }
    }

    private fun ShotRect.inside(width: Int, height: Int) =
        ShotRect(left.coerceIn(0, width), top.coerceIn(0, height), right.coerceIn(0, width), bottom.coerceIn(0, height))

    private fun swipe(r: ShotRect, width: Int, height: Int, read: (ShotRect) -> IntArray): Swipe {
        val vertical = r.height > r.width * 1.3f && r.width > 0
        val start = if (vertical) r.top else r.left
        val end = if (vertical) r.bottom else r.right
        val near = (if (vertical) r.left else r.top) - 2f
        val far = (if (vertical) r.right else r.bottom) + 1f
        // Seeded by the place: the preview in the window and the picture that is saved are the same swipe.
        val random = Random(r.left * 31L + r.top * 7919L + r.right)
        // By the size of the text, so that in small print the end does not run into the next word.
        val reach = min(REACH, max(4, ((far - near) * 0.24f).toInt()))
        val from = start - reach - random.nextInt(0, reach / 3 + 1)
        val to = end + reach + random.nextInt(0, reach / 2 + 1)
        val n = to - from
        val roughNear = wobble(random, n)
        val roughFar = wobble(random, n)
        val middle = (near + far) / 2
        val a = FloatArray(n)
        val b = FloatArray(n)
        for (i in 0 until n) {
            // The tips run to a point within the first and the last few pixels.
            val open = min(1f, min(i + 1, n - i) / TIP)
            a[i] = middle + (near + roughNear[i] - middle) * open
            b[i] = middle + (far + roughFar[i] - middle) * open
        }
        return Swipe(from, a, b, vertical, isLight(r.inside(width, height), read))
    }

    /** Smooth unevenness with a spread of about [AMPLITUDE] pixels. */
    private fun wobble(random: Random, n: Int): FloatArray {
        val knots = FloatArray(n / KNOT + 3) { (random.nextFloat() + random.nextFloat() + random.nextFloat() - 1.5f) * 2f * AMPLITUDE }
        return FloatArray(n) { i ->
            val k = i / KNOT
            val t = (i % KNOT) / KNOT.toFloat()
            val s = t * t * (3 - 2 * t)
            knots[k] * (1 - s) + knots[k + 1] * s
        }
    }

    private fun isLight(r: ShotRect, read: (ShotRect) -> IntArray): Boolean {
        if (r.width <= 0 || r.height <= 0) return false
        val pixels = read(r)
        var light = 0
        var all = 0
        for (y in 0 until r.height step 2) {
            for (x in 0 until r.width step 3) {
                if (brightness(pixels[y * r.width + x]) >= 128) light++
                all++
            }
        }
        return all > 0 && light * 2 >= all
    }

    private fun brightness(p: Int): Int = max((p shr 16) and 0xFF, max((p shr 8) and 0xFF, p and 0xFF))

    private fun coverage(s: Swipe, x: Int, y: Int): Float {
        val along = (if (s.vertical) y else x) - s.from
        if (along < 0 || along >= s.near.size) return 0f
        val across = (if (s.vertical) x else y).toFloat()
        return (min(across + 1, s.far[along]) - max(across, s.near[along])).coerceIn(0f, 1f)
    }

    private fun patch(swipes: List<Swipe>, index: Int, width: Int, height: Int, colour: Int, read: (ShotRect) -> IntArray): Patch {
        val s = swipes[index]
        val n1 = s.near.min().toInt() - 1
        val n2 = s.far.max().toInt() + 2
        val box = if (s.vertical) ShotRect(n1, s.from, n2, s.from + s.near.size) else ShotRect(s.from, n1, s.from + s.near.size, n2)
        val rect = box.inside(width, height)
        val w = max(0, rect.width)
        val h = max(0, rect.height)
        val out = IntArray(w * h)
        if (out.isEmpty()) return Patch(rect, out)
        val pixels = read(rect)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val px = rect.left + x
                val py = rect.top + y
                val under = pixels[y * w + x]
                // All swipes at once, from the untouched picture — so patches may be laid in any order.
                var ink = 0f
                var light = s.light
                for (other in swipes) {
                    val c = coverage(other, px, py)
                    if (c > ink) {
                        ink = c
                        light = other.light
                    }
                }
                out[y * w + x] = if (ink <= 0f) under else blend(under, inked(under, light, colour), ink)
            }
        }
        return Patch(rect, out)
    }

    /** Ground becomes the marker's colour, letters black, whichever of the two was the bright one. */
    private fun inked(p: Int, light: Boolean, colour: Int): Int {
        val b = brightness(p)
        val g = if (light) b else 255 - b
        fun part(shift: Int) = ((colour shr shift) and 0xFF) * g / 255
        return (0xFF shl 24) or (part(16) shl 16) or (part(8) shl 8) or part(0)
    }

    private fun blend(a: Int, b: Int, t: Float): Int {
        if (t >= 1f) return b
        fun part(shift: Int): Int {
            val from = (a shr shift) and 0xFF
            return (from + (((b shr shift) and 0xFF) - from) * t).toInt()
        }
        return (0xFF shl 24) or (part(16) shl 16) or (part(8) shl 8) or part(0)
    }

    private const val REACH = 20
    private const val TIP = 7f
    private const val AMPLITUDE = 2.2f
    private const val KNOT = 34
}
