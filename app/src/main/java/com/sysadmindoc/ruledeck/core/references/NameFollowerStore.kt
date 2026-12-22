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

    suspend fun taskRenamed(db: AppDatabase, renamedId: Long, projectId: Long?, oldName: String, newName: String): Int {
        val places = db.withTransaction {
            val changes = NameFollowers.taskRenamed(
                renamedId, projectId, oldName, newName,
                tasks = readableTasks(db), scenes = readableScenes(db), projectNames = projectNames(db),
            )
            store(db, changes)
        }
        return places + itemRenamed(db, "tasks", projectId, oldName, newName)
    }

    /**
     * A task, profile, scene or group ([kind]: `tasks`, `profiles`, `scenes`, `groups`) of project
     * [projectId] was renamed: the project's export recipes (`Export_<language>`) follow. Returns
     * the number of recipes rewritten.
     */
    suspend fun itemRenamed(db: AppDatabase, kind: String, projectId: Long?, oldName: String, newName: String): Int {
        if (projectId == null) return 0
        val recipes = db.variableDao().getAll()
            .filter { it.projectId == projectId && !it.isSecret }
            .map { NameFollowers.RecipeVariable(it.projectId, it.name, it.value) }
        val changed = NameFollowers.recipesFollow(kind, projectId, oldName, newName, recipes)
        // Through the variable cache, so a task that reads the recipe next sees the new text.
        changed.forEach {
            com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope.setByHand(it.projectId, it.name, it.value)
        }
        return changed.size
    }

    suspend fun projectRenamed(context: Context, db: AppDatabase, projectId: Long, oldName: String, newName: String): Int {
        val places = db.withTransaction {
            val changes = NameFollowers.projectRenamed(
                projectId, oldName, newName,
                tasks = readableTasks(db), scenes = readableScenes(db), projectNames = projectNames(db),
            )
            store(db, changes)
        }
        // The guide task took the new name: the export recipes that name it follow.
        if (oldName != newName) {
            // The guide carries the project's name before ` -- [000]`, with or without a base number.
            val guide = runCatching {
                db.taskDao().getAll().firstOrNull { it.projectId == projectId && NameFollowers.isGuideOf(it.name, newName) }?.name
            }.getOrNull() ?: NameFollowers.guideName(newName)
            itemRenamed(db, "tasks", projectId, NameFollowers.guideRenamed(guide, oldName), guide)
        }
        // The open sections of the guide are remembered under the project's name; they follow too.
        if (oldName != newName) runCatching {
            val folds = context.applicationContext.getSharedPreferences("markup_folds", Context.MODE_PRIVATE)
            // One key per language of the guide: `info-<project>` and `info-<project>-cs`.
            val edit = folds.edit()
            folds.all.keys.filter { it == "info-$oldName" || (it.startsWith("info-$oldName-") && it.length == "info-$oldName-".length + 2) }
                .forEach { key ->
                    folds.getStringSet(key, null)?.let { open ->
                        edit.putStringSet("info-$newName" + key.removePrefix("info-$oldName"), HashSet(open)).remove(key)
                    }
                }
            edit.apply()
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
