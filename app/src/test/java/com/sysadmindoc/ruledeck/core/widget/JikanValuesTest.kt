package com.sysadmindoc.ruledeck.core.widget

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JikanValuesTest {
    @Test fun `a key becomes an upper-case variable`() {
        assertEquals("JIKAN_WORLD_1_TIME", JikanValues.variableFor("world_1_time"))
        assertEquals("JIKAN_TIME_JA_24", JikanValues.variableFor("time_ja_24"))
        assertNull(JikanValues.variableFor("bad key"))
        assertNull(JikanValues.variableFor(""))
    }

    @Test fun `a template that names nothing asks for nothing`() {
        assertEquals(emptyMap<String, String>(), JikanValues.variablesFor("%DT_HOUR", mapOf("time" to "07:05")))
    }

    @Test fun `named variables are filled and unknown ones come out empty`() {
        val raw = """{"text":"%JIKAN_TIME_JA %JIKAN_WORLD_2_TIME / %JIKAN_ALARM_NEXT"}"""
        val got = JikanValues.variablesFor(raw, mapOf("time_ja" to "午前七時五分", "alarm_next" to "", "date" to "2026-12-12"))
        assertEquals(
            mapOf("JIKAN_TIME_JA" to "午前七時五分", "JIKAN_WORLD_2_TIME" to "", "JIKAN_ALARM_NEXT" to ""),
            got,
        )
    }

    @Test fun `without an answer every named variable is empty`() {
        assertEquals(mapOf("JIKAN_TIME" to ""), JikanValues.variablesFor("%JIKAN_TIME", emptyMap()))
    }
}
