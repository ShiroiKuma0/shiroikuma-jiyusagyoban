package com.sysadmindoc.ruledeck.scenes

import com.sysadmindoc.ruledeck.core.model.Scene
import com.sysadmindoc.ruledeck.core.model.SceneElement
import com.sysadmindoc.ruledeck.core.model.SceneElementType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** 白い熊's unfolded Mate XT: 2048 × 2232 at 390 dpi, the right strips 29 px wide in three thirds. */
class EdgeGapTest {
    private val wide = 2048
    private val tall = 2232
    private val density = 390f / 160f
    private val kiji = "shiroikuma.kiji"
    private val other = "shiroikuma.raikidoban"

    /** The touch zone of the grip of 白い熊 記事: 28 dp wide, 92 dp long, flush with the right edge. */
    private val grip = Box(1980, 900, 2048, 1124)

    private fun book() = EdgeGapBook(pendingMs = 5_000)

    private fun EdgeGapBook.announce(owner: String, box: Box?, now: Long = 0, edge: String = "right") =
        announce(owner, edge, box, wide, tall, density, now)

    @Test
    fun aRectangleWithAHoleLeavesThePiecesAroundIt() {
        val strip = Box(2019, 744, 2048, 1488)
        assertEquals(listOf(Box(2019, 744, 2048, 900), Box(2019, 1124, 2048, 1488)), strip.minus(grip))
        assertEquals(listOf(strip), strip.minus(Box(0, 0, 100, 100)))
        assertEquals(emptyList<Box>(), strip.minus(Box(0, 0, 3000, 3000)))
        assertEquals(
            listOf(Box(0, 0, 10, 2), Box(0, 8, 10, 10), Box(0, 2, 4, 8), Box(6, 2, 10, 8)),
            Box(0, 0, 10, 10).minus(Box(4, 2, 6, 8)),
        )
    }

    @Test
    fun aGapCountsOnceItsAppIsInFront() {
        val book = book()
        book.front(kiji, 0)
        assertTrue(book.announce(kiji, grip))
        assertEquals(grip, book.effective("right"))
        assertNull(book.effective("left"))
    }

    @Test
    fun aGapAnnouncedBeforeTheAppIsNamedWaitsForIt() {
        val book = book()
        book.front(other, 0)
        book.announce(kiji, grip, now = 100)
        assertNull(book.effective("right"))
        assertTrue(book.front(kiji, 400))
        assertEquals(grip, book.effective("right"))
    }

    @Test
    fun aGapThatWaitedTooLongIsForgotten() {
        val book = book()
        book.front(other, 0)
        book.announce(kiji, grip, now = 100)
        book.front(kiji, 60_000)
        assertNull(book.effective("right"))
        assertTrue(book.isEmpty)
    }

    @Test
    fun anotherAppInFrontEndsTheGap() {
        val book = book()
        book.front(kiji, 0)
        book.announce(kiji, grip)
        assertTrue(book.front(other, 1_000))
        assertTrue(book.isEmpty)
        // Back in front, the app has to say it anew.
        book.front(kiji, 2_000)
        assertNull(book.effective("right"))
    }

    @Test
    fun noneTakesBackOnlyTheCallersOwnGap() {
        val book = book()
        book.front(kiji, 0)
        book.announce(kiji, grip)
        assertFalse(book.announce(other, null))
        assertEquals(grip, book.effective("right"))
        assertTrue(book.announce(kiji, null))
        assertNull(book.effective("right"))
    }

    @Test
    fun anAppBehindDoesNotTakeTheGapOfTheOneInFront() {
        val book = book()
        book.front(kiji, 0)
        book.announce(kiji, grip)
        assertFalse(book.announce(other, Box(1980, 100, 2048, 300)))
        assertEquals(grip, book.effective("right"))
    }

    @Test
    fun aRectangleThatIsNoGripIsRefused() {
        val book = book()
        book.front(kiji, 0)
        // Longer than 140 dp, wider than 40 dp, away from the edge, empty, an edge without side strips.
        assertFalse(book.announce(kiji, Box(1980, 0, 2048, 400)))
        assertFalse(book.announce(kiji, Box(1900, 900, 2048, 1124)))
        assertFalse(book.announce(kiji, Box(1980, 900, 2040, 1124)))
        assertFalse(book.announce(kiji, Box(2048, 900, 2048, 1124)))
        assertFalse(book.announce(kiji, grip, edge = "bottom"))
        assertTrue(book.isEmpty)
        // A wrong one after a good one takes the good one away: the grip is no longer where it was.
        book.announce(kiji, grip)
        assertTrue(book.announce(kiji, Box(1980, 0, 2048, 400)))
        assertNull(book.effective("right"))
    }

    @Test
    fun theLeftEdgeIsMeasuredFromTheLeft() {
        val book = book()
        book.front(kiji, 0)
        assertTrue(book.announce(kiji, Box(0, 900, 68, 1124), edge = "left"))
        assertFalse(book.announce(other, Box(40, 900, 108, 1124), edge = "left"))
        assertEquals(Box(0, 900, 68, 1124), book.effective("left"))
    }

    @Test
    fun aGapBelongsToTheScreenItWasMeasuredOn() {
        val book = book()
        book.front(kiji, 0)
        book.announce(kiji, grip)
        assertFalse(book.screen(wide, tall))
        assertEquals(grip, book.effective("right"))
        assertTrue(book.screen(1008, 2232))
        assertNull(book.effective("right"))
    }

    @Test
    fun aSwipeIsHandedBackByTheAppInFrontOrTheOwnerOfTheGap() {
        val book = book()
        book.front(other, 0)
        book.announce(kiji, grip)
        assertTrue(book.mayAct(kiji, "right"))
        assertTrue(book.mayAct(other, "right"))
        assertFalse(book.mayAct("shiroikuma.kuruma", "right"))
        assertEquals("swipeLeft", EdgeGapBook.swipeKey("left"))
        assertEquals("swipeDown", EdgeGapBook.swipeKey(" Down "))
        assertNull(EdgeGapBook.swipeKey("sideways"))
    }

    private fun button(vararg config: Pair<String, String>, tap: String = "") = SceneElement(
        type = SceneElementType.BUTTON, xDp = 0, yDp = 0, widthDp = 0, heightDp = 0, config = mapOf(*config), tapTaskName = tap,
    )

    private fun strip(vararg elements: SceneElement) =
        Scene(name = "右中", widthDp = 12, heightDp = 300, elements = elements.toList(), bgColor = "#00000000", borderWidth = 0)

    private val asWritten: (Map<String, String>) -> Map<String, String> = { it }

    @Test
    fun aStripWithNothingBoundIsIdle() {
        assertTrue(StripBindings.none(strip(button("label" to "", "bgColor" to "%Stripvis")), asWritten))
        assertTrue(StripBindings.none(strip(button("label" to "", "swipeLeft" to " ")), asWritten))
        assertTrue(StripBindings.none(strip(), asWritten))
        assertFalse(StripBindings.none(strip(button("label" to "", "swipeLeft" to "右中Back")), asWritten))
        assertFalse(StripBindings.none(strip(button("label" to "", "doubleTap" to "x")), asWritten))
        assertFalse(StripBindings.none(strip(button("label" to "", tap = "x")), asWritten))
    }

    @Test
    fun theTaskOfASwipeIsReadFromTheButton() {
        val middle = strip(button("label" to "", "swipeUp" to "音量パネル表示", "swipeLeft" to " 右中Back "))
        assertEquals("右中Back", StripBindings.task(middle, "swipeLeft", asWritten))
        assertEquals("音量パネル表示", StripBindings.task(middle, "swipeUp", asWritten))
        assertNull(StripBindings.task(middle, "swipeRight", asWritten))
    }
}
