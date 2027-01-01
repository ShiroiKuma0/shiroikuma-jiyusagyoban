package com.sysadmindoc.ruledeck.ui.share

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ComponentName
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Rect
import android.media.ThumbnailUtils
import android.net.Uri
import android.os.Build
import android.text.TextUtils
import android.util.Base64
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import androidx.core.content.IntentCompat
import androidx.core.graphics.drawable.toBitmap
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.i18n.tr
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.Collator
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.math.roundToInt

/**
 * The share dialog in place of the system's sheet (白い熊, 2026-12-31; the theme's "Share dialog"): what is shared, and with
 * whom. [ShareDialogHost] draws it. Nothing else in the app may start a share. Ported from 白い熊 空中線 (ui/sk/SkShare.kt),
 * the reference for apps built with Compose.
 */
object Share {
    internal class Request(val activity: Activity, val send: Intent)

    internal var request by mutableStateOf<Request?>(null)

    /** The windows that can draw the dialog, the one in front last. */
    internal val hosts = CopyOnWriteArrayList<Activity>()

    /** Shares [send], an ACTION_SEND that is not wrapped into a chooser. The system's sheet comes only where no window of the app is open. */
    fun open(context: Context, send: Intent) {
        ShareStore.attach(context)
        val here = activityOf(context)?.takeIf { it in hosts } ?: hosts.lastOrNull { !it.isDestroyed }
        if (here != null) request = Request(here, send)
        else context.startActivity(Intent.createChooser(send, tr("Share")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    internal fun activityOf(context: Context): Activity? = generateSequence(context) { (it as? ContextWrapper)?.baseContext }.filterIsInstance<Activity>().firstOrNull()
}

/**
 * What the dialog keeps: the order, the hidden apps, the direct targets and what was changed on a pill. A file of its own,
 * which travels with the appearance settings (SettingsBackup).
 */
internal object ShareStore {
    const val FILE = "share_dialog"
    const val ORDER = "share_order"
    const val HIDDEN = "share_hidden"
    const val LINKS = "share_links"
    const val EDITS = "share_edits"

    @Volatile private var app: Context? = null

    /** Raised by every write, so that what is drawn from the store is drawn anew. */
    var version by mutableIntStateOf(0)
        private set

    fun attach(context: Context) { if (app == null) app = context.applicationContext }

    private val prefs get() = app?.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun text(key: String): String = prefs?.getString(key, "").orEmpty()

    fun storeText(key: String, value: String) = storeTexts(mapOf(key to value))

    /** All in one write: a link, its place and its edits never stand apart. */
    fun storeTexts(texts: Map<String, String>) {
        prefs?.edit()?.apply { texts.forEach { (key, value) -> if (value.isEmpty()) remove(key) else putString(key, value) } }?.apply()
        version++
    }
}

/**
 * One pill of the dialog as it is by itself: an app, or with [link] a place inside of one. [icon] is the icon of the app behind
 * it, null when that is gone; [label] is the original name, by which the first order goes.
 */
class ShareTarget internal constructor(val key: String, val label: String, internal val icon: ImageBitmap?, val app: ComponentName?, internal val link: ShareLink?) {
    /** The picture the destination came with. */
    internal val picture: ImageBitmap? = link?.picture?.let { ShareIcons.unpacked(it) }
}

/**
 * A direct target: a destination inside another app, such as one paired device or one chat. What [destination] is, only that
 * app knows. [name] and [picture], a small PNG in Base64, are what the app gave when it was chosen; what was changed since is
 * a [ShareEdit].
 */
internal class ShareLink(val app: String, val destination: String, val name: String, val picture: String? = null) {
    val key: String get() = "link:$app:$destination"
}

/** What was changed on a pill in its editor, only what differs from the pill by itself. [icon] is a key of [SHARE_GLYPHS]; a [picture], an app's icon or one from a file, stands before it. */
internal data class ShareEdit(val name: String?, val icon: String?, val picture: SharePicture?, val color: Int?, val frame: Boolean, val text: Boolean) {
    val changed: Boolean get() = name != null || icon != null || picture != null || color != null
}

/** A picture chosen for a pill: a PNG in Base64, and whether it is the icon of an app or came from a file. */
internal data class SharePicture(val png: String, val ofApp: Boolean) {
    val image: ImageBitmap? by lazy { ShareIcons.unpacked(png) }
}

/**
 * The icon of any app and any picture as the icon of a pill (白い熊, 2026-12-31). Either is kept with the pill as a small PNG,
 * so that it stays when the app or the picture is gone.
 */
internal object ShareIcons {
    /** Every kept picture is a square of this many pixels. */
    const val EDGE = 96

    fun packed(bitmap: Bitmap): String = ByteArrayOutputStream().also { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }.let { Base64.encodeToString(it.toByteArray(), Base64.NO_WRAP) }

    /** As [packed], of a picture that is drawn. */
    fun packedOf(image: ImageBitmap): String = packed(image.asAndroidBitmap())

    fun unpacked(png: String): ImageBitmap? = runCatching { Base64.decode(png, Base64.DEFAULT).let { BitmapFactory.decodeByteArray(it, 0, it.size) }.asImageBitmap() }.getOrNull()

    /** The icon of the app [id]. Not for the main thread. */
    fun ofApp(context: Context, id: String): SharePicture? = runCatching { SharePicture(packed(context.packageManager.getApplicationIcon(id).toBitmap(EDGE, EDGE)), ofApp = true) }.getOrNull()

    /** The middle square of the picture at [uri]; null where it cannot be read. Not for the main thread. */
    fun ofFile(context: Context, uri: Uri): SharePicture? = runCatching { SharePicture(packed(square(context, uri)), ofApp = false) }.getOrNull()

    private fun square(context: Context, uri: Uri): Bitmap {
        if (Build.VERSION.SDK_INT >= 28) {
            val source = if (uri.scheme == "file") ImageDecoder.createSource(File(uri.path!!)) else ImageDecoder.createSource(context.contentResolver, uri)
            // read at the size it is kept in, and turned as the camera says: a large photo is never whole in memory
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val by = EDGE / minOf(info.size.width, info.size.height).toFloat()
                val wide = (info.size.width * by).roundToInt().coerceAtLeast(EDGE); val tall = (info.size.height * by).roundToInt().coerceAtLeast(EDGE)
                decoder.setTargetSize(wide, tall)
                val left = (wide - EDGE) / 2; val top = (tall - EDGE) / 2
                decoder.crop = Rect(left, top, left + EDGE, top + EDGE)
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }
        fun <T> read(options: BitmapFactory.Options, then: (Bitmap?) -> T): T =
            (if (uri.scheme == "file") File(uri.path!!).inputStream() else context.contentResolver.openInputStream(uri)).use { then(BitmapFactory.decodeStream(it, null, options)) }
        val size = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        read(size) { }
        var by = 1
        while (minOf(size.outWidth, size.outHeight) / (by * 2) >= EDGE) by *= 2
        return read(BitmapFactory.Options().apply { inSampleSize = by }) { ThumbnailUtils.extractThumbnail(it!!, EDGE, EDGE) }
    }
}

/** Asks the app (first) to let one of its destinations be chosen, with the present one (second) marked; null = nothing was chosen. */
internal class PickDestination : ActivityResultContract<Pair<String, String?>, PickDestination.Picked?>() {
    class Picked(val destination: String, val label: String?, val picture: String?, val isProtected: Boolean)

    override fun createIntent(context: Context, input: Pair<String, String?>): Intent =
        Intent(ShareTargets.ACTION_PICK).setPackage(input.first).apply { input.second?.let { putExtra(ShareTargets.EXTRA_DESTINATION, it) } }

    override fun parseResult(resultCode: Int, intent: Intent?): Picked? {
        val to = intent?.takeIf { resultCode == Activity.RESULT_OK }?.getStringExtra(ShareTargets.EXTRA_DESTINATION)
        if (to.isNullOrEmpty()) return null
        return Picked(to, intent.getStringExtra(EXTRA_LABEL)?.takeIf { it.isNotBlank() }, picture(intent.getByteArrayExtra(EXTRA_ICON)), intent.getBooleanExtra(EXTRA_PROTECTED, false))
    }

    /** It comes from another app: its size is looked at before it is decoded, and what is kept is encoded anew. One that is not as agreed is left out. */
    private fun picture(bytes: ByteArray?): String? = runCatching {
        if (bytes == null || bytes.size !in 1..MOST_BYTES) return null
        val o = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, o)
        if (o.outMimeType != "image/png" || o.outWidth !in 1..MOST_PX || o.outHeight !in 1..MOST_PX) return null
        val out = ByteArrayOutputStream()
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size).compress(Bitmap.CompressFormat.PNG, 100, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }.getOrNull()

    private companion object {
        const val EXTRA_LABEL = "shiroikuma.extra.SHARE_DESTINATION_LABEL"
        const val EXTRA_ICON = "shiroikuma.extra.SHARE_DESTINATION_ICON"
        const val EXTRA_PROTECTED = "shiroikuma.extra.SHARE_DESTINATION_PROTECTED"
        const val MOST_PX = 96
        const val MOST_BYTES = 128 * 1024
    }
}

/**
 * The apps a share can go to, their order, the hidden ones and the direct targets. The contract between the 白い熊 apps is
 * written down in 書類管理's skui/SkShareDestination.kt: an app that answers [ACTION_PICK] lets one of its destinations be
 * chosen and gives back an opaque text, which goes with every later share.
 */
internal object ShareTargets {
    // named in the manifest's queries
    const val ACTION_PICK = "shiroikuma.action.PICK_SHARE_DESTINATION"
    private const val ACTION_SEND_TO = "shiroikuma.action.SEND_TO_DESTINATION"
    const val EXTRA_DESTINATION = "shiroikuma.extra.SHARE_DESTINATION"

    /** The mark of a window for [ACTION_SEND_TO] that takes a text as it is; the type of its filter does not tell. */
    private const val TAKES_TEXT = "shiroikuma.share.TEXT"

    // ---------------------------------------------------------------- what is kept

    private fun list(key: String): List<String> = runCatching { JSONArray(ShareStore.text(key)).let { a -> List(a.length()) { a.getString(it) } } }.getOrDefault(emptyList())

    private fun packed(list: List<String>) = if (list.isEmpty()) "" else JSONArray(list).toString()
    private fun store(key: String, list: List<String>) = ShareStore.storeText(key, packed(list))

    val order: List<String> get() = list(ShareStore.ORDER)
    val hidden: List<String> get() = list(ShareStore.HIDDEN)
    fun resetOrder() = store(ShareStore.ORDER, emptyList())
    fun hide(key: String, hide: Boolean) = store(ShareStore.HIDDEN, (hidden - key) + if (hide) listOf(key) else emptyList())

    val links: List<ShareLink> get() = runCatching {
        JSONArray(ShareStore.text(ShareStore.LINKS)).let { a -> List(a.length()) { i -> a.getJSONObject(i).let { ShareLink(it.getString("app"), it.getString("destination"), it.optString("name"), it.optString("picture").ifEmpty { null }) } } }
    }.getOrDefault(emptyList())

    private fun packedLinks(links: List<ShareLink>) =
        if (links.isEmpty()) "" else JSONArray(links.map { JSONObject().put("app", it.app).put("destination", it.destination).put("name", it.name).putOpt("picture", it.picture) }).toString()

    /** The edits by the key of their pill. That of an app that is gone stays: it may come back. */
    val edits: Map<String, ShareEdit> get() = runCatching {
        val all = JSONObject(ShareStore.text(ShareStore.EDITS).ifEmpty { "{}" })
        all.keys().asSequence().associateWith { k ->
            all.getJSONObject(k).let { ShareEdit(it.optString("name").ifEmpty { null }, it.optString("icon").ifEmpty { null }, it.optString("picture").ifEmpty { null }?.let { p -> SharePicture(p, it.optBoolean("ofApp")) }, if (it.has("color")) it.getInt("color") else null, it.optBoolean("frame"), it.optBoolean("text")) }
        }
    }.getOrDefault(emptyMap())

    private fun packedEdits(edits: Map<String, ShareEdit>): String {
        if (edits.isEmpty()) return ""
        val all = JSONObject()
        edits.forEach { (k, e) ->
            all.put(k, JSONObject().putOpt("name", e.name).putOpt("icon", e.icon).putOpt("picture", e.picture?.png).putOpt("color", e.color).apply { if (e.picture?.ofApp == true) put("ofApp", true); if (e.frame) put("frame", true); if (e.text) put("text", true) })
        }
        return all.toString()
    }

    fun storeEdit(key: String, edit: ShareEdit?) = ShareStore.storeText(ShareStore.EDITS, packedEdits(if (edit == null) edits - key else edits + (key to edit)))

    /**
     * Puts [link] in the place of the one with the key [old], or before all others when that is null. Another destination is
     * another key: its place in the order and its edits go along, all in one write. False, with nothing written, when another
     * pill has the destination already.
     */
    fun save(old: String?, link: ShareLink, edit: ShareEdit?): Boolean {
        val key = link.key; val now = links
        if (key != old && now.any { it.key == key }) return false
        val at = now.indexOfFirst { it.key == old }
        ShareStore.storeTexts(mapOf(
            ShareStore.LINKS to packedLinks(if (at >= 0) now.toMutableList().also { it[at] = link } else now + link),
            ShareStore.ORDER to packed(moved(order, old, key)),
            ShareStore.EDITS to packedEdits((edits - key).let { if (old == null) it else it - old }.let { if (edit == null) it else it + (key to edit) }),
        ))
        return true
    }

    /** The [order] with [key] in the place of [old], or first where there was none. */
    internal fun moved(order: List<String>, old: String?, key: String): List<String> = when (old) {
        key -> order
        null -> listOf(key) + (order - key)
        else -> (order - key).map { if (it == old) key else it }
    }

    fun remove(link: ShareLink) = ShareStore.storeTexts(mapOf(
        ShareStore.LINKS to packedLinks(links.filter { it.key != link.key }), ShareStore.ORDER to packed(order - link.key), ShareStore.EDITS to packedEdits(edits - link.key),
    ))

    /** Keeps the order that is [shown]. Apps that do not take what is shared now stay behind the one they used to follow. */
    fun keepOrder(shown: List<String>) = store(ShareStore.ORDER, merged(order, shown))

    internal fun merged(before: List<String>, shown: List<String>): List<String> {
        val now = shown.toSet()
        val first = before.takeWhile { it !in now }
        val behind = HashMap<String, MutableList<String>>()
        var last: String? = null
        before.forEach { key -> if (key in now) last = key else last?.let { behind.getOrPut(it) { ArrayList() } += key } }
        return first + shown.flatMap { listOf(it) + behind[it].orEmpty() }
    }

    // ---------------------------------------------------------------- who takes it

    /** Every app that takes [send], in the order that is kept; a new one keeps to the alphabet behind those with a place. Not for the main thread. */
    fun of(context: Context, send: Intent, iconPx: Int): List<ShareTarget> {
        val pm = context.packageManager; val hide = hidden.toSet(); val names = Collator.getInstance()
        // a mail with its receiver has something for a direct target when it carries a file or a text; an empty one has not (白い熊, 2026-12-31)
        val bare = send.hasExtra(Intent.EXTRA_EMAIL) && !send.hasExtra(Intent.EXTRA_STREAM) && send.getCharSequenceExtra(Intent.EXTRA_TEXT).isNullOrBlank()
        val direct = if (bare) emptyList() else links.map { target(context, it, iconPx) }
        val apps = pm.queryIntentActivities(send, PackageManager.MATCH_DEFAULT_ONLY).filter { it.activityInfo.exported && it.activityInfo.packageName != context.packageName }
            .map { ComponentName(it.activityInfo.packageName, it.activityInfo.name) to it }.distinctBy { it.first }.filter { it.first.flattenToString() !in hide }
            .map { (at, info) -> ShareTarget(at.flattenToString(), info.loadLabel(pm).toString(), runCatching { info.loadIcon(pm).toBitmap(iconPx, iconPx).asImageBitmap() }.getOrNull(), at, null) }
            .sortedWith { a, b -> names.compare(a.label, b.label) }
        val places = order.withIndex().associate { it.value to it.index }
        return (direct + apps).sortedBy { places[it.key] ?: Int.MAX_VALUE }
    }

    /** The pill of a direct target. Not for the main thread where there are many. */
    fun target(context: Context, link: ShareLink, iconPx: Int) =
        ShareTarget(link.key, link.name, runCatching { context.packageManager.getApplicationIcon(link.app).toBitmap(iconPx, iconPx).asImageBitmap() }.getOrNull(), null, link)

    /** The name of an app that is hidden; its address where it is no longer installed. */
    fun label(context: Context, key: String): String =
        edits[key]?.name ?: runCatching { context.packageManager.let { pm -> pm.getActivityInfo(ComponentName.unflattenFromString(key)!!, 0).loadLabel(pm).toString() } }.getOrDefault(key)

    /** The apps that have places of their own to offer: package and name. */
    fun offering(context: Context): List<Pair<String, String>> = context.packageManager.let { pm ->
        pm.queryIntentActivities(Intent(ACTION_PICK), PackageManager.MATCH_DEFAULT_ONLY).filter { it.activityInfo.exported && it.activityInfo.packageName != context.packageName }
            .map { it.activityInfo.packageName to it.activityInfo.applicationInfo.loadLabel(pm).toString() }.distinct()
    }

    // ---------------------------------------------------------------- on its way

    /** The files of [send], one or many. */
    private fun streams(send: Intent): List<Uri> =
        if (send.action == Intent.ACTION_SEND_MULTIPLE) IntentCompat.getParcelableArrayListExtra(send, Intent.EXTRA_STREAM, Uri::class.java).orEmpty()
        else listOfNotNull(IntentCompat.getParcelableExtra(send, Intent.EXTRA_STREAM, Uri::class.java))

    /** Hands [send] to [target]. */
    fun send(activity: Activity, send: Intent, target: ShareTarget) {
        val problem = try {
            if (target.link == null) {
                // a task of its own for the other app, as the system's sheet gives it; a file may be read by the one who takes it
                val read = if (streams(send).isEmpty()) 0 else Intent.FLAG_GRANT_READ_URI_PERMISSION
                activity.startActivity(Intent(send).setComponent(target.app).addFlags(Intent.FLAG_ACTIVITY_NEW_DOCUMENT or Intent.FLAG_ACTIVITY_MULTIPLE_TASK or read))
                null
            } else deliver(activity, send, target.link)
        } catch (_: ActivityNotFoundException) { tr("It could not be handed over.") } catch (_: SecurityException) { tr("It could not be handed over.") } catch (_: java.io.IOException) { tr("It could not be handed over.") }
        if (problem != null) Toast.makeText(activity, problem, Toast.LENGTH_LONG).show()
    }

    /** The window with which the app [link] is in takes something of this [type] over our screen. */
    private fun windowOf(context: Context, link: ShareLink, type: String, fits: (ActivityInfo) -> Boolean = { true }): ComponentName? =
        context.packageManager.queryIntentActivities(Intent(ACTION_SEND_TO).setPackage(link.app).setType(type), PackageManager.MATCH_DEFAULT_ONLY or PackageManager.GET_META_DATA)
            .firstOrNull { it.activityInfo.exported && fits(it.activityInfo) }?.activityInfo?.let { ComponentName(it.packageName, it.name) }

    /**
     * To a place inside another app. A text or a link goes as it is where the app says that it takes that, else as a small
     * file. Of a mail only the files go, or without files the text, never the address. Null where all went well, else what to say.
     */
    private fun deliver(activity: Activity, send: Intent, link: ShareLink): String? {
        val files = streams(send)
        val text = send.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString().orEmpty()
        if (files.isEmpty()) windowOf(activity, link, "text/plain") { it.metaData?.getBoolean(TAKES_TEXT) == true }?.let { window ->
            activity.startActivity(Intent(ACTION_SEND_TO).setComponent(window).setType("text/plain").putExtra(EXTRA_DESTINATION, link.destination).putExtra(Intent.EXTRA_TEXT, text))
            return null
        }
        val uris = files.ifEmpty { listOf(textFile(activity, text)) }
        // the type of a mail is that of the letter, not of the files in it
        val ofMail = if (send.hasExtra(Intent.EXTRA_EMAIL)) files.map { activity.contentResolver.getType(it) }.distinct().singleOrNull() ?: "*/*" else null
        val type = if (files.isNotEmpty()) ofMail ?: send.type ?: "*/*" else if (uris[0].toString().endsWith(".html")) "text/html" else "text/plain"
        // first the app's own small dialog over our screen, else its ordinary share
        val to = listOf(ACTION_SEND_TO, if (uris.size > 1) Intent.ACTION_SEND_MULTIPLE else Intent.ACTION_SEND).firstNotNullOfOrNull { action ->
            val ask = Intent(action).setPackage(link.app).setType(type)
            activity.packageManager.queryIntentActivities(ask, PackageManager.MATCH_DEFAULT_ONLY).firstOrNull { it.activityInfo.exported }?.let { ask.setComponent(ComponentName(it.activityInfo.packageName, it.activityInfo.name)) }
        } ?: return tr("The app of this target is no longer there.")
        // the transfer may outlive the window it began in, and with it the right to read
        uris.forEach { runCatching { activity.grantUriPermission(link.app, it, Intent.FLAG_GRANT_READ_URI_PERMISSION) } }
        to.putExtra(EXTRA_DESTINATION, link.destination).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (uris.size == 1) to.putExtra(Intent.EXTRA_STREAM, uris[0]) else to.putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
        // the system fills the clip data for its own send actions only, and the right to read goes by the clip data
        to.clipData = ClipData(null, arrayOf(type), ClipData.Item(uris[0])).apply { uris.drop(1).forEach { addItem(ClipData.Item(it)) } }
        activity.startActivity(to)
        return null
    }

    /** An address becomes a small page that leads to it, so that a tap opens it; other text stays text. Files of earlier days are cleared away. */
    private fun textFile(context: Context, text: String): Uri {
        val root = File(context.cacheDir, "share"); val now = System.currentTimeMillis()
        root.listFiles().orEmpty().filter { now - it.lastModified() > 24 * 3600 * 1000L }.forEach { it.deleteRecursively() }
        val dir = File(root, now.toString()).apply { mkdirs() }
        val plain = text.trim(); val address = Regex("(?i)https?://\\S+").matches(plain)
        val name = (if (address) Uri.parse(plain).host.orEmpty() else plain.lineSequence().firstOrNull().orEmpty()).map { if (it in "\\/:*?\"<>|" || it.isISOControl()) '_' else it }.joinToString("").trim().take(60).ifEmpty { context.getString(R.string.app_name) }
        val file = File(dir, name + if (address) ".html" else ".txt")
        file.writeText(if (!address) text else TextUtils.htmlEncode(plain).let { "<!DOCTYPE html>\n<html><head><meta charset=\"utf-8\"><title>$it</title><meta http-equiv=\"refresh\" content=\"0;url=$it\"></head>\n<body><p><a href=\"$it\">$it</a></p></body></html>\n" })
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}
