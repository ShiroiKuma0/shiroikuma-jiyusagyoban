package com.sysadmindoc.ruledeck.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.sysadmindoc.ruledeck.BuildConfig
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.model.Project
import com.sysadmindoc.ruledeck.core.transfer.LocalizedProjectExport
import com.sysadmindoc.ruledeck.core.transfer.LocalizedProjectExportRun
import com.sysadmindoc.ruledeck.core.transfer.ProjectExportDirectory
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.components.AlertDialog
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.components.rememberDirectoryAsk
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import com.sysadmindoc.ruledeck.ui.components.SelectionChip
import com.sysadmindoc.ruledeck.ui.theme.ThemedSwitch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

/** A language code as a reader knows it: “Czech (cs)” in the app's language. */
internal fun exportLanguageLabel(code: String): String {
    val name = Locale.forLanguageTag(code).getDisplayLanguage(Locale.getDefault())
    return if (name.isBlank() || name.equals(code, ignoreCase = true)) code else "$name ($code)"
}

/**
 * “Export in another language…” for one project: the language (one per recipe the project has),
 * the directory — the one chosen last is offered — and whether step notes go along; then what the
 * export came to. The work is [LocalizedProjectExportRun]; this only asks and shows.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun LocalizedExportDialog(
    project: Project,
    languages: List<String>,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var language by remember { mutableStateOf(languages.firstOrNull().orEmpty()) }
    var directory by remember { mutableStateOf(ProjectExportDirectory.get(context)) }
    var withoutStepNotes by remember { mutableStateOf(true) }
    var busy by remember { mutableStateOf(false) }
    var outcome by remember { mutableStateOf<LocalizedProjectExportRun.Outcome?>(null) }
    val directoryPicker = rememberDirectoryAsk(tr("Where the export goes")) { uri ->
        documentUriToFsPath(uri, isTree = true)?.let {
            directory = it
            ProjectExportDirectory.set(context, it)
        }
    }

    val done = outcome
    if (done != null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(if (done.ok) tr("Exported") else tr("Not exported")) },
            text = {
                Column(
                    Modifier.fillMaxWidth().heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    LocalizedProjectExportRun.describe(done).forEach { line ->
                        Text(line, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            },
            confirmButton = { Button(onClick = onDismiss) { Text(tr("Close")) } },
        )
        return
    }

    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        title = { Text(tr("Export “%1\$s” in another language", project.name)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(tr("Language"), style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    languages.forEach { code ->
                        SelectionChip(label = exportLanguageLabel(code), selected = code == language, enabled = !busy) { language = code }
                    }
                }
                Text(tr("Directory"), style = MaterialTheme.typography.labelMedium)
                Text(
                    directory.ifBlank { tr("No directory chosen yet") },
                    style = MaterialTheme.typography.bodyMedium,
                )
                OutlinedButton(onClick = { directoryPicker.launch(directory.takeIf { it.isNotBlank() }?.let { android.net.Uri.fromFile(java.io.File(it)) }) }, enabled = !busy) {
                    Text(if (directory.isBlank()) tr("Choose a directory…") else tr("Choose another directory…"))
                }
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(tr("Without step notes"), Modifier.weight(1f))
                    ThemedSwitch(checked = withoutStepNotes, onCheckedChange = { withoutStepNotes = it }, enabled = !busy)
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !busy && language.isNotBlank() && directory.isNotBlank(),
                onClick = {
                    busy = true
                    scope.launch {
                        outcome = withContext(Dispatchers.IO) {
                            runCatching {
                                LocalizedProjectExportRun.run(
                                    context = context.applicationContext,
                                    db = RuleDeckApp_NoHilt.db,
                                    appVersion = BuildConfig.VERSION_NAME,
                                    projectName = project.name,
                                    language = language,
                                    directory = directory,
                                    removeStepNotes = withoutStepNotes,
                                )
                            }.getOrElse { error ->
                                LocalizedProjectExportRun.Outcome(
                                    LocalizedProjectExport.Report(
                                        sourceProject = project.name,
                                        language = language,
                                        other = listOf(error.message ?: error.javaClass.simpleName),
                                    ),
                                )
                            }
                        }
                        busy = false
                    }
                },
            ) { Text(if (busy) tr("Exporting…") else tr("Export")) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss, enabled = !busy) { Text(tr("Cancel")) } },
    )
}
