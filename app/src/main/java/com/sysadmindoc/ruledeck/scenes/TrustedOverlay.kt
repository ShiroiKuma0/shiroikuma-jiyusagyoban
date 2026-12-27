package com.sysadmindoc.ruledeck.scenes

/**
 * Which scenes are shown through the accessibility service, as a TYPE_ACCESSIBILITY_OVERLAY, when it runs.
 *
 * An app may hide every plain overlay while it is in front (`setHideOverlayWindows`, Android 12): 白い熊
 * 考直 does, against faked taps on its firewall. Only trusted windows stay. The six side strips were plain
 * ones, so the screenshot swipe, Back and both panels were gone there, while the bottom strips, trusted
 * already for another reason, went on working (白い熊, 2026-12-27).
 */
internal object TrustedOverlay {
    fun wanted(
        modal: Boolean,
        passThrough: Boolean,
        widthFraction: Float,
        heightFraction: Float,
        absolute: Boolean,
        dismissOnOutside: Boolean,
    ): Boolean = when {
        // The bottom strips, which must win the system's own gesture, and what taps go through.
        widthFraction > 0f || passThrough -> true
        // A dialog may need the keyboard and is opened from a task, not by a swipe in another app.
        modal -> false
        // The side strips; a card put beside something on screen; a panel that a touch outside closes.
        else -> heightFraction > 0f || absolute || dismissOnOutside
    }
}
