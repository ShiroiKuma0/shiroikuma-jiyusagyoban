package com.sysadmindoc.ruledeck.core.transfer

import com.sysadmindoc.ruledeck.core.engine.ArgLanguage
import com.sysadmindoc.ruledeck.core.model.ActionSpec
import com.sysadmindoc.ruledeck.ui.screens.preservedActionArgs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

/** An import keeps the value of a `var.set` step marked `keep_on_import`. */
class ImportKeepsTest {

    private fun set(name: String, value: String?, vararg more: Pair<String, String>, label: String? = null) =
        ActionSpec(type = "var.set", label = label, args = buildMap {
            put("name", name)
            if (value != null) put("value", value)
            putAll(more)
        })

    private val keep = ImportKeeps.FLAG to "true"

    @Test
    fun `the value on the phone stays and everything else arrives`() {
        val old = listOf(
            set("Huawei_Address", "AA:BB:CC:DD:EE:FF", label = "old label"),
            set("Huawei_Lookback", "48"),
            set("Huawei_Timeout", "200"),
        )
        val incoming = listOf(
            ActionSpec(type = "flow.comment", args = mapOf("text" to "new")),
            set("Huawei_Address", "", keep, label = "new label"),
            set("%Huawei_Lookback", "24", keep, "extra" to "x"),
            set("Huawei_Timeout", "180"),
            set("Huawei_New", "default", keep),
        )
        val (merged, kept) = ImportKeeps.merge(old, incoming)
        assertEquals(2, kept)
        assertEquals("flow.comment", merged[0].type)
        // The old value, under the incoming step's label and flag.
        assertEquals(mapOf("name" to "Huawei_Address", "value" to "AA:BB:CC:DD:EE:FF", ImportKeeps.FLAG to "true"), merged[1].args)
        assertEquals("new label", merged[1].label)
        // Matched as task.editaction matches: trimmed, without the leading %.
        assertEquals("48", merged[2].args["value"])
        assertEquals("x", merged[2].args["extra"])
        assertEquals("%Huawei_Lookback", merged[2].args["name"])
        // Not marked: the shipped value.
        assertEquals("180", merged[3].args["value"])
        // A new setting: its shipped default.
        assertEquals("default", merged[4].args["value"])
    }

    @Test
    fun `the old value comes with its own texts in other languages, as a set`() {
        val old = listOf(set("Greeting", "Hello", "value_cs" to "Ahoj"))
        val incoming = listOf(set("Greeting", "Hi", "value_ja" to "やあ", keep))
        val (merged, kept) = ImportKeeps.merge(old, incoming)
        assertEquals(1, kept)
        assertEquals(mapOf("name" to "Greeting", "value" to "Hello", "value_cs" to "Ahoj", ImportKeeps.FLAG to "true"), merged.single().args)
    }

    @Test
    fun `nothing marked, or nothing to keep from, returns the incoming steps themselves`() {
        val incoming = listOf(set("A", "1"))
        assertSame(incoming, ImportKeeps.merge(listOf(set("A", "9")), incoming).first)
        val marked = listOf(set("A", "1", keep))
        val (merged, kept) = ImportKeeps.merge(emptyList(), marked)
        assertSame(marked, merged)
        assertEquals(0, kept)
        // The flag must say yes.
        assertEquals(0, ImportKeeps.merge(listOf(set("A", "9")), listOf(set("A", "1", ImportKeeps.FLAG to "false"))).second)
        // An old step without a value has nothing to keep.
        assertEquals("1", ImportKeeps.merge(listOf(set("A", null)), marked).first.single().args["value"])
        // Another action that happens to carry the flag is left alone.
        val other = listOf(ActionSpec(type = "flash", args = mapOf("name" to "A", "text" to "t", ImportKeeps.FLAG to "true")))
        assertEquals(0, ImportKeeps.merge(listOf(set("A", "9")), other).second)
    }

    @Test
    fun `the first old step of a name is the one that counts`() {
        val old = listOf(set("A", "first"), set("A", "second"))
        assertEquals("first", ImportKeeps.merge(old, listOf(set("A", "x", keep))).first.single().args["value"])
    }

    @Test
    fun `the flag is no language variant and survives the action editor`() {
        assertFalse(ArgLanguage.isLanguageVariant(ImportKeeps.FLAG))
        assertEquals(ImportKeeps.FLAG, ArgLanguage.baseKey(ImportKeeps.FLAG))
        // The editor rebuilds args from its fields; an argument no field declares is carried over.
        val preserved = preservedActionArgs(
            actionId = "var.set",
            fieldKeys = listOf("name", "value"),
            existing = mapOf("name" to "A", "value" to "1", ImportKeeps.FLAG to "true"),
        )
        assertEquals(mapOf(ImportKeeps.FLAG to "true"), preserved)
        assertTrue(ImportKeeps.isKept(set("A", "1", keep)))
    }
}
