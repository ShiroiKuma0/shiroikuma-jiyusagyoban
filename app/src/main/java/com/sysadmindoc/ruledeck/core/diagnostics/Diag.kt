package com.sysadmindoc.ruledeck.core.diagnostics

import android.app.ActivityManager
import android.app.ApplicationExitInfo
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import android.widget.Toast
import androidx.core.app.NotificationCompat
import androidx.core.content.FileProvider
import androidx.documentfile.provider.DocumentFile
import com.sysadmindoc.ruledeck.BuildConfig
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.i18n.tr
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.io.PrintStream
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * The app's diagnostic records (白い熊, 2026-12-03): every one behind its own switch on the UI page's
 * “Diagnostics” section, all off until switched on, written as one text file per kind per day into
 * the app's own `diag` directory — `/sdcard/Android/data/<package>/files/diag/`, readable with adb.
 *
 * File rules: never `.log` (EMUI's nightly clean-up deletes those as junk), and no stream is kept
 * open — every line opens the file afresh, so a file deleted under the app is simply made again.
 *
 * The directory is shared with what tasks write there themselves (`jiyusagyoban-watchdog_<day>.txt`,
 * `jiyusagyoban-vpnguard_<day>.tsv`): the inventory, the export, the retention and the purge count
 * every file in it, by the kind and the day in its name.
 */
object Diag {

    /** One diagnostic. [title] and [note] are English keys, translated where they are shown. */
    enum class Kind(val key: String, val title: String, val note: String) {
        CRASHES(
            "crashes",
            "Crashes and restarts",
            "Each start of the app, how the run before it ended (crash, killed by the system, …), every " +
                "error the app prints on its way down, and each time the guard had to start the engine again.",
        ),
        STALLS(
            "stalls",
            "Main thread stalls",
            "Each time the app's main thread stands still for 4 seconds or more: what it was doing (its stack) and the screen in front, and how long it took. This is what the system's “isn't responding” dialog is about.",
        ),
    }

    private const val PREFS = "diag"
    private const val KEY_KEEP_DAYS = "keep_days"
    private const val KEY_MARK = "mark"
    private const val KEY_EXITS_SEEN = "exits_seen"
    private const val APP = "jiyusagyoban"
    private const val MAX_DAY_BYTES = 64L * 1024 * 1024
    private const val CHANNEL_ID = "diag.recording"
    private const val NOTIFICATION_ID = 13011
    internal const val ACTION_MARK = "com.sysadmindoc.ruledeck.diag.MARK"
    internal const val ACTION_ALL_OFF = "com.sysadmindoc.ruledeck.diag.ALL_OFF"

    private val FILE_NAME = Regex("""^$APP-([a-z0-9]+)_(\d{4}-\d{2}-\d{2})\.[a-z]+$""")

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    // --- switches ------------------------------------------------------------------------------

    fun isOn(context: Context, kind: Kind): Boolean = prefs(context).getBoolean("on_${kind.key}", false)

    fun anyOn(context: Context): Boolean = Kind.entries.any { isOn(context, it) }

    fun set(context: Context, kind: Kind, on: Boolean) {
        val app = context.applicationContext
        // commit, not apply: the guard reads this from a process of its own.
        prefs(app).edit().putBoolean("on_${kind.key}", on).commit()
        if (on) {
            line(app, kind, "diag ${kind.key} on, ${BuildConfig.VERSION_NAME}")
            if (kind == Kind.CRASHES) CrashCapture.install(app)
            if (kind == Kind.STALLS) StallWatch.wake()
        }
        refreshNotification(app)
    }

    fun keepDays(context: Context): Int = prefs(context).getInt(KEY_KEEP_DAYS, 0)

    fun setKeepDays(context: Context, days: Int) {
        prefs(context).edit().putInt(KEY_KEEP_DAYS, days.coerceIn(0, 365)).apply()
    }

    // --- writing -------------------------------------------------------------------------------

    fun dir(context: Context): File? = context.applicationContext.getExternalFilesDir("diag")

    /** One line into today's file of [kind], when that diagnostic is switched on. Safe on any thread. */
    fun line(context: Context, kind: Kind, text: String) {
        if (!isOn(context, kind)) return
        append(context, kind, text)
    }

    @Synchronized
    private fun append(context: Context, kind: Kind, text: String) {
        runCatching {
            val now = Date()
            val day = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(now)
            val file = File(dir(context) ?: return, "$APP-${kind.key}_$day.txt")
            if (file.length() > MAX_DAY_BYTES) return
            val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ROOT).format(now)
            FileOutputStream(file, true).use { it.write("$stamp $text\n".toByteArray(Charsets.UTF_8)) }
        }
    }

    /** A numbered line in every record that is on, so a moment can be found again. Returns the number. */
    fun mark(context: Context): Int {
        val p = prefs(context)
        val n = p.getInt(KEY_MARK, 0) + 1
        p.edit().putInt(KEY_MARK, n).apply()
        Kind.entries.forEach { line(context, it, "mark #$n") }
        return n
    }

    // --- what is stored ------------------------------------------------------------------------

    data class KindSummary(val kind: String, val files: Int, val bytes: Long, val firstDay: String, val lastDay: String)

    data class Stored(val files: Int, val bytes: Long, val kinds: List<KindSummary>) {
        val firstDay: String? get() = kinds.minOfOrNull { it.firstDay }
        val lastDay: String? get() = kinds.maxOfOrNull { it.lastDay }
    }

    private fun files(context: Context): List<File> =
        dir(context)?.listFiles()?.filter { it.isFile }.orEmpty().sortedBy { it.name }

    /** Reads the directory; not for the main thread. */
    fun inventory(context: Context): Stored {
        val all = files(context)
        val kinds = all.groupBy { FILE_NAME.matchEntire(it.name)?.groupValues?.get(1) ?: "other" }.map { (kind, list) ->
            val days = list.mapNotNull { FILE_NAME.matchEntire(it.name)?.groupValues?.get(2) }
            KindSummary(kind, list.size, list.sumOf { it.length() }, days.minOrNull() ?: "?", days.maxOrNull() ?: "?")
        }.sortedBy { it.kind }
        return Stored(all.size, all.sumOf { it.length() }, kinds)
    }

    /** Deletes the files of days older than “keep for N days”; 0 keeps everything. Not for the main thread. */
    fun cleanUp(context: Context): Int {
        val days = keepDays(context)
        if (days <= 0) return 0
        val cut = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT)
            .format(Date(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(days.toLong())))
        return files(context).count { file ->
            val day = FILE_NAME.matchEntire(file.name)?.groupValues?.get(2) ?: return@count false
            day < cut && file.delete()
        }
    }

    /** Deletes every file. Not for the main thread. */
    fun purge(context: Context): Int = files(context).count { it.delete() }

    /** Copies every file into a new dated subdirectory of [tree]. Returns its name and the count. */
    fun exportTo(context: Context, tree: Uri): Pair<String, Int>? {
        val app = context.applicationContext
        // A directory chosen in the app's own file dialog is a path; one from Android's picker is a tree.
        val root = (if (tree.scheme == "file") tree.path?.let { DocumentFile.fromFile(File(it)) } else DocumentFile.fromTreeUri(app, tree)) ?: return null
        val name = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.ROOT).format(Date()) + "_$APP-diag"
        val target = root.createDirectory(name) ?: return null
        var copied = 0
        files(app).forEach { file ->
            runCatching {
                val out = target.createFile("application/octet-stream", file.name) ?: return@runCatching
                app.contentResolver.openOutputStream(out.uri)?.use { stream -> file.inputStream().use { it.copyTo(stream) } }
                copied++
            }
        }
        return name to copied
    }

    /** Every file, for another app to take. Null when there is none. */
    fun shareIntent(context: Context): Intent? {
        val app = context.applicationContext
        val uris = ArrayList<Uri>(files(app).mapNotNull { file ->
            runCatching { FileProvider.getUriForFile(app, "${app.packageName}.fileprovider", file) }.getOrNull()
        })
        if (uris.isEmpty()) return null
        return Intent(Intent.ACTION_SEND_MULTIPLE)
            .setType("text/plain")
            .putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    fun sizeText(bytes: Long): String = when {
        bytes >= 1024 * 1024 -> String.format(Locale.ROOT, "%.1f MB", bytes / 1048576.0)
        bytes >= 1024 -> String.format(Locale.ROOT, "%.1f kB", bytes / 1024.0)
        else -> "$bytes B"
    }

    // --- the recording notification ------------------------------------------------------------

    fun refreshNotification(context: Context) {
        val app = context.applicationContext
        val manager = app.getSystemService(NotificationManager::class.java) ?: return
        val on = Kind.entries.filter { isOn(app, it) }
        if (on.isEmpty()) {
            manager.cancel(NOTIFICATION_ID)
            return
        }
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                manager.createNotificationChannel(
                    NotificationChannel(CHANNEL_ID, tr("Diagnostics recording"), NotificationManager.IMPORTANCE_LOW),
                )
            }
            fun action(name: String, code: Int) = PendingIntent.getBroadcast(
                app, code, Intent(app, DiagReceiver::class.java).setAction(name),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val notification = NotificationCompat.Builder(app, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(tr("Recording diagnostics"))
                .setContentText(on.joinToString(" · ") { tr(it.title) })
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .addAction(0, tr("Mark"), action(ACTION_MARK, 1))
                .addAction(0, tr("Turn all off"), action(ACTION_ALL_OFF, 2))
                .build()
            manager.notify(NOTIFICATION_ID, notification)
        }
    }

    internal fun allOff(context: Context) {
        Kind.entries.forEach { if (isOn(context, it)) set(context, it, false) }
        refreshNotification(context)
    }

    // --- the main process's start --------------------------------------------------------------

    /** Called once when the main process starts: retention, the notification, and the crash record. */
    fun onProcessStart(context: Context) {
        val app = context.applicationContext
        if (isOn(app, Kind.CRASHES)) CrashCapture.install(app)
        StallWatch.start(app)
        Thread {
            runCatching { cleanUp(app) }
            runCatching { refreshNotification(app) }
            runCatching { recordStart(app) }
        }.apply { name = "diag-start"; isDaemon = true }.start()
    }

    /** “start”, then how each process of ours ended since the last start that was recorded. */
    private fun recordStart(app: Context) {
        if (!isOn(app, Kind.CRASHES)) return
        line(app, Kind.CRASHES, "start ${BuildConfig.VERSION_NAME} pid ${Process.myPid()}")
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return
        val seen = prefs(app).getLong(KEY_EXITS_SEEN, 0L)
        val exits = app.getSystemService(ActivityManager::class.java)
            ?.getHistoricalProcessExitReasons(app.packageName, 0, 32).orEmpty()
            .filter { it.timestamp > seen && !it.processName.contains("sandboxed_process") }
            .sortedBy { it.timestamp }
        val clock = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.ROOT)
        exits.forEach { exit ->
            val process = exit.processName.removePrefix(app.packageName).ifEmpty { "main" }
            line(
                app, Kind.CRASHES,
                "ended $process pid ${exit.pid} at ${clock.format(Date(exit.timestamp))}: ${reasonName(exit.reason)}" +
                    (exit.description?.let { " — $it" } ?: "") + " (status ${exit.status}, importance ${exit.importance})",
            )
        }
        exits.maxOfOrNull { it.timestamp }?.let { prefs(app).edit().putLong(KEY_EXITS_SEEN, it).apply() }
    }

    internal fun reasonName(reason: Int): String = when (reason) {
        ApplicationExitInfo.REASON_EXIT_SELF -> "exited by itself"
        ApplicationExitInfo.REASON_SIGNALED -> "killed by a signal"
        ApplicationExitInfo.REASON_LOW_MEMORY -> "killed for low memory"
        ApplicationExitInfo.REASON_CRASH -> "crash (exception)"
        ApplicationExitInfo.REASON_CRASH_NATIVE -> "crash (native)"
        ApplicationExitInfo.REASON_ANR -> "not responding"
        ApplicationExitInfo.REASON_INITIALIZATION_FAILURE -> "failed to start"
        ApplicationExitInfo.REASON_PERMISSION_CHANGE -> "permission change"
        ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE -> "excessive resource use"
        ApplicationExitInfo.REASON_USER_REQUESTED -> "stopped by the user"
        ApplicationExitInfo.REASON_USER_STOPPED -> "user stopped"
        ApplicationExitInfo.REASON_DEPENDENCY_DIED -> "a dependency died"
        ApplicationExitInfo.REASON_OTHER -> "killed by the system"
        else -> "reason $reason"
    }

    /**
     * What the app says on its way down. An exception inside a native callback — the WebView's, on
     * 2026-12-03 — is printed to the error stream and then the process is aborted from native code:
     * no Java handler runs, the phone's own report keeps the native half only, and EMUI's log drops
     * the printed lines. So while the record is on, the error stream is copied into it line by line,
     * each line written before the next is read.
     */
    private object CrashCapture {
        @Volatile private var installed = false

        @Synchronized
        fun install(app: Context) {
            if (installed) return
            installed = true
            val original = System.err
            System.setErr(PrintStream(Tee(app, original), true, "UTF-8"))
            val previous = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, error ->
                runCatching {
                    val text = StringWriter().also { error.printStackTrace(PrintWriter(it)) }.toString().trimEnd()
                    line(app, Kind.CRASHES, "uncaught in ${thread.name}: $text")
                }
                previous?.uncaughtException(thread, error)
            }
        }

        private class Tee(private val app: Context, private val original: OutputStream) : OutputStream() {
            private val pending = ByteArrayOutputStream()

            @Synchronized
            override fun write(b: Int) {
                original.write(b)
                if (b == '\n'.code) flushLine() else pending.write(b)
            }

            @Synchronized
            override fun write(b: ByteArray, off: Int, len: Int) {
                original.write(b, off, len)
                for (i in off until off + len) {
                    if (b[i] == '\n'.code.toByte()) flushLine() else pending.write(b[i].toInt())
                }
            }

            override fun flush() = original.flush()

            private fun flushLine() {
                val text = pending.toString("UTF-8")
                pending.reset()
                if (text.isNotBlank()) line(app, Kind.CRASHES, "stderr: $text")
            }
        }
    }
}

/** The recording notification's two buttons. */
class DiagReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        val app = context.applicationContext
        when (intent.action) {
            Diag.ACTION_MARK -> {
                val n = Diag.mark(app)
                Handler(Looper.getMainLooper()).post { Toast.makeText(app, tr("Mark #%1\$d", n), Toast.LENGTH_SHORT).show() }
            }
            Diag.ACTION_ALL_OFF -> Diag.allOff(app)
        }
    }
}
