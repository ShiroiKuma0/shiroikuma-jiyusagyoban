package com.sysadmindoc.ruledeck.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.unit.dp
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

/**
 * FORK (白い熊, 2026-12-22): the search field and the sort control of a list live in the HEADER, as
 * two icons — the large field that stood above every list was almost never used and cost a row.
 * A list says here what it offers; the header draws the icons; the field appears above the list
 * only while it is open or holds a text, so that a filtered list never looks like a complete one.
 */
@Stable
class ListTools {
    /** The list on screen has a search. */
    var hasSearch by mutableStateOf(false)
    /** The field is open (by the header's magnifier). */
    var searchOpen by mutableStateOf(false)
    /** The search holds a text — the field then stays, whatever [searchOpen] says. */
    var hasQuery by mutableStateOf(false)
    /** The list's sort control, drawn by the header as an icon. */
    var sort by mutableStateOf<(@Composable () -> Unit)?>(null)
    /** Set by the header's magnifier: the field takes the keyboard when it appears. */
    var wantsFocus by mutableStateOf(false)
}

val LocalListTools = compositionLocalOf<ListTools?> { null }

/** A list tells the header what it offers. [query] is null for a list without a search. */
@Composable
internal fun ListToolsRegister(query: String?, sort: (@Composable () -> Unit)? = null) {
    val tools = LocalListTools.current ?: return
    SideEffect {
        tools.hasSearch = query != null
        tools.hasQuery = !query.isNullOrEmpty()
        tools.sort = sort
    }
    DisposableEffect(tools) {
        onDispose {
            tools.hasSearch = false
            tools.hasQuery = false
            tools.searchOpen = false
            tools.sort = null
        }
    }
}

/** Whether the list shows its search field now. Without a header to hold the icons it always does. */
@Composable
internal fun listSearchShown(query: String): Boolean {
    val tools = LocalListTools.current ?: return true
    return tools.searchOpen || query.isNotEmpty()
}

/** The search field of a list: one line, with ✕ that empties and closes it. Back closes it too. */
@Composable
internal fun ListSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val tools = LocalListTools.current
    val focus = remember { FocusRequester() }
    val close = {
        onQueryChange("")
        tools?.searchOpen = false
    }
    if (tools != null) {
        BackHandler(enabled = tools.searchOpen || query.isNotEmpty()) { close() }
        LaunchedEffect(tools.wantsFocus) {
            if (tools.wantsFocus) {
                runCatching { focus.requestFocus() }
                tools.wantsFocus = false
            }
        }
    }
    // One line of text high: the stock field is 56 dp with wide padding, which a search does not need.
    val ink = role(UiRole.BAR_ICON)
    val text = MaterialTheme.colorScheme.onSurface
    Row(
        modifier
            .fillMaxWidth()
            .height(40.dp)
            .border(1.25.dp, ink, RoundedCornerShape(20.dp))
            .padding(start = 12.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.Search, contentDescription = tr("Search"), tint = ink, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(placeholder, color = text.copy(alpha = 0.6f), style = MaterialTheme.typography.bodyLarge, maxLines = 1)
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth().focusRequester(focus),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = text),
                cursorBrush = SolidColor(ink),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            )
        }
        if (tools != null || query.isNotEmpty()) {
            Box(Modifier.size(36.dp).clip(CircleShape).clickable(onClick = close), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Clear, contentDescription = tr("Close search"), tint = ink, modifier = Modifier.size(20.dp))
            }
        }
    }
}

/** The header's two icons: the magnifier (ringed while a search is open or set) and the sort control. */
@Composable
internal fun ListToolsIcons(tools: ListTools) {
    if (tools.hasSearch) {
        val lit = tools.searchOpen || tools.hasQuery
        val ink = role(UiRole.BAR_ICON)
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .then(if (lit) Modifier.border(1.25.dp, ink, CircleShape) else Modifier)
                .clickable {
                    if (tools.searchOpen && !tools.hasQuery) {
                        tools.searchOpen = false
                    } else {
                        tools.searchOpen = true
                        tools.wantsFocus = true
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Search, contentDescription = tr("Search"), tint = ink, modifier = Modifier.size(22.dp))
        }
    }
    tools.sort?.invoke()
}
