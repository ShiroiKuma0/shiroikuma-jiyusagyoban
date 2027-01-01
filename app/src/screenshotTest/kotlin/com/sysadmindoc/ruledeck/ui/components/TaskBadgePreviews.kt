package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.core.icons.TaskKind
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme

// The badge of every kind of task on one icon, at the size of a list row and at twice that, and the sign for
// information as an icon.

private fun disc(): ImageBitmap = ImageBitmap(96, 96).also { bitmap ->
    Canvas(bitmap).drawCircle(Offset(48f, 48f), 46f, Paint().apply { color = Color(0xFF7F5AB6) })
}

@PreviewTest
@Preview(widthDp = 420, heightDp = 220)
@Composable
fun TaskBadgesPreview() {
    RuleDeckTheme {
        Column(Modifier.background(Color.Black).padding(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf(28.dp, 56.dp).forEach { size ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    TaskKind.entries.forEach { kind -> TaskBadged(kind, size) { Image(disc(), null, Modifier.size(size)) } }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(InfoSignIcon, null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
                Icon(InfoSignIcon, null, Modifier.size(40.dp), tint = MaterialTheme.colorScheme.primary)
                InfoSign(MaterialTheme.colorScheme.primary, 40.dp)
                Text("HAND · START · HALT · SETTINGS · SERVICE · GUIDE", color = Color.White)
            }
        }
    }
}

@PreviewTest
@Preview(widthDp = 380, heightDp = 900)
@Composable
fun SignsBodyPreview() {
    RuleDeckTheme {
        androidx.compose.material3.Surface(color = Color.Black) { SignsBody(Sign.SKIPPED, null, Modifier.padding(16.dp)) }
    }
}
