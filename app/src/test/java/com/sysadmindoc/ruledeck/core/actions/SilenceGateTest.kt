package com.sysadmindoc.ruledeck.core.actions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/** The gate that ends a voice memo on silence ([SilenceGate]) — fed loudness, frame by frame. */
class SilenceGateTest {
    private val quiet = 60.0
    private val voice = 1500.0

    /**
     * Feed [ms] of one loudness; the time (ms from the start) at which the gate closed, or null.
     * [pitched] says whether the frames sound like a voice: a steady engine does not, so it is fed unpitched.
     */
    private fun SilenceGate.run(ms: Long, loudness: Double, from: Long = 0, pitched: Boolean = true): Long? {
        var t = from
        while (t < from + ms) {
            t += SilenceGate.FRAME_MS
            if (feedLoudness(loudness, pitched)) return t
        }
        return null
    }

    @Test
    fun `speech then silence ends after the silence`() {
        val gate = SilenceGate(16_000, silenceMs = 4_000, seamMs = 2_000)
        assertEquals(null, gate.run(3_000, voice))
        val ended = gate.run(10_000, quiet, from = 3_000)
        assertTrue(gate.heardSpeech)
        assertTrue("ended at $ended", ended != null && ended in 6_900L..7_300L)
    }

    @Test
    fun `nothing said waits for the first word before it ends`() {
        val gate = SilenceGate(16_000, silenceMs = 4_000, seamMs = 2_000)
        val ended = gate.run(30_000, quiet)
        assertFalse(gate.heardSpeech)
        // The seam, the silence and the wait for a first word.
        assertTrue("ended at $ended", ended != null && ended in 11_900L..12_200L)
    }

    @Test
    fun `a steady unpitched engine is never speech, and the memo still ends`() {
        val gate = SilenceGate(16_000, silenceMs = 4_000, seamMs = 2_000)
        val ended = gate.run(30_000, 800.0, pitched = false)
        assertFalse(gate.heardSpeech)
        // No voice at all: the seam, the silence and the wait for a first word, as in the test above.
        assertTrue("ended at $ended", ended != null && ended in 11_900L..12_200L)
    }

    @Test
    fun `a voice over a steady engine holds the memo open`() {
        val gate = SilenceGate(16_000, silenceMs = 4_000, seamMs = 2_000)
        assertEquals(null, gate.run(4_000, 800.0, pitched = false))
        assertEquals(null, gate.run(3_000, 4_000.0, from = 4_000))
        val ended = gate.run(30_000, 800.0, from = 7_000, pitched = false)
        // Four seconds after the voice — give or take the frames the floor needs to follow it.
        assertTrue("ended at $ended", ended != null && ended in 10_500L..12_000L)
    }

    @Test
    fun `a click is not a word`() {
        val gate = SilenceGate(16_000, silenceMs = 4_000, seamMs = 2_000)
        gate.run(1_000, quiet)
        gate.run(60, voice, from = 1_000) // two frames
        gate.run(1_000, quiet, from = 1_060)
        assertFalse(gate.heardSpeech)
    }

    @Test
    fun `zero switches the gate off`() {
        val gate = SilenceGate(16_000, silenceMs = 0, seamMs = 2_000)
        assertEquals(null, gate.run(60_000, quiet))
    }

    // ---- real samples: a car at speed, and a voice in it -----------------------------------

    /**
     * A car at speed, sample by sample: a heavy rumble below 200 Hz, and wind and tyre hiss whose
     * loudness swells and falls fourfold within seconds — the noise that a loudness-only gate takes
     * for speech. The voice is about as loud as the hiss at its worst, and far below the rumble.
     */
    private class Cabin(seed: Long) {
        private val random = java.util.Random(seed)
        private var n = 0L
        private var hiss = 0.0
        fun next(voice: Boolean): Short {
            val t = n++ / 16_000.0
            val rumble = 6_000 * sin(2 * PI * 47 * t) + 4_000 * sin(2 * PI * 94 * t + 1) + 2_500 * sin(2 * PI * 141 * t + 2)
            val swell = 1.0 + 1.5 * (1 + sin(2 * PI * 0.4 * t)) // 1x .. 4x
            hiss = 0.5 * hiss + random.nextGaussian() * 250 * swell
            var v = rumble + hiss
            if (voice) {
                // A voice at 120 Hz with its harmonics up to 3 kHz, in syllables (4 a second).
                val syllable = if (sin(2 * PI * 4 * t) > -0.3) 1.0 else 0.05
                var sum = 0.0
                for (h in 1..24) sum += sin(2 * PI * 120 * h * t) / (1 + abs(h - 5) / 3.0)
                v += 900 * syllable * sum
            }
            return v.coerceIn(-32_000.0, 32_000.0).toInt().toShort()
        }
    }

    /** Feed [ms] of the cabin; the time at which the gate closed, or null. */
    private fun SilenceGate.drive(cabin: Cabin, ms: Long, voice: Boolean, from: Long = 0): Long? {
        var t = from
        val frame = ByteArray(SilenceGate.FRAME_SAMPLES * 2)
        while (t < from + ms) {
            for (i in 0 until SilenceGate.FRAME_SAMPLES) {
                val v = cabin.next(voice).toInt()
                frame[2 * i] = v.toByte()
                frame[2 * i + 1] = (v shr 8).toByte()
            }
            t += SilenceGate.FRAME_MS
            if (feed(frame)) return t
        }
        return null
    }

    @Test
    fun `the noise of a drive is not a voice, and the memo ends`() {
        val gate = SilenceGate(16_000, silenceMs = 4_000, seamMs = 2_000)
        val ended = gate.drive(Cabin(1), 60_000, voice = false)
        assertFalse("noise was taken for a voice", gate.heardSpeech)
        assertTrue("ended at $ended", ended != null && ended in 11_900L..12_200L)
    }

    @Test
    fun `a voice in the car holds the memo open as long as it speaks`() {
        val gate = SilenceGate(16_000, silenceMs = 4_000, seamMs = 2_000)
        assertEquals(null, gate.drive(Cabin(2), 40_000, voice = true))
        assertTrue(gate.heardSpeech)
    }

    @Test
    fun `in the car the memo ends four seconds after the last word`() {
        val gate = SilenceGate(16_000, silenceMs = 4_000, seamMs = 2_000)
        val cabin = Cabin(3)
        assertEquals(null, gate.drive(cabin, 3_000, voice = false))
        assertEquals(null, gate.drive(cabin, 6_000, voice = true, from = 3_000))
        val ended = gate.drive(cabin, 30_000, voice = false, from = 9_000)
        assertTrue(gate.heardSpeech)
        assertTrue("ended at $ended", ended != null && ended in 12_300L..13_400L) // the last syllable may end a little before the voice does
    }

    @Test
    fun `a word spoken at once counts from the first frames`() {
        // The recorder drops the microphone's start thump itself, so the gate ignores nothing.
        val gate = SilenceGate(16_000, silenceMs = 4_000, seamMs = 2_000)
        repeat(SilenceGate.SPEECH_FRAMES) { gate.feedLoudness(1_500.0, pitched = true) }
        org.junit.Assert.assertTrue(gate.heardSpeech)
    }
}
