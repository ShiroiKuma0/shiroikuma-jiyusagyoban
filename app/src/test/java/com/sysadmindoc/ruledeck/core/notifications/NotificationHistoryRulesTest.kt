package com.sysadmindoc.ruledeck.core.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationHistoryRulesTest {
    @Test
    fun theCountIsWrittenInKanji() {
        assertEquals("", KanjiNumber.format(0))
        assertEquals("", KanjiNumber.format(-3))
        assertEquals("一", KanjiNumber.format(1))
        assertEquals("九", KanjiNumber.format(9))
        assertEquals("十", KanjiNumber.format(10))
        assertEquals("十二", KanjiNumber.format(12))
        assertEquals("二十", KanjiNumber.format(20))
        assertEquals("二十三", KanjiNumber.format(23))
        assertEquals("九十九", KanjiNumber.format(99))
        assertEquals("百", KanjiNumber.format(100))
        assertEquals("百", KanjiNumber.format(4711))
    }

    private val loud = AlertFacts(
        importance = 4, channelSound = true, channelVibrates = false, passesDoNotDisturb = true,
        isUpdate = false, onlyAlertOnce = false, mutedByGroup = false, ringerMode = 2,
    )

    @Test
    fun anOrdinaryArrivalSounds() {
        assertTrue(NotificationAlert.alerted(loud))
        assertTrue(NotificationAlert.alerted(loud.copy(importance = 3)))
    }

    @Test
    fun whatTheSystemKeepsQuietDidNotSound() {
        assertFalse("low importance", NotificationAlert.alerted(loud.copy(importance = 2)))
        assertFalse("do not disturb", NotificationAlert.alerted(loud.copy(passesDoNotDisturb = false)))
        assertFalse("the group's summary alerts instead", NotificationAlert.alerted(loud.copy(mutedByGroup = true)))
        assertFalse("an update that alerts only once", NotificationAlert.alerted(loud.copy(isUpdate = true, onlyAlertOnce = true)))
        assertFalse("a channel with neither sound nor vibration", NotificationAlert.alerted(loud.copy(channelSound = false)))
    }

    @Test
    fun anUpdateWithoutOnlyAlertOnceSoundsAgain() {
        assertTrue(NotificationAlert.alerted(loud.copy(isUpdate = true)))
        assertTrue(NotificationAlert.alerted(loud.copy(onlyAlertOnce = true)))
    }

    @Test
    fun theRingerModeDecides() {
        assertFalse(NotificationAlert.alerted(loud.copy(ringerMode = 0, channelVibrates = true)))
        assertFalse("on vibrate, a channel that only sounds is quiet", NotificationAlert.alerted(loud.copy(ringerMode = 1)))
        assertTrue(NotificationAlert.alerted(loud.copy(ringerMode = 1, channelVibrates = true)))
        assertTrue(NotificationAlert.alerted(loud.copy(channelSound = false, channelVibrates = true)))
    }

    @Test
    fun aQuietRepostIsTheSameNotificationAndALoudOneIsNew() {
        assertTrue(NotificationAlert.isNewArrival(alreadyInPanel = false, sounded = false))
        assertTrue(NotificationAlert.isNewArrival(alreadyInPanel = false, sounded = true))
        assertFalse(NotificationAlert.isNewArrival(alreadyInPanel = true, sounded = false))
        assertTrue(NotificationAlert.isNewArrival(alreadyInPanel = true, sounded = true))
    }

    @Test
    fun entriesOlderThanTheDaysKeptAreRemoved() {
        val day = 24L * 60 * 60 * 1000
        val now = 1_800_000_000_000L
        assertEquals(now - 30 * day, NotificationAlert.pruneBefore(now, 30))
        assertEquals(now - day, NotificationAlert.pruneBefore(now, 1))
        assertEquals("a year does not overflow", now - 3650 * day, NotificationAlert.pruneBefore(now, 3650))
        assertEquals("never less than one day", now - day, NotificationAlert.pruneBefore(now, 0))
        assertEquals(now - day, NotificationAlert.pruneBefore(now, -5))
    }
}
