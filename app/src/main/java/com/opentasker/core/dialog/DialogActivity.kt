package com.opentasker.core.dialog

import android.content.Context
import androidx.compose.ui.platform.LocalContext
import com.sysadmindoc.ruledeck.core.dialog.*
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.components.Button
import com.sysadmindoc.ruledeck.ui.components.OutlinedButton
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import com.sysadmindoc.ruledeck.ui.components.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.VpnLock
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.sysadmindoc.ruledeck.ui.components.destructiveButtonColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.withFrameNanos
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onGloballyPositioned
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.ui.screens.AppMultiSelectDialog
import com.sysadmindoc.ruledeck.ui.theme.RuleDeckTheme
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import com.sysadmindoc.ruledeck.ui.theme.UiRole
import com.sysadmindoc.ruledeck.ui.theme.role
import com.sysadmindoc.ruledeck.ui.components.dialogFrame

/**
 * Transparent host for a task-driven dialog (Input / List / Text). It reads the dialog spec from its
 * launch intent, shows a themed dialog, and hands the result back through [DialogBridge] keyed by the
 * request id, then finishes. From a background trigger this needs the "display over other apps"
 * permission (the app already declares SYSTEM_ALERT_WINDOW); run from the app it always works.
 */
class DialogActivity : ComponentActivity() {

    private var requestId: String? = null
    private var settled = false
    private var cancelWhenHidden = false
    /** The name a task gave this dialog, by which `dialog.dismiss` closes it. */
    private var tag: String? = null
    /** An information dialog: the key of the pile it shows ([InfoPile]). */
    private var infoKey: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getStringExtra(EXTRA_ID)
        if (id == null) {
            finish()
            return
        }
        requestId = id
        // Started through the shell (ShellDialogActivity, in a window mode): only the id came along.
        DialogBridge.takeSpec(id)?.let { intent.putExtras(it) }
        cancelWhenHidden = intent.getBooleanExtra(EXTRA_CANCEL_WHEN_HIDDEN, false)
        tag = intent.getStringExtra(EXTRA_TAG)?.takeIf { it.isNotBlank() }
        tag?.let { synchronized(tagged) { tagged[it] = java.lang.ref.WeakReference(this) } }
        val type = intent.getStringExtra(EXTRA_TYPE) ?: TYPE_TEXT
        if (type == TYPE_INFO) {
            showInfo(intent.getStringExtra(EXTRA_KEY).orEmpty())
            return
        }
        if (type == TYPE_DIRECTORY) {
            // No dialog of our own: the system directory picker is the whole interaction, and its
            // answer (a real path, or nothing) settles the request. Registered here, before the
            // Activity starts, as the result API demands; launched once — a recreated Activity
            // (rotation, fold) gets the pending result delivered to the re-registered launcher.
            val launcher = registerForActivityResult(
                androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree(),
            ) { uri ->
                val path = com.sysadmindoc.ruledeck.ui.screens.documentUriToFsPath(uri, isTree = true)
                if (path == null) {
                    if (uri != null) toast(tr("That place has no path on the phone's storage"))
                    settle(DialogOutcome.Cancelled)
                } else {
                    settle(DialogOutcome.Confirmed(path))
                }
            }
            if (savedInstanceState == null) {
                runCatching { launcher.launch(null) }.onFailure { settle(DialogOutcome.Cancelled) }
            }
            return
        }
        val title = intent.getStringExtra(EXTRA_TITLE).orEmpty()
        val text = intent.getStringExtra(EXTRA_TEXT).orEmpty()
        val default = intent.getStringExtra(EXTRA_DEFAULT).orEmpty()
        val items = intent.getStringArrayExtra(EXTRA_ITEMS)?.toList() ?: emptyList()
        val inputType = intent.getStringExtra(EXTRA_INPUT_TYPE).orEmpty()
        val okLabel = intent.getStringExtra(EXTRA_OK)?.takeIf { it.isNotBlank() } ?: tr("OK")
        val cancelLabel = intent.getStringExtra(EXTRA_CANCEL)?.takeIf { it.isNotBlank() } ?: tr("Cancel")
        // A TEXT dialog opts out of the dismiss button entirely by passing an explicitly blank cancel
        // label; an absent extra (e.g. the permission-block dialog) keeps the default "Cancel".
        val textCancelLabel: String? =
            if (intent.hasExtra(EXTRA_CANCEL) && intent.getStringExtra(EXTRA_CANCEL).isNullOrBlank()) null else cancelLabel
        val preselected = intent.getStringExtra(EXTRA_PRESELECTED).orEmpty()
            .split("\n").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
        // Optional deep-link pills for a warning dialog: parallel arrays of CapabilityRequirement names and
        // their labels; each renders a tap-through pill that opens that permission's System settings page.
        val settingsTargets = (intent.getStringArrayExtra(EXTRA_SETTINGS_REQS)?.toList() ?: emptyList())
            .zip(intent.getStringArrayExtra(EXTRA_SETTINGS_LABELS)?.toList() ?: emptyList())

        setContent {
            val prefs by ThemeStore.state.collectAsState()
            RuleDeckTheme(prefs) {
                when (type) {
                    TYPE_INPUT -> if (intent.getStringExtra(EXTRA_SIZE) == "full") {
                        // A note of many lines; the first typed character tells a task (a voice
                        // memo's recording is thrown away when 白い熊 types instead).
                        val onFirst = intent.getStringExtra(EXTRA_ON_FIRST_INPUT).orEmpty()
                        com.sysadmindoc.ruledeck.core.dialog.NoteDialog(title, text, default, okLabel, cancelLabel,
                            onFirstInput = {
                                if (onFirst.isNotBlank()) {
                                    com.sysadmindoc.ruledeck.core.actions.runTaskByName(applicationContext, onFirst, "dialog")
                                }
                            },
                            onConfirm = { settle(DialogOutcome.Confirmed(it)) },
                            onCancel = { settle(DialogOutcome.Cancelled) })
                    } else InputDialog(title, text, default, inputType, okLabel, cancelLabel,
                        onConfirm = { settle(DialogOutcome.Confirmed(it)) },
                        onCancel = { settle(DialogOutcome.Cancelled) })
                    TYPE_LIST -> ListDialog(title, items, cancelLabel,
                        onPick = { index -> settle(DialogOutcome.Confirmed(items[index], index)) },
                        onCancel = { settle(DialogOutcome.Cancelled) })
                    TYPE_FORM -> FormDialog(
                        title = title,
                        intro = text,
                        fields = FormField.listFromJson(intent.getStringExtra(EXTRA_FORM).orEmpty()),
                        okLabel = okLabel,
                        cancelLabel = cancelLabel,
                        skipLabel = intent.getStringExtra(EXTRA_SKIP)?.takeIf { it.isNotBlank() },
                        // The answers as one JSON object, var → value; index 0 = OK, 1 = skip.
                        onConfirm = { settle(DialogOutcome.Confirmed(org.json.JSONObject(it).toString(), 0)) },
                        onSkip = { settle(DialogOutcome.Confirmed("{}", 1)) },
                        onCancel = { settle(DialogOutcome.Cancelled) },
                        // An action pill: the answers as for OK, plus what was tapped; index 2.
                        onAction = { action, answers ->
                            val json = org.json.JSONObject(answers).put(FORM_ACTION_KEY, action)
                            settle(DialogOutcome.Confirmed(json.toString(), 2))
                        })
                    TYPE_APP_MULTISELECT -> AppMultiSelectDialog(title, preselected,
                        // Absent/blank = the full user-app grid; a list restricts it to exactly those
                        // packages (tasks.freezebubbles shows its launcher tasks and nothing else).
                        restrictPackages = intent.getStringExtra(EXTRA_PACKAGES).orEmpty()
                            .split("\n").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                            .takeIf { it.isNotEmpty() },
                        showMissingRestricted = intent.getBooleanExtra(EXTRA_SHOW_MISSING, false),
                        includeSelf = intent.getBooleanExtra(EXTRA_INCLUDE_SELF, false),
                        toggles = intent.getStringArrayExtra(EXTRA_TOGGLES)?.toList() ?: emptyList(),
                        onConfirm = { picked, toggles ->
                            // One app per line, "<package>\t<label>".
                            val value = picked.joinToString("\n") { (pkg, label) -> "$pkg\t$label" }
                            settle(DialogOutcome.Confirmed(value, toggles = toggles))
                        },
                        onCancel = { settle(DialogOutcome.Cancelled) })
                    TYPE_APP_SINGLESELECT -> AppMultiSelectDialog(
                        title,
                        // `takeIf`: an EMPTY packages list means "no restriction" (as app.pick's own
                        // field hint promises). Passing the empty set through restricted the grid to
                        // nothing and drew an empty picker.
                        restrictPackages = intent.getStringExtra(EXTRA_PACKAGES).orEmpty()
                            .split("\n").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                            .takeIf { it.isNotEmpty() },
                        singleSelect = true,
                        showMissingRestricted = intent.getBooleanExtra(EXTRA_SHOW_MISSING, false),
                        onConfirm = { picked, _ ->
                            settle(DialogOutcome.Confirmed(picked.firstOrNull()?.first.orEmpty()))
                        },
                        onCancel = { settle(DialogOutcome.Cancelled) })
                    TYPE_LIST_MULTISELECT -> ListMultiSelectDialog(
                        title, items,
                        labels = intent.getStringArrayExtra(EXTRA_LABELS)?.toList() ?: emptyList(),
                        parents = intent.getStringArrayExtra(EXTRA_PARENTS)?.toList() ?: emptyList(),
                        preselected = preselected, okLabel = okLabel, cancelLabel = cancelLabel,
                        // One value per line, in item order.
                        onConfirm = { picked -> settle(DialogOutcome.Confirmed(picked.joinToString("\n"))) },
                        onCancel = { settle(DialogOutcome.Cancelled) })
                    else -> TextDialog(title, text, okLabel, textCancelLabel, settingsTargets,
                        icon = dialogIconOf(intent.getStringExtra(EXTRA_ICON).orEmpty()),
                        iconColor = intent.getStringExtra(EXTRA_ICON_COLOR).orEmpty(),
                        danger = intent.getBooleanExtra(EXTRA_DANGER, false),
                        iconInTitle = intent.getBooleanExtra(EXTRA_ICON_IN_TITLE, false),
                        cancelIsDefault = intent.getBooleanExtra(EXTRA_CANCEL_IS_DEFAULT, false),
                        markup = intent.getBooleanExtra(EXTRA_MARKUP, false),
                        linksProject = intent.getStringExtra(EXTRA_LINKS).orEmpty(),
                        size = dialogSizeOf(intent.getStringExtra(EXTRA_SIZE).orEmpty()),
                        textScale = intent.getFloatExtra(EXTRA_TEXT_SCALE, 1f).coerceIn(0.5f, 3f),
                        onOpenSettings = { req -> openSettingsFor(req) },
                        onAct = { settle(DialogOutcome.Confirmed(it, ACT_INDEX)) },
                        onConfirm = { settle(DialogOutcome.Confirmed("true")) },
                        onCancel = { settle(DialogOutcome.Cancelled) })
                }
            }
        }
    }

    /**
     * An information dialog: everything posted under [key] that has not been dismissed yet, the
     * newest first, and one OK that dismisses it all. Nothing waits for it, so nothing is settled.
     *
     * It follows its pile while it is open — a message that arrives now appears in this dialog. Only
     * OK closes it: a tap beside it or the back key would throw away what was meant to be read, which
     * is the very fault of the flashes it replaces. One dialog per key: a newer one (opened because
     * this one lay hidden behind another app) takes this one's place.
     */
    private fun showInfo(key: String) {
        infoKey = key
        synchronized(infoDialogs) { infoDialogs.put(key, java.lang.ref.WeakReference(this)) }?.get()
            ?.takeIf { it !== this }?.finish()
        setContent {
            val prefs by ThemeStore.state.collectAsState()
            val piles by InfoPile.piles.collectAsState()
            val pile = piles[key]
            RuleDeckTheme(prefs) {
                if (pile == null) {
                    // Dismissed from elsewhere (another dialog of the same key): nothing left to show.
                    androidx.compose.runtime.LaunchedEffect(Unit) { finish() }
                } else {
                    TextDialog(
                        InfoPile.title(pile), InfoPile.body(pile),
                        okLabel = pile.look.ok.takeIf { it.isNotBlank() } ?: tr("OK"),
                        cancelLabel = null, settingsTargets = emptyList(),
                        icon = dialogIconOf(pile.look.icon), iconColor = pile.look.iconColor,
                        markup = true, size = dialogSizeOf(pile.look.size),
                        textScale = pile.look.textScale.coerceIn(0.5f, 3f),
                        onlyOkCloses = true, iconInTitle = true,
                        onOpenSettings = {},
                        onConfirm = { InfoPile.dismiss(key); finish() },
                        onCancel = {},
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        infoKey?.let { synchronized(infoDialogs) { infoOnScreen.add(it) } }
        com.sysadmindoc.ruledeck.core.dialog.DialogReturn.shown(this)
    }

    /**
     * Open the System settings page that grants the named [CapabilityRequirement], then settle.
     *
     * Settling here is the fix for the dialog "doing nothing". This Activity is declared with an empty
     * `taskAffinity` and `excludeFromRecents`, so once Settings takes the foreground its task is liable
     * to be destroyed — and [onDestroy] would then report a Cancelled the user never chose, failing the
     * task. Worse, a per-minute profile re-raised the modal on top of Settings a moment later, which is
     * what made the button look broken. So: launch, settle explicitly, start the requirement's quiet
     * window, and get out of the way.
     *
     * A settings page that does not resolve is reported rather than swallowed — silence here was the
     * other half of "nothing happens".
     */
    private fun openSettingsFor(reqName: String) {
        val req = runCatching {
            com.sysadmindoc.ruledeck.core.capabilities.CapabilityRequirement.valueOf(reqName)
        }.getOrNull() ?: return
        val intent = com.sysadmindoc.ruledeck.core.capabilities.CapabilityState.settingsIntent(req, this)
        if (intent == null) {
            toast(tr("No settings page for %1\$s", com.sysadmindoc.ruledeck.core.capabilities.CapabilityState.shortLabel(req)))
            return
        }
        val launched = runCatching { startActivity(intent); true }
            .onFailure { AppLogger.warn(TAG, "Could not open settings for $reqName: ${it.message}") }
            .getOrDefault(false)
        if (!launched) {
            toast(tr("Couldn't open %1\$s settings", com.sysadmindoc.ruledeck.core.capabilities.CapabilityState.shortLabel(req)))
            return
        }
        com.sysadmindoc.ruledeck.core.capabilities.CapabilityPrompt.markSentToSettings(req)
        settle(DialogOutcome.Cancelled)
    }

    private fun toast(message: String) {
        android.widget.Toast.makeText(this, message, android.widget.Toast.LENGTH_LONG).show()
    }

    private fun settle(outcome: DialogOutcome) {
        if (!settled) {
            settled = true
            requestId?.let { DialogBridge.complete(it, outcome) }
        }
        finish()
    }

    /**
     * A dialog that belongs to one moment on screen (the right half of a split being built) gives up
     * the moment it is hidden. Covered by another app it could not be answered, yet its action kept
     * waiting until the timeout — and a task in Abort new dropped every new run meanwhile, which is
     * how a buried picker made the split gesture "stop reacting" (2026-10-13).
     */
    override fun onStop() {
        super.onStop()
        infoKey?.let { key ->
            synchronized(infoDialogs) { if (infoDialogs[key]?.get() === this) infoOnScreen.remove(key) }
        }
        if (cancelWhenHidden && !isChangingConfigurations && !isFinishing) settle(DialogOutcome.Cancelled)
        // Hidden behind another app or the launcher, it is out of every list (excludeFromRecents,
        // a task of its own): a notification brings it back (白い熊, 2026-12-15).
        else if (!isChangingConfigurations && !isFinishing) {
            com.sysadmindoc.ruledeck.core.dialog.DialogReturn.hidden(
                this,
                taskId = intent.getLongExtra(EXTRA_TASK_ID, 0L),
                taskName = intent.getStringExtra(EXTRA_TASK_NAME),
                title = intent.getStringExtra(EXTRA_TITLE),
            )
        }
    }

    override fun onDestroy() {
        com.sysadmindoc.ruledeck.core.dialog.DialogReturn.gone(this)
        tag?.let { synchronized(tagged) { if (tagged[it]?.get() === this) tagged.remove(it) } }
        infoKey?.let { key ->
            synchronized(infoDialogs) {
                if (infoDialogs[key]?.get() === this) {
                    infoDialogs.remove(key)
                    infoOnScreen.remove(key)
                }
            }
        }
        // If the user left without choosing, don't leave the action hanging.
        if (!settled) {
            settled = true
            requestId?.let { DialogBridge.cancel(it) }
        }
        super.onDestroy()
    }

    companion object {
        private const val TAG = "DialogActivity"
        const val EXTRA_ID = "id"
        /** Boolean: answer Cancelled as soon as the dialog is hidden (see [onStop]). */
        const val EXTRA_CANCEL_WHEN_HIDDEN = "cancel_when_hidden"
        const val EXTRA_TAG = "tag"                       // a name for `dialog.dismiss`
        const val EXTRA_ON_FIRST_INPUT = "on_first_input" // INPUT, size full: the task run at the first typed character

        private val tagged = HashMap<String, java.lang.ref.WeakReference<DialogActivity>>()

        /**
         * Close the dialog a task named [tag], as if it had been cancelled. False when none is open.
         * Called from any thread.
         */
        fun dismissTagged(tag: String): Boolean {
            val activity = synchronized(tagged) { tagged.remove(tag)?.get() } ?: return false
            activity.runOnUiThread { if (!activity.isFinishing) activity.settle(DialogOutcome.Cancelled) }
            return true
        }
        /** The exported, shell-only alias `am start` uses to open a dialog in a window mode. */
        const val SHELL_ALIAS = "com.opentasker.core.dialog.ShellDialogActivity"
        const val EXTRA_TYPE = "type"
        /** The database id and the name of the task the dialog belongs to (DialogReturn). */
        const val EXTRA_TASK_ID = "task_id"
        const val EXTRA_TASK_NAME = "task_name"
        const val EXTRA_TITLE = "title"
        const val EXTRA_TEXT = "text"
        const val EXTRA_DEFAULT = "default"
        const val EXTRA_ITEMS = "items"
        const val EXTRA_LABELS = "labels" // optional display labels parallel to EXTRA_ITEMS
        const val EXTRA_PARENTS = "parents" // optional parent ids parallel to EXTRA_ITEMS ("" = top-level)
        const val EXTRA_PACKAGES = "packages" // newline-joined package restriction for the app pickers
        const val EXTRA_INCLUDE_SELF = "include_self" // keep this app in an unrestricted app grid
        const val EXTRA_SHOW_MISSING = "show_missing" // restricted grid: tile a package the platform cannot resolve
        const val EXTRA_PRESELECTED = "preselected"
        const val EXTRA_TOGGLES = "toggles" // app grid: labels of option checkboxes (all ticked), read back in Confirmed.toggles
        const val EXTRA_INPUT_TYPE = "input_type"
        const val EXTRA_OK = "ok"
        const val EXTRA_CANCEL = "cancel"
        const val EXTRA_SETTINGS_REQS = "settings_reqs"     // CapabilityRequirement names → deep-link pills
        const val EXTRA_SETTINGS_LABELS = "settings_labels" // parallel labels for the pills
        const val EXTRA_MARKUP = "markup" // TEXT: read the body as the lightweight markup below
        /** The index a text dialog's outcome carries when an `{act:…}` icon closed it; its value is the act's. */
        const val ACT_INDEX = 1
        const val EXTRA_LINKS = "links"   // TEXT with markup: the project whose task names, written 「name」, run on a tap
        const val EXTRA_SIZE = "size"     // TEXT: "normal" (default) / "large" / "full"
        const val EXTRA_TEXT_SCALE = "text_scale" // TEXT: font multiplier, 1 = the theme's own sizes
        const val EXTRA_ICON = "icon"             // TEXT: name of a large icon above the title (dialogIconOf)
        const val EXTRA_ICON_COLOR = "icon_color" // TEXT: a role word or #RRGGBB
        const val EXTRA_ICON_IN_TITLE = "icon_in_title" // TEXT: the icon stands before the title, on its line
        const val EXTRA_DANGER = "danger"         // TEXT: OK is a dangerous answer — drawn in the Delete red
        const val EXTRA_CANCEL_IS_DEFAULT = "cancel_is_default" // TEXT: Cancel is the heavy pill, OK the thin one

        const val TYPE_INPUT = "input"
        const val TYPE_LIST = "list"
        const val TYPE_TEXT = "text"
        const val TYPE_INFO = "info"    // an information dialog: shows the pile of EXTRA_KEY (InfoPile)
        const val EXTRA_KEY = "key"     // INFO: which pile

        // The information dialogs that are open, by key, and those of them that are on the screen
        // (started). A dialog that is open but hidden behind another app cannot be read, so a new
        // message opens a fresh one instead of quietly joining it.
        private val infoDialogs = HashMap<String, java.lang.ref.WeakReference<DialogActivity>>()
        private val infoOnScreen = HashSet<String>()

        /** Whether the information dialog of [key] is in front of the user right now. */
        fun infoIsOnScreen(key: String): Boolean = synchronized(infoDialogs) { key in infoOnScreen }
        const val TYPE_APP_MULTISELECT = "app_multiselect"
        const val TYPE_APP_SINGLESELECT = "app_singleselect"
        const val TYPE_LIST_MULTISELECT = "list_multiselect"
        const val TYPE_FORM = "form"
        const val TYPE_DIRECTORY = "directory" // no dialog: the system directory picker, answered as a path
        const val EXTRA_FORM = "form"   // FORM: the resolved fields, a JSON array (see FormField)
        const val EXTRA_SKIP = "skip"   // FORM: label of the optional middle "leave as it is" button
        /** FORM: the key under which the answers carry the tapped action pill's value. */
        const val FORM_ACTION_KEY = "\u0000action"
    }
}

private val dialogBorderShape = RoundedCornerShape(28.dp)

/** The check boxes here choose entries of a list, so they stay selection marks, in the mark roles. */
@Composable
private fun markColors() = CheckboxDefaults.colors(
    checkedColor = role(UiRole.CHECK_ON),
    uncheckedColor = role(UiRole.CHECK_OFF),
    checkmarkColor = role(UiRole.CHECK_MARK),
)

@Composable
private fun dialogModifier() =
    Modifier.dialogFrame(dialogBorderShape)

@Composable
private fun InputDialog(
    title: String,
    text: String,
    default: String,
    inputType: String,
    okLabel: String,
    cancelLabel: String,
    onConfirm: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var value by remember { mutableStateOf(default) }
    val isPassword = inputType.equals("password", ignoreCase = true)
    val keyboard = when (inputType.lowercase()) {
        "number", "numeric" -> KeyboardType.Number
        "password" -> KeyboardType.Password
        "email" -> KeyboardType.Email
        else -> KeyboardType.Text
    }
    AlertDialog(
        modifier = dialogModifier(),
        onDismissRequest = onCancel,
        title = { if (title.isNotBlank()) Text(title) },
        text = {
            Column {
                if (text.isNotBlank()) Text(text, style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = value,
                    onValueChange = { value = it },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = keyboard),
                    visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                )
            }
        },
        confirmButton = { Button(onClick = { onConfirm(value) }) { Text(okLabel) } },
        dismissButton = { OutlinedButton(onClick = onCancel) { Text(cancelLabel) } },
    )
}

@Composable
private fun ListDialog(
    title: String,
    items: List<String>,
    cancelLabel: String,
    onPick: (Int) -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        modifier = dialogModifier(),
        onDismissRequest = onCancel,
        title = { if (title.isNotBlank()) Text(title) },
        text = {
            // Pills, not plain rows (白い熊, 2026-08-22).
            //
            // A tappable choice that looks like a paragraph reads as a paragraph: the target is
            // invisible until you touch it, and on a confirmation dialog the whole point is that the
            // two options look like things you press. Every other control in this app that takes a
            // choice is an outlined chip — the project filter, the 日本語／英語 switch, the band
            // ladders — so a list dialog rendering flat text is the odd one out rather than the norm.
            Column(
                Modifier.fillMaxWidth().heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items.forEachIndexed { index, item ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            // A row of a picker: its frame and its label are the list's own roles. The
                            // entries are whatever the task lists — pure choices, so no icon column.
                            .border(1.25.dp, role(UiRole.LIST_ROW_FRAME), RoundedCornerShape(22.dp))
                            .clickable { onPick(index) }
                            .padding(horizontal = 18.dp, vertical = 13.dp),
                    ) {
                        Text(
                            item,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = role(UiRole.LIST_LABEL),
                        )
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { OutlinedButton(onClick = onCancel) { Text(cancelLabel) } },
    )
}

@Composable
private fun ListMultiSelectDialog(
    title: String,
    items: List<String>,
    labels: List<String>,
    parents: List<String>,
    preselected: Set<String>,
    okLabel: String,
    cancelLabel: String,
    onConfirm: (List<String>) -> Unit,
    onCancel: () -> Unit,
) {
    var checked by remember { mutableStateOf(preselected.filter { it in items.toSet() }.toSet()) }
    fun childrenOf(id: String): List<String> =
        items.filterIndexed { i, _ -> parents.getOrNull(i)?.trim() == id }
    AlertDialog(
        modifier = dialogModifier(),
        onDismissRequest = onCancel,
        title = { if (title.isNotBlank()) Text(title) },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 380.dp).verticalScroll(rememberScrollState())) {
                // Pinned master toggle: one tap checks everything (or clears everything when
                // already complete) — replaces the confusing "leave empty = all" convention.
                val allChecked = checked.size == items.size
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { checked = if (allChecked) emptySet() else items.toSet() }
                        .padding(vertical = 4.dp),
                ) {
                    Checkbox(checked = allChecked, onCheckedChange = null, colors = markColors())
                    Text(
                        tr("Select all"),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 6.dp),
                    color = role(UiRole.LIST_DIVIDER),
                )
                items.forEachIndexed { index, item ->
                    val isChecked = item in checked
                    val isChild = parents.getOrNull(index)?.trim().orEmpty().isNotEmpty()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                // Toggling a parent carries its sub-options with it.
                                val kids = childrenOf(item)
                                checked = if (isChecked) checked - item - kids.toSet()
                                else checked + item + kids
                            }
                            .padding(vertical = 4.dp, horizontal = if (isChild) 24.dp else 0.dp),
                    ) {
                        Checkbox(checked = isChecked, onCheckedChange = null, colors = markColors())
                        Text(
                            labels.getOrNull(index)?.takeIf { it.isNotBlank() } ?: item,
                            style = if (isChild) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.padding(start = 8.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(items.filter { it in checked }) }) { Text(okLabel) }
        },
        dismissButton = { OutlinedButton(onClick = onCancel) { Text(cancelLabel) } },
    )
}

@Composable
internal fun TextDialog(
    title: String,
    text: String,
    okLabel: String,
    cancelLabel: String?,
    settingsTargets: List<Pair<String, String>>,
    icon: ImageVector? = null,
    iconColor: String = "",
    danger: Boolean = false,
    cancelIsDefault: Boolean = false,
    markup: Boolean,
    size: DialogSize,
    textScale: Float,
    /** An information dialog: a tap beside it and the back key do nothing — only OK closes it. */
    onlyOkCloses: Boolean = false,
    /**
     * The icon stands on the title's own line, before it and at the height of its letters, instead
     * of large above it (白い熊, 2026-11-29). Above is for a question that must stop the hand; a
     * dialog that only informs wants its room for the text.
     */
    iconInTitle: Boolean = false,
    /** With markup: the project whose task names, written 「name」, run on a tap. Blank = no links. */
    linksProject: String = "",
    /** With markup: what a tap on an `{act:…}` icon does with the act's value. Null = the icons are inert. */
    onAct: ((String) -> Unit)? = null,
    /** Something of the caller's own under the text — a switch the answer depends on. */
    extra: (@Composable () -> Unit)? = null,
    onOpenSettings: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
) {
    // The default answer is the heavy pill (3 dp, bold) and the other one the thin pill. A dangerous
    // OK lends the Delete red to its frame and label, and stays unfilled like every pill.
    val okColors = if (danger) destructiveButtonColors() else null
    val okIsMain = !(cancelIsDefault && cancelLabel != null)
    AlertDialog(
        icon = icon?.takeIf { !iconInTitle }?.let { glyph ->
            {
                Icon(
                    glyph,
                    contentDescription = null,
                    modifier = Modifier.size(64.dp * textScale),
                    tint = dialogIconColor(iconColor, danger),
                )
            }
        },
        // A “large” dialog takes its height from its text, and with the platform's width given up
        // nothing stopped it at the screen's edge: a long text pushed the buttons off the screen, and
        // an information dialog, which only OK closes, could then not be closed at all (measured on
        // the phone, 2026-11-29). Bounded, the text scrolls and the buttons stay in sight.
        modifier = dialogModifier().then(size.surfaceModifier()).then(
            if (size == DialogSize.LARGE) {
                Modifier.heightIn(max = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp * 0.9f)
            } else Modifier,
        ),
        // With no cancel button an outside/back dismissal resolves as OK — the only outcome — so the
        // dialog can never get stuck; with a cancel button it keeps the distinct Cancelled outcome.
        onDismissRequest = if (onlyOkCloses) ({}) else if (cancelLabel == null) onConfirm else onCancel,
        // headlineSmall is AlertDialog's own default for this slot, restated so the scale can reach it.
        title = {
            if (icon != null && iconInTitle) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        icon,
                        contentDescription = null,
                        modifier = Modifier.size(34.dp * textScale),
                        tint = dialogIconColor(iconColor, danger),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(title, style = MaterialTheme.typography.headlineSmall.scaledBy(textScale))
                }
            } else if (title.isNotBlank()) {
                Text(title, style = MaterialTheme.typography.headlineSmall.scaledBy(textScale))
            }
        },
        text = {
            // A long body scrolls instead of being clipped — the reason a reference sheet can be shown
            // here at all. The scroll container is height-bounded by the dialog itself (the text slot
            // is weighted), so this changes nothing for a body that already fits.
            // "full" is a page: the body sits in a framed box that takes all the height between the
            // title and the buttons, the text scrolls INSIDE it, and the buttons stand at the very
            // bottom — not floating under a short text with half the dialog empty (白い熊, 2026-11-25).
            val frame = if (size == DialogSize.FULL) {
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .border(1.5.dp, role(UiRole.DIALOG_FRAME), RoundedCornerShape(16.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            } else Modifier
            val scroll = rememberScrollState()
            // Two fingers resize the text itself, so that it wraps anew instead of running off the
            // side (白い熊, 2026-11-29). The gesture is read before the scroll sees it and taken only
            // while two fingers are down; one finger scrolls as ever.
            var zoom by rememberSaveable { mutableFloatStateOf(1f) }
            val bodyScale = textScale * zoom
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = frame
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                val down = event.changes.count { it.pressed }
                                if (down == 0) break
                                if (down >= 2) {
                                    val factor = event.calculateZoom()
                                    if (factor != 1f) zoom = pinchZoom(zoom, factor)
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    }
                    .verticalScroll(scroll),
            ) {
                if (text.isNotBlank()) androidx.compose.runtime.CompositionLocalProvider(LocalMarkupActs provides onAct) {
                    if (markup && linksProject.isNotBlank()) {
                        val context = LocalContext.current
                        val names by androidx.compose.runtime.produceState(emptySet<String>(), linksProject) {
                            value = com.sysadmindoc.ruledeck.core.dialog.MarkupTaskLinks.names(linksProject)
                        }
                        val color = MaterialTheme.colorScheme.primary
                        val links = remember(names, color) {
                            MarkupLinks(names, color) { com.sysadmindoc.ruledeck.core.dialog.MarkupTaskLinks.ask(context, linksProject, it) }
                        }
                        androidx.compose.runtime.CompositionLocalProvider(LocalMarkupLinks provides links) {
                            MarkupBody(text, bodyScale, scroll)
                        }
                    } else if (markup) MarkupBody(text, bodyScale, scroll)
                    else Text(text, style = MaterialTheme.typography.bodyMedium.scaledBy(bodyScale))
                }
                extra?.invoke()
                // One tap-through pill per missing permission → opens its System settings page.
                settingsTargets.forEach { (reqName, label) -> SettingsPill(label) { onOpenSettings(reqName) } }
            }
        },
        // The default answer stands at the right end, where the thumb lands — so with Cancel as the
        // default the two change places: Cancel right and heavy, the dangerous OK left and thin
        // (白い熊, 2026-11-29). The slot called "confirm" is merely the right-hand one.
        confirmButton = {
            if (okIsMain) Button(onClick = onConfirm, colors = okColors) { Text(okLabel) }
            else Button(onClick = onCancel) { Text(cancelLabel.orEmpty()) }
        },
        // An explicitly blank cancel label (dialog.text with cancel="") drops the dismiss button —
        // for acknowledgment-only dialogs where there is nothing to cancel.
        dismissButton = cancelLabel?.let {
            {
                if (okIsMain) OutlinedButton(onClick = onCancel) { Text(it) }
                else OutlinedButton(onClick = onConfirm, colors = okColors) { Text(okLabel) }
            }
        },
        // "large"/"full" have to opt out of the platform's fixed dialog width before any fillMaxWidth
        // on the surface can take effect.
        properties = DialogProperties(
            usePlatformDefaultWidth = size == DialogSize.NORMAL,
            dismissOnBackPress = !onlyOkCloses,
            dismissOnClickOutside = !onlyOkCloses,
        ),
    )
}

// ---------------------------------------------------------------------------------------------
// Text-dialog sizing and markup.
//
// A `dialog.text` is the app's only way to put a page of prose in front of the user, and at the
// platform's default width a reference sheet (which gesture on which edge bar runs which task) is
// unreadable. `size` widens the surface; `markup` gives the body headings, bold and underline so the
// sheet has structure rather than being one grey block.
// ---------------------------------------------------------------------------------------------

/**
 * The icon a `dialog.text` may carry above its title, by the word its `icon` field holds. A word
 * that names none gives no icon — never a broken dialog.
 */
internal fun dialogIconOf(name: String): ImageVector? = when (name.trim().lowercase()) {
    "power", "power_off", "poweroff", "shutdown" -> Icons.Filled.PowerSettingsNew
    "reboot", "restart" -> Icons.Filled.RestartAlt
    "screen", "screen_off", "sleep" -> Icons.Filled.Bedtime
    "warning" -> Icons.Filled.Warning
    "delete" -> Icons.Filled.Delete
    "lock" -> Icons.Filled.Lock
    "question" -> Icons.AutoMirrored.Filled.HelpOutline
    "info" -> Icons.Filled.Info
    // What a message is about, for the icon beside a title (白い熊, 2026-11-29: not the bare “i”).
    "tunnel", "cable" -> Icons.Filled.Cable
    "key" -> Icons.Filled.VpnKey
    "root", "admin" -> Icons.Filled.AdminPanelSettings
    "phone", "relay" -> Icons.Filled.PhoneAndroid
    "signal", "ping" -> Icons.Filled.Sensors
    "sessions", "history" -> Icons.Filled.History
    "state", "status" -> Icons.Filled.Insights
    // What a chapter of a guide is about, for the icon of a `##` heading and of its index chip.
    "apps" -> Icons.Filled.Apps
    "master", "smartphone" -> Icons.Filled.Smartphone
    "sim" -> Icons.Filled.SimCard
    "groups", "chat" -> Icons.Filled.Forum
    "settings" -> Icons.Filled.Settings
    "test", "check" -> Icons.Filled.FactCheck
    "call" -> Icons.Filled.Call
    "add" -> Icons.Filled.AddCircle
    "run", "play" -> Icons.Filled.PlayCircle
    "update", "install" -> Icons.Filled.SystemUpdate
    "workspace", "dashboard" -> Icons.Filled.Dashboard
    "network", "vpn" -> Icons.Filled.VpnLock
    "computer", "pc" -> Icons.Filled.Computer
    "language" -> Icons.Filled.Language
    // What an action icon in a formatted text does (`{act:…}`, 白い熊, 2026-12-21).
    "edit", "rename" -> Icons.Filled.Edit
    "wifi" -> Icons.Filled.Wifi
    "wifi_off" -> Icons.Filled.WifiOff
    "list" -> Icons.AutoMirrored.Filled.List
    "close", "remove" -> Icons.Filled.Close
    "palette", "colour", "color" -> Icons.Filled.Palette
    "place", "here" -> Icons.Filled.Place
    "refresh" -> Icons.Filled.Refresh
    "expand", "open" -> Icons.Filled.ExpandMore
    "collapse" -> Icons.Filled.ExpandLess
    "cart", "shop" -> Icons.Filled.ShoppingCart
    else -> null
}

/**
 * The colour of that icon: a role word (what the dialog is about, as in the menus), a literal
 * `#RRGGBB`, or — left blank — the Delete red for a dangerous question and the dialog's own icon
 * role for every other.
 */
@Composable
private fun dialogIconColor(spec: String, danger: Boolean): Color = when (spec.trim().lowercase()) {
    "" -> role(if (danger) UiRole.DELETE else UiRole.DIALOG_ICON)
    "delete", "danger", "red" -> role(UiRole.DELETE)
    "connect", "green" -> role(UiRole.ICON_CONNECT)
    "message", "blue" -> role(UiRole.ICON_MESSAGE)
    "contact" -> role(UiRole.ICON_CONTACT)
    "share", "orange" -> role(UiRole.ICON_SHARE)
    "block", "rose" -> role(UiRole.ICON_BLOCK)
    "view", "accent" -> role(UiRole.ICON_VIEW)
    "warning" -> role(UiRole.WARNING)
    // The seven section colours of the UI page, by what a chapter is (base, controls, words, frame,
    // reaching out, warning, a brief flash).
    "section_base", "base" -> role(UiRole.SECTION_BASE)
    "section_controls", "controls" -> role(UiRole.SECTION_CONTROLS)
    "section_words", "words" -> role(UiRole.SECTION_WORDS)
    "section_frame", "frame" -> role(UiRole.SECTION_FRAME)
    "section_reach", "reach" -> role(UiRole.SECTION_REACH)
    "section_warning" -> role(UiRole.SECTION_WARNING)
    "section_flash", "flash" -> role(UiRole.SECTION_FLASH)
    else -> runCatching { Color(android.graphics.Color.parseColor(spec.trim())) }
        .getOrElse { role(UiRole.DIALOG_ICON) }
}

/** The text's zoom after one step of a pinch: between a little over half and three times its size. */
internal fun pinchZoom(zoom: Float, factor: Float): Float = (zoom * factor).coerceIn(PINCH_MIN, PINCH_MAX)

internal const val PINCH_MIN = 0.6f
internal const val PINCH_MAX = 3f

/** How much of the screen a text dialog claims. */
internal enum class DialogSize { NORMAL, LARGE, FULL }

internal fun dialogSizeOf(raw: String): DialogSize = when (raw.trim().lowercase()) {
    "large", "big" -> DialogSize.LARGE
    "full", "fullscreen", "max" -> DialogSize.FULL
    else -> DialogSize.NORMAL
}

/** Leave a margin at every size: a dialog flush with the screen edge reads as a broken Activity. */
private fun DialogSize.surfaceModifier(): Modifier = when (this) {
    DialogSize.NORMAL -> Modifier
    DialogSize.LARGE -> Modifier.fillMaxWidth(0.94f)
    DialogSize.FULL -> Modifier.fillMaxWidth(0.96f).fillMaxHeight(0.92f)
}

/**
 * One line of the markup. The syntax is deliberately tiny — it is written by tasks (often assembled
 * by an action, e.g. `scene.gestures`), so anything that needs escaping rules would be a trap:
 *
 *   `# text`   title      `## text` section (underlined)   `### text` / `#### text` sub-headings
 *   `- text`   bullet     `---`     horizontal rule
 *   `::: text` … `:::`   a rounded box titled `text` around the lines between (one level, no nesting)
 *   inline: `**bold**`, `__underline__`, `*italic*`, and a back-quoted span, which is literal
 *   `{badge:TEXT|#fill|#ink|#border}` a badge drawn in full colour, as a form's badge preview
 *   `{act:ICON|COLOUR|VALUE}` an action icon in an outlined circle, and `{act:ICON|COLOUR|VALUE|LABEL}`
 *                         an outlined pill with the icon (which may be left out) and LABEL (白い熊,
 *                         2026-12-21 — a list whose rows carry their own edit / delete icons). A tap
 *                         closes the dialog and hands VALUE to the task (`action_var` of `dialog.text`),
 *                         which acts on it and shows the text again. ICON and COLOUR as for a heading.
 *   `{end}`    at the start of a line: what follows stands at the line's right end (a row of icons)
 *   `::: {color:COLOUR} text` a box whose frame and title take COLOUR
 *   `## {icon:NAME|COLOUR} text` a section whose heading carries an icon at its left (白い熊, 2026-11-29:
 *                         a guide's chapters as the UI page's sections) — NAME as for the dialog's own
 *                         icon, COLOUR a role word (`base`, `controls`, `words`, `frame`, `reach`,
 *                         `warning`, `flash`, or any the dialog icon takes) or `#RRGGBB`
 *   `{index}`  alone on a line: a wrapping row of chips, one per `##` section of the whole text, each
 *              with its section's icon and colour; a tap scrolls to that section
 *   `{fold}`   alone on a line, anywhere: every `##` section folds — closed at first, a tap on its
 *              heading opens or closes it (› closed, ⌄ open), a tap on its chip opens it and scrolls
 *              to it. What stands before the first `##` is always shown.
 *   `{fold:NAME}` the same, and which sections stand open is REMEMBERED under NAME: the dialog opens
 *              the next time as it was left (白い熊, 2026-12-10 — a project's guide, read in parts
 *              over many visits). A section is known by its heading's text, so a guide that gains or
 *              loses a section keeps the others as they were.
 *
 * The literal span is what makes a command writable at all: `**21*number#` in running text lost two
 * of its three asterisks to the italic rule, and `/ussd *#21#` its pair (携帯's guide, 2026-11-17).
 * Between back quotes nothing is read as markup, and the text is set in a fixed-width face so it
 * reads as something to type.
 *
 * A line that matches nothing is body text, so plain text stays plain.
 *
 * Indentation is not written out: it follows the headings. A `##` sits flush, `###` one step in, and
 * a line of content steps in past the heading it belongs to — so the same document reads as a proper
 * outline without the author counting spaces. Two leading spaces on a line add one further step, for
 * the cases the outline cannot know about (a note that belongs under the line above it). A `---`
 * closes the outline and returns to the margin.
 */
private sealed interface MarkupBlock {
    data class Heading(val level: Int, val text: String, val icon: String = "", val iconColor: String = "") : MarkupBlock
    /** The chapter index: one chip per `##` heading of the document. */
    data object Index : MarkupBlock
    /** Marks the whole text as folding; draws nothing itself. [key] not blank: the folds are remembered under it. */
    data class Fold(val key: String = "") : MarkupBlock
    data class Bullet(val text: String, val extraIndent: Int) : MarkupBlock
    data class Body(val text: String, val extraIndent: Int) : MarkupBlock
    data object Rule : MarkupBlock
    data object Blank : MarkupBlock
    /** A titled, bordered group — e.g. the screen-on and screen-off halves of one key in `key.bindings`. */
    data class Boxed(val title: String, val lines: List<MarkupBlock>) : MarkupBlock
}

private const val BOX_FENCE = ":::"

/**
 * Lines, with every `::: title` … `:::` span folded into one [MarkupBlock.Boxed]. An unclosed box runs
 * to the end of the text rather than swallowing its title as body text.
 */
private fun parseMarkup(text: String): List<MarkupBlock> {
    val out = mutableListOf<MarkupBlock>()
    var boxTitle: String? = null
    val boxLines = mutableListOf<MarkupBlock>()
    fun closeBox() {
        val title = boxTitle ?: return
        while (boxLines.lastOrNull() == MarkupBlock.Blank) boxLines.removeAt(boxLines.size - 1)
        while (boxLines.firstOrNull() == MarkupBlock.Blank) boxLines.removeAt(0)
        out += MarkupBlock.Boxed(title, boxLines.toList())
        boxLines.clear()
        boxTitle = null
    }
    for (raw in text.lines()) {
        val trimmed = raw.trim()
        when {
            trimmed == BOX_FENCE -> closeBox()
            trimmed.startsWith("$BOX_FENCE ") -> {
                closeBox()
                boxTitle = trimmed.removePrefix(BOX_FENCE).trim()
            }
            boxTitle != null -> boxLines += parseMarkupLine(raw)
            else -> out += parseMarkupLine(raw)
        }
    }
    closeBox()
    return out
}

private fun parseMarkupLine(raw: String): MarkupBlock {
    val line = raw.trimEnd()
    val trimmed = line.trim()
    // Leading whitespace is an explicit extra step (2 spaces = 1 step); a tab counts as one step.
    val lead = line.takeWhile { it == ' ' || it == '\t' }
    val extra = lead.count { it == '\t' } + lead.count { it == ' ' } / 2
    return when {
        trimmed.isEmpty() -> MarkupBlock.Blank
        trimmed.length >= 3 && trimmed.all { it == '-' } -> MarkupBlock.Rule
        trimmed == "{index}" -> MarkupBlock.Index
        trimmed == "{fold}" -> MarkupBlock.Fold()
        trimmed.startsWith("{fold:") && trimmed.endsWith("}") ->
            MarkupBlock.Fold(trimmed.removePrefix("{fold:").removeSuffix("}").trim())
        trimmed.startsWith("#### ") -> markupHeading(4, trimmed.removePrefix("#### "))
        trimmed.startsWith("### ") -> markupHeading(3, trimmed.removePrefix("### "))
        trimmed.startsWith("## ") -> markupHeading(2, trimmed.removePrefix("## "))
        trimmed.startsWith("# ") -> markupHeading(1, trimmed.removePrefix("# "))
        trimmed.startsWith("- ") -> MarkupBlock.Bullet(trimmed.removePrefix("- "), extra)
        else -> MarkupBlock.Body(trimmed, extra)
    }
}

// `{icon:NAME}` or `{icon:NAME|COLOUR}` at the start of a heading. The closing brace is escaped:
// Android's regex engine rejects a bare one that the JVM accepts.
private val HEADING_ICON_RE = Regex("""^\{icon:([^|\}]*)(?:\|([^\}]*))?\}\s*(.*)$""")

private fun markupHeading(level: Int, raw: String): MarkupBlock.Heading {
    val m = HEADING_ICON_RE.find(raw.trim()) ?: return MarkupBlock.Heading(level, raw)
    return MarkupBlock.Heading(level, m.groupValues[3], m.groupValues[1].trim(), m.groupValues[2].trim())
}

/** A heading's words without the inline markup, for a chip's label. */
private fun plainOf(text: String): String = inlineSpans(text).text

/**
 * Some fonts on the phone have no italic form of the katakana middle dot, and the synthesised slant
 * falls back to a font without the glyph at all — every ` ・ ` in an italic note drew as a NO GLYPH
 * box (白い熊's key list, 2026-10-11). Inside an italic run, the dot is set upright.
 */
private fun AnnotatedString.Builder.appendItalic(text: String) {
    var last = 0
    for ((i, c) in text.withIndex()) {
        if (c != '・') continue
        if (i > last) withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(text.substring(last, i)) }
        append(c)
        last = i + 1
    }
    if (last < text.length) withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(text.substring(last)) }
}

// Ordered alternation: the literal span first, so nothing inside it is read as markup; then `**`
// before `*`, so bold never decays into two italics.
private val INLINE_MARKUP_RE = Regex("""`([^`]+)`|\*\*(.+?)\*\*|__(.+?)__|\*(.+?)\*|「([^」]+)」""")

/** The task names of a text that run on a tap, and what a tap does; see [com.sysadmindoc.ruledeck.core.dialog.MarkupTaskLinks]. */
internal class MarkupLinks(val names: Set<String>, val color: androidx.compose.ui.graphics.Color, val onTap: (String) -> Unit)

internal val LocalMarkupLinks = androidx.compose.runtime.staticCompositionLocalOf<MarkupLinks?> { null }

/** What a tap on an `{act:…}` icon of the text does with the act's value; null where nothing listens. */
internal val LocalMarkupActs = androidx.compose.runtime.staticCompositionLocalOf<((String) -> Unit)?> { null }

private fun inlineSpans(text: String, links: MarkupLinks? = null): AnnotatedString {
    if ('*' !in text && '_' !in text && '`' !in text && (links == null || '「' !in text)) return AnnotatedString(text)
    return buildAnnotatedString {
        var last = 0
        for (m in INLINE_MARKUP_RE.findAll(text)) {
            if (m.range.first > last) append(text.substring(last, m.range.first))
            val literal = m.groupValues[1]
            val bold = m.groupValues[2]
            val underline = m.groupValues[3]
            val quoted = m.groupValues[5]
            when {
                // A task's name: a link when it is one of the names that run, plain text otherwise.
                quoted.isNotEmpty() ->
                    if (links != null && quoted in links.names) {
                        val link = androidx.compose.ui.text.LinkAnnotation.Clickable(
                            tag = quoted,
                            styles = androidx.compose.ui.text.TextLinkStyles(
                                SpanStyle(color = links.color, fontWeight = FontWeight.Bold, textDecoration = TextDecoration.Underline),
                            ),
                        ) { links.onTap(quoted) }
                        append('「')
                        pushLink(link); append(quoted); pop()
                        append('」')
                    } else append(m.value)
                literal.isNotEmpty() ->
                    withStyle(SpanStyle(fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace)) { append(literal) }
                bold.isNotEmpty() -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(bold) }
                underline.isNotEmpty() ->
                    withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) { append(underline) }
                else -> appendItalic(m.groupValues[4])
            }
            last = m.range.last + 1
        }
        if (last < text.length) append(text.substring(last))
    }
}

/**
 * Grow (or shrink) a style by [scale]. lineHeight moves with fontSize — scaling the glyphs alone
 * leaves 1.5× text crammed into 1× leading, which is what makes enlarged text look broken.
 */
private fun TextStyle.scaledBy(scale: Float): TextStyle =
    if (scale == 1f) this else copy(
        fontSize = if (fontSize.isSpecified) fontSize * scale else fontSize,
        lineHeight = if (lineHeight.isSpecified) lineHeight * scale else lineHeight,
    )

/**
 * One indent step, scaled with the text. The UI-customization page steps its rows by 16dp per level
 * ([com.sysadmindoc.ruledeck.ui.screens] `rowStartPadding`); 13dp here, because a dialog on the folded cover
 * panel has a third of that page's width to spend and still owes two full steps.
 */
private fun indentStep(scale: Float) = 13.dp * scale

/** The settings file that remembers, per `{fold:NAME}`, the headings of the sections left open. */
private const val MARKUP_FOLDS = "markup_folds"

@Composable
internal fun MarkupBody(text: String, scale: Float, scroll: ScrollState? = null) {
    val blocks = remember(text) { parseMarkup(text) }
    // Where each `##` section stands inside this column, for the chips of the index to scroll to.
    val sectionTop = remember(text) { mutableStateMapOf<Int, Float>() }
    val folding = remember(text) { blocks.any { it is MarkupBlock.Fold } }
    // Where the open sections are remembered between visits; blank = only while the dialog stands.
    val foldKey = remember(text) { blocks.firstNotNullOfOrNull { (it as? MarkupBlock.Fold)?.key?.ifBlank { null } } }
    val foldStore = LocalContext.current.applicationContext.getSharedPreferences(MARKUP_FOLDS, Context.MODE_PRIVATE)
    // Which sections are open, by the place of their heading.
    val opened = remember(text) {
        mutableStateMapOf<Int, Boolean>().apply {
            val kept = foldKey?.let { foldStore.getStringSet(it, null) }.orEmpty()
            if (kept.isNotEmpty()) blocks.forEachIndexed { at, b ->
                if (b is MarkupBlock.Heading && b.level == 2 && b.text in kept) put(at, true)
            }
        }
    }
    fun keepFolds() {
        val key = foldKey ?: return
        val open = blocks.withIndex()
            .filter { (at, b) -> b is MarkupBlock.Heading && b.level == 2 && opened[at] == true }
            .map { (_, b) -> (b as MarkupBlock.Heading).text }.toSet()
        foldStore.edit().putStringSet(key, open).apply()
    }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxWidth()) {
        // The `##` section the walk is inside, and whether its content is shown.
        var section = -1
        fun hidden() = folding && section >= 0 && opened[section] != true
        // depth = the level of the heading currently in force; content sits one step past it.
        var depth = 0
        var seenSection = false
        var index = 0
        while (index < blocks.size) {
            when (val block = blocks[index]) {
                MarkupBlock.Index -> {
                    val sections = blocks.withIndex().filter { (_, b) -> b is MarkupBlock.Heading && b.level == 2 }
                        .map { (i, b) -> i to (b as MarkupBlock.Heading) }
                    MarkupIndex(sections, scale) { at ->
                        if (folding) { opened[at] = true; keepFolds() }
                        scope.launch {
                            // Let the opened section take its room first, or the scroll stops short.
                            if (folding) { withFrameNanos { }; withFrameNanos { } }
                            val top = sectionTop[at] ?: return@launch
                            scroll?.animateScrollTo(top.toInt())
                        }
                    }
                    index++
                }
                is MarkupBlock.Fold -> index++
                is MarkupBlock.Heading -> {
                    if (block.level == 2) {
                        val at = index
                        section = at
                        Column(Modifier.fillMaxWidth().onGloballyPositioned { sectionTop[at] = it.positionInParent().y }) {
                            MarkupHeading(
                                block, scale, hairlineAbove = seenSection,
                                fold = if (folding) opened[at] == true else null,
                                onFold = { opened[at] = opened[at] != true; keepFolds() },
                            )
                        }
                    } else if (!hidden()) MarkupHeading(block, scale, hairlineAbove = false)
                    if (block.level == 2) seenSection = true
                    depth = block.level
                    index++
                }
                MarkupBlock.Rule -> {
                    section = -1
                    // A rule closes the outline: what follows it (a footer, a second document) is not
                    // filed under the last heading and must not inherit its indent.
                    HorizontalDivider(
                        modifier = Modifier.padding(top = 14.dp, bottom = 12.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    depth = 0
                    // The rule is the separation: a section that follows it is the first of a new
                    // document and gets no hairline of its own above it (it stood between an
                    // information dialog's time and its heading).
                    seenSection = false
                    index++
                }
                MarkupBlock.Blank -> {
                    if (!hidden()) Spacer(Modifier.height(9.dp * scale))
                    index++
                }
                is MarkupBlock.Boxed -> {
                    if (!hidden()) MarkupBox(block, depth, scale)
                    index++
                }
                else -> {
                    // Take the whole run of content belonging to this heading in one go, so the rail
                    // beside it is one continuous line rather than one stub per row.
                    val run = mutableListOf<MarkupBlock>()
                    while (index < blocks.size &&
                        blocks[index] !is MarkupBlock.Heading &&
                        blocks[index] != MarkupBlock.Index &&
                        blocks[index] !is MarkupBlock.Fold &&
                        blocks[index] !is MarkupBlock.Boxed &&
                        blocks[index] != MarkupBlock.Rule
                    ) {
                        run += blocks[index]
                        index++
                    }
                    while (run.isNotEmpty() && run.last() == MarkupBlock.Blank) run.removeAt(run.size - 1)
                    if (!hidden()) MarkupRun(run, depth, scale)
                }
            }
        }
    }
}

/**
 * A heading, in the visual language of the UI-customization page: a `##` is that page's section
 * header — accent-coloured, with a 2dp accent rule as wide as the text itself and a full-width
 * hairline separating it from the section above — and `###`/`####` are its quieter sub-headers.
 */
@Composable
private fun MarkupHeading(
    block: MarkupBlock.Heading,
    scale: Float,
    hairlineAbove: Boolean,
    // null = the section does not fold; else whether it is open.
    fold: Boolean? = null,
    onFold: () -> Unit = {},
) {
    val step = indentStep(scale)
    val indent = step * (block.level - 2).coerceAtLeast(0)
    if (hairlineAbove) {
        HorizontalDivider(
            modifier = Modifier.padding(top = 18.dp),
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
        )
    }
    when (block.level) {
        1, 2 -> {
            val style = (if (block.level == 1) MaterialTheme.typography.headlineSmall
            else MaterialTheme.typography.titleMedium).scaledBy(scale)
            val icon = dialogIconOf(block.icon)
            Row(
                (if (fold != null) Modifier.fillMaxWidth().clickable(onClick = onFold) else Modifier)
                    .padding(start = indent, top = if (hairlineAbove) 12.dp else 2.dp, bottom = 6.dp),
                verticalAlignment = Alignment.Top,
            ) {
                if (icon != null) {
                    // As tall as the heading's own line, as the section icons of the UI page are.
                    val side = labelIconSize(style)
                    Icon(icon, contentDescription = null, modifier = Modifier.size(side),
                        tint = dialogIconColor(block.iconColor.ifBlank { "base" }, danger = false))
                    Spacer(Modifier.width(side / 2))
                }
                // The title takes the room between the icon and the fold mark; inside it the rule is as
                // wide as the words. (Max, not Min: with a CJK heading every character is a break
                // point, so the minimum intrinsic width is one glyph and the rule would shrink to it.)
                Box(if (fold != null) Modifier.weight(1f) else Modifier) {
                    Column(Modifier.width(IntrinsicSize.Max)) {
                        Text(inlineSpans(block.text), style = style, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(3.dp))
                        HorizontalDivider(thickness = 2.dp, color = MaterialTheme.colorScheme.primary)
                    }
                }
                if (fold != null) {
                    // › folded, ⌄ open, at the row's right end — as on the UI page.
                    Text(if (fold) "⌄" else "›", style = style, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(start = 10.dp))
                }
            }
        }
        else -> Text(
            inlineSpans(block.text),
            style = (if (block.level == 3) MaterialTheme.typography.labelLarge
            else MaterialTheme.typography.bodyMedium).scaledBy(scale),
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            // Closer to what it introduces than to what came before it.
            modifier = Modifier.fillMaxWidth().padding(start = indent, top = 10.dp, bottom = 3.dp),
        )
    }
}

/** An icon beside a label: 1.25 × the label's text size, never under 18 dp. */
@Composable
private fun labelIconSize(style: TextStyle, floor: Boolean = true) = with(LocalDensity.current) {
    val side = (style.fontSize * 1.25f).toDp()
    if (floor && side < 18.dp) 18.dp else side
}

/**
 * The chapter index of a long text, in the look of the UI page's chip index: a wrapping row of small
 * outlined chips, one per `##` section, each as wide as its icon and label, the icon in the section's
 * colour. A tap scrolls to the section.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MarkupIndex(sections: List<Pair<Int, MarkupBlock.Heading>>, scale: Float, onJump: (Int) -> Unit) {
    val style = MaterialTheme.typography.labelMedium.scaledBy(scale)
    val frame = MaterialTheme.colorScheme.primary
    FlowRow(
        Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        sections.forEach { (at, heading) ->
            val shape = RoundedCornerShape(50)
            Row(
                Modifier
                    .clip(shape)
                    .border(1.25.dp, frame, shape)
                    .clickable { onJump(at) }
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dialogIconOf(heading.icon)?.let { icon ->
                    val side = labelIconSize(style, floor = false)
                    Icon(icon, contentDescription = null, modifier = Modifier.size(side),
                        tint = dialogIconColor(heading.iconColor.ifBlank { "base" }, danger = false))
                    Spacer(Modifier.width(side / 2))
                }
                Text(plainOf(heading.text), style = style, color = frame)
            }
        }
    }
}

/**
 * The content under a heading: indented one step past it and, from the second step in, tied together
 * by a thin accent rail running down its left edge. The rail is what makes a long list of
 * gesture → task lines read as belonging to the bar named above it rather than floating.
 */
@Composable
private fun MarkupRun(run: List<MarkupBlock>, depth: Int, scale: Float) {
    if (run.isEmpty()) return
    val step = indentStep(scale)
    val steps = (depth - 1).coerceAtLeast(0)
    if (steps == 0) {
        Column(Modifier.fillMaxWidth()) { MarkupLines(run, scale) }
        return
    }
    Row(
        Modifier
            .fillMaxWidth()
            // The rail stands at the PARENT's indent, so the text after it lands exactly on this
            // level's own step — the gutter is spent on the rail rather than added to the indent.
            .padding(start = step * (steps - 1))
            .height(IntrinsicSize.Min),
    ) {
        Box(
            Modifier
                .width(2.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(1.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        )
        Spacer(Modifier.width(step - 2.dp))
        Column(Modifier.weight(1f)) { MarkupLines(run, scale) }
    }
}

/**
 * A `::: title` group: the dialog's own rounded accent border, drawn smaller, around its lines. It
 * stands where the heading's content would start, so two boxes under one `##` read as the two halves
 * of that section; its lines hang one step in from the box title, as content hangs under a heading.
 */
@Composable
private fun MarkupBox(box: MarkupBlock.Boxed, depth: Int, scale: Float) {
    val step = indentStep(scale)
    val shape = RoundedCornerShape(16.dp)
    val tinted = BOX_COLOUR_RE.find(box.title)
    val accent = tinted?.let { dialogIconColor(it.groupValues[1], false) }
    val title = tinted?.groupValues?.get(2) ?: box.title
    Column(
        Modifier
            .fillMaxWidth()
            .padding(start = step * (depth - 2).coerceAtLeast(0), top = 4.dp, bottom = 6.dp)
            .border(1.5.dp, accent ?: role(UiRole.DIALOG_FRAME), shape)
            .padding(horizontal = 12.dp * scale, vertical = 8.dp * scale),
    ) {
        // The title is a line like any other, so it may carry badges and action icons.
        MarkupText(
            title,
            // A coloured box is a card with a name, so its title is one size larger.
            (if (accent != null) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleSmall).scaledBy(scale)
                .copy(fontWeight = FontWeight.Bold, color = accent ?: MaterialTheme.colorScheme.primary),
            scale,
            Modifier.fillMaxWidth().padding(bottom = 4.dp),
        )
        Column(Modifier.fillMaxWidth().padding(start = step)) { MarkupLines(box.lines, scale) }
    }
}

// `{color:COLOUR}` at the start of a box title. The closing brace is escaped, as Android's regex wants.
private val BOX_COLOUR_RE = Regex("""^\{color:([^\}]*)\}\s*(.*)$""")

@Composable
private fun MarkupLines(run: List<MarkupBlock>, scale: Float) {
    val step = indentStep(scale)
    val body = MaterialTheme.typography.bodyMedium.scaledBy(scale)
    run.forEach { block ->
        when (block) {
            MarkupBlock.Blank -> Spacer(Modifier.height(9.dp * scale))
            is MarkupBlock.Bullet -> Row(
                Modifier.fillMaxWidth().padding(start = step * block.extraIndent, bottom = 3.dp),
                // Beside an action icon, which is taller than the text, the bullet sits at mid-height.
                verticalAlignment = if ("{act:" in block.text) Alignment.CenterVertically else Alignment.Top,
            ) {
                Text("•  ", style = body, color = MaterialTheme.colorScheme.primary)
                MarkupText(block.text, body, scale, Modifier)
            }
            is MarkupBlock.Body -> MarkupText(
                block.text,
                body,
                scale,
                Modifier.fillMaxWidth().padding(start = step * block.extraIndent, bottom = 3.dp),
            )
            // Headings and rules are consumed by the caller and never reach a run.
            else -> Unit
        }
    }
}

/**
 * `{badge:TEXT|#fill|#ink|#border}` inside a line draws that badge in full colour, as the form's own
 * preview does (ink and border may be left out). The braces keep it clear of `%variables`.
 */
private val BADGE_MARKUP_RE = Regex("""\{badge:([^|\}]*)\|([^|\}]*)(?:\|([^|\}]*))?(?:\|([^|\}]*))?\}""")

/** `{act:ICON|COLOUR|VALUE}` or `{act:ICON|COLOUR|VALUE|LABEL}`: an icon, or a pill, that hands VALUE to the task. */
private val ACT_MARKUP_RE = Regex("""\{act:([^|\}]*)\|([^|\}]*)\|([^|\}]*)(?:\|([^\}]*))?\}""")
private val INLINE_BLOCK_RE = Regex("""\{(?:badge|act):[^\}]*\}""")
private const val END_MARK = "{end}"

/**
 * One line of text; with a badge or an action icon in it, the pieces flow in a row and wrap together.
 * A line that starts with `{end}` stands at the right end.
 */
@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun MarkupText(raw: String, style: TextStyle, scale: Float, modifier: Modifier) {
    val links = LocalMarkupLinks.current
    val atEnd = raw.startsWith(END_MARK)
    val text = if (atEnd) raw.removePrefix(END_MARK).trimStart() else raw
    if ("{badge:" !in text && "{act:" !in text) {
        Text(
            inlineSpans(text, links),
            style = style,
            modifier = modifier,
            textAlign = if (atEnd) androidx.compose.ui.text.style.TextAlign.End else null,
        )
        return
    }
    val onAct = LocalMarkupActs.current
    androidx.compose.foundation.layout.FlowRow(
        if (atEnd) modifier.fillMaxWidth() else modifier,
        horizontalArrangement = if (atEnd) Arrangement.End else Arrangement.Start,
        verticalArrangement = Arrangement.Center,
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        var last = 0
        for (m in INLINE_BLOCK_RE.findAll(text)) {
            val badge = BADGE_MARKUP_RE.matchEntire(m.value)
            val act = if (badge == null) ACT_MARKUP_RE.matchEntire(m.value) else null
            if (badge == null && act == null) continue      // not one of ours: stays text
            if (m.range.first > last) Text(inlineSpans(text.substring(last, m.range.first), links), style = style)
            if (badge != null) {
                // A badge that names no fill of its own: the opaque mid-tone of a list's second line.
                val fill = parseFormColor(badge.groupValues[2]) ?: role(UiRole.BADGE_GROUND)
                Badge(
                    text = badge.groupValues[1].trim(),
                    fill = fill,
                    ink = parseFormColor(badge.groupValues[3]) ?: androidx.compose.ui.graphics.Color.Black,
                    border = parseFormColor(badge.groupValues[4]) ?: fill,
                    height = 26.dp * scale,
                    stroke = 1.75.dp * scale,
                    fontSize = (14 * scale).toInt(),
                )
            } else if (act != null) {
                MarkupAct(
                    icon = act.groupValues[1],
                    colour = act.groupValues[2],
                    value = act.groupValues[3].trim(),
                    label = act.groupValues[4].trim(),
                    style = style,
                    scale = scale,
                    onAct = onAct,
                )
            }
            last = m.range.last + 1
        }
        if (last < text.length) Text(inlineSpans(text.substring(last), links), style = style)
    }
}

/**
 * An action of a formatted text: an outlined circle around an icon, or an outlined pill with a label.
 * Never filled, like every pill; the frame and the content take the act's colour.
 */
@Composable
private fun MarkupAct(
    icon: String,
    colour: String,
    value: String,
    label: String,
    style: TextStyle,
    scale: Float,
    onAct: ((String) -> Unit)?,
) {
    val color = dialogIconColor(colour, false)
    val glyph = dialogIconOf(icon)
    val shape = RoundedCornerShape(100.dp)
    Row(
        Modifier
            .padding(horizontal = 3.dp * scale, vertical = 3.dp * scale)
            .heightIn(min = 40.dp * scale)
            .widthIn(min = 40.dp * scale)
            .clip(shape)
            .border(1.25.dp * scale, color, shape)
            .then(if (onAct != null) Modifier.clickable { onAct(value) } else Modifier)
            .padding(horizontal = (if (label.isEmpty()) 8.dp else 14.dp) * scale, vertical = 6.dp * scale),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (glyph != null) {
            Icon(glyph, contentDescription = label.ifEmpty { icon }, tint = color, modifier = Modifier.size(22.dp * scale))
        }
        if (label.isNotEmpty()) {
            if (glyph != null) Spacer(Modifier.width(6.dp * scale))
            Text(label, style = style.copy(color = color, fontWeight = FontWeight.Normal))
        }
    }
}

/** The pill that opens a System settings page: an outlined pill like every other, with the › of a row that opens something. */
@Composable
private fun SettingsPill(label: String, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Text(tr("Open %1\$s settings", label), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Text("›", fontWeight = FontWeight.Bold)
    }
}
