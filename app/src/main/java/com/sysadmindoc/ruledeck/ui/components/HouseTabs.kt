package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.rememberScrollableState
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * One tab of the house tab bar. [iconKey] is a key of [ProjectIcons] (or `t:` and one character),
 * [vector] an icon given directly; [tint] colours either. [count] stands after the title.
 */
data class HouseTab(
    val id: Long,
    val title: String,
    val count: Int? = null,
    val iconKey: String? = null,
    val vector: ImageVector? = null,
    val tint: Color? = null,
    val alert: Boolean = false,
    /** A tab the user may carry to another place (the user's own things: projects). */
    val movable: Boolean = false,
)

/**
 * The form of the tabs — 白い熊 書類管理's, with clean joints (白い熊, 2026-12-30). A tab is three
 * sides: up its left side, along its far edge, and down a slant that ends on the border line
 * exactly where the next tab begins. The corners are round; a tab behind has no feet. The border
 * line of a line of tabs runs around the shown tab and on.
 *
 * No two lines cross: a tab behind ends at the line around the shown one ([inside]), and nothing
 * is drawn beyond the border line.
 *
 * [half] is half the stroke, [reach] how far the border line runs on past both ends of the bar —
 * far enough for the corner of a shown tab at the very edge to keep its full round.
 */
private class TabForm(val half: Float, val corner: Float, val slant: Float, val reach: Float) {
    /** [lineY] is the border line, [farY] the tab's far edge: above it for a standing tab, below for a hanging one. */
    private fun points(box: Rect, lineY: Float, farY: Float): FloatArray {
        // The first tab's side stands inside the bar, not half cut by its edge. (A tab that is
        // sliding out at the left keeps its own place.)
        val left = if (box.left < 0f) box.left else maxOf(box.left, half)
        return floatArrayOf(left, lineY, left, farY, box.right, farY, box.right + slant, lineY)
    }

    /** One tab by itself: a tab behind, or the one that is carried. */
    fun outline(box: Rect, lineY: Float, farY: Float): Path =
        Path().apply { roundThrough(points(box, lineY, farY)) }

    /** The border line from one end to the other, around the [shown] tab when the line has it. */
    fun line(shown: Rect?, lineY: Float, farY: Float, width: Float): Path = Path().apply {
        val ends = floatArrayOf(-reach, lineY, width + reach, lineY)
        roundThrough(if (shown == null) ends else ends.copyOfRange(0, 2) + points(shown, lineY, farY) + ends.copyOfRange(2, 4))
    }

    /** What lies inside the line around the [shown] tab: the tab, and everything beyond the border line. */
    fun inside(shown: Rect, lineY: Float, farY: Float, width: Float): Path = line(shown, lineY, farY, width).apply {
        val beyond = if (farY < lineY) lineY + reach else lineY - reach
        lineTo(width + reach, beyond)
        lineTo(-reach, beyond)
        close()
    }

    /**
     * The line through the points [p] (x, y, x, y, …), every inner corner rounded as Android's
     * `CornerPathEffect` does it: the line leaves a segment [corner] before the point and goes on
     * [corner] after it, bent towards the point. A segment of twice [corner] or less is left at
     * its middle. The two ends stay as they are.
     */
    private fun Path.roundThrough(p: FloatArray) {
        moveTo(p[0], p[1])
        var i = 2
        while (i < p.size) {
            val dx = p[i] - p[i - 2]
            val dy = p[i + 1] - p[i - 1]
            val length = hypot(dx, dy)
            val part = if (length <= 2 * corner) 0.5f else corner / length
            if (i > 2) quadraticTo(p[i - 2], p[i - 1], p[i - 2] + dx * part, p[i - 1] + dy * part)
            if (i + 2 < p.size) lineTo(p[i] - dx * part, p[i + 1] - dy * part) else lineTo(p[i], p[i + 1])
            i += 2
        }
    }
}

/**
 * Draws one tab behind. It never reaches beyond its border line, and in the line of the shown tab
 * it ends at the line around that one ([shownInside], from [TabForm.inside]).
 */
private fun DrawScope.drawTabBehind(form: TabForm, box: Rect, lineY: Float, farY: Float, shownInside: Path?, color: Color) {
    val standing = farY < lineY
    val edge = if (standing) lineY + form.half else lineY - form.half
    clipRect(top = if (standing) farY - form.reach else edge, bottom = if (standing) edge else farY + form.reach) {
        val draw = {
            drawPath(form.outline(box, lineY, farY), color, style = Stroke(form.half * 2, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        if (shownInside != null) clipPath(shownInside, clipOp = ClipOp.Difference) { draw() } else draw()
    }
}

@Composable
private fun TabContent(tab: HouseTab, active: Boolean, ink: Color, textSp: Float, iconDp: Float) {
    val dim = ink.copy(alpha = DIM_ALPHA)
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (tab.alert) {
            Icon(Icons.Filled.Error, null, Modifier.size((iconDp - 2).dp), tint = MaterialTheme.colorScheme.error)
            Spacer(Modifier.width(4.dp))
        }
        val tint = (tab.tint ?: ink).let { if (active) it else it.copy(alpha = ICON_DIM_ALPHA) }
        if (tab.vector != null) {
            Icon(tab.vector, null, Modifier.size(iconDp.dp), tint = tint)
            Spacer(Modifier.width(6.dp))
        } else if (tab.iconKey != null) {
            ProjectIcon(tab.iconKey, tint, iconDp.dp)
            Spacer(Modifier.width(6.dp))
        }
        Text(
            tab.title,
            fontSize = textSp.sp,
            fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
            color = if (active) ink else dim,
            maxLines = 1,
        )
        if (tab.count != null) {
            Spacer(Modifier.width(6.dp))
            Text(
                tab.count.toString(),
                fontSize = (textSp - 1f).sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                color = if (active) ink else dim,
                maxLines = 1,
            )
        }
    }
}

/**
 * One line of house tabs that scrolls sideways and keeps the active tab in view. [hanging] = the
 * border line runs along the top and the tabs hang from it (the areas at the bottom of the screen).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HouseTabBar(
    tabs: List<HouseTab>,
    selectedId: Long,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
    hanging: Boolean = false,
    onLongPress: (Long) -> Unit = {},
) {
    val ink = role(UiRole.TAB_INK)
    val paper = role(UiRole.TAB_GROUND)
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current
    val scroll = rememberScrollState()
    val boxes = remember { mutableStateMapOf<Long, Rect>() }
    val barHeight = BAR_DP.dp
    BoxWithConstraints(modifier.fillMaxWidth().height(barHeight).background(paper)) {
        val viewport = with(density) { maxWidth.toPx() }
        val selectedBox = boxes[selectedId]
        LaunchedEffect(selectedId, selectedBox, viewport) {
            val box = selectedBox ?: return@LaunchedEffect
            val slantPx = with(density) { SLANT_DP.dp.toPx() }
            val visible = box.left >= scroll.value && box.right + slantPx <= scroll.value + viewport
            if (!visible) scroll.animateScrollTo((box.left - viewport / 4).toInt().coerceAtLeast(0))
        }
        Row(
            Modifier
                .horizontalScroll(scroll)
                .widthIn(min = maxWidth)
                .height(barHeight)
                .drawBehind {
                    val stroke = STROKE_DP.dp.toPx()
                    val half = stroke / 2
                    val lineY = if (hanging) half else size.height - half
                    val form = TabForm(half, CORNER_DP.dp.toPx(), SLANT_DP.dp.toPx(), size.height)
                    fun far(box: Rect) = if (hanging) box.bottom - half else box.top + half
                    val shown = boxes[selectedId]?.takeIf { tabs.any { t -> t.id == selectedId } }
                    val inside = shown?.let { form.inside(it, lineY, far(it), size.width) }
                    tabs.forEach { tab ->
                        if (tab.id != selectedId) boxes[tab.id]?.let {
                            drawTabBehind(form, it, lineY, far(it), inside, ink.copy(alpha = SHADED_ALPHA))
                        }
                    }
                    drawPath(
                        form.line(shown, lineY, shown?.let { far(it) } ?: lineY, size.width),
                        ink,
                        style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                },
            verticalAlignment = if (hanging) Alignment.Top else Alignment.Bottom,
        ) {
            tabs.forEach { tab ->
                val active = tab.id == selectedId
                Box(
                    Modifier
                        .padding(end = SLANT_DP.dp)
                        .height(if (active) SHOWN_DP.dp else INACTIVE_DP.dp)
                        .onGloballyPositioned {
                            val at = it.positionInParent()
                            val box = Rect(at.x, at.y, at.x + it.size.width, at.y + it.size.height)
                            if (boxes[tab.id] != box) boxes[tab.id] = box
                        }
                        .combinedClickable(
                            onClick = { onSelect(tab.id) },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onLongPress(tab.id)
                            },
                        )
                        .padding(start = PAD_START_DP.dp, end = PAD_END_DP.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    TabContent(tab, active, ink, TITLE_SP, ICON_DP)
                }
            }
        }
        // More tabs beyond an edge: a mark at that edge.
        if (scroll.value > 0) MoreTabsMark(left = true, ink = ink, paper = paper, modifier = Modifier.align(Alignment.CenterStart))
        if (scroll.value < scroll.maxValue) MoreTabsMark(left = false, ink = ink, paper = paper, modifier = Modifier.align(Alignment.CenterEnd))
    }
}

/**
 * How far a block of wrapped tabs is moved out of view by the list under it. The lines leave with
 * the list until only the line that holds the active tab is left; they come back when the list is
 * scrolled back to its top. Put [connection] on a parent of both, as a nested-scroll connection.
 */
@Stable
class TabCollapseState {
    var offset by mutableFloatStateOf(0f)
        internal set
    internal var max by mutableFloatStateOf(0f)

    /** Folds by [by] pixels at once (as far as there is something to fold). */
    fun fold(by: Float) { pending = by; offset = (offset + by).coerceAtMost(max) }
    internal var pending = 0f

    val connection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (available.y >= 0f || offset >= max) return Offset.Zero
            val take = minOf(-available.y, max - offset)
            offset += take
            return Offset(0f, -take)
        }

        override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
            if (available.y <= 0f || offset <= 0f) return Offset.Zero
            val give = minOf(available.y, offset)
            offset -= give
            return Offset(0f, give)
        }
    }
}

/** The fold state of the tab block of the screen in front; null = the block never folds. */
val LocalTabCollapse = compositionLocalOf<TabCollapseState?> { null }

private data class TabRow(val top: Float, val bottom: Float, val parts: List<Pair<Long, Rect>>)

/** What the measuring of the tab lines leaves for the gestures. */
private class Ribbon {
    var low = 0f
    var high = 0f
    /** Where the first line in view begins on the strip of all tabs, with nothing slid. */
    var base = 0
    /** The line that stays when the block is scrolled away; -1 until first measured. */
    var anchor = -1
    val at = HashMap<Long, Int>() // id → place on the strip
    val seen = HashSet<Long>() // the tabs that stand whole in the lines in view
    val line = HashMap<Long, Int>() // id → the line it stood in at the last measuring
    val shown = HashMap<Long, Offset>() // id → where it was drawn at the last placing
    val hops = HashMap<Long, Hop>() // tabs on their way from one line to another
}

private class Hop(val from: Offset, val startNanos: Long)

/**
 * House tabs in several lines — at most [maxLines], each exactly as wide as the screen, and every
 * tab whole. When the lines in view cannot hold all tabs, a sideways swipe moves them: the first
 * line in view slides under the finger, its tabs leave at the left, and each tab that then finds
 * room at the end of the line above moves up to it, while the last line takes new tabs at its
 * right end — the tabs flow through the lines as words do through a paragraph. A mark at the top
 * left and at the bottom right says that more tabs lie beyond that end.
 *
 * Scrolling the list under it ([LocalTabCollapse]) moves the lines out of view — the ones above
 * the active tab's line first — until that one line is left; the lines themselves stay as they are.
 *
 * Each line has its own border line; the bright one wraps the active tab. A tab marked
 * [HouseTab.movable] is carried to another place after a long press: it floats under the finger
 * while the others make room ([onReorder], with the ids of the movable tabs in their new order);
 * held and let go without moving, it reports [onHeld] (its menu).
 */
@Composable
fun WrappedHouseTabs(
    tabs: List<HouseTab>,
    selectedId: Long,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
    maxLines: Int = 6,
    onHeld: (Long) -> Unit = {},
    onReorder: (List<Long>) -> Unit = {},
    initialSlide: Float = 0f,
) {
    val ink = role(UiRole.TAB_INK)
    val paper = role(UiRole.TAB_GROUND)
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    val collapse = LocalTabCollapse.current
    val order = remember(tabs) { mutableStateListOf<HouseTab>().also { it.addAll(tabs) } }
    val boxes = remember { mutableStateMapOf<Long, Rect>() }
    var rows by remember { mutableStateOf<List<TabRow>>(emptyList()) }
    var dragId by remember { mutableStateOf<Long?>(null) }
    var dragPoint by remember { mutableStateOf(Offset.Zero) }
    var dragMoved by remember { mutableStateOf(false) }
    // Where inside the tab the finger took it: the tab floats under the finger by this much.
    var grab by remember { mutableStateOf(Offset.Zero) }
    val held = remember { BooleanArray(2) }
    // How far the tabs have been slid from where the lines in view begin, in pixels of the strip.
    var slide by remember { mutableFloatStateOf(initialSlide) }
    val ribbon = remember { Ribbon() }
    var moreBefore by remember { mutableStateOf(false) }
    var moreAfter by remember { mutableStateOf(false) }
    // While a tab is on its way to another line, every frame places the tabs anew.
    var hopping by remember { mutableStateOf(false) }
    var frame by remember { mutableLongStateOf(0L) }
    LaunchedEffect(hopping) {
        while (hopping) withFrameNanos { frame = it }
    }
    val rowPx = with(density) { ROW_DP.dp.roundToPx() }
    // The slant of a tab ends where the next one begins; the first tab of a line stands at the edge.
    val slantPx = with(density) { SLANT_DP.dp.roundToPx() }
    val edgePx = 0
    val slopPx = with(density) { 10.dp.toPx() }
    val sliding = rememberScrollableState { delta ->
        val from = slide.coerceIn(ribbon.low, ribbon.high)
        val to = (from - delta).coerceIn(ribbon.low, ribbon.high)
        slide = to
        from - to
    }
    // The whole block in view again: the tabs stand as they were arranged.
    val whole = (collapse?.offset ?: 0f) == 0f
    LaunchedEffect(whole) { if (whole && initialSlide == 0f) slide = 0f }
    // A newly chosen tab is brought into the lines that are to be seen.
    LaunchedEffect(selectedId, tabs) {
        withFrameNanos { }
        if (dragId != null || selectedId in ribbon.seen) return@LaunchedEffect
        val place = ribbon.at[selectedId] ?: return@LaunchedEffect
        slide = (place - ribbon.base).toFloat().coerceIn(ribbon.low, ribbon.high)
    }

    BoxWithConstraints(modifier.fillMaxWidth().background(paper).clipToBounds()) {
    val viewport = constraints.maxWidth

    @Composable
    fun Cell(tab: HouseTab) {
        val active = tab.id == selectedId
        val carried = tab.id == dragId
        var mod = Modifier
            .height(if (active) SHOWN_DP.dp else INACTIVE_DP.dp)
            .zIndex(if (carried) 1f else 0f)
            .graphicsLayer {
                // Carried: the tab leaves its place and floats under the finger, while the
                // others make room; it settles into the open place when let go.
                if (carried && dragMoved) {
                    val slot = boxes[tab.id]?.topLeft ?: Offset.Zero
                    translationX = dragPoint.x - grab.x - slot.x
                    translationY = dragPoint.y - grab.y - slot.y
                    scaleX = 1.06f
                    scaleY = 1.06f
                }
            }
        if (tab.movable) {
            mod = mod.pointerInput(tab.id) {
                detectDragGesturesAfterLongPress(
                    onDragStart = { at ->
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        dragId = tab.id
                        dragMoved = false
                        held[0] = true
                        grab = at
                        dragPoint = (boxes[tab.id]?.topLeft ?: Offset.Zero) + at
                    },
                    onDrag = { change, amount ->
                        change.consume()
                        dragPoint += amount
                        if (!dragMoved && (abs(amount.x) + abs(amount.y) > 0f)) {
                            val from = boxes[tab.id]
                            if (from == null || !from.inflate(slopPx).contains(dragPoint)) dragMoved = true
                        }
                        if (dragMoved) {
                            val over = order.firstOrNull { it.movable && it.id != tab.id && boxes[it.id]?.contains(dragPoint) == true }
                            // Past the middle of the other tab only: a wide neighbour would
                            // otherwise change places back and forth under a resting finger.
                            val mine = order.indexOfFirst { it.id == tab.id }
                            val theirs = if (over == null) -1 else order.indexOfFirst { it.id == over.id }
                            val past = over != null && boxes[over.id]?.let { b ->
                                if (b.top != boxes[tab.id]?.top) true
                                else if (theirs > mine) dragPoint.x > b.center.x else dragPoint.x < b.center.x
                            } == true
                            if (over != null && past && mine >= 0 && theirs >= 0) order.add(theirs, order.removeAt(mine))
                        }
                    },
                    onDragEnd = {
                        val id = dragId
                        dragId = null
                        if (dragMoved) onReorder(order.filter { it.movable }.map { it.id })
                        else if (id != null && !held[1]) { held[1] = true; onHeld(id) }
                    },
                    onDragCancel = { dragId = null },
                )
            }
        }
        Box(
            mod
                .pointerInput(tab.id) {
                    // A hold that ends without a move is the menu, never a tap as well.
                    detectTapGestures(
                        onPress = {
                            held[0] = false
                            held[1] = false
                            // This detector takes the lifting of the finger for itself, and the one for
                            // hold and carry then sees its hold as cancelled — so the menu of a held tab
                            // never opened (白い熊, 2027-01-01). The lift after a hold without a move is
                            // reported from here; held[1] keeps it to once.
                            if (tryAwaitRelease() && held[0] && !dragMoved && !held[1]) {
                                held[1] = true
                                dragId = null
                                onHeld(tab.id)
                            }
                        },
                        onTap = { if (!held[0]) onSelect(tab.id) },
                    )
                }
                .padding(start = PAD_START_DP.dp, end = PAD_END_DP.dp),
            contentAlignment = Alignment.Center,
        ) {
            TabContent(tab, active, ink, TITLE_SP, ICON_DP)
        }
    }

    Layout(
        modifier = Modifier
            .scrollable(sliding, Orientation.Horizontal)
            .drawBehind {
                val stroke = STROKE_DP.dp.toPx()
                val half = stroke / 2
                val form = TabForm(half, CORNER_DP.dp.toPx(), SLANT_DP.dp.toPx(), ROW_DP.dp.toPx())
                val dim = ink.copy(alpha = SHADED_ALPHA)
                val carriedId = dragId.takeIf { dragMoved }
                rows.forEach { row ->
                    val lineY = row.bottom - half
                    val front = row.parts.firstOrNull { it.first == selectedId && it.first != carriedId }?.second
                    val inside = front?.let { form.inside(it, lineY, it.top + half, size.width) }
                    row.parts.forEach { (id, box) ->
                        if (id != selectedId && id != carriedId) {
                            // By its own foot, not the line's: a tab on its way to another line keeps its shape.
                            val atRest = abs(box.bottom - row.bottom) < 0.5f
                            drawTabBehind(form, box, box.bottom - half, box.top + half, inside.takeIf { atRest }, dim)
                        }
                    }
                    drawPath(
                        form.line(front, lineY, front?.let { it.top + half } ?: lineY, size.width),
                        if (front != null) ink else dim,
                        style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
                // The carried tab: its outline floats with it, on its own piece of paper.
                if (carriedId != null) boxes[carriedId]?.let { slot ->
                    val box = slot.translate(dragPoint - grab - slot.topLeft)
                    val outline = form.outline(box, box.bottom, box.top)
                    drawPath(Path().apply { addPath(outline); close() }, paper)
                    drawPath(outline, ink, style = Stroke(stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            },
        content = { order.forEach { tab -> key(tab.id) { Cell(tab) } } },
    ) { measurables, _ ->
        val placeables = measurables.map { it.measure(Constraints()) }
        val count = placeables.size
        val lineWidth = viewport
        // The strip: all tabs end to end. And the lines at rest: a tab that does not fit starts the next.
        val at = IntArray(count)
        val restFirst = ArrayList<Int>() // the first tab of each line at rest
        run {
            var strip = 0
            var x = edgePx
            for (i in 0 until count) {
                val w = placeables[i].width + slantPx
                if (i == 0 || (x > edgePx && x + w > lineWidth)) { restFirst += i; x = edgePx }
                at[i] = strip
                strip += w
                x += w
            }
        }
        val natural = restFirst.size
        val lines = minOf(natural, maxLines)
        val full = lines * rowPx
        val foldable = (full - rowPx).coerceAtLeast(0)
        collapse?.let {
            if (it.max != foldable.toFloat()) it.max = foldable.toFloat()
            if (it.pending > 0f) { it.offset = minOf(it.pending, it.max); it.pending = 0f }
            if (it.offset > it.max) it.offset = it.max
        }
        val folded = (collapse?.offset ?: 0f).roundToInt().coerceIn(0, foldable)
        val height = full - folded
        // The line that stays: the active tab's, as it stood when the block was last whole.
        if (folded == 0 || ribbon.anchor < 0) {
            ribbon.anchor = ribbon.line[selectedId]
                ?: order.indexOfFirst { it.id == selectedId }.let { a -> if (a < 0) 0 else restFirst.indexOfLast { it <= a } }
        }
        val anchor = ribbon.anchor.coerceIn(0, (lines - 1).coerceAtLeast(0))
        val shift = minOf(folded, anchor * rowPx)
        val firstSeen = if (rowPx == 0) 0 else shift / rowPx
        val lastSeen = if (rowPx == 0) 0 else ((shift + height + rowPx - 1) / rowPx - 1).coerceIn(firstSeen, (lines - 1).coerceAtLeast(firstSeen))
        val base = if (count == 0) 0 else at[restFirst[firstSeen.coerceIn(0, natural - 1)]]

        /** Lays the tabs out from the strip place [start] on, beginning in line [firstSeen]. */
        val lineOf = IntArray(count)
        val xOf = IntArray(count)
        fun flow(start: Int): Int {
            var line = firstSeen
            var x = edgePx
            var begun = false
            for (i in 0 until count) {
                val w = placeables[i].width + slantPx
                if (!begun) {
                    if (at[i] + w <= start) { lineOf[i] = -1; continue }
                    begun = true
                    x = edgePx + at[i] - start
                } else if (x > edgePx && x + w > lineWidth) {
                    line++
                    x = edgePx
                }
                lineOf[i] = line
                xOf[i] = x
                x += w
            }
            return line
        }
        // The furthest the tabs may be slid: until the last tab stands in the last line in view.
        var furthest = 0
        if (count > 0 && flow(0) > lastSeen) {
            var lowK = 0
            var highK = count - 1
            while (lowK < highK) {
                val mid = (lowK + highK) / 2
                if (flow(at[mid]) > lastSeen) lowK = mid + 1 else highK = mid
            }
            furthest = at[lowK]
        }
        val low = -base.toFloat()
        val high = (maxOf(furthest, base) - base).toFloat()
        val start = base + slide.coerceIn(low, high).roundToInt()
        val lastLine = flow(start)
        ribbon.low = low; ribbon.high = high; ribbon.base = base
        ribbon.seen.clear()

        val now = System.nanoTime()
        frame // read: placed anew every frame while a tab is on its way
        val newBoxes = HashMap<Long, Rect>()
        val parts = HashMap<Int, ArrayList<Pair<Long, Rect>>>()
        var moving = false
        layout(lineWidth, height) {
            for (i in 0 until count) {
                val tab = order.getOrNull(i) ?: continue
                val p = placeables[i]
                ribbon.at[tab.id] = at[i]
                val line = lineOf[i]
                if (line < 0 || line >= lines) {
                    ribbon.line.remove(tab.id); ribbon.shown.remove(tab.id); ribbon.hops.remove(tab.id)
                    continue
                }
                val bottom = (line + 1) * rowPx - shift
                val target = Offset(xOf[i].toFloat(), (bottom - p.height).toFloat())
                // A tab that changes its line travels there instead of jumping.
                val before = ribbon.line.put(tab.id, line)
                val was = ribbon.shown[tab.id]
                if (before != null && before != line && was != null && tab.id != dragId) ribbon.hops[tab.id] = Hop(was, now)
                var spot = target
                ribbon.hops[tab.id]?.let { hop ->
                    val t = ((now - hop.startNanos) / HOP_NANOS).coerceIn(0f, 1f)
                    if (t >= 1f) ribbon.hops.remove(tab.id) else {
                        val eased = 1f - (1f - t) * (1f - t)
                        spot = Offset(hop.from.x + (target.x - hop.from.x) * eased, hop.from.y + (target.y - hop.from.y) * eased)
                        moving = true
                    }
                }
                ribbon.shown[tab.id] = spot
                p.place(spot.x.roundToInt(), spot.y.roundToInt())
                val box = Rect(spot.x, spot.y, spot.x + p.width, spot.y + p.height)
                parts.getOrPut(line) { ArrayList() } += tab.id to box
                newBoxes[tab.id] = box
                if (line in firstSeen..lastSeen && xOf[i] >= 0) ribbon.seen += tab.id
            }
            val newRows = (firstSeen until lines).map { n ->
                TabRow((n * rowPx - shift).toFloat(), ((n + 1) * rowPx - shift).toFloat(), parts[n].orEmpty())
            }
            if (newRows != rows) rows = newRows
            if (boxes.keys != newBoxes.keys) boxes.keys.retainAll(newBoxes.keys)
            newBoxes.forEach { (id, box) -> if (boxes[id] != box) boxes[id] = box }
            if (moreBefore != (start > 0)) moreBefore = start > 0
            val after = lastLine > lastSeen
            if (moreAfter != after) moreAfter = after
            if (hopping != moving) hopping = moving
        }
    }
    // More tabs beyond an end: a mark at the top left, at the bottom right.
    if (moreBefore) MoreTabsMark(left = true, ink = ink, paper = paper, modifier = Modifier.align(Alignment.TopStart))
    if (moreAfter) MoreTabsMark(left = false, ink = ink, paper = paper, modifier = Modifier.align(Alignment.BottomEnd))
    }
}

private const val HOP_NANOS = 180_000_000f

@Composable
private fun MoreTabsMark(left: Boolean, ink: Color, paper: Color, modifier: Modifier) {
    Box(
        modifier
            .width(26.dp)
            .height(INACTIVE_DP.dp)
            .background(
                Brush.horizontalGradient(if (left) listOf(paper, paper, Color.Transparent) else listOf(Color.Transparent, paper, paper)),
            ),
        contentAlignment = if (left) Alignment.CenterStart else Alignment.CenterEnd,
    ) {
        Icon(
            if (left) Icons.AutoMirrored.Filled.KeyboardArrowLeft else Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            modifier = Modifier.size(22.dp),
            tint = ink,
        )
    }
}

// The form and its measures are 白い熊 書類管理's (stroke, corner, slant; the first tab at the edge).
// The shown tab is 38 dp and a tab behind 34 dp high, as there and in both bars (白い熊, 2026-12-30:
// “38 and 34.”; the shown tab of the one-line bar was 41 dp before).
// What takes room is this app's own and does not grow without 白い熊's word: the line of project
// tabs is 40 dp here (42 there), and the one-line bar 44 dp.
// The tabs behind, as in 白い熊 書類管理: the frame — and the border line of a line without the shown
// tab — 39 % of the ink, label and count 70 %, the icon 88 % (白い熊, 2026-12-30, chosen from three
// strengths side by side; it replaces 65 % and 82 % of 2026-12-22).
private const val SHADED_ALPHA = 100 / 255f
private const val DIM_ALPHA = 0xB3 / 255f
private const val ICON_DIM_ALPHA = 0.88f
private const val TITLE_SP = 15f
private const val ICON_DP = 17f
private const val BAR_DP = 44f
private const val ROW_DP = 40f
private const val SHOWN_DP = 38f
private const val INACTIVE_DP = 34f
/** The slant at a tab's right: how far it runs, and so the whole space between two tabs. */
private const val SLANT_DP = 10f
private const val CORNER_DP = 8f
/** One stroke for the shown tab and the tabs behind; the strength of the ink tells them apart. */
private const val STROKE_DP = 1.5f
private const val PAD_START_DP = 12f
private const val PAD_END_DP = 6f
