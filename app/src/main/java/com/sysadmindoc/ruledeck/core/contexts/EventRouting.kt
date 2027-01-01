package com.sysadmindoc.ruledeck.core.contexts

import com.opentasker.core.contexts.SmsContextEvents

/**
 * Which one source can produce the event a condition waits for.
 *
 * Every event condition used to listen to all twenty-four sources and drop what it had not asked
 * for: sixty conditions on 白い熊's phone made 1 368 listeners, and a single broadcast or key press
 * was handed to all sixty. A condition that names an event listed here now listens to that
 * source alone. One that names no event, or an event not listed, listens to everything as before
 * — so a name this table does not know costs what it always did and loses nothing.
 */
internal enum class EventRoute {
    TICK, NOTIFICATION, BROADCAST, HARDWARE_KEY, APP_FOREGROUND, FILE, BOOT, FOLD, SHARE, ORIENTATION,
    SHAKE, NFC, USB, SMS;

    companion object {
        fun of(requestedEvent: String?): EventRoute? = when (requestedEvent?.trim()?.lowercase()) {
            "minute", "clock", "clock_tick", "tick", "sun_tick", "sec_tick", "sunrise", "sunset", "calendar" -> TICK
            "notification", NotificationContextEvents.EVENT_REMOVED, NotificationContextEvents.EVENT_SOUND -> NOTIFICATION
            "broadcast" -> BROADCAST
            HardwareKeyContextEvents.EVENT -> HARDWARE_KEY
            "app_foreground" -> APP_FOREGROUND
            FileContextEvents.EVENT_FILE -> FILE
            BootContextEvents.EVENT_BOOT_COMPLETED -> BOOT
            "fold" -> FOLD
            ShareContextEvents.EVENT_SHARE -> SHARE
            "orientation" -> ORIENTATION
            "shake" -> SHAKE
            "nfc" -> NFC
            "usb" -> USB
            SmsContextEvents.EVENT_SMS_RECEIVED -> SMS
            else -> null
        }
    }
}
