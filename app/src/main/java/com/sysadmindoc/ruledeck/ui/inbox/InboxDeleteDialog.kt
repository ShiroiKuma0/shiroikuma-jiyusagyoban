package com.sysadmindoc.ruledeck.ui.inbox

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.opentasker.core.dialog.DialogSize
import com.opentasker.core.dialog.TextDialog
import com.opentasker.core.dialog.dialogIconOf
import com.sysadmindoc.ruledeck.core.inbox.InboxEntry
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.ThemedSwitch

/**
 * The question before a deletion. A voice memo has a toggle “Delete the entry”, on each time the
 * dialog opens: on, the entry goes with its recording; off, only the recording goes and the entry
 * stays with its text (白い熊, 2026-12-24). Title and text say which of the two will happen.
 */
@Composable
internal fun InboxDeleteDialog(
    entry: InboxEntry,
    onDelete: (withEntry: Boolean) -> Unit,
    onCancel: () -> Unit,
    initialWithEntry: Boolean = true,
) {
    val memo = entry.audio.isNotEmpty()
    var withEntry by remember(entry.key) { mutableStateOf(initialWithEntry || !memo) }
    TextDialog(
        title = if (withEntry) tr("Delete this entry?") else tr("Delete the recording?"),
        text = when {
            !memo -> tr("“%1\$s” is removed from the Org file.", entry.title)
            withEntry -> tr("“%1\$s” is removed from the Org file, and its recording is deleted.", entry.title)
            else -> tr("The recording of “%1\$s” is deleted. The entry stays in the inbox with its text.", entry.title)
        },
        okLabel = tr("Delete"), cancelLabel = tr("Cancel"),
        settingsTargets = emptyList(),
        icon = dialogIconOf("delete"), danger = true, cancelIsDefault = true,
        markup = false, size = DialogSize.NORMAL, textScale = 1f,
        extra = if (!memo) null else {
            {
                Row(
                    Modifier.fillMaxWidth().toggleable(withEntry, role = Role.Switch) { withEntry = it },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(tr("Delete the entry"), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(12.dp))
                    ThemedSwitch(checked = withEntry, onCheckedChange = null)
                }
            }
        },
        onOpenSettings = {},
        onConfirm = { onDelete(withEntry) },
        onCancel = onCancel,
    )
}
