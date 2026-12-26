package com.sysadmindoc.ruledeck.standby

import org.junit.Assert.assertEquals
import org.junit.Test

class StandbyModeControllerTest {

    /** One line of a table: what goes in, and what must come out. */
    private data class Row(
        val name: String,
        val config: StandbyConfig,
        val inputs: StandbyModeController.Inputs,
        val lit: Boolean,
        val readerArmed: Boolean,
        val nextChangeMs: Long,
    )

    private fun check(vararg rows: Row) {
        for (row in rows) {
            val out = StandbyModeController(row.config).evaluate(row.inputs)
            assertEquals("${row.name}: lit", row.lit, out.lit)
            assertEquals("${row.name}: readerArmed", row.readerArmed, out.readerArmed)
            assertEquals("${row.name}: nextChangeMs", row.nextChangeMs, out.nextChangeMs)
        }
    }

    private fun inputs(
        nowMs: Long = T,
        minuteOfDay: Int = NOON,
        lastMoveMs: Long = 0L,
        lastTouchMs: Long = 0L,
        lastDoubleTapMs: Long = 0L,
        unreadSinceMs: Long = 0L,
        faceDown: Boolean = false,
        covered: Boolean = false,
        charging: Boolean = false,
    ) = StandbyModeController.Inputs(
        nowMs = nowMs,
        minuteOfDay = minuteOfDay,
        lastMoveMs = lastMoveMs,
        lastTouchMs = lastTouchMs,
        lastDoubleTapMs = lastDoubleTapMs,
        unreadSinceMs = unreadSinceMs,
        faceDown = faceDown,
        covered = covered,
        charging = charging,
    )

    /**
     * 5 s dark and 5 s lit, lit 30 s after a movement and 60 s after a notification. The reader is
     * always on here, so that its window stays out of `nextChangeMs` where the panel is examined.
     */
    private fun config(mode: String) = StandbyConfig(
        mode = mode,
        darkSec = 5,
        litSec = 5,
        moveLitSec = 30,
        notifLitSec = 60,
        reader = StandbyConfig.READER_ON,
        armSec = 10,
    )

    private val always = config(StandbyConfig.MODE_ALWAYS)
    private val blink = config(StandbyConfig.MODE_BLINK)
    private val dark = config(StandbyConfig.MODE_DARK)

    // ---- Rule 1: the mode in force ----

    @Test
    fun withoutTheNightRuleTheDaysModeIsInForceAroundTheClock() {
        val c = blink.copy(night = false, nightFrom = 23 * 60, nightTo = 6 * 60, nightMode = StandbyConfig.MODE_DARK)
        for (minute in listOf(0, 3 * 60, NOON, 23 * 60, 1439)) {
            assertEquals("at minute $minute", StandbyConfig.MODE_BLINK, StandbyModeController(c).evaluate(inputs(minuteOfDay = minute)).mode)
        }
    }

    @Test
    fun aNightWindowThatWrapsPastMidnight() {
        val c = always.copy(night = true, nightFrom = 23 * 60, nightTo = 6 * 60, nightMode = StandbyConfig.MODE_DARK)
        fun mode(minute: Int) = StandbyModeController(c).evaluate(inputs(minuteOfDay = minute)).mode
        assertEquals(StandbyConfig.MODE_ALWAYS, mode(22 * 60 + 59))
        assertEquals(StandbyConfig.MODE_DARK, mode(23 * 60))
        assertEquals(StandbyConfig.MODE_DARK, mode(1439))
        assertEquals(StandbyConfig.MODE_DARK, mode(0))
        assertEquals(StandbyConfig.MODE_DARK, mode(5 * 60 + 59))
        assertEquals(StandbyConfig.MODE_ALWAYS, mode(6 * 60))
        assertEquals(StandbyConfig.MODE_ALWAYS, mode(NOON))
    }

    @Test
    fun aNightWindowInsideOneDay() {
        val c = always.copy(night = true, nightFrom = 60, nightTo = 5 * 60, nightMode = StandbyConfig.MODE_BLINK)
        fun mode(minute: Int) = StandbyModeController(c).evaluate(inputs(minuteOfDay = minute)).mode
        assertEquals(StandbyConfig.MODE_ALWAYS, mode(0))
        assertEquals(StandbyConfig.MODE_ALWAYS, mode(59))
        assertEquals(StandbyConfig.MODE_BLINK, mode(60))
        assertEquals(StandbyConfig.MODE_BLINK, mode(4 * 60 + 59))
        assertEquals(StandbyConfig.MODE_ALWAYS, mode(5 * 60))
        assertEquals(StandbyConfig.MODE_ALWAYS, mode(23 * 60))
    }

    @Test
    fun equalBordersMeanNoNightAtAll() {
        val c = always.copy(night = true, nightFrom = 7 * 60, nightTo = 7 * 60, nightMode = StandbyConfig.MODE_DARK)
        for (minute in listOf(0, 7 * 60 - 1, 7 * 60, 7 * 60 + 1, 1439)) {
            val out = StandbyModeController(c).evaluate(inputs(minuteOfDay = minute))
            assertEquals("at minute $minute", StandbyConfig.MODE_ALWAYS, out.mode)
            assertEquals("at minute $minute", Long.MAX_VALUE, out.nextChangeMs)
        }
    }

    @Test
    fun theNightModeDecidesThePanelInsideTheWindow() {
        val c = always.copy(night = true, nightFrom = 23 * 60, nightTo = 6 * 60, nightMode = StandbyConfig.MODE_DARK)
        check(
            Row("day: always", c, inputs(minuteOfDay = NOON), lit = true, readerArmed = true, nextChangeMs = T + 11 * HOUR),
            Row("night: dark", c, inputs(minuteOfDay = 2 * 60), lit = false, readerArmed = true, nextChangeMs = T + 4 * HOUR),
        )
    }

    // ---- Rule 2: the reader ----

    @Test
    fun theReaderSetToOnAlwaysListens() {
        check(
            Row("no event ever", always, inputs(), lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row("an old event", always, inputs(lastMoveMs = T - HOUR), lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row("in the dark", dark, inputs(), lit = false, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
        )
    }

    @Test
    fun theArmedReaderListensForItsWindowAfterAMovementOrATouch() {
        val c = always.copy(reader = StandbyConfig.READER_ARMED, armSec = 10)
        check(
            Row("never moved", c, inputs(), lit = true, readerArmed = false, nextChangeMs = Long.MAX_VALUE),
            Row("moved 4 s ago", c, inputs(lastMoveMs = T - 4_000), lit = true, readerArmed = true, nextChangeMs = T + 6_000),
            Row("touched 4 s ago", c, inputs(lastTouchMs = T - 4_000), lit = true, readerArmed = true, nextChangeMs = T + 6_000),
            Row("moved just now", c, inputs(lastMoveMs = T), lit = true, readerArmed = true, nextChangeMs = T + 10_000),
            Row("the last millisecond", c, inputs(lastMoveMs = T - 9_999), lit = true, readerArmed = true, nextChangeMs = T + 1),
            Row("the window has ended", c, inputs(lastMoveMs = T - 10_000), lit = true, readerArmed = false, nextChangeMs = Long.MAX_VALUE),
            Row(
                "the later of the two counts", c, inputs(lastMoveMs = T - 20_000, lastTouchMs = T - 3_000),
                lit = true, readerArmed = true, nextChangeMs = T + 7_000,
            ),
            Row(
                "the later of the two counts, the other way", c, inputs(lastMoveMs = T - 3_000, lastTouchMs = T - 20_000),
                lit = true, readerArmed = true, nextChangeMs = T + 7_000,
            ),
        )
    }

    @Test
    fun theReaderDoesNotCareWhetherThePanelIsLit() {
        // Lit for 5 s after a movement, armed for 10 s: after 7 s the panel is dark and the reader listens.
        val c = dark.copy(reader = StandbyConfig.READER_ARMED, armSec = 10, moveLitSec = 5)
        check(
            Row("both windows run", c, inputs(lastMoveMs = T - 2_000), lit = true, readerArmed = true, nextChangeMs = T + 3_000),
            Row("dark, still armed", c, inputs(lastMoveMs = T - 7_000), lit = false, readerArmed = true, nextChangeMs = T + 3_000),
            Row("dark, no longer armed", c, inputs(lastMoveMs = T - 12_000), lit = false, readerArmed = false, nextChangeMs = Long.MAX_VALUE),
        )
        // The other way round: lit for 30 s, armed for 10 s.
        val longLit = dark.copy(reader = StandbyConfig.READER_ARMED, armSec = 10, moveLitSec = 30)
        check(
            Row("lit, no longer armed", longLit, inputs(lastMoveMs = T - 12_000), lit = true, readerArmed = false, nextChangeMs = T + 18_000),
        )
    }

    // ---- Rule 3: forced dark ----

    @Test
    fun aCoveredSensorOrAPhoneFaceDownForcesDark() {
        val armed = always.copy(reader = StandbyConfig.READER_ARMED)
        check(
            Row("pocket", always, inputs(covered = true), lit = false, readerArmed = false, nextChangeMs = Long.MAX_VALUE),
            Row("face down", always, inputs(faceDown = true), lit = false, readerArmed = false, nextChangeMs = Long.MAX_VALUE),
            Row("both", always, inputs(covered = true, faceDown = true), lit = false, readerArmed = false, nextChangeMs = Long.MAX_VALUE),
            Row("pocket beats the charger", always, inputs(covered = true, charging = true), lit = false, readerArmed = false, nextChangeMs = Long.MAX_VALUE),
            Row("face down beats the charger", always, inputs(faceDown = true, charging = true), lit = false, readerArmed = false, nextChangeMs = Long.MAX_VALUE),
            Row(
                "pocket beats a fresh movement and its arm window", armed, inputs(covered = true, lastMoveMs = T - 1_000),
                lit = false, readerArmed = false, nextChangeMs = Long.MAX_VALUE,
            ),
            Row(
                "pocket beats a fresh notification", blink, inputs(covered = true, unreadSinceMs = T - 1_000),
                lit = false, readerArmed = false, nextChangeMs = Long.MAX_VALUE,
            ),
            Row("pocket stops the grid", blink, inputs(nowMs = T + 6_000, covered = true), lit = false, readerArmed = false, nextChangeMs = Long.MAX_VALUE),
        )
    }

    @Test
    fun forcedDarkWaitsForAnEventEvenAtANightBorder() {
        val c = always.copy(night = true, nightFrom = 23 * 60, nightTo = 6 * 60, nightMode = StandbyConfig.MODE_DARK)
        val out = StandbyModeController(c).evaluate(inputs(minuteOfDay = 22 * 60 + 59, covered = true))
        assertEquals(false, out.lit)
        assertEquals(Long.MAX_VALUE, out.nextChangeMs)
        assertEquals(StandbyConfig.MODE_ALWAYS, out.mode)
    }

    @Test
    fun aRuleSwitchedOffForcesNothing() {
        check(
            Row("pocket rule off", always.copy(pocket = false), inputs(covered = true), lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row("face-down rule off", always.copy(faceDown = false), inputs(faceDown = true), lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row(
                "pocket rule off, face down still counts", always.copy(pocket = false), inputs(covered = true, faceDown = true),
                lit = false, readerArmed = false, nextChangeMs = Long.MAX_VALUE,
            ),
        )
    }

    // ---- Rule 4: forced lit ----

    @Test
    fun theChargerForcesLitInEveryMode() {
        check(
            Row("dark mode", dark, inputs(charging = true), lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row("blink mode, dark part of the grid", blink, inputs(nowMs = T + 1_000, charging = true), lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row("always mode", always, inputs(charging = true), lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row(
                "a movement's window changes nothing", dark, inputs(charging = true, lastMoveMs = T - 1_000),
                lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE,
            ),
        )
    }

    @Test
    fun onTheChargerOnlyTheArmWindowIsLeftToEnd() {
        val c = dark.copy(reader = StandbyConfig.READER_ARMED, armSec = 10)
        check(
            Row("armed", c, inputs(charging = true, lastTouchMs = T - 4_000), lit = true, readerArmed = true, nextChangeMs = T + 6_000),
            Row("not armed", c, inputs(charging = true), lit = true, readerArmed = false, nextChangeMs = Long.MAX_VALUE),
        )
    }

    @Test
    fun onTheChargerANightBorderChangesNothing() {
        val c = always.copy(night = true, nightFrom = 23 * 60, nightTo = 6 * 60, nightMode = StandbyConfig.MODE_DARK)
        val out = StandbyModeController(c).evaluate(inputs(minuteOfDay = 22 * 60 + 59, charging = true))
        assertEquals(true, out.lit)
        assertEquals(Long.MAX_VALUE, out.nextChangeMs)
    }

    @Test
    fun withTheChargerRuleOffTheModeDecides() {
        check(
            Row("dark mode", dark.copy(chargerLit = false), inputs(charging = true), lit = false, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
        )
    }

    // ---- Rule 5: always ----

    @Test
    fun alwaysIsLitAndOnlyAnEventChangesIt() {
        check(
            Row("nothing going on", always, inputs(), lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row("a movement", always, inputs(lastMoveMs = T - 1_000), lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row("an unread notification", always, inputs(unreadSinceMs = T - 1_000), lit = true, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
        )
    }

    // ---- Rule 6: blink ----

    @Test
    fun blinkFollowsTheGridOfTheWallClock() {
        // T is a multiple of the 10 s cycle: 5 s dark, then 5 s lit.
        check(
            Row("start of a cycle", blink, inputs(nowMs = T), lit = false, readerArmed = true, nextChangeMs = T + 5_000),
            Row("inside the dark part", blink, inputs(nowMs = T + 2_500), lit = false, readerArmed = true, nextChangeMs = T + 5_000),
            Row("last dark millisecond", blink, inputs(nowMs = T + 4_999), lit = false, readerArmed = true, nextChangeMs = T + 5_000),
            Row("first lit millisecond", blink, inputs(nowMs = T + 5_000), lit = true, readerArmed = true, nextChangeMs = T + 10_000),
            Row("last lit millisecond", blink, inputs(nowMs = T + 9_999), lit = true, readerArmed = true, nextChangeMs = T + 10_000),
            Row("the next cycle", blink, inputs(nowMs = T + 10_000), lit = false, readerArmed = true, nextChangeMs = T + 15_000),
            Row("many cycles on", blink, inputs(nowMs = T + 3_600_000 + 7_000), lit = true, readerArmed = true, nextChangeMs = T + 3_600_000 + 10_000),
        )
    }

    @Test
    fun theGridWithUnequalParts() {
        val c = blink.copy(darkSec = 7, litSec = 3)
        check(
            Row("dark", c, inputs(nowMs = T + 6_999), lit = false, readerArmed = true, nextChangeMs = T + 7_000),
            Row("lit", c, inputs(nowMs = T + 7_000), lit = true, readerArmed = true, nextChangeMs = T + 10_000),
            Row("dark again", c, inputs(nowMs = T + 10_000), lit = false, readerArmed = true, nextChangeMs = T + 17_000),
        )
    }

    @Test
    fun theGridIsCountedFromTheEpochNotFromAnyEvent() {
        // A 7 s cycle (4 dark, 3 lit) does not divide T: T lies 1 s into a cycle.
        val c = blink.copy(darkSec = 4, litSec = 3)
        assertEquals(1_000L, T % 7_000L)
        check(
            Row("1 s into the dark part", c, inputs(nowMs = T), lit = false, readerArmed = true, nextChangeMs = T + 3_000),
            Row("the lit part begins", c, inputs(nowMs = T + 3_000), lit = true, readerArmed = true, nextChangeMs = T + 6_000),
            Row("the next cycle begins", c, inputs(nowMs = T + 6_000), lit = false, readerArmed = true, nextChangeMs = T + 10_000),
        )
    }

    @Test
    fun blinkStaysLitAfterAMovementOrADoubleTap() {
        check(
            // The window ends at T + 20 s, the start of a cycle: dark at once.
            Row("moved 10 s ago", blink, inputs(lastMoveMs = T - 10_000), lit = true, readerArmed = true, nextChangeMs = T + 20_000),
            Row("double-tapped 10 s ago", blink, inputs(lastDoubleTapMs = T - 10_000), lit = true, readerArmed = true, nextChangeMs = T + 20_000),
            Row("a single touch lights nothing", blink, inputs(lastTouchMs = T - 10_000), lit = false, readerArmed = true, nextChangeMs = T + 5_000),
            Row(
                "the later of the two counts", blink, inputs(lastMoveMs = T - 25_000, lastDoubleTapMs = T - 10_000),
                lit = true, readerArmed = true, nextChangeMs = T + 20_000,
            ),
            // The window ends at T + 7 s, in the lit part of the grid: lit until the grid's dark at T + 10 s.
            Row("the window ends where the grid is lit", blink, inputs(lastMoveMs = T - 23_000), lit = true, readerArmed = true, nextChangeMs = T + 10_000),
            // Exactly 30 s ago is no longer recent: the grid decides, and T starts a dark part.
            Row("the window has ended", blink, inputs(lastMoveMs = T - 30_000), lit = false, readerArmed = true, nextChangeMs = T + 5_000),
            Row("the last millisecond of the window", blink, inputs(lastMoveMs = T - 29_999), lit = true, readerArmed = true, nextChangeMs = T + 1),
        )
    }

    @Test
    fun blinkStaysLitWhileANotificationIsFresh() {
        check(
            Row("arrived 20 s ago", blink, inputs(unreadSinceMs = T - 20_000), lit = true, readerArmed = true, nextChangeMs = T + 40_000),
            Row("ends where the grid is lit", blink, inputs(unreadSinceMs = T - 53_000), lit = true, readerArmed = true, nextChangeMs = T + 10_000),
            Row("no longer fresh", blink, inputs(unreadSinceMs = T - 60_000), lit = false, readerArmed = true, nextChangeMs = T + 5_000),
            Row(
                "a movement and a notification: the later end counts", blink, inputs(lastMoveMs = T - 10_000, unreadSinceMs = T - 20_000),
                lit = true, readerArmed = true, nextChangeMs = T + 40_000,
            ),
            Row(
                "the movement outlasts the notification", blink, inputs(lastMoveMs = T - 10_000, unreadSinceMs = T - 55_000),
                lit = true, readerArmed = true, nextChangeMs = T + 20_000,
            ),
        )
    }

    // ---- Rule 7: dark ----

    @Test
    fun darkWithNothingUnreadIsLitOnlyAfterAMovementOrADoubleTap() {
        check(
            Row("nothing going on", dark, inputs(), lit = false, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row("nothing going on, any phase of the grid", dark, inputs(nowMs = T + 7_000), lit = false, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row("moved 10 s ago", dark, inputs(lastMoveMs = T - 10_000), lit = true, readerArmed = true, nextChangeMs = T + 20_000),
            Row("double-tapped 10 s ago", dark, inputs(lastDoubleTapMs = T - 10_000), lit = true, readerArmed = true, nextChangeMs = T + 20_000),
            Row("a single touch lights nothing", dark, inputs(lastTouchMs = T - 10_000), lit = false, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            // No grid without an unread notification: dark at the window's end, wherever the grid stands.
            Row("the window ends where the grid would be lit", dark, inputs(lastMoveMs = T - 23_000), lit = true, readerArmed = true, nextChangeMs = T + 7_000),
            Row("the window has ended", dark, inputs(lastMoveMs = T - 30_000), lit = false, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
        )
    }

    @Test
    fun darkIsLitWhileANotificationIsFreshAndBlinksWhileItStaysUnread() {
        check(
            Row("fresh", dark, inputs(unreadSinceMs = T - 20_000), lit = true, readerArmed = true, nextChangeMs = T + 40_000),
            Row("fresh, ends where the grid is lit", dark, inputs(unreadSinceMs = T - 53_000), lit = true, readerArmed = true, nextChangeMs = T + 10_000),
            Row("unread, dark part of the grid", dark, inputs(unreadSinceMs = T - 60_000), lit = false, readerArmed = true, nextChangeMs = T + 5_000),
            Row("unread, lit part of the grid", dark, inputs(nowMs = T + 5_000, unreadSinceMs = T - 600_000), lit = true, readerArmed = true, nextChangeMs = T + 10_000),
            Row("unread for an hour", dark, inputs(nowMs = T + 12_000, unreadSinceMs = T - HOUR), lit = false, readerArmed = true, nextChangeMs = T + 15_000),
            // A movement while something old is unread: lit for its window, then the grid again.
            Row(
                "moved, the window ends where the grid is dark", dark, inputs(lastMoveMs = T - 10_000, unreadSinceMs = T - HOUR),
                lit = true, readerArmed = true, nextChangeMs = T + 20_000,
            ),
            Row(
                "moved, the window ends where the grid is lit", dark, inputs(lastMoveMs = T - 23_000, unreadSinceMs = T - HOUR),
                lit = true, readerArmed = true, nextChangeMs = T + 10_000,
            ),
        )
    }

    // ---- nextChangeMs: the earliest of all, and the night window's borders ----

    @Test
    fun theEarliestChangeWins() {
        val c = blink.copy(reader = StandbyConfig.READER_ARMED, armSec = 10)
        check(
            // The arm window ends at T + 3 s, before the grid turns at T + 5 s.
            Row("the arm window before the grid", c.copy(moveLitSec = 5), inputs(lastMoveMs = T - 7_000), lit = false, readerArmed = true, nextChangeMs = T + 3_000),
            // The grid turns at T + 5 s, before the arm window ends at T + 8 s.
            Row("the grid before the arm window", c.copy(moveLitSec = 1), inputs(lastMoveMs = T - 2_000), lit = false, readerArmed = true, nextChangeMs = T + 5_000),
            // Lit until T + 24 s; the arm window ends first, at T + 4 s.
            Row("the arm window before the end of the lit window", c, inputs(lastMoveMs = T - 6_000), lit = true, readerArmed = true, nextChangeMs = T + 4_000),
        )
    }

    @Test
    fun theNextNightBorderIsCountedFromTheStartOfTheRunningMinute() {
        val c = always.copy(night = true, nightFrom = 23 * 60, nightTo = 6 * 60, nightMode = StandbyConfig.MODE_DARK)
        check(
            // 22:58 and 17 s: the night begins in two minutes of the clock.
            Row("two minutes before", c, inputs(nowMs = T + 17_000, minuteOfDay = 22 * 60 + 58), lit = true, readerArmed = true, nextChangeMs = T + 2 * MINUTE),
            Row("the last minute before", c, inputs(nowMs = T + 59_999, minuteOfDay = 22 * 60 + 59), lit = true, readerArmed = true, nextChangeMs = T + MINUTE),
            // 23:00 and 17 s: that border has passed; the next one is 06:00, seven hours on.
            Row("the first minute of the night", c, inputs(nowMs = T + 17_000, minuteOfDay = 23 * 60), lit = false, readerArmed = true, nextChangeMs = T + 7 * HOUR),
            Row("past midnight", c, inputs(nowMs = T + 17_000, minuteOfDay = 30), lit = false, readerArmed = true, nextChangeMs = T + 5 * HOUR + 30 * MINUTE),
            Row("the last minute of the night", c, inputs(nowMs = T + 17_000, minuteOfDay = 5 * 60 + 59), lit = false, readerArmed = true, nextChangeMs = T + MINUTE),
            // 06:00 and 17 s: the next border is 23:00, seventeen hours on.
            Row("the first minute of the day", c, inputs(nowMs = T + 17_000, minuteOfDay = 6 * 60), lit = true, readerArmed = true, nextChangeMs = T + 17 * HOUR),
        )
    }

    @Test
    fun aNightBorderCountsAmongTheOtherChanges() {
        val blinkByDay = blink.copy(night = true, nightFrom = 23 * 60, nightTo = 6 * 60, nightMode = StandbyConfig.MODE_DARK)
        val darkByDay = dark.copy(night = true, nightFrom = 23 * 60, nightTo = 6 * 60, nightMode = StandbyConfig.MODE_ALWAYS, moveLitSec = 300)
        check(
            // The grid turns at T + 5 s, long before the border.
            Row("the grid before the border", blinkByDay, inputs(minuteOfDay = 22 * 60 + 59), lit = false, readerArmed = true, nextChangeMs = T + 5_000),
            // Lit for five minutes after the movement; the border comes after one.
            Row("the border before the end of a window", darkByDay, inputs(minuteOfDay = 22 * 60 + 59, lastMoveMs = T), lit = true, readerArmed = true, nextChangeMs = T + MINUTE),
            // Inside the night the night mode is in force, and the border that ends it counts.
            Row("the border that ends the night", darkByDay, inputs(minuteOfDay = 5 * 60 + 30), lit = true, readerArmed = true, nextChangeMs = T + 30 * MINUTE),
        )
    }

    @Test
    fun aNightThatChangesNoModeHasNoBorderToWaitFor() {
        val sameMode = dark.copy(night = true, nightFrom = 23 * 60, nightTo = 6 * 60, nightMode = StandbyConfig.MODE_DARK)
        val nightOff = dark.copy(night = false, nightFrom = 23 * 60, nightTo = 6 * 60, nightMode = StandbyConfig.MODE_ALWAYS)
        check(
            Row("the same mode day and night", sameMode, inputs(minuteOfDay = 22 * 60 + 59), lit = false, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
            Row("the night rule off", nightOff, inputs(minuteOfDay = 22 * 60 + 59), lit = false, readerArmed = true, nextChangeMs = Long.MAX_VALUE),
        )
    }

    @Test
    fun theSameInputsAlwaysGiveTheSameOutput() {
        val controller = StandbyModeController(blink)
        val i = inputs(nowMs = T + 6_000, lastMoveMs = T - 50_000)
        assertEquals(controller.evaluate(i), controller.evaluate(i))
    }

    private companion object {
        /** 2027-01-15 08:00:00 UTC: a multiple of a minute and of the 10 s cycle the tests use. */
        const val T = 1_800_000_000_000L
        const val MINUTE = 60_000L
        const val HOUR = 3_600_000L
        const val NOON = 12 * 60
    }
}
