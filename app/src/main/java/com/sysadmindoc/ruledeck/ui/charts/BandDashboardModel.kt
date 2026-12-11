package com.sysadmindoc.ruledeck.ui.charts

import com.sysadmindoc.ruledeck.core.time.atOwn
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Everything the 「健康」 window reads, loaded once per refresh.
 *
 * One-shot queries, deliberately not Room `Flow`s: invalidation is table-granular, so a Flow over the
 * range would re-run the whole filter chain on every insert during a sync — thousands of times for
 * one sync. This runs once when the window opens and once when a sync finishes.
 */

/** One metric, prepared as far as the pipeline can go without knowing the viewport. */
data class MetricChart(
    val spec: MetricSpec,
    val chunk: QualifiedChunk?,
    /** Hourly extents, for the capsule renderers. Pooled where the metric says so. */
    val buckets: List<HourBucket>,
    /** Raw retained points, for the bar renderer, which must never be filtered. */
    val bars: List<ChartPoint>,
    /**
     * The band-state index's second population: records where the whole HR/BP triple failed.
     *
     * Kept apart from [chunk] because pooling the two is what manufactures its apparent 15–99 range.
     * Empty for every other metric.
     */
    val secondary: List<ChartPoint> = emptyList(),
    /**
     * The second measurement population, drawn as hollow spot dots and kept out of the curve.
     *
     * Heart rate only: the readings taken alongside SpO₂, which track exertion where the periodic
     * series does not. Derived from [chunk]'s retained points, so a reading the filter rejected can
     * never reappear here as a dot.
     */
    val spots: List<ChartPoint> = emptyList(),
    /**
     * The curve's own series, when the mark is a line over a SUBSET of [chunk].
     *
     * Two chunks rather than one, because the two answer different questions and the difference is
     * visible on screen. [chunk] stays **pooled** — it owns the footer counts, the rejections and
     * the gap tint, and a tint must mean "the band recorded nothing here", which is only true of the
     * pooled series (the periodic one goes quiet for ten minutes at a time in stretches that plainly
     * have spot readings in them). This one carries only the periodic samples, re-segmented at their
     * own cadence, so the curve breaks where the periodic series really stops rather than being
     * drawn through a hole.
     */
    val lineChunk: QualifiedChunk? = null,
    val headline: String,
    val headlineBand: BandRung?,
    val subtitle: Loc,
    /** One row per calendar day, newest first — printed under the full-screen chart. */
    val history: List<MetricDay> = emptyList(),
) {
    val isEmpty: Boolean
        get() = (chunk?.segments?.isEmpty() != false) && buckets.isEmpty() && bars.isEmpty() &&
            secondary.isEmpty()

    /**
     * The one time-ordered series the crosshair reads, whichever renderer this metric uses.
     *
     * A capsule metric has no line to sample, so its hourly high stands in; a bar metric reads its
     * bars directly. Defined here rather than in each caller because the preview card, the plot and
     * the full-screen readout must agree about what the crosshair is pointing at — three copies of
     * this expression is three chances for one of them to answer a different question.
     */
    val readoutPoints: List<ChartPoint> by lazy {
        chunk?.segments?.flatMap { it.points }?.plus(secondary)?.sortedBy { it.tMs }
            ?: bars.ifEmpty { buckets.map { ChartPoint(it.startMs, it.hi) } }
    }
}

data class BloodPressureChart(
    val dumbbells: List<DumbbellBucket>,
    val headline: String,
    val systolicRange: String,
    val diastolicRange: String,
) {
    val isEmpty: Boolean get() = dumbbells.isEmpty()
}

/** `yyyyMMddHHmmss` in the device's own zone, the same conversion the sync engine used to store it. */
object BandLocalTimes {
    fun toEpochMs(localTs: Long, zone: ZoneId): Long? = runCatching {
        LocalDateTime.of(
            (localTs / 10_000_000_000L).toInt(),
            ((localTs / 100_000_000L) % 100).toInt(),
            ((localTs / 1_000_000L) % 100).toInt(),
            ((localTs / 10_000L) % 100).toInt(),
            ((localTs / 100L) % 100).toInt(),
            (localTs % 100).toInt(),
        ).atOwn(zone).toInstant().toEpochMilli()
    }.getOrNull()
}
