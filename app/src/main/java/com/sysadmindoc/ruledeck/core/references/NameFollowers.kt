package com.sysadmindoc.ruledeck.core.references

import com.sysadmindoc.ruledeck.core.engine.ArgLanguage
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

    /**
     * An action argument that holds the name of a task to run — or the variant of one in another
     * language (`task_ja`, see [ArgLanguage]), which names a task just the same.
     */
    fun holdsTaskName(actionType: String, key: String): Boolean {
        val base = ArgLanguage.baseKey(key, ArgLanguage.declaredKeys(actionType))
        return base == "task" || base.endsWith("_task") || (actionType == "backup.edititems" && base == "confirm")
    }

    /** [key] is [base], or [base] in another language (`links_ja` for `links`). */
    private fun isOrVariantOf(key: String, base: String, actionType: String): Boolean =
        key == base || ArgLanguage.variantOf(key, ArgLanguage.declaredKeys(actionType))?.base == base

    /** The keys of a dialog's body: `text`, and `text_<language>` beside it. */
    private fun dialogTextKeys(args: Map<String, String>): List<String> =
        args.keys.filter { it == "text" || it.startsWith("text_") && it != "text_scale" }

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
            // `links` may differ by language (`links_ja`); the names follow when any of them means
            // the renamed task's project.
            val links = task.actions.filter { it.type == "dialog.text" }.flatMap { action ->
                action.args.filterKeys { isOrVariantOf(it, "links", action.type) }.values.map(String::trim).filter(String::isNotEmpty)
            }
            val quotesFollow = links.any { link ->
                meant(projectNames.entries.firstOrNull { it.value.equals(link, ignoreCase = true) }?.key)
            }
            val actions = task.actions.map { action ->
                var args = action.args
                if (follows) {
                    args = args.mapValues { (key, value) ->
                        if (holdsTaskName(action.type, key) && value.trim() == oldName) { places++; newName } else value
                    }
                }
                // A dialog's text in every language it carries: `text`, and `text_cs` beside it.
                val textKeys = when (action.type) {
                    "dialog.text" -> dialogTextKeys(args)
                    "var.set" -> args.keys.filter { isOrVariantOf(it, "value", action.type) }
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

    /** A project variable `Export_<language>` — the recipe of an export in another language — as it stands. */
    data class RecipeVariable(val projectId: Long, val name: String, val value: String)

    /**
     * The item [oldName] of [kind] (`tasks`, `profiles`, `scenes`, `groups`) in project [projectId]
     * is now [newName]: every recipe of that project ([RecipeVariable], see
     * [com.sysadmindoc.ruledeck.core.transfer.ExportRecipe]) that named it — as a key of `names` or
     * `notes`, as an entry of `drop` — names it anew, so the table never points at a name that is
     * gone. Returns only the recipes that changed, with their new text.
     */
    fun recipesFollow(
        kind: String,
        projectId: Long?,
        oldName: String,
        newName: String,
        recipes: List<RecipeVariable>,
    ): List<RecipeVariable> {
        if (projectId == null || oldName == newName || oldName.isBlank() || newName.isBlank()) return emptyList()
        return recipes.mapNotNull { recipe ->
            if (recipe.projectId != projectId) return@mapNotNull null
            if (com.sysadmindoc.ruledeck.core.transfer.ExportRecipe.languageOf(recipe.name) == null) return@mapNotNull null
            com.sysadmindoc.ruledeck.core.transfer.ExportRecipe.renamed(recipe.value, kind, oldName, newName)
                ?.let { recipe.copy(value = it) }
        }
    }

    /**
     * A guide task's name: `<project> -- [000]`, or with the project's base number before it,
     * `<project> -- [06][447][000]` (白い熊, 2026-12-22). What makes a guide is the `[000]` that
     * ends the bracketed numbers after ` -- `.
     */
    private val GUIDE = Regex("""^(.*) -- ((?:\[[^\]\[]*\])*)\[000\]$""")

    /** The name of a project's guide task in its plain form, without a base number. */
    fun guideName(project: String): String = "$project -- [000]"

    /** Whether [name] is some project's guide. */
    fun isGuideName(name: String): Boolean = GUIDE.matches(name.trimEnd())

    /** Whether [name] is the guide of [project], with or without a base number. */
    fun isGuideOf(name: String, project: String): Boolean =
        GUIDE.matchEntire(name.trimEnd())?.groupValues?.get(1) == project

    /** The guide [name] for a project now called [project]: its base number stays. */
    fun guideRenamed(name: String, project: String): String =
        GUIDE.matchEntire(name.trimEnd())?.let { "$project -- ${it.groupValues[2]}[000]" } ?: guideName(project)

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
            if (task.projectId == projectId && isGuideOf(task.name, oldName)) {
                changed = changed.copy(name = guideRenamed(task.name, newName)); places++
            }
            val actions = changed.actions.map { action ->
                if (action.type != "dialog.text") return@map action
                // `links` and `title`, each in every language the dialog carries (`links_ja`, `title_cs`).
                val linkKeys = action.args.filter { (key, value) ->
                    isOrVariantOf(key, "links", action.type) && value.trim().equals(oldName, ignoreCase = true)
                }.keys
                if (linkKeys.isEmpty()) return@map action
                var args = action.args + linkKeys.associateWith { newName }
                args = args.mapValues { (key, value) ->
                    if (isOrVariantOf(key, "title", action.type) && value.trim() == oldName) newName else value
                }
                // `{fold:info-<project>}` in `text`, and `{fold:info-<project>-cs}` in `text_cs`.
                val fold = Regex("""\{fold:info-${Regex.escape(oldName)}(-[a-z][a-z])?\}""")
                for (key in dialogTextKeys(args)) {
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
        val guide = current.firstOrNull { it.projectId == projectId && isGuideOf(it.name, newName) && it.id in byId }
        var changedScenes = emptyList<Scene>()
        if (guide != null) {
            val follow = taskRenamed(guide.id, projectId, guideRenamed(guide.name, oldName), guide.name, current, scenes, projectNames + (projectId to newName))
            follow.tasks.forEach { byId[it.id] = it }
            changedScenes = follow.scenes
            places += follow.places
        }
        return Changes(byId.values.toList(), changedScenes, places)
    }
}
