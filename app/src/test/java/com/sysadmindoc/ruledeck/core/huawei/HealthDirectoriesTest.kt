package com.sysadmindoc.ruledeck.core.huawei

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File

class HealthDirectoriesTest {

    private val held = HealthDirectories.source

    @After fun restore() { HealthDirectories.source = held }

    private fun settings(vararg pairs: Pair<String, String>) {
        val map = mapOf(*pairs)
        HealthDirectories.source = { map[it] }
    }

    @Test fun `the settings are the directories`() {
        settings(
            "Huawei_WalkDir" to " /sdcard/Documents/Zdravi/prochazky ", "Huawei_FaceDir" to "/sdcard/faces",
            "Huawei_BpDir" to "/sdcard/Documents/tlak", "Huawei_DiagDir" to "/sdcard/Documents/diag",
        )
        assertEquals(File("/sdcard/Documents/diag"), HealthDirectories.diagnostics())
        assertEquals("/sdcard/Documents/Zdravi/prochazky", HealthDirectories.walks())
        assertEquals("/sdcard/faces", HealthDirectories.faces())
        assertEquals(File("/sdcard/Documents/Zdravi/prochazky"), HealthDirectories.workoutFiles())
        assertEquals(File("/sdcard/Documents/tlak"), HealthDirectories.bloodPressure())
    }

    @Test fun `no setting means no directory — there is no default`() {
        settings()
        assertNull(HealthDirectories.walks())
        assertNull(HealthDirectories.faces())
        assertNull(HealthDirectories.workoutFiles())
        assertNull(HealthDirectories.bloodPressure())
        assertNull(HealthDirectories.diagnostics())
    }

    @Test fun `a blank, unresolved or relative value is no setting`() {
        settings("Huawei_WalkDir" to "  ", "Huawei_FaceDir" to "%Huawei_FaceDir", "Huawei_BpDir" to "1")
        assertNull(HealthDirectories.bloodPressure())
        assertNull(HealthDirectories.walks())
        assertNull(HealthDirectories.faces())
    }

    @Test fun `a failing source is no setting`() {
        HealthDirectories.source = { error("not ready") }
        assertNull(HealthDirectories.walks())
    }

    @Test fun `asking for a directory never creates it`() {
        val dir = File(System.getProperty("java.io.tmpdir"), "health-dirs-${System.nanoTime()}")
        settings("Huawei_WalkDir" to dir.path)
        HealthDirectories.workoutFiles()
        assertFalse(dir.exists())
    }

    @Test fun `the health code holds no path of one phone's own storage`() {
        val roots = listOf("app/src/main/java", "src/main/java").map(::File).first { it.isDirectory }
        val offenders = roots.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && ("huawei" in it.path.lowercase()) }
            .flatMap { f ->
                f.readLines().filter { "\"/sdcard/〇" in it || "_DIR = \"/sdcard/" in it || "?: \"/sdcard/" in it }.map { "${f.name}: ${it.trim()}" }
            }
            .toList()
        assertEquals(emptyList<String>(), offenders)
    }
}
