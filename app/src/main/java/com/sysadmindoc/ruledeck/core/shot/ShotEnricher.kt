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
) {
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
    }

    /**
     * Puts the drawing into the picture of a page that is filed already as [target]. [page] is the untouched
     * picture it was made from. Name, date and category stay.
     */
    suspend fun markPage(target: File, page: File, drawing: ShotDrawing, context: ShotContext, o: ShotOptions) = mutex.withLock {
        withContext(Dispatchers.Default) {
            val before = withContext(Dispatchers.IO) { target.readBytes() }
            val info = ShotContainer.readXmp(before)?.let(ShotXmp::parse) ?: error("not one of our pictures: ${target.name}")
            val original = withContext(Dispatchers.IO) { page.readBytes() }
            val bitmap = decode(original) ?: error("not a picture: ${page.name}")
            val marked = withMarks(info, drawing, drawing.units, context, silent = false)
            val drawn = draw(bitmap, drawing, o)
            val bytes = if (ShotContainer.isWebp(before)) {
                ShotContainer.withXmpWebp(compress(drawn, webp(), o.quality.coerceIn(1, 99)), ShotXmp.build(marked), ShotContainer.jpegExif(original), bitmap.width, bitmap.height)
            } else {
                jpeg(compress(drawn, Bitmap.CompressFormat.JPEG, JPEG_QUALITY), marked)
            }
            withContext(Dispatchers.IO) {
                val at = target.lastModified()
                val part = File(target.parentFile, ".${target.name}.part")
                try {
                    FileOutputStream(part).use { it.write(bytes); it.fd.sync() }
                    verify(part, bytes, info.id, bitmap.width, bitmap.height)
                    // Moved or deleted while it was being drawn on: then it does not come back.
                    check(target.isFile) { "the picture is no longer in its place" }
                    check(part.renameTo(target)) { "cannot replace ${target.path}" }
                    target.setLastModified(at)
                } finally {
                    part.delete()
                }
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
            val bytes = compress(draw(bitmap, drawing, o), format, CHAT_QUALITY)
            withContext(Dispatchers.IO) {
                val part = File(source.parentFile, ".${source.name}.part")
                try {
                    FileOutputStream(part).use { it.write(bytes); it.fd.sync() }
                    val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(part.path, size)
                    check(size.outWidth == bitmap.width && size.outHeight == bitmap.height) { "the drawn picture cannot be read back" }
                    check(part.renameTo(source)) { "cannot replace ${source.path}" }
                } finally {
                    part.delete()
                }
            }
        }
    }

    private suspend fun enrich(
        app: Context, source: File, drawing: ShotDrawing, o: ShotOptions, known: ShotContext? = null, suffix: String = "", ours: Boolean = false,
    ): ShotFiled {
        o.fault()?.let { error(it) }
        val original = withContext(Dispatchers.IO) { source.readBytes() }
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(original, 0, original.size, size)
        val width = size.outWidth
        val height = size.outHeight
        if (width <= 0 || height <= 0) error("not a picture: ${source.name}")
        // Too long for WebP or for the memory, and nothing to draw: the picture stays as it is and only gets
        // its data. A scrollshot of 2048 × 30106 is 235 MB as numbers, more than the app may hold.
        val strip = drawing.isEmpty && (maxOf(width, height) > WEBP_LIMIT || tooLarge(width, height)) && ShotContainer.isJpeg(original)
        if (!strip && tooLarge(width, height)) error("the picture is too large to be drawn on: $width × $height")
        val bitmap = if (strip) null else decode(original) ?: error("not a picture: ${source.name}")
        val named = ShotFileName.parse(source.name)
        val at = named?.at ?: source.lastModified()
        val context = known ?: contextOf(app, named, at, width, height)
        val packageName = named?.app ?: context?.app.orEmpty()
        val silent = context?.private == true || shotAppListed(o.skip, packageName)

        // A whole page is not searched for codes: its pixels as numbers would fill the memory for nothing.
        val pixels = bitmap?.takeIf { !ours }?.let { b -> IntArray(width * height).also { b.getPixels(it, 0, width, 0, 0, width, height) } }

        // What stands on the screen is not kept: only what was highlighted, and the paragraphs round it.
        val units = if (silent) emptyList() else drawing.units.ifEmpty { wordsOf(app, context, pixels, width, height, drawing, o) }
        // Not looked for in a strip.
        val codes = if (silent || pixels == null) emptyList() else codes(pixels, width, height)
        val label = context?.label?.ifEmpty { null } ?: ShotStore.labelOf(app, packageName)
        val facts = ShotFacts(
            app = packageName,
            site = if (silent) "" else siteOf(context?.url.orEmpty()),
            kind = context?.kind ?: ShotContext.NONE,
            title = if (silent) "" else context?.title.orEmpty(),
            text = ShotWords.fullText(units),
            codes = codes,
        )
        val category = ShotRules.parse(o.rules.ifBlank { ShotRules.DEFAULT }).first.category(facts)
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
            tags = listOf(category, facts.site).filter { it.isNotEmpty() },
            codes = codes.map(ShotXmp::clean),
            playing = context?.playing?.takeIf { !silent }?.let { Json.encodeToString(ShotPlaying.serializer(), it) },
            place = context?.book?.takeIf { !silent && it.isNotEmpty() }?.let { book -> buildJsonObject { book.forEach { (k, v) -> put(k, v) } }.toString() },
        )

        val info = withMarks(plain, drawing, units, context, silent)

        val bytes = if (bitmap == null) {
            jpeg(original, info)
        } else {
            val drawn = if (drawing.isEmpty) bitmap else draw(bitmap, drawing, o)
            if (maxOf(width, height) > WEBP_LIMIT) jpeg(compress(drawn, Bitmap.CompressFormat.JPEG, JPEG_QUALITY), info)
            else ShotContainer.withXmpWebp(compress(drawn, webp(), o.quality.coerceIn(1, 99)), ShotXmp.build(info), ShotContainer.jpegExif(original), width, height)
        }

        return withContext(Dispatchers.IO) {
            val directory = File(o.directory, category).apply { mkdirs() }
            check(directory.isDirectory) { "cannot make the directory $directory" }
            val extension = if (ShotContainer.isWebp(bytes)) "webp" else "jpg"
            val name = shotName(at, facts, label) + suffix
            val part = File(directory, ".$name.part")
            val target: File
            try {
                FileOutputStream(part).use { it.write(bytes); it.fd.sync() }
                verify(part, bytes, info.id, width, height)
                target = free(directory, name, extension)
                check(part.renameTo(target)) { "cannot rename to $target" }
            } finally {
                part.delete()
            }
            target.setLastModified(at)
            // Only now, with the new file whole and under its name, does the original go.
            if (!ours) giveUp(source, o)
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
    private fun withMarks(info: ShotInfo, drawing: ShotDrawing, units: List<ShotUnit>, context: ShotContext?, silent: Boolean): ShotInfo {
        // What stands inside a ring of the pen counts as highlighted too.
        val marks = drawing.marks
        val rings = drawing.strokes.mapNotNull { ShotPen.ring(units, it) }.filter { it.mark.text.isNotBlank() }
        val passage = marks.firstOrNull() ?: rings.firstNotNullOfOrNull { it.passage }
        val link = if (silent) null else context?.let { ShotLink.of(it, passage) }
        val all = marks + rings.map { it.mark }
        return info.copy(
            link = link,
            openWith = if (link == null) null else context?.let(ShotLink::openWith),
            highlights = all.map { ShotXmp.clean(it.text) },
            highlightPlaces = marks.map { placeOf(it, it, context) } + rings.map { placeOf(it.mark, it.passage, context) },
            highlightParagraphs = if (silent) emptyList() else all.map { ShotXmp.clean(it.paragraph) },
        )
    }

    /** Whether a picture of this size cannot be held as a whole. */
    fun tooLarge(width: Int, height: Int) = width.toLong() * height > MOST_PIXELS

    private fun decode(bytes: ByteArray): Bitmap? = BitmapFactory.decodeByteArray(
        bytes, 0, bytes.size,
        BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888; inMutable = true },
    )

    private fun draw(bitmap: Bitmap, drawing: ShotDrawing, o: ShotOptions): Bitmap {
        val canvas = if (bitmap.isMutable) bitmap else bitmap.copy(Bitmap.Config.ARGB_8888, true)
        ShotMarker.paint(bitmap.width, bitmap.height, drawing.marks.flatMap { it.shotRects() }, o.colour) { bitmap.read(it) }.forEach { p ->
            if (p.rect.width > 0 && p.rect.height > 0) {
                canvas.setPixels(p.pixels, 0, p.rect.width, p.rect.left, p.rect.top, p.rect.width, p.rect.height)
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

    private fun free(directory: File, name: String, extension: String): File {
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

    private fun placeOf(mark: ShotMark, passage: ShotMark?, context: ShotContext?): String = buildJsonObject {
        put("block", mark.block)
        context?.let { c -> ShotLink.of(c, passage)?.let { put("link", it) } }
        putJsonArray("rects") { mark.rects.forEach { r -> addJsonArray { r.forEach { add(it) } } } }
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
}
