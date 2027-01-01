package com.sysadmindoc.ruledeck.ui.inbox

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.sysadmindoc.ruledeck.core.inbox.InboxCalls
import com.sysadmindoc.ruledeck.core.inbox.InboxEmacs
import com.sysadmindoc.ruledeck.core.inbox.InboxEntry
import com.sysadmindoc.ruledeck.core.inbox.InboxModel
import com.sysadmindoc.ruledeck.core.inbox.InboxSection
import com.sysadmindoc.ruledeck.core.inbox.MemoWave
import com.sysadmindoc.ruledeck.core.inbox.MemoWaves
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 「受信箱」 — the inbox of the Org file, in this app's own look: one line per entry with one of
 * them open, or the outline as Org draws it. A memo plays in 白い熊 MPV 拡張; a heading and a text
 * are edited in a sheet; an entry is deleted after a question.
 *
 * The Org file is never touched from here. The section is asked of Emacs, and every change is
 * sent to Emacs, which makes it, saves, and answers with the section as it then stands — started
 * in the background for it when it is not running. docs/sister-app-contract-emacs-inbox.md.
 */
class InboxActivity : ComponentActivity() {
    private var section by mutableStateOf<InboxSection?>(null)
    private var busy by mutableStateOf(false)
    private var notice by mutableStateOf("")
    private var view by mutableStateOf(InboxView.ROWS)
    private var textSp by mutableStateOf(InboxText.DEFAULT_SP)
    private var asking by mutableStateOf<InboxEntry?>(null)
    private val waves = mutableStateMapOf<String, MemoWave?>()

    private var heading = ""
    private var file = ""
    private var token = ""
    private var pending: String? = null
    private var timeout: Job? = null
    private var stoppedAt = 0L
    /** The file changed while a call was on its way: ask again when that one is answered. */
    private var again = false

    private val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            if (intent.action == InboxEmacs.MEMO_ACTION) {
                // Also while the player is still in front: the list is then fresh on the way back.
                if (intent.getStringExtra(InboxEmacs.EXTRA_STATUS) == "ok") relist()
                return
            }
            if (intent.getStringExtra(InboxEmacs.EXTRA_ID) != pending) return
            answered(
                ok = intent.getStringExtra(InboxEmacs.EXTRA_STATUS) == "ok",
                code = intent.getStringExtra(InboxEmacs.EXTRA_CODE).orEmpty(),
                reason = intent.getStringExtra(InboxEmacs.EXTRA_REASON).orEmpty(),
            )
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Emacs answers through Termux's `am`, so the sender is another app: the receiver is open
        // to it. All an answer can do is make this window read the file Emacs wrote for it again.
        ContextCompat.registerReceiver(this, receiver, IntentFilter(InboxEmacs.RESULT_ACTION).apply { addAction(InboxEmacs.MEMO_ACTION) }, ContextCompat.RECEIVER_EXPORTED)
        read(intent)
        textSp = InboxText.read(this)
        setContent {
            val themePrefs by ThemeStore.state.collectAsState()
            RuleDeckTheme(prefs = themePrefs) {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    InboxContent(
                        title = heading.ifEmpty { DEFAULT_HEADING },
                        section = section,
                        view = view,
                        busy = busy,
                        notice = notice,
                        waveOf = { waves[it] },
                        onView = { view = it },
                        onClose = { finish() },
                        onRefresh = { list() },
                        onPlay = { play(it) },
                        onLink = { open(it) },
                        onSave = { entry, title, text -> if (title != null || text != null) call(InboxCalls.OP_EDIT, entry.key, title, text) },
                        onDelete = { asking = it },
                        textSp = textSp,
                        onTextSp = { textSp = it; InboxText.write(this, it) },
                    )
                    asking?.let { entry ->
                        InboxDeleteDialog(
                            entry = entry,
                            onDelete = { withEntry ->
                                asking = null
                                call(if (withEntry) InboxCalls.OP_DELETE else InboxCalls.OP_DELETE_AUDIO, entry.key, null, null)
                            },
                            onCancel = { asking = null },
                        )
                    }
                }
            }
        }
        list()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        val before = heading to file
        read(intent)
        if (before != heading to file) section = null
        list()
    }

    override fun onStop() {
        super.onStop()
        stoppedAt = SystemClock.elapsedRealtime()
    }

    // Back from the player, or from anywhere else: a corrected text may have been filed meanwhile.
    // Only after a real absence — a call to Emacs can itself take this window out of the front
    // for a moment, and that must not start the next call.
    override fun onStart() {
        super.onStart()
        if (stoppedAt != 0L && SystemClock.elapsedRealtime() - stoppedAt > AWAY_MS && !busy && section != null) list()
        stoppedAt = 0L
    }

    override fun onDestroy() {
        runCatching { unregisterReceiver(receiver) }
        super.onDestroy()
    }

    private fun read(intent: Intent) {
        heading = intent.getStringExtra(EXTRA_HEADING).orEmpty().trim()
        file = intent.getStringExtra(EXTRA_FILE).orEmpty().trim()
        token = intent.getStringExtra(EXTRA_TOKEN).orEmpty().trim()
        view = if (intent.getStringExtra(EXTRA_VIEW) == VIEW_OUTLINE) InboxView.OUTLINE else InboxView.ROWS
    }

    private fun list() = call(InboxCalls.OP_LIST, null, null, null)

    private fun relist() {
        if (busy) again = true else list()
    }

    /** One call at a time: Emacs takes them in order anyway, and each answer replaces the list. */
    private fun call(op: String, key: String?, title: String?, text: String?) {
        if (busy) {
            Toast.makeText(this, tr("Waiting for Emacs…"), Toast.LENGTH_SHORT).show()
            return
        }
        val out = InboxEmacs.outFile(this)
        if (out == null) {
            notice = tr("The shared storage is not there, so Emacs has nowhere to write its answer.")
            return
        }
        val reply = System.currentTimeMillis().toString()
        val address = InboxCalls.address(op, reply, out.absolutePath, heading, file, key, title, text)
        if (!InboxEmacs.send(this, address, token)) {
            notice = tr("白い熊 GNU Emacs could not be started.")
            return
        }
        pending = reply
        busy = true
        notice = ""
        timeout?.cancel()
        timeout = lifecycleScope.launch {
            delay(TIMEOUT_MS)
            if (pending == reply) {
                pending = null
                busy = false
                again = false
                notice = tr("Emacs did not answer.")
            }
        }
    }

    private fun answered(ok: Boolean, code: String, reason: String) {
        pending = null
        timeout?.cancel()
        lifecycleScope.launch {
            val fresh = withContext(Dispatchers.IO) {
                runCatching { InboxEmacs.outFile(this@InboxActivity)?.readText(Charsets.UTF_8)?.let(InboxModel::parse) }.getOrNull()
            }
            if (fresh != null) {
                section = fresh
                loadWaves(fresh)
            }
            busy = false
            notice = when {
                ok && fresh != null -> ""
                ok -> tr("Emacs answered, but its list could not be read.")
                code == "stale" -> tr("The file changed in the meantime. Nothing was changed; the list is fresh.")
                reason.isNotEmpty() -> tr("Emacs: %1\$s", reason)
                else -> tr("Emacs: %1\$s", code)
            }
            if (again) {
                again = false
                // A message about the last call stays readable; the next list would wipe it.
                if (notice.isEmpty()) list()
            }
        }
    }

    private fun loadWaves(fresh: InboxSection) {
        val paths = fresh.entries.map { it.audio }.filter { it.isNotEmpty() && it !in waves }
        if (paths.isEmpty()) return
        lifecycleScope.launch {
            paths.forEach { path -> waves[path] = withContext(Dispatchers.IO) { MemoWaves.read(path) } }
        }
    }

    private fun play(entry: InboxEntry) {
        if (!File(entry.audio).isFile) {
            Toast.makeText(this, tr("The recording is not there: %1\$s", entry.audio), Toast.LENGTH_LONG).show()
        } else if (!InboxEmacs.play(this, entry.audio)) {
            Toast.makeText(this, tr("白い熊 MPV 拡張 could not be started."), Toast.LENGTH_LONG).show()
        }
    }

    private fun open(url: String) {
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { Toast.makeText(this, tr("Nothing opens this link: %1\$s", url), Toast.LENGTH_LONG).show() }
    }

    companion object {
        const val EXTRA_VIEW = "view"
        const val EXTRA_HEADING = "heading"
        const val EXTRA_FILE = "file"
        const val EXTRA_TOKEN = "token"
        const val VIEW_ROWS = "rows"
        const val VIEW_OUTLINE = "outline"

        /** The section Emacs takes when none is named. */
        const val DEFAULT_HEADING = "受信箱"

        /** A cold start of Emacs may take two minutes; after that the window says so and offers to ask again. */
        private const val TIMEOUT_MS = 150_000L
        private const val AWAY_MS = 4_000L

        fun intent(context: Context, view: String, heading: String, file: String, token: String): Intent =
            Intent(context, InboxActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                .putExtra(EXTRA_VIEW, view)
                .putExtra(EXTRA_HEADING, heading)
                .putExtra(EXTRA_FILE, file)
                .putExtra(EXTRA_TOKEN, token)
    }
}
