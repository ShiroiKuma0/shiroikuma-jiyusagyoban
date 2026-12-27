package com.sysadmindoc.ruledeck.core.shot

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

/** A rectangle in pixels of the screenshot; right and bottom are exclusive. */
data class ShotRect(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
    val centreX: Int get() = (left + right) / 2
    val centreY: Int get() = (top + bottom) / 2

    fun union(o: ShotRect) = ShotRect(min(left, o.left), min(top, o.top), max(right, o.right), max(bottom, o.bottom))
}

/**
 * One word an app reported through its provider method `screen_state`: `[text,left,top,right,bottom,block]`.
 * [block] numbers the paragraph it stands in.
 */
data class ShotWord(val text: String, val rect: ShotRect, val block: Int)

/**
 * The smallest thing a finger can select: a word, or one character of a Japanese run.
 *
 * @property lead what stands between this unit and the one before it — a space, or nothing
 * @property hyphen a line ends inside the word here, at a hyphen the typesetting put in: joined with
 *   the next unit, the hyphen goes
 */
data class ShotUnit(
    val text: String,
    val rect: ShotRect,
    val block: Int,
    val lead: String,
    val vertical: Boolean = false,
    val hyphen: Boolean = false,
)

/** Words of a screenshot: read, cut into selectable units, and put together again as sentences and lines. */
object ShotWords {

    fun parse(json: String?): List<ShotWord> {
        if (json.isNullOrBlank()) return emptyList()
        val array = runCatching { Json.parseToJsonElement(json) }.getOrNull() as? JsonArray ?: return emptyList()
        return array.mapNotNull { entry ->
            val w = entry as? JsonArray ?: return@mapNotNull null
            if (w.size < 5) return@mapNotNull null
            fun number(i: Int) = (w.getOrNull(i) as? JsonPrimitive)?.doubleOrNull?.toInt()
            val text = (w[0] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
            val rect = ShotRect(
                number(1) ?: return@mapNotNull null,
                number(2) ?: return@mapNotNull null,
                number(3) ?: return@mapNotNull null,
                number(4) ?: return@mapNotNull null,
            )
            if (text.isEmpty() || rect.width <= 0 || rect.height <= 0) null
            else ShotWord(text, rect, number(5) ?: 0)
        }
    }

    fun toJson(words: List<ShotWord>): String = buildJsonArray {
        words.forEach { w ->
            add(
                buildJsonArray {
                    add(w.text)
                    add(w.rect.left)
                    add(w.rect.top)
                    add(w.rect.right)
                    add(w.rect.bottom)
                    add(w.block)
                },
            )
        }
    }.toString()

    /** Han, kana and their punctuation: written without spaces, so every character is its own unit. */
    fun isCjk(c: Char): Boolean = c in '\u3000'..'\u30FF' || c in '\u3400'..'\u4DBF' || c in '\u4E00'..'\u9FFF' ||
        c in '\uF900'..'\uFAFF' || c in '\uFF00'..'\uFFEF' || c in '\u31F0'..'\u31FF'

    /**
     * @param printed the text is set like a book (EPUB, PDF, recognised print): a hyphen at the end of a
     *   line belongs to the line break. On a web page it is part of the word and stays.
     */
    fun units(words: List<ShotWord>, printed: Boolean = true): List<ShotUnit> {
        val out = ArrayList<ShotUnit>(words.size)
        words.forEachIndexed { i, word ->
            val previous = out.lastOrNull()
            val before = words.getOrNull(i - 1)
            val lead = when {
                previous == null || before == null -> ""
                touches(before, word) || belongsTogether(before.text, word.text) -> ""
                !printed && continuesAfterHyphen(before, word) -> ""
                isCjk(previous.text.last()) || isCjk(word.text.first()) -> if (previous.block == word.block) "" else " "
                else -> " "
            }
            if (word.text.length > 1 && word.text.any(::isCjk)) {
                out += splitRun(word, lead)
            } else {
                val next = words.getOrNull(i + 1)
                val hyphen = next != null && continuesAfterHyphen(word, next) &&
                    (printed || word.text.last() == SOFT_HYPHEN)
                out += ShotUnit(word.text, word.rect, word.block, lead, hyphen = hyphen)
            }
        }
        return out
    }

    /** Pieces of one word, or a word and its punctuation: some PDFs and marked-up pages report them apart. */
    private fun touches(a: ShotWord, b: ShotWord): Boolean =
        a.block == b.block && sameRow(a.rect, b.rect) &&
            b.rect.left - a.rect.right in -a.rect.height / 2..(min(a.rect.height, b.rect.height) * TOUCH_GAP).toInt()

    /** Punctuation some PDFs report as a word of its own, or cut off with the end of a word (“you ’ll”). */
    private fun belongsTogether(a: String, b: String): Boolean = when {
        b.all { it in TRAILING } -> true
        b[0] == '’' && (b.length == 1 || b[1].isLowerCase()) && a.last().isLetter() -> true
        a == "’" && b.length <= 2 && b.all { it.isLowerCase() } -> true
        a.all { it in LEADING } -> true
        else -> false
    }

    private fun continuesAfterHyphen(a: ShotWord, b: ShotWord): Boolean =
        a.text.length > 1 && a.text.last() in HYPHENS && b.text.first().isLowerCase() && !sameRow(a.rect, b.rect)

    /** A run with Japanese in it, cut into characters; the places are shared out along the run. */
    private fun splitRun(word: ShotWord, lead: String): List<ShotUnit> {
        val weights = word.text.map { if (isCjk(it)) 1f else 0.55f }
        val total = weights.sum()
        val r = word.rect
        val vertical = r.height > r.width * 1.3f
        val out = ArrayList<ShotUnit>(word.text.length)
        var at = 0f
        var pendingLead = lead
        word.text.forEachIndexed { i, c ->
            val from = at / total
            at += weights[i]
            val to = at / total
            if (c.isWhitespace()) {
                pendingLead = " "
                return@forEachIndexed
            }
            val rect = if (vertical) {
                ShotRect(r.left, r.top + (r.height * from).toInt(), r.right, r.top + (r.height * to).toInt())
            } else {
                ShotRect(r.left + (r.width * from).toInt(), r.top, r.left + (r.width * to).toInt(), r.bottom)
            }
            // A Latin word inside the run stays one unit: nobody selects half of it.
            val last = out.lastOrNull()
            if (last != null && pendingLead.isEmpty() && !isCjk(c) && !isCjk(last.text.last())) {
                out[out.lastIndex] = last.copy(text = last.text + c, rect = last.rect.union(rect))
            } else {
                out += ShotUnit(c.toString(), rect, word.block, pendingLead, vertical)
            }
            pendingLead = ""
        }
        return out
    }

    private fun sameRow(a: ShotRect, b: ShotRect): Boolean {
        val overlap = min(a.bottom, b.bottom) - max(a.top, b.top)
        return overlap > min(a.height, b.height) * 0.5f
    }

    /** The unit under the finger, or the nearest one within [reach] pixels; -1 for none. */
    fun at(units: List<ShotUnit>, x: Int, y: Int, reach: Int): Int {
        var best = -1
        var bestDistance = Long.MAX_VALUE
        units.forEachIndexed { i, u ->
            val dx = max(0, max(u.rect.left - x, x - u.rect.right)).toLong()
            val dy = max(0, max(u.rect.top - y, y - u.rect.bottom)).toLong()
            // Line boxes overlap: among those that hold the point, the one whose middle is nearer wins.
            val distance = (dx * dx + dy * dy) * 1000 + abs(u.rect.centreY - y)
            if (distance < bestDistance) {
                bestDistance = distance
                best = i
            }
        }
        return if (best >= 0 && bestDistance / 1000 <= reach.toLong() * reach) best else -1
    }

    /** The sentence around the unit [index]. */
    fun sentenceAt(units: List<ShotUnit>, index: Int): IntRange {
        var first = index
        while (first > 0 && !endsAt(units, first - 1)) first--
        var last = index
        while (last < units.lastIndex && !endsAt(units, last)) last++
        return first..last
    }

    /** Whether a sentence ends with the unit [i]. */
    private fun endsAt(units: List<ShotUnit>, i: Int): Boolean {
        val next = units.getOrNull(i + 1) ?: return true
        // The closing 」 after 。 is a unit of its own and still belongs to the sentence.
        if (next.lead.isEmpty() && next.text.all { it in CLOSERS }) return false
        var k = i
        while (k > 0 && units[k].text.all { it in CLOSERS } && units[k].lead.isEmpty()) k--
        val bare = units[k].text.trimEnd { it in CLOSERS }
        val startsLower = next.text.trimStart { it in OPENERS }.firstOrNull()?.isLowerCase() == true
        val lastChar = bare.lastOrNull()
        if (lastChar != null && lastChar in CJK_ENDS) return true
        val ends = lastChar != null && lastChar in ENDS && !startsLower && !isAbbreviation(bare)
        if (ends) return true
        if (next.block == units[i].block || units[i].hyphen) return false
        // A new paragraph ends the sentence — unless it plainly goes on: the paragraphs of a PDF are a
        // guess from the line spacing, and may cut one in two.
        return !(startsLower || lastChar == ',')
    }

    private fun isAbbreviation(word: String): Boolean {
        if (!word.endsWith('.')) return false
        val stem = word.dropLast(1).trimStart { it in OPENERS }
        if (stem.length == 1 && stem[0].isUpperCase()) return true
        return stem.lowercase() in ABBREVIATIONS
    }

    /** The text of a selection: single spaces, words broken over two lines whole again. */
    fun text(units: List<ShotUnit>, range: IntRange): String = buildString {
        for (i in range) {
            val u = units[i]
            val brokenBefore = i > range.first && units[i - 1].hyphen
            if (i > range.first && !brokenBefore) append(u.lead)
            append(if (u.hyphen && i < range.last) u.text.dropLast(1) else u.text)
        }
    }

    /** The text of the paragraphs [range] stands in; of a very long one only what is near. */
    fun paragraph(units: List<ShotUnit>, range: IntRange): String {
        var first = range.first
        var room = AROUND
        while (first > 0 && units[first - 1].block == units[range.first].block && room > 0) room -= units[--first].text.length + 1
        var last = range.last
        room = AROUND
        while (last < units.lastIndex && units[last + 1].block == units[range.last].block && room > 0) room -= units[++last].text.length + 1
        return text(units, first..last)
    }

    /** Characters kept on each side of a highlight. */
    private const val AROUND = 1500

    /** Everything on the screen as text, one line per paragraph. */
    fun fullText(units: List<ShotUnit>): String {
        if (units.isEmpty()) return ""
        val out = StringBuilder()
        var start = 0
        for (i in units.indices) {
            if (i == units.lastIndex || units[i + 1].block != units[i].block) {
                if (out.isNotEmpty()) out.append('\n')
                out.append(text(units, start..i))
                start = i + 1
            }
        }
        return out.toString()
    }

    /** One rectangle per line (or upright column) of the selection, in reading order. */
    fun lines(units: List<ShotUnit>, range: IntRange): List<ShotRect> {
        val out = ArrayList<ShotRect>()
        var vertical = false
        for (i in range) {
            val u = units[i]
            val last = out.lastOrNull()
            val joins = last != null && u.vertical == vertical && if (u.vertical) {
                min(last.right, u.rect.right) - max(last.left, u.rect.left) > min(last.width, u.rect.width) * 0.5f &&
                    u.rect.top >= last.top
            } else {
                sameRow(last, u.rect) && u.rect.left >= last.left && u.rect.left - last.right < last.height * 4
            }
            if (joins) out[out.lastIndex] = last!!.union(u.rect) else out += u.rect
            vertical = u.vertical
        }
        return out
    }

    private const val SOFT_HYPHEN = '\u00AD'
    private const val HYPHENS = "-\u2010\u00AD"
    private const val TOUCH_GAP = 0.06f
    private const val TRAILING = ".,;:!?…)]”"
    private const val LEADING = "([“„"
    private const val ENDS = ".!?…"
    private const val CJK_ENDS = "。！？．"
    private const val CLOSERS = "\"'”’“»«)]}」』）】〉》›"
    private const val OPENERS = "\"'„‚“‘«»([{「『（【〈《‹"

    private val ABBREVIATIONS = setOf(
        "mr", "mrs", "ms", "dr", "st", "prof", "no", "vs", "etc", "e.g", "i.e", "cf", "vol", "pp", "ed", "jr", "sr",
        "tzv", "např", "tj", "mj", "sv", "čl", "str", "č", "ing", "mgr", "mudr", "judr", "phdr", "rndr", "bc", "doc",
        "gen", "plk", "kpt", "atd", "apod", "resp", "tzn", "popř", "ap", "odst", "roč",
    )
}
