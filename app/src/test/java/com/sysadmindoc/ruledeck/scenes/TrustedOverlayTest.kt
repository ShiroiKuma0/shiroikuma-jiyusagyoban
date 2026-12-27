package com.sysadmindoc.ruledeck.scenes

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Which scenes stay on screen over an app that hides other apps' overlays. */
class TrustedOverlayTest {
    private fun wanted(
        modal: Boolean = false, passThrough: Boolean = false, width: Float = 0f, height: Float = 0f,
        absolute: Boolean = false, outside: Boolean = false,
    ) = TrustedOverlay.wanted(modal, passThrough, width, height, absolute, outside)

    @Test fun edgeStripsOnEverySide() {
        assertTrue(wanted(width = 0.3333f))
        assertTrue(wanted(height = 0.3333f))
    }

    @Test fun pillsAndPanels() {
        assertTrue(wanted(absolute = true, outside = true))
        assertTrue(wanted(outside = true))
    }

    @Test fun framesThatLetTapsThrough() = assertTrue(wanted(passThrough = true))

    @Test fun dialogsAndPlainCardsStayAsTheyWere() {
        assertFalse(wanted(modal = true, outside = true))
        assertFalse(wanted())
    }
}
