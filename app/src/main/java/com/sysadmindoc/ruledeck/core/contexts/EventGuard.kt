package com.sysadmindoc.ruledeck.core.contexts

import com.sysadmindoc.ruledeck.core.engine.VariableStore
import com.sysadmindoc.ruledeck.core.engine.variables.GlobalVariableScope
import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

/**
 * The guard of an event condition: its setting `when`, a comparison of stored variables written
 * as in a task's If — `%Tsuchi_N > 0`.
 *
 * While the comparison is false the condition does not listen to its event at all. A profile that
 * fires every ten seconds to find, in its task's first step, that there is nothing to do — 8 640
 * runs a day of 「起床舞判定」 — then costs nothing while there is nothing to do: no task run, and no
 * tick of every second kept alive for it.
 *
 * The comparison is read again whenever a stored variable changes, so it should name stored
 * variables (a name that starts with a capital) and not values that change by themselves.
 */
internal object EventGuard {
    const val KEY = "when"

    /** The guard of a condition with these settings, or null when it has none. */
    fun of(config: Map<String, String>): String? = config[KEY]?.trim()?.takeIf { it.isNotEmpty() }

    /** Whether [expression] holds now for a profile of project [projectId]. A guard that cannot be read holds. */
    fun holds(expression: String, projectId: Long, scope: GlobalVariableScope = PersistentGlobalScope): Boolean =
        runCatching { VariableStore(scope, projectId).evaluateCondition(expression) }.getOrDefault(true)

    /** [holds], told again whenever a stored variable has changed and the answer with it. */
    fun changes(expression: String, projectId: Long): Flow<Boolean> =
        PersistentGlobalScope.revision.map { holds(expression, projectId) }.distinctUntilChanged()
}
