package com.sysadmindoc.ruledeck.standby

/**
 * Where the clock's parts stand in a given minute — the burn-in protection of 常時表示.
 *
 * The picture consists of up to three groups (date, time, battery) stacked along the screen's long
 * side. Nearly all of the light comes from the heavy glyphs of the time, so what protects the panel
 * is that no pixel stays lit for long: the groups take a new place at every move, in small steps
 * along paths that cover the whole free area, and the size breathes a little.
 *
 * Everything here is a pure function of the minute, so the same minute always gives the same place:
 * a redraw in between (a fold, a notification) does not make the picture jump, and a night's record
 * can be replayed.
 */
object StandbyShift {

    const val DATE = 0
    const val TIME = 1
    const val BATTERY = 2

    /**
     * @property order the groups along the main axis, first to last ([DATE], [TIME], [BATTERY]).
     * @property slack how the free length is shared out before, between and after the groups (four
     *   parts; with fewer groups the first parts are used).
     * @property cross where each group of [order] stands across the main axis, 0 = one edge, 1 = the
     *   other. With [together] only the first value counts and moves all groups as one block.
     * @property together the groups keep their places relative to each other.
     * @property scale the size of everything, 1 = as set.
     * @property inset how far the notification frame stands in from the edge, 0..1 of its own width.
     */
    class Place(
        val order: List<Int>,
        val slack: FloatArray,
        val cross: FloatArray,
        val together: Boolean,
        val scale: Float,
        val inset: Float,
    )

    /** The orders 白い熊 accepted on 2026-12-24 (sheet “moving groups”, 1.1–1.4). */
    private val ORDERS = listOf(
        listOf(DATE, TIME, BATTERY),
        listOf(TIME, DATE, BATTERY),
        listOf(BATTERY, DATE, TIME),
    )

    /** Centred, nothing moves: also what a preview shows. */
    val STILL = Place(ORDERS[0], floatArrayOf(1f, 1f, 1f, 1f), floatArrayOf(0.5f, 0.5f, 0.5f), true, 1f, 0f)

    /**
     * @param mode [StandbyConfig.SHIFT_OFF], [StandbyConfig.SHIFT_BLOCK] or [StandbyConfig.SHIFT_GROUPS].
     * @param move the number of the move: minutes since the epoch divided by the minutes between moves.
     * @param hour hours since the epoch — the order of the groups changes with it.
     */
    fun place(mode: String, move: Long, hour: Long): Place = when (mode) {
        StandbyConfig.SHIFT_BLOCK -> {
            // The block as it is on the mock-up, half of the free length kept between the groups; the
            // other half is the way it travels, there and back in 61 moves, sideways in 13. The
            // periods share no factor with 60, so no minute text keeps a place of its own.
            val along = wave(move, 61)
            Place(
                order = ORDERS[0],
                slack = floatArrayOf(0.5f * along, 0.25f, 0.25f, 0.5f * (1f - along)),
                cross = floatArrayOf(wave(move, 13), 0.5f, 0.5f),
                together = true,
                scale = 1f - 0.10f * wave(move, 37),
                inset = wave(move, 7),
            )
        }
        StandbyConfig.SHIFT_GROUPS -> Place(
            order = ORDERS[Math.floorMod(hour, ORDERS.size.toLong()).toInt()],
            slack = floatArrayOf(
                0.15f + wave(move, 61), 0.15f + wave(move + 11, 43),
                0.15f + wave(move + 5, 29), 0.15f + wave(move + 23, 53),
            ),
            cross = floatArrayOf(wave(move, 13), wave(move + 4, 17), wave(move + 9, 23)),
            together = false,
            scale = 1f - 0.10f * wave(move, 37),
            inset = wave(move, 7),
        )
        else -> STILL
    }

    // ---- every part on its own (白い熊, 2026-12-25) -------------------------------------------------

    const val LEVEL = 3
    const val NOTICE = 4

    /**
     * A part of the picture before it is placed: its size at full scale, and how far it may shrink —
     * 0.25 means anything between three quarters of that size and the whole.
     */
    class Part(val id: Int, val width: Float, val height: Float, val breathe: Float)

    /** Where a part stands: its top left corner on the screen, and its scale. */
    class Spot(val id: Int, val x: Float, val y: Float, val scale: Float)

    /**
     * How many columns of parts a screen of [w] × [h] holds: one on the folded cover, two on the
     * half and on the fully unfolded screen — there the time gets half of the width, as it had in
     * the fixed layout. A part is sized from the width of one column.
     */
    fun columns(w: Float, h: Float): Int = Math.round(w / h / 0.6f).coerceAtLeast(1)

    /**
     * Every part on its own: at each move the parts are dealt out anew — which column, in which
     * order from top to bottom, how large, how far from each other and from the sides. Nothing keeps
     * a line or a column of its own, so over a night the light is spread over the whole screen
     * (simulated on the night of 2026-12-24: the longest-lit pixel falls from 471 to about 60 of 549
     * minutes, at 2.5 times the mean).
     *
     * The parts go right up to the screen's edges; only the rounded corners are kept clear, by
     * [clearOfCorners], once the real sizes are known. A column too full for the height makes its
     * parts smaller together.
     *
     * @param gap the least distance between two parts of a column.
     */
    fun scatter(move: Long, w: Float, h: Float, parts: List<Part>, gap: Float): List<Spot> {
        if (parts.isEmpty() || w <= 0f || h <= 0f) return emptyList()
        val random = java.util.Random(move * 6364136223846793005L + 1442695040888963407L)
        val count = columns(w, h)
        val columnWidth = w / count
        val scales = HashMap<Int, Float>()
        val columns = List(count) { ArrayList<Part>() }
        val used = FloatArray(count)
        for (part in parts.shuffled(random)) {
            val scale = 1f - part.breathe.coerceIn(0f, 0.9f) * random.nextFloat()
            scales[part.id] = scale
            val length = part.height * scale + gap
            val fitting = (0 until count).filter { used[it] + length <= h + gap }
            val emptiest = (0 until count).minByOrNull { used[it] } ?: 0
            // Half of the time the emptiest column, otherwise any that has the room.
            val column = when {
                fitting.isEmpty() -> emptiest
                random.nextBoolean() -> emptiest
                else -> fitting[random.nextInt(fitting.size)]
            }
            columns[column] += part
            used[column] += length
        }
        val spots = ArrayList<Spot>()
        columns.forEachIndexed { index, column ->
            if (column.isEmpty()) return@forEachIndexed
            val gaps = gap * (column.size - 1)
            val wanted = column.sumOf { (it.height * scales.getValue(it.id)).toDouble() }.toFloat()
            val squeeze = if (wanted + gaps > h) ((h - gaps) / wanted).coerceIn(0.2f, 1f) else 1f
            val free = (h - gaps - wanted * squeeze).coerceAtLeast(0f)
            // The free length is cut at random; a little more of it goes to the two ends.
            val cuts = List(column.size) { val u = random.nextFloat(); 0.8f * u + 0.2f * edge(u) }.sorted()
            var y = 0f
            column.forEachIndexed { i, part ->
                val scale = scales.getValue(part.id) * squeeze
                y += free * (cuts[i] - if (i == 0) 0f else cuts[i - 1])
                val room = (columnWidth - part.width * scale).coerceAtLeast(0f)
                spots += Spot(part.id, index * columnWidth + room * edge(random.nextFloat()), y, scale)
                y += part.height * scale + gap
            }
        }
        return spots
    }

    /** Evenly spread 0..1 → 0..1 with more of it near both ends: what a wide part needs to reach the sides. */
    fun edge(u: Float): Float = ((1.0 - Math.cos(Math.PI * u.coerceIn(0f, 1f))) / 2.0).toFloat()

    /**
     * The left edge for a box of [width] × [height] at ([x], [y]) on a screen of [w] × [h] whose
     * corners are rounded with [radius]: unchanged while the box is clear of the four arcs, otherwise
     * moved in just far enough. The straight edges may be touched.
     */
    fun clearOfCorners(x: Float, y: Float, width: Float, height: Float, w: Float, h: Float, radius: Float): Float {
        val inside = x.coerceIn(0f, (w - width).coerceAtLeast(0f))
        val near = minOf(y, h - (y + height))
        if (radius <= 0f || near >= radius) return inside
        val rise = radius - near.coerceAtLeast(0f)
        val inset = radius - Math.sqrt((radius * radius - rise * rise).coerceAtLeast(0f).toDouble()).toFloat()
        return inside.coerceIn(minOf(inset, (w - width) / 2f).coerceAtLeast(0f), maxOf(w - width - inset, (w - width) / 2f).coerceAtLeast(0f))
    }

    /** A triangle wave: 0 at [move] = 0, 1 half a [period] later, 0 again after a whole one. */
    fun wave(move: Long, period: Int): Float {
        val t = Math.floorMod(move, period.toLong()).toFloat() / period
        return if (t < 0.5f) 2f * t else 2f - 2f * t
    }
}
