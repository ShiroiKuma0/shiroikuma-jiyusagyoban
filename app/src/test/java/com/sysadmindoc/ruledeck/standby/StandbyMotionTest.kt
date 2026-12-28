package com.sysadmindoc.ruledeck.standby

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sin
import kotlin.random.Random

class StandbyMotionTest {
    private val g = 9.81f

    /** The rate in use, and the one the means were first written for. */
    private val RATES = listOf(StandbyMotion.PERIOD_US, 5_000)

    /** Feeds [seconds] of readings every [us] microseconds; returns how often each thing was reported. */
    private fun run(m: StandbyMotion, us: Int, seconds: Float, from: Float = 0f, threshold: Float = 0.5f, at: (Float) -> FloatArray): IntArray {
        val seen = IntArray(2)
        var t = from
        while (t < from + seconds) {
            val v = at(t)
            val what = m.feed((t * 1e9).toLong(), v[0], v[1], v[2], threshold, settled = true)
            if (what and StandbyMotion.MOVED != 0) seen[0]++
            if (what and StandbyMotion.TURNED != 0) seen[1]++
            t += us / 1e6f
        }
        return seen
    }

    @Test fun `a phone at rest reports nothing at either rate`() {
        for (us in RATES) {
            val noise = Random(7)
            val seen = run(StandbyMotion(), us, 20f) { floatArrayOf(noise.nextFloat() * 0.06f - 0.03f, noise.nextFloat() * 0.06f - 0.03f, g + noise.nextFloat() * 0.06f - 0.03f) }
            assertEquals("every $us µs", listOf(0, 0), seen.toList())
        }
    }

    @Test fun `picking the phone up is a movement at either rate`() {
        for (us in RATES) {
            val m = StandbyMotion()
            run(m, us, 3f) { floatArrayOf(0f, 0f, g) }
            // Lifted and tilted over half a second.
            val seen = run(m, us, 0.5f, from = 3f) { t -> floatArrayOf(3f * sin((t - 3f) * 6f), 1.5f * (t - 3f), g + 2f * sin((t - 3f) * 12f)) }
            assertTrue("every $us µs", seen[0] >= 1)
        }
    }

    @Test fun `a movement is reported at most twice a second`() {
        val seen = run(StandbyMotion(), StandbyMotion.PERIOD_US, 3f) { t -> floatArrayOf(4f * sin(t * 7f), 0f, g) }
        assertTrue(seen[0].toString(), seen[0] in 3..6)
    }

    @Test fun `a slow tilt is no movement`() {
        for (us in RATES) {
            // Three degrees in three seconds.
            val seen = run(StandbyMotion(), us, 3f) { t -> floatArrayOf(g * 0.052f * t / 3f, 0f, g) }
            assertEquals("every $us µs", 0, seen[0])
        }
    }

    @Test fun `turned face down and back at either rate`() {
        for (us in RATES) {
            val m = StandbyMotion()
            run(m, us, 2f) { floatArrayOf(0f, 0f, g) }
            assertFalse(m.faceDown)
            val over = run(m, us, 2f, from = 2f, threshold = 100f) { floatArrayOf(0f, 0f, -g) }
            assertTrue("every $us µs", m.faceDown)
            assertEquals(1, over[1])
            val back = run(m, us, 2f, from = 4f, threshold = 100f) { floatArrayOf(0f, 0f, g) }
            assertFalse(m.faceDown)
            assertEquals(1, back[1])
        }
    }

    @Test fun `nothing is reported before the phone has settled`() {
        val m = StandbyMotion()
        var t = 0L
        repeat(200) {
            assertEquals(0, m.feed(t, if (it % 2 == 0) 5f else -5f, 0f, -g, 0.5f, settled = false))
            t += 5_000_000L
        }
    }

    @Test fun `a gap between readings does not count as a movement`() {
        val m = StandbyMotion()
        run(m, StandbyMotion.PERIOD_US, 2f) { floatArrayOf(0f, 0f, g) }
        // The sensor is asked anew: the next reading comes ten seconds later, and from the other rate.
        val seen = run(m, 5_000, 1f, from = 12f) { floatArrayOf(0f, 0f, g) }
        assertEquals(listOf(0, 0), seen.toList())
    }
}
