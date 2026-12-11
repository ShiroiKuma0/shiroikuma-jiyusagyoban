package com.sysadmindoc.ruledeck.ui.charts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import androidx.compose.foundation.border

/**
 * The bar every report page opens with: back, the title and the ⓘ.
 *
 * The title keeps the flexible width, so the ⓘ sits at the right edge on every page rather than
 * floating at whatever x-position the title happens to end at.
 */
@Composable
fun DetailHeader(
    title: String,
    hasInfo: Boolean,
    onBack: () -> Unit,
    onInfo: () -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            CircleButton("←", onBack)
            Spacer(Modifier.width(12.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            if (hasInfo) {
                Spacer(Modifier.width(8.dp))
                InfoCircle(onClick = onInfo)
            }
        }
    }
}

/**
 * The back arrow: a glyph in a thin ring, never a filled disc — the theme's regular button, round
 * because it holds one glyph.
 */
@Composable
private fun CircleButton(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(CircleShape)
            .border(1.25.dp, role(UiRole.BUTTON_FRAME), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, style = MaterialTheme.typography.titleMedium, color = role(UiRole.BUTTON_LABEL))
    }
}
