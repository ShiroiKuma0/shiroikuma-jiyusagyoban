package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

// The one file dialog in its forms, rendered because the form is a matter of looks: the measures are
// those of 白い熊 書類管理's "Save file" dialog (白い熊, 2026-12-31).

private const val DAY = 86_400_000L
private const val NEW_YEAR = 1_798_675_200_000L

private fun directory(name: String, daysAgo: Int) = FileDialogEntry("/sdcard/tmp/$name", name, true, NEW_YEAR - daysAgo * DAY, 0)
private fun file(name: String, daysAgo: Int, size: Long) = FileDialogEntry("/sdcard/tmp/$name", name, false, NEW_YEAR - daysAgo * DAY, size)

private val SAMPLE = listOf(
    directory("Man on the inside, a -- [7][007]", 7),
    directory("DCIM", 105), directory("Documents", 24), directory("Download", 22), directory("Movies", 47),
    directory("Music", 47), directory("Notifications", 111), directory("Pictures", 1),
    file("shiroikuma-chizu_5.6.0+2026-11-22.20-56.g6b00e99f+016_arm64-v8a.apk", 0, 180_307_582),
    file("shiroikuma-jiyusagyoban_1.8.1+001_arm64-v8a.apk", 0, 18_080_356),
    file("shiroikuma-kxkb_1.5.0+000_arm64-v8a.apk", 0, 44_562_372),
)
private val FILES = SAMPLE.take(1) + SAMPLE.filter { !it.isDirectory } + file("notes.txt", 3, 2_112)
private val STORAGE = FileDialogStorage(1_110_000_000_000, 62_900_000_000)

@Composable
private fun Shown(view: FileDialogView) = RuleDeckTheme {
    Box(Modifier.fillMaxSize().background(role(UiRole.FILE_SURROUND)).padding(10.dp)) { FileDialogPanel(view, FileDialogDo()) }
}

@PreviewTest
@Preview(widthDp = 392, heightDp = 800)
@Composable
fun FileDialogDirectoryPreview() = Shown(FileDialogView(FileDialogForm.DIRECTORY, "Where the picture is saved", "/sdcard/tmp", STORAGE, SAMPLE))

@PreviewTest
@Preview(widthDp = 840, heightDp = 800)
@Composable
fun FileDialogDirectoryWidePreview() = Shown(FileDialogView(FileDialogForm.DIRECTORY, "Where the picture is saved", "/sdcard/〇/[06][742] 切抜", STORAGE, SAMPLE))

@PreviewTest
@Preview(widthDp = 392, heightDp = 800)
@Composable
fun FileDialogOpenPreview() = Shown(
    FileDialogView(
        FileDialogForm.OPEN_SEVERAL, "Packages", "/sdcard/tmp", STORAGE, FILES,
        marked = setOf("/sdcard/tmp/shiroikuma-jiyusagyoban_1.8.1+001_arm64-v8a.apk", "/sdcard/tmp/shiroikuma-kxkb_1.5.0+000_arm64-v8a.apk"),
        accepts = { it.name.endsWith(".apk") },
    ),
)

@PreviewTest
@Preview(widthDp = 392, heightDp = 480)
@Composable
fun FileDialogLowPreview() = Shown(FileDialogView(FileDialogForm.OPEN, "Packages", "/sdcard/tmp", STORAGE, FILES, search = FileDialogSearchView()))

@PreviewTest
@Preview(widthDp = 392, heightDp = 800)
@Composable
fun FileDialogSavePreview() = Shown(FileDialogView(FileDialogForm.SAVE, "A backup of the settings", "/sdcard/tmp", STORAGE, FILES, name = "backup_2026-12-31_18-40-00.zip"))
