package com.sysadmindoc.ruledeck.ui.screens

import com.sysadmindoc.ruledeck.ui.theme.ThemedSwitch
import com.sysadmindoc.ruledeck.ui.components.IconRole
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import com.sysadmindoc.ruledeck.ui.components.RoleIcon
import com.sysadmindoc.ruledeck.ui.components.dialogFrame
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.sysadmindoc.ruledeck.ui.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.opentasker.core.engine.AutomationService
import com.sysadmindoc.ruledeck.core.engine.EngineHeartbeat
import com.sysadmindoc.ruledeck.core.engine.RuntimeInventory
import com.sysadmindoc.ruledeck.core.engine.WidgetRefreshLog
import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import com.sysadmindoc.ruledeck.core.model.Profile
import com.sysadmindoc.ruledeck.core.model.Project
import com.sysadmindoc.ruledeck.core.model.RunLogEntry
import com.sysadmindoc.ruledeck.core.model.Task
import com.sysadmindoc.ruledeck.core.storage.AutoStartSettings
import com.sysadmindoc.ruledeck.core.storage.BootStartSettings
import com.sysadmindoc.ruledeck.core.storage.ShutdownSettings
import com.sysadmindoc.ruledeck.scenes.SceneOverlayManager
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.sysadmindoc.ruledeck.core.engine.RunLogOutcome
import com.sysadmindoc.ruledeck.core.engine.outcome
import com.sysadmindoc.ruledeck.i18n.tr

private val GREEN = Color(0xFF00E676)
private val RED = Color(0xFFFF5252)
private val AMBER = Color(0xFFFFC107)
// A status colour like the three above: the dot of something idle or static. Text beside a dot is
// not status and takes the list's second-line role instead.
private val GREY = Color(0xFF9E9E9E)

/** One row of the Monitor's aggregated task-activity view: a task's run count + last run + failures. */
private data class TaskActivity(val name: String, val count: Int, val lastAt: Long, val fails: Int)
// A getter, not a value: a formatter keeps the time zone it was made in for the life of the process.
private val CLOCK_FMT get() = SimpleDateFormat("HH:mm:ss", Locale.US)

/**
 * Engine monitor — an honest "is everything that should be running, actually running?" view, plus the
 * auto-run-on-start list. Vitals / on-screen overlays / enabled profiles (colored by real activity) /
 * history, then a "Run on start" section to pick tasks (e.g. the master 起動) that run on every fresh
 * engine start. Refreshes once a second.
 */
@Composable
fun MonitorScreen(
    profiles: List<Profile>,
    tasks: List<Task>,
    projects: List<Project>,
    lastFired: Map<String, Long>,
    runLogs: List<RunLogEntry>,
    contentPadding: PaddingValues,
) {
    val context = LocalContext.current
    val themePrefs by ThemeStore.state.collectAsState()
    LaunchedEffect(Unit) {
        AutoStartSettings.load(context)
        ShutdownSettings.load(context)
        BootStartSettings.load(context)
    }
    val autoNames by AutoStartSettings.names.collectAsState()
    val exitNames by ShutdownSettings.names.collectAsState()
    val bootStart by BootStartSettings.enabled.collectAsState()
    // Which list the task picker is filling — "start" (run on start) or "exit" (run on exit); null = closed.
    var pickerFor by remember { mutableStateOf<String?>(null) }

    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1_000)
        }
    }

    val running = AutomationService.isRunning
    val lastTick = EngineHeartbeat.lastTickAt
    val startedAt = EngineHeartbeat.engineStartedAt
    val sinceTick = if (lastTick > 0L) now - lastTick else -1L
    val stale = running && lastTick > 0L && sinceTick > EngineHeartbeat.STALE_THRESHOLD_MS
    val healthy = running && !stale
    val statusColor = if (healthy) GREEN else RED
    val events = EngineHeartbeat.events()
    val enabled = profiles.filter { it.enabled }
    val overlays = SceneOverlayManager.shownSceneNames()
    // Resolved by NAME, in the list's own order. A name that no longer matches simply drops
    // out of the display, exactly as a missing task does at run time.
    val autoTasks = autoNames.mapNotNull { n -> tasks.firstOrNull { it.name.equals(n, ignoreCase = true) } }
    val exitTasks = exitNames.mapNotNull { n -> tasks.firstOrNull { it.name.equals(n, ignoreCase = true) } }
    // Re-taken every second with `now`: the same list the shutdown report uses, so a stray overlay or a
    // task that never finished can be found (and stopped) WITHOUT exiting the app.
    val live = remember(now) { RuntimeInventory.snapshot(context) }
    // Per-section fold state (default open). The engine vitals card stays always visible.
    val sectionOpen = remember { mutableStateMapOf<String, Boolean>() }
    fun toggle(key: String) { sectionOpen[key] = !(sectionOpen[key] ?: true) }
    val openOverlays = sectionOpen["overlays"] ?: true
    val openProfiles = sectionOpen["profiles"] ?: true
    val openHistory = sectionOpen["history"] ?: true
    val openGlobals = sectionOpen["globals"] ?: false   // verbose — default collapsed
    val openRuns = sectionOpen["runs"] ?: true
    val openWidgets = sectionOpen["widgets"] ?: true
    val openLive = sectionOpen["live"] ?: true
    val openRunExit = sectionOpen["runexit"] ?: false  // like "runstart": only the note folds
    val openRunStart = sectionOpen["runstart"] ?: false   // only the explanatory note folds; default collapsed

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 12.dp, end = 12.dp,
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Dot(statusColor, 14.dp)
                        Text(
                            when {
                                !running -> tr("Engine STOPPED")
                                stale -> tr("Engine STALLED")
                                else -> tr("Engine RUNNING")
                            },
                            fontWeight = FontWeight.Bold, fontSize = 18.sp, color = statusColor,
                        )
                    }
                    if (stale) {
                        Text(tr("No tick for %1\$s — auto-recovering within ~2.5 min.", rel(sinceTick)), color = RED, fontSize = 13.sp)
                    }
                    Vital(tr("Last tick"), if (lastTick <= 0L) "—" else tr("%1\$s ago", rel(sinceTick)), statusColor)
                    Vital(tr("Uptime"), if (startedAt <= 0L) "—" else rel(now - startedAt), null)
                    Vital(tr("Overlays on screen"), overlays.size.toString(), if (overlays.isEmpty()) AMBER else GREEN)
                    Vital(tr("Enabled profiles"), enabled.size.toString(), null)
                }
            }
        }

        // --- live now: the one honest list of what this app currently has up, each row stoppable. Same
        //     data the shutdown report shows, deliberately — but available without exiting, which is
        //     when you actually want to look at something that shouldn't be running. ---
        item { FoldHeader(tr("Live now (%1\$s)", live.size), openLive) { toggle("live") } }
        if (openLive) {
            item {
                Hint(
                    tr("In-flight tasks, scenes, bubbles and panels — everything the app is holding open right now, with the engine itself at the top. Tap ✕ to stop one. After a teardown this should be empty except the engine; anything else left here is a leak."),
                )
            }
            if (live.isEmpty()) {
                item { Hint(tr("Nothing is running — not even the engine.")) }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(themePrefs.monitorRowPadDp.dp)) {
                    live.forEach { entry ->
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Dot(if (entry.expected) GREEN else AMBER, 10.dp)
                            Text(
                                entry.label,
                                color = MaterialTheme.colorScheme.onBackground,
                                fontSize = 15.sp,
                                maxLines = 1,
                                modifier = Modifier.weight(1f),
                            )
                            Text("${tr(entry.kind.title)} · ${entry.detail}", color = role(UiRole.LIST_NOTE), fontSize = 13.sp)
                            IconButton(onClick = { entry.stop(context) }) {
                                Icon(Icons.Filled.Close, contentDescription = tr("Stop %1\$s", entry.label), tint = RED)
                            }
                        }
                    }
                }
            }
        }

        // --- run-on-start: bordered box (plain black fill) at the TOP; the underlined heading folds ONLY
        // the explanatory note — the auto-run list + "Add task…" stay visible. ---
        item { Spacer(Modifier.size(4.dp)) }
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().clickable { toggle("runstart") },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (openRunStart) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(
                        tr("Run on start"),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (openRunStart) {
                    Text(
                        tr("These run automatically on every fresh engine start (after an app update, reboot, or auto-recovery), so your overlays/state come back without running 起動 by hand — add your master 起動完了 ⇨ 起動."),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
                if (autoTasks.isEmpty()) {
                    Text(tr("Nothing set to auto-run."), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                }
                autoTasks.forEach { t ->
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Dot(AMBER, 8.dp)
                        Text(t.name, color = MaterialTheme.colorScheme.onBackground, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { AutoStartSettings.remove(context, t.name) }) {
                            Icon(Icons.Filled.Close, contentDescription = tr("Remove"), tint = RED)
                        }
                    }
                }
                TextButton(onClick = { pickerFor = "start" }) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.size(4.dp))
                    Text(tr("Add task…"))
                }
            }
        }

        // --- run-on-exit: the mirror of run-on-start, so the app never has to know a project name.
        //     "Exit app fully" runs these first, then reports whatever is still up. ---
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    Modifier.fillMaxWidth().clickable { toggle("runexit") },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        if (openRunExit) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(
                        tr("Run on exit"),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (openRunExit) {
                    Text(
                        tr("These run — in order, up to 30s each — when you pick “Exit app fully” from the top-bar ⋮ menu, before anything is forced down. Add your master teardown (e.g. 起動完了 ⇨ 終了). Whatever is still running afterwards is listed for you, and written to the run log."),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
                if (exitTasks.isEmpty()) {
                    Text(
                        tr("Nothing set to run on exit — the shutdown will just force everything down."),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
                exitTasks.forEach { t ->
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Dot(AMBER, 8.dp)
                        Text(t.name, color = MaterialTheme.colorScheme.onBackground, fontSize = 15.sp, modifier = Modifier.weight(1f))
                        IconButton(onClick = { ShutdownSettings.remove(context, t.name) }) {
                            Icon(Icons.Filled.Close, contentDescription = tr("Remove"), tint = RED)
                        }
                    }
                }
                TextButton(onClick = { pickerFor = "exit" }) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.size(4.dp))
                    Text(tr("Add task…"))
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
                // Boot behaviour lives here because it is the other half of the same question: does the
                // app come back by itself? On = a reboot also lifts an "Exit app fully".
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(tr("Start engine on boot"), color = MaterialTheme.colorScheme.onBackground, fontSize = 15.sp)
                        Text(
                            if (bootStart) {
                                tr("On — a reboot starts the engine, and lifts a shutdown.")
                            } else {
                                tr("Off — after a reboot nothing runs until you open the app.")
                            },
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp,
                        )
                    }
                    ThemedSwitch(checked = bootStart, onCheckedChange = { BootStartSettings.set(context, it) })
                }
            }
        }

        // --- task activity: collapse the raw run log to ONE row per task (run count + most-recent run +
        //     failures), so the per-minute tickers (dt.tick, denchi.update) don't flood the list. This is
        //     the analytics view — "what's firing and is it healthy" — not a scrolling per-run feed.
        val runWindow = runLogs.sortedByDescending { it.timestamp }.take(500)
        val taskAgg = runWindow
            .groupBy { it.taskName.ifBlank { "task #${it.taskId}" } }
            .map { (_, runs) ->
                // Count real failures only. A Skipped run (collision / admission gate) and a Cancelled
                // one both store success = false, so the raw flag reddened a task row for runs that
                // never started — exactly what a mid-drag slider skip produces.
                TaskActivity(runs.first().taskName.ifBlank { tr("task #%1\$s", runs.first().taskId) }, runs.size, runs.maxOf { it.timestamp }, runs.count { it.outcome() == RunLogOutcome.Failed })
            }
            .sortedByDescending { it.lastAt }
        item { FoldHeader(if (taskAgg.size == 1) tr("Task activity (1 task)") else tr("Task activity (%1\$s tasks)", taskAgg.size), openRuns) { toggle("runs") } }
        if (openRuns) {
            item { Hint(tr("Each task collapsed across the last %1\$s runs: how many times it fired and when it last ran. Green = all OK; red = at least one run failed.", runWindow.size)) }
            if (taskAgg.isEmpty()) {
                item { Hint(tr("No task runs recorded yet.")) }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(themePrefs.monitorRowPadDp.dp)) {
                    taskAgg.forEach { a ->
                        StatusRow(
                            color = if (a.fails > 0) RED else GREEN,
                            name = a.name,
                            detail = if (a.fails > 0) tr("%1\$s× · last %2\$s ago · %3\$s failed", a.count, rel(now - a.lastAt), a.fails) else tr("%1\$s× · last %2\$s ago", a.count, rel(now - a.lastAt)),
                            detailColor = if (a.fails > 0) RED else role(UiRole.LIST_NOTE),
                            vpad = 0.dp,
                        )
                    }
                }
            }
        }

        // --- widget pulls: which placed widgets the last widget.refresh re-rendered (pull vs static) ---
        val widgetEntries = WidgetRefreshLog.entries
        val widgetAt = WidgetRefreshLog.lastAt
        item { FoldHeader(tr("Widget pulls — last tick (%1\$s)", widgetEntries.size), openWidgets) { toggle("widgets") } }
        if (openWidgets) {
            item { Hint(tr("The per-minute tick runs Refresh Widgets, re-rendering every placed widget. A “pull” widget (template-bound, green) re-reads globals each tick; a “static” one (grey) keeps a fixed layout and never updates — that's why a clock/battery would stay frozen.")) }
            if (widgetAt == 0L) {
                item { Hint(tr("No Refresh Widgets has run this session yet. If the clock/battery stay stale, the per-minute tick isn't calling it — check the clock task fired under Recent task runs above.")) }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(themePrefs.monitorRowPadDp.dp)) {
                        StatusRow(
                            color = if (running) GREEN else GREY,
                            name = tr("Last pull"),
                            detail = tr("%1\$s ago · %2\$s pull / %3\$s static", rel(now - widgetAt), widgetEntries.count { it.isPull }, widgetEntries.count { !it.isPull }),
                            vpad = 0.dp,
                        )
                        widgetEntries.forEach { e ->
                            StatusRow(
                                color = if (e.isPull) GREEN else GREY,
                                name = e.label,
                                detail = if (e.isPull) tr("pull") else tr("static — won't update"),
                                vpad = 0.dp,
                            )
                        }
                    }
                }
            }
        }

        item { FoldHeader(tr("On-screen overlays (%1\$s)", overlays.size), openOverlays) { toggle("overlays") } }
        if (openOverlays) {
            if (overlays.isEmpty()) {
                item { Hint(tr("Nothing is drawn on screen. After an app restart the overlays are gone until re-shown — run 起動完了 ⇨ 起動 (or set it to auto-run below).")) }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(themePrefs.monitorRowPadDp.dp)) {
                    overlays.forEach { name -> StatusRow(GREEN, name, tr("shown"), vpad = 0.dp) }
                }
            }
        }

        item { FoldHeader(tr("Enabled profiles (%1\$s)", enabled.size), openProfiles) { toggle("profiles") } }
        if (openProfiles) {
            item { Hint(tr("Armed triggers. “ran” means the trigger fired (e.g. data updated) — it does NOT mean its overlay is on screen; that's the “On-screen overlays” section above.")) }
            if (enabled.isEmpty()) {
                item { Hint(tr("No enabled profiles — nothing is being watched.")) }
            }
            // Grey, not green: a trigger firing is not the same as its overlay being drawn (the green
            // "fired" misread as "working" when the 電池線 line was actually gone). Red only if the
            // engine itself is down.
            item {
                Column(verticalArrangement = Arrangement.spacedBy(themePrefs.monitorRowPadDp.dp)) {
                    enabled.forEach { p ->
                        val fired = lastFired[p.name]
                        val ago = if (fired != null) now - fired else -1L
                        StatusRow(
                            color = if (!running) RED else GREY,
                            name = p.name,
                            detail = if (fired == null) tr("idle · not run yet") else tr("ran %1\$s ago", rel(ago)),
                            vpad = 0.dp,
                        )
                    }
                }
            }
        }

        item { FoldHeader(tr("History"), openHistory) { toggle("history") } }
        if (openHistory) {
            if (events.isEmpty()) {
                item { Hint(tr("No restarts or recoveries recorded yet.")) }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(themePrefs.monitorRowPadDp.dp)) {
                    events.forEach { e ->
                        val (label, color) = when (e.kind) {
                            EngineHeartbeat.HeartbeatEvent.Kind.STARTED -> tr("Engine started") to GREEN
                            EngineHeartbeat.HeartbeatEvent.Kind.REARMED -> tr("Re-armed — engine had died for %1\$s", rel(e.staleMs)) to RED
                            EngineHeartbeat.HeartbeatEvent.Kind.RESURRECTED -> tr("Resurrected — process had been killed") to AMBER
                            EngineHeartbeat.HeartbeatEvent.Kind.MATCHER_RESTART -> tr("Recovered “%1\$s” (matcher restarted)", e.label) to AMBER
                        }
                        StatusRow(color, label, CLOCK_FMT.format(Date(e.atMs)), detailColor = MaterialTheme.colorScheme.onSurfaceVariant, vpad = 0.dp)
                    }
                }
            }
        }

        // --- device state: every super-global (%ALLCAPS), refreshed each second — so a stuck %CHARGING
        // or a stale %BATT (vs the real battery) is visible at a glance ---
        val globals = PersistentGlobalScope.snapshot(0L).toSortedMap()
        item { FoldHeader(tr("Device state — globals (%1\$s)", globals.size), openGlobals) { toggle("globals") } }
        if (openGlobals) {
            if (globals.isEmpty()) {
                item { Hint(tr("No globals set yet.")) }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(themePrefs.monitorRowPadDp.dp)) {
                    globals.entries.toList().forEach { (k, v) ->
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 0.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("%$k", color = MaterialTheme.colorScheme.primary, fontSize = 13.sp, maxLines = 1, modifier = Modifier.weight(0.5f))
                            Text(v.replace("\n", " ⏎ ").take(60), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, maxLines = 1, modifier = Modifier.weight(0.5f))
                        }
                    }
                }
            }
        }

    }

    val pickerTarget = pickerFor
    if (pickerTarget != null) {
        val forExit = pickerTarget == "exit"
        val alreadyPicked = if (forExit) exitNames else autoNames
        val pickable = tasks.filter { t -> alreadyPicked.none { it.equals(t.name, ignoreCase = true) } }
        val knownIds = projects.map { it.id }.toSet()
        // Group by project (display order); within each project keep the tasks' own order (their manual
        // `position` — so 71 before 37, etc.), NOT alphabetical. Unfiled bucket for the rest.
        val groups: List<Pair<String, List<Task>>> = buildList {
            projects.forEach { p ->
                val ts = pickable.filter { it.projectId == p.id }
                if (ts.isNotEmpty()) add(p.name to ts)
            }
            val unfiled = pickable.filter { it.projectId !in knownIds }
            if (unfiled.isNotEmpty()) add("Unfiled" to unfiled)
        }
        var expanded by remember { mutableStateOf(setOf<String>()) }
        val allOpen = groups.isNotEmpty() && expanded.size == groups.size
        // A plain Surface dialog (not AlertDialog) so we can draw the yellow border around it.
        Dialog(onDismissRequest = { pickerFor = null }) {
            Surface(
                modifier = Modifier.dialogFrame(RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                color = role(UiRole.DIALOG_GROUND),
            ) {
                Column(Modifier.fillMaxWidth().padding(18.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            if (forExit) tr("Run on exit — pick a task") else tr("Run on start — pick a task"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = role(UiRole.DIALOG_TITLE),
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { expanded = if (allOpen) emptySet() else groups.map { it.first }.toSet() }) {
                            Text(if (allOpen) tr("Collapse all") else tr("Expand all"))
                        }
                    }
                    LazyColumn(Modifier.heightIn(max = 400.dp)) {
                        groups.forEach { (name, ts) ->
                            val open = name in expanded
                            item(key = "g-$name") {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable { expanded = if (open) expanded - name else expanded + name }
                                        .padding(vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                    Spacer(Modifier.size(6.dp))
                                    // The Unfiled bucket (tasks of no known project) is our heading; a project's name is the user's.
                                    Text(if (ts.first().projectId !in knownIds) tr(name) else name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
                                    Text("${ts.size}", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
                                }
                            }
                            if (open) {
                                items(ts, key = { "t-${it.id}" }) { t ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                if (forExit) ShutdownSettings.add(context, t.name)
                                                else AutoStartSettings.add(context, t.name)
                                                pickerFor = null
                                            }
                                            .padding(start = 30.dp, top = 10.dp, bottom = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        RoleIcon(Icons.Filled.PlayArrow, IconRole.CONNECT, Modifier.size(18.dp))
                                        Spacer(Modifier.size(8.dp))
                                        Text(t.name, fontSize = 15.sp, color = role(UiRole.LIST_LABEL))
                                    }
                                }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(onClick = { pickerFor = null }) { Text(tr("Close")) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusRow(color: Color, name: String, detail: String, detailColor: Color = role(UiRole.LIST_NOTE), vpad: Dp = 6.dp) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = vpad),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Dot(color, 10.dp)
        Text(name, color = MaterialTheme.colorScheme.onBackground, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Text(detail, color = detailColor, fontSize = 13.sp)
    }
}

@Composable
private fun Dot(color: Color, size: androidx.compose.ui.unit.Dp) {
    Box(Modifier.size(size).clip(CircleShape).background(color))
}

@Composable
private fun Vital(label: String, value: String, valueColor: Color?) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp)
        Text(value, color = valueColor ?: MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun FoldHeader(text: String, open: Boolean, onToggle: () -> Unit) {
    Spacer(Modifier.size(4.dp))
    Row(
        Modifier.fillMaxWidth().clickable { onToggle() }.padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            if (open) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(Modifier.size(4.dp))
        Text(text, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
    }
}

@Composable
private fun Hint(text: String) {
    Text(text, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp))
}

private fun rel(ms: Long): String {
    val s = ms / 1000
    return when {
        s < 60 -> tr("%1\$ss", s)
        s < 3600 -> tr("%1\$sm %2\$ss", s / 60, s % 60)
        else -> tr("%1\$sh %2\$sm", s / 3600, (s % 3600) / 60)
    }
}
