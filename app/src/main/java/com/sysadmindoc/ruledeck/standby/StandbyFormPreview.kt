package com.sysadmindoc.ruledeck.standby

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.View
import com.sysadmindoc.ruledeck.core.dialog.FormPreview
import java.time.LocalDateTime
import kotlin.math.min

/**
 * The live preview in the settings form of 常時表示 (`{"type":"preview","kind":"standby"}`): the clock
 * as it will stand on the folded screen — once quiet and once with a notification and its frame —
 * on the half-unfolded and on the fully unfolded screen, each a small copy of the real picture,
 * drawn by the layer's own [StandbyClockView] from the values the form holds at that moment.
 *
 * The form hands over its values under its own keys. Those are the argument names of
 * `standby.config` or the project's variable names (`Joji_DarkSec` for `dark_sec`), and the three
 * lists may come as single fields (`lux1` … `lux4`, `backlight1` … `backlight5`, `text1` … `text5`);
 * all of these are understood.
 */
class StandbyFormPreview(context: Context) : FormPreview {

    private class Screen(val width: Float, val height: Float, val notice: Boolean)

    private val screens = listOf(
        Screen(1008f, 2232f, false), Screen(1008f, 2232f, true), Screen(2048f, 2232f, false), Screen(3184f, 2232f, false),
    )
    private val painter = StandbyClockView(context)
    private val edge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.rgb(90, 90, 90)
    }
    private val sample = StandbyClockView.Notice("sample", Color.rgb(0, 200, 255), "白い熊", "明日の朝稽古は七時からです。")
    private var config = StandbyController.config()

    override val view: View = object : View(context) {
        override fun onDraw(canvas: Canvas) {
            val w = width.toFloat()
            val h = height.toFloat()
            if (w <= 0f || h <= 0f) return
            val gap = 150f
            // One row if the copies stay tall in it, otherwise two: three above, the wide one below.
            val one = min(h / 2232f, w / (screens.sumOf { it.width.toDouble() }.toFloat() + gap * 3))
            val two = min((h / (2232f * 2 + gap)), w / (1008f * 2 + 2048f + gap * 2))
            val rows = if (one >= two) listOf(screens) else listOf(screens.take(3), screens.drop(3))
            val scale = if (one >= two) one else two
            edge.strokeWidth = 2f / scale
            painter.config = config
            painter.texts = StandbyKanji.texts(LocalDateTime.now(), 73)
            painter.place = StandbyShift.STILL
            painter.move = PREVIEW_MOVE
            painter.strength = 1f
            painter.level = config.backlight.getOrElse(2) { 0f }
            canvas.save()
            canvas.scale(scale, scale)
            val rowsHeight = rows.size * 2232f + (rows.size - 1) * gap
            var y = (h / scale - rowsHeight) / 2f
            for (row in rows) {
                val rowWidth = row.sumOf { it.width.toDouble() }.toFloat() + gap * (row.size - 1)
                var x = (w / scale - rowWidth) / 2f
                for (screen in row) {
                    canvas.save()
                    canvas.translate(x, y)
                    canvas.clipRect(0f, 0f, screen.width, screen.height)
                    canvas.drawColor(Color.BLACK)
                    painter.notice = if (screen.notice) sample else null
                    painter.frameOn = screen.notice
                    painter.render(canvas, screen.width, screen.height)
                    canvas.restore()
                    canvas.drawRoundRect(RectF(x, y, x + screen.width, y + screen.height), 60f, 60f, edge)
                    x += screen.width + gap
                }
                y += 2232f + gap
            }
            canvas.restore()
        }
    }

    override fun update(values: Map<String, String>) {
        config = StandbyConfig.fromArgs(arguments(values), StandbyController.config())
        view.invalidate()
    }

    private companion object {
        /** One fixed move, so that the preview does not jump while a value is being set. */
        const val PREVIEW_MOVE = 3L

        val NAMES: Map<String, String> = StandbyConfig.KEYS.associateBy { it.replace("_", "") }

        /** The form's values under the argument names of `standby.config`. */
        fun arguments(values: Map<String, String>): Map<String, String> {
            val plain = HashMap<String, String>()
            for ((key, value) in values) {
                plain[key.trim().removePrefix("%").lowercase().removePrefix("joji_").replace("_", "")] = value
            }
            val out = HashMap<String, String>()
            for ((short, name) in NAMES) plain[short]?.let { out[name] = it }
            for ((list, size) in listOf("lux" to 4, "backlight" to 5, "text" to 5)) {
                val parts = (1..size).map { plain["$list$it"] }
                if (parts.all { !it.isNullOrBlank() }) out[list] = parts.joinToString(",")
            }
            return out
        }
    }
}
