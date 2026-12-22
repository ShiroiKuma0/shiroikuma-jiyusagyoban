package com.sysadmindoc.ruledeck.core.dialog

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import com.sysadmindoc.ruledeck.ui.components.IconRole
import com.sysadmindoc.ruledeck.ui.screens.FontPickerDialog
import com.sysadmindoc.ruledeck.ui.screens.FontRow
import com.sysadmindoc.ruledeck.ui.screens.PillRow
import com.sysadmindoc.ruledeck.ui.screens.SliderRow
import com.sysadmindoc.ruledeck.ui.screens.SwitchRow
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import androidx.compose.material.icons.outlined.Info
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.components.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sysadmindoc.ruledeck.ui.components.AlertDialog
import com.sysadmindoc.ruledeck.ui.components.dialogFrame
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import org.json.JSONArray
import org.json.JSONObject

/**
 * One field of a `dialog.form`, already resolved by the action: options read, current value filled in.
 *
 * Types: `section` (a heading), `note` (a line of explanation), `text`, `choice`, `multi` (pills of
 * which several may be on at once — 白い熊, 2026-12-21: the shops of a 買って item), `color` and `badge`
 * — the last a live preview of a badge drawn from four other fields ([refs]: text, fill, ink, border),
 * so a colour is chosen while looking at what it will produce.
 *
 * And the rows of the app's own settings page (白い熊, 2026-12-22 — a project's settings are set in
 * a form that looks like that page): `switch` (the variable gets [on] or [off]), `slider` (a whole
 * number between [min] and [max], shown as [unit] with `{n}` for the number), `font` (the file name
 * of an imported font, empty for none; its picker also imports one) and `action` — a pill that
 * closes the form and tells the task what was tapped. Each of them shows [description] under its label.
 */
data class FormField(
    val type: String,
    val key: String,
    val label: String,
    val info: String,
    val hint: String,
    val options: List<String>,
    val values: List<String>,
    val initial: String,
    val maxLength: Int,
    val refs: Map<String, String>,
    /** `multi` only: what joins the chosen values in the variable. */
    val separator: String = ",",
    /** The explanation under the label of a `switch`, `slider`, `font` or `action` row. */
    val description: String = "",
    /** `switch`: what the variable holds when it is on, and when it is off. */
    val on: String = "true",
    val off: String = "false",
    /** `slider`: its range, and how its value is shown (`{n} days`). */
    val min: Int = 0,
    val max: Int = 100,
    val unit: String = "",
    /** `font`: what stands at the right while the variable is empty. */
    val empty: String = "",
    /** `action`: what the task is told, and the pill's look. */
    val action: String = "",
    val main: Boolean = false,
    val opens: Boolean = false,
    val destructive: Boolean = false,
) {
    companion object {
        fun listFromJson(json: String): List<FormField> {
            val arr = runCatching { JSONArray(json) }.getOrNull() ?: return emptyList()
            return (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let(::fromJson) }
        }

        fun fromJson(o: JSONObject): FormField = FormField(
            type = o.optString("type", "text"),
            key = o.optString("var"),
            label = o.optString("label"),
            info = o.optString("info"),
            hint = o.optString("hint"),
            options = o.optJSONArray("options").strings(),
            values = o.optJSONArray("values").strings(),
            initial = o.optString("value"),
            maxLength = o.optInt("max", 0),
            refs = listOf("text", "fill", "ink", "border").associateWith { o.optString(it) },
            separator = o.optString("separator").ifEmpty { "," },
            description = o.optString("description"),
            on = o.optString("on").ifEmpty { "true" },
            off = o.optString("off").ifEmpty { "false" },
            min = o.optInt("min", 0),
            max = o.optInt("max", 100),
            unit = o.optString("unit"),
            empty = o.optString("empty"),
            action = o.optString("action"),
            main = o.optBoolean("main", false),
            opens = o.optBoolean("opens", false),
            destructive = o.optBoolean("destructive", false),
        )

        private fun JSONArray?.strings(): List<String> =
            if (this == null) emptyList() else (0 until length()).map { optString(it) }
    }
}

/** The colours offered as swatches — named, because a swatch alone says nothing to a colour-blind eye. */
internal val FORM_PALETTE = listOf(
    "黄" to "#FFFF00", "青" to "#1E5AFF", "赤" to "#FF0000", "黒" to "#000000", "白" to "#FFFFFF",
    "緑" to "#00D084", "橙" to "#FF8C00", "紫" to "#8B3FD9", "灰" to "#808080", "暗赤" to "#A00000",
)

internal fun parseFormColor(hex: String): Color? =
    runCatching { if (hex.isBlank()) null else Color(android.graphics.Color.parseColor(hex.trim())) }.getOrNull()

/**
 * Many labelled settings in ONE dialog, instead of a question per dialog (白い熊, 2026-11-01).
 *
 * Every field has a label above it, and an ⓘ (or a long press on the label) opens what it is for.
 * Choices with few short options are pills; longer lists drop down. Colours are named swatches plus
 * a typed `#RRGGBB`, and a `badge` field redraws live from them. [skipLabel], when given, adds the
 * middle answer — "leave this one as it is" — for a run of forms where only some need changing.
 */
@Composable
fun FormDialog(
    title: String,
    intro: String,
    fields: List<FormField>,
    okLabel: String,
    cancelLabel: String,
    skipLabel: String?,
    onConfirm: (Map<String, String>) -> Unit,
    onSkip: () -> Unit,
    onCancel: () -> Unit,
    /** An `action` pill was tapped: its value, and the form's values as they stand. */
    onAction: (String, Map<String, String>) -> Unit = { _, _ -> },
) {
    val values = remember {
        mutableStateMapOf<String, String>().apply {
            fields.filter { it.key.isNotEmpty() && it.type !in setOf("section", "note", "badge", "action") }
                .forEach { put(it.key, it.initial) }
        }
    }
    var info by remember { mutableStateOf<FormField?>(null) }
    val shape = RoundedCornerShape(28.dp)
    Dialog(onDismissRequest = onCancel, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        // A bare Column paints the background but, unlike a Surface, sets no content colour, so every
        // Text without its own colour — the field labels, the drop-down's value, the swatch names —
        // fell back to Compose's default black and vanished on the dark surface (白い熊, 2026-11-01).
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Column(
                Modifier
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .clip(shape)
                    .background(role(UiRole.DIALOG_GROUND))
                    .dialogFrame(shape),
            ) {
                Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    if (intro.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(intro, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Column(
                    Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    FormFields(fields, values, onInfo = { info = it }, onAction = onAction)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(onClick = onCancel) { Text(cancelLabel) }
                    Spacer(Modifier.weight(1f))
                    if (skipLabel != null) {
                        OutlinedButton(onClick = onSkip) { Text(skipLabel) }
                        Spacer(Modifier.width(8.dp))
                    }
                    Button(onClick = { onConfirm(values.toMap()) }) { Text(okLabel, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
    info?.let { f ->
        AlertDialog(
            onDismissRequest = { info = null },
            confirmButton = { Button(onClick = { info = null }) { Text("OK") } },
            title = { Text(f.label) },
            text = { Text(f.info, style = MaterialTheme.typography.bodyMedium) },
        )
    }
}

/**
 * The fields of a form, one under the other — the form dialog's scrolling part, and what a
 * screenshot preview draws without the dialog around it.
 */
@Composable
internal fun FormFields(
    fields: List<FormField>,
    values: MutableMap<String, String>,
    onInfo: (FormField) -> Unit,
    onAction: (String, Map<String, String>) -> Unit,
) {
    for (f in fields) {
        when (f.type) {
            "section" -> FormSection(f) { onInfo(f) }
            "note" -> Text(f.label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            "badge" -> FormBlock(f, onInfo = { onInfo(f) }) { BadgePreview(f, values) }
            "choice" -> FormBlock(f, onInfo = { onInfo(f) }) {
                ChoiceField(f, values[f.key].orEmpty()) { values[f.key] = it }
            }
            "multi" -> FormBlock(f, onInfo = { onInfo(f) }) {
                MultiField(f, values[f.key].orEmpty()) { values[f.key] = it }
            }
            "color" -> FormBlock(f, onInfo = { onInfo(f) }) {
                ColorField(values[f.key].orEmpty()) { values[f.key] = it }
            }
            "switch" -> SwitchRow(
                level = 0, label = f.label, description = f.description,
                checked = values[f.key] == f.on,
                onCheckedChange = { values[f.key] = if (it) f.on else f.off },
            )
            "slider" -> {
                val low = minOf(f.min, f.max)
                val high = maxOf(f.min, f.max).coerceAtLeast(low + 1)
                val now = (values[f.key]?.trim()?.toIntOrNull() ?: low).coerceIn(low, high)
                SliderRow(
                    level = 0, label = f.label, description = f.description,
                    value = now,
                    // `{n}`, not `%s`: a task's argument is read for `%variables` before it gets here.
                    valueText = if (f.unit.contains("{n}")) f.unit.replace("{n}", now.toString()) else now.toString() + f.unit,
                    range = low.toFloat()..high.toFloat(),
                    onChange = { values[f.key] = it.toString() },
                )
            }
            "font" -> FontField(f, values[f.key].orEmpty()) { values[f.key] = it }
            "action" -> PillRow(
                level = 0, label = f.label, description = f.description,
                main = f.main, opens = f.opens, destructive = f.destructive,
                icon = if (f.destructive) Icons.Filled.Delete else Icons.Filled.PlayArrow,
                iconRole = if (f.destructive) IconRole.DELETE else IconRole.CONNECT,
                onClick = { onAction(f.action.ifEmpty { f.label }, values.toMap()) },
            )
            else -> FormBlock(f, onInfo = { onInfo(f) }) {
                OutlinedTextField(
                    value = values[f.key].orEmpty(),
                    onValueChange = { v -> values[f.key] = if (f.maxLength > 0) v.take(f.maxLength) else v },
                    singleLine = true,
                    placeholder = if (f.hint.isNotBlank()) ({ Text(f.hint) }) else null,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun FormSection(f: FormField, onInfo: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                f.label,
                Modifier.weight(1f),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            if (f.info.isNotBlank()) InfoMark(onInfo)
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    }
}

/**
 * The font row of the settings page: the chosen font's name in its own face, and a tap opens the
 * picker of the imported fonts, whose “Add font…” imports another. The variable holds the file's name.
 */
@Composable
private fun FontField(f: FormField, value: String, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var refresh by remember { mutableStateOf(0) }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            ThemeStore.importFont(uri)?.let { name -> onPick(name); refresh++ }
        }
    }
    FontRow(
        level = 0,
        fileName = value,
        label = f.label,
        description = f.description,
        valueText = if (value.isEmpty() && f.empty.isNotEmpty()) f.empty else ThemeStore.displayNameFor(value),
        onClick = { open = true },
    )
    if (open) {
        val fonts = remember(refresh) { ThemeStore.availableFonts().filter { it.fileName != ThemeStore.MONOSPACE } }
        FontPickerDialog(
            current = value,
            fonts = fonts,
            onDismiss = { open = false },
            onPick = { fileName -> onPick(fileName); open = false },
            onAddFont = { importer.launch(arrayOf("*/*")) },
            onDelete = { fileName ->
                ThemeStore.deleteFont(fileName)
                if (value == fileName) onPick("")
                refresh++
            },
        )
    }
}

/** A field's label — long-pressable for its explanation — with the ⓘ that does the same, then the control. */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FormBlock(f: FormField, onInfo: () -> Unit, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (f.label.isNotBlank()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    f.label,
                    Modifier
                        .weight(1f)
                        .then(if (f.info.isNotBlank()) Modifier.combinedClickable(onClick = {}, onLongClick = onInfo) else Modifier),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                if (f.info.isNotBlank()) InfoMark(onInfo)
            }
        }
        content()
    }
}

@Composable
private fun InfoMark(onClick: () -> Unit) {
    Icon(
        Icons.Outlined.Info,
        contentDescription = tr("Info"),
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.clip(CircleShape).clickable(onClick = onClick).padding(6.dp).size(22.dp),
    )
}

/**
 * Pills of which any number may be on at once. The variable holds the values of those that are on,
 * joined by the field's separator in the order of the options — none on is the empty value. Always
 * pills, wrapping: a list too long for pills is a `dialog.pickmulti`, not a field of a form.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun MultiField(f: FormField, value: String, onChange: (String) -> Unit) {
    val values = f.values.takeIf { it.size == f.options.size } ?: f.options
    val chosen = value.split(f.separator).map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        f.options.forEachIndexed { i, label ->
            val on = values[i] in chosen
            Box(
                Modifier
                    .heightIn(min = 40.dp)
                    .widthIn(min = 44.dp)
                    .clip(RoundedCornerShape(100.dp))
                    .background(if (on) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(100.dp))
                    .clickable {
                        val next = if (on) chosen - values[i] else chosen + values[i]
                        onChange(values.filter { it in next }.joinToString(f.separator))
                    }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

/** Pills for a few short options; a drop-down for anything longer, such as a list of conversations. */
@Composable
private fun ChoiceField(f: FormField, value: String, onPick: (String) -> Unit) {
    val values = f.values.takeIf { it.size == f.options.size } ?: f.options
    val selected = values.indexOf(value)
    val pills = f.options.size <= 10 && f.options.all { it.length <= 8 }
    if (pills) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            f.options.forEachIndexed { i, label ->
                val on = i == selected
                Box(
                    Modifier
                        .heightIn(min = 40.dp)
                        .widthIn(min = 44.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(if (on) MaterialTheme.colorScheme.primary else Color.Transparent)
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(100.dp))
                        .clickable { onPick(values[i]) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        return
    }
    var open by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(10.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                .clickable { open = true }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                f.options.getOrNull(selected) ?: f.hint.ifBlank { "—" },
                Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
        }
        if (open) ChoicePicker(f.label, f.options, selected, onDismiss = { open = false }) { i -> onPick(values[i]); open = false }
    }
}

/**
 * The long list behind a drop-down, as a bordered dialog of pills in the form's own style — the chosen
 * one filled — capped in height and scrolling. A bare DropdownMenu ran the full screen height with
 * wide gaps and no border (白い熊, 2026-11-01).
 */
@Composable
private fun ChoicePicker(title: String, options: List<String>, selected: Int, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Dialog(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(role(UiRole.DIALOG_GROUND))
                    .dialogFrame(shape)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (title.isNotBlank()) {
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Column(
                    Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    options.forEachIndexed { i, label ->
                        val on = i == selected
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (on) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(22.dp))
                                .clickable { onPick(i) }
                                .padding(horizontal = 18.dp, vertical = 11.dp),
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (on) FontWeight.Bold else FontWeight.Medium,
                                color = if (on) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    OutlinedButton(onClick = onDismiss) { Text(tr("Back")) }
                }
            }
        }
    }
}

/** Named swatches, the chosen one ringed and ticked, plus a typed `#RRGGBB` for anything else. */
@Composable
private fun ColorField(value: String, onPick: (String) -> Unit) {
    var typed by remember { mutableStateOf(value) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            for ((name, hex) in FORM_PALETTE) {
                val c = parseFormColor(hex) ?: continue
                val on = hex.equals(value.trim(), ignoreCase = true)
                Column(
                    Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onPick(hex); typed = hex }
                        .padding(2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(
                                if (on) 3.dp else 1.dp,
                                if (on) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        // The tick has to show on whatever swatch it lies on: the mark's own colour on a
                        // light one, the chosen box's colour on a dark one.
                        if (on) Text("✓", fontWeight = FontWeight.Bold, color = if (c.luminance() > 0.5f) role(UiRole.CHECK_MARK) else role(UiRole.CHECK_ON))
                    }
                    Text(name, style = MaterialTheme.typography.labelSmall, fontSize = 11.sp)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(parseFormColor(value) ?: Color.Transparent)
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp)),
            )
            OutlinedTextField(
                value = typed,
                onValueChange = { v ->
                    typed = v.take(9)
                    if (parseFormColor(typed) != null && typed.startsWith("#")) onPick(typed.uppercase())
                },
                singleLine = true,
                placeholder = { Text("#RRGGBB") },
                isError = parseFormColor(typed) == null,
                modifier = Modifier.width(150.dp),
            )
            Text(
                FORM_PALETTE.firstOrNull { it.second.equals(value.trim(), ignoreCase = true) }?.first ?: "",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        // Sliders (白い熊, 2026-11-17): a colour between the named ones was reachable only by typing
        // hex blind. Each drag writes the value at once, so the badge preview above follows the thumb.
        val argb = (parseFormColor(value) ?: Color.Black).toArgb()
        for ((label, shift) in listOf("R" to 16, "G" to 8, "B" to 0)) {
            val channel = (argb ushr shift) and 0xFF
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, Modifier.width(16.dp), style = MaterialTheme.typography.labelMedium)
                androidx.compose.material3.Slider(
                    value = channel.toFloat(),
                    onValueChange = { v ->
                        val rgb = (argb and 0xFFFFFF and (0xFF shl shift).inv()) or (v.toInt().coerceIn(0, 255) shl shift)
                        val hex = "#%06X".format(rgb)
                        typed = hex
                        onPick(hex)
                    },
                    valueRange = 0f..255f,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    channel.toString(),
                    Modifier.width(32.dp),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                )
            }
        }
    }
}

/** The badge as it will look — large, then near its real size beside it — redrawn from the live values. */
@Composable
private fun BadgePreview(f: FormField, values: Map<String, String>) {
    val text = values[f.refs["text"].orEmpty()].orEmpty()
    val fill = parseFormColor(values[f.refs["fill"].orEmpty()].orEmpty()) ?: role(UiRole.BADGE_GROUND)
    val ink = parseFormColor(values[f.refs["ink"].orEmpty()].orEmpty()) ?: Color.Black
    val border = parseFormColor(values[f.refs["border"].orEmpty()].orEmpty()) ?: fill
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Badge(text, fill, ink, border, height = 48.dp, stroke = 3.dp, fontSize = 24)
        Badge(text, fill, ink, border, height = 22.dp, stroke = 1.5.dp, fontSize = 12)
    }
}

@Composable
internal fun Badge(text: String, fill: Color, ink: Color, border: Color, height: Dp, stroke: Dp, fontSize: Int) {
    Box(
        Modifier
            .height(height)
            .widthIn(min = height)
            .clip(RoundedCornerShape(height / 4))
            .background(fill)
            .border(stroke, border, RoundedCornerShape(height / 4))
            .padding(horizontal = height / 5),
        contentAlignment = Alignment.Center,
    ) {
        Text(text.ifEmpty { " " }, color = ink, fontWeight = FontWeight.Bold, fontSize = fontSize.sp, maxLines = 1)
    }
}
