package com.sysadmindoc.ruledeck.core.diagnostics

/**
 * What was seen of the main thread during one standstill, a look every quarter of a second, summed up in
 * a few lines (白い熊, 2026-12-27). One stack said where the thread stood at one moment, and not whether it
 * was working, waiting for something, or kept from a processor core. Without Android, so it is tested.
 */
internal class StallRecord(private val start: Look) {

    /**
     * One look. [ranMs] and [queuedMs] are the kernel's running totals for the main thread: time on a core,
     * and time ready to run without getting one. [core] and [mhz] are where it ran and how fast that is.
     */
    data class Look(
        val atMs: Long,
        val ranMs: Long?,
        val queuedMs: Long?,
        val core: Int? = null,
        val mhz: Int? = null,
        val heat: Int? = null,
        val collections: Long? = null,
        val collectionMs: Long? = null,
        val stack: List<String> = emptyList(),
    )

    private val looks = ArrayList<Look>()

    fun add(look: Look) {
        if (looks.size < MAX_LOOKS) looks += look
    }

    fun summary(end: Look, scenes: List<SceneLoad.Load>): String = buildString {
        val whole = (end.atMs - start.atMs).coerceAtLeast(0)
        val ran = since(start.ranMs, end.ranMs)
        val queued = since(start.queuedMs, end.queuedMs)
        append("  seen for $whole ms")
        if (ran != null && queued != null) {
            append(": worked $ran ms, waited for a core $queued ms, slept ${(whole - ran - queued).coerceAtLeast(0)} ms")
        }
        val cores = looks.mapNotNull { it.core }.groupingBy { it }.eachCount().entries.sortedByDescending { it.value }
        if (cores.isNotEmpty()) append("\n  cores: ").append(cores.joinToString(", ") { "${it.key} (${it.value}×)" })
        val speeds = looks.mapNotNull { it.mhz }
        if (speeds.isNotEmpty()) append("\n  speed: ${speeds.min()}–${speeds.max()} MHz")
        end.heat?.let { append("\n  heat level: $it") }
        val collections = since(start.collections, end.collections)
        if (collections != null) append("\n  memory collections: $collections, ${since(start.collectionMs, end.collectionMs) ?: 0} ms")
        scenes.filter { it.passes > 0 }.sortedByDescending { it.ms }.take(MAX_SCENES).forEach {
            append("\n  scene ${it.name}: laid out ${it.passes}×, ${it.ms} ms")
        }
        looks.filter { it.stack.isNotEmpty() }.groupingBy { it.stack.take(INNERMOST) }.eachCount()
            .entries.sortedByDescending { it.value }.take(MAX_PLACES).forEach { (frames, times) ->
                append("\n  $times of ${looks.size} looks:")
                frames.forEach { append("\n    at ").append(it) }
            }
    }

    private fun since(from: Long?, to: Long?): Long? = if (from == null || to == null) null else (to - from).coerceAtLeast(0)

    companion object {
        private const val MAX_LOOKS = 240
        private const val MAX_SCENES = 6
        private const val MAX_PLACES = 5
        private const val INNERMOST = 8

        /** `schedstat`: nanoseconds on a core, nanoseconds in the queue, number of turns. */
        fun schedstat(text: String): Pair<Long, Long>? {
            val parts = text.trim().split(' ')
            val ran = parts.getOrNull(0)?.toLongOrNull() ?: return null
            val queued = parts.getOrNull(1)?.toLongOrNull() ?: return null
            return ran / 1_000_000 to queued / 1_000_000
        }

        /** The core a thread ran on last: field 39 of `stat`, counted behind the name, which may hold spaces. */
        fun lastCore(stat: String): Int? = stat.substringAfterLast(')').trim().split(' ').getOrNull(36)?.toIntOrNull()
    }
}

/** How often each scene on the screen was laid out and how long that took, since the last [reset]. */
object SceneLoad {
    data class Load(val name: String, val passes: Int, val ms: Long)

    private class Sum { var passes = 0; var ns = 0L }

    private val sums = LinkedHashMap<String, Sum>()

    @Synchronized
    fun add(name: String, ns: Long) {
        sums.getOrPut(name) { Sum() }.apply { passes++; this.ns += ns }
    }

    @Synchronized
    fun reset() = sums.clear()

    @Synchronized
    fun loads(): List<Load> = sums.map { (name, sum) -> Load(name, sum.passes, sum.ns / 1_000_000) }
}
