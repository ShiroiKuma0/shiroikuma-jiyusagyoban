package com.sysadmindoc.ruledeck.core.model

import kotlinx.serialization.Serializable

/**
 * A Project is a top-level basket grouping profiles, tasks, and scenes for one area of activity
 * (Tasker-style). Membership is by a nullable `projectId` on each [Profile] / [Task] / [Scene];
 * a null id means the item is "Unfiled". Projects are purely organizational — the automation
 * engine ignores them.
 */
@Serializable
data class Project(
    val id: Long = 0,
    val name: String,
    val color: Int? = null,     // optional ARGB swatch for the project tab
    val sortOrder: Int = 0,     // manual ordering of the project switcher
    val description: String = "",
    /**
     * The tab's icon: a key of the icon catalogue, `t:` and one character, or `p:` and the path of a picture
     * (an app's icon, a picture from a file) kept with the task icons. Empty = chosen from the name.
     */
    val icon: String = "",
    /** Bundle-only: the picture of a `p:` icon as a base64 PNG, so that it survives onto another phone; never persisted. */
    val iconData: String? = null,
)

/** Which items the lists show: everything, only Unfiled, or one project. */
sealed interface ProjectFilter {
    data object All : ProjectFilter
    data object Unfiled : ProjectFilter
    data class Of(val projectId: Long) : ProjectFilter
}
