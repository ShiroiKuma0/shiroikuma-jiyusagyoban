package com.sysadmindoc.ruledeck.core.notifications

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.runBlocking
import java.io.FileNotFoundException

/**
 * How another app of 白い熊's — 雷起動盤, the launcher — learns how many notifications are new and
 * gets the icon that says so. Read-only, and it carries no notification text: a number and a picture.
 *
 * - `content://<applicationId>.notificationcount/count` — one row: `count` (integer), `text` (the
 *   count in kanji, empty at zero), `updated` (milliseconds).
 * - `content://<applicationId>.notificationcount/icon` — `openFile` gives the PNG for the current
 *   count ([NotificationIconRenderer]), read-only.
 *
 * Both addresses are announced with `notifyChange` whenever the count changes, so a reader observes
 * them instead of asking again and again. The contract is written down in `docs/notification-history.md`.
 */
class NotificationCountProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? {
        if (uri.lastPathSegment != PATH_COUNT) return null
        val context = context ?: return null
        val count = runBlocking { NotificationHistory.countNow(context) }
        return MatrixCursor(arrayOf(COLUMN_COUNT, COLUMN_TEXT, COLUMN_UPDATED)).apply {
            addRow(arrayOf<Any>(count, KanjiNumber.format(count), System.currentTimeMillis()))
        }
    }

    override fun openFile(uri: Uri, mode: String): ParcelFileDescriptor? {
        if (uri.lastPathSegment != PATH_ICON) throw FileNotFoundException(uri.toString())
        if (mode != "r") throw SecurityException("read-only")
        val context = context ?: throw FileNotFoundException(uri.toString())
        val count = runBlocking { NotificationHistory.countNow(context) }
        val file = NotificationIconRenderer.file(context, count)
        return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
    }

    override fun getType(uri: Uri): String? = when (uri.lastPathSegment) {
        PATH_ICON -> "image/png"
        PATH_COUNT -> "vnd.android.cursor.item/vnd.shiroikuma.notificationcount"
        else -> null
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    companion object {
        const val PATH_COUNT = "count"
        const val PATH_ICON = "icon"
        const val COLUMN_COUNT = "count"
        const val COLUMN_TEXT = "text"
        const val COLUMN_UPDATED = "updated"

        fun authority(context: Context): String = "${context.packageName}.notificationcount"

        fun uri(context: Context, path: String): Uri = Uri.parse("content://${authority(context)}/$path")

        /** Tell whoever observes the count or the icon that they changed. */
        fun notifyChanged(context: Context) {
            val resolver = context.applicationContext.contentResolver
            runCatching { resolver.notifyChange(uri(context, PATH_COUNT), null) }
            runCatching { resolver.notifyChange(uri(context, PATH_ICON), null) }
        }
    }
}
