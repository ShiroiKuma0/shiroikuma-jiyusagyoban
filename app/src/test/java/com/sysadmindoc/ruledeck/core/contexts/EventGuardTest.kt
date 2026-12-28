package com.sysadmindoc.ruledeck.core.contexts

import com.sysadmindoc.ruledeck.core.engine.variables.InMemoryGlobalScope
import com.sysadmindoc.ruledeck.core.model.ContextSpec
import com.sysadmindoc.ruledeck.core.model.ContextType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EventGuardTest {
    private val project = 42L

    @Test fun `a condition without the setting has no guard`() {
        assertNull(EventGuard.of(mapOf("event" to "sec_tick", "interval" to "10")))
        assertNull(EventGuard.of(mapOf("event" to "sec_tick", "when" to "  ")))
        assertEquals("%Tsuchi_N > 0", EventGuard.of(mapOf("when" to " %Tsuchi_N > 0 ")))
    }

    @Test fun `the guard follows the project's stored variable`() {
        val scope = InMemoryGlobalScope()
        scope.set(project, "Tsuchi_N", "0")
        assertFalse(EventGuard.holds("%Tsuchi_N > 0", project, scope))
        scope.set(project, "Tsuchi_N", "3")
        assertTrue(EventGuard.holds("%Tsuchi_N > 0", project, scope))
    }

    @Test fun `another project's variable of the same name does not count`() {
        val scope = InMemoryGlobalScope()
        scope.set(7L, "Tsuchi_N", "3")
        scope.set(project, "Tsuchi_N", "0")
        assertFalse(EventGuard.holds("%Tsuchi_N > 0", project, scope))
    }

    @Test fun `a guard on a word, as the bundles write it`() {
        val scope = InMemoryGlobalScope()
        // 「回転 向き」 listens to the phone's direction only while a mode follows it.
        scope.set(project, "Kaiten_Watch", "0")
        assertFalse(EventGuard.holds("%Kaiten_Watch != 0", project, scope))
        scope.set(project, "Kaiten_Watch", "portrait")
        assertTrue(EventGuard.holds("%Kaiten_Watch != 0", project, scope))
        // 「通知履歴・常駐」 takes the ongoing notifications only while they are wanted.
        scope.set(project, "Rireki_SkipPermanent", "on")
        assertFalse(EventGuard.holds("%Rireki_SkipPermanent != on", project, scope))
        scope.set(project, "Rireki_SkipPermanent", "off")
        assertTrue(EventGuard.holds("%Rireki_SkipPermanent != on", project, scope))
    }

    @Test fun `a guard on “is not empty”, as 「店に滞在」 writes it`() {
        val scope = InMemoryGlobalScope()
        scope.set(project, "Emacs_ShopHere", "")
        assertFalse(EventGuard.holds("x%Emacs_ShopHere != x", project, scope))
        scope.set(project, "Emacs_ShopHere", "Lidl")
        assertTrue(EventGuard.holds("x%Emacs_ShopHere != x", project, scope))
    }
}

class NotificationFilterTest {
    private fun spec(vararg config: Pair<String, String>) =
        ContextSpec(type = ContextType.EVENT, config = mapOf("event" to "notification") + config)

    private fun arrival(pkg: String = "com.example.chat", ongoing: Boolean = false, summary: Boolean = false) =
        NotificationContextEvents.buildEvent(pkg, "title", "body", ongoing = ongoing, facts = NotificationFacts(summary = summary))

    @Test fun `without the new filters every notification passes, as before`() {
        assertTrue(ContextMatchEvaluator.matches(spec(), arrival(ongoing = true, summary = true)))
    }

    @Test fun `ongoing false leaves the ongoing ones out and ongoing true takes only them`() {
        assertFalse(ContextMatchEvaluator.matches(spec("ongoing" to "false"), arrival(ongoing = true)))
        assertTrue(ContextMatchEvaluator.matches(spec("ongoing" to "false"), arrival(ongoing = false)))
        assertTrue(ContextMatchEvaluator.matches(spec("ongoing" to "true"), arrival(ongoing = true)))
        assertFalse(ContextMatchEvaluator.matches(spec("ongoing" to "true"), arrival(ongoing = false)))
    }

    @Test fun `summary false leaves the group summaries out`() {
        assertFalse(ContextMatchEvaluator.matches(spec("summary" to "false"), arrival(summary = true)))
        assertTrue(ContextMatchEvaluator.matches(spec("summary" to "false"), arrival(summary = false)))
        assertTrue(ContextMatchEvaluator.matches(spec("summary" to "TRUE"), arrival(summary = true)))
    }

    @Test fun `a filter value that is neither true nor false is no filter`() {
        assertTrue(ContextMatchEvaluator.matches(spec("ongoing" to "maybe"), arrival(ongoing = true)))
    }

    @Test fun `the blocklist drops its apps and nothing else`() {
        val blocked = spec("packageNot" to "com.example.chat, Com.Other.App")
        assertFalse(ContextMatchEvaluator.matches(blocked, arrival("com.example.chat")))
        assertFalse(ContextMatchEvaluator.matches(blocked, arrival("com.other.app")))
        assertTrue(ContextMatchEvaluator.matches(blocked, arrival("com.third.app")))
    }
}
