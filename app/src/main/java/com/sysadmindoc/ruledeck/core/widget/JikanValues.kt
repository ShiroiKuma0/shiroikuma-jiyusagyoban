package com.sysadmindoc.ruledeck.core.widget

import android.content.Context
import android.net.Uri
import java.util.concurrent.Callable
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * The values 白い熊 時間 (`shiroikuma.jikan`) offers for widgets to draw, as `%JIKAN_*` variables of a
 * widget template: the key `world_1_time` of its read-only provider is `%JIKAN_WORLD_1_TIME`.
 *
 * Pull model, like the clock's `%DT_*`: the provider is asked at each render, and only by a template
 * that names such a variable. Every `%JIKAN_*` the template names comes out EMPTY when 時間 is not
 * installed, does not know the key, or does not answer — never as the literal variable name.
 *
 * The question is put on a helper thread and waited for briefly, because a widget renders on the
 * main thread and the other app may have to be started first; when the wait runs out, the values
 * of the last answer are used.
 */
object JikanValues {
    const val PREFIX = "JIKAN_"
    val URI: Uri by lazy { Uri.parse("content://shiroikuma.jikan.values") }
    private const val WAIT_MS = 1500L

    private val NAMED = Regex("%(JIKAN_[A-Z0-9_]+)")
    private val executor by lazy { Executors.newSingleThreadExecutor { r -> Thread(r, "jikan-values").apply { isDaemon = true } } }

    @Volatile private var last: Map<String, String> = emptyMap()

    /** The `JIKAN_*` variable names [raw] uses, without the `%`. */
    fun namesIn(raw: String): Set<String> = NAMED.findAll(raw).map { it.groupValues[1] }.toSet()

    /** `world_1_time` → `JIKAN_WORLD_1_TIME`; null for a key that cannot be a variable name. */
    fun variableFor(key: String): String? {
        val k = key.trim()
        if (k.isEmpty() || !k.all { it.isLetterOrDigit() && it.code < 128 || it == '_' }) return null
        return PREFIX + k.uppercase()
    }

    /** What to set for [raw]: every named variable, empty unless [rows] (provider key → value) has it. */
    fun variablesFor(raw: String, rows: Map<String, String>): Map<String, String> {
        val named = namesIn(raw)
        if (named.isEmpty()) return emptyMap()
        val offered = HashMap<String, String>()
        rows.forEach { (k, v) -> variableFor(k)?.let { offered[it] = v } }
        return named.associateWith { offered[it].orEmpty() }
    }

    /** The variables for [raw], asking 時間 only when the template names one. Never throws. */
    fun resolve(context: Context, raw: String): Map<String, String> {
        if (!raw.contains("%$PREFIX")) return emptyMap()
        return variablesFor(raw, query(context.applicationContext))
    }

    private fun query(context: Context): Map<String, String> {
        val asked = runCatching {
            executor.submit(Callable { read(context) }).get(WAIT_MS, TimeUnit.MILLISECONDS)
        }.getOrNull()
        if (asked != null) last = asked
        return asked ?: last
    }

    private fun read(context: Context): Map<String, String>? = runCatching {
        context.contentResolver.query(URI, null, null, null, null)?.use { c ->
            val k = c.getColumnIndex("key")
            val v = c.getColumnIndex("value")
            if (k < 0 || v < 0) return@use null
            val out = HashMap<String, String>()
            while (c.moveToNext()) out[c.getString(k) ?: continue] = c.getString(v).orEmpty()
            out
        }
    }.getOrNull()
}
