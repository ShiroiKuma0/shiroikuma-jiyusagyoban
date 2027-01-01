package com.sysadmindoc.ruledeck.ui.share

import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityOptionsCompat
import android.content.ComponentName
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.ui.components.IconRole
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme

// The share dialog as it is drawn: the list, a pill's menu, the editor and its colour picker. The count and the scroll grip
// come from the list's measures and so never show in a preview.

/** A round icon of one colour, standing in for an app's. */
private fun disc(color: Long, ring: Long = 0xFF000000): ImageBitmap = ImageBitmap(96, 96).also { bitmap ->
    val canvas = Canvas(bitmap)
    canvas.drawCircle(Offset(48f, 48f), 46f, Paint().apply { this.color = Color(color) })
    canvas.drawCircle(Offset(48f, 48f), 20f, Paint().apply { this.color = Color(ring) })
}

private fun app(name: String, color: Long) = ShareTarget("p.$name/.Share", name, disc(color), ComponentName("p.$name", ".Share"), null)

private val JAMI = ShareTarget("link:shiroikuma.jami:1", "山田 太郎", disc(0xFF00B0FF), null, ShareLink("shiroikuma.jami", "1", "山田 太郎", ShareIcons.packedOf(disc(0xFFFF3D7F, 0xFFFFFFFF))))
private val CARPET = ShareTarget("link:shiroikuma.mahojutan:pc", "PC", disc(0xFFFF8000), null, ShareLink("shiroikuma.mahojutan", "pc", "PC"))

private val TARGETS = listOf(
    JAMI, CARPET, app("白い熊 書類管理", 0xFFFFFF00), app("白い熊 記事", 0xFF33DD33), app("白い熊 GNU Jami", 0xFF00B0FF), app("白い熊 火狐", 0xFFFF8000),
    app("白い熊 文字", 0xFFAA66FF), app("白い熊 暗記", 0xFFFF3D7F), app("白い熊 地図", 0xFF0066FF), app("白い熊 音声", 0xFF00DDEE),
    app("白い熊 辞書", 0xFFFFFFFF), app("Bluetooth", 0xFF3399FF),
)

private val EDITS = mapOf(
    CARPET.key to ShareEdit(null, "computer", null, 0xFF33DD33.toInt(), frame = true, text = true),
    TARGETS[3].key to ShareEdit("Articles", "book", null, 0xFFFF8800.toInt(), frame = false, text = false),
)

/** A registry that starts nothing: the editor asks for one, a preview has none. */
private val NO_RESULTS = object : ActivityResultRegistryOwner {
    override val activityResultRegistry = object : ActivityResultRegistry() {
        override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {}
    }
}

@Composable
private fun Page(content: @Composable () -> Unit) = RuleDeckTheme {
    CompositionLocalProvider(LocalSharePanelInline provides true, LocalActivityResultRegistryOwner provides NO_RESULTS) {
        Box(Modifier.fillMaxSize().background(Color(0xFF202020)).padding(horizontal = 16.dp, vertical = 8.dp), contentAlignment = Alignment.Center) { content() }
    }
}

@Composable
private fun List(columns: Int) = Page {
    val targets = remember { mutableStateListOf<ShareTarget>().apply { addAll(TARGETS) } }
    ShareList(targets, EDITS, columns, onKeep = {}, onMenu = {}, onAdd = {}, onCancel = {}, onSend = {})
}

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun ShareListPreview() = List(1)

@PreviewTest @Preview(widthDp = 780, heightDp = 800) @Composable
fun ShareListWidePreview() = List(2)

@PreviewTest @Preview(widthDp = 392, heightDp = 500) @Composable
fun ShareMenuPreview() = Page {
    ShareMenu("PC", {}, CARPET, EDITS[CARPET.key]) {
        ShareMenuLine("Edit…", Icons.Rounded.Edit, IconRole.WRITE, opens = true) {}
        ShareMenuLine("Move to the top", Icons.Rounded.VerticalAlignTop) {}
        ShareMenuLine("Move to the bottom", Icons.Rounded.VerticalAlignBottom) {}
        ShareMenuLine("Reset the order", Icons.Rounded.RestartAlt, IconRole.CONNECT) {}
        ShareMenuLine("Remove this target", Icons.Rounded.Delete, destructive = true) {}
    }
}

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun ShareEditorPreview() = Page { ShareEditor(TARGETS[2], isNew = false, isProtected = false, onDismiss = {}) {} }

/** A protected chat, not kept yet, with a glyph, a colour and both switches. */
@PreviewTest @Preview(widthDp = 392, heightDp = 900) @Composable
fun ShareEditorChangedPreview() = Page {
    ShareEditor(JAMI, isNew = true, isProtected = true, onDismiss = {}, start = ShareEdit("Tarō", "person", null, 0xFF00DDEE.toInt(), frame = true, text = true)) {}
}

/** The icon of another app in use: its pill shows it, and no tile is marked. */
@PreviewTest @Preview(widthDp = 780, heightDp = 700) @Composable
fun ShareEditorAppIconWidePreview() = Page {
    ShareEditor(TARGETS[5], isNew = false, isProtected = false, onDismiss = {}, start = ShareEdit(null, null, SharePicture(ShareIcons.packedOf(disc(0xFFAA66FF, 0xFFFFFF00)), ofApp = true), null, frame = false, text = false)) {}
}

@PreviewTest @Preview(widthDp = 392, heightDp = 560) @Composable
fun ShareColorPickerPreview() = Page {
    ShareColorPicker(0xFFAA66FF.toInt(), preview = { SharePreview(CARPET, ShareEdit(null, "computer", null, it, frame = true, text = true)) }, onCancel = {}) {}
}

/** "App icon…": the list of the installed apps, with the house search field and 族. */
@PreviewTest @Preview(widthDp = 392, heightDp = 640) @Composable
fun ShareAppIconListPreview() = Page {
    val apps = listOf("白い熊 GNU Jami" to "shiroikuma.jami", "白い熊 書類管理" to "shiroikuma.shoruikanri", "白い熊 記事" to "shiroikuma.kiji", "白い熊 火狐" to "shiroikuma.kitsune", "Bluetooth" to "com.android.bluetooth", "Camera" to "com.huawei.camera")
        .mapIndexed { i, (name, id) -> ShareApp(id, name, null).apply { icon = disc(listOf(0xFF00B0FF, 0xFFFFFF00, 0xFF33DD33, 0xFFFF8000, 0xFF3399FF, 0xFFFFFFFF)[i]) } }
    ShareAppIconDialog(onDismiss = {}, given = apps) {}
}
