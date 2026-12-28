package com.sysadmindoc.ruledeck.automation.sensor

import com.sysadmindoc.ruledeck.automation.sensor.OrientationDetector.Companion.UNKNOWN
import com.sysadmindoc.ruledeck.automation.sensor.OrientationDetector.Companion.degreesOf
import com.sysadmindoc.ruledeck.automation.sensor.OrientationDetector.Companion.nameOf
import com.sysadmindoc.ruledeck.automation.sensor.OrientationDetector.Companion.quadrantOf
import org.junit.Assert.assertEquals
import org.junit.Test

class OrientationDetectorTest {
    private val g = 9.81f

    @Test fun `the four ways of holding the device give the angles of the platform's listener`() {
        assertEquals(0, degreesOf(0f, g, 0f))
        assertEquals(270, degreesOf(g, 0f, 0f))
        assertEquals(180, degreesOf(0f, -g, 0f))
        assertEquals(90, degreesOf(-g, 0f, 0f))
    }

    @Test fun `lying flat tells nothing`() {
        assertEquals(UNKNOWN, degreesOf(0f, 0f, g))
        assertEquals(UNKNOWN, degreesOf(0.5f, 0.5f, -g))
        // Tilted enough to tell: more than half as much weight across the screen as on its axis.
        assertEquals(0, degreesOf(0f, 5f, 8f))
    }

    @Test fun `an angle belongs to the quadrant it is nearest to`() {
        assertEquals(0, quadrantOf(0))
        assertEquals(0, quadrantOf(44))
        assertEquals(1, quadrantOf(45))
        assertEquals(1, quadrantOf(134))
        assertEquals(2, quadrantOf(180))
        assertEquals(3, quadrantOf(270))
        assertEquals(0, quadrantOf(315))
        assertEquals(0, quadrantOf(359))
    }

    @Test fun `the quadrant is named by how the screen is built`() {
        assertEquals(listOf("portrait", "landscape", "reverse-portrait", "reverse-landscape"), (0..3).map { nameOf(it, false) })
        assertEquals(listOf("landscape", "portrait", "reverse-landscape", "reverse-portrait"), (0..3).map { nameOf(it, true) })
    }
}
