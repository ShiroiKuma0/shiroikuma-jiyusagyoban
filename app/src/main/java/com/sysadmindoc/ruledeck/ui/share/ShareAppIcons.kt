package com.sysadmindoc.ruledeck.ui.share

import android.content.Context
import android.content.pm.ApplicationInfo
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.components.FilterSearchField
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.Collator

// "App icon…" of the editor of a share pill (白い熊, 2026-12-31): the list of the installed apps, searched by name or app ID,
// with the house search field and 族. Ported from 白い熊 空中線 (ui/sk/SkShareIcons.kt).

/** An installed app; its icon is read when its row comes into sight. */
internal class ShareApp(val id: String, val name: String, val info: ApplicationInfo?) { var icon by mutableStateOf<ImageBitmap?>(null) }

internal object ShareApps {
    /** Every installed app that has an icon, by name. Not for the main thread. */
    fun all(context: Context): List<ShareApp> {
        val pm = context.packageManager; val names = Collator.getInstance()
        return pm.getInstalledApplications(0).filter { it.icon != 0 }.map { ShareApp(it.packageName, it.loadLabel(pm).toString(), it) }.sortedWith { a, b -> names.compare(a.name, b.name) }
    }

    fun isSister(id: String) = id.startsWith("shiroikuma.")

    /** What the list shows of [all] for [query], a part of a name or of an app ID, and with [sisters] the sister apps only. */
    fun found(all: List<ShareApp>, query: String, sisters: Boolean): List<ShareApp> {
        val word = query.trim()
        return all.filter { (!sisters || isSister(it.id)) && (word.isEmpty() || it.name.contains(word, ignoreCase = true) || it.id.contains(word, ignoreCase = true)) }
    }
}

/** The list of the installed apps; a tap hands over the ID of the app. [given]: for the previews, which cannot ask the system. */
@Composable
internal fun ShareAppIconDialog(onDismiss: () -> Unit, given: List<ShareApp>? = null, onPicked: (String) -> Unit) {
    val context = LocalContext.current
    val iconPx = with(LocalDensity.current) { 32.dp.roundToPx() }
    var query by remember { mutableStateOf("") }
    var sisters by remember { mutableStateOf(false) }
    val apps by produceState(given) { if (given == null) value = withContext(Dispatchers.IO) { runCatching { ShareApps.all(context) }.getOrDefault(emptyList()) } }
    val all = apps
    val found = remember(all, query, sisters) { ShareApps.found(all.orEmpty(), query, sisters) }
    SharePanel(
        onDismiss = onDismiss, title = tr("Icon of an app"), icon = Icons.Rounded.Apps, wide = true, scrolls = false,
        head = {
            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Family(sisters) { sisters = !sisters }
                Spacer(Modifier.width(8.dp))
                FilterSearchField(query, { query = it }, tr("Name or app ID"), found = found.size, total = all.orEmpty().size, anythingOn = false, onClearAll = {}, modifier = Modifier.weight(1f))
            }
        },
        foot = { OutlinedButton(onDismiss) { Icon(Icons.Rounded.Close, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text(tr("Cancel")) } },
    ) {
        if (all == null || found.isEmpty()) Text(if (all == null) tr("Reading…") else tr("No app matches."), color = role(UiRole.LIST_NOTE), fontSize = 15.sp, modifier = Modifier.padding(8.dp))
        else LazyVerticalGrid(GridCells.Adaptive(280.dp), Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(found, key = { it.id }) { app ->
                LaunchedEffect(app) {
                    val info = app.info
                    if (app.icon == null && info != null) app.icon = withContext(Dispatchers.IO) { runCatching { info.loadIcon(context.packageManager).toBitmap(iconPx, iconPx).asImageBitmap() }.getOrNull() }
                }
                Row(Modifier.fillMaxWidth().clickable(role = Role.Button) { onPicked(app.id) }.padding(horizontal = 6.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(32.dp)) { app.icon?.let { Image(it, null, Modifier.fillMaxSize()) } }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(app.name, color = role(UiRole.DIALOG_BODY), fontSize = 16.sp, lineHeight = 20.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(app.id, color = role(UiRole.LIST_NOTE), fontSize = 13.sp, lineHeight = 16.sp, maxLines = 1, overflow = TextOverflow.MiddleEllipsis)
                    }
                }
            }
        }
    }
}

/** 族: the sister apps only. The round button at the left of a list of apps; its sign is the same in every language. */
@Composable
private fun Family(on: Boolean, onClick: () -> Unit) {
    val accent = role(UiRole.FILTER_ON); val says = tr("Sister apps only")
    Box(
        Modifier.size(40.dp).clip(CircleShape).border(BorderStroke(if (on) 3.dp else 1.25.dp, if (on) accent else role(UiRole.FILTER_OFF)), CircleShape)
            .toggleable(on, role = Role.Switch) { onClick() }.semantics { contentDescription = says },
        contentAlignment = Alignment.Center,
    ) { Text("族", color = accent, fontSize = 18.sp, fontWeight = if (on) FontWeight.Bold else FontWeight.Normal) }
}
