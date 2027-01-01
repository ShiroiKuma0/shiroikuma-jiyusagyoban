package com.sysadmindoc.ruledeck.ui.screens

import com.sysadmindoc.ruledeck.ui.components.InfoSignIcon
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.ThemedSwitch
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import com.sysadmindoc.ruledeck.ui.components.AlertDialog
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.components.rememberOpenFileAsk
import com.sysadmindoc.ruledeck.ui.components.rememberDirectoryAsk
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.sysadmindoc.ruledeck.ui.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.actions.ActionField
import com.sysadmindoc.ruledeck.core.actions.ActionMetadata
import com.sysadmindoc.ruledeck.core.actions.ActionMetadataRegistry
import com.sysadmindoc.ruledeck.core.actions.FieldType
import com.sysadmindoc.ruledeck.core.capabilities.ActionCapabilityRegistry
import com.sysadmindoc.ruledeck.core.capabilities.CapabilityLevel
import com.sysadmindoc.ruledeck.core.engine.ArgLanguage
import com.sysadmindoc.ruledeck.core.engine.SUB_TASK_ACTION_ID
import com.sysadmindoc.ruledeck.core.engine.SUB_TASK_PARAM_PREFIX
import com.sysadmindoc.ruledeck.core.model.ActionSpec
import com.sysadmindoc.ruledeck.ui.components.RgbaColorPickerDialog
import com.sysadmindoc.ruledeck.ui.components.ThemedDropdownMenu
import com.sysadmindoc.ruledeck.ui.theme.DesignSystem
import com.sysadmindoc.ruledeck.widget.WidgetEditor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.outlined.Info
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.os.Environment
import android.provider.DocumentsContract
import com.sysadmindoc.ruledeck.ui.components.DropdownMenuItem
import com.sysadmindoc.ruledeck.ui.components.IconRole
import com.sysadmindoc.ruledeck.ui.components.RoleIcon
import com.sysadmindoc.ruledeck.ui.components.dialogFrame
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.window.Dialog

/**
 * Upstream's picker search, on the fork's metadata.
 *
 * Upstream filters a `LocalizedActionMetadata` triple it builds by resolving three `@StringRes` ids
 * per action. The fork keeps name/description/category as inline strings on [ActionMetadata] itself,
 * so there is nothing to localize first and the filter runs straight over the metadata. Matching
 * covers the display name, the description and the stable action id, so `file.read` finds the action
 * as readily as "Read file" does.
 */
/** The action dialogs take almost the whole page: this share of its width and of its height. */
private const val PAGE_DIALOG_WIDTH = 0.96f
private const val PAGE_DIALOG_HEIGHT = 0.94f

internal fun filterActionPickerItems(
    items: List<ActionMetadata>,
    query: String,
): List<ActionMetadata> {
    val normalizedQuery = query.trim()
    if (normalizedQuery.isEmpty()) return items
    return items.filter { item ->
        item.name.contains(normalizedQuery, ignoreCase = true) ||
            item.description.contains(normalizedQuery, ignoreCase = true) ||
            tr(item.name).contains(normalizedQuery, ignoreCase = true) ||
            tr(item.description).contains(normalizedQuery, ignoreCase = true) ||
            item.id.contains(normalizedQuery, ignoreCase = true)
    }
}

@Composable
internal fun ActionPickerDialog(
    onDismiss: () -> Unit,
    onSelect: (ActionMetadata) -> Unit,
) {
    var query by rememberSaveable { mutableStateOf("") }
    // The fork's metadata is inline strings, so the catalogue needs no locale rekeying — build it once.
    val allActions = remember { ActionMetadataRegistry.all().toList() }
    val filteredActions = remember(allActions, query) { filterActionPickerItems(allActions, query) }
    val actionGroups = remember(filteredActions) {
        filteredActions
            .groupBy { it.category }
            .toSortedMap()
            .map { (category, actions) -> category to actions.sortedBy { it.name } }
    }
    AlertDialog(
        // Almost the whole page, in width and height (白い熊, 2026-11-24): the list shows as many
        // actions, and as much of each description, as the screen can hold.
        modifier = Modifier.fillMaxWidth(PAGE_DIALOG_WIDTH).fillMaxHeight(PAGE_DIALOG_HEIGHT),
        properties = DialogProperties(usePlatformDefaultWidth = false),
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_add_action)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(DesignSystem.Spacing.sm)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.action_picker_search_label)) },
                    placeholder = { Text(stringResource(R.string.action_picker_search_hint)) },
                    trailingIcon = if (query.isNotEmpty()) {
                        {
                            TextButton(onClick = { query = "" }) {
                                Text(stringResource(R.string.action_picker_clear_search))
                            }
                        }
                    } else {
                        null
                    },
                    singleLine = true,
                )
                if (actionGroups.isEmpty()) {
                    Text(
                        stringResource(R.string.action_picker_no_results),
                        modifier = Modifier.padding(vertical = 24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(DesignSystem.Spacing.sm),
                    ) {
                        actionGroups.forEach { (category, actions) ->
                            item(key = "category-$category") {
                                Text(
                                    tr(category),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp),
                                )
                            }
                            items(actions, key = { it.id }) { metadata ->
                                val capability = ActionCapabilityRegistry.get(metadata.id)
                                Card(
                                    onClick = { onSelect(metadata) },
                                    enabled = capability.canAdd,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    ),
                                    // In every static scheme surfaceVariant IS the dialog's own
                                    // container colour, so compositing it over itself at any alpha
                                    // yields the same colour: the enabled/disabled distinction the
                                    // two alphas were meant to draw was mathematically zero.
                                    border = BorderStroke(
                                        width = 1.dp,
                                        color = if (capability.canAdd) {
                                            MaterialTheme.colorScheme.outline
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                ) {
                                    // The category's icon in its role colour leads the row; name,
                                    // description and reason share the one label edge after it.
                                    val (categoryIcon, categoryRole) = actionCategoryIcon(category)
                                    Row(
                                        Modifier.padding(12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(DesignSystem.Spacing.sm),
                                    ) {
                                        RoleIcon(categoryIcon, categoryRole, Modifier.size(20.dp))
                                        Column(verticalArrangement = Arrangement.spacedBy(DesignSystem.Spacing.xs)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(DesignSystem.Spacing.sm),
                                            ) {
                                                Text(tr(metadata.name), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                                if (capability.level != CapabilityLevel.Supported) {
                                                    StatusPill(
                                                        if (capability.level == CapabilityLevel.Unsupported) stringResource(R.string.label_unsupported) else stringResource(R.string.label_setup),
                                                        if (capability.level == CapabilityLevel.Unsupported) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                                    )
                                                }
                                            }
                                            Text(tr(metadata.description), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            if (capability.level != CapabilityLevel.Supported) {
                                                Text(tr(capability.reason), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(stringResource(R.string.action_close)) } },
    )
}

/**
 * Older spellings a form field still reads its value from, keyed by (action id, field key). The
 * editor migrates the value into the current field, so on save the stale key must NOT be carried
 * over — it would sit alongside the edited one and shadow it. See [preservedActionArgs].
 */
private val LEGACY_ARG_ALIASES: Map<Pair<String, String>, String> = mapOf(
    ("brightness.set" to "brightness") to "level",
    ("screenshot.take" to "path") to "filename",
    ("file.read" to "var") to "variable",
    ("file.write" to "text") to "content",
    ("file.append" to "text") to "content",
    ("file.list" to "var") to "variable",
    ("http.get" to "var") to "variable",
    ("http.post" to "data") to "body",
    ("http.post" to "var") to "variable",
)

internal fun existingActionArgValue(
    actionId: String,
    key: String,
    args: Map<String, String>,
): String = (args[key] ?: LEGACY_ARG_ALIASES[actionId to key]?.let { args[it] }).orEmpty()

/**
 * The action's existing args that no form field covers — carried across a save untouched.
 *
 * The editor rebuilds `args` from its visible fields alone, so anything the metadata doesn't declare
 * would be dropped by the act of opening an action and pressing Save. That is silent and destructive:
 * a `scene.hide` losing its `scene` becomes "dismiss EVERY scene", and a `task.return` loses its
 * `ret:<name>` payload. Rescuing them keeps an edit to one field from rewriting the rest.
 *
 * Three kinds of key are deliberately NOT rescued: the field keys themselves (the form owns those,
 * including one the user just cleared), the [LEGACY_ARG_ALIASES] a field read its value through (the
 * old key would shadow the new one), and Run Task's `param:` args (its own editor below owns them, so
 * a parameter deleted there must stay deleted).
 */
internal fun preservedActionArgs(
    actionId: String,
    fieldKeys: List<String>,
    existing: Map<String, String>,
): Map<String, String> {
    val owned = fieldKeys.toSet() + fieldKeys.mapNotNull { LEGACY_ARG_ALIASES[actionId to it] }
    return existing.filterKeys { key ->
        key !in owned && !(actionId == SUB_TASK_ACTION_ID && key.startsWith(SUB_TASK_PARAM_PREFIX))
    }
}

/**
 * The fields that hold free text — the ones a text in another language makes sense for (see
 * [ArgLanguage]). A number, a switch, a colour, a choice from a list, an app or a path is the same in
 * every language.
 */
internal fun takesLanguageVariants(field: ActionField): Boolean =
    field.fieldType == FieldType.MULTILINE || (field.fieldType == FieldType.TEXT && !field.pathPicker)

/**
 * Every `<key>_<language>` the form of [metadata] owns: one per free-text field and language the app
 * can be set to. A key the action declares as a field of its own is that field, never a variant.
 */
internal fun languageVariantKeys(metadata: ActionMetadata): List<String> {
    val declared = metadata.fields.mapTo(HashSet()) { it.key }
    return metadata.fields.filter(::takesLanguageVariants).flatMap { field ->
        ArgLanguage.LANGUAGES.map { ArgLanguage.variantKey(field.key, it) }.filter { it !in declared }
    }
}

/**
 * The form's rows: each field, and directly under a free-text field its texts in other languages —
 * those the action already carries ([shown]), and with [revealAll] the empty ones for every language
 * but English as well. A row is the field to draw and, for a variant, its language.
 */
internal fun actionFormRows(
    metadata: ActionMetadata,
    shown: Set<String>,
    revealAll: Boolean,
): List<Pair<ActionField, String?>> {
    val owned = languageVariantKeys(metadata).toSet()
    return metadata.fields.flatMap { field ->
        val variants = if (!takesLanguageVariants(field)) emptyList() else ArgLanguage.LANGUAGES.mapNotNull { language ->
            val key = ArgLanguage.variantKey(field.key, language)
            if (key !in owned || !(key in shown || (revealAll && language != "en"))) return@mapNotNull null
            field.copy(key = key, required = false, info = emptyList()) to language
        }
        listOf<Pair<ActionField, String?>>(field to null) + variants
    }
}

/** A language in its own language, as the app's language picker names it: 日本語, Čeština. */
internal fun languageOwnName(language: String): String {
    val locale = java.util.Locale.forLanguageTag(language)
    return locale.getDisplayLanguage(locale).replaceFirstChar { it.titlecase(locale) }.ifEmpty { language }
}

/** The label of a field's text in another language: its own label with the language's own name. */
internal fun languageVariantLabel(baseLabel: String, language: String): String =
    "$baseLabel — ${languageOwnName(language)}"

/** The line under such a field: when it is shown, and what a blank one falls back to. */
internal fun languageVariantHint(baseLabel: String, language: String): String {
    val shownIn = java.util.Locale.forLanguageTag(language).getDisplayLanguage(java.util.Locale.getDefault())
    return tr("shown instead when the app's language is %1\$s; blank = %2\$s", shownIn, baseLabel)
}

/** The pill that reveals the empty fields for the other languages — the action and the scene element editor share it. */
@Composable
internal fun OtherLanguagesPill(onClick: () -> Unit) {
    OutlinedButton(onClick = onClick) {
        Icon(Icons.Filled.Language, contentDescription = null)
        Spacer(Modifier.width(6.dp))
        Text(tr("Texts in other languages"))
    }
}

@Composable
internal fun ActionConfigDialog(
    state: ActionEditState,
    onDismiss: () -> Unit,
    onSave: (ActionSpec) -> Unit,
) {
    var label by rememberSaveable(state.existing?.id, state.metadata.id) {
        mutableStateOf(state.existing?.label ?: state.metadata.name)
    }
    // The texts in other languages (`text_ja` under `text`) belong to the form like the fields do.
    val ownedVariantKeys = remember(state.metadata.id) { languageVariantKeys(state.metadata) }
    var values by rememberSaveable(state.existing?.id, state.metadata.id) {
        mutableStateOf(
            state.metadata.fields.associate { field ->
                field.key to existingActionArgValue(
                    actionId = state.metadata.id,
                    key = field.key,
                    args = state.existing?.args.orEmpty(),
                )
            } + ownedVariantKeys.mapNotNull { key -> state.existing?.args?.get(key)?.let { key to it } }
        )
    }
    // The empty fields for the other languages, shown once “Texts in other languages” was tapped.
    var allLanguages by rememberSaveable(state.existing?.id, state.metadata.id) { mutableStateOf(false) }
    val rows = actionFormRows(state.metadata, values.keys, allLanguages)
    val capability = remember(state.metadata.id) { ActionCapabilityRegistry.get(state.metadata.id) }
    val missingRequired = state.metadata.fields.any { it.required && values[it.key].isNullOrBlank() }

    // Run Task carries dynamic named parameters as `param:<name>` args that no metadata field covers.
    // Edit them here (seeded from the existing action) and merge them back on Save — without this the
    // save would rebuild args from the visible fields alone and silently drop every parameter.
    val isRunTask = state.metadata.id == SUB_TASK_ACTION_ID
    var params by rememberSaveable(state.existing?.id, state.metadata.id) {
        mutableStateOf(
            state.existing?.args.orEmpty()
                .filterKeys { it.startsWith(SUB_TASK_PARAM_PREFIX) }
                .map { it.key.removePrefix(SUB_TASK_PARAM_PREFIX) to it.value },
        )
    }

    AlertDialog(
        // Almost the whole page, in width and height (白い熊, 2026-11-24: "so we can show the max text
        // everywhere"). The platform's default dialog width is switched off below — on the unfolded
        // Mate XT it kept the editor at two thirds of the screen whatever this modifier asked for.
        // The edge is the dialog frame role, drawn by the app's AlertDialog.
        //
        // The keyboard: this dialog fills the page, so a keyboard that merely slides over the window
        // covers its lower half, and a text box down there cannot be seen while typing (白い熊,
        // 2026-12-11: “It makes editing bottom text impossible.”). The window therefore takes its
        // insets itself (decorFitsSystemWindows = false below) and the dialog is laid out in what is
        // left above the keyboard and inside the system bars — it shrinks when the keyboard opens,
        // and the list scrolls the cursor into the part that remains.
        modifier = Modifier
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .fillMaxWidth(PAGE_DIALOG_WIDTH)
            .fillMaxHeight(PAGE_DIALOG_HEIGHT),
        onDismissRequest = onDismiss,
        // Back and Cancel still dismiss in one tap; only a stray tap on the scrim is refused.
        // These forms carry many fields, and discarding them has no undo because nothing was
        // saved yet.
        properties = DialogProperties(
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
        title = { Text(tr(state.metadata.name)) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(DesignSystem.Spacing.md),
            ) {
                item {
                    Text(tr(state.metadata.description), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (capability.level != CapabilityLevel.Supported) {
                        Spacer(Modifier.height(8.dp))
                        Surface(
                            color = if (capability.level == CapabilityLevel.Unsupported) {
                                MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.35f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            },
                            shape = RoundedCornerShape(DesignSystem.Radii.lg),
                        ) {
                            Text(
                                tr(capability.reason),
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text(stringResource(R.string.action_label_field)) },
                        supportingText = { Text(stringResource(R.string.action_label_hint)) },
                        // Labels are frequently multi-line (bilingual notes) — a single line hid the rest and
                        // made them uneditable. Grow with the text; there's plenty of dialog height.
                        minLines = 3,
                        maxLines = 12,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                items(rows, key = { it.first.key }) { (field, language) ->
                    if (language == null) {
                        ActionFieldInput(
                            field = field,
                            value = values[field.key].orEmpty(),
                            onChange = { newValue -> values = values + (field.key to newValue) },
                        )
                    } else {
                        // The same field in another language: its label with the language's own name.
                        val baseLabel = tr(field.label)
                        ActionFieldInput(
                            field = field.copy(
                                label = languageVariantLabel(baseLabel, language),
                                hint = languageVariantHint(baseLabel, language),
                            ),
                            value = values[field.key].orEmpty(),
                            onChange = { newValue -> values = values + (field.key to newValue) },
                            translated = true,
                        )
                    }
                }
                if (isRunTask) {
                    item {
                        RunTaskParametersSection(params = params, onChange = { params = it })
                    }
                }
                if (!allLanguages && ownedVariantKeys.isNotEmpty()) {
                    item(key = "\u0000languages") {
                        OtherLanguagesPill(onClick = { allLanguages = true })
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !missingRequired && capability.canAdd,
                onClick = {
                    val paramArgs = if (isRunTask) {
                        params.filter { it.first.isNotBlank() }
                            .associate { "$SUB_TASK_PARAM_PREFIX${it.first.trim()}" to it.second }
                    } else {
                        emptyMap()
                    }
                    onSave(
                        ActionSpec(
                            id = state.existing?.id ?: 0,
                            type = state.metadata.id,
                            label = label.trim().ifBlank { state.metadata.name },
                            args = preservedActionArgs(
                                actionId = state.metadata.id,
                                // A text in another language that was cleared is taken out, not kept.
                                fieldKeys = state.metadata.fields.map { it.key } + ownedVariantKeys,
                                existing = state.existing?.args.orEmpty(),
                            ) + values.filterValues { it.isNotBlank() } + paramArgs,
                            continueOnError = state.existing?.continueOnError ?: false,
                            condition = state.existing?.condition,
                        )
                    )
                },
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

/**
 * Editor for a Run Task action's named parameters (the `param:<name>` args the sub-task reads as
 * {{ param.name }}). A row per parameter — name + value + delete — plus an add button. The parent
 * merges these back into the action's args on Save.
 */
@Composable
private fun RunTaskParametersSection(
    params: List<Pair<String, String>>,
    onChange: (List<Pair<String, String>>) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(DesignSystem.Spacing.sm)) {
        Text(
            tr("Parameters"),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            tr("Named values passed to the task; it reads each as {{ param.name }} (or %@name)."),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        params.forEachIndexed { index, (name, value) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(DesignSystem.Spacing.sm),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { newName ->
                        onChange(params.toMutableList().also { it[index] = newName to it[index].second })
                    },
                    label = { Text(tr("Name")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = value,
                    onValueChange = { newValue ->
                        onChange(params.toMutableList().also { it[index] = it[index].first to newValue })
                    },
                    label = { Text(tr("Value")) },
                    modifier = Modifier.weight(1.4f),
                )
                IconButton(onClick = { onChange(params.toMutableList().also { it.removeAt(index) }) }) {
                    Icon(Icons.Filled.Delete, contentDescription = tr("Remove parameter"))
                }
            }
        }
        OutlinedButton(onClick = { onChange(params + ("" to "")) }) {
            Icon(Icons.Filled.Add, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(tr("Add parameter"))
        }
    }
}

@Composable
internal fun ActionFieldInput(
    field: ActionField,
    value: String,
    onChange: (String) -> Unit,
    /** The label and the hint are already in the app's language (a text in another language). */
    translated: Boolean = false,
) {
    val shown: (String) -> String = { text -> if (translated) text else tr(text) }
    val label = shown(field.label) + if (field.required) " *" else ""
    when (field.fieldType) {
        FieldType.CHECKBOX -> {
            val checked = value.toBoolean()
            var infoOpen by remember(field.key) { mutableStateOf(false) }
            val stateDescriptionLabel = if (checked) stringResource(R.string.label_on) else stringResource(R.string.label_off)
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                shape = RoundedCornerShape(DesignSystem.Radii.lg),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = checked,
                        role = Role.Switch,
                        onValueChange = { onChange(it.toString()) },
                    )
                    .semantics {
                        stateDescription = stateDescriptionLabel
                    },
            ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.labelLarge)
                    field.hint?.let {
                        Text(tr(it), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (infoOpen) {
                        field.info.forEach { line ->
                            Text(
                                "• " + tr(line),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                    }
                }
                }
                if (field.info.isNotEmpty()) {
                    // Its own tap target: the row around it toggles the switch.
                    IconButton(onClick = { infoOpen = !infoOpen }) {
                        Icon(
                            InfoSignIcon,
                            contentDescription = tr("More about this switch"),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                ThemedSwitch(checked = checked, onCheckedChange = null)
            }
        }
        }

        FieldType.MULTILINE -> OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text(label) },
            placeholder = field.hint?.let { { Text(shown(it)) } },
            supportingText = if (field.required) {{ Text(stringResource(R.string.label_required)) }} else null,
            minLines = 3,
            modifier = Modifier.fillMaxWidth(),
        )

        FieldType.NUMBER -> OutlinedTextField(
            value = value,
            onValueChange = { onChange(it.filter { ch -> ch.isDigit() || ch == '-' || ch == '.' }) },
            label = { Text(label) },
            placeholder = field.hint?.let { { Text(tr(it)) } },
            supportingText = if (field.required) {{ Text(stringResource(R.string.label_required)) }} else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        // #AARRGGBB via the shared RGBA slider picker; a tappable swatch shows the current value.
        FieldType.COLOR -> {
            var showPicker by remember { mutableStateOf(false) }
            val parsed = remember(value) {
                runCatching { if (value.isBlank()) null else android.graphics.Color.parseColor(value) }.getOrNull()
            }
            Row(
                modifier = Modifier.fillMaxWidth().clickable { showPicker = true }.padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.bodyLarge)
                    Text(
                        if (parsed == null) tr("Default") else value.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box(
                    Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(if (parsed == null) Color.Transparent else Color(parsed))
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                )
            }
            if (showPicker) {
                RgbaColorPickerDialog(
                    initial = value,
                    onConfirm = { onChange(it); showPicker = false },
                    onClear = { onChange(""); showPicker = false },
                    onDismiss = { showPicker = false },
                )
            }
        }

        // Visual widget-layout editor (full-screen), with a raw-JSON advanced fallback below it.
        FieldType.WIDGET_LAYOUT -> {
            var editing by remember { mutableStateOf(false) }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, style = MaterialTheme.typography.labelLarge)
                OutlinedButton(onClick = { editing = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (value.isBlank()) tr("Design layout (visual editor)") else tr("Edit layout visually"))
                }
                OutlinedTextField(
                    value = value,
                    onValueChange = onChange,
                    label = { Text(tr("Layout JSON (advanced)")) },
                    placeholder = field.hint?.let { { Text(tr(it)) } },
                    supportingText = if (field.required) {{ Text(stringResource(R.string.label_required)) }} else null,
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (editing) {
                Dialog(
                    onDismissRequest = { editing = false },
                    properties = DialogProperties(usePlatformDefaultWidth = false),
                ) {
                    // Full-screen, so the frame is square; the editor paints its own ground.
                    Box(Modifier.dialogFrame(RectangleShape)) {
                        WidgetEditor(
                            initialJson = value,
                            onDone = { onChange(it); editing = false },
                            onCancel = { editing = false },
                        )
                    }
                }
            }
        }

        // Editable combo: free-text (so it can be a %variable) PLUS a dropdown of the field's options.
        FieldType.DROPDOWN -> {
            var expanded by remember { mutableStateOf(false) }
            Box(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onChange,
                    label = { Text(label) },
                    placeholder = field.hint?.let { { Text(tr(it)) } },
                    supportingText = if (field.required) {{ Text(stringResource(R.string.label_required)) }} else null,
                    singleLine = true,
                    trailingIcon = if (field.options.isEmpty()) null else {
                        {
                            IconButton(onClick = { expanded = true }) {
                                Icon(Icons.Filled.ArrowDropDown, contentDescription = tr("Choose a value"))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                ThemedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    field.options.forEach { opt ->
                        // The field's options are pure choices: plain rows, no icon column.
                        DropdownMenuItem(text = { Text(opt) }, onClick = { onChange(opt); expanded = false }, choice = true)
                    }
                }
            }
        }

        // Editable text (a package name or %var) plus an installed-apps picker that fills it.
        FieldType.APP_PACKAGE -> {
            var showPicker by remember { mutableStateOf(false) }
            OutlinedTextField(
                value = value,
                onValueChange = onChange,
                label = { Text(label) },
                placeholder = field.hint?.let { { Text(tr(it)) } },
                supportingText = if (field.required) {{ Text(stringResource(R.string.label_required)) }} else null,
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { showPicker = true }) {
                        Icon(Icons.Filled.Apps, contentDescription = tr("Pick an app"))
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
            if (showPicker) {
                AppPickerDialog(
                    onDismiss = { showPicker = false },
                    onPick = { pkg -> onChange(pkg); showPicker = false },
                )
            }
        }

        FieldType.TEXT -> OutlinedTextField(
            value = value,
            onValueChange = onChange,
            label = { Text(label) },
            placeholder = field.hint?.let { { Text(shown(it)) } },
            supportingText = if (field.required) {{ Text(stringResource(R.string.label_required)) }} else null,
            // Not single-line: short values stay compact but long ones (a font name, a path, a message)
            // wrap and grow so they stay fully editable rather than scrolling inside one hidden line.
            maxLines = 8,
            // Opt-in directory icon that fills the field from the system directory/file picker.
            trailingIcon = if (field.pathPicker) {
                { PathPickerTrailingIcon(onPath = onChange) }
            } else {
                null
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * A directory icon whose menu opens the file dialog, for a directory or for a file, and reports the chosen
 * item as a plain filesystem path (e.g. /storage/emulated/0/Download/…) — no persistent URI grant is
 * taken because callers only need the path string. Sits in a field's trailing-icon slot.
 */
@Composable
private fun PathPickerTrailingIcon(onPath: (String) -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val treeLauncher = rememberDirectoryAsk(tr("For the field of the action")) { uri ->
        documentUriToFsPath(uri, isTree = true)?.let { onPath(if (it.endsWith("/")) it else "$it/") }
    }
    val fileLauncher = rememberOpenFileAsk(tr("For the field of the action")) { uri ->
        documentUriToFsPath(uri, isTree = false)?.let(onPath)
    }
    IconButton(onClick = { menu = true }) {
        Icon(Icons.Filled.Folder, contentDescription = tr("Pick a directory or file"))
    }
    ThemedDropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
        DropdownMenuItem(
            text = { Text(tr("Pick directory…")) },
            onClick = { menu = false; treeLauncher.launch(null) },
            icon = Icons.Filled.Folder,
            role = IconRole.VIEW,
            opens = true,
        )
        DropdownMenuItem(
            text = { Text(tr("Pick file…")) },
            onClick = { menu = false; fileLauncher.launch(arrayOf("*/*")) },
            icon = Icons.Filled.InsertDriveFile,
            role = IconRole.VIEW,
            opens = true,
        )
    }
}

/**
 * Convert a Storage Access Framework document/tree Uri from the external-storage provider to a real
 * filesystem path. Handles the primary volume (/storage/emulated/0) and named secondary volumes
 * (/storage/<id>). Returns null for other providers (a content Uri that has no filesystem path).
 */
internal fun documentUriToFsPath(uri: Uri?, isTree: Boolean): String? {
    // The app's own file dialog answers with the path itself.
    if (uri?.scheme == "file") return uri.path
    if (uri == null || uri.authority != "com.android.externalstorage.documents") return null
    val docId = runCatching {
        if (isTree) DocumentsContract.getTreeDocumentId(uri) else DocumentsContract.getDocumentId(uri)
    }.getOrNull() ?: return null
    val parts = docId.split(":", limit = 2)
    val volume = parts[0]
    val relative = parts.getOrNull(1).orEmpty()
    val base = if (volume.equals("primary", ignoreCase = true)) {
        Environment.getExternalStorageDirectory().absolutePath
    } else {
        "/storage/$volume"
    }
    return if (relative.isEmpty()) base else "$base/$relative"
}
