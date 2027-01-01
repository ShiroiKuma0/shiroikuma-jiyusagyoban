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
import com.sysadmindoc.ruledeck.core.shot.ShotTagList
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

// The search of the file dialog (白い熊, 2026-12-31): the field with its pills, the three ways, the info, the
// tag help with the panel of all tags, results by directory under the filters, and an expression that
// cannot be read. Folded (392 dp) and open (780 dp).

private const val DAY = 86_400_000L
private const val NEW_YEAR = 1_798_675_200_000L
private fun found(directory: String, name: String, daysAgo: Int, size: Long) =
    FileDialogEntry("/sdcard/tmp/$directory/$name", name, false, NEW_YEAR - daysAgo * DAY, size)

private val TAG_LIST = ShotTagList.parse(
    """
    * 文化
    - 相撲 :: sumo Sumō
    - 茶道 :: tea
    - 書道 :: calligraphy
    - 音楽 :: music
    * 学問
    - 歴史 :: history
    - 哲学 :: philosophy
    - 言語 :: language
    """.trimIndent(),
)

private val RESULTS = listOf(
    FileSearchGroup(
        "/sdcard/tmp/Documents/相撲", "/ Documents / 相撲",
        listOf(
            found("Documents/相撲", "相撲入門 (山田) -- [227] (2019) 相撲.pdf", 24, 4_299_161),
            found("Documents/相撲", "Sumo basics (Smith) -- [227] (2018~2020) 相撲 歴史.epub", 31, 2_464_154),
            found("Documents/相撲", "番付の読み方 (佐藤) -- [227] (2019) 相撲 歴史.pdf", 47, 1_205_862),
            found("Documents/相撲", "稽古帳 (田中) -- [227] (2019) 相撲 稽古.pdf", 90, 831_488),
        ),
    ),
    FileSearchGroup(
        "/sdcard/tmp/Download", "/ Download",
        listOf(
            found("Download", "sumo-banzuke_2026-11.jpg", 40, 3_480_221),
            found("Download", "Grand Sumo highlights -- (2026) 相撲.mp4", 12, 88_107_584),
        ),
    ),
)

private val FOUND = FileSearchFound(
    groups = RESULTS, found = 13, listed = 13, total = 4218, done = true,
    kinds = listOf(FileSearchKind.PICTURES to 1, FileSearchKind.VIDEOS to 3, FileSearchKind.DOCUMENTS to 7, FileSearchKind.OTHER to 2),
    codes = listOf("[227]" to 9, "[007]" to 2), years = listOf("(2019)" to 6, "(2018~2020)" to 2, "(2026)" to 1),
    tags = listOf("相撲" to 11, "歴史" to 4, "稽古" to 1), untagged = 2,
    allCodes = listOf("[227]" to 38, "[007]" to 12, "[7]" to 9),
    allYears = listOf("(2019)" to 54, "(2020)" to 61, "(2018~2020)" to 4, "(2024)" to 72),
    allTags = listOf("相撲" to 412, "哲学" to 204, "音楽" to 140, "歴史" to 98, "言語" to 77, "茶道" to 31, "書道" to 27, "相撲_歴史" to 18, "相談" to 7, "稽古" to 6, "番付" to 5, "相場" to 4, "旅行" to 3),
)

@Composable
private fun Searching(
    search: FileDialogSearchView,
    form: FileDialogForm = FileDialogForm.OPEN,
    look: FileDialogLook = FileDialogLook.LIST,
    filtersOpen: Boolean = false,
) = RuleDeckTheme {
    // Whether the filters are folded out is a setting on the phone; a preview says how it wants them.
    val head = rememberFilterHead("file_search").also { it.open = filtersOpen }
    Box(Modifier.fillMaxSize().background(role(UiRole.FILE_SURROUND)).padding(10.dp)) {
        FileDialogPanel(
            FileDialogView(
                form, "A book to read", "/sdcard/tmp", FileDialogStorage(1_012_000_000_000, 58_100_000_000),
                entries = RESULTS.flatMap { it.entries }.take(5), search = search.copy(found = search.found ?: FOUND, list = TAG_LIST), look = look,
                marked = setOf(RESULTS[0].entries[1].path),
            ),
            FileDialogDo(),
            head = head,
        )
    }
}

private fun typed(text: String) = FileDialogSearchView().typed(text)

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchEmptyPreview() = Searching(FileDialogSearchView(found = FileSearchFound(total = 4218, done = true)))

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchNamePreview() = Searching(typed("sumo"))

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchTagsPreview() = Searching(typed("sumo -- [227] 相"))

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchFiltersPreview() = Searching(typed("sumo -- 相撲 ").copy(chips = setOf(FileSearchKind.DOCUMENTS.chip, FileSearchChip.TAG + "歴史")))

// The filters folded out: the head, the path and the storage bar step aside.
@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchFiltersOpenPreview() = Searching(
    typed("sumo -- 相撲 ").copy(chips = setOf(FileSearchKind.DOCUMENTS.chip, FileSearchChip.TAG + "歴史")), filtersOpen = true,
)

@PreviewTest @Preview(widthDp = 780, heightDp = 800) @Composable
fun FileDialogSearchFiltersOpenWidePreview() = Searching(typed("sumo"), look = FileDialogLook.COLUMNS, filtersOpen = true)

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchAllTagsPreview() = Searching(typed("sumo -- 相撲 歴史 ").copy(allTags = true))

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchInfoNamePreview() = Searching(typed("sumo").copy(info = true))

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchInfoTagsPreview() = Searching(typed("sumo -- [227] 2019").copy(info = true))

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchInfoRegexPreview() = Searching(typed("^sumo.*\\.pdf$").copy(regex = true, info = true))

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchRegexErrorPreview() = Searching(
    typed("^sumo.*\\.(pdf").copy(regex = true, found = FileSearchFound(total = 4218, done = true, error = "Unclosed group")),
)

@PreviewTest @Preview(widthDp = 392, heightDp = 800) @Composable
fun FileDialogSearchSavePreview() = Searching(typed("sumo"), form = FileDialogForm.SAVE)

@PreviewTest @Preview(widthDp = 780, heightDp = 800) @Composable
fun FileDialogSearchTagsWidePreview() = Searching(typed("sumo -- [227] 相"), look = FileDialogLook.COLUMNS)

@PreviewTest @Preview(widthDp = 780, heightDp = 800) @Composable
fun FileDialogSearchInfoTagsWidePreview() = Searching(typed("sumo -- [227] 2019").copy(info = true))

@PreviewTest @Preview(widthDp = 780, heightDp = 800) @Composable
fun FileDialogSearchInfoRegexWidePreview() = Searching(typed("^sumo.*\\.pdf$").copy(regex = true, info = true))

@PreviewTest @Preview(widthDp = 780, heightDp = 800) @Composable
fun FileDialogSearchAllTagsWidePreview() = Searching(typed("sumo -- 相撲 歴史 ").copy(allTags = true))

// With the keyboard up there is little room: the search keeps it for what it found.
@PreviewTest @Preview(widthDp = 392, heightDp = 420) @Composable
fun FileDialogSearchLowPreview() = Searching(typed("sumo -- 相"))
