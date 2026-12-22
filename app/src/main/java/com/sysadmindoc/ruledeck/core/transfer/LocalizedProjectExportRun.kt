package com.sysadmindoc.ruledeck.core.transfer

import android.content.Context
import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import com.sysadmindoc.ruledeck.core.storage.AppDatabase
import com.sysadmindoc.ruledeck.i18n.trIn
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The directory a project was last exported into — offered again by the next export, in the
 * “Export in another language…” dialog and by a `project.export` step that names no directory.
 *
 * A real path (`/storage/emulated/0/tmp`), in the app's own preferences `project_export`, key `dir`.
 * Not the backup directory of 保存復元: an export for somebody else does not belong among backups.
 */
object ProjectExportDirectory {
    private const val PREFS = "project_export"
    private const val KEY_DIR = "dir"

    fun get(context: Context): String =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_DIR, null)?.trim().orEmpty()

    fun set(context: Context, path: String) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_DIR, path.trim()).apply()
    }
}

/** A text in the language somebody ELSE reads. Called as `say.tr` with a literal, so the coverage test finds it. */
class Say(private val language: String?) {
    fun tr(text: String, vararg args: Any?): String =
        if (language == null) com.sysadmindoc.ruledeck.i18n.tr(text, *args) else trIn(language, text, *args)
}

/**
 * Runs [LocalizedProjectExport] on a project of this phone and writes what it gives: the bundle, a
 * note beside it, and the recipe's `shipped` list.
 *
 * Nothing is written when a check fails.
 */
object LocalizedProjectExportRun {

    data class Outcome(
        val report: LocalizedProjectExport.Report,
        /** The bundle, when it was written. */
        val file: File? = null,
        /** The note beside it. */
        val note: File? = null,
    ) {
        val ok: Boolean get() = file != null
    }

    /** The languages [projectId] has a recipe for, with the recipe's text. */
    suspend fun recipes(db: AppDatabase, projectId: Long): Map<String, String> =
        db.variableDao().getAll()
            .filter { it.projectId == projectId && !it.isSecret }
            .mapNotNull { row -> ExportRecipe.languageOf(row.name)?.let { it to row.value } }
            .sortedBy { it.first }
            .toMap(LinkedHashMap())

    /** The file name stem of an export: the project's new name, without what a file name cannot hold. */
    fun fileStem(targetProject: String, language: String, stamp: String): String =
        targetProject.map { if (it == '/' || it == '\\' || it == ':' || it.isISOControl()) '_' else it }.joinToString("").trim()
            .ifEmpty { "project" } + "_${language}_$stamp"

    fun stamp(now: Date = Date()): String = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(now)

    /**
     * Export the project [projectName] in [language] into [directory].
     *
     * A failure that is not one of the report's lists — no such project, no recipe, a directory
     * that cannot be written — comes back in [LocalizedProjectExport.Report.other].
     */
    suspend fun run(
        context: Context,
        db: AppDatabase,
        appVersion: String,
        projectName: String,
        language: String,
        directory: String,
        removeStepNotes: Boolean = true,
        now: Date = Date(),
    ): Outcome {
        fun failed(message: String) = Outcome(LocalizedProjectExport.Report(sourceProject = projectName, language = language, other = listOf(message)))

        val project = db.projectDao().getAll().firstOrNull { it.name.equals(projectName.trim(), ignoreCase = true) }
            ?: return failed("no such project: $projectName")
        val allRows = db.variableDao().getAll().filter { !it.isSecret }
        val rows = allRows.filter { it.projectId == project.id }
        // For the leak check a `private` variable may also be a super-global; the project's own wins.
        val presentValues = allRows.filter { it.projectId == 0L }.associate { it.name to it.value } + rows.associate { it.name to it.value }
        val recipeName = ExportRecipe.variableName(language)
        val recipeText = rows.firstOrNull { it.name == recipeName }?.value
            ?: return failed("the project has no %$recipeName")
        val recipe = ExportRecipe.parse(recipeText).getOrElse {
            return failed("%$recipeName cannot be read: ${it.message?.lineSequence()?.firstOrNull().orEmpty()}")
        }

        val taskIds = db.taskDao().getAll().filter { it.projectId == project.id }.map { it.id }.toSet()
        val profileIds = db.profileDao().getAll().filter { it.projectId == project.id }.map { it.id }.toSet()
        val sceneIds = db.sceneDao().getAll().filter { it.projectId == project.id }.map { it.id }.toSet()
        if (taskIds.isEmpty() && profileIds.isEmpty() && sceneIds.isEmpty()) return failed("project ${project.name} is empty")

        val stamp = stamp(now)
        val source = RuleDeckBundleCodec.toFile(
            RuleDeckBundleRepository(db).exportSelection(
                appVersion = appVersion,
                exportedAtEpochMs = now.time,
                profileIds = profileIds,
                taskIds = taskIds,
                sceneIds = sceneIds,
                includeVariables = false,
                name = "${project.name} $stamp",
            ),
        )
        val result = LocalizedProjectExport.convert(
            source = source,
            recipe = recipe,
            language = language,
            variables = presentValues,
            options = LocalizedProjectExport.Options(removeStepNotes = removeStepNotes),
        )
        val bundle = result.bundle ?: return Outcome(result.report)

        if (directory.isBlank()) return Outcome(result.report.copy(other = listOf("no directory chosen")))
        val dir = File(directory.trim())
        if (!dir.isDirectory && !dir.mkdirs()) return Outcome(result.report.copy(other = listOf("cannot create directory ${dir.path}")))
        val stem = fileStem(result.report.targetProject, language, stamp)
        val file = File(dir, "$stem.json")
        // Never “.log”: the phone's nightly clean-up deletes those.
        val note = File(dir, "$stem.txt")
        runCatching {
            file.writeText(LocalizedProjectExport.encode(bundle), Charsets.UTF_8)
            note.writeText(noteText(result.report, file.name, Say(language)), Charsets.UTF_8)
        }.onFailure {
            file.delete(); note.delete()
            return Outcome(result.report.copy(other = listOf("cannot write into ${dir.path}: ${it.message}")))
        }

        // The recipe remembers what went out, so the next export can say what is gone since.
        ExportRecipe.withShipped(recipeText, result.report.shipped)?.let { PersistentGlobalScope.setByHand(project.id, recipeName, it) }
        ProjectExportDirectory.set(context, dir.absolutePath)
        return Outcome(result.report, file, note)
    }

    /** The note that travels with the bundle, in the language of whoever imports it. */
    fun noteText(report: LocalizedProjectExport.Report, fileName: String, say: Say): String = buildString {
        appendLine(say.tr("“%1\$s” — a project for 白い熊 自由作業盤", report.targetProject))
        appendLine(say.tr("File: %1\$s", fileName))
        appendLine(say.tr("It holds %1\$d tasks, %2\$d profiles and %3\$d scenes.", report.tasks, report.profiles, report.scenes))
        appendLine()
        appendLine(say.tr("How to import"))
        appendLine(say.tr("1. In 白い熊 自由作業盤 press “+” and choose “Import JSON…”."))
        appendLine(say.tr("2. Pick this file."))
        appendLine(say.tr("3. On an update, choose “Into existing” for the project “%1\$s” and leave the items on overwrite. The settings you entered are kept.", report.targetProject))
        appendLine()
        appendLine(say.tr("The first time"))
        appendLine(say.tr("Run the task “%1\$s” and follow its first-time steps.", report.guide.ifEmpty { report.targetProject + " -- [000]" }))
        if (report.removed.isNotEmpty()) {
            appendLine()
            appendLine(say.tr("No longer part of the project — delete these by hand:"))
            report.removed.forEach { appendLine("- $it") }
        }
    }

    /**
     * What an export came to, as lines for a dialog, a failure message or a log: what was written,
     * the counts, what stops it, what to look at, what to delete on the other phone.
     */
    fun describe(outcome: Outcome, say: Say = Say(null)): List<String> {
        val r = outcome.report
        val out = ArrayList<String>()
        fun section(title: String, lines: List<String>) {
            if (lines.isEmpty()) return
            out += ""
            out += title
            lines.forEach { out += "· $it" }
        }
        if (outcome.file != null) {
            out += say.tr("Written: %1\$s", outcome.file.absolutePath)
            outcome.note?.let { out += say.tr("Note: %1\$s", it.absolutePath) }
        } else {
            out += say.tr("Nothing was written.")
        }
        if (r.targetProject.isNotEmpty() && (r.tasks + r.profiles + r.scenes) > 0) {
            out += say.tr("“%1\$s”: %2\$d tasks, %3\$d profiles, %4\$d scenes", r.targetProject, r.tasks, r.profiles, r.scenes)
            if (r.dropped.isNotEmpty()) out += say.tr("%1\$d left out", r.dropped.size)
            if (r.settingsKept > 0) out += say.tr("%1\$d settings keep their value on import", r.settingsKept)
        }
        section(say.tr("Stopped by"), r.other)
        section(say.tr("No name in the recipe"), r.missingNames)
        section(say.tr("The same new name twice"), r.duplicateNames)
        section(say.tr("Names something that is not exported"), r.dangling)
        section(say.tr("Must not leave this phone"), r.leaks)
        section(say.tr("To delete by hand on the other phone"), r.removed)
        section(say.tr("No note in the recipe"), r.missingNotes)
        section(say.tr("No text in this language"), r.untranslated.map { "${it.item} “${it.key}”: ${it.sample}" })
        section(say.tr("Still Japanese"), r.remainingJapanese.map { "${it.item} “${it.key}”: ${it.sample}" })
        section(say.tr("Too short to check"), r.tooShortToCheck.map { "%$it" })
        section(say.tr("In the recipe, but gone from the project"), r.staleRecipeEntries)
        return out
    }
}
