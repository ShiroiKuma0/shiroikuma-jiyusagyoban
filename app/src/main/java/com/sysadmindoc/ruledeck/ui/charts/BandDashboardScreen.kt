package com.sysadmindoc.ruledeck.ui.charts

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** The card wrapper every metric shares: title, numbers ABOVE, then the plot. */
@Composable
fun ChartCard(
    title: String,
    headline: String,
    unit: String,
    band: BandRung?,
    subtitle: String,
    accent: Color,
    onClick: (() -> Unit)? = null,
    plot: @Composable () -> Unit,
) {
    val style = LocalChartStyle.current
    SectionCard(accent = accent, onClick = onClick) {
        SectionTitle(title, accent) { band?.let { BandChip(it) } }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                headline,
                style = MaterialTheme.typography.headlineMedium.copy(fontSize = style.headlineSize),
                fontWeight = FontWeight.Bold,
                color = sectionInk,
            )
            if (unit.isNotBlank()) {
                Spacer(Modifier.width(5.dp))
                Text(
                    unit,
                    style = MaterialTheme.typography.bodyMedium,
                    color = style.axisText,
                    modifier = Modifier.padding(bottom = 5.dp),
                )
            }
        }
        plot()
        NoteText(subtitle)
    }
}

/**
 * The ringed "i".
 *
 * Defined once and used by both the dashboard cards and the detail header, so the two cannot drift
 * apart. The ring is the theme accent rather than a literal yellow, so it follows a re-theme.
 *
 * It carries the same tap as whatever it sits on rather than a different one: the ring is a signpost
 * saying "there is an explanation behind this", not a separate control.
 */
@Composable
fun InfoCircle(
    diameter: androidx.compose.ui.unit.Dp = 36.dp,
    onClick: (() -> Unit)? = null,
) {
    val accent = MaterialTheme.colorScheme.primary
    Box(
        Modifier
            .size(diameter)
            .clip(CircleShape)
            // A glyph in a ring, nothing filled: the card shows through, as in every pill.
            .border(1.25.dp, accent, CircleShape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "i",
            style = if (diameter < 32.dp) MaterialTheme.typography.labelLarge
            else MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = accent,
        )
    }
}

/** A status chip. The label always travels with the colour — state never rests on hue alone. */
@Composable
fun BandChip(rung: BandRung) {
    val lang = LocalBandLanguage.current
    Box(
        Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(rung.color.copy(alpha = 0.16f))
            .padding(horizontal = 9.dp, vertical = 3.dp),
    ) {
        Text(rung.label[lang], style = MaterialTheme.typography.labelSmall, color = rung.color)
    }
}
