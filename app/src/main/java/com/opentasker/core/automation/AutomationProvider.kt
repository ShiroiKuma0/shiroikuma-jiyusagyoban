package com.opentasker.core.automation

import com.sysadmindoc.ruledeck.core.automation.*
import kotlinx.coroutines.launch
import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import com.sysadmindoc.ruledeck.scenes.Box
import com.sysadmindoc.ruledeck.scenes.SceneOverlayManager
import com.sysadmindoc.ruledeck.core.transfer.AutomationAuth
import com.sysadmindoc.ruledeck.core.transfer.SettingsBackup

/**
 * The data door: export this app's own state, and put it back, for a caller we can identify.
 *
 * ## Why a provider and not the broadcast receiver next to it
 *
 * Two reasons, and the first is the whole point of the redesign.
 *
 * **A broadcast cannot tell you who sent it.** The old contract's answer to that was a shared
 * secret, which cannot survive the wipe that this feature exists to recover from. A provider gets
 * the caller's identity from the framework for free — see [AutomationCallers] for what is actually
 * checked and why a package-name prefix would have been worse than the token it replaced.
 *
 * **A list needs a synchronous answer.** 応用管理 draws a row per installed app before any export
 * exists; a broadcast round trip per app to fill a list is the wrong shape entirely.
 *
 * ## What does NOT happen here
 *
 * The payload. `call()` validates, starts a foreground service and returns — tens of megabytes over
 * minutes inside a binder call would block the caller, report no progress, refuse cancellation and
 * die silently if this process were killed. The bytes go through a file descriptor the caller
 * opened, and the terminal answer comes back on the broadcast the family already proved on EMUI.
 *
 * ## Why a descriptor and not a path
 *
 * Because a backup is not a stable directory while it is being assembled. 応用管理 writes into a
 * temporary path and renames on commit; it encrypts and checksums **per file it knows about**. A
 * file this app dropped into that directory itself would be renamed out from under it, would sit in
 * plaintext inside an encrypted backup, and would be unverified rather than verified-and-failing
 * (応用管理, 2026-09-04). A descriptor is also a capability that **expires when it is closed** —
 * precisely the property a URI grant failed to give us on the 地図 contract, where the revoke
 * needed a five-minute floor because 地図 might not read for three minutes.
 *
 * It also means this app no longer needs `MANAGE_EXTERNAL_STORAGE` to be backed up. That permission
 * was only ever required because the old contract handed apps an absolute path.
 */
class AutomationProvider : ContentProvider() {

    override fun onCreate(): Boolean = true

    /**
     * Every method answers a [Bundle] with [KEY_RESULT] — `OK…` or `ERROR:…`, the same vocabulary
     * the broadcast contract uses, so a caller has one grammar to parse rather than two.
     *
     * A refusal is returned, never thrown: an exception across a binder reaches the caller as a
     * `RuntimeException` with our stack trace in it, which tells 白い熊 nothing and tells a
     * misbehaving caller rather more than it should.
     */
    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        val ctx = context ?: return fail("ERROR:not ready")

        // WHO, before WHAT. A caller we cannot identify gets the same answer whatever it asked for.
        when (val verdict = AutomationCallers.verify(ctx, callingPackage)) {
            is AutomationCallers.Verdict.Refused -> return fail(verdict.why)
            AutomationCallers.Verdict.Allowed -> Unit
        }
        // WHAT this caller may ask for. kxkb hands 言語島 its reviewed sentences and nothing else; 時間
        // runs one task about itself. Neither may export or restore this app's data.
        AutomationCallers.scopeRefusal(
            callingPackage, method,
            extras?.getString(KEY_TASK), extras?.getString(KEY_PROJECT), extras?.getString(KEY_TARGET_PACKAGE),
        )?.let { return fail(it) }
        // The two calls about a scroll bar grip read no data and change none, and an app's grip must
        // not go dead because the data door is switched off: they are answered before that switch
        // and without a token (docs/sister-app-contract-edge-gap.md).
        when (method) {
            METHOD_EDGE_GAP -> return edgeGap(callingPackage.orEmpty(), extras)
            METHOD_EDGE_SWIPE -> return edgeSwipe(callingPackage.orEmpty(), extras)
        }
        // Then the app's own switches — a token is ignored unless this app asks for one.
        AutomationAuth.refuse(ctx, extras?.getString(KEY_TOKEN))?.let { return fail(it) }

        return when (method) {
            METHOD_DESCRIBE -> ok(describe(ctx))
            METHOD_EXPORT -> start(ctx, extras, importing = false)
            METHOD_IMPORT -> start(ctx, extras, importing = true)
            com.sysadmindoc.ruledeck.core.gengoshima.GengoshimaIntake.METHOD -> ok(
                // Synchronous by contract: the returned uuids are the receipt (kxkb keeps everything
                // else queued). A few dozen rows — no service needed, unlike the export payload.
                kotlinx.coroutines.runBlocking {
                    com.sysadmindoc.ruledeck.core.gengoshima.GengoshimaIntake.accept(
                        com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt.db.gengoshimaDao(),
                        extras?.getString(KEY_ITEMS),
                    )
                },
            )
            METHOD_RUN_TASK -> ok(runTask(ctx, callingPackage.orEmpty(), extras))
            METHOD_LIST_TASKS -> listTasks()
            METHOD_CANCEL -> {
                AutomationJobs.cancel(extras?.getString(KEY_JOB_ID))
                ok("OK:cancelled")
            }
            else -> fail("ERROR:unknown method: $method")
        }
    }

    /**
     * The projects and their tasks, for a caller that lets 白い熊 choose one (白い熊 車's car keys):
     * `tasks` is a JSON array of `{"project", "task", "groups"}` in the order of the app's own lists
     * — projects as arranged, in each its groups (sub-groups first) and then its tasks outside any
     * group, tasks outside every project last. `groups` holds the names of the groups the task sits
     * in, outermost first, and is absent for a task directly in its project. Names only — a task is
     * addressed by its name, because an import gives it a new id.
     */
    private fun listTasks(): Bundle {
        val json = kotlinx.coroutines.runBlocking {
            val db = com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt.db
            val projects = db.projectDao().getAll()
            val tasks = db.taskDao().getAll()
            val groups = db.itemGroupDao().getForTab("tasks")
            val groupOfTask = db.itemMetaDao().getForTab("tasks").associate { it.itemKey to it.groupId }
            val out = org.json.JSONArray()
            listedTasks(
                projects.map { it.id to it.name },
                tasks.map { ListedTask(it.id, it.projectId, it.name, groupOfTask[it.id.toString()]) },
                groups.map { ListedGroup(it.id, it.projectId, it.parentGroupId, it.name, it.position) },
            ).forEach { e ->
                val o = org.json.JSONObject().put("project", e.project).put("task", e.task)
                if (e.groups.isNotEmpty()) o.put("groups", org.json.JSONArray(e.groups))
                out.put(o)
            }
            out.toString()
        }
        return ok("OK").apply { putString(KEY_TASKS, json) }
    }

    /**
     * Run a named task about one app — it replaced the broadcast door `RUN_TASK_WITH_TARGET` (audit V-06). The
     * caller was identified above by the system (binder uid, package, pinned certificate), so no
     * identity object travels and nothing a third app holds can stand in for 応用管理.
     *
     * Extras: [KEY_TASK] (required), [KEY_PROJECT], [KEY_TARGET_PACKAGE] → `%pkg`,
     * [KEY_TARGET_LABEL] → `%label`. Answers `OK:ran '<task>' in <n>ms`, `ERROR:…`, or — when the
     * run is still going after [RUN_REPLY_BY_MS] — `OK:running '<task>'`, the run carrying on.
     */
    private fun runTask(ctx: Context, source: String, extras: Bundle?): String {
        val app = ctx.applicationContext
        val taskName = extras?.getString(KEY_TASK)?.trim().orEmpty()
        if (taskName.isEmpty()) return "ERROR:missing $KEY_TASK"
        if (com.sysadmindoc.ruledeck.core.engine.EngineShutdown.refuse(app, "sister run ($source)")) {
            return "ERROR:白い熊 自由作業盤 is stopped — open the app to start it again"
        }
        val projectName = extras?.getString(KEY_PROJECT)?.trim().orEmpty()
        // What the caller hands the task. `source` says where the run came from (a car key);
        // `audio` and `text` are a corrected transcription (docs/sister-app-contract-run-task.md).
        val variables = mapOf(
            "pkg" to extras?.getString(KEY_TARGET_PACKAGE).orEmpty(),
            "label" to extras?.getString(KEY_TARGET_LABEL).orEmpty(),
            "source" to extras?.getString(KEY_SOURCE).orEmpty(),
            "audio" to extras?.getString(KEY_AUDIO).orEmpty(),
            "text" to extras?.getString(KEY_TEXT).orEmpty(),
        )
        val answer = kotlinx.coroutines.CompletableDeferred<String>()
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO).launch {
            answer.complete(
                runCatching { SisterTaskRunner.run(app, source, taskName, projectName, variables) }
                    .getOrElse { "ERROR:${it.message ?: it.javaClass.simpleName}" },
            )
        }
        return kotlinx.coroutines.runBlocking {
            kotlinx.coroutines.withTimeoutOrNull(RUN_REPLY_BY_MS) { answer.await() } ?: "OK:running '$taskName'"
        }.also { com.sysadmindoc.ruledeck.core.engine.RunTrace.line("sister run (provider) from '$source' → $it") }
    }

    /**
     * What this app would export, answered without exporting anything.
     *
     * Returned from the call rather than written into the archive, deliberately: 応用管理 must draw
     * a row before an export exists, and at restore must judge compatibility **before** streaming
     * tens of megabytes into an app that would reject them — which it cannot do if the header is
     * buried inside an encrypted archive (応用管理, 2026-09-04).
     */
    private fun describe(ctx: Context): String {
        val pkg = ctx.packageManager.getPackageInfo(ctx.packageName, 0)
        val cats = SettingsBackup.Cat.entries.filter { it.defaultSelected }
        return buildString {
            append("OK:")
            append(
                """
                {"app_id":"${ctx.packageName}",
                 "version_code":${@Suppress("DEPRECATION") pkg.versionCode},
                 "version_name":"${pkg.versionName}",
                 "format":$FORMAT,
                 "min_format_readable":$MIN_FORMAT_READABLE,
                 "requires_launch_first":false,
                 "contains":[${cats.joinToString(",") { "\"${it.label}\"" }}]}
                """.trimIndent().replace("\n", ""),
            )
        }
    }

    /**
     * Hand the descriptor to a foreground service and get out of the way.
     *
     * The descriptor is **duplicated** before it leaves this method. The one in [extras] belongs to
     * the binder transaction and is closed when `call()` returns; a service reading it afterwards
     * would find it shut. That is a bug you only see under load, so it is not left to the service
     * to remember.
     */
    private fun start(ctx: Context, extras: Bundle?, importing: Boolean): Bundle {
        val fd = extras?.getParcelable<ParcelFileDescriptor>(KEY_FD)
            ?: return fail("ERROR:no descriptor")
        val dup = runCatching { fd.dup() }.getOrNull() ?: return fail("ERROR:descriptor unusable")
        val jobId = AutomationJobs.begin()
        // A refused start is answered, not thrown. `start` closes the descriptor itself on that
        // path, so there is deliberately no `dup.close()` here — closing it twice would be a
        // different bug in place of the leak.
        AutomationDataService.start(ctx, jobId, dup, importing, extras)?.let { why ->
            AutomationJobs.finish(jobId)
            return fail(why)
        }
        return ok("OK:$jobId")
    }

    /**
     * `edge_gap`: where the caller's grip is — `edge` and `left`, `top`, `right`, `bottom` in screen
     * pixels — or, without the four numbers, that it has none any more. The answer always carries
     * `strip_px`, the width of our strip on that edge and 0 without one, also when the gap is only
     * kept for now: an answer without it reads to the caller as an app that does not know the call.
     */
    private fun edgeGap(caller: String, extras: Bundle?): Bundle {
        val box = extras?.takeIf { e -> RECT_KEYS.all(e::containsKey) }
            ?.let { Box(it.getInt(KEY_LEFT), it.getInt(KEY_TOP), it.getInt(KEY_RIGHT), it.getInt(KEY_BOTTOM)) }
        val strip = SceneOverlayManager.edgeGap(caller, extras?.getString(KEY_EDGE).orEmpty(), box)
        return ok("OK").apply { putInt(KEY_STRIP_PX, strip) }
    }

    /** `edge_swipe`: a short swipe in `direction` that began on the caller's grip, `y` pixels down the `edge`. */
    private fun edgeSwipe(caller: String, extras: Bundle?): Bundle {
        SceneOverlayManager.edgeSwipe(
            caller, extras?.getString(KEY_EDGE).orEmpty(), extras?.getString(KEY_DIRECTION).orEmpty(), extras?.getInt(KEY_Y) ?: -1,
        )
        return ok("OK")
    }

    private fun ok(result: String) = Bundle().apply { putString(KEY_RESULT, result) }
    private fun fail(why: String) = Bundle().apply { putString(KEY_RESULT, why) }

    // A provider that is only ever `call()`ed still has to answer these. Refusing loudly beats
    // returning an empty cursor, which reads downstream as "there is no data" rather than "wrong
    // door".
    override fun query(u: Uri, p: Array<String>?, s: String?, a: Array<String>?, o: String?): Cursor? =
        throw UnsupportedOperationException("automation is call() only")
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? =
        throw UnsupportedOperationException("automation is call() only")
    override fun delete(uri: Uri, s: String?, a: Array<String>?): Int =
        throw UnsupportedOperationException("automation is call() only")
    override fun update(u: Uri, v: ContentValues?, s: String?, a: Array<String>?): Int =
        throw UnsupportedOperationException("automation is call() only")

    companion object {
        const val METHOD_DESCRIBE = "describe"
        const val METHOD_EXPORT = "export"
        const val METHOD_IMPORT = "import"
        const val METHOD_CANCEL = "cancel"
        const val METHOD_RUN_TASK = "run_task"
        const val KEY_TASK = "task"
        const val KEY_PROJECT = "project"
        const val KEY_TARGET_PACKAGE = "target_package"
        const val KEY_TARGET_LABEL = "target_label"
        const val METHOD_LIST_TASKS = "list_tasks"
        const val KEY_TASKS = "tasks"
        const val METHOD_EDGE_GAP = "edge_gap"
        const val METHOD_EDGE_SWIPE = "edge_swipe"
        const val KEY_EDGE = "edge"
        const val KEY_LEFT = "left"
        const val KEY_TOP = "top"
        const val KEY_RIGHT = "right"
        const val KEY_BOTTOM = "bottom"
        const val KEY_DIRECTION = "direction"
        const val KEY_Y = "y"
        const val KEY_STRIP_PX = "strip_px"
        private val RECT_KEYS = listOf(KEY_LEFT, KEY_TOP, KEY_RIGHT, KEY_BOTTOM)
        const val KEY_SOURCE = "source"
        const val KEY_AUDIO = "audio"
        const val KEY_TEXT = "text"
        private const val RUN_REPLY_BY_MS = 6_000L

        /** The only caller limited to one method (`gengoshima_intake`). */

        const val KEY_RESULT = "result"
        const val KEY_FD = "fd"
        const val KEY_TOKEN = "token"
        const val KEY_JOB_ID = "job_id"
        const val KEY_ITEMS = "items"
        const val KEY_REPLY_ACTION = "reply_action"
        const val KEY_REPLY_PACKAGE = "reply_package"
        const val KEY_PROGRESS_ACTION = "progress_action"

        /** This app's archive format. Bumped when an older build could no longer read what we write. */
        const val FORMAT = 1

        /**
         * The oldest archive this build can still read.
         *
         * Version skew has a direction: old data into a newer app is normally fine, because an app
         * migrates its own storage; newer data into an older app is not. This field is what lets a
         * caller refuse the second case at discovery time, before anything is streamed.
         */
        const val MIN_FORMAT_READABLE = 1
    }
}


internal data class ListedTask(val id: Long, val projectId: Long?, val name: String, val groupId: Long?)
internal data class ListedEntry(val project: String, val groups: List<String>, val task: String)
internal data class ListedGroup(val id: Long, val projectId: Long?, val parentId: Long?, val name: String, val position: Int)

/**
 * The answer of `list_tasks`, as the app's own grouped list reads: [projects] and [tasks] come in
 * their stored order, which is kept. A group of another project, or one that no longer exists,
 * counts as no group.
 */
internal fun listedTasks(projects: List<Pair<Long, String>>, tasks: List<ListedTask>, groups: List<ListedGroup>): List<ListedEntry> {
    val out = ArrayList<ListedEntry>()
    fun put(project: String, path: List<String>, task: String) { out.add(ListedEntry(project, path, task)) }
    val known = projects.mapTo(HashSet()) { it.first }
    projects.forEach { (pid, pname) ->
        val mine = tasks.filter { it.projectId == pid }
        val myGroups = groups.filter { it.projectId == pid }
        val live = myGroups.mapTo(HashSet()) { it.id }
        fun walk(parent: Long?, path: List<String>, seen: Set<Long>) {
            myGroups.filter { it.parentId?.takeIf { p -> p in live } == parent && it.id !in seen }
                .sortedBy { it.position }
                .forEach { walk(it.id, path + it.name, seen + it.id) }
            mine.filter { it.groupId?.takeIf { g -> g in live } == parent }.forEach { put(pname, path, it.name) }
        }
        walk(null, emptyList(), emptySet())
    }
    tasks.filter { it.projectId == null || it.projectId !in known }.forEach { put("", emptyList(), it.name) }
    return out
}
