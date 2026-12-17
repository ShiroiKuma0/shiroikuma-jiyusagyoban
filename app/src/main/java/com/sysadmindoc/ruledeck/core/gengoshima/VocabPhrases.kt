package com.sysadmindoc.ruledeck.core.gengoshima

/**
 * Which filed 語彙 term a tapped word belongs to (白い熊, 2026-11-30).
 *
 * A sentence is split into single words, but a filed term is often a phrase of several of them —
 * 「不良債権処理」 is 不良 + 債権 + 処理, 「気をつける」 is 気 + を + つける. A tap on any word of such a phrase
 * must open 白い熊's own entry, not 辞書's entry for the one word.
 */
object VocabPhrases {

    /** A phrase is looked for among at most this many neighbouring words. */
    private const val MAX_WORDS = 12

    /**
     * The id of the filed term that covers the word at [index], or null when none does.
     *
     * Every run of neighbouring words that holds the tapped one is compared with [terms] (spelling →
     * id), written as it stands and with its last word in dictionary form (気をつけて → 気をつける).
     * The longest run wins, so a phrase goes before a single word filed inside it; among runs of one
     * length, the one written as it stands goes before the dictionary form.
     */
    fun at(tokens: List<Translator.Token>, index: Int, terms: Map<String, Long>): Long? = match(tokens, index, terms)?.first

    /**
     * The words of [tokens] that belong to one of 白い熊's filed terms, each run as its index range —
     * what the player underlines (白い熊, 2026-12-17). A word is in the run of the longest term that
     * covers it, as a tap would find it; a single word filed by its dictionary form counts too.
     */
    fun spans(tokens: List<Translator.Token>, terms: Map<String, Long>): List<IntRange> {
        if (terms.isEmpty()) return emptyList()
        val out = ArrayList<IntRange>()
        var i = 0
        while (i < tokens.size) {
            val t = tokens[i]
            val run = match(tokens, i, terms)?.second
                ?: if (terms[t.surface] != null || terms[t.base] != null && t.base.isNotBlank()) i..i else null
            if (run == null) { i++; continue }
            val start = maxOf(run.first, out.lastOrNull()?.let { it.last + 1 } ?: 0)
            out += start..run.last
            i = run.last + 1
        }
        return out
    }

    private fun match(tokens: List<Translator.Token>, index: Int, terms: Map<String, Long>): Pair<Long, IntRange>? {
        if (index !in tokens.indices || terms.isEmpty()) return null
        var best: Long? = null
        var bestRange: IntRange? = null
        var bestLength = 0
        val first = maxOf(0, index - MAX_WORDS + 1)
        for (start in first..index) {
            val head = StringBuilder()
            for (k in start until index) head.append(tokens[k].surface)
            val last = minOf(tokens.lastIndex, start + MAX_WORDS - 1)
            for (end in index..last) {
                val base = tokens[end].base.ifBlank { tokens[end].surface }
                val asWritten = head.toString() + tokens[end].surface
                val length = end - start + 1
                if (length > bestLength) {
                    (terms[asWritten] ?: terms[head.toString() + base])?.let {
                        best = it
                        bestRange = start..end
                        bestLength = length
                    }
                }
                head.append(tokens[end].surface)
            }
        }
        return best?.let { it to bestRange!! }
    }

    /**
     * The filed terms written inside [term] — the shorter phrases and single words a long phrase is
     * made of (「債権」 and 「不良債権」 in 「不良債権処理」). The entry of the long phrase links to them.
     * By spelling; the longest first, then in the order they stand in [term].
     */
    fun <T> inside(term: String, all: Iterable<T>, spelling: (T) -> String): List<T> =
        all.filter { val s = spelling(it); s.isNotBlank() && s.length < term.length && s in term }
            .sortedWith(compareByDescending<T> { spelling(it).length }.thenBy { term.indexOf(spelling(it)) })

    /**
     * The opposite of [inside]: the filed terms that [term] is written in — the longer phrases a
     * short term is part of. The entry of the short term links to them. The shortest first.
     */
    fun <T> containing(term: String, all: Iterable<T>, spelling: (T) -> String): List<T> =
        if (term.isBlank()) emptyList()
        else all.filter { val s = spelling(it); s.length > term.length && term in s }
            .sortedWith(compareBy<T> { spelling(it).length }.thenBy { spelling(it) })
}
