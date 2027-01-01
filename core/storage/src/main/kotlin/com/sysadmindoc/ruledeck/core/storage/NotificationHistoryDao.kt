package com.sysadmindoc.ruledeck.core.storage

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * One notification that arrived on the phone, as 通知履歴 (the notification history) keeps it.
 *
 * A row is written when a notification is posted and is never the live notification itself: it
 * stays after the notification has left the panel, and [state] says what became of it. A re-post
 * of a notification that is still in the panel updates its row; it becomes a second row only when
 * it alerts again.
 */
@Entity(
    tableName = "notification_history",
    indices = [Index("postedAt"), Index("pkg"), Index("notifKey")],
)
data class NotificationHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    /** The system's key of the notification — what a dismissal or a tap addresses. */
    val notifKey: String,
    val pkg: String,
    /** The app's name when the notification arrived, so that a row still reads after an uninstall. */
    val appLabel: String,
    val channelId: String,
    val title: String,
    val text: String,
    /** When it arrived, UTC milliseconds. */
    val postedAt: Long,
    /** Whether it was allowed to make a sound or vibrate — see `NotificationAlert.alerted`. */
    val sounded: Boolean,
    /** A sister app's protected notification: kept without its content. */
    val protectedContent: Boolean,
    /** [STATE_PANEL], [STATE_DISMISSED] or [STATE_OPENED] — or [STATE_SOUND] for a sound that came without a notification. */
    val state: String,
    /** When it left the panel, UTC milliseconds; 0 while it is there. */
    val closedAt: Long,
) {
    companion object {
        const val STATE_PANEL = "PANEL"
        const val STATE_DISMISSED = "DISMISSED"
        const val STATE_OPENED = "OPENED"

        /**
         * Not a notification at all: a sound an app played by itself, or the system's sound for
         * a notification the history did not record. [text] then holds the facts of the sound as
         * `SoundFacts` writes them, and the window puts them into words.
         */
        const val STATE_SOUND = "SOUND"
    }
}

/** How many rows one app has in the history — the filter pills. */
data class NotificationAppCount(
    val pkg: String,
    @ColumnInfo(name = "appLabel") val appLabel: String,
    val n: Int,
)

@Dao
interface NotificationHistoryDao {
    @Insert
    suspend fun insert(row: NotificationHistoryEntity): Long

    /** The newest row of [key] that is still in the panel — the one a re-post updates. */
    @Query("SELECT * FROM notification_history WHERE notifKey = :key AND state = 'PANEL' ORDER BY postedAt DESC LIMIT 1")
    suspend fun inPanel(key: String): NotificationHistoryEntity?

    /**
     * The newest notification that sounded between [fromMs] and [toMs] — of [pkg], or of any app
     * when [pkg] is empty. A sound heard at that moment belongs to it and needs no row of its own.
     */
    @Query(
        "SELECT * FROM notification_history WHERE (:pkg = '' OR pkg = :pkg) AND sounded = 1 AND state != 'SOUND' " +
            "AND postedAt BETWEEN :fromMs AND :toMs ORDER BY postedAt DESC LIMIT 1",
    )
    suspend fun soundedBetween(pkg: String, fromMs: Long, toMs: Long): NotificationHistoryEntity?

    @Query("UPDATE notification_history SET title = :title, text = :text WHERE id = :id")
    suspend fun updateContent(id: Long, title: String, text: String)

    /** Close every row of [key] that is still marked as in the panel. */
    @Query("UPDATE notification_history SET state = :state, closedAt = :closedAt WHERE notifKey = :key AND state = 'PANEL'")
    suspend fun close(key: String, state: String, closedAt: Long)

    @Query("UPDATE notification_history SET state = :state, closedAt = :closedAt WHERE id = :id")
    suspend fun closeRow(id: Long, state: String, closedAt: Long)

    /** The keys the history believes are in the panel — reconciled against the live list on connect. */
    @Query("SELECT DISTINCT notifKey FROM notification_history WHERE state = 'PANEL'")
    suspend fun panelKeys(): List<String>

    @Query("SELECT * FROM notification_history ORDER BY postedAt DESC, id DESC LIMIT :limit")
    fun observeNewest(limit: Int): Flow<List<NotificationHistoryEntity>>

    @Query("SELECT * FROM notification_history ORDER BY postedAt DESC, id DESC LIMIT :limit")
    suspend fun newest(limit: Int): List<NotificationHistoryEntity>

    @Query("SELECT COUNT(*) FROM notification_history WHERE postedAt > :sinceMs")
    suspend fun countSince(sinceMs: Long): Int

    @Query("SELECT COUNT(*) FROM notification_history")
    suspend fun count(): Int

    @Query("SELECT pkg, MAX(appLabel) AS appLabel, COUNT(*) AS n FROM notification_history GROUP BY pkg ORDER BY n DESC, pkg")
    fun observeAppCounts(): Flow<List<NotificationAppCount>>

    @Query("DELETE FROM notification_history WHERE postedAt < :beforeMs")
    suspend fun prune(beforeMs: Long): Int

    @Query("DELETE FROM notification_history WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM notification_history WHERE pkg = :pkg")
    suspend fun deleteApp(pkg: String)

    @Query("DELETE FROM notification_history WHERE pkg = :pkg AND channelId = :channelId")
    suspend fun deleteChannel(pkg: String, channelId: String)

    @Query("DELETE FROM notification_history")
    suspend fun deleteAll()
}
