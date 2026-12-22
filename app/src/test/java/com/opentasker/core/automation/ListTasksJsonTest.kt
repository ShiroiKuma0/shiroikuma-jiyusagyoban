package com.opentasker.core.automation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ListTasksJsonTest {
    private fun rows(entries: List<ListedEntry>): List<String> = entries.map { e ->
        listOfNotNull(e.project, e.groups.takeIf { it.isNotEmpty() }?.joinToString("/"), e.task).joinToString(" > ")
    }

    @Test
    fun `groups come before loose tasks and sub-groups before a group's own tasks`() {
        val json = listedTasks(
            projects = listOf(2L to "B", 1L to "A"),
            tasks = listOf(
                ListedTask(10, 1, "loose", null), ListedTask(11, 1, "in outer", 100),
                ListedTask(12, 1, "in inner", 101), ListedTask(13, 2, "b task", null),
                ListedTask(14, null, "nowhere", null), ListedTask(15, 1, "in second", 102),
            ),
            groups = listOf(
                ListedGroup(102, 1, null, "second", 1), ListedGroup(100, 1, null, "outer", 0),
                ListedGroup(101, 1, 100, "inner", 0),
            ),
        )
        assertEquals(
            listOf("B > b task", "A > outer/inner > in inner", "A > outer > in outer", "A > second > in second", "A > loose", " > nowhere"),
            rows(json),
        )
    }

    @Test
    fun `a group of another project or a deleted one counts as no group`() {
        val json = listedTasks(
            projects = listOf(1L to "A"),
            tasks = listOf(ListedTask(10, 1, "t", 999), ListedTask(11, 1, "u", 200)),
            groups = listOf(ListedGroup(200, 2, null, "foreign", 0)),
        )
        assertEquals(listOf("A > t", "A > u"), rows(json))
        assertTrue(json[0].groups.isEmpty())
    }
}
