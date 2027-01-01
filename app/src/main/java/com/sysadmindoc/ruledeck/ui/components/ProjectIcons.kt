package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Image
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.LayoutDirection
import com.sysadmindoc.ruledeck.core.icons.TaskIcons
import androidx.compose.foundation.Image
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import com.sysadmindoc.ruledeck.core.icons.TaskIconStore
import com.sysadmindoc.ruledeck.ui.share.ShareAppIconDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sysadmindoc.ruledeck.core.model.Project
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

/**
 * The icons a project's tab can carry. A project stores a key of [catalogue], or `t:` and one
 * character; an empty key means “chosen from the project's name” ([chosenFor]).
 */
object ProjectIcons {
    const val FOLDER = "folder"
    const val TEXT_PREFIX = "t:"

    val catalogue: List<Pair<String, ImageVector>> = listOf(
        FOLDER to Icons.Filled.Folder,
        "clock" to Icons.Filled.Schedule,
        "heart" to Icons.Filled.Favorite,
        "phone" to Icons.Filled.Smartphone,
        "mic" to Icons.Filled.Mic,
        "music" to Icons.Filled.MusicNote,
        "bell" to Icons.Filled.Notifications,
        "lamp" to Icons.Filled.Lightbulb,
        "key" to Icons.Filled.Key,
        "link" to Icons.Filled.Link,
        "share" to Icons.Filled.Share,
        "snow" to Icons.Filled.AcUnit,
        "rotate" to Icons.Filled.ScreenRotation,
        "bolt" to Icons.Filled.Bolt,
        "power" to Icons.Filled.PowerSettingsNew,
        "battery" to Icons.Filled.BatteryFull,
        "tunnel" to Icons.Filled.VpnLock,
        "pulse" to Icons.Filled.MonitorHeart,
        "touch" to Icons.Filled.TouchApp,
        "save" to Icons.Filled.Save,
        "launch" to Icons.Filled.Launch,
        "flask" to Icons.Filled.Science,
        "chat" to Icons.Filled.Chat,
        "star" to Icons.Filled.Star,
        "home" to Icons.Filled.Home,
        "car" to Icons.Filled.DirectionsCar,
        "search" to Icons.Filled.Search,
        "edit" to Icons.Filled.Edit,
        "apps" to Icons.Filled.Apps,
        "settings" to Icons.Filled.Settings,
        "build" to Icons.Filled.Build,
        "code" to Icons.Filled.Code,
        "mail" to Icons.Filled.Email,
        "photo" to Icons.Filled.Photo,
        "map" to Icons.Filled.Map,
        "event" to Icons.Filled.Event,
        "alarm" to Icons.Filled.Alarm,
        "watch" to Icons.Filled.Watch,
        "weights" to Icons.Filled.FitnessCenter,
        "cart" to Icons.Filled.ShoppingCart,
        "sync" to Icons.Filled.Sync,
        "lock" to Icons.Filled.Lock,
        "eye" to Icons.Filled.Visibility,
        "tune" to Icons.Filled.Tune,
        "widgets" to Icons.Filled.Widgets,
        "puzzle" to Icons.Filled.Extension,
        "bug" to Icons.Filled.BugReport,
        "send" to Icons.Filled.Send,
        "call" to Icons.Filled.Call,
        "person" to Icons.Filled.Person,
        "globe" to Icons.Filled.Public,
        "flag" to Icons.Filled.Flag,
        "bookmark" to Icons.Filled.Bookmark,
        "board" to Icons.Filled.Dashboard,
        "chip" to Icons.Filled.Memory,
        "speed" to Icons.Filled.Speed,
        "chart" to Icons.Filled.Timeline,
        "headset" to Icons.Filled.Headset,
        "sound" to Icons.Filled.VolumeUp,
        "camera" to Icons.Filled.CameraAlt,
        "sun" to Icons.Filled.WbSunny,
        "plane" to Icons.Filled.Flight,
        "compass" to Icons.Filled.Explore,
        "translate" to Icons.Filled.Translate,
        "wifi" to Icons.Filled.Wifi,
        "bluetooth" to Icons.Filled.Bluetooth,
        "cloud" to Icons.Filled.Cloud,
    )

    private val byKey = catalogue.toMap()

    fun vector(key: String): ImageVector? = byKey[key]

    /** What the name says the project is about: the first rule that fits; a general project keeps the folder. */
    private val rules: List<Triple<String, String, UiRole>> = listOf(
        Triple("通知明滅", "lamp", UiRole.ICON_VIEW),
        Triple("通知", "bell", UiRole.ICON_SHARE),
        Triple("アプリ起動", "launch", UiRole.ICON_CONNECT),
        Triple("雷", "bolt", UiRole.ICON_VIEW),
        Triple("起動完了", "power", UiRole.ICON_CONNECT),
        Triple("時間", "clock", UiRole.ICON_VIEW),
        Triple("時計", "clock", UiRole.ICON_VIEW),
        Triple("健康", "heart", UiRole.ICON_BLOCK),
        Triple("Zdraví", "heart", UiRole.ICON_BLOCK),
        Triple("携帯", "phone", UiRole.ICON_CONTACT),
        Triple("音声", "mic", UiRole.DELETE),
        Triple("音楽", "music", UiRole.ICON_BLOCK),
        Triple("物理鍵", "key", UiRole.ICON_CONNECT),
        Triple("鍵", "key", UiRole.ICON_CONNECT),
        Triple("接続", "link", UiRole.ICON_MESSAGE),
        Triple("共有", "share", UiRole.ICON_SHARE),
        Triple("凍結", "snow", UiRole.ICON_CONTACT),
        Triple("回転", "rotate", UiRole.ICON_CONNECT),
        Triple("電池", "battery", UiRole.ICON_CONNECT),
        Triple("隧道", "tunnel", UiRole.ICON_MESSAGE),
        Triple("生存", "pulse", UiRole.DELETE),
        Triple("画面", "touch", UiRole.ICON_CONNECT),
        Triple("保存", "save", UiRole.ICON_MESSAGE),
        Triple("試験", "flask", UiRole.ICON_SHARE),
        Triple("日本語", TEXT_PREFIX + "あ", UiRole.ICON_CONTACT),
        Triple("文字", TEXT_PREFIX + "文", UiRole.ICON_CONTACT),
        Triple("Jami", "chat", UiRole.ICON_MESSAGE),
        Triple("車", "car", UiRole.ICON_MESSAGE),
    )

    /** The icon key and the colour role chosen from [name]. */
    fun chosenFor(name: String): Pair<String, UiRole> =
        rules.firstOrNull { name.contains(it.first, ignoreCase = true) }?.let { it.second to it.third } ?: (FOLDER to UiRole.ICON_VIEW)

    fun keyOf(project: Project): String = project.icon.ifBlank { chosenFor(project.name).first }

    /** Before the path of a picture: an app's icon or a picture from a file, kept with the task icons. */
    const val PICTURE_PREFIX = "p:"

    /** The file of a picture icon, or null for the other kinds. */
    fun pictureOf(key: String): String? = key.takeIf { it.startsWith(PICTURE_PREFIX) }?.removePrefix(PICTURE_PREFIX)

    /**
     * The icon [key] in the colour [tint] as a picture file of its own, for a task that takes it over: a copy of
     * a picture, the character drawn, or the drawing [drawn] (of a catalogue icon). Null where nothing came of it.
     */
    fun asTaskIcon(context: android.content.Context, key: String, tint: Int, drawn: android.graphics.Bitmap?): String? = when {
        key.startsWith(PICTURE_PREFIX) -> TaskIconStore.duplicate(pictureOf(key))
        key.startsWith(TEXT_PREFIX) -> TaskIconStore.saveFromText(context, key.removePrefix(TEXT_PREFIX), tint)
        else -> drawn?.let { TaskIconStore.saveFromBitmap(it) }
    }
}

/** The colour of [project]'s icon: its own, or the one that goes with the icon chosen from its name. */
@Composable
fun projectTint(project: Project): Color =
    project.color?.let { Color(it) } ?: role(ProjectIcons.chosenFor(project.name).second)

/** Draws the icon [key] — a catalogue key, or `t:` and one character. */
@Composable
fun ProjectIcon(key: String, tint: Color, size: Dp, modifier: Modifier = Modifier) {
    val file = ProjectIcons.pictureOf(key)
    if (file != null) {
        // a picture is drawn in its own colours; the project's colour stays on the tab's frame and label
        val picture = remember(file) { TaskIconStore.loadBitmap(file)?.asImageBitmap() }
        if (picture != null) Image(picture, null, modifier.size(size).clip(RoundedCornerShape(size * 0.2f)))
        else Icon(Icons.Filled.Folder, null, modifier.size(size), tint = tint)
    } else if (key.startsWith(ProjectIcons.TEXT_PREFIX)) {
        Box(modifier.size(size), contentAlignment = Alignment.Center) {
            Text(
                key.removePrefix(ProjectIcons.TEXT_PREFIX).take(2),
                color = tint,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.82f).sp,
                maxLines = 1,
            )
        }
    } else {
        Icon(ProjectIcons.vector(key) ?: Icons.Filled.Folder, null, modifier.size(size), tint = tint)
    }
}

/**
 * “Change icon”: a grid of icons, one character as an icon, the house colours and a free one, and
 * a preview of the tab. [onSave] gets the icon key (empty = chosen from the name) and the colour
 * (null = the one that goes with the icon).
 */
@Composable
fun ProjectIconDialog(
    project: Project,
    onSave: (icon: String, color: Int?) -> Unit,
    onDismiss: () -> Unit,
) {
    var icon by remember { mutableStateOf(project.icon) }
    var color by remember { mutableStateOf(project.color) }
    var letter by remember { mutableStateOf(project.icon.removePrefix(ProjectIcons.TEXT_PREFIX).takeIf { project.icon.startsWith(ProjectIcons.TEXT_PREFIX) }.orEmpty()) }
    var freeColour by remember { mutableStateOf(false) }
    var listing by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // A picture chosen here is a file at once; it is removed again where it is not the one that is saved.
    fun take(make: () -> String?) {
        scope.launch {
            val made = withContext(Dispatchers.IO) { make() } ?: return@launch
            ProjectIcons.pictureOf(icon)?.takeIf { icon != project.icon }?.let { TaskIconStore.delete(it) }
            icon = ProjectIcons.PICTURE_PREFIX + made; letter = ""
        }
    }
    fun leave(kept: String) {
        listOf(icon, project.icon).distinct().forEach { k -> if (k != kept) TaskIconStore.delete(ProjectIcons.pictureOf(k)) }
    }
    val choosePicture = rememberOpenFileAsk(tr("A picture for the icon")) { uri -> if (uri != null) take { TaskIconStore.saveFromUri(context, uri) } }
    if (listing) {
        ShareAppIconDialog(onDismiss = { listing = false }) { id -> listing = false; take { TaskIconStore.saveFromApp(context, id) } }
    }
    val shownKey = icon.ifBlank { ProjectIcons.chosenFor(project.name).first }
    val shownTint = color?.let { Color(it) } ?: role(ProjectIcons.chosenFor(project.name).second)
    val accent = role(UiRole.TAB_INK)
    val house = listOf(UiRole.ICON_VIEW, UiRole.ICON_CONNECT, UiRole.ICON_CONTACT, UiRole.ICON_MESSAGE, UiRole.ICON_SHARE, UiRole.DELETE, UiRole.ICON_BLOCK).map { role(it) }

    if (freeColour) {
        RgbaColorPickerDialog(
            initial = "#%08X".format(shownTint.toArgb()),
            onConfirm = { color = android.graphics.Color.parseColor(it); freeColour = false },
            onClear = { color = null; freeColour = false },
            onDismiss = { freeColour = false },
        )
        return
    }
    val cancel = { leave(project.icon); onDismiss() }
    AlertDialog(
        onDismissRequest = cancel,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProjectIcon(shownKey, shownTint, 26.dp)
                Text(tr("Change icon"))
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // The tab as it will look.
                HouseTabBar(
                    tabs = listOf(HouseTab(1L, project.name, iconKey = shownKey, tint = shownTint)),
                    selectedId = 1L,
                    onSelect = {},
                )
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(46.dp),
                    modifier = Modifier.fillMaxWidth().height(196.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(ProjectIcons.catalogue, key = { it.first }) { (key, vector) ->
                        val chosen = key == shownKey
                        Box(
                            Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .border(BorderStroke(if (chosen) 3.dp else 1.dp, if (chosen) accent else accent.copy(alpha = 0.4f)), CircleShape)
                                .clickable { if (icon != project.icon) TaskIconStore.delete(ProjectIcons.pictureOf(icon)); icon = key; letter = "" },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(vector, null, Modifier.size(24.dp), tint = if (chosen) shownTint else accent.copy(alpha = 0.8f))
                        }
                    }
                }
                OutlinedTextField(
                    value = letter,
                    onValueChange = { typed ->
                        letter = typed.trim().let { if (it.isEmpty()) "" else it.substring(0, it.offsetByCodePoints(0, 1)) }
                        if (icon != project.icon) TaskIconStore.delete(ProjectIcons.pictureOf(icon))
                        icon = if (letter.isEmpty()) "" else ProjectIcons.TEXT_PREFIX + letter
                    },
                    label = { Text(tr("One character as the icon")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                // The icon of an app, or a picture from a file: drawn in its own colours.
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val isPicture = ProjectIcons.pictureOf(icon) != null
                    OutlinedButton(onClick = { listing = true }) { Text(tr("App icon…")) }
                    OutlinedButton(onClick = { choosePicture.launch(arrayOf("image/*")) }) { Text(tr("Picture…")) }
                    if (isPicture) ProjectIcon(icon, shownTint, 28.dp, Modifier.align(Alignment.CenterVertically))
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    house.forEach { c ->
                        val chosen = shownTint.toArgb() == c.toArgb()
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .border(BorderStroke(if (chosen) 3.dp else 0.dp, if (chosen) accent else Color.Transparent), CircleShape)
                                .clickable { color = c.toArgb() },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.size(22.dp).clip(CircleShape).background(c))
                        }
                    }
                    // Any other colour: sliders, the RGB value as text, a swatch.
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).border(BorderStroke(1.dp, accent), CircleShape).clickable { freeColour = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Palette, tr("Another colour…"), Modifier.size(20.dp), tint = accent)
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { leave(icon); onSave(icon, color) }) { Text(tr("Save")) } },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(onClick = { leave(""); onSave("", null) }) { Text(tr("Default")) }
                OutlinedButton(onClick = cancel) { Text(tr("Cancel")) }
            }
        },
    )
}

/** What the project tabs of the area in front may do, and what they show beside a name. */
class ProjectTabHost(
    val onUpdate: (Project) -> Unit,
    val onManage: () -> Unit,
    /** Items of the area in a project (null = unfiled); null = the area shows no numbers. */
    val count: ((Long?) -> Int)? = null,
    val total: Int? = null,
)

val LocalProjectTabHost = androidx.compose.runtime.compositionLocalOf<ProjectTabHost?> { null }

/** A catalogue icon is a drawing: drawn once, in the colour [tint], into a picture. */
internal fun drawProjectIcon(
    painter: androidx.compose.ui.graphics.vector.VectorPainter,
    tint: Color,
    density: androidx.compose.ui.unit.Density,
): android.graphics.Bitmap {
    val px = 192
    val image = ImageBitmap(px, px)
    CanvasDrawScope().draw(density, LayoutDirection.Ltr, Canvas(image), Size(px.toFloat(), px.toFloat())) {
        inset(px * 0.1f) { with(painter) { draw(size, colorFilter = ColorFilter.tint(tint)) } }
    }
    return image.asAndroidBitmap()
}

/**
 * “Icon for all tasks…” of a project's menu: every task of [project] gets one icon — the project's own, the one
 * that was copied, the icon of an app, or a picture. A task keeps the right to an icon of its own afterwards.
 */
@Composable
fun ProjectTaskIconsMenu(project: Project?, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var listing by remember { mutableStateOf(false) }
    var held by remember { mutableStateOf<Project?>(null) }
    if (project != null) held = project
    val of = held ?: return
    val key = ProjectIcons.keyOf(of)
    val tint = projectTint(of)
    val painter = rememberVectorPainter(ProjectIcons.vector(key) ?: Icons.Filled.Folder)
    val density = LocalDensity.current
    fun said(n: Int) = android.widget.Toast.makeText(context, tr("Icon set on %1\$d tasks", n), android.widget.Toast.LENGTH_SHORT).show()
    fun give(make: () -> String?) {
        scope.launch {
            val made = withContext(Dispatchers.IO) { make() }
            if (made != null) TaskIcons.setForProject(of.id, made, spent = true, then = ::said)
            held = null
        }
    }
    // a catalogue icon is a drawing: it is drawn once, in the project's colour, into a picture
    fun drawn(): android.graphics.Bitmap = drawProjectIcon(painter, tint, density)
    val choosePicture = rememberOpenFileAsk(tr("A picture for the icon")) { uri ->
        if (uri != null) give { TaskIconStore.saveFromUri(context, uri) } else held = null
    }
    if (listing) {
        ShareAppIconDialog(onDismiss = { listing = false; held = null }) { id -> listing = false; give { TaskIconStore.saveFromApp(context, id) } }
    }
    ThemedDropdownMenu(expanded = project != null, onDismissRequest = { held = null; onDismiss() }) {
        DropdownMenuItem(
            text = { Text(tr("The project's icon")) },
            leadingIcon = { ProjectIcon(key, tint, 22.dp) },
            onClick = {
                val drawing = if (ProjectIcons.pictureOf(key) == null && !key.startsWith(ProjectIcons.TEXT_PREFIX)) drawn() else null
                val colour = tint.toArgb()
                onDismiss(); give { ProjectIcons.asTaskIcon(context, key, colour, drawing) }
            },
        )
        val copied = TaskIcons.remembered
        if (copied != null) {
            DropdownMenuItem(
                text = { Text(tr("The copied icon")) },
                icon = Icons.Rounded.ContentPaste,
                role = IconRole.WRITE,
                onClick = { onDismiss(); give { TaskIconStore.duplicate(copied) } },
            )
        }
        DropdownMenuItem(text = { Text(tr("App icon…")) }, icon = Icons.Rounded.Apps, role = IconRole.VIEW, opens = true, onClick = { onDismiss(); listing = true })
        DropdownMenuItem(
            text = { Text(tr("Picture…")) }, icon = Icons.Rounded.Image, role = IconRole.VIEW, opens = true,
            onClick = { onDismiss(); choosePicture.launch(arrayOf("image/*")) },
        )
    }
}
