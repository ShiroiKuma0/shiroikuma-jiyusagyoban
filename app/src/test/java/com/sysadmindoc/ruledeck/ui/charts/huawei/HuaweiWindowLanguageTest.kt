package com.sysadmindoc.ruledeck.ui.charts.huawei

import com.sysadmindoc.ruledeck.core.huawei.HuaweiFileClient
import com.sysadmindoc.ruledeck.core.huawei.HuaweiFileIncompleteException
import com.sysadmindoc.ruledeck.core.huawei.HuaweiResultException
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSaidException
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSay
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSessionGuard
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSleepHeld
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSyncTrouble
import com.sysadmindoc.ruledeck.core.huawei.HuaweiTimeoutException
import com.sysadmindoc.ruledeck.core.huawei.of
import com.sysadmindoc.ruledeck.core.huawei.plain
import com.sysadmindoc.ruledeck.core.huawei.plus
import com.sysadmindoc.ruledeck.core.huawei.said
import com.sysadmindoc.ruledeck.core.huawei.shown
import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.BandText
import com.sysadmindoc.ruledeck.ui.charts.Loc
import com.sysadmindoc.ruledeck.ui.charts.weekdayShort
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The 健康 windows have their own language, and a window set to Japanese shows no English.
 *
 * These are the texts that used to bypass that: the outcome lines of a hand-over to 白い熊 地図, the
 * one-line results of the faces window, the info-sheet headings and the compact durations. Each was
 * a bare English literal or followed the APP's language instead of the window's.
 */
class HuaweiWindowLanguageTest {

    private val statusLines: List<Pair<String, Loc>> = listOf(
        "chizuNoTrack" to HuaweiText.chizuNoTrack,
        "chizuNoToken" to HuaweiText.chizuNoToken,
        "chizuStageTrackFailed" to HuaweiText.chizuStageTrackFailed,
        "chizuStageMapFailed" to HuaweiText.chizuStageMapFailed,
        "chizuNoAnswer" to HuaweiText.chizuNoAnswer,
        "chizuSent" to HuaweiText.chizuSent,
        "chizuNoMapWritten" to HuaweiText.chizuNoMapWritten,
        "chizuMapCached" to HuaweiText.chizuMapCached,
        "chizuNotSentYet" to HuaweiText.chizuNotSentYet,
        "chizuOpened" to HuaweiText.chizuOpened,
        "chizuOpenFailed" to HuaweiText.chizuOpenFailed,
        "chizuNotInstalled" to HuaweiText.chizuNotInstalled,
        "chizuOpenedOldPath" to HuaweiText.chizuOpenedOldPath,
        "walksNoUsablePoints" to HuaweiText.walksNoUsablePoints,
        "failed" to HuaweiText.failed,
        "facesCouldNotOpen" to HuaweiText.facesCouldNotOpen,
        "facesRemoved" to HuaweiText.facesRemoved,
        "facesStillOnWatch" to HuaweiText.facesStillOnWatch,
        "facesNowShowing" to HuaweiText.facesNowShowing,
        "facesKeptOld" to HuaweiText.facesKeptOld,
        "info" to HuaweiText.info,
        "infoWhat" to HuaweiText.infoWhat,
        "infoHow" to HuaweiText.infoHow,
        "infoRead" to HuaweiText.infoRead,
        "infoCaveat" to HuaweiText.infoCaveat,
        "minutes" to HuaweiText.minutes,
        "hours" to HuaweiText.hours,
        "hoursMinutes" to HuaweiText.hoursMinutes,
        "compactHoursMinutes" to HuaweiText.compactHoursMinutes,
        "compactMinutesSeconds" to HuaweiText.compactMinutesSeconds,
        "compactMinutes" to HuaweiText.compactMinutes,
        "compactSeconds" to HuaweiText.compactSeconds,
        "compactHoursDecimal" to HuaweiText.compactHoursDecimal,
    )

    /** A workspace variable is machine text and keeps its spelling in every language. */
    private fun withoutVariables(text: String) = text.replace(Regex("%[A-Za-z_]+"), "")

    @Test
    fun `the Japanese of every status line holds no English word`() {
        val word = Regex("[A-Za-z][A-Za-z][A-Za-z]+")
        statusLines.forEach { (name, loc) ->
            val english = word.findAll(withoutVariables(loc.ja)).map { it.value }.toList()
            assertTrue("$name still says $english in Japanese: ${loc.ja}", english.isEmpty())
        }
    }

    @Test
    fun `every status line is translated into Czech, and never by pasting the Japanese`() {
        val kana = Regex("[\\u3040-\\u30ff]")
        statusLines.forEach { (name, loc) ->
            assertTrue("$name is blank in Czech", loc.cs.isNotBlank())
            assertTrue("$name is blank in English", loc.en.isNotBlank())
            // 「白い熊 地図」 is a name and stays as it is in every language.
            if (kana.containsMatchIn(loc.en)) return@forEach
            assertFalse("$name holds Japanese in its Czech slot: ${loc.cs}", kana.containsMatchIn(loc.cs))
            assertFalse("$name says „složka“", loc.cs.lowercase().contains("složk"))
        }
    }

    @Test
    fun `the names that must stay literal do`() {
        for (lang in BandLanguage.entries) {
            assertTrue(HuaweiText.chizuNoToken[lang].contains("%Huawei_ChizuToken"))
            assertTrue(HuaweiText.chizuNoToken[lang].contains("地図"))
            assertTrue(HuaweiText.chizuOpenedOldPath[lang].contains("5.4.0+024"))
        }
    }

    @Test
    fun `a duration is written the way the window's language writes it`() {
        assertEquals("0h 29m", hhmm(1740, BandLanguage.EN))
        assertEquals("0時間29分", hhmm(1740, BandLanguage.JA))
        assertEquals("0 h 29 min", hhmm(1740, BandLanguage.CS))
        assertEquals("19m 5s", shortDuration(1145, BandLanguage.EN))
        assertEquals("19分5秒", shortDuration(1145, BandLanguage.JA))
        assertEquals("45秒", shortDuration(45, BandLanguage.JA))
        assertEquals("1時間2分", shortDuration(3725, BandLanguage.JA))
        assertEquals("7h 12m", HuaweiSleepFormat.hm(7 * 3600 + 12 * 60, BandLanguage.EN))
        assertEquals("7時間12分", HuaweiSleepFormat.hm(7 * 3600 + 12 * 60, BandLanguage.JA))
        assertEquals("48分", HuaweiSleepFormat.hm(48 * 60, BandLanguage.JA))
    }

    @Test
    fun `minutes are 分 on the health index in Japanese, and every other unit is left alone`() {
        assertEquals("分", BandText.unit("min", BandLanguage.JA))
        assertEquals("min", BandText.unit("min", BandLanguage.EN))
        assertEquals("min", BandText.unit("min", BandLanguage.CS))
        for (unit in listOf("bpm", "mmHg", "ms", "%", "m/s", "歩")) {
            for (lang in BandLanguage.entries) assertEquals(unit, BandText.unit(unit, lang))
        }
    }

    // --- what the sync engine says: status lines, the summary, failure reasons ------------------

    /** Every line the engine can say, with its arguments filled in so that only the wording is left. */
    private val engineLines: List<Pair<String, Loc>> by lazy {
        val said = HuaweiSay::class.java.declaredFields
            .filter { it.type == Loc::class.java }
            .map { field ->
                field.isAccessible = true
                field.name to (field.get(HuaweiSay) as Loc)
            }
        val thrown = listOf(
            "Busy" to HuaweiSessionGuard.Busy().loc,
            "Stalled" to HuaweiSessionGuard.Stalled(420_000).loc,
            "HuaweiResultException" to HuaweiResultException(0x01, 0x02, 100007).loc,
            "HuaweiTimeoutException" to HuaweiTimeoutException(0x01, 0x02).loc,
            "HuaweiFileIncompleteException" to HuaweiFileIncompleteException(
                "7", 100, 40, 2, HuaweiFileClient.Negotiated(1, 2, 3),
            ).loc,
        )
        assertTrue("HuaweiSay lost its lines", said.size > 60)
        said + thrown
    }

    /** A format specifier stands for a number or a name that is the same in every language. */
    private fun filled(text: String) = text.replace(Regex("%([0-9]+\\$)?[ds]"), "7")

    /**
     * What may stay in Latin letters in Japanese, as the Japanese of [HuaweiText] already leaves it:
     * the makers' own names and the names of protocols.
     */
    private val keptInJapanese = setOf("Huawei", "Bluetooth", "Health", "HiChain", "RTCM", "UTC")

    @Test
    fun `the Japanese of everything the sync engine says holds no English word`() {
        val word = Regex("[A-Za-z][A-Za-z][A-Za-z]+")
        engineLines.forEach { (name, loc) ->
            val english = word.findAll(filled(loc.ja)).map { it.value }.filter { it !in keptInJapanese }.toList()
            assertTrue("$name still says $english in Japanese: ${loc.ja}", english.isEmpty())
        }
    }

    @Test
    fun `everything the sync engine says is in Czech too, and never says složka`() {
        val kana = Regex("[\\u3040-\\u30ff]")
        engineLines.forEach { (name, loc) ->
            assertTrue("$name is blank in English", loc.en.isNotBlank())
            assertTrue("$name is blank in Japanese", loc.ja.isNotBlank())
            assertTrue("$name is blank in Czech", loc.cs.isNotBlank())
            assertFalse("$name holds Japanese in its Czech slot: ${loc.cs}", kana.containsMatchIn(loc.cs))
            assertFalse("$name says „složka“", loc.cs.lowercase().contains("složk"))
            assertFalse("$name says “folder”", loc.en.lowercase().contains("folder"))
        }
    }

    @Test
    fun `every language of a line takes the same arguments`() {
        val specifier = Regex("%([0-9]+\\$)?[ds]")
        fun count(text: String) = specifier.findAll(text).count()
        engineLines.forEach { (name, loc) ->
            assertEquals("$name: Japanese takes other arguments", count(loc.en), count(loc.ja))
            assertEquals("$name: Czech takes other arguments", count(loc.en), count(loc.cs))
        }
    }

    @Test
    fun `the English of a failure is its message, word for word as before`() {
        assertEquals("a sync is already running", HuaweiSessionGuard.Busy().message)
        assertEquals(
            "the watch stopped answering — gave up after 420s and hung up",
            HuaweiSessionGuard.Stalled(420_000).message,
        )
        assertEquals("service 0x01 command 0x02 -> 100007", HuaweiResultException(1, 2, 100007).message)
        assertEquals("no reply to 0x01/0x02", HuaweiTimeoutException(1, 2).message)
        val short = HuaweiFileIncompleteException("sleep_state.bin", 100, 40, 2, HuaweiFileClient.Negotiated(1, 2, 3))
        assertEquals(
            "sleep_state.bin: 40 of 100 bytes never arrived after 2 round(s) (watch offered chunk 1, max 2, mode 3)",
            short.message,
        )
        for (e in listOf(
            HuaweiSessionGuard.Busy(), HuaweiSessionGuard.Stalled(420_000), HuaweiResultException(1, 2, 100007),
            HuaweiTimeoutException(1, 2), short, HuaweiSaidException(HuaweiSay.notBound),
        )) {
            assertEquals("the log and the task read the English", e.message, e.shown(BandLanguage.EN))
        }
        assertEquals("not bound — pair the watch first", HuaweiSaidException(HuaweiSay.notBound).message)
    }

    @Test
    fun `a window shows a failure in its own language, and a foreign one in its own words`() {
        assertEquals("同期はすでに実行中です", HuaweiSessionGuard.Busy().shown(BandLanguage.JA))
        assertEquals("synchronizace už běží", HuaweiSessionGuard.Busy().shown(BandLanguage.CS))
        assertEquals("区分 0x01・命令 0x02 → 結果 100007", HuaweiResultException(1, 2, 100007).shown(BandLanguage.JA))
        // The Bluetooth stack's own sentence is not ours to reword — and the cut-link detection reads it.
        val foreign = java.io.IOException("Broken pipe")
        for (lang in BandLanguage.entries) assertEquals("Broken pipe", foreign.shown(lang))
        assertEquals(null, RuntimeException().shown(BandLanguage.JA))
        assertEquals("RuntimeException", RuntimeException().said().en)
    }

    @Test
    fun `a summary is put together in all three languages at once, and the English is the old one`() {
        val summary = HuaweiSay.samples.of(1171, 49, 49) + " · " + HuaweiSay.sleepSegments.of(89) +
            plain(" · ") + HuaweiSay.rrWindows.of(372) + plain(" · ") + HuaweiSay.ecgFailed.of(plain("Broken pipe"))
        assertEquals("1171 samples from 49/49 records · 89 sleep segments · 372 RR windows · ecg: Broken pipe", summary.en)
        assertEquals("記録 49/49 件から標本 1171 件 · 睡眠区間 89 件 · RR 区間 372 件 · 心電図: Broken pipe", summary.ja)
        assertEquals("vzorků: 1171, ze záznamů: 49/49 · úseky spánku: 89 · okna RR: 372 · EKG: Broken pipe", summary.cs)
        // The part a cut link cost is read from the English, whatever the window shows.
        assertEquals(listOf("ecg"), HuaweiSyncTrouble.of(true, summary, 0L)!!.lost)
        // An argument that is itself a line lands in each language's own slot.
        val nested = HuaweiSay.gnssTaken.of(HuaweiSay.gnssForecast, 780)
        assertEquals("forecast taken (780 KB)", nested.en)
        assertEquals("予報暦 受領（780 KB）", nested.ja)
        assertEquals(HuaweiSleepHeld.NOTE, HuaweiSay.sleepHeld.en)
    }

    @Test
    fun `the refusal of the Bluetooth channel is worded in all three languages`() {
        val body = com.sysadmindoc.ruledeck.ProductionSources.block(
            "com/sysadmindoc/ruledeck/core/huawei/HuaweiRfcommClient.kt",
            "private fun refusalMessage(",
            "/** False once the link is gone",
        )
        assertTrue("it hands over a Loc, not a String", "): Loc {" in body)
        assertTrue("この電話の Bluetooth が切になっています" in body)
        assertTrue("**時計を再起動**" in body)
        assertTrue("**Restartujte hodinky**" in body)
    }

    // --- weekdays -----------------------------------------------------------------------------

    @Test
    fun `a weekday is named in the window's language`() {
        // 2026-12-11 is a Friday.
        val friday = java.util.Calendar.getInstance().apply { set(2026, java.util.Calendar.DECEMBER, 11, 12, 0, 0) }.timeInMillis
        assertEquals("Fri", weekdayShort(friday, BandLanguage.EN))
        assertEquals("金", weekdayShort(friday, BandLanguage.JA))
        assertEquals("pá", weekdayShort(friday, BandLanguage.CS))
        assertEquals("月", weekdayShort(1, BandLanguage.JA))
        assertEquals("ne", weekdayShort(7, BandLanguage.CS))
        assertEquals("Sun", weekdayShort(7, BandLanguage.EN))
        for (file in listOf("HuaweiWalksScreen.kt", "HuaweiWorkoutCalendar.kt", "HuaweiWalkDetail.kt")) {
            val src = com.sysadmindoc.ruledeck.ProductionSources.read("com/sysadmindoc/ruledeck/ui/charts/huawei/$file")
            assertFalse("$file dates a walk on screen without the window's language", "walkWhen(walk)," in src)
            assertFalse("$file shows a weekday of a fixed language", "(E)\", java.util.Locale.JAPANESE" in src)
        }
    }
}
