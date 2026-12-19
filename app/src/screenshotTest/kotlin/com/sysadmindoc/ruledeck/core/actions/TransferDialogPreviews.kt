package com.sysadmindoc.ruledeck.core.actions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.android.tools.screenshot.PreviewTest

/**
 * The transfer dialog — the window 「PC へ送る」 shows while files travel.
 *
 * Rendered because it is a system overlay over a phone that is normally locked, and because nearly
 * all of it is drawn by hand (the ring, the speed graph, the icons, the route strip, the cards): a
 * mistake there shows nowhere but on the screen. The moment shown is the proposal's own (白い熊,
 * 2026-12-14): four files — one through, one failed, one in flight, one waiting — at 37 %.
 */
private const val MB = 1_048_576L

private val FILES = listOf(
    "Hafen im Nebel – Aufnahme 12.jpg",
    "Sammlung alter Seekarten – Band 2 (durchgesehene Ausgabe für Bibliotheken, mit Register).epub",
    "Field notes on a long winter journey (second edition, with maps).pdf",
    "Gesamtverzeichnis – sämtliche Tafeln und Register (durchgesehene Ausgabe, Band 1 bis 4).epub",
)
private val SIZES = listOf(MB * 4 / 10, MB * 27 / 10, MB * 68 / 10, MB * 78 / 10)

/** A report every second and a half, at a speed that wanders around 450 KB a second. */
private val REPORTS: List<Long> = run {
    val steps = listOf(300, 380, 340, 420, 470, 390, 360, 440, 500, 520, 470, 430, 450, 480, 440, 460, 450, 447)
    var done = MB * 65 / 10 - steps.sum() * 1536L
    steps.map { step ->
        done += step * 1536L
        done
    }
}

@Composable
private fun Panel(finished: Boolean = false, single: Boolean = false, many: Boolean = false) {
    Box(Modifier.fillMaxSize().background(Color(0xFF202020)), contentAlignment = Alignment.Center) {
        AndroidView(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            factory = { context ->
                TransferDialog.preview(
                    context,
                    title = "PC へ送る",
                    name = if (single) FILES[2] else if (many) "8 件のファイル" else "4 件のファイル",
                    total = if (single) SIZES[2] else if (many) SIZES.sum() * 2 else SIZES.sum(),
                    files = if (single) FILES.subList(2, 3) else if (many) FILES + FILES else FILES,
                    sizes = if (single) SIZES.subList(2, 3) else if (many) SIZES + SIZES else SIZES,
                    route = if (single) "phone hub pc" else "phone direct pc",
                    note = if (single) "中継経由" else "Wi-Fi で直接",
                    reports = if (single) REPORTS.map { it - MB * 4 / 10 } else REPORTS,
                    fileBytes = if (single) null else listOf(SIZES[0], 0L, MB * 61 / 10, 0L) + if (many) listOf(0L, 0L, 0L, 0L) else emptyList(),
                    failed = if (single) emptySet() else setOf(1),
                    finished = finished,
                )
            },
        )
    }
}

@PreviewTest
@Preview(name = "transfer dialog — unfolded", widthDp = 660, heightDp = 1040)
@Composable
fun TransferDialogUnfolded() = Panel()

@PreviewTest
@Preview(name = "transfer dialog — folded", widthDp = 336, heightDp = 744)
@Composable
fun TransferDialogFolded() = Panel()

@PreviewTest
@Preview(name = "transfer dialog — one file, through the hub", widthDp = 336, heightDp = 744)
@Composable
fun TransferDialogSingle() = Panel(single = true)

@PreviewTest
@Preview(name = "transfer dialog — finished", widthDp = 336, heightDp = 300)
@Composable
fun TransferDialogFinished() = Panel(finished = true)

/** More files than the screen holds: the ring, the figures and the route stand still, the files scroll. */
@PreviewTest
@Preview(name = "transfer dialog — folded, eight files", widthDp = 336, heightDp = 744)
@Composable
fun TransferDialogFoldedMany() = Panel(many = true)

@PreviewTest
@Preview(name = "transfer dialog — unfolded, eight files", widthDp = 660, heightDp = 720)
@Composable
fun TransferDialogUnfoldedMany() = Panel(many = true)

