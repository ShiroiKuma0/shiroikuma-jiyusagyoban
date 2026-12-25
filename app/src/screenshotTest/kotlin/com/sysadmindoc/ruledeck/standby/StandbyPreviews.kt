package com.sysadmindoc.ruledeck.standby

import android.graphics.Color
import android.graphics.Typeface
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import com.android.tools.screenshot.PreviewTest
import java.io.File
import java.time.LocalDateTime

/**
 * 常時表示, the always-on clock layer, at the real size of each of the Mate XT's three screens.
 *
 * The layer stands over the lock screen of a phone that is normally locked, so these renders are how
 * its picture is looked at from the PC and compared with the mock-ups 白い熊 chose from
 * (2026-12-24: folded “framed”, half unfolded “framed”, fully unfolded “as on the desktop”).
 *
 * The brush font is one 白い熊 imported on the phone and is not part of this repository; here it is
 * read from the workspace mirror when that is present. Without it the renders show the bold default
 * font — the geometry is still the real one.
 */
private val MOMENT: LocalDateTime = LocalDateTime.of(2026, 12, 24, 10, 54)

private val NOTICE = StandbyClockView.Notice(
    "shiroikuma.jami", Color.rgb(0, 200, 255), "白い熊", "明日の朝稽古は七時からです。場所はいつもの土俵で。",
)

private fun brush(): Typeface? {
    val fonts = File(System.getProperty("user.home"), "〇/[666] 私資料/[666][60792] 白い熊 自由作業盤/data/files/fonts")
    val file = fonts.listFiles()?.firstOrNull { it.name.contains("勘亭流") } ?: return null
    return runCatching { Typeface.createFromFile(file) }.getOrNull()
}

/** The picture of 1.6.0+007 and before: one block, filled, the time 80 % wide. */
private val BLOCK = StandbyConfig(shift = StandbyConfig.SHIFT_BLOCK, style = StandbyConfig.STYLE_FILLED, timeWidth = 80)

@Composable
private fun Clock(
    config: StandbyConfig = BLOCK,
    move: Long = 0L,
    place: StandbyShift.Place = StandbyShift.STILL,
    notice: StandbyClockView.Notice? = null,
    moment: LocalDateTime = MOMENT,
    strength: Float = 1f,
    charging: Boolean = false,
    battery: Int = 73,
) {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            StandbyClockView.brushOverride = brush()
            StandbyClockView(context).also {
                it.config = config
                it.texts = StandbyKanji.texts(moment, battery)
                it.place = place
                it.move = move
                it.notice = notice
                it.frameOn = notice != null
                it.strength = strength
                it.level = 2.6f
                it.charging = charging
            }
        },
    )
}

private const val FOLDED = "spec:width=1008px,height=2232px,dpi=160"
private const val HALF = "spec:width=2048px,height=2232px,dpi=160"
private const val FULL = "spec:width=3184px,height=2232px,dpi=160"

@PreviewTest
@Preview(name = "Folded — still", device = FOLDED)
@Composable
fun StandbyFoldedPreview() = Clock()

@PreviewTest
@Preview(name = "Folded — block moved", device = FOLDED)
@Composable
fun StandbyFoldedMovedPreview() = Clock(place = StandbyShift.place(StandbyConfig.SHIFT_BLOCK, 23, 0))

@PreviewTest
@Preview(name = "Folded — groups", device = FOLDED)
@Composable
fun StandbyFoldedGroupsPreview() = Clock(
    place = StandbyShift.place(StandbyConfig.SHIFT_GROUPS, 41, 2),
    moment = LocalDateTime.of(2026, 12, 24, 23, 7),
)

@PreviewTest
@Preview(name = "Folded — charging", device = FOLDED)
@Composable
fun StandbyFoldedChargingPreview() = Clock(charging = true)

@PreviewTest
@Preview(name = "Half unfolded — charging, notification", device = HALF)
@Composable
fun StandbyHalfChargingPreview() = Clock(charging = true, notice = NOTICE)

@PreviewTest
@Preview(name = "Fully unfolded — charging", device = FULL)
@Composable
fun StandbyFullChargingPreview() = Clock(charging = true)

@PreviewTest
@Preview(name = "Folded — notification", device = FOLDED)
@Composable
fun StandbyFoldedNoticePreview() = Clock(notice = NOTICE)

@PreviewTest
@Preview(name = "Folded — outline, dim", device = FOLDED)
@Composable
fun StandbyFoldedOutlinePreview() = Clock(config = BLOCK.copy(style = StandbyConfig.STYLE_OUTLINE), strength = 0.7f)

// ---- every part on its own, traced: the picture since 2026-12-25 ---------------------------------------

@PreviewTest
@Preview(name = "Parts — folded, move 3", device = FOLDED)
@Composable
fun StandbyPartsFoldedPreview() = Clock(config = StandbyConfig(), move = 3)

@PreviewTest
@Preview(name = "Parts — folded, move 4, notification", device = FOLDED)
@Composable
fun StandbyPartsFoldedNoticePreview() = Clock(config = StandbyConfig(), move = 4, notice = NOTICE)

private val MISSED = StandbyClockView.Notice("shiroikuma.denwa", Color.rgb(255, 0, 0), "でんわ 試験", "不在着信")
private val GREEN = StandbyClockView.Notice("com.whatsapp", Color.rgb(0, 0x60, 0), "WhatsApp 試験", "明日の朝稽古は七時からです。")
private val YELLOW = StandbyClockView.Notice("shiroikuma.jami", Color.rgb(255, 255, 0), "Jami 試験", "明日の朝稽古は七時からです。")

@PreviewTest
@Preview(name = "Parts — folded, move 4, notification in red (weak colour: heavy form)", device = FOLDED)
@Composable
fun StandbyPartsFoldedRedPreview() = Clock(config = StandbyConfig(), move = 4, notice = MISSED)

@PreviewTest
@Preview(name = "Parts — folded, move 4, notification in dark green (raised)", device = FOLDED)
@Composable
fun StandbyPartsFoldedGreenPreview() = Clock(config = StandbyConfig(), move = 4, notice = GREEN)

@PreviewTest
@Preview(name = "Parts — folded, move 4, notification in yellow", device = FOLDED)
@Composable
fun StandbyPartsFoldedYellowPreview() = Clock(config = StandbyConfig(), move = 4, notice = YELLOW)

@PreviewTest
@Preview(name = "Parts — folded, move 5, charging, full battery", device = FOLDED)
@Composable
fun StandbyPartsFoldedChargingPreview() = Clock(config = StandbyConfig(), move = 5, charging = true, notice = NOTICE, battery = 100)

@PreviewTest
@Preview(name = "Parts — folded, move 6, filled", device = FOLDED)
@Composable
fun StandbyPartsFoldedFilledPreview() = Clock(config = StandbyConfig(style = StandbyConfig.STYLE_FILLED), move = 6)

@PreviewTest
@Preview(name = "Parts — half unfolded, move 3, notification", device = HALF)
@Composable
fun StandbyPartsHalfPreview() = Clock(config = StandbyConfig(), move = 3, notice = NOTICE)

@PreviewTest
@Preview(name = "Parts — half unfolded, move 8", device = HALF)
@Composable
fun StandbyPartsHalfQuietPreview() = Clock(config = StandbyConfig(), move = 8)

@PreviewTest
@Preview(name = "Parts — fully unfolded, move 3, notification", device = FULL)
@Composable
fun StandbyPartsFullPreview() = Clock(config = StandbyConfig(), move = 3, notice = NOTICE)

@PreviewTest
@Preview(name = "Parts — fully unfolded, move 9", device = FULL)
@Composable
fun StandbyPartsFullQuietPreview() = Clock(config = StandbyConfig(), move = 9)

@PreviewTest
@Preview(name = "Half unfolded — still", device = HALF)
@Composable
fun StandbyHalfPreview() = Clock()

@PreviewTest
@Preview(name = "Half unfolded — notification", device = HALF)
@Composable
fun StandbyHalfNoticePreview() = Clock(notice = NOTICE)

@PreviewTest
@Preview(name = "Fully unfolded — still", device = FULL)
@Composable
fun StandbyFullPreview() = Clock()

@PreviewTest
@Preview(name = "Fully unfolded — notification, block moved", device = FULL)
@Composable
fun StandbyFullNoticePreview() = Clock(notice = NOTICE, place = StandbyShift.place(StandbyConfig.SHIFT_BLOCK, 23, 0))

/** The settings form's live preview at the width of the folded phone's form. */
@PreviewTest
@Preview(name = "Form preview", widthDp = 380, heightDp = 260)
@Composable
fun StandbyFormPreviewPreview() {
    AndroidView(
        modifier = Modifier.fillMaxSize(),
        factory = { context ->
            StandbyClockView.brushOverride = brush()
            StandbyFormPreview(context).also { it.update(mapOf("Joji_TimeWidth" to "80", "frame" to "12")) }.view
        },
    )
}
