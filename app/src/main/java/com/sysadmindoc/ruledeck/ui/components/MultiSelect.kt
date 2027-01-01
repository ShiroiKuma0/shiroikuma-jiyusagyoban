package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.material.icons.filled.FormatPaint
import com.sysadmindoc.ruledeck.i18n.trc
import com.sysadmindoc.ruledeck.i18n.tr
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CopyAll
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

/**
 * Contextual bar shown while a multi-selection is active: count, select-all, clear, delete, and any
 * extra per-tab actions (e.g. "Move to project", shown only when [onMoveToProject] is provided).
 */
@Composable
fun SelectionBar(
    count: Int,
    total: Int,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    onDelete: () -> Unit,
    onMoveToProject: (() -> Unit)? = null,
    // Clipboard actions (Tasks tab only): a ⋮-style copy menu is shown when [onCopy] is provided. Paste is
    // listed only when [onPaste] != null (something is on the clipboard).
    onClone: (() -> Unit)? = null,
    onCopy: (() -> Unit)? = null,
    onCut: (() -> Unit)? = null,
    onPaste: (() -> Unit)? = null,
    // Tasks tab only: sets the copied icon on every marked task; shown once an icon has been copied.
    onPasteIcon: (() -> Unit)? = null,
    // Shown as "$count $noun" — defaults to the item wording; the group bar passes "groups".
    noun: String = "selected",
) {
    val prefs by ThemeStore.state.collectAsState()
    Surface(color = Color(prefs.selectionColor)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconButton(onClick = onClear) { Icon(Icons.Filled.Close, contentDescription = tr("Clear selection")) }
            Text(if (noun == "selected") tr("%1\$s selected", count) else trc("count-noun", "%1\$s %2\$s", count, tr(noun)), style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TextButton(onClick = onSelectAll, enabled = count < total) { Text(tr("Select all")) }
            if (onCopy != null) {
                var menu by remember { mutableStateOf(false) }
                Box {
                    IconButton(onClick = { menu = true }) { Icon(Icons.Filled.ContentCopy, contentDescription = tr("Copy / cut / clone / paste")) }
                    ThemedDropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        onClone?.let { act -> DropdownMenuItem(text = { Text(tr("Clone")) }, icon = Icons.Filled.CopyAll, role = IconRole.SHARE, onClick = { menu = false; act() }) }
                        DropdownMenuItem(text = { Text(tr("Copy")) }, icon = Icons.Filled.ContentCopy, role = IconRole.SHARE, onClick = { menu = false; onCopy() })
                        onCut?.let { act -> DropdownMenuItem(text = { Text(tr("Cut")) }, icon = Icons.Filled.ContentCut, role = IconRole.SHARE, onClick = { menu = false; act() }) }
                        onPaste?.let { act -> DropdownMenuItem(text = { Text(tr("Paste")) }, icon = Icons.Filled.ContentPaste, role = IconRole.SHARE, onClick = { menu = false; act() }) }
                    }
                }
            }
            if (onPasteIcon != null) {
                IconButton(onClick = onPasteIcon) { Icon(Icons.Filled.FormatPaint, contentDescription = tr("Paste icon")) }
            }
            if (onMoveToProject != null) {
                IconButton(onClick = onMoveToProject) { Icon(Icons.AutoMirrored.Filled.DriveFileMove, contentDescription = tr("Move selected to project")) }
            }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = tr("Delete selected")) }
        }
    }
}

/** Confirmation dialog for deleting a multi-selection of [count] items named [noun]. */
@Composable
fun ConfirmDeleteSelected(count: Int, noun: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Delete %1\$s %2\$s?", count, tr(if (count == 1) noun else noun + "s"))) },
        text = { Text(tr("This permanently removes the selected %1\$s.", tr(noun + "s"))) },
        confirmButton = { Button(onClick = onConfirm) { Text(tr("Delete")) } },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}

/**
 * Compact (24dp) selection indicator for a list card's header. Unlike a Material `Checkbox` it doesn't
 * enforce a 48dp touch target, so showing it when a selection starts doesn't grow the card's height —
 * the row's tap (via [selectableItem]) already toggles membership, so the indicator is display-only.
 */
@Composable
fun SelectionCheck(selected: Boolean) {
    Icon(
        if (selected) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
        contentDescription = if (selected) tr("Selected") else tr("Not selected"),
        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(24.dp),
    )
}

/**
 * Long-press starts / extends a multi-selection; a tap toggles the item's membership while a selection
 * is active, otherwise runs [onTapNormal] (the item's usual tap behaviour).
 */
fun Modifier.selectableItem(
    selectionActive: Boolean,
    onLongPress: () -> Unit,
    onToggleSelect: () -> Unit,
    onTapNormal: () -> Unit = {},
): Modifier = this.pointerInput(selectionActive) {
    detectTapGestures(
        onLongPress = { onLongPress() },
        onTap = { if (selectionActive) onToggleSelect() else onTapNormal() },
    )
}
