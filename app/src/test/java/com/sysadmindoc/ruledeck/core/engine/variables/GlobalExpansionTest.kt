package com.sysadmindoc.ruledeck.core.engine.variables

import com.sysadmindoc.ruledeck.core.storage.SUPER_GLOBAL_PROJECT_ID
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test

class GlobalExpansionTest {
    private val names = listOf("GxTestOne", "GxTestTwo")

    @After fun clean() {
        names.forEach { PersistentGlobalScope.unsetByHand(SUPER_GLOBAL_PROJECT_ID, it) }
        PersistentGlobalScope.unsetByHand(41L, "GxTestOne")
    }

    @Test fun `a text follows every write although the table is shared`() {
        PersistentGlobalScope.setByHand(SUPER_GLOBAL_PROJECT_ID, "GxTestOne", "a")
        assertEquals("a-a", expandAgainstGlobals("%GxTestOne-%GxTestOne"))
        // The same state of the variables: the same answer, from the same table.
        assertEquals("[a]", expandAgainstGlobals("[%GxTestOne]"))
        PersistentGlobalScope.setByHand(SUPER_GLOBAL_PROJECT_ID, "GxTestOne", "b")
        assertEquals("[b]", expandAgainstGlobals("[%GxTestOne]"))
        PersistentGlobalScope.unsetByHand(SUPER_GLOBAL_PROJECT_ID, "GxTestOne")
        assertEquals("[]", expandAgainstGlobals("[%GxTestOne]"))
    }

    @Test fun `a variable of a project is found without naming the project`() {
        PersistentGlobalScope.setByHand(41L, "GxTestOne", "of the project")
        assertEquals("of the project", expandAgainstGlobals("%GxTestOne"))
    }

    @Test fun `a text without a variable stays as written`() {
        PersistentGlobalScope.setByHand(SUPER_GLOBAL_PROJECT_ID, "GxTestTwo", "x")
        assertEquals("#FFFF00", expandAgainstGlobals("#FFFF00"))
        assertEquals("", expandAgainstGlobals(""))
    }

    @Test fun `expanding leaves nothing behind for the next text`() {
        PersistentGlobalScope.setByHand(SUPER_GLOBAL_PROJECT_ID, "GxTestTwo", "1¦2¦3")
        val first = expandAgainstGlobals("%GxTestTwo")
        assertEquals(first, expandAgainstGlobals("%GxTestTwo"))
        assertEquals("1¦2¦3", PersistentGlobalScope.get(SUPER_GLOBAL_PROJECT_ID, "GxTestTwo"))
    }
}
