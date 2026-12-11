package com.sysadmindoc.ruledeck.core.references

import com.sysadmindoc.ruledeck.core.model.Scene
import com.sysadmindoc.ruledeck.core.model.Task

/**
 * What must follow when 白い熊 renames a task or a project by hand.
 *
 * This workspace refers to tasks **by name** — in `task.run`, in a notification's tap task, in a
 * scene's gestures, and in the guides (`<project> -- [000]`), where a name written 「name」 is a link.
 * A rename used to change the task's own row and nothing else: every one of those kept the old name,
 * the calls failed, and the guide's link silently turned back into plain text (白い熊, 2026-12-10:
 * “recommend how to address task renaming by me”).
 *
 * Upstream answers a rename by turning name references into ids
 * ([AutomationReferenceRewriter.stabilizeNameReferences]). That is no use here: bundles are written
 * by name and a re-import re-ids a task, so an id reference is the fragile kind. The names follow
 * instead.
 *
 * Both functions are pure. They take the workspace as it stands AFTER the rename was stored and
 * return only what changed, for the caller to store in one transaction.
 */
object NameFollowers {

    data class Changes(val tasks: List<Task> = emptyList(), val scenes: List<Scene> = emptyList(), val places: Int = 0)

    /** An action argument that holds the name of a task to run. */
    fun holdsTaskName(actionType: String, key: String): Boolean =
        key == "task" || key.endsWith("_task") || (actionType == "backup.edititems" && key == "confirm")

    /** A scene element setting that names a task: the gestures of an edge, a tap, a long press. */
    private val SCENE_TASK_KEY = Regex("swipe|tap|press|task", RegexOption.IGNORE_CASE)

    /**
     * The task [renamedId] of project [projectId] was called [oldName] and is now [newName].
     *
     * A reference follows when it meant that task: it stands in the task's own project, or the old
     * name belonged to that one task in the whole workspace. Where another task still carries the
     * old name the reference is left alone — it may mean that one.
     *
     * [projectNames] maps a project id to its name, for the `links` field of a guide.
     */
    fun taskRenamed(
        renamedId: Long,
        projectId: Long?,
        oldName: String,
        newName: String,
        tasks: List<Task>,
        scenes: List<Scene> = emptyList(),
        projectNames: Map<Long, String> = emptyMap(),
    ): Changes {
        if (oldName == newName || oldName.isBlank() || newName.isBlank()) return Changes()
        val stillNamed = tasks.filter { it.id != renamedId && it.name == oldName }
        fun meant(inProject: Long?): Boolean =
            if (inProject == projectId) stillNamed.none { it.projectId == projectId } else stillNamed.isEmpty()

        var places = 0
        val quotedOld = "「${oldName.replace("%", "%%")}」"
        val quotedNew = "「${newName.replace("%", "%%")}」"
        val changedTasks = tasks.mapNotNull { task ->
            val follows = meant(task.projectId)
            // A guide, or a sheet that carries links: the names it quotes belong to the project its
            // `links` field names. A long sheet builds its text from variables first, so the quoted
            // names of the whole task follow, in the dialog's text and in the values it is made of.
            val links = task.actions.firstNotNullOfOrNull { action ->
                action.args["links"]?.trim()?.takeIf { action.type == "dialog.text" && it.isNotEmpty() }
            }
            val quotesFollow = links != null &&
                meant(projectNames.entries.firstOrNull { it.value.equals(links, ignoreCase = true) }?.key)
            val actions = task.actions.map { action ->
                var args = action.args
                if (follows) {
                    args = args.mapValues { (key, value) ->
                        if (holdsTaskName(action.type, key) && value.trim() == oldName) { places++; newName } else value
                    }
                }
                // A dialog's text in every language it carries: `text`, and `text_cs` beside it.
                val textKeys = when (action.type) {
                    "dialog.text" -> args.keys.filter { it == "text" || it.startsWith("text_") && it != "text_scale" }
                    "var.set" -> listOf("value")
                    else -> emptyList()
                }
                for (textKey in textKeys) {
                    val text = args[textKey] ?: continue
                    if (quotesFollow && quotedOld in text) {
                        places += text.split(quotedOld).size - 1
                        args = args + (textKey to text.replace(quotedOld, quotedNew))
                    }
                }
                if (args == action.args) action else action.copy(args = args)
            }
            if (actions == task.actions) null else task.copy(actions = actions)
        }
        val changedScenes = scenes.mapNotNull { scene ->
            if (!meant(scene.projectId)) return@mapNotNull null
            val elements = scene.elements.map { element ->
                val config = element.config.mapValues { (key, value) ->
                    if (SCENE_TASK_KEY.containsMatchIn(key) && value.trim() == oldName) { places++; newName } else value
                }
                if (config == element.config) element else element.copy(config = config)
            }
            if (elements == scene.elements) null else scene.copy(elements = elements)
        }
        return Changes(changedTasks, changedScenes, places)
    }

    /** The name of a project's guide task. */
    fun guideName(project: String): String = "$project -- [000]"

    /**
     * The project [projectId] was called [oldName] and is now [newName]: its guide task takes the
     * new name, and every guide that named the project — in `links`, in its title, in the name its
     * folds are remembered under (one per language: `info-<project>`, `info-<project>-cs`) — names it
     * anew. References to the guide task follow as in
     * [taskRenamed].
     */
    fun projectRenamed(
        projectId: Long,
        oldName: String,
        newName: String,
        tasks: List<Task>,
        scenes: List<Scene> = emptyList(),
        projectNames: Map<Long, String> = emptyMap(),
    ): Changes {
        if (oldName == newName || oldName.isBlank() || newName.isBlank()) return Changes()
        var places = 0
        val byId = LinkedHashMap<Long, Task>()
        var current = tasks.map { task ->
            var changed = task
            if (task.projectId == projectId && task.name == guideName(oldName)) {
                changed = changed.copy(name = guideName(newName)); places++
            }
            val actions = changed.actions.map { action ->
                val links = action.args["links"]?.trim().orEmpty()
                if (action.type != "dialog.text" || !links.equals(oldName, ignoreCase = true)) return@map action
                var args = action.args + ("links" to newName)
                if (args["title"]?.trim() == oldName) args = args + ("title" to newName)
                // `{fold:info-<project>}` in `text`, and `{fold:info-<project>-cs}` in `text_cs`.
                val fold = Regex("""\{fold:info-${Regex.escape(oldName)}(-[a-z][a-z])?\}""")
                for (key in args.keys.filter { it == "text" || it.startsWith("text_") && it != "text_scale" }) {
                    val text = args.getValue(key)
                    args = args + (key to text.replace(fold) { "{fold:info-$newName${it.groupValues[1]}}" })
                }
                places++
                action.copy(args = args)
            }
            if (actions != changed.actions) changed = changed.copy(actions = actions)
            if (changed != task) byId[task.id] = changed
            changed
        }
        val guide = current.firstOrNull { it.projectId == projectId && it.name == guideName(newName) && it.id in byId }
        var changedScenes = emptyList<Scene>()
        if (guide != null) {
            val follow = taskRenamed(guide.id, projectId, guideName(oldName), guideName(newName), current, scenes, projectNames + (projectId to newName))
            follow.tasks.forEach { byId[it.id] = it }
            changedScenes = follow.scenes
            places += follow.places
        }
        return Changes(byId.values.toList(), changedScenes, places)
    }
}
