package com.sysadmindoc.ruledeck.core.notifications

import android.content.Context
import android.content.SharedPreferences
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 通知履歴 — the notification history: its settings, and the number of notifications that arrived
 * since 白い熊 last opened the history window.
 *
 * Three things show that number and follow it: the monitor notification ([NotificationMonitor]),
 * the history window, and the launcher icon 雷起動盤 reads through [NotificationCountProvider].
 */
object NotificationHistory {
    const val PREFS = "notification_history"
    private const val K_RECORDING = "recording"
    private const val K_MONITOR = "monitor"
    private const val K_DAYS = "retention_days"
    private const val K_SEEN = "last_seen_at"
    private const val K_HIDDEN_APPS = "hidden_apps"
    private const val K_HIDDEN_CHANNELS = "hidden_channels"
    private const val K_ICON_FONT = "icon_font"
    const val DEFAULT_DAYS = 30

    /** One writer at a time, in arrival order: a removal must not overtake its own arrival. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))

    private val _newCount = MutableStateFlow(0)

    /** Notifications that arrived after the history window was last opened. */
    val newCount: StateFlow<Int> = _newCount.asStateFlow()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun dao(): NotificationHistoryDao? = RuleDeckApp_NoHilt.readyDb?.notificationHistoryDao()

    fun recording(context: Context): Boolean = prefs(context).getBoolean(K_RECORDING, true)
    fun setRecording(context: Context, on: Boolean) = prefs(context).edit().putBoolean(K_RECORDING, on).apply()

    fun monitor(context: Context): Boolean = prefs(context).getBoolean(K_MONITOR, true)
    fun setMonitor(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(K_MONITOR, on).apply()
        refresh(context)
    }

    fun retentionDays(context: Context): Int = prefs(context).getInt(K_DAYS, DEFAULT_DAYS).coerceIn(1, 3650)
    fun setRetentionDays(context: Context, days: Int) =
        prefs(context).edit().putInt(K_DAYS, days.coerceIn(1, 3650)).apply()

    fun lastSeenAt(context: Context): Long = prefs(context).getLong(K_SEEN, 0L)

    /** The file name of the imported font the icon's number is drawn in; empty picks one by itself. */
    fun iconFont(context: Context): String = prefs(context).getString(K_ICON_FONT, "").orEmpty()
    fun setIconFont(context: Context, fileName: String) {
        prefs(context).edit().putString(K_ICON_FONT, fileName).apply()
        NotificationCountProvider.notifyChanged(context)
    }

    fun hiddenApps(context: Context): Set<String> = prefs(context).getStringSet(K_HIDDEN_APPS, emptySet()).orEmpty().toSet()
    fun hiddenChannels(context: Context): Set<String> = prefs(context).getStringSet(K_HIDDEN_CHANNELS, emptySet()).orEmpty().toSet()

    fun channelId(pkg: String, channel: String): String = "$pkg|$channel"

    fun hideApp(context: Context, pkg: String, hidden: Boolean) {
        val next = hiddenApps(context).let { if (hidden) it + pkg else it - pkg }
        prefs(context).edit().putStringSet(K_HIDDEN_APPS, next).apply()
    }

    fun hideChannel(context: Context, pkg: String, channel: String, hidden: Boolean) {
        val id = channelId(pkg, channel)
        val next = hiddenChannels(context).let { if (hidden) it + id else it - id }
        prefs(context).edit().putStringSet(K_HIDDEN_CHANNELS, next).apply()
    }

    fun isHidden(context: Context, pkg: String, channel: String): Boolean =
        pkg in hiddenApps(context) || channelId(pkg, channel) in hiddenChannels(context)

    /**
     * The history window was opened: everything so far counts as seen. Returns the moment it was
     * last opened before — where the window draws its line "new since you last looked".
     */
    fun markSeen(context: Context): Long {
        val before = lastSeenAt(context)
        prefs(context).edit().putLong(K_SEEN, System.currentTimeMillis()).apply()
        refresh(context)
        return before
    }

    /** Count again and bring the monitor and the launcher icon up to date. */
    fun refresh(context: Context) {
        val app = context.applicationContext
        scope.launch {
            val dao = dao() ?: return@launch
            val count = runCatching { dao.countSince(lastSeenAt(app)) }.getOrDefault(0)
            val changed = _newCount.value != count
            _newCount.value = count
            runCatching { NotificationMonitor.update(app, dao, count) }
            if (changed) NotificationCountProvider.notifyChanged(app)
        }
    }

    /** The count for a caller that cannot wait for [refresh] — the provider's query. */
    suspend fun countNow(context: Context): Int {
        val dao = dao() ?: return 0
        return runCatching { dao.countSince(lastSeenAt(context)) }.getOrDefault(0).also { _newCount.value = it }
    }
}
