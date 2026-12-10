package com.sysadmindoc.ruledeck.core.references

import android.content.Context
import androidx.room.withTransaction
import com.sysadmindoc.ruledeck.core.storage.AppDatabase
import com.sysadmindoc.ruledeck.core.storage.toEntity

/**
 * Stores what [NameFollowers] works out. Called AFTER the rename itself is in the database; returns
 * the number of places that now use the new name.
 *
 * A row whose stored JSON cannot be read is left out of the rewrite rather than rewritten from an
 * empty fallback — the same guard the task editor keeps.
 */
object NameFollowerStore {

    suspend fun taskRenamed(db: AppDatabase, renamedId: Long, projectId: Long?, oldName: String, newName: String): Int =
        db.withTransaction {
            val changes = NameFollowers.taskRenamed(
                renamedId, projectId, oldName, newName,
                tasks = readableTasks(db), scenes = readableScenes(db), projectNames = projectNames(db),
            )
            store(db, changes)
        }

    suspend fun projectRenamed(context: Context, db: AppDatabase, projectId: Long, oldName: String, newName: String): Int {
        val places = db.withTransaction {
            val changes = NameFollowers.projectRenamed(
                projectId, oldName, newName,
                tasks = readableTasks(db), scenes = readableScenes(db), projectNames = projectNames(db),
            )
            store(db, changes)
        }
        // The open sections of the guide are remembered under the project's name; they follow too.
        if (oldName != newName) runCatching {
            val folds = context.applicationContext.getSharedPreferences("markup_folds", Context.MODE_PRIVATE)
            folds.getStringSet("info-$oldName", null)?.let { open ->
                folds.edit().putStringSet("info-$newName", HashSet(open)).remove("info-$oldName").apply()
            }
        }
        return places
    }

    private suspend fun store(db: AppDatabase, changes: NameFollowers.Changes): Int {
        changes.tasks.forEach { db.taskDao().update(it.toEntity()) }
        changes.scenes.forEach { db.sceneDao().update(it.toEntity()) }
        return changes.places
    }

    private suspend fun readableTasks(db: AppDatabase) =
        db.taskDao().getAll().mapNotNull { row -> row.toDomainDecodeResult().takeIf { it.issue == null }?.value }

    private suspend fun readableScenes(db: AppDatabase) =
        db.sceneDao().getAll().mapNotNull { row -> row.toDomainDecodeResult().takeIf { it.issue == null }?.value }

    private suspend fun projectNames(db: AppDatabase) = db.projectDao().getAll().associate { it.id to it.name }
}
