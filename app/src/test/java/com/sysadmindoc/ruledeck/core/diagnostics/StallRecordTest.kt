package com.sysadmindoc.ruledeck.core.diagnostics

import com.sysadmindoc.ruledeck.core.diagnostics.StallRecord.Look
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StallRecordTest {
    @Test fun saysWhetherItWorkedWaitedOrSlept() {
        val record = StallRecord(Look(1_000, 500, 40))
        record.add(Look(1_250, 700, 50, core = 1, mhz = 1330, stack = listOf("a.b(C:1)", "d.e(F:2)")))
        record.add(Look(1_500, 900, 60, core = 1, mhz = 1550, stack = listOf("a.b(C:1)", "d.e(F:2)")))
        record.add(Look(1_750, 950, 70, core = 6, mhz = 2180, stack = listOf("x.y(Z:3)")))
        val text = record.summary(Look(3_000, 1_500, 240, heat = 1), listOf(SceneLoad.Load("時計", 41, 900), SceneLoad.Load("線", 0, 0)))
        assertTrue(text, "seen for 2000 ms: worked 1000 ms, waited for a core 200 ms, slept 800 ms" in text)
        assertTrue(text, "cores: 1 (2×), 6 (1×)" in text)
        assertTrue(text, "speed: 1330–2180 MHz" in text)
        assertTrue(text, "scene 時計: laid out 41×, 900 ms" in text)
        assertFalse(text, "scene 線" in text)
        assertTrue(text, text.indexOf("2 of 3 looks:") in 0 until text.indexOf("1 of 3 looks:"))
    }

    @Test fun whatThePhoneHidesIsLeftOut() {
        assertEquals("  seen for 100 ms", StallRecord(Look(0, null, null)).summary(Look(100, null, null), emptyList()))
    }

    @Test fun readsTheKernelsNumbers() {
        assertEquals(213865L to 34549L, StallRecord.schedstat("213865932639 34549720470 486361\n"))
        assertNull(StallRecord.schedstat(""))
        val fields = (3..52).joinToString(" ") { if (it == 39) "6" else if (it == 3) "S" else "0" }
        assertEquals(6, StallRecord.lastCore("1213 (ma.jiyusa (x) ban) $fields"))
    }
}
