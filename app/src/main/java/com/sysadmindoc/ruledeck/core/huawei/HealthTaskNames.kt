package com.sysadmindoc.ruledeck.core.huawei

import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import com.sysadmindoc.ruledeck.core.storage.AppDatabase
import com.sysadmindoc.ruledeck.core.storage.TaskEntity

/**
 * The tasks of 「健康」 the app runs itself — board tiles, the sync dialog, the planned satellite
 * build, the “pairing lost” notification — are named in the code by their Japanese names. A project
 * exported in another language (`core/transfer/LocalizedProjectExport.kt`) carries those tasks under
 * other names, and with them ONE variable, [ALIAS_VARIABLE], that says which is which:
 *
 * ```
 * 同期（Huawei） -- [727]<TAB>Synchronizovat hodinky
 * 健康の設定 -- [727][01]<TAB>Nastavení Zdraví
 * ```
 *
 * The Japanese name stays the identity everywhere in the code (which tile is busy, which constant
 * is meant); only the two places a name meets the outside go through here:
 *
 * - [find] — the task to run: the exact name first, and the alias only when no task has it. So a
 *   phone that holds 健康 itself behaves exactly as before, with or without a map.
 * - [shown] / [shownShort] — the name a text quotes to the reader.
 *
 * Without the variable every function answers with the canonical name.
 */
object HealthTaskNames {

    /** The project variable an exported project ships: `canonical<TAB>actual`, one task per line. */
    const val ALIAS_VARIABLE = "Huawei_TaskNames"

    /** Pairs the watch with this phone. */
    const val PAIR = "時計接続（D3） -- [727]"

    /** Opens the satellite window (the panel). */
    const val PANEL = "衛星予測（Huawei） -- [727]"

    /** Builds the satellite forecast by hand. */
    const val BUILD = "衛星 生成 -- [727]"

    /** The build the app plans by itself, ahead of the watch asking. */
    const val PLANNED_BUILD = "衛星 予定生成 -- [727]"

    /** Sends the old satellite set again, deliberately. */
    const val RESEND = "衛星 再送 -- [727]"

    /** Chooses the directories of the project with the directory picker. */
    const val DIRECTORIES = "保存先を選ぶ -- [727]"

    /** The settings of the project. */
    const val SETTINGS = "健康の設定 -- [727][01]"

    /** Where the alias text comes from; replaced in tests. */
    @Volatile
    internal var source: () -> String? = { PersistentGlobalScope.snapshotAll()[ALIAS_VARIABLE] }

    @Volatile
    private var parsed: Pair<String, Map<String, String>> = "" to emptyMap()

    /**
     * [text] as a map canonical → actual. A line is `canonical<TAB>actual`; a line without a tab,
     * with a blank side, or blank altogether is skipped. The first line for a name wins.
     */
    fun parse(text: String?): Map<String, String> {
        if (text.isNullOrBlank()) return emptyMap()
        val out = LinkedHashMap<String, String>()
        for (line in text.lineSequence()) {
            val tab = line.indexOf('\t')
            if (tab <= 0) continue
            val canonical = line.substring(0, tab).trim()
            val actual = line.substring(tab + 1).trim()
            if (canonical.isEmpty() || actual.isEmpty() || '\t' in actual) continue
            out.putIfAbsent(canonical, actual)
        }
        return out
    }

    /** The map as it stands now. Parsed again only when the variable's text changed. */
    fun aliases(): Map<String, String> {
        val text = runCatching { source() }.getOrNull().orEmpty()
        val held = parsed
        if (held.first == text) return held.second
        val map = parse(text)
        parsed = text to map
        return map
    }

    /** The other name of [canonical], when the map has one. */
    fun aliasOf(canonical: String): String? = aliases()[canonical.trim()]

    /** The task [canonical] means on this phone: the task of that exact name, else the one its alias names. */
    suspend fun find(db: AppDatabase, canonical: String): TaskEntity? =
        find(canonical, aliases()) { db.taskDao().getByName(it) }

    /** [find], with the look-up handed in — the part under test. */
    suspend fun <T : Any> find(canonical: String, aliases: Map<String, String>, byName: suspend (String) -> T?): T? {
        val name = canonical.trim()
        if (name.isEmpty()) return null
        byName(name)?.let { return it }
        val alias = aliases[name] ?: return null
        return byName(alias)
    }

    /**
     * The name of [canonical] as a text shows it: its alias when the map has one, else itself.
     *
     * This asks the map only and not the database, so that any text — a `Loc`, a notification, a
     * composable — can call it. On a phone that holds both 健康 and a project exported from it, a
     * text therefore quotes the exported name while [find] still runs the Japanese task.
     */
    fun shown(canonical: String): String = aliasOf(canonical) ?: canonical

    /** As [shown], without the code a Japanese name ends in: 「衛星 生成」 for `衛星 生成 -- [727]`. */
    fun shownShort(canonical: String): String = aliasOf(canonical) ?: short(canonical)

    /** A task name without its code: the part before ` -- [`. */
    fun short(name: String): String = name.substringBefore(" -- [").trim()
}

/**
 * This text with the task [canonical] under the name it has on this phone: where the map has an
 * alias, the short Japanese name the text quotes is replaced by it, in every language. Without an
 * alias the text is returned as it is.
 */
fun com.sysadmindoc.ruledeck.ui.charts.Loc.named(canonical: String): com.sysadmindoc.ruledeck.ui.charts.Loc {
    val alias = HealthTaskNames.aliasOf(canonical) ?: return this
    val short = HealthTaskNames.short(canonical)
    // A `%` in a name would be read as a placeholder by the callers that format this text.
    val safe = alias.replace("%", "%%")
    return com.sysadmindoc.ruledeck.ui.charts.Loc(en.replace(short, safe), ja.replace(short, safe), cs.replace(short, safe))
}
