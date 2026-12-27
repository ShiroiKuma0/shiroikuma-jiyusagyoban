package com.sysadmindoc.ruledeck.core.shot

/** What tapping, drawing and pulling an end make of the highlights. The one touched last stands last. */
object ShotMarks {
    /** Puts [range] in, in place of [instead]; it takes in whatever else it overlaps. */
    fun place(marks: List<IntRange>, range: IntRange, instead: IntRange? = null): List<IntRange> {
        val others = marks.filter { it != instead }
        val met = others.filter { it.first <= range.last && range.first <= it.last }
        val whole = minOf(range.first, met.minOfOrNull { it.first } ?: range.first)..maxOf(range.last, met.maxOfOrNull { it.last } ?: range.last)
        return others - met.toSet() + listOf(whole)
    }

    /**
     * A finger drawn from the word [first] to the word [last]. Begun inside a highlight it narrows that
     * one to the words drawn over, so that part of a sentence can be kept after a tap took all of it.
     */
    fun draw(marks: List<IntRange>, first: Int, last: Int): List<IntRange> =
        place(marks, minOf(first, last)..maxOf(first, last), instead = marks.firstOrNull { first in it })

    /** One end of [mark] pulled to the word [unit]; at least one word stays. */
    fun pull(mark: IntRange, start: Boolean, unit: Int): IntRange =
        if (start) minOf(unit, mark.last)..mark.last else mark.first..maxOf(unit, mark.first)
}
