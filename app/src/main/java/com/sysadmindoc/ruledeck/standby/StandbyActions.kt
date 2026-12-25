package com.sysadmindoc.ruledeck.standby

import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult

/**
 * `standby.config` — hands the settings of 常時表示 to the layer. Every argument is optional: one
 * that is absent, empty or an unset `%variable` keeps the value the layer has. So the project's
 * settings task passes all of them, and its start and stop tasks only `enabled`.
 */
class StandbyConfigAction : Action {
    override val id = "standby.config"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val before = StandbyController.config()
        val next = StandbyConfig.fromArgs(args, before)
        StandbyController.apply(ctx.app, next)
        ctx.logger(
            "Always-on clock: ${if (next.enabled) "on" else "off"}, mode ${next.mode}, shift ${next.shift}, " +
                "reader ${next.reader}" + if (next == before) " (nothing changed)" else "",
        )
        return ActionResult.Success
    }
}

/**
 * `standby.show` — the layer for a few seconds, whatever the screen does: to look at the settings.
 * With `map` = 1 the wear map stands in place of the clock: how much light every area of the screen
 * has received from the layer so far.
 */
class StandbyShowAction : Action {
    override val id = "standby.show"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val seconds = args["seconds"]?.trim()?.toDoubleOrNull()?.toInt()?.takeIf { it > 0 } ?: 8
        val map = args["map"]?.trim()?.lowercase() in setOf("1", "true", "on", "yes")
        StandbyController.show(ctx.app, seconds, map)
        ctx.logger(if (map) "Wear map of the always-on clock shown for $seconds s" else "Always-on clock shown for $seconds s")
        return ActionResult.Success
    }
}

/** `standby.hide` — takes the layer down if it is up; it comes back at the next screen-off while enabled. */
class StandbyHideAction : Action {
    override val id = "standby.hide"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        ctx.logger(if (StandbyController.hide()) "Always-on clock hidden" else "Always-on clock was not up")
        return ActionResult.Success
    }
}
