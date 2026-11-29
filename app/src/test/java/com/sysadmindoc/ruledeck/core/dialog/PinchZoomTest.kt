package com.sysadmindoc.ruledeck.core.dialog

import com.opentasker.core.dialog.PINCH_MAX
import com.opentasker.core.dialog.PINCH_MIN
import com.opentasker.core.dialog.pinchZoom
import org.junit.Assert.assertEquals
import org.junit.Test

class PinchZoomTest {
    @Test
    fun `a pinch scales the text and stops at both ends`() {
        assertEquals(1.5f, pinchZoom(1f, 1.5f), 0.0001f)
        assertEquals(0.8f, pinchZoom(1f, 0.8f), 0.0001f)
        // Many small steps add up, as a real gesture delivers them.
        var zoom = 1f
        repeat(200) { zoom = pinchZoom(zoom, 1.05f) }
        assertEquals(PINCH_MAX, zoom, 0.0001f)
        repeat(400) { zoom = pinchZoom(zoom, 0.95f) }
        assertEquals(PINCH_MIN, zoom, 0.0001f)
    }
}
