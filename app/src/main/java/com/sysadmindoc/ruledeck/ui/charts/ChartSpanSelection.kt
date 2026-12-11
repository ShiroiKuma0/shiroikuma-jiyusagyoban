package com.sysadmindoc.ruledeck.ui.charts

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * A marked stretch of time on a chart, and the arithmetic over it.
 *
 * The crosshair answers "what was it at 03:12". This answers the other question a chart of steps
 * provokes — "how many did that walk come to" — which the eye cannot do from bars and the fixed
 * 1h/6h/24h chips cannot express, because a walk does not start on the hour.
 *
 * ## The gesture
 *
 * Long-press then drag. On the detail screen a tap is already the crosshair and a horizontal drag is
 * already the pan, so long-press-and-drag is what is left — and `detectDragGesturesAfterLongPress`
 * claims it only once the finger has been still, which is exactly what keeps a pan and a scroll flick
 * reaching their usual handlers. It is the same gesture the dashboard uses for its crosshair, for the
 * same reason: it is the one that does not collide.
 *
 * The span **stays** after the finger lifts, like the detail screen's crosshair — you mark the walk,
 * then pinch and pan around it while the total sits there. A long-press without a drag clears it.
 */
@Stable
class SpanSelectionState {
    /** Where the drag began, in epoch millis. Null when nothing is marked. */
    var anchorMs: Long? by mutableStateOf(null)
        private set

    /** Where it has been dragged to. Null when nothing is marked. */
    var cursorMs: Long? by mutableStateOf(null)
        private set

    val active: Boolean get() = anchorMs != null && cursorMs != null

    /** The span in chronological order, regardless of which way the finger went. */
    val startMs: Long? get() = anchorMs?.let { a -> cursorMs?.let { c -> minOf(a, c) } }
    val endMs: Long? get() = anchorMs?.let { a -> cursorMs?.let { c -> maxOf(a, c) } }

    fun begin(t: Long) { anchorMs = t; cursorMs = t }
    fun clear() { anchorMs = null; cursorMs = null }

    /**
     * Set both ends outright — for nudging a span rather than drawing one.
     *
     * A finger on a six-hour chart resolves to roughly a minute per pixel at best, which is fine for
     * reading a total and useless for saying when a workout began. The mark-a-session screen needs
     * the drag for the rough shape and arrows for the edges, and both write here.
     */
    fun set(start: Long, end: Long) { anchorMs = minOf(start, end); cursorMs = maxOf(start, end) }
}
