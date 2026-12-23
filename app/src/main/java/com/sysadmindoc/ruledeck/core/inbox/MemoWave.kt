package com.sysadmindoc.ruledeck.core.inbox

import android.media.AudioFormat
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteOrder
import kotlin.math.abs

/** How long a recording is and, where it could be read, how loud it is along its length. */
data class MemoWave(val millis: Long, val peaks: List<Float>)

/**
 * The picture of a memo's recording, read from the file itself — never invented. A 16-bit PCM WAV
 * is read directly; any other format (the memos are FLAC) is decoded by the phone's own codec. A
 * recording that cannot be decoded gives its length alone.
 */
object MemoWaves {
    const val BARS = 28
    private const val SLICE_MS = 20
    private const val TIMEOUT_US = 5_000L

    fun read(path: String): MemoWave? {
        val file = File(path)
        if (!file.isFile || file.length() < 12) return null
        return runCatching { wav(file) }.getOrNull() ?: runCatching { decoded(path) }.getOrNull() ?: runCatching { lengthOnly(path) }.getOrNull()
    }

    /** Decode the first audio track and keep only the loudest sample of every [SLICE_MS] of it. */
    private fun decoded(path: String): MemoWave? {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        try {
            extractor.setDataSource(path)
            val track = (0 until extractor.trackCount).firstOrNull {
                extractor.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            } ?: return null
            extractor.selectTrack(track)
            val format = extractor.getTrackFormat(track)
            val decoder = MediaCodec.createDecoderByType(format.getString(MediaFormat.KEY_MIME)!!)
            codec = decoder
            decoder.configure(format, null, null, 0)
            decoder.start()
            var rate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            var channels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
            val slices = ArrayList<Float>()
            var frames = 0L
            var peak = 0
            var inSlice = 0
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            // A codec that stops answering must not hold the reader for ever.
            var idle = 0
            while (idle < 200) {
                if (!inputDone) {
                    val i = decoder.dequeueInputBuffer(TIMEOUT_US)
                    if (i >= 0) {
                        val n = extractor.readSampleData(decoder.getInputBuffer(i)!!, 0)
                        if (n < 0) {
                            decoder.queueInputBuffer(i, 0, 0, 0, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(i, 0, n, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }
                val o = decoder.dequeueOutputBuffer(info, TIMEOUT_US)
                if (o == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                    val f = decoder.outputFormat
                    rate = f.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                    channels = f.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    val pcm = if (f.containsKey(MediaFormat.KEY_PCM_ENCODING)) f.getInteger(MediaFormat.KEY_PCM_ENCODING) else AudioFormat.ENCODING_PCM_16BIT
                    if (pcm != AudioFormat.ENCODING_PCM_16BIT) return null
                }
                if (o < 0) { idle++; continue }
                idle = 0
                val buffer = decoder.getOutputBuffer(o)!!.order(ByteOrder.nativeOrder())
                buffer.position(info.offset).limit(info.offset + info.size)
                val samples = buffer.asShortBuffer()
                val perSlice = maxOf(1, rate * SLICE_MS / 1000)
                while (samples.remaining() >= channels) {
                    repeat(channels) { peak = maxOf(peak, abs(samples.get().toInt())) }
                    frames++
                    if (++inSlice >= perSlice) { slices += peak / 32768f; peak = 0; inSlice = 0 }
                }
                decoder.releaseOutputBuffer(o, false)
                if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM != 0) {
                    if (inSlice > 0) slices += peak / 32768f
                    return MemoWave(frames * 1000 / rate, bars(slices))
                }
            }
            return null
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            extractor.release()
        }
    }

    /** At most [BARS] bars out of the slices: the loudest slice of each stretch, the loudest bar being 1. */
    internal fun bars(slices: List<Float>): List<Float> {
        val n = minOf(BARS, slices.size)
        if (n == 0) return emptyList()
        val out = List(n) { i -> slices.subList(i * slices.size / n, (i + 1) * slices.size / n).max() }
        val top = out.max()
        return if (top <= 0f) out else out.map { it / top }
    }

    private fun lengthOnly(path: String): MemoWave? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(path)
            val ms = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: return null
            MemoWave(ms, emptyList())
        } finally {
            runCatching { retriever.release() }
        }
    }

    /** The chunks of a RIFF file are walked, so a header of any length is read right. */
    internal fun wav(file: File): MemoWave? = RandomAccessFile(file, "r").use { f ->
        val head = ByteArray(12)
        f.readFully(head)
        if (String(head, 0, 4, Charsets.US_ASCII) != "RIFF" || String(head, 8, 4, Charsets.US_ASCII) != "WAVE") return null
        var channels = 0
        var rate = 0
        var bits = 0
        var format = 0
        while (f.filePointer + 8 <= f.length()) {
            val h = ByteArray(8)
            f.readFully(h)
            val id = String(h, 0, 4, Charsets.US_ASCII)
            val size = le32(h, 4)
            when (id) {
                "fmt " -> {
                    val b = ByteArray(minOf(size, 16L).toInt())
                    f.readFully(b)
                    if (b.size < 16) return null
                    format = le16(b, 0); channels = le16(b, 2); rate = le32(b, 4).toInt(); bits = le16(b, 14)
                    f.seek(f.filePointer + (size - b.size) + (size and 1))
                }
                "data" -> {
                    if (format != 1 || bits != 16 || channels < 1 || rate < 1) return null
                    // A recorder that was cut off leaves a length of 0 or of all ones: read to the end.
                    val left = f.length() - f.filePointer
                    val bytes = if (size <= 0 || size > left) left else size
                    return peaks(f, bytes, channels, rate)
                }
                else -> f.seek(f.filePointer + size + (size and 1))
            }
        }
        null
    }

    private fun peaks(f: RandomAccessFile, bytes: Long, channels: Int, rate: Int): MemoWave {
        val frame = 2 * channels
        val frames = bytes / frame
        if (frames <= 0) return MemoWave(0, emptyList())
        val millis = frames * 1000 / rate
        val per = maxOf(1L, frames / BARS)
        val bars = minOf(BARS.toLong(), frames).toInt()
        // At most 2000 frames are looked at per bar, spread over it: enough for a picture, and a
        // memo of an hour costs no more than one of ten seconds.
        val step = maxOf(1L, per / 2000)
        val start = f.filePointer
        val sample = ByteArray(2)
        val out = FloatArray(bars)
        for (i in 0 until bars) {
            var peak = 0
            var n = 0L
            while (n < per) {
                f.seek(start + (i * per + n) * frame)
                f.readFully(sample)
                val v = abs(((sample[1].toInt() shl 8) or (sample[0].toInt() and 0xFF)).toShort().toInt())
                if (v > peak) peak = v
                n += step
            }
            out[i] = peak / 32768f
        }
        val top = out.max()
        return MemoWave(millis, if (top <= 0f) out.toList() else out.map { it / top })
    }

    private fun le16(b: ByteArray, at: Int): Int = (b[at].toInt() and 0xFF) or ((b[at + 1].toInt() and 0xFF) shl 8)
    private fun le32(b: ByteArray, at: Int): Long =
        (le16(b, at).toLong()) or (le16(b, at + 2).toLong() shl 16)
}
