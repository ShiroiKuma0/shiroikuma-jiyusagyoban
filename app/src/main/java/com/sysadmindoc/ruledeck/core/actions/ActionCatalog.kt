package com.sysadmindoc.ruledeck.core.actions

import com.opentasker.core.actions.TemporaryStateAction
import com.opentasker.core.actions.AppArchiveAction
import com.opentasker.core.actions.AppUnarchiveAction
import com.opentasker.core.actions.PackageInfoAction
import com.opentasker.core.actions.PackageInstallAction
import com.opentasker.core.actions.WorkspaceImportAction
import com.sysadmindoc.ruledeck.core.capabilities.ActionCapability
import com.sysadmindoc.ruledeck.core.capabilities.ActionCapabilityRegistry
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.standby.KanjiClockAction
import com.sysadmindoc.ruledeck.standby.StandbyConfigAction
import com.sysadmindoc.ruledeck.standby.StandbyHideAction
import com.sysadmindoc.ruledeck.standby.StandbyShowAction
import com.sysadmindoc.ruledeck.core.engine.ActionRetrySafety
import com.sysadmindoc.ruledeck.core.tunnel.TunnelCloseAction
import com.sysadmindoc.ruledeck.core.tunnel.TunnelKeyAction
import com.sysadmindoc.ruledeck.core.tunnel.TunnelKickAction
import com.sysadmindoc.ruledeck.core.tunnel.TunnelOpenAction
import com.sysadmindoc.ruledeck.core.tunnel.TunnelSessionsAction
import com.sysadmindoc.ruledeck.core.tunnel.TunnelStatusAction

typealias DeclaredAction = com.sysadmindoc.ruledeck.core.engine.DeclaredAction

/**
 * The single runtime catalogue for built-in actions.
 *
 * Each entry owns the stable action identity, runtime category, retry contract, implementation
 * factory, and capability resolver. UI metadata is registered against the same identity and is
 * exposed through [ActionDefinition.metadata], so the runtime, editor, capability, and release
 * count surfaces can no longer invent independent action lists.
 */
class ActionDefinition(
    val id: String,
    val category: ActionCategory,
    val retrySafety: ActionRetrySafety,
    val factory: () -> Action,
    val capability: () -> ActionCapability = { ActionCapabilityRegistry.resolveDeclared(id) },
) {
    private var boundMetadata: ActionMetadata? = null

    val metadata: ActionMetadata
        get() = requireNotNull(boundMetadata) {
            "No UI metadata declared for action $id"
        }

    internal fun bindMetadata(metadata: ActionMetadata) {
        require(metadata.id == id) {
            "Metadata id ${metadata.id} does not match action declaration $id"
        }
        boundMetadata = metadata
    }

    internal fun metadataOrNull(): ActionMetadata? = boundMetadata
}

object ActionCatalog {
    val all: List<ActionDefinition> = listOf(
        define("notify.show", ActionCategory.NOTIFICATION, ActionRetrySafety.NEVER, ::NotifyAction),
        define("notify.cancel", ActionCategory.NOTIFICATION, ActionRetrySafety.IDEMPOTENT, ::NotifyCancelAction),
        define("notify.progress", ActionCategory.NOTIFICATION, ActionRetrySafety.NEVER, ::ProgressNotificationAction),
        define("var.set", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::SetVariableAction),
        define("var.set_multiple", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::SetMultipleVariablesAction),
        define("var.persist", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::PersistVariableAction),
        define("clipboard.get", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::GetClipboardAction),
        define("clipboard.set", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::SetClipboardAction),
        define("contacts.lookup", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::ContactsLookupAction),
        // NEVER: a retry would add the same event twice.
        define("calendar.event.add", ActionCategory.APP, ActionRetrySafety.NEVER, ::CalendarEventAddAction),
        // IDEMPOTENT: it only reads the calendar, and a retry reads it again.
        define("calendar.event.query", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::CalendarEventQueryAction),
        define("data.read", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::DataReadAction),
        define("datetime.format", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::DateTimeFormatAction),
        define("datetime.parse", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::DateTimeParseAction),
        define("datetime.add", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::DateTimeAddAction),
        define("text.match", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::TextMatchAction),
        define("text.replace", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::TextReplaceAction),
        define("text.split", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::TextSplitAction),
        define("text.join", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::TextJoinAction),
        define("text.substring", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::TextSubstringAction),
        define("text.length", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::TextLengthAction),
        // Split and Join can unset their source, and Push and Pop move elements, so a retry
        // doesn't repeat the first try. Clearing twice clears the same elements.
        // IDEMPOTENT: a retry works the same day out again. Without coordinates it asks for a fix,
        // which only reads.
        define("sun.times", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::SunTimesAction),
        // FORK: upstream's own Get Location (6f3a541c, LocationGetAction — args mode/accuracy/timeout/var,
        // writing %location_lat …) is NOT defined here. The id `location.get` has been the fork's
        // GetLocationAction since before upstream had one (prefix/max_age_ms/timeout_ms, writing
        // <prefix>Lat …), and 白い熊's tasks are written against that one; it is defined further down.
        define("tts.speak", ActionCategory.NOTIFICATION, ActionRetrySafety.NEVER, ::SayAction),
        define("flow.wait", ActionCategory.FLOW, ActionRetrySafety.NEVER, ::WaitAction),
        // NEVER, not IDEMPOTENT: "toggle" reads the profile again, so a retry flips it back.
        define("profile.set", ActionCategory.FLOW, ActionRetrySafety.NEVER, ::ProfileStatusAction),
        define("intent.launch", ActionCategory.APP, ActionRetrySafety.NEVER, ::LaunchIntentAction),
        define("wifi.toggle", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::WiFiToggleAction),
        // IDEMPOTENT: it only reads. Retrying re-reads the same cache and rewrites the same
        // variables, and the platform decides whether a fresh scan happens either way.
        define("wifi.scan", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::WifiScanAction),
        define("wifi.bands", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::WifiBandsAction),
        define("bluetooth.toggle", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::BluetoothToggleAction),
        define("bluetooth.audio", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::BluetoothAudioAction),
        define("brightness.set", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::BrightnessAction),
        define("volume.set", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::VolumeAction),
        define("airplane.toggle", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::AirplaneModeAction),
        define("mobile.toggle", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::MobileDataAction),
        define("hotspot.toggle", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::WifiHotspotAction),
        // NEVER, not IDEMPOTENT: "toggle" recomputes from the live value, so a retry flips back.
        define("aod.set", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::AlwaysOnDisplayAction),
        define("screen.timeout", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::ScreenTimeoutAction),
        // IDEMPOTENT: the same name and value written twice leaves the same setting. The toggle
        // value is the exception, NEVER through SettingsWriteAction.retrySafetyFor.
        define("settings.write", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::SettingsWriteAction),
        define("settings.read", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::SettingsReadAction),
        define("dnd.set", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::DoNotDisturbAction),
        define("zen.rule.set", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::ZenRuleSetAction),
        define("zen.rule.clear", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::ZenRuleClearAction),
        define("ringer.set", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::RingerModeAction),
        define("torch.set", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::TorchAction),
        define("tile.set", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::TileStateAction),
        define("state.temporary", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::TemporaryStateAction),
        define("app.launch", ActionCategory.APP, ActionRetrySafety.NEVER, ::LaunchAppAction),
        define("app.archive", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::AppArchiveAction),
        define("app.unarchive", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::AppUnarchiveAction),
        define("shortcut.publish", ActionCategory.APP, ActionRetrySafety.NEVER, ::ShortcutPublishAction),
        define("plugin.locale.fire", ActionCategory.APP, ActionRetrySafety.NEVER, ::LocalePluginSettingAction),
        define("plugin.locale.query", ActionCategory.PLUGIN, ActionRetrySafety.IDEMPOTENT, ::LocalePluginConditionQueryAction),
        define("app.kill", ActionCategory.APP, ActionRetrySafety.NEVER, ::KillAppAction),
        define("home.go", ActionCategory.APP, ActionRetrySafety.NEVER, ::GoHomeAction),
        define("url.open", ActionCategory.APP, ActionRetrySafety.NEVER, ::OpenUrlAction),
        define("sms.send", ActionCategory.APP, ActionRetrySafety.NEVER, ::SendSmsAction),
        define("screenshot.take", ActionCategory.APP, ActionRetrySafety.NEVER, ::ScreenshotAction),
        define("file.read", ActionCategory.FILE, ActionRetrySafety.IDEMPOTENT, ::ReadFileAction),
        define("file.write", ActionCategory.FILE, ActionRetrySafety.IDEMPOTENT, ::WriteFileAction),
        define("file.append", ActionCategory.FILE, ActionRetrySafety.NEVER, ::AppendFileAction),
        define("file.delete", ActionCategory.FILE, ActionRetrySafety.IDEMPOTENT, ::DeleteFileAction),
        define("file.list", ActionCategory.FILE, ActionRetrySafety.IDEMPOTENT, ::ListFilesAction),
        define("http.request", ActionCategory.NET, ActionRetrySafety.NEVER, ::HttpRequestAction),
        define("http.get", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::HttpGetAction),
        define("http.post", ActionCategory.NET, ActionRetrySafety.NEVER, ::HttpPostAction),
        define("ime.info", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::ImeInfoAction),
        define("ime.set", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::SetImeAction),
        define("integration.home_assistant.webhook", ActionCategory.NET, ActionRetrySafety.NEVER, ::HomeAssistantWebhookAction),
        define("mqtt.publish", ActionCategory.NET, ActionRetrySafety.NEVER, ::MqttPublishAction),
        define("ping", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::PingAction),
        define("download", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::DownloadAction),
        define("wol", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::WakeOnLanAction),
        define("sound.play", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::PlaySoundAction),
        define("sound.beep", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::BeepAction),
        define("sound.stop", ActionCategory.MEDIA, ActionRetrySafety.IDEMPOTENT, ::StopSoundAction),
        define("sound.pause", ActionCategory.MEDIA, ActionRetrySafety.IDEMPOTENT, ::PauseSoundAction),
        define("track.next", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::NextTrackAction),
        define("track.previous", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::PreviousTrackAction),
        define("sound.resume", ActionCategory.MEDIA, ActionRetrySafety.IDEMPOTENT, ::ResumeSoundAction),
        define("sound.toggle", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::TogglePlaybackAction),
        define("track.rewind", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::RewindTrackAction),
        define("track.fastforward", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::FastForwardTrackAction),
        define("media.mute", ActionCategory.MEDIA, ActionRetrySafety.IDEMPOTENT, ::MuteAction),
        define("vibrate", ActionCategory.NOTIFICATION, ActionRetrySafety.NEVER, ::VibrateAction),
        define("reboot", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::RebootAction),
        define("lock", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::LockDeviceAction),
        define("screen.off", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::ScreenOffAction),
        define("wake", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::WakeAction),
        define("log", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::LogAction),
        define("vpn.tunnel", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::VpnTunnelAction),
        define("script.termux.run", ActionCategory.PLUGIN, ActionRetrySafety.NEVER, ::TermuxScriptAction),
        define("script.shizuku.run", ActionCategory.PLUGIN, ActionRetrySafety.NEVER, ::ShizukuScriptAction),
        define("macrodroid.unsupported", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::MacroDroidUnsupportedAction),

        // ── Fork actions (白い熊 自由作業盤) ─────────────────────────────────────────────────
        // Declared here for the same reason upstream's are: the catalogue is the single source
        // for the runtime factory, the editor metadata binding, retry safety and the release
        // action count. Retry safety is read conservatively — IDEMPOTENT only where repeating the
        // action converges on the same state (a read, or a write that sets rather than accumulates);
        // anything that sends, appends, opens a window, or asks the user is NEVER.
        define("notify.dismiss", ActionCategory.NOTIFICATION, ActionRetrySafety.IDEMPOTENT, ::NotifyDismissAction),
        define("notify.open", ActionCategory.NOTIFICATION, ActionRetrySafety.NEVER, ::NotifyOpenAction),
        define("notify.history", ActionCategory.NOTIFICATION, ActionRetrySafety.IDEMPOTENT, ::NotifyHistoryAction),
        define("notify.history.find", ActionCategory.NOTIFICATION, ActionRetrySafety.IDEMPOTENT, ::NotifyHistoryFindAction),
        define("notify.history.record", ActionCategory.NOTIFICATION, ActionRetrySafety.NEVER, ::NotifyHistoryRecordAction),
        define("notify.history.update", ActionCategory.NOTIFICATION, ActionRetrySafety.IDEMPOTENT, ::NotifyHistoryUpdateAction),
        define("notify.history.mark", ActionCategory.NOTIFICATION, ActionRetrySafety.IDEMPOTENT, ::NotifyHistoryMarkAction),
        define("notify.history.config", ActionCategory.NOTIFICATION, ActionRetrySafety.IDEMPOTENT, ::NotifyHistoryConfigAction),
        define("notify.history.clear", ActionCategory.NOTIFICATION, ActionRetrySafety.NEVER, ::NotifyHistoryClearAction),
        define("intent.send", ActionCategory.APP, ActionRetrySafety.NEVER, ::SendIntentAction),
        define("volume.get", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::VolumeGetAction),
        define("state.get", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::StateGetAction),
        define("system.get_locale", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::GetLocaleAction),
        define("system.set_locale", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::SetLocaleAction),
        define("app.freeze", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::FreezeAppAction),
        define("app.unfreeze", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::UnfreezeAppAction),
        define("app.frozen", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::AppFrozenAction),
        define("bubble.flash_add", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::FlashBubbleAddAction),
        define("bubble.flash_remove", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::FlashBubbleRemoveAction),
        define("bubble.flash_clear", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::FlashBubbleClearAction),
        define("bubble.flashkill_show", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::FlashKillIconShowAction),
        define("bubble.flashkill_hide", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::FlashKillIconHideAction),
        // NEVER for the add: re-running it after a partial failure would re-queue a bubble 白い熊 may
        // have just dismissed. The other two are idempotent — removing what is not there is a no-op.
        define("bubble.freeze_add", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::FreezeBubbleAddAction),
        define("bubble.freeze_remove", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::FreezeBubbleRemoveAction),
        define("bubble.freeze_clear", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::FreezeBubbleClearAction),
        define("tasks.launchers", ActionCategory.APP, ActionRetrySafety.NEVER, ::MakeLauncherTasksAction),
        define("tasks.freezebubbles", ActionCategory.APP, ActionRetrySafety.NEVER, ::PickFreezeBubblesAction),
        define("tasks.copyshortcut", ActionCategory.APP, ActionRetrySafety.NEVER, ::CopyLauncherShortcutAction),
        define("share.relays", ActionCategory.APP, ActionRetrySafety.NEVER, ::GenerateShareRelaysAction),
        define("task.editaction", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::EditActionAction),
        define("task.addaction", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::AddActionAction),
        define("task.exists", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::TaskExistsAction),
        define("tasks.sort", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::SortGroupTasksAction),
        define("app.previous", ActionCategory.APP, ActionRetrySafety.NEVER, ::PreviousAppAction),
        define("app.next", ActionCategory.APP, ActionRetrySafety.NEVER, ::NextAppAction),
        define("window.mode", ActionCategory.APP, ActionRetrySafety.NEVER, ::WindowModeAction),
        define("app.pick", ActionCategory.APP, ActionRetrySafety.NEVER, ::PickAppDialogAction),
        define("app.pickmulti", ActionCategory.APP, ActionRetrySafety.NEVER, ::PickAppsToVariableAction),
        define("apps.list", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::ListAppsAction),
        define("media.playpause", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::TogglePlayPauseAction),
        define("audio.record.start", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::AudioRecordStartAction),
        define("audio.record.stop", ActionCategory.MEDIA, ActionRetrySafety.IDEMPOTENT, ::AudioRecordStopAction),
        define("audio.memo.start", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::AudioMemoStartAction),
        define("audio.memo.stop", ActionCategory.MEDIA, ActionRetrySafety.IDEMPOTENT, ::AudioMemoStopAction),
        define("audio.memo.cancel", ActionCategory.MEDIA, ActionRetrySafety.IDEMPOTENT, ::AudioMemoCancelAction),
        define("audio.memo.mark_done", ActionCategory.MEDIA, ActionRetrySafety.IDEMPOTENT, ::AudioMemoMarkDoneAction),
        define("power.off", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::PowerOffAction),
        define("var.clear", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::ClearVariableAction),
        define("var.split", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::SplitVariableAction),
        define("var.join", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::JoinVariableAction),
        define("var.replace", ActionCategory.VARIABLE, ActionRetrySafety.NEVER, ::SearchReplaceVariableAction),
        define("var.convert", ActionCategory.VARIABLE, ActionRetrySafety.NEVER, ::ConvertVariableAction),
        define("var.add", ActionCategory.VARIABLE, ActionRetrySafety.NEVER, ::AddVariableAction),
        define("datetime", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::DateTimeAction),
        define("array.set", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::ArraySetAction),
        define("array.push", ActionCategory.VARIABLE, ActionRetrySafety.NEVER, ::ForkArrayPushAction),
        define("array.pop", ActionCategory.VARIABLE, ActionRetrySafety.NEVER, ::ForkArrayPopAction),
        define("array.clear", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::ForkArrayClearAction),
        define("array.process", ActionCategory.VARIABLE, ActionRetrySafety.NEVER, ::ForkArrayProcessAction),
        define("array.merge", ActionCategory.VARIABLE, ActionRetrySafety.NEVER, ::ArrayMergeAction),
        define("file.move", ActionCategory.FILE, ActionRetrySafety.NEVER, ::MoveFileAction),
        define("file.mkdir", ActionCategory.FILE, ActionRetrySafety.IDEMPOTENT, ::MakeDirectoryAction),
        define("file.open", ActionCategory.FILE, ActionRetrySafety.NEVER, ::OpenFileAction),
        define("flash", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::FlashAction),
        define("flow.comment", ActionCategory.FLOW, ActionRetrySafety.IDEMPOTENT, ::CommentAction),
        define("email.compose", ActionCategory.APP, ActionRetrySafety.NEVER, ::ComposeEmailAction),
        define("wallpaper.set", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::SetWallpaperAction),
        define("wallpaper.live", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::SetLiveWallpaperAction),
        define("wifi.settings", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::WifiSettingsAction),
        define("ime.pick", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::ImePickerAction),
        define("nav.back", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::NavBackAction),
        define("nav.recents", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::NavRecentsAction),
        define("nav.screenshot", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::TakeScreenshotAction),
        define("nav.power", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::PowerDialogAction),
        define("panel.notifications", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::NotificationsPanelAction),
        define("panel.quicksettings", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::QuickSettingsPanelAction),
        define("screen.lock", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::LockScreenAction),
        define("screen.lockdown", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::LockdownAction),
        define("call.place", ActionCategory.APP, ActionRetrySafety.NEVER, ::PlaceCallAction),
        define("brightness.auto", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::AutoBrightnessAction),
        define("profile.toggle", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::ToggleProfileAction),
        define("setting.get", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::GetSettingAction),
        define("setting.put", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::PutSettingAction),
        define("dialog.input", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::InputDialogAction),
        define("dialog.list", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::ListDialogAction),
        define("dialog.dismiss", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::DismissDialogAction),
        define("dialog.pickmulti", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::PickListToVariableAction),
        define("dialog.form", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::FormDialogAction),
        define("dialog.text", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::TextDialogAction),
        define("dialog.info", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::InfoDialogAction),
        define("dialog.busy", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::BusyDialogShowAction),
        define("dialog.busy.hide", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::BusyDialogHideAction),
        define("dialog.transfer", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::TransferDialogShowAction),
        define("dialog.transfer.update", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::TransferDialogUpdateAction),
        define("dialog.transfer.hide", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::TransferDialogHideAction),
        define("dialog.pickdir", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::PickDirectoryAction),
        define("project.export", ActionCategory.APP, ActionRetrySafety.NEVER, ::ProjectExportAction),
        define("package.install", ActionCategory.APP, ActionRetrySafety.NEVER, ::PackageInstallAction),
        define("package.info", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::PackageInfoAction),
        define("power.keep_awake", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::KeepAwakeAction),
        define("task.alarm.set", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::TaskAlarmSetAction),
        define("task.alarm.cancel", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::TaskAlarmCancelAction),
        define("workspace.import", ActionCategory.APP, ActionRetrySafety.NEVER, ::WorkspaceImportAction),
        define("workspace.list", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::WorkspaceListAction),
        define("workspace.find", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::WorkspaceFindAction),
        define("workspace.profile", ActionCategory.APP, ActionRetrySafety.NEVER, ::WorkspaceProfileAction),
        define("image.badge", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::BadgeImageAction),
        define("scene.gestures", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::SceneGesturesAction),
        define("key.bindings", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::KeyBindingsAction),
        define("shell.run", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::ShellRunAction),
        define("shell.termux", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::TermuxShellAction),
        define("ssh.tunnel.open", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::TunnelOpenAction),
        define("ssh.tunnel.close", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::TunnelCloseAction),
        define("ssh.tunnel.kick", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::TunnelKickAction),
        define("ssh.tunnel.status", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::TunnelStatusAction),
        define("ssh.tunnel.key", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::TunnelKeyAction),
        define("ssh.tunnel.sessions", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::TunnelSessionsAction),
        define("net.speedtest", ActionCategory.NET, ActionRetrySafety.NEVER, ::SpeedTestAction),
        define("net.speedtest.cancel", ActionCategory.NET, ActionRetrySafety.IDEMPOTENT, ::CancelSpeedTestAction),
        define("sim.list", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::ReadSimsAction),
        define("sim.data.set", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::SetDataSimAction),
        define("sim.status", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::SimStatusAction),
        // NEVER: it only opens the panel, and opening it twice is not a retry anyone wants.
        define("connection.panel", ActionCategory.SETTINGS, ActionRetrySafety.NEVER, ::ConnectionPanelAction),
        // NEVER: a USSD code can change network state (**21* sets call forwarding).
        define("ussd.run", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::UssdAction),
        // NEVER: a provider method may send a message; only the target app knows.
        define("provider.call", ActionCategory.APP, ActionRetrySafety.NEVER, ::ProviderCallAction),
        define("file.from_uri", ActionCategory.FILE, ActionRetrySafety.IDEMPOTENT, ::CopyFromUriAction),
        define("location.get", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::GetLocationAction),
        define("location.mode", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::LocationModeAction),
        define("band.session", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::BandSessionAction),
        // The Huawei watch. NEVER retry-safe: it moves records off a device that will
        // overwrite them, and a retry can re-drive a radio that is mid-handshake.
        define("huawei.sync", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::HuaweiSyncAction),
        // Pairing plus the HiChain bind plus the configuration set, as ONE run — the band
        // gives a new companion only seconds, so these cannot be separate steps.
        define("huawei.pair", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::HuaweiPairAction),
        define("huawei.charts", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::HuaweiChartsAction),
        define("huawei.board", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::HuaweiBoardAction),
        // A read-only census of what the band supports. IDEMPOTENT: it counts and reads, never writes.
        define("huawei.probe", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiProbeAction),
        // IDEMPOTENT: a search for devices nearby; it changes nothing on the phone or on a watch.
        define("huawei.find", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiFindAction),
        // NEVER retry-safe: it drops a credential and a Bluetooth bond.
        define("huawei.unpair", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::HuaweiUnpairAction),
        // IDEMPOTENT: setting the same locale twice is the same one frame with the same answer.
        define("huawei.language", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiLanguageAction),
        // IDEMPOTENT: it reads files and writes them to disk; the band is unchanged.
        define("huawei.files", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiFilesAction),
        // NEVER retry-safe: a half-sent face is refused by the band, but re-running blind while one
        // transfer is still live would fight it for the link.
        define("huawei.time", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiTimeAction),
        define("huawei.watchface", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::HuaweiWatchFaceAction),
        // Both write to the band, and both are safe to repeat: setting the same switch or pushing
        // the same weather twice leaves it exactly where it was.
        define("huawei.settings", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiSettingsAction),
        define("huawei.weather", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiWeatherAction),
        define("huawei.gnss", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiGnssAction),
        // IDEMPOTENT: it downloads fresh inputs and rewrites the six files from them. Repeating it
        // costs a second set of downloads and leaves the store in exactly the state one run does.
        define("huawei.pgnss", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiPgnssAction),
        define("huawei.almanacwatch", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiAlmanacWatchAction),
        define("onse.render", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::OnseRenderAction),
        define("claude.message", ActionCategory.NET, ActionRetrySafety.NEVER, ::ClaudeMessageAction),
        define("gengoshima.entry", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::GengoshimaEntryAction),
        define("gengoshima.generate", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT) { GengoshimaGenerateAction() },
        define("gengoshima.anki_sync", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::GengoshimaAnkiSyncAction),
        define("gengoshima.anki_adopt", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::GengoshimaAnkiAdoptAction),
        define("gengoshima.listen", ActionCategory.MEDIA, ActionRetrySafety.IDEMPOTENT, ::GengoshimaListenAction),
        define("gengoshima.islands", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::GengoshimaIslandsAction),
        define("gengoshima.capture", ActionCategory.MEDIA, ActionRetrySafety.NEVER, ::GengoshimaCaptureAction),
        define("gengoshima.board", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::GengoshimaBoardAction),
        define("org.inbox", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::OrgInboxAction),
        define("gengoshima.inbox", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::GengoshimaInboxAction),
        define("gengoshima.stats", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::GengoshimaStatsAction),
        define("gengoshima.import", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::GengoshimaImportAction),
        define("gengoshima.vocab", ActionCategory.APP, ActionRetrySafety.IDEMPOTENT, ::GengoshimaVocabAction),
        define("ui.click", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::UiClickAction),
        define("ui.find", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::UiFindAction),
        define("screen.context", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::ScreenContextAction),
        define("image.enrich", ActionCategory.FILE, ActionRetrySafety.NEVER, ::ImageEnrichAction),
        define("shot.pills", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::ShotPillsAction),
        define("shot.highlight", ActionCategory.FILE, ActionRetrySafety.NEVER, ::ShotHighlightAction),
        define("shot.page", ActionCategory.FILE, ActionRetrySafety.NEVER, ::ShotPageAction),
        define("ui.type", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::UiTypeAction),
        define("huawei.workouts", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HuaweiWorkoutsAction),
        define("ocr.recognize", ActionCategory.VARIABLE, ActionRetrySafety.NEVER, ::OcrRecognizeAction),
        define("ocr.models", ActionCategory.SETTINGS, ActionRetrySafety.IDEMPOTENT, ::OcrModelsAction),
        define("ocr.article", ActionCategory.FILE, ActionRetrySafety.NEVER, ::ArticleToHtmlAction),
        define("widget.set", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::SetWidgetAction),
        define("widget.refresh", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::RefreshWidgetsAction),
        define("scene.show", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::ShowSceneAction),
        define("scene.hide", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HideSceneAction),
        define("standby.config", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::StandbyConfigAction),
        define("standby.show", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::StandbyShowAction),
        define("standby.hide", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::StandbyHideAction),
        define("datetime.kanji", ActionCategory.VARIABLE, ActionRetrySafety.IDEMPOTENT, ::KanjiClockAction),
        define("progress.show", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::ShowProgressPanelAction),
        define("progress.row", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::ProgressPanelStepAction),
        define("progress.item", ActionCategory.SYSTEM, ActionRetrySafety.NEVER, ::ProgressPanelItemAction),
        define("progress.finish", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::FinishProgressPanelAction),
        define("progress.hide", ActionCategory.SYSTEM, ActionRetrySafety.IDEMPOTENT, ::HideProgressPanelAction),
        define("backup.categories", ActionCategory.APP, ActionRetrySafety.NEVER, ::BackupCategoriesAction),
        define("backup.export", ActionCategory.APP, ActionRetrySafety.NEVER, ::BackupDoorExportAction),
        define("backup.edititems", ActionCategory.APP, ActionRetrySafety.NEVER, ::BackupEditItemsAction),
        define("backup.plan", ActionCategory.APP, ActionRetrySafety.NEVER, ::BackupPlanAction),
        define("backup.runitems", ActionCategory.APP, ActionRetrySafety.NEVER, ::BackupRunItemsAction),
        define("backup.prune", ActionCategory.FILE, ActionRetrySafety.NEVER, ::PruneBackupsAction),
        define("task.return", ActionCategory.FLOW, ActionRetrySafety.IDEMPOTENT, ::ReturnValuesAction),
        define("flow.fail", ActionCategory.FLOW, ActionRetrySafety.NEVER, ::FailAction),
    )

    /** Engine-handled flow markers have metadata but no runtime Action implementation. */
    private val engineHandled = listOf(
        defineEngine("task.run", ActionCategory.FLOW),
        defineEngine("task.stop", ActionCategory.FLOW),
        defineEngine("flow.if", ActionCategory.FLOW),
        defineEngine("flow.else", ActionCategory.FLOW),
        defineEngine("flow.endif", ActionCategory.FLOW),
        defineEngine("flow.foreach", ActionCategory.FLOW),
        defineEngine("flow.endfor", ActionCategory.FLOW),
        defineEngine("flow.stop", ActionCategory.FLOW),
        defineEngine("flow.try", ActionCategory.FLOW),
        defineEngine("flow.catch", ActionCategory.FLOW),
        defineEngine("flow.endtry", ActionCategory.FLOW),
        defineEngine("flow.goto", ActionCategory.FLOW),
        defineEngine("flow.anchor", ActionCategory.FLOW),
    )

    val allDefinitions: List<ActionDefinition> = all + engineHandled

    private val byId = allDefinitions.associateBy(ActionDefinition::id)

    init {
        require(byId.size == allDefinitions.size) { "Duplicate action declaration in ActionCatalog" }
    }

    fun get(id: String): ActionDefinition? = byId[id]

    fun require(id: String): ActionDefinition = requireNotNull(get(id)) {
        "No action declaration for $id"
    }

    private fun define(
        id: String,
        category: ActionCategory,
        retrySafety: ActionRetrySafety,
        factory: () -> Action,
    ) = ActionDefinition(id, category, retrySafety, factory)

    private fun defineEngine(
        id: String,
        category: ActionCategory,
    ) = ActionDefinition(
        id = id,
        category = category,
        retrySafety = ActionRetrySafety.NEVER,
        factory = { error("$id is handled by the task engine, not an Action implementation") },
    )
}
