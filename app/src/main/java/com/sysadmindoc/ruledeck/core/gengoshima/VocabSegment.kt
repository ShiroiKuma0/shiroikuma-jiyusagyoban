package com.sysadmindoc.ruledeck.core.gengoshima

import android.content.Context
import com.sysadmindoc.ruledeck.core.jisho.JishoLookup
import com.sysadmindoc.ruledeck.core.storage.GengoshimaDao
import com.sysadmindoc.ruledeck.core.storage.GengoshimaSentenceEntity
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The word split checked against what exists (白い熊, 2026-12-17): Claude's split is kept, but a
 * word that is neither 白い熊's own term nor a word 辞書 holds is cut into the words 辞書 does hold —
 * Claude kept 破綻懸念先 whole, which no dictionary lists; it becomes 破綻 · 懸念 · 先, each with its
 * own furigana and its own tap.
 *
 * Order: 白い熊's terms first, wherever one occurs; 辞書 only between them (`segment` on 辞書's lookup
 * door). Where a term of 白い熊's won over a longer dictionary word, the longer words are kept on the
 * word ([Translator.Token.longer]) and shown under 白い熊's entry as links to 辞書.
 *
 * What is sent is each run of neighbouring words written in kanji alone — the compound as Claude
 * wrote it, or, on a later pass, the pieces of an earlier cut together again, so that a newly filed term
 * can cut differently. A word with kana in it is never sent: 1.1.2+000 sent 破綻懸念先 + に対して as one
 * run, and 辞書's longest match made 先に of it. Words with a reading of 白い熊's own are never sent, and sentences whose words 白い熊
 * split by hand are left as they are.
 */
object VocabSegment {

    private const val PREFS = "gengoshima_segment"
    private const val KEY_DONE = "done"
    private const val KEY_REPAIRED = "repaired_mixed_runs"
    private val running = Mutex()

    /** A word is cut only when it is written in kanji alone and carries no reading of 白い熊's own. */
    private fun cuttable(t: Translator.Token): Boolean =
        t.surface.isNotBlank() && t.reading_override.isNullOrBlank() && t.surface.all(::kanji)

    private fun kanji(c: Char): Boolean = Character.UnicodeScript.of(c.code) == Character.UnicodeScript.HAN

    /**
     * A piece 1.1.2+000's cut left with kana in it (割り引 · いて, 先に · 対して): it has no gloss — a cut
     * piece never has one — and mixes kanji with kana. Its sentence goes back to Claude for a fresh
     * split (the text, its audio and 白い熊's readings stay).
     */
    internal fun cutWrongly(tokens: List<Translator.Token>): Boolean = tokens.any { t ->
        t.gloss.isBlank() && t.surface.any(::kanji) && t.surface.any { !kanji(it) && Character.isLetter(it) }
    }

    /** Once: the sentences [cutWrongly] by the first build marked for Claude's split. */
    private suspend fun repairOnce(context: Context, dao: GengoshimaDao) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_REPAIRED, false)) return
        dao.allSentences()
            .filter { !it.wordsEdited && it.tokensJson.isNotBlank() && it.state != GengoshimaSentenceEntity.STATE_ANNOTATE }
            .filter { cutWrongly(Translator.tokens(it.tokensJson)) }
            .forEach { dao.updateSentence(it.copy(state = GengoshimaSentenceEntity.STATE_ANNOTATE)) }
        prefs.edit().putBoolean(KEY_REPAIRED, true).apply()
    }

    /** The runs of neighbouring cuttable words in [tokens], as index ranges. */
    internal fun runs(tokens: List<Translator.Token>): List<IntRange> {
        val out = ArrayList<IntRange>()
        var start = -1
        for (i in 0..tokens.size) {
            val ok = i < tokens.size && cuttable(tokens[i])
            if (ok && start < 0) start = i
            if (!ok && start >= 0) { out += start until i; start = -1 }
        }
        return out
    }

    /**
     * The words of [run] replaced by [cut]. A piece that is one of the old words keeps that word's
     * gloss; a new piece has none (the gloss was the whole compound's).
     */
    internal fun replace(run: List<Translator.Token>, cut: List<JishoLookup.Segment>): List<Translator.Token> =
        cut.map { s ->
            val old = run.firstOrNull { it.surface == s.surface }
            Translator.Token(
                surface = s.surface,
                base = s.base.ifBlank { old?.base?.takeIf { s.surface == old.surface } ?: s.surface },
                reading = WordEdit.katakana(s.reading).ifBlank { old?.reading.orEmpty() },
                gloss = old?.gloss.orEmpty(),
                longer = if (s.source == "keep") s.longer.filter { it.length > s.surface.length } else emptyList(),
            )
        }

    /**
     * Check every sentence's words — once for each state of 辞書's `segment` and of 白い熊's terms; a
     * later call with neither changed does nothing unless [force]. Returns the sentences changed, or
     * -1 when the installed 辞書 cannot cut.
     */
    suspend fun catchUp(context: Context, dao: GengoshimaDao, force: Boolean = false): Int = running.withLock {
        repairOnce(context, dao)
        val version = JishoLookup.segmentVersion(context)
        if (version <= 0) return -1
        val keep = dao.allVocab().map { it.term }.filter { it.isNotBlank() }.toSortedSet()
        val mark = "$version|${keep.joinToString("\u0001").hashCode()}"
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!force && prefs.getString(KEY_DONE, null) == mark) return 0
        val sentences = dao.allSentences().filter {
            !it.wordsEdited && it.tokensJson.isNotBlank() && it.state != GengoshimaSentenceEntity.STATE_ANNOTATE
        }
        val changed = pass(context, dao, sentences, keep) ?: return -1
        prefs.edit().putString(KEY_DONE, mark).apply()
        changed
    }

    /** [catchUp] for the given sentences alone (new ones, just split by Claude). */
    suspend fun check(context: Context, dao: GengoshimaDao, sentences: List<GengoshimaSentenceEntity>): Int = running.withLock {
        if (JishoLookup.segmentVersion(context) <= 0) return -1
        val keep = dao.allVocab().map { it.term }.filter { it.isNotBlank() }.toSortedSet()
        pass(context, dao, sentences.filter { !it.wordsEdited && it.tokensJson.isNotBlank() }, keep) ?: -1
    }

    private class Ask(val sentence: Int, val run: IntRange, val item: JishoLookup.Item)

    private suspend fun pass(
        context: Context,
        dao: GengoshimaDao,
        sentences: List<GengoshimaSentenceEntity>,
        keep: Set<String>,
    ): Int? {
        val tokens = sentences.map { Translator.tokens(it.tokensJson) }
        val asks = ArrayList<Ask>()
        tokens.forEachIndexed { i, words ->
            if (words.joinToString("") { it.surface } != sentences[i].ja.filterNot { it.isWhitespace() } &&
                words.joinToString("") { it.surface } != sentences[i].ja
            ) return@forEachIndexed
            for (r in runs(words)) {
                val text = r.joinToString("") { words[it].surface }
                if (text.length < 2 && words[r.first].longer.isEmpty()) continue
                asks += Ask(i, r, JishoLookup.Item(text, r.joinToString("") { WordEdit.katakana(words[it].reading) }))
            }
        }
        // Per sentence, the runs that come back cut: run → the words that replace it.
        val cuts = HashMap<Int, MutableMap<IntRange, List<Translator.Token>>>()
        for (batch in asks.chunked(JishoLookup.MAX_ITEMS)) {
            val answer = JishoLookup.segment(context, keep, batch.map { it.item }) ?: return null
            batch.forEachIndexed { k, ask ->
                val cut = answer[k] ?: return@forEachIndexed
                val run = tokens[ask.sentence].slice(ask.run)
                val fresh = replace(run, cut)
                if (fresh.map { it.surface to it.longer } != run.map { it.surface to it.longer }) {
                    cuts.getOrPut(ask.sentence) { HashMap() }[ask.run] = fresh
                }
            }
        }
        for ((i, byRun) in cuts) {
            val words = tokens[i]
            val out = ArrayList<Translator.Token>()
            var k = 0
            while (k < words.size) {
                val run = byRun.keys.firstOrNull { it.first == k }
                if (run != null) { out += byRun.getValue(run); k = run.last + 1 } else out += words[k++]
            }
            // The sentence's own time stamp stays: only where its words are cut changed, not its text.
            dao.updateSentence(sentences[i].copy(tokensJson = Translator.tokensJson(out)))
        }
        return cuts.size
    }
}
