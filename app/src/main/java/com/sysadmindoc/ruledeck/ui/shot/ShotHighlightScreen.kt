package com.sysadmindoc.ruledeck.ui.shot

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.shot.ShotMarker
import com.sysadmindoc.ruledeck.core.shot.ShotMarks
import com.sysadmindoc.ruledeck.core.shot.ShotOptions
import com.sysadmindoc.ruledeck.core.shot.ShotPen
import com.sysadmindoc.ruledeck.core.shot.ShotRect
import com.sysadmindoc.ruledeck.core.shot.ShotStroke
import com.sysadmindoc.ruledeck.core.shot.ShotWords
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.foundation.layout.offset
import android.content.Intent
import com.sysadmindoc.ruledeck.ui.share.Share
import com.sysadmindoc.ruledeck.ui.share.ShareDialog
import com.sysadmindoc.ruledeck.ui.share.ShareTarget
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Sell
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import com.sysadmindoc.ruledeck.core.shot.ShotMark
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.ThemedSwitch
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.components.DirectoryDialog
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import com.sysadmindoc.ruledeck.ui.shot.ShotHighlightModel.State
import com.sysadmindoc.ruledeck.ui.shot.ShotHighlightModel.Tool
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import kotlin.math.max
import kotlin.math.min

@Composable
fun ShotHighlightScreen(
    model: ShotHighlightModel, options: ShotOptions, page: Boolean = false,
    onSave: () -> Unit, onSend: () -> Unit, onShare: (ShareTarget) -> Unit = {}, onCancel: () -> Unit,
) {
    var choosingTags by remember { mutableStateOf(false) }
    var choosingTarget by remember { mutableStateOf(false) }
    var choosingDirectory by remember { mutableStateOf(false) }
    val sharing = options.share && !page
    Column(Modifier.fillMaxSize().background(role(UiRole.SHOT_GROUND)).imePadding()) {
        Hint(model)
        // Without the lines a dark picture would run into what stands above and below it.
        HorizontalDivider(thickness = LINE, color = role(UiRole.SHOT_FRAME))
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth().background(Color.Black)) {
            val view = IntSize(constraints.maxWidth, constraints.maxHeight)
            model.bitmap?.let { Picture(model, it, options, view) }
        }
        PullUpPanel {
            // The tool in hand has the thick frame; so has the marker in hand.
            PillRow {
                Tool.entries.forEach { tool ->
                    val text = tool == Tool.TEXT
                    ShotPill(
                        if (text) tr("Text") else tr("Pen"), iconOf(tool), roleOf(tool),
                        main = tool == model.tool, onClick = { if (tool != model.tool) model.choose(tool) },
                    )
                }
                if (model.tool == Tool.TEXT) {
                    MarkerPill(tr("Quote"), Color(options.colour), model.kind == ShotMark.QUOTE) { model.kind = ShotMark.QUOTE }
                    MarkerPill(tr("Look up"), Color(options.lookupColour), model.kind == ShotMark.LOOKUP) { model.kind = ShotMark.LOOKUP }
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                NoteLine(model.note, { model.note = it }, Modifier.weight(1f))
                if (model.tagList.isNotEmpty()) {
                    ShotPill(
                        if (model.tags.isEmpty()) tr("Tags") else tr("Tags") + " " + model.tags.size, rememberVectorPainter(Icons.Filled.Sell), UiRole.SHOT_TEXT,
                        main = model.tags.isNotEmpty(), onClick = { choosingTags = true },
                    )
                }
            }
            if (sharing) {
                SwitchLine(tr("Save"), model.save, model::saving) {
                    Text(
                        model.saveDirectory, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.StartEllipsis,
                        style = MaterialTheme.typography.bodySmall, color = role(UiRole.SHOT_HINT).copy(alpha = if (model.save) 1f else 0.5f),
                    )
                    ShotPill(tr("Choose directory"), rememberVectorPainter(Icons.Filled.FolderOpen), UiRole.SHOT_SAVE, enabled = model.save, onClick = { choosingDirectory = true })
                }
                SwitchLine(tr("Save name as %s…", options.keepPrefix), model.plainName, model::naming) {}
            }
            HorizontalDivider(Modifier.padding(horizontal = 24.dp, vertical = 10.dp), thickness = 1.dp, color = role(UiRole.SHOT_HANDLE))
            PillRow {
                ShotPill(tr("Cancel"), rememberVectorPainter(Icons.Filled.Close), UiRole.SHOT_CANCEL, enabled = !model.busy, onClick = onCancel)
                ShotPill(tr("Undo"), rememberVectorPainter(Icons.AutoMirrored.Filled.Undo), UiRole.SHOT_UNDO, enabled = model.canUndo && !model.busy, onClick = model::undo)
                if (sharing) {
                    ShotPill(
                        if (model.busy) tr("Preparing…") else tr("Share"), painterResource(R.drawable.ic_shot_share), UiRole.SHOT_SEND,
                        main = true, enabled = model.bitmap != null && !model.busy, onClick = { choosingTarget = true },
                    )
                } else {
                    if (options.sendTask.isNotEmpty() && !page) {
                        ShotPill(tr("To PC"), painterResource(R.drawable.ic_shot_to_pc), UiRole.SHOT_SEND, enabled = model.bitmap != null, onClick = onSend)
                    }
                    ShotPill(tr("Save"), rememberVectorPainter(Icons.Filled.Save), UiRole.SHOT_SAVE, main = true, enabled = !model.isBlank, onClick = onSave)
                }
            }
        }
    }
    if (choosingTags) ShotTagsDialog(model.tagList, model.tags, model::toggleTag) { choosingTags = false }
    if (choosingDirectory) DirectoryDialog(model.saveDirectory, tr("Where the picture is saved"), { model.saveDirectory = it; choosingDirectory = false }) { choosingDirectory = false }
    // The share dialog of the whole app. The picture is only made once the receiver is known, so the pill comes back here.
    if (choosingTarget) Share.activityOf(LocalContext.current)?.let { activity ->
        ShareDialog(activity, remember { Intent(Intent.ACTION_SEND).setType("image/jpeg") }, onDismiss = { choosingTarget = false }, onChoose = onShare)
    }
}

/** A marker to take in hand: a dot of its colour and what it marks. */
@Composable
private fun MarkerPill(word: String, colour: Color, main: Boolean, onClick: () -> Unit) {
    val inside: @Composable RowScope.() -> Unit = {
        Box(Modifier.size(16.dp).background(Color.Black, CircleShape).padding(2.dp).background(colour, CircleShape))
        Spacer(Modifier.width(6.dp))
        Text(word, maxLines = 1)
    }
    val room = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    if (main) Button(onClick, contentPadding = room, content = inside) else OutlinedButton(onClick, contentPadding = room, content = inside)
}

/** One line for 白い熊's own remark on what is highlighted. */
@Composable
private fun NoteLine(value: String, onChange: (String) -> Unit, modifier: Modifier) {
    val frame = role(UiRole.SHOT_HANDLE)
    val ink = role(UiRole.SHOT_HINT)
    BasicTextField(
        value = value, onValueChange = { onChange(it.replace('\n', ' ')) }, singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = ink), cursorBrush = SolidColor(role(UiRole.SHOT_FRAME)),
        modifier = modifier.border(1.25.dp, frame, CircleShape).padding(horizontal = 14.dp, vertical = 9.dp),
        decorationBox = { field ->
            if (value.isEmpty()) Text(tr("Note"), style = MaterialTheme.typography.bodyMedium, color = ink.copy(alpha = 0.5f))
            field()
        },
    )
}

/** A switch with its word, and room for what belongs to it. */
@Composable
private fun SwitchLine(word: String, checked: Boolean, onChange: (Boolean) -> Unit, more: @Composable RowScope.() -> Unit) = Row(
    Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp),
) {
    ThemedSwitch(checked, onChange, compact = true)
    Text(word, style = MaterialTheme.typography.bodyMedium, color = role(UiRole.SHOT_HINT), maxLines = 1)
    more()
}

@Composable
private fun iconOf(tool: Tool): Painter =
    if (tool == Tool.TEXT) painterResource(R.drawable.ic_shot_marker) else rememberVectorPainter(Icons.Filled.Draw)

private fun roleOf(tool: Tool) = if (tool == Tool.TEXT) UiRole.SHOT_TEXT else UiRole.SHOT_PEN

/** What the tool in hand does, with its icon. */
@Composable
private fun Hint(model: ShotHighlightModel) {
    val broken = model.state == State.NO_PICTURE
    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!broken) Icon(iconOf(model.tool), null, Modifier.size(26.dp), tint = role(roleOf(model.tool)))
        Text(
            when {
                broken -> tr("The picture cannot be read.")
                model.tool == Tool.PEN -> tr("Draw with one finger. Two fingers zoom and move the picture.")
                model.state == State.LOADING -> tr("Reading the text… The pen can be used already.")
                model.state == State.READY -> tr("Tap a sentence, or draw a finger over the exact words. Drag the ends of a highlight to change it, tap it to remove it.")
                else -> tr("No text was found in this picture. You can still draw on it with the pen.")
            },
            style = MaterialTheme.typography.bodyMedium,
            color = role(UiRole.SHOT_HINT),
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}

private val LINE = 3.dp
private val CORNER = 22.dp

/**
 * The buttons, on a panel that looks pulled up over the picture: one line along its top that turns down at
 * both ends in a round corner and runs to the edge of the screen (白い熊, 2026-12-27). The viewer of
 * 書類管理 has the same panel with the same measures. The handle is an ornament.
 */
@Composable
private fun PullUpPanel(content: @Composable ColumnScope.() -> Unit) {
    val frame = role(UiRole.SHOT_FRAME)
    Column(
        Modifier.fillMaxWidth().drawBehind {
            val half = LINE.toPx() / 2
            val r = CORNER.toPx()
            val line = Path().apply {
                moveTo(half, size.height)
                lineTo(half, half + r)
                arcTo(Rect(half, half, half + 2 * r, half + 2 * r), 180f, 90f, false)
                lineTo(size.width - half - r, half)
                arcTo(Rect(size.width - half - 2 * r, half, size.width - half, half + 2 * r), 270f, 90f, false)
                lineTo(size.width - half, size.height)
            }
            drawPath(line, frame, style = Stroke(LINE.toPx()))
        }.padding(top = LINE).navigationBarsPadding().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.padding(bottom = 8.dp).size(44.dp, 4.dp).background(role(UiRole.SHOT_HANDLE), CircleShape))
        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PillRow(content: @Composable FlowRowScope.() -> Unit) = FlowRow(
    Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
    content = content,
)

/** A pill of the panel: its icon coloured by what it does, frame and word in the button colours. */
@Composable
private fun ShotPill(word: String, icon: Painter, colour: UiRole, main: Boolean = false, enabled: Boolean = true, onClick: () -> Unit) {
    val inside: @Composable RowScope.() -> Unit = {
        Icon(icon, null, Modifier.size(20.dp), tint = role(colour).copy(alpha = if (enabled) 1f else 0.38f))
        Spacer(Modifier.width(6.dp))
        Text(word, maxLines = 1)
    }
    val room = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    if (main) Button(onClick, enabled = enabled, contentPadding = room, content = inside)
    else OutlinedButton(onClick, enabled = enabled, contentPadding = room, content = inside)
}

/** An end of a highlight: the size it is drawn at, and how near a finger takes hold of it. */
private val KNOB = 9.dp
private val GRIP = 26.dp

/** A corner of the kept part: how long and how thick its angle is drawn, and the least that can be kept. */
private val ARM = 26.dp
private val ANGLE = 4.dp
private val LEAST = 56.dp

private class Swipe(val rect: ShotRect, val image: ImageBitmap)

/**
 * A picture cut into pieces as they come into view. No screen draws one of 12000 rows at once, and the
 * pieces of a whole page do not fit into the memory a second time.
 */
private class Tiles(private val whole: Bitmap) {
    private val rows = if (whole.height <= WHOLE_ROWS) whole.height else TILE_ROWS
    private val cut = object : LinkedHashMap<Int, ImageBitmap>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: Map.Entry<Int, ImageBitmap>) = size > KEPT
    }

    fun between(top: Float, bottom: Float): IntRange =
        (top.toInt() / rows).coerceIn(0, (whole.height - 1) / rows)..(bottom.toInt() / rows).coerceIn(0, (whole.height - 1) / rows)

    fun topOf(i: Int) = i * rows

    operator fun get(i: Int): ImageBitmap = cut.getOrPut(i) {
        val top = topOf(i)
        if (rows == whole.height) whole.asImageBitmap()
        else Bitmap.createBitmap(whole, 0, top, whole.width, min(rows, whole.height - top)).asImageBitmap()
    }

    private companion object {
        const val WHOLE_ROWS = 4096
        const val TILE_ROWS = 1024
        const val KEPT = 10
    }
}

/** How near the right edge a finger takes hold of the bar that moves a long picture. */
private val BAR_REACH = 30.dp
private val BAR_LENGTH = 72.dp

@Composable
private fun Picture(model: ShotHighlightModel, bitmap: Bitmap, options: ShotOptions, view: IntSize) {
    val colour = options.colour
    val tiles = remember(bitmap) { Tiles(bitmap) }
    var zoom by remember(bitmap) { mutableFloatStateOf(1f) }
    var pan by remember(bitmap) { mutableStateOf(Offset(0f, -model.startY * fitOf(view, bitmap))) }
    var drawing by remember(bitmap) { mutableStateOf<IntRange?>(null) }
    // The highlight that the finger is changing, hidden meanwhile.
    var replaced by remember(bitmap) { mutableStateOf<IntRange?>(null) }

    // The line the pen is drawing now.
    var line by remember(bitmap) { mutableStateOf<ShotStroke?>(null) }

    // A whole screen is shown whole; a long picture fills the width and is moved with two fingers, or by its bar.
    val scale = fitOf(view, bitmap) * zoom
    fun held(p: Offset, s: Float): Offset {
        val w = bitmap.width * s
        val h = bitmap.height * s
        return Offset(
            if (w <= view.width) (view.width - w) / 2 else p.x.coerceIn(view.width - w, 0f),
            if (h <= view.height) (view.height - h) / 2 else p.y.coerceIn(view.height - h, 0f),
        )
    }
    val origin = held(pan, scale)

    // The highlight touched last has two ends that can be pulled.
    val active = model.marks.lastOrNull()
    val shown = (if (drawing != null) model.marks.filter { it != replaced } else model.marks.toList()) + listOfNotNull(drawing)
    fun endsOf(range: IntRange, s: Float, o: Offset, reach: Float): Pair<Offset, Offset>? {
        val lines = ShotWords.lines(model.units, range).ifEmpty { return null }
        fun inView(x: Float, y: Float) = Offset(x.coerceIn(reach, max(reach, view.width - reach)), y.coerceIn(reach, max(reach, view.height - reach)))
        return inView(o.x + lines.first().left * s - reach / 2, o.y + lines.first().top * s - reach) to
            inView(o.x + lines.last().right * s + reach / 2, o.y + lines.last().bottom * s + reach)
    }
    // What is being drawn or pulled is of the marker in hand, unless it changes one that is there already.
    val kindsNow = shown.map { mark -> model.kinds[mark] ?: if (mark == drawing) replaced?.let(model::kindOf) ?: model.kind else ShotMark.QUOTE }
    val swipes = remember(shown, kindsNow, bitmap) {
        shown.indices.groupBy { kindsNow[it] }.flatMap { (kind, marks) ->
            val lines = marks.flatMap { ShotWords.lines(model.units, shown[it]) }
            if (lines.isEmpty()) emptyList() else ShotMarker.paint(bitmap.width, bitmap.height, lines, options.colourOf(kind), model::read)
                .filter { it.rect.width > 0 && it.rect.height > 0 }
                .map { Swipe(it.rect, Bitmap.createBitmap(it.pixels, it.rect.width, it.rect.height, Bitmap.Config.ARGB_8888).asImageBitmap()) }
        }
    }

    // The kept part: its four corners can be taken hold of at any time, with either tool.
    val whole = ShotRect(0, 0, bitmap.width, bitmap.height)
    fun cornersOf(r: ShotRect, s: Float, o: Offset) = listOf(
        Offset(o.x + r.left * s, o.y + r.top * s), Offset(o.x + r.right * s, o.y + r.top * s),
        Offset(o.x + r.left * s, o.y + r.bottom * s), Offset(o.x + r.right * s, o.y + r.bottom * s),
    )
    /** Follows the finger that took hold of [corner] until it lets go. */
    suspend fun AwaitPointerEventScope.moveCorner(corner: Int, down: Offset, least: Float) {
        val s = fitOf(view, bitmap) * zoom
        val o = held(pan, s)
        val from = model.crop ?: whole
        // The finger keeps the distance to the corner that it took hold with.
        val ahead = cornersOf(from, s, o)[corner] - down
        model.beginCrop()
        while (true) {
            val change = awaitPointerEvent().changes.firstOrNull() ?: break
            if (!change.pressed) break
            val x = ((change.position.x + ahead.x - o.x) / s).toInt()
            val y = ((change.position.y + ahead.y - o.y) / s).toInt()
            val small = (least / s).toInt().coerceAtLeast(8)
            val left = if (corner % 2 == 0) x.coerceIn(0, from.right - small) else from.left
            val right = if (corner % 2 == 1) x.coerceIn(from.left + small, bitmap.width) else from.right
            val top = if (corner < 2) y.coerceIn(0, from.bottom - small) else from.top
            val bottom = if (corner >= 2) y.coerceIn(from.top + small, bitmap.height) else from.bottom
            model.cropTo(ShotRect(left, top, right, bottom).takeIf { it != whole })
            change.consume()
        }
    }
    fun cornerAt(p: Offset, reach: Float): Int {
        val s = fitOf(view, bitmap) * zoom
        val all = cornersOf(model.crop ?: whole, s, held(pan, s))
        val near = all.indices.minByOrNull { (all[it] - p).getDistance() } ?: return -1
        return if ((all[near] - p).getDistance() < reach) near else -1
    }
    val grips = cornersOf(model.crop ?: whole, scale, origin)
    val gripReach = with(androidx.compose.ui.platform.LocalDensity.current) { GRIP.toPx() }

    Canvas(
        Modifier.fillMaxSize().clipToBounds()
            // A corner at the edge of the screen is ours, not the system's gesture for “back”.
            .systemGestureExclusion { gripRoom(grips[0], gripReach) }
            .systemGestureExclusion { gripRoom(grips[1], gripReach) }
            .systemGestureExclusion { gripRoom(grips[2], gripReach) }
            .systemGestureExclusion { gripRoom(grips[3], gripReach) }
            .pointerInput(bitmap, model.state == State.READY, model.tool, view) {
            fun twoFingers(event: PointerEvent) {
                val centre = event.calculateCentroid()
                val base = fitOf(view, bitmap)
                val before = base * zoom
                val at = held(pan, before)
                val next = (zoom * event.calculateZoom()).coerceIn(1f, 6f)
                if (centre != Offset.Unspecified) {
                    val factor = base * next / before
                    zoom = next
                    pan = held(centre - (centre - at) * factor + event.calculatePan(), base * next)
                }
                event.changes.forEach { it.consume() }
            }
            if (model.tool == Tool.PEN) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    cornerAt(down.position, GRIP.toPx()).takeIf { it >= 0 }?.let {
                        down.consume()
                        moveCorner(it, down.position, LEAST.toPx())
                        return@awaitEachGesture
                    }
                    val xs = ArrayList<Float>()
                    val ys = ArrayList<Float>()
                    fun add(p: Offset) {
                        val s = fitOf(view, bitmap) * zoom
                        val o = held(pan, s)
                        xs += ((p.x - o.x) / s).coerceIn(0f, bitmap.width.toFloat())
                        ys += ((p.y - o.y) / s).coerceIn(0f, bitmap.height.toFloat())
                    }
                    add(down.position)
                    var moved = false
                    var zooming = false
                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.isEmpty()) break
                            if (pressed.size > 1) {
                                // The second finger means zoom: what the first has begun is no line.
                                zooming = true
                                line = null
                                twoFingers(event)
                            } else if (!zooming) {
                                val change = pressed[0]
                                if (!moved && (change.position - down.position).getDistance() > viewConfiguration.touchSlop) moved = true
                                change.historical.forEach { add(it.position) }
                                add(change.position)
                                if (moved) line = ShotStroke(xs.toFloatArray(), ys.toFloatArray())
                                change.consume()
                            }
                        }
                        line?.let(model::line)
                    } finally {
                        line = null
                    }
                }
                return@pointerInput
            }
            val ready = model.state == State.READY
            awaitEachGesture {
                val down = awaitFirstDown()
                cornerAt(down.position, GRIP.toPx()).takeIf { it >= 0 }?.let {
                    down.consume()
                    moveCorner(it, down.position, LEAST.toPx())
                    return@awaitEachGesture
                }
                fun unitAt(p: Offset): Int {
                    // Without words there is nothing to mark, but two fingers still zoom.
                    if (!ready) return -1
                    val s = fitOf(view, bitmap) * zoom
                    val o = held(pan, s)
                    return ShotWords.at(model.units, ((p.x - o.x) / s).toInt(), ((p.y - o.y) / s).toInt(), (24.dp.toPx() / s).toInt())
                }
                val first = unitAt(down.position)
                // Which end of the last highlight lies under the finger, and how far off its word that is.
                val mark = model.marks.lastOrNull()
                val s0 = fitOf(view, bitmap) * zoom
                val ends = mark?.let { endsOf(it, s0, held(pan, s0), KNOB.toPx()) }
                val toStart = ends?.let { (it.first - down.position).getDistance() } ?: Float.MAX_VALUE
                val toEnd = ends?.let { (it.second - down.position).getDistance() } ?: Float.MAX_VALUE
                val pulling = mark != null && min(toStart, toEnd) < GRIP.toPx()
                val atStart = toStart < toEnd
                val offset = if (!pulling) Offset.Zero else {
                    val o = held(pan, s0)
                    val r = model.units[if (atStart) mark.first else mark.last].rect
                    Offset(o.x + (r.left + r.right) / 2f * s0, o.y + (r.top + r.bottom) / 2f * s0) - down.position
                }
                var last = first
                var moved = false
                var zooming = false
                while (true) {
                    val event = awaitPointerEvent()
                    val pressed = event.changes.filter { it.pressed }
                    if (pressed.size > 1) {
                        zooming = true
                        drawing = null
                        twoFingers(event)
                    } else if (pressed.size == 1 && !zooming) {
                        val p = pressed[0].position
                        if (!moved && (p - down.position).getDistance() > viewConfiguration.touchSlop) moved = true
                        if (moved && pulling) {
                            unitAt(p + offset).takeIf { it >= 0 }?.let {
                                replaced = mark
                                drawing = ShotMarks.pull(mark, atStart, it)
                            }
                            pressed[0].consume()
                        } else if (moved && first >= 0) {
                            unitAt(p).takeIf { it >= 0 }?.let { last = it }
                            replaced = model.marks.firstOrNull { first in it }
                            drawing = min(first, last)..max(first, last)
                            pressed[0].consume()
                        }
                    }
                    if (pressed.isEmpty()) break
                }
                val range = drawing
                drawing = null
                replaced = null
                if (!zooming) {
                    if (range != null) {
                        if (pulling) model.pull(mark, range) else model.draw(first, last)
                    } else if (!moved && first >= 0) model.tap(first)
                }
            }
        },
    ) {
        fun put(source: ImageBitmap, x: Int, y: Int) {
            val left = (origin.x + x * scale).toInt()
            val top = (origin.y + y * scale).toInt()
            val right = (origin.x + (x + source.width) * scale).toInt()
            val bottom = (origin.y + (y + source.height) * scale).toInt()
            drawImage(
                source,
                dstOffset = IntOffset(left, top),
                dstSize = IntSize(max(1, right - left), max(1, bottom - top)),
                filterQuality = FilterQuality.Medium,
            )
        }
        tiles.between(-origin.y / scale, (size.height - origin.y) / scale).forEach { put(tiles[it], 0, tiles.topOf(it)) }
        swipes.forEach { put(it.image, it.rect.left, it.rect.top) }
        drawIntoCanvas {
            val canvas = it.nativeCanvas
            canvas.save()
            canvas.translate(origin.x, origin.y)
            canvas.scale(scale, scale)
            ShotPen.paint(canvas, model.strokes + listOfNotNull(line), options.penColour, options.penWidth)
            canvas.restore()
        }
        val kept = model.crop ?: whole
        val keptLeft = origin.x + kept.left * scale
        val keptTop = origin.y + kept.top * scale
        val keptRight = origin.x + kept.right * scale
        val keptBottom = origin.y + kept.bottom * scale
        if (model.crop != null) {
            val dim = Color.Black.copy(alpha = 0.62f)
            drawRect(dim, Offset(0f, 0f), Size(size.width, keptTop.coerceAtLeast(0f)))
            drawRect(dim, Offset(0f, keptBottom), Size(size.width, (size.height - keptBottom).coerceAtLeast(0f)))
            drawRect(dim, Offset(0f, keptTop), Size(keptLeft.coerceAtLeast(0f), keptBottom - keptTop))
            drawRect(dim, Offset(keptRight, keptTop), Size((size.width - keptRight).coerceAtLeast(0f), keptBottom - keptTop))
        }
        // Each corner is an angle that lies inside the kept part, dark round it for a light page.
        val arm = min(ARM.toPx(), min(keptRight - keptLeft, keptBottom - keptTop) / 2.2f)
        listOf(
            Triple(Offset(keptLeft, keptTop), 1f, 1f), Triple(Offset(keptRight, keptTop), -1f, 1f),
            Triple(Offset(keptLeft, keptBottom), 1f, -1f), Triple(Offset(keptRight, keptBottom), -1f, -1f),
        ).forEach { (corner, dx, dy) ->
            listOf(Color.Black to ANGLE.toPx() + 4.dp.toPx(), Color(colour) to ANGLE.toPx()).forEach { (ink, wide) ->
                val inset = (ANGLE.toPx() + 4.dp.toPx()) / 2
                val at = Offset(corner.x + dx * inset, corner.y + dy * inset)
                val angle = Path().apply {
                    moveTo(at.x + dx * arm, at.y)
                    lineTo(at.x, at.y)
                    lineTo(at.x, at.y + dy * arm)
                }
                drawPath(angle, ink, style = Stroke(wide, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
            }
        }
        if (model.tool == Tool.TEXT) (drawing ?: active)?.let { endsOf(it, scale, origin, KNOB.toPx()) }?.toList()?.forEach {
            // Dark round it, so that it shows on a light page and on the marker itself.
            drawCircle(Color.Black, KNOB.toPx() + 2.dp.toPx(), it)
            drawCircle(Color(colour), KNOB.toPx(), it)
            drawCircle(Color.Black, KNOB.toPx() / 3, it)
        }
    }

    val hidden = bitmap.height * scale - view.height
    if (hidden > view.height) {
        val bar = role(UiRole.SHOT_HANDLE)
        val barText = tr("Move the page")
        // Only the bar itself holds the finger: beside it the last words of the lines can be touched.
        Canvas(
            Modifier
                .offset { IntOffset(view.width - BAR_REACH.roundToPx(), (-origin.y / hidden * (view.height - BAR_LENGTH.toPx())).toInt()) }
                .size(BAR_REACH, BAR_LENGTH)
                .semantics { contentDescription = barText }
                .pointerInput(bitmap, view) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        while (true) {
                            val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                            if (!change.pressed) break
                            // The bar goes along, so this is how far the finger is ahead of it.
                            val ahead = change.position.y - down.position.y
                            val s = fitOf(view, bitmap) * zoom
                            val at = held(pan, s)
                            pan = held(Offset(at.x, at.y - ahead / (view.height - BAR_LENGTH.toPx()) * (bitmap.height * s - view.height)), s)
                            change.consume()
                        }
                    }
                },
        ) {
            val wide = 8.dp.toPx()
            val rim = 2.dp.toPx()
            // Black round it, for a light page.
            drawRoundRect(Color.Black, Offset(size.width - wide - 3 * rim, 0f), Size(wide + 2 * rim, size.height), CornerRadius(wide))
            drawRoundRect(bar, Offset(size.width - wide - 2 * rim, rim), Size(wide, size.height - 2 * rim), CornerRadius(wide / 2))
        }
    }
}

private fun gripRoom(at: Offset, reach: Float) = Rect(at.x - reach, at.y - reach, at.x + reach, at.y + reach)

private fun fitOf(view: IntSize, bitmap: Bitmap): Float {
    if (view.width == 0) return 1f
    val across = view.width / bitmap.width.toFloat()
    return if (bitmap.height > bitmap.width * 3) across else min(across, view.height / bitmap.height.toFloat())
}
