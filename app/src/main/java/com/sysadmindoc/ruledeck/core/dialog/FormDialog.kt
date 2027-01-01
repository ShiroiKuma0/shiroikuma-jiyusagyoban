package com.sysadmindoc.ruledeck.core.dialog

import com.sysadmindoc.ruledeck.ui.components.InfoSignIcon
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Visibility
import com.opentasker.core.dialog.dialogIconOf
import com.sysadmindoc.ruledeck.ui.components.ProjectIcons
import com.sysadmindoc.ruledeck.ui.components.iconColor
import com.sysadmindoc.ruledeck.ui.theme.LocalRolePalette
import com.sysadmindoc.ruledeck.ui.theme.RolePalette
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
import com.sysadmindoc.ruledeck.ui.components.rememberOpenFileAsk
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sysadmindoc.ruledeck.ui.components.AlertDialog
import com.sysadmindoc.ruledeck.ui.components.dialogFrame
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import kotlinx.coroutines.delay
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
 *
 * And what makes a settings form easy to find one's way in (白い熊, 2026-12-24) — every key optional,
 * so a form written before them looks as it did:
 * - Every field may name an [icon], drawn at the start of its row: a key of the project icons
 *   ([com.sysadmindoc.ruledeck.ui.components.ProjectIcons.catalogue] — `clock`, `bell`, `battery`, …)
 *   or one of the words a Text Dialog's icon takes (`palette`, `sleep`, …); see [formIconOf]. A name
 *   that is neither shows no icon.
 * - A `section` may carry a [color] (`#RRGGBB`): its heading, its icon and the rule under it take
 *   the colour, and so do the row icons of the fields after it, up to the next section.
 * - `number`: a number set with − and + pills, or typed after a tap on the value. [low] and [high]
 *   bound it where given, [step] is what a pill adds (1 when none is given), [unit] stands after the
 *   value and [decimals] says how many decimals it keeps. The variable gets plain text: `5`, `0.5`.
 * - `time`: a time of day as `HH:mm`, set in a 24-hour time picker.
 * - A `slider` with a [step] snaps to multiples of it, counted from its `min`.
 * - `preview`: a live view of [kind], [height] dp tall, made by [FormPreviews] and told every value
 *   of the form whenever one changes. It has no value of its own.
 *
 * The variable a field edits is named by `"var"`; `"key"` is read as the same thing.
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
    /** The name of the icon at the start of the row (see [formIconOf]); empty for none of its own. */
    val icon: String = "",
    /** `section`: the colour of the heading and of the row icons under it, `#RRGGBB`; empty for none. */
    val color: String = "",
    /** `number`: what a pill adds or takes. `slider`: what the value snaps to. 0 = none given. */
    val step: Double = 0.0,
    /** `number`: its bounds; null where it has none. */
    val low: Double? = null,
    val high: Double? = null,
    /** `number`: how many decimals the value is shown and stored with. */
    val decimals: Int = 0,
    /** `preview`: which registered preview to show, and how many dp tall. */
    val kind: String = "",
    val height: Int = 200,
) {
    /** `number`: what one tap on a pill adds or takes. */
    internal val numberStep: Double get() = if (step > 0.0) step else 1.0

    /** `number`: [value] inside the field's bounds. */
    internal fun clampNumber(value: Double): Double {
        var v = value
        low?.let { if (v < it) v = it }
        high?.let { if (v > it) v = it }
        return v
    }

    /**
     * `number`: [value] as the variable gets it and as the row shows it — inside the bounds, rounded
     * to [decimals], without trailing zeros and never in exponent form: `5`, `0.5`, `120`.
     */
    internal fun numberText(value: Double): String =
        java.math.BigDecimal.valueOf(clampNumber(value))
            .setScale(decimals, java.math.RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()

    /**
     * `number`: the next value above or below [now] on the grid of steps counted from the lower bound
     * (from 0 where there is none) — so a typed 7 with a step of 5 goes on to 10, or back to 5.
     */
    internal fun steppedNumber(now: Double, up: Boolean): Double {
        val base = low ?: 0.0
        val steps = (now - base) / numberStep
        val next = if (up) Math.floor(steps + 1e-9) + 1 else Math.ceil(steps - 1e-9) - 1
        return clampNumber(base + next * numberStep)
    }

    /**
     * What the form starts on. A `number` and a `time` start on a value that is one — an empty or
     * unreadable variable becomes the lower bound, or midnight — because the row shows that value,
     * and what the row shows is what OK must write.
     */
    internal fun startValue(): String = when (type) {
        "number" -> numberText(parseFormNumber(initial) ?: low ?: 0.0)
        "time" -> (parseFormTime(initial) ?: (0 to 0)).let { (hour, minute) -> formTimeText(hour, minute) }
        else -> initial
    }

    companion object {
        fun listFromJson(json: String): List<FormField> {
            val arr = runCatching { JSONArray(json) }.getOrNull() ?: return emptyList()
            return (0 until arr.length()).mapNotNull { i -> arr.optJSONObject(i)?.let(::fromJson) }
        }

        /** The number under [name], or null when the field has none there. */
        private fun JSONObject.number(name: String): Double? =
            if (has(name)) optDouble(name).takeIf { it.isFinite() } else null

        fun fromJson(o: JSONObject): FormField {
            val step = o.number("step")?.takeIf { it > 0.0 } ?: 0.0
            val lower = o.number("min")
            val upper = o.number("max")
            // Bounds written the wrong way round are read the right way round.
            val swapped = lower != null && upper != null && lower > upper
            // Left out, the decimals are those of the step: 0 for a whole step, 1 for a step of 0.5.
            val decimals =
                if (o.has("decimals")) o.optInt("decimals", 0)
                else java.math.BigDecimal.valueOf(step).stripTrailingZeros().scale()
            return base(o).copy(
                icon = o.optString("icon"),
                color = o.optString("color"),
                step = step,
                low = if (swapped) upper else lower,
                high = if (swapped) lower else upper,
                decimals = decimals.coerceIn(0, 6),
                kind = o.optString("kind"),
                height = o.optInt("height", 200),
            )
        }

        /** The keys the form has had from the start, read as they always were. */
        private fun base(o: JSONObject): FormField = FormField(
            type = o.optString("type", "text"),
            // "var" is the name; "key" is read as the same, for a form written with the other word.
            key = o.optString("var").ifEmpty { o.optString("key") },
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
 * The icon a field or a section names, or null when the name is none — never a broken form.
 *
 * No naming of its own: [name] is first a key of the project icons, the names a project's tab icon is
 * stored under ([ProjectIcons.catalogue]: `clock`, `bell`, `battery`, `sun`, `lock`, …), and then one
 * of the words the icon of a Text Dialog takes ([dialogIconOf]: `palette`, `sleep`, `history`, …).
 * Only drawn icons: the `t:` and one character of a project's tab is not read here.
 */
internal fun formIconOf(name: String): ImageVector? {
    val key = name.trim().lowercase()
    if (key.isEmpty()) return null
    return ProjectIcons.vector(key) ?: dialogIconOf(key)
}

/** `number`: [text] as a number, or null when it is none. A comma is read as the decimal point. */
internal fun parseFormNumber(text: String): Double? =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it.isFinite() }

private val FORM_TIME = Regex("""^\s*(\d{1,2})\s*:\s*(\d{1,2})""")

/** `time`: the hour and the minute of [text] (`7:05`, `07:05`, also `07:05:30`), or null when it is no time of day. */
internal fun parseFormTime(text: String): Pair<Int, Int>? {
    val match = FORM_TIME.find(text) ?: return null
    val hour = match.groupValues[1].toInt()
    val minute = match.groupValues[2].toInt()
    return if (hour in 0..23 && minute in 0..59) hour to minute else null
}

/** `time`: the value as the variable gets it, `HH:mm` — in plain digits whatever the device's language. */
internal fun formTimeText(hour: Int, minute: Int): String =
    String.format(java.util.Locale.ROOT, "%02d:%02d", hour, minute)

/**
 * For each field, the colour its row icon takes from the section it stands under: the `color` of the
 * last `section` before it, or null when that section has none (or there is no section yet).
 */
private fun sectionColors(fields: List<FormField>): List<Color?> {
    var current: Color? = null
    return fields.map { f ->
        if (f.type == "section") current = parseFormColor(f.color)
        current
    }
}

/**
 * Many labelled settings in ONE dialog, instead of a question per dialog (白い熊, 2026-11-01).
 *
 * Every field has a label above it, and an ⓘ (or a long press on the label) opens what it is for.
 * Choices with few short options are pills; longer lists drop down. Colours are named swatches plus
 * a typed `#RRGGBB`, and a `badge` field redraws live from them. [skipLabel], when given, adds the
 * middle answer — "leave this one as it is" — for a run of forms where only some need changing.
 */
@OptIn(ExperimentalFoundationApi::class)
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
            fields.filter { it.key.isNotEmpty() && it.type !in setOf("section", "note", "badge", "action", "preview") }
                .forEach { put(it.key, it.startValue()) }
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
                val heading: @Composable () -> Unit = {
                    Column {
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
                }
                val pinned = fields.indexOfFirst { it.type == "preview" }
                if (pinned >= 0) {
                    // A form with a live preview: the title and the text above it scroll away with
                    // the rows, and the preview then stays at the top, so that it is in sight
                    // whichever row is being changed (白い熊, 2026-12-24).
                    val ground = role(UiRole.DIALOG_GROUND)
                    val rows = Arrangement.spacedBy(16.dp)
                    LazyColumn(
                        Modifier.weight(1f, fill = false).padding(top = 14.dp),
                        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 8.dp),
                        verticalArrangement = rows,
                    ) {
                        item(key = "above") {
                            Column(verticalArrangement = rows) {
                                heading()
                                FormFields(fields, values, onInfo = { info = it }, onAction = onAction, range = 0 until pinned)
                            }
                        }
                        stickyHeader(key = "preview") {
                            Column(Modifier.fillMaxWidth().background(ground).padding(bottom = 8.dp)) {
                                FormFields(fields, values, onInfo = { info = it }, onAction = onAction, range = pinned..pinned)
                            }
                        }
                        item(key = "below") {
                            Column(verticalArrangement = rows) {
                                FormFields(fields, values, onInfo = { info = it }, onAction = onAction, range = pinned + 1 until fields.size)
                            }
                        }
                    }
                } else {
                    Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp)) { heading() }
                    Column(
                        Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        FormFields(fields, values, onInfo = { info = it }, onAction = onAction)
                    }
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
    /** Only these rows are drawn — the dialog lays a form with a preview out in three parts. */
    range: IntRange? = null,
) {
    // What each row's icon takes from its section; null leaves the icon the colour it always had.
    val tints = remember(fields) { sectionColors(fields) }
    fields.forEachIndexed { index, f ->
        if (range != null && index !in range) return@forEachIndexed
        val tint = tints[index]
        // The icon the field names; null leaves the row the icon it always had (or none).
        val icon = formIconOf(f.icon)
        when (f.type) {
            "section" -> FormSection(f) { onInfo(f) }
            "note" -> FormNote(f, icon, tint)
            "badge" -> FormBlock(f, icon, tint, onInfo = { onInfo(f) }) { BadgePreview(f, values) }
            "choice" -> FormBlock(f, icon, tint, onInfo = { onInfo(f) }) {
                ChoiceField(f, values[f.key].orEmpty()) { values[f.key] = it }
            }
            "multi" -> FormBlock(f, icon, tint, onInfo = { onInfo(f) }) {
                MultiField(f, values[f.key].orEmpty()) { values[f.key] = it }
            }
            "color" -> FormBlock(f, icon, tint, onInfo = { onInfo(f) }) {
                ColorField(values[f.key].orEmpty()) { values[f.key] = it }
            }
            // The icons named below where the field names none are the rows' own defaults.
            "switch" -> RowIconTint(IconRole.CONNECT, tint) {
                SwitchRow(
                    level = 0, label = f.label, description = f.description,
                    checked = values[f.key] == f.on,
                    icon = icon ?: Icons.Filled.ToggleOn,
                    iconRole = IconRole.CONNECT,
                    onCheckedChange = { values[f.key] = if (it) f.on else f.off },
                )
            }
            "slider" -> {
                val low = minOf(f.min, f.max)
                val high = maxOf(f.min, f.max).coerceAtLeast(low + 1)
                // A step snaps the value to its multiples, counted from the lower end; the highest
                // value is then the last multiple that still lies in the range.
                val step = f.step.toInt().coerceAtLeast(1)
                fun snapped(value: Int): Int =
                    if (step <= 1) value
                    else (low + (value - low + step / 2) / step * step).coerceAtMost(low + (high - low) / step * step)
                val now = snapped((values[f.key]?.trim()?.toIntOrNull() ?: low).coerceIn(low, high))
                RowIconTint(IconRole.VIEW, tint) {
                    SliderRow(
                        level = 0, label = f.label, description = f.description,
                        value = now,
                        // `{n}`, not `%s`: a task's argument is read for `%variables` before it gets here.
                        valueText = if (f.unit.contains("{n}")) f.unit.replace("{n}", now.toString()) else now.toString() + f.unit,
                        range = low.toFloat()..high.toFloat(),
                        icon = icon ?: Icons.Filled.Tune,
                        iconRole = IconRole.VIEW,
                        onChange = { values[f.key] = snapped(it.coerceIn(low, high)).toString() },
                    )
                }
            }
            "font" -> FontField(f, values[f.key].orEmpty(), icon, tint) { values[f.key] = it }
            // A pill that deletes keeps its red: the section's colour is not lent to a warning.
            "action" -> RowIconTint(IconRole.CONNECT, tint.takeUnless { f.destructive }) {
                PillRow(
                    level = 0, label = f.label, description = f.description,
                    main = f.main, opens = f.opens, destructive = f.destructive,
                    icon = icon ?: if (f.destructive) Icons.Filled.Delete else Icons.Filled.PlayArrow,
                    iconRole = if (f.destructive) IconRole.DELETE else IconRole.CONNECT,
                    onClick = { onAction(f.action.ifEmpty { f.label }, values.toMap()) },
                )
            }
            "number" -> NumberField(f, values[f.key].orEmpty(), icon, tint) { values[f.key] = it }
            "time" -> TimeField(f, values[f.key].orEmpty(), icon, tint) { values[f.key] = it }
            "preview" -> PreviewField(f, values, icon, tint)
            else -> FormBlock(f, icon, tint, onInfo = { onInfo(f) }) {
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
    // A section with a colour of its own wears it on the heading, the icon and the rule under it;
    // one without looks as a section always did.
    val own = parseFormColor(f.color)
    val ink = own ?: MaterialTheme.colorScheme.primary
    val icon = formIconOf(f.icon)
    val style = MaterialTheme.typography.titleMedium
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = ink,
                    modifier = Modifier.padding(end = ROW_ICON_GAP).size(formIconSize(style)),
                )
            }
            Text(
                f.label,
                Modifier.weight(1f),
                style = style,
                fontWeight = FontWeight.Bold,
                color = ink,
            )
            if (f.info.isNotBlank()) InfoMark(onInfo)
        }
        HorizontalDivider(color = own ?: MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
    }
}

/** A line of explanation. With an icon it starts in the icon column of the rows. */
@Composable
private fun FormNote(f: FormField, icon: ImageVector?, tint: Color?) {
    val style = MaterialTheme.typography.bodyMedium
    if (icon == null) {
        Text(f.label, style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
        return
    }
    Row(verticalAlignment = Alignment.Top) {
        IconSlot(icon, tint ?: iconColor(IconRole.VIEW), style)
        Text(f.label, Modifier.weight(1f), style = style, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---- the measures of the settings page's rows ---------------------------------------------------
//
// The switch, slider, font and action rows of a form ARE that page's rows. What the form adds — an
// icon before a label, the number and time rows — is laid out by the same measures, so that every
// icon of a form stands in one column and every label starts at one edge.

/** From a row's left edge to its icon: the 2 dp rule of an explained row, and the 10 dp after it. */
private val ROW_GUTTER = 12.dp
private val ROW_ICON_GAP = 8.dp
private val ROW_END = 16.dp
private val ROW_RULE = 2.dp

/** How tall a step pill and a value box are; a row's icon and label are centred on it. */
private val CONTROL_HEIGHT = 32.dp

/** A row icon's side: 1.25 × the text size of the label beside it, never under 18 dp. */
@Composable
private fun formIconSize(style: TextStyle): Dp {
    val fontSize = if (style.fontSize.isSp) style.fontSize else 16.sp
    return maxOf(18.dp, with(LocalDensity.current) { (fontSize * 1.25f).toDp() })
}

/** How tall the first line of a text in [style] is — what its icon is centred on. */
@Composable
private fun firstLineHeight(style: TextStyle): Dp {
    val fontSize = if (style.fontSize.isSp) style.fontSize else 16.sp
    val line = if (style.lineHeight.isSp) style.lineHeight else fontSize * 1.2f
    return with(LocalDensity.current) { line.toDp() }
}

/**
 * An icon in the icon column of the rows: after the gutter, in a slot as wide as the icon of a
 * settings-page row, centred on the first line of a text in [style] — or on [minHeight], where a
 * taller control stands beside that line.
 */
@Composable
private fun IconSlot(icon: ImageVector, tint: Color, style: TextStyle, minHeight: Dp = 0.dp) {
    val column = formIconSize(MaterialTheme.typography.bodyLarge)
    val side = minOf(column, formIconSize(style))
    Box(
        Modifier
            .padding(start = ROW_GUTTER, end = ROW_ICON_GAP)
            .size(width = column, height = maxOf(side, firstLineHeight(style), minHeight)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(side))
    }
}

/**
 * Draws [content] — one row of the settings page — with the icons of [iconRole] in [color]. With no
 * colour the row is drawn exactly as it is.
 *
 * Those rows colour their icon by what the row does, through a role, and take no colour of their
 * own. So the section's colour is lent to that one role for the length of the row: the row is drawn
 * against a palette that differs from the theme's in nothing else.
 */
@Composable
private fun RowIconTint(iconRole: IconRole, color: Color?, content: @Composable () -> Unit) {
    if (color == null) {
        content()
        return
    }
    val prefs by ThemeStore.state.collectAsState()
    val palette = remember(prefs, iconRole, color) {
        RolePalette(prefs.copy(roleOverrides = prefs.roleOverrides + (iconRole.role.key to color.toArgb())))
    }
    CompositionLocalProvider(LocalRolePalette provides palette) { content() }
}

/**
 * A row in the look of the settings page's rows, for what that page has no row of: a number, a time,
 * and a font row with an icon of its own. The gutter — with the dim-gold rule of an explained row
 * when [ruled] — then the icon, then [content]. No minimum height, 2 dp above and below.
 * [controlHeight] is the height of a control that stands beside the label; the icon is centred on it.
 */
@Composable
private fun FormRow(
    icon: ImageVector,
    tint: Color,
    ruled: Boolean,
    onClick: (() -> Unit)? = null,
    controlHeight: Dp = 0.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val rule = role(UiRole.DIM_GOLD)
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(end = ROW_END, top = 2.dp, bottom = 2.dp)
            // Drawn behind rather than laid out, so that it is as tall as the row.
            .drawBehind { if (ruled) drawRect(rule, size = Size(ROW_RULE.toPx(), size.height)) },
        verticalAlignment = Alignment.Top,
    ) {
        IconSlot(icon, tint, MaterialTheme.typography.bodyLarge, minHeight = controlHeight)
        Column(Modifier.weight(1f), content = content)
    }
}

/** A setting's label, as on the settings page: bold, in its own role. */
@Composable
private fun FormRowLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge,
        fontWeight = FontWeight.Bold,
        color = role(UiRole.PAGE_LABEL),
    )
}

/** The explanation under a label, as on the settings page: dim gold, 13 sp. */
@Composable
private fun FormRowNote(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, fontSize = 13.sp, color = role(UiRole.DIM_GOLD))
}

/**
 * A label and the control that sets its value. While the label fits on one line beside the control
 * the two share the line, the control at the right. A longer label — the same setting in another
 * language, or in a narrow window — takes the whole width, and the control stands under it, at the
 * right. Either way the label's first line is centred on a control that is taller than it.
 */
@Composable
private fun LabelBesideControl(label: @Composable () -> Unit, control: @Composable () -> Unit) {
    val firstLine = firstLineHeight(MaterialTheme.typography.bodyLarge)
    Layout(
        content = {
            Box { label() }
            Box { control() }
        },
        modifier = Modifier.fillMaxWidth(),
    ) { measurables, constraints ->
        val gap = 8.dp.roundToPx()
        val loose = constraints.copy(minWidth = 0, minHeight = 0)
        val bounded = constraints.hasBoundedWidth
        val controlPlaceable = measurables[1].measure(loose)
        val room = if (bounded) (constraints.maxWidth - controlPlaceable.width - gap).coerceAtLeast(0) else 0
        val beside = !bounded || measurables[0].maxIntrinsicWidth(constraints.maxHeight) <= room
        val labelPlaceable = measurables[0].measure(if (beside && bounded) loose.copy(maxWidth = room) else loose)
        val width = if (bounded) constraints.maxWidth else labelPlaceable.width + gap + controlPlaceable.width
        // Where the label starts, so that its first line is centred on the control.
        val inset = ((controlPlaceable.height - firstLine.roundToPx()) / 2).coerceAtLeast(0)
        if (beside) {
            layout(width, maxOf(controlPlaceable.height, inset + labelPlaceable.height)) {
                labelPlaceable.placeRelative(0, inset)
                controlPlaceable.placeRelative(width - controlPlaceable.width, 0)
            }
        } else {
            val below = inset + labelPlaceable.height + 4.dp.roundToPx()
            layout(width, below + controlPlaceable.height) {
                labelPlaceable.placeRelative(0, inset)
                controlPlaceable.placeRelative((width - controlPlaceable.width).coerceAtLeast(0), below)
            }
        }
    }
}

/** A round outlined pill with one glyph: the − and the + of a number. Dimmed at the end of the range. */
@Composable
private fun StepPill(glyph: String, enabled: Boolean, onClick: () -> Unit) {
    val alpha = if (enabled) 1f else 0.38f
    Box(
        Modifier
            .size(CONTROL_HEIGHT)
            .clip(CircleShape)
            .border(1.25.dp, role(UiRole.BUTTON_FRAME).copy(alpha = alpha), CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, color = role(UiRole.BUTTON_LABEL).copy(alpha = alpha), fontSize = 18.sp, fontWeight = FontWeight.Bold, maxLines = 1)
    }
}

/** The value a number or a time stands at, in the frame of a field; with [onClick] a tap opens its editor. */
@Composable
private fun ValueBox(text: String, onClick: (() -> Unit)? = null) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier
            .heightIn(min = CONTROL_HEIGHT)
            .widthIn(min = 52.dp)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outline, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = role(UiRole.PAGE_VALUE),
            maxLines = 1,
        )
    }
}

/**
 * A number: the label, a − pill, the value, its unit, a + pill. A pill moves the value one step along
 * the grid of steps; a tap on the value opens a small dialog in which any number of the range is
 * typed on the numeric keyboard. The variable gets the number as plain text.
 */
@Composable
private fun NumberField(f: FormField, value: String, icon: ImageVector?, tint: Color?, onChange: (String) -> Unit) {
    val low = f.low
    val high = f.high
    val now = f.clampNumber(parseFormNumber(value) ?: low ?: 0.0)
    // A slider's unit may carry `{n}` for the number; here the number has a place of its own.
    val unit = f.unit.replace("{n}", "").trim()
    var typing by remember { mutableStateOf(false) }
    FormRow(
        icon = icon ?: Icons.Filled.Tune,
        tint = tint ?: iconColor(IconRole.VIEW),
        ruled = f.description.isNotEmpty(),
        controlHeight = CONTROL_HEIGHT,
    ) {
        LabelBesideControl(
            label = { FormRowLabel(f.label) },
            control = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StepPill("−", enabled = low == null || now > low + 1e-9) {
                        onChange(f.numberText(f.steppedNumber(now, up = false)))
                    }
                    ValueBox(f.numberText(now)) { typing = true }
                    if (unit.isNotEmpty()) {
                        Text(unit, style = MaterialTheme.typography.bodyMedium, color = role(UiRole.PAGE_VALUE), maxLines = 1)
                    }
                    StepPill("+", enabled = high == null || now < high - 1e-9) {
                        onChange(f.numberText(f.steppedNumber(now, up = true)))
                    }
                }
            },
        )
        if (f.description.isNotEmpty()) FormRowNote(f.description)
    }
    if (typing) {
        NumberEntryDialog(f, f.numberText(now), unit, onDismiss = { typing = false }) { typed ->
            onChange(f.numberText(typed))
            typing = false
        }
    }
}

/**
 * Typing a number: one field with the numeric keyboard, the present value selected so that the
 * first key replaces it. Under the field stands the range, in signs rather than words. What is typed
 * is brought into the range and rounded by the caller; what is no number cannot be confirmed.
 */
@Composable
private fun NumberEntryDialog(f: FormField, current: String, unit: String, onDismiss: () -> Unit, onSet: (Double) -> Unit) {
    var typed by remember { mutableStateOf(TextFieldValue(current, TextRange(0, current.length))) }
    val parsed = parseFormNumber(typed.text)
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        // The dialog's window has to have the focus before a field in it can take it.
        delay(120)
        runCatching { focus.requestFocus() }
    }
    val low = f.low
    val high = f.high
    val range = when {
        low != null && high != null -> f.numberText(low) + " – " + f.numberText(high)
        low != null -> "≥ " + f.numberText(low)
        high != null -> "≤ " + f.numberText(high)
        else -> ""
    }
    val under = listOf(range, unit).filter { it.isNotEmpty() }.joinToString(" ")
    AlertDialog(
        onDismissRequest = onDismiss,
        title = if (f.label.isNotBlank()) ({ Text(f.label) }) else null,
        text = {
            OutlinedTextField(
                value = typed,
                onValueChange = { typed = it },
                singleLine = true,
                isError = parsed == null,
                supportingText = if (under.isNotEmpty()) ({ Text(under) }) else null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = if (f.decimals > 0) KeyboardType.Decimal else KeyboardType.Number,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { if (parsed != null) onSet(parsed) }),
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
            )
        },
        confirmButton = {
            Button(onClick = { if (parsed != null) onSet(parsed) }, enabled = parsed != null) { Text(tr("OK")) }
        },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text(tr("Cancel")) } },
    )
}

/**
 * A time of day: the label and the time as `HH:mm`; a tap anywhere on the row opens the time picker.
 * The variable gets `HH:mm`.
 */
@Composable
private fun TimeField(f: FormField, value: String, icon: ImageVector?, tint: Color?, onChange: (String) -> Unit) {
    val (hour, minute) = parseFormTime(value) ?: (0 to 0)
    var picking by remember { mutableStateOf(false) }
    FormRow(
        icon = icon ?: Icons.Filled.Schedule,
        tint = tint ?: iconColor(IconRole.VIEW),
        ruled = f.description.isNotEmpty(),
        onClick = { picking = true },
        controlHeight = CONTROL_HEIGHT,
    ) {
        LabelBesideControl(
            label = { FormRowLabel(f.label) },
            control = { ValueBox(formTimeText(hour, minute)) },
        )
        if (f.description.isNotEmpty()) FormRowNote(f.description)
    }
    if (picking) {
        TimeEntryDialog(f.label, hour, minute, onDismiss = { picking = false }) { h, m ->
            onChange(formTimeText(h, m))
            picking = false
        }
    }
}

/**
 * The time picker, in 24 hours, in a dialog of the form's own style. Wider than a stock dialog on a
 * narrow screen, because the dial has a fixed size; and scrolling, for a window too low for the dial.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimeEntryDialog(title: String, hour: Int, minute: Int, onDismiss: () -> Unit, onSet: (Int, Int) -> Unit) {
    val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
    val shape = RoundedCornerShape(24.dp)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
            Column(
                Modifier
                    .padding(horizontal = 16.dp, vertical = 24.dp)
                    .widthIn(max = 360.dp)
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
                    Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    TimePicker(state = state)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = onDismiss) { Text(tr("Cancel")) }
                    Spacer(Modifier.weight(1f))
                    Button(onClick = { onSet(state.hour, state.minute) }) { Text(tr("OK"), fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

/**
 * A live preview inside the form: the view [FormPreviews] makes for the field's kind, as wide as the
 * form and [FormField.height] dp tall, in a thin outline of the section's colour. It is handed every
 * value of the form — name to value, as OK would return them — once when it appears and again after
 * each change of any field. A kind nobody registered shows nothing. With a label, a caption stands
 * above the view.
 */
@Composable
private fun PreviewField(f: FormField, values: Map<String, String>, icon: ImageVector?, tint: Color?) {
    val context = LocalContext.current
    val preview = remember(f.kind, context) { FormPreviews.create(f.kind, context) } ?: return
    // Reading the whole map is what brings this row back whenever any field changes; the effect
    // then runs only when the values really differ from those it handed over last.
    val now = values.toMap()
    LaunchedEffect(preview, now) { preview.update(now) }
    val shape = RoundedCornerShape(10.dp)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (f.label.isNotBlank()) {
            val captionStyle = MaterialTheme.typography.labelMedium
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconSlot(icon ?: Icons.Filled.Visibility, tint ?: iconColor(IconRole.VIEW), captionStyle)
                Text(f.label, Modifier.weight(1f), style = captionStyle, color = role(UiRole.DIM_GOLD))
            }
        }
        AndroidView(
            // A view can stand in one place only: taken out of wherever it stood before.
            factory = { preview.view.also { view -> (view.parent as? android.view.ViewGroup)?.removeView(view) } },
            modifier = Modifier
                .fillMaxWidth()
                .height(f.height.coerceIn(24, 2000).dp)
                .border(1.dp, tint ?: role(UiRole.PAGE_DIVIDER), shape)
                .padding(1.dp)
                .clip(RoundedCornerShape(9.dp)),
        )
    }
}

/**
 * The font row of the settings page: the chosen font's name in its own face, and a tap opens the
 * picker of the imported fonts, whose “Add font…” imports another. The variable holds the file's name.
 */
@Composable
private fun FontField(f: FormField, value: String, icon: ImageVector?, tint: Color?, onPick: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    var refresh by remember { mutableStateOf(0) }
    val importer = rememberOpenFileAsk(tr("A font file, .ttf or .otf")) { uri ->
        if (uri != null) {
            ThemeStore.importFont(uri)?.let { name -> onPick(name); refresh++ }
        }
    }
    val shown = if (value.isEmpty() && f.empty.isNotEmpty()) f.empty else ThemeStore.displayNameFor(value)
    if (icon == null) {
        // Only the row stands inside the lent colour — never the picker it opens.
        RowIconTint(IconRole.WRITE, tint) {
            FontRow(
                level = 0,
                fileName = value,
                label = f.label,
                description = f.description,
                valueText = shown,
                onClick = { open = true },
            )
        }
    } else {
        // The page's font row has one icon and takes no other; with an icon of its own the row is
        // laid out here, by the same measures.
        FormRow(icon, tint ?: iconColor(IconRole.WRITE), ruled = f.description.isNotEmpty(), onClick = { open = true }) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FormRowLabel(f.label, Modifier.weight(1f))
                Text(
                    shown,
                    style = MaterialTheme.typography.bodyLarge,
                    fontFamily = ThemeStore.fontFamily(value) ?: FontFamily.Default,
                    color = role(UiRole.PAGE_VALUE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (f.description.isNotEmpty()) FormRowNote(f.description)
        }
    }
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

/**
 * A field's label — long-pressable for its explanation — with the ⓘ that does the same, then the
 * control. An icon, where the field names one, stands before the label, in the icon column of the rows.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FormBlock(f: FormField, icon: ImageVector?, tint: Color?, onInfo: () -> Unit, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (f.label.isNotBlank() || icon != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) IconSlot(icon, tint ?: iconColor(IconRole.VIEW), MaterialTheme.typography.titleSmall)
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
        InfoSignIcon,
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
