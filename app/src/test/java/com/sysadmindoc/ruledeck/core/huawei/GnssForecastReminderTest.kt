package com.sysadmindoc.ruledeck.core.huawei

import com.opentasker.core.huawei.AlmanacWatch
import com.opentasker.core.huawei.GnssForecastReminder
import com.opentasker.core.huawei.GnssForecastReminderReceiver
import com.sysadmindoc.ruledeck.ProductionSources
import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.Loc
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The forecast deadline, and the fact that nobody was ever told it.
 *
 * 2026-09-21: 白い熊 walked five hours after the last block of the set on their band, on a phone
 * that held every record needed to know better — the window in a variable, the reason the rebuild
 * had failed in another, and `built-log.txt` beside them. The band's own screen said eighteen hours
 * left. What was missing was not knowledge; it was anyone saying it out loud, before the walk.
 */
class GnssForecastReminderTest {

    /** 2026-09-21 11:59 UTC — the real window end, from `%HUAWEI_PgnssWindow` that evening. */
    private val until = 1789991940000L

    @Test
    fun `the warning comes half a day before the forecast ends`() {
        assertEquals(12 * 60 * 60 * 1000L, GnssForecastReminder.WARN_BEFORE_MS)
        val warnAt = until - GnssForecastReminder.WARN_BEFORE_MS
        assertTrue("the warning must precede the end", warnAt < until)
        assertEquals("2026-09-20 23:59", GnssForecastReminder.utc(warnAt))
        assertEquals("2026-09-21 11:59", GnssForecastReminder.utc(until))
    }

    /**
     * THE BAND COUNTS 72 HOURS FROM RECEIPT — not from our window, and not our last block + 24 h.
     *
     * Measured exactly on 2026-09-21: the band took a set at **19:52 UTC** and its screen read
     * **2 d 23 h** at 20:11, which is 19:52 + 72 h to the minute. The same evening's earlier
     * readings — 18 h and 16 h against a set whose last block was 11:59 — looked like "our last
     * block plus a day" and are the same rule: that set had been built on the 18th and reached the
     * band on the 19th, so counting from receipt put its expiry a day past the data's.
     *
     * **The band over-claims by exactly the delay between building a set and handing it over.**
     */
    @Test
    fun `the band counts its own 72 hours from the moment it took the set`() {
        assertEquals(72, GnssForecastReminder.BAND_WINDOW_HOURS)
        // 2026-09-21 19:52 UTC, the transfer that produced the reading above.
        val received = 1790020320000L
        val at2011 = 1790021460000L
        val claims = received + GnssForecastReminder.BAND_WINDOW_HOURS * 3_600_000L
        assertEquals("2 d 23 h left", GnssForecastReminder.leftLabel(claims, at2011).en)
        assertEquals("残り 2 日 23 時間", GnssForecastReminder.leftLabel(claims, at2011).ja)
        // …against what the data itself covers, which is the number our own panel must show.
        assertEquals("2 d 19 h left", GnssForecastReminder.leftLabel(1790265540000L, at2011).en)
    }

    /**
     * Both reminders have to be DECLARED or the alarm is delivered to nothing.
     *
     * The same failure mode as `RUN_TASK`'s missing declaration: no compile error, no warning, and
     * a silence indistinguishable from an app that chose not to care.
     */
    @Test
    fun `both reminder actions are declared in the manifest`() {
        val manifest = java.io.File(ProductionSources.repoRoot.toFile(), "app/src/main/AndroidManifest.xml").readText()
        assertTrue(
            "the receiver itself must be declared",
            "com.opentasker.core.huawei.GnssForecastReminderReceiver" in manifest,
        )
        for (action in listOf("com.opentasker.huawei.GNSS_FORECAST_WARN", "com.opentasker.huawei.GNSS_FORECAST_END")) {
            assertTrue("$action is scheduled but not declared", "android:name=\"$action\"" in manifest)
        }
    }

    /**
     * A FAILED BUILD MUST NOT BECOME A SUCCESSFUL TRANSFER.
     *
     * The chain that produced 白い熊's day-3 walk, in four steps that each looked reasonable: the
     * build died on DNS and wrote `THE SET WAS NOT REBUILT …` into `PgnssAlert`; 「衛星 生成」 carries
     * `continueOnError` on that step, so the task walked on to the serve; the serve overwrote the
     * alert with `""` because nothing was yet recorded about the band; the transfer of the PREVIOUS
     * set succeeded and rewrote the panel to `done,done,done,done`; and the closing notification,
     * gated on exactly that string, announced 「予測暦 済」. Every link is checked here.
     */
    @Test
    fun `the serve refuses while a build failure is standing, and never erases it`() {
        val serve = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/HuaweiGnssAction.kt")
        assertTrue(
            "the marker the build writes is the one the serve reads",
            "val buildFailureStanding = standingAlert.startsWith(NOT_REBUILT)" in serve,
        )
        assertTrue(
            "and a standing failure stops the hand-over outright",
            "if (buildFailureStanding && !serveStale && predictedHeld > 0) {" in serve,
        )
        assertTrue(
            "the alert is carried, never overwritten with silence",
            "buildFailureStanding -> standingAlert" in serve,
        )
        assertTrue("with a deliberate override for 衛星 再送", "args[\"serve_stale\"]" in serve)
        // The build has to keep writing the words the serve matches on.
        val build = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/HuaweiPgnssAction.kt")
        assertTrue(
            "both failure paths write the shared marker",
            build.split("HuaweiGnssAction.NOT_REBUILT").size - 1 >= 2,
        )
    }

    /** A freshness bar the caller asserts, so a stale store cannot pass for a fresh build. */
    @Test
    fun `min_hours refuses a set that is too old to be the one just built`() {
        val serve = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/HuaweiGnssAction.kt")
        assertTrue("the bar is read from the action's own args", "args[\"min_hours\"]" in serve)
        assertTrue(
            "and it refuses rather than warns",
            "NOT HANDED OVER — the set on the phone has \$leftHours h left, below the " in serve,
        )
        val metadata = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/ActionMetadata.kt")
        for (field in listOf("min_hours", "serve_stale")) {
            assertTrue("$field has to be reachable in the editor", "ActionField(\"$field\"" in metadata)
        }
    }

    /**
     * DAYS AND HOURS, because that is the unit the band's own screen uses.
     *
     * 白い熊, 2026-09-21: *"it must be x days x hours — so it can be compared with what the band
     * itself is saying."* The first delivery said "67 hours", which cannot be held up against the
     * band's "2 days 19 hours" without arithmetic nobody does on the way out of the door.
     */
    @Test
    fun `the window is said in days and hours, both ways round`() {
        val now = until - 67 * 3_600_000L
        // ONE language at a time — the label used to carry Japanese and English in one string.
        assertEquals(Loc("2 d 19 h left", "残り 2 日 19 時間", "zbývá 2 d 19 h"), GnssForecastReminder.leftLabel(until, now))
        // Under a day it stays in hours; a whole number of days drops the hours.
        assertEquals(
            Loc("5 h left", "残り 5 時間", "zbývá 5 h"),
            GnssForecastReminder.leftLabel(until, until - 5 * 3_600_000L),
        )
        assertEquals(
            Loc("3 d left", "残り 3 日", "zbývá 3 d"),
            GnssForecastReminder.leftLabel(until, until - 72 * 3_600_000L),
        )
        // Past the end it counts the other way, which is the fact that matters then.
        assertEquals(
            Loc("OUT for 5 h", "切れてから 5 時間", "vypršelo před 5 h"),
            GnssForecastReminder.leftLabel(until, until + 5 * 3_600_000L),
        )
    }

    /**
     * ONE LANGUAGE PER NOTIFICATION — the one the 「健康」 windows show.
     *
     * Until 2026-12-11 every text here was written twice, Japanese and then English, in one string.
     * The names 白い熊 has to find on the screen stay as they are in all three.
     */
    @Test
    fun `every text of the reminder is one language at a time`() {
        val kana = Regex("[\\u3040-\\u30ff]")
        val cjk = Regex("[\\u3040-\\u30ff\\u4e00-\\u9faf]")
        val names = listOf("「衛星 生成」", "„衛星 生成“", "「概略暦を探し続ける」", "„概略暦を探し続ける“",
            // the button itself wears the name bare (GnssSay.keepSearching)
            "概略暦を探し続ける")
        fun bare(text: String) = names.fold(text) { rest, name -> rest.replace(name, "") }
        val lines = GnssSay::class.java.declaredFields.filter { it.type == Loc::class.java }.map { field ->
            field.isAccessible = true
            field.name to (field.get(GnssSay) as Loc)
        }
        assertTrue("GnssSay lost its lines", lines.size > 30)
        val specifier = Regex("%([0-9]+\\$)?[ds]")
        for ((name, loc) in lines) {
            assertTrue("$name holds Japanese in English: ${loc.en}", !cjk.containsMatchIn(bare(loc.en)))
            assertTrue("$name holds Japanese in Czech: ${loc.cs}", !cjk.containsMatchIn(bare(loc.cs)))
            assertTrue("$name has no Japanese: ${loc.ja}", kana.containsMatchIn(loc.ja) || cjk.containsMatchIn(loc.ja))
            assertTrue("$name is bilingual by hand", " / " !in loc.en && " / " !in loc.ja && " / " !in loc.cs)
            assertTrue("$name says „složka“", "složk" !in loc.cs.lowercase() && "folder" !in loc.en.lowercase())
            val takes = specifier.findAll(loc.en).count()
            assertEquals("$name: Japanese takes other arguments", takes, specifier.findAll(loc.ja).count())
            assertEquals("$name: Czech takes other arguments", takes, specifier.findAll(loc.cs).count())
        }
        val reminder = ProductionSources.read("com/opentasker/core/huawei/GnssForecastReminder.kt")
        assertTrue(
            "the language is asked where the notification is built",
            "val lang = language(context)" in reminder &&
                // The app's language since 2026-12-15, the panels' own test — never the 健康 setting.
                "fun language(context: Context): BandLanguage = com.sysadmindoc.ruledeck.core.huawei.PanelSay.language()" in reminder,
        )
        for (old in listOf("衛星 / Satellite forecast", "閉じる / Close", "探索をやめる / Stop searching")) {
            assertTrue("$old is back", old !in reminder)
        }
        // The variables the panel is bound to follow the same language when they are written.
        val serve = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/HuaweiGnssAction.kt")
        assertEquals(3, serve.split(")[GnssForecastReminder.language(ctx.app)]").size - 1)
    }

    /** Every surface is built from one text, so the notification and the dialog cannot disagree. */
    @Test
    fun `the status names our window and what to do`() {
        val now = until - 67 * 3_600_000L
        val text = GnssForecastReminder.statusText(until, now)
        for (lang in BandLanguage.entries) {
            assertTrue("our own end, in UTC", "2026-09-21 11:59" in text[lang])
            assertTrue("with the remedy named", "衛星 生成" in text[lang])
        }
        assertTrue("what is left, in days and hours", "2 日 19 時間" in text.ja)
        assertTrue("what is left, in days and hours", "2 d 19 h left" in text.en)
        assertTrue("what is left, in days and hours", "zbývá 2 d 19 h" in text.cs)

        val markup = GnssForecastReminder.statusMarkup(until, now)
        for (lang in BandLanguage.entries) {
            assertTrue("a heading, so the dialog is not one grey block", markup[lang].startsWith("# "))
        }
        assertTrue("the number carries bold", "## **残り 2 日 19 時間**" in markup.ja)
        assertTrue("the number carries bold", "## **2 d 19 h left**" in markup.en)
        assertTrue("the number carries bold", "## **zbývá 2 d 19 h**" in markup.cs)
    }

    /**
     * Our own two hours back.
     *
     * A plain minimum over the six files always picked GLONASS, whose blocks are stamped an hour
     * early by the format's convention rather than because they expire sooner; and we reported the
     * stamp of the last block instead of the hour it covers. Two hours of pessimism, which is what
     * made our panel read 2 d 18 h against the band's 2 d 23 h (白い熊, 2026-09-21).
     */
    @Test
    fun `the window we report counts the hour each block covers, GLONASS included`() {
        val serve = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/HuaweiGnssAction.kt")
        assertTrue(
            "the minimum is taken over comparable numbers",
            "val last = coveredUntil(name, lastBlockSeconds(files[name]!!) ?: continue)" in serve,
        )
        assertTrue("GLONASS's early stamp is added back", "GLONASS_STAMP_OFFSET_SEC else 0L" in serve)
        assertTrue("and a block covers the hour after it", "BLOCK_COVERS_SEC" in serve)
        assertTrue(
            "every satellite time is printed in UTC, through the one helper that sets the zone",
            "ctx.variables.set(\"\${prefix}GnssPredUntil\", if (windowEnd == 0L) \"\" else stamp(unixOf(windowEnd)))" in serve,
        )
    }

    /** A notification nobody can open is a dead end at the moment someone wants to know more. */
    @Test
    fun `tapping the notification opens the full dialog`() {
        val src = ProductionSources.read("com/opentasker/core/huawei/GnssForecastReminder.kt")
        assertTrue("there is a content intent at all", "builder.setContentIntent(" in src)
        assertTrue("and it opens a text dialog", "DialogActivity.TYPE_TEXT" in src)
        for (loud in listOf("EXTRA_MARKUP", "EXTRA_SIZE", "EXTRA_TEXT_SCALE")) {
            assertTrue("$loud — big and in colour, not a grey paragraph", loud in src)
        }
        assertTrue("the collapsed line is the punchline", "text.lineSequence().first()" in src)
    }

    /**
     * The banner comes DOWN when the transfer succeeds.
     *
     * It is raised before the wait, from what the band was holding then — and nothing recomputed it
     * afterwards, so 白い熊 watched "⚠ NOT HANDED OVER · THE BAND'S FORECAST RAN OUT n h AGO" stay
     * shouting over a transfer that had just worked, with the result line underneath saying so
     * (2026-09-25). A banner that outlives the condition it describes teaches people to ignore it.
     */
    @Test
    fun `a successful forecast transfer clears the banner it was warned by`() {
        // Sliced with the bounded helper: a bare substringAfter widens to the whole file when its
        // marker goes, and a gate that cannot fail is worse than no gate — this repo has a test of
        // its own that says so, and it caught this one.
        val accepted = ProductionSources.block(
            "com/sysadmindoc/ruledeck/core/actions/HuaweiGnssAction.kt",
            "if (tookPredicted && windowEnd != 0L) {",
            "// Offering data the band declines is not success",
        )
        assertTrue(
            "the alert is cleared inside the block that learns the band took a forecast",
            "ctx.variables.set(\"\${prefix}PgnssAlert\", \"\")" in accepted,
        )
    }

    /** The transfer that hands the band a forecast is the moment its deadline becomes knowable. */
    @Test
    fun `accepting a forecast arms the reminder, and a failed build says so`() {
        val serve = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/HuaweiGnssAction.kt")
        assertTrue(
            "arming belongs with writeBandHolds — the one place that learns the window",
            "GnssForecastReminder.arm(ctx.app, unixOf(windowEnd), receivedAt)" in serve,
        )
        val build = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/HuaweiPgnssAction.kt")
        assertTrue(
            "a build that produced nothing has to be loud, not only banner-deep",
            "GnssForecastReminder.buildFailed(ctx.app, why)" in build,
        )
    }

    /**
     * IT SEARCHES, AND IT SAYS HOW OFTEN — and it can be called off from where it announces itself.
     *
     * The first version of this button read 「新しい概略暦を待つ」 / "Wait for a newer almanac", and
     * 白い熊 read it exactly as written: as an invitation to sit and do nothing, with no hint that
     * anything would happen, how often, or for how long (2026-09-25). It is the opposite — an alarm
     * every half hour against the publisher — so every string it owns names the cadence, and every
     * notification it raises carries the way to stop it. A background search that can only be
     * stopped from a panel three taps away is a background search nobody can stop.
     */
    /**
     * AN UPDATE TAKES THE NOTIFICATION, A REBOOT TAKES THE ALARM — the search must come back.
     *
     * On 2026-12-14 the update to 1.1.0+002 removed the notification of a search started two hours
     * earlier: it went on running with its stop button gone.
     */
    @Test
    fun `a running almanac search is restored when the engine starts`() {
        val watch = ProductionSources.read("com/opentasker/core/huawei/AlmanacWatch.kt")
        val service = ProductionSources.read("com/opentasker/core/engine/AutomationService.kt")
        assertTrue("the engine restores it", "com.opentasker.core.huawei.AlmanacWatch.restore(this)" in service)
        assertTrue("the start remembers what it searches for", "remember(app, haveVintage, until, runTask)" in watch)
        assertEquals("stop, arrival and give-up each forget it", 3, Regex("""\n\s+forget\((app|context)\)\n""").findAll(watch).count())
        assertTrue(
            "the restored search keeps its own limit — it is not started afresh",
            "schedule(app, now + 60_000L, have, until, task)" in watch,
        )
        assertTrue(
            "and it does not ring again over a notification that is still up",
            "!GnssForecastReminder.isShowing(app)" in watch,
        )
    }

    @Test
    fun `the stale almanac notification starts the search itself and is never a dead end`() {
        val reminder = ProductionSources.read("com/opentasker/core/huawei/GnssForecastReminder.kt")
        val watch = ProductionSources.read("com/opentasker/core/huawei/AlmanacWatch.kt")
        // The button is the panel's, under the panel's own name in every language.
        assertEquals(Loc("概略暦を探し続ける", "概略暦を探し続ける", "概略暦を探し続ける"), GnssSay.keepSearching)
        assertEquals(Loc("Dismiss", "閉じる", "Zavřít"), GnssSay.dismiss)
        assertTrue(
            "the search starts from the notification that says it is needed",
            "0, GnssSay.keepSearching[lang]," in reminder && "AlmanacWatch.startIntent(context, have," in reminder,
        )
        assertTrue(
            "an ongoing notification needs a way out that starts nothing",
            "builder.addAction(0, GnssSay.dismiss[lang], AlmanacWatch.dismissIntent(context))" in reminder,
        )
        assertTrue(
            "a tap opens the satellite window",
            "runTask = com.sysadmindoc.ruledeck.core.huawei.HealthTaskNames.PANEL" in reminder,
        )
        assertTrue(
            "the start button runs the same search as the panel's",
            "if (have.isNotEmpty()) AlmanacWatch.start(app, have, task)" in watch,
        )
        // No language may send the reader to a button in another window any more.
        val text = GnssSay.staleText.of("galileo 3 days old", AlmanacWatch.EVERY_MINUTES, "2026-12-15")
        // …and it states the real schedule, never “daily” (白い熊, 2026-12-15).
        assertTrue("Tuesdays and Fridays" in text.en && "火曜と金曜" in text.ja && "v úterý a v pátek" in text.cs)
        assertTrue("2026-12-15" in text.en && "2026-12-15" in text.ja && "2026-12-15" in text.cs)
        assertTrue("on the panel" !in text.en && "画面の「" !in text.ja && "na panelu" !in text.cs)
        assertTrue("below" in text.en && "下の「概略暦を探し続ける」" in text.ja && "níže" in text.cs)
        val manifest = java.io.File(ProductionSources.repoRoot.toFile(), "app/src/main/AndroidManifest.xml").readText()
        for (action in listOf("com.opentasker.huawei.ALMANAC_START", "com.opentasker.huawei.ALMANAC_DISMISS")) {
            assertTrue("$action is sent but not declared", "android:name=\"$action\"" in manifest)
        }
    }

    @Test
    fun `the almanac watch says it is searching, how often, and how to stop`() {
        assertEquals(30L, AlmanacWatch.EVERY_MINUTES)
        assertEquals(168L, AlmanacWatch.MAX_HOURS)
        val reminder = ProductionSources.read("com/opentasker/core/huawei/GnssForecastReminder.kt")
        // The ongoing notification must name the cadence in its own title, in every language.
        assertEquals(
            Loc(
                "Satellite: searching for an almanac (every 30 min)",
                "衛星：概略暦を探しています（30 分ごと）",
                "Satelity: hledá se almanach (každých 30 min)",
            ),
            GnssSay.watchingTitle.of(AlmanacWatch.EVERY_MINUTES),
        )
        assertTrue(
            "and it must say it is searching, not waiting",
            GnssSay.watchingText.en.startsWith("SEARCHING in the background") &&
                GnssSay.watchingText.cs.startsWith("HLEDÁ SE na pozadí") &&
                "見に行き" in GnssSay.watchingText.ja,
        )
        assertTrue(
            "the stop lives on the notification, which is where the search is visible from",
            "builder.addAction(0, GnssSay.stopSearching[lang], AlmanacWatch.stopIntent(context))" in reminder,
        )
        assertEquals(Loc("Stop searching", "探索をやめる", "Zastavit hledání"), GnssSay.stopSearching)
        assertTrue(
            "nothing may go back to calling it waiting",
            "新しい概略暦を待つ" !in reminder &&
                "新しい概略暦を待つ" !in ProductionSources.read("com/sysadmindoc/ruledeck/core/huawei/GnssForecastSay.kt"),
        )
        // …and the same for the one other place that names the button: the banner the build writes.
        // It used to promise the watch would REBUILD, which it deliberately does not — a build is ten
        // minutes of radio and then wants 白い熊 at the band to press 更新.
        // The banner's words live in PanelSay since 2026-12-11 (one text per language, the English
        // being what `%HUAWEI_PgnssAlert` holds); the build only fills them in.
        val build = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/HuaweiPgnssAction.kt")
        assertTrue("the build writes the stale banner from PanelSay", "PanelSay.alertAlmanacStale.of(" in build)
        assertTrue(
            "the stale banner must name the button as it now reads",
            "Press 概略暦を探し続ける on the panel" in PanelSay.alertAlmanacStale.en &&
                "「概略暦を探し続ける」" in PanelSay.alertAlmanacStale.ja,
        )
        assertTrue(
            "and must not promise a rebuild the watch never performs",
            "this will rebuild when a " !in build &&
                "this will rebuild when a " !in
                ProductionSources.read("com/sysadmindoc/ruledeck/core/huawei/SatellitePanelSay.kt"),
        )
        val watch = ProductionSources.read("com/opentasker/core/huawei/AlmanacWatch.kt")
        assertTrue(
            "starting the watch is what raises that notification",
            "GnssForecastReminder.watchingForAlmanac(app, haveVintage, hoursBetween(now, until), EVERY_MINUTES)" in watch,
        )
        assertTrue(
            "and stopping it takes the notification down with it",
            "GnssForecastReminder.almanacWatchStopped(app)" in watch,
        )
        val manifest = java.io.File(ProductionSources.repoRoot.toFile(), "app/src/main/AndroidManifest.xml").readText()
        for (action in listOf("com.opentasker.huawei.ALMANAC_CHECK", "com.opentasker.huawei.ALMANAC_STOP")) {
            assertTrue("$action is sent but not declared", "android:name=\"$action\"" in manifest)
        }
    }

    /**
     * EVERY WAY THE SEARCH CAN END MUST CLEAR THE STATE THE PANEL READS.
     *
     * The panel shows the keep-searching control only when it would help, which means it needs to
     * know whether one is already running — and the watch ends in four different places, three of
     * them on an alarm's thread with no `ActionContext` within reach. A state only the starting path
     * could clear would go on claiming a search that finished hours ago: the same class of lie as
     * the "FORECAST RAN OUT" banner still shouting over a live window on 2026-09-25.
     */
    @Test
    fun `the search publishes its own state, and every exit clears it`() {
        val watch = ProductionSources.read("com/opentasker/core/huawei/AlmanacWatch.kt")
        assertTrue(
            "the panel reads this name, so it may not drift",
            "STATE_VAR = \"HUAWEI_PgnssWatching\"" in watch,
        )
        assertTrue(
            "one write, in one place, so no exit can use a different spelling",
            "PersistentGlobalScope.set(SUPER_GLOBAL_PROJECT_ID, STATE_VAR, state)" in watch,
        )
        // start sets it; stop, give-up and arrival all clear it — four call sites, no fewer.
        assertEquals(1, Regex("""publish\(haveVintage\)""").findAll(watch).count())
        assertEquals(3, Regex("""publish\(""\)""").findAll(watch).count())
    }
}
