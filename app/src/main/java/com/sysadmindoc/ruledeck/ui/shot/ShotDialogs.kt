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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.Icon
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
import java.io.File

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

/**
 * Our own way to choose a directory: the path, one step up, and the directories below as rows. Nothing is
 * asked of the system's picker, which shows the phone as it wants it seen and answers with an address
 * instead of a path.
 */
@Composable
internal fun ShotDirectoryDialog(start: String, onChoose: (String) -> Unit, onDismiss: () -> Unit) {
    var here by remember { mutableStateOf(File(start).let { if (it.isDirectory) it else File("/sdcard") }) }
    var below by remember { mutableStateOf<List<File>>(emptyList()) }
    LaunchedEffect(here) {
        below = withContext(Dispatchers.IO) {
            here.listFiles().orEmpty().filter { it.isDirectory && !it.name.startsWith(".") }.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
        }
    }
    Panel(
        tr("Choose directory"), onDismiss,
        buttons = {
            OutlinedButton(onDismiss) { Text(tr("Cancel")) }
            Button({ onChoose(here.path) }) { Text(tr("Use this directory")) }
        },
    ) {
        Text(here.path, style = MaterialTheme.typography.bodyMedium, color = role(UiRole.DIALOG_BODY))
        Column(Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            here.parentFile?.takeIf { it.path != "/" && it.canRead() }?.let { up ->
                RowPill({ here = up }) {
                    Icon(Icons.Filled.ArrowUpward, null, Modifier.size(20.dp))
                    Spacer(Modifier.width(10.dp))
                    Text(tr("Up"), Modifier.weight(1f), maxLines = 1)
                }
            }
            below.forEach { directory ->
                RowPill({ here = directory }) {
                    Text(directory.name, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, Modifier.size(20.dp))
                }
            }
        }
    }
}

/** A row that does something: an outlined pill as wide as the dialog. */
@Composable
private fun RowPill(onClick: () -> Unit, content: @Composable RowScope.() -> Unit) =
    OutlinedButton(onClick, Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp), content = content)

private class ShareTarget(val component: ComponentName, val label: String, val icon: Drawable?)

private fun shareTargets(context: Context): List<ShareTarget> {
    val pm = context.packageManager
    val last = context.getSharedPreferences(ShotHighlightActivity.SHARE_PREFS, Context.MODE_PRIVATE).getString(ShotHighlightActivity.LAST_TARGET, null)
    return pm.queryIntentActivities(Intent(Intent.ACTION_SEND).setType("image/jpeg"), PackageManager.MATCH_DEFAULT_ONLY)
        .filter { it.activityInfo.packageName != context.packageName }
        .map { ShareTarget(ComponentName(it.activityInfo.packageName, it.activityInfo.name), it.loadLabel(pm).toString(), runCatching { it.loadIcon(pm) }.getOrNull()) }
        // The one used last stands first; the rest by name.
        .sortedWith(compareBy<ShareTarget> { it.component.flattenToString() != last }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.label })
}

/** Where the picture goes: every app that takes a picture, each a row with its icon. */
@Composable
internal fun ShotShareDialog(onChoose: (ComponentName) -> Unit, onDismiss: () -> Unit) {
    val context = LocalContext.current
    var targets by remember { mutableStateOf<List<ShareTarget>?>(null) }
    var filter by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { targets = withContext(Dispatchers.IO) { shareTargets(context) } }
    Panel(tr("Share with"), onDismiss, buttons = { OutlinedButton(onDismiss) { Text(tr("Cancel")) } }) {
        val all = targets
        if (all != null && all.size > 8) FilterLine(filter, tr("Find an app")) { filter = it }
        Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            when {
                all == null -> Text(tr("Looking for apps…"), style = MaterialTheme.typography.bodyMedium, color = role(UiRole.DIALOG_BODY))
                all.isEmpty() -> Text(tr("No app takes a picture."), style = MaterialTheme.typography.bodyMedium, color = role(UiRole.DIALOG_BODY))
                else -> all.filter { filter.isBlank() || it.label.contains(filter.trim(), ignoreCase = true) }.forEach { target ->
                    RowPill({ onChoose(target.component) }) {
                        target.icon?.let { icon ->
                            val picture = remember(target.component) { runCatching { icon.toBitmap(96, 96).asImageBitmap() }.getOrNull() }
                            if (picture != null) Image(picture, null, Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(target.label, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
