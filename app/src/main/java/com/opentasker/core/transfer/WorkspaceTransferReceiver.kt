package com.opentasker.core.transfer

import com.sysadmindoc.ruledeck.core.icons.TaskIconStore
import com.sysadmindoc.ruledeck.core.icons.TaskIcons
import com.sysadmindoc.ruledeck.core.transfer.*
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Environment
import com.sysadmindoc.ruledeck.BuildConfig
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.core.engine.EngineShutdown
import com.sysadmindoc.ruledeck.core.engine.executeAndLogTask
import com.sysadmindoc.ruledeck.core.storage.AutoStartSettings
import com.sysadmindoc.ruledeck.core.storage.BootStartSettings
import com.sysadmindoc.ruledeck.core.storage.ShutdownSettings
import com.opentasker.widget.SetWidgetNameReceiver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * External **workspace export / bundle import** bridge, driven over adb during the build-test loop
 * (`adb shell am broadcast …`), so the workspace can be exported to and re-imported from
 * `/sdcard/tmp` without touching the UI.
 *
 * - [ACTION_EXPORT_WORKSPACE]: write the full workspace as an RuleDeckBundle JSON. Optional
 *   [EXTRA_PATH] names the output file; default is `/sdcard/tmp/白い熊 自由作業盤.<stamp>.json`
 *   (the same name the manual Export All produces). The written path comes back as the ordered
 *   broadcast's result data.
 * - [ACTION_IMPORT_BUNDLE]: import the bundle JSON at [EXTRA_PATH] (a bare filename resolves
 *   against `/sdcard/tmp`) with the default strategies — merge projects, overwrite same-name
 *   items in place. The result data is a human-readable summary; warnings ride along in
 *   [EXTRA_WARNINGS].
 * - [ACTION_DELETE_ITEMS]: delete named workspace items — a bundle import can only add/overwrite,
 *   so headless cleanup (e.g. retiring a legacy feature's tasks/scenes/variables) needs this.
 *   [EXTRA_PATH] names a JSON manifest:
 *   `{"projectName": "...", "tasks": [...], "profiles": [...], "scenes": [...], "variables": [...]}`
 *   Items are resolved by (project, name); a shown scene is hidden first; variables are removed from
 *   BOTH the project bucket and the super bucket (pre-project-scoping residue); item notes are
 *   cleaned up. Unknown names are reported as warnings, never failures.
 * - [ACTION_EXPORT_DATA]: the full category ZIP ([SettingsBackup], every category) to `/sdcard/tmp/`
 *   ([EXTRA_PATH] optional `.zip` name, default `shiroikuma-jiyusagyoban_<stamp>.zip`). Written as
 *   `<name>.part` and renamed when complete; a long export answers "still running" and the caller
 *   waits for the final file. Feeds the workspace mirror's `data/` tree.
 * - [ACTION_RUN_TASK]: run a task by name — [EXTRA_TASK] (required) + [EXTRA_PROJECT] (optional
 *   project name to disambiguate). Runs through [executeAndLogTask] like a manual run and answers
 *   with success + duration. Exists so the dev loop can trigger a project's 起動/71 reload task
 *   right after a settings-bundle import (白い熊 2026-07-20: never leave that reload to the user).
 * - [ACTION_GENGOSHIMA_IMPORT]: file a 言語島 取込 text (terms, examples, sentences —
 *   `docs/gengoshima-import-format.md`) at [EXTRA_PATH], as the import window does; with
 *   [EXTRA_GENERATE] `true` the run that splits, voices and syncs them starts at once. A file with
 *   a line that cannot be read is refused whole, the lines named in the reply.
 * - [ACTION_GENGOSHIMA_TOKENS]: replace the word split (furigana, reading overrides) of named 言語島
 *   sentences — [EXTRA_PATH] names a [GengoshimaTokensManifest]. A sentence is changed only when its
 *   Japanese still matches the manifest's, so a correction worked out from an old export never lands
 *   on a sentence edited since; a `newJa` replaces the Japanese too, and `delete` removes sentences
 *   as the island editor does. With `generate` the 言語島 run starts after, and re-voices every
 *   sentence whose spoken text the new overrides changed. Exists for the 2026-10-24 sweep that made
 *   the audio agree with the furigana, and for any later one.
 *
 * No permission (adb shell can't hold one): the broadcast must be explicit AND carry the shared
 * protocol extra, same gate as the other bridges. [Activity.RESULT_OK] = done;
 * [Activity.RESULT_FIRST_USER] = failed, message in [EXTRA_ERROR] / result data.
 */
/** Manifest for [WorkspaceTransferReceiver.ACTION_DELETE_ITEMS] — names resolved within [projectName]. */
@kotlinx.serialization.Serializable
data class DeleteItemsManifest(
    val projectName: String,
    val tasks: List<String> = emptyList(),
    val profiles: List<String> = emptyList(),
    val scenes: List<String> = emptyList(),
    val variables: List<String> = emptyList(),
)

/** Manifest for [WorkspaceTransferReceiver.ACTION_GENGOSHIMA_TOKENS]. */
@kotlinx.serialization.Serializable
data class GengoshimaTokensManifest(
    val sentences: List<Sentence> = emptyList(),
    /**
     * Sentences to delete, exactly as the island editor does: the row, its two recordings, a
     * tombstone so the run's sync removes the 暗記 note, and the island renumbered (2026-10-26: the
     * duplicated 151–155 of 相撲).
     */
    val delete: List<Deletion> = emptyList(),
    val generate: Boolean = false,
) {
    @kotlinx.serialization.Serializable
    data class Sentence(
        val id: Long,
        /** The Japanese the sentence must still have — the guard against a later edit. */
        val ja: String,
        val tokensJson: String,
        /**
         * A corrected Japanese text, replacing [ja] together with the words — for a name written
         * wrong (2026-10-26: 青錦 and 蒼錦 → 安青錦). Its new spoken text re-voices it on the run,
         * and the changed text and audio take it to 暗記 on the run's sync.
         */
        val newJa: String? = null,
        /**
         * A corrected source sentence — for a word 白い熊 had misspelt on purpose to steer the English
         * voice (2026-10-26: "Smaw" and "Smawdaw", now Sumo and Sumodo, which [EnglishSpeech]
         * respells for the voice instead). Re-voices the English on the run.
         */
        val newEn: String? = null,
    )

    /** A sentence to delete, named by id and guarded by its Japanese like a correction. */
    @kotlinx.serialization.Serializable
    data class Deletion(val id: Long, val ja: String)
}

class WorkspaceTransferReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.getIntExtra(SetWidgetNameReceiver.EXTRA_PROTOCOL, -1) != SetWidgetNameReceiver.PROTOCOL_VERSION) return
        if (!isOrderedBroadcast) return

        val app = context.applicationContext
        val action = intent.action
        val path = intent.getStringExtra(EXTRA_PATH)?.trim().orEmpty()

        // The gate (BridgeAuth): the switch, and — once 白い熊 approved a key — the PC's signature.
        // The two commands below are answered before it. Neither changes anything that counts:
        // the info holds no secret, and an offered key only WAITS until it is approved on the phone.
        when (action) {
            ACTION_BRIDGE_INFO -> {
                resultCode = Activity.RESULT_OK
                resultData = BridgeAuth.info(app)
                return
            }
            ACTION_BRIDGE_OFFER_KEY -> {
                if (!BridgeAuth.enabled(app)) {
                    resultCode = Activity.RESULT_FIRST_USER
                    resultData = "ERROR:control over adb is switched off on this phone (Settings → Export / Import)"
                    return
                }
                try {
                    val fingerprint = BridgeAuth.offerKey(app, intent.getStringExtra(BridgeAuth.EXTRA_KEY).orEmpty())
                    resultCode = Activity.RESULT_OK
                    resultData = "waiting for approval on the phone (Settings → Export / Import): $fingerprint"
                } catch (e: Exception) {
                    resultCode = Activity.RESULT_FIRST_USER
                    resultData = "ERROR:${e.message}"
                }
                return
            }
        }
        BridgeAuth.refuse(app, intent)?.let {
            resultCode = Activity.RESULT_FIRST_USER
            resultData = it
            return
        }
        // A signed command that reads a file names the file's SHA-256 inside the signed part:
        // `/sdcard/tmp` is writable by other apps, and a valid signature must not cover a swapped file.
        val signed = BridgeAuth.requireSignature(app)
        val expectedSha = intent.getStringExtra(BridgeAuth.EXTRA_SHA256)?.trim()?.lowercase().orEmpty()
        fun readChecked(file: File): String {
            val bytes = file.readBytes()
            if (signed) {
                require(expectedSha.isNotEmpty()) { "a signed command that reads a file must carry ${BridgeAuth.EXTRA_SHA256}" }
                require(BridgeAuth.sha256Hex(bytes) == expectedSha) { "${file.name} is not the file that was signed (SHA-256 differs)" }
            }
            return String(bytes, Charsets.UTF_8)
        }

        // Room DAOs are suspend-only — go async and answer from IO.
        //
        // **`goAsync()` is not a licence to take as long as the work takes.** A background broadcast
        // must be finished within 60 s or the system raises an ANR against the app — and it names
        // the broadcast, not the work, so it reads as the receiver being broken rather than the job
        // being slow. Pulling files off the band does exceed 60 s (2026-08-24: two ANRs, each
        // exactly one minute after a `バンド書類（Huawei）` run), and nothing in the old code bounded
        // it.
        //
        // So the reply is bounded and the work is not. Almost every command here answers in
        // milliseconds and keeps its synchronous result; one that outruns the budget releases the
        // broadcast with "still running" and carries on in the background, where it can take as long
        // as the band needs. [finished] makes sure exactly one of the two paths answers.
        val pending = goAsync()
        val finished = java.util.concurrent.atomic.AtomicBoolean(false)
        fun finish() { if (finished.compareAndSet(false, true)) pending.finish() }

        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope.launch {
            kotlinx.coroutines.delay(BROADCAST_BUDGET_MS)
            if (!finished.get()) {
                pending.setResultCode(Activity.RESULT_OK)
                pending.setResultData(
                    "still running after ${BROADCAST_BUDGET_MS / 1000}s — released the broadcast; " +
                        "the work continues and its own result is written where it normally goes",
                )
                finish()
            }
        }
        scope.launch {
            try {
                val repository = RuleDeckBundleRepository(RuleDeckApp_NoHilt.db)
                when (action) {
                    ACTION_EXPORT_WORKSPACE -> {
                        val file = if (path.isNotEmpty()) resolveInTmp(path) else defaultExportFile()
                        val bundle = repository.exportBundle(appVersion = BuildConfig.VERSION_NAME)
                        file.parentFile?.mkdirs()
                        file.writeText(RuleDeckBundleCodec.encode(bundle), Charsets.UTF_8)
                        pending.setResultCode(Activity.RESULT_OK)
                        pending.setResultData(file.absolutePath)
                        pending.setResultExtras(Bundle().apply {
                            putString(EXTRA_PATH, file.absolutePath)
                            putInt(EXTRA_COUNT_TASKS, bundle.tasks.size)
                            putInt(EXTRA_COUNT_PROFILES, bundle.profiles.size)
                            putInt(EXTRA_COUNT_SCENES, bundle.scenes.size)
                        })
                    }
                    ACTION_EXPORT_DATA -> {
                        // The whole category ZIP — workspace AND app data (健康, 言語島, maps, prefs,
                        // files) — for the workspace mirror's data/ tree (scripts/explode-data.py).
                        // Written as `.part` and renamed only when complete, because a large export
                        // outruns the broadcast budget: the caller is answered "still running" and
                        // waits for the final name, which never names a half-written file.
                        val file = if (path.isNotEmpty()) resolveInTmp(path) else resolveInTmp(SettingsBackup.exportFileName())
                        require(file.name.endsWith(".zip")) { "$EXTRA_PATH must name a .zip" }
                        file.parentFile?.mkdirs()
                        val part = File(file.parentFile, file.name + ".part")
                        try {
                            part.outputStream().use { out ->
                                SettingsBackup.export(
                                    app, RuleDeckApp_NoHilt.db, BuildConfig.VERSION_NAME,
                                    SettingsBackup.Cat.entries.toSet(), out,
                                )
                            }
                            check(part.renameTo(file)) { "cannot finalise ${file.name}" }
                        } finally {
                            part.delete()
                        }
                        pending.setResultCode(Activity.RESULT_OK)
                        pending.setResultData("${file.absolutePath}|${file.length()}")
                        pending.setResultExtras(Bundle().apply { putString(EXTRA_PATH, file.absolutePath) })
                    }
                    ACTION_IMPORT_BUNDLE -> {
                        require(path.isNotEmpty()) { "missing $EXTRA_PATH" }
                        val file = resolveInTmp(path)
                        require(file.isFile) { "no such file: ${file.absolutePath}" }
                        val bundle = RuleDeckBundleCodec.decode(readChecked(file))
                        val report = repository.importBundle(bundle)
                        pending.setResultCode(Activity.RESULT_OK)
                        pending.setResultData(
                            "imported ${report.insertedTasks} tasks, ${report.insertedProfiles} profiles, " +
                                "${report.insertedScenes} scenes, ${report.insertedVariables} variables, " +
                                "${report.insertedTemplates} templates from ${file.name}" +
                                (if (report.keptSettings > 0) " (${report.keptSettings} settings kept)" else "") +
                                (if (report.updatedDescriptions > 0) " (${report.updatedDescriptions} project descriptions updated)" else "")
                        )
                        val warnings = report.warnings + report.lossyWarnings
                        if (warnings.isNotEmpty()) {
                            pending.setResultExtras(Bundle().apply {
                                putStringArray(EXTRA_WARNINGS, warnings.toTypedArray())
                            })
                        }
                    }
                    ACTION_DELETE_ITEMS -> {
                        require(path.isNotEmpty()) { "missing $EXTRA_PATH" }
                        val file = resolveInTmp(path)
                        require(file.isFile) { "no such file: ${file.absolutePath}" }
                        val manifest = json.decodeFromString<DeleteItemsManifest>(readChecked(file))
                        val result = deleteItems(manifest)
                        pending.setResultCode(Activity.RESULT_OK)
                        pending.setResultData(result.summary)
                        if (result.warnings.isNotEmpty()) {
                            pending.setResultExtras(Bundle().apply {
                                putStringArray(EXTRA_WARNINGS, result.warnings.toTypedArray())
                            })
                        }
                    }
                    ACTION_GENGOSHIMA_IMPORT -> {
                        require(path.isNotEmpty()) { "missing $EXTRA_PATH" }
                        val file = resolveInTmp(path)
                        require(file.isFile) { "no such file: ${file.absolutePath}" }
                        val parsed = com.sysadmindoc.ruledeck.core.gengoshima.VocabImport.parse(readChecked(file))
                        // Nothing is filed around a line that could not be read: from here there is
                        // no preview to show it in, so the whole file is refused with the lines named.
                        require(parsed.problems.isEmpty()) {
                            "not imported — " + parsed.problems.joinToString("; ") { "line ${it.line}: ${it.message}" }
                        }
                        require(!parsed.empty) { "nothing to import in ${file.name}" }
                        val plan = com.sysadmindoc.ruledeck.core.gengoshima.VocabImporter.plan(parsed)
                        require(plan.ready) { "a block has no 島: line" }
                        val receipt = com.sysadmindoc.ruledeck.core.gengoshima.VocabImporter.file(app, parsed)
                        val generate = intent.getStringExtra(EXTRA_GENERATE)?.trim()?.lowercase() in setOf("true", "1")
                        val started = generate && com.sysadmindoc.ruledeck.core.gengoshima.GenerationRunner.start(
                            app, com.sysadmindoc.ruledeck.core.gengoshima.GengoshimaSettings.last(app),
                        )
                        pending.setResultCode(Activity.RESULT_OK)
                        pending.setResultData(
                            "imported ${receipt.summary} (already there: 語 ${plan.knownTerms} · 文 ${plan.knownSentences})" +
                                if (generate) if (started) " · 言語島 run started" else " · 言語島 run NOT started (already running?)" else "",
                        )
                    }
                    ACTION_GENGOSHIMA_TOKENS -> {
                        require(path.isNotEmpty()) { "missing $EXTRA_PATH" }
                        val file = resolveInTmp(path)
                        require(file.isFile) { "no such file: ${file.absolutePath}" }
                        val manifest = json.decodeFromString<GengoshimaTokensManifest>(readChecked(file))
                        val dao = RuleDeckApp_NoHilt.db.gengoshimaDao()
                        val warnings = mutableListOf<String>()
                        var changed = 0
                        for (row in manifest.sentences) {
                            val sentence = dao.sentence(row.id)
                            when {
                                sentence == null -> warnings += "no sentence ${row.id}"
                                sentence.ja != row.ja -> warnings += "sentence ${row.id} was edited since — left alone"
                                com.sysadmindoc.ruledeck.core.gengoshima.Translator.tokens(row.tokensJson).isEmpty() ->
                                    warnings += "sentence ${row.id}: the words do not parse — left alone"
                                row.newJa != null && row.newJa.isBlank() ->
                                    warnings += "sentence ${row.id}: empty new Japanese — left alone"
                                row.newEn != null && row.newEn.isBlank() ->
                                    warnings += "sentence ${row.id}: empty new English — left alone"
                                sentence.tokensJson != row.tokensJson || (row.newJa != null && row.newJa != sentence.ja) ||
                                    (row.newEn != null && row.newEn != sentence.en) -> {
                                    dao.updateSentence(
                                        sentence.copy(
                                            ja = row.newJa ?: sentence.ja,
                                            en = row.newEn ?: sentence.en,
                                            tokensJson = row.tokensJson,
                                            updatedAt = System.currentTimeMillis(),
                                        ),
                                    )
                                    changed++
                                }
                            }
                        }
                        var deleted = 0
                        val touchedIslands = mutableSetOf<Long>()
                        for (row in manifest.delete) {
                            val sentence = dao.sentence(row.id)
                            when {
                                sentence == null -> warnings += "no sentence ${row.id} to delete"
                                sentence.ja != row.ja -> warnings += "sentence ${row.id} was edited since — not deleted"
                                else -> {
                                    dao.deleteSentence(sentence.id)
                                    dao.insertTombstone(
                                        com.sysadmindoc.ruledeck.core.storage.GengoshimaTombstoneEntity(sentence.uuid, "sentence", System.currentTimeMillis()),
                                    )
                                    if (sentence.audioPath.isNotEmpty()) java.io.File(sentence.audioPath).delete()
                                    if (sentence.enAudioPath.isNotEmpty()) java.io.File(sentence.enAudioPath).delete()
                                    touchedIslands += sentence.islandId
                                    deleted++
                                }
                            }
                        }
                        for (islandId in touchedIslands) {
                            dao.sentences(islandId).forEachIndexed { k, s ->
                                if (s.position != k + 1) dao.updateSentence(s.copy(position = k + 1))
                            }
                        }
                        val started = manifest.generate && com.sysadmindoc.ruledeck.core.gengoshima.GenerationRunner.start(
                            app, com.sysadmindoc.ruledeck.core.gengoshima.GengoshimaSettings.last(app),
                        )
                        pending.setResultCode(Activity.RESULT_OK)
                        pending.setResultData(
                            "changed $changed of ${manifest.sentences.size} sentences" +
                                (if (manifest.delete.isEmpty()) "" else " · deleted $deleted of ${manifest.delete.size}") +
                                (if (manifest.generate) if (started) " · 言語島 run started" else " · 言語島 run NOT started (already running?)" else "") +
                                (if (warnings.isEmpty()) "" else " · ${warnings.size} warning(s)"),
                        )
                        if (warnings.isNotEmpty()) {
                            pending.setResultExtras(Bundle().apply { putStringArray(EXTRA_WARNINGS, warnings.toTypedArray()) })
                        }
                    }
                    ACTION_RUN_TASK -> {
                        // Only the RUN branch is gated by the shutdown flag: export / import / delete are
                        // pure workspace data and start nothing, so the dev loop keeps working on a
                        // stopped app. Running a task would restart automation, which "stopped" forbids.
                        require(!EngineShutdown.refuse(app, "adb bridge (run task)")) {
                            "白い熊 自由作業盤 is stopped — open the app to start it again"
                        }
                        val taskName = intent.getStringExtra(EXTRA_TASK)?.trim().orEmpty()
                        require(taskName.isNotEmpty()) { "missing $EXTRA_TASK" }
                        val projectName = intent.getStringExtra(EXTRA_PROJECT)?.trim().orEmpty()
                        val db = RuleDeckApp_NoHilt.db
                        val projectId = if (projectName.isEmpty()) null else
                            db.projectDao().getAll().firstOrNull { it.name.equals(projectName, ignoreCase = true) }?.id
                                ?: throw IllegalArgumentException("no such project: $projectName")
                        val matches = db.taskDao().getAll().filter {
                            it.name.equals(taskName, ignoreCase = true) &&
                                (projectId == null || it.projectId == projectId)
                        }
                        require(matches.isNotEmpty()) { "no such task: $taskName" }
                        require(matches.size == 1) {
                            "ambiguous task name: $taskName (${matches.size} matches — pass $EXTRA_PROJECT)"
                        }
                        val result = executeAndLogTask(
                            appContext = app,
                            db = db,
                            task = matches.single().toDomain(),
                            source = "adb bridge",
                            logTag = "WorkspaceTransfer",
                        )
                        pending.setResultCode(if (result.report.success) Activity.RESULT_OK else Activity.RESULT_FIRST_USER)
                        // Carry the first failure back to the caller. Without it an adb-driven run
                        // reports only "success=false" and the reason is stranded in the on-device run
                        // log, which is exactly the wrong place when the caller is a script.
                        val reason = result.skippedReason
                            ?: result.report.results
                                .firstNotNullOfOrNull { (it as? ActionResult.Failure)?.message }
                        pending.setResultData(
                            "ran '$taskName': success=${result.report.success} in ${result.report.durationMs}ms" +
                                if (reason.isNullOrBlank()) "" else " — $reason"
                        )
                    }
                    ACTION_SET_ICONS -> {
                        // Icons only: no task is imported again, so no profile loses its task and no
                        // value of a settings task is touched.
                        val projectName = intent.getStringExtra(EXTRA_PROJECT)?.trim().orEmpty()
                        require(projectName.isNotEmpty()) { "missing $EXTRA_PROJECT" }
                        val pkg = intent.getStringExtra(EXTRA_APP)?.trim().orEmpty()
                        val scope = intent.getStringExtra(EXTRA_SCOPE)?.trim().orEmpty().ifEmpty { "both" }
                        require(scope in setOf("both", "project", "tasks")) { "$EXTRA_SCOPE is both, project or tasks" }
                        val db = RuleDeckApp_NoHilt.db
                        val project = db.projectDao().getAll().firstOrNull { it.name.equals(projectName, ignoreCase = true) }
                            ?: throw IllegalArgumentException("no such project: $projectName")
                        val made = when {
                            pkg.isNotEmpty() -> TaskIconStore.saveFromApp(app, pkg) ?: throw IllegalArgumentException("no icon of the app: $pkg")
                            path.isNotEmpty() -> TaskIconStore.saveFromUri(app, android.net.Uri.fromFile(resolveInTmp(path)))
                                ?: throw IllegalArgumentException("no picture at: $path")
                            else -> throw IllegalArgumentException("missing $EXTRA_APP or $EXTRA_PATH")
                        }
                        var set = 0
                        if (scope != "project") {
                            set = TaskIcons.set(db.taskDao().getAll().filter { it.projectId == project.id }.map { it.toDomain() }, made)
                        }
                        if (scope != "tasks") {
                            if (project.icon.startsWith("p:")) TaskIconStore.delete(project.icon.removePrefix("p:"))
                            db.projectDao().update(project.copy(icon = "p:$made"))
                        } else {
                            TaskIconStore.delete(made)
                        }
                        pending.setResultCode(Activity.RESULT_OK)
                        pending.setResultData("icons of '${project.name}': " + (if (scope != "tasks") "project set, " else "") + "$set tasks set")
                    }
                    ACTION_SET_STARTUP_TASKS -> {
                        // Configuration, not automation, so it is NOT gated by the shutdown flag —
                        // setting what should run on exit has to work on a stopped app too.
                        // Tasks are named, never id'd (the workspace's reference-by-name rule); an
                        // omitted extra leaves that list alone, an empty string clears it.
                        val db = RuleDeckApp_NoHilt.db
                        val projectName = intent.getStringExtra(EXTRA_PROJECT)?.trim().orEmpty()
                        val projectId = if (projectName.isEmpty()) null else
                            db.projectDao().getAll().firstOrNull { it.name.equals(projectName, ignoreCase = true) }?.id
                                ?: throw IllegalArgumentException("no such project: $projectName")
                        val allTasks = db.taskDao().getAll()
                        fun resolve(names: String): List<Long> = names.split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                            .map { name ->
                                val matches = allTasks.filter {
                                    it.name.equals(name, ignoreCase = true) &&
                                        (projectId == null || it.projectId == projectId)
                                }
                                require(matches.isNotEmpty()) { "no such task: $name" }
                                require(matches.size == 1) {
                                    "ambiguous task name: $name (${matches.size} matches — pass $EXTRA_PROJECT)"
                                }
                                matches.single().id
                            }
                        val summary = mutableListOf<String>()
                        // `resolve` still runs: it is what refuses an unknown or ambiguous name, so
                        // the list can only ever be set to tasks that exist. The NAMES are what get
                        // stored — see AutoStartSettings.KEY for why an id here was never safe.
                        intent.getStringExtra(EXTRA_START_TASKS)?.let { raw ->
                            val names = resolve(raw).mapNotNull { id -> allTasks.firstOrNull { it.id == id }?.name }
                            AutoStartSettings.set(app, names)
                            summary += "run-on-start = ${names.size} task(s)"
                        }
                        intent.getStringExtra(EXTRA_EXIT_TASKS)?.let { raw ->
                            val names = resolve(raw).mapNotNull { id -> allTasks.firstOrNull { it.id == id }?.name }
                            ShutdownSettings.set(app, names)
                            summary += "run-on-exit = ${names.size} task(s)"
                        }
                        intent.getStringExtra(EXTRA_BOOT_START)?.let { raw ->
                            val on = raw.trim().equals("true", ignoreCase = true) || raw.trim() == "1"
                            BootStartSettings.set(app, on)
                            summary += "start-on-boot = $on"
                        }
                        require(summary.isNotEmpty()) {
                            "nothing to set — pass $EXTRA_START_TASKS, $EXTRA_EXIT_TASKS or $EXTRA_BOOT_START"
                        }
                        pending.setResultCode(Activity.RESULT_OK)
                        pending.setResultData(summary.joinToString(", "))
                    }
                    ACTION_PROTECT_VARIABLES -> {
                        // Tightening only: a name gets the asked level where that is STRONGER than
                        // what it has. Lifting a protection is done on the phone, in the Variables tab.
                        val guard = com.sysadmindoc.ruledeck.core.engine.variables.VariableGuard
                        val level = when (intent.getStringExtra(EXTRA_LEVEL)?.trim()?.lowercase()) {
                            "import" -> com.sysadmindoc.ruledeck.core.engine.variables.VariableGuard.Level.IMPORT
                            "locked" -> com.sysadmindoc.ruledeck.core.engine.variables.VariableGuard.Level.LOCKED
                            else -> throw IllegalArgumentException("$EXTRA_LEVEL is import or locked")
                        }
                        val names = intent.getStringExtra(EXTRA_NAMES).orEmpty()
                            .split(',').map { guard.clean(it) }.filter { it.isNotEmpty() }
                        require(names.isNotEmpty()) { "missing $EXTRA_NAMES" }
                        val raised = names.filter { guard.raise(it, level) }
                        pending.setResultCode(Activity.RESULT_OK)
                        pending.setResultData(
                            "protection ${level.name.lowercase()}: raised ${raised.size} of ${names.size}" +
                                (if (raised.isEmpty()) "" else " (" + raised.joinToString(",") + ")") +
                                " · now: " + names.joinToString(",") { "$it=${guard.level(it).name.lowercase()}" },
                        )
                    }
                    else -> {
                        pending.setResultCode(Activity.RESULT_FIRST_USER)
                        pending.setResultData("unknown action: $action")
                    }
                }
            } catch (e: Exception) {
                pending.setResultCode(Activity.RESULT_FIRST_USER)
                val message = e.message ?: e.javaClass.simpleName
                pending.setResultData(message)
                pending.setResultExtras(Bundle().apply { putString(EXTRA_ERROR, message) })
            } finally {
                // A no-op when the watchdog already answered — the work still ran to completion, it
                // simply has no caller left to tell.
                finish()
            }
        }
    }

    private data class DeleteResult(val summary: String, val warnings: List<String>)

    private suspend fun deleteItems(manifest: DeleteItemsManifest): DeleteResult {
        val db = RuleDeckApp_NoHilt.db
        val warnings = mutableListOf<String>()
        // An empty name (or "Unfiled") targets the Unfiled bucket — items with no project at all, which
        // is where a scratch/test task lands. Without this they could only be deleted by hand in the UI.
        val unfiled = manifest.projectName.isBlank() || manifest.projectName.equals("Unfiled", ignoreCase = true)
        val project = if (unfiled) null else {
            db.projectDao().getAll().firstOrNull { it.name.equals(manifest.projectName, ignoreCase = true) }
                ?: throw IllegalArgumentException("no such project: ${manifest.projectName}")
        }
        val pid: Long? = project?.id
        var tasks = 0; var profiles = 0; var scenes = 0; var variables = 0

        // Profiles first, so nothing triggers a task while it's being removed; the engine reconciles
        // from the Room flow automatically.
        manifest.profiles.forEach { name ->
            val entity = db.profileDao().getAll().firstOrNull { it.projectId == pid && it.name.equals(name, ignoreCase = true) }
            if (entity == null) { warnings += "profile not found: $name"; return@forEach }
            db.profileDao().delete(entity)
            db.itemMetaDao().delete("profiles", entity.id.toString())
            profiles++
        }
        manifest.scenes.forEach { name ->
            val entity = db.sceneDao().getAll().firstOrNull { it.projectId == pid && it.name.equals(name, ignoreCase = true) }
            if (entity == null) { warnings += "scene not found: $name"; return@forEach }
            runCatching { com.sysadmindoc.ruledeck.scenes.SceneOverlayManager.hide(entity.id) }
            db.sceneDao().delete(entity)
            db.itemMetaDao().delete("scenes", entity.id.toString())
            scenes++
        }
        manifest.tasks.forEach { name ->
            val entity = db.taskDao().getAll().firstOrNull { it.projectId == pid && it.name.equals(name, ignoreCase = true) }
            if (entity == null) { warnings += "task not found: $name"; return@forEach }
            db.taskDao().delete(entity)
            db.itemMetaDao().delete("tasks", entity.id.toString())
            tasks++
        }
        manifest.variables.forEach { name ->
            // Project bucket + super bucket (a pre-project-scoping copy may linger in super).
            if (com.sysadmindoc.ruledeck.core.engine.variables.VariableGuard.refusesImport(name)) {
                warnings += "variable is protected on this phone — not deleted: $name"
                return@forEach
            }
            var hit = false
            val vpid = pid ?: 0L    // Unfiled variables live in the super bucket
            if (db.variableDao().get(vpid, name) != null) { db.variableDao().delete(vpid, name); hit = true }
            if (db.variableDao().get(0L, name) != null) { db.variableDao().delete(0L, name); hit = true }
            if (hit) variables++ else warnings += "variable not found: $name"
        }
        // Deletions above bypass PersistentGlobalScope — re-warm so the cache drops them too.
        if (manifest.variables.isNotEmpty()) {
            com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope.refreshFromDb()
        }
        return DeleteResult(
            "deleted $tasks tasks, $profiles profiles, $scenes scenes, $variables variables from ${project?.name ?: "Unfiled"}",
            warnings,
        )
    }

    /** An absolute path is used as-is; a bare filename / relative path lands in `/sdcard/tmp`. */
    private fun resolveInTmp(path: String): File =
        if (path.startsWith("/")) File(path)
        else File(File(Environment.getExternalStorageDirectory(), "tmp"), path)

    private fun defaultExportFile(): File {
        val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date())
        return resolveInTmp("白い熊 自由作業盤.$stamp.json")
    }

    companion object {
        private val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }
        const val ACTION_EXPORT_WORKSPACE = "shiroikuma.jiyusagyoban.action.EXPORT_WORKSPACE"
        const val ACTION_IMPORT_BUNDLE = "shiroikuma.jiyusagyoban.action.IMPORT_BUNDLE"
        const val ACTION_EXPORT_DATA = "shiroikuma.jiyusagyoban.action.EXPORT_DATA"
        const val ACTION_DELETE_ITEMS = "shiroikuma.jiyusagyoban.action.DELETE_ITEMS"
        /** Answers [BridgeAuth.info]: this phone's bridge id, and whether it wants signed commands. */
        const val ACTION_BRIDGE_INFO = "shiroikuma.jiyusagyoban.action.BRIDGE_INFO"
        /** Files the PC's public key ([BridgeAuth.EXTRA_KEY]) as the waiting key; 白い熊 approves it on the phone. */
        const val ACTION_BRIDGE_OFFER_KEY = "shiroikuma.jiyusagyoban.action.BRIDGE_OFFER_KEY"
        /**
         * Protect variables on this phone ([com.sysadmindoc.ruledeck.core.engine.variables.VariableGuard]):
         * [EXTRA_NAMES] comma-separated, [EXTRA_LEVEL] `import` or `locked`. It only ever tightens.
         */
        const val ACTION_PROTECT_VARIABLES = "shiroikuma.jiyusagyoban.action.PROTECT_VARIABLES"
        const val EXTRA_NAMES = "shiroikuma.jiyusagyoban.extra.NAMES"
        const val EXTRA_LEVEL = "shiroikuma.jiyusagyoban.extra.LEVEL"
        /**
         * How long the broadcast may be held open. Comfortably under Android's 60 s ceiling for a
         * background broadcast, with room for the reply itself to be delivered.
         */
        private const val BROADCAST_BUDGET_MS = 45_000L

        const val ACTION_RUN_TASK = "shiroikuma.jiyusagyoban.action.RUN_TASK"
        /**
         * Sets icons and nothing else: the icon of the project [EXTRA_PROJECT] and of every one of its tasks
         * becomes the icon of the app [EXTRA_APP], or the picture at [EXTRA_PATH]. [EXTRA_SCOPE] `project` or
         * `tasks` confines it to one of the two; omitted, both are set.
         */
        const val ACTION_SET_ICONS = "shiroikuma.jiyusagyoban.action.SET_ICONS"
        const val EXTRA_APP = "shiroikuma.jiyusagyoban.extra.APP"
        const val EXTRA_SCOPE = "shiroikuma.jiyusagyoban.extra.SCOPE"
        const val ACTION_GENGOSHIMA_TOKENS = "shiroikuma.jiyusagyoban.action.GENGOSHIMA_TOKENS"
        const val ACTION_SET_STARTUP_TASKS = "shiroikuma.jiyusagyoban.action.SET_STARTUP_TASKS"
        const val ACTION_GENGOSHIMA_IMPORT = "shiroikuma.jiyusagyoban.action.GENGOSHIMA_IMPORT"
        /** "true"/"1" — start the 言語島 run once [ACTION_GENGOSHIMA_IMPORT] has filed the text. */
        const val EXTRA_GENERATE = "shiroikuma.jiyusagyoban.extra.GENERATE"

        /** Comma-separated task NAMES for the run-on-start list; omit to leave it alone, "" to clear. */
        const val EXTRA_START_TASKS = "shiroikuma.jiyusagyoban.extra.START_TASKS"
        /** Comma-separated task NAMES for the run-on-exit list; omit to leave it alone, "" to clear. */
        const val EXTRA_EXIT_TASKS = "shiroikuma.jiyusagyoban.extra.EXIT_TASKS"
        /** "true"/"1" or "false"/"0" — whether a reboot starts the engine. */
        const val EXTRA_BOOT_START = "shiroikuma.jiyusagyoban.extra.BOOT_START"
        const val EXTRA_PATH = "shiroikuma.jiyusagyoban.extra.PATH"
        const val EXTRA_TASK = "shiroikuma.jiyusagyoban.extra.TASK"
        const val EXTRA_PROJECT = "shiroikuma.jiyusagyoban.extra.PROJECT"
        const val EXTRA_ERROR = "shiroikuma.jiyusagyoban.extra.ERROR"
        const val EXTRA_WARNINGS = "shiroikuma.jiyusagyoban.extra.WARNINGS"
        const val EXTRA_COUNT_TASKS = "shiroikuma.jiyusagyoban.extra.COUNT_TASKS"
        const val EXTRA_COUNT_PROFILES = "shiroikuma.jiyusagyoban.extra.COUNT_PROFILES"
        const val EXTRA_COUNT_SCENES = "shiroikuma.jiyusagyoban.extra.COUNT_SCENES"
    }
}
