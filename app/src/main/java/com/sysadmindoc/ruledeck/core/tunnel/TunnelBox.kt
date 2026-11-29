package com.sysadmindoc.ruledeck.core.tunnel

import com.sysadmindoc.ruledeck.i18n.trc

/**
 * The tunnel's state and its sessions as formatted text for a dialog (白い熊, 2026-11-29: the
 * answers of the tunnel are read in a dialog, in boxes, not in a flash): titled boxes in the markup
 * of the Text Dialog and the Information Dialog, in the language of the phone.
 *
 * For reading only. A task that decides something asks for the plain lines, which never change
 * with the language.
 */
internal object TunnelBox {
    private fun t(text: String) = trc("tunnel", text)

    fun status(
        wanted: Boolean,
        link: SshTunnel.Link,
        sinceMs: Long,
        untilMs: Long,
        to: String?,
        /** Every forward's port on this phone: its name, its address, whether anything answers there. */
        ports: List<Triple<String, String, Boolean>>,
        /** The last lines of what the tunnel did; none = no box. */
        trace: List<String> = emptyList(),
    ): String {
        val out = ArrayList<String>()
        out += "::: " + t("Tunnel")
        out += t("Wanted") + ": **" + t(if (wanted) "yes" else "no") + "**"
        out += t("State") + ": **" + t(
            when (link) {
                SshTunnel.Link.UP -> "up"
                SshTunnel.Link.DIALLING -> "dialling"
                SshTunnel.Link.DOWN -> "down"
            },
        ) + "**"
        if (sinceMs > 0L) out += t("Up since") + ": " + TunnelNotes.stamp(sinceMs)
        if (untilMs > 0L) out += t("Open until") + ": **" + TunnelNotes.stamp(untilMs) + "**"
        out += t("To") + ": " + if (to != null) "`$to`" else t("never opened")
        out += ":::"
        if (ports.isNotEmpty()) {
            out += "::: " + t("Ports on this phone")
            ports.forEach { (name, address, answers) ->
                out += "$name  `$address`: **" + t(if (answers) "answers" else "no answer") + "**"
            }
            out += ":::"
        }
        if (trace.isNotEmpty()) {
            out += "::: " + t("Last steps")
            // A back quote inside a line would end the literal span early.
            trace.forEach { out += "`" + it.replace('`', '\'') + "`" }
            out += ":::"
        }
        return out.joinToString("\n")
    }

    /** [rows] as [TunnelNotes.list] gives them, one session a line; none is said in words. */
    fun sessions(rows: String): String {
        val lines = rows.lines().filter { it.isNotBlank() }
        val out = ArrayList<String>()
        // The full list also carries the tunnel's own lines (“tunnel up”); they are no sessions.
        val count = lines.count { !Regex("""\s{2}tunnel (up|down)$""").containsMatchIn(it) }
        out += "::: " + t("Sessions") + if (count > 0) "  （$count）" else ""
        if (lines.isEmpty()) out += t("Nothing came through.") else lines.forEach { out += "`$it`" }
        out += ":::"
        return out.joinToString("\n")
    }
}
