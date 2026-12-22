package com.sysadmindoc.ruledeck.core.actions

import android.annotation.SuppressLint
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer

/**
 * Turns a finished voice memo — 16 kHz mono PCM16 WAV, as [MemoRecorder] writes it — into FLAC
 * (lossless, about half the size) or Ogg Opus (about an eighth), with Android's own encoders.
 *
 * It runs AFTER the recording, on the finished WAV: the recorder keeps streaming plain PCM to
 * disk, which survives a kill, and nothing here can cost a memo. [encode] answers null whenever
 * the result is not a sound file that Android itself can read back with the right length — an
 * encoder that is missing on the device, a muxer that refuses, a short write — and the caller
 * then keeps the WAV.
 */
object MemoEncoder {
    private const val TAG = "RuleDeck"
    const val WAV = "wav"
    const val FLAC = "flac"
    const val OGG = "ogg"
    private const val OPUS_BIT_RATE = 32_000
    private const val TIMEOUT_US = 10_000L
    /** The read-back may differ from the recording by this much (Opus pads and trims its ends). */
    private const val LENGTH_SLACK_MS = 400L

    /** "flac", "ogg" or "wav" from what a task wrote; anything else is "wav". */
    fun formatOf(raw: String?): String = when (raw?.trim()?.lowercase()) {
        FLAC -> FLAC
        OGG, "opus" -> OGG
        else -> WAV
    }

    /**
     * Encode [wav] (44-byte header, then PCM16 mono at [sampleRate]) as [format] into a file beside
     * it. Null when [format] is "wav" or the encoding did not give a readable file.
     */
    fun encode(wav: File, format: String, sampleRate: Int, headerBytes: Int): File? {
        if (format != FLAC && format != OGG) return null
        val out = File(wav.parentFile, wav.nameWithoutExtension + ".$format.part")
        val samples = ((wav.length() - headerBytes) / 2).coerceAtLeast(0)
        val started = System.currentTimeMillis()
        return try {
            out.delete()
            if (format == FLAC) flac(wav, out, sampleRate, headerBytes, samples) else opus(wav, out, sampleRate, headerBytes)
            val wantMs = samples * 1000L / sampleRate
            val gotMs = readBackMs(out)
            if (gotMs < 0 || kotlin.math.abs(gotMs - wantMs) > LENGTH_SLACK_MS + wantMs / 50) {
                error("read back $gotMs ms of $wantMs ms")
            }
            AppLogger.info(TAG, "Memo encoded as $format: ${wav.length()} B → ${out.length()} B in ${System.currentTimeMillis() - started} ms")
            out
        } catch (t: Throwable) { // also NoSuchMethodError and friends on a device without the encoder
            AppLogger.warn(TAG, "Memo not encoded as $format, the WAV is kept: ${t.message}")
            out.delete()
            null
        }
    }

    private fun flac(wav: File, out: File, sampleRate: Int, headerBytes: Int, samples: Long) {
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_FLAC, sampleRate, 1).apply {
            setInteger(MediaFormat.KEY_FLAC_COMPRESSION_LEVEL, 5)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16_384)
        }
        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_FLAC)
        var csd: ByteArray? = null
        FileOutputStream(out).use { sink ->
            run(codec, format, wav, sampleRate, headerBytes,
                onFormat = { f -> f.getByteBuffer("csd-0")?.let { b -> csd = ByteArray(b.remaining()).also { b.duplicate().get(it) } } },
                onData = { buf, _ -> val a = ByteArray(buf.remaining()); buf.get(a); sink.write(a) })
        }
        // Some encoders hand the stream header over only in the format: put it in front then.
        if (!startsWithFlac(out)) {
            val head = csd?.takeIf { it.size >= 4 && it[0] == 'f'.code.toByte() && it[1] == 'L'.code.toByte() }
                ?: error("no FLAC stream header")
            val body = out.readBytes()
            FileOutputStream(out).use { it.write(head); it.write(body) }
        }
        RandomAccessFile(out, "rw").use { f ->
            val head = ByteArray(STREAMINFO_END).also { f.seek(0); f.readFully(it) }
            if (patchFlacTotalSamples(head, samples)) { f.seek(0); f.write(head) }
        }
    }

    @SuppressLint("NewApi", "InlinedApi") // Opus encoder and Ogg muxer: Android 10; a failure keeps the WAV
    private fun opus(wav: File, out: File, sampleRate: Int, headerBytes: Int) {
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_OPUS, sampleRate, 1).apply {
            setInteger(MediaFormat.KEY_BIT_RATE, OPUS_BIT_RATE)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16_384)
        }
        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_OPUS)
        val muxer = MediaMuxer(out.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_OGG)
        var track = -1
        try {
            run(codec, format, wav, sampleRate, headerBytes,
                onFormat = { f -> track = muxer.addTrack(f); muxer.start() },
                onData = { buf, info -> if (track >= 0) muxer.writeSampleData(track, buf, info) },
                skipConfig = true)
            if (track < 0) error("the encoder gave no format")
            muxer.stop()
        } finally {
            runCatching { muxer.release() }
        }
    }

    /** The encoder loop: PCM in from [wav], encoded buffers out to [onData]. */
    private fun run(
        codec: MediaCodec, format: MediaFormat, wav: File, sampleRate: Int, headerBytes: Int,
        onFormat: (MediaFormat) -> Unit, onData: (ByteBuffer, MediaCodec.BufferInfo) -> Unit, skipConfig: Boolean = false,
    ) {
        try {
            codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            codec.start()
            val info = MediaCodec.BufferInfo()
            val chunk = ByteArray(4096)
            var fed = 0L // samples
            var inputDone = false
            var outputDone = false
            wav.inputStream().use { input ->
                input.skip(headerBytes.toLong())
                while (!outputDone) {
                    if (!inputDone) {
                        val i = codec.dequeueInputBuffer(TIMEOUT_US)
                        if (i >= 0) {
                            val buf = codec.getInputBuffer(i) ?: error("no input buffer")
                            val want = minOf(chunk.size, buf.capacity()) and 1.inv()
                            var got = 0
                            while (got < want) { val n = input.read(chunk, got, want - got); if (n < 0) break; got += n }
                            got = got and 1.inv()
                            val pts = fed * 1_000_000L / sampleRate
                            if (got <= 0) {
                                codec.queueInputBuffer(i, 0, 0, pts, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                                inputDone = true
                            } else {
                                buf.clear(); buf.put(chunk, 0, got)
                                codec.queueInputBuffer(i, 0, got, pts, 0)
                                fed += got / 2
                            }
                        }
                    }
                    when (val o = codec.dequeueOutputBuffer(info, TIMEOUT_US)) {
                        MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> onFormat(codec.outputFormat)
                        MediaCodec.INFO_TRY_AGAIN_LATER -> Unit
                        else -> if (o >= 0) {
                            val config = info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0
                            if (info.size > 0 && !(config && skipConfig)) {
                                val buf = codec.getOutputBuffer(o) ?: error("no output buffer")
                                buf.position(info.offset); buf.limit(info.offset + info.size)
                                onData(buf, info)
                            }
                            codec.releaseOutputBuffer(o, false)
                            if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) outputDone = true
                        }
                    }
                }
            }
        } finally {
            runCatching { codec.stop() }
            runCatching { codec.release() }
        }
    }

    private fun startsWithFlac(f: File): Boolean = f.length() >= 4 && f.inputStream().use { s ->
        val b = ByteArray(4); s.read(b) == 4 && b[0] == 'f'.code.toByte() && b[1] == 'L'.code.toByte() && b[2] == 'a'.code.toByte() && b[3] == 'C'.code.toByte()
    }

    /** "fLaC", a 4-byte block header, the 34 bytes of STREAMINFO. */
    internal const val STREAMINFO_END = 4 + 4 + 34

    /**
     * Write the number of samples into the STREAMINFO block at the start of a FLAC stream ([head] is
     * its first [STREAMINFO_END] bytes). An encoder that streams leaves it 0, and a player then has
     * to guess the length. False, and nothing changed, when [head] does not begin as expected.
     */
    internal fun patchFlacTotalSamples(head: ByteArray, samples: Long): Boolean {
        if (head.size < STREAMINFO_END) return false
        if (head[0] != 'f'.code.toByte() || head[1] != 'L'.code.toByte() || head[2] != 'a'.code.toByte() || head[3] != 'C'.code.toByte()) return false
        val type = head[4].toInt() and 0x7F
        val length = ((head[5].toInt() and 0xFF) shl 16) or ((head[6].toInt() and 0xFF) shl 8) or (head[7].toInt() and 0xFF)
        if (type != 0 || length != 34) return false
        if (samples < 0 || samples >= (1L shl 36)) return false
        // STREAMINFO from byte 8: 16+16+24+24 bits, then 20 bits rate, 3 channels, 5 depth, 36 samples.
        val at = 8 + 13
        head[at] = ((head[at].toInt() and 0xF0) or ((samples ushr 32).toInt() and 0x0F)).toByte()
        head[at + 1] = (samples ushr 24).toByte()
        head[at + 2] = (samples ushr 16).toByte()
        head[at + 3] = (samples ushr 8).toByte()
        head[at + 4] = samples.toByte()
        return true
    }

    /** The length Android reads back from [f], in ms; -1 when it is no sound file to it. */
    private fun readBackMs(f: File): Long {
        val ex = MediaExtractor()
        return try {
            ex.setDataSource(f.absolutePath)
            if (ex.trackCount < 1) return -1
            val format = ex.getTrackFormat(0)
            if (format.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") != true) return -1
            if (format.containsKey(MediaFormat.KEY_DURATION)) format.getLong(MediaFormat.KEY_DURATION) / 1000 else -1
        } catch (t: Throwable) {
            -1
        } finally {
            runCatching { ex.release() }
        }
    }
}
