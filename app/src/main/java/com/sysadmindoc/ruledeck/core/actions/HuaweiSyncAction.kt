package com.sysadmindoc.ruledeck.core.actions

import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSay
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSessionMarker
import com.sysadmindoc.ruledeck.core.huawei.of
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSettings
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSyncArgs
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSyncRunner
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * `Sync Huawei Band` — pull the HUAWEI Band 11 Pro's stored history into its own tables.
 *
 * The Hume band's `band.sync` is the model, and the result semantics are copied deliberately:
 * data landed → Success; nothing new → **Success**, because "nothing new" is not a failure; a sync
 * already in flight → **Skip**, which TaskRunner treats as non-failing; anything else → Failure.
 *
 * What is NOT copied is the buffer-pressure readout. `band.sync` publishes `HeadroomHours` and
 * `PressurePct`, both of which divide by a measured buffer depth. This band's depth has never been
 * measured, so those variables would be fabrications. `ObservedDepthHours` is published instead and
 * is a **floor** — the deepest the band has ever actually answered from — and the auto-sync task
 * warns on age rather than on pressure until the depth probe has a week of rows behind it.
 */
class HuaweiSyncAction : Action {
    override val id = "huawei.sync"
    override val category = ActionCategory.SYSTEM

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val db = RuleDeckApp_NoHilt.db
        val prefix = args["prefix"]?.trim()?.ifEmpty { null } ?: "HUAWEI_"
        val store = args["store"]?.trim()?.ifEmpty { null }

        ctx.variables.set("${prefix}Phase", "starting")
        ctx.variables.set("${prefix}Pct", "0")
        ctx.variables.set("${prefix}Records", "0")

        // Read BEFORE anything opens a link: after that the mark belongs to the session now running.
        //
        // A mark still standing means the previous session's close never ran — the process was
        // killed with the band link open. That is the leading explanation for the band holding a
        // stale slot and refusing every later host until it is restarted, and this is the only
        // evidence that can distinguish it from the band dropping the slot on its own: `logcat`
        // rolls within hours and the run log is in a table nothing can read off the phone.
        val unclean = runCatching { HuaweiSessionMarker.takeUnclean(ctx.app) }.getOrNull()
        ctx.variables.set("${prefix}LastSessionUnclean", unclean ?: "")
        if (unclean != null) {
            AppLogger.warn(
                "HuaweiSync",
                "the watch session opened at $unclean never closed — the process was killed holding " +
                    "the link. If the watch is now refusing connections, that is why; restart the watch.",
            )
        }

        // 白い熊's account ID, handed over from 健康の設定; kept in the app's private settings only.
        args["account"]?.trim()?.takeIf { it.isNotEmpty() && !it.startsWith("%") }?.let { HuaweiSettings.setAccountId(ctx.app, it) }
        val address = HuaweiSettings.addressFor(ctx.app, args)
            ?: return ActionResult.Failure(HuaweiSettings.noWatch(ctx.app))
        val timeoutSec = args["timeout_sec"]?.trim()?.toIntOrNull() ?: HuaweiSettings.timeoutSec(ctx.app)
        val maxRecords = args["max_records"]?.trim()?.toIntOrNull() ?: 4096

        val status = runCatching { HuaweiSyncRunner.status(db, address) }.getOrNull()
        val windows = HuaweiSyncArgs.resolve(
            from = HuaweiSyncArgs.parseFrom(args["from"]),
            lastSuccessAtSeconds = status?.lastSuccessAtMillis?.let { it / 1000 },
            overlapMinutes = HuaweiSettings.overlapMinutes(ctx.app),
            nowSeconds = System.currentTimeMillis() / 1000,
            lookbackHours = args["lookback_hours"]?.trim()?.toIntOrNull()
                ?: HuaweiSettings.lookbackHours(ctx.app),
        )

        val outcome = HuaweiSyncRunner.sync(
            context = ctx.app,
            db = db,
            request = HuaweiSyncRunner.Request(
                address = address,
                windows = windows,
                timeoutSec = timeoutSec,
                maxRecords = maxRecords,
                source = "action",
            ),
        )

        // From the DATABASE and on every path — the failed case is exactly the one a Profile needs
        // to be able to reason about.
        publishStatus(ctx, prefix, outcome, address)

        return when (outcome) {
            is HuaweiSyncRunner.Outcome.Ok -> {
                val text = listOfNotNull(outcome.summary, outcome.warning).joinToString(" — ")
                    .let { withUncleanNote(it, unclean) }
                store?.let { ctx.variables.set(it, text) }
                ctx.variables.set("${prefix}Summary", text)
                ctx.variables.set("${prefix}SyncId", outcome.syncId.toString())
                ctx.logger("Huawei sync: $text")
                ActionResult.Success
            }
            is HuaweiSyncRunner.Outcome.Skipped -> {
                val text = withUncleanNote(outcome.reason, unclean)
                store?.let { ctx.variables.set(it, text) }
                ctx.variables.set("${prefix}Summary", text)
                ActionResult.Skip
            }
            is HuaweiSyncRunner.Outcome.Failed -> {
                val text = withUncleanNote(outcome.reason, unclean)
                store?.let { ctx.variables.set(it, text) }
                ctx.variables.set("${prefix}Summary", text)
                ActionResult.Failure(text)
            }
        }
    }

    private suspend fun publishStatus(
        ctx: ActionContext,
        prefix: String,
        outcome: HuaweiSyncRunner.Outcome,
        address: String,
    ) = runCatching {
        val now = System.currentTimeMillis()
        val status = HuaweiSyncRunner.status(RuleDeckApp_NoHilt.db, address)
        ctx.variables.set("${prefix}Ok", (outcome is HuaweiSyncRunner.Outcome.Ok).toString())
        ctx.variables.set("${prefix}AgeHours", status.ageHours(now)?.let { "%.1f".format(it) } ?: "")
        ctx.variables.set("${prefix}LastSuccess", status.lastSuccessAtMillis?.let(::formatMillis) ?: "")
        ctx.variables.set("${prefix}BatteryPct", status.batteryPct?.toString() ?: "")
        ctx.variables.set("${prefix}BatteryAgeHours", status.batteryAgeHours(now)?.let { "%.1f".format(it) } ?: "")
        ctx.variables.set("${prefix}Firmware", status.firmware ?: "")
        // Blank, not "0", when nothing has measured it: "not measured" and "measured as nothing"
        // are different claims and a task condition must be able to tell them apart.
        ctx.variables.set(
            "${prefix}ObservedDepthHours",
            status.observedDepthHours?.let { "%.1f".format(it) } ?: "",
        )
        ctx.variables.set("${prefix}MissingCount", status.lastMissingCount.toString())
        ctx.variables.set("${prefix}SyncCount", status.syncCount.toString())
    }.getOrElse {
        // A status readout must never turn a good sync into a failed task.
        ctx.logger("Huawei sync: could not publish status — ${it.message}")
    }

    private fun formatMillis(millis: Long): String = DateTimeFormatter
        .ofPattern("yyyy-MM-dd HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(millis))

    /**
     * Put the unclean-session note where 白い熊 is already looking.
     *
     * The sync panel's summary line is the one thing photographed every time this goes wrong, so a
     * finding that lands anywhere else is a finding nobody sees. It is appended rather than
     * prepended: the sync's own outcome is still the headline.
     */
    private fun withUncleanNote(text: String, unclean: String?): String =
        if (unclean == null) {
            text
        } else {
            // English, as every task variable is; the sync dialog words the same note in its own
            // language from %HUAWEI_LastSessionUnclean.
            text + HuaweiSay.uncleanSession.of(unclean).en
        }
}
