package com.sysadmindoc.ruledeck.core.dialog

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * What the information dialogs hold (白い熊, 2026-11-29): messages that used to be flashes — the
 * answer of a tunnel, a relay phone's note — and were gone before they could be read.
 *
 * A message is posted under a key and stays until its dialog is closed with OK. A second message
 * under the same key does not open a second dialog and does not push the first one out: the dialog
 * of that key shows every message that has not been dismissed yet, the newest first. So the dialog
 * on the screen always tells the whole story since the last OK, however many arrived meanwhile.
 *
 * The posting task never waits for the answer — there is none to wait for.
 *
 * Kept in the process only: a pile does not outlive the app's process, as a flash did not either.
 */
object InfoPile {
    /** How the dialog of a key looks; the newest message's wishes count. */
    data class Look(
        val title: String = "",
        val icon: String = "",
        val iconColor: String = "",
        val size: String = "",
        val textScale: Float = 1f,
        val ok: String = "",
    )

    data class Entry(val atMs: Long, val text: String)

    data class Pile(val look: Look, val entries: List<Entry>)

    /** More than this is not a message to read any more; the oldest ones go. */
    const val MAX_ENTRIES = 40

    private val state = MutableStateFlow<Map<String, Pile>>(emptyMap())
    val piles: StateFlow<Map<String, Pile>> = state

    /**
     * Adds [text] to the pile of [key] (a blank text adds nothing, and only brings the look up to
     * date). True when there is something to show afterwards.
     */
    fun post(key: String, look: Look, text: String, nowMs: Long = System.currentTimeMillis()): Boolean {
        var any = false
        state.update { all ->
            val old = all[key]?.entries.orEmpty()
            val entries = (if (text.isBlank()) old else old + Entry(nowMs, text.trim('\n', '\r'))).takeLast(MAX_ENTRIES)
            any = entries.isNotEmpty()
            if (entries.isEmpty()) all else all + (key to Pile(look, entries))
        }
        return any
    }

    /** OK was pressed: everything of [key] has been read. */
    fun dismiss(key: String) = state.update { it - key }

    fun pile(key: String): Pile? = state.value[key]

    /**
     * The pile as ONE formatted text for the dialog: the newest message first, each under the time
     * it arrived, a rule between two. With one message there is no rule; the time stands all the same,
     * because a dialog may wait on the screen for hours.
     */
    fun body(pile: Pile, nowMs: Long = System.currentTimeMillis()): String =
        pile.entries.asReversed().joinToString("\n---\n") { "*${stamp(it.atMs, nowMs)}*\n${it.text}" }

    /** The title, with the number of messages once there is more than one. */
    fun title(pile: Pile): String =
        if (pile.entries.size > 1) "${pile.look.title}  （${pile.entries.size}）".trim() else pile.look.title

    /** The time of day; with the date when the message is not from today. */
    internal fun stamp(atMs: Long, nowMs: Long): String {
        val day = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
        val pattern = if (day.format(Date(atMs)) == day.format(Date(nowMs))) "HH:mm:ss" else "yyyy-MM-dd HH:mm:ss"
        return SimpleDateFormat(pattern, Locale.ROOT).format(Date(atMs))
    }
}
