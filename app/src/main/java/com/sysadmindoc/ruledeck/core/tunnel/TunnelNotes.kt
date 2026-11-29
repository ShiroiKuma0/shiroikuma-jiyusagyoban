package com.sysadmindoc.ruledeck.core.tunnel

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The session notes: one line for every connection that arrives through the tunnel, and for the
 * tunnel itself coming up and going down.
 *
 * The format is the one the Termux script wrote to `~/.sshd-tunnel-sessions.tsv`, kept so that the
 * record reads the same before and after the change — five fields separated by tabs:
 * epoch seconds, local time, kind (the forward's name: `ssh`, `adb`, or `tunnel`), event
 * (`open` / `close`, for the tunnel `up` / `down`), and a number that pairs an `open` with its
 * `close` (`-` for the tunnel).
 *
 * The file is in the app's private storage and its name does not end in “.log”.
 */
internal class TunnelNotes(private val file: File, private val keep: Int = 2000) {

    @Synchronized
    fun note(kind: String, event: String, id: String, nowMs: Long = System.currentTimeMillis()) {
        file.parentFile?.mkdirs()
        file.appendText("${nowMs / 1000}\t${stamp(nowMs)}\t$kind\t$event\t$id\n")
    }

    /** Keep the tail only, so that the last line's time never goes backwards. */
    @Synchronized
    fun trim() {
        val lines = lines()
        if (lines.size > keep) file.writeText(lines.takeLast(keep).joinToString("\n", postfix = "\n"))
    }

    /**
     * A process that was killed hard could not write its `close` and `down` lines, and the notes then
     * end inside a tunnel that no longer exists. Close what it left open, so that every `up` has its
     * `down`. Returns whether anything had to be closed.
     */
    @Synchronized
    fun heal(nowMs: Long = System.currentTimeMillis()): Boolean {
        var up = false
        val open = LinkedHashMap<String, String>()
        for (f in fields()) {
            when {
                f[2] == "tunnel" && f[3] == "up" -> { up = true; open.clear() }
                f[2] == "tunnel" && f[3] == "down" -> { up = false; open.clear() }
                f[3] == "open" -> open[f[4]] = f[2]
                f[3] == "close" -> open.remove(f[4])
            }
        }
        if (!up) return false
        open.forEach { (id, kind) -> note(kind, "close", id, nowMs) }
        note("tunnel", "down", "-", nowMs)
        return true
    }

    /**
     * One line per session, newest first: when it began, its kind, how long it lasted. `…` = still
     * open, `?` = the tunnel went down and its end is not known. Empty when there are no notes.
     *
     * With [sinceEpoch] only what began at or after that moment; with [sessionsOnly] the lines of
     * the tunnel itself coming up and going down are left out, and only the time of day is given —
     * the short list of one tunnel opened for a while.
     */
    @Synchronized
    fun list(limit: Int = 40, tail: Int = 400, sinceEpoch: Long = 0L, sessionsOnly: Boolean = false): String {
        fun time(stamp: String) = if (sessionsOnly && stamp.length >= 19) stamp.substring(11) else stamp
        class Row(val text: String, val began: Long, var length: String)
        val rows = ArrayList<Row>()
        val open = HashMap<String, Row>()
        for (f in fields().takeLast(tail)) {
            val epoch = f[0].toLongOrNull() ?: continue
            when {
                f[2] == "tunnel" -> {
                    if (f[3] == "down") { open.values.forEach { it.length = "  ?" }; open.clear() }
                    if (!sessionsOnly) rows += Row("${f[1]}  tunnel ${f[3]}", epoch, "")
                }
                f[3] == "open" -> Row("${time(f[1])}  ${f[2]}", epoch, "  …").also { rows += it; open[f[2] + f[4]] = it }
                f[3] == "close" -> open.remove(f[2] + f[4])?.let {
                    val seconds = epoch - it.began
                    it.length = "  " + if (seconds < 120) "$seconds s" else "${seconds / 60} min"
                }
            }
        }
        return rows.filter { it.began >= sinceEpoch }.asReversed().take(limit).joinToString("\n") { it.text + it.length }
    }

    /**
     * What the patrol asks: `LAST=` the last line's time, `N=` how many sessions opened after
     * [sinceEpoch] and inside the hours [from]–[to] (`HH:mm`, may run over midnight), then those
     * sessions, the [limit] newest. No notes: `LAST=0`, `N=0`.
     */
    @Synchronized
    fun watch(sinceEpoch: Long, from: String, to: String, limit: Int = 12): String {
        val a = from.trim().padStart(5, '0')
        val b = to.trim().padStart(5, '0')
        var last = 0L
        val hits = ArrayList<String>()
        for (f in fields()) {
            val epoch = f[0].toLongOrNull() ?: continue
            last = epoch
            if (f[3] != "open" || epoch <= sinceEpoch || f[1].length < 16) continue
            val time = f[1].substring(11, 16)
            val inside = if (a <= b) time >= a && time < b else time >= a || time < b
            if (inside) hits += f[1].substring(5, 16) + "  " + f[2]
        }
        return (listOf("LAST=$last", "N=${hits.size}") + hits.takeLast(limit)).joinToString("\n")
    }

    private fun lines(): List<String> = if (file.isFile) file.readLines().filter { it.isNotBlank() } else emptyList()

    private fun fields(): List<List<String>> = lines().map { it.split('\t') }.filter { it.size >= 5 }

    companion object {
        fun stamp(ms: Long): String = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(Date(ms))
    }
}

/** The supervisor's trace: what it did and why a dial ended, one dated line each. Private storage, not “.log”. */
internal class TunnelTrace(private val file: File, private val keep: Int = 1000) {
    @Synchronized
    fun log(line: String) {
        file.parentFile?.mkdirs()
        file.appendText("[${TunnelNotes.stamp(System.currentTimeMillis())}] $line\n")
    }

    @Synchronized
    fun trim() {
        if (!file.isFile) return
        val lines = file.readLines()
        if (lines.size > keep) file.writeText(lines.takeLast(keep).joinToString("\n", postfix = "\n"))
    }

    @Synchronized
    fun tail(n: Int): List<String> = if (n > 0 && file.isFile) file.readLines().takeLast(n) else emptyList()
}
