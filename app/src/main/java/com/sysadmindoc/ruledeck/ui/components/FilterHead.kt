package com.sysadmindoc.ruledeck.ui.components

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.ThemePrefs
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import kotlin.math.roundToInt

/*
 * The one look of every list that is narrowed — the black-yellow skill, “Filters” (settled
 * 2026-12-15; reference pictures in `~/git/shiroikuma-claude-code/reference/filters-*`). First used
 * on the Run Log (白い熊, 2026-12-15: “Implement.”).
 *
 * From the top: [FilterSearchField] (the count “found / total” inside it, a small ✕ that clears every
 * filter while one is on); [FilterShareBar] where the items fall into exclusive states (a tap chooses
 * a state, a tap on the chosen one goes back to “All”, held it shows the state's name and count);
 * [FilterRow] (only what is on, as tokens with ✕, or the pinned filters as thin chips; the fold
 * button with the number of things that are on); [FilterFoldUnder], in place under the row, one line
 * per group, “All” / “Less”, “Clear”, open until folded. Filtering is live: there is no Apply.
 *
 * DRAGGING ([FilterHeadState]): held and carried, a chip moves, the others making room under the
 * finger; held and let go, it says what it does. In the fold-under a chip moves only within its own
 * group, and the group lines are reordered by dragging their heading; carried up into the row, a
 * filter is pinned, carried from the row back down, unpinned. Fixed: “All” first, “Sort by” last.
 * Order and pins are kept per screen in the UI settings ([FilterLayout]).
 *
 * MEASURES are the UI page's, section “Filters” ([ThemePrefs] `filter*`): the frames, the glow, the
 * bar, the dimming, the badge, the chip height. Colours are its roles. On = a thick frame in the
 * filter's colour, bold text and a soft glow; never a fill. The glow is three fading strokes, not a
 * blur, which would be recomputed on every frame.
 */

/** One filter: a chip in the fold-under, a token in the row when it is on. */
data class FilterItem(
    val key: String,
    val label: String,
    val color: Color,
    val icon: ImageVector? = null,
    val count: Int? = null,
    val on: Boolean = false,
    /** “All”: stays first in its group, cannot be pinned. */
    val fixed: Boolean = false,
    /** What it does, in a sentence — said when it is held and let go. */
    val note: String? = null,
    val onToggle: () -> Unit,
)

/** One line of the fold-under: a heading in the group's colour, then its chips. */
data class FilterGroup(
    val key: String,
    val name: String,
    val color: Color,
    val icon: ImageVector,
    val items: List<FilterItem>,
)

/** One exclusive state, a segment of the share bar. */
data class FilterState(
    val key: String,
    val label: String,
    val color: Color,
    val icon: ImageVector,
    val count: Int,
)

/** What the fold-under remembers per screen, across starts of the app. */
object FilterHeadStore {
    private const val PREFS = "filter_head"

    fun isOpen(context: Context, screen: String): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("open_$screen", false)

    fun setOpen(context: Context, screen: String, open: Boolean) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("open_$screen", open).apply()

    fun isWide(context: Context, screen: String): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("wide_$screen", false)

    fun setWide(context: Context, screen: String, wide: Boolean) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("wide_$screen", wide).apply()
}

/** The measures of the head, from the UI settings. */
private class Measures(p: ThemePrefs) {
    val thick: Dp = (p.filterOnFrameTenthDp / 10f).dp
    val thin: Dp = (p.filterOffFrameTenthDp / 10f).dp
    val glow: Float = p.filterGlowPct / 100f
    val bar: Dp = p.filterBarDp.dp
    val barChosen: Dp = p.filterBarChosenDp.dp
    val dim: Float = p.filterDimPct / 100f
    val badge: Dp = p.filterBadgeDp.dp
    val chip: Dp = p.filterChipHeightDp.dp
}

@Composable
private fun measures(): Measures {
    val prefs by ThemeStore.state.collectAsState()
    return remember(prefs) { Measures(prefs) }
}

/** The soft light round something chosen: three strokes, fading outwards. */
private fun Modifier.glow(color: Color, on: Boolean, corner: Dp, strength: Float): Modifier = if (!on || strength <= 0f) this else drawBehind {
    val r = corner.toPx()
    for ((i, alpha) in listOf(0.30f, 0.16f, 0.07f).withIndex()) {
        val grow = (i + 1) * 2.5.dp.toPx()
        drawRoundRect(
            color = color.copy(alpha = (alpha * strength).coerceIn(0f, 1f)),
            topLeft = Offset(-grow, -grow),
            size = Size(size.width + 2 * grow, size.height + 2 * grow),
            cornerRadius = CornerRadius(r + grow, r + grow),
            style = Stroke(width = 2.5.dp.toPx()),
        )
    }
}

private fun dim(color: Color, factor: Float) = Color(color.red * factor, color.green * factor, color.blue * factor, color.alpha)

// ------------------------------------------------------------------------------------------------
// The head's state: the fold-under, the layout, and a drag in progress
// ------------------------------------------------------------------------------------------------

/** Where a dragged chip comes from: a group of the fold-under, the row, or a group heading. */
private const val ZONE_ROW = "\u0000row"
private const val ZONE_HEADING = "\u0000heading"

class FilterHeadState internal constructor(private val context: Context, val screen: String) {
    var open by mutableStateOf(FilterHeadStore.isOpen(context, screen))
        // Set from outside by a preview only, which cannot write settings; the app goes through [toggle].
        internal set
    var wide by mutableStateOf(FilterHeadStore.isWide(context, screen))
        private set

    fun toggle() {
        open = !open
        FilterHeadStore.setOpen(context, screen, open)
    }

    fun setWideTo(value: Boolean) {
        wide = value
        FilterHeadStore.setWide(context, screen, value)
    }

    /** The layout as stored, or as it stands while a drag rearranges it. */
    internal var layout by mutableStateOf(FilterLayout.read(ThemeStore.state.value.filterLayout, screen))

    // A drag in progress.
    internal var dragKey by mutableStateOf<String?>(null)
    internal var dragZone by mutableStateOf<String?>(null)
    internal var pointer by mutableStateOf(Offset.Zero)
    private var grab = Offset.Zero
    private var startPointer = Offset.Zero
    internal var ghost by mutableStateOf<FilterItem?>(null)
    internal var ghostHeading by mutableStateOf<FilterGroup?>(null)
    internal val bounds = mutableStateMapOf<String, Rect>()
    internal var rowBounds by mutableStateOf(Rect.Zero)
    internal var help by mutableStateOf<FilterItem?>(null)
    internal var helpHeading by mutableStateOf<FilterGroup?>(null)

    /** Chip keys of each group as shown now, and the pinned keys — set by the composables. */
    internal val shownItems = mutableMapOf<String, List<String>>()
    internal var shownGroups: List<String> = emptyList()

    internal fun boundsKey(zone: String, key: String) = "$zone|$key"

    internal fun start(zone: String, key: String, localOffset: Offset, item: FilterItem?, heading: FilterGroup?) {
        val b = bounds[boundsKey(zone, key)] ?: return
        dragZone = zone
        dragKey = key
        grab = localOffset
        pointer = b.topLeft + localOffset
        startPointer = pointer
        ghost = item
        ghostHeading = heading
    }

    internal fun move(by: Offset) {
        val key = dragKey ?: return
        val zone = dragZone ?: return
        pointer += by
        when (zone) {
            ZONE_HEADING -> {
                // Group lines: by the pointer's height among the other headings' centres.
                val order = shownGroups.filter { it != FilterLayout.LAST_GROUP }
                val others = order.filter { it != key }
                val index = others.count { other -> (bounds[boundsKey(ZONE_HEADING, other)]?.center?.y ?: Float.MAX_VALUE) < pointer.y }
                val next = FilterLayout.moved(order, key, index)
                if (next != layout.groups) layout = layout.copy(groups = next)
            }
            ZONE_ROW -> {
                if (!rowBounds.inflate(24f).contains(pointer)) return
                val others = layout.pins.filter { it != key }
                val index = others.count { other -> (bounds[boundsKey(ZONE_ROW, other)]?.center?.x ?: Float.MAX_VALUE) < pointer.x }
                val next = FilterLayout.moved(layout.pins, key, index)
                if (next != layout.pins) layout = layout.copy(pins = next)
            }
            else -> {
                // Within its own group only: the others make room under the finger.
                if (rowBounds.contains(pointer)) return
                val order = shownItems[zone] ?: return
                val movable = order.filter { k -> k != key && bounds[boundsKey(zone, k)] != null && !isFixed(zone, k) }
                val index = movable.count { other ->
                    val c = bounds[boundsKey(zone, other)]!!
                    c.bottom < pointer.y || (c.top <= pointer.y && c.center.x < pointer.x)
                }
                val free = order.filter { !isFixed(zone, it) }
                val next = FilterLayout.moved(free, key, index)
                if (next != (layout.items[zone] ?: emptyList<String>()).let { stored -> FilterLayout.arrange(free, stored, { it }) }) {
                    layout = layout.copy(items = layout.items + (zone to next))
                }
            }
        }
    }

    internal val fixedKeys = mutableMapOf<String, Set<String>>()
    private fun isFixed(zone: String, key: String) = key in (fixedKeys[zone] ?: emptySet())

    internal fun end(density: Float) {
        val key = dragKey ?: return
        val zone = dragZone ?: return
        val moved = (pointer - startPointer).getDistance() > 12f * density
        if (!moved) {
            // Held and let go: it says what it does.
            if (zone == ZONE_HEADING) helpHeading = ghostHeading else help = ghost
        } else when (zone) {
            ZONE_ROW -> if (!rowBounds.inflate(24f * density).contains(pointer)) {
                layout = layout.copy(pins = layout.pins - key) // carried back down: unpinned
            }
            ZONE_HEADING -> Unit
            else -> if (rowBounds.inflate(12f * density).contains(pointer) && ghost?.fixed != true) {
                // Carried up into the row: pinned, where it was dropped among the pins.
                val others = layout.pins.filter { it != key }
                val index = others.count { other -> (bounds[boundsKey(ZONE_ROW, other)]?.center?.x ?: Float.MAX_VALUE) < pointer.x }
                layout = layout.copy(pins = FilterLayout.moved(layout.pins, key, index))
            }
        }
        dragKey = null
        dragZone = null
        ghost = null
        ghostHeading = null
        if (moved) save()
    }

    /**
     * A tap on [item]. The chip sees the lifting finger before the drag does: one that was held with a still
     * finger and never moved says what it does, and its filter is not switched.
     */
    internal fun tapped(item: FilterItem) {
        if (dragKey == null) item.onToggle() else { val held = ghost; cancel(); help = held }
    }

    internal fun cancel() {
        dragKey = null
        dragZone = null
        ghost = null
        ghostHeading = null
        layout = FilterLayout.read(ThemeStore.state.value.filterLayout, screen)
    }

    private fun save() {
        val l = layout
        ThemeStore.update { it.copy(filterLayout = FilterLayout.write(it.filterLayout, screen, l)) }
    }

    /** Pick up a reset made elsewhere (Maintenance → “Reset filter order”). */
    internal fun reload(encoded: String) {
        if (dragKey == null) layout = FilterLayout.read(encoded, screen)
    }
}

/** The head's state for [screen]: fold-under, order and pins, drag. */
@Composable
fun rememberFilterHead(screen: String): FilterHeadState {
    val context = LocalContext.current.applicationContext
    val head = remember(screen) { FilterHeadState(context, screen) }
    val prefs by ThemeStore.state.collectAsState()
    androidx.compose.runtime.LaunchedEffect(prefs.filterLayout) { head.reload(prefs.filterLayout) }
    return head
}

/** Hold, carry, let go — on a chip ([zone] = its group or the row) or a group heading. */
private fun Modifier.draggableFilter(
    head: FilterHeadState,
    zone: String,
    key: String,
    item: FilterItem?,
    heading: FilterGroup?,
    density: Float,
    onHold: () -> Unit,
): Modifier = this
    .onGloballyPositioned { head.bounds[head.boundsKey(zone, key)] = it.boundsInWindow() }
    .pointerInput(zone, key) {
        detectDragGesturesAfterLongPress(
            onDragStart = { offset -> onHold(); head.start(zone, key, offset, item, heading) },
            onDrag = { change, amount -> change.consume(); head.move(amount) },
            onDragEnd = { head.end(density) },
            onDragCancel = { head.cancel() },
        )
    }
    .alpha(if (head.dragKey == key && head.dragZone == zone) 0.25f else 1f)

// ------------------------------------------------------------------------------------------------
// The parts
// ------------------------------------------------------------------------------------------------

/**
 * The search field, always visible. Inside it at the right: the count (found bold, total dim) and,
 * while anything is on, a small ✕ that clears every filter. Its own ✕ empties the text only.
 */
@Composable
fun FilterSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    hint: String,
    found: Int,
    total: Int?,
    anythingOn: Boolean,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = measures()
    val accent = role(UiRole.FILTER_ON)
    val countColor = role(UiRole.FILTER_COUNT)
    val text = MaterialTheme.colorScheme.onSurface
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .border(BorderStroke(m.thin, role(UiRole.FILTER_OFF)), RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f).padding(vertical = 12.dp)) {
            if (query.isEmpty()) {
                Text(hint, color = text.copy(alpha = 0.55f), style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = text),
                cursorBrush = SolidColor(accent),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = hint },
            )
        }
        if (query.isNotEmpty()) {
            Icon(
                Icons.Filled.Close,
                contentDescription = tr("Empty the search field"),
                tint = text.copy(alpha = 0.7f),
                modifier = Modifier.size(32.dp).clip(CircleShape).clickable { onQueryChange("") }.padding(6.dp),
            )
        }
        if (anythingOn) {
            Icon(
                Icons.Filled.Close,
                contentDescription = tr("Clear every filter"),
                tint = accent,
                modifier = Modifier.size(32.dp).clip(CircleShape).clickable(onClick = onClearAll).padding(7.dp),
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = countColor)) { append(found.toString()) }
                if (total != null) withStyle(SpanStyle(color = text.copy(alpha = 0.55f))) { append(" / $total") }
            },
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}

/**
 * The share bar: one rounded segment per state, as wide as its share, at least wide enough to hit.
 * A tap chooses that state, a tap on the chosen one goes back to “All”; held, it shows the state's
 * name and count. The chosen segment is thicker and glows, the others dim.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FilterShareBar(
    states: List<FilterState>,
    chosen: String?,
    onChoose: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = measures()
    val shown = states.filter { it.count > 0 }
    if (shown.isEmpty()) return
    val total = shown.sumOf { it.count }.toFloat()
    var held by remember { mutableStateOf<String?>(null) }
    Box(modifier.fillMaxWidth()) {
        Layout(
            content = {
                shown.forEach { state ->
                    val isChosen = state.key == chosen
                    val colour = if (chosen != null && !isChosen) dim(state.color, m.dim) else state.color
                    Box(
                        Modifier
                            .height(maxOf(28.dp, m.barChosen + 12.dp))
                            .combinedClickable(
                                onClick = { onChoose(if (isChosen) null else state.key) },
                                onLongClick = { held = if (held == state.key) null else state.key },
                            )
                            .semantics {
                                contentDescription = "${state.label} ${state.count}"
                                stateDescription = if (isChosen) tr("chosen") else ""
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        val h = if (isChosen) m.barChosen else m.bar
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(h)
                                .glow(state.color, isChosen, h / 2, m.glow)
                                .clip(RoundedCornerShape(h / 2))
                                .background(colour),
                        )
                    }
                }
            },
        ) { measurables, constraints ->
            val gap = 4.dp.roundToPx()
            val least = 18.dp.roundToPx()
            val free = (constraints.maxWidth - gap * (shown.size - 1)).coerceAtLeast(least * shown.size)
            val widths = shown.map { (free * it.count / total).toInt().coerceAtLeast(least) }.toMutableList()
            val over = widths.sum() - free
            if (over > 0) {
                val big = widths.indices.maxBy { widths[it] }
                widths[big] = (widths[big] - over).coerceAtLeast(least)
            }
            val placeables = measurables.mapIndexed { i, mm -> mm.measure(constraints.copy(minWidth = widths[i], maxWidth = widths[i])) }
            val height = placeables.maxOf { it.height }
            layout(constraints.maxWidth, height) {
                var x = 0
                placeables.forEach { p -> p.place(x, 0); x += p.width + gap }
            }
        }
        val heldState = shown.firstOrNull { it.key == held }
        if (heldState != null) {
            Row(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(y = (-30).dp)
                    .background(MaterialTheme.colorScheme.background, RoundedCornerShape(14.dp))
                    .border(BorderStroke(m.thin, heldState.color), RoundedCornerShape(14.dp))
                    .clickable { held = null }
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(heldState.icon, contentDescription = null, tint = heldState.color, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("${heldState.label} ${heldState.count}", color = heldState.color, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

/** A filter chip, or a token in the row (with ✕). Outlined, never filled; on = thick, bold, glow. */
@Composable
fun FilterChip(
    label: String,
    color: Color,
    on: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    count: Int? = null,
    closable: Boolean = false,
) {
    val m = measures()
    val shape = RoundedCornerShape(50)
    val offFrame = role(UiRole.FILTER_OFF)
    val accent = role(UiRole.FILTER_ON)
    val frame = when {
        on -> color
        color == accent -> offFrame
        else -> dim(color, 0.75f)
    }
    Row(
        modifier = modifier
            .heightIn(min = m.chip)
            .glow(color, on, m.chip / 2, m.glow)
            .clip(shape)
            .border(BorderStroke(if (on) m.thick else m.thin, frame), shape)
            .clickable(onClick = onClick)
            .semantics { stateDescription = if (on) tr("on") else tr("off") }
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
        }
        Text(
            label,
            color = if (on) color else MaterialTheme.colorScheme.onSurface,
            fontWeight = if (on) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 220.dp),
        )
        if (count != null) {
            Spacer(Modifier.width(8.dp))
            Box(Modifier.width(1.dp).height(14.dp).background(dim(color, 0.7f)))
            Spacer(Modifier.width(8.dp))
            Text(count.toString(), color = color, style = MaterialTheme.typography.labelMedium)
        }
        if (closable) {
            Spacer(Modifier.width(6.dp))
            Icon(Icons.Filled.Close, contentDescription = tr("Switch off"), tint = color, modifier = Modifier.size(14.dp))
        }
    }
}

/** The pinned items of [groups], in the order they were pinned. */
fun pinnedItems(head: FilterHeadState, groups: List<FilterGroup>): List<FilterItem> {
    val all = groups.flatMap { it.items }.associateBy { it.key }
    return head.layout.pins.mapNotNull { all[it] }.filter { !it.fixed }
}

/**
 * The filter row: in the middle only what is on, as tokens — or, when nothing is, the pinned
 * filters as thin chips (carried here from the fold-under; carried back down, unpinned), or the
 * words “No filter is on”; at the right the fold button, with the number of things that are on.
 */
@Composable
fun FilterRow(
    head: FilterHeadState,
    tokens: List<FilterItem>,
    groups: List<FilterGroup>,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current.density
    val haptic = LocalHapticFeedback.current
    val pinned = pinnedItems(head, groups)
    Row(
        modifier
            .fillMaxWidth()
            .onGloballyPositioned { head.rowBounds = it.boundsInWindow() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier.weight(1f).horizontalScroll(rememberScrollState()).padding(vertical = 6.dp, horizontal = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            when {
                tokens.isNotEmpty() -> tokens.forEach {
                    key(it.key) { FilterChip(it.label, it.color, on = true, onClick = it.onToggle, icon = it.icon, closable = true) }
                }
                pinned.isNotEmpty() -> pinned.forEach { item ->
                    key(item.key) {
                        FilterChip(
                            item.label, item.color, on = false, onClick = { head.tapped(item) }, icon = item.icon, count = item.count,
                            modifier = Modifier.draggableFilter(head, ZONE_ROW, item.key, item, null, density) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                        )
                    }
                }
                else -> Text(
                    tr("No filter is on"),
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        FoldButton(open = head.open, badge = tokens.size, onClick = { head.toggle() })
    }
}

@Composable
private fun FoldButton(open: Boolean, badge: Int, onClick: () -> Unit) {
    val m = measures()
    val accent = role(UiRole.FILTER_ON)
    val badgeColor = role(UiRole.FILTER_BADGE)
    Box {
        Box(
            Modifier
                .size(40.dp)
                .glow(role(UiRole.FILTER_GLOW), open, 20.dp, m.glow)
                .clip(CircleShape)
                .border(BorderStroke(if (open) m.thick else m.thin, if (open) accent else role(UiRole.FILTER_OFF)), CircleShape)
                .clickable(onClick = onClick)
                .semantics { contentDescription = if (open) tr("Fold the filters") else tr("Unfold the filters") },
            contentAlignment = Alignment.Center,
        ) {
            Icon(if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null, tint = accent)
        }
        if (badge > 0) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp).size(m.badge)
                    .background(badgeColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    badge.toString(),
                    color = if (badgeColor.red * 0.299f + badgeColor.green * 0.587f + badgeColor.blue * 0.114f > 0.5f) Color.Black else Color.White,
                    fontSize = (m.badge.value * 0.6f).sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

/**
 * What the fold button opens, in place under the row: one line per group (sideways scrolling, or
 * wrapped when “All” is chosen at the foot), one dim line of help and “Clear”. Chips and headings
 * are dragged as [FilterHeadState] says.
 */
@Composable
fun FilterFoldUnder(
    head: FilterHeadState,
    groups: List<FilterGroup>,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val m = measures()
    val accent = role(UiRole.FILTER_ON)
    val density = LocalDensity.current.density
    val haptic = LocalHapticFeedback.current
    val wide = head.wide
    val arranged = FilterLayout.arrange(groups, head.layout.groups, { it.key }, fixedLast = { it.key == FilterLayout.LAST_GROUP })
    head.shownGroups = arranged.map { it.key }
    Column(
        modifier
            .fillMaxWidth()
            .border(BorderStroke(m.thin, role(UiRole.FILTER_OFF)), RoundedCornerShape(14.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        arranged.forEach { group ->
            key(group.key) {
                val items = FilterLayout.arrange(group.items, head.layout.items[group.key].orEmpty(), { it.key }, fixedFirst = { it.fixed })
                head.shownItems[group.key] = items.map { it.key }
                head.fixedKeys[group.key] = items.filter { it.fixed }.map { it.key }.toSet()
                Row(verticalAlignment = if (wide) Alignment.Top else Alignment.CenterVertically) {
                    val headingFixed = group.key == FilterLayout.LAST_GROUP
                    Row(
                        Modifier
                            .width(96.dp)
                            .padding(top = if (wide) 8.dp else 0.dp)
                            .let {
                                if (headingFixed) it.onGloballyPositioned { c -> head.bounds[head.boundsKey(ZONE_HEADING, group.key)] = c.boundsInWindow() }
                                else it.draggableFilter(head, ZONE_HEADING, group.key, null, group, density) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(group.icon, contentDescription = null, tint = group.color, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(group.name, color = group.color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge, maxLines = 2)
                    }
                    val chip: @Composable (FilterItem) -> Unit = { item ->
                        key(item.key) {
                            FilterChip(
                                item.label, item.color, item.on, { head.tapped(item) }, icon = item.icon, count = item.count,
                                modifier = if (item.fixed) Modifier.onGloballyPositioned { c ->
                                    head.bounds[head.boundsKey(group.key, item.key)] = c.boundsInWindow()
                                } else Modifier.draggableFilter(head, group.key, item.key, item, null, density) {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                },
                            )
                        }
                    }
                    if (wide) {
                        FlowRow(
                            Modifier.weight(1f).padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) { items.forEach { chip(it) } }
                    } else {
                        Row(
                            Modifier.weight(1f).horizontalScroll(rememberScrollState()).padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) { items.forEach { chip(it) } }
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            FilterChip(
                if (wide) tr("Less") else tr("All"), accent, on = false, onClick = { head.setWideTo(!wide) },
                icon = if (wide) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            )
            Text(
                tr("Hold a chip and drag it: rearrange, or pin it up in the row."),
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                maxLines = 2,
            )
            FilterChip(tr("Clear"), accent, on = false, onClick = onClear, icon = Icons.Filled.Close)
        }
    }
}

/**
 * What floats under the finger while a chip or heading is carried, and the “what it does” dialog
 * of one that was held and let go. Placed last in the screen's outermost [Box], so it is drawn
 * above everything; [onOpenUiPage] is the dialog's way to the UI page, when the screen has one.
 */
@Composable
fun BoxScope.FilterDragLayer(head: FilterHeadState, onOpenUiPage: (() -> Unit)? = null) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    Box(Modifier.matchParentSize().onGloballyPositioned { origin = it.boundsInWindow().topLeft })
    val item = head.ghost
    val heading = head.ghostHeading
    if (head.dragKey != null && (item != null || heading != null)) {
        val at = head.pointer - origin
        Box(Modifier.offset { IntOffset((at.x - 40.dp.toPx()).roundToInt(), (at.y - 24.dp.toPx()).roundToInt()) }) {
            if (item != null) {
                FilterChip(item.label, item.color, on = true, onClick = {}, icon = item.icon, count = item.count)
            } else if (heading != null) {
                FilterChip(heading.name, heading.color, on = true, onClick = {}, icon = heading.icon)
            }
        }
    }
    val help = head.help
    val helpHeading = head.helpHeading
    if (help != null || helpHeading != null) {
        val dismiss = { head.help = null; head.helpHeading = null }
        AlertDialog(
            onDismissRequest = dismiss,
            title = { Text(help?.label ?: helpHeading!!.name) },
            text = {
                Text(
                    if (help != null) {
                        (help.note?.let { "$it\n\n" } ?: "") +
                            tr("A tap switches it on or off. Hold it and carry it to move it within its line, or up into the row to pin it there; carried back down from the row, it is unpinned.")
                    } else {
                        tr("A group of filters. Hold its name and carry it up or down to move the whole line.")
                    },
                )
            },
            confirmButton = {
                if (onOpenUiPage != null) {
                    OutlinedButton(onClick = { dismiss(); onOpenUiPage() }) { Text(tr("UI page")) }
                }
            },
            dismissButton = {
                OutlinedButton(onClick = dismiss) { Text(tr("OK")) }
            },
        )
    }
}
