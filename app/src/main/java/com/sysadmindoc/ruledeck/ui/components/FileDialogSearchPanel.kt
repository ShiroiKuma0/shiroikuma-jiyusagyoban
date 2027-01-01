package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Label
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sysadmindoc.ruledeck.core.files.TagQuery
import com.sysadmindoc.ruledeck.core.files.TagTyping
import com.sysadmindoc.ruledeck.core.shot.ShotTag
import com.sysadmindoc.ruledeck.core.shot.ShotTags
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.i18n.trc
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

/*
 * What the search of the file dialog draws (black-yellow skill, “File dialog”, part “The search”): the
 * field, the line of pills, the info, the tag help, the panel of all tags, the filters and the heading of
 * a directory among the results. All of it is drawn from a [FileDialogSearchView] and answers with a new
 * one, so that the panel can be drawn without a disk. The model is in `FileDialogSearch.kt`.
 */

/** The search as the panel shows it. In [FileDialogView] it is null while nothing is searched for. */
internal data class FileDialogSearchView(
    /** What is typed, with where the cursor stands — a pill or a tag may change the text. */
    val input: TextFieldValue = TextFieldValue(""),
    /** Read as one regular expression. */
    val regex: Boolean = false,
    /** “How to search” is open. */
    val info: Boolean = false,
    /** The panel of all tags is open. */
    val allTags: Boolean = false,
    /** The filters that are on ([FileSearchChip]). */
    val chips: Set<String> = emptySet(),
    /** Null until the search has answered for the first time. */
    val found: FileSearchFound? = null,
    /** The tag list, through which a word finds its tag. */
    val list: List<ShotTag> = emptyList(),
    /** The tag part that “Name” took out of the field; “Tags” puts it back. */
    val dropped: String = "",
) {
    val text: String get() = input.text
    val way: FileSearchWay get() = FileSearchText.way(text, regex)

    /** Nothing typed and nothing chosen: the directory is shown as it is. */
    val idle: Boolean get() = text.isBlank() && chips.isEmpty()

    /** With [text] in the field and the cursor at its end. */
    fun typed(text: String): FileDialogSearchView = copy(input = TextFieldValue(text, TextRange(text.length)))

    /** As it may stand: the panel of all tags belongs to the search by tags and closes with it. */
    fun settled(): FileDialogSearchView = if (allTags && way != FileSearchWay.TAGS) copy(allTags = false) else this
}

private val CARD = RoundedCornerShape(16.dp)

/** The field: a pill on a line of its own. In a search by tags the text from “--” on is bold, in the colour of the tags. */
@Composable
internal fun FileSearchField(search: FileDialogSearchView, change: (FileDialogSearchView) -> Unit) {
    val focus = remember { FocusRequester() }
    val ink = role(UiRole.FILE_TEXT)
    val tagInk = role(UiRole.FILE_SEARCH_TAGS)
    val way = search.way
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    val shown = remember(way, tagInk) {
        VisualTransformation { text ->
            val at = if (way == FileSearchWay.TAGS) TagQuery.divider(text.text)?.first else null
            val styled = if (at == null) text else buildAnnotatedString {
                append(text.text)
                addStyle(SpanStyle(color = tagInk, fontWeight = FontWeight.Bold), at, text.length)
            }
            TransformedText(styled, OffsetMapping.Identity)
        }
    }
    Row(
        Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 6.dp).border(1.25.dp, role(UiRole.FILE_BOX_FRAME), CircleShape).padding(start = 12.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, null, Modifier.size(18.dp), tint = role(UiRole.FILE_TOOL))
        BasicTextField(
            value = search.input, onValueChange = { change(search.copy(input = it.copy(text = it.text.replace('\n', ' ')))) }, singleLine = true,
            textStyle = TextStyle(color = ink, fontSize = 16.sp), cursorBrush = SolidColor(ink), visualTransformation = shown,
            modifier = Modifier.weight(1f).padding(start = 8.dp, top = 9.dp, bottom = 9.dp).focusRequester(focus),
            decorationBox = { field ->
                if (search.text.isEmpty()) Text(tr("Name -- tags"), fontSize = 16.sp, color = role(UiRole.FILE_INFO), maxLines = 1)
                field()
            },
        )
        if (search.text.isNotEmpty()) Box(
            Modifier.size(32.dp).clip(CircleShape).clickable(onClickLabel = tr("Clear the search field"), role = Role.Button) { change(search.typed("")) },
            contentAlignment = Alignment.Center,
        ) { Icon(Icons.Filled.Close, tr("Clear the search field"), Modifier.size(18.dp), tint = role(UiRole.FILE_TOOL)) }
    }
}

/**
 * The line of pills under the field: the three ways a search is read, and “How to search”. The way in use
 * is thick and bold, and so is “How to search” while its info is open. Where they do not fit, the last
 * goes to a second line.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FileSearchPills(search: FileDialogSearchView, change: (FileDialogSearchView) -> Unit) {
    val way = search.way
    FlowRow(
        Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        // “Name” takes the tag part out and keeps it, “Tags” puts it back, or “ -- ” where there was none:
        // which of the two ways it is, the text says.
        WayPill("Aa", role(UiRole.FILE_SEARCH_NAME), trc("search", "Name"), way == FileSearchWay.NAME) {
            val (name, tags) = TagTyping.split(search.text)
            change(if (tags.isNotEmpty()) search.copy(regex = false, dropped = tags).typed(name) else search.copy(regex = false))
        }
        WayPill("--", role(UiRole.FILE_SEARCH_TAGS), trc("search", "Tags"), way == FileSearchWay.TAGS) {
            if (way != FileSearchWay.TAGS) change(
                when {
                    TagQuery.divider(search.text) != null -> search.copy(regex = false)
                    search.dropped.isNotEmpty() -> search.copy(regex = false, dropped = "").typed(search.text + search.dropped)
                    else -> search.copy(regex = false).typed(TagTyping.withDivider(search.text))
                },
            )
        }
        WayPill("^…$", role(UiRole.FILE_SEARCH_REGEX), tr("Regular expression"), way == FileSearchWay.REGEX) { change(search.copy(regex = true)) }
        WayPill(null, role(UiRole.FILE_SEARCH_HELP), tr("How to search"), search.info, Icons.AutoMirrored.Filled.MenuBook) {
            change(search.copy(info = !search.info, allTags = false))
        }
    }
}

@Composable
private fun WayPill(sign: String?, tint: Color, word: String, on: Boolean, icon: ImageVector? = null, onClick: () -> Unit) =
    Row(
        Modifier.height(30.dp).clip(CircleShape).border(if (on) 3.dp else 1.25.dp, role(if (on) UiRole.BUTTON_MAIN_FRAME else UiRole.BUTTON_FRAME), CircleShape)
            .clickable(role = Role.Button, onClick = onClick).padding(horizontal = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) Icon(icon, null, Modifier.size(17.dp), tint = tint)
        else Text(sign.orEmpty(), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = tint, maxLines = 1)
        Text(word, Modifier.padding(start = 5.dp), fontSize = 14.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, color = role(UiRole.FILE_TEXT), maxLines = 1)
    }

/** A tag as a chip: the form written into names, another word that finds it, and how many names carry it. */
@Composable
private fun TagChip(tag: FileSearchTag, on: Boolean, onClick: () -> Unit) {
    val ink = role(UiRole.FILE_SEARCH_TAGS)
    Row(
        Modifier.height(28.dp).clip(CircleShape).border(if (on) 3.dp else 1.25.dp, ink, CircleShape).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(tag.name, fontSize = 13.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal, color = role(UiRole.FILE_TEXT), maxLines = 1)
        if (tag.also.isNotEmpty()) Text(tag.also, Modifier.padding(start = 5.dp), fontSize = 12.sp, color = role(UiRole.FILE_INFO), maxLines = 1)
        if (tag.count > 0) Text(FileTagList.count(tag.count), Modifier.padding(start = 5.dp), fontSize = 12.sp, color = ink, maxLines = 1)
    }
}

/**
 * The tag help of a search by tags: the tags that begin with the word being typed — the most used ones
 * while nothing is typed — and at the end of the line “All tags”, which opens the panel. A tap on a tag
 * completes the word.
 */
@Composable
internal fun FileSearchTagHelp(search: FileDialogSearchView, change: (FileDialogSearchView) -> Unit) {
    val found = search.found ?: FileSearchFound()
    val offered = remember(search.text, found, search.list) { FileSearchText.suggestions(search.text, found, search.list) }
    Row(Modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            offered.forEach { tag -> key(tag.name) { TagChip(tag, on = false) { change(search.typed(TagTyping.complete(search.text, tag.name))) } } }
        }
        Row(
            Modifier.padding(start = 6.dp).height(28.dp).clip(CircleShape)
                .border(if (search.allTags) 3.dp else 1.25.dp, role(if (search.allTags) UiRole.BUTTON_MAIN_FRAME else UiRole.BUTTON_FRAME), CircleShape)
                .clickable(role = Role.Button) { change(search.copy(allTags = !search.allTags, info = false)) }.padding(start = 10.dp, end = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(tr("All tags"), fontSize = 13.sp, fontWeight = if (search.allTags) FontWeight.Bold else FontWeight.Normal, color = role(UiRole.FILE_TEXT), maxLines = 1)
            Icon(Icons.Filled.ArrowDropDown, null, Modifier.size(20.dp), tint = role(UiRole.FILE_TOOL))
        }
    }
}

/** A box under the pills, in the place of the path and the list: the info, or the panel of all tags. It scrolls when the room is short. */
@Composable
private fun Card(title: String, beside: String, close: () -> Unit, modifier: Modifier, content: @Composable () -> Unit) =
    Column(
        modifier.fillMaxWidth().padding(start = 14.dp, end = 14.dp, bottom = 4.dp).border(1.25.dp, role(UiRole.FILE_BOX_FRAME), CARD).clip(CARD)
            .verticalScroll(rememberScrollState()).padding(start = 14.dp, end = 6.dp, bottom = 12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.semantics { heading() }, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = role(UiRole.FILE_TITLE), maxLines = 1)
            Text(beside, Modifier.weight(1f).padding(start = 12.dp), fontSize = 13.sp, color = role(UiRole.FILE_INFO), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Box(Modifier.size(40.dp).clip(CircleShape).clickable(onClickLabel = tr("Close"), role = Role.Button, onClick = close), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Close, tr("Close"), Modifier.size(22.dp), tint = role(UiRole.FILE_TOOL))
            }
        }
        Column(Modifier.padding(end = 8.dp)) { content() }
    }

@Composable
private fun CardWord(word: String) = Text(word, Modifier.padding(top = 10.dp, bottom = 5.dp), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = role(UiRole.FILE_INFO))

/** What the info of one way of searching says: a title, lines, signs with what they mean, examples with what they find, lines at the foot. */
private class InfoText(
    val title: String,
    val lines: List<String>,
    val signs: List<Pair<String, String>> = emptyList(),
    val examples: List<Pair<String, String>>,
    val foot: List<String> = emptyList(),
)

// The words are those of 白い熊 書類管理's search (`sk_fd_info_*`), so that both apps say the same.
@Composable
private fun infoOf(way: FileSearchWay): InfoText = when (way) {
    FileSearchWay.TAGS -> InfoText(
        tr("Search by tags"),
        listOf(
            tr("Before “ -- ” a part of the name, after it tags, codes and years."),
            tr("The form of a name: Title (Author) -- [code] (year) tags.pdf"),
        ),
        examples = listOf(
            "sumo -- 相撲" to tr("sumo in the name, and tagged 相撲"),
            "-- [227]" to tr("Has the code [227]"),
            "-- 2019" to tr("Of the year 2019; (2018~2020) is found too"),
            "-- 相撲 歴史" to tr("Has both tags"),
            "-- 相撲|歴史" to tr("Has either tag"),
            "-- 相撲 -歴史" to tr("Tagged 相撲, but not 歴史"),
            "--" to tr("Everything that is tagged"),
        ),
        foot = listOf(
            tr("With a tag list set, sumo finds 相撲 too."),
            tr("Without “ -- ” the whole name is searched. Upper and lower case are not told apart."),
        ),
    )
    FileSearchWay.REGEX -> InfoText(
        tr("Search by regular expression"),
        listOf(tr("Finds a pattern of characters in the whole name. Upper and lower case are not told apart.")),
        signs = listOf(
            ".   .*" to tr("Any one character / any number of them, also none"),
            "^   $" to tr("The beginning of the name / its end"),
            "[abc]   [0-9]   \\d" to tr("One of those in the brackets / \\d one digit"),
            "*   +   ?   {4}" to tr("What stands before it: any number of times, once or more, once or not at all, four times"),
            "a|b   ( )" to tr("a or b / taken together as one"),
            "\\.   \\[   \\(" to tr("The sign itself, with \\ before it"),
        ),
        examples = listOf(
            "\\.pdf$" to tr("Ends with .pdf"),
            "^IMG_2026" to tr("Begins with IMG_2026"),
            "\\.(jpg|png)$" to tr("Ends with .jpg or .png"),
            "\\[227\\]" to tr("Has [227] in it"),
        ),
    )
    // Three sentences, no examples (白い熊, 2026-12-31), the same in every app.
    FileSearchWay.NAME -> InfoText(
        tr("Search by name"),
        listOf(
            tr("Finds every name that contains the text, in the open directory and in all directories below it."),
            tr("Type “ -- ” to search for tags, codes and years behind it."),
            tr("Capital and small letters are the same."),
        ),
        examples = emptyList(),
    )
}

/**
 * “How to search”, under the pills: what the way in use understands, with examples. A tap on an example
 * puts it into the field and closes the info. On a [narrow] panel each explanation stands under its example.
 */
@Composable
internal fun FileSearchInfo(search: FileDialogSearchView, change: (FileDialogSearchView) -> Unit, narrow: Boolean, modifier: Modifier) {
    val way = search.way
    val info = infoOf(way)
    val ink = role(UiRole.FILE_SEARCH_TAGS)
    val says = TextStyle(fontSize = 14.sp, lineHeight = 19.sp, color = role(UiRole.FILE_TEXT))
    Card(info.title, "", { change(search.copy(info = false)) }, modifier) {
        info.lines.forEach { Text(it, style = says) }
        if (info.signs.isNotEmpty()) {
            CardWord(trc("search", "Signs"))
            info.signs.forEach { (sign, means) ->
                InfoRow(narrow, { Text(sign, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1) }) { Text(means, style = says) }
            }
        }
        if (info.examples.isNotEmpty()) CardWord(tr("Examples (a tap puts them into the search field)"))
        info.examples.forEach { (example, finds) ->
            InfoRow(narrow, {
                Text(
                    example,
                    Modifier.clip(CircleShape).border(1.25.dp, ink, CircleShape)
                        .clickable(role = Role.Button) { change(search.copy(info = false, regex = way == FileSearchWay.REGEX).typed(example)) }
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ink, maxLines = 1,
                )
            }) { Text(finds, style = says) }
        }
        if (info.foot.isNotEmpty()) Column(Modifier.padding(top = 8.dp)) {
            info.foot.forEach { Text(it, fontSize = 13.sp, lineHeight = 17.sp, color = role(UiRole.FILE_INFO)) }
        }
    }
}

// What is explained at the left, the explanation beside it; under it where the panel is narrow.
@Composable
private fun InfoRow(narrow: Boolean, what: @Composable () -> Unit, says: @Composable () -> Unit) =
    if (narrow) Column(Modifier.padding(bottom = 6.dp)) {
        what()
        Box(Modifier.padding(start = 4.dp, top = 2.dp)) { says() }
    } else Row(Modifier.padding(bottom = 5.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(180.dp)) { what() }
        says()
    }

/**
 * The panel of all tags, in the place of the info: the chosen ones, the groups of the tag list, then
 * codes, years and the tags that are not in the list. A tap adds a tag to the search, another removes it.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun FileSearchTagPanel(search: FileDialogSearchView, change: (FileDialogSearchView) -> Unit, modifier: Modifier) {
    val found = search.found ?: FileSearchFound()
    val sections = remember(found, search.list, search.text) { FileSearchText.panel(search.text, found, search.list) }
    Card(tr("Choose tags"), tr("Tap to add, tap again to remove."), { change(search.copy(allTags = false)) }, modifier) {
        if (sections.isEmpty()) Text(
            if (found.done) tr("No name in this directory or below carries a tag.") else tr("Reading…"),
            fontSize = 14.sp, color = role(UiRole.FILE_INFO),
        )
        sections.forEach { section ->
            CardWord(
                when (section.line) {
                    FileSearchText.Line.CHOSEN -> trc("search", "Chosen")
                    FileSearchText.Line.GROUP -> section.heading
                    FileSearchText.Line.TAGS -> trc("search", "Tags")
                    FileSearchText.Line.CODES -> trc("search", "Codes")
                    FileSearchText.Line.YEARS -> trc("search", "Years")
                    FileSearchText.Line.UNLISTED -> tr("Not in the tag list")
                },
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                section.tags.forEach { tag ->
                    // On while the field asks for it — by its own word or by another of the tag list; a tap takes those out.
                    val terms = if (section.raw) listOf(tag.name) else TagTyping.termsOf(search.text, tag.name, search.list)
                    key(tag.name) {
                        TagChip(tag, on = terms.isNotEmpty()) {
                            change(search.typed(if (terms.isNotEmpty()) TagTyping.remove(search.text, terms) else TagTyping.add(search.text, tag.name)))
                        }
                    }
                }
            }
        }
    }
}

/** The filters of a search in the house look: the kinds as the shares of the bar, then kinds, codes, years and tags as lines of chips. */
internal class FileSearchFilters(
    val states: List<FilterState>,
    val chosen: String?,
    val groups: List<FilterGroup>,
    /** What is on, for the row. */
    val tokens: List<FilterItem>,
    val choose: (String?) -> Unit,
    val clear: () -> Unit,
)

internal fun fileSearchKindIcon(kind: FileSearchKind): ImageVector = when (kind) {
    FileSearchKind.PICTURES -> Icons.Filled.Image
    FileSearchKind.VIDEOS -> Icons.Filled.Movie
    FileSearchKind.AUDIO -> Icons.Filled.AudioFile
    FileSearchKind.DOCUMENTS -> Icons.Filled.Description
    FileSearchKind.ARCHIVES -> Icons.Filled.FolderZip
    FileSearchKind.APPS -> Icons.Filled.Android
    FileSearchKind.DIRECTORIES -> Icons.Filled.Folder
    FileSearchKind.OTHER -> Icons.AutoMirrored.Filled.InsertDriveFile
}

// The chips of one line: the most used; the rest is reached by typing.
private const val CHIPS_MOST = 80

@Composable
internal fun fileSearchFilters(search: FileDialogSearchView, change: (FileDialogSearchView) -> Unit): FileSearchFilters {
    val found = search.found ?: FileSearchFound()
    val on = search.chips
    val chosenKind = on.firstOrNull { it.startsWith(FileSearchChip.KIND) }
    val toggle: (String) -> Unit = { chip -> change(search.copy(chips = if (chip in on) on - chip else on + chip)) }
    // Every entry is of exactly one kind: choosing one lets the other go.
    val choose: (String?) -> Unit = { kind ->
        change(search.copy(chips = on.filterNot { it.startsWith(FileSearchChip.KIND) }.toSet() + listOfNotNull(kind.takeIf { it != chosenKind })))
    }
    val states = found.kinds.map { (kind, count) ->
        val name = when (kind) {
            FileSearchKind.PICTURES -> trc("search", "Pictures")
            FileSearchKind.VIDEOS -> trc("search", "Videos")
            FileSearchKind.AUDIO -> trc("search", "Audio")
            FileSearchKind.DOCUMENTS -> trc("search", "Documents")
            FileSearchKind.ARCHIVES -> trc("search", "Archives")
            FileSearchKind.APPS -> trc("search", "Apps")
            FileSearchKind.DIRECTORIES -> trc("search", "Directories")
            FileSearchKind.OTHER -> trc("search", "Other")
        }
        val ink = role(
            when (kind) {
                FileSearchKind.PICTURES -> UiRole.FILE_KIND_PICTURES
                FileSearchKind.VIDEOS -> UiRole.FILE_KIND_VIDEOS
                FileSearchKind.AUDIO -> UiRole.FILE_KIND_AUDIO
                FileSearchKind.DOCUMENTS -> UiRole.FILE_KIND_DOCUMENTS
                FileSearchKind.ARCHIVES -> UiRole.FILE_KIND_ARCHIVES
                FileSearchKind.APPS -> UiRole.FILE_KIND_APPS
                FileSearchKind.DIRECTORIES -> UiRole.FILE_KIND_DIRECTORIES
                FileSearchKind.OTHER -> UiRole.FILE_KIND_OTHER
            },
        )
        FilterState(kind.chip, name, ink, fileSearchKindIcon(kind), count)
    }
    val kindsInk = role(UiRole.FILE_SEARCH_KINDS)
    val kinds = FilterGroup(
        "kind", trc("search", "Kind"), kindsInk, Icons.Filled.Layers,
        listOf(FilterItem("all", tr("All"), kindsInk, Icons.Filled.Layers, count = states.sumOf { it.count }, on = chosenKind == null, fixed = true, onToggle = { choose(null) })) +
            states.map { FilterItem(it.key, it.label, it.color, it.icon, count = it.count, on = it.key == chosenKind, onToggle = { choose(it.key) }) },
    )

    // What was found, the most used first; a chip that is on is always there, or it could not be switched off.
    fun line(id: String, name: String, ink: Color, icon: ImageVector, counted: List<Pair<String, Int>>, belongs: (String) -> Boolean, untagged: Boolean = false): FilterGroup? {
        val counts = counted.toMap()
        val keys = LinkedHashSet<String>()
        counted.take(CHIPS_MOST).forEach { keys += FileSearchChip.TAG + it.first }
        on.forEach { if (it.startsWith(FileSearchChip.TAG) && belongs(it.substring(FileSearchChip.TAG.length))) keys += it }
        val items = ArrayList<FilterItem>()
        if (untagged && (found.untagged > 0 || FileSearchChip.UNTAGGED in on)) items += FilterItem(
            FileSearchChip.UNTAGGED, trc("search", "Untagged"), ink, icon, count = found.untagged, on = FileSearchChip.UNTAGGED in on,
            note = tr("Shows only names without tags."), onToggle = { toggle(FileSearchChip.UNTAGGED) },
        )
        keys.forEach { chip ->
            val tag = chip.substring(FileSearchChip.TAG.length)
            items += FilterItem(
                chip, tag, ink, icon, count = counts[tag] ?: 0, on = chip in on,
                note = tr("Shows only names that carry the tag “%1\$s”. These chips are what the search found, the most used first.", tag), onToggle = { toggle(chip) },
            )
        }
        return if (items.isEmpty()) null else FilterGroup(id, name, ink, icon, items)
    }
    val tagsInk = role(UiRole.FILE_SEARCH_TAGS)
    val groups = listOfNotNull(
        kinds,
        line("codes", trc("search", "Codes"), role(UiRole.FILE_SEARCH_CODES), Icons.Filled.Bookmark, found.codes, { ShotTags.isCode(it) }),
        line("years", trc("search", "Years"), role(UiRole.FILE_SEARCH_YEARS), Icons.Filled.CalendarToday, found.years, { !ShotTags.isCode(it) && ShotTags.isYear(it) }),
        line("tags", trc("search", "Tags"), tagsInk, Icons.AutoMirrored.Filled.Label, found.tags, { !ShotTags.isCode(it) && !ShotTags.isYear(it) }, untagged = true),
    )
    val tokens = groups.flatMap { group -> group.items.filter { it.on && !it.fixed } }
    return FileSearchFilters(states, chosenKind, groups, tokens, choose, clear = { change(search.copy(chips = emptySet())) })
}

/** What stands in the head line of the list while results are shown: how many were found, of how many names read. */
@Composable
internal fun fileSearchCount(found: FileSearchFound): AnnotatedString = buildAnnotatedString {
    pushStyle(SpanStyle(fontWeight = FontWeight.Bold, color = role(UiRole.FILE_TEXT)))
    append(FileTagList.count(found.found))
    pop()
    append(" / " + FileTagList.count(found.total))
    // Still reading: the figures grow.
    if (!found.done) append(" …")
    if (found.listed < found.found) append(" · " + tr("the first %s are listed", FileTagList.count(found.listed)))
}

/** The heading of a directory among the results: the way to it and how many were found in it. A tap goes there. */
@Composable
internal fun FileSearchGroupHead(group: FileSearchGroup, go: (String) -> Unit) =
    Row(
        Modifier.fillMaxWidth().clickable(onClickLabel = tr("Go to this directory"), role = Role.Button) { go(group.path) }.padding(start = 12.dp, end = 12.dp, top = 7.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Folder, null, Modifier.size(18.dp), tint = role(UiRole.FILE_ICON_DIRECTORY))
        Text(
            group.name, Modifier.padding(start = 8.dp).weight(1f, fill = false).semantics { heading() },
            fontSize = 14.sp, fontWeight = FontWeight.Bold, color = role(UiRole.FILE_TEXT), maxLines = 1, overflow = TextOverflow.StartEllipsis,
        )
        Text(FileTagList.count(group.entries.size), Modifier.padding(start = 8.dp), fontSize = 13.sp, color = role(UiRole.FILE_INFO), maxLines = 1)
    }
