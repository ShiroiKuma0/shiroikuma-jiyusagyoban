package com.sysadmindoc.ruledeck.core.actions

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTimestamp
import android.media.AudioTrack
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.core.platform.AndroidAudioHardening
import com.sysadmindoc.ruledeck.core.platform.AudioOutputStream
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeoutOrNull

/**
 * The Beep tone: a sine wave whose first and last twentieth fade in and out, so it starts and
 * stops without a click. The peak is the amplitude percent times 327, so 100% is just under the
 * loudest a 16-bit sample holds.
 */
internal object BeepTone {
    const val SAMPLE_RATE = 22_050
    const val MAX_FREQUENCY_HZ = 10_000.0
    const val MAX_DURATION_MS = 10_000
    private const val PEAK_PER_PERCENT = 327

    fun samples(frequencyHz: Double, durationMs: Int, amplitudePercent: Int): ShortArray {
        val count = (durationMs.toLong() * SAMPLE_RATE / 1_000).toInt()
        val peak = amplitudePercent * PEAK_PER_PERCENT.toDouble()
        val step = 2 * PI * frequencyHz / SAMPLE_RATE
        val fade = count / 20
        return ShortArray(count) { i ->
            val envelope = when {
                i < fade -> i.toDouble() / fade
                i >= count - fade -> (count - i).toDouble() / fade
                else -> 1.0
            }
            (sin(i * step) * peak * envelope).toInt().toShort()
        }
    }
}

/**
 * Plays a tone. Args: `frequency` in Hz, `duration` in ms, `amplitude` 0-100 (50 when blank),
 * `stream` music, alarm, ring or notification. The step ends once the tone has played.
 */
class BeepAction : DeclaredAction(ActionCatalog.require("sound.beep")) {

    private companion object {
        const val PRESENTED_WAIT_MS = 1_500L
        const val NO_TIMESTAMP_MS = 250L
        const val PRESENTED_TAIL_MS = 40L // the speaker's own ring-out
    }

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val frequency = args["frequency"]?.trim()?.toDoubleOrNull()?.takeIf { it in 0.0..BeepTone.MAX_FREQUENCY_HZ }
            ?: return ActionResult.Failure("frequency must be 0 to 10000 Hz, not '${args["frequency"].orEmpty()}'")
        val duration = args["duration"]?.trim()?.toIntOrNull()?.takeIf { it in 1..BeepTone.MAX_DURATION_MS }
            ?: return ActionResult.Failure("duration must be 1 to 10000 ms, not '${args["duration"].orEmpty()}'")
        val amplitude = args["amplitude"].orEmpty().trim().ifEmpty { "50" }.toIntOrNull()?.takeIf { it in 0..100 }
            ?: return ActionResult.Failure("amplitude must be 0 to 100, not '${args["amplitude"].orEmpty()}'")
        val stream = AudioOutputStream.parse(args["stream"])
            ?: return ActionResult.Failure("invalid stream: ${args["stream"]}")
        AndroidAudioHardening.failureIfIneligible(
            ctx,
            "beep playback",
            stream.usage,
            offersAlarmStream = stream != AudioOutputStream.ALARM,
        )?.let { return it }

        val samples = BeepTone.samples(frequency, duration, amplitude)
        val attributes = outputAudioAttributes(stream, AudioAttributes.CONTENT_TYPE_SONIFICATION)
        val track = try {
            AudioTrack.Builder()
                .setAudioAttributes(attributes)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(BeepTone.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STATIC)
                .setBufferSizeInBytes(samples.size * 2)
                .build()
        } catch (ex: Exception) {
            return ActionResult.Failure("could not open an audio track: ${ex.message}", ex)
        }
        try {
            // A static track waits in STATE_NO_STATIC_DATA until its samples are written.
            if (track.write(samples, 0, samples.size) != samples.size || track.state != AudioTrack.STATE_INITIALIZED) {
                return ActionResult.Failure("could not load the tone into an audio track")
            }
            track.play()
            ctx.logger("Beep: $frequency Hz for $duration ms")
            delay(duration.toLong())
            // A static track's head stops on its last frame. A busy mixer can start it a little late.
            withTimeoutOrNull(500) {
                while (track.playbackHeadPosition < samples.size) delay(10)
            }
            // The head counts what the mixer has TAKEN; the sound leaves the speaker later (on the
            // Mate XT about half a second — measured 2026-12-22: both start beeps of a voice memo
            // were in its recording, although this step had returned). The timestamp counts what
            // was really presented, so wait for that; a device that gives none is not held up.
            val stamp = AudioTimestamp()
            var known = false
            withTimeoutOrNull(PRESENTED_WAIT_MS) {
                var waited = 0L
                while (true) {
                    if (track.getTimestamp(stamp)) {
                        known = true
                        if (stamp.framePosition >= samples.size) break
                    } else if (!known && waited >= NO_TIMESTAMP_MS) break
                    delay(10); waited += 10
                }
            }
            if (known) delay(PRESENTED_TAIL_MS)
            return ActionResult.Success
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (ex: IllegalStateException) {
            return ActionResult.Failure("the audio track would not play: ${ex.message}", ex)
        } finally {
            track.release()
        }
    }
}
