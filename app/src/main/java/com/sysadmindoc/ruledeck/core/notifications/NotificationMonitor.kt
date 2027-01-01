package com.sysadmindoc.ruledeck.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.style.StyleSpan
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryDao
import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryEntity
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.notifications.NotificationHistoryActivity
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.UiRoles
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The monitor: one permanent notification that says what arrived last, so that it is seen at the
 * first look at the panel. Collapsed it is the latest arrival; expanded, the last five.
 *
 * It is silent by construction — it must never be the thing that sounded.
 */
object NotificationMonitor {
    /** Also read by the notification listener, which keeps this one notification out of the engine's events. */
    const val NOTIFICATION_ID = 0x7E50

    /** A channel's importance is fixed once it exists, so a change of it needs a new id. */
    private const val CHANNEL = "notification_history_monitor_v1"
    private const val LINES = 5
    private const val REQUEST = 0x7E50
    private val clock: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    @Volatile
    private var smallIcon: IconCompat? = null

    /** What the monitor shows now, so that an update that changes nothing is not posted. */
    @Volatile
    private var shown: String? = null

    internal fun signature(rows: List<NotificationHistoryEntity>, count: Int): String =
        rows.joinToString("\u0001", prefix = "$count\u0001${java.util.Locale.getDefault().language}\u0001") {
            "${it.id}\u0002${it.title}\u0002${it.text}\u0002${it.sounded}"
        }

    suspend fun update(context: Context, dao: NotificationHistoryDao, count: Int) {
        val nm = context.getSystemService(NotificationManager::class.java) ?: return
        if (!NotificationHistory.monitor(context)) {
            nm.cancel(NOTIFICATION_ID)
            return
        }
        val rows = dao.newest(LINES)
        // Nothing to show that is not shown already: a notification that only repeats itself
        // quietly (a progress count) must not make the monitor rewrite itself each time.
        val now = signature(rows, count)
        if (now == shown && nm.activeNotifications.any { it.id == NOTIFICATION_ID }) return
        shown = now
        ensureChannel(nm)
        val title = if (count > 0) tr("Notification history · %1\$s new", KanjiNumber.format(count)) else tr("Notification history")
        val lines = rows.map { line(it) }
        val open = PendingIntent.getActivity(
            context,
            REQUEST,
            NotificationHistoryActivity.intent(context),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        // EMUI's panel shows the APP's icon at the left of every notification and plain text
        // lines carry no pictures, so the monitor draws its own area: the Ensō, and one row per
        // arrival with that app's icon (白い熊, 2026-12-21).
        val colours = AppLooks.colours()
        val folded = RemoteViews(context.packageName, R.layout.notification_history_collapsed)
        val unfolded = RemoteViews(context.packageName, R.layout.notification_history_expanded)
        listOf(folded, unfolded).forEach { it.setTextViewText(R.id.nh_title, if (rows.isEmpty()) tr("Nothing has arrived yet") else title) }
        // The container is emptied first. Android does not build an updated notification anew:
        // it replays these steps on the view that is already there, so an "add" without the
        // "remove" before it stacks the rows of every update on top of the earlier ones.
        folded.removeAllViews(R.id.nh_rows)
        unfolded.removeAllViews(R.id.nh_rows)
        rows.firstOrNull()?.let { folded.addView(R.id.nh_rows, row(context, it, colours)) }
        rows.forEach { unfolded.addView(R.id.nh_rows, row(context, it, colours)) }

        val builder = NotificationCompat.Builder(context, CHANNEL)
            .setContentTitle(title)
            .setContentText(lines.firstOrNull() ?: tr("Nothing has arrived yet"))
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(folded)
            .setCustomBigContentView(unfolded)
            .setColor(UiRoles.argb(UiRole.NOTIFICATION_ACCENT))
            .setContentIntent(open)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            // Two attempts at the top of the panel; EMUI promises nothing for either.
            .setWhen(System.currentTimeMillis())
            .setSortKey("0")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
        val icon = icon(context)
        if (icon != null) builder.setSmallIcon(icon) else builder.setSmallIcon(R.drawable.ic_notification)
        runCatching { nm.notify(NOTIFICATION_ID, builder.build()) }
    }

    /** One arrival as a row: the app's icon, the time, the app in its colour, the text, 鳴. */
    private fun row(context: Context, row: NotificationHistoryEntity, colours: Map<String, Int>): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.notification_history_row)
        val appIcon = AppLooks.icon(context, row.pkg)
        if (appIcon != null) views.setImageViewBitmap(R.id.nh_icon, appIcon) else views.setViewVisibility(R.id.nh_icon, View.INVISIBLE)
        views.setTextViewText(R.id.nh_time, clock.format(Instant.ofEpochMilli(row.postedAt).atZone(ZoneId.systemDefault())))
        views.setTextViewText(R.id.nh_app, row.appLabel)
        AppLooks.colour(context, row.pkg, colours)?.let { views.setTextColor(R.id.nh_app, it) }
        views.setTextViewText(
            R.id.nh_text,
            when {
                row.protectedContent -> tr("Protected notification")
                row.state == NotificationHistoryEntity.STATE_SOUND -> "${row.shownTitle()}: ${row.shownText()}"
                row.title.isNotEmpty() && row.text.isNotEmpty() -> "${row.title}: ${row.text}"
                else -> row.title.ifEmpty { row.text }
            },
        )
        views.setViewVisibility(R.id.nh_sounded, if (row.sounded) View.VISIBLE else View.GONE)
        return views
    }

    fun cancel(context: Context) {
        shown = null
        context.getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_ID)
    }

    /** "19:42  Jami  Petr: Are you coming?  鳴" — the app's name in bold. */
    private fun line(row: NotificationHistoryEntity): CharSequence {
        val time = clock.format(Instant.ofEpochMilli(row.postedAt).atZone(ZoneId.systemDefault()))
        val what = when {
            row.protectedContent -> tr("Protected notification")
            row.state == NotificationHistoryEntity.STATE_SOUND -> "${row.shownTitle()}: ${row.shownText()}"
            row.title.isNotEmpty() && row.text.isNotEmpty() -> "${row.title}: ${row.text}"
            else -> row.title.ifEmpty { row.text }
        }
        val out = SpannableStringBuilder()
        out.append(time).append("  ")
        val from = out.length
        out.append(row.appLabel)
        out.setSpan(StyleSpan(Typeface.BOLD), from, out.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        out.append("  ").append(what)
        if (row.sounded) out.append("  鳴")
        return out
    }

    private fun ensureChannel(nm: NotificationManager) {
        // Created again every time: for a channel that exists this only brings its name and
        // description up to date, so that they follow the app's language.
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL, tr("Notification history — notifications monitor"), NotificationManager.IMPORTANCE_HIGH).apply {
                description = tr("The latest notifications that arrived, at the top of the panel. Never makes a sound.")
                setSound(null, null)
                enableVibration(false)
                enableLights(false)
                setShowBadge(false)
            },
        )
    }

    /** The Ensō as the status-bar icon: Android uses only its shape. */
    private fun icon(context: Context): IconCompat? {
        smallIcon?.let { return it }
        return runCatching {
            val full = BitmapFactory.decodeResource(context.resources, R.drawable.enso)
            val small = Bitmap.createScaledBitmap(full, 96, 96, true)
            IconCompat.createWithBitmap(small).also { smallIcon = it }
        }.getOrNull()
    }
}
