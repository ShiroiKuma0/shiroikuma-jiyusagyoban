package com.sysadmindoc.ruledeck.ui.tabs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.core.model.Project
import com.sysadmindoc.ruledeck.ui.components.HouseTab
import com.sysadmindoc.ruledeck.ui.components.HouseTabBar
import com.sysadmindoc.ruledeck.ui.components.LocalTabCollapse
import com.sysadmindoc.ruledeck.ui.components.ProjectIcons
import com.sysadmindoc.ruledeck.ui.components.TabCollapseState
import com.sysadmindoc.ruledeck.ui.components.WrappedHouseTabs
import com.sysadmindoc.ruledeck.ui.components.projectTint
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

/** The round project tabs and the hanging area tabs — rendered because their shape is the point. */
private val NAMES = listOf(
    "時間と日付 -- [116]", "健康 -- [30]", "携帯 -- [06][55]", "音声覚書 -- [20][877]", "音楽端灯", "通知履歴 -- [06][447]",
    "通知明滅", "物理鍵", "接続", "共有アプリ", "凍結融解", "回転", "雷起動盤", "起動完了", "電池線", "隧道", "生存監視",
    "画面操作", "保存復元", "アプリ起動", "イベント試験", "GNU Jami", "日本語 -- [227]", "文字認識", "GNU Emacs",
)

@Composable
private fun projectTabs(): List<HouseTab> = buildList {
    add(HouseTab(-1, "すべて", 412, vector = Icons.Filled.Apps, tint = role(UiRole.ICON_VIEW)))
    add(HouseTab(-2, "未分類", 3, vector = Icons.Filled.Inbox, tint = role(UiRole.ICON_SHARE), alert = true))
    NAMES.forEachIndexed { i, n ->
        val p = Project(id = i + 1L, name = n)
        add(HouseTab(p.id, n, 7 + i, iconKey = ProjectIcons.keyOf(p), tint = projectTint(p), movable = true))
    }
}

@Composable
private fun Areas() {
    HouseTabBar(
        tabs = listOf(
            HouseTab(0, "モニター", vector = Icons.Filled.MonitorHeart, tint = role(UiRole.ICON_CONNECT)),
            HouseTab(1, "プロジェクト", vector = Icons.Filled.Folder, tint = role(UiRole.ICON_VIEW)),
            HouseTab(2, "プロファイル", vector = Icons.Filled.CheckCircle, tint = role(UiRole.ICON_SHARE)),
            HouseTab(3, "タスク", vector = Icons.Filled.Checklist, tint = role(UiRole.ICON_CONTACT), alert = true),
            HouseTab(4, "変数", vector = Icons.Filled.DataObject, tint = role(UiRole.ICON_MESSAGE)),
        ),
        selectedId = 3,
        onSelect = {},
        hanging = true,
    )
}

@PreviewTest
@Preview(name = "tabs_open", widthDp = 400, heightDp = 360)
@Composable
fun TabsOpen() = RuleDeckTheme {
    Surface {
        Column(Modifier.fillMaxWidth()) {
            WrappedHouseTabs(projectTabs(), selectedId = 4, onSelect = {})
            Spacer(Modifier.height(24.dp))
            Areas()
        }
    }
}

@PreviewTest
@Preview(name = "tabs_areas", widthDp = 700, heightDp = 60)
@Composable
fun TabsAreas() = RuleDeckTheme {
    // Wide enough for the shown area tab: its joints with the tabs beside it are the point.
    Surface { Areas() }
}

@PreviewTest
@Preview(name = "tabs_folded", widthDp = 400, heightDp = 120)
@Composable
fun TabsFolded() = RuleDeckTheme {
    Surface {
        // Folded all the way: only the line of the project in front is left.
        val folded = TabCollapseState().also { it.fold(10_000f) }
        CompositionLocalProvider(LocalTabCollapse provides folded) {
            Column(Modifier.fillMaxWidth()) { WrappedHouseTabs(projectTabs(), selectedId = 12, onSelect = {}) }
        }
    }
}

@PreviewTest
@Preview(name = "tabs_two_lines", widthDp = 700, heightDp = 120)
@Composable
fun TabsTwoLines() = RuleDeckTheme {
    Surface {
        // Folded until two lines are left: every project is still there, the lines scroll sideways.
        val folded = TabCollapseState().also { it.fold(40f * 2.625f * 4f) }
        CompositionLocalProvider(LocalTabCollapse provides folded) {
            Column(Modifier.fillMaxWidth()) { WrappedHouseTabs(projectTabs(), selectedId = 12, onSelect = {}) }
        }
    }
}

@PreviewTest
@Preview(name = "tabs_slid", widthDp = 700, heightDp = 330)
@Composable
fun TabsSlid() = RuleDeckTheme {
    Surface {
        Column(Modifier.fillMaxWidth()) {
            for (slid in listOf(0f, 400f, 900f)) {
                val folded = TabCollapseState().also { it.fold(40f * 2.625f * 4f) }
                CompositionLocalProvider(LocalTabCollapse provides folded) {
                    Column(Modifier.fillMaxWidth()) { WrappedHouseTabs(projectTabs(), selectedId = 12, onSelect = {}, initialSlide = slid) }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
