package com.sysadmindoc.ruledeck.core.shot

import com.sysadmindoc.ruledeck.core.shot.ShotThumbnail.Look
import com.sysadmindoc.ruledeck.core.shot.ShotThumbnail.Place
import com.sysadmindoc.ruledeck.core.shot.ShotThumbnail.State
import org.junit.Assert.assertEquals
import org.junit.Test

/** When the buttons beside the screenshot thumbnail may come, and when they must not. */
class ShotThumbnailTest {
    private val word = ShotRect(60, 2100, 260, 2140)
    private val share = ShotRect(60, 1990, 260, 2030)
    private val flying = Look(7, ShotRect(0, 0, 1008, 2232), word, share)
    private val still = Look(7, ShotRect(40, 1500, 330, 2180), word, share)

    /** Feeds the looks 60 ms apart and returns what each one led to. */
    private fun run(vararg looks: Look?): List<State> {
        var i = 0
        val thumbnail = ShotThumbnail { looks[i] }
        return looks.indices.map { i = it; thumbnail.next(1_000L + 60 * it) }
    }

    @Test fun settledOnceItLiesStill() {
        val settled = State.Settled(7, Place(330, (1500 + 1990) / 2))
        assertEquals(listOf(State.Waiting, State.Waiting, State.Waiting, settled), run(null, flying, still, still))
    }

    @Test fun notWhileItMoves() {
        val moving = (0..5).map { still.copy(bounds = ShotRect(40, 1000 + 60 * it, 330, 2180)) }.toTypedArray()
        assertEquals(List(6) { State.Waiting }, run(*moving))
    }

    @Test fun aScrollshotBegunBeforeTheyCameKeepsThemAway() {
        val scrolling = Look(9, ShotRect(0, 0, 1008, 2232), null, null)
        val states = run(still, *List(25) { scrolling }.toTypedArray())
        assertEquals(State.Gone, states.last())
        assertEquals(emptyList<State>(), states.filterIsInstance<State.Settled>())
        assertEquals(State.Gone, run(still, *arrayOfNulls<Look>(25)).last())
    }

    @Test fun seenWhileStillInFlight() {
        val thumbnail = ShotThumbnail { flying }
        assertEquals(false, thumbnail.seen)
        assertEquals(State.Waiting, thumbnail.next(1_000L))
        assertEquals(true, thumbnail.seen)
        val none = ShotThumbnail { still.copy(scrollshot = null) }
        none.next(1_000L)
        assertEquals(false, none.seen)
    }

    @Test fun aFewPixelsAreTheSamePlace() {
        assertEquals(true, Place(330, 1745).near(Place(336, 1740)))
        assertEquals(false, Place(330, 1745).near(Place(330, 1800)))
    }

    /** On the phone the word was away for about 0.2 s between the flight and the rest (2026-12-27). */
    @Test fun aShortAbsenceIsNoEnd() {
        assertEquals(State.Settled(7, Place(330, 1745)), run(flying, null, null, null, null, null, still, still).last())
        assertEquals(State.Waiting, run(still, null, still).last())
    }

    @Test fun oneThatNeverSettlesGetsThemBesideItsWord() {
        val looks = List(20) { flying }.toTypedArray()
        assertEquals(State.Settled(7, Place(260, 1990)), run(*looks).last())
        assertEquals(State.Settled(7, Place(260, 2100 - 107)), run(*List(20) { flying.copy(share = null) }.toTypedArray()).last())
    }
}
