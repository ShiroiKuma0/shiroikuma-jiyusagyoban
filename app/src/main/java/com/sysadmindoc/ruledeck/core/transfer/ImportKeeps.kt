package com.sysadmindoc.ruledeck.core.transfer

import com.sysadmindoc.ruledeck.core.engine.ArgLanguage
import com.sysadmindoc.ruledeck.core.model.ActionSpec

/**
 * An import that keeps a setting's value.
 *
 * The settings of a project are the values inside its settings task: `var.set` steps the user edits
 * by hand. Importing a newer bundle over the task replaces every step, and with them every value the
 * user had typed. A `var.set` step that carries `keep_on_import=true` is the exception: when the
 * task it arrives in overwrites a task that already sets the same variable, the value on the phone
 * stays.
 *
 * - **What is matched:** `var.set` steps by their variable name (`name`, trimmed, without a leading
 *   `%` — as `task.editaction` matches them). The first step of that name in the old task is the
 *   one whose value is kept.
 * - **What is kept:** the old `value`, together with the old value's texts in other languages
 *   (`value_cs`, …). They are kept as a set: the incoming step's own `value_xx` are dropped, so an
 *   old value is never shown beside a new variant of something else.
 * - **Everything else is the incoming step's:** its label, its condition, its place, its other
 *   arguments — and the flag itself, so the next import keeps the value again.
 * - A step whose variable the old task does not set arrives as it is (a new setting gets its
 *   shipped default).
 *
 * The flag does nothing at run time: `var.set` reads `name` and `value` only. It is not a language
 * variant (`keep_on_import` does not end in `_<language>`), and the action editor carries an
 * argument no field declares through a save.
 */
object ImportKeeps {

    /** The argument of a `var.set` step that asks for its value to be kept. */
    const val FLAG = "keep_on_import"

    private const val SET = "var.set"
    private const val VALUE = "value"

    fun isKept(action: ActionSpec): Boolean =
        action.type == SET && action.args[FLAG]?.trim()?.lowercase() in setOf("true", "1", "yes", "on")

    /** The variable a `var.set` step writes, as it is compared: trimmed, no leading `%`. */
    fun variableOf(action: ActionSpec): String? =
        action.takeIf { it.type == SET }?.args?.get("name")?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() }

    private fun isValueKey(key: String): Boolean =
        key == VALUE || ArgLanguage.variantOf(key)?.base == VALUE

    /**
     * [incoming] as it is to be stored over a task whose steps are [old], and how many values were
     * kept. Pure; returns [incoming] itself when nothing is kept.
     */
    fun merge(old: List<ActionSpec>, incoming: List<ActionSpec>): Pair<List<ActionSpec>, Int> {
        if (incoming.none(::isKept)) return incoming to 0
        val oldByName = LinkedHashMap<String, ActionSpec>()
        for (action in old) variableOf(action)?.let { oldByName.putIfAbsent(it, action) }
        if (oldByName.isEmpty()) return incoming to 0
        var kept = 0
        val merged = incoming.map { action ->
            if (!isKept(action)) return@map action
            val before = variableOf(action)?.let(oldByName::get) ?: return@map action
            // A step that never had a value has nothing to keep.
            if (VALUE !in before.args) return@map action
            val args = LinkedHashMap<String, String>()
            for ((key, value) in action.args) {
                when {
                    key == VALUE -> before.args.filterKeys(::isValueKey).forEach { (k, v) -> args[k] = v }
                    isValueKey(key) -> Unit
                    else -> args[key] = value
                }
            }
            // The incoming step had no `value` at all: the old one is added at the end.
            if (VALUE !in action.args) before.args.filterKeys(::isValueKey).forEach { (k, v) -> args[k] = v }
            kept++
            action.copy(args = args)
        }
        return merged to kept
    }
}
