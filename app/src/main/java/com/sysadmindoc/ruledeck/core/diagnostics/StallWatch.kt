package com.sysadmindoc.ruledeck.core.diagnostics

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.os.Debug
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.Process
import android.os.SystemClock
import java.io.File

/**
 * The main thread caught standing still — the record behind the Diagnostics switch “Main thread
 * stalls” (白い熊, 2026-12-15).
 *
 * The system's “isn't responding” dialog came after a change of the app's language, and the phone
 * kept nothing of it: EMUI drops the contents of every hang report, and the system's trace
 * directory needs root. So the app watches its own main thread. A thread of its own posts a tick to
 * the main thread every second; when a tick has waited [STALL_MS], the main thread's stack is
 * written into the record with the screen in front, again every [REPEAT_MS] while it stays stuck.
 * Every pause of [SHORT_MS] or more gets a summary when it is over: whether the thread worked, waited
 * for a core or slept, how fast the cores ran, which scenes were laid out and where it stood
 * ([StallRecord]).
 *
 * Costs nothing while the switch is off: the thread looks at the switch every few seconds and
 * otherwise sleeps.
 */
object StallWatch {

    private const val TICK_MS = 1_000L
    private const val STALL_MS = 4_000L
    private const val REPEAT_MS = 10_000L

    /** From here on a pause is written down, with what was seen during it. */
    private const val SHORT_MS = 1_500L
    private const val LOOK_MS = 250L

    @Volatile private var started = false
    @Volatile private var lastTick = SystemClock.uptimeMillis()
    @Volatile private var front: String = "none"

    private val gate = Object()
    private const val OFF_WAIT_MS = 600_000L

    /** The switch was turned on: start watching now. */
    fun wake() = synchronized(gate) { gate.notifyAll() }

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
            while (true) {
                if (!Diag.isOn(app, Diag.Kind.STALLS)) {
                    // Switched off, the thread waits to be told ([wake]) instead of waking up to
                    // look at the switch; the long wait is only a safeguard for a switch set by
                    // something other than the Diagnostics page, such as an import.
                    runCatching { synchronized(gate) { gate.wait(OFF_WAIT_MS) } }
                    lastTick = SystemClock.uptimeMillis()
                    continue
                }
                SceneLoad.reset()
                val posted = SystemClock.uptimeMillis()
                main.post(tick)
                runCatching { Thread.sleep(TICK_MS) }
                if (lastTick < posted) follow(app, posted)
            }
        }.apply { name = "stall-watch"; isDaemon = true; priority = Thread.MAX_PRIORITY }.start()
    }

    /** The tick posted at [posted] has not run: look at the main thread until it does, then sum it up. */
    private fun follow(app: Application, posted: Long) {
        val record = StallRecord(look(app, stack = false))
        var written = 0L
        while (lastTick < posted) {
            record.add(look(app, stack = true))
            val now = SystemClock.uptimeMillis()
            if (now - posted >= STALL_MS && (written == 0L || now - written >= REPEAT_MS)) {
                written = now
                Diag.line(app, Diag.Kind.STALLS, "main thread stuck ${(now - posted) / 1000} s, in front: $front\n" + mainStack())
            }
            runCatching { Thread.sleep(LOOK_MS) }
        }
        val held = lastTick - posted
        if (held < SHORT_MS) return
        Diag.line(
            app, Diag.Kind.STALLS,
            "main thread moving again after $held ms, in front: $front\n" + record.summary(look(app, stack = false), SceneLoad.loads()),
        )
    }

    private fun look(app: Context, stack: Boolean): StallRecord.Look {
        val task = "/proc/self/task/${Process.myPid()}"
        val times = read("$task/schedstat")?.let(StallRecord::schedstat)
        val core = read("$task/stat")?.let(StallRecord::lastCore)
        return StallRecord.Look(
            atMs = SystemClock.uptimeMillis(),
            ranMs = times?.first,
            queuedMs = times?.second,
            core = core,
            mhz = core?.let { read("/sys/devices/system/cpu/cpu$it/cpufreq/scaling_cur_freq") }?.trim()?.toIntOrNull()?.div(1000),
            heat = if (Build.VERSION.SDK_INT >= 29) runCatching { app.getSystemService(PowerManager::class.java).currentThermalStatus }.getOrNull() else null,
            collections = Debug.getRuntimeStat("art.gc.gc-count")?.toLongOrNull(),
            collectionMs = Debug.getRuntimeStat("art.gc.gc-time")?.toLongOrNull(),
            stack = if (stack) Looper.getMainLooper().thread.stackTrace.map { it.toString() } else emptyList(),
        )
    }

    private fun read(path: String): String? = runCatching { File(path).readText() }.getOrNull()

    private fun mainStack(): String =
        Looper.getMainLooper().thread.stackTrace.joinToString("\n") { "    at $it" }
}
