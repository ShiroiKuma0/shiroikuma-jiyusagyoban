package com.sysadmindoc.ruledeck.core.shot

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** The names of filed screenshots, their tags, the tag list and the quotes file (白い熊, 2026-12-29). */
class ShotNamingTest {
    private val at = ShotFileName.parse("Screenshot_20261229_143005_a.b.jpg")!!.at
    private val walden = ShotFacts(kind = "book", title = "Walden: or, Life in the Woods", author = "Henry David Thoreau", language = "en")
    private val all = listOf("[06][277]")

    @Test fun aQuoteStandsInTheMarksOfItsLanguageBetweenSemicolons() {
        assertEquals(
            "2026-12-29_14-30-05; “The mass of men lead lives of quiet desperation.”; Walden; Thoreau -- [06][277]",
            ShotNaming.name(at, walden, "書籍閲覧", "The mass of men lead lives of quiet desperation.", all),
        )
        assertEquals("„" to "“", ShotNaming.marks("cs", "x"))
        assertEquals("„" to "“", ShotNaming.marks("de-AT", "x"))
        assertEquals("「" to "」", ShotNaming.marks("ja", "x"))
        // Without inner spaces, in French as in Russian.
        assertEquals("«" to "»", ShotNaming.marks("fr", "x"))
        assertEquals("«" to "»", ShotNaming.marks("ru", "x"))
        assertEquals("“" to "”", ShotNaming.marks("en", "x"))
    }

    @Test fun aVideoAndAConversationAreNamedByTheirTitleNeverByAWordOfTheirLink() {
        // The word after “://” in an app's own link is a command of that app, not a site.
        listOf(
            "shiroikuma-simplex://chat?user=1&chat=%4012", "shiroikuma-messeji://conversation?thread=7",
            "jami-view://conversation/a/b", "shiroikuma-arcanechat://conversation/1/2",
            "shiroikuma-mpvkakucho://open?file=%2Fsdcard%2Fa.mkv&t=5", "message://shiroikuma.fairemail/12",
            "mid:abc%40example.org", "shiroikuma-jisho://entry?term=x", "geo:50.1,14.4",
        ).forEach { assertEquals(it, "", siteOf(it)) }
        assertEquals("youtu.be", siteOf("https://youtu.be/abc?t=75"))

        fun named(kind: String, url: String, title: String, label: String) =
            ShotNaming.name(at, ShotFacts(app = "a.b", kind = kind, site = siteOf(url), title = title), label, null, all)
        assertEquals("2026-12-29_14-30-05 Alice -- [06][277]", named("conversation", "shiroikuma-simplex://chat?user=1&chat=%4012", "Alice", "Simplex"))
        // A sender who is not a contact has no title: the app's name stands there, never a number.
        assertEquals("2026-12-29_14-30-05 メッセージ -- [06][277]", named("conversation", "shiroikuma-messeji://conversation?thread=7", "", "メッセージ"))
        assertEquals("2026-12-29_14-30-05 Kisenosato vs Hakuhō -- [06][277]", named("video", "https://youtu.be/abc?t=75", "Kisenosato vs Hakuhō", "自由動画"))
        assertEquals("2026-12-29_14-30-05 youtu.be -- [06][277]", named("video", "https://youtu.be/abc?t=75", "", "自由動画"))
        assertEquals("2026-12-29_14-30-05 a.mkv -- [06][277]", named("video", "shiroikuma-mpvkakucho://open?file=%2Fsdcard%2Fa.mkv&t=5", "a.mkv", "mpv拡張"))
        // A page keeps its site, a place on a map site too.
        assertEquals("2026-12-29_14-30-05 mapy.cz -- [06][277]", named("place", "https://mapy.cz/s/x", "Praha", "地図"))
    }

    @Test fun withoutALanguageTheScriptDecides() {
        assertEquals("«" to "»", ShotNaming.marks("", "Алые паруса над морем"))
        assertEquals("「" to "」", ShotNaming.marks("", "吾輩は猫である"))
        assertEquals("„" to "“", ShotNaming.marks("", "Příliš žluťoučký kůň"))
        assertEquals("“" to "”", ShotNaming.marks("", "Plain words"))
    }

    @Test fun withoutAQuoteThereIsASpaceAndNoSemicolonAfterTheDate() {
        assertEquals("2026-12-29_14-30-05 Walden; Thoreau -- [06][277]", ShotNaming.name(at, walden, "", null, all))
        assertEquals("2026-12-29_14-30-05 地図 -- [06][277]", ShotNaming.name(at, ShotFacts(app = "shiroikuma.chizu"), "地図", null, all))
        assertEquals(
            "2026-12-29_14-30-05; “A quote.”; ct24.cz -- [06][277] [76]",
            ShotNaming.name(at, ShotFacts(kind = "article", site = "ct24.cz", title = "Zprávy"), "記事", "A quote.", listOf("[06][277]", "[76]")),
        )
    }

    @Test fun aDictionaryEntryIsNamedByHeadwordAndReading() {
        assertEquals(
            "2026-12-29_14-30-05 食べる【たべる】 -- [06][277]",
            ShotNaming.name(at, ShotFacts(kind = "entry", title = "食べる", reading = "たべる"), "辞書", null, all),
        )
        assertEquals(
            "2026-12-29_14-30-05 熊【漢字】 -- [06][277]",
            ShotNaming.name(at, ShotFacts(kind = "entry", title = "熊", reading = "くま", detail = "kanji"), "辞書", null, all),
        )
    }

    @Test fun theTitleLosesItsSubtitleAndTheAuthorKeepsTheLastName() {
        assertEquals("Tune In Tokyo", ShotNaming.mainTitle("Tune In Tokyo_ The Gaijin Diaries"))
        assertEquals("Ein deutsches Mädchen", ShotNaming.mainTitle("Ein deutsches Mädchen – Mein Leben"))
        assertEquals("Re：Zero", ShotNaming.mainTitle(ShotNaming.clean("Re:Zero")))
        assertEquals("Thoreau", ShotNaming.lastNames("Henry David Thoreau"))
        assertEquals("Thoreau", ShotNaming.lastNames("Thoreau, Henry David"))
        assertEquals("Prokop & Čáp", ShotNaming.lastNames("Heřman Prokop & Jindřich Čáp"))
        assertEquals("de Botton", ShotNaming.lastNames("Alain de Botton"))
        assertEquals("Грин", ShotNaming.lastNames("Александр Степанович Грин"))
        assertEquals("夏目 漱石", ShotNaming.lastNames("夏目 漱石"))
        assertEquals("King", ShotNaming.lastNames("Martin Luther King Jr."))
    }

    @Test fun theNameFitsIntoItsBytesAndTheTagsStayWhole() {
        val long = "word ".repeat(120).trim()
        val name = ShotNaming.name(at, walden, "", long, listOf("[06][277]", "(1854)", "哲学"))
        assertTrue(ShotNaming.bytes(name) <= 246)
        assertTrue(name.endsWith("…”; Walden; Thoreau -- [06][277] (1854) 哲学"))
        // Japanese takes three bytes a character: the quote is cut by bytes, never in the middle of a character.
        val japanese = ShotNaming.name(at, walden.copy(language = "ja"), "", "吾輩は猫である。".repeat(40), all)
        assertTrue(ShotNaming.bytes(japanese) <= 246)
        assertTrue(japanese.contains("…」; Walden; Thoreau -- [06][277]"))
        assertEquals(japanese, String(japanese.toByteArray(), Charsets.UTF_8))
    }

    @Test fun whatANameCannotHoldBecomesItsFullWidthTwin() {
        assertEquals("Why？ ＊ a／b", ShotNaming.clean("Why? *\na/b"))
        // “ -- ” may stand only before the tags.
        assertEquals("a – b", ShotNaming.clean("a -- b"))
        val name = ShotNaming.name(at, walden, "", "Is it so: \"yes\"?", all)
        assertFalse(name.any { it in "/\\:*?\"<>|" })
        assertEquals(1, name.windowed(4).count { it == " -- " })
    }

    @Test fun tagsStandCodesFirstThenYearsThenWordsByTheAlphabet() {
        assertEquals(
            listOf("[06][277]", "[76]", "(2020~2023)", "cars", "Sumō", "哲学"),
            ShotTags.order(listOf("哲学", "[06][277]", "Sumō", "(2020~2023)", "cars", "[76]", "cars")),
        )
        assertEquals("magical-realism", ShotTags.clean("magical realism"))
        assertEquals("sumo", ShotTags.fold("Sumō"))
        assertEquals("capek", ShotTags.fold("Čapek"))
        // Kana keep their marks: が is not か.
        assertEquals("が", ShotTags.fold("が"))
    }

    @Test fun everyTagRuleThatFitsGivesItsTag() {
        val (rules, bad) = ShotRules.parse(ShotRules.DEFAULT_TAGS)
        assertEquals(emptyList<String>(), bad)
        assertEquals(listOf("[06][277]", "[76]"), rules.all(ShotFacts(kind = "page", site = "ct24.cz")))
        assertEquals(listOf("[06][277]", "[76]"), rules.all(ShotFacts(kind = "article")))
        assertEquals(listOf("[06][277]"), rules.all(ShotFacts(kind = "book")))
    }

    @Test fun theTagListIsReadFromOrg() {
        val tags = ShotTagList.parse("#+TITLE: Tags\n* Subjects\n- 哲学 :: philosophy\n- 相撲 :: Sumō sumo\n- cars\n* Places\n- 日本 :: Japan\n- 日本 :: twice\nnot an item\n")
        assertEquals(listOf("哲学", "相撲", "cars", "日本"), tags.map { it.name })
        assertEquals(listOf("Subjects", "Subjects", "Subjects", "Places"), tags.map { it.group })
        assertTrue(tags[0].fits("phil"))
        assertTrue(tags[1].fits("sumo"))
        assertTrue(tags[1].fits("相"))
        assertFalse(tags[2].fits("phil"))
        assertTrue(tags[2].fits(""))
    }

    @Test fun aQuoteGoesUnderTheHeadlineOfItsBook() {
        fun entry(heading: String, quote: String, note: String = "") = ShotQuotes.Entry(
            heading, "2026-12-29 14:30", "Economy", quote, note, "shiroikuma-shosekietsuran://open?book=1",
            "/sdcard/〇/[06] 蔵書/[06][742] 切抜/本/x.webp",
        )
        val directory = "/sdcard/〇/[666] 私資料/[666][942] org-brain"
        val first = ShotQuotes.add("#+NICKNAMES: quotes nukigaki\n#+TITLE: 抜書\n", listOf(entry("Walden — Henry David Thoreau", "One.", "My remark.")), directory)
        assertEquals(
            "#+NICKNAMES: quotes nukigaki\n#+TITLE: 抜書\n\n* Walden — Henry David Thoreau\n** 2026-12-29 14:30 Economy\n#+begin_quote\nOne.\n#+end_quote\nMy remark.\n" +
                "[[shiroikuma-shosekietsuran://open?book=1][Open]] · [[file:../../\\[06\\] 蔵書/\\[06\\]\\[742\\] 切抜/本/x.webp][Picture]]\n",
            first,
        )
        // A second book goes to the end; a further quote of the first one goes under its own headline, before the second.
        val second = ShotQuotes.add(first, listOf(entry("Other — Someone", "Two.")), directory)
        val third = ShotQuotes.add(second, listOf(entry("Walden — Henry David Thoreau", "* Three.")), directory)
        assertTrue(third.indexOf(",* Three.") in third.indexOf("One.")..third.indexOf("* Other — Someone"))
        assertEquals(1, Regex("(?m)^\\* Walden").findAll(third).count())
        assertEquals(3, Regex("(?m)^\\*\\* ").findAll(third).count())
    }

    @Test fun thePictureIsNamedFromTheQuotesFile() {
        assertEquals("../b/x.webp", ShotQuotes.relative("/sdcard/〇/a", "/sdcard/〇/b/x.webp"))
        assertEquals("x.webp", ShotQuotes.relative("/sdcard/〇/a", "/sdcard/〇/a/x.webp"))
        // Nothing in common below the root: the path stays whole.
        assertEquals("/data/x.webp", ShotQuotes.relative("/sdcard/〇/a", "/data/x.webp"))
    }

    @Test fun theQuotesFileIsWrittenWhole() {
        val directory = File(System.getProperty("java.io.tmpdir"), "shot-quotes-${System.nanoTime()}").apply { mkdirs() }
        try {
            val file = File(directory, "nukigaki.org").apply { writeText("#+TITLE: 抜書\n") }
            ShotQuotes.append(file, listOf(ShotQuotes.Entry("ct24.cz", "2026-12-29 14:30", "Zprávy", "A quote.", "", "https://ct24.cz/a", null)))
            assertEquals("#+TITLE: 抜書\n\n* ct24.cz\n** 2026-12-29 14:30 Zprávy\n#+begin_quote\nA quote.\n#+end_quote\n[[https://ct24.cz/a][Open]]\n", file.readText())
            assertEquals(listOf("nukigaki.org"), directory.list()!!.toList())
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test fun aKeptScreenshotIsNamedAsTheSendingTaskNamesIt() {
        assertEquals("000_2026-12-29_14-30-05_a.b", ShotEnricher.keptName("Screenshot_20261229_143005_a.b.jpg", at, "000_"))
        assertEquals("000_2026-12-29_14-30-05", ShotEnricher.keptName("Screenshot_20261229_143005.jpg", at, "000_"))
    }

    @Test fun ourAppsGiveTheLinkThatOpensThemAgain() {
        val entry = ShotContext(at, "shiroikuma.jisho", kind = "entry", url = "shiroikuma-jisho://entry?term=%E7%86%8A", title = "熊")
        assertEquals("shiroikuma-jisho://entry?term=%E7%86%8A", ShotLink.of(entry, null))
        assertEquals("shiroikuma.jisho", ShotLink.openWith(entry))
        // A video keeps the address its player gave, and the player opens it — not the browser.
        val video = ShotContext(at, "shiroikuma.jiyudoga", kind = "video", url = "https://example.org/v?t=95")
        assertEquals("https://example.org/v?t=95", ShotLink.of(video, null))
        assertEquals("shiroikuma.jiyudoga", ShotLink.openWith(video))
        assertNull(ShotLink.of(entry.copy(url = "file:///sdcard/x"), null))
        assertNull(ShotLink.of(entry.copy(url = "intent://x#Intent;end"), null))
        assertNull(ShotLink.of(entry.copy(url = "not a link"), null))
    }

    @Test fun whatWasCutAwayIsNoHighlight() {
        fun mark(top: Int) = ShotMark("x", "x", 0, listOf(listOf(10, top, 90, top + 20)))
        val drawing = ShotDrawing(marks = listOf(mark(10), mark(500)), crop = ShotRect(0, 0, 100, 100))
        assertEquals(1, drawing.keptMarks().size)
        assertEquals(2, ShotDrawing(marks = listOf(mark(10), mark(500))).keptMarks().size)
        assertFalse(ShotDrawing(note = "a").isUntouched)
        assertTrue(ShotDrawing().isUntouched)
    }

    @Test fun xmpCarriesTheNewFields() {
        val info = ShotInfo(
            id = "uuid:1", note = "My remark.", highlights = listOf("a", "b"), highlightKinds = listOf("quote", "lookup"),
            bookHighlights = listOf("h1", ""), from = "{\"link\":\"x\"}", language = "ja", reading = "たべる",
        )
        assertEquals(info, ShotXmp.parse(ShotXmp.build(info)))
    }

    @Test fun aDayOfAPictureDiaryIsNamedByThatDayWithoutATime() {
        val day = ShotFacts(kind = "day", app = "shiroikuma.hyakumanshunkan", date = "2019-08-14")
        assertEquals("2019-08-14 白い熊 百万瞬間 -- [06][277]", ShotNaming.name(at, day, "白い熊 百万瞬間", null, all))
        // Its caption stands in place of the app; a second picture of the day has its number after the date.
        assertEquals("2019-08-14 Ficek at the lake -- [06][277]", ShotNaming.name(at, day.copy(title = "Ficek at the lake"), "白い熊 百万瞬間", null, all))
        assertEquals("2019-08-14_2 白い熊 百万瞬間 -- [06][277]", ShotNaming.name(at, day.copy(page = "2"), "白い熊 百万瞬間", null, all))
        assertEquals("2019-08-14 白い熊 百万瞬間 -- [06][277]", ShotNaming.name(at, day.copy(page = "1"), "白い熊 百万瞬間", null, all))
        // Without a day that can be read, the moment of the screenshot names it, as everywhere else.
        assertEquals("2026-12-29_14-30-05 白い熊 百万瞬間 -- [06][277]", ShotNaming.name(at, day.copy(date = "14. 8. 2019"), "白い熊 百万瞬間", null, all))
        assertEquals("2026-12-29_14-30-05 白い熊 百万瞬間 -- [06][277]", ShotNaming.name(at, day.copy(kind = "none"), "白い熊 百万瞬間", null, all))
    }

    @Test fun whatANameShowsIsWrittenAnewBetweenItsDateAndItsTags() {
        val plain = ShotNameParts.of("2027-01-02_14-30-05 mobilmania.cz -- [06][277] [76]")
        assertEquals(ShotNameParts("2027-01-02_14-30-05", "mobilmania.cz", " -- [06][277] [76]"), plain)
        assertEquals("2027-01-02_14-30-05 Mate XT review -- [06][277] [76]", plain.with("Mate XT review"))
        // What a name cannot hold becomes its full-width twin; “ -- ” stays once, before the tags.
        assertEquals("2027-01-02_14-30-05 a？ – b -- [06][277] [76]", plain.with(" a? -- b "))
        assertEquals("2027-01-02_14-30-05 -- [06][277] [76]", plain.with("  "))
        // The number of a part of a long page stands after the tags and stays there.
        assertEquals("2027-01-02_14-30-05 x -- [06][277] [76]_2", ShotNameParts.of("2027-01-02_14-30-05 e.org -- [06][277] [76]_2").with("x"))
        // A quote, a day, a name without tags.
        val quote = ShotNameParts.of("2026-12-29_14-30-05; “Q.”; Walden; Thoreau -- [06][277]")
        assertEquals("2026-12-29_14-30-05; “Q.”; Walden -- [06][277]", quote.with("“Q.”; Walden"))
        assertEquals("2026-12-29_14-30-05 -- [06][277]", quote.with(""))
        assertEquals("2019-08-14 Lake -- [06][277]", ShotNameParts.of("2019-08-14 白い熊 百万瞬間 -- [06][277]").with("Lake"))
        assertEquals("2027-01-02_14-30-05 x", ShotNameParts.of("2027-01-02_14-30-05").with("x"))
        // The tags are never cut: a long text loses its end.
        val long = plain.with("word ".repeat(80))
        assertTrue(long.endsWith("… -- [06][277] [76]"))
        assertTrue(ShotNaming.bytes(long) <= ShotNaming.LIMIT - 9)
    }

    @Test fun aFiledPictureIsRenamedMovedAndDeleted() {
        val root = java.nio.file.Files.createTempDirectory("shots").toFile()
        try {
            val web = File(root, "[06][742][332] 読み物").apply { mkdirs() }
            val file = File(web, "2027-01-02_14-30-05 e.org -- [06][277] [76].webp").apply { writeText("x") }
            val org = File(root, "nukigaki.org").apply { writeText("[[file:\\[06\\]\\[742\\]\\[332\\] 読み物/${file.name.replace("[", "\\[").replace("]", "\\]")}][Picture]]\n") }
            val renamed = ShotAfter.rename(listOf(file), "Example", org.path).single()
            assertEquals("2027-01-02_14-30-05 Example -- [06][277] [76].webp", renamed.name)
            assertTrue(renamed.isFile && !file.exists())
            // A taken name gets a number, and nothing is overwritten.
            File(root, "[06][742][021] その他").mkdirs()
            File(root, "[06][742][021] その他/${renamed.name}").writeText("other")
            val moved = ShotAfter.move(listOf(renamed), root, "[06][742][021] その他", org.path).single()
            assertEquals("2027-01-02_14-30-05 Example -- [06][277] [76]_2.webp", moved.name)
            assertEquals("x", moved.readText())
            // The quote's link has followed the picture both times.
            assertTrue(org.readText(), "その他/2027-01-02_14-30-05 Example" in org.readText())
            assertEquals(moved, ShotAfter.move(listOf(moved), root, "[06][742][021] その他").single())
            ShotAfter.delete(listOf(moved))
            assertFalse(moved.exists())
        } finally {
            root.deleteRecursively()
        }
    }
}
