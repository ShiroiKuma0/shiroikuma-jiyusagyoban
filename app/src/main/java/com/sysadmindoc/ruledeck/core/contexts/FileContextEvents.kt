package com.sysadmindoc.ruledeck.core.contexts

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.FileObserver
import android.os.Handler
import android.os.HandlerThread
import android.provider.MediaStore
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import java.io.File

/**
 * “A file arrived” — a profile EVENT context with config `{ event: "file", dir: "<directory>" }`
 * fires when a file in that directory has been written and closed, or has been moved into it
 * (白い熊, 2026-12-25: screenshots and screen recordings are renamed as they arrive, project 自動改名).
 * `name` narrows by the file's name (`Screenshot_*`, several separated by commas; a regex with
 * `regex`).
 *
 * The task gets `%FILE_PATH`, `%FILE_NAME`, `%FILE_DIR` and `%FILE_CHANGE`
 * (`written` / `moved_in` / `indexed`), per invocation, as a broadcast's `%INTENT_*` are.
 *
 * **Two sources, because neither sees everything.** Shared storage is a FUSE mount, and an inotify
 * watch on it reports only what goes through that mount. A file the system saves through
 * MediaStore is written by the media provider underneath it — on the lower filesystem — and
 * never shows up in the watch. So beside the [FileObserver] of each directory, one
 * [ContentObserver] on MediaStore reports the rows that change, and a row whose file lies in a
 * watched directory becomes the same event (`indexed`). One file reported by both within
 * [REPEAT_MS] is reported once.
 *
 * **The event says that a file is there, not that it is finished.** A camera rewrites a photo
 * after processing it, a scrolling screenshot replaces the first picture under the same name. A
 * task that changes the file waits until it has stopped changing.
 *
 * Watched only while an enabled profile names the directory: [AutomationService] calls [setDirs]
 * with the directories of the enabled profiles, as it does for broadcast actions.
 */
object FileContextEvents {
    const val EVENT_FILE = "file"

    /** A second report of the same path within this time is the other source seeing the same change. */
    internal const val REPEAT_MS = 2_000L

    private val flow = MutableSharedFlow<ContextEvent>(extraBufferCapacity = 64)
    val events: SharedFlow<ContextEvent> = flow.asSharedFlow()

    private val observers = HashMap<String, FileObserver>()
    private var mediaObserver: ContentObserver? = null
    private var mediaThread: HandlerThread? = null
    private var watched: Set<String> = emptySet()
    private val lastSeen = HashMap<String, Long>()

    /** Watch exactly [dirs] (as written in the profiles), replacing what was watched before. */
    @Synchronized
    fun setDirs(context: Context, dirs: Set<String>) {
        val wanted = dirs.map(::normalise).filter { it.isNotEmpty() }.toSet()
        if (wanted == watched) return
        val app = context.applicationContext
        (watched - wanted).forEach { dir -> observers.remove(dir)?.let { runCatching { it.stopWatching() } } }
        (wanted - watched).forEach { dir ->
            // A directory that does not exist yet cannot be watched; MediaStore still reports its files.
            runCatching { observer(dir).also { it.startWatching() } }.getOrNull()?.let { observers[dir] = it }
        }
        watched = wanted
        if (wanted.isEmpty()) stopMedia(app) else startMedia(app)
    }

    /** The directories being watched, for the Context Inspector. */
    @Synchronized
    fun watchedDirs(): Set<String> = watched

    @Synchronized
    fun stop(context: Context) {
        observers.values.forEach { runCatching { it.stopWatching() } }
        observers.clear()
        watched = emptySet()
        lastSeen.clear()
        stopMedia(context.applicationContext)
    }

    @Suppress("DEPRECATION") // the File constructor is API 29; this one works from 26
    private fun observer(dir: String): FileObserver =
        object : FileObserver(dir, CLOSE_WRITE or MOVED_TO) {
            override fun onEvent(event: Int, name: String?) {
                if (name.isNullOrEmpty()) return
                val change = if (event and MOVED_TO != 0) "moved_in" else "written"
                publish(dir, name, change)
            }
        }

    private fun startMedia(app: Context) {
        if (mediaObserver != null) return
        val thread = HandlerThread("file-events").apply { start() }
        val obs = object : ContentObserver(Handler(thread.looper)) {
            override fun onChange(selfChange: Boolean, uri: Uri?) {
                // A change without a row id is “something in the collection”; nothing to look up.
                val row = uri?.takeIf { it.lastPathSegment?.toLongOrNull() != null } ?: return
                val path = runCatching {
                    app.contentResolver.query(row, arrayOf(MediaStore.MediaColumns.DATA), null, null, null)
                        ?.use { c -> if (c.moveToFirst()) c.getString(0) else null }
                }.getOrNull() ?: return
                val file = File(path)
                val dir = normalise(file.parent.orEmpty())
                if (isWatched(dir)) publish(dir, file.name, "indexed")
            }
        }
        val registered = runCatching {
            app.contentResolver.registerContentObserver(MediaStore.Files.getContentUri("external"), true, obs)
        }.isSuccess
        if (registered) { mediaObserver = obs; mediaThread = thread } else thread.quitSafely()
    }

    private fun stopMedia(app: Context) {
        mediaObserver?.let { runCatching { app.contentResolver.unregisterContentObserver(it) } }
        mediaObserver = null
        mediaThread?.quitSafely()
        mediaThread = null
    }

    @Synchronized
    private fun isWatched(dir: String): Boolean = dir in watched

    private fun publish(dir: String, name: String, change: String) {
        val path = "$dir/$name"
        if (!firstReport(path, System.currentTimeMillis())) return
        flow.tryEmit(
            ContextEvent(
                type = "event",
                matched = true,
                metadata = mapOf("event" to EVENT_FILE, "dir" to dir, "name" to name, "path" to path, "change" to change),
                vars = mapOf("FILE_PATH" to path, "FILE_NAME" to name, "FILE_DIR" to dir, "FILE_CHANGE" to change),
            ),
        )
    }

    /** False when [path] was reported less than [REPEAT_MS] before [now]. */
    @Synchronized
    internal fun firstReport(path: String, now: Long): Boolean {
        val last = lastSeen[path]
        if (last != null && now - last in 0 until REPEAT_MS) return false
        if (lastSeen.size > 256) lastSeen.entries.removeAll { now - it.value >= REPEAT_MS }
        lastSeen[path] = now
        return true
    }

    /**
     * One spelling per directory: `/sdcard` and `/storage/self/primary` are links to
     * `/storage/emulated/0`, which is what MediaStore and the watch report. No trailing slash.
     */
    fun normalise(dir: String): String {
        var d = dir.trim()
        while (d.length > 1 && d.endsWith("/")) d = d.dropLast(1)
        for (alias in ALIASES) {
            if (d == alias) return PRIMARY
            if (d.startsWith("$alias/")) return PRIMARY + d.removePrefix(alias)
        }
        return d
    }

    /**
     * Whether [name] is one of the comma-separated [patterns]: `*` stands for any run of
     * characters, `?` for one; the whole name must match, case counts. Blank patterns match all.
     */
    fun nameMatches(name: String, patterns: String): Boolean {
        val wanted = patterns.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        return wanted.isEmpty() || wanted.any { glob(it, name) }
    }

    private fun glob(pattern: String, text: String): Boolean {
        var p = 0; var t = 0; var star = -1; var mark = 0
        while (t < text.length) {
            when {
                p < pattern.length && (pattern[p] == '?' || pattern[p] == text[t]) -> { p++; t++ }
                p < pattern.length && pattern[p] == '*' -> { star = p++; mark = t }
                star >= 0 -> { p = star + 1; t = ++mark }
                else -> return false
            }
        }
        while (p < pattern.length && pattern[p] == '*') p++
        return p == pattern.length
    }

    private const val PRIMARY = "/storage/emulated/0"
    private val ALIASES = listOf("/sdcard", "/storage/self/primary", "/mnt/sdcard")
}
