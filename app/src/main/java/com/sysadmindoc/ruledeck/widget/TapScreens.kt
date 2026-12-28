package com.sysadmindoc.ruledeck.widget

import java.util.concurrent.atomic.AtomicInteger

/**
 * The see-through screen behind a tap on a shortcut or a widget (`TaskRunActivity`) is a window of
 * this app, and it holds the focus while the task runs — but nobody opened this app. Counted as
 * “the app in front”, it made every such tap two changes of app: to this app, and back to where
 * the tap came from. Each change runs every task that follows the app in front (four of them on
 * 白い熊's phone), and `%APP_PACKAGE` named this app to a task that asked where it was started.
 *
 * Measured on 2026-12-28: seven of nine shortcut taps were followed by such a change within half a
 * second — among them the shortcut that locks the phone, whose change arrived just before the
 * always-on clock, so that the profiles held back under the clock ran once more.
 *
 * The app in front is read in three places, and each needs the rule: the focused window (which
 * has no class name — [passesForFront]), a window event taken by its class name when no
 * application window holds the focus, and the system's usage record, which names the screen that
 * was resumed last (both [isTapScreen]). The last two were missed in `1.7.6+003`: the shortcut that
 * locks the phone leaves no focused window and no later screen, so its own screen was still
 * reported, 0.4 s after each of three taps.
 */
object TapScreens {
    private val up = AtomicInteger(0)

    /** A tap's screen has been created. */
    fun entered() {
        up.incrementAndGet()
    }

    /** A tap's screen has been destroyed. */
    fun left() {
        up.updateAndGet { if (it > 0) it - 1 else 0 }
    }

    /** Is a tap's screen up at this moment? */
    val anyUp: Boolean get() = up.get() > 0

    /**
     * May [pkg], the owner of the focused window, be taken for the app in front? Not this app
     * ([own]) while a tap's screen is up: what is in front then is what was in front before.
     */
    fun passesForFront(pkg: String, own: String): Boolean = !(pkg == own && anyUp)

    /** Is [className] of [pkg] the screen of a tap — whether it is still up or not? */
    fun isTapScreen(pkg: String, className: String?, own: String): Boolean = pkg == own && className == TAP_SCREEN

    /** `TaskRunActivity`, by its stored name: the manifest and every pinned shortcut hold it. */
    const val TAP_SCREEN = "com.opentasker.widget.TaskRunActivity"
}
