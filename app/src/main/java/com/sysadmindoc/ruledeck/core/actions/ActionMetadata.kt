package com.sysadmindoc.ruledeck.core.actions

/**
 * Metadata describing the arguments required/optional for an Action.
 * Used to build dynamic forms in the UI.
 */
data class ActionField(
    val key: String,                    // argument key in ActionSpec.args
    val label: String,                  // UI label
    val fieldType: FieldType = FieldType.TEXT,
    val required: Boolean = false,
    val hint: String? = null,
    // For DROPDOWN: the selectable values. The field stays free-text (so it can be a %variable); these
    // just populate the picker. Empty = a plain text field with no picker.
    val options: List<String> = emptyList(),
    // When true, a TEXT field also shows a folder icon that opens the system directory/file picker and
    // fills the field with the chosen filesystem path — so paths don't have to be typed by hand.
    val pathPicker: Boolean = false,
    /**
     * Explicit display sensitivity, from upstream's argument-redaction work. `null` defers to the name
     * heuristic in [ActionArgumentSensitivity] so unknown keys still fail closed; `false` marks a
     * structurally useful field the heuristic would over-mask (a variable name, a file path). Adopted
     * WITHOUT upstream's @StringRes conversion — the fork keeps its inline copy.
     */
    val sensitive: Boolean? = null,
    /**
     * A longer note behind an “i” icon beside the field — what the short hint has no room for
     * (limits, what to use instead). One sentence per entry; each is translated by itself. Drawn for
     * a CHECKBOX field.
     */
    val info: List<String> = emptyList(),
)

enum class FieldType {
    TEXT,           // plain text input
    NUMBER,         // numeric input
    DROPDOWN,       // select from predefined values
    CHECKBOX,       // boolean toggle
    MULTILINE,      // multi-line text area
    COLOR,          // #AARRGGBB via a 4-slider RGBA picker (blank = use default)
    WIDGET_LAYOUT,  // widget layout JSON, edited with the full visual editor (+ Tasker import)
    APP_PACKAGE,    // editable text (a package name or %var) plus an installed-apps picker button
}

data class ActionMetadata(
    val id: String,                     // e.g. "notify.show"
    val name: String,                   // e.g. "Show Notification"
    val description: String,            // Human-readable description
    val category: String,               // e.g. "Notification", "Settings"
    val fields: List<ActionField> = emptyList(),
)

/**
 * Registry of action metadata for UI form generation.
 */
object ActionMetadataRegistry {
    private val byId = mutableMapOf<String, ActionMetadata>()

    fun register(metadata: ActionMetadata) {
        byId[metadata.id] = metadata
        // Bridge to upstream's catalogue binding. The fork keeps its inline-string metadata rather
        // than upstream's fully @StringRes version — 2 900 lines of labels the fork writes in place,
        // several of them Japanese — so this registry stays the source of truth. Binding the same
        // object into the ActionDefinition as well keeps ActionDefinition.metadata answerable for
        // any upstream code path that reads metadata through the catalogue instead of through here.
        ActionCatalog.get(metadata.id)?.bindMetadata(metadata)
    }

    fun get(id: String): ActionMetadata? = byId[id]

    fun all(): Collection<ActionMetadata> = byId.values

    fun byCategory(category: String): List<ActionMetadata> =
        byId.values.filter { it.category == category }
}

// ============ Built-in Action Metadata ============

fun registerActionMetadata() {
    // Built-in actions
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.show",
            name = "Show Notification",
            description = "Post a notification with channel, persistence, and replacement controls",
            category = "Notification",
            fields = listOf(
                ActionField("title", "Title", required = true, hint = "Notification title"),
                ActionField("text", "Message", FieldType.MULTILINE, hint = "Notification body"),
                ActionField("channel", "Channel", FieldType.DROPDOWN, hint = "quiet / default / urgent / top (high in the shade, silent)"),
                ActionField("persistent", "Persistent", FieldType.CHECKBOX, hint = "Keep until cancelled"),
                ActionField("tag", "Tag", hint = "Replacement tag (same tag replaces)"),
                ActionField("id", "ID", FieldType.NUMBER, hint = "Notification ID (same ID replaces)"),
                ActionField("group", "Group", hint = "notifications of one group stay together in the panel. Empty: the urgent channel stands by itself, the others are bundled by the system"),
                ActionField("tap_task", "Tap task", hint = "Task to run when the notification body is tapped (works collapsed)"),
                ActionField("button1_label", "Button 1 label", hint = "Action button label"),
                ActionField("button1_task", "Button 1 task", hint = "Task name to run on tap"),
                ActionField("button2_label", "Button 2 label", hint = "Second button label"),
                ActionField("button2_task", "Button 2 task", hint = "Task name to run on tap"),
                ActionField("button3_label", "Button 3 label", hint = "Third button label"),
                ActionField("button3_task", "Button 3 task", hint = "Task name to run on tap"),
            )
        )
    )
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.cancel",
            name = "Cancel Notification",
            description = "Cancel a notification by tag and/or ID",
            category = "Notification",
            fields = listOf(
                ActionField("tag", "Tag", hint = "Notification tag to cancel"),
                ActionField("id", "ID", FieldType.NUMBER, hint = "Notification ID to cancel"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.dismiss",
            name = "Dismiss App Notifications",
            description = "Cancel another app's notifications by package, or one notification by its key (needs notification access)",
            category = "Notification",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app whose notifications to dismiss, or type a package / %var"),
                ActionField("key", "Only this notification", hint = "%NOTIF_KEY of a notification trigger — dismiss just that one; empty = all of the app's"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.open",
            name = "Open App Notification",
            description = "Open another app's newest notification as a tap would (needs notification access)",
            category = "Notification",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app whose notification to open, or type a package / %var"),
                ActionField("text", "Containing", hint = "only a notification whose title or body contains this; blank = the newest"),
                ActionField("wake", "Wake screen", FieldType.DROPDOWN, hint = "true turns the screen on first (needs Shizuku)", options = listOf("false", "true")),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "var.set",
            name = "Set Variable",
            description = "Set a variable to a new value",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Variable name", required = true, hint = "%var name"),
                ActionField("value", "Value", required = true, hint = "Supports %expansion", pathPicker = true),
            )
        )
    )

    // ---- Upstream 0.2.75/77 additions: structured data, date-time, and text/regex packs ----

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "data.read",
            name = "Read Data",
            description = "Parse JSON, CSV or XML text into variables (with an optional path selector)",
            category = "Variable",
            fields = listOf(
                ActionField("source", "Source text", required = true, hint = "The JSON/CSV/XML text (usually a %var)"),
                ActionField("format", "Format", FieldType.DROPDOWN, hint = "auto (default), json, csv or xml", options = listOf("auto", "json", "csv", "xml")),
                ActionField("path", "Path selector", hint = "e.g. items[0].name, a CSV column, or root/item/name"),
                ActionField("var", "Result variable", hint = "Also sets %var_count for arrays"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "datetime.format",
            name = "Format Date/Time",
            description = "Format epoch milliseconds as text",
            category = "Variable",
            fields = listOf(
                ActionField("time", "Time (epoch ms)", hint = "Blank = now"),
                ActionField("format", "Pattern", hint = "e.g. yyyy-MM-dd HH:mm (blank = ISO-8601)"),
                ActionField("zone", "Time zone", hint = "e.g. Asia/Tokyo (blank = device zone)"),
                ActionField("var", "Result variable", hint = "Default: %datetime_text"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "datetime.parse",
            name = "Parse Date/Time",
            description = "Parse formatted text into epoch milliseconds",
            category = "Variable",
            fields = listOf(
                ActionField("text", "Text", required = true, hint = "The date/time string to parse"),
                ActionField("format", "Pattern", required = true, hint = "e.g. yyyy-MM-dd HH:mm"),
                ActionField("zone", "Time zone", hint = "e.g. Asia/Tokyo (blank = device zone)"),
                ActionField("var", "Result variable", hint = "Default: %datetime_ms"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "datetime.add",
            name = "Add to Date/Time",
            description = "Calendar-aware date arithmetic on epoch milliseconds",
            category = "Variable",
            fields = listOf(
                ActionField("time", "Time (epoch ms)", hint = "Blank = now"),
                ActionField("amount", "Amount", FieldType.NUMBER, required = true, hint = "May be negative"),
                ActionField("unit", "Unit", FieldType.DROPDOWN, required = true, hint = "seconds … years", options = listOf("seconds", "minutes", "hours", "days", "weeks", "months", "years")),
                ActionField("var", "Result variable", hint = "Default: %datetime_ms"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "text.match",
            name = "Match Text",
            description = "Match a regex against text; capture groups become an array",
            category = "Variable",
            fields = listOf(
                ActionField("source", "Source text", required = true),
                ActionField("pattern", "Regex pattern", required = true, hint = "Linear-time RE2 syntax"),
                ActionField("var", "Result variable", hint = "Matches land in %var / %var(#)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "text.replace",
            name = "Replace Text",
            description = "Replace regex matches in text ($1 group references supported)",
            category = "Variable",
            fields = listOf(
                ActionField("source", "Source text", required = true),
                ActionField("pattern", "Regex pattern", required = true),
                ActionField("replacement", "Replacement", hint = "$1, $2 … reference capture groups"),
                ActionField("var", "Result variable"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "text.split",
            name = "Split Text",
            description = "Split text into an array by a literal delimiter or a regex",
            category = "Variable",
            fields = listOf(
                ActionField("source", "Source text", required = true),
                ActionField("delimiter", "Delimiter (literal)", hint = "Used when no regex pattern is given"),
                ActionField("pattern", "Regex pattern", hint = "Overrides the literal delimiter"),
                ActionField("var", "Result array variable"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "text.join",
            name = "Join Text",
            description = "Join an array's elements into one string",
            category = "Variable",
            fields = listOf(
                ActionField("array", "Array variable", required = true, hint = "Name of the array to join"),
                ActionField("delimiter", "Delimiter", hint = "Placed between elements (default: comma)"),
                ActionField("var", "Result variable"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "text.substring",
            name = "Substring",
            description = "Extract part of a text by start/end index",
            category = "Variable",
            fields = listOf(
                ActionField("source", "Source text", required = true),
                ActionField("start", "Start index", FieldType.NUMBER, required = true, hint = "0-based; negative counts from the end"),
                ActionField("end", "End index", FieldType.NUMBER, hint = "Blank = to the end"),
                ActionField("var", "Result variable"),
            )
        )
    )

    // ---- Upstream's steps of 2026-11-10 … 11-12, in the fork's own (string) metadata. ----
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "var.set_multiple",
            name = "Multiple Variables Set",
            description = "Set several variables in one step: a list of names and a list of values, matched in order",
            category = "Variable",
            fields = listOf(
                ActionField("names", "Names", FieldType.MULTILINE, required = true, hint = "one per line (or split by the names splitter), e.g. %a"),
                ActionField("values", "Values", FieldType.MULTILINE, hint = "one per line (or split by the values splitter), in the names' order"),
                ActionField("names_splitter", "Names splitter", hint = "blank = one name per line"),
                ActionField("values_splitter", "Values splitter", hint = "blank = one value per line"),
                ActionField("keep_existing", "Keep existing", FieldType.CHECKBOX, hint = "leave a variable that already has a value as it is"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "text.length",
            name = "Text Length",
            description = "Count the characters of a text",
            category = "Variable",
            fields = listOf(
                ActionField("source", "Source text"),
                ActionField("var", "Result variable", hint = "gets the length"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "sun.times",
            name = "Sunrise / Sunset Times",
            description = "Work out sunrise, sunset and the twilights for a place and a day",
            category = "Variable",
            fields = listOf(
                ActionField("latitude", "Latitude", FieldType.NUMBER, hint = "blank = the phone's position (needs location access)"),
                ActionField("longitude", "Longitude", FieldType.NUMBER, hint = "blank = the phone's position (needs location access)"),
                ActionField("time", "Day (epoch seconds)", FieldType.NUMBER, hint = "blank = today"),
                ActionField("elevations", "Sun elevations", FieldType.MULTILINE, hint = "optional: one elevation in degrees per line, for custom twilights"),
                ActionField("var", "Result prefix", hint = "the variables are written under this name"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "profile.set",
            name = "Profile Status",
            description = "Switch one of this app's profiles on or off, or toggle it",
            category = "Flow",
            fields = listOf(
                ActionField("profile", "Profile", required = true, hint = "name or id"),
                ActionField("state", "State", FieldType.DROPDOWN, required = true, options = listOf("on", "off", "toggle")),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "sound.beep",
            name = "Beep",
            description = "Play a generated tone",
            category = "Media",
            fields = listOf(
                ActionField("frequency", "Frequency (Hz)", FieldType.NUMBER, required = true, hint = "0 – 10000"),
                ActionField("duration", "Duration (ms)", FieldType.NUMBER, required = true, hint = "1 – 10000"),
                ActionField("amplitude", "Amplitude (%)", FieldType.NUMBER, hint = "0 – 100. Default 50"),
                ActionField("stream", "Stream", FieldType.DROPDOWN, hint = "blank = music", options = listOf("music", "alarm", "ring", "notification")),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(id = "sound.resume", name = "Resume Playback", description = "Send the media key Play to the player in front", category = "Media", fields = emptyList())
    )
    ActionMetadataRegistry.register(
        ActionMetadata(id = "sound.toggle", name = "Play / Pause", description = "Send the media key Play/Pause", category = "Media", fields = emptyList())
    )
    ActionMetadataRegistry.register(
        ActionMetadata(id = "track.rewind", name = "Rewind", description = "Send the media key Rewind", category = "Media", fields = emptyList())
    )
    ActionMetadataRegistry.register(
        ActionMetadata(id = "track.fastforward", name = "Fast Forward", description = "Send the media key Fast Forward", category = "Media", fields = emptyList())
    )
    ActionMetadataRegistry.register(
        ActionMetadata(id = "flow.anchor", name = "Anchor", description = "Does nothing: a step that only carries a label", category = "Flow", fields = emptyList())
    )
    // Upstream's Go To and Stop Task, ported into the fork's runner on 2026-11-19.
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.goto",
            name = "Go To",
            description = "Jump to a labelled step or a step number, or to the top of the loop (continue), out of the loop (break) or to the end of the If this step sits in",
            category = "Flow",
            fields = listOf(
                ActionField("label", "Label", hint = "the label of the step to jump to; wins over the step number"),
                ActionField("step", "Step number", hint = "counted from 1; may come from a variable"),
                ActionField("to", "Or: in this block", FieldType.DROPDOWN, hint = "loop_top = next item, loop_end = leave the loop, if_end = leave the If", options = listOf("", "loop_top", "loop_end", "if_end")),
            )
        )
    )
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "task.stop",
            name = "Stop Task",
            description = "Stop every running copy of a task by name. Naming this task itself ends this run",
            category = "Flow",
            fields = listOf(ActionField("task", "Task", required = true, hint = "name or id"))
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "http.request",
            name = "HTTP Request",
            description = "Full HTTP request (any method) with headers, body, timeouts and response capture",
            category = "Network",
            fields = listOf(
                ActionField("method", "Method", FieldType.DROPDOWN, hint = "Default GET", options = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD")),
                ActionField("url", "URL", required = true),
                ActionField("query", "Query parameters", FieldType.MULTILINE, hint = "name=value, one per line", sensitive = true),
                ActionField("headers", "Headers", FieldType.MULTILINE, hint = "Name: value, one per line", sensitive = true),
                ActionField("authorization", "Authorization", hint = "Value for the Authorization header", sensitive = true),
                ActionField("body", "Body", FieldType.MULTILINE, sensitive = true),
                ActionField("body_file", "Body from file", hint = "Path to a file to send as the body", sensitive = false),
                ActionField("content_type", "Content type", hint = "e.g. application/json"),
                ActionField("response_var", "Response variable", hint = "Stores the response body"),
                ActionField("status_var", "Status variable", hint = "Stores the HTTP status code"),
                ActionField("headers_var", "Headers variable", hint = "Stores the response headers", sensitive = false),
                ActionField("output_file", "Response to file", hint = "Write the response body to this path"),
                ActionField("max_response_bytes", "Max response bytes", FieldType.NUMBER),
                ActionField("redirects", "Follow redirects", hint = "true/false"),
                // Upstream 0.2.93 lets a request be pinned to one transport; the runtime reads this key.
                ActionField("network", "Network", FieldType.DROPDOWN, hint = "Which transport may carry it (default any)", options = listOf("any", "wifi", "cellular", "unmetered")),
                ActionField("allow_http", "Allow cleartext HTTP (LAN)", FieldType.CHECKBOX, hint = "Only loopback/private hosts are ever allowed"),
                ActionField("timeout_sec", "Timeout (s)", FieldType.NUMBER),
                ActionField("connect_timeout_sec", "Connect timeout (s)", FieldType.NUMBER),
                ActionField("read_timeout_sec", "Read timeout (s)", FieldType.NUMBER),
                ActionField("write_timeout_sec", "Write timeout (s)", FieldType.NUMBER),
                ActionField("call_timeout_sec", "Call timeout (s)", FieldType.NUMBER),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "task.editaction",
            name = "Set Action Field",
            description = "Write a value into another task's action argument (e.g. bake a picker's result into a config task's var.set value so it survives startup)",
            category = "Tasks",
            fields = listOf(
                ActionField("task", "Target task name", required = true, hint = "the task to edit"),
                ActionField("matchType", "Match action type", hint = "e.g. var.set (first match wins)"),
                ActionField("matchName", "Match name arg", hint = "the variable a var.set writes, e.g. SC_Blacklist"),
                ActionField("index", "Or action index", hint = "0-based; used instead of the matchers"),
                ActionField("key", "Field to set", hint = "arg key; default 'value'"),
                ActionField("value", "New value", required = true, hint = "%-expanded before writing"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "task.addaction",
            name = "Add Action",
            description = "Insert an action into another task if it isn't there yet (identity = type + name arg), optionally placed alphabetically — lets a picker grow a config task's roster without ever duplicating a line",
            category = "Tasks",
            fields = listOf(
                ActionField("task", "Target task name", required = true, hint = "the task to grow"),
                ActionField("type", "Action type", required = true, hint = "e.g. var.set"),
                ActionField("name", "Name arg", hint = "the variable a var.set writes — also the identity key"),
                ActionField("value", "Value arg", hint = "written verbatim (already expanded once)"),
                ActionField("label", "Label", hint = "label for the inserted action, written verbatim"),
                ActionField("at", "Placement", hint = "end (default) / start / sorted / 0-based index"),
                ActionField("sortPattern", "Sort pattern", hint = "at=sorted: regex over the name arg; capture group 1 = the sort key"),
                ActionField("onError", "On error", hint = "continue = the inserted action keeps going on failure"),
                ActionField("store", "Result variable", hint = "gets 'added' or 'exists'"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.pickdir",
            name = "Pick Directory",
            description = "Open the directory dialog and store the chosen directory's path. Cancel stores an empty value",
            category = "Alert",
            fields = listOf(
                ActionField("store", "Result variable", hint = "gets the path; %<name>_ok gets true/false. Default 'dir'"),
                ActionField("timeout", "Timeout (seconds)", hint = "blank = wait until answered"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "project.export",
            name = "Export Project (clean)",
            description = "Write one project — tasks, profiles and scenes with their notes and groups, no variables — as an importable bundle into a directory. The clean setup another phone imports",
            category = "Tasks",
            fields = listOf(
                ActionField("project", "Project name", required = true),
                ActionField("dir", "Directory to write into", hint = "e.g. the variable a Pick Directory action filled. Blank = the directory chosen last", pathPicker = true),
                ActionField("language", "Export in another language", hint = "e.g. cs — the project is exported as its variable %Export_<language> says: new names, the texts of that language, nothing private; a note is written beside the file. Blank = exported as it is"),
                ActionField("step_notes", "Step notes in another language", hint = "blank = step labels and comment steps are left out of an export in another language; keep = they stay"),
                ActionField("basename", "File name stem", hint = "the file is <stem>_<yyyy-MM-dd_HH-mm-ss>.json. Default: the project name. Not used with a language"),
                ActionField("store", "Result variable", hint = "gets the file's path; %<name>_tasks / _profiles / _scenes get the counts. With a language also %<name>_note, %<name>_report and %<name>_removed. Default 'export_path'"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "image.badge",
            name = "Badge Picture (PNG)",
            description = "Draw a badge — short text on a fill, with a border — as a square PNG for a round avatar: the badge sits inside the circle, the rest is black, so no corner is cut off",
            category = "Tasks",
            fields = listOf(
                ActionField("text", "Badge text", required = true, hint = "e.g. J3"),
                ActionField("fill", "Fill colour", required = true, hint = "#RRGGBB"),
                ActionField("ink", "Text colour", hint = "#RRGGBB. Default black"),
                ActionField("border", "Border colour", hint = "#RRGGBB. Default: the fill"),
                ActionField("dir", "Directory to write into", required = true, pathPicker = true),
                ActionField("name", "File name (no extension)", hint = "the file is <name>.png and replaces an existing one. Default: the badge text"),
                ActionField("size", "Side in pixels", hint = "Default 512"),
                ActionField("background", "Background colour", hint = "#RRGGBB. Default black"),
                ActionField("store", "Result variable", hint = "gets the file's path. Default 'badge_path'"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "task.exists",
            name = "Task Exists",
            description = "Store true/false for whether a task of this name exists — so a task can generate a missing sub-task instead of failing on it",
            category = "Tasks",
            fields = listOf(
                ActionField("task", "Task name", required = true),
                ActionField("project", "Project name", hint = "optional — limits the search to one project"),
                ActionField("store", "Result variable", hint = "gets 'true' or 'false'; default 'exists'"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "tasks.sort",
            name = "Sort Group Tasks",
            description = "Put one task group back in alphabetical order, below the project's ungrouped tasks — for groups that grow a generated task per app",
            category = "Tasks",
            fields = listOf(
                ActionField("project", "Project name", required = true),
                ActionField("group", "Group name", required = true, hint = "a group on the Tasks tab"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "var.persist",
            name = "Persist Variable",
            description = "Copy a variable's current value into the global scope so it survives across task runs",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Source variable", required = true, hint = "local variable name"),
                ActionField("global_name", "Global name", hint = "Auto-uppercased from source if omitted"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "var.clear",
            name = "Variable Clear",
            description = "Unset a variable (and any array of the same name)",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Variable name", required = true, hint = "bare name, no %"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "var.split",
            name = "Variable Split",
            description = "Split a variable's value into an array of the same name",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Variable name", required = true, hint = "bare name, no %"),
                ActionField("splitter", "Splitter", hint = "delimiter; \\n \\t allowed; empty = per character"),
                ActionField("delete_base", "Delete base", FieldType.CHECKBOX, hint = "Unset the scalar after splitting"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "var.join",
            name = "Variable Join",
            description = "Join the array of this name back into a single value",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Array name", required = true, hint = "bare name, no %"),
                ActionField("joiner", "Joiner", hint = "delimiter; \\n \\t allowed"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "var.replace",
            name = "Variable Search Replace",
            description = "Regex search/replace within a variable; optionally store matches",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Variable name", required = true, hint = "bare name, no %"),
                ActionField("search", "Search", required = true, hint = "regular expression"),
                ActionField("replace", "Replace with", hint = "replacement (empty = remove matches)"),
                ActionField("ignore_case", "Ignore case", FieldType.CHECKBOX),
                ActionField("multiline", "Multi-line", FieldType.CHECKBOX, hint = "^ and $ match per line"),
                ActionField("store_matches", "Store matches in", hint = "array variable for matches (optional)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "var.convert",
            name = "Variable Convert",
            description = "Transform a variable's value (case, encoding, hash, …)",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Variable name", required = true, hint = "bare name, no %"),
                ActionField("function", "Function", FieldType.DROPDOWN, required = true,
                    hint = "upper / lower / trim / length / reverse / capitalize / urlencode / urldecode / base64encode / base64decode / md5 / sha1 / sha256"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "var.add",
            name = "Variable Add",
            description = "Add a number to a numeric variable, with optional wrap and round",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Variable name", required = true, hint = "bare name, no %"),
                ActionField("value", "Amount", FieldType.NUMBER, required = true, hint = "number to add (may be negative)"),
                ActionField("wrap", "Wrap around", FieldType.NUMBER, hint = "wrap result modulo this value (optional)"),
                ActionField("round", "Round", FieldType.CHECKBOX, hint = "round result to a whole number"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "datetime",
            name = "Parse/Format DateTime",
            description = "Produce a formatted date/time string into a variable",
            category = "Variable",
            fields = listOf(
                ActionField("store", "Store result in", required = true, hint = "bare variable name"),
                ActionField("source", "Source", FieldType.DROPDOWN, hint = "now / seconds / millis / formatted"),
                ActionField("input", "Input", hint = "epoch value, or a date string when source = formatted"),
                ActionField("inputformat", "Input format", hint = "pattern when source = formatted (e.g. yyyy-MM-dd)"),
                ActionField("format", "Output format", hint = "default yyyy-MM-dd HH:mm:ss"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "array.set",
            name = "Array Set",
            description = "Populate an array from a delimited string",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Array name", required = true, hint = "bare name, no %"),
                ActionField("values", "Values", FieldType.MULTILINE, hint = "delimited string"),
                ActionField("splitter", "Splitter", hint = "delimiter; default , ; \\n \\t allowed"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "array.push",
            name = "Array Push",
            description = "Insert a value into an array",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Array name", required = true, hint = "bare name, no %"),
                ActionField("value", "Value", hint = "value to insert"),
                ActionField("position", "Position", FieldType.NUMBER, hint = "1-based; empty = end"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "array.pop",
            name = "Array Pop",
            description = "Remove an element from an array into a variable",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Array name", required = true, hint = "bare name, no %"),
                ActionField("position", "Position", FieldType.NUMBER, hint = "1-based; empty = last"),
                ActionField("store", "Store removed in", hint = "variable for the popped value (optional)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "array.clear",
            name = "Array Clear",
            description = "Empty an array",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Array name", required = true, hint = "bare name, no %"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "array.process",
            name = "Array Process",
            description = "Sort, reverse, shuffle, dedupe or squash an array",
            category = "Variable",
            fields = listOf(
                ActionField("name", "Array name", required = true, hint = "bare name, no %"),
                ActionField("type", "Type", FieldType.DROPDOWN, required = true,
                    hint = "sort / sort-desc / numeric / reverse / shuffle / unique / squash"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "array.merge",
            name = "Arrays Merge",
            description = "Concatenate several arrays into one",
            category = "Variable",
            fields = listOf(
                ActionField("arrays", "Source arrays", required = true, hint = "comma-separated array names"),
                ActionField("into", "Result array", required = true, hint = "bare name for the merged array"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "file.move",
            name = "Move File",
            description = "Move or rename a file — inside the app's files, inside /sdcard, or from one to the other",
            category = "File",
            fields = listOf(
                ActionField("from", "From", required = true, hint = "source path"),
                ActionField("to", "To", required = true, hint = "destination path"),
                ActionField("shared", "Both in shared storage", FieldType.TEXT, hint = "true = resolve BOTH paths under /sdcard instead of the app's private files"),
                ActionField("from_shared", "Source in shared storage", FieldType.TEXT, hint = "true = the source is under /sdcard — this is how a file put in /sdcard/tmp gets into the app's own files"),
                ActionField("to_shared", "Destination in shared storage", FieldType.TEXT, hint = "true = the destination is under /sdcard"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "file.mkdir",
            name = "Create Directory",
            description = "Create a directory (and parents) within the app's files",
            category = "File",
            fields = listOf(
                ActionField("path", "Path", required = true, hint = "directory path"),
                ActionField("shared", "In shared storage", FieldType.TEXT, hint = "true = resolve under /sdcard (your own tree, visible to a file manager) instead of the app's private files"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flash",
            name = "Flash",
            description = "Show a styled overlay message. Colours/size default to the UI Flash settings.",
            category = "System",
            fields = listOf(
                ActionField("text", "Text", FieldType.MULTILINE, required = true, hint = "message; supports %expansion"),
                ActionField("html", "Use HTML", FieldType.CHECKBOX, hint = "interpret HTML tags (<b>, <h1>, <font color>, …)"),
                ActionField("text_color", "Text color", FieldType.COLOR, hint = "blank uses the UI default"),
                ActionField("background_color", "Background color", FieldType.COLOR, hint = "blank uses the UI default"),
                ActionField("border_color", "Border color", FieldType.COLOR, hint = "blank uses the UI default"),
                ActionField("position", "Position", FieldType.DROPDOWN,
                    hint = "top-left / top / top-right / left / center / right / bottom-left / bottom / bottom-right"),
                ActionField("x", "X offset (dp)", FieldType.NUMBER, hint = "horizontal offset from the anchor"),
                ActionField("y", "Y offset (dp)", FieldType.NUMBER, hint = "vertical offset from the anchor"),
                ActionField("long", "Long", FieldType.CHECKBOX, hint = "longer display time"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.comment",
            name = "Comment",
            description = "A no-op note for documenting a task",
            category = "Flow",
            fields = listOf(
                ActionField("text", "Comment", FieldType.MULTILINE, hint = "note text"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "clipboard.set",
            name = "Set Clipboard",
            description = "Put text on the system clipboard",
            category = "System",
            fields = listOf(
                ActionField("text", "Text", FieldType.MULTILINE, hint = "text to copy"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "clipboard.get",
            name = "Get Clipboard",
            description = "Read clipboard text into a variable",
            category = "System",
            fields = listOf(
                ActionField("store", "Store in", required = true, hint = "variable name"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "email.compose",
            name = "Compose Email",
            description = "Open the email composer prefilled",
            category = "App",
            fields = listOf(
                ActionField("to", "To", hint = "comma-separated addresses"),
                ActionField("cc", "Cc", hint = "comma-separated addresses"),
                ActionField("subject", "Subject"),
                ActionField("body", "Body", FieldType.MULTILINE),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "wallpaper.set",
            name = "Set Wallpaper",
            description = "Set the wallpaper from an image — home screen, lock screen, or both. The lock screen needs \"where\" set: the API leaves it alone otherwise",
            category = "System",
            fields = listOf(
                ActionField("path", "Image path", required = true, hint = "a .png/.jpg — in app files, or anywhere under /sdcard with \"In shared storage\" on"),
                ActionField("where", "Which screen", FieldType.TEXT, hint = "home (default), lock, or both"),
                ActionField("shared", "In shared storage", FieldType.TEXT, hint = "true = resolve the path under /sdcard instead of the app's own files"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "wallpaper.live",
            name = "Set Live Wallpaper",
            description = "Switch the live wallpaper to a component. Silent with Shizuku, which can set it outright; without Shizuku the system preview opens and you confirm with a tap",
            category = "System",
            fields = listOf(
                ActionField("package", "Package", required = true, hint = "e.g. com.screensavers_store.matrixtvlivewallpaper"),
                ActionField("class", "Service class", required = true, hint = "the WallpaperService, e.g. .MatrixWallpaper (a leading dot is expanded)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "wifi.settings",
            name = "WiFi Settings",
            description = "Open the system Wi-Fi settings screen",
            category = "Settings",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "apps.list",
            name = "List Apps",
            description = "List installed apps into array variable(s)",
            category = "App",
            fields = listOf(
                ActionField("packages", "Packages array", required = true, hint = "array name for package names"),
                ActionField("labels", "Labels array", hint = "array name for app labels (optional)"),
                ActionField("include_system", "Include system apps", FieldType.CHECKBOX),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ime.pick",
            name = "Keyboard Picker",
            description = "Show the input-method (keyboard) picker",
            category = "System",
        )
    )


    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "nav.back",
            name = "Back",
            description = "Press Back (needs the accessibility service enabled)",
            category = "Interface",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "nav.recents",
            name = "Recents",
            description = "Open the recent-apps overview (needs the accessibility service)",
            category = "Interface",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "nav.screenshot",
            name = "Take Screenshot",
            description = "Take a system screenshot (saved to the gallery; needs the accessibility service, API 30+)",
            category = "Interface",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "panel.notifications",
            name = "Notifications Panel",
            description = "Open the notification shade (needs the accessibility service)",
            category = "Interface",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "panel.quicksettings",
            name = "Quick Settings",
            description = "Open the quick-settings panel (needs the accessibility service)",
            category = "Interface",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "nav.power",
            name = "Power Dialog",
            description = "Show the power / long-press menu (needs the accessibility service)",
            category = "Interface",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "screen.lock",
            name = "Lock Screen",
            description = "Lock the screen — Android 9+ (needs the accessibility service)",
            category = "Interface",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "screen.lockdown",
            name = "Lockdown",
            description = "Lock and require PIN/password (biometrics disabled) — Android 9+ (needs the accessibility service)",
            category = "Interface",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "call.place",
            name = "Call",
            description = "Place a phone call (or open the dialer without CALL_PHONE)",
            category = "App",
            fields = listOf(
                ActionField("number", "Number", required = true, hint = "phone number"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "brightness.auto",
            name = "Auto Brightness",
            description = "Turn automatic screen brightness on/off (Write Settings access)",
            category = "Settings",
            fields = listOf(
                ActionField("state", "State", FieldType.DROPDOWN, hint = "on / off / toggle (or a %variable)", options = listOf("on", "off", "toggle")),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "file.open",
            name = "Open File",
            description = "Open a file in the app's files with another app",
            category = "File",
            fields = listOf(
                ActionField("path", "Path", required = true, hint = "file path"),
                ActionField("mime", "MIME type", hint = "optional; guessed from extension if blank"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "profile.toggle",
            name = "Profile Status",
            description = "Enable, disable, or toggle a profile by name",
            category = "System",
            fields = listOf(
                ActionField("profile", "Profile name", required = true, hint = "exact profile name"),
                ActionField("state", "State", FieldType.DROPDOWN, hint = "on / off / toggle (or a %variable)", options = listOf("on", "off", "toggle")),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "setting.get",
            name = "Get Setting",
            description = "Read a System/Secure/Global setting into a variable",
            category = "Settings",
            fields = listOf(
                ActionField("namespace", "Namespace", FieldType.DROPDOWN, hint = "system / secure / global"),
                ActionField("name", "Setting name", required = true, hint = "e.g. screen_off_timeout"),
                ActionField("store", "Store in", required = true, hint = "variable name"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "setting.put",
            name = "Set Setting",
            description = "Write a System setting (Write Settings access; System namespace only)",
            category = "Settings",
            fields = listOf(
                ActionField("namespace", "Namespace", FieldType.DROPDOWN, hint = "system (secure/global need Shizuku)"),
                ActionField("name", "Setting name", required = true, hint = "e.g. screen_off_timeout"),
                ActionField("value", "Value", hint = "value to write"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.input",
            name = "Input Dialog",
            description = "Prompt for text and store the result in a variable. Also writes <store>_ok — true when confirmed, false when cancelled — so an answer deliberately left EMPTY can be told apart from backing out",
            category = "Alert",
            fields = listOf(
                ActionField("title", "Title"),
                ActionField("text", "Prompt", FieldType.MULTILINE),
                ActionField("default", "Default value"),
                ActionField("input_type", "Input type", FieldType.DROPDOWN, hint = "text / number / password / email"),
                ActionField("store", "Store in", hint = "variable name (default: input)"),
                ActionField("timeout", "Close after (s)", FieldType.NUMBER, hint = "0 = wait indefinitely"),
                ActionField("size", "Size", hint = "full = a note of many lines that takes nearly the whole screen; blank = one line"),
                ActionField("on_first_input", "Task at the first typed character", hint = "size full only: task name, run once"),
                ActionField("tag", "Tag", hint = "a name by which Close Dialog can close it"),
                ActionField("ok", "OK label", hint = "blank = OK"),
                ActionField("cancel", "Cancel label", hint = "blank = Cancel"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.list",
            name = "List Dialog",
            description = "Show a list to pick from; store the chosen item and index",
            category = "Alert",
            fields = listOf(
                ActionField("title", "Title"),
                ActionField("items", "Items", FieldType.MULTILINE, required = true, hint = "separated list (default separator: ,)"),
                ActionField("separator", "Separator", hint = "default ,"),
                ActionField("store", "Store selection in", hint = "variable name (default: selected)"),
                ActionField("store_index", "Store index in", hint = "variable for the picked index (optional)"),
                ActionField("timeout", "Close after (s)", FieldType.NUMBER, hint = "0 = wait indefinitely"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.text",
            name = "Text Dialog",
            description = "Show text with OK/Cancel; store which button was pressed",
            category = "Alert",
            fields = listOf(
                ActionField("title", "Title"),
                ActionField("text", "Text", FieldType.MULTILINE),
                ActionField("ok", "OK label", hint = "default: OK"),
                ActionField("cancel", "Cancel label", hint = "default: Cancel"),
                ActionField("size", "Size", hint = "normal (default) / large / full — full nearly fills the screen and the body scrolls"),
                ActionField("markup", "Formatted text", FieldType.CHECKBOX, hint = "read the body as markup: # title, ## section (underlined), ### / #### sub, - bullet, --- rule, ::: title … ::: box, **bold**, __underline__, *italic*; ## {icon:name|colour} gives a section an icon,, {index} alone on a line a row of chips that jump to the sections, and {fold} alone on a line makes the sections fold ({fold:name} also remembers which sections were left open, under that name)"),
                ActionField("links", "Run tasks from the text", hint = "with formatted text: a project's name. Every task of that project written as 「task name」 in the body becomes a link that asks, then runs the task; the dialog stays open underneath. Blank = no links"),
                ActionField("action_var", "Action variable", hint = "with formatted text: gets the value of an {act:icon|colour|value} or {act:icon|colour|value|label} that was tapped, and is emptied otherwise; such a tap closes the dialog. {end} at the start of a line puts it at the right end, and ::: {color:colour} title colours a box"),
                ActionField("text_scale", "Font scale", hint = "1 = the theme's own size (default), 1.5 = half again as big. Clamped 0.5–3"),
                ActionField("icon", "Icon", hint = "a large icon above the title: power / reboot / screen / warning / delete / lock / question / info / tunnel / key / root / phone / signal / sessions / state. Blank = none"),
                ActionField("icon_in_title", "Icon beside the title", FieldType.CHECKBOX, hint = "the icon stands before the title, on its line, instead of large above it"),
                ActionField("icon_color", "Icon colour", hint = "delete (red) / connect (green) / message (blue) / contact (light blue) / share (orange) / block (rose) / view (accent), or #RRGGBB. Blank = red for a dangerous question, else the dialog's icon colour"),
                ActionField("danger", "Dangerous question", FieldType.CHECKBOX, hint = "the OK button is drawn in the delete red"),
                ActionField("default_button", "Default button", hint = "ok (default) / cancel — the default button is the heavy one. Back and a tap outside always cancel"),
                ActionField("store", "Store OK in", hint = "variable set to true/false (optional)"),
                ActionField("timeout", "Close after (s)", FieldType.NUMBER, hint = "0 = wait indefinitely"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.info",
            name = "Information Dialog",
            description = "Show a message that stays until OK is pressed, without making the task wait. Messages under the same key that have not been dismissed yet are shown together, the newest first",
            category = "Alert",
            fields = listOf(
                ActionField(
                    "key", "Key", hint = "default: info — messages with the same key share one dialog",
                    info = listOf(
                        "While the dialog of a key is still open, a new message joins it instead of opening a second dialog.",
                        "OK dismisses every message of that key at once.",
                        "Only OK closes the dialog — a tap beside it and the back key do nothing.",
                    ),
                ),
                ActionField("title", "Title"),
                ActionField("text", "Text", FieldType.MULTILINE, hint = "formatted text: ## section, - bullet, ::: title … ::: box, **bold**, a back-quoted span is literal. Blank = show again what is waiting under the key"),
                ActionField("icon", "Icon", hint = "the icon before the title: tunnel / key / root / phone / signal / sessions / state / lock / warning / info / power / reboot / screen / delete / question. Blank = none"),
                ActionField("icon_color", "Icon colour", hint = "delete (red) / connect (green) / message (blue) / contact (light blue) / share (orange) / block (rose) / view (accent), or #RRGGBB. Blank = the dialog's icon colour"),
                ActionField("size", "Size", hint = "normal (default) / large / full — full nearly fills the screen and the body scrolls"),
                ActionField("text_scale", "Font scale", hint = "1 = the theme's own size (default), 1.5 = half again as big. Clamped 0.5–3"),
                ActionField("ok", "OK label", hint = "default: OK"),
                ActionField("var", "Store the number of messages in", hint = "variable (optional) — how many messages the dialog holds now"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.busy",
            name = "Busy Dialog — Show",
            description = "Show a small dialog with a turning wheel while the task works and has nothing to show yet. The task goes on at once; Busy Dialog — Hide takes it down. It takes no touches and always goes away by itself after the time given",
            category = "Alert",
            fields = listOf(
                ActionField("key", "Key", hint = "default: busy — Hide names the same key"),
                ActionField("title", "Title"),
                ActionField("text", "Text", FieldType.MULTILINE, hint = "what the task is doing now, e.g. Checking the connection…"),
                ActionField("timeout", "Seconds until it goes away by itself", FieldType.NUMBER, hint = "default 60, at most 600 — so that a task that stopped half-way leaves no dialog behind"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.busy.hide",
            name = "Busy Dialog — Hide",
            description = "Take the busy dialog down. Put it on every path the task can end by — the good one and each failure",
            category = "Alert",
            fields = listOf(
                ActionField("key", "Key", hint = "the key given to Show. Blank = every busy dialog"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.dismiss",
            name = "Close Dialog",
            description = "Close the dialog another task opened under a tag — it answers as if cancelled. Skipped when no such dialog is open.",
            category = "Alert",
            fields = listOf(
                ActionField("tag", "Tag", required = true, hint = "the Tag given to the dialog"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.transfer",
            name = "Transfer Dialog — Show",
            description = "Show a dialog for a transfer: what is being moved, a bar, how much of how much, the speed and the time left. The task goes on at once and reports the bytes done with Transfer Dialog — Update; percentage, speed and time left are worked out from those reports. The dialog is nearly as large as the screen and lists every file with its own progress; “Continue in the background” takes it away and leaves a notification, and a tap on that brings it back — the transfer goes on either way",
            category = "Alert",
            fields = listOf(
                ActionField("key", "Key", hint = "default: transfer — Update and Hide name the same key"),
                ActionField("title", "Title", hint = "e.g. Send to PC"),
                ActionField("name", "What is transferred", hint = "a file name, or “3 files”. Blank = taken from Files"),
                ActionField("files", "Files", FieldType.MULTILINE, hint = "one name per line. With more than one, each gets its own line of progress under the overall one"),
                ActionField("sizes", "File sizes", hint = "their sizes in bytes, comma-separated, in the order of Files"),
                ActionField("bytes_total", "Bytes in all", FieldType.NUMBER, hint = "blank or 0 when not known — the bar then runs to and fro"),
                ActionField("cancel_var", "Cancel variable", hint = "set to 1 when Cancel is pressed; the task looks at it between reports and stops the transfer. Blank = no button"),
                ActionField("route", "Route", hint = "three words: from, way, to — e.g. phone direct pc. Draws the route as a strip of icons with the note line as the name of the way. Ends: phone, pc. Ways: direct (Wi-Fi), hub (a shield). Blank = no strip"),
                ActionField("timeout", "Seconds until it goes away by itself", FieldType.NUMBER, hint = "counted from the last update. Default 60, at most 600 — so that a task that stopped half-way leaves no dialog behind")
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.transfer.update",
            name = "Transfer Dialog — Update",
            description = "Report how far the transfer is: the bytes done by now. The dialog shows them against the total, with percentage, speed and time left. Nothing happens when no dialog is up",
            category = "Alert",
            fields = listOf(
                ActionField("key", "Key", hint = "the key given to Show"),
                ActionField("bytes", "Bytes done", FieldType.NUMBER, hint = "as measured — e.g. the size of the file at its destination"),
                ActionField("file_bytes", "Bytes done per file", hint = "comma-separated, in the order of Files — which file is done, which is in flight"),
                ActionField("bytes_total", "Bytes in all", FieldType.NUMBER, hint = "only when it became known, or changed, after Show"),
                ActionField("name", "What is transferred", hint = "only to change it, e.g. to the next file's name"),
                ActionField("note", "Note line", hint = "an extra line under the figures, e.g. directly over the Wi-Fi"),
                ActionField("route", "Route", hint = "only to set or change it — three words: from, way, to, e.g. phone hub pc"),
                ActionField("file_failed", "Files that failed", hint = "comma-separated, in the order of Files: 1 = this file failed, 0 = it did not. A failed file is marked in red and counted at the end")
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.transfer.hide",
            name = "Transfer Dialog — Hide",
            description = "Take the transfer dialog down. Put it on every path the task can end by — the good one, each failure, and the cancelled one",
            category = "Alert",
            fields = listOf(
                ActionField("key", "Key", hint = "the key given to Show. Blank = every transfer dialog"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "scene.gestures",
            name = "List Scene Gestures",
            description = "Write a formatted listing of which gesture on which scene runs which task. Scenes with no gesture bound are left out. Pair it with a Text Dialog set to formatted text for a reference sheet that cannot go stale",
            category = "Alert",
            fields = listOf(
                ActionField("scenes", "Scenes", FieldType.MULTILINE, hint = "comma-separated scene names, in the order to list them. One line per section to group them: \"右辺|Right edge: 右上, 右中, 右下\". Blank = every scene in this project"),
                ActionField("lang", "Language", hint = "blank = follow the device; ja / en force one. Only the words this action supplies are translated — your scene and task names stay as written"),
                ActionField("title", "Sheet name", hint = "optional, \"日本語|English\" — resolved into <store>_title for the dialog to use as its title"),
                ActionField("footer", "Footer", hint = "optional, \"日本語|English\" — closes the sheet with a rule and an italic line. {count} = how many were listed"),
                ActionField("store", "Store in", hint = "variable name (default: gestures). Also writes <name>_count and <name>_title"),
                ActionField("empty_text", "When nothing is bound", hint = "text stored if no scene has a gesture (\"日本語|English\")"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "key.bindings",
            name = "List Key Bindings",
            description = "Write a formatted listing of which physical-key gesture runs which task, read from the profiles themselves — including the conditions that pick between two bindings on the same press, and whether a profile is switched off",
            category = "Alert",
            fields = listOf(
                ActionField("scope", "Scope", hint = "blank = this task's project (default); \"all\" = every project on the device"),
                ActionField("lang", "Language", hint = "blank = follow the device; ja / en force one. Only the words this action supplies are translated — your profile and task names stay as written"),
                ActionField("title", "Sheet name", hint = "optional, \"日本語|English\" — resolved into <store>_title for the dialog to use as its title"),
                ActionField("footer", "Footer", hint = "optional, \"日本語|English\" — closes the sheet with a rule and an italic line. {count} = how many were listed"),
                ActionField("store", "Store in", hint = "variable name (default: bindings). Also writes <name>_count and <name>_title"),
                ActionField("empty_text", "When nothing is bound", hint = "text stored if no profile triggers on a hardware key (\"日本語|English\")"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "shell.termux",
            name = "Run Termux Shell",
            description = "Run a command line inside Termux, as Termux, and keep its output. Needs the switch “Allow tasks to run commands in Termux” on this phone",
            category = "System",
            fields = listOf(
                ActionField("command", "Command", FieldType.MULTILINE, required = true, hint = "as typed at Termux's prompt — its programs are found without a path, and a script may lie anywhere"),
                ActionField("profile", "Read ~/.profile first", FieldType.CHECKBOX, hint = "takes PATH and everything else from Termux's ~/.profile; off = Termux's default environment"),
                ActionField("workdir", "Working directory", hint = "default Termux's home"),
                ActionField("timeout", "Seconds to wait", FieldType.NUMBER, hint = "default 50, at most 600 — start long-running work detached (nohup … >/dev/null 2>&1 &)"),
                ActionField("store_stdout", "Store stdout in", hint = "variable (default: stdout)"),
                ActionField("store_stderr", "Store stderr in", hint = "variable (default: stderr)"),
                ActionField("store_exit", "Store exit code in", hint = "variable (default: exit)"),
                ActionField("ignore_exit", "Ignore exit code", FieldType.CHECKBOX, hint = "succeed even if exit code is non-zero"),
                ActionField("window", "Run in a command window", FieldType.CHECKBOX, hint = "shows the command, what it prints as it prints it, and how it ended in a window over the screen, until the window is closed"),
                ActionField(
                    "fullscreen", "Full screen in Termux", FieldType.CHECKBOX,
                    hint = "with the command window on: run in a terminal session of Termux instead of our window",
                    info = listOf(
                        "Off: Termux runs the command unseen, and our window shows what it prints while it runs.",
                        "Our window only displays. A command that asks for something — a password, a yes or no — cannot be answered there and waits until its time limit; switch this on for such a command.",
                        "On: the command runs in a terminal session of Termux, which comes to the front and can be typed into. The session stays open until Enter is pressed there.",
                        "This switch does nothing while “Run in a command window” is off.",
                    ),
                ),
                ActionField("quiet", "Do not flash the output", FieldType.CHECKBOX, hint = "off = what the command printed, and its errors, are flashed when it ends — never while the command window is shown"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "shell.run",
            name = "Run Shell",
            description = "Run a shell command through Shizuku or as root, and keep its output. Root mode needs the switch “Allow tasks to run commands as root” on this phone",
            category = "System",
            fields = listOf(
                ActionField("command", "Command", FieldType.MULTILINE, required = true, hint = "runs via sh -c"),
                ActionField("mode", "Run as", hint = "shizuku (default) — the Android shell user, through Shizuku; root — through su on a rooted phone"),
                ActionField("timeout", "Seconds to wait", FieldType.NUMBER, hint = "root only: default 50, at most 600 — start long-running work detached (nohup … >/dev/null 2>&1 &)"),
                ActionField("store_stdout", "Store stdout in", hint = "variable (default: stdout)"),
                ActionField("store_stderr", "Store stderr in", hint = "variable (default: stderr)"),
                ActionField("store_exit", "Store exit code in", hint = "variable (default: exit)"),
                ActionField("ignore_exit", "Ignore exit code", FieldType.CHECKBOX, hint = "succeed even if exit code is non-zero"),
                ActionField("window", "Run in a command window", FieldType.CHECKBOX, hint = "shows the command, what it prints and how it ended in a window over the screen, until the window is closed"),
                ActionField("quiet", "Do not flash the output", FieldType.CHECKBOX, hint = "off = what the command printed, and its errors, are flashed when it ends — never while the command window is shown"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "band.session",
            name = "Mark Training Session",
            description = "Bookend a workout the band cannot see \u2014 strength work leaves almost no trace in a wrist sensor. Bind it to a shortcut or widget and tap at the start and end; 回復 then counts the session's real heart-rate load instead of missing it",
            category = "Health",
            fields = listOf(
                ActionField("mode", "Mode", FieldType.DROPDOWN, hint = "toggle (default) starts or ends whichever applies \u2014 the one to put on a button. Or start / end / log", options = listOf("toggle", "start", "end", "log", "clear")),
                ActionField("minutes", "Minutes (log only)", FieldType.NUMBER, hint = "for mode=log: a session of this many minutes that ended just now, 5..240"),
                ActionField("label", "Label", FieldType.TEXT, hint = "optional, e.g. lifting \u2014 shown beside the session"),
                ActionField("store", "Store result in", FieldType.TEXT, hint = "variable to receive the one-line result"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ocr.models",
            name = "Set OCR Models",
            description = "Point 文字認識 at the directory holding its ONNX weight files. They are not in the APK — about 100 MB that never changes — so this is where that location is declared. Blank re-runs discovery over the usual directories",
            category = "Text",
            fields = listOf(
                ActionField("folder", "Model directory", FieldType.TEXT, hint = "blank = look in the usual places. e.g. /sdcard/〇/[227] 日本語/[227][66] 辞書/[227][66][362] 文字認識モデル"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ocr.recognize",
            name = "Recognise Text (OCR)",
            description = "Read the text in an image entirely on-device (PP-OCRv5) into a variable. The same engine as the 文字認識 share tile — share a screenshot cut-out to that, or point this at a saved image",
            category = "Text",
            fields = listOf(
                ActionField("image", "Image", FieldType.TEXT, hint = "a file path, or a content:// / file:// URI. Leave blank with \"Open the review window\" on to open 文字認識 and pick an image there"),
                ActionField("script", "Script", FieldType.TEXT, hint = "blank = jpn (Japanese + English). Also: latin (German/Czech/Polish), eslav (Russian)"),
                ActionField("var", "Output variable", FieldType.TEXT, hint = "blank = %OCR. Also sets %<var>_lines and %<var>_script"),
                ActionField("model", "Model", FieldType.TEXT, hint = "blank = whatever the UI setting says. server = the accurate 81 MB model, mobile = the fast 16 MB one (Japanese/English only)"),
                ActionField("show", "Open the review window", FieldType.TEXT, hint = "true = show the image and text for checking instead of returning the text silently"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ocr.article",
            name = "Article to HTML (OCR)",
            description = "Read a scrolling screenshot into a formatted HTML file — headings, paragraphs, bold and italic, the photographs cropped out and inlined, every block sized against the body text. Handles pages far too tall for Recognise Text, and joins several screenshots of one article into a single file",
            category = "Text",
            fields = listOf(
                ActionField("images", "Screenshots", FieldType.TEXT, hint = "one path per line (or separated by |), in reading order. A repeated passage where two screenshots overlap is dropped automatically"),
                ActionField("out", "Output directory", FieldType.TEXT, hint = "blank = /sdcard/tmp. The file is named <yyyy-MM-dd_HH-mm-ss>-<headline>.html"),
                ActionField("title", "Title", FieldType.TEXT, hint = "blank = the biggest type on the page. Also the filename"),
                ActionField("script", "Script", FieldType.TEXT, hint = "blank = jpn (Japanese + English). Also: latin (German/Czech/Polish), eslav (Russian)"),
                ActionField("model", "Model", FieldType.TEXT, hint = "blank = mobile, the fast 16 MB model — an article is dozens of recognition passes, and the text is corrected by hand afterwards. server = the accurate 81 MB one. settings = follow the app-wide toggle"),
                ActionField("figures", "Figures", FieldType.TEXT, hint = "blank = embed the photographs as data URIs, so the file stands alone. none = leave a placeholder instead"),
                ActionField("figure_width", "Figure width (px)", FieldType.NUMBER, hint = "default 1600 — wider figures are scaled down before they are inlined"),
                ActionField("figure_quality", "Figure quality", FieldType.NUMBER, hint = "default 82, coerced 40..100. JPEG quality for the inlined photographs"),
                ActionField("crop_top", "Ignore at the top (px)", FieldType.NUMBER, hint = "default 0. The status bar is detected and dropped on its own; this is for anything else"),
                ActionField("crop_bottom", "Ignore at the bottom (px)", FieldType.NUMBER, hint = "default 0 — useful for an app's own \"read next\" cards at the end of the last page"),
                ActionField("var", "Variable prefix", FieldType.TEXT, hint = "default ART — writes <prefix>_File, _Title, _Blocks, _Figures, _Chars, _Pages, _Ms, and _Phase/_Pct while it runs"),
                ActionField("show", "Open the 記事変換 window", FieldType.TEXT, hint = "true = open the window instead of converting silently: add pages with +, reorder them, pick the model, watch the three progress bars and stop it with 中止. Any screenshots above are queued in it. What it reads goes to 記事編集 to be checked, and is written only when 保存 is pressed there"),
                ActionField("edit", "Open the 記事編集 window", FieldType.TEXT, hint = "true = open the editor on its own: the article above its screenshots, tap a line on the image to put the caret in it, correct it, drop what you do not want, then 保存. Its menu opens an HTML and the images"),
                ActionField("html", "Article to edit", FieldType.TEXT, hint = "with \"Open the 記事編集 window\" on: the .html to load. Blank opens it empty, to be filled from its own menu"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.find",
            name = "Find Huawei watches",
            description = "List the Huawei watches and bands near this phone with their Bluetooth addresses — for setting up a new watch. Only a watch on its pairing screen is found (a new one, or one released through its own Settings → Disconnect); watches already paired with this phone are listed too. Changes nothing.",
            category = "Health",
            fields = listOf(
                ActionField("store", "Store the list in", FieldType.TEXT, hint = "default HUAWEI_Found — one line per device: address, name, paired (1/0), tab-separated; the number of lines goes to <name>_count"),
                ActionField("seconds", "Search for (seconds)", FieldType.NUMBER, hint = "default 12, which is how long the system's own search runs; 4–30"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.unpair",
            name = "Unpair Huawei watch",
            description = "Forget the watch on this phone — clears the HiChain bind and the Bluetooth pairing, so the next pairing is a clean first bind. RELEASE IT ON THE WATCH FIRST (its Settings → Disconnect): on the Band 11 Pro, doing this while it still thought this phone was its companion deadlocked it, and the only way out was a factory reset, which wipes the device's own stored history. The watch's address is kept — it is public",
            category = "Health",
            fields = listOf(
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the watch's known address"),
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default HUAWEI_ — writes <prefix>Bound and <prefix>Summary"),
                ActionField("store", "Store the result in", FieldType.TEXT, hint = "a variable name to receive the one-line result"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.language",
            name = "Huawei watch language",
            description = "Set the language shown ON THE WATCH, and its unit system. The Band 11 Pro had no language item in its own Settings — the paired phone owns the setting and pushes it — so short of a factory reset this was the only way to change it there. An unsupported language is not an error: the Band 11 Pro fell back to English. Re-asserted on every pairing once set, because any companion the device meets can push its own language over it",
            category = "Health",
            fields = listOf(
                ActionField("locale", "Language", FieldType.TEXT, hint = "a language tag like ja-JP or en-US. Blank = the last one the watch accepted"),
                ActionField("units", "Units", FieldType.TEXT, hint = "metric (default) or imperial — both go in one frame, so this is always sent"),
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the watch's known address"),
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default HUAWEI_ — writes <prefix>BandLocale and <prefix>Summary"),
                ActionField("store", "Store the result in", FieldType.TEXT, hint = "a variable name to receive the one-line result, or the reason it failed"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.files",
            name = "Pull Huawei watch files",
            description = "Fetch the watch's sequence_data and rrisqi_data.bin over the file-transfer service and write them to disk without interpreting them — this is where sleep and the per-beat RR intervals live, neither of which the ordinary sync can reach. sequence_data is a container and which stream id holds sleep is not yet known, so each id is tried in turn and the ones holding nothing are reported as such. Diagnostic: it reads, and changes nothing on the watch",
            category = "Health",
            fields = listOf(
                ActionField("days", "How far back", FieldType.TEXT, hint = "days of history to ask for, 1–30. Default 3"),
                ActionField("ids", "sequence_data stream ids", FieldType.TEXT, hint = "comma-separated. Default 700004,700013,700021 — the three Huawei Health was captured asking for"),
                ActionField("min_gap_min", "Leave between pulls (minutes)", FieldType.NUMBER, hint = "default 10; 0 disables. The Band 11 Pro's file channel degraded under repeated use — a pull six minutes after two large ones returned 8 blocks where a rested one returned 60 — so a pull inside the window is refused with the time remaining rather than attempted"),
                ActionField("force", "Ignore the gap", FieldType.CHECKBOX, hint = "pull now regardless. The window is a judgement from one morning's evidence, not a measurement, so it must never be a wall"),
                ActionField("out", "Write the files to", FieldType.TEXT, hint = "a directory. Blank = the diagnostics directory chosen for 健康"),
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the watch's known address"),
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default HUAWEI_ — writes <prefix>Files and <prefix>Summary"),
                ActionField("store", "Store the result in", FieldType.TEXT, hint = "a variable name to receive the per-file summary"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.time",
            name = "Huawei watch clock",
            description = "Move the watch's clock, so a watch face can be looked at as it renders at some other hour. Not destructive: every session pushes the phone's time anyway, so the next connection puts it back — and this action with no arguments does that deliberately. A jump that crosses midnight can disturb the watch's daily counters, so prefer the smallest move that answers the question. Tick 「Ask first」 and it opens a window with a calendar, a draggable dial and a switch for the phone's own time, which is the version worth keeping on a tile: one task that sets any time and resets",
            category = "Health",
            fields = listOf(
                ActionField("at", "Set to", FieldType.TEXT, hint = "HH:MM today, YYYY-MM-DD HH:MM, a date on its own for midnight, or 'now'/blank to restore the phone's time"),
                ActionField("pick", "Ask first", FieldType.CHECKBOX, hint = "open the picker window instead of setting anything — the date, the dial, and a switch for the phone's time"),
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the watch's known address"),
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default HUAWEI_"),
                ActionField("store", "Store the result in", FieldType.TEXT),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.watchface",
            name = "Install Huawei watch face",
            description = "Push a captured watch face onto the watch. Faces are captured from Huawei Health's own upload — Health downloads them encrypted, decrypts, uploads and deletes, so the file that goes over the air exists nowhere on disk. This installs faces you already own, letting you rotate between them without re-pairing to the other phone; it cannot obtain new ones. The device verifies a SHA-256, so a truncated file is refused rather than installed broken",
            category = "Health",
            fields = listOf(
                ActionField("file", "Face file", FieldType.TEXT, hint = "path to a captured face, e.g. /sdcard/Download/7185695173_2.1.1.bin"),
                ActionField("browse", "Or browse a directory", FieldType.TEXT, hint = "a directory of face ZIPs — opens the picker instead of installing. Blank = install the file above"),
                ActionField("remove", "Remove only", FieldType.TEXT, hint = "<assetId>_<version> to delete from the watch, installing nothing. Making room is its own job — everything else here needs a face to send"),
                ActionField("evict", "Remove first", FieldType.TEXT, hint = "<assetId>_<version> to delete from the watch before installing, in the same session. Needed when the watch is full, and when reinstalling a face it already holds — otherwise the install is short-circuited to an activate and no bytes move"),
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the watch's known address"),
                ActionField("record", "Store record", FieldType.TEXT, hint = "default store = the signed <name>.json beside the face, as Health sends it. none / empty / unsigned (this file's own hash, no signature) are for probing the Watch D3, which refuses any face whose signed record does not match it (100014)"),
                ActionField("mode", "Install mode", FieldType.TEXT, hint = "tag 3 of the announcement, default 1. Health sends 1 to the Band and 5 to the Watch D3; 2 is DELETE — never use it here"),
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default HUAWEI_ — writes <prefix>FaceSent while it runs and <prefix>Summary at the end"),
                ActionField("store", "Store the result in", FieldType.TEXT, hint = "a variable name to receive the one-line result"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.settings",
            name = "Huawei watch recording settings",
            description = "Decide what the watch actually measures. A fresh Band 11 Pro had continuous heart rate, automatic SpO₂, sleep breathing awareness and stress all switched OFF, and a device that is not recording looks exactly like one that cannot — this is the only way to set them without handing the watch back to Huawei Health. Each switch is sent separately, so one refusal does not hide the others. Leave a field blank to leave that setting alone; blank is NOT off",
            category = "Health",
            fields = listOf(
                ActionField("trusleep", "truSleep", FieldType.TEXT, hint = "on / off / blank to leave alone"),
                ActionField("continuous_hr", "Continuous heart rate", FieldType.TEXT, hint = "on / off / blank. OFF on a fresh Band 11 Pro — this is why heart rate can be missing"),
                ActionField("auto_spo2", "Automatic SpO₂", FieldType.TEXT, hint = "on / off / blank. Also off on a fresh Band 11 Pro"),
                ActionField("apnea", "Sleep breathing awareness", FieldType.TEXT, hint = "on / off / blank. The respiratory channel during sleep — off on a fresh Band 11 Pro"),
                ActionField("stress", "Emotions / stress", FieldType.TEXT, hint = "on / off / blank. Real RR-derived stress, unlike the Hume band's device-state index"),
                ActionField("skin_temp", "Skin temperature (Watch D3)", FieldType.TEXT, hint = "on / off / blank. Continuous skin temperature — the D3 only; ignored for the Band"),
                ActionField("arrhythmia", "Arrhythmia detection (Watch D3)", FieldType.TEXT, hint = "on / off / blank. Automatic pulse-wave arrhythmia analysis — the D3 only"),
                ActionField("arrhythmia_alert", "Arrhythmia alerts (Watch D3)", FieldType.TEXT, hint = "on / off / blank — the D3 only"),
                ActionField("ecg", "Activate ECG (Watch D3)", FieldType.TEXT, hint = "on = activate the watch's ECG app (needed once, e.g. after a reset). Blank leaves it; there is no deactivate"),
                ActionField("arterial_stiffness", "Activate arterial stiffness (Watch D3)", FieldType.TEXT, hint = "on = activate the watch's arterial-stiffness app (once). Blank leaves it"),
                ActionField("high_hr", "High heart-rate alert", FieldType.TEXT, hint = "a bpm threshold to enable (Health uses 120), or off"),
                ActionField("low_hr", "Low heart-rate alert", FieldType.TEXT, hint = "a bpm threshold to enable (Health uses 40), or off"),
                ActionField("low_spo2", "Low SpO₂ alert", FieldType.TEXT, hint = "a percentage to enable (Health uses 90), or off"),
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the watch's known address"),
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default HUAWEI_"),
                ActionField("store", "Store the result in", FieldType.TEXT, hint = "a variable name to receive the per-setting result"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ui.click",
            name = "Tap by label",
            description = "Press a control in another app by the words on it, using the accessibility service",
            category = "System",
            fields = listOf(
                ActionField("text", "Label(s)", required = true, hint = "comma-separated alternatives — give the label in every language the phone might be in, e.g. ビデオ,Video"),
                ActionField("package", "Only in this app", hint = "package name, e.g. com.huawei.camera — leave empty to search whatever is in front"),
                ActionField("timeout", "Wait for it (ms)", FieldType.NUMBER, hint = "default 3000. The control often appears a moment after the app does"),
                ActionField("store", "Store what was clicked in", hint = "the label actually matched, or empty when nothing did"),
                ActionField("skip_fields", "Skip text fields", FieldType.CHECKBOX, hint = "on: never press a text field whose content matches — after typing a name into a search box, the box holds the same words as the result"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ui.find",
            name = "Find on screen",
            description = "Where a control or a window of another app is on screen, in pixels, using the accessibility service — to place a scene beside it. Nothing is pressed",
            category = "System",
            fields = listOf(
                ActionField("text", "Label(s)", hint = "comma-separated alternatives, e.g. Scrollshot,スクロールショット — empty: the first window of the app below"),
                ActionField("package", "Only in this app", hint = "package name — with no label, the app's first window is found, which also tells whether it shows one at all"),
                ActionField("timeout", "Wait for it (ms)", FieldType.NUMBER, hint = "default 0: look once. Up to 30000"),
                ActionField("prefix", "Store under (prefix)", hint = "default ui → %ui_found (true / false), %ui_left, %ui_top, %ui_right, %ui_bottom, %ui_width, %ui_height, %ui_text, %ui_package"),
                ActionField("windows", "Store the window list in", hint = "variable: every window on screen, one per line, as package|type|title|left,top,right,bottom"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "screen.context",
            name = "Remember what is on screen",
            description = "Ask the app in front for its page, article or place in a book and for the words it shows, just before a screenshot is taken. It does not wait for the answer",
            category = "System",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "image.enrich",
            name = "File screenshots",
            description = "Write link and title into a screenshot, make it small, and move it into the directory of its category",
            category = "File",
            fields = listOf(
                ActionField("path", "Picture or directory", required = true, hint = "one screenshot, or a directory whose screenshots are filed one after the other"),
                ActionField("names", "Names in the directory", hint = "how the names begin, separated by spaces, e.g. Screenshot_"),
                ActionField("hold_pills", "Wait for the buttons beside the thumbnail", FieldType.CHECKBOX, hint = "a screenshot is left alone while its buttons stand there, and for a moment after one was tapped. Default off"),
                ActionField("min_age", "Leave out the last … seconds", FieldType.NUMBER, hint = "in a directory: files changed more recently wait for the next pass. Default 0"),
                ActionField("directory", "Directory", required = true, hint = "the categories become subdirectories of it"),
                ActionField("rules", "Rules for the category", FieldType.MULTILINE, hint = "one per line, the first that fits wins: 読み物 = kind:page, site:*.example.org — with app: site: kind: title: text: code: and * for any characters. Empty: the built-in rules"),
                ActionField("quality", "Quality", FieldType.NUMBER, hint = "of the WebP picture, 1–99. Default 80"),
                ActionField("skip", "Apps without a link", hint = "package names separated by spaces, * allowed — banks and the like"),
                ActionField("originals", "Keep the originals in", required = true, hint = "a directory, or the word delete: then the original is removed once the new file has been read back and checked"),
                ActionField("tag_rules", "Rules for the tags", FieldType.MULTILINE, hint = "one per line, every line that fits gives its tag: [76] = kind:page, kind:article — with the conditions of the category rules. Empty: the built-in rules"),
                ActionField("notice_seconds", "Bar after filing stays (seconds)", FieldType.NUMBER, hint = "the bar at the bottom that says where the picture went, with Delete, Rename, Move and OK. Default 6; 0: no bar"),
                ActionField("prefix", "Store under (prefix)", hint = "default shot → %shot_count, %shot_waiting, %shot_failed, %shot_error, and of the last one %shot_path, %shot_category, %shot_link"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "shot.pills",
            name = "Buttons beside the screenshot",
            description = "Show “Highlight”, “To PC”, “Share” and “Keep”, and in a browser “Whole page”, to the right of the system's screenshot thumbnail as soon as it is in sight. They never come without it, and go when a scrollshot starts",
            category = "System",
            fields = listOf(
                ActionField("path", "Picture", required = true, hint = "the file of the screenshot"),
                ActionField("package", "App that shows the thumbnail", required = true, hint = "its package name, e.g. com.huawei.HwMultiScreenShot"),
                ActionField("mark_task", "Task of “Highlight”", hint = "the task's name; it gets the picture's path as %shot_path. Empty: no such button"),
                ActionField("send_task", "Task of “To PC”", hint = "the task's name; it gets the picture's path as %shot_path. Empty: no such button"),
                ActionField("page_task", "Task of “Whole page”", hint = "the task's name; it gets the picture's path as %shot_path. Empty: no such button"),
                ActionField("share_task", "Task of “Share”", hint = "the task's name; it gets the picture's path as %shot_path. Empty: no such button"),
                ActionField("keep_task", "Task of “Keep”", hint = "the task's name; it gets the picture's path as %shot_path. Empty: no such button"),
                ActionField("keep_label", "Word on “Keep”", hint = "what the button says, for example the prefix the picture gets: 000_…. Empty: Keep"),
                ActionField("mark_apps", "Apps with “Highlight”", hint = "package names separated by spaces, * for any characters. Default *"),
                ActionField("page_apps", "Apps with “Whole page”", hint = "package names separated by spaces. Only 白い熊 火狐 can draw a whole page: shiroikuma.kako. Empty: nowhere"),
                ActionField("timeout", "Seconds they stay", FieldType.NUMBER, hint = "default 5. A touch beside them removes them earlier"),
                ActionField("gap", "Distance from the thumbnail (px)", FieldType.NUMBER, hint = "default 24"),
                ActionField("shift", "Shift down (px)", FieldType.NUMBER, hint = "negative moves them up. Default 0: level with the middle of the thumbnail"),
                ActionField("mark_colour", "Colour of “Highlight”", FieldType.COLOR, hint = "default #FFFF00"),
                ActionField("send_colour", "Colour of “To PC”", FieldType.COLOR, hint = "default #0050FF"),
                ActionField("page_colour", "Colour of “Whole page”", FieldType.COLOR, hint = "its frame and word. Default #FFFF00"),
                ActionField("share_colour", "Colour of “Share”", FieldType.COLOR, hint = "default #0050FF"),
                ActionField("keep_colour", "Colour of “Keep”", FieldType.COLOR, hint = "default #FFFFFF"),
                ActionField("scrollshot", "Word under the thumbnail", hint = "alternatives separated by commas. Default Scrollshot,スクロールショット"),
                ActionField("share", "Word at its lower end", hint = "alternatives separated by commas. Default Share,共有"),
                ActionField("prefix", "Store under (prefix)", hint = "default pills → %pills_shown, %pills_ms, %pills_why"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "shot.highlight",
            name = "Highlight in a screenshot",
            description = "Open a screenshot in a window where text is marked with a marker, a pen draws freely, the picture is cut to a part, and a note and tags are added. On closing, the picture is filed that way",
            category = "File",
            fields = listOf(
                ActionField("path", "Picture", required = true, hint = "the file of the screenshot"),
                ActionField("directory", "Directory", required = true, hint = "the categories become subdirectories of it"),
                ActionField("rules", "Rules for the category", FieldType.MULTILINE, hint = "one per line, the first that fits wins: 読み物 = kind:page, site:*.example.org — with app: site: kind: title: text: code: and * for any characters. Empty: the built-in rules"),
                ActionField("quality", "Quality", FieldType.NUMBER, hint = "of the WebP picture, 1–99. Default 80"),
                ActionField("skip", "Apps without a link", hint = "package names separated by spaces, * allowed — banks and the like"),
                ActionField("originals", "Keep the originals in", required = true, hint = "a directory, or the word delete: then the original is removed once the new file has been read back and checked"),
                ActionField("ocr", "Read the text where no app gives it", FieldType.CHECKBOX, hint = "default on"),
                ActionField("colour", "Colour of the marker", FieldType.COLOR, hint = "default #FFF000"),
                ActionField("pen_colour", "Colour of the pen", FieldType.COLOR, hint = "default #FFFF00"),
                ActionField("pen_width", "Thickness of the pen", FieldType.NUMBER, hint = "in dp, 1–40. Default 4"),
                ActionField("send_task", "Task that sends it to the PC", hint = "the task's name; it gets the picture's path as %shot_path. Empty: the window has no “To PC”"),
                ActionField("lookup_colour", "Colour of the second marker", FieldType.COLOR, hint = "for what is to be looked up later. Default #40C4FF"),
                ActionField("tag_rules", "Rules for the tags", FieldType.MULTILINE, hint = "one per line, every line that fits gives its tag: [76] = kind:page, kind:article — with the conditions of the category rules. Empty: the built-in rules"),
                ActionField("tags_file", "Tag list", hint = "an Org file with one tag per list item: - 哲学 :: philosophy. Empty: the window offers no tags"),
                ActionField("quotes_file", "Quotes file", hint = "an Org file; each quote is written under the headline of its book or site. Empty: nowhere"),
                ActionField("mode", "Opened to share", hint = "the word share: the window ends in the list of apps that take a picture, and files the picture only if asked to there. Empty: it files on closing"),
                ActionField("share_directory", "Directory of “Save” when sharing", hint = "where the shared picture is filed if “Save” is switched on there. Default /sdcard/tmp"),
                ActionField("keep_prefix", "Name of a kept screenshot begins with", hint = "default 000_"),
                ActionField("notice_seconds", "Bar after filing stays (seconds)", FieldType.NUMBER, hint = "the bar at the bottom that says where the picture went, with Delete, Rename, Move and OK. Default 6; 0: no bar"),
                ActionField("show", "Say where it was filed", FieldType.CHECKBOX, hint = "a short flash after filing. Default off; a failure is always shown"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "shot.page",
            name = "Whole page of a screenshot",
            description = "Have the browser in a screenshot draw its whole page, and file that picture in place of the screenshot. A button “Highlight” then offers to mark something in it. If it cannot be done, the screenshot itself is filed",
            category = "File",
            fields = listOf(
                ActionField("path", "Picture", required = true, hint = "the file of the screenshot"),
                ActionField("directory", "Directory", required = true, hint = "the categories become subdirectories of it"),
                ActionField("rules", "Rules for the category", FieldType.MULTILINE, hint = "one per line, the first that fits wins: 読み物 = kind:page, site:*.example.org — with app: site: kind: title: text: code: and * for any characters. Empty: the built-in rules"),
                ActionField("quality", "Quality", FieldType.NUMBER, hint = "of the WebP picture, 1–99. Default 80"),
                ActionField("skip", "Apps without a link", hint = "package names separated by spaces, * allowed — banks and the like"),
                ActionField("originals", "Keep the originals in", required = true, hint = "a directory, or the word delete: then the original is removed once the new file has been read back and checked"),
                ActionField("tag_rules", "Rules for the tags", FieldType.MULTILINE, hint = "one per line, every line that fits gives its tag: [76] = kind:page, kind:article — with the conditions of the category rules. Empty: the built-in rules"),
                ActionField("tags_file", "Tag list", hint = "an Org file with one tag per list item: - 哲学 :: philosophy. Empty: the window offers no tags"),
                ActionField("quotes_file", "Quotes file", hint = "an Org file; each quote is written under the headline of its book or site. Empty: nowhere"),
                ActionField("lookup_colour", "Colour of the second marker", FieldType.COLOR, hint = "for what is to be looked up later. Default #40C4FF"),
                ActionField("show", "Say where it was filed", FieldType.CHECKBOX, hint = "a short flash after filing. Default off; a failure is always shown"),
                ActionField("timeout", "Seconds “Highlight” is offered", FieldType.NUMBER, hint = "after the page is drawn. Default 5, 0 = never"),
                ActionField("mark_colour", "Colour of “Highlight”", FieldType.COLOR, hint = "default #FFFF00"),
                ActionField("colour", "Colour of the marker", FieldType.COLOR, hint = "default #FFF000"),
                ActionField("pen_colour", "Colour of the pen", FieldType.COLOR, hint = "default #FFFF00"),
                ActionField("pen_width", "Thickness of the pen", FieldType.NUMBER, hint = "in dp, 1–40. Default 4"),
                ActionField("gap", "Distance from the thumbnail (px)", FieldType.NUMBER, hint = "default 24"),
                ActionField("shift", "Shift down (px)", FieldType.NUMBER, hint = "negative moves them up. Default 0: level with the middle of the thumbnail"),
                ActionField("notice_seconds", "Bar after filing stays (seconds)", FieldType.NUMBER, hint = "the bar at the bottom that says where the picture went, with Delete, Rename, Move and OK. Default 6; 0: no bar"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ui.type",
            name = "Type into field",
            description = "Put text into a text field of the app in front (a search box), using the accessibility service",
            category = "System",
            fields = listOf(
                ActionField("text", "Text", required = true, hint = "what to type — Japanese works, e.g. %label"),
                ActionField("package", "Only in this app", hint = "package name — leave empty for whatever is in front"),
                ActionField("timeout", "Wait for the field (ms)", FieldType.NUMBER, hint = "default 3000"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "claude.message",
            name = "Ask Claude",
            description = "Send a prompt to Anthropic's Claude and keep the answer in a variable",
            category = "Network",
            fields = listOf(
                ActionField("api_key", "Anthropic API key", required = true, hint = "sk-ant-… — usually a variable set in the project's 01 settings task"),
                ActionField("prompt", "Prompt", FieldType.MULTILINE, hint = "the question; or give a file below"),
                ActionField("prompt_file", "Prompt from file", hint = "absolute path, read when Prompt is empty"),
                ActionField("system", "System prompt", FieldType.MULTILINE, hint = "who Claude is and how to answer"),
                ActionField("model", "Model", hint = "default claude-opus-5-5"),
                ActionField("effort", "Effort", hint = "low / medium / high / xhigh / max — default high"),
                ActionField("max_tokens", "Max tokens", FieldType.NUMBER, hint = "default 16000"),
                ActionField("schema", "Answer as JSON matching", FieldType.MULTILINE, hint = "a JSON Schema object; every object in it needs \"additionalProperties\": false"),
                ActionField("fallbacks", "Fall back if declined", FieldType.CHECKBOX, hint = "on by default: a request a safety classifier declines is re-run on Anthropic's recommended fallback model"),
                ActionField("response_var", "Variable", hint = "default claude — also writes _stop, _model, _tokens, _error"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.entry",
            name = "言語島: write sentences",
            description = "Open 言語島's sentence entry; its 「訳して音声を作る」 button starts translation and voicing",
            category = "App",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.capture",
            name = "言語島: walk capture",
            description = "Eyes-free sentence capture for 物理鍵: mode toggles capture mode (start buzz / three buzzes off), sentence starts or saves one sentence (one buzz / two buzzes). Clips go to 白い熊 kxkb for review",
            category = "Media",
            fields = listOf(
                ActionField("op", "What the press does", FieldType.DROPDOWN, options = listOf("mode", "sentence"), hint = "mode = vol-down triple (toggle capture mode); sentence = vol-down single (start / save)"),
                ActionField("store", "Variable for the outcome", hint = "optional — a one-line result, e.g. saved <uuid>"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.inbox",
            name = "言語島: file captured sentences",
            description = "Open 言語島's 未分類 page — sentences reviewed in kxkb, each with Claude's proposed island; change one or many, then すべて確定",
            category = "App",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.listen",
            name = "言語島: listen",
            description = "Open 言語島's player — Listen, Shadow or Recall, over the lock screen, a tapped word looked up in 白い熊の辞書",
            category = "Media",
            fields = listOf(
                ActionField("mode", "Open on", FieldType.DROPDOWN, options = listOf("listen", "shadow", "recall"), hint = "optional — the mode the picker starts on (default listen)"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.board",
            name = "言語島: board",
            description = "Open 言語島's board — every 言語島 task as a picture tile; long-press and drag to reorder",
            category = "App",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "org.inbox",
            name = "Org: Inbox",
            description = "Open 受信箱, the inbox of the Org file, in this app's own window — play a memo, edit a heading or a text, delete an entry. Every change is made by Emacs, started in the background when it is not running",
            category = "App",
            fields = listOf(
                ActionField("view", "View", FieldType.DROPDOWN, hint = "rows — one line per entry, one of them open; outline — as Org draws it", options = listOf("rows", "outline")),
                ActionField("heading", "Section", hint = "empty: 受信箱"),
                ActionField("file", "Org file", hint = "empty: Emacs's own notes file", pathPicker = true),
                ActionField("token", "Token", hint = "only if Emacs asks for one"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.history",
            name = "Notification History",
            description = "Open the notification history — the notifications that arrived, newest first, with app, text, time and whether each sounded",
            category = "Notification",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.history.find",
            name = "Notification History: Find Row",
            description = "The history's row of a notification that is still in the panel: its number into a variable, empty when there is none. Ask this before deciding whether a re-post updates the row or is a new one. With a time instead of a key: the notification that sounded at that moment.",
            category = "Notification",
            fields = listOf(
                ActionField("key", "Notification key", hint = "%NOTIF_KEY of a notification trigger"),
                ActionField("time", "Sounded at (ms)", hint = "instead of a key: %SOUND_TIME — the notification that sounded then"),
                ActionField("package", "Package", hint = "with a time: %SOUND_PACKAGE; empty = any app"),
                ActionField("within", "Within (ms)", FieldType.NUMBER, hint = "with a time: how long before it the notification may have arrived (default 5000)"),
                ActionField("store", "Store variable", hint = "receives the row's number (default: nh_row); empty when none"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.history.record",
            name = "Notification History: Record",
            description = "Write one arrival into the notification history. A row of the same key that is still marked as in the panel is closed first.",
            category = "Notification",
            fields = listOf(
                ActionField("key", "Notification key", required = true, hint = "%NOTIF_KEY"),
                ActionField("package", "Package", required = true, hint = "%NOTIF_PACKAGE"),
                ActionField("channel", "Channel", hint = "%NOTIF_CHANNEL"),
                ActionField("app", "App name", hint = "%NOTIF_APP; empty = looked up from the package"),
                ActionField("title", "Title", hint = "%NOTIF_TITLE"),
                ActionField("text", "Text", hint = "%NOTIF_BODY"),
                ActionField("time", "Arrival time (ms)", hint = "%NOTIF_TIME; empty = now"),
                ActionField("sounded", "Sounded", hint = "%NOTIF_ALERTED — true marks the row 鳴"),
                ActionField("protected", "Protected", hint = "%NOTIF_PROTECTED — true keeps the row without title and text"),
                ActionField("state", "Kind of row", hint = "sound = a sound that came without a notification; the text is then %SOUND_FACTS"),
                ActionField("store", "Store variable", hint = "optional: receives the new row's number"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.history.update",
            name = "Notification History: Update Row",
            description = "Bring a row of the notification history up to date with the title and text of a quiet re-post",
            category = "Notification",
            fields = listOf(
                ActionField("id", "Row number", required = true, hint = "from Notification History: Find Row"),
                ActionField("title", "Title", hint = "%NOTIF_TITLE"),
                ActionField("text", "Text", hint = "%NOTIF_BODY"),
                ActionField("protected", "Protected", hint = "%NOTIF_PROTECTED — true empties title and text"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.history.mark",
            name = "Notification History: Mark Row",
            description = "A notification left the panel: mark its row as opened or dismissed",
            category = "Notification",
            fields = listOf(
                ActionField("key", "Notification key", required = true, hint = "%NOTIF_KEY of a notification_removed trigger"),
                ActionField("state", "State", FieldType.DROPDOWN, hint = "%NOTIF_REASON gives one of the two", options = listOf("dismissed", "opened")),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.history.config",
            name = "Notification History: Settings",
            description = "Hand the notification history its settings. Only the fields that are filled in change.",
            category = "Notification",
            fields = listOf(
                ActionField("monitor", "Notifications monitor", hint = "true / false — the permanent, silent notification with the latest arrivals"),
                ActionField("days", "Days kept", FieldType.NUMBER, hint = "older rows are removed"),
                ActionField("font", "Font of the icon's number", hint = "file name of an imported font; - = chosen by itself"),
                ActionField("settings_task", "Settings task", hint = "the task the window's gear runs"),
                ActionField("hide_task", "Hide task", hint = "the task “hide this app / channel” runs; it reads %hide_package and %hide_channel"),
                ActionField("sounds", "Watch for sounds", hint = "true / false — raise the event “sound” for every notification sound, ringtone and alarm, whoever plays it"),
                ActionField("legacy_prefix", "Old settings into (prefix)", hint = "what the app held before 1.4.0: %<prefix>monitor, days, font, apps, channels"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.history.clear",
            name = "Notification History: Delete",
            description = "Delete rows of the notification history: all of them, one app's, or one channel's. The notifications in the panel stay where they are.",
            category = "Notification",
            fields = listOf(
                ActionField("package", "Package", hint = "empty = the whole history"),
                ActionField("channel", "Channel", hint = "with a package: only this channel's rows"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.stats",
            name = "言語島: statistics",
            description = "Open 言語島's statistics — the listening calendar, time of day, per-island progress, what is due",
            category = "App",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.import",
            name = "言語島: import",
            description = "Open 言語島's import window — paste a 「言語島 取込」 text of terms, examples and sentences, check the preview, file and voice it",
            category = "App",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.vocab",
            name = "言語島: vocabulary",
            description = "Open 言語島's vocabulary reference — 白い熊's own terms by island, Japanese→English and back, searchable, with examples and 辞書's entry",
            category = "App",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.islands",
            name = "言語島: edit islands",
            description = "Open 言語島's island editor — reorder, move, delete, edit English or Japanese, set a word's reading",
            category = "App",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.generate",
            name = "言語島: translate and voice",
            description = "Translate 言語島's new sentences with Claude, have 白い熊 音声 voice them, and tidy the directories",
            category = "App",
            fields = listOf(
                ActionField("wait", "Wait until done", FieldType.CHECKBOX, hint = "on by default; off starts it in the background"),
                ActionField("window", "Show the progress window", FieldType.CHECKBOX, hint = "on by default: the steps as they happen, and the outcome with a Close button"),
                ActionField("store", "Variable prefix", hint = "default gengoshima — writes the summary and _translated, _voiced, _failed"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.anki_sync",
            name = "言語島: sync everything with 暗記",
            description = "The usual run, ending in a FULL sync with 白い熊 暗記 — every sentence sent, 言語島 notes no sentence owns any more deleted",
            category = "App",
            fields = listOf(
                ActionField("wait", "Wait until done", FieldType.CHECKBOX, hint = "on by default; off starts it in the background"),
                ActionField("window", "Show the progress window", FieldType.CHECKBOX, hint = "on by default"),
                ActionField("store", "Variable prefix", hint = "default gengoshima"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "gengoshima.anki_adopt",
            name = "言語島: take the islands from 暗記",
            description = "Once: the Language Islands notes in 白い熊 暗記 become 言語島 islands and sentences, are voiced afresh, and are handed back adopted — review history kept",
            category = "App",
            fields = listOf(
                ActionField("wait", "Wait until done", FieldType.CHECKBOX, hint = "on by default; off starts it in the background"),
                ActionField("window", "Show the progress window", FieldType.CHECKBOX, hint = "on by default"),
                ActionField("store", "Variable prefix", hint = "default gengoshima"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "onse.render",
            name = "Voice sentences with 白い熊 音声",
            description = "Have 白い熊 音声 read Japanese sentences aloud into OGG files, one per line, and report how long it took",
            category = "App",
            fields = listOf(
                ActionField("texts", "Sentences", required = true, hint = "one per line; what VOICEVOX reads — write a word in katakana to force its reading"),
                ActionField("dir", "Directory to write into", required = true, hint = "absolute path; the files are <prefix>001.ogg, <prefix>002.ogg, …"),
                ActionField("prefix", "File name prefix"),
                ActionField("speaker", "Voice (style id)", hint = "default 31 — No.7 / 読み聞かせ"),
                ActionField("speed", "Speed", hint = "default 1.15"),
                ActionField("pitch", "Pitch", hint = "−0.15…+0.15, default 0"),
                ActionField("intonation", "Intonation", hint = "default 1.0"),
                ActionField("gap_pre", "Silence before (s)", hint = "default 0.1"),
                ActionField("gap_post", "Silence after (s)", hint = "default 0.1"),
                ActionField("bitrate_kbps", "Opus bitrate (kbps)", hint = "default 32"),
                ActionField("token", "Automation token", hint = "only if 白い熊 音声 asks for one"),
                ActionField("stall", "Give up after this much silence (s)", FieldType.NUMBER, hint = "default 90 — the longest wait between two replies; the first also loads the voice"),
                ActionField("store", "Variable prefix", hint = "default onse — writes onse_result, onse_ok, onse_files, onse_durations, onse_errors, onse_wake_ms, onse_first_ms, onse_elapsed_ms"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.almanacwatch",
            name = "Watch for a newer almanac",
            description = "Check periodically whether a newer almanac has been published, and say so — for when a set had to be built on a stale one",
            category = "System",
            fields = listOf(
                ActionField("have", "The vintage to beat", required = true, hint = "ISO date of the almanac the set was built on — %HUAWEI_PgnssAlmanacHave, written by the build"),
                ActionField("task", "Run this when one appears", hint = "task name for the notification's tap; default 衛星 生成 -- [727]"),
                ActionField("stop", "Stop watching", FieldType.CHECKBOX, hint = "cancel a watch that is running"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.gnss",
            name = "Huawei watch GNSS",
            description = "Serve the watch its satellite assistance data, so a GPS fix takes seconds instead of minutes",
            category = "System",
            fields = listOf(
                ActionField("dir", "Directory holding the files", required = true, hint = "the watch asks by NAME, so the files must be called HW_AGNSS_RTCM_33 and HW_PGNSS_* — put them there with an http.get task"),
                ActionField("files", "Which files to offer", hint = "comma-separated names. Default: all seven. Serving only HW_AGNSS_RTCM_33 is legitimate — it is the one that expires in hours"),
                ActionField("stage_from", "Seed the app's store from", hint = "one-off: copies files from this directory into the app's own storage. adb push cannot reach internal storage, and the predicted-ephemeris files cannot be downloaded, so this is their way in"),
                ActionField("cancel_var", "Cancel variable", hint = "set it to 1 to call the wait off — for a long watch left running in the background"),
                ActionField("wait", "Seconds to wait for the watch to ask", hint = "default 20. The watch asks on its own when its data is stale"),
                ActionField("announce", "Send the ready signal anyway", FieldType.CHECKBOX, hint = "on by default. The Band 11 Pro opened the transfer 24 ms after this signal, so it may be the whole trigger"),
                ActionField("panel", "Drive the four-step panel", FieldType.CHECKBOX, hint = "off by default. On, this reports into <prefix>PgnssSteps as steps 3 and 4 — the second half of a run whose first half was the predicted-ephemeris action, so one panel follows the whole flow"),
                ActionField("min_hours", "Refuse a set with less than this left", hint = "hours. What the caller asserts about the set it is handing over: a run that has just BUILT one holds 72, so a smaller number means the build did not happen and the store still has yesterday's. Empty = no bar (only a wholly expired set is refused)"),
                ActionField("serve_stale", "Hand over an old set on purpose", FieldType.CHECKBOX, hint = "off by default: while a failed build is standing, nothing is handed over, because the watch must not be given the previous set as though it were new. 衛星 再送 is the deliberate exception"),
                ActionField("address", "Watch address", hint = "defaults to the paired watch"),
                ActionField("prefix", "Variable prefix", hint = "default HUAWEI_"),
                ActionField("store", "Store the summary in"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.pgnss",
            name = "Huawei watch predicted ephemeris",
            description = "Build the watch's 72-hour satellite forecast on the phone and put it where the GNSS action serves from. Huawei's own endpoint for this needs a credential issued to Health, so the set is made here instead — from free orbit products, about 25 MB downloaded fresh every run and several minutes of arithmetic",
            category = "System",
            fields = listOf(
                ActionField("dir", "Directory to write the set into", hint = "default gnss — the SAME directory the Huawei watch GNSS action reads. Six files land here: HW_PGNSS_GPS, _BDS, _GLONASS, _GALILEO, _QZS and _EXTRA"),
                ActionField("work", "Scratch directory", hint = "where the downloads land. Default: the app's cache. Emptied at the end of every run, successful or not — a kept orbit product is a WRONG orbit product a day later"),
                ActionField("cancel_var", "Cancel variable", hint = "set it to 1 to stop the build — it is minutes of work and needs a way out that is not force-stopping the app"),
                ActionField("notify_failure", "Notify of a failure", hint = "default true: a build that fails posts the app's own loud notification. false = the task tells of it itself"),
                ActionField("copy_to", "Also copy the set to", hint = "empty = do not copy. Give it a directory such as /sdcard/tmp and the six files land there under a datetime stamp, with a built.txt naming the window they carry — which is what scripts/pgnss-grade.py needs to grade the orbits"),
                ActionField("force", "Run it anyway", FieldType.CHECKBOX, hint = "off by default. Without it the build is refused below 20 % battery: it is several minutes of every core. Charging is never required"),
                ActionField("workers", "Cores to use", hint = "empty = all but two, the fastest. A number limits the arithmetic to that many cores: the build takes longer and the phone stays cooler — for a run nobody waits for"),
                ActionField("prefix", "Variable prefix", hint = "default HUAWEI_ — writes <prefix>PgnssSteps, PgnssPhase, PgnssDetail, PgnssCount, PgnssPct, PgnssElapsed, PgnssEta, PgnssLog, PgnssResult and PgnssFailed"),
                ActionField("store", "Store the summary in"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.weather",
            name = "Huawei watch weather",
            description = "Put weather on the watch's screen. The Band 11 Pro never fetched anything — it displayed whatever the phone last pushed — so any task that can obtain a temperature can drive this, with no Huawei account. Condition icons are deliberately not sent: one capture cannot pin their codes, and a confidently wrong icon is worse than none",
            category = "Health",
            fields = listOf(
                ActionField("place", "Place name", FieldType.TEXT, hint = "shown on the watch, plain ASCII"),
                ActionField("temperature", "Temperature °C", FieldType.TEXT, hint = "required"),
                ActionField("humidity", "Humidity %", FieldType.TEXT, hint = "optional"),
                ActionField("high", "High °C", FieldType.TEXT, hint = "optional"),
                ActionField("low", "Low °C", FieldType.TEXT, hint = "optional"),
                ActionField("latitude", "Latitude", FieldType.TEXT, hint = "optional; sent with longitude as the phone's position"),
                ActionField("longitude", "Longitude", FieldType.TEXT, hint = "optional"),
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the watch's known address"),
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default HUAWEI_"),
                ActionField("store", "Store the result in", FieldType.TEXT, hint = "a variable name to receive the one-line result"),
                ActionField("raw", "Replay these exact bytes", FieldType.TEXT, hint = "diagnostic. Hex for the whole 0x0F/0x01 payload, sent verbatim instead of the fields above — the way to test Health's captured frame without guessing which of five differences matters"),
                ActionField("enable", "Send the weather-on first", FieldType.CHECKBOX, hint = "diagnostic. 0x0F/0x0C {129:{2:01}} — the ON half of the switch, which Health sends at pairing and we never send at all"),
                ActionField("uv", "UV index", hint = "0–11. Shown on the Band 11 Pro's own UV page"),
                ActionField("wind", "Wind speed (km/h)", hint = "the Band 11 Pro worked the Beaufort level out from this itself"),
                ActionField("hourly_start", "First hourly entry (epoch seconds)", hint = "from the source's own alignment. Defaults to flooring the clock to the hour, which is wrong in a half-hour time zone"),
                ActionField("hourly_uv", "Hourly UV index", hint = "comma-separated, same hours as `hourly`. The Band 11 Pro's \"Highest level\" was the maximum of these. An EMPTY element is a gap and keeps its position — the hour is filled by carrying the last real reading"),
                ActionField("hourly_condition", "Hourly conditions", hint = "comma-separated words (clear, partly_cloudy, rain, snow, …), same hours as `hourly`"),
                ActionField("hourly_feels", "Hourly apparent temperature (°C)", hint = "comma-separated, same hours as `hourly`. Defaults to the plain temperature"),
                ActionField("daily_high", "Daily highs (°C)", hint = "comma-separated, FIRST = today. The Band 11 Pro refused a forecast with fewer than 8 days, so a shorter list is stretched by repeating the last one"),
                ActionField("daily_low", "Daily lows (°C)", hint = "comma-separated, same days as `daily_high`"),
                ActionField("daily_condition", "Daily conditions", hint = "comma-separated words, same days as `daily_high`"),
                ActionField("hourly", "Hourly temperatures (°C)", hint = "comma-separated, FIRST = the hour we are in. The Band 11 Pro refused a forecast that is not exactly 24 hours, so a shorter list is stretched by repeating the last value — which is a flat line, not a forecast. Give it 24 when the source has them"),
                ActionField("daily", "Days", hint = "one per ';', each high/low or high/low/condition, FIRST = today"),
                ActionField("pre_reads", "Health's three reads first", FieldType.CHECKBOX, hint = "diagnostic. Sends 0x0F/0x02, 0x06 and 0x0A ahead of the push, where Health sends them. The forecast was never once applied by the Band 11 Pro; this is the remaining difference in the sequence"),
                ActionField("read_back", "Read the watch back afterwards", FieldType.CHECKBOX, hint = "diagnostic. Asks 0x0F/0x02, 0x06 and 0x0A with tag 1 zero-length (the READ form) and reports the answers, in the hope of an oracle that does not need eyes on the watch"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.workouts",
            name = "Huawei watch workouts",
            description = "Read the workouts the watch recorded — walks with their GPS tracks, and strength sessions, which have none. A workout is not part of the ordinary sync: it is an object the device numbered, with its own summary, its own heart rate stream (every five seconds on the Band 11 Pro) and the recovery curve it takes afterwards. Two things about a track file's decoding are unproven, so the raw bytes are always kept beside the GPX",
            category = "Health",
            fields = listOf(
                ActionField("chizu_token", "白い熊 地図 token", FieldType.TEXT, hint = "from 地図 → Export / Import. Kept once given, because the window's Send button runs long after this action has finished"),
                ActionField("browse", "Or open the window", FieldType.TEXT, hint = "a directory of workouts — opens the grid instead of asking the watch. Blank = ask the watch for new ones"),
                ActionField("kind", "Which workouts", FieldType.TEXT, hint = "strength = 「重量挙げ」, the lifting sessions. Blank = 「運動」, the walks. The watch is always asked for the whole window either way; this decides what the window shows"),
                ActionField("days", "How far back (days)", FieldType.NUMBER, hint = "default 7, coerced to 1..30. The Band 11 Pro discarded older tracks, so a long window mostly costs round trips"),
                ActionField("out", "Keep walks in", FieldType.TEXT, hint = "one directory per walk, holding the route as GPX, the raw bytes off the watch, and the map 地図 draws. The raw file is kept because a format understood slightly wrongly can only be corrected by re-reading it — which has already happened once"),
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the watch's known address"),
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default HUAWEI_ — writes <prefix>Workouts, <prefix>Tracks, <prefix>Lifts, <prefix>Gpx (the newest track's path) and <prefix>Summary"),
                ActionField("store", "Store the summary in", FieldType.TEXT, hint = "a variable name to receive the one-line result"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.probe",
            name = "Probe Huawei watch",
            description = "Ask the watch what it actually supports and write the answer to a file — its service census, its command census, and which fitness count commands respond. Diagnostic: it reads and counts, and changes nothing on the watch. Run it again after a firmware update",
            category = "Health",
            fields = listOf(
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the watch's known address"),
                ActionField("out", "Write the report to", FieldType.TEXT, hint = "blank = huawei-probe_<millis>.txt in the diagnostics directory chosen for 健康. The path is also left in %HUAWEI_ProbeFile"),
                ActionField("store", "Store the path in", FieldType.TEXT, hint = "a variable name to receive the report's path, or the reason it failed"),
                ActionField("full", "Full capability census", FieldType.CHECKBOX, hint = "default off. Asks the device about EVERY service id 0x01-0xFF, every command of each supported service and the expand bitmap — reads only, the same three questions Health asks on every connect — then stops. Saved per device and written beside the report as <out>_capabilities.json. For a new device (the Watch D3): the ordinary census only asks about the Band's 46 services"),
                ActionField("sweep", "Also probe unknown commands", FieldType.CHECKBOX, hint = "default off. Sends a count-shaped payload to fitness commands whose meaning is unknown — on the Band 11 Pro five of them ACCEPTED it and returned nothing, so this may set something on the watch. Only turn it on deliberately"),
                ActionField("warmup", "Warm-up before listening", FieldType.TEXT, hint = "diagnostic. Comma-separated from 0107,0105,0102,0103,0137,1a05 — or `all`. These are the six commands Huawei Health sends on EVERY reconnect and our routine session sends none of; the Band 11 Pro's first unsolicited frame arrived 104 ms after the last of them. None writes a setting, a clock or any wizard state"),
                ActionField("listen_sec", "Listen for unprompted frames (seconds)", FieldType.NUMBER, hint = "blank = off. Sends nothing and records everything the watch says on its own — the session already queues those frames and nothing has ever read them. A device wanting satellite assistance data asks its companion for it, and the request names the service that serves it. Entirely passive"),
                ActionField("weather_sweep", "Also sweep the weather commands", FieldType.CHECKBOX, hint = "default off. Knocks on 0x0F/0x02..0x09 with EMPTY payloads — the Band 11 Pro's census said it answered nine commands there and we use two. An empty payload is normally refused outright, which is the safest shape to probe with, but these are still unknown commands on the watch. Only turn it on deliberately"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.charts",
            name = "Show Huawei Charts",
            description = "Open 健康（Huawei） in its own fullscreen window — the Huawei steps, heart rate, blood oxygen and resting heart rate (the HUAWEI Band 11 Pro until 2026-10-17, the HUAWEI WATCH D3 since), plus the coverage card that measures how much it actually recorded. Separate from the Hume band's 健康 window; the two data sets are never pooled",
            category = "Health",
            fields = listOf(
                ActionField("metric", "Only this metric", FieldType.TEXT, hint = "blank = the dashboard. One of: steps, hr, spo2, resting_hr"),
                ActionField("lang", "Display language", FieldType.TEXT, hint = "en-US or ja-JP (while the app is in Czech the windows show Czech). Blank keeps whatever was set last"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.board",
            name = "Huawei watch board",
            description = "Open 健康 -- [727], the one page the whole watch is driven from: sixteen cards — sync, the report, walks, satellites, weather, watch faces, the settings and the diagnostics — each a picture over a button, in the order the watch is actually used. Tapping a card runs its task and closes the board, so it never covers the window it just opened; sync alone opens a dialog here, with the full backfill and the sync state beside it",
            category = "Health",
            fields = listOf(
                ActionField("lang", "Display language", FieldType.TEXT, hint = "en-US or ja-JP (while the app is in Czech the windows show Czech). Shares the setting with 健康（Huawei）. Blank keeps whatever was set last"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.pair",
            name = "Pair Huawei watch",
            description = "Claim the Huawei watch for this phone — the Bluetooth pairing, the HiChain bind and the full configuration set in one run, because the Band 11 Pro gave a new companion only seconds before abandoning its flow. No Huawei account and no Huawei software. Two confirmations are needed: one on the watch (on the Band 11 Pro a plain yes/no, never a six-digit code), then Android's own dialog on the phone",
            category = "Health",
            fields = listOf(
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the watch's known address. It is a PUBLIC address (on the Band 11 Pro it survived a factory reset), so there is nothing to scan for"),
                ActionField("account", "Huawei account ID", FieldType.TEXT, hint = "%Huawei_AccountId from 健康の設定. Private: stored only in the app's own settings, never exported. Blank keeps the stored one; with none stored the account steps are skipped"),
                ActionField("device_name", "Device name", FieldType.TEXT, hint = "e.g. HUAWEI Band 11 Pro-90F — the device expects to be told its own name during provisioning. Blank keeps whatever is stored"),
                ActionField("make_active", "Make it the active device", FieldType.TEXT, hint = "true = once paired, every Huawei task without its own address talks to this device. Default false, so pairing a second device (the Watch D3) leaves the Band syncing as before; each device keeps its own bind either way"),
                ActionField("timeout_sec", "Time limit (seconds)", FieldType.NUMBER, hint = "default 180, and it covers the two human confirmations — generous by design. Two more minutes are allowed on top for the pairing itself"),
                ActionField("serve_sec", "Stay connected after, at most (seconds)", FieldType.NUMBER, hint = "default 45, and it is a CAP rather than a wait: the watch is answered until it goes quiet, which on the Band 11 Pro was usually 20-30 s. The Band kept asking questions after the configuration set — the first arrived about four seconds later — and a companion that hung up during that exchange was treated as no companion at all, so the Band dropped back to its out-of-box screen even though every command succeeded"),
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default HUAWEI_ — writes <prefix>Phase (live: pairing, connecting, handshake, device, configuring, serving), Ok, Summary, Bound, Address"),
                ActionField("store", "Store the result in", FieldType.TEXT, hint = "a variable name to receive the one-line result, success or failure"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "huawei.sync",
            name = "Sync Huawei watch",
            description = "Pull the Huawei watch's stored history into its own tables, over Bluetooth Classic. Kept entirely separate from the Hume band's stored data — the two are never pooled. The watch must be paired first; the first sync also binds it, which needs no Huawei account",
            category = "Health",
            fields = listOf(
                ActionField("from", "Read from", FieldType.TEXT, hint = "blank or auto = continue from the last successful sync with the configured overlap. all = walk back as far as the cap allows, which is also how the watch's buffer depth gets measured. Or an epoch-seconds instant"),
                ActionField("address", "Watch address", FieldType.TEXT, hint = "blank = the address from 健康の設定. A PUBLIC address, so unlike the Hume band there is nothing to scan for"),
                ActionField("account", "Huawei account ID", FieldType.TEXT, hint = "%Huawei_AccountId from 健康の設定. Private: stored only in the app's own settings, never exported. Blank keeps the stored one; with none stored the account steps are skipped"),
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default HUAWEI_ — writes <prefix>Phase, Pct, Records, Inserted, Ok, Summary, SyncId, LastSuccess, AgeHours, BatteryPct, BatteryAgeHours, Firmware, ObservedDepthHours, MissingCount, SyncCount"),
                ActionField("timeout_sec", "Time limit (seconds)", FieldType.NUMBER, hint = "blank = the value from 健康の設定 (180), coerced to 10..1800. Wider than the Hume band's range because this device is fetched record by record, so a busy day is simply more round trips"),
                ActionField("max_records", "Record cap per window", FieldType.NUMBER, hint = "default 4096 — a runaway guard, not a target"),
                ActionField("lookback_hours", "Always look back (hours)", FieldType.NUMBER, hint = "default 26 — the floor every sync covers regardless of when the last one finished. Without it a record the watch closes late falls outside every later window and the gap never heals"),
                ActionField("store", "Store the summary in", FieldType.TEXT, hint = "a variable name to receive the one-line result, success or failure"),
            ),
        ),
    )

    // --- Upstream's new actions of the cb3b4c60 sync (2026-11-22), in the fork's inline-text form ---
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "calendar.event.add",
            name = "Add Calendar Event",
            description = "Add an event to a calendar and put the new event id in %event_id",
            category = "App",
            fields = listOf(
                ActionField("calendar", "Calendar", required = true, hint = "Its name as your calendar app shows it, or its id"),
                ActionField("title", "Title", required = true, sensitive = true),
                ActionField("start", "Start", required = true, hint = "now, epoch milliseconds, 2026-11-22 or 2026-11-22 09:30"),
                ActionField("end", "End", hint = "Written like Start. For an all-day event, the last day. Blank uses Duration"),
                ActionField("duration", "Duration (minutes)", FieldType.NUMBER, hint = "60 by default. All-day events take an End day instead"),
                ActionField("all_day", "All day", FieldType.CHECKBOX),
                ActionField("description", "Description", FieldType.MULTILINE, sensitive = true),
                ActionField("location", "Location", sensitive = true),
                ActionField("var", "Variable prefix", hint = "event by default, so the new event id lands in %event_id"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "calendar.event.query",
            name = "Find Calendar Events",
            description = "Read the events in a time window into %event_count, %event_titles, %event_starts and more",
            category = "Variable",
            fields = listOf(
                ActionField("from", "From", hint = "now by default. Also epoch milliseconds, 2026-11-22 or 2026-11-22 09:30"),
                ActionField("to", "To", hint = "A day after From by default, and at most a year after it"),
                ActionField("calendar", "Calendar", hint = "A name or id to look in. Blank looks in every calendar"),
                ActionField("max", "Most events", FieldType.NUMBER, hint = "10 by default, 50 at most"),
                ActionField("var", "Variable prefix", hint = "event by default. Titles and locations are kept hidden in the run log"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "settings.read",
            name = "Read Setting",
            description = "Read one Android setting by name into a variable. Reading needs no access, but Android hides some names from apps.",
            category = "Settings",
            fields = listOf(
                ActionField(
                    "table",
                    "Table",
                    FieldType.DROPDOWN,
                    required = true,
                    hint = "Where the setting lives. Most are Secure or Global.",
                    options = listOf("global", "secure", "system"),
                ),
                ActionField(
                    "key",
                    "Setting name",
                    FieldType.TEXT,
                    required = true,
                    hint = "location_mode, screen_off_timeout, etc.",
                    sensitive = false,
                ),
                ActionField(
                    "var",
                    "Store in",
                    FieldType.TEXT,
                    required = true,
                    hint = "A setting that isn't there is stored as empty, as in Tasker.",
                ),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "location.get",
            name = "Get Location",
            description = "Put the device's current position into variables. Uses Android's own LocationManager (no Play Services); accepts a recent cached fix rather than waking GPS for a phone that has not moved",
            category = "System",
            fields = listOf(
                ActionField("prefix", "Variable prefix", FieldType.TEXT, hint = "default LOC_ — writes <prefix>Lat, Lon, Acc, AgeMs, Provider, Ok"),
                ActionField("max_age_ms", "Accept a fix this old (ms)", FieldType.NUMBER, hint = "default 120000 — a cached fix this fresh is used as-is, costing no GPS time"),
                ActionField("timeout_ms", "Wait for a fresh fix (ms)", FieldType.NUMBER, hint = "default 20000 — on timeout it falls back to the newest stale fix rather than failing"),
                ActionField("accuracy", "Accuracy wanted (m)", FieldType.NUMBER, hint = "blank = any fix. A cached fix worse than this is not used, and the wait goes on until one this good arrives; on timeout the best one seen is still written — check <prefix>Acc"),
                ActionField("hide", "Hide the coordinates", FieldType.CHECKBOX, hint = "Lat and Lon are stored as sensitive: never shown in the run log, left out of exports, and anything built from them is hidden too. Leave off when a task puts the position into a file name or a link"),
            ),
        ),
    )

    // --- 接続: measuring each SIM's real throughput ------------------------------------------------
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ssh.tunnel.open",
            name = "Open SSH Tunnel",
            description = "Log in to a computer over ssh and have it listen on ports that lead back to this phone. The app holds the tunnel itself and redials when it drops; it opens it again after a restart, until Close SSH Tunnel runs",
            category = "Network",
            fields = listOf(
                ActionField("host", "Computer", required = true, hint = "its address, e.g. 10.9.0.2"),
                ActionField("port", "Port", FieldType.NUMBER, hint = "default 22"),
                ActionField("user", "Account", required = true, hint = "the account on the computer that may only forward ports"),
                ActionField("host_key", "The computer's host key", FieldType.MULTILINE, required = true, hint = "pinned: the line “ssh-ed25519 AAAA…” of the computer's own key — no other key is accepted"),
                ActionField(
                    "forwards", "Forwards", FieldType.MULTILINE, required = true,
                    hint = "one per line: name, the computer's address:port, this phone's address:port",
                    info = listOf(
                        "Example: “ssh 127.0.0.1:2222 127.0.0.1:8022” — the computer listens on its own port 2222, and what connects there reaches port 8022 of this phone.",
                        "The name is what the status and the session notes call the forward.",
                        "If the computer refuses one forward, the tunnel is not kept: it is dialled again.",
                    ),
                ),
                ActionField(
                    "minutes", "Close after (minutes)", FieldType.NUMBER,
                    hint = "blank or 0 = no end: the tunnel stays until Close SSH Tunnel runs",
                    info = listOf(
                        "With a number the app closes the tunnel itself when that time is over, and does not open it again.",
                        "Inside that time the tunnel still returns after a restart of the app.",
                        "Running the action again moves the end and leaves a tunnel that is up alone.",
                    ),
                ),
                ActionField("this_boot", "Not after a reboot", FieldType.CHECKBOX, hint = "after a restart of the phone the tunnel is not opened again"),
                ActionField("var", "Store the answer in", hint = "variable (default: tunnel)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ssh.tunnel.close",
            name = "Close SSH Tunnel",
            description = "Close the tunnel. It stays closed, also after a restart of the phone, until Open SSH Tunnel runs again",
            category = "Network",
            fields = listOf(
                ActionField("var", "Store the answer in", hint = "variable (default: tunnel)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ssh.tunnel.kick",
            name = "Redial SSH Tunnel",
            description = "Dial again at once instead of waiting — for a change of network. A tunnel that is up is left alone, and a closed one stays closed",
            category = "Network",
            fields = listOf(
                ActionField("var", "Store the answer in", hint = "variable (default: tunnel)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ssh.tunnel.status",
            name = "SSH Tunnel Status",
            description = "The state of the tunnel as lines: wanted (yes / no), tunnel (up / dialling / down), since, until (when a tunnel opened for a while closes itself), to, and for every forward whether its port on this phone answers (local name: up / down)",
            category = "Network",
            fields = listOf(
                ActionField("probe", "Try the phone's ports", FieldType.CHECKBOX, hint = "default on — connects to each forward's port on this phone to see whether anything answers there"),
                ActionField("trace_lines", "Lines of the trace", FieldType.NUMBER, hint = "default 0 — that many last lines of what the tunnel did follow after a line “---”"),
                ActionField("format", "Format", hint = "blank = plain lines, for a task to match on. box = formatted text in titled boxes for a dialog, in the phone's language"),
                ActionField("var", "Store the answer in", hint = "variable (default: tunnel)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ssh.tunnel.key",
            name = "SSH Tunnel Key",
            description = "This phone's public key for the tunnel, as a line for the computer's authorized keys. The key is made on first use, and its private half never leaves the app",
            category = "Network",
            fields = listOf(
                ActionField("comment", "Comment", hint = "the name at the end of the line (default: jiyusagyoban-tunnel)"),
                ActionField("var", "Store the key in", hint = "variable (default: tunnel_key)"),
                ActionField("fingerprint_var", "Store the fingerprint in", hint = "variable — “SHA256:…”, as ssh-keygen prints it"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ssh.tunnel.sessions",
            name = "SSH Tunnel Sessions",
            description = "What came through the tunnel, from the notes the app keeps: one line per connection",
            category = "Network",
            fields = listOf(
                ActionField(
                    "mode", "Mode", FieldType.DROPDOWN, options = listOf("list", "watch"), hint = "default: list",
                    info = listOf(
                        "list: one line per connection, newest first — when it began, the forward's name, how long it lasted. “…” = still open, “?” = the tunnel went down and the end is not known.",
                        "watch: a line “LAST=” with the time of the last note, a line “N=” with the number of connections opened after “Since” and inside the hours, then those connections.",
                    ),
                ),
                ActionField("since", "Since", FieldType.NUMBER, hint = "watch: epoch seconds — only connections opened after it count"),
                ActionField("from", "Hours from", hint = "watch: HH:mm"),
                ActionField("to", "Hours to", hint = "watch: HH:mm — may be past midnight"),
                ActionField("limit", "At most", FieldType.NUMBER, hint = "lines (default: list 40, watch 12)"),
                ActionField("since_open", "Only since the tunnel was opened", FieldType.CHECKBOX, hint = "list: only what came through since the tunnel was last opened — also right after it was closed. The tunnel's own up and down lines are left out"),
                ActionField("format", "Format", hint = "list: blank = plain lines. box = one titled box for a dialog, in the phone's language"),
                ActionField("var", "Store the answer in", hint = "variable (default: tunnel_sessions)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "net.speedtest",
            name = "Speed Test",
            description = "Measure download/upload throughput over a chosen transport. Pins its own network, so a mobile test runs with WiFi still connected — WiFi never has to be switched off",
            category = "Network",
            fields = listOf(
                ActionField("transport", "Transport", FieldType.DROPDOWN, required = true, options = listOf("cellular", "wifi", "auto"), hint = "cellular = the SIM carrying data; auto = current default route"),
                ActionField("direction", "Direction", FieldType.DROPDOWN, options = listOf("both", "down", "up"), hint = "default: both"),
                ActionField("seconds", "Seconds per leg", FieldType.NUMBER, hint = "default 10 — the CLOCK is the limiter, as in Ookla; the size cap is only a runaway guard"),
                ActionField("max_mb", "Max MB per leg", FieldType.NUMBER, hint = "default 4000 — a runaway guard, not a target. Set it low only if you want to cap data; a cap that binds first ends the leg mid-ramp and under-reports"),
                ActionField("streams", "Parallel streams", FieldType.NUMBER, hint = "default 8 — one TCP stream is capped by window/RTT and under-reports a fast link; several fill the pipe the way real use does"),
                ActionField("prefix", "Variable prefix", hint = "default SPD_ — live progress lands in %SPD_Cur, %SPD_Avg, %SPD_Peak, %SPD_Pct, %SPD_Phase; results in %SPD_DownAvg, %SPD_UpAvg, %SPD_DownPeak, %SPD_UpPeak, %SPD_DownMs"),
                ActionField("ramp_ms", "Ignore first (ms)", FieldType.NUMBER, hint = "default 2000 — TCP slow-start is excluded from the reported average; the un-excluded figure is kept in %SPD_DownRaw"),
                ActionField("down_url", "Download URL", hint = "default: speed.cloudflare.com (anycast — routing already picks the nearest PoP), with reachability fallbacks"),
                ActionField("up_url", "Upload URL", hint = "default: speed.cloudflare.com"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "net.speedtest.cancel",
            name = "Cancel Speed Test",
            description = "Abort a running speed test immediately. The calling task still restores WiFi and the data SIM — this only stops the transfer",
            category = "Network",
            fields = listOf()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "sim.data.set",
            name = "Set Data SIM",
            description = "Point mobile data at a SIM slot (0 = SIM1, 1 = SIM2). Needs Shizuku — the switch goes through a privileged telephony call",
            category = "System",
            fields = listOf(
                ActionField("slot", "SIM slot", FieldType.DROPDOWN, required = true, options = listOf("0", "1"), hint = "0 = SIM1, 1 = SIM2 — addressed by slot because subscription ids change on every re-insertion"),
                ActionField("settle_ms", "Settle (ms)", FieldType.NUMBER, hint = "default 3000 — wait for the modem to attach before measuring, or the first samples time the handover"),
                ActionField("store_previous", "Store previous slot in", hint = "variable (default: SIM_Previous) — use it to restore the original SIM afterwards"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "sim.list",
            name = "Read SIMs",
            description = "Publish the active SIM slots — carrier name, subscription id, and which slot currently carries data",
            category = "System",
            fields = listOf(
                ActionField("prefix", "Variable prefix", hint = "default SIM_ — writes %SIM_Count, %SIM_0Name, %SIM_0Sub, %SIM_1Name, %SIM_1Sub, %SIM_DataSlot"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "sim.status",
            name = "SIM Status",
            description = "Read one SIM slot's state: SIM present, operator, service state, signal and roaming",
            category = "System",
            fields = listOf(
                ActionField("slot", "SIM slot", FieldType.NUMBER, required = true, hint = "0 = SIM1, 1 = SIM2"),
                ActionField("prefix", "Variable prefix", hint = "default sim — writes %sim_present, %sim_state, %sim_operator, %sim_service (in_service / out_of_service / emergency_only / power_off), %sim_dbm, %sim_level (0–4), %sim_roaming, %sim_sub, %sim_number (empty when the card does not carry it), %sim_name (the SIM's name), %sim_enabled (false = switched off in the SIM settings)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ussd.run",
            name = "Run USSD",
            description = "Send a USSD code from a SIM slot and store the network's answer — call forwarding (*#21#), credit, any operator code",
            category = "System",
            fields = listOf(
                ActionField("slot", "SIM slot", FieldType.NUMBER, required = true, hint = "0 = SIM1, 1 = SIM2"),
                ActionField("code", "USSD code", required = true, hint = "*#21#"),
                ActionField("result_var", "Result variable", hint = "default ussd — the network's answer text"),
                ActionField("timeout", "Timeout (s)", FieldType.NUMBER, hint = "default 30, max 55"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "package.install",
            name = "Install Package",
            description = "Install or update an APK from a file — silently where Android allows it (an update of this app, or of an app this app installed before). An update of this app restarts it and then runs the report task",
            category = "App",
            fields = listOf(
                ActionField("path", "APK file", required = true, pathPicker = true),
                ActionField("name", "File name for the kept copy", hint = "default: the file's own name"),
                ActionField("keep_dir", "Keep a copy in", hint = "default /sdcard/tmp; - keeps none. An existing file is never overwritten"),
                ActionField("reinstall", "Reinstall the same build", FieldType.CHECKBOX, hint = "off: a build that is already installed is refused"),
                ActionField("route", "Route", FieldType.DROPDOWN, options = listOf("auto", "session"), hint = "auto: on a rooted phone another app is installed through root, with no confirmation; session: never use root. Writes %pi_route"),
                ActionField("launch", "Start the app afterwards", FieldType.CHECKBOX, hint = "an update stops the app it replaces; writes %pi_started (true/false) and %pi_start_message. Not for this app, which restarts by itself"),
                ActionField("report_task", "Task to run after a self-update", hint = "runs once this app has restarted; gets every param:<name> argument and the result variables as locals"),
                ActionField("prefix", "Variable prefix", hint = "default pi — writes %pi_ok (true/false), %pi_message, %pi_package, %pi_label, %pi_version, %pi_old_version, %pi_self, %pi_kept"),
                ActionField("timeout", "Timeout (s)", FieldType.NUMBER, hint = "default 180, max 280"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "workspace.import",
            name = "Import Bundle",
            description = "Import an RuleDeck bundle file: projects merged by name, same-name items overwritten in place. Overwritten profiles keep their on/off state; new profiles arrive off",
            category = "Tasks",
            fields = listOf(
                ActionField("path", "Bundle file (JSON)", required = true, pathPicker = true),
                ActionField("enable", "Switch the bundle's profiles on", FieldType.CHECKBOX, hint = "every profile the bundle carries, each under the checks its own switch runs; off: a new profile stays off"),
                ActionField("prefix", "Variable prefix", hint = "default wi — writes %wi_ok, %wi_message, %wi_tasks, %wi_profiles, %wi_scenes, %wi_variables, %wi_projects, %wi_warnings, %wi_new_profiles, %wi_profile_report (● on, ○ off, ✗ refused), %wi_refused"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "power.keep_awake",
            name = "Keep Awake",
            description = "Keep the CPU awake until this run ends, so that waits and time limits run in real time while the phone sleeps",
            category = "System",
            fields = listOf(
                ActionField("seconds", "Seconds at most", FieldType.NUMBER, hint = "default 300, at most 3600 — asking again replaces the limit; 0 lets the phone sleep again at once"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "task.alarm.set",
            name = "Set Task Alarm",
            description = "Run a task at one moment, by an exact alarm that wakes a sleeping phone at the second and survives a restart of the app and a reboot",
            category = "System",
            fields = listOf(
                ActionField("task", "Task to run", required = true),
                ActionField("project", "Its project", hint = "only when the task's name alone is not unique"),
                ActionField("key", "Alarm name", hint = "default: the task's name — setting a name again replaces its alarm"),
                ActionField("at", "Moment (epoch milliseconds)", hint = "what Add to Date/Time writes; a moment already past runs the task within the minute"),
                ActionField("seconds", "Or: seconds from now", FieldType.NUMBER, hint = "used when the moment is empty"),
                ActionField("var", "Variable for the moment", hint = "optional — receives the moment in epoch milliseconds"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "task.alarm.cancel",
            name = "Cancel Task Alarm",
            description = "Forget the task alarm set under a name. Nothing waiting under it is not an error",
            category = "System",
            fields = listOf(
                ActionField("key", "Alarm name", required = true),
                ActionField("store", "Variable for the outcome", hint = "optional — true when an alarm was waiting, false otherwise"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "package.info",
            name = "App Version",
            description = "Which build of an app is installed: version, when it was last updated, and which app installed it",
            category = "App",
            fields = listOf(
                ActionField("query", "App", required = true, hint = "package name, or the app's name"),
                ActionField("prefix", "Variable prefix", hint = "default pk — writes %pk_ok, %pk_message, %pk_package, %pk_label, %pk_version, %pk_code, %pk_updated, %pk_installer"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "workspace.list",
            name = "List Workspace",
            description = "This workspace's projects, profiles or tasks as text, split into pages short enough to send as messages",
            category = "Tasks",
            fields = listOf(
                ActionField("kind", "What to list", FieldType.DROPDOWN, required = true, options = listOf("projects", "profiles", "tasks")),
                ActionField("query", "Narrow to", hint = "project · word · project word · word @ project · @ project"),
                ActionField("header", "First line", hint = "put at the top of the first page"),
                ActionField("max_chars", "Page size (characters)", FieldType.NUMBER, hint = "default 1500"),
                ActionField("prefix", "Variable prefix", hint = "default wl — writes %wl_ok, %wl_message, %wl_count, %wl_pages and the array %wl_page"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "workspace.find",
            name = "Find in Workspace",
            description = "The one task or profile a typed name means. A name that occurs twice is refused with the projects it occurs in",
            category = "Tasks",
            fields = listOf(
                ActionField("kind", "What to find", FieldType.DROPDOWN, required = true, options = listOf("task", "profile")),
                ActionField("query", "Name", required = true, hint = "name, or name @ project"),
                ActionField("prefix", "Variable prefix", hint = "default wf — writes %wf_ok, %wf_message, %wf_id, %wf_name, %wf_project, %wf_enabled"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "workspace.profile",
            name = "Switch Profile",
            description = "Profile Status for a typed name: the profile may be given as name @ project, and the outcome comes back in variables",
            category = "Tasks",
            fields = listOf(
                ActionField("query", "Profile", required = true, hint = "name, or name @ project"),
                ActionField("state", "State", FieldType.DROPDOWN, required = true, options = listOf("on", "off", "toggle", "show")),
                ActionField("prefix", "Variable prefix", hint = "default wp — writes %wp_ok, %wp_message, %wp_name, %wp_project, %wp_was, %wp_now"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "provider.call",
            name = "Call Provider",
            description = "Call another app's content provider method (e.g. 白い熊 GNU Jami's or 白い熊 メッセージ's bridge methods) and spread its answer into variables",
            category = "App",
            fields = listOf(
                ActionField("authority", "Provider authority", required = true, hint = "shiroikuma.jami.automation"),
                ActionField("method", "Method", required = true, hint = "bridge_send_text"),
                ActionField("arg", "Argument", hint = "optional String argument"),
                ActionField("extra1_key", "Extra 1 key", hint = "account"),
                ActionField("extra1_value", "Extra 1 value", hint = "the account id"),
                ActionField("extra1_type", "Extra 1 type", FieldType.DROPDOWN, hint = "blank = String; array = a String[] of |-separated items", options = listOf("", "int", "long", "float", "bool", "array")),
                ActionField("extra2_key", "Extra 2 key", hint = "conversation"),
                ActionField("extra2_value", "Extra 2 value", hint = "the conversation id"),
                ActionField("extra2_type", "Extra 2 type", FieldType.DROPDOWN, hint = "blank = String; array = a String[] of |-separated items", options = listOf("", "int", "long", "float", "bool", "array")),
                ActionField("extra3_key", "Extra 3 key", hint = "text"),
                ActionField("extra3_value", "Extra 3 value", hint = "the message"),
                ActionField("extra3_type", "Extra 3 type", FieldType.DROPDOWN, hint = "blank = String; array = a String[] of |-separated items", options = listOf("", "int", "long", "float", "bool", "array")),
                ActionField("extra4_key", "Extra 4 key"),
                ActionField("extra4_value", "Extra 4 value"),
                ActionField("extra4_type", "Extra 4 type", FieldType.DROPDOWN, hint = "blank = String; array = a String[] of |-separated items", options = listOf("", "int", "long", "float", "bool", "array")),
                ActionField("extra5_key", "Extra 5 key"),
                ActionField("extra5_value", "Extra 5 value"),
                ActionField("extra5_type", "Extra 5 type", FieldType.DROPDOWN, hint = "blank = String; array = a String[] of |-separated items", options = listOf("", "int", "long", "float", "bool", "array")),
                ActionField("extra6_key", "Extra 6 key"),
                ActionField("extra6_value", "Extra 6 value"),
                ActionField("extra6_type", "Extra 6 type", FieldType.DROPDOWN, hint = "blank = String; array = a String[] of |-separated items", options = listOf("", "int", "long", "float", "bool", "array")),
                ActionField("extra7_key", "Extra 7 key"),
                ActionField("extra7_value", "Extra 7 value"),
                ActionField("extra7_type", "Extra 7 type", FieldType.DROPDOWN, hint = "blank = String; array = a String[] of |-separated items", options = listOf("", "int", "long", "float", "bool", "array")),
                ActionField("extra8_key", "Extra 8 key"),
                ActionField("extra8_value", "Extra 8 value"),
                ActionField("extra8_type", "Extra 8 type", FieldType.DROPDOWN, hint = "blank = String; array = a String[] of |-separated items", options = listOf("", "int", "long", "float", "bool", "array")),
                ActionField("grant_uri", "Lend files / URIs", hint = "content:// URIs or local file paths, |-separated; read access is granted to the provider's app for this call"),
                ActionField("grant_key", "Extra carrying the lent URI(s)", hint = "default uri (Messēji: part_uris)"),
                ActionField("grant_array", "Send them as a String[]", FieldType.CHECKBOX, hint = "on for Messēji's part_uris even with one picture; several URIs always go as a String[]"),
                ActionField("prefix", "Variable prefix", hint = "default pc — values land as %pc_<key>; lists of records as arrays %pc_<key>_<field> plus %pc_<key>_count; files as their copied path"),
                ActionField("file_dir", "Directory for returned files", hint = "default the app's user_files/provider"),
                ActionField("timeout", "Timeout (s)", FieldType.NUMBER, hint = "default 30, max 55"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "file.from_uri",
            name = "Copy From URI",
            description = "Copy a content URI another app lent us (a received picture) into a local file",
            category = "File",
            fields = listOf(
                ActionField("uri", "URI", required = true, hint = "content://…"),
                ActionField("dir", "Target directory", hint = "default the app's user_files/bridge"),
                ActionField("name", "File name", hint = "default the provider's own name"),
                ActionField("prefix", "Variable prefix", hint = "default uri — writes %uri_path, %uri_name, %uri_mime, %uri_size"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "location.mode",
            name = "Location Mode",
            description = "Turn location services on/off (via Shizuku)",
            category = "Settings",
            fields = listOf(
                ActionField("state", "State", FieldType.DROPDOWN, hint = "on / off / toggle (or a %variable)", options = listOf("on", "off", "toggle")),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ime.set",
            name = "Set Keyboard",
            description = "Switch the active input method / keyboard (via Shizuku)",
            category = "System",
            fields = listOf(
                ActionField("ime", "IME id", required = true, hint = "e.g. com.pkg/.InputMethodService"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "widget.set",
            name = "Set Widget",
            description = "Replace a styled home-screen widget's layout and re-render it",
            category = "System",
            fields = listOf(
                ActionField("widget", "Widget name", required = true, hint = "the name set when the widget was placed"),
                ActionField("template", "Template (optional)", hint = "a saved Widget Templates name; overrides the layout below"),
                ActionField("layout", "Layout", FieldType.WIDGET_LAYOUT, hint = "inline layout (used when no template is set); %vars are expanded"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "widget.refresh",
            name = "Refresh Widgets",
            description = "Re-render every placed styled widget. Template-bound widgets pull their template and re-expand %vars (the pull model) — run this once per minute instead of a Set Widget per location.",
            category = "System",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "scene.show",
            name = "Show Scene",
            description = "Display a scene (from the Scenes tab). With the Display-over-other-apps permission it shows over other apps; its elements run tasks on tap and %vars in text are expanded.",
            category = "System",
            fields = listOf(
                ActionField("scene", "Scene name", required = true, hint = "the scene's name — resolves within this task's project first, so a name reused in another project still finds the right one (a numeric id also works)"),
                ActionField("keepScreenOn", "Keep screen on", FieldType.CHECKBOX, hint = "the overlay blocks the screen timeout while it is shown"),
                ActionField("position", "Position", FieldType.DROPDOWN, hint = "center (default), top, bottom, left or right — left/right are the edge HUDs the two placement fields below position", options = listOf("center", "top", "bottom", "left", "right")),
                ActionField("modal", "Modal", FieldType.CHECKBOX, hint = "block the app underneath (on) vs tap-through HUD (off)"),
                ActionField("dismissOnOutside", "Tap outside closes", FieldType.CHECKBOX, hint = "default on; off = close only via Back, a button, or timeout"),
                ActionField("timeout", "Auto-dismiss (s)", FieldType.NUMBER, hint = "seconds before it closes itself; blank = stay"),
                // The placement knobs below were reachable only by hand-editing a bundle's JSON. They stay
                // TEXT rather than NUMBER so a %variable can drive them (the NUMBER field strips anything
                // that isn't a digit) — which is how the 音楽 buttons and the edge strips are tuned.
                ActionField("inset", "Edge inset (dp)", hint = "left/right only: dp pulled in from that edge, so the panel sits further towards the centre (blank/0 = flush at the edge, which is also inside the OEM's edge-gesture strip). A %variable works"),
                ActionField("vAlign", "Vertical centre", hint = "left/right only: 0–1 places the scene's CENTRE at that fraction of the screen height (0.75 = three quarters down) and follows every fold state; or top / center / bottom for a third. A %variable works"),
                ActionField("heightFraction", "Height fraction", hint = "left/right edge strip: 0–1 of the screen height, re-sized on fold/rotation, extended to the true screen edge. Blank = wrap the scene"),
                ActionField("widthFraction", "Width fraction", hint = "bottom edge strip: 0–1 of the screen width. Blank = wrap the scene"),
                ActionField("hAlign", "Horizontal third", FieldType.DROPDOWN, hint = "bottom bar only: which side it sits on (default centre)", options = listOf("left", "center", "right")),
                ActionField("fullWidth", "Full width", FieldType.CHECKBOX, hint = "span the whole screen width over the status bar, keeping the scene's height (the battery line / clock strip)"),
                ActionField("stretch", "Stretch to screen width", FieldType.CHECKBOX, hint = "tap-through only: widen the card to the screen in every fold state, keeping its height — elements stretch sideways with it, text keeps its size"),
                ActionField("fullscreen", "Fullscreen", FieldType.CHECKBOX, hint = "cover the whole screen and pass every touch through — a purely visual overlay (the music edge light)"),
                ActionField("x", "Left edge (px)", hint = "with Top edge: puts the card's top-left corner at that pixel of the screen, whatever Position says — for a scene beside something “Find on screen” located. A %variable works"),
                ActionField("y", "Top edge (px)", hint = "see Left edge"),
                ActionField("yMiddle", "Top edge is the middle", FieldType.CHECKBOX, hint = "the height given as Top edge is where the card's middle goes"),
                ActionField("edgeCenter", "Centre vertically (legacy)", FieldType.CHECKBOX, hint = "left/right only: sit at the vertical centre instead of the media-HUD drop. Superseded by Vertical centre"),
                ActionField("showWhenLocked", "Show over lockscreen", FieldType.CHECKBOX, hint = "render over the lockscreen without unlocking, waking the screen (shown as an Activity, so it covers the screen)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "progress.show",
            name = "Progress Panel — Show",
            description = "Raise the two-pane progress panel over everything: the run's steps on top, the current step's items below, real counters, finished work ticked and dimmed above the active line, and an optional 中止 button. Declare the steps once here; afterwards just say which is current.",
            category = "System",
            fields = listOf(
                ActionField("rows", "Steps", required = true, hint = "the outer list (e.g. the packages to back up), joined by the separator"),
                ActionField("labels", "Step labels", hint = "optional display names parallel to Steps; blank = the step itself (or the app's name when Packages is on)"),
                ActionField("separator", "Separator", hint = "how Steps / labels / items are split (default a comma)"),
                ActionField("packages", "Steps are packages", FieldType.CHECKBOX, hint = "resolve each app's name and draw its icon — frozen apps included"),
                ActionField("title", "Title", hint = "panel heading"),
                ActionField("unit", "Step counter noun", hint = "e.g. アプリ → 「アプリ 7/31」"),
                ActionField("item_unit", "Item counter noun", hint = "e.g. 項目 → 「項目 3/7」"),
                ActionField("lines", "Step lines", FieldType.NUMBER, hint = "rows visible in the top pane (default 10); the active row sits with 4 done above it"),
                ActionField("item_lines", "Item lines", FieldType.NUMBER, hint = "rows visible in the bottom pane (default 8)"),
                ActionField("cancel_var", "Cancel variable", hint = "set to 1 when 中止 is pressed — and any waiting Send Intent gives up at once. Blank = no button"),
                ActionField("cancel_label", "Cancel label", hint = "button text (default 中止)"),
                ActionField("scale", "Text scale", FieldType.NUMBER, hint = "1 = normal, 1.5 = half again — match the plan window it follows"),
                ActionField("fill", "Fill the screen", FieldType.CHECKBOX, hint = "take the whole height, dividing it between the two panes, instead of a fixed row count"),
                ActionField("single", "No item pane", FieldType.CHECKBOX, hint = "the steps have no items of their own — drop the lower pane and give the step list the whole window"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "progress.row",
            name = "Progress Panel — Step",
            description = "Mark one step of the progress panel. Activating a step scrolls the top pane to it and loads its items into the bottom pane; finishing it (done/fail/cancel/skip) captures those items into the row, which tapping the row later unfolds.",
            category = "System",
            fields = listOf(
                ActionField("index", "Step number", FieldType.NUMBER, required = true, hint = "1-based position in the list given to Show"),
                ActionField("state", "State", FieldType.DROPDOWN, hint = "active / done / fail / skip / cancel / pending", options = listOf("active", "done", "fail", "skip", "cancel", "pending")),
                ActionField("detail", "Detail", hint = "right-hand annotation — a size when it worked, a reason when it didn't"),
                ActionField("items", "Items", hint = "this step's item list, loaded into the bottom pane when the step goes active"),
                ActionField("item_labels", "Item labels", hint = "optional display names parallel to Items"),
                ActionField("parents", "Item parents", hint = "optional parent id per item — one with a parent is drawn indented under its group"),
                ActionField("only", "Keep only", hint = "optional — keep just these item keys (the selected ones); blank = all of them"),
                ActionField("separator", "Separator", hint = "how Items / labels are split (default a comma)"),
                ActionField("label", "Rename step", hint = "optional — replace the row's display name"),
                ActionField("note", "Fold-out note", hint = "an extra line kept off the row itself and shown when the row is unfolded — e.g. where a backup was written"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "progress.item",
            name = "Progress Panel — Item",
            description = "Mark one item of the current step, and/or refresh the live counter line drawn under it (「書籍 1234/8942 · 512 MB / 4.2 GB」, straight from the app's own progress broadcast). Address the item by Item id whenever the app reports one — a number cannot be trusted as a position, because an app counts whatever it is working through at the time. Activating an item marks the ones above it done.",
            category = "System",
            fields = listOf(
                ActionField("key", "Item id", hint = "the category id the app says it is on — the reliable way to address a row"),
                ActionField("index", "Item number", FieldType.NUMBER, hint = "1-based position of the item being written NOW; only used when there is no Item id"),
                ActionField("index_total", "Item number is out of", FieldType.NUMBER, hint = "the app's own total — Item number is honoured only if this equals the number of items on the pane"),
                ActionField("state", "State", FieldType.DROPDOWN, hint = "active / done / fail / skip / cancel / pending", options = listOf("active", "done", "fail", "skip", "cancel", "pending")),
                ActionField("note", "Counter line", hint = "the live numbers under the active item — real counts, never a percentage"),
                ActionField("bytes", "Bytes done", FieldType.NUMBER, hint = "second counter: bytes written so far"),
                ActionField("bytes_total", "Bytes total", FieldType.NUMBER, hint = "second counter: bytes expected in total"),
                ActionField("detail", "Detail", hint = "right-hand annotation for this item"),
                ActionField("label", "Rename item", hint = "optional — replace the item's display name"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "progress.finish",
            name = "Progress Panel — Finish",
            description = "Turn the running panel into the run's report and leave it up: the item pane folds away, the button becomes OK, and the list stays browsable — every row opening to its items, its written path, and, when it failed, the full error plus buttons to grant the app storage access or re-run just that row.",
            category = "System",
            fields = listOf(
                ActionField("summary", "Summary", hint = "appended to the live ✓/✗ counts in the header, e.g. 合計 約 122 MB"),
                ActionField("retry_task", "Retry task", hint = "task name run by a row's re-run button; {key} is replaced by that row's key (e.g. 保存 ⇨ {key}). Blank = no repair buttons"),
                ActionField("row_var", "Row number variable", hint = "set to the row's 1-based number just before a retry, so the task updates that row (e.g. BR_N)"),
                ActionField("cleanup_dir", "Backup directory", hint = "a repair first deletes that app's UNREADABLE archives here (a killed export leaves a ZIP with no end-of-archive record); readable backups are never touched", pathPicker = true),
                ActionField("ok", "Button label", hint = "default OK"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "progress.hide",
            name = "Progress Panel — Hide",
            description = "Take the progress panel down (typically right before the summary dialog).",
            category = "System",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "scene.hide",
            name = "Hide Scene",
            description = "Dismiss a shown scene — or every one of them when no scene is named.",
            category = "System",
            fields = listOf(
                // The runtime has always read this; without a field the editor could not show it, and
                // saving an edited action dropped it — turning a targeted hide into "hide everything".
                ActionField("scene", "Scene name", hint = "the scene to dismiss, resolved within this task's project first. Blank = dismiss EVERY shown scene"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "standby.config",
            name = "Always-on Clock Settings",
            description = "Hand settings to the always-on clock layer: the kanji time, date and battery shown over the lock screen while the screen would otherwise be off. Every field is optional — one left empty keeps its value.",
            category = "System",
            fields = listOf(
                ActionField("enabled", "Switched on", hint = "1 = the clock comes up at every screen-off, 0 = never. Empty = unchanged"),
                ActionField("mode", "Mode", FieldType.DROPDOWN, options = listOf("always", "blink", "dark"), hint = "always = always lit; blink = dark and lit in turns; dark = lit only by a notification or a movement"),
                ActionField("dark_sec", "Seconds dark", hint = "blink mode, and dark mode while a notification is unread"),
                ActionField("lit_sec", "Seconds lit", hint = "blink mode, and dark mode while a notification is unread"),
                ActionField("move_lit_sec", "Lit after a movement (s)", hint = "how long a movement or a double tap keeps the clock lit"),
                ActionField("notif_lit_sec", "Lit after a notification (s)", hint = "how long a new notification keeps the clock lit before dark and lit take turns"),
                ActionField("knock", "Movement threshold (m/s²)", hint = "how strong a movement must be; 0.5 answers to the phone being picked up gently"),
                ActionField("rotate", "Follow the rotation", hint = "1 = the clock turns with the phone, 0 = always upright"),
                ActionField("shift", "Burn-in protection", FieldType.DROPDOWN, options = listOf("parts", "block", "groups", "off"), hint = "parts = every part takes a new place, order and size by itself, anywhere on the screen; block = the whole picture moves; groups = date, time and battery move separately and change their order; off = nothing moves"),
                ActionField("shift_min", "Minutes between moves"),
                ActionField("time_width", "Width of the time (%)", hint = "of the screen's width, 30–100"),
                ActionField("style", "Glyphs", FieldType.DROPDOWN, options = listOf("filled", "outline")),
                ActionField("show_date", "Show the date", hint = "1 or 0"),
                ActionField("show_battery", "Show the battery", hint = "1 or 0"),
                ActionField("lux", "Brightness borders (lx)", hint = "four rising values between the five brightness steps, e.g. 10,50,300,2000"),
                ActionField("backlight", "Backlight per step (%)", hint = "five values, darkest step first, e.g. 1,2,4,15,60"),
                ActionField("text", "Strength of the yellow per step (%)", hint = "five values, darkest step first, e.g. 45,70,100,100,100"),
                ActionField("frame", "Notification frame (dp)", hint = "width of the flashing frame; 0 = no frame"),
                ActionField("frame_sec", "Frame flashes (s)", hint = "after a new notification; then the box alone stays. 0 = as long as it is unread"),
                ActionField("notice_size", "Notification box (%)", hint = "its size under the clock, 20–100 % of the largest"),
                ActionField("touch_backlight", "Backlight after a double tap (%)", hint = "a double tap on the lit clock makes it this bright for a while; 0 = it stays as it is. A single tap never lights it up"),
                ActionField("touch_sec", "Bright after a double tap (s)"),
                ActionField("level_box", "Brightness box", hint = "1 = the small box under the clock, where 暗 and 明 change the backlight; 0 = no box"),
                ActionField("face_down", "Dark while face down", hint = "1 or 0"),
                ActionField("pocket", "Dark in a pocket", hint = "1 or 0"),
                ActionField("charger_lit", "Steadily lit on the charger", hint = "1 or 0"),
                ActionField("night", "Another mode at night", hint = "1 or 0"),
                ActionField("night_from", "Night from", hint = "HH:mm"),
                ActionField("night_to", "Night until", hint = "HH:mm"),
                ActionField("night_mode", "Mode at night", FieldType.DROPDOWN, options = listOf("always", "blink", "dark")),
                ActionField("reader", "Fingerprint reader", FieldType.DROPDOWN, options = listOf("armed", "on"), hint = "armed = off while the phone lies still, switched on for a while by a movement or a touch; on = always listening"),
                ActionField("arm_sec", "Reader stays armed (s)"),
                ActionField("arm_blink_ms", "Screen off while the reader is switched (ms)", hint = "the reader is switched by a short off-and-on of the screen; 0 = as short as it goes"),
                ActionField("arm_write", "The reader's switch is written", FieldType.DROPDOWN, options = listOf("before", "asleep"), hint = "before the off-and-on of the screen, or while the screen is off"),
                ActionField("record", "Wear record", hint = "1 = write down every minute what was drawn and where, 0 = nothing is written"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "standby.show",
            name = "Show Always-on Clock",
            description = "Show the always-on clock layer for a few seconds, whatever the screen does — to look at its settings. A touch closes it.",
            category = "System",
            fields = listOf(
                ActionField("seconds", "Seconds", hint = "how long it stays; empty = 8"),
                ActionField("map", "Wear map", hint = "1 = the wear map in place of the clock: the light every area has received so far"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "standby.hide",
            name = "Hide Always-on Clock",
            description = "Take the always-on clock layer down if it is up. While it is switched on it comes back at the next screen-off.",
            category = "System",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "datetime.kanji",
            name = "Kanji Clock Texts",
            description = "Store this minute's kanji clock texts in %DT_… and %ST_Batt… — hour, minute, era year, month, day, weekday and battery, as the project 時間と日付 reads them. One step in place of the tasks that worked them out.",
            category = "Variable",
            fields = emptyList(),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "tts.speak",
            name = "Say (Text-to-Speech)",
            description = "Speak text aloud using the device speaker",
            category = "Notification",
            fields = listOf(
                ActionField("text", "Text to speak", FieldType.MULTILINE, required = true),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.wait",
            name = "Wait",
            description = "Pause task execution for a specified duration",
            category = "Flow",
            fields = listOf(
                ActionField("millis", "Milliseconds", FieldType.NUMBER, required = true, hint = "Duration in ms"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "task.run",
            name = "Run Task",
            description = "Run another task as a sub-task with named parameters (it reads them as {{ param.name }}). Capture its named results and ok/error status into variables under a prefix. Globals are shared; locals are isolated; max 8 levels deep.",
            category = "Flow",
            fields = listOf(
                ActionField("task", "Task id or name", required = true, hint = "Toggle WiFi"),
                ActionField("results_prefix", "Store results into (prefix)", hint = "e.g. r_  →  %r_<name>, %r_ok, %r_error"),
                ActionField("returnVariable", "Return variable", hint = "optional: gets the value the task's Stop hands back (Tasker's Return Value Variable)"),
                ActionField("resetReturnVariable", "Clear the return variable first", FieldType.CHECKBOX, hint = "so a task that returns nothing leaves it unset"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "task.return",
            name = "Return Values",
            description = "Return named values to the task that called this one (via its Run Task results prefix). Values may reference this task's variables and {{ param.* }}.",
            category = "Flow",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.fail",
            name = "Fail",
            description = "Stop the task with an error message. Surfaced to a caller's Run Task as %<prefix>error / %<prefix>ok=false.",
            category = "Flow",
            fields = listOf(
                ActionField("message", "Error message", FieldType.MULTILINE, hint = "Why the task failed"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.if",
            name = "If",
            description = "Run the following actions only when the condition is true (close with End If)",
            category = "Flow",
            fields = listOf(
                ActionField("condition", "Condition", required = true, hint = "%battery < 20"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.else",
            name = "Else",
            description = "Alternate branch executed when the matching If was false",
            category = "Flow",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.endif",
            name = "End If",
            description = "Closes the matching If/Else block",
            category = "Flow",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.foreach",
            name = "For Each",
            description = "Iterate the following actions over an array variable (close with End For)",
            category = "Flow",
            fields = listOf(
                ActionField("list", "Array variable name", required = true, hint = "myList"),
                ActionField("var", "Item variable name", hint = "item"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.endfor",
            name = "End For",
            description = "Closes the matching For Each loop",
            category = "Flow",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.stop",
            name = "Stop",
            description = "Halt the rest of the task immediately",
            category = "Flow",
            fields = listOf(
                ActionField("value", "Return value", hint = "optional: handed back to the Run Task step that called this task, into its return variable"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "intent.launch",
            name = "Launch Intent",
            description = "Launch an activity or service via intent",
            category = "App",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app, or type a package / %var"),
                ActionField("action", "Intent action", hint = "MAIN, VIEW, etc."),
                ActionField("category", "Intent category", hint = "Optional"),
                ActionField("flags", "Intent flags", hint = "comma-separated: ACTIVITY_NEW_TASK, ACTIVITY_CLEAR_TASK, ACTIVITY_CLEAR_TOP, ACTIVITY_SINGLE_TOP. CLEAR_TASK forces a fresh start — that is what makes an app already running honour the action rather than just coming forward"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "intent.send",
            name = "Send Intent",
            description = "Fire an arbitrary Android intent (action, component, data URI, MIME, string extras) as an activity, service, or broadcast — e.g. the 白い熊 GNU Jami automation intents",
            category = "App",
            fields = listOf(
                ActionField("action", "Intent action", hint = "shiroikuma.jami.action.SEND_MESSAGE or android.intent.action.VIEW"),
                ActionField("package", "Target app", FieldType.APP_PACKAGE, hint = "pick an app, or type a package / %var (e.g. shiroikuma.jami)"),
                ActionField("class", "Component class (fully-qualified)", hint = "cx.ring.automation.AutomationActivity"),
                ActionField("data", "Data URI", hint = "jami-cmd://send/default/<hex>?text=hi&token=…"),
                ActionField("mime", "MIME type", hint = "text/plain (optional)"),
                ActionField("target", "Dispatch target", FieldType.DROPDOWN, hint = "activity / foreground-service / service / broadcast"),
                ActionField("extra1_key", "Extra 1 key", hint = "account"),
                ActionField("extra1_value", "Extra 1 value", hint = "default"),
                // Every slot can send a typed extra; the receiving app decides whether that matters —
                // Poweramp's API_COMMAND `rating` reads getIntExtra and ignores a String outright.
                ActionField("extra1_type", "Extra 1 type", FieldType.DROPDOWN, hint = "blank = a String extra; int / long / float / bool send that type instead (a value that won't parse falls back to the String)", options = listOf("", "int", "long", "float", "bool")),
                ActionField("extra2_key", "Extra 2 key", hint = "peer"),
                ActionField("extra2_value", "Extra 2 value", hint = "jami:<40-hex>"),
                ActionField("extra2_type", "Extra 2 type", FieldType.DROPDOWN, hint = "blank = String", options = listOf("", "int", "long", "float", "bool")),
                ActionField("extra3_key", "Extra 3 key", hint = "text"),
                ActionField("extra3_value", "Extra 3 value", hint = "Hello from a task"),
                ActionField("extra3_type", "Extra 3 type", FieldType.DROPDOWN, hint = "blank = String", options = listOf("", "int", "long", "float", "bool")),
                ActionField("extra4_key", "Extra 4 key", hint = "token"),
                ActionField("extra4_value", "Extra 4 value", hint = "automation token"),
                ActionField("extra4_type", "Extra 4 type", FieldType.DROPDOWN, hint = "blank = String", options = listOf("", "int", "long", "float", "bool")),
                ActionField("extra5_key", "Extra 5 key"),
                ActionField("extra5_value", "Extra 5 value"),
                ActionField("extra5_type", "Extra 5 type", FieldType.DROPDOWN, hint = "blank = String", options = listOf("", "int", "long", "float", "bool")),
                ActionField("extra6_key", "Extra 6 key"),
                ActionField("extra6_value", "Extra 6 value"),
                ActionField("extra6_type", "Extra 6 type", FieldType.DROPDOWN, hint = "blank = String", options = listOf("", "int", "long", "float", "bool")),
                ActionField("flags", "Intent flags", hint = "optional; decimal or 0x-hex, OR'd in"),
                ActionField("result_var", "Result variable (broadcast)", hint = "stores the receiver's reply. In 'receiver' mode any other string extras the target sends arrive beside it as %<result_var>_<key> — that is how a sister app returns actual values rather than just OK/ERROR"),
                ActionField("reply_via", "Reply channel", FieldType.DROPDOWN, options = listOf("", "receiver"),
                    hint = "blank = ordered-broadcast result; 'receiver' = a private ResultReceiver callback (EMUI-proof, the target reads the \"reply_to\" extra and calls back)"),
                ActionField("result_timeout", "Result timeout (s)", FieldType.NUMBER, hint = "default 5, max 60 (receiver: default 30, max 600)"),
                ActionField("watchdog", "Give up without progress (s)", FieldType.NUMBER, hint = "receiver mode: stop waiting when the target's progress reports have not CHANGED for this long — it was killed, or it is hung and merely heart-beating. Blank = wait out the whole timeout"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "plugin.locale.fire",
            name = "Locale Plugin Setting",
            description = "Dispatch an explicit Locale/Tasker-compatible setting plugin request",
            category = "Plugin",
            fields = listOf(
                ActionField("package", "Plugin package", required = true, hint = "com.example.plugin"),
                ActionField("bundleJson", "Bundle JSON", FieldType.MULTILINE, hint = "{\"key\":\"value\"}"),
                ActionField("blurb", "Blurb", hint = "Short user-visible summary"),
                ActionField("timeoutMs", "Timeout ms", FieldType.NUMBER, hint = "5000"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "plugin.locale.query",
            name = "Locale Plugin Condition",
            description = "Query an explicit Locale/Tasker-compatible condition plugin and store its state",
            category = "Plugin",
            fields = listOf(
                ActionField("package", "Plugin package", required = true, hint = "com.example.plugin"),
                ActionField("bundleJson", "Bundle JSON", FieldType.MULTILINE, hint = "{\"key\":\"value\"}"),
                ActionField("blurb", "Blurb", hint = "Short user-visible summary"),
                ActionField("timeoutMs", "Timeout ms", FieldType.NUMBER, hint = "5000"),
                ActionField("resultVariable", "Result variable", hint = "%plugin_state"),
                ActionField("requireSatisfied", "Fail unless satisfied", FieldType.CHECKBOX),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "script.termux.run",
            name = "Run Termux Script",
            description = "Ask Termux to run an approved script from ~/.termux/tasker and keep its output",
            category = "Script",
            fields = listOf(
                ActionField("executable", "Executable", required = true, hint = "~/.termux/tasker/my_script"),
                ActionField("arguments", "Arguments", FieldType.MULTILINE, hint = "Optional shell-style arguments"),
                ActionField("workingDirectory", "Working directory", hint = "Optional Termux working directory"),
                ActionField("stdin", "Standard input", FieldType.MULTILINE, hint = "Optional stdin payload", sensitive = true),
                ActionField("capturePrefix", "Output variable prefix", hint = "%script"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "macrodroid.unsupported",
            name = "Unsupported MacroDroid Action",
            description = "Placeholder for a MacroDroid action that could not be safely mapped during import",
            category = "Import",
            fields = listOf(
                ActionField("macroDroidType", "MacroDroid action type", required = true),
                ActionField("summary", "Import note", FieldType.MULTILINE),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "wifi.scan",
            name = "Scan WiFi",
            description = "List nearby access points into variables — the missing half of placing the device without Play Services",
            category = "Settings",
            fields = listOf(
                // Android rate-limits scans and getScanResults returns the last cached scan either
                // way, so the action also reports whether a fresh scan was accepted and how old the
                // newest result is. Read those before trusting the list as "now".
                ActionField("var", "Output variable prefix", hint = "%wifi — writes %wifi_count, %wifi1_ssid, %wifi1_bssid, %wifi1_level, %wifi_fresh, %wifi_age_ms"),
                ActionField("limit", "Maximum networks", FieldType.NUMBER, hint = "1–64; default 20"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "wifi.bands",
            name = "WiFi bands supported",
            description = "Ask Android which Wi-Fi bands and standards this firmware will use — 2.4, 5, 6 and 60 GHz, Wi-Fi 6 and Wi-Fi 7. False means that the firmware never uses it, whatever the chip can do",
            category = "Settings",
            fields = listOf(
                ActionField("var", "Output variable prefix", hint = "%wifi — writes %wifi_24, %wifi_5, %wifi_6, %wifi_60, %wifi_ax, %wifi_be: true, false, or unknown where this build cannot answer"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "aod.set",
            name = "Always-on display",
            description = "Turn the always-on display on or off — writes the secure setting through Shizuku and reads it back, so a build that accepts and ignores the write fails instead of reporting success",
            category = "Settings",
            fields = listOf(
                ActionField("state", "State", FieldType.DROPDOWN, required = true, hint = "on/off/toggle"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "wifi.toggle",
            name = "Toggle WiFi",
            description = "Turn WiFi on or off",
            category = "Settings",
            fields = listOf(
                ActionField("state", "State", FieldType.DROPDOWN, required = true, hint = "on/off/toggle"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "bluetooth.toggle",
            name = "Toggle Bluetooth",
            description = "Turn Bluetooth on or off",
            category = "Settings",
            fields = listOf(
                ActionField("state", "State", FieldType.DROPDOWN, required = true, hint = "on/off/toggle"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "bluetooth.audio",
            name = "Bluetooth Audio Device",
            description = "Check, connect, disconnect or toggle paired earphones / a headset — flashes the result",
            category = "Settings",
            fields = listOf(
                ActionField("address", "Device address", FieldType.TEXT, required = true, hint = "e.g. C1:EB:C2:F1:FC:17 or %var"),
                ActionField("mode", "Mode", FieldType.DROPDOWN, required = true, hint = "check / connect / disconnect / toggle", options = listOf("check", "connect", "disconnect", "toggle")),
                ActionField("var", "Result variable", FieldType.TEXT, required = false, hint = "check: 1/0 · others: connected / disconnected / asked / failed: …"),
                ActionField("wait", "Wait (s)", FieldType.NUMBER, required = false, hint = "default 10"),
                ActionField("flash", "Flash the result", FieldType.DROPDOWN, required = false, hint = "true (default) / false", options = listOf("true", "false")),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "brightness.set",
            name = "Set Brightness",
            description = "Set screen brightness level",
            category = "Settings",
            fields = listOf(
                ActionField("brightness", "Brightness (0-255)", FieldType.NUMBER, required = true),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "volume.set",
            name = "Set Volume",
            description = "Adjust volume for a stream",
            category = "Settings",
            fields = listOf(
                ActionField("stream", "Stream", FieldType.DROPDOWN, required = true, hint = "music / ring / alarm / notification / call / system", options = listOf("music", "ring", "alarm", "notification", "call", "system")),
                // TEXT, not NUMBER: the numeric input strips every non-digit, so this field could not
                // hold the mute / unmute its own hint documents (nor a %variable).
                ActionField("level", "Level", required = true, hint = "0..max for the stream (0..100 with Percent on), or mute / unmute"),
                ActionField("percent", "Level is a percentage", FieldType.CHECKBOX, hint = "read Level as 0–100 of this stream's maximum, so one value fits every stream (they have different maxima)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "volume.get",
            name = "Get Volume",
            description = "Read the current volume of a stream into a variable",
            category = "Settings",
            fields = listOf(
                ActionField("stream", "Stream", FieldType.DROPDOWN, required = true, hint = "music / ring / alarm / notification / call / system", options = listOf("music", "ring", "alarm", "notification", "call", "system")),
                ActionField("var", "Store in variable", required = true, hint = "Variable name (e.g. VOL) to receive 0..max — or 0..100 with Percent on"),
                ActionField("percent", "Read as a percentage", FieldType.CHECKBOX, hint = "store 0–100 of this stream's maximum instead of the raw step, so the value compares across streams"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "state.get",
            name = "Get Device State",
            description = "Read battery %, charging, WiFi and airplane state into variables (no permissions needed)",
            category = "Settings",
            fields = listOf(
                ActionField("battery", "Battery % → variable", hint = "var for 00..99 or 100 (e.g. BATT)"),
                ActionField("charging", "Charging → variable", hint = "var for true/false (e.g. CHG)"),
                ActionField("wifi", "WiFi on → variable", hint = "var for true/false (e.g. WIFI)"),
                ActionField("airplane", "Airplane on → variable", hint = "var for true/false (e.g. AIR)"),
                ActionField("screen", "Screen on → variable", hint = "var for on/off (e.g. SCR)"),
                ActionField("app", "Foreground app → variable", hint = "var for the package name (e.g. APP)"),
                ActionField("ringer", "Ringer mode → variable", hint = "var for normal/vibrate/silent (e.g. RNG)"),
                ActionField("network", "Internet network → variable", hint = "var for true/false: a validated Wi-Fi or mobile network, never the VPN (e.g. NET)"),
                ActionField("memo", "Voice memo recording → variable", hint = "var for true/false: a voice memo is being recorded (e.g. MEMO)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "connection.panel",
            name = "Connection Panel",
            description = "Open a panel with the connection switches: Wi-Fi, Bluetooth, airplane mode, SIM1, SIM2 and mobile data. The Wi-Fi tile names the connected network and the Bluetooth tile the connected devices; a long press on either lists the saved networks or the paired devices, and a tap on one connects to it. Airplane mode first switches both SIMs off and keeps Wi-Fi and Bluetooth as they were. The panel stays until Close is tapped and keeps a record of what was done. The switches and the lists need Shizuku; the SIM switches work on Huawei phones",
            category = "Settings",
            fields = listOf(
                ActionField("wifi_color", "Wi-Fi icon colour", hint = "#RRGGBB — default #304FFE"),
                ActionField("bluetooth_color", "Bluetooth icon colour", hint = "#RRGGBB — default #2979FF"),
                ActionField("airplane_color", "Airplane icon colour", hint = "#RRGGBB — default #FFFF00"),
                ActionField("sim1_color", "SIM1 icon colour", hint = "#RRGGBB — default #78C8FF"),
                ActionField("sim2_color", "SIM2 icon colour", hint = "#RRGGBB — default #C8141E"),
                ActionField("data_color", "Mobile data icon colour", hint = "#RRGGBB — default #FF3D3D"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "airplane.toggle",
            name = "Toggle Airplane Mode",
            description = "Turn Airplane mode on or off",
            category = "Settings",
            fields = listOf(
                ActionField("state", "State", FieldType.DROPDOWN, required = true, hint = "on/off/toggle"),
            )
        )
    )

    // Upstream 0.2.95–0.2.96 actions, in the fork's inline-string form.
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "script.shizuku.run",
            name = "Run Shizuku Script",
            description = "Run your own shell script as the Android shell user through Shizuku. Approve its path and SHA-256 under Settings first; the approved bytes are what runs.",
            category = "Script",
            fields = listOf(
                ActionField("path", "Script path", required = true, hint = "Absolute path of an approved script", pathPicker = true),
                ActionField("arguments", "Arguments", FieldType.MULTILINE, hint = "One argument per line"),
                ActionField("capturePrefix", "Capture prefix", hint = "Variable prefix for stdout, stderr and the exit code"),
                ActionField("timeoutMs", "Timeout (ms)", FieldType.NUMBER, hint = "How long the script may run"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "hotspot.toggle",
            name = "Toggle Wi-Fi Hotspot",
            description = "Turn the phone's Wi-Fi hotspot on or off through Shizuku (Android 11+). Succeeds only once Android reports the change.",
            category = "Settings",
            fields = listOf(
                ActionField("state", "State", FieldType.DROPDOWN, required = true, hint = "on, off or toggle", options = listOf("on", "off", "toggle")),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "vpn.tunnel",
            name = "Connect or Disconnect VPN",
            description = "Bring a WireGuard or Tailscale tunnel up or down, then watch whether the VPN really changed.",
            category = "Network",
            fields = listOf(
                ActionField("client", "VPN app", FieldType.DROPDOWN, required = true, options = listOf("wireguard", "tailscale")),
                ActionField("state", "State", FieldType.DROPDOWN, required = true, options = listOf("up", "down")),
                ActionField("tunnel", "Tunnel", hint = "WireGuard tunnel name (WireGuard only)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "settings.write",
            name = "Write Setting",
            description = "Change one Android setting by name. Global and Secure need one-time access granted from a computer; System uses Modify system settings.",
            category = "Settings",
            fields = listOf(
                ActionField(
                    "table",
                    "Table",
                    FieldType.DROPDOWN,
                    required = true,
                    hint = "Where the setting lives. Most are Secure or Global.",
                    options = listOf("global", "secure", "system"),
                ),
                ActionField(
                    "key",
                    "Setting name",
                    FieldType.TEXT,
                    required = true,
                    hint = "location_mode, screen_off_timeout, etc.",
                    sensitive = false,
                ),
                ActionField(
                    "value",
                    "Value",
                    FieldType.TEXT,
                    required = true,
                    hint = "Read back after writing, so a value Android ignores reports a failure.",
                ),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "mobile.toggle",
            name = "Toggle Mobile Data",
            description = "Turn mobile data on or off",
            category = "Settings",
            fields = listOf(
                ActionField("state", "State", FieldType.DROPDOWN, required = true, hint = "on/off/toggle"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "screen.timeout",
            name = "Set Screen Timeout",
            description = "Set screen sleep timeout duration",
            category = "Settings",
            fields = listOf(
                ActionField("millis", "Timeout (ms)", FieldType.NUMBER, required = true, hint = "1000, 30000, etc."),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "system.get_locale",
            name = "Get Locale",
            description = "Store the current system locale into a variable (BCP-47 tag, e.g. ja-CZ)",
            category = "Settings",
            fields = listOf(
                ActionField("var", "Store tag into", required = true, hint = "e.g. cur → %cur = ja-CZ"),
                ActionField("language_var", "Store language into", hint = "e.g. cur_lang → %cur_lang = ja"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "system.set_locale",
            name = "Set Locale",
            description = "Change the system locale persistently (no root). Needs two one-time adb grants: " +
                "pm grant shiroikuma.jiyusagyoban android.permission.CHANGE_CONFIGURATION + " +
                "appops set shiroikuma.jiyusagyoban WRITE_SETTINGS allow",
            category = "Settings",
            fields = listOf(
                ActionField("locale", "Locale", required = true,
                    hint = "ja or en — or ja,en to toggle (sets the one not current). As in Settings: the language's entry in the system's list moves to the top as it stands, the rest keep their order"),
                ActionField("result_var", "Store set tag into", hint = "variable receiving the tag actually set"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dnd.set",
            name = "Set Do Not Disturb",
            description = "Set DND interruption filter mode",
            category = "Settings",
            fields = listOf(
                ActionField("mode", "Mode", FieldType.DROPDOWN, required = true, hint = "off/priority/alarms/total_silence"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ringer.set",
            name = "Set Ringer Mode",
            description = "Set device ringer mode",
            category = "Settings",
            fields = listOf(
                ActionField("mode", "Mode", FieldType.DROPDOWN, required = true, hint = "normal/vibrate/silent"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "torch.set",
            name = "Toggle Torch",
            description = "Turn camera flashlight on or off",
            category = "Settings",
            fields = listOf(
                ActionField("state", "State", FieldType.DROPDOWN, required = true, hint = "on/off/toggle"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "tile.set",
            name = "Set Tile State",
            description = "Update Quick Settings tile state",
            category = "Settings",
            fields = listOf(
                ActionField("state", "State", FieldType.DROPDOWN, required = true, hint = "active/inactive"),
                ActionField("label", "Label", required = false, hint = "Tile label text"),
            )
        )
    )

    // App actions
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.launch",
            name = "Launch App",
            description = "Launch an installed application",
            category = "App",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app, or type a package / %var"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.kill",
            name = "Kill App",
            description = "Force close an app",
            category = "App",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app, or type a package / %var"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.freeze",
            name = "Freeze App",
            description = "Disable an app so it can't run (Shizuku) — it disappears until unfrozen",
            category = "App",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app, or type a package / %var"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.unfreeze",
            name = "Unfreeze App",
            description = "Re-enable a frozen app (Shizuku)",
            category = "App",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app, or type a package / %var"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.frozen",
            name = "Is App Frozen?",
            description = "Store true/false — whether an app is currently frozen (disabled). A frozen app cannot receive broadcasts, so check this before talking to one, then unfreeze, do the work, and re-freeze only what was frozen.",
            category = "App",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app, or type a package / %var"),
                ActionField("store", "Store in", hint = "variable for true/false (default %frozen); an app that isn't installed stores empty"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "backup.categories",
            name = "Parse Backup Categories",
            description = "Split a sister app's LIST_CATEGORIES reply (id⇥label⇥parent⇥on/off per line) into <store>_ids / _labels / _parents / _defaults — the last being what the item picker pre-ticks.",
            category = "App",
            fields = listOf(
                ActionField("text", "Reply text", FieldType.MULTILINE, required = true, hint = "the payload with OK: already stripped"),
                ActionField("store", "Store prefix", hint = "default cat → %cat_ids, %cat_labels, %cat_parents, %cat_defaults"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "backup.plan",
            name = "Backup Plan",
            description = "Open a backup run as a plan instead of starting it: every app a ticked row that unfolds to its own items, all deselectable, with select/deselect-all at the top and inside each app. The button publishes the choice (%BR_RunApps / %BR_Run_<App>) and runs the task that performs it — the saved per-app selections are left untouched.",
            category = "App",
            fields = listOf(
                ActionField("apps", "Apps", required = true, hint = "the roster, split by Separator"),
                ActionField("separator", "Separator", hint = "default a space"),
                ActionField("confirm_task", "Run task", required = true, hint = "the task the button runs, e.g. 保存実行"),
                ActionField("confirm", "Button label", hint = "default 保存開始"),
                ActionField("title", "Title", hint = "default 保存"),
                ActionField("preselect", "Apps ticked", hint = "saved (default) = every app ticked · none = nothing ticked, pick one or two"),
                ActionField("dir", "Destination", hint = "shown as a tappable pill above the list, e.g. %BR_Dir; blank = no pill"),
                ActionField("dir_var", "Destination variable", hint = "where a directory chosen from the pill is written — this run only, never over the setting (default BR_RunDir)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "backup.edititems",
            name = "Backup Items — Edit All",
            description = "The whole roster as one item editor: every app unfolds to the items it last reported, ticked as its saved selection has them. The button writes each ticked app's choice back into %BR_Items_<App> AND into the settings task, so it becomes the default every later backup starts from. Unticking an app leaves its saved selection alone.",
            category = "App",
            fields = listOf(
                ActionField("apps", "Apps", required = true, hint = "the roster, split by Separator"),
                ActionField("separator", "Separator", hint = "default a space"),
                ActionField("settings_task", "Settings task", required = true, hint = "the 01 task the choices are baked into, e.g. 保存復元の設定 -- [979][01]"),
                ActionField("confirm", "Button label", hint = "default 保存"),
                ActionField("title", "Title", hint = "default 保存項目"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "backup.runitems",
            name = "Backup Items For Run",
            description = "Store what an app should export now: the plan's per-run choice if there is one, else its saved selection, else empty (= the app's own defaults).",
            category = "App",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app, or type a package / %var"),
                ActionField("store", "Store in", hint = "default %items_eff"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "backup.prune",
            name = "Prune Backups",
            description = "Open the backup directory as a tick-list: one row per app with its archives newest-first, everything but the newest pre-ticked, live totals, and a delete button. Nothing is deleted until you press it.",
            category = "File",
            fields = listOf(
                ActionField("dir", "Backup directory", required = true, hint = "where the .zip archives live", pathPicker = true),
                ActionField("apps", "Apps", required = true, hint = "the roster, split by Separator — only these apps are listed"),
                ActionField("separator", "Separator", hint = "how Apps is split (default a space)"),
                ActionField("keep", "Keep newest", FieldType.NUMBER, hint = "how many newest archives per app start UNticked (default 1)"),
                ActionField("title", "Title", hint = "panel heading (default 保存の整理)"),
                ActionField("lines", "Visible rows", FieldType.NUMBER, hint = "default 14"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "share.relays",
            name = "Share Tiles (tile maker)",
            description = "Open the Share tiles screen: pick an app or a task, edit the tile's name + icon, and create its own tile in the system share dialog (a tiny helper package). An app tile unfreezes the app and forwards the shared content to it; a task tile starts the task with the shared files.",
            category = "App",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "bubble.flash_add",
            name = "Flash Bubble Add",
            description = "Show a flash bubble for an app down the Desktop's LEFT edge (通知明滅) — new apps stack below existing ones and push the kill-all icon to the bottom. Tap / long-tap behavior is set in UI customization → Flash bubbles.",
            category = "System",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app, or type a package / %var (usually %NOTIF_PACKAGE)"),
                ActionField("label", "Label", hint = "bubble label; blank = the app's launcher label"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "bubble.flash_remove",
            name = "Flash Bubble Remove",
            description = "Remove one app's flash bubble (no-op if it isn't shown)",
            category = "System",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app, or type a package / %var (usually %APP_PACKAGE)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "bubble.flash_clear",
            name = "Flash Bubbles Clear",
            description = "Remove every flash bubble AND the kill-all icon (the 無効 / full-reset path)",
            category = "System",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "bubble.flashkill_show",
            name = "Flash Kill Icon Show",
            description = "Show the kill-all-flashes icon below the flash bubbles; tapping it runs the configured kill-all task (same as tapping the flash-ongoing notification) and hides itself, keeping the app bubbles",
            category = "System",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "bubble.flashkill_hide",
            name = "Flash Kill Icon Hide",
            description = "Hide the kill-all-flashes icon (the app bubbles stay)",
            category = "System",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "bubble.freeze_add",
            name = "Freeze Bubble Add",
            description = "Queue a re-freeze bubble for an app down the Desktop's RIGHT edge (凍結融解). Running a task on the roster already queues one — this is for an app thawed some other way, or a bubble whose freeze set is not what any task thawed. Tap / long-tap / ↗ each run a workspace task",
            category = "System",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "the app the bubble is FOR — its icon, label and dedupe key"),
                ActionField("label", "Label", hint = "bubble label; blank = the app's own label (read so a frozen app still has one)"),
                ActionField("freeze", "Also freeze", hint = "space-separated extra packages this bubble should re-freeze; blank = just the app above"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "bubble.freeze_remove",
            name = "Freeze Bubble Remove",
            description = "Drop one app's freeze bubble WITHOUT freezing it — the long-tap, from a task. A no-op when that app has no bubble",
            category = "System",
            fields = listOf(
                ActionField("package", "App", FieldType.APP_PACKAGE, required = true, hint = "pick an app, or type a package / %var"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "bubble.freeze_clear",
            name = "Freeze Bubbles Clear",
            description = "Drop every pending freeze bubble. Nothing is frozen — the apps stay thawed, so this clears the Desktop rather than giving up on re-freezing them",
            category = "System",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "tasks.launchers",
            name = "Make Launcher Tasks",
            description = "Pick apps; create an unfreeze-then-launch task for each in a project group.",
            category = "App",
            fields = listOf(
                ActionField("project", "Project", required = true),
                ActionField("group", "Group", required = true),
                ActionField("suffix", "Task name suffix"),
                ActionField("bubbles", "Freeze-bubble roster", hint = "e.g. Toketsu_Bubbles — adds two ticked boxes (make the launch task / show the freeze bubble) for the apps ticked in this run; the bubble box appends them to this space-separated variable"),
                ActionField("timeout", "Close after (s)", FieldType.NUMBER, hint = "0 = wait indefinitely"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "backup.export",
            name = "Backup Through The Door",
            description = "Export a sister app through its automation provider: we open the file, it writes into our descriptor — so the app needs no storage permission.",
            category = "App",
            fields = listOf(
                ActionField("package", "Package", required = true, hint = "the app to export, e.g. shiroikuma.mise"),
                ActionField("dir", "Directory", hint = "where to write; the name becomes <basename>_<yyyy-MM-dd_HH-mm-ss>.zip"),
                ActionField("basename", "File basename", hint = "default: shiroikuma-<last segment of the package>"),
                ActionField("path", "Full path", hint = "overrides Directory/basename when set"),
                ActionField("items", "Items", hint = "comma-separated category ids; empty = the app's default set"),
                ActionField("token", "Token", hint = "only if that app asks for one; passed but ignored when it does not"),
                ActionField("progress_action", "Progress action", hint = "broadcast action for progress lines, e.g. %BR_PROGRESS"),
                ActionField("timeout", "Timeout (s)", FieldType.NUMBER, hint = "default 600"),
                ActionField("store", "Store prefix", hint = "writes <p>_line, <p>_ok, <p>_path, <p>_bytes, <p>_job (default: bk)"),
                ActionField("preempt", "Foreground allowance", FieldType.DROPDOWN, options = listOf("", "false"),
                    hint = "default grants the app a TEMPORARY power allowance so its service may start; false skips it"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "tasks.freezebubbles",
            name = "Pick Freeze Bubbles",
            description = "Tick which launcher tasks pop a re-freeze bubble on the Desktop (the ones already on are pre-ticked and shown first). Name a variable and the answer is written there as a space-separated package list — the roster then lives in a settings task you can read and edit, not in a hidden per-task flag",
            category = "App",
            fields = listOf(
                ActionField("project", "Project", hint = "narrow the list to this project; empty = every project"),
                ActionField("group", "Group", hint = "narrow it further to this Tasks-tab group; empty = the whole project"),
                ActionField("variable", "Write the roster to", hint = "e.g. Toketsu_Bubbles — a space-separated package list, pre-ticked from the same variable. Empty = the old per-task flag"),
                ActionField("title", "Title", hint = "dialog title (default: Freeze bubbles)"),
                ActionField("timeout", "Close after (s)", FieldType.NUMBER, hint = "0 = wait indefinitely"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "tasks.copyshortcut",
            name = "Copy Launcher Shortcut",
            description = "Tap an app in the grid of launcher tasks: its task goes on the clipboard for 白い熊 雷起動盤's 「貼り付け」 add item, and the dialog closes",
            category = "App",
            fields = listOf(
                ActionField("project", "Project", hint = "narrow the list to this project; empty = every project"),
                ActionField("group", "Group", hint = "narrow it further to this Tasks-tab group; empty = the whole project"),
                ActionField("title", "Title", hint = "dialog title (default: Copy for 貼り付け)"),
                ActionField("timeout", "Close after (s)", FieldType.NUMBER, hint = "0 = wait indefinitely"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.pickmulti",
            name = "Pick Apps → Variable",
            description = "Multi-select apps (the variable's current packages pre-ticked and shown first); write the chosen packages back to the variable.",
            category = "App",
            fields = listOf(
                ActionField("variable", "Variable", required = true, hint = "read pre-selection from + write back, e.g. SC_Blacklist"),
                ActionField("title", "Title", hint = "dialog title"),
                ActionField("separator", "Separator", hint = "joins the packages (default: space)"),
                ActionField("include_self", "Include this app", FieldType.DROPDOWN, options = listOf("", "true"),
                    hint = "true = 白い熊 自由作業盤 itself appears in the grid (for backup-target lists); default hides it"),
                ActionField("timeout", "Close after (s)", FieldType.NUMBER, hint = "0 = wait indefinitely"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.pickmulti",
            name = "Pick From List → Variable",
            description = "Multi-select arbitrary items with checkboxes (全選択 master toggle on top, sub-options indented under their parent; the variable's current values pre-ticked); write the chosen values back to the variable.",
            category = "Alert",
            fields = listOf(
                ActionField("variable", "Variable", required = true, hint = "read pre-selection from + write back, e.g. BR_Items_Jami"),
                ActionField("title", "Title", hint = "dialog title"),
                ActionField("items", "Items", required = true, hint = "separator-joined values, e.g. workspace,appearance,widgets"),
                ActionField("labels", "Labels", hint = "optional display labels, parallel to Items"),
                ActionField("parents", "Parents", hint = "optional parent ids, parallel to Items (blank = top-level); children indent + follow their parent's toggle"),
                ActionField("separator", "Separator", hint = "splits Items/Labels/Parents and joins the result (default: comma)"),
                ActionField("timeout", "Timeout (s)", FieldType.NUMBER, hint = "optional; cancel after this many seconds"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "dialog.form",
            name = "Form Dialog",
            description = "Many labelled settings in one dialog — text, choice (pills or drop-down), colour swatches, a live badge preview, switches, sliders, numbers, times of day, a font, action pills, a live preview, sections and notes. A row may carry an icon, and a section a colour. Every field edits the variable it names: opens on its current value, writes back on OK or on an action pill.",
            category = "Alert",
            fields = listOf(
                ActionField("title", "Title", hint = "dialog title"),
                ActionField("text", "Intro", FieldType.MULTILINE, hint = "optional line under the title"),
                ActionField("fields", "Fields (JSON)", FieldType.MULTILINE, required = true, hint = "[{\"type\":\"text\",\"var\":\"MyName\",\"label\":\"Name\",\"info\":\"…\",\"default\":\"…\"}, {\"type\":\"choice\",\"var\":\"Mode\",\"options\":[\"a\",\"b\"]}, …] — types section, note, text, choice (options/values or options_array/values_array, none), multi (as choice, but several pills may be on at once; the variable gets their values joined by separator, default a comma), color, badge (text/fill/ink/border = vars), and the rows of the settings page, each with a description: switch (on/off = the two values, default true/false), slider (min, max, step, unit such as “{n} days”), font (an imported font's file name; empty = the text shown for none), action (a pill: action = what %<prefix>_action gets, main / opens / destructive), number (min, max, step — default 1, unit such as “s”, decimals; set with − and +, or typed after a tap on the value; the variable gets plain text such as 5 or 0.5), time (HH:mm, set in a 24-hour picker), and preview (kind = a registered live preview, height in dp — default 200; it has no variable). Every field may have an icon (the name of a project icon: clock, bell, battery, sun, lock, …; or palette, sleep, …), and a section a color (#RRGGBB) that the icons of its rows take too"),
                ActionField("ok", "OK label", hint = "default OK"),
                ActionField("skip", "Skip label", hint = "optional middle button: close without saving, %<prefix>_button = skip"),
                ActionField("cancel", "Cancel label", hint = "default Cancel"),
                ActionField("prefix", "Result prefix", hint = "%<prefix>_button = ok / skip / cancel / action (default form); after an action pill %<prefix>_action names it, and the fields are written as for OK"),
                ActionField("timeout", "Timeout (s)", FieldType.NUMBER, hint = "optional; cancel after this many seconds"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.pick",
            name = "Pick One App → Variable",
            description = "Pick a single app from the icon-tile grid (one tap chooses), optionally restricted to a given package list; the package lands in the store variable.",
            category = "App",
            fields = listOf(
                ActionField("store", "Store variable", hint = "receives the picked package (default: picked); cancel stores empty"),
                ActionField("title", "Title", hint = "dialog title"),
                ActionField("packages", "Packages", hint = "optional whitespace-joined restriction, e.g. %BR_Apps; empty = all user apps"),
                ActionField("timeout", "Timeout (s)", FieldType.NUMBER, hint = "optional; cancel after this many seconds"),
                ActionField("window", "Window", FieldType.DROPDOWN, options = listOf("fullscreen", "split_right"), hint = "split_right opens the picker in the right half of a split (needs Shizuku; falls back to full screen) and cancels it once hidden"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "home.go",
            name = "Go Home",
            description = "Return to launcher home screen",
            category = "App",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.previous",
            name = "Previous App",
            description = "Switch to the most recent app before this one (alt-tab). Needs Usage access.",
            category = "App",
            fields = listOf(
                ActionField("families", "Apps that count as one", hint = "packages of apps that look like one app: the packages of a family separated by commas, families by semicolons. A family is one step, and coming back opens its app that was in front last. Blank = every app by itself"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.next",
            name = "Next App",
            description = "Step forward through the recent-apps cycle. Needs Usage access.",
            category = "App",
            fields = listOf(
                ActionField("families", "Apps that count as one", hint = "packages of apps that look like one app: the packages of a family separated by commas, families by semicolons. A family is one step, and coming back opens its app that was in front last. Blank = every app by itself"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "window.mode",
            name = "Window Mode",
            description = "Move the full-screen app on top (or a named app) into a Huawei floating window or one half of split screen — Huawei Home's diagonal swipe-up gestures, for any launcher. For the app on top it presses HOME, then re-launches its own task in the new mode, its state kept; a named app is started straight into the mode, no HOME (so it can fill the other half of a split). Needs Shizuku; Huawei/EMUI only",
            category = "App",
            fields = listOf(
                ActionField("mode", "Mode", FieldType.DROPDOWN, required = true, hint = "float = floating window; split_left / split_right = that half of split screen", options = listOf("float", "split_left", "split_right")),
                ActionField("package", "Package", hint = "blank (default) = the full-screen app on top; or a package name, e.g. %picked for the second half of a split"),
                ActionField("delay_ms", "Delay after HOME (ms)", hint = "default 300; 0–3000; unused with a named package"),
                ActionField("store", "Store package in", hint = "variable (default: window_app)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "url.open",
            name = "Open URL",
            description = "Open a URL in the browser",
            category = "App",
            fields = listOf(
                ActionField("url", "URL", required = true, hint = "https://example.com"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "sms.send",
            name = "Send SMS",
            description = "Send a text message",
            category = "App",
            fields = listOf(
                ActionField("number", "Phone number", required = true),
                ActionField("message", "Message", FieldType.MULTILINE, required = true, sensitive = true),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "screenshot.take",
            name = "Take Screenshot",
            description = "Capture the screen to a file via Shizuku",
            category = "App",
            fields = listOf(
                ActionField("path", "Path", hint = "optional output path (default: app external files)"),
                ActionField("store", "Store path in", hint = "variable for the saved path (default: screenshot_path)"),
            )
        )
    )

    // File actions
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "file.read",
            name = "Read File",
            description = "Read file contents into a variable",
            category = "File",
            fields = listOf(
                ActionField("path", "File path", required = true),
                ActionField("var", "Store in variable", required = true, hint = "%var"),
                ActionField("shared", "In shared storage", FieldType.TEXT, hint = "true = resolve under /sdcard (your own tree, visible to a file manager) instead of the app's private files"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "file.write",
            name = "Write File",
            description = "Write contents to a file (overwrites)",
            category = "File",
            fields = listOf(
                ActionField("path", "File path", required = true),
                ActionField("text", "Content", FieldType.MULTILINE, required = true),
                ActionField("shared", "In shared storage", FieldType.TEXT, hint = "true = resolve under /sdcard (your own tree, visible to a file manager) instead of the app's private files"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "file.append",
            name = "Append to File",
            description = "Append contents to a file",
            category = "File",
            fields = listOf(
                ActionField("path", "File path", required = true),
                ActionField("text", "Content", FieldType.MULTILINE, required = true),
                ActionField("shared", "In shared storage", FieldType.TEXT, hint = "true = resolve under /sdcard (your own tree, visible to a file manager) instead of the app's private files"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "file.delete",
            name = "Delete File",
            description = "Delete a file",
            category = "File",
            fields = listOf(
                ActionField("path", "File path", required = true),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "file.list",
            name = "List Files",
            description = "List directory contents into a variable",
            category = "File",
            fields = listOf(
                ActionField("path", "Directory path", required = true),
                ActionField("var", "Store in variable", required = true, hint = "%var"),
                ActionField("pattern", "Filename pattern", hint = "*.txt"),
            )
        )
    )

    // Network actions
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "http.get",
            name = "HTTP GET",
            description = "Perform an HTTP GET request",
            category = "Network",
            fields = listOf(
                ActionField("url", "URL", required = true),
                ActionField("var", "Store response in", hint = "%var"),
                ActionField("allow_http", "Allow HTTP", FieldType.CHECKBOX, hint = "Allow plain HTTP for LAN/private-network hosts only"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "http.post",
            name = "HTTP POST",
            description = "Perform an HTTP POST request",
            category = "Network",
            fields = listOf(
                ActionField("url", "URL", required = true),
                ActionField("data", "Request body", FieldType.MULTILINE, sensitive = true),
                ActionField("var", "Store response in", hint = "%var"),
                ActionField("allow_http", "Allow HTTP", FieldType.CHECKBOX, hint = "Allow plain HTTP for LAN/private-network hosts only"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ping",
            name = "Ping Host",
            description = "Ping a network host",
            category = "Network",
            fields = listOf(
                ActionField("host", "Host address", required = true),
                ActionField("timeout_sec", "Timeout (seconds)", FieldType.NUMBER, hint = "Default: 5 (1-30)"),
                ActionField("var", "Result variable", hint = "Stores true/false (default: result)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "download",
            name = "Download File",
            description = "Download a file from URL",
            category = "Network",
            fields = listOf(
                ActionField("url", "URL", required = true),
                ActionField("path", "Save to path", required = true),
                ActionField("allow_http", "Allow HTTP", FieldType.CHECKBOX, hint = "Allow plain HTTP for LAN/private-network hosts only"),
                ActionField("timeout_sec", "Timeout (seconds)", FieldType.NUMBER, hint = "Default: 30 (1-300)"),
                ActionField("max_bytes", "Size limit (bytes)", FieldType.NUMBER, hint = "Default and maximum: 52428800 (50 MB)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "wol",
            name = "Wake-on-LAN",
            description = "Send a magic packet to wake a device on the local network",
            category = "Network",
            fields = listOf(
                ActionField("mac", "MAC Address", required = true, hint = "e.g. AA:BB:CC:DD:EE:FF"),
                ActionField("broadcast", "Broadcast IP", hint = "Default: 255.255.255.255"),
                ActionField("port", "Port", FieldType.NUMBER, hint = "Default: 9"),
            )
        )
    )

    // Media actions
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "sound.play",
            name = "Play Sound",
            description = "Play a sound file",
            category = "Media",
            fields = listOf(
                ActionField("path", "Sound file path", required = true),
                ActionField("volume", "Volume (0-100)", FieldType.NUMBER, hint = "Optional; uses current volume when empty"),
                ActionField("stream", "Stream", FieldType.DROPDOWN, hint = "media (default); notification/ring/system follow the ringer mode — vibrate/silent mutes them", options = listOf("media", "notification", "ring", "alarm", "system")),
                ActionField("wait", "Wait for playback to finish", FieldType.DROPDOWN, hint = "true (default) blocks the task until the sound ends; false plays it in the background so vibration/overlays run at the same time", options = listOf("true", "false")),
                ActionField("loop", "Loop", FieldType.DROPDOWN, hint = "true repeats the sound until it is stopped or the time limit runs out", options = listOf("false", "true")),
                ActionField("seconds", "Stop after (seconds)", FieldType.NUMBER, hint = "optional time limit — the ceiling on a looped sound"),
                ActionField("name", "Name", hint = "optional; Stop Sound with the same name silences it from any task. Playing a name already sounding restarts it"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "sound.stop",
            name = "Stop Sound",
            description = "Stop a named sound this app is playing, or send a media STOP key",
            category = "Media",
            fields = listOf(
                ActionField("name", "Name", hint = "the Name given to Play Sound (* = all of ours); empty sends a media STOP key to the music app"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "sound.pause",
            name = "Pause Sound",
            description = "Pause playback",
            category = "Media",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "track.next",
            name = "Next Track",
            description = "Play next track",
            category = "Media",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "track.previous",
            name = "Previous Track",
            description = "Play previous track",
            category = "Media",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "media.playpause",
            name = "Play/Pause",
            description = "Toggle media play/pause",
            category = "Media",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "media.mute",
            name = "Mute",
            description = "Mute audio",
            category = "Media",
            fields = listOf(
                ActionField("stream", "Stream", hint = "music, ring, notification, alarm, system, call (default: music)"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "audio.record.start",
            name = "Start Recording",
            description = "Start a voice recording (AAC/m4a). No-op if already recording.",
            category = "Media",
            fields = listOf(
                ActionField("dir", "Output directory", hint = "e.g. %Pkey_Dir or /sdcard/Recordings; blank = app directory"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "audio.record.stop",
            name = "Stop Recording",
            description = "Stop the in-progress voice recording and save it (exposes %path).",
            category = "Media",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "audio.memo.start",
            name = "Start Voice Memo",
            description = "Start a voice memo (16 kHz mono, as WAV, FLAC or Ogg Opus). It can end by itself on silence or at its longest duration, and then runs a task. No-op if a memo is already being recorded.",
            category = "Media",
            fields = listOf(
                ActionField("dir", "Output directory", hint = "e.g. %Om_Dir or /sdcard/tmp; blank = app directory"),
                ActionField("prefix", "File name prefix", hint = "the date and time follow it (default: memo)"),
                ActionField("format", "File format", hint = "wav (default), flac (lossless, half the size) or ogg (Opus, an eighth); WAV is kept if the encoding fails"),
                ActionField("silence_sec", "End after silence (s)", FieldType.NUMBER, hint = "seconds without speech that end the memo; 0 or blank = never. Not counted in the first two seconds"),
                ActionField("max_sec", "Longest duration (s)", FieldType.NUMBER, hint = "seconds, or minutes as 10m; 0 or blank = four hours"),
                ActionField("on_end", "Task when it ends by itself", hint = "task name; it gets %path, %reason (silence, max, storage, tap, error), %duration_ms and %speech"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "audio.memo.stop",
            name = "Stop Voice Memo",
            description = "End the voice memo and save it. Writes %memo_path, %memo_duration_ms, %memo_speech, %memo_reason and %memo_started_ms; %memo_path is empty, and the step skipped, when no memo is being recorded or it was a stray press.",
            category = "Media",
            fields = listOf(
                ActionField("prefix", "Variable prefix", hint = "default: memo_"),
                ActionField("cut_only", "Only stop taking sound", FieldType.CHECKBOX, hint = "saves nothing yet: the sign of the end can sound at once, and a second Stop Voice Memo saves the file"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "audio.memo.mark_done",
            name = "Voice Memo Mark Done",
            description = "Tells the car (白い熊 車) that the voice memo's last sound has ended, so its music may resume. Sent once per memo; does nothing when no memo ended.",
            category = "Media",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "audio.memo.cancel",
            name = "Discard Voice Memo",
            description = "End the voice memo and throw it away. Skipped when no memo is being recorded.",
            category = "Media",
            fields = emptyList()
        )
    )

    // System actions
    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "vibrate",
            name = "Vibrate",
            description = "Vibrate the device — one-shot, or a message-style multi-buzz pattern",
            category = "System",
            fields = listOf(
                ActionField("millis", "Duration (ms)", FieldType.NUMBER, hint = "One-shot; ignored when a pattern is given"),
                ActionField("pattern", "Pattern (ms, comma-separated)", hint = "OFF,ON alternating, first = delay — e.g. 0,150,100,150 = buzz-pause-buzz"),
            )
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "reboot",
            name = "Reboot Device",
            description = "Reboot the device",
            category = "System",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "power.off",
            name = "Power Off",
            description = "Shut down the device (via Shizuku).",
            category = "System",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "lock",
            name = "Lock Device",
            description = "Lock the device screen",
            category = "System",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "screen.off",
            name = "Turn Screen Off",
            description = "Turn off the display",
            category = "System",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "wake",
            name = "Wake Device",
            description = "Wake the device (turn on screen)",
            category = "System",
            fields = emptyList()
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "log",
            name = "Log Message",
            description = "Write message to task log",
            category = "System",
            fields = listOf(
                ActionField("message", "Message", FieldType.MULTILINE, required = true),
            )
        )
    )

    // ---- Upstream 0.2.80/0.2.81 actions ------------------------------------------------
    // Ported from upstream's @StringRes catalog into the fork's inline-label format (the fork
    // UI has no labelRes plumbing). clipboard.get/clipboard.set/ime.set are absent on purpose:
    // the fork already owns those ids, and saved tasks reference the fork's actions.

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "notify.progress",
            name = "Progress Notification",
            description = "Post ordered progress feedback with an Android 16 fallback",
            category = "Notification",
            fields = listOf(
                ActionField("title", "Title", required = true, hint = "Notification title"),
                ActionField("text", "Text", FieldType.MULTILINE, hint = "Optional status text"),
                ActionField("progress", "Progress", FieldType.NUMBER, required = true, hint = "0 to 100"),
                ActionField("segments", "Segments", hint = "Optional comma-separated positive lengths"),
                ActionField("channel", "Channel", hint = "quiet, default, or urgent"),
                ActionField("tag", "Tag", hint = "Optional replacement tag"),
                ActionField("id", "ID", FieldType.NUMBER, hint = "Optional notification ID"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "contacts.lookup",
            name = "Lookup Contact",
            description = "Resolve a contact name, phone number, or email into sensitive variables",
            category = "Variable",
            fields = listOf(
                ActionField("query", "Name, phone, or email", required = true, hint = "Search text; maximum 128 characters", sensitive = true),
                ActionField("mode", "Lookup mode", FieldType.DROPDOWN, hint = "Picker is the default on Android 17+; permission is for unattended runs", options = listOf("picker", "permission")),
                ActionField("var", "Output variable", hint = "default: Contact; also sets name, phone, email, arrays, and count"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "zen.rule.set",
            name = "Set Zen rule",
            description = "Create or update an owned DND rule with Android 15 device effects",
            category = "Settings",
            fields = listOf(
                ActionField("id", "Rule ID", required = true, hint = "stable key, for example focus_evening"),
                ActionField("name", "Rule name", required = true, hint = "name shown in Android DND settings"),
                ActionField("mode", "Mode", FieldType.DROPDOWN, required = true, hint = "off/priority/alarms/total_silence", options = listOf("off", "priority", "alarms", "total_silence")),
                ActionField("enabled", "Enabled", FieldType.CHECKBOX, hint = "whether Android may activate this rule"),
                ActionField("grayscale", "Grayscale display", FieldType.CHECKBOX),
                ActionField("dim_wallpaper", "Dim wallpaper", FieldType.CHECKBOX),
                ActionField("night_mode", "Night mode", FieldType.CHECKBOX),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "zen.rule.clear",
            name = "Clear Zen rule",
            description = "Remove an RuleDeck-owned DND rule",
            category = "Settings",
            fields = listOf(
                ActionField("id", "Rule ID", required = true, hint = "the stable key used by Set Zen rule"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.archive",
            name = "Archive App",
            description = "Archive an installed application while retaining its user data",
            category = "App",
            fields = listOf(
                ActionField("package", "Package name", FieldType.APP_PACKAGE, required = true, hint = "com.example.app"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "app.unarchive",
            name = "Unarchive App",
            description = "Request restoration of an archived application",
            category = "App",
            fields = listOf(
                ActionField("package", "Package name", FieldType.APP_PACKAGE, required = true, hint = "com.example.app"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "shortcut.publish",
            name = "Publish Shortcut",
            description = "Create a dynamic or pinned launcher shortcut for a task",
            category = "App",
            fields = listOf(
                ActionField("id", "Shortcut ID", required = true, hint = "Stable ID used to update this shortcut"),
                ActionField("task_id", "Task", FieldType.TEXT, required = true, hint = "Task to run when the shortcut is tapped"),
                ActionField("label", "Label", required = true, hint = "Label shown by the launcher"),
                ActionField(
                    "mode",
                    "Mode",
                    FieldType.DROPDOWN,
                    required = true,
                    hint = "Dynamic updates immediately; pinned asks the launcher",
                    options = listOf("dynamic", "pinned"),
                ),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "state.temporary",
            name = "Temporary State",
            description = "Apply a reversible setting and restore it later",
            category = "Settings",
            fields = listOf(
                ActionField("target_action", "Setting", FieldType.DROPDOWN, required = true, options = listOf("brightness.set", "volume.set", "ringer.set", "dnd.set")),
                ActionField("target_args", "Setting arguments (JSON)", FieldType.MULTILINE, required = true, hint = "Example: {\"brightness\":\"80\"}", sensitive = true),
                ActionField("key", "Revert key", required = true, hint = "Unique channel, e.g. quiet-hours", sensitive = false),
                ActionField("duration_sec", "Duration (seconds)", FieldType.NUMBER, required = true, hint = "1 to 604800 seconds"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "ime.info",
            name = "Get Keyboard Info",
            description = "Report current and enabled keyboards",
            category = "Settings",
            fields = listOf(
                ActionField("var", "Output variable base", hint = "Defaults to IME; writes _CURRENT, _ENABLED, and _COUNT"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "integration.home_assistant.webhook",
            name = "Home Assistant Webhook",
            description = "Send a bounded JSON event to a Home Assistant webhook with transient retry",
            category = "Network",
            fields = listOf(
                ActionField("url", "Webhook URL", required = true, hint = "HTTPS webhook URL; the secret path is redacted from display", sensitive = true),
                ActionField("payload", "JSON payload", FieldType.MULTILINE, hint = "JSON object, maximum 16 KB; payload is redacted from display", sensitive = true),
                ActionField("message", "Home Assistant message/command", hint = "Optional Companion notification message, such as command_broadcast_intent; use with data"),
                ActionField("data", "Home Assistant data", FieldType.MULTILINE, hint = "Optional JSON object paired with message; secrets are redacted from display", sensitive = true),
                ActionField("timeout_sec", "Timeout (seconds)", FieldType.NUMBER, hint = "Default: 15 (1-30)"),
                ActionField("retries", "Retries", FieldType.NUMBER, hint = "Transient failures only; default: 2 (0-3)"),
                ActionField("backoff_ms", "Retry backoff (ms)", FieldType.NUMBER, hint = "Initial delay; exponential and capped at 10 seconds (100-5000)"),
                ActionField("allow_http", "Allow HTTP", FieldType.CHECKBOX, hint = "Only for private-LAN endpoints; ACCESS_LOCAL_NETWORK and host policy still apply"),
            ),
        ),
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "mqtt.publish",
            name = "MQTT Publish",
            description = "Publish a bounded message to an MQTT 3.1.1 broker using the platform socket/TLS stack",
            category = "Network",
            fields = listOf(
                ActionField("host", "Broker host", required = true, hint = "Hostname or IP address"),
                ActionField("port", "Broker port", FieldType.NUMBER, hint = "Default: 8883 with TLS, 1883 without TLS"),
                ActionField("tls", "Use TLS", FieldType.CHECKBOX, hint = "Enabled by default; cleartext is limited to private/local hosts"),
                ActionField("topic", "Topic", required = true, hint = "Publish topic, without + or # wildcards"),
                ActionField("payload", "Payload", FieldType.MULTILINE, hint = "UTF-8 payload, maximum 64 KB; redacted from display", sensitive = true),
                ActionField("qos", "QoS", FieldType.NUMBER, hint = "0 or 1; QoS 1 waits for PUBACK"),
                ActionField("retain", "Retain", FieldType.CHECKBOX, hint = "Ask the broker to retain the last message"),
                ActionField("username", "Username", hint = "Optional broker username"),
                ActionField("password", "Password", hint = "Optional broker password; always redacted", sensitive = true),
                ActionField("timeout_sec", "Timeout (seconds)", FieldType.NUMBER, hint = "Connect, handshake, and acknowledgement timeout (1-30)"),
            ),
        ),
    )

    // Upstream 0.2.80 structured failure recovery. TaskRunner already implements the TRY/CATCH/
    // ENDTRY frames and the bounded retry; without these entries the blocks exist in the engine
    // but cannot be added in the editor.

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.try",
            name = "Try",
            description = "Run a bounded, retryable block and optionally handle its failure with Catch",
            category = "Flow",
            fields = listOf(
                ActionField("max_attempts", "Maximum attempts", FieldType.NUMBER, hint = "1–5; retries require an idempotent action"),
                ActionField("backoff_ms", "Base backoff (ms)", FieldType.NUMBER, hint = "0–60000; exponential between retries"),
            ),
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.catch",
            name = "Catch",
            description = "Handle a failed Try block using FLOW_ERROR_* variables",
            category = "Flow",
        )
    )

    ActionMetadataRegistry.register(
        ActionMetadata(
            id = "flow.endtry",
            name = "End Try",
            description = "Closes the matching Try/Catch block",
            category = "Flow",
        )
    )
}
