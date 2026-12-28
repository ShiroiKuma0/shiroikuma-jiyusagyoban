package com.sysadmindoc.ruledeck.core.engine.variables

/**
 * Compiled patterns, kept.
 *
 * A condition `%x ~R …` or a `var.replace` step compiled its pattern anew on every run, although a
 * task's patterns are the same few texts for as long as the task exists. The newest [limit] are
 * kept; a pattern that does not compile is remembered as such, so it is not tried again each time.
 */
internal class PatternCache<K : Any, P : Any>(private val limit: Int = 256, private val compile: (K) -> P?) {
    private object Bad
    private val kept = object : LinkedHashMap<K, Any>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<K, Any>): Boolean = size > limit
    }

    @Suppress("UNCHECKED_CAST")
    fun get(key: K): P? {
        synchronized(kept) { kept[key] }?.let { return if (it === Bad) null else it as P }
        val compiled = compile(key)
        synchronized(kept) { kept[key] = compiled ?: Bad }
        return compiled
    }

    /** How many patterns are kept now. */
    fun size(): Int = synchronized(kept) { kept.size }
}
