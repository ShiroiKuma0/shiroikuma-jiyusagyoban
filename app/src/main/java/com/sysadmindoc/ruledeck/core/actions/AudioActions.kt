package com.sysadmindoc.ruledeck.core.actions

import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Start a voice recording (AAC/m4a). Args:
 *   - "dir": output directory (e.g. `%Pkey_Dir`); blank → app-external Recordings.
 * No-op if a recording is already in progress. The file is finalized by [AudioRecordStopAction].
 */
class AudioRecordStartAction : Action {
    override val id = "audio.record.start"
    override val category = ActionCategory.MEDIA

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val dir = args["dir"].orEmpty()
        return withContext(Dispatchers.IO) {
            AudioRecorderManager.start(ctx.app, dir).fold(
                onSuccess = {
                    ctx.logger(if (AudioRecorderManager.isRecording) "Recording started" else "Recording (no-op)")
                    ActionResult.Success
                },
                onFailure = { ActionResult.Failure("record start failed: ${it.message}") },
            )
        }
    }
}

/**
 * Stop the in-progress voice recording and save it to the configured directory. Exposes the saved
 * path as the `path` return value. A no-op (Skip) when nothing is recording.
 */
class AudioRecordStopAction : Action {
    override val id = "audio.record.stop"
    override val category = ActionCategory.MEDIA

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        return withContext(Dispatchers.IO) {
            AudioRecorderManager.stop(ctx.app).fold(
                onSuccess = { path ->
                    ctx.returns["path"] = path
                    ctx.logger("Recording saved: $path")
                    ActionResult.Success
                },
                onFailure = {
                    if (it.message == "not recording") ActionResult.Skip
                    else ActionResult.Failure("record stop failed: ${it.message}")
                },
            )
        }
    }
}

/**
 * Start a voice memo (16 kHz mono — what 白い熊 kxkb transcribes as it is). Args:
 *   - "dir": where it is saved on the end (e.g. `%Om_Dir`); blank → the app's own Recordings.
 *   - "prefix": the start of the file name; the date and time follow. Default `memo`.
 *   - "format": `wav` (default), `flac` (lossless, half the size) or `ogg` (Opus, an eighth). The
 *     memo is recorded as WAV and turned into the format when it ends; it stays WAV if that fails.
 *   - "silence_sec": the silence that ends it by itself; 0 or blank = never.
 *   - "max_sec": its longest duration in seconds, or in minutes with an `m` after it (`10m`);
 *     0 or blank = four hours.
 *   - "on_end": the task run when it ends BY ITSELF (silence, the longest duration, storage, a tap
 *     on its notification), with `%path`, `%reason`, `%duration_ms`, `%speech` and `%started_ms`.
 * Returns as soon as the recorder runs. No-op while a memo is already being recorded. See [MemoRecorder].
 */
class AudioMemoStartAction : Action {
    override val id = "audio.memo.start"
    override val category = ActionCategory.MEDIA

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val silenceMs = ((args["silence_sec"]?.trim()?.toDoubleOrNull() ?: 0.0) * 1000).toLong()
        // "600" is seconds; "10m" is minutes — a settings slider counts minutes, and a task cannot multiply.
        val maxRaw = args["max_sec"]?.trim().orEmpty()
        val maxMs = if (maxRaw.endsWith("m", ignoreCase = true)) {
            ((maxRaw.dropLast(1).trim().toDoubleOrNull() ?: 0.0) * 60_000).toLong()
        } else {
            ((maxRaw.toDoubleOrNull() ?: 0.0) * 1000).toLong()
        }
        return withContext(Dispatchers.IO) {
            MemoRecorder.start(
                ctx.app, args["dir"].orEmpty(), args["prefix"].orEmpty(), args["format"].orEmpty(), silenceMs, maxMs, args["on_end"].orEmpty(),
            ).fold(
                onSuccess = { ctx.logger("Memo recording started"); ActionResult.Success },
                onFailure = { ActionResult.Failure("memo start failed: ${it.message}") },
            )
        }
    }
}

/**
 * End the voice memo and save it. Writes `%<prefix>path`, `%<prefix>duration_ms`, `%<prefix>speech`
 * (was any speech heard), `%<prefix>reason` (`key`) and `%<prefix>started_ms` (when it began, epoch
 * ms); the prefix is `memo_` unless "prefix" names another. `%<prefix>path` is EMPTY when no memo was
 * being recorded or it was a stray press (under 0.3 s) — the step is then skipped.
 *
 * With "cut_only" = true it saves nothing yet: the recorder takes no more sound from that instant,
 * the phone is kept awake, and the step is skipped when no memo is being recorded.
 */
class AudioMemoStopAction : Action {
    override val id = "audio.memo.stop"
    override val category = ActionCategory.MEDIA

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val prefix = args["prefix"]?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() } ?: "memo_"
        // "cut_only": the answer to the key. Nothing more is recorded from now on, and the task can
        // sound the end at once; a second Stop Voice Memo, without it, then saves the file.
        if (args["cut_only"]?.trim()?.lowercase() in setOf("true", "1", "on", "yes")) {
            return if (MemoRecorder.cut(ctx.app)) ActionResult.Success else ActionResult.Skip
        }
        return withContext(Dispatchers.IO) {
            MemoRecorder.stop(ctx.app).fold(
                onSuccess = { saved ->
                    mapOf(
                        "path" to saved.path,
                        "duration_ms" to saved.durationMs.toString(),
                        "speech" to saved.speech.toString(),
                        "reason" to saved.reason,
                        "started_ms" to saved.startedMs.toString(),
                    ).forEach { (k, v) ->
                        ctx.variables.set(prefix + k, v)
                        ctx.returns[k] = v
                    }
                    ctx.logger("Memo saved: ${saved.path}")
                    ActionResult.Success
                },
                onFailure = {
                    ctx.variables.set(prefix + "path", "")
                    if (it.message == "not recording" || it.message == "too short") ActionResult.Skip
                    else ActionResult.Failure("memo stop failed: ${it.message}")
                },
            )
        }
    }
}

/** End the voice memo and throw it away. Skip when no memo is being recorded. */
class AudioMemoCancelAction : Action {
    override val id = "audio.memo.cancel"
    override val category = ActionCategory.MEDIA

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult =
        withContext(Dispatchers.IO) {
            if (MemoRecorder.cancel(ctx.app)) { ctx.logger("Memo discarded"); ActionResult.Success } else ActionResult.Skip
        }
}

/**
 * Tells 白い熊 車 that the voice memo's last sound has ended: `car_mark` `done`, after the end beeps
 * of the task (docs/sister-app-contract-run-task.md). Sent once per memo, whatever ended it; a call
 * with no memo ended since the last `done` does nothing, so a task may call it on every path.
 */
class AudioMemoMarkDoneAction : Action {
    override val id = "audio.memo.mark_done"
    override val category = ActionCategory.MEDIA

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult =
        withContext(Dispatchers.IO) {
            CarMark.done(ctx.app)
            ActionResult.Success
        }
}
