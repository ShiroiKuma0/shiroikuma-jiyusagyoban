package com.sysadmindoc.ruledeck.core.actions

import com.opentasker.core.accessibility.ShiroiKumaAccessibilityService
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult

/**
 * `Find on screen` — where a control or a window of another app is, without touching it.
 *
 * The sister of [UiClickAction]: the same search by the words on a control, but the answer is its
 * place in screen pixels, so that a task can put a scene beside it (`Show Scene` with `x` / `y`).
 * Built for 自動改名's send button, which stands to the right of the system's screenshot thumbnail —
 * and that thumbnail is somewhere else in each of the Mate XT's fold states.
 *
 * - `text` given: the first control whose label is one of the comma-separated alternatives.
 * - `text` empty, `package` given: the first window of that app — which also answers “is that app
 *   showing a window right now?” (a scrolling screenshot in progress).
 * - `windows`: a variable that receives every window the service can see, one per line, as
 *   `package|type|title|left,top,right,bottom` — for finding out what a screen is made of.
 *
 * Not finding it is an answer, not a failure: `%<prefix>_found` is `false` and the task goes on.
 * Only a missing accessibility service fails the step.
 */
class UiFindAction : Action {
    override val id = "ui.find"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val candidates = args["text"].orEmpty().split(',').map { it.trim() }.filter { it.isNotEmpty() }
        val pkg = args["package"]?.trim()?.ifEmpty { null }
        val timeout = args["timeout"]?.trim()?.toLongOrNull()?.coerceIn(0, 30_000) ?: 0
        val prefix = args["prefix"]?.trim()?.ifEmpty { null } ?: "ui"
        val windowsVar = args["windows"]?.trim()?.removePrefix("%")?.ifEmpty { null }
        if (candidates.isEmpty() && pkg == null && windowsVar == null) {
            return ActionResult.Failure("nothing to look for — give a label, a package, or a variable for the window list")
        }
        if (!ShiroiKumaAccessibilityService.isConnected) {
            return ActionResult.Failure("the accessibility service is not running — finding something on screen needs it")
        }

        val (found, windows) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            val hit = if (candidates.isEmpty() && pkg == null) null
            else ShiroiKumaAccessibilityService.find(candidates, pkg, timeout)
            hit to (if (windowsVar != null) ShiroiKumaAccessibilityService.windowList() else emptyList())
        }
        windowsVar?.let { ctx.variables.set(it, windows.joinToString("\n")) }

        fun put(name: String, value: Any) = ctx.variables.set("${prefix}_$name", value.toString())
        put("found", found != null)
        put("text", found?.label.orEmpty())
        put("package", found?.packageName.orEmpty())
        val b = found?.bounds
        put("left", b?.left ?: "")
        put("top", b?.top ?: "")
        put("right", b?.right ?: "")
        put("bottom", b?.bottom ?: "")
        put("width", b?.width() ?: "")
        put("height", b?.height() ?: "")
        ctx.logger(
            if (found != null) "Find on screen: ${found.label.ifEmpty { "window" }} of ${found.packageName} at ${found.bounds.toShortString()}"
            else "Find on screen: nothing" + (if (windowsVar != null) ", ${windows.size} windows listed" else ""),
        )
        return ActionResult.Success
    }
}
