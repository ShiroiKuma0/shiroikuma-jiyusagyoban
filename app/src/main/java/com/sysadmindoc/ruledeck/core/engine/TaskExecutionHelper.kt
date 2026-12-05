package com.sysadmindoc.ruledeck.core.engine

import android.content.Context
import com.sysadmindoc.ruledeck.core.capabilities.AutomationSensitivityRegistry
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.core.model.RunLogEntry
import com.sysadmindoc.ruledeck.core.model.ProfileOverflowPolicy
import com.sysadmindoc.ruledeck.core.storage.FallbackTaskSettings
import com.sysadmindoc.ruledeck.core.model.Task
import com.sysadmindoc.ruledeck.core.platform.AudioForegroundServiceEligibility
import com.sysadmindoc.ruledeck.core.platform.AudioRuntimeEligibility
import com.sysadmindoc.ruledeck.core.storage.AppDatabase
import com.sysadmindoc.ruledeck.core.storage.TaskEntity
import com.sysadmindoc.ruledeck.core.storage.RuntimeVariableSeed
import com.sysadmindoc.ruledeck.core.storage.RuntimeVariableValue
import com.sysadmindoc.ruledeck.core.storage.VariableRepository
import com.sysadmindoc.ruledeck.core.storage.toEntity
import com.sysadmindoc.ruledeck.core.text.countOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.withContext

data class TaskExecutionResult(
    val report: TaskRunReport,
    val logInserted: Boolean,
    val skippedReason: String? = null,
)

suspend fun executeAndLogTask(
    appContext: Context,
    db: AppDatabase,
    task: Task,
    source: String,
    metadata: List<String> = emptyList(),
    initialVariables: Map<String, String> = emptyMap(),
    visibleActivity: Boolean = false,
    audioForegroundService: AudioForegroundServiceEligibility = AudioForegroundServiceEligibility.NONE,
    eventLocals: Map<String, String> = emptyMap(),
    logTag: String = TAG,
    admissionController: ExecutionAdmissionController = ExecutionAdmissionController.Default,
    profileId: Long? = null,
    /** The profile's own active/burst overrides, when it sets any; null falls back to the global limits. */
    profileLimits: ExecutionAdmissionProfileLimits? = null,
    /** Whether a rejected run leaves a visible run-log entry (LOG) or is dropped quietly (SILENT). */
    overflowPolicy: ProfileOverflowPolicy = ProfileOverflowPolicy.LOG,
    /** The profile's own recovery task, tried before the global one. */
    profileFallbackTaskId: Long? = null,
    /**
     * False inside a fallback run, so a failing recovery task cannot trigger its own recovery. One
     * level is the whole contract — recursion here would turn one broken task into a loop.
     */
    allowFallback: Boolean = true,
    execution: ExecutionEnvelope = ExecutionEnvelope.create(task, source, profileId = profileId),
    /**
     * Called once the task starts: past admission, the journal and the collision policy, before
     * its first action. A run skipped at any of those never calls it.
     */
    onAdmitted: () -> Unit = {},
): TaskExecutionResult {
    // One wakelock holder per outermost run: a task this run calls inherits it, and it is given
    // back when the outermost run ends, however it ends. Nothing is held unless a step asks.
    val inheritedAwake = currentCoroutineContext()[RunAwake]
    val runAwake = inheritedAwake ?: RunAwake()
    return try {
        withContext(Dispatchers.IO + runAwake) { executeAndLogTaskBody(
            appContext = appContext,
            db = db,
            task = task,
            source = source,
            metadata = metadata,
            initialVariables = initialVariables,
            visibleActivity = visibleActivity,
            audioForegroundService = audioForegroundService,
            eventLocals = eventLocals,
            logTag = logTag,
            admissionController = admissionController,
            profileId = profileId,
            profileLimits = profileLimits,
            overflowPolicy = overflowPolicy,
            profileFallbackTaskId = profileFallbackTaskId,
            allowFallback = allowFallback,
            execution = execution,
            onAdmitted = onAdmitted,
        ) }
    } finally {
        if (inheritedAwake == null) runAwake.release()
    }
}

private suspend fun executeAndLogTaskBody(
    appContext: Context,
    db: AppDatabase,
    task: Task,
    source: String,
    metadata: List<String> = emptyList(),
    initialVariables: Map<String, String> = emptyMap(),
    visibleActivity: Boolean = false,
    audioForegroundService: AudioForegroundServiceEligibility = AudioForegroundServiceEligibility.NONE,
    eventLocals: Map<String, String> = emptyMap(),
    logTag: String = TAG,
    admissionController: ExecutionAdmissionController = ExecutionAdmissionController.Default,
    profileId: Long? = null,
    /** The profile's own active/burst overrides, when it sets any; null falls back to the global limits. */
    profileLimits: ExecutionAdmissionProfileLimits? = null,
    /** Whether a rejected run leaves a visible run-log entry (LOG) or is dropped quietly (SILENT). */
    overflowPolicy: ProfileOverflowPolicy = ProfileOverflowPolicy.LOG,
    /** The profile's own recovery task, tried before the global one. */
    profileFallbackTaskId: Long? = null,
    /**
     * False inside a fallback run, so a failing recovery task cannot trigger its own recovery. One
     * level is the whole contract — recursion here would turn one broken task into a loop.
     */
    allowFallback: Boolean = true,
    execution: ExecutionEnvelope = ExecutionEnvelope.create(task, source, profileId = profileId),
    /**
     * Called once the task starts: past admission, the journal and the collision policy, before
     * its first action. A run skipped at any of those never calls it.
     */
    onAdmitted: () -> Unit = {},
): TaskExecutionResult = withContext(currentCoroutineContext()) {
    RunTrace.attach(appContext)
    // A run started by a notification names WHICH one: app, channel, standing or not. Never its
    // title or text — the trace is a file on shared storage, and those are private. Without this the
    // question "what made the message tone play at 01:20?" (2026-12-06) had no answer in the trace.
    val notification = (eventLocals["NOTIF_PACKAGE"] ?: initialVariables["NOTIF_PACKAGE"])?.takeIf { it.isNotEmpty() }?.let { pkg ->
        val channel = eventLocals["NOTIF_CHANNEL"] ?: initialVariables["NOTIF_CHANNEL"].orEmpty()
        val ongoing = eventLocals["NOTIF_ONGOING"] ?: initialVariables["NOTIF_ONGOING"].orEmpty()
        " notification=$pkg channel=${channel.ifEmpty { "-" }}${if (ongoing == "true") " ongoing" else ""}"
    }.orEmpty()
    RunTrace.line("trigger '${task.name}' #${task.id} source=$source profile=${profileId ?: "-"}$notification")
    // Switched off in the editor. Checked HERE, at the one place every run funnels through, so a
    // profile, a widget, `task.run`, a shortcut and the adb bridge all obey it — a gate that only
    // covered the profile path would be a switch that quietly does nothing when pressed elsewhere.
    //
    // It leaves a run-log row rather than vanishing: the whole point of the flag is that the task
    // still exists and is expected to be found later, and "it did not run and nothing said so" is
    // the failure this app has been bitten by more than once.
    if (!task.enabled) {
        val reason = "Task is disabled."
        val inserted = logSkippedRun(db, task, source, reason, metadata)
        return@withContext TaskExecutionResult(
            report = collisionSkippedReport(task, reason),
            logInserted = inserted,
        )
    }
    val admission = admissionController.tryAcquire(profileId, profileLimits)
    if (!admission.accepted) {
        val reason = admission.reason ?: "Execution admission rejected this run."
        RunTrace.line("REFUSED '${task.name}' #${task.id} profile=${profileId ?: "-"}: $reason")
        // SILENT is for a profile that is *expected* to overflow — a fast pulse whose rejected runs
        // are noise rather than news. It suppresses the row, not the rejection itself.
        val inserted = if (overflowPolicy == ProfileOverflowPolicy.SILENT) {
            false
        } else {
            // A HELD row rather than a plain skipped one: it carries enough of the trigger to run the
            // work later, so a run refused by a burst limit is a postponement the user can act on
            // instead of a loss they can only read about.
            logHeldRun(
                db = db,
                task = task,
                source = source,
                reason = reason,
                metadata = metadata,
                profileId = profileId,
                initialVariables = initialVariables + eventLocals,
                policy = admission.rejection?.kind?.name ?: "ADMISSION",
            )
        }
        return@withContext TaskExecutionResult(
            report = collisionSkippedReport(task, reason),
            logInserted = inserted,
            skippedReason = reason,
        )
    }
    val admissionLease = requireNotNull(admission.lease)
    try {
    // Run the whole task off the caller's thread. Manual runs (ViewModel), widget/shortcut, and
    // notification-action paths call this from the main thread; without this hop, blocking actions
    // (HTTP, file, ping) would throw NetworkOnMainThreadException and fail silently.
    //
    // Fork: globals are durable through the DB-backed PersistentGlobalScope (every global set commits
    // live, per project bucket), so upstream's hydrate/seed + post-run snapshot-commit machinery is
    // not used — a whole-namespace snapshot commit would collapse the per-project buckets.
    val variables = VariableStore(com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope, task.projectId)
    initialVariables.forEach { (name, value) -> variables.set(name, value) }
    // Force-local so this invocation's event snapshot shadows the (possibly since-overwritten) super-global.
    eventLocals.forEach { (name, value) -> variables.setLocal(name, value) }
    val audioEligibility = AudioRuntimeEligibility(
        appVisible = visibleActivity,
        foregroundService = audioForegroundService,
    )
    val ctx = ActionContext(
        app = appContext,
        variables = variables,
        audioEligibility = audioEligibility,
    ) { msg -> AppLogger.info(logTag, msg) }
    val collisionCoordinator = TaskCollisionCoordinator.Default
    var executionId: Long? = null
    val collisionOutcome = try {
        collisionCoordinator.execute(task) {
            onAdmitted()
            // Publish only admitted work. A WAIT invocation is not shown as active until it owns
            // the task slot, and ABORT_NEW never flashes a run that will immediately be skipped.
            val admittedExecutionId = ActiveExecutionRegistry.register(
                taskId = task.id,
                taskName = task.name,
                source = source,
                job = currentCoroutineContext()[Job],
                startedAtMs = System.currentTimeMillis(),
            )
            executionId = admittedExecutionId
            try {
                val runner = TaskRunner(
                    ctx,
                    resolveTask = dbSubTaskResolver(db),
                    onStep = { index, label -> ActiveExecutionRegistry.reportStep(admittedExecutionId, index, label) },
                    collisionCoordinator = collisionCoordinator,
                    executionChain = setOf(task.id).filterTo(linkedSetOf()) { it > 0L },
                    projectNameResolver = { pid -> pid?.let { db.projectDao().getById(it)?.name } },
                )
                // Fork: RunningTasks is the funnel the Monitor's "Live now" list and the shutdown
                // report read, so every admitted run registers in both inventories.
                RunningTasks.track(task.id, task.name, source) { runner.run(task) }
            } finally {
                ActiveExecutionRegistry.unregister(admittedExecutionId)
            }
        }
    } catch (cancellation: CancellationException) {
        // withContext(NonCancellable): the surrounding scope is already cancelled, so an ordinary
        // suspending write here would be dropped and the run would vanish without a trace.
        withContext(NonCancellable) {
            executionId?.let(ActiveExecutionRegistry::unregister)
            insertRunLog(
                db,
                RunLogEntry(
                    taskId = task.id,
                    taskName = task.name,
                    timestamp = System.currentTimeMillis(),
                    durationMs = 0,
                    success = false,
                    message = cancelledRunLogMessage(
                        source = source,
                        reason = cancellation.message ?: ActiveExecutionRegistry.CANCELLED_BY_USER,
                        metadata = metadata,
                    ),
                    source = RunLogSource.classify(source).key,
                    sourceLabel = RunLogSource.classify(source).label,
                ),
            )
        }
        throw cancellation
    }
    val report = when (collisionOutcome) {
        is TaskCollisionOutcome.Executed -> collisionOutcome.value
        is TaskCollisionOutcome.Skipped -> {
            val inserted = logSkippedRun(
                db = db,
                task = task,
                source = source,
                reason = collisionOutcome.reason,
                metadata = metadata,
            )
            return@withContext TaskExecutionResult(
                report = collisionSkippedReport(task, collisionOutcome.reason),
                logInserted = inserted,
                skippedReason = collisionOutcome.reason,
            )
        }
    }
    AppLogger.info(logTag, "Task ${report.taskName} completed: ${report.success} (${report.durationMs}ms)")
    maybeQueueFreezeBubble(appContext, task, variables)
    // A run that failed with a nameable error gets one recovery attempt. The lease is released first:
    // a profile capped at one active run would otherwise refuse the very task meant to diagnose it.
    val fallback = if (allowFallback && !report.success && report.structuredError != null) {
        admissionLease.release()
        runFallbackTask(
            appContext = appContext,
            db = db,
            failedTask = task,
            error = requireNotNull(report.structuredError),
            profileFallbackTaskId = profileFallbackTaskId,
            admissionController = admissionController,
            profileId = profileId,
            profileLimits = profileLimits,
            overflowPolicy = overflowPolicy,
            visibleActivity = visibleActivity,
            audioForegroundService = audioForegroundService,
            logTag = logTag,
        )
    } else {
        null
    }
    val classified = RunLogSource.classify(source)
    val riskMetadata = taskPowerRunLogMetadata(task)
    val fallbackMetadata = fallback?.let {
        listOf(
            "Fallback task: ${it.taskName} (${it.source})",
            "Fallback result: ${if (it.success) "succeeded" else "failed"}",
        ) + (it.reason?.let { reason -> listOf("Fallback reason: ${reason.take(256)}") } ?: emptyList())
    } ?: emptyList()
    val logEntry = RunLogEntry(
        taskId = task.id,
        taskName = task.name,
        timestamp = report.startedAt,
        durationMs = report.durationMs,
        success = report.success,
        message = runLogMessage(
            source = source,
            metadata = riskMetadata + metadata + fallbackMetadata,
            traces = report.traces,
        ),
        source = classified.key,
        sourceLabel = classified.label,
    )
    val inserted = insertRunLog(db, logEntry)
    TaskExecutionResult(report, inserted)
    } finally {
        admissionLease.release()
    }
}

/** What a recovery attempt did, folded into the failed run's own log entry. */
private data class FallbackExecutionResult(
    val taskId: Long,
    val taskName: String,
    val source: String,
    val success: Boolean,
    val reason: String? = null,
)

private data class FallbackTaskSelection(val task: Task, val source: String)

/**
 * Runs the recovery task for a failed run, if one is configured and usable.
 *
 * The profile's own fallback wins over the global one, and a task never falls back to ITSELF — that
 * would re-run the thing that just failed, with its own failure as input.
 */
private suspend fun runFallbackTask(
    appContext: Context,
    db: AppDatabase,
    failedTask: Task,
    error: StructuredFailure,
    profileFallbackTaskId: Long?,
    admissionController: ExecutionAdmissionController,
    profileId: Long?,
    profileLimits: ExecutionAdmissionProfileLimits?,
    overflowPolicy: ProfileOverflowPolicy,
    visibleActivity: Boolean,
    audioForegroundService: AudioForegroundServiceEligibility,
    logTag: String,
): FallbackExecutionResult? {
    val selection = selectFallbackTask(
        db = db,
        failedTask = failedTask,
        profileFallbackTaskId = profileFallbackTaskId,
        globalFallbackTaskId = runCatching { FallbackTaskSettings(appContext).loadTaskId() }.getOrNull(),
    ) ?: return null
    val fallbackSource = "Fallback: ${selection.task.name}"
    return try {
        val result = executeAndLogTask(
            appContext = appContext,
            db = db,
            task = selection.task,
            source = fallbackSource,
            metadata = listOf(
                "Fallback source: ${selection.source}",
                "Original task: ${failedTask.name} (${failedTask.id})",
            ),
            // The failure arrives as ordinary task-local variables, so the recovery task can branch
            // on what broke without parsing a log line.
            initialVariables = error.toFailureVariables(),
            visibleActivity = visibleActivity,
            audioForegroundService = audioForegroundService,
            logTag = logTag,
            admissionController = admissionController,
            profileId = profileId,
            profileLimits = profileLimits,
            overflowPolicy = overflowPolicy,
            allowFallback = false,
        )
        FallbackExecutionResult(
            taskId = selection.task.id,
            taskName = selection.task.name,
            source = selection.source,
            success = result.report.success,
            reason = result.skippedReason ?: result.report.structuredError?.message,
        )
    } catch (cancellation: CancellationException) {
        throw cancellation
    } catch (failure: Exception) {
        FallbackExecutionResult(
            taskId = selection.task.id,
            taskName = selection.task.name,
            source = selection.source,
            success = false,
            reason = failure.message ?: "Fallback task failed before it could run.",
        )
    }
}

/**
 * The recovery tasks to try, in order, for a task that just failed.
 *
 * Pure, and separate from the lookup, so the rule is testable without a database: the profile's own
 * choice outranks the global one, the same id is not tried twice under two names, and a task is never
 * its own recovery — that would re-run the thing that just failed, handed its own failure as input.
 */
internal fun fallbackCandidateIds(
    profileFallbackTaskId: Long?,
    globalFallbackTaskId: Long?,
    failedTaskId: Long,
): List<Pair<Long, String>> = listOfNotNull(
    profileFallbackTaskId?.takeIf { it > 0L }?.let { it to "profile" },
    globalFallbackTaskId?.takeIf { it > 0L }?.let { it to "global" },
).distinctBy { it.first }.filterNot { (id, _) -> id == failedTaskId }

private suspend fun selectFallbackTask(
    db: AppDatabase,
    failedTask: Task,
    profileFallbackTaskId: Long?,
    globalFallbackTaskId: Long?,
): FallbackTaskSelection? {
    for ((id, origin) in fallbackCandidateIds(profileFallbackTaskId, globalFallbackTaskId, failedTask.id)) {
        val task = runCatching { db.taskDao().getById(id)?.toDomain() }.getOrNull()
        if (task != null) return FallbackTaskSelection(task, origin)
    }
    return null
}

private fun collisionSkippedReport(task: Task, reason: String): TaskRunReport {
    val startedAt = System.currentTimeMillis()
    return TaskRunReport(
        taskId = task.id,
        taskName = task.name,
        startedAt = startedAt,
        durationMs = 0,
        results = listOf(ActionResult.Skip),
        traces = listOf(
            ActionExecutionTrace(
                index = 0,
                actionType = "admission",
                label = "collision policy",
                durationMs = 0,
                status = ActionTraceStatus.SKIPPED,
                message = reason,
            ),
        ),
        success = false,
    )
}

internal fun taskPowerRunLogMetadata(task: Task): List<String> {
    val riskPowers = AutomationSensitivityRegistry.summarize(task).powers
        .map { it.name.lowercase().replace('_', ' ') }
    return if (riskPowers.isEmpty()) emptyList() else listOf("Powers: ${riskPowers.joinToString()}")
}

/**
 * Globals whose value changed during a run (added or modified), relative to the run's baseline.
 * Deterministic and order-stable so parallel runs converge on a well-defined last-write-wins result
 * once each commits. Pure for testability.
 */
fun changedGlobals(
    before: Map<String, String>,
    after: Map<String, String>,
    beforeSensitive: Set<String> = emptySet(),
    afterSensitive: Set<String> = emptySet(),
): List<RuntimeVariableValue> =
    after.asSequence()
        .filter { (name, value) -> before[name] != value || (name in beforeSensitive) != (name in afterSensitive) }
        .sortedBy { it.key }
        .map { (name, value) -> RuntimeVariableValue(name, value, isSecret = name in afterSensitive) }
        .toList()

/** Globals the run unset, like an emptied or popped array element. Pure for testability. */
fun removedGlobals(before: Map<String, String>, after: Map<String, String>): List<String> =
    before.keys.filterNot(after::containsKey).sorted()

/**
 * If [task] is freeze-enabled, queue a re-freeze bubble for the app it launches/unfreezes. The package is
 * read from the task's `app.launch` (preferred) or `app.unfreeze` action, expanded against the run's
 * variables; an unresolved (`%var`-still-present) or blank package is skipped.
 */
private suspend fun persistChangedGlobals(
    variableRepository: VariableRepository,
    persistedBaseline: RuntimeVariableSeed,
    before: Map<String, String>,
    after: Map<String, String>,
    beforeSensitive: Set<String>,
    afterSensitive: Set<String>,
    logTag: String,
    projectId: Long = 0L,
    arrays: Set<String> = emptySet(),
): List<String> {
    val changed = changedGlobals(before, after, beforeSensitive, afterSensitive)
    val removed = removedGlobals(before, after)
    if (changed.isEmpty() && removed.isEmpty()) return emptyList()
    val commit = runCatching {
        variableRepository.persistRuntimeAtomically(persistedBaseline, changed, removed, projectId, arrays)
    }.getOrElse { error ->
        AppLogger.error(
            logTag,
            "Failed to persist ${countOf(changed.size + removed.size, "global variable change")} atomically",
            error,
        )
        val secretNames = beforeSensitive + afterSensitive
        return listOf("Global commit failed: ${loggableGlobalNames(changed.map(RuntimeVariableValue::name) + removed, secretNames)}")
    }
    if (commit.conflictedNames.isEmpty()) return emptyList()
    val names = loggableGlobalNames(commit.conflictedNames, beforeSensitive + afterSensitive)
    AppLogger.warn(logTag, "Global commit kept ${countOf(commit.conflictedNames.size, "newer concurrent value")}: $names")
    return listOf("Global write conflict (newer value kept): $names")
}

/**
 * The variable that holds which apps get a freeze bubble — 凍結融解's 01 settings task publishes it.
 *
 * A space-separated package roster, the convention every list of packages in this workspace uses.
 */
private const val FREEZE_ROSTER_VAR = "Toketsu_Bubbles"

/**
 * Whether running [task] should queue a re-freeze bubble.
 *
 * ## Two answers, and why both are still here
 *
 * The roster variable is the real one: 白い熊 asked for the list to be an ordinary setting they can
 * read and edit rather than a database column toggled by a switch (2026-09-13). Once
 * `%Toketsu_Bubbles` exists it decides, alone.
 *
 * The `freezeBubble` column remains the answer **only until then**. A hard switch would mean that
 * installing this build before importing and running the new 01 silently ended every bubble on the
 * phone — the feature would look broken, for a reason nothing on screen could explain. So an unset
 * or unexpanded roster falls back to the flag, and the changeover happens when the setting arrives.
 *
 * Once the roster is set the column is vestigial: still on the entity, still round-tripped through
 * bundles, read by nothing.
 */
private fun wantsFreezeBubble(task: Task, variables: VariableStore): Boolean =
    FreezeRoster.wants(
        roster = variables.expand("%$FREEZE_ROSTER_VAR"),
        pkg = com.sysadmindoc.ruledeck.core.bubbles.FreezeBubbleTarget.packageOf(task.actions) { variables.expand(it) },
        legacyFlag = task.freezeBubble,
    )

/** The decision itself, with no engine around it so it can be tested. */
object FreezeRoster {

    /** The variable 凍結融解's 01 publishes. */
    const val VARIABLE = FREEZE_ROSTER_VAR

    /**
     * Whether a task whose target is [pkg] should queue a bubble.
     *
     * [roster] is the raw expansion of `%Toketsu_Bubbles`: empty or still carrying a `%` means the
     * variable does not exist, which is NOT the same as an empty roster and must not be read as
     * "no app gets a bubble" — see the caller's note on why the flag still answers until then.
     */
    fun wants(roster: String, pkg: String?, legacyFlag: Boolean): Boolean {
        val list = parse(roster) ?: return legacyFlag
        return pkg != null && pkg in list
    }

    /** The roster as packages, or null when the variable is unset. */
    fun parse(roster: String): List<String>? {
        val trimmed = roster.trim()
        if (trimmed.isEmpty() || trimmed.contains('%')) return null
        return trimmed.split(Regex("""\s+""")).map { it.trim() }.filter { it.isNotEmpty() }
    }
}

private fun maybeQueueFreezeBubble(appContext: Context, task: Task, variables: VariableStore) {
    if (!wantsFreezeBubble(task, variables)) return
    // The same rule the `tasks.freezebubbles` picker lists by — kept in one place on purpose.
    // EVERY package the task thaws, not just the first: a launcher that thaws a companion app must
    // re-freeze both, and until this list existed it re-froze one and left the other running.
    val targets = com.sysadmindoc.ruledeck.core.bubbles.FreezeBubbleTarget
        .packagesOf(task.actions) { variables.expand(it) }
    val pkg = targets.firstOrNull() ?: return
    val label = runCatching {
        val pm = appContext.packageManager
        // MATCH_FROZEN: the bubble is queued for an app that is frozen more often than not, and a
        // hidden one has no label at all under plain flags — the task name is a poor second.
        pm.getApplicationLabel(pm.getApplicationInfo(pkg, com.sysadmindoc.ruledeck.core.policy.AppFreeze.MATCH_FROZEN)).toString()
    }.getOrNull()?.takeIf { it.isNotBlank() } ?: task.name
    com.sysadmindoc.ruledeck.core.bubbles.FreezeBubbleStore.enqueue(pkg, label, task.iconPath, targets)
}

/**
 * [names] as the run log and app log show them: a secret global is counted, not named, since its
 * name can be built from a secret, as `%Cache_%Pin` is. Pure for testability.
 */
internal fun loggableGlobalNames(names: Collection<String>, secretNames: Set<String>): String {
    val (hidden, shown) = names.partition { it in secretNames }
    return (shown + listOfNotNull(hidden.size.takeIf { it > 0 }?.let { countOf(it, "hidden name") })).joinToString()
}

/**
 * The app log line for saved secrets that can't be read back, or null when there are none. Counted,
 * not named, for the reason [loggableGlobalNames] gives; the Variables screen marks each one.
 */
internal fun unreadableSecretsNote(names: Set<String>): String? =
    names.size.takeIf { it > 0 }?.let {
        "${countOf(it, "secret variable")} can't be read and ${if (it == 1) "needs" else "need"} to be entered again on the Variables screen"
    }

/**
 * Writes an admission-refused run as a HELD entry: a skipped row that also carries a redacted
 * snapshot of what would have run, so the Run Log can offer to replay it.
 *
 * The payload goes through HeldExecutionPayloadCodec, which caps its size and redacts anything whose
 * name or value looks like a credential — a held row is durable and readable, so it must not become
 * the place a token comes to rest.
 */
suspend fun logHeldRun(
    db: AppDatabase,
    task: Task,
    source: String,
    reason: String,
    metadata: List<String>,
    profileId: Long?,
    initialVariables: Map<String, String>,
    policy: String,
): Boolean {
    val classified = RunLogSource.classify(source)
    val payload = runCatching {
        HeldExecutionPayloadCodec.encode(
            HeldExecutionPayload(
                taskId = task.id,
                taskName = task.name,
                source = source,
                profileId = profileId,
                metadata = metadata,
                initialVariables = initialVariables,
            ),
        )
    }.onFailure { AppLogger.error(TAG, "Could not encode held payload for task ${task.id}", it) }
        .getOrNull()
    return insertRunLog(
        db,
        RunLogEntry(
            taskId = task.id,
            taskName = task.name,
            timestamp = System.currentTimeMillis(),
            durationMs = 0,
            success = false,
            message = runLogMessage(source = source, metadata = metadata + listOf("Skipped: $reason"), traces = emptyList()),
            source = classified.key,
            sourceLabel = classified.label,
            // Only a row that actually carries a payload is offered for replay; without one there is
            // nothing to re-run, and a Replay button that cannot work is worse than none.
            held = payload != null,
            heldPayload = payload,
            heldPolicy = policy,
        ),
    )
}

suspend fun logSkippedRun(
    db: AppDatabase,
    task: Task,
    source: String,
    reason: String,
    metadata: List<String> = emptyList(),
): Boolean {
    val classified = RunLogSource.classify(source)
    return insertRunLog(
        db,
        RunLogEntry(
            taskId = task.id,
            taskName = task.name,
            durationMs = 0,
            success = false,
            message = skippedRunLogMessage(
                source = source,
                reason = reason,
                metadata = metadata,
            ),
            source = classified.key,
            sourceLabel = classified.label,
        ),
    )
}

/** Fail-closed decode: a corrupt stored task resolves to `null` instead of an empty action list. */
private fun TaskEntity.decodedOrNull(ref: String): Task? {
    val result = toDomainDecodeResult()
    val issue = result.issue
    if (issue != null) {
        AppLogger.error(TAG, "Task '$ref' (id=$id) is corrupt: ${issue.message}")
        return null
    }
    return result.value
}

/**
 * Resolve a task reference NAME-first (the id is only a legacy fallback), scoped to [projectId] when
 * given — a `(project, name)` match wins, then any-project name match (deterministic: lowest position
 * then id), then the numeric id. Used by scene elements (tap / long-press / gesture) so a link survives
 * re-imports that re-id the task and disambiguates same-name tasks across projects. Mirrors the scene
 * resolver in SceneActions.
 */
suspend fun resolveTaskByName(db: AppDatabase, ref: String, projectId: Long?): Task? {
    if (ref.isBlank()) return null
    val all = db.taskDao().getAll()
    if (projectId != null) {
        all.firstOrNull { (it.projectId ?: 0L) == projectId && it.name.equals(ref, ignoreCase = true) }
            ?.let { return it.decodedOrNull(ref) }
    }
    all.filter { it.name.equals(ref, ignoreCase = true) }
        .minByOrNull { it.position.toLong() * 10_000_000L + it.id }
        ?.let { return it.decodedOrNull(ref) }
    return ref.toLongOrNull()?.let { id -> all.firstOrNull { it.id == id }?.decodedOrNull(ref) }
}

/**
 * Resolves a sub-task by NAME first (exact, then case-insensitive); the numeric id is only a legacy
 * fallback. Used by `task.run` — matches the name-first resolution scenes use, so re-imports that re-id
 * a task don't strand callers that reference it. Corrupt tasks (whose stored payload fails to decode)
 * resolve to `null` so `task.run` fails closed instead of silently running an empty action list.
 */
fun dbSubTaskResolver(db: AppDatabase): SubTaskResolver = resolver@{ ref ->
    db.taskDao().getByName(ref)?.let { return@resolver it.decodedOrNull(ref) }
    db.taskDao().getAll().firstOrNull { it.name.equals(ref, ignoreCase = true) }?.let { return@resolver it.decodedOrNull(ref) }
    ref.toLongOrNull()?.let { db.taskDao().getById(it) }?.decodedOrNull(ref)
}

suspend fun insertRunLog(db: AppDatabase, entry: RunLogEntry): Boolean =
    runCatching { db.runLogDao().insert(entry.toEntity()) }
        .onFailure { e -> AppLogger.error(TAG, "Failed to write run log for task ${entry.taskId}", e) }
        .isSuccess

private const val TAG = "RuleDeck"
