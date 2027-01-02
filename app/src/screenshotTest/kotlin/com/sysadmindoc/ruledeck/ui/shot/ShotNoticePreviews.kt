package com.sysadmindoc.ruledeck.ui.shot

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.android.tools.screenshot.PreviewTest
import com.sysadmindoc.ruledeck.scenes.ShotNotice

private val look = ShotNotice.Look(0xFFFFFF00.toInt(), 0xFF000000.toInt())
private const val NAME = "2027-01-02_14-30-05 mobilmania.cz -- [06][277] [76].webp"
private val CATEGORIES = listOf(
    "[06][742][227][719] 日本語の言葉", "[06][742][607][00] 書籍の一節", "[06][742][60] 地図", "[06][742][414] やり取り",
    "[06][742][17][193] 動画の一場面", "[06][742][263] あの日の一枚", "[06][742][332] 読み物", "[06][742][314] 読み取り", "[06][742][021] その他",
)
private val taps = object : ShotNotice.Taps {
    override fun delete() {}
    override fun rename() {}
    override fun move() {}
    override fun ok() {}
}

/** A page as a screenshot shows it: tall and narrow, with a highlight and a picture. */
private fun page(): Bitmap = Bitmap.createBitmap(126, 279, Bitmap.Config.ARGB_8888).also { b ->
    val c = Canvas(b)
    c.drawColor(0xFFE8E8E2.toInt())
    val p = Paint()
    for (i in 0 until 26) {
        val y = 10f + i * 10
        when (i) {
            4, 5 -> { p.color = 0xFFFFEB00.toInt(); c.drawRect(8f, y - 2, 118f, y + 6, p); p.color = 0xFF5A5A5A.toInt(); c.drawRect(8f, y, 118f, y + 4, p) }
            in 8..12 -> { p.color = 0xFF7896BE.toInt(); c.drawRect(8f, y, 118f, y + 10, p) }
            else -> { p.color = 0xFF787878.toInt(); c.drawRect(8f, y, 118f - i * 7 % 30, y + 4, p) }
        }
    }
}

@PreviewTest
@Preview(name = "the bar after filing: three languages, without a thumbnail, rename, move", widthDp = 400, heightDp = 1130)
@Composable
fun ShotNoticePreview() = Column(Modifier.background(Color(0xFF202020)).padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
    val width = with(LocalDensity.current) { 384.dp.roundToPx() }
    listOf(
        Triple("Filed in 切り抜き › 読み物", listOf("Delete", "Rename", "Move", "OK"), true),
        Triple("切り抜き › 読み物 に整理しました", listOf("削除", "改名", "移動", "OK"), true),
        Triple("Zařazeno do: 切り抜き › 読み物", listOf("Smazat", "Přejmenovat", "Přesunout", "OK"), true),
        Triple("Filed in 切り抜き › あの日の一枚", listOf("Delete", "Rename", "Move", "OK"), false),
    ).forEach { (title, words, thumb) ->
        AndroidView({ context ->
            ShotNotice.bar(context, look, width, title, if (thumb) NAME else "2019-08-14 白い熊 百万瞬間 -- [06][277].webp", if (thumb) page() else null, words, 0, taps) {}
        }, Modifier.width(384.dp))
    }
    AndroidView({ context ->
        ShotNotice.renameForm(context, look, width, "2027-01-02_14-30-05", "mobilmania.cz – Mate XT review", " -- [06][277] [76].webp", {}) {}
    }, Modifier.width(384.dp))
    AndroidView({ context -> ShotNotice.moveForm(context, look, width, CATEGORIES, "[06][742][332] 読み物", {}) {} }, Modifier.width(384.dp))
}
