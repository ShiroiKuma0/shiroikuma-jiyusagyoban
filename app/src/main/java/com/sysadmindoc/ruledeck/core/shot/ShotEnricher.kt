package com.sysadmindoc.ruledeck.core.shot

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.os.Build
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.multi.GenericMultipleBarcodeReader
import com.google.zxing.MultiFormatReader
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import kotlinx.serialization.json.add
import kotlinx.serialization.json.addJsonArray
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import com.sysadmindoc.ruledeck.core.engine.RunTrace

/** How screenshots are filed: the settings of 「自動改名の設定」, handed on by the task. */
@Serializable
data class ShotOptions(
    val directory: String,
    val rules: String = "",
    val quality: Int = 80,
    /** Apps whose screenshots get no link and no text. */
    val skip: String = "",
    /**
     * Where the untouched originals go, or [DELETE]: then they are removed once the new file has been
     * checked. Empty is refused — a setting that was not loaded must never cost a picture.
     */
    val originals: String,
    val ocr: Boolean = true,
    val colour: Int = ShotMarker.DEFAULT_COLOUR,
    val flash: Boolean = false,
    val penColour: Int = ShotPen.DEFAULT_COLOUR,
    /** In pixels of the picture. */
    val penWidth: Float = ShotPen.DEFAULT_WIDTH,
    /** The task that sends a picture to the PC, by name; empty = the window does not offer it. */
    val sendTask: String = "",
    /** The tags of a picture, `tag = condition, condition` — every line that fits gives its tag. Blank: [ShotRules.DEFAULT_TAGS]. */
    val tagRules: String = "",
    /** The tag list, an Org file ([ShotTagList]); empty = the window offers no tags. */
    val tagsFile: String = "",
    /** The Org file the quotes are written into ([ShotQuotes]); empty = nowhere. */
    val quotesFile: String = "",
    /** The marker for what is to be looked up later. */
    val lookupColour: Int = ShotMarker.LOOKUP_COLOUR,
    /** The window was opened to share the picture: it ends in the list of share targets. */
    val share: Boolean = false,
    /** Where “Save” of the share window files, unless another directory is chosen there. */
    val shareDirectory: String = "/sdcard/tmp",
    /** What begins the name of a screenshot that is kept as it is: `000_`. */
    val keepPrefix: String = "000_",
    /** How long the bar that says where a picture was filed stays, in seconds; 0 = no bar. */
    val noticeSeconds: Float = 6f,
) {
    fun colourOf(kind: Int) = if (kind == ShotMark.LOOKUP) lookupColour else colour

    /** Why these settings cannot be used, or null. */
    fun fault(): String? = when {
        !directory.startsWith("/") -> "the directory must be a full path: \"$directory\""
        originals != DELETE && !originals.startsWith("/") -> "say where the originals go: a full path, or \"$DELETE\""
        else -> null
    }

    companion object {
        const val DELETE = "delete"
    }
}

class ShotFiled(val file: File, val info: ShotInfo, val before: Long, val after: Long)

/** A picture made ready for sharing: the copy a target gets, and what was kept of it on the phone. */
class ShotShared(val copy: File, val filed: ShotFiled?)

/**
 * Turns a screenshot of the system into one that knows where it came from: link, title and
 * highlights inside the picture, a fraction of the size, in the directory of its category.
 *
 * The original is given up only after the new file was read back from the disk and found whole.
 */
object ShotEnricher {
    private val mutex = Mutex()

    suspend fun file(app: Context, source: File, drawing: ShotDrawing, o: ShotOptions): ShotFiled = mutex.withLock {
        withContext(Dispatchers.Default) { enrich(app, source, drawing, o) }
    }.also { notice(listOf(it), o) }

    /** The bar at the bottom of the screen: where the picture went, and what can still be done with it. */
    private fun notice(filed: List<ShotFiled>, o: ShotOptions) {
        if (o.noticeSeconds > 0 && filed.isNotEmpty()) runCatching { com.sysadmindoc.ruledeck.scenes.ShotNotice.show(filed.map { it.file }, o) }
    }

    /**
     * The picture as it is shared: drawn and cut as in the window, a plain JPEG without link or text — what
     * we know about a picture is not handed to others. With [save] it is also filed under its proper name,
     * flat in [directory]; [plainName] changes nothing but that name, to the `000_…` one of a kept
     * screenshot. The screenshot itself goes as after any filing.
     */
    suspend fun share(app: Context, source: File, drawing: ShotDrawing, o: ShotOptions, save: Boolean, directory: String, plainName: Boolean): ShotShared = mutex.withLock {
        withContext(Dispatchers.Default) {
            val bitmap = decode(withContext(Dispatchers.IO) { source.readBytes() }) ?: error("not a picture: ${source.name}")
            val at = ShotFileName.parse(source.name)?.at ?: source.lastModified()
            val bytes = compress(cut(draw(bitmap, drawing, o), drawing.crop), Bitmap.CompressFormat.JPEG, CHAT_QUALITY)
            val copy = withContext(Dispatchers.IO) {
                val room = File(app.cacheDir, SHARE_ROOM).apply { mkdirs() }
                room.listFiles().orEmpty().filter { System.currentTimeMillis() - it.lastModified() > SHARE_KEPT_MS }.forEach { it.delete() }
                val copy = free(room, ShotNaming.stamp(at), "jpg")
                FileOutputStream(copy).use { it.write(bytes); it.fd.sync() }
                copy
            }
            val filed = if (save) {
                check(directory.startsWith("/")) { "the directory must be a full path: \"$directory\"" }
                enrich(app, source, drawing, o, into = File(directory), nameAs = if (plainName) keptName(source.name, at, o.keepPrefix) else null)
            } else {
                withContext(Dispatchers.IO) { giveUp(source, o) }
                null
            }
            ShotShared(copy, filed)
        }
    }.also { shared -> shared.filed?.let { notice(listOf(it), o) } }

    /** `Screenshot_20261229_143005_app.jpg` → `000_2026-12-29_14-30-05_app`, as the task 「送る」 names it. */
    fun keptName(name: String, at: Long, prefix: String): String {
        val rest = Regex("""^[^\d]*\d{8}_\d{6}(.*?)(\.[A-Za-z]+)?$""").matchEntire(name)?.groupValues?.get(1).orEmpty()
        return prefix + ShotNaming.stamp(at) + rest
    }

    /**
     * Files the [pages] of a whole page in place of the screenshot [source] they were asked for from. The
     * screenshot goes only when all of them are filed; the pages themselves stay for the caller to remove.
     */
    suspend fun filePages(app: Context, source: File, pages: List<File>, context: ShotContext, o: ShotOptions): List<ShotFiled> = mutex.withLock {
        withContext(Dispatchers.Default) {
            val filed = pages.mapIndexed { i, page ->
                enrich(app, page, ShotDrawing(), o, context, if (pages.size > 1) "_${i + 1}" else "", ours = true)
            }
            withContext(Dispatchers.IO) { giveUp(source, o) }
            filed
        }
    }.also { notice(it, o) }

    /**
     * Puts the drawing into the picture of a page that is filed already as [target]. [page] is the untouched
     * picture it was made from. Name, date and category stay.
     */
    suspend fun markPage(app: Context, target: File, page: File, drawing: ShotDrawing, context: ShotContext, o: ShotOptions): File = mutex.withLock {
        withContext(Dispatchers.Default) {
            val before = withContext(Dispatchers.IO) { target.readBytes() }
            val info = ShotContainer.readXmp(before)?.let(ShotXmp::parse) ?: error("not one of our pictures: ${target.name}")
            val original = withContext(Dispatchers.IO) { page.readBytes() }
            val bitmap = decode(original) ?: error("not a picture: ${page.name}")
            val facts = ShotFacts(
                app = info.appPackage.orEmpty(), site = siteOf(context.url), kind = info.kind ?: ShotContext.NONE,
                title = info.title.orEmpty(), author = info.author.orEmpty(), language = context.extra["language"].orEmpty(),
            )
            val tags = tagsOf(facts, drawing, o)
            val marked = withMarks(app, info.copy(tags = subjects(info.category.orEmpty(), facts, tags), note = drawing.note.trim().ifEmpty { null }), drawing, drawing.units, context, silent = false, o)
            val drawn = cut(draw(bitmap, drawing, o), drawing.crop)
            val bytes = if (ShotContainer.isWebp(before) && maxOf(drawn.width, drawn.height) <= WEBP_LIMIT) {
                ShotContainer.withXmpWebp(compress(drawn, webp(), o.quality.coerceIn(1, 99)), ShotXmp.build(marked), ShotContainer.jpegExif(original), drawn.width, drawn.height)
            } else {
                jpeg(compress(drawn, Bitmap.CompressFormat.JPEG, JPEG_QUALITY), marked)
            }
            withContext(Dispatchers.IO) {
                val at = target.lastModified()
                val directory = target.parentFile ?: error("no directory for ${target.path}")
                val part = File(directory, ".${target.name}.part")
                // The name now tells of the quote; a part of a long page keeps its number.
                val suffix = Regex("""_\d$""").find(target.nameWithoutExtension)?.value.orEmpty()
                val name = ShotNaming.name(at, facts, info.appLabel.orEmpty(), quoteOf(marked), tags) + suffix
                val renamed = if (name == target.nameWithoutExtension) target else free(directory, name, target.extension)
                try {
                    FileOutputStream(part).use { it.write(bytes); it.fd.sync() }
                    verify(part, bytes, info.id, drawn.width, drawn.height)
                    // Moved or deleted while it was being drawn on: then it does not come back.
                    check(target.isFile) { "the picture is no longer in its place" }
                    check(part.renameTo(target)) { "cannot replace ${target.path}" }
                    if (renamed != target) check(target.renameTo(renamed)) { "cannot rename to ${renamed.path}" }
                    renamed.setLastModified(at)
                } finally {
                    part.delete()
                }
                quotes(renamed, marked, facts, at, o)
                renamed
            }
        }
    }

    /**
     * Puts the drawing into the screenshot itself, which keeps its name: the picture for a chat. The
     * file is replaced only by one that was read back whole.
     */
    suspend fun redraw(source: File, drawing: ShotDrawing, o: ShotOptions) = mutex.withLock {
        withContext(Dispatchers.Default) {
            val bitmap = decode(withContext(Dispatchers.IO) { source.readBytes() }) ?: error("not a picture: ${source.name}")
            val format = if (source.extension.equals("png", ignoreCase = true)) Bitmap.CompressFormat.PNG else Bitmap.CompressFormat.JPEG
            val drawn = cut(draw(bitmap, drawing, o), drawing.crop)
            val bytes = compress(drawn, format, CHAT_QUALITY)
            withContext(Dispatchers.IO) {
                val part = File(source.parentFile, ".${source.name}.part")
                try {
                    FileOutputStream(part).use { it.write(bytes); it.fd.sync() }
                    val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(part.path, size)
                    check(size.outWidth == drawn.width && size.outHeight == drawn.height) { "the drawn picture cannot be read back" }
                    check(part.renameTo(source)) { "cannot replace ${source.path}" }
                } finally {
                    part.delete()
                }
            }
        }
    }

    private suspend fun enrich(
        app: Context, source: File, drawing: ShotDrawing, o: ShotOptions, known: ShotContext? = null, suffix: String = "", ours: Boolean = false,
        /** Filed flat into this directory instead of the category's own. */
        into: File? = null,
        /** Filed under this name instead of the one made from what is known. */
        nameAs: String? = null,
    ): ShotFiled {
        o.fault()?.let { error(it) }
        val shot = withContext(Dispatchers.IO) { source.readBytes() }
        val shotSize = sizeOf(shot) ?: error("not a picture: ${source.name}")
        val named = ShotFileName.parse(source.name)
        val at = named?.at ?: source.lastModified()
        val context = known ?: contextOf(app, named, at, shotSize.first, shotSize.second)
        val packageName = named?.app ?: context?.app.orEmpty()
        val silent = context?.private == true || shotAppListed(o.skip, packageName)
        // A day of a picture diary: the picture itself in place of its screenshot, unless something was
        // drawn into the screenshot or cut from it — that was done to what the screen showed.
        val day = context?.takeIf { known == null && into == null && nameAs == null && !silent && it.kind == ShotContext.DAY && drawing.isEmpty && drawing.crop == null }
            ?.let { withContext(Dispatchers.IO) { ShotDay.fetch(app, it) } }
            // A photo too large to be decoded can only be kept as the JPEG it is; any other is left, and the screenshot filed.
            ?.takeIf { b -> sizeOf(b)?.let { (w, h) -> ShotContainer.isJpeg(b) || !tooLarge(w, h) } == true }
        val original = day ?: shot
        val (width, height) = sizeOf(original)!!
        // Too long for WebP or for the memory, and nothing to draw: the picture stays as it is and only gets
        // its data. A scrollshot of 2048 × 30106 is 235 MB as numbers, more than the app may hold.
        val strip = drawing.isEmpty && drawing.crop == null && (maxOf(width, height) > WEBP_LIMIT || tooLarge(width, height)) && ShotContainer.isJpeg(original)
        if (!strip && tooLarge(width, height)) error("the picture is too large to be drawn on: $width × $height")
        // A photo may lie on its side in the file, with a note of how to turn it. Decoding does not read that
        // note, and not every viewer reads it in a WebP: the pixels are turned, and the note is not kept.
        val turn = if (day == null || strip) 1 else orientationOf(day)
        val bitmap = if (strip) null else (decode(original) ?: error("not a picture: ${source.name}")).let { if (turn == 1) it else upright(it, turn) }
        val exif = if (turn == 1) ShotContainer.jpegExif(original) else null

        // A whole page is not searched for codes: its pixels as numbers would fill the memory for nothing.
        val pixels = bitmap?.takeIf { !ours && day == null }?.let { b -> IntArray(width * height).also { b.getPixels(it, 0, width, 0, 0, width, height) } }

        // What stands on the screen is not kept: only what was highlighted, and the paragraphs round it.
        val units = if (silent) emptyList() else drawing.units.ifEmpty { wordsOf(app, context, pixels, width, height, drawing, o) }
        // Not looked for in a strip. What was cut away is not read either.
        val crop = drawing.crop?.takeIf { bitmap != null }?.let { within(it, width, height) }
        val codes = when {
            silent || pixels == null -> emptyList()
            crop == null -> codes(pixels, width, height)
            else -> IntArray(crop.width * crop.height).also { bitmap!!.getPixels(it, 0, crop.width, crop.left, crop.top, crop.width, crop.height) }.let { codes(it, crop.width, crop.height) }
        }
        val label = context?.label?.ifEmpty { null } ?: ShotStore.labelOf(app, packageName)
        val facts = ShotFacts(
            app = packageName,
            site = if (silent) "" else siteOf(context?.url.orEmpty()),
            kind = context?.kind ?: ShotContext.NONE,
            title = if (silent) "" else context?.title.orEmpty(),
            text = ShotWords.fullText(units),
            codes = codes,
            author = if (silent) "" else context?.author.orEmpty(),
            language = if (silent) "" else context?.extra?.get("language").orEmpty(),
            reading = if (silent) "" else context?.extra?.get("reading").orEmpty(),
            detail = context?.extra?.get("entry_kind").orEmpty(),
            date = if (silent) "" else context?.extra?.get("date").orEmpty(),
            page = if (silent) "" else context?.extra?.get("page").orEmpty(),
        )
        val tags = tagsOf(facts, drawing, o)
        // The directory is the rule's whole name; what the picture keeps of it is the word without the codes.
        val directoryName = ShotRules.parse(o.rules.ifBlank { ShotRules.DEFAULT }).first.category(facts)
        val category = ShotRules.plain(directoryName)
        val plain = ShotInfo(
            id = "uuid:${UUID.randomUUID()}",
            createdAt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssXXX", Locale.US).format(Date(at)),
            title = facts.title.ifEmpty { null },
            author = context?.author?.takeIf { !silent && it.isNotEmpty() },
            chapter = context?.chapterTitle?.takeIf { !silent && it.isNotEmpty() },
            appPackage = packageName.ifEmpty { null },
            appLabel = label.ifEmpty { null },
            category = category.ifEmpty { null },
            kind = facts.kind,
            tags = subjects(category, facts, tags),
            note = drawing.note.trim().ifEmpty { null },
            language = facts.language.ifEmpty { null },
            reading = facts.reading.ifEmpty { null },
            // 辞書 knows the sentence and its source, and has no link to them: the sentence alone is kept too.
            from = context?.extra?.takeIf { !silent && (it["from_link"].orEmpty().isNotEmpty() || it["from_text"].orEmpty().isNotEmpty()) }?.let { e ->
                buildJsonObject { listOf("link", "title", "text", "app").forEach { k -> e["from_$k"]?.let { put(k, it) } } }.toString()
            },
            codes = codes.map(ShotXmp::clean),
            playing = context?.playing?.takeIf { !silent }?.let { Json.encodeToString(ShotPlaying.serializer(), it) },
            place = context?.book?.takeIf { !silent && it.isNotEmpty() }?.let { book -> buildJsonObject { book.forEach { (k, v) -> put(k, v) } }.toString() },
        )

        val info = withMarks(app, plain, drawing, units, context, silent, o)

        val drawn = bitmap?.let { cut(if (drawing.isEmpty) it else draw(it, drawing, o), crop) }
        val bytes = if (drawn == null) {
            jpeg(original, info)
        } else {
            if (maxOf(drawn.width, drawn.height) > WEBP_LIMIT) jpeg(compress(drawn, Bitmap.CompressFormat.JPEG, JPEG_QUALITY), info)
            else ShotContainer.withXmpWebp(compress(drawn, webp(), o.quality.coerceIn(1, 99)), ShotXmp.build(info), exif, drawn.width, drawn.height)
        }

        return withContext(Dispatchers.IO) {
            val directory = (into ?: File(o.directory, directoryName)).apply { mkdirs() }
            check(directory.isDirectory) { "cannot make the directory $directory" }
            val extension = if (ShotContainer.isWebp(bytes)) "webp" else "jpg"
            val name = (nameAs ?: ShotNaming.name(at, facts, label, quoteOf(info), tags)) + suffix
            val part = File(directory, ".${ShotNaming.stamp(at)}$suffix.part")
            val target: File
            try {
                FileOutputStream(part).use { it.write(bytes); it.fd.sync() }
                verify(part, bytes, info.id, drawn?.width ?: width, drawn?.height ?: height)
                target = free(directory, name, extension)
                check(part.renameTo(target)) { "cannot rename to $target" }
            } finally {
                part.delete()
            }
            target.setLastModified(at)
            // Only now, with the new file whole and under its name, does the original go.
            if (!ours) giveUp(source, o)
            if (!silent) quotes(target, info, facts, at, o)
            ShotFiled(target, info, original.size.toLong(), bytes.size.toLong())
        }
    }

    /**
     * The words of the screen where the window did not hand any on: from the app if it gave them, for the
     * rules. The picture itself is read only for a line of the pen that was saved before the window had
     * read it — a ring names the text inside it.
     */
    private suspend fun wordsOf(
        app: Context, context: ShotContext?, pixels: IntArray?, width: Int, height: Int, drawing: ShotDrawing, o: ShotOptions,
    ): List<ShotUnit> {
        if (context != null && context.fits(width, height)) {
            ShotWords.units(ShotWords.parse(context.words), context.kind == ShotContext.BOOK).ifEmpty { null }?.let { return it }
        }
        if (drawing.strokes.isEmpty() || !o.ocr || pixels == null) return emptyList()
        return try {
            ShotWords.units(ShotOcr.words(app, pixels, width, height))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // No text is no reason to lose the picture's link and place.
            emptyList()
        }
    }

    fun contextOf(app: Context, named: ShotFileName?, at: Long, width: Int, height: Int): ShotContext? {
        // First as a picture of the whole screen; a scrollshot or a cut-out is saved later and is another size.
        val near = ShotStore.find(app, named?.app, at, wholeScreen = true)
        if (near != null) return near
        val late = ShotStore.find(app, named?.app, at, wholeScreen = false) ?: return null
        return late.takeIf { !it.isWhole(width, height) }
    }

    /** What was marked and drawn, and the link that leads to it. */
    private fun withMarks(app: Context, info: ShotInfo, drawing: ShotDrawing, units: List<ShotUnit>, context: ShotContext?, silent: Boolean, o: ShotOptions): ShotInfo {
        // What stands inside a ring of the pen counts as highlighted too. What was cut away does not.
        val marks = drawing.keptMarks()
        val rings = drawing.strokes.mapNotNull { ShotPen.ring(units, it) }.filter { it.mark.text.isNotBlank() }
        val passage = marks.firstOrNull() ?: rings.firstNotNullOfOrNull { it.passage }
        val link = if (silent) null else context?.let { ShotLink.of(it, passage) }
        val all = marks + rings.map { it.mark }
        val note = drawing.note.trim()
        // A highlight in the picture is one in the book too, where the reader can make it.
        val inBook = if (silent || context?.kind != ShotContext.BOOK) emptyList() else all.mapIndexed { i, mark ->
            ShotLink.of(context, mark)?.let { ShotBooks.highlight(app, it, o.colourOf(mark.kind), ShotMark.KIND_NAMES[mark.kind], if (i == 0) note else "") }.orEmpty()
        }
        return info.copy(
            link = link,
            openWith = if (link == null) null else context?.let(ShotLink::openWith),
            highlights = all.map { ShotXmp.clean(it.text) },
            highlightPlaces = marks.map { placeOf(it, it, context, drawing.crop) } + rings.map { placeOf(it.mark, it.passage, context, drawing.crop) },
            highlightParagraphs = if (silent) emptyList() else all.map { ShotXmp.clean(it.paragraph) },
            highlightKinds = all.map { ShotMark.KIND_NAMES[it.kind] },
            bookHighlights = if (inBook.any { it.isNotEmpty() }) inBook else emptyList(),
        )
    }

    /** The tags of the name: those of the rules and those chosen in the window, in their order. */
    private fun tagsOf(facts: ShotFacts, drawing: ShotDrawing, o: ShotOptions): List<String> =
        ShotTags.order(ShotRules.parse(o.tagRules.ifBlank { ShotRules.DEFAULT_TAGS }).first.all(facts) + drawing.tags)

    /** What the picture is filed under, for a reader of its data: the category, the site and the words among its tags. */
    private fun subjects(category: String, facts: ShotFacts, tags: List<String>): List<String> =
        (listOf(category, facts.site) + tags.filter { !it.startsWith("[") && !it.startsWith("(") }).filter { it.isNotEmpty() }.distinct()

    /** The first quote: what is to be looked up later is no quote. */
    private fun quoteOf(info: ShotInfo): String? =
        info.highlights.withIndex().firstOrNull { info.highlightKinds.getOrNull(it.index) != ShotMark.KIND_NAMES[ShotMark.LOOKUP] }?.value?.ifBlank { null }

    /** The quotes of a filed picture go into the quotes file. A fault there costs neither picture nor filing. */
    private fun quotes(target: File, info: ShotInfo, facts: ShotFacts, at: Long, o: ShotOptions) {
        if (o.quotesFile.isBlank()) return
        val lookup = ShotMark.KIND_NAMES[ShotMark.LOOKUP]
        val heading = ShotQuotes.heading(info.title.orEmpty().takeIf { facts.kind == ShotContext.BOOK }.orEmpty(), info.author.orEmpty(), facts.site, info.appLabel.orEmpty())
        val entries = info.highlights.withIndex().filter { info.highlightKinds.getOrNull(it.index) != lookup && it.value.isNotBlank() }.mapIndexed { n, (i, text) ->
            ShotQuotes.Entry(
                heading = heading,
                at = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(at)),
                where = if (facts.kind == ShotContext.BOOK) info.chapter.orEmpty() else info.title.orEmpty(),
                quote = text,
                note = if (n == 0) info.note.orEmpty() else "",
                link = info.highlightPlaces.getOrNull(i)?.let { place ->
                    runCatching { (Json.parseToJsonElement(place) as? kotlinx.serialization.json.JsonObject)?.get("link")?.let { (it as? kotlinx.serialization.json.JsonPrimitive)?.content } }.getOrNull()
                } ?: info.link,
                picture = target.path,
            )
        }
        if (entries.isEmpty()) return
        runCatching { ShotQuotes.append(File(o.quotesFile), entries) }
            .onFailure { RunTrace.line("quotes: not written into ${o.quotesFile}: ${it.message ?: it.javaClass.simpleName}") }
    }

    private fun within(r: ShotRect, width: Int, height: Int): ShotRect? {
        val left = r.left.coerceIn(0, width)
        val top = r.top.coerceIn(0, height)
        val right = r.right.coerceIn(left, width)
        val bottom = r.bottom.coerceIn(top, height)
        return ShotRect(left, top, right, bottom).takeIf { it.width >= 8 && it.height >= 8 && (it.width < width || it.height < height) }
    }

    /** The part of [bitmap] that is kept. */
    private fun cut(bitmap: Bitmap, crop: ShotRect?): Bitmap {
        val r = crop?.let { within(it, bitmap.width, bitmap.height) } ?: return bitmap
        return Bitmap.createBitmap(bitmap, r.left, r.top, r.width, r.height)
    }

    /** Whether a picture of this size cannot be held as a whole. */
    fun tooLarge(width: Int, height: Int) = width.toLong() * height > MOST_PIXELS

    private fun decode(bytes: ByteArray): Bitmap? = BitmapFactory.decodeByteArray(
        bytes, 0, bytes.size,
        BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888; inMutable = true },
    )

    private fun draw(bitmap: Bitmap, drawing: ShotDrawing, o: ShotOptions): Bitmap {
        val canvas = if (bitmap.isMutable) bitmap else bitmap.copy(Bitmap.Config.ARGB_8888, true)
        drawing.marks.groupBy { it.kind }.forEach { (kind, marks) ->
            ShotMarker.paint(bitmap.width, bitmap.height, marks.flatMap { it.shotRects() }, o.colourOf(kind)) { bitmap.read(it) }.forEach { p ->
                if (p.rect.width > 0 && p.rect.height > 0) {
                    canvas.setPixels(p.pixels, 0, p.rect.width, p.rect.left, p.rect.top, p.rect.width, p.rect.height)
                }
            }
        }
        ShotPen.paint(Canvas(canvas), drawing.strokes, o.penColour, o.penWidth)
        return canvas
    }

    private fun Bitmap.read(r: ShotRect) = IntArray(r.width * r.height).also { getPixels(it, 0, r.width, r.left, r.top, r.width, r.height) }

    private fun webp(): Bitmap.CompressFormat =
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) Bitmap.CompressFormat.WEBP_LOSSY else Bitmap.CompressFormat.WEBP

    private fun compress(bitmap: Bitmap, format: Bitmap.CompressFormat, quality: Int): ByteArray {
        val out = ByteArrayOutputStream(512 * 1024)
        check(bitmap.compress(format, quality, out)) { "the picture could not be compressed" }
        return out.toByteArray()
    }

    /** One segment of a JPEG holds 64 KB: the paragraphs round the highlights are what can be done without. */
    private fun jpeg(file: ByteArray, info: ShotInfo): ByteArray {
        if (!ShotContainer.isJpeg(file)) error("the picture is too large to be filed")
        return ShotContainer.withXmpJpeg(file, ShotXmp.build(info))
            ?: ShotContainer.withXmpJpeg(file, ShotXmp.build(info.copy(highlightParagraphs = emptyList())))
            ?: error("the picture's data does not fit into a JPEG")
    }

    private fun verify(file: File, written: ByteArray, id: String, width: Int, height: Int) {
        val back = file.readBytes()
        check(back.contentEquals(written)) { "the new file is not what was written" }
        check(id in (ShotContainer.readXmp(back) ?: error("the new file lost its data"))) { "the new file's data is not what was written" }
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(back, 0, back.size, size)
        check(size.outWidth == width && size.outHeight == height) { "the new file has another size" }
        // Decoded to the end, but a long one held small.
        val small = BitmapFactory.Options().apply { inSampleSize = if (tooLarge(width, height)) 8 else 1 }
        (BitmapFactory.decodeByteArray(back, 0, back.size, small) ?: error("the new file cannot be decoded")).recycle()
    }

    /** How the file says its picture is to be turned (the EXIF orientation, 1–8); 1 is upright, and so is no answer. */
    private fun orientationOf(bytes: ByteArray): Int = runCatching {
        android.media.ExifInterface(java.io.ByteArrayInputStream(bytes))
            .getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, android.media.ExifInterface.ORIENTATION_NORMAL)
    }.getOrDefault(1).takeIf { it in 1..8 } ?: 1

    /** [bitmap] as the orientation [turn] means it to be seen. */
    private fun upright(bitmap: Bitmap, turn: Int): Bitmap {
        val m = android.graphics.Matrix()
        when (turn) {
            2 -> m.setScale(-1f, 1f)
            3 -> m.setRotate(180f)
            4 -> m.setScale(1f, -1f)
            5 -> { m.setRotate(90f); m.postScale(-1f, 1f) }
            6 -> m.setRotate(90f)
            7 -> { m.setRotate(270f); m.postScale(-1f, 1f) }
            8 -> m.setRotate(270f)
            else -> return bitmap
        }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, m, true)
    }

    /** Width and height of a picture, or null when it is none. */
    private fun sizeOf(bytes: ByteArray): Pair<Int, Int>? {
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, size)
        return (size.outWidth to size.outHeight).takeIf { size.outWidth > 0 && size.outHeight > 0 }
    }

    /** A name in [directory] that is not taken: [name], or with “_2”, “_3” … after it. */
    fun free(directory: File, name: String, extension: String): File {
        var n = 1
        while (true) {
            val file = File(directory, if (n == 1) "$name.$extension" else "${name}_$n.$extension")
            if (!file.exists()) return file
            n++
        }
    }

    private fun giveUp(source: File, o: ShotOptions) {
        if (o.originals == ShotOptions.DELETE) {
            check(source.delete()) { "filed, but the original could not be removed: ${source.path}" }
        } else {
            keep(source, File(o.originals))
        }
    }

    private fun keep(source: File, directory: File) {
        directory.mkdirs()
        val target = free(directory, source.nameWithoutExtension, source.extension)
        if (!source.renameTo(target)) {
            source.copyTo(target)
            check(target.length() == source.length() && source.delete()) { "filed, but the original could not be moved: ${source.path}" }
        }
    }

    private fun placeOf(mark: ShotMark, passage: ShotMark?, context: ShotContext?, crop: ShotRect?): String = buildJsonObject {
        put("block", mark.block)
        context?.let { c -> ShotLink.of(c, passage)?.let { put("link", it) } }
        // In the pixels of the picture as it was saved.
        val dx = crop?.left ?: 0
        val dy = crop?.top ?: 0
        putJsonArray("rects") { mark.rects.forEach { r -> addJsonArray { add(r[0] - dx); add(r[1] - dy); add(r[2] - dx); add(r[3] - dy) } } }
    }.toString()

    private fun codes(pixels: IntArray, width: Int, height: Int): List<String> = runCatching {
        val reader = MultiFormatReader().apply {
            setHints(mapOf(DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE, BarcodeFormat.DATA_MATRIX, BarcodeFormat.AZTEC)))
        }
        val image = BinaryBitmap(HybridBinarizer(RGBLuminanceSource(width, height, pixels)))
        GenericMultipleBarcodeReader(reader).decodeMultiple(image).map { it.text }.filter { !it.isNullOrBlank() }.distinct().take(8)
    }.getOrDefault(emptyList())

    /** The longest side a WebP file can have. */
    private const val WEBP_LIMIT = 16_383
    private const val JPEG_QUALITY = 88

    /** What is decoded as a whole at most: 100 MB as numbers, over three times the fully open screen. */
    private const val MOST_PIXELS = 25_000_000L

    /** A drawn screenshot for a chat stays as sharp as the system's own. */
    private const val CHAT_QUALITY = 95

    /** Where the copies handed to share targets lie, in the cache; a target reads its copy after the window has closed. */
    const val SHARE_ROOM = "shot-share"
    private const val SHARE_KEPT_MS = 24 * 60 * 60 * 1000L
}
