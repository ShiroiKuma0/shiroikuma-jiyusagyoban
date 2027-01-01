package com.sysadmindoc.ruledeck.core.icons

import com.sysadmindoc.ruledeck.core.model.Profile
import com.sysadmindoc.ruledeck.core.model.Task

/**
 * What a task is for (白い熊, 2027-01-01). A task run by hand is the one a shortcut is made for; the others
 * service their project, and their icon carries a badge that says how.
 */
enum class TaskKind {
    /** Run by hand: no badge. */
    HAND,
    /** `[71]`: starts the project. */
    START,
    /** `[37]`: halts it. */
    HALT,
    /** `[01]`: its settings. */
    SETTINGS,
    /** Run by a profile or by another task. */
    SERVICE,
    /** `[000]`: the guide. */
    GUIDE,
}

object TaskKinds {
    const val SAID_HAND = "hand"
    const val SAID_SERVICE = "service"

    /** The last number in square brackets at the end of a name: 「… -- [370][71]」 gives 71. */
    private val NUMBER = Regex("""\[(\d+)\]\s*$""")

    /** The actions that run another task, and the argument that names it. */
    private val RUNS = mapOf("task.run" to "task", "perform.task" to "task")

    /** What the number at the end of [name] says, or null. */
    fun byNumber(name: String): TaskKind? = when (NUMBER.find(name)?.groupValues?.get(1)) {
        "000" -> TaskKind.GUIDE
        "71" -> TaskKind.START
        "37" -> TaskKind.HALT
        "01" -> TaskKind.SETTINGS
        else -> null
    }

    /**
     * The kind of every task. 白い熊's word ([Task.kind]) goes first: `hand` is plain, `service` a servicing task.
     * Else the number at the end of the name; else a task that a profile or another task runs is a servicing one.
     */
    fun of(tasks: List<Task>, profiles: List<Profile>): Map<Long, TaskKind> {
        val byProfile = HashSet<Long>(); val profileNames = HashSet<String>()
        profiles.forEach { p ->
            listOf(p.enterTaskId, p.exitTaskId, p.fallbackTaskId).forEach { if (it != null && it != 0L) byProfile += it }
            listOf(p.enterTaskName, p.exitTaskName).forEach { if (!it.isNullOrBlank()) profileNames += it.lowercase() }
        }
        val called = HashSet<String>()
        tasks.forEach { t ->
            t.actions.forEach { a ->
                val name = RUNS[a.type]?.let { a.args[it] }
                if (!name.isNullOrBlank() && !name.equals(t.name, ignoreCase = true)) called += name.lowercase()
            }
        }
        return tasks.associate { t ->
            val run = t.id in byProfile || t.name.lowercase() in profileNames || t.name.lowercase() in called
            t.id to when (t.kind) {
                SAID_HAND -> TaskKind.HAND
                SAID_SERVICE -> byNumber(t.name) ?: TaskKind.SERVICE
                else -> byNumber(t.name) ?: if (run) TaskKind.SERVICE else TaskKind.HAND
            }
        }
    }
}
