package com.sysadmindoc.ruledeck.core.actions

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.os.PowerManager
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import com.opentasker.core.actions.RecordingNotification
import com.sysadmindoc.ruledeck.core.automation.SisterTaskRunner
import com.sysadmindoc.ruledeck.core.contexts.DeviceStateEvents
import com.sysadmindoc.ruledeck.core.gengoshima.SentenceCapture
import com.sysadmindoc.ruledeck.core.input.ShizukuKeyEventListener
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import java.io.File
import java.io.RandomAccessFile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * The recorder of a voice memo (project 音声覚書; docs/sister-app-contract-kxkb-voice-transcribe.md).
 *
 * It differs from [AudioRecorderManager] in the three things a memo needs:
 *
 * - **16 kHz mono PCM16 WAV**, which 白い熊 kxkb's recogniser takes as it is, streamed to disk with
 *   its header rewritten every few seconds, so a kill loses seconds and not the memo. When the
 *   memo ends it is turned into FLAC or Ogg Opus if the task asked for that ([MemoEncoder]); the
 *   WAV stays whenever that fails.
 * - **It ends by itself**: after [Session.silenceMs] without speech (never counted in the first
 *   [SEAM_MS], while 白い熊 車 moves the recording to the car's microphone), or at
 *   [Session.maxMs]. It then runs the task named in `on_end`, with `%path`, `%reason`,
 *   `%duration_ms`, `%speech` and `%started_ms`.
 * - **It can be thrown away** ([cancel]) — typing in the memo's dialog does that.
 *
 * The audio source is `VOICE_RECOGNITION`, exactly as kxkb's recorder has it: with that source
 * 白い熊 車 hands the recording the car's microphone (it refuses `VOICE_COMMUNICATION`).
 *
 * State is published as `memo_recording=true|false`, apart from `recording` and
 * `gengoshima_capture`, so that the volume-down profiles of the three do not answer each other's
 * presses. While it records, the key grabber swallows screen-off single taps, as in the walk capture:
 * the press that ends a memo must not also change the volume.
 */
object MemoRecorder {
    private const val TAG = "RuleDeck"
    const val STATE_KEY = "memo_recording"

    private const val SAMPLE_RATE = SentenceCapture.SAMPLE_RATE
    private const val BYTES_PER_SEC = SAMPLE_RATE * 2
    private const val HEADER_BYTES = SentenceCapture.HEADER_BYTES
    private const val HEADER_EVERY_BYTES = 5 * BYTES_PER_SEC
    /** Shorter than this is a stray press: nothing is saved. */
    private const val MIN_BYTES = BYTES_PER_SEC * 3 / 10
    /** The longest recording when the task names none: four hours, as the walk capture. */
    private const val HARD_CAP_MS = 4 * 60 * 60 * 1000L
    private const val MIN_FREE_BYTES = 200L * 1024 * 1024
    /** 白い熊 車's take-over of the microphone: silence is not counted while it may be happening. */
    const val SEAM_MS = 2_000L
    /** The longest the processor is kept awake for saving a memo. */
const val AWAKE_MS = 30_000L
const val SKIP_START_FRAMES = 7 // 210 ms
    private const val TMP_NAME = "memo_rec.wav.part"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private class Session(
        val record: AudioRecord,
        val part: File,
        val dir: String,
        val prefix: String,
        val format: String,
        val silenceMs: Long,
        val maxMs: Long,
        val onEnd: String,
        val startedAt: Long,
    ) {
        lateinit var thread: Thread
        @Volatile var stop = false
        /** The key was pressed: nothing more is taken, though the microphone is still open. */
        @Volatile var cut = false
        @Volatile var failed = false
        @Volatile var dataBytes = 0
        @Volatile var speech = false
    }

    /** What a finished recording was: where it is, how long, why it ended, whether speech was heard. */
    data class Saved(val path: String, val durationMs: Long, val reason: String, val speech: Boolean, val startedMs: Long)

    private var session: Session? = null

    val isRecording: Boolean
        @Synchronized get() = session != null

    /**
     * Begin a memo. [dir] is where it goes on [stop] (blank: the app's own Recordings directory),
     * [prefix] the start of its file name, [format] what it is saved as ("wav", "flac", "ogg"), [silenceMs] the silence that ends it (0: never),
     * [maxMs] its longest duration (0: four hours), [onEnd] the task run when it ends BY ITSELF.
     * A no-op while one is already running.
     */
    @SuppressLint("MissingPermission") // checked first
    @Synchronized
    fun start(app: Context, dir: String, prefix: String, format: String, silenceMs: Long, maxMs: Long, onEnd: String): Result<Unit> {
        if (session != null) return Result.success(Unit)
        if (ContextCompat.checkSelfPermission(app, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            return Result.failure(IllegalStateException("RECORD_AUDIO permission not granted"))
        }
        val minBuf = AudioRecord.getMinBufferSize(SAMPLE_RATE, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val bufBytes = maxOf(minBuf, SilenceGate.FRAME_SAMPLES * 2 * 4)
        val record = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION, SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, bufBytes * 2,
            ).takeIf { it.state == AudioRecord.STATE_INITIALIZED }
        }.getOrNull() ?: return Result.failure(IllegalStateException("the microphone could not be opened"))
        val part = File(app.getExternalFilesDir(null) ?: app.filesDir, TMP_NAME)
        return try {
            part.parentFile?.mkdirs()
            part.delete()
            record.startRecording()
            if (record.recordingState != AudioRecord.RECORDSTATE_RECORDING) error("the microphone did not start")
            val s = Session(
                record, part, dir.trim(), prefix.trim().ifEmpty { "memo" }, MemoEncoder.formatOf(format),
                silenceMs.coerceAtLeast(0), if (maxMs <= 0) HARD_CAP_MS else minOf(maxMs, HARD_CAP_MS),
                onEnd.trim(), System.currentTimeMillis(),
            )
            s.thread = Thread({ pump(app, s) }, "memo-recorder")
            session = s
            s.thread.start()
            DeviceStateEvents.publishMemoRecording(true)
            ShizukuKeyEventListener.setConsumeShort(true)
            RecordingNotification.show(app)
            CarMark.recording(app, true)
            AppLogger.info(TAG, "Memo recording started (silence ${s.silenceMs} ms, max ${s.maxMs} ms)")
            Result.success(Unit)
        } catch (e: Exception) {
            runCatching { record.release() }
            Result.failure(e)
        }
    }

    /** The recording thread: PCM to disk, and the watch for silence, the longest duration and space. */
    private fun pump(app: Context, s: Session) {
        val buf = ByteArray(SilenceGate.FRAME_SAMPLES * 2)
        val gate = SilenceGate(SAMPLE_RATE, s.silenceMs, SEAM_MS)
        val maxBytes = (s.maxMs * BYTES_PER_SEC / 1000).coerceAtMost(Int.MAX_VALUE.toLong() - HEADER_BYTES).toInt()
        var endedBy: String? = null
        try {
            RandomAccessFile(s.part, "rw").use { out ->
                out.setLength(0)
                out.write(ByteArray(HEADER_BYTES))
                var sinceHeader = 0
                var skip = SKIP_START_FRAMES
                while (!s.stop) {
                    // Whole frames only, so that the silence gate sees what it was built for.
                    var got = 0
                    while (got < buf.size && !s.stop) {
                        val n = s.record.read(buf, got, buf.size - got)
                        if (n < 0) { s.failed = true; break }
                        got += n
                    }
                    if (s.failed || got == 0) break
                    // The microphone opens with a thump of about 140 ms (measured 2026-12-22). It is
                    // neither kept nor heard: a word spoken right after the beeps then counts at once.
                    if (skip > 0) { skip--; continue }
                    // After the press the sign of the end sounds while the file is saved — it is not recorded.
                    if (s.cut) continue
                    out.write(buf, 0, got)
                    s.dataBytes += got
                    sinceHeader += got
                    if (got == buf.size && gate.feed(buf)) { endedBy = "silence"; break }
                    if (s.dataBytes >= maxBytes) { endedBy = "max"; break }
                    if (sinceHeader >= HEADER_EVERY_BYTES) {
                        sinceHeader = 0
                        val end = out.filePointer
                        out.seek(0); out.write(SentenceCapture.header(s.dataBytes)); out.seek(end)
                        out.fd.sync()
                        if (s.part.parentFile?.usableSpace?.let { it < MIN_FREE_BYTES } == true) { endedBy = "storage"; break }
                    }
                }
                s.speech = gate.heardSpeech
                out.seek(0); out.write(SentenceCapture.header(s.dataBytes))
                out.fd.sync()
            }
        } catch (e: Exception) {
            AppLogger.warn(TAG, "Memo recording: write failed: ${e.message}")
            s.failed = true
        }
        if (s.failed) endedBy = "error"
        endedBy?.let { reason -> Thread({ endedByItself(app, s, reason) }, "memo-recorder-end").start() }
    }

    /** It ended without a key: save it, and tell the task named in `on_end`. */
    private fun endedByItself(app: Context, s: Session, reason: String) {
        val saved = synchronized(this) {
            if (session !== s) return
            // Ended by silence with no voice in it: a stray press. Dropped here, by the one that owns
            // the file — a task cannot delete outside the app's own files — and `on_end` gets no path.
            finish(app, keep = reason != "error" && !(reason == "silence" && !s.speech), reason = reason)
        }
        if (s.onEnd.isEmpty()) return
        val vars = mapOf(
            "path" to saved?.path.orEmpty(),
            "reason" to reason,
            "duration_ms" to (saved?.durationMs ?: 0L).toString(),
            "speech" to (saved?.speech ?: false).toString(),
            "started_ms" to (saved?.startedMs ?: s.startedAt).toString(),
        )
        scope.launch {
            val answer = runCatching { SisterTaskRunner.run(app, "memo recorder", s.onEnd, "", vars) }
                .getOrElse { "ERROR:${it.message}" }
            AppLogger.info(TAG, "Memo recording ended by $reason → ${s.onEnd}: $answer")
        }
    }

    /** The tap on the recording notification: as an end by itself, with the reason "tap". */
    fun endFromNotification(app: Context) {
        val s = synchronized(this) { session } ?: return
        endedByItself(app, s, "tap")
    }

    /** End and save. Failure "not recording" when nothing runs, "too short" for a stray press. */
    @Synchronized
    fun stop(app: Context, reason: String = "key"): Result<Saved> {
        if (session == null) return Result.failure(IllegalStateException("not recording"))
        return finish(app, keep = true, reason = reason)?.let { Result.success(it) }
            ?: Result.failure(IllegalStateException("too short"))
    }

    /** End and throw away. False when nothing was recording. */
    @Synchronized
    fun cancel(app: Context): Boolean {
        if (session == null) return false
        finish(app, keep = false, reason = "cancel")
        return true
    }

    /**
     * The key was pressed: take no more sound from this instant, and keep the phone awake. The
     * recording stays open until [stop] saves it; the sign of the end can sound meanwhile without
     * getting into the memo. False when nothing is recording.
     */
    fun cut(app: Context): Boolean {
        val s = session ?: return false
        s.cut = true
        stayAwake(app)
        return true
    }

    private var awake: PowerManager.WakeLock? = null

    /**
     * Keeps the processor awake for [AWAKE_MS] from now. With the screen off nothing else does once
     * the microphone is closed: the encoding took up to ten seconds, and after it the task that
     * files the memo and sounds the beeps waited up to seven more (both 2026-12-22). The lock is
     * not released when the file is saved — the filing follows — and ends by its own time.
     */
    private fun stayAwake(app: Context) {
        runCatching {
            val lock = awake ?: (app.getSystemService(Context.POWER_SERVICE) as PowerManager)
                .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "opentasker:memo-end")
                .apply { setReferenceCounted(false) }
                .also { awake = it }
            lock.acquire(AWAKE_MS)
        }
    }

    /** Must be called with the lock held. Null when nothing was kept. */
    private fun finish(app: Context, keep: Boolean, reason: String): Saved? {
        stayAwake(app)
        return finishAwake(app, keep, reason).also { stayAwake(app) }
    }

    private fun finishAwake(app: Context, keep: Boolean, reason: String): Saved? {
        val s = session ?: return null
        session = null
        s.stop = true
        runCatching { s.record.stop() }
        if (Thread.currentThread() !== s.thread) s.thread.join(2_000)
        runCatching { s.record.release() }
        DeviceStateEvents.publishMemoRecording(false)
        // The walk capture owns the same switch: leave it on while its mode is.
        ShizukuKeyEventListener.setConsumeShort(SentenceCapture.modeOn)
        RecordingNotification.clear(app)
        CarMark.recording(app, false)
        // Key path: the first press cut the sound and sounded the end beeps; this stop is the second
        // press, after them, and the encoding below would hold the music back by seconds. So the car
        // is told now. A tap's end is different: its task sounds the beeps after this returns.
        if (s.cut && reason != "tap") CarMark.done(app)
        if (!keep || s.failed || s.dataBytes < MIN_BYTES) {
            s.part.delete()
            AppLogger.info(TAG, "Memo recording dropped ($reason, ${s.dataBytes} B)")
            return null
        }
        val stamp = SimpleDateFormat("yyyy-MM-dd_HH-mm-ss", Locale.US).format(Date(s.startedAt))
        // Encoded only now, from the finished WAV; null keeps the WAV (see MemoEncoder).
        val encoded = MemoEncoder.encode(s.part, s.format, SAMPLE_RATE, HEADER_BYTES)
        val file = encoded ?: s.part
        val ext = if (encoded != null) s.format else MemoEncoder.WAV
        val path = AudioRecorderManager.relocate(file, s.dir.ifBlank { AudioRecorderManager.defaultDir(app) }, "${s.prefix}_$stamp.$ext", app)
        if (encoded != null) s.part.delete()
        val saved = Saved(path, s.dataBytes * 1000L / BYTES_PER_SEC, reason, s.speech, s.startedAt)
        AppLogger.info(TAG, "Memo recording saved → $path (${saved.durationMs} ms, $reason, speech=${saved.speech})")
        return saved
    }
}

/**
 * Decides when a recording has gone silent — that is, when no VOICE has been heard for a while,
 * however much noise there is (a car at speed is never quiet).
 *
 * A frame is 30 ms and counts as voice when it passes two tests:
 *  - **loud in the voice band.** The signal is high-passed at [HIGH_PASS_HZ] first, which takes out
 *    most of what a road and an engine produce, and its loudness is held against a noise floor
 *    that drops at once to any quieter frame and creeps up slowly, but only over frames that do not
 *    sound like a voice — a voice holds it.
 *  - **pitched.** A voiced sound repeats itself at the pitch of the voice ([PITCH_LOW_HZ] to
 *    [PITCH_HIGH_HZ]); wind, tyres and bumps do not. The frame's autocorrelation at those lags
 *    must reach [PITCHED]. This is what tells a voice from noise that merely gets louder.
 *
 * A few such frames close together are needed before anything counts, so a click, a door or a
 * horn's edge is not a word. Consonants and breaths between them fail the pitch test, which is
 * fine: only [SPEECH_FRAMES] of [RECENT] frames need to pass.
 *
 * [feed] answers true when no voice was heard for [silenceMs]. Time before [seamMs] is never
 * counted. Before any voice was heard the wait is [silenceMs] + [FIRST_WORD_MS]: 白い熊 may need a
 * moment to begin. The gate never sees the microphone's start thump: the recorder drops it
 * ([MemoRecorder.SKIP_START_FRAMES]). [silenceMs] 0 switches the gate off.
 */
class SilenceGate(private val sampleRate: Int, private val silenceMs: Long, private val seamMs: Long) {
    private var floor = -1.0
    private var frames = 0L
    private var lastSpeechFrame = -1L
    private var recent = 0 // the last RECENT frames as bits, 1 = voice
    var heardSpeech = false
        private set

    // A second-order Butterworth high-pass, its state carried from frame to frame.
    private val b0: Double
    private val b1: Double
    private val b2: Double
    private val a1: Double
    private val a2: Double
    private var x1 = 0.0
    private var x2 = 0.0
    private var y1 = 0.0
    private var y2 = 0.0
    private var band = DoubleArray(FRAME_SAMPLES)
    private val lagFrom = (sampleRate / PITCH_HIGH_HZ).toInt()
    private val lagTo = (sampleRate / PITCH_LOW_HZ).toInt()

    init {
        val w = 2 * PI * HIGH_PASS_HZ / sampleRate
        val alpha = sin(w) / (2 * sqrt(0.5))
        val a0 = 1 + alpha
        b0 = (1 + cos(w)) / 2 / a0
        b1 = -(1 + cos(w)) / a0
        b2 = b0
        a1 = -2 * cos(w) / a0
        a2 = (1 - alpha) / a0
    }

    /** One frame of 16-bit little-endian mono PCM, [FRAME_SAMPLES] samples. */
    fun feed(frame: ByteArray): Boolean {
        val n = frame.size / 2
        if (band.size < n) band = DoubleArray(n)
        var sum = 0.0
        for (i in 0 until n) {
            val x = ((frame[2 * i].toInt() and 0xFF) or (frame[2 * i + 1].toInt() shl 8)).toDouble()
            val y = b0 * x + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
            x2 = x1; x1 = x; y2 = y1; y1 = y
            band[i] = y
            sum += y * y
        }
        return feedLoudness(sqrt(sum / n.coerceAtLeast(1)), pitch(band, n) >= PITCHED)
    }

    /**
     * How strongly the frame repeats itself at a voice's pitch: the highest normalised
     * autocorrelation over the lags of [PITCH_LOW_HZ]..[PITCH_HIGH_HZ], 0..1.
     */
    private fun pitch(x: DoubleArray, n: Int): Double {
        var best = 0.0
        var lag = lagFrom
        while (lag <= lagTo && lag < n / 2) {
            var xy = 0.0
            var xx = 0.0
            var yy = 0.0
            for (i in 0 until n - lag) {
                val p = x[i]
                val q = x[i + lag]
                xy += p * q; xx += p * p; yy += q * q
            }
            if (xx > 0 && yy > 0) best = maxOf(best, xy / sqrt(xx * yy))
            lag++
        }
        return best
    }

    /** [rms] is the loudness in the voice band; [pitched] whether the frame sounded like a voice. */
    internal fun feedLoudness(rms: Double, pitched: Boolean = true): Boolean {
        frames++
        floor = when {
            // Never start on a loud frame: someone who speaks at once must not become the floor.
            floor < 0 -> minOf(rms, FIRST_FLOOR)
            rms < floor -> rms
            // Held on a voiced frame: speech that keeps its level must not lift the floor over its own peaks.
            pitched -> floor
            else -> floor * FLOOR_RISE
        }
        val voice = pitched && rms > maxOf(floor * OVER_FLOOR, MIN_LOUDNESS)
        recent = ((recent shl 1) or (if (voice) 1 else 0)) and RECENT_MASK
        if (Integer.bitCount(recent) >= SPEECH_FRAMES) {
            heardSpeech = true
            lastSpeechFrame = frames
        }
        if (silenceMs <= 0) return false
        val nowMs = frames * FRAME_MS
        val since = maxOf(seamMs, if (lastSpeechFrame < 0) 0 else lastSpeechFrame * FRAME_MS)
        val wait = if (heardSpeech) silenceMs else silenceMs + FIRST_WORD_MS
        return nowMs - since >= wait
    }

    companion object {
        const val FRAME_MS = 30L
        const val FRAME_SAMPLES = 480
        const val FIRST_WORD_MS = 6_000L
        const val HIGH_PASS_HZ = 300.0
        const val PITCH_LOW_HZ = 80.0
        const val PITCH_HIGH_HZ = 400.0
        const val PITCHED = 0.45
        private const val FLOOR_RISE = 1.01 // doubles in about two seconds of steady noise
        private const val FIRST_FLOOR = 150.0
        private const val OVER_FLOOR = 2.0
        private const val MIN_LOUDNESS = 120.0
        const val RECENT = 10 // frames, 300 ms
        private const val RECENT_MASK = 0x3FF
        const val SPEECH_FRAMES = 4
    }
}
