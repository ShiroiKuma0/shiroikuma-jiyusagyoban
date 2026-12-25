package com.sysadmindoc.ruledeck.standby

import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * The colour a notification gets on the clock.
 *
 * 通知明滅 gives every app a colour chosen for an edge flash at full brightness; several are dark on
 * purpose (`#006000`, `#003000`, `#8A0303`). On the clock, at a backlight of a few percent and in thin
 * lines, such a colour cannot be seen (白い熊, 2026-12-25: “practically invisible”). So here:
 *
 *  1. every colour is raised to full strength with its hue kept — the strongest channel becomes 255;
 *  2. a colour that is still **weak** — the eye sees it at less than [WEAK] of the clock's yellow —
 *     is lifted towards white until it reaches [FLOOR] of the yellow, and is marked as weak: the
 *     clock then draws it with more ink (sender filled, text bold, the whole notification bigger),
 *     because a thin line in red does not carry however pale it is made.
 *
 * Nothing is ever brighter than the yellow of the clock's own text, apart from white itself.
 * Pure Kotlin: colours are `0xRRGGBB` integers (an alpha byte is ignored and returned opaque).
 */
object StandbyTint {

    class Tint(val color: Int, val weak: Boolean)

    /** Below this share of the yellow's brightness a colour gets the heavy form. */
    const val WEAK = 0.70f

    /** A weak colour is lifted to at least this share of the yellow's brightness. */
    const val FLOOR = 0.50f

    private const val YELLOW = 0.2126 + 0.7152

    fun of(color: Int): Tint {
        var r = (color shr 16 and 0xFF).toDouble()
        var g = (color shr 8 and 0xFF).toDouble()
        var b = (color and 0xFF).toDouble()
        val most = maxOf(r, g, b)
        if (most <= 0.0) return Tint(opaque(255.0, 255.0, 0.0), false)   // black: the clock's own yellow
        r = r * 255.0 / most
        g = g * 255.0 / most
        b = b * 255.0 / most
        val weak = share(r, g, b) < WEAK
        if (share(r, g, b) < FLOOR) {
            var low = 0.0
            var high = 1.0
            repeat(24) {
                val t = (low + high) / 2.0
                if (share(r + (255.0 - r) * t, g + (255.0 - g) * t, b + (255.0 - b) * t) < FLOOR) low = t else high = t
            }
            r += (255.0 - r) * high
            g += (255.0 - g) * high
            b += (255.0 - b) * high
        }
        return Tint(opaque(r, g, b), weak)
    }

    /** How bright the eye sees the colour, as a share of the clock's yellow (`#FFFF00` = 1). */
    fun share(color: Int): Float =
        share((color shr 16 and 0xFF).toDouble(), (color shr 8 and 0xFF).toDouble(), (color and 0xFF).toDouble()).toFloat()

    private fun share(r: Double, g: Double, b: Double): Double =
        (0.2126 * linear(r) + 0.7152 * linear(g) + 0.0722 * linear(b)) / YELLOW

    private fun linear(channel: Double): Double = (channel / 255.0).pow(2.2)

    private fun opaque(r: Double, g: Double, b: Double): Int =
        (0xFF shl 24) or (r.roundToInt().coerceIn(0, 255) shl 16) or (g.roundToInt().coerceIn(0, 255) shl 8) or b.roundToInt().coerceIn(0, 255)
}
