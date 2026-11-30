package com.sysadmindoc.ruledeck.core.gengoshima

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VocabPhrasesTest {

    private fun t(surface: String, base: String = "") = Translator.Token(surface = surface, base = base)

    private val sentence = listOf(t("不良"), t("債権"), t("処理"), t("に"), t("気"), t("を"), t("つけ", "つける"), t("て"))

    @Test
    fun `every word of a filed phrase opens the phrase`() {
        val terms = mapOf("不良債権処理" to 7L)
        for (i in 0..2) assertEquals(7L, VocabPhrases.at(sentence, i, terms))
        assertNull(VocabPhrases.at(sentence, 3, terms))
    }

    @Test
    fun `the last word may stand in its dictionary form`() {
        val terms = mapOf("気をつける" to 3L)
        for (i in 4..6) assertEquals(3L, VocabPhrases.at(sentence, i, terms))
        assertNull(VocabPhrases.at(sentence, 7, terms))
    }

    @Test
    fun `the longest phrase goes before a word filed inside it`() {
        val terms = mapOf("債権" to 1L, "不良債権処理" to 7L, "不良債権" to 5L)
        assertEquals(7L, VocabPhrases.at(sentence, 1, terms))
        assertEquals(1L, VocabPhrases.at(sentence.subList(1, 2), 0, terms))
    }

    @Test
    fun `a single filed word still opens, by spelling or dictionary form`() {
        assertEquals(2L, VocabPhrases.at(sentence, 6, mapOf("つける" to 2L)))
        assertEquals(4L, VocabPhrases.at(sentence, 4, mapOf("気" to 4L)))
        assertNull(VocabPhrases.at(sentence, 4, mapOf("別" to 9L)))
        assertNull(VocabPhrases.at(sentence, 99, mapOf("気" to 4L)))
    }

    @Test
    fun `the shorter filed terms inside a phrase, longest first`() {
        val all = listOf("処理", "不良債権処理", "不良債権", "債権", "別", "")
        assertEquals(listOf("不良債権", "債権", "処理"), VocabPhrases.inside("不良債権処理", all) { it })
        assertEquals(emptyList<String>(), VocabPhrases.inside("債権", all) { it })
    }

    @Test
    fun `the longer filed terms a term is written in, shortest first`() {
        val all = listOf("不良債権処理", "処理", "不良債権", "債権", "別")
        assertEquals(listOf("不良債権", "不良債権処理"), VocabPhrases.containing("債権", all) { it })
        assertEquals(emptyList<String>(), VocabPhrases.containing("不良債権処理", all) { it })
        assertEquals(emptyList<String>(), VocabPhrases.containing("", all) { it })
    }
}
