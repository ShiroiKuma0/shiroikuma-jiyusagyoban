package com.sysadmindoc.ruledeck.core.files

import com.sysadmindoc.ruledeck.core.shot.ShotTagList
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The rules of a name and of a search, ported from 白い熊 書類管理: both apps must read names alike. */
class NameSearchTest {
    private val list = ShotTagList.parse(
        """
        * Culture
        - 相撲 :: Sumō sumo
        - 茶道 :: tea
        * Study
        - 歴史 :: history
        - cars
        """.trimIndent(),
    )

    private val names = listOf(
        "相撲入門 (山田) -- [227] (2019) 相撲.pdf",
        "Sumo basics (Smith) -- [227] (2018~2020) 相撲 歴史.epub",
        "番付の読み方 (佐藤) -- [06][277] (2021) 相撲_番付.pdf",
        "Sumō diary.txt",
        "IMG_2026-12-31.jpg",
        "notes v1.2",
    )

    private fun find(query: String, regex: Boolean = false) = TagQuery.parse(query, regex, list).let { q -> names.filter(q::matchesName) }

    @Test
    fun aNameIsTakenApartAtItsLastDivider() {
        val parts = TagName.split("A -- B (C) -- [06][277] (2020~2023) dogs_ficek two-words.tar.gz")
        assertEquals("A -- B (C)", parts.base)
        assertEquals(listOf("[06][277]", "(2020~2023)", "dogs_ficek", "two-words"), parts.tags)
        assertEquals(".tar.gz", parts.extension)
        // “v1.2” at the end of a name is no extension.
        assertEquals("", TagName.split("notes v1.2").extension)
        assertEquals("A -- [227] (2019) alpha Beta.pdf", TagName.split("A -- Beta alpha.pdf").with(listOf("Beta", "(2019)", "alpha", "[227]")))
    }

    @Test
    fun withoutADividerTheWholeNameIsSearchedAndMarksAreIgnored() {
        assertEquals(listOf("Sumo basics (Smith) -- [227] (2018~2020) 相撲 歴史.epub", "Sumō diary.txt"), find("sumo"))
        assertEquals(listOf("相撲入門 (山田) -- [227] (2019) 相撲.pdf", "番付の読み方 (佐藤) -- [06][277] (2021) 相撲_番付.pdf"), find(".PDF"))
    }

    @Test
    fun afterTheDividerTermsAreTagsCodesAndYears() {
        // A word finds its tag through the tag list; a sub-tag is found by its head.
        assertEquals(3, find("-- sumo").size)
        assertEquals(listOf("Sumo basics (Smith) -- [227] (2018~2020) 相撲 歴史.epub"), find("sumo -- 相撲"))
        // A code is a whole tag: “[06]” is not “[06][277]”.
        assertEquals(2, find("-- [227]").size)
        assertTrue(find("-- [06]").isEmpty())
        assertEquals(1, find("-- [06][277]").size)
        // A year finds every span that holds it.
        assertEquals(listOf("相撲入門 (山田) -- [227] (2019) 相撲.pdf", "Sumo basics (Smith) -- [227] (2018~2020) 相撲 歴史.epub"), find("-- 2019"))
        assertEquals(2, find("-- 2020~2022").size)
        // All, either, not.
        assertEquals(1, find("-- 相撲 歴史").size)
        assertEquals(3, find("-- 歴史|相撲").size)
        assertEquals(2, find("-- 相撲 -歴史").size)
        // Nothing after it: everything that is tagged.
        assertEquals(3, find("--").size)
    }

    @Test
    fun aRegularExpressionRunsOverTheWholeNameAndSaysWhyItCannotBeRead() {
        assertEquals(listOf("IMG_2026-12-31.jpg"), find("^img_2026", regex = true))
        assertEquals(2, find("\\.(pdf)$", regex = true).size)
        val broken = TagQuery.parse("(a", true, list)
        assertNotNull(broken.error)
        assertFalse(broken.matchesName("a"))
        assertNull(TagQuery.parse("(a", false, list).error)
    }

    @Test
    fun typingTagsChangesTheQueryAsTheTagHelpNeedsIt() {
        assertEquals("-- ", TagTyping.withDivider(""))
        assertEquals("sumo -- ", TagTyping.withDivider("sumo"))
        assertEquals("sumo" to " -- 相撲", TagTyping.split("sumo -- 相撲"))
        assertEquals("相", TagTyping.word("sumo -- [227] 相"))
        assertEquals("", TagTyping.word("sumo -- 相撲 "))
        assertEquals("歴", TagTyping.word("-- 相撲|歴"))
        assertEquals("sumo -- [227] 相撲 ", TagTyping.complete("sumo -- [227] 相", "相撲"))
        assertEquals("sumo -- 相撲 ", TagTyping.complete("sumo --", "相撲"))
        assertEquals("sumo -- 相撲 歴史 ", TagTyping.add("sumo -- 相撲", "歴史"))
        // “sumo” in the field stands for 相撲 through the list, and is what a tap on 相撲 takes out.
        assertEquals(listOf("sumo"), TagTyping.termsOf("x -- sumo 歴史", "相撲", list))
        assertEquals("x -- 歴史 ", TagTyping.remove("x -- sumo 歴史", listOf("sumo")))
        assertEquals("-- ", TagTyping.remove("-- 相撲", listOf("相撲")))
    }

    @Test
    fun aWordIsCountedOnceForAName() {
        val counts = TagCounts()
        counts.add(TagName.split("a -- [1] (2020) dogs_ficek dogs_rex.pdf"), heads = true)
        counts.add(TagName.split("b.pdf"), heads = true)
        assertEquals(mapOf("dogs_ficek" to 1, "dogs" to 1, "dogs_rex" to 1), counts.words)
        assertEquals(mapOf("[1]" to 1), counts.codes)
        assertEquals(mapOf("(2020)" to 1), counts.years)
        assertEquals(1, counts.untagged)
    }
}
