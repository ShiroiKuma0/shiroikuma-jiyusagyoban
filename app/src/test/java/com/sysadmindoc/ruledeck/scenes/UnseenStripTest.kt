package com.sysadmindoc.ruledeck.scenes

import com.sysadmindoc.ruledeck.core.model.Scene
import com.sysadmindoc.ruledeck.core.model.SceneElement
import com.sysadmindoc.ruledeck.core.model.SceneElementType
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UnseenStripTest {
    private fun button(vararg config: Pair<String, String>) =
        SceneElement(type = SceneElementType.BUTTON, xDp = 0, yDp = 0, widthDp = 0, heightDp = 0, config = mapOf(*config))

    /** A strip as 画面操作 ships it: a clear panel with one button, coloured by `%Stripvis`. */
    private fun strip(vararg elements: SceneElement = arrayOf(button("label" to "", "bgColor" to "%Stripvis"))) =
        Scene(name = "右上", widthDp = 12, heightDp = 300, elements = elements.toList(), bgColor = "#00000000", borderWidth = 0)

    private fun vars(stripvis: String): (String) -> String = { it.replace("%Stripvis", stripvis) }

    @Test
    fun aColourIsClearOnlyWithTheOpacityZero() {
        assertTrue(UnseenStrip.isClear("#00000000"))
        assertTrue(UnseenStrip.isClear("00FFFF00"))
        assertTrue(UnseenStrip.isClear(" #00ffFF00 "))
        assertFalse(UnseenStrip.isClear("#55FFFF00"))
        assertFalse(UnseenStrip.isClear("#000000"))
        assertFalse(UnseenStrip.isClear(""))
        assertFalse(UnseenStrip.isClear(null))
        assertFalse(UnseenStrip.isClear("%Stripvis"))
    }

    @Test
    fun aStripWithAClearButtonPaintsNothing() {
        assertTrue(UnseenStrip.paintsNothing(strip(), vars("#00000000")))
        assertTrue(UnseenStrip.paintsNothing(strip(*emptyArray()), vars("#00000000")))
    }

    @Test
    fun theDebugColourMakesItPaint() {
        assertFalse(UnseenStrip.paintsNothing(strip(), vars("#55FFFF00")))
    }

    @Test
    fun aVariableThatIsNotSetCountsAsPainting() {
        assertFalse(UnseenStrip.paintsNothing(strip(), { it }))
    }

    @Test
    fun whatAButtonDoesOnASwipeIsNotPainted() {
        val bound = button(
            "label" to "", "bgColor" to "%Stripvis", "swipeUp" to "下中Home", "swipeLeft" to "次app",
            "longSwipeUp" to "下中Recents", "swipeUpRight" to "下中Float", "longSwipeDp" to "%Longswipe_Dp",
        )
        assertTrue(UnseenStrip.paintsNothing(strip(bound), vars("#00000000")))
        assertFalse(UnseenStrip.paintsNothing(strip(bound), vars("#55FFFF00")))
    }

    @Test
    fun aLabelAnIconAFrameOrAnotherKindOfElementPaints() {
        assertFalse(UnseenStrip.paintsNothing(strip(button("label" to "戻る", "bgColor" to "#00000000")), { it }))
        assertFalse(UnseenStrip.paintsNothing(strip(button("label" to "", "icon" to "back", "bgColor" to "#00000000")), { it }))
        assertFalse(UnseenStrip.paintsNothing(strip(button("label" to "", "borderWidth" to "2", "bgColor" to "#00000000")), { it }))
        val text = SceneElement(type = SceneElementType.TEXT, xDp = 0, yDp = 0, widthDp = 0, heightDp = 0)
        assertFalse(UnseenStrip.paintsNothing(strip(text), { it }))
    }

    @Test
    fun aButtonWithoutALabelOrAGroundOfItsOwnShowsTheThemes() {
        assertFalse(UnseenStrip.paintsNothing(strip(button("bgColor" to "#00000000")), { it }))
        assertFalse(UnseenStrip.paintsNothing(strip(button("label" to "")), { it }))
    }

    @Test
    fun aPanelOrBorderWithColourPaints() {
        assertFalse(UnseenStrip.paintsNothing(strip().copy(bgColor = null), vars("#00000000")))
        assertFalse(UnseenStrip.paintsNothing(strip().copy(bgColor = "#FF000000"), vars("#00000000")))
        assertFalse(UnseenStrip.paintsNothing(strip().copy(borderWidth = 1), vars("#00000000")))
        assertTrue(UnseenStrip.paintsNothing(strip().copy(borderWidth = 1, borderColor = "#00FFFF00"), vars("#00000000")))
    }
}
