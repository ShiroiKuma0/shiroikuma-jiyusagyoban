package com.sysadmindoc.ruledeck.core.huawei

import com.sysadmindoc.ruledeck.ProductionSources
import kotlin.io.path.name
import kotlin.io.path.readText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * A task of 「健康」 is never looked up by a Japanese name written at the place of the look-up: the
 * name is a constant or a row of the board's table, and the look-up goes through
 * [HealthTaskNames.find] — or a project exported in another language would silently do nothing.
 */
class HealthTaskNamesSourceTest {

    private val code = "-- [727]"

    /** A line of code: not a comment, not KDoc. */
    private fun codeLines(text: String): List<String> =
        text.lines().filterNot { line -> line.trimStart().let { it.startsWith("//") || it.startsWith("*") || it.startsWith("/*") } }

    @Test
    fun `no look-up names a health task by a literal`() {
        val literalLookUp = Regex("""getByName(?:IgnoreCase)?\(\s*"[^"]*-- \[727\]""")
        val offenders = ProductionSources.allKotlinFiles().flatMap { file ->
            codeLines(file.readText()).filter { literalLookUp.containsMatchIn(it) }.map { "${file.name}: ${it.trim()}" }
        }
        assertEquals(emptyList<String>(), offenders)
    }

    @Test
    fun `a health task's name is written only where the names are kept`() {
        // The board's table, the constants, and the catalogue's descriptions (texts, not look-ups).
        val allowed = setOf("HuaweiBoardScreen.kt", "HealthTaskNames.kt", "ActionMetadata.kt", "ActionCapabilities.kt")
        val offenders = ProductionSources.allKotlinFiles().filter { it.name !in allowed }.flatMap { file ->
            codeLines(file.readText()).filter { line -> code in line && '"' in line.substringBefore(code) }
                .map { "${file.name}: ${it.trim()}" }
        }
        assertEquals(emptyList<String>(), offenders)
    }

    @Test
    fun `the places that run a health task ask the alias map`() {
        val lookUps = mapOf(
            "com/opentasker/ui/charts/huawei/HuaweiBoardActivity.kt" to "HealthTaskNames.find(",
            "com/sysadmindoc/ruledeck/ui/charts/huawei/HuaweiSyncSession.kt" to "HealthTaskNames.find(",
            "com/opentasker/core/huawei/GnssForecastReminder.kt" to "HealthTaskNames.find(",
            // The planned build and the “pairing lost” tap reach the engine by name.
            "com/opentasker/core/engine/AutomationService.kt" to "HealthTaskNames.aliasOf(",
        )
        lookUps.forEach { (path, call) ->
            val source = ProductionSources.read(path)
            assertTrue("$path no longer asks the alias map", call in source)
        }
        // And none of the health files looks a task up past the map.
        listOf(
            "com/opentasker/ui/charts/huawei/HuaweiBoardActivity.kt",
            "com/sysadmindoc/ruledeck/ui/charts/huawei/HuaweiSyncSession.kt",
            "com/opentasker/core/huawei/GnssForecastReminder.kt",
            "com/opentasker/core/huawei/GnssRebuildSchedule.kt",
            "com/sysadmindoc/ruledeck/core/huawei/HuaweiBondWatch.kt",
            "com/sysadmindoc/ruledeck/core/actions/HuaweiAlmanacWatchAction.kt",
        ).forEach { path ->
            assertTrue("$path looks a task up by name directly", "taskDao().getByName(" !in ProductionSources.read(path) && "taskDao()?.getByName(" !in ProductionSources.read(path))
        }
    }

    @Test
    fun `the constants are the names the board knows`() {
        val board = ProductionSources.read("com/sysadmindoc/ruledeck/ui/charts/huawei/HuaweiBoardScreen.kt")
        assertTrue("\"${HealthTaskNames.PAIR}\"" in board)
        assertTrue("\"${HealthTaskNames.SETTINGS}\"" in board)
        assertEquals(HealthTaskNames.PAIR, HuaweiBondWatch.RECONNECT_TASK)
    }
}
