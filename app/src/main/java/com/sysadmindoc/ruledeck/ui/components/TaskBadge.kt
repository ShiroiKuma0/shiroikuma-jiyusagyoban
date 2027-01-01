package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.sysadmindoc.ruledeck.core.icons.TaskKind

// The badge on a task's icon says what the task is for (白い熊, 2027-01-01): a triangle starts the project, a
// square halts it, sliders are its settings, a gear is a task that a profile or another task runs, and the boxed
// 解 is the guide. A task run by hand has none. The icon under it keeps its full colour: a dimmed one would read
// as "switched off". The badge lies inside the icon's own square, so a row is no larger with it.

/** The badge of [kind], [size] across; nothing for a task run by hand. */
@Composable
fun TaskBadge(kind: TaskKind, size: Dp, modifier: Modifier = Modifier) {
    val accent = MaterialTheme.colorScheme.primary
    if (kind == TaskKind.GUIDE) {
        Canvas(modifier.size(size)) { drawInfoSign(accent, Color.Black) }
        return
    }
    val glyph = when (kind) {
        TaskKind.START -> Icons.Filled.PlayArrow
        TaskKind.HALT -> Icons.Filled.Stop
        TaskKind.SETTINGS -> Icons.Filled.Tune
        TaskKind.SERVICE -> Icons.Filled.Settings
        else -> return
    }
    Box(
        modifier.size(size).clip(CircleShape).background(Color.Black).border(size * 0.08f, accent, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(glyph, null, Modifier.size(size * 0.7f), tint = accent)
    }
}

/**
 * [content], [size] square, with the badge of [kind] at its lower right. A long press on the badge explains it;
 * [onTap] is what a tap on [content] does, so that a tap on the badge does the same.
 */
@Composable
fun TaskBadged(kind: TaskKind?, size: Dp, modifier: Modifier = Modifier, onTap: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        content()
        if (kind != null && kind != TaskKind.HAND) TaskBadge(kind, size * 0.56f, Modifier.align(Alignment.BottomEnd).explainsSign(badge = kind, onTap = onTap))
    }
}
