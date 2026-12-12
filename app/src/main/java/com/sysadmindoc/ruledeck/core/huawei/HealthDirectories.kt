package com.sysadmindoc.ruledeck.core.huawei

import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import java.io.File

/**
 * The directories of 「健康」 are settings of the project, never paths written into the code: a
 * project handed to another phone (`docs/project-export.md`) must not reach for a directory that
 * exists on 白い熊's phone only.
 *
 * Each is chosen on the phone itself, with the directory picker of the task
 * [HealthTaskNames.DIRECTORIES]; none has a value until then, and none is ever given one by the
 * code — not 白い熊's, not a default. A window that needs one that was not chosen says so and names
 * the task.
 *
 * Nothing here creates a directory. The one that receives files is created by the save that needs
 * it; the one that is read may be absent, and then there is simply nothing in it.
 */
object HealthDirectories {

    /** Where a workout's files are saved; once, where the workouts themselves lived. */
    const val WALK_VARIABLE = "Huawei_WalkDir"

    /** Where the blood-pressure readings are written as a file. */
    const val BP_VARIABLE = "Huawei_BpDir"

    /** Where the diagnostic tasks write what they found. */
    const val DIAG_VARIABLE = "Huawei_DiagDir"

    /** Where the watch faces are kept. */
    const val FACE_VARIABLE = "Huawei_FaceDir"

    /** Where a setting's value comes from; replaced in tests. */
    @Volatile
    internal var source: (String) -> String? = { PersistentGlobalScope.snapshotAll()[it] }

    private fun setting(name: String): String? =
        runCatching { source(name) }.getOrNull()?.trim()?.takeIf { it.startsWith("/") }

    /** The walks directory as set, or null when the project has none. */
    fun walks(): String? = setting(WALK_VARIABLE)

    /** The directory of watch faces as set, or null when the project has none. */
    fun faces(): String? = setting(FACE_VARIABLE)

    /** Where a workout's GPX or heart-rate file is saved, or null when none was chosen. Not created here. */
    fun workoutFiles(): File? = walks()?.let(::File)

    /** Where a diagnostic report or pulled file is written, or null when none was chosen. Not created here. */
    fun diagnostics(): File? = setting(DIAG_VARIABLE)?.let(::File)

    /** Where the blood-pressure file is written, or null when none was chosen. Not created here. */
    fun bloodPressure(): File? = setting(BP_VARIABLE)?.let(::File)
}
