package com.sysadmindoc.ruledeck.core.contexts

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

object NotificationContextEvents {
    private const val MAX_TEXT_CHARS = 240

    /** What a task is handed of a title or a text: longer than what a profile matches against. */
    private const val MAX_TASK_TEXT_CHARS = 500
    const val EVENT_REMOVED = "notification_removed"
    const val REASON_OPENED = "opened"
    const val REASON_DISMISSED = "dismissed"

    /** A sound that calls for attention was played — see [publishSound]. */
    const val EVENT_SOUND = "sound"
    private val notifications = MutableSharedFlow<ContextEvent>(
        extraBufferCapacity = 64,
    )

    val events: SharedFlow<ContextEvent> = notifications.asSharedFlow()

    fun publish(
        packageName: String,
        title: CharSequence?,
        body: CharSequence?,
        ongoing: Boolean = false,
        isProtected: Boolean = false,
        channel: String = "",
        key: String = "",
        facts: NotificationFacts = NotificationFacts(),
    ): Boolean {
        // The notification's fields are threaded PER-INVOCATION to the enter task via ContextEvent.vars
        // (see buildEvent) — NOT persisted as super-globals. The only reader is the notification enter task
        // (通知明滅点灯), which receives these locals; persisting them just cluttered the global namespace.
        val pkg = packageName.trim()
        return notifications.tryEmit(buildEvent(pkg, title, body, ongoing, isProtected, channel, key, facts))
    }

    fun buildEvent(
        packageName: String,
        title: CharSequence?,
        body: CharSequence?,
        ongoing: Boolean = false,
        isProtected: Boolean = false,
        channel: String = "",
        key: String = "",
        facts: NotificationFacts = NotificationFacts(),
    ): ContextEvent = ContextEvent(
        type = "event",
        matched = true,
        metadata = mapOf(
            "event" to "notification",
            "package" to packageName.trim(),
            "title" to sanitizeText(title),
            "body" to sanitizeText(body),
            "ongoing" to ongoing.toString(),
            // For the profile's own filter `summary`; the task still gets %NOTIF_SUMMARY.
            "summary" to facts.summary.toString(),
            // For the profile's filter `alerted`: a profile that takes only what was allowed to sound.
            "alerted" to facts.alerted.toString(),
            "protected" to isProtected.toString(),
            "channel" to channel.trim(),
        ),
        // Per-invocation snapshot under the SAME names as the published super-globals, so a queued
        // task (e.g. 通知明滅 in QUEUED mode) reads THIS notification's values, not a later one's.
        vars = mapOf(
            "NOTIF_PACKAGE" to packageName.trim(),
            "NOTIF_TITLE" to sanitizeText(title, MAX_TASK_TEXT_CHARS),
            "NOTIF_BODY" to sanitizeText(body, MAX_TASK_TEXT_CHARS),
            "NOTIF_ONGOING" to ongoing.toString(),
            "NOTIF_PROTECTED" to isProtected.toString(),
            // The posting app's notification-channel id — the locale-proof way to tell housekeeping
            // channels (e.g. Jami's shiroikuma_watchdog) from real message/call channels.
            "NOTIF_CHANNEL" to channel.trim(),
            // The notification's own key, so a task can dismiss exactly this one (notify.dismiss key=)
            // and leave the app's other notifications alone — 通知明滅 clears a 携帯 bridge chat's Jami
            // notification this way while other Jami chats stay in the shade.
            "NOTIF_KEY" to key,
            // 通知履歴 (the notification history) is written by a task, so the task is handed what
            // only the listener knows at the moment of arrival (白い熊, 2026-12-22).
            // Whether it was allowed to sound or vibrate — the system's rules, see NotificationAlert.
            "NOTIF_ALERTED" to facts.alerted.toString(),
            // A re-post: a notification of this key was already in the panel.
            "NOTIF_UPDATE" to facts.update.toString(),
            // The summary of a group, not a notification of its own.
            "NOTIF_SUMMARY" to facts.summary.toString(),
            // The notification of a foreground service.
            "NOTIF_SERVICE" to facts.service.toString(),
            // When it arrived, UTC milliseconds.
            "NOTIF_TIME" to facts.postedAt.toString(),
            // The posting app's name.
            "NOTIF_APP" to facts.appLabel,
        ),
    )

    /**
     * A notification left the panel: the event `notification_removed`. [reason] is
     * [REASON_OPENED] when it went by a tap on it and [REASON_DISMISSED] otherwise — swiped away,
     * cleared, or withdrawn by its app; [reasonCode] is the system's own number for it.
     */
    fun publishRemoved(packageName: String, channel: String, key: String, reason: String, reasonCode: Int): Boolean =
        notifications.tryEmit(buildRemovedEvent(packageName, channel, key, reason, reasonCode))

    fun buildRemovedEvent(packageName: String, channel: String, key: String, reason: String, reasonCode: Int): ContextEvent =
        ContextEvent(
            type = "event",
            matched = true,
            metadata = mapOf(
                "event" to EVENT_REMOVED,
                "package" to packageName.trim(),
                "channel" to channel.trim(),
                "reason" to reason,
            ),
            vars = mapOf(
                "NOTIF_PACKAGE" to packageName.trim(),
                "NOTIF_CHANNEL" to channel.trim(),
                "NOTIF_KEY" to key,
                "NOTIF_REASON" to reason,
                "NOTIF_REASON_CODE" to reasonCode.toString(),
            ),
        )

    /**
     * A sound that calls for attention was played — a notification sound, a ringtone or an alarm:
     * the event `sound`. Raised by `SoundWatch` a moment after the sound, when the phone's audio
     * service has said who played it. [vars] are the task's locals, `%SOUND_…`.
     */
    fun publishSound(packageName: String, kind: String, vars: Map<String, String>): Boolean =
        notifications.tryEmit(
            ContextEvent(
                type = "event",
                matched = true,
                metadata = mapOf("event" to EVENT_SOUND, "package" to packageName.trim(), "kind" to kind),
                vars = vars,
            ),
        )

    fun sanitizeText(value: CharSequence?, max: Int = MAX_TEXT_CHARS): String =
        value
            ?.toString()
            ?.replace(Regex("\\s+"), " ")
            ?.trim()
            ?.take(max)
            .orEmpty()
}

/** What the listener alone knows about an arriving notification, handed to the task it starts. */
data class NotificationFacts(
    val alerted: Boolean = false,
    val update: Boolean = false,
    val summary: Boolean = false,
    val service: Boolean = false,
    val postedAt: Long = 0L,
    val appLabel: String = "",
)
