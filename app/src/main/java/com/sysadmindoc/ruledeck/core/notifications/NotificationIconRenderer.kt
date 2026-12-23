package com.sysadmindoc.ruledeck.core.notifications

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.graphics.RectF
import android.graphics.Typeface
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import java.io.File

/**
 * Draws the launcher icon of 通知履歴 for one count, as 雷起動盤 shows it.
 *
 * Nothing new: the Ensō alone, bright. Otherwise the count in kanji, bright and edged in black,
 * over the Ensō dimmed, small enough to sit in the opening of the stroke — the Ensō stays an Ensō,
 * so the icon always reads as the same thing.
 */
object NotificationIconRenderer {
    const val SIZE = 768
    private const val BRIGHT = 0xFFFFFF00.toInt()
    private const val DIMMED = 0xFFAAAA00.toInt()

    /** How wide the number may become, as a share of the cell — the limit for a long count. */
    private const val NUMBER_SHARE = 0.68f

    /**
     * How tall a full-height kanji of the number stands, as a share of the cell. One size for every
     * count: a number scaled to fill the cell covered the opening of the brush stroke, and with it
     * what makes the picture an Ensō (白い熊, 2026-12-22).
     */
    private const val KANJI_SHARE = 0.38f

    /** The kanji the size is measured on: it fills its square, unlike 一 or 二. */
    private const val MEASURE = "五"

    /** The black edge round the number, as a share of the cell. */
    private const val EDGE_SHARE = 0.025f

    /** The space between two kanji, as a share of an em — their own squares would leave far more. */
    private const val GAP_EM = 0.03f
    private const val EM = 400f

    /** The PNG for [count], drawn once per count and font and kept in the cache directory. */
    fun file(context: Context, count: Int): File {
        val text = KanjiNumber.format(count)
        val font = fontFile(context)
        val dir = File(context.cacheDir, "notification-icon").apply { mkdirs() }
        val name = "icon-v2-${if (text.isEmpty()) "0" else count.coerceAtMost(100)}-${font.hashCode().toUInt().toString(16)}.png"
        val out = File(dir, name)
        if (out.length() > 0) return out
        val bitmap = render(context, text, typeface(font))
        val part = File(dir, "$name.part")
        part.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        part.renameTo(out)
        bitmap.recycle()
        return out
    }

    /**
     * The imported font the number is drawn in: the one chosen in the settings, else the first
     * imported font whose name says 相撲 or Sumo, else none (the system's bold face).
     */
    fun fontFile(context: Context): String {
        val chosen = NotificationHistory.iconFont(context)
        if (chosen.isNotEmpty()) return chosen
        return ThemeStore.availableFonts().map { it.fileName }
            .firstOrNull { it.contains("相撲") || it.contains("sumo", ignoreCase = true) }.orEmpty()
    }

    private fun typeface(fileName: String): Typeface =
        (if (fileName.isEmpty()) null else ThemeStore.typeface(fileName)) ?: Typeface.DEFAULT_BOLD

    fun render(context: Context, text: String, typeface: Typeface): Bitmap {
        val out = Bitmap.createBitmap(SIZE, SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val enso = BitmapFactory.decodeResource(context.resources, R.drawable.enso)
        val tint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            colorFilter = PorterDuffColorFilter(if (text.isEmpty()) BRIGHT else DIMMED, PorterDuff.Mode.SRC_IN)
        }
        canvas.drawBitmap(enso, null, RectF(0f, 0f, SIZE.toFloat(), SIZE.toFloat()), tint)
        if (text.isEmpty()) return out

        val number = packed(text, typeface)
        val bounds = RectF().also { number.computeBounds(it, true) }
        if (bounds.isEmpty) return out
        val tall = RectF().also { packed(MEASURE, typeface).computeBounds(it, true) }.height()
            .takeIf { it > 0f } ?: bounds.height()
        val scale = minOf(SIZE * KANJI_SHARE / tall, SIZE * NUMBER_SHARE / bounds.width())
        number.transform(
            Matrix().apply {
                postTranslate(-bounds.centerX(), -bounds.centerY())
                postScale(scale, scale)
                postTranslate(SIZE / 2f, SIZE / 2f)
            },
        )
        val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = SIZE * EDGE_SHARE * 2
            strokeJoin = Paint.Join.ROUND
            color = Color.BLACK
        }
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL; color = BRIGHT }
        canvas.drawPath(number, edge)
        canvas.drawPath(number, fill)
        return out
    }

    /** The kanji of [text] side by side, each moved up to the ink of the one before it. */
    private fun packed(text: String, typeface: Typeface): Path {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.typeface = typeface; textSize = EM }
        val glyphs = text.map { ch ->
            val path = Path()
            paint.getTextPath(ch.toString(), 0, 1, 0f, 0f, path)
            path to RectF().also { path.computeBounds(it, true) }
        }.filter { !it.second.isEmpty }
        val height = glyphs.maxOfOrNull { it.second.height() } ?: return Path()
        val whole = Path()
        var x = 0f
        for ((path, box) in glyphs) {
            path.offset(x - box.left, (height - box.height()) / 2f - box.top)
            whole.addPath(path)
            x += box.width() + EM * GAP_EM
        }
        return whole
    }
}
