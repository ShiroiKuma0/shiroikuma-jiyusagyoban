package com.sysadmindoc.ruledeck.core.gengoshima

import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.i18n.trc
import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.R
import com.sysadmindoc.ruledeck.core.actions.grantTempAllowance
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.core.onse.OnseRender
import com.sysadmindoc.ruledeck.core.onse.OnseWarning
import com.sysadmindoc.ruledeck.core.storage.GengoshimaDao
import com.sysadmindoc.ruledeck.core.storage.GengoshimaIslandEntity
import com.sysadmindoc.ruledeck.core.storage.GengoshimaSentenceEntity
import java.io.File
import java.security.MessageDigest
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * 言語島's generation: every sentence that needs it is translated, then voiced, then the tree is
 * tidied (整理). Runs by itself when the entry screen closes, and on demand from 「言語島 生成」.
 *
 * Shaped like the satellite build (`huawei.pgnss`): its own scope, so closing a window or ending the
 * task that started it does not abandon half a batch; a partial wake lock bounded in time; progress
 * on a notification rather than in a variable nobody watches. One run at a time — a second start
 * while one is going joins nothing and says so.
 *
 * **Each sentence is saved the moment it is done.** A translation is written as soon as its island's
 * answer is in; a file is marked ready on 音声's own per-item reply. So a run cut off halfway keeps
 * everything it finished, and the next run picks up exactly what is left.
 */
/** The name of a source language (“en”, “cs”) in the app's language, for a label or a progress line. */
internal fun languageLabel(code: String): String =
    tr(if (GengoshimaLanguage.normalize(code) == GengoshimaLanguage.CS) "Czech" else "English")

object GenerationRunner {

    private const val TAG = "Gengoshima"
    private const val CHANNEL = "gengoshima"
    private const val CHANNEL_NAME = "言語島"
    private const val NOTIFICATION_ID = 0x6E60
    private const val WAKE_MS = 45L * 60 * 1000

    val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val mutex = Mutex()

    /** The run in progress, so 中止 can end it. */
    @Volatile
    private var job: kotlinx.coroutines.Job? = null

    /**
     * 中止: end the run now. Whatever it had finished is kept — every sentence is saved the moment it
     * is done — and 白い熊 音声 is told to drop the rest of its batch. What was not reached waits for
     * the next run.
     */
    fun cancel() {
        job?.cancel(kotlinx.coroutines.CancellationException("中止"))
    }

    /** A step's failure handler must not swallow 中止: the run has to end, not go on to the next step. */
    private fun rethrowCancel(e: Throwable) {
        if (e is kotlinx.coroutines.CancellationException) throw e
    }

    /**
     * What 音声 said it read, by sentence, for the files voiced in this run — kept so a sentence
     * split into words AFTER it was voiced can still be held against its audio ([splitVoiced]).
     */
    private val heardKana = java.util.concurrent.ConcurrentHashMap<Long, String>()

    /** What the runner is doing now, one line, for the entry screen; null when idle. */
    private val _status = MutableStateFlow<String?>(null)
    val status: StateFlow<String?> = _status

    @kotlinx.serialization.Serializable
    enum class StepState { WAIT, RUN, DONE, FAIL, SKIP }

    /** The run's steps; a run shows the ones it does ([newProgress]). */
    @kotlinx.serialization.Serializable
    enum class K { ADOPT, TRANSLATE, VOICE, ENGLISH, TIDY, EXPORT, ANKI, JISHO, SPLIT }

    /**
     * What a run is for: the usual one, a full 暗記 sync on demand, the one-time adoption, or what the
     * island editor's changes need once it closes ([EDITOR]: 整理, the joined files, 暗記 — no Claude,
     * no 音声).
     */
    enum class Mode { GENERATE, FULL_SYNC, ADOPT, EDITOR }

    /** One of the run's steps, as the progress window draws it. */
    @kotlinx.serialization.Serializable
    data class Step(val title: String, val state: StepState = StepState.WAIT, val detail: String = "", val key: K? = null)

    /**
     * The whole run, for the progress window ([com.opentasker.ui.gengoshima.GengoshimaProgressActivity]).
     *
     * Kept after the run ends — with its [result] — until the window is dismissed, so reopening it
     * from the notification an hour later still says how it went (白い熊, 2026-09-30: the run ends on a
     * report and a Close button, like the satellite panel).
     */
    @kotlinx.serialization.Serializable
    data class Progress(
        val steps: List<Step>,
        val percent: Int = -1,
        val log: List<String> = emptyList(),
        val running: Boolean = true,
        val ok: Boolean? = null,
        val result: String? = null,
        val startedAt: Long = System.currentTimeMillis(),
        val finishedAt: Long? = null,
    )

    private val _progress = MutableStateFlow<Progress?>(null)
    val progress: StateFlow<Progress?> = _progress

    private fun newProgress(mode: Mode = Mode.GENERATE, anki: Boolean = true, splitOnly: Boolean = false) = Progress(
        steps = listOfNotNull(
            Step(tr("Take the notes from 暗記"), key = K.ADOPT).takeIf { mode == Mode.ADOPT },
            Step(tr("Translate"), key = K.TRANSLATE).takeIf { mode != Mode.EDITOR },
            Step(tr("Voice"), key = K.VOICE).takeIf { mode != Mode.EDITOR && !splitOnly },
            Step(tr("Source voice"), key = K.ENGLISH).takeIf { mode != Mode.EDITOR && !splitOnly },
            Step(tr("Tidy the directories"), key = K.TIDY).takeIf { !splitOnly },
            Step(tr("Whole-island files for 辞書"), key = K.EXPORT).takeIf { !splitOnly },
            Step(tr("Sync with 暗記"), key = K.ANKI).takeIf { !splitOnly && (anki || mode != Mode.GENERATE) },
        ),
    )

    /**
     * The sentences the current run is limited to, for the island editor to mark them as being
     * worked on; empty when idle or when the run covers everything.
     */
    private val _working = MutableStateFlow<Set<Long>>(emptySet())
    val working: StateFlow<Set<Long>> = _working

    private fun step(key: K, state: StepState, detail: String? = null, percent: Int? = null) {
        _progress.value = _progress.value?.let { p ->
            p.copy(
                steps = p.steps.map { st -> if (st.key == key) st.copy(state = state, detail = detail ?: st.detail) else st },
                percent = percent ?: p.percent,
            )
        }
    }

    private fun log(line: String) {
        _progress.value = _progress.value?.let { it.copy(log = (it.log + line).takeLast(600)) }
    }

    /**
     * The window was closed on a finished run: forget it and take the notification down with it.
     * A running one is never dismissed this way — closing the window only hides it.
     */
    fun dismiss(context: Context) {
        if (_progress.value?.running == true) return
        _progress.value = null
        context.getSystemService(NotificationManager::class.java)?.cancel(NOTIFICATION_ID)
        context.getSharedPreferences(REPORT_PREFS, Context.MODE_PRIVATE).edit().remove(REPORT_KEY).apply()
    }

    private const val REPORT_PREFS = "gengoshima_report"
    private const val REPORT_KEY = "last"
    private val reportJson = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }

    /**
     * A finished run's outcome is kept on disk until 白い熊 closes it, so it outlives the process: a
     * run that ends while EMUI reaps the app, or long before anyone looks, still reports how it went.
     */
    private fun saveReport(context: Context, p: Progress) {
        runCatching {
            context.getSharedPreferences(REPORT_PREFS, Context.MODE_PRIVATE).edit()
                .putString(REPORT_KEY, reportJson.encodeToString(Progress.serializer(), p)).apply()
        }
    }

    /** Bring back the last unclosed outcome when nothing is in memory (see [saveReport]). */
    fun restore(context: Context) {
        if (_progress.value != null) return
        val text = context.getSharedPreferences(REPORT_PREFS, Context.MODE_PRIVATE).getString(REPORT_KEY, null) ?: return
        runCatching { reportJson.decodeFromString(Progress.serializer(), text) }.getOrNull()?.let { _progress.value = it }
    }

    data class Summary(
        val translated: Int,
        val voiced: Int,
        val failed: Int,
        val tidy: AudioTree.Tidy?,
        val error: String?,
        /** The 暗記 sync's own line, or null when there was none. */
        val anki: String? = null,
        /** An [Mode.EDITOR] run: nothing was translated or voiced, so the line does not say so. */
        val editorOnly: Boolean = false,
    ) {
        fun line(): String = listOfNotNull(
            tr("translated %1\$s · voiced %2\$s", translated, voiced).takeUnless { editorOnly },
            tr("failed %1\$s", failed).takeIf { failed > 0 },
            tidy?.takeIf { it.moved + it.deleted + it.lost > 0 }?.let { tr("tidied: moved %1\$s, deleted %2\$s", it.moved, it.deleted) },
            anki?.let { "暗記 $it" },
        ).joinToString(" · ").ifEmpty { tr("Nothing changed") } +
            (error?.let { " — $it" } ?: "")
    }

    /**
     * Start in the background unless a run is already going. False = one is already running.
     *
     * [only] limits the run to those sentences — the island editor's 「仕上げる」 for one sentence or
     * one island (2026-10-26); the 暗記 sync is still the usual delta, so a deletion made in the editor
     * goes with it. [splitOnly] stops after translating and splitting, before anything is voiced, so
     * 白い熊 can check and correct the words first.
     */
    fun start(
        context: Context,
        settings: GengoshimaSettings,
        mode: Mode = Mode.GENERATE,
        only: Set<Long>? = null,
        splitOnly: Boolean = false,
    ): Boolean {
        if (mutex.isLocked) return false
        // Shown at once, so the window that opens with it is never blank while the run spins up.
        _progress.value = newProgress(mode, settings.ankiSync, splitOnly)
        _working.value = only.orEmpty()
        job = scope.launch { run(context.applicationContext, settings, mode, only, splitOnly) }
        return true
    }

    /**
     * 整理 alone — no Claude, no 音声 — for when the island editor closes: a reorder, a move or a
     * delete only renames or removes files, and that should not wait for the next full run. Skipped
     * while a run is going; that run ends in a 整理 of its own.
     */
    fun tidy(context: Context, settings: GengoshimaSettings) {
        // A run the editor's own 「訳して音声を作る」 just started ends in a 整理 and a sync of its own.
        if (_progress.value?.running == true) return
        val app = context.applicationContext
        scope.launch {
            // Anything for 暗記 — a deleted, moved or edited-and-ready sentence, a renamed island — is
            // a run with the progress window and its notification, like any other (白い熊, 2026-10-02);
            // only a change that touches nothing but the files stays quiet.
            if (settings.ankiSync && AnkiIslands.installed(app) && !mutex.isLocked) {
                val dao = RuleDeckApp_NoHilt.db.gengoshimaDao()
                val plan = AnkiIslands.plan(false, settings, dao.islands(), dao.allSentences(), dao.tombstones(), lastIslandNames(app))
                if (!plan.empty && start(app, settings, Mode.EDITOR)) {
                    app.startActivity(com.opentasker.ui.gengoshima.GengoshimaProgressActivity.intent(app))
                    return@launch
                }
            }
            if (!mutex.tryLock()) return@launch
            try {
                val dao = RuleDeckApp_NoHilt.db.gengoshimaDao()
                runCatching {
                    AudioTree.reconcile(dao.islands(), dao.allSentences(), settings, dao::updateIsland, dao::updateSentence)
                }.onSuccess { AppLogger.info(TAG, "言語島 整理: moved ${it.moved}, deleted ${it.deleted}, lost ${it.lost}") }
                    .onFailure { AppLogger.warn(TAG, "言語島 整理 failed: ${it.message}") }
                // A reorder or a deletion changes the joined island too.
                runCatching { IslandExport.buildAll(dao.islands(), dao.allSentences(), settings) }
                    .onFailure { AppLogger.warn(TAG, "言語島 辞書用 failed: ${it.message}") }
            } finally {
                mutex.unlock()
            }
        }
    }

    suspend fun run(
        context: Context,
        settings: GengoshimaSettings,
        mode: Mode = Mode.GENERATE,
        only: Set<Long>? = null,
        splitOnly: Boolean = false,
    ): Summary {
        if (!mutex.tryLock()) return Summary(0, 0, 0, null, "already running")
        val app = context.applicationContext
        val wake = (app.getSystemService(Context.POWER_SERVICE) as PowerManager)
            .newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "opentasker:gengoshima")
            .apply { acquire(WAKE_MS) }
        _progress.value = newProgress(mode, settings.ankiSync, splitOnly)
        _working.value = only.orEmpty()
        val notes = Notes(app, if (mode == Mode.EDITOR) tr("言語島: syncing with 暗記") else tr("言語島: generating"))
        try {
            val dao = RuleDeckApp_NoHilt.db.gengoshimaDao()
            heardKana.clear()
            val adoptError = if (mode == Mode.ADOPT) adoptFromAnki(app, dao, settings, notes) else null
            repairImportedText(dao)
            // Japanese that came in whole and has never been split — an import, an adoption — needs
            // no Claude before it can be heard: it is voiced as it stands, and split afterwards.
            if (mode != Mode.EDITOR && !splitOnly) {
                val now = System.currentTimeMillis()
                dao.allSentences()
                    .filter { it.state == GengoshimaSentenceEntity.STATE_ANNOTATE && it.tokensJson.isBlank() && it.ja.isNotBlank() }
                    .filter { only == null || it.id in only }
                    .forEach { dao.updateSentence(it.copy(state = GengoshimaSentenceEntity.STATE_TRANSLATED, updatedAt = now)) }
            }
            val editor = mode == Mode.EDITOR
            val translated = if (editor) Translated(0, 0, null) else translateAll(dao, settings, notes, only)
            if (!editor) checkWords(app, dao)
            if (splitOnly) {
                val summary = Summary(translated.count, 0, translated.failed, null, translated.error)
                finish(app, summary)
                notes.done(summary)
                return summary
            }
            val (voiced, failed, renderError) = if (editor) Voiced(0, 0, null) else voiceAll(app, dao, settings, notes, only = only)
            val english = if (editor) Voiced(0, 0, null) else voiceEnglish(app, dao, settings, notes, only)
            // Both voices exist: now the words. A reading the split corrects is voiced once more.
            val corrected = if (editor) 0 else splitVoiced(dao, settings, notes, only)
            if (corrected > 0) {
                log(tr("→ Voicing %1\$s corrected sentences again", corrected))
                voiceAll(app, dao, settings, notes, pass = 2, only = only)
            }
            if (corrected > 0) checkWords(app, dao)
            notes.progress(tr("Tidying the directories"), -1)
            step(K.TIDY, StepState.RUN, tr("Matching the directories to the list"), -1)
            val tidy = runCatching {
                AudioTree.reconcile(dao.islands(), dao.allSentences(), settings, dao::updateIsland, dao::updateSentence)
            }.onFailure {
                rethrowCancel(it)
                AppLogger.warn(TAG, "整理 failed: ${it.message}")
                step(K.TIDY, StepState.FAIL, it.message.orEmpty())
            }.getOrNull()
            tidy?.let {
                step(K.TIDY, StepState.DONE, tr("moved %1\$s · deleted %2\$s", it.moved, it.deleted) + if (it.lost > 0) " · " + tr("gone %1\$s", it.lost) else "")
            }
            // After 整理, so every sentence is at its final path and in its final order.
            step(K.EXPORT, StepState.RUN, tr("Joining"), -1)
            runCatching {
                IslandExport.buildAll(dao.islands(), dao.allSentences(), settings) { name -> step(K.EXPORT, StepState.RUN, tr("Joining — %1\$s", name)) }
            }.onSuccess {
                step(K.EXPORT, StepState.DONE, tr("%1\$s islands · %2\$s rewritten", it.islands, it.rewritten))
                if (it.rewritten > 0) log(tr("✓ For 辞書: %1\$s islands rewritten", it.rewritten))
            }.onFailure {
                rethrowCancel(it)
                step(K.EXPORT, StepState.FAIL, it.message.orEmpty())
                log(tr("✕ For 辞書: %1\$s", it.message))
            }
            if (!editor) askJisho(app, dao, notes)
            // Last: 暗記 takes the sentences at their final text, audio and island.
            val anki = if (settings.ankiSync || mode != Mode.GENERATE) {
                notes.progress(tr("Syncing with 暗記"), -1)
                syncAnki(app, dao, settings, full = mode == Mode.FULL_SYNC, quiet = false)
            } else null
            val summary = Summary(
                translated.count, voiced + english.ok, failed + translated.failed + english.failed, tidy,
                adoptError ?: translated.error ?: renderError ?: english.error ?: anki?.error, anki?.line,
                editorOnly = mode == Mode.EDITOR,
            )
            finish(app, summary)
            notes.done(summary)
            AppLogger.info(TAG, "言語島 generation: ${summary.line()}")
            return summary
        } catch (e: kotlinx.coroutines.CancellationException) {
            val summary = Summary(0, 0, 0, null, trc("islands", "Cancelled"))
            // The step it was in did not finish; the ones after it never began.
            _progress.value = _progress.value?.let { p ->
                p.copy(steps = p.steps.map { if (it.state == StepState.RUN) it.copy(state = StepState.FAIL, detail = trc("islands", "Cancelled")) else it })
            }
            log("■ " + tr("Cancelled — what was finished is kept"))
            finish(app, summary, cancelled = true)
            notes.done(summary)
            return summary
        } catch (e: Exception) {
            val summary = Summary(0, 0, 0, null, e.message ?: e.javaClass.simpleName)
            log("✕ ${summary.error}")
            finish(app, summary)
            notes.done(summary)
            return summary
        } finally {
            _status.value = null
            _working.value = emptySet()
            runCatching { if (wake.isHeld) wake.release() }
            mutex.unlock()
        }
    }

    /**
     * The fresh split checked against 白い熊's terms and 辞書 ([VocabSegment]): a word neither knows is
     * cut into the words 辞書 holds. Silent when the installed 辞書 cannot cut; its failure fails nothing.
     */
    private suspend fun checkWords(app: Context, dao: GengoshimaDao) {
        runCatching { VocabSegment.catchUp(app, dao, force = true) }
            .onSuccess { if (it > 0) log(tr("✓ 辞書: words cut in %1\$s sentences", it)) }
            .onFailure { rethrowCancel(it); AppLogger.warn(TAG, "segment failed: ${it.message}") }
    }

    /**
     * 語彙: ask 白い熊の辞書 about every term it has not been asked about yet ([VocabJisho]). The step
     * exists only in a run that has such terms — it is added to the window here, before 暗記 — and
     * its failure fails nothing else: the terms simply stay without 辞書's part until the next run.
     */
    private suspend fun askJisho(app: Context, dao: GengoshimaDao, notes: Notes) {
        val waiting = VocabJisho.pending(dao).size
        if (waiting == 0) return
        _progress.value = _progress.value?.let { p ->
            val at = p.steps.indexOfFirst { it.key == K.ANKI }.let { if (it < 0) p.steps.size else it }
            p.copy(steps = p.steps.toMutableList().apply { add(at, Step(tr("Ask 辞書 about the terms"), key = K.JISHO)) })
        }
        notes.progress(tr("Asking 辞書 about %1\$s terms", waiting), -1)
        step(K.JISHO, StepState.RUN, "0 / $waiting — " + tr("Waking 辞書"), -1)
        val outcome = runCatching {
            VocabJisho.fetch(app, dao) { done, total -> step(K.JISHO, StepState.RUN, "$done / $total") }
        }.getOrElse { rethrowCancel(it); VocabJisho.Outcome(0, 0, it.message ?: it.toString()) }
        step(K.JISHO, if (outcome.error == null) StepState.DONE else StepState.FAIL, outcome.line)
        log((if (outcome.error == null) "✓" else "✕") + " 辞書: ${outcome.line}")
    }

    /**
     * 単語に分ける, for sentences that were voiced before they had words: Japanese handed in whole
     * (an import, an adoption). The text is 白い熊's and is not touched; Claude only says where the
     * words are and how they read. 語彙 terms stay whole with their imported readings
     * ([VocabReadings]) — asked for in the prompt and enforced on the answer.
     *
     * The step exists only in a run that has such sentences; it is added to the window before 整理.
     * Each split is then held against what 音声 said it read ([heardKana]): a word voiced otherwise
     * than its furigana gets the furigana as an override, and the number of sentences so corrected
     * is returned, for the caller to voice them once more.
     */
    private suspend fun splitVoiced(dao: GengoshimaDao, s: GengoshimaSettings, notes: Notes, only: Set<Long>?): Int {
        val waiting = dao.allSentences().filter {
            it.ja.isNotBlank() && it.tokensJson.isBlank() && (only == null || it.id in only) &&
                (it.state == GengoshimaSentenceEntity.STATE_READY || it.state == GengoshimaSentenceEntity.STATE_TRANSLATED ||
                    it.state == GengoshimaSentenceEntity.STATE_ERROR)
        }
        if (waiting.isEmpty()) return 0
        _progress.value = _progress.value?.let { p ->
            val at = p.steps.indexOfFirst { it.key == K.TIDY }.let { if (it < 0) p.steps.size else it }
            p.copy(steps = p.steps.toMutableList().apply { add(at, Step(tr("Split into words"), key = K.SPLIT)) })
        }
        log(tr("→ Claude: splitting %1\$s sentences into words", waiting.size))
        val vocab = dao.allVocab()
        var before = 0
        var done = 0
        var failed = 0
        var corrected = 0
        var error: String? = null
        step(K.SPLIT, StepState.RUN, "0 / ${waiting.size}", 0)
        // By island, so each call carries that island's own terms first.
        for (chunk in waiting.groupBy { it.islandId }.values.flatMap { it.chunked(CHUNK) }) {
            val known = VocabReadings.known(vocab, chunk.first().islandId)
            runCatching {
                Translator.annotate(chunk, s, VocabReadings.promptLines(known, chunk.map { it.ja })) { live ->
                    val (n, last) = Translator.completed(live.text)
                    val overall = before + n.coerceAtMost(chunk.size)
                    step(K.SPLIT, StepState.RUN, "$overall / ${waiting.size}" + (last?.let { "\n$it" } ?: ""), overall * 100 / waiting.size)
                    notes.progress(tr("Splitting into words %1\$s / %2\$s", overall, waiting.size), overall * 100 / waiting.size)
                }
            }.onSuccess { map ->
                val now = System.currentTimeMillis()
                chunk.forEach { was ->
                    // Read again: the voices ran before this, and the row may have changed since.
                    val sentence = dao.sentence(was.id) ?: return@forEach
                    var tokens = VocabReadings.enforce(sentence.ja, map[was.id].orEmpty(), known)
                    if (tokens.isEmpty()) { failed++; return@forEach }
                    heardKana[sentence.id]?.let { kana ->
                        val check = ReadingCheck.fix(tokens, kana)
                        check.fixed.forEach { log("  " + tr("reading of %1\$s: furigana %2\$s · voice %3\$s", it.surface, it.furigana, it.voice)) }
                        check.stuck.forEach { log("  ✕ " + tr("reading of %1\$s: furigana %2\$s · voice %3\$s", it.surface, it.furigana, it.voice) + " — " + tr("cannot be fixed")) }
                        tokens = check.tokens
                        if (check.revoice) corrected++
                    }
                    dao.updateSentence(sentence.copy(tokensJson = Translator.tokensJson(tokens), wordsEdited = false, updatedAt = now))
                    done++
                }
                before += chunk.size
                log(tr("✓ Words: %1\$s / %2\$s sentences", before, waiting.size))
            }.onFailure { e ->
                rethrowCancel(e)
                before += chunk.size
                failed += chunk.size
                error = e.message
                log(tr("✕ Words: %1\$s", e.message))
            }
        }
        step(K.SPLIT, if (failed == 0) StepState.DONE else StepState.FAIL, "$done / ${waiting.size}" + if (failed > 0) " — " + tr("%1\$s failed: %2\$s", failed, error) else "", 100)
        return corrected
    }

    /** The last finished run's summary, for a caller that waited on [progress]. */
    @Volatile
    var lastSummary: Summary? = null
        private set

    private fun finish(app: Context, summary: Summary, cancelled: Boolean = false) {
        lastSummary = summary
        val ok = summary.error == null && summary.failed == 0
        _progress.value = _progress.value?.copy(
            running = false,
            ok = ok,
            result = when {
                cancelled -> tr("Cancelled — what was finished is kept")
                ok -> tr("Done — %1\$s", summary.line())
                else -> tr("Some things did not finish — %1\$s", summary.line())
            },
            percent = 100,
            finishedAt = System.currentTimeMillis(),
        )
        _progress.value?.let { saveReport(app, it) }
    }

    private data class Translated(val count: Int, val failed: Int, val error: String?)

    /** Every island with an untranslated sentence gets one call; the answer is saved at once. */
    /**
     * Sentences per Claude call. An island can hold a hundred; one call for all of them is minutes
     * of silence and a single failure that loses the lot, so it goes in chunks — each chunk carries
     * everything already translated as context, so the monologue still reads as one.
     */
    private const val CHUNK = 20

    /**
     * Every island with an untranslated sentence is sent in chunks; each answer is saved at once.
     *
     * Streamed, and reported as it streams (白い熊, 2026-09-30: "we need to see how far along we
     * are"): while Claude is still deciding, the window shows its thinking summary and the seconds
     * spent; once it writes, the count moves sentence by sentence with the line just written.
     */
    private suspend fun translateAll(dao: GengoshimaDao, s: GengoshimaSettings, notes: Notes, only: Set<Long>? = null): Translated {
        var count = 0
        var failed = 0
        var error: String? = null
        val inScope = { row: GengoshimaSentenceEntity -> only == null || row.id in only }
        val islands = dao.islands()
        val waiting = islands.associate { i -> i.id to dao.sentences(i.id).count { it.state == GengoshimaSentenceEntity.STATE_NEW && !it.jaEdited && inScope(it) } }
        val total = waiting.values.sum()
        val anyEdited = dao.allSentences().any { it.state == GengoshimaSentenceEntity.STATE_ANNOTATE && inScope(it) }
        if (total == 0 && !anyEdited) {
            step(K.TRANSLATE, StepState.SKIP, tr("Nothing to translate"))
            return Translated(0, 0, null)
        }
        if (s.apiKey.isBlank()) {
            val why = tr("No API key — set %Gengoshima_ApiKey in 日本語の設定 and run it again")
            step(K.TRANSLATE, StepState.FAIL, why)
            log("✕ $why")
            return Translated(0, total, why)
        }
        step(K.TRANSLATE, StepState.RUN, "0 / $total", 0)
        for (islandRow in islands) {
            if (total == 0) break
            var island = islandRow
            // An island made before the Japanese-topic rule: its Japanese topic is its name, not Claude's.
            if (island.nameJa.isBlank()) {
                GengoshimaLanguage.islandNameFromTopic(island.nameEn).takeIf { it.isNotEmpty() }?.let {
                    island = island.copy(nameJa = it)
                    dao.updateIsland(island)
                }
            }
            val chunks = dao.sentences(island.id)
                .filter { it.state == GengoshimaSentenceEntity.STATE_NEW && !it.jaEdited && inScope(it) }
                .chunked(CHUNK)
            for ((k, pending) in chunks.withIndex()) {
                val all = dao.sentences(island.id) // fresh: the previous chunk's Japanese is context now
                val name = island.nameJa.ifBlank { island.nameEn }
                val part = if (chunks.size > 1) " (${k + 1}/${chunks.size})" else ""
                notes.progress(tr("Translating %1\$s / %2\$s — %3\$s", count, total, name), count * 100 / total)
                log(tr("→ Claude: %1\$s — %2\$s sentences", "$name$part", pending.size))
                val started = System.currentTimeMillis()
                var shown = 0
                val answer = runCatching {
                    Translator.translate(island, all, pending, s) { live ->
                        val secs = (System.currentTimeMillis() - started) / 1000
                        val (done, last) = Translator.completed(live.text)
                        val detail = if (live.phase == "thinking") {
                            val thought = live.thinking.trim().lineSequence().lastOrNull { it.isNotBlank() }?.take(140)
                            tr("%1\$s — thinking… %2\$s s", "$name$part", secs) + (thought?.let { "\n💭 $it" } ?: "")
                        } else {
                            tr("%1\$s — writing %2\$s / %3\$s · %4\$s s", "$name$part", done, pending.size, secs) +
                                (last?.let { "\n$it" } ?: "")
                        }
                        val overall = count + done.coerceAtMost(pending.size)
                        step(K.TRANSLATE, StepState.RUN, "$overall / $total · $detail", overall * 100 / total)
                        // Each finished line into the log as it lands — the "CLI output".
                        if (done > shown && last != null) {
                            shown = done
                            log("  ${count + done}/$total  $last")
                        }
                        notes.progress(tr("Translating %1\$s / %2\$s — %3\$s", overall, total, name), overall * 100 / total)
                    }
                }.getOrElse { e ->
                    rethrowCancel(e)
                    failed += pending.size
                    error = e.message
                    val now = System.currentTimeMillis()
                    pending.forEach { dao.updateSentence(it.copy(error = "訳: ${e.message}".take(300), updatedAt = now)) }
                    log("✕ $name$part: ${e.message}")
                    continue
                }
                if (island.nameJa.isBlank() && answer.island_name_ja.isNotBlank()) {
                    island = island.copy(nameJa = answer.island_name_ja.trim())
                    dao.updateIsland(island)
                }
                val byId = answer.sentences.associateBy { it.id }
                val now = System.currentTimeMillis()
                for (sentence in pending) {
                    val line = byId[sentence.id]
                    if (line == null || line.ja.isBlank()) {
                        failed++
                        dao.updateSentence(sentence.copy(error = "訳: missing from Claude's answer", updatedAt = now))
                        continue
                    }
                    val (ja, tokens) = Translator.closeSpaces(line.ja.trim(), line.tokens)
                    dao.updateSentence(
                        sentence.copy(
                            ja = ja,
                            tokensJson = Translator.tokensJson(tokens),
                            wordsEdited = false,
                            state = GengoshimaSentenceEntity.STATE_TRANSLATED,
                            error = "",
                            updatedAt = now,
                        ),
                    )
                    count++
                }
                val secs = (System.currentTimeMillis() - started) / 1000
                log(tr("✓ %1\$s: %2\$s sentences · %3\$s s", "${island.nameJa.ifBlank { island.nameEn }}$part", pending.size, secs))
            }
        }
        // Hand-edited Japanese: split into words again (the text itself is kept exactly).
        val edited = dao.allSentences().filter { it.state == GengoshimaSentenceEntity.STATE_ANNOTATE && inScope(it) }
        if (edited.isNotEmpty()) {
            log(tr("→ Claude: splitting %1\$s hand-edited sentences into words", edited.size))
            var before = 0
            val vocab = dao.allVocab()
            for (chunk in edited.chunked(CHUNK)) runCatching {
                val fixed = VocabReadings.promptLines(VocabReadings.known(vocab, chunk.first().islandId), chunk.map { it.ja })
                Translator.annotate(chunk, s, fixed) { live ->
                    val (done, last) = Translator.completed(live.text)
                    val overall = before + done.coerceAtMost(chunk.size)
                    step(K.TRANSLATE, StepState.RUN, tr("Hand-edited %1\$s / %2\$s", overall, edited.size) + (last?.let { "\n$it" } ?: ""), overall * 100 / edited.size)
                    notes.progress(tr("Splitting into words %1\$s / %2\$s", overall, edited.size), overall * 100 / edited.size)
                }
            }.onSuccess { map ->
                before += chunk.size
                val now = System.currentTimeMillis()
                chunk.forEach { sentence ->
                    map[sentence.id]?.let { split ->
                        val tokens = VocabReadings.enforce(sentence.ja, split, VocabReadings.known(vocab, sentence.islandId))
                        dao.updateSentence(
                            sentence.copy(
                                tokensJson = Translator.tokensJson(tokens),
                                wordsEdited = false,
                                state = GengoshimaSentenceEntity.STATE_TRANSLATED,
                                error = "",
                                updatedAt = now,
                            ),
                        )
                        count++
                    }
                }
                log(tr("✓ Hand-edited: %1\$s / %2\$s sentences", before, edited.size))
            }.onFailure { e ->
                rethrowCancel(e)
                before += chunk.size
                failed += chunk.size
                error = e.message
                log(tr("✕ Hand-edited: %1\$s", e.message))
            }
        }
        step(K.TRANSLATE,
            if (failed == 0) StepState.DONE else StepState.FAIL,
            "$count / ${total + edited.size}" + if (failed > 0) " — " + tr("%1\$s failed: %2\$s", failed, error) else "",
            100,
        )
        return Translated(count, failed, error)
    }

    fun audioHash(text: String, s: GengoshimaSettings): String =
        MessageDigest.getInstance("SHA-1").digest("$text|${s.voiceKey}".toByteArray())
            .joinToString("") { "%02x".format(it) }

    private data class Voiced(val ok: Int, val failed: Int, val error: String?)

    /**
     * Every translated sentence whose file is missing, or says something else than it should (the
     * text, a reading or the voice changed), goes to 音声 in ONE batch, in island order.
     *
     * Each file that comes back is held against its furigana ([ReadingCheck]) by the reading 音声
     * says it used. A word VOICEVOX read otherwise is given its furigana as an override, and every
     * sentence so corrected is voiced once more in a second [pass]; what still disagrees after that
     * is only logged, never looped on.
     */
    private suspend fun voiceAll(
        app: Context, dao: GengoshimaDao, s: GengoshimaSettings, notes: Notes, pass: Int = 1, only: Set<Long>? = null,
    ): Voiced {
        val islands = dao.islands().associateBy { it.id }
        data class Job(val sentence: GengoshimaSentenceEntity, val text: String, val hash: String, val file: File)
        val jobs = dao.allSentences().filter { only == null || it.id in only }.mapNotNull { sentence ->
            if (sentence.ja.isBlank()) return@mapNotNull null
            if (sentence.state != GengoshimaSentenceEntity.STATE_TRANSLATED &&
                sentence.state != GengoshimaSentenceEntity.STATE_READY &&
                sentence.state != GengoshimaSentenceEntity.STATE_ERROR
            ) return@mapNotNull null
            val island = islands[sentence.islandId] ?: return@mapNotNull null
            val text = Translator.speechText(sentence.ja, sentence.tokensJson)
            val hash = audioHash(text, s)
            val fresh = sentence.audioHash == hash && sentence.audioPath.isNotEmpty() && File(sentence.audioPath).exists()
            if (fresh) {
                if (sentence.state != GengoshimaSentenceEntity.STATE_READY) {
                    dao.updateSentence(sentence.copy(state = GengoshimaSentenceEntity.STATE_READY, error = ""))
                }
                return@mapNotNull null
            }
            Job(sentence, text, hash, AudioTree.sentenceFile(island, sentence, s))
        }
        if (jobs.isEmpty()) {
            step(K.VOICE, StepState.SKIP, tr("Nothing to voice"))
            return Voiced(0, 0, null)
        }
        notes.progress(tr("Voicing %1\$s / %2\$s", 0, jobs.size), 0)
        step(K.VOICE, StepState.RUN, tr("Waking 白い熊 音声") + " — 0 / ${jobs.size}", 0)
        log(tr("音声: %1\$s sentences…", jobs.size))
        grantTempAllowance(OnseRender.PACKAGE, (120L + jobs.size * 30L) * 1000L)?.let { AppLogger.info(TAG, it) }
        val byId = jobs.associateBy { it.sentence.id.toString() }
        var ok = 0
        var failed = 0
        var revoice = 0
        // What the window says between replies. 音声 answers once per FINISHED file, so without a
        // ticker the line would sit still for the whole of each synthesis — and the first one also
        // loads the voice (白い熊, 2026-09-30: step 2 needs to show how far along it is too).
        val renderStart = System.currentTimeMillis()
        var sent = false
        var done = 0
        var firstAt: Long? = null
        var lastAt = renderStart
        fun voiceDetail(): String {
            val now = System.currentTimeMillis()
            val total = jobs.size
            if (done == 0) {
                val secs = (now - renderStart) / 1000
                return if (!sent) tr("Waking 白い熊 音声") + " · " + tr("%1\$s s", secs)
                else tr("Loading the voice, making 1 / %1\$s · %2\$s s", total, secs) + "\n${jobs[0].sentence.ja}"
            }
            if (done >= total) return "$done / $total"
            // Per-file pace from the files after the first, which alone carries the model load.
            val each = firstAt?.let { f -> if (done >= 2) (lastAt - f) / (done - 1) else (lastAt - renderStart) / done }
                ?: 0L
            val eta = each * (total - done) / 1000
            val since = (now - lastAt) / 1000
            return tr("Making %1\$s / %2\$s · %3\$s s", done + 1, total, since) +
                (if (eta > 0) " · " + tr("about %1\$s s left", eta) else "") +
                "\n${jobs[done].sentence.ja}"
        }
        val result = kotlinx.coroutines.coroutineScope {
            val ticker = launch {
                while (true) {
                    step(K.VOICE, StepState.RUN, voiceDetail())
                    kotlinx.coroutines.delay(1_000)
                }
            }
            try {
                OnseRender.render(
                    context = app,
                    items = jobs.map { OnseRender.Item(it.sentence.id.toString(), it.text, it.file.absolutePath) },
                    batchDir = File(s.dir),
                    voice = OnseRender.Voice(
                        speaker = s.speaker,
                        speed = s.speed,
                        pitch = s.pitch,
                        intonation = s.intonation,
                        gapPre = "0",
                        gapPost = s.gap,
                        bitrateKbps = s.bitrateKbps,
                    ),
                    onSent = {
                        sent = true
                        log(tr("→ 白い熊 音声: %1\$s sentences", jobs.size))
                        step(K.VOICE, StepState.RUN, voiceDetail())
                    },
                ) { reply ->
                    val job = byId[reply.id] ?: return@render
                    val now = System.currentTimeMillis()
                    val took = (now - lastAt) / 100 / 10.0
                    if (reply.ok) {
                        ok++
                        reply.kana?.let { heardKana[job.sentence.id] = it }
                        // Does the audio say what the furigana says? A corrected sentence keeps this
                        // file for now; its new override makes it stale, so the second pass re-voices it.
                        val check = reply.kana?.let { ReadingCheck.fix(Translator.tokens(job.sentence.tokensJson), it) }
                        check?.fixed?.forEach { log("  " + tr("reading of %1\$s: furigana %2\$s · voice %3\$s", it.surface, it.furigana, it.voice)) }
                        check?.stuck?.forEach { log("  ✕ " + tr("reading of %1\$s: furigana %2\$s · voice %3\$s", it.surface, it.furigana, it.voice) + " — " + tr("cannot be fixed")) }
                        if (check?.revoice == true) revoice++
                        // A re-voice replaces the old file atomically at the NEW path; if the
                        // sentence's name changed, the old file is now a stray that 整理 removes.
                        dao.updateSentence(
                            job.sentence.copy(
                                state = GengoshimaSentenceEntity.STATE_READY,
                                audioPath = reply.outPath,
                                audioHash = job.hash,
                                durationMs = reply.durationMs,
                                error = "",
                                updatedAt = now,
                                tokensJson = if (check != null && check.fixed.isNotEmpty()) Translator.tokensJson(check.tokens) else job.sentence.tokensJson,
                            ),
                        )
                        log("  ♪ ${reply.index}/${reply.total}  " + tr("%1\$s s of audio · made in %2\$s s", reply.durationMs / 100 / 10.0, took) + "  ${job.sentence.ja}")
                    } else {
                        failed++
                        dao.updateSentence(
                            job.sentence.copy(
                                state = GengoshimaSentenceEntity.STATE_ERROR,
                                error = "音声: ${reply.error.orEmpty()}".take(300),
                                updatedAt = now,
                            ),
                        )
                        log("✕ ${reply.index}/${reply.total}  ${job.sentence.ja}: ${reply.error}")
                    }
                    done = reply.index
                    if (firstAt == null) firstAt = now
                    lastAt = now
                    val pct = reply.index * 100 / reply.total.coerceAtLeast(1)
                    notes.progress(tr("Voicing %1\$s / %2\$s", reply.index, reply.total), pct)
                    step(K.VOICE, StepState.RUN, voiceDetail(), pct)
                }
            } finally {
                ticker.cancel()
            }
        }
        if (!result.ok && OnseWarning.needsAttention(result.result)) OnseWarning.post(app, result.result)
        step(K.VOICE,
            if (result.ok && ok == jobs.size) StepState.DONE else StepState.FAIL,
            "$ok / ${jobs.size}" + if (result.ok) "" else " — ${result.result.removePrefix("ERROR:")}",
            100,
        )
        log(if (result.ok) "✓ 音声 $ok / ${jobs.size}" else "✕ 音声: ${result.result.removePrefix("ERROR:")}")
        // Anything not answered OK failed — including items a cancelled or refused batch never reached.
        val error = if (result.ok) null else result.result.removePrefix("ERROR:")
        if (revoice > 0 && pass == 1) {
            log(tr("→ Voicing %1\$s corrected sentences again", revoice))
            val again = voiceAll(app, dao, s, notes, pass = 2, only = only)
            return Voiced(ok, (jobs.size - ok) + again.failed, error ?: again.error)
        }
        return Voiced(ok, jobs.size - ok, error)
    }

    /**
     * The source reading of every sentence (addendum C1, 2026-10-01): a second file beside the
     * Japanese, for 暗記's Production cards and the player's source-first Recall. An English sentence
     * is read by 音声's Kokoro voice, a Czech one by its Czech voice (contract revision 2026-10-11) —
     * one batch per language, never an English voice reading Czech.
     *
     * Asked of 音声 first (PING): without a language's model every sentence of it would fail one by
     * one, so that language is skipped instead, saying why — a 音声 that predates Czech answers no
     * `cs_installed` and its Czech sentences simply wait, unvoiced, for the next run. Kokoro is about
     * twice as slow as real time on the phone (measured: first file ~10 s with the model load, then
     * 5–8 s each), so this step is the long one; the window shows each file as it lands.
     */
    private suspend fun voiceEnglish(app: Context, dao: GengoshimaDao, s: GengoshimaSettings, notes: Notes, only: Set<Long>? = null): Voiced {
        val islands = dao.islands().associateBy { it.id }
        data class Job(val sentence: GengoshimaSentenceEntity, val lang: String, val hash: String, val file: File)
        val jobs = dao.allSentences().filter { only == null || it.id in only }.mapNotNull { sentence ->
            if (sentence.en.isBlank() || sentence.state != GengoshimaSentenceEntity.STATE_READY) return@mapNotNull null
            val island = islands[sentence.islandId] ?: return@mapNotNull null
            val lang = GengoshimaLanguage.normalize(sentence.language)
            val hash = enAudioHash(EnglishSpeech.text(sentence.en, lang), s, lang)
            if (sentence.enAudioHash == hash && sentence.enAudioPath.isNotEmpty() && File(sentence.enAudioPath).exists()) return@mapNotNull null
            Job(sentence, lang, hash, AudioTree.sentenceEnFile(island, sentence, s))
        }
        if (jobs.isEmpty()) {
            step(K.ENGLISH, StepState.SKIP, tr("Nothing to voice"))
            return Voiced(0, 0, null)
        }
        step(K.ENGLISH, StepState.RUN, tr("Asking 白い熊 音声 for its voices"), 0)
        val pong = OnseRender.ping(app)
        if (pong == null) {
            step(K.ENGLISH, StepState.SKIP, tr("Source skipped — 白い熊 音声 did not answer"))
            log("– " + tr("Source skipped — 白い熊 音声 did not answer"))
            return Voiced(0, 0, null)
        }
        val skipped = ArrayList<String>()
        val batches = jobs.groupBy { it.lang }.filter { (lang, list) ->
            val installed = if (lang == GengoshimaLanguage.CS) pong.csCanSpeak(s.csVoice) else pong.enInstalled
            if (!installed) {
                val why = if (lang == GengoshimaLanguage.CS) {
                    tr("Czech voice %1\$s is not installed in 白い熊 音声 (main screen → Czech voices → ⤓) — %2\$s sentences wait", s.csVoice.ifBlank { pong.csDefault }, list.size)
                } else {
                    tr("The English model is not installed in 白い熊 音声 (main screen → English voices → ⤓)")
                }
                skipped += "${languageLabel(lang)}: $why"
                log("– ${languageLabel(lang)}: $why")
            }
            installed
        }
        val todo = batches.values.flatten()
        if (todo.isEmpty()) {
            step(K.ENGLISH, StepState.SKIP, tr("Source skipped — %1\$s", skipped.joinToString("; ")))
            return Voiced(0, 0, null)
        }
        grantTempAllowance(OnseRender.PACKAGE, (120L + todo.size * 15L) * 1000L)?.let { AppLogger.info(TAG, it) }
        var ok = 0
        var done = 0
        val errors = ArrayList<String>()
        val start = System.currentTimeMillis()
        for ((lang, list) in batches) {
            val cs = lang == GengoshimaLanguage.CS
            val name = languageLabel(lang)
            log(tr("→ 白い熊 音声 (%1\$s): %2\$s sentences", "$name ${if (cs) s.csVoice.ifBlank { pong.csDefault } else s.enVoice}", list.size))
            val byId = list.associateBy { it.sentence.id.toString() }
            val before = done
            val result = OnseRender.render(
                context = app,
                items = list.map { OnseRender.Item(it.sentence.id.toString(), EnglishSpeech.text(it.sentence.en, lang), it.file.absolutePath) },
                batchDir = File(s.dir),
                voice = if (cs) {
                    OnseRender.Voice(lang = GengoshimaLanguage.CS, csVoice = s.csVoice.ifBlank { null }, speed = s.csSpeed, bitrateKbps = s.bitrateKbps)
                } else {
                    OnseRender.Voice(lang = GengoshimaLanguage.EN, enVoice = s.enVoice, speed = s.enSpeed, bitrateKbps = s.bitrateKbps)
                },
                onSent = { step(K.ENGLISH, StepState.RUN, tr("Loading the %1\$s voice, making the first sentence", name) + "\n${list[0].sentence.en}") },
            ) { reply ->
                val job = byId[reply.id] ?: return@render
                // Re-read: the Japanese step may have just written this row.
                val row = dao.sentence(job.sentence.id) ?: return@render
                if (reply.ok) {
                    ok++
                    dao.updateSentence(row.copy(enAudioPath = reply.outPath, enAudioHash = job.hash, enDurationMs = reply.durationMs))
                    log("  ♪ $lang ${reply.index}/${reply.total}  " + tr("%1\$s s", reply.durationMs / 100 / 10.0) + "  ${job.sentence.en}")
                } else {
                    log("✕ $lang ${reply.index}/${reply.total}  ${job.sentence.en}: ${reply.error}")
                }
                done = before + reply.index
                val pct = done * 100 / todo.size.coerceAtLeast(1)
                val each = (System.currentTimeMillis() - start) / done.coerceAtLeast(1)
                val eta = each * (todo.size - done) / 1000
                val next = list.getOrNull(reply.index)?.sentence?.en
                notes.progress(tr("Source voice %1\$s / %2\$s", done, todo.size), pct)
                step(K.ENGLISH, StepState.RUN, "$done / ${todo.size}" + (if (eta > 0) " · " + tr("about %1\$s s left", eta) else "") + (next?.let { "\n$it" } ?: ""), pct)
            }
            done = before + list.size
            if (!result.ok) {
                if (OnseWarning.needsAttention(result.result)) OnseWarning.post(app, result.result)
                errors += "$name: " + result.result.removePrefix("ERROR:")
            }
        }
        val clean = errors.isEmpty() && ok == todo.size
        step(K.ENGLISH, if (clean) StepState.DONE else StepState.FAIL,
            "$ok / ${todo.size}" + (if (errors.isEmpty()) "" else " — " + errors.joinToString("; ")) +
                (if (skipped.isEmpty()) "" else "\n" + skipped.joinToString("\n")), 100)
        return Voiced(ok, todo.size - ok, errors.takeIf { it.isNotEmpty() }?.joinToString("; "))
    }

    /** One 暗記 sync's outcome: [line] for the summary, [error] when it did not go through. */
    data class AnkiOutcome(val line: String?, val error: String?)

    private const val ANKI_PREFS = "gengoshima_anki"
    private const val ANKI_NAMES = "island_names"

    private fun lastIslandNames(app: Context): Map<String, String> =
        app.getSharedPreferences(ANKI_PREFS, Context.MODE_PRIVATE).getString(ANKI_NAMES, null)
            ?.lines()?.filter { '\t' in it }?.associate { it.substringBefore('\t') to it.substringAfter('\t') }
            .orEmpty()

    private fun rememberIslandNames(app: Context, names: Map<String, String>) {
        app.getSharedPreferences(ANKI_PREFS, Context.MODE_PRIVATE).edit()
            .putString(ANKI_NAMES, names.entries.joinToString("\n") { "${it.key}\t${it.value}" })
            .apply()
    }

    /**
     * Send 暗記 what changed (`delta`) or everything (`full`), and record what it took.
     *
     * Nothing to send is not a sync: the step says so and 暗記 is never woken for it. A sentence 暗記
     * could not apply keeps its old hash, so the next sync sends it again; its reason is logged. The
     * tombstones go only on an `OK` — `ERROR:` means 暗記 changed nothing. [quiet] is the editor's
     * after-close sync: no step, no log, no notification.
     */
    private suspend fun syncAnki(app: Context, dao: GengoshimaDao, s: GengoshimaSettings, full: Boolean, quiet: Boolean): AnkiOutcome? {
        fun show(state: StepState, detail: String, pct: Int? = null) { if (!quiet) step(K.ANKI, state, detail, pct) }
        if (!AnkiIslands.installed(app)) {
            show(StepState.SKIP, tr("白い熊 暗記 is not installed"))
            return null
        }
        val islands = dao.islands()
        val plan = AnkiIslands.plan(full, s, islands, dao.allSentences(), dao.tombstones(), lastIslandNames(app))
        if (plan.empty && !full) {
            show(StepState.SKIP, tr("Nothing changed"))
            return null
        }
        show(StepState.RUN, tr("Packing %1\$s sentences", plan.sentences), -1)
        val zip = File(app.cacheDir, "gengoshima-anki-sync.zip")
        return try {
            withContext(Dispatchers.IO) { AnkiIslands.writeZip(plan, zip) }
            grantTempAllowance(AnkiIslands.PACKAGE, 11L * 60 * 1000)?.let { AppLogger.info(TAG, it) }
            if (!quiet) log(tr("→ 白い熊 暗記 (%1\$s): %2\$s sentences", if (full) "full" else "delta", plan.sentences) +
                (if (plan.tombstones.isNotEmpty()) " · " + tr("deleted %1\$s", plan.tombstones.size) else "") + " · ${zip.length() / 1024} KB")
            show(StepState.RUN, tr("Handing %1\$s sentences over to 白い熊 暗記", plan.sentences), -1)
            val reply = AnkiIslands.sync(app, zip) { done, total ->
                if (total > 0) show(StepState.RUN, tr("%1\$s / %2\$s sentences", done, total), done * 100 / total)
            }
            if (!reply.ok) {
                val why = reply.result.removePrefix("ERROR:")
                show(StepState.FAIL, why)
                if (!quiet) log("✕ 暗記: $why")
                return AnkiOutcome(null, "暗記: $why")
            }
            val missed = reply.errors.map { it.first }.toSet()
            val bySid = plan.sent.keys
            for (id in bySid) {
                val row = dao.sentence(id) ?: continue
                if (row.uuid in missed) continue
                // Only if it still says what was sent — an edit made meanwhile goes next time.
                val island = dao.island(row.islandId) ?: continue
                val hash = AnkiIslands.ankiHash(row, island)
                if (hash == plan.sent[id]) dao.updateSentence(row.copy(ankiHash = hash))
            }
            if (plan.tombstones.isNotEmpty()) dao.clearTombstones(plan.tombstones)
            rememberIslandNames(app, plan.islandNames)
            val (added, updated, moved, deleted) = (reply.result.removePrefix("OK:").split("|") + List(4) { "0" }).take(4)
            val line = tr("added %1\$s · updated %2\$s · moved %3\$s · deleted %4\$s", added, updated, moved, deleted) +
                if (missed.isNotEmpty()) " · " + tr("not taken %1\$s", missed.size) else ""
            if (!quiet) {
                log("✓ 暗記: $line")
                val text = dao.allSentences().associateBy { it.uuid }
                reply.errors.forEach { (uuid, why) -> log("  ✕ ${text[uuid]?.en ?: uuid}: $why") }
            }
            show(if (missed.isEmpty()) StepState.DONE else StepState.FAIL, line, 100)
            AnkiOutcome(line, if (missed.isEmpty()) null else tr("暗記: %1\$s sentences were not taken", missed.size))
        } catch (e: Exception) {
            rethrowCancel(e)
            show(StepState.FAIL, e.message.orEmpty())
            AnkiOutcome(null, "暗記: ${e.message}")
        } finally {
            zip.delete()
        }
    }

    /**
     * Text taken from 暗記 that still holds an HTML character reference — the import before +023
     * resolved `&#39;` but not `&#x27;`, so 20 sentences read "I&#x27;m". Resolved in place: the
     * sentence stays as it is otherwise (no re-translation), its English is re-voiced because its
     * words changed, and 暗記 gets the corrected note. Only adopted sentences (with a note id) are
     * touched — something 白い熊 typed is never rewritten — and a fixed one never matches again.
     */
    private suspend fun repairImportedText(dao: GengoshimaDao) {
        val now = System.currentTimeMillis()
        var fixed = 0
        for (row in dao.allSentences()) {
            if (row.ankiNid == null || !(AnkiIslands.hasEntity(row.en) || AnkiIslands.hasEntity(row.ja))) continue
            val en = AnkiIslands.plain(row.en)
            val ja = AnkiIslands.plain(row.ja)
            if (en == row.en && ja == row.ja) continue
            // The Japanese recording says the Japanese: only if THAT changed must it be voiced again.
            val reVoice = ja != row.ja
            dao.updateSentence(
                row.copy(
                    en = en, ja = ja, updatedAt = now,
                    state = if (reVoice) GengoshimaSentenceEntity.STATE_ANNOTATE else row.state,
                    wordsEdited = row.wordsEdited && !reVoice,
                ),
            )
            log("  ✎ $en")
            fixed++
        }
        if (fixed > 0) log(tr("✓ Fixed the escaped characters in %1\$s imported sentences", fixed))
    }

    /**
     * 「暗記から取り込む」: the hand-made deck becomes 言語島 islands, once.
     *
     * Each `Language Islands` note becomes a sentence — its English and Japanese exactly as written
     * there, in note-id order, filed under the island its recognition card's deck names. The
     * Japanese is kept as 白い熊's own (`jaEdited`), so it is only split into words, never
     * re-translated; both recordings are made fresh by the steps that follow. Each sentence keeps
     * the note's id, and the sync at the end of the run hands it back in `adopt`, so 暗記 takes over
     * the existing note — cards, scheduling and review history intact.
     *
     * Running it twice adds nothing: a note already adopted, or a sentence already saying the same
     * thing, is left alone. A note that cannot be taken is listed, never guessed at.
     */
    private suspend fun adoptFromAnki(app: Context, dao: GengoshimaDao, s: GengoshimaSettings, notes: Notes): String? {
        step(K.ADOPT, StepState.RUN, tr("Asking 白い熊 暗記 for its notes"), -1)
        notes.progress(tr("Reading 暗記"), -1)
        if (!AnkiIslands.installed(app)) {
            step(K.ADOPT, StepState.FAIL, tr("白い熊 暗記 is not installed"))
            return tr("白い熊 暗記 is not installed")
        }
        grantTempAllowance(AnkiIslands.PACKAGE, 3L * 60 * 1000)?.let { AppLogger.info(TAG, it) }
        val file = File(app.cacheDir, "gengoshima-anki-list.json")
        try {
            val reply = AnkiIslands.list(app, file)
            if (!reply.ok) {
                val why = reply.result.removePrefix("ERROR:")
                step(K.ADOPT, StepState.FAIL, why)
                log("✕ 暗記: $why")
                return "暗記: $why"
            }
            val listed = withContext(Dispatchers.IO) { AnkiIslands.parseList(file.readText()) }
            log(tr("← 暗記: %1\$s sentences", listed.size))
            val islands = dao.islands().toMutableList()
            val byName = HashMap<String, GengoshimaIslandEntity>()
            islands.forEach { i -> listOf(i.nameJa, i.nameEn).filter { it.isNotBlank() }.forEach { byName.putIfAbsent(it.trim(), i) } }
            val existing = dao.allSentences()
            val byNid = existing.mapNotNull { r -> r.ankiNid?.let { it to r } }.toMap()
            val byText = existing.associateBy { it.en.trim() to it.ja.trim() }
            var newIslands = 0
            var added = 0
            var already = 0
            val misses = ArrayList<String>()
            val now = System.currentTimeMillis()
            for (note in listed) {
                if (note.english.isBlank() || note.japanese.isBlank()) {
                    misses += tr("nid %1\$s: an empty field — 「%2\$s」", note.nid, note.english.ifBlank { note.japanese })
                    continue
                }
                val same = byNid[note.nid] ?: byText[note.english to note.japanese]
                if (same != null) {
                    if (same.ankiNid == null && same.ankiHash.isEmpty()) dao.updateSentence(same.copy(ankiNid = note.nid))
                    already++
                    continue
                }
                val leaf = AnkiIslands.islandOf(note, s)
                val island = byName.getOrPut(leaf) {
                    val pos = dao.lastIslandPosition() + 1
                    val row = GengoshimaIslandEntity(position = pos, nameEn = leaf, nameJa = leaf, createdAt = now)
                    newIslands++
                    log("  + " + tr("island %1\$s", leaf))
                    row.copy(id = dao.insertIsland(row))
                }
                dao.insertSentence(
                    GengoshimaSentenceEntity(
                        islandId = island.id,
                        position = dao.lastSentencePosition(island.id) + 1,
                        en = note.english,
                        ja = note.japanese,
                        state = GengoshimaSentenceEntity.STATE_ANNOTATE,
                        jaEdited = true,
                        ankiNid = note.nid,
                        createdAt = now,
                        updatedAt = now,
                    ),
                )
                added++
            }
            misses.forEach { log("  ✕ $it") }
            val line = tr("islands +%1\$s · sentences +%2\$s", newIslands, added) + (if (already > 0) " · " + tr("already there %1\$s", already) else "") +
                if (misses.isNotEmpty()) " · " + tr("not taken %1\$s", misses.size) else ""
            log(tr("✓ Taken in: %1\$s", line))
            step(K.ADOPT, if (misses.isEmpty()) StepState.DONE else StepState.FAIL, line, 100)
            return if (misses.isEmpty()) null else tr("%1\$s notes could not be taken in", misses.size)
        } finally {
            file.delete()
        }
    }

    fun enAudioHash(text: String, s: GengoshimaSettings, language: String = GengoshimaLanguage.EN): String =
        MessageDigest.getInstance("SHA-1").digest("$text|${s.sourceVoiceKey(language)}".toByteArray())
            .joinToString("") { "%02x".format(it) }

    /** The one notification a run keeps up to date, and replaces with its outcome at the end. */
    private class Notes(private val app: Context, private val title: String) {
        /** Tapping it, running or finished, brings the progress window back — from any app. */
        fun openWindow(): android.app.PendingIntent = android.app.PendingIntent.getActivity(
            app, NOTIFICATION_ID,
            com.opentasker.ui.gengoshima.GengoshimaProgressActivity.intent(app),
            android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE,
        )

        private val nm = app.getSystemService(NotificationManager::class.java)
        private val allowed = Build.VERSION.SDK_INT < 33 ||
            ContextCompat.checkSelfPermission(app, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        private var last = 0L

        init {
            if (allowed) nm?.createNotificationChannel(NotificationChannel(CHANNEL, CHANNEL_NAME, NotificationManager.IMPORTANCE_LOW))
        }

        fun progress(text: String, percent: Int) {
            _status.value = text
            if (!allowed) return
            val now = System.currentTimeMillis()
            if (percent in 1..99 && now - last < 1_000) return
            last = now
            nm?.notify(
                NOTIFICATION_ID,
                NotificationCompat.Builder(app, CHANNEL)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setColor(com.sysadmindoc.ruledeck.ui.theme.UiRoles.argb(com.sysadmindoc.ruledeck.ui.theme.UiRole.NOTIFICATION_ACCENT))
                    .setContentTitle(title)
                    .setContentText(text)
                    .setContentIntent(openWindow())
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setProgress(100, percent.coerceAtLeast(0), percent < 0)
                    .build(),
            )
        }

        fun done(summary: Summary) {
            if (!allowed) return
            val bad = summary.error != null || summary.failed > 0
            nm?.notify(
                NOTIFICATION_ID,
                NotificationCompat.Builder(app, CHANNEL)
                    .setSmallIcon(R.drawable.ic_notification)
                    .setColor(com.sysadmindoc.ruledeck.ui.theme.UiRoles.argb(com.sysadmindoc.ruledeck.ui.theme.UiRole.NOTIFICATION_ACCENT))
                    .setContentTitle(if (bad) tr("言語島: some things did not finish") else tr("言語島: done"))
                    .setContentText(summary.line())
                    .setStyle(NotificationCompat.BigTextStyle().bigText(summary.line()))
                    .setContentIntent(openWindow())
                    // Stays until 閉じる in the window (or a deliberate swipe): tapping it to read the
                    // outcome must not be what throws the outcome away.
                    .setAutoCancel(false)
                    .build(),
            )
        }
    }
}
