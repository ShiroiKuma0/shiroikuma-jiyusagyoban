package com.sysadmindoc.ruledeck.ui.charts.huawei

import com.sysadmindoc.ruledeck.core.time.atOwn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sysadmindoc.ruledeck.core.huawei.HuaweiStatus
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSyncProgress
import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.BodyText
import com.sysadmindoc.ruledeck.ui.charts.ChartPalette
import com.sysadmindoc.ruledeck.ui.charts.ChartViewport
import com.sysadmindoc.ruledeck.ui.charts.LocalBandLanguage
import com.sysadmindoc.ruledeck.ui.charts.LocalChartStyle
import com.sysadmindoc.ruledeck.ui.charts.MetricPreviewCard
import com.sysadmindoc.ruledeck.ui.charts.NoteText
import com.sysadmindoc.ruledeck.ui.charts.DailySummaryCard
import com.sysadmindoc.ruledeck.ui.charts.HealthIndexCard
import com.sysadmindoc.ruledeck.ui.charts.DeviationStrip
import com.sysadmindoc.ruledeck.ui.charts.RecoveryCard
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore
import com.sysadmindoc.ruledeck.ui.charts.ActionPill
import com.sysadmindoc.ruledeck.ui.charts.SectionCard
import com.sysadmindoc.ruledeck.ui.charts.SectionTitle
import com.sysadmindoc.ruledeck.ui.charts.SubHeading
import com.sysadmindoc.ruledeck.ui.charts.rememberCrosshairState
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

/**
 * The Huawei band's report.
 *
 * Shares the Hume screen's one structural claim — **one viewport and one crosshair across every
 * card** — because a stacked column of health charts is only worth stacking if it can be read
 * across, and it cannot be if each chart is on its own clock.
 *
 * What it does not share is the Hume screen's content. There is no index and no recovery here, and
 * that absence is stated in a card rather than shown as an empty one: an empty card implies the band
 * is failing to deliver something we ask for, when in fact we do not ask yet.
 */
/** The key the sleep card opens under — it has no MetricSpec of its own. */
const val SLEEP_KEY = "hw:sleep"
/** The Watch D3's blood-pressure and ECG pages: their own screens, not a metric detail. */
const val BP_KEY = "hw:bp"
const val ECG_KEY = "hw:ecg"
const val PWA_KEY = "hw:pwa"

/**
 * The 機能訓練 page's own key in the same `selected` slot the metric detail screens use.
 *
 * Prefixed like every other Huawei key so a deep link can name it and it cannot collide with a Hume
 * one — see `HuaweiKeys` for why that prefix is permanent.
 */
const val REHAB_KEY = "hw:rehab"

/**
 * Route prefix for one strip row's history page — `hw:marker:HRV` and so on.
 *
 * The same `selected` string every other route on this screen uses, rather than a second piece of
 * navigation state: the back stack, `rememberSaveable` and the existing dismissal then all keep
 * working for free, and a rotation does not drop the page 白い熊 was reading.
 */
const val MARKER_PREFIX = "hw:marker:"

@Composable
fun HuaweiDashboardScreen(
    state: HuaweiDashboardState,
    progress: HuaweiSyncProgress,
    contentPadding: PaddingValues,
    onSync: () -> Unit,
    onOpenMetric: (String) -> Unit,
    /** Opens one strip row's own history page. */
    onOpenMarker: (com.sysadmindoc.ruledeck.ui.charts.RecoveryMarker) -> Unit = {},
    onFelt: (Int) -> Unit = {},
    /** Open the note editor for the morning the card is asking about. */
    onNote: () -> Unit = {},
    /** Open the weight dialog for today. */
    onWeight: () -> Unit = {},
    onOpenRegister: () -> Unit = {},
    /** 機能訓練: tick a day of the cut-out, or open the full calendar. */
    onTapRehabDay: (Long) -> Unit = {},
    /** Open one of the three workout windows — 運動, 重量挙げ, 機能訓練. */
    onOpenWorkouts: (HuaweiWorkoutStore.Kind) -> Unit = {},
    /**
     * Where the report is scrolled to. Owned by the caller, because this screen leaves composition
     * whenever a page opens over it — a state remembered in here came back at the top every time
     * (白い熊, 2026-10-18).
     */
    listState: androidx.compose.foundation.lazy.LazyListState =
        androidx.compose.foundation.lazy.rememberLazyListState(),
) {
    val lang = LocalBandLanguage.current
    val style = LocalChartStyle.current

    val viewport = remember(state.bounds, style.defaultSpanMs) {
        ChartViewport(
            initialEndMs = state.bounds.last.takeIf { it > 0 } ?: System.currentTimeMillis(),
            initialSpanMs = style.defaultSpanMs,
        )
    }
    val crosshair = rememberCrosshairState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        state = listState,
        contentPadding = contentPadding,
        verticalArrangement = Arrangement.spacedBy(style.cardGap),
    ) {
        item("sync") { SyncHeader(state, progress, onSync) }

        // THE THREE WINDOWS FIRST — above 今朝の体感, and with no heading of its own (白い熊,
        // 2026-09-26: "should be above the This morning tab — and remove its title, just keep the
        // three pills").
        //
        // This is the one thing on the report that is not a reading at all: three doors, pressed on
        // the way somewhere else. A heading over three already-labelled pills said nothing the pills
        // did not, and cost a line of the first screenful — so the row is now exactly as tall as it
        // needs to be, which is most of the argument for it being first.
        item("windows") {
            SectionCard(accent = ChartPalette.HEART_RATE) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (kind in HuaweiWorkoutStore.Kind.entries) {
                        ActionPill(
                            label = HuaweiText.titleFor(kind)[lang],
                            icon = Icons.AutoMirrored.Filled.DirectionsWalk,
                            onClick = { onOpenWorkouts(kind) },
                        )
                    }
                }
            }
        }

        // Then the morning rating, before anything the band MEASURED. 白い熊's instruction
        // (2026-08-23), and it is the right one: everything below exists whether or not they look
        // at it, while this exists only if they answer — and only until the day is over.
        if (state.feltEnabled) {
            item("morning") {
                HuaweiMorningCard(
                    felt = state.felt,
                    nightLabel = state.feltMorning?.toString(),
                    onFelt = onFelt,
                    note = state.feltNote,
                    onNote = onNote,
                    weight = state.weightToday,
                    onWeight = onWeight,
                    // Both counts from the SAME list, so the share can never exceed the whole.
                    nights = state.nights.size,
                    rated = state.register?.rows?.count { it.felt != null } ?: 0,
                    humeNights = state.humeNights,
                    onOpenRegister = onOpenRegister,
                )
            }
        }

        // 「平常との差」 — the first MEASURED thing on the page.
        //
        // 白い熊, 2026-09-12: "these need to be top … I need to orient myself on these indicators and
        // not have to dig for them." It sat fifth before, under 回復, which is where a reader finds
        // something only if they already know to look.
        //
        // Under the morning card rather than above it, and that order is not arbitrary: the rating
        // is the one thing on this screen that does not exist unless it is answered, and an
        // unanswered morning cannot be recovered later. Input first, then what the night measured.
        state.recovery?.let { rec ->
            item("deviation") {
                DeviationStrip(
                    rec,
                    hrCurve = state.lastNightHrCurve,
                    descent = state.descent,
                    bestDescent = state.bestDescent,
                    onOpenMarker = onOpenMarker,
                )
            }
        }

        state.recovery?.let { rec ->
            item("recovery") {
                RecoveryCard(
                    recovery = rec,
                    load = state.load,
                    sri = state.sri,
                    sleepScore = state.sleepScore,
                    peak30Cadence = null,
                    peakCadenceDay = null,
                    awakeMinutes = state.nights.lastOrNull()?.awake,
                    regime = null,
                    feltToday = state.felt,
                    feltNight = state.feltMorning,
                    recordedNight = null,
                    // The rating lives in ONE place on this screen — the pill at the top. Offering
                    // it again here would be two controls writing the same value, and a reader
                    // would reasonably wonder whether they meant different things.
                    feltEnabled = false,
                    onFelt = {},
                    registerNights = state.register?.rows?.size ?: 0,
                    registerRated = state.register?.rows?.count { it.felt != null } ?: 0,
                    onOpenRegister = onOpenRegister,
                    onClick = onOpenRegister,
                    nightScore = state.register?.rows?.firstOrNull { it.night != null }?.let { row ->
                        row.dateKey to com.sysadmindoc.ruledeck.ui.charts.NightScore.score(row.night!!, state.nightScoreWeights)
                    },
                )
            }
        }

        state.index?.let { idx ->
            item("index") {
                HealthIndexCard(
                    idx,
                    temperature = state.recovery?.markers?.firstOrNull { it.marker == com.sysadmindoc.ruledeck.ui.charts.RecoveryMarker.TEMPERATURE },
                ) { onOpenMetric("index") }
            }
        }

        state.message?.let { msg -> item("message") { SectionCard { BodyText(msg[lang]) } } }

        // Then the two act-on-them cards, in 白い熊's order: steps, then sleep, then the rest.
        // Steps and sleep first because they are the two you can do something about; the readings
        // that merely happen to you follow. Sleep sits between steps and the heart rate rather than
        // at the end, which is also what keeps the blue and the aqua off each other.
        state.metrics.firstOrNull { it.spec.key == HuaweiKeys.STEPS }?.let { chart ->
            item(chart.spec.key) {
                MetricPreviewCard(chart, viewport, crosshair) { onOpenMetric(chart.spec.key) }
            }
        }
        item("sleep") {
            HuaweiSleepCard(state.sleep, viewport, crosshair) { onOpenMetric(SLEEP_KEY) }
        }
        // Heart rate, then the cuff reading under it (白い熊, 2026-10-23: blood pressure belongs
        // with the heart), then blood oxygen and the rest. The Watch D3's cards with no data yet
        // are simply not drawn.
        items(
            state.metrics.filter { it.spec.key == HuaweiKeys.HEART_RATE },
            key = { it.spec.key },
        ) { chart ->
            MetricPreviewCard(chart, viewport, crosshair) { onOpenMetric(chart.spec.key) }
        }
        state.bloodPressure?.takeIf { !it.isEmpty }?.let { bp ->
            item(BP_KEY) { HuaweiBloodPressureCard(bp, state.bpReadings) { onOpenMetric(BP_KEY) } }
        }
        items(
            state.metrics.filter {
                it.spec.key != HuaweiKeys.STEPS && it.spec.key != HuaweiKeys.HEART_RATE &&
                    (it.spec.key !in HuaweiMetricSpecs.DRAWN_ONLY_WITH_DATA || !it.isEmpty ||
                        (it.spec.key == HuaweiKeys.PWV && state.pwvReadings.isNotEmpty()))
            },
            key = { it.spec.key },
        ) { chart ->
            // Resting heart rate and arterial stiffness are one bar per reading, like blood
            // pressure (白い熊, 2026-10-23): on a time axis one was a flat line, the other empty.
            when {
                chart.spec.key == HuaweiKeys.RESTING_HR && state.restingHrDays.isNotEmpty() ->
                    HuaweiValueCard(chart.spec, state.restingHrDays, ValueBarsScale.RESTING_HR) {
                        onOpenMetric(chart.spec.key)
                    }
                chart.spec.key == HuaweiKeys.PWV && state.pwvReadings.isNotEmpty() ->
                    HuaweiValueCard(chart.spec, state.pwvReadings, ValueBarsScale.PWV) {
                        onOpenMetric(chart.spec.key)
                    }
                else -> MetricPreviewCard(chart, viewport, crosshair) { onOpenMetric(chart.spec.key) }
            }
        }
        if (state.ecg.isNotEmpty()) item(ECG_KEY) { HuaweiEcgCard(state.ecg) { onOpenMetric(ECG_KEY) } }
        if (state.arrhythmia.isNotEmpty()) {
            item(PWA_KEY) { HuaweiArrhythmiaCard(state.arrhythmia) { onOpenMetric(PWA_KEY) } }
        }

        // The day table, back across the whole history — the Huawei era and the Hume one before it.
        // Below the charts because it answers a different question: a chart is for seeing a shape, a
        // day row is for reading a number off a date.
        if (state.days.isNotEmpty()) item("days") { DailySummaryCard(state.days) }

        if (state.coverage.isNotEmpty()) item("coverage") { CoverageCard(state.coverage) }
        item("diagnostics") { DiagnosticsCard(state) }
    }
}

/**
 * The same shape as the Hume band's header (白い熊, 2026-08-22): the sync button top right with the
 * battery under it, and the status text filling the column to its left. Two reports that answer the
 * same question should not need to be read two different ways.
 */
@Composable
private fun SyncHeader(
    state: HuaweiDashboardState,
    progress: HuaweiSyncProgress,
    onSync: () -> Unit,
) {
    val lang = LocalBandLanguage.current
    val axisInk = LocalChartStyle.current.axisText
    val s = state.status
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        HuaweiText.lastSync[lang],
                        style = MaterialTheme.typography.labelMedium,
                        color = axisInk,
                    )
                    Text(
                        s?.lastSuccessAtMillis?.let(::stamp) ?: HuaweiText.neverSynced[lang],
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    // A FLOOR, never a capacity — the Hume band's headroom line sits in this exact
                    // position and IS a measured depth, so the wording has to carry the difference.
                    Text(
                        s?.observedDepthHours?.let {
                            HuaweiText.observedDepth[lang].format("%.1f".format(it))
                        } ?: HuaweiText.observedDepthUnmeasured[lang],
                        style = MaterialTheme.typography.bodySmall,
                        color = axisInk,
                    )
                    s?.heldSpanSeconds?.let { span ->
                        Text(
                            HuaweiText.historyHeld[lang].format(
                                "%.1f".format(span / 86_400.0),
                                DAY.format(Instant.ofEpochSecond(s.oldestSampleSeconds!!).atOwn(com.sysadmindoc.ruledeck.core.time.OwnZone.id())),
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = axisInk,
                        )
                    }
                    s?.firmware?.let {
                        Text(
                            "${HuaweiText.firmware[lang]} $it",
                            style = MaterialTheme.typography.bodySmall,
                            color = axisInk,
                        )
                    }
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SyncButton(progress.running, state.bound, onSync)
                    HuaweiBattery(s)
                }
            }

            if (progress.running || progress.phase == "done") SyncProgressRow(progress)

            if ((s?.lastMissingCount ?: 0) > 0) {
                Text(
                    HuaweiText.missingRecords[lang].format(s!!.lastMissingCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = ChartPalette.BAND_CRITICAL,
                )
            }
        }
    }
}

/**
 * The band's charge, under the sync button.
 *
 * Read only while a sync is connected, so it is never fresher than the last one — which is why its
 * age is printed rather than assumed. "54 %" that turns out to be from yesterday is worse than no
 * number, because it reads as current.
 */
@Composable
private fun HuaweiBattery(status: HuaweiStatus?) {
    val lang = LocalBandLanguage.current
    val axisInk = LocalChartStyle.current.axisText
    val pct = status?.batteryPct ?: return
    val tint = when {
        pct <= 15 -> ChartPalette.BAND_CRITICAL
        pct <= 30 -> ChartPalette.BAND_WARN
        else -> ChartPalette.BAND_GOOD
    }
    val ageHours = status.batteryAgeHours(System.currentTimeMillis())
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                HuaweiText.battery[lang],
                style = MaterialTheme.typography.labelSmall,
                color = axisInk,
            )
            Spacer(Modifier.width(6.dp))
            Text(
                "$pct%",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = tint,
            )
        }
        Box(
            Modifier
                .width(72.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(axisInk.copy(alpha = 0.25f)),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(pct / 100f)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(tint),
            )
        }
        if (ageHours != null) {
            Text(
                HuaweiText.ago[lang].format("%.1f".format(ageHours)),
                style = MaterialTheme.typography.labelSmall,
                color = axisInk,
            )
        }
    }
}

@Composable
private fun SyncButton(running: Boolean, bound: Boolean, onSync: () -> Unit) {
    // The main action of the dashboard: the app's main pill — a thick frame, never filled, and the
    // same pill dimmed while a sync runs.
    com.sysadmindoc.ruledeck.ui.components.Button(onClick = onSync, enabled = !running) {
        if (running) {
            CircularProgressIndicator(
                Modifier.size(18.dp),
                strokeWidth = 2.dp,
                color = role(UiRole.BUTTON_MAIN_LABEL),
            )
        } else {
            Text(
                if (bound) HuaweiText.syncNow[LocalBandLanguage.current]
                else HuaweiText.pairFirst[LocalBandLanguage.current],
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

@Composable
private fun SyncProgressRow(progress: HuaweiSyncProgress) {
    val lang = LocalBandLanguage.current
    val axisInk = LocalChartStyle.current.axisText
    // A seconds counter, because a phase that sits still for eight seconds looks stuck even when it
    // is working perfectly — and this band's handshake genuinely takes that long.
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(progress.running) {
        while (progress.running) {
            now = System.currentTimeMillis()
            delay(250)
        }
    }
    val seconds = if (progress.startedAtMillis > 0) (now - progress.startedAtMillis) / 1000 else 0
    // Two lines, as in the sync dialog (白い熊, 2026-11-08): the step it is on, and the whole run.
    // The counts belong to the record reading only — shown after it, "(2/2) · 4/5" sat beside the
    // ECG step and read as a bar stuck at 4 of 5.
    val reading = progress.phase == "reading" && progress.recordCount > 0
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            buildString {
                append(phaseLabel(progress.phase)[lang])
                if (reading && progress.windowCount > 1) {
                    append(" (${progress.windowIndex}/${progress.windowCount})")
                }
                if (reading) append(" · ${progress.recordIndex}/${progress.recordCount}")
                if (progress.running) append(" · ${seconds}s")
                if (progress.inserted > 0) append(" · ${progress.inserted}")
            },
            style = MaterialTheme.typography.bodySmall,
            color = axisInk,
        )
        if (progress.running) {
            val bar = Modifier.fillMaxWidth().height(3.dp).clip(CircleShape)
            // This step: measured while records are read (their count is known), running otherwise.
            if (reading) {
                LinearProgressIndicator(progress = { (progress.percent / 100f).coerceIn(0f, 1f) }, modifier = bar)
            } else {
                LinearProgressIndicator(modifier = bar)
            }
            SyncSteps.overall(SyncSteps.SYNC, progress.phase, progress.percent)?.let { (whole, step) ->
                Text(
                    SyncSteps.STEP_OF[lang].format(step, SyncSteps.SYNC.size),
                    style = MaterialTheme.typography.bodySmall,
                    color = axisInk,
                )
                LinearProgressIndicator(
                    progress = { whole },
                    modifier = bar,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                )
            }
        }
    }
}

@Composable
private fun CoverageCard(rows: List<HuaweiCoverage>) {
    val lang = LocalBandLanguage.current
    SectionCard(accent = ChartPalette.SPO2) {
        SectionTitle(HuaweiText.coverageTitle[lang], ChartPalette.SPO2)
        BodyText(HuaweiText.coverageWhy[lang])
        rows.forEach { c ->
            val spec = HuaweiMetricSpecs.byKey(c.key)
            SubHeading(spec?.label?.get(lang) ?: c.key)
            if (c.samples == 0) {
                NoteText(HuaweiText.covNothing[lang])
            } else if (c.observedCadenceSec == null) {
                NoteText("${c.samples} ${HuaweiText.covSamples[lang]} · ${HuaweiText.covNeedMore[lang]}")
            } else {
                NoteText(
                    buildString {
                        append("${c.samples} ${HuaweiText.covSamples[lang]}")
                        append("   ${HuaweiText.covCadence[lang]} ${secs(c.observedCadenceSec!!, lang)}")
                        c.p90GapSec?.let { append("   ${HuaweiText.covP90[lang]} ${secs(it, lang)}") }
                        c.longestGapSec?.let { append("   ${HuaweiText.covLongest[lang]} ${secs(it, lang)}") }
                        c.density?.let {
                            append("   ${HuaweiText.covDensity[lang]} ${(it * 100).toInt()}%")
                        }
                    },
                )
            }
        }
        NoteText(HuaweiText.covDensityNote[lang])
    }
}

@Composable
private fun DiagnosticsCard(state: HuaweiDashboardState) {
    val lang = LocalBandLanguage.current
    var open by remember { mutableStateOf(false) }
    SectionCard(accent = ChartPalette.AXIS_TEXT, onClick = { open = !open }) {
        SectionTitle(HuaweiText.diagnosticsTitle[lang], ChartPalette.AXIS_TEXT)
        if (!open) {
            NoteText(HuaweiText.diagnosticsWhy[lang])
        } else {
            BodyText(HuaweiText.diagnosticsWhy[lang])
            NoteText(HuaweiText.rawUnitsWarning[lang], warn = true)
            state.diagnostics.forEach { chart ->
                SubHeading(chart.spec.label[lang])
                NoteText(listOf(chart.headline, chart.spec.unit).filter { it.isNotBlank() }.joinToString(" "))
            }
            SubHeading(HuaweiText.unknownFields[lang])
            if (state.unknownFields.isEmpty()) {
                NoteText(HuaweiText.noUnknownFields[lang])
            } else {
                // A TABLE, not N charts. The question these answer is "bit 0x10 started appearing
                // on the 3rd", which is a row.
                state.unknownFields.forEach { f ->
                    NoteText(
                        HuaweiText.unknownFieldRow[lang]
                            .format(f.storageKey.removePrefix("unknown_"), f.samples),
                    )
                }
            }
            NoteText(HuaweiText.notImplemented[lang])
        }
    }
}

/** A [com.sysadmindoc.ruledeck.core.huawei.HuaweiSyncState] phase as words; also the board's sync dialog. */
internal fun phaseLabel(phase: String) = when (phase) {
    "connecting" -> HuaweiText.phaseConnecting
    "handshake" -> HuaweiText.phaseHandshake
    "device" -> HuaweiText.phaseDevice
    "counting" -> HuaweiText.phaseCounting
    "reading" -> HuaweiText.phaseReading
    "writing" -> HuaweiText.phaseWriting
    "serving" -> HuaweiText.phaseServing
    "done" -> HuaweiText.phaseDone
    "satellite" -> HuaweiText.phaseSatellite
    "sleep" -> HuaweiText.phaseSleep
    "dictionary" -> HuaweiText.phaseDictionary
    "ecg" -> HuaweiText.phaseEcg
    "pairing" -> HuaweiText.phasePairing
    "configuring" -> HuaweiText.phaseConfiguring
    "listing" -> HuaweiText.phaseListing
    "workouts" -> HuaweiText.phaseWorkouts
    else -> HuaweiText.phaseStarting
}

private fun secs(v: Int, lang: BandLanguage): String = when {
    v < 90 -> HuaweiText.compactSeconds[lang].format(v)
    v < 5_400 -> HuaweiText.compactMinutes[lang].format(v / 60)
    else -> HuaweiText.compactHoursDecimal[lang].format(v / 3_600.0)
}

// Getters, not values: the zone is the phone's zone now, not the one the process started in.
private val STAMP: DateTimeFormatter
    get() = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private val DAY: DateTimeFormatter
    get() = DateTimeFormatter.ofPattern("yyyy-MM-dd")

private fun stamp(millis: Long): String = STAMP.format(Instant.ofEpochMilli(millis).atOwn(com.sysadmindoc.ruledeck.core.time.OwnZone.id()))

