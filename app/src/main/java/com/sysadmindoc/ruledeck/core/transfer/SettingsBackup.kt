package com.sysadmindoc.ruledeck.core.transfer

import com.opentasker.core.transfer.StateExportReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.sysadmindoc.ruledeck.core.storage.AppDatabase
import com.sysadmindoc.ruledeck.i18n.tr
import androidx.sqlite.db.SimpleSQLiteQuery
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.double
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long
import java.io.ByteArrayInputStream
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Full app-state export/import — the Kōjiki-style category ZIP (白い熊 2026-07-25).
 *
 * The export is a ZIP of plain JSON files — one per category — plus imported font files under
 * `fonts/` and per-task icons under `icons/`. No binary blobs, no `.db` files. A `manifest.json`
 * lists format, version, and the categories present. Every category is an independent entry:
 * import iterates the categories present in the archive, skips absent ones, and merges
 * SharedPreferences (never clears), so an old export stays importable forever.
 *
 * `workspace.json` is the standard "export everything" [RuleDeckBundle] — byte-identical in
 * format to the manual Export All JSON, so the archive doubles as a normal workspace backup:
 * the "+" Import JSON flow accepts the whole ZIP and imports that entry.
 */
object SettingsBackup {

    const val FORMAT = "jiyusagyoban-export"
    const val VERSION = 1

    /**
     * Export file name prefix — the page's latest-export query matches `PREFIX*.zip`.
     * The family convention (白い熊, 2026-07-25) is the app's English dash-separated name plus a
     * datetime and NO version, so every sister app's backups sort and read alike:
     * `shiroikuma-jiyusagyoban_2026-07-25_18-58-23.zip`.
     */
    const val EXPORT_PREFIX = "shiroikuma-jiyusagyoban_"

    /** Pre-2026-07-25 name (`白い熊 自由作業盤-<version>-export_<stamp>.zip`), still recognised. */
    const val LEGACY_EXPORT_PREFIX = "白い熊 自由作業盤-"

    /** The workspace bundle entry inside the ZIP (category [Cat.WORKSPACE]). */
    const val WORKSPACE_ENTRY = "workspace.json"

    private const val FONTS_DIR = "fonts"
    private const val ICONS_DIR = "icons"

    /**
     * The satellite store, inside the archive.
     *
     * ## What travels and what deliberately does not
     *
     * The store holds two unlike things. Most of it is a **generated set** — the six `HW_PGNSS_*`
     * files the band is given, plus the broadcast ephemeris `HW_AGNSS_RTCM_33` — which is rebuilt
     * from free products and is worthless within 72 hours. Carrying that would hand a restored
     * phone a stale set, which is the exact failure this whole feature exists to prevent, so
     * [EXPIRING] is excluded by name.
     *
     * Everything else in the store travels, because everything else is a record. Two kinds:
     *
     *  * `captured/` — Huawei's own predicted-ephemeris capture. Two things in a set cannot be
     *    derived from anything public: the whole **QZSS file**, and (until 2026-09-09) BeiDou's
     *    per-satellite group delays. A phone without the capture cannot build a set at all — it
     *    refuses, correctly, rather than substituting. They lived only in private storage and in no
     *    export category, so a restored phone came up unable to generate: 白い熊's second phone did
     *    exactly that on 2026-09-09, and the remedy was staging files by hand from an archive
     *    folder that had since been deleted — kept outside the app, where they had no business
     *    being (白い熊). They are internal app data and they belong in the backup.
     *  * anything a task has written beside it — `watch-log.txt` records when the band was caught
     *    asking for broadcast ephemeris, and nothing can re-create an observation. The category
     *    carries the whole store rather than a list of blessed names precisely so the NEXT such
     *    file is covered without anybody remembering to add it (白い熊, 2026-09-09).
     *
     * Small: about 430 kB, once, not per run.
     */
    private const val GNSS_DIR = "gnss"

    /**
     * The pre-2026-09-09 archive path, which carried only `captured/` and carried it flat.
     *
     * Read on import and never written. It existed for about an hour of one afternoon, so this
     * costs four lines to make an archive from that hour restorable rather than mysteriously empty.
     */
    private const val GNSS_CAPTURED_DIR = "gnss_captured"

    /**
     * Files in the store's TOP LEVEL that are regenerated and must not be carried.
     *
     * Spelled out rather than imported from `PredictedSet.NAMES`, like the store's path above and
     * for the same reason; `GnssCapturedBackupTest` compares the two lists so a rename is a red
     * test rather than a backup that quietly ships a stale set.
     *
     * **Top level only.** `captured/HW_PGNSS_BDS` has the same NAME as an expiring file and is the
     * one thing here that must survive — matching on the name alone anywhere in the tree would
     * throw away precisely what this category was added to carry.
     */
    private val EXPIRING = setOf(
        "HW_PGNSS_GPS", "HW_PGNSS_GALILEO", "HW_PGNSS_GLONASS", "HW_PGNSS_BDS",
        "HW_PGNSS_QZS", "HW_PGNSS_EXTRA", "HW_AGNSS_RTCM_33",
    )

    /**
     * Where that capture lives on disk.
     *
     * `user_files/<dir>/captured`, where `<dir>` is the satellite action's own folder argument. The
     * default is the only value ever used, and it is spelled here rather than imported so a change
     * on either side is a visible mismatch rather than a silent one.
     */
    private fun gnssDir(context: Context): File =
        File(File(context.filesDir, "user_files"), "gnss")

    /**
     * The archive directory a PREFERENCES category also carries loose files in, if any.
     *
     * Two categories do. Both are files an app cannot re-derive — a font 白い熊 imported, a capture
     * of Huawei's own satellite set — and both used to be written next to their category's JSON by
     * an `if` in the export loop, with the matching `if` in the import loop. Naming them once, here,
     * is what lets [categoriesIn] see an archive that carries the files and no preferences at all.
     */
    private fun archiveDirOf(cat: Cat): String? = when (cat) {
        Cat.APPEARANCE -> FONTS_DIR
        Cat.HEALTH -> GNSS_DIR
        else -> null
    }

    /** Where those files live on this phone. */
    private fun filesDirOf(context: Context, cat: Cat): File? = when (cat) {
        Cat.APPEARANCE -> File(context.filesDir, "fonts")
        Cat.HEALTH -> gnssDir(context)
        else -> null
    }

    /** Which of a category's files are regenerated and must not be carried. Top level only. */
    private fun skipInDir(cat: Cat): (String) -> Boolean = when (cat) {
        Cat.HEALTH -> { relative -> relative in EXPIRING }
        else -> { _ -> false }
    }
    private const val MAX_ENTRY_BYTES = 48 * 1024 * 1024
    private const val MAX_TOTAL_BYTES = 256 * 1024 * 1024

    /** A selectable export/import category. [id] is the JSON entry name (`<id>.json`) in the ZIP. */
    /**
     * [defaultSelected] is the fourth field of the `LIST_CATEGORIES` reply — whether the item starts
     * ticked in 保存復元's picker. Mark `false` only what is large, derived AND re-creatable (a
     * regenerable cache); everything this app exports is authored, so all of it stays on.
     */
    enum class Cat(val id: String, val label: String, val defaultSelected: Boolean = true) {
        WORKSPACE("workspace", "Workspace programming — projects · tasks · profiles · scenes · variables"),
        APPEARANCE("appearance", "UI theme (colours · fonts)"),
        WIDGETS("widgets", "Widgets (templates · bindings)"),
        BUBBLES("bubbles", "Bubbles (freeze · flash)"),
        APP_SETTINGS("app_settings", "App settings (sort · projects · logs · picker)"),
        SHARE_TILES("share_tiles", "Share tiles (共有アプリ工房)"),
        TASK_ICONS("task_icons", "Task icons"),

        /**
         * 健康's AUTHORED record: the morning ratings, the notes, the 機能訓練 ticks, the marked
         * sessions.
         *
         * The part no device can re-supply, and the part that was silently missing until
         * 2026-09-03: a "clear app data" took every rating 白い熊 had ever tapped with it. By its
         * own documentation the rating is the single most sensitive input in the whole feature —
         * it beat HRV-guided training in a three-arm RCT — and it lived in a preferences file no
         * exporter had ever been told about.
         */
        HEALTH("health", "健康 — ratings · notes · 機能訓練 · marked sessions"),

        /**
         * 健康's MEASURED record: every row both bands ever recorded.
         *
         * Large, and kept on by default anyway, because the rule for turning a category off is
         * "large, derived AND re-creatable" and this fails the third test: a band holds days in its
         * ring buffer, not months, so anything older than that is gone the moment the table is.
         */
        HEALTH_DATA("health_data", "健康 measurements — every sample, sleep, sync and workout row"),

        /**
         * The base maps 地図 drew, one per AREA rather than per walk.
         *
         * Its own category because it is the only thing in the archive that is large, derived AND
         * re-creatable: about a megabyte per neighbourhood, and 地図 can draw it again. That last
         * word carries a qualification worth stating — 地図 must be installed and not frozen at the
         * moment it is asked, which on this phone is not a safe assumption — so it ships SELECTED
         * and 白い熊 gets to untick it, rather than being quietly left out of their own backup.
         */
        MAPS("maps", "健康 base maps — the cutouts 地図 drew, one per area"),

        /**
         * 言語島: the islands, every English sentence 白い熊 wrote, its Japanese, the reading
         * overrides and the listening history — and the audio, as real files.
         *
         * The sentences are authored and exist nowhere else. The audio could be voiced again, but
         * only at the cost of an API call per island and several seconds a sentence, and a restored
         * phone should be able to listen at once; it is small (about 30 KB a sentence) and already
         * compressed, so it rides as files, the way the base maps do.
         */
        GENGOSHIMA("gengoshima", "言語島 — islands · sentences · translations · history · audio"),

        /**
         * 通知履歴: the recorded notifications and the history's settings (what is hidden, the days
         * kept, the icon's font). The rows hold message texts, which is why the PC's
         * `scripts/explode-data.py` leaves this category out of the workspace mirror.
         */
        NOTIFICATION_HISTORY("notification_history", "Notification history — recorded notifications · settings");

        companion object {
            fun byId(id: String): Cat? = entries.firstOrNull { it.id == id }
        }
    }

    /**
     * SharedPreferences files per category. Runtime state (cooldowns, heartbeat, dwell, permission
     * history) and security grants (Locale tokens, Termux allowlist) are deliberately NOT exported.
     */
    private val PREF_FILES: Map<Cat, List<String>> = mapOf(
        // `share_dialog`: the order, the hidden apps, the direct targets and the edits of the share dialog's pills.
        Cat.APPEARANCE to listOf("shiroikuma_ui_theme", "share_dialog"),
        Cat.WIDGETS to listOf("shiroikuma_widget_templates", "shiroikuma_styled_widgets", "opentasker_widget_prefs"),
        Cat.BUBBLES to listOf("shiroikuma_freeze_bubbles", "shiroikuma_flash_bubbles"),
        Cat.APP_SETTINGS to listOf(
            "shiroikuma_list_sort", "project_selection", "run_log_retention",
            // `shutdown_settings` was simply missing, so the run-on-exit list never travelled at
            // all — the mirror of the run-on-start one, and just as silent about it.
            "auto_start_settings", "shutdown_settings",
            "app_picker_prefs", "shiroikuma_runlog_seen", "ui_state",
        ),
        Cat.SHARE_TILES to listOf("shiroikuma_share_relays"),
        // Every store 健康 authors. The band settings ride along because a restored phone that has
        // the history but cannot reach the band is a restored phone that stops collecting.
        Cat.HEALTH to listOf(
            "recovery_log", "recovery_notes", "rehab_log", "rehab_notes",
            // The day notes of the other two calendars. Named here the moment they exist: this list
            // is explicit on purpose, so a store nobody adds to it is a store that silently does not
            // survive a restore — which is exactly what happened to `shutdown_settings`.
            "walk_notes", "lift_notes",
            // When 白い熊 really fell asleep, where the watch began the night late (2026-11-03).
            "night_starts",
            // …and when 白い熊 really woke, where the watch ended it wrong (2026-11-06).
            "night_ends",
            // 白い熊's own weights for the night score, where moved off their defaults (2026-11-03).
            "night_score_weights",
            "training_sessions", "band_settings", "huawei_band_settings",
            // The 健康 board's own tile arrangement. Small, authored, and un-recreatable by any
            // device — 白い熊 dragged those tiles into that order for a reason.
            "huawei_board",
        ),
    )

    /**
     * The tables [Cat.HEALTH_DATA] carries, in the order they are written and read back.
     *
     * Named rather than discovered, so the workspace's own tables cannot wander into a measurement
     * archive: [Cat.WORKSPACE] owns those and owns them in one place.
     */
    private val HEALTH_TABLES = listOf(
        "band_samples", "band_daily", "band_sleep", "band_syncs",
        "huawei_samples", "huawei_sleep", "huawei_syncs",
        // The per-beat RR series. Large — four bytes a beat, ~30 000 beats a night — and kept in
        // anyway for the reason the whole category is: the band holds days in a ring buffer, not
        // months, so anything older than that is gone the moment the table is. It is also the one
        // table a better HRV estimator could ever be re-run over.
        "huawei_beats",
        // The workouts, and the band's own bytes behind them — the GPS file, the summary container
        // and each block of the heart-rate stream. Small: 288 KB for ten workouts, which is why
        // they ride in the NDJSON as base64 rather than earning their own file-per-blob path.
        "huawei_workouts", "huawei_workout_blobs",
        // The Watch D3's ECG recordings: 60 KB a trace, base64 in the NDJSON like the workout blobs.
        // A recording is a medical-grade measurement that cannot be re-taken after the fact.
        "huawei_ecg",
        // 白い熊's typed-in weighings. Authored, not measured — nothing can ever re-supply them.
        "body_weight",
    )

    /**
     * The cutouts, whose blob is a megabyte and is already compressed.
     *
     * NOT in [HEALTH_TABLES]: base64 would add a third again to a PNG and leave the ZIP nothing to
     * squeeze, so the pixels go in as real files and the row carries their name. This is also why
     * it is its own category — the size is the reason 白い熊 might want to leave it out.
     */
    private const val MAPS_TABLE = "huawei_map_cutouts"
    private const val MAPS_DIR = "map_cutouts"

    /**
     * Preference files that hold TASK IDS, and the key each keeps them under.
     *
     * ## Why these cannot travel as they are
     *
     * A task id is a Room `autoGenerate` row number. It is stable and correct inside one database
     * and meaningless outside it: an import rebuilds the table, so the same tasks come back numbered
     * from scratch. 白い熊 restored this app onto a new phone on 2026-09-07 and **nothing ran on
     * startup** — `auto_start_settings` had been carried across verbatim as `task_ids = "1511"`, a
     * number from a database that had grown for months on the old phone and matched no row on the
     * new one. The engine looked it up, found nothing, and ran nothing, because a dangling id and an
     * empty list are the same thing to a `?: continue`.
     *
     * This is the rule the bundle layer has always followed — **ids inside, NAMES on the wire** —
     * reaching the one place that never saw it, because these are preference strings rather than
     * bundle fields and so never passed through the name-based DTO layer at all.
     *
     * **Since 2026-09-10 the preferences hold names themselves** — see `AutoStartSettings.KEY` —
     * so the archive and the store now carry the same string under the same key and no translation
     * happens in the ordinary case. What remains here is the two ends of that change: a phone that
     * has not yet converted still holds `task_ids`, which is translated on the way out; and an
     * archive written before the change carries `task_ids`, which is written through and converted
     * on first use by `AutoStartSettings.migrate`.
     *
     * The raw ids are never written INTO an archive, in either direction. That is the bug itself.
     */
    private val TASK_ID_PREFS = mapOf(
        "auto_start_settings" to "task_ids",
        "shutdown_settings" to "task_ids",
    )

    /** Where the translated names live in the archive. Never written back into the preferences. */
    private const val TASK_NAMES_KEY = "task_names"

    /**
     * The separator inside [TASK_NAMES_KEY].
     *
     * A tab, not a comma: task names here routinely carry ` -- [727]` and commas are ordinary
     * inside them, while a tab is not a character any of 白い熊's names contains.
     */
    private const val TASK_NAME_SEP = "\t"

    /** Rows per read and per insert. Bounded so a table of a quarter-million rows never lands whole in memory. */
    private const val PAGE = 2_000

    /** Where the measurement dumps live inside the ZIP. */
    private const val HEALTH_DIR = "health_data"

    /** 言語島's tables, carried the same generic way as [HEALTH_TABLES]. */
    private val GENGOSHIMA_TABLES = listOf(
        "gengoshima_islands", "gengoshima_sentences", "gengoshima_sessions", "gengoshima_plays",
        "gengoshima_tombstones", "gengoshima_inbox", "gengoshima_vocab",
    )
    private const val GENGOSHIMA_DIR = "gengoshima"

    /**
     * 言語島's own preferences, carried beside its tables: the board's tile arrangement — authored by
     * 白い熊's dragging and un-recreatable by any device, like 健康's `huawei_board`.
     */
    private val GENGOSHIMA_PREFS = listOf("gengoshima_board")
    private const val GENGOSHIMA_PREFS_ENTRY = "gengoshima.json"

    /** 通知履歴's table and its preferences, carried like 言語島's. */
    private val NOTIFICATION_HISTORY_TABLES = listOf("notification_history")
    private const val NOTIFICATION_HISTORY_DIR = "notification_history"
    private val NOTIFICATION_HISTORY_PREFS = listOf("notification_history")
    private const val NOTIFICATION_HISTORY_PREFS_ENTRY = "notification_history.json"

    /** 言語島's audio tree, relative to `%Gengoshima_Dir`. */
    private const val GENGOSHIMA_AUDIO_DIR = "gengoshima_audio"

    private val json = Json { ignoreUnknownKeys = true; prettyPrint = true }

    /**
     * The encoder for a measurement ROW — compact, and it must stay compact.
     *
     * [json] pretty-prints, which is right for a settings file a person may open and wrong for
     * NDJSON by definition: one object per LINE stops being true the moment the object spans seven
     * of them. The first archive 白い熊 exported was written that way, and it would have imported
     * ZERO rows — every line is a fragment, every parse fails, and the reader skips what it cannot
     * read. The export looked perfect and the restore would have been empty (2026-09-03).
     */
    private val rowJson = Json { ignoreUnknownKeys = true }

    /**
     * One row as one line. Pure, so the "one line" part is a test rather than a hope.
     *
     * @see ndjsonLine's own test — a newline in here is data loss on restore, and nothing else in
     * the pipeline would notice.
     */
    internal fun ndjsonLine(row: JsonObject): String = rowJson.encodeToString(JsonObject.serializer(), row)

    fun exportFileName(): String =
        EXPORT_PREFIX + SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.ROOT).format(Date()) + ".zip"

    // ---- directory + latest-export query ----------------------------------------------------

    private const val EXIMPORT_PREFS = "jiyusagyoban_eximport" // device-local; never exported
    private const val KEY_DIR_URI = "dir_uri"

    fun dirUri(context: Context): Uri? =
        context.getSharedPreferences(EXIMPORT_PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DIR_URI, null)?.let(Uri::parse)

    fun setDirUri(context: Context, uri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
        }
        context.getSharedPreferences(EXIMPORT_PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_DIR_URI, uri.toString()).apply()
    }

    fun exportDir(context: Context): DocumentFile? =
        dirUri(context)?.let {
            // A directory chosen in the app's own file dialog is a path; one from Android's picker is a tree.
            runCatching { if (it.scheme == "file") DocumentFile.fromFile(File(it.path!!)) else DocumentFile.fromTreeUri(context, it) }.getOrNull()
        }
            ?.takeIf { it.isDirectory }

    /** Display name of the chosen directory, or null when unset/unreachable. */
    fun dirLabel(context: Context): String? =
        exportDir(context)?.name ?: dirUri(context)?.lastPathSegment

    data class LatestExport(val file: DocumentFile, val timestampText: String)

    /** Newest `PREFIX*.zip` in the chosen directory (by mtime), or null. */
    fun latestExport(context: Context): LatestExport? {
        val dir = exportDir(context) ?: return null
        val newest = runCatching {
            dir.listFiles().filter { file ->
                val name = file.name.orEmpty()
                file.isFile && name.endsWith(".zip") &&
                    (name.startsWith(EXPORT_PREFIX) || name.startsWith(LEGACY_EXPORT_PREFIX))
            }.maxByOrNull { it.lastModified() }
        }.getOrNull() ?: return null
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(Date(newest.lastModified()))
        return LatestExport(newest, stamp)
    }

    // ---- export ------------------------------------------------------------------------------

    /**
     * Writes the selected categories to [output]. Returns a one-line summary. [onProgress]
     * (done, total, category label) fires after each written category — the automation bridge
     * (StateExportReceiver) forwards it as contract progress broadcasts; UI callers omit it.
     *
     * [isCancelled] is polled at each **category boundary** and, when it answers true, throws
     * [ExportCancelledException]. Checking between entries rather than mid-`write()` is the contract's
     * requirement and the safe reading: the stream unwinds normally and the caller deletes the partial,
     * instead of a thread being interrupted with a half-flushed ZIP behind it.
     */
    suspend fun export(
        context: Context,
        db: AppDatabase,
        appVersion: String,
        cats: Set<Cat>,
        output: OutputStream,
        onProgress: ((done: Int, total: Int, catLabel: String) -> Unit)? = null,
        isCancelled: (() -> Boolean)? = null,
    ): String {
        var count = 0
        val total = Cat.entries.count { it in cats }
        ZipOutputStream(output.buffered()).use { zip ->
            val manifest = buildJsonObject {
                put("format", JsonPrimitive(FORMAT))
                put("version", JsonPrimitive(VERSION))
                put("app", JsonPrimitive(context.packageName))
                put("appVersion", JsonPrimitive(appVersion))
                put("createdTs", JsonPrimitive(System.currentTimeMillis()))
                put("categories", buildJsonArray { cats.forEach { add(JsonPrimitive(it.id)) } })
            }
            writeEntry(zip, "manifest.json", json.encodeToString(JsonObject.serializer(), manifest).toByteArray())

            for (cat in Cat.entries.filter { it in cats }) {
                if (isCancelled?.invoke() == true) throw ExportCancelledException()
                when (cat) {
                    Cat.WORKSPACE -> {
                        val bundle = RuleDeckBundleRepository(db).exportBundle(
                            appVersion = appVersion,
                            name = "白い熊 自由作業盤 Workspace Export",
                            description = "Profiles, tasks, variables, and scenes exported from 白い熊 自由作業盤.",
                        )
                        writeEntry(zip, WORKSPACE_ENTRY, RuleDeckBundleCodec.encode(bundle).toByteArray())
                    }
                    Cat.TASK_ICONS -> exportDirFiles(zip, File(context.filesDir, "task_icons"), ICONS_DIR)
                    Cat.HEALTH_DATA -> exportTables(zip, db, isCancelled)
                    Cat.MAPS -> exportCutouts(zip, db, isCancelled)
                    Cat.GENGOSHIMA -> {
                        exportTables(zip, db, isCancelled, GENGOSHIMA_TABLES, GENGOSHIMA_DIR)
                        writeEntry(zip, GENGOSHIMA_PREFS_ENTRY, exportPrefs(context, GENGOSHIMA_PREFS, db))
                        // Finished files only: a half-written `.part` and 整理's own temporary
                        // names are not audio anyone can play.
                        val audio = File(com.sysadmindoc.ruledeck.core.gengoshima.GengoshimaSettings.last(context).dir)
                        exportDirFiles(zip, audio, GENGOSHIMA_AUDIO_DIR, { rel ->
                            val name = rel.substringAfterLast('/')
                            name.startsWith(".") || name.endsWith(".part")
                        })
                    }
                    Cat.NOTIFICATION_HISTORY -> {
                        exportTables(zip, db, isCancelled, NOTIFICATION_HISTORY_TABLES, NOTIFICATION_HISTORY_DIR)
                        writeEntry(zip, NOTIFICATION_HISTORY_PREFS_ENTRY, exportPrefs(context, NOTIFICATION_HISTORY_PREFS, db))
                    }
                    else -> {
                        writeEntry(zip, "${cat.id}.json", exportPrefs(context, PREF_FILES.getValue(cat), db))
                        // The loose files that ride with a preferences category — fonts with the
                        // theme, Huawei's captured satellite set with 健康, both because they are
                        // things no device can hand back. See archiveDirOf.
                        val dir = filesDirOf(context, cat)
                        val entryDir = archiveDirOf(cat)
                        if (dir != null && entryDir != null) {
                            exportDirFiles(zip, dir, entryDir, skipInDir(cat))
                        }
                    }
                }
                count++
                onProgress?.invoke(count, total, tr(cat.label))
            }
        }
        return if (count == 1) tr("1 category") else tr("%1\$s categories", count)
    }

    private fun writeEntry(zip: ZipOutputStream, name: String, bytes: ByteArray) {
        zip.putNextEntry(ZipEntry(name))
        zip.write(bytes)
        zip.closeEntry()
    }

    /**
     * Dump the measurement tables, one NDJSON entry per table, read and written a page at a time.
     *
     * ## Read generically, on purpose
     *
     * Every column is taken from the CURSOR rather than from a hand-written field list. A dump that
     * names its columns is a dump that silently loses the next one somebody adds — which is exactly
     * how a walk's note nearly vanished on its first re-download — and these tables carry the only
     * copy of readings a band can no longer supply. `SELECT *` cannot drift.
     *
     * ## One JSON object per LINE
     *
     * Not one array per table: an array has to be complete before it is valid, so it must be held
     * whole at both ends. NDJSON streams — [PAGE] rows are read, written and dropped, and the import
     * reads it back the same way, so a quarter of a million samples never land in memory at once.
     */
    private suspend fun exportTables(
        zip: ZipOutputStream,
        db: AppDatabase,
        isCancelled: (() -> Boolean)?,
        tables: List<String> = HEALTH_TABLES,
        dir: String = HEALTH_DIR,
    ) {
        val sql = db.openHelper.writableDatabase
        // Only the tables that are REALLY there.
        //
        // The names were first written from the entity class names and two of them were wrong —
        // band_syncs and huawei_syncs are plural — so the very first export 白い熊 ran died on
        // `no such table: band_sync` and took the whole backup with it, workspace and all
        // (2026-09-03). A backup that can be destroyed by a typo in a list of table names is not a
        // backup, so the list is intersected with the schema at run time and the TEST is what
        // guarantees it is complete. Loud at build time, unbreakable at run time.
        val present = HashSet<String>().apply {
            sql.query("SELECT name FROM sqlite_master WHERE type='table'").use { c ->
                while (c.moveToNext()) add(c.getString(0))
            }
        }
        for (table in tables.filter { it in present }) {
            zip.putNextEntry(ZipEntry("$dir/$table.ndjson"))
            var offset = 0
            while (true) {
                if (isCancelled?.invoke() == true) throw ExportCancelledException()
                val page = StringBuilder()
                var rows = 0
                sql.query("SELECT * FROM `$table` LIMIT $PAGE OFFSET $offset").use { c ->
                    while (c.moveToNext()) {
                        val row = buildJsonObject {
                            for (i in 0 until c.columnCount) {
                                val name = c.getColumnName(i)
                                when (c.getType(i)) {
                                    android.database.Cursor.FIELD_TYPE_NULL -> {}
                                    android.database.Cursor.FIELD_TYPE_INTEGER ->
                                        put(name, JsonPrimitive(c.getLong(i)))
                                    android.database.Cursor.FIELD_TYPE_FLOAT ->
                                        put(name, JsonPrimitive(c.getDouble(i)))
                                    // A blob becomes an OBJECT, not a prefixed string: a text
                                    // column is allowed to contain any prefix anyone might pick as
                                    // a marker, and a restore that guessed wrong would turn a note
                                    // into bytes. `{"b64": …}` cannot be mistaken for a string.
                                    android.database.Cursor.FIELD_TYPE_BLOB ->
                                        put(
                                            name,
                                            buildJsonObject {
                                                put(
                                                    "b64",
                                                    JsonPrimitive(
                                                        android.util.Base64.encodeToString(
                                                            c.getBlob(i), android.util.Base64.NO_WRAP,
                                                        ),
                                                    ),
                                                )
                                            },
                                        )
                                    else -> put(name, JsonPrimitive(c.getString(i)))
                                }
                            }
                        }
                        page.append(ndjsonLine(row)).append('\n')
                        rows++
                    }
                }
                if (rows == 0) break
                zip.write(page.toString().toByteArray())
                offset += rows
                if (rows < PAGE) break
            }
            zip.closeEntry()
        }
    }

    /**
     * The base maps, with the pixels as real files in the archive.
     *
     * A cutout is about a megabyte of already-compressed PNG. Base64 in the NDJSON would add a
     * third to it and leave the ZIP nothing left to squeeze, so the row goes in as JSON without its
     * blob and the bytes go in beside it under the row's own key. The key IS the whole transform
     * (`z17_x70783_y44438_5x5`), so a file can never be matched to the wrong row.
     */
    private suspend fun exportCutouts(
        zip: ZipOutputStream,
        db: AppDatabase,
        isCancelled: (() -> Boolean)?,
    ) {
        val sql = db.openHelper.writableDatabase
        val present = HashSet<String>().apply {
            sql.query("SELECT name FROM sqlite_master WHERE type='table'").use { c ->
                while (c.moveToNext()) add(c.getString(0))
            }
        }
        if (MAPS_TABLE !in present) return

        // Every column EXCEPT the pixels. `SELECT *` here threw
        // `SQLiteBlobTooBigException: Row too big to fit into CursorWindow` the moment one cutout
        // passed 2 MB, and took the whole app-data backup down with it — 応用管理 could not back
        // this app up at all (found 2026-09-06 by 応用管理, in a run of its own). A cursor row must
        // fit a ~2 MB window whole, so a multi-megabyte blob cannot come back through one at any
        // page size; the only fix is not to select it. The bytes are fetched per key below.
        val columns = ArrayList<String>()
        sql.query("SELECT * FROM `$MAPS_TABLE` LIMIT 0").use { c ->
            for (i in 0 until c.columnCount) if (c.getColumnName(i) != "png") columns.add(c.getColumnName(i))
        }
        if (columns.isEmpty()) return

        val index = StringBuilder()
        val keys = ArrayList<String>()
        sql.query("SELECT ${columns.joinToString(",") { "`$it`" }} FROM `$MAPS_TABLE`").use { c ->
            while (c.moveToNext()) {
                if (isCancelled?.invoke() == true) throw ExportCancelledException()
                var key: String? = null
                val row = buildJsonObject {
                    for (i in 0 until c.columnCount) {
                        val name = c.getColumnName(i)
                        when {
                            c.getType(i) == android.database.Cursor.FIELD_TYPE_NULL -> {}
                            c.getType(i) == android.database.Cursor.FIELD_TYPE_INTEGER ->
                                put(name, JsonPrimitive(c.getLong(i)))
                            c.getType(i) == android.database.Cursor.FIELD_TYPE_FLOAT ->
                                put(name, JsonPrimitive(c.getDouble(i)))
                            else -> {
                                val text = c.getString(i)
                                if (name == "key") key = text
                                put(name, JsonPrimitive(text))
                            }
                        }
                    }
                }
                val id = key ?: continue
                index.append(ndjsonLine(row)).append('\n')
                keys.add(id)
            }
        }
        if (index.isEmpty()) return
        writeEntry(zip, "$MAPS_DIR/index.ndjson", index.toString().toByteArray())
        // One picture at a time, and each one streamed in slices rather than held: four cutouts at
        // the viewer's resolution would otherwise be thirty megabytes of ByteArray waiting on a ZIP.
        for (id in keys) {
            if (isCancelled?.invoke() == true) throw ExportCancelledException()
            writeCutoutEntry(zip, sql, id)
        }
    }

    /**
     * Copy one cutout's pixels into the archive without ever putting the whole row in a cursor.
     *
     * `substr()` on a BLOB counts BYTES and is 1-based; each slice comes back as its own small row,
     * so the window limit that broke the export above cannot apply however large the picture is.
     * A row that vanishes between the index read and here simply contributes no entry — the import
     * side already skips an index line whose picture is missing.
     */
    private fun writeCutoutEntry(zip: ZipOutputStream, sql: SupportSQLiteDatabase, key: String) {
        val size = sql.query(
            SimpleSQLiteQuery("SELECT length(png) FROM `$MAPS_TABLE` WHERE `key` = ?", arrayOf<Any?>(key)),
        ).use { c -> if (c.moveToNext() && !c.isNull(0)) c.getInt(0) else 0 }
        if (size <= 0) return
        zip.putNextEntry(ZipEntry("$MAPS_DIR/$key.png"))
        var got = 0
        while (got < size) {
            val slice = sql.query(
                SimpleSQLiteQuery(
                    "SELECT substr(png, ?, ?) FROM `$MAPS_TABLE` WHERE `key` = ?",
                    arrayOf<Any?>(got + 1, BLOB_CHUNK, key),
                ),
            ).use { c -> if (c.moveToNext()) c.getBlob(0) else null } ?: break
            if (slice.isEmpty()) break
            zip.write(slice)
            got += slice.size
        }
        zip.closeEntry()
    }

    /** Comfortably inside the ~2 MB cursor window, and few enough queries to not matter. */
    private const val BLOB_CHUNK = 512 * 1024

    /** Put the base maps back — the row from the index, the pixels from the file beside it. */
    private fun importCutouts(entries: Map<String, ByteArray>, db: AppDatabase): Int {
        val raw = entries["$MAPS_DIR/index.ndjson"] ?: return 0
        val sql = db.openHelper.writableDatabase
        var count = 0
        sql.beginTransaction()
        try {
            for (line in raw.toString(Charsets.UTF_8).lineSequence()) {
                if (line.isBlank()) continue
                val row = runCatching { json.parseToJsonElement(line).jsonObject }.getOrNull() ?: continue
                val key = row["key"]?.jsonPrimitive?.contentOrNull ?: continue
                // A row whose picture did not come with it is skipped, not written blank: an empty
                // cutout would draw as a hole under every walk in the area, and a missing row makes
                // the app ask 地図 for it again.
                val png = entries["$MAPS_DIR/$key.png"] ?: continue
                val cols = row.keys.toList() + "png"
                val stmt = "INSERT OR REPLACE INTO `$MAPS_TABLE` (" +
                    cols.joinToString(",") { "`$it`" } + ") VALUES (" +
                    cols.joinToString(",") { "?" } + ")"
                val args = arrayOfNulls<Any>(cols.size)
                row.keys.forEachIndexed { i, name ->
                    val p = row.getValue(name).jsonPrimitive
                    args[i] = if (p.isString) p.content else p.content.toLongOrNull() ?: p.content
                }
                args[cols.size - 1] = png
                sql.execSQL(stmt, args)
                count++
            }
            sql.setTransactionSuccessful()
        } finally {
            sql.endTransaction()
        }
        return count
    }

    /**
     * Put the measurement tables back, page by page.
     *
     * `INSERT OR REPLACE`, keyed off whatever the archive's own columns are — the same genericity
     * the export has, so a dump taken before a column existed still imports and one taken after it
     * still carries it. A row already present is replaced rather than duplicated, which makes an
     * import of an overlapping archive idempotent instead of doubling a night.
     */
    private fun importTables(
        entries: Map<String, ByteArray>,
        db: AppDatabase,
        tables: List<String> = HEALTH_TABLES,
        dir: String = HEALTH_DIR,
    ): Int {
        val sql = db.openHelper.writableDatabase
        var total = 0
        for (table in tables) {
            val raw = entries["$dir/$table.ndjson"] ?: continue
            // Lines are ACCUMULATED until they parse, not assumed to be objects one at a time.
            //
            // A JSON object is self-delimiting, so this reads a compact dump and a pretty-printed
            // one identically — which matters because the first archive written was pretty-printed
            // and would otherwise be a file full of rows that silently restore as nothing. A reader
            // that can only read what today's writer produces is a reader that abandons yesterday's
            // backup, and a backup format has to be readable for longer than it is current.
            val rows = sequence {
                val buffer = StringBuilder()
                for (line in raw.toString(Charsets.UTF_8).lineSequence()) {
                    if (line.isBlank() && buffer.isEmpty()) continue
                    buffer.append(line)
                    val parsed = runCatching { json.parseToJsonElement(buffer.toString()).jsonObject }
                        .getOrNull()
                    if (parsed != null) {
                        yield(parsed)
                        buffer.setLength(0)
                    }
                }
            }
            sql.beginTransaction()
            try {
                for (row in rows) {
                    if (row.isEmpty()) continue
                    val cols = row.keys.toList()
                    val stmt = "INSERT OR REPLACE INTO `$table` (" +
                        cols.joinToString(",") { "`$it`" } + ") VALUES (" +
                        cols.joinToString(",") { "?" } + ")"
                    // Bound as Any, deliberately: SQLite is typed per VALUE, so a column can hold
                    // a long in one row and a double in the next, and the archive's own JSON is the
                    // only thing that knows which this one was.
                    val args = arrayOfNulls<Any>(cols.size)
                    cols.forEachIndexed { i, name ->
                        val value = row.getValue(name)
                        // A blob came out as `{"b64": …}`, and only ever as that. Anything else is
                        // read as the scalar it was written as.
                        val blob = (value as? JsonObject)?.get("b64")?.jsonPrimitive?.contentOrNull
                        if (blob != null) {
                            args[i] = runCatching {
                                android.util.Base64.decode(blob, android.util.Base64.NO_WRAP)
                            }.getOrNull()
                            return@forEachIndexed
                        }
                        val p = value.jsonPrimitive
                        args[i] = when {
                            p.isString -> p.content
                            p.content == "true" -> 1L
                            p.content == "false" -> 0L
                            p.content.contains('.') || p.content.contains('e', ignoreCase = true) ->
                                p.content.toDoubleOrNull() ?: p.content
                            else -> p.content.toLongOrNull() ?: p.content
                        }
                    }
                    sql.execSQL(stmt, args)
                    total++
                }
                sql.setTransactionSuccessful()
            } finally {
                sql.endTransaction()
            }
        }
        return total
    }

    /**
     * Write a directory TREE into the archive under [entryDir], skipping what [skip] rejects.
     *
     * [skip] is asked about the path relative to [dir] (`captured/HW_PGNSS_BDS`, not the bare
     * name), so a rule about the store's top level cannot reach inside a subdirectory of it.
     *
     * Recursive since 2026-09-09. It was flat, which was fine while the only trees here were
     * `fonts/` and `icons/` — and was silently wrong the moment a category was pointed at a store
     * with a subdirectory in it: the whole of `captured/` would simply not have been written.
     */
    private fun exportDirFiles(
        zip: ZipOutputStream,
        dir: File,
        entryDir: String,
        skip: (String) -> Boolean = { false },
        prefix: String = "",
    ) {
        dir.listFiles()?.sortedBy { it.name }?.forEach { file ->
            val relative = if (prefix.isEmpty()) file.name else "$prefix/${file.name}"
            if (skip(relative)) return@forEach
            when {
                file.isFile -> writeEntry(zip, "$entryDir/$relative", file.readBytes())
                file.isDirectory -> exportDirFiles(zip, file, entryDir, skip, relative)
            }
        }
    }

    /** Type-tagged dump of the named SharedPreferences files: `{file: {key: {"t":…, "v":…}}}`. */
    private suspend fun exportPrefs(
        context: Context,
        files: List<String>,
        db: AppDatabase,
    ): ByteArray {
        // id -> name, read once. Names are what the archive carries; see TASK_ID_PREFS.
        val nameById = if (files.any { it in TASK_ID_PREFS }) {
            db.taskDao().getAll().associate { it.id to it.name }
        } else {
            emptyMap()
        }
        val root = buildJsonObject {
            files.forEach { name ->
                val sp = context.getSharedPreferences(name, Context.MODE_PRIVATE)
                val idKey = TASK_ID_PREFS[name]
                put(name, buildJsonObject {
                    // Only for a phone that has not converted yet: once the preferences hold
                    // `task_names`, the generic loop below writes it like any other string and this
                    // must not write a second, older copy over it.
                    if (idKey != null && !sp.contains(TASK_NAMES_KEY)) {
                        // A task whose row is gone contributes nothing rather than an empty name:
                        // an id that already dangles on THIS phone is not worth carrying to the next.
                        val names = (sp.getString(idKey, "") ?: "").split(",")
                            .mapNotNull { it.trim().toLongOrNull() }
                            .mapNotNull { nameById[it] }
                        if (names.isNotEmpty()) {
                            put(TASK_NAMES_KEY, typed("s", JsonPrimitive(names.joinToString(TASK_NAME_SEP))))
                        }
                    }
                    sp.all.forEach { (key, value) ->
                        // The raw ids are not written: they would be restored verbatim by any
                        // reader that does not understand the names, which is the bug itself.
                        if (idKey != null && key == idKey) return@forEach
                        val tagged: JsonObject? = when (value) {
                            is Boolean -> typed("b", JsonPrimitive(value))
                            is Int -> typed("i", JsonPrimitive(value))
                            is Long -> typed("l", JsonPrimitive(value))
                            is Float -> typed("f", JsonPrimitive(value))
                            is String -> typed("s", JsonPrimitive(value))
                            is Set<*> -> typed("ss", buildJsonArray {
                                value.filterIsInstance<String>().forEach { add(JsonPrimitive(it)) }
                            })
                            else -> null
                        }
                        if (tagged != null) put(key, tagged)
                    }
                })
            }
        }
        return json.encodeToString(JsonObject.serializer(), root).toByteArray()
    }

    private fun typed(t: String, v: JsonElement): JsonObject =
        buildJsonObject { put("t", JsonPrimitive(t)); put("v", v) }

    // ---- import ------------------------------------------------------------------------------

    data class ImportResult(val summaryLines: List<String>, val restartNeeded: Boolean)

    /** Which categories the archive at [bytes] carries (manifest first, entry names as fallback). */
    fun categoriesIn(bytes: ByteArray): Set<Cat> {
        val entries = readZip(ByteArrayInputStream(bytes))
        val fromManifest = entries["manifest.json"]?.let { m ->
            runCatching {
                json.parseToJsonElement(m.toString(Charsets.UTF_8)).jsonObject["categories"]
                    ?.jsonArray?.mapNotNull { Cat.byId(it.jsonPrimitive.contentOrNull ?: "") }?.toSet()
            }.getOrNull()
        }
        if (!fromManifest.isNullOrEmpty()) return fromManifest
        return Cat.entries.filter { cat ->
            when (cat) {
                Cat.WORKSPACE -> WORKSPACE_ENTRY in entries
                Cat.TASK_ICONS -> entries.keys.any { it.startsWith("$ICONS_DIR/") }
                Cat.HEALTH_DATA -> entries.keys.any { it.startsWith("$HEALTH_DIR/") }
                // Detected by its directory, like the other two that are not a prefs file. Left in
                // the `else` branch it would look for `maps.json`, which nothing ever writes, so an
                // archive with base maps in it would restore everything except them — silently.
                Cat.MAPS -> entries.keys.any { it.startsWith("$MAPS_DIR/") }
                Cat.GENGOSHIMA -> GENGOSHIMA_PREFS_ENTRY in entries ||
                    entries.keys.any { it.startsWith("$GENGOSHIMA_DIR/") || it.startsWith("$GENGOSHIMA_AUDIO_DIR/") }
                Cat.NOTIFICATION_HISTORY -> NOTIFICATION_HISTORY_PREFS_ENTRY in entries ||
                    entries.keys.any { it.startsWith("$NOTIFICATION_HISTORY_DIR/") }
                // A category is present if its preferences are — OR if only its files are. An
                // archive holding just the captured satellite reference is a real archive: it is
                // how a phone that has never built a set is seeded without restoring anything else.
                else -> "${cat.id}.json" in entries ||
                    archiveDirOf(cat)?.let { d -> entries.keys.any { it.startsWith("$d/") } } == true ||
                    (cat == Cat.HEALTH && entries.keys.any { it.startsWith("$GNSS_CAPTURED_DIR/") })
            }
        }.toSet()
    }

    /** Applies the selected categories from the archive. Returns per-category summary lines. */
    suspend fun import(
        context: Context,
        db: AppDatabase,
        bytes: ByteArray,
        cats: Set<Cat>,
    ): ImportResult {
        val entries = readZip(ByteArrayInputStream(bytes))
        val lines = mutableListOf<String>()
        var restartNeeded = false

        for (cat in Cat.entries.filter { it in cats }) {
            when (cat) {
                Cat.WORKSPACE -> {
                    val raw = entries[WORKSPACE_ENTRY] ?: continue
                    val bundle = RuleDeckBundleCodec.decode(raw.toString(Charsets.UTF_8))
                    val report = RuleDeckBundleRepository(db).importBundle(bundle)
                    lines += tr(
                        "%1\$s: %2\$s tasks · %3\$s profiles · %4\$s scenes · %5\$s variables",
                        tr(cat.label), report.insertedTasks, report.insertedProfiles, report.insertedScenes, report.insertedVariables,
                    )
                }
                Cat.TASK_ICONS -> {
                    val n = importDirFiles(entries, ICONS_DIR, File(context.filesDir, "task_icons"))
                    if (n >= 0) { lines += tr("%1\$s: %2\$s", tr(cat.label), n); }
                }
                Cat.HEALTH_DATA -> {
                    val n = importTables(entries, db)
                    if (n > 0) lines += tr("%1\$s: %2\$s rows", tr(cat.label), n)
                }
                Cat.MAPS -> {
                    val n = importCutouts(entries, db)
                    if (n > 0) lines += tr("%1\$s: %2\$s", tr(cat.label), n)
                }
                Cat.GENGOSHIMA -> {
                    val rows = importTables(entries, db, GENGOSHIMA_TABLES, GENGOSHIMA_DIR)
                    // The audio goes back under THIS phone's %Gengoshima_Dir; the next 整理 moves
                    // each file to wherever the restored rows now say it belongs.
                    val audio = File(com.sysadmindoc.ruledeck.core.gengoshima.GengoshimaSettings.last(context).dir)
                    val files = importDirFiles(entries, GENGOSHIMA_AUDIO_DIR, audio)
                    // Absent from archives written before the board existed — that is not a miss.
                    val keys = entries[GENGOSHIMA_PREFS_ENTRY]?.let { importPrefs(context, it, db) } ?: 0
                    if (rows > 0 || files > 0 || keys > 0) {
                        lines += tr("%1\$s: %2\$s rows", tr(cat.label), rows) + (if (files > 0) tr(" · %1\$s files", files) else "") +
                            if (keys > 0) tr(" · %1\$s keys", keys) else ""
                    }
                }
                Cat.NOTIFICATION_HISTORY -> {
                    val rows = importTables(entries, db, NOTIFICATION_HISTORY_TABLES, NOTIFICATION_HISTORY_DIR)
                    val keys = entries[NOTIFICATION_HISTORY_PREFS_ENTRY]?.let { importPrefs(context, it, db) } ?: 0
                    if (rows > 0 || keys > 0) {
                        lines += tr("%1\$s: %2\$s rows", tr(cat.label), rows) + if (keys > 0) tr(" · %1\$s keys", keys) else ""
                    }
                    com.sysadmindoc.ruledeck.core.notifications.NotificationHistory.refresh(context)
                }
                else -> {
                    // The files first, and NOT behind the preferences dump. Reading the JSON first
                    // and bailing out when it is absent made an archive that carries only the
                    // captured satellite reference restore precisely nothing — no error, no line,
                    // no files. Either half on its own is a valid archive; only neither is a miss.
                    val dir = filesDirOf(context, cat)
                    val entryDir = archiveDirOf(cat)
                    var files = if (dir != null && entryDir != null) {
                        importDirFiles(entries, entryDir, dir)
                    } else {
                        -1
                    }
                    // An archive from before the store travelled whole: `gnss_captured/` flat.
                    if (cat == Cat.HEALTH && dir != null) {
                        val legacy = importDirFiles(entries, GNSS_CAPTURED_DIR, File(dir, "captured"))
                        if (legacy > 0) files = maxOf(files, 0) + legacy
                    }
                    val raw = entries["${cat.id}.json"]
                    if (raw == null && files <= 0) continue
                    val n = if (raw == null) 0 else importPrefs(context, raw, db)
                    lines += tr("%1\$s: %2\$s keys", tr(cat.label), n) + if (files > 0) tr(" · %1\$s files", files) else ""
                    restartNeeded = true
                }
            }
        }
        if (lines.isEmpty()) error(tr("No selected categories found in this archive."))
        return ImportResult(lines, restartNeeded)
    }

    /**
     * Restore the tree under `entryDir/` in the archive into [dest].
     *
     * The relative path is KEPT, so `gnss/captured/HW_PGNSS_BDS` lands in `captured/` rather than
     * being flattened on top of the store — and keeping it is what makes the traversal check load
     * bearing rather than decorative. An entry is resolved lexically against [dest] and refused
     * unless it stays inside: a ZIP is an untrusted list of names, and `../../` in one of them is
     * the oldest archive attack there is. Nothing that fails the check is written, and it does not
     * abort the rest of the restore.
     */
    private fun importDirFiles(entries: Map<String, ByteArray>, entryDir: String, dest: File): Int {
        val files = entries.filterKeys { it.startsWith("$entryDir/") && !it.endsWith("/") }
        if (files.isEmpty()) return -1
        val root = dest.canonicalFile
        var n = 0
        files.forEach { (name, bytes) ->
            val relative = name.removePrefix("$entryDir/")
            if (relative.isEmpty()) return@forEach
            val target = File(root, relative).toPath().normalize().toFile()
            if (target != root && !target.path.startsWith(root.path + File.separator)) {
                AppLogger.info("SettingsBackup", "refused an archive entry that escapes $entryDir: $name")
                return@forEach
            }
            target.parentFile?.mkdirs()
            target.writeBytes(bytes)
            n++
        }
        return n
    }

    /** Merges a type-tagged prefs dump back — never clears, so missing keys keep current values. */
    private suspend fun importPrefs(context: Context, raw: ByteArray, db: AppDatabase): Int {
        val root = json.parseToJsonElement(raw.toString(Charsets.UTF_8)).jsonObject
        var n = 0
        root.forEach { (file, values) ->
            val ed = context.getSharedPreferences(file, Context.MODE_PRIVATE).edit() // merge — never clear
            // The names go in AS NAMES — the store speaks names now, so there is nothing to
            // translate and nothing that can go stale between the archive and the preference.
            //
            // They are still CHECKED against this database, because a name that resolves to nothing
            // is the one thing worth saying out loud: a silently shorter list is what made the
            // original fault invisible for a whole restore. Unresolved names are kept rather than
            // dropped — the task may be imported by a later category in the same archive, and a
            // name that matches nothing is inert rather than dangerous, which an id never was.
            if (file in TASK_ID_PREFS) {
                val packed = (values.jsonObject[TASK_NAMES_KEY] as? JsonObject)
                    ?.get("v")?.jsonPrimitive?.contentOrNull
                if (packed != null) {
                    val wanted = packed.split(TASK_NAME_SEP).map { it.trim() }.filter { it.isNotEmpty() }
                    ed.putString(TASK_NAMES_KEY, wanted.joinToString(TASK_NAME_SEP))
                    n++
                    val missing = wanted.filter { db.taskDao().getByNameIgnoreCase(it) == null }
                    if (missing.isNotEmpty()) {
                        AppLogger.info(
                            "SettingsBackup",
                            "$file: ${wanted.size - missing.size} of ${wanted.size} task(s) resolved " +
                                "by name — no such task yet: ${missing.joinToString(", ")}",
                        )
                    }
                }
            }
            values.jsonObject.forEach inner@{ (key, tagged) ->
                // The names have already been turned into ids above; the key itself is not a setting.
                if (key == TASK_NAMES_KEY && file in TASK_ID_PREFS) return@inner
                val obj = tagged as? JsonObject ?: return@inner
                val t = obj["t"]?.jsonPrimitive?.contentOrNull ?: return@inner
                val v = obj["v"] ?: return@inner
                runCatching {
                    when (t) {
                        "b" -> ed.putBoolean(key, v.jsonPrimitive.boolean)
                        "i" -> ed.putInt(key, v.jsonPrimitive.long.toInt())
                        "l" -> ed.putLong(key, v.jsonPrimitive.long)
                        "f" -> ed.putFloat(key, v.jsonPrimitive.double.toFloat())
                        "s" -> ed.putString(key, v.jsonPrimitive.contentOrNull)
                        "ss" -> ed.putStringSet(
                            key,
                            (v as JsonArray).mapNotNull { it.jsonPrimitive.contentOrNull }.toSet(),
                        )
                        else -> return@inner
                    }
                    n++
                }
            }
            ed.apply()
        }
        return n
    }

    // ---- zip helpers -------------------------------------------------------------------------

    /** True when [bytes] starts with the ZIP local-file magic (`PK\x03\x04`). */
    fun isZip(bytes: ByteArray): Boolean =
        bytes.size >= 4 && bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte() &&
            bytes[2] == 0x03.toByte() && bytes[3] == 0x04.toByte()

    /**
     * The workspace-bundle JSON inside a settings ZIP — [WORKSPACE_ENTRY], with any root `*.json`
     * that is not a manifest or a category prefs dump as fallback (a hand-repacked archive).
     */
    fun workspaceJsonFrom(bytes: ByteArray): String {
        val entries = readZip(ByteArrayInputStream(bytes))
        val exact = entries[WORKSPACE_ENTRY]
        if (exact != null) return exact.toString(Charsets.UTF_8)
        val known = setOf("manifest.json") + Cat.entries.map { "${it.id}.json" }
        val fallback = entries.entries.firstOrNull { (name, _) ->
            name.endsWith(".json") && !name.contains('/') && name !in known
        } ?: error(tr("This ZIP carries no workspace export (%1\$s).", WORKSPACE_ENTRY))
        return fallback.value.toString(Charsets.UTF_8)
    }

    /** All entries into memory, bounded per-entry and in total. */
    fun readZip(input: InputStream): Map<String, ByteArray> {
        val out = LinkedHashMap<String, ByteArray>()
        var total = 0L
        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                if (entry.isDirectory) { zip.closeEntry(); continue }
                val buffer = java.io.ByteArrayOutputStream()
                val chunk = ByteArray(DEFAULT_BUFFER_SIZE)
                var entryBytes = 0L
                while (true) {
                    val read = zip.read(chunk)
                    if (read == -1) break
                    entryBytes += read
                    total += read
                    require(entryBytes <= MAX_ENTRY_BYTES) { "archive entry too large: ${entry.name}" }
                    require(total <= MAX_TOTAL_BYTES) { "archive too large" }
                    buffer.write(chunk, 0, read)
                }
                out[entry.name] = buffer.toByteArray()
                zip.closeEntry()
            }
        }
        return out
    }
}
