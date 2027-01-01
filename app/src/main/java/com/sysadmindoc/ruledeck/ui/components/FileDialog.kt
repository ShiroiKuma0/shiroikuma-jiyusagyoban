package com.sysadmindoc.ruledeck.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.media.ThumbnailUtils
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.DocumentsContract
import android.util.LruCache
import android.util.Size
import android.view.WindowManager
import android.webkit.MimeTypeMap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import kotlinx.coroutines.launch
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.material.icons.filled.SdStorage
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.RemoveDone
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.FontDownload
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Android
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import android.os.storage.StorageManager
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import com.sysadmindoc.ruledeck.core.shot.ShotTag
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.SortByAlpha
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.ViewHeadline
import androidx.compose.material.icons.filled.ViewModule
import androidx.compose.material.icons.filled.ViewStream
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.graphics.drawable.toBitmap
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.i18n.trc
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// The one file dialog (白い熊, 2026-12-31): every operation on the disk — choosing a directory,
// opening a file, saving one — shows this panel, in the form of 白い熊 書類管理's "Save file" dialog. The app
// draws it itself, with its own roles (FILE_*), and needs no other app for it. It works on real
// paths, which takes the access to all files; where that is missing, Android's own picker is asked
// instead, so that the action never fails.
//
// From the top: a head that says what is asked and what for; the line of tools — search, order, look,
// hidden ones; the path in a box, whose first step opens the other storages and the directories used
// last; the storage bar; the list in a box of its own, headed by its count, in one of five looks, a thin
// line between its entries and a grip at its right edge; when saving, the name in a labelled field;
// Cancel and the operation. The look, the order and the hidden ones stay as they were left.
//
// A place of the app asks through one of the `remember…Ask` functions at the end: each is shaped like
// an activity result launcher (`launch`), and answers with an address — a `file:` one from this
// dialog, the picker's own where the picker had to be asked.

/** What the dialog is asked for. */
enum class FileDialogForm { DIRECTORY, OPEN, OPEN_SEVERAL, SAVE }

/** How the list is laid out. */
enum class FileDialogLook { COLUMNS, LIST, COMPACT, TILES, LARGE_TILES }

/** The order of the list; directories always come first. */
enum class FileDialogOrder { NAME, NEWEST, SIZE, KIND }

/** The menus of the panel: the looks, the orders, and the places — storages and the directories used last. */
internal enum class FileDialogMenu { LOOK, ORDER, PLACES }

/** A place to jump to: a storage, or a directory that was used lately. A storage without a name is the phone's own. */
class FileDialogPlace(val path: String, val name: String, val storage: Boolean)

/** One line of the list. */
class FileDialogEntry(val path: String, val name: String, val isDirectory: Boolean, val modified: Long, val size: Long)

/** How full the storage is that holds the directory shown. */
class FileDialogStorage(val total: Long, val free: Long)

/** What the panel shows; all of it comes from outside, so that the panel can be drawn without a disk. */
internal class FileDialogView(
    val form: FileDialogForm,
    val purpose: String,
    val here: String,
    val storage: FileDialogStorage?,
    /** Null while the directory is being read. */
    val entries: List<FileDialogEntry>?,
    val readable: Boolean = true,
    val marked: Set<String> = emptySet(),
    val hidden: Boolean = false,
    val order: FileDialogOrder = FileDialogOrder.NAME,
    /** The search; null while nothing is searched for. */
    val search: FileDialogSearchView? = null,
    /** Which files can be taken when a file is opened; the others stand back. */
    val accepts: (FileDialogEntry) -> Boolean = { true },
    /** When saving: the name the file gets. */
    val name: String = "",
    val look: FileDialogLook = FileDialogLook.COLUMNS,
    /** The menu that is open, if one is. */
    val menu: FileDialogMenu? = null,
    val places: List<FileDialogPlace> = emptyList(),
    /** The small picture of a file, for the looks with tiles; null where it has none (yet). */
    val picture: @Composable (FileDialogEntry) -> ImageBitmap? = { null },
)

internal class FileDialogDo(
    val go: (String) -> Unit = {},
    val tap: (FileDialogEntry) -> Unit = {},
    val hidden: () -> Unit = {},
    val order: (FileDialogOrder) -> Unit = {},
    val look: (FileDialogLook) -> Unit = {},
    val menu: (FileDialogMenu?) -> Unit = {},
    val typePath: () -> Unit = {},
    val markAll: () -> Unit = {},
    /** The search as it stands now; null ends it. */
    val search: (FileDialogSearchView?) -> Unit = {},
    val newDirectory: () -> Unit = {},
    val name: (String) -> Unit = {},
    val cancel: () -> Unit = {},
    val done: () -> Unit = {},
)

/** The parts that need no screen: where a path starts, its steps, sizes, the order of the list. */
internal object FileDialogPaths {
    private val EMULATED = Regex("^/storage/emulated/\\d+")
    private val VOLUME = Regex("^/storage/[^/]+")

    /** Where the steps of [path] begin: the phone's own storage, another volume, or the very top. */
    fun rootOf(path: String): String = when {
        path == "/sdcard" || path.startsWith("/sdcard/") -> "/sdcard"
        else -> (EMULATED.find(path) ?: VOLUME.find(path).takeIf { !path.startsWith("/storage/emulated") })
            ?.value?.takeIf { path.length == it.length || path[it.length] == '/' } ?: "/"
    }

    /** True where [root] is the phone's own storage, which is shown under a name instead of its path. */
    fun isInternal(root: String): Boolean = root == "/sdcard" || EMULATED.matches(root)

    /** The steps from the root down to [path], each with the path it leads to; the root comes first, unnamed. */
    fun steps(path: String): List<Pair<String, String>> {
        val root = rootOf(path)
        val below = path.removePrefix(root).split('/').filter { it.isNotEmpty() }
        var at = root.trimEnd('/')
        return listOf("" to root) + below.map { name -> at = "$at/$name"; name to at }
    }

    /** A size in the unit that keeps it short: “58.60 GB”. */
    fun size(bytes: Long): String {
        val units = listOf("B", "KB", "MB", "GB", "TB")
        var value = bytes.coerceAtLeast(0).toDouble()
        var unit = 0
        while (value >= 1024 && unit < units.lastIndex) { value /= 1024; unit++ }
        return if (unit == 0) "${bytes.coerceAtLeast(0)} B" else String.format(Locale.ROOT, "%.2f %s", value, units[unit])
    }

    /** Directories first; then in [order]. Hidden ones and what the search leaves out are gone. */
    fun shown(entries: List<FileDialogEntry>, hidden: Boolean, order: FileDialogOrder, filter: String?): List<FileDialogEntry> {
        val word = filter?.trim().orEmpty()
        val byName = compareBy<FileDialogEntry, String>(String.CASE_INSENSITIVE_ORDER) { it.name }
        val within = when (order) {
            FileDialogOrder.NAME -> byName
            FileDialogOrder.NEWEST -> compareByDescending<FileDialogEntry> { it.modified }.then(byName)
            // Directories have no size of their own here; they stay in the order of their names.
            FileDialogOrder.SIZE -> compareByDescending<FileDialogEntry> { it.size }.then(byName)
            FileDialogOrder.KIND -> compareBy<FileDialogEntry> { if (it.isDirectory) "" else ending(it.name) }.then(byName)
        }
        return entries
            .filter { (hidden || !it.name.startsWith(".")) && (word.isEmpty() || it.name.contains(word, ignoreCase = true)) }
            .sortedWith(compareBy<FileDialogEntry> { !it.isDirectory }.then(within))
    }

    /** What a name ends in, in small letters: “jpg”; empty where it ends in nothing. */
    fun ending(name: String): String = name.substringAfterLast('.', "").lowercase(Locale.ROOT)

    /** A path as it is typed or pasted, made plain: no spaces around it, no “file:” before it, no “/” after it. */
    fun typed(text: String): String = text.trim().removePrefix("file://").let { if (it.length > 1) it.trimEnd('/') else it }

    /** Which settings a use of the dialog shares: the look is kept apart for directories, for saving, for pictures and for other files. */
    fun group(form: FileDialogForm, pictures: Boolean): String = when {
        form == FileDialogForm.DIRECTORY -> "directory"
        form == FileDialogForm.SAVE -> "save"
        pictures -> "pictures"
        else -> "open"
    }

    /** True where only pictures or videos are asked for: such a place begins with tiles. */
    fun pictures(kinds: List<String>): Boolean = kinds.isNotEmpty() && kinds.all { it.startsWith("image/") || it.startsWith("video/") }

    /** The directories used last, the newest first, with [directory] put in front; at most [most]. */
    fun used(before: List<String>, directory: String, most: Int = 6): List<String> = (listOf(directory) + before.filter { it != directory }).take(most)

    /**
     * True where a file of the kind [mime] is one of the [asked] kinds — a whole kind, or a family such as every image. A file
     * whose kind is not known is never held back, and neither is any file when everything is asked for.
     */
    fun fits(mime: String?, asked: List<String>): Boolean =
        mime == null || asked.isEmpty() || asked.any { it == "*/*" || it == "application/octet-stream" } ||
            asked.any { it == mime || (it.endsWith("/*") && mime.startsWith(it.dropLast(1))) }

    /** The kind of a file, by the end of its name; null where the phone knows none. */
    fun kindOf(name: String): String? =
        name.substringAfterLast('.', "").lowercase(Locale.ROOT).takeIf { it.isNotEmpty() }?.let(MimeTypeMap.getSingleton()::getMimeTypeFromExtension)

    /** True where [name] can be the name of a file: something, in one piece. */
    fun isName(name: String): Boolean = name.isNotBlank() && '/' !in name && name.trim() != "." && name.trim() != ".."

    /** The path an address stands for: a `file:` one as it is, the picker's through its volume. Null for a place without a path. */
    fun pathOf(uri: Uri?, isTree: Boolean): String? = when {
        uri == null -> null
        uri.scheme == "file" -> uri.path
        isTree -> ofTree(uri)
        else -> runCatching { DocumentsContract.getDocumentId(uri) }.getOrNull()?.split(':', limit = 2)?.takeIf { it.size == 2 }
            ?.let { (volume, below) -> (if (volume == "primary") "/sdcard" else "/storage/$volume") + "/" + below }
    }

    private const val PREFS = "file_dialog"
    private const val LAST = "last_directory"
    private const val USED = "used_directories"
    private const val ORDER = "order"
    private const val HIDDEN = "hidden"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Where the dialog was used last; it begins there the next time, unless a place says otherwise. */
    fun last(context: Context): String = prefs(context).getString(LAST, null) ?: "/sdcard"

    /** The directories used last, the newest first. */
    fun used(context: Context): List<String> = prefs(context).getString(USED, null).orEmpty().split('\n').filter { it.isNotEmpty() }

    fun keep(context: Context, directory: String) =
        prefs(context).edit().putString(LAST, directory).putString(USED, used(used(context), directory).joinToString("\n")).apply()

    // The look, the order and the hidden ones stay as they were left.
    fun look(context: Context, group: String): FileDialogLook =
        prefs(context).getString("look_$group", null)?.let { kept -> FileDialogLook.entries.firstOrNull { it.name == kept } }
            ?: if (group == "pictures") FileDialogLook.TILES else FileDialogLook.COLUMNS

    fun keepLook(context: Context, group: String, look: FileDialogLook) = prefs(context).edit().putString("look_$group", look.name).apply()

    fun order(context: Context): FileDialogOrder =
        prefs(context).getString(ORDER, null)?.let { kept -> FileDialogOrder.entries.firstOrNull { it.name == kept } } ?: FileDialogOrder.NAME

    fun keepOrder(context: Context, order: FileDialogOrder) = prefs(context).edit().putString(ORDER, order.name).apply()

    fun hidden(context: Context): Boolean = prefs(context).getBoolean(HIDDEN, false)

    fun keepHidden(context: Context, hidden: Boolean) = prefs(context).edit().putBoolean(HIDDEN, hidden).apply()

    /**
     * Where one can jump to from [here]: every storage that is in the phone — its own first, then a card, a
     * stick — and the directories used last that are still there.
     */
    fun places(context: Context, here: String): List<FileDialogPlace> {
        val storages = runCatching {
            context.getSystemService(StorageManager::class.java)?.storageVolumes.orEmpty().mapNotNull { volume ->
                val mounted = volume.state == Environment.MEDIA_MOUNTED || volume.state == Environment.MEDIA_MOUNTED_READ_ONLY
                val path = when {
                    volume.isPrimary -> "/sdcard"
                    Build.VERSION.SDK_INT >= 30 -> runCatching { volume.directory?.path }.getOrNull() ?: volume.uuid?.let { "/storage/$it" }
                    else -> volume.uuid?.let { "/storage/$it" }
                }
                if (!mounted || path == null) null
                else FileDialogPlace(path, if (volume.isPrimary) "" else volume.getDescription(context).orEmpty().ifBlank { path }, storage = true)
            }
        }.getOrNull().orEmpty().ifEmpty { listOf(FileDialogPlace("/sdcard", "", storage = true)) }
        val lately = used(context).filter { it != here && File(it).isDirectory }.map { FileDialogPlace(it, File(it).name, storage = false) }
        return storages + lately
    }

    /** The directory to begin in: [start], or the nearest one above it that exists. */
    fun startIn(start: String): File {
        var at: File? = File(start.ifBlank { "/sdcard" })
        while (at != null && !at.isDirectory) at = at.parentFile
        return at?.takeIf { it.path != "/" } ?: File("/sdcard")
    }

    /** What Android's picker answered, as a path; null where the place has none (a provider in the cloud). */
    fun ofTree(tree: Uri): String? {
        val id = runCatching { DocumentsContract.getTreeDocumentId(tree) }.getOrNull() ?: return null
        val parts = id.split(':', limit = 2)
        if (parts.size != 2) return null
        val base = if (parts[0] == "primary") "/sdcard" else "/storage/${parts[0]}"
        return "$base/${parts[1]}".trimEnd('/').takeIf { File(it).isDirectory }
    }

    /** True where the app may read and write every path, which the dialog lives on. */
    fun allFiles(): Boolean = Build.VERSION.SDK_INT < 30 || Environment.isExternalStorageManager()

    /**
     * Android's page with the switch for this very app; where a phone has no such page, the list of all apps with
     * that switch. Android has no shorter way: this access is never a system dialog. False when neither opens.
     */
    fun openAllFilesPage(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < 30) return false
        return listOf(
            android.content.Intent(android.provider.Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:${context.packageName}")),
            android.content.Intent(android.provider.Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION),
        ).any { page -> runCatching { context.startActivity(page.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)) }.isSuccess }
    }

    fun read(directory: File): List<FileDialogEntry>? = directory.listFiles()?.map {
        FileDialogEntry(it.path, it.name, it.isDirectory, it.lastModified(), if (it.isDirectory) 0 else it.length())
    }

    fun storage(directory: File): FileDialogStorage? = runCatching {
        StatFs(directory.path).let { FileDialogStorage(it.totalBytes, it.availableBytes) }
    }.getOrNull()?.takeIf { it.total > 0 }
}

/**
 * Choose a directory: the one that is open when “Use this directory” is pressed, handed over as a real
 * path. [purpose] is the line under the title: what the directory is for.
 */
@Composable
fun DirectoryDialog(start: String, purpose: String, onChoose: (String) -> Unit, onDismiss: () -> Unit) {
    if (!FileDialogPaths.allFiles()) {
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
            val path = tree?.let(FileDialogPaths::ofTree)
            if (path != null) onChoose(path) else onDismiss()
        }
        LaunchedEffect(Unit) { runCatching { picker.launch(null) }.onFailure { onDismiss() } }
        return
    }
    FileDialog(FileDialogForm.DIRECTORY, start, purpose, onDone = { onChoose(it.first()) }, onDismiss = onDismiss)
}

/**
 * Open a file, or several with [several]: a tap marks, “Open” hands over. Each file comes as an address
 * that `ContentResolver.openInputStream` reads — a `file:` one from this dialog, a `content:` one where
 * Android's picker had to be asked. [accepts] says which files can be taken; the others stand back.
 */
@Composable
fun OpenFileDialog(
    start: String,
    purpose: String,
    several: Boolean = false,
    accepts: (String) -> Boolean = { true },
    onOpen: (List<Uri>) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!FileDialogPaths.allFiles()) {
        val done: (List<Uri>) -> Unit = { if (it.isEmpty()) onDismiss() else onOpen(it) }
        val one = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { done(listOfNotNull(it)) }
        val many = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { done(it) }
        LaunchedEffect(Unit) { runCatching { (if (several) many else one).launch(arrayOf("*/*")) }.onFailure { onDismiss() } }
        return
    }
    FileDialog(
        if (several) FileDialogForm.OPEN_SEVERAL else FileDialogForm.OPEN, start, purpose, accepts = { accepts(it.name) },
        onDone = { paths -> onOpen(paths.map { Uri.fromFile(File(it)) }) }, onDismiss = onDismiss,
    )
}

@Composable
private fun FileDialog(
    form: FileDialogForm,
    start: String,
    purpose: String,
    accepts: (FileDialogEntry) -> Boolean = { true },
    suggested: String = "",
    pictures: Boolean = false,
    onDone: (List<String>) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val prefs by ThemeStore.state.collectAsState()
    // Kept over a fold or a turn of the screen: where one is, and the name that was typed.
    var path by rememberSaveable { mutableStateOf(FileDialogPaths.startIn(start.ifBlank { FileDialogPaths.last(context) }).path) }
    val here = File(path)
    var name by rememberSaveable { mutableStateOf(suggested) }
    var replacing by remember { mutableStateOf<File?>(null) }
    var entries by remember { mutableStateOf<List<FileDialogEntry>?>(null) }
    var readable by remember { mutableStateOf(true) }
    var storage by remember { mutableStateOf<FileDialogStorage?>(null) }
    var marked by remember { mutableStateOf(emptySet<String>()) }
    val group = FileDialogPaths.group(form, pictures)
    var hidden by rememberSaveable { mutableStateOf(FileDialogPaths.hidden(context)) }
    var order by rememberSaveable { mutableStateOf(FileDialogPaths.order(context)) }
    var search by remember { mutableStateOf<FileDialogSearchView?>(null) }
    var look by rememberSaveable { mutableStateOf(FileDialogPaths.look(context, group)) }
    var menu by remember { mutableStateOf<FileDialogMenu?>(null) }
    var places by remember { mutableStateOf(emptyList<FileDialogPlace>()) }
    var typing by remember { mutableStateOf(false) }
    var naming by remember { mutableStateOf(false) }
    var again by remember { mutableIntStateOf(0) }

    LaunchedEffect(path, again) {
        entries = null
        val (read, room) = withContext(Dispatchers.IO) { FileDialogPaths.read(here) to FileDialogPaths.storage(here) }
        readable = read != null
        entries = read.orEmpty()
        storage = room
        places = withContext(Dispatchers.IO) { FileDialogPaths.places(context, path) }
    }
    // The search: the tree below the open directory is walked once, and every key and filter narrows what
    // was read. The tag list is the Org file named on the UI page; without one a tag is found by its own word.
    val tagList by produceState(emptyList<ShotTag>(), prefs.tagListPath) { value = withContext(Dispatchers.IO) { FileTagList.tags(prefs.tagListPath) } }
    val searching = search != null
    val walk = remember(path, hidden, searching, again) { if (searching) FileSearch(here, hidden) else null }
    LaunchedEffect(walk) { walk?.let { tree -> withContext(Dispatchers.IO) { tree.walk { isActive } } } }
    val spec = search?.let { FileSearchSpec(it.text, it.regex, it.chips, order) }
    LaunchedEffect(walk, spec, tagList) {
        if (walk == null || spec == null) return@LaunchedEffect
        // While a word is being typed, not every key starts a search of its own.
        delay(150)
        walk.results(spec, tagList).collect { found -> search = search?.copy(found = found, list = tagList) }
    }
    // What the list shows: what the search found, or the directory.
    val shown: () -> List<FileDialogEntry> = {
        val found = search?.takeIf { !it.idle }?.found
        if (found != null) found.groups.flatMap { it.entries } else FileDialogPaths.shown(entries.orEmpty(), hidden, order, null)
    }
    // Another directory: what was marked in the last one is let go, and so is the search.
    val go: (File) -> Unit = { to -> path = to.path; marked = emptySet(); search = null; menu = null }
    val finish: (List<String>) -> Unit = { taken -> FileDialogPaths.keep(context, path); onDone(taken) }

    // Back closes a menu that is open, then the info or the panel of all tags, before it closes the dialog.
    val back = {
        val open = search
        when {
            menu != null -> menu = null
            open != null && (open.info || open.allTags) -> search = open.copy(info = false, allTags = false)
            else -> onDismiss()
        }
    }
    Dialog(back, DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false, decorFitsSystemWindows = false)) {
        // The app behind shows dimmed by the surround drawn here, to the edges of the screen; the bars,
        // the cutout and the keyboard are stepped around below.
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            window?.setDimAmount(0f)
            window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
        // The app's own theme, whatever the place that asks is wrapped in.
        RuleDeckTheme(prefs) {
        Box(
            Modifier.fillMaxSize().background(role(UiRole.FILE_SURROUND).copy(alpha = 0.7f))
                .windowInsetsPadding(WindowInsets.safeDrawing).padding(10.dp),
        ) {
            FileDialogPanel(
                FileDialogView(
                    form, purpose, path, storage, entries, readable, marked, hidden, order, search, accepts, name, look,
                    menu = menu, places = places, picture = { fileDialogPicture(it) },
                ),
                FileDialogDo(
                    go = { go(File(it)) },
                    tap = { entry ->
                        when {
                            entry.isDirectory -> go(File(entry.path))
                            form == FileDialogForm.OPEN -> marked = setOf(entry.path)
                            form == FileDialogForm.OPEN_SEVERAL -> marked = if (entry.path in marked) marked - entry.path else marked + entry.path
                            // When saving, a file that is there lends its name: for writing over it, or for a name close to it.
                            // One that the search found elsewhere is saved beside: the dialog goes to where it lies.
                            form == FileDialogForm.SAVE -> {
                                File(entry.path).parentFile?.takeIf { it.path != path }?.let(go)
                                name = entry.name
                            }
                        }
                    },
                    hidden = { hidden = !hidden; FileDialogPaths.keepHidden(context, hidden) },
                    order = { order = it; menu = null; FileDialogPaths.keepOrder(context, it) },
                    look = { look = it; menu = null; FileDialogPaths.keepLook(context, group, it) },
                    menu = { menu = it },
                    typePath = { menu = null; typing = true },
                    markAll = {
                        val all = shown().filter { !it.isDirectory && accepts(it) }.map { it.path }.toSet()
                        marked = if (all.isNotEmpty() && marked.containsAll(all)) emptySet() else all
                    },
                    search = { next ->
                        // The search ends: what it marked in other directories would be handed over unseen.
                        if (next == null) marked = marked.filter { File(it).parent == path }.toSet()
                        search = next?.settled()
                    },
                    newDirectory = { naming = true },
                    name = { name = it.replace('\n', ' ') },
                    cancel = onDismiss,
                    done = {
                        when (form) {
                            FileDialogForm.DIRECTORY -> finish(listOf(path))
                            // A file that is there already is replaced only on a second word.
                            FileDialogForm.SAVE -> File(here, name.trim()).let { if (it.exists()) replacing = it else finish(listOf(it.path)) }
                            else -> finish(marked.toList())
                        }
                    },
                ),
            )
        }
        }
    }
    if (naming) RuleDeckTheme(prefs) { NewDirectoryPrompt(here, { made -> naming = false; go(made) }, { naming = false }) }
    if (typing) RuleDeckTheme(prefs) { PathPrompt(path, { to -> typing = false; go(to) }, { typing = false }) }
    replacing?.let { file -> RuleDeckTheme(prefs) {
        AlertDialog(
            onDismissRequest = { replacing = null },
            title = { Text(tr("Replace the file?")) },
            text = { Text(tr("“%s” is already in this directory. Saving replaces it.", file.name)) },
            dismissButton = { OutlinedButton({ replacing = null }) { Text(tr("Cancel")) } },
            confirmButton = { Button({ replacing = null; finish(listOf(file.path)) }, colors = destructiveButtonColors()) { Text(tr("Replace")) } },
        )
    } }
}

private val PANEL = RoundedCornerShape(24.dp)
private val PATH_BOX = RoundedCornerShape(14.dp)
private val LIST_BOX = RoundedCornerShape(16.dp)
private val MARK = RoundedCornerShape(12.dp)

/** The panel itself, as large as the room it is given. */
@Composable
internal fun FileDialogPanel(
    view: FileDialogView,
    act: FileDialogDo,
    modifier: Modifier = Modifier,
    /** The filters of the search: whether they are folded out, their order and pins. */
    head: FilterHeadState = rememberFilterHead("file_search"),
) = BoxWithConstraints(modifier.fillMaxSize()) {
    // While the filters of a search are open on the folded or half-open screen, the head, the path and the
    // storage bar step aside, so that the list keeps its room; they come back when the filters are closed
    // (白い熊, 2026-12-31; the measure is 白い熊 走査's).
    val filtering = head.open && maxHeight < 1100.dp && view.search?.let { !it.idle && !it.info && !it.allTags } == true
    // With little room the list keeps its own: first the head and the storage bar step aside, then the tools.
    val low = maxHeight < 560.dp || filtering
    val veryLow = maxHeight < 330.dp
    // On a narrow panel a compact line has room for the name and the size only.
    val wide = maxWidth >= 560.dp
    val icon = when (view.form) {
        FileDialogForm.DIRECTORY -> Icons.Filled.Folder
        FileDialogForm.SAVE -> Icons.Filled.Save
        else -> Icons.AutoMirrored.Filled.InsertDriveFile
    }
    val tint = role(
        when (view.form) {
            FileDialogForm.DIRECTORY -> UiRole.FILE_ICON_DIRECTORY
            FileDialogForm.SAVE -> UiRole.FILE_ICON_SAVE
            else -> UiRole.FILE_ICON_FILE
        },
    )
    val title = when (view.form) {
        FileDialogForm.DIRECTORY -> tr("Choose directory")
        FileDialogForm.SAVE -> tr("Save file")
        else -> tr("Open file")
    }
    val density = LocalDensity.current
    // Where the path box ends, for the places menu that opens under it: above it stand lines that come and go.
    var pathEnd by remember { mutableStateOf<Dp?>(null) }
    Column(
        Modifier.fillMaxSize().background(role(UiRole.FILE_GROUND), PANEL).border(3.dp, role(UiRole.FILE_FRAME), PANEL).padding(3.dp).clip(RoundedCornerShape(21.dp)),
    ) {
        if (!low) {
            Head(icon, tint, title, view.purpose)
            Line()
        }
        Box(Modifier.weight(1f)) {
            Column(Modifier.fillMaxSize()) {
                if (!veryLow) Tools(view, act)
                val search = view.search
                if (search != null) {
                    FileSearchField(search, act.search)
                    FileSearchPills(search, act.search)
                }
                val tags = search != null && search.way == FileSearchWay.TAGS
                when {
                    // The info and the panel of all tags stand in the place of the path and the list.
                    search != null && search.info -> FileSearchInfo(search, act.search, narrow = !wide, Modifier.weight(1f))
                    search != null && search.allTags && tags -> {
                        FileSearchTagHelp(search, act.search)
                        FileSearchTagPanel(search, act.search, Modifier.weight(1f))
                    }
                    else -> {
                        if (search != null && tags) FileSearchTagHelp(search, act.search)
                        // With little room — the keyboard is up, or the filters are open — a search keeps it for what it found.
                        val results = search != null && !search.idle
                        val filters = if (search != null && results) fileSearchFilters(search, act.search) else null
                        if (search == null || !low) {
                            PathBox(
                                view.here, act.go, places = { act.menu(FileDialogMenu.PLACES) }, type = act.typePath,
                                modifier = Modifier.onGloballyPositioned { pathEnd = with(density) { (it.positionInParent().y + it.size.height).toDp() } },
                            )
                            if (!low) view.storage?.let { StorageBar(it) }
                        }
                        // The row of the filters stays, with the button that folds them; the bar of the shares
                        // steps aside in little room while they are folded.
                        if (filters != null && !veryLow) Column(Modifier.padding(start = 14.dp, end = 14.dp, top = if (low) 0.dp else 6.dp)) {
                            if (!low || head.open) FilterShareBar(filters.states, filters.chosen, filters.choose)
                            FilterRow(head, filters.tokens, filters.groups)
                        }
                        ListBox(view, act, wide, Modifier.weight(1f), head, filters, tight = low && search != null)
                    }
                }
                if (view.form == FileDialogForm.SAVE) NameField(view.name, act.name, labelled = !veryLow)
                Foot(view, act, icon, tint)
            }
            // A menu opens under what was tapped: the tools at the right, the path at the left.
            val underTools = if (veryLow) 0.dp else 48.dp
            val underPath = pathEnd ?: ((if (veryLow) 0.dp else 52.dp) + 46.dp)
            Menus(view, act, underTools, underPath)
            // What is carried while a filter is dragged, above everything.
            FilterDragLayer(head)
        }
    }
}

@Composable
private fun Line() = Box(Modifier.fillMaxWidth().height(1.dp).background(role(UiRole.FILE_DIVIDER)))

@Composable
private fun Head(icon: ImageVector, tint: Color, title: String, purpose: String) =
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(50.dp).border(2.5.dp, tint, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(28.dp), tint = tint)
        }
        Column(Modifier.padding(start = 14.dp).weight(1f)) {
            Text(title, Modifier.semantics { heading() }, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = role(UiRole.FILE_TITLE), maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (purpose.isNotEmpty()) Text(purpose, Modifier.padding(top = 2.dp), fontSize = 14.sp, color = role(UiRole.FILE_INFO), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }

/** The line of tools: what it is about at the left, the tools of the list at the right. A tool says by its icon how it stands. */
@Composable
private fun Tools(view: FileDialogView, act: FileDialogDo) =
    Row(Modifier.fillMaxWidth().height(52.dp).padding(start = 18.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(if (view.form == FileDialogForm.SAVE) trc("file", "Save in") else trc("file", "Location"), Modifier.weight(1f), fontSize = 20.sp, color = role(UiRole.FILE_TITLE), maxLines = 1)
        val searching = view.search != null
        // Every search begins by name.
        Tool(if (searching) Icons.Filled.SearchOff else Icons.Filled.Search, if (searching) tr("End the search") else tr("Search here and in all directories below")) {
            act.search(if (searching) null else FileDialogSearchView())
        }
        Tool(orderIcon(view.order), tr("Order of the list")) { act.menu(FileDialogMenu.ORDER) }
        Tool(lookIcon(view.look), tr("How the list looks")) { act.menu(FileDialogMenu.LOOK) }
        Tool(if (view.hidden) Icons.Filled.Visibility else Icons.Filled.VisibilityOff, tr(if (view.hidden) "Hidden ones are shown; tap to hide them" else "Hidden ones are not shown; tap to show them"), act.hidden)
    }

internal fun lookIcon(look: FileDialogLook): ImageVector = when (look) {
    FileDialogLook.COLUMNS -> Icons.Filled.ViewColumn
    FileDialogLook.LIST -> Icons.Filled.ViewStream
    FileDialogLook.COMPACT -> Icons.Filled.ViewHeadline
    FileDialogLook.TILES -> Icons.Filled.ViewModule
    FileDialogLook.LARGE_TILES -> Icons.Filled.GridView
}

internal fun orderIcon(order: FileDialogOrder): ImageVector = when (order) {
    FileDialogOrder.NAME -> Icons.Filled.SortByAlpha
    FileDialogOrder.NEWEST -> Icons.Filled.Schedule
    FileDialogOrder.SIZE -> Icons.Filled.Scale
    FileDialogOrder.KIND -> Icons.Filled.Category
}

/** The icon of a file, by what its name ends in: a picture, a video, sound, a package, an archive, a text. */
internal fun kindIcon(name: String): ImageVector = when (FileDialogPaths.ending(name)) {
    "jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "avif", "svg" -> Icons.Filled.Image
    "mp4", "mkv", "webm", "mov", "avi", "3gp", "m4v" -> Icons.Filled.Movie
    "mp3", "flac", "ogg", "opus", "m4a", "wav", "aac", "wma" -> Icons.Filled.AudioFile
    "apk", "apks", "xapk" -> Icons.Filled.Android
    "zip", "7z", "rar", "tar", "gz", "xz", "bz2", "zst" -> Icons.Filled.FolderZip
    "pdf" -> Icons.Filled.PictureAsPdf
    "ttf", "otf" -> Icons.Filled.FontDownload
    "txt", "md", "org", "json", "xml", "html", "htm", "csv", "tsv", "yaml", "yml", "ini", "conf", "srt" -> Icons.Filled.Description
    else -> Icons.AutoMirrored.Filled.InsertDriveFile
}

private val MENU = RoundedCornerShape(18.dp)

/**
 * The menu that is open, laid over the panel below its head: the looks and the orders under their tools,
 * the places under the path. A tap beside it closes it. It is drawn here and not as a popup, so that it
 * stays inside the panel whatever the room.
 */
@Composable
private fun BoxScope.Menus(view: FileDialogView, act: FileDialogDo, underTools: Dp, underPath: Dp) {
    val open = view.menu ?: return
    Box(Modifier.matchParentSize().clickable(remember { MutableInteractionSource() }, indication = null) { act.menu(null) })
    val places = open == FileDialogMenu.PLACES
    Column(
        Modifier.align(if (places) Alignment.TopStart else Alignment.TopEnd)
            .padding(start = 14.dp, top = if (places) underPath else underTools, end = 14.dp, bottom = 14.dp)
            .widthIn(max = if (places) 360.dp else 250.dp)
            .background(role(UiRole.MENU_GROUND), MENU).border(1.5.dp, role(UiRole.MENU_FRAME), MENU).clip(MENU)
            .verticalScroll(rememberScrollState()).padding(horizontal = 10.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        when (open) {
            FileDialogMenu.LOOK -> FileDialogLook.entries.forEach { look ->
                val name = when (look) {
                    FileDialogLook.COLUMNS -> trc("look", "Columns")
                    FileDialogLook.LIST -> trc("look", "One column")
                    FileDialogLook.COMPACT -> trc("look", "Compact")
                    FileDialogLook.TILES -> trc("look", "Tiles")
                    FileDialogLook.LARGE_TILES -> trc("look", "Large tiles")
                }
                MenuRow(lookIcon(look), role(UiRole.FILE_TOOL), name, chosen = look == view.look) { act.look(look) }
            }
            FileDialogMenu.ORDER -> FileDialogOrder.entries.forEach { order ->
                val name = when (order) {
                    FileDialogOrder.NAME -> trc("order", "By name")
                    FileDialogOrder.NEWEST -> trc("order", "Newest first")
                    FileDialogOrder.SIZE -> trc("order", "Largest first")
                    FileDialogOrder.KIND -> trc("order", "By kind")
                }
                MenuRow(orderIcon(order), role(UiRole.FILE_TOOL), name, chosen = order == view.order) { act.order(order) }
            }
            FileDialogMenu.PLACES -> {
                val blue = role(UiRole.FILE_ICON_DIRECTORY)
                MenuWord(trc("file", "Storages"))
                view.places.filter { it.storage }.forEach { place ->
                    MenuRow(Icons.Filled.SdStorage, blue, place.name.ifEmpty { tr("Internal storage") }, chosen = FileDialogPaths.rootOf(view.here) == FileDialogPaths.rootOf(place.path)) { act.go(place.path) }
                }
                val lately = view.places.filter { !it.storage }
                if (lately.isNotEmpty()) {
                    MenuWord(trc("file", "Used last"))
                    lately.forEach { place -> MenuRow(Icons.Filled.History, blue, place.name, below = place.path) { act.go(place.path) } }
                }
                MenuRow(Icons.Filled.Keyboard, role(UiRole.FILE_TOOL), tr("Type a path"), onClick = act.typePath)
            }
        }
    }
}

@Composable
private fun MenuWord(word: String) = Text(word, Modifier.padding(start = 6.dp, top = 2.dp), fontSize = 13.sp, color = role(UiRole.FILE_INFO))

/** One row of a menu: a pill as wide as the menu, its icon at the left; the one in use has the thick frame, bold words and a tick. */
@Composable
private fun MenuRow(icon: ImageVector, tint: Color, name: String, chosen: Boolean = false, below: String? = null, onClick: () -> Unit) =
    Row(
        Modifier.fillMaxWidth().defaultMinSize(minHeight = 42.dp).clip(CircleShape).border(if (chosen) 3.dp else 1.25.dp, role(UiRole.MENU_ROW_FRAME), CircleShape)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 14.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, Modifier.size(22.dp), tint = tint)
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(name, fontSize = 16.sp, lineHeight = 20.sp, color = role(UiRole.MENU_LABEL), fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal, maxLines = 1, overflow = TextOverflow.MiddleEllipsis)
            if (below != null) Text(below, fontSize = 12.sp, lineHeight = 15.sp, color = role(UiRole.FILE_INFO), maxLines = 1, overflow = TextOverflow.StartEllipsis)
        }
        if (chosen) Icon(Icons.Filled.Check, null, Modifier.padding(start = 8.dp).size(20.dp), tint = role(UiRole.MENU_LABEL))
    }

@Composable
private fun Tool(icon: ImageVector, says: String, onClick: () -> Unit) =
    Box(Modifier.size(44.dp).clip(CircleShape).clickable(onClickLabel = says, role = Role.Button, onClick = onClick), contentAlignment = Alignment.Center) {
        Icon(icon, says, Modifier.size(24.dp), tint = role(UiRole.FILE_TOOL))
    }

/**
 * The path as steps, each of which leads there when tapped; the one that is open stands out. The first
 * step — the storage — opens the places: the other storages and the directories used last. A long
 * press anywhere on the box asks for a path to be typed or pasted.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PathBox(here: String, go: (String) -> Unit, places: () -> Unit, type: () -> Unit, modifier: Modifier = Modifier) {
    val steps = FileDialogPaths.steps(here)
    val scroll = rememberScrollState()
    // The end of a long path is what matters: where one is.
    LaunchedEffect(here, scroll.maxValue) { scroll.scrollTo(scroll.maxValue) }
    Row(
        modifier.fillMaxWidth().padding(horizontal = 14.dp).border(1.25.dp, role(UiRole.FILE_BOX_FRAME), PATH_BOX).clip(PATH_BOX)
            .pointerInput(Unit) { detectTapGestures(onLongPress = { type() }) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val root = FileDialogPaths.rootOf(here)
        Row(
            Modifier.combinedClickable(onClickLabel = tr("Storages and directories used last"), role = Role.Button, onLongClick = type, onClick = places).padding(start = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.Folder, null, Modifier.size(22.dp), tint = role(UiRole.FILE_ICON_DIRECTORY))
            Text(
                if (FileDialogPaths.isInternal(root)) tr("Internal storage") else root, Modifier.padding(start = 8.dp, top = 11.dp, bottom = 11.dp),
                fontSize = 15.sp, maxLines = 1, color = role(if (steps.size == 1) UiRole.FILE_TEXT else UiRole.FILE_INFO),
            )
            Icon(Icons.Filled.ArrowDropDown, null, Modifier.size(20.dp), tint = role(UiRole.FILE_INFO))
        }
        Row(Modifier.weight(1f).horizontalScroll(scroll).padding(end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            steps.drop(1).forEachIndexed { index, (name, path) ->
                val last = index == steps.lastIndex - 1
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(18.dp), tint = role(UiRole.FILE_INFO))
                Text(
                    name, Modifier.combinedClickable(role = Role.Button, onLongClick = type) { if (!last) go(path) }.padding(horizontal = 8.dp, vertical = 11.dp),
                    fontSize = 15.sp, maxLines = 1, color = role(if (last) UiRole.FILE_TEXT else UiRole.FILE_INFO),
                )
            }
        }
    }
}

@Composable
private fun StorageBar(storage: FileDialogStorage) {
    val used = (storage.total - storage.free).coerceAtLeast(0)
    // Less than a tenth free: the bar and the figure say so in the warning colour.
    val low = storage.free < storage.total / 10
    val bar = role(if (low) UiRole.FILE_STORAGE_LOW else UiRole.FILE_STORAGE)
    Column(Modifier.fillMaxWidth().padding(start = 18.dp, end = 18.dp, top = 8.dp)) {
        Row {
            Text(tr("%1\$s of %2\$s used", FileDialogPaths.size(used), FileDialogPaths.size(storage.total)), Modifier.weight(1f), fontSize = 12.sp, color = role(UiRole.FILE_INFO), maxLines = 1)
            Text(tr("%s free", FileDialogPaths.size(storage.free)), fontSize = 12.sp, color = if (low) bar else role(UiRole.FILE_INFO), maxLines = 1)
        }
        Box(Modifier.padding(top = 3.dp).fillMaxWidth().height(3.dp).background(role(UiRole.FILE_DIVIDER), CircleShape)) {
            Box(Modifier.fillMaxWidth(used.toFloat() / storage.total).height(3.dp).background(bar, CircleShape))
        }
    }
}

/**
 * The list in a box of its own: its count and “New directory” in the head line, then the directory — or,
 * while a search has something to look for, what it found, directory by directory, each under its heading.
 * [filters] are those of the search; their fold-under, when it is open, is the first thing of the list and
 * scrolls with it.
 */
@Composable
private fun ListBox(view: FileDialogView, act: FileDialogDo, wide: Boolean, modifier: Modifier, head: FilterHeadState, filters: FileSearchFilters?, tight: Boolean = false) {
    val all = view.entries
    val search = view.search?.takeIf { !it.idle }
    val found = search?.found
    // One part without a heading for the directory; one part per directory for what a search found.
    val parts: List<FileSearchGroup> = remember(all, view.hidden, view.order, found, search != null) {
        when {
            search == null -> listOf(FileSearchGroup("", "", FileDialogPaths.shown(all.orEmpty(), view.hidden, view.order, null)))
            else -> found?.groups.orEmpty()
        }
    }
    val shown = remember(parts) { parts.flatMap { it.entries } }
    Column(
        modifier.fillMaxWidth().padding(start = 14.dp, top = if (tight) 2.dp else 10.dp, end = 14.dp, bottom = 4.dp).border(1.25.dp, role(UiRole.FILE_BOX_FRAME), LIST_BOX).clip(LIST_BOX),
    ) {
        // [tight]: a search with the keyboard up — the head line gives its room to what was found.
        Row(Modifier.fillMaxWidth().height(if (tight) 32.dp else 48.dp).padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (search != null) {
                Text(trc("search", "Search results"), Modifier.padding(end = 10.dp), fontSize = 14.sp, color = role(UiRole.FILE_INFO), maxLines = 1)
                Text(if (found == null) AnnotatedString(tr("Reading…")) else fileSearchCount(found), Modifier.weight(1f).padding(end = 8.dp), fontSize = 14.sp, color = role(UiRole.FILE_INFO), maxLines = 2, overflow = TextOverflow.Ellipsis)
            } else {
                val count = when {
                    all == null -> tr("Reading…")
                    !view.readable -> ""
                    else -> tr("Directories: %1\$s, files: %2\$s", shown.count { it.isDirectory }, shown.count { !it.isDirectory })
                }
                Text(count, Modifier.weight(1f).padding(end = 8.dp), fontSize = 14.sp, color = role(UiRole.FILE_INFO), maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (search == null && (view.form == FileDialogForm.DIRECTORY || view.form == FileDialogForm.SAVE)) OutlinedButton(act.newDirectory, contentPadding = PaddingValues(start = 12.dp, top = 6.dp, end = 14.dp, bottom = 6.dp)) {
                Icon(Icons.Filled.CreateNewFolder, null, Modifier.size(18.dp), tint = role(UiRole.FILE_ICON_DIRECTORY))
                Spacer(Modifier.width(6.dp))
                Text(tr("New directory"), fontSize = 14.sp, maxLines = 1)
            }
            // Where several files are opened: all that can be taken at once, and none again.
            val takable = remember(shown, view.accepts) { shown.filter { !it.isDirectory && view.accepts(it) } }
            if (view.form == FileDialogForm.OPEN_SEVERAL && takable.isNotEmpty()) {
                val all = takable.all { it.path in view.marked }
                OutlinedButton(act.markAll, contentPadding = PaddingValues(start = 12.dp, top = 6.dp, end = 14.dp, bottom = 6.dp)) {
                    Icon(if (all) Icons.Filled.RemoveDone else Icons.Filled.DoneAll, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (all) tr("Mark none") else tr("Mark all"), fontSize = 14.sp, maxLines = 1)
                }
            }
        }
        Line()
        // A regular expression that cannot be read says why, above the list.
        found?.error?.let { Text(tr("Cannot read this expression: %1\$s", it), Modifier.padding(start = 16.dp, top = 10.dp, end = 16.dp), fontSize = 14.sp, color = role(UiRole.FILE_SEARCH_ERROR)) }
        val says = when {
            search != null -> when {
                found == null || shown.isNotEmpty() || found.error != null -> null
                found.done -> tr("Nothing here fits.")
                else -> tr("Reading…")
            }
            all == null -> null
            !view.readable -> tr("This directory cannot be read.")
            shown.isNotEmpty() -> null
            all.isEmpty() -> tr("Nothing is in this directory.")
            else -> tr("Nothing here fits.")
        }
        // The fold-under of the filters is the first thing of the list.
        val fold: (@Composable () -> Unit)? = if (filters != null && head.open) {
            { FilterFoldUnder(head, filters.groups, filters.clear, Modifier.padding(start = 8.dp, top = 6.dp, end = 8.dp)) }
        } else null
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // As many entries side by side as the box holds: rows of 300 dp, tiles of 104 dp or 168 dp.
            val columns = when (view.look) {
                FileDialogLook.COLUMNS -> (maxWidth / 300.dp).toInt()
                FileDialogLook.LIST, FileDialogLook.COMPACT -> 1
                FileDialogLook.TILES -> (maxWidth / 104.dp).toInt()
                FileDialogLook.LARGE_TILES -> (maxWidth / 168.dp).toInt()
            }.coerceAtLeast(1)
            val tiles = view.look == FileDialogLook.TILES || view.look == FileDialogLook.LARGE_TILES
            val last: @Composable () -> Unit = { if (says != null) Text(says, Modifier.padding(16.dp), fontSize = 15.sp, color = role(UiRole.FILE_INFO)) }
            if (view.look == FileDialogLook.COLUMNS && columns > 1) {
                // Side by side, the entries of one row are as high as the highest of them, so that the line
                // under them runs straight through; a lazy grid would leave each at its own height.
                val state = rememberLazyListState()
                LazyColumn(Modifier.fillMaxSize(), state, contentPadding = PaddingValues(bottom = 8.dp)) {
                    if (fold != null) item(key = "fold") { fold() }
                    parts.forEach { part ->
                        if (part.name.isNotEmpty()) item(key = "in:" + part.path) { FileSearchGroupHead(part, act.go) }
                        items(part.entries.chunked(columns), key = { it.first().path }) { row ->
                            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                                row.forEachIndexed { at, entry ->
                                    Box(Modifier.weight(1f).fillMaxHeight()) {
                                        EntryRow(entry, view, Modifier.fillMaxHeight().told(lastColumn = at == columns - 1), act.tap)
                                    }
                                }
                                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                    if (says != null) item(key = "says") { last() }
                }
                Grip(maxHeight, { state.firstVisibleItemIndex }, { state.layoutInfo.visibleItemsInfo.size }, { state.layoutInfo.totalItemsCount }) { state.scrollToItem(it) }
            } else {
                val state = rememberLazyGridState()
                LazyVerticalGrid(
                    GridCells.Fixed(columns), Modifier.fillMaxSize(), state,
                    contentPadding = PaddingValues(top = if (tiles) 2.dp else 0.dp, bottom = 8.dp),
                ) {
                    if (fold != null) item(key = "fold", span = { GridItemSpan(maxLineSpan) }) { fold() }
                    parts.forEach { part ->
                        if (part.name.isNotEmpty()) item(key = "in:" + part.path, span = { GridItemSpan(maxLineSpan) }) { FileSearchGroupHead(part, act.go) }
                        itemsIndexed(part.entries, key = { _, it -> it.path }) { at, entry ->
                            val told = Modifier.told(lastColumn = at % columns == columns - 1)
                            when (view.look) {
                                FileDialogLook.COLUMNS, FileDialogLook.LIST -> EntryRow(entry, view, told, act.tap)
                                FileDialogLook.COMPACT -> EntryLine(entry, view, wide, told, act.tap)
                                else -> EntryTile(entry, view, act.tap)
                            }
                        }
                    }
                    if (says != null) item(key = "says", span = { GridItemSpan(maxLineSpan) }) { last() }
                }
                Grip(maxHeight, { state.firstVisibleItemIndex }, { state.layoutInfo.visibleItemsInfo.size }, { state.layoutInfo.totalItemsCount }) { state.scrollToItem(it) }
            }
        }
    }
}

/**
 * The scroll bar of a long list, as 白い熊 記事 has it: a grip on a thin line at the right edge. The grip is
 * dragged; every other touch goes through to the list. Nothing is drawn where everything fits.
 */
@Composable
private fun BoxScope.Grip(tall: Dp, first: () -> Int, visible: () -> Int, total: () -> Int, jump: suspend (Int) -> Unit) {
    val more by remember { derivedStateOf { (total() - visible()).coerceAtLeast(0) } }
    if (more == 0) return
    val part by remember { derivedStateOf { (first().toFloat() / more).coerceIn(0f, 1f) } }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val grip = minOf(72.dp, tall / 3)
    val way = tall - grip
    // While it is held, the grip follows the finger; the list follows the grip.
    var held by remember { mutableStateOf(false) }
    var at by remember { mutableFloatStateOf(0f) }
    val top = if (held) with(density) { at.toDp() } else way * part
    Box(Modifier.align(Alignment.TopEnd).padding(end = 2.5.dp).width(1.25.dp).height(tall).background(role(UiRole.FILE_DIVIDER)))
    Box(Modifier.align(Alignment.TopEnd).offset(y = top).size(if (held) 8.dp else 6.dp, grip).background(role(UiRole.FILE_GRIP), CircleShape))
    Box(
        // Keyed by the height alone. How many entries are in view changes while the list runs — rows differ in
        // height, a row is half in view — and a key that changed would end the drag under the finger and leave
        // the grip held. What is left to scroll is read inside the gesture, as it stands at that moment.
        Modifier.align(Alignment.TopEnd).offset(y = top - 10.dp).size(20.dp, grip + 20.dp).pointerInput(tall) {
            val reach = way.toPx().coerceAtLeast(1f)
            detectVerticalDragGestures(
                onDragStart = { held = true; at = reach * part },
                onDragEnd = { held = false },
                onDragCancel = { held = false },
            ) { change, moved ->
                change.consume()
                at = (at + moved).coerceIn(0f, reach)
                scope.launch { jump(Math.round(at / reach * more)) }
            }
        },
    )
}

/** The thin line that tells an entry from the next: under it, and beside it where another column follows. */
@Composable
private fun Modifier.told(lastColumn: Boolean): Modifier {
    val line = role(UiRole.FILE_ROW_LINE)
    return drawBehind {
        val thick = 1.dp.toPx()
        drawLine(line, Offset(0f, size.height - thick / 2), Offset(size.width, size.height - thick / 2), thick)
        if (!lastColumn) drawLine(line, Offset(size.width - thick / 2, 0f), Offset(size.width - thick / 2, size.height), thick)
    }
}

private val STAMP get() = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT)

/**
 * A directory is entered by a tap. A file is marked by one where files are opened, with a thick frame;
 * elsewhere, and where it cannot be taken, it stands back and answers nothing.
 */
@Composable
private fun EntryRow(entry: FileDialogEntry, view: FileDialogView, told: Modifier, tap: (FileDialogEntry) -> Unit) {
    val (taken, ink, marked) = standing(entry, view)
    Row(
        Modifier.fillMaxWidth().then(told).padding(horizontal = 4.dp)
            .then(if (marked) Modifier.border(3.dp, role(UiRole.FILE_MARK), MARK) else Modifier)
            .clip(MARK).clickable(enabled = taken, role = Role.Button) { tap(entry) }
            .padding(horizontal = 10.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (entry.isDirectory) Icon(Icons.Filled.Folder, null, Modifier.size(24.dp), tint = role(UiRole.FILE_ICON_DIRECTORY))
        else Icon(kindIcon(entry.name), null, Modifier.size(24.dp), tint = ink)
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(entry.name, fontSize = 16.sp, lineHeight = 19.sp, color = ink, maxLines = 2, overflow = TextOverflow.Ellipsis)
            val stamp = remember(entry.modified) { STAMP.format(Date(entry.modified)) }
            Text(if (entry.isDirectory) stamp else "$stamp · ${FileDialogPaths.size(entry.size)}", fontSize = 13.sp, lineHeight = 15.sp, color = role(UiRole.FILE_INFO), maxLines = 1)
        }
    }
}

/** What an entry is to the form that is open: whether a tap does something, its colour, whether it is marked, whether it stands in full colour. */
private data class Standing(val taken: Boolean, val ink: Color, val marked: Boolean, val bright: Boolean)

@Composable
private fun standing(entry: FileDialogEntry, view: FileDialogView): Standing {
    val opening = view.form == FileDialogForm.OPEN || view.form == FileDialogForm.OPEN_SEVERAL
    val bright = entry.isDirectory || (opening && view.accepts(entry))
    // When saving, a file that is there stands back and yet answers: a tap takes its name.
    return Standing(bright || view.form == FileDialogForm.SAVE, role(if (bright) UiRole.FILE_TEXT else UiRole.FILE_FILE_TEXT), entry.path in view.marked, bright)
}

/** The compact look: one line for each entry — the name, cut in its middle when long, then date and size. */
@Composable
private fun EntryLine(entry: FileDialogEntry, view: FileDialogView, wide: Boolean, told: Modifier, tap: (FileDialogEntry) -> Unit) {
    val (taken, ink, marked) = standing(entry, view)
    Row(
        // The mark's frame is 2 dp here: at 3 dp it would cut the tails of the letters on so low a line.
        Modifier.fillMaxWidth().then(told).padding(horizontal = 4.dp)
            .then(if (marked) Modifier.border(2.dp, role(UiRole.FILE_MARK), MARK) else Modifier)
            .clip(MARK).clickable(enabled = taken, role = Role.Button) { tap(entry) }
            .padding(horizontal = 8.dp, vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (entry.isDirectory) Icon(Icons.Filled.Folder, null, Modifier.size(16.dp), tint = role(UiRole.FILE_ICON_DIRECTORY))
        else Icon(kindIcon(entry.name), null, Modifier.size(16.dp), tint = ink)
        Text(entry.name, Modifier.padding(start = 8.dp).weight(1f), fontSize = 14.sp, lineHeight = 17.sp, color = ink, maxLines = 1, overflow = TextOverflow.MiddleEllipsis)
        val stamp = remember(entry.modified) { STAMP.format(Date(entry.modified)) }
        val beside = when {
            wide && entry.isDirectory -> stamp
            wide -> "$stamp · ${FileDialogPaths.size(entry.size)}"
            entry.isDirectory -> ""
            else -> FileDialogPaths.size(entry.size)
        }
        if (beside.isNotEmpty()) Text(beside, Modifier.padding(start = 10.dp), fontSize = 12.sp, lineHeight = 16.sp, color = role(UiRole.FILE_INFO), maxLines = 1)
    }
}

/**
 * The looks with tiles: the picture of a file where it has one, else its icon, and the name below. Tight:
 * an icon is as large as a picture would be, and the tiles stand close, with no line between them.
 */
@Composable
private fun EntryTile(entry: FileDialogEntry, view: FileDialogView, tap: (FileDialogEntry) -> Unit) {
    val (taken, ink, marked, bright) = standing(entry, view)
    val large = view.look == FileDialogLook.LARGE_TILES
    val picture = if (entry.isDirectory) null else view.picture(entry)
    Column(
        Modifier.fillMaxWidth().padding(1.dp)
            .then(if (marked) Modifier.border(3.dp, role(UiRole.FILE_MARK), MARK) else Modifier)
            .clip(MARK).clickable(enabled = taken, role = Role.Button) { tap(entry) }.padding(start = 4.dp, top = 4.dp, end = 4.dp, bottom = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // The box has the proportion of the directory's drawing, five to four, so that a directory fills it as a
        // picture does. An icon is drawn with a margin inside its square; it is enlarged by just that margin.
        Box(Modifier.fillMaxWidth().aspectRatio(if (large) 4f / 3f else 5f / 4f).clip(RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            when {
                picture != null -> Image(picture, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop, alpha = if (bright) 1f else 0.45f)
                entry.isDirectory -> Icon(Icons.Filled.Folder, null, Modifier.fillMaxSize().scale(1.5f), tint = role(UiRole.FILE_ICON_DIRECTORY))
                else -> Icon(kindIcon(entry.name), null, Modifier.fillMaxSize().scale(1.2f), tint = ink)
            }
        }
        Text(entry.name, Modifier.padding(top = 1.dp), fontSize = 13.sp, lineHeight = 15.sp, color = ink, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (large) Text(
            if (entry.isDirectory) STAMP.format(Date(entry.modified)) else FileDialogPaths.size(entry.size),
            fontSize = 12.sp, lineHeight = 14.sp, color = role(UiRole.FILE_INFO), maxLines = 1,
        )
    }
}

/**
 * The small pictures of the tiles: a picture or a video as it looks, a package by its icon. Made off the
 * main thread, only for what is on screen, and kept while the app lives.
 */
internal object FileDialogPictures {
    private val kept = LruCache<String, ImageBitmap>(160)

    private fun key(entry: FileDialogEntry) = "${entry.path}|${entry.modified}|${entry.size}"

    fun kept(entry: FileDialogEntry): ImageBitmap? = kept[key(entry)]

    suspend fun make(context: Context, entry: FileDialogEntry): ImageBitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val file = File(entry.path)
            val kind = FileDialogPaths.kindOf(entry.name).orEmpty()
            val edge = 360
            when {
                kind.startsWith("image/") -> runCatching { ThumbnailUtils.createImageThumbnail(file, Size(edge, edge), null) }.getOrNull() ?: run {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(entry.path, bounds)
                    var sample = 1
                    while (bounds.outWidth / (sample * 2) >= edge && bounds.outHeight / (sample * 2) >= edge) sample *= 2
                    BitmapFactory.decodeFile(entry.path, BitmapFactory.Options().apply { inSampleSize = sample })
                }
                kind.startsWith("video/") -> ThumbnailUtils.createVideoThumbnail(file, Size(edge, edge), null)
                entry.name.endsWith(".apk", ignoreCase = true) -> context.packageManager.getPackageArchiveInfo(entry.path, 0)?.applicationInfo
                    ?.apply { sourceDir = entry.path; publicSourceDir = entry.path }?.loadIcon(context.packageManager)?.toBitmap(192, 192)
                else -> null
            }?.asImageBitmap()?.also { kept.put(key(entry), it) }
        }.getOrNull()
    }
}

/** The picture of [entry] for a tile: at once where it is kept, else as soon as it is made. */
@Composable
internal fun fileDialogPicture(entry: FileDialogEntry): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    return produceState(FileDialogPictures.kept(entry), entry.path, entry.modified) {
        if (value == null) value = FileDialogPictures.make(context, entry)
    }.value
}

/**
 * The name the file gets, when saving: labelled, in a box that is heavier while it is written in. The
 * keyboard comes with a tap on the field, not by itself.
 */
@Composable
private fun NameField(value: String, onChange: (String) -> Unit, labelled: Boolean) {
    var written by remember { mutableStateOf(false) }
    val accent = role(UiRole.FILE_ICON_NAME)
    val ink = role(UiRole.FILE_FIELD_TEXT)
    Column(Modifier.fillMaxWidth().padding(start = 14.dp, top = 6.dp, end = 14.dp)) {
        if (labelled) Row(Modifier.padding(start = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Edit, null, Modifier.size(16.dp), tint = accent)
            Spacer(Modifier.width(6.dp))
            Text(tr("File name"), fontSize = 14.sp, fontWeight = FontWeight.Bold, color = role(UiRole.FILE_LABEL))
        }
        Row(
            Modifier.fillMaxWidth().border(if (written) 2.dp else 1.25.dp, role(UiRole.FILE_FIELD_FRAME), PATH_BOX).padding(horizontal = 12.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.AutoMirrored.Filled.InsertDriveFile, null, Modifier.size(24.dp), tint = accent)
            BasicTextField(
                value = value, onValueChange = onChange, singleLine = true,
                textStyle = TextStyle(color = ink, fontSize = 17.sp), cursorBrush = SolidColor(ink),
                modifier = Modifier.weight(1f).padding(start = 10.dp, top = 11.dp, bottom = 11.dp).onFocusChanged { written = it.isFocused },
            )
        }
    }
}

/** Cancel and the operation, at the right; the operation repeats the icon of the head, in its colour. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Foot(view: FileDialogView, act: FileDialogDo, icon: ImageVector, tint: Color) {
    val ready = when (view.form) {
        FileDialogForm.DIRECTORY -> true
        FileDialogForm.SAVE -> FileDialogPaths.isName(view.name)
        else -> view.marked.isNotEmpty()
    }
    val label = when {
        view.form == FileDialogForm.DIRECTORY -> tr("Use this directory")
        view.form == FileDialogForm.SAVE -> tr("Save")
        view.form == FileDialogForm.OPEN_SEVERAL && view.marked.isNotEmpty() -> tr("Open %s", view.marked.size)
        else -> trc("file", "Open")
    }
    FlowRow(
        Modifier.fillMaxWidth().padding(start = 14.dp, top = 6.dp, end = 14.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        OutlinedButton(act.cancel) {
            Icon(Icons.Filled.Close, null, Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(tr("Cancel"), fontSize = 16.sp, maxLines = 1)
        }
        Button(act.done, enabled = ready) {
            Icon(icon, null, Modifier.size(20.dp), tint = if (ready) tint else tint.copy(alpha = 0.38f))
            Spacer(Modifier.width(8.dp))
            Text(label, fontSize = 16.sp, maxLines = 1)
        }
    }
}

/** “New directory”: its name is asked, it is made in [parent], and the dialog goes into it. */
@Composable
private fun NewDirectoryPrompt(parent: File, onMade: (File) -> Unit, onDismiss: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var fault by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("New directory")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(name, { name = it.replace('\n', ' '); fault = null }, singleLine = true, isError = fault != null, label = { Text(tr("Name")) })
                fault?.let { Text(it, color = role(UiRole.DELETE)) }
            }
        },
        dismissButton = { OutlinedButton(onDismiss) { Text(tr("Cancel")) } },
        confirmButton = {
            Button(
                {
                    val wanted = name.trim()
                    val made = File(parent, wanted)
                    fault = when {
                        '/' in wanted || wanted == "." || wanted == ".." -> tr("A name cannot contain “/”.")
                        made.exists() -> tr("“%s” is already there.", wanted)
                        !made.mkdir() -> tr("The directory could not be made.")
                        else -> null
                    }
                    if (fault == null) onMade(made)
                },
                enabled = name.isNotBlank(),
            ) { Text(tr("Create")) }
        },
    )
}

/** A path, typed or pasted: the dialog goes there — into a directory, or to where a file lies. */
@Composable
private fun PathPrompt(here: String, onGo: (File) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf(here) }
    var fault by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Go to a path")) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(text, { text = it.replace('\n', ' '); fault = null }, singleLine = true, isError = fault != null, label = { Text(trc("file", "Path")) })
                fault?.let { Text(it, color = role(UiRole.DELETE)) }
            }
        },
        dismissButton = { OutlinedButton(onDismiss) { Text(tr("Cancel")) } },
        confirmButton = {
            Button(
                {
                    val wanted = File(FileDialogPaths.typed(text))
                    val to = if (wanted.isDirectory) wanted else wanted.parentFile?.takeIf { wanted.isFile }
                    if (to != null) onGo(to) else fault = tr("Nothing is at this path.")
                },
                enabled = text.isNotBlank(),
            ) { Text(trc("file", "Go")) }
        },
    )
}

/** What a place of the app holds to ask for a file or a directory: `launch` shows the dialog. */
class FileAsk<I>(private val show: (I) -> Unit) {
    fun launch(input: I) = show(input)
}

/**
 * Asks for a directory. `launch` takes where to begin — a path, an address, or null for where the dialog
 * was used last. The answer is the directory's address (its path: [FileDialogPaths.pathOf]), or null.
 */
@Composable
fun rememberDirectoryAsk(purpose: String, onResult: (Uri?) -> Unit): FileAsk<Uri?> {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree(), onResult)
    var asked by rememberSaveable { mutableStateOf(false) }
    var start by rememberSaveable { mutableStateOf("") }
    if (asked) FileDialog(
        FileDialogForm.DIRECTORY, start, purpose,
        onDone = { asked = false; onResult(Uri.fromFile(File(it.first()))) }, onDismiss = { asked = false; onResult(null) },
    )
    return remember(picker) {
        FileAsk { from ->
            if (FileDialogPaths.allFiles()) { start = FileDialogPaths.pathOf(from, isTree = true).orEmpty(); asked = true }
            else runCatching { picker.launch(from?.takeIf { it.scheme == "content" }) }
        }
    }
}

/** Asks for one file of the kinds given to `launch`, as MIME types. The answer is its address, or null. */
@Composable
fun rememberOpenFileAsk(purpose: String, onResult: (Uri?) -> Unit): FileAsk<Array<String>> {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), onResult)
    var asked by rememberSaveable { mutableStateOf<Array<String>?>(null) }
    asked?.let { kinds ->
        FileDialog(
            FileDialogForm.OPEN, "", purpose, accepts = { FileDialogPaths.fits(FileDialogPaths.kindOf(it.name), kinds.toList()) },
            pictures = FileDialogPaths.pictures(kinds.toList()),
            onDone = { asked = null; onResult(Uri.fromFile(File(it.first()))) }, onDismiss = { asked = null; onResult(null) },
        )
    }
    return remember(picker) { FileAsk { kinds -> if (FileDialogPaths.allFiles()) asked = kinds else runCatching { picker.launch(kinds) } } }
}

/** As [rememberOpenFileAsk], for several files at once. The answer is empty where nothing was taken. */
@Composable
fun rememberOpenFilesAsk(purpose: String, onResult: (List<Uri>) -> Unit): FileAsk<Array<String>> {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments(), onResult)
    var asked by rememberSaveable { mutableStateOf<Array<String>?>(null) }
    asked?.let { kinds ->
        FileDialog(
            FileDialogForm.OPEN_SEVERAL, "", purpose, accepts = { FileDialogPaths.fits(FileDialogPaths.kindOf(it.name), kinds.toList()) },
            pictures = FileDialogPaths.pictures(kinds.toList()),
            onDone = { paths -> asked = null; onResult(paths.map { Uri.fromFile(File(it)) }) }, onDismiss = { asked = null; onResult(emptyList()) },
        )
    }
    return remember(picker) { FileAsk { kinds -> if (FileDialogPaths.allFiles()) asked = kinds else runCatching { picker.launch(kinds) } } }
}

/**
 * Asks where a file of the kind [mimeType] is saved. `launch` takes the name it is offered under. The
 * answer is the address to write to — `ContentResolver.openOutputStream` makes the file — or null.
 */
@Composable
fun rememberSaveFileAsk(mimeType: String, purpose: String, onResult: (Uri?) -> Unit): FileAsk<String> {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mimeType), onResult)
    var asked by rememberSaveable { mutableStateOf<String?>(null) }
    asked?.let { name ->
        FileDialog(
            FileDialogForm.SAVE, "", purpose, suggested = name,
            onDone = { asked = null; onResult(Uri.fromFile(File(it.first()))) }, onDismiss = { asked = null; onResult(null) },
        )
    }
    return remember(picker) { FileAsk { name -> if (FileDialogPaths.allFiles()) asked = name else runCatching { picker.launch(name) } } }
}
