package com.sysadmindoc.ruledeck.core.engine

import com.sysadmindoc.ruledeck.core.capabilities.AutomationSensitivityRegistry
import com.sysadmindoc.ruledeck.core.capabilities.ActionCapabilityRegistry
import com.sysadmindoc.ruledeck.core.actions.ActionArgumentSensitivity
import com.sysadmindoc.ruledeck.core.capabilities.CapabilityPrompt
import com.sysadmindoc.ruledeck.core.capabilities.CapabilityState
import com.sysadmindoc.ruledeck.core.diagnostics.ExportRedactionPolicy
import com.opentasker.core.dialog.DialogActivity
import com.sysadmindoc.ruledeck.core.expressions.InertTemplateText
import com.sysadmindoc.ruledeck.core.expressions.TemplateExpansionTrace
import com.sysadmindoc.ruledeck.core.expressions.TemplateExpressionEngine
import com.sysadmindoc.ruledeck.core.engine.variables.BuiltInVariables
import com.sysadmindoc.ruledeck.core.model.ActionSpec
import com.sysadmindoc.ruledeck.core.model.Task
import com.sysadmindoc.ruledeck.core.model.VariableNamePolicy
import com.sysadmindoc.ruledeck.core.text.countOf
import com.sysadmindoc.ruledeck.i18n.tr
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withTimeoutOrNull

/** Resolves a sub-task by id or name for the `task.run` action. */
typealias SubTaskResolver = suspend (ref: String) -> Task?

/**
 * Executes a Task's action list with flow control and variable expansion.
 *
 * When a [resolveTask] resolver is supplied, the `task.run` action can execute another task as a
 * reusable sub-task, sharing this task's variable store so inputs flow in and global outputs flow
 * out. Recursion is bounded by [MAX_SUBTASK_DEPTH] to prevent infinite call chains.
 */
class TaskRunner(
    private val ctx: ActionContext,
    private val templateExpressionEngine: TemplateExpressionEngine = TemplateExpressionEngine(),
    private val resolveTask: SubTaskResolver? = null,
    private val depth: Int = 0,
    /**
     * Reports the step about to run so an in-flight execution can say what it is doing. Nested
     * sub-task runners inherit it, so a run stuck inside a sub-task still names the real step.
     */
    private val onStep: ((index: Int, label: String) -> Unit)? = null,
    private val collisionCoordinator: TaskCollisionCoordinator? = null,
    private val executionChain: Set<Long> = emptySet(),
    private val originatingProfileId: Long? = null,
    private val originatingProfileName: String? = null,
    /** Injectable clock for deterministic scenario tests; production uses wall-clock time. */
    private val now: () -> Long = System::currentTimeMillis,
    /** Resolves a projectId → project name, for the permission-block dialog. Null → "Unfiled". */
    private val projectNameResolver: (suspend (Long?) -> String?)? = null,
) {
    /** A live `flow.foreach` iteration in progress. */
    private class LoopFrame(
        val foreachIndex: Int,
        val items: List<String>,
        val itemVar: String,
        val sensitive: Boolean,
        var index: Int,
    )

    private enum class TryPhase { BODY, CATCH }

    private class TryFrame(
        val tryIndex: Int,
        val catchIndex: Int?,
        val endIndex: Int,
        val config: FlowControl.TryConfig,
        val loopDepth: Int,
        var attempt: Int = 1,
        var phase: TryPhase = TryPhase.BODY,
    )

    // ---- Ported from upstream (2026-11-11), sync follow-up of 2026-11-19: Go To, Stop Task, a Stop
    // that hands a value back to the Run Task step that called this task, and For over values. ----

    /** The task this runner is running, for a Go To's labels and a Stop Task that names it. */
    private var runningTask: Task? = null

    /** Set when a Stop Task step names [runningTask], which ends the run like `flow.stop`. */
    private var stopThisRun = false

    /** What a Stop with a value handed back, and whether a secret went into it. */
    internal class ReturnedValue(val text: String, val sensitive: Boolean)

    /** The value the last run's Stop handed back; read by the Run Task step that ran it. */
    internal var returnedValue: ReturnedValue? = null
        private set

    /**
     * Runs [task] and writes every step that failed into the run trace, with the step's own error
     * line. Until 2026-11-29 the trace said only "enter" and "done": a step that failed inside a
     * background run (the tunnel keeper's Termux call at 13:05 that day) left no reason anywhere
     * that can be read from outside the app.
     */
    suspend fun run(task: Task): TaskRunReport = runUntraced(task).also { report ->
        val failed = report.traces.filter {
            it.status == ActionTraceStatus.FAILURE || it.status == ActionTraceStatus.TIMEOUT
        }
        failed.take(MAX_TRACED_FAILURES).forEach { step ->
            RunTrace.line(
                "FAIL '${task.name}' #${task.id} step ${step.index + 1} ${step.actionType}" +
                    (if (report.success) " (run went on)" else "") + ": " +
                    step.message.replace('\n', ' ').take(MAX_TRACED_MESSAGE),
            )
        }
        if (failed.size > MAX_TRACED_FAILURES) {
            RunTrace.line("FAIL '${task.name}' #${task.id} … and ${failed.size - MAX_TRACED_FAILURES} more failed steps")
        }
    }

    private suspend fun runUntraced(task: Task): TaskRunReport {
        runningTask = task
        stopThisRun = false
        returnedValue = null
        // Pre-flight permission gate: if the task uses an action whose special access isn't granted,
        // DON'T run any action — show a modal OK dialog naming the task, project, and missing permission(s).
        val missing = CapabilityState.missingForTask(task, ctx.app)
        if (missing.isNotEmpty()) {
            val preStart = System.currentTimeMillis()
            val project = runCatching { projectNameResolver?.invoke(task.projectId) }.getOrNull() ?: tr("Unfiled")
            // Still blocked, still logged — but don't stack another modal on top of the settings page
            // the user was just sent to. A per-minute profile would otherwise re-raise it immediately.
            if (!CapabilityPrompt.allQuiet(missing.map { it.requirement })) {
                showPermissionBlockDialog(project, task.name, missing)
            }
            val summary = missing.joinToString(", ") { CapabilityState.shortLabel(it.requirement) }
            val failure = ActionResult.Failure("Not run — missing permission(s): $summary")
            return TaskRunReport(
                taskId = task.id,
                taskName = task.name,
                startedAt = preStart,
                durationMs = System.currentTimeMillis() - preStart,
                results = listOf(failure),
                traces = listOf(
                    ActionExecutionTrace(
                        index = 0,
                        actionType = "permission",
                        label = "permission check",
                        durationMs = 0,
                        status = ActionTraceStatus.FAILURE,
                        message = failure.message,
                    ),
                ),
                success = false,
            )
        }

        ctx.variables.pushScope()
        val started = now()
        val results = mutableListOf<ActionResult>()
        val traces = mutableListOf<ActionExecutionTrace>()

        val unknownActionIds = task.actions
            .map(ActionSpec::type)
            .filter { actionId ->
                !AutomationSensitivityRegistry.isKnown(actionId) && ActionRegistry.get(actionId) == null
            }
            .distinct()
            .sorted()
        if (unknownActionIds.isNotEmpty()) {
            ctx.variables.popScope()
            val failure = ActionResult.Failure(
                "task contains unknown unclassified actions: ${unknownActionIds.joinToString()}",
            )
            return TaskRunReport(
                taskId = task.id,
                taskName = task.name,
                startedAt = started,
                durationMs = System.currentTimeMillis() - started,
                results = listOf(failure),
                traces = listOf(
                    ActionExecutionTrace(
                        index = 0,
                        actionType = "preflight",
                        label = "action classification",
                        durationMs = 0,
                        status = ActionTraceStatus.FAILURE,
                        message = failure.message,
                    ),
                ),
                success = false,
            )
        }

        val unsupportedActionIds = task.actions
            .map(ActionSpec::type)
            .filter { actionId ->
                AutomationSensitivityRegistry.isKnown(actionId) &&
                    !ActionCapabilityRegistry.get(actionId).canAdd
            }
            .distinct()
            .sorted()
        if (unsupportedActionIds.isNotEmpty()) {
            ctx.variables.popScope()
            val failure = ActionResult.Failure(
                "task contains unsupported actions: ${unsupportedActionIds.joinToString()}",
            )
            return TaskRunReport(
                taskId = task.id,
                taskName = task.name,
                startedAt = started,
                durationMs = System.currentTimeMillis() - started,
                results = listOf(failure),
                traces = listOf(
                    ActionExecutionTrace(
                        index = 0,
                        actionType = "preflight",
                        label = "action capability",
                        durationMs = 0,
                        status = ActionTraceStatus.FAILURE,
                        message = failure.message,
                    ),
                ),
                success = false,
            )
        }

        val structure = FlowStructure.analyze(task.actions)
        if (structure.error != null) {
            ctx.variables.popScope()
            val failure = ActionResult.Failure("flow control error: ${structure.error}")
            return TaskRunReport(
                taskId = task.id,
                taskName = task.name,
                startedAt = started,
                durationMs = System.currentTimeMillis() - started,
                results = listOf(failure),
                traces = listOf(
                    ActionExecutionTrace(
                        index = 0,
                        actionType = "flow",
                        label = "flow control",
                        durationMs = 0,
                        status = ActionTraceStatus.FAILURE,
                        message = failure.message,
                    ),
                ),
                success = false,
            )
        }

        val loopStack = ArrayDeque<LoopFrame>()
        val tryStack = ArrayDeque<TryFrame>()
        val armedElseIndices = mutableSetOf<Int>()
        val handledFailureIndices = mutableSetOf<Int>()
        var unhandledFailure = false
        // Only the FIRST unhandled failure is kept: it is the one that actually ended the run, and a
        // later one (from a continueOnError action further down) would misname the cause.
        var structuredFailure: StructuredFailure? = null
        fun recordFailure(index: Int, spec: ActionSpec, failure: ActionResult.Failure) {
            if (structuredFailure != null) return
            structuredFailure = failure.structuredError ?: StructuredFailure(
                taskId = task.id,
                taskName = task.name,
                actionId = spec.id,
                actionIndex = index + 1,
                actionType = spec.type,
                message = failure.message,
                attemptCount = 1,
            )
        }
        try {
            var pc = 0
            var steps = 0
            while (pc in task.actions.indices) {
                if (++steps > MAX_FLOW_STEPS) {
                    val failure = ActionResult.Failure("flow step budget ($MAX_FLOW_STEPS) exceeded")
                    results += failure
                    traces += markerTrace(pc, task.actions[pc], failure, ActionTraceStatus.FAILURE)
                    recordFailure(pc, task.actions[pc], failure)
                    unhandledFailure = true
                    break
                }
                val spec = task.actions[pc]
                // Switched off in the editor: walked past, whatever it is.
                //
                // **Including flow control.** 白い熊, 2026-09-10: *"It doesn't have to mean anything
                // — I want to be able to disable any action; the propriety of the full task is then
                // on me."* So this is deliberately not block-aware: disabling a `flow.if` does not
                // disable its block, it removes the test and lets the body run; disabling a
                // `flow.else` lets both branches run. Those are strange tasks, and they are the
                // author's to write.
                //
                // What it CANNOT do is hang or corrupt. [FlowStructure] still analyses every action,
                // disabled ones included, so the pairing never shifts; a `flow.endfor` that arrives
                // without its loop already fails with "flow.endfor without an active loop" and
                // halts; and MAX_FLOW_STEPS bounds anything pathological. The worst case is a task
                // that fails legibly, never one that spins.
                if (!spec.enabled) {
                    val result = ActionResult.Skip
                    results += result
                    traces += markerTrace(pc, spec, result, ActionTraceStatus.SKIPPED, "Disabled")
                    pc++
                    continue
                }
                if (FlowControl.isControl(spec.type)) {
                    val outcome = stepControl(pc, spec, structure, loopStack, tryStack, armedElseIndices)
                    results += outcome.result
                    traces += outcome.trace
                    if (outcome.halt) {
                        (outcome.result as? ActionResult.Failure)?.let {
                            recordFailure(pc, spec, it)
                            unhandledFailure = true
                        }
                        break
                    }
                    pc = outcome.nextPc
                    continue
                }

                onStep?.invoke(pc, spec.label ?: spec.type)
                val (result, trace) = runOne(pc, spec)
                results += result
                traces += trace
                if (result is ActionResult.Failure) {
                    val recoveryPc = recoverFailure(pc, spec, result, structure, loopStack, tryStack)
                    if (recoveryPc != null) {
                        handledFailureIndices += results.lastIndex
                        pc = recoveryPc
                        continue
                    }
                    if (!spec.continueOnError) {
                        recordFailure(pc, spec, result)
                        unhandledFailure = true
                        break
                    }
                }
                if (stopThisRun) break
                pc++
            }
        } finally {
            ctx.variables.popScope()
        }
        return TaskRunReport(
            taskId = task.id,
            taskName = task.name,
            startedAt = started,
            durationMs = now() - started,
            results = results,
            traces = traces,
            success = !unhandledFailure && results.withIndex().all { (index, result) ->
                result !is ActionResult.Failure || index in handledFailureIndices
            },
            structuredError = structuredFailure,
        )
    }

    private class ControlOutcome(
        val result: ActionResult,
        val trace: ActionExecutionTrace,
        val nextPc: Int,
        val halt: Boolean = false,
    )

    private fun stepControl(
        pc: Int,
        spec: ActionSpec,
        structure: FlowStructure,
        loopStack: ArrayDeque<LoopFrame>,
        tryStack: ArrayDeque<TryFrame>,
        armedElseIndices: MutableSet<Int>,
    ): ControlOutcome {
        fun outcome(message: String, nextPc: Int, halt: Boolean = false) = ControlOutcome(
            result = ActionResult.Success,
            trace = markerTrace(pc, spec, ActionResult.Success, ActionTraceStatus.SUCCESS, message),
            nextPc = nextPc,
            halt = halt,
        )

        fun skipped(message: String, nextPc: Int) = ControlOutcome(
            result = ActionResult.Skip,
            trace = markerTrace(pc, spec, ActionResult.Skip, ActionTraceStatus.SKIPPED, message),
            nextPc = nextPc,
        )

        // The generic "Run only if" guard (ActionSpec.condition — what a Tasker <ConditionList>
        // imports to). Non-control actions evaluate it in runOne via shouldRun, but control
        // actions are dispatched here before runOne is ever reached, so each branch with real
        // behavior applies it explicitly. Tasker semantics: an unmet guard skips the action, it
        // never aborts the task. For the block-opening markers (foreach, try) the whole block is
        // the action, so skipping the marker skips its block — falling through into the body
        // would execute it with no active frame and abort at the closing marker. flow.if handles
        // the guard inside its own branch because the importer copies the guard into
        // args["condition"] (both fields equal), and that one expression must not apply twice.
        // The remaining markers are structural or error-path bookkeeping (endif, catch, endtry)
        // and deliberately ignore the guard: skipping them would corrupt block state.
        val guard = spec.condition?.trim()?.takeIf { it.isNotBlank() }
        fun guardMet(): Boolean = guard == null || evaluateConditionString(guard)

        return when (spec.type) {
            FlowControl.IF -> {
                val argCondition = spec.args["condition"]?.trim()?.takeIf { it.isNotBlank() }
                val condition = argCondition ?: guard ?: "true"
                // A guard distinct from the if's own test gates the branch alongside it: both
                // must hold. When the guard IS the test (an imported ConditionList lands in both
                // fields with the same text) it is evaluated once.
                val distinctGuard = guard != null && argCondition != null && guard != argCondition
                val display = if (distinctGuard) "$condition, only if $guard" else condition
                val matched = evaluateConditionString(condition) && (!distinctGuard || guardMet())
                if (matched) {
                    outcome("if ($display) -> true", pc + 1)
                } else {
                    val elseIndex = structure.ifToElse[pc]
                    if (elseIndex != null) {
                        // Land on the else marker itself (not past it) so an "Else If" guard on
                        // that marker can decide whether its branch runs.
                        armedElseIndices += elseIndex
                        outcome("if ($display) -> false", elseIndex)
                    } else {
                        outcome("if ($display) -> false", structure.ifToEndif.getValue(pc) + 1)
                    }
                }
            }
            FlowControl.ELSE -> {
                if (armedElseIndices.remove(pc)) {
                    // Reached from a false if: this marker opens the else branch. A guard here is
                    // Tasker's "Else If" — unmet means the branch is skipped, not run.
                    if (guardMet()) {
                        outcome(if (guard == null) "else" else "else if ($guard) -> true", pc + 1)
                    } else {
                        skipped("else if ($guard) -> false", structure.elseToEndif.getValue(pc) + 1)
                    }
                } else {
                    // Fell in from the end of the taken if branch: exit the block.
                    outcome("else", structure.elseToEndif.getValue(pc) + 1)
                }
            }
            FlowControl.ENDIF -> outcome("endif", pc + 1)
            FlowControl.FOREACH -> if (!guardMet()) {
                skipped("foreach skipped: condition ($guard) -> false", structure.foreachToEndfor.getValue(pc) + 1)
            } else {
                val listName = listOf("list", "in", "array", "items")
                    .firstNotNullOfOrNull { key ->
                        spec.args[key]?.trim()?.takeIf(String::isNotBlank)?.let { raw ->
                            arrayReferenceName(spec.type, key, raw) ?: raw
                        }
                    }
                val itemVar = spec.args["var"]?.trim()?.takeIf { it.isNotBlank() } ?: "item"
                // Values (Tasker's For items: a written list, a range such as 1:5, a whole array) apply
                // only when no array is named.
                val values = spec.args["values"]?.trim()?.takeIf { listName == null && it.isNotBlank() }
                val loop = values?.let { raw ->
                    val templateScope by lazy(LazyThreadSafetyMode.NONE) {
                        ctx.variables.toTemplateScope(ctx.eventVariables, ctx.parameters)
                    }
                    ForItems.resolve(raw, ctx.variables) { piece ->
                        val legacy = ctx.variables.expandTracked(rewriteParamSugar(piece), conditionals = false)
                        if (!legacy.value.contains("{{")) {
                            ForItems.Expanded(legacy.text, secret = legacy.isSecretDerived)
                        } else {
                            val result = templateExpressionEngine.expand(legacy.value, templateScope)
                            ForItems.Expanded(
                                InertTemplateText.restore(result.value),
                                secret = legacy.isSecretDerived || result.traces.any { it.isSecretDerived },
                            )
                        }
                    }
                } ?: ForItems.Resolved(
                    items = listName?.let { ctx.variables.getArrayItems(it) }.orEmpty(),
                    sensitive = listName?.let(ctx.variables::isArraySensitive) == true,
                )
                val source = values ?: listName
                val endfor = structure.foreachToEndfor.getValue(pc)
                if (loop.problem != null) {
                    val failure = ActionResult.Failure(loop.problem)
                    ControlOutcome(failure, markerTrace(pc, spec, failure, ActionTraceStatus.FAILURE), pc + 1, halt = true)
                } else if (loop.items.isEmpty()) {
                    outcome("foreach $source -> 0 items", endfor + 1)
                } else {
                    loopStack.addLast(LoopFrame(pc, loop.items, itemVar, loop.sensitive, 0))
                    ctx.variables.set(itemVar, loop.items[0], sensitive = loop.sensitive)
                    outcome("foreach $source -> ${countOf(loop.items.size, "item")} (1/${loop.items.size})", pc + 1)
                }
            }
            FlowControl.ENDFOR -> {
                val frame = loopStack.lastOrNull()
                if (frame == null || frame.foreachIndex != structure.endforToForeach[pc]) {
                    ControlOutcome(
                        result = ActionResult.Failure("flow.endfor without an active loop"),
                        trace = markerTrace(pc, spec, ActionResult.Failure("flow.endfor without an active loop"), ActionTraceStatus.FAILURE, "flow.endfor without an active loop"),
                        nextPc = pc + 1,
                        halt = true,
                    )
                } else if (!guardMet()) {
                    // Tasker semantics for a skipped End For: no jump back happens, so the loop
                    // exits and execution continues after the marker.
                    loopStack.removeLast()
                    skipped("endfor skipped: condition ($guard) -> false; loop exited", pc + 1)
                } else {
                    frame.index++
                    if (frame.index < frame.items.size) {
                        ctx.variables.set(frame.itemVar, frame.items[frame.index], sensitive = frame.sensitive)
                        outcome("loop ${frame.index + 1}/${frame.items.size}", frame.foreachIndex + 1)
                    } else {
                        loopStack.removeLast()
                        outcome("endfor", pc + 1)
                    }
                }
            }
            FlowControl.TRY -> if (!guardMet()) {
                skipped("try skipped: condition ($guard) -> false", structure.tryToEndtry.getValue(pc) + 1)
            } else {
                val config = FlowControl.parseTryConfig(spec.args)
                    ?: return ControlOutcome(
                        result = ActionResult.Failure("invalid flow.try retry bounds"),
                        trace = markerTrace(pc, spec, ActionResult.Failure("invalid flow.try retry bounds"), ActionTraceStatus.FAILURE, "invalid flow.try retry bounds"),
                        nextPc = pc + 1,
                        halt = true,
                    )
                tryStack.addLast(
                    TryFrame(
                        tryIndex = pc,
                        catchIndex = structure.tryToCatch[pc],
                        endIndex = structure.tryToEndtry.getValue(pc),
                        config = config,
                        loopDepth = loopStack.size,
                    ),
                )
                outcome("try attempt 1/${config.maxAttempts}", pc + 1)
            }
            FlowControl.CATCH -> {
                val frame = tryStack.lastOrNull()
                if (frame == null || frame.catchIndex != pc) {
                    ControlOutcome(
                        result = ActionResult.Failure("flow.catch without an active try"),
                        trace = markerTrace(pc, spec, ActionResult.Failure("flow.catch without an active try"), ActionTraceStatus.FAILURE, "flow.catch without an active try"),
                        nextPc = pc + 1,
                        halt = true,
                    )
                } else if (frame.phase == TryPhase.BODY) {
                    // The try body completed normally; skip the handler and its end marker.
                    tryStack.removeLast()
                    outcome("catch skipped; try succeeded", frame.endIndex + 1)
                } else {
                    ctx.variables.set(FLOW_ERROR_CAUGHT, "true")
                    outcome("catch", pc + 1)
                }
            }
            FlowControl.ENDTRY -> {
                val frame = tryStack.removeLastOrNull()
                if (frame == null || frame.endIndex != pc) {
                    ControlOutcome(
                        result = ActionResult.Failure("flow.endtry without an active try"),
                        trace = markerTrace(pc, spec, ActionResult.Failure("flow.endtry without an active try"), ActionTraceStatus.FAILURE, "flow.endtry without an active try"),
                        nextPc = pc + 1,
                        halt = true,
                    )
                } else {
                    outcome("endtry", pc + 1)
                }
            }
            FlowControl.STOP -> if (!guardMet()) {
                skipped("stop skipped: condition ($guard) -> false", pc + 1)
            } else if (!spec.args["value"].isNullOrBlank()) {
                // Tasker's Return: the value goes back to the Run Task step that called this task, if any.
                val expansion = expandArgs(mapOf("value" to spec.args.getValue("value")))
                val value = expansion.args["value"].orEmpty()
                val sensitive = expansion.isArgumentSensitive("value")
                returnedValue = ReturnedValue(value, sensitive)
                val shown = summarizeArgValue(spec.type, "value", value, forceRedact = sensitive)
                outcome(expansion.redactSecretDerivedValues("stop, returning $shown"), pc + 1, halt = true)
            } else {
                outcome("stop", pc + 1, halt = true)
            }
            FlowControl.GOTO -> if (!guardMet()) {
                skipped("goto skipped: condition ($guard) -> false", pc + 1)
            } else if (!spec.args["to"].isNullOrBlank()) {
                gotoBlock(pc, spec, spec.args.getValue("to").trim(), structure, loopStack, tryStack)
            } else {
                val expansion = expandArgs(spec.args)
                val target = FlowControl.gotoTarget(runningTask?.actions.orEmpty(), expansion.args, spec.args)
                val index = target.index
                // A step number or label read from a secret stays out of the trace and the error.
                if (index == null) {
                    val failure = ActionResult.Failure(expansion.redactSecretDerivedValues(target.error ?: "goto has no target"))
                    ControlOutcome(failure, markerTrace(pc, spec, failure, ActionTraceStatus.FAILURE), pc + 1, halt = true)
                } else {
                    val unopened = leaveBlocksFor(index, structure, loopStack, tryStack)
                    if (unopened != null) {
                        val failure = ActionResult.Failure(
                            expansion.redactSecretDerivedValues("goto step ${index + 1} lands inside the block that opens at step ${unopened + 1}, which isn't running"),
                        )
                        ControlOutcome(failure, markerTrace(pc, spec, failure, ActionTraceStatus.FAILURE), pc + 1, halt = true)
                    } else {
                        outcome(expansion.redactSecretDerivedValues("goto -> step ${index + 1}"), index)
                    }
                }
            }
            else -> outcome(spec.type, pc + 1)
        }
    }

    /**
     * Ends the loops and tries a jump to [index] leaves, along with any block they hold (jumping
     * back onto a For Each restarts that loop). Returns the opening step of a block [index] sits
     * in that isn't running, which a goto can't land in, or null.
     */
    private fun leaveBlocksFor(
        index: Int,
        structure: FlowStructure,
        loopStack: ArrayDeque<LoopFrame>,
        tryStack: ArrayDeque<TryFrame>,
    ): Int? {
        while (loopStack.lastOrNull()?.let { index <= it.foreachIndex || index > structure.foreachToEndfor.getValue(it.foreachIndex) } == true) {
            loopStack.removeLast()
        }
        while (tryStack.lastOrNull()?.let { index <= it.tryIndex || index > it.endIndex } == true) {
            tryStack.removeLast()
        }
        return structure.unopenedBlockAt(index, loopStack.map { it.foreachIndex }, tryStack.map { it.tryIndex })
    }

    /** A goto to the top or out of the For Each it sits in, or to the End If of its If. */
    private fun gotoBlock(
        pc: Int,
        spec: ActionSpec,
        to: String,
        structure: FlowStructure,
        loopStack: ArrayDeque<LoopFrame>,
        tryStack: ArrayDeque<TryFrame>,
    ): ControlOutcome {
        fun fail(message: String): ControlOutcome {
            val failure = ActionResult.Failure(message)
            return ControlOutcome(failure, markerTrace(pc, spec, failure, ActionTraceStatus.FAILURE), pc + 1, halt = true)
        }
        fun go(message: String, nextPc: Int) =
            ControlOutcome(ActionResult.Success, markerTrace(pc, spec, ActionResult.Success, ActionTraceStatus.SUCCESS, message), nextPc)
        fun jump(message: String, index: Int): ControlOutcome {
            val unopened = leaveBlocksFor(index, structure, loopStack, tryStack)
                ?: return go(message, index)
            return fail("goto step ${index + 1} lands inside the block that opens at step ${unopened + 1}, which isn't running")
        }

        if (to == FlowControl.GOTO_IF_END) {
            val open = structure.enclosingIf(pc) ?: return fail("goto end of If: this step isn't inside an If")
            val endif = structure.ifToEndif.getValue(open)
            return jump("goto end of If -> step ${endif + 1}", endif)
        }
        val name = when (to) {
            FlowControl.GOTO_LOOP_TOP -> "top of loop"
            FlowControl.GOTO_LOOP_END -> "out of loop"
            else -> return fail("goto: \"$to\" isn't a place to jump to")
        }
        val open = structure.enclosingLoop(pc) ?: return fail("goto $name: this step isn't inside a For Each")
        val frameAt = loopStack.indexOfLast { it.foreachIndex == open }
        if (frameAt < 0) return fail("goto $name: the For Each at step ${open + 1} isn't running")
        val endfor = structure.foreachToEndfor.getValue(open)
        if (to == FlowControl.GOTO_LOOP_END) return jump("goto out of loop -> after step ${endfor + 1}", endfor + 1)

        // Tasker's "continue": end whatever the loop body opened, then take the next item the way
        // the End For would, without that marker's own condition.
        while (loopStack.size > frameAt + 1) loopStack.removeLast()
        while (tryStack.lastOrNull()?.let { it.tryIndex > open } == true) tryStack.removeLast()
        val frame = loopStack.last()
        frame.index++
        if (frame.index < frame.items.size) {
            ctx.variables.set(frame.itemVar, frame.items[frame.index], sensitive = frame.sensitive)
            return go("goto top of loop -> loop ${frame.index + 1}/${frame.items.size}", open + 1)
        }
        loopStack.removeLast()
        return go("goto top of loop -> loop done", endfor + 1)
    }

    private suspend fun recoverFailure(
        pc: Int,
        spec: ActionSpec,
        failure: ActionResult.Failure,
        structure: FlowStructure,
        loopStack: ArrayDeque<LoopFrame>,
        tryStack: ArrayDeque<TryFrame>,
    ): Int? {
        while (true) {
            val frame = tryStack.asReversed().firstOrNull { candidate ->
                candidate.phase == TryPhase.BODY && pc > candidate.tryIndex && pc < candidate.endIndex
            } ?: return null

            while (tryStack.lastOrNull() !== frame) tryStack.removeLast()
            if (frame.attempt < frame.config.maxAttempts &&
                ActionRegistry.get(spec.type)?.retrySafety == ActionRetrySafety.IDEMPOTENT
            ) {
                setFailureVariables(pc, spec, failure, frame.attempt, retrying = true)
                frame.attempt++
                clearLoopsToDepth(loopStack, frame.loopDepth)
                val waitMs = retryBackoffMs(frame.config.backoffMs, frame.attempt - 1)
                if (waitMs > 0) delay(waitMs)
                return frame.tryIndex + 1
            }

            frame.catchIndex?.let { catchIndex ->
                setFailureVariables(pc, spec, failure, frame.attempt, retrying = false)
                ctx.variables.set(FLOW_ERROR_CAUGHT, "false")
                frame.phase = TryPhase.CATCH
                clearLoopsToDepth(loopStack, frame.loopDepth)
                return catchIndex + 1
            }

            // An uncaught nested failure propagates to the enclosing try block.
            tryStack.removeLast()
        }
    }

    private fun setFailureVariables(
        pc: Int,
        spec: ActionSpec,
        failure: ActionResult.Failure,
        attempt: Int,
        retrying: Boolean,
    ) {
        ctx.variables.set(FLOW_ERROR_MESSAGE, failure.message)
        ctx.variables.set(FLOW_ERROR_ACTION, spec.type)
        ctx.variables.set(FLOW_ERROR_INDEX, (pc + 1).toString())
        ctx.variables.set(FLOW_ERROR_ATTEMPT, attempt.toString())
        ctx.variables.set(FLOW_ERROR_RETRYING, retrying.toString())
    }

    private fun clearLoopsToDepth(loopStack: ArrayDeque<LoopFrame>, depth: Int) {
        while (loopStack.size > depth) loopStack.removeLast()
    }

    private fun markerTrace(
        index: Int,
        spec: ActionSpec,
        result: ActionResult,
        status: ActionTraceStatus,
        message: String = spec.type,
    ): ActionExecutionTrace = ActionExecutionTrace(
        index = index,
        actionType = spec.type,
        label = spec.label ?: spec.type,
        durationMs = 0,
        status = status,
        message = message,
    )

    private suspend fun runOne(index: Int, spec: ActionSpec): Pair<ActionResult, ActionExecutionTrace> {
        val started = now()
        if (!shouldRun(spec)) {
            val result = ActionResult.Skip
            return result to traceFor(index, spec, started, result, ActionArgumentExpansionReport.Empty)
        }

        if (spec.type == SUB_TASK_ACTION_ID) {
            return runSubTask(index, spec, started)
        }

        if (spec.type == STOP_TASK_ACTION_ID) {
            return stopTask(index, spec, started)
        }

        val action = ActionRegistry.get(spec.type)
            ?: ActionResult.Failure("unknown action: ${spec.type}").let { result ->
                return result to traceFor(index, spec, started, result, ActionArgumentExpansionReport.Empty)
            }
        val expansionReport = expandArgs(spec.args, spec.type)
        val timeoutMs = actionTimeoutMs(spec.type)
        val rawResult = try {
            runStepWithinLimit(timeoutMs) {
                ctx.variables.withSensitiveWrites(expansionReport.hasSecretDerivedValues()) {
                    action.run(ctx.forAction(expansionReport.sensitiveArgumentNames()), expansionReport.args)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            ActionResult.Failure("threw: ${e.message}", e)
        }
        val result = if (rawResult is ActionResult.Failure && expansionReport.hasSecretDerivedValues()) {
            // Preserve the real error class/context for debuggability but scrub any secret-derived
            // argument value the action echoed into its message; drop the cause because its message
            // and stack could also embed the secret and a Throwable cannot be redacted in place.
            // Only literal echoes of the raw argument are removed — a secret the action transformed
            // (hashed/encoded/sliced) before failing is not detectable here, so the whole value is
            // over-redacted rather than partially matched, which errs toward non-disclosure.
            ActionResult.Failure(expansionReport.redactSecretDerivedValues(rawResult.message))
        } else {
            rawResult
        }
        return result to traceFor(index, spec, started, result, expansionReport)
    }

    /**
     * Stops every running copy of the task the step names, Tasker's Stop with a task given.
     *
     * Naming the task this step runs in ends this run the way `flow.stop` does and cancels its other
     * runs. Naming a task that called this one, directly or further up, stops that caller and this
     * run with it. Another task's runs are cancelled, and a task running the stopped one as a
     * sub-task sees that step fail. A task that isn't running is not an error.
     */
    private suspend fun stopTask(
        index: Int,
        spec: ActionSpec,
        started: Long,
    ): Pair<ActionResult, ActionExecutionTrace> {
        val expansionReport = expandArgs(spec.args, spec.type)

        fun finish(result: ActionResult): Pair<ActionResult, ActionExecutionTrace> =
            result to traceFor(index, spec, started, result, expansionReport)

        val ref = SUB_TASK_REF_KEYS.firstNotNullOfOrNull { expansionReport.args[it]?.trim()?.takeIf(String::isNotBlank) }
            ?: return finish(ActionResult.Failure("task.stop requires a 'task' (id or name)"))
        val resolver = resolveTask ?: return finish(ActionResult.Failure("stopping a task is not available in this context"))
        val target = resolver(ref) ?: return finish(ActionResult.Failure("task not found: $ref"))
        val running = runningTask
        val reason = "Stopped by a Stop Task step in '${running?.name.orEmpty()}'"
        if (target.id > 0L && target.id == running?.id) {
            // Tasker stops every copy of the task, so the other runs of this one end as well.
            val others = collisionCoordinator?.cancelRunning(target.id, reason, sparing = currentCoroutineContext()[Job]) ?: 0
            if (others > 0) ctx.logger("Stopped '${target.name}'")
            stopThisRun = true
            return finish(ActionResult.Success)
        }
        val coordinator = collisionCoordinator
            ?: return finish(ActionResult.Failure("stopping another task is not available in this context"))
        val stopped = coordinator.cancelRunning(target.id, reason)
        ctx.logger(if (stopped == 0) "'${target.name}' wasn't running" else "Stopped '${target.name}'")
        // Stopping a task that called this one cancelled this run too, so end before another step.
        currentCoroutineContext().ensureActive()
        return finish(ActionResult.Success)
    }

    /** Tasker's %TRUN lists a task run by another one too, for as long as it actually runs. */
    private suspend fun runListed(child: TaskRunner, target: Task): TaskRunReport {
        val running = BuiltInVariables.subTaskStarted(target.name)
        // Its card says Running for the same span (upstream abcd0e47).
        ActiveExecutionRegistry.nestedStarted(target.id)
        try {
            return child.run(target)
        } finally {
            ActiveExecutionRegistry.nestedEnded(target.id)
            BuiltInVariables.subTaskEnded(running)
        }
    }

    private suspend fun runSubTask(
        index: Int,
        spec: ActionSpec,
        started: Long,
    ): Pair<ActionResult, ActionExecutionTrace> {
        val expansionReport = expandArgs(spec.args, spec.type)
        val args = expansionReport.args

        fun fail(message: String): Pair<ActionResult, ActionExecutionTrace> {
            val result = ActionResult.Failure(message)
            return result to traceFor(index, spec, started, result, expansionReport)
        }

        val resolver = resolveTask ?: return fail("sub-tasks are not available in this context")
        if (depth >= MAX_SUBTASK_DEPTH) {
            return fail("sub-task depth limit ($MAX_SUBTASK_DEPTH) exceeded; possible recursion")
        }

        val ref = SUB_TASK_REF_KEYS.firstNotNullOfOrNull { args[it]?.trim()?.takeIf(String::isNotBlank) }
            ?: return fail("task.run requires a 'task' (id or name)")
        val target = resolver(ref) ?: return fail("sub-task not found: $ref")
        if (target.id > 0L && target.id in executionChain) {
            return fail("sub-task '${target.name}' is already active in this execution chain")
        }
        // A disabled task is disabled here too. `task.run` builds its own child runner rather than
        // going back through `executeAndLogTask`, so the gate there does NOT cover it — and this is
        // the path that matters most: 起動完了 ⇨ 起動 calls every project's 71 task this way, so a
        // switch that every OTHER caller obeyed would still be overridden by the one caller 白い熊
        // uses to start everything.
        //
        // A SKIP, not a failure: the caller asked for something the user has switched off, which is
        // an instruction obeyed rather than an error, and it must not abort the task that asked.
        if (!target.enabled) {
            val result = ActionResult.Skip
            return result to traceFor(
                index, spec, started, result, ActionArgumentExpansionReport.Empty,
                "Sub-task '${target.name}' is disabled",
            )
        }

        // Named parameters (param:<name>); values are already expanded in the caller's scope.
        val parameters = buildMap {
            args.forEach { (key, value) ->
                if (key.startsWith(SUB_TASK_PARAM_PREFIX)) put(key.removePrefix(SUB_TASK_PARAM_PREFIX), value)
            }
        }
        val resultsPrefix = args[SUB_TASK_RESULTS_PREFIX_KEY]?.trim().orEmpty()

        // Isolated child: shares globals + arrays, fresh locals, read-only params, its own returns.
        // The child resolves its %MixedCase project-globals against ITS OWN project.
        val childCtx = ActionContext(
            app = ctx.app,
            variables = ctx.variables.childScope(target.projectId),
            eventVariables = emptyMap(),
            parameters = parameters,
            returns = mutableMapOf(),
            logger = ctx.logger,
        )
        val child = TaskRunner(
            ctx = childCtx,
            templateExpressionEngine = templateExpressionEngine,
            resolveTask = resolveTask,
            depth = depth + 1,
            onStep = onStep,
            collisionCoordinator = collisionCoordinator,
            executionChain = executionChain + target.id,
            originatingProfileId = originatingProfileId,
            originatingProfileName = originatingProfileName,
            now = now,
            projectNameResolver = projectNameResolver,
        )
        // Upstream's global last-mile rule: the target task's own collision policy decides whether a
        // nested run starts, waits behind the active one, or is skipped outright. The nested run goes
        // through its own Job (see runNestedUnderItsOwnJob) so a collision on the sub-task can no
        // longer cancel the caller that invoked it.
        // Upstream's return variable (Tasker's Return Value Variable): the caller's variable for what
        // the task's Stop hands back, beside the fork's own `ret:` results. Cleared first when asked,
        // so a task that returns nothing leaves it unset instead of holding an earlier call's value.
        val returnVariable = spec.args[SUB_TASK_RETURN_KEY]?.takeIf(String::isNotBlank)?.let { written ->
            // Written as one `%name`, it names that variable (Tasker's field holds a name, and an
            // import writes it that way); anything else is filled in first, like the fork's other names.
            val asWritten = written.trim().takeIf { SINGLE_PERCENT_NAME.matches(it) }?.removePrefix("%")
            val expanded = asWritten ?: args[SUB_TASK_RETURN_KEY].orEmpty().trim().removePrefix("%")
            expanded.takeIf { RETURN_VARIABLE_NAME.matches(it) } ?: return fail(
                expansionReport.redactSecretDerivedValues(
                    unusableReturnVariable(written, expanded, expansionReport.isArgumentSensitive(SUB_TASK_RETURN_KEY)),
                ),
            )
        }
        if (returnVariable != null && resetsReturnVariable(args)) ctx.variables.clearForTask(returnVariable)

        // Upstream's inputs (Tasker's %par1, %par2): any other argument of the step becomes a local
        // variable of the called task, beside the fork's own `param:` parameters. The fork's tasks
        // carry no such arguments, so this only serves a task that came from Tasker.
        args.forEach { (key, value) ->
            if (key !in SUB_TASK_REF_KEYS && key !in SUB_TASK_SETTING_KEYS &&
                key != SUB_TASK_RESULTS_PREFIX_KEY && !key.startsWith(SUB_TASK_PARAM_PREFIX)
            ) {
                childCtx.variables.set(key, value, sensitive = expansionReport.isArgumentSensitive(key))
            }
        }

        val coordinator = collisionCoordinator
        val report = if (coordinator == null) {
            runListed(child, target)
        } else {
            when (val collision = runNestedUnderItsOwnJob(coordinator, target, child)) {
                is TaskCollisionOutcome.Executed -> collision.value
                is TaskCollisionOutcome.Skipped -> return fail(collision.reason)
            }
        }

        // Surface the sub-task's named results and status back to the caller as variables.
        childCtx.returns.forEach { (name, value) -> ctx.variables.set("$resultsPrefix$name", value) }
        ctx.variables.set("${resultsPrefix}ok", report.success.toString())
        val errorMessage = report.results.firstNotNullOfOrNull { (it as? ActionResult.Failure)?.message } ?: ""
        ctx.variables.set("${resultsPrefix}error", errorMessage)
        val returned = child.returnedValue
        if (report.success && returnVariable != null && returned != null) {
            ctx.variables.set(returnVariable, returned.text, sensitive = returned.sensitive)
        }

        val result = if (report.success) {
            ActionResult.Success
        } else {
            ActionResult.Failure(errorMessage.ifBlank { "sub-task '${target.name}' failed" })
        }
        return result to traceFor(index, spec, started, result, expansionReport)
    }

    /**
     * Runs a sub-task in a coroutine of its own so the collision coordinator registers *it*.
     *
     * The coordinator identifies a running invocation by the current Job. A sub-task used to run
     * directly in the caller's coroutine, so the Job it registered for the sub-task was the
     * caller's whole execution: a later Abort existing run of the sub-task cancelled the caller,
     * which had no collision of its own and was logged as "Replaced by a newer run", and an Abort
     * new run of the sub-task was refused because the caller looked like a run of it.
     *
     * `supervisorScope` keeps that cancellation from reaching the caller, so the sub-task step
     * fails and the caller's own `continueOnError` decides what happens next. A cancellation of
     * the caller itself still propagates, which is what `ensureActive` distinguishes.
     */
    private suspend fun runNestedUnderItsOwnJob(
        coordinator: TaskCollisionCoordinator,
        target: Task,
        child: TaskRunner,
    ): TaskCollisionOutcome<TaskRunReport> = supervisorScope {
        val nested = async { coordinator.execute(target) { runListed(child, target) } }
        try {
            nested.await()
        } catch (cancelled: CancellationException) {
            coroutineContext.ensureActive()
            TaskCollisionOutcome.Skipped(
                cancelled.message ?: "The sub-task was replaced by a newer run.",
            )
        }
    }

    /**
     * Modal OK dialog (via DialogActivity) naming the task, project, and each missing permission.
     *
     * **It does not wait for the answer.** The pre-flight has already decided the task cannot run, so
     * there is nothing an answer could change about this run — and awaiting it held the engine for up
     * to two minutes per blocked task. Measured on 白い熊's phone on 2026-08-08: two tasks failed at
     * `120030ms` and `120022ms`, both of them entirely spent sitting in this dialog.
     *
     * Showing it also quiets the requirement immediately, so a workspace whose tasks fire by the
     * second raises one dialog rather than a stack of them.
     */
    private fun showPermissionBlockDialog(
        project: String,
        taskName: String,
        missing: List<CapabilityState.MissingCapability>,
    ) {
        val lines = missing.joinToString("\n") { m ->
            tr("• %1\$s — needed by: %2\$s", CapabilityState.shortLabel(m.requirement), m.actionTypes.joinToString(", "))
        }
        // A permission whose ordinary "you have not granted it" story is wrong says so instead — see
        // CapabilityState.blockedDetail.
        val details = missing.distinctBy { it.requirement }
            .mapNotNull { CapabilityState.blockedDetail(it.requirement, ctx.app) }
        val advice = details.takeIf { it.isNotEmpty() }?.joinToString("\n\n")
            ?: tr("Grant it below, then run again.")
        val text = tr("Can't run “%1\$s” (project “%2\$s”).\n\nMissing permission(s):\n%3\$s\n\n%4\$s", taskName, project, lines, advice)
        // Only offer a deep-link pill for a permission that actually has a System settings page to open.
        val grantable = missing.distinctBy { it.requirement }
            .filter { CapabilityState.settingsIntent(it.requirement, ctx.app) != null }
        val intent = android.content.Intent(ctx.app, DialogActivity::class.java).apply {
            putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_TEXT)
            putExtra(DialogActivity.EXTRA_TITLE, tr("Permission required"))
            putExtra(DialogActivity.EXTRA_TEXT, text)
            putExtra(DialogActivity.EXTRA_OK, tr("OK"))
            putExtra(DialogActivity.EXTRA_SETTINGS_REQS, grantable.map { it.requirement.name }.toTypedArray())
            putExtra(DialogActivity.EXTRA_SETTINGS_LABELS, grantable.map { CapabilityState.shortLabel(it.requirement) }.toTypedArray())
            addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val shown = runCatching { ctx.app.startActivity(intent); true }.getOrDefault(false)
        // Quiet on SHOWING, not on the answer — the answer is never awaited. Tapping "Open … settings"
        // shortens the window from inside DialogActivity, so an active fix is re-checked sooner.
        if (shown) missing.forEach { CapabilityPrompt.markShown(it.requirement) }
    }

    private fun shouldRun(spec: ActionSpec): Boolean {
        val condition = spec.condition?.trim()?.takeIf { it.isNotBlank() } ?: return true
        return evaluateConditionString(condition)
    }

    /**
     * Evaluates a condition as typed: structure first, then legacy `%var` and bounded `{{ ... }}`
     * expansion of each operand (upstream 0.2.96). The condition is never expanded as a whole, so a
     * value — an SMS body, a broadcast extra — can't change what it asks.
     */
    private fun evaluateConditionString(condition: String): Boolean =
        ctx.variables.evaluateCondition(rewriteParamSugar(condition), templateExpressionEngine, ctx.eventVariables, ctx.parameters)

    private fun traceFor(
        index: Int,
        spec: ActionSpec,
        started: Long,
        result: ActionResult,
        expansionReport: ActionArgumentExpansionReport,
        /** Overrides the status word in the run log. A skip has more than one reason. */
        note: String? = null,
    ): ActionExecutionTrace = ActionExecutionTrace(
        index = index,
        actionType = spec.type,
        label = spec.label ?: spec.type,
        durationMs = now() - started,
        status = when (result) {
            is ActionResult.Success -> ActionTraceStatus.SUCCESS
            is ActionResult.Failure -> if (result.message.startsWith("timed out")) ActionTraceStatus.TIMEOUT else ActionTraceStatus.FAILURE
            is ActionResult.Skip -> ActionTraceStatus.SKIPPED
        },
        message = note ?: when (result) {
            is ActionResult.Failure -> result.message
            is ActionResult.Skip -> "Skipped"
            is ActionResult.Success -> "Completed"
        },
        expandedArgSummary = expansionReport.summary(),
        templateWarnings = expansionReport.templateWarnings(),
        argumentExpansions = expansionReport.expansions,
    )

    /**
     * The step's arguments as its action receives them. With [actionType] given, the texts written
     * for the app's language (`text_ja` beside `text`, see [ArgLanguage]) take their base key's place
     * first — before any variable is filled in, so a variant holds `%variables` like any other value
     * and the text it replaces is never expanded at all.
     */
    private fun expandArgs(rawArgs: Map<String, String>, actionType: String? = null): ActionArgumentExpansionReport {
        if (rawArgs.isEmpty()) return ActionArgumentExpansionReport.Empty
        val args = if (actionType == null) rawArgs else ArgLanguage.forAction(actionType, rawArgs)

        // The scope copies every variable of the project, the task and the arrays. Only a value
        // with a `{{ }}` expression reads it — 25 of 白い熊's 10 389 steps on 2026-12-28 — so the
        // copy is made when such a value turns up, not for every step of every task.
        val templateScope by lazy(LazyThreadSafetyMode.NONE) {
            ctx.variables.toTemplateScope(ctx.eventVariables, ctx.parameters)
        }
        val expansions = mutableListOf<ActionArgumentExpansionTrace>()
        val expandedArgs = args.mapValues { (name, rawValue) ->
            val legacy = ctx.variables.expandTracked(rewriteParamSugar(rawValue))
            if (!legacy.value.contains("{{")) {
                if (legacy.isSecretDerived) {
                    expansions += ActionArgumentExpansionTrace(
                        argName = name,
                        rawValue = rawValue,
                        expandedValue = ActionArgumentSensitivity.REDACTED,
                        expressions = emptyList(),
                        warnings = emptyList(),
                        isSecretDerived = true,
                    )
                }
                return@mapValues legacy.text
            }

            val result = templateExpressionEngine.expand(legacy.value, templateScope)
            val expanded = InertTemplateText.restore(result.value)
            val isSecretDerived = legacy.isSecretDerived || result.traces.any { it.isSecretDerived }
            if (result.traces.isNotEmpty() || result.warnings.isNotEmpty() || isSecretDerived) {
                expansions += ActionArgumentExpansionTrace(
                    argName = name,
                    rawValue = rawValue,
                    expandedValue = if (isSecretDerived) ActionArgumentSensitivity.REDACTED else expanded,
                    expressions = result.traces.map { trace ->
                        if (trace.isSecretDerived) trace.copy(value = ActionArgumentSensitivity.REDACTED) else trace
                    },
                    warnings = result.warnings,
                    isSecretDerived = isSecretDerived,
                )
            }
            expanded
        }

        // The fork keeps arrayReferenceName and ARRAY_REFERENCE at file level rather than in a
        // companion object, and already escapes the closing braces there — which is why upstream's
        // ICU-rejects-"}}" defect, fatal on device from 2026-08-10, never reached this build.
        return ActionArgumentExpansionReport(expandedArgs, expansions)
    }
}

data class TaskRunReport(
    val taskId: Long,
    val taskName: String,
    val startedAt: Long,
    val durationMs: Long,
    val results: List<ActionResult>,
    val traces: List<ActionExecutionTrace>,
    val success: Boolean,
    /**
     * The failure that ended this run, when one did and nothing caught it.
     *
     * It names the action rather than just the message, which is what a fallback task needs to say
     * anything useful about what broke — and it is the presence of this, not `!success`, that makes a
     * run eligible for a fallback: a run stopped on purpose has no error to recover from.
     */
    val structuredError: StructuredFailure? = null,
)

enum class ActionTraceStatus {
    SUCCESS,
    FAILURE,
    TIMEOUT,
    SKIPPED,
}

/**
 * Runs one step under its own limit. A limit set further out, by the `task.run` step above a
 * sub-task, has to keep unwinding: the step that set it owns the message, and this step's budget
 * would be the wrong number to report.
 */
internal suspend fun runStepWithinLimit(timeoutMs: Long, step: suspend () -> ActionResult): ActionResult =
    try {
        withTimeoutOrNull(timeoutMs) { step() } ?: ActionResult.Failure("timed out after ${timeoutMs / 1000}s")
    } catch (e: TimeoutCancellationException) {
        // Still active means this came from a limit the action set inside itself.
        currentCoroutineContext().ensureActive()
        ActionResult.Failure("timed out: ${e.message}")
    }

internal fun actionTimeoutMs(actionType: String): Long = when {
    actionType == "flow.wait" -> MAX_WAIT_TIMEOUT_MS
    // MQTT allows a 30 s connect plus three 30 s reads, so the 60 s default silently truncated
    // work the user configured and reported a timeout instead.
    actionType.startsWith("http.") || actionType == "download" || actionType == "ping" ||
        actionType == "mqtt.publish" -> 120_000L
    // The webhook's own contract allows timeout_sec=30 across four attempts with 5 s, 10 s and
    // 10 s of backoff between them, which is 145 s.
    actionType == "integration.home_assistant.webhook" -> LONG_REQUEST_TIMEOUT_MS
    // Copying a 60 MB APK into the installer and waiting for it to verify and install; the
    // action bounds itself at 280 s.
    actionType == "package.install" -> PACKAGE_INSTALL_TIMEOUT_MS
    // Root and plain mode bound themselves at up to 600 s; the engine must outlast that for the
    // action's own message to reach the run log.
    actionType == "shell.run" || actionType == "shell.termux" -> SHELL_RUN_TIMEOUT_MS
    // A script may run for TermuxScriptPolicy.MAX_TIMEOUT_MS after a hash check of up to
    // HASH_TIMEOUT_MS, and the contact picker waits two minutes for a choice. Each reports its
    // own limit, which the engine must outlast for that message to reach the run log.
    actionType == "script.termux.run" || actionType == "script.shizuku.run" ||
        actionType == "contacts.lookup" || actionType == "location.get" -> LONG_REQUEST_TIMEOUT_MS
    // Playback and speech suspend until completion; a long sound file or near-limit TTS
    // text legitimately outlives the default 60 s budget.
    actionType == "sound.play" || actionType == "tts.speak" -> MEDIA_ACTION_TIMEOUT_MS
    // intent.send receiver-mode replies wait on real work in the target app (sister-app
    // state exports run for minutes); its result_timeout caps at 600 s, budget adds slack.
    actionType == "intent.send" -> INTENT_SEND_TIMEOUT_MS
    // Interactive dialogs suspend on the user; a picker pondered for over a minute must not
    // be killed under them (their own `timeout` arg still applies when set).
    actionType.startsWith("dialog.") || actionType == "app.pickmulti" -> MEDIA_ACTION_TIMEOUT_MS
    // A scrolling screenshot is read in slices, each a full detect + recognise pass: 25 of them on
    // the sample article's first page and 19 on its second. This is minutes of honest work, not a
    // hung action — measured, it was 64 s into the first page when the default budget killed it.
    actionType == "ocr.article" -> ARTICLE_ACTION_TIMEOUT_MS
    // A render waits on 音声 synthesising sentence after sentence, a few seconds each; the action
    // stops itself on a stall (its `stall` argument), so this is only the outer ceiling.
    actionType == "onse.render" -> ARTICLE_ACTION_TIMEOUT_MS
    // Claude thinks before it answers; one call on a long island can take minutes. The client
    // carries its own 12-minute ceiling, so this only has to sit above it.
    actionType == "claude.message" -> ARTICLE_ACTION_TIMEOUT_MS
    // A whole island translated and then voiced sentence by sentence; the run bounds itself.
    actionType == "gengoshima.generate" || actionType == "gengoshima.anki_sync" ||
        actionType == "gengoshima.anki_adopt" -> HUAWEI_PGNSS_TIMEOUT_MS
    // The Huawei band's own ceilings are far above the 60 s default and are already enforced
    // inside the actions themselves. A pairing run waits on TWO human confirmations and then has
    // to stay connected for ninety seconds afterwards; a sync's configurable limit caps at 1800 s.
    //
    // A 60 s budget does not merely report a timeout here — it kills the action AFTER work has
    // started on the band, leaving it mid-conversation with no companion, which makes it revert to
    // its out-of-box wizard. It also cuts the run before the action can write its own Ok/Summary
    // variables, so the failure arrives with nothing at all to say what happened.
    actionType == "huawei.pair" -> HUAWEI_PAIR_TIMEOUT_MS
    actionType == "huawei.sync" -> HUAWEI_SYNC_TIMEOUT_MS
    // Announce, wait for the band to ask, send ~1 MB, then wait while it unpacks.
    actionType == "huawei.watchface" -> HUAWEI_WATCHFACE_TIMEOUT_MS
    actionType == "huawei.files" -> HUAWEI_PAIR_TIMEOUT_MS
    // These all open a full session — connect, handshake, authenticate — before they send
    // anything, which alone outlives the 60 s default on a band that is asleep. Probe and language
    // were left on the default by oversight: killing one at 60 s does not merely fail the action,
    // it walks away mid-conversation, and each of them has its own ceiling (the session watchdog)
    // that reports what actually went wrong if it is allowed to fire first.
    actionType == "huawei.settings" || actionType == "huawei.weather" ||
        actionType == "huawei.probe" || actionType == "huawei.language" ||
        actionType == "huawei.workouts" || actionType == "huawei.charts" ||
        actionType == "huawei.unpair" -> HUAWEI_PAIR_TIMEOUT_MS
    // The satellite watch is the one action here whose whole job is to WAIT. 衛星待受 asks for an
    // hour, because the band raises its request when a walk starts and that is the moment worth
    // catching — but every action is wrapped in `withTimeout(actionTimeoutMs(type))`, so an
    // unlisted `huawei.gnss` was silently held to 60 s and the hour was a fiction. The one catch
    // we have (2026-08-26, 39 s) survived only because the band happened to ask inside that minute.
    // Its own ceiling is the `wait` argument, which the action caps and reports against.
    actionType == "huawei.gnss" -> HUAWEI_GNSS_TIMEOUT_MS
    // Building the predicted set is the longest piece of arithmetic this app does, and it starts
    // with about six minutes of downloading before any of it. See the constant.
    actionType == "huawei.pgnss" -> HUAWEI_PGNSS_TIMEOUT_MS
    else -> DEFAULT_ACTION_TIMEOUT_MS
}

private const val DEFAULT_ACTION_TIMEOUT_MS = 60_000L
private const val LONG_REQUEST_TIMEOUT_MS = 180_000L
private const val PACKAGE_INSTALL_TIMEOUT_MS = 330_000L
private const val SHELL_RUN_TIMEOUT_MS = 630_000L
private const val MEDIA_ACTION_TIMEOUT_MS = 600_000L // 10 minutes
private const val INTENT_SEND_TIMEOUT_MS = 660_000L // result_timeout max (600 s) + 60 s margin
private const val ARTICLE_ACTION_TIMEOUT_MS = 1_800_000L // 30 minutes — a long article, many pages
private const val HUAWEI_PAIR_TIMEOUT_MS = 600_000L // 180 s of human + handshake + 90 s serving, with margin
private const val HUAWEI_SYNC_TIMEOUT_MS = 1_860_000L // the action's own maximum (1800 s) + 60 s margin

/**
 * The satellite watch: `HuaweiGnssAction.MAX_WAIT_SEC` (3600 s) plus the transfer that follows.
 *
 * The band asks and then pulls at its own pace — up to 806 KB across seven files — so the wait is
 * not the whole action. `HuaweiSyncRunner`'s session watchdog (420 s) bounds what comes after the
 * ask, and this sits above the two together so that the action's own ceiling is always the one that
 * fires.
 */
private const val HUAWEI_GNSS_TIMEOUT_MS = 4_080_000L // 3600 s watch + 420 s transfer + 60 s margin

/**
 * Building the 72-hour predicted-ephemeris set: `HuaweiPgnssAction.MAX_RUN_MS` plus margin.
 *
 * The download was measured at 368 s for 21.3 MB on 2026-08-30 — 299 s of it the BeiDou orbits over
 * Wuhan's own FTP at about 18 KB/s — and is now a small fraction of that, since those files come
 * from IGN's mirror at roughly two orders of magnitude more. The budget is NOT reduced to match:
 * what follows is 2196 fifteen-parameter least-squares fits plus a
 * numerical integration of every BeiDou satellite across three days. Measured on a desktop that is
 * roughly three minutes of CPU across all cores; on the phone, at a third of the per-core speed and
 * on cores-minus-two, it is several times that.
 *
 * The action caps ITSELF at 55 minutes so that the message the panel shows is its own and not this
 * budget killing it where it stands. This sits just above that: it is the backstop, not the plan.
 */
private const val HUAWEI_PGNSS_TIMEOUT_MS = 3_360_000L // 55 min cap + 1 min margin

/**
 * A watch-face install is bounded by HuaweiSyncRunner's own session watchdog (420 s) plus the grace
 * HuaweiSessionGuard allows the transfer to unwind in — so this only has to sit above that.
 *
 * It used to borrow the sync's 31-minute budget, and that is not a harmless over-estimate: a manual
 * run holds `ActiveAutomationViewModel.runActionBusy` for its whole duration, and that one boolean
 * greys the Run arrow on EVERY task in the list. So a wedged install did not just fail — it locked
 * the Tasks screen for half an hour, with the only stop button on a different screen entirely.
 * The action's own ceiling must always be the one that fires; this is the backstop, not the plan.
 */
private const val HUAWEI_WATCHFACE_TIMEOUT_MS = 480_000L

// The engine budget must exceed WaitAction.MAX_WAIT_MS (30 min): the timeout clock starts
// before the action parses its arguments, so an equal budget deterministically failed a
// wait at the documented maximum.
private const val MAX_WAIT_TIMEOUT_MS = 1_860_000L // 30 minutes + 60 s margin

const val SUB_TASK_ACTION_ID = "task.run"

/** A name a Run Task return variable may carry: the fork keeps names as written, Japanese included. */
private val RETURN_VARIABLE_NAME = Regex("""[\p{L}_][\p{L}\p{N}_-]*""")
private val SINGLE_PERCENT_NAME = Regex("""%[\p{L}_][\p{L}\p{N}_-]*""")
const val MAX_SUBTASK_DEPTH = 8
internal val SUB_TASK_REF_KEYS = listOf("task", "name", "id")

/** Run Task arg keys: each `param:<name>` is a named parameter; results land under this prefix. */
const val SUB_TASK_PARAM_PREFIX = "param:"
const val SUB_TASK_RESULTS_PREFIX_KEY = "results_prefix"

private val PARAM_SUGAR_REGEX = Regex("%@([A-Za-z_][A-Za-z0-9_]*)")

/** Rewrites the terse `%@name` parameter reference into the canonical `{{ param.name }}`. */
private fun rewriteParamSugar(text: String): String =
    if (text.contains("%@")) text.replace(PARAM_SUGAR_REGEX) { "{{ param.${it.groupValues[1]} }}" } else text

/** Safety cap on total interpreted steps to bound pathological flow.foreach loops. */
internal const val MAX_FLOW_STEPS = 100_000

/** How many failed steps of one run reach the run trace, and how much of each error line. */
private const val MAX_TRACED_FAILURES = 6
private const val MAX_TRACED_MESSAGE = 400
private const val FLOW_ERROR_MESSAGE = "FLOW_ERROR_MESSAGE"
private const val FLOW_ERROR_ACTION = "FLOW_ERROR_ACTION"
private const val FLOW_ERROR_INDEX = "FLOW_ERROR_INDEX"
private const val FLOW_ERROR_ATTEMPT = "FLOW_ERROR_ATTEMPT"
private const val FLOW_ERROR_RETRYING = "FLOW_ERROR_RETRYING"
private const val FLOW_ERROR_CAUGHT = "FLOW_ERROR_CAUGHT"

private fun retryBackoffMs(baseMs: Long, retryNumber: Int): Long {
    if (baseMs <= 0L) return 0L
    val multiplier = 1L shl retryNumber.coerceIn(0, 16)
    return (baseMs * multiplier).coerceAtMost(FlowControl.MAX_BACKOFF_MS)
}

data class ActionExecutionTrace(
    val index: Int,
    val actionType: String,
    val label: String,
    val durationMs: Long,
    val status: ActionTraceStatus,
    val message: String,
    val expandedArgSummary: String? = null,
    val templateWarnings: List<String> = emptyList(),
    val argumentExpansions: List<ActionArgumentExpansionTrace> = emptyList(),
)

data class ActionArgumentExpansionTrace(
    val argName: String,
    val rawValue: String,
    val expandedValue: String,
    val expressions: List<TemplateExpansionTrace>,
    val warnings: List<String>,
    val isSecretDerived: Boolean = false,
)

fun ActionExecutionTrace.toSummaryLine(): String =
    "${index + 1}. ${status.name.lowercase()}: $label [$actionType] ${durationMs}ms - $message${traceDetailSuffix()}"

fun List<ActionExecutionTrace>.toRunLogMessage(maxLines: Int = 8): String {
    if (isEmpty()) return "No actions executed"
    val visible = take(maxLines).flatMap { it.toRunLogLines() }.joinToString("\n")
    val remaining = size - maxLines
    return if (remaining > 0) "$visible\n... ${countOf(remaining, "more action")}" else visible
}

private data class ActionArgumentExpansionReport(
    val args: Map<String, String>,
    val expansions: List<ActionArgumentExpansionTrace>,
) {
    fun templateWarnings(): List<String> =
        expansions.flatMap { expansion -> expansion.warnings.map { "${expansion.argName}: $it" } }.distinct()

    fun summary(): String? {
        if (expansions.isEmpty()) return null
        return expansions
            .take(MAX_SUMMARY_ARGS)
            .joinToString(", ") { expansion ->
                "${expansion.argName}=${summarizeArgValue(expansion.argName, expansion.expandedValue, expansion.isSecretDerived)}"
            }
            .let { summary ->
                val remaining = expansions.size - MAX_SUMMARY_ARGS
                if (remaining > 0) "$summary, +$remaining more" else summary
            }
    }

    fun hasSecretDerivedValues(): Boolean = expansions.any { it.isSecretDerived }

    /**
     * Removes the raw values of secret-derived arguments from [message]. The raw expanded values
     * live in [args] (what the action actually received); the per-expansion trace already stores a
     * redacted placeholder, so it cannot be used for scrubbing. Longest values are replaced first so
     * a secret that contains a shorter secret as a substring is fully removed.
     */
    fun redactSecretDerivedValues(message: String): String {
        val secretValues = expansions
            .filter { it.isSecretDerived }
            .mapNotNull { args[it.argName]?.takeIf(String::isNotBlank) }
            .distinct()
            .sortedByDescending { it.length }
        var redacted = message
        for (value in secretValues) {
            redacted = redacted.replace(value, ActionArgumentSensitivity.REDACTED)
        }
        return redacted
    }

    fun sensitiveArgumentNames(): Set<String> = expansions
        .filter { it.isSecretDerived }
        .mapTo(linkedSetOf()) { it.argName }

    fun isArgumentSensitive(name: String): Boolean = expansions.any {
        it.argName == name && it.isSecretDerived
    }

    companion object {
        val Empty = ActionArgumentExpansionReport(emptyMap(), emptyList())
    }
}

/**
 * The editor writes an array slot as the explicit reference `{{ array.parts }}` rather than a bare
 * name, so the two actions whose contracts take an array — foreach's list and text.join's array —
 * resolve that form back to the array's own name before looking it up. Anything else is passed
 * through untouched, which is how a plain `%name` still works.
 */
private fun arrayReferenceName(actionType: String, argumentName: String, rawValue: String): String? {
    val validArgument = when (actionType) {
        "text.join" -> argumentName == "array"
        FlowControl.FOREACH -> argumentName in setOf("list", "in", "array", "items")
        else -> false
    }
    if (!validArgument) return null
    val match = ARRAY_REFERENCE.matchEntire(rawValue.trim()) ?: return null
    return VariableNamePolicy.normalize(match.groupValues[1])
}

// The closing braces are escaped, and that is not cosmetic. Android's regex engine is ICU, which
// treats `{` and `}` as interval-quantifier syntax and REJECTS a stray `}` — `Pattern.compile` throws
// PatternSyntaxException at class-init and takes the process down. Desktop Java is lenient and accepts
// the same pattern, so this compiles fine and every JVM test passes; it only fails on the phone.
// Upstream's own copy of this literal leaves them bare.
private val ARRAY_REFERENCE = Regex("\\{\\{\\s*array\\.([A-Za-z][A-Za-z0-9_-]*)\\s*\\}\\}")

private fun ActionExecutionTrace.traceDetailSuffix(): String {
    val details = buildList {
        expandedArgSummary?.takeIf { it.isNotBlank() }?.let { add("args: $it") }
        if (templateWarnings.isNotEmpty()) add("template warnings: ${templateWarnings.size}")
    }
    return if (details.isEmpty()) "" else " (${details.joinToString("; ")})"
}

private fun ActionExecutionTrace.toRunLogLines(): List<String> = buildList {
    add(toSummaryLine())
    argumentExpansions
        .flatMap { it.toTemplateDiagnosticLines() }
        .take(MAX_TEMPLATE_TRACE_LINES_PER_ACTION)
        .forEach(::add)
}

private fun ActionArgumentExpansionTrace.toTemplateDiagnosticLines(): List<String> =
    expressions.map { expressionTrace ->
        val sensitive = isSecretDerived || isSensitiveArgName(argName) || expressionTrace.isSecretDerived
        listOf(
            TEMPLATE_TRACE_PREFIX,
            argName.toLogField(),
            expressionTrace.source.name.lowercase().toLogField(),
            if (sensitive) ActionArgumentSensitivity.REDACTED else expressionTrace.expression.toLogField(),
            if (sensitive) ActionArgumentSensitivity.REDACTED else expressionTrace.value.toLogField(),
            expressionTrace.warning.orEmpty().toLogField(),
        ).joinToString("\t")
    }

private fun summarizeArgValue(argName: String, value: String, forceRedact: Boolean = false): String {
    if (forceRedact || isSensitiveArgName(argName)) {
        return ActionArgumentSensitivity.REDACTED
    }
    val singleLine = value.replace(Regex("""\s+"""), " ").trim()
    return if (singleLine.length <= MAX_SUMMARY_VALUE_LENGTH) {
        singleLine
    } else {
        singleLine.take(MAX_SUMMARY_VALUE_LENGTH) + "..."
    }
}

private fun String.toLogField(): String =
    replace('\t', ' ')
        .replace('\r', ' ')
        .replace('\n', ' ')
        .replace(Regex("""\s+"""), " ")
        .trim()
        .let { value ->
            if (value.length <= MAX_TEMPLATE_TRACE_FIELD_LENGTH) value else value.take(MAX_TEMPLATE_TRACE_FIELD_LENGTH) + "..."
        }

private fun isSensitiveArgName(argName: String): Boolean =
    SENSITIVE_ARG_TOKENS.any { token -> argName.contains(token, ignoreCase = true) }

private val SENSITIVE_ARG_TOKENS = listOf(
    "authorization",
    "cookie",
    "body",
    "headers",
    "key",
    "password",
    "query",
    "secret",
    "token",
)
private const val TEMPLATE_TRACE_PREFIX = "Template:"
private const val MAX_SUMMARY_ARGS = 4
private const val MAX_SUMMARY_VALUE_LENGTH = 80
private const val MAX_TEMPLATE_TRACE_LINES_PER_ACTION = 8
private const val MAX_TEMPLATE_TRACE_FIELD_LENGTH = 120
