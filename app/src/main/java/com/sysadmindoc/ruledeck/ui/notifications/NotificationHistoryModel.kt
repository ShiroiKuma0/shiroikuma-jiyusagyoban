package com.sysadmindoc.ruledeck.ui.notifications

import com.sysadmindoc.ruledeck.core.notifications.shownText
import com.sysadmindoc.ruledeck.core.notifications.shownTitle
import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/** What the history window's filter pills select. */
sealed interface HistoryFilter {
    data object All : HistoryFilter
    data object Sounded : HistoryFilter
    data class App(val pkg: String) : HistoryFilter
}

/** One line of the history list: a day's heading, the line under the new arrivals, or a notification. */
sealed interface HistoryItem {
    data class Day(val day: LocalDate) : HistoryItem
    data class NewAbove(val since: Long) : HistoryItem
    data class Entry(val row: NotificationHistoryEntity, val isNew: Boolean) : HistoryItem
}

object NotificationHistoryModel {
    fun matches(row: NotificationHistoryEntity, filter: HistoryFilter, query: String): Boolean {
        val passes = when (filter) {
            HistoryFilter.All -> true
            HistoryFilter.Sounded -> row.sounded
            is HistoryFilter.App -> row.pkg == filter.pkg
        }
        if (!passes) return false
        val q = query.trim()
        if (q.isEmpty()) return true
        return row.shownTitle().contains(q, ignoreCase = true) || row.shownText().contains(q, ignoreCase = true) ||
            row.appLabel.contains(q, ignoreCase = true)
    }

    /**
     * [rows] newest first, as the list shows them: a heading wherever the day changes, and one line
     * under the arrivals that are newer than [seenBefore] — the moment the window was last opened.
     * No line when nothing is new, or when the history has never been opened before.
     */
    fun items(rows: List<NotificationHistoryEntity>, seenBefore: Long, zone: ZoneId): List<HistoryItem> {
        val out = ArrayList<HistoryItem>(rows.size + 8)
        val anyNew = seenBefore > 0 && rows.any { it.postedAt > seenBefore }
        var lineDrawn = !anyNew
        var day: LocalDate? = null
        for (row in rows) {
            val isNew = anyNew && row.postedAt > seenBefore
            if (!lineDrawn && !isNew) {
                out += HistoryItem.NewAbove(seenBefore)
                lineDrawn = true
            }
            val rowDay = Instant.ofEpochMilli(row.postedAt).atZone(zone).toLocalDate()
            if (rowDay != day) {
                out += HistoryItem.Day(rowDay)
                day = rowDay
            }
            out += HistoryItem.Entry(row, isNew)
        }
        if (!lineDrawn) out += HistoryItem.NewAbove(seenBefore)
        return out
    }

    /** The name of 通知明滅's colour variable for [pkg]: `Tsuchi_C_` and the package with `_` for `.`. */
    fun colourVariable(pkg: String): String = "Tsuchi_C_" + pkg.replace('.', '_')
}
