package com.sysadmindoc.ruledeck.core.files

import com.sysadmindoc.ruledeck.core.shot.ShotTag
import com.sysadmindoc.ruledeck.core.shot.ShotTagList
import com.sysadmindoc.ruledeck.core.shot.ShotTags
import java.util.regex.PatternSyntaxException

/*
 * The tags of a file name and a search over names, in plain Kotlin — no Android in this file.
 *
 * PORTED, not written anew, from 白い熊 書類管理 (`skui/SkTagNames.kt`: SkYears, SkTagName, SkNameFacts,
 * SkTagQuery, SkTagTyping, SkTagCounts), so that every app reads names alike; a change of a rule is made there first
 * and carried over. What a tag is — order, cleaning, folding, codes, sub-tags, the tag list — stands in
 * `core/shot/ShotNaming.kt` ([ShotTags], [ShotTag], [ShotTagList]), which the screenshots use as well.
 *
 * 白い熊 names files `Title (Author) -- [codes] (year) tags.ext`: everything after the LAST “ -- ” and
 * before the extension is the tag part.
 *
 * - Tags are separated by spaces; a comma is read as a space. A tag of two words is joined by “-”; “_” is
 *   the sign of a sub-tag: `dogs_ficek` is found by `dogs`.
 * - Brackets without a space between them are ONE code: `[06][277]` is not `[06]`.
 * - Years: `(2023)`, a range `(2020~2023)`, open-ended `(2020~)`; older names have `(2020-2023)` — both
 *   are read, “~” is written.
 * - Matching ignores case and the marks above Latin letters, never those of Kana.
 */

/** A year, or a span of years; an open end is the least or the greatest number. */
class NameYears(val from: Int, val to: Int) {
    fun overlaps(other: NameYears): Boolean = from <= other.to && other.from <= to

    companion object {
        private val SPAN = Regex("(\\d{4})?(?:\\s*([~\\-–〜～])\\s*(\\d{4})?)?")

        /** A tag of a name: `(2023)`, `(2020~2023)`, `(2020-2023)`, `(2020~)`. */
        fun ofTag(tag: String): NameYears? =
            if (tag.length > 2 && tag.startsWith("(") && tag.endsWith(")")) of(tag.substring(1, tag.length - 1)) else null

        /** A term of a query: as a tag, or bare — `2019`, `2019~2022`, `2019~`. */
        fun ofTerm(term: String): NameYears? = ofTag(term) ?: of(term)

        private fun of(text: String): NameYears? {
            val match = SPAN.matchEntire(text) ?: return null
            val first = match.groupValues[1].toIntOrNull()
            val sign = match.groupValues[2]
            val last = match.groupValues[3].toIntOrNull()
            return when {
                first == null && last == null -> null
                sign.isEmpty() -> NameYears(first!!, first)
                else -> NameYears(first ?: Int.MIN_VALUE, last ?: Int.MAX_VALUE).takeIf { it.from <= it.to }
            }
        }
    }
}

/** A file name taken apart: what stands before “ -- ”, the tags, and the extension. */
class TagName(val base: String, val tags: List<String>, val extension: String) {
    /** The name with these tags instead, in the written order; the rest is left as it is. */
    fun with(tags: List<String>): String {
        val ordered = ShotTags.order(tags)
        return base + (if (ordered.isEmpty()) "" else ShotTags.SEPARATOR + ordered.joinToString(" ")) + extension
    }

    companion object {
        private val BREAKS = Regex("[\\s,、\u3000]+")

        fun split(name: String, isDirectory: Boolean = false): TagName {
            val dot = if (isDirectory) name.length else extensionStart(name)
            val stem = name.substring(0, dot)
            val extension = name.substring(dot)
            val at = stem.lastIndexOf(ShotTags.SEPARATOR)
            if (at < 0) return TagName(stem, emptyList(), extension)
            val tags = stem.substring(at + ShotTags.SEPARATOR.length).split(BREAKS).filter { it.isNotEmpty() }
            return TagName(stem.substring(0, at), tags, extension)
        }

        // Where the extension begins: at the last dot, when what follows is a short run of letters and
        // digits with a letter in it — “v1.2” at the end of a name is none. “.tar.gz” and its kin count as one.
        private fun extensionStart(name: String): Int {
            val dot = name.lastIndexOf('.')
            if (dot <= 0 || !isExtension(name, dot)) return name.length
            val before = name.lastIndexOf('.', dot - 1)
            return if (before > 0 && dot - before == 4 && name.regionMatches(before, ".tar", 0, 4, ignoreCase = true)) before else dot
        }

        private fun isExtension(name: String, dot: Int): Boolean {
            val length = name.length - dot - 1
            if (length !in 1..8) return false
            var letter = false
            for (index in dot + 1 until name.length) {
                val c = name[index]
                if (!c.isLetterOrDigit()) return false
                letter = letter || c.isLetter()
            }
            return letter
        }
    }
}

/** A name with what the search needs of it, worked out once and on demand. */
class NameFacts(val name: String) {
    val folded: String by lazy(LazyThreadSafetyMode.NONE) { ShotTags.fold(name) }
    val parts: TagName by lazy(LazyThreadSafetyMode.NONE) { TagName.split(name) }
    val foldedBase: String by lazy(LazyThreadSafetyMode.NONE) { ShotTags.fold(parts.base) }
    val foldedTags: List<String> by lazy(LazyThreadSafetyMode.NONE) { parts.tags.map(ShotTags::fold) }
    val years: List<NameYears> by lazy(LazyThreadSafetyMode.NONE) { parts.tags.mapNotNull(NameYears::ofTag) }

    /** Whether the name has this tag (folded), or a sub-tag of it. */
    fun hasTag(form: String): Boolean = foldedTags.any { ShotTags.fits(it, form) }
}

/**
 * A search as it is typed. Written like a name: `sumo -- [227] 2019 相撲`. What stands before “ -- ” must
 * be part of the name's part before its “ -- ”; what stands after it is matched against the tags only,
 * each term a whole tag or the head of a tag before “_”:
 *
 * - several terms must all fit; `-term` must not; `a|b` is either;
 * - a year (`2019`) finds `(2019)` and every span that holds it, `2019~2022` what overlaps;
 * - a word is matched through the tag list: `sumo` finds `相撲`;
 * - “ -- ” with nothing after it finds everything that is tagged.
 *
 * A query without “ -- ” is looked for in the whole name. With `regex` the whole query is one regular
 * expression over the whole name instead.
 */
class TagQuery private constructor(
    private val expression: Regex?,
    private val plain: String?,
    private val base: String,
    private val terms: List<Term>,
    /** Why nothing can be found: a regular expression that cannot be read. */
    val error: String?,
) {
    private class Term(val excludes: Boolean, val choices: List<Choice>)

    private class Choice(val forms: Set<String>, val years: NameYears?)

    fun matches(facts: NameFacts): Boolean {
        if (error != null) return false
        if (expression != null) return expression.containsMatchIn(facts.name)
        if (plain != null) return facts.folded.contains(plain)
        if (facts.parts.tags.isEmpty()) return false
        if (base.isNotEmpty() && !facts.foldedBase.contains(base)) return false
        return terms.all { term -> term.choices.any { fits(facts, it) } != term.excludes }
    }

    /** The same for a bare name, without taking apart what cannot fit anyway. */
    fun matchesName(name: String): Boolean = when {
        error != null -> false
        expression != null -> expression.containsMatchIn(name)
        plain != null -> ShotTags.fold(name).contains(plain)
        !name.contains(ShotTags.SEPARATOR) -> false
        else -> matches(NameFacts(name))
    }

    private fun fits(facts: NameFacts, choice: Choice): Boolean =
        choice.forms.any { facts.hasTag(it) } || (choice.years != null && facts.years.any { it.overlaps(choice.years) })

    companion object {
        private val DIVIDE = Regex("(?:^|\\s)--(?:\\s|$)")
        private val BREAKS = Regex("[\\s,、\u3000]+")

        /** Where the “ -- ” of a query stands, with the blanks beside it; null without one. */
        fun divider(query: String): IntRange? = DIVIDE.findAll(query).lastOrNull()?.range

        fun parse(query: String, regex: Boolean, list: List<ShotTag>): TagQuery {
            if (regex) {
                return try {
                    TagQuery(Regex(query, RegexOption.IGNORE_CASE), null, "", emptyList(), null)
                } catch (e: PatternSyntaxException) {
                    TagQuery(null, null, "", emptyList(), e.description ?: e.message ?: "?")
                }
            }
            val divide = DIVIDE.findAll(query).lastOrNull() ?: return TagQuery(null, ShotTags.fold(query), "", emptyList(), null)
            val base = ShotTags.fold(query.substring(0, divide.range.first).trim())
            val terms = query.substring(divide.range.last + 1).split(BREAKS)
                .filter { it.isNotEmpty() && it != "-" }
                .map { word ->
                    val excludes = word.startsWith("-")
                    Term(excludes, word.removePrefix("-").split('|').filter { it.isNotEmpty() }.map { choice(it, list) })
                }
                .filter { it.choices.isNotEmpty() }
            return TagQuery(null, null, base, terms, null)
        }

        private fun choice(text: String, list: List<ShotTag>): Choice = when {
            // A code is a whole tag, and nothing else: “[06]” is not “[06][277]”.
            ShotTags.isCode(text) -> Choice(setOf(ShotTags.fold(text)), null)
            else -> {
                val years = NameYears.ofTerm(text)
                // A bare number may also be a word tag (“1984”); a year in its parentheses is a year only.
                val forms = if (years != null && text.startsWith("(")) emptySet() else ShotTagList.forms(list, text)
                Choice(forms, years)
            }
        }
    }
}

/**
 * What the tag help of a search field does to the query (without a regular expression): the word that is
 * being typed, the terms that are there, one more or one less of them.
 */
object TagTyping {
    private val BLANKS = charArrayOf(' ', '\t', ',', '、', '\u3000')

    private fun tagPart(query: String): String? = TagQuery.divider(query)?.let { query.substring(it.last + 1) }

    /** The query with a “ -- ” in it, ready for a tag to be typed. */
    fun withDivider(query: String): String = when {
        TagQuery.divider(query) != null -> query
        query.isBlank() -> "-- "
        else -> query.trimEnd() + ShotTags.SEPARATOR
    }

    /** What stands before “ -- ”, and the part from it on (empty without one). */
    fun split(query: String): Pair<String, String> {
        val divider = TagQuery.divider(query) ?: return query to ""
        return query.substring(0, divider.first) to query.substring(divider.first)
    }

    /** The word at the end of the tag part that is still being typed; empty after a blank. */
    fun word(query: String): String {
        val part = tagPart(query) ?: return ""
        return part.substring(part.lastIndexOfAny(BLANKS) + 1).removePrefix("-").substringAfterLast('|')
    }

    /** The word that is being typed replaced by the whole [tag], and a blank after it. */
    fun complete(query: String, tag: String): String = withDivider(query).let {
        val before = it.dropLast(word(it).length)
        // Right after the “--” a blank is missing still.
        before + (if (before.endsWith("--")) " " else "") + tag + " "
    }

    fun terms(query: String): List<String> = tagPart(query)?.split(*BLANKS)?.filter { it.isNotEmpty() && it != "-" }.orEmpty()

    /** The terms, without “-” and “|”, that stand for [tag]: itself or a word of the list. */
    fun termsOf(query: String, tag: String, list: List<ShotTag>): List<String> = terms(query).filter { term ->
        !term.startsWith("-") && '|' !in term &&
            ShotTags.fold(tag) in (if (ShotTags.isCode(term)) setOf(ShotTags.fold(term)) else ShotTagList.forms(list, term))
    }

    fun add(query: String, tag: String): String = withDivider(query).trimEnd() + " " + tag + " "

    fun remove(query: String, terms: List<String>): String {
        val divider = TagQuery.divider(query) ?: return query
        val left = terms(query).filter { it !in terms }
        return query.substring(0, divider.first) + (if (divider.first == 0) "-- " else " -- ") + left.joinToString("") { "$it " }
    }
}

/** Counts of the tags of many names: for the chips of a search. */
class TagCounts {
    val codes = LinkedHashMap<String, Int>()
    val years = LinkedHashMap<String, Int>()
    val words = LinkedHashMap<String, Int>()
    var tagged = 0
        private set
    var untagged = 0
        private set

    /** [heads] counts a sub-tag for what stands before its “_” too. */
    fun add(parts: TagName, heads: Boolean) {
        if (parts.tags.isEmpty()) {
            ++untagged
            return
        }
        ++tagged
        // Each word once for a name: “a_b a_c” is one name with “a”, not two.
        val wordsHere = LinkedHashSet<String>()
        for (tag in parts.tags.distinct()) {
            when {
                ShotTags.isCode(tag) -> count(codes, tag)
                ShotTags.isYear(tag) -> count(years, tag)
                heads -> wordsHere += ShotTags.heads(tag)
                else -> wordsHere += tag
            }
        }
        wordsHere.forEach { count(words, it) }
    }

    private fun count(counts: MutableMap<String, Int>, tag: String) {
        counts[tag] = (counts[tag] ?: 0) + 1
    }

    companion object {
        /** The most used first; of equally used ones the earlier in the alphabet. */
        fun sorted(counts: Map<String, Int>): List<Pair<String, Int>> =
            counts.entries.map { it.key to it.value }.sortedWith(
                compareByDescending<Pair<String, Int>> { it.second }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.first },
            )
    }
}
