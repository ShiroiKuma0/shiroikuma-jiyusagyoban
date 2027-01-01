package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector

// The sign for information in every 白い熊 app (白い熊, 2027-01-01): 解, as Japanese television listings mark a programme
// that comes with an explanation (解説) — in a box with rounded corners, written in the Sumō hand. It stands where an
// "i" stood: info icons, info pills, the badge of a guide task. It is a drawing, never the typed character 🈖, which
// a phone shows as a coloured emoji. Full colour, never dimmed.

/** 解 in the Sumō hand, in a viewport of 24 × 24, 14 high. */
internal const val INFO_SIGN_PATH =
    "M7.61 5Q7.97 5.06 8.09 5.06Q8.34 5.06 8.64 5Q8.93 5 9.17 5.23Q9.43 5.49 9.43 5.71Q10.01 5.61 10.27 5.61Q10.81 5.61 11.22 5.94Q11.56 6.29 11.56 6.72Q11.56 7.04 11.26 7.78Q10.97 8.34 10.74 8.79Q11.39 8.79 11.65 9.21Q12.33 8.34 12.79 7.55Q11.73 7.52 11.73 6.78Q11.73 6.52 11.83 6.25Q11.98 5.87 11.98 5.61Q12.27 5.67 12.46 5.67Q12.67 5.67 13.29 5.56Q15.98 5.26 16.48 5.26Q17.05 5.26 17.37 5.65Q17.76 6.16 17.76 6.88Q17.76 9.36 17.21 10.31Q16.83 10.97 16.39 11.08Q16.41 11.16 16.42 11.25Q16.8 11.22 16.96 11.22Q17.34 11.22 17.64 11.51Q17.94 11.84 17.94 12.24Q17.94 12.97 17.21 13.16Q16.79 13.21 16.42 13.25V14.36Q16.94 14.32 17.15 14.32Q17.56 14.32 17.91 14.65Q18.23 15.03 18.23 15.46Q18.23 16.34 17.4 16.57Q16.86 16.61 16.42 16.66V17.24Q16.42 18.21 16.17 18.57Q15.92 19 15.33 19Q14.96 19 14.63 18.62Q14.22 18.3 14.22 17.46Q14.22 17.19 14.23 16.86Q13.54 16.93 13.26 16.93Q12.84 16.93 12.53 16.61Q12.27 16.36 12.27 15.84Q12.27 15.6 12.33 15.35Q12.4 15.15 12.4 14.91Q12.4 14.85 12.33 14.62Q12.52 14.68 12.65 14.68Q12.99 14.68 13.93 14.58Q14.13 14.56 14.3 14.55Q14.31 14.38 14.31 14.18Q14.34 13.83 14.36 13.47Q13.81 13.51 13.57 13.51Q13.37 13.95 13.17 14.09Q12.82 14.36 12.26 14.41Q12.18 14.41 12.11 14.42V15.9Q12.11 17.42 11.76 18.29Q11.48 19 11.12 19Q10.88 19 10.3 18.38Q9.52 17.5 8.82 16.32H9.66Q10.16 16.32 10.16 15.84V15.6Q8.91 15.75 8.21 15.76Q8.21 15.85 8.2 15.91Q7.99 17.66 7.61 18.22Q7.27 18.74 6.76 18.74Q6.63 18.74 6.5 18.68Q6.41 18.64 6.33 18.64Q6.15 18.65 5.89 18.8Q6.22 17.33 6.35 15.9Q6.5 14.45 6.5 10.23Q6.5 9.61 6.38 9.32Q6.1 9.27 5.77 9.27Q6.21 8.02 7.04 6.54Q7.61 5.49 7.61 5.26ZM14.4 11.45Q14.4 10.69 14.28 10.35Q14.52 10.31 15.02 10.17Q14.66 9.77 14.25 9.17Q14.2 9.24 14.16 9.3Q13.85 9.76 13.54 10.02Q13.76 10.06 13.99 10.2Q14.22 10.4 14.22 10.9Q14.22 11.19 14.19 11.48Q14.3 11.46 14.4 11.45ZM12.11 12.8Q12.14 12.63 12.18 12.48Q12.4 11.55 12.4 10.73Q12.4 10.58 12.32 10.4Q12.18 10.34 12.02 10.29Q12.11 10.82 12.11 11.51ZM8.34 14Q8.46 13.98 8.56 13.98Q8.56 13.97 8.56 13.95V13.31Q8.46 13.31 8.35 13.33Q8.35 13.68 8.34 14ZM9.92 13.16V13.83Q10.05 13.82 10.16 13.8V13.13Q10.04 13.15 9.92 13.16ZM8.38 11.67Q8.47 11.67 8.56 11.66V11.07Q8.47 11.1 8.38 11.11Q8.38 11.4 8.38 11.67ZM9.92 10.78V11.48Q10.04 11.46 10.15 11.45Q10.13 11.14 10.12 10.97Q10.1 10.78 9.92 10.78ZM7.94 8.97Q8.02 8.98 8.06 9.01Q8.12 9.04 8.18 9.13Q8.32 9.12 8.53 9.06Q9.05 8.09 9.05 7.93Q9.05 7.83 8.94 7.81Q8.79 7.86 8.66 7.87Q8.66 7.89 8.66 7.9Q8.28 8.59 7.94 8.97ZM15.13 7.4Q15.04 7.89 14.46 8.85Q14.81 8.95 14.95 8.95Q15.62 8.95 15.62 7.61Q15.62 7.39 15.39 7.39Q15.33 7.39 15.13 7.4Z"

private val infoSignPath by lazy { PathParser().parsePathString(INFO_SIGN_PATH).toPath() }

/** Draws the sign into the whole of the scope: the box, then 解. [ground] fills the box, for a badge over a picture. */
internal fun DrawScope.drawInfoSign(color: Color, ground: Color? = null) {
    val unit = size.minDimension / 24f
    scale(unit, unit, pivot = Offset.Zero) {
        val corner = CornerRadius(4.6f, 4.6f)
        if (ground != null) drawRoundRect(ground, Offset(1.5f, 1.5f), Size(21f, 21f), corner)
        drawRoundRect(color, Offset(1.5f, 1.5f), Size(21f, 21f), corner, style = Stroke(1.5f))
        drawPath(infoSignPath, color)
    }
}

/** The sign for information, [size] square. */
@Composable
fun InfoSign(color: Color, size: Dp, modifier: Modifier = Modifier, ground: Color? = null) {
    val path = remember { infoSignPath }
    Canvas(modifier.size(size)) { path.hashCode(); drawInfoSign(color, ground) }
}

/**
 * The sign as an icon, for every place that takes an [ImageVector] where an "i" stood; it takes the tint of its
 * place. The box is the one [drawInfoSign] draws.
 */
val InfoSignIcon: ImageVector by lazy {
    val box = "M6.1 1.5H17.9A4.6 4.6 0 0 1 22.5 6.1V17.9A4.6 4.6 0 0 1 17.9 22.5H6.1A4.6 4.6 0 0 1 1.5 17.9V6.1A4.6 4.6 0 0 1 6.1 1.5Z"
    ImageVector.Builder(name = "InfoSign", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
        .addPath(PathParser().parsePathString(box).toNodes(), stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f)
        .addPath(PathParser().parsePathString(INFO_SIGN_PATH).toNodes(), fill = SolidColor(Color.Black))
        .build()
}
