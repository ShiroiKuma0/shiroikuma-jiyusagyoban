package com.sysadmindoc.ruledeck.ui.components

import com.sysadmindoc.ruledeck.core.model.Project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ProjectIconsTest {
    @Test
    fun `the icon is chosen from what the name says`() {
        assertEquals("clock", ProjectIcons.chosenFor("時間と日付 -- [116]").first)
        assertEquals("heart", ProjectIcons.chosenFor("健康 -- [30]").first)
        assertEquals("mic", ProjectIcons.chosenFor("音声覚書 -- [20][877]").first)
        assertEquals("lamp", ProjectIcons.chosenFor("通知明滅").first)
        assertEquals("bell", ProjectIcons.chosenFor("通知履歴 -- [06][447]").first)
        assertEquals("t:あ", ProjectIcons.chosenFor("日本語 -- [227]").first)
    }

    @Test
    fun `a general project keeps the directory icon`() {
        assertEquals(ProjectIcons.FOLDER, ProjectIcons.chosenFor("GNU Emacs").first)
    }

    @Test
    fun `an icon set by hand wins over the chosen one`() {
        assertEquals("star", ProjectIcons.keyOf(Project(name = "健康", icon = "star")))
        assertEquals("heart", ProjectIcons.keyOf(Project(name = "健康")))
    }

    @Test
    fun `every key is unique and every chosen key exists`() {
        val keys = ProjectIcons.catalogue.map { it.first }
        assertEquals(keys.size, keys.toSet().size)
        listOf("時間", "健康", "携帯", "音声", "音楽", "通知", "鍵", "接続", "共有", "凍結", "回転", "雷", "起動完了", "電池", "隧道", "生存", "画面", "保存", "アプリ起動", "試験", "Jami", "車")
            .forEach { assertNotNull(it, ProjectIcons.vector(ProjectIcons.chosenFor(it).first)) }
    }
}
