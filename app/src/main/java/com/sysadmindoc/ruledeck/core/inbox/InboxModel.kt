package com.sysadmindoc.ruledeck.core.inbox

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

// 受信箱 as Emacs hands it over — docs/sister-app-contract-emacs-inbox.md, section 2. The app never
// reads the Org file: this is all it knows of the section, and every change goes back to Emacs.

/** A link of an entry's body: where it leads and what it is called. */
data class InboxLink(val url: String, val label: String)

/** A heading below an entry, with what stands under it. */
data class InboxChild(
    val level: Int,
    val todo: String,
    val title: String,
    val tags: List<String>,
    val text: String,
    val links: List<InboxLink>,
    val children: List<InboxChild>,
)

/** What an entry is, as far as the file tells: it decides the colour and the actions. */
enum class InboxKind { MEMO, LINK, TEXT, NOTE }

/** One entry of the section. [key] is Emacs's and means nothing here; it is good for one answer only. */
data class InboxEntry(
    val key: String,
    val level: Int,
    val todo: String,
    val title: String,
    val tags: List<String>,
    /** Epoch seconds of “Entered on”; 0 when the entry has no such line. */
    val entered: Long,
    /** The recording of a voice memo; empty for any other entry. */
    val audio: String,
    /** `uncorrected`, `corrected`, or empty. */
    val transcript: String,
    /** What the editor changes: a memo's transcription, any other entry's own body. */
    val text: String,
    val links: List<InboxLink>,
    val children: List<InboxChild>,
) {
    val kind: InboxKind
        get() = when {
            audio.isNotEmpty() -> InboxKind.MEMO
            links.isNotEmpty() -> InboxKind.LINK
            text.isNotBlank() -> InboxKind.TEXT
            else -> InboxKind.NOTE
        }

    /** A memo's sublevels other than its transcription, which [text] already holds. */
    val ownChildren: List<InboxChild>
        get() = if (audio.isEmpty()) children else children.filterNot { it.title == "転写" || it.title == "未修正の転写" }

    fun day(zone: ZoneId): LocalDate? = if (entered <= 0) null else Instant.ofEpochSecond(entered).atZone(zone).toLocalDate()
}

data class InboxSection(val file: String, val heading: String, val entries: List<InboxEntry>)

/** What the rows view lists: a day's heading, or an entry under it. */
sealed interface InboxItem {
    /** [day] is null for the entries without an “Entered on” line; they stand last. */
    data class Day(val day: LocalDate?) : InboxItem
    data class Entry(val entry: InboxEntry) : InboxItem
}

object InboxModel {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    /** The section out of Emacs's JSON; null when it is not that. A field that is missing is empty. */
    fun parse(text: String): InboxSection? = runCatching {
        val root = json.parseToJsonElement(text) as? JsonObject ?: return null
        InboxSection(
            file = root.str("file"),
            heading = root.str("heading"),
            entries = root.list("entries").mapNotNull { (it as? JsonObject)?.let(::entry) },
        )
    }.getOrNull()

    private fun entry(o: JsonObject) = InboxEntry(
        key = o.str("key"),
        level = o.int("level", 2),
        todo = o.str("todo"),
        title = o.str("title"),
        tags = o.strings("tags"),
        entered = (o["entered"] as? JsonPrimitive)?.longOrNull ?: 0L,
        audio = o.str("audio"),
        transcript = o.str("transcript"),
        text = o.str("text"),
        links = o.links(),
        children = o.children(),
    )

    private fun child(o: JsonObject): InboxChild = InboxChild(
        level = o.int("level", 3),
        todo = o.str("todo"),
        title = o.str("title"),
        tags = o.strings("tags"),
        text = o.str("text"),
        links = o.links(),
        children = o.children(),
    )

    private fun JsonObject.str(name: String): String = (this[name] as? JsonPrimitive)?.contentOrNull.orEmpty()
    private fun JsonObject.int(name: String, otherwise: Int): Int = (this[name] as? JsonPrimitive)?.intOrNull ?: otherwise
    private fun JsonObject.list(name: String): List<JsonElement> = (this[name] as? JsonArray).orEmpty()
    private fun JsonObject.strings(name: String): List<String> = list(name).mapNotNull { (it as? JsonPrimitive)?.contentOrNull }
    private fun JsonObject.children(): List<InboxChild> = list("children").mapNotNull { (it as? JsonObject)?.let(::child) }
    private fun JsonObject.links(): List<InboxLink> = list("links").mapNotNull { e ->
        val o = e as? JsonObject ?: return@mapNotNull null
        val url = o.str("url")
        if (url.isEmpty()) null else InboxLink(url, o.str("label").ifEmpty { url })
    }

    /** Whether [entry] holds [query] — in its heading, its text, a tag, a link or a sublevel. */
    fun matches(entry: InboxEntry, query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        fun String.has() = contains(q, ignoreCase = true)
        fun InboxChild.has(): Boolean = title.has() || text.has() || children.any { it.has() }
        return entry.title.has() || entry.text.has() || entry.tags.any { it.has() } ||
            entry.links.any { it.url.has() || it.label.has() } || entry.children.any { it.has() }
    }

    /**
     * The rows view: newest first under the heading of its day, the entries without a date last.
     * Entries of one moment keep the order of the file.
     */
    fun items(entries: List<InboxEntry>, zone: ZoneId): List<InboxItem> {
        val dated = entries.filter { it.entered > 0 }.sortedByDescending { it.entered }
        val undated = entries.filter { it.entered <= 0 }
        val out = ArrayList<InboxItem>()
        var last: LocalDate? = null
        dated.forEach { e ->
            val day = e.day(zone)
            if (day != last) { out += InboxItem.Day(day); last = day }
            out += InboxItem.Entry(e)
        }
        if (undated.isNotEmpty()) {
            out += InboxItem.Day(null)
            undated.forEach { out += InboxItem.Entry(it) }
        }
        return out
    }

    /** `m:ss` of a length in milliseconds; empty when it is not known. */
    fun clock(millis: Long): String = if (millis <= 0) "" else {
        val s = (millis + 500) / 1000
        "%d:%02d".format(s / 60, s % 60)
    }
}
