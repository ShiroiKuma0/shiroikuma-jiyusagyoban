package com.sysadmindoc.ruledeck.ui.share

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.automirrored.rounded.DriveFileMove
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.SdCard
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.material.icons.rounded.Android
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.sysadmindoc.ruledeck.ui.components.dialogFrame
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

// How a pill of the share dialog looks: what it is by itself ([ShareTarget]) and what was changed on it in its editor
// ([ShareEdit]), put together. The dialog, its menus and the editor's preview all draw from here.

/** The glyphs a pill can wear. The keys are the same in every 白い熊 app: those of the quick targets of 書類管理. */
internal val SHARE_GLYPHS: Map<String, ImageVector> = linkedMapOf(
    "folder" to Icons.Outlined.Folder,
    "move" to Icons.AutoMirrored.Rounded.DriveFileMove,
    "send" to Icons.AutoMirrored.Rounded.Send,
    "terminal" to Icons.Outlined.Terminal,
    "movie" to Icons.Rounded.Movie,
    "video" to Icons.Outlined.Movie,
    "image" to Icons.Outlined.Image,
    "camera" to Icons.Outlined.PhotoCamera,
    "audio" to Icons.Rounded.MusicNote,
    "book" to Icons.Rounded.Book,
    "document" to Icons.AutoMirrored.Outlined.Article,
    "archive" to Icons.Rounded.Archive,
    "android" to Icons.Rounded.Android,
    "download" to Icons.Outlined.FileDownload,
    "cloud" to Icons.Rounded.Cloud,
    "computer" to Icons.Outlined.Computer,
    "sd" to Icons.Outlined.SdCard,
    "lock" to Icons.Outlined.Lock,
    "home" to Icons.Rounded.Home,
    "work" to Icons.Rounded.Work,
    "star" to Icons.Rounded.Star,
    "heart" to Icons.Rounded.Favorite,
    "bookmark" to Icons.Rounded.Bookmark,
    "person" to Icons.Outlined.Person,
    "bolt" to Icons.Rounded.Bolt,
)

/** The colours the editor offers after "Own colours"; the last swatch opens the picker. */
// Eight: violet #AA66FF went out (白い熊, 2026-12-31). A pill that has it keeps it, as a colour of its own.
internal val SHARE_COLORS = listOf(0xFF3399FF, 0xFFFFFF00, 0xFF8C8C00, 0xFFFF2222, 0xFFFF8800, 0xFF33DD33, 0xFF00DDEE, 0xFFFFFFFF).map { it.toInt() }

internal val SHARE_PILL: Shape = RoundedCornerShape(percent = 50)
internal val SHARE_PANEL: Shape = RoundedCornerShape(28.dp)

/** The frame of a pill: 3 dp for the main or the held one, 1.25 dp for every other. Never filled. */
internal fun Modifier.sharePillFrame(thick: Boolean, color: Color, shape: Shape = SHARE_PILL): Modifier = border(if (thick) 3.dp else 1.25.dp, color, shape)

internal fun ShareTarget.shownName(edit: ShareEdit?): String = edit?.name ?: label

/** A colour changes the glyph alone, unless the frame and the text were switched on too. */
@Composable
internal fun shareFrameColor(edit: ShareEdit?): Color = edit?.color?.takeIf { edit.frame }?.let { Color(it) } ?: role(UiRole.MENU_ROW_FRAME)

@Composable
internal fun shareTextColor(edit: ShareEdit?): Color = edit?.color?.takeIf { edit.text }?.let { Color(it) } ?: role(UiRole.MENU_LABEL)

/** What the pill wears by itself: the picture its destination came with, else the icon of the app. Never tinted. */
@Composable
internal fun ShareOwnIcon(target: ShareTarget, modifier: Modifier) {
    val own = target.picture ?: target.icon
    if (own != null) Image(own, null, modifier) else Icon(Icons.Rounded.Share, null, tint = role(UiRole.MENU_LABEL), modifier = modifier)
}

/** The pill as it looks with [edit], for the editor and its colour picker. */
@Composable
internal fun SharePreview(target: ShareTarget, edit: ShareEdit?) {
    Row(
        Modifier.clip(SHARE_PILL).background(role(UiRole.DIALOG_GROUND)).sharePillFrame(true, shareFrameColor(edit)).padding(start = 12.dp, end = 14.dp, top = 7.dp, bottom = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ShareIcon(target, edit, 28.dp)
        Spacer(Modifier.width(10.dp))
        Text(target.shownName(edit), color = shareTextColor(edit), fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

/**
 * The icon of a pill. Where it is a glyph or a picture, the app's own small icon stands at the lower right, on a disc of the
 * ground, so that it stays plain where the item goes.
 */
@Composable
internal fun ShareIcon(target: ShareTarget, edit: ShareEdit?, size: Dp, modifier: Modifier = Modifier) {
    val chosen = edit?.picture?.image
    val glyph = if (chosen != null) null else edit?.icon?.let { SHARE_GLYPHS[it] }
    val badge = target.icon?.takeIf { chosen != null || glyph != null || target.picture != null }
    Box(modifier.size(size)) {
        // a little smaller than the place, so that the badge can stand out of it
        val base = Modifier.size(if (badge != null) size * 0.86f else size)
        if (chosen != null) Image(chosen, null, base)
        else if (glyph != null) Icon(glyph, null, tint = edit?.color?.let { Color(it) } ?: role(UiRole.MENU_LABEL), modifier = base)
        else ShareOwnIcon(target, base)
        if (badge != null) Box(Modifier.align(Alignment.BottomEnd).size(size * 0.54f).clip(CircleShape).background(role(UiRole.DIALOG_GROUND))) {
            Image(badge, null, Modifier.fillMaxSize().padding(size * 0.54f * 0.08f))
        }
    }
}

/**
 * A dialog over the share dialog: a menu ([rows]: its content are menu rows, which bring their own distance from the sides)
 * or the editor. The head stays, what does not fit scrolls, the foot stays.
 */
@Composable
internal fun SharePanel(
    onDismiss: () -> Unit,
    title: String?,
    icon: ImageVector? = null,
    wide: Boolean = false,
    rows: Boolean = false,
    /** False for a body that is a list of its own: it fills the panel and scrolls by itself. */
    scrolls: Boolean = true,
    head: (@Composable () -> Unit)? = null,
    foot: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val body: @Composable () -> Unit = { SharePanelBody(title, icon, wide, rows, scrolls, head, foot, content) }
    if (LocalSharePanelInline.current) body() else Dialog(onDismiss, DialogProperties(usePlatformDefaultWidth = false)) { body() }
}

/** For the previews, which cannot draw a window of its own: the panel stands in the page. */
internal val LocalSharePanelInline = staticCompositionLocalOf { false }

@Composable
private fun SharePanelBody(
    title: String?, icon: ImageVector?, wide: Boolean, rows: Boolean, scrolls: Boolean,
    head: (@Composable () -> Unit)?, foot: @Composable () -> Unit, content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.padding(horizontal = 16.dp, vertical = 24.dp).widthIn(max = if (wide) 480.dp else 336.dp).fillMaxWidth()
            .background(role(UiRole.DIALOG_GROUND), SHARE_PANEL).dialogFrame(SHARE_PANEL).padding(horizontal = 8.dp, vertical = 16.dp),
    ) {
        val ink = role(UiRole.DIALOG_TITLE)
        if (title != null) Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) { Icon(icon, null, tint = role(UiRole.DIALOG_ICON), modifier = Modifier.size(22.dp)); Spacer(Modifier.width(10.dp)) }
            Text(title, color = ink, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.semantics { heading() })
        }
        if (head != null) Box(Modifier.padding(horizontal = 8.dp)) { head() }
        Spacer(Modifier.height(12.dp))
        Column(Modifier.weight(1f, fill = false).then(if (scrolls) Modifier.verticalScroll(rememberScrollState()) else Modifier).padding(horizontal = if (rows) 0.dp else 8.dp), content = content)
        Spacer(Modifier.height(12.dp))
        Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp), contentAlignment = Alignment.CenterEnd) { foot() }
    }
}
