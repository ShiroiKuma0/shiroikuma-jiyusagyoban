package com.sysadmindoc.ruledeck.core.storage

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Database schema migrations for RuleDeck.
 * Add new migrations here as the schema evolves.
 */
object DatabaseMigrations {
    /**
     * Seeds the workspace every entity defaults to.
     *
     * Shared with the fresh-install callback: a new database is created by Room's generated
     * `createAllTables` and never runs a migration, so seeding this only from MIGRATION_8_9 left
     * fresh installs with no project row at all. `projects.id` is AUTOINCREMENT, so the first
     * project the user created then took id 1 - silently becoming the undeletable Default that
     * owns every existing task and profile.
     */
    const val SEED_DEFAULT_PROJECT =
        "INSERT OR IGNORE INTO `projects` (`id`, `name`, `position`) VALUES (1, 'Default', 0)"


    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE `profiles_new` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `name` TEXT NOT NULL,
                    `enabled` INTEGER NOT NULL,
                    `enterTaskId` INTEGER NOT NULL,
                    `exitTaskId` INTEGER,
                    `cooldownSec` INTEGER NOT NULL,
                    `contextsJson` TEXT NOT NULL,
                    `automationMode` TEXT NOT NULL
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                INSERT INTO `profiles_new` (
                    `id`, `name`, `enabled`, `enterTaskId`, `exitTaskId`, `cooldownSec`,
                    `contextsJson`, `automationMode`
                )
                SELECT
                    `id`, `name`, `enabled`, `enterTaskId`, `exitTaskId`, `cooldownSec`,
                    `contextsJson`, 'SINGLE'
                FROM `profiles`
                """.trimIndent(),
            )
            db.execSQL("DROP TABLE `profiles`")
            db.execSQL("ALTER TABLE `profiles_new` RENAME TO `profiles`")
        }
    }
    
    /**
     * Get all configured migrations in order.
     */
    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("""
                CREATE TABLE IF NOT EXISTS `edit_history` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `entityType` TEXT NOT NULL,
                    `entityId` INTEGER NOT NULL,
                    `previousJson` TEXT NOT NULL,
                    `timestamp` INTEGER NOT NULL
                )
            """.trimIndent())
        }
    }

    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Typed run-log trigger source columns (nullable; legacy rows keep NULL).
            db.execSQL("ALTER TABLE run_logs ADD COLUMN source TEXT")
            db.execSQL("ALTER TABLE run_logs ADD COLUMN sourceLabel TEXT")
        }
    }

    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Projects: a top-level grouping for profiles/tasks/scenes. New `projects` table plus a
            // nullable `projectId` on each groupable table (legacy rows keep NULL = Unfiled).
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `projects` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`name` TEXT NOT NULL, " +
                    "`color` INTEGER, " +
                    "`sortOrder` INTEGER NOT NULL, " +
                    "`description` TEXT NOT NULL)"
            )
            db.execSQL("ALTER TABLE profiles ADD COLUMN projectId INTEGER")
            db.execSQL("ALTER TABLE tasks ADD COLUMN projectId INTEGER")
            db.execSQL("ALTER TABLE scenes ADD COLUMN projectId INTEGER")
        }
    }

    val MIGRATION_5_6 = object : Migration(5, 6) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Manual sort order per tab: a `position` column on each groupable table. Seed it from
            // the row id so the existing (insertion) order is preserved as the initial manual order.
            for (table in listOf("profiles", "tasks", "scenes")) {
                db.execSQL("ALTER TABLE $table ADD COLUMN position INTEGER NOT NULL DEFAULT 0")
                db.execSQL("UPDATE $table SET position = id")
            }
        }
    }

    val MIGRATION_6_7 = object : Migration(6, 7) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Project-scoped, persistent variables. Re-key the `variables` table from (name) to
            // (projectId, name) and drop `isGlobal`. Existing rows become super-globals (projectId 0).
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `variables_new` (" +
                    "`projectId` INTEGER NOT NULL, " +
                    "`name` TEXT NOT NULL, " +
                    "`value` TEXT NOT NULL, " +
                    "PRIMARY KEY(`projectId`, `name`))"
            )
            db.execSQL("INSERT OR REPLACE INTO `variables_new` (`projectId`, `name`, `value`) SELECT 0, `name`, `value` FROM `variables`")
            db.execSQL("DROP TABLE `variables`")
            db.execSQL("ALTER TABLE `variables_new` RENAME TO `variables`")
        }
    }

    val MIGRATION_7_8 = object : Migration(7, 8) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Scene panel styling: optional background colour, corner radius and modal scrim darkness.
            db.execSQL("ALTER TABLE scenes ADD COLUMN bgColor TEXT")
            db.execSQL("ALTER TABLE scenes ADD COLUMN cornerRadiusDp INTEGER NOT NULL DEFAULT 16")
            db.execSQL("ALTER TABLE scenes ADD COLUMN scrimAlpha INTEGER NOT NULL DEFAULT 55")
        }
    }

    val MIGRATION_8_9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Scene panel border (colour + thickness).
            db.execSQL("ALTER TABLE scenes ADD COLUMN borderColor TEXT")
            db.execSQL("ALTER TABLE scenes ADD COLUMN borderWidth INTEGER NOT NULL DEFAULT 0")
        }
    }

    val MIGRATION_9_10 = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Per-scene default presentation (used by scene.show when the matching arg is omitted).
            db.execSQL("ALTER TABLE scenes ADD COLUMN defaultPosition TEXT NOT NULL DEFAULT 'center'")
            db.execSQL("ALTER TABLE scenes ADD COLUMN defaultModal INTEGER NOT NULL DEFAULT 1")
            db.execSQL("ALTER TABLE scenes ADD COLUMN defaultDismissOnOutside INTEGER NOT NULL DEFAULT 1")
        }
    }

    val MIGRATION_10_11 = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Per-item UI metadata (notes + group membership) and foldable groups — shared across all tabs.
            // CREATE statements match Room's exported v11 schema exactly (so the runtime identity hash matches).
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `item_meta` (`tab` TEXT NOT NULL, `itemId` INTEGER NOT NULL, " +
                    "`groupId` INTEGER, `note` TEXT NOT NULL, `noteExpanded` INTEGER NOT NULL, " +
                    "`position` INTEGER NOT NULL, PRIMARY KEY(`tab`, `itemId`))"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `item_groups` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`projectId` INTEGER, `tab` TEXT NOT NULL, `name` TEXT NOT NULL, `note` TEXT NOT NULL, " +
                    "`position` INTEGER NOT NULL, `expanded` INTEGER NOT NULL, `noteExpanded` INTEGER NOT NULL)"
            )
        }
    }

    val MIGRATION_11_12 = object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Generalise item_meta's per-item key from Long itemId to String itemKey (covers name-keyed
            // tabs like widgets). Recreate + copy, casting the old numeric ids to text. createSql matches
            // Room's exported v12 schema exactly.
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `item_meta_new` (`tab` TEXT NOT NULL, `itemKey` TEXT NOT NULL, " +
                    "`groupId` INTEGER, `note` TEXT NOT NULL, `noteExpanded` INTEGER NOT NULL, " +
                    "`position` INTEGER NOT NULL, PRIMARY KEY(`tab`, `itemKey`))"
            )
            db.execSQL(
                "INSERT INTO `item_meta_new` (`tab`, `itemKey`, `groupId`, `note`, `noteExpanded`, `position`) " +
                    "SELECT `tab`, CAST(`itemId` AS TEXT), `groupId`, `note`, `noteExpanded`, `position` FROM `item_meta`"
            )
            db.execSQL("DROP TABLE `item_meta`")
            db.execSQL("ALTER TABLE `item_meta_new` RENAME TO `item_meta`")
        }
    }

    val MIGRATION_12_13 = object : Migration(12, 13) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Nested groups: a group may point at an enclosing parent group (null = top level).
            db.execSQL("ALTER TABLE item_groups ADD COLUMN parentGroupId INTEGER")
        }
    }

    val MIGRATION_13_14 = object : Migration(13, 14) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Profiles now link their enter/exit task by NAME too (resolved first, the id is the fallback),
            // so re-importing a task — which re-ids it — no longer orphans the profile ("Missing task #N").
            db.execSQL("ALTER TABLE profiles ADD COLUMN enterTaskName TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE profiles ADD COLUMN exitTaskName TEXT NOT NULL DEFAULT ''")
            // Backfill from the currently-linked task ids so existing (valid) links become name-bound.
            db.execSQL("UPDATE profiles SET enterTaskName = COALESCE((SELECT name FROM tasks WHERE tasks.id = profiles.enterTaskId), '')")
            db.execSQL("UPDATE profiles SET exitTaskName = COALESCE((SELECT name FROM tasks WHERE tasks.id = profiles.exitTaskId), '')")
        }
    }

    val MIGRATION_14_15 = object : Migration(14, 15) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Per-task custom icon: absolute path to a saved PNG, used as the home-screen shortcut icon
            // (and shown next to the task in-app). null = use 自由作業盤's launcher icon.
            db.execSQL("ALTER TABLE tasks ADD COLUMN iconPath TEXT")
        }
    }

    val MIGRATION_15_16 = object : Migration(15, 16) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Per-task flag: running this task queues a "freeze" bubble for the app it launches.
            db.execSQL("ALTER TABLE tasks ADD COLUMN freezeBubble INTEGER NOT NULL DEFAULT 0")
        }
    }

    // Enforce name uniqueness at the DB level: (projectId, name) unique for tasks/profiles/scenes, name
    // unique for projects (mirrors the editors' UI check). SQLite treats NULL projectId (Unfiled) as
    // distinct, so only filed rows are constrained here — the UI covers Unfiled. Self-heals first: any
    // pre-existing collision is renamed "<name> (<id>)" so the unique index can never fail to build.
    val MIGRATION_16_17 = object : Migration(16, 17) {
        override fun migrate(db: SupportSQLiteDatabase) {
            for (table in listOf("tasks", "profiles", "scenes")) {
                db.execSQL(
                    "UPDATE $table SET name = name || ' (' || id || ')' WHERE projectId IS NOT NULL AND " +
                        "id NOT IN (SELECT MIN(id) FROM $table WHERE projectId IS NOT NULL GROUP BY projectId, name)"
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_${table}_projectId_name` ON `$table` (`projectId`, `name`)")
            }
            db.execSQL(
                "UPDATE projects SET name = name || ' (' || id || ')' WHERE " +
                    "id NOT IN (SELECT MIN(id) FROM projects GROUP BY name)"
            )
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_projects_name` ON `projects` (`name`)")
        }
    }

    // Upstream's v5→6 (variables.isSecret), renumbered onto the fork chain (identical column add on
    // the fork's re-keyed (projectId, name) table). Upstream's name-based masking backfill is
    // deliberately NOT applied: it flags any name containing "key"/"auth"/…, which would mark (and
    // then irreversibly encrypt) working fork globals like the 物理鍵 `Pkey_*` family. In this fork
    // a variable becomes secret only by explicit choice in the Variables vault.
    val MIGRATION_17_18 = object : Migration(17, 18) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE variables ADD COLUMN isSecret INTEGER NOT NULL DEFAULT 0")
        }
    }

    // Upstream's v6→7 (imported-profile first-enable risk gating), renumbered onto the fork chain.
    val MIGRATION_18_19 = object : Migration(18, 19) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "ALTER TABLE profiles ADD COLUMN requiresRiskAcknowledgement INTEGER NOT NULL DEFAULT 0",
            )
        }
    }

    // Upstream's v7→8 (run_logs/edit_history indexes), renumbered onto the fork chain.
    val MIGRATION_19_20 = object : Migration(19, 20) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Index names must match Room's generated names for the @Entity indices.
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_run_logs_timestamp` ON `run_logs` (`timestamp`)")
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_edit_history_entityType_entityId` " +
                    "ON `edit_history` (`entityType`, `entityId`)",
            )
        }
    }

    /**
     * Band health history: four tables for the Hume Band V2 sync.
     *
     * Every statement below is Room's OWN generated SQL, lifted verbatim out of
     * app/schemas/…/21.json with the literal table name substituted for ${TABLE_NAME}. Hand-writing
     * it is how you get an identity-hash mismatch at runtime — the column order, the NOT NULL flags
     * and the index name all have to match what Room expects byte for byte.
     */
    val MIGRATION_20_21 = object : Migration(20, 21) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `band_samples` (`metric` TEXT NOT NULL, " +
                    "`localTs` INTEGER NOT NULL, `epochMs` INTEGER NOT NULL, `value` REAL NOT NULL, " +
                    "`syncId` INTEGER NOT NULL, PRIMARY KEY(`metric`, `localTs`))",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_band_samples_metric_epochMs` " +
                    "ON `band_samples` (`metric`, `epochMs`)",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `band_daily` (`localDate` INTEGER NOT NULL, " +
                    "`steps` INTEGER NOT NULL, `distanceM` REAL NOT NULL, `calories` REAL NOT NULL, " +
                    "`rawExercise` INTEGER NOT NULL, `rawTail` TEXT NOT NULL, `syncId` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`localDate`))",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `band_sleep` (`startLocalTs` INTEGER NOT NULL, " +
                    "`minutes` INTEGER NOT NULL, `stages` TEXT NOT NULL, `syncId` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`startLocalTs`))",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `band_syncs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`startedAt` INTEGER NOT NULL, `finishedAt` INTEGER NOT NULL, `ok` INTEGER NOT NULL, " +
                    "`address` TEXT NOT NULL, `firmware` TEXT, `battery` INTEGER, `mtu` INTEGER, " +
                    "`requestedFrom` INTEGER NOT NULL, `source` TEXT NOT NULL, `statsJson` TEXT NOT NULL, " +
                    "`message` TEXT NOT NULL)",
            )
        }
    }

    /**
     * Upstream v10, renumbered onto the end of the fork chain: durable undo/redo for task, profile,
     * and scene edits. Upstream's own 8→9 (the projects table and projectId columns) is NOT repeated
     * here — the fork already introduced projects in its own chain, so only the edit_history columns
     * are genuinely new.
     */
    val MIGRATION_21_22 = object : Migration(21, 22) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `edit_history` ADD COLUMN `nextJson` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `edit_history` ADD COLUMN `isUndone` INTEGER NOT NULL DEFAULT 0")
        }
    }

    /**
     * Upstream v10→v15, renumbered onto the end of the fork chain as 22→27.
     *
     * The fork chain already occupies 1..22, and upstream's own 10..15 mean entirely different
     * things, so the pairs cannot be merged by number — only appended. Upstream declares its
     * 10→11 … 13→14 as generated AutoMigrations; the fork has never used AutoMigration (its
     * @Database declares none), so each is written out as explicit SQL here instead.
     */
    val MIGRATION_22_23 = object : Migration(22, 23) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE run_logs ADD COLUMN executionId TEXT")
            db.execSQL("ALTER TABLE run_logs ADD COLUMN replayOf TEXT")
            db.execSQL("ALTER TABLE run_logs ADD COLUMN held INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE run_logs ADD COLUMN heldPayload TEXT")
            db.execSQL("ALTER TABLE run_logs ADD COLUMN heldPolicy TEXT")
            db.execSQL("ALTER TABLE run_logs ADD COLUMN starred INTEGER NOT NULL DEFAULT 0")
        }
    }

    val MIGRATION_23_24 = object : Migration(23, 24) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE profiles ADD COLUMN priority INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE profiles ADD COLUMN gracePeriodSec INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE profiles ADD COLUMN lifetime TEXT NOT NULL DEFAULT 'NEVER'")
            db.execSQL("ALTER TABLE profiles ADD COLUMN expiresAtMs INTEGER")
            db.execSQL("ALTER TABLE profiles ADD COLUMN lifetimeConsumed INTEGER NOT NULL DEFAULT 0")
        }
    }

    val MIGRATION_24_25 = object : Migration(24, 25) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // DEFAULT NULL is not decoration: the entity declares @ColumnInfo(defaultValue = "NULL"),
            // so Room's schema validation compares the column's stored default against the string
            // "NULL" and rejects the whole upgrade if the column was added without one. Upstream
            // never had to write this out because it declares these as generated AutoMigrations; the
            // fork registers every migration by hand, so the DDL has to say it.
            db.execSQL("ALTER TABLE profiles ADD COLUMN maxActiveExecutions INTEGER DEFAULT NULL")
            db.execSQL("ALTER TABLE profiles ADD COLUMN burstLimit INTEGER DEFAULT NULL")
            db.execSQL("ALTER TABLE profiles ADD COLUMN overflowPolicy TEXT NOT NULL DEFAULT 'LOG'")
        }
    }

    val MIGRATION_25_26 = object : Migration(25, 26) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE profiles ADD COLUMN fallbackTaskId INTEGER DEFAULT NULL")
        }
    }

    val MIGRATION_26_27 = object : Migration(26, 27) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `execution_journal` (
                    `executionId` TEXT NOT NULL,
                    `taskId` INTEGER NOT NULL,
                    `taskName` TEXT NOT NULL,
                    `source` TEXT NOT NULL,
                    `sourceLabel` TEXT,
                    `profileId` INTEGER,
                    `replayOf` TEXT,
                    `parentExecutionId` TEXT,
                    `producer` TEXT NOT NULL,
                    `startedAtMs` INTEGER NOT NULL,
                    `updatedAtMs` INTEGER NOT NULL,
                    `lastStepIndex` INTEGER,
                    `lastStepLabel` TEXT,
                    `state` TEXT NOT NULL,
                    `terminalReason` TEXT,
                    `terminalAtMs` INTEGER,
                    `runLogWritten` INTEGER NOT NULL DEFAULT 0,
                    PRIMARY KEY(`executionId`)
                )
                """.trimIndent(),
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_execution_journal_state` ON `execution_journal` (`state`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_execution_journal_updatedAtMs` ON `execution_journal` (`updatedAtMs`)")
        }
    }

    /**
     * Adds the Huawei band's own tables. **Purely additive** — no existing table is altered, so no
     * Hume row is rewritten and nothing can lose its device association. The two bands stay
     * separate until 白い熊 is confident the Huawei data is complete.
     */
    val MIGRATION_27_28 = object : Migration(27, 28) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `huawei_samples` (
                    `metric` TEXT NOT NULL,
                    `epochSeconds` INTEGER NOT NULL,
                    `value` REAL NOT NULL,
                    `syncId` INTEGER NOT NULL,
                    PRIMARY KEY(`metric`, `epochSeconds`)
                )
                """.trimIndent(),
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_huawei_samples_epochSeconds` " +
                    "ON `huawei_samples` (`epochSeconds`)",
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `huawei_syncs` (
                    `id` INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
                    `startedAt` INTEGER NOT NULL,
                    `finishedAt` INTEGER NOT NULL,
                    `ok` INTEGER NOT NULL,
                    `address` TEXT NOT NULL,
                    `firmware` TEXT,
                    `battery` INTEGER,
                    `requestedFrom` INTEGER NOT NULL,
                    `requestedTo` INTEGER NOT NULL,
                    `recordCount` INTEGER NOT NULL,
                    `recordsFetched` INTEGER NOT NULL,
                    `oldestReturnedSeconds` INTEGER,
                    `samplesWritten` INTEGER NOT NULL,
                    `source` TEXT NOT NULL,
                    `message` TEXT NOT NULL
                )
                """.trimIndent(),
            )
        }
    }

    /**
     * v29 — the Huawei band's sleep segments. Additive: no existing table is touched.
     *
     * No column here carries a `defaultValue`, so nothing needs a `DEFAULT` clause spelled out — the
     * trap that makes a hand-written migration open cleanly on a fresh install and throw on every
     * device holding the old database.
     */
    val MIGRATION_28_29 = object : Migration(28, 29) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `huawei_sleep` (
                    `startSeconds` INTEGER NOT NULL,
                    `durationSeconds` INTEGER NOT NULL,
                    `stage` INTEGER NOT NULL,
                    `sessionStart` INTEGER NOT NULL,
                    `sessionEnd` INTEGER NOT NULL,
                    `syncId` INTEGER NOT NULL,
                    PRIMARY KEY(`startSeconds`)
                )
                """.trimIndent(),
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_huawei_sleep_sessionStart` " +
                    "ON `huawei_sleep` (`sessionStart`)",
            )
        }
    }

    /**
     * The band's workouts move off shared storage and into the database.
     *
     * Purely additive — three new tables, nothing existing altered — which is the only kind of
     * migration that cannot lose a row. The data that was in `[666][147] tracks` is read in by the
     * app on first run rather than here: it lives in files this SQL cannot reach, and a migration
     * that silently half-imported would be worse than one that does not try.
     */
    val MIGRATION_29_30 = object : Migration(29, 30) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `huawei_workouts` (
                    `startSeconds` INTEGER NOT NULL,
                    `number` INTEGER NOT NULL,
                    `endSeconds` INTEGER,
                    `durationSeconds` INTEGER,
                    `sportType` INTEGER,
                    `kind` TEXT NOT NULL,
                    `distanceMetres` INTEGER,
                    `steps` INTEGER,
                    `calories` INTEGER,
                    `elevationGainDm` INTEGER,
                    `meanSpeedDmS` INTEGER,
                    `intervalSeconds` INTEGER NOT NULL,
                    `sampleCount` INTEGER NOT NULL,
                    `trackPoints` INTEGER NOT NULL,
                    `recovery` BLOB,
                    `splitsJson` TEXT,
                    `note` TEXT,
                    `stops` INTEGER,
                    `trackId` TEXT,
                    `chizuJson` TEXT,
                    `cutoutKey` TEXT,
                    PRIMARY KEY(`startSeconds`)
                )
                """.trimIndent(),
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_huawei_workouts_sportType` " +
                    "ON `huawei_workouts` (`sportType`)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_huawei_workouts_number` " +
                    "ON `huawei_workouts` (`number`)",
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `huawei_workout_blobs` (
                    `startSeconds` INTEGER NOT NULL,
                    `name` TEXT NOT NULL,
                    `payload` BLOB NOT NULL,
                    PRIMARY KEY(`startSeconds`, `name`)
                )
                """.trimIndent(),
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `huawei_map_cutouts` (
                    `key` TEXT NOT NULL,
                    `zoom` INTEGER NOT NULL,
                    `tileX` INTEGER NOT NULL,
                    `tileY` INTEGER NOT NULL,
                    `tilesW` INTEGER NOT NULL,
                    `tilesH` INTEGER NOT NULL,
                    `tilePx` INTEGER NOT NULL,
                    `png` BLOB NOT NULL,
                    `fetchedAtSeconds` INTEGER NOT NULL,
                    PRIMARY KEY(`key`)
                )
                """.trimIndent(),
            )
        }
    }

    /**
     * `tasks.enabled` — a task that is kept but does not run.
     *
     * The DEFAULT is spelled out because the entity declares `@ColumnInfo(defaultValue = "1")`, and
     * Room validates the live database against its exported schema at OPEN time: a column added
     * without the default matches on a fresh install and throws on every existing one, which is a
     * failure only a device holding the old database can show.
     */
    val MIGRATION_30_31 = object : Migration(30, 31) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `tasks` ADD COLUMN `enabled` INTEGER NOT NULL DEFAULT 1")
        }
    }

    /**
     * `huawei_beats` — the band's per-beat RR series.
     *
     * Purely additive: a new table, nothing altered, so an existing database keeps every row it has.
     *
     * **The DEFAULTs are spelled out because the entity declares them.** Room validates the live
     * database against its exported JSON at OPEN time, and a mismatch as small as a missing default
     * throws rather than opening — on a device holding the old database, where a clean build and a
     * fresh install both pass. Upstream never meets this because it generates `AutoMigration`s; this
     * fork registers every migration by hand, so the `ALTER`/`CREATE` has to state what the entity
     * states. See `scripts/check-room-migration.py --all`.
     */
    val MIGRATION_31_32 = object : Migration(31, 32) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `huawei_beats` (" +
                    "`startSeconds` INTEGER NOT NULL, " +
                    "`endSeconds` INTEGER NOT NULL, " +
                    "`beatCount` INTEGER NOT NULL, " +
                    "`exact` INTEGER NOT NULL, " +
                    "`intervals` BLOB NOT NULL, " +
                    "`syncId` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`startSeconds`))",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_huawei_beats_startSeconds` " +
                    "ON `huawei_beats` (`startSeconds`)",
            )
        }
    }

    /**
     * 言語島's four tables. Additive only: nothing existing is touched. The statements are Room's own
     * generated SQL from `33.json`, copied verbatim so the migrated schema cannot differ from a fresh
     * one — which `scripts/check-room-migration.py --all` replays to confirm.
     */
    val MIGRATION_32_33 = object : Migration(32, 33) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `gengoshima_islands` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `position` INTEGER NOT NULL, `nameEn` TEXT NOT NULL, `nameJa` TEXT NOT NULL, `register` TEXT NOT NULL, `status` TEXT NOT NULL, `intervalDays` REAL NOT NULL, `ease` REAL NOT NULL, `nextReview` INTEGER, `lastReview` INTEGER, `dirName` TEXT, `createdAt` INTEGER NOT NULL)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_gengoshima_islands_position` ON `gengoshima_islands` (`position`)",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `gengoshima_sentences` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `islandId` INTEGER NOT NULL, `position` INTEGER NOT NULL, `en` TEXT NOT NULL, `ja` TEXT NOT NULL, `tokensJson` TEXT NOT NULL, `state` TEXT NOT NULL, `jaEdited` INTEGER NOT NULL, `audioPath` TEXT NOT NULL, `audioHash` TEXT NOT NULL, `durationMs` INTEGER NOT NULL, `error` TEXT NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_gengoshima_sentences_islandId_position` ON `gengoshima_sentences` (`islandId`, `position`)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_gengoshima_sentences_state` ON `gengoshima_sentences` (`state`)",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `gengoshima_sessions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `startedAt` INTEGER NOT NULL, `endedAt` INTEGER, `mode` TEXT NOT NULL, `islandIds` TEXT NOT NULL, `sentencesPlayed` INTEGER NOT NULL, `listenedMs` INTEGER NOT NULL)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_gengoshima_sessions_startedAt` ON `gengoshima_sessions` (`startedAt`)",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `gengoshima_plays` (`sessionId` INTEGER NOT NULL, `sentenceId` INTEGER NOT NULL, `count` INTEGER NOT NULL, PRIMARY KEY(`sessionId`, `sentenceId`))",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_gengoshima_plays_sentenceId` ON `gengoshima_plays` (`sentenceId`)",
            )
        }
    }

    /**
     * 言語島, part two: permanent uuids (what 白い熊 暗記's notes and decks are keyed by), the English
     * audio beside the Japanese, the per-sentence Anki sync state, and a table of deletions the sync
     * still has to pass on. Additive; every DEFAULT is spelled out, as Room expects it in 34.json.
     * Existing islands and sentences get a uuid here — random, as new rows get one in code.
     */
    val MIGRATION_33_34 = object : Migration(33, 34) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `gengoshima_islands` ADD COLUMN `uuid` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `gengoshima_sentences` ADD COLUMN `uuid` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `gengoshima_sentences` ADD COLUMN `enAudioPath` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `gengoshima_sentences` ADD COLUMN `enAudioHash` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `gengoshima_sentences` ADD COLUMN `enDurationMs` INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE `gengoshima_sentences` ADD COLUMN `ankiHash` TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE `gengoshima_sentences` ADD COLUMN `ankiNid` INTEGER DEFAULT NULL")
            // A random version-4 uuid per existing row (spelled out twice: the replay script reads
            // literal SQL, not Kotlin templates).
            db.execSQL(
                "UPDATE `gengoshima_islands` SET `uuid` = lower(hex(randomblob(4)) || '-' || hex(randomblob(2)) || '-4' || substr(hex(randomblob(2)), 2) || '-' || substr('89ab', 1 + (abs(random()) % 4), 1) || substr(hex(randomblob(2)), 2) || '-' || hex(randomblob(6))) WHERE `uuid` = ''",
            )
            db.execSQL(
                "UPDATE `gengoshima_sentences` SET `uuid` = lower(hex(randomblob(4)) || '-' || hex(randomblob(2)) || '-4' || substr(hex(randomblob(2)), 2) || '-' || substr('89ab', 1 + (abs(random()) % 4), 1) || substr(hex(randomblob(2)), 2) || '-' || hex(randomblob(6))) WHERE `uuid` = ''",
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `gengoshima_tombstones` (`uuid` TEXT NOT NULL, `kind` TEXT NOT NULL, " +
                    "`deletedAt` INTEGER NOT NULL, PRIMARY KEY(`uuid`))",
            )
        }
    }

    /**
     * 言語島's 未分類 inbox: sentences handed in by kxkb after a walk capture, waiting for an island.
     * Additive; the SQL is Room's own from `35.json`.
     */
    val MIGRATION_34_35 = object : Migration(34, 35) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `gengoshima_inbox` (`uuid` TEXT NOT NULL, `en` TEXT NOT NULL, `recognized` TEXT NOT NULL, `language` TEXT NOT NULL, `capturedAt` INTEGER NOT NULL, `receivedAt` INTEGER NOT NULL, `islandId` INTEGER, `newIslandName` TEXT NOT NULL, `newIslandRegister` TEXT NOT NULL, `proposed` INTEGER NOT NULL, `state` TEXT NOT NULL, `sentenceId` INTEGER, PRIMARY KEY(`uuid`))",
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_gengoshima_inbox_state` ON `gengoshima_inbox` (`state`)")
        }
    }

    /**
     * 言語島: the language a sentence was written or spoken in — `en` or `cs` — so a Czech walk
     * sentence stays Czech after it is filed into an island (kxkb contract §7). Additive; every
     * existing sentence was English.
     */
    val MIGRATION_35_36 = object : Migration(35, 36) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `gengoshima_sentences` ADD COLUMN `language` TEXT NOT NULL DEFAULT 'en'")
        }
    }

    /**
     * `huawei_ecg` — the Watch D3's ECG recordings, one row per recording, the trace as a blob.
     * Additive only: a new table, nothing touched. No column declares a default, so none is stated.
     */
    val MIGRATION_36_37 = object : Migration(36, 37) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `huawei_ecg` (" +
                    "`startSeconds` INTEGER NOT NULL, " +
                    "`endSeconds` INTEGER NOT NULL, " +
                    "`verdict` INTEGER NOT NULL, " +
                    "`meanHr` INTEGER NOT NULL, " +
                    "`analysisVersion` TEXT NOT NULL, " +
                    "`sampleRate` INTEGER NOT NULL, " +
                    "`sampleCount` INTEGER NOT NULL, " +
                    "`samples` BLOB NOT NULL, " +
                    "`syncId` INTEGER NOT NULL, " +
                    "PRIMARY KEY(`startSeconds`))",
            )
        }
    }

    /**
     * `gengoshima_sentences.wordsEdited` — the word split was edited by hand in the island editor, so
     * no run splits the sentence again. Additive; the entity declares the default, so it is spelt out.
     */
    val MIGRATION_37_38 = object : Migration(37, 38) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `gengoshima_sentences` ADD COLUMN `wordsEdited` INTEGER NOT NULL DEFAULT 0")
        }
    }

    /** `body_weight` — 健康's typed-in weighings, one row per reading. A new table, nothing else touched. */
    val MIGRATION_38_39 = object : Migration(38, 39) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `body_weight` (" +
                    "`epochMs` INTEGER NOT NULL, " +
                    "`kg` REAL NOT NULL, " +
                    "PRIMARY KEY(`epochMs`))",
            )
        }
    }

    /**
     * 言語島 語彙: the `gengoshima_vocab` table (one term of 白い熊's vocabulary per row, with 辞書's
     * cached answer) and `gengoshima_sentences.vocabId`, which marks a sentence as a term's example.
     * Additive; the CREATE statements are Room's own from `40.json`, the DEFAULT spelt out.
     */
    val MIGRATION_39_40 = object : Migration(39, 40) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `gengoshima_vocab` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `uuid` TEXT NOT NULL, `islandId` INTEGER NOT NULL, `position` INTEGER NOT NULL, `term` TEXT NOT NULL, `reading` TEXT NOT NULL, `meaning` TEXT NOT NULL, `note` TEXT NOT NULL, `starred` INTEGER NOT NULL, `jishoJson` TEXT NOT NULL, `jishoAt` INTEGER NOT NULL, `createdAt` INTEGER NOT NULL, `updatedAt` INTEGER NOT NULL)",
            )
            db.execSQL(
                "CREATE INDEX IF NOT EXISTS `index_gengoshima_vocab_islandId_position` ON `gengoshima_vocab` (`islandId`, `position`)",
            )
            db.execSQL("ALTER TABLE `gengoshima_sentences` ADD COLUMN `vocabId` INTEGER DEFAULT NULL")
        }
    }

    /**
     * Upstream's 15→16 (cb3b4c60 sync, 2026-11-22), renumbered onto the end of the fork chain: two
     * indexes on `run_logs`, so the run log's task filter and the cut-off-run lookup at start stop
     * reading the whole table. Index-only; nothing carries a DEFAULT.
     */
    val MIGRATION_40_41 = object : Migration(40, 41) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_run_logs_taskId` ON `run_logs` (`taskId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_run_logs_executionId` ON `run_logs` (`executionId`)")
        }
    }

    /**
     * `notification_history` — 通知履歴, one row per notification that arrived. A new table with its
     * three indices, nothing else touched. The statements are Room's own from `42.json`.
     */
    val MIGRATION_41_42 = object : Migration(41, 42) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS `notification_history` (" +
                    "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "`notifKey` TEXT NOT NULL, " +
                    "`pkg` TEXT NOT NULL, " +
                    "`appLabel` TEXT NOT NULL, " +
                    "`channelId` TEXT NOT NULL, " +
                    "`title` TEXT NOT NULL, " +
                    "`text` TEXT NOT NULL, " +
                    "`postedAt` INTEGER NOT NULL, " +
                    "`sounded` INTEGER NOT NULL, " +
                    "`protectedContent` INTEGER NOT NULL, " +
                    "`state` TEXT NOT NULL, " +
                    "`closedAt` INTEGER NOT NULL)",
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_notification_history_postedAt` ON `notification_history` (`postedAt`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_notification_history_pkg` ON `notification_history` (`pkg`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_notification_history_notifKey` ON `notification_history` (`notifKey`)")
        }
    }

    /**
     * `projects.icon` — the icon of a project's tab (a catalogue key, or `t:` and one character;
     * empty = chosen from the project's name). The entity declares the default, so it is spelt out.
     */
    val MIGRATION_42_43 = object : Migration(42, 43) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `projects` ADD COLUMN `icon` TEXT NOT NULL DEFAULT ''")
        }
    }

    /**
     * `tasks.kind` — what a task is for where 白い熊 has said so (`hand`, `service`); empty = the app
     * tells by itself. The entity declares the default, so it is spelt out.
     */
    val MIGRATION_43_44 = object : Migration(43, 44) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE `tasks` ADD COLUMN `kind` TEXT NOT NULL DEFAULT ''")
        }
    }

    fun getAllMigrations(): Array<Migration> {
        return arrayOf(
            MIGRATION_1_2,
            MIGRATION_2_3,
            MIGRATION_3_4,
            MIGRATION_4_5,
            MIGRATION_5_6,
            MIGRATION_6_7,
            MIGRATION_7_8,
            MIGRATION_8_9,
            MIGRATION_9_10,
            MIGRATION_10_11,
            MIGRATION_11_12,
            MIGRATION_12_13,
            MIGRATION_13_14,
            MIGRATION_14_15,
            MIGRATION_15_16,
            MIGRATION_16_17,
            MIGRATION_17_18,
            MIGRATION_18_19,
            MIGRATION_19_20,
            MIGRATION_20_21,
            MIGRATION_21_22,
            MIGRATION_22_23,
            MIGRATION_23_24,
            MIGRATION_24_25,
            MIGRATION_25_26,
            MIGRATION_26_27,
            MIGRATION_27_28,
            MIGRATION_28_29,
            MIGRATION_29_30,
            MIGRATION_30_31,
            MIGRATION_31_32,
            MIGRATION_32_33,
            MIGRATION_33_34,
            MIGRATION_34_35,
            MIGRATION_35_36,
            MIGRATION_36_37,
            MIGRATION_37_38,
            MIGRATION_38_39,
            MIGRATION_39_40,
            MIGRATION_40_41,
            MIGRATION_41_42,
            MIGRATION_42_43,
            MIGRATION_43_44,
        )
    }
}

/**
 * Documentation for future schema changes:
 * 
 * Version 1:
 *   - profiles: id, name, enabled, enterTaskId, exitTaskId, cooldownSec, contextsJson
 *   - tasks: id, name, priority, collisionMode, actionsJson
 *   - scenes: id, name, widthDp, heightDp, elementsJson
 *   - variables: name (pk), value, isGlobal
 *   - run_logs: id, taskId, taskName, timestamp, durationMs, success, message
 * 
 * Version 2:
 *   - profiles: adds automationMode (SINGLE, RESTART, QUEUED, PARALLEL)
 *
 * Version 3:
 *   - edit_history: id, entityType, entityId, previousJson, timestamp
 *
 * Version 4:
 *   - run_logs: adds nullable source (typed trigger key) and sourceLabel (human label)
 *
 * Version 5:
 *   - projects: id, name, color (nullable), sortOrder, description
 *   - profiles/tasks/scenes: add nullable projectId (NULL = Unfiled)
 *
 * Versions 6..17: fork chain (manual sort position, variables re-key to (projectId, name),
 *   scene panel styling/border/presentation, task icons, freeze bubbles, name uniqueness, …)
 *   — see the migrations above for the authoritative SQL.
 *
 * Version 18:
 *   - variables: adds isSecret; secret rows store authenticated Keystore ciphertext in value
 *     (upstream v6, renumbered)
 *
 * Version 19:
 *   - profiles: adds requiresRiskAcknowledgement for imported-profile first-enable gating
 *     (upstream v7, renumbered)
 *
 * Version 20:
 *   - run_logs: adds index on timestamp (reactive recent query + retention pruning)
 *   - edit_history: adds composite index on (entityType, entityId)
 *     (upstream v8, renumbered)
 *
 * Version 21 (current):
 *   - band_samples / band_daily / band_sleep / band_syncs: the Hume Band V2 health history.
 *     band_samples is keyed on (metric, localTs) where localTs is the BAND's own wall clock as
 *     yyyyMMddHHmmss — never epoch millis, so a re-sync in another timezone or across a DST
 *     fall-back hour cannot double a row. band_syncs is deliberately never pruned: its value is
 *     the multi-day series that measures the band's ring-buffer depth.
 *
 * Version 22:
 *   - edit_history: adds nextJson and isUndone so per-entity stacks support redo
 *     (upstream v10, renumbered)
 *
 * Version 23:
 *   - run_logs: adds executionId, replayOf, held, heldPayload, heldPolicy, starred — the
 *     admission-rejected HELD rows and their linked manual replay (upstream v11, renumbered)
 *
 * Version 24:
 *   - profiles: adds priority, gracePeriodSec, lifetime, expiresAtMs, lifetimeConsumed —
 *     priority arbitration and never/date/once lifetimes (upstream v12, renumbered)
 *
 * Version 25:
 *   - profiles: adds maxActiveExecutions, burstLimit, overflowPolicy — per-profile execution
 *     admission limits and overflow behaviour (upstream v13, renumbered)
 *
 * Version 26:
 *   - profiles: adds fallbackTaskId, the task run when an execution fails unhandled
 *     (upstream v14, renumbered)
 *
 * Version 27 (current):
 *   - execution_journal: admitted executions persisted with source/lineage and last known step,
 *     so a process death reconciles into one Interrupted run-log outcome (upstream v15,
 *     renumbered)
 *
 * Version 11:
 *   - run_logs: adds execution identity, replay links, bounded held-trigger payload/policy, and
 *     a user star that is exempt from retention pruning
 *
 * Version 12:
 *   - profiles: adds priority, symmetric grace period, lifetime/expiry policy, and persisted
 *     one-shot consumption state
 *
 * Version 13:
 *   - profiles: adds optional active/burst admission overrides and LOG/SILENT overflow policy
 *
 * Version 14:
 *   - profiles: adds an optional fallback task id
 *
 * Version 15:
 *   - execution_journal: persists admitted execution identity, source/lineage, last known step,
 *     terminal state, and whether the corresponding run-log row was written
 *
 * Version 16:
 *   - run_logs: indexes taskId and executionId for the run log's task filter and startup recovery
 *
 * To add a migration:
 * 1. Increment database version in @Database annotation
 * 2. Add new MIGRATION_X_Y class here
 * 3. Update getAllMigrations() to include it
 * 4. Update schema documentation above
 * 5. Update Room's @Database(exportSchema=true) to export new schema
 */
