package com.sysadmindoc.ruledeck.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

// The five looks of the file dialog's list (白い熊, 2026-12-31), its menus and “Mark all”: the same directory in
// each. The pictures are drawn here; on the phone they are made from the files.

private const val DAY = 86_400_000L
private const val NEW_YEAR = 1_798_675_200_000L
private fun at(name: String, directory: Boolean, daysAgo: Int, size: Long = 0) = FileDialogEntry("/sdcard/tmp/$name", name, directory, NEW_YEAR - daysAgo * DAY, size)

private val MIXED = listOf(
    at("Man on the inside, a -- [7][007]", true, 7), at("切抜", true, 2),
    at("000_2026-12-31_18-29-02_shiroikuma.jiyusagyoban.jpg", false, 0, 412_700),
    at("000_2026-12-31_17-48-15_open-and-directory-dialogs.png", false, 0, 1_204_112),
    at("IMG_20261230_101502.jpg", false, 1, 3_480_221), at("IMG_20261229_164233.jpg", false, 2, 2_911_004),
    at("IMG_20261228_073015.jpg", false, 3, 3_102_655),
    at("shiroikuma-jiyusagyoban_1.8.2+000_arm64-v8a.apk", false, 0, 18_107_584),
    at("shiroikuma-kiji_1.1.39+2026-12-28.12-57.g521a6849+022_arm64-v8a.apk", false, 0, 8_489_742),
    at("音声覚書_2026-12-31_15-22-58.flac", false, 0, 81_879), at("notes.txt", false, 3, 2_112),
)
private val ROOM = FileDialogStorage(1_012_000_000_000, 58_100_000_000)

/** A picture that stands in for a photograph: a sky, a hill, a sun, each in other colours. */
private fun drawn(seed: Int): ImageBitmap {
    val skies = intArrayOf(0xFF27496D.toInt(), 0xFF6B2D5C.toInt(), 0xFF1F6F5C.toInt(), 0xFF8A4B14.toInt(), 0xFF3D3D7A.toInt())
    val hills = intArrayOf(0xFF9CB380.toInt(), 0xFFE0A458.toInt(), 0xFFD9C5B2.toInt(), 0xFF5C8D89.toInt(), 0xFFB56576.toInt())
    val bitmap = Bitmap.createBitmap(240, 240, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    canvas.drawColor(skies[seed % skies.size])
    paint.color = 0xFFF4E285.toInt()
    canvas.drawCircle(60f + 30f * (seed % 4), 70f, 26f, paint)
    paint.color = hills[seed % hills.size]
    canvas.drawCircle(70f, 300f, 150f, paint)
    canvas.drawCircle(210f, 320f, 160f, paint)
    return bitmap.asImageBitmap()
}

private val PICTURES = MIXED.filter { it.name.endsWith(".jpg") || it.name.endsWith(".png") }.mapIndexed { i, e -> e.path to drawn(i) }.toMap()

/** A package's icon: a ring on black, as the sister apps wear it. */
private val PACKAGE: ImageBitmap = Bitmap.createBitmap(240, 240, Bitmap.Config.ARGB_8888).also { bitmap ->
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    canvas.drawColor(0xFF000000.toInt())
    paint.color = 0xFFFFFF00.toInt()
    canvas.drawCircle(120f, 120f, 92f, paint)
    paint.color = 0xFF000000.toInt()
    canvas.drawCircle(120f, 120f, 62f, paint)
}.asImageBitmap()

@Composable
private fun Look(
    look: FileDialogLook,
    menu: FileDialogMenu? = null,
    entries: List<FileDialogEntry> = MIXED,
    form: FileDialogForm = FileDialogForm.OPEN,
    order: FileDialogOrder = FileDialogOrder.NAME,
    marked: Set<String> = setOf("/sdcard/tmp/IMG_20261230_101502.jpg"),
) = RuleDeckTheme {
    Box(Modifier.fillMaxSize().background(role(UiRole.FILE_SURROUND)).padding(10.dp)) {
        FileDialogPanel(
            FileDialogView(
                form, "A picture for the icon", "/sdcard/tmp", ROOM, entries, look = look, order = order,
                marked = marked, accepts = { !it.name.endsWith(".flac") && !it.name.endsWith(".txt") }, menu = menu, places = PLACES,
                picture = {
                    when {
                        it.name.endsWith(".jpg") || it.name.endsWith(".png") -> PICTURES[it.path] ?: androidx.compose.runtime.remember(it.path) { drawn((it.size % 97).toInt()) }
                        it.name.endsWith(".apk") -> PACKAGE
                        else -> null
                    }
                },
            ),
            FileDialogDo(),
        )
    }
}

private val PLACES = listOf(
    FileDialogPlace("/sdcard", "", storage = true), FileDialogPlace("/storage/3A1F-0E2B", "SD card", storage = true),
    FileDialogPlace("/sdcard/〇/[06][742] 切抜", "[06][742] 切抜", storage = false),
    FileDialogPlace("/sdcard/〇/[979] バックアップ/[979][60792] 白い熊 自由作業盤", "[979][60792] 白い熊 自由作業盤", storage = false),
    FileDialogPlace("/sdcard/Download", "Download", storage = false),
)

@PreviewTest
@Preview(widthDp = 392, heightDp = 800)
@Composable
fun FileDialogLookColumnsPreview() = Look(FileDialogLook.COLUMNS, entries = MANY)

@PreviewTest
@Preview(widthDp = 392, heightDp = 800)
@Composable
fun FileDialogLookListPreview() = Look(FileDialogLook.LIST, entries = MANY)

@PreviewTest
@Preview(widthDp = 392, heightDp = 800)
@Composable
fun FileDialogLookCompactPreview() = Look(FileDialogLook.COMPACT, entries = MANY)

@PreviewTest
@Preview(widthDp = 392, heightDp = 800)
@Composable
fun FileDialogLookTilesPreview() = Look(FileDialogLook.TILES, entries = MANY)

@PreviewTest
@Preview(widthDp = 392, heightDp = 800)
@Composable
fun FileDialogLookLargeTilesPreview() = Look(FileDialogLook.LARGE_TILES, entries = MANY)

@PreviewTest
@Preview(widthDp = 392, heightDp = 800)
@Composable
fun FileDialogLookMenuPreview() = Look(FileDialogLook.TILES, menu = FileDialogMenu.LOOK)

// Unfolded, where the difference between columns and one column shows.
@PreviewTest
@Preview(widthDp = 780, heightDp = 800)
@Composable
fun FileDialogLookColumnsWidePreview() = Look(FileDialogLook.COLUMNS, entries = MANY)

@PreviewTest
@Preview(widthDp = 780, heightDp = 800)
@Composable
fun FileDialogLookCompactWidePreview() = Look(FileDialogLook.COMPACT, entries = MANY)

@PreviewTest
@Preview(widthDp = 780, heightDp = 800)
@Composable
fun FileDialogLookTilesWidePreview() = Look(FileDialogLook.TILES, entries = MANY)

// A fuller directory, so that the packing shows.
private val MANY = MIXED + listOf(
    at("Download", true, 22), at("Documents", true, 24), at("Pictures", true, 1),
    at("shiroikuma-chizu_5.6.0+2026-11-22.20-56.g6b00e99f+016_arm64-v8a.apk", false, 0, 180_307_582),
    at("shiroikuma-kxkb_1.5.0+000_arm64-v8a.apk", false, 0, 44_562_372),
    at("shiroikuma-sosa_0.15.0+000_arm64-v8a.apk", false, 0, 210_658_918),
    at("shiroikuma-shoruikanri_1.7.5+2026-10-15.07-33.g93c33396+065_arm64-v8a.apk", false, 0, 11_513_446),
    at("backup_2026-12-30_21-14-09.zip", false, 1, 9_896_527), at("sound-alarms_2026-12-31_18-22-56.json", false, 0, 184_707),
    at("IMG_20261227_190144.jpg", false, 4, 2_740_113), at("IMG_20261226_120903.jpg", false, 5, 3_001_870),
    at("IMG_20261225_083512.jpg", false, 6, 2_655_009), at("readme.md", false, 9, 5_204), at("todo.org", false, 12, 18_330),
)


// The menus of the tools and of the path, and “Mark all” where several files are opened.
@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogMenuOrderPreview() = Look(FileDialogLook.COMPACT, menu = FileDialogMenu.ORDER, order = FileDialogOrder.KIND, entries = MANY)

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogMenuPlacesPreview() = Look(FileDialogLook.LIST, menu = FileDialogMenu.PLACES, entries = MANY)

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSeveralPreview() = Look(
    FileDialogLook.COMPACT, entries = MANY, form = FileDialogForm.OPEN_SEVERAL,
    marked = setOf("/sdcard/tmp/IMG_20261230_101502.jpg", "/sdcard/tmp/IMG_20261229_164233.jpg", "/sdcard/tmp/backup_2026-12-30_21-14-09.zip"),
)

@PreviewTest @Preview(widthDp = 780, heightDp = 800) @Composable
fun FileDialogLookLargeTilesWidePreview() = Look(FileDialogLook.LARGE_TILES, entries = MANY)
