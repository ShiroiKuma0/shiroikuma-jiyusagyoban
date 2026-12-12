package com.sysadmindoc.ruledeck.core.actions

import com.sysadmindoc.ruledeck.BuildConfig
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.core.transfer.LocalizedProjectExportRun
import com.sysadmindoc.ruledeck.core.transfer.ProjectExportDirectory
import com.sysadmindoc.ruledeck.core.transfer.RuleDeckBundleCodec
import com.sysadmindoc.ruledeck.core.transfer.RuleDeckBundleRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Write ONE project as an importable bundle — its tasks, profiles and scenes with their notes and
 * groups, and NO variables — into a directory (白い熊, 2026-11-17).
 *
 * This is the "clean setup" of a project: what a second phone imports to get the same automation
 * without the first phone's state. 携帯 is the case it was built for — a full export from the phone at
 * hand would carry its journal cursors, its conversation ids and its pseudo-SIMs to a relay, where
 * every one of them is wrong. Settings live in variables, so leaving the variables out is what makes
 * the copy clean; the new phone fills them by running the project's own settings task.
 *
 * The file is `<basename>_<yyyy-MM-dd_HH-mm-ss>.json` (never overwritten — a second export is a second
 * file), its path lands in `%<store>`.
 *
 * ## In another language (2026-12-11)
 *
 * With `language` (`cs`) the project is exported as its recipe `%Export_<language>` says
 * ([com.sysadmindoc.ruledeck.core.transfer.LocalizedProjectExport]): new names, the texts of that
 * language, no private values. The file is `<new project name>_<language>_<stamp>.json` with a note
 * `….txt` beside it; `basename` is not used. `%<store>_note` gets the note's path, `%<store>_report`
 * what the export came to, `%<store>_removed` the names to delete by hand on the other phone, one
 * per line. A failed check writes nothing and fails the step with the list.
 *
 * `dir` may be blank in both forms: the directory chosen last is then used
 * ([com.sysadmindoc.ruledeck.core.transfer.ProjectExportDirectory]).
 */
class ProjectExportAction : Action {
    override val id = "project.export"
    override val category = ActionCategory.APP
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val projectName = args["project"].orEmpty().trim()
        if (projectName.isEmpty()) return ActionResult.Failure("project name is required")
        val dirArg = args["dir"].orEmpty().trim().ifEmpty { ProjectExportDirectory.get(ctx.app) }
        if (dirArg.isEmpty()) return ActionResult.Failure("directory is required — none was given and none was chosen before")
        val store = args["store"]?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() } ?: "export_path"
        val basename = args["basename"]?.trim()?.takeIf { it.isNotEmpty() } ?: projectName
        val language = args["language"].orEmpty().trim().lowercase()

        val db = RuleDeckApp_NoHilt.db
        if (language.isNotEmpty()) {
            return withContext(Dispatchers.IO) {
                val outcome = LocalizedProjectExportRun.run(
                    context = ctx.app,
                    db = db,
                    appVersion = BuildConfig.VERSION_NAME,
                    projectName = projectName,
                    language = language,
                    directory = dirArg,
                    removeStepNotes = args["step_notes"]?.trim()?.lowercase() != "keep",
                )
                val said = LocalizedProjectExportRun.describe(outcome).joinToString("\n")
                ctx.variables.set("${store}_report", said)
                ctx.variables.set("${store}_removed", outcome.report.removed.joinToString("\n"))
                val file = outcome.file
                if (file == null) {
                    ctx.variables.set(store, "")
                    return@withContext ActionResult.Failure(said)
                }
                ctx.variables.set(store, file.absolutePath)
                ctx.variables.set("${store}_note", outcome.note?.absolutePath.orEmpty())
                ctx.variables.set("${store}_tasks", outcome.report.tasks.toString())
                ctx.variables.set("${store}_profiles", outcome.report.profiles.toString())
                ctx.variables.set("${store}_scenes", outcome.report.scenes.toString())
                ctx.logger("Exported project $projectName in $language as ${outcome.report.targetProject} → ${file.path}")
                ActionResult.Success
            }
        }
        return withContext(Dispatchers.IO) {
            val project = db.projectDao().getAll().firstOrNull { it.name.equals(projectName, ignoreCase = true) }
                ?: return@withContext ActionResult.Failure("no such project: $projectName")
            val taskIds = db.taskDao().getAll().filter { it.projectId == project.id }.map { it.id }.toSet()
            val profileIds = db.profileDao().getAll().filter { it.projectId == project.id }.map { it.id }.toSet()
            val sceneIds = db.sceneDao().getAll().filter { it.projectId == project.id }.map { it.id }.toSet()
            if (taskIds.isEmpty() && profileIds.isEmpty() && sceneIds.isEmpty()) {
                return@withContext ActionResult.Failure("project $projectName is empty")
            }
            val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date())
            val bundle = RuleDeckBundleRepository(db).exportSelection(
                appVersion = BuildConfig.VERSION_NAME,
                profileIds = profileIds,
                taskIds = taskIds,
                sceneIds = sceneIds,
                includeVariables = false,
                name = "${project.name} $stamp",
                description = "Clean setup of project ${project.name}: tasks, profiles and scenes, no variables.",
            )
            val dir = File(dirArg)
            if (!dir.isDirectory && !dir.mkdirs()) {
                return@withContext ActionResult.Failure("cannot create directory $dirArg")
            }
            val file = File(dir, "${basename}_$stamp.json")
            runCatching { file.writeText(RuleDeckBundleCodec.encode(bundle), Charsets.UTF_8) }
                .onFailure { return@withContext ActionResult.Failure("cannot write ${file.path}: ${it.message}") }
            ctx.variables.set(store, file.absolutePath)
            ctx.variables.set("${store}_tasks", taskIds.size.toString())
            ctx.variables.set("${store}_profiles", profileIds.size.toString())
            ctx.variables.set("${store}_scenes", sceneIds.size.toString())
            ctx.logger("Exported project ${project.name}: ${taskIds.size} tasks, ${profileIds.size} profiles, ${sceneIds.size} scenes → ${file.path}")
            ActionResult.Success
        }
    }
}
