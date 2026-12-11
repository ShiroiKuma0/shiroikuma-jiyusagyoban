package com.sysadmindoc.ruledeck.ui.charts.huawei

import android.graphics.BitmapFactory
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import com.sysadmindoc.ruledeck.ui.components.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.sysadmindoc.ruledeck.ui.components.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Share
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore
import com.sysadmindoc.ruledeck.ui.charts.AnnotationText
import com.sysadmindoc.ruledeck.ui.charts.BodyText
import com.sysadmindoc.ruledeck.ui.charts.ChartPalette
import com.sysadmindoc.ruledeck.ui.charts.CountPickerDialog
import com.sysadmindoc.ruledeck.ui.charts.CountPill
import com.sysadmindoc.ruledeck.ui.charts.ActionPill
import com.sysadmindoc.ruledeck.ui.charts.NoteDialog
import com.sysadmindoc.ruledeck.ui.charts.NoteField
import com.sysadmindoc.ruledeck.ui.charts.NotePill
import com.sysadmindoc.ruledeck.ui.charts.LocalBandLanguage
import com.sysadmindoc.ruledeck.ui.charts.NoteText
import com.sysadmindoc.ruledeck.ui.charts.SectionCard
import com.sysadmindoc.ruledeck.ui.charts.SectionTitle
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * One walk, full width.
 *
 * Two states, and the second is the ordinary one for a while: with a map from 白い熊 地図 it shows
 * the route large; without one it shows what the band recorded and offers to send it. Neither is an
 * error state — a walk that has not been shared yet is simply a walk that has not been shared yet.
 */
@Composable
fun HuaweiWalkDetailScreen(
    walk: HuaweiWorkoutStore.Workout,
    sharing: Boolean,
    busy: Boolean,
    message: String?,
    /** Heart rate over this walk's window, from the synced samples. Null when none were stored. */
    heart: com.sysadmindoc.ruledeck.core.storage.HuaweiSampleStats? = null,
    /**
     * The band's own five-second stream, decoded from the sample blobs by whoever opened this.
     *
     * Passed in rather than loaded here, and that is deliberate: the screenshot engine renders one
     * frame and never runs a `produceState`, so a screen that fetched its own data would preview as
     * an empty card and stop being evidence of anything.
     */
    effort: HuaweiWorkoutStore.Effort? = null,
    /** The route and the cutout under it, resolved by the caller for the same reason. */
    plot: com.sysadmindoc.ruledeck.core.huawei.maps.WalkPlot? = null,
    /** The cutout's own pixels, decoded once and shared by every walk that crosses it. */
    base: androidx.compose.ui.graphics.ImageBitmap? = null,
    contentPadding: PaddingValues,
    onShare: () -> Unit,
    onOpenInChizu: () -> Unit,
    onBack: () -> Unit,
    /** Ask 地図 for the base map of this walk's area, once, for every walk that will follow. */
    onFetchMap: () -> Unit = {},
    /**
     * The same map at the viewer's own resolution, decoded by the caller while the viewer is open.
     *
     * Separate from [base] because the two have different budgets out of the same bytes: the cell
     * sub-samples, the viewer does not. Null falls back to [base], so tapping always opens
     * something rather than a black screen while the sharper picture is on its way.
     */
    zoomBase: androidx.compose.ui.graphics.ImageBitmap? = null,
    /**
     * How much of this walk the band actually recorded, and how late its GPS fixed.
     *
     * Null when there is no track to measure. Supplied rather than computed here for the same
     * reason everything else is: it walks the whole polyline once, where the screen would redo it
     * on every recomposition and a preview would never run it at all.
     */
    coverage: com.sysadmindoc.ruledeck.core.huawei.maps.WalkTrack.Coverage? = null,
    /** The viewer was opened: load the full-resolution picture, and fetch a sharper one if this
     *  area has never had one. */
    onZoomOpen: () -> Unit = {},
    /** The viewer was closed: let go of the big bitmap. */
    onZoomClose: () -> Unit = {},
    /** Write the heart rate out as JSON, and the route out as GPX. Both report where they landed. */
    onExportHeart: () -> Unit = {},
    onExportGpx: () -> Unit = {},
    /** What the last export wrote, shown under the buttons. A file nobody can find is not an export. */
    exported: String? = null,
    /**
     * File the walk's annotation — 白い熊's note and stop count, both stated whole.
     *
     * Null means "there is none": a blank note deletes, and re-tapping the stop count on file
     * withdraws it. The screen always sends the annotation it wants the walk to end up with, so
     * there is no partial update for a caller to get wrong.
     */
    onAnnotate: (note: String?, stops: Int?) -> Unit = { _, _ -> },
) {
    BackHandler(onBack = onBack)
    val lang = LocalBandLanguage.current
    // Both editors live at the screen's level, not inside the card: the card is one item of a
    // LazyColumn and would take its own dialog down with it the moment it scrolled out of view.
    var editingNote by remember(walk.id) { mutableStateOf(false) }
    var editingStops by remember(walk.id) { mutableStateOf(false) }
    // The viewer is a dialog, so it lives at the screen's level for the same reason the editors do:
    // the map is one item of a LazyColumn and would take its own dialog down when it scrolled away.
    var zooming by remember(walk.id) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item { TextButton(onClick = onBack) { Text(HuaweiText.back[lang]) } }

        item {
            SectionCard(accent = ChartPalette.STEPS) {
                SectionTitle(walkWhen(walk, lang), ChartPalette.STEPS)
                BodyText(walkClock(walk))
                BodyText(walkStats(walk, lang))
                // Steps, calories and climb, as the band counted them. Decoded since the first day
                // and thrown away on the way to disk until 2026-08-30, so the band's own screen
                // showed figures this one could not.
                walkBandFigures(walk, lang).takeIf { it.isNotEmpty() }?.let { BodyText(it) }
                // Ours, not the band's, and labelled so. Averaged from the samples the sync stored
                // over exactly this walk's window; the band computes its own figure differently and
                // the two are not required to agree.
                heart?.let { hr ->
                    BodyText("${HuaweiText.walksHeart[lang]} ${hr.mean?.let { "%.0f".format(it) }} bpm" +
                        (hr.low?.let { lo -> hr.high?.let { hi -> "  (%.0f–%.0f)".format(lo, hi) } } ?: ""))
                    NoteText("${HuaweiText.walksHeartFromSamples[lang]} · ${hr.n}")
                }

                // Everything below is the route, and the trackless sports have none: no track
                // file, nothing to draw over a cutout, nothing to hand to 地図, and no map to go
                // and fetch. Left in place it offers 白い熊 a base map for a session that happened
                // indoors — which it did, for 機能訓練, because this asked whether the workout was
                // a LIFT rather than whether it has a route (白い熊, 2026-09-04). Sport 255 is not
                // sport 140, and the question was never which one it is.
                if (walk.trackless) {
                    message?.let { NoteText(it) }
                    return@SectionCard
                }

                // The route, drawn over whatever cutout covers this area. No PNG is kept per
                // walk any more — see WalkMap for why that was twenty times the size of the walk.
                var needsMap by remember(walk.id) { mutableStateOf(false) }
                val zoomable = plot?.cutout != null
                Box(
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        // Only when there is a map to zoom. A tap that opens a black dialog is
                        // worse than a tap that does nothing.
                        .then(
                            if (zoomable) {
                                Modifier.clickable {
                                    zooming = true
                                    onZoomOpen()
                                }
                            } else {
                                Modifier
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    WalkMap.Picture(
                        walk = walk,
                        plot = plot,
                        base = base,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
                        // See the same pair in the grid: the row says which absence this is.
                        empty = {
                            NoteText(
                                if (walk.hasTrack) {
                                    HuaweiText.walksTrackUnreadable[lang]
                                } else {
                                    HuaweiText.walksNoFix[lang]
                                },
                                Modifier.padding(horizontal = 10.dp),
                            )
                        },
                        needsMap = {
                            NoteText(HuaweiText.walksAskingMap[lang])
                            LaunchedEffect(walk.id) { needsMap = true }
                        },
                    )
                }
                // The window asks for a missing area by itself. This button is the RETRY — for an
                // area 地図 had no data for, or a request that failed — which is why it is worded
                // as fetching rather than as the only way to get one.
                if (needsMap) {
                    Button(
                        onClick = onFetchMap,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                        shape = RoundedCornerShape(10.dp),
                    ) {
                        if (sharing) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Text(HuaweiText.walksGetMap[lang])
                    }
                } else if (plot != null) {
                    // Only where there is a picture to explain. A walk that came home without a
                    // fix has just said so in the frame above; following that with "the map comes
                    // from 白い熊 地図, which keeps the track" answers a question it did not ask and
                    // implies a route is on its way to somewhere (白い熊, 2026-09-14).
                    NoteText(
                        if (zoomable) {
                            "${HuaweiText.walksMapShared[lang]}  ${HuaweiText.walksZoomOpen[lang]}"
                        } else {
                            HuaweiText.walksMapShared[lang]
                        },
                    )
                }
                // Said plainly, and above the "shared map" line, because it is about THIS walk
                // rather than about how maps work. A route that silently omits half a walk is what
                // made 白い熊 doubt the drawing rather than the recording (2026-09-06).
                coverage?.takeIf { it.partial }?.let { c ->
                    NoteText(
                        warn = true,
                        text = HuaweiText.walksRoutePartial[lang].format(
                            metresShort(c.routeMetres),
                            metresShort(c.bandMetres),
                        ) + "  " +
                            HuaweiText.walksFirstFixLate[lang].format(
                                shortDuration(c.firstFixDelaySeconds, lang),
                            ),
                    )
                }
                if (zooming && plot != null) {
                    WalkMapViewer.Show(
                        plot = plot,
                        base = zoomBase ?: base,
                        // The sharper picture is fetched through the same one-round-trip-at-a-time
                        // machinery as every other 地図 request, so `sharing` is what says it is
                        // running — the viewer only has to show that it is.
                        fetching = sharing,
                        onClose = {
                            zooming = false
                            onZoomClose()
                        },
                    )
                }
                // 地図 itself stays available for zooming and layers, but only for a walk that was
                // actually sent there. Nothing sends walks there by default any more.
                if (walk.trackId != null) {
                    TextButton(
                        onClick = onOpenInChizu,
                        enabled = !busy,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(HuaweiText.walksOpenIn[lang]) }
                }

                message?.let { NoteText(it) }
            }
        }

        // The band's own five-second heart rate, its energy figure, and the recovery afterwards.
        // Directly under the summary because for a lift it IS the summary: a strength session has
        // no distance and no steps, so the card above it is a clock and a calorie count.
        if (effort != null) item { EffortCard(walk, effort) }
        // Then the watch's own after-walk pages, in its order — pace, zones, altitude, cadence,
        // energy and training — each only when this walk carries what it shows.
        if (effort != null) item { androidx.compose.foundation.layout.Column(verticalArrangement = Arrangement.spacedBy(10.dp)) { WalkMetricsCards(walk, effort) } }

        // What 白い熊 made of the walk, as opposed to what the band measured of it. Its own card,
        // directly under the figures, because it is the only thing on this screen that is an answer
        // rather than a reading — and the only thing here that does not exist unless it is given.
        item {
            // Anything that is not a WALK has ONE authored answer, so the card is that answer:
            // titled 「覚え書き」 rather than "your own record", no stop count, and the note editable
            // where it sits instead of behind a dialog (白い熊, 2026-09-03). A walk keeps the fuller
            // card — it has a stop count to carry, and the dialog is what names which of the two is
            // being answered.
            //
            // It read `isStrength` until 2026-09-11, which left 機能訓練 — the third kind, added
            // after this line was written — being asked how many times a rehab session stopped. See
            // [HuaweiWorkoutStore.Kind.countsStops]: the rule belongs to the kind, so the next window
            // cannot inherit the question by default again.
            if (!walk.kindOf.countsStops) {
                SectionCard(accent = ChartPalette.HEART_RATE) {
                    SectionTitle(AnnotationText.note[lang], ChartPalette.HEART_RATE)
                    NoteField(
                        note = walk.note,
                        onSave = { text -> onAnnotate(text.trim().ifEmpty { null }, walk.stops) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                return@item
            }

            SectionCard(accent = ChartPalette.STEPS) {
                SectionTitle(AnnotationText.own[lang], ChartPalette.STEPS)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        AnnotationText.stops[lang],
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    // Black pill, yellow number, yellow border — 白い熊's own words for it
                    // (2026-09-02). Labelled, because a bare digit beside a distance and a duration
                    // would be a third measurement rather than an answer to a question.
                    CountPill(count = walk.stops, onClick = { editingStops = true })
                }
                NotePill(note = walk.note, onClick = { editingNote = true })
            }
        }

        // 地図's own arithmetic over the same GPX, shown beside the band's and never blended with
        // it. Two independent readings of one route are what catches a decoder that has the format
        // slightly wrong — which is not hypothetical here — so a disagreement is worth seeing.
        walk.chizu?.let { c ->
            item {
                SectionCard(accent = ChartPalette.AXIS_TEXT) {
                    SectionTitle(HuaweiText.walksChizuFigures[lang], ChartPalette.AXIS_TEXT)
                    val km = c.distanceMetres?.let { "%.2f km".format(Locale.US, it / 1000.0) }
                    // Labelled `span`: 地図 measures first fix to last, stops included. That is a
                    // different quantity from the band's running time above, not a disagreement
                    // with it — and unlabelled, the two look like a contradiction on one screen.
                    val span = c.durationSeconds?.let { "${HuaweiText.walksSpan[lang]} ${hhmm(it, lang)}" }
                    val moving = c.movingSeconds?.let { "${HuaweiText.walksMoving[lang]} ${hhmm(it, lang)}" }
                    val climb = c.climbMetres?.let { up ->
                        val down = c.descentMetres ?: 0.0
                        "↑%.0f m ↓%.0f m".format(Locale.US, up, down)
                    }
                    BodyText(listOfNotNull(km, span, moving, climb).joinToString(" · "))

                    // 地図's active time is the ONE figure here that measures the same thing the
                    // band's does, so it is the only one worth putting side by side. Shown with the
                    // difference spelled out rather than left for the reader to subtract — a
                    // disagreement here says one of the two is reading the walk wrongly, and that
                    // is the whole reason this card exists.
                    c.activeSeconds?.let { active ->
                        val band = walk.durationSeconds
                        val gap = band?.let { b ->
                            val s = active - b
                            " (${if (s >= 0) "+" else "−"}${abs(s)} s)"
                        }.orEmpty()
                        NoteText(
                            "${HuaweiText.walksAgainstBand[lang]}: " +
                                "${HuaweiText.walksActive[lang]} ${hhmm(active, lang)}$gap",
                        )
                    }
                }
            }
        }

        // Not "Files" any more, because there are none. Everything the band sent is a row in the
        // database and travels in the app's own export; this card is the door OUT of it, for when
        // 白い熊 wants a copy somewhere else. Both write to `/sdcard/tmp` and say where they landed
        // — a file nobody can find has not been exported.
        item {
            SectionCard(accent = ChartPalette.AXIS_TEXT) {
                SectionTitle(HuaweiText.walksExportTitle[lang], ChartPalette.AXIS_TEXT)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (walk.hasHeart) {
                        ActionPill(
                            label = AnnotationText.exportHeart[lang],
                            icon = Icons.Filled.Download,
                            enabled = !busy,
                            onClick = onExportHeart,
                        )
                    }
                    // A GPX is generated from the band's own track file on the way out. Nothing
                    // keeps one: it is a lossy rendering under an earth radius and a datum that are
                    // both still unproven, so a stored copy could only go stale against a decoder
                    // that later turns out to have been wrong.
                    if (walk.hasTrack) {
                        ActionPill(
                            label = AnnotationText.exportGpx[lang],
                            icon = Icons.Filled.Download,
                            enabled = !busy,
                            onClick = onExportGpx,
                        )
                    }
                }
                // Hand the route to 白い熊 地図, for looking at it there with the zoom and the layers
                // a picture cannot have.
                //
                // Not automatic, and never again by default: sending every walk over is what filled
                // 地図's library with dozens of near-identical routes down the same streets. The
                // grid's own picture needs nothing from 地図 but the shared base map, which the
                // window fetches by itself — so this is for when 白い熊 actually wants the walk in
                // 地図, which is a different question from wanting to see it.
                if (walk.hasTrack) {
                    Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ActionPill(
                            label = HuaweiText.walksSend[lang],
                            icon = Icons.Filled.Share,
                            enabled = !busy,
                            onClick = onShare,
                        )
                        if (sharing) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    }
                }
                exported?.let { NoteText(it) }
            }
        }
    }

    if (editingNote) {
        NoteDialog(
            title = walkWhen(walk, lang),
            note = walk.note,
            onSave = { text ->
                onAnnotate(text, walk.stops)
                editingNote = false
            },
            onDismiss = { editingNote = false },
        )
    }
    if (editingStops) {
        CountPickerDialog(
            title = AnnotationText.stopsAsk[lang],
            current = walk.stops,
            range = STOPS_RANGE,
            onPick = { n ->
                // Re-tapping the number on file withdraws it, exactly as re-tapping a 1–5 rating
                // does. A count you can change but never take back turns a stray tap into data
                // 白い熊 did not author.
                onAnnotate(walk.note, if (walk.stops == n) null else n)
                editingStops = false
            },
            onDismiss = { editingStops = false },
        )
    }
}

/**
 * How many stops the picker offers.
 *
 * Zero is a real answer — "I did not stop" is a different statement from "I have not said" — so the
 * range starts there, and the absence of any value is what "not answered" means. The top is a round
 * ten: the longest walk on file paused twice, and a picker that needs scrolling to reach the number
 * you want is a picker that gets the wrong number tapped.
 */
internal val STOPS_RANGE = 0..9

