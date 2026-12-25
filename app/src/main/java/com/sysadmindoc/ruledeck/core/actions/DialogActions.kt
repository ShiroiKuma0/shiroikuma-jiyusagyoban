package com.sysadmindoc.ruledeck.core.actions

import android.content.Intent
import com.opentasker.core.dialog.DialogActivity
import com.sysadmindoc.ruledeck.core.dialog.DialogBridge
import com.sysadmindoc.ruledeck.core.dialog.DialogOutcome
import com.sysadmindoc.ruledeck.core.dialog.InfoPile
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.core.shizuku.ShizukuShell
import com.sysadmindoc.ruledeck.i18n.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID

// ---------------------------------------------------------------------------------------------
// Wave 4 — dialogs. A suspended action launches the transparent DialogActivity and awaits the
// user's answer via DialogBridge. From a background trigger this needs "display over other apps".
// ---------------------------------------------------------------------------------------------

internal suspend fun showDialog(
    ctx: ActionContext,
    timeoutSec: Int?,
    window: String? = null,
    configure: Intent.() -> Unit,
): DialogOutcome {
    val id = UUID.randomUUID().toString()
    val deferred = DialogBridge.register(id)
    val intent = Intent(ctx.app, DialogActivity::class.java).apply {
        putExtra(DialogActivity.EXTRA_ID, id)
        // MULTIPLE_TASK: the activity has no affinity, so a plain NEW_TASK start found an older dialog
        // still open behind another app and merely brought it forward — the new request was never
        // delivered and its action waited for a dialog that never appeared (measured 2026-10-13).
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        configure()
        // A dialog placed in a window mode belongs to a moment on screen (the half a split is waiting
        // to fill): once it is hidden it answers Cancelled, instead of holding the task until timeout.
        if (window != null) putExtra(DialogActivity.EXTRA_CANCEL_WHEN_HIDDEN, true)
        // Which task waits: named in the notification of a hidden dialog, and found again when the
        // same task is run while its dialog lies hidden (see DialogReturn).
        com.sysadmindoc.ruledeck.core.engine.RunningTasks.current()?.let { run ->
            putExtra(DialogActivity.EXTRA_TASK_ID, run.taskId)
            putExtra(DialogActivity.EXTRA_TASK_NAME, run.name)
        }
    }
    val shown = (window == "split_right" && startInSplitRight(ctx, id, intent)) ||
        runCatching { ctx.app.startActivity(intent) }.isSuccess
    if (!shown) {
        DialogBridge.cancel(id)
        return DialogOutcome.Cancelled
    }
    return if (timeoutSec != null && timeoutSec > 0) {
        withTimeoutOrNull(timeoutSec * 1000L) { deferred.await() }
            ?: run { DialogBridge.cancel(id); DialogOutcome.Cancelled }
    } else {
        deferred.await()
    }
}

/**
 * Open the dialog in the RIGHT half of the split (Huawei mode 101). An app cannot ask for a Huawei
 * window mode itself (the launch option is hidden API), but `am start --windowingMode` can, and the
 * shell holds MANAGE_ACTIVITY_TASKS — the permission guarding [DialogActivity]'s exported alias
 * `ShellDialogActivity`. Only the id crosses the shell; the extras wait in [DialogBridge]. False (and
 * the caller falls back to an ordinary full-screen dialog) without Shizuku or when the start fails.
 */
private suspend fun startInSplitRight(ctx: ActionContext, id: String, intent: Intent): Boolean {
    if (!ShizukuShell.available()) return false
    DialogBridge.putSpec(id, intent.extras ?: return false)
    val command = "am start --windowingMode 101 -f 0x18000000 " +
        "-n '${ctx.app.packageName}/${DialogActivity.SHELL_ALIAS}' --es ${DialogActivity.EXTRA_ID} '$id'"
    val result = runCatching { withContext(Dispatchers.IO) { ShizukuShell.exec(command) } }.getOrNull()
    val out = result?.let { (it.stdout + "\n" + it.stderr) }.orEmpty()
    if (result == null || result.exitCode != 0 || out.contains("Error")) {
        DialogBridge.takeSpec(id)
        ctx.logger("Split-right dialog failed (${out.trim().take(160)}); showing it full screen")
        return false
    }
    return true
}

/** `Input Dialog` (Tasker 360) — prompt for text; store the result. */
class InputDialogAction : Action {
    override val id = "dialog.input"
    override val category = ActionCategory.SYSTEM
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val store = args["store"]?.trim()?.takeIf { it.isNotEmpty() } ?: "input"
        val outcome = showDialog(ctx, args["timeout"]?.toIntOrNull()) {
            putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_INPUT)
            putExtra(DialogActivity.EXTRA_TITLE, args["title"].orEmpty())
            putExtra(DialogActivity.EXTRA_TEXT, args["text"].orEmpty())
            putExtra(DialogActivity.EXTRA_DEFAULT, args["default"].orEmpty())
            putExtra(DialogActivity.EXTRA_INPUT_TYPE, args["input_type"].orEmpty())
            // A note: `size` = full, with the task run at the first typed character, and a name by
            // which another task can close it (`dialog.dismiss`).
            args["size"]?.trim()?.takeIf { it.isNotEmpty() }?.let { putExtra(DialogActivity.EXTRA_SIZE, it) }
            args["on_first_input"]?.trim()?.takeIf { it.isNotEmpty() }?.let { putExtra(DialogActivity.EXTRA_ON_FIRST_INPUT, it) }
            args["tag"]?.trim()?.takeIf { it.isNotEmpty() }?.let { putExtra(DialogActivity.EXTRA_TAG, it) }
            args["ok"]?.takeIf { it.isNotBlank() }?.let { putExtra(DialogActivity.EXTRA_OK, it) }
            args["cancel"]?.takeIf { it.isNotBlank() }?.let { putExtra(DialogActivity.EXTRA_CANCEL, it) }
        }
        // Confirmed-but-empty and cancelled both store "", so a task could not tell "the user
        // cleared this on purpose" from "the user backed out" — which makes deleting a saved value
        // impossible. <store>_ok separates them.
        when (outcome) {
            is DialogOutcome.Confirmed -> {
                ctx.variables.set(store, outcome.value)
                ctx.variables.set("${store}_ok", "true")
            }
            DialogOutcome.Cancelled -> {
                ctx.variables.set(store, "")
                ctx.variables.set("${store}_ok", "false")
            }
        }
        ctx.logger("Input dialog → %$store")
        return ActionResult.Success
    }
}

/**
 * Close the dialog another task opened under the name `tag` — it answers as if cancelled. Skip when
 * no such dialog is open. (A voice memo that ends by the key closes its own note dialog this way.)
 */
class DismissDialogAction : Action {
    override val id = "dialog.dismiss"
    override val category = ActionCategory.SYSTEM
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val tag = args["tag"]?.trim().orEmpty()
        if (tag.isEmpty()) return ActionResult.Failure("missing tag")
        return if (DialogActivity.dismissTagged(tag)) ActionResult.Success else ActionResult.Skip
    }
}

/**
 * Run a task by its name from outside a task — a dialog's hook, a recorder's end. Fire and forget:
 * the outcome goes to the run log.
 */
internal fun runTaskByName(app: android.content.Context, name: String, source: String, variables: Map<String, String> = emptyMap()) {
    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.SupervisorJob() + kotlinx.coroutines.Dispatchers.IO).launch {
        val answer = runCatching {
            com.sysadmindoc.ruledeck.core.automation.SisterTaskRunner.run(app.applicationContext, source, name, "", variables)
        }.getOrElse { "ERROR:${it.message}" }
        com.sysadmindoc.ruledeck.core.engine.RunTrace.line("$source → '$name': $answer")
    }
}

/** `List Dialog` (Tasker 378) — pick one item; store its text and index. */
class ListDialogAction : Action {
    override val id = "dialog.list"
    override val category = ActionCategory.SYSTEM
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val store = args["store"]?.trim()?.takeIf { it.isNotEmpty() } ?: "selected"
        val separator = args["separator"]?.takeUnless { it.isNullOrEmpty() } ?: ","
        val items = args["items"].orEmpty().split(separator).map { it.trim() }.filter { it.isNotEmpty() }
        if (items.isEmpty()) return ActionResult.Failure("no items to show")
        val outcome = showDialog(ctx, args["timeout"]?.toIntOrNull()) {
            putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_LIST)
            putExtra(DialogActivity.EXTRA_TITLE, args["title"].orEmpty())
            putExtra(DialogActivity.EXTRA_ITEMS, items.toTypedArray())
        }
        when (outcome) {
            is DialogOutcome.Confirmed -> {
                ctx.variables.set(store, outcome.value)
                args["store_index"]?.trim()?.takeIf { it.isNotEmpty() }
                    ?.let { ctx.variables.set(it, outcome.index.toString()) }
            }
            DialogOutcome.Cancelled -> ctx.variables.set(store, "")
        }
        ctx.logger("List dialog → %$store")
        return ActionResult.Success
    }
}

/**
 * Pick apps with the multi-select grid, PRE-TICKING the packages already in [variable] (shown first),
 * then write the chosen packages back to [variable], joined by [separator] (default a space). Cancel
 * leaves the variable untouched. Handy for editing an app list like a clock blacklist in one tap.
 */
class PickAppsToVariableAction : Action {
    override val id = "app.pickmulti"
    override val category = ActionCategory.APP
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val name = args["variable"]?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() }
            ?: return ActionResult.Failure("variable name is required")
        val separator = args["separator"]?.takeUnless { it.isNullOrEmpty() } ?: " "
        val current = ctx.variables.get(name).orEmpty()
        val preselected = current.split(Regex("\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
        val outcome = showDialog(ctx, args["timeout"]?.toIntOrNull()) {
            putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_APP_MULTISELECT)
            putExtra(DialogActivity.EXTRA_TITLE, args["title"].orEmpty())
            putExtra(DialogActivity.EXTRA_PRESELECTED, preselected.joinToString("\n"))
            putExtra(
                DialogActivity.EXTRA_INCLUDE_SELF,
                args["include_self"]?.trim()?.lowercase() in setOf("true", "1", "yes", "on"),
            )
        }
        when (outcome) {
            is DialogOutcome.Confirmed -> {
                val pkgs = outcome.value.split("\n").filter { it.isNotBlank() }
                    .map { it.split("\t", limit = 2)[0].trim() }.filter { it.isNotEmpty() }
                ctx.variables.set(name, pkgs.joinToString(separator))
                ctx.logger("Picked ${pkgs.size} apps → %$name")
            }
            DialogOutcome.Cancelled -> ctx.logger("App pick cancelled; %$name unchanged")
        }
        return ActionResult.Success
    }
}

/**
 * Pick ONE app from the icon-tile grid (the app.pickmulti UI in single-tap mode), optionally
 * restricted to the packages in [packages] (separator: whitespace). The picked package lands in
 * [store] (default "picked"); cancel stores "".
 */
class PickAppDialogAction : Action {
    override val id = "app.pick"
    override val category = ActionCategory.APP
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val store = args["store"]?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() } ?: "picked"
        val packages = args["packages"].orEmpty().split(Regex("\\s+")).map { it.trim() }.filter { it.isNotEmpty() }
        val window = args["window"]?.trim()?.lowercase()?.takeIf { it.isNotEmpty() && it != "fullscreen" }
        val outcome = showDialog(ctx, args["timeout"]?.toIntOrNull(), window) {
            putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_APP_SINGLESELECT)
            putExtra(DialogActivity.EXTRA_TITLE, args["title"].orEmpty())
            putExtra(DialogActivity.EXTRA_PACKAGES, packages.joinToString("\n"))
        }
        when (outcome) {
            is DialogOutcome.Confirmed -> ctx.variables.set(store, outcome.value)
            DialogOutcome.Cancelled -> ctx.variables.set(store, "")
        }
        ctx.logger("App pick → %$store")
        return ActionResult.Success
    }
}

/**
 * Multi-select an arbitrary item list with checkboxes, PRE-TICKING the values already in [variable],
 * then write the chosen values back to [variable], joined by [separator] (default a comma). Optional
 * parallel [labels] give each value a display label (e.g. category ids with human names). Cancel
 * leaves the variable untouched. The string-list sibling of app.pickmulti.
 */
class PickListToVariableAction : Action {
    override val id = "dialog.pickmulti"
    override val category = ActionCategory.SYSTEM
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val name = args["variable"]?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() }
            ?: return ActionResult.Failure("variable name is required")
        val separator = args["separator"]?.takeUnless { it.isNullOrEmpty() } ?: ","
        val items = args["items"].orEmpty().split(separator).map { it.trim() }.filter { it.isNotEmpty() }
        if (items.isEmpty()) return ActionResult.Failure("no items to show")
        val labels = args["labels"].orEmpty().split(separator).map { it.trim() }
        val parents = args["parents"].orEmpty().split(separator).map { it.trim() }
        val current = ctx.variables.get(name).orEmpty()
        val preselected = current.split(separator).map { it.trim() }.filter { it.isNotEmpty() }
        val outcome = showDialog(ctx, args["timeout"]?.toIntOrNull()) {
            putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_LIST_MULTISELECT)
            putExtra(DialogActivity.EXTRA_TITLE, args["title"].orEmpty())
            putExtra(DialogActivity.EXTRA_ITEMS, items.toTypedArray())
            if (labels.any { it.isNotEmpty() }) {
                putExtra(DialogActivity.EXTRA_LABELS, labels.toTypedArray())
            }
            if (parents.any { it.isNotEmpty() }) {
                putExtra(DialogActivity.EXTRA_PARENTS, parents.toTypedArray())
            }
            putExtra(DialogActivity.EXTRA_PRESELECTED, preselected.joinToString("\n"))
        }
        when (outcome) {
            is DialogOutcome.Confirmed -> {
                val picked = outcome.value.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
                ctx.variables.set(name, picked.joinToString(separator))
                ctx.logger("Picked ${picked.size} items → %$name")
            }
            DialogOutcome.Cancelled -> ctx.logger("List pick cancelled; %$name unchanged")
        }
        return ActionResult.Success
    }
}

/**
 * Pick a DIRECTORY with the system picker and store its real path (白い熊, 2026-11-17 — 携帯's clean
 * export goes “to a directory picked on the phone”). Cancel stores "" — the task decides what an
 * unanswered question means — and `%<store>_ok` says true/false, so a task need not compare against
 * an empty string. Only places on the phone's own storage have a path; anything else counts as cancel.
 */
class PickDirectoryAction : Action {
    override val id = "dialog.pickdir"
    override val category = ActionCategory.SYSTEM
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val store = args["store"]?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() } ?: "dir"
        val outcome = showDialog(ctx, args["timeout"]?.toIntOrNull()) {
            putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_DIRECTORY)
        }
        val path = (outcome as? DialogOutcome.Confirmed)?.value.orEmpty()
        ctx.variables.set(store, path)
        ctx.variables.set("${store}_ok", path.isNotEmpty().toString())
        ctx.logger(if (path.isEmpty()) "Directory pick cancelled" else "Directory → %$store = $path")
        return ActionResult.Success
    }
}

/**
 * `Text Dialog` (Tasker 377) — show text with OK/Cancel; store which was pressed.
 *
 * `size` ("normal" / "large" / "full") and `markup` turn the same action into a readable page: a
 * reference sheet needs the width, and headings/bold/underline, that the default narrow dialog of
 * unstyled text cannot give it. Both default off, so every existing dialog looks exactly as before.
 *
 * A question that must not be answered by accident (白い熊, 2026-11-29 — power off and reboot, run
 * from a launcher shortcut): `icon` puts a large coloured icon above the title (a name from
 * [com.opentasker.core.dialog.dialogIconOf]; `icon_color` is a role word or `#RRGGBB`), `danger`
 * lends the OK pill the Delete red, and `default_button` = `cancel` makes Cancel the heavy pill —
 * OK is then the thin one. Back, a tap outside and the timeout already mean Cancel.
 *
 * `action_var` names the variable that gets the value of an `{act:…}` icon of a formatted text when
 * a tap on it closed the dialog, and is emptied otherwise — the task acts on it and shows the text
 * again (白い熊, 2026-12-21: a list of shops with edit, Wi-Fi and delete on each row).
 */
class TextDialogAction : Action {
    override val id = "dialog.text"
    override val category = ActionCategory.SYSTEM
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val outcome = showDialog(ctx, args["timeout"]?.toIntOrNull()) {
            putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_TEXT)
            putExtra(DialogActivity.EXTRA_TITLE, inAppLanguage(args, "title"))
            putExtra(DialogActivity.EXTRA_TEXT, inAppLanguage(args, "text"))
            putExtra(DialogActivity.EXTRA_OK, inAppLanguage(args, "ok"))
            putExtra(DialogActivity.EXTRA_CANCEL, inAppLanguage(args, "cancel"))
            putExtra(
                DialogActivity.EXTRA_MARKUP,
                args["markup"]?.trim()?.lowercase() in setOf("true", "1", "yes", "on"),
            )
            putExtra(DialogActivity.EXTRA_LINKS, args["links"]?.trim().orEmpty())
            putExtra(DialogActivity.EXTRA_SIZE, args["size"].orEmpty())
            // Unset or unreadable (an unexpanded "%Sheet_Scale" before its settings task has ever
            // run) means the theme's own sizes — never a broken dialog.
            putExtra(DialogActivity.EXTRA_TEXT_SCALE, args["text_scale"]?.trim()?.toFloatOrNull() ?: 1f)
            putExtra(DialogActivity.EXTRA_ICON, args["icon"]?.trim().orEmpty())
            putExtra(DialogActivity.EXTRA_ICON_COLOR, args["icon_color"]?.trim().orEmpty())
            putExtra(DialogActivity.EXTRA_ICON_IN_TITLE, truthy(args["icon_in_title"]))
            putExtra(
                DialogActivity.EXTRA_DANGER,
                args["danger"]?.trim()?.lowercase() in setOf("true", "1", "yes", "on"),
            )
            putExtra(
                DialogActivity.EXTRA_CANCEL_IS_DEFAULT,
                args["default_button"]?.trim()?.lowercase() == "cancel",
            )
        }
        // An `{act:…}` icon of the text closed the dialog: its value goes to `action_var`, and the
        // dialog counts as neither OK nor Cancel for `store` — which then says "action".
        val act = (outcome as? DialogOutcome.Confirmed)?.takeIf { it.index == DialogActivity.ACT_INDEX }?.value
        args["action_var"]?.trim()?.removePrefix("%")?.takeIf { it.isNotEmpty() }?.let { ctx.variables.set(it, act.orEmpty()) }
        args["store"]?.trim()?.takeIf { it.isNotEmpty() }?.let { store ->
            ctx.variables.set(store, if (act != null) "action" else if (outcome is DialogOutcome.Confirmed) "true" else "false")
        }
        ctx.logger("Text dialog: ${if (act != null) "action" else if (outcome is DialogOutcome.Confirmed) "OK" else "Cancel"}")
        return ActionResult.Success
    }
}

/**
 * `Information Dialog` — put a message where it stays until it has been read (白い熊, 2026-11-29).
 *
 * For what a flash is too short for: the answer of a tunnel, a relay phone's note. The task does
 * not wait. The dialog has OK and nothing else, and only OK closes it. A message posted under a
 * "key" whose dialog has not been closed yet joins that dialog, the newest first, each under its
 * time — see [InfoPile]. The body is formatted text, as a Text Dialog's with `markup`.
 *
 * Args: "key" (default `info`), "title", "text" (blank = show again what is waiting under the key,
 * if anything), "icon", "icon_color", "size", "text_scale", "ok", "var" (optional: how many messages
 * the dialog holds now).
 */
class InfoDialogAction : Action {
    override val id = "dialog.info"
    override val category = ActionCategory.SYSTEM
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val key = args["key"]?.trim()?.takeIf { it.isNotEmpty() } ?: "info"
        val waiting = InfoPile.pile(key)
        val text = args["text"].orEmpty()
        // A call without a text only asks to see the pile again, and must not rename it.
        val look = if (text.isBlank() && waiting != null) waiting.look else InfoPile.Look(
            title = args["title"].orEmpty(),
            icon = args["icon"]?.trim().orEmpty(),
            iconColor = args["icon_color"]?.trim().orEmpty(),
            size = args["size"]?.trim().orEmpty(),
            textScale = args["text_scale"]?.trim()?.toFloatOrNull() ?: 1f,
            ok = args["ok"].orEmpty(),
        )
        val any = InfoPile.post(key, look, text)
        args["var"]?.trim()?.takeIf { it.isNotEmpty() }?.let { ctx.variables.set(it, (InfoPile.pile(key)?.entries?.size ?: 0).toString()) }
        if (!any) {
            ctx.logger("Information dialog “$key”: nothing is waiting")
            return ActionResult.Success
        }
        // On the screen already: the dialog follows its pile and has the message by now.
        if (DialogActivity.infoIsOnScreen(key)) return ActionResult.Success
        val intent = Intent(ctx.app, DialogActivity::class.java).apply {
            putExtra(DialogActivity.EXTRA_ID, "info:$key")
            putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_INFO)
            putExtra(DialogActivity.EXTRA_KEY, key)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        }
        // A dialog that cannot be opened loses nothing: the pile keeps the message for the next one.
        runCatching { ctx.app.startActivity(intent) }
            .onFailure { ctx.logger("Information dialog “$key” could not be opened: ${it.message}") }
        return ActionResult.Success
    }
}

/**
 * Many labelled settings in ONE dialog (白い熊, 2026-11-01) — the settings tasks' replacement for a
 * chain of one-question dialogs.
 *
 * [fields] is a JSON array of field objects. Each settable field names the VARIABLE it edits
 * (`"var"`): the form opens on that variable's current value (or `"default"` when it is empty) and
 * writes it back only on OK, so a form is its own load and save and nothing has to be quoted into the
 * JSON at run time. A choice reads its options either literally (`"options"`, `"values"`) or from
 * array variables (`"options_array"`, `"values_array"` — e.g. a provider.call result), optionally
 * headed by a `"none"` option whose value is empty. See [com.sysadmindoc.ruledeck.core.dialog.FormField] for the
 * field types. `%<prefix>_button` says how it closed: ok, skip or cancel.
 *
 * Every field may carry an `"icon"`, and a `"section"` a `"color"` that its rows' icons take too.
 * A `"number"` (`min`, `max`, `step`, `unit`, `decimals`) writes the number as plain text, a
 * `"time"` writes `HH:mm`, and a `"preview"` (`kind`, `height`) shows a live view registered with
 * [com.sysadmindoc.ruledeck.core.dialog.FormPreviews] and writes nothing. `"key"` may stand for `"var"`.
 */
class FormDialogAction : Action {
    override val id = "dialog.form"
    override val category = ActionCategory.SYSTEM
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val prefix = args["prefix"]?.trim()?.takeIf { it.isNotEmpty() } ?: "form"
        val spec = runCatching { org.json.JSONArray(args["fields"].orEmpty()) }.getOrElse {
            return ActionResult.Failure("fields is not a JSON array: ${it.message}")
        }
        val resolved = org.json.JSONArray()
        for (i in 0 until spec.length()) {
            val f = spec.optJSONObject(i) ?: continue
            val o = org.json.JSONObject(f.toString())
            // "var" names the variable; "key" is read as the same word.
            val name = f.optString("var").ifEmpty { f.optString("key") }.removePrefix("%")
            if (name.isNotEmpty()) {
                o.put("var", name)
                val current = ctx.variables.get(name).orEmpty()
                o.put("value", current.ifEmpty { f.optString("default") })
            }
            // `multi` takes its options as `choice` does; it has no `none` — nothing on is its empty value.
            val multi = f.optString("type") == "multi"
            if (f.optString("type") == "choice" || multi) {
                val opts = f.optString("options_array").takeIf { it.isNotBlank() }
                    ?.let { ctx.variables.getArrayItems(it.removePrefix("%")) }
                    ?: f.optJSONArray("options")?.let { a -> (0 until a.length()).map { a.optString(it) } }
                    ?: emptyList()
                val vals = f.optString("values_array").takeIf { it.isNotBlank() }
                    ?.let { ctx.variables.getArrayItems(it.removePrefix("%")) }
                    ?: f.optJSONArray("values")?.let { a -> (0 until a.length()).map { a.optString(it) } }
                    ?: opts
                val none = f.optString("none").takeIf { it.isNotEmpty() && !multi }
                // A blank label would draw as an empty row — an untitled Jami one-to-one conversation
                // has no title at all — so it shows as untitled plus the start of its value instead.
                val named = opts.mapIndexed { i, label ->
                    label.ifBlank { tr("(untitled)") + " · " + vals.getOrNull(i).orEmpty().take(8) }
                }
                // "sort": "alpha" — a long list (conversations) in an order one can find things in:
                // titles that start with a digit first, then the rest alphabetically, untitled last.
                val order = if (f.optString("sort") == "alpha") {
                    val collator = java.text.Collator.getInstance()
                    opts.indices.sortedWith(
                        compareBy<Int> { i ->
                            val first = opts[i].trim().firstOrNull()
                            when {
                                first == null -> 2
                                first.isDigit() -> 0
                                else -> 1
                            }
                        }.thenComparator { a, b -> collator.compare(opts[a].trim(), opts[b].trim()) },
                    )
                } else {
                    opts.indices.toList()
                }
                o.put("options", org.json.JSONArray(listOfNotNull(none) + order.map { named[it] }))
                o.put(
                    "values",
                    org.json.JSONArray(listOfNotNull(none?.let { "" }) + order.map { vals.getOrNull(it).orEmpty() }),
                )
            }
            resolved.put(o)
        }
        val outcome = showDialog(ctx, args["timeout"]?.toIntOrNull()) {
            putExtra(DialogActivity.EXTRA_TYPE, DialogActivity.TYPE_FORM)
            putExtra(DialogActivity.EXTRA_TITLE, args["title"].orEmpty())
            putExtra(DialogActivity.EXTRA_TEXT, args["text"].orEmpty())
            putExtra(DialogActivity.EXTRA_FORM, resolved.toString())
            args["ok"]?.takeIf { it.isNotBlank() }?.let { putExtra(DialogActivity.EXTRA_OK, it) }
            args["cancel"]?.takeIf { it.isNotBlank() }?.let { putExtra(DialogActivity.EXTRA_CANCEL, it) }
            args["skip"]?.takeIf { it.isNotBlank() }?.let { putExtra(DialogActivity.EXTRA_SKIP, it) }
        }
        var tapped = ""
        val button = when {
            outcome !is DialogOutcome.Confirmed -> "cancel"
            outcome.index == 1 -> "skip"
            else -> {
                // OK, or an action pill (index 2): either way the fields are written back, so that
                // nothing set in the form is lost when a pill closes it.
                val answers = runCatching { org.json.JSONObject(outcome.value) }.getOrNull()
                answers?.keys()?.forEach { k ->
                    if (k != DialogActivity.FORM_ACTION_KEY) ctx.variables.set(k, answers.optString(k))
                }
                tapped = answers?.optString(DialogActivity.FORM_ACTION_KEY).orEmpty()
                if (outcome.index == 2) "action" else "ok"
            }
        }
        ctx.variables.set("${prefix}_action", tapped)
        ctx.variables.set("${prefix}_button", button)
        ctx.logger("Form dialog → $button")
        return ActionResult.Success
    }
}

/**
 * [key] in the app's language: `<key>_<language>` (`text_cs`, `ok_cs`) when the dialog carries one for
 * the language the app is shown in, else [key] itself (白い熊, 2026-12-10). So one dialog serves several
 * languages and follows the app's language setting — a guide has no language setting of its own.
 * A blank translation counts as none.
 */
internal fun inAppLanguage(args: Map<String, String>, key: String): String {
    val language = java.util.Locale.getDefault().language
    return args["${key}_$language"]?.takeIf { it.isNotBlank() } ?: args[key].orEmpty()
}
