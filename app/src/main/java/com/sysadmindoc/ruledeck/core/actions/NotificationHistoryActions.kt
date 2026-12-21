package com.sysadmindoc.ruledeck.core.actions

import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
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
