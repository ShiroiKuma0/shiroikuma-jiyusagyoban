package com.sysadmindoc.ruledeck.core.shot

/**
 * What the system's screenshot thumbnail is doing, judged from one look after the other, and where the
 * two buttons beside it belong.
 *
 * The thumbnail comes flying in: at first its window fills the screen, then it settles at the lower left.
 * “Scrollshot” is written under it. While that word is not to be seen nothing may be drawn: a scrollshot
 * may be running, and it compares each frame with the one before. But the word also goes for a moment
 * when the flight ends and the thumbnail is laid out anew, so only a longer absence is the end
 * (白い熊, 2026-12-27: the buttons stayed away five times out of seven).
 */
class ShotThumbnail(private val app: AppScreen) {

    /** The windows of the screenshot app at one moment, with the places of the words asked for. */
    fun interface AppScreen {
        fun look(): Look?
    }

    /** [scrollshot] and [share]: the places of the two words; null where a word is not to be seen. */
    data class Look(val window: Int, val bounds: ShotRect, val scrollshot: ShotRect?, val share: ShotRect?)

    /** The right edge of the thumbnail, and the height of the middle of its picture. */
    data class Place(val right: Int, val middle: Int) {
        /** Close enough that buttons standing there need not move. */
        fun near(other: Place) = kotlin.math.abs(right - other.right) <= NEAR_PX && kotlin.math.abs(middle - other.middle) <= NEAR_PX
    }

    sealed interface State {
        /** Not there yet, or still moving. */
        data object Waiting : State

        data class Settled(val window: Int, val place: Place) : State

        /** It was there, and has been away for [GONE_MS]. */
        data object Gone : State
    }

    private var last: Look? = null
    private var seenAt = 0L
    private var wordAt = 0L

    /** Whether the thumbnail has been seen at all, be it still in flight. */
    val seen: Boolean get() = wordAt > 0

    fun next(now: Long): State {
        val look = app.look()
        val word = look?.scrollshot
        if (look == null || word == null) {
            // What comes back has to lie still again before it counts.
            last = null
            return if (wordAt > 0 && now - wordAt >= GONE_MS) State.Gone else State.Waiting
        }
        val before = last
        last = look
        if (wordAt == 0L) seenAt = now
        wordAt = now
        val share = look.share
        return when {
            // Two looks alike: it lies still.
            share != null && look.bounds.top > 0 && look.bounds.top < share.top ->
                if (before == look) State.Settled(look.window, Place(look.bounds.right, (look.bounds.top + share.top) / 2)) else State.Waiting
            // It does not come to rest as it should: level with “Share”, right of “Scrollshot”.
            now - seenAt >= UNSETTLED_MS && before == look ->
                State.Settled(look.window, Place(word.right, share?.top ?: (word.top - SHARE_ABOVE_PX)))
            else -> State.Waiting
        }
    }

    companion object {
        /** Without the word for so long, it has gone. */
        const val GONE_MS = 1_200L

        private const val NEAR_PX = 12
        private const val UNSETTLED_MS = 1_000L

        /** How far “Share” stands above “Scrollshot”, where the former was not found. */
        private const val SHARE_ABOVE_PX = 107
    }
}
