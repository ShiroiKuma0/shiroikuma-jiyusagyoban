package com.sysadmindoc.ruledeck.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test

class FilterLayoutTest {

    @Test
    fun storedOrderFirstNewOnesAfterFixedStayInPlace() {
        val keys = listOf("All", "a", "b", "c", "new")
        val arranged = FilterLayout.arrange(keys, listOf("c", "gone", "a"), { it }, fixedFirst = { it == "All" })
        assertEquals(listOf("All", "c", "a", "b", "new"), arranged)
    }

    @Test
    fun sortGroupStaysLast() {
        val arranged = FilterLayout.arrange(listOf("state", "sort", "task"), listOf("sort", "task", "state"), { it },
            fixedLast = { it == FilterLayout.LAST_GROUP })
        assertEquals(listOf("task", "state", "sort"), arranged)
    }

    @Test
    fun moveAndRoundTripPerScreen() {
        assertEquals(listOf("b", "a", "c"), FilterLayout.moved(listOf("a", "b", "c"), "a", 1))
        assertEquals(listOf("a", "b", "c"), FilterLayout.moved(listOf("a", "b", "c"), "c", 99))
        val layout = FilterLayout.Screen(listOf("task", "state"), mapOf("state" to listOf("Failed", "Succeeded")), listOf("Failed"))
        val one = FilterLayout.write("", "run_log", layout)
        val two = FilterLayout.write(one, "tasks", FilterLayout.Screen(pins = listOf("x")))
        assertEquals(layout, FilterLayout.read(two, "run_log"))
        assertEquals(listOf("x"), FilterLayout.read(two, "tasks").pins)
        assertEquals(FilterLayout.Screen(), FilterLayout.read("not json", "run_log"))
    }
}
