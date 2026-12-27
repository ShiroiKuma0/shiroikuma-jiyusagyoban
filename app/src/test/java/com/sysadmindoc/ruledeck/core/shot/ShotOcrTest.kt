package com.sysadmindoc.ruledeck.core.shot

import com.sysadmindoc.ruledeck.core.ocr.OcrBlock
import com.sysadmindoc.ruledeck.core.ocr.OcrPoint
import org.junit.Assert.assertEquals
import org.junit.Test

class ShotOcrTest {
    private fun line(text: String, l: Float, t: Float, r: Float, b: Float, centres: List<Float>) = OcrBlock(
        text, 1f, 1f, listOf(OcrPoint(l, t), OcrPoint(r, t), OcrPoint(r, b), OcrPoint(l, b)), 0, 0, text.length, centres,
    )

    @Test fun aLineBecomesWordsWhereItsLettersStand() {
        val out = ArrayList<ShotWord>()
        val last = ShotOcr.append(
            out,
            listOf(
                line("ab cd", 0f, 0f, 99f, 39f, listOf(0.1f, 0.3f, 0.5f, 0.7f, 0.9f)),
                line("ef", 0f, 45f, 99f, 85f, listOf(0.25f, 0.75f)),
                line("gh", 0f, 160f, 99f, 200f, emptyList()),
            ),
            offset = 1000, firstBlock = 4,
        )
        assertEquals(listOf("ab", "cd", "ef", "gh"), out.map { it.text })
        assertEquals(listOf(5, 5, 5, 6), out.map { it.block })
        assertEquals(6, last)
        assertEquals(ShotRect(0, 1000, 38, 1040), out[0].rect)
        assertEquals(ShotRect(62, 1000, 100, 1040), out[1].rect)
    }

    @Test fun anUprightLineIsCutDownwards() {
        val out = ArrayList<ShotWord>()
        ShotOcr.append(out, listOf(line("春 夏", 0f, 0f, 39f, 199f, listOf(0.2f, 0.5f, 0.8f))), 0, 0)
        assertEquals(listOf("春", "夏"), out.map { it.text })
        assertEquals(0, out[0].rect.left)
        assertEquals(40, out[0].rect.right)
        assertEquals(true, out[0].rect.bottom < out[1].rect.top)
    }
}
