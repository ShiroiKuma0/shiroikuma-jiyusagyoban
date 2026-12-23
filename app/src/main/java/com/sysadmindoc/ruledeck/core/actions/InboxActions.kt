package com.sysadmindoc.ruledeck.core.actions

import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.ui.inbox.InboxActivity

/**
 * Open 受信箱 — a section of the Org file — in this app's own window: its entries listed, a memo
 * played, a heading or a text edited, an entry deleted. Every change is made by Emacs, which is
 * started in the background for it when it is not running.
 *
 * - `view`: `rows` (one line per entry, one of them open — the default) or `outline` (as Org draws it).
 * - `heading`: the section; empty is 受信箱.
 * - `file`: the Org file; empty is Emacs's own notes file.
 * - `token`: only when Emacs asks for one.
 */
class OrgInboxAction : Action {
    override val id = "org.inbox"
    override val category = ActionCategory.APP

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        // An unset variable arrives as it was written (“%Om_OrgFile”): that is no value.
        fun arg(name: String) = args[name].orEmpty().trim().takeUnless { it.startsWith("%") }.orEmpty()
        val view = when (arg("view").lowercase()) {
            "", InboxActivity.VIEW_ROWS -> InboxActivity.VIEW_ROWS
            InboxActivity.VIEW_OUTLINE -> InboxActivity.VIEW_OUTLINE
            else -> return ActionResult.Failure("view is rows or outline")
        }
        ctx.app.startActivity(InboxActivity.intent(ctx.app, view, arg("heading"), arg("file"), arg("token")))
        return ActionResult.Success
    }
}
