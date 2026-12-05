package com.sysadmindoc.ruledeck.core.engine

import android.app.ActivityManager
import android.app.AlarmManager
import android.app.ApplicationExitInfo
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.opentasker.core.engine.AutomationService
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.diagnostics.Diag
import com.sysadmindoc.ruledeck.i18n.tr
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The way back from a crash loop (白い熊, 2026-12-03).
 *
 * An app that crashes repeatedly within a short time is marked “bad” by Android: its services are
 * no longer restarted and no broadcast may start its process, so the per-minute tick — which lives
 * in the main process — cannot resurrect it either. On 2026-12-03 three crashes in 75 seconds left
 * the engine dead for an hour, and the SMS relay with it, until the app was opened by hand.
 *
 * So the guard is a dead man's switch in a process of its own (`:guard`), which the mark does not
 * cover. Every minute tick pushes the guard's alarm [DEADLINE_MS] ahead. When the main process stays
 * dead, the alarm fires, starts the engine service — a start that is not a broadcast, which clears
 * the mark — and posts a notice saying when the app stopped, when it came back and why it went.
 *
 * Nothing here may touch the database, the engine or a WebView: the guard's process must stay small
 * and must not share the fault that killed the main one.
 */
object EngineGuard {
    /** Three missed minute ticks. Android's own restart of a single crash takes seconds, not minutes. */
    const val DEADLINE_MS = 180_000L
    private const val REQUEST_CODE = 13007
    private const val EXTRA_LAST_ALIVE = "last_alive"
    private const val CHANNEL_ID = "engine.guard"
    private const val NOTIFICATION_ID = 13007
    private const val TAG = "EngineGuard"

    /** Push the deadline ahead; called by the main process while it lives. */
    fun arm(context: Context, lastAliveMs: Long = System.currentTimeMillis()) {
        val app = context.applicationContext
        val alarms = app.getSystemService(AlarmManager::class.java) ?: return
        val pending = pending(app, lastAliveMs)
        val at = System.currentTimeMillis() + DEADLINE_MS
        try {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        } catch (e: SecurityException) {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending)
        }
    }

    /** The app was exited on purpose: nothing may bring it back. */
    fun disarm(context: Context) {
        val app = context.applicationContext
        app.getSystemService(AlarmManager::class.java)?.cancel(pending(app, 0L))
    }

    private fun pending(app: Context, lastAliveMs: Long): PendingIntent =
        PendingIntent.getBroadcast(
            app,
            REQUEST_CODE,
            Intent(app, EngineGuardReceiver::class.java).putExtra(EXTRA_LAST_ALIVE, lastAliveMs),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    /** The deadline passed. Runs in the guard's own process. */
    internal fun deadlinePassed(context: Context, intent: Intent) {
        val app = context.applicationContext
        if (EngineShutdown.isStopped(app)) return
        val lastAlive = intent.getLongExtra(EXTRA_LAST_ALIVE, 0L)
        // Keep the chain: a revived main process takes the alarm over with its next tick, and one
        // that does not come up is tried again.
        arm(app, lastAlive)
        if (mainProcessAlive(app)) return
        val exit = lastExit(app)
        // ERROR level on purpose: EMUI's log keeps nothing below it, and this is the only trace a
        // revival leaves outside the notice itself.
        Log.e(TAG, "The main process is gone (last alive $lastAlive, exit $exit); starting the engine")
        val started = runCatching {
            ContextCompat.startForegroundService(app, Intent(app, AutomationService::class.java))
        }.onFailure { Log.e(TAG, "The engine could not be started", it) }.isSuccess
        runCatching {
            Diag.line(app, Diag.Kind.CRASHES, "guard: the main process was gone (last alive $lastAlive, exit $exit); engine start ${if (started) "asked" else "FAILED"}")
        }
        runCatching {
            notify(app, stoppedAt = exit?.first ?: lastAlive, cause = exit?.second ?: Cause.UNKNOWN, started = started)
        }.onFailure { Log.e(TAG, "The notice could not be posted", it) }
    }

    private fun mainProcessAlive(app: Context): Boolean {
        val running = app.getSystemService(ActivityManager::class.java)?.runningAppProcesses.orEmpty()
        return running.any { it.processName == app.packageName }
    }

    internal enum class Cause { CRASH, KILLED, UNKNOWN }

    /** When the main process last went, and why — as the system recorded it (Android 11 on). */
    private fun lastExit(app: Context): Pair<Long, Cause>? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        return runCatching {
            val exits = app.getSystemService(ActivityManager::class.java)
                ?.getHistoricalProcessExitReasons(app.packageName, 0, 16).orEmpty()
            exits.firstOrNull { it.processName == app.packageName }?.let { it.timestamp to cause(it.reason) }
        }.getOrNull()
    }

    internal fun cause(reason: Int): Cause = when (reason) {
        ApplicationExitInfo.REASON_CRASH,
        ApplicationExitInfo.REASON_CRASH_NATIVE,
        ApplicationExitInfo.REASON_ANR,
        ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> Cause.CRASH
        ApplicationExitInfo.REASON_UNKNOWN -> Cause.UNKNOWN
        else -> Cause.KILLED
    }

    private fun notify(app: Context, stoppedAt: Long, cause: Cause, started: Boolean) {
        val manager = app.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, tr("Engine stoppages"), NotificationManager.IMPORTANCE_HIGH),
            )
        }
        val clock = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.ROOT)
        val why = when (cause) {
            Cause.CRASH -> tr("It had crashed.")
            Cause.KILLED -> tr("The system had ended it.")
            Cause.UNKNOWN -> ""
        }
        val from = if (stoppedAt > 0L) clock.format(Date(stoppedAt)) else "?"
        val text = buildString {
            append(
                if (started) tr("Stopped %1\$s, started again %2\$s.", from, clock.format(Date()))
                else tr("Stopped %1\$s; it could not be started again. Open the app.", from),
            )
            if (why.isNotEmpty()) append(' ').append(why)
            append(' ').append(tr("Nothing ran in between."))
        }
        val open = app.packageManager.getLaunchIntentForPackage(app.packageName)?.let {
            PendingIntent.getActivity(app, REQUEST_CODE, it, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        }
        val notification: Notification = NotificationCompat.Builder(app, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(tr("The engine had stopped"))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }
}

/** The guard's alarm. Declared in the manifest with a process of its own — see [EngineGuard]. */
class EngineGuardReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        runCatching { EngineGuard.deadlinePassed(context, intent) }
            .onFailure { Log.e("EngineGuard", "The guard failed", it) }
    }
}
