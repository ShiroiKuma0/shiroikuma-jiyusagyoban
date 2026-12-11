package com.sysadmindoc.ruledeck.ui.charts

import java.time.LocalDate

/**
 * Day-by-day history, printed under every full-screen chart.
 *
 * A chart shows a shape; it does not let you read Tuesday's number. Zooming to a day and squinting at
 * the axis is arithmetic the page should be doing, and until now the sleep screen printed **only the
 * most recent night** with no date on it at all — so a night's figures could not be told from
 * yesterday's without remembering which was on screen (白い熊, 2026-08-07).
 *
 * Two shapes, because the metrics divide into two:
 *
 * - [MetricDay] — a day of a continuous measurement: its low, its high, its median, and how many
 *   readings that came from. The count is not decoration: a "median 68 bpm" built from four readings
 *   and one built from four hundred are different claims, and only one of them is worth acting on.
 * - [SleepNight] — a night, with the **extent** (`22:41 → 08:33`) as well as the duration, because
 *   "9h 52m" and "when" are separate facts and the band records both.
 *
 * Steps get [MetricDay] too, but their day figure is the **total**, not the median — a per-minute
 * count is a rate and the thing anyone wants from a day of it is the sum.
 *
 * Pure Kotlin apart from `java.time`, so the aggregation is testable without a device.
 */

/** One calendar day of one metric. */
data class MetricDay(
    val date: LocalDate,
    val lo: Double,
    val hi: Double,
    val median: Double,
    /** Sum of the day's values — meaningful for counts (steps), meaningless for rates. */
    val total: Double,
    val samples: Int,
)
