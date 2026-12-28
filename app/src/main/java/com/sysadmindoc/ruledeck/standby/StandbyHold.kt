package com.sysadmindoc.ruledeck.standby

/**
 * What waits while 常時表示, the always-on clock, stands — and is done once when it leaves.
 *
 * The screen counts as on under the clock, so everything that draws for the home screen went on
 * drawing behind it. Work that only somebody looking at the home screen can see is put aside here
 * instead: one piece per [key], the newest one, run when the clock leaves.
 *
 * No Android in here: the controller says when the clock comes and goes.
 */
object StandbyHold {
    private val waiting = LinkedHashMap<String, () -> Unit>()
    private val listeners = java.util.concurrent.CopyOnWriteArrayList<(Boolean) -> Unit>()

    /** True while the clock stands. */
    @Volatile
    var up = false
        private set

    fun enter() {
        synchronized(waiting) { up = true }
        listeners.forEach { runCatching { it(true) } }
    }

    /**
     * [listener] hears when the clock comes (true) and when it has left (false), on the thread that
     * says so — for what has to stop working under the clock, not merely wait. Close to end it.
     */
    fun listen(listener: (Boolean) -> Unit): AutoCloseable {
        listeners += listener
        return AutoCloseable { listeners -= listener }
    }

    /**
     * Puts [work] aside when the clock stands, and says so. False: the clock is not up, and the
     * caller does the work itself, now.
     */
    fun putAside(key: String, work: () -> Unit): Boolean = synchronized(waiting) {
        if (!up) return false
        waiting[key] = work
        true
    }

    /** The clock has left: what was put aside, in the order it first came, for the caller to run. */
    fun leave(): List<() -> Unit> {
        val out = synchronized(waiting) {
            val was = up
            up = false
            val work = waiting.values.toList()
            waiting.clear()
            was to work
        }
        if (out.first) listeners.forEach { runCatching { it(false) } }
        return out.second
    }
}
