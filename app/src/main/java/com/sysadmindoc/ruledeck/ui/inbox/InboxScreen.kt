package com.sysadmindoc.ruledeck.ui.inbox

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.inbox.InboxChild
import com.sysadmindoc.ruledeck.core.inbox.InboxEntry
import com.sysadmindoc.ruledeck.core.inbox.InboxItem
import com.sysadmindoc.ruledeck.core.inbox.InboxKind
import com.sysadmindoc.ruledeck.core.inbox.InboxLink
import com.sysadmindoc.ruledeck.core.inbox.InboxModel
import com.sysadmindoc.ruledeck.core.inbox.InboxSection
import com.sysadmindoc.ruledeck.core.inbox.MemoWave
import com.sysadmindoc.ruledeck.core.notifications.KanjiNumber
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.i18n.trc
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import com.sysadmindoc.ruledeck.ui.components.destructiveButtonColors
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle as DateTextStyle
import java.util.Locale
import kotlin.math.roundToInt

/** The two ways the section is drawn. */
enum class InboxView { ROWS, OUTLINE }

private val CLOCK: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
private val STAMP: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
private val CARD = RoundedCornerShape(14.dp)
private val PILL = RoundedCornerShape(50)

// What an entry is shows in its colour. These are data colours and stay literals, as the chart
// colours do: a theme must not make a memo look like a link.
private val MEMO = Color(0xFF00C8FF)
private val LINK = Color(0xFF00E676)
private val NOTE = Color(0xFFFF4DFF)
private val TEXT = Color(0xFFFF8000)
private val LEVEL3 = Color(0xFF00E676)

private fun InboxKind.colour(): Color = when (this) {
    InboxKind.MEMO -> MEMO
    InboxKind.LINK -> LINK
    InboxKind.TEXT -> TEXT
    InboxKind.NOTE -> NOTE
}

private fun InboxKind.label(): String = when (this) {
    InboxKind.MEMO -> tr("Voice memo")
    InboxKind.LINK -> tr("Link")
    InboxKind.TEXT -> trc("inbox", "Text")
    InboxKind.NOTE -> trc("inbox", "Note")
}

/** The tags worth showing: every entry filed into 受信箱 carries that tag, which says nothing here. */
private val InboxEntry.shownTags: List<String> get() = tags.filterNot { it == "受信箱" }

/** What a memo's text is: Emacs's transcription as heard, one that was corrected, or none yet. */
private fun transcriptLabel(entry: InboxEntry): String? = when {
    entry.audio.isEmpty() -> null
    entry.transcript == "corrected" -> tr("corrected")
    entry.transcript == "uncorrected" -> tr("uncorrected")
    else -> tr("awaiting text")
}

/**
 * 受信箱 as it is drawn — no Emacs and no files, so a preview can show it.
 *
 * [section] is null until Emacs has answered once. [busy] says that a call is on its way; [notice]
 * is what went wrong with the last one. The window keeps what is folded, what is open and what is
 * being edited; everything that changes the file leaves through the callbacks.
 */
@Composable
fun InboxContent(
    title: String,
    section: InboxSection?,
    view: InboxView,
    busy: Boolean,
    notice: String,
    waveOf: (String) -> MemoWave?,
    onView: (InboxView) -> Unit,
    onClose: () -> Unit,
    onRefresh: () -> Unit,
    onPlay: (InboxEntry) -> Unit,
    onLink: (String) -> Unit,
    onSave: (entry: InboxEntry, title: String?, text: String?) -> Unit,
    onDelete: (InboxEntry) -> Unit,
    zone: ZoneId = ZoneId.systemDefault(),
    today: LocalDate = LocalDate.now(zone),
    initialOpen: Int = -1,
    initialEditing: Int = -1,
    textSp: Float = InboxText.DEFAULT_SP,
    onTextSp: (Float) -> Unit = {},
) {
    val accent = MaterialTheme.colorScheme.primary
    val entries = section?.entries.orEmpty()
    var query by remember { mutableStateOf("") }
    // Open and edited entries are remembered by their place in the file: Emacs's key of an entry
    // changes with every edit, its place does not.
    var open by remember { mutableIntStateOf(initialOpen) }
    var editing by remember { mutableIntStateOf(initialEditing) }
    if (open >= entries.size) open = -1
    // The size of the letters in both lists. Two fingers change it; every line, pill and icon follows,
    // so the lines stay as high as their letters at any size.
    var sp by remember(textSp) { mutableFloatStateOf(textSp.coerceIn(InboxText.MIN_SP, InboxText.MAX_SP)) }
    val tight = rememberTight(sp)
    val pinch = Modifier.pinch(get = { sp }, set = { sp = it }, done = { onTextSp(sp) })
    if (editing >= entries.size) editing = -1

    Box(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(8.dp)
            .clip(RoundedCornerShape(28.dp))
            .border(2.dp, accent, RoundedCornerShape(28.dp)),
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Image(painterResource(R.drawable.enso), contentDescription = null, modifier = Modifier.size(38.dp))
                Text(title, fontSize = 22.sp, fontWeight = FontWeight.Black, color = accent, maxLines = 1, softWrap = false)
                if (entries.isNotEmpty()) {
                    Text(
                        KanjiNumber.format(entries.size),
                        color = accent, fontWeight = FontWeight.Black, fontSize = 16.sp, maxLines = 1,
                        modifier = Modifier.border(3.dp, accent, PILL).padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
                Spacer(Modifier.weight(1f))
                // The pill names the view it changes to.
                if (view == InboxView.ROWS) SmallPill(trc("inbox", "Outline"), Icons.Filled.AccountTree, role(UiRole.SECTION_FRAME)) { onView(InboxView.OUTLINE) }
                else SmallPill(tr("Rows"), Icons.AutoMirrored.Filled.FormatListBulleted, role(UiRole.SECTION_FRAME)) { onView(InboxView.ROWS) }
                SmallPill(tr("Close"), Icons.Filled.Close, role(UiRole.ICON_VIEW), onClick = onClose)
            }

            if (notice.isNotEmpty()) {
                Row(
                    Modifier.fillMaxWidth().border(1.25.dp, role(UiRole.DELETE), CARD).padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(notice, color = role(UiRole.DELETE), fontSize = 13.sp, lineHeight = 17.sp, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    SmallPill(tr("Try again"), onClick = onRefresh)
                }
            } else if (busy && section != null) {
                Text(tr("Waiting for Emacs…"), color = accent, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            if (section == null) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(R.drawable.enso), contentDescription = null, modifier = Modifier.size(200.dp))
                    Spacer(Modifier.height(16.dp))
                    if (busy) {
                        Text(tr("Asking Emacs…"), color = accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            tr("Emacs is started in the background when it is not running. That can take a while."),
                            color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, lineHeight = 18.sp,
                            modifier = Modifier.padding(horizontal = 24.dp),
                        )
                    }
                }
                return@Column
            }

            if (view == InboxView.ROWS) SearchField(query, accent) { query = it }
            val shown = remember(entries, query, view) {
                entries.withIndex().filter { view == InboxView.OUTLINE || InboxModel.matches(it.value, query) }
            }
            if (shown.isEmpty()) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Image(painterResource(R.drawable.enso), contentDescription = null, modifier = Modifier.size(200.dp))
                    Spacer(Modifier.height(16.dp))
                    Text(
                        if (entries.isEmpty()) tr("The inbox is empty") else tr("Nothing matches"),
                        color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp,
                    )
                }
                return@Column
            }

            if (view == InboxView.ROWS) {
                val place = remember(shown) { shown.associate { it.value.key to it.index } }
                val items = remember(shown, zone) { InboxModel.items(shown.map { it.value }, zone) }
                LazyColumn(pinch, contentPadding = PaddingValues(bottom = 12.dp)) {
                    itemsIndexed(items, key = { i, item -> if (item is InboxItem.Entry) "e" + item.entry.key else "d$i" }) { i, item ->
                        when (item) {
                            is InboxItem.Day -> DayHeading(item.day, today, tight, first = i == 0)
                            is InboxItem.Entry -> {
                                val at = place[item.entry.key] ?: -1
                                if (at == open) {
                                    OpenEntry(
                                        entry = item.entry, zone = zone, wave = waveOf(item.entry.audio), t = tight,
                                        onFold = { open = -1 }, onPlay = onPlay, onLink = onLink,
                                        onEdit = { editing = at }, onDelete = onDelete,
                                    )
                                } else {
                                    ClosedRow(item.entry, zone, tight, onPlay = onPlay, onDelete = onDelete) { open = at }
                                }
                            }
                        }
                    }
                }
            } else {
                Outline(
                    entries = entries, zone = zone, waveOf = waveOf, t = tight, modifier = pinch,
                    onPlay = onPlay, onLink = onLink, onEdit = { editing = it }, onDelete = onDelete,
                )
            }
        }

        entries.getOrNull(editing)?.let { entry ->
            EditSheet(
                entry = entry, zone = zone, wave = waveOf(entry.audio), busy = busy,
                onPlay = onPlay,
                onSave = { t, x -> editing = -1; onSave(entry, t, x) },
                onCancel = { editing = -1 },
                onDelete = { editing = -1; onDelete(entry) },
            )
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Rows: one line per entry, one of them open.

/** A day: bold, underlined as wide as its words, with some room above it — but none above the first. */
@Composable
private fun DayHeading(day: LocalDate?, today: LocalDate, t: Tight, first: Boolean) {
    val accent = MaterialTheme.colorScheme.primary
    val name = when (day) {
        null -> tr("No date")
        today -> tr("Today") + " · " + DATE.format(day)
        today.minusDays(1) -> tr("Yesterday") + " · " + DATE.format(day)
        else -> DATE.format(day)
    }
    val text = if (day == null) name else name + " " + day.dayOfWeek.getDisplayName(DateTextStyle.SHORT, Locale.getDefault())
    Row(Modifier.padding(top = if (first) 0.dp else DAY_GAP)) {
        Row(
            Modifier.height(t.lineDp).drawBehind {
                val w = 2.dp.toPx()
                drawLine(accent, Offset(0f, size.height - w / 2), Offset(size.width, size.height - w / 2), w)
            },
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(t.gap),
        ) {
            TIcon(Icons.Filled.CalendarToday, role(UiRole.SECTION_REACH), t)
            TText(text, accent, t, weight = FontWeight.Black)
        }
    }
}

@Composable
private fun ClosedRow(entry: InboxEntry, zone: ZoneId, t: Tight, onPlay: (InboxEntry) -> Unit, onDelete: (InboxEntry) -> Unit, onOpen: () -> Unit) {
    val line = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = t.lineDp)
            .clickable(onClick = onOpen)
            .drawBehind { drawLine(line, Offset(0f, size.height), Offset(size.width, size.height), 1f) },
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(t.gap),
    ) {
        TIcon(entry.kind.icon(), entry.kind.colour(), t)
        if (entry.todo.isNotEmpty()) TText(entry.todo, NOTE, t, weight = FontWeight.Bold)
        TText(entry.title, MaterialTheme.colorScheme.onSurface, t, modifier = Modifier.weight(1f))
        StateSign(entry, t)
        if (entry.entered > 0) {
            TText(CLOCK.format(Instant.ofEpochSecond(entry.entered).atZone(zone)), MaterialTheme.colorScheme.onSurfaceVariant, t, small = true)
        }
        if (entry.audio.isNotEmpty()) TPill(Icons.Filled.PlayArrow, role(UiRole.ICON_CONNECT), tr("Play"), t) { onPlay(entry) }
        TPill(Icons.Filled.Delete, role(UiRole.DELETE), tr("Delete"), t, red = true) { onDelete(entry) }
    }
}

@Composable
private fun OpenEntry(
    entry: InboxEntry,
    zone: ZoneId,
    wave: MemoWave?,
    t: Tight,
    onFold: () -> Unit,
    onPlay: (InboxEntry) -> Unit,
    onLink: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: (InboxEntry) -> Unit,
) {
    val colour = entry.kind.colour()
    val ink = MaterialTheme.colorScheme.onSurface
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    val shape = RoundedCornerShape(t.dp(0.7f))
    Column(Modifier.fillMaxWidth().border(1.5.dp, colour, shape).padding(horizontal = t.dp(0.5f))) {
        TRow(t, Modifier.fillMaxWidth().clickable(onClick = onFold)) {
            TIcon(Icons.Filled.ExpandMore, colour, t)
            TIcon(entry.kind.icon(), colour, t)
            TText(entry.kind.label(), colour, t, weight = FontWeight.Bold)
            StateSign(entry, t)
            if (entry.todo.isNotEmpty()) TText(entry.todo, NOTE, t, weight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            if (entry.entered > 0) {
                TText(CLOCK.format(Instant.ofEpochSecond(entry.entered).atZone(zone)), MaterialTheme.colorScheme.primary, t, weight = FontWeight.Bold, small = true)
            }
        }
        TText(entry.title, MaterialTheme.colorScheme.primary, t, weight = FontWeight.Bold, maxLines = 4)
        TRow(t, Modifier.fillMaxWidth()) {
            if (entry.audio.isNotEmpty()) {
                TPill(Icons.Filled.PlayArrow, role(UiRole.ICON_CONNECT), tr("Play"), t, main = true) { onPlay(entry) }
                TWave(wave, colour, t)
            }
            Spacer(Modifier.weight(1f))
            TPill(Icons.Filled.Edit, role(UiRole.ICON_MESSAGE), tr("Edit"), t, onClick = onEdit)
            TPill(Icons.Filled.Delete, role(UiRole.DELETE), tr("Delete"), t, red = true) { onDelete(entry) }
        }
        if (entry.text.isNotBlank()) TText(entry.text, ink, t, weight = FontWeight.Bold, maxLines = Int.MAX_VALUE)
        TLinks(entry.links, t, onLink)
        entry.ownChildren.forEachIndexed { i, child -> OutlineChild(child, "open/$i", remember { mutableStateMapOf() }, t, onLink) }
        TRow(t) {
            if (entry.entered > 0) {
                TIcon(Icons.Filled.Schedule, dim, t, small = true)
                TText(STAMP.format(Instant.ofEpochSecond(entry.entered).atZone(zone)), dim, t, small = true)
            }
            if (entry.audio.isNotEmpty() && !t.bare) {
                TIcon(Icons.Filled.MusicNote, dim, t, small = true)
                TText(entry.audio.substringAfterLast('/'), dim, t, small = true, modifier = Modifier.weight(1f, fill = false))
            }
            Tags(entry, t)
        }
    }
}

/** 再生, the loudness of the recording along its length, how long it is, and what stands at its [end]. */
@Composable
private fun PlayerRow(wave: MemoWave?, colour: Color, big: Boolean = false, end: (@Composable () -> Unit)? = null, onPlay: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Button(
            onClick = onPlay,
            contentPadding = PaddingValues(horizontal = if (big) 18.dp else 12.dp, vertical = if (big) 8.dp else 4.dp),
            modifier = Modifier.heightIn(min = if (big) 44.dp else 34.dp),
        ) { Text("▶ " + tr("Play"), fontSize = if (big) 16.sp else 13.sp) }
        Wave(wave?.peaks.orEmpty(), colour, Modifier.weight(1f).height(if (big) 40.dp else 26.dp))
        val length = InboxModel.clock(wave?.millis ?: 0)
        if (length.isNotEmpty()) Text(length, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        end?.invoke()
    }
}

/** One bar per step of the recording. Nothing is drawn for a recording that could not be read. */
@Composable
private fun Wave(peaks: List<Float>, colour: Color, modifier: Modifier, barWidth: Dp = 3.dp, gapWidth: Dp = 2.dp) {
    Box(
        modifier.drawBehind {
            if (peaks.isEmpty()) return@drawBehind
            val bar = barWidth.toPx()
            val gap = gapWidth.toPx()
            val fit = ((size.width + gap) / (bar + gap)).toInt().coerceAtMost(peaks.size)
            for (i in 0 until fit) {
                val h = (size.height * peaks[i].coerceIn(0.08f, 1f))
                drawRoundRect(
                    colour, topLeft = Offset(i * (bar + gap), (size.height - h) / 2), size = Size(bar, h),
                    cornerRadius = CornerRadius(bar / 2),
                )
            }
        },
    )
}

// ---------------------------------------------------------------------------------------------
// The outline: every record with all it holds, in a frame of its kind's colour.

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Outline(
    entries: List<InboxEntry>,
    zone: ZoneId,
    waveOf: (String) -> MemoWave?,
    t: Tight,
    modifier: Modifier,
    onPlay: (InboxEntry) -> Unit,
    onLink: (String) -> Unit,
    onEdit: (Int) -> Unit,
    onDelete: (InboxEntry) -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    // Folded headings, by their place: "3" is the fourth entry, "3/0/1" a sublevel of it.
    val folded = remember { mutableStateMapOf<String, Boolean>() }
    LazyColumn(modifier, contentPadding = PaddingValues(bottom = 12.dp)) {
        itemsIndexed(entries, key = { _, e -> e.key }) { index, entry ->
            val path = "$index"
            val isFolded = folded[path] == true
            val colour = entry.kind.colour()
            val shape = RoundedCornerShape(t.dp(0.55f))
            // Every record stands in a frame of its kind's colour, so that two of them never read as one.
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(top = if (index == 0) 0.dp else RECORD_GAP)
                    .border(1.5.dp, colour, shape)
                    .clip(shape)
                    .padding(horizontal = t.dp(0.35f)),
            ) {
                Swipe(onDelete = { onDelete(entry) }) {
                    TRow(
                        t,
                        Modifier.fillMaxWidth().combinedClickable(onClick = { folded[path] = !isFolded }, onLongClick = { onEdit(index) }),
                    ) {
                        TIcon(entry.kind.icon(), colour, t)
                        if (entry.todo.isNotEmpty()) TText(entry.todo, NOTE, t, weight = FontWeight.Bold, mono = true)
                        TText(entry.title, MEMO, t, weight = FontWeight.Bold, mono = true, maxLines = if (isFolded || entry.text.isNotBlank()) 1 else 4, modifier = Modifier.weight(1f))
                        StateSign(entry, t)
                        Tags(entry, t)
                        if (entry.entered > 0 && !t.bare) {
                            TText(STAMP.format(Instant.ofEpochSecond(entry.entered).atZone(zone)), dim, t, mono = true, small = true)
                        }
                        // 編集 and 削除 stand on the heading line of an open record, never on a line of their own.
                        if (!isFolded) {
                            TPill(Icons.Filled.Edit, role(UiRole.ICON_MESSAGE), tr("Edit"), t) { onEdit(index) }
                            TPill(Icons.Filled.Delete, role(UiRole.DELETE), tr("Delete"), t, red = true) { onDelete(entry) }
                        }
                        TIcon(if (isFolded) Icons.Filled.ChevronRight else Icons.Filled.ExpandMore, accent, t)
                    }
                }
                if (!isFolded) {
                    val hasBody = entry.audio.isNotEmpty() || entry.text.isNotBlank() || entry.links.isNotEmpty() || entry.ownChildren.isNotEmpty()
                    if (hasBody) {
                        Column(Modifier.ruled(colour, t)) {
                            if (entry.audio.isNotEmpty()) {
                                TRow(t) {
                                    TPill(Icons.Filled.PlayArrow, role(UiRole.ICON_CONNECT), tr("Play"), t, main = true) { onPlay(entry) }
                                    TWave(waveOf(entry.audio), MEMO, t)
                                }
                            }
                            // A memo's text stands right under its wave; whether it was corrected is the
                            // sign on the heading line, not a subheading (白い熊, 2027-01-01).
                            if (entry.text.isNotBlank()) {
                                TText(entry.text, MaterialTheme.colorScheme.onSurface, t, weight = FontWeight.Bold, mono = true, maxLines = Int.MAX_VALUE)
                            }
                            TLinks(entry.links, t, onLink, mono = true)
                            entry.ownChildren.forEachIndexed { i, child -> OutlineChild(child, "$path/$i", folded, t, onLink, mono = true) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutlineChild(child: InboxChild, path: String, folded: MutableMap<String, Boolean>, t: Tight, onLink: (String) -> Unit, mono: Boolean = false) {
    val isFolded = folded[path] == true
    Column {
        TRow(t, Modifier.fillMaxWidth().clickable { folded[path] = !isFolded }) {
            TIcon(if (isFolded) Icons.Filled.ChevronRight else Icons.Filled.ExpandMore, LEVEL3, t)
            TText(
                listOf(child.todo, child.title).filter { it.isNotEmpty() }.joinToString(" "),
                LEVEL3, t, weight = FontWeight.Bold, mono = mono, modifier = Modifier.weight(1f),
            )
        }
        if (!isFolded && (child.text.isNotBlank() || child.links.isNotEmpty() || child.children.isNotEmpty())) {
            Column(Modifier.ruled(LEVEL3, t)) {
                if (child.text.isNotBlank()) TText(child.text, MaterialTheme.colorScheme.onSurface, t, weight = FontWeight.Bold, mono = mono, maxLines = Int.MAX_VALUE)
                TLinks(child.links, t, onLink, mono = mono)
                child.children.forEachIndexed { i, c -> OutlineChild(c, "$path/$i", folded, t, onLink, mono) }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// The tight parts: everything in the two lists is measured from one size of letters.

/** The size of the letters in 受信箱's lists, kept from one opening to the next. */
object InboxText {
    const val DEFAULT_SP = 20f
    const val MIN_SP = 12f
    const val MAX_SP = 40f
    private const val PREFS = "ui_state"   // travels in the export with the other app settings
    private const val KEY = "inbox_text_sp"

    fun read(context: android.content.Context): Float =
        context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE).getFloat(KEY, DEFAULT_SP).coerceIn(MIN_SP, MAX_SP)

    fun write(context: android.content.Context, sp: Float) =
        context.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE).edit().putFloat(KEY, sp.coerceIn(MIN_SP, MAX_SP)).apply()
}

/** Room between two records of the outline, and above a day of the rows (白い熊, 2027-01-01: variants 1.3 and 2.1). */
private val RECORD_GAP = 3.dp
private val DAY_GAP = 12.dp

/** A line is 1.15 times its letters: as high as the letters themselves, with no room between two lines. */
private const val LINE = 1.15f

/** Every measure of the lists, from the size of the letters. [bare]: the folded screen, where pills lose their words. */
private class Tight(val sp: Float, val lineDp: Dp, private val unit: Dp, val bare: Boolean) {
    /** [factor] times the size of the letters, as a length. */
    fun dp(factor: Float): Dp = unit * factor
    val gap: Dp get() = dp(0.4f)
}

@Composable
private fun rememberTight(sp: Float): Tight {
    val density = LocalDensity.current
    val bare = LocalConfiguration.current.screenWidthDp < 600
    return remember(sp, density, bare) {
        with(density) { Tight(sp, (sp * LINE).sp.toDp(), sp.sp.toDp(), bare) }
    }
}

/** Two fingers moved apart or together change the size; one finger is left to the list. */
private fun Modifier.pinch(get: () -> Float, set: (Float) -> Unit, done: () -> Unit): Modifier = pointerInput(Unit) {
    awaitEachGesture {
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var pinched = false
        do {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.changes.count { it.pressed } >= 2) {
                val zoom = event.calculateZoom()
                if (zoom != 1f) {
                    set((get() * zoom).coerceIn(InboxText.MIN_SP, InboxText.MAX_SP))
                    pinched = true
                }
                event.changes.forEach { it.consume() }
            }
        } while (event.changes.any { it.pressed })
        if (pinched) done()
    }
}

/** The rule down the left of what belongs to a heading. */
private fun Modifier.ruled(colour: Color, t: Tight): Modifier = this
    .padding(start = t.dp(0.38f))
    .drawBehind { drawLine(colour, Offset(1.dp.toPx(), 0f), Offset(1.dp.toPx(), size.height), 2.dp.toPx()) }
    .padding(start = t.dp(0.6f))

@Composable
private fun TRow(t: Tight, modifier: Modifier = Modifier, content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit) {
    Row(
        modifier.heightIn(min = t.lineDp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(t.gap), content = content,
    )
}

@Composable
private fun TText(
    text: String, colour: Color, t: Tight, modifier: Modifier = Modifier,
    weight: FontWeight = FontWeight.Normal, mono: Boolean = false, small: Boolean = false, maxLines: Int = 1,
    decoration: TextDecoration? = null,
) {
    val size = if (small) t.sp * 0.75f else t.sp
    Text(
        text, modifier = modifier, color = colour, fontWeight = weight,
        fontFamily = if (mono) FontFamily.Monospace else null,
        fontSize = size.sp, lineHeight = (size * LINE).sp, textDecoration = decoration,
        maxLines = maxLines, overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun TIcon(icon: ImageVector, tint: Color, t: Tight, small: Boolean = false) {
    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(t.dp(if (small) 0.7f else 0.9f)))
}

/**
 * A pill exactly as high as a line of text, so that it never pushes two lines apart: the icon in
 * the colour of what it does, the frame and the words in the button roles. Never filled.
 */
@Composable
private fun TPill(icon: ImageVector, tint: Color, label: String, t: Tight, main: Boolean = false, red: Boolean = false, onClick: () -> Unit) {
    val frame = if (red) role(UiRole.DELETE) else role(if (main) UiRole.BUTTON_MAIN_FRAME else UiRole.BUTTON_FRAME)
    val ink = if (red) role(UiRole.DELETE) else role(if (main) UiRole.BUTTON_MAIN_LABEL else UiRole.BUTTON_LABEL)
    Row(
        Modifier
            .height(t.lineDp)
            .clip(PILL)
            .border(if (main) 2.5.dp else 1.25.dp, frame, PILL)
            .clickable(onClickLabel = label, onClick = onClick)
            .padding(horizontal = t.dp(0.45f)),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(t.dp(0.25f)),
    ) {
        Icon(icon, contentDescription = if (t.bare) label else null, tint = tint, modifier = Modifier.size(t.dp(0.78f)))
        if (!t.bare) {
            Text(
                label, color = ink, fontWeight = if (main) FontWeight.Bold else FontWeight.Normal,
                fontSize = (t.sp * 0.7f).sp, lineHeight = (t.sp * 0.7f * LINE).sp, maxLines = 1, softWrap = false,
            )
        }
    }
}

/** Whether a memo's text is as heard, was corrected, or has not come yet: a sign and a word, never a filled badge. */
@Composable
private fun StateSign(entry: InboxEntry, t: Tight) {
    val label = transcriptLabel(entry) ?: return
    val (icon, colour) = when (entry.transcript) {
        "corrected" -> Icons.Filled.Check to role(UiRole.ICON_CONNECT)
        "uncorrected" -> Icons.Filled.Edit to role(UiRole.ICON_SHARE)
        else -> Icons.Filled.HourglassEmpty to role(UiRole.SWITCH_OFF_FRAME)
    }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(t.dp(0.15f))) {
        Icon(icon, contentDescription = if (t.bare) label else null, tint = colour, modifier = Modifier.size(t.dp(0.7f)))
        if (!t.bare) TText(label, colour, t, weight = FontWeight.Bold, small = true)
    }
}

@Composable
private fun Tags(entry: InboxEntry, t: Tight) {
    if (entry.shownTags.isEmpty()) return
    val colour = role(UiRole.ICON_CONTACT)
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(t.dp(0.2f))) {
        TIcon(Icons.Filled.Sell, colour, t, small = true)
        TText(entry.shownTags.joinToString(" "), colour, t, weight = FontWeight.Bold, small = true)
    }
}

@Composable
private fun TLinks(links: List<InboxLink>, t: Tight, onLink: (String) -> Unit, mono: Boolean = false) {
    links.forEach { link ->
        TRow(t, Modifier.clickable { onLink(link.url) }) {
            TIcon(Icons.Filled.Link, LINK, t)
            TText(link.label, LINK, t, mono = mono, maxLines = 2, decoration = TextDecoration.Underline)
        }
    }
}

/** The wave and the length of a recording, in the size of the letters. */
@Composable
private fun TWave(wave: MemoWave?, colour: Color, t: Tight) {
    val peaks = wave?.peaks.orEmpty()
    val bar = t.dp(0.16f)
    val gap = t.dp(0.1f)
    if (peaks.isNotEmpty()) {
        val shown = peaks.size.coerceAtMost(if (t.bare) 18 else 40)
        Wave(peaks.take(shown), colour, Modifier.width((bar + gap) * shown).height(t.dp(0.95f)), bar, gap)
    }
    val length = InboxModel.clock(wave?.millis ?: 0)
    if (length.isNotEmpty()) TText(length, MaterialTheme.colorScheme.onSurfaceVariant, t, small = true)
}

private fun InboxKind.icon(): ImageVector = when (this) {
    InboxKind.MEMO -> Icons.Filled.Mic
    InboxKind.LINK -> Icons.Filled.Link
    InboxKind.TEXT -> Icons.AutoMirrored.Filled.Notes
    InboxKind.NOTE -> Icons.Filled.StickyNote2
}

/**
 * A line that a finger pushes to the left, which uncovers 削除 behind it. The line snaps to open or
 * shut; a tap on 削除 asks first, so a slip of the finger deletes nothing.
 */
@Composable
private fun Swipe(onDelete: () -> Unit, content: @Composable () -> Unit) {
    val reveal = with(LocalDensity.current) { 84.dp.toPx() }
    val x = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val red = role(UiRole.DELETE)
    Box(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        Box(
            Modifier
                .align(Alignment.CenterEnd)
                .width(84.dp)
                .fillMaxHeight()
                .padding(start = 6.dp)
                // Drawn only while the line is pushed aside: at rest its frame showed along the line's edge.
                .graphicsLayer { alpha = if (x.value < 0f) 1f else 0f }
                .clip(RoundedCornerShape(8.dp))
                .border(1.25.dp, red, RoundedCornerShape(8.dp))
                .clickable(enabled = x.value < 0f) { scope.launch { x.animateTo(0f) }; onDelete() },
            contentAlignment = Alignment.Center,
        ) { Text(tr("Delete"), color = red, fontSize = 13.sp, maxLines = 1) }
        Box(
            Modifier
                .offset { IntOffset(x.value.roundToInt(), 0) }
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.background)
                .draggable(
                    orientation = Orientation.Horizontal,
                    state = rememberDraggableState { d -> scope.launch { x.snapTo((x.value + d).coerceIn(-reveal, 0f)) } },
                    onDragStopped = { x.animateTo(if (x.value < -reveal / 2) -reveal else 0f) },
                ),
        ) { content() }
    }
}

// ---------------------------------------------------------------------------------------------
// The sheet: one entry, with its player, its heading and its text to edit.

@Composable
private fun EditSheet(
    entry: InboxEntry,
    zone: ZoneId,
    wave: MemoWave?,
    busy: Boolean,
    onPlay: (InboxEntry) -> Unit,
    onSave: (title: String?, text: String?) -> Unit,
    onCancel: () -> Unit,
    onDelete: () -> Unit,
) {
    val colour = entry.kind.colour()
    val accent = MaterialTheme.colorScheme.primary
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    var title by remember(entry.key) { mutableStateOf(entry.title) }
    var text by remember(entry.key) { mutableStateOf(entry.text) }
    val changed = title != entry.title || text != entry.text
    val shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    Box(Modifier.fillMaxSize()) {
        // What is behind the sheet is dimmed, and a tap on it puts the sheet away.
        Box(
            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f))
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = onCancel),
        )
        Column(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .imePadding()
                .clip(shape)
                .background(MaterialTheme.colorScheme.background)
                .border(2.dp, colour, shape)
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {}
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.align(Alignment.CenterHorizontally).width(48.dp).height(4.dp).clip(PILL).background(dim))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(entry.kind.label(), color = colour, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(Modifier.width(6.dp))
                StateSign(entry, rememberTight(15f))
                Spacer(Modifier.weight(1f))
                if (entry.entered > 0) {
                    Text(
                        STAMP.format(Instant.ofEpochSecond(entry.entered).atZone(zone)).replace(" ", " · "),
                        color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                    )
                }
            }
            if (entry.audio.isNotEmpty()) PlayerRow(wave, colour, big = true) { onPlay(entry) }
            Text(tr("Heading"), color = dim, fontSize = 11.sp)
            Field(title, singleLine = true) { title = it.replace("\n", " ") }
            Text(if (entry.audio.isNotEmpty()) tr("Transcription") else trc("inbox", "Text"), color = dim, fontSize = 11.sp)
            Field(text, singleLine = false) { text = it }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onSave(title.trim().takeIf { it != entry.title }, text.takeIf { it != entry.text }) },
                    enabled = changed && title.isNotBlank() && !busy,
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 36.dp),
                ) { Text(tr("Save"), fontSize = 14.sp) }
                SmallPill(tr("Cancel"), Icons.Filled.Close, role(UiRole.ICON_VIEW), onClick = onCancel)
                Spacer(Modifier.weight(1f))
                DeletePill(onDelete)
            }
        }
    }
}

@Composable
private fun Field(value: String, singleLine: Boolean, onChange: (String) -> Unit) {
    val accent = MaterialTheme.colorScheme.primary
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = singleLine,
        textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, lineHeight = 21.sp),
        cursorBrush = SolidColor(accent),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.25.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .then(if (singleLine) Modifier else Modifier.heightIn(min = 64.dp, max = 200.dp).verticalScroll(rememberScrollState()))
            .padding(horizontal = 14.dp, vertical = 9.dp),
    )
}

// ---------------------------------------------------------------------------------------------

@Composable
private fun SmallPill(label: String, icon: ImageVector? = null, tint: Color = Color.Unspecified, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), modifier = Modifier.heightIn(min = 34.dp)) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(label, fontSize = 13.sp)
    }
}

@Composable
private fun DeletePill(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, colors = destructiveButtonColors(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), modifier = Modifier.heightIn(min = 34.dp),
    ) {
        Icon(Icons.Filled.Delete, contentDescription = null, tint = role(UiRole.DELETE), modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(tr("Delete"), fontSize = 13.sp)
    }
}

@Composable
private fun SearchField(value: String, accent: Color, onChange: (String) -> Unit) {
    val dim = accent.copy(alpha = 0.55f)
    BasicTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        textStyle = TextStyle(color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp),
        cursorBrush = SolidColor(accent),
        modifier = Modifier.fillMaxWidth().border(1.25.dp, dim, PILL).padding(horizontal = 16.dp, vertical = 8.dp),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) Text(tr("Search…"), color = dim, fontSize = 15.sp)
                inner()
            }
        },
    )
}
