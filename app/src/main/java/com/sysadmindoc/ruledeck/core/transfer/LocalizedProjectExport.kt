package com.sysadmindoc.ruledeck.core.transfer

import com.sysadmindoc.ruledeck.core.engine.ArgLanguage
import com.sysadmindoc.ruledeck.core.references.NameFollowers
import com.sysadmindoc.ruledeck.core.scenes.SceneLanguage
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * What a project needs, beyond its `_<language>` text variants, to be exported in another language —
 * the value of the project variable `Export_<language>` (JSON).
 *
 * Every key is optional in the JSON and unknown keys are ignored; what an export cannot do without
 * ([project], a name for every exported item) is reported by [LocalizedProjectExport.convert].
 *
 * @property project the project's name in the export.
 * @property description the project's description in the export.
 * @property names new name by present name, per kind. Every exported task, profile, scene and used
 *   group needs one; the guide task `<project> -- [000]` gets `<new project> -- [000]` by itself.
 * @property notes the note of an item or a group in the export, by its PRESENT name, per kind.
 * @property drop present names of tasks, profiles or scenes that are left out.
 * @property settings what happens to the values of `var.set` steps: see [Settings].
 * @property keep variables whose `var.set` steps get `keep_on_import` without their value changing.
 * @property private variables whose PRESENT value must not appear anywhere in the export.
 * @property allowNames words that may stay in the source script (another app's name, a word the
 *   watch itself shows) — taken out before a text is searched for kana and kanji.
 * @property external names of tasks, profiles or scenes OUTSIDE the project that a step may go on
 *   naming; without an entry such a reference stops the export.
 * @property aliasVariable the one variable the export ships: `present task name<TAB>new name` per
 *   line, for the app code that runs tasks by their present names. Blank ships no variable.
 * @property shipped the names the last export carried, written back after each successful export.
 */
@Serializable
data class ExportRecipe(
    val project: String = "",
    val description: String = "",
    val names: Names = Names(),
    val notes: Names = Names(),
    val drop: List<String> = emptyList(),
    val settings: Settings = Settings(),
    val keep: List<String> = emptyList(),
    val private: List<String> = emptyList(),
    val allowNames: List<String> = emptyList(),
    val external: List<String> = emptyList(),
    val aliasVariable: String = "",
    val shipped: List<String> = emptyList(),
) {
    @Serializable
    data class Names(
        val tasks: Map<String, String> = emptyMap(),
        val profiles: Map<String, String> = emptyMap(),
        val scenes: Map<String, String> = emptyMap(),
        val groups: Map<String, String> = emptyMap(),
    ) {
        fun of(tab: String): Map<String, String> = when (tab) {
            "tasks" -> tasks
            "profiles" -> profiles
            "scenes" -> scenes
            else -> emptyMap()
        }
    }

    /**
     * @property blank variables whose `var.set` value becomes empty in the export.
     * @property set variables whose `var.set` value becomes the given one.
     */
    @Serializable
    data class Settings(
        val blank: List<String> = emptyList(),
        val set: Map<String, String> = emptyMap(),
    )

    companion object {
        /** `Export_` — the recipe for language `xx` is the project variable `Export_xx`. */
        const val VARIABLE_PREFIX = "Export_"

        fun variableName(language: String): String = VARIABLE_PREFIX + language

        /** The language a variable name is the recipe of, or null when it is no recipe. */
        fun languageOf(variableName: String): String? =
            variableName.removePrefix(VARIABLE_PREFIX)
                .takeIf { variableName.startsWith(VARIABLE_PREFIX) && it.isNotEmpty() && it.all { c -> c in 'a'..'z' || c in 'A'..'Z' || c == '-' } }

        private val lenient = Json {
            ignoreUnknownKeys = true
            isLenient = true
            allowComments = true
            allowTrailingComma = true
            coerceInputValues = true
        }

        private val pretty = Json { prettyPrint = true }

        /** The recipe [text] holds. Lenient about what it does not know; a text that is no JSON object fails. */
        fun parse(text: String): Result<ExportRecipe> = runCatching {
            require(text.isNotBlank()) { "the recipe is empty" }
            lenient.decodeFromString(serializer(), text)
        }

        /**
         * [text] with `shipped` replaced by [names]. Everything else — unknown keys and the order of
         * keys included — stays; the JSON is written pretty-printed, always the same way, so a
         * second rewrite of an unchanged recipe changes nothing. Null when [text] is no JSON object.
         */
        fun withShipped(text: String, names: List<String>): String? = rewrite(text) { root ->
            JsonObject(LinkedHashMap(root).apply { put("shipped", JsonArray(names.map(::JsonPrimitive))) })
        }

        /**
         * [text] after the item [old] of [kind] (`tasks`, `profiles`, `scenes`, `groups`) was renamed
         * to [new] in the app: the keys of `names.<kind>` and `notes.<kind>` follow, and so does an
         * entry of `drop` (for a task, a profile or a scene) and of `external`. Null when nothing
         * names [old], or [text] is no JSON object.
         */
        fun renamed(text: String, kind: String, old: String, new: String): String? {
            if (old == new || old.isBlank() || new.isBlank()) return null
            var touched = false
            fun keys(element: JsonElement?): JsonElement? {
                val table = element as? JsonObject ?: return element
                val of = table[kind] as? JsonObject ?: return element
                if (old !in of || new in of) return element
                touched = true
                val moved = LinkedHashMap<String, JsonElement>()
                of.forEach { (key, value) -> moved[if (key == old) new else key] = value }
                return JsonObject(LinkedHashMap(table).apply { put(kind, JsonObject(moved)) })
            }
            fun entries(element: JsonElement?): JsonElement? {
                val list = element as? JsonArray ?: return element
                if (kind == "groups" || list.none { it is JsonPrimitive && it.isString && it.content == old }) return element
                touched = true
                return JsonArray(list.map { if (it is JsonPrimitive && it.isString && it.content == old) JsonPrimitive(new) else it })
            }
            val out = rewrite(text) { root ->
                val next = LinkedHashMap(root)
                keys(root["names"])?.let { next["names"] = it }
                keys(root["notes"])?.let { next["notes"] = it }
                entries(root["drop"])?.let { next["drop"] = it }
                entries(root["external"])?.let { next["external"] = it }
                JsonObject(next)
            }
            return out.takeIf { touched }
        }

        private fun rewrite(text: String, change: (JsonObject) -> JsonObject): String? {
            val root = runCatching { lenient.parseToJsonElement(text).jsonObject }.getOrNull() ?: return null
            return pretty.encodeToString(JsonElement.serializer(), change(root))
        }
    }
}

/**
 * A project exported in another language — pure: a bundle in, a bundle and a report out.
 *
 * The source is ONE project as [RuleDeckBundleRepository.exportSelection] builds it, in the name-only
 * file form ([BundleFile]). [convert] refuses rather than guesses: a failed check returns no bundle.
 *
 * ## The steps
 *
 * 1. **Drop.** Tasks, profiles and scenes named in `drop` are left out, with their notes. A step,
 *    a profile or a scene element that still names one of them stops the export.
 * 2. **Language.** In every step's arguments and every scene element's settings the text of the
 *    target language (`text_cs`) becomes the text (`text`), and every language variant is removed —
 *    the rule and the code are [ArgLanguage]'s ([promotedArgs]).
 * 3. **Step notes.** With [Options.removeStepNotes] (on by default) step labels are cleared and
 *    `flow.comment` steps removed.
 * 4. **Names and notes** from the recipe. A name is rewritten wherever it is used as a name:
 *    the project of every item; the names of tasks, profiles, scenes and groups; arguments that
 *    hold a task name (`task`, `*_task` — [NameFollowers.holdsTaskName]); `profile` of the
 *    `profile.*` steps; `scene` of the `scene.*` steps (and the list of `scene.gestures`);
 *    `project` when it names this project; a profile's enter and exit task; an element's tap and
 *    long-press task and its gesture settings; and inside any text: `task://run?task=<encoded>`
 *    links, names quoted 「…」 or „…“ (a task also by its short form, the part before ` -- [`), a
 *    dialog's `links` and `title` naming the project, and the fold key `{fold:info-<project>…}`.
 *    Variable names are never changed.
 * 5. **Settings.** Every `var.set` of a variable in `settings.blank` gets an empty value, one in
 *    `settings.set` the given value; every `var.set` of a variable in `blank`, `set` or `keep`
 *    gets `keep_on_import=true` ([ImportKeeps]), so a later import over it keeps what the other
 *    phone's user entered.
 * 6. **Variables.** None of the project's variables is shipped. The one variable in the export is
 *    the recipe's `aliasVariable`: `present task name<TAB>new name` per exported task.
 * 7. **Checks.** Failures: an exported item without a name in the recipe; two items of a kind
 *    with one new name; a name that leads nowhere; and the leak check — the present value of a
 *    `private` variable, a Bluetooth address, or “`/sdcard/〇`” anywhere in the output. Listed
 *    without failing: kana or kanji left in a text, notes the recipe lacks, texts that have other
 *    languages but not the target one, recipe entries for items that are gone.
 *
 * Same input, same output — to the byte ([encode]).
 */
object LocalizedProjectExport {

    data class Options(val removeStepNotes: Boolean = true)

    /** A text that still holds kana or kanji: where, under which key, and the piece that shows it. */
    data class Remaining(val item: String, val key: String, val sample: String)

    data class Report(
        val sourceProject: String = "",
        val targetProject: String = "",
        val language: String = "",
        /** The exported project's guide task, as it is named in the bundle; empty when it has none. */
        val guide: String = "",
        val tasks: Int = 0,
        val profiles: Int = 0,
        val scenes: Int = 0,
        val groups: Int = 0,
        /** `var.set` steps that now carry `keep_on_import`. */
        val settingsKept: Int = 0,
        /** Present names left out by `drop`. */
        val dropped: List<String> = emptyList(),
        // --- failures: any of these, and there is no bundle ---
        /** Exported items the recipe has no name for, as `tasks: <name>`. */
        val missingNames: List<String> = emptyList(),
        /** New names two items of one kind would share. */
        val duplicateNames: List<String> = emptyList(),
        /** References to something dropped, or not part of the export. */
        val dangling: List<String> = emptyList(),
        /** What the leak check found — never the leaked value itself. */
        val leaks: List<String> = emptyList(),
        /** Anything else that stops the export (the recipe could not be read, no target name, …). */
        val other: List<String> = emptyList(),
        // --- listed, not failures ---
        /** `private` variables whose value is under four characters and therefore not searched for. */
        val tooShortToCheck: List<String> = emptyList(),
        /** Items that have a note here and none in the recipe, as `tasks: <name>`. */
        val missingNotes: List<String> = emptyList(),
        /** Texts with a variant in some language but none in the target one. */
        val untranslated: List<Remaining> = emptyList(),
        val remainingJapanese: List<Remaining> = emptyList(),
        /** Recipe entries (names, notes, drop) for items the project no longer has. */
        val staleRecipeEntries: List<String> = emptyList(),
        /** Names in the recipe's `shipped` that this export no longer carries: to be deleted by hand on the other phone. */
        val removed: List<String> = emptyList(),
        /** The names this export carries (tasks, profiles, scenes) — the recipe's next `shipped`. */
        val shipped: List<String> = emptyList(),
    ) {
        val ok: Boolean
            get() = missingNames.isEmpty() && duplicateNames.isEmpty() && dangling.isEmpty() && leaks.isEmpty() && other.isEmpty()
    }

    /** [bundle] is null exactly when the report is not [Report.ok]. */
    data class Result(val bundle: BundleFile?, val report: Report)

    private const val MIN_PRIVATE_LENGTH = 4

    /** Scene element settings that name a task — the gestures, as the import re-binds them. */
    private val GESTURE_KEYS = setOf(
        "swipeUp", "swipeDown", "swipeLeft", "swipeRight",
        "longSwipeUp", "longSwipeDown", "longSwipeLeft", "longSwipeRight", "swipeUpRight", "swipeUpLeft",
        "doubleTap", "moveDebug",
    )
    private val SCENE_TASK_KEY = Regex("swipe|tap|press|task", RegexOption.IGNORE_CASE)

    /** `task://run?task=` and the encoded name after it, up to what ends a query value. */
    private val TASK_LINK = Regex("""(task://run\?task=)([^&"'<>\s#`)\\]*)""", RegexOption.IGNORE_CASE)

    private const val HEX = "[0-9A-Fa-f][0-9A-Fa-f]"
    private val MAC = Regex("(?<![0-9A-Fa-f:-])$HEX" + "(?:[:-]$HEX)".repeat(5) + "(?![0-9A-Fa-f:-])")
    private const val OWN_STORAGE = "/sdcard/〇"

    private val json = Json {
        prettyPrint = true
        encodeDefaults = true
        explicitNulls = false
    }

    /** The export as the text of its file. */
    fun encode(bundle: BundleFile): String = json.encodeToString(bundle)

    /**
     * [args] as they are exported in [language]: the text of that language becomes the base text,
     * and EVERY language variant is removed — also one whose base key is absent, which
     * [com.sysadmindoc.ruledeck.core.engine.localizedArgs] keeps for a running task.
     */
    fun promotedArgs(args: Map<String, String>, language: String, declaredKeys: Set<String>): Map<String, String> {
        if (args.keys.none { ArgLanguage.variantOf(it, declaredKeys) != null }) return args
        return com.sysadmindoc.ruledeck.core.engine.localizedArgs(args, language, declaredKeys)
            .filterKeys { ArgLanguage.variantOf(it, declaredKeys) == null }
    }

    /**
     * @param source one project, as [RuleDeckBundleRepository.exportSelection] builds it.
     * @param language the target language, as in a variant key (`cs`).
     * @param variables the project's present variable values, for the leak check.
     * @param declaredKeys the argument keys an action declares — a declared key is never a variant.
     */
    fun convert(
        source: BundleFile,
        recipe: ExportRecipe,
        language: String,
        variables: Map<String, String> = emptyMap(),
        options: Options = Options(),
        declaredKeys: (String) -> Set<String> = ArgLanguage::declaredKeys,
    ): Result {
        val other = ArrayList<String>()
        val sourceProject = source.projects.singleOrNull()?.name
        if (sourceProject == null) other += "the source must hold exactly one project, and holds ${source.projects.size}"
        val targetProject = recipe.project.trim()
        if (targetProject.isEmpty()) other += "the recipe names no project (“project”)"
        if (language.isBlank()) other += "no language given"
        if (sourceProject == null || other.isNotEmpty()) {
            return Result(null, Report(sourceProject.orEmpty(), targetProject, language, other = other))
        }

        // ---- 1. what is exported --------------------------------------------------------------
        val drop = recipe.drop.map(String::trim).filter(String::isNotEmpty).toSet()
        val tasks = source.tasks.filter { it.name !in drop }
        val profiles = source.profiles.filter { it.name !in drop }
        val scenes = source.scenes.filter { it.name !in drop }
        val dropped = (source.tasks.map { it.name } + source.profiles.map { it.name } + source.scenes.map { it.name })
            .filter { it in drop }
        val external = recipe.external.map(String::trim).toSet()

        // ---- the name tables ------------------------------------------------------------------
        val missingNames = ArrayList<String>()
        fun table(kind: String, present: List<String>, given: Map<String, String>): Map<String, String> {
            val out = LinkedHashMap<String, String>()
            for (name in present) {
                val new = given[name]?.trim().orEmpty()
                when {
                    new.isNotEmpty() -> out[name] = new
                    // The guide is named after its project; a base number before `[000]` stays.
                    kind == "tasks" && NameFollowers.isGuideOf(name, sourceProject) ->
                        out[name] = NameFollowers.guideRenamed(name, targetProject)
                    else -> missingNames += "$kind: $name"
                }
            }
            return out
        }
        val taskNames = table("tasks", tasks.map { it.name }, recipe.names.tasks)
        val profileNames = table("profiles", profiles.map { it.name }, recipe.names.profiles)
        val sceneNames = table("scenes", scenes.map { it.name }, recipe.names.scenes)

        // Item notes: the ones the source has (kept for their group), minus dropped items.
        val exportedByTab: Map<String, Set<String>> = mapOf(
            "tasks" to tasks.mapTo(LinkedHashSet()) { it.name },
            "profiles" to profiles.mapTo(LinkedHashSet()) { it.name },
            "scenes" to scenes.mapTo(LinkedHashSet()) { it.name },
        )
        val metas = source.itemMeta.filter { it.itemName in exportedByTab[it.tab].orEmpty() }
        // Groups still in use: the ones an exported item sits in, and their parents.
        val usedGroups = LinkedHashSet<Pair<String, String>>()
        metas.forEach { m -> m.groupName?.let { usedGroups += m.tab to it } }
        var grew = true
        while (grew) {
            grew = false
            source.groups.forEach { g ->
                val parent = g.parentGroupName
                if (parent != null && (g.tab to g.name) in usedGroups && usedGroups.add(g.tab to parent)) grew = true
            }
        }
        val groups = source.groups.filter { (it.tab to it.name) in usedGroups }
        val groupNames = table("groups", groups.map { it.name }.distinct(), recipe.names.groups)

        // ---- duplicates -----------------------------------------------------------------------
        val duplicateNames = ArrayList<String>()
        fun duplicates(kind: String, names: Collection<String>) {
            names.groupingBy { it.lowercase() }.eachCount().filterValues { it > 1 }.keys.sorted()
                .forEach { lower -> duplicateNames += "$kind: " + names.first { it.lowercase() == lower } }
        }
        duplicates("tasks", taskNames.values)
        duplicates("profiles", profileNames.values)
        duplicates("scenes", sceneNames.values)
        groups.groupBy { it.tab }.forEach { (tab, inTab) ->
            duplicates("groups ($tab)", inTab.mapNotNull { groupNames[it.name] })
        }

        // ---- the rewriting --------------------------------------------------------------------
        val dangling = LinkedHashSet<String>()
        val untranslated = ArrayList<Remaining>()
        val known = HashSet<String>().apply {
            source.tasks.forEach { add(it.name) }; source.profiles.forEach { add(it.name) }; source.scenes.forEach { add(it.name) }
        }

        /** A value used as a name: its new name; itself when it may stay; and a dangling entry otherwise. */
        fun reference(value: String, names: Map<String, String>, where: String, strict: Boolean = true): String {
            val name = value.trim()
            if (name.isEmpty() || '%' in name) return value
            names[name]?.let { return it }
            if (name in external) return value
            if (name in drop && name in known) { dangling += "$where → $name (dropped)"; return value }
            if (strict) dangling += "$where → $name (not part of the export)"
            return value
        }

        // Names as a text quotes them: 「full」, 「short」 for a task, and the project itself.
        val quoted = LinkedHashMap<String, String>()
        (taskNames.entries + profileNames.entries + sceneNames.entries + groupNames.entries)
            .sortedWith(compareByDescending<Map.Entry<String, String>> { it.key.length }.thenBy { it.key })
            .forEach { (old, new) -> quoted.putIfAbsent(old, new) }
        // The project before the short forms: 「健康」 is the project, not its guide `健康 -- [000]`.
        quoted.putIfAbsent(sourceProject, targetProject)
        taskNames.entries.sortedWith(compareByDescending<Map.Entry<String, String>> { it.key.length }.thenBy { it.key })
            .forEach { (old, new) ->
                val short = old.substringBefore(" -- [").trim()
                if (short.isNotEmpty() && short != old) quoted.putIfAbsent(short, new)
            }

        fun rewriteQuoted(text: String, open: Char, close: Char): String {
            if (open !in text) return text
            val out = StringBuilder(text.length)
            var i = 0
            while (i < text.length) {
                val c = text[i]
                if (c != open) { out.append(c); i++; continue }
                val end = text.indexOf(close, i + 1)
                if (end < 0) { out.append(text, i, text.length); break }
                val inner = text.substring(i + 1, end)
                // A name inside a text that is %-expanded writes its own `%` twice.
                val new = quoted[inner] ?: quoted[inner.replace("%%", "%")]?.replace("%", "%%")
                if (new != null) {
                    out.append(open).append(new).append(close)
                    i = end + 1
                } else {
                    out.append(c); i++
                }
            }
            return out.toString()
        }

        fun rewriteLinks(text: String, where: String): String {
            if (!text.contains("task://", ignoreCase = true)) return text
            return TASK_LINK.replace(text) { match ->
                val encoded = match.groupValues[2]
                val name = runCatching { URLDecoder.decode(encoded, "UTF-8") }.getOrNull()?.trim()
                if (name.isNullOrEmpty() || '%' in name || '$' in name) return@replace match.value
                val new = taskNames[name]
                when {
                    new != null -> match.groupValues[1] + URLEncoder.encode(new, "UTF-8").replace("+", "%20")
                    name in external -> match.value
                    else -> {
                        dangling += "$where → $name (${if (name in drop && name in known) "dropped" else "not part of the export"})"
                        match.value
                    }
                }
            }
        }

        fun rewriteFold(text: String): String {
            val old = "{fold:info-$sourceProject"
            if (old !in text) return text
            val out = StringBuilder(text.length)
            var i = 0
            while (true) {
                val at = text.indexOf(old, i)
                if (at < 0) { out.append(text, i, text.length); break }
                val after = text.getOrNull(at + old.length)
                out.append(text, i, at)
                // Only the key of this project: `{fold:info-健康}` and `{fold:info-健康-cs}`, not `…-健康法}`.
                out.append(if (after == '}' || after == '-') "{fold:info-$targetProject" else old)
                i = at + old.length
            }
            return out.toString()
        }

        fun rewriteText(text: String, where: String): String =
            rewriteFold(rewriteQuoted(rewriteQuoted(rewriteLinks(text, where), '「', '」'), '„', '“'))

        fun noteUntranslated(item: String, raw: Map<String, String>, declared: Set<String>) {
            val bases = LinkedHashMap<String, MutableSet<String>>()
            raw.forEach { (key, value) ->
                val variant = ArgLanguage.variantOf(key, declared) ?: return@forEach
                if (value.isNotBlank()) bases.getOrPut(variant.base) { LinkedHashSet() }.add(variant.language)
            }
            bases.forEach { (base, languages) ->
                if (language !in languages) untranslated += Remaining(item, base, sample(raw[base].orEmpty(), 0))
            }
        }

        // Settings: which variables are blanked, set, flagged.
        fun clean(name: String) = name.trim().removePrefix("%")
        val blank = recipe.settings.blank.map(::clean).toSet()
        val set = recipe.settings.set.mapKeys { clean(it.key) }
        val flagged = blank + set.keys + recipe.keep.map(::clean)
        var settingsKept = 0

        val outTasks = tasks.map { task ->
            val newName = taskNames[task.name] ?: task.name
            val actions = task.actions
                .filterNot { options.removeStepNotes && it.type == "flow.comment" }
                .mapIndexed { index, action ->
                    val where = "task “${task.name}” step ${index + 1} (${action.type})"
                    val declared = declaredKeys(action.type)
                    noteUntranslated(where, action.args, declared)
                    var args: Map<String, String> = promotedArgs(action.args, language, declared)
                    args = args.mapValues { (key, value) ->
                        when {
                            NameFollowers.holdsTaskName(action.type, key) -> reference(value, taskNames, "$where “$key”")
                            key == "profile" && action.type.startsWith("profile.") -> reference(value, profileNames, "$where “$key”")
                            key == "scene" && action.type.startsWith("scene.") -> reference(value, sceneNames, "$where “$key”")
                            key == "scenes" && action.type == "scene.gestures" -> value.lines().joinToString("\n") { line ->
                                line.split(",").joinToString(",") { part ->
                                    sceneNames[part.trim()]?.let { part.replace(part.trim(), it) } ?: part
                                }
                            }
                            key == "project" && value.trim().equals(sourceProject, ignoreCase = true) -> targetProject
                            key == "links" && value.trim().equals(sourceProject, ignoreCase = true) -> targetProject
                            key == "title" && value.trim() == sourceProject -> targetProject
                            else -> rewriteText(value, "$where “$key”")
                        }
                    }
                    if (action.type == "var.set") {
                        val variable = clean(args["name"].orEmpty())
                        if (variable in flagged) {
                            val next = LinkedHashMap(args)
                            if (variable in blank) next["value"] = ""
                            set[variable]?.let { next["value"] = it }
                            next[ImportKeeps.FLAG] = "true"
                            args = next
                            settingsKept++
                        }
                    }
                    action.copy(label = if (options.removeStepNotes) null else action.label, args = args)
                }
            task.copy(name = newName, projectName = targetProject, actions = actions)
        }

        val outProfiles = profiles.map { profile ->
            val where = "profile “${profile.name}”"
            profile.copy(
                name = profileNames[profile.name] ?: profile.name,
                projectName = targetProject,
                enterTaskName = reference(profile.enterTaskName, taskNames, "$where enter task"),
                exitTaskName = reference(profile.exitTaskName, taskNames, "$where exit task"),
            )
        }

        val outScenes = scenes.map { scene ->
            scene.copy(
                name = sceneNames[scene.name] ?: scene.name,
                projectName = targetProject,
                elements = scene.elements.mapIndexed { index, element ->
                    val where = "scene “${scene.name}” element ${index + 1} (${element.type})"
                    noteUntranslated(where, element.config, SceneLanguage.DECLARED_KEYS)
                    val config = promotedArgs(element.config, language, SceneLanguage.DECLARED_KEYS).mapValues { (key, value) ->
                        when {
                            key in GESTURE_KEYS -> reference(value, taskNames, "$where “$key”")
                            SCENE_TASK_KEY.containsMatchIn(key) && value.trim() in known ->
                                reference(value, taskNames, "$where “$key”")
                            else -> rewriteText(value, "$where “$key”")
                        }
                    }
                    element.copy(
                        config = config,
                        tapTaskName = reference(element.tapTaskName, taskNames, "$where tap task"),
                        longPressTaskName = reference(element.longPressTaskName, taskNames, "$where long-press task"),
                    )
                },
            )
        }

        // ---- notes ----------------------------------------------------------------------------
        val missingNotes = ArrayList<String>()
        val newNameByTab = mapOf("tasks" to taskNames, "profiles" to profileNames, "scenes" to sceneNames)
        val seenMeta = HashSet<Pair<String, String>>()
        val outMeta = ArrayList<ItemMetaDto>()
        metas.forEach { m ->
            seenMeta += m.tab to m.itemName
            val note = recipe.notes.of(m.tab)[m.itemName].orEmpty()
            if (note.isBlank() && m.note.isNotBlank()) missingNotes += "${m.tab}: ${m.itemName}"
            outMeta += m.copy(
                projectName = targetProject,
                itemName = newNameByTab.getValue(m.tab)[m.itemName] ?: m.itemName,
                note = note,
                groupName = m.groupName?.let { groupNames[it] ?: it },
            )
        }
        // A note the recipe has for an item that had none here.
        exportedByTab.forEach { (tab, names) ->
            names.sorted().forEach { name ->
                val note = recipe.notes.of(tab)[name].orEmpty()
                if (note.isNotBlank() && (tab to name) !in seenMeta) {
                    outMeta += ItemMetaDto(tab, targetProject, newNameByTab.getValue(tab)[name] ?: name, note)
                }
            }
        }
        val outGroups = groups.map { g ->
            val note = recipe.notes.groups[g.name].orEmpty()
            if (note.isBlank() && g.note.isNotBlank()) missingNotes += "groups: ${g.name}"
            g.copy(
                projectName = targetProject,
                name = groupNames[g.name] ?: g.name,
                note = note,
                parentGroupName = g.parentGroupName?.let { groupNames[it] ?: it },
            )
        }
        if (recipe.description.isBlank()) missingNotes += "project: $sourceProject"

        // ---- recipe entries for what is gone --------------------------------------------------
        val stale = ArrayList<String>()
        fun staleKeys(what: String, keys: Collection<String>, present: Collection<String>) {
            keys.filter { it !in present }.sorted().forEach { stale += "$what: $it" }
        }
        staleKeys("names.tasks", recipe.names.tasks.keys, source.tasks.map { it.name })
        staleKeys("names.profiles", recipe.names.profiles.keys, source.profiles.map { it.name })
        staleKeys("names.scenes", recipe.names.scenes.keys, source.scenes.map { it.name })
        staleKeys("names.groups", recipe.names.groups.keys, source.groups.map { it.name })
        staleKeys("notes.tasks", recipe.notes.tasks.keys, source.tasks.map { it.name })
        staleKeys("notes.profiles", recipe.notes.profiles.keys, source.profiles.map { it.name })
        staleKeys("notes.scenes", recipe.notes.scenes.keys, source.scenes.map { it.name })
        staleKeys("notes.groups", recipe.notes.groups.keys, source.groups.map { it.name })
        staleKeys("drop", drop, known)

        // ---- 6. the one variable --------------------------------------------------------------
        val aliasVariable = clean(recipe.aliasVariable)
        val outVariables = if (aliasVariable.isEmpty()) emptyList() else listOf(
            VariableDto(
                name = aliasVariable,
                value = taskNames.entries.joinToString("\n") { (old, new) -> "$old\t$new" },
                projectName = targetProject,
            ),
        )

        val project = source.projects.single()
        val bundle = BundleFile(
            schemaVersion = source.schemaVersion,
            appVersion = source.appVersion,
            exportedAtEpochMs = source.exportedAtEpochMs,
            metadata = BundleMetadata(
                name = targetProject,
                description = recipe.description,
                capabilityRequirements = source.metadata.capabilityRequirements
                    .filter { requirement -> outTasks.any { task -> task.actions.any { it.type == requirement.actionId } } },
            ),
            projects = listOf(project.copy(name = targetProject, description = recipe.description)),
            tasks = outTasks,
            profiles = outProfiles,
            variables = outVariables,
            scenes = outScenes,
            templates = emptyList(),
            sort = source.sort,
            groups = outGroups,
            itemMeta = outMeta,
        )

        // ---- 7. what must not leave, and what is still Japanese ------------------------------
        val text = encode(bundle)
        val strings = ArrayList<String>()
        collectStrings(json.encodeToJsonElement(bundle), strings)
        val leaks = ArrayList<String>()
        val tooShort = ArrayList<String>()
        recipe.private.map(::clean).distinct().forEach { name ->
            val value = variables[name]?.trim().orEmpty()
            when {
                value.isEmpty() -> Unit
                value.length < MIN_PRIVATE_LENGTH -> tooShort += name
                strings.any { it.contains(value, ignoreCase = true) } || text.contains(value, ignoreCase = true) ->
                    leaks += "the present value of %$name"
            }
        }
        val macs = strings.count { MAC.containsMatchIn(it) }
        if (macs > 0) leaks += "a Bluetooth address, in $macs place${if (macs == 1) "" else "s"}"
        if (strings.any { OWN_STORAGE in it }) leaks += "a path under $OWN_STORAGE"

        val allow = recipe.allowNames.filter(String::isNotEmpty).sortedByDescending { it.length }
        val remaining = ArrayList<Remaining>()
        fun look(item: String, key: String, value: String?) {
            if (value.isNullOrEmpty()) return
            var cleaned: String = value
            allow.forEach { cleaned = cleaned.replace(it, " ") }
            val at = cleaned.indexOfFirst(::isJapanese)
            if (at >= 0) remaining += Remaining(item, key, sample(cleaned, at))
        }
        look("project", "name", targetProject)
        look("project", "description", recipe.description)
        outTasks.forEach { task ->
            look("task “${task.name}”", "name", task.name)
            task.actions.forEachIndexed { index, action ->
                val item = "task “${task.name}” step ${index + 1} (${action.type})"
                look(item, "label", action.label)
                look(item, "condition", action.condition)
                action.args.forEach { (key, value) -> look(item, key, value) }
            }
        }
        outProfiles.forEach { profile ->
            look("profile “${profile.name}”", "name", profile.name)
            profile.contexts.forEachIndexed { index, context ->
                context.config.forEach { (key, value) -> look("profile “${profile.name}” context ${index + 1}", key, value) }
            }
        }
        outScenes.forEach { scene ->
            look("scene “${scene.name}”", "name", scene.name)
            scene.elements.forEachIndexed { index, element ->
                element.config.forEach { (key, value) -> look("scene “${scene.name}” element ${index + 1} (${element.type})", key, value) }
            }
        }
        outGroups.forEach { g -> look("group “${g.name}”", "name", g.name); look("group “${g.name}”", "note", g.note) }
        outMeta.forEach { m -> look("${m.tab.removeSuffix("s")} “${m.itemName}”", "note", m.note) }

        val shipped = outTasks.map { it.name } + outProfiles.map { it.name } + outScenes.map { it.name }
        val report = Report(
            sourceProject = sourceProject,
            targetProject = targetProject,
            language = language,
            guide = outTasks.firstOrNull { NameFollowers.isGuideOf(it.name, targetProject) }?.name.orEmpty(),
            tasks = outTasks.size,
            profiles = outProfiles.size,
            scenes = outScenes.size,
            groups = outGroups.size,
            settingsKept = settingsKept,
            dropped = dropped,
            missingNames = missingNames,
            duplicateNames = duplicateNames,
            dangling = dangling.toList(),
            leaks = leaks,
            other = other,
            tooShortToCheck = tooShort,
            missingNotes = missingNotes,
            untranslated = untranslated,
            remainingJapanese = remaining,
            staleRecipeEntries = stale,
            removed = recipe.shipped.filter { it !in shipped }.distinct(),
            shipped = shipped,
        )
        return Result(bundle.takeIf { report.ok }, report)
    }

    private fun collectStrings(element: JsonElement, into: MutableList<String>) {
        when (element) {
            is JsonObject -> element.forEach { (key, value) -> into += key; collectStrings(value, into) }
            is JsonArray -> element.forEach { collectStrings(it, into) }
            is JsonPrimitive -> if (element.isString) into += element.content
        }
    }

    /** Kana or kanji — what a text in another language should no longer hold. */
    fun isJapanese(c: Char): Boolean =
        c in '぀'..'ヿ' || c in '㐀'..'䶿' || c in '一'..'鿿' || c in 'ｦ'..'ﾟ'

    private fun sample(text: String, at: Int): String {
        val from = (at - 12).coerceAtLeast(0)
        val to = (at + 28).coerceAtMost(text.length)
        return (if (from > 0) "…" else "") + text.substring(from, to).replace('\n', ' ') + (if (to < text.length) "…" else "")
    }
}
