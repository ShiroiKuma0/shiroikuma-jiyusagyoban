package com.sysadmindoc.ruledeck.ui.shot

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import android.view.Gravity
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import android.content.ClipData
import android.content.ComponentName
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import com.sysadmindoc.ruledeck.core.shot.ShotTag
import com.sysadmindoc.ruledeck.core.shot.ShotTagList
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.actions.FlashOverlay
import com.sysadmindoc.ruledeck.core.engine.executeAndLogTask
import com.sysadmindoc.ruledeck.core.engine.resolveTaskByName
import com.sysadmindoc.ruledeck.core.shot.ShotContext
import com.sysadmindoc.ruledeck.core.shot.ShotDrawing
import com.sysadmindoc.ruledeck.core.shot.ShotEnricher
import com.sysadmindoc.ruledeck.core.shot.ShotFileName
import com.sysadmindoc.ruledeck.core.shot.ShotGray
import com.sysadmindoc.ruledeck.core.shot.ShotMark
import com.sysadmindoc.ruledeck.core.shot.ShotMarks
import com.sysadmindoc.ruledeck.core.shot.ShotOcr
import com.sysadmindoc.ruledeck.core.shot.ShotOptions
import com.sysadmindoc.ruledeck.core.shot.ShotSnap
import com.sysadmindoc.ruledeck.core.shot.ShotStore
import com.sysadmindoc.ruledeck.core.shot.ShotStroke
import com.sysadmindoc.ruledeck.core.shot.ShotPageWork
import com.sysadmindoc.ruledeck.core.shot.ShotRect
import com.sysadmindoc.ruledeck.core.shot.ShotUnit
import com.sysadmindoc.ruledeck.core.shot.ShotWords
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File

/** The picture, its words and what is marked in it; survives folding and unfolding. */
class ShotHighlightModel : ViewModel() {
    enum class State { LOADING, READY, NO_TEXT, NO_PICTURE }
    enum class Tool { TEXT, PEN }
    private class Step(val marks: List<IntRange>, val strokes: List<ShotStroke>, val kinds: Map<IntRange, Int>, val crop: ShotRect?)

    var state by mutableStateOf(State.LOADING)
        private set
    var bitmap by mutableStateOf<Bitmap?>(null)
        private set

    /** The row the window begins at in a long picture. */
    var startY = 0
        private set
    var units: List<ShotUnit> = emptyList()
        private set
    val marks = mutableStateListOf<IntRange>()

    /** What each highlight is: a quote, or something to look up later. One that is not named here is a quote. */
    val kinds = mutableStateMapOf<IntRange, Int>()

    /** The marker in hand. */
    var kind by mutableIntStateOf(ShotMark.QUOTE)
    val strokes = mutableStateListOf<ShotStroke>()

    /** The part of the picture that is kept, in its pixels; null is all of it. */
    var crop by mutableStateOf<ShotRect?>(null)
        private set
    var note by mutableStateOf("")
    val tags = mutableStateListOf<String>()

    /** The tag list of the settings; empty where there is none. */
    var tagList by mutableStateOf<List<ShotTag>>(emptyList())
        private set

    // The window that shares: whether the picture is also filed, where, and whether under its `000_…` name.
    var save by mutableStateOf(false)
        private set
    var saveDirectory by mutableStateOf("")
    var plainName by mutableStateOf(false)
        private set

    /** Without “Save” there is no name to choose. */
    fun saving(on: Boolean) {
        save = on
        if (!on) plainName = false
    }

    /** The `000_…` name is a name of the saved picture: asking for it asks for the saving too. */
    fun naming(plain: Boolean) {
        plainName = plain
        if (plain) save = true
    }
    var busy by mutableStateOf(false)
    var tool by mutableStateOf(Tool.TEXT)
        private set
    private var chosen = false
    private val history = ArrayList<Step>()
    var canUndo by mutableStateOf(false)
        private set
    var path = ""
        private set

    /** True once this picture has been handed on; it must not be filed twice. */
    var handedOn = false

    private fun loadTags(options: ShotOptions) {
        if (saveDirectory.isEmpty()) saveDirectory = options.shareDirectory
        if (options.tagsFile.isEmpty()) return
        viewModelScope.launch {
            tagList = withContext(Dispatchers.IO) { runCatching { ShotTagList.parse(File(options.tagsFile).readText()) }.getOrDefault(emptyList()) }
        }
    }

    fun load(app: Context, path: String, options: ShotOptions) {
        if (this.path == path) return
        this.path = path
        loadTags(options)
        viewModelScope.launch {
            val file = File(path)
            val picture = withContext(Dispatchers.IO) {
                val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(path, size)
                // A long scrollshot would take the whole app down with it.
                if (ShotEnricher.tooLarge(size.outWidth, size.outHeight)) null
                else BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inPreferredConfig = Bitmap.Config.ARGB_8888 })
            }
            if (picture == null) {
                state = State.NO_PICTURE
                return@launch
            }
            val named = ShotFileName.parse(file.name)
            val context = withContext(Dispatchers.IO) { ShotEnricher.contextOf(app, named, named?.at ?: file.lastModified(), picture.width, picture.height) }
            units = withContext(Dispatchers.Default) {
                withContext(Dispatchers.Main) { bitmap = picture }
                read(app, context, picture, options)
            }
            state = if (units.isEmpty()) State.NO_TEXT else State.READY
            // Text comes first wherever there is any (白い熊, 2026-12-27); a tool chosen meanwhile stays.
            if (units.isEmpty() && !chosen) tool = Tool.PEN
        }
    }

    /** The whole page of a browser: its words came with it, and nothing is read out of the picture. */
    fun loadPage(work: ShotPageWork) {
        if (path == work.id) return
        path = work.id
        startY = work.viewTop
        loadTags(work.options)
        viewModelScope.launch {
            val picture = withContext(Dispatchers.IO) {
                val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(work.file.path, size)
                // Half the memory for a very long one; the saved picture is made from the file, not from this.
                val config = if (ShotEnricher.tooLarge(size.outWidth, size.outHeight)) Bitmap.Config.RGB_565 else Bitmap.Config.ARGB_8888
                try {
                    BitmapFactory.decodeFile(work.file.path, BitmapFactory.Options().apply { inPreferredConfig = config })
                } catch (_: OutOfMemoryError) {
                    null
                }
            }
            if (picture == null) {
                state = State.NO_PICTURE
                return@launch
            }
            bitmap = picture
            units = withContext(Dispatchers.IO) { runCatching { ShotWords.units(ShotWords.parse(work.words.readText())) }.getOrDefault(emptyList()) }
            state = if (units.isEmpty()) State.NO_TEXT else State.READY
            if (units.isEmpty() && !chosen) tool = Tool.PEN
        }
    }

    /** The untouched pixels under a highlight. */
    fun read(r: ShotRect): IntArray = IntArray(r.width * r.height).also { bitmap?.getPixels(it, 0, r.width, r.left, r.top, r.width, r.height) }

    /** For the rendered previews, which run no coroutine. */
    internal fun show(
        picture: Bitmap, words: List<ShotUnit>, marked: List<IntRange>, drawn: List<ShotStroke> = emptyList(), with: Tool = Tool.TEXT, from: Int = 0,
        cut: ShotRect? = null, list: List<ShotTag> = emptyList(), lookups: List<IntRange> = emptyList(),
    ) {
        crop = cut
        tagList = list
        lookups.forEach { kinds[it] = ShotMark.LOOKUP }
        startY = from
        bitmap = picture
        units = words
        marks.addAll(marked)
        strokes.addAll(drawn)
        tool = with
        canUndo = marked.isNotEmpty() || drawn.isNotEmpty()
        state = if (words.isEmpty()) State.NO_TEXT else State.READY
    }

    private suspend fun read(app: Context, context: ShotContext?, picture: Bitmap, options: ShotOptions): List<ShotUnit> {
        val width = picture.width
        val height = picture.height
        val pixels by lazy { IntArray(width * height).also { picture.getPixels(it, 0, width, 0, 0, width, height) } }
        if (context != null && context.fits(width, height)) {
            var words = ShotWords.parse(context.words)
            val gray = ShotGray.of(pixels, width, height)
            // Only a scanned book needs it: there the text layer lies beside the print.
            if (context.kind == ShotContext.BOOK && ShotSnap.misses(words, gray)) words = ShotSnap.snap(words, gray)
            if (words.isNotEmpty()) return ShotWords.units(words, context.kind == ShotContext.BOOK)
        }
        if (!options.ocr) return emptyList()
        return try {
            ShotWords.units(ShotOcr.words(app, pixels, width, height))
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun remember() {
        history += Step(marks.toList(), strokes.toList(), kinds.toMap(), crop)
        canUndo = true
    }

    private fun become(next: List<IntRange>) {
        if (next == marks.toList()) return
        remember()
        // A highlight that is new, or grew out of others, is of the marker in hand.
        val before = marks.toSet()
        marks.clear()
        marks.addAll(next)
        kinds.keys.retainAll(next.toSet())
        next.filter { it !in before }.forEach { kinds[it] = kind }
    }

    fun kindOf(mark: IntRange) = kinds[mark] ?: ShotMark.QUOTE

    /** A corner of the kept part is taken hold of: what it was can be had back. */
    fun beginCrop() = remember()

    /** The kept part while a corner is being moved; all of the picture is no cut at all. */
    fun cropTo(rect: ShotRect?) {
        crop = rect
    }

    fun toggleTag(name: String) {
        if (!tags.remove(name)) tags += name
    }

    /** A finger drawn over the words [first] to [last]. */
    fun draw(first: Int, last: Int) = become(ShotMarks.draw(marks.toList(), first, last))

    /** An end of [mark] was pulled, so that it covers [range]. */
    fun pull(mark: IntRange, range: IntRange) = become(ShotMarks.place(marks.toList(), range, instead = mark))

    /** A tap: the sentence, or — on a highlight — that highlight goes. */
    fun tap(unit: Int) {
        val hit = marks.firstOrNull { unit in it }
        if (hit == null) become(ShotMarks.place(marks.toList(), ShotWords.sentenceAt(units, unit)))
        else {
            remember()
            marks.remove(hit)
            kinds.remove(hit)
        }
    }

    fun undo() {
        val last = history.removeLastOrNull() ?: return
        marks.clear()
        marks.addAll(last.marks)
        kinds.clear()
        kinds.putAll(last.kinds)
        strokes.clear()
        strokes.addAll(last.strokes)
        crop = last.crop
        canUndo = history.isNotEmpty()
    }

    fun choose(next: Tool) {
        chosen = true
        tool = next
    }

    /** A line of the pen. */
    fun line(stroke: ShotStroke) {
        remember()
        strokes += stroke
    }

    /** Nothing was marked, drawn, cut, noted or tagged. */
    val isBlank get() = marks.isEmpty() && strokes.isEmpty() && crop == null && note.isBlank() && tags.isEmpty()

    fun result() = ShotDrawing(
        marks.sortedBy { it.first }.map { ShotMark.of(units, it, kindOf(it)) }, strokes.toList(), units,
        crop = crop, note = note.trim(), tags = tags.toList(),
    )
}

/**
 * 「印す」 — the screenshot just taken: text is marked with a marker, and a pen draws freely.
 *
 * However it is left, the picture is kept: Save files it with what was marked and drawn, “To PC” hands
 * it to the sending task that way, and anything else files it without. A whole page ([ShotPageWork]) is filed
 * already when it comes here: Save puts the drawing into it, anything else leaves it as it is.
 */
class ShotHighlightActivity : ComponentActivity() {
    private val model: ShotHighlightModel by viewModels()
    private lateinit var options: ShotOptions
    private var page: ShotPageWork? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        page = ShotPageWork.get(intent.getStringExtra(EXTRA_PAGE))
        val path = page?.id ?: intent.getStringExtra(EXTRA_PATH)
        val settings = page?.options ?: intent.getStringExtra(EXTRA_OPTIONS)?.let { runCatching { Json.decodeFromString(ShotOptions.serializer(), it) }.getOrNull() }
        if (path == null || settings == null) {
            finish()
            return
        }
        options = settings
        val work = page
        if (work != null) {
            model.loadPage(work)
        } else {
            ShotStore.claim(path)
            model.load(applicationContext, path, options)
        }
        setContent {
            val prefs by ThemeStore.state.collectAsState()
            RuleDeckTheme(prefs) {
                ShotHighlightScreen(
                    model = model,
                    options = options,
                    page = page != null,
                    onSave = { handOn(model.result()); finish() },
                    onSend = { handOn(model.result(), send = true); finish() },
                    onShare = ::shareWith,
                    onCancel = { finish() },
                )
            }
        }
    }

    private fun handOn(drawing: ShotDrawing, send: Boolean = false) {
        if (model.handedOn || model.path.isEmpty()) return
        model.handedOn = true
        page?.let { return mark(applicationContext, it, drawing) }
        if (send) send(applicationContext, model.path, drawing, options) else file(applicationContext, model.path, drawing, options)
    }

    /**
     * The picture goes to [target]. The window stays until the copy is made: an activity that has closed
     * may not start another one.
     */
    private fun shareWith(target: ComponentName) {
        if (model.handedOn || model.busy || model.path.isEmpty()) return
        model.busy = true
        val app = applicationContext
        val drawing = model.result()
        val path = model.path
        lifecycleScope.launch {
            val fault = try {
                val shared = ShotEnricher.share(app, File(path), drawing, options, model.save, model.saveDirectory, model.plainName)
                model.handedOn = true
                ShotStore.release(path)
                val uri = FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", shared.copy)
                startActivity(
                    Intent(Intent.ACTION_SEND).setComponent(target).setType("image/jpeg").putExtra(Intent.EXTRA_STREAM, uri)
                        .apply { clipData = ClipData.newRawUri(null, uri) }
                        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK),
                )
                getSharedPreferences(SHARE_PREFS, MODE_PRIVATE).edit().putString(LAST_TARGET, target.flattenToString()).apply()
                shared.filed?.let { if (options.flash) shotFlash(app, tr("Filed: %s", "${it.file.parentFile?.name} / ${it.file.name}")) }
                null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                tr("The screenshot was not shared: %s", e.message ?: e.javaClass.simpleName)
            }
            model.busy = false
            if (fault != null) shotFlash(app, fault) else finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Cancel, Back, or swiped away: a reference screenshot all the same, only without a drawing.
        if (isFinishing && ::options.isInitialized) handOn(ShotDrawing())
    }

    companion object {
        private const val EXTRA_PATH = "shiroikuma.jiyusagyoban.extra.SHOT_PATH"
        private const val EXTRA_PAGE = "shiroikuma.jiyusagyoban.extra.SHOT_PAGE"
        private const val EXTRA_OPTIONS = "shiroikuma.jiyusagyoban.extra.SHOT_OPTIONS"
        internal const val SHARE_PREFS = "shot-share"
        internal const val LAST_TARGET = "last"

        fun open(context: Context, path: String, options: ShotOptions) {
            context.startActivity(
                Intent(context, ShotHighlightActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                    .putExtra(EXTRA_PATH, path)
                    .putExtra(EXTRA_OPTIONS, Json.encodeToString(ShotOptions.serializer(), options)),
            )
        }

        fun openPage(context: Context, work: ShotPageWork) {
            context.startActivity(
                Intent(context, ShotHighlightActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                    .putExtra(EXTRA_PAGE, work.id),
            )
        }

        /** Draws into the page, which is filed or just about to be. */
        private fun mark(app: Context, work: ShotPageWork, drawing: ShotDrawing) {
            ShotStore.scope.launch {
                val message = try {
                    val target = work.filed.await()
                    val now = if (drawing.isUntouched) target else ShotEnricher.markPage(app, target, work.file, drawing, work.context, work.options)
                    if (work.options.flash) tr("Filed: %s", "${now.parentFile?.name} / ${now.name}") else null
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    tr("The highlights could not be saved: %s", e.message ?: e.javaClass.simpleName)
                } finally {
                    work.close()
                }
                if (message != null) withContext(Dispatchers.Main) { shotFlash(app, message) }
            }
        }

        /** Draws into the screenshot itself and runs the sending task, which gives it its `000_` name. */
        private fun send(app: Context, path: String, drawing: ShotDrawing, options: ShotOptions) {
            ShotStore.scope.launch {
                val message = try {
                    if (!drawing.isEmpty || drawing.crop != null) ShotEnricher.redraw(File(path), drawing, options)
                    val db = RuleDeckApp_NoHilt.db
                    val task = withContext(Dispatchers.IO) { resolveTaskByName(db, options.sendTask, null) }
                        ?: error("no task \"${options.sendTask}\"")
                    executeAndLogTask(app, db, task, source = "Highlight", initialVariables = mapOf("shot_path" to path))
                        // Not started at all, for instance because another one is still being sent.
                        .skippedReason?.let { tr("The screenshot was not sent: %s", it) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    tr("The screenshot was not sent: %s", e.message ?: e.javaClass.simpleName)
                } finally {
                    ShotStore.release(path)
                }
                if (message != null) withContext(Dispatchers.Main) { shotFlash(app, message) }
            }
        }

        private fun file(app: Context, path: String, drawing: ShotDrawing, options: ShotOptions) {
            ShotStore.scope.launch {
                val message = try {
                    val filed = ShotEnricher.file(app, File(path), drawing, options)
                    if (options.flash) tr("Filed: %s", filed.info.category?.let { "$it / ${filed.file.name}" } ?: filed.file.name) else null
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    tr("The screenshot was not filed: %s", e.message ?: e.javaClass.simpleName)
                } finally {
                    ShotStore.release(path)
                }
                if (message != null) withContext(Dispatchers.Main) { shotFlash(app, message) }
            }
        }
    }
}

/** A word about a screenshot, at the lower edge. On the main thread. */
internal fun shotFlash(app: Context, text: String) {
    val prefs = ThemeStore.state.value
    FlashOverlay.show(
        context = app, text = text,
        backgroundColor = prefs.flashBackground, textColor = prefs.flashText, borderColor = prefs.flashBorder,
        borderWidthDp = prefs.flashBorderWidthDp, cornerRadiusDp = prefs.flashCornerRadiusDp,
        textSizeSp = prefs.flashTextSizeSp, fontWeight = prefs.flashFontWeight,
        gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL, xDp = 0, yDp = 64, longDuration = false,
    )
}
