package com.sysadmindoc.ruledeck.standby

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StandbyShiftTest {

    @Test
    fun `the wave runs from 0 to 1 and back within one period`() {
        assertEquals(0f, StandbyShift.wave(0, 10), 1e-6f)
        assertEquals(1f, StandbyShift.wave(5, 10), 1e-6f)
        assertEquals(0.4f, StandbyShift.wave(8, 10), 1e-6f)
        assertEquals(0f, StandbyShift.wave(10, 10), 1e-6f)
        assertEquals(StandbyShift.wave(3, 10), StandbyShift.wave(-7, 10), 1e-6f)
    }

    @Test
    fun `off stands still in the middle`() {
        val place = StandbyShift.place(StandbyConfig.SHIFT_OFF, 12345, 99)
        assertEquals(listOf(StandbyShift.DATE, StandbyShift.TIME, StandbyShift.BATTERY), place.order)
        assertEquals(0.5f, place.cross[0], 1e-6f)
        assertEquals(1f, place.scale, 1e-6f)
    }

    @Test
    fun `the block keeps its order and its inner gaps while it travels`() {
        for (move in 0L..200L) {
            val place = StandbyShift.place(StandbyConfig.SHIFT_BLOCK, move, move / 60)
            assertEquals(listOf(StandbyShift.DATE, StandbyShift.TIME, StandbyShift.BATTERY), place.order)
            assertTrue(place.together)
            assertEquals(0.25f, place.slack[1], 1e-6f)
            assertEquals(0.25f, place.slack[2], 1e-6f)
            assertEquals(1f, place.slack.sum(), 1e-5f)
            assertTrue(place.cross[0] in 0f..1f)
            assertTrue(place.scale in 0.9f..1f)
        }
    }

    @Test
    fun `the block reaches both ends of its way within an hour`() {
        val along = (0L until 61L).map { StandbyShift.place(StandbyConfig.SHIFT_BLOCK, it, 0).slack[0] }
        assertEquals(0f, along.min(), 1e-6f)
        assertTrue(along.max() > 0.48f)
        // A small step each time: never more than a thirtieth of the way at once.
        assertTrue(along.zipWithNext { a, b -> kotlin.math.abs(a - b) }.max() < 0.5f / 30f + 1e-4f)
    }

    @Test
    fun `groups change their order with the hour and only among the accepted three`() {
        val orders = (0L until 6L).map { StandbyShift.place(StandbyConfig.SHIFT_GROUPS, 0, it).order }
        assertEquals(3, orders.toSet().size)
        assertEquals(orders[0], orders[3])
        val place = StandbyShift.place(StandbyConfig.SHIFT_GROUPS, 77, 5)
        assertTrue(!place.together)
        assertTrue(place.slack.all { it >= 0.15f })
        assertTrue(place.cross.all { it in 0f..1f })
    }

    // ---- every part on its own ---------------------------------------------------------------------

    /** The five parts as they measure on the folded cover (1008 × 2232 px) at full size. */
    private val folded = listOf(
        StandbyShift.Part(StandbyShift.TIME, 1008f, 760f, 0.30f),
        StandbyShift.Part(StandbyShift.DATE, 1008f, 520f, 0.25f),
        StandbyShift.Part(StandbyShift.BATTERY, 428f, 110f, 0.25f),
        StandbyShift.Part(StandbyShift.LEVEL, 757f, 188f, 0f),
        StandbyShift.Part(StandbyShift.NOTICE, 781f, 250f, 0.25f),
    )

    private fun size(parts: List<StandbyShift.Part>, spot: StandbyShift.Spot): Pair<Float, Float> {
        val part = parts.first { it.id == spot.id }
        return part.width * spot.scale to part.height * spot.scale
    }

    @Test
    fun `one column folded, two on both unfolded screens`() {
        assertEquals(1, StandbyShift.columns(1008f, 2232f))
        assertEquals(2, StandbyShift.columns(2048f, 2232f))
        assertEquals(2, StandbyShift.columns(3184f, 2232f))
    }

    @Test
    fun `the same move gives the same picture`() {
        val a = StandbyShift.scatter(29_000_000L, 1008f, 2232f, folded, 40f)
        val b = StandbyShift.scatter(29_000_000L, 1008f, 2232f, folded, 40f)
        assertEquals(a.map { listOf(it.id.toFloat(), it.x, it.y, it.scale) }, b.map { listOf(it.id.toFloat(), it.x, it.y, it.scale) })
    }

    @Test
    fun `every part stays on the screen and clear of its neighbours, on all three screens`() {
        for ((w, h) in listOf(1008f to 2232f, 2048f to 2232f, 3184f to 2232f)) {
            val columnWidth = w / StandbyShift.columns(w, h)
            for (move in 0L until 1500L) {
                val spots = StandbyShift.scatter(move, w, h, folded, 40f)
                assertEquals(folded.size, spots.size)
                for (spot in spots) {
                    val (pw, ph) = size(folded, spot)
                    assertTrue("left $move", spot.x >= -0.01f)
                    assertTrue("right $move", spot.x + pw <= w + 0.5f)
                    assertTrue("top $move", spot.y >= -0.01f)
                    assertTrue("bottom $move", spot.y + ph <= h + 0.5f)
                    // Within its own column.
                    val column = Math.floor((spot.x + pw / 2f) / columnWidth.toDouble()).toInt()
                    assertTrue("column $move", spot.x >= column * columnWidth - 0.5f && spot.x + pw <= (column + 1) * columnWidth + 0.5f)
                }
                for (column in spots.groupBy { Math.floor((it.x + size(folded, it).first / 2f) / columnWidth.toDouble()).toInt() }.values) {
                    val down = column.sortedBy { it.y }
                    down.zipWithNext { upper, lower ->
                        assertTrue("gap $move", lower.y >= upper.y + size(folded, upper).second + 39.5f)
                    }
                }
            }
        }
    }

    @Test
    fun `a column too full makes its parts smaller instead of leaving the screen`() {
        val tall = folded.map { StandbyShift.Part(it.id, it.width, it.height * 2f, it.breathe) }
        for (move in 0L until 200L) {
            for (spot in StandbyShift.scatter(move, 1008f, 2232f, tall, 40f)) {
                assertTrue(spot.y + size(tall, spot).second <= 2232.5f)
                assertTrue(spot.scale >= 0.2f)
            }
        }
    }

    @Test
    fun `over a day the parts cover the whole folded screen, and no area far more than the rest`() {
        val cell = 48
        val columns = 1008 / cell
        val rows = 2232 / cell
        val minutes = FloatArray(columns * rows)
        val orders = HashSet<List<Int>>()
        for (move in 0L until 1440L) {
            val spots = StandbyShift.scatter(move, 1008f, 2232f, folded, 40f)
            orders += spots.sortedBy { it.y }.map { it.id }
            for (spot in spots) {
                val (pw, ph) = size(folded, spot)
                for (row in 0 until rows) for (column in 0 until columns) {
                    val x = column * cell + cell / 2f
                    val y = row * cell + cell / 2f
                    if (x >= spot.x && x < spot.x + pw && y >= spot.y && y < spot.y + ph) minutes[row * columns + column] += 1f
                }
            }
        }
        val mean = minutes.average().toFloat()
        // Nothing is left out: every area is covered at some time, the four corners least, and
        // away from the outermost ring no area gets less than a third of the mean …
        assertTrue("least ${minutes.min()} of mean $mean", minutes.min() > mean * 0.05f)
        val inner = (1 until rows - 1).flatMap { row -> (1 until columns - 1).map { minutes[row * columns + it] } }
        assertTrue("least inside ${inner.min()} of mean $mean", inner.min() > mean * 0.33f)
        // … and nothing stands out: with the block of 1.6.0+006 the most-covered area had 1.9 times
        // the mean of its boxes and half of the screen none at all.
        assertTrue("most ${minutes.max()} of mean $mean", minutes.max() < mean * 1.45f)
        // The order from top to bottom really changes.
        assertTrue("orders ${orders.size}", orders.size > 60)
    }

    @Test
    fun `only the rounded corners are kept clear`() {
        // In the middle of an edge nothing moves.
        assertEquals(0f, StandbyShift.clearOfCorners(0f, 800f, 300f, 200f, 1008f, 2232f, 100f), 1e-4f)
        assertEquals(708f, StandbyShift.clearOfCorners(708f, 800f, 300f, 200f, 1008f, 2232f, 100f), 1e-4f)
        // At the very top the box steps in by the whole radius, lower down by less, below the arc not at all.
        assertEquals(100f, StandbyShift.clearOfCorners(0f, 0f, 300f, 200f, 1008f, 2232f, 100f), 1e-3f)
        val part = StandbyShift.clearOfCorners(0f, 50f, 300f, 200f, 1008f, 2232f, 100f)
        assertTrue(part > 5f && part < 100f)
        assertEquals(0f, StandbyShift.clearOfCorners(0f, 100f, 300f, 200f, 1008f, 2232f, 100f), 1e-4f)
        // The same on the right and at the bottom.
        assertEquals(608f, StandbyShift.clearOfCorners(708f, 2032f, 300f, 200f, 1008f, 2232f, 100f), 1e-3f)
        // A box as wide as the screen cannot step in: it stays.
        assertEquals(0f, StandbyShift.clearOfCorners(0f, 0f, 1008f, 200f, 1008f, 2232f, 100f), 1e-4f)
    }
}
