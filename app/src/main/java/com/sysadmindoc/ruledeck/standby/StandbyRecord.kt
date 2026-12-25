package com.sysadmindoc.ruledeck.standby

import android.content.Context
import java.io.File
import java.io.FileWriter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * The wear record of 常時表示: what stood where, minute by minute, so that the burn-in protection can
 * be judged from what the panel really showed instead of from a guess. One file per night in the
 * app's own files, `standby/wear_<date>.tsv` (the date is the evening's: a night after midnight
 * still belongs to the day before). Tab-separated, one row per event:
 *
 *     time  event  screen  mode  lit  step  lux  backlight  strength  detail
 *
 * `event` is `draw` (a picture was drawn: `detail` lists every line as
 * `font:left,top,width,height:text`, joined by ` | `) or the name of a change (`up`, `gone`, `lit`,
 * `dark`, `arm`, `disarm`, `unlock`, `leave`, `covered`, …) with its reason in `detail`.
 *
 * Never a “.log” file: EMUI's nightly clean-up deletes those. The file is opened per row, so a file
 * deleted under us simply starts again.
 */
class StandbyRecord(context: Context) {
    private val directory = File(context.getExternalFilesDir(null) ?: context.filesDir, "standby")
    private val stamp = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val day = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun write(
        event: String, screen: String, mode: String, lit: Boolean, step: Int, lux: Float,
        backlight: Float, strength: Float, detail: String,
    ) {
        runCatching {
            val now = LocalDateTime.now()
            directory.mkdirs()
            val file = File(directory, "wear_${now.minusHours(12).format(day)}.tsv")
            val fresh = !file.exists()
            FileWriter(file, true).use { out ->
                if (fresh) out.write("time\tevent\tscreen\tmode\tlit\tstep\tlux\tbacklight\tstrength\tdetail\n")
                out.write(
                    listOf(
                        now.format(stamp), event, screen, mode, if (lit) "1" else "0", step.toString(),
                        "%.1f".format(java.util.Locale.ROOT, lux), "%.1f".format(java.util.Locale.ROOT, backlight),
                        "%.2f".format(java.util.Locale.ROOT, strength), detail.replace('\t', ' ').replace('\n', ' '),
                    ).joinToString("\t") + "\n",
                )
            }
        }
    }

    companion object {
        fun lines(drawn: List<StandbyClockView.Drawn>): String =
            drawn.joinToString(" | ") { "${it.font}:${it.left},${it.top},${it.width},${it.height}:${it.text}" }
    }
}
