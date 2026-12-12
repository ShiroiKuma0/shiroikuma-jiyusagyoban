package com.opentasker.ui.charts.huawei

import com.sysadmindoc.ruledeck.ui.charts.huawei.*
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBars
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt
import com.sysadmindoc.ruledeck.core.engine.executeAndLogTask
import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import com.sysadmindoc.ruledeck.core.huawei.HuaweiFaceLibrary
import com.sysadmindoc.ruledeck.core.huawei.saidOrNull
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSettings
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSyncRunner
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSyncState
import com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore
import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.CzechDisplay
import com.sysadmindoc.ruledeck.ui.charts.ChartStyle
import com.sysadmindoc.ruledeck.ui.charts.Loc
import com.sysadmindoc.ruledeck.ui.charts.LocalBandLanguage
import com.sysadmindoc.ruledeck.ui.charts.LocalChartStyle
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 「健康 -- [727]」 — the window the whole band is driven from.
 *
 * ## Why tapping a card closes this page
 *
 * Every card opens something: a window of its own, a dialog, or a task that flashes its result. A
 * board that stayed on top would put itself between 白い熊 and whatever he just asked for — and the
 * one thing a launcher must never do is obscure what it launched. So a card runs its task and this
 * page finishes. Coming back is one tap of the same shortcut.
 *
 * The sync card is the exception, and finishes nothing: it opens its own dialog HERE, because a sync
 * is the one action with nothing to show for itself except progress.
 */
class HuaweiBoardActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val themePrefs by ThemeStore.state.collectAsState()
            val chartStyle = remember(themePrefs) { ChartStyle.from(themePrefs) }
            var state by remember {
                mutableStateOf(
                    HuaweiBoardState(lang = CzechDisplay.shown(HuaweiSettings.language(applicationContext))),
                )
            }
            val scope = androidx.compose.runtime.rememberCoroutineScope()
            // The sync dialog shows the app's one sync run (HuaweiSyncSession), so hiding the dialog
            // or closing this window leaves the run going; this only says whether it is on screen.
            var syncOpen by remember { mutableStateOf(autoSync || showSync) }
            var syncInfo by remember { mutableStateOf<SyncJob?>(null) }
            val run by HuaweiSyncSession.state.collectAsState()

            // The two real photographs, read once and off the main thread: the earth watch face out
            // of the library's own archive, and a piece of a walk 地図 has drawn a map for. Both are
            // optional — a missing one falls through to the drawn artwork rather than a hole.
            androidx.compose.runtime.LaunchedEffect(Unit) {
                // Opened by the report's Sync button: the dialog, already running the everyday sync
                // (白い熊, 2026-11-10) — one place where every sync is watched, whoever started it.
                // A run already going is shown, not started twice.
                if (autoSync) HuaweiSyncSession.start(applicationContext, SyncJob.NORMAL)
                val face = withContext(Dispatchers.IO) { faceArt() }
                val walk = withContext(Dispatchers.IO) { walkCutout() }
                state = state.copy(faceArt = face, walkArt = walk)
            }

            RuleDeckTheme(prefs = themePrefs) {
                CompositionLocalProvider(
                    LocalBandLanguage provides state.lang,
                    LocalChartStyle provides chartStyle,
                ) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        HuaweiBoardScreen(
                            state = state.copy(sync = if (syncOpen) run.copy(info = syncInfo) else null),
                            contentPadding = WindowInsets.systemBars.asPaddingValues(),
                            onRun = { tile ->
                                // A tile that is ALREADY running and knows how to show itself again
                                // is a way back, not a refusal. Checked before the busy guard, since
                                // the guard is exactly the thing that was swallowing the tap.
                                if (state.busy == tile.task && tile.reopenTask != null) {
                                    runTask(tile.reopenTask) {}
                                    return@HuaweiBoardScreen
                                }
                                // Opens the dialog and nothing else: a sync starts from one of its
                                // buttons (白い熊, 2026-11-03). A hidden run is shown again, going.
                                if (tile.key == "sync") {
                                    syncOpen = true
                                    return@HuaweiBoardScreen
                                }
                                if (state.anyBusy) return@HuaweiBoardScreen
                                if (tile.key == "lang") {
                                    // Opens at once, with no radio: there is nothing to ask the band
                                    // (it cannot report its language — see [BoardLanguage]), so the
                                    // dialog would have been spending a whole Bluetooth session to
                                    // learn nothing. The band is only touched when a switch is asked
                                    // for.
                                    state = state.copy(
                                        language = BoardLanguage(
                                            remembered = HuaweiSettings.bandLocale(applicationContext),
                                        ),
                                    )
                                } else {
                                    state = state.copy(busy = tile.task)
                                    // Closes as soon as the task has been HANDED OVER, not when it
                                    // finishes: most of these open a window of their own, and waiting
                                    // for that to close before this one does would stack two windows.
                                    runTask(tile.task) { finish() }
                                }
                            },
                            onSyncAction = { job ->
                                if (state.anyBusy) return@HuaweiBoardScreen
                                HuaweiSyncSession.start(applicationContext, job)
                            },
                            onSyncInfo = { job -> syncInfo = job },
                            onCancelSync = { HuaweiSyncSession.cancel() },
                            onSwitchLanguage = { target ->
                                state = state.copy(
                                    language = state.language?.copy(switching = true, failed = null),
                                )
                                switchBandLanguage(target) { state = state.copy(language = it) }
                            },
                            onCloseLanguage = { state = state.copy(language = null) },
                            onCloseSync = {
                                // Close when idle, Hide while a sync runs: the run goes on, and its
                                // notification, the report's Sync or this board's Sync shows it again.
                                syncOpen = false
                                syncInfo = null
                                HuaweiSyncSession.clearNotification(applicationContext)
                                // Back to where it was opened from — the report reloads what it brought.
                                if (autoSync || showSync) finish()
                            },
                        )
                    }
                }
            }
            // Kept out of the composable's own scope: a task run must survive this window closing,
            // exactly as the watch-face installs do.
            this.scope = scope
        }
    }

    private var scope: kotlinx.coroutines.CoroutineScope? = null

    private val autoSync: Boolean get() = intent?.getBooleanExtra(EXTRA_AUTO_SYNC, false) == true
    private val showSync: Boolean get() = intent?.getBooleanExtra(EXTRA_SHOW_SYNC, false) == true

    private fun runTask(name: String, onDone: () -> Unit) {
        HuaweiSyncRunner.scope.launch {
            val db = RuleDeckApp_NoHilt.db
            // By name, and decoded the way every other caller decodes: a task whose stored JSON no
            // longer parses is skipped rather than thrown from inside the runner.
            // Through the alias map: in a project exported in another language the task carries
            // another name, and [name] stays the Japanese one the board knows it by.
            val entity = com.sysadmindoc.ruledeck.core.huawei.HealthTaskNames.find(db, name)
            val decoded = entity?.toDomainDecodeResult()
            if (decoded != null && decoded.issue == null) {
                runCatching {
                    executeAndLogTask(
                        appContext = applicationContext, db = db, task = decoded.value,
                        source = "健康 board", logTag = "HuaweiBoard",
                    )
                }
            }
            scope?.launch { onDone() }
        }
    }

    /**
     * Push the other language.
     *
     * Not read back, because there is nothing to read back with — the band has no way to report its
     * language, which the full product-info sweep settled on 2026-08-29. What CAN be trusted is that
     * the push itself now works: it goes through the announcement first, the way Huawei Health sends
     * it, and 白い熊 confirmed the band changing on 2026-08-29. So the record is updated from what
     * was sent, and the dialog says that is what it is.
     */
    private fun switchBandLanguage(to: BandLanguage, onDone: (BoardLanguage) -> Unit) {
        HuaweiSyncRunner.scope.launch {
            val address = HuaweiSettings.address(applicationContext)
            val pushed = runCatching {
                HuaweiSyncRunner.setBandLocale(applicationContext, address, to.tag, imperial = false)
            }.getOrElse { Result.failure(it) }
            val ok = pushed.getOrNull() == true
            val next = BoardLanguage(
                remembered = HuaweiSettings.bandLocale(applicationContext),
                told = to.tag.takeIf { ok },
                failed = if (ok) {
                    null
                } else {
                    val why = pushed.exceptionOrNull()?.saidOrNull()
                    Loc(
                        "The watch did not take that language${why?.let { " — ${it.en}" }.orEmpty()}",
                        "時計はその言語を受け付けませんでした${why?.let { "— ${it.ja}" }.orEmpty()}",
                        "Hodinky tento jazyk nepřijaly${why?.let { " — ${it.cs}" }.orEmpty()}",
                    )
                },
            )
            scope?.launch { onDone(next) }
        }
    }

    /**
     * One face's own preview, out of the archive that holds it.
     *
     * Matched by name rather than by asset id: the library is 白い熊's, its files are named the way he
     * named them, and an id would break the moment a face is re-captured. Which face is 白い熊's
     * choice — the earth first, the clownfish since (2026-08-28) — so it is one constant, not a
     * search for something that merely looks nice.
     */
    private fun faceArt(): ByteArray? = runCatching {
        val dir = File(com.sysadmindoc.ruledeck.core.huawei.HealthDirectories.faces() ?: return null)
        val entry = HuaweiFaceLibrary.list(dir).firstOrNull {
            it.name.contains(FACE_ON_THE_CARD, ignoreCase = true)
        } ?: return null
        square(HuaweiFaceLibrary.preview(entry.zip) ?: return null)
    }.getOrNull()

    /**
     * The TOP square of a picture, not the middle one.
     *
     * A watch face is a tall rectangle and the card is a wide one, so the whole face can only be
     * shown in bars of dead space or stretched out of shape. Which square to keep is not arbitrary:
     * these faces put the art at the top and the readouts below it, so the TOP square is the reef
     * and the fish with the time along its bottom edge, while a centred one cuts the art in half and
     * fills the space it gains with the steps-and-battery grid — data, not a picture.
     *
     * Measured on the Clownfish face 白い熊 chose (290 x 494): a 290-square from the top ends at
     * y=290, and the "10:08" sits at y=228..288 — cut, as he put it, right under the time.
     */
    private fun square(png: ByteArray): ByteArray? = runCatching {
        val src = BitmapFactory.decodeByteArray(png, 0, png.size) ?: return null
        val side = minOf(src.width, src.height)
        val cut = Bitmap.createBitmap(src, (src.width - side) / 2, 0, side, side)
        java.io.ByteArrayOutputStream().use { out ->
            cut.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.toByteArray()
        }
    }.getOrNull()

    /**
     * A piece of a real base map — the middle of one, where the walking is.
     *
     * Cropped rather than scaled: a cutout is five tiles by five and mostly ground, and a whole one
     * shrunk into a 4:3 card is a green rectangle. The centre is where the streets 白い熊 actually
     * walks are.
     *
     * Any cutout will do. They are shared by area rather than kept per walk, so the first one is a
     * picture of the neighbourhood, which is exactly what the card wants to be.
     */
    private suspend fun walkCutout(): ByteArray? = runCatching {
        val dao = RuleDeckApp_NoHilt.db.huaweiWorkoutDao()
        val key = dao.cutoutKeys().firstOrNull() ?: return null
        val png = HuaweiWorkoutStore.cutout(dao, key) ?: return null
        val src = BitmapFactory.decodeByteArray(png, 0, png.size) ?: return null
        val w = src.width
        val h = (w * 3f / 4f).toInt().coerceAtMost(src.height)
        val crop = Bitmap.createBitmap(src, 0, ((src.height - h) / 2).coerceAtLeast(0), w, h)
        java.io.ByteArrayOutputStream().use { out ->
            crop.compress(Bitmap.CompressFormat.PNG, 100, out)
            out.toByteArray()
        }
    }.getOrNull()

    companion object {
        /** The face whose picture stands for the whole library on the board. */
        const val FACE_ON_THE_CARD = "Clownfish"

        /** How far back the dialog's workout fetch asks — the same 30 days the walks window lists. */
        const val WORKOUT_DAYS = 30

        /** Open straight into the sync dialog with the everyday sync running — the report's button. */
        const val EXTRA_AUTO_SYNC = "shiroikuma.jiyusagyoban.extra.HUAWEI_AUTO_SYNC"

        /** Open onto the sync dialog showing the current or last run — the notification's tap. */
        const val EXTRA_SHOW_SYNC = "shiroikuma.jiyusagyoban.extra.HUAWEI_SHOW_SYNC"

        /** Over the activity that asks, so closing the dialog lands back on it. */
        fun openSync(context: Context) {
            context.startActivity(
                Intent(context, HuaweiBoardActivity::class.java).apply {
                    putExtra(EXTRA_AUTO_SYNC, true)
                    if (context !is android.app.Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                },
            )
        }

        fun open(context: Context) {
            context.startActivity(
                Intent(context, HuaweiBoardActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                },
            )
        }
    }
}
