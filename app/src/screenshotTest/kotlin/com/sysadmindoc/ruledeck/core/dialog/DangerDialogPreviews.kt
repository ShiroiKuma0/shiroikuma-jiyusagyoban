package com.opentasker.core.dialog

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme

/**
 * The question a `dialog.text` asks before something that cannot be taken back (白い熊, 2026-11-29:
 * power off and reboot from a launcher shortcut) — a large coloured icon, Cancel as the heavy
 * default pill, OK thin and in the Delete red. Rendered because the form is a matter of looks.
 */
@Composable
private fun Question(title: String, text: String, ok: String, icon: String, color: String) {
    RuleDeckTheme {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            TextDialog(
                title = title, text = text, okLabel = ok, cancelLabel = "キャンセル",
                settingsTargets = emptyList(),
                icon = dialogIconOf(icon), iconColor = color, danger = true, cancelIsDefault = true,
                markup = false, size = DialogSize.NORMAL, textScale = 1f,
                onOpenSettings = {}, onConfirm = {}, onCancel = {},
            )
        }
    }
}

@PreviewTest
@Preview(widthDp = 380, heightDp = 420)
@Composable
fun PowerOffQuestionPreview() =
    Question("電源を切りますか？", "端末の電源が切れます。", "電源を切る", "power", "")

@PreviewTest
@Preview(widthDp = 380, heightDp = 420)
@Composable
fun RebootQuestionPreview() =
    Question("再起動しますか？", "端末が再起動します。", "再起動", "reboot", "connect")
