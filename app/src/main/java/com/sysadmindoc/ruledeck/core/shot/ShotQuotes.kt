package com.sysadmindoc.ruledeck.core.shot

import java.io.File
import java.io.FileOutputStream

/**
 * The quotes file 「抜書」, an Org file (白い熊, 2026-12-29): one headline per book or site, below it one
 * entry per quote — when and where, the quote, the note, and two links: back to the place, and to the picture.
 *
 *     * Walden — Henry David Thoreau
 *     ** 2026-12-29 14:30 Economy
 *     #+begin_quote
 *     The mass of men lead lives of quiet desperation.
 *     #+end_quote
 *     Compare with Seneca, letter 5.
 *     [[shiroikuma-shosekietsuran://open?…][Open]] · [[file:../../…/x.webp][Picture]]
 */
object ShotQuotes {
    class Entry(
        /** Book and author, or the site: the headline the quote goes under. */
        val heading: String,
        /** `2026-12-29 14:30` */
        val at: String,
        /** The chapter, or the title of the page. */
        val where: String,
        val quote: String,
        val note: String,
        val link: String?,
        /** The filed picture, as a full path. */
        val picture: String?,
    )

    /** The heading of a book: its whole title and author. */
    fun heading(title: String, author: String, site: String, label: String): String =
        oneLine(if (title.isNotEmpty() && site.isEmpty()) listOf(title, author).filter { it.isNotEmpty() }.joinToString(" — ") else site.ifEmpty { label })

    /** [text] with [entries] put under their headlines; a headline that is not there yet goes to the end. */
    fun add(text: String, entries: List<Entry>, directory: String): String {
        val lines = text.lines().toMutableList()
        while (lines.isNotEmpty() && lines.last().isEmpty()) lines.removeAt(lines.size - 1)
        entries.forEach { entry ->
            val heading = "* " + oneLine(entry.heading).ifEmpty { "?" }
            var at = lines.indexOfFirst { it.trimEnd() == heading }
            if (at < 0) {
                if (lines.isNotEmpty()) lines += ""
                lines += heading
                at = lines.size - 1
            }
            // The end of that headline's part: the next headline of the first level, or the end of the file.
            var end = at + 1
            while (end < lines.size && !lines[end].startsWith("* ")) end++
            while (end > at + 1 && lines[end - 1].isEmpty()) end--
            lines.addAll(end, body(entry, directory))
        }
        return lines.joinToString("\n") + "\n"
    }

    private fun body(e: Entry, directory: String): List<String> = buildList {
        add("** " + listOf(e.at, oneLine(e.where)).filter { it.isNotEmpty() }.joinToString(" "))
        add("#+begin_quote")
        // A line that begins like a headline or a keyword is held back by a comma, as Org wants it.
        e.quote.trim().lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { add(if (it.startsWith("*") || it.startsWith("#+")) ",$it" else it) }
        add("#+end_quote")
        e.note.trim().lines().map { it.trim() }.filter { it.isNotEmpty() }.forEach { add(if (it.startsWith("*")) ",$it" else it) }
        val links = listOfNotNull(
            e.link?.takeIf { it.isNotEmpty() }?.let { "[[${target(it)}][Open]]" },
            e.picture?.takeIf { it.isNotEmpty() }?.let { "[[file:${target(relative(directory, it))}][Picture]]" },
        )
        if (links.isNotEmpty()) add(links.joinToString(" · "))
    }

    /** Brackets inside a link are escaped, or the link would end at them. */
    private fun target(text: String) = text.replace("\\", "\\\\").replace("[", "\\[").replace("]", "\\]")

    private fun oneLine(text: String) = text.replace(Regex("\\s+"), " ").trim()

    /**
     * [path] as seen from [directory], so that the link holds on the phone and on the PC, where the same
     * tree hangs somewhere else. Without a common directory below the root it stays as it is.
     */
    fun relative(directory: String, path: String): String {
        val from = directory.trimEnd('/').split('/').filter { it.isNotEmpty() }
        val to = path.split('/').filter { it.isNotEmpty() }
        var same = 0
        while (same < from.size && same < to.size - 1 && from[same] == to[same]) same++
        if (same < 2 || !path.startsWith("/")) return path
        return (List(from.size - same) { ".." } + to.drop(same)).joinToString("/")
    }

    /**
     * A picture went from [from] to [to]: the links to it in [file] follow. Nothing is written where no
     * link names it.
     */
    fun moved(file: File, from: String, to: String) {
        if (!file.isFile) return
        val directory = file.absoluteFile.parentFile ?: return
        val old = "[[file:${target(relative(directory.path, from))}]"
        val before = file.readText()
        if (old !in before) return
        val part = File(directory, ".${file.name}.part")
        try {
            FileOutputStream(part).use { it.write(before.replace(old, "[[file:${target(relative(directory.path, to))}]").toByteArray()); it.fd.sync() }
            check(part.renameTo(file)) { "cannot write ${file.path}" }
        } finally {
            part.delete()
        }
    }

    /** Writes the entries into [file]; the file is replaced only by one that was written whole. */
    fun append(file: File, entries: List<Entry>) {
        if (entries.isEmpty()) return
        val directory = file.absoluteFile.parentFile ?: error("no directory for ${file.path}")
        check(directory.isDirectory) { "no such directory: ${directory.path}" }
        val before = if (file.isFile) file.readText() else ""
        val after = add(before, entries, directory.path)
        val part = File(directory, ".${file.name}.part")
        try {
            FileOutputStream(part).use { it.write(after.toByteArray()); it.fd.sync() }
            check(part.renameTo(file)) { "cannot write ${file.path}" }
        } finally {
            part.delete()
        }
    }
}
