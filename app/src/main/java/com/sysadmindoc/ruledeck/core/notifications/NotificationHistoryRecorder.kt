package com.sysadmindoc.ruledeck.core.notifications

import android.app.ActivityOptions
import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryEntity
import kotlinx.coroutines.launch

/**
 * Writes 通知履歴: every notification that arrives becomes a row, and a row learns what became of
 * its notification. Called by the notification listener; all of it runs on [NotificationHistory.scope].
 */
object NotificationHistoryRecorder {
    private const val MAX_TEXT = 500
    private const val KEPT_INTENTS = 400
    private const val PRUNE_EVERY_MS = 6 * 60 * 60 * 1000L
    private const val REASON_CLICK = 1

    /** What a tap on each notification does, kept while this process lives — also after it left the panel. */
    private val intents = object : LinkedHashMap<String, PendingIntent>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, PendingIntent>?): Boolean = size > KEPT_INTENTS
    }

    @Volatile
    private var prunedAt = 0L

    fun intentFor(key: String): PendingIntent? = synchronized(intents) { intents[key] }

    /** Whether [sbn] is something the history keeps at all. */
    fun wanted(context: Context, sbn: StatusBarNotification): Boolean {
        if (sbn.packageName == context.packageName) return false
        if (sbn.isOngoing) return false
        val flags = sbn.notification.flags
        if (flags and Notification.FLAG_FOREGROUND_SERVICE != 0) return false
        if (flags and Notification.FLAG_GROUP_SUMMARY != 0) return false
        return !NotificationHistory.isHidden(context, sbn.packageName, sbn.notification.channelId.orEmpty())
    }

    fun posted(service: NotificationListenerService, sbn: StatusBarNotification) {
        val app = service.applicationContext
        if (!NotificationHistory.recording(app) || !wanted(app, sbn)) return
        val n = sbn.notification
        val key = sbn.key.orEmpty()
        n.contentIntent?.let { synchronized(intents) { intents[key] = it } }
        val extras = n.extras
        val isProtected = extras.getBoolean("${sbn.packageName}.protected", false)
        val title = if (isProtected) "" else clean(extras.getCharSequence(Notification.EXTRA_TITLE))
        val text = if (isProtected) "" else clean(
            extras.getCharSequence(Notification.EXTRA_TEXT) ?: extras.getCharSequence(Notification.EXTRA_BIG_TEXT),
        )
        val ranking = NotificationListenerService.Ranking()
        val ranked = runCatching { service.currentRanking.getRanking(key, ranking) }.getOrDefault(false)
        val channel = if (ranked) runCatching { ranking.channel }.getOrNull() else null
        val grouped = n.group != null
        val mutedByGroup = grouped && n.groupAlertBehavior == Notification.GROUP_ALERT_SUMMARY
        val ringer = (app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        val label = runCatching {
            app.packageManager.getApplicationLabel(app.packageManager.getApplicationInfo(sbn.packageName, 0)).toString()
        }.getOrDefault(sbn.packageName)
        val postedAt = sbn.postTime.takeIf { it > 0 } ?: System.currentTimeMillis()

        NotificationHistory.scope.launch {
            val dao = NotificationHistory.dao() ?: return@launch
            val before = dao.inPanel(key)
            val sounded = NotificationAlert.alerted(
                AlertFacts(
                    importance = if (ranked) ranking.importance else NotificationAlert.IMPORTANCE_DEFAULT,
                    channelSound = channel?.sound != null,
                    channelVibrates = channel?.shouldVibrate() == true,
                    passesDoNotDisturb = !ranked || ranking.matchesInterruptionFilter(),
                    isUpdate = before != null,
                    onlyAlertOnce = n.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0,
                    mutedByGroup = mutedByGroup,
                    ringerMode = ringer,
                ),
            )
            if (before != null && !NotificationAlert.isNewArrival(alreadyInPanel = true, sounded = sounded)) {
                // The same notification again, quietly — a progress step, a counter, an edit.
                if (before.title != title || before.text != text) dao.updateContent(before.id, title, text)
            } else {
                if (before != null) dao.closeRow(before.id, NotificationHistoryEntity.STATE_DISMISSED, postedAt)
                dao.insert(
                    NotificationHistoryEntity(
                        notifKey = key,
                        pkg = sbn.packageName,
                        appLabel = label,
                        channelId = n.channelId.orEmpty(),
                        title = title,
                        text = text,
                        postedAt = postedAt,
                        sounded = sounded,
                        protectedContent = isProtected,
                        state = NotificationHistoryEntity.STATE_PANEL,
                        closedAt = 0L,
                    ),
                )
            }
            pruneIfDue(app)
            NotificationHistory.refresh(app)
        }
    }

    fun removed(context: Context, sbn: StatusBarNotification, reason: Int) {
        if (sbn.packageName == context.packageName) return
        val app = context.applicationContext
        val key = sbn.key.orEmpty()
        val state = if (reason == REASON_CLICK) NotificationHistoryEntity.STATE_OPENED else NotificationHistoryEntity.STATE_DISMISSED
        NotificationHistory.scope.launch {
            val dao = NotificationHistory.dao() ?: return@launch
            dao.close(key, state, System.currentTimeMillis())
            NotificationHistory.refresh(app)
        }
    }

    /** After the listener connects: rows that still say "in the panel" but whose notification is gone. */
    fun reconcile(service: NotificationListenerService) {
        val app = service.applicationContext
        val live = runCatching { service.activeNotifications.map { it.key }.toSet() }.getOrNull() ?: return
        NotificationHistory.scope.launch {
            val dao = NotificationHistory.dao() ?: return@launch
            val now = System.currentTimeMillis()
            dao.panelKeys().filter { it !in live }.forEach { dao.close(it, NotificationHistoryEntity.STATE_DISMISSED, now) }
            pruneIfDue(app)
            NotificationHistory.refresh(app)
        }
    }

    /**
     * Do what a tap on the notification of [row] does. Returns false when its tap action is no
     * longer known — the caller then opens the app itself.
     */
    fun open(context: Context, row: NotificationHistoryEntity): Boolean {
        // Kept from its arrival in this process; else read from the notification while it is still there.
        val intent = intentFor(row.notifKey)
            ?: runCatching {
                com.opentasker.core.contexts.NotificationTriggerService.instance?.activeNotifications
                    ?.firstOrNull { it.key == row.notifKey }?.notification?.contentIntent
            }.getOrNull()
            ?: return false
        val options = if (Build.VERSION.SDK_INT >= 34) {
            ActivityOptions.makeBasic().setPendingIntentBackgroundActivityStartMode(
                ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED,
            ).toBundle()
        } else {
            null
        }
        val sent = runCatching { intent.send(context, 0, null, null, null, null, options) }.isSuccess
        if (sent) {
            NotificationHistory.scope.launch {
                NotificationHistory.dao()?.closeRow(row.id, NotificationHistoryEntity.STATE_OPENED, System.currentTimeMillis())
            }
        }
        return sent
    }

    private suspend fun pruneIfDue(context: Context) {
        val now = System.currentTimeMillis()
        if (now - prunedAt < PRUNE_EVERY_MS) return
        prunedAt = now
        runCatching { NotificationHistory.dao()?.prune(NotificationAlert.pruneBefore(now, NotificationHistory.retentionDays(context))) }
    }

    private fun clean(value: CharSequence?): String =
        value?.toString()?.replace(Regex("\\s+"), " ")?.trim()?.take(MAX_TEXT).orEmpty()
}
