package com.sysadmindoc.ruledeck.core.engine.variables

import com.sysadmindoc.ruledeck.core.engine.VariableStore
import com.sysadmindoc.ruledeck.core.storage.SUPER_GLOBAL_PROJECT_ID
import java.util.concurrent.atomic.AtomicReference

/**
 * Expand `%vars` in [raw] against every persisted global (super-globals + all project-globals, merged)
 * with no task context — for rendering widgets and scenes *outside* a task run. Returns [raw] unchanged
 * on any error. Names are merged, so a `%MixedCase` project-global resolves without knowing its project
 * (a collision across projects would be ambiguous, which doesn't arise for the clock's `%DT_*`).
 *
 * The merged table is built once for each state of the variables ([PersistentGlobalScope.revision])
 * and shared by every call until one of them is written. Until 1.7.5+001 every call copied all of
 * them — over a thousand — and a scene calls this once per setting of every element on screen at
 * every write: measured at a fifth of the main thread's time with the phone lying still (2026-12-28).
 */
fun expandAgainstGlobals(raw: String): String {
    val globals = mergedGlobals()
    return runCatching { VariableStore(globals, SUPER_GLOBAL_PROJECT_ID).expand(raw) }.getOrDefault(raw)
}

/** Every global under one name, as it stood at [revision]. Never written to after it is built. */
private class MergedGlobals(val revision: Int, private val values: Map<String, String>) : GlobalVariableScope {
    override fun get(projectId: Long, name: String): String? = values[name]

    // Expanding a text reads; nothing may leave a trace for the next text that shares this table.
    override fun set(projectId: Long, name: String, value: String) {}
    override fun unset(projectId: Long, name: String) {}
    override fun snapshot(projectId: Long): Map<String, String> = values
}

private val merged = AtomicReference<MergedGlobals?>(null)

private fun mergedGlobals(): GlobalVariableScope {
    // Read before the table is: a write that falls between the two leaves a table newer than its
    // number, and the next call builds it again.
    val revision = PersistentGlobalScope.revision.value
    merged.get()?.takeIf { it.revision == revision }?.let { return it }
    return MergedGlobals(revision, PersistentGlobalScope.snapshotAll()).also(merged::set)
}
