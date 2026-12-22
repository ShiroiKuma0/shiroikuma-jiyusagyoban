package com.sysadmindoc.ruledeck.core.dialog

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import com.sysadmindoc.ruledeck.ui.components.dialogFrame
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

/**
 * `dialog.input` with `size` = `full`: a note, not a value — a text field of many lines that takes
 * nearly the whole screen, the keyboard up from the start (白い熊, 2026-12-21: the typed side of a
 * voice memo).
 *
 * [onFirstInput] is called once, when the text first differs from what the dialog opened with: the
 * memo's recording is thrown away at that moment, because 白い熊 is typing instead of speaking.
 */
@Composable
fun NoteDialog(
    title: String,
    text: String,
    default: String,
    okLabel: String,
    cancelLabel: String,
    onFirstInput: () -> Unit,
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var value by remember { mutableStateOf(default) }
    var typed by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    val shape = RoundedCornerShape(28.dp)
    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Column(
                Modifier
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 20.dp)
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .clip(shape)
                    .background(role(UiRole.DIALOG_GROUND))
                    .dialogFrame(shape),
            ) {
                Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) {
                    if (title.isNotBlank()) {
                        Text(
                            title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    if (text.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                OutlinedTextField(
                    value = value,
                    onValueChange = { v ->
                        if (!typed && v != default) {
                            typed = true
                            onFirstInput()
                        }
                        value = v
                    },
                    singleLine = false,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .focusRequester(focus),
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(onClick = onCancel) { Text(cancelLabel) }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { onConfirm(value) }) { Text(okLabel, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
}
