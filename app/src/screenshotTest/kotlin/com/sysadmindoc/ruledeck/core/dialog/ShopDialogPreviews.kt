package com.sysadmindoc.ruledeck.core.dialog

import com.opentasker.core.dialog.MarkupBody
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme

/**
 * A formatted text with action icons (`{act:…}`), a right-aligned line (`{end}`) and coloured boxes
 * (`::: {color:…}`), rendered offline: the text is what GNU Emacs's 「店 ⇨ 管理」 builds — one box per
 * shop, with its networks as pills. The acts are inert here; in a `dialog.text` a tap closes
 * the dialog and hands the act's value to the task.
 */
private const val SHOPS = """Each shop with its Wi-Fi networks. Tap a network to remove it, 買って for the shop's list.
::: {color:#00C8FF} Arkády {badge:here|#00C8FF|#000000}
{act:close|#00C8FF|nw:0|arkady-wifi-free}{act:close|#00C8FF|nw:1|H&M Free WiFi}{act:close|#00C8FF|nw:2|BITmarkets CAFE}{act:close|#00C8FF|nw:3|Kyoto-Guest}
{act:cart|#00C8FF|list:Arkády|買って 4}
{end}{act:edit|accent|rename:Arkády}{act:wifi|connect|wifi:Arkády}{act:palette|share|colour:Arkády}{act:delete|delete|delete:Arkády}
:::
::: {color:#00E676} Novo
{act:wifi_off|delete|wifi:Novo|no Wi-Fi}
{act:cart|#00E676|list:Novo|買って 1}
{end}{act:edit|accent|rename:Novo}{act:wifi|connect|wifi:Novo}{act:palette|share|colour:Novo}{act:delete|delete|delete:Novo}
:::
{act:add|accent|add:|Add a shop}{act:refresh|words|refresh:}
Last arrival check: 15.40 ✓ Arkády (Wi-Fi × 41)"""

@PreviewTest
@Preview(name = "shop dialog", widthDp = 400, heightDp = 760)
@Composable
fun ShopDialogPreview() {
    RuleDeckTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            Box(Modifier.padding(16.dp)) { MarkupBody(SHOPS, 1.2f) }
        }
    }
}
