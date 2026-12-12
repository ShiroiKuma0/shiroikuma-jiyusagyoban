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
}
