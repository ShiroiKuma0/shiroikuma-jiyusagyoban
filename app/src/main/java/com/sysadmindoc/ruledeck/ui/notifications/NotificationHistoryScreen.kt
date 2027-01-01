package com.sysadmindoc.ruledeck.ui.notifications

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.notifications.KanjiNumber
import com.sysadmindoc.ruledeck.core.notifications.NotificationHistory
import com.sysadmindoc.ruledeck.core.storage.NotificationAppCount
import com.sysadmindoc.ruledeck.core.notifications.shownText
import com.sysadmindoc.ruledeck.core.notifications.shownTitle
import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryEntity
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.components.DropdownMenuItem
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import com.sysadmindoc.ruledeck.ui.components.ThemedDropdownMenu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private const val PAGE = 400
private val CLOCK: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")
private val DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
private val CARD = RoundedCornerShape(12.dp)
private val SOUND_MARK = Color(0xFFFFFF00)

/** The window with its data: the history from the database, the apps' icons and colours. */
@Composable
fun NotificationHistoryWindow(
    seenBefore: Long,
    opened: Int,
    onClose: () -> Unit,
    onOpen: (NotificationHistoryEntity) -> Unit,
    onDismiss: (NotificationHistoryEntity) -> Unit,
    onAppSettings: (NotificationHistoryEntity) -> Unit,
) {
    val context = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    var limit by remember { mutableIntStateOf(PAGE) }
    val dao = remember { NotificationHistory.dao() }
    val rows by remember(limit, dao) { dao?.observeNewest(limit) ?: flowOf(emptyList()) }.collectAsState(initial = emptyList())
    val counts by remember(dao) { dao?.observeAppCounts() ?: flowOf(emptyList()) }.collectAsState(initial = emptyList())
    val newCount by NotificationHistory.newCount.collectAsState()
    val icons = remember { mutableStateMapOf<String, ImageBitmap?>() }
    val iconColours = remember { mutableStateMapOf<String, Color>() }
    var named by remember { mutableStateOf<Map<String, Color>>(emptyMap()) }

    // 通知明滅's colour per app, where it has one; an app without takes the colour of its icon.
    LaunchedEffect(opened) {
        named = withContext(Dispatchers.IO) {
            runCatching {
                RuleDeckApp_NoHilt.awaitDb().variableDao().getAll()
                    .filter { it.name.startsWith("Tsuchi_C_") && !it.isSecret }
                    .mapNotNull { v -> AppColour.parse(v.value)?.let { v.name to it } }
                    .toMap()
            }.getOrDefault(emptyMap())
        }
    }
    LaunchedEffect(counts) {
        counts.forEach { c ->
            if (c.pkg in icons) return@forEach
            val bitmap = withContext(Dispatchers.IO) {
                runCatching { context.packageManager.getApplicationIcon(c.pkg).toBitmap(96, 96) }.getOrNull()
            }
            icons[c.pkg] = bitmap?.asImageBitmap()
            bitmap?.let { AppColour.ofIcon(it) }?.let { iconColours[c.pkg] = it }
        }
    }

    NotificationHistoryContent(
        rows = rows,
        counts = counts,
        newCount = newCount,
        seenBefore = seenBefore,
        iconOf = { icons[it] },
        colourOf = { named[NotificationHistoryModel.colourVariable(it)] ?: iconColours[it] ?: accent },
        canShowMore = rows.size >= limit,
        onShowMore = { limit += PAGE },
        onClose = onClose,
        // The settings and the hiding live in the workspace project 通知履歴 (1.4.0): its start
        // task names the two tasks the window runs.
        onSettings = {
            if (!NotificationHistory.runTask(context, NotificationHistory.settingsTask(context))) notStarted(context)
        },
        onOpen = onOpen,
        onDismiss = onDismiss,
        onAppSettings = onAppSettings,
        onHideApp = { row ->
            val vars = mapOf("hide_package" to row.pkg, "hide_channel" to "", "hide_app" to row.appLabel)
            if (!NotificationHistory.runTask(context, NotificationHistory.hideTask(context), vars)) notStarted(context)
        },
        onHideChannel = { row ->
            val vars = mapOf("hide_package" to row.pkg, "hide_channel" to row.channelId, "hide_app" to row.appLabel)
            if (!NotificationHistory.runTask(context, NotificationHistory.hideTask(context), vars)) notStarted(context)
        },
        onDelete = { row ->
            NotificationHistory.scope.launch { NotificationHistory.dao()?.delete(row.id); NotificationHistory.refresh(context) }
        },
    )
}

/** The window as it is drawn — no database, so a preview can show it. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NotificationHistoryContent(
    rows: List<NotificationHistoryEntity>,
    counts: List<NotificationAppCount>,
    newCount: Int,
    seenBefore: Long,
    iconOf: (String) -> ImageBitmap?,
    colourOf: (String) -> Color,
    canShowMore: Boolean,
    onShowMore: () -> Unit,
    onClose: () -> Unit,
    onSettings: () -> Unit,
    onOpen: (NotificationHistoryEntity) -> Unit,
    onDismiss: (NotificationHistoryEntity) -> Unit,
    onAppSettings: (NotificationHistoryEntity) -> Unit,
    onHideApp: (NotificationHistoryEntity) -> Unit,
    onHideChannel: (NotificationHistoryEntity) -> Unit,
    onDelete: (NotificationHistoryEntity) -> Unit,
    zone: ZoneId = ZoneId.systemDefault(),
    today: LocalDate = LocalDate.now(zone),
) {
    val accent = MaterialTheme.colorScheme.primary
    var filter by remember { mutableStateOf<HistoryFilter>(HistoryFilter.All) }
    var query by remember { mutableStateOf("") }
    val shown = remember(rows, filter, query) { rows.filter { NotificationHistoryModel.matches(it, filter, query) } }
    val items = remember(shown, seenBefore, zone) { NotificationHistoryModel.items(shown, seenBefore, zone) }

    Column(
        Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(8.dp)
            .border(2.dp, accent, RoundedCornerShape(28.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Image(painterResource(R.drawable.enso), contentDescription = null, modifier = Modifier.size(38.dp))
            Text(tr("Notification history"), fontSize = 22.sp, fontWeight = FontWeight.Black, color = accent, maxLines = 1, softWrap = false)
            // How many are new, in kanji as on the launcher icon. The line in the list says since when.
            if (newCount > 0) {
                Text(
                    KanjiNumber.format(newCount),
                    color = accent, fontWeight = FontWeight.Black, fontSize = 16.sp, maxLines = 1,
                    modifier = Modifier.border(3.dp, accent, RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 4.dp),
                )
            }
            Spacer(Modifier.weight(1f))
            OutlinedButton(onClick = onSettings, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp), modifier = Modifier.heightIn(min = 34.dp)) {
                Icon(Icons.Filled.Settings, contentDescription = tr("Settings"), modifier = Modifier.size(18.dp))
            }
            SmallPill(tr("Close"), onClose)
        }

        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterPill(tr("All"), rows.size, accent, filter == HistoryFilter.All) { filter = HistoryFilter.All }
            FilterPill("鳴 " + tr("Sounded"), rows.count { it.sounded }, accent, filter == HistoryFilter.Sounded) { filter = HistoryFilter.Sounded }
            counts.forEach { c ->
                val f = HistoryFilter.App(c.pkg)
                FilterPill(c.appLabel, c.n, colourOf(c.pkg), filter == f) { filter = if (filter == f) HistoryFilter.All else f }
            }
        }

        SearchField(query, accent) { query = it }

        if (items.isEmpty()) {
            Column(
                Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Image(painterResource(R.drawable.enso), contentDescription = null, modifier = Modifier.size(220.dp))
                Spacer(Modifier.height(16.dp))
                Text(
                    if (rows.isEmpty()) tr("Nothing has arrived yet") else tr("Nothing matches"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 16.sp,
                )
            }
            return@Column
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), contentPadding = PaddingValues(bottom = 12.dp)) {
            items(
                items,
                key = { item ->
                    when (item) {
                        is HistoryItem.Day -> "d${item.day.toEpochDay()}"
                        is HistoryItem.NewAbove -> "new"
                        is HistoryItem.Entry -> item.row.id
                    }
                },
            ) { item ->
                when (item) {
                    is HistoryItem.Day -> DayHeading(item.day, today, accent)
                    is HistoryItem.NewAbove -> NewLine(item.since, zone, accent)
                    is HistoryItem.Entry -> EntryCard(
                        row = item.row,
                        isNew = item.isNew,
                        icon = iconOf(item.row.pkg),
                        colour = colourOf(item.row.pkg),
                        zone = zone,
                        modifier = Modifier.animateItem(),
                        onOpen = onOpen,
                        onDismiss = onDismiss,
                        onAppSettings = onAppSettings,
                        onHideApp = onHideApp,
                        onHideChannel = onHideChannel,
                        onDelete = onDelete,
                    )
                }
            }
            if (canShowMore) {
                item(key = "more") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) { SmallPill(tr("Show older"), onShowMore) }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun EntryCard(
    row: NotificationHistoryEntity,
    isNew: Boolean,
    icon: ImageBitmap?,
    colour: Color,
    zone: ZoneId,
    modifier: Modifier,
    onOpen: (NotificationHistoryEntity) -> Unit,
    onDismiss: (NotificationHistoryEntity) -> Unit,
    onAppSettings: (NotificationHistoryEntity) -> Unit,
    onHideApp: (NotificationHistoryEntity) -> Unit,
    onHideChannel: (NotificationHistoryEntity) -> Unit,
    onDelete: (NotificationHistoryEntity) -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    // A new arrival glows once in its colour when the window shows it.
    val glow = remember(row.id) { Animatable(if (isNew) 1f else 0f) }
    LaunchedEffect(row.id) { if (isNew) glow.animateTo(0f, tween(1600)) }
    val quiet = if (row.sounded) 1f else 0.55f
    val ink = MaterialTheme.colorScheme.onSurface
    Box(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .clip(CARD)
                .background(colour.copy(alpha = 0.28f * glow.value))
                .border(BorderStroke(1.25.dp, colour.copy(alpha = quiet)), CARD)
                .combinedClickable(onClick = { onOpen(row) }, onLongClick = { menu = true }),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(8.dp).fillMaxHeight().background(colour.copy(alpha = quiet)))
            Spacer(Modifier.width(6.dp))
            if (icon != null) {
                Image(icon, contentDescription = null, modifier = Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)), alpha = quiet)
            } else {
                Box(
                    Modifier.size(36.dp).clip(RoundedCornerShape(9.dp)).background(colour.copy(alpha = quiet)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(row.appLabel.take(1), color = Color.Black, fontWeight = FontWeight.Black, fontSize = 18.sp)
                }
            }
            // Two rows beside the icon, so that as many entries as possible fit (白い熊, 2026-12-22):
            // app, 鳴, title and the time above; the text and the state below.
            Column(Modifier.weight(1f).padding(start = 8.dp, end = 10.dp, top = 3.dp, bottom = 4.dp)) {
                val title = row.shownTitle()
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        row.appLabel, color = colour.copy(alpha = quiet), fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                    if (row.sounded) {
                        Spacer(Modifier.width(5.dp))
                        Text(
                            "鳴", color = Color.Black, fontWeight = FontWeight.Black, fontSize = 11.sp, lineHeight = 15.sp,
                            modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(SOUND_MARK).padding(horizontal = 3.dp),
                        )
                    }
                    // A title that only repeats the app's name is not said twice.
                    if (title.isNotEmpty() && title != row.appLabel) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            title, color = ink.copy(alpha = quiet), fontWeight = FontWeight.Bold, fontSize = 14.sp,
                            lineHeight = 18.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                  }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        CLOCK.format(Instant.ofEpochMilli(row.postedAt).atZone(zone)),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = quiet), fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        lineHeight = 18.sp, maxLines = 1,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        row.shownText(), color = ink.copy(alpha = 0.85f * quiet), fontSize = 13.sp, lineHeight = 17.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stateLabel(row.state), color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = quiet),
                        fontSize = 11.sp, lineHeight = 17.sp, maxLines = 1,
                    )
                }
            }
        }
        ThemedDropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            if (row.state == NotificationHistoryEntity.STATE_PANEL) {
                DropdownMenuItem(text = { Text(tr("Dismiss from the panel")) }, onClick = { menu = false; onDismiss(row) }, icon = Icons.Filled.NotificationsOff)
            }
            DropdownMenuItem(text = { Text(tr("Hide this app from the history")) }, onClick = { menu = false; onHideApp(row) }, icon = Icons.Filled.VisibilityOff)
            if (row.channelId.isNotEmpty()) {
                DropdownMenuItem(text = { Text(tr("Hide this channel from the history")) }, onClick = { menu = false; onHideChannel(row) }, icon = Icons.Filled.VisibilityOff)
            }
            DropdownMenuItem(text = { Text(tr("The app's notification settings")) }, onClick = { menu = false; onAppSettings(row) }, icon = Icons.Filled.Settings, opens = true)
            DropdownMenuItem(text = { Text(tr("Delete this entry")) }, onClick = { menu = false; onDelete(row) }, icon = Icons.Filled.Delete, destructive = true)
        }
    }
}

private fun notStarted(context: android.content.Context) {
    android.widget.Toast.makeText(
        context,
        tr("Run the start task of the project 通知履歴 first: it tells this window which tasks to run."),
        android.widget.Toast.LENGTH_LONG,
    ).show()
}

private fun stateLabel(state: String): String = when (state) {
    NotificationHistoryEntity.STATE_PANEL -> tr("in the panel")
    NotificationHistoryEntity.STATE_OPENED -> tr("opened")
    NotificationHistoryEntity.STATE_SOUND -> tr("sound only")
    else -> tr("dismissed")
}

@Composable
private fun DayHeading(day: LocalDate, today: LocalDate, accent: Color) {
    val name = when (day) {
        today -> tr("Today")
        today.minusDays(1) -> tr("Yesterday")
        else -> null
    }
    Text(
        listOfNotNull(name, DATE.format(day)).joinToString(" · "),
        color = Color.Black, fontWeight = FontWeight.Black, fontSize = 13.sp,
        modifier = Modifier.padding(top = 4.dp).clip(RoundedCornerShape(7.dp)).background(accent).padding(horizontal = 10.dp, vertical = 2.dp),
    )
}

/** The dashed line under what arrived since the window was last opened. */
@Composable
private fun NewLine(since: Long, zone: ZoneId, accent: Color) {
    Column(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth().height(2.dp).drawBehind {
                drawLine(
                    accent, Offset(0f, size.height / 2), Offset(size.width, size.height / 2),
                    strokeWidth = size.height, pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f)),
                )
            },
        )
        Text(
            tr("▲ new since you last looked · %1\$s", CLOCK.format(Instant.ofEpochMilli(since).atZone(zone))),
            color = accent, fontSize = 12.sp,
        )
    }
}

@Composable
private fun FilterPill(label: String, count: Int, colour: Color, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        Modifier
            .clip(shape)
            .border(if (selected) 3.dp else 1.25.dp, colour, shape)
            .combinedClickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = colour, fontSize = 13.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
        Spacer(Modifier.width(6.dp))
        Text("$count", color = colour, fontSize = 13.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
internal fun SmallPill(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp), modifier = Modifier.heightIn(min = 34.dp)) {
        Text(label, fontSize = 13.sp)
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
        modifier = Modifier.fillMaxWidth().border(1.25.dp, dim, RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 8.dp),
        decorationBox = { inner ->
            Box {
                if (value.isEmpty()) Text(tr("Search…"), color = dim, fontSize = 15.sp)
                inner()
            }
        },
    )
}
