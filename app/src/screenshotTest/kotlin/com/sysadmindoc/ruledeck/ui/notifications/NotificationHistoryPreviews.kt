package com.sysadmindoc.ruledeck.ui.notifications

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.core.storage.NotificationAppCount
import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryEntity
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** 通知履歴's window over made-up arrivals — rendered because the look is the point of it. */
private val ZONE: ZoneId = ZoneId.of("Europe/Prague")
private fun at(day: Int, hour: Int, minute: Int) = ZonedDateTime.of(2026, 12, day, hour, minute, 0, 0, ZONE).toInstant().toEpochMilli()

private data class App(val pkg: String, val label: String, val colour: Color)

private val JAMI = App("shiroikuma.jami", "白い熊 GNU Jami", Color(0xFF00E5FF))
private val MAIL = App("com.fsck.k9", "K-9 Mail", Color(0xFFFF5252))
private val HIK = App("com.connect.enduser", "Hik-Connect", Color(0xFFFF9100))
private val KOYOMI = App("shiroikuma.koyomi", "白い熊 暦", Color(0xFF69F0AE))

private fun row(id: Long, app: App, day: Int, hour: Int, minute: Int, title: String, text: String, sounded: Boolean = true, state: String = NotificationHistoryEntity.STATE_PANEL) =
    NotificationHistoryEntity(
        id = id, notifKey = "k$id", pkg = app.pkg, appLabel = app.label, channelId = "c", title = title, text = text,
        postedAt = at(day, hour, minute), sounded = sounded, protectedContent = false, state = state, closedAt = 0L,
    )

private val ROWS = listOf(
    row(9, JAMI, 21, 19, 42, "Petr", "Are you coming on Thursday? I have the tickets."),
    row(8, HIK, 21, 19, 30, "Front door", "Doorbell — someone is calling."),
    row(7, MAIL, 21, 18, 5, "Invoice for December", "Dear customer, the invoice is attached.", sounded = false),
    row(6, KOYOMI, 21, 9, 0, "初場所", "The banzuke is published on 2026-12-28.", state = NotificationHistoryEntity.STATE_OPENED),
    row(5, JAMI, 21, 8, 12, "Jana", "Good morning!", state = NotificationHistoryEntity.STATE_DISMISSED),
    row(4, MAIL, 20, 22, 47, "Newsletter", "This week: twelve new articles.", sounded = false, state = NotificationHistoryEntity.STATE_DISMISSED),
    row(3, HIK, 20, 21, 3, "Garden", "Intrusion detected.", state = NotificationHistoryEntity.STATE_DISMISSED),
)
private val APPS = listOf(JAMI, MAIL, HIK, KOYOMI)

@Composable
private fun Window(rows: List<NotificationHistoryEntity>, newCount: Int) {
    RuleDeckTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            NotificationHistoryContent(
                rows = rows,
                counts = APPS.map { a -> NotificationAppCount(a.pkg, a.label, rows.count { it.pkg == a.pkg }) }.filter { it.n > 0 },
                newCount = newCount,
                seenBefore = at(21, 18, 30),
                iconOf = { null },
                colourOf = { pkg -> APPS.first { it.pkg == pkg }.colour },
                canShowMore = false,
                onShowMore = {}, onClose = {}, onSettings = {}, onOpen = {}, onDismiss = {}, onAppSettings = {},
                onHideApp = {}, onHideChannel = {}, onDelete = {},
                zone = ZONE,
                today = LocalDate.of(2026, 12, 21),
            )
        }
    }
}

@PreviewTest
@Preview(widthDp = 400, heightDp = 860)
@Composable
fun NotificationHistoryPreview() = Window(ROWS, newCount = 2)

@PreviewTest
@Preview(widthDp = 400, heightDp = 860)
@Composable
fun NotificationHistoryManyNewPreview() = Window(ROWS, newCount = 99)

@PreviewTest
@Preview(widthDp = 400, heightDp = 700)
@Composable
fun NotificationHistoryEmptyPreview() = Window(emptyList(), newCount = 0)

/**
 * The launcher icon as 雷起動盤 gets it, for six counts, on black as on the desktop. The number is
 * in the system's bold face here — the imported 相撲 font is not in the repository.
 */
@PreviewTest
@Preview(widthDp = 400, heightDp = 280)
@Composable
fun NotificationIconPreview() {
    val context = androidx.compose.ui.platform.LocalContext.current
    Surface(Modifier.fillMaxSize(), color = Color.Black) {
        androidx.compose.foundation.layout.Column {
            listOf(listOf(0, 3, 12), listOf(23, 99, 100)).forEach { line ->
                androidx.compose.foundation.layout.Row {
                    line.forEach { n ->
                        val bitmap = com.sysadmindoc.ruledeck.core.notifications.NotificationIconRenderer.render(
                            context, com.sysadmindoc.ruledeck.core.notifications.KanjiNumber.format(n), android.graphics.Typeface.DEFAULT_BOLD,
                        )
                        androidx.compose.foundation.Image(
                            bitmap.asImageBitmap(), contentDescription = null,
                            modifier = Modifier.weight(1f).padding(10.dp),
                        )
                    }
                }
            }
        }
    }
}
