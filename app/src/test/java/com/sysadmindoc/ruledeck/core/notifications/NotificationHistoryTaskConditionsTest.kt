package com.sysadmindoc.ruledeck.core.notifications

import com.sysadmindoc.ruledeck.core.contexts.NotificationContextEvents
import com.sysadmindoc.ruledeck.core.contexts.NotificationFacts
import com.sysadmindoc.ruledeck.core.engine.VariableStore
import com.sysadmindoc.ruledeck.core.references.NameFollowers
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 通知履歴 is recorded by tasks of the workspace (1.4.0). These are the conditions those tasks
 * carry, read by the engine's own evaluator: a list of packages, a list of `package|channel`
 * entries, and the choice of what is left out.
 */
class NotificationHistoryTaskConditionsTest {
    private fun holds(condition: String, vararg vars: Pair<String, String>): Boolean =
        VariableStore().apply { vars.forEach { (name, value) -> set(name, value) } }.evaluateCondition(condition)

    private val hiddenApp = ",%Rireki_HiddenApps, ~ *,%NOTIF_PACKAGE,*"
    private val hiddenChannel = "¦%Rireki_HiddenChannels¦ ~ *¦%NOTIF_PACKAGE|%NOTIF_CHANNEL¦*"
    private val permanent = "%Rireki_SkipPermanent == on && (%NOTIF_ONGOING == true || %NOTIF_SERVICE == true)"

    @Test
    fun aHiddenAppIsFoundInTheListAndOnlyAsAWholeName() {
        assertTrue(holds(hiddenApp, "Rireki_HiddenApps" to "com.a,com.b.c", "NOTIF_PACKAGE" to "com.b.c"))
        assertFalse(holds(hiddenApp, "Rireki_HiddenApps" to "com.a,com.b.c", "NOTIF_PACKAGE" to "com.b"))
        assertFalse(holds(hiddenApp, "Rireki_HiddenApps" to "", "NOTIF_PACKAGE" to "com.b"))
        assertFalse(holds(hiddenApp, "NOTIF_PACKAGE" to "com.b"))
    }

    @Test
    fun aHiddenChannelIsFoundByPackageAndChannelTogether() {
        val list = "com.a|news¦com.b|chat messages"
        assertTrue(holds(hiddenChannel, "Rireki_HiddenChannels" to list, "NOTIF_PACKAGE" to "com.b", "NOTIF_CHANNEL" to "chat messages"))
        assertFalse(holds(hiddenChannel, "Rireki_HiddenChannels" to list, "NOTIF_PACKAGE" to "com.b", "NOTIF_CHANNEL" to "news"))
        assertFalse(holds(hiddenChannel, "Rireki_HiddenChannels" to "", "NOTIF_PACKAGE" to "com.b", "NOTIF_CHANNEL" to "news"))
    }

    @Test
    fun permanentNotificationsAreLeftOutOnlyWhileTheSettingIsOn() {
        assertTrue(holds(permanent, "Rireki_SkipPermanent" to "on", "NOTIF_ONGOING" to "true", "NOTIF_SERVICE" to "false"))
        assertTrue(holds(permanent, "Rireki_SkipPermanent" to "on", "NOTIF_ONGOING" to "false", "NOTIF_SERVICE" to "true"))
        assertFalse(holds(permanent, "Rireki_SkipPermanent" to "off", "NOTIF_ONGOING" to "true", "NOTIF_SERVICE" to "true"))
        assertFalse(holds(permanent, "Rireki_SkipPermanent" to "on", "NOTIF_ONGOING" to "false", "NOTIF_SERVICE" to "false"))
    }

    @Test
    fun anEmptyRowNumberMeansNoRow() {
        assertFalse(holds("x%row != x", "row" to ""))
        assertFalse(holds("x%row != x"))
        assertTrue(holds("x%row != x", "row" to "17"))
    }

    @Test
    fun notYetInTheListIsWhatLetsTheHideTaskAdd() {
        val absent = ",%Rireki_HiddenApps, !~ *,%hide_package,*"
        assertTrue(holds(absent, "Rireki_HiddenApps" to "com.a", "hide_package" to "com.b"))
        assertFalse(holds(absent, "Rireki_HiddenApps" to "com.a,com.b", "hide_package" to "com.b"))
        assertTrue(holds(absent, "Rireki_HiddenApps" to "", "hide_package" to "com.b"))
    }

    @Test
    fun theArrivalHandsTheTaskWhatOnlyTheListenerKnows() {
        val event = NotificationContextEvents.buildEvent(
            "com.b", "t", "b", key = "k",
            facts = NotificationFacts(alerted = true, update = true, summary = false, service = true, postedAt = 42L, appLabel = "B"),
        )
        assertEquals("true", event.vars["NOTIF_ALERTED"])
        assertEquals("true", event.vars["NOTIF_UPDATE"])
        assertEquals("false", event.vars["NOTIF_SUMMARY"])
        assertEquals("true", event.vars["NOTIF_SERVICE"])
        assertEquals("42", event.vars["NOTIF_TIME"])
        assertEquals("B", event.vars["NOTIF_APP"])
    }

    @Test
    fun aRemovalIsAnEventOfItsOwn() {
        val event = NotificationContextEvents.buildRemovedEvent("com.b", "chat", "k", NotificationContextEvents.REASON_OPENED, 1)
        assertEquals("notification_removed", event.metadata["event"])
        assertEquals("com.b", event.metadata["package"])
        assertEquals("opened", event.vars["NOTIF_REASON"])
        assertEquals("k", event.vars["NOTIF_KEY"])
    }

    @Test
    fun aGuideIsNamedWithOrWithoutItsProjectsBaseNumber() {
        assertTrue(NameFollowers.isGuideName("健康 -- [000]"))
        assertTrue(NameFollowers.isGuideName("通知履歴 -- [06][447][000]"))
        assertFalse(NameFollowers.isGuideName("通知履歴の設定 -- [06][447][01]"))
        assertFalse(NameFollowers.isGuideName("携帯 接続 [71][000]"))
        assertTrue(NameFollowers.isGuideOf("通知履歴 -- [06][447][000]", "通知履歴"))
        assertFalse(NameFollowers.isGuideOf("通知履歴 -- [06][447][000]", "通知"))
        assertEquals("履歴 -- [06][447][000]", NameFollowers.guideRenamed("通知履歴 -- [06][447][000]", "履歴"))
        assertEquals("Zdraví -- [000]", NameFollowers.guideRenamed("健康 -- [000]", "Zdraví"))
    }

    // --- what sounded is always recorded (2026-12-31) ---

    private val quietPermanent = "$permanent && %NOTIF_ALERTED != true"
    private val quietOwn = "%NOTIF_PACKAGE == shiroikuma.jiyusagyoban && %NOTIF_ALERTED != true"

    @Test
    fun aPermanentNotificationThatSoundedIsNotLeftOut() {
        val base = arrayOf("Rireki_SkipPermanent" to "on", "NOTIF_ONGOING" to "true", "NOTIF_SERVICE" to "false")
        assertTrue(holds(quietPermanent, *base, "NOTIF_ALERTED" to "false"))
        assertFalse(holds(quietPermanent, *base, "NOTIF_ALERTED" to "true"))
        // Not permanent at all: the bracketed "or" must not let the last term decide alone.
        assertFalse(holds(quietPermanent, "Rireki_SkipPermanent" to "on", "NOTIF_ONGOING" to "false", "NOTIF_SERVICE" to "false", "NOTIF_ALERTED" to "false"))
    }

    @Test
    fun thisAppsOwnNotificationIsLeftOutOnlyWhileSilent() {
        assertTrue(holds(quietOwn, "NOTIF_PACKAGE" to "shiroikuma.jiyusagyoban", "NOTIF_ALERTED" to "false"))
        assertFalse(holds(quietOwn, "NOTIF_PACKAGE" to "shiroikuma.jiyusagyoban", "NOTIF_ALERTED" to "true"))
        assertFalse(holds(quietOwn, "NOTIF_PACKAGE" to "shiroikuma.jami", "NOTIF_ALERTED" to "false"))
    }

    @Test
    fun aSoundGetsARowOnlyWhenNoNotificationExplainsIt() {
        val write = "%skip == 0 && x%row == x"
        assertTrue(holds(write, "skip" to "0", "row" to ""))
        assertTrue(holds(write, "skip" to "0"))
        assertFalse(holds(write, "skip" to "0", "row" to "17"))
        assertFalse(holds(write, "skip" to "1", "row" to ""))
        val unknown = "%skip == 0 && %SOUND_KNOWN != true"
        assertTrue(holds(unknown, "skip" to "0", "SOUND_KNOWN" to "false"))
        assertFalse(holds(unknown, "skip" to "0", "SOUND_KNOWN" to "true"))
        val hidden = ",%Rireki_HiddenApps, ~ *,%SOUND_PACKAGE,*"
        assertTrue(holds(hidden, "Rireki_HiddenApps" to "com.a,com.b", "SOUND_PACKAGE" to "com.b"))
        assertFalse(holds(hidden, "Rireki_HiddenApps" to "", "SOUND_PACKAGE" to "com.b"))
    }

    @Test
    fun theSatelliteBuildSoundsAtTheThirdFailureInARowOnly() {
        fun which(fails: String, steps: String = "download:fail"): List<String> = listOf("< 3", "== 3", "> 3").filter {
            holds("%HUAWEI_PgnssSteps ~ *fail* && %Huawei_PgnssFails $it", "HUAWEI_PgnssSteps" to steps, "Huawei_PgnssFails" to fails)
        }
        assertEquals(listOf("< 3"), which("1"))
        assertEquals(listOf("< 3"), which("2"))
        assertEquals(listOf("== 3"), which("3"))
        assertEquals(listOf("> 3"), which("4"))
        assertEquals(listOf("> 3"), which("12"))
        assertEquals(emptyList<String>(), which("3", steps = "download:ok"))
    }
}
