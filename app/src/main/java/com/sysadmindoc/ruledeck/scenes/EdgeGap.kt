package com.sysadmindoc.ruledeck.scenes

import com.sysadmindoc.ruledeck.core.model.Scene
import com.sysadmindoc.ruledeck.core.scenes.SceneLanguage

/** A rectangle in pixels; [right] and [bottom] lie just outside it. */
internal data class Box(val left: Int, val top: Int, val right: Int, val bottom: Int) {
    val width: Int get() = right - left
    val height: Int get() = bottom - top
    val isEmpty: Boolean get() = right <= left || bottom <= top

    fun intersect(other: Box): Box? =
        Box(maxOf(left, other.left), maxOf(top, other.top), minOf(right, other.right), minOf(bottom, other.bottom))
            .takeIf { !it.isEmpty }

    fun shifted(dx: Int, dy: Int): Box = Box(left + dx, top + dy, right + dx, bottom + dy)

    /** What is left of this rectangle with [hole] taken out: the bands above and below, then the sides. */
    fun minus(hole: Box): List<Box> {
        val cut = intersect(hole) ?: return listOf(this)
        return listOf(
            Box(left, top, right, cut.top),
            Box(left, cut.bottom, right, bottom),
            Box(left, cut.top, cut.left, cut.bottom),
            Box(cut.right, cut.top, right, cut.bottom),
        ).filter { !it.isEmpty }
    }
}

/**
 * The gaps in the side strips, for the scroll bar grip of the app in front.
 *
 * The edge strips of 画面操作 lie over the outer 12 dp of the screen and take every touch there, so a
 * grip that an app draws flush with the edge could not be grabbed: a drag down on it was the
 * screenshot swipe (白い熊 記事, 2026-12-31). The app says where its grip is, and the strips leave
 * that piece to it. Everywhere else the strips are as they were.
 *
 * A gap never outlives its reason:
 * - it counts only while the app that announced it is the one in front;
 * - once that app was in front and another one is, it is forgotten — the app says “none” itself when
 *   its window leaves, this is for an app that died before it could;
 * - announced before the system named the app as the one in front, it waits for that, [pendingMs]
 *   at most;
 * - it belongs to the screen it was measured on: after a fold, an unfold or a turn it is forgotten;
 * - it is small — [MAX_WIDE_DP] from the edge, [MAX_LONG_DP] along it — so that a wrong
 *   announcement cannot make a strip blind.
 *
 * Not safe for several threads: the overlay manager calls it on the main thread only.
 */
internal class EdgeGapBook(private val pendingMs: Long = PENDING_MS) {
    private class Gap(val owner: String, val box: Box, val screenWide: Int, val screenTall: Int, val at: Long, var wasInFront: Boolean)

    private val gaps = HashMap<String, Gap>()

    /** The app in front, as far as it is known. */
    var front: String? = null
        private set

    val isEmpty: Boolean get() = gaps.isEmpty()

    /**
     * [owner] says where its grip is on [edge], or with a null [box] that there is none any more.
     * True when the gap that counts may have changed.
     */
    fun announce(owner: String, edge: String, box: Box?, screenWide: Int, screenTall: Int, density: Float, now: Long): Boolean {
        if (edge !in EDGES) return false
        val there = gaps[edge]
        val fits = box != null && fits(edge, box, screenWide, density)
        if (!fits) {
            // “None”, or a rectangle that is no grip: only what this app announced is taken back.
            if (there?.owner != owner) return false
            gaps.remove(edge)
            return true
        }
        // An app that is not in front does not take the gap of the one that is.
        if (there != null && there.owner != owner && there.owner == front) return false
        gaps[edge] = Gap(owner, box!!, screenWide, screenTall, now, wasInFront = owner == front)
        return true
    }

    /** The system names [pkg] as the app in front. True when the gap that counts may have changed. */
    fun front(pkg: String, now: Long): Boolean {
        if (pkg == front) return false
        front = pkg
        var changed = false
        val each = gaps.entries.iterator()
        while (each.hasNext()) {
            val gap = each.next().value
            val waitedTooLong = !gap.wasInFront && now - gap.at > pendingMs
            when {
                gap.owner == pkg && !waitedTooLong -> { gap.wasInFront = true; changed = true }
                gap.wasInFront || waitedTooLong -> { each.remove(); changed = true }
            }
        }
        return changed
    }

    /** The screen is [wide] × [tall] now: what was measured on another one is forgotten. */
    fun screen(wide: Int, tall: Int): Boolean =
        gaps.values.removeAll { it.screenWide != wide || it.screenTall != tall }

    fun clear(): Boolean {
        if (gaps.isEmpty()) return false
        gaps.clear()
        return true
    }

    /** The gap that counts on [edge] right now, in screen pixels. */
    fun effective(edge: String): Box? = gaps[edge]?.takeIf { it.owner == front }?.box

    /** Whether [owner] may hand a swipe on [edge] back: it is in front, or the gap there is its own. */
    fun mayAct(owner: String, edge: String): Boolean = owner == front || gaps[edge]?.owner == owner

    private fun fits(edge: String, box: Box, screenWide: Int, density: Float): Boolean {
        if (box.isEmpty || box.height > MAX_LONG_DP * density) return false
        val reach = (MAX_WIDE_DP * density).toInt()
        return when (edge) {
            RIGHT -> box.left >= screenWide - reach && box.right >= screenWide - 1
            else -> box.left <= 1 && box.right <= reach
        }
    }

    companion object {
        const val RIGHT = "right"
        const val LEFT = "left"

        /** The edges with side strips. The bottom strips also hold off the system's gesture and get no gap. */
        val EDGES = setOf(RIGHT, LEFT)
        const val MAX_WIDE_DP = 40
        const val MAX_LONG_DP = 140
        const val PENDING_MS = 5_000L

        /** The gesture key of a short swipe in [direction], as a strip's button carries it. */
        fun swipeKey(direction: String): String? = when (direction.trim().lowercase()) {
            "left" -> "swipeLeft"
            "right" -> "swipeRight"
            "up" -> "swipeUp"
            "down" -> "swipeDown"
            else -> null
        }
    }
}

/** What the buttons of a strip have bound. */
internal object StripBindings {
    /** Every gesture key of a button's settings; a tap and a hold are columns of the element. */
    val KEYS = setOf(
        "swipeUp", "swipeDown", "swipeLeft", "swipeRight",
        "longSwipeUp", "longSwipeDown", "longSwipeLeft", "longSwipeRight", "swipeUpRight", "swipeUpLeft",
        "doubleTap", "moveDebug",
    )

    private val shown: (Map<String, String>) -> Map<String, String> = { SceneLanguage.config(it) }

    /**
     * Whether [scene] has no gesture bound at all. Such a side strip does nothing, yet its window took
     * every touch in its third of the edge away from the app below (右上, 左上 and 左下 of 画面操作).
     */
    fun none(scene: Scene, config: (Map<String, String>) -> Map<String, String> = shown): Boolean =
        scene.elements.none { element ->
            element.tapTaskId != null || element.tapTaskName.isNotBlank() ||
                element.longPressTaskId != null || element.longPressTaskName.isNotBlank() ||
                config(element.config).any { (key, value) -> key in KEYS && value.isNotBlank() }
        }

    /** The task [scene] runs for the gesture [key], or null when it has none bound. */
    fun task(scene: Scene, key: String, config: (Map<String, String>) -> Map<String, String> = shown): String? =
        scene.elements.firstNotNullOfOrNull { element -> config(element.config)[key]?.trim()?.takeIf { it.isNotEmpty() } }
}
