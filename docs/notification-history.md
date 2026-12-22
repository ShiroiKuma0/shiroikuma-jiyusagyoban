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
| 「通知履歴 ⇨ 非表示」 | run by the window's “hide”, with `hide_package`, `hide_channel`, `hide_app` |

The app keeps what a task cannot do: the listener, which states the facts of an arrival
(`NOTIF_ALERTED`, `NOTIF_UPDATE`, `NOTIF_SUMMARY`, `NOTIF_SERVICE`, `NOTIF_TIME`, `NOTIF_APP`) and
publishes the removal as an event of its own (`NOTIF_REASON` = `opened` / `dismissed`); the table;
the window, the monitor and the count. The actions the tasks use: `notify.history.find`, `.record`,
`.update`, `.mark`, `.clear`, `.config`. All writes run on one single-threaded dispatcher
(`NotificationHistory.writer`), and both profiles queue, so rows keep the order of arrival. A removal
that overtakes its own arrival is remembered by key and applied when the row is written.

The app holds no settings page for the history. `notify.history.config` hands it the monitor, the
days, the icon font and the names of the settings task and the hide task; the generator is
`.scratch/build-rireki-bundle.py`, which carries the values of an existing 01 over.

## Rules

- **Recorded:** every new notification except this app's own and what the settings leave out:
  ongoing and foreground-service ones (`%Rireki_SkipPermanent`), group summaries
  (`%Rireki_SkipSummaries`), hidden apps and channels (`%Rireki_HiddenApps`, `%Rireki_HiddenChannels`).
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

## Code

| What | Where |
| --- | --- |
| Table `notification_history`, DAO (Room 42) | `core/storage/…/NotificationHistoryDao.kt`, `MIGRATION_41_42` |
| The facts of an arrival, the writes the actions call | `core/notifications/NotificationHistoryRecorder.kt`; hooks in `com/opentasker/core/contexts/NotificationTriggerService.kt` |
| The two events and their variables | `core/contexts/NotificationContextEvents.kt` |
| What the tasks handed over (preferences `notification_history`), the count, running a project task | `core/notifications/NotificationHistory.kt` |
| “Sounded” | `core/notifications/NotificationAlert.kt` |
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
