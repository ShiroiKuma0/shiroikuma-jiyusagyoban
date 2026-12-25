package com.sysadmindoc.ruledeck.standby

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File

/**
 * The light every area of the panel has received from 常時表示 — so that wear is known instead of
 * guessed (白い熊, 2026-12-25). The screen is divided into cells of [CELL] × [CELL] px; for every
 * picture the layer shows, each cell gets
 *
 *     the share of the cell that was lit  ×  the minutes it was shown  ×  the backlight in percent  ×  the strength of the yellow
 *
 * added to its sum. The unit is therefore “minutes at full backlight, times a hundred”: an hour at
 * 1 % counts as much as 36 seconds at 100 %. One file per screen size (the three fold states wear
 * different pixels), `standby/dose_<width>x<height>.bin` in the app's own files — never a “.log”.
 */
class StandbyDose private constructor(private val file: File, val columns: Int, val rows: Int) {

    private val light = FloatArray(columns * rows)

    /** Minutes the layer was lit on this screen, whatever the brightness. */
    var minutes: Float = 0f
        private set
    private var unsaved = 0

    /**
     * @param coverage per cell how much of it is lit, 0..255, [columns] × [rows].
     * @param minutes for how long the picture stood.
     * @param weight the backlight in percent times the strength of the yellow (0..1).
     */
    fun add(coverage: ByteArray, minutes: Float, weight: Float) {
        if (coverage.size != light.size || minutes <= 0f) return
        val factor = minutes * weight / 255f
        for (i in light.indices) {
            val lit = coverage[i].toInt() and 0xff
            if (lit != 0) light[i] += lit * factor
        }
        this.minutes += minutes
        if (++unsaved >= SAVE_EVERY) save()
    }

    fun save() {
        unsaved = 0
        runCatching {
            file.parentFile?.mkdirs()
            val fresh = File(file.path + ".new")
            DataOutputStream(fresh.outputStream().buffered()).use { out ->
                out.writeInt(MAGIC); out.writeInt(columns); out.writeInt(rows); out.writeFloat(minutes)
                for (value in light) out.writeFloat(value)
            }
            fresh.renameTo(file)
        }
    }

    /** The most any cell has received, the mean over all cells, and the share of cells ever lit. */
    class Summary(val most: Float, val mean: Float, val touched: Float, val minutes: Float)

    fun summary(): Summary {
        var most = 0f
        var sum = 0.0
        var touched = 0
        for (value in light) {
            if (value > most) most = value
            sum += value
            if (value > 0f) touched++
        }
        return Summary(most, (sum / light.size).toFloat(), touched.toFloat() / light.size, minutes)
    }

    /** The map, one pixel per cell: black where nothing was lit, through red and yellow to white at the most. */
    fun picture(): Bitmap {
        val most = summary().most.takeIf { it > 0f } ?: 1f
        val pixels = IntArray(light.size) { i ->
            val v = light[i] / most * 3f
            Color.rgb(
                (v.coerceIn(0f, 1f) * 255).toInt(), ((v - 1f).coerceIn(0f, 1f) * 255).toInt(), ((v - 2f).coerceIn(0f, 1f) * 255).toInt(),
            )
        }
        return Bitmap.createBitmap(pixels, columns, rows, Bitmap.Config.ARGB_8888)
    }

    companion object {
        const val CELL = 8
        private const val MAGIC = 0x4a4f4a49
        private const val SAVE_EVERY = 10

        /** The sums for a screen of [width] × [height] px: what the file holds, or a fresh start. */
        fun open(context: Context, width: Int, height: Int): StandbyDose {
            val directory = File(context.getExternalFilesDir(null) ?: context.filesDir, "standby")
            val columns = (width + CELL - 1) / CELL
            val rows = (height + CELL - 1) / CELL
            val dose = StandbyDose(File(directory, "dose_${width}x$height.bin"), columns, rows)
            runCatching {
                if (dose.file.isFile) DataInputStream(dose.file.inputStream().buffered()).use { input ->
                    if (input.readInt() == MAGIC && input.readInt() == columns && input.readInt() == rows) {
                        dose.minutes = input.readFloat()
                        for (i in dose.light.indices) dose.light[i] = input.readFloat()
                    }
                }
            }
            return dose
        }
    }
}
