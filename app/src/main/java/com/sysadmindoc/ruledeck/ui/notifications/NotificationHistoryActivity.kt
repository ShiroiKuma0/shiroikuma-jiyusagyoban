package com.sysadmindoc.ruledeck.ui.notifications

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.opentasker.core.contexts.NotificationTriggerService
import com.sysadmindoc.ruledeck.core.notifications.NotificationHistory
import com.sysadmindoc.ruledeck.core.notifications.NotificationHistoryRecorder
import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryEntity
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.launch

/**
 * 「通知履歴」 — the notification history: what arrived, newest first, each with its app, its text,
 * the time, and 鳴 when it sounded. A tap does what a tap on the notification did; a long press
 * dismisses it, hides its app or channel from the history, or opens the app's notification settings.
 *
 * Opening the window counts everything as seen: the launcher icon goes back to the Ensō, and the
 * list draws a line under what arrived since the window was last opened.
 */
class NotificationHistoryActivity : ComponentActivity() {
    private var seenBefore by mutableLongStateOf(0L)
    private var opened by mutableStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        seenBefore = NotificationHistory.markSeen(this)
        setContent {
            val themePrefs by ThemeStore.state.collectAsState()
            RuleDeckTheme(prefs = themePrefs) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    NotificationHistoryWindow(
                        seenBefore = seenBefore,
                        opened = opened,
                        onClose = { finish() },
                        onOpen = { open(it) },
                        onDismiss = { NotificationTriggerService.instance?.dismissKey(it.notifKey) },
                        onAppSettings = { appSettings(it.pkg) },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        seenBefore = NotificationHistory.markSeen(this)
        opened++
    }

    /**
     * Do what a tap on the notification did; when that is no longer known, open its app. A sound
     * that came without a notification has no tap of its own: its row opens the app that played
     * it (白い熊, 2026-12-31), and stays the row of a sound.
     */
    private fun open(row: NotificationHistoryEntity) {
        val sound = row.state == NotificationHistoryEntity.STATE_SOUND
        if (!sound && NotificationHistoryRecorder.open(this, row)) return
        val launch = packageManager.getLaunchIntentForPackage(row.pkg) ?: return
        runCatching { startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        if (sound) return
        NotificationHistory.scope.launch {
            NotificationHistory.dao()?.closeRow(row.id, NotificationHistoryEntity.STATE_OPENED, System.currentTimeMillis())
        }
    }

    private fun appSettings(pkg: String) {
        runCatching {
            startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, pkg)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        }
    }

    companion object {
        /** What another app of 白い熊's sends to open the window — 雷起動盤's icon. */
        const val ACTION = "shiroikuma.jiyusagyoban.action.NOTIFICATION_HISTORY"

        fun intent(context: Context): Intent =
            Intent(context, NotificationHistoryActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
}
