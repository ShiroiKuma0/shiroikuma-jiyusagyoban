package com.sysadmindoc.ruledeck.core.shot

import android.content.Context
import android.net.Uri
import android.os.Bundle
import com.sysadmindoc.ruledeck.core.actions.ProviderOwnerPins
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.serialization.json.Json
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * The contexts of the last screenshots, kept from the moment of the swipe until the picture is filed.
 *
 * They hold the text that was on the screen, so they live in the app's cache, are never exported, and
 * go after a day.
 */
object ShotStore {
    /** Work that outlives the action or window that started it. */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private val json = Json { ignoreUnknownKeys = true }

    /** Files a highlight window has open: the automatic filing leaves them alone. */
    private val claimed = ConcurrentHashMap.newKeySet<String>()

    fun claim(path: String) = claimed.add(real(path))
    fun release(path: String) = claimed.remove(real(path))
    fun isClaimed(path: String) = real(path) in claimed

    /** Pictures a button beside the thumbnail was tapped for, and until when its task has to take them. */
    private val held = ConcurrentHashMap<String, Long>()

    fun hold(path: String, ms: Long = HOLD_MS) {
        held[real(path)] = System.currentTimeMillis() + ms
    }

    fun isHeld(path: String, now: Long = System.currentTimeMillis()): Boolean {
        held.entries.removeIf { it.value < now }
        return held.containsKey(real(path))
    }

    /** Files being filed: a long scrollshot takes longer than the step that began with it. */
    private val inWork = ConcurrentHashMap.newKeySet<String>()

    fun beginWork(path: String) = inWork.add(real(path))
    fun endWork(path: String) = inWork.remove(real(path))
    fun isInWork(path: String) = real(path) in inWork

    /** Files that could not be filed, as they were then, and when that was. */
    private val failures = ConcurrentHashMap<String, Long>()

    private fun state(file: File) = "${real(file.path)}|${file.length()}|${file.lastModified()}"

    fun noteFailed(file: File) {
        failures[state(file)] = System.currentTimeMillis()
    }

    fun failedLately(file: File, now: Long = System.currentTimeMillis()): Boolean =
        failures[state(file)]?.let { now - it < AGAIN_MS } ?: false

    /**
     * One name for one file. A file event says `/storage/emulated/0/…` where the settings say
     * `/sdcard/…`; compared as text, an open picture was filed away under its window (2026-12-27).
     */
    private fun real(path: String): String = runCatching { File(path).canonicalPath }.getOrDefault(path)

    private fun dir(context: Context) = File(context.cacheDir, "shot").apply { mkdirs() }

    fun save(app: Context, c: ShotContext) {
        val dir = dir(app)
        val now = System.currentTimeMillis()
        dir.listFiles().orEmpty().filter { now - it.lastModified() > KEEP_MS }.forEach { it.delete() }
        val target = File(dir, "${c.at}_${c.app}.json")
        val part = File(dir, "${target.name}.part")
        part.writeText(json.encodeToString(ShotContext.serializer(), c))
        part.renameTo(target)
    }

    fun find(app: Context, packageName: String?, at: Long, wholeScreen: Boolean): ShotContext? {
        val near = dir(app).listFiles().orEmpty().filter { file ->
            file.name.endsWith(".json") && kotlin.math.abs((file.name.substringBefore('_').toLongOrNull() ?: 0) - at) < NEAR_MS
        }
        val all = near.mapNotNull { runCatching { json.decodeFromString(ShotContext.serializer(), it.readText()) }.getOrNull() }
        return ShotMatch.find(all, packageName, at, wholeScreen)
    }

    /** Asks the app [packageName] what it shows. Blocks for as long as that app takes. */
    fun ask(app: Context, packageName: String, at: Long): ShotContext {
        val label = labelOf(app, packageName)
        val metrics = android.graphics.Point().also {
            @Suppress("DEPRECATION")
            app.getSystemService(android.hardware.display.DisplayManager::class.java).getDisplay(android.view.Display.DEFAULT_DISPLAY).getRealSize(it)
        }
        val plain = ShotContext(at = at, app = packageName, label = label, screenWidth = metrics.x, screenHeight = metrics.y,
            playing = ShotPlaying.now(app, packageName))
        val authority = "$packageName.automation"
        val owner = app.packageManager.resolveContentProvider(authority, 0)?.packageName ?: return plain
        ProviderOwnerPins.refuse(app, authority, owner)?.let { error(it) }
        val answer = app.contentResolver.call(Uri.parse("content://$authority"), "screen_state", null, Bundle()) ?: return plain
        return fromAnswer(plain, answer)
    }

    @Suppress("DEPRECATION")
    private fun fromAnswer(plain: ShotContext, b: Bundle): ShotContext {
        fun text(key: String) = b.get(key)?.toString().orEmpty()
        if (text("private") == "true") return plain.copy(private = true, playing = null)
        if (text("result").startsWith("ERROR")) return plain
        return plain.copy(
            kind = text("kind").ifEmpty { ShotContext.NONE },
            url = text("url"),
            title = text("title"),
            author = text("author"),
            book = BOOK_KEYS.associateWith(::text).filterValues { it.isNotEmpty() },
            chapterTitle = text("chapter_title"),
            words = text("words"),
            blocks = text("blocks"),
            extra = ShotContext.EXTRA_KEYS.associateWith(::text).filterValues { it.isNotEmpty() },
        )
    }

    fun labelOf(app: Context, packageName: String): String = runCatching {
        app.packageManager.run { getApplicationLabel(getApplicationInfo(packageName, 0)).toString() }
    }.getOrDefault("")

    private val BOOK_KEYS = listOf("book_id", "type", "file", "chapter", "cfi", "block_index", "char_offset", "page", "progress")
    private const val KEEP_MS = 24 * 60 * 60 * 1000L
    private const val NEAR_MS = 200_000L
    private const val AGAIN_MS = 6 * 60 * 60 * 1000L

    /** A task started by a tap renames or claims its picture within a second or two; this is the room it gets. */
    private const val HOLD_MS = 20_000L
}
