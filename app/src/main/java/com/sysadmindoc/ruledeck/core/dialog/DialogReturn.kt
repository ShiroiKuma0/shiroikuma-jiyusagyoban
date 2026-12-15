package com.sysadmindoc.ruledeck.core.dialog

import android.app.Activity
import android.app.ActivityManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.core.app.NotificationCompat
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.i18n.tr
import java.util.concurrent.ConcurrentHashMap

/**
 * A dialog that lies hidden can always be found again (白い熊, 2026-12-15).
 *
 * A task's dialog opens in a task of its own that is left out of the recent apps
 * ([com.opentasker.core.dialog.DialogActivity]: `taskAffinity=""`, `excludeFromRecents`), so once
 * the Home gesture had put it behind the launcher nothing led back to it — reopening the app showed
 * the main screen — while its task went on waiting, shown as running, and a second run of the same
 * task was dropped by “Abort new”. Found with the guide 「健康 -- [000]」, which waits for “Close”
 * without a time limit.
 *
 * Now a hidden dialog posts a notification — “「<task>」 waits for your answer” — whose tap brings
 * the dialog's own task to the front ([DialogReturnActivity]); it goes when the dialog is seen or
 * gone. And a run of the same task that “Abort new” refuses brings the waiting dialog forward.
 */
object DialogReturn {

    private const val TAG = "DialogReturn"
    private const val CHANNEL_ID = "dialog.waiting"
    private const val NOTIFICATION_BASE = 14100
    internal const val EXTRA_ANDROID_TASK = "android_task"

    @Volatile private var app: Context? = null

    /** Hidden dialogs: the database id of the task that waits → the Android task the dialog is in. */
    private val hiddenByTask = ConcurrentHashMap<Long, Int>()

    fun init(context: Context) {
        app = context.applicationContext
    }

    private fun notificationId(androidTask: Int) = NOTIFICATION_BASE + Math.floorMod(androidTask, 800)

    /** The dialog in [activity] is no longer seen: say where it is. */
    fun hidden(activity: Activity, taskId: Long, taskName: String?, title: String?) {
        val context = activity.applicationContext
        val androidTask = activity.taskId
        if (taskId > 0L) hiddenByTask[taskId] = androidTask
        val who = taskName?.takeIf { it.isNotBlank() } ?: title?.takeIf { it.isNotBlank() } ?: tr("A task")
        runCatching {
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                nm.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, tr("Dialogs waiting for an answer"), NotificationManager.IMPORTANCE_DEFAULT)
                        .apply { setSound(null, null) },
                )
            }
            val tap = PendingIntent.getActivity(
                context, androidTask,
                Intent(context, DialogReturnActivity::class.java)
                    .putExtra(EXTRA_ANDROID_TASK, androidTask)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK),
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(tr("A dialog is waiting for your answer"))
                .setContentText(tr("「%1\$s」 waits. Tap to bring the dialog back.", who))
                .setStyle(NotificationCompat.BigTextStyle().bigText(tr("「%1\$s」 waits. Tap to bring the dialog back.", who)))
                .setContentIntent(tap)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build()
            nm.notify(notificationId(androidTask), notification)
        }.onFailure { AppLogger.warn(TAG, "Hidden dialog not announced: ${it.message}") }
    }

    /** The dialog in [activity] is on screen again. */
    fun shown(activity: Activity) {
        cancel(activity.applicationContext, activity.taskId)
    }

    /** The dialog in [activity] is closed. */
    fun gone(activity: Activity) {
        val androidTask = activity.taskId
        hiddenByTask.entries.removeIf { it.value == androidTask }
        cancel(activity.applicationContext, androidTask)
    }

    private fun cancel(context: Context, androidTask: Int) {
        runCatching { context.getSystemService(NotificationManager::class.java)?.cancel(notificationId(androidTask)) }
    }

    /** “Abort new” refused a run of [taskId]: if its dialog lies hidden, bring it forward. */
    fun onRunRefused(taskId: Long) {
        val androidTask = hiddenByTask[taskId] ?: return
        val context = app ?: return
        bringForward(context, androidTask)
    }

    /** Move the Android task [androidTask] of this app to the front. True when it was found. */
    fun bringForward(context: Context, androidTask: Int): Boolean = runCatching {
        val am = context.getSystemService(ActivityManager::class.java) ?: return false
        val task = am.appTasks.firstOrNull { appTask ->
            val info = runCatching { appTask.taskInfo }.getOrNull() ?: return@firstOrNull false
            @Suppress("DEPRECATION")
            val id = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) info.taskId else info.persistentId
            id == androidTask
        } ?: return false
        task.moveToFront()
        true
    }.getOrElse {
        AppLogger.warn(TAG, "Dialog not brought forward: ${it.message}")
        false
    }
}

/** The tap of a hidden dialog's notification: brings the dialog's task forward, and is gone. */
class DialogReturnActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val androidTask = intent.getIntExtra(DialogReturn.EXTRA_ANDROID_TASK, -1)
        if (androidTask < 0 || !DialogReturn.bringForward(this, androidTask)) {
            android.widget.Toast.makeText(this, tr("That dialog is already closed."), android.widget.Toast.LENGTH_SHORT).show()
            runCatching {
                getSystemService(NotificationManager::class.java)
                    ?.cancel(14100 + Math.floorMod(androidTask, 800))
            }
        }
        finish()
    }
}
