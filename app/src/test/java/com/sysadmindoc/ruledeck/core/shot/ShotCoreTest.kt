package com.sysadmindoc.ruledeck.core.shot

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Locale
import javax.imageio.ImageIO

class ShotCoreTest {

    /** Words set in lines of [perLine], 100 px wide each, one block unless told otherwise. */
    private fun page(vararg lines: String, block: (Int) -> Int = { 0 }): List<ShotWord> =
        lines.flatMapIndexed { row, line ->
            line.split(' ').mapIndexed { i, w -> ShotWord(w, ShotRect(i * 110, row * 50, i * 110 + 100, row * 50 + 40), block(row)) }
        }

    private fun sentence(words: List<ShotWord>, tapped: String, printed: Boolean = true): String {
        val units = ShotWords.units(words, printed)
        return ShotWords.text(units, ShotWords.sentenceAt(units, units.indexOfFirst { it.text == tapped }))
    }

    // ---- words and sentences

    @Test fun wordsAreReadAndRoundTrip() {
        val words = ShotWords.parse("""[["Hello",1,2,30,40,3],["bad"],["",1,1,2,2,0],["empty",5,5,5,9,0],["x",1.6,2,3,4]]""")
        assertEquals(listOf(ShotWord("Hello", ShotRect(1, 2, 30, 40), 3), ShotWord("x", ShotRect(1, 2, 3, 4), 0)), words)
        assertEquals(words, ShotWords.parse(ShotWords.toJson(words)))
        assertEquals(emptyList<ShotWord>(), ShotWords.parse("not json"))
        assertEquals(emptyList<ShotWord>(), ShotWords.parse(null))
    }

    @Test fun aTapTakesTheSentenceAroundIt() {
        val w = page("One is here. Two runs", "over the line. Three.")
        assertEquals("Two runs over the line.", sentence(w, "the"))
        assertEquals("One is here.", sentence(w, "is"))
        assertEquals("Three.", sentence(w, "Three."))
    }

    @Test fun abbreviationsAndInitialsDoNotEndASentence() {
        assertEquals("I met Mr. J. Smith today.", sentence(page("I met Mr. J. Smith today. Next."), "Smith"))
        assertEquals("Vzal např. Petra domů.", sentence(page("Vzal např. Petra domů. Pak spal."), "domů."))
    }

    @Test fun aLineBreakInsideAWordIsClosed() {
        val w = page("Kapetólia a dvakrát Pýthia nachá-", "zejí se jinde. Dál.")
        assertEquals("Kapetólia a dvakrát Pýthia nacházejí se jinde.", sentence(w, "dvakrát"))
        // On a web page the hyphen is the author's.
        assertEquals("A well-known fact.", sentence(page("A well-", "known fact. B."), "fact.", printed = false))
    }

    @Test fun aNewParagraphEndsTheSentenceUnlessItGoesOn() {
        assertEquals("A heading", sentence(page("A heading", "Then text follows.") { it }, "heading"))
        assertEquals("The text goes on here.", sentence(page("The text", "goes on here.") { it }, "text"))
    }

    @Test fun piecesThatTouchAreOneWord() {
        val r = { l: Int, right: Int -> ShotRect(l, 0, right, 40) }
        val units = ShotWords.units(listOf(ShotWord("thinkers", r(0, 100), 0), ShotWord(",", r(100, 106), 0), ShotWord("politicians", r(118, 220), 0)))
        assertEquals("thinkers, politicians", ShotWords.fullText(units))
    }

    @Test fun japaneseIsCutIntoCharactersAndSentences() {
        val units = ShotWords.units(listOf(ShotWord("今日は晴れ。「明日は雨。」と言う。", ShotRect(0, 0, 1700, 50), 0)))
        val at = units.indexOfFirst { it.text == "雨" }
        assertEquals("「明日は雨。」", ShotWords.text(units, ShotWords.sentenceAt(units, at)))
        assertEquals("今日は晴れ。", ShotWords.text(units, ShotWords.sentenceAt(units, 0)))
        val upright = ShotWords.units(listOf(ShotWord("縦書き", ShotRect(0, 0, 50, 300), 0)))
        assertTrue(upright.all { it.vertical })
        assertEquals(listOf(ShotRect(0, 0, 50, 300)), ShotWords.lines(upright, 0..2))
    }

    @Test fun theNearestWordIsTakenOnlyWithinReach() {
        val units = ShotWords.units(page("a b c"))
        assertEquals(1, ShotWords.at(units, 160, 20, 30))
        assertEquals(1, ShotWords.at(units, 160, 60, 30))
        assertEquals(-1, ShotWords.at(units, 160, 200, 30))
    }

    @Test fun oneRectanglePerLine() {
        val units = ShotWords.units(page("a b c", "d e f"))
        assertEquals(listOf(ShotRect(110, 0, 320, 40), ShotRect(0, 50, 210, 90)), ShotWords.lines(units, 1..4))
    }

    // ---- links

    private fun context(kind: String = ShotContext.PAGE, url: String = "https://example.org/a", private: Boolean = false, book: Map<String, String> = emptyMap(), blocks: String = "") =
        ShotContext(at = 0, app = "x.y", kind = kind, url = url, title = "Kniha & já", private = private, book = book, blocks = blocks)

    @Test fun aPageLinkCarriesTheQuote() {
        assertEquals("https://e.org/", ShotLink.page("https://e.org/", null))
        assertEquals("https://e.org/#:~:text=a%2Db%2C%20c%26d", ShotLink.page("https://e.org/", "a-b, c&d"))
        assertEquals("https://e.org/#top:~:text=x", ShotLink.page("https://e.org/#top", "x"))
        val long = (1..20).joinToString(" ") { "w$it" }
        assertEquals("https://e.org/#:~:text=w1%20w2%20w3%20w4%20w5%20w6,w15%20w16%20w17%20w18%20w19%20w20", ShotLink.page("https://e.org/", long))
        assertEquals("https://e.org/#:~:text=%E7%8C%AB", ShotLink.page("https://e.org/", "猫"))
    }

    @Test fun aPrivateTabLeavesNoLink() {
        assertNull(ShotLink.of(context(private = true), null))
        assertNull(ShotLink.openWith(context(private = true)))
    }

    @Test fun onlyWebAddressesBecomeLinks() {
        assertNull(ShotLink.of(context(url = "javascript:alert(1)"), null))
        assertNull(ShotLink.of(context(url = "about:home"), null))
        assertNotNull(ShotLink.of(context(), null))
    }

    @Test fun aBookLinkPointsToTheParagraphOfTheHighlight() {
        val epub = context(ShotContext.BOOK, "", book = mapOf("book_id" to "7", "chapter" to "2", "cfi" to "/4/2:0", "progress" to "0.5"), blocks = """{"9":["/4/98:80",50,80,3]}""")
        val mark = ShotMark("Celá věta.", "Celá věta.", 9, emptyList())
        assertEquals(
            "shiroikuma-shosekietsuran://open?book=7&title=Kniha%20%26%20j%C3%A1&chapter=3&cfi=%2F4%2F98%3A80&block=50&offset=80" +
                "&quote=Cel%C3%A1%20v%C4%9Bta.&line=Cel%C3%A1%20v%C4%9Bta.",
            ShotLink.of(epub, mark),
        )
        val pdf = context(ShotContext.BOOK, "", book = mapOf("book_id" to "7", "page" to "4"), blocks = """{"1":[5]}""")
        assertTrue(ShotLink.of(pdf, mark.copy(block = 1))!!.contains("&page=5&"))
        assertTrue(ShotLink.of(pdf, null)!!.endsWith("&page=4"))
        assertNull(ShotLink.of(context(ShotContext.BOOK, ""), null))
    }

    @Test fun theSearchLineIsWholeWordsOfOneLine() {
        val units = ShotWords.units(page("x end nachá-", "zejí se jinde dnes a", "potom"))
        assertEquals("se jinde dnes a", ShotLink.searchLine(units, 1..8))
        assertEquals("x end", ShotLink.searchLine(units, 0..1))
    }

    // ---- filing

    @Test fun systemNamesAreRead() {
        val name = ShotFileName.parse("Screenshot_20261227_171940_shiroikuma.kako.jpg")!!
        assertEquals("shiroikuma.kako", name.app)
        assertEquals("2026-12-27 17:19:40", SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(name.at))
        assertNull(ShotFileName.parse("Screenshot_20261227_171940.jpg")!!.app)
        assertNull(ShotFileName.parse("000_2026-12-27_17-19-40_a.b.jpg"))
        assertNull(ShotFileName.parse("Screenshot_20261327_171940_a.b.jpg"))
    }

    @Test fun theFirstRuleThatFitsWins() {
        val (rules, bad) = ShotRules.parse(ShotRules.DEFAULT)
        assertEquals(emptyList<String>(), bad)
        assertEquals("[06][742][607][00] 書籍の一節", rules.category(ShotFacts(kind = "book")))
        assertEquals("[06][742][227][719] 日本語の言葉", rules.category(ShotFacts(kind = "entry", app = "shiroikuma.jisho")))
        assertEquals("[06][742][60] 地図", rules.category(ShotFacts(kind = "page", site = "mapy.cz")))
        assertEquals("[06][742][332] 読み物", rules.category(ShotFacts(kind = "article", site = "ct24.cz")))
        assertEquals("[06][742][414] やり取り", rules.category(ShotFacts(app = "shiroikuma.jami", codes = listOf("x"))))
        assertEquals("[06][742][17][193] 動画の一場面", rules.category(ShotFacts(kind = "video", app = "shiroikuma.jiyudoga", site = "youtu.be")))
        assertEquals("[06][742][314] 読み取り", rules.category(ShotFacts(app = "a.b", codes = listOf("x"))))
        assertEquals("[06][742][021] その他", rules.category(ShotFacts(app = "a.b")))
        assertEquals("[06][742][263] あの日の一枚", rules.category(ShotFacts(kind = "day", app = "shiroikuma.hyakumanshunkan")))
        // What is shown and kept in the picture is the word without its codes.
        assertEquals("読み物", ShotRules.plain("[06][742][332] 読み物"))
        assertEquals("切り抜き", ShotRules.plain("[06][742] 切り抜き"))
        assertEquals("plain", ShotRules.plain("plain"))
        assertEquals(9, rules.names.size)
    }

    @Test fun badRulesAreNamedAndACategoryStaysOneDirectory() {
        val (rules, bad) = ShotRules.parse("nonsense\n../x = app:a\nc = colour:red\n荷 = text:zásilk*číslo")
        assertEquals(listOf("nonsense", "c = colour:red"), bad)
        assertEquals("x", rules.category(ShotFacts(app = "a")))
        assertEquals("荷", rules.category(ShotFacts(text = "Vaše zásilka\nmá číslo 5")))
        assertEquals("", rules.category(ShotFacts()))
    }

    @Test fun namesAreSafe() {
        val at = ShotFileName.parse("Screenshot_20261227_171940_a.b.jpg")!!.at
        assertEquals("2026-12-27_17-19-40 mobilmania.cz", ShotNaming.name(at, ShotFacts(site = siteOf("https://www.mobilmania.cz/a?b=c|d#e")), "火狐", null, emptyList()))
        assertEquals("2026-12-27_17-19-40 A／B", ShotNaming.name(at, ShotFacts(kind = "book", title = "A/B: C"), "書籍閲覧", null, emptyList()))
        assertEquals("2026-12-27_17-19-40", ShotNaming.name(at, ShotFacts(), "", null, emptyList()))
        assertTrue(shotAppListed("com.bank.*, a.b", "com.bank.app"))
        assertFalse(shotAppListed("com.bank", "com.bankrot"))
        assertFalse(shotAppListed("", "a.b"))
    }

    @Test fun theContextIsMatchedByAppAndTime() {
        val a = ShotContext(at = 100_000, app = "a")
        val b = ShotContext(at = 103_000, app = "b")
        assertEquals(a, ShotMatch.find(listOf(a, b), "a", 103_000, true))
        assertNull(ShotMatch.find(listOf(a), "a", 160_000, true))
        assertEquals(a, ShotMatch.find(listOf(a), "a", 160_000, false))
        assertNull(ShotMatch.find(listOf(a), "c", 100_000, false))
    }

    // ---- the file

    private val info = ShotInfo(
        id = "uuid:1", createdAt = "2026-12-27T17:19:40+01:00", link = "https://e.org/?a=1&b=<2>#:~:text=x", openWith = "shiroikuma.kako",
        title = "Žluťoučký “kůň” & 猫", appPackage = "shiroikuma.kako", appLabel = "白い熊 火狐", category = "網", kind = "page",
        tags = listOf("網", "e.org"), highlights = listOf("One.", "Two < three."), highlightPlaces = listOf("{\"block\":1}", "{}"),
        highlightParagraphs = listOf("První řádek\nDruhý řádek 😀"), codes = listOf("https://x/"), place = "{\"page\":\"4\"}",
    )

    @Test fun xmpRoundTrips() {
        assertEquals(info, ShotXmp.parse(ShotXmp.build(info)))
        assertEquals(ShotInfo(id = "a"), ShotXmp.parse(ShotXmp.build(ShotInfo(id = "a"))))
        assertEquals("ab\nc", ShotXmp.parse(ShotXmp.build(ShotInfo(id = "a", title = "a\u0000b\r\u0008c")))!!.title)
        assertNull(ShotXmp.parse("<x:xmpmeta xmlns:x=\"adobe:ns:meta/\"></x:xmpmeta>"))
        assertNull(ShotXmp.parse("junk"))
    }

    /** 1×1 lossy WebP. */
    private val webp = Base64.getDecoder().decode("UklGRiIAAABXRUJQVlA4IBYAAAAwAQCdASoBAAEADsD+JaQAA3AAAAAA")

    @Test fun webpTakesAndGivesBackXmp() {
        val xmp = ShotXmp.build(info)
        val exif = "MM\u0000*abc".toByteArray(Charsets.ISO_8859_1)
        val once = ShotContainer.withXmpWebp(webp, xmp, exif, 1, 1)
        assertEquals(xmp, ShotContainer.readXmp(once))
        assertEquals(0, once.size % 2)
        assertEquals(0x0C, once[20].toInt())
        // A second time replaces and does not pile up.
        assertArrayEquals(once, ShotContainer.withXmpWebp(once, xmp, exif, 1, 1))
        assertNull(ShotContainer.readXmp(webp))
    }

    @Test fun jpegTakesAndGivesBackXmpAndStillDecodes() {
        val image = java.awt.image.BufferedImage(20, 10, java.awt.image.BufferedImage.TYPE_INT_RGB)
        val jpeg = ByteArrayOutputStream().also { ImageIO.write(image, "jpg", it) }.toByteArray()
        val xmp = ShotXmp.build(info)
        val out = ShotContainer.withXmpJpeg(jpeg, xmp)!!
        assertEquals(xmp, ShotContainer.readXmp(out))
        assertEquals(20, ImageIO.read(ByteArrayInputStream(out)).width)
        assertNull(ShotContainer.withXmpJpeg(jpeg, "x".repeat(70_000)))
        assertNull(ShotContainer.jpegExif(jpeg))
    }

    @Test fun aHighlightKeepsItsParagraphAndNoOther() {
        fun word(t: String, x: Int, block: Int) = ShotWord(t, ShotRect(x, block * 50, x + 40, block * 50 + 30), block)
        val units = ShotWords.units(listOf(word("One.", 0, 0), word("Two", 0, 1), word("three.", 50, 1), word("Four.", 100, 1), word("Five.", 0, 2)))
        val at = units.indexOfFirst { it.text == "three." }
        val mark = ShotMark.of(units, at..at)
        assertEquals("three.", mark.text)
        assertEquals("Two three. Four.", mark.paragraph)
        val across = ShotMark.of(units, at..units.lastIndex)
        assertEquals("Two three. Four.", across.paragraph.substringBefore(" Five."))
        val long = ShotWords.units((0 until 5000).map { ShotWord("w$it", ShotRect(it % 10 * 60, it / 10 * 40, it % 10 * 60 + 50, it / 10 * 40 + 30), 0) })
        val near = ShotMark.of(long, 2500..2500).paragraph
        assertEquals(true, "w2500" in near && near.length in 2900..3200)
    }

    // ---- the whole page

    @Test fun aPageComesInPartsUntilItsEnd() {
        val asked = ArrayList<Int>()
        fun part(next: Int) = ShotPage.Part(next, 2048, 65_500, "https://e.org/", "T")
        val whole = ShotPage.all { i, from -> asked += from; part(if (i < 2) from + 65_500 else 0) }
        assertEquals(3, whole.size)
        assertEquals(listOf(0, 65_500, 131_000), asked)
        // A book without an end is cut off, and says so by its last `next`.
        val long = ShotPage.all { _, from -> part(from + 65_500) }
        assertEquals(ShotPage.MOST, long.size)
        assertEquals(true, long.last().next > 0)
        assertEquals(true, runCatching { ShotPage.all { _, _ -> part(65_500) } }.isFailure)
        assertEquals(true, runCatching { ShotPage.all { _, _ -> ShotPage.Part(0, 0, 0, "", "") } }.isFailure)
    }

    // ---- the marker

    @Test fun theMarkerIsYellowWithBlackLettersOnAnyGround() {
        for (ground in listOf(0xFF000000.toInt(), 0xFFFFFFFF.toInt())) {
            val letters = ground xor 0x00FFFFFF
            val pixels = IntArray(300 * 100) { ground }
            for (y in 45..55) for (x in 100..110) pixels[y * 300 + x] = letters
            val patch = ShotMarker.paint(pixels, 300, 100, listOf(ShotRect(80, 35, 220, 65))).single()
            fun at(x: Int, y: Int) = patch.pixels[(y - patch.rect.top) * patch.rect.width + x - patch.rect.left]
            assertEquals(ShotMarker.DEFAULT_COLOUR, at(150, 50))
            assertEquals(0xFF000000.toInt(), at(105, 50))
            assertEquals(ground, at(patch.rect.left, patch.rect.top))
        }
    }

    @Test fun overlappingSwipesTurnLettersOverOnce() {
        val pixels = IntArray(300 * 120) { 0xFF000000.toInt() }
        val patches = ShotMarker.paint(pixels, 300, 120, listOf(ShotRect(60, 20, 240, 62), ShotRect(60, 55, 240, 100)))
        val out = pixels.copyOf()
        patches.forEach { p -> for (y in 0 until p.rect.height) for (x in 0 until p.rect.width) out[(p.rect.top + y) * 300 + p.rect.left + x] = p.pixels[y * p.rect.width + x] }
        for (y in 24..95) assertEquals("row $y", ShotMarker.DEFAULT_COLOUR, out[y * 300 + 150])
    }

    @Test fun aMarkerAtTheEdgeStaysInsideThePicture() {
        val patches = ShotMarker.paint(IntArray(50 * 50), 50, 50, listOf(ShotRect(-5, -5, 60, 30), ShotRect(0, 45, 50, 70)))
        assertTrue(patches.all { it.rect.left >= 0 && it.rect.top >= 0 && it.rect.right <= 50 && it.rect.bottom <= 50 })
    }

    // ---- scanned pages

    @Test fun wordsOfAScanMoveOntoThePrint() {
        val gray = ByteArray(600 * 100)
        // Three printed words at y 50..70, reported 14 px too high and a little to the side.
        val printed = listOf(40..140, 170..260, 300..420)
        for (r in printed) for (x in r) if ((x - r.first) % 12 < 8) for (y in 50..70) gray[y * 600 + x] = -1
        val picture = ShotGray(gray, 600, 100)
        val words = listOf(ShotRect(50, 30, 152, 62), ShotRect(162, 30, 250, 62), ShotRect(290, 30, 405, 62)).mapIndexed { i, r -> ShotWord("w$i", r, 0) }
        val moved = ShotSnap.snap(words, picture)
        assertEquals(listOf(40, 170, 300), moved.map { it.rect.left })
        assertTrue(moved.all { it.rect.top in 40..50 && it.rect.bottom >= 70 })
        // Nothing printed there: the app's places stay.
        assertEquals(words, ShotSnap.snap(words, ShotGray(ByteArray(600 * 100), 600, 100)))
    }

    // ---- the settings

    @Test fun originalsAreNeverRemovedForWantOfASetting() {
        assertNotNull(ShotOptions(directory = "/a", originals = "").fault())
        assertNotNull(ShotOptions(directory = "/a", originals = "%Kaimei_RefOriginals").fault())
        assertNotNull(ShotOptions(directory = "%Kaimei_RefDir", originals = "/b").fault())
        assertNull(ShotOptions(directory = "/a", originals = "/a/b").fault())
        assertNull(ShotOptions(directory = "/a", originals = ShotOptions.DELETE).fault())
    }

    // ---- changing a highlight

    @Test fun drawingInsideAHighlightKeepsOnlyThatPart() {
        assertEquals(listOf(12..15), ShotMarks.draw(listOf(10..20), 12, 15))
        assertEquals(listOf(12..15), ShotMarks.draw(listOf(10..20), 15, 12))
        // Begun inside and drawn out of it: from where the finger went down.
        assertEquals(listOf(18..25), ShotMarks.draw(listOf(10..20), 18, 25))
        // Begun outside, it takes in what it meets.
        assertEquals(listOf(5..20), ShotMarks.draw(listOf(10..20), 5, 12))
        assertEquals(listOf(30..40, 12..15), ShotMarks.draw(listOf(10..20, 30..40), 12, 15))
    }

    @Test fun anEndCanBePulledButNeverPastTheOther() {
        assertEquals(12..20, ShotMarks.pull(10..20, start = true, unit = 12))
        assertEquals(20..20, ShotMarks.pull(10..20, start = true, unit = 26))
        assertEquals(10..14, ShotMarks.pull(10..20, start = false, unit = 14))
        assertEquals(10..10, ShotMarks.pull(10..20, start = false, unit = 3))
        assertEquals(listOf(10..34), ShotMarks.place(listOf(10..20, 30..34), 10..31, instead = 10..20))
    }

    @Test fun anOpenPictureIsKnownUnderEveryNameOfItsDirectory() {
        val dir = java.nio.file.Files.createTempDirectory("shot")
        val real = java.nio.file.Files.createDirectory(dir.resolve("real"))
        val link = java.nio.file.Files.createSymbolicLink(dir.resolve("sdcard"), real)
        java.nio.file.Files.createFile(real.resolve("a.jpg"))
        ShotStore.claim(real.resolve("a.jpg").toString())
        assertTrue(ShotStore.isClaimed(link.resolve("a.jpg").toString()))
        ShotStore.release(link.resolve("a.jpg").toString())
        assertFalse(ShotStore.isClaimed(real.resolve("a.jpg").toString()))
        dir.toFile().deleteRecursively()
    }

    // ---- the pen

    /** Turns by [turns] circles round the middle; more than one means that the ends overlap. */
    private fun ring(x: Float, y: Float, rx: Float, ry: Float, turns: Float) = ShotStroke(
        FloatArray(80) { x + rx * kotlin.math.cos(it / 79f * turns * 2 * Math.PI).toFloat() },
        FloatArray(80) { y + ry * kotlin.math.sin(it / 79f * turns * 2 * Math.PI).toFloat() },
    )

    /** Three lines of four words, 100 px wide and 40 high; the third line is another paragraph. */
    private val board = (0 until 12).map {
        val left = it % 4 * 110
        val top = it / 4 * 60
        ShotWord("w$it", ShotRect(left, top, left + 100, top + 40), if (it < 8) 0 else 1)
    }

    @Test fun onlyALineThatGoesRoundIsARing() {
        assertTrue(ShotPen.goesRound(ring(200f, 100f, 90f, 60f, 1f)))
        assertTrue(ShotPen.goesRound(ring(200f, 100f, 90f, 60f, 1.2f)))
        assertTrue(ShotPen.goesRound(ring(200f, 100f, 90f, 60f, 0.9f)))
        assertFalse(ShotPen.goesRound(ring(200f, 100f, 90f, 60f, 0.6f)))
        // An underline drawn to and fro, and a full stop.
        assertFalse(ShotPen.goesRound(ShotStroke(FloatArray(60) { (it % 20) * 15f }, FloatArray(60) { 100f + it })))
        assertFalse(ShotPen.goesRound(ring(200f, 100f, 6f, 6f, 1f)))
    }

    @Test fun aRingNamesTheTextInsideIt() {
        val units = ShotWords.units(board)
        // Round the two middle words of the first two lines.
        for (turns in listOf(0.95f, 1f, 1.2f)) {
            val ring = ShotPen.ring(units, ring(215f, 50f, 130f, 75f, turns))!!
            assertEquals("w1 w2 w5 w6", ring.mark.text)
            // Two words in a row lead nowhere for certain.
            assertNull(ring.passage)
        }
        val all = ShotPen.ring(units, ring(215f, 80f, 400f, 300f, 1f))!!
        assertEquals("w0 w1 w2 w3 w4 w5 w6 w7\nw8 w9 w10 w11", all.mark.text)
        assertEquals("w0 w1 w2 w3 w4 w5 w6 w7", all.passage!!.text)
        assertNull(ShotPen.ring(units, ring(900f, 900f, 90f, 60f, 1f)))
        assertNull(ShotPen.ring(emptyList(), ring(215f, 80f, 400f, 300f, 1f)))
    }

    @Test fun thePensThicknessIsNeverNothing() {
        assertEquals(6f, com.sysadmindoc.ruledeck.core.actions.penWidthOf("6"), 0f)
        assertEquals(2.5f, com.sysadmindoc.ruledeck.core.actions.penWidthOf("2,5"), 0f)
        for (bad in listOf(null, "", "0", "-3", "%Kaimei_PenWidth")) assertEquals(ShotPen.DEFAULT_WIDTH, com.sysadmindoc.ruledeck.core.actions.penWidthOf(bad), 0f)
        assertEquals(40f, com.sysadmindoc.ruledeck.core.actions.penWidthOf("400"), 0f)
    }

    // ---- places on a map, and what is playing

    @Test fun aPlaceOnTheMapIsOpenedByTheMapThatWasAsked() {
        fun map(url: String, kind: String = ShotContext.PLACE) = ShotContext(at = 0, app = "shiroikuma.chizu", kind = kind, url = url)
        assertEquals("geo:50.08804,14.42076?z=17", ShotLink.of(map("geo:50.08804,14.42076?z=17"), null))
        assertEquals("shiroikuma.chizu", ShotLink.openWith(map("geo:-33.9,151.2?z=9.5")))
        // Nothing else becomes a link, whoever answers it.
        for (bad in listOf("geo:", "geo:0,0?q=x", "intent://x", "file:///sdcard/a", "geo:1,2#x", "")) {
            assertNull(ShotLink.of(map(bad), null))
            assertNull(ShotLink.openWith(map(bad)))
        }
        assertNull(ShotLink.of(map("geo:1,2", kind = ShotContext.NONE), null))
        assertNull(ShotLink.of(map("geo:1,2").copy(private = true), null))
    }

    @Test fun thePlayerOnThePictureComesBeforeTheOneBehindIt() {
        fun playing(app: String) = ShotPlaying(app = app, title = "t")
        fun session(app: String, active: Boolean, titled: Boolean = true) = ShotPlaying.Companion.Session(app, active, if (titled) playing(app) else null)
        val music = session("music", active = true)
        val paused = session("video", active = false)
        assertEquals("video", ShotPlaying.choose(listOf(music, paused), "video")!!.app)
        assertEquals("music", ShotPlaying.choose(listOf(paused, music), "browser")!!.app)
        assertNull(ShotPlaying.choose(listOf(paused), "browser"))
        assertNull(ShotPlaying.choose(listOf(session("music", active = true, titled = false)), "music"))
    }

    @Test fun thePlaceInAVideoIsWhereItIsNow() {
        assertEquals(15_000L, ShotPlaying.position(10_000, 1_000, 1f, running = true, now = 6_000, duration = 60_000))
        assertEquals(20_000L, ShotPlaying.position(10_000, 1_000, 2f, running = true, now = 6_000, duration = 60_000))
        assertEquals(10_000L, ShotPlaying.position(10_000, 1_000, 1f, running = false, now = 6_000, duration = 60_000))
        assertEquals(60_000L, ShotPlaying.position(10_000, 1_000, 1f, running = true, now = 600_000, duration = 60_000))
        assertNull(ShotPlaying.position(-1, 1_000, 1f, running = true, now = 6_000, duration = null))
    }

    @Test fun whatIsPlayingTravelsInThePicture() {
        val json = kotlinx.serialization.json.Json
        val song = ShotPlaying(app = "a.b", title = "Má vlast & <Šárka> 「川」", artist = "Smetana", position = 754_000)
        val text = json.encodeToString(ShotPlaying.serializer(), song)
        assertFalse("null" in text)
        val back = ShotXmp.parse(ShotXmp.build(ShotInfo(id = "uuid:1", playing = text)))!!
        assertEquals(song, json.decodeFromString(ShotPlaying.serializer(), back.playing!!))
    }
}
