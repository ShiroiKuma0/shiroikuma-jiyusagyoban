package com.sysadmindoc.ruledeck.core.automation

import com.opentasker.core.automation.AutomationProvider
import com.sysadmindoc.ruledeck.core.gengoshima.GengoshimaIntake
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class AutomationCallerScopeTest {
    private fun jikan(method: String, task: String?, project: String?, target: String?) =
        AutomationCallers.scopeRefusal(AutomationCallers.JIKAN, method, task, project, target)

    @Test fun `the names are the provider's`() {
        assertEquals(AutomationProvider.METHOD_RUN_TASK, AutomationCallers.METHOD_RUN_TASK)
        assertEquals(GengoshimaIntake.METHOD, AutomationCallers.METHOD_INTAKE)
    }

    @Test fun `jikan runs its one task about itself`() {
        assertNull(jikan("run_task", "起動マネージャーを開く", "アプリ起動", "shiroikuma.jikan"))
        assertNull(jikan("run_task", "起動マネージャーを開く", null, "shiroikuma.jikan"))
    }

    @Test fun `jikan gets nothing else`() {
        for (m in listOf("export", "import", "describe", "cancel", "gengoshima_intake")) {
            assertNotNull(m, jikan(m, "起動マネージャーを開く", "アプリ起動", "shiroikuma.jikan"))
        }
        assertNotNull(jikan("run_task", "再起動", "アプリ起動", "shiroikuma.jikan"))
        assertNotNull(jikan("run_task", null, null, "shiroikuma.jikan"))
        assertNotNull(jikan("run_task", "起動マネージャーを開く", "携帯", "shiroikuma.jikan"))
        assertNotNull(jikan("run_task", "起動マネージャーを開く", "アプリ起動", "shiroikuma.oyokanri"))
        assertNotNull(jikan("run_task", "起動マネージャーを開く", "アプリ起動", null))
    }

    @Test fun `kxkb keeps its one method and the others the whole door`() {
        assertNull(AutomationCallers.scopeRefusal(AutomationCallers.KXKB, "gengoshima_intake", null, null, null))
        assertNotNull(AutomationCallers.scopeRefusal(AutomationCallers.KXKB, "export", null, null, null))
        assertNull(AutomationCallers.scopeRefusal("shiroikuma.oyokanri", "export", null, null, null))
        assertNull(AutomationCallers.scopeRefusal("shiroikuma.oyokanri", "run_task", "x", "y", "z"))
    }

    @Test fun `kuruma runs any task and lists them, and nothing else`() {
        assertEquals(AutomationProvider.METHOD_LIST_TASKS, AutomationCallers.METHOD_LIST_TASKS)
        assertNull(AutomationCallers.scopeRefusal(AutomationCallers.KURUMA, "run_task", "音声覚書 切替 -- [20][877]", "音声覚書", null))
        assertNull(AutomationCallers.scopeRefusal(AutomationCallers.KURUMA, "run_task", "何でも", null, null))
        assertNull(AutomationCallers.scopeRefusal(AutomationCallers.KURUMA, "list_tasks", null, null, null))
        for (m in listOf("export", "import", "describe", "cancel", "gengoshima_intake")) {
            assertNotNull(m, AutomationCallers.scopeRefusal(AutomationCallers.KURUMA, m, null, null, null))
        }
    }

    @Test fun `mpv kakucho hands over a corrected transcription and nothing else`() {
        val mpv = AutomationCallers.MPV
        assertNull(AutomationCallers.scopeRefusal(mpv, "run_task", "音声覚書 転写更新 -- [20][877]", "音声覚書", null))
        assertNull(AutomationCallers.scopeRefusal(mpv, "run_task", "音声覚書 転写更新 -- [20][877]", null, null))
        assertEquals("ERROR:not_allowed", AutomationCallers.scopeRefusal(mpv, "run_task", "音声覚書 切替 -- [20][877]", "音声覚書", null))
        assertEquals("ERROR:not_allowed", AutomationCallers.scopeRefusal(mpv, "run_task", "音声覚書 転写更新 -- [20][877]", "物理鍵", null))
        for (m in listOf("export", "import", "describe", "cancel", "list_tasks", "gengoshima_intake")) {
            assertNotNull(m, AutomationCallers.scopeRefusal(mpv, m, null, null, null))
        }
    }

    @Test fun `kiji says where its grip is, hands a swipe back, and nothing else`() {
        val kiji = AutomationCallers.KIJI
        assertEquals(AutomationProvider.METHOD_EDGE_GAP, AutomationCallers.METHOD_EDGE_GAP)
        assertEquals(AutomationProvider.METHOD_EDGE_SWIPE, AutomationCallers.METHOD_EDGE_SWIPE)
        assertNull(AutomationCallers.scopeRefusal(kiji, "edge_gap", null, null, null))
        assertNull(AutomationCallers.scopeRefusal(kiji, "edge_swipe", null, null, null))
        for (m in listOf("export", "import", "describe", "cancel", "list_tasks", "run_task", "gengoshima_intake")) {
            assertNotNull(m, AutomationCallers.scopeRefusal(kiji, m, "何でも", null, null))
        }
    }
}
