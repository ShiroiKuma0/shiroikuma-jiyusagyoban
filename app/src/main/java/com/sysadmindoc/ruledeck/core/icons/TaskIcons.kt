package com.sysadmindoc.ruledeck.core.icons

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.model.Task
import com.sysadmindoc.ruledeck.core.storage.toEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.zip.CRC32

/**
 * The icons of the tasks as a whole (白い熊, 2027-01-01): the kind of every task, which decides its badge; the
 * different icons that are in use, for taking one over; the icon that was copied; and the setting of an icon
 * on one task or on many. Every task owns its file, so an icon that is taken over is always a copy.
 */
object TaskIcons {
    /** One of the different icons in use, with the project of the first task that has it. */
    class InUse(val path: String, val projectId: Long?)

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val kindsFlow = MutableStateFlow<Map<Long, TaskKind>>(emptyMap())
    private val byItselfFlow = MutableStateFlow<Map<Long, TaskKind>>(emptyMap())
    private val inUseFlow = MutableStateFlow<List<InUse>>(emptyList())
    private val marks = HashMap<String, Long>()
    @Volatile private var started = false

    /** The kind of every task, by its id. */
    val kinds: StateFlow<Map<Long, TaskKind>> get() { start(); return kindsFlow }

    /** What the app tells by itself, 白い熊's word left aside: what the switch “Run by hand” is measured against. */
    val byItself: StateFlow<Map<Long, TaskKind>> get() { start(); return byItselfFlow }

    /** Every different icon a task has. */
    val inUse: StateFlow<List<InUse>> get() { start(); return inUseFlow }

    /** The icon that “Copy icon” remembered: a file of its own, so that it outlives the task it came from. */
    var remembered by mutableStateOf<String?>(null)
        private set

    private fun start() {
        if (started) return
        synchronized(this) { if (started) return; started = true }
        scope.launch {
            val db = runCatching { RuleDeckApp_NoHilt.awaitDb() }.getOrNull() ?: return@launch
            combine(db.taskDao().getAllAsFlow(), db.profileDao().getAllAsFlow()) { tasks, profiles ->
                tasks.mapNotNull { runCatching { it.toDomain() }.getOrNull() } to profiles.mapNotNull { runCatching { it.toDomain() }.getOrNull() }
            }.collectLatest { (tasks, profiles) ->
                kindsFlow.value = TaskKinds.of(tasks, profiles)
                byItselfFlow.value = TaskKinds.of(tasks.map { it.copy(kind = "") }, profiles)
                val seen = HashSet<Long>()
                inUseFlow.value = tasks.mapNotNull { t ->
                    val path = t.iconPath ?: return@mapNotNull null
                    val mark = mark(path) ?: return@mapNotNull null
                    if (seen.add(mark)) InUse(path, t.projectId) else null
                }
            }
        }
    }

    /** What tells one picture from another: the length and a checksum of its file. */
    private fun mark(path: String): Long? = synchronized(marks) {
        marks[path] ?: runCatching {
            val bytes = File(path).readBytes()
            if (bytes.isEmpty()) null else (CRC32().apply { update(bytes) }.value shl 24) xor bytes.size.toLong()
        }.getOrNull()?.also { marks[path] = it }
    }

    /** “Copy icon”: remembers the icon of [task]. */
    fun copy(task: Task) {
        val from = task.iconPath ?: return
        scope.launch {
            val kept = TaskIconStore.duplicate(from) ?: return@launch
            val before = remembered
            withContext(Dispatchers.Main) { remembered = kept }
            TaskIconStore.delete(before)
        }
    }

    /** Remembers the picture that [make] writes — the icon of a project, for “Copy icon” on its tab. */
    fun take(make: () -> String?) {
        scope.launch {
            val kept = runCatching { make() }.getOrNull() ?: return@launch
            val before = remembered
            withContext(Dispatchers.Main) { remembered = kept }
            TaskIconStore.delete(before)
        }
    }

    /**
     * Gives every one of [tasks] a copy of the picture at [source]; null takes the icon away. The file a task had
     * before is removed. Returns how many tasks were set.
     */
    suspend fun set(tasks: List<Task>, source: String?): Int = withContext(Dispatchers.IO) {
        val db = RuleDeckApp_NoHilt.awaitDb()
        var done = 0
        tasks.forEach { given ->
            val now = db.taskDao().getById(given.id)?.let { runCatching { it.toDomain() }.getOrNull() } ?: return@forEach
            val fresh = if (source == null) null else TaskIconStore.duplicate(source) ?: return@forEach
            db.taskDao().update(now.copy(iconPath = fresh).toEntity())
            if (now.iconPath != fresh) TaskIconStore.delete(now.iconPath)
            done++
        }
        done
    }

    /** As [set], from the main thread, with the count handed to [then] there. */
    fun setAll(tasks: List<Task>, source: String?, then: (Int) -> Unit = {}) {
        scope.launch { val n = runCatching { set(tasks, source) }.getOrDefault(0); withContext(Dispatchers.Main) { then(n) } }
    }

    /**
     * Gives every task of the project [projectId] a copy of the picture at [source], and removes [source] where it
     * was made only for this ([spent]). [then] gets the number of tasks, on the main thread.
     */
    fun setForProject(projectId: Long, source: String, spent: Boolean, then: (Int) -> Unit = {}) {
        scope.launch {
            val n = runCatching {
                val db = RuleDeckApp_NoHilt.awaitDb()
                val tasks = db.taskDao().getAll().filter { it.projectId == projectId }.mapNotNull { runCatching { it.toDomain() }.getOrNull() }
                set(tasks, source)
            }.getOrDefault(0)
            if (spent) TaskIconStore.delete(source)
            withContext(Dispatchers.Main) { then(n) }
        }
    }

    /** 白い熊's word on what [task] is for: [TaskKinds.SAID_HAND], [TaskKinds.SAID_SERVICE], or empty for “tell by itself”. */
    fun say(task: Task, kind: String) {
        scope.launch {
            val db = RuleDeckApp_NoHilt.awaitDb()
            val now = db.taskDao().getById(task.id)?.let { runCatching { it.toDomain() }.getOrNull() } ?: return@launch
            db.taskDao().update(now.copy(kind = kind).toEntity())
        }
    }
}
