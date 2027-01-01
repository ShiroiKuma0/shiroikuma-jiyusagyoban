package com.sysadmindoc.ruledeck.ui.inbox

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.core.inbox.InboxChild
import com.sysadmindoc.ruledeck.core.inbox.InboxEntry
import com.sysadmindoc.ruledeck.core.inbox.InboxLink
import com.sysadmindoc.ruledeck.core.inbox.InboxSection
import com.sysadmindoc.ruledeck.core.inbox.MemoWave
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** 受信箱's window over made-up entries — rendered because the look is the point of it. */
private val ZONE: ZoneId = ZoneId.of("Europe/Prague")
private fun at(day: Int, hour: Int, minute: Int) = ZonedDateTime.of(2026, 12, day, hour, minute, 0, 0, ZONE).toEpochSecond()

private fun entry(
    key: String, title: String, entered: Long, text: String = "", audio: String = "", transcript: String = "",
    todo: String = "", links: List<InboxLink> = emptyList(), children: List<InboxChild> = emptyList(),
) = InboxEntry(
    key = key, level = 2, todo = todo, title = title,
    tags = if (audio.isEmpty()) emptyList() else listOf("受信箱", "音声覚書"),
    entered = entered, audio = audio, transcript = transcript, text = text, links = links,
    children = if (audio.isNotEmpty() && text.isNotEmpty()) {
        listOf(InboxChild(3, "", if (transcript == "corrected") "転写" else "未修正の転写", emptyList(), text, emptyList(), emptyList())) + children
    } else children,
)

private val SECTION = InboxSection(
    file = "/sdcard/org/todo.org",
    heading = "受信箱",
    entries = listOf(
        entry("a", "Battery line: try 2 dp at the fold", at(20, 7, 41)),
        entry("b", "Objednat filtr do kávovaru", at(20, 8, 3), "Objednat filtr do kávovaru, dva kusy.", "/sdcard/tmp/memo_2026-12-20_08-03-11.wav", "corrected"),
        entry("c", "GNU Emacs 31 on Android — notes", at(20, 13, 20), links = listOf(InboxLink("https://example.org/emacs-31", "https://example.org/emacs-31"))),
        entry("d", "初場所の番付発表", at(22, 16, 2), "The banzuke is published on 2026-12-28; tickets from 10:00."),
        entry("e", "音声覚書", at(22, 18, 40), audio = "/sdcard/tmp/memo_2026-12-22_18-40-02.wav"),
        entry("f", "Ask Petr about the Thursday meeting", at(22, 21, 17), todo = "TODO"),
        entry("g", "Org mode 9.8 — release notes", at(23, 9, 48), links = listOf(InboxLink("https://orgmode.org/Changes.html", "https://orgmode.org/Changes.html"))),
        entry("h", "koupit mléko a chleba cestou domů a taky něco", at(23, 11, 32), "koupit mléko a chleba cestou domů a taky něco k večeři", "/sdcard/tmp/memo_2026-12-23_11-32-40.wav", "uncorrected"),
        entry(
            "i", "Zavolat do servisu kvůli zimním…", at(23, 14, 5),
            "Zavolat do servisu kvůli zimním pneumatikám, nejlépe ve čtvrtek dopoledne.",
            "/sdcard/tmp/memo_2026-12-23_14-05-31.wav", "corrected",
        ),
    ),
)

private val PEAKS = listOf(.3f, .7f, 1f, .5f, .85f, .4f, .65f, 1f, .45f, .25f, .6f, .8f, .4f, .9f, .5f, .7f, .3f, .6f, .95f, .35f, .55f, .2f)
private fun wave(path: String): MemoWave? = if (path.isEmpty()) null else MemoWave(4000L + path.length * 110L, PEAKS)

@Composable
private fun Window(view: InboxView, section: InboxSection? = SECTION, busy: Boolean = false, notice: String = "", open: Int = -1, editing: Int = -1) {
    RuleDeckTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            InboxContent(
                title = "受信箱", section = section, view = view, busy = busy, notice = notice, waveOf = ::wave,
                onView = {}, onClose = {}, onRefresh = {}, onPlay = {}, onLink = {}, onSave = { _, _, _ -> }, onDelete = {},
                zone = ZONE, today = LocalDate.of(2026, 12, 23), initialOpen = open, initialEditing = editing,
            )
        }
    }
}

@PreviewTest
@Preview(widthDp = 400, heightDp = 860)
@Composable
fun InboxRowsPreview() = Window(InboxView.ROWS, open = 8)

@PreviewTest
@Preview(widthDp = 400, heightDp = 860)
@Composable
fun InboxOutlinePreview() = Window(InboxView.OUTLINE)

// The unfolded screen: pills keep their words there.
@PreviewTest
@Preview(widthDp = 920, heightDp = 700)
@Composable
fun InboxRowsWidePreview() = Window(InboxView.ROWS, open = 8)

@PreviewTest
@Preview(widthDp = 920, heightDp = 700)
@Composable
fun InboxOutlineWidePreview() = Window(InboxView.OUTLINE)

@PreviewTest
@Preview(widthDp = 400, heightDp = 860)
@Composable
fun InboxSheetPreview() = Window(InboxView.ROWS, editing = 8)

@PreviewTest
@Preview(widthDp = 400, heightDp = 860)
@Composable
fun InboxAskingPreview() = Window(InboxView.ROWS, section = null, busy = true)

@Composable
private fun Question(entry: InboxEntry, withEntry: Boolean) = RuleDeckTheme {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        InboxDeleteDialog(entry, onDelete = {}, onCancel = {}, initialWithEntry = withEntry)
    }
}

@PreviewTest
@Preview(widthDp = 380, heightDp = 460)
@Composable
fun InboxDeletePreview() = Question(SECTION.entries.last(), withEntry = true)

@PreviewTest
@Preview(widthDp = 380, heightDp = 460)
@Composable
fun InboxDeleteAudioPreview() = Question(SECTION.entries.last(), withEntry = false)

@PreviewTest
@Preview(widthDp = 400, heightDp = 860)
@Composable
fun InboxNoticePreview() = Window(InboxView.ROWS, notice = "Emacs did not answer.", open = 6)
