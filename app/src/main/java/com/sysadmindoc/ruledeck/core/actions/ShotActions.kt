package com.sysadmindoc.ruledeck.core.actions

import android.graphics.Color
import com.opentasker.core.accessibility.ShiroiKumaAccessibilityService
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.core.engine.executeAndLogTask
import com.sysadmindoc.ruledeck.core.engine.resolveTaskByName
import com.sysadmindoc.ruledeck.core.shot.ShotDrawing
import com.sysadmindoc.ruledeck.core.shot.ShotEnricher
import com.sysadmindoc.ruledeck.core.shot.ShotFileName
import com.sysadmindoc.ruledeck.core.shot.ShotFiled
import com.sysadmindoc.ruledeck.core.shot.ShotMarker
import com.sysadmindoc.ruledeck.core.shot.ShotContext
import com.sysadmindoc.ruledeck.core.shot.ShotPage
import com.sysadmindoc.ruledeck.core.shot.ShotPageWork
import com.sysadmindoc.ruledeck.core.shot.ShotOptions
import com.sysadmindoc.ruledeck.core.shot.ShotPen
import com.sysadmindoc.ruledeck.core.shot.ShotRules
import com.sysadmindoc.ruledeck.core.shot.ShotStore
import com.sysadmindoc.ruledeck.core.shot.shotAppListed
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.core.engine.RunTrace
import com.sysadmindoc.ruledeck.scenes.ShotPills
import com.sysadmindoc.ruledeck.ui.shot.ShotHighlightActivity
import com.sysadmindoc.ruledeck.ui.shot.shotFlash
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File

/**
 * `Remember what is on screen` — the first step before a screenshot. The app in front is asked for its
 * page, article or place in a book and for the words on the screen (`screen_state`).
 *
 * The action does not wait for the answer: the picture is taken by the next step, while the screen is
 * still the same, and the answer is matched to it by app and time when the picture is filed.
 */
class ScreenContextAction : Action {
    override val id = "screen.context"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        if (!ShiroiKumaAccessibilityService.isConnected) {
            return ActionResult.Failure("the accessibility service is not running — it knows which app is in front")
        }
        val front = ShiroiKumaAccessibilityService.recentApps.firstOrNull()
            ?: return ActionResult.Failure("no app in front is known yet")
        val at = System.currentTimeMillis()
        val app = ctx.app
        // The bar of the last filing must not be in the picture that follows.
        com.sysadmindoc.ruledeck.scenes.ShotNotice.hide()
        ShotStore.scope.launch(Dispatchers.IO) {
            runCatching { ShotStore.save(app, ShotStore.ask(app, front, at)) }
        }
        ctx.logger("Asked $front what it shows")
        return ActionResult.Success
    }
}

internal fun shotOptions(args: Map<String, String>, density: Float = 1f) = ShotOptions(
    directory = args["directory"].orEmpty().trim().trimEnd('/'),
    rules = args["rules"].orEmpty(),
    quality = args["quality"]?.trim()?.toIntOrNull() ?: 80,
    skip = args["skip"].orEmpty(),
    originals = args["originals"].orEmpty().trim().trimEnd('/').let { if (it.equals(ShotOptions.DELETE, ignoreCase = true)) ShotOptions.DELETE else it },
    ocr = args["ocr"]?.trim()?.lowercase() !in OFF,
    colour = colourOf(args["colour"]) ?: ShotMarker.DEFAULT_COLOUR,
    // The bar says where a picture went; the flash is for when there is no bar.
    flash = args["show"]?.trim()?.lowercase() in setOf("true", "1", "yes", "on") && noticeSecondsOf(args) <= 0f,
    penColour = colourOf(args["pen_colour"]) ?: ShotPen.DEFAULT_COLOUR,
    penWidth = penWidthOf(args["pen_width"]) * density,
    sendTask = args["send_task"].orEmpty().trim(),
    tagRules = args["tag_rules"].orEmpty(),
    tagsFile = args["tags_file"].orEmpty().trim(),
    quotesFile = args["quotes_file"].orEmpty().trim(),
    lookupColour = colourOf(args["lookup_colour"]) ?: ShotMarker.LOOKUP_COLOUR,
    share = args["mode"]?.trim()?.lowercase() == "share",
    shareDirectory = args["share_directory"].orEmpty().trim().trimEnd('/').ifEmpty { "/sdcard/tmp" },
    keepPrefix = args["keep_prefix"].orEmpty().trim().ifEmpty { "000_" },
    noticeSeconds = noticeSecondsOf(args),
)

/** How long the bar after a filing stays; a setting that was not loaded is the default, 0 is no bar. */
internal fun noticeSecondsOf(args: Map<String, String>): Float =
    (args["notice_seconds"]?.trim()?.replace(',', '.')?.toFloatOrNull() ?: 6f).coerceIn(0f, 120f)

private fun colourOf(text: String?): Int? =
    text?.trim()?.ifEmpty { null }?.let { runCatching { Color.parseColor(it) }.getOrNull() }

/** In dp; what is not a number, or a setting that was not loaded, is the default. */
internal fun penWidthOf(text: String?): Float =
    text?.trim()?.replace(',', '.')?.toFloatOrNull()?.takeIf { it > 0 }?.coerceIn(1f, 40f) ?: ShotPen.DEFAULT_WIDTH

private val OFF = setOf("false", "0", "no", "off")

/**
 * `File screenshots` — put link, title, text and highlights into a screenshot, make it small, and move
 * it into the directory of its category. `path` is one picture, or a directory whose screenshots
 * (`names`) are filed one after the other.
 */
class ImageEnrichAction : Action {
    override val id = "image.enrich"
    override val category = ActionCategory.FILE

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val prefix = args["prefix"]?.trim()?.ifEmpty { null } ?: "shot"
        val path = args["path"]?.trim().orEmpty()
        if (path.isEmpty()) return ActionResult.Failure("missing path")
        val options = shotOptions(args)
        options.fault()?.let { return ActionResult.Failure(it) }
        ShotRules.parse(options.rules).second.takeIf { it.isNotEmpty() && options.rules.isNotBlank() }?.let {
            return ActionResult.Failure("these rules cannot be read: ${it.joinToString(" / ")}")
        }
        ShotRules.parse(options.tagRules).second.takeIf { it.isNotEmpty() && options.tagRules.isNotBlank() }?.let {
            return ActionResult.Failure("these tag rules cannot be read: ${it.joinToString(" / ")}")
        }
        val source = File(path)
        val age = (args["min_age"]?.trim()?.toLongOrNull() ?: 0L).coerceIn(0, 3600) * 1000
        val names = args["names"].orEmpty().split(' ', ',').map { it.trim() }.filter { it.isNotEmpty() }
        val all = when {
            source.isDirectory -> source.listFiles().orEmpty()
                .filter { f -> f.isFile && !f.name.startsWith(".") && f.extension.lowercase() in PICTURES && names.any { f.name.startsWith(it.removeSuffix("*")) } }
                .sortedBy { it.name }
            source.isFile -> listOf(source)
            else -> return ActionResult.Failure("no such picture: $path")
        }
        val now = System.currentTimeMillis()
        // What an earlier pass is still at is waited for; what could not be filed was said once, and is
        // left alone for a while instead of being tried again with every screenshot (白い熊, 2026-12-27).
        val (busy, free) = all.filter { !ShotStore.isClaimed(it.path) && (source.isFile || !ShotStore.failedLately(it)) }
            .partition { ShotStore.isInWork(it.path) }
        // With `hold_pills` a picture is filed as soon as the buttons beside its thumbnail are gone untouched,
        // not a fixed time after it was taken (白い熊, 2027-01-02: the bar “appears too late”).
        val holding = args["hold_pills"]?.trim()?.lowercase() in setOf("true", "1", "yes", "on")
        val pills = holding && ShotPills.showing
        val (young, ready) = free.partition { now - it.lastModified() < age || (holding && (pills || ShotStore.isHeld(it.path))) }
        ready.forEach { ShotStore.beginWork(it.path) }

        val app = ctx.app
        val filed = ArrayList<ShotFiled>()
        val failed = ArrayList<String>()
        // On its own scope: a step has a minute, and a long scrollshot being read may need more. What is
        // not done by then goes on, and the next pass counts it.
        val work = ShotStore.scope.async {
            for (file in ready) {
                if (!file.isFile || ShotStore.isClaimed(file.path)) {
                    ShotStore.endWork(file.path)
                    continue
                }
                try {
                    val done = ShotEnricher.file(app, file, ShotDrawing(), options)
                    synchronized(filed) { filed += done }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Throwable) {
                    ShotStore.noteFailed(file)
                    synchronized(filed) { failed += "${file.name}: ${e.message ?: e.javaClass.simpleName}" }
                } finally {
                    ShotStore.endWork(file.path)
                }
            }
        }
        val began = android.os.SystemClock.elapsedRealtime()
        val finished = withTimeoutOrNull(STEP_MS) { work.await(); true } ?: false
        // The task now says what could not be filed. Said into a running scrollshot, the message lies over
        // its next frame and ends it (2026-12-27, 21:59:05).
        while (synchronized(filed) { failed.isNotEmpty() } && android.os.SystemClock.elapsedRealtime() - began < STEP_MS && ShotPills.screenshotRunning()) {
            kotlinx.coroutines.delay(500)
        }
        val done = synchronized(filed) { filed.toList() }
        val bad = synchronized(filed) { failed.toList() }
        ctx.variables.set("${prefix}_count", done.size.toString())
        ctx.variables.set("${prefix}_waiting", (young.size + busy.size + if (finished) 0 else ready.size - done.size - bad.size).toString())
        ctx.variables.set("${prefix}_failed", bad.size.toString())
        ctx.variables.set("${prefix}_error", bad.joinToString("\n"))
        done.lastOrNull()?.let { last ->
            ctx.variables.set("${prefix}_path", last.file.path)
            ctx.variables.set("${prefix}_category", last.info.category.orEmpty())
            ctx.variables.set("${prefix}_link", last.info.link.orEmpty(), sensitive = true)
        }
        ctx.logger("Filed ${done.size} screenshot(s), ${bad.size} failed, ${young.size} too young")
        if (source.isFile && bad.isNotEmpty()) return ActionResult.Failure(bad.first())
        return ActionResult.Success
    }

    private companion object {
        val PICTURES = setOf("jpg", "jpeg", "png")
        const val STEP_MS = 50_000L
    }
}

/**
 * `Buttons beside the screenshot` — “Highlight” and “To PC” to the right of the system's thumbnail. The step
 * ends when they are there, or when it is clear that they will not come; a tap runs the task named for it.
 */
class ShotPillsAction : Action {
    override val id = "shot.pills"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        if (!ShiroiKumaAccessibilityService.isConnected) {
            return ActionResult.Failure("the accessibility service is not running — it knows where the thumbnail is")
        }
        val prefix = args["prefix"]?.trim()?.ifEmpty { null } ?: "pills"
        val path = args["path"]?.trim().orEmpty()
        val packageName = args["package"]?.trim().orEmpty()
        if (packageName.isEmpty()) return ActionResult.Failure("name the app that shows the thumbnail")
        val app = ctx.app
        fun pill(task: String?, word: String, icon: Int, colour: String?, default: Int, outlined: Boolean = false): ShotPills.Pill? {
            val name = task?.trim()?.ifEmpty { null } ?: return null
            return ShotPills.Pill(word, icon, colourOf(colour) ?: default, outlined) {
                // Its task takes the picture in a moment: the filing must not be quicker.
                ShotStore.hold(path)
                ShotStore.scope.launch {
                    val db = RuleDeckApp_NoHilt.db
                    val found = withContext(Dispatchers.IO) { resolveTaskByName(db, name, null) } ?: return@launch
                    executeAndLogTask(app, db, found, source = "Screenshot buttons", initialVariables = mapOf("shot_path" to path))
                }
            }
        }
        // Whether the app in the picture is one of `mark_apps`; its name ends the file's name.
        val pictured = ShotFileName.parse(File(path).name)?.app
        val marking = args["mark_apps"].orEmpty().ifBlank { "*" }.let { it.trim() == "*" || shotAppListed(it, pictured) }
        val shown = ShotFileName.parse(File(path).name)?.let { n -> withContext(Dispatchers.IO) { ShotStore.find(app, n.app, n.at, wholeScreen = true) } }
        // Not on the browser's own pages and in private tabs. Without an answer yet it is offered all the same.
        val paging = shotAppListed(args["page_apps"].orEmpty(), pictured.orEmpty()) &&
            (shown == null || shown.kind == ShotContext.PAGE && !shown.private)
        val page = if (paging) pill(args["page_task"], tr("Whole page"), R.drawable.ic_shot_page, args["page_colour"], PAGE_COLOUR, outlined = true) else null
        // “Highlight” and “To PC” keep the places they have always had; what came later stands below them.
        val middle = listOfNotNull(
            if (marking) pill(args["mark_task"], tr("Highlight"), R.drawable.ic_shot_marker, args["mark_colour"], MARK_GROUND) else null,
            pill(args["send_task"], tr("To PC"), R.drawable.ic_shot_to_pc, args["send_colour"], SEND_GROUND),
        )
        val below = listOfNotNull(
            pill(args["share_task"], tr("Share"), R.drawable.ic_shot_share, args["share_colour"], SHARE_GROUND),
            pill(args["keep_task"], args["keep_label"].orEmpty().trim().ifEmpty { tr("Keep") }, R.drawable.ic_shot_keep, args["keep_colour"], KEEP_GROUND),
        )
        val pills = listOfNotNull(page) + middle + below
        fun words(key: String, default: String) = args[key].orEmpty().ifBlank { default }.split(',').map { it.trim() }.filter { it.isNotEmpty() }
        val outcome = if (pills.isEmpty()) ShotPills.Outcome(false, "no task is named for either button", 0) else ShotPills.offer(
            ShotPills.Offer(
                packageName = packageName,
                scrollshot = words("scrollshot", "Scrollshot,スクロールショット"),
                share = words("share", "Share,共有"),
                pills = pills,
                above = if (page != null && pills.size > 1) 1 else 0,
                below = if (middle.isEmpty()) 0 else below.size,
                gapPx = args["gap"]?.trim()?.toFloatOrNull()?.toInt() ?: 24,
                shiftPx = args["shift"]?.trim()?.toFloatOrNull()?.toInt() ?: 0,
                stayMs = ((args["timeout"]?.trim()?.toFloatOrNull() ?: 5f).coerceIn(1f, 60f) * 1000).toLong(),
            ),
        )
        ctx.variables.set("${prefix}_shown", outcome.shown.toString())
        ctx.variables.set("${prefix}_why", outcome.why)
        ctx.variables.set("${prefix}_ms", outcome.afterMs.toString())
        ctx.logger(if (outcome.shown) "Buttons shown after ${outcome.afterMs} ms" else "No buttons after ${outcome.afterMs} ms: ${outcome.why}")
        return ActionResult.Success
    }

    internal companion object {
        /** Filled, against the rule for buttons elsewhere, so that one is never taken for the other (白い熊, 2026-12-27). */
        const val MARK_GROUND = 0xFFFFFF00.toInt()
        const val SEND_GROUND = 0xFF0050FF.toInt()
        const val SHARE_GROUND = 0xFF0050FF.toInt()

        /** White: nothing is done to the picture (白い熊, 2026-12-29). */
        const val KEEP_GROUND = 0xFFFFFFFF.toInt()

        /** An outlined pill like every other; so it is not taken for one of the two filled ones. */
        const val PAGE_COLOUR = 0xFFFFFF00.toInt()
    }
}

/**
 * `Highlight in a screenshot` — the window in which text is marked and the pen draws. It files the picture itself
 * when it closes, with the same settings as [ImageEnrichAction].
 */
class ShotHighlightAction : Action {
    override val id = "shot.highlight"
    override val category = ActionCategory.FILE

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val path = args["path"]?.trim().orEmpty()
        if (!File(path).isFile) return ActionResult.Failure("no such picture: $path")
        val options = shotOptions(args, ctx.app.resources.displayMetrics.density)
        options.fault()?.let { return ActionResult.Failure(it) }
        ShotStore.claim(path)
        runCatching { ShotHighlightActivity.open(ctx.app, path, options) }.onFailure {
            ShotStore.release(path)
            return ActionResult.Failure("the window could not be opened: ${it.message}")
        }
        ctx.logger("Opened the highlight window for $path")
        return ActionResult.Success
    }
}

/**
 * `Whole page of a screenshot` — the browser draws the page the screenshot shows from top to end, and that
 * picture is filed in the screenshot's place. It goes on after the step has ended; when it cannot be done, the
 * screenshot itself is filed. While the page is being filed a button “Highlight” is offered, which opens it in
 * the window; the picture is filed whether it is tapped or not (白い熊, 2026-12-27).
 */
class ShotPageAction : Action {
    override val id = "shot.page"
    override val category = ActionCategory.FILE

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val source = File(args["path"]?.trim().orEmpty())
        if (!source.isFile) return ActionResult.Failure("no such picture: ${source.path}")
        val named = ShotFileName.parse(source.name)
        val browser = named?.app ?: return ActionResult.Failure("the name does not say which app the picture shows: ${source.name}")
        val options = shotOptions(args, ctx.app.resources.displayMetrics.density)
        options.fault()?.let { return ActionResult.Failure(it) }
        val app = ctx.app
        val stayMs = ((args["timeout"]?.trim()?.toFloatOrNull() ?: 5f).coerceIn(0f, 60f) * 1000).toLong()
        val colour = colourOf(args["mark_colour"]) ?: ShotPillsAction.MARK_GROUND
        val gap = args["gap"]?.trim()?.toFloatOrNull()?.toInt() ?: 24
        val shift = args["shift"]?.trim()?.toFloatOrNull()?.toInt() ?: 0
        ShotStore.claim(source.path)
        ShotStore.scope.launch(Dispatchers.IO) {
            val directory = ShotPageWork.room(app, named.at.toString())
            var work: ShotPageWork? = null
            var inWindow = false
            var offered = false
            val message = try {
                withContext(Dispatchers.Main) { shotFlash(app, tr("Saving the whole page…")) }
                val words = File(directory, "words.json")
                val files = ArrayList<File>()
                val began = android.os.SystemClock.elapsedRealtime()
                val parts = ShotPage.all { index, from ->
                    val file = File(directory, "$index/${source.nameWithoutExtension}.jpg").apply { parentFile?.mkdirs() }
                    files += file
                    ShotPage.fetch(app, browser, file, from, words.takeIf { index == 0 }).also {
                        RunTrace.line("whole page: part ${index + 1}, ${it.width} × ${it.height}, next ${it.next}, ${file.length()} bytes, ${it.note}")
                    }
                }
                val first = parts.first()
                val context = (ShotStore.find(app, browser, named.at, wholeScreen = true) ?: ShotContext(named.at, browser, ShotStore.labelOf(app, browser)))
                    .copy(kind = ShotContext.PAGE, url = first.url, title = first.title, words = "", blocks = "")
                val drawn = android.os.SystemClock.elapsedRealtime()
                // The filing takes longer than the drawing: whoever wants to highlight need not wait for it.
                val filing = ShotStore.scope.async { ShotEnricher.filePages(app, source, files, context, options) }
                if (parts.size == 1 && stayMs > 0) {
                    val made = ShotPageWork(files[0], words, context, options, first.viewTop, ShotStore.scope.async { filing.await().first().file })
                    ShotPageWork.put(made)
                    work = made
                    val tapped = ShotPills.offerMark(tr("Highlight"), R.drawable.ic_shot_marker, colour, gap, shift, stayMs)
                    offered = tapped != null
                    inWindow = tapped == true
                    if (inWindow) ShotHighlightActivity.openPage(app, made)
                }
                val filed = filing.await()
                RunTrace.line("whole page: ${parts.size} part(s), drawn in ${drawn - began} ms, filed in ${android.os.SystemClock.elapsedRealtime() - drawn} ms")
                val where = filed.first().let { f -> f.info.category?.let { "$it / ${f.file.name}" } ?: f.file.name }
                when {
                    parts.last().next > 0 -> tr("The page is very long: only its first %s parts were filed, from %s", filed.size.toString(), where)
                    // The button has said that the page is there.
                    !options.flash || offered -> null
                    filed.size > 1 -> tr("Filed in %s parts, from %s", filed.size.toString(), where)
                    else -> tr("Filed: %s", where)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                RunTrace.line("whole page: failed, $e")
                // The screenshot itself is still there, and is filed as if the button had not been tapped.
                if (source.isFile) runCatching { ShotEnricher.file(app, source, ShotDrawing(), options) }
                tr("The whole page could not be saved: %s", e.message ?: e.javaClass.simpleName)
            } finally {
                // The window still needs the page, and closes the work itself.
                if (!inWindow) work?.close() ?: directory.deleteRecursively()
                ShotStore.release(source.path)
            }
            if (message != null) withContext(Dispatchers.Main) { shotFlash(app, message) }
        }
        ctx.logger("Asked $browser for the whole page")
        return ActionResult.Success
    }
}
