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
import com.sysadmindoc.ruledeck.core.contexts.NotificationFacts
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Writes 通知履歴. Since 1.4.0 the recording is done by tasks of the workspace project 通知履歴:
 * the listener raises the events `notification` and `notification_removed`, a profile on each
 * runs a task, and the task calls the actions `notify.history.find`, `.record`, `.update` and
 * `.mark`, which end here. Every write runs on [NotificationHistory.writer], one at a time.
 */
object NotificationHistoryRecorder {
    private const val MAX_TEXT = 500
    private const val KEPT_INTENTS = 400
    private const val PRUNE_EVERY_MS = 6 * 60 * 60 * 1000L

    /** What a tap on each notification does, kept while this process lives — also after it left the panel. */
    private val intents = object : LinkedHashMap<String, PendingIntent>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, PendingIntent>?): Boolean = size > KEPT_INTENTS
    }

    @Volatile
    private var prunedAt = 0L

    /**
     * Removals marked for a key that had no row in the panel: the arrival is recorded by one task
     * and the removal by another, and a notification that goes at once can have its removal
     * marked first. [record] applies the state when the row is written.
     */
    private val pendingClose = object : LinkedHashMap<String, Pair<String, Long>>(32, 0.75f, false) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Pair<String, Long>>?): Boolean = size > 100
    }

    fun intentFor(key: String): PendingIntent? = synchronized(intents) { intents[key] }

    /**
     * Keep what a tap on [sbn] does, so that the history window can do the same after the
     * notification has left the panel. Called by the listener for every arrival, whether or not a
     * task records it.
     */
    fun remember(sbn: StatusBarNotification) {
        val intent = sbn.notification.contentIntent ?: return
        synchronized(intents) { intents[sbn.key.orEmpty()] = intent }
    }

    /**
     * What only the listener knows about [sbn] at the moment it arrives; the task that records it
     * is handed these as `%NOTIF_ALERTED`, `%NOTIF_UPDATE` and the rest. [wasInPanel]: a
     * notification of the same key was in the panel before this one.
     */
    fun facts(service: NotificationListenerService, sbn: StatusBarNotification, wasInPanel: Boolean): NotificationFacts {
        val app = service.applicationContext
        val n = sbn.notification
        val ranking = NotificationListenerService.Ranking()
        val ranked = runCatching { service.currentRanking.getRanking(sbn.key.orEmpty(), ranking) }.getOrDefault(false)
        val channel = if (ranked) runCatching { ranking.channel }.getOrNull() else null
        val mutedByGroup = n.group != null && n.groupAlertBehavior == Notification.GROUP_ALERT_SUMMARY
        val ringer = (app.getSystemService(Context.AUDIO_SERVICE) as? AudioManager)?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        val alerted = NotificationAlert.alerted(
            AlertFacts(
                importance = if (ranked) ranking.importance else NotificationAlert.IMPORTANCE_DEFAULT,
                channelSound = channel?.sound != null,
                channelVibrates = channel?.shouldVibrate() == true,
                passesDoNotDisturb = !ranked || ranking.matchesInterruptionFilter(),
                isUpdate = wasInPanel,
                onlyAlertOnce = n.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0,
                mutedByGroup = mutedByGroup,
                ringerMode = ringer,
            ),
        )
        return NotificationFacts(
            alerted = alerted,
            update = wasInPanel,
            summary = n.flags and Notification.FLAG_GROUP_SUMMARY != 0,
            service = n.flags and Notification.FLAG_FOREGROUND_SERVICE != 0,
            postedAt = sbn.postTime.takeIf { it > 0 } ?: System.currentTimeMillis(),
            appLabel = appLabel(app, sbn.packageName),
        )
    }

    fun appLabel(context: Context, pkg: String): String = runCatching {
        context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0)).toString()
    }.getOrDefault(pkg)

    /** The newest row of [key] that is still in the panel, or null — the action `notify.history.find`. */
    suspend fun find(key: String): NotificationHistoryEntity? = withContext(NotificationHistory.writer) {
        NotificationHistory.dao()?.inPanel(key)
    }

    /**
     * The newest notification that sounded within [withinMs] before [atMs] (and up to a second
     * after it: the system starts the sound a moment after the arrival) — of [pkg], or of any app
     * when [pkg] is empty. The action `notify.history.find` with `time`: a sound heard then
     * belongs to that row.
     */
    suspend fun soundedNear(pkg: String, atMs: Long, withinMs: Long): NotificationHistoryEntity? = withContext(NotificationHistory.writer) {
        NotificationHistory.dao()?.soundedBetween(pkg, atMs - withinMs.coerceAtLeast(0), atMs + 1_000)
    }

    /**
     * Write a new row — the action `notify.history.record`. A row of the same key that still says
     * "in the panel" is closed first: its notification was replaced by this one. A protected
     * notification is kept without its title and text. A row that comes as
     * [NotificationHistoryEntity.STATE_SOUND] is a sound without a notification: nothing of it is
     * in the panel, so it is closed from the start. Returns the row's id, or null when the
     * database is not open.
     */
    suspend fun record(context: Context, row: NotificationHistoryEntity): Long? = withContext(NotificationHistory.writer) {
        val dao = NotificationHistory.dao() ?: return@withContext null
        val kept = row.copy(
            appLabel = row.appLabel.ifEmpty { appLabel(context, row.pkg) },
            title = if (row.protectedContent) "" else clean(row.title),
            text = if (row.protectedContent) "" else clean(row.text),
            postedAt = row.postedAt.takeIf { it > 0 } ?: System.currentTimeMillis(),
            state = NotificationHistoryEntity.STATE_PANEL,
            closedAt = 0L,
        ).let { made ->
            if (row.state == NotificationHistoryEntity.STATE_SOUND) {
                // The facts of a sound are kept as they came: they are not a text to tidy up.
                made.copy(state = NotificationHistoryEntity.STATE_SOUND, closedAt = made.postedAt, title = "", text = row.text.take(MAX_TEXT))
            } else {
                made
            }
        }
        dao.inPanel(kept.notifKey)?.let { dao.closeRow(it.id, NotificationHistoryEntity.STATE_DISMISSED, kept.postedAt) }
        val id = dao.insert(kept)
        // Its removal was marked before this row existed — the two tasks run side by side.
        val early = synchronized(pendingClose) { pendingClose.remove(kept.notifKey) }
        if (early != null && early.second >= kept.postedAt) dao.closeRow(id, early.first, early.second)
        pruneIfDue(context)
        NotificationHistory.refresh(context)
        id
    }

    /** Bring the row [id] up to date with a quiet re-post — the action `notify.history.update`. */
    suspend fun update(context: Context, id: Long, title: String, text: String): Boolean = withContext(NotificationHistory.writer) {
        val dao = NotificationHistory.dao() ?: return@withContext false
        dao.updateContent(id, clean(title), clean(text))
        NotificationHistory.refresh(context)
        true
    }

    /** The notification of [key] left the panel as [state] — the action `notify.history.mark`. */
    suspend fun mark(context: Context, key: String, state: String): Boolean = withContext(NotificationHistory.writer) {
        val dao = NotificationHistory.dao() ?: return@withContext false
        val now = System.currentTimeMillis()
        if (dao.inPanel(key) == null) {
            // No row yet: the arrival's task has not written it. Kept for [record] to apply.
            synchronized(pendingClose) { pendingClose[key] = state to now }
        } else {
            dao.close(key, state, now)
        }
        NotificationHistory.refresh(context)
        true
    }

    /** Delete rows — the action `notify.history.clear`: all of them, an app's, or one channel's. */
    suspend fun clear(context: Context, pkg: String, channel: String): Boolean = withContext(NotificationHistory.writer) {
        val dao = NotificationHistory.dao() ?: return@withContext false
        when {
            pkg.isEmpty() -> dao.deleteAll()
            channel.isEmpty() -> dao.deleteApp(pkg)
            else -> dao.deleteChannel(pkg, channel)
        }
        NotificationHistory.refresh(context)
        true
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

    fun clean(value: CharSequence?): String =
        value?.toString()?.replace(Regex("\\s+"), " ")?.trim()?.take(MAX_TEXT).orEmpty()
}
