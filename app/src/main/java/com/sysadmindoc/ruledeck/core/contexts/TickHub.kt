package com.sysadmindoc.ruledeck.core.contexts

import com.sysadmindoc.ruledeck.core.engine.EngineHeartbeat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.io.Closeable

/**
 * The one clock of the engine.
 *
 * Until 1.7.5 every event condition of every profile ran a loop of its own that woke once a second
 * to see whether the minute had changed — sixty loops on 白い熊's phone, of which thirteen wait for a
 * minute and one for a second. Here one loop serves them all. It sleeps to the next full minute
 * (looking up now and then, so that a phone that slept through the boundary notices soon after it
 * wakes), and wakes every second only while a condition that wants seconds is subscribed. The
 * minute alarm can [nudge] it, so a phone woken by that alarm ticks at once.
 *
 * The loop runs while anything [hold]s it: every event condition does, whatever it waits for, so
 * that [EngineHeartbeat] is marked every minute in a workspace without a single time condition.
 */
object TickHub {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val holds = MutableStateFlow(0)
    private val secondWanters = MutableStateFlow(0)
    private val nudges = Channel<Unit>(Channel.CONFLATED)

    private val minuteFlow = MutableSharedFlow<Long>(extraBufferCapacity = 2, onBufferOverflow = BufferOverflow.DROP_OLDEST)
    private val secondFlow = MutableSharedFlow<Long>(extraBufferCapacity = 2, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    /** The time in milliseconds, once at every new minute. */
    val minutes: SharedFlow<Long> = minuteFlow.asSharedFlow()

    /** The time in milliseconds, about once a second, while anything holds [wantSeconds]. */
    val seconds: SharedFlow<Long> = secondFlow.asSharedFlow()

    init {
        scope.launch {
            holds.map { it > 0 }.distinctUntilChanged().collectLatest { held -> if (held) run() }
        }
    }

    /** Keeps the clock running until the handle is closed. */
    fun hold(): Closeable = counted(holds)

    /** Makes the clock tick every second until the handle is closed. */
    fun wantSeconds(): Closeable = counted(secondWanters).also { nudge() }

    /** Makes the clock look at the time now instead of at the end of its sleep. */
    fun nudge() { nudges.trySend(Unit) }

    private fun counted(counter: MutableStateFlow<Int>): Closeable {
        counter.update { it + 1 }
        var open = true
        return Closeable {
            synchronized(counter) {
                if (open) { open = false; counter.update { (it - 1).coerceAtLeast(0) } }
            }
        }
    }

    private suspend fun run() {
        // Seeded with the minute of the start: the first tick is the next real minute boundary.
        var lastMinute = System.currentTimeMillis() / MILLIS_PER_MINUTE
        var lastSecond = -1L
        while (true) {
            val now = System.currentTimeMillis()
            val everySecond = secondWanters.value > 0
            // A second is handed out once: a nudge inside it must not fire an interval profile twice.
            if (everySecond && now / SECOND_MS != lastSecond) {
                lastSecond = now / SECOND_MS
                secondFlow.tryEmit(now)
            }
            val minute = now / MILLIS_PER_MINUTE
            if (minute != lastMinute) {
                lastMinute = minute
                minuteFlow.tryEmit(now)
                EngineHeartbeat.markTick(now)
            }
            withTimeoutOrNull(sleepMs(now, everySecond)) { nudges.receive() }
        }
    }

    /** How long the loop may sleep at [nowMs]: to the next full second, or to the next minute but never long. */
    internal fun sleepMs(nowMs: Long, everySecond: Boolean): Long {
        if (everySecond) return SECOND_MS - nowMs % SECOND_MS + AFTER_BOUNDARY_MS
        val toNextMinute = MILLIS_PER_MINUTE - nowMs % MILLIS_PER_MINUTE
        return minOf(toNextMinute + AFTER_BOUNDARY_MS, LOOK_UP_MS)
    }

    private const val MILLIS_PER_MINUTE = 60_000L
    private const val SECOND_MS = 1_000L

    /** Past the boundary by this much, so the minute has changed when the loop looks. */
    private const val AFTER_BOUNDARY_MS = 15L

    /**
     * The longest sleep. A sleeping phone's clock for delays stands still, so a loop that slept
     * to the boundary could be most of a minute late after a wake-up that no alarm announced.
     */
    private const val LOOK_UP_MS = 5_000L
}
