package com.sysadmindoc.ruledeck.core.huawei

import android.content.Context
import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.Loc
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.json.JSONArray

/**
 * What the satellite panels show follows a change of the app's language at once.
 *
 * The panels' texts are written into variables at the moment something happens — a build, a
 * transfer — in the language the app has then ([PanelSay.language]). A switch of the app's language
 * afterwards changed the page (`html` / `html_ja` / `html_cs`) but not the values inside it: the
 * English page went on showing the Japanese alert, phase and almanac line of the last build
 * (白い熊, 2026-12-15).
 *
 * So every text [PanelSay] hands out in one language is remembered here with its other two
 * ([remember]), across processes, and [relanguage] rewrites each panel variable that still holds
 * one of them — a whole value, or each part of a value joined with “ · ” (the almanac line). A
 * matched variable (one with a display twin, `<name>Shown`) keeps its English word for word: only
 * its twin is rewritten. The call sites stay as they are.
 */
object PanelTexts {

    private const val TAG = "PanelTexts"
    private const val PREFS = "panel_texts"
    private const val KEY_MEMO = "memo"
    private const val KEY_LANGUAGE = "language"

    /** Enough for every phase, alert and clock text of a run; the oldest are let go first. */
    private const val MAX = 400
    private const val JOIN = " · "

    @Volatile private var app: Context? = null
    private val memo = LinkedHashMap<Loc, Unit>(64, 0.75f, true)
    private var loaded = false
    private var dirty = false
    private val saver = Executors.newSingleThreadScheduledExecutor { r -> Thread(r, "panel-texts").apply { isDaemon = true } }

    /** Called once from the main process's start. */
    fun init(context: Context) {
        app = context.applicationContext
    }

    /** A text a panel was given in one language: keep the other two with it. */
    fun remember(loc: Loc) {
        if (loc.en.isBlank() || (loc.en == loc.ja && loc.en == loc.cs)) return
        synchronized(memo) {
            load()
            if (memo.put(loc, Unit) == null) {
                while (memo.size > MAX) memo.remove(memo.keys.first())
                scheduleSave()
            }
        }
    }

    /** The remembered text [text] is one language of, or null. */
    internal fun find(text: String): Loc? = synchronized(memo) {
        load()
        memo.keys.lastOrNull { it.en == text || it.ja == text || it.cs == text }
    }

    /** [value] in [language]: a remembered whole, or each remembered part of a “ · ” join. Null if nothing changes. */
    internal fun translate(value: String, language: BandLanguage): String? {
        if (value.isBlank()) return null
        find(value)?.let { loc -> return loc[language].takeIf { it != value } }
        if (!value.contains(JOIN)) return null
        val parts = value.split(JOIN)
        val out = parts.map { part -> find(part)?.get(language) ?: part }
        return out.joinToString(JOIN).takeIf { it != value }
    }

    /** Whether [name] is one of the panels' variables (`…Pgnss…`, `…Gnss…`). */
    internal fun isPanelVariable(name: String): Boolean = name.contains("Pgnss") || name.contains("Gnss")

    /**
     * Rewrite the panels' variables in the app's language, when it is not the one they were written
     * in. Cheap when nothing changed; safe on any thread but meant for a background one.
     */
    fun relanguage(context: Context, force: Boolean = false): Boolean {
        val ctx = context.applicationContext
        val language = PanelSay.language()
        val prefs = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val last = prefs.getString(KEY_LANGUAGE, null)
        if (!force && last == language.name) return false
        prefs.edit().putString(KEY_LANGUAGE, language.name).apply()
        var changed = 0
        PersistentGlobalScope.bucketsSnapshot().forEach { (projectId, values) ->
            values.forEach { (name, value) ->
                if (!isPanelVariable(name)) return@forEach
                // A matched variable keeps its English, word for word; its twin carries the language.
                if (values.containsKey(name + PanelSay.SHOWN)) return@forEach
                translate(value, language)?.let {
                    PersistentGlobalScope.set(projectId, name, it)
                    changed++
                }
            }
        }
        AppLogger.info(TAG, "Panel texts rewritten in ${language.name}: $changed variable(s)")
        return true
    }

    /**
     * Everything of the satellite set that speaks a language, brought to the app's: the panels'
     * variables, and the notification that is up. Run off the main thread — after a change of the
     * app's language, and at every engine start (a change made while the engine was down).
     */
    fun followAppLanguage(context: Context) {
        val ctx = context.applicationContext
        runCatching {
            if (relanguage(ctx)) com.opentasker.core.huawei.GnssForecastReminder.relanguage(ctx)
        }.onFailure { AppLogger.warn(TAG, "Language not followed: ${it.message}") }
    }

    private fun load() {
        if (loaded) return
        val ctx = app ?: return
        loaded = true
        runCatching {
            val raw = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_MEMO, null) ?: return
            val array = JSONArray(raw)
            for (i in 0 until array.length()) {
                val row = array.getJSONArray(i)
                memo[Loc(row.getString(0), row.getString(1), row.getString(2))] = Unit
            }
        }
    }

    private fun scheduleSave() {
        if (dirty || app == null) return
        dirty = true
        // At most one write in five seconds: the clocks of a running build change every second.
        saver.schedule({ save() }, 5, TimeUnit.SECONDS)
    }

    private fun save() {
        val ctx = app ?: return
        val json = synchronized(memo) {
            dirty = false
            JSONArray().apply { memo.keys.forEach { put(JSONArray().put(it.en).put(it.ja).put(it.cs)) } }.toString()
        }
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_MEMO, json).apply()
    }
}
