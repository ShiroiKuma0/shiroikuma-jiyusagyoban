package com.sysadmindoc.ruledeck.core.shot

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlin.math.abs

/** What the app in front said about its screen at the moment of the screenshot (`screen_state`). */
@Serializable
data class ShotContext(
    val at: Long,
    val app: String,
    val label: String = "",
    /** page, article, book, place (a spot on a map) or none. */
    val kind: String = NONE,
    val url: String = "",
    val title: String = "",
    val author: String = "",
    /** A private tab: nothing but that is known, and nothing is read from the picture either. */
    val private: Boolean = false,
    val book: Map<String, String> = emptyMap(),
    val chapterTitle: String = "",
    /** The answer's `words` and `blocks`, as they came. */
    val words: String = "",
    val blocks: String = "",
    val screenWidth: Int = 0,
    val screenHeight: Int = 0,
    val playing: ShotPlaying? = null,
    /** What else the app said: [EXTRA_KEYS]. */
    val extra: Map<String, String> = emptyMap(),
) {
    /** Word places hold only on a picture of the whole screen, not on a scrollshot or a cut-out. */
    fun fits(width: Int, height: Int) = words.length > 2 && isWhole(width, height)

    /** The folded cover screen of the Mate XT can give its height 105 px short of what a screenshot has. */
    fun isWhole(width: Int, height: Int) = width == screenWidth && abs(height - screenHeight) <= 120

    companion object {
        const val NONE = "none"
        const val PAGE = "page"
        const val ARTICLE = "article"
        const val BOOK = "book"
        const val PLACE = "place"

        /** An entry of a dictionary: `title` is the headword, `reading` and `entry_kind` (word, kanji) tell the rest. */
        const val ENTRY = "entry"
        const val VIDEO = "video"
        const val CONVERSATION = "conversation"
        const val KANJI = "kanji"

        /** One day of a picture diary: `date` is that day (`2019-08-14`), `title` its caption, `page` the picture of several. */
        const val DAY = "day"

        /**
         * `language` of the book or page; `reading` and `entry_kind` of a dictionary entry; `from_link`,
         * `from_title`, `from_text` and `from_app` — where the word was met, when it was looked up from there;
         * `date` and `page` of a [DAY].
         */
        val EXTRA_KEYS = listOf("language", "reading", "entry_kind", "from_link", "from_title", "from_text", "from_app", "date", "page")
    }
}

/** One highlight, as selected in the window. */
@Serializable
data class ShotMark(
    val text: String, val line: String, val block: Int, val rects: List<List<Int>>, val paragraph: String = "",
    /** [QUOTE], or [LOOKUP] for what is to be looked up later; each has its marker colour. */
    val kind: Int = QUOTE,
) {
    fun shotRects() = rects.map { ShotRect(it[0], it[1], it[2], it[3]) }

    companion object {
        const val QUOTE = 0
        const val LOOKUP = 1
        val KIND_NAMES = listOf("quote", "lookup")

        fun of(units: List<ShotUnit>, range: IntRange, kind: Int = QUOTE) = ShotMark(
            kind = kind,
            text = ShotWords.text(units, range),
            line = ShotLink.searchLine(units, range),
            block = units[range.first].block,
            rects = ShotWords.lines(units, range).map { listOf(it.left, it.top, it.right, it.bottom) },
            paragraph = ShotWords.paragraph(units, range),
        )
    }
}

object ShotMatch {
    /** The context that belongs to a picture of [app] taken at [at]; a scrollshot is saved long after its start. */
    fun find(contexts: List<ShotContext>, app: String?, at: Long, wholeScreen: Boolean): ShotContext? {
        val late = if (wholeScreen) NEAR_MS else SCROLL_MS
        return contexts.filter { (app == null || it.app == app) && at - it.at in -NEAR_MS..late }.minByOrNull { abs(it.at - at) }
    }

    private const val NEAR_MS = 8_000L
    private const val SCROLL_MS = 180_000L
}

/** Links that lead back to where a screenshot was taken. */
object ShotLink {
    const val KAKO = "shiroikuma.kako"
    const val BOOKS = "shiroikuma.shosekietsuran"
    private val PLACE = Regex("""geo:-?\d{1,2}(\.\d+)?,-?\d{1,3}(\.\d+)?(\?z=\d{1,2}(\.\d+)?)?""")

    fun of(context: ShotContext, mark: ShotMark?): String? = when {
        context.private -> null
        context.kind == ShotContext.BOOK -> book(context, mark)
        context.kind in OWN -> context.url.takeIf(::isAppLink)
        context.url.startsWith("http://") || context.url.startsWith("https://") -> page(context.url, mark?.text)
        isPlace(context) -> context.url
        else -> null
    }

    fun openWith(context: ShotContext): String? = when {
        context.private -> null
        context.kind == ShotContext.BOOK -> BOOKS
        context.kind in OWN -> context.app.takeIf { isAppLink(context.url) }
        isPlace(context) -> context.app
        context.url.startsWith("http://") || context.url.startsWith("https://") -> KAKO
        else -> null
    }

    /** An entry, a video at its second, a conversation: the app that was asked gives the link, and opens it again itself. */
    private val OWN = setOf(ShotContext.ENTRY, ShotContext.VIDEO, ShotContext.CONVERSATION, ShotContext.DAY)
    private val APP_LINK = Regex("""[a-z][a-z0-9+.\-]{1,40}:[^\s<>"]{1,4000}""")
    private val NEVER = setOf("file", "content", "javascript", "intent", "data", "android-app")

    fun isAppLink(url: String): Boolean = APP_LINK.matches(url) && url.substringBefore(':') !in NEVER

    /** `geo:50.08804,14.42076?z=17` — the map that was asked opens it again itself. */
    private fun isPlace(context: ShotContext) = context.kind == ShotContext.PLACE && PLACE.matches(context.url)

    /** The page with a text fragment: the browser goes to the highlighted passage and marks it. */
    fun page(url: String, quote: String?): String {
        val text = quote?.trim().orEmpty()
        if (text.isEmpty()) return url
        val cjk = text.count(ShotWords::isCjk) * 2 > text.length
        val words = text.split(' ').filter { it.isNotEmpty() }
        val directive = when {
            // A long passage is named by its beginning and its end; it may run over paragraphs.
            cjk && text.length > 40 -> "${encode(text.take(14))},${encode(text.takeLast(14))}"
            !cjk && words.size > 14 -> "${encode(words.take(6).joinToString(" "))},${encode(words.takeLast(6).joinToString(" "))}"
            else -> encode(text)
        }
        val base = url.substringBefore(":~:")
        return if ('#' in base) "$base:~:text=$directive" else "$base#:~:text=$directive"
    }

    fun book(context: ShotContext, mark: ShotMark?): String? {
        val id = context.book["book_id"]?.ifEmpty { null } ?: return null
        val here = context.book.toMutableMap()
        // A highlight has a place of its own: that of its paragraph.
        mark?.let { place(context.blocks, it.block) }?.forEach { (key, value) -> here[key] = value }
        val parameters = listOf(
            "book" to id,
            "type" to here["type"],
            "file" to here["file"],
            "title" to context.title,
            "chapter" to here["chapter"],
            "cfi" to here["cfi"],
            "block" to here["block_index"],
            "offset" to here["char_offset"],
            "page" to here["page"],
            "progress" to here["progress"].takeIf { mark == null },
            "quote" to mark?.text?.let(::shorten),
            "line" to mark?.line,
        )
        return "shiroikuma-shosekietsuran://open?" +
            parameters.filter { !it.second.isNullOrEmpty() }.joinToString("&") { "${it.first}=${encode(it.second!!)}" }
    }

    /** `blocks`: paragraph number → [cfi, block_index, char_offset, chapter] in an EPUB, [page] in a PDF. */
    private fun place(blocks: String, block: Int): Map<String, String> {
        val all = runCatching { Json.parseToJsonElement(blocks) }.getOrNull() as? JsonObject ?: return emptyMap()
        val entry = (all[block.toString()] as? JsonArray)?.map { (it as? JsonPrimitive)?.contentOrNull.orEmpty() } ?: return emptyMap()
        return if (entry.size == 1) mapOf("page" to entry[0])
        else listOf("cfi", "block_index", "char_offset", "chapter").zip(entry).filter { it.second.isNotEmpty() }.toMap()
    }

    private fun shorten(text: String): String =
        if (text.length <= QUOTE_LENGTH) text else text.take(QUOTE_LENGTH).substringBeforeLast(' ')

    /**
     * What 書籍閲覧 gives its reader to search for: whole words of one printed line, because that search
     * does not run over the end of a line. The first line with three of them, else the fullest one.
     */
    fun searchLine(units: List<ShotUnit>, range: IntRange): String {
        val pieces = ArrayList<MutableList<Int>>()
        for (i in range) {
            val previous = pieces.lastOrNull()?.last()
            val same = previous != null && ShotWords.lines(units, previous..i).size == 1
            if (same) pieces.last() += i else pieces += mutableListOf(i)
        }
        val lines = pieces.map { piece ->
            piece.filter { !units[it].hyphen && !(it > 0 && units[it - 1].hyphen) }
        }.filter { it.isNotEmpty() }
        val chosen = lines.firstOrNull { it.size >= 3 } ?: lines.maxByOrNull { line -> line.sumOf { units[it].text.length } } ?: return ""
        // Dropped word halves stand only at the ends of a line, so what is left is one piece.
        return ShotWords.text(units, chosen.first()..chosen.last())
    }

    fun encode(text: String): String = buildString {
        text.toByteArray().forEach { b ->
            val c = b.toInt() and 0xFF
            if (c < 128 && (c.toChar().isLetterOrDigit() || c.toChar() in "._~")) append(c.toChar())
            else append('%').append("0123456789ABCDEF"[c shr 4]).append("0123456789ABCDEF"[c and 15])
        }
    }

    private const val QUOTE_LENGTH = 300
}
