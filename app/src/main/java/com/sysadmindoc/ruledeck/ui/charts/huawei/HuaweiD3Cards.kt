package com.sysadmindoc.ruledeck.ui.charts.huawei

import com.sysadmindoc.ruledeck.core.time.atOwn
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.sysadmindoc.ruledeck.ui.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp
import com.sysadmindoc.ruledeck.core.huawei.HuaweiEcg
import com.sysadmindoc.ruledeck.ui.charts.BandText
import com.sysadmindoc.ruledeck.ui.charts.BloodPressureChart
import com.sysadmindoc.ruledeck.ui.charts.ChartCard
import com.sysadmindoc.ruledeck.ui.charts.ChartPalette
import com.sysadmindoc.ruledeck.ui.charts.InfoBody
import com.sysadmindoc.ruledeck.ui.charts.InfoHeading
import com.sysadmindoc.ruledeck.ui.charts.Loc
import com.sysadmindoc.ruledeck.ui.charts.LocalBandLanguage
import com.sysadmindoc.ruledeck.ui.charts.LocalChartStyle
import com.sysadmindoc.ruledeck.ui.charts.NoteText
import com.sysadmindoc.ruledeck.ui.charts.SectionCard
import com.sysadmindoc.ruledeck.ui.charts.SectionTitle
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.sysadmindoc.ruledeck.ui.charts.ActionPill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The Watch D3's own measurements that are not a per-minute series: blood pressure (a cuff
 * reading at a time) and ECG (a 30-second recording). The per-minute ones — skin temperature,
 * arterial stiffness — are ordinary [HuaweiMetricSpecs] rows and use the shared cards.
 *
 * Both draw exactly what the watch stored: no averaging, no smoothing, nothing interpolated between
 * readings. Health's own grades are stated as text, never as colour alone (白い熊 reads red–green
 * poorly; see ChartPalette).
 */
object HuaweiD3Text {
    val bloodPressure = Loc("Blood Pressure", "血圧", "Krevní tlak")
    val bpReadings = Loc("Readings", "測定一覧", "Měření")
    val bpExport = Loc("Export", "書き出し", "Export")
    val bpExportGo = Loc("Write the file", "ファイルに書き出す", "Zapsat soubor")
    val bpExportFailed = Loc("Could not write the file.", "ファイルを書けなかった。", "Soubor se nepodařilo zapsat.")
    val bpNewestFirst = Loc("Newest first", "新しい順", "Nejnovější první")
    val bpOldestFirst = Loc("Oldest first", "古い順", "Nejstarší první")
    fun bpFormat(f: HuaweiBpExport.Format): Loc = when (f) {
        HuaweiBpExport.Format.PLAIN -> Loc("Plain", "簡潔", "Jednoduchý")
        HuaweiBpExport.Format.CLINICAL -> Loc("Clinical", "医療向け", "Klinický")
        HuaweiBpExport.Format.CSV -> Loc("CSV", "CSV", "CSV")
    }
    val pulse = Loc("pulse", "脈拍", "pulz")
    val ecg = Loc("ECG", "心電図", "EKG")
    val ecgRecordings = Loc("%d recordings", "%d 件", "záznamy: %d")
    val meanHr = Loc("mean %d bpm", "平均 %d bpm", "průměr %d tepů/min")
    val seconds = Loc("%d s", "%d 秒", "%d s")
    val sinus = Loc("Sinus rhythm", "洞調律", "Sinusový rytmus")
    val inconclusive = Loc("Inconclusive", "判定不能", "Neprůkazné")
    val otherVerdict = Loc("Watch verdict 0x%02X", "時計の判定 0x%02X", "Verdikt hodinek 0x%02X")
    val bpWhat = Loc(
        "Blood pressure measured by the HUAWEI WATCH D3's own cuff, on the wrist: the systolic "
            + "(upper) and diastolic (lower) pressure of one reading, and the pulse the cuff counted.",
        "HUAWEI WATCH D3 の手首のカフで測った血圧。一回の測定の収縮期（上）と拡張期（下）、"
            + "そしてカフが数えた脈拍。",
        "Krevní tlak měřený vlastní manžetou hodinek HUAWEI WATCH D3 na zápěstí: systolický (horní) a "
            + "diastolický (dolní) tlak jednoho měření a tep, který manžeta napočítala.",
    )
    val bpHow = Loc(
        "Each bar is one reading: its top is the systolic, its foot the diastolic, both written "
            + "inside its own half, and each half is filled in that number's own grade — 1 to 5 by the "
            + "European (ESH) categories — so a reading whose two pressures differ shows both. Bars of one day stand together; "
            + "the axis names the day, and the month under its first reading. The scale is fixed at "
            + "60–170 mmHg so a bar means the same from week to week; the dashed lines are 140 and 90, "
            + "where high begins. Nothing is averaged — the list below gives every reading.",
        "一本が一回の測定。上端が収縮期、下端が拡張期で、それぞれ棒の自分の半分に書き、"
            + "半分ずつをその値の等級で塗る — 欧州（ESH）の区分による 1〜5。上と下で区分が違えば、両方が見える。同じ日の棒は並べて"
            + "置き、軸には日を、月はその月の最初の測定の下に書く。縦軸は 60〜170 mmHg に固定し、"
            + "週が変わっても棒の意味が同じになるようにしている。破線は高血圧の始まる 140 と 90。"
            + "平均はしない — 下の一覧に全件。",
        "Každý sloupec je jedno měření: jeho vrchol je systolický tlak, jeho pata diastolický, oba vepsané "
            + "do vlastní poloviny, a každá polovina je vyplněna stupněm svého čísla — 1 až 5 podle "
            + "evropských kategorií (ESH) — takže měření, jehož dva tlaky se liší, ukazuje oba. Sloupce "
            + "jednoho dne stojí u sebe; osa uvádí den a pod prvním měřením měsíc. Stupnice je pevně 60–170 "
            + "mmHg, aby sloupec znamenal totéž týden co týden; přerušované čáry jsou 140 a 90, kde začíná "
            + "vysoký tlak. Nic se neprůměruje — seznam níže uvádí každé měření.",
    )
    val bpRead = Loc(
        "For reference, the European (ESH) office categories: optimal below 120/80, normal "
            + "120–129/80–84, high-normal 130–139/85–89, and 140/90 or more is high. A wrist reading "
            + "depends on posture: the watch at heart height, sitting, arm resting, after five quiet "
            + "minutes. Compare readings taken the same way at the same time of day.",
        "参考：欧州（ESH）の診察室血圧の区分は、至適 120/80 未満、正常 120–129/80–84、"
            + "正常高値 130–139/85–89、140/90 以上が高血圧。手首の値は姿勢に左右される — 時計を"
            + "心臓の高さに、座って腕を置き、五分静かにしてから。同じ時間帯に同じやり方で測った値どうしを"
            + "比べること。",
        "Pro srovnání evropské (ESH) kategorie pro měření v ordinaci: optimální pod 120/80, normální "
            + "120–129/80–84, vysoký normální 130–139/85–89 a 140/90 a více je vysoký. Měření na zápěstí "
            + "závisí na poloze: hodinky ve výši srdce, vsedě, paže opřená, po pěti minutách klidu. "
            + "Porovnávejte měření pořízená stejným způsobem ve stejnou denní dobu.",
    )
    val bpCaveat = Loc(
        "**Only the D3 measures blood pressure here.** The Band 11 Pro had no cuff, and the Hume "
            + "band's figures were a clamped estimate that never left ±10 mmHg of 120/70, so neither "
            + "is chained in. ABPM (the watch's 24-hour mode) has not been run yet; whether its "
            + "readings arrive the same way is still to be seen.",
        "**ここで血圧を測るのは D3 だけ。** Band 11 Pro にはカフが無く、Hume の値は 120/70 から "
            + "±10 mmHg を出ない推定値だったので、どちらもつないでいない。時計の 24 時間測定（ABPM）は"
            + "まだ試しておらず、同じ形で届くかは未確認。",
        "**Krevní tlak zde měří jen D3.** Band 11 Pro manžetu neměl a hodnoty náramku Hume byly oříznutý "
            + "odhad, který se od 120/70 nikdy nevzdálil o víc než ±10 mmHg, takže se nenapojuje ani jeden. "
            + "ABPM (24hodinový režim hodinek) zatím nebylo spuštěno; zda jeho měření dorazí stejnou cestou, "
            + "se teprve uvidí.",
    )
    val ecgWhat = Loc(
        "A single-lead ECG recorded by the HUAWEI WATCH D3: 30 seconds with a finger on the "
            + "watch, analysed on the watch itself. Each recording is drawn whole, in 5-second rows "
            + "like paper strips.",
        "HUAWEI WATCH D3 で記録した一誘導の心電図。時計に指を当てて 30 秒、解析は時計そのものが"
            + "行う。一件ずつ全体を、紙の記録のように 5 秒ずつの行で描く。",
        "Jednosvodové EKG zaznamenané hodinkami HUAWEI WATCH D3: 30 sekund s prstem na hodinkách, "
            + "vyhodnoceno přímo v hodinkách. Každý záznam je vykreslen celý, v 5sekundových řádcích jako "
            + "papírové pásky.",
    )
    val ecgCaveat = Loc(
        "**The verdict is the watch's, not ours.** The trace is drawn as stored, auto-scaled per "
            + "recording, so its height is not in millimetres per millivolt and is not for "
            + "diagnosis. An inconclusive verdict usually means the finger moved or did not rest "
            + "on the electrode.",
        "**判定は時計のもので、こちらのものではない。** 波形は保存されたまま、一件ごとに自動で"
            + "縮尺を合わせて描くので、高さは mm/mV ではなく、診断には使えない。判定不能はたいてい、"
            + "指が動いたか電極に乗っていなかったということ。",
        "**Verdikt vynášejí hodinky, ne my.** Křivka je vykreslena tak, jak je uložena, s automatickým "
            + "měřítkem pro každý záznam, takže její výška není v milimetrech na milivolt a není určena k "
            + "diagnóze. Neprůkazný verdikt obvykle znamená, že se prst pohnul nebo neležel na elektrodě.",
    )

    fun verdict(code: Int): Loc = when (code) {
        HuaweiEcg.VERDICT_SINUS -> sinus
        HuaweiEcg.VERDICT_INCONCLUSIVE -> inconclusive
        else -> Loc(otherVerdict.en.format(code), otherVerdict.ja.format(code), otherVerdict.cs.format(code))
    }
}

private val WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
private fun stamp(ms: Long, zone: ZoneId): String = WHEN.format(Instant.ofEpochMilli(ms).atOwn(zone))

// --- blood pressure ----------------------------------------------------------------------------

@Composable
fun HuaweiBloodPressureCard(
    chart: BloodPressureChart,
    readings: List<HuaweiBpReading>,
    onClick: () -> Unit,
) {
    val lang = LocalBandLanguage.current
    val style = LocalChartStyle.current
    val oldestFirst = remember(readings) { readings.sortedBy { it.tMs } }
    ChartCard(
        title = HuaweiD3Text.bloodPressure[lang],
        headline = chart.headline,
        unit = "mmHg",
        // A real cuff reading, so none of the Hume card's "not a measurement" chip.
        band = null,
        subtitle = BandText.bpRanges[lang].format(chart.systolicRange, chart.diastolicRange),
        accent = ChartPalette.BLOOD_PRESSURE,
        onClick = onClick,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BpReadingBars(oldestFirst, height = style.previewHeight + 40.dp, modifier = Modifier.fillMaxWidth())
            BpScaleLegend()
        }
    }
}

@Composable
fun HuaweiBloodPressureDetailScreen(
    chart: BloodPressureChart,
    readings: List<HuaweiBpReading>,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val lang = LocalBandLanguage.current
    val style = LocalChartStyle.current
    val zone = remember { com.sysadmindoc.ruledeck.core.time.OwnZone.id() }
    val oldestFirst = remember(readings) { readings.sortedBy { it.tMs } }
    val accent = ChartPalette.BLOOD_PRESSURE

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(style.cardGap),
    ) {
        item("back") { TextButton(onClick = onBack) { Text(HuaweiText.back[lang]) } }
        item("plot") {
            SectionCard(accent = accent) {
                SectionTitle(HuaweiD3Text.bloodPressure[lang], accent)
                Text("${chart.headline} mmHg", style = MaterialTheme.typography.headlineSmall, color = accent)
                BpReadingBars(oldestFirst, height = style.detailHeight * 1.26f, modifier = Modifier.fillMaxWidth(), detailed = true)
                BpScaleLegend()
            }
        }
        item("readings") {
            SectionCard(accent = accent) {
                SectionTitle(HuaweiD3Text.bpReadings[lang], accent)
                readings.forEach { r ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(stamp(r.tMs, zone), fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodyMedium)
                        // Each pressure in its own grade, as in the bars above.
                        Row {
                            BpPill(r.systolic, BpGrade.ofSystolic(r.systolic))
                            Text("/", style = MaterialTheme.typography.bodyMedium)
                            BpPill(r.diastolic, BpGrade.ofDiastolic(r.diastolic))
                        }
                        r.pulse?.let {
                            Text("${HuaweiD3Text.pulse[lang]} ${it.toInt()}",
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
        item("export") { BpExportCard(readings, accent) }
        item("info") {
            SectionCard(accent = accent) {
                SectionTitle(HuaweiD3Text.bloodPressure[lang], accent)
                InfoHeading(HuaweiText.infoWhat[lang])
                InfoBody(HuaweiD3Text.bpWhat[lang])
                InfoHeading(Loc("How it is drawn", "どう描いているか", "Jak je to vykresleno")[lang])
                InfoBody(HuaweiD3Text.bpHow[lang])
                InfoHeading(HuaweiText.infoRead[lang])
                InfoBody(HuaweiD3Text.bpRead[lang])
                InfoHeading(HuaweiText.infoCaveat[lang])
                InfoBody(HuaweiD3Text.bpCaveat[lang])
            }
        }
    }
}

@Composable
private fun BpPill(value: Double, grade: Int) {
    Text(
        " ${value.toInt()} ",
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = ChartPalette.scaleInk(grade),
        modifier = Modifier.background(ChartPalette.scale(grade), RoundedCornerShape(4.dp)),
    )
}

/**
 * Every reading written to a text file in “/sdcard/tmp”, under a stamped name: newest first in
 * 白い熊's own one-line layout unless another is chosen. The choices are not remembered — the
 * defaults are what is wanted nearly every time, and a remembered CSV would surprise the next export.
 */
@Composable
private fun BpExportCard(readings: List<HuaweiBpReading>, accent: Color) {
    val lang = LocalBandLanguage.current
    val scope = rememberCoroutineScope()
    var format by remember { mutableStateOf(HuaweiBpExport.Format.PLAIN) }
    var newestFirst by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    SectionCard(accent = accent) {
        SectionTitle(HuaweiD3Text.bpExport[lang], accent)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HuaweiBpExport.Format.entries.forEach { f ->
                FilterChip(
                    selected = format == f,
                    onClick = { format = f },
                    label = { Text(HuaweiD3Text.bpFormat(f)[lang]) },
                )
            }
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = newestFirst, onClick = { newestFirst = true },
                label = { Text(HuaweiD3Text.bpNewestFirst[lang]) })
            FilterChip(selected = !newestFirst, onClick = { newestFirst = false },
                label = { Text(HuaweiD3Text.bpOldestFirst[lang]) })
        }
        NoteText(HuaweiBpExport.render(readings.take(1), format, newestFirst).trimEnd())
        ActionPill(
            label = HuaweiD3Text.bpExportGo[lang],
            icon = Icons.Filled.Download,
            enabled = !busy && readings.isNotEmpty(),
            onClick = {
                busy = true
                scope.launch {
                    // The directory is the one chosen for it; created by this write, never before.
                    val dir = com.sysadmindoc.ruledeck.core.huawei.HealthDirectories.bloodPressure()
                    val file = withContext(Dispatchers.IO) {
                        dir?.let { HuaweiBpExport.write(readings, format, newestFirst, it) }
                    }
                    result = file?.absolutePath ?: when (dir) {
                        null -> noDirectorySaid(lang)
                        else -> HuaweiD3Text.bpExportFailed[lang]
                    }
                    busy = false
                }
            },
        )
        result?.let { NoteText(it) }
    }
}

// --- ECG ---------------------------------------------------------------------------------------

/** The ECG trace colour: the heart rate's red family would sit on the blood-pressure magenta. */
private val ECG_COLOR = ChartPalette.STEPS

@Composable
fun HuaweiEcgCard(recordings: List<HuaweiEcgRecording>, onClick: () -> Unit) {
    val lang = LocalBandLanguage.current
    val zone = remember { com.sysadmindoc.ruledeck.core.time.OwnZone.id() }
    val latest = recordings.firstOrNull() ?: return
    SectionCard(accent = ECG_COLOR, onClick = onClick) {
        SectionTitle(HuaweiD3Text.ecg[lang], ECG_COLOR)
        Text(HuaweiD3Text.verdict(latest.verdict)[lang],
            style = MaterialTheme.typography.headlineSmall, color = ECG_COLOR)
        NoteText(
            stamp(latest.startMs, zone) + " · " + HuaweiD3Text.meanHr[lang].format(latest.meanHr) +
                " · " + HuaweiD3Text.ecgRecordings[lang].format(recordings.size),
        )
        // Five seconds from the middle of the latest recording: the start is where the electrodes
        // settle, and the least representative part of it.
        val mid = ((latest.samples.size / latest.sampleRate.coerceAtLeast(1)) / 2 - 2).coerceAtLeast(0)
        EcgStrip(latest, fromSec = mid, seconds = 5, modifier = Modifier.fillMaxWidth().height(64.dp))
    }
}

@Composable
fun HuaweiEcgDetailScreen(
    recordings: List<HuaweiEcgRecording>,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val lang = LocalBandLanguage.current
    val style = LocalChartStyle.current
    val zone = remember { com.sysadmindoc.ruledeck.core.time.OwnZone.id() }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(style.cardGap),
    ) {
        item("back") { TextButton(onClick = onBack) { Text(HuaweiText.back[lang]) } }
        items(recordings, key = { it.startMs }) { rec ->
            SectionCard(accent = ECG_COLOR) {
                SectionTitle(stamp(rec.startMs, zone), ECG_COLOR)
                Text(HuaweiD3Text.verdict(rec.verdict)[lang],
                    style = MaterialTheme.typography.titleMedium, color = ECG_COLOR)
                val secs = (rec.samples.size / rec.sampleRate.coerceAtLeast(1))
                NoteText(
                    HuaweiD3Text.meanHr[lang].format(rec.meanHr) + " · " +
                        HuaweiD3Text.seconds[lang].format(secs) + " · " + rec.analysisVersion,
                )
                for (row in 0 until (secs + 4) / 5) {
                    EcgStrip(rec, fromSec = row * 5, seconds = 5,
                        modifier = Modifier.fillMaxWidth().height(72.dp))
                }
            }
        }
        item("info") {
            SectionCard(accent = ECG_COLOR) {
                SectionTitle(HuaweiD3Text.ecg[lang], ECG_COLOR)
                InfoHeading(HuaweiText.infoWhat[lang])
                InfoBody(HuaweiD3Text.ecgWhat[lang])
                InfoHeading(HuaweiText.infoCaveat[lang])
                InfoBody(HuaweiD3Text.ecgCaveat[lang])
            }
        }
    }
}

/**
 * [seconds] of one recording from [fromSec], drawn as stored: every sample, one polyline, on a grid
 * of 0.2 s (heavy) and 0.04 s (light) like ECG paper. The vertical scale is the recording's own
 * 0.5th–99.5th percentile, shared by every strip of that recording so the rows compare.
 */
@Composable
fun EcgStrip(rec: HuaweiEcgRecording, fromSec: Int, seconds: Int, modifier: Modifier = Modifier) {
    val scale = remember(rec.startMs) { ecgScale(rec.samples, rec.sampleRate) }
    val grid = com.sysadmindoc.ruledeck.ui.theme.role(com.sysadmindoc.ruledeck.ui.theme.UiRole.CHART_TRACK).copy(alpha = 0.1f)
    val gridHeavy = com.sysadmindoc.ruledeck.ui.theme.role(com.sysadmindoc.ruledeck.ui.theme.UiRole.CHART_TRACK).copy(alpha = 0.2f)
    Canvas(modifier) {
        val rate = rec.sampleRate.coerceAtLeast(1)
        val from = (fromSec * rate).coerceIn(0, rec.samples.size)
        val to = ((fromSec + seconds) * rate).coerceIn(from, rec.samples.size)
        val pxPerSec = size.width / seconds
        // The paper grid: a line every 0.2 s, stronger on the second. ECG paper's 0.04 s lines are
        // left out — at a phone's width they are eight pixels apart and read as hatching.
        for (k in 0..seconds * 5) {
            val x = (k * 0.2 * pxPerSec).toFloat()
            drawLine(if (k % 5 == 0) gridHeavy else grid, Offset(x, 0f), Offset(x, size.height), 1f)
        }
        if (to - from < 2) return@Canvas
        val (lo, hi) = scale
        val span = (hi - lo).takeIf { it > 1e-9 } ?: 1.0
        fun y(v: Float) = (size.height - ((v - lo) / span * size.height)).toFloat().coerceIn(0f, size.height)
        // Every sample, unless there are more than two per pixel: then each pixel column draws its
        // own min and max, which keeps every QRS peak instead of skipping it by decimation.
        val path = Path()
        val n = to - from
        val perPx = n / size.width
        if (perPx <= 2f) {
            for (i in from until to) {
                val x = (i - from) / rate.toFloat() * pxPerSec
                if (i == from) path.moveTo(x, y(rec.samples[i])) else path.lineTo(x, y(rec.samples[i]))
            }
        } else {
            val cols = size.width.toInt().coerceAtLeast(1)
            for (c in 0 until cols) {
                val a = from + (c * n / cols)
                val b = (from + ((c + 1) * n / cols)).coerceAtLeast(a + 1).coerceAtMost(to)
                var lo = Float.MAX_VALUE; var hi = -Float.MAX_VALUE
                for (i in a until b) { val v = rec.samples[i]; if (v < lo) lo = v; if (v > hi) hi = v }
                val x = c.toFloat()
                if (c == 0) path.moveTo(x, y(lo)) else path.lineTo(x, y(lo))
                path.lineTo(x, y(hi))
            }
        }
        drawPath(path, ECG_COLOR, style = Stroke(width = 1.5f))
    }
}

/**
 * The vertical range a recording is drawn on: its 0.5th–99.5th percentile, padded by a tenth.
 *
 * The first second is left out of the measurement (not out of the drawing): the electrodes settle
 * in it, and on 2026-10-17's first recording that settling reached −3.5 × 10⁷ against beats of
 * about ±6 × 10⁵ — scaled to it, the whole recording drew as a flat line. Samples outside the
 * range are clipped to the strip's edge, so the settling still shows as what it is.
 */
internal fun ecgScale(samples: FloatArray, sampleRate: Int): Pair<Double, Double> {
    if (samples.isEmpty()) return 0.0 to 1.0
    val skip = if (samples.size > 3 * sampleRate) sampleRate else 0
    val sorted = samples.copyOfRange(skip, samples.size).also { it.sort() }
    val lo = sorted[(sorted.size * 0.005).toInt().coerceIn(0, sorted.size - 1)].toDouble()
    val hi = sorted[(sorted.size * 0.995).toInt().coerceIn(0, sorted.size - 1)].toDouble()
    val pad = (hi - lo) * 0.1
    return (lo - pad) to (hi + pad)
}
