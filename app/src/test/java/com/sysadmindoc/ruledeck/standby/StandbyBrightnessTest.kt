package com.sysadmindoc.ruledeck.standby

import org.junit.Assert.assertEquals
import org.junit.Test

class StandbyBrightnessTest {

    /** The borders of [StandbyConfig]'s default: five steps. */
    private val borders = listOf(10f, 50f, 300f, 2000f)

    private fun steps(): StandbyBrightness = StandbyBrightness(borders)

    @Test
    fun thereIsNoStepBeforeTheFirstReading() {
        assertEquals(-1, steps().current)
    }

    @Test
    fun theFirstReadingPicksItsStepDirectly() {
        assertEquals(0, steps().step(0f))
        assertEquals(0, steps().step(10f))
        assertEquals(1, steps().step(10.5f))
        assertEquals(1, steps().step(50f))
        assertEquals(2, steps().step(51f))
        assertEquals(2, steps().step(300f))
        assertEquals(3, steps().step(301f))
        assertEquals(3, steps().step(2000f))
        assertEquals(4, steps().step(2001f))
        assertEquals(4, steps().step(100_000f))
    }

    @Test
    fun theStepReturnedIsTheCurrentOne() {
        val b = steps()
        b.step(120f)
        assertEquals(2, b.current)
        b.step(5000f)
        assertEquals(4, b.current)
    }

    @Test
    fun goingUpNeedsTheBorderAndTheMarginOnTop() {
        val b = steps()
        assertEquals(1, b.step(40f))
        // The border is 50; with 15 % on top it is 57.5.
        assertEquals(1, b.step(51f))
        assertEquals(1, b.step(57f))
        assertEquals(2, b.step(58f))
    }

    @Test
    fun goingDownNeedsTheBorderLessTheMargin() {
        val b = steps()
        assertEquals(2, b.step(60f))
        // The border is 50; less 15 % it is 42.5.
        assertEquals(2, b.step(49f))
        assertEquals(2, b.step(43f))
        assertEquals(1, b.step(42f))
    }

    @Test
    fun aReadingThatHoversAroundABorderDoesNotFlap() {
        val low = steps()
        assertEquals(1, low.step(48f))
        for (lux in listOf(52f, 49f, 55f, 47f, 51f, 50f, 56f, 44f, 53f)) {
            assertEquals("at $lux lx", 1, low.step(lux))
        }

        // The same readings, met from above, hold the upper step just the same.
        val high = steps()
        assertEquals(2, high.step(52f))
        for (lux in listOf(48f, 49f, 55f, 47f, 51f, 50f, 56f, 44f, 53f)) {
            assertEquals("at $lux lx", 2, high.step(lux))
        }
    }

    @Test
    fun oneReadingMayJumpSeveralSteps() {
        val up = steps()
        assertEquals(0, up.step(2f))
        assertEquals(4, up.step(5000f))

        val down = steps()
        assertEquals(4, down.step(5000f))
        assertEquals(0, down.step(2f))

        val part = steps()
        assertEquals(1, part.step(20f))
        assertEquals(3, part.step(1000f))
        assertEquals(1, part.step(30f))
    }

    @Test
    fun aJumpStopsAtTheBorderItDoesNotClearByTheMargin() {
        // 320 is past 10 and 50 by far, but not past 300 · 1.15 = 345.
        val up = steps()
        assertEquals(0, up.step(2f))
        assertEquals(2, up.step(320f))

        // 45 is under 2000 and 300 by far, but not under 50 · 0.85 = 42.5.
        val down = steps()
        assertEquals(4, down.step(5000f))
        assertEquals(2, down.step(45f))
    }

    @Test
    fun theEndsHold() {
        val b = steps()
        assertEquals(0, b.step(0f))
        assertEquals(0, b.step(0f))
        assertEquals(0, b.step(-5f))
        assertEquals(4, b.step(1_000_000f))
        assertEquals(4, b.step(2400f))
    }

    @Test
    fun aWiderMarginHoldsLonger() {
        val b = StandbyBrightness(borders, hysteresis = 0.5f)
        assertEquals(1, b.step(40f))
        assertEquals(1, b.step(74f))
        assertEquals(2, b.step(76f))
        assertEquals(2, b.step(26f))
        assertEquals(1, b.step(24f))
    }

    @Test
    fun withNoMarginEveryCrossingCounts() {
        val b = StandbyBrightness(borders, hysteresis = 0f)
        assertEquals(1, b.step(49f))
        assertEquals(2, b.step(51f))
        assertEquals(1, b.step(49f))
    }

    @Test
    fun bordersGivenOutOfOrderAreSorted() {
        val b = StandbyBrightness(listOf(2000f, 10f, 300f, 50f))
        assertEquals(2, b.step(100f))
        assertEquals(4, b.step(9000f))
    }

    @Test
    fun otherNumbersOfBorders() {
        val two = StandbyBrightness(listOf(100f))
        assertEquals(0, two.step(50f))
        assertEquals(1, two.step(200f))
        assertEquals(0, two.step(50f))

        val one = StandbyBrightness(emptyList())
        assertEquals(0, one.step(50f))
        assertEquals(0, one.step(50_000f))
    }

    @Test
    fun aReadingThatIsNoNumberChangesNothing() {
        val b = steps()
        assertEquals(3, b.step(1000f))
        assertEquals(3, b.step(Float.NaN))
        assertEquals(0, steps().step(Float.NaN))
    }
}
