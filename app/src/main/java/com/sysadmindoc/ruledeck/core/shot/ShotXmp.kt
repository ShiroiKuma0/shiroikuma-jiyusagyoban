package com.sysadmindoc.ruledeck.core.shot

import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.ByteArrayInputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * What a filed screenshot knows about itself; written into the picture as XMP.
 *
 * The field names are a contract with 白い熊 書類管理, which shows them and opens [link]
 * (docs/enriched-screenshots.md).
 */
data class ShotInfo(
    val id: String = "",
    val createdAt: String = "",
    val link: String? = null,
    val openWith: String? = null,
    val title: String? = null,
    val author: String? = null,
    val chapter: String? = null,
    val appPackage: String? = null,
    val appLabel: String? = null,
    val category: String? = null,
    val kind: String? = null,
    val tags: List<String> = emptyList(),
    val highlights: List<String> = emptyList(),
    /** JSON, one per highlight. */
    val highlightPlaces: List<String> = emptyList(),
    /** The paragraph each highlight stands in, in the order of the highlights. */
    val highlightParagraphs: List<String> = emptyList(),
    val codes: List<String> = emptyList(),
    /** JSON: the place in the book. */
    val place: String? = null,
    /** JSON: the video or music at that moment ([ShotPlaying]). */
    val playing: String? = null,
    /** 白い熊's own remark on what was highlighted. */
    val note: String? = null,
    /** `quote` or `lookup` for each highlight, in their order. */
    val highlightKinds: List<String> = emptyList(),
    /** The id of the highlight made in the book for each of ours, in their order; empty where there is none. */
    val bookHighlights: List<String> = emptyList(),
    /** JSON: where a dictionary entry was opened from (`link`, `title`, `text`, `app`). */
    val from: String? = null,
    val language: String? = null,
    val reading: String? = null,
)

object ShotXmp {
    const val NS = "http://shiroikuma/ns/shot/1.0/"
    const val VERSION = "1"
    private const val RDF = "http://www.w3.org/1999/02/22-rdf-syntax-ns#"
    private const val DC = "http://purl.org/dc/elements/1.1/"
    private const val XMP = "http://ns.adobe.com/xap/1.0/"
    private const val XMP_MM = "http://ns.adobe.com/xap/1.0/mm/"

    fun build(info: ShotInfo): String = buildString {
        append("<?xpacket begin=\"\uFEFF\" id=\"W5M0MpCehiHzreSzNTczkc9d\"?>\n")
        append("<x:xmpmeta xmlns:x=\"adobe:ns:meta/\"><rdf:RDF xmlns:rdf=\"$RDF\">")
        append("<rdf:Description rdf:about=\"\" xmlns:dc=\"$DC\" xmlns:xmp=\"$XMP\" xmlns:xmpMM=\"$XMP_MM\" xmlns:sk=\"$NS\">\n")
        fun one(name: String, value: String?) {
            if (!value.isNullOrBlank()) append("<$name>").append(escape(value)).append("</$name>\n")
        }
        fun many(name: String, kind: String, values: List<String>) {
            if (values.isEmpty()) return
            append("<$name><rdf:$kind>")
            values.forEach { append("<rdf:li>").append(escape(it)).append("</rdf:li>") }
            append("</rdf:$kind></$name>\n")
        }
        one("sk:version", VERSION)
        one("xmpMM:DocumentID", info.id)
        one("xmp:CreateDate", info.createdAt)
        one("dc:source", info.link)
        one("sk:link", info.link)
        one("sk:openWith", info.openWith)
        if (!info.title.isNullOrBlank()) {
            append("<dc:title><rdf:Alt><rdf:li xml:lang=\"x-default\">").append(escape(info.title)).append("</rdf:li></rdf:Alt></dc:title>\n")
        }
        one("sk:author", info.author)
        one("sk:chapter", info.chapter)
        one("sk:appPackage", info.appPackage)
        one("sk:appLabel", info.appLabel)
        one("sk:category", info.category)
        one("sk:kind", info.kind)
        many("dc:subject", "Bag", info.tags)
        many("sk:highlights", "Seq", info.highlights)
        many("sk:highlightPlaces", "Seq", info.highlightPlaces)
        many("sk:highlightParagraphs", "Seq", info.highlightParagraphs)
        many("sk:codes", "Seq", info.codes)
        one("sk:place", info.place)
        one("sk:playing", info.playing)
        one("sk:note", info.note)
        many("sk:highlightKinds", "Seq", info.highlightKinds)
        // A list may not have empty items for every reader: one without a highlight in the book says “-”.
        many("sk:bookHighlights", "Seq", info.bookHighlights.map { it.ifEmpty { "-" } })
        one("sk:from", info.from)
        one("sk:language", info.language)
        one("sk:reading", info.reading)
        append("</rdf:Description></rdf:RDF></x:xmpmeta>\n<?xpacket end=\"w\"?>")
    }

    /** Null when this is no XMP of ours. */
    fun parse(xmp: String): ShotInfo? = runCatching {
        val factory = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = true }
        // The packet wrapper is not needed, and Android's parser trips over the byte order mark in it.
        val body = xmp.substring(xmp.indexOf("<x:xmpmeta"), xmp.indexOf("</x:xmpmeta>") + "</x:xmpmeta>".length)
        val document = factory.newDocumentBuilder().parse(ByteArrayInputStream(body.toByteArray()))
        val fields = HashMap<String, Element>()
        val descriptions = document.getElementsByTagNameNS(RDF, "Description")
        for (i in 0 until descriptions.length) {
            children(descriptions.item(i)).forEach { fields["${it.namespaceURI}${it.localName}"] = it }
        }
        fun one(ns: String, name: String) = fields[ns + name]?.textContent?.ifEmpty { null }
        fun many(ns: String, name: String): List<String> =
            fields[ns + name]?.let { children(it).firstOrNull() }?.let { list -> children(list).map { it.textContent } }.orEmpty()
        if (one(NS, "version") == null) return null
        ShotInfo(
            id = one(XMP_MM, "DocumentID").orEmpty(),
            createdAt = one(XMP, "CreateDate").orEmpty(),
            link = one(NS, "link"),
            openWith = one(NS, "openWith"),
            title = many(DC, "title").firstOrNull(),
            author = one(NS, "author"),
            chapter = one(NS, "chapter"),
            appPackage = one(NS, "appPackage"),
            appLabel = one(NS, "appLabel"),
            category = one(NS, "category"),
            kind = one(NS, "kind"),
            tags = many(DC, "subject"),
            highlights = many(NS, "highlights"),
            highlightPlaces = many(NS, "highlightPlaces"),
            highlightParagraphs = many(NS, "highlightParagraphs"),
            codes = many(NS, "codes"),
            place = one(NS, "place"),
            playing = one(NS, "playing"),
            note = one(NS, "note"),
            highlightKinds = many(NS, "highlightKinds"),
            bookHighlights = many(NS, "bookHighlights").map { if (it == "-") "" else it },
            from = one(NS, "from"),
            language = one(NS, "language"),
            reading = one(NS, "reading"),
        )
    }.getOrNull()

    private fun children(node: Node): List<Element> {
        val out = ArrayList<Element>()
        var child = node.firstChild
        while (child != null) {
            if (child is Element) out += child
            child = child.nextSibling
        }
        return out
    }

    /** What XML 1.0 cannot carry at all, a picture's text layer sometimes does: such characters go. */
    fun clean(text: String): String = buildString(text.length) {
        var i = 0
        while (i < text.length) {
            val code = text.codePointAt(i)
            val length = Character.charCount(code)
            val allowed = code == 0x9 || code == 0xA || code in 0x20..0xD7FF || code in 0xE000..0xFFFD || code in 0x10000..0x10FFFF
            if (allowed) append(text, i, i + length) else if (code == 0xD) append('\n')
            i += length
        }
    }

    private fun escape(text: String): String =
        clean(text).replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
}
