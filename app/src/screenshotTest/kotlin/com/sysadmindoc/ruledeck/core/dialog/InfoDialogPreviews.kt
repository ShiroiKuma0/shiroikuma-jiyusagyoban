package com.opentasker.core.dialog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.core.dialog.InfoPile
import com.sysadmindoc.ruledeck.core.tunnel.TunnelBoxSamples
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme

/**
 * The information dialog (白い熊, 2026-11-29): what used to be a flash, kept until OK, in boxes —
 * and with every message that has not been dismissed yet, the newest first. Rendered because the
 * form is a matter of looks.
 */
@Composable
private fun Info(pile: InfoPile.Pile) {
    RuleDeckTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            TextDialog(
                title = InfoPile.title(pile), text = InfoPile.body(pile, nowMs = TunnelBoxSamples.NOON + 3_600_000L),
                okLabel = "OK", cancelLabel = null, settingsTargets = emptyList(),
                icon = dialogIconOf(pile.look.icon), iconColor = pile.look.iconColor,
                markup = true, size = dialogSizeOf(pile.look.size), textScale = 1f,
                onlyOkCloses = true, iconInTitle = true,
                onOpenSettings = {}, onConfirm = {}, onCancel = {},
            )
        }
    }
}

/** The Master's own tunnel, just opened: one message. */
@PreviewTest
@Preview(widthDp = 400, heightDp = 620, locale = "ja")
@Composable
fun TunnelOpenedInfoPreview() = Info(
    InfoPile.Pile(
        InfoPile.Look(title = "隧道", icon = "tunnel", iconColor = "connect", size = "large"),
        listOf(InfoPile.Entry(TunnelBoxSamples.NOON, "## 開きました\n" + TunnelBoxSamples.masterUp())),
    ),
)

/** A relay phone: its tunnel was raised, then root was allowed, and neither was dismissed yet. */
@PreviewTest
@Preview(widthDp = 400, heightDp = 860, locale = "ja")
@Composable
fun RelayTwoMessagesInfoPreview() = Info(
    InfoPile.Pile(
        InfoPile.Look(title = "携帯", icon = "phone", iconColor = "message", size = "large"),
        listOf(
            InfoPile.Entry(TunnelBoxSamples.NOON, "## ✓ tunnel on · 30 分\n" + TunnelBoxSamples.slaveUp()),
            InfoPile.Entry(
                TunnelBoxSamples.NOON + 125_000L,
                "## ✓ root on · 10 分\n::: Root\n許可: **12:12:05 まで**\n:::\n" + TunnelBoxSamples.sessions(),
            ),
        ),
    ),
)

/** Many messages on a low screen: the text scrolls, and OK stays in sight — the only way to close it. */
@PreviewTest
@Preview(widthDp = 700, heightDp = 420, locale = "ja")
@Composable
fun ManyMessagesLowScreenInfoPreview() = Info(
    InfoPile.Pile(
        InfoPile.Look(title = "隧道", icon = "lock", iconColor = "share", size = "large"),
        (0 until 4).map { InfoPile.Entry(TunnelBoxSamples.NOON + it * 20_000L, "## 開く / Open\n" + TunnelBoxSamples.masterUp()) },
    ),
)
