package com.sysadmindoc.ruledeck.core.shot

import android.content.Context
import android.net.Uri
import android.os.Bundle
import com.sysadmindoc.ruledeck.core.actions.ProviderOwnerPins
import com.sysadmindoc.ruledeck.core.engine.RunTrace
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * A highlight in a filed screenshot becomes a highlight in the book (白い熊, 2026-12-29).
 *
 * 書籍閲覧 is handed the link that opens the book at the passage — it finds the passage the same way —
 * with the colour, the kind (`quote`, `lookup`) and the note, and answers with the id of its highlight.
 * A reader that cannot do it, or does not answer in time, costs nothing: the picture is filed without.
 */
object ShotBooks {
    private const val METHOD = "add_highlight"
    private const val WAIT_MS = 4_000L
    private val calls = Executors.newSingleThreadExecutor { Thread(it, "shot-books").apply { isDaemon = true } }

    /** Known not to have the method: not asked again until the app is restarted. */
    @Volatile private var without = false

    /** The id of the highlight in the book, or null. */
    fun highlight(app: Context, link: String, colour: Int, kind: String, note: String): String? {
        if (without) return null
        val authority = "${ShotLink.BOOKS}.automation"
        return runCatching {
            val owner = app.packageManager.resolveContentProvider(authority, 0)?.packageName ?: return null
            ProviderOwnerPins.refuse(app, authority, owner)?.let { error(it) }
            val asked = calls.submit(Callable {
                app.contentResolver.call(Uri.parse("content://$authority"), METHOD, null, Bundle().apply {
                    putString("link", link)
                    putString("colour", String.format("#%06X", colour and 0xFFFFFF))
                    putString("kind", kind)
                    putString("note", note)
                })
            })
            val answer = asked.get(WAIT_MS, TimeUnit.MILLISECONDS)
            @Suppress("DEPRECATION")
            val result = answer?.get("result")?.toString().orEmpty()
            when {
                result.startsWith("OK") -> answer?.getString("highlight_id")?.ifEmpty { null }
                "unknown" in result.lowercase() || answer == null -> { without = true; RunTrace.line("book highlight: the reader has no $METHOD yet"); null }
                else -> { RunTrace.line("book highlight: $result"); null }
            }
        }.getOrElse {
            // An older reader throws at a method it does not know.
            if (it is IllegalArgumentException || it is UnsupportedOperationException || it.cause is IllegalArgumentException) without = true
            RunTrace.line("book highlight: ${it.message ?: it.javaClass.simpleName}")
            null
        }
    }
}
