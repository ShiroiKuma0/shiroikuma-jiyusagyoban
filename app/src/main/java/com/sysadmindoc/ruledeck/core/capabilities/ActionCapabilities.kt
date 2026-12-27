package com.sysadmindoc.ruledeck.core.capabilities

import com.sysadmindoc.ruledeck.BuildConfig
import com.sysadmindoc.ruledeck.core.platform.AndroidAudioHardening
import com.sysadmindoc.ruledeck.core.power.ShizukuPowerBackend
import com.sysadmindoc.ruledeck.core.power.WifiHotspotPolicy
import com.sysadmindoc.ruledeck.core.scripting.ShizukuScriptPolicy
import com.sysadmindoc.ruledeck.core.scripting.TermuxScriptBackend

enum class CapabilityLevel {
    Supported,
    RequiresSetup,
    Unsupported,
}

/** The OS permission / service an action needs, so the editor can check it live and deep-link the fix. */
enum class CapabilityRequirement {
    None,
    Accessibility,
    Shizuku,
    WriteSettings,
    PostNotifications,
    NotificationListener,
    Overlay,
    Dnd,
    AllFiles,
    DeviceAdmin,
    Microphone,
    Location,
    Bluetooth,
}

data class ActionCapability(
    val level: CapabilityLevel,
    val reason: String,
    val requirement: CapabilityRequirement = CapabilityRequirement.None,
    /**
     * When true, a task is HARD-BLOCKED (with a dialog, won't run) if [requirement] isn't granted at run
     * time. Default false: most actions degrade gracefully (e.g. flash → toast) and must not block. Only
     * actions that genuinely do nothing — and silently break things — without their special access opt in.
     */
    val blocking: Boolean = false,
) {
    val canAdd: Boolean
        get() = level != CapabilityLevel.Unsupported
}

object ActionCapabilityRegistry {
    private val supported = ActionCapability(CapabilityLevel.Supported, "Ready")
    private val unknown = ActionCapability(
        CapabilityLevel.Unsupported,
        "Unknown actions are not classified and cannot be added, imported, or enabled."
    )

    /**
     * Actions reviewed as ordinary: they run under the app's own manifest permissions with no
     * special access, no distribution gate, and no permanent platform block.
     *
     * This set exists so [get] has no permissive default. An action that is registered but appears
     * in neither this set nor [capabilities] resolves to [unknown] and cannot be added, imported,
     * or executed — the contract fails closed while it is unreviewed instead of silently
     * advertising itself as Ready.
     */
    private val ordinaryActionIds = setOf(
        // Variables, text, and date-time: pure in-process transforms.
        "var.set",
        "var.set_multiple",
        "var.persist",
        "var.clear",
        "clipboard.get",
        "clipboard.set",
        "data.read",
        // Reading a setting needs no access; Android refuses the names it hides, and the step says so.
        "settings.read",
        "datetime.format",
        "datetime.parse",
        "datetime.add",
        "text.match",
        "text.replace",
        "text.split",
        "text.join",
        "text.substring",
        "text.length",
        "var.split",
        "var.join",
        "var.convert",
        "array.push",
        "array.pop",
        "array.clear",
        "array.process",
        // Flow control: engine-handled markers plus the runtime wait.
        "flow.wait",
        // Switches one of the app's own profiles, which needs no access from Android.
        "profile.set",
        "task.run",
        "task.stop",
        "flow.if",
        "flow.else",
        "flow.endif",
        "flow.foreach",
        "flow.endfor",
        "flow.try",
        "flow.catch",
        "flow.endtry",
        "flow.stop",
        "flow.goto",
        "flow.anchor",
        // App and intent dispatch: uses ordinary intent resolution.
        "intent.launch",
        "app.launch",
        "shortcut.publish",
        "home.go",
        "url.open",
        // Scoped file access inside the app's own sandbox.
        "file.read",
        "file.write",
        "file.append",
        "file.delete",
        "file.list",
        // Network: INTERNET is a normal permission. Private-LAN destinations are gated at
        // runtime by the ACCESS_LOCAL_NETWORK policy, which fails closed with a Setup pointer.
        "http.request",
        "http.get",
        "http.post",
        "integration.home_assistant.webhook",
        "mqtt.publish",
        "ping",
        "download",
        // Device feedback covered by normal manifest permissions.
        "vibrate",
        "log",
        // SET_WALLPAPER is a normal permission, so there is nothing for Setup to grant.
        "wallpaper.set",
    )

    private val capabilities = mapOf(
        "notify.show" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires notification permission on Android 13+.", CapabilityRequirement.PostNotifications),
        "notify.cancel" to ActionCapability(CapabilityLevel.RequiresSetup, "Cancels a posted notification by tag and/or ID. Requires notification permission on Android 13+.", CapabilityRequirement.PostNotifications),
        "notify.dismiss" to ActionCapability(CapabilityLevel.RequiresSetup, "Cancels another app's notifications by package. Requires notification-access (listener) permission.", CapabilityRequirement.NotificationListener, blocking = true),
        "notify.open" to ActionCapability(CapabilityLevel.RequiresSetup, "Opens another app's notification as a tap would. Requires notification-access (listener) permission.", CapabilityRequirement.NotificationListener, blocking = true),
        "plugin.locale.fire" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires an installed Locale-compatible plugin; requests are dispatched only to an explicit package."),
        "plugin.locale.query" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires an installed Locale-compatible condition plugin; queries are explicit ordered broadcasts with timeout handling."),
        "wifi.toggle" to shizukuCapability("WiFi toggle on Android 10+"),
        "bluetooth.toggle" to bluetoothCapability(),
        // Checks and connects a paired audio device through the A2DP / headset proxies; on Android 13
        // the service asks BLUETOOTH_CONNECT and nothing more, so unlike the toggle it is not blocked.
        "bluetooth.audio" to ActionCapability(CapabilityLevel.RequiresSetup, "Checks or connects paired earphones / a headset — needs the Nearby devices (Bluetooth) permission.", CapabilityRequirement.Bluetooth, blocking = true),
        "brightness.set" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires Write Settings special access.", CapabilityRequirement.WriteSettings, blocking = true),
        // Upstream's new "write an Android setting by name" action. RequiresSetup, not Unsupported:
        // unlike the elevated actions this one has a route a user can actually take without root or
        // Shizuku — a single ADB grant that then persists.
        "settings.write" to ActionCapability(
            CapabilityLevel.RequiresSetup,
            "Global and Secure need WRITE_SECURE_SETTINGS, granted once over ADB; System uses Write Settings.",
        ),
        "volume.set" to volumeCapability("May be blocked by Do Not Disturb policy access."),
        "dnd.set" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires Do Not Disturb access.", CapabilityRequirement.Dnd),
        "ringer.set" to ActionCapability(CapabilityLevel.RequiresSetup, "May require Do Not Disturb access on some devices when switching to silent mode."),
        "torch.set" to ActionCapability(CapabilityLevel.Supported, "Uses camera flashlight."),
        "airplane.toggle" to shizukuCapability("Airplane mode"),
        "mobile.toggle" to shizukuCapability("Mobile data"),
        "connection.panel" to ActionCapability(CapabilityLevel.RequiresSetup, "Needs the “display over other apps” permission to show the panel, and Shizuku installed, started and granted for its switches.", CapabilityRequirement.Shizuku),
        "hotspot.toggle" to hotspotCapabilityForSdk(android.os.Build.VERSION.SDK_INT),
        "aod.set" to elevatedUnsupported("aod.set", "Always-on display is a protected secure setting, and not every build honours it."),
        "vpn.tunnel" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires WireGuard or Tailscale. WireGuard also needs its control permission and Allow remote control apps turned on."),
        "wifi.scan" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires location access, and Nearby Wi-Fi devices on Android 13+. Android rate-limits scans, so results may be a cached scan."),
        "sun.times" to ActionCapability(CapabilityLevel.RequiresSetup, "Needs location access only when latitude or longitude is left blank."),
        // Upstream 4568ede0 (cb3b4c60 sync): the two calendar actions.
        "calendar.event.add" to ActionCapability(CapabilityLevel.RequiresSetup, "Needs the Calendar editing row in Setup, and a calendar that takes new events."),
        "calendar.event.query" to ActionCapability(CapabilityLevel.RequiresSetup, "Needs the Calendar access row in Setup."),
        "sms.send" to smsCapability(),
        "screenshot.take" to shizukuCapability("Screenshot"),
        "window.mode" to shizukuCapability("Window mode"),
        "location.mode" to shizukuCapability("Location mode"),
        "ime.set" to shizukuCapability("Set keyboard"),
        "sound.play" to audioOutputCapability("Plays audio from a file path or content URI; a file outside the app's own directories needs All files access.")
            .let { if (it.level == CapabilityLevel.Supported) it.copy(requirement = CapabilityRequirement.AllFiles) else it },
        "sound.beep" to audioOutputCapability("Plays a generated tone."),
        "sound.stop" to mediaKeyCapability("Stop playback via media key dispatch."),
        "sound.pause" to mediaKeyCapability("Pause playback via media key dispatch."),
        "media.playpause" to mediaKeyCapability("Toggle play/pause via media key dispatch."),
        "track.next" to mediaKeyCapability("Next track via media key dispatch."),
        "track.previous" to mediaKeyCapability("Previous track via media key dispatch."),
        "sound.resume" to mediaKeyCapability("Resume playback via media key dispatch."),
        "sound.toggle" to mediaKeyCapability("Toggle play and pause via media key dispatch."),
        "track.rewind" to mediaKeyCapability("Rewind via media key dispatch."),
        "track.fastforward" to mediaKeyCapability("Fast forward via media key dispatch."),
        "media.mute" to volumeCapability("Mutes a stream. May be blocked by Do Not Disturb policy."),
        "tts.speak" to audioOutputCapability("Uses Android TTS engine to speak text aloud."),
        // Fork: RebootAction runs `svc power reboot` through ShizukuShell — a plain Shizuku-gated
        // action like power.off and wake. Upstream's elevatedUnsupported() here marked the step
        // Unsupported on every phone and made the pre-flight refuse the task (白い熊, 2026-11-29).
        "reboot" to shizukuCapability("Reboot"),
        "power.off" to ActionCapability(CapabilityLevel.RequiresSetup, "Powers off the device through Shizuku — install and start Shizuku, then grant this app access.", CapabilityRequirement.Shizuku, blocking = true),
        // Upstream's lock action now works: a force-lock-only device admin, activated from Setup.
        // The fork's old "Unsupported" claim would refuse to add an action that runs.
        "lock" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires the Lock screen device admin, activated from Setup.", CapabilityRequirement.DeviceAdmin),
        "tile.set" to ActionCapability(CapabilityLevel.Unsupported, "Quick Settings tile updates are not functional yet; per-task tiles are a planned feature."),
        "screen.off" to accessibilityCapability(),
        // Fork: WakeAction runs `input keyevent 224` through ShizukuShell — a plain Shizuku-gated
        // action like shell.run, NOT upstream's (never-shipped) privileged transport. Upstream's
        // elevatedUnsupported() here made the pre-flight hard-fail every task containing a wake.
        "wake" to shizukuCapability("Screen wake (KEYCODE_WAKEUP)"),
        // Freeze/unfreeze have TWO transports since 2026-09-05: the device-policy suspension 白い熊 雫
        // delegates (no Shizuku at all) and the older pm disable-user (Shizuku). Non-blocking on
        // purpose — a hard Shizuku gate here refused tasks that the policy path runs perfectly.
        "app.freeze" to ActionCapability(CapabilityLevel.RequiresSetup, "Applies 応用管理's four freeze gates: force-stop and pm disable-user over Shizuku, suspend and hide through 白い熊 雫's device-policy delegation.", CapabilityRequirement.Shizuku),
        "share.relays" to shizukuCapability("Generate + install per-app share relays"),
        "app.unfreeze" to ActionCapability(CapabilityLevel.RequiresSetup, "Clears every freeze gate: the device-policy hide first, then the shell suspension, the device-policy suspension, and pm disable-user.", CapabilityRequirement.Shizuku),
        "tasks.launchers" to shizukuCapability("Create launcher tasks"),
        ShizukuScriptPolicy.ACTION_ID to ActionCapability(
            CapabilityLevel.RequiresSetup,
            "Shizuku access and an approved script hash are required.",
            CapabilityRequirement.Shizuku,
        ),
        TermuxScriptBackend.ACTION_ID to ActionCapability(
            CapabilityLevel.RequiresSetup,
            TermuxScriptBackend.hintForAction(TermuxScriptBackend.ACTION_ID)?.message
                ?: "Termux script dispatch ready when Termux and Termux:Tasker are installed.",
        ),
        "flash" to ActionCapability(CapabilityLevel.RequiresSetup, "Custom colours, border and position need \"display over other apps\"; without it the flash falls back to a plain toast.", CapabilityRequirement.Overlay),
        "bubble.flash_add" to ActionCapability(CapabilityLevel.RequiresSetup, "The flash bubbles render only with \"display over other apps\" and only while the Desktop launcher is foreground.", CapabilityRequirement.Overlay),
        "bubble.flashkill_show" to ActionCapability(CapabilityLevel.RequiresSetup, "The kill-all icon renders only with \"display over other apps\" and only while the Desktop launcher is foreground.", CapabilityRequirement.Overlay),
        "bubble.freeze_add" to ActionCapability(CapabilityLevel.RequiresSetup, "The freeze bubbles render only with \"display over other apps\" and only while the Desktop launcher is foreground. The bubble is queued either way — it is the drawing that waits.", CapabilityRequirement.Overlay),
        "wallpaper.live" to ActionCapability(CapabilityLevel.RequiresSetup, "Silent only with Shizuku — shell holds the privileged permission the framework reserves for setting a live wallpaper. Without it the system preview opens for a confirming tap.", CapabilityRequirement.Shizuku),
        "ocr.models" to ActionCapability(CapabilityLevel.Supported, "Records where the OCR weight files are. Needs no permission beyond being able to read the directory."),
        "ocr.recognize" to ActionCapability(CapabilityLevel.Supported, "Reads the text in an image entirely on-device (PP-OCRv5); no permissions and no network. The image must be somewhere this app can read."),
        "ocr.article" to ActionCapability(CapabilityLevel.Supported, "Reads a scrolling screenshot into an HTML article, entirely on-device. No network. Needs to read the screenshots and write into the output directory."),
        "state.get" to ActionCapability(CapabilityLevel.Supported, "Reads battery / charging / WiFi / airplane into variables; no permissions needed."),
        "clipboard.get" to ActionCapability(CapabilityLevel.RequiresSetup, "Android 10+ blocks clipboard reads unless the app is focused; may return empty from the background."),
        "apps.list" to ActionCapability(CapabilityLevel.RequiresSetup, "Android 11+ package visibility limits the result to apps this app can see."),
        "nav.back" to accessibilityCapability(),
        "nav.recents" to accessibilityCapability(),
        "panel.notifications" to accessibilityCapability(),
        "panel.quicksettings" to accessibilityCapability(),
        "nav.power" to accessibilityCapability(),
        "screen.lock" to accessibilityCapability(),
        "screen.lockdown" to ActionCapability(CapabilityLevel.RequiresSetup, "Enable 白い熊 自由作業盤 as a Device Admin (Permissions screen) so it can lock and require the PIN/password.", CapabilityRequirement.DeviceAdmin, blocking = true),
        "scene.show" to accessibilityCapability(),
        "scene.gestures" to ActionCapability(CapabilityLevel.Supported, "Reads the scenes already stored on this device to list their gesture bindings; shows nothing and needs no permission."),
        "key.bindings" to ActionCapability(CapabilityLevel.Supported, "Reads the profiles already stored on this device to list what the physical keys are mapped to; shows nothing and needs no permission."),
        "call.place" to ActionCapability(CapabilityLevel.RequiresSetup, "Needs the Phone (CALL_PHONE) permission to dial directly; otherwise opens the dialer."),
        "brightness.auto" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires Write Settings special access.", CapabilityRequirement.WriteSettings, blocking = true),
        "setting.put" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires Write Settings special access; only the System namespace is writable without Shizuku.", CapabilityRequirement.WriteSettings, blocking = true),
        "system.set_locale" to ActionCapability(CapabilityLevel.RequiresSetup, "Requires Write Settings special access plus the adb-granted CHANGE_CONFIGURATION permission (pm grant … android.permission.CHANGE_CONFIGURATION).", CapabilityRequirement.WriteSettings, blocking = true),
        "dialog.input" to dialogCapability(),
        "dialog.list" to dialogCapability(),
        "dialog.text" to dialogCapability(),
        "dialog.info" to dialogCapability(),
        "dialog.busy" to dialogCapability(),
        "dialog.busy.hide" to dialogCapability(),
        "dialog.dismiss" to ActionCapability(CapabilityLevel.Supported, "Closes a dialog another task opened under a tag."),
        "dialog.transfer" to dialogCapability(),
        "dialog.transfer.update" to dialogCapability(),
        "dialog.transfer.hide" to dialogCapability(),
        "dialog.pickdir" to dialogCapability(),
        "shell.run" to ActionCapability(CapabilityLevel.RequiresSetup, "Needs Shizuku installed, started and granted — or, in root mode, root allowed to this app by the root manager and the switch “Allow tasks to run commands as root” on.", CapabilityRequirement.Shizuku, blocking = true),
        "shell.termux" to ActionCapability(CapabilityLevel.RequiresSetup, "Needs Termux, “Run commands in Termux environment” granted to this app, and allow-external-apps switched on in Termux."),
        // Switching which SIM carries data goes through ISub.setDefaultDataSubId, which needs
        // MODIFY_PHONE_STATE — held by shell, so Shizuku is the whole requirement.
        "sim.data.set" to ActionCapability(CapabilityLevel.RequiresSetup, "Switches the SIM that carries mobile data — requires Shizuku installed, started, and access granted to this app.", CapabilityRequirement.Shizuku, blocking = true),
        "sim.list" to ActionCapability(CapabilityLevel.Supported, "Reads the active SIM slots and which one carries data."),
        "sim.status" to ActionCapability(CapabilityLevel.RequiresSetup, "Needs the Phone (READ_PHONE_STATE) permission to read a SIM slot's service state and signal."),
        "ussd.run" to ActionCapability(CapabilityLevel.RequiresSetup, "Needs the Phone (CALL_PHONE) permission to send a USSD code from a SIM slot."),
        "package.install" to ActionCapability(CapabilityLevel.RequiresSetup, "Needs “Install unknown apps” allowed for this app. Silent on Android 12+ for an update of this app itself, and for another app from the second install on; otherwise the accessibility service presses the confirmation."),
        "workspace.import" to ActionCapability(CapabilityLevel.Supported, "Imports an RuleDeck bundle file into this workspace, overwriting same-name items in place."),
        "package.info" to ActionCapability(CapabilityLevel.Supported, "Reads which build of an installed app is on this phone."),
        "power.keep_awake" to ActionCapability(CapabilityLevel.Supported, "Keeps the CPU awake until this run ends, so its waits and time limits run in real time on a sleeping phone."),
        "task.alarm.set" to ActionCapability(CapabilityLevel.Supported, "Runs a task at one moment by an exact alarm of its own, which wakes a sleeping phone and survives a restart."),
        "task.alarm.cancel" to ActionCapability(CapabilityLevel.Supported, "Forgets a task alarm set under a key."),
        "workspace.list" to ActionCapability(CapabilityLevel.Supported, "Lists this workspace's projects, profiles or tasks as text."),
        "workspace.find" to ActionCapability(CapabilityLevel.Supported, "Finds the one task or profile a name means, given as name or name @ project."),
        "workspace.profile" to ActionCapability(CapabilityLevel.Supported, "Switches one of this app's profiles, given as name or name @ project, and reports the outcome."),
        "provider.call" to ActionCapability(CapabilityLevel.Supported, "Calls another app's content provider; that app decides whether to answer us."),
        "file.from_uri" to ActionCapability(CapabilityLevel.Supported, "Copies a content URI another app has lent us into a local file."),
        // Reads a fix through the framework LocationManager; the permission is the whole requirement.
        // This band refuses the RFCOMM channel outright until it is bonded, so the wording names
        // the pairing.
        "huawei.sync" to ActionCapability(CapabilityLevel.RequiresSetup, "Reads the HUAWEI Band 11 Pro's stored health history over Bluetooth Classic RFCOMM — the band must be paired first, and it needs the Nearby devices (Bluetooth) permission.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.find" to ActionCapability(CapabilityLevel.RequiresSetup, "Lists the HUAWEI watches and bands near this phone with their Bluetooth addresses, for setting up a new watch — needs the Nearby devices (Bluetooth) permission. It searches and reads the system's list of paired devices; it changes nothing.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.unpair" to ActionCapability(CapabilityLevel.RequiresSetup, "Forgets the HUAWEI band on this phone — clears our bind and the Bluetooth pairing. Needs the Nearby devices (Bluetooth) permission. Release the band on the band FIRST, or it deadlocks and only a factory reset recovers it.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.language" to ActionCapability(CapabilityLevel.RequiresSetup, "Sets the language and unit system shown on the paired HUAWEI band — needs the Nearby devices (Bluetooth) permission. It changes only what the band displays; no health data is read or written.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.files" to ActionCapability(CapabilityLevel.RequiresSetup, "Fetches the paired HUAWEI band's sleep and RR-interval files and writes them to disk — needs the Nearby devices (Bluetooth) permission. It reads the band and changes nothing on it.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.time" to ActionCapability(CapabilityLevel.RequiresSetup, "Moves the paired HUAWEI band's own clock — needs the Nearby devices (Bluetooth) permission. For looking at a watch face as it renders at another hour; the next connection restores the phone's time by itself.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.watchface" to ActionCapability(CapabilityLevel.RequiresSetup, "Installs a previously captured watch face on the paired HUAWEI band — needs the Nearby devices (Bluetooth) permission. It writes to the band, and the band verifies a digest before accepting.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.settings" to ActionCapability(CapabilityLevel.RequiresSetup, "Changes what the paired HUAWEI band records — continuous heart rate, SpO₂, truSleep and their alerts. Needs the Nearby devices (Bluetooth) permission.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.weather" to ActionCapability(CapabilityLevel.RequiresSetup, "Pushes weather to the paired HUAWEI band's display — needs the Nearby devices (Bluetooth) permission. It sends only what the task supplies; nothing is fetched from the network.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.gnss" to ActionCapability(CapabilityLevel.RequiresSetup, "Gives the paired HUAWEI band the satellite assistance data it cannot fetch itself, so a GPS fix takes seconds instead of minutes of cold search. Needs the Nearby devices (Bluetooth) permission. It serves files already on disk — it never fetches the URL the band asks for, which would make this app the band's general HTTP client.", CapabilityRequirement.Bluetooth, blocking = true),
        "claude.message" to ActionCapability(CapabilityLevel.RequiresSetup, "Sends a prompt to Anthropic's Claude and keeps the answer in a variable — needs an Anthropic API key, which the task supplies."),
        "gengoshima.capture" to ActionCapability(CapabilityLevel.RequiresSetup, "言語島 walk capture: records one spoken sentence per press pair (16 kHz WAV) for 白い熊 kxkb to transcribe and review — needs the Microphone permission.", CapabilityRequirement.Microphone, blocking = true),
        "gengoshima.board" to ActionCapability(CapabilityLevel.Supported, "Opens 言語島's board: every 言語島 task as a picture tile, drag-reorderable."),
        "gengoshima.inbox" to ActionCapability(CapabilityLevel.Supported, "Opens 言語島's 未分類 page: sentences handed in by kxkb, each with Claude's proposed island, filed with one tap."),
        "gengoshima.entry" to ActionCapability(CapabilityLevel.Supported, "Opens 言語島's sentence entry: write English sentences into topic islands; its 「訳して音声を作る」 button starts their translation and voicing."),
        "gengoshima.generate" to ActionCapability(CapabilityLevel.RequiresSetup, "Translates 言語島's new sentences with Claude and has 白い熊 音声 voice them into OGG files — needs an Anthropic API key and 白い熊 音声 installed."),
        "gengoshima.anki_sync" to ActionCapability(CapabilityLevel.RequiresSetup, "Runs 言語島's generation and then sends every sentence to 白い熊 暗記, deleting 言語島 notes no sentence owns — needs 白い熊 暗記 installed."),
        "gengoshima.anki_adopt" to ActionCapability(CapabilityLevel.RequiresSetup, "Takes the Language Islands notes in 白い熊 暗記 into 言語島 once, voices them afresh and hands them back adopted — needs 白い熊 暗記, an Anthropic API key and 白い熊 音声."),
        "gengoshima.listen" to ActionCapability(CapabilityLevel.Supported, "Opens 言語島's player: islands played sentence by sentence (Listen, Shadow, Recall), furigana on screen, a tapped word looked up in 白い熊の辞書."),
        "gengoshima.import" to ActionCapability(CapabilityLevel.Supported, "Opens 言語島's import window: a pasted 「言語島 取込」 text of terms, examples and sentences is previewed, filed into its islands and handed to the usual run."),
        "gengoshima.vocab" to ActionCapability(CapabilityLevel.Supported, "Opens 言語島's vocabulary reference: 白い熊's own terms by island, in both directions, searchable, each with its example sentences and 白い熊の辞書's entry."),
        "org.inbox" to ActionCapability(CapabilityLevel.RequiresSetup, "Opens 受信箱, the inbox of the Org file, in this app's own window: entries listed, memos played, headings and texts edited, entries deleted. Every change is made by 白い熊 GNU Emacs, which must be installed; a memo plays in 白い熊 MPV 拡張."),
        "notify.history" to ActionCapability(CapabilityLevel.Supported, "Opens the notification history: the notifications that arrived, newest first. Recording them needs notification-access (listener) permission."),
        "notify.history.find" to ActionCapability(CapabilityLevel.Supported, "Looks up the history's row of a notification that is still in the panel."),
        "notify.history.record" to ActionCapability(CapabilityLevel.Supported, "Writes one arrival into the notification history. The event that starts the task needs notification-access (listener) permission."),
        "notify.history.update" to ActionCapability(CapabilityLevel.Supported, "Brings a row of the notification history up to date with a re-post."),
        "notify.history.mark" to ActionCapability(CapabilityLevel.Supported, "Marks a row of the notification history as opened or dismissed."),
        "notify.history.config" to ActionCapability(CapabilityLevel.Supported, "Hands the notification history its settings: the monitor, the days kept, the font of the icon's number, the tasks its window runs."),
        "notify.history.clear" to ActionCapability(CapabilityLevel.Supported, "Deletes rows of the notification history: all, one app's, or one channel's."),
        "gengoshima.stats" to ActionCapability(CapabilityLevel.Supported, "Opens 言語島's statistics: the listening calendar, time of day, per-island progress and which islands are due."),
        "gengoshima.islands" to ActionCapability(CapabilityLevel.Supported, "Opens 言語島's island editor: reorder, move and delete sentences, edit their English or Japanese, set a word's reading."),
        "onse.render" to ActionCapability(CapabilityLevel.RequiresSetup, "Has 白い熊 音声 voice Japanese sentences into OGG files at the paths given — needs 白い熊 音声 installed with All-Files access, and Shizuku so it may start its render service from the background."),
        "huawei.almanacwatch" to ActionCapability(CapabilityLevel.Supported, "Asks the Galileo almanac's publisher, every half hour in the background, whether something newer than the file a set was built on has appeared — and posts a notification when it has. It reads one small public file per check, touches no device, and stops by itself after a day."),
        "huawei.pgnss" to ActionCapability(CapabilityLevel.Supported, "Builds the band's 72-hour predicted-ephemeris set on the phone from free public orbit products, and writes it into the directory the GNSS action serves from. It downloads about 25 MB every run — there is deliberately no cache, because a kept orbit product is a wrong one a day later — and then spends several minutes of every core on the fit. It touches no device and reads nothing personal."),
        "ui.click" to ActionCapability(CapabilityLevel.RequiresSetup, "Presses a control in another app by the words written on it, using the accessibility service. It reads the on-screen labels of whatever app is in front — which is what makes it work over the lock screen, where a screenshot comes back blank.", CapabilityRequirement.Accessibility, blocking = true),
        "ui.find" to ActionCapability(CapabilityLevel.RequiresSetup, "Tells where a control or a window of another app is on screen, using the accessibility service. It reads the on-screen labels of whatever is shown and presses nothing.", CapabilityRequirement.Accessibility),
        "screen.context" to ActionCapability(CapabilityLevel.RequiresSetup, "Asks the app in front which page, article or place in a book it shows, and for the words on the screen. Only apps with a door for it answer; which app is in front is known from the accessibility service. The answer stays in this app's cache for a day.", CapabilityRequirement.Accessibility),
        "image.enrich" to ActionCapability(CapabilityLevel.Supported, "Writes link and title into a screenshot, makes it smaller and files it; everything happens on the phone. Needs access to all files."),
        "shot.pills" to ActionCapability(CapabilityLevel.RequiresSetup, "Shows buttons beside the system's screenshot thumbnail. Where that is, and when it goes, is known from the accessibility service.", CapabilityRequirement.Accessibility),
        "shot.highlight" to ActionCapability(CapabilityLevel.Supported, "Opens a window over a screenshot in which text is marked and a pen draws, then files the picture. Everything happens on the phone, unless you hand the picture to the sending task."),
        "shot.page" to ActionCapability(CapabilityLevel.Supported, "Has the browser in the screenshot draw its whole page, and files that picture in place of the screenshot. Only 白い熊 火狐 can do it. It loads the page's remaining images, and otherwise everything happens on the phone. Needs access to all files."),
        "ui.type" to ActionCapability(CapabilityLevel.RequiresSetup, "Puts text into a text field of the app in front — a search box — using the accessibility service. Types Japanese too, which the shell's key input cannot.", CapabilityRequirement.Accessibility, blocking = true),
        "huawei.workouts" to ActionCapability(CapabilityLevel.RequiresSetup, "Reads the walks the band recorded and downloads their GPS tracks, writing a .gpx and the raw file to a directory — needs the Nearby devices (Bluetooth) permission. It reads from the band only; nothing is sent anywhere.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.probe" to ActionCapability(CapabilityLevel.RequiresSetup, "Asks the paired HUAWEI band which services and commands it supports, and writes the answer to a file. The census and the known count queries only read; the optional unknown-command sweep may set something on the band and is off by default. Needs the Nearby devices (Bluetooth) permission.", CapabilityRequirement.Bluetooth, blocking = true),
        "huawei.charts" to ActionCapability(CapabilityLevel.Supported, "Opens the 健康（Huawei） window on data already stored on this device. Needs no permission.", blocking = false),
        "huawei.board" to ActionCapability(CapabilityLevel.Supported, "Opens 健康 -- [727], the board every other band window is reached from. Needs no permission.", blocking = false),
        "huawei.pair" to ActionCapability(CapabilityLevel.RequiresSetup, "Pairs the HUAWEI Band 11 Pro with this phone and provisions it — needs the Nearby devices (Bluetooth) permission, and two confirmations that cannot be automated: one on the band, one on the phone.", CapabilityRequirement.Bluetooth, blocking = true),
        "location.get" to ActionCapability(CapabilityLevel.RequiresSetup, "Reads the device's position into variables — needs the Location permission.", CapabilityRequirement.Location, blocking = true),
        // Upstream 0.2.88. Android returns the last cached scan whether or not a fresh one was
        // accepted, so the permission is the whole gate the user can act on.
        "wifi.scan" to ActionCapability(CapabilityLevel.RequiresSetup, "Lists nearby access points into variables — needs Location, and Nearby Wi-Fi devices on Android 13+. Android rate-limits scans, so the result may be a cached one.", CapabilityRequirement.Location, blocking = true),
        // Upstream 0.2.88. Writes a secure setting through the Shizuku transport and reads it
        // back, because plenty of OEM builds accept the write and ignore it.
        "aod.set" to ActionCapability(CapabilityLevel.RequiresSetup, "Always-on display is a protected secure setting — requires Shizuku, and not every build honours it.", CapabilityRequirement.Shizuku, blocking = true),
        // Pins its own network and transfers over it; no special access beyond the declared
        // CHANGE_NETWORK_STATE, and it never changes the system's default route.
        "ssh.tunnel.open" to ActionCapability(CapabilityLevel.Supported, "Opens a reverse ssh tunnel to a computer and keeps it open; the computer must have this phone's tunnel key in its authorized keys."),
        "ssh.tunnel.close" to ActionCapability(CapabilityLevel.Supported, "Closes the reverse ssh tunnel; it stays closed until it is opened again."),
        "ssh.tunnel.kick" to ActionCapability(CapabilityLevel.Supported, "Makes the reverse ssh tunnel dial again at once."),
        "ssh.tunnel.status" to ActionCapability(CapabilityLevel.Supported, "Reads the state of the reverse ssh tunnel."),
        "ssh.tunnel.key" to ActionCapability(CapabilityLevel.Supported, "Reads this phone's public tunnel key."),
        "ssh.tunnel.sessions" to ActionCapability(CapabilityLevel.Supported, "Reads the notes of what came through the reverse ssh tunnel."),
        "net.speedtest.cancel" to ActionCapability(CapabilityLevel.Supported, "Aborts a running speed test immediately."),
        "net.speedtest" to ActionCapability(CapabilityLevel.Supported, "Measures download/upload throughput over a chosen transport (mobile or WiFi), time-boxed and byte-capped."),
        "audio.memo.start" to ActionCapability(CapabilityLevel.RequiresSetup, "Records a voice memo (16 kHz WAV) — needs the Microphone (RECORD_AUDIO) permission.", CapabilityRequirement.Microphone, blocking = true),
        "audio.record.start" to ActionCapability(CapabilityLevel.RequiresSetup, "Records the microphone — needs the Microphone (RECORD_AUDIO) permission.", CapabilityRequirement.Microphone, blocking = true),
        "macrodroid.unsupported" to ActionCapability(CapabilityLevel.Unsupported, "Imported MacroDroid action could not be mapped to a supported 白い熊 自由作業盤 action."),
    )

    /**
     * An action's capability. Only ~60 actions need an explicit entry; the rest are ordinary and
     * default to [supported] — but ONLY if this app actually ships them.
     *
     * An id the app has never heard of fails **closed**. It reaches here from an imported bundle
     * written by a newer build or another app, or from a typo, and answering "Ready" for it meant the
     * editor offered it and the import review waved it through. [AutomationSensitivityRegistry.isKnown]
     * is the oracle rather than the metadata registry, because it is a static set with no
     * registration-order hazard: a capability query before `registerActionMetadata()` must not turn
     * every action unsupported.
     */
    fun get(actionId: String): ActionCapability = resolveDeclared(actionId)

    /**
     * The same resolution, reachable from an [com.sysadmindoc.ruledeck.core.actions.ActionDefinition]'s default
     * capability lambda. Upstream routes every capability query through the catalogue; the fork keeps
     * the fail-closed table above as the single answer, so both entry points land here.
     */
    internal fun resolveDeclared(actionId: String): ActionCapability = capabilities[actionId]
        ?: if (AutomationSensitivityRegistry.isKnown(actionId)) supported else unknownAction

    private val unknownAction = ActionCapability(
        CapabilityLevel.Unsupported,
        "This build does not know this action — it may come from a newer version. Re-export the bundle " +
            "from a build that has it, or remove the action.",
    )

    private fun bluetoothCapability(): ActionCapability =
        if (android.os.Build.VERSION.SDK_INT >= 33) {
            ActionCapability(CapabilityLevel.Unsupported, "Android 13+ blocks direct Bluetooth enable/disable for normal apps.")
        } else {
            // The fork's registry classifies by CapabilityRequirement, not by upstream's label
            // resource, and it does not classify wol/app.archive at all — so upstream's two new
            // helpers alongside this one are deliberately not taken here.
            ActionCapability(CapabilityLevel.RequiresSetup, "Requires Bluetooth permission.")
        }

    private fun smsCapability(): ActionCapability =
        if (BuildConfig.SMS_ACTION_AVAILABLE) {
            ActionCapability(CapabilityLevel.RequiresSetup, "Requires SMS permission; Play builds omit SMS actions for policy compliance.")
        } else {
            ActionCapability(CapabilityLevel.Unsupported, "SMS action is unavailable in this distribution because SMS and phone-state permissions are omitted for Play policy compliance.")
        }

    internal fun hotspotCapabilityForSdk(sdkInt: Int): ActionCapability =
        if (sdkInt < WifiHotspotPolicy.MIN_SDK) {
            ActionCapability(CapabilityLevel.Unsupported, "The Wi-Fi hotspot action needs Android 11 or newer.")
        } else {
            shizukuCapability("Wi-Fi hotspot")
        }

    // Android 17+ restricts these to "app visible, or a while-in-use eligible foreground service, or the
    // alarm stream with exact-alarm access" — a CONDITION, not an impossibility, and this fork ships the
    // eligible foreground service plus the runtime check (AudioRuntimeEligibility) that enforces it.
    // Unsupported would make them un-addable even though they work; setup-gated is the honest level.
    internal fun audioOutputCapabilityForSdk(sdkInt: Int, reason: String): ActionCapability =
        if (AndroidAudioHardening.isRestricted(sdkInt)) {
            ActionCapability(CapabilityLevel.RequiresSetup, AndroidAudioHardening.outputCapabilityReason(reason))
        } else {
            ActionCapability(CapabilityLevel.Supported, reason)
        }

    private fun shizukuCapability(feature: String): ActionCapability =
        ActionCapability(CapabilityLevel.RequiresSetup, "$feature runs through Shizuku — install and start Shizuku, then grant this app access.", CapabilityRequirement.Shizuku, blocking = true)

    private fun dialogCapability(): ActionCapability =
        ActionCapability(CapabilityLevel.RequiresSetup, "Shows over other apps; from a background trigger it needs the \"display over other apps\" permission. Always works when run from the app.", CapabilityRequirement.Overlay)

    private fun accessibilityCapability(): ActionCapability =
        ActionCapability(CapabilityLevel.RequiresSetup, "Enable the 白い熊 自由作業盤 accessibility service in Android settings.", CapabilityRequirement.Accessibility, blocking = true)

    internal fun mediaKeyCapabilityForSdk(sdkInt: Int, reason: String): ActionCapability =
        if (AndroidAudioHardening.isRestricted(sdkInt)) {
            ActionCapability(CapabilityLevel.RequiresSetup, AndroidAudioHardening.mediaKeyCapabilityReason(reason))
        } else {
            ActionCapability(CapabilityLevel.Supported, reason)
        }

    internal fun volumeCapabilityForSdk(sdkInt: Int, reason: String): ActionCapability =
        if (AndroidAudioHardening.isRestricted(sdkInt)) {
            ActionCapability(CapabilityLevel.RequiresSetup, AndroidAudioHardening.volumeCapabilityReason(reason))
        } else {
            ActionCapability(CapabilityLevel.RequiresSetup, reason)
        }

    private fun audioOutputCapability(reason: String): ActionCapability =
        audioOutputCapabilityForSdk(android.os.Build.VERSION.SDK_INT, reason)

    private fun mediaKeyCapability(reason: String): ActionCapability =
        mediaKeyCapabilityForSdk(android.os.Build.VERSION.SDK_INT, reason)

    private fun volumeCapability(reason: String): ActionCapability =
        volumeCapabilityForSdk(android.os.Build.VERSION.SDK_INT, reason)

    private fun elevatedUnsupported(actionId: String, reason: String): ActionCapability =
        if (ShizukuPowerBackend.isReady()) {
            ActionCapability(CapabilityLevel.RequiresSetup, "$reason Shizuku elevated mode is active.")
        } else {
            ActionCapability(
                CapabilityLevel.Unsupported,
                "$reason ${ShizukuPowerBackend.hintForAction(actionId)?.message ?: "Optional elevated backend is not active."}",
            )
        }
}
