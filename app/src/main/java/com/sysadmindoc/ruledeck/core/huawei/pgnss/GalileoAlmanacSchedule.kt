package com.sysadmindoc.ruledeck.core.huawei.pgnss

import java.time.DayOfWeek
import java.time.LocalDate

/**
 * When GSSC publishes the Galileo almanac: **Tuesdays and Fridays** — measured 2026-12-15 over six
 * weeks of its dated files (11-03, 11-06, 11-10, 11-13, 11-17, 11-24, 11-27, 12-01, 12-04, 12-08,
 * 12-11), one week skipped outright (11-20). Not daily, as this project had believed since
 * 2026-09: the alert said “the source publishes daily”, and 白い熊 waited a whole night for a
 * search that could not find anything (白い熊, 2026-12-15).
 *
 * So an almanac is not stale for being three or four days old — that is the ordinary gap between
 * two publications. It is stale when a publication that was due is missing.
 */
object GalileoAlmanacSchedule {

    val DAYS: Set<DayOfWeek> = setOf(DayOfWeek.TUESDAY, DayOfWeek.FRIDAY)

    /** The first publication day after [date]. */
    fun nextAfter(date: LocalDate): LocalDate {
        var d = date.plusDays(1)
        while (d.dayOfWeek !in DAYS) d = d.plusDays(1)
        return d
    }

    /** The last publication day that is already over — before [today], so one due today is not yet late. */
    fun lastDue(today: LocalDate): LocalDate {
        var d = today.minusDays(1)
        while (d.dayOfWeek !in DAYS) d = d.minusDays(1)
        return d
    }

    /** Whether an almanac published on [have] has missed a publication that was due by [today]. */
    fun missed(have: LocalDate, today: LocalDate): Boolean = have.isBefore(lastDue(today))

    /** The publication expected next, seen from [have] and [today]: the first due day after both. */
    fun expected(have: LocalDate, today: LocalDate): LocalDate {
        var d = nextAfter(have)
        // A due day already over and still not published: the next is the one after today.
        while (d.isBefore(today)) d = nextAfter(d)
        return d
    }
}
