# Contract — running a task of 自由作業盤 from a sister app: 白い熊 車, 白い熊 MPV 拡張

**Draft of 2026-12-22**, put together by the 自由作業盤 chat from the answers of the Kuruma and
MPV Kakuchō chats. Not approved by 白い熊 yet; nobody builds from it before that. Part of the
project 音声覚書 (plan: `~/.claude/plans/butsuriken-voice-memo-plan.md`), but section 2 is general.

`ContentResolver.call()` on 自由作業盤’s automation door, authority
`shiroikuma.jiyusagyoban.automation`. The caller is identified by exact package, uid and pinned
signing certificate. Every answer is a `Bundle` whose `result` is `OK…` or `ERROR:…`.

| caller | SHA-256 of the signing certificate | may |
| --- | --- | --- |
| `shiroikuma.oyokanri` | (as pinned today) | `run_task`, as today |
| `shiroikuma.kuruma` | `210cd0c4622b038396dc3b3cb389a3cccd17bcf3c89d8d119da90bb888b5394f` | `list_tasks`; `run_task` of any task |
| `shiroikuma.mpvkakucho` | `f878d2fdec9a152c88cc138f35962f877f49cfc9422a117ed98efcb3f547c8ba` | `run_task` of the one task in section 3, nothing else |

## 1. `run_task` — as built, with three additions

Extras: `task` (required, the task’s name), `project` (optional).

Answers: `OK:ran '<task>' in <n>ms`; `OK:running '<task>'` when the run is still going after 6 s
(the run carries on); `ERROR:…`.

Additions:

- `source` (String, optional) → the task’s variable `%source`.
- A fixed text for a missing task: `ERROR:no_task`. Tasks are addressed **by name** — an import
  gives a task a new id, so an id would break more often than a name does.
- The call starts 自由作業盤 when it is not running. On EMUI that depends on the app’s
  “secondary launch” permission — to be checked on the phone before anything relies on it.

## 2. 白い熊 車 — a car key runs a task

- `list_tasks` (new): no extras. Answer: `result`, `tasks` — a String holding a JSON array of
  `{"project": …, "task": …}`, in the order of the app’s lists.
  Since 自由作業盤 1.4.2+001 each entry may also carry `"groups": ["outer", "inner"]` — the names of
  the groups the task sits in, outermost first; absent for a task directly in its project. The
  order is that of the app’s grouped list: the projects as arranged, in each its groups (a group’s
  sub-groups before its own tasks) and then the tasks outside any group; tasks outside every
  project come last with `project` = "". Before 1.4.2+001 the entries were sorted by project name
  and task name and had no `groups`; a caller treats the missing field as “no groups”.
- 白い熊 車 keeps its own map, key code → `{press: {task, project}, hold: {task, project}}`, set on
  its UI page under “Car keys”, one block per key the car has ever sent. An empty slot keeps the
  key’s present behaviour; “Hold” fires once and swallows its key-up; a key with a task wins over
  upstream’s assignment.
- It calls `run_task` off the main thread with `source` = `car_key`, and waits a few seconds at
  most. An `ERROR:…` goes into its connection log and as a short notice on the car screen;
  `ERROR:no_task` shows “task not found” on the key’s row.
- A task that runs long (a recording) answers at once and goes on by itself — see section 4.

Limits 白い熊 should know: some cars never send a hold for some keys; a “Hold” task on Home
replaces upstream’s own hold of Home (back to the car’s screen).

## 3. 白い熊 MPV 拡張 — the corrected transcription

The one task: `音声覚書 転写更新 -- [20][877]`, project `音声覚書`. 自由作業盤 refuses any other task
from this caller (`ERROR:not_allowed`).

Extras beside `task` and `project`: `audio` (String, the file’s path as the player was given it) →
`%audio`; `text` (String, the whole corrected text from kxkb) → `%text`.

The task sends `op=transcript`, `state=corrected` to Emacs
(`sister-app-contract-emacs-voice-memo.md`) and waits for the reply:

- `OK:ran …` — the entry is updated.
- `OK:running …` — not answered within 6 s (Emacs was starting); MPV 拡張 says “sent”.
- `ERROR:not-found` — the entry is gone or was refiled; `ERROR:<code>` otherwise.

MPV 拡張 calls it only when the launching intent carried
`shiroikuma.mpvkakucho.extra.TRANSCRIPT_REPLY` = true, and after kxkb’s `voice_accept`.

## 4. The memo’s entry task

`音声覚書 切替 -- [20][877]`, project `音声覚書` — a toggle: it starts a recording, or ends and
files the one running. It returns as soon as the recorder runs; the recording is not part of the
call. With `%source` = `car_key` it records blind, whatever the screen shows.

What 白い熊 車 does by itself while 自由作業盤 records: it moves the recording to the car’s
microphone (the setting “car microphone for the phone’s apps”) and pauses the music. For that the
recorder uses the audio source `VOICE_RECOGNITION`, as kxkb’s does, and 自由作業盤 holds a
microphone foreground service while it records. The take-over has a seam, so silence is not counted
in the first two seconds; the start beep sounds before the recorder opens and the end beeps after
it closes.

## A mark in the car while a memo records — `car_mark` (2026-12-22, 白い熊 車 +007)

自由作業盤 calls 白い熊 車's provider `content://shiroikuma.kuruma.automation`, method `car_mark`:
extras `mark` = `recording` (the only one for now), `state` = `on` | `off`, `limit_s` (Int,
optional: how long the mark may stand without news; default 600, at most 3600). Answers:
`OK:shown`, `OK:hidden`, `OK:no_car` (no car connected — nothing is kept), `ERROR:…`. 車 checks the
pinned caller and its automation master switch, not the token. The mark is a steady microphone in
the bar's status group, colour role “Bar: recording”, red by default; it goes out by itself after
`limit_s`, when the car session ends and when 車's process dies; a repeated `on` starts the time
again. 自由作業盤 sends `on` when a recording starts — for every memo, whatever started it —
again every few minutes while it runs, and `off` at every end. Built on both sides: 白い熊 車 from +007 (released in +013), 自由作業盤 from 1.4.3+000 (`CarMark`: `on` at once and every 240 s with `limit_s` 600, `off` once; a failed call is only logged). Seen on the bench head unit on 2026-12-22: shown within 1.3 s of the start, hidden with the end.

### The `done` state — the music may resume (2026-12-23, 自由作業盤 1.5.1+001, proposed by 白い熊 車)

A third state, additive, nothing above changes. `off` still means the recording has closed. It does not
mean the end sounds are over: the three end beeps of a voice memo come after it, from the task. So:

- **`state` = `done`** (extras `mark` = `recording`, no `limit_s`): the memo is over AND its last sound
  has ended. 自由作業盤 sends it once per memo, after the last end beep, whatever ended the memo: the key
  (after the beeps, before the memo is filed), the dialog's “Save”, a notification tap, silence with
  or without voice, the longest duration, storage, an error, or cancelling (no beep, so right after `off`).
  A second `done` in the same memo is not sent; a call with no memo ended does nothing.
- **Answers** as for `on` / `off`: `OK:done` (or `OK:no_car` without a car). 白い熊 車 plays the music it
  had paused for the recording at once, unless a call or an assistant is active. It hides the mark too,
  if `off` was missed.
- **Order** (the task of 自由作業盤, `audio.memo.mark_done`, a new action): key and dialog “Save” — after
  the three beeps of the end sign, after `audio.memo.stop` has been called; automatic ends — after
  the three beeps of the task 「終了」 (`T_SELF`) or the filing task (`T_FILE`), before Emacs and the
  transcription; the cancel paths — right after `audio.memo.cancel`.
- **Failure**: a missed `done` (the task killed, the phone asleep before its last step) leaves the
  music paused, so 白い熊 車 keeps its own timeout for that case.
- **Older builds**: a 車 that does not know `done` answers `ERROR:state is on or off`, which 自由作業盤
  only logs. A 自由作業盤 without `done` leaves 白い熊 車 to its 5 s wait.
