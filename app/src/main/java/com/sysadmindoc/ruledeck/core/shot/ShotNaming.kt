package com.sysadmindoc.ruledeck.core.shot

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The name of a filed screenshot (白い熊, 2026-12-29):
 *
 *     2026-12-29_14-30-05; “The mass of men lead lives of quiet desperation.”; Walden; Thoreau -- [06][277].webp
 *     2026-12-29_14-30-05 mobilmania.cz -- [06][277] [76].webp
 *
 * The date-time, then what it shows, then “ -- ” and the tags. A quote stands in the quotation marks of
 * its language and is joined to book and author by “; ”; a name without a quote has a space after the
 * date-time, because “; ” stands only where it separates parts. The tags are never cut: the title loses
 * its subtitle, the author keeps the last name, and the quote gets whatever room is left.
 */
object ShotNaming {
    /** What a file system holds in one name, in bytes. */
    const val LIMIT = 255

    /** The longest extension, and room for “_12” where a name is taken. */
    private const val RESERVED = 5 + 4
    private const val TITLE_BYTES = 60
    private const val AUTHOR_BYTES = 48
    private const val SUBJECT_BYTES = 90
    private const val ELLIPSIS = "…"

    /** The least a quote is worth showing; below that the name does without it. */
    private const val LEAST_QUOTE = 16

    fun stamp(at: Long): String = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date(at))

    fun name(at: Long, facts: ShotFacts, appLabel: String, quote: String?, tags: List<String>, room: Int = LIMIT - RESERVED): String {
        val stamp = day(facts) ?: stamp(at)
        val subject = subject(facts, appLabel)
        var tagPart = tagPart(tags)
        // Tags are kept whole; only a list that alone would fill the name loses its last ones.
        var kept = tags
        while (bytes(stamp) + bytes(tagPart) > room - 24 && kept.isNotEmpty()) {
            kept = kept.dropLast(1)
            tagPart = tagPart(kept)
        }
        val text = clean(quote.orEmpty())
        if (text.isNotEmpty()) {
            val (open, close) = marks(facts.language, text)
            val tail = (if (subject.isEmpty()) "" else "; $subject") + tagPart
            val left = room - bytes(stamp) - 2 - bytes(open) - bytes(close) - bytes(tail)
            if (left >= minOf(LEAST_QUOTE, bytes(text))) return "$stamp; $open${cut(text, left)}$close$tail".trimEnd('.', ' ')
        }
        val left = room - bytes(stamp) - 1 - bytes(tagPart)
        val shown = cut(subject, left)
        return (if (shown.isEmpty()) stamp + tagPart else "$stamp $shown$tagPart").trimEnd('.', ' ')
    }

    /**
     * A day of a picture diary is named by that day, not by the moment it was looked at (白い熊, 2027-01-02):
     * `2019-08-14`, and `2019-08-14_2` for the second picture of the day.
     */
    fun day(facts: ShotFacts): String? {
        if (facts.kind != ShotContext.DAY || !DAY.matches(facts.date)) return null
        val page = facts.page.trim().toIntOrNull()?.takeIf { it in 2..9999 }
        return if (page == null) facts.date else "${facts.date}_$page"
    }

    private val DAY = Regex("""\d{4}-\d{2}-\d{2}""")

    /** What the picture shows, in one piece: book and author, the site, the entry, the place or the app. */
    fun subject(facts: ShotFacts, appLabel: String): String = when {
        facts.kind == ShotContext.BOOK && facts.title.isNotEmpty() ->
            listOf(cut(mainTitle(clean(facts.title)), TITLE_BYTES), cut(lastNames(clean(facts.author)), AUTHOR_BYTES)).filter { it.isNotEmpty() }.joinToString("; ")
        facts.kind == ShotContext.ENTRY && facts.title.isNotEmpty() ->
            cut(clean(facts.title), TITLE_BYTES) + when {
                facts.detail == ShotContext.KANJI -> "【漢字】"
                facts.reading.isNotEmpty() && facts.reading != facts.title -> "【${cut(clean(facts.reading), TITLE_BYTES)}】"
                else -> ""
            }
        // A video and a conversation are known by their title; the site of a video's address says nothing.
        facts.kind in NAMED && facts.title.isNotEmpty() -> cut(clean(facts.title), SUBJECT_BYTES)
        facts.site.isNotEmpty() -> cut(clean(facts.site), SUBJECT_BYTES)
        facts.kind == ShotContext.PLACE && facts.title.isNotEmpty() -> cut(clean(facts.title), SUBJECT_BYTES)
        else -> cut(clean(appLabel.ifEmpty { facts.app }), SUBJECT_BYTES)
    }

    private val NAMED = setOf(ShotContext.VIDEO, ShotContext.CONVERSATION, ShotContext.DAY)

    fun tagPart(tags: List<String>): String = if (tags.isEmpty()) "" else " -- " + tags.joinToString(" ")

    /** The quotation marks of a language; without one, of the script the text is written in. */
    fun marks(language: String, sample: String): Pair<String, String> = when (language.trim().lowercase().take(2).ifEmpty { guess(sample) }) {
        "ja", "zh" -> "「" to "」"
        "cs", "de", "sk" -> "„" to "“"
        "fr", "ru", "uk", "be" -> "«" to "»"
        else -> "“" to "”"
    }

    private fun guess(text: String): String {
        val letters = text.count { it.isLetter() }.coerceAtLeast(1)
        return when {
            text.count { ShotWords.isCjk(it) && it.isLetter() } * 3 > letters -> "ja"
            text.count { it in '\u0400'..'\u04FF' } * 2 > letters -> "ru"
            text.any { it in "ěščřžůťďňĚŠČŘŽŮŤĎŇ" } -> "cs"
            text.any { it in "ßäöüÄÖÜ" } -> "de"
            text.any { it in "œçèêàùâîôûëïŒÇÈÊÀÙ" } -> "fr"
            else -> "en"
        }
    }

    /** A title without its subtitle. */
    fun mainTitle(title: String): String {
        val at = SUBTITLE.mapNotNull { mark -> title.indexOf(mark).takeIf { it > 0 } }.minOrNull() ?: return title
        return title.substring(0, at).trim().ifEmpty { title }
    }

    // “：” is what [clean] makes of a colon, “_ ” what the library writes for one. A colon inside a word is none.
    private val SUBTITLE = listOf("： ", " – ", " — ", " - ", "_ ")

    /** The last name of each author: “Henry David Thoreau” → “Thoreau”, “Heřman Prokop & Jindřich Čáp” → “Prokop & Čáp”. */
    fun lastNames(authors: String): String {
        val text = authors.trim()
        if (text.isEmpty()) return ""
        // “Thoreau, Henry David” is one author, last name first.
        if (text.count { it == ',' } == 1 && AND.none { it in text } && text.substringAfter(',').trim().split(' ').size <= 3 &&
            text.substringBefore(',').trim().split(' ').size <= 2
        ) return text.substringBefore(',').trim()
        return text.split(*AND.toTypedArray(), ",", ";").map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" & ", transform = ::lastName)
    }

    private val AND = listOf(" & ", " and ", " a ", " und ", " et ", " и ")
    private val PARTICLES = setOf("de", "del", "della", "der", "den", "des", "di", "da", "do", "dos", "du", "la", "le", "van", "von", "ten", "ter", "bin", "ibn", "al", "el", "zu")
    private val SUFFIXES = setOf("jr", "jr.", "sr", "sr.", "ii", "iii", "iv", "phd", "ph.d.", "md", "m.d.")

    private fun lastName(author: String): String {
        var words = author.split(' ').filter { it.isNotEmpty() }
        // A name written without Latin letters keeps its order and is kept whole; so is a single word.
        if (words.size < 2 || author.none { it in 'A'..'Z' || it in 'a'..'z' || it in '\u00C0'..'\u024F' || it in '\u0400'..'\u04FF' }) return author
        while (words.size > 1 && words.last().lowercase() in SUFFIXES) words = words.dropLast(1)
        var first = words.size - 1
        while (first > 0 && words[first - 1].lowercase() in PARTICLES && words[first - 1][0].isLowerCase()) first--
        return words.drop(first).joinToString(" ")
    }

    /**
     * Without what a name cannot hold. A character Android refuses becomes its full-width twin, so that a
     * question keeps its mark; “ -- ” may stand only before the tags.
     */
    fun clean(text: String): String = buildString(text.length) {
        text.forEach { c ->
            append(
                when {
                    c.isISOControl() -> ' '
                    else -> FULL_WIDTH[c] ?: c
                },
            )
        }
    }.replace(Regex("\\s+"), " ").replace(" -- ", " – ").trim().trimStart('.')

    private val FULL_WIDTH = mapOf(
        '/' to '／', '\\' to '＼', ':' to '：', '*' to '＊', '?' to '？', '"' to '＂', '<' to '＜', '>' to '＞', '|' to '｜',
    )

    fun bytes(text: String): Int = text.toByteArray(Charsets.UTF_8).size

    /** [text] in at most [most] bytes: cut after a whole word where there are words, and ended with “…”. */
    fun cut(text: String, most: Int): String {
        if (bytes(text) <= most) return text
        val room = most - bytes(ELLIPSIS)
        if (room <= 0) return ""
        var end = 0
        var used = 0
        while (end < text.length) {
            val step = Character.charCount(text.codePointAt(end))
            val size = bytes(text.substring(end, end + step))
            if (used + size > room) break
            used += size
            end += step
        }
        val head = text.substring(0, end)
        // Back to the last space, unless that would give up more than a third of it.
        val space = head.lastIndexOf(' ')
        val whole = if (space > head.length * 2 / 3) head.substring(0, space) else head
        return whole.trimEnd(' ', ',', ';', '；', '、', '-', '–', '—') + ELLIPSIS
    }
}

/**
 * A filed name taken apart, so that what it shows can be written anew: [prefix] is the date-time (or the
 * day), [subject] what stands between it and the tags, [tail] the tags with “ -- ” and what follows them.
 */
data class ShotNameParts(val prefix: String, val subject: String, val tail: String) {
    /** The name with another [text] as what it shows; the prefix and the tags stay, and are never cut. */
    fun with(text: String, room: Int = ShotNaming.LIMIT - 9): String {
        val left = room - ShotNaming.bytes(prefix) - 1 - ShotNaming.bytes(tail)
        val shown = ShotNaming.cut(ShotNaming.clean(text), left)
        return (if (shown.isEmpty()) prefix.trimEnd(';') + tail else "$prefix $shown$tail").trimEnd('.', ' ')
    }

    companion object {
        fun of(name: String): ShotNameParts {
            val at = name.lastIndexOf(ShotTags.SEPARATOR)
            val head = if (at < 0) name else name.substring(0, at)
            val tail = if (at < 0) "" else name.substring(at)
            val space = head.indexOf(' ')
            return if (space < 0) ShotNameParts(head, "", tail) else ShotNameParts(head.substring(0, space), head.substring(space + 1), tail)
        }
    }
}

/**
 * The tags after “ -- ”: first those in brackets, then those in parentheses, then the words in the order
 * of the alphabet (白い熊, 2026-12-29). Brackets that stand together are one tag: `[06][277]`.
 */
object ShotTags {
    fun order(tags: List<String>): List<String> {
        val all = tags.map(::clean).filter { it.isNotEmpty() }.distinct()
        val codes = all.filter { it.startsWith("[") }
        val years = all.filter { it.startsWith("(") }
        val words = all.filter { !it.startsWith("[") && !it.startsWith("(") }
        return codes + years + words.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it })
    }

    /** One tag is one word: what is inside it is joined by “-”. */
    fun clean(tag: String): String = ShotNaming.clean(tag).replace(' ', '-').replace(",", "")

    /** Lower case and without the marks above Latin letters, so that “sumo” finds “Sumō”. Kana keep theirs. */
    fun fold(text: String): String =
        // Most names are plain ASCII: nothing to take apart there.
        if (text.all { it < '\u0080' }) text.lowercase()
        else java.text.Normalizer.normalize(text, java.text.Normalizer.Form.NFD)
            .filter { it !in '\u0300'..'\u036F' }.let { java.text.Normalizer.normalize(it, java.text.Normalizer.Form.NFC) }.lowercase()

    /** What stands between the name and its tags. */
    const val SEPARATOR = " -- "

    fun isCode(tag: String): Boolean = tag.startsWith("[")

    fun isYear(tag: String): Boolean = com.sysadmindoc.ruledeck.core.files.NameYears.ofTag(tag) != null

    /** The tag itself and what stands before each “_” of it: `a_b_c` gives `a_b_c`, `a_b`, `a`. */
    fun heads(tag: String): List<String> {
        val heads = ArrayList<String>()
        heads += tag
        var end = tag.lastIndexOf('_')
        while (end > 0) {
            heads += tag.substring(0, end)
            end = tag.lastIndexOf('_', end - 1)
        }
        return heads
    }

    /** Whether the tag [folded] is [form], or a sub-tag of it. */
    fun fits(folded: String, form: String): Boolean =
        folded == form || (folded.length > form.length && folded.startsWith(form) && folded[form.length] == '_')
}

/** One tag of the list: the form written into names, and the other words that find it. */
data class ShotTag(val name: String, val also: List<String> = emptyList(), val group: String = "") {
    fun fits(query: String): Boolean {
        val q = ShotTags.fold(query.trim())
        return q.isEmpty() || ShotTags.fold(name).contains(q) || also.any { ShotTags.fold(it).contains(q) }
    }
}

/**
 * The tag list, an Org file:
 *
 *     * Subjects
 *     - 哲学 :: philosophy
 *     - 相撲 :: Sumō sumo
 *     - cars
 *
 * The first word of an item is what is written into names; the words after “::” also find it. A headline
 * groups the chips and means nothing else.
 */
object ShotTagList {
    fun parse(text: String): List<ShotTag> {
        var group = ""
        val out = ArrayList<ShotTag>()
        text.lineSequence().forEach { raw ->
            val line = raw.trim()
            when {
                line.startsWith("* ") || line.startsWith("** ") -> group = line.trimStart('*').trim()
                line.startsWith("- ") || line.startsWith("+ ") -> {
                    val item = line.drop(2).trim()
                    val name = ShotTags.clean(item.substringBefore("::").trim())
                    val also = if ("::" in item) item.substringAfter("::").split(' ', ',', '、', '\u3000').map { it.trim() }.filter { it.isNotEmpty() } else emptyList()
                    if (name.isNotEmpty() && out.none { it.name == name }) out += ShotTag(name, also, group)
                }
            }
        }
        return out
    }

    /** Every folded form that means the same as [term]: itself, and its tag's other words. */
    fun forms(list: List<ShotTag>, term: String): Set<String> {
        val folded = ShotTags.fold(term)
        val forms = LinkedHashSet<String>()
        forms += folded
        for (tag in list) {
            val name = ShotTags.fold(tag.name)
            val also = tag.also.map(ShotTags::fold)
            if (name == folded || folded in also) {
                forms += name
                forms += also
            }
        }
        return forms
    }
}
