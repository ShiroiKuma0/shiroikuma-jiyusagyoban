package com.opentasker.ui.charts.huawei

import com.sysadmindoc.ruledeck.ui.charts.huawei.*
import android.content.Context
import android.content.Intent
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
import com.sysadmindoc.ruledeck.core.huawei.HuaweiFaceLibrary
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSaidException
import com.sysadmindoc.ruledeck.core.huawei.of
import com.sysadmindoc.ruledeck.core.huawei.plain
import com.sysadmindoc.ruledeck.core.huawei.plus
import com.sysadmindoc.ruledeck.core.huawei.saidOrNull
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSettings
import com.sysadmindoc.ruledeck.core.huawei.HuaweiSyncRunner
import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.CzechDisplay
import com.sysadmindoc.ruledeck.ui.charts.ChartStyle
import com.sysadmindoc.ruledeck.ui.charts.LocalBandLanguage
import com.sysadmindoc.ruledeck.ui.charts.LocalChartStyle
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 「文字盤（Huawei）」 — the watch-face library, in its own window.
 *
 * A window rather than a dialog because of what the buttons do. A dialog's contract here is launch,
 * settle once, finish, with `onDestroy` cancelling whatever is outstanding; an install runs for tens
 * of seconds over Bluetooth and the picker should still be there afterwards for the next one.
 *
 * The window owns nothing that matters. Installs run on `HuaweiSyncRunner.scope`, so closing it
 * mid-transfer does not abandon the band half-written — the same reason the sync does it.
 */
class HuaweiFacesActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        renderFrom(intent)
    }

    /** `singleTask` delivers a second launch here rather than through [onCreate]. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        renderFrom(intent)
    }

    private fun renderFrom(intent: Intent?) {
        val dir = intent?.getStringExtra(EXTRA_DIR)?.takeIf { it.isNotBlank() }
            ?: com.sysadmindoc.ruledeck.core.huawei.HealthDirectories.faces().orEmpty()
        val lang = CzechDisplay.shown(HuaweiSettings.language(applicationContext))
        setContent {
            val themePrefs by ThemeStore.state.collectAsState()
            val chartStyle = remember(themePrefs) { ChartStyle.from(themePrefs) }
            RuleDeckTheme(prefs = themePrefs) {
                CompositionLocalProvider(
                    LocalBandLanguage provides lang,
                    LocalChartStyle provides chartStyle,
                ) {
                    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                        var state by remember {
                            mutableStateOf(
                                HuaweiFacesState(
                                    dir = dir,
                                    // No library was ever chosen: say which task chooses it.
                                    message = if (dir.isBlank()) plain(com.sysadmindoc.ruledeck.ui.charts.huawei.noDirectorySaid(lang)) else null,
                                ),
                            )
                        }
                        // An AtomicBoolean rather than Compose state: the poll runs on
                        // HuaweiSyncRunner's scope and reads this from another thread every 100 ms,
                        // which is neither a recomposition nor something to make one.
                        val identifyStop = remember { java.util.concurrent.atomic.AtomicBoolean(false) }
                        val scope = androidx.compose.runtime.rememberCoroutineScope()

                        // One place where an install starts, because there are now two ways in:
                        // the button on a cell, and the same install resumed once 白い熊 has said
                        // which face may be given up. [evict] is removed inside the SAME session
                        // that then installs, so the band is never left a face lighter for nothing.
                        fun startInstall(
                            face: HuaweiFaceLibrary.Entry,
                            evict: Pair<String, String>?,
                        ) {
                            state = state.copy(installing = face.id, bytesSent = 0, message = null)
                            // On the runner's scope, not the composition's: the upload must survive
                            // this window being closed, exactly as a sync does.
                            HuaweiSyncRunner.scope.launch {
                                val work = File(cacheDir, "watchface")
                                val bin = HuaweiFaceLibrary.unpack(face, work)
                                val result = if (bin == null) {
                                    Result.failure(HuaweiSaidException(HuaweiText.facesCouldNotOpen.of(face.zip.name)))
                                } else {
                                    HuaweiSyncRunner.uploadWatchFace(
                                        applicationContext,
                                        HuaweiSettings.address(applicationContext),
                                        bin,
                                        evict,
                                    ) { sent -> scope.launch { state = state.copy(bytesSent = sent) } }
                                }
                                HuaweiFaceLibrary.clean(face, work)
                                val outcome = result.getOrNull()
                                val text = result.fold(
                                    onSuccess = { plain("${face.name} — ") + it.message },
                                    onFailure = { plain("${face.name} — ") + (it.saidOrNull() ?: HuaweiText.failed) },
                                )
                                scope.launch {
                                    state = state.copy(
                                        installing = null,
                                        bytesSent = 0,
                                        message = text,
                                        // The band answered with its list on the way past, so the
                                        // grid is current without asking for it again.
                                        band = outcome?.store ?: state.band,
                                        // Only a full band raises the question, and only when the
                                        // band said what it is holding — asking "which one?" over
                                        // a list we do not have would be asking about nothing.
                                        roomNeeded = outcome?.takeIf { it.needsRoom }?.store
                                            ?.let { RoomRequest(face, it.faces) },
                                    )
                                }
                            }
                        }

                        androidx.compose.runtime.LaunchedEffect(dir) {
                            val faces = withContext(Dispatchers.IO) {
                                HuaweiFaceLibrary.list(File(dir))
                            }
                            state = state.copy(
                                faces = faces,
                                loading = false,
                                names = HuaweiSettings.faceNames(applicationContext),
                            )
                        }

                        HuaweiFacesScreen(
                            state = state,
                            contentPadding = WindowInsets.systemBars.asPaddingValues(),
                            onReadBand = {
                                if (state.bandBusy) return@HuaweiFacesScreen
                                state = state.copy(reading = true, message = null)
                                HuaweiSyncRunner.scope.launch {
                                    val r = HuaweiSyncRunner.listWatchFaces(
                                        applicationContext,
                                        HuaweiSettings.address(applicationContext),
                                    )
                                    scope.launch {
                                        state = state.copy(
                                            reading = false,
                                            band = r.getOrNull(),
                                            message = r.exceptionOrNull()?.saidOrNull(),
                                        )
                                    }
                                }
                            },
                            onIdentifyStart = {
                                if (state.bandBusy || state.identify != null) return@HuaweiFacesScreen
                                identifyStop.set(false)
                                state = state.copy(identify = IdentifyState(running = true))
                                HuaweiSyncRunner.scope.launch {
                                    // The stop flag is read from the state, so pressing Done ends
                                    // the poll AND closes the session — a held connection that
                                    // outlived its dialog would be the standing-link problem again.
                                    val r = HuaweiSyncRunner.watchShowingFace(
                                        applicationContext,
                                        HuaweiSettings.address(applicationContext),
                                        shouldStop = { identifyStop.get() },
                                        onShowing = { store ->
                                            scope.launch {
                                                val cur = store?.faces?.firstOrNull { it.showing }
                                                state = state.copy(
                                                    // The whole list is refreshed too: the band is
                                                    // being handled, and what it holds may change
                                                    // under us while this is open.
                                                    band = store ?: state.band,
                                                    identify = state.identify?.copy(
                                                        running = true, showing = cur,
                                                    ),
                                                )
                                            }
                                        },
                                    )
                                    scope.launch {
                                        state = state.copy(
                                            identify = state.identify?.copy(
                                                running = false,
                                                message = r.exceptionOrNull()?.saidOrNull(),
                                            ),
                                        )
                                    }
                                }
                            },
                            onIdentifyStop = {
                                identifyStop.set(true)
                                state = state.copy(identify = null)
                            },
                            onAskRemoveBandFace = { face ->
                                state = state.copy(confirmRemove = face)
                            },
                            onRemoveBandFace = { face ->
                                if (state.bandBusy) return@HuaweiFacesScreen
                                state = state.copy(deleting = face.assetId, message = null)
                                HuaweiSyncRunner.scope.launch {
                                    val label = state.names[face.assetId] ?: face.assetId
                                    val r = HuaweiSyncRunner.deleteWatchFace(
                                        applicationContext,
                                        HuaweiSettings.address(applicationContext),
                                        face.assetId,
                                        face.version,
                                    )
                                    // The band is the authority on what it kept, here as in the
                                    // grid: a delete that quietly failed must not leave the list
                                    // claiming the face is gone.
                                    val fresh = HuaweiSyncRunner.listWatchFaces(
                                        applicationContext,
                                        HuaweiSettings.address(applicationContext),
                                    ).getOrNull()
                                    scope.launch {
                                        state = state.copy(
                                            deleting = null,
                                            band = fresh ?: state.band,
                                            message = when {
                                                r.getOrNull() == true -> plain("$label — ") + HuaweiText.facesRemoved
                                                else -> plain("$label — ") + (r.exceptionOrNull()?.saidOrNull() ?: HuaweiText.facesStillOnWatch)
                                            },
                                        )
                                    }
                                }
                            },
                            onNameFace = { assetId, name ->
                                HuaweiSettings.setFaceName(applicationContext, assetId, name)
                                state = state.copy(
                                    names = HuaweiSettings.faceNames(applicationContext),
                                )
                            },
                            onRemove = { face ->
                                if (state.bandBusy) return@HuaweiFacesScreen
                                state = state.copy(deleting = face.assetId, message = null)
                                HuaweiSyncRunner.scope.launch {
                                    val r = HuaweiSyncRunner.deleteWatchFace(
                                        applicationContext,
                                        HuaweiSettings.address(applicationContext),
                                        face.assetId,
                                        face.version,
                                    )
                                    // Re-read rather than editing the list we hold: the band is the
                                    // authority on what it kept, and a removal that silently failed
                                    // must not leave the grid claiming the face is gone.
                                    val fresh = HuaweiSyncRunner.listWatchFaces(
                                        applicationContext,
                                        HuaweiSettings.address(applicationContext),
                                    ).getOrNull()
                                    scope.launch {
                                        state = state.copy(
                                            deleting = null,
                                            band = fresh ?: state.band,
                                            message = when {
                                                r.getOrNull() == true -> plain("${face.name} — ") + HuaweiText.facesRemoved
                                                else -> plain("${face.name} — ") + (r.exceptionOrNull()?.saidOrNull() ?: HuaweiText.facesStillOnWatch)
                                            },
                                        )
                                    }
                                }
                            },
                            onActivate = { face ->
                                if (state.bandBusy) return@HuaweiFacesScreen
                                // The version the BAND holds, not the library's: they are the same
                                // face but not necessarily the same build, and the band answers to
                                // its own.
                                val version = state.bandVersion(face.assetId) ?: face.version
                                state = state.copy(activating = face.assetId, message = null)
                                HuaweiSyncRunner.scope.launch {
                                    val r = HuaweiSyncRunner.activateWatchFace(
                                        applicationContext,
                                        HuaweiSettings.address(applicationContext),
                                        face.assetId,
                                        version,
                                    )
                                    val fresh = HuaweiSyncRunner.listWatchFaces(
                                        applicationContext,
                                        HuaweiSettings.address(applicationContext),
                                    ).getOrNull()
                                    scope.launch {
                                        state = state.copy(
                                            activating = null,
                                            band = fresh ?: state.band,
                                            message = when {
                                                r.getOrNull() == true -> plain("${face.name} — ") + HuaweiText.facesNowShowing
                                                // Said plainly rather than dressed up: the protocol
                                                // has no select command and this is the install
                                                // command standing in for one, so it can decline.
                                                r.isSuccess -> plain("${face.name} — ") + HuaweiText.facesKeptOld
                                                else -> plain("${face.name} — ") + (r.exceptionOrNull()?.saidOrNull() ?: HuaweiText.failed)
                                            },
                                        )
                                    }
                                }
                            },
                            onResolveRoom = { victim ->
                                val pending = state.roomNeeded?.incoming
                                state = state.copy(roomNeeded = null)
                                // Null is 白い熊 cancelling: the dialog closes and nothing on the
                                // band is touched, which is why the removal waits for this answer
                                // instead of happening when the install first hit a full band.
                                if (victim != null && pending != null) {
                                    startInstall(pending, victim.assetId to victim.version)
                                }
                            },
                        ) { face ->
                            if (state.bandBusy) return@HuaweiFacesScreen
                            startInstall(face, null)
                        }
                    }
                }
            }
        }
    }

    companion object {
        const val EXTRA_DIR = "shiroikuma.jiyusagyoban.extra.HUAWEI_FACE_DIR"

        fun open(context: Context, dir: String?) {
            context.startActivity(
                Intent(context, HuaweiFacesActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    if (!dir.isNullOrBlank()) putExtra(EXTRA_DIR, dir)
                },
            )
        }
    }
}
