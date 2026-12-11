package com.sysadmindoc.ruledeck.ui.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 健康指数 — the one composite number, and the only one that shows its working.
 *
 * The card is deliberately not a gauge with a needle. A gauge implies precision the inputs do not
 * have; a number with its five components listed underneath, each with its measurement and its
 * contribution, says exactly as much as is actually known. Tapping opens the full arithmetic.
 */
@Composable
fun HealthIndexCard(
    index: HealthIndexResult,
    /**
     * Last night's skin temperature, drawn as the card's first line (白い熊, 2026-10-18). Beside the
     * index, not in it: no weight, no score, so the number above is unchanged by it.
     */
    temperature: MarkerReading? = null,
    onClick: () -> Unit,
) {
    val lang = LocalBandLanguage.current
    SectionCard(onClick = onClick) {
        SectionTitle(BandText.indexTitle[lang]) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (index.partial) {
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ChartPalette.BAND_WARN.copy(alpha = 0.16f))
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                    ) {
                        Text(
                            BandText.indexPartial[lang],
                            style = MaterialTheme.typography.labelSmall,
                            color = ChartPalette.BAND_WARN,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                }
                // The index is the one card whose whole point is an explanation, and a card that
                // merely happens to be tappable does not advertise that. The ring does.
                InfoCircle(diameter = 28.dp, onClick = onClick)
            }
        }

        Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    index.value?.toString() ?: "—",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = sectionInk,
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    BandText.indexOutOf[lang].format(index.band[lang]),
                    style = MaterialTheme.typography.bodyMedium,
                    color = sectionNote,
                    modifier = Modifier.padding(bottom = 6.dp),
                )
        }

        // One label column, wide enough for the LONGEST label there actually is — measured, not
            // guessed. See [labelColumnWidth].
        val labelWidth = labelColumnWidth(index.components.map { it.label[lang] })
            // The score column has to fit "100" — three digits at bold body weight. It was a 28 dp
            // guess, which wrapped the moment a component actually scored 100 (白い熊, 2026-08-10).
        val valueWidth = labelColumnWidth(index.components.map { it.score?.toString() ?: "—" } + "100")
            // Measured over EVERY band word, not only the ones on screen today: the column must not
            // change width when a component moves from "Good" to "Very low" overnight.
        // BOLD, as the pill draws it: measured at the regular weight, "Standard" came out a few
        // pixels short and printed "Standarc" (白い熊's phone, 2026-10-26).
        val bandWidth = labelColumnWidth(
            (0..100 step 10).map { HealthIndex.bandOf(it)[lang] } + Grade.WORDS.map { it[lang] },
            bold = true,
        )
        temperature?.takeIf { it.value != null }?.let { TemperatureRow(it, labelWidth) }
        index.components.forEach { ComponentRow(it, labelWidth, valueWidth, bandWidth) }

        if (index.partial) {
            NoteText(
                BandText.indexPartialNote[lang].format(
                    index.missing.joinToString(if (lang == BandLanguage.JA) "・" else ", ") { it[lang] },
                ),
            )
        }
    }
}

/**
 * The width the widest component label actually needs, in dp.
 *
 * It used to be a per-language constant — 116 dp for English, 84 for Japanese — chosen by eye. Two
 * of the five English labels ("Resting heart rate", "Heart-rate stability") did not fit, so they
 * wrapped to two lines; those rows then stood taller than the other three and the bars stopped being
 * evenly spaced down the card (白い熊, 2026-08-09).
 *
 * A wider constant would only move the problem: the labels are localised, the type scale is a
 * setting, and the system font size is the user's. So the column asks the text measurer how wide
 * these particular strings are at this particular style and takes the largest — always exactly
 * enough, in any language, at any font scale. Five short strings, measured once per composition.
 *
 * The rows also stop wrapping outright (`maxLines = 1`, `softWrap = false`), so a label can never
 * break even if a font substitution lands a pixel over the measurement — it would ellipsise
 * instead, which is visible and harmless where a broken row is neither.
 */
@Composable
private fun labelColumnWidth(labels: List<String>, bold: Boolean = false): Dp {
    val measurer = rememberTextMeasurer()
    val style = MaterialTheme.typography.bodyMedium.let { if (bold) it.copy(fontWeight = FontWeight.Bold) else it }
    val density = LocalDensity.current
    return remember(labels, style, density, measurer) {
        val widest = labels.maxOfOrNull { measurer.measure(it, style, softWrap = false).size.width } ?: 0
        with(density) { widest.toDp() }
    }
}

/**
 * Skin temperature as the index card's first line: the night's value in its box, then where it sits.
 *
 * Not a component: it has no 0–100 and no weight, so it gets a box instead of a bar — the same box
 * the night table draws — yellow while the baseline is being collected, the 1–5 steps after.
 */
@Composable
private fun TemperatureRow(r: MarkerReading, labelWidth: Dp) {
    val lang = LocalBandLanguage.current
    val step = r.displayStep
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            markerLabel(r.marker)[lang],
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(labelWidth),
        )
        Spacer(Modifier.width(10.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(5.dp))
                .background(step?.let { ChartPalette.scale(it) } ?: Color.Transparent)
                .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(
                markerValue(r.marker, r.value ?: return@Box, lang),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = step?.let { ChartPalette.scaleInk(it) } ?: sectionInk,
                maxLines = 1,
                softWrap = false,
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            when {
                r.temperatureCollecting ->
                    BandText.tempCollecting[lang].format(r.nights + 1, Recovery.MIN_NIGHTS_FOR_ANY)
                r.delta != null && r.baseline != null ->
                    markerDelta(r.marker, r.delta!!, lang) + " · " +
                        BandText.deviationBaseline[lang].format(markerValue(r.marker, r.baseline, lang))
                else -> ""
            },
            style = MaterialTheme.typography.bodySmall,
            color = sectionNote,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ComponentRow(c: IndexComponent, labelWidth: Dp, valueWidth: Dp, bandWidth: Dp) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val lang = LocalBandLanguage.current
        Text(
            c.label[lang],
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(labelWidth),
            color = if (c.score == null) LocalChartStyle.current.axisText else MaterialTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.width(10.dp))
        Box(Modifier.weight(1f)) {
            ScoreBar(c.score, c.step)
        }
        Spacer(Modifier.width(10.dp))
        // The band word, in a pill of the bar's own colour with that step's own ink. It was the word
        // in the colour itself, and the 5's dark red on this ground could not be read (白い熊,
        // 2026-10-23). The colour is an extension of a rule written for the total (see
        // HealthIndex.step), so the word carries the claim and the colour agrees with it. Since
        // 2026-10-25 the step is the component's own [Grade] — the one every other card draws.
        val step = c.step
        Box(Modifier.width(bandWidth + 12.dp)) {
            Text(
                HealthIndex.bandOf(c)[lang],
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                color = step?.let { ChartPalette.scaleInk(it) } ?: sectionNote,
                modifier = if (step == null) Modifier else Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(ChartPalette.scale(step))
                    .padding(horizontal = 6.dp, vertical = 1.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            if (c.score == null) "—" else "${c.score}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.width(valueWidth),
            color = if (c.score == null) sectionNote else sectionInk,
        )
    }
}

/**
 * One component's 0–100, as a bar.
 *
 * **Banded on the index's own cut points, in the shared 1–5 colours** (白い熊, 2026-08-12). It used
 * to be [ChartPalette.sequential] — one blue tinted light at 0 and dark at 100 — which said the same
 * thing as the bar's length and the number at the end of the row, a third time, in the one form that
 * cannot be named: "why is one darker, one bluer". Now a bar is the colour of its band, and 白い熊 can
 * read down the card and see which component is holding the index down.
 *
 * A missing component draws an empty track rather than a zero-length bar, because those are
 * different claims: "we measured nothing" and "we measured the worst possible value" must not look
 * the same.
 */
@Composable
private fun ScoreBar(score: Int?, step: Int?) {
    val tint = step?.let { ChartPalette.scale(it) }
    // 14 dp since 2026-10-23 (白い熊: "make all the horizontal bars thicker — there's space").
    Canvas(Modifier.fillMaxWidth().height(14.dp)) {
        val r = size.height / 2f
        drawRoundRect(
            color = Color(com.sysadmindoc.ruledeck.ui.theme.UiRoles.argb(com.sysadmindoc.ruledeck.ui.theme.UiRole.CHART_TRACK)).copy(alpha = 0.08f),
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
        )
        if (tint == null || score == null) return@Canvas
        val w = size.width * (score / 100f)
        if (w <= 0f) return@Canvas
        drawRoundRect(
            color = tint,
            size = Size(w.coerceAtLeast(size.height), size.height),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(r, r),
        )
    }
}
