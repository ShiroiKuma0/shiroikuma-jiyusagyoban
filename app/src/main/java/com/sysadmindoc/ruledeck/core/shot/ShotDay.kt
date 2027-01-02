package com.sysadmindoc.ruledeck.core.shot

import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import com.sysadmindoc.ruledeck.core.actions.ProviderOwnerPins
import com.sysadmindoc.ruledeck.core.engine.RunTrace
import java.io.File

/**
 * The picture of a day as its picture diary holds it (provider method `day_picture` of 白い熊 百万瞬間).
 *
 * A screenshot of a photograph is a smaller copy with buttons round it; where the app can hand over
 * the picture itself, that is filed in the screenshot's place (白い熊, 2027-01-02: “Original, if possible”).
 */
object ShotDay {
    /** What a picture may weigh; more is not read into memory. */
    private const val MOST_BYTES = 64L * 1024 * 1024

    /**
     * The picture of the day [context] names, or null when the app cannot give it — then the screenshot
     * itself is filed, and the reason stands in the run trace.
     */
    fun fetch(app: Context, context: ShotContext): ByteArray? {
        val date = context.extra["date"].orEmpty()
        if (context.kind != ShotContext.DAY || date.isEmpty()) return null
        val file = File(File(app.cacheDir, "shot-day").apply { mkdirs() }, "${context.at}.picture")
        return try {
            val authority = "${context.app}.automation"
            val owner = app.packageManager.resolveContentProvider(authority, 0)?.packageName ?: error("${context.app} does not answer")
            ProviderOwnerPins.refuse(app, authority, owner)?.let { error(it) }
            val mode = ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_TRUNCATE or ParcelFileDescriptor.MODE_WRITE_ONLY
            val answer = ParcelFileDescriptor.open(file, mode).use { fd ->
                app.contentResolver.call(Uri.parse("content://$authority"), "day_picture", null, Bundle().apply {
                    putParcelable("fd", fd)
                    putString("date", date)
                    context.extra["page"]?.toIntOrNull()?.let { putInt("page", it) }
                })
            } ?: error("${context.app} gave no answer")
            val result = answer.getString("result").orEmpty()
            check(result == "OK") { result.removePrefix("ERROR:").ifEmpty { "${context.app} cannot hand over the picture" } }
            check(file.length() in 1..MOST_BYTES) { "the picture has ${file.length()} bytes" }
            file.readBytes().also { RunTrace.line("day picture: $date, ${it.size} bytes from ${context.app}") }
        } catch (e: Throwable) {
            RunTrace.line("day picture: not given, the screenshot is filed instead: ${e.message ?: e.javaClass.simpleName}")
            null
        } finally {
            file.delete()
        }
    }
}
