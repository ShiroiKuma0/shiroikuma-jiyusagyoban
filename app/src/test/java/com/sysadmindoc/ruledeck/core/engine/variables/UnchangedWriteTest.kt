package com.sysadmindoc.ruledeck.core.engine.variables

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UnchangedWriteTest {
    private val project = 987_654L
    private fun revision() = PersistentGlobalScope.revision.value

    @Test fun `a value written again as it stands is no change`() {
        PersistentGlobalScope.setByHand(project, "Unchanged_A", "one")
        val before = revision()
        PersistentGlobalScope.setByHand(project, "Unchanged_A", "one")
        assertEquals(before, revision())
        assertEquals("one", PersistentGlobalScope.get(project, "Unchanged_A"))
    }

    @Test fun `a new value is a change, and so is the first write`() {
        val start = revision()
        PersistentGlobalScope.setByHand(project, "Unchanged_B", "one")
        assertEquals(start + 1, revision())
        PersistentGlobalScope.setByHand(project, "Unchanged_B", "two")
        assertEquals(start + 2, revision())
        assertEquals("two", PersistentGlobalScope.get(project, "Unchanged_B"))
    }

    @Test fun `deleting what is not there is no change`() {
        PersistentGlobalScope.setByHand(project, "Unchanged_C", "one")
        val before = revision()
        PersistentGlobalScope.unsetByHand(project, "Unchanged_C")
        assertEquals(before + 1, revision())
        assertNull(PersistentGlobalScope.get(project, "Unchanged_C"))
        PersistentGlobalScope.unsetByHand(project, "Unchanged_C")
        assertEquals(before + 1, revision())
    }
}

class AnyByNameTest {
    @Test fun `one variable is found by name as the merged table would answer`() {
        PersistentGlobalScope.setByHand(876_543L, "AnyByName_A", "in a project")
        PersistentGlobalScope.setByHand(0L, "AnyByName_B", "super")
        listOf("AnyByName_A", "AnyByName_B", "AnyByName_none").forEach {
            assertEquals(it, PersistentGlobalScope.snapshotAll()[it], PersistentGlobalScope.anyByName(it))
        }
    }

    @Test fun `a project's value comes before the super global of the same name`() {
        PersistentGlobalScope.setByHand(0L, "AnyByName_C", "super")
        PersistentGlobalScope.setByHand(876_543L, "AnyByName_C", "project")
        assertEquals("project", PersistentGlobalScope.anyByName("AnyByName_C"))
        assertEquals(PersistentGlobalScope.snapshotAll()["AnyByName_C"], PersistentGlobalScope.anyByName("AnyByName_C"))
    }
}
