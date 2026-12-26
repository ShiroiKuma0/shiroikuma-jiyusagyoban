package com.sysadmindoc.ruledeck.standby

/**
 * Decides, for 常時表示, whether the panel is lit at a given moment, whether the fingerprint reader
 * listens, and when to ask again.
 *
 * It holds no state and reads no clock: everything it needs is in [Inputs], so the same inputs
 * always give the same [Output]. The layer calls [evaluate] on every event (a movement, a touch, a
 * double tap, a notification, the charger, a sensor) and once more at [Output.nextChangeMs].
 *
 * The rules. For the panel, the first of 3 to 7 that applies decides:
 *
 * 1. **The mode in force** is the night mode while the night rule is on and the minute of the day
 *    lies in the night window, and the day's mode otherwise. The window runs from `nightFrom` up to,
 *    but not including, `nightTo`; it may wrap past midnight; equal borders mean never.
 * 2. **The reader** always listens with the setting "on". With "armed" it listens for `armSec`
 *    after the later of the last movement and the last touch. Lit or dark makes no difference to
 *    it; only rule 3 silences it.
 * 3. **Forced dark**: covered while the pocket rule is on, or face down while that rule is on. The
 *    panel is dark, the reader does not listen, and only an event can change it.
 * 4. **Forced lit**: on the charger while that rule is on.
 * 5. Mode **always**: lit.
 * 6. Mode **blink**: lit while a movement or double tap is recent or an unread notification is fresh;
 *    otherwise dark and lit take turns on the grid (below).
 * 7. Mode **dark**: lit while a movement or double tap is recent or an unread notification is fresh;
 *    after that, as long as a notification is unread, dark and lit take turns on the grid; with
 *    nothing unread, dark.
 *
 * "Recent" is less than `moveLitSec` since the later of the last movement and the last double
 * tap — a single touch arms the reader and lights nothing;
 * "fresh" is less than `notifLitSec` since the newest unread notification arrived. A time of 0
 * means "never" and opens no window.
 *
 * **The grid** is fixed to the wall clock, not to any event, so that two evaluations always agree:
 * a cycle is `darkSec + litSec` long and starts wherever the epoch time is a multiple of it; the
 * panel is dark for the first `darkSec` of a cycle and lit for the rest.
 */
class StandbyModeController(private val config: StandbyConfig) {

    data class Inputs(
        /** The wall clock, epoch milliseconds. */
        val nowMs: Long,
        /** The local time of day in minutes, 0–1439. */
        val minuteOfDay: Int,
        /** When the phone last moved or was knocked, epoch milliseconds; 0 = never. */
        val lastMoveMs: Long,
        /** When the panel was last touched, epoch milliseconds; 0 = never. */
        val lastTouchMs: Long,
        /** When the panel was last double-tapped, epoch milliseconds; 0 = never. */
        val lastDoubleTapMs: Long,
        /** When the newest unread notification arrived, epoch milliseconds; 0 = nothing unread. */
        val unreadSinceMs: Long,
        val faceDown: Boolean,
        /** The proximity sensor is covered (a pocket). */
        val covered: Boolean,
        val charging: Boolean,
    )

    data class Output(
        /** Whether the panel should be lit now. */
        val lit: Boolean,
        /**
         * The moment, epoch milliseconds, to evaluate again if no event arrives before it:
         * the earliest moment at which [lit] or [readerArmed] changes by time alone, or
         * [Long.MAX_VALUE] when only an event can change them.
         *
         * A border of the night window is reported as such a moment whenever the mode decides
         * [lit] and the night mode differs from the day's: the mode changes there, and [lit] may
         * or may not change with it.
         */
        val nextChangeMs: Long,
        /** Whether the fingerprint reader should listen now. */
        val readerArmed: Boolean,
        /** The mode in force: the night mode inside the night window, the day's mode otherwise. */
        val mode: String,
    )

    fun evaluate(i: Inputs): Output {
        val night = inNightWindow(i.minuteOfDay)
        val mode = if (night) config.nightMode else config.mode

        if ((config.pocket && i.covered) || (config.faceDown && i.faceDown)) {
            return Output(lit = false, nextChangeMs = Long.MAX_VALUE, readerArmed = false, mode = mode)
        }

        val lastEvent = maxOf(i.lastMoveMs, i.lastTouchMs)
        // With "on" the reader listens and no window ends; with "armed" it listens inside one.
        val readerOn = config.reader == StandbyConfig.READER_ON
        val armEnd = if (readerOn) NO_WINDOW else windowEnd(i.nowMs, lastEvent, config.armSec)
        val readerArmed = readerOn || armEnd != NO_WINDOW
        val armChange = if (armEnd == NO_WINDOW) Long.MAX_VALUE else armEnd

        if (config.chargerLit && i.charging) {
            return Output(lit = true, nextChangeMs = armChange, readerArmed = readerArmed, mode = mode)
        }

        val state = byMode(mode, i, maxOf(i.lastMoveMs, i.lastDoubleTapMs))
        val nightChange = if (config.nightMode != config.mode) nextNightBorder(i.nowMs, i.minuteOfDay) else Long.MAX_VALUE
        return Output(
            lit = state.lit,
            nextChangeMs = minOf(state.changeMs, armChange, nightChange),
            readerArmed = readerArmed,
            mode = mode,
        )
    }

    /** What a mode alone makes of the panel, and when that changes by time alone. */
    private class ModeState(val lit: Boolean, val changeMs: Long)

    private fun byMode(mode: String, i: Inputs, lastEvent: Long): ModeState {
        val gridApplies = when (mode) {
            StandbyConfig.MODE_BLINK -> true
            StandbyConfig.MODE_DARK -> i.unreadSinceMs != 0L
            // "always", and anything this class does not know, keeps the panel lit.
            else -> return ModeState(lit = true, changeMs = Long.MAX_VALUE)
        }

        // Lit while either window lasts: the one that ends later decides.
        val moveEnd = windowEnd(i.nowMs, lastEvent, config.moveLitSec)
        val freshEnd = windowEnd(i.nowMs, i.unreadSinceMs, config.notifLitSec)
        val heldUntil = maxOf(moveEnd, freshEnd)
        if (heldUntil != NO_WINDOW) {
            // When the windows end the grid takes over, or the dark does. If the grid is lit at
            // that moment the panel simply stays lit until the grid's next dark.
            val change = when {
                !gridApplies -> heldUntil
                gridLit(heldUntil) -> nextGridBorder(heldUntil)
                else -> heldUntil
            }
            return ModeState(lit = true, changeMs = change)
        }

        if (!gridApplies) return ModeState(lit = false, changeMs = Long.MAX_VALUE)
        return ModeState(lit = gridLit(i.nowMs), changeMs = nextGridBorder(i.nowMs))
    }

    /**
     * The end of a window of [seconds] that began at [sinceMs], if [nowMs] is still inside it;
     * [NO_WINDOW] when it has ended or never began (0 = never).
     */
    private fun windowEnd(nowMs: Long, sinceMs: Long, seconds: Int): Long {
        if (sinceMs == 0L) return NO_WINDOW
        val length = seconds * 1000L
        return if (nowMs - sinceMs < length) sinceMs + length else NO_WINDOW
    }

    private val darkMs: Long get() = config.darkSec.coerceAtLeast(0) * 1000L
    private val litMs: Long get() = config.litSec.coerceAtLeast(0) * 1000L

    /** Whether the grid is in its lit part at [atMs]. A grid with no lit part is dark throughout. */
    private fun gridLit(atMs: Long): Boolean {
        if (litMs == 0L) return false
        return Math.floorMod(atMs, darkMs + litMs) >= darkMs
    }

    /** The grid's next turn after [atMs]; [Long.MAX_VALUE] for a grid that never turns. */
    private fun nextGridBorder(atMs: Long): Long {
        if (darkMs == 0L || litMs == 0L) return Long.MAX_VALUE
        val cycle = darkMs + litMs
        val phase = Math.floorMod(atMs, cycle)
        return atMs - phase + if (phase < darkMs) darkMs else cycle
    }

    private val nightFrom: Int get() = Math.floorMod(config.nightFrom, MINUTES_PER_DAY)
    private val nightTo: Int get() = Math.floorMod(config.nightTo, MINUTES_PER_DAY)

    private fun inNightWindow(minuteOfDay: Int): Boolean {
        if (!config.night) return false
        val from = nightFrom
        val to = nightTo
        val minute = Math.floorMod(minuteOfDay, MINUTES_PER_DAY)
        return when {
            from == to -> false
            from < to -> minute in from until to
            else -> minute >= from || minute < to
        }
    }

    /**
     * The next moment the night window begins or ends, to the minute: [nowMs] lies at an unknown
     * second inside the minute [minuteOfDay], so the border is counted from that minute's start. A
     * border in the running minute has passed, and comes again in a day.
     */
    private fun nextNightBorder(nowMs: Long, minuteOfDay: Int): Long {
        if (!config.night || nightFrom == nightTo) return Long.MAX_VALUE
        val minute = Math.floorMod(minuteOfDay, MINUTES_PER_DAY)
        fun minutesUntil(border: Int): Int = Math.floorMod(border - minute - 1, MINUTES_PER_DAY) + 1
        val minutes = minOf(minutesUntil(nightFrom), minutesUntil(nightTo))
        return nowMs - Math.floorMod(nowMs, MS_PER_MINUTE) + minutes * MS_PER_MINUTE
    }

    private companion object {
        /** No window is running. Below every real moment, so that `maxOf` prefers a real end. */
        const val NO_WINDOW = Long.MIN_VALUE
        const val MINUTES_PER_DAY = 1440
        const val MS_PER_MINUTE = 60_000L
    }
}
