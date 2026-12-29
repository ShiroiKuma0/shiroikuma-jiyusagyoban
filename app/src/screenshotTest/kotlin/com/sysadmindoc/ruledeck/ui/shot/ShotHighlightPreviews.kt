package com.sysadmindoc.ruledeck.ui.shot

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.tooling.preview.Preview
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.core.shot.ShotOptions
import com.sysadmindoc.ruledeck.core.shot.ShotRect
import com.sysadmindoc.ruledeck.core.shot.ShotStroke
import com.sysadmindoc.ruledeck.core.shot.ShotTag
import com.sysadmindoc.ruledeck.core.shot.ShotWord
import com.sysadmindoc.ruledeck.core.shot.ShotWords
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import kotlin.math.cos
import kotlin.math.sin

private val TEXT = listOf(
    "The screenshot knows where it came", "from. A tap marks the whole sentence,", "and a finger drawn over the text marks", "exactly these words. Nothing else is",
    "touched, and the letters stay readable.", "", "下線ではなく、マーカーで塗ります。文字は黒に", "なります。もう一つの文です。",
)

/** A made-up page, drawn and measured the way an app reports its words. */
private fun page(width: Int, height: Int, ground: Int, ink: Int): Pair<Bitmap, List<ShotWord>> {
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(ground)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textSize = width / 19f; color = ink }
    val words = ArrayList<ShotWord>()
    var y = height / 5f
    TEXT.forEachIndexed { row, line ->
        var x = width * 0.05f
        line.split(' ').filter { it.isNotEmpty() }.forEach { word ->
            canvas.drawText(word, x, y, paint)
            val w = paint.measureText(word)
            words += ShotWord(word, ShotRect(x.toInt(), (y - paint.textSize).toInt(), (x + w).toInt(), (y + paint.textSize * 0.28f).toInt()), if (row < 5) 0 else 1)
            x += w + paint.measureText(" ")
        }
        y += paint.textSize * 1.4f
    }
    return bitmap to words
}

private val OPTIONS = ShotOptions(directory = "/a", originals = ShotOptions.DELETE, penWidth = 9.8f, sendTask = "送る")

private val TAGS = listOf(
    ShotTag("哲学", listOf("philosophy"), "Subjects"), ShotTag("相撲", listOf("Sumō", "sumo"), "Subjects"), ShotTag("cars", emptyList(), "Subjects"),
    ShotTag("日本", listOf("Japan"), "Places"), ShotTag("Praha", listOf("Prague"), "Places"),
)

/** A ring as a finger draws it: not quite round, and its ends overlap. */
private fun ring(width: Int, height: Int): ShotStroke {
    val angles = (0..64).map { it / 64f * 6.9f - 2.4f }
    return ShotStroke(
        FloatArray(65) { width * 0.62f + cos(angles[it]) * width * (0.2f + it * 0.0005f) },
        FloatArray(65) { height * 0.25f + sin(angles[it]) * height * (0.085f + it * 0.0002f) },
    )
}

private fun underline(width: Int, height: Int) =
    ShotStroke(FloatArray(20) { width * (0.06f + it * 0.02f) }, FloatArray(20) { height * 0.6f + (it % 3) * 4f })

@Composable
private fun Window(
    width: Int, height: Int, ground: Int, ink: Int, marked: Boolean, drawn: Boolean = false, from: Int = 0,
    cut: Boolean = false, share: Boolean = false,
) {
    val model = remember {
        ShotHighlightModel().apply {
            val (picture, words) = page(width, height, ground, ink)
            val units = ShotWords.units(words)
            val second = ShotWords.sentenceAt(units, units.indexOfFirst { it.text == "marks" })
            val japanese = ShotWords.sentenceAt(units, units.indexOfFirst { it.text == "塗" })
            show(picture, units, if (marked) listOf(second, japanese) else emptyList(),
                if (drawn) listOf(ring(width, height), underline(width, height)) else emptyList(),
                if (drawn) ShotHighlightModel.Tool.PEN else ShotHighlightModel.Tool.TEXT, from,
                // The part round the text; the Japanese sentence is something to look up.
                cut = if (cut) ShotRect((width * 0.02f).toInt(), (height * 0.12f).toInt(), (width * 0.97f).toInt(), (height * 0.62f).toInt()) else null,
                list = TAGS, lookups = if (cut && marked) listOf(japanese) else emptyList())
            if (cut) {
                note = "The marker turns the letters black."
                tags += listOf("哲学", "cars")
            }
            if (share) {
                saving(true)
                saveDirectory = "/sdcard/tmp"
            }
        }
    }
    RuleDeckTheme { ShotHighlightScreen(model, if (share) OPTIONS.copy(share = true) else OPTIONS, onSave = {}, onSend = {}, onCancel = {}) }
}

@PreviewTest
@Preview(name = "folded, dark page, marked", widthDp = 413, heightDp = 915)
@Composable
fun ShotHighlightFoldedPreview() = Window(1008, 2232, Color.BLACK, Color.YELLOW, true)

@PreviewTest
@Preview(name = "two panels, light page, marked", widthDp = 840, heightDp = 915)
@Composable
fun ShotHighlightLightPreview() = Window(2048, 2232, Color.WHITE, Color.rgb(30, 30, 30), true)

@PreviewTest
@Preview(name = "folded, nothing marked, Japanese", widthDp = 413, heightDp = 915, locale = "ja")
@Composable
fun ShotHighlightEmptyPreview() = Window(1008, 2232, Color.BLACK, Color.YELLOW, false)

@PreviewTest
@Preview(name = "folded, dark page, drawn with the pen", widthDp = 413, heightDp = 915)
@Composable
fun ShotHighlightPenPreview() = Window(1008, 2232, Color.BLACK, Color.YELLOW, false, drawn = true)

@PreviewTest
@Preview(name = "two panels, light page, marked and drawn, Japanese", widthDp = 840, heightDp = 915, locale = "ja")
@Composable
fun ShotHighlightPenLightPreview() = Window(2048, 2232, Color.WHITE, Color.rgb(30, 30, 30), true, drawn = true)

@PreviewTest
@Preview(name = "folded, a whole page, begun at the reading place", widthDp = 413, heightDp = 915)
@Composable
fun ShotHighlightPagePreview() = Window(1008, 9000, Color.WHITE, Color.rgb(30, 30, 30), true, from = 1500)

@PreviewTest
@Preview(name = "folded, cut to a part, a note, two tags, two markers", widthDp = 413, heightDp = 915)
@Composable
fun ShotHighlightCutPreview() = Window(1008, 2232, Color.WHITE, Color.rgb(30, 30, 30), true, cut = true)

@PreviewTest
@Preview(name = "folded, opened to share, Japanese", widthDp = 413, heightDp = 915, locale = "ja")
@Composable
fun ShotHighlightSharePreview() = Window(1008, 2232, Color.BLACK, Color.YELLOW, true, share = true)

@PreviewTest
@Preview(name = "two panels, opened to share, Czech", widthDp = 840, heightDp = 915, locale = "cs")
@Composable
fun ShotHighlightShareWidePreview() = Window(2048, 2232, Color.WHITE, Color.rgb(30, 30, 30), true, cut = true, share = true)

@PreviewTest
@Preview(name = "the tags of the list as chips", widthDp = 413, heightDp = 500)
@Composable
fun ShotTagsDialogPreview() = RuleDeckTheme { ShotTagsDialog(TAGS, listOf("相撲"), {}, {}) }
