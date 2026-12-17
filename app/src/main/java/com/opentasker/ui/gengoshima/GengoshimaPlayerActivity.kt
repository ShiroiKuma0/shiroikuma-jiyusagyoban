package com.opentasker.ui.gengoshima

import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.gengoshima.*
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import com.sysadmindoc.ruledeck.ui.components.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import com.sysadmindoc.ruledeck.ui.components.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.opentasker.core.gengoshima.GengoshimaPlaybackService
import com.opentasker.core.gengoshima.GengoshimaPlaybackService.Companion.EXTRA_EN
import com.opentasker.core.gengoshima.GengoshimaPlaybackService.Companion.EXTRA_GAP_UNTIL
import com.opentasker.core.gengoshima.GengoshimaPlaybackService.Companion.EXTRA_ISLAND_ID
import com.opentasker.core.gengoshima.GengoshimaPlaybackService.Companion.EXTRA_LANG
import com.opentasker.core.gengoshima.GengoshimaPlaybackService.Companion.EXTRA_PAUSE_AFTER_MS
import com.opentasker.core.gengoshima.GengoshimaPlaybackService.Companion.EXTRA_REPEAT
import com.opentasker.core.gengoshima.GengoshimaPlaybackService.Companion.EXTRA_REPEATS
import com.opentasker.core.gengoshima.GengoshimaPlaybackService.Companion.EXTRA_SENTENCE_ID
import com.opentasker.core.gengoshima.GengoshimaPlaybackService.Companion.EXTRA_TOKENS
import com.sysadmindoc.ruledeck.core.gengoshima.GengoshimaSettings
import com.sysadmindoc.ruledeck.core.gengoshima.Translator
import com.sysadmindoc.ruledeck.core.gengoshima.VocabPhrases
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import com.sysadmindoc.ruledeck.core.storage.GengoshimaIslandEntity
import com.sysadmindoc.ruledeck.core.storage.GengoshimaPlayEntity
import com.sysadmindoc.ruledeck.core.storage.GengoshimaSentenceEntity
import com.sysadmindoc.ruledeck.core.storage.GengoshimaSessionEntity
import com.sysadmindoc.ruledeck.ui.components.SelectionChip
import com.sysadmindoc.ruledeck.ui.components.ReorderableColumn
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import java.io.File
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.material3.CheckboxDefaults
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role

/**
 * 「言語島 聴く」 — choosing what to hear, then hearing it on one giant screen.
 *
 * Phone screen only (白い熊, 2026-09-30): no Android Auto; in the car the phone sits on its mount and
 * this window is what shows — huge play/pause, the line being spoken with furigana, its English
 * beneath, and a tap on any word looks it up in 白い熊の辞書. It shows over the lock screen and keeps
 * the screen on while playing. The steering wheel and a headset drive it through the media session.
 *
 * Three modes, Mikel Hyperpolyglot's routine:
 * * **聴く / Listen** — the island straight through.
 * * **シャドーイング / Shadow ×N** — each sentence N times, with room after each to say it back.
 * * **思い出す / Recall** — the English first, a pause to say it in Japanese, then the audio.
 *
 * Order is entry order (sentences flow on from each other), or whole islands shuffled — never single
 * sentences, which would break every monologue apart.
 *
 * What was played is logged here, in the main process: the player itself runs in its own process
 * and touches no database (see [GengoshimaPlaybackService]).
 */
class GengoshimaPlayerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Over the lock screen, and awake — this is the screen on the mount in the car.
        setShowWhenLocked(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        requestedMode = modeOf(intent)
        takeDirect(intent)
        setContent {
            val themePrefs by ThemeStore.state.collectAsState()
            RuleDeckTheme(prefs = themePrefs) {
                com.sysadmindoc.ruledeck.ui.gengoshima.SegmentCatchUp()
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    PlayerRoot(onClose = { closeToBoard() })
                }
            }
        }
    }

    /** Already open (singleTask): an island asked for from 語彙 still starts at once. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        modeOf(intent)?.let { requestedMode = it }
        takeDirect(intent)
    }

    private fun takeDirect(intent: Intent?) {
        val island = intent?.getLongExtra(EXTRA_ISLAND, 0L) ?: 0L
        if (island > 0) {
            direct.value = DirectPlay(island, modeOf(intent) ?: ListenMode.LISTEN)
            // Taken once: a re-created window must not start the island over.
            intent?.removeExtra(EXTRA_ISLAND)
        }
    }

    /** One island to play straight away, past the picker — 語彙's 聴く / シャドー / 思い出す. */
    internal data class DirectPlay(val islandId: Long, val mode: ListenMode)

    companion object {
        /** An island id: play it at once in [EXTRA_MODE], skipping the picker. */
        const val EXTRA_ISLAND = "gengoshima_island"

        internal val direct = kotlinx.coroutines.flow.MutableStateFlow<DirectPlay?>(null)

        /** The mode the picker opens on (the 言語島 board's Shadow / Recall tiles); null = Listen. */
        const val EXTRA_MODE = "gengoshima_mode"

        /** The picker's mode as last asked for by an intent, so a board tile can open it on Shadow. */
        internal var requestedMode: ListenMode? = null

        fun intent(context: Context, mode: ListenMode? = null, islandId: Long? = null): Intent =
            Intent(context, GengoshimaPlayerActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                .apply {
                    if (mode != null) putExtra(EXTRA_MODE, mode.name)
                    if (islandId != null) putExtra(EXTRA_ISLAND, islandId)
                }

        internal fun modeOf(intent: Intent?): ListenMode? =
            intent?.getStringExtra(EXTRA_MODE)?.let { n -> ListenMode.entries.firstOrNull { it.name.equals(n, true) } }
    }
}

/** [label] is the English key; every place that draws it wraps it in tr(). */
enum class ListenMode(val label: String) { LISTEN("Listen"), SHADOW("Shadow"), RECALL("Recall") }

/** The running session's log, kept across window re-creation (it lives as long as the process). */
private object ListenLog {
    var sessionId: Long? = null
    var startedAt: Long = 0
    var mode: ListenMode = ListenMode.LISTEN
    var islandIds: String = ""
    val plays = HashMap<Long, Int>()
    var listenedMs: Long = 0
    var lastItemStart: Long = 0
    /** The item being heard now: its sentence and its length. */
    var currentSentence: Long? = null
    var currentDurationMs: Long = 0
    /** 「文ごとに止める」: hold on each sentence once it has been said. Off at every new session. */
    var stopAfterSentence = false
    /** The picker's 「原文も」, kept so a resumed session rebuilds the same queue. */
    var englishAfter = false
    /** 「次回は続きから」: 閉じる keeps the place (see [ListenPlace]). On at every new session. */
    var keepPlace = true
    /** Sentences heard and islands already reviewed in earlier sessions of a resumed chain. */
    val carriedHeard = HashSet<Long>()
    val reviewed = HashSet<Long>()

    /**
     * Close the item that was playing: credit the time actually spent on it, and count it as HEARD
     * only if most of it was. Skipping with "next" must not count (白い熊's first sessions: seven
     * sentences "played" in three seconds, which also passed as a full review of the island).
     */
    /** Time the current item has actually been PLAYING — a pause mid-sentence is not listening. */
    var heardMs: Long = 0
    var playingSince: Long? = null

    fun playing(isPlaying: Boolean, now: Long) {
        if (isPlaying) {
            if (playingSince == null) playingSince = now
        } else {
            playingSince?.let { heardMs += now - it }
            playingSince = null
        }
    }

    fun closeItem(now: Long) {
        val sid = currentSentence ?: return
        val spent = heardMs + (playingSince?.let { now - it } ?: 0L)
        val length = currentDurationMs.takeIf { it > 0 } ?: 60_000L
        listenedMs += minOf(spent, length)
        if (spent >= length * 6 / 10) plays[sid] = (plays[sid] ?: 0) + 1
        currentSentence = null
    }

    fun openItem(sid: Long?, durationMs: Long, now: Long, isPlaying: Boolean) {
        currentSentence = sid
        currentDurationMs = durationMs
        lastItemStart = now
        heardMs = 0
        playingSince = if (isPlaying) now else null
    }

    fun reset() {
        sessionId = null
        plays.clear()
        listenedMs = 0
        lastItemStart = 0
        currentSentence = null
        currentDurationMs = 0
        heardMs = 0
        playingSince = null
        stopAfterSentence = false
        englishAfter = false
        keepPlace = true
        carriedHeard.clear()
        reviewed.clear()
    }
}

@Composable
private fun PlayerRoot(onClose: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var controller by remember { mutableStateOf<MediaController?>(null) }
    DisposableEffect(Unit) {
        val token = SessionToken(context, ComponentName(context, GengoshimaPlaybackService::class.java))
        val future = MediaController.Builder(context, token).buildAsync()
        future.addListener({ controller = runCatching { future.get() }.getOrNull() }, MoreExecutors.directExecutor())
        onDispose { MediaController.releaseFuture(future) }
    }
    val c = controller
    if (c == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("…") }
        return
    }
    // Reopened from the notification while something is queued: straight back to it.
    var playing by remember { mutableStateOf(c.mediaItemCount > 0) }
    // 語彙 asked for one island: whatever was playing is closed as 閉じる would, and it starts.
    val direct by GengoshimaPlayerActivity.direct.collectAsState()
    var starting by remember { mutableStateOf(direct != null) }
    direct?.let { ask ->
        LaunchedEffect(ask) {
            starting = true
            if (c.mediaItemCount > 0) {
                finishSession(context, c, false)
                c.stop()
                c.clearMediaItems()
            }
            val dao = RuleDeckApp_NoHilt.db.gengoshimaDao()
            val island = dao.island(ask.islandId)
            val sentences = island?.let { i ->
                dao.sentences(i.id).filter { it.state == GengoshimaSentenceEntity.STATE_READY && File(it.audioPath).exists() }.map { i to it }
            }.orEmpty()
            if (sentences.isEmpty()) {
                // Nothing voiced in it yet: the picker, which says so island by island.
                GengoshimaPlayerActivity.requestedMode = ask.mode
                playing = false
            } else {
                ListenPlace.clear(context)
                startSession(ask.mode, listOf(ask.islandId), false)
                c.setMediaItems(queue(sentences, ask.mode, GengoshimaSettings.last(context)))
                c.prepare()
                c.play()
                playing = true
            }
            GengoshimaPlayerActivity.direct.value = null
            starting = false
        }
    }
    if (starting) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("…") }
        return
    }
    // Nothing queued, but a place was kept: rebuild that queue and open on it, paused, instead of
    // the picker. A board tile asking for another mode gets the picker; the place stays for later.
    val place = remember {
        if (c.mediaItemCount > 0 || GengoshimaPlayerActivity.direct.value != null) null
        else ListenPlace.load(context)?.takeIf { p ->
            val asked = GengoshimaPlayerActivity.requestedMode
            asked == null || asked.name.equals(p.mode, true)
        }
    }
    var resuming by remember { mutableStateOf(place != null) }
    if (resuming && place != null) {
        LaunchedEffect(place) {
            val queued = resumeQueue(context, place)
            if (queued == null) {
                ListenPlace.clear(context)
            } else {
                val (items, start, mode) = queued
                startSession(mode, place.islandIds, place.englishAfter)
                ListenLog.stopAfterSentence = place.stopAfterSentence
                ListenLog.carriedHeard += place.heard
                ListenLog.reviewed += place.reviewed
                c.setMediaItems(items, start, 0L)
                c.prepare()
                playing = true
            }
            resuming = false
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(tr("Opening where you left off…")) }
        return
    }
    if (playing) {
        val back = {
            // Kept: the place is saved and the window closes, so the next 聴く opens right here.
            // Not kept (or nothing left to play): forgotten, and back to the picker to choose afresh.
            val keep = ListenLog.keepPlace && c.playbackState != Player.STATE_ENDED
            finishSession(context, c, keep)
            c.stop()
            c.clearMediaItems()
            if (keep) onClose() else playing = false
        }
        PlayingScreen(c, onClose = back)
    } else {
        PickerScreen(onStart = { items, mode, islands, englishAfter ->
            ListenPlace.clear(context)
            startSession(mode, islands, englishAfter)
            c.setMediaItems(items)
            c.prepare()
            c.play()
            playing = true
        }, onClose = onClose)
    }
}

/**
 * The queue a kept place stands for, rebuilt from its islands in their order, and the index of the
 * first item of the sentence it was left on (the start, if that sentence is gone). Null when none of
 * its islands has anything left to play.
 */
private suspend fun resumeQueue(context: Context, place: ListenPlace): Triple<List<MediaItem>, Int, ListenMode>? {
    val db = RuleDeckApp_NoHilt.readyDb ?: return null
    val dao = db.gengoshimaDao()
    val mode = ListenMode.entries.firstOrNull { it.name.equals(place.mode, true) } ?: return null
    val sentences = place.islandIds.mapNotNull { dao.island(it) }.flatMap { i ->
        dao.sentences(i.id).filter { it.state == GengoshimaSentenceEntity.STATE_READY && File(it.audioPath).exists() }.map { i to it }
    }
    if (sentences.isEmpty()) return null
    val items = queue(sentences, mode, GengoshimaSettings.last(context), place.englishAfter)
    val start = items.indexOfFirst { it.mediaMetadata.extras?.getLong(EXTRA_SENTENCE_ID) == place.sentenceId }
    return Triple(items, start.coerceAtLeast(0), mode)
}

/**
 * The sentence to resume on: the one being heard, or — once it has been said in full (paused at
 * its end by 「文ごとに止める」, or waiting in its gap) — the next one. Null past the queue's end.
 */
private fun placeSentence(c: MediaController): Long? {
    val n = c.mediaItemCount
    if (n == 0 || c.playbackState == Player.STATE_ENDED) return null
    val i = c.currentMediaItemIndex.coerceIn(0, n - 1)
    fun sid(k: Int) = c.getMediaItemAt(k).mediaMetadata.extras?.getLong(EXTRA_SENTENCE_ID)
    val duration = c.duration
    val itemSaid = c.sessionExtras.getLong(EXTRA_GAP_UNTIL, 0L) > System.currentTimeMillis() ||
        (!c.isPlaying && duration > 0 && c.currentPosition >= duration - 300)
    if (!itemSaid) return sid(i)
    val endsSentence = i >= n - 1 || sid(i) != sid(i + 1)
    return if (!endsSentence) sid(i) else if (i + 1 < n) sid(i + 1) else null
}

/** Write the place [c] stands at now, or forget it when nothing is left to play. */
private fun keepPlace(context: Context, c: MediaController, sentenceId: Long? = placeSentence(c)) {
    if (sentenceId == null) {
        ListenPlace.clear(context)
        return
    }
    ListenPlace.save(
        context,
        ListenPlace(
            mode = ListenLog.mode.name,
            islandIds = ListenLog.islandIds.split(",").mapNotNull { it.toLongOrNull() },
            englishAfter = ListenLog.englishAfter,
            sentenceId = sentenceId,
            stopAfterSentence = ListenLog.stopAfterSentence,
            heard = (ListenLog.carriedHeard + ListenLog.plays.keys).toList(),
            reviewed = ListenLog.reviewed.toList(),
            savedAt = System.currentTimeMillis(),
        ),
    )
}

private fun startSession(mode: ListenMode, islands: List<Long>, englishAfter: Boolean) {
    ListenLog.reset()
    ListenLog.mode = mode
    ListenLog.englishAfter = englishAfter
    ListenLog.startedAt = System.currentTimeMillis()
    ListenLog.islandIds = islands.joinToString(",")
    ListenLog.lastItemStart = ListenLog.startedAt
    RuleDeckApp_NoHilt.readyDb?.let { db ->
        kotlinx.coroutines.runBlocking {
            ListenLog.sessionId = db.gengoshimaDao().insertSession(
                GengoshimaSessionEntity(
                    startedAt = ListenLog.startedAt,
                    mode = mode.name.lowercase(),
                    islandIds = ListenLog.islandIds,
                ),
            )
        }
    }
}

/**
 * Write the session's end, its played counts and minutes. Called on 閉じる. With [keep] the place is
 * saved for the next session (after the reviews, so it carries them); without, it is forgotten.
 */
private fun finishSession(context: Context, c: MediaController, keep: Boolean) {
    val place = if (keep) placeSentence(c) else null
    val id = ListenLog.sessionId
    if (id == null) {
        if (keep) keepPlace(context, c, place) else ListenPlace.clear(context)
        return
    }
    ListenLog.closeItem(System.currentTimeMillis())
    val db = RuleDeckApp_NoHilt.readyDb ?: return
    kotlinx.coroutines.runBlocking {
        val dao = db.gengoshimaDao()
        dao.updateSession(
            GengoshimaSessionEntity(
                id = id,
                startedAt = ListenLog.startedAt,
                endedAt = System.currentTimeMillis(),
                mode = ListenLog.mode.name.lowercase(),
                islandIds = ListenLog.islandIds,
                sentencesPlayed = ListenLog.plays.size,
                listenedMs = ListenLog.listenedMs,
            ),
        )
        dao.upsertPlays(ListenLog.plays.map { (sid, n) -> GengoshimaPlayEntity(id, sid, n) })
        // An island every sentence of which was heard counts as one review of it (spaced rotation —
        // see Rotation). Half an island reviews nothing: it is one monologue. A resumed session
        // counts what the sessions before it heard too, and never reviews the same island twice.
        val zone = java.time.ZoneId.systemDefault()
        val today = java.time.LocalDate.now(zone)
        ListenLog.islandIds.split(",").mapNotNull { it.toLongOrNull() }.forEach { islandId ->
            if (islandId in ListenLog.reviewed) return@forEach
            val island = dao.island(islandId) ?: return@forEach
            val ready = dao.sentences(islandId).filter { it.state == GengoshimaSentenceEntity.STATE_READY }.map { it.id }
            if (ready.isNotEmpty() && ready.all { it in ListenLog.plays || it in ListenLog.carriedHeard }) {
                dao.updateIsland(com.sysadmindoc.ruledeck.core.gengoshima.Rotation.review(island, ListenLog.mode.name.lowercase(), today, zone))
                ListenLog.reviewed += islandId
            }
        }
    }
    if (keep) keepPlace(context, c, place) else ListenPlace.clear(context)
    ListenLog.reset()
}

// ── the picker ──────────────────────────────────────────────────────────────────────────────────

@Composable
private fun PickerScreen(onStart: (List<MediaItem>, ListenMode, List<Long>, Boolean) -> Unit, onClose: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val dao = remember { RuleDeckApp_NoHilt.db.gengoshimaDao() }
    val scope = rememberCoroutineScope()
    val islands by dao.observeIslands().collectAsState(initial = emptyList())
    val counts by dao.observeCounts().collectAsState(initial = emptyList())
    val ready = counts.associate { it.islandId to it.ready }
    val chosen = remember { mutableStateMapOf<Long, Boolean>() }
    var mode by remember { mutableStateOf(GengoshimaPlayerActivity.requestedMode ?: ListenMode.LISTEN) }
    var shuffle by remember { mutableStateOf(false) }
    var englishAfter by remember { mutableStateOf(false) }
    val settings = remember { GengoshimaSettings.last(context) }

    Column(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(tr("言語島 — Listen"), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.weight(1f))
            HeaderPill(tr("Close"), onClose)
        }
        Text(tr("Islands"), fontWeight = FontWeight.Bold)
        // Drag a row by its handle — it lifts on touch, and the box scrolls under it at its edges. The
        // islands' order is their order everywhere — here, in the editor, the audio tree and 暗記 — so
        // a drop renumbers them for good (白い熊, 2026-10-12).
        ReorderableColumn(
            items = islands, keyOf = { it.id },
            onReorder = { order ->
                scope.launch { order.forEachIndexed { k, row -> if (row.position != k + 1) dao.updateIsland(row.copy(position = k + 1)) } }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { i ->
                val n = ready[i.id] ?: 0
                val on = chosen[i.id] ?: (n > 0)
                Row(
                    Modifier.fillMaxWidth().clickable(enabled = n > 0) { chosen[i.id] = !on },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(
                        checked = on && n > 0, onCheckedChange = { chosen[i.id] = it }, enabled = n > 0,
                        colors = CheckboxDefaults.colors(
                            checkedColor = role(UiRole.CHECK_ON),
                            uncheckedColor = role(UiRole.CHECK_OFF),
                            checkmarkColor = role(UiRole.CHECK_MARK),
                        ),
                    )
                    Column {
                        Text("${i.position}. ${i.nameJa.ifBlank { i.nameEn }}", fontSize = 18.sp)
                        Text(
                            listOf(
                                i.nameEn,
                                tr("%1\$s sentences", n),
                                i.nextReview?.let { tr("next %1\$s", java.time.Instant.ofEpochMilli(it).atZone(java.time.ZoneId.systemDefault()).toLocalDate()) } ?: tr("never reviewed"),
                            ).joinToString(" · "),
                            fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
        }
        // Spaced rotation's pick: every island due today, and every island never yet reviewed.
        val zone = remember { java.time.ZoneId.systemDefault() }
        val today = remember { java.time.LocalDate.now(zone) }
        val due = islands.filter { (ready[it.id] ?: 0) > 0 && com.sysadmindoc.ruledeck.core.gengoshima.Rotation.isDue(it, today, zone) }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { islands.forEach { chosen[it.id] = it in due } }, enabled = due.isNotEmpty()) {
                Text(tr("Due today (%1\$s)", due.size))
            }
            OutlinedButton(onClick = { islands.forEach { chosen[it.id] = true } }) { Text(tr("All")) }
        }
        Text(tr("Mode"), fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ListenMode.entries.forEach { m ->
                SelectionChip(
                    label = if (m == ListenMode.SHADOW) "${tr(m.label)} ×${settings.shadowRepeats}" else tr(m.label),
                    selected = mode == m,
                    onSelect = { mode = m },
                )
            }
        }
        if (mode != ListenMode.RECALL) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectionChip(label = tr("Japanese only"), selected = !englishAfter, onSelect = { englishAfter = false })
                SelectionChip(label = tr("Source after the Japanese"), selected = englishAfter, onSelect = { englishAfter = true })
            }
        } else {
            Text(tr("Recall: the source (English or Czech), a pause, then the Japanese"), fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Text(tr("Order"), fontWeight = FontWeight.Bold)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            SelectionChip(label = tr("In the order entered"), selected = !shuffle, onSelect = { shuffle = false })
            SelectionChip(label = tr("Shuffle the islands"), selected = shuffle, onSelect = { shuffle = true })
        }
        val picked = islands.filter { (chosen[it.id] ?: ((ready[it.id] ?: 0) > 0)) && (ready[it.id] ?: 0) > 0 }
        Button(
            onClick = {
                scope.launch {
                    val order = if (shuffle) picked.shuffled() else picked
                    val sentences = order.flatMap { i -> dao.sentences(i.id).filter { it.state == GengoshimaSentenceEntity.STATE_READY && File(it.audioPath).exists() }.map { i to it } }
                    if (sentences.isEmpty()) return@launch
                    onStart(queue(sentences, mode, settings, englishAfter), mode, order.map { it.id }, englishAfter)
                }
            },
            enabled = picked.isNotEmpty(),
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        ) { Text(tr("Play"), fontSize = 22.sp) }
    }
}

/**
 * The queue, with every pause the mode needs written onto the item it follows.
 *
 * Shadow: each sentence [GengoshimaSettings.shadowRepeats] times, each followed by room to say it —
 * its own length times [GengoshimaSettings.shadowPauseFactor]. Recall: the ENGLISH audio first, a
 * pause to say it in Japanese, then the Japanese (addendum C5, 2026-10-01); a sentence with no
 * English audio yet falls back to the old way — the next line's English on screen during the pause.
 * Listen and Shadow can add the English after the Japanese ([englishAfter]).
 */
internal fun queue(
    sentences: List<Pair<GengoshimaIslandEntity, GengoshimaSentenceEntity>>,
    mode: ListenMode,
    s: GengoshimaSettings,
    englishAfter: Boolean = false,
): List<MediaItem> {
    val out = ArrayList<MediaItem>()
    fun item(island: GengoshimaIslandEntity, sentence: GengoshimaSentenceEntity, english: Boolean, r: Int, reps: Int, pause: Long) =
        MediaItem.Builder()
            .setMediaId("${sentence.id}#${if (english) "en" else r}")
            .setUri(Uri.fromFile(File(if (english) sentence.enAudioPath else sentence.audioPath)))
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(sentence.ja)
                    .setArtist(sentence.en)
                    .setAlbumTitle(island.nameJa.ifBlank { island.nameEn })
                    .setExtras(
                        Bundle().apply {
                            putLong(EXTRA_SENTENCE_ID, sentence.id)
                            putLong(EXTRA_ISLAND_ID, island.id)
                            putLong(EXTRA_PAUSE_AFTER_MS, pause)
                            putString(EXTRA_EN, sentence.en)
                            putString(EXTRA_TOKENS, sentence.tokensJson)
                            putInt(EXTRA_REPEAT, r)
                            putInt(EXTRA_REPEATS, reps)
                            putString(EXTRA_LANG, if (english) "en" else "ja")
                            putLong(
                                com.opentasker.core.gengoshima.GengoshimaPlaybackService.EXTRA_DURATION_MS,
                                if (english) sentence.enDurationMs else sentence.durationMs,
                            )
                        },
                    )
                    .build(),
            )
            .build()
    fun hasEnglish(x: GengoshimaSentenceEntity) = x.enAudioPath.isNotEmpty() && File(x.enAudioPath).exists()
    // Room to say it: the line's own length, stretched for recall, plus a second to start.
    fun think(x: GengoshimaSentenceEntity) = (x.durationMs * s.shadowPauseFactor * 1.5).toLong() + 1_000L
    sentences.forEachIndexed { k, (island, sentence) ->
        val en = hasEnglish(sentence)
        val next = sentences.getOrNull(k + 1)?.second
        when (mode) {
            ListenMode.RECALL -> {
                if (en) out += item(island, sentence, english = true, r = 1, reps = 1, pause = think(sentence))
                // After the Japanese: a short breath when the next line brings its own English, the
                // old think-ahead pause when it does not.
                val after = when {
                    next == null -> 0L
                    hasEnglish(next) -> 1_000L
                    else -> think(next)
                }
                out += item(island, sentence, english = false, r = 1, reps = 1, pause = after)
            }
            ListenMode.LISTEN, ListenMode.SHADOW -> {
                val reps = if (mode == ListenMode.SHADOW) s.shadowRepeats.coerceIn(1, 20) else 1
                val withEn = englishAfter && en
                for (r in 1..reps) {
                    val pause = when {
                        mode == ListenMode.SHADOW -> (sentence.durationMs * s.shadowPauseFactor).toLong()
                        withEn -> 400L
                        else -> 0L
                    }
                    out += item(island, sentence, english = false, r = r, reps = reps, pause = pause)
                }
                if (withEn) out += item(island, sentence, english = true, r = 1, reps = 1, pause = 600L)
            }
        }
    }
    return out
}

// ── playing ─────────────────────────────────────────────────────────────────────────────────────

@Composable
private fun PlayingScreen(c: MediaController, onClose: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var index by remember { mutableIntStateOf(c.currentMediaItemIndex) }
    var isPlaying by remember { mutableStateOf(c.isPlaying) }
    var ended by remember { mutableStateOf(c.playbackState == Player.STATE_ENDED) }
    var gapUntil by remember { mutableLongStateOf(c.sessionExtras.getLong(EXTRA_GAP_UNTIL, 0L)) }
    var showEn by remember { mutableStateOf(ListenLog.mode != ListenMode.RECALL) }
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var position by remember { mutableLongStateOf(c.currentPosition) }
    var stopAfter by remember { mutableStateOf(ListenLog.stopAfterSentence) }
    var keep by remember { mutableStateOf(ListenLog.keepPlace) }
    LaunchedEffect(keep) {
        ListenLog.keepPlace = keep
        if (keep) keepPlace(context, c) else ListenPlace.clear(context)
    }
    // The player runs in its own process and keeps its own copy: tell it whenever this one is set,
    // and once on opening, so a window re-created over a running session cannot disagree with it.
    LaunchedEffect(stopAfter) {
        ListenLog.stopAfterSentence = stopAfter
        c.sendCustomCommand(
            SessionCommand(GengoshimaPlaybackService.COMMAND_STOP_AFTER_SENTENCE, Bundle.EMPTY),
            Bundle().apply { putBoolean(GengoshimaPlaybackService.EXTRA_ON, stopAfter) },
        )
    }

    DisposableEffect(c) {
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                val t = System.currentTimeMillis()
                ListenLog.closeItem(t)
                val ex = mediaItem?.mediaMetadata?.extras
                ListenLog.openItem(ex?.takeIf { it.getString(EXTRA_LANG) != "en" }?.getLong(EXTRA_SENTENCE_ID), ex?.getLong(com.opentasker.core.gengoshima.GengoshimaPlaybackService.EXTRA_DURATION_MS) ?: 0L, t, c.isPlaying)
                index = c.currentMediaItemIndex
                // Kept on every move, so a session EMUI kills still resumes about where it was.
                if (ListenLog.keepPlace) keepPlace(context, c)
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
                ListenLog.playing(playing, System.currentTimeMillis())
            }

            override fun onPlaybackStateChanged(state: Int) {
                ended = state == Player.STATE_ENDED
                if (ended) {
                    ListenLog.closeItem(System.currentTimeMillis())
                    // Played to the end: there is no place left to come back to.
                    ListenPlace.clear(context)
                }
            }
        }
        c.addListener(listener)
        // The first item never transitions IN, so it is opened here.
        if (ListenLog.currentSentence == null && ListenLog.plays.isEmpty()) {
            val ex = c.currentMediaItem?.mediaMetadata?.extras
            ListenLog.openItem(ex?.takeIf { it.getString(EXTRA_LANG) != "en" }?.getLong(EXTRA_SENTENCE_ID), ex?.getLong(com.opentasker.core.gengoshima.GengoshimaPlaybackService.EXTRA_DURATION_MS) ?: 0L, System.currentTimeMillis(), c.isPlaying)
        }
        onDispose { c.removeListener(listener) }
    }
    // Session extras arrive through the controller; read them on a light tick along with the clock.
    LaunchedEffect(c) {
        while (true) {
            now = System.currentTimeMillis()
            gapUntil = c.sessionExtras.getLong(EXTRA_GAP_UNTIL, 0L)
            position = c.currentPosition
            delay(100)
        }
    }

    val count = c.mediaItemCount
    if (count == 0) return
    val item = c.getMediaItemAt(index.coerceIn(0, count - 1))
    val extras = item.mediaMetadata.extras ?: Bundle()
    val inGap = gapUntil > now
    // During a Recall gap the line to show is the one coming NEXT: say it before you hear it.
    val shown = if (inGap && ListenLog.mode == ListenMode.RECALL && index + 1 < count) c.getMediaItemAt(index + 1) else item
    val shownExtras = shown.mediaMetadata.extras ?: Bundle()
    val vocabDao = remember { com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt.db.gengoshimaDao() }
    val filed by vocabDao.observeVocab().collectAsState(initial = emptyList())
    val filedTerms = remember(filed) { filed.associate { it.term to it.id } }
    // The word being added to 語彙 by a long press: the word, its sentence, its island.
    var adding by remember { mutableStateOf<Triple<Translator.Token, Long, Long>?>(null) }
    adding?.let { (t, sentenceId, islandId) -> AddTermFromWord(t, sentenceId, islandId) { adding = null } }
    val ja = shown.mediaMetadata.title?.toString().orEmpty()
    val en = shownExtras.getString(EXTRA_EN).orEmpty()
    val tokens = Translator.tokens(shownExtras.getString(EXTRA_TOKENS).orEmpty())
    val sentenceIds = (0 until count).map { c.getMediaItemAt(it).mediaMetadata.extras?.getLong(EXTRA_SENTENCE_ID) ?: 0L }
    val distinct = sentenceIds.distinct()
    val sentenceNo = distinct.indexOf(extras.getLong(EXTRA_SENTENCE_ID)) + 1
    // Recall hides the Japanese while the English is being heard and while 白い熊 answers it.
    val hideJa = ListenLog.mode == ListenMode.RECALL && (inGap || extras.getString(EXTRA_LANG) == "en")

    Column(
        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    item.mediaMetadata.albumTitle?.toString().orEmpty(),
                    fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary,
                )
                val rep = extras.getInt(EXTRA_REPEATS, 1)
                Text(
                    "${tr(ListenLog.mode.label)} · $sentenceNo / ${distinct.size}" +
                        if (rep > 1) " · " + tr("repeat %1\$s / %2\$s", extras.getInt(EXTRA_REPEAT, 1), rep) else "",
                    fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            // 閉じる stops. With 「次回は続きから」 on it keeps the place and closes the window; off,
            // it forgets the place and goes back to the picker (白い熊, 2026-10-12 and 2026-10-24).
            HeaderPill(tr("Close")) { onClose() }
        }
        TogglePill(tr("Pause after each sentence"), stopAfter) { stopAfter = !stopAfter }
        TogglePill(tr("Resume here next time"), keep) { keep = !keep }

        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (inGap) {
                Text(
                    when (ListenLog.mode) {
                        ListenMode.RECALL -> tr("Say it in Japanese · %1\$s", (gapUntil - now + 999) / 1000)
                        else -> tr("Your turn · %1\$s", (gapUntil - now + 999) / 1000)
                    },
                    fontSize = 18.sp, color = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.height(8.dp))
            }
            if (hideJa) {
                Text("…", fontSize = 40.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                FuriganaLine(
                    ja, tokens,
                    // 白い熊's own terms are underlined, a phrase of several words in one line.
                    phrases = remember(tokens, filedTerms) { VocabPhrases.spans(tokens, filedTerms) },
                    // A word 白い熊 has filed opens their own entry — also when it is one word of a filed
                    // phrase (VocabPhrases); any other goes to 辞書 as before.
                    onWord = { t ->
                        c.pause()
                        val word = t.base.ifBlank { t.surface }
                        val filed = VocabPhrases.at(tokens, tokens.indexOfFirst { it === t }, filedTerms)
                            ?: filedTerms[word] ?: filedTerms[t.surface]
                        if (filed != null) context.startActivity(GengoshimaVocabActivity.intent(context, filed)) else lookUp(context, word)
                    },
                    onWordLong = { t ->
                        c.pause()
                        adding = Triple(t, shownExtras.getLong(EXTRA_SENTENCE_ID), shownExtras.getLong(EXTRA_ISLAND_ID))
                    },
                )
            }
            Spacer(Modifier.height(16.dp))
            if (showEn || hideJa) {
                Text(en, fontSize = 22.sp, textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = { showEn = !showEn }) { Text(if (showEn) tr("Hide source") else tr("Show source")) }
        }

        if (ended) Text(tr("Finished"), fontSize = 18.sp, color = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.CenterHorizontally))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BigButton(Icons.Filled.SkipPrevious, tr("Previous"), 76.dp) { c.seekToPrevious() }
            BigButton(Icons.Filled.Replay, tr("Play again"), 76.dp) {
                // The start of this sentence, whichever repeat is playing.
                var k = c.currentMediaItemIndex
                val sid = sentenceIds.getOrNull(k)
                while (k > 0 && sentenceIds[k - 1] == sid) k--
                c.seekTo(k, 0L)
                c.play()
            }
            BigButton(Icons.Filled.SkipNext, tr("Next"), 76.dp) { c.seekToNext() }
        }
        BigButton(
            if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
            if (isPlaying) tr("Pause") else tr("Play"),
            150.dp,
            Modifier.align(Alignment.CenterHorizontally),
            main = true,
        ) {
            if (isPlaying || inGap) c.pause() else {
                if (ended) c.seekTo(0, 0L)
                c.play()
            }
        }
        SentenceBar(sentenceProgress(c, index, sentenceIds, position, gapUntil, now))
    }
}

/**
 * How far through the CURRENT sentence playback is, 0–1: its repeats, its English and the pauses
 * between them, in the order queued. The pause after its last item is not counted — the sentence has
 * been said by then — so the bar stands full while 「文ごとに止める」 holds on it, which is what
 * says that play goes on to the next one rather than this one again.
 */
private fun sentenceProgress(c: MediaController, index: Int, sentenceIds: List<Long>, position: Long, gapUntil: Long, now: Long): Float {
    val count = c.mediaItemCount
    if (count == 0 || index !in 0 until count) return 0f
    val sid = sentenceIds[index]
    var first = index
    while (first > 0 && sentenceIds[first - 1] == sid) first--
    var last = index
    while (last < count - 1 && sentenceIds[last + 1] == sid) last++
    // The playing item by the player's own measure, so a held sentence reads exactly full.
    fun length(k: Int) = (if (k == index) c.duration.takeIf { it > 0 } else null)
        ?: c.getMediaItemAt(k).mediaMetadata.extras?.getLong(GengoshimaPlaybackService.EXTRA_DURATION_MS)?.takeIf { it > 0 } ?: 1_000L
    fun pause(k: Int) = if (k == last) 0L else c.getMediaItemAt(k).mediaMetadata.extras?.getLong(EXTRA_PAUSE_AFTER_MS) ?: 0L
    val total = (first..last).sumOf { length(it) + pause(it) }
    val before = (first until index).sumOf { length(it) + pause(it) }
    val here = if (gapUntil > now) length(index) + (pause(index) - (gapUntil - now)).coerceIn(0L, pause(index))
        else position.coerceIn(0L, length(index))
    return ((before + here).toFloat() / total).coerceIn(0f, 1f)
}

/** The sentence's progress as a fill along the foot of the screen: outline = the whole sentence. */
@Composable
private fun SentenceBar(fraction: Float) {
    val ink = MaterialTheme.colorScheme.primary
    Box(
        Modifier.fillMaxWidth().height(14.dp).border(2.dp, ink, RoundedCornerShape(7.dp)).padding(3.dp),
    ) {
        Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(ink, RoundedCornerShape(4.dp)))
    }
}

@Composable
private fun BigButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    size: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    /** Play / pause is the window's main action: the thick ring. The others wear the thin one. */
    main: Boolean = false,
    onClick: () -> Unit,
) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(size)
            .border(if (main) 3.dp else 1.25.dp, role(if (main) UiRole.BUTTON_MAIN_FRAME else UiRole.BUTTON_FRAME), CircleShape),
    ) {
        Icon(icon, contentDescription = label, tint = role(if (main) UiRole.BUTTON_MAIN_LABEL else UiRole.BUTTON_LABEL), modifier = Modifier.size(size * 0.6f))
    }
}

/**
 * The Japanese line, word by word, with furigana over every word that holds a kanji — and each word
 * a button: tapping it looks up its DICTIONARY form (白い熊, 2026-09-30); a long press offers to file
 * it in 語彙.
 */
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun FuriganaLine(
    ja: String,
    tokens: List<Translator.Token>,
    phrases: List<IntRange>,
    onWord: (Translator.Token) -> Unit,
    onWordLong: (Translator.Token) -> Unit,
) {
    val mark = MaterialTheme.colorScheme.primary
    if (tokens.isEmpty() || tokens.joinToString("") { it.surface } != ja) {
        Text(ja, fontSize = 36.sp, textAlign = TextAlign.Center, lineHeight = 48.sp)
        return
    }
    FlowRow(horizontalArrangement = Arrangement.Center, modifier = Modifier.fillMaxWidth()) {
        tokens.forEachIndexed { i, t ->
            val phrase = phrases.firstOrNull { i in it }
            val reading = (t.reading_override?.takeIf { it.isNotBlank() } ?: t.reading)
            val ruby = if (t.surface.any { Character.UnicodeScript.of(it.code) == Character.UnicodeScript.HAN }) hiragana(reading) else ""
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .combinedClickable(
                        enabled = t.base.isNotBlank() || t.surface.isNotBlank(),
                        onLongClick = { onWordLong(t) },
                    ) { onWord(t) }
                    // Drawn across the padding too, so the words of one phrase join into one line;
                    // pulled in at the phrase's two ends, so two phrases side by side stay apart.
                    .then(
                        if (phrase == null) Modifier else Modifier.drawBehind {
                            val h = 3.dp.toPx()
                            val left = if (i == phrase.first) 3.dp.toPx() else 0f
                            val right = if (i == phrase.last) 3.dp.toPx() else 0f
                            drawRect(mark, Offset(left, size.height - h), Size(size.width - left - right, h))
                        },
                    )
                    .padding(start = 1.dp, end = 1.dp, bottom = 5.dp),
            ) {
                Text(ruby, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(t.surface, fontSize = 36.sp)
            }
        }
    }
}

internal fun hiragana(katakana: String): String = buildString {
    for (ch in katakana) append(if (ch in 'ァ'..'ヶ') (ch - 0x60) else ch)
}

/**
 * Hand one word to 白い熊の辞書, always as a Japanese lookup. Both intents name jisho's MainActivity
 * outright: since jisho 1.6.0+003 a second activity (the 日本語辞書 trampoline) also takes
 * PROCESS_TEXT, so a package-only intent matched two and Android put up a chooser. Builds older than
 * that have no OPEN_DICTIONARY action and get the PROCESS_TEXT one instead.
 */
internal fun lookUp(context: Context, word: String) {
    val dictionary = Intent("shiroikuma.jisho.action.OPEN_DICTIONARY")
        .setClassName(JISHO, "$JISHO.MainActivity")
        .putExtra("language", "ja")
        .putExtra("query", word)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val processText = Intent(Intent.ACTION_PROCESS_TEXT)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_PROCESS_TEXT, word)
        .putExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, true)
        .setClassName(JISHO, "$JISHO.MainActivity")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val opened = dictionary.resolveActivity(context.packageManager) != null &&
        runCatching { context.startActivity(dictionary) }.isSuccess
    if (!opened) runCatching { context.startActivity(processText) }
}

private const val JISHO = "shiroikuma.jisho"
