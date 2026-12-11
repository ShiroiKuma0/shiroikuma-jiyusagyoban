package com.sysadmindoc.ruledeck.ui.charts.huawei

import com.sysadmindoc.ruledeck.core.time.atOwn
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.sysadmindoc.ruledeck.ui.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sysadmindoc.ruledeck.ui.charts.ChartCard
import com.sysadmindoc.ruledeck.ui.charts.ChartPalette
import com.sysadmindoc.ruledeck.ui.charts.InfoBody
import com.sysadmindoc.ruledeck.ui.charts.InfoHeading
import com.sysadmindoc.ruledeck.ui.charts.Loc
import com.sysadmindoc.ruledeck.ui.charts.LocalBandLanguage
import com.sysadmindoc.ruledeck.ui.charts.LocalChartStyle
import com.sysadmindoc.ruledeck.ui.charts.MetricSpec
import com.sysadmindoc.ruledeck.ui.charts.SectionCard
import com.sysadmindoc.ruledeck.ui.charts.SectionTitle
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Resting heart rate and arterial stiffness as one bar per reading (白い熊, 2026-10-23), in the
 * blood-pressure chart's layout. Both change slowly and are read a few times a week at most, so a
 * time axis drew a flat line across a day (resting heart rate) or nothing at all (a single stiffness
 * measurement outside the window).
 */
private object ValueText {
    val readings = Loc("Readings", "測定一覧", "Měření")
    val count = Loc("%d readings since %s", "%2\$s から %1\$d 件", "%d měření od %s")
}

private val WHEN = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
private val DAY = DateTimeFormatter.ofPattern("yyyy-MM-dd")

@Composable
fun HuaweiValueCard(
    spec: MetricSpec,
    values: List<HuaweiDayValue>,
    scale: ValueBarsScale,
    onClick: () -> Unit,
) {
    val lang = LocalBandLanguage.current
    val style = LocalChartStyle.current
    val zone = remember { com.sysadmindoc.ruledeck.core.time.OwnZone.id() }
    val oldestFirst = remember(values) { values.sortedBy { it.tMs } }
    val latest = oldestFirst.lastOrNull() ?: return
    ChartCard(
        title = spec.label[lang],
        // The unit is ChartCard's own second text; written into the headline too it printed twice.
        headline = scale.format(latest.value),
        unit = spec.unit,
        band = null,
        subtitle = ValueText.count[lang].format(
            oldestFirst.size, DAY.format(Instant.ofEpochMilli(oldestFirst.first().tMs).atOwn(zone)),
        ),
        accent = spec.color,
        onClick = onClick,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ValueBars(oldestFirst, scale, height = style.previewHeight + 40.dp, modifier = Modifier.fillMaxWidth())
            ValueScaleLegend(scale)
        }
    }
}

@Composable
fun HuaweiValueDetailScreen(
    spec: MetricSpec,
    values: List<HuaweiDayValue>,
    scale: ValueBarsScale,
    contentPadding: PaddingValues,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val lang = LocalBandLanguage.current
    val style = LocalChartStyle.current
    val zone = remember { com.sysadmindoc.ruledeck.core.time.OwnZone.id() }
    val oldestFirst = remember(values) { values.sortedBy { it.tMs } }
    val accent = spec.color
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(style.cardGap),
    ) {
        item("back") { TextButton(onClick = onBack) { Text(HuaweiText.back[lang]) } }
        item("plot") {
            SectionCard(accent = accent) {
                SectionTitle(spec.label[lang], accent)
                oldestFirst.lastOrNull()?.let {
                    Text("${scale.format(it.value)} ${spec.unit}", style = MaterialTheme.typography.headlineSmall, color = accent)
                }
                ValueBars(oldestFirst, scale, height = style.detailHeight * 1.26f, modifier = Modifier.fillMaxWidth(), detailed = true)
                ValueScaleLegend(scale)
            }
        }
        item("readings") {
            SectionCard(accent = accent) {
                SectionTitle(ValueText.readings[lang], accent)
                oldestFirst.asReversed().forEach { r ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(WHEN.format(Instant.ofEpochMilli(r.tMs).atOwn(zone)), fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodyMedium)
                        val step = scale.grade(r.value)
                        Text(
                            " ${scale.format(r.value)} ${spec.unit} ",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = ChartPalette.scaleInk(step),
                            modifier = Modifier.background(ChartPalette.scale(step), RoundedCornerShape(4.dp)),
                        )
                    }
                }
            }
        }
        item("info") {
            SectionCard(accent = accent) {
                SectionTitle(spec.label[lang], accent)
                InfoHeading(Loc("What it is", "これは何か", "Co to je")[lang])
                InfoBody(spec.info.whatItIs[lang])
                InfoHeading(Loc("How it is measured", "どう測っているか", "Jak se měří")[lang])
                InfoBody(spec.info.howMeasured[lang])
                InfoHeading(Loc("How it is drawn", "どう描いているか", "Jak je to vykresleno")[lang])
                InfoBody(HOW_DRAWN[lang])
                InfoHeading(Loc("How to read it", "どう読むか", "Jak to číst")[lang])
                InfoBody(spec.info.howToRead[lang])
                InfoHeading(Loc("What we do not know", "分かっていないこと", "Co nevíme")[lang])
                InfoBody(spec.info.caveat[lang])
            }
        }
    }
}

private val HOW_DRAWN = Loc(
    "One bar per reading, standing on the floor of the chart, its number written inside it and the "
        + "bar filled in its grade — 1 to 5 by the Health index's own scoring of this quantity, so the "
        + "bar and the index's component always agree. The axis names the day, and the month under its "
        + "first reading. Nothing is averaged — the list below gives every reading.",
    "一本が一回の測定。棒はグラフの底から立ち、値をその中に書き、等級で塗る — 健康指数がこの量を"
        + "採点するのと同じ 1〜5 なので、棒と指数の項目は必ず一致する。軸には日を、月はその月の最初の測定の"
        + "下に書く。平均はしない — 下の一覧に全件。",
    "Jeden sloupec na každé měření, stojící na dně grafu, s číslem vepsaným dovnitř a vyplněný svým stupněm "
        + "— 1 až 5 podle vlastního hodnocení této veličiny v indexu zdraví, takže sloupec a příslušná část "
        + "indexu se vždy shodují. Osa uvádí den a pod prvním měřením měsíc. Nic se neprůměruje — seznam "
        + "níže uvádí každé měření.",
)
