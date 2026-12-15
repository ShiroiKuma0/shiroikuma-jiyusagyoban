package com.sysadmindoc.ruledeck.core.diagnostics

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock

/**
 * The main thread caught standing still — the record behind the Diagnostics switch “Main thread
 * stalls” (白い熊, 2026-12-15).
 *
 * The system's “isn't responding” dialog came after a change of the app's language, and the phone
 * kept nothing of it: EMUI drops the contents of every hang report, and the system's trace
 * directory needs root. So the app watches its own main thread. A thread of its own posts a tick to
 * the main thread every second; when a tick has waited [STALL_MS], the main thread's stack is
 * written into the record with the screen in front, again every [REPEAT_MS] while it stays stuck,
 * and one line with the whole length when it moves again.
 *
 * Costs nothing while the switch is off: the thread looks at the switch every few seconds and
 * otherwise sleeps.
 */
object StallWatch {

    private const val TICK_MS = 1_000L
    private const val STALL_MS = 4_000L
    private const val REPEAT_MS = 10_000L
    private const val OFF_SLEEP_MS = 5_000L

    @Volatile private var started = false
    @Volatile private var lastTick = SystemClock.uptimeMillis()
    @Volatile private var front: String = "none"

    /** Called once from the main process's start. */
    fun start(context: Context) {
        if (started) return
        started = true
        val app = context.applicationContext as? Application ?: return
        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            override fun onActivityResumed(activity: Activity) { front = activity.javaClass.simpleName }
            override fun onActivityPaused(activity: Activity) {
                if (front == activity.javaClass.simpleName) front = "${activity.javaClass.simpleName} (pausing)"
            }
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
        val main = Handler(Looper.getMainLooper())
        val tick = Runnable { lastTick = SystemClock.uptimeMillis() }
        Thread {
            var stalledSince = 0L
            var lastWritten = 0L
            while (true) {
                if (!Diag.isOn(app, Diag.Kind.STALLS)) {
                    stalledSince = 0L
                    runCatching { Thread.sleep(OFF_SLEEP_MS) }
                    lastTick = SystemClock.uptimeMillis()
                    continue
                }
                main.post(tick)
                runCatching { Thread.sleep(TICK_MS) }
                val now = SystemClock.uptimeMillis()
                val waited = now - lastTick
                if (waited >= STALL_MS) {
                    if (stalledSince == 0L) stalledSince = lastTick
                    if (lastWritten == 0L || now - lastWritten >= REPEAT_MS) {
                        lastWritten = now
                        Diag.line(app, Diag.Kind.STALLS, "main thread stuck ${waited / 1000} s, in front: $front\n" + mainStack())
                    }
                } else if (stalledSince != 0L) {
                    Diag.line(app, Diag.Kind.STALLS, "main thread moving again after ${(lastTick - stalledSince) / 1000} s")
                    stalledSince = 0L
                    lastWritten = 0L
                }
            }
        }.apply { name = "stall-watch"; isDaemon = true; priority = Thread.MAX_PRIORITY }.start()
    }

    private fun mainStack(): String =
        Looper.getMainLooper().thread.stackTrace.joinToString("\n") { "    at $it" }
}
