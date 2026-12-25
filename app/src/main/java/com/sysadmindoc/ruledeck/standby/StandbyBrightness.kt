package com.sysadmindoc.ruledeck.standby

/**
 * Which brightness step of 常時表示 a reading of the light sensor belongs to, without flapping.
 *
 * [borders] are lux values; they are put in rising order here. N borders make N + 1 steps: step 0
 * is a reading at or below the first border, step N one above the last. Four borders — the `lux`
 * setting of [StandbyConfig] — give the five steps 0–4.
 *
 * The first reading picks its step directly. After that the step holds until the reading has left
 * it by a margin: to go up past a border `b` the reading must be above `b · (1 + hysteresis)`, to go
 * down past it below `b · (1 − hysteresis)`. A reading that hovers around a border therefore stays
 * in the step it was in. One reading may cross several borders, and so several steps, at once; each
 * border on the way is crossed by the same margin.
 *
 * A reading that is not a number changes nothing (and is step 0 when it is the first one).
 *
 * Not thread-safe: feed it from one thread, the sensor's.
 */
class StandbyBrightness(borders: List<Float>, private val hysteresis: Float = 0.15f) {

    private val borders: List<Float> = borders.sorted()

    /** The step last returned by [step], 0 to the number of borders; -1 while there was no reading yet. */
    var current: Int = -1
        private set

    /** The step for this reading; it becomes [current]. */
    fun step(lux: Float): Int {
        if (current < 0) {
            current = borders.count { lux > it }
            return current
        }
        val margin = hysteresis.coerceAtLeast(0f)
        var step = current
        while (step < borders.size && lux > borders[step] * (1f + margin)) step++
        if (step == current) {
            while (step > 0 && lux < borders[step - 1] * (1f - margin)) step--
        }
        current = step
        return step
    }
}
