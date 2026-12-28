package com.sysadmindoc.ruledeck.core.engine.variables

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class PatternCacheTest {
    @Test fun `a pattern is compiled once`() {
        var compiled = 0
        val cache = PatternCache<String, Regex> { compiled++; Regex(it) }
        val first = cache.get("a+b")
        assertSame(first, cache.get("a+b"))
        assertEquals(1, compiled)
    }

    @Test fun `a pattern that does not compile is not tried again`() {
        var tried = 0
        val cache = PatternCache<String, Regex> { tried++; runCatching { Regex(it) }.getOrNull() }
        assertNull(cache.get("(unclosed"))
        assertNull(cache.get("(unclosed"))
        assertEquals(1, tried)
    }

    @Test fun `only the newest are kept`() {
        val cache = PatternCache<String, Regex>(limit = 3) { Regex(it) }
        listOf("a", "b", "c", "d", "e").forEach { cache.get(it) }
        assertEquals(3, cache.size())
    }
}
