package com.sysadmindoc.ruledeck.core.shot

import java.io.ByteArrayOutputStream

/** Puts XMP (and EXIF) into a WebP or JPEG file and reads it back, without touching the picture. */
object ShotContainer {
    private class Chunk(val name: String, val data: ByteArray)

    fun isWebp(b: ByteArray) = b.size > 12 && ascii(b, 0) == "RIFF" && ascii(b, 8) == "WEBP"

    fun isJpeg(b: ByteArray) = b.size > 4 && b[0] == 0xFF.toByte() && b[1] == 0xD8.toByte()

    private fun ascii(b: ByteArray, at: Int) = String(b, at, 4, Charsets.ISO_8859_1)

    private fun le32(b: ByteArray, at: Int) = (b[at].toInt() and 0xFF) or ((b[at + 1].toInt() and 0xFF) shl 8) or
        ((b[at + 2].toInt() and 0xFF) shl 16) or ((b[at + 3].toInt() and 0xFF) shl 24)

    private fun chunks(b: ByteArray): List<Chunk> {
        require(isWebp(b)) { "not a WebP file" }
        val end = minOf(b.size.toLong(), le32(b, 4).toLong() + 8).toInt()
        val out = ArrayList<Chunk>()
        var at = 12
        while (at + 8 <= end) {
            val size = le32(b, at + 4)
            require(size >= 0 && at + 8L + size <= end) { "damaged WebP chunk" }
            out += Chunk(ascii(b, at), b.copyOfRange(at + 8, at + 8 + size))
            at += 8 + size + (size and 1)
        }
        return out
    }

    /**
     * @param exif the TIFF block, without the JPEG prefix `Exif\0\0`
     */
    fun withXmpWebp(file: ByteArray, xmp: String, exif: ByteArray?, width: Int, height: Int): ByteArray {
        val present = chunks(file).filter { it.name != "XMP " && it.name != "EXIF" }
        val image = present.filter { it.name != "VP8X" }
        var flags = present.firstOrNull { it.name == "VP8X" }?.data?.get(0)?.toInt() ?: 0
        if (image.any { it.name == "ICCP" }) flags = flags or 0x20
        if (image.any { it.name == "ALPH" }) flags = flags or 0x10
        flags = (flags or 0x04) and 0x08.inv()
        if (exif != null) flags = flags or 0x08
        val header = ByteArray(10)
        header[0] = flags.toByte()
        for (i in 0..2) {
            header[4 + i] = ((width - 1) shr (8 * i)).toByte()
            header[7 + i] = ((height - 1) shr (8 * i)).toByte()
        }
        val all = listOf(Chunk("VP8X", header)) + image +
            listOfNotNull(exif?.let { Chunk("EXIF", it) }) + Chunk("XMP ", xmp.toByteArray())
        val body = ByteArrayOutputStream(file.size + xmp.length * 2 + 64)
        body.write("WEBP".toByteArray())
        all.forEach { chunk ->
            body.write(chunk.name.toByteArray(Charsets.ISO_8859_1))
            body.write(le32(chunk.data.size))
            body.write(chunk.data)
            if (chunk.data.size and 1 == 1) body.write(0)
        }
        val out = ByteArrayOutputStream(body.size() + 8)
        out.write("RIFF".toByteArray())
        out.write(le32(body.size()))
        body.writeTo(out)
        return out.toByteArray()
    }

    private fun le32(v: Int) = ByteArray(4) { (v shr (8 * it)).toByte() }

    /** The segments of a JPEG before the picture data: marker, start of the payload, its length. */
    private inline fun segments(b: ByteArray, each: (marker: Int, start: Int, length: Int) -> Unit) {
        var at = 2
        while (at + 4 <= b.size && b[at] == 0xFF.toByte()) {
            val marker = b[at + 1].toInt() and 0xFF
            if (marker == 0xDA || marker == 0xD9) return
            val size = ((b[at + 2].toInt() and 0xFF) shl 8) or (b[at + 3].toInt() and 0xFF)
            if (size < 2 || at + 2 + size > b.size) return
            each(marker, at + 4, size - 2)
            at += 2 + size
        }
    }

    private fun startsWith(b: ByteArray, at: Int, length: Int, prefix: ByteArray) =
        length >= prefix.size && prefix.indices.all { b[at + it] == prefix[it] }

    fun jpegExif(b: ByteArray): ByteArray? {
        if (!isJpeg(b)) return null
        segments(b) { marker, start, length ->
            if (marker == 0xE1 && startsWith(b, start, length, EXIF_PREFIX)) return b.copyOfRange(start + 6, start + length)
        }
        return null
    }

    /** Null when the text is too long for the one segment a JPEG has for it. */
    fun withXmpJpeg(file: ByteArray, xmp: String): ByteArray? {
        require(isJpeg(file)) { "not a JPEG file" }
        val payload = XMP_PREFIX + xmp.toByteArray()
        if (payload.size + 2 > 0xFFFF) return null
        var at = 2
        segments(file) { marker, start, length -> if (marker == 0xE0 || (marker == 0xE1 && startsWith(file, start, length, EXIF_PREFIX))) at = start + length }
        val size = payload.size + 2
        // One array, not a chain of copies: a scrollshot has tens of megabytes.
        val out = ByteArray(file.size + 4 + payload.size)
        file.copyInto(out, 0, 0, at)
        byteArrayOf(0xFF.toByte(), 0xE1.toByte(), (size shr 8).toByte(), size.toByte()).copyInto(out, at)
        payload.copyInto(out, at + 4)
        file.copyInto(out, at + 4 + payload.size, at, file.size)
        return out
    }

    fun readXmp(b: ByteArray): String? {
        if (isWebp(b)) return runCatching { chunks(b).firstOrNull { it.name == "XMP " }?.data?.let { String(it) } }.getOrNull()
        if (!isJpeg(b)) return null
        segments(b) { marker, start, length ->
            if (marker == 0xE1 && startsWith(b, start, length, XMP_PREFIX)) {
                return String(b, start + XMP_PREFIX.size, length - XMP_PREFIX.size)
            }
        }
        return null
    }

    private val EXIF_PREFIX = "Exif\u0000\u0000".toByteArray()
    private val XMP_PREFIX = "http://ns.adobe.com/xap/1.0/\u0000".toByteArray()
}
