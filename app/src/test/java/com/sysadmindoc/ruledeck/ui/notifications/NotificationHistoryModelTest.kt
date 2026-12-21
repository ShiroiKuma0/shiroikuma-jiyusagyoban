package com.sysadmindoc.ruledeck.ui.notifications

import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class NotificationHistoryModelTest {
    private val zone = ZoneId.of("Europe/Prague")
    private fun at(day: Int, hour: Int, minute: Int = 0) = ZonedDateTime.of(2026, 12, day, hour, minute, 0, 0, zone).toInstant().toEpochMilli()
    private fun row(id: Long, postedAt: Long, pkg: String = "shiroikuma.jami", sounded: Boolean = true, title: String = "Petr", text: String = "Are you coming?") =
        NotificationHistoryEntity(
            id = id, notifKey = "k$id", pkg = pkg, appLabel = if (pkg == "shiroikuma.jami") "白い熊 GNU Jami" else "K-9 Mail",
            channelId = "c", title = title, text = text, postedAt = postedAt, sounded = sounded,
            protectedContent = false, state = NotificationHistoryEntity.STATE_PANEL, closedAt = 0L,
        )

    @Test
    fun theFiltersSelect() {
        val jami = row(1, at(21, 19))
        val quietMail = row(2, at(21, 18), pkg = "com.fsck.k9", sounded = false, title = "Invoice", text = "December")
        assertTrue(NotificationHistoryModel.matches(jami, HistoryFilter.All, ""))
        assertTrue(NotificationHistoryModel.matches(jami, HistoryFilter.Sounded, ""))
        assertFalse(NotificationHistoryModel.matches(quietMail, HistoryFilter.Sounded, ""))
        assertTrue(NotificationHistoryModel.matches(quietMail, HistoryFilter.App("com.fsck.k9"), ""))
        assertFalse(NotificationHistoryModel.matches(jami, HistoryFilter.App("com.fsck.k9"), ""))
    }

    @Test
    fun theSearchLooksAtTitleTextAndApp() {
        val jami = row(1, at(21, 19))
        assertTrue(NotificationHistoryModel.matches(jami, HistoryFilter.All, " petr "))
        assertTrue(NotificationHistoryModel.matches(jami, HistoryFilter.All, "COMING"))
        assertTrue(NotificationHistoryModel.matches(jami, HistoryFilter.All, "jami"))
        assertFalse(NotificationHistoryModel.matches(jami, HistoryFilter.All, "invoice"))
        assertFalse("the filter still holds", NotificationHistoryModel.matches(jami, HistoryFilter.App("x"), "petr"))
    }

    @Test
    fun aHeadingPerDayAndOneLineUnderTheNewOnes() {
        val rows = listOf(row(4, at(21, 19, 42)), row(3, at(21, 19, 30)), row(2, at(21, 8)), row(1, at(20, 23)))
        val items = NotificationHistoryModel.items(rows, seenBefore = at(21, 9), zone = zone)
        assertEquals(
            listOf(
                HistoryItem.Day(LocalDate.of(2026, 12, 21)),
                HistoryItem.Entry(rows[0], isNew = true),
                HistoryItem.Entry(rows[1], isNew = true),
                HistoryItem.NewAbove(at(21, 9)),
                HistoryItem.Entry(rows[2], isNew = false),
                HistoryItem.Day(LocalDate.of(2026, 12, 20)),
                HistoryItem.Entry(rows[3], isNew = false),
            ),
            items,
        )
    }

    @Test
    fun noLineWhenNothingIsNewOrTheWindowWasNeverOpened() {
        val rows = listOf(row(2, at(21, 8)), row(1, at(20, 23)))
        assertTrue(NotificationHistoryModel.items(rows, seenBefore = at(21, 9), zone = zone).none { it is HistoryItem.NewAbove })
        assertTrue(NotificationHistoryModel.items(rows, seenBefore = 0L, zone = zone).none { it is HistoryItem.NewAbove })
    }

    @Test
    fun whenEverythingIsNewTheLineClosesTheList() {
        val rows = listOf(row(2, at(21, 19)), row(1, at(21, 18)))
        val items = NotificationHistoryModel.items(rows, seenBefore = at(21, 9), zone = zone)
        assertEquals(HistoryItem.NewAbove(at(21, 9)), items.last())
    }

    @Test
    fun theColourVariableIsNamedAfterThePackage() {
        assertEquals("Tsuchi_C_shiroikuma_jami", NotificationHistoryModel.colourVariable("shiroikuma.jami"))
    }
}
