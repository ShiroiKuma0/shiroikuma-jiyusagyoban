package com.sysadmindoc.ruledeck.ui.components

import com.sysadmindoc.ruledeck.core.shot.ShotTagList
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** The search of the file dialog: the walk through the directories, what it finds, and what the tag help offers. */
class FileDialogSearchTest {
    @get:Rule
    val disk = TemporaryFolder()

    private val list = ShotTagList.parse("* Culture\n- 相撲 :: Sumō sumo\n- 茶道 :: tea\n")

    private fun tree(): File {
        val root = disk.newFolder("tmp")
        fun file(path: String) = File(root, path).apply { parentFile.mkdirs(); writeText("x") }
        file("top.txt")
        file("Documents/相撲/相撲入門 (山田) -- [227] (2019) 相撲.pdf")
        file("Documents/相撲/Sumo basics (Smith) -- [227] (2018~2020) 相撲 歴史.epub")
        file("Documents/notes -- (2021) 稽古.txt")
        file("Download/IMG_2026.jpg")
        file("Download/sumo.png")
        file(".hidden/sumo secret.txt")
        return root
    }

    private fun search(root: File, query: String, regex: Boolean = false, chips: Set<String> = emptySet(), hidden: Boolean = false): FileSearchFound = runBlocking {
        val walk = FileSearch(root, hidden)
        walk.walk()
        walk.results(FileSearchSpec(query, regex, chips, FileDialogOrder.NAME), list).last()
    }

    @Test
    fun theWayFollowsTheText() {
        assertEquals(FileSearchWay.NAME, FileSearchText.way("sumo", false))
        assertEquals(FileSearchWay.TAGS, FileSearchText.way("sumo -- ", false))
        assertEquals(FileSearchWay.TAGS, FileSearchText.way("--", false))
        // Typing “ -- ” does not switch while a regular expression is asked for.
        assertEquals(FileSearchWay.REGEX, FileSearchText.way("sumo -- x", true))
    }

    @Test
    fun namesAreFoundInTheDirectoryAndAllBelowGroupedByDirectory() {
        val root = tree()
        val found = search(root, "sumo")
        assertTrue(found.done)
        assertEquals(2, found.found)
        assertEquals(listOf("/ Documents / 相撲", "/ Download"), found.groups.map { it.name })
        assertEquals(listOf("Sumo basics (Smith) -- [227] (2018~2020) 相撲 歴史.epub"), found.groups[0].entries.map { it.name })
        // Hidden ones are searched only when they are shown.
        assertEquals(3, search(root, "sumo", hidden = true).found)
        // The searched directory itself comes first, under its own name.
        assertEquals(listOf("tmp", "/ Documents"), search(root, "t").groups.map { it.name }.take(2))
    }

    @Test
    fun tagsAreCountedAndFiltersNarrow() {
        val root = tree()
        val tagged = search(root, "--")
        assertEquals(3, tagged.found)
        assertEquals(listOf("[227]" to 2), tagged.codes)
        assertEquals(listOf("相撲" to 2, "歴史" to 1, "稽古" to 1), tagged.tags)
        assertEquals(listOf(FileSearchKind.DOCUMENTS to 3), tagged.kinds)
        assertEquals(1, search(root, "--", chips = setOf(FileSearchChip.TAG + "歴史")).found)
        // A filter alone searches too; the kinds are counted before a kind narrows.
        val pictures = search(root, "", chips = setOf(FileSearchKind.PICTURES.chip))
        assertEquals(2, pictures.found)
        assertTrue(pictures.kinds.any { it.first == FileSearchKind.DIRECTORIES })
        assertEquals(1, search(root, "", chips = setOf(FileSearchChip.UNTAGGED, FileSearchKind.DOCUMENTS.chip)).found)
        // Nothing typed and nothing chosen: nothing is listed, but the tags of the tree are counted for the tag help.
        val idle = search(root, "")
        assertEquals(0, idle.found)
        assertEquals(listOf("相撲" to 2, "歴史" to 1, "稽古" to 1), idle.allTags)
        assertNotNull(search(root, "(", regex = true).error)
    }

    @Test
    fun theTagHelpOffersWhatBeginsWithTheWordAndThePanelGroups() {
        val found = search(tree(), "")
        // By another word of the tag list, and a code by its number.
        assertEquals(listOf("相撲"), FileSearchText.suggestions("-- su", found, list).map { it.name })
        assertEquals(listOf("[227]"), FileSearchText.suggestions("-- 22", found, list).map { it.name })
        // Nothing typed: the most used that the field does not ask for yet; a tag of the list that no name carries comes last.
        val offered = FileSearchText.suggestions("-- 相撲 ", found, list).map { it.name }
        assertTrue("相撲" !in offered)
        assertEquals("茶道", offered.last())
        val panel = FileSearchText.panel("x -- sumo -歴史", found, list)
        assertEquals(
            listOf(FileSearchText.Line.CHOSEN, FileSearchText.Line.GROUP, FileSearchText.Line.CODES, FileSearchText.Line.YEARS, FileSearchText.Line.UNLISTED),
            panel.map { it.line },
        )
        assertEquals(listOf("sumo", "-歴史"), panel[0].tags.map { it.name })
        assertEquals("Culture", panel[1].heading)
        assertEquals(listOf("相撲" to 2, "茶道" to 0), panel[1].tags.map { it.name to it.count })
        assertEquals(listOf("歴史", "稽古"), panel.last().tags.map { it.name })
    }
}
