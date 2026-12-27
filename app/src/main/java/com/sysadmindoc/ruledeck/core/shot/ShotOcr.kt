package com.sysadmindoc.ruledeck.core.shot

import android.content.Context
import com.sysadmindoc.ruledeck.core.ocr.OcrBlock
import com.sysadmindoc.ruledeck.core.ocr.OcrEngine
import com.sysadmindoc.ruledeck.core.ocr.OcrImage
import com.sysadmindoc.ruledeck.core.ocr.OcrModels
import com.sysadmindoc.ruledeck.core.ocr.OcrScript
import com.sysadmindoc.ruledeck.core.ocr.ReadingOrder
import kotlin.math.max
import kotlin.math.min

/**
 * Words read out of the picture itself, for everything no app gives words for: other apps, scans
 * without a text layer, scrollshots, screenshots taken with the keys. Only for the highlight window.
 */
object ShotOcr {

    fun available(context: Context): Boolean =
        SCRIPTS.any { runCatching { OcrModels.ready(context, it, false) }.getOrDefault(false) }

    suspend fun words(context: Context, pixels: IntArray, width: Int, height: Int): List<ShotWord> {
        val scripts = SCRIPTS.filter { runCatching { OcrModels.ready(context, it, false) }.getOrDefault(false) }
        if (scripts.isEmpty()) return emptyList()
        val out = ArrayList<ShotWord>()
        // The detector shrinks what it is given to a fixed size: a long scrollshot goes in piece by piece.
        val piece = max(width * 2, MIN_PIECE)
        var top = 0
        var block = 0
        while (top < height) {
            val bottom = if (height - top < piece * 5 / 4) height else top + piece
            val from = max(0, top - MARGIN)
            val to = min(height, bottom + MARGIN)
            val image = OcrImage(pixels.copyOfRange(from * width, to * width), width, to - from)
            val page = OcrEngine.detect(context, image)
            val answers = scripts.map { OcrEngine.recognise(context, page, it, highAccuracy = false).blocks }
            // Each line keeps the reading of the model that was surer of it.
            val best = answers.flatten().groupBy { it.quad }.values.map(::better)
                .filter { b -> val middle = from + centreY(b); middle >= top && middle < bottom }
            val ordered = ReadingOrder.assemble(
                best.map { ReadingOrder.Candidate(it.text, it.confidence, it.lowestCharacter, it.quad, it.centres) },
                page.vertical,
            ).first
            block = append(out, ordered, from, block)
            top = bottom
        }
        return out
    }

    private fun centreY(b: OcrBlock) = (b.quad.minOf { it.y } + b.quad.maxOf { it.y }) / 2

    private fun better(readings: List<OcrBlock>): OcrBlock =
        // The Latin model turns Japanese into confident nonsense; Japanese read with some confidence wins.
        readings.firstOrNull { b -> b.confidence > 0.75f && b.text.count(ShotWords::isCjk) * 3 > b.text.length }
            ?: readings.maxBy { it.confidence }

    /** Lines become words with places; a wide gap between two lines starts a new paragraph. */
    internal fun append(out: MutableList<ShotWord>, lines: List<OcrBlock>, offset: Int, firstBlock: Int): Int {
        var block = firstBlock
        var last: ShotRect? = null
        lines.forEach { line ->
            val r = ShotRect(
                line.quad.minOf { it.x }.toInt(), line.quad.minOf { it.y }.toInt() + offset,
                line.quad.maxOf { it.x }.toInt() + 1, line.quad.maxOf { it.y }.toInt() + 1 + offset,
            )
            val upright = line.text.length > 1 && r.height >= r.width * OcrImage.VERTICAL_ASPECT
            last?.let { l ->
                val gap = if (upright) l.left - r.right else r.top - l.bottom
                val size = if (upright) min(l.width, r.width) else min(l.height, r.height)
                val other = if (upright) max(l.width, r.width) else max(l.height, r.height)
                if (gap > size * 0.7f || other > size * 1.5f || gap < -size * 3) block++
            } ?: block++
            last = r
            var start = -1
            for (i in 0..line.text.length) {
                val inWord = i < line.text.length && !line.text[i].isWhitespace()
                if (inWord && start < 0) start = i
                if (!inWord && start >= 0) {
                    val a = edge(line, start)
                    val b = edge(line, i)
                    val place = if (upright) {
                        ShotRect(r.left, r.top + (r.height * a).toInt(), r.right, r.top + (r.height * b).toInt())
                    } else {
                        ShotRect(r.left + (r.width * a).toInt(), r.top, r.left + (r.width * b).toInt(), r.bottom)
                    }
                    if (place.width > 0 && place.height > 0) out += ShotWord(line.text.substring(start, i), place, block)
                    start = -1
                }
            }
        }
        return block
    }

    /** The boundary before character [i], 0–1 along the line; beside a space it leans to the letters. */
    private fun edge(line: OcrBlock, i: Int): Float {
        val c = line.centres
        val n = line.text.length
        if (i <= 0) return 0f
        if (i >= n) return 1f
        if (c.size != n) return i / n.toFloat()
        val towards = when {
            line.text[i - 1].isWhitespace() -> 0.6f
            line.text[i].isWhitespace() -> 0.4f
            else -> 0.5f
        }
        return c[i - 1] + (c[i] - c[i - 1]) * towards
    }

    private val SCRIPTS = listOf(OcrScript.JAPANESE, OcrScript.LATIN)
    private const val MIN_PIECE = 2400
    private const val MARGIN = 100
}
