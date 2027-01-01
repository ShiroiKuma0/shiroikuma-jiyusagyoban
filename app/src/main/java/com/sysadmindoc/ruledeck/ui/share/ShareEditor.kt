package com.sysadmindoc.ruledeck.ui.share

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import com.sysadmindoc.ruledeck.ui.components.rememberOpenFileAsk
import com.sysadmindoc.ruledeck.ui.theme.ThemePrefs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import com.sysadmindoc.ruledeck.ui.theme.ThemedSwitch
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

/**
 * The editor of a pill of the share dialog, an app or a direct target: "Edit…" in the menu of a long press. The form was
 * chosen by 白い熊 on 2026-12-31 and is the same in every sister app (the theme's "The editor of a share pill"): everything
 * open, nothing behind a further tap. Ported from 白い熊 空中線 (ui/sk/SkShareEditor.kt).
 *
 * It opens by itself, on a target that [isNew], when the app that was asked for a destination says that it is a protected
 * one. Nothing is written before Save; Cancel keeps nothing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ShareEditor(of: ShareTarget, isNew: Boolean, isProtected: Boolean, onDismiss: () -> Unit, start: ShareEdit? = null, onSaved: () -> Unit) {
    val context = LocalContext.current
    // [start]: for the previews, which have no store
    val before = remember { start ?: if (isNew) null else ShareTargets.edits[of.key] }
    var target by remember { mutableStateOf(of) }
    var warned by remember { mutableStateOf(isProtected) }
    var name by remember { mutableStateOf(of.shownName(before)) }
    var icon by remember { mutableStateOf(before?.icon) }
    var picture by remember { mutableStateOf(before?.picture) }
    var color by remember { mutableStateOf(before?.color) }
    var frame by remember { mutableStateOf(before?.frame == true) }
    var text by remember { mutableStateOf(before?.text == true) }
    var picking by remember { mutableStateOf(false) }
    var listing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val unnamed = tr("Direct target"); val exists = tr("This destination has a pill already."); val gone = tr("The app of this target is no longer there.")
    fun say(what: String) = Toast.makeText(context, what, Toast.LENGTH_LONG).show()

    // only what differs from the pill as it is by itself
    val edit = ShareEdit(name.trim().takeIf { it.isNotEmpty() && it != target.label }, icon, picture, color, color != null && frame, color != null && text).takeIf { it.changed }

    val choose = rememberLauncherForActivityResult(PickDestination()) { picked ->
        val old = target.link
        if (picked != null && old != null) {
            val link = ShareLink(old.app, picked.destination, picked.label ?: unnamed, picked.picture)
            if (link.key != of.key && ShareTargets.links.any { it.key == link.key }) say(exists)
            else {
                // a name of one's own stays, the name of the old destination does not
                if (edit?.name == null) name = link.name
                target = ShareTarget(link.key, link.name, target.icon, null, link)
                warned = picked.isProtected
            }
        }
    }
    val unread = tr("This picture cannot be read.")
    fun take(make: () -> SharePicture?) { scope.launch { val made = withContext(Dispatchers.IO) { make() }; if (made != null) { picture = made; icon = null } else say(unread) } }
    // our own file dialog, for one picture; its middle square is taken
    val choosePicture = rememberOpenFileAsk(tr("A picture for the icon")) { uri -> if (uri != null) take { ShareIcons.ofFile(context, uri) } }
    fun save() {
        val link = target.link
        if (link == null) ShareTargets.storeEdit(target.key, edit)
        else if (!ShareTargets.save(if (isNew) null else of.key, link, edit)) { say(exists); return }
        onSaved()
    }

    // the pill itself is the preview, as it will look with the two switches
    val label = role(UiRole.MENU_LABEL)
    if (picking) ShareColorPicker(
        color ?: (label.toArgb() or 0xFF000000.toInt()),
        preview = { SharePreview(target, ShareEdit(edit?.name, icon, picture, it, frame, text)) }, onCancel = { picking = false },
    ) { color = it; picking = false }
    if (listing) ShareAppIconDialog(onDismiss = { listing = false }) { id -> listing = false; take { ShareIcons.ofApp(context, id) } }

    SharePanel(onDismiss = onDismiss, title = tr("Edit share target"), icon = Icons.Rounded.Edit, wide = true, foot = {
        Foot(
            reset = if (edit == null) null else ({ name = target.label; icon = null; picture = null; color = null; frame = false; text = false }),
            save = if (isNew) tr("Add") else tr("Save"), onCancel = onDismiss, onSave = ::save,
        )
    }) {
        if (warned) {
            val ink = role(UiRole.SHARE_CAUTION)
            Row(Modifier.fillMaxWidth().border(1.25.dp, ink, RoundedCornerShape(14.dp)).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.Lock, null, tint = ink, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(tr("This contact is protected. Its name and picture will show in the share dialog. Change them?"), color = ink, fontSize = 14.sp)
            }
            Spacer(Modifier.height(8.dp))
        }
        // the pill as it will be
        SharePreview(target, edit)

        target.link?.let { link ->
            Caption(tr("Send to"))
            val ink = role(UiRole.BUTTON_LABEL)
            Row(
                Modifier.fillMaxWidth().clip(SHARE_PILL).sharePillFrame(false, role(UiRole.BUTTON_FRAME))
                    .clickable(role = Role.Button) { runCatching { choose.launch(link.app to link.destination) }.onFailure { say(gone) } }
                    .padding(start = 12.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val app = target.icon
                if (app != null) Image(app, null, Modifier.size(22.dp)) else Icon(Icons.Rounded.Share, null, tint = ink, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text(link.name, color = ink, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                Text("›", color = ink, fontSize = 16.sp, modifier = Modifier.padding(start = 8.dp))
            }
        }

        Caption(tr("Name"))
        val ink = role(UiRole.DIALOG_BODY)
        BasicTextField(
            value = name, onValueChange = { name = it.replace('\n', ' ') }, singleLine = true,
            textStyle = TextStyle(color = ink, fontSize = 16.sp), cursorBrush = SolidColor(role(UiRole.DIALOG_FRAME)),
            modifier = Modifier.fillMaxWidth().border(1.25.dp, role(UiRole.DIALOG_FRAME), CircleShape).padding(horizontal = 14.dp, vertical = 9.dp),
            decorationBox = { field ->
                if (name.isEmpty()) Text(target.label, color = ink.copy(alpha = 0.5f), fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                field()
            },
        )

        Caption(tr("Icon"))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Tile(icon == null && picture == null, target.label, { icon = null; picture = null }) { ShareOwnIcon(target, Modifier.fillMaxSize()) }
            // read aloud in the app's language, by its place: the keys are English and never shown
            SHARE_GLYPHS.entries.forEachIndexed { at, (key, glyph) ->
                Tile(icon == key && picture == null, tr("Icon %1\$d", at + 1), { icon = key; picture = null }) { Icon(glyph, null, tint = color?.let { Color(it) } ?: role(UiRole.MENU_LABEL), modifier = Modifier.fillMaxSize()) }
            }
        }

        // any app's icon, any picture: the one in use shows it, and then no tile above is marked
        FlowRow(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            val ofApp = picture?.takeIf { it.ofApp }; val ofFile = picture?.takeIf { !it.ofApp }
            IconPill(tr("App icon…"), ofApp != null, Icons.Rounded.Apps, role(UiRole.FILE_KIND_APPS), ofApp?.image) { listing = true }
            IconPill(tr("Picture…"), ofFile != null, Icons.Rounded.Image, role(UiRole.FILE_KIND_PICTURES), ofFile?.image) { choosePicture.launch(arrayOf("image/*")) }
        }

        Caption(tr("Color"))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            // first the colours the icon has by itself
            Row(
                Modifier.clip(SHARE_PILL).sharePillFrame(color == null, role(if (color == null) UiRole.BUTTON_MAIN_FRAME else UiRole.BUTTON_FRAME))
                    .selectable(color == null, role = Role.RadioButton) { color = null }.padding(start = 4.dp, end = 12.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val own = if (icon == null) Brush.linearGradient(listOf(ThemePrefs.ROSE, ThemePrefs.ORANGE, ThemePrefs.LIGHT_BLUE, ThemePrefs.HEAVY_BLUE).map { Color(it) }) else SolidColor(role(UiRole.MENU_LABEL))
                Box(Modifier.size(34.dp).background(own, CircleShape).border(1.dp, role(UiRole.SHARE_TILE), CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(tr("Own colors"), color = role(UiRole.DIALOG_BODY), fontSize = 14.sp, fontWeight = if (color == null) FontWeight.Bold else FontWeight.Normal)
            }
            SHARE_COLORS.forEach { each -> Swatch(each, color == each) { color = each } }
            // last any other colour; it shows the one in use when that is none of the swatches
            Swatch(color?.takeIf { it !in SHARE_COLORS }, color != null && color !in SHARE_COLORS, "…") { picking = true }
        }

        Spacer(Modifier.height(8.dp))
        Toggle(tr("Color the frame too"), frame, color != null) { frame = it }
        Toggle(tr("Color the text too"), text, color != null) { text = it }
    }
}

/** A regular pill that opens a chooser of icons; the one in use shows what was chosen, with the thick frame and bold text. */
@Composable
private fun IconPill(label: String, chosen: Boolean, glyph: ImageVector, tint: Color, picture: ImageBitmap?, onClick: () -> Unit) {
    val ink = role(if (chosen) UiRole.BUTTON_MAIN_LABEL else UiRole.BUTTON_LABEL)
    Row(
        Modifier.clip(SHARE_PILL).sharePillFrame(chosen, role(if (chosen) UiRole.BUTTON_MAIN_FRAME else UiRole.BUTTON_FRAME))
            .clickable(role = Role.Button, onClick = onClick).semantics { selected = chosen }.padding(start = 12.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (picture != null) Image(picture, null, Modifier.size(22.dp)) else Icon(glyph, null, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(8.dp))
        Text(label, color = ink, fontSize = 15.sp, fontWeight = if (chosen) FontWeight.Bold else FontWeight.Normal, maxLines = 1)
        Text("›", color = ink, fontSize = 16.sp, modifier = Modifier.padding(start = 8.dp))
    }
}

/**
 * Any colour: at the top the pill itself as it will look, following every movement; the swatches; three sliders, red, green
 * and blue, each with its value; the colour as a number, to be read or written. All of them follow each other. Cancel
 * changes nothing.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ShareColorPicker(start: Int, preview: @Composable (Int) -> Unit, onCancel: () -> Unit, onPicked: (Int) -> Unit) {
    var argb by remember { mutableIntStateOf(start or 0xFF000000.toInt()) }
    SharePanel(onDismiss = onCancel, title = tr("Color"), icon = Icons.Rounded.Palette, wide = true, head = { Box(Modifier.padding(top = 12.dp)) { preview(argb) } }, foot = {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onCancel) { Text(tr("Cancel")) }
            Button({ onPicked(argb) }) { Text(tr("OK")) }
        }
    }) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            SHARE_COLORS.forEach { each -> Swatch(each, argb == each) { argb = each } }
        }
        Spacer(Modifier.height(8.dp))
        Channel(tr("Red"), (argb shr 16) and 0xFF) { argb = (argb and 0xFF00FFFF.toInt()) or (it shl 16) }
        Channel(tr("Green"), (argb shr 8) and 0xFF) { argb = (argb and 0xFFFF00FF.toInt()) or (it shl 8) }
        Channel(tr("Blue"), argb and 0xFF) { argb = (argb and 0xFFFFFF00.toInt()) or it }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(34.dp).background(Color(argb), CircleShape).border(1.dp, role(UiRole.SHARE_TILE), CircleShape))
            Spacer(Modifier.width(8.dp))
            HexField(argb) { argb = it }
        }
    }
}

private fun hex(argb: Int) = "#%06X".format(argb and 0xFFFFFF)

/** A colour written as #RRGGBB; null while it is not one. */
internal fun readHex(text: String): Int? {
    val digits = text.trim().removePrefix("#")
    if (digits.length != 6 || digits.any { it !in '0'..'9' && it.lowercaseChar() !in 'a'..'f' }) return null
    return digits.toInt(16) or 0xFF000000.toInt()
}

/** The number of the colour. What is being typed stays as it is, and counts as soon as it is a colour; any other change is written into it. */
@Composable
private fun HexField(argb: Int, onChange: (Int) -> Unit) {
    var text by remember { mutableStateOf(hex(argb)) }
    LaunchedEffect(argb) { if (readHex(text) != argb) text = hex(argb) }
    val ink = role(UiRole.DIALOG_BODY)
    BasicTextField(
        value = text, onValueChange = { typed -> text = typed.trim().take(7); readHex(text)?.takeIf { it != argb }?.let(onChange) }, singleLine = true,
        textStyle = TextStyle(color = ink, fontSize = 16.sp, fontFamily = FontFamily.Monospace), cursorBrush = SolidColor(role(UiRole.DIALOG_FRAME)),
        modifier = Modifier.fillMaxWidth().border(1.25.dp, role(UiRole.DIALOG_FRAME), CircleShape).padding(horizontal = 14.dp, vertical = 9.dp),
        decorationBox = { field -> if (text.isEmpty()) Text("#RRGGBB", color = ink.copy(alpha = 0.5f), fontSize = 16.sp, fontFamily = FontFamily.Monospace); field() },
    )
}

@Composable
private fun Channel(name: String, value: Int, onChange: (Int) -> Unit) {
    val ink = role(UiRole.DIALOG_BODY)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(name, color = ink, fontSize = 14.sp, modifier = Modifier.width(64.dp), maxLines = 1)
        Slider(value = value.toFloat(), onValueChange = { onChange(it.roundToInt().coerceIn(0, 255)) }, valueRange = 0f..255f, modifier = Modifier.weight(1f).height(34.dp))
        Text("$value", color = ink, fontSize = 14.sp, fontFamily = FontFamily.Monospace, modifier = Modifier.width(36.dp).padding(start = 6.dp))
    }
}

@Composable
private fun Caption(label: String) = Text(label, color = role(UiRole.LIST_NOTE), fontSize = 13.sp, modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))

/** One icon to choose; the chosen one has the thick frame. */
@Composable
private fun Tile(chosen: Boolean, label: String, onClick: () -> Unit, content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        Modifier.size(44.dp).clip(shape).border(if (chosen) 3.dp else 1.dp, role(if (chosen) UiRole.BUTTON_MAIN_FRAME else UiRole.SHARE_TILE), shape)
            .selectable(chosen, role = Role.RadioButton, onClick = onClick).semantics { contentDescription = label }.padding(9.dp),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** One colour to choose; the chosen one has a ring around it with the ground between, so that yellow shows it too. */
@Composable
private fun Swatch(argb: Int?, chosen: Boolean, sign: String? = null, onClick: () -> Unit) {
    val label = if (sign != null || argb == null) tr("Another color") else "#%06X".format(argb and 0xFFFFFF)
    Box(
        Modifier.size(34.dp).clip(CircleShape).then(if (chosen) Modifier.border(3.dp, role(UiRole.BUTTON_MAIN_FRAME), CircleShape) else Modifier)
            .selectable(chosen, role = Role.RadioButton, onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.fillMaxSize().padding(if (chosen) 5.dp else 0.dp).background(argb?.let { Color(it) } ?: Color.Transparent, CircleShape).border(1.dp, role(UiRole.SHARE_TILE), CircleShape))
        // over a colour of one's own the ring alone says it
        if (sign != null && argb == null) Text(sign, color = role(UiRole.DIALOG_BODY), fontSize = 16.sp)
    }
}

/** What else the colour goes to; without one it has nothing to do and stands back. */
@Composable
private fun Toggle(label: String, on: Boolean, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.38f).toggleable(on, enabled = enabled, role = Role.Switch, onValueChange = onChange).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ThemedSwitch(on, null, compact = true)
        Spacer(Modifier.width(12.dp))
        Text(label, color = role(UiRole.DIALOG_BODY), fontSize = 16.sp, modifier = Modifier.weight(1f))
    }
}

/** Reset at the left where something was changed, the others at the right; Reset on a line of its own when it is too narrow. */
@Composable
private fun Foot(reset: (() -> Unit)?, save: String, onCancel: () -> Unit, onSave: () -> Unit) {
    Layout(content = {
        OutlinedButton(onCancel) { Text(tr("Cancel")) }
        Button(onSave) { Text(save) }
        if (reset != null) OutlinedButton(reset) { Text(tr("Reset")) }
    }, modifier = Modifier.fillMaxWidth()) { parts, room ->
        val gap = 8.dp.roundToPx(); val wide = room.maxWidth
        val put = parts.map { it.measure(Constraints(maxWidth = wide)) }
        val cancel = put[0]; val main = put[1]; val back = put.getOrNull(2)
        val stacked = back != null && back.width + gap + cancel.width + gap + main.width > wide
        val y = if (stacked) back.height + gap else 0
        layout(wide, y + maxOf(cancel.height, main.height, if (stacked) 0 else back?.height ?: 0)) {
            back?.placeRelative(0, 0)
            main.placeRelative(wide - main.width, y)
            cancel.placeRelative(wide - main.width - gap - cancel.width, y)
        }
    }
}
