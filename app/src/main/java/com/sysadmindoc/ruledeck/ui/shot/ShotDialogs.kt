package com.sysadmindoc.ruledeck.ui.shot

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.sysadmindoc.ruledeck.core.shot.ShotTag
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import com.sysadmindoc.ruledeck.ui.components.dialogFrame
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val PANEL = RoundedCornerShape(22.dp)

/** The ground every dialog of the window stands on: the dialog colours, the yellow frame. */
@Composable
private fun Panel(title: String, onDismiss: () -> Unit, buttons: @Composable RowScope.() -> Unit, content: @Composable () -> Unit) = Dialog(onDismiss) {
    Column(
        Modifier.fillMaxWidth().background(role(UiRole.DIALOG_GROUND), PANEL).dialogFrame(PANEL).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, color = role(UiRole.DIALOG_TITLE))
        content()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), content = buttons)
    }
}

@Composable
private fun FilterLine(value: String, hint: String, onChange: (String) -> Unit) {
    val ink = role(UiRole.DIALOG_BODY)
    BasicTextField(
        value = value, onValueChange = { onChange(it.replace('\n', ' ')) }, singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = ink), cursorBrush = SolidColor(role(UiRole.DIALOG_FRAME)),
        modifier = Modifier.fillMaxWidth().border(1.25.dp, role(UiRole.DIALOG_FRAME), CircleShape).padding(horizontal = 14.dp, vertical = 10.dp),
        decorationBox = { field ->
            if (value.isEmpty()) Text(hint, style = MaterialTheme.typography.bodyLarge, color = ink.copy(alpha = 0.5f))
            field()
        },
    )
}

private val CHIP = PaddingValues(horizontal = 12.dp, vertical = 6.dp)

/**
 * The tags of the list as chips, in the groups of its headlines. A tag is never typed into a name: the
 * line above only narrows the chips, by the written form or by any of the other words of a tag, so that
 * “phil” finds 「哲学」 and “sumo” finds 「相撲」.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ShotTagsDialog(tags: List<ShotTag>, chosen: List<String>, onToggle: (String) -> Unit, onDismiss: () -> Unit) {
    var filter by remember { mutableStateOf("") }
    Panel(tr("Tags"), onDismiss, buttons = { Button(onDismiss) { Text(tr("Done")) } }) {
        FilterLine(filter, tr("Find a tag")) { filter = it }
        val shown = tags.filter { it.fits(filter) }
        Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (shown.isEmpty()) Text(tr("No tag of the list fits."), style = MaterialTheme.typography.bodyMedium, color = role(UiRole.DIALOG_BODY))
            // What is chosen stands first, so that it can be seen and taken back without looking for it.
            val groups = (if (chosen.isEmpty() || filter.isNotBlank()) emptyList() else listOf(tr("Chosen") to tags.filter { it.name in chosen })) +
                shown.groupBy { it.group }.map { (group, of) -> group to of }
            groups.forEach { (group, of) ->
                if (group.isNotEmpty()) Text(group, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = role(UiRole.DIALOG_TITLE))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    of.forEach { tag ->
                        val word: @Composable RowScope.() -> Unit = { Text(tag.name, maxLines = 1) }
                        if (tag.name in chosen) Button({ onToggle(tag.name) }, contentPadding = CHIP, content = word)
                        else OutlinedButton({ onToggle(tag.name) }, contentPadding = CHIP, content = word)
                    }
                }
            }
        }
    }
}
