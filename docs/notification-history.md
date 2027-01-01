# 通知履歴 — the notification history

Design record of the notification history and monitor (白い熊, 2026-12-21). On EMUI the panel mixes
everything — many permanent entries, no order, one sound — so that it is often not clear what just
sounded. 通知履歴 records every arrival and shows it in three places.

## What 白い熊 sees

- **The monitor** — one permanent, silent notification of high importance: collapsed the latest
  arrival, expanded the last five (time, app, text, 鳴). A tap opens the window.
- **The window** (`NotificationHistoryActivity`) — cards, newest first, each outlined in its app's
  colour, with icon, app, title, text, time and state (in the panel / opened / dismissed). 鳴 on
  yellow marks what sounded; what stayed silent is dimmed. Filter pills with counts (all, sounded,
  one per app), a search, a heading per day, and a dashed line under what arrived since the window
  was last opened. A tap does what a tap on the notification did; a long press dismisses it from
  the panel, hides its app or its channel from the history, opens the app's notification settings,
  or deletes the entry. The gear runs the settings form of the project 通知履歴,
  「通知履歴の設定管理 -- [06][447][01][724]」.
- **The launcher icon** in 雷起動盤 — the Ensō when nothing is new; otherwise the count in kanji,
  bright, over the Ensō dimmed. Opening the window returns it to the Ensō.

## Who does what (since 1.4.0+000)

**The recording is done by tasks, not by the app** (白い熊, 2026-12-22: “it must be task-based, not
app based”). The workspace project 通知履歴, base number `[06][447]`, holds it:

| item | does |
| --- | --- |
| profile 「通知履歴・到着」 (event `notification`) → 「通知履歴 ⇨ 記録」 | decides what is left out, asks the re-post rule, writes or updates the row |
| profile 「通知履歴・消去」 (event `notification_removed`) → 「通知履歴 ⇨ 消去記録」 | marks the row opened or dismissed |
| 「通知履歴 ⇨ 再通知判定 -- [06][447][01][21]」 | the re-post rule: gets `alerted`, `package`; returns `update` or `new` |
| 「通知履歴の設定 -- [06][447][01]」 | every setting, as `%Rireki_*` |
| 「通知履歴の設定管理 -- [06][447][01][724]」 | the settings form (`dialog.form`); writes into 01 with `task.editaction` and calls `notify.history.config` |
| 「通知履歴 ⇨ 起動 -- [06][447][71]」 / 「… ⇨ 無効 -- [06][447][37]」 | run 01, hand the settings to the app, switch the two profiles; called by 起動完了 |
| 「通知履歴 ⇨ 閲覧 -- [06][447][042]」 | opens the window |
| profiles 「通知履歴・自分」 (this app's own, `alerted` = true) and 「通知履歴・常駐鳴」 (ongoing, `alerted` = true, while permanent ones are left out) → 「通知履歴 ⇨ 記録」 | what sounded is recorded although its kind is otherwise left out |
| profile 「通知履歴・自分消去」 (event `notification_removed`, this app's own) → 「通知履歴 ⇨ 消去記録」 | marks those rows |
| profile 「通知履歴・音」 (event `sound`, while `%Rireki_Sounds` is on) → 「通知履歴 ⇨ 音記録」 | writes a row for a sound that no recorded notification explains |
| 「通知履歴 ⇨ 非表示」 | run by the window's “hide”, with `hide_package`, `hide_channel`, `hide_app` |

The app keeps what a task cannot do: the listener, which states the facts of an arrival
(`NOTIF_ALERTED`, `NOTIF_UPDATE`, `NOTIF_SUMMARY`, `NOTIF_SERVICE`, `NOTIF_TIME`, `NOTIF_APP`) and
publishes the removal as an event of its own (`NOTIF_REASON` = `opened` / `dismissed`); the table;
the window, the monitor and the count. The actions the tasks use: `notify.history.find`, `.record`,
`.update`, `.mark`, `.clear`, `.config`; and, for sounds, the event `sound`. All writes run on one single-threaded dispatcher
(`NotificationHistory.writer`), and both profiles queue, so rows keep the order of arrival. A removal
that overtakes its own arrival is remembered by key and applied when the row is written.

The app holds no settings page for the history. `notify.history.config` hands it the monitor, the
days, the icon font and the names of the settings task and the hide task; the generator is
`.scratch/build-rireki-bundle.py`, which carries the values of an existing 01 over.

## Rules

- **Recorded:** every new notification except this app's own and what the settings leave out:
  ongoing and foreground-service ones (`%Rireki_SkipPermanent`), group summaries
  (`%Rireki_SkipSummaries`), hidden apps and channels (`%Rireki_HiddenApps`, `%Rireki_HiddenChannels`).
- **What sounded is always recorded** (白い熊, 2026-12-31) — this app's own notifications, permanent
  ones and summaries are left out only while they are silent. On 2026-12-31 the failure of the
  scheduled satellite build sounded and the history had no row: it was this app's own, and ongoing.
  Hidden apps and channels stay out. The profile filter `alerted` lets a profile take only those.
- **A sound without a notification gets a row of its own** (state `SOUND`, shown as “sound only”):
  see “Sounds” below.
- **A re-post of a key that is still in the panel** brings its row up to date when it is quiet (a
  progress step, an edit) and is a new row when it alerts again — the rule task; `%Rireki_Repost`
  (`rule` / `new` / `update`) and the two app lists override it.
- **鳴 means “was allowed to alert”**, not a measurement of the speaker: importance at least
  default, passes do-not-disturb, not muted by its group, not an only-alert-once update, and the
  ringer mode lets the channel's sound or vibration through (`NotificationAlert.alerted`). A channel
  whose sound file is silence still counts.
- **Protected notifications** (extra `<package>.protected`, as 通知明滅 honours it) are stored
  without title and text.
- **A notification an app withdraws by itself counts as dismissed**; one removed by a tap as opened.
- **The tap target** is the notification's `contentIntent`, kept in memory by key (400 at most). It
  survives the notification leaving the panel but not the process; after that the tap opens the app.
- **Kept 30 days** by default (`%Rireki_Days`); pruned at most every six hours.
- **New** = arrived after the window was last opened. 100 and more is shown as 百.
- **Colours:** 通知明滅's `%Tsuchi_C_<package with _ for .>` where it exists, else the main hue of
  the app's icon.

## Sounds

“I hear an audio notification sound — I want to look later what happened” (白い熊, 2026-12-31). A
sound that calls for attention — a notification sound, a ringtone, an alarm — is heard whoever
plays it, and raises the event `sound`:

1. `AudioManager.registerAudioPlaybackCallback` says THAT a player of such a use started. For an
   app without system rights it names nobody (the owner is blanked out); the use is kept.
2. About 1.5 s later `SoundWatch` reads the audio service's own report, `dumpsys audio`, through
   Shizuku or root, and `SoundReport` takes the starts out of its playback log: the process that
   held the player, its use, when it started and stopped.
3. **The system plays an app's notification sound itself**, with its own player. On EMUI that
   player's tag names the app it plays for: `uid_pid=<uid shl 32 or pid>` (seen 2026-12-31:
   `43855911073264` = uid 10211, pid 13808, this app). So the sound of a notification is known by
   the app that posted it.

The event's variables: `%SOUND_PACKAGE` and `%SOUND_APP` (the app the sound belongs to),
`%SOUND_KIND` (`notification`, `ringtone`, `alarm`), `%SOUND_PLAYER`, `%SOUND_TIME`, `%SOUND_MS`,
`%SOUND_BY` (the package whose process played it), `%SOUND_SYSTEM`, `%SOUND_KNOWN`, `%SOUND_KEY`
and `%SOUND_FACTS`. 「通知履歴 ⇨ 音記録」 asks `notify.history.find` (`time`, `package`, `within`)
whether a notification that sounded at that moment is in the history; if not, it writes a row
with `state=sound` and the facts as its text. The window and the monitor put the facts into
words where they are shown (`SoundFacts.describe`), so the row holds no translation.

- Music, speech, navigation and key clicks are not looked at: only the uses `NOTIFICATION*`,
  `NOTIFICATION_RINGTONE` and `ALARM`. An app that plays its alert as plain media is not heard.
- Without a privileged shell the row is still written, with nobody named.
- The watch runs only while `notify.history.config sounds=on` was the last word (kept in the
  preferences, picked up again when the listener connects). It writes `sound watch: …` lines
  into the run trace.
- The report's log holds about an hour and its lines carry no year; `SoundReport` takes the year
  from the moment of reading.

## Code

| What | Where |
| --- | --- |
| Table `notification_history`, DAO (Room 42) | `core/storage/…/NotificationHistoryDao.kt`, `MIGRATION_41_42` |
| The facts of an arrival, the writes the actions call | `core/notifications/NotificationHistoryRecorder.kt`; hooks in `com/opentasker/core/contexts/NotificationTriggerService.kt` |
| The two events and their variables | `core/contexts/NotificationContextEvents.kt` |
| What the tasks handed over (preferences `notification_history`), the count, running a project task | `core/notifications/NotificationHistory.kt` |
| “Sounded” | `core/notifications/NotificationAlert.kt` |
| Sounds: the watch, the report reader, the facts of a row | `core/notifications/SoundWatch.kt`, `SoundReport.kt`, `SoundFacts.kt`; tests `SoundReportTest` |
| Monitor notification (channel `notification_history_monitor_v1`, id `0x7E50`) | `core/notifications/NotificationMonitor.kt` |
| Launcher icon, kanji number | `core/notifications/NotificationIconRenderer.kt`, `KanjiNumber.kt` |
| Provider for 雷起動盤 | `core/notifications/NotificationCountProvider.kt` |
| Window, list model | `ui/notifications/` |
| Actions `notify.history`, `.find`, `.record`, `.update`, `.mark`, `.clear`, `.config` | `core/actions/NotificationHistoryActions.kt` |
| The conditions the tasks carry, tested | `NotificationHistoryTaskConditionsTest` |
| Backup category `NOTIFICATION_HISTORY` | `core/transfer/SettingsBackup.kt` |

The monitor's channel id carries a version: a channel's importance cannot be changed once it
exists, so a change of it needs a new id. The listener keeps the monitor's own notification out of
the history and out of the engine's “notification” event.

## The icon

768 × 768, transparent. Zero: the Ensō (`res/drawable-nodpi/enso.png`, drawn by
`.scratch/enso/enso_final.py`) in `#FFFF00`. Above zero: the Ensō in `#AAAA00`; the kanji packed
glyph by glyph by their ink (gap 3 % of an em), scaled to 68 % of the cell, edged in black (2.5 %),
filled `#FFFF00`.

**The font is not in this repository** — it is a commercial font and the repository is public. It
is imported once on the phone in the settings section (“Font of the icon's number” → “Add font…”);
without a choice
an imported font named 相撲 or Sumo is taken, and without any the system's bold face.

## Contract with 雷起動盤

Authority `shiroikuma.jiyusagyoban.notificationcount`, exported, read-only, no permission. It
carries a number and a picture, never a notification's text.

| Address | Call | Result |
| --- | --- | --- |
| `content://shiroikuma.jiyusagyoban.notificationcount/count` | `query` | one row: `count` (integer), `text` (the count in kanji, empty at zero), `updated` (milliseconds) |
| `content://shiroikuma.jiyusagyoban.notificationcount/icon` | `openFile(…, "r")` | the PNG for the current count, `image/png` |

- Both addresses are announced with `notifyChange` when the count or the icon's font changes:
  observe them with a `ContentObserver`, and ask once when the page loads.
- The tap: start the activity with action `shiroikuma.jiyusagyoban.action.NOTIFICATION_HISTORY`
  and package `shiroikuma.jiyusagyoban`. No extras.

```bash
adb shell content query --uri content://shiroikuma.jiyusagyoban.notificationcount/count
adb shell content read --uri content://shiroikuma.jiyusagyoban.notificationcount/icon > icon.png
adb shell am start -a shiroikuma.jiyusagyoban.action.NOTIFICATION_HISTORY -p shiroikuma.jiyusagyoban
```

## Backup and mirror

The table and the preferences travel in the backup ZIP as the category “通知履歴”. The rows hold
other people's message texts, so the workspace mirror's `scripts/explode-data.py` leaves the
directory `notification_history/` out of git; the settings (`prefs/notification_history.json`)
are kept.
