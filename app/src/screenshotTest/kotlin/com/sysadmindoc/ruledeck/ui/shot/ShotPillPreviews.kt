package com.sysadmindoc.ruledeck.ui.shot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.scenes.ShotPills

@PreviewTest
@Preview(name = "the buttons on dark and light, three languages", widthDp = 560, heightDp = 470)
@Composable
fun ShotPillsPreview() = Row {
    listOf(
        Color.Black to listOf("Whole page", "Highlight", "To PC", "Share", "Keep"),
        Color.White to listOf("Celá stránka", "Zvýraznit", "Do PC", "Sdílet", "Ponechat"),
        Color.White to listOf("全体", "印す", "PCへ", "共有", "残す"),
    ).forEach { (ground, words) ->
        Box(Modifier.background(ground).padding(12.dp)) {
            AndroidView({ context ->
                ShotPills.column(context, listOf(
                    ShotPills.Pill(words[0], R.drawable.ic_shot_page, 0xFFFFFF00.toInt(), outlined = true) {},
                    ShotPills.Pill(words[1], R.drawable.ic_shot_marker, 0xFFFFFF00.toInt()) {},
                    ShotPills.Pill(words[2], R.drawable.ic_shot_to_pc, 0xFF0050FF.toInt()) {},
                    ShotPills.Pill(words[3], R.drawable.ic_shot_share, 0xFF0050FF.toInt()) {},
                    ShotPills.Pill(words[4], R.drawable.ic_shot_keep, 0xFFFFFFFF.toInt()) {},
                )) {}
            })
        }
    }
}
