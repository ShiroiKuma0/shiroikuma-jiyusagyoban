package com.sysadmindoc.ruledeck.core.gengoshima

import com.sysadmindoc.ruledeck.core.jisho.JishoLookup.Segment
import org.junit.Assert.assertEquals
import org.junit.Test

class VocabSegmentTest {

    private fun t(surface: String, reading: String = "", base: String = surface, gloss: String = "") =
        Translator.Token(surface = surface, base = base, reading = reading, gloss = gloss)

    @Test fun runsAreNeighbouringKanjiWords() {
        val words = listOf(t("破綻懸念先", "ハタンケネンサキ"), t("に"), t("区分", "クブン"), t("さ"), t("れ"), t("た"),
            t("取引", "トリヒキ"), t("先", "サキ"), t("は"), t("、"))
        assertEquals(listOf(0..0, 2..2, 6..7), VocabSegment.runs(words))
    }

    @Test fun wordsWithKanaNeverJoinARun() {
        val words = listOf(t("破綻懸念先", "ハタンケネンサキ"), t("に対して", "ニタイシテ"), t("割り引い", "ワリビイ"), t("て"))
        assertEquals(listOf(0..0), VocabSegment.runs(words))
    }

    @Test fun firstBuildsMixedPiecesAreFound() {
        assertEquals(true, VocabSegment.cutWrongly(listOf(t("破綻", gloss = ""), t("先に", gloss = ""), t("対して", gloss = ""))))
        assertEquals(false, VocabSegment.cutWrongly(listOf(t("先に", gloss = "first"), t("破綻", gloss = ""))))
    }

    @Test fun ownReadingIsNeverSent() {
        val words = listOf(t("融資", "ユウシ").copy(reading_override = "ユーシ"), t("管理部", "カンリブ"))
        assertEquals(listOf(1..1), VocabSegment.runs(words))
    }

    @Test fun cutKeepsGlossOfUnchangedWordAndLongerOnKeepOnly() {
        val run = listOf(t("融資管理部", "ユウシカンリブ", gloss = "workout department"))
        val cut = listOf(
            Segment("融資", "融資", "ユウシ", "keep", listOf("融資管理")),
            Segment("管理", "管理", "かんり", "dictionary", listOf("管理部門")),
            Segment("部", "部", "ブ", "dictionary"),
        )
        val out = VocabSegment.replace(run, cut)
        assertEquals(listOf("融資", "管理", "部"), out.map { it.surface })
        assertEquals(listOf("ユウシ", "カンリ", "ブ"), out.map { it.reading })
        assertEquals(listOf(listOf("融資管理"), emptyList(), emptyList()), out.map { it.longer })
        assertEquals(listOf("", "", ""), out.map { it.gloss })
    }

    @Test fun underlineSpansFollowTheFiledTerms() {
        val words = listOf(t("不良"), t("債権"), t("処理"), t("を"), t("融資"), t("管理"), t("部"))
        val terms = mapOf("不良債権処理" to 1L, "融資" to 2L, "管理" to 3L)
        assertEquals(listOf(0..2, 4..4, 5..5), VocabPhrases.spans(words, terms))
    }
}
