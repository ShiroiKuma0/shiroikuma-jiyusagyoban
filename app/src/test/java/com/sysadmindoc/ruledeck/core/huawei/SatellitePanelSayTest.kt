package com.sysadmindoc.ruledeck.core.huawei

import com.sysadmindoc.ruledeck.core.actions.HuaweiGnssAction
import com.sysadmindoc.ruledeck.core.engine.VariableStore
import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.Loc
import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What the app writes for the two satellite panels: one language on a panel, decided by the test
 * that picks the page (`html_ja` when the app is in Japanese, `html_cs` when it is in Czech), and
 * English, word for word, in every variable that something matches or writes to a report.
 */
class SatellitePanelSayTest {

    private val before: Locale = Locale.getDefault()

    @After
    fun followTheMachineAgain() = Locale.setDefault(before)

    private fun app(tag: String) = Locale.setDefault(Locale.forLanguageTag(tag))

    @Test
    fun `the panel follows the app in Japanese and Czech, and is English in every other language`() {
        assertEquals(BandLanguage.JA, PanelSay.language("ja"))
        assertEquals(BandLanguage.EN, PanelSay.language("en"))
        // The pages have a Czech column since 2026-12-11: a Czech app shows it, with Czech values.
        assertEquals(BandLanguage.CS, PanelSay.language("cs"))
        assertEquals(BandLanguage.EN, PanelSay.language("de"))
        app("ja-JP")
        assertEquals(BandLanguage.JA, PanelSay.language())
        app("cs-CZ")
        assertEquals(BandLanguage.CS, PanelSay.language())
        app("de-DE")
        assertEquals(BandLanguage.EN, PanelSay.language())
    }

    @Test
    fun `a phase from the app's tables follows the panel's language`() {
        app("en-US")
        assertEquals("Waiting for the watch", PanelSay.tr("Waiting for the watch"))
        assertEquals("Fitting GPS", PanelSay.tr("Fitting %1\$s", "GPS"))
        app("ja-JP")
        assertEquals("時計を待っています", PanelSay.tr("Waiting for the watch"))
        assertEquals("GPSを当てはめ中", PanelSay.tr("Fitting %1\$s", "GPS"))
        app("cs-CZ")
        assertEquals("Čeká se na hodinky", PanelSay.tr("Waiting for the watch"))
        assertEquals("Prokládání GPS", PanelSay.tr("Fitting %1\$s", "GPS"))
    }

    @Test
    fun `a matched variable keeps its English and its twin follows the panel`() {
        val alert = PanelSay.alertRanOut.of(16L)
        for ((tag, shown) in listOf("en-US" to alert.en, "ja-JP" to alert.ja, "cs-CZ" to alert.cs, "de-DE" to alert.en)) {
            app(tag)
            val variables = VariableStore()
            PanelSay.set(variables, "HUAWEI_PgnssAlert", alert)
            assertEquals(
                "THE WATCH'S FORECAST RAN OUT 16 h AGO — it has been fixing the slow way since. " +
                    "Press 更新 on the watch while this is open.",
                variables.get("HUAWEI_PgnssAlert"),
            )
            assertEquals(tag, shown, variables.get("HUAWEI_PgnssAlertShown"))
            // Cleared together.
            PanelSay.set(variables, "HUAWEI_PgnssAlert", NO_LOC)
            assertEquals("", variables.get("HUAWEI_PgnssAlert"))
            assertEquals("", variables.get("HUAWEI_PgnssAlertShown"))
        }
        assertTrue("時計の予測暦は 16 時間前に切れました" in alert.ja)
    }

    /** The page matches two substrings, and the serve matches the marker of a failed build. */
    @Test
    fun `the English of every alert still carries what is matched`() {
        assertTrue("FORECAST RAN OUT" in PanelSay.alertRanOut.of(3L).en)
        assertTrue("forecast has " in PanelSay.alertRunningOut.of(3L).en)
        val marker = PanelSay.notRebuilt(HuaweiGnssAction.NOT_REBUILT)
        val cancelled = PanelSay.alertCancelled.of(marker, 2)
        val failed = PanelSay.alertFailed.of(marker, "Unable to resolve host")
        assertEquals(
            "THE SET WAS NOT REBUILT — cancelled at step 2. The watch still holds whatever it had " +
                "before, which may be out of date.",
            cancelled.en,
        )
        assertEquals(
            "THE SET WAS NOT REBUILT — Unable to resolve host. The watch still holds the previous " +
                "set, which may be out of date. Nothing new has been handed over.",
            failed.en,
        )
        assertTrue(cancelled.ja.startsWith("一式は作り直していません — 手順 2 で中止しました"))
        assertFalse("the Japanese is not what the serve matches", failed.ja.startsWith(HuaweiGnssAction.NOT_REBUILT))
        assertEquals(
            "THE SET ON THE PHONE HAS ONLY 5 h LEFT, and this run wanted at least 48. Nothing was " +
                "handed over. Rebuild with 衛星 生成.",
            PanelSay.alertTooOld.of(5L, 48L).en,
        )
        assertTrue(PanelSay.alertNotGiven.of("HW_PGNSS_GPS").en.startsWith("THE WATCH WAS NOT GIVEN THE FORECAST — "))
        assertTrue(
            PanelSay.alertAlmanacStale.of(PanelSay.almanacDaysOld.of("galileo", 3L), 30, "2026-12-15").en
                .startsWith("THE ALMANAC IS STALE — galileo 3 days old: a publication that was due is missing."),
        )
        assertTrue(PanelSay.alertAlmanacBad.of(PanelSay.almanacOff, "x").en.startsWith("THE ALMANAC IS OFF — x. "))
    }

    @Test
    fun `the summary of a hand-over reads in English as it always has`() {
        val said = HuaweiGnssAction.summaryOf(
            asked = true, source = "pgnss", offered = 7, offeredBytes = 806_515, fresh = 7,
            served = listOf("HW_PGNSS_GPS", "HW_PGNSS_BDS"), servedBytes = 799_112, detail = "watch asked; ",
        )
        assertEquals(
            "watch asked for pgnss · offered 7 file(s), 806515 B (7 from the app's own store) · " +
                "it took HW_PGNSS_GPS, HW_PGNSS_BDS (799112 B) · watch asked; ",
            said.en,
        )
        assertEquals(
            "時計が pgnss を求めました · 7 件（806515 B）を提示（うち 7 件はアプリ自身の保管分） · " +
                "受け取り: HW_PGNSS_GPS, HW_PGNSS_BDS（799112 B） · watch asked; ",
            said.ja,
        )
        val nothing = HuaweiGnssAction.summaryOf(false, null, 1, 7403, 0, emptyList(), 0, "")
        assertEquals("watch did not ask · offered 1 file(s), 7403 B · the watch took NOTHING", nothing.en)
        assertEquals("時計は求めませんでした · 1 件（7403 B）を提示 · 時計は何も受け取りませんでした", nothing.ja)
    }

    @Test
    fun `a duration keeps its two largest units in each language`() {
        assertEquals(Loc("42s", "42 秒", "42 s"), PanelSay.duration(42))
        assertEquals(Loc("3m 4s", "3 分 4 秒", "3 min 4 s"), PanelSay.duration(184))
        assertEquals(Loc("1h 2m", "1 時間 2 分", "1 h 2 min"), PanelSay.duration(3_725))
    }

    @Test
    fun `every text has its three languages, the same placeholders, and the right words`() {
        val placeholder = Regex("""%(?:\d+\$)?[sd]|%%""")
        val fields = PanelSay::class.java.declaredFields.filter { it.type == Loc::class.java }.map { field ->
            field.isAccessible = true
            field.name to (field.get(PanelSay) as Loc)
        }
        val lines = fields + PanelSay.steps.mapIndexed { i, loc -> "steps[$i]" to loc } +
            ("notRebuilt" to PanelSay.notRebuilt(HuaweiGnssAction.NOT_REBUILT))
        assertTrue("PanelSay lost its lines", lines.size > 35)
        val problems = ArrayList<String>()
        for ((name, loc) in lines) {
            if (loc.en.isBlank() || loc.ja.isBlank() || loc.cs.isBlank()) problems += "$name: a language is blank"
            val wanted = placeholder.findAll(loc.en).map { it.value }.sorted().toList()
            for ((language, text) in listOf("ja" to loc.ja, "cs" to loc.cs)) {
                if (placeholder.findAll(text).map { it.value }.sorted().toList() != wanted) {
                    problems += "$name: placeholders differ in $language"
                }
            }
            // 時計 for the watch, as GnssSay says it; never the band, never a loan word for it.
            for (word in listOf("ウォッチ", "バンド", "フォルダ")) if (word in loc.ja) problems += "$name: $word"
            if ("složk" in loc.cs.lowercase()) problems += "$name: a directory is „adresář“"
            if ('"' in loc.cs || '“' in loc.cs && '„' !in loc.cs) problems += "$name: Czech quotes are „…“"
        }
        assertEquals(emptyList<String>(), problems)
    }
}
