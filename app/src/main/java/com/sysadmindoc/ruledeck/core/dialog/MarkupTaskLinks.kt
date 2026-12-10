package com.sysadmindoc.ruledeck.core.dialog

import android.content.Context
import android.content.Intent
import com.opentasker.core.dialog.DialogActivity
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.engine.EngineShutdown
import com.sysadmindoc.ruledeck.core.engine.executeAndLogTask
import com.sysadmindoc.ruledeck.i18n.tr
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Task names in a markup text that can be run by a tap — 「name」 in a project's guide
 * (白い熊, 2026-12-10: “it should be clickable, so that we can run it directly from the instructions.
 * And when it's done we'd still be back here”).
 *
 * The text dialog names the project its links belong to (`links` of `dialog.text`). A name is a link
 * when it is a task of that project, or of exactly one project anywhere — a guide sometimes sends
 * the reader to a neighbour's task. Names of profiles and scenes are not tasks and stay plain.
 *
 * **A tap asks first.** A guide also names tasks that must not be run in passing (one that forgets
 * a watch, one that replaces a list), and a thumb that scrolls lands on links. The question is an
 * ordinary text dialog, opened above the guide; the guide's own dialog is a separate window and
 * stays where it was, so whatever the task shows closes back onto it.
 *
 * The run does not belong to the dialog that started it: closing the guide must not cancel a task
 * that is half-way through.
 */
object MarkupTaskLinks {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** The names that are links for a text whose links belong to [project]. */
    suspend fun names(project: String): Set<String> = withContext(Dispatchers.IO) {
        runCatching {
            val db = RuleDeckApp_NoHilt.db
            val home = db.projectDao().getAll().firstOrNull { it.name.equals(project.trim(), ignoreCase = true) }?.id
            val tasks = db.taskDao().getAll()
            val unique = tasks.groupBy { it.name }.filterValues { it.size == 1 }.keys
            tasks.filter { it.projectId == home }.map { it.name }.toSet() + unique
        }.getOrDefault(emptySet())
    }

    /** Ask whether to run [name], and run it on yes. */
    fun ask(context: Context, project: String, name: String) {
        val app = context.applicationContext
        scope.launch {
            val id = UUID.randomUUID().toString()
            val answer = DialogBridge.register(id)
            val intent = Intent(app, DialogActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                putExtra(DialogActivity.EXTRA_ID, id)
                putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_TEXT)
                putExtra(DialogActivity.EXTRA_TITLE, tr("Run this task?"))
                putExtra(DialogActivity.EXTRA_TEXT, "「$name」")
                putExtra(DialogActivity.EXTRA_OK, tr("Run"))
                putExtra(DialogActivity.EXTRA_ICON, "run")
                putExtra(DialogActivity.EXTRA_ICON_IN_TITLE, true)
            }
            if (runCatching { app.startActivity(intent) }.isFailure) {
                DialogBridge.cancel(id)
                return@launch
            }
            if (answer.await() !is DialogOutcome.Confirmed) return@launch
            if (EngineShutdown.refuse(app, "guide link (run task)")) return@launch
            runCatching {
                val db = RuleDeckApp_NoHilt.db
                val task = withContext(Dispatchers.IO) {
                    val home = db.projectDao().getAll().firstOrNull { it.name.equals(project.trim(), ignoreCase = true) }?.id
                    val named = db.taskDao().getAll().filter { it.name == name }
                    named.firstOrNull { it.projectId == home } ?: named.singleOrNull()
                } ?: return@launch
                executeAndLogTask(appContext = app, db = db, task = task.toDomain(), source = "guide", logTag = "MarkupTaskLinks")
            }
        }
    }
}
