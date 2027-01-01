package com.opentasker.app

import com.sysadmindoc.ruledeck.*
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.window.OnBackInvokedCallback
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import androidx.activity.compose.setContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.produceState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.core.content.ContextCompat
import com.sysadmindoc.ruledeck.core.contexts.NfcContextEvents
import com.sysadmindoc.ruledeck.core.contexts.NfcDeliveryGate
import com.sysadmindoc.ruledeck.core.contexts.NfcTagWriteSession
import com.opentasker.core.contexts.NotificationTriggerService
import com.opentasker.core.engine.AutomationService
import com.sysadmindoc.ruledeck.core.engine.EngineShutdown
import com.sysadmindoc.ruledeck.ui.screens.ActiveAutomationUi
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore

/**
 * Shown while startup finishes preparing the database. Applying a staged restore copies up to
 * 100 MB and may run a cipher migration, so this is the honest state for that launch rather than a
 * frozen main thread. It names the step, because a bare spinner through the slow ones looked hung.
 */
@Composable
internal fun StartupPreparingScreen(stage: StartupStage) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator()
        Text(
            stringResource(
                when (stage) {
                    StartupStage.Opening -> R.string.startup_stage_opening
                    StartupStage.Restoring -> R.string.startup_stage_restoring
                    StartupStage.Encrypting -> R.string.startup_stage_encrypting
                },
            ),
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

class MainActivity : ComponentActivity() {
    private val rootBackCallback = object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            finish()
        }
    }

    private val predictiveBackCallback = OnBackInvokedCallback {
        onBackPressedDispatcher.onBackPressed()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        onBackPressedDispatcher.addCallback(this, rootBackCallback)
        registerPredictiveBackCallback()
        enableEdgeToEdge()
        
        setContent {
            val themePrefs by ThemeStore.state.collectAsState()
            RuleDeckTheme(prefs = themePrefs) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Never RuleDeckApp_NoHilt.db here: that getter blocks up to 30 seconds,
                    // and the launch that pays it is the one right after staging a restore.
                    val database by produceState(RuleDeckApp_NoHilt.readyDb) {
                        if (value == null) value = RuleDeckApp_NoHilt.awaitDb()
                    }
                    val stage by RuleDeckApp_NoHilt.startupStage.collectAsState()
                    database?.let { ActiveAutomationUi(db = it) } ?: StartupPreparingScreen(stage)
                    com.sysadmindoc.ruledeck.ui.share.ShareDialogHost()
                }
            }
        }
        startAutomationService()
        handleNfcIntent(intent, restored = savedInstanceState != null)
    }

    override fun onStart() {
        super.onStart()
        // Anything the Setup page lists that has been switched off since — say so now, not through
        // a task that fails later.
        com.opentasker.ui.screens.SetupWarning.onAppOpened(applicationContext)
    }

    override fun onDestroy() {
        unregisterPredictiveBackCallback()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNfcIntent(intent, restored = false)
    }

    private fun handleNfcIntent(intent: Intent?, restored: Boolean) {
        if (intent == null) return
        if (!NfcDeliveryGate.isFreshSystemDelivery(intent.component?.className, intent.flags, restored)) return
        if (NfcTagWriteSession.isArmed()) {
            // Tag connect/write/format is blocking I/O; running it on the UI thread during
            // onCreate/onNewIntent risks jank or an ANR. Hop to a background thread and let
            // the result surface through NfcTagWriteSession.results.
            lifecycleScope.launch(Dispatchers.IO) {
                val writeResult = NfcTagWriteSession.writeFromIntent(intent)
                if (writeResult != null) {
                    AppLogger.debug("MainActivity", writeResult.message(this@MainActivity))
                }
            }
            return
        }
        if (NfcContextEvents.publishFromIntent(intent)) {
            AppLogger.debug("MainActivity", "NFC tag event accepted")
        }
    }

    private fun startAutomationService() {
        // Opening the app by hand is the unambiguous "I want it back" signal, so it lifts an
        // "Exit app fully" and re-binds the notification listener the shutdown had unbound. To look at
        // the stopped state without ending it, poke the app over adb rather than opening it.
        EngineShutdown.clear(this)
        NotificationTriggerService.requestRebindIfEnabled(this)
        runCatching {
            ContextCompat.startForegroundService(
                this,
                Intent(this, AutomationService::class.java)
                    .putExtra(AutomationService.EXTRA_STARTED_FROM_VISIBLE_UI, true),
            )
        }.onFailure { error ->
            AppLogger.error("MainActivity", "Failed to start RuleDeck automation service", error)
        }
    }

    private fun registerPredictiveBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        onBackInvokedDispatcher.registerOnBackInvokedCallback(
            android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT,
            predictiveBackCallback,
        )
    }

    private fun unregisterPredictiveBackCallback() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return
        onBackInvokedDispatcher.unregisterOnBackInvokedCallback(predictiveBackCallback)
    }

}
