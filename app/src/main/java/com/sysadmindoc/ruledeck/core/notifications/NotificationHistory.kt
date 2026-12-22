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
    private const val K_SETTINGS_TASK = "settings_task"
    private const val K_HIDE_TASK = "hide_task"
    private const val K_MONITOR = "monitor"
    private const val K_DAYS = "retention_days"
    private const val K_SEEN = "last_seen_at"
    private const val K_ICON_FONT = "icon_font"
    const val DEFAULT_DAYS = 30

    /** One writer at a time, in arrival order: a removal must not overtake its own arrival. */
    @OptIn(ExperimentalCoroutinesApi::class)
    val writer = Dispatchers.IO.limitedParallelism(1)
    val scope = CoroutineScope(SupervisorJob() + writer)

    private val _newCount = MutableStateFlow(0)

    /** Notifications that arrived after the history window was last opened. */
    val newCount: StateFlow<Int> = _newCount.asStateFlow()

    private fun prefs(context: Context): SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun dao(): NotificationHistoryDao? = RuleDeckApp_NoHilt.readyDb?.notificationHistoryDao()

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

    /**
     * The task the window's gear runs, and the task its "hide this app / channel" runs — both
     * named by the project's start task through the action `notify.history.config`. The settings
     * live in the workspace (白い熊, 2026-12-22), so the window only knows whom to ask.
     */
    fun settingsTask(context: Context): String = prefs(context).getString(K_SETTINGS_TASK, "").orEmpty()
    fun hideTask(context: Context): String = prefs(context).getString(K_HIDE_TASK, "").orEmpty()
    fun setTasks(context: Context, settingsTask: String?, hideTask: String?) {
        val edit = prefs(context).edit()
        settingsTask?.let { edit.putString(K_SETTINGS_TASK, it.trim()) }
        hideTask?.let { edit.putString(K_HIDE_TASK, it.trim()) }
        edit.apply()
    }

    /**
     * The settings as the app held them up to 1.3.0, when they were set on the UI page — read
     * once by the project's task that moves them into its settings task.
     */
    fun legacy(context: Context): Map<String, String> {
        val p = prefs(context)
        return mapOf(
            "monitor" to if (p.getBoolean(K_MONITOR, true)) "on" else "off",
            "days" to p.getInt(K_DAYS, DEFAULT_DAYS).toString(),
            "font" to p.getString(K_ICON_FONT, "").orEmpty(),
            "apps" to p.getStringSet("hidden_apps", emptySet()).orEmpty().sorted().joinToString(","),
            "channels" to p.getStringSet("hidden_channels", emptySet()).orEmpty().sorted().joinToString("¦"),
        )
    }

    private val taskScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /**
     * Run the workspace task [name] with [variables] as its locals — how the window reaches the
     * project's own tasks. False when no such task was named; the caller says so.
     */
    fun runTask(context: Context, name: String, variables: Map<String, String> = emptyMap()): Boolean {
        if (name.isBlank()) return false
        val db = RuleDeckApp_NoHilt.readyDb ?: return false
        val app = context.applicationContext
        taskScope.launch {
            val task = runCatching { db.taskDao().getAll().firstOrNull { it.name == name } }.getOrNull() ?: return@launch
            runCatching {
                com.sysadmindoc.ruledeck.core.engine.executeAndLogTask(
                    appContext = app,
                    db = db,
                    task = task.toDomain(),
                    source = "notification history",
                    initialVariables = variables,
                    logTag = "NotificationHistory",
                )
            }
        }
        return true
    }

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
