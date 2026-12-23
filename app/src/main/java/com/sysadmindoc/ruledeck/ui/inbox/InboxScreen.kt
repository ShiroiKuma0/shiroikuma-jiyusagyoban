package com.sysadmindoc.ruledeck.ui.inbox

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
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
) {
    val accent = MaterialTheme.colorScheme.primary
    val entries = section?.entries.orEmpty()
    var query by remember { mutableStateOf("") }
    // Open and edited entries are remembered by their place in the file: Emacs's key of an entry
    // changes with every edit, its place does not.
    var open by remember { mutableIntStateOf(initialOpen) }
    var editing by remember { mutableIntStateOf(initialEditing) }
    if (open >= entries.size) open = -1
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
                if (view == InboxView.ROWS) SmallPill(trc("inbox", "Outline")) { onView(InboxView.OUTLINE) }
                else SmallPill(tr("Rows")) { onView(InboxView.ROWS) }
                SmallPill(tr("Close"), onClick = onClose)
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
                LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
                    itemsIndexed(items, key = { i, item -> if (item is InboxItem.Entry) "e" + item.entry.key else "d$i" }) { _, item ->
                        when (item) {
                            is InboxItem.Day -> DayHeading(item.day, today, accent)
                            is InboxItem.Entry -> {
                                val at = place[item.entry.key] ?: -1
                                if (at == open) {
                                    OpenEntry(
                                        entry = item.entry, zone = zone, wave = waveOf(item.entry.audio),
                                        onFold = { open = -1 }, onPlay = onPlay, onLink = onLink,
                                        onEdit = { editing = at }, onDelete = onDelete,
                                    )
                                } else {
                                    ClosedRow(item.entry, zone) { open = at }
                                }
                            }
                        }
                    }
                }
            } else {
                Outline(
                    heading = section.heading.ifEmpty { title },
                    entries = entries, zone = zone, waveOf = waveOf,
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

@Composable
private fun DayHeading(day: LocalDate?, today: LocalDate, accent: Color) {
    val text = when (day) {
        null -> tr("No date")
        today -> tr("Today") + " · " + DATE.format(day)
        today.minusDays(1) -> tr("Yesterday") + " · " + DATE.format(day)
        else -> DATE.format(day)
    }
    Text(
        text, color = Color.Black, fontWeight = FontWeight.Black, fontSize = 13.sp,
        modifier = Modifier.padding(top = 10.dp, bottom = 4.dp).clip(RoundedCornerShape(7.dp)).background(accent).padding(horizontal = 10.dp, vertical = 2.dp),
    )
}

@Composable
private fun Badge(text: String, filled: Boolean) {
    val accent = MaterialTheme.colorScheme.primary
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    Text(
        text, fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1,
        color = if (filled) Color.Black else dim,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .then(if (filled) Modifier.background(accent) else Modifier.border(1.dp, dim, RoundedCornerShape(4.dp)))
            .padding(horizontal = 4.dp),
    )
}

@Composable
private fun ClosedRow(entry: InboxEntry, zone: ZoneId, onOpen: () -> Unit) {
    val colour = entry.kind.colour()
    val line = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .drawBehind { drawLine(line, Offset(0f, size.height), Offset(size.width, size.height), 1f) }
            .padding(horizontal = 4.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(11.dp).clip(CircleShape).background(colour))
        Spacer(Modifier.width(10.dp))
        Text(
            entry.title, color = MaterialTheme.colorScheme.onSurface, fontSize = 15.sp, lineHeight = 20.sp,
            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
        )
        transcriptLabel(entry)?.let {
            Spacer(Modifier.width(8.dp))
            Badge(it, filled = entry.transcript == "corrected")
        }
        if (entry.entered > 0) {
            Spacer(Modifier.width(8.dp))
            Text(
                CLOCK.format(Instant.ofEpochSecond(entry.entered).atZone(zone)),
                color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, maxLines = 1,
            )
        }
    }
}

@Composable
private fun OpenEntry(
    entry: InboxEntry,
    zone: ZoneId,
    wave: MemoWave?,
    onFold: () -> Unit,
    onPlay: (InboxEntry) -> Unit,
    onLink: (String) -> Unit,
    onEdit: () -> Unit,
    onDelete: (InboxEntry) -> Unit,
) {
    val colour = entry.kind.colour()
    val ink = MaterialTheme.colorScheme.onSurface
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
            .clip(CARD)
            .background(colour.copy(alpha = 0.2f))
            .border(1.5.dp, colour, CARD)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(Modifier.fillMaxWidth().clickable(onClick = onFold), verticalAlignment = Alignment.CenterVertically) {
            Text("▼ " + entry.kind.label(), color = colour, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
            transcriptLabel(entry)?.let {
                Spacer(Modifier.width(6.dp))
                Badge(it, filled = entry.transcript == "corrected")
            }
            if (entry.todo.isNotEmpty()) {
                Spacer(Modifier.width(6.dp))
                Text(entry.todo, color = NOTE, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Spacer(Modifier.weight(1f))
            if (entry.entered > 0) {
                Text(
                    CLOCK.format(Instant.ofEpochSecond(entry.entered).atZone(zone)),
                    color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 14.sp,
                )
            }
        }
        Text(entry.title, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 21.sp)
        if (entry.audio.isNotEmpty()) PlayerRow(wave, colour) { onPlay(entry) }
        if (entry.text.isNotBlank()) {
            if (entry.audio.isNotEmpty()) Text(tr("Transcription"), color = dim, fontSize = 11.sp)
            Text(entry.text, color = ink, fontSize = 14.sp, lineHeight = 20.sp)
        }
        Links(entry.links, onLink)
        entry.ownChildren.forEach { ChildBlock(it, 0, onLink) }
        val meta = buildList {
            if (entry.entered > 0) add(tr("Entered on %1\$s", STAMP.format(Instant.ofEpochSecond(entry.entered).atZone(zone))))
            if (entry.audio.isNotEmpty()) add(entry.audio.substringAfterLast('/'))
            if (entry.shownTags.isNotEmpty()) add(entry.shownTags.joinToString(":", ":", ":"))
        }
        if (meta.isNotEmpty()) Text(meta.joinToString(" · "), color = dim, fontSize = 11.sp, lineHeight = 15.sp)
        Row(verticalAlignment = Alignment.CenterVertically) {
            SmallPill(tr("Edit"), onClick = onEdit)
            Spacer(Modifier.weight(1f))
            DeletePill { onDelete(entry) }
        }
    }
}

@Composable
private fun ChildBlock(child: InboxChild, depth: Int, onLink: (String) -> Unit) {
    Column(Modifier.padding(start = (12 * depth).dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(
            listOf(child.todo, child.title).filter { it.isNotEmpty() }.joinToString(" "),
            color = LEVEL3, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 18.sp,
        )
        if (child.text.isNotBlank()) Text(child.text, color = MaterialTheme.colorScheme.onSurface, fontSize = 13.sp, lineHeight = 18.sp)
        Links(child.links, onLink)
        child.children.forEach { ChildBlock(it, depth + 1, onLink) }
    }
}

@Composable
private fun Links(links: List<InboxLink>, onLink: (String) -> Unit) {
    links.forEach { link ->
        Text(
            link.label, color = LINK, fontSize = 13.sp, lineHeight = 18.sp, textDecoration = TextDecoration.Underline,
            maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable { onLink(link.url) }.padding(vertical = 2.dp),
        )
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
private fun Wave(peaks: List<Float>, colour: Color, modifier: Modifier) {
    Box(
        modifier.drawBehind {
            if (peaks.isEmpty()) return@drawBehind
            val bar = 3.dp.toPx()
            val gap = 2.dp.toPx()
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
// The outline: the section as Org shows it, in our colours.

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Outline(
    heading: String,
    entries: List<InboxEntry>,
    zone: ZoneId,
    waveOf: (String) -> MemoWave?,
    onPlay: (InboxEntry) -> Unit,
    onLink: (String) -> Unit,
    onEdit: (Int) -> Unit,
    onDelete: (InboxEntry) -> Unit,
) {
    val accent = MaterialTheme.colorScheme.primary
    val dim = MaterialTheme.colorScheme.onSurfaceVariant
    // Folded headings, by their place: "3" is the fourth entry, "3/0/1" a sublevel of it.
    val folded = remember { mutableStateMapOf<String, Boolean>() }
    val mono = FontFamily.Monospace
    LazyColumn(contentPadding = PaddingValues(bottom = 12.dp)) {
        item(key = "top") {
            Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                Text("* $heading", color = accent, fontFamily = mono, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.weight(1f))
                Text("${entries.size}", color = dim, fontFamily = mono, fontSize = 14.sp)
            }
        }
        itemsIndexed(entries, key = { _, e -> e.key }) { index, entry ->
            val path = "$index"
            val isFolded = folded[path] == true
            Column(Modifier.fillMaxWidth()) {
                Swipe(onDelete = { onDelete(entry) }) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .combinedClickable(onClick = { folded[path] = !isFolded }, onLongClick = { onEdit(index) })
                            .padding(vertical = 4.dp),
                    ) {
                        Text(if (isFolded) "▶ " else "▼ ", color = MEMO, fontFamily = mono, fontSize = 13.sp, lineHeight = 20.sp)
                        Text("*".repeat(entry.level.coerceIn(1, 8)) + " ", color = MEMO, fontFamily = mono, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp)
                        if (entry.todo.isNotEmpty()) {
                            Text(entry.todo + " ", color = NOTE, fontFamily = mono, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                        Text(
                            entry.title, color = MEMO, fontFamily = mono, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp,
                            maxLines = if (isFolded) 1 else 4, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                        )
                        if (entry.shownTags.isNotEmpty()) {
                            Text(
                                entry.shownTags.joinToString(":", " :", ":"), color = dim, fontFamily = mono, fontSize = 12.sp, lineHeight = 20.sp,
                                maxLines = 1,
                            )
                        }
                    }
                }
                if (!isFolded) {
                    Column(Modifier.padding(start = 22.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (entry.entered > 0) {
                            Text(
                                tr("Entered on %1\$s", STAMP.format(Instant.ofEpochSecond(entry.entered).atZone(zone))),
                                color = dim, fontFamily = mono, fontSize = 12.sp, lineHeight = 18.sp,
                            )
                        }
                        // 編集 and 削除 stand on the line of 再生, at its far end; without a recording they
                        // have that line to themselves, below the text (白い熊, 2026-12-23).
                        val pills: @Composable () -> Unit = {
                            SmallPill(tr("Edit")) { onEdit(index) }
                            DeletePill { onDelete(entry) }
                        }
                        if (entry.audio.isNotEmpty()) PlayerRow(waveOf(entry.audio), MEMO, end = pills) { onPlay(entry) }
                        // A memo's text stands under its transcription heading, as in the file.
                        if (entry.audio.isEmpty() && entry.text.isNotBlank()) {
                            Text(entry.text, color = MaterialTheme.colorScheme.onSurface, fontFamily = mono, fontSize = 13.sp, lineHeight = 19.sp)
                        }
                        OutlineLinks(entry.links, onLink)
                        entry.children.forEachIndexed { i, child -> OutlineChild(child, "$path/$i", folded, onLink) }
                        if (entry.audio.isEmpty()) {
                            Row(
                                Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                            ) { pills() }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutlineChild(child: InboxChild, path: String, folded: MutableMap<String, Boolean>, onLink: (String) -> Unit) {
    val mono = FontFamily.Monospace
    val isFolded = folded[path] == true
    Column {
        Row(Modifier.fillMaxWidth().clickable { folded[path] = !isFolded }.padding(vertical = 2.dp)) {
            Text(if (isFolded) "▶ " else "▼ ", color = LEVEL3, fontFamily = mono, fontSize = 12.sp, lineHeight = 19.sp)
            Text(
                "*".repeat(child.level.coerceIn(1, 8)) + " " + listOf(child.todo, child.title).filter { it.isNotEmpty() }.joinToString(" "),
                color = LEVEL3, fontFamily = mono, fontSize = 13.sp, lineHeight = 19.sp, modifier = Modifier.weight(1f),
            )
        }
        if (!isFolded) {
            Column(Modifier.padding(start = 22.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                if (child.text.isNotBlank()) {
                    Text(child.text, color = MaterialTheme.colorScheme.onSurface, fontFamily = mono, fontSize = 13.sp, lineHeight = 19.sp)
                }
                OutlineLinks(child.links, onLink)
                child.children.forEachIndexed { i, c -> OutlineChild(c, "$path/$i", folded, onLink) }
            }
        }
    }
}

@Composable
private fun OutlineLinks(links: List<InboxLink>, onLink: (String) -> Unit) {
    links.forEach { link ->
        Text(
            link.label, color = LINK, fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 19.sp,
            textDecoration = TextDecoration.Underline, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.clickable { onLink(link.url) },
        )
    }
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
                transcriptLabel(entry)?.let {
                    Spacer(Modifier.width(6.dp))
                    Badge(it, filled = entry.transcript == "corrected")
                }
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
                SmallPill(tr("Cancel"), onClick = onCancel)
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
private fun SmallPill(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), modifier = Modifier.heightIn(min = 34.dp)) {
        Text(label, fontSize = 13.sp)
    }
}

@Composable
private fun DeletePill(onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick, colors = destructiveButtonColors(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), modifier = Modifier.heightIn(min = 34.dp),
    ) { Text(tr("Delete"), fontSize = 13.sp) }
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
