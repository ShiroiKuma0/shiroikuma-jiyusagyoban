package com.sysadmindoc.ruledeck.core.shot

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import com.sysadmindoc.ruledeck.core.actions.ProviderOwnerPins
import com.sysadmindoc.ruledeck.i18n.tr
import kotlinx.coroutines.Deferred
import java.io.File
import java.util.concurrent.ConcurrentHashMap

/**
 * The whole page as a picture, drawn by the browser itself (provider method `page_picture` of 白い熊 火狐).
 *
 * Huawei's scrollshot scrolls the page and joins the frames, and ends early where a bar stays in place or
 * something loads late; here nothing scrolls and nothing is joined (白い熊, 2026-12-27).
 */
object ShotPage {
    /** One answer. [next] is the first row that is still missing, 0 at the end of the page. */
    class Part(val next: Int, val width: Int, val height: Int, val url: String, val title: String, val note: String = "", val viewTop: Int = 0)

    /** A JPEG ends at 65500 rows; a whole book would be a dozen files. */
    const val MOST = 5

    /** Asks for one part after the other, at most [most]; [fetch] gets the number of the part and its first row. */
    fun all(most: Int = MOST, fetch: (index: Int, from: Int) -> Part): List<Part> {
        val out = ArrayList<Part>()
        var from = 0
        while (out.size < most) {
            val part = fetch(out.size, from)
            check(part.width > 0 && part.height > 0) { "the browser sent an empty picture" }
            out += part
            if (part.next == 0) break
            check(part.next > from) { "the browser does not get on with the page" }
            from = part.next
        }
        return out
    }

    /**
     * Has the page of [packageName] written into [file], beginning at the row [from], and its words with their
     * places in that file into [words]. Blocks, up to a minute.
     */
    fun fetch(app: Context, packageName: String, file: File, from: Int, words: File? = null): Part {
        val authority = "$packageName.automation"
        val owner = app.packageManager.resolveContentProvider(authority, 0)?.packageName ?: error("$packageName does not answer")
        ProviderOwnerPins.refuse(app, authority, owner)?.let { error(it) }
        val mode = ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_TRUNCATE or ParcelFileDescriptor.MODE_WRITE_ONLY
        val wordsFd = words?.let { ParcelFileDescriptor.open(it, mode) }
        val answer = try {
            ParcelFileDescriptor.open(file, mode).use { fd ->
                app.contentResolver.call(Uri.parse("content://$authority"), "page_picture", null, Bundle().apply {
                    putParcelable("fd", fd)
                    wordsFd?.let { putParcelable("words_fd", it) }
                    putInt("from", from)
                    putBoolean("load_lazy", true)
                })
            }
        } finally {
            wordsFd?.close()
        } ?: error("$packageName gave no answer")
        val result = answer.getString("result").orEmpty()
        check(result == "OK") { result.removePrefix("ERROR:").ifEmpty { "$packageName cannot draw a whole page" } }
        check(!answer.getBoolean("private")) { tr("it is a private tab") }
        // -1: the words could not be read, and what stands in their file is not to be believed.
        val count = answer.getInt("words", -1)
        if (count < 0) words?.writeText("")
        return Part(
            next = answer.getInt("next"), width = answer.getInt("width"), height = answer.getInt("height"),
            url = answer.getString("url").orEmpty(), title = answer.getString("title").orEmpty(),
            viewTop = answer.getString("view")?.split(',')?.getOrNull(1)?.trim()?.toFloatOrNull()?.toInt() ?: 0,
            note = "words $count, view ${answer.getString("view").orEmpty()}, images missing ${answer.getInt("lazy_missing")}, changed ${answer.getBoolean("changed")}, ${answer.getString("debug").orEmpty()}",
        )
    }
}

/**
 * A page that has been drawn and is being filed, while it can still be highlighted. It lives in this process
 * only: the picture is filed whether anything comes of this or not.
 */
class ShotPageWork(
    /** The browser's own picture, untouched. */
    val file: File,
    val words: File,
    val context: ShotContext,
    val options: ShotOptions,
    /** The row that was at the top of the screen. */
    val viewTop: Int,
    /** Where it was filed. */
    val filed: Deferred<File>,
) {
    val id: String = file.path

    /** Only once the filing has read the picture, too. */
    suspend fun close() {
        works.remove(id)
        runCatching { filed.join() }
        file.parentFile?.parentFile?.deleteRecursively()
    }

    companion object {
        private val works = ConcurrentHashMap<String, ShotPageWork>()

        fun put(work: ShotPageWork) { works[work.id] = work }
        fun get(id: String?): ShotPageWork? = id?.let(works::get)

        /** The room for one page; what an earlier process left behind goes. */
        fun room(app: Context, name: String): File {
            val all = File(app.cacheDir, "shot-page")
            all.listFiles().orEmpty().filter { d -> System.currentTimeMillis() - d.lastModified() > OLD_MS && works.keys.none { it.startsWith("${d.path}/") } }
                .forEach { it.deleteRecursively() }
            return File(all, name).apply { mkdirs() }
        }

        private const val OLD_MS = 60 * 60 * 1000L
    }
}
