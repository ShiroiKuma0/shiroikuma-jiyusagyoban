package com.sysadmindoc.ruledeck.ui.screens

import com.sysadmindoc.ruledeck.core.model.RunLogEntry
import com.sysadmindoc.ruledeck.core.engine.RunLogOutcome
import com.sysadmindoc.ruledeck.core.engine.outcome

enum class RunLogStatusFilter(val label: String) {
    All("All"),
    Succeeded("Succeeded"),
    Failed("Failed"),
    Skipped("Skipped"),
    // Every run is in exactly one outcome; the share bar has a segment for each (2026-12-15).
    Held("Held"),
    Cancelled("Cancelled"),
    Interrupted("Interrupted"),
}

data class RunLogFilterState(
    val status: RunLogStatusFilter = RunLogStatusFilter.All,
    val taskId: Long? = null,
    val query: String = "",
)

fun filterRunLogs(
    logs: List<RunLogEntry>,
    state: RunLogFilterState,
): List<RunLogEntry> {
    val normalizedQuery = state.query.trim()
    return logs.filter { entry ->
        val outcome = entry.outcome()
        val statusMatches = when (state.status) {
            RunLogStatusFilter.All -> true
            RunLogStatusFilter.Failed -> outcome == RunLogOutcome.Failed
            RunLogStatusFilter.Succeeded -> outcome == RunLogOutcome.Succeeded
            RunLogStatusFilter.Skipped -> outcome == RunLogOutcome.Skipped
            RunLogStatusFilter.Held -> outcome == RunLogOutcome.Held
            RunLogStatusFilter.Cancelled -> outcome == RunLogOutcome.Cancelled
            RunLogStatusFilter.Interrupted -> outcome == RunLogOutcome.Interrupted
        }
        val taskMatches = state.taskId == null || entry.taskId == state.taskId
        val queryMatches = normalizedQuery.isBlank() ||
            entry.taskName.contains(normalizedQuery, ignoreCase = true) ||
            entry.message.contains(normalizedQuery, ignoreCase = true)

        statusMatches && taskMatches && queryMatches
    }
}
