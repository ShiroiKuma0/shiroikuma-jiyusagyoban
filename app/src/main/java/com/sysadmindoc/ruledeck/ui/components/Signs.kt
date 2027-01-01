package com.sysadmindoc.ruledeck.ui.components

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sysadmindoc.ruledeck.core.icons.TaskKind
import com.sysadmindoc.ruledeck.i18n.tr

// The signs of the app (白い熊, 2027-01-01): a state that used to show an "i" has a character of its own, in a box
// with rounded corners, written in the Sumō hand like 解. Each is the first or the telling character of the
// ordinary Japanese word for the state, which the dialog "Signs" gives with its reading in furigana. A long
// press on a sign opens that dialog with the pressed sign on top.

/** A sign: its character, and the word it stands for with that word's reading. */
enum class Sign(val kanji: String, val word: String, val reading: String, internal val path: String) {
    INFO("解", "解説", "かいせつ", INFO_SIGN_PATH),
    OPTIONAL("任", "任意", "にんい", PATH_OPTIONAL),
    INTERRUPTED("断", "中断", "ちゅうだん", PATH_INTERRUPTED),
    SKIPPED("略", "省略", "しょうりゃく", PATH_SKIPPED),
    HELD("留", "保留", "ほりゅう", PATH_HELD),
    NOT_MATCHING("否", "否定", "ひてい", PATH_NOT_MATCHING),
    WAITING("待", "待機", "たいき", PATH_WAITING),
    NOTICE("報", "報知", "ほうち", PATH_NOTICE),
    ;

    /** The sign as an icon; it takes the tint of its place. */
    val icon: ImageVector by lazy {
        if (this == INFO) InfoSignIcon else ImageVector
            .Builder(name = "Sign$name", defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f)
            .addPath(PathParser().parsePathString(SIGN_BOX).toNodes(), stroke = SolidColor(Color.Black), strokeLineWidth = 1.5f)
            .addPath(PathParser().parsePathString(path).toNodes(), fill = SolidColor(Color.Black))
            .build()
    }
}

private const val SIGN_BOX =
    "M6.1 1.5H17.9A4.6 4.6 0 0 1 22.5 6.1V17.9A4.6 4.6 0 0 1 17.9 22.5H6.1A4.6 4.6 0 0 1 1.5 17.9V6.1A4.6 4.6 0 0 1 6.1 1.5Z"

/** The name of the state, in the app's language. */
@Composable
private fun signName(sign: Sign): String = when (sign) {
    Sign.INFO -> tr("Information")
    Sign.OPTIONAL -> tr("Optional")
    Sign.INTERRUPTED -> tr("Interrupted")
    Sign.SKIPPED -> tr("Skipped")
    Sign.HELD -> tr("Held")
    Sign.NOT_MATCHING -> tr("Not matching")
    Sign.WAITING -> tr("Waiting")
    Sign.NOTICE -> tr("Notice")
}

/** One sentence, for the list of the other signs. */
@Composable
private fun signShort(sign: Sign): String = when (sign) {
    Sign.INFO -> tr("An explanation, or the guide of a project.")
    Sign.OPTIONAL -> tr("A permission that may be left out.")
    Sign.INTERRUPTED -> tr("A run that was broken off from outside.")
    Sign.SKIPPED -> tr("A run that was left out.")
    Sign.HELD -> tr("A run that was kept back.")
    Sign.NOT_MATCHING -> tr("A profile whose conditions do not hold now.")
    Sign.WAITING -> tr("A source that has sent no value yet.")
    Sign.NOTICE -> tr("A message that is no error.")
}

/** What the sign says in its place, for the top of the dialog. */
@Composable
private fun signLong(sign: Sign): String = when (sign) {
    Sign.INFO -> tr("An explanation belongs to this place. Where the sign is a button, a tap opens the explanation; on the icon of a task it marks the guide of its project.")
    Sign.OPTIONAL -> tr("This permission is optional and has not been given. The app works without it; only what this row names stays off.")
    Sign.INTERRUPTED -> tr("This run was broken off before its end: the app was stopped or started again while the task ran. The task itself reported no error.")
    Sign.SKIPPED -> tr("This run was left out: the task was asked to run and the app decided not to run it. The row gives the reason. Nothing went wrong.")
    Sign.HELD -> tr("This run was kept back: the task was asked to run and the app held it. The row gives the reason.")
    Sign.NOT_MATCHING -> tr("The conditions of this profile do not hold now, so it is not active. It becomes active by itself when they hold.")
    Sign.WAITING -> tr("This source is set up and has sent no value yet. Nothing needs to be done.")
    Sign.NOTICE -> tr("A message about what the app has just done. It is no error.")
}

@Composable
private fun badgeName(kind: TaskKind): String = when (kind) {
    TaskKind.START -> tr("Start")
    TaskKind.HALT -> tr("Halt")
    TaskKind.SETTINGS -> tr("Settings")
    TaskKind.SERVICE -> tr("Run by a profile or a task")
    TaskKind.GUIDE -> tr("Guide")
    TaskKind.HAND -> tr("Run by hand")
}

@Composable
private fun badgeShort(kind: TaskKind): String = when (kind) {
    TaskKind.START -> tr("The task that starts its project.")
    TaskKind.HALT -> tr("The task that halts its project.")
    TaskKind.SETTINGS -> tr("The task that holds the settings of its project.")
    TaskKind.SERVICE -> tr("A task that a profile or another task runs; it is not meant to be run by hand.")
    TaskKind.GUIDE -> tr("The guide of its project: what to run when, the settings, what to do when it goes wrong.")
    TaskKind.HAND -> tr("A task without a badge is run by hand.")
}

private val BADGES = listOf(TaskKind.START, TaskKind.HALT, TaskKind.SETTINGS, TaskKind.SERVICE, TaskKind.GUIDE)

/** [word] with its [reading] above it, as furigana. */
@Composable
private fun Ruby(word: String, reading: String, large: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(reading, fontSize = if (large) 11.sp else 9.sp, lineHeight = if (large) 12.sp else 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        Text(word, fontSize = if (large) 20.sp else 15.sp, lineHeight = if (large) 22.sp else 17.sp,
            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, maxLines = 1)
    }
}

@Composable
private fun SignRow(sign: Sign) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(sign.icon, null, Modifier.size(32.dp), tint = MaterialTheme.colorScheme.primary)
        Ruby(sign.word, sign.reading, large = false)
        Column(Modifier.weight(1f)) {
            Text(signName(sign), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(signShort(sign), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun BadgeRow(kind: TaskKind) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) { TaskBadge(kind, 26.dp) }
        Column(Modifier.weight(1f)) {
            Text(badgeName(kind), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
            Text(badgeShort(kind), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * The dialog "Signs": [sign] or [badge] on top, said at length, then all the others — the signs with their words
 * and furigana, the task badges after them. With neither, it is the plain list (from Help).
 */
@Composable
fun SignsDialog(sign: Sign? = null, badge: TaskKind? = null, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr("Signs")) },
        text = { SignsBody(sign, badge, Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) },
        confirmButton = { OutlinedButton(onClick = onDismiss) { Text(tr("Close")) } },
    )
}

/** What the dialog "Signs" holds. */
@Composable
internal fun SignsBody(sign: Sign?, badge: TaskKind?, modifier: Modifier = Modifier) {
    val top = badge?.takeIf { it in BADGES }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (sign != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(sign.icon, null, Modifier.size(64.dp), tint = MaterialTheme.colorScheme.primary)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Ruby(sign.word, sign.reading, large = true)
                    Text(signName(sign), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            Text(signLong(sign), style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider(color = MaterialTheme.colorScheme.primary)
        } else if (top != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(64.dp), contentAlignment = Alignment.Center) { TaskBadge(top, 52.dp) }
                Text(badgeName(top), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Text(badgeShort(top), style = MaterialTheme.typography.bodyMedium)
            HorizontalDivider(color = MaterialTheme.colorScheme.primary)
        }
        if (sign != null || top != null) {
            Text(tr("The other signs"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Sign.entries.filter { it != sign }.forEach { SignRow(it) }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(tr("Task badges"), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        BADGES.filter { it != top }.forEach { BadgeRow(it) }
        Text(badgeShort(TaskKind.HAND), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/**
 * A long press opens the dialog "Signs" with [sign] or [badge] on top. The press takes the touch of its own
 * square, so what a tap did there before is handed in as [onTap].
 */
@Composable
fun Modifier.explainsSign(sign: Sign? = null, badge: TaskKind? = null, onTap: (() -> Unit)? = null): Modifier {
    var open by remember { mutableStateOf(false) }
    if (open) SignsDialog(sign, badge) { open = false }
    val tap = androidx.compose.runtime.rememberUpdatedState(onTap)
    return pointerInput(sign, badge) {
        detectTapGestures(onLongPress = { open = true }, onTap = { tap.value?.invoke() })
    }
}

/** A sign as a mark, [size] square, in [tint]; a long press explains it. */
@Composable
fun SignMark(sign: Sign, tint: Color, size: Dp, modifier: Modifier = Modifier, contentDescription: String? = null, onTap: (() -> Unit)? = null) {
    Icon(sign.icon, contentDescription ?: signName(sign), modifier.size(size).explainsSign(sign, onTap = onTap), tint = tint)
}

private const val PATH_OPTIONAL =
    "M9.74 5.26Q10.25 5.26 10.49 5.48Q10.83 5.76 10.83 6.53Q10.83 6.86 10.68 7.42Q12.08 6.71 14.75 5.58Q15.11 5.41 15.17 5Q15.62 5.38 16.29 5.59Q16.74 5.77 17.15 6.18Q17.55 6.59 17.55 7.12Q17.55 7.56 17.38 7.85Q17.21 8.25 16.73 8.38Q16.2 8.54 15.73 8.68Q15.85 9.1 15.85 9.6L15.85 10.24Q16.43 10.15 16.7 10.15Q17.29 10.15 17.79 10.66Q18.26 11.19 18.26 11.86Q18.26 13.07 17.11 13.35Q16.43 13.49 15.85 13.61L15.85 15.06Q15.85 15.13 15.85 15.17Q16.35 15.13 16.64 15.13Q17.43 15.13 17.79 15.52Q18.21 16 18.21 16.74Q18.21 17.43 17.93 17.86Q17.65 18.29 16.93 18.46Q13.13 18.94 11.55 18.94Q10.8 18.94 10.45 18.38Q10.19 18.03 10.16 17.24Q10.16 16.71 10.37 16.02Q10.6 15.58 10.63 15.19Q11.04 15.61 11.55 15.61Q11.99 15.61 12.46 15.58Q12.45 15.49 12.45 15.41Q12.45 14.85 12.48 14.17Q11.74 14.28 11.43 14.28Q10.84 14.28 10.39 13.84Q10.04 13.48 10.04 12.75Q10.04 12.42 10.16 12.05Q10.28 11.78 10.28 11.42Q10.28 11.34 10.16 11.07L10.57 11.07Q11.05 11.07 12.33 10.83Q12.49 10.8 12.67 10.77Q12.7 10.18 12.7 9.6Q12.7 9.54 12.7 9.48Q12.36 9.54 12.22 9.54Q11.27 9.54 10.48 8.87Q10.36 8.77 10.25 8.68Q10.16 8.89 10.07 9.15Q9.71 9.99 9.36 10.65Q9.43 10.71 9.5 10.77Q9.84 11.27 9.84 12.08L9.84 16.81Q9.84 18.02 9.54 18.47Q9.22 19 8.45 19Q8.03 19 7.62 18.53Q7.13 18.12 7.13 17.12Q7.13 16.02 7.21 14.37Q7.27 13.7 7.29 13.04Q7.09 13.1 6.89 13.1Q6.21 13.1 5.74 13.31Q6.2 11.81 6.89 9.93Q7.5 8.41 7.83 7.21Q7.97 6.53 7.97 5.98Q7.97 5.77 7.85 5.44Q8.3 5.44 8.9 5.35Q9.3 5.26 9.74 5.26Z"

private const val PATH_INTERRUPTED =
    "M11.5 9.11Q11.95 9.11 12.3 9.46Q12.47 9.63 12.54 9.81Q12.53 9.54 12.35 9.29Q12.74 9.23 13.04 9.13Q13.39 9.05 13.49 9.05Q13.93 9.05 14.25 9.31Q14.46 9.49 14.52 9.87Q16.28 9.66 16.64 9.66Q17.14 9.66 17.56 10.06Q17.97 10.5 17.97 11.04Q17.97 12.07 17 12.35Q17 12.4 17 12.43L17 15.74Q17 17.31 16.6 18.16Q16.11 19 15.42 19Q14.91 19 14.17 17.93Q13.75 17.28 13.36 16.48Q13.25 16.75 13.15 16.98Q12.53 18.01 11.64 18.23Q10.88 18.29 10.61 18.62Q10.79 18.07 10.96 17.48Q8.73 17.64 8.4 17.7Q8.01 17.81 7.83 17.84Q7.37 17.84 6.64 17.18Q6.15 16.56 6.15 16.23Q6.15 16.02 6.18 15.71Q6.21 15.37 6.23 14.33Q6.27 12.28 6.27 8.13Q6.27 7.53 6.03 7.12Q6.35 7.09 6.64 6.91Q6.95 6.76 7.16 6.76Q7.22 6.76 7.3 6.76Q7.3 6.36 7.39 6.09Q7.49 5.92 7.58 5.92Q8.07 5.92 9.03 6.7Q9.03 6.46 9.03 6.21Q9.03 5.9 8.87 5.54Q9.09 5.51 9.48 5.44Q9.75 5.38 10.01 5.38Q10.54 5.38 10.81 5.62Q11.02 5.89 11.02 6.46L11.02 6.66Q11.26 6.36 11.34 6.21Q11.56 5.84 11.62 5.44Q11.88 5.57 12.2 5.62Q12.56 5.68 12.84 5.98Q13.09 6.21 13.09 6.46Q13.09 6.63 13.05 6.81Q13.3 6.72 13.55 6.61Q14.29 6.28 15.06 5.8Q15.45 5.54 15.62 5Q15.86 5.26 16.39 5.38Q17.05 5.51 17.38 5.83Q17.73 6.12 17.73 6.52Q17.73 6.99 17.49 7.41Q17.24 7.83 16.05 8.39Q14.89 8.86 14.16 8.86Q13.33 8.86 12.74 8.13Q12.63 7.98 12.53 7.86Q12.47 7.95 12.39 8.04Q11.62 8.87 11.11 9.13Q11.38 9.11 11.5 9.11ZM13.64 15.61Q14.16 15.81 14.35 15.81Q14.53 15.81 14.53 15.2L14.53 12.66Q14.41 12.66 14.35 12.66Q14.32 12.66 14.29 12.66Q14.25 13.02 14.19 13.38Q13.93 14.67 13.64 15.61ZM11.64 14.92Q11.71 14.57 11.8 14.24Q11.52 14.24 11.2 13.95Q11.13 13.88 11.02 13.77L11.02 14.96Q11.08 14.96 11.11 14.95Q11.38 14.9 11.5 14.9Q11.58 14.9 11.64 14.92ZM12.23 12.11Q12.33 11.51 12.42 11.06Q12.2 11.3 11.82 11.39Q11.7 11.4 11.59 11.42Q11.94 11.75 12.23 12.11ZM8.2 8.62L8.2 9.43Q8.44 9.42 8.79 9.37Q8.91 9.36 9.03 9.36Q9.03 9.2 9.03 9.05Q8.62 9.02 8.2 8.62ZM8.2 11.75L8.2 12.82Q8.44 12.29 8.59 11.93Q8.62 11.83 8.65 11.75Q8.43 11.77 8.31 11.77Q8.25 11.77 8.2 11.75ZM8.2 14.95L8.2 14.96Q8.2 15.31 8.37 15.31Q8.7 15.28 8.99 15.23Q8.97 15.16 8.97 15.08Q8.99 14.81 8.99 14.54Q8.91 14.6 8.85 14.64Q8.61 14.86 8.2 14.95Z"

private const val PATH_SKIPPED =
    "M6.82 6.33Q7.24 6.33 7.44 6.54Q7.86 6.47 8.53 6.3Q9.83 6.04 10.27 6.04Q10.78 6.04 11.04 6.5Q11.28 6.91 11.3 8.12Q12.17 6.73 12.34 6.3Q12.61 5.68 12.64 5Q13.02 5.09 13.4 5.09Q13.93 5.12 14.25 5.36Q14.63 5.68 14.63 6.04Q14.63 6.09 14.63 6.15Q14.69 6.12 14.75 6.1Q15.46 5.86 15.9 5.86Q16.59 5.86 16.99 6.35Q17.49 6.98 17.49 7.66Q17.49 8.56 16.53 9.83Q16.29 10.21 16.02 10.58Q18.02 12.11 18.02 12.64Q18.02 12.96 17.8 13.23Q17.55 13.54 17.12 13.54Q17.08 13.54 17.05 13.54Q17.18 14.04 17.18 14.81L17.18 16.52Q17.18 17.74 16.88 18.33Q16.58 18.82 15.9 18.82Q15.66 18.82 15.4 18.62Q14.04 18.85 13.34 18.88Q13.1 19 12.75 19Q12.19 19 11.95 18.68Q11.67 18.41 11.67 17.79L11.67 13.79Q11.51 13.79 11.31 13.73L11.31 16.08Q11.31 16.91 11.08 17.29Q10.87 17.61 10.4 17.61Q10.13 17.61 9.87 17.27Q9.81 17.2 9.78 17.08Q8.24 17.49 7.6 17.49Q7.5 17.49 7.41 17.46Q7.39 17.49 7.39 17.49Q7.19 17.67 6.82 17.67Q6.44 17.67 6.24 17.44Q6.04 17.26 6.04 16.81Q6.1 11.77 6.1 7Q6.1 6.79 5.98 6.53Q6.15 6.5 6.45 6.39Q6.65 6.33 6.82 6.33ZM13.85 16.47Q14.22 16.43 14.61 16.35Q14.73 16.32 14.84 16.31Q14.81 15.7 14.81 15.25Q14.81 14.97 14.69 14.94Q14.23 15.14 13.85 15.25ZM13.9 12.76Q14.01 12.75 14.11 12.72Q14.9 12.58 15.31 12.54Q15.02 12.34 14.69 12.07Q14.41 12.36 14.11 12.6Q14.01 12.69 13.9 12.76ZM11.31 12.42Q12.26 11.43 12.96 10.69Q12.78 10.54 12.6 10.39Q12.48 10.28 12.37 10.19Q12.05 10.46 11.8 10.46Q11.52 10.46 11.31 10.39ZM13.46 8.78Q13.85 9.01 14.26 9.28Q15.06 8.38 15.06 8.27Q15.06 8.15 14.94 8.15Q14.11 8.45 13.64 8.54Q13.57 8.66 13.46 8.78ZM7.6 14.81Q7.78 14.81 7.98 14.79L7.98 13.22Q7.82 13.25 7.74 13.25Q7.66 13.25 7.6 13.23ZM9.31 14.44Q9.5 14.4 9.6 14.4Q9.68 14.4 9.74 14.4L9.74 12.89Q9.5 12.93 9.31 12.99ZM7.6 10.75Q7.71 10.74 7.83 10.71Q7.91 10.69 7.98 10.68L7.98 9.13Q7.78 9.16 7.6 9.18ZM9.31 8.77L9.31 10.45Q9.6 10.4 9.74 10.4L9.74 8.94Q9.74 8.66 9.68 8.65Q9.48 8.71 9.31 8.77Z"

private const val PATH_HELD =
    "M9.45 5Q9.96 5.14 10.53 5.14Q11.27 5.17 11.71 5.5Q12.04 5.77 12.17 6.05Q12.75 5.98 13.24 5.8Q15.37 5 15.7 5Q16.2 5 17.07 5.54Q18.07 6.19 18.07 6.64Q18.07 7.43 17.39 10.02Q17.03 11.18 16.48 11.81Q16.44 11.86 16.38 11.89Q16.48 11.95 16.56 12.01Q17.03 12.41 17.03 13.62L17.03 16.21Q17.03 17.64 16.68 18.32Q16.35 18.88 15.58 18.88Q15.2 18.88 14.81 18.5Q11.34 18.77 9.63 18.8Q9.29 19 8.84 19Q8.16 19 7.85 18.64Q7.52 18.31 7.52 17.55Q7.58 15.28 7.58 13.15Q7.58 12.88 7.49 12.63Q7.26 12.67 7.14 12.67Q6.19 12.67 6.19 11.47Q6.31 10.89 6.31 10.62Q6.31 10.49 6.19 10.14Q6.69 10.24 7.03 10.24Q7.06 10.24 7.14 10.23L7.14 8.29Q7.09 8.26 7.06 8.22Q6.58 7.85 5.93 7.77Q8.66 6.1 9.01 5.74Q9.42 5.39 9.45 5ZM10.17 16.62Q10.52 16.62 10.91 16.59Q10.89 16.42 10.89 16.21Q10.89 16.2 10.89 16.18Q10.47 16.21 10.17 16.23ZM13.59 16.38Q14.03 16.35 14.36 16.32Q14.34 16.06 14.34 15.85Q13.97 15.88 13.59 15.93ZM10.17 14.63Q10.4 14.6 10.67 14.58Q10.82 14.57 10.94 14.55Q10.95 14.42 10.95 14.28Q10.95 14.25 10.94 14.21Q10.53 14.24 10.17 14.25ZM13.53 13.91Q13.57 14.07 13.59 14.27Q14.01 14.24 14.31 14.21Q14.31 14.12 14.31 14.06Q14.31 13.83 14.15 13.82Q13.82 13.86 13.53 13.91ZM9.61 12.1Q10.26 12.05 11.33 11.95Q11.13 11.69 10.94 11.34Q10.77 11.48 10.53 11.56Q9.9 11.81 9.39 12.01Q9.51 12.04 9.61 12.1ZM12.93 11.8Q14.07 11.68 14.74 11.65Q14.21 10.88 13.86 10.21Q13.5 10.68 13.14 10.94Q13.09 10.98 13.03 11.01Q13.05 11.16 13.05 11.28Q13.05 11.54 12.93 11.8ZM12.17 9.13Q12.37 8.66 12.5 8.26Q12.41 8.26 12.32 8.26Q12.02 8.26 11.81 8.03Q11.62 7.79 11.62 7.43Q11.6 7.32 11.62 7.22Q11.21 7.5 10.62 7.82Q10.05 8.15 9.57 8.33L9.57 9.58Q9.87 9.51 10.21 9.4Q10.17 9.08 10.17 8.81Q10.17 8.48 10.35 8.18Q10.5 8.03 10.77 8.03Q11.31 8.03 12.08 9.01Q12.13 9.08 12.17 9.13ZM14.99 7.49Q15.04 7.68 15.04 7.97Q15.04 8.36 14.49 9.31Q14.39 9.48 14.28 9.61Q14.6 9.7 14.75 9.7Q15.02 9.7 15.2 9.02Q15.47 8.13 15.47 7.59Q15.47 7.43 15.23 7.43Q15.17 7.43 14.99 7.49Z"

private const val PATH_NOT_MATCHING =
    "M16.39 5Q16.97 5 17.28 5.38Q17.66 5.83 17.66 6.39Q17.66 6.9 17.4 7.17Q17.03 7.53 15.87 7.71Q16.69 8.29 17.22 9.14Q17.91 10.15 17.91 11.04Q17.91 11.48 17.69 11.77Q17.45 12.17 17.06 12.17Q16.51 12.17 15.2 11.48Q14.72 11.16 14.3 10.82L14.3 11.16Q14.3 11.66 14.22 12.05Q14.77 12.01 15.07 12.01Q16.15 12.01 16.68 12.5Q17.25 13.02 17.25 14.64L17.25 15.68Q17.25 17.37 16.8 18.22Q16.36 18.88 15.38 18.88Q14.96 18.88 14.55 18.53Q11.31 18.88 9.94 18.88Q9.84 18.88 9.76 18.86Q9.45 19 9.05 19Q8.29 19 7.92 18.58Q7.53 18.22 7.53 17.36Q7.61 15.37 7.61 13.5Q7.61 13.06 7.41 12.55Q7.76 12.49 8.32 12.35Q8.71 12.23 9.05 12.23Q9.73 12.23 10.09 12.55Q10.33 12.53 10.62 12.5Q10.14 11.95 9.72 11.28Q8.87 11.95 8.21 11.95Q7.67 11.95 7.16 11.78Q6.67 11.65 6.09 11.65Q6.97 10.17 8.65 8.39Q8.72 8.32 8.78 8.24Q8.39 8.26 8.21 8.26Q7.67 8.26 7.31 7.83Q7 7.41 7 6.87Q7 6.57 7.08 6.27Q7.25 5.89 7.25 5.66Q7.25 5.62 7.19 5.44Q7.46 5.5 7.79 5.5Q8.78 5.5 11.01 5.35Q15.59 5 16.39 5ZM10.49 15.91Q11.51 15.88 12.78 15.73Q13.56 15.62 14.04 15.59Q14.06 15.34 14.06 15.14Q14.06 14.8 13.8 14.77Q11.83 15.23 10.49 15.34ZM14.3 9.85Q14.48 9.9 14.66 9.9Q14.9 9.9 14.9 9.58Q14.9 9.51 14.52 8.95Q14.36 8.62 14.28 8.27Q14.3 8.38 14.3 8.51ZM11.1 9.91Q11.01 10.02 10.92 10.12Q10.38 10.73 9.9 11.13Q10.62 11.22 10.86 11.22Q11.1 11.22 11.1 10.73Z"

private const val PATH_WAITING =
    "M9.54 5.26Q10.02 5.26 10.24 5.47Q10.56 5.74 10.56 6.45Q10.56 7 9.91 8.36Q9.57 9.04 9.25 9.55Q9.51 9.52 9.76 9.52Q10.24 9.52 10.49 9.75Q10.67 9.9 10.74 10.18Q10.8 9.99 10.8 9.78Q10.8 9.72 10.68 9.46Q10.88 9.52 11.03 9.52Q11.45 9.52 12.47 9.39Q12.41 9.16 12.41 8.89Q11.98 8.92 11.75 8.92Q11.3 8.92 10.94 8.59Q10.68 8.29 10.68 7.71Q10.68 7.46 10.77 7.19Q10.86 6.96 10.86 6.7Q10.86 6.63 10.74 6.39L11.09 6.39Q11.48 6.39 12.49 6.27Q12.46 5.86 12.23 5.38Q12.61 5.3 13.2 5.14Q13.62 5 14 5Q14.81 5 15.22 5.41Q15.4 5.6 15.47 5.95Q15.91 5.92 16.09 5.92Q16.59 5.92 16.98 6.3Q17.37 6.72 17.37 7.25Q17.37 8.19 16.41 8.45Q15.96 8.51 15.55 8.56L15.55 8.96Q16.45 8.86 16.75 8.86Q17.22 8.86 17.58 9.25Q17.98 9.64 17.98 10.12Q17.98 11.1 17.07 11.34Q16.84 11.37 16.65 11.39Q16.68 11.62 16.69 11.89Q16.74 11.89 16.75 11.89Q17.24 11.89 17.64 12.28Q18.04 12.69 18.04 13.21Q18.04 14.16 17.07 14.42Q16.88 14.43 16.71 14.46L16.71 15.56Q16.71 17.22 16.29 18.11Q15.84 19 15.14 19Q14.6 19 13.8 17.98Q13.47 17.55 13.18 17.06Q13.08 17.24 12.96 17.4Q12.61 17.79 12.07 17.79Q11.63 17.79 11.19 16.91Q10.68 15.73 10.68 14.9Q10.68 14.86 10.68 14.81Q10.53 14.74 10.4 14.61Q10.14 14.33 10.14 13.76Q10.14 13.47 10.23 13.21Q10.3 13 10.3 12.72Q10.3 12.66 10.2 12.43L10.56 12.43Q11.03 12.43 12.32 12.29Q13.11 12.19 13.76 12.13Q13.76 11.96 13.73 11.81Q12.19 12.01 11.69 12.01Q11.24 12.01 10.89 11.66Q10.74 11.5 10.67 11.25Q10.49 11.69 10.08 12.35Q9.84 12.7 9.63 13Q9.9 13.44 9.9 14.1L9.9 16.75Q9.9 17.93 9.6 18.37Q9.29 18.88 8.56 18.88Q8.16 18.88 7.76 18.43Q7.29 18.02 7.29 17.07Q7.29 16.42 7.4 15.44Q7.44 15.08 7.47 14.72Q7.26 14.77 7.06 14.77Q6.42 14.77 5.96 14.9Q6.4 13.94 7.05 12.72Q7.62 11.77 7.94 11.01Q7.56 11.24 7.14 11.24Q6.55 11.24 6.16 11.39Q6.51 10.27 7.05 8.86Q7.53 7.73 7.79 6.82Q7.89 6.31 7.89 5.92Q7.89 5.71 7.77 5.38Q8.19 5.38 8.75 5.32Q9.13 5.26 9.54 5.26ZM12.63 14.87Q12.9 15.25 13.06 15.58Q13.38 15.62 13.5 15.62Q13.76 15.62 13.76 14.96L13.76 14.77Q13.12 14.83 12.63 14.87Z"

private const val PATH_NOTICE =
    "M10.62 6.17Q10.95 6.17 11.24 6.44Q11.51 6.76 11.51 7.12Q11.51 7.86 10.84 8.04Q10.66 8.07 10.49 8.1L10.49 8.54Q11.05 8.47 11.28 8.47Q11.51 8.47 11.74 8.6Q11.67 8.31 11.57 8.21Q12.02 8.21 12.37 8.1Q12.69 7.98 12.96 7.98Q13.42 7.98 13.66 8.13Q13.75 8.24 13.81 8.36Q14.47 8.53 14.67 8.53Q15.1 8.53 15.1 7.48Q15.1 7.32 14.97 7.32Q14.93 7.32 13.48 7.74Q13.01 7.92 12.67 7.92Q12.23 7.92 11.95 7.65Q11.7 7.44 11.7 6.94Q11.7 6.74 11.78 6.53Q11.89 6.18 11.89 6.04Q11.89 5.89 11.77 5.67Q12.08 5.73 12.23 5.73Q12.63 5.73 13.08 5.56Q15.52 5 15.99 5Q16.7 5 17.17 5.51Q17.64 5.98 17.64 6.83Q17.64 8.22 17.02 9.45Q16.81 9.83 16.62 10.09Q17.08 10.19 17.37 10.57Q17.88 11.33 17.88 12.08Q17.88 13.4 16.99 15.46Q18.05 17.06 18.05 17.67Q18.05 18.03 17.79 18.38Q17.47 18.74 16.97 18.74Q16.7 18.74 15.85 17.65Q15.16 18.74 14.67 18.74Q14.16 18.74 13.73 18.33Q13.67 18.47 13.57 18.61Q13.25 19 12.73 19Q12.25 19 11.98 18.53Q11.63 18.02 11.63 16.68Q11.63 16.38 11.63 16.02Q11.1 16.14 10.62 16.25L10.62 17.79Q10.62 18.36 10.24 18.68Q9.89 19 9.28 19Q8.6 19 8.28 18.62Q7.95 18.3 7.95 17.55Q7.97 17.11 7.97 16.68Q7.35 16.74 6.91 16.74Q6.39 16.74 6.17 16.38Q5.98 16.14 5.95 15.61Q5.95 15.26 6.09 14.78Q6.23 14.47 6.24 14.2Q6.54 14.52 6.91 14.52Q7.42 14.52 8.01 14.44Q8.01 14.16 8.01 13.88Q7.41 13.98 7.15 13.98Q6.82 13.98 6.57 13.72Q6.36 13.49 6.36 13.07Q6.36 12.86 6.42 12.64Q6.48 12.48 6.48 12.26Q6.48 12.22 6.42 12.04L6.68 12.04Q6.79 12.04 6.95 12.01Q6.68 11.49 6.68 11.25Q6.68 11.11 6.7 10.98Q6.45 10.93 6.26 10.74Q6.07 10.52 6.07 10.09Q6.07 9.89 6.14 9.68Q6.2 9.51 6.2 9.31Q6.2 9.27 6.14 9.13L6.36 9.13Q6.76 9.13 7.75 8.95Q7.8 8.95 7.85 8.94Q7.83 8.8 7.83 8.65Q7.83 8.56 7.85 8.48Q7.45 8.53 7.29 8.53Q6.94 8.53 6.7 8.25Q6.48 8.04 6.48 7.6Q6.48 7.41 6.56 7.21Q6.62 7.03 6.62 6.83Q6.62 6.79 6.56 6.65L6.8 6.65Q7.09 6.65 7.89 6.53Q7.89 6.42 7.89 6.33Q7.89 5.92 7.63 5.44Q7.95 5.38 8.48 5.24Q8.84 5.12 9.16 5.12Q9.86 5.12 10.19 5.47Q10.42 5.71 10.46 6.17Q10.55 6.17 10.62 6.17ZM13.88 16.81Q14.22 16.25 14.5 15.72Q14.2 15.26 13.88 14.75ZM14.9 12.66Q15.2 13.01 15.52 13.43Q15.53 13.46 15.53 13.48Q15.82 12.81 15.82 12.46Q15.82 12.4 15.76 12.4Q15.28 12.55 14.9 12.66ZM13.88 10.68Q14.11 10.65 14.37 10.55Q14.78 10.42 15.1 10.31Q14.96 10.19 14.81 10.06Q14.28 9.43 13.88 8.69Q13.88 8.72 13.88 8.77ZM11.66 13.81Q11.66 13.45 11.67 13.08Q11.49 13.28 11.16 13.35Q10.84 13.42 10.57 13.46Q10.62 13.67 10.62 13.9Q11.16 13.79 11.45 13.79Q11.57 13.79 11.66 13.81ZM11.7 11.89Q11.72 11.1 11.74 10.25Q11.63 10.3 11.51 10.33Q11.49 10.33 11.48 10.34Q11.57 10.57 11.57 10.81Q11.57 10.99 11.45 11.24Q11.37 11.36 11.28 11.51Q11.43 11.58 11.58 11.74Q11.64 11.81 11.7 11.89ZM9 11.45Q9.25 10.98 9.4 10.69Q8.78 10.78 8.3 10.84Q8.69 11.11 9 11.45Z"
