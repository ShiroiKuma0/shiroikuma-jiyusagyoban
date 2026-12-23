package com.sysadmindoc.ruledeck.core.inbox

import java.net.URLEncoder

/**
 * The calls of the protocol `shiroikuma-inbox` as addresses — docs/sister-app-contract-emacs-inbox.md.
 * Plain text in, plain text out, so that a JVM test can read what would be sent.
 */
object InboxCalls {
    const val OP_LIST = "list"
    const val OP_EDIT = "edit"
    const val OP_DELETE = "delete"

    /**
     * Only a memo's recording; the entry stays with its text. An operation of its own, not a
     * parameter of [OP_DELETE]: an Emacs that does not know it refuses, and deletes nothing.
     */
    const val OP_DELETE_AUDIO = "delete-audio"

    /** Percent-encoded UTF-8: a space is `%20` and a literal `+` is `%2B`, never the form's `+`. */
    fun encode(value: String): String = URLEncoder.encode(value, "UTF-8").replace("+", "%20")

    /**
     * The address of one call. A null [title] or [text] is not sent, which leaves that part of the
     * entry alone; an empty [text] is sent and empties it.
     */
    fun address(
        op: String,
        reply: String,
        out: String,
        heading: String = "",
        file: String = "",
        key: String? = null,
        title: String? = null,
        text: String? = null,
    ): String = buildString {
        append("org-protocol://shiroikuma-inbox?op=").append(op)
        fun add(name: String, value: String) { append('&').append(name).append('=').append(encode(value)) }
        key?.let { add("key", it) }
        title?.let { add("title", it) }
        text?.let { add("text", it) }
        if (heading.isNotBlank()) add("heading", heading.trim())
        if (file.isNotBlank()) add("file", file.trim())
        add("out", out)
        add("reply", reply)
    }
}
