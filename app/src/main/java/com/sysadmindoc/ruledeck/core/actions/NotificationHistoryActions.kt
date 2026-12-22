package com.sysadmindoc.ruledeck.core.actions

import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.core.notifications.NotificationHistory
import com.sysadmindoc.ruledeck.core.notifications.NotificationHistoryRecorder
import com.sysadmindoc.ruledeck.core.storage.NotificationHistoryEntity
import com.sysadmindoc.ruledeck.ui.notifications.NotificationHistoryActivity

/**
 * Open 通知履歴, the notification history: what arrived, newest first, with the app, the text and
 * the time of each, and whether it sounded. Opening it counts everything as seen.
 */
class NotifyHistoryAction : Action {
    override val id = "notify.history"
    override val category = ActionCategory.NOTIFICATION

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        ctx.app.startActivity(NotificationHistoryActivity.intent(ctx.app))
        return ActionResult.Success
    }
}

private fun String?.flag(): Boolean = this?.trim()?.lowercase() in setOf("true", "1", "on", "yes")

/**
 * The row of the notification [key] that is still in the panel: its id into `store`, empty when
 * there is none. A task asks this before it decides whether a re-post updates the row or is a new one.
 */
class NotifyHistoryFindAction : Action {
    override val id = "notify.history.find"
    override val category = ActionCategory.NOTIFICATION

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val key = args["key"].orEmpty()
        if (key.isEmpty()) return ActionResult.Failure("key is empty")
        val store = args["store"]?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() } ?: "nh_row"
        val row = NotificationHistoryRecorder.find(key)
        ctx.variables.set(store, row?.id?.toString().orEmpty())
        return ActionResult.Success
    }
}

/**
 * Write one arrival into the history. With `protected` the row is kept without title and text.
 * A row of the same key that is still marked as in the panel is closed first. The new row's id
 * goes into `store`.
 */
class NotifyHistoryRecordAction : Action {
    override val id = "notify.history.record"
    override val category = ActionCategory.NOTIFICATION

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val key = args["key"].orEmpty()
        val pkg = args["package"].orEmpty().trim()
        if (key.isEmpty() || pkg.isEmpty()) return ActionResult.Failure("key and package are needed")
        val id = NotificationHistoryRecorder.record(
            ctx.app,
            NotificationHistoryEntity(
                notifKey = key,
                pkg = pkg,
                appLabel = args["app"].orEmpty().trim(),
                channelId = args["channel"].orEmpty().trim(),
                title = args["title"].orEmpty(),
                text = args["text"].orEmpty(),
                postedAt = args["time"]?.trim()?.toLongOrNull() ?: 0L,
                sounded = args["sounded"].flag(),
                protectedContent = args["protected"].flag(),
                state = NotificationHistoryEntity.STATE_PANEL,
                closedAt = 0L,
            ),
        ) ?: return ActionResult.Failure("the history is not open")
        args["store"]?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() }?.let { ctx.variables.set(it, id.toString()) }
        return ActionResult.Success
    }
}

/** Bring the row `id` up to date with the title and text of a quiet re-post. */
class NotifyHistoryUpdateAction : Action {
    override val id = "notify.history.update"
    override val category = ActionCategory.NOTIFICATION

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val id = args["id"]?.trim()?.toLongOrNull() ?: return ActionResult.Failure("id is not a row's number")
        val done = if (args["protected"].flag()) {
            NotificationHistoryRecorder.update(ctx.app, id, "", "")
        } else {
            NotificationHistoryRecorder.update(ctx.app, id, args["title"].orEmpty(), args["text"].orEmpty())
        }
        return if (done) ActionResult.Success else ActionResult.Failure("the history is not open")
    }
}

/** The notification `key` left the panel: its row becomes `opened` or `dismissed`. */
class NotifyHistoryMarkAction : Action {
    override val id = "notify.history.mark"
    override val category = ActionCategory.NOTIFICATION

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val key = args["key"].orEmpty()
        if (key.isEmpty()) return ActionResult.Failure("key is empty")
        val state = when (args["state"]?.trim()?.lowercase()) {
            "opened" -> NotificationHistoryEntity.STATE_OPENED
            "dismissed", "", null -> NotificationHistoryEntity.STATE_DISMISSED
            else -> return ActionResult.Failure("state is opened or dismissed")
        }
        return if (NotificationHistoryRecorder.mark(ctx.app, key, state)) ActionResult.Success else ActionResult.Failure("the history is not open")
    }
}

/**
 * Hand the history its settings — they live in the project's settings task, and its start task
 * passes them on here. Only what is given changes: the monitor, the days kept, the font of the
 * icon's number, and the two tasks the window runs (its gear, and "hide this app / channel").
 * `legacy_prefix` reads what the app held before 1.4.0 into `%<prefix>monitor`, `days`, `font`,
 * `apps` (comma-separated) and `channels` (`package|channel` entries separated by `¦`).
 */
class NotifyHistoryConfigAction : Action {
    override val id = "notify.history.config"
    override val category = ActionCategory.NOTIFICATION

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val app = ctx.app
        args["days"]?.trim()?.takeIf { it.isNotEmpty() }?.let { raw ->
            val days = raw.toIntOrNull() ?: return ActionResult.Failure("days is not a number: $raw")
            NotificationHistory.setRetentionDays(app, days)
        }
        // Before anything changes: what the app itself held up to 1.3.0, for the one-time move into
        // the settings task.
        args["legacy_prefix"]?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() }?.let { prefix ->
            NotificationHistory.legacy(app).forEach { (name, value) -> ctx.variables.set(prefix + name, value) }
        }
        // An unset variable arrives as it was written (“%Rireki_Font”): that is no font.
        args["font"]?.trim()?.let { NotificationHistory.setIconFont(app, if (it == "-" || it.startsWith("%")) "" else it) }
        NotificationHistory.setTasks(app, args["settings_task"], args["hide_task"])
        args["monitor"]?.trim()?.takeIf { it.isNotEmpty() }?.let { NotificationHistory.setMonitor(app, it.flag()) }
            ?: NotificationHistory.refresh(app)
        return ActionResult.Success
    }
}

/** Delete from the history: everything, the rows of one app (`package`), or of one of its channels. */
class NotifyHistoryClearAction : Action {
    override val id = "notify.history.clear"
    override val category = ActionCategory.NOTIFICATION

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val pkg = args["package"].orEmpty().trim()
        val channel = args["channel"].orEmpty().trim()
        if (pkg.isEmpty() && channel.isNotEmpty()) return ActionResult.Failure("a channel needs its package")
        return if (NotificationHistoryRecorder.clear(ctx.app, pkg, channel)) ActionResult.Success else ActionResult.Failure("the history is not open")
    }
}
