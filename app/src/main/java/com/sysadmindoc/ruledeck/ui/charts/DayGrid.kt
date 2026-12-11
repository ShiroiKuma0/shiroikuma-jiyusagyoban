package com.sysadmindoc.ruledeck.ui.charts

import com.sysadmindoc.ruledeck.core.time.present
import com.sysadmindoc.ruledeck.core.time.atOwn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * One square of a day calendar, already reduced to what the grid draws.
 *
 * Deliberately dumb: colours rather than ratings, a string rather than a value. Every screen that
 * shows a calendar of days decides for itself what a day MEANS and hands over the appearance, so the
 * grid has no opinion about nights, ratings or rehab and cannot acquire one. That is what lets the
 * 運動と回復 register and 機能訓練 share a calendar instead of owning two that drift.
 */
data class DayGridCell(
    val epochDay: Long,
    /** Null leaves the tile the grid's own empty fill — "nothing was recorded for this day". */
    val fill: Color? = null,
    /** The one foreground [fill] is chosen to carry. Null takes the note ink. */
    val ink: Color? = null,
    /** What the tile prints, if anything. */
    val label: String = "",
    /** A frame around the tile, drawn INSIDE it. Null leaves the fill unbordered. */
    val border: Color? = null,
    /** Whether [label] is bold. The rating grids want it; a plain date does not. */
    val bold: Boolean = true,
    /** Whether the day carries something 白い熊 wrote. Drawn INSIDE the tile, top-right. */
    val hasNote: Boolean = false,
    /**
     * A ringed mark in the tile's top-LEFT corner, or null for none.
     *
     * A string rather than a count, because the grid must not decide when one is worth drawing: a
     * calendar of sessions shows it only above one (a badge saying "1" on every filled day says
     * nothing), while a calendar of stops shows every answer including "0", since "I did not stop"
     * is a statement and an absent badge is the lack of one. Both rules are the caller's, and a
     * grid that tried to hold them both would end up holding neither. (白い熊, 2026-09-11.)
     */
    val badge: String? = null,
    /** The bar under the tile, as a fraction of the cell's width. Null draws none. */
    val bar: Float? = null,
    /** The day's body weight, already formatted ("134.2"), or null. Drawn by [DayGridStyle.RATINGS]. */
    val weight: String? = null,
)

/**
 * The two calendars this grid draws, and what actually differs between them.
 *
 * Not a flag per difference: the differences are not independent. A calendar whose tile carries a
 * RATING needs its date above the tile, and one whose tile IS the date can afford tighter rows and a
 * real gutter at the weekend because nothing else is competing for the space. Naming the two lets a
 * change to one be a change to one.
 */
enum class DayGridStyle {
    /** 運動と回復: a date label, then a tile carrying that night's 1–5. */
    RATINGS,

    /**
     * 機能訓練: one filled cell per day with its own date in it, rows tight, weekend pushed apart.
     *
     * The metrics are 白い熊's choice from ten rendered options (2026-09-03, option 9): every day is
     * a filled cell so the calendar reads as a block rather than a scatter, and the weekend gets
     * eight dp of air either side of its rule — a hairline alone was a line among lines, and it is
     * the GAP that separates while the rule only marks where the gap falls.
     */
    DAYS,
}

/** How many week rows the calendar shows at once; the rest of the window scrolls into view. */
private const val VISIBLE_WEEKS = 5

/**
 * The month a grid row opens, or null when it opens none.
 *
 * A month boundary almost never falls on a Monday, so the rule cannot be drawn between two rows and
 * be honest about where the month starts. It is drawn above the row that CONTAINS the 1st instead:
 * that row is the first one with any of the new month in it, which is what "the beginning of the
 * month" means to someone scrolling. [isFirst] labels the top row whatever its dates, because the
 * top of the window has no preceding rule to inherit a month from.
 */
private fun gridMonthOpenedBy(week: List<DayGridCell?>, isFirst: Boolean): java.time.YearMonth? {
    val days = week.filterNotNull()
    if (days.isEmpty()) return null
    days.firstOrNull { LocalDate.ofEpochDay(it.epochDay).dayOfMonth == 1 }
        ?.let { return BandMonths.ofEpochDay(it.epochDay) }
    return if (isFirst) BandMonths.ofEpochDay(days.first().epochDay) else null
}

/**
 * The day's own count, ringed, in the tile's own ink — sessions on a rehab calendar, stops on a
 * walks one. Nothing at all when the caller passed none.
 *
 * Top-LEFT wherever it appears, because the right corner is the note's (白い熊, 2026-09-11: stops on
 * the left, the note on the right). The ring is what separates it from the date beside it — a numeral
 * next to a numeral reads as part of it.
 */
@Composable
private fun TileBadge(badge: String?, ink: Color) {
    if (badge == null) return
    Box(
        Modifier.size(18.dp).border(1.5.dp, ink, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            badge,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp, lineHeight = 12.sp),
            fontWeight = FontWeight.Bold,
            color = ink,
        )
    }
}

/**
 * "I wrote something about this day", in the tile's top-right corner.
 *
 * It has been three things before this: a dot, which said nothing and vanished on the emerald; a note
 * glyph on a black chip inside the tile, at half again the size asked for, which covered the very
 * rating the tile exists to show; and then a mark in the strip below the tile, where it could obscure
 * nothing but sat a row away from the day it belonged to. 白い熊 asked for it back inside, top-right
 * (2026-09-11), and what makes it work there is the size — small enough that the numeral keeps the
 * middle of the tile — plus the day tile growing a strip of its own for the marks to live in.
 *
 * **On its own black ground, ringed in the annotation yellow** (白い熊, 2026-09-20: *"the notes must
 * have a black background and yellow border — otherwise they are almost invisible on green, and
 * invisible on yellow"*). A bare glyph took its legibility from whatever fill it landed on, and the
 * fills are the whole point of these tiles: yellow-on-emerald was a mark you had to look for, and
 * the dodge that kept it visible on a light fill — the tile's own ink — put a BLACK note glyph on
 * the yellow 1s, the same mark in the same ink as the numeral beside it. The chip carries its own
 * contrast instead, so the mark is one object everywhere and reads at a glance on every fill.
 *
 * That is the annotation language's own livery rather than a new one: black ground, yellow border,
 * yellow glyph is exactly what [CountPill] and [NotePill] are. The chip is also what was wrong the
 * FIRST time, so it is sized down to the footprint the bare glyph had — a 14 dp icon, a dp of air,
 * and the 1.5 dp border — and the numeral it sits beside keeps the clearance it had yesterday.
 */
@Composable
private fun TileNote(hasNote: Boolean) {
    if (!hasNote) return
    Box(
        Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(ANNOTATION_FILL)
            .border(1.5.dp, ANNOTATION_INK, RoundedCornerShape(4.dp))
            .padding(1.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            Icons.Filled.EditNote,
            contentDescription = null,
            tint = ANNOTATION_INK,
            modifier = Modifier.size(14.dp),
        )
    }
}

/**
 * Five weeks, Monday first, each day a tile carrying that night's rating.
 *
 * The tile is filled with [feltColor] and prints the 1–5, so a run of good nights and a run of bad
 * ones are different shapes on the page — which is the only thing a five-week grid is actually good
 * at, and the reason it exists at all. It replaced three anonymous dots that said the same thing for
 * a night rated 3 and a night never rated: a count of markers is not a reading, and 白い熊 could not
 * tell one from the other (2026-08-11). The session load survives as the bar beneath. The marker count
 * does not survive here at all: it rang the tile in the tile's own ink, which meant a yellow border on
 * every 3 and a white one on every 5, and once today had a border of its own that was three borders
 * saying three things in one grid (白い熊, 2026-08-16). It is on every line of the table below instead,
 * beside the values it counts — which is where a count belongs when the tile is already a reading.
 *
 * **Every tile is a button.** A tile is the smallest thing on the screen that names one night, so it
 * is the natural place to reach for when a night is wrong — and unlike the table below it, the grid
 * has a square for a day the band recorded nothing at all, which is precisely the day a rating is
 * most likely to be missing from. Ratings on such days reach [SessionRegister.DayCell.felt] straight
 * from the store, so a tap fills a blank tile in rather than appearing to do nothing.
 */
@Composable
fun DayGrid(
    days: List<DayGridCell>,
    zone: ZoneId,
    /** The tapped tile's epoch day. */
    onTap: (Long) -> Unit,
    /**
     * How many week rows are on screen at once; the rest scrolls.
     *
     * Five for a full calendar. The 機能訓練 card passes two, because a cut-out inside a card that is
     * itself inside a scrolling report must not have a scroller of its own — two nested scrollers in
     * the same direction fight over every drag.
     */
    visibleWeeks: Int = VISIBLE_WEEKS,
    /**
     * Which of the two calendars this is. See [DayGridStyle].
     */
    gridStyle: DayGridStyle = DayGridStyle.RATINGS,
) {
    val dateInTile = gridStyle == DayGridStyle.DAYS
    // The weekend gutter, the column gap and the row padding are all tighter for a day calendar —
    // see [DayGridStyle.DAYS] for why each one moves.
    val weekendGutter = if (dateInTile) 8.dp else 0.dp
    val columnGap = if (dateInTile) 3.dp else 4.dp
    // NO vertical padding on a ratings row (白い熊, 2026-09-20: "remove the padding in the calendar
    // between the rows"). A ratings row already carries three pieces of air the day calendar does
    // not — the date line's own leading, the 2.5 dp the tile sits in so today's ring never touches
    // the fill, and the load-bar strip below — so three more dp at each end was the fourth, and the
    // one that did nothing. The rows abut now, which also lets the weekend rule run unbroken.
    val rowPadding = if (dateInTile) 1.5.dp else 0.dp
    val style = LocalChartStyle.current
    // Today, marked wherever it lands. Five weeks of squares are five weeks of squares: without a
    // fixed point 白い熊 has to count columns to find the morning being asked about, and the tile most
    // likely to be tapped is exactly the one hardest to locate. (白い熊, 2026-08-16.)
    val todayEpochDay = remember(zone) { LocalDate.now(zone.present()).toEpochDay() }
        val labels = remember(zone) { DateTimeFormatter.ofPattern("d") }

    // Pad the head so the first column really is Monday.
    val first = days.firstOrNull() ?: return
    val firstDow = Instant.ofEpochMilli(first.epochDay * 86_400_000L).atOwn(zone).dayOfWeek.value // 1=Mon
    val cells: List<DayGridCell?> = List(firstDow - 1) { null } + days

    val lang = LocalBandLanguage.current
    val heads = when (lang) {
        BandLanguage.EN -> listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        BandLanguage.CS -> listOf("Po", "Út", "St", "Čt", "Pá", "So", "Ne")
        BandLanguage.JA -> listOf("月", "火", "水", "木", "金", "土", "日")
    }

    // The rows are a fixed window that SCROLLS, not a list that grows: the register reaches a month
    // and a half back (see [RecoveryBuild.gridStart]) while the card stays the height it is today, so
    // the screen below it does not move as the weeks accumulate. It opens at the BOTTOM — today's
    // week — because that is the row every other row is read relative to, and scrolling back through
    // the months is the gesture this window exists for. (白い熊, 2026-08-18.)
    //
    // Derived from the type rather than hardcoded: everything in a week row is a fixed dp except the
    // date label, which grows with the font-scale preference, and a viewport pinned at a literal 370
    // would clip the last row the moment 白い熊 moved that slider.
    val density = LocalDensity.current
    // date + gap + (tile 34 + its 2.5 ring inset either side) + gap + load-bar strip
    //
    // The day calendar has no strip at all any more: the note moved into the tile (白い熊,
    // 2026-09-11) and the load bar was never drawn there, so the 18 dp it reserved was 18 dp of
    // nothing per row — five rows of it in a full calendar, and a fifth of the 機能訓練 card.
    // The ratings strip is 8 dp rather than 18 for the same reason: the bar it holds is 4 dp tall
    // and the other fourteen were the gap 白い熊 asked to close (2026-09-20).
    val ratingCell = ratingCellHeight()
    val weekRow =
        if (dateInTile) 3.dp + 49.dp else ratingCell + RATING_ROW_GAP * 2
    val headLine = MaterialTheme.typography.titleMedium.lineHeight
    val monthRule = (if (headLine.isSp) with(density) { headLine.toDp() } else 22.dp) + 12.dp
    val viewport = weekRow * visibleWeeks + monthRule

    val weeks = cells.chunked(7)
    // A window that scrolls ONLY when there is more than fits. The two-week cut-out has exactly its
    // own two rows and must not be given a fixed height: the month rules between rows are drawn
    // inside the window and the viewport arithmetic cannot know how many there will be, so a cut-out
    // that spans a month boundary came out with its second row sliced off (白い熊, 2026-09-03).
    // Unconstrained, the Column simply wraps whatever it holds and nothing can be cut.
    val scrolls = weeks.size > visibleWeeks
    val scroll = rememberScrollState()
    var openedAtToday by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(scroll.maxValue) {
        if (!openedAtToday && scroll.maxValue > 0) {
            scroll.scrollTo(scroll.maxValue)
            openedAtToday = true
        }
    }

    // No gap between the rows: the weekend rule has to run unbroken down the grid, and a segment
    // cannot cover space that belongs to the parent's arrangement. The breathing room moved inside
    // each day cell instead, where the rule spans it too. (白い熊, 2026-08-11: "make it a full line".)
    Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        // Outside the scrolling box, so the column a square sits in is still nameable after scrolling
        // back six weeks — a weekday header that scrolls away is a header that is never there when
        // it is wanted.
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.height(IntrinsicSize.Min),
        ) {
            for (i in 0 until 7) {
                Box(
                    Modifier.weight(1f).padding(bottom = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(heads[i], style = MaterialTheme.typography.bodyMedium, color = style.axisText)
                }
                // The week splits after Friday: the weekend is the part of a row that is remembered
                // differently from the rest of it, so it gets a rule rather than more spacing.
                if (i == 4) {
                    Box(
                        Modifier.padding(horizontal = weekendGutter).width(1.5.dp).fillMaxHeight()
                            .background(sectionInk),
                    )
                }
            }
        }
        Column(
            if (scrolls) Modifier.height(viewport).verticalScroll(scroll) else Modifier,
        ) {
        weeks.forEachIndexed { wi, week ->
            // Which month this row opens, if any: the one whose 1st it contains — and for the first
            // row in the window, simply the month it starts in, so the top of the grid is labelled
            // too rather than only the boundaries below it.
            gridMonthOpenedBy(week, wi == 0)?.let { ym ->
                MonthDivider(ym, topPadding = if (wi == 0) 0.dp else 6.dp)
            }
            // Only where the rule actually separates two days. On the last row the grid runs out
            // mid-week, and a line hanging past the final date divides nothing.
            val ruleHere = week.getOrNull(4) != null && week.getOrNull(5) != null
            Row(
                horizontalArrangement = Arrangement.spacedBy(columnGap),
                modifier = Modifier.height(IntrinsicSize.Min),
            ) {
                for (i in 0 until 7) {
                    val cell = week.getOrNull(i)
                    if (!dateInTile) {
                        // 運動と回復: one cell per day holding all three of its lines — see
                        // [RatingDayCell]. Rows sit RATING_ROW_GAP apart rather than abutting, so the
                        // cells read as separate days; the weekend rule spans the gap regardless.
                        Box(Modifier.weight(1f).padding(vertical = RATING_ROW_GAP)) {
                            if (cell == null) {
                                Spacer(Modifier.height(ratingCell))
                            } else {
                                RatingDayCell(
                                    cell = cell,
                                    day = labels.format(Instant.ofEpochMilli(cell.epochDay * 86_400_000L).atOwn(com.sysadmindoc.ruledeck.core.time.OwnZone.id())),
                                    today = cell.epochDay == todayEpochDay,
                                    height = ratingCell,
                                    onTap = { onTap(cell.epochDay) },
                                )
                            }
                        }
                    } else
                    Column(
                        Modifier.weight(1f).padding(vertical = rowPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        if (cell == null) {
                            Spacer(Modifier.height(38.dp))
                        } else {
                            val dayNumber = labels.format(
                                Instant.ofEpochMilli(cell.epochDay * 86_400_000L).atOwn(com.sysadmindoc.ruledeck.core.time.OwnZone.id()),
                            )
                            if (!dateInTile) {
                                Text(
                                    dayNumber,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = sectionNote,
                                )
                            }
                            // The tile: the rating, in its own colour. A ring means at least one
                            // marker was outside usual that night — a qualifier on the score, never
                            // a substitute for it.
                            val skin = ScaleSkin(
                                cell.fill ?: style.grid,
                                null,
                                cell.ink ?: sectionNote,
                            )
                            // A border on a tile means TODAY, and means nothing else.
                            //
                            // The marker count used to ring the tile in its own ink, which put a
                            // yellow border on every 3 and a white one on every 5 — so the moment
                            // today got a border of its own there were three different borders in one
                            // grid and a 3 two weeks ago looked exactly like this morning. The ring is
                            // gone rather than recoloured: the fills have been solid and unbordered by
                            // 白い熊's own decision since 2026-08-12, and any ring at all is a border
                            // on a solid fill. (白い熊, 2026-08-16: "remove the yellow border from
                            // ordinary 3s and the white border from 5s".) The count it carried is on
                            // every line of the table below, beside the values that produced it.
                            //
                            // Outside the tile with a gap, not on its edge, so the fill stays exactly
                            // the solid rectangle the scale specifies.
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (cell.epochDay == todayEpochDay) {
                                            Modifier
                                                .border(1.5.dp, sectionInk, RoundedCornerShape(8.dp))
                                                .padding(2.5.dp)
                                        } else {
                                            Modifier.padding(2.5.dp)
                                        },
                                    ),
                            ) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(if (dateInTile) 44.dp else 34.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(skin.fill)
                                    .then(
                                        cell.border?.let {
                                            Modifier.border(1.5.dp, it, RoundedCornerShape(5.dp))
                                        } ?: Modifier,
                                    )
                                    // The whole tile, not the digit inside it: these squares are a
                                    // seventh of a phone's width, and a hit area any smaller than the
                                    // paint would be a target 白い熊 has to aim at.
                                    .clickable { onTap(cell.epochDay) },
                                contentAlignment = Alignment.Center,
                            ) {
                                // ONE line, in both calendars: the date (or the rating) centred and
                                // as large as the tile allows, with the marks overlapping its line
                                // from the corners rather than sitting in a row above it.
                                //
                                // It was stacked for one build — a marks strip along the top, the
                                // date centred underneath — which kept them from ever touching and
                                // cost the date its size. 白い熊, 2026-09-11: *"you keep it as two
                                // lines basically … I don't want this. Make the date text bigger, not
                                // on a separate line — the note can reach into the date's line,
                                // reaching all the way down to the mid of the date's text, there is
                                // space."* So the marks reach DOWN into the numeral's band and the
                                // numeral owns the middle of the tile: they share the height and
                                // divide the width, which is what makes a day cell wide enough on the
                                // unfolded screen to carry all three.
                                Text(
                                    if (dateInTile) dayNumber else cell.label,
                                    style = if (dateInTile) MaterialTheme.typography.headlineSmall
                                    else MaterialTheme.typography.titleMedium,
                                    fontWeight = if (cell.bold) FontWeight.Bold else FontWeight.Normal,
                                    color = skin.ink,
                                    maxLines = 1,
                                )
                                // Hard into the corners: every dp of inset is a dp taken off the
                                // numeral's clearance, and on the FOLDED cover panel — 1008 px at
                                // density 390, so 413 dp, seven columns, a tile some 45 dp wide —
                                // there is no clearance to spend. Unfolded it is 915 dp and the
                                // marks sit well clear of the date.
                                Box(Modifier.align(Alignment.TopStart).padding(1.dp)) {
                                    TileBadge(cell.badge, skin.ink)
                                }
                                Box(Modifier.align(Alignment.TopEnd).padding(1.dp)) {
                                    TileNote(cell.hasNote)
                                }
                            }
                            }
                            // The strip under the tile, which now carries ONE thing: the session
                            // load of a rated night. The note used to share it and has moved into
                            // the tile (白い熊, 2026-09-11), so the day calendar — which never drew
                            // a load bar — no longer reserves the height at all.
                            //
                            // Eight dp, and the bar at the TOP of them: the bar belongs to the tile
                            // above it, so it hangs from that tile rather than floating at the far
                            // end of a strip that was mostly the gap to the next row's date.
                            if (!dateInTile) Box(Modifier.fillMaxWidth().height(8.dp)) {
                                cell.bar?.takeIf { it > 0f }?.let { load ->
                                    Box(
                                        Modifier
                                            .align(Alignment.TopCenter)
                                            .fillMaxWidth(load.coerceIn(0.15f, 1.0f))
                                            .height(4.dp)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(ChartPalette.HEART_RATE),
                                    )
                                }
                            }
                        }
                    }
                    // The width is reserved either way, so the columns stay aligned on the row that
                    // does not draw it.
                    if (i == 4) {
                        Box(
                            Modifier
                                .padding(horizontal = weekendGutter)
                                .width(1.5.dp)
                                .fillMaxHeight()
                                .background(if (ruleHere) sectionInk else Color.Transparent),
                        )
                    }
                }
            }
        }
        }
    }
}

/** Space above and below every ratings cell, so two weeks never touch. */
private val RATING_ROW_GAP = 2.dp

/** The ratings cell's three type sizes — V4 of the 2026-10-30 mock-ups, chosen by 白い熊. */
private val RATING_DATE_SIZE = 12.5.sp
private val RATING_DIGIT_SIZE = 18.sp
private val RATING_WEIGHT_SIZE = 13.sp

/** Inside every cell's edge, and the extra step today's contents take inside its thick frame. */
private val RATING_INSET = 3.dp
private val TODAY_FRAME = 4.8.dp
private val TODAY_EXTRA = TODAY_FRAME - 1.5.dp

/**
 * How tall a ratings cell is: the digit's line and the weight chip's, stacked, plus the insets —
 * measured from the type, so it grows with the font-scale preference instead of clipping at 1.3.
 *
 * Every cell is today-sized. Today's contents step inside its frame, and if that made today's cell
 * taller its whole week would be taller than the rest.
 */
@Composable
private fun ratingCellHeight(): androidx.compose.ui.unit.Dp {
    val density = LocalDensity.current
    return with(density) {
        val digit = (RATING_DIGIT_SIZE * 1.15f).toDp()
        val chip = (RATING_WEIGHT_SIZE * 1.25f).toDp() + 2.dp * 1.5f + 1.1.dp * 2
        (RATING_INSET + TODAY_EXTRA) * 2 + digit + 2.dp + chip
    }
}

/**
 * One day of the 運動と回復 calendar: date, rating and weight in ONE cell (白い熊, 2026-10-30).
 *
 * The rating is the cell — its colour fills the whole of it, so a run of good mornings and a run of
 * bad ones are still different shapes on the page. On that colour sit two black objects: the date in
 * a light-blue-ringed box top-left, and the weight on a yellow-ringed chip along the foot — the
 * explanation ink and the data ink, each on the black ground that keeps it legible on every fill.
 * The digit stands at the cell's true centre, at the same height whether or not the day was weighed,
 * so a week of ratings reads as one line.
 *
 * Today is marked twice over, because it is the cell most likely to be tapped and the hardest to find
 * in five weeks of squares: its date box turns yellow, and a frame three times the old ring's weight
 * runs round the cell. The contents step inside the frame so it covers nothing.
 *
 * The session-load bar that hung under the old tile is not drawn here: the cell has no strip for it,
 * and 白い熊 chose this layout without one. The load is still in the entries below the calendar.
 */
@Composable
private fun RatingDayCell(
    cell: DayGridCell,
    day: String,
    today: Boolean,
    height: androidx.compose.ui.unit.Dp,
    onTap: () -> Unit,
) {
    val style = LocalChartStyle.current
    val fill = cell.fill ?: style.grid
    val ink = cell.ink ?: sectionNote
    val shape = RoundedCornerShape(6.dp)
    val inset = RATING_INSET + if (today) TODAY_EXTRA else 0.dp
    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(fill)
            .then(if (today) Modifier.border(TODAY_FRAME, sectionInk, shape) else Modifier)
            // The whole cell is the target — see the note on the old tile.
            .clickable(onClick = onTap),
    ) {
        Column(Modifier.fillMaxSize().padding(inset)) {
            Box(Modifier.fillMaxWidth().weight(1f)) {
                // The date, boxed.
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .clip(RoundedCornerShape(4.5.dp))
                        .background(if (today) sectionInk else ANNOTATION_FILL)
                        .then(
                            if (today) Modifier
                            else Modifier.border(1.1.dp, sectionNote, RoundedCornerShape(4.5.dp)),
                        )
                        .padding(horizontal = 3.5.dp, vertical = 0.5.dp),
                ) {
                    Text(
                        day,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontSize = RATING_DATE_SIZE,
                            lineHeight = RATING_DATE_SIZE * 1.2f,
                        ),
                        fontWeight = FontWeight.Bold,
                        color = if (today) Color.Black else sectionNote,
                        maxLines = 1,
                    )
                }
                if (cell.label.isNotEmpty()) {
                    Text(
                        cell.label,
                        Modifier.align(Alignment.Center),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = RATING_DIGIT_SIZE,
                            lineHeight = RATING_DIGIT_SIZE * 1.15f,
                        ),
                        fontWeight = if (cell.bold) FontWeight.Bold else FontWeight.Normal,
                        color = ink,
                        maxLines = 1,
                    )
                }
                Box(Modifier.align(Alignment.TopEnd)) { TileNote(cell.hasNote) }
            }
            Spacer(Modifier.height(2.dp))
            // The weight — or the chip's height left empty, so the digit above keeps its place.
            val chipText = MaterialTheme.typography.bodyMedium.copy(
                fontSize = RATING_WEIGHT_SIZE,
                lineHeight = RATING_WEIGHT_SIZE * 1.25f,
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .then(
                        if (cell.weight != null) Modifier
                            .clip(RoundedCornerShape(4.5.dp))
                            .background(ANNOTATION_FILL)
                            .border(1.1.dp, ANNOTATION_INK, RoundedCornerShape(4.5.dp))
                        else Modifier,
                    )
                    .padding(vertical = 1.5.dp + 1.1.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    cell.weight ?: " ",
                    style = chipText,
                    color = ANNOTATION_INK,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}
