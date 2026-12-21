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
  or deletes the entry. The gear opens the settings: the section 「通知履歴」 of the UI settings page
  (`UiCustomizationScreen`, `FOCUS_NOTIFICATION_HISTORY`), which also imports a font for the icon
  alone, leaving the app's font as it is.
- **The launcher icon** in 雷起動盤 — the Ensō when nothing is new; otherwise the count in kanji,
  bright, over the Ensō dimmed. Opening the window returns it to the Ensō.

## Rules

- **Recorded:** every new notification except ongoing and foreground-service ones, this app's own,
  group summaries, and hidden apps and channels.
- **A re-post of a key that is still in the panel** brings its row up to date when it is quiet (a
  progress step, an edit) and is a new row when it alerts again (`NotificationAlert.isNewArrival`).
- **鳴 means “was allowed to alert”**, not a measurement of the speaker: importance at least
  default, passes do-not-disturb, not muted by its group, not an only-alert-once update, and the
  ringer mode lets the channel's sound or vibration through (`NotificationAlert.alerted`). A channel
  whose sound file is silence still counts.
- **Protected notifications** (extra `<package>.protected`, as 通知明滅 honours it) are stored
  without title and text.
- **A notification an app withdraws by itself counts as dismissed**; one removed by a tap as opened.
- **The tap target** is the notification's `contentIntent`, kept in memory by key (400 at most). It
  survives the notification leaving the panel but not the process; after that the tap opens the app.
- **Kept 30 days** by default (settings); pruned at most every six hours.
- **New** = arrived after the window was last opened. 100 and more is shown as 百.
- **Colours:** 通知明滅's `%Tsuchi_C_<package with _ for .>` where it exists, else the main hue of
  the app's icon.

## Code

| What | Where |
| --- | --- |
| Table `notification_history`, DAO (Room 42) | `core/storage/…/NotificationHistoryDao.kt`, `MIGRATION_41_42` |
| Recording, called by the listener | `core/notifications/NotificationHistoryRecorder.kt`; hooks in `com/opentasker/core/contexts/NotificationTriggerService.kt` |
| Settings (preferences `notification_history`), the count | `core/notifications/NotificationHistory.kt` |
| “Sounded” and the re-post rule | `core/notifications/NotificationAlert.kt` |
| Monitor notification (channel `notification_history_monitor_v1`, id `0x7E50`) | `core/notifications/NotificationMonitor.kt` |
| Launcher icon, kanji number | `core/notifications/NotificationIconRenderer.kt`, `KanjiNumber.kt` |
| Provider for 雷起動盤 | `core/notifications/NotificationCountProvider.kt` |
| Window, list model | `ui/notifications/` |
| Settings section | `ui/screens/UiCustomizationScreen.kt` (`FOCUS_NOTIFICATION_HISTORY`) |
| Action `notify.history` | `core/actions/NotificationHistoryActions.kt` |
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
