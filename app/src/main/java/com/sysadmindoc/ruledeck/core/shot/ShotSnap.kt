package com.sysadmindoc.ruledeck.core.shot

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** Brightness of a screenshot, one byte (0–255) per pixel. */
class ShotGray(val values: ByteArray, val width: Int, val height: Int) {
    init {
        require(values.size == width * height) { "values ${values.size} != ${width}x$height" }
    }

    operator fun get(x: Int, y: Int): Int = values[y * width + x].toInt() and 0xFF

    /** The commonest brightness — the ground of a page of text. */
    val ground: Int by lazy {
        val histogram = IntArray(256)
        var i = 0
        while (i < values.size) {
            histogram[values[i].toInt() and 0xFF]++
            i += 7
        }
        var half = histogram.sum() / 2
        var level = 0
        while (level < 255) {
            half -= histogram[level]
            if (half <= 0) break
            level++
        }
        level
    }

    fun isInk(x: Int, y: Int): Boolean = abs(get(x, y) - ground) > INK_CONTRAST

    companion object {
        const val INK_CONTRAST = 70

        fun of(pixels: IntArray, width: Int, height: Int): ShotGray {
            val out = ByteArray(width * height)
            for (i in out.indices) {
                val p = pixels[i]
                out[i] = ((((p shr 16) and 0xFF) * 77 + ((p shr 8) and 0xFF) * 150 + (p and 0xFF) * 29) shr 8).toByte()
            }
            return ShotGray(out, width, height)
        }
    }
}

/**
 * Moves reported word places onto the printed letters.
 *
 * A scanned book carries an invisible text layer that never fits the print: measured on one page about
 * 16 px too high throughout, and up to about 20 px off sideways, differently for every word. The words
 * are right, only their places are not. The picture itself tells where they belong: a printed line is a
 * band full of ink near the reported one, and a line of n words has n−1 gaps wider than all others.
 *
 * Where the picture does not say so clearly, the app's own places are kept.
 */
object ShotSnap {

    /** Whether the places miss the letters: their edges cut through ink in a good part of the words. */
    fun misses(words: List<ShotWord>, gray: ShotGray): Boolean {
        val seen = words.filter { inside(it.rect, gray) && it.text.length > 1 }
        if (seen.size < MIN_WORDS) return false
        return seen.count { cutsInk(it.rect, gray) } > seen.size * CUT_SHARE
    }

    fun cutShare(words: List<ShotWord>, gray: ShotGray): Float {
        val seen = words.filter { inside(it.rect, gray) && it.text.length > 1 }
        return if (seen.isEmpty()) 0f else seen.count { cutsInk(it.rect, gray) }.toFloat() / seen.size
    }

    private fun inside(r: ShotRect, g: ShotGray) = r.left >= 2 && r.top >= 0 && r.right <= g.width - 2 && r.bottom <= g.height

    /** Ink runs unbroken across the left or the right edge. */
    private fun cutsInk(r: ShotRect, g: ShotGray): Boolean {
        fun crossed(x: Int) = (r.top until r.bottom).count { y -> g.isInk(x - 1, y) && g.isInk(x, y) && g.isInk(x + 1, y) } >= 3
        return crossed(r.left - 1) || crossed(r.right)
    }

    fun snap(words: List<ShotWord>, gray: ShotGray): List<ShotWord> {
        val out = words.toMutableList()
        rows(words).forEach { row -> snapRow(row, words, gray, out) }
        return out
    }

    /** Words of one printed line within one paragraph, left to right. Columns are different paragraphs. */
    private fun rows(words: List<ShotWord>): List<List<Int>> {
        val out = ArrayList<MutableList<Int>>()
        words.indices.groupBy { words[it].block }.values.forEach { block ->
            block.sortedBy { words[it].rect.centreY }.forEach { i ->
                val current = out.lastOrNull()?.takeIf { words[it.first()].block == words[i].block }
                val centre = current?.map { words[it].rect.centreY }?.average()
                if (centre != null && abs(words[i].rect.centreY - centre) < words[i].rect.height * 0.45) current += i
                else out += mutableListOf(i)
            }
        }
        return out.map { row -> row.sortedBy { words[it].rect.left } }
    }

    private fun snapRow(row: List<Int>, words: List<ShotWord>, g: ShotGray, out: MutableList<ShotWord>) {
        val rects = row.map { words[it].rect }
        val height = rects.map { it.height }.sorted()[rects.size / 2]
        val centre = rects.map { it.centreY }.average()
        val left = max(0, rects.minOf { it.left } - height / 2)
        val right = min(g.width, rects.maxOf { it.right } + height)
        if (height < 8 || right <= left) return

        // The band of about half a line's height that holds the most ink, no further than half a line away.
        val core = max(3, (height * 0.45).toInt())
        val from = max(0, (centre - height * 0.5).toInt())
        val to = min(g.height - core, (centre + height * 0.5).toInt())
        if (to <= from) return
        val ink = IntArray(to + core - from) { dy -> (left until right).count { g.isInk(it, from + dy) } }
        var sum = (0 until core).sumOf { ink[it] }
        var best = sum
        var bestTop = from
        for (top in from + 1..to) {
            sum += ink[top + core - 1 - from] - ink[top - 1 - from]
            if (sum > best) {
                best = sum
                bestTop = top
            }
        }
        if (best == 0) return
        val top = max(0, bestTop - (height * 0.28).toInt())
        val bottom = min(g.height, bestTop + core + (height * 0.24).toInt())

        val bandTop = max(0, bestTop - (height * 0.15).toInt())
        val bandBottom = min(g.height, bestTop + core + (height * 0.12).toInt())
        val columns = (left until right).filter { x -> (bandTop until bandBottom).any { g.isInk(x, it) } }
        if (columns.size < 2) return
        val gaps = (0 until columns.lastIndex).map { (columns[it + 1] - columns[it]) to it }.sortedByDescending { it.first }
        val n = row.size
        if (n > 1) {
            if (gaps.size < n) return
            // Clear means: the narrowest gap between words is well wider than the widest one inside a word.
            if (gaps[n - 2].first < gaps[n - 1].first * CLEAR_GAP) return
        }
        val cuts = gaps.take(n - 1).map { it.second }.sorted()
        val starts = listOf(0) + cuts.map { it + 1 }
        val ends = cuts + columns.lastIndex
        val moved = row.indices.map { ShotRect(columns[starts[it]], top, columns[ends[it]] + 1, bottom) }
        // A word that would travel further than about its own line's height belongs to another count.
        if (row.indices.any { abs(moved[it].centreX - rects[it].centreX) > height * 1.6 }) return
        row.forEachIndexed { k, i -> out[i] = words[i].copy(rect = moved[k]) }
    }

    private const val MIN_WORDS = 8
    private const val CUT_SHARE = 0.25f
    private const val CLEAR_GAP = 1.35f
}
