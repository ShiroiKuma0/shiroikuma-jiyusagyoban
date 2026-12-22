package com.sysadmindoc.ruledeck.core.actions

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MemoEncoderTest {
    /** "fLaC", a last-block STREAMINFO header of 34 bytes, 16 kHz mono 16 bit, no samples, no MD5. */
    private fun head(): ByteArray {
        val b = ByteArray(MemoEncoder.STREAMINFO_END)
        "fLaC".forEachIndexed { i, c -> b[i] = c.code.toByte() }
        b[4] = 0x80.toByte(); b[7] = 34
        b[8] = 0x10; b[10] = 0x10 // block sizes 4096
        // 20 bits 16000 = 0x03E80, 3 bits channels-1 = 0, 5 bits depth-1 = 15, then 36 bits samples
        b[18] = 0x03; b[19] = 0xE8.toByte(); b[20] = 0x00; b[21] = 0xF0.toByte()
        return b
    }

    @Test fun `the number of samples is written and nothing else is touched`() {
        val b = head()
        val before = b.copyOf()
        assertTrue(MemoEncoder.patchFlacTotalSamples(b, 0x2_3456_789AL))
        assertEquals(0xF2.toByte(), b[21])
        assertArrayEquals(byteArrayOf(0x34, 0x56, 0x78, 0x9A.toByte()), b.copyOfRange(22, 26))
        for (i in b.indices) if (i !in 21..25) assertEquals("byte $i", before[i], b[i])
    }

    @Test fun `a stream that does not begin with STREAMINFO is left alone`() {
        val noMagic = head().also { it[0] = 'O'.code.toByte() }
        assertFalse(MemoEncoder.patchFlacTotalSamples(noMagic.copyOf(), 100))
        val otherBlock = head().also { it[4] = 0x84.toByte() }
        assertFalse(MemoEncoder.patchFlacTotalSamples(otherBlock, 100))
        assertFalse(MemoEncoder.patchFlacTotalSamples(ByteArray(10), 100))
    }

    @Test fun `the format a task names`() {
        assertEquals("flac", MemoEncoder.formatOf(" FLAC "))
        assertEquals("ogg", MemoEncoder.formatOf("ogg"))
        assertEquals("ogg", MemoEncoder.formatOf("opus"))
        assertEquals("wav", MemoEncoder.formatOf(""))
        assertEquals("wav", MemoEncoder.formatOf(null))
        assertEquals("wav", MemoEncoder.formatOf("mp3"))
    }
}
