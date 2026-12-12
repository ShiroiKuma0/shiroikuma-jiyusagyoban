package com.sysadmindoc.ruledeck.core.huawei

import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.Loc
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The tasks of 「健康」 the app runs by their Japanese names are found under another name when the
 * project was exported in another language — and exactly as before when it was not.
 */
class HealthTaskNamesTest {

    private val original = HealthTaskNames.source

    @After
    fun noMapAgain() {
        HealthTaskNames.source = original
    }

    private fun map(text: String?) {
        HealthTaskNames.source = { text }
    }

    @Test
    fun `a line is canonical, a tab, the actual name — anything else is skipped`() {
        val parsed = HealthTaskNames.parse(
            "同期（Huawei） -- [727]\tSynchronizovat hodinky\n" +
                "\n" +
                "no tab on this line\n" +
                "\tno canonical name\n" +
                "健康の設定 -- [727][01]\t\n" +
                "  時計接続（D3） -- [727] \t Spárovat hodinky \n" +
                "同期（Huawei） -- [727]\tA second line for the same task\n" +
                "three\tfields\there\n",
        )
        assertEquals(
            mapOf("同期（Huawei） -- [727]" to "Synchronizovat hodinky", "時計接続（D3） -- [727]" to "Spárovat hodinky"),
            parsed,
        )
        assertEquals(emptyMap<String, String>(), HealthTaskNames.parse(null))
        assertEquals(emptyMap<String, String>(), HealthTaskNames.parse("   "))
    }

    @Test
    fun `the exact name wins, the alias is asked only when no task has it`() = runBlocking {
        val aliases = mapOf("同期（Huawei） -- [727]" to "Synchronizovat hodinky")
        val asked = ArrayList<String>()
        // A phone that holds 健康 itself: found at once, the alias never asked.
        val both = setOf("同期（Huawei） -- [727]", "Synchronizovat hodinky")
        assertEquals("同期（Huawei） -- [727]", HealthTaskNames.find("同期（Huawei） -- [727]", aliases) { n -> asked += n; n.takeIf { it in both } })
        assertEquals(listOf("同期（Huawei） -- [727]"), asked)
        // The other phone: only the exported task exists.
        assertEquals("Synchronizovat hodinky", HealthTaskNames.find("同期（Huawei） -- [727]", aliases) { n -> n.takeIf { it == "Synchronizovat hodinky" } })
        // No alias, no task; an alias that leads nowhere; a blank name.
        assertNull(HealthTaskNames.find<String>("時 合わせる -- [727]", aliases) { null })
        assertNull(HealthTaskNames.find<String>("同期（Huawei） -- [727]", aliases) { null })
        assertNull(HealthTaskNames.find("  ", aliases) { it })
        // Without a map every name is looked up as it is, once.
        asked.clear()
        assertNull(HealthTaskNames.find<String>("同期（Huawei） -- [727]", emptyMap()) { n -> asked += n; null })
        assertEquals(listOf("同期（Huawei） -- [727]"), asked)
    }

    @Test
    fun `a text shows the alias when the map has one, else the Japanese name`() {
        map(null)
        assertEquals(HealthTaskNames.PAIR, HealthTaskNames.shown(HealthTaskNames.PAIR))
        assertEquals("時計接続（D3）", HealthTaskNames.shownShort(HealthTaskNames.PAIR))
        assertEquals("健康の設定", HealthTaskNames.shownShort(HealthTaskNames.SETTINGS))
        map("${HealthTaskNames.PAIR}\tSpárovat hodinky\n")
        assertEquals("Spárovat hodinky", HealthTaskNames.shown(HealthTaskNames.PAIR))
        assertEquals("Spárovat hodinky", HealthTaskNames.shownShort(HealthTaskNames.PAIR))
        assertEquals(HealthTaskNames.BUILD, HealthTaskNames.shown(HealthTaskNames.BUILD))
        // The map follows the variable: changed, it is read again.
        map("${HealthTaskNames.PAIR}\tPárování\n")
        assertEquals("Párování", HealthTaskNames.shown(HealthTaskNames.PAIR))
        // A source that throws is no map, not a crash.
        HealthTaskNames.source = { error("not ready") }
        assertEquals(HealthTaskNames.PAIR, HealthTaskNames.shown(HealthTaskNames.PAIR))
    }

    @Test
    fun `a text quoting a task names it as this phone does, in every language`() {
        val text = Loc("Run 「衛星 生成」 now", "いま「衛星 生成」を", "Spusťte úlohu „衛星 生成“ hned")
        map(null)
        assertTrue(text === text.named(HealthTaskNames.BUILD))
        map("${HealthTaskNames.BUILD}\tSestavit předpověď 100%\n")
        val named = text.named(HealthTaskNames.BUILD)
        assertEquals("Spusťte úlohu „Sestavit předpověď 100%%“ hned", named.cs)
        assertEquals("Run 「Sestavit předpověď 100%%」 now", named.en)
        assertFalse("衛星" in named.ja)
        // The texts of the app that quote a task do so through the map.
        assertTrue("Sestavit předpověď" in GnssSay.markupDoDead.cs)
        assertTrue("Sestavit předpověď" in PanelSay.alertTooOld.en)
        map(null)
        assertEquals("Run 「衛星 生成」 now", GnssSay.markupDoDead.en)
        assertTrue(PanelSay.alertTooOld.en.endsWith("Rebuild with 衛星 生成."))
    }

    @Test
    fun `a step without a watch says so, and names the pairing task as this phone does`() {
        map(null)
        assertEquals("No watch is paired on this phone — run 「時計接続（D3）」 first.", HuaweiSettings.noWatchSaid(BandLanguage.EN))
        assertEquals("V tomto telefonu nejsou spárované žádné hodinky — nejprve spusťte úlohu „時計接続（D3）“.", HuaweiSettings.noWatchSaid(BandLanguage.CS))
        assertTrue("「時計接続（D3）」" in HuaweiSettings.noWatchSaid(BandLanguage.JA))
        map("${HealthTaskNames.PAIR}\tSpárovat hodinky\n${HealthTaskNames.SETTINGS}\tNastavení Zdraví\n")
        assertEquals("V tomto telefonu nejsou spárované žádné hodinky — nejprve spusťte úlohu „Spárovat hodinky“.", HuaweiSettings.noWatchSaid(BandLanguage.CS))
        assertEquals("Adresa hodinek není nastavena — nejprve ji zadejte v úloze „Nastavení Zdraví“.", HuaweiSettings.noAddressSaid(BandLanguage.CS))
    }

    @Test
    fun `an explicit address is used, an unfilled variable is none`() {
        assertEquals("AA:BB:CC:DD:EE:FF", HuaweiSettings.explicitAddress(mapOf("address" to " AA:BB:CC:DD:EE:FF ")))
        assertNull(HuaweiSettings.explicitAddress(mapOf("address" to "%Huawei_Address")))
        assertNull(HuaweiSettings.explicitAddress(mapOf("address" to "  ")))
        assertNull(HuaweiSettings.explicitAddress(emptyMap()))
    }

    @Test
    fun `only a phone that paired the first device is carried over to it`() {
        // A bind, or the device's name, in the original preferences: this phone used the old default.
        assertTrue(HuaweiSettings.usedLegacyDefault("0123456789abcdef", "AABB", null))
        assertTrue(HuaweiSettings.usedLegacyDefault(null, null, "HUAWEI Band 11 Pro-90F"))
        // A fresh phone, or half a bind: no device.
        assertFalse(HuaweiSettings.usedLegacyDefault(null, null, null))
        assertFalse(HuaweiSettings.usedLegacyDefault("0123456789abcdef", "", ""))
    }

    @Test
    fun `the lost-pairing notification is one language and names the pairing task`() {
        val cs = HuaweiBondWatch.lostText(BandLanguage.CS, "20:00", "16:00", "Spárovat hodinky", "bond-lost_x.txt")
        assertTrue(cs.startsWith("V 20:00 bylo zjištěno, že hodinky nejsou spárované (naposledy spárované ve 16:00)."))
        assertTrue("„Spárovat hodinky“" in cs)
        assertTrue("bond-lost_x.txt" in cs)
        assertFalse("The watch" in cs)
        val en = HuaweiBondWatch.lostText(BandLanguage.EN, "20:00", "—", HealthTaskNames.PAIR, null)
        assertTrue("tapping this runs 「${HealthTaskNames.PAIR}」." in en)
        assertTrue(en.endsWith("The evidence could not be saved."))
        val ja = HuaweiBondWatch.lostText(BandLanguage.JA, "20:00", "16:00", HealthTaskNames.PAIR, "f.txt")
        assertTrue(ja.lineSequence().first().startsWith("20:00 に時計の接続が外れているのに気づきました"))
    }
}
