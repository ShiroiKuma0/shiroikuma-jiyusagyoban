# Changelog — 白い熊 自由作業盤

This file carries **both** histories. The fork's own releases come first, newest first, each naming
the upstream commit it is built on; [RuleDeck](https://github.com/SysAdminDoc/RuleDeck)'s own (the project
was called OpenTasker until its 1.0.0)
changelog follows below, verbatim and untouched.

Keeping our block strictly above upstream's own heading is not cosmetic: upstream inserts each new
release directly under that heading, so their insertions and ours never touch and this file merges
cleanly on a rebase instead of conflicting on every sync.

## 1.0.0+2026-11-26.20-07.g734d4dbe+061 — 2026-12-07

Built on upstream `734d4dbe` — **1.0.0**, as `+060`. The database stays at version 41.

### Connections panel — a band held by hand can no longer wreck the link

- **A hold is watched.** “Use 5 GHz” ties the network to one access point so that the phone does
  not drift back to the stronger 2.4 GHz. On a 5 GHz access point at −75 to −81 dBm that tie fought
  the phone's own roaming: the Wi-Fi fell every 25–40 seconds for an hour, and nothing undid it.
  Now two losses of the Wi-Fi within three minutes remove the hold — with the screen off too — and
  the phone chooses the band again.
- **A held network that stays disconnected for a minute is freed** and, while it is still heard,
  joined again by whichever access point answers.
- **Both are said**: a flash and a line in the panel's record, in English and Japanese.
- **“Automatic (prefer 5 GHz)” never stays tied to an access point of another band** than the one
  the phone is on — a hold left over when the automatic choice was switched on. The network is tied
  where it is; with nothing to tie to, it is freed.

## 1.0.0+2026-11-26.20-07.g734d4dbe+060 — 2026-12-06

Built on upstream `734d4dbe` — **1.0.0**, as `+055`. The database stays at version 41.
Builds `+056` to `+059` were steps towards this one and were not published.

### 健康 keeps its own record of time zones

- **A night keeps the clock it was slept by.** Until now every date and every time of day in 健康
  was worked out in the zone the phone stood in at the moment of looking. After a journey across
  seven zones every night slept at home read as an afternoon nap: the night table lost its scores,
  blood pressure, skin temperature and heart rates, and only the ratings were left.
- 健康 now holds a record of zones: a home zone, and a line for each change, with the minute it
  took effect. Each instant is read in the zone that held at that instant — dates, the night test
  (the middle of a sleep between 21:00 and 09:00), the day of a rating, a walk, a workout, a weight.
- **Two settings in 「健康の設定 -- [727][01]」:** `%Health_HomeZone` (default `Europe/Prague`) and
  `%Health_ZoneChanges`, one line per change as `yyyy-MM-dd HH:mm Zone`, the time being the clock
  of the zone switched to.
- **Later changes are noted by the app itself**, at the system's notice of a new zone and whenever
  it finds the phone in another zone than the record ends in. A hand-written line is only needed
  for a change made before this build, or to correct the minute.
- “Now” and “today” stay the phone's present zone. The run trace says once per start which record
  is in force (`own-zone: …`).

### 健康 — the night table and the cards

- **“Last night” is the newest night of the table, a short one too**, on the Recovery card, in
  “Against your own normal”, in the sleep score and in the Health Index. The card's score was read
  off the newest row while its readings came from the newest night of four hours or more, so after
  a night of under four hours one date headed the figures of another night. A short night is
  judged against the full nights before it, joins no baseline, and has no night heart rate.
- **Deep reads “—” on a night the watch delivered unstaged**, as Deep+REM beside it already did;
  it read “0h00” in red.
- **The date column shows the day alone** (“06 Sun”): the month stands in the sub-heading above
  the rows.
- **The weekend and week lines no longer vanish with a missing night.** They are drawn by what lies
  between two neighbouring rows, so a Sunday directly above a Friday still gets its line.

### Under the hood

- The logger rule (no direct system-log calls outside the app's logger) names the engine guard as
  an exception: it runs in its own process exactly when the main one is dead.

## 1.0.0+2026-11-26.20-07.g734d4dbe+055 — 2026-12-05

Built on upstream `734d4dbe` — **1.0.0**, as `+031`. The database stays at version 41.
Builds `+032` to `+054` were steps towards this one and were not published.

### A transfer dialog with real progress

- **Three new actions, “Transfer dialog — show”, “— update” and “— hide”** (`dialog.transfer`,
  `dialog.transfer.update`, `dialog.transfer.hide`), in the Alert category. It is a dialog of its
  own, apart from the busy dialog: checking a connection and sending are two different things.
- It shows a title, the name of what is sent, a bar, the amount done of the total with the
  percentage, the speed over the last seconds and the time left, and a free line of text for the
  task (the route taken, for instance).
- **Several files get a line each** under the overall figures: a tick when done, a marker with its
  own amount and bar while in flight, dimmed while waiting. Five lines are seen at once; more
  scroll, and the file in flight is kept in view.
- The task only reports bytes — in all, and per file; percentage, speed and time left are worked
  out by the dialog. Until the first figure arrives the bar runs without an end.
- A thin outlined “Cancel” pill, when the task names a variable for it: a tap sets the variable and
  the pill reads “Cancelling…”; what stopping means is the task's to decide.
- Only the panel is a window, in the theme's colours, so the screen under it stays usable during a
  long transfer. It takes itself down when no update has come within its timeout (60 seconds
  unless the task says otherwise, at most 600).
- The actions count is 266.

### Connections panel: Wi-Fi and Bluetooth lists

- A long press on Wi-Fi or Bluetooth opens a list like the system's: connected, in range, saved.
  New networks are joined, with a password where one is needed; new devices are paired.
- A network's page names the band in use and offers the other one. The list area is taller, and a
  standing scroll bar and a fading edge show when there is more below.
- The privileged layer behind it is a Shizuku user service: connect at one access point, release,
  scan, and read the access point a saved network is tied to.

### The Wi-Fi band: chosen by hand or kept automatically

- **A band chosen by hand is held** (“Use 5 GHz” / “Use 2.4 GHz”); “Let the phone choose the band”
  frees the network again.
- **“Automatic (prefer 5 GHz)”**, per network, leaves the choice to a keeper in the engine: 5 GHz
  while it is usable; 2.4 GHz only when 5 GHz has been weak for a minute and 2.4 GHz is clearly
  stronger; back after three good minutes; at most one change in ten minutes; none during a call or
  with the screen off.
- **A falling 5 GHz link is left at once:** two losses of the Wi-Fi within three minutes on 5 GHz
  go to 2.4 GHz immediately, also with the screen off, and 5 GHz is then left alone for 15 minutes,
  the next time 30, 60, 120. The pause survives a restart of the app.
- A restart of the engine no longer jumps to 5 GHz at once; that happens only after a choice by
  hand.
- Every decision of the keeper goes to the run trace as a “wifi-band:” line.

### Fixes and behaviour

- A band change ties the saved network to the target access point first and leaves the old one
  after that. Before, a network still tied to the old access point was rejoined there and the
  change was lost.
- A run started by a notification names the notification's app and channel in its trigger line of
  the run trace — never its title or text.
- Stamps and clock texts are formatted with the time zone of the moment of use, not with the one
  the process started in.
- Every new string has its Japanese translation.

## 1.0.0+2026-11-26.20-07.g734d4dbe+031 — 2026-12-01

Built on upstream `734d4dbe` — **1.0.0**, as `+028`. The database stays at version 41.
Builds `+029` and `+030` were steps towards this one and were not published.

### A busy dialog for tasks that make you wait

- **Two new actions, “Busy dialog — show” and “Busy dialog — hide”** (`dialog.busy`,
  `dialog.busy.hide`; 「処理中ダイアログ — 表示」/「処理中ダイアログ — 消す」), in the Alert category. A task
  that starts something slow — a connection check, a language switch — raises a small panel with a
  turning wheel, a title and a text, and takes it down again when the wait is over.
- The panel is drawn over whatever is on the screen, in the theme's own colours: black ground, the
  accent as frame, wheel and text. It takes no touches and no focus, so the screen under it stays
  usable.
- Each dialog has a key, so a task hides its own and no other; a blank key hides all of them.
- A dialog never stays for good: it takes itself down after its timeout (60 seconds unless the task
  says otherwise, 1 to 600), should the task that raised it fail before hiding it.
- The actions count is 263.

### Tasks started from a shortcut or a widget

- **No false “That task is already running”.** A task that switches the phone's language made the
  system build the shortcut's screen a second time while the run was still going, and that second
  copy announced a second start. A copy the system builds anew is no tap: it now says nothing and
  goes.
- **The message that nothing ran is in the theme's colours.** It was a system toast, black on white
  whatever the theme said; it is now the app's own flash.

## 1.0.0+2026-11-26.20-07.g734d4dbe+028 — 2026-11-30

Built on upstream `734d4dbe` — **1.0.0**, as `+024`. The database stays at version 41.
Builds `+025` to `+027` were steps towards this one and were not published.

### 言語島 — phrases in the vocabulary

- **A tapped word opens the filed phrase it belongs to.** In the player a tap on a word used to open
  白い熊's own 語彙 entry only when that single word was filed; a word that is one part of a filed
  phrase went to the dictionary. Now every run of neighbouring words that holds the tapped one is
  compared with the filed terms — as written, and with its last word in dictionary form, so
  「気をつけて」 finds a filed 「気をつける」. The longest run wins: the phrase goes before a single word
  filed inside it. A word no filed term covers goes to the dictionary as before.
- **An entry links to the terms inside it.** Above its card the entry of a phrase carries a row
  「この中の語」: one pill per shorter filed term written inside it, the longest first.
- **And to the phrases around it.** A short term's entry carries a row 「この語を含む語」: one pill per
  longer filed term it is written in, the shortest first. A term in the middle carries both rows.
- **Back follows the links.** From a linked entry Back returns to the entry it was reached from,
  link by link, and from the first one to the player.
- Both rows match by spelling: a term that stands conjugated inside a phrase gets no link.

### Dates always carry their year

- The walks search of 健康, the text of the Huawei probe action, the session register and the
  per-island line of the 言語島 statistics wrote a date as “11-29” or “11/29”. They now write
  “2026-11-29”, with the time where there was one.
- The sleep card's title for an older night, where the full date has no room, says “11月29日”.

## 1.0.0+2026-11-26.20-07.g734d4dbe+024 — 2026-11-29

Built on upstream `734d4dbe` — **1.0.0**, as `+016`. The database stays at version 41.
Builds `+017` to `+023` were steps towards this one and were not published.

### A phone's ssh tunnel, held for a while

- **“Open SSH Tunnel” takes a time limit.** New fields **Minutes** and **This boot only**: a tunnel
  opened for a while closes itself on the second and says so in its trace. Inside its time it comes
  back by itself after an update or a restart of the app; after a reboot of the phone it is not
  opened again. Asking again for a tunnel that is open only moves its end.
- **The tunnel notices a change of network at once.** The supervisor watches the real networks under
  it — not a VPN, which stays up while the Wi-Fi beneath it comes and goes — and drops and redials
  when Wi-Fi comes or goes, holding the phone awake for up to 45 seconds to finish. Its keep-alive and
  timeouts alone stand still while the phone sleeps: a tunnel whose Wi-Fi had gone was noticed dead
  only after three and a half minutes.
- **“SSH Tunnel Status” and “SSH Tunnel Sessions” can answer as boxes for reading** (`format` =
  `box`): the tunnel, the ports on this phone, the last steps, what came through — titled, in the
  phone's language. The plain lines for matching are unchanged.
- **“SSH Tunnel Sessions” can be limited to what came through since the tunnel was opened.**

### Messages that stay until they are read

- **New action “Information Dialog”** (`dialog.info`). It stays until OK is pressed, has no Cancel,
  and does not make the task wait. A message that arrives while the one before is still on screen
  joins it in the same dialog, the newest first, each with its time — so the dialog always shows
  everything not yet dismissed. Messages are gathered per key; the title counts them.
- **A text dialog's icon can stand on the title's line** (“Icon in title”), instead of large above
  it, and there are icons for what a message is about: `tunnel`, `key`, `root`, `phone`, `signal`,
  `sessions`, `state`.
- A large dialog is never taller than nine tenths of the screen, so its OK button stays reachable.

### A long text as a guide

- **A section heading can carry a coloured icon**: `## {icon:name|colour} title`. The colours are
  the seven section colours of the UI page (`base`, `controls`, `words`, `frame`, `reach`,
  `section_warning`, `flash`), or any colour word the dialog's own icon takes.
- **`{index}` alone on a line draws a chapter index**: a wrapping row of outlined chips, one per
  section, each as wide as its content, with its section's icon in its colour. A tap scrolls to the
  section.
- **`{fold}` alone on a line makes the sections fold**: closed at first, › when closed and ⌄ when
  open at the right of the heading; a tap on the heading opens or closes it, a tap on its chip
  opens it and scrolls to it.
- **Two fingers resize the text of a text dialog**, from a little over half to three times its size.
  The text wraps anew at the new size; one finger scrolls as before.
- New icon names for chapters: `apps`, `master`, `sim`, `groups`, `settings`, `test`, `call`, `add`,
  `run`, `update`, `workspace`, `network`, `computer`, `language`.

### Japanese

- Every new field, hint and box label has its Japanese text.

## 1.0.0+2026-11-26.20-07.g734d4dbe+016 — 2026-11-29

Built on upstream `734d4dbe` — **1.0.0**, as `+012`. The database stays at version 41.
Builds `+013`, `+014` and `+015` were steps towards this one and were not published.

### Reboot works

- **“Reboot Device” runs through the plain Shizuku shell** — `svc power reboot`, and `reboot` if
  that fails — exactly as “Power Off” and “Wake” do. Upstream sends the step through its “elevated”
  user-service transport, which a phone without it cannot use: the step was marked “Unsupported”,
  and a task that holds an unsupported step is refused before it starts. It is now an ordinary
  Shizuku-gated step: install and start Shizuku, grant the app access.

### A question that cannot be answered by accident

- **“Text Dialog” can ask before something that cannot be taken back.** Four new fields:
  - **Icon** — a large icon above the title: `power`, `reboot`, `screen`, `warning`, `delete`,
    `lock`, `question` or `info`.
  - **Icon colour** — a role word (`delete` red, `connect` green, `message` blue, `contact` light
    blue, `share` orange, `block` rose, `view` accent) or `#RRGGBB`. Left blank it is red for a
    dangerous question and the dialog's own icon colour otherwise.
  - **Dangerous question** — the OK pill takes the delete red on its frame and label. It stays
    unfilled, like every pill.
  - **Default button** — `cancel` makes Cancel the heavy pill and puts it at the right end, where
    the thumb lands; the dangerous OK is then the thin pill at the left. Back and a tap outside
    cancel, as before.
- All four have Japanese labels and hints in the editor. Every existing dialog looks as it did.

### “Set Locale” does what a tap in Settings does

- **The language's entry in the system's list moves to the top as it stands; the rest keep their
  order.** Nothing is added and nothing removed — the behaviour of tapping a language in the
  system's own language list. The step now takes a bare language (`ja`, `en`, or `ja,en` to
  toggle). Until now it put the requested tag itself in front, so a task asking for `en-CZ` on a
  phone whose list held `en-JP` added a third entry instead of choosing the second.
- Only a language the list does not hold yet is put in front as the tag given.

### The run trace says why a step failed

- **Every failed step of a run is written to the run trace with its own error line**:
  `FAIL '<task>' #<id> step <n> <action>: <message>`, with “(run went on)” where the step was
  allowed to fail. Until now the trace said only that a run entered and was done; a step that
  failed in a background run left its reason nowhere that can be read from outside the app. At
  most six lines per run, each cut at 400 characters.

### Fixes

- **Sixteen runs at once instead of eight.** At a full minute a workspace with many profiles —
  a clock, a battery line, watchdogs — filled all eight places, and a further run was refused
  outright: it is not queued, it is lost. Seen six times in one afternoon.

## 1.0.0+2026-11-26.20-07.g734d4dbe+012 — 2026-11-29

Built on upstream `734d4dbe` — **1.0.0**, as `+010`. The database stays at version 41.
Build `+011` was a step towards this one and was not published.

### An ssh reverse tunnel the app holds itself

- **The app has its own ssh client and keeps a reverse tunnel open.** It logs in to a computer and
  has it listen on ports that lead back to the phone — to the phone's ssh server, to adb, to
  anything that listens on the phone. Until now this needed a script in Termux with a loop around
  `ssh -N -R`; when Android killed Termux, the loop went with it and nothing dialled again. Here
  the loop is a thread of the app's own process, which the automation service keeps alive.
- **The wish is stored, and that is the kill switch.** “Open SSH Tunnel” remembers that the tunnel
  is meant to be up: after the app's process or the phone starts again, the app opens it again by
  itself. “Close SSH Tunnel” remembers the opposite, and the tunnel stays closed — also after a
  reboot — until it is opened again.
- **The key is made on the phone and never leaves the app.** An ed25519 key, made on first use and
  kept in the app's private storage. “SSH Tunnel Key” gives the public half as a line for the
  computer's `authorized_keys`, with its fingerprint. There is no password login.
- **The computer's host key is pinned.** The step carries the host key; a computer that shows any
  other key is refused.
- **It redials by what happened.** A tunnel that was up and dropped is dialled again after 2 s. One
  that never came up is retried every 5 s for two minutes, then every 15 s up to ten minutes, then
  every minute. When the computer accepted the login but refused the ports — the dead session
  before still holds them — or Android cut the dial off, it is retried every second, eight times.
  “Redial SSH Tunnel” dials at once, for a task that runs on a change of network; a tunnel that is
  up is left alone.
- **“SSH Tunnel Status” says what a task needs to know**, as lines to show or to match: whether the
  tunnel is meant to be up, whether it is up, dialling or down and since when, where it leads, and
  for every forward whether its port on the phone answers — so that a task can start what is
  missing. The last lines of the supervisor's trace follow on request.
- **Session notes.** Every connection that comes through the tunnel is noted with its time, its
  kind and its end. “SSH Tunnel Sessions” lists them, one line per session with how long it
  lasted, or counts those that began inside given hours since the last look — for a task that
  reports connections at night. Notes that end inside a tunnel after a hard kill are closed at the
  next start.
- **Six new actions** under Network — Open, Close, Redial, Status, Key, Sessions — all with their
  Japanese names and descriptions. They are local-only: no remote trigger may run them.
- Built with JSch 2.27.2 and Bouncy Castle 1.86.

## 1.0.0+2026-11-26.20-07.g734d4dbe+010 — 2026-11-28

Built on upstream `734d4dbe` — **1.0.0**, as `+006`. The database stays at version 41.
Builds `+007`, `+008` and `+009` were steps towards this one and were not published.

### A rooted phone needs no Shizuku

- **Commands go through root where Shizuku is absent.** On a phone that has an `su` program and
  the switch “Allow tasks to run commands as root” on, everything the app sent through Shizuku's
  shell — screen wake, screenshot, app freeze and unfreeze, and the rest of that group — runs
  through `su` instead. Shizuku keeps the first turn wherever it works; a phone without root
  behaves exactly as before.
- **“Run Shell” runs as root only where the step says so.** With “Run as” set to root it uses
  `su`; with nothing chosen it runs as the Android shell user through Shizuku itself and is
  refused without it — also on a rooted phone. A task's own command line never becomes root by
  itself.
- **A root-mode “Run Shell” step is no longer refused for want of Shizuku.** The check before a
  task runs, the red marks on the Tasks tab and the step's own pill now judge “Run Shell” per
  step. Before, every task holding such a step was refused on a phone without Shizuku, with a
  dialog naming a permission the step never uses.
- **Setup shows a “Root” card on a rooted phone** in place of the Shizuku card. It reads as ready
  when the root switch is on, and asks for the switch — never for Shizuku — when it is off.
- **The note under an action says “Runs through root”** where that is what will happen.

### Termux — requests through Termux's own provider

- **Where the installed Termux offers it, a command is handed over by a provider call**
  (`content://com.termux.automation`, method `run_command`) instead of a service start, so that
  Termux learns from the system itself which app is asking and can check it against its list of
  trusted callers. Both “Run Termux Shell” and “Run Termux Script” use it.
- **An older Termux gets the request the old way**: the app reads from Termux's manifest whether
  the provider is offered, and falls back when it is not or does not answer.
- **A refusal by Termux is shown as Termux wrote it** (“caller not trusted: …”) and fails the
  step with that line; it is never retried the old way and no longer looks like an empty output.

### Translations

- Every new and changed text has its Japanese translation.

## 1.0.0+2026-11-26.20-07.g734d4dbe+006 — 2026-11-27

Built on upstream `734d4dbe` — **1.0.0**, as `+005`. The database stays at version 41.

### Shortcut picker — the “Pick a task” dialog restyled

- **The dialog starts below the status bar** and ends above the navigation bar; before, its top
  edge ran under the status bar on a tall, narrow screen.
- **Only Cancel or the Back key closes it.** A tap beside the dialog does nothing now.
- **A title with its icon, and one explanation line** beneath it.
- **Projects and groups are told apart**: a project carries a layers icon, a group the folder.
  The name is followed by the number of tasks in a right-aligned monospace column, then › when
  folded and ⌄ when open; a hairline stands under each project.
- **What a project or a group holds hangs on a rule at its left.** The rule replaces the box that
  used to be drawn round a group.
- **Tasks are plain rows with hairlines between them**, each with its own saved icon — the one the
  shortcut will show — or a “run” icon when it has none. Before, a task without an icon had no
  mark at all.
- **Cancel is a regular pill**, pinned under the list.
- Font, item size, icon size and row spacing follow the Shortcut picker settings as before.

## 1.0.0+2026-11-26.20-07.g734d4dbe+005 — 2026-11-27

Built on upstream `734d4dbe` — **1.0.0**, as `+002`. The database stays at version 41. Builds `+003`
and `+004` were steps of this one and ran on one phone only.

### Connection Panel — the connection switches in one place

- **A new action, `Connection Panel` (`connection.panel`),** opens a panel over whatever is on
  screen: two tiles for **Wi-Fi** and **Bluetooth**, a wide one for **airplane mode**, two for
  **SIM1** and **SIM2**, a wide one for **mobile data**, a boxed record of what was done, and
  **Close**.
- **A yellow frame is on, a blue one off, a muted yellow one unavailable.** The line icons keep
  colours of their own — six action fields, `#RRGGBB` — and are drawn dimmed when off.
- **Airplane mode keeps Wi-Fi and Bluetooth.** Switching it on first switches both SIMs off, then
  airplane mode on, then brings Bluetooth and Wi-Fi back when they were on. The phone takes
  Bluetooth down with airplane mode whatever `airplane_mode_radios` says, so it is switched on
  again and read back, up to three times.
- **The SIM tiles are the switches of the system's SIM management page**, reached through Shizuku:
  Huawei's `IHwTelephony.setSubscription`, called by name. On the Mate XT the standard
  `setUiccApplicationsEnabled` only flips a flag and leaves the radio as it was. They work on Huawei
  phones; elsewhere the tiles show what can be read and say so when a switch does not take.
- **The SIM tiles are unavailable in airplane mode, mobile data with no SIM on.** A tap on an
  unavailable tile says what to switch first.
- **The panel stays until Close is tapped** — a tap beside it does nothing — and reads the state
  again every few seconds, so a switch made elsewhere shows.
- **Every action flashes its result and writes a timed line to the record**, and the record is
  still there the next time the panel opens.
- Needs the “display over other apps” permission and Shizuku. All of it is in Japanese too.

### App language — the dialog in its settled form

- **日本語, then English, as two full-width pills at the top that never scroll**; the current one
  has the thick frame and the bold name.
- **Under them one framed box that scrolls by itself**, with “System default” first and any other
  listed language below, by its own name, as plain rows.
- **Each pill and row carries a flag** — a bundled image, never emoji text — the language in its
  own language with its country beneath, and the tag at the right. A language declared without a
  country is shown with its main country (`ja` as `ja-JP`, with Japan's flag); what is stored and
  applied stays the declared tag.
- A language chosen earlier that is no longer listed stays in force and is shown as the current row.

### Lists — scrolling while dragging

- **A row dragged near the top or bottom edge of a list makes the list scroll under it**, faster
  the closer to the edge, so one drag carries it all the way to the top or the bottom. Before, the
  drag ended at the last row on screen.
- The same for a group header that is held and dragged, and in all four lists: tasks, profiles,
  scenes and widgets.
- **The drop lands where the line shows also in a list scrolled half-way**: rows that have left the
  screen above are counted as passed.

## 1.0.0+2026-11-26.20-07.g734d4dbe+002 — 2026-11-27

Built on upstream `734d4dbe` — **1.0.0**, the release in which OpenTasker became **RuleDeck**. The
database stays at version 41. Build `+001` was the first of this line and ran on one phone only.

### Upstream's rename, and what this fork does with it

- **Upstream renamed the project.** Every source file moved from `com.opentasker` to
  `com.sysadmindoc.ruledeck`, and with the new app id upstream's RuleDeck is a new app that installs
  beside an OpenTasker build.
- **This fork is updated in place.** Its app id, `shiroikuma.jiyusagyoban`, and its name stay; the
  build installs over `0.2.97 … +033` as an ordinary update and keeps the whole workspace.
- **The code follows the rename, the stored names do not.** Packages, class names and build
  tooling are upstream's new ones, so later syncs merge normally. What Android or another app has
  stored keeps its old spelling:
  - every component the manifest declares — activities, services, receivers, the widget provider,
    the quick-settings tiles, the accessibility service, the notification listener, the device
    admin — and every background worker, so home-screen widgets, pinned shortcuts and granted
    permissions carry over untouched;
  - the database file, the settings files, intent actions and extras, the automation permission and
    the notification channel ids — **apps and scripts that drive this fork from outside need no
    change**, contrary to what upstream's notes say for RuleDeck;
  - approved Termux scripts stay in `~/.termux/tasker/`.
- **Checked on three phones:** the new build's manifest equals the previous one component for
  component, and a workspace export taken before and after the update is identical apart from live
  values.
- `scripts/keep-stored-names.py`, with its two lists in `scripts/stored-names/`, puts the kept names
  back after any later sync.

### From upstream 1.0.0

- **Encrypted backups and automatic snapshots** are saved as `.rdbackup`; an older `.otbackup`
  still opens.
- **Password-protected MacroDroid exports** (`.emdr`) are no longer opened; plain `.mdr` backups and
  single `.macro` shares import as before.
- **The restore review names the file** that was picked, where it used to show the file picker's id.
- The stopped-task record is called `StructuredFailure`; plugin extras are built from one namespace
  constant.

### Removed

- **Tasker XML import and export**, as upstream removed it. Bundles and MacroDroid backups are the
  ways in, bundles the way out. The placeholder action `tasker.unsupported` went with it.
- **Wait for Ring** (`sim.ring.wait`), added in `+033`. It was made to tell two numberless SIMs apart
  by a call, and that step was given up; nothing used it.

### Fixed

- **Screenshots through the Shizuku service** were refused for every destination: the check that
  keeps them inside the app's own files directory compared against upstream's package name, which
  this fork never installs as. It uses the installed app id now.

## 0.2.97+2026-11-23.00-46.g014a87d5+033 — 2026-11-26

Built on upstream `014a87d5` — OpenTasker **0.2.97**, the same base as `+030`. The database stays
at version 41. Builds `+031` and `+032` were steps on the way and were not released.

### Task alarms

- **Set Task Alarm** (`task.alarm.set`) runs a task at one moment by an exact alarm of its own. The
  alarm wakes a sleeping phone at the second, in Doze too, and costs nothing until then.
- **One alarm per name.** Setting a name again replaces its alarm; **Cancel Task Alarm**
  (`task.alarm.cancel`) forgets it.
- **It survives a restart.** The orders are kept on the phone; after a restart of the app, a
  force-stop, an update or a reboot the per-minute tick sets them again and runs whatever is
  overdue.
- **The task gets its parameters** (`param:<name>`) as local variables, plus `%alarm_key`,
  `%alarm_due` and `%alarm_late`, so a task can set its own next alarm from the due time and never
  drift.
- **Why:** the engine holds no wakelock, so on an unplugged phone with its screen off a `Wait`
  stands still, and the minute pulse can miss a boundary. A relay phone that has to speak every
  half hour needs a clock that does not.

### SIMs

- **Wait for Ring** (`sim.ring.wait`) waits until one of the phone's SIMs rings and says which one
  it was — the sure way to tell apart two cards of one operator that carry no number.

### Notifications

- **A new channel, `top`**: high importance, so Android sorts it into the upper part of the shade,
  yet silent — no sound, no vibration, and a rewrite does not pop up again. For a standing status
  notification that is rewritten every few minutes and should not be buried at the bottom.

### Translation

- Every new text has its Japanese.

## 0.2.97+2026-11-23.00-46.g014a87d5+030 — 2026-11-26

Built on upstream `014a87d5` — OpenTasker **0.2.97**, the same base as `+004`. The database stays
at version 41. Builds `+005` to `+029` were steps on the way and were not released.

### Gates on every outside door

From an audit of the command channel between the phones. None of these settings travels in an
export, an import or a restore — each is set by a tap on the phone it applies to.

- **The adb bridge is closed by a switch and takes signed commands only.** A command is signed by
  the PC's key (ECDSA P-256) over the action, every extra, a rising counter and the SHA-256 of any
  file it reads, so a replayed command and a swapped file are both refused. The key is offered
  over adb and approved on the phone. `scripts/bridge.py` is the PC side.
- **New bridge actions**: `BRIDGE_INFO`, `BRIDGE_OFFER_KEY`, `PROTECT_VARIABLES`.
- **Commands as root and commands in Termux each sit behind a switch of their own**, off by
  default, per phone. `Run Shell`'s plain mode is removed, since a command as the app's own user
  could have switched the others on.
- **A shortcut may start a task only when the task allows it**; the app's own widgets carry a seal.
- **Variables can be protected** against imports, or locked against tasks as well.
- **The state export** takes no path from outside and runs at most once a minute.
- **A provider authority is pinned** to the app that first answered for it, with its signing key;
  “Forget pinned provider apps” clears the pins after an app was replaced on purpose.
- **Sister apps run a task through the provider's `run_task`**; the exported receiver is gone.

### Commands

- **Run Termux Shell** (`shell.termux`): any command line inside Termux, as Termux, with its
  output, error output and exit code kept in variables.
- **A command window** shows what a command prints while it runs.
- **Keep Awake** (`power.keep_awake`): holds the phone awake for the length of a run, so that a
  wait on an unplugged phone is not stretched by its sleep.
- **The Termux switch says at once when the permission is missing.** Switching “Allow tasks to run
  commands in Termux” on now checks whether Termux can really be asked. If Android has not granted
  “Run commands in Termux environment”, a dialog says so, requests the permission, and opens the
  app's settings when Android shows no prompt. A missing or too old Termux is named the same way.

### Share tiles

- **A share tile can start a task** instead of forwarding to an app. The task gets the share as
  variables: `%share_paths` (real paths, each quoted for a shell), `%share_count`,
  `%share_subject`.
- **A file in shared storage is passed in place**: its path is read back from the opened
  reference and checked against size and time. Only what has no such path — a screenshot shared
  from its preview — is copied, and the copy is deleted when the task ends.
- **Only the tile made for a task may start it**: the tile proves itself with a token the system
  vouches for, checked against this installation's own tile key.
- **The screen is “Share tiles”**, and its buttons read Create / Recreate / Update / Delete tile,
  so that nothing reads as if it acted on the app behind the tile.

### Connectivity

- **A VPN that comes or goes over an unchanged Wi-Fi is noticed.** The published state `vpn` used
  to change only together with the network under it, so a profile on `vpn=true` never fired. The
  monitor now also listens to the app's own default network and to VPN networks as such.

### UI

- **App language** is the first section of the UI page: English or Japanese, for this app alone.
- **The action editor's dialogs** are almost page-size.
- **A long text dialog** frames its text, scrolls it inside the frame and keeps its buttons at the
  very bottom.

### Japanese

- Every string added in these builds has its Japanese translation.

## 0.2.97+2026-11-23.00-46.g014a87d5+004 — 2026-11-24

Built on upstream `014a87d5` — OpenTasker **0.2.97**, the same base as `+001`. The database stays
at version 41. Builds `+002` and `+003` were steps on the way and were not released.

### Japanese

- **The whole app is translated into Japanese.** On a phone set to Japanese every screen, dialog,
  menu, toast, notification and widget text is Japanese; on any other language nothing changes.
- **Upstream's string resources** have a Japanese file each: `strings`, `action_catalog_strings`
  and `dynamic_surface_strings` — 3,082 strings, every key and every placeholder matched.
- **The fork's own text is translated by its English.** The fork's screens and its action
  catalogue hold their English as literals in the code, so they cannot be given resource ids
  without every upstream sync undoing it. A new `tr()` looks the literal up in a table — 4,069
  entries, at 1,719 places in the code — and shows the English where no entry exists.
- **The action catalogue is Japanese**: the name, description and category of every action, and
  the label and hint of every field. Values that are typed (`true`, `quiet / default / urgent`,
  a package name, a `%variable`) stay exactly as they are.
- **The action picker's search matches both languages** — the Japanese name and description as
  well as the English ones and the action's id.
- **Nothing stored is translated.** Text is translated where it is shown, never where it is saved
  or compared: task and variable names, option values, group keys and exported files are untouched.
- **A build with a gap fails.** A test compares the key sets — every resource key, every
  translated literal, the whole action catalogue and every colour role must have its Japanese.
- **Still English, on purpose**: action results and run-log lines, the conversion warnings of the
  Tasker / MacroDroid / bundle importers (they are stored and read back), and the phase texts of
  the satellite panel (they live in workspace variables). The 「健康」 screens keep their own
  English / Japanese switch, `%Band_Language`, independent of the phone's language.

### The UI page

- **Every section heading and every chip of the index carries the section's icon, in colour.**
  Seven colours, each with one meaning: yellow for what the app is, green for controls, light blue
  for words, heavy blue for the frame and its boxes, orange where the app reaches out, red for
  what resets, and rose for the one section about what flashes up and goes.
- **The seven colours are settable**, as seven rows under “This page”.
- **Chips are as wide as their content** — the fixed four-to-a-row grid is gone.
- **No two neighbouring sections share a colour** in the built-in order: Menus stands between
  Switches and Marks, Flash bubbles before Freeze bubbles, OCR before Import review. An order you
  dragged yourself is kept.
- **Menu icon colours moved off the ones that read alike**: run / connect is heavy green `#00A550`
  (was pure green), write is heavy blue `#0066FF`, person is light blue `#00B0FF` (was cyan), stop
  / block is rose `#FF3D7F` (was magenta). A colour you set yourself is kept.

### 「健康」

- **Blue is 2 and green is 3** on the 1–5 scale, in every graph and every rating — the two
  changed places. Each step keeps the ink that belongs to its fill: yellow on the blue, black on
  the green.
- Two explanations that named the good step by its colour say blue now.

## 0.2.97+2026-11-23.00-46.g014a87d5+001 — 2026-11-23

Built on upstream `014a87d5` — OpenTasker **0.2.97**, 20 commits past the base of `+036`. Upstream
moved its own version (code 98 → 99), so the build counter starts again at `+001`; the app still
updates in place over `+036`. The database stays at version 41.

### Home screen shortcuts

- **Upstream's shortcut upkeep is in, and this app's shortcuts are kept whole by it.** Upstream now
  follows the task list for the life of the process, tries again after a failed pass, and after a
  restore turns off a shortcut whose number now belongs to another task. As written it would have
  rebuilt every shortcut this app had made from a bare intent with the app icon — losing the
  task's own icon, its name and the app it opens. Here an update starts from the shortcut's own
  intent and leaves the icon alone.
- **A shortcut survives a re-import.** Importing a bundle over a task gives the task a new number,
  and since `+036` that turned its shortcut gray. A shortcut whose number is gone now moves to the
  one task that carries its name; it is turned off only when no such task exists.
- **A shortcut follows a rename** and comes back when a delete is undone, also when Android held
  the rename back at first.
- **Publish Shortcut** records the task's name with the shortcut, so a published shortcut comes
  back with its task as a pinned one does.

### Engine

- **Preflight previews the task a run would call**: a step that names a task is read as a number
  first, then the exact name, then the name ignoring case — so with `Foo` and `foo` side by side
  the preview shows the right one.

### Not taken from upstream

- Its fixes to renaming, copying and deleting one of two tasks whose names differ only in case, and
  to notification buttons on delete: they live in its reference rewriter, which this app's own
  task editor does not use — tasks here are referenced by name.
- Its snapshot-directory fixes are in the code but not in use: scheduled snapshots and their Setup
  rows are not part of this app.

## 0.2.96+2026-11-22.18-16.gcb3b4c60+036 — 2026-11-22

Built on upstream `cb3b4c60` — OpenTasker **0.2.96** plus its unreleased work up to 2026-11-22,
190 commits past the base of `+034`. Build `+035` was the sync alone and is contained in this one.
The database moves to version 41; an installed `+034` or older updates in place.

### New from upstream

- **Add Calendar Event** puts an event on a calendar you name, timed or all day, and leaves its id
  in `%event_id`. **Find Calendar Events** reads the events of a time window into `%event_count`,
  `%event_titles`, `%event_starts` and their companions.
- **Read Setting** reads one Android setting by name into a variable; a setting that is not there
  reads as empty, as in Tasker.
- **Write Setting** understands Tasker's toggle value and flips a 0/1 setting instead of writing
  the marker into it.
- **`work_profile`** is a new state — `available`, `paused` or `none` — that follows Android's work
  profile broadcasts.
- **Companion device profiles can fire**: Android is now asked to watch the paired device.
- **Bluetooth nearby** pages paired devices that do not advertise, which most phones do not with
  the screen off.
- **A media state that names an app matches**: media sessions are read through the notification
  listener.
- **Send Intent** may name a class that sits outside the target's package name.
- **The run log is indexed** by task and by execution, so its task filter and the start-up check
  for cut-off runs no longer read the whole table.
- **Backup and restore**: an encrypted snapshot can be restored from the picker; a restore that
  stops half-way is finished or undone at the next start; the plaintext copy a restore is staged
  from is overwritten before it is deleted; an old v1 encrypted backup is limited to 8 MB.
- **Home screen shortcuts made with Pin** take a task's new name and go dark when it is deleted.
- **Steps that run a task** are read exact name first, so renaming or deleting `Foo` no longer
  repoints a step that runs `foo`, and a task whose name is a number is protected.
- **Secret values no longer reach the logs through a name built from them** — a global named
  `%Cache_%Pin` is counted, not named, in the app log and the run's notes.
- **Every calendar preset** sets the all-day filter, so a context no longer stays "all-day only".
- **Counts read right for one**: "1 context", "1 action", "1 issue".

### Lists

- **Sort.** Profiles and Tasks have a sort pill beside the search field, Scenes one above the
  list. "Manual" is the list as arranged; "Name" and "Last edited" show a flat list. A sort is a
  view: no position, group or bundle order is written, and a line above the list says so. Each
  list remembers its choice.
- **Running.** A task's card says Running while it runs, also as a sub-task; so does every profile
  that runs it on enter, on exit or as its fallback — by name where the profile links by name.

### Actions

- **Get Location** has two new fields. *Accuracy wanted (m)*: a cached fix worse than this is not
  used and the wait goes on until one this good arrives; on timeout the best fix seen is still
  written, and `<prefix>Acc` says how good it was. *Hide the coordinates*: latitude and longitude
  are stored as sensitive and never shown in the run log. It is off unless switched on.
- Upstream's own Get Location is **not** included: it uses the id `location.get`, which is this
  app's action with its own arguments and variables.

### Engine

- **A clock set back, or a cooldown shortened, no longer holds a profile** for longer than one
  cooldown: a deadline further away than that is brought in and saved.
- **`%k(+1)` on a number stays arithmetic** when an array of the same name exists. Tasker's
  `%arr(+sep)` join, `%arr(1,3)`, `%arr(*)` and the `#?` / `$?` searches from upstream are otherwise
  available in variable expansion.
- **The Wi-Fi network name is read from the start of the service**, as before; upstream now reads
  it only while a profile asks, through a hook this app's service does not use.

### Settings

- **New profiles start on** — a switch in the Editor section of the UI settings page. Off by
  default; imports, templates and copies start off either way.

### Not taken from upstream

- Its Tasker array rework of Array Push, Pop and Process, Variable Clear by position and by JSON
  path, and Replace Text in place: this app's own versions of those actions stay.
- Giving a cooldown back when a run never starts.
- Airplane mode through the digital-assistant role. The three services for it are not in the
  manifest, so the app is not offered as an assistant; airplane mode goes through Shizuku.
- The "Variables this trigger provides" section of the event editor, and the reworded Inspector.

## 0.2.96+2026-11-13.00-28.g70b0571a+034 — 2026-11-22

Built on upstream `70b0571a` — OpenTasker **0.2.96** plus its unreleased work up to 2026-11-12,
the same base as `+030`. Builds `+031` to `+033` were steps on the way and are contained in this one.

### 携帯 — the workspace by command

- **`/projects`**, **`/profiles [filter]`** and **`/tasks [filter]`** in a SIM's Jami group list a relay
  phone's workspace: every project with its counts, profiles as ● on and ○ off, tasks grouped by
  project. A filter is a project, a word in the name, or `word @ project`. A long list arrives as
  several messages; a bare `/tasks` shows only the counts.
- **`/profile on|off|? name [@ project]`** switches a profile or shows its state, under the same
  checks as its switch in the app; the answer shows the state before and after, or the refusal.
- **`/run task [@ project]`** runs a task and answers when it starts and when it has ended, with the
  error if it failed.
- **`/version [app]`** answers with the installed builds of 白い熊 自由作業盤, 白い熊 GNU Jami and
  白い熊 メッセージ, or of any app by its name or package, with the time of its last update.
- A name that occurs in more than one project is given as `name @ project`, split at the last `@`
  with the spaces optional; an ambiguous name is refused with the projects it occurs in.
- New actions behind them: `workspace.list`, `workspace.find`, `workspace.profile`, `package.info`.

### 携帯 — remote updates that say what happened

- **`/install on`** imports a bundle and switches on every profile it carries, reporting each one;
  a plain `/install` names the profiles that arrived switched off.
- **An installed app is started again** after its update, and the answer says so.
- **On a rooted phone another app is installed through root**, with no confirmation. 自由作業盤's own
  update keeps the ordinary route, which is silent for it.
- **A confirmation nobody pressed** now answers with what to do: unlock that phone and tap once.
- **`/install` waits for a file for as long as its bytes keep arriving**, asking Jami for the real
  state, and resumes an interrupted transfer; a stall says how far it came and why.
- **A second `/install` for the same file**, sent while the first was still running, is declined.
- **After an update of Jami itself** the answer goes out as soon as Jami is connected again.
- **A reply that could not be sent is kept** and delivered on a later round, marked ⏱.
- **A file that has arrived in full is answered with “📦 … holding a verified copy”**, since the
  sender's “Sent” mark covers only the message.
- **Triggers that arrive while a patrol is running are queued**, not dropped: an event read a moment
  too late used to wait up to five minutes for the next trigger.
- The bundle for a relay phone carries the whole relay side, so a phone that lacked a task is made
  whole by one import.

### 携帯 — MMS

- **Pictures sent from the carried phone go out as MMS**: the step that hands a received picture on
  could never run before.
- **An MMS part carries its content type and name** in both directions, so a picture shows as a
  picture and not as a file called `part_0`.
- **A received MMS arrives as one message**, its text and its pictures together.
- The setup guide gained the always-connected setup of Jami on a relay phone, and a relay tells Jami
  to stay awake at every start.

### The black-yellow theme, applied in full

- **Every item has a colour role of its own**, about a hundred of them, each set on the UI page in
  the section of its item with a reset of its own, and all of them exported with the page. A role
  follows the foundation colours until it is set apart.
- **Menus**: every action row is a full-width outlined pill with an icon coloured by what the row
  does, a › where it opens something and red where it deletes; toggle rows carry the outlined
  switch; a clear divider separates groups.
- **The UI page** is a folding accordion with a chip index that jumps on a tap and reorders on a
  long-press, an icon on every row, dim-gold explanations with a left rule, pills that hug their
  label, and a Maintenance section with “Reset section order” and “Reset all colours”.
- **No filled button remains**: the sync buttons of 健康 and 言語島 and the buttons of the progress
  panel are outlined pills, and a button that deletes is marked one way everywhere.
- **Pickers and action lists** carry role-coloured icons.
- **A scene element that sets no colour of its own takes the theme**; the home-screen task widget and
  the app's notifications are coloured from roles; the window starts black in light mode too.

## 0.2.96+2026-11-13.00-28.g70b0571a+030 — 2026-11-22

Built on upstream `70b0571a` — OpenTasker **0.2.96** plus its unreleased work up to 2026-11-12,
the same base as `+027`. Builds `+028` and `+029` were steps on the way and are contained in this
one; `+030` fixes a self-update report that arrived without its version and parameters.

### 携帯 — call forwarding by command

- **`/fwd` in a SIM's Jami group** checks, sets and erases call forwarding on that SIM of a relay
  phone: `/fwd` shows all four kinds (all, busy, noanswer, away), `/fwd all` sets unconditional
  forwarding to the SIM's default target, `/fwd all +420…` to a given number, `/fwd all ?` shows one
  kind, `/fwd all off` erases one, `/fwd off` erases everything. `/fwd noanswer +420… 20` sets the
  ring time (5–30 s). `/forward` remains as an alias.
- The codes are those of T-Mobile CZ's network, which Odorik's SIMs use: set `**<code>*<number>*11#`,
  erase `##<code>#`, check `*#<code>#`. Only voice is forwarded, so SMS keep arriving on the SIM.
- **Every change is followed by a check**, and the network's own answer is what comes back.
- **A default forward target per SIM** in 「携帯の設定 -- [71][01]」, shown in 「携帯の設定確認 -- [71]」;
  a successful `/fwd all <number>` rewrites it.
- **The 20:00 heartbeat carries each SIM's unconditional forwarding**, and a forwarding that changed
  without a command is reported in a message of its own.

### 携帯 — remote updates of a relay phone

- **`/install`, typed as a reply to an `.apk` or `.json` sent into a SIM group**, installs the APK
  (白い熊 自由作業盤 itself, 白い熊 GNU Jami, any other app) or imports the bundle on that relay phone,
  and answers in the conversation with the result — for an APK, the new and the old version.
- A relay asks Jami to fetch such a file as soon as it is announced, so a large APK arrives without
  a tap on that phone.
- After a bundle import, 「携帯 ⇨ 起動 -- [71][71]」 runs. Overwritten profiles keep their on/off
  state and settings keep their values.
- The guide 「携帯の設定情報 -- [71]」 has a rewritten section 7 (calls) and a new section 10 (remote
  updates).

### Engine

- **New step `package.install`** — install or update an APK from a file through an installer session
  that asks for no user action. On Android 12+ an update of this app, or of an app it installed
  before, needs no tap; where a confirmation still appears, the accessibility service presses it.
  A copy of the APK is kept in `/sdcard/tmp`, a downgrade is refused with a plain message, and a
  build that is already installed is refused unless asked for.
- **A self-update reports after the restart.** The step stores a report task and its parameters
  before the app is replaced; the new process runs that task.
- **The engine restarts after every update of the app**, unless it had been stopped by hand.
  Until now an update left it down until the app was opened.
- **New step `workspace.import`** — import a bundle file with the Import screen's defaults, with
  the counts and warnings in variables.
- **`ussd.run` sends one code at a time on the whole phone**, so two SIM conversations or the daily
  check cannot have a code refused by colliding.
- **Setup tab: an optional “Install unknown apps” item** that opens this app's switch directly.
- New permission `UPDATE_PACKAGES_WITHOUT_USER_ACTION` (a normal permission, granted at install).

### Packaging

- One signed `arm64-v8a` APK: `shiroikuma-jiyusagyoban_0.2.96+2026-11-13.00-28.g70b0571a+030_arm64-v8a.apk`.

## 0.2.96+2026-11-13.00-28.g70b0571a+027 — 2026-11-20

Built on upstream `70b0571a` — OpenTasker **0.2.96** plus its unreleased work up to 2026-11-12,
the same base as `+026`.

### 言語島 — 聴く

- **An island lifts the moment its ⠿ handle is touched.** The handle used to need a long press
  before the row would move.
- **The island box scrolls under a held row.** While a dragged island is at the top or bottom edge
  of the box, the list scrolls beneath it — faster the further the finger pushes past the edge — so
  an island can travel past the rows that were visible when it was picked up, without being
  dropped, scrolled by hand and picked up again.
- **An island dragged past either end of the list drops at that end** instead of returning to where
  it started.
- The handle's touch area is larger (36 × 48 dp).

### Packaging

- One signed `arm64-v8a` APK: `shiroikuma-jiyusagyoban_0.2.96+2026-11-13.00-28.g70b0571a+027_arm64-v8a.apk`.

## 0.2.96+2026-11-13.00-28.g70b0571a+026 — 2026-11-19

Built on upstream `70b0571a` — OpenTasker **0.2.96** plus its unreleased work up to 2026-11-12,
226 upstream commits newer than the base of `+022`. Builds `+023` to `+025` were steps on the way
and are contained in this one.

### From upstream

- **New steps:** Multiple Variables Set, Text Length, Get Sunrise/Sunset Times, Profile Status,
  Beep, Play/Pause, Resume, Rewind, Fast Forward, Anchor.
- **Go To** (a labelled step, a step number, or within the block: top of loop, out of loop, end of
  If), **Stop Task**, a **Stop that hands a value back** with Run Task's **return variable**, and
  **For Each over values** (a written list or a range such as `1:5`). Upstream runs these in its
  task runner; here they are ported into the fork's own, with upstream's tests.
- **Tasker's built-in variables** (`%TIME`, `%DATE`, `%BATT`, `%SCREEN`, `%PACTIVE`, `%PENABLED`,
  `%TRUN` and others), filled in when nothing is stored under the name.
- **Profile matching:** a sensor's unknown or stand-in value no longer flips a profile, and a Time
  context's start and end can read a global such as `%Sunrise`.
- **Tasker import and export:** many more steps map across (Array Set, Get Clipboard, Sound Mode,
  Auto Brightness, Reboot, Delete File, Notify Sound, conditions joined by And/Or, plugin steps),
  and a step that stays a placeholder says why.
- **Safety:** signing keys of Termux and plugin targets pinned, NFC tags accepted only from the NFC
  service, deeply nested JSON refused before a parser recurses into it, secret-named values kept
  out of more places.
- **Build:** Gradle 9.9.1, Android Gradle Plugin 9.5.1, SQLCipher 4.20.0, Room 2.8.5.

### Where the fork keeps its own behaviour

Upstream moved its engine toward Tasker's own rules. These would have changed what existing tasks
do, so the fork keeps what it had:

- **An unset variable reads as nothing.** Upstream now leaves `%name` as written.
- **`~` and `!~` are the plain `*` wildcard.** Upstream added `/` alternatives, `+`, a leading `!`
  and case-folding.
- **A variable name written as `%target` is filled in**, so a task can write through a name held in
  a variable. A Run Task return variable written as one `%name` names that variable.
- **A switched-off flow marker stays paired**: switching off an If removes the test and lets its
  body run.
- **The fork's own Variable Clear, Split, Join, Convert and Array steps** keep their ids and
  arguments; upstream's new ones under the same ids are not registered.

### Fixes of the fork's own

- **A profile reload no longer re-runs profiles that were already on.** Any change to the profile
  table rebuilt every matcher, and a rebuilt matcher started "off": a state profile that was on ran
  its enter task again, and one whose edited conditions no longer matched never ran its exit task.
  A profile whose conditions did not change now keeps its matcher, and a rebuilt one remembers that
  the profile was on. Re-importing a profile therefore no longer runs its enter task as a side
  effect.
- **物理鍵 and 白い熊 臨電話:** while a SIP call rings in 臨電話, a short volume tap silences its
  ringer. 臨電話 announces its ring (`shiroikuma.rindenwa.RINGING`), and the key grabber answers a
  tap by calling 臨電話's `silence_ringer` door instead of handing the key back — Android's call
  layer swallows a volume key during a self-managed ring. The state is dropped after two minutes if
  臨電話 never says the ring ended. A ringing phone call is handled as before. Needs 臨電話
  `6.3.0-alpha+2026-11-09.14-07.g92318a24+035` or later.

### Not taken in

- Upstream's screens stay replaced by the fork's: delete-with-undo, the run log's variable
  inspector and the Health Connect setup row are not present.
- Per-line filling-in of intent extras and HTTP headers, and plugin-bundle arguments, remain in
  upstream's runner only.

### Packaging

- One signed `arm64-v8a` APK: `shiroikuma-jiyusagyoban_0.2.96+2026-11-13.00-28.g70b0571a+026_arm64-v8a.apk`.

## 0.2.96+2026-11-10.19-01.g2f677fa0+022 — 2026-11-19

Built on upstream `2f677fa0` — OpenTasker **0.2.96** plus its unreleased work since, the same base
as `+021`.

### Fixes

- **A provider call no longer leaves an earlier answer behind.** `provider.call` publishes a list of
  items as one array per field, and an answer with no items — or a call that failed — wrote no array
  at all. Arrays are shared between a task and the tasks it calls, so the arrays of the previous
  call under the same prefix stayed standing and the loop after the call walked them again. Every
  call now empties the arrays under its prefix before it asks.

  In 携帯 this made a message that arrived in one SIM's Jami chat be handled a second time as the
  next chat's: an incoming SMS was shown under two pseudo-SIMs, and a reply was sent from both SIMs
  of the relay.

### 携帯

- The two chat readers skip their loop when Jami returns nothing new.
- The send-result profile queues instead of skipping a result that arrives while the previous one is
  still being reported — two messages sent back to back used to lose one result, and the message
  stayed on “Sending…”.
- Send results are recovered: on every round a relay asks Messēji for the state of its last sends
  and reports whatever the phone at hand was not yet told. Each result is reported once; one that
  cannot be delivered is retried and given up after three failures. New tasks 「中継 結果報告」 and
  「中継 結果確認」.

### Packaging

- One signed `arm64-v8a` APK: `shiroikuma-jiyusagyoban_0.2.96+2026-11-10.19-01.g2f677fa0+022_arm64-v8a.apk`.

## 0.2.96+2026-11-10.19-01.g2f677fa0+021 — 2026-11-17

Built on upstream `2f677fa0` — OpenTasker **0.2.96** plus its unreleased work since, the same base
as `+018`. Builds `+019` and `+020` were steps on the way and are contained in this one.

### Setup

- **“Grant (Shizuku or root)” on the “Change configuration (locale)” item.** Android offers neither a
  dialog nor a settings page for `CHANGE_CONFIGURATION`, and the item used to print the `pm grant`
  command and stop there. The pill now runs it — through Shizuku when it is running and has granted
  access, otherwise through root (`su`) — and reports the route used, or exactly what was missing.
  With Shizuku running but access not yet given, it opens Shizuku's own access dialog.
- **The item is required only where it is used.** A phone none of whose tasks switch the locale
  lists it under the optional items; it no longer counts as pending there and the setup warning
  leaves it out.

### Forms and dialogs

- **A choice field can sort its options:** `"sort": "alpha"` puts entries that start with a digit
  first, then the rest alphabetically, untitled ones last; a `"none"` entry stays on top. Meant for
  long lists read from an array, such as conversations.
- **Badges in a text dialog's markup:** `{badge:TEXT|#fill|#ink|#border}` inside a line draws that
  badge in full colour, the way a form's badge preview does.

### Actions

- **Badge Picture (PNG)** (`image.badge`): draws a badge — short text on a fill, with a border — as
  a square PNG for use as a round avatar. The badge is scaled so that its rounded corners end just
  inside the inscribed circle and the rest is black, so an app that shows the picture in a circle
  cuts nothing off. Arguments: text, fill, text and border colours, directory, file name, size
  (512 px by default), background, result variable.

### 携帯

- The conversation pickers of the settings task are sorted, SIM chats (named by number) first.
- The check page draws each pseudo-SIM's badge in its colours.
- New task 「携帯のバッジ書き出し -- [71]」: writes every pseudo-SIM's badge as a PNG into a directory
  picked on the phone, named after the pseudo-SIM, ready to be set as the icon of that SIM's Jami
  group.

### Packaging

- One signed `arm64-v8a` APK: `shiroikuma-jiyusagyoban_0.2.96+2026-11-10.19-01.g2f677fa0+021_arm64-v8a.apk`.

## 0.2.96+2026-11-10.19-01.g2f677fa0+018 — 2026-11-17

Built on upstream `2f677fa0` — OpenTasker **0.2.96** plus its unreleased work since, the same base
as `+005`.

### 言語島

- **語彙, a personal vocabulary reference.** Terms with reading, translation, note and example
  sentences, kept per island (Room v40: the table `gengoshima_vocab`, and `vocabId` on a sentence
  that is an example of a term). Island tabs in the paper-tab shape with 全部 first, both
  directions (日→英 and a true 英→日 reverse index), search over term, reading, meaning, note and
  examples, a one-line list and a full-card view, and listings that are sorted and split under
  foldable headings.
- **Terms are edited by hand** as well as imported: translation, reading, note, island, examples.
- **取り込む, the paste import.** A line-oriented text format (`島:` / `語:` / `例:` / `注:` / `文:`,
  with ASCII aliases) files terms and sentences into islands in one run; a translation is
  mandatory, and a faulty line is reported with its number rather than dropped. Three ways in — the
  import dialog, a share target for plain text, and the adb bridge broadcast `GENGOSHIMA_IMPORT`.
  The format is specified in `docs/gengoshima-import-format.md`.
- **The lookup door to 白い熊の辞書** on this side: the cards read a cached answer per term, so
  browsing never wakes the dictionary.
- New actions `gengoshima.vocab` and `gengoshima.import`, with their tiles on the 言語島 board.

### 携帯 — the SMS bridge over Jami

- **Dialing is asked for in Setup.** The item “Phone (SIMs and numbers)” now also requests
  `CALL_PHONE`. Run USSD needed it and nothing asked for it, so `/balance`, `/forward` and `/ussd`
  failed on every freshly set-up relay.
- **Export Project (clean)** (`project.export`). Writes one project — its tasks, profiles and scenes
  with their notes and groups, and no variables — as an importable bundle
  `<stem>_<yyyy-MM-dd_HH-mm-ss>.json` into a directory. Settings live in variables, so this is the
  clean setup a second phone imports.
- **Pick Directory** (`dialog.pickdir`). Opens the system directory picker from a task and stores
  the chosen directory's path; cancelling stores an empty value.

### Dialogs

- **A literal span in the text-dialog markup.** Text between back quotes is not read as markup and
  is set in a fixed-width face, so a code such as `**21*…#` keeps all its asterisks.
- **Colour sliders in forms.** Every colour field of `dialog.form` has R, G and B sliders under the
  hex box; a badge preview follows the thumb.

### Setup and 健康

- **A warning for switched-off setup items** that the app needs.
- **健康:** a note on the board while a night's sleep data is being held back.

## 0.2.96+2026-11-10.19-01.g2f677fa0+005 — 2026-11-13

Built on upstream `2f677fa0` — OpenTasker **0.2.96** plus its unreleased work since, the same base
as `+002`.

### Recording

- **A recording is never invisible again.** For as long as the voice recorder (`audio.record.start`)
  holds the microphone, the app shows an ongoing notification, “録音中 · Recording”, with a running
  timer in the status bar. A tap stops the recording and saves it, exactly as `audio.record.stop`
  does. The channel is silent, so no sound lands in the recording, and a notification left over
  from a killed process is cleared at the next start. Before this the recorder's only sign of life
  was one buzz at the start, and EMUI draws no microphone indicator of its own — a stray long press
  of volume-down recorded for nine hours unnoticed.

### 通知明滅

- **A kill-all icon on the wakedance.** Bottom right, right-aligned over its label; a tap runs the
  kill-all task and puts the screen to sleep at once.

## 0.2.96+2026-11-10.19-01.g2f677fa0+002 — 2026-11-10

Built on upstream `2f677fa0` — OpenTasker **0.2.96** plus its unreleased work since, the same base
as `+001`.

### UI & theming

- **Switches are black-yellow now, and never filled.** Every switch in the app — the UI page, the
  task, action and condition editors, the monitor, the scene library, scene toggle elements, the
  widget editor and the band clock — is one shared `ThemedSwitch` in place of Material's. Both
  states are a 2 dp outlined track with a small solid dot: **on** is the accent (#FFFF00) with the
  dot on the right, **off** the accent dimmed to an opaque 55 % (#8C8C00) with the dot on the left.
  The dot keeps one size in both states (Material grows it when on), the track stays black, and a
  disabled switch fades further to 38 %. It follows a changed accent colour.

## 0.2.96+2026-11-10.19-01.g2f677fa0+001 — 2026-11-10

Built on upstream `2f677fa0` — OpenTasker **0.2.96** plus its unreleased work since (127 upstream
commits after `+145`'s `a3b4fda4`). The build counter restarts at `+001` because upstream's own
version code moved 96 → 98; the version code (980001) still rises, so it installs as an update.

### 健康 — sync

- **One sync, owned by the app, not by a window.** Sync in the report now opens the same sync
  dialog as the board and runs the full sync itself. Its buttons say what they do: **Close** when
  idle; while a sync runs, **Hide** (the sync keeps going) and a red **Cancel** (stops it, closes
  the Bluetooth link properly, records it as cancelled). Back and tapping outside do the same as
  Close / Hide.
- **A hidden sync is never lost.** An ongoing notification, “健康: sync running”, reopens the dialog
  on the running sync, and so does pressing Sync again in the report or on the board — never a
  second run. When it ends the notification becomes “健康: sync finished”, with the result and how
  many times the link was cut.
- **A cut Bluetooth link restarts the sync instead of losing data.** The phone's own Bluetooth stack
  crashes in its HID host while the watch is connected, which surfaced as “Broken pipe” and silently
  cost parts of a sync (sleep, the dictionary, ECG). Each cut is now a red, bold line in the running
  dialog with a red-framed banner at the top, and the sync waits for Bluetooth and restarts, up to
  ten tries.

### 健康 — nights and the night score

- **Sleeps are joined into nights.** A mid-night snapshot stored under the same bed time is dropped
  rather than added (one night had read 13 h asleep); two sleeps under two hours apart are one night,
  the time between shown as awake; and back to bed before 10:00 joins the night before, even when the
  watch files it as a nap. Unstaged sleep counts as asleep.
- **The night score is reworked:** the cells are weighted, illness caps the score, time awake after
  falling asleep counts, and `*` / `!` mark a capped or a doubtful night.

### Engine and sister apps

- **RUN_TASK_WITH_TARGET** runs a task with the app it is about in `%pkg` and `%label` — what
  白い熊 応用管理's 起動マネージャー button sends.
- **A new `ui.type` action** types into a field through the accessibility service (Japanese
  included); **`ui.click` can be held to one app's windows** and told to skip input fields.
- **Conditions are read before they are filled in** (from upstream): an If or a loop compares each
  side as a value, so a text message reading `true ||` can no longer turn a condition true, nor name
  another variable to read it.
- **Bluetooth connect and disconnect triggers reach Android 12 and older** (from upstream): the
  receiver used to shut out the Bluetooth app's own broadcasts there.

### UI

- **The UI page's action rows are pills**, and every row has minimal padding.

### From upstream (0.2.95, 0.2.96 and after)

- New actions: **Run Shizuku Script** (an approved script, by hash), **Toggle Wi-Fi Hotspot**
  (Shizuku, Android 11+), **Connect or Disconnect VPN** (WireGuard / Tailscale). The fork's own Set
  Wallpaper stays; it now also accepts upstream's `target` for `where`.
- New contexts: an incoming call, a Bluetooth device nearby, and twilight for sun contexts (civil,
  nautical, astronomical or any angle).
- Security: text from outside the phone is never expanded as a template, logs redact more
  credential names, and local backups stay out of device-to-device transfer.
- Many fixes: scene buttons and Locale fires run their tasks again, an interrupted Say ends at once,
  a delayed lock is noticed, all-day calendar events last until the day ends, Play Sound opens a
  file with `#` or `?` in its name, and Tasker import/export reads and writes Tasker's real layouts.
- Not taken: upstream's rewrites of the screens the fork replaced (its Run Task Inputs editor, its
  new Setup rows) and its music/alarm rewrite of Play Sound, which would drop the notification,
  ring and system streams 通知明滅 uses.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+145 — 2026-11-07

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+140`.

### 健康

- **A night's wake time can be corrected.** Next to 🛏 “就寝時刻を直す” in a night's dialog, a ☀
  “起床時刻を直す” / “Woke at…” pill opens the same date-and-time dialog. A later wake time adds the gap
  as unstaged sleep (counted in length and asleep minutes, never in deep, REM or their share); an
  earlier one trims the back of the night. Bedtime and wake time apply together, so the sleep cell,
  the sleep score, the night score and regularity all follow the corrected night; measured values
  stay what the watch recorded. The time must fall on that row's morning, after the start, within
  18 hours and not in the future. Corrections live in `night_ends`, which is in the settings backup.
- **Table values open their history pages**, and the night register keeps its scroll position.

### Engine

- **A profile's minute interval may name a variable** (e.g. `%WD_Interval`), so a project's 01 task
  decides how often its profile fires.
- **Get Device State has a `network` value:** `true` when a real network (Wi-Fi, mobile, Ethernet —
  never the VPN) carries Android's own VALIDATED mark. It tells “no network at all” apart from “the
  tunnel is broken”.
- **Send Intent's reply mode also matches replies by `request_id`**, sent alongside `reply_id`, for
  sister apps whose contract echoes that name (白い熊 考直's VPN guard receiver).
- **The run trace is `run-trace.txt`, never a `.log`** — EMUI's nightly clean-up deletes `*.log` under
  `Android/data`. Old files are migrated on start, and the file is reopened for every line, so a
  trace deleted under the writer is simply recreated.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+140 — 2026-11-03

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+139`.

### 健康

- **Lowest heart rate has its own history page.** The night table's `Low HR` was the one cell of the
  night score with no page behind it, so its **Graph** pill on the score weights page was missing. It
  is now a marker of its own (`LOWEST_HR`): each night's lowest heart rate in bpm, in the heart-rate
  colour, graded on Jensen's decades exactly as the table's cell is. Display-only — it is never
  counted by the 回復 headline. A test fails if any score cell is left without a history page.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+139 — 2026-11-03

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+133`.

### 健康 — the night score

- **A 0–100 score as the night table's first column.** Each graded cell of the row (blood pressure,
  skin temperature, night HR, bed HR, HR swing, night curve, asleep, deep, deep+REM, low HR, HRV,
  breaths, SpO₂) is turned into points by its own 1–5 step (1 = 100 … 5 = 0, 25 a step) and the
  score is their weighted mean, painted in the nearest step — so it never disagrees with the colours
  beside it. Empty cells are left out and the rest renormalised; the score is marked `*` (partial),
  and below half the weight it is a dash. How you woke is not a component.
- **Score weights page** (⚖ pill above the table, or from a breakdown): a 0–30 slider per cell with
  its share, its default and the reasoning for it, its own rank correlation with how you woke, and a
  **Graph** pill to that cell's history page (Back returns to the weights page). **Back to defaults**
  restores them. A slider writes on release; weights are stored in `night_score_weights` (only the
  ones moved off their defaults) and are part of the settings backup.
- **Calibration:** the score's Spearman correlation with your 1–5 ratings, with its 95 % interval
  (Fisher, with the 1.06 Spearman correction) and the number of nights, updating live while a slider
  is dragged. **Suggest from my ratings** proposes weights halfway between the defaults and each
  cell's own positive correlation, shows old → new and the resulting correlation, and applies only on
  **Apply**.
- **Trend card** above the table: the last 30 nights as dots in their step's colour with the 7-night
  median line, and last night's score.
- **Breakdown dialog** on tapping a score: every cell's step, points, weight share and contribution,
  and what was not measured.
- **The 回復 card** carries the newest night's score; tapping it opens the register.

### 健康 — sync, nights, weight

- **The sync dialog opens idle**, with pills for an ordinary sync, **walks and lifting** (the last 30
  days), **full sync** and **sync state**, each with an ⓘ explanation in its own thin yellow frame.
  While it runs, the phase lines scroll inside a yellow-framed portal with a step bar, an overall bar
  and a step counter, following the sync runner's live progress (it used to sit at 0 % for 50 seconds
  and then jump to the end). All its text is yellow.
- **A short night is a row of the night table** — a three-hour night came up as an empty line,
  because the table used the four-hour floor that exists for the nocturnal-HR window. Short nights are
  shown with no nocturnal HR and are kept out of the baselines.
- **A night's start can be corrected by hand** (a bedtime pill in the rating dialog): an earlier start
  adds the gap as *asleep, unstaged* — counted in time asleep, left out of the deep/REM share — and a
  later one trims the front. Stored per morning in `night_starts`, in the settings backup.
- **The weight dialog opens today at the current minute**, not 07:00; a past day still opens at 07:00.

### UI

- **Outlined pills everywhere.** `ui/components/Pills.kt` replaces Material's `Button`,
  `OutlinedButton` and `TextButton` across the app: never filled; the main action of a block has a
  3 dp yellow frame and bold text, every other action a 1.25 dp frame; a coloured (e.g. destructive)
  button lends its colour to the frame and the text. Bare-text buttons (Cancel, No, Clear) are pills
  too, in yellow, and dialog hints are yellow rather than blue or white.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+133 — 2026-11-02

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+113`.

### 携帯 — SMS over Jami, the actions it needs

- **Call Provider** (`provider.call`): `ContentResolver.call` on another app's provider, with up to
  eight typed extras (an `array` extra is split on `|` into a String[], empty items kept), optional
  read grants on content URIs, and the result flattened into variables — String[] results become
  arrays `%<prefix>_<key>`, a list of Bundles becomes `%<prefix>_items_<field>`, and a returned file
  descriptor is copied into a local file whose path is returned. It is how the 携帯 bundle talks to
  白い熊 GNU Jami's and 白い熊 Messēji's caller-verified bridges.
- **SIM Status** (`sim.status`): for a slot, the operator, service state, signal, roaming, the card's
  number and name, and whether the card is switched off.
- **Run USSD** (`ussd.run`): sends a USSD code on a chosen SIM and puts the reply text into a variable.
- **Copy From URI** (`file.from_uri`): a granted content URI into a local file.
- **Form Dialog** (`dialog.form`): one dialog with labelled text, colour, badge and choice fields, each
  with an info note and a hint; every field is prefilled from its variable (or a default) and written
  back only on OK; choice fields take their options from arrays and show them as pills, and a choice
  with a blank label shows “(無題 / untitled) · <id>”.
- **Notification trigger** passes `%NOTIF_KEY`, and **Dismiss Notification** takes a `key` to dismiss
  that one notification.
- **Setup** has a “Phone (SIMs and numbers)” permission row (READ_PHONE_STATE and READ_PHONE_NUMBERS).

### Engine

- **Run trace**: every task run and every collision decision is appended to
  `Android/data/<package>/files/trace/run-trace.log`, capped and rotated — EMUI keeps no app log lines
  in logcat, so this is the record of what ran and what was refused.
- **A condition with one empty side compares as an empty value.** `%list !~ *|3|*` with `%list` empty
  came out false, because the condition is expanded before it is parsed and the parser gave up on the
  blank side; the relay therefore skipped every received SMS. Only a condition with both sides empty
  still fails.
- **`%arr(N)` reads the array** even when a plain variable of the same name exists (as `text.match`
  leaves behind).
- **A profile set to both maxima is never throttled** (8 active, 32 per burst): no active cap, no burst
  cap, no circuit breaker. 通知明滅 had started only 33 of 64 notification runs when a burst of Jami
  results and a Messēji message tripped the burst limit and the circuit shut the profile for a minute.
  Every refusal is now written to the run trace.
- **The foreground app follows the focused window.** The accessibility service also listens to window
  changes and takes the package of the focused application window, so a return to the launcher no
  longer leaves `%APP_PACKAGE` on the last app (it read Messēji over the home screen, and 通知明滅
  swallowed Messēji's flash).

### Bundles and import

- **An overwritten task, profile or scene keeps its position** on the phone when a bundle is imported.
- **Bundles carry a profile's run limits** (`maxActiveExecutions`, `burstLimit`), so the setting
  survives export and import.

### UI

- **Pill buttons**: dialog text buttons across the app are filled or outlined pills.
- **Form labels are visible** in every theme (they took the surrounding content colour).
- **健康: weight can be entered and edited for past dates.**

## 0.2.94+2026-09-30.11-19.ga3b4fda4+113 — 2026-10-31

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+112`.

### 電池線 — the charging flame’s memory runaway

- **The charging flame no longer grows the app past 2 GB.** Each comet body was blurred anew on
  every frame; the GPU renderer gives such a blur its own offscreen buffer sized to the visible part
  of the comet, and because the comets slide past the ends of the line that size changed every frame,
  so a new buffer was made each time — over 10 000 of them (322 MB of GPU memory) while charging with
  the screen on, with the render thread busy blurring. The body is now blurred once into a cached
  image and stamped each frame; the flame looks the same. Measured afterwards: about 130–170 MB in
  total, graphics flat at 22–29 MB, render-thread CPU down from about 50 % to 17 %.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+112 — 2026-10-31

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+110`.

### 凍結融解 — launcher tasks straight into 白い熊 雷起動盤

- **Make Launcher Tasks copies what it made**: the names of the tasks a run created go on the
  clipboard, and 白い熊 雷起動盤’s new 「貼り付け」 add item (14.3.7+014) turns them into launcher
  shortcuts — the same icon, name and target app as a manual pick — without opening the shortcut
  picker. Several new tasks are added one after another. Nothing is copied when nothing was created.
- **Copy Launcher Shortcut** (`tasks.copyshortcut`), shipped as the task
  「貼り付け用に写す -- [1707][7107][076]」: the apps that have a launcher task, in the generator’s icon
  grid; one tap copies that app’s task for 「貼り付け」 and closes the dialog.
- **The shortcut picker can be skipped**: a launcher that names a task in
  `shiroikuma.jiyusagyoban.extra.TASK_NAME` gets its shortcut back at once; an unknown name cancels
  silently, and the launcher reports it.
- The one-tap app grid now shows a tile for an app whose task outlived its install.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+110 — 2026-10-30

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+107`.

### 健康 — body weight

- **A weight pill under the morning note**: tap it, type the weight in kg (comma or dot), and it is
  recorded with the time. Blank deletes today’s weighing. Stored in its own table (Room schema 39)
  and carried in the health backup.
- **The night table** shows the day’s latest weighing as its last column.
- **The 運動と回復 calendar is one box per day**: the rating fills it, the date sits in a black box
  at the top-left, the weight in a yellow-ringed chip at the bottom. Today has a yellow date box and
  a thick yellow frame. The training-load bar under each tile is no longer drawn; the sessions are
  still listed below the calendar.

### Actions

- **Open App Notification** (`notify.open`): opens another app’s newest notification exactly as a
  tap would — optionally only one whose title or body contains a text — and can turn the screen on
  first. Needs notification access.
- **Play Sound** loops (`loop`), stops itself after a time (`seconds`) and can be named (`name`);
  **Stop Sound** with a name stops that player.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+107 — 2026-10-28

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+106`.

### 健康 — the night table

- **Blood pressure is split in two, each half on its own grade**: systolic on the left, graded on
  the systolic ladder (< 120 / 130 / 140 / 160), diastolic on the right on the diastolic ladder
  (< 80 / 85 / 90 / 100). One colour for the pair hid which pressure was the problem — 129/95 read
  “high” for the diastolic alone. The halves meet square, as the blood-pressure bars’ do, and where
  both fall in one grade a thin splitter in the grade’s own ink keeps them apart, so the split never
  depends on hue.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+106 — 2026-10-27

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+100`.

### 言語島 — the sentence editor

- **Every card plays both recordings**: EN (or CS) and 日本語 pills; tap again to stop, starting one
  stops the other, and the pill returns to ▶ when the sentence ends.
- **The source and the Japanese each have their own edit pill**, replacing the one dialog for both.
  An edited source waits to be translated; edited Japanese is kept exactly as written and waits to
  be re-split, the readings staying on the same words.
- **The state is a coloured border and a word**: orange “to translate”, blue “to re-split”, yellow
  “to voice”, red “failed”, plus marks for “to 暗記”, “hand-written” and “split by hand”.
- **The word editor**: tap a word to set its furigana (the voice says what the furigana says), cut it
  in two (the readings shared out when one half is kana), or join it with the next.
- **A sentence split by hand stays split** — no run, register change or voice check re-splits it
  (Room schema 38, `wordsEdited`); translate again and re-split ask before discarding the work.
- **One finish pill per sentence** — 仕上げる / 声にする / 暗記へ — runs that sentence alone with the
  page open; the ⋯ menu offers split only, translate again, re-split, re-voice both, update in 暗記.
- **Island pills** finish every sentence of the island that needs it, or re-send the whole island
  to 暗記; a line shows the running step and opens the progress window.

### 言語島 — the voice

- **Sumo is voiced “Smaw” and Sumodo “Smaw-daw”** in English (Sumō, Sumōdō and the dictation
  spellings Smaw/Smawdaw too), the spelling 白い熊 chose by ear from four rendered with the cards'
  own voice. Only the voice reads the respelling; the sentence, the screens and 暗記 keep their own.
  19 recordings re-voiced and sent to 暗記.
- **A space beside Japanese is closed after translation**: 「1968 年」 paused at the space and read 年
  as とし; both affected sentences fixed and re-voiced, which also gives them furigana again.
- **Duplicates removed** from 相撲 (35 copies), the island renumbered and 暗記 told.
- The tokens bridge (`GENGOSHIMA_TOKENS`) can delete sentences and correct the English (`newEn`).

### 健康

- **HRV shows one decimal** on the recovery card and in the session register.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+100 — 2026-10-26

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+077`.

### 健康 — one grade per number

- **Every screen grades a reading the same way.** The night table, 平常との差, the 回復 card, the
  health index and the history pages all draw one 1–5 grade per number. Published ladders where they
  exist — time asleep (NSF/AASM), nocturnal, resting and lowest heart rate (Jensen's decades), blood
  oxygen, blood pressure (ESH 2018), HRV, steps, arterial stiffness, and 体感 as tapped — and the
  person's own preceding nights for the rest (skin temperature, deep, deep+REM, going-to-bed rate,
  the night's swing, breathing). A 10-hour night is “Bad” on every screen, not red in one and
  “usual” in another.
- **The headline counts readings graded bad**, and names them; each night-table row counts the same.
- **HRV is graded on fixed edges** (45 ms best, 15 ms worst) everywhere, instead of against the
  person's own nights in the table.
- **Health index:** each part is scored through its grade's own ladder; sleep is time asleep from the
  last real night — a morning nap had scored it 0 — and no longer blends in deep+REM; the band word
  fits (“Standard” printed as “Standarc”).
- **Morning readings taken in bed count.** A cuff or stiffness reading up to 3 h before the watch
  ends the night belongs to that morning; a 07:00 reading against a 07:39 wake-up was dropped.

### 健康 — screens

- **Blood pressure bars:** one wide bar per reading, systolic and diastolic halves graded separately
  with the numbers inside, a splitter where both grades match; export to TXT (plain or clinical) or
  CSV, newest or oldest first.
- **Blood pressure in the night table** as its first column, ESH-graded, with its own ⓘ section.
- **Both pressure rows of 平常との差 open the one blood-pressure page.**
- **Skin temperature page:** one bar per night with its value and its grade's colour; every history
  page colours each night as the night table does.
- **Resting heart rate and arterial stiffness** get bar charts and detail pages; the resting-rate bars
  use the same ladder as everything else.
- **平常との差 and the strip** gain blood pressure, the watch's resting rate, SpO₂, stiffness and steps.
- **HRV page: “The science of HRV”** — what RMSSD measures, how this app computes it (Malik's 20 %
  rule, the nightly median), what moves it, what it means, how to read a run of nights, how it is
  graded, its limits, and twelve sources; every section folds, closed by default.
- HRV comes from the beat-to-beat RMSSD (the Watch D3 sends no RR panel).

### 衛星

- **The forecast is built 10 minutes before the sync that asks for it** — the first sync more than
  24 h after the watch last took one — and a sync waits (up to 20 min) for a build in progress, so
  the watch always takes a set about 10 minutes old and never yesterday's.

### 言語島

- **Furigana and voice agree.** Each sentence's furigana is checked against what VOICEVOX actually
  read; a word read otherwise is given its furigana as the spoken reading and re-voiced, a number
  takes the spoken form. 34 words in 29 sentences were corrected this way.
- **Listening:** “pause after each sentence” is a pill (thin yellow off, a check-mark on); a resume
  toggle keeps the session and reopens the chosen islands where they were left.
- **Word lookup opens 白い熊の辞書 directly.**
- **A correction bridge** (`GENGOSHIMA_TOKENS`) changes named sentences' words — and, newly, their
  Japanese — re-voices what changed and syncs it to 暗記.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+077 — 2026-10-22

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+075`.

### Automation

- **Bluetooth Audio Device** (`bluetooth.audio`), a new action for one paired headset, chosen by
  address. Four modes: **check** stores 1 or 0; **connect**, **disconnect** and **toggle** do
  nothing when the device is already in the wanted state, and otherwise ask both its A2DP and
  Headset profiles and wait up to `wait` seconds (default 10, at most 60) for the change.
- Every mode flashes its result with the device's name — "… CONNECTED", "… NOT CONNECTED",
  "… disconnected", "… already CONNECTED" — unless `flash` is `false`.
- It never fails the task: the outcome goes into `var` as `connected`, `disconnected`, `asked`
  (asked, but no change within the wait) or `failed: <why>`.
- Needs only the Bluetooth (nearby devices) permission. The action count is now 216.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+075 — 2026-10-21

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+066`.

### 言語島

- **Pause after each sentence** while listening: a chip under the header, 文ごとに止める, off at every
  new session. The player holds at the end of each sentence, still showing it, and play goes on to
  the next one. A bar at the foot fills over the whole sentence — its repeats, its English and the
  pauses between — and stands full while it holds, so it is plain that play will not repeat it.
- **Long recordings.** One press of the walk-capture key now records as long as it needs to: the 28 s
  auto-split is gone, a 60 ms tick marks the clip becoming a long recording, and it stops at 4 h or
  200 MB free. The header is synced every 5 s and a recording cut off by a kill is salvaged on the
  next start. kxkb takes long clips alone and offers them as a recording to keep or to split.

### 健康 and the watch

- **The pairing watch.** The watch's bond is read every minute; an unpairing is confirmed after 5 s and
  its evidence saved at once (bonded devices, the Bluetooth and companion-device state, logcat from
  before the loss) to `bond-lost_<stamp>.txt`, with an ongoing notification whose tap reconnects.
- **The satellite forecast is built 30 minutes before the watch asks for it** — at the first sync more
  than 24 h after it took the last set — so the set it takes is about 30 minutes old. A failed build
  retries every 30 minutes; the nightly build is gone; the plan survives updates and reboots.
- **The dashboard** says how far back one sync reached ("Watch answered from up to N h back in one
  sync") and, on a line of its own, how much history is held and since when.
- **Skin temperature is graded 1–5** in 平常との差, as in the night table: cooler towards 1, warmer
  towards 5.

### Automation

- **The key-grab watchdog.** A vol-down grab that died is noticed and rebound; binds time out instead
  of hanging, and every bind, loss and rebind is logged to `keygrab-log.txt`.
- **凍結融解: one pass for a new app** — the app picker offers 起動作業を作る and 凍結泡を出す, both
  ticked, so a newly chosen app gets its launch task and its freeze bubble together.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+066 — 2026-10-18

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+065`.

### 健康

- **Skin temperature opens its history page** from "Against your own normal", like every other row:
  it had no per-night series, so its row opened nothing. The page is drawn in the temperature colour;
  while the first five nights are collected it says "no baseline yet — night N of 5" and prints no
  usual value or differences, and it has no "best nights" list — the coolest night is not the best.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+065 — 2026-10-18

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+063`.

### 健康: the Watch D3's skin temperature as a nightly cue

- **The D3's skin temperature reaches the recovery cue** the Hume band's fed: the report now hands it
  to the shared recovery code as `TEMPERATURE`, where before only steps, heart rate and blood oxygen
  went. Each night's value is the median skin temperature while asleep, compared only with your own
  nights — never as a body temperature, which a wrist cannot give.
- **Temperature counts its own nights.** Its baseline confidence comes from the nights that have a
  skin temperature, not from every night on record — otherwise the Band's and the Hume band's nights,
  which have none, would make one D3 night look like an established normal.
- **The first five nights are yellow:** a value, no grade yet ("no baseline yet — night N of 5").
- **Graded 1–5** from the sixth night: 3 inside your usual range, 4 and 5 warmer, 2 and 1 cooler.
  Only warmth is adverse and only two warm nights in a row raise the sustained note; a cool night is
  coloured, never counted.
- **Off-wrist readings below 31 °C are left out** of the night (the watch off the wrist read 29.9 and
  30.6 °C; worn, its lowest was 31.3, outdoors).
- **Shown in three places, first in each:** the "Skin °C" / 「皮膚温 ℃」 column of the night table,
  the first row of "Against your own normal", and the first line of the Health Index card — beside
  the index, with no weight in it. The strip grades distance from normal, as all its rows do.
- **Fixed:** an unjudged temperature was turned into "usual" whenever the night before was not
  warm, so a first night would have read "usual 33.7 °C".

## 0.2.94+2026-09-30.11-19.ga3b4fda4+063 — 2026-10-18

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+045`.

### 健康: the HUAWEI WATCH D3 replaces the Band 11 Pro

- **Per-device Huawei settings.** `HuaweiSettings` is keyed by Bluetooth address — bind, name, locale,
  faces, file-pull timing and capabilities per device; the Band keeps its original prefs file.
  `huawei.pair make_active` chooses the device that tasks without an address talk to, and each device
  has its own sync window. The device picker lists bonded `HUAWEI WATCH` devices.
- **Capabilities kept, not thrown away.** `HuaweiCapabilities` decodes SupportedServices,
  SupportedCommands and ExpandCapability and stores them per device; `huawei.probe full=true` asks
  every service, every command and the expand bitmap.
- **The Hume history is never pruned again** (`BandPruneWorker` is cancelled at startup).
- **Health's reconnect, replayed.** The D3's data dictionary (`0x34/0x01`) acknowledged every query and
  answered none until the sync replayed Huawei Health's whole reconnect: `HuaweiD3Reconnect` sends its
  ~30 commands in Health's order, including the CZ country feature file (`assets/huawei`, upload slot
  `0x0F`). The first run brought 1 771 values, all 30 classes answering.
- **The data dictionary.** `HuaweiDictionary` asks every class Health asks about, pages each one and
  acknowledges as Health does. Named fields become `bp_systolic` / `bp_diastolic` / `bp_pulse` /
  `skin_temp` / `pwv` / `pwv_grade` / `pwv_hr`; everything else is kept as `dict_<class>_<field>`.
- **ECG.** `HuaweiEcg` parses `ecg_analysis_data.bin` (500 Hz float32 per recording) into the new
  `huawei_ecg` table (**Room schema 37**, migration replayed `--all`), with `ecg_verdict` / `ecg_hr`
  samples; the table travels in the health backup.
- **Settings for the D3:** skin temperature (`0x07/0x2A`), arrhythmia detection and alerts, ECG and
  arterial-stiffness activation, and the D3 forms of apnea and stress.
- **The Huawei account ID is private.** It left the code for `HuaweiSettings.accountId`, handed over
  from 健康の設定 as the new `account` argument of `huawei.pair` and `huawei.sync`; without one the
  account steps are skipped. It was purged from the repository's history.
- **Faces:** the D3 enforces the signed store record (an edited face is refused with 100014); test
  switches (`record`, `mode`) for that check, and `scripts/sumoji-build-d3.py` for the 408 × 480 layout.
- **The app speaks of the watch.** About 280 strings across the Huawei screens, the comparison screen,
  the `huawei.*` editor texts and the sync messages now name the Watch D3 (facts measured only on the
  Band stay marked as the Band 11 Pro's). The board's tiles open the renamed tasks, its title is
  HUAWEI WATCH D3, the comparison window is 機器比較 and the faces window opens the D3 library.
- **Live-session tooling:** `scripts/huawei-capture-session.py` and `scripts/huawei-capture-analyze.py`
  capture and decrypt Huawei Health talking to the watch step by step. `docs/huawei-watch-d3.md`
  records the session and every finding.

### 健康: the Watch D3's pages

- **Blood pressure** — systolic/diastolic dumbbells over three days ending **now**, every reading
  listed, with the ESH office categories as text. ABPM, the watch's 24-hour plan, is documented as its
  only automatic cuff measurement.
- **ECG** — the middle five seconds on the card; the page draws each recording whole in 5-second rows
  on a 0.2-second grid, scaled without the first second's electrode-settling spike, min/max per pixel
  so no QRS peak is lost.
- **Skin temperature** (a line) and **arterial stiffness** (a capsule, which needed hourly buckets to
  draw at all).
- **Pulse-wave arrhythmia** — class 500007 is the watch's automatic arrhythmia check, matched record for
  record against its own "7-day stats" screen. The card counts the last seven days as the watch does;
  the page lists every check by time, grouped by day. A not-normal check is an outline and a word,
  never colour alone; any result other than 0 is shown as "not normal" with its number until its
  meaning is known.
- Adjacent cards are measured for red–green colour-blind separation (`HuaweiD3PaletteTest`).
- **The report keeps its place:** closing a page opened from the report returns to the same card
  instead of the top.
- Info texts render `**bold**`.

### 健康: walks on the Watch D3

- Altitude in every 5-second sample (bitmap `0x0027`, int32 dm), and in the summary: descent, max/min
  altitude, recovery time, training load, aerobic/anaerobic load, active calories and the watch's five
  zone times.
- The walk page shows the watch's after-walk screens as cards — pace, heart-rate zones, altitude,
  cadence and steps, energy and training — each with a chart from the samples. `HuaweiD3WalkTest`
  asserts the real 2026-10-18 walk against the watch's own screens.

### 健康: satellite data, whenever the watch asks

- **The sync answers the watch's satellite asks, as Health does** (`HuaweiGnssServer`,
  `HuaweiGnssSupply`). The watch asks seconds after a companion connects, only for what is stale:
  broadcast ephemeris (downloaded at the moment of the ask; a stored copy under four hours old as the
  fallback), the 3-day forecast (the store's set while it has at least 6 h left; a dead set is never
  given), or the ionosphere (declined, as Health declines it). Each round is logged in
  `served-log.txt`; a taken forecast records `band-holds.txt` and arms the expiry reminder.
- **The transfer token is the SHA-256 of the device's Bluetooth address**; the Band's had been sent to
  every device.
- `HuaweiClient.pump` keeps satellite frames for the sync instead of dropping them.
- Our predicted set was compared with Huawei's: they agree to 2–7 m (GPS), 4–7 m (Galileo) and 5–17 m
  (GLONASS) over the 60 hours both cover.

### 言語島

- **A door back to the board** for 白い熊 kxkb: `shiroikuma.jiyusagyoban.action.OPEN_GENGOSHIMA_BOARD`
  (exported, no-display trampoline that reads nothing from the intent).

### 画面操作

- **The bottom-middle up-swipe no longer misfires as Multi window**: a flick needs a real diagonal,
  `%Diagflick_Deg` off vertical (default 35°, clamped 20–55°).

## 0.2.94+2026-09-30.11-19.ga3b4fda4+045 — 2026-10-13

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+034`.

### Split screen and floating window (画面操作)

- **New action `window.mode` (Window Mode, Shizuku).** Moves the full-screen app on top — or a named app —
  into Huawei's floating window (mode 102) or the left/right half of split screen (100/101), without
  Huawei Home, whose own gestures vanish under any other launcher. The app is started the way a
  launcher starts it, so its **existing task moves as it is**: no restart, and no extra copy of its
  launch screen stacked on every use (an app with a splash screen used to pop back to full screen).
- **Edge-bar diagonals `swipeUpLeft` / `swipeUpRight`** (scene button config). They fire mid-drag once the
  finger has risen `%Diagswipe_Pct` of the screen height, **or on release as a short flick** leaning
  20°–60° off vertical; a flatter short swipe stays the left/right swipe (next / previous app). While a
  drag is diagonal the long swipe is held off.
- **`app.pick` gains `window=split_right`:** the app chooser opens **in the right half of the split** it is
  filling, started through Shizuku via a shell-only entry (`ShellDialogActivity`, guarded by
  `MANAGE_ACTIVITY_TASKS`; only the request id crosses the shell). Without Shizuku it falls back to the
  full-screen chooser.
- **Task dialogs can no longer get stuck behind an app.** A dialog placed in a window mode cancels the
  moment it is hidden, and every dialog now starts in its own task: before, a chooser covered by
  another app held its task until the 60 s timeout, a task in *Abort new* dropped every gesture
  meanwhile, and a second dialog merely brought the hidden one forward and waited for nothing.

### 言語島

- **Czech sentences** (Room schema 36, `gengoshima_sentences.language`). The language decided in kxkb's
  review travels with each sentence: the island proposer and translator are told it, a Czech sentence
  is translated cs→ja and its source side is voiced with a Czech 白い熊 音声 voice
  (`%Gengoshima_CsVoice` — `jirka` or `kasandra` — and `%Gengoshima_CsSpeed`; an explicit voice is
  checked against 音声's installed list), 暗記's manifest carries the language, and the 未分類 page, the
  islands editor and 文入力 show a language chip.
- **A topic written in Japanese is the island's Japanese name as it stands**; only an English topic is
  named by Claude (new islands, filing from 未分類, and the next translation run).
- **閉じる is a header pill on every 言語島 screen** and returns to the board; 止める is gone (閉じる on the
  playing screen stops playback). The picker's islands reorder by drag, and the order is kept.
- **Walk capture arms instead of starting:** the vol-down triple press arms capture mode with two long
  buzzes and records nothing; the first single press starts sentence 1, like every later one.

### Backup

- **adb bridge `EXPORT_DATA`:** the full category backup ZIP — workspace and every app-data category
  (健康 measurements and notes, map cutouts, band settings, 言語島 with its audio, fonts, icons, the
  satellite capture) — written to `/sdcard/tmp/` as `.part` and renamed when complete. It feeds the
  local workspace mirror, which now keeps all of the app's data in git beside the workspace.

### 物理鍵 and 画面操作 (workspace, not the app)

- In capture mode, a vol-down press with the screen on and the camera in front is the shutter again.
- `下中Split` opens its chooser in the right half; the `%Diagswipe_Pct` note covers the short flick.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+034 — 2026-10-11

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+031`.

### Key list (鍵一覧, `key.bindings`)

- **Split by screen state.** Under each key, the bindings sit in a rounded box for *Screen on* and one
  for *Screen off* whenever any binding on that key depends on the screen. A binding that fires either
  way is listed in both, so each box is the whole map for that state; the per-line `screen=on` is gone.
- **Each press is written once.** A press with several bindings used to print one line per profile —
  Vol-Down's press showed "Press" three times, reading as three different gestures. Now the press label
  stands alone and each task under it is led by when it runs ("if recording=true"); the binding whose
  conditions are exactly the negation of all the others reads "otherwise", and where no catch-all
  exists the sheet ends that press with "otherwise → nothing".
- **Press order and names.** Press → Long press → Long press, held (repeats) → Double press → Triple
  press. "Single press" is now "Press" (短押し), and `long_repeat` — the key still held after a long
  press, firing until release (the camera zoom) — has a real name instead of the raw constant.

### Dialogs

- **Formatted text gains a titled box:** `::: title` … `:::` draws a rounded accent border around the
  lines between.
- **The katakana middle dot no longer draws as a NO GLYPH box in italics.** The italic font has no
  glyph for `・`, so inside an italic run it is now set upright — every note line and footer in the key
  list had shown it as a box.

### 物理鍵 (workspace, not the app)

- **Volume-up double press with the screen off opens the camera on the Video tab again** — a new profile
  物理鍵 ビデオ上暗 beside the screen-on 白い熊 画 toggle (bundle, no app change).

## 0.2.94+2026-09-30.11-19.ga3b4fda4+031 — 2026-10-11

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+028`.

### Satellite update — the build no longer refuses itself

- **A satellite set builds again when BKG's server is down.** With BKG's FTP host out (2026-10-11,
  "530 Host is down") the build took today's broadcast ephemeris from IGN's hourly station files, and
  those also repeat records a receiver decoded long ago for satellites it no longer hears — a C46 from
  2024, a C05 and C16 from April. One such record dragged the BeiDou almanac's reference time months
  back, every fit was rejected, every satellite was carried from the old capture, and the build refused
  its own result: *"the almanac puts geostationary satellites off their stations — C01 is −8.4° from
  140.00°E, C03 is −8.4° from 110.50°E"*. The almanac fit now uses only records from four days before
  the build to one day after it; reproduced on the PC from the same files, every geostationary is back
  within 0.15° of its station.
- **BeiDou group delays come from each satellite's newest broadcast record**, and only from records
  within four days of the newest in the files. They used to come from the oldest, which across station
  files could be two years old; a satellite with nothing current now keeps the value from Huawei's
  captured set instead.

### Scenes

- **The 衛星予測 panel stays where it is scrolled.** A page in a WEB scene element used to be reloaded
  whenever one of its variables changed, so a running build — writing its progress several times a
  second — put the panel back at the top before it could be read. A page can now take new values in
  place (it defines `window.__sceneVarsChanged`, which the app calls after setting them); a page that
  does not is reloaded exactly as before.
- **Show Scene: "Stretch to screen width".** A tap-through card can take the whole width of the screen
  (less 8 dp a side) in every fold state, re-sized on each fold and rotation, and its height shrinks to
  fit between the status bar and the bottom when the scene is taller than the screen allows. Elements
  widen and, if needed, compress with the card; text keeps its size. The satellite panel uses it: on a
  part-unfolded Mate XT it is 2010 px wide instead of 926, and its Close button no longer runs off the
  bottom.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+028 — 2026-10-04

Built on upstream `a3b4fda4` — OpenTasker **0.2.94**, the same base as `+024`.

### 言語島 — sentences spoken on a walk

- **Walk capture with the screen off.** 物理鍵: a vol-down triple press switches capture mode on (the
  first sentence starts recording at once) and off; in between, a single vol-down press starts or saves
  a sentence. The volume does not change while the mode is on — the key grabber has a new gate that
  swallows screen-off single presses — and the old volume-panel profile stands aside. Feedback is
  vibration only: one buzz to start, two when saved, three when the mode ends, one long on an error.
  Vol-down triple used to open the video camera; vol-up triple still does.
- **The recording is made for transcription**: one 16 kHz mono WAV per sentence, unprocessed (no
  automatic gain), split by itself at 28 s, presses under 0.2 s dropped, written to disk as it records.
- **The phone stays awake during capture mode.** Without it the phone deep-slept between sentences,
  the press that should start a sentence was held back until the next press, and both fired together
  — half a second of silence instead of a sentence.
- **Clips go to 白い熊 kxkb** (0.23.1+339 or later) when the mode ends and on every start of the app,
  ten at a time; a clip is deleted here only once kxkb confirms it is safely stored, and one kxkb
  rejects is set aside, never thrown away. kxkb transcribes them at home and learns from every
  correction, as in dictation.
- **Reviewed sentences come back** through a new door kxkb alone may use, and only for this — it can
  never reach the export or restore of this app's data. A re-sent sentence is recognised and not stored
  twice.
- **「言語島 未分類」**: the inbox. Claude proposes an island for each sentence (or a new one, named and
  given a register); tap a sentence's island to change it, long-press to select several and move them
  together, 「すべて確定」 files them in the order they were spoken. The entry screen shows 未分類 (n).
- **「言語島 録音確認」** opens kxkb's Walk capture page directly (needs kxkb 0.23.1+341).
- Database version 35 (one new table, added without touching the others). The contract with kxkb is in
  `docs/sister-app-contract-kxkb-gengoshima.md`.

### 言語島 — the board

- **「言語島」 opens a board of every 言語島 task**, each with its own drawn picture: 録音確認 and 未分類,
  文入力 and 訳して音声, a full-width **聴く** tile, シャドーイング and 思い出す, then 編集, 統計, 暗記と同期,
  設定 and 暗記から取り込む. A tap runs the task; long-press and drag to reorder, and the order is kept —
  and carried in the 言語島 backup.
- **The player can open on a mode**: 「言語島: listen」 gained an optional *Open on* (listen / shadow /
  recall), used by the new 「言語島 シャドーイング」 and 「言語島 思い出す」 tasks.

## 0.2.94+2026-09-30.11-19.ga3b4fda4+024 — 2026-10-02

Built on upstream `a3b4fda4` — OpenTasker **0.2.94** plus 32 commits since `+023`'s base `2cfb01a1`
(upstream has not bumped its version, so the build counter carries on and this installs as an update).

### From upstream, taken

- **Kotlin 2.4.20 and KSP 2.3.12** — fixes CVE-2026-53914, where a tampered build cache could feed
  the compiler.
- **No more crash on Android 8–12 phones that can pair companion devices** (upstream #20): the
  manifest declares the feature and a refused call is logged instead of thrown.
- **Time-trigger recovery backs off** — 5 s, then 30 s, then 5 min, then the engine watchdog —
  instead of waking the phone every five seconds when a tick cannot be delivered; recovery is never
  booked past the next minute tick.
- **Consistent database backups while tasks run**: the copy is taken inside a write transaction and
  the WAL is folded into it, so a busy moment can no longer produce a backup that fails its
  integrity check. A restore keeps the database it replaced, and that copy and the file from a failed
  restore are now counted by backup retention instead of sitting at full size.
- **Temporary State restores the volume and ringer on Android 17** — the restore now runs with the
  service's audio eligibility.
- **Flow shows what a State context watches** instead of `key=<redacted>`.
- **The import review counts each kind of record** — 3 profiles and 3 tasks, not "6 profiles".
- **The launch screen says what it is waiting for** (opening, or restoring a backup).
- **Stopping an import or a preflight is no longer reported as a failure.**

### Kept as the fork's

- The workspace, Setup, Inspector and Run Log screens stay the fork's own; upstream's split of its
  main view model into separate backup, diagnostics and run-log controllers is not taken.
- User-visible text keeps its em and en dashes — upstream removed them as a house style.
- The widget, splash and notification colours stay on the fork's palette.

## 0.2.94+2026-09-26.12-46.g2cfb01a1+023 — 2026-10-02

Built on upstream `2cfb01a1` — OpenTasker **0.2.94**, the same base as `+001`.

### 言語島 — fixes after the first full test with 白い熊 暗記

- **閉じる is always on screen** in the progress window: the steps and the log scroll, the result and
  the button stay put. A run with all six steps and a long log used to push 閉じる off the bottom.
- **Apostrophes in the sentences taken from 暗記:** the import missed one kind of HTML code, so 20
  sentences read "I&#x27;m" — in 言語島, in their 暗記 notes and in their English recordings. The
  import now reads them correctly, and the existing ones are repaired on the next run: the English is
  re-voiced and the notes are updated, with their review history kept.
- **The suite's design record** is now in the repository: `docs/gengoshima.md`.

## 0.2.94+2026-09-26.12-46.g2cfb01a1+021 — 2026-10-02

Built on upstream `2cfb01a1` — OpenTasker **0.2.94**, the same base as `+001`.

### 言語島 — English voice, and the islands in 白い熊 暗記

- **English audio:** every sentence now also has an English recording (白い熊 音声's Kokoro voice
  am_michael), saved next to the Japanese one as 「… [en].ogg」. Recordings are now 48 kbps.
- **Player:** Recall plays the English, leaves a pause to say it in Japanese, then plays the
  Japanese. Listen and Shadow can add the English after each Japanese sentence.
- **Sync with 白い熊 暗記:** after every run, and when the island editor closes, only what changed
  goes to 暗記 — new sentences become notes with a Recognition and a Production card, edited ones
  are updated in place (their review history stays), deleted ones are removed, renamed islands
  rename their decks. 「暗記と同期」 re-sends everything.
- **「暗記から取り込む」:** takes the existing hand-made deck in once — its decks become islands,
  its notes sentences, both voices are made fresh, and the notes keep their cards and history.
- **The progress window keeps its result:** Back only hides it; the outcome and its notification
  stay until 閉じる, even if the app is closed in between. Closing the editor after a change 暗記
  needs opens the same window.

## 0.2.94+2026-09-26.12-46.g2cfb01a1+017 — 2026-10-01

Built on upstream `2cfb01a1` — OpenTasker **0.2.94**, the same base as `+001`.

### 言語島 — statistics, review rotation, and islands for 白い熊の辞書

- **Statistics** (「言語島 統計」): days in a row, time listened, a calendar of the days you listened
  (tap one for its sessions and times), when in the day you listen, and how far along each island
  is.
- **Spaced review:** hearing every sentence of an island in one session counts as a review, and the
  island comes round again after 1 day, 3 days, then further apart. The player can pick
  「今日の島」 — the islands due today.
- **A sentence counts as heard only when it was** — skipping through no longer counts.
- **Each island as one file** (「000 島全体」 OGG + subtitles) for 白い熊の辞書's study player, with a
  natural pause before and between the sentences; 「辞書で学ぶ」 in the island editor opens it there.

## 0.2.94+2026-09-26.12-46.g2cfb01a1+011 — 2026-09-30

Built on upstream `2cfb01a1` — OpenTasker **0.2.94**, the same base as `+001`.

### 言語島 — Japanese language islands

A new project, **日本語 -- [227]**, for Mikel Hyperpolyglot's language-island method: your own
English sentences, grouped into topic islands, translated by Claude into natural spoken Japanese and
read aloud by the sister app 白い熊 音声 (VOICEVOX No.7).

- **Writing** (「言語島 文入力」): islands as chips, Enter adds a sentence to the end of the island,
  and while you type, anything already written in any island shows in red. Each island has a
  register — who you are talking to and how formally — with quick picks 丁寧 / くだけた / 敬語.
- **Translating and voicing** (「訳して音声を作る」): a window over any app follows the three steps —
  translate, voice, tidy the directories — with a live log: Claude's thinking, each Japanese line
  as it is written, each audio file as it lands, and the time left. It ends on the outcome and a
  Close button; the notification brings it back from anywhere while it runs.
- **Listening** (「言語島 聴く」): Listen, Shadow (each sentence several times, with room to say it
  back) or Recall (the English first, then the Japanese). One giant screen, over the lock screen;
  furigana over every kanji; tap a word to look it up in 白い熊の辞書. The steering wheel and a
  headset move by sentence. The player runs in a process of its own, so it cannot stop the
  automation engine.
- **Editing** (「言語島 編集」): reorder, move and delete; edit the English (translated again) or the
  Japanese (kept exactly, only re-voiced); tap a word to set how it is read (生 → なま).
- **One OGG per sentence**, in directories named after the islands, all of it configurable in
  「日本語の設定」. The database is the original; the directory tree follows it.
- **Backup:** a new category carries the islands, the sentences, the listening history and the audio.

### Also

- **Every dialog now has the yellow border** — 23 of them did not.
- **"Directory", never "folder"**, everywhere the app talks about one.
- **白い熊 音声** can be driven from any task ("Voice sentences with 白い熊 音声"); when it cannot be
  started, a notification says what to set and opens it.
- **Ask Claude** from any task (`claude.message`).

## 0.2.94+2026-09-26.12-46.g2cfb01a1+002 — 2026-09-30

Built on upstream `2cfb01a1` — OpenTasker **0.2.94**, the same base as `+001`.

### 衛星 — six Galileo satellites were 2 200 km from themselves

- **Every Galileo almanac record is now written at one epoch.** ESA publishes each satellite with
  its own reference time, and on 2026-09-29 six of them were ten minutes behind the rest. The file
  the band takes has room for only one, so those six were read ten minutes ahead of where they
  were — 2 227 to 2 243 km along their orbits — and the band looked for them in empty sky. Each
  record is now carried to the shared time before it is written; the six came out at 47–66 km on
  the first set built with it. The fault was in every set this project has built, and it is what
  the 2026-09-25 "three-day-old almanac" failure actually was.
- **The almanac check grades the file, not the input.** It measured what was downloaded, each
  satellite at its own time, and so read 75 km over a file with six satellites 2 200 km out. It now
  decodes the bytes the band receives and measures those.
- **A down Galileo source costs seconds, not ten minutes.** The download walked back day by day,
  timing out on each, to dates older than the copy already cached — which could never win. It now
  stops at the cached copy's date.

### 衛星予測 画面 — a banner from yesterday

- **The panel no longer shows "The band's forecast has 2 h left" a day after it ran out.** Both
  band-forecast banners are recomputed from the band's window each time the panel draws, instead of
  repeating the hour count written when the transfer ran. (A workspace change, shipped as a bundle.)

## 0.2.94+2026-09-26.12-46.g2cfb01a1+001 — 2026-09-27

Built on upstream `2cfb01a1` — OpenTasker **0.2.94**, nineteen commits on from the base this fork
last sat on. `appVersionCode` moved 95 → 96, so the build counter resets to `+001`; `versionCode`
960001 still clears the last built 950148, which is the one case that reset is allowed.

### 上流 — four security fixes, and the Wi-Fi name that would not read

Everything in this section is upstream's work, arriving here by rebase:

- **A Quick Settings tile no longer runs its task straight from the lock screen.** Anyone holding
  the phone could tap one and run whatever it was bound to. The tap now waits for an unlock and then
  runs; a device with no lock set is unaffected.
- **Exporting a bundle no longer writes a secret out of a "Run only if" guard or an action label.**
  Only action arguments were being cleaned, so a guard like `%Pin == 4321` carried the value into
  the exported file, the paste text and a shared profile. The whole guard is replaced rather than
  the secret inside it, so an action that was guarded before export cannot come back unguarded.
- **A malformed push or Locale message from another app can no longer stop the automation
  service.** Both entry points are open to any app by design, and reading a value the sender had
  deliberately made unreadable took the service down with it.
- **Secret variable values and the backup passphrase now use the password keyboard.** They were
  masked on screen but typed as ordinary text, so the keyboard's personal dictionary could learn
  them and offer one back in another app.
- **A Wi-Fi profile that matches a network name works again on Android 12 and later.** The name
  always read "Unknown" even with every location permission granted, because Android hands it only
  to an app that asks in a particular way; turning Wi-Fi off also went unnoticed until a restart, so
  a "connected" profile never ended. Both are fixed, and where Android genuinely withholds the name
  the Inspector now says which of the two reasons applies instead of showing "Unknown".

### 設定 — the location fix arrived in two halves and only one of them could land

Upstream's Android 12+ location work is two changes that have to agree with each other. The
Inspector half merged into this fork cleanly: it now asks `LocationPolicyDisclosures.sourceReady()`,
which counts **precise** location and nothing less. The Setup half lived in upstream's
`SetupRows.kt` — the row catalogue it split out of the Setup screen, and a file this fork deletes,
because its own rewritten Setup screen keeps the rows inline.

So the merge compiled, and the whole test suite passed, with the Inspector demanding precise
location while Setup's own row still turned green on approximate: exactly the disagreement
upstream's commit exists to remove, reintroduced by the act of merging it. That is the failure mode
worth naming — not the conflict that stops the rebase, but the half of a two-part fix that lands
alone and leaves the tree consistent-looking and wrong.

The Setup half is therefore ported here by hand. A permission row can now name companions to be
requested **in the same dialog**, because Android 12+ silently ignores a fine-location request that
does not also ask for coarse — which is why the Request button on that row had simply done nothing
on a current phone, leaving the system settings as the only route. The row counts only precise
location as ready, since approximate can neither read a Wi-Fi name nor hold a small geofence, and
when approximate is all that is granted the row says so and says what to tap.

### 試験 — a floor 45 % below the count is not a floor

The JVM test gate exists so that a large batch of tests cannot be deleted silently. This fork's
floor read 1332 against **2448** actually passing — far enough below the count that a thousand
tests could have vanished under it without a word. Upstream's own commit in this sync widens the
gate to count the three `core` module suites as well as `:app`, and to fail by name any suite that
reports nothing at all; that structure is kept, and the number is raised to 2400, close under the
real count the way upstream keeps theirs.

## 0.2.93+2026-09-14.00-34.gaa1a372a+148 — 2026-09-26

Built on upstream `aa1a372a`.

### 衛星 — the almanac is measured in kilometres now, not dated in days

An age was always a proxy. On 2026-09-25 a build shipped a Galileo almanac published on the 22nd
whose worst satellite sat **2 227 km** from where that same set's own ephemeris put it — against
96 km for a current one. The band searched the wrong sky, there was no fix before the walk, and
everything needed to say so was already on the phone. Nothing measured it.

`AlmanacCheck` propagates each Keplerian almanac with **the receiver's own broadcast formula** — the
same one the band will use — and differences it against **CODE's precise orbit** for the same
satellite, at the start, middle and end of the 72-hour window, scoring the worst. Grading against
somebody else's arithmetic is the point: a check against our own ephemeris could only confirm our
own conversions, and the conversions are what can be wrong.

Measured against the repo's published fixtures, a healthy two-day-old almanac comes out at **2 km**
(GPS) and **52 km** (Galileo), so the scale separates cleanly from the failure it exists to catch.
The distance now appears beside the age on the panel (`galileo 0d/61 km`), in the build summary, and
in **every `built-log.txt` line** — which is the line read after a bad walk, and which until now
could not have told anyone the almanac was three days old. A *current* almanac that places badly
raises its own alert, which the age gate would have waved through.

Coverage is partial and says so. **GLONASS keeps the bare age**: its almanac is not Keplerian —
ascending-node time and draconic period — and a number produced by pretending otherwise would be
worse than none. BeiDou already has the stricter 5° geostationary-station gate.

### 衛星 — a background search that says it is searching, and can be stopped

`huawei.almanacwatch` sets an alarm every 30 minutes against the publisher, for up to 24 hours, and
tells 白い熊 the moment something newer appears — with the rebuild one tap from the news, at whatever
hour it arrives. It does **not** rebuild by itself: a build is ten minutes of radio and then wants
白い熊 at the band to press 更新.

The panel offers it **only while the almanac is actually stale**, and shows one of three things —
the control, "searching, and the notification stops it", or nothing at all. That is possible because
it lives inside the page rather than beside it: a scene BUTTON has no visibility rule, so as a
native element it sat there lit under a panel with nothing stale about it.

Its first name was 「新しい概略暦を待つ」, "wait for a newer almanac", which reads as
sit-and-do-nothing and is the opposite of what it does. Every string it owns now names the cadence,
and its ongoing notification carries a **stop button** — a background search that can only be called
off from a panel three taps away is one nobody can call off. All four ways the watch can end clear
the state the panel reads, so it cannot go on claiming a search that finished hours ago.

### 衛星 — smaller things that were costing whole days

- **The fresher of live and cache wins** for the three almanacs. A flaky morning could overwrite a
  newer cached copy with an older live one, which is how a three-day-old Galileo almanac shipped at
  all.
- **CODE's `COD0OPSPRD_05D.SP3` and its ERP gain a two-day cache.** It is the one product with no
  mirror reachable from here, so a DNS blink took the whole build down with it.
- **A failed build can no longer pass as a success.** A rebuild that died on DNS used to walk on to
  the serve, which overwrote the alert, handed the band the *previous* set, and announced 「予測暦
  済」 — every link of which looked reasonable on its own.
- **`NaN` is screened** before it can reach a 32-bit field, and the panel reports quiet time so a
  ten-minute silence stops reading as a hang.

### 健康 — the night's own curve is scored, and has a history

The heart-rate curve was the only block on 平常との差 with **no colour at all**, sitting under six
rows each tinted for far less — on a night that fell **0 bpm against a usual 11**. It now carries
the same bar, painted behind the whole item so it runs past the chart and the sentences under it.

It grades by **valence** where the rows above it grade by **distance**, and that is deliberate: a row
that coloured a ten-hour night best-step yellow directly above a box explaining that the long night
was the thing to notice teaches a reader to ignore the colours, while a heart rate that fails to
fall overnight is worse in one direction only — and the card already prints that line with a
warning. The ladder is symmetric about usual in units of the heart rate's own published
smallest-worthwhile-change, and **exactly usual is 3**: calling it good would leave nothing to say
about a night that beat it.

Tapping the chart now stacks **a fortnight of nights as small multiples** — each night its own graph,
newest first, on one shared bpm scale — beside the overlay that was already there. The two answer
different questions: the overlay asks whether last night's descent is like the others, the small
multiples show what a particular night looked like. Both score against the **same** usual drop,
passed in rather than derived twice.

### 健康 — the register is the whole night now

Thirteen columns, in the order the night happened: Date · Woke · Night HR · **Bed HR** · **HR swing**
· **Night curve** · Asleep · Deep · Deep+REM · Low HR · HRV · **Breaths** · SpO₂.

`Night curve` is the one that **draws** rather than prints, and it is there because a swing in bpm is
not heart-rate-through-the-night: 14 bpm that fell early and 14 bpm that rose at four in the morning
are the same number and different nights. It is scored by its **descent** — the report's own grading,
against the median descent of the nights before it — and explicitly not by the swing beside it,
which cannot tell a fall from a rise.

The four new quantities are banded **within-person**, like deep, deep+REM and RMSSD, because no
published ladder fits a wrist band's bedtime rate, the spread of a binned night curve, or an
estimated respiratory rate. **None of them is counted**; the headline still counts three markers.
Temperature stays out and a test now enforces it — this band has no thermometer.

### 健康 — the report reads in the order it is used

- The **three workout windows are first**, above 今朝の体感, with no heading of their own. They are
  the one thing on the page that is not a reading: three doors, pressed on the way somewhere else.
- 「あらゆる夜と運動」 **moves to the top of 回復**. It is not a footnote to the weekly load total; it
  is the whole night-by-night record the card summarises.
- The **load reading is coloured** like every other item on that card. It was the only one printed in
  the same grey as its own explanation, which reads as "this has no state" rather than "this is
  fine".
- The **illness flag wears the ladder's own red** instead of a generic amber that appeared nowhere
  else on the card, scored as the worse of its two limbs and never softer than "below par".
- The **tap hint is gone** — every row already carries a chevron, which says it where it applies.

## 0.2.93+2026-09-14.00-34.gaa1a372a+139 — 2026-09-25

Built on upstream `aa1a372a`.

### 衛星 — the decay across a window is the CLOCK, and the orbits are fine

Graded a shipped set against **CODE's own final, observed orbits** for doy 242–245 — a whole window
that has long since passed — for every constellation CODE supplies. `scripts/pgnss-grade.py` now
prints the **clock by age** as well as the orbit, which is what made this visible: a clock error maps
one-for-one into range, ours is a straight line extrapolated past the product it was fitted to, and
the decay of the thing most likely to decay was the one number the grader would not print.

| | orbit 0–6 h → 66–72 h | clock 0–6 h → 66–72 h | clock p95, day 3 |
| --- | --- | --- | --- |
| GPS | 0.37 → **1.32 m** | 1.3 → **5.1 m** | 15.8 m |
| Galileo | 0.38 → **1.46 m** | 2.9 → **9.3 m** | **132 m** |
| GLONASS | 0.30 → **1.03 m** | 8.9 → **27.4 m** | **81 m** |

**The orbits grow by a factor of three and a half and stay metre-class to the end of the window.**
So the orbit-model work this project kept circling back to — the ECOM terms, the box-wing a priori —
is dropped again, on evidence rather than on taste: it was approved on the premise that our orbits
rot to a hundred metres, and for these three constellations that premise is measured false.

The clocks grow monotonically in every bucket, which is what a straight line's error does, and they
are not ours to fit away: the clock is a line through the product's own clock, so our error **is**
CODE's prediction error, and nothing free predicts clocks better across three days (IGS and CODE
ultra-rapids reach 24 h). Bounded by rebuilding, not by better arithmetic.

**Unmeasured, and named as such:** BeiDou, the one constellation built here rather than sampled, is
still ungraded from the PC — no MGEX product is reachable from it, which is why the phone does the
fetching. The 33.7 m at 60–66 h in the baseline is that constellation and stands unchallenged.

### 衛星 — a satellite that will not encode is dropped, not fatal

`NaN > 50.0` is **false**, so a non-finite fit walked through the error bound and died in the encoder
instead — *"GPS G13, block 7: cannot encode NaN into a 32-bit field"* — taking the whole build with
it and leaving the previous set on disk. It happened three times on 2026-09-15 and the run log kept
the evidence until 「衛星 診断」 could read it. Every other bad fit in that loop costs one satellite in
one two-hour slice; this one does too now, in the Kepler and BeiDou paths alike, with the clock terms
checked the same way and `Elements.isFinite()` asked before the encoder is handed anything.

### 衛星 — the one product with no mirror gets a cache, bounded and loud

AIUB alone serves `COD0OPSPRD_05D`: IGN and BKG carry IGS combinations rather than CODE's own
prediction, `ftp.aiub.unibe.ch` does not answer over HTTP, and CDDIS wants a login. One DNS failure
there on 2026-09-19 killed the build, left the band wearing a set that expired two days later, and
cost a walk.

The standing rule that a cached orbit is a **wrong** orbit still holds, and this is its one
exception: a five-day prediction issued on day D still spans a window opened on D+k for k ≤ 2. That
is the cap and it is arithmetic, not taste — and `validate()` still compares the product's own last
epoch against the window and refuses if it falls short, so a copy that cannot reach fails the build
loudly rather than shortening the forecast quietly. The build note says **FROM THE CACHE** and how
old the copy is, every time it is used. The ERP, which comes from the same single host and fails in
the same breath, got the same treatment.

## 0.2.93+2026-09-14.00-34.gaa1a372a+138 — 2026-09-25

Built on upstream `aa1a372a`.

### 衛星 — the banner comes down when the band takes the set

`%HUAWEI_PgnssAlert` is raised **before** the wait, from what the band was holding then — *"THE
BAND'S FORECAST RAN OUT n h AGO"*, under the panel's own ⚠ NOT HANDED OVER heading — and nothing
recomputed it afterwards. So it went on shouting over a transfer that had just succeeded, with the
result line underneath confirming it. It is cleared now in the one block that learns the band took a
forecast: the band holds a live one, which is the whole of what that banner exists to say.

### 衛星 診断 — the guards never matched, and the task was blind because of it

Each read was conditioned on `%shindanStore ~ built-log`. **`~` is a whole-string glob** — anchored
`\A…\z`, `*` the only wildcard — so that asked whether the *entire twelve-line listing* equals the
literal `built-log`. Never true, so every read was skipped in silence and only the placeholders
survived. `shindanStore`, the one variable carrying no condition, was the only thing that ever came
through — which is exactly the shape the fault presented as.

Fixed in the workspace with `*built-log*` patterns, and the task now prints the whole build history:
the DNS failure of the 18th, and above it three builds that died on `GPS G13, block 7: cannot encode
NaN into a 32-bit field`.

**Measured, not reasoned about.** A throwaway probe read the same files with no conditions and got
them all, which killed two earlier theories outright — variable shadowing, then a path-resolution
difference. `file.read` on the app's private store had been working the entire time.

## 0.2.93+2026-09-14.00-34.gaa1a372a+137 — 2026-09-25

Built on upstream `aa1a372a`.

### 衛星 — the forecast says how long it is good for, and a failed build stops there

白い熊 walked on 2026-09-21 five hours after the last block of the set on their band. Every record
needed to know better was already on the phone. **Four separate things failed to say so.**

**The build failed and the task walked on.** 2026-09-19 11:33 UTC: `Unable to resolve host
"download.aiub.unibe.ch"` — the one source for the GPS, GLONASS and Galileo orbits, and no mirror
carries `COD0OPSPRD_05D`. 「衛星 生成」 carries `continueOnError` on the build step, so the run went
straight to the serve; the serve overwrote `PgnssAlert` with `""` because nothing was yet recorded
about the band; the transfer of the **previous** set succeeded and rewrote the panel to
`done,done,done,done`; and the closing notification, gated on exactly that string, announced
「予測暦 済」. A failed build became a success message, and a two-day-old set was handed over as
though it were three days of forecast.

- The serve **refuses while a build failure is standing** — it did not repair the failure and will
  not stand in front of it — and never erases that alert again.
- **`min_hours`** is the freshness the caller asserts: a run that has just built a set holds 72 h,
  so materially less means the build did not happen and the store still has yesterday's.
- **`serve_stale`** is the deliberate override, and 「衛星 再送」 — which exists to hand over the set
  already on the phone — is what it is for.
- A build that produces nothing now raises a **notification**, not a banner behind a panel nobody
  opens.

**The band's countdown is not our window.** It counts **72 hours from the moment it took the set** —
taken 19:52 UTC, its screen read 2 d 23 h at 20:11, to the minute — so it over-claims by exactly the
delay between building a set and handing it over. Under two hours in one run; a whole day when a set
built on the 18th reaches the band on the 19th, which is what made a phone-side failure look like a
band problem.

- `GnssForecastReminder` says the real window **out loud** the moment the band accepts a set, in
  **days and hours** because that is the unit the band's own screen uses, with what the band will be
  claiming beside it and why they differ.
- Tapping the notification opens it **full-screen in markup** — headings, bold, 1.35× — because a
  notification that does nothing when pressed is a dead end at the moment someone wants to know more.
- **Two exact alarms**: twelve hours before the end, and at it.
- 「衛星予測 画面」 grew the same block, computing the countdown itself and re-rendering every five
  seconds, so it is right whenever the panel is opened rather than frozen at the transfer.

**And two hours of the gap were ours.** `windowEnd` took a plain minimum over the six files, which
always picked **GLONASS** — stamped an hour early by the format's own convention, not because it
expires sooner. We reported the last block's **stamp** rather than the hour it covers
(`Orbit.FIT_HALF`). And `GnssPredUntil` was the one formatter in the feature with **no time zone
set**, so it printed local while everything beside it printed UTC: one instant showing as 16:59 and
14:59 at once.

**Progress that does not lie.** Ten minutes of `7/11` and one file name with nothing moving read as a
hang — and the name was wrong as well as still, because progress is only emitted from inside the
download's read loop, so a request whose server has not answered emits nothing and the panel goes on
showing the last file that delivered bytes. Each file is now announced **before** its request goes
out, and **`PgnssQuiet`** says how long the *build* has had nothing to say. `PgnssElapsed` ticking on
a clock only ever proved the panel was alive.

### 起動作業 — an app is its package, not its label

Four of the Rovio games installed here report the label `Angry Birds`. One had a task, so
`tasks.launchers` generated the same name for every other one, matched its own "already there"
check, and **skipped — reporting success having created nothing**. Worse sat behind it: tasks carry
a UNIQUE (projectId, name) index, so had the check not swallowed it the insert would have thrown.

- The duplicate test is **by package**; a name already taken in the project is qualified with it
  (`Angry Birds (com.rovio.angrybirdsgo) -- [1707][7107]`).
- The grid opens with every covered app **pre-ticked and listed first** — a reading, not a switch:
  leaving a tick on creates nothing twice, taking one off deletes nothing. Ticked only where there
  is a tile to tick, so a workspace that outlived a phone does not open on a screenful of bare ids.
- The run log says how many were skipped, because "Created 0" had two meanings.

### 近道 — the shortcut picker's sizes, settable from a task

- The task **icon has its own size** at last. It was `font + 6`, so asking for a bigger icon meant
  asking for bigger type and the two could never be set apart.
- Item size and icon size **doubled**, line spacing **minimal**, and the type ceiling raised from 28
  to 44 sp — the picker is read at arm's length on a launcher, not in the editor.
- Three super-globals — `SHORTCUT_PICKER_ITEM_SP`, `SHORTCUT_PICKER_ICON_DP`, `SHORTCUT_PICKER_PAD_DP`
  — let any 01 settings task publish them; 凍結融解's does. Spacing is settable for the reason the
  other two are not enough on their own: a stored theme value outlives any change of default, so
  only a variable could make "minimal" certain.
- *UI customization → Shortcut picker* gained a **Task icon size** slider beside the existing ones.

## 0.2.93+2026-09-14.00-34.gaa1a372a+128 — 2026-09-20

Built on upstream `aa1a372a`.

### 運動と回復 — the calendar closes up, and a note stops hiding in the colour

Two things 白い熊 saw on the phone and named in one sentence: *"remove the padding in the calendar
between the rows. The notes must have a black background and yellow border — otherwise they are
almost invisible on green, and invisible on yellow."*

**The rows.** A week row in the ratings calendar carried 3 dp of padding at each end that nothing
needed. The row already has three separate pieces of air in it — the date line's own leading, the
2.5 dp the tile sits inside so the TODAY ring never touches its fill, and the strip beneath that
holds the training-load bar — and the padding was a fourth, saying nothing on top of the other
three. It is gone. The strip itself is **8 dp rather than 18**, and the bar now hangs from the TOP
of it: the bar is 4 dp tall, so fourteen of those eighteen dp were simply the gap to the next row's
date, and a bar aligned to the bottom of the strip ended up nearer the day below it than the day it
measures. Sixteen dp comes off every week row, five rows of it in the visible window. The rows abut
now, which also gets the weekend rule running unbroken down the whole grid — the reason it was drawn
inside the cells rather than between them in the first place. 機能訓練's day calendar keeps the
metrics chosen from ten rendered options on 2026-09-03; only the ratings calendar moves.

**The note mark.** It was a bare glyph, so it took its contrast from whatever it landed on — and
these tiles are nothing but fill. Yellow on an emerald 2 was a mark you had to look for; on a light
fill it fell back to the tile's own ink, which drew a **black** note glyph on the yellow 1s, in the
same ink as the numeral beside it. It now brings its own ground: black fill, yellow ring, yellow
glyph. That is not a new livery but the one the annotation language has had since 2026-09-02 — the
stop pill and the note pill are the same three colours — so the shared black moves out of
`Annotations.kt` as `ANNOTATION_FILL` and the mark is one object on every fill, on the walks
calendar and 機能訓練's as much as on 運動と回復's.

A chip behind that glyph is what was wrong the **first** time it was tried, half again the size
asked for, covering the rating the tile exists to show. This one is sized to the footprint the bare
glyph had — a 14 dp icon, a dp of air, a 1.5 dp border — so the numeral keeps the clearance it had
yesterday. Both changes were rendered at 413 dp and 916 dp in English and 日本語 before they were
built, which is the only way this end of the wire ever sees a layout: the phone is normally locked,
and `screencap` returns the keyguard.

## 0.2.93+2026-09-14.00-34.gaa1a372a+127 — 2026-09-19

Built on upstream `aa1a372a`.

### 衛星 — the transfer is the thing that was never written down

The 8 seconds of the 16th were real. The four days after it were not the satellite data — they were
a transfer that moved **zero bytes** and said nothing.

Read the phone's own record and the week collapses into two lines:

```
built-log.txt        2026-09-18 15:57 UTC · built · 2026-09-18 13:59 → 2026-09-21 11:59 UTC
HUAWEI_GnssSummary   … the band took NOTHING ·  HUAWEI_GnssBytes = 0
```

The set was built and it was good — every almanac in it had been published that same day. The
transfer after it handed over nothing, so the band went on wearing the set built on the 15th, whose
window had closed at 13:59 UTC on the 18th. **A band holding a dead set marks its assistance data
current and stops asking for the broadcast ephemeris that would have rescued it**, which is exactly
what 白い熊 saw: nothing standing still, then a fix some way into the walk. Running 「衛星 再送」
again on the 19th — same bytes, same store — and the band asked within **6 seconds**, took all six
files, and fixed outdoors in **8 seconds**.

**Why nothing said so.** The success notification was already correctly guarded and did not fire.
But the task's `notify.cancel` runs unconditionally, so the ongoing 「予測暦を作っています」 simply
vanished with nothing in its place — indistinguishable from a quiet success. The failure existed
only in a variable and as a red step on a panel you have to open.

**And underneath it, the real gap: nothing knew what the BAND was holding.** Everything this feature
recorded was about the phone — `built-log.txt` says what was built, `GnssSummary` says what was
offered. What the band *accepted*, and until when that forecast is good, was written nowhere. A
phone in perfect health says nothing about a band still wearing last week's set, and for four days
that silence was mistaken for a data fault. Three theories were built on it, all wrong.

- **`served-log.txt`** — the twin of `built-log.txt`, one line per transfer, a failure written as
  loudly as a success. That file answers *what did the phone build*; this one answers *did the band
  ever get it*.
- **`band-holds.txt`**, with `%HUAWEI_GnssBandUntil` and `%HUAWEI_GnssBandHours` — the window of the
  forecast the band actually took, written when it takes one and read back at the start of every
  run. Only a predicted file counts: the band helps itself to the broadcast file whenever it wants a
  fix, and that is not a forecast.
- **The panel banner now warns about the band, not the phone** — *"THE BAND'S FORECAST RAN OUT n h
  AGO"*, or a softer line inside the last day of its window.

In the workspace, 「衛星 生成」 and 「衛星 再送」 gained a **failure notification** on the exact
inverse condition of the success one; 「衛星 生成」 now clears `PgnssSteps` before it runs, so a
stale `done,done,done,done` from a previous success cannot silence a failure, and archives every
build to `/sdcard/tmp` so a set can still be graded after the walk that went wrong. Its `stage_from`
is gone — a leftover from when sets were built on the PC, which would have mirrored a stale folder
over a freshly built set, or deleted all six predicted files had that folder been empty.

新しく 「衛星 診断」 — it writes every one of those records to `/sdcard/tmp/gnss-records.txt` and
touches neither the network nor the band. It is the first thing to run when the fix is slow, and the
note inside both satellite tasks now says so before it says anything about the data.

## 0.2.93+2026-09-05.17-44.g09a659b5+126 — 2026-09-16

Built on upstream `09a659b5`.

### 衛星 — the almanac decides the fix, and ours had been walking east 6.9° a week

The band took **two minutes** to find itself on the 14th and the 15th, where it had once taken 13
seconds. Every instrument this project owns said the satellite data was excellent: the predicted
ephemeris graded at **0.11 m** against an independent orbit product, clocks included. It was
excellent, and it was beside the point. **The almanac decides which satellites to look for and
roughly where; the ephemeris only matters once one has been found**, so a flawless set can still
leave the receiver searching an empty sky.

Swapping one file of six — Huawei's own captured almanac in place of ours, everything else today's —
took the fix from two minutes to **15 seconds**. That isolated the fault to 6 248 bytes.

**The fault was one missing term.** Where a BeiDou satellite has no public almanac we carry Huawei's
captured record forward and re-reference it. The band forms the node as `Ω0 + (Ω̇ − ωe)·tk − ωe·toaSow`,
so carrying across weeks needs

```
Ω0_new = Ω0_old + Ω̇·dt − ωe·(dt − (btoa − old.toa))
```

and that bracket is a whole number of weeks. **`ωe·604800 = 44.1027 rad` is not a multiple of 2π** —
it folds to **6.904° per week**. We had only `Ω̇·dt`. The reference is a *packaged* file, so the gap
grew every Sunday: `+6.9°` on 2026-08-30 when the band fixed in 13 s, `+27.6°` by 2026-09-15 when it
took two minutes — **20 000 km at geostationary radius**, on C05 and the four BDS-3 geostationaries
C59–C62, the most continuously visible BeiDou satellites we carry.

It was armed the day the capture was packaged and got worse weekly, so no commit shows it, and the
golden diff could not see it because the Python twin shared the assumption. Corrected in both.
**Measured after: 8 seconds**, on a set generated end to end — only QZSS is still Huawei's, and it
never rises over Prague.

### 衛星 — three instruments, because a number nothing measures is a number nobody can trust

- **The geostationaries are checked against their published stations**, at build time and in a test.
  BeiDou parks C01/C59 at 140.0°E, C02/C60 at 80.0°E, C03/C61 at 110.5°E, C04/C62 at 160.0°E and C05
  at 58.75°E, so the almanac can be graded against the outside world with no orbit product, no
  fixture and no network. `buildExtra` now **refuses to write** a file that fails it, naming the
  satellite — a set the band accepts and then searches the wrong sky with is worse than none, because
  it marks its data current and stops asking for the broadcast ephemeris that would have worked.
- **`scripts/pgnss-almanac-verify.py`** — promoted out of `.scratch`, where an acceptance harness had
  sat since 2026-08-30 pinned to its fixtures and never run again. Independent decode, byte-position
  diff against every captured vintage, per-satellite physical grade.
- **`pgnss-grade.py` grades clocks and GLONASS**, neither of which it had ever touched. A range is
  orbit *plus* clock, and BeiDou C10 duly turned out to be shipping **1.1 km** of clock error behind a
  0.03 m orbit grade — wrong sign, 150× too large — because a linear fit had been run through a step.
  That is screened now, with a blunt drift bound behind it.

Three graders read catastrophe before any file was wrong — GLONASS at 11 923 km, Galileo at 14 360 km,
BeiDou at 50 000 km — each an error in the measurement, not the measured. The tools carry that warning
where it can be read.

### 衛星 — one host is not an architecture

`igs.bkg.bund.de` stopped answering on the evening of the 14th and six builds died on it. BKG was not
down: it runs a **second host on another address** that answered 10 of 10 while the gateway managed 3.
The navigation file now has **five sources across four organisations** — BKG over FTP, IGN, the Royal
Observatory of Belgium, GOP — where it had one, and takes any of the last three days rather than
insisting on today's. The three almanacs keep a **last-good cache** in the store (the orbit products
deliberately do not: a cached orbit is a wrong orbit a day later). A dropped connection is retried;
a 404 is not, and the retry no longer multiplies with the loops that already walk alternatives.

Also: an all-zero SP3 position is read as **missing** rather than as the centre of the Earth — CODE
published G13 with 1 215 of its 1 441 epochs that way — and GPS and Galileo are scheduled only for the
blocks their data covers, a guard BeiDou has had from the start.

### 健康 — "no map yet" said the wrong thing twice

A walk with no route said *no map yet*, which named the wrong missing thing and promised a picture
that was never coming. The band's own list settles it: workout 46 is flagged `track=false` where every
other walk that fortnight is `track=true`. It now reads **no route — the band got no GPS fix**, with a
separate line for the other case: a route on file that will not rebuild. The walk's own screen drops
the "the map comes from 白い熊 地図" note when there is no picture to explain.

### 衛星 — the panel says what to do, and stops offering what cannot help

「即時」 told 白い熊 to press **Update** on the band, which asks for the three-day forecast — the one
thing that task does not serve. It now says to **start an outdoor walk**, which is what makes the band
ask for the broadcast ephemeris, and it listens until Close instead of giving up after sixty seconds.
On the 衛星 panel, Cancel greys itself out once the transfer has finished and a line says plainly that
Close is all that is left.

## 0.2.93+2026-09-05.17-44.g09a659b5+113 — 2026-09-13

Built on upstream `09a659b5`.

### 健康 — the band was asked why a bad week left no trace, and the honest answer was "we never looked"

白い熊 felt ill on the 11th and the 12th and could find nothing in the data that said so. Pulling the
archive rather than reading the screens settled it: the canonical infection trio — nocturnal heart
rate up, HRV down, SpO₂ down — did not move at all. Nocturnal HR came in at **+0.8 bpm** on the night
before, HRV was if anything *elevated*, and SpO₂ rose. What did move was **sleep length**: 636 minutes
against a 442 baseline, **z = +4.09**, the longest night in the record.

**The counting rule could not see it, by construction.** Radin's published conjunction wants sleep
*below* baseline; `MarkerReading.adverse` deliberately does not treat a long night as an event. So a
second conjunction now reads the other direction — a long night after a quiet evening — kept apart
from the first, holding Radin's 0.5 SD operating point because no published one exists for this pair,
and saying so on the card every time it draws. On the one episode available it is very nearly a
sleep-length detector: the sleep limb cleared its threshold eight times over, the heart-rate limb by a
third of one. There is a test named for that.

### 健康 — what the band records, and what we were throwing away

Three gaps, two of them ours:

**The per-beat RR series was never pulled.** `sequence_data` stream 700021 — the beat-by-beat
intervals every `rrisqi` float is computed *from* — was dismissed as "something else" and fetched only
by hand during the decoding work. It is now pulled on every sync into `huawei_beats` (schema **32**),
which yields SDNN and pNN50 (in no Huawei surface at all) and, more to the point, a **respiratory
rate** derived from respiratory sinus arrhythmia. After skin temperature, which this band has no
sensor for, that is the best-evidenced day-ahead illness signal there is.

**The first version of those numbers was wrong, and wrong in the most believable way.** Raw RMSSD came
out at a median of **133 ms** — four to six times any resting figure the band itself publishes —
because the PPG misses beats and a missed beat records one interval at exactly twice the local value
(714 → 1434 ms in 白い熊's own data). Malik's 20 % rule now runs before every time-domain statistic, at
a threshold **calibrated against the band's own f5** over the 109 records that provably pair with an
`rrisqi` window: ratio 1.000, 80 % within 10 %, tightest spread of four candidates. Median RMSSD
34 ms. The respiratory estimate takes the *uncorrected* series — deleting an interval deletes the time
it occupied — and declines to answer at all when no HF peak stands out, at an operating point measured
rather than picked.

**A repair has to be able to retract.** Fixing the estimator left the four most artefact-ridden
windows of 265 holding the four worst figures in the series (535, 268, 256, 220 ms), because an upsert
overwrites a value with a value and writes nothing where the corrected window falls under the minimum
interval count. Those rows are deleted now, not overwritten. The recompute is versioned and runs
before the sync's lock — not inside its Bluetooth session, where three consecutive syncs degraded to a
broken pipe and took the repair with them, and not in the dashboard, which a locked phone never opens.

**The band's two module features were never switched on.** Sleep breathing awareness and
emotions/stress are not bytes on the fitness service but config ids written to a JS module over
DataSync, and nothing here had ever sent one. `0x37/0x01` **applies the config and never answers** —
three writes timed out in a session where all six fitness switches were acknowledged, and the band's
own screens showed both features live. A timeout there is correct, and is now reported as "sent (this
service never answers)" rather than as a failure.

### 健康 — 「平常との差」, at the top of the report

Eight quantities beside 白い熊's own median, each opening its own history page. Numbers, never a
score: the form the recovery engine's own header argues for at length.

It exists because the episode above was legible in the data and invisible on the screen. Two of its
rows are new — the **going-to-bed heart rate** (the first hour after onset, where an evening that has
already given up shows and the four-hour window averages it away) and the **night's HR swing**, which
is the part of "show me the shape" that survived contact with the data. The obvious measure, the
nocturnal dip, reads *better than average* on the night in question; a template correlation against
白い熊's own curve shape is too noisy to alarm on. The swing separates cleanly: 6.0 bpm, the smallest
of 21 nights.

The night's heart rate is drawn as a **bounded chart with both axes** — 20 bpm exactly, snapped to
whole gridline steps, half again as tall as it started, on a floor rather than a fitted range so a
16 bpm fall fills the frame while the flattest night on record still reads as flat. Under it, three
facts in words: where the low fell, how far the curve moved, and what it was doing by morning —
measured on the same curve the chart draws, after an earlier version measured the descent from raw
samples and printed "a drop of 16 bpm" under a row saying 9.

A run detector reports consecutive nights of elevated HF power. It occurred once in 21 nights, which
is what justifies its threshold — and it reached that threshold on the **second** day 白い熊 already
felt ill. The card says so. It confirms; it does not predict.

### 凍結融解 — a freeze bubble stops being native behaviour

白い熊: *"it's an inferior way to have native code construct bubbles … the flow on both sides should
all be task-based, so this behavior can be managed and audited."*

**The bug underneath it.** `FreezeBubbleTarget.packageOf` returned only the *first* package a launcher
thawed. `RaiPay` thaws Raiffeisen and RaiPay; `ČSOB Smart` thaws the key app and Smart. Tapping either
bubble re-froze one of the two and left the companion running — silently, because a bubble
disappearing looks exactly like a bubble that did its job. The freeze set is now **every** package the
task thawed, read off the launch task so it can never drift from what it mirrors.

**Which apps** moved out of a per-task database column and into `%Toketsu_Bubbles`, published by
凍結融解's first 01 and seeded from the 56 tasks that carried the flag. The handover is soft on
purpose: an unset roster leaves the old flag in charge, because a hard switch would have ended every
bubble on the phone the moment this build landed, for a reason nothing on screen could explain. Three
writers of that flag are gone, including a generator that had been adding itself to a roster 白い熊
curates.

**What a gesture means** is three named workspace tasks — `凍結泡 ⇨ 凍結`, `⇨ 捨てる`, `⇨ 起動` — run
with the package, label and freeze set as per-invocation locals, with a per-app `<App> ⇦ 凍結` task
overriding the first. The *existence* of that task is the whole override. Every gesture keeps its
built-in fallback, or a renamed task would turn a bubble into a control that retires itself and
freezes nothing.

**Queueing** is now expressible too: `bubble.freeze_add` / `_remove` / `_clear`, mirroring the flash
ones.

Native keeps only what a scene provably cannot do — the launcher-foreground gate, one window per
pending app, an icon readable while the app is frozen, and drag-with-persistence.

### App pickers — a frozen app is not a missing app

On this phone a frozen app is the *resting* state, so a grid of apps is mostly a grid of apps the
plain lookup denies exists. `getApplicationIcon(String)` re-resolves under plain flags and throws for
a hidden package; a restricted grid searched a bulk enumeration that never returns one. Both now use
`AppFreeze.MATCH_FROZEN`, which is what those flags were defined for.

A roster grid is also ordered in four tiers — installed and ticked, installed and unticked, then the
apps that are not on this phone in the same two groups. 36 of 凍結融解's 56 entries name apps that
were never installed here, and led with, they filled the first screen with package ids.

### Back means up one level

There was no `BackHandler` in either charts window. Every sub-screen offered a tappable header and the
system button fell straight through to the activity's default, closing the whole thing — true of the
chart detail, the register, the sleep detail and 機能訓練 since each was written, and caught on a
marker history page.

## 0.2.93+2026-09-05.17-44.g09a659b5+091 — 2026-09-12

Built on upstream `09a659b5`.

### 画面操作 — the bottom edge bars come back when the accessibility service does

Six edge bars up, three missing, no error anywhere: the bottom toolbar had stopped answering gestures
and the project read as broken. It was not. Those three bars are the only overlays this app does not
own — they carry a `widthFraction`, which is what routes them through the accessibility service as a
`TYPE_ACCESSIBILITY_OVERLAY`, the one window type that takes the bottom system gesture away from the
OS without also taking key focus away from the keyboard. The six side bars are plain application
overlays and were never at risk.

**A window added through that service dies with the service**, and the framework tears every
accessibility service down and re-reads the registry whenever a package is installed — on the phone
that fired three times inside two seconds, two minutes after the app had started and put its bars up.
The bars went with it. Nothing noticed: the dead scene ids stayed in the overlay manager's `active`
map, `show()`'s "already showing" guard turned every later 辺表示 into a no-op for exactly those three
scenes, and there was no way back short of a reboot — re-running 起動 could not do it, because from the
app's own side the bars were still up.

Overlays hosted by the service now record how to rebuild themselves. When the service goes they are
released — they leave `active`, so a manual 辺表示 works in the meantime and re-adds them as ordinary
app overlays — and when it rebinds they are put back as trusted ones. A service killed outright runs
neither `onUnbind` nor `onDestroy`, so the rebind also sweeps anything still listed whose window no
longer exists. It drops that plain fallback overlay before restoring the trusted one, or the bar would
sit there looking perfectly correct while quietly losing the gesture it exists to catch.

**The failure was silent, and that is why it cost a morning to find.** `addView` throwing against a
dead host dropped the scene without a log line, a flash or a Monitor entry. It now warns — into the
in-app log, since EMUI keeps a non-debuggable app's output out of `logcat` altogether.

## 0.2.93+2026-09-05.17-44.g09a659b5+090 — 2026-09-11

Built on upstream `09a659b5`.

### Rebased onto four upstream fixes; nothing here changed

Upstream left its own version at `0.2.93` through all four commits, so the build tail kept counting
rather than resetting — the installer compares `versionCode` and nothing else, and a fresh `.g<sha>`
pin does not make a build newer.

Three of the four fixes arrived intact. **Read data from HTML** now refuses `:matches()`, its three
variants and `[attr~=regex]` before the selector reaches jsoup: those five compile through
`java.util.regex`, where a pattern such as `(a+)+$` backtracks for minutes inside a plain loop that
the task timeout cannot interrupt, so the task hung instead of failing. A later commit closed the
hole in that guard itself — jsoup decodes CSS escapes before matching, so `:mat\63 hes(...)` selected
exactly what `:matches(...)` selects while containing neither substring. **Secret redaction on export**
became case-insensitive: a secret stored as `sk-live-abc123` and retyped as `sk-Live-ABC123` is the
same credential, and a case-sensitive `contains()` had been letting it out in the clear through the
bundle, the paste text, a shared profile and the diagnostic report. That widening matches on the
configured secret *values*, not on argument-key names, so it is not the redaction that cost this fork
69 tasks in +047 — the backup path is untouched.

The fourth is deleted here. Upstream hit its own 2,400-line ceiling on `PermissionOnboardingScreen.kt`
and moved the Setup row catalogue out into a new `SetupRows.kt`. This fork rewrote that screen down to
851 lines, and the new file cannot stand beside it: it wants `SetupSection`, which
this fork deleted; it wants `PermissionSetupItem` and `PermissionAction` as `internal` where this fork
keeps them `private`; and its `buildPermissionItems`, `hasPermission` and `openOemSettings` would each
duplicate one of ours in the same package. Same call as upstream's Compose preview file. The three
source-scanning gates that now name `SetupRows.kt` — the localization, accessibility and Shizuku
posture gates — were already retired here for reading files this fork does not have, so they carried
forward unchanged.

2,231 tests green, including upstream's three new ones.

## 0.2.93+2026-09-05.11-25.ga1b1f784+089 — 2026-09-11

Built on upstream `a1b1f784`.

### 暦 — a day with nothing on it can be written on

Every calendar could record only what the band brought back, so the one day that could hold nothing
was the day worth explaining: the one with no lifting in it, no walk, no 機能訓練. Tap an empty tile
on any of the three now and the note editor opens on that date — *"why there was none, or what
happened instead"* — and the tile carries the note mark afterwards exactly as a session's own note
does.

機能訓練 keeps asking the tick first, because a day done without the band still has to be markable by
hand and its note hangs off that dialog. **That dialog's note pill was wired to nothing** from the day
it was written — it looked like a control and answered nothing — and now opens the editor on the same
day.

Each calendar writes its own note file (`walk_notes`, `lift_notes` beside `rehab_notes`), because all
of them are keyed `yyyyMMdd` and a shared file would have "why I did not walk" overwrite "why I did
not lift" on the same date. **All four are named in the backup**, which lists its preference files one
by one on purpose: a store nobody adds to that list is a store that silently does not survive a
restore, which is exactly what happened to `shutdown_settings` in +072. A test now fails if a fifth
note file is ever added without travelling.

## 0.2.93+2026-09-05.11-25.ga1b1f784+088 — 2026-09-11

Built on upstream `a1b1f784`.

### 暦 — the date is the tile again

Three corrections to +087, all 白い熊's, all the same morning.

**The corner mark counts SESSIONS again**, on walks as on the other two, and only when there is more
than one. It carried the day's stop count for exactly one build. The stop count is the authored half
of a walk, so putting it where the eye already goes looked right — but a calendar answers *which days*
and *how many*, and how many times a walk stopped belongs on the walk, where it is still shown and
still answerable in one tap.

**The date is back on its own line and bigger than it has ever been** — `headlineSmall`, where it was
`titleMedium` before any of this. +087 had given the marks a strip of their own along the top of the
tile, which guaranteed they could never touch the date and cost the date the height that makes a
calendar readable at a glance: 白い熊 read it as two lines, because it was two lines.

**The marks reach into the date's line instead**, at 18 dp rather than 14, from the top corners: the
session count left, the note right, overlapping the numeral's band exactly as asked — *"the note can
reach into the date's line, reaching all the way down to the mid of the date's text — there is
space"*. There is, unfolded: 2232 px at density 390 is 915 dp, and a tile is some 120 dp wide with
the marks well clear of the digits. On the **folded cover panel** it is 1008 px — 413 dp, seven
columns, a 45 dp tile — and a big date and two marks cannot all have their own width, so there the
marks graze the digits. That is the trade the instruction asks for, and it is rendered at both widths
now rather than guessed at: `Calendar — walks` is the folded panel, `Calendar — walks unfolded` the
open screen at 白い熊's own 1.3 type scale.

## 0.2.93+2026-09-05.11-25.ga1b1f784+087 — 2026-09-11

Built on upstream `a1b1f784`.

### 健康 — what 白い熊 wrote, where it can be seen

Five things 白い熊 asked for on 2026-09-11, and one answer to a question.

**運動と回復's notes moved into the tile.** They sat in a strip under each day, a row away from the
day they belonged to. They are in the tile's top-right corner now, at 14 dp with no chip behind them,
which is the size that lets a mark share a 34 dp square with the rating it must not cover — the
reason the last attempt at this was moved out.

**The walks calendar counts STOPS, not sessions.** The ringed mark in the corner was the number of
sessions that day, shown only above one — so a calendar that 白い熊 read as a stop count went blank
the moment the double-walk weekends stopped, which is exactly what "from the 7th it shows no stops"
was. It is the day's stop count now, summed over its walks, and **`0` is shown**: "I did not stop" is
an answer, and an empty corner is what not having said looks like. Stops on the left, the note on the
right, as asked — and the day tile is taller and stacked to make room, because rendered on a phone
the ring sat on the `1` of `11` and the note glyph on the second one. Lifting and 機能訓練 keep the
session count, which is the only thing they have to count.

**A stop count can be answered from the grid.** The pill on a walk's cell is live: tap it and pick,
tap the number again to withdraw it. An unanswered walk shows the same pill carrying a `+` rather
than showing nothing, so the question is visible before the answer exists. It cost four steps before
— open the walk, tap, pick, come back.

**A note shows as a mark on the right of that same line**, on all three kinds, so "which of these did
I write on" is answered by looking rather than by opening. It was a pill carrying the note's first
line, which answers a different question and, on a long note, filled the cell and put the glyph back
on the left. The words are one tap away.

**機能訓練 is no longer asked how many times it stopped.** The window was built from the walks window
and inherited its questions; a rehab session has no route to stop on. The rule now lives on the kind
(`Kind.countsStops`) rather than in a two-way `if` that could only ever describe two of the three.

**And the calendars mark days with notes on the sessions themselves**, not only days with a note on
the DAY. Walks and lifting have no day notes at all, so their calendars could never mark anything
however much was written on the walks.

### One pull was always all three

白い熊 asked whether pulling lifting also pulls 機能訓練. It does, and so does pulling walks: the band
is asked for a stretch of TIME and has no sport filter to send, so every window has always fetched
everything and filed each kind where it belongs. Only the report was per-window, which is what made
the fetch look narrower than it is. Every window now says so above the button, and the line after a
pull names what the other two received.

## 0.2.93+2026-09-05.11-25.ga1b1f784+086 — 2026-09-10

Built on upstream `a1b1f784`.

### 融解 — a package the phone remembers is not a package that is here

+085 read "hidden" as *invisible to a plain lookup, visible under `MATCH_UNINSTALLED_PACKAGES`*. That
flag answers for one more thing than hiding: a system app uninstalled for user 0 keeps its
`PackageSetting`, and `dumpsys` says `installed=false hidden=false` for **102 packages on this
phone** — `com.android.nfc`, `com.android.printspooler`, `com.android.providers.calendar` and the
rest of the debloat.

Every one of those would have read as hidden, so frozen. That is the same bug as before with the
sign flipped, and the flipped one is worse: `app.frozen` would have said "frozen" for an app that is
not there, 保存中核 would have thawed a ghost and waited out its reply timeout, and the share relay's
dead entries — which the old reading at least cleaned up — would have become immortal. No task in the
workspace names one of the 102 today, but 保存中核 sweeps a roster chosen at runtime, so nothing
guaranteed it would stay that way. (Caught by 応用管理 the same day, from the other side of the
contract.)

`ApplicationInfo.FLAG_INSTALLED` is what separates them: set for a hidden app, clear for a remembered
one. It is read **only** on the branch where the plain lookup already failed, so an OEM that never set
the bit could at worst report a hidden app as absent — this fork's behaviour before +085 — and could
never talk a visible app out of existing. `State.frozen` now requires the app to be present at all,
and `app.frozen` says "not installed for this user — only its data is remembered" rather than
pretending the package is gone entirely.

Also corrected: eight of 凍結融解's launcher targets — F-Droid, Neo Store, Aurora, Obtainium,
Droid-ify, 2FAS, Speedtest, FitTrack — are **not installed on either phone**, not frozen. They are
absent from `pm list packages -u` and `dumpsys package` cannot find them; their tasks have been
firing at nothing for a while.

## 0.2.93+2026-09-05.11-25.ga1b1f784+085 — 2026-09-10

Built on upstream `a1b1f784`.

### 融解 — the fourth freeze gate, and the thaw that could no longer see it

白い熊 応用管理 +29 made **"Total freeze"** its default, and a frozen app now carries four gates at
once instead of one — measured the same day on `com.huawei.hiview`:

    installed=true hidden=true suspended=true stopped=true enabled=3
    Suspend params: suspendingPackage=android

Force-stop, the device-policy suspension, `pm disable-user`, and — the new one — the device-policy
**hide**. Hiding is not just a fourth lock: it changes what the phone will *admit* about a package.
`getApplicationInfo` without `MATCH_UNINSTALLED_PACKAGES` throws `NameNotFoundException`, `pm list
packages` omits it, `getLaunchIntentForPackage` answers null. A hidden app does not read as frozen
here — it reads as **not installed**, which is the answer every pre-flight in this app took at face
value:

- `app.frozen` failed outright, so 保存中核's thaw-work-refreeze never got a `%froz` to branch on and
  skipped its own thaw — the exact silence its 2026-09-05 fix existed to end.
- The share forwarder went further and *deleted* the target from the relay store as "no longer
  installed" before finishing.
- `app.launch` said "app not found" for an app sitting right there.

And the shell cannot undo any of it. `pm hide` / `pm unhide` die with *"Neither user 2000 nor current
process has android.permission.MANAGE_USERS"*, and `pm unsuspend` clears only
`suspendingPackage=com.android.shell` — it exits 0 against a suspension filed under `android` and
changes nothing. Both gates are liftable only by the Device Owner or a `DELEGATION_PACKAGE_ACCESS`
delegate, which is what 白い熊 雫 makes this app.

So:

- **`app.unfreeze` unhides first**, then clears the two suspensions and the enabled state. The order
  is load-bearing at the front: while the package is hidden every later call argues with a lookup
  that says it is not there — the bug 応用管理's own +29 had to fix.
- **A failed defrost names the missing power** instead of "a lock is still held": a policy gate with
  no delegation points at 雫's device-policy powers, an enabled-state gate with no shell points at
  Shizuku. The two need opposite fixes and the old message pointed at neither.
- **`app.freeze` applies the same four gates in the same order**, hide last. Anything less would be a
  downgrade rather than a re-freeze: the thaw clears all four, so a bubble that suspended and nothing
  more would leave every app it touched one adb command from being lifted, while 応用管理 went on
  listing it as frozen by a route nobody had applied. The run log names the gates that landed.
- **`app.frozen` counts hidden as frozen**, and every label, icon and picker that may meet a frozen
  app now reads it under both match flags — the roster icons, the bubble labels, the captured task
  icon, the share relay's generated icon, and the app picker, where a hidden app had disappeared from
  the list you would name it in.
- **The app says once, at startup, which device-policy powers it holds.** `dumpsys device_policy`
  does not print the delegation map on the Mate XT, so a revoked delegation and a bug are otherwise
  indistinguishable from the outside.

**A PERSISTENT system app is not stopped by any of this.** `ActivityManagerService` spares persistent
processes from force-stop by design; `com.huawei.hiview` was measured still running through all four
gates. They keep it from being *started* — they cannot evict what the platform brought up at boot.

The 57 launcher tasks in 凍結融解, 保存中核 and 扉試験 needed no edit: they call these actions rather
than shelling out, which is why one fix reaches all of them.

## 0.2.93+2026-09-05.11-25.ga1b1f784+084 — 2026-09-10

Built on upstream `a1b1f784`.

### 無効 — an action or a task can be switched off instead of deleted

There was no way to take something out of a task for a while. The only way to express it was to
delete it and hope the workspace mirror was current enough to put it back — which on 2026-09-10 meant
a 58-action task restored from a snapshot three days old that happened to be right.

Select one or more actions and switch them off from the long-press menu; the rows dim and carry an
**OFF** pill, and the run log says `Disabled` rather than a bare `Skipped`, because a skip already
means a false condition. A disabled action keeps its arguments, its label and its place, so switching
it back on restores exactly what was there.

**Flow-control markers can be switched off too**, and it is deliberately not block-aware: a disabled
`If` drops the test and lets its body run, a disabled `Else` lets both branches run. What the engine
still guarantees is that it cannot hang or corrupt — the `If`/`End If` pairing never shifts, and an
`End For` reached without its loop fails by name and stops instead of jumping back to a marker that
is no longer there.

A whole task can be switched off as well. It is honoured by profiles, widgets, shortcuts, the adb
bridge — and by `task.run`, which builds its own runner and would otherwise have let the master
startup task override the switch on everything it starts.

### 取消 — every deletion can be taken back from the bar that announces it

Every destructive action already announced itself and then left nothing to do about it. The bar now
carries an **Undo** pill and a close button, and waits indefinitely: ten seconds is not long enough
to notice a mistake, read what it was and decide.

Actions, contexts and scene elements; tasks, profiles and scenes singly and in bulk; a group with its
members' membership and its sub-groups; and a whole project with everything it carried.

The deletion is real immediately — the engine and the overlays read the database live, so a row that
is "deleted" on screen while still running would be worse than no undo. A restored task goes back
under its **original id**, because Run on start, Run on exit, widget bindings and a profile's
enter/exit task all point at tasks by number; where SQLite has handed that id away in the meantime,
the row returns renumbered and the bar says so. A deleted task's icon is parked rather than deleted
while the offer stands, since a file does not come back from a row snapshot.

### 保存復元 — the satellite store travels, and the task lists hold names

Two things in a predicted-ephemeris set cannot be derived from anything public, and they lived only
in private storage and in no export category — so a restored phone came up unable to generate at all.
The 健康 category now carries the whole satellite store, tree and all, minus the seven files that are
rebuilt from free products and worthless in 72 hours. The exclusion matches on the path relative to
the store, never on the bare name: `captured/HW_PGNSS_BDS` shares its name with an excluded file and
is the one thing that must survive.

`file.move` gained per-side bases, so a file left in `/sdcard` can reach the app's own storage —
`file.read`/`file.write` carry UTF-8 and would shred a binary capture.

The Run-on-start and Run-on-exit lists now hold task **names** on disk, not row ids. An id there
lives outside the database's own integrity: it cost a restore that ran nothing at all on startup, and
again a re-import that renumbered a task and left the list pointing at nothing. An existing install
converts itself once, against its own database.

### 衛星 — BeiDou's group delay comes from the broadcast file

It was believed underivable and was lifted from a capture of Huawei's own set, so a phone without
that capture could not build at all. It is in the navigation file the build already downloads every
run, and matches the capture on 32 of 32 satellites to within 0.2 ns. The broadcast file also carries
five satellites the capture never held, which were being shipped with a zero delay.

Also: the navigation files are read once, at the start, so a missing ionospheric correction is
refused before ten minutes of fitting rather than after; a half-written file published mid-write is
skipped when a complete one exists; and the interpolator no longer answers for a time outside its
own stencil, which is where every impossible orbit number this project ever produced came from.

### 健康 — the board reorders, and a refused band says why

The board's tiles drag to reorder, with the column count measured rather than assumed, written once
on release and on cancel, and merged rather than replaced so a tile added later is not lost. The
arrangement rides in the 健康 export.

When the band refuses a connection the panel used to print Android's generic socket message three
times over, naming nothing; the real answer was reachable only through the system log and a cable. It
now reports what it can check and names the likeliest cause and its remedy — restart the band, which
is what actually worked — without claiming to know a status the app cannot see. A session marker
records the absence of an ending, so a link that was never closed is visible at the next attempt
instead of being inferred.

### 橋 — RUN_TASK answers in the result data

The receiver filled the extras bundle; `am broadcast` prints the result string. Every call from the
dev loop came back looking mute, and the answer existed somewhere the caller never looks.

## 0.2.93+2026-09-05.11-25.ga1b1f784+072 — 2026-09-08

### 保存 — the startup task lists travel as names, not row ids

白い熊 restored this app onto a second, identical phone and **nothing ran on startup**. Not a setting
they had missed: `auto_start_settings` had come across verbatim as `task_ids = "1511"` — a Room row
number from a database that had grown for months on the first phone, matching no row on the second,
where the import had renumbered all 348 tasks from scratch. Both phones' archives were read and both
said `1511`.

The engine looked the id up, found nothing, and ran nothing, because `?: continue` cannot tell a
dangling id from an empty list. That silence is why it survived a whole restore rather than being
noticed on the first boot.

This is the oldest transport rule here — **ids inside, names on the wire** — reaching the one place
that never saw it: these are preference strings, so they never passed through the name-based DTO
layer that already does this for everything else.

- **The ids become task names on the way out**, and are resolved against the importing database on
  the way in. The raw ids are **not** written beside them: a reader that ignored the names would
  restore them verbatim, which is the bug itself. Names are tab-separated, since a task name here
  routinely contains a comma and never a tab.
- **`shutdown_settings` — the run-on-exit list — was in no export category at all**, so it had never
  travelled. It does now.
- **A dangling id says so.** The engine names the id it could not find and points at Monitor → Run on
  start; an import that cannot resolve a name reports which one, rather than silently shortening the
  list.

An archive written before this still imports: its bare `task_ids` is taken as-is, exactly as right or
wrong as it was before. **A backup taken with this build is what carries the names**, so re-take one
rather than restoring an older archive.

Confirmed on the second phone: the restore now comes up running its start task.

### One thing a restore can never carry

Display scaling is a system setting, not app data. 白い熊's setup is `display_density_forced = 390`
against a physical 460, and `font_scale = 1.3`; a freshly restored phone comes up at 460/1.0 and
every dp-sized overlay renders **19 %** larger — measured on the 82 dp brightness panel, 168 px
against 200 px. `wm density 390` and `settings put system font_scale 1.3` set them, and the engine
wants restarting afterwards so live overlays are rebuilt at the new scale.

## 0.2.93+2026-09-05.11-25.ga1b1f784+071 — 2026-09-07

### 衛星 — the set is only copied out when asked for

`+070` copied every built set to `/sdcard/tmp/pgnss_<stamp>/` by default. That was deliberate and it
was temporary: for one evening the satellite data was broken, and every run had to be gradeable
without anyone having to remember to ask for the evidence first. The band fixes in about **13 s**
again, so it goes back off.

Diagnostic machinery that outlives its diagnosis is litter in the one folder that gets looked at, at
roughly 800 KB a run. **The capability stays** — give the action a folder and the six files land
there under a datetime stamp, with a `built.txt` naming the window the bytes actually carry, which is
what `scripts/pgnss-grade.py` needs to grade the orbits against an independent product. An empty
setting simply means: do not copy.

Everything from `+070` that is a guard rather than an instrument stays exactly as it was — the build
still reads its own output back before calling itself done, `HUAWEI_PgnssResult` still records
`NOT REBUILT — <reason>` on any run that did not really rebuild, and the magenta ⚠ banner still
appears whenever nothing reached the band. Those cost nothing on a healthy run and they are what
turned four days of guesswork into one.

**Install this rather than `+070`** — it is the same fix without the debugging behaviour.

## 0.2.93+2026-09-05.11-25.ga1b1f784+070 — 2026-09-07

### 衛星 — the forecast had been four days dead, and nothing said so

A walk waited **nineteen minutes** for a GPS fix. The predicted-ephemeris set on the band had been
built on **2026-09-02** and its 72-hour window closed on the 5th — and every 「衛星更新」 since had
quietly been a no-op, two consecutive runs producing byte-identical files. After the fix, the band
fixes in about **13 seconds** again.

Three layers, each hiding the next:

- **`BRDC00WRD_R` stopped carrying an ionospheric block.** Its header is down to a single
  `LEAP SECONDS` line — no GPSA, no GPSB, and no GPUT time-system correction either. That is not a
  partial file; it is what BKG's `gfzrnx` conversion now emits. Nothing in this repository changed.
- **The build died on it before its write loop.** `PredictedSet` assembles all six files in memory
  and writes them at the end, so anything that throws earlier leaves the previous set on disk and
  writes nothing at all — while the panel still read "Download done, Building the set done".
- **Nothing recorded that no rebuild had happened**, so four days of runs looked like successes.

The repairs:

- **`BRDC00IGS_R` is fetched first**, with `BRDC00WRD_R` as fallback. Of the four broadcast products
  BKG publishes it is the only one that still carries GPSA, GPSB and GPUT — `BRDM00DLR_S` has GPUT
  but its ionosphere is GAL/BDS/QZS/IRN only, and `BRD400DLR_S` and `BRDC00WRD_S` have neither. IGS
  is a daily published after the day closes, so today falls back and yesterday supplies the header.
- **The Klobuchar header is searched across every downloaded day**, not just the first. The other
  days were already being fetched for BeiDou.
- **The build reads its own output back** — every file's first block stamp against the window this
  run planned, honouring GLONASS −3600 s and BeiDou +14 s — so it can never again report success
  over a store it did not write.

Graded after the fix, over the window 2026-09-06 19:59 → 09-09 17:59 UTC: **GPS median 0.03 m**,
p95 0.07 m; **Galileo median 0.03 m**. `pgnss-verify` clean against Huawei's captured vintage.

### 衛星 — the instruments that found it

- **`HUAWEI_PgnssResult` records every exit**, reading `NOT REBUILT — <reason>` whenever a run did
  not actually rebuild. This is what turned four days of guesswork into one run.
- **A magenta ⚠ banner in 「衛星予測 画面」**, driven by the new `HUAWEI_PgnssAlert`, whenever nothing
  reached the band. Magenta rather than red: the step dots already use red for fail and green for
  done, and those are precisely the pair a red-green colour-blind reader cannot separate.
- **Every built set is copied to `/sdcard/tmp/pgnss_<stamp>/`** with a `built.txt` naming the window
  its bytes actually hold, so `scripts/pgnss-grade.py` can be pointed at what the phone really
  produced — which had never been possible.
- **A wholly expired set is no longer handed over.** The band takes one, marks its assistance data
  current, and stops asking for the broadcast ephemeris it could still use: 1135 s measured against
  581 s for no set at all. A partly stale set is still served, which is what the 2026-08-29
  measurement covered. QZSS is exempt from the expiry warning altogether — it is Huawei's captured
  file, expired by construction, byte-identical in the set that once fixed in 13 s, and permanently
  below the horizon in Prague.

### 運動 — the map is framed for the cell, and it zooms

- **A cutout is chosen by whether it contains the FRAME, not the track.** It used to be enough for a
  map to contain the route, so a walk that reached the rim of a cached cutout was drawn on it with no
  margin at all — a third of the frame empty and the walk running edge to edge. The frame is the
  route padded, expanded to the cell's 4:3 shape; `MAX_TILES` rises to 8, and a pixel budget keeps
  the bytes and the bitmaps exactly where they were.
- **Tapping a walk's map opens it full screen**, pinchable to 4×, draggable, double-tap to fill or
  fit. Opening it asks 地図 for a sharper cutout of the same frame and swaps it in when it lands.
- **A walk the band only partly recorded says so.** Four of fifteen were partial, and the screen was
  printing the band's own distance directly above a map showing half of it. The route's own length is
  measured against the band's, and the first fix's delay is reported with it.

### 保存 — a cutout no longer crosses a cursor

`SELECT *` over a table with a multi-megabyte blob throws past Android's ~2 MB `CursorWindow`, and
the limit is per row, so no page size helps. It crashed the walks window, and separately broke
白い熊 応用管理's backup of this app entirely. Every read of a cutout now asks `length(png)` and
pulls the bytes through `substr` in slices — in the app and in the export alike.

### 面 — the launcher icon is back inside its safe zone

The mark was drawn at 78 % × 94 % of the adaptive-icon layer, so the launcher's mask cut the hexagon
frame off and left an enlarged gear running to the edge of the tile. It now matches its own
monochrome layer at 55–59 % × 67–70 %, inside the 61 % safe zone.

## 0.2.93+2026-09-05.11-25.ga1b1f784+057 — 2026-09-06

### 相撲字時計 — twelve reads 〇時, and every hour ends in 時

The kanji watch face this repo builds for the HUAWEI Band 11 Pro now reads 一時 through 九時, then
十時, 十一時 and **〇時**. Hours one to ten are bit-for-bit what the previous face drew; only eleven
and twelve change.

- **Eleven is 一 with a corner 十, because the band allows nothing else.** The hour arrives as two
  bindings, so hours 1-9 share one tens image and 10/11/12 share the other, while hour 1 shares its
  units image with 11 and hour 2 with 12. That leaves exactly one bespoke glyph for ten, eleven and
  twelve between them — and the face spends it on twelve's 〇. Ten takes its 十 back through its own
  units image; eleven can take back only hour ONE's, which is 一.
- **What caps the mark is hour two, not the corner.** The mark is tens-bound, so twelve must erase
  it, and the only image that tells twelve from eleven is the units one at index 2 — which the band
  also draws over 二 at two o'clock. So the mark may cross 二's ink only where the 〇's ring is
  solid, because there the ring paints the pixel itself and nothing needs erasing. 48 px of ink with
  the ring untouched, 52 with it 3 px heavier.
- **Neither mask is a shape.** A hard-edged knockout leaves a ghost 十 on the ring at twelve, so the
  knockout and the punched 一 are alphas computed per pixel from what the tiles actually paint.
  Checked against a render with no machinery in it: hours 1, 2, 10 and 11 identical, twelve off by
  1 of 255.
- **The ring thickens inward** — drawn smaller and grown back — since growing it where it stood
  pushed 20 px of it flat against the screen's left edge. And the mark is built with straight alpha,
  because the builder's own `render` darkens the RGB of a soft edge as well as its alpha, which
  dulled the ring wherever the mark crossed it.

### 健康の盤 — a 時 合わせる card

The band-clock window had to be reached through the task list. It gets a card on the board, next to
文字盤, because that is what it is used with: a face can only be judged at the hour it draws, and
some hours come round slowly. Calendar, dial, 丁度 and 半, and a switch that hands the band the
phone's time back — nothing destructive, since every connection announces the phone's time anyway.
Its picture is drawn in the board's idiom like the others: an amber dial with its hands at eleven
and a setting arrow over the top.

## 0.2.93+2026-09-05.11-25.ga1b1f784+055 — 2026-09-05

### 凍結融解 — the freeze bubbles freeze through device policy

白い熊 雫 is the Device Owner on this phone and now delegates package access to this app, so a freeze
can be a **real suspension** instead of `pm disable-user`. The bubbles are the freeze path, so they are
what this is for: tapping one now applies the strongest lock the phone has.

- **"Frozen" is three independent locks**, and a package stays held while any one survives — the
  enabled state, a suspension filed by the shell, and a suspension filed under the owner's admin. Only
  the last is beyond every shell command, which is why a defrost ran `pm enable` over five apps,
  exited 0, logged "Unfroze …" and changed nothing: the launch that followed drew Android's
  "contact your organization's administrator" dialog instead of the app.
- **`app.freeze`** prefers the policy suspension and falls back to `pm disable-user`, saying which one
  it used in the run log. The strong path needs no Shizuku at all — it is the platform's own API.
- **`app.unfreeze` clears every slot**, unconditionally, in order, with no step short-circuiting the
  next, and then **re-reads**: success is a fresh look at the package, never an exit code. It does not
  branch on how the app was frozen, because it cannot know — and with two apps able to suspend under
  one admin, whatever either froze the other must be able to lift.
- **`app.frozen` reads disabled *or* suspended**, and still needs no privilege at all. It used to
  report a suspended app as running, so 保存復元's thaw-work-refreeze skipped the thaw and blamed the
  sister app for the silence that followed.
- The share-sheet relay had its own copy of the old check; it now goes through the same code.

### Three apps that can never be frozen

`shiroikuma.shizuku`, `shiroikuma.oyokanri` and `shiroikuma.jiyusagyoban` are refused outright (白い熊):
the Device Owner, the other way to lift a hard freeze, and the engine that would run the thaw. No
bubble is ever offered for them either — guarded in the store both callers pass through.

### Fixed — the export is lossless again

The 0.2.93 sync composed upstream's `sanitizeForExport()` into the bundle codec's `encode()`. That
policy redacts by **argument-key name**, so an export turned every `param:token` and `param:token_var`
in the 保存復元 wrappers into `[REDACTED]` — 69 tasks in one run, including the ones carrying a variable
*name* rather than a value. `encode()` is the backup path: the bridge export, the workspace mirror and
the app-state ZIP's workspace entry all come through it, so anything dropped there is gone from the
only copy. It is lossless again, and a secret *variable* is still refused outright.

## 0.2.93+2026-09-05.11-25.ga1b1f784+053 — 2026-09-05

Rebased onto upstream `a1b1f784` — 52 commits past the previous base, `29d06ff7`. Upstream's own
version literal did not move, so the sha and date in the version string are what say how current
this is.

### New, from upstream

- **Write Setting** (`settings.write`) — change one Android setting by name. Global and Secure need
  `WRITE_SECURE_SETTINGS` granted once over ADB; System uses Modify system settings. The value is
  read back after writing, so a value Android quietly ignores reports a failure instead of success.
- **Lock** works now, and it runs on **this fork's** device admin — the one Setup already activates
  for the **Lockdown** action. Upstream ships a second admin receiver of its own; adopting it would have put a
  duplicate entry in Android's device-admin list and asked for a second activation for no gain.
- **Run one action on its own**, from an action's long-press menu — to tune an HTTP call or a
  variable write without re-running everything before it. It goes through the same execution path,
  admission controller and run log as a whole-task manual run, and the row says which action it was.
  Flow-control markers are never offered: an `if` without its `end if` is not a smaller program.
- **HTTP Request can be pinned to one transport** — any, Wi-Fi, mobile data, or unmetered.

### Fixed, from upstream

- A **Quick Settings tile waits for unlock** before running its task.
- A run arriving on a **cold process loads the engine** first. A notification button or an external
  `RUN_TASK` used to bring the service up, record a healthy heartbeat and match nothing until the
  next minute tick happened to reload it.
- A **sub-task collision no longer cancels the task that called it** — the nested run gets its own
  Job, so an "abort existing run" on the sub-task stops the sub-task.
- **Wi-Fi and internet state stay visible to every rebuilt matcher.** The two families shared one
  replay slot, so a matcher rebuilt after both had spoken saw only whichever spoke last — and a
  profile stuck "matched" produced no exit event and never ran its exit task.
- A **Wi-Fi network with no internet** is no longer treated as offline.
- **Stale Bluetooth connections are forgotten** when the receiver restarts, rather than counting as
  still-connected.
- The **trigger ledger stopped writing to disk on the main thread**.
- **Secrets stay out of exports.** A literal secret typed into a run-only-if guard or an action's
  label is redacted on the way into a bundle, as it already was for action arguments.

### Fork side

- **The broadcast trigger stays ours.** Upstream wrote its own after this fork already had one, and
  its matcher reads metadata keys ours does not write — merged as-is it would have refused every
  broadcast profile in the workspace. `%INTENT_*` variables, their per-invocation threading and the
  sister-app reply heartbeat are unchanged. The Context Inspector reports which broadcast actions
  are registered, which is upstream's idea kept.
- Two notification icons stopped borrowing an Android framework glyph, and the Variables disclosure
  row now announces its role and expanded state to a screen reader.

## 0.2.93+2026-09-01.00-11.g29d06ff7+052 — 2026-09-05

### 健康 — 「バンドの時計」 becomes a dialog

- The window is now **floating, centred and bordered**. As a page, one switch, one dial and a button
  left the dial stranded at the top of a field of black and read as a stray widget rather than as a
  thing being set (白い熊, 2026-09-05). The theme it uses sets a minimum width on purpose: a floating
  window otherwise takes the platform's dialog width, and the clock dial wants 256dp before its
  padding.
- **The date is a pill**, the same shape as the 丁度 and 半 shortcuts under the dial, instead of a
  label, a value and a Change button spread across a row.
- **The calendar has a yellow border too.** Both surfaces are black on a page dimmed to black, so
  without a drawn edge neither has one.

## 0.2.93+2026-09-01.00-11.g29d06ff7+051 — 2026-09-05

### 健康 — the band's clock gets a window

- **`huawei.time` learns a date.** `at` now takes `YYYY-MM-DD HH:MM` (a `T` between them is fine), a
  date on its own for midnight of it, and still `HH:MM` for today or `now`/blank for the phone's
  time. The two halves are told apart by what is in them rather than by position — a `-` makes a
  date and a `:` a time — so either may be left out and every task already carrying `at=15:00` means
  exactly what it did.
- **`pick` opens 「バンドの時計」**, a window with a calendar, a dial to drag, 丁度 and 半 shortcuts,
  and a switch for the phone's own time. That switch is why setting and resetting are one task
  rather than two: a task carrying a written-in time answers one question once, and looking at a
  watch face means asking a different one each time. The seconds are always sent as zero, because a
  face is judged at the top of a minute.
- Neither is destructive, and could hardly be: every session announces the phone's time to the band,
  so the real one comes back by itself on the next connection. The window says so on its face, along
  with the one real cost — a jump across midnight can disturb the band's own daily counters.

## 0.2.93+2026-09-01.00-11.g29d06ff7+050 — 2026-09-05

### 保存復元 — the roster goes through the door

- The workspace's **保存中核** — the shared core every 「保存 ⇨ `<pkg>`」 wrapper calls — now exports
  through the **door first**, keeping §1 as the fallback, rather than speaking §1 only. Two smaller
  changes make that work: the `LIST_CATEGORIES` pre-flight is **no longer fatal in save mode** (a
  silent §1 receiver must not prevent a save the door can complete; the two modes that genuinely need
  the category list still treat it as fatal), and the archive name is derived from the package.
- **All nine apps that had never once produced a backup now export through their own roster wrapper**
  — gauguin, 人造人間, 辞書, 蜜, ongakuots, renketsujoka, shizuku, sokki, 天気 — including 辞書's
  1.17 GB archive, and 人造人間, which is thawed and re-frozen around the export.
- `backup.export` also reports a **display size** (`<store>_size`) in §1's grammar, so a row in the
  progress panel reads the same whichever transport wrote it.
- **Storage grants are untouched.** An app that exports *directly* still needs one; the door is the
  second way in and needs none. The two paths are not alternatives to each other (白い熊, 2026-09-05).
- `<queries>` now names all 42 roster packages explicitly (shipped +049). A frozen app matches no
  intent, so an intent-derived view cannot see it — the same reason §2a makes every sister app name
  its two callers one by one.

## 0.2.93+2026-09-01.00-11.g29d06ff7+047 — 2026-09-05

### 保存復元 — a just-thawed app's door is waited for

- `backup.export` retries an *Unknown authority* answer (six attempts, backing off) instead of
  failing at once. A package the batch has just thawed does not become visible the instant
  `pm enable` returns — its provider is republished and our own package-visibility view catches up a
  moment later. Measured on 人造人間: thawed by the task and still unreachable 3 s later, while a
  probe from another process at that same moment was answered correctly. Every other failure still
  returns immediately, since there is nothing to wait for.

## 0.2.93+2026-09-01.00-11.g29d06ff7+046 — 2026-09-05

### 保存復元 — the archive is checked by content, not by its name

- `backup.export` now writes **straight to the final name** and proves the result by reading the end
  of the file: a complete ZIP ends with the end-of-central-directory record `50 4b 05 06`, the same
  signature §1 of the contract names. The `.part`-then-rename dance it replaces looked safer and was
  not — `File.renameTo` on the emulated volume **failed persistently** for 辞書's 1.17 GB archive
  (measured, ten retries over 16 s), which would have discarded a finished backup over its name.
- The content check is the stronger guarantee in any case: it catches a callee that reports success
  over a **truncated** archive, which no rename could ever notice.

## 0.2.93+2026-09-01.00-11.g29d06ff7+045 — 2026-09-05

### 保存復元 — back up through the door, so no app needs storage access

- New action **Backup Through The Door** (`backup.export`): calls a sister app's §2a automation
  provider with a `ParcelFileDescriptor` **we** open, so the app writes into our file and needs no
  storage permission of its own. `ERROR:no-storage-access` cannot arise on this path — that refusal
  only exists because §1 hands the app a *path* and asks it to write there itself. Demanding the
  All-Files grant app by app was wrong (白い熊, 2026-09-05).
- **The foreground-start refusal is pre-empted, not reported.** Measured across the nine roster apps:
  a background broadcast means `startForegroundService` is refused unless the app has a recent
  foreground allowance — gauguin answered the reserved `ERROR:no-foreground-start`, tenki answered
  the raw platform exception, and **jinsoningen, mise, ongakuots and sokki died without replying at
  all**, which reads as "no receiver" and is nothing of the kind. Proof: mise, launched to the
  foreground first, exported in **224 ms**. So the action grants the target a **temporary** power
  allowance (`cmd deviceidle tempwhitelist` through Shizuku) for the length of the call. Temporary on
  purpose — it expires by itself, so a crash cannot leave a permanent battery-optimisation exemption
  behind. 応用管理 pre-empts the same refusal the same way.
- The caller half follows §2a as written: it correlates on the **job id the callee returns**, parks a
  terminal reply that arrives before `call()` returns, writes to `<name>.part` and renames only on
  success, and cancels the job if it times out rather than leaving an export writing into a
  descriptor nobody waits on.

## 0.2.93+2026-09-01.00-11.g29d06ff7+044 — 2026-09-05

### 凍結融解 — tick the freeze bubbles from one grid

- New action **Pick Freeze Bubbles** (`tasks.freezebubbles`), the companion to **Make Launcher
  Tasks**: it shows the same icon grid over the launcher tasks that already exist — every app whose
  bubble is **on pre-ticked and listed first**, every other launcher task in scope unticked below —
  and writes the ticks straight back to each task's `freezeBubble` flag. One pass turns bubbles off
  for apps that no longer want them and on for apps that newly do, without opening a task card.
- `project` and `group` narrow the list (both = that group, project alone = the whole project,
  neither = every task). **A task currently showing a bubble is listed whatever the scope**: the
  point of the picker is to be able to switch one off, and a scope that hid it would leave it ticked
  and unreachable.
- **Unticking also drops the bubble already queued.** The flag governs only the next run, so a
  bubble enqueued earlier would keep drawing on the Desktop until tapped — which reads as the switch
  not having worked.
- The rule for *which* app a freeze-enabled task acts on (`app.launch` first, then `app.unfreeze`,
  expanded, `%var` dropped) now lives in one place, `FreezeBubbleTarget`, called by both the engine's
  enqueue and the picker. Two copies would have meant a grid that offers apps no bubble appears for.

### The app picker — two fixes found on the way

- A **restricted** grid can now show a package the platform cannot resolve — uninstalled since the
  task naming it was written — as a stand-in tile labelled by its id. Without it such an app stays
  ticked, is written back on OK, and can never be reached to untick. The unrestricted grid has always
  done this; the restricted one skipped it.
- **`app.pick` with an empty Packages field drew an empty grid.** Its own field hint promises
  "empty = all user apps", but the empty set was passed through as a restriction to nothing.

### Release truth

- `roomSchemaVersion` corrected 29 → 30. It has been stale since the workouts schema bump, so
  `verifyReleaseTruth` was already failing before this change; `buildFork` does not depend on it,
  which is why no build noticed.

## 0.2.93+2026-09-01.00-11.g29d06ff7+043 — 2026-09-05

### 保存復元 — a repair button for a refused foreground start

- A sister app whose export cannot start its foreground service now answers the reserved key
  `ERROR:no-foreground-start`, and the failed row offers **「電池最適化を除外」** — the same
  grant → back → 保存し直す repair that `ERROR:no-storage-access` already earned.
- **The key is matched alone, never on exception text.** An app that catches `Throwable` and emits it
  unconditionally is the easy implementation and the one that produces a button which cannot help: on
  this phone a refused start is just as likely to be アプリ起動管理 on 自動管理, which no app can set
  for itself. Every other start failure keeps a descriptive line and no button.
- The opener falls back to the app's own details page, since EMUI keeps the per-app control there.

### 保存復元 — the nine apps the roster was missing

- The door was implemented in 42 apps and the roster held 33, so nine were reachable in principle and
  had **never once been exercised**: gauguin, jinsoningen, jisho, mise, ongakuots, renketsujoka,
  shizuku, sokki, tenki. Each gains a wrapper, its `BR_Token_`/`BR_Items_` pair in 01, an `itemMeta`
  row, and an entry in `BR_Apps`, which goes from 33 to 42.
- **保存中核 loses its two v1 token guards.** It refused an empty token before ever contacting the
  app, and a second branch overrode every specific failure reason with "token not set" whenever the
  token was blank. Under v2 the token is opt-in and blank by design, so both fired on the normal
  case. Running the nine cold is what surfaced a four-site foreground-start defect across the family.

### The sister-app contract

- Four foreground-start sites rather than one, with both services their own site; the three-step
  ordering that satisfies foreground-first and reply-address-first at once; a `finally` is not a
  `catch`; grep for both `startForegroundService` and `startForeground(`; the reserved key's two
  emission conditions; `requires_permissions` must never list `MANAGE_EXTERNAL_STORAGE`; an import
  may not silently weaken another surface; and a revision stamp, because a chat reads this file once
  and then holds a stale copy for hours.


## 0.2.93+2026-09-01.00-11.g29d06ff7+042 — 2026-09-04

Built on upstream `0.2.93` (`g29d06ff7`, 2026-09-01), unchanged from the previous release — the whole
of this one is fork work. Three sessions: the band's workout service decoded from real bytes, the
workout archive moved off shared storage into the database, and automation v2 rolled out to
forty-one sister apps.

### The band's workouts

- **Strength sessions, 機能訓練 and walks all arrive with everything the band holds.** The workout
  service was written from published descriptions while the band had never recorded a workout, and
  the sample and pace streams had never been requested at all. Decoded against ten real workouts:
  the summary carries thirty-one tags, of which two mattered — `0x0A` is mean speed in decimetres per
  second, checked against distance ÷ duration on all nine walks, and `0x66` is a twenty-five point
  heart-rate curve the band records **after** the workout ends, which is where the cooldown drop
  comes from.
- **Free exercise is sport `255`** — a sentinel rather than a sport, which is precisely what the
  name means. 白い熊 records 機能訓練 under it, so that is what this app calls it; the band's own
  name is written down beside the mapping rather than left mysterious.
- **重量挙げ and 機能訓練 are windows of their own**, beside 散歩, each showing the maximum the band
  will give: heart rate, energy, the recovery curve, and no map where there is no route.
- **A calendar on all three windows.** Clicking a date opens that day's session; a day holding more
  than one is marked with a ringed counter and offers a picker.

### The workout archive moved into the database

- **Nothing is written to shared storage any more.** `[666][147] tracks` existed because 白い熊 地図
  must read a GPX and neither app can reach the other's private storage — but that covered the GPX
  and nothing else, so the raw track, the summary, the heart rate and 白い熊's own notes all went out
  there with it, and **none of it was in the export**. A "clear app data" took the authored record
  while the backup reported success. Measured before the move: 5,246 KB on disk, 288 KB of it
  irreplaceable.
- **Schema 30**, with the band's reusable workout number replaced as the key by the start second, and
  blobs in a table of their own so a 2 MB `CursorWindow` cannot truncate a read.
- **地図 receives the GPX by share rather than by file**, so the temporary directory is gone.
  Cutouts are stored and exported as their own category — already-compressed PNG that base64 would
  inflate by a third for nothing.
- **Every store 健康 writes to is now in the export, and a test keeps it true** by reading the
  sources rather than holding a second list: add a store and forget the export, and it fails with
  the store's name in the message.

### Automation v2 — the token becomes optional

- **The authorization token is now opt-in.** The master switch defaults **on**, a new 「Use
  authorization token?」 defaults **off**, and both checks live in one function. **A token sent to an
  app that does not require one is ignored, never refused** — tokens outlive the settings they were
  pasted for.
- **All three flag writes are synchronous.** With the default flipped on, a write that never reaches
  disk does not fall back to "off", it falls back to **on** — and the caller force-stops with a
  `SIGKILL`, which leaves an in-flight asynchronous write nowhere to land. Turning an app off is the
  one action that shuts a sister app out, and it is the action most likely to be running near a
  force-stop.
- **A new data door: a `ContentProvider` offering `describe` / `export` / `import` / `cancel`.** The
  caller is identified by the framework and checked three ways — exact package name, a uid
  cross-check, and a pinned signing certificate. A prefix is not an identity, so no prefix is
  accepted.
- **The payload crosses as a file descriptor the caller supplies**, never a path. A descriptor is a
  capability that expires when it is closed, the callee never resolves a path, and
  `MANAGE_EXTERNAL_STORAGE` stops being required for the automation route — which matters most on a
  freshly wiped phone, where all-files access has not been granted and the old path-based export
  would fail on the very device the restore is for.
- **Import exists only on the provider.** An ungated exported receiver that overwrites app data
  would let any app on the phone wipe any sister app.
- **Capability discovery is manifest metadata**, readable without waking a frozen app — which
  matters, because 270 packages are frozen on the phone this runs on.

### Fixes found by rolling v2 out to forty-one sister apps

The contract gained about a dozen corrections, every one credited in place to the repo that found it.
Four generalise well beyond this project:

- **Go foreground as the first statement of `onStartCommand`**, before any decision that can return.
  Once `startForegroundService` has been called the platform requires it regardless, so a caller
  retrying with a stale job id **crashes the app it is backing up**. This was live in nine ports.
- **Flush synchronously before reporting an import successful** — and grep the restore path for
  `.edit {` and for asynchronous writes, not for `apply()`. Several apps had no `apply()` at all and
  were still losing a whole category, silently, because the failure only appears when the caller
  force-stops fast enough — which is what the restore does on purpose and a hand-run import never
  does.
- **A liveness or completion check must fail towards "still running".** A check that fails towards
  "dead" makes a caller retry work that is already in flight.
- **Audit package visibility by grepping the caller names, never by looking for the `<queries>`
  element.** Seven apps failed that check five different ways, and three more looked healthy only
  because something unrelated was granting visibility.

## 0.2.93+2026-09-01.00-11.g29d06ff7+016 — 2026-09-03

A third sync onto 0.2.93 — fourteen upstream commits, still no version bump — and the session that
gave 健康 a voice: a written note on every day and every walk, five more columns on the night table,
機能訓練, and the discovery that none of that was in the backup.

### Upstream

- **The run log can be cleared without waiting for retention**, and a template freshly installed is
  sent straight to the grants it is waiting on rather than leaving Setup filtered down to them.
- **A running import, export or preview can be stopped** — the two lanes got a cancellable
  coordinator underneath.
- **Variables and Flow stop flashing empty**, and Variables gained a way in.
- Onboarding no longer treats a dismissal as finished, so it can be re-entered.
- SQLCipher 4.18.0, AGP 9.3.2, kotlin-stdlib pinned strictly to the catalog, jsoup's unpatched XML
  parser gated out of production, and the dependency policy gate now fails when the release graph
  does not resolve.

### 健康 — a note on every day, and every walk

- **Free-text notes**, ported from 白い熊 応用管理 and 白い熊 考直 rather than invented: one pill
  either way, the note's first line inside it, and **saving a blank note deletes it**. Reachable from
  the morning card, from any calendar tile and from any line of the night table. Every annotation is
  the app's own yellow — a note was taking the colour of whatever card it sat on, so the one thing
  白い熊 had written looked like a different object in each place.
- **Walks take a note and a stop count** — a black pill with a yellow number, the outline being what
  separates a counted fact from a graded rating. Both live inside `walk.json`, in 白い熊's own tracks
  archive, so they survive the app's data being cleared; both writers carry them forward by name,
  which three tests pin, because a field nobody lists there is dropped on the next re-download.

### 健康 — 機能訓練

- A **tick per calendar day** with its own note, directly under the morning rating. A calendar rather
  than a counter: what matters is the run, and a number cannot show a gap. Seeded with today once,
  behind a flag — "is the store empty" is also true the moment the only day there is gets un-ticked.
- The card is a **two-week cut-out of the same calendar** the full page draws, cut from one record.
  That calendar was extracted from the register's own grid so the two cannot drift; it takes dumb
  squares and knows nothing about nights or ticks.
- Its appearance was **chosen from ten rendered options**: every day a filled cell, the done ones
  bright, the weekend given eight dp of gutter either side of its rule. No red — a missed day is a
  gap, not an error.

### 健康 — the night table

- **Temperature is gone**: this band decodes six per-minute fields and none is a temperature, so the
  column was a dash on every line. In its place **deep, deep+REM, lowest HR, HRV (RMSSD) and SpO₂**.
- **HRV is real here in a way it never was on the Hume band** — `rri_f5`, RMSSD computed by the band
  from its own beat-to-beat intervals and checked against them, filtered to the windows Huawei Health
  itself would publish.
- Nine columns of **one width in one horizontal scroll**, one line per cell, sized against 白い熊's
  own font scale of 1.3 rather than the default — a width checked at 1.0 has thirty per cent less
  type in it than the real thing, which is how `13h34` came to render as `13h3` over `4`.
- Every column carries a colour and **not all against the same thing**. The low and SpO₂ ride
  published ladders; deep, deep+REM and RMSSD are banded within-person, because this band's "deep"
  runs 30–40 % of sleep where the literature's N3 is 13–23 %. **None of the five is counted** — the
  headline still counts three markers, and a test fails if one ever reaches the count. The ⓘ panel
  states all of it, including the two caveats worth knowing.

### The backup carried none of it

- 健康's entire record — every rating, note, tick, marked session and band reading — lived in
  preferences files and tables **no exporter had ever been told about**. A "clear app data" took the
  lot. Two categories now cover it, both ticked by default.
- The measurement dump reads its columns **from the cursor**, never from a field list, and writes
  NDJSON a page at a time so a quarter of a million samples never land in memory at once.
- **`HealthExportCoverageTest` holds no second list.** It reads the sources: every preferences file
  the health code opens and every `tableName` the entities declare must appear in the exporter, and
  nothing may be listed that is not a real table. It also pins that a row never contains a newline.
- That gate exists because both failures shipped first. The table names were written from the entity
  CLASS names — `band_syncs` and `huawei_syncs` are plural — and the export died on `no such table:
  band_sync`, taking the whole backup with it. Then the rows went through the settings encoder,
  which pretty-prints, so every record spread over seven lines, nothing parsed, and the restore
  would have been **silently empty**. The reader now accumulates lines until they parse, so archives
  written either way still restore. Verified against a real export: 116 283 rows, every line a whole
  record.

### 場 — scenes and panels

- **An overlay window asks for the card's real size** instead of WRAP_CONTENT. A 380 dp scene came up
  as a 320 dp card: `ViewRootImpl` measures a WRAP_CONTENT window against `config_prefDialogWidth`
  first and keeps that width unless the view reports `MEASURED_STATE_TOO_SMALL`, which a ComposeView
  never does. Width only, which is why the card looked right vertically and squeezed horizontally.
- **A tap on a tap-through panel's empty area closes it**, as it looks like it should. That window is
  routinely far larger than anything it draws, and every tap in the invisible margin was swallowed.
- **「すべて選択 / 解除」 is a pill**, not another row in the list — it is the one control that acts on
  all of them, so it takes the shape this panel already uses for a control.

### 面

- Two cells for the hour on the band's own face, which buys the seconds line back, and previews the
  watch-face picker can actually show.

## 0.2.93+2026-08-31.19-12.gbb75f812+002 — 2026-08-31

A second sync onto 0.2.93 — six upstream commits, no version bump, so the build tail kept counting.

### Upstream

- **OkHttp 5.5.0.** The old hostname verifier accepted hosts that fail IP canonicalisation, and
  HTTP/1 timeouts were not applied while a request body was still being flushed. It sits under the
  HTTP Request and Home Assistant actions — and under this fork's satellite fetcher, which is all
  OkHttp. Okio moves to 3.18.1 with it.
- A release meant to be signed now **fails rather than quietly producing an unsigned APK**, and
  staging verifies the APK really carries a signature.
- Every text file is re-stored with **LF endings**, under a new `.gitattributes`. This is why the
  upstream diff looked enormous — `VariableStore.kt` showed 690 changed lines and `AppActions.kt`
  346, and ignoring CR both are 0/0. No logic moved.

### This fork

- **The LF policy would have corrupted two test fixtures**, and they are pinned against it.
  `e2e-yuma.alm` and `e2e-glonass.agl` are byte-captures of what NavCen and the Russian IAC serve,
  which is CRLF; `text=auto` calls them text because they are ASCII. `*.alm` and `*.agl` are now
  `-text`.
- Our `CHANGELOG`, `README`, `AppActions.kt` and `VariableStore.kt` are kept — upstream's only
  change to the last two was line endings, so nothing was given up — while OkHttp's bump is taken
  and the `onnxruntime` pin kept beside it.

## 0.2.93+2026-08-30.06-19.g0ce851e3+001 — 2026-08-31

Rebased onto upstream **0.2.93**, which took three releases and a rewritten history.

### Upstream

- **v0.2.91** rebuilt every screen on a navy-and-cyan design system and gave the app a new launcher
  identity. Both are declined here: this fork's screens have diverged far past upstream's — its
  scene library alone is +1525 lines against upstream's +98 — and the icon stays black and yellow.
  What was taken is the Termux fix underneath the redesign, which mattered: Termux scripts could
  never run, because Termux reports success as `RESULT_OK` (-1) and OpenTasker treated anything
  non-zero as failure, so the hash check was discarded before the hash was ever compared.
- **v0.2.92** is another icon regeneration, also declined.
- **v0.2.93** removes upstream's development signing key from the repository because it had become
  public, and **rewrites the entire history to purge it**. That is why this sync is a resync: our
  master could not fast-forward, and every upstream commit changed sha.

### This fork

- `app/dev_keystore.jks` is gone from the tree, and the `.gitignore` exception that kept it is gone
  with it. Nothing of ours was ever signed with it — our release signing has always come from a
  gitignored `keystore.properties` pointing outside the tree — so the identity of our builds is
  unchanged and this installs as an ordinary update. Upstream's "uninstall the old version first"
  warning applies to upstream's builds, not to these.
- The 132 fork commits behind this release are preserved on `backup/custom-0.2.90-pre-resync`.
  A per-commit rebase had no shared ancestry left to work with, so the delta was flattened.

## 0.2.90+2026-08-25.04-06.g71800ef2+024 — 2026-08-29

Built on upstream OpenTasker `0.2.90` (`71800ef2`). The band gets a page of its own to be driven
from, generates its own satellite data, and gives up two secrets it had been keeping about its
language — one of which had been reporting success while doing nothing at all.

**The band's satellite fix, without the phone — its predicted ephemeris is now GENERATED here.**
The band fixes in about twenty seconds while it holds a predicted set and takes minutes without one.
Measured at the same place, both walks started the instant the workout began: 2026-08-27, set alive,
**21 s**; 2026-08-28, forty-one minutes after it expired and with fresh broadcast RTCM served at the
moment the band asked, **582 s** — 403 m from home before the first point landed. Broadcast
ephemeris does not substitute, and Huawei's predicted endpoint is signed with a credential issued at
runtime to Health's package and certificate. So `scripts/pgnss-build.py` builds the set instead:
CODE's free five-day prediction (Bern, no login, 82 satellites) fitted to Kepler element sets
**against the band's own propagator**, one per two-hour slice, written in the EEV2 layout. Output
sizes are byte-identical to Huawei's own files. Verified by decoding its own bytes and propagating
them against the precise orbit: **GPS median 0.37 m** (p95 1.88, max 16.1), **Galileo 0.28 m**
(p95 2.94, max 9.7), **GLONASS 0.24 m** — 31 + 30 + 21 satellites in every one of the 36 blocks,
and any set that cannot be fitted to within 50 m is dropped rather than shipped. BeiDou and QZSS
ship as the captured files: neither has a free five-day product, and QZSS is Asia-Pacific anyway.

Four traps, none of which show up in a solver's own residual. Ω0 is referenced to the week start and
reaches thirty-odd radians, so it must be wrapped at encode time — saturating its ±π field puts the
satellite on the far side of its orbit, 27 000 km of error from a sub-metre fit. The angles must NOT
be bounded in the solver for the same reason: bounding them at ±4π clipped good solutions and threw
away 631 of 2196 sets. GLONASS carries the **luni-solar residual** acceleration only — around
3 µm/s² — not total acceleration, which saturates its 8-bit field. And eccentricity has to allow
0.16, or Galileo E14 and E18, which are in the wrong orbits, vanish from all 36 blocks.

**Pressing Update raises TWO rounds, and we were only answering the first.** The broadcast round
comes first — one 7 KB RTCM file — and the predicted round follows as a separate `0x1F/0x01` ask
after a lull. The serving loop listened only on the transfer channel, so it served the 7 KB, saw
twelve seconds of quiet, and reported success after eight seconds while the band moved on to asking
for the predicted set with nobody listening. On the wrist that is a transfer frozen at 0 % until it
times out, and the task called it a success — correct about what it had done, wrong about what was
needed. A round ending is no longer the session ending: the server now answers a fresh ask and
carries on until the caller's own deadline. Confirmed on the band the same day — all six predicted
files and the broadcast set, **806 515 B**, taken in two rounds.

**A full band is now a question rather than a failure.** 白い熊: *"the band is full and a face needs
to be removed, before a new one gets installed — however it isn't done automatically"*. It could
not be: the install had nothing to go on but a transfer that did not happen, which reads as a broken
install rather than as a full shelf. Now the failure carries the band's own list back with it, and
the window asks **which face should go**; the chosen one is removed and the install continues **in
the same session**, so the band is never left a face lighter for nothing. Cancelling touches nothing.

**The band does not say it is full, and finding that out took the band itself.** The obvious test —
`0x27/0x02` reports what it holds and a free figure — is wrong, and this shipped believing it for
one build. Measured on 白い熊's band: holding **eighteen faces and reporting 85 free**, it accepted
the announcement (`wf/3 r=0 s=1`, "send it") and then never asked for a single byte. Twice,
identically, for the same face. Its free-space number goes on claiming room long after it has
stopped taking faces, so `freeUnits == 0` would never have fired and the picker would never have
appeared. What identifies the condition is what actually happens: **the band engaged and no byte
moved**. A transfer that started and then died is deliberately not treated as this — the fix for a
dropped link is not deleting one of 白い熊's faces. Every install now also reports what the band was
holding and what it claimed was free, so the next surprise diagnoses itself.

The picker is a dialog rather than a rule (白い熊's call, 2026-08-28): the band holds twelve and what
is on the wrist is a choice, so evicting by oldest or largest would be this app deciding something
it has no standing to decide. The face on screen is offered like any other — predicting what the
band will refuse is exactly the mistake that once locked seven of 白い熊's own faces behind a rule
that did not exist. Nothing is destroyed either way: the library keeps every face, and a removal is
undone by installing it again. A face the band holds no copy of shows its ten-digit asset id and
says so, rather than showing a bare number and hoping.

**"Show on band" — changing the face without sending it again.** There is no *make active* command
in this protocol; that reading cost a face, because the tag it named (`0x27/0x03` tag 3 = 02) deletes
rather than selects. What there is instead is the observation that **installing IS activating**: the
second `0x27/0x03` of an install, tag 3 = 01, is what puts the new face on screen, and it carries
nothing but the asset id, the version and the screen size — none of which is the file. So the same
command is now sent for a face already on the band, and a face is brought to the front for one
command instead of a minute of transfer.

**Measured on the band rather than argued for**: `7186018013` was on the band and not on screen, and
the command moved it to the front in 3.7 s with **zero bytes sent**, the band's own list reporting it
as showing afterwards; the same command then put `7184229813` back. It is still someone else's
firmware, so the answer is verified rather than believed — the list is re-read and the claim is made
only if the asset now carries the showing flag. If it does not, the button says the band kept the
face it had and points at the install, which certainly works.

The same knowledge tightens the install itself: a face the band already holds is no longer sent
again. Announcing it used to end in the band silently never asking for the file, reported as "it may
already have this face installed" — a guess, where the list is an answer. On the wrist already, it
succeeds; on the band but not showing, it takes the one-command route above. Both were confirmed against the real band: `7184229813_2.1.1 already on the wrist · 0 B in 0 blocks`.

A headless caller has no dialog to ask in, so `huawei.watchface` names the band's whole shelf, and
which face is showing, in its own result text — otherwise a task run reports only that there was no
room, which is the one thing 白い熊 already knew.

The pre-flight question is on a short leash (2.5 s). Knowing what the band holds saves a wasted
megabyte, but it must never delay the report that a band has gone silent — without a bound it spent
the session's full six seconds against a band answering nothing, which the stall tests caught.

Full JVM suite green at 1832 tests, and both new screens have screenshot previews in each language.

Both halves were verified against the real band rather than against the fixtures alone: the shelf came
back as eighteen faces with `7184229813` marked as showing, and the install of a face it does not
hold raised the room question with all eighteen named.

**「健康」 is a page now, not a scene.** The band is driven from a native board of sixteen cards —
sync, the report, walks, watch faces, satellites, weather, sensors, language, pairing, diagnostics —
each a picture over a yellow button, in the order the band is actually used. Being a page rather than
a scene is the point: the other Huawei windows now open **on top of it** instead of under it. A card
hands its task over and closes, because a launcher that stays in front of what it launched is in the
way; sync is the exception and opens a dialog, having nothing to show but its own progress. The
scene it replaces and its three helper tasks are retired.

That dialog could not be dismissed, and the reason is worth recording: its progress watcher was a
`while (true)` with nothing holding it, writing the sync state every 700 ms — so OK cleared it and
the next tick wrote it back. It also overwrote the finished result, so the summary never appeared,
and it kept polling for as long as the board was open. It is a held job now, cancelled when the
dialog closes, when the run ends, and in `onDestroy`. The board's "busy" test had likewise forgotten
that a sync is something in flight, so every tile stayed live underneath the dialog and the sync tile
could be pressed again — the runner's mutex refused the second one, but a button that can be pressed
only to be told no should not be pressable.

**The band's language: one push that never worked, and one read that never can.** Both were found on
the band rather than in the documentation.

The push is accepted only *immediately after the companion announces itself*. Sent on its own in an
ordinary session, the band answers `100000` — the same success code it returns for everything — and
does not change language: a failure that reports itself as a success, which is how the old task could
claim to have switched to English while the band stayed Japanese. `pushLocale()` sends
`SetUpDeviceStatus` first, and the band now switches. This also explains why the band was in Japanese
at all: pairing used to re-assert the stored locale through `configure()`, which has that adjacency,
so the standalone action had most likely never worked.

The read does not exist. `0x0C` has no query — the set command with its tags left empty, this
protocol's own "tell me rather than propose" idiom, answers nothing — and the remaining hope, that
the language rides along in product info, is now closed: `huawei.probe` asks for **all 127
product-info tags** instead of the sixteen Huawei Health asks for, and the band returned **34 fields
with no language among them** (versions, serials, MACs, model names, a signature — product identity,
which a display language is not). So the dialog states what this phone last set, says plainly that
the band has no way to answer, and offers **both languages side by side**. That is the only correct
shape: "switch to the other one" has to know which one it is in, and that knowledge does not exist.
It also opens with no radio at all, since there is nothing to ask. All three language tasks are
retired — `バンド言語（Huawei）` pushed a fixed `%Huawei_BandLocale` and so could only ever set one
language.

**A watch-face install onto a full band no longer hangs.** There was already a free-slot pre-check
and it never fires on this hardware: the band reports **85 free while holding eighteen faces and
refusing the nineteenth**, so whatever that counter counts, it is not slots. The install fell through
to a stall that only the silence budget caught 45 seconds later — or never, if the band was saying
anything else at all, in which case it ran to the four-minute ceiling. A band with room asks for its
first block at once (a whole 921 KB face moves in about a minute across 124 of them), so a band that
accepts the announcement and then takes **no bytes** is not slow, it is full. That now has its own
eight-second budget. The band's list is also re-read when the 2.5 s pre-flight came back empty —
without a list the room question silently degraded into "it failed" — and that re-read is gated on a
live link and a short timeout, because the first version of it added dead air to a report of dead
air, which the stall tests caught by the clock.

The dialog behind it could not be read either. It carried no border — Material draws none and this
app adds its own — and its list was a plain column, so the slot squeezed the overflow instead of
scrolling it: the last row rendered as two radio buttons inside one line and everything past it was
unreachable. It is a bordered dialog now, with the faces in a framed, weighted scrolling pane. The
preview that should have caught this passed for months because the "full band" fixture held **four**
faces, and four fit; it holds eighteen now, and reports 85 free while full, so the fixture is the
band rather than a polite one.

**Scene TEXT elements honour their tap and long-press tasks.** They carried both in the model and the
editor offered both, but the renderer ignored them — so a grid of text cells looked interactive and
did nothing. Only `BUTTON` was wired, and a button cannot carry span markup, so the choice had been
silent failure or losing the formatting.

## 0.2.90+2026-08-25.04-06.g71800ef2+003 — 2026-08-27

Built on upstream OpenTasker `0.2.90` (`71800ef2`). The page stamp from `+002` turned out not to be
a walk problem — it is in every `sequence_data` stream too — so the sleep reader learns it, and the
band's naps get a name.

**It is the band's stamp, not our transfer.** `rrisqi_data.bin` comes through the identical client,
session and code path and carries none of them; if our reassembly wrote them it would have written
them there too. So the band stores GPS tracks and `sequence_data` in 976-byte flash pages, each
stamped with its own index, and Huawei Health must skip them exactly as we now do. It also settles
the GPS header that is "33 bytes, not the 32 every published description gives": byte 0 is page 0's
index, landing on a header byte that is zero anyway. All of it now lives in one place,
`HuaweiPagedFile`, which the track decoder and the sleep reader share.

**Each site is verified before anything is repaired.** At a real page boundary the byte IS its own
index, so a site that does not match is one the stamp never reached — which is what a file too big
for a single transfer window looks like past the first one. `+002` assumed every 976th byte; this
checks, and leaves an unstamped file completely alone.

**Sleep survives a stamp instead of losing a night to it.** A stamp in the top bytes of a duration
or a stage costs nothing, because real durations are minutes and stages are 1..5 — the value
underneath is read whole. A stamp in a duration's low byte is solved from the night's own identity
(anchored on the leading awake run, the last sleeping segment ends exactly on the declared wake
time), which is reconstruction rather than interpolation and declines to guess when the arithmetic
has two unknowns. And a stamp in one of the header's epochs used to make the base scan walk straight
past the night — losing it whole, from an append-only file that never offers it again; that epoch is
now recovered from the same identity. Nothing in 白い熊's seven captured nights was damaged: all four
stamps landed in configuration blocks. This is for the roughly one in three that will not.

**A nap is now called a nap.** Stage code 5 — first seen 2026-08-26, 17:04–18:37, one segment of
5580 s exactly filling its declared span — mapped to `UNKNOWN`, so an hour and a half of daytime
sleep counted as nothing at all and drew as `?`. With the code named, that session's asleep total is
5580 s and the file's own alignment check passes for it, which is independent evidence it is sleep
rather than another kind of awake. It draws in light's lane, in light's colour, labelled 昼寝: a
fifth hue would have to clear the whole palette's contrast gate first, and every nap so far is a
one-segment session of its own with nothing beside it to be confused with. The totals still keep
them apart — nap minutes are never counted as light minutes anywhere a number is shown.

**The per-beat RR tooling read three records fewer than the file holds.** 700021 carries 100 stamps
in a 97789-byte capture; two took the low byte of a record header's big-endian start, which left the
record unfindable and handed its beats to the one before it. That was the unexplained "263 of 266"
in `docs/huawei-band-pairing.md`. Headers are now found by the little-endian echo at `+0x24` — the
one copy of the start a stamp cannot also have taken — and are required to sit on the file's 4-byte
grid, without which the relaxed scan admits a mid-record offset whose echo happens to look like an
epoch. It reads **267 records, 266 self-consistent**, and the quality column comes back as exactly
{100, 50, 0} with no impossible value left in it. **No stamp has ever landed in an interval**, and
that is structural rather than lucky — beats sit at offsets congruent to 1 (mod 4) and stamps at 0 —
so every HRV metric these files named was computed from numbers that were never damaged. The two
scripts that each carried their own copy of this reader now share one, `scripts/huawei_700021.py`.

Full JVM suite green at 1827 tests.

## 0.2.90+2026-08-25.04-06.g71800ef2+002 — 2026-08-27

Built on upstream OpenTasker `0.2.90` (`71800ef2`). Two fork fixes, both found while measuring how
long the band took to get a satellite fix on 白い熊's walk that morning.

**Every walk claimed 1 h 38 m of standing still that never happened.** The byte at every offset that
is a multiple of 976 holds that block's own index — byte 976 is `1`, byte 1952 is `2` — in all three
of 白い熊's walks, across all 72 boundaries, without exception. 976 is the band's transfer chunk
size, already named in `HuaweiFileClient`. It overwrites a track byte rather than inserting one, and
that was tested rather than assumed: every way of stripping those bytes back out turns the track to
noise (7.5 % of records at the file's 1 s cadence, 64 % of steps under 5 m) where reading the file as
it arrived gives 99.6 % and 99.0 %. Three of them land in the step field of every walk and read as
gaps of 1025 s, 18 s and 4865 s; twelve to fourteen land inside the displacement floats, where —
because displacement accumulates — one garbage value does not spoil a point but translates the whole
rest of the route. The decoder now knows where they are: a step whose high byte is lost falls back to
the low byte, which is intact; a step whose low byte is lost takes the neighbour's cadence; a lost
displacement is interpolated from the records either side, which are always whole (65 records apart).
Each such point carries `mended`, because none of them is a reading.

**The band's own summary is the referee, and all three walks now land on it.** Track span plus the
head start before the first fix, against the band's own duration: 1763 + 4 against 1767 (2026-08-23),
1326 + 6 against 1333 (2026-08-25), 1730 + 21 against 1750 (2026-08-27) — each within a second or
two of a figure they used to miss by an hour and a half. Before this, that first walk decoded as
2 h 08 m. `HuaweiWalkShapeTest` asserted
only that a walk lasted between 30 and 300 minutes, which is how a 29-minute walk passed as two hours
for a week; it now asserts the exact span and the block-index count. The raw `.bin` is kept for
exactly this reason, so the walks already on disk were repaired by re-decoding rather than re-walking.

**The satellite watch was a one-minute watch.** `TaskRunner` wraps every action in
`withTimeout(actionTimeoutMs(type))`, and `huawei.gnss` was not in that table — so 衛星待受's
`wait=3600` was a fiction and the hour-long watch died after 60 s. The one catch on record (2026-08-26,
39 s) survived only because the band happened to ask inside that minute. The band raises its request
when an outdoor walk starts, so a watch that cannot outlive a minute cannot be standing when it
matters. `huawei.gnss` now has its own budget, and the action caps its own wait so that its ceiling
is the one that fires. `huawei.workouts`, `huawei.charts` and `huawei.unpair` were missing too: a
walk fetch through a task was killed mid-transfer, which leaves the band mid-conversation with no
companion — the failure the rest of that table exists to prevent.

Full JVM suite green at 1817 tests.

## 0.2.90+2026-08-25.04-06.g71800ef2+001 — 2026-08-26

Built on upstream OpenTasker `0.2.90` (`71800ef2`). A pure sync: no fork behaviour changes, and the
first build on the new upstream line.

**Upstream's whole `0.2.89`/`0.2.90` line is one bug, found at both ends — Tasker's "Run only if"
guard.** Tasker exports a guard as a sibling `ConditionList` element on *any* action, not as flat
`Str` args and not only on `If`. The importer never read that element, so every guarded action came
in unconditional and an `If`'s own test degraded to the literal `true` with no warning at all; in one
real backup that silently mangled **118 of 210 actions**. And even with the guard imported intact the
engine ignored it on **flow-control** actions, because those dispatch through `stepControl` before
the generic condition check every ordinary action passes — so an imported "Stop If" stopped the task
unconditionally. An unmet guard now skips the control action instead: `Stop` falls through, `For` and
`Try` skip their block, `End For` exits the loop, and a guarded `Else` behaves as Tasker's `Else If`.
Tasker XML **export** writes the guard back as a real `ConditionList`, so a guarded action finally
round-trips; one that cannot fit Tasker's single `lhs`/`op`/`rhs` shape, or that carries a secret, is
dropped with a warning rather than exported wrong. Imported `Matches` conditions run through the same
linear-time RE2 path and length bounds as every other runtime pattern, and Tasker's regex ops 4 and
5 — which have no regex operator to land on and therefore degrade to a plain wildcard — now say so as
a lossy warning instead of changing semantics quietly.

**`BUILD_NUMBER` reset to 1, legitimately.** `appVersionCode` itself moved (90 → 92), which is the
one case where a reset is not a downgrade: `92 × 10000 + 1 = 920001` clears the `900036` recorded in
`LAST_BUILT_VERSION_CODE`, so `buildFork`'s own guard passes rather than being talked past. A sync
that moves only the `.g<sha>` pin still leaves the counter running.

**Verified rather than assumed.** The Room migration chain was replayed `--all` — every exported
version from 10 reaches 29 with exactly the schema Room expects — and the full JVM suite ran green at
1814 tests. The schema did not move in this sync; the replay is what proves it, since Room validates
against its exported JSON only when it opens a database that already exists.

## 0.2.88+2026-08-21.18-40.gb5e3e38e+036 — 2026-08-26

Built on upstream OpenTasker `0.2.88` (`b5e3e38e`). Also carries the `0.2.88` sync itself and the
adoption of upstream's `core:*` module split.

**`ui.click` — press a control in another app by the words on it.** Built for the physical-key
camera bindings, where the double press must land on the photo tab and the triple press on the
video tab. By LABEL rather than coordinate, because the Mate XT reports a different geometry folded
and unfolded and a remembered x/y lands somewhere else on the other panel; and with several
candidate labels, because the caption is in whatever language the phone is set to. The accessibility
service had `flagRetrieveInteractiveWindows` but not `canRetrieveWindowContent`, so it could not
read another app's nodes at all — that is now on.

**The physical-key camera bindings, fixed.** The triple press had been firing the non-secure
`VIDEO_CAMERA` intent; only the secure camera activity may appear over the keyguard, so video
started BEHIND the lock screen and was revealed only by unlocking. Both presses now open the secure
camera — which records video perfectly well once running, the restriction being on which activity
may appear rather than on what it does — and each then names its own tab. That second half also
fixes the sticky mode, where a double press after a triple press reopened straight into video
because nothing had ever said which tab was wanted.

**The band gets its satellite data, with no Huawei account anywhere.** `huawei.gnss` is the first
thing here where the band drives and we answer: it raises a request, names what it wants, and pulls
over a second service in an order we do not choose. Broadcast ephemeris is downloaded from an open
Huawei endpoint — no token, no signature — unpacked from gzip, and served on demand. Confirmed on
the band 2026-08-26: asked while starting Outdoor Walk, it took our own 7403-byte RTCM file 39 s
after the watch opened.

The band asks for two different things and only one of them is reachable. Its Update button wants
the PREDICTED set, whose endpoint is signed with a credential Huawei issues at runtime to Health's
package and certificate — there is no secret in the APK to lift, so that half is served from
captured files. When the band actually needs a fix it asks for broadcast ephemeris instead, which we
can refresh freely and forever. The whole open type-space was swept to be sure: nine valid bits,
~14 KB of RTCM, nothing like the predicted set.

**The band's weather works.** It had been frozen on 2026-08-23 for two days while
`天気送信（Huawei）` reported "Weather pushed" after every run, and the cause was not the one every
theory that afternoon assumed.

The band treats the current-weather push (`0x0F/0x01`) and the forecast (`0x0F/0x08`) as **one
record**. Send an invalid forecast and it discards the push with it — silently, having already
answered the push with a success code. And the forecast is refused unless it carries **exactly 24
hourly entries and at least 8 daily ones**: 23 hours is refused, 7 days is refused, and Health's own
bytes are refused when merely fewer of them are sent. We had always sent one hour and one day, so
every forecast this app ever produced was thrown away, and the reading went with it. The refusal
code is `115001`, and we had been discarding the band's reply to the forecast without looking at it
— `runCatching { sendLarge(…) }` and nothing more, which is exactly why a push that never landed was
indistinguishable from one that did. It is now read, and a refusal fails the task loudly.

**Three fields named off the band's own screen**, where a byte-level capture could not name them:
tag `15` is the **UV index** (it had been hard-coded to 3 and labelled unmapped, because Health's
four captured pushes all happened to carry 3), tag `16` is **humidity**, and tag `17` is **wind
speed in km/h** — which sat in the notes for two days as "unmapped, temperature-like" because
Health's value was 19 against a 17 °C reading, and a capture cannot tell a wind from a temperature.
The hourly `7` series, previously an unexplained run falling to zero at dusk, is the hourly UV, and
the band's "Highest level" is its maximum.

**Seven of `rrisqi`'s ten fields are named: it is a standard HRV panel.** `f2` is the SD of heart
rate, `f3` the RR range, `f5` RMSSD, `f6` the mean RR interval, `f7` the Poincaré SD1/SD2 ratio, `f8`
HF power and `f9` LF power. Each was claimed only on a **scale-free fit whose constant came out at
1** — a fit that reproduces the field from the per-beat series with no free scaling — and never on a
correlation, because on data this collinear a correlation proves nothing. That is not a stylistic
preference: both earlier readings of `f4` and `f10` were made on correlation and both were wrong, and
they are withdrawn here rather than left standing. The remaining three keep their recorded ranges and
no name.

**Sun and moon need nothing from us.** With no moonrise, no moonset and no phase byte sent, the
band's Moon and Moon-phase pages are still correct — it computes them from the position frame.

**The condition icons are measured, not guessed.** Three sweeps were pushed in which every cell
printed its own code as its temperature, so a photograph labelled each icon with no counting. The
first swept the wrong field — hourly tag 4 is the condition, not tag 6 — and the hourly and daily
spaces turned out to be one table, 0–35, with 36–47 all drawing the same plain sun where the range
ends. `wind` had been falling back to a bare cloud because nothing in 0–23 depicts wind; the icon is
`35`, bare wind lines.

The sweeps also overturned one of their own readings, which is the point of doing five of them:
codes 5 and 6 looked like mixed sleet/hail in a photograph taken alone, and `sleet`/`hail` were
mapped onto them. Photographed side by side with a known rain icon between them they are plainly a
sun-behind-cloud and a plain rain — comparing two icons from pictures taken minutes apart is not a
comparison. **The band has no sleet or hail icon at all**: its set runs sun / cloud / rain / snow /
fog / wind / thermometer and stops. Both words now fall to the nearest real family and the code says
plainly that this is a choice between two imperfect answers rather than a precision the band offers.

The action gains `uv`, `wind`, and the parallel series `hourly`, `hourly_uv`, `hourly_condition`,
`hourly_feels`, `daily_high`, `daily_low`, `daily_condition`, matching the 天気 `QUERY_WEATHER`
contract key for key. Until that app supplies the series, one reading is repeated across the 24
hours and 8 days the band demands, and the action says so — `accepted (24h/1 real, 8d/1 real)` —
rather than letting a flat line read as a forecast.

## 0.2.87+2026-08-20.05-47.g4fc906f7+083 — 2026-08-24

Built on upstream OpenTasker `0.2.87` (`4fc906f7`) — the same base as `+002`; everything below is
the fork's own.

**A HUAWEI Band 11 Pro, with no Huawei account and no Huawei software.** The whole conversation is
reimplemented from a capture of Huawei Health talking to the band: Bluetooth **Classic RFCOMM on
channel 16** (not BLE — the service is invisible to a normal scan and only `sdptool records` shows
it), Huawei's `0x5A` framing with CRC16-XMODEM, the **HiChain3 bind/auth handshake**, and an AES-GCM
session over it. A factory-reset band reaches a working watch face in ~15 s with the phone as its
only companion. Pairing is a real BR/EDR passkey confirmed on both sides; changing companion needs
only the band's own Settings → Disconnect, not a factory reset.

**「健康（Huawei）」 — its own report**, brought in line with the Hume one: the morning rating in a
thick-bordered yellow pill at the very top with the register folded into it as a clickable
blue-bordered pill, then 「毎晩と運動」, 回復, 健康指数, and steps → sleep → the rest. Steps blue, heart
rate red, blood oxygen orange-red. Every detail page scrolls and pinch-zooms across the **whole**
archive — including the Hume era before this band existed, drawn as history rather than pooled with
it, thinned by keeping the first reading per window and never averaging.

**「バンド比較」 — the two bands side by side, never merged.** Band 11 solid on the upper track, Hume
hollow below, one shared time axis and one shared scale, with a rail carrying the signed difference
and a coverage tri-state. Device is encoded four ways — track position, mark fill, row label, rail
tick direction — and none is colour, so it survives greyscale and red-green colour blindness.
Bland–Altman is refused by name: its x-axis is the mean of the two devices, the one number that must
not exist here. Only-one-band-has-this-minute is a first-class cell with its own footer count, and
the invariant `both + humeOnly == humeSamples` is pinned by a test — the reader's proof that nothing
was pooled.

**Watch faces: 45 captured, installable, removable.** Faces cannot be built — the band refuses any
whose announcement is not signed by Huawei — so they are lifted from Health's own downloads, verified
against the digest the phone sent the band, and archived one ZIP per face with its preview. A grid
installs any of them and reads back what the band holds. `0x27/0x03` tag 3 is **01 = install,
02 = DELETE**, and there is no activate command: the version that "activated" a face was deleting the
one it had just sent, proven across 33 captured installs.

**Walks, with their GPS tracks, handed to 白い熊 地図.** The track format is decoded from the band's
own file — the header is **33 bytes, not the 32 every published description gives** — and a walk is
kept as its own folder with the raw `.bin`, the route as GPX, the summary, and the pictures 地図
draws. 「運動（Huawei）」 is a grid of walks; one tap opens the large map, and 地図 renders it offscreen
from its offline maps and hands back two PNGs we copy and keep, so the grid still draws when 地図 is
frozen. Opening a walk in 地図 is an Activity rather than a broadcast, because a receiver with no
visible window may not start one.

**Weather on the band's face, fetched by 白い熊 天気** — so no second app ever sees the location. A
provider picker lists what 天気 holds for the place and stores the choice; the band is pushed
temperature, high, low and humidity, since it never fetches anything itself and displays whatever it
was last given.

**The band's language is pushed, not chosen.** It has no language menu at all; the companion sends
`0x0C/0x01` with a BCP-47 tag and a units flag, which is why a trip to another phone silently turned
it English. Two hand-flip tasks set Japanese and English, and nothing sets it automatically.

**物理鍵 — the camera on either volume key, and hold-to-zoom.** Double-press opens the camera on
*either* key, triple-press opens video on either, and while the camera is in front a single press
shoots while a hold zooms. Only vol-down had triple-press before, so a triple binding on vol-up could
never have fired however correct it looked. A long press was a single event by construction, so
hold-to-zoom moved exactly one step; it now repeats until release as a **separate** event type, so
everything bound to `long` — locking the phone, starting a recording — still happens exactly once.

**A grabber that comes back.** 設定 `[01]` kills the key grabber so a restart picks up new settings,
and the rebind raced the dying process, which had not released its `EVIOCGRAB`. One such failure
latched the app into the `getevent` detect-only fallback **for the life of the service** — a fallback
that publishes only short and long and consumes nothing, so double, triple and the volume panel all
died together while a long press kept working. It now retries, and a deliberate kill clears the
count.

**Four reasons the Huawei charts looked empty, all ours.** The sync pointer never looked back;
absent step records mean zero rather than missing; resting heart rate is the band's own null until it
has computed one; and the sleep parser read only the first night in an append-only file. Fixed, with
a 26-hour lookback floor.

**The band's own time fields, corrected.** Workout "end" (tag `0x05`) is `start + ACTIVE duration`,
not when the walk ended — a real walk spanned 2 h 08 m of wall clock across three recording chunks
while the band reported 29 minutes. Durations are now labelled `active` and `span` so the two devices
stop looking as if they disagree. And the band does **not** under-report distance: three
implementations agreeing on 2340 m were one method implemented three times, and a dense polyline over
noisy fixes over-measures by construction.

**The file channel, left alone between pulls.** `0x2C` degrades under repeated use — the same file
returned 54, 54, **8**, 58 and 60 blocks across one day, the 8 coming six minutes after two large
pulls. A pull inside a ten-minute window is now refused with the time remaining rather than
attempted, and the timestamp is written *before* the fetch, since it is the use that degrades it.
Along the way the transfer itself was fixed: `FILE_NEGOTIATE`'s answer was being computed and
discarded, `fileStart`'s `offset` had always been called with `0` so only the first 200-chunk window
was ever fetched, and a short transfer threw its bytes away instead of returning them.

**The adb bridge no longer ANRs.** `goAsync()` is not a licence to take as long as the work takes: a
background broadcast must finish within 60 s or the system faults the app, and pulling files off the
band exceeds that. The reply is now bounded and the work is not.

**Left unnamed on purpose.** `rrisqi_data.bin` carries ten float fields per window; two are pinned —
the valid-interval count, and the mean RR interval, which reproduces Health's heart rate at 2.15 bpm
RMSE and is the only fit under 6 bpm across all 66 byte positions and both endiannesses. One more has
a strong hypothesis. **The remaining seven are left unnamed**, with their ranges and six measured
invariants recorded instead, because two of them happened to match a displayed value once and that is
what coincidence looks like with seven candidates.

## 0.2.87+2026-08-20.05-47.g4fc906f7+002 — 2026-08-20

Built on upstream OpenTasker `0.2.87` (`4fc906f7`).

**The app picker could not see the app you wanted to blacklist.**

The kanji clock's top bar is suppressed in whatever apps you list, and the list is edited by
`相撲字時計⇨隠すアプリ選択`, which opens the multi-select grid. Searching it for `photos` returned
nothing — while `com.huawei.photos` and `com.huawei.ohos.photos` are both installed.

The search was innocent: it has always matched the package id as well as the label. The grid it
searched was the problem. `AppMultiSelectDialog` kept only *user* apps —

```kotlin
(info.flags and ApplicationInfo.FLAG_SYSTEM) == 0 ||
    (info.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
```

— and the gallery is preinstalled and never user-updated: `flags=[ SYSTEM HAS_CODE … ]`, code path
`/hw_product/app/Gallery2`. It never entered the list, so the query had nothing to match, and the
failure read as a broken search rather than a filtered list.

**Which of the two packages actually matters** was worth settling rather than guessing. With the
gallery open, the resumed activity is `com.huawei.photos/com.huawei.gallery.app.GalleryMain` — the
classic Gallery2, not the HarmonyOS `PhotosHm`.

**The second package cannot be reached at all.** `com.huawei.ohos.photos` declares no MAIN/LAUNCHER
activity and EMUI does not list it as force-queryable, so it falls outside every `<queries>` entry
this app declares, and `QUERY_ALL_PACKAGES` is not an option. In `dumpsys package queries` our
intent-visible set holds 447 packages: `com.huawei.photos` is among them, `com.huawei.ohos.photos`
is not.

Three escapes, all in the picker:

- **⚙ → "System apps"**, persisted alongside the tile knobs, drops the user-app filter. Off by
  default, so ordinary lists stay uncluttered.
- **The empty-search state offers the same switch inline.** A fruitless search for a stock app is
  exactly where the filter bites, and the switch would otherwise stay buried behind ⚙.
- **Typing a package id offers "＋ Add"**, which puts that package in the grid, ticked. One Android
  hides from us is still perfectly blacklistable: the foreground package arrives through
  accessibility, which owes nothing to package visibility.

An older flaw fell out of the same fix. A selected package the grid could not show was invisible —
yet it was pre-ticked into the selection map and written back on OK, so it survived every edit while
being impossible to see or untick. Such a package now gets a stand-in tile labelled by its id.

## 0.2.87+2026-08-20.05-47.g4fc906f7+001 — 2026-08-20

Built on upstream OpenTasker `0.2.87` (`4fc906f7`). Upstream moved its own version literals for the
first time in three syncs — `0.2.86`/`88` → `0.2.87`/`89` — so the build counter resets to `1`.

**Upstream sync: 7 commits.** One of them is a whole-app UI redesign, and this fork does not take it.

`feat: unify workspace visual hierarchy` reworks Profiles, Tasks, Variables, Flow, Scenes, Inspector,
Setup, Run Log, Diagnostics and Settings onto a single compact true-black page hierarchy: promoted
project scope and search, a standardised five-item bottom bar with the advanced workspaces folded into
a More menu, tightened card and permission-row density, a re-cut type scale (`headlineSmall` 26 sp
SemiBold → 30 sp Bold) and new corner radii. It lands squarely on the seven screens this fork rewrote
or deleted, so taking it would have meant rebuilding our UI on top of theirs.

The screens went back to the fork's own version — `ActiveAutomationLists`, `PermissionOnboardingScreen`,
`RunLogScreenContent`, `VariablesScreen`, `ContextInspectorScreen`, `AutomationFlowScreen`,
`TermuxScriptAllowlistCard` — and our deletions of `DiagnosticsScreen`, `ProjectScopeBar`,
`SceneLibraryCards` and the 35 refreshed screenshot baselines stand.

**Two of those merges did not compile, and one was worse than that.** `RunLogScreenContent` and
`VariablesScreen` silently absorbed upstream's new summary-card header, which reads `interrupted`,
`totalCount` and `Icons.Filled.VisibilityOff` — names our composables never had. `PermissionOnboardingScreen`
came out with two different `when` blocks over `PermissionAction` interleaved: upstream's Shizuku
branches spliced into the middle of our device-admin branch. And `primaryNavigationScreens` in
`ActiveAutomationUi` ended up listing `OpenTaskerScreen.Setup` twice — upstream added it in a region
that merged cleanly, our side added it inside a conflict hunk — which would have put two Setup entries
in the bottom navigation.

**What we did keep from upstream.** `ThemeMode.fromString` now returns `Amoled` rather than `System`
for a first launch or an unrecognised stored value, and maps `"system"` explicitly instead of reaching
it through the fallback. Accessibility semantics restored across the redesigned screens where they
touch code we share. `release-truth.json` takes upstream's new tag and version pins while keeping our
capability counts (175 registered actions, bundle schema 5, Room schema 27).

Everything else in upstream's `v0.2.87` changelog — the SAF-folder `.otbackup` v2 snapshots, the speed
context's leaked GPS listener, `screen.off` sending the non-toggling sleep key, the dormant
AppFunctions surface — was already in this fork before the sync; `master` sat on the AppFunctions
commit itself.

Room schema stayed at 27, so no migration replay was needed.

## 0.2.86+2026-08-12.15-45.ga1fe8154+029 — 2026-08-20

Built on upstream OpenTasker `0.2.86` (`a1fe8154`).

**An afternoon nap no longer stands in for the night.**

Four things on the 健康 screens read one sleep session — the Sleep headline, the stage table, the
**健康指数**, and the **回復** card's awake minutes — and the one they read was whichever session
**ended last**. A nap ends later than last night, so a doze on the sofa took all four with it.

A night is defined by **when** it happened, not by how long it lasted. A half-hour doze at 03:00 is
part of the night; three hours at 16:00 is not. So the test is the session's **midpoint** against a
21:00–09:00 window — and on 白い熊's own month the two populations are nowhere near each other:

| | midpoints |
| --- | --- |
| the 19 nights | 01:27 – 04:50 |
| the 5 naps | 11:32, 15:53, 16:23, 18:11, 19:11 |

Nothing at all falls between 04:50 and 11:32. The nearest nap sits 1 h 49 m outside the window; the
nearest night, 4 h 10 m inside it.

**A length test was the obvious alternative, and it is wrong.** `RecoverySource.MIN_NIGHT_MINUTES` is
four hours, and on 2026-08-04 白い熊 slept **03:21–06:19** — 178 minutes, a short broken night that a
duration floor files as a nap. Time of day gets it right; length does not.

Replayed across the archive, all 24 sessions classify correctly and every one of the five nap days
now reports its night instead:

```
nap 08-01 11:15->11:48 0h33m   ->  night 07-31 21:21->07:09  9h33m
nap 08-02 18:56->19:26 0h30m   ->  night 08-01 23:28->05:50  6h22m
nap 08-04 15:25->17:20 1h55m   ->  night 08-04 03:21->06:19  2h58m
nap 08-11 17:53->18:28 0h35m   ->  night 08-10 23:10->06:54  6h56m
nap 08-15 15:09->16:36 1h23m   ->  night 08-15 00:21->05:34  5h03m
```

The 19 night-only days are untouched.

Two further decisions:

- **The chart still draws every session.** A nap happened and the hypnogram should show it; what it
  must not do is answer "how did I sleep".
- **With no night on record the headline is a dash**, not the most recent session. Falling back would
  reintroduce precisely the bug this prevents, and a dash above a day table full of dated rows is the
  truthful answer.
- **The recovery baseline gets the same guard**, where a four-hour Sunday afternoon would clear the
  length floor and enter as a night. It changes nothing on the data to hand — the longest nap on
  record is 178 minutes, already below the floor — so it is defence rather than repair. The four-hour
  floor stays where it is for its own separate reason: the nocturnal-HR estimator needs onset + 30 min
  and then four hours, which 178 minutes cannot fill.

## 0.2.86+2026-08-12.15-45.ga1fe8154+028 — 2026-08-20

Built on upstream OpenTasker `0.2.86` (`a1fe8154`).

**A night is no longer cut in two by a trip to the bathroom, and 健康 switches language from the
report itself.**

### A half-hour hole no longer ends the night

The band reports sleep as segments, not nights, and it stops emitting stages while you are out of
bed — so getting up punches a hole in the record. Segments closer together than the stitch tolerance
are one night; anything wider starts a new one.

On 2026-08-20 the band left a **29-minute** hole at 04:00. The tolerance was 20 minutes, so a 7h05m
night was split in two and the screen announced its **1h39m tail** as the day's sleep. That fragment
was not confined to the headline: the stage table, the 健康指数 and 回復 all read the latest session,
so all four graded the night on its last ninety-nine minutes.

The tolerance is now **90 minutes**, and the number is measured rather than picked. Across the 117
sleep segments of 2026-08 the gap distribution is bimodal with nothing in between:

- every gap that falls **inside** a night is 0–19 minutes, save the one that caused this;
- the shortest gap that genuinely **separates** two sleeps is **197 minutes** — an evening nap on
  08-02 ending 19:26, before a night starting 22:43.

Twenty minutes sat on the edge of a cluster with no margin at all. Ninety sits in the middle of the
empty band: three times the worst hole ever observed, less than half the shortest real separation.
Erring towards stitching is also the safer side empirically — a fractured night has happened, a nap
within ninety minutes of a night never has.

Replayed against the whole archive, exactly **one** session of twenty-five changes: the two fragments
become one 7h05m night. Every other night is byte-identical.

### 日本語／英語, from the report itself

A pill on **every page of the report** — the dashboard's sync line, 運動と回復, and each individual
page from Sleep through 血圧, 健康指数 and 回復 — flips the window's language without leaving it.

It goes the long way round on purpose. Writing the display preference directly would be one line, and
would leave `健康の設定 -- [727][01]` still saying `en-US` while the window showed Japanese — with the
next run of that task, which happens on every 起動完了, silently undoing the switch. Whichever of the
two you believed, the other would be lying. So the pill does what 白い熊 would do by hand, in the same
order: **rewrite the value in the task, save the task, run the task.** Running it is not a flourish —
`var.set` is what publishes `%Band_Language`, and the task's closing `flash` is the confirmation.

The settings task sets variables and nothing else, though: `band.charts`, the action that persists the
preference the window reads at launch, lives in `健康 -- [727]`. So the switch writes that preference
itself, after a successful run, with the value the task just published. Without it the pill would
appear to work until the system recreated the window.

- **Found by what it sets, not what it is called.** Any task defining `%Band_Language` is the settings
  task; the canonical name only breaks a tie, and a genuinely ambiguous workspace is reported rather
  than guessed at.
- **One value changes and nothing else.** The labels in that task are the bilingual documentation of
  every band setting, and a test asserts they come through the rewrite untouched.
- **Yellow border, no fill** — this app's settled grammar for a live control. It follows
  `colorScheme.primary` rather than a literal `#FFFF00`, so it survives a theme change.
- The pill sits on the sync line beside the last-sync datetime, and in the shared report header
  between the title and the ⓘ, where it lands in the same place on every page regardless of title
  length.

### Behind it

- The 健康 window's language became reactive state rather than a value read once at launch, and a
  switch reloads the dashboard model so the strings it bakes at build time — the sync status line,
  the chart footers — follow too, not just the ones resolved at draw time.
- `DetailHeader` is where the pill lives for the report pages, which made it one change rather than
  nine; 健康指数 and 回復 get it because those screens return early only *after* the header row.
- `SyncHeader` went from `private` to `internal` so the screenshot previews render the real header
  rather than a copy of its layout. Four new reference renders cover both the sync line and the report
  header, at the folded 413 dp width in both languages — the two rows this could have wrapped.

## 0.2.86+2026-08-12.15-45.ga1fe8154+024 — 2026-08-18

Built on upstream OpenTasker `0.2.86` (`a1fe8154`).

**The 健康 screens now fit the phone folded, and every list of days says which month it is in.**

The phone is a tri-fold. Its cover panel is **413 dp wide** — measured off the running app rather
than guessed, from 34 dp tiles rendering 83 px at the device's 390 dpi override — against 840 dp
semi-folded and 916 dp unfolded. Three screens had been laid out for the wide ones only:

- **日ごとの記録** was six columns of fixed dp adding to 748. Folded, three of them were off the
  right-hand edge of the screen with no way to reach them. It now has a narrow set — the same six
  columns at 15 sp, fitting in 366 dp. Not fewer columns: a column that is off the screen and a
  column that was never rendered read identically, and only one of them is honest about it.
- **The 1–5 key** clipped to `1 Grea` / `2 Goo` / `4 Below p`, which turns a key into five colours
  with no names attached. It breaks over two rows folded, 1–2–3 then 4–5, rather than shrinking.
- **The 回復 card's usual range** was the only cell on a marker row with no width floor, so Compose
  handed it the leftovers and broke `usual 58–68` down the right edge one character per line. It
  moves to its own line under the value. It is not shortened and not dropped — `58 bpm · usual
  55–61` is the whole brief of that card, and a banded number with its band hidden is precisely the
  reading it refuses to give.
- **The night table** wrapped `2026-08-18 (Tue)` and `36.4` onto two lines each. The date stacks as
  `08-18` over `Tue`, the rating puts its word under its digit, and the width freed goes to the
  three value columns.

Every one of those is gated on the `isNarrowScreen()` the list screens already use, which is true
folded and false in both other states, so no wide layout moves.

**The calendar in 運動と回復 became a fixed window that scrolls.** It was five weeks that grew with
the data; it is now seven Monday-aligned weeks — about a month and a half — inside a card of fixed
height, opening at the bottom on today. Fixed so the screen below it stops moving as the weeks
accumulate; Monday-aligned so the window's length does not depend on which weekday today happens to
be. The weekday header stays outside the scroll, because a header that scrolls away is never there
when it is wanted.

**Which makes month rules worth having** — and they are also what paid for the narrow tables. A date
on every line is not orientation: forty dates are forty dates and the eye reads none of them. Each
month now opens with one yellow rule carrying its name, in the calendar and in both day tables,
drawn above the row that contains the 1st. Because that rule carries the year, the narrow tables can
take the year off every line, which is exactly the width the date column needed.

In Japanese the rule reads **令和八年 八月** — the imperial year, kanji numerals only, `元年` for the
first year of an era. That is the rendering the sister calendar fork already prints, reached by a
different road: `java.time.chrono.JapaneseDate` and a dozen lines of numerals rather than ICU,
because the whole problem here is two small integers, and staying off `android.icu` means the
strings are pinned by ordinary JVM unit tests and render in the offline previews. An ICU call would
do neither. The era comes from the calendar and not from arithmetic, so January 2019 is 平成
三十一年 and May 2019 is 令和元年.

`HealthFoldedPreviews.kt` renders 回復, 運動と回復, 日ごとの記録 and 健康指数 at both panel widths
and in both languages, which is how all of the above was checked — the phone is normally locked, so
`screencap` returns the keyguard and the build machine cannot photograph a running layout. Its
fixture is anchored a month in the past deliberately: the calendar rings today from the clock, so an
anchor on the day of writing would make every committed reference differ a day later for reasons
that have nothing to do with the layout.

## 0.2.86+2026-08-12.15-45.ga1fe8154+023 — 2026-08-17

Built on upstream OpenTasker `0.2.86` (`a1fe8154`).

**Nothing in the app changed.** This release exists because the fork can now *look* at its own UI
without a phone, and the layouts of the previous release are the first thing it looked at.

`app/src/screenshotTest/` renders `@Preview` composables to PNGs on the build machine, and it had
never once worked here. It failed with *"There are test sources present … did not discover any
tests"*, which reads like a misconfigured source set and sends you after Gradle, AGP and plugin
versions. The real cause is that the screenshot engine discovers methods annotated
`com.android.tools.screenshot.PreviewTest`, **not** `@Preview` — and nothing in this toolchain
generates that annotation. It is a public annotation in `screenshot-validation-api`, already on the
screenshotTest classpath; applying it by hand is the entire fix. Ruled out along the way, so they are
not re-investigated: the plugin version (alpha15 and alpha16 behave identically, and alpha15 stays
pinned), the JUnit Platform version, `testClassesDirs`, and the class scan itself — running the
engine's own `PreviewMethodFinder` standalone against the real config found the preview immediately.
The break was purely in discovery.

Upstream's `ComposeScreenshotPreviews.kt` is deleted with its 44 reference images. It was written
against upstream's screen signatures and this fork has moved them — `OpenTaskerTheme` no longer takes
`darkTheme`/`amoled`/`highContrast`, `ProfilesScreen` gained `groupOps`/`projectFilter`/`projects`/
`onReorderProjects`, `DiagnosticsScreen` is gone outright — so it could not compile and took the whole
source set down with it. Repairing it would be a tax paid on every upstream sync for previews of
screens this fork has changed; the fork keeps its own instead.

Those are the 辺一覧 and 鍵一覧 sheets at both panel widths and in both languages, with the markup
exactly as `scene.gestures` and `key.bindings` emit it and the dialog's own text-slot padding, so the
render matches the phone rather than inventing artefacts of the fixture. The committed baselines make
`validateDebugScreenshotTest` a regression gate on the layout as well as a way to see it.

This is worth a release of its own because of what it prevents. Those sheets shipped twice —
indentation, rails, section rules, then the language variants — compile-verified, unit-tested, and
never once looked at, because the phone is normally locked and a screenshot of it is not something
the build machine can take.

## 0.2.86+2026-08-12.15-45.ga1fe8154+022 — 2026-08-17

Built on upstream OpenTasker `0.2.86` (`a1fe8154`).

**Two of this workspace's most-used bindings were, until now, unreadable.** An edge bar is a
transparent strip whose entire content is its gesture config — and that config has no field in the
scene editor, so the only way to learn which swipe ran which task was to read an export. A physical
key is worse: the map is not a table anywhere, it is spread across one profile per gesture, several
of them further narrowed by a device state, so answering "what does a double-press do?" meant opening
eight profiles one at a time.

**`scene.gestures` and `key.bindings` read those rows back out.** One lists side → bar → gesture →
task, the other key → press → task, and because both are generated from the same rows the gesture
detector and the profile engine read, a sheet cannot disagree with what the finger actually does. The
key sheet prints the condition that picks between two bindings on one press — Vol-Down short is
録音停止 *while recording* and 下・単押し otherwise — names the profile to open to change it, and marks
any profile switched off. A bar with nothing bound is skipped rather than printed empty, and a whole
side with nothing bound prints no heading at all. A legacy numeric binding is resolved to its task's
name; one that no longer resolves is called out rather than silently dropped, which is precisely the
thing a reference sheet ought to expose.

**`dialog.text` became a page rather than a paragraph** to show them: a `size` that drops the
platform's fixed dialog width and lets the body scroll, a `markup` body with headings, bold,
underline, rules and bullets, and `text_scale` for reading at arm's length — line spacing and indent
steps scale with the glyphs, so enlarged text is neither cramped nor pushed off the folded cover
panel. **Indentation is not written out; it follows the headings**, so an outline needs no counted
spaces. The visual language is the appearance page's own — accent section headers ruled to the width
of their own text (`IntrinsicSize.Max`, because a CJK heading's *minimum* intrinsic width is one
glyph), a hairline between sections, quieter sub-headers, an accent rail down each indented block —
so a generated sheet looks like the rest of the app. Every knob defaults off: existing dialogs are
pixel-identical.

**One `lang` argument switches the whole document.** Unset follows the device; `ja` and `en` force
one regardless, so the same map can be read in English on a phone that is never in English. Caller
strings that differ by language are written `日本語|English` and picked the same way, and the footer
moved into the action — it has to, since `%<store>_count` does not exist yet when the action's own
arguments are expanded, hence a `{count}` placeholder. What is never translated is your own names:
scenes, tasks and profiles print exactly as written.

**Groups can be reordered at last.** Their order came from a `position` written once when the group
was created, and nothing since could change it — nesting, renaming, folding and deleting all existed,
but not moving. A group header now **vibrates and lifts on a long press**, and dragging drops it among
its siblings with an accent line showing the landing slot.

The long press was already taken by group multi-select. Rather than pick a winner the two split on
whether you move: **hold-and-release still selects exactly as before, hold-and-drag reorders.** That
required taking `onLongClick` off the header's clickable entirely and driving both outcomes from
`detectDragGesturesAfterLongPress`, because a long-click wired in parallel fires the selection the
instant the timeout elapses — halfway into a reorder. Crossing the middle of a sibling's *header*
lands you after it, so passing a large expanded group is one gesture rather than a scroll past all of
its children. Re-parenting stays on the ⋮ menu, where the target is named: inferring "nest this, or
just passing over it?" from a position between a parent and its first child is the kind of guess that
quietly loses a layout. The drop arithmetic is unit-tested off-device — an off-by-one there reads as
the feature being broken while looking perfectly fine in a screenshot.

## 0.2.86+2026-08-12.15-45.ga1fe8154+015 — 2026-08-16

**A border on a calendar tile now means today, and means nothing else.** The marker count rang the
tile in the tile's OWN ink — which is yellow on a 3 and white on a 5 — so the moment today gained a
border of its own the grid held three different borders saying three different things, and a 3 from
two weeks ago was indistinguishable from this morning.

The ring is gone rather than recoloured. The fills have been solid and unbordered by 白い熊's own
decision since 2026-08-12, so any ring at all was a border on a solid fill; recolouring it would have
kept the collision and merely moved which step it lands on. The count it carried is on every line of
the table below, beside the values that produced it — which is where a count belongs once the tile
itself is a reading rather than a tally. (白い熊: "remove the yellow border from ordinary 3s and the
white border from 5s".)

## 0.2.86+2026-08-12.15-45.ga1fe8154+014 — 2026-08-16

**A score is now filed under the morning it was given, not the evening the night began.** It is an
appraisal made on waking — so the morning is what names it, and the calendar tile for the 16th is the
morning of the 16th, whatever time the light went out.

Keyed on the night's START, the name depended on which side of midnight the bedtime fell. 白い熊's own
archive settles what that meant: of the fourteen nights on record, **thirteen began before midnight and
one began at 00:21**. So thirteen scores sat one tile to the left of the morning they were given on and
one sat on it, and the odd tile out was simply the one nobody could see was odd. Worse, the two names
collide — a night begun at 00:21 on the 15th and the night begun that same evening are both "the 15th"
— so the morning of the 16th had nowhere to be filed at all, and the card handed back the 15th's answer
instead of asking for a new one. **Two nights can never end on the same morning**, so the collision
cannot recur, before or after midnight.

The morning offered is simply **today's**, with the day boundary at 04:00 so being awake at 01:00 still
offers the morning last woken on rather than one not yet slept into. It asks the band for nothing: the
morning after a night off the wrist is exactly the one most likely to need typing in by hand, and the
old rule, which read the key off the last recorded night, could not offer it at all.

**The ratings already on file were moved to match, driven by the band's own sessions rather than by
arithmetic.** `+1 day` is right for thirteen of those fourteen nights and wrong for the fourteenth, and
a score moved onto the wrong morning is worse than one left alone — it looks authored, it feeds the
baseline and the ≥2-of-3 count, and nothing about it ever looks wrong again. So each rating moves only
where a recorded night says where it ended. The migration **refuses and retries** rather than guessing:
no recorded nights at all (the sessions have not loaded, and migrating against an empty map would
strand everything and then mark the job done), or two scores landing on one morning. A rating whose
night is no longer among the retained sessions keeps its key and is counted in the log rather than
moved on a guess.

One score was retired by hand as part of it: a rating on 2026-08-14, filed against a date no night
started on, describing the same night as the 08-13 rating — which under morning keys moves onto
2026-08-14. Two answers, one morning, and only 白い熊 could say which was meant. ("Delete the current
14 score.")

**Today's tile now carries a yellow border.** Five weeks of squares are five weeks of squares; without
a fixed point the tile most likely to be tapped is also the hardest to find. It is drawn OUTSIDE the
tile with a gap, because the tile's own edge is already the adverse ring, and two borders on one
rectangle would be one ambiguous rectangle.

**And the wording follows the meaning.** 「体感」 becomes 「目覚め」 — how you woke. Unanswered, the card
asks 「今朝の目覚めは？」 rather than reciting a date back; answered, the date returns, because that is
the line that has to be checkable. The editor names its subject twice over — 「2026-08-16（日）の朝 ・
15→16 の夜」 — by the day 白い熊 woke and by the span they slept. The grid legend now says what a tile
is: a morning, how you woke into it after the day before — and that the bar underneath is that day's
own training, whose effect shows up in the NEXT morning's score, not that one's.

## 0.2.86+2026-08-12.15-45.ga1fe8154+013 — 2026-08-16

**A blocked 画面点灯 now says it is Shizuku that is missing.** `wake` had a pinned privileged command
and a Shizuku capability declaration, but was left out of `elevatedActionIds` — the set that exists for
exactly one purpose, explaining WHY a blocked elevated action is blocked. So the one action that fails
without Shizuku outright (`WakeAction` returns "Screen wake needs Shizuku" and stops) was the one whose
explanation fell through to the generic "Optional elevated backend is not active." `screen.off` was
omitted the same way and only escaped it by trying accessibility first.

The set now matches the pinned command allowlist, which is what the test comparing them was saying all
along — its two arguments were the wrong way round, so JUnit named the stale set as the expectation and
the pin as the error, and the failure read as though the test were at fault. Pin first now.

## 0.2.86+2026-08-12.15-45.ga1fe8154+012 — 2026-08-16

**A night the band did not record can now be rated from the card.** The 回復 card took the night to
rate from the last night *on record*, with "yesterday" used only when there was no night on record at
all. That guarded the wrong hole. The hole is not "no data ever" — that happens once, on a fresh
install; it is "no data for **last** night", which happens every time the band is off the wrist, and
that is exactly the night most likely to want an answer typed by hand, because nothing else recorded
it. So the card went on naming the night before, offering back the rating already filed against it —
and a tap would have **overwritten that rating** rather than filling in the missing one. (白い熊,
2026-08-16: band off overnight, card still asking about 2026-08-14.)

The night offered is now the later of the last recorded night and the night that ended this morning.
Later, rather than simply yesterday, is what keeps a bedtime after midnight right: a night begun at
00:30 carries today's date as its start date, so it is that night and not the one before it. The floor
is yesterday and never today, because today's key names the night about to begin — which cannot be
rated yet. The rule is a pure function beside the assembly it serves (`RecoveryBuild.ratableNight`),
keyed through the same `dateKeyOf` the register's grid uses so a tile and the card cannot come to
disagree about where a night's rating lives, and a test walks a whole five-week grid through it along
with the month, year and leap-day boundaries that make `yyyyMMdd − 1` wrong.

**And the card now says when its markers are not last night's.** It named no night anywhere, so
`4h 41m` against `usual 7h 29m–8h 29m` read as last night whether or not it was — and with the rating
row below now naming a *different* night, the card would have looked like it was contradicting itself.
When the two differ it says so in amber, both dates in one line, immediately above the row that names
the other one.

A rating filed for an unrecorded night does not move the card's own 体感 marker — that night has no
measured markers to sit beside — but it is the ordinary kind of rating everywhere else: same store,
same night-start key, feeding the baseline, the ≥2-of-3 count, the grid and the night table.

## 0.2.86+2026-08-12.15-45.ga1fe8154+011 — 2026-08-16

**The 着信 and 通知 sliders no longer wear the same bell.** `sliderIcon()` folded `ring`, `ringer`,
`notification`, `notif` and `bell` onto one icon, so 音量パネル drew an identical bell on two adjacent
bands that control different streams — the one place an icon has real work to do is telling neighbours
apart, and there it said nothing at all.

Split by sense rather than by name: `ring` / `ringer` / `ringtone` take `RingVolume`, a handset under
sound rays, which is the incoming call; `notification` / `notif` / `bell` keep the bell. The 通話 band
moves the same way, because it had the reverse problem — `call` is the in-call earpiece volume, so it
takes `PhoneInTalk` (a handset mid-conversation), and the plain receiver stays reachable under the new
`handset` / `dialer` names for scenes that mean "a phone call" generically.

No scene data changed: 音量パネル.json already named its two streams apart, so this is the app finally
drawing the distinction the scene had been making all along.

## 0.2.86+2026-08-12.15-45.ga1fe8154+010 — 2026-08-15

**Any past night can now be rated, and any rating changed.** The 回復 card asks about exactly one
night, because one night is what the card is about — so a morning spent away from the phone left a
permanent hole, and a step tapped wrong stayed wrong. Both are now fixed where every night already
lives: in 運動と回復, **every calendar tile and every line of the night table is a button**, and each
opens the same editor for that one night.

The editor names the night in full — `2026-08-12（水）の夜` — above the five steps, because a rating
filed against the wrong night is worse than no rating: it is wrong data that looks authored, and it
goes on feeding the baseline and the counting rule silently. The steps are full-width rows in the
scale's own solid colours, the one on file carries a ✓, and tapping it withdraws the rating exactly as
tapping the selected pill does on the card. That rule is now shared code rather than duplicated
(`setFeltToday` → `setFelt(dateKey, rating)`), so one gesture cannot come to mean two things depending
on which screen made it.

A night filled in three weeks late is not a lesser rating: same store, same night-start key, same
baseline, same ≥2-of-3 count, all of it recomputed on the spot.

**A rating on a day the band recorded nothing now shows on its own tile.** The grid's `felt` came from
the recorded nights alone, so such a rating was visible only in the table below — which is precisely
the day most likely to be missing one, and now precisely the tile most likely to be tapped. It falls
back to the store, so a tap fills the blank square in rather than appearing to do nothing at all. This
is the same hole the night table closed a level up (`+2026-08-11`: "where's the fourth data point?").
The two directions between a grid day and a rating key (`dateKeyOf` / `epochDayOf`) are one pair of
functions beside the grid they serve, and a test walks 41 consecutive days through both.

## 0.2.86+2026-08-12.15-45.ga1fe8154+009 — 2026-08-14

**The backup machinery the fork stopped showing is gone — 182 lines.** An earlier sync removed
upstream's backup and snapshot UI from the Setup screen and left everything behind it running.
`BackupSetupCard` and `BackupStateBanner` were defined and never called. The ViewModel kept a
`backupSetupState` flow that **no composable collected**, and refreshed it by enumerating the backup
directory, checking for a pending restore and summarising it — real filesystem I/O, dispatched at
every start, feeding a card no screen showed. `createDatabaseBackup`, `exportDatabaseBackup` and
`importDatabaseBackup` had no callers anywhere, tests included, and neither did
`DATABASE_BACKUP_MIME_TYPES` or `databaseBackupExportName()`, orphaned when the fork removed the
file-picker launchers that used them.

`ConfigurationSnapshotWorker.enqueueIfEnabled` also ran at every start, only to read a policy nothing
in this build can enable and cancel work that was never scheduled.

**Upstream's `ConfigurationSnapshot*` storage classes are deliberately kept, unreferenced.** They
merge cleanly on every sync — they did so again in `+008` — and deleting files upstream still
actively develops would convert that silent success into a modify/delete conflict to re-adjudicate
by hand every time. Unreferenced code that costs nothing beats a recurring conflict. The reasoning
sits in `PermissionOnboardingScreen` where the next sync will find it.

`DatabaseBackupManager` itself stays wired: `OpenTaskerApp_NoHilt` still calls
`applyPendingRestoreIfPresent` at startup, so a staged restore still applies on the next launch.
Only the ViewModel's unused instance went.

**Upstream's scheduled encrypted backups are not being adopted** (白い熊, 2026-08-14). The SAF
`.otbackup` v2 archives that arrived in `+008` rest on a user-held passphrase that is required again
after a reinstall or on another device, and an archive that cannot be decrypted is worse than no
archive — it reads as protection that isn't there. This fork's backup story stays its own: the
app-state Export/Import, the sister-app backup window, and the adb workspace bridge.

## 0.2.86+2026-08-12.15-45.ga1fe8154+008 — 2026-08-14

**Upstream sync: 10 commits.** Upstream did not move its own version literals — still `0.2.86` /
code 88 — so only the pin advances: `.2026-08-11.22-10.g9b9d18dd` → `.2026-08-12.15-45.ga1fe8154`.
The build counter therefore keeps running rather than resetting, which is the whole point of the
rule: `versionCode` is `appVersionCode * 10000 + N`, and resetting `N` here would have offered
880002 against 880007 installed.

**Inherited, and worth having: `screen.off` is idempotent.** It sent the power *toggle*, so firing
it at an already-dark display woke the phone up. It now sends Android's non-toggling sleep key.
Also inherited: speed contexts unwind a partially registered location listener when a later
provider rejects registration, instead of stacking a fresh GPS listener on every retry and draining
the battery continuously.

**Not inherited: the new snapshot destination, and that decision is older than this sync.** Upstream's
one real feature this round writes scheduled configuration snapshots as encrypted `.otbackup` v2
archives into a Storage Access Framework folder. An earlier sync had already stripped the entire
snapshot-schedule UI out of `PermissionOnboardingScreen` and its plumbing out of
`ActiveAutomationViewModel`, so the new `updateSnapshotDestination` and its passphrase dialog arrive
attached to code this fork does not have. Keeping our side was the resolution; re-importing a
surface we deliberately removed was not. The storage classes do merge in and
`ConfigurationSnapshotWorker.enqueueIfEnabled(…)` still runs at start, but nothing in this build can
enable the policy, so the path is dormant end to end.

**Upstream deleted the AppFunctions surface, so our note about not declaring it went with it.** The
manifest carried a comment explaining why this fork withholds upstream's API-36 AppFunctions
service. Upstream has now removed that service, its metadata and the prototype outright — the
feature had no user approval path and could never run, while still exposing a platform-bound
exported component. The comment described a file absent from both trees and pointed at a symbol that
no longer exists, so it is gone. The reasoning it guarded is untouched and still holds in the code:
`AutomationTargetReceiver` mints the execution id itself and returns it, rather than adopting one a
caller chose, so no caller can pick its own key in the shared external-execution ledger.

Upstream also removed an unreachable resilience shim and pointed its release coverage gate at the
production `VariableExpander` path, and added a packaging check that fails when an APK references an
`Lcom/opentasker/` type it does not define.

## 0.2.86+2026-08-11.22-10.g9b9d18dd+007 — 2026-08-14

**Every argument the action runtime reads now has a field in its editor form.**

The previous release closed the Show Scene gap; this one closes the rest, found by auditing the
runtime rather than the workspace — every action class sliced by brace depth, every `args["…"]` it
reads, checked against what its form declares. Auditing the workspace only finds the arguments that
happen to be in use, which is why it reported four gaps where there were eight.

**`volume.set` and `volume.get` gain `percent`** — read or write the level as 0–100 of that stream's
maximum, so one value fits streams whose maxima differ. **`progress.row` gains `note`**, the fold-out
line deliberately kept off the row itself so the list stays readable. **`intent.send` gains a type
selector for all six extra slots**, not only the first one this workspace uses: a form where slot 1
can send an int and slots 2–6 cannot is a worse trap than no typing at all. (Typed extras exist
because some app APIs read `getIntExtra` and ignore a String outright — Poweramp's `rating` is the
case that forced it.) **`app.pickmulti` and `tasks.launchers` gain the `timeout`** their shared
dialog helper has always read, so those two dialogs can stop waiting forever; `dialog.input` and
`dialog.list` have had the field all along.

**`volume.set`'s Level stops being a numeric field.** The numeric input strips every character that
is not a digit, so the field could not hold the `mute` / `unmute` its own hint documented, nor a
`%variable` — the same defect the placement knobs had. Both Stream dropdowns now list their values in
the picker instead of only in prose.

The audit is pinned as a test rather than left as a one-off script, so the forms cannot drift from
the runtime again. What remains unclaimed is only the legacy aliases each action resolves internally
(`ocr.recognize` `result`→`var`, `ocr.article` `image`→`images` and `prefix`→`var`), which prefer the
current key and are therefore safe under the argument-preservation rule shipped in +006.

## 0.2.86+2026-08-11.22-10.g9b9d18dd+006 — 2026-08-14

**Show Scene's placement knobs are in the editor at last — and declaring them closed a silent
data-loss path that had been open the whole time.**

Nine arguments `ShowSceneAction` has always read had no field in the form, so the only way to set
them was to hand-write the JSON of a bundle and import it: `inset`, `vAlign`, `heightFraction`,
`widthFraction`, `hAlign`, `fullWidth`, `fullscreen`, `edgeCenter`, `showWhenLocked`. They are not
exotic — the 音楽 良/削 buttons, the side and bottom edge strips, the battery line, the clock strip
and the wakedance are all steered by them. `inset` and the two fractions are **text** fields rather
than numeric ones on purpose: the numeric input filters out every character that is not a digit,
which would have eaten the `%variable` that drives them on the first edit. `position` gained its
picker and lost a hint that advertised top / center / bottom while `left` and `right` are what the
edge HUDs actually use, and **Hide Scene** finally shows its one and only argument.

**Any argument the form does not declare now survives a save.** The editor rebuilt an action's
`args` from its visible fields alone, so opening an action and pressing Save dropped everything else
— across the workspace, 145 arguments in 17 shapes. The worst of them was the scene name on all 45
`scene.hide` actions, which had no field at all: an empty `scene` means *dismiss every scene*, so
editing one of them would have taken down the clock strip and the battery line along with the
intended panel. `task.return`'s `ret:<name>` payloads were in the same boat. The rescue deliberately
does not cover the three kinds of key the form legitimately owns — a field the user just cleared, the
legacy spelling a field read its value through (keeping it would shadow the edit), and Run Task's
`param:` arguments, whose own editor may have just deleted one.

**Versions now pin the upstream base to the minute.** The version name groups the pin with a `+` and
carries the time — `0.2.86+2026-08-11.22-10.g9b9d18dd+006` — because two syncs on one day used to
leave the random sha as the deciding sort field, landing the newer APK anywhere in a file listing.

## 0.2.86.2026-08-11.g9b9d18dd+003 — 2026-08-12

**A lighter 4, and the Health Index bars now mean something.**

The 4 is `#F4511E`, an orange-red with black ink, up from the pure red it shipped as this morning.
It puts ΔE 21.3 between 4 and 5 where there were 14.5. The constraint on a lighter 4 turned out to be
the emerald at 2 rather than the dark red at 5 — a light red and a light green are the same colour to
a red-green reader, `#FF8080` measuring 1.5 against the 2 — and an orange-red survives being light
precisely because it carries yellow, the axis colour deficiency leaves alone. It also only became
available once the dark red moved to 5: against a pure red at 5 every orange in this range measured
under 3.

**The index's component bars are banded instead of tinted.** They were one blue running light at 0 to
dark at 100, so the shade said the same thing as the bar's length and the number at the end of the
row, a third time, in the one form that cannot be named — 白い熊 asked why one bar was darker and one
bluer, and there was no answer worth giving. Each bar now takes its colour from the index's OWN cut
points (85 / 70 / 55 / 40), the ones the headline has always printed "Good" from, and prints that
band word beside itself in the same colour. Reading down the card now says which component is holding
the index down — on the morning it was built, four bands were fine and Steps alone was Low.

Applying a total's bands to one component is an extension rather than a published rule; both are
0–100 on the same construction, which is what makes it defensible, and it is why the word carries the
claim and the colour only agrees with it. The headline word and the bands are one function now, so
they cannot drift apart.

## 0.2.86.2026-08-11.g9b9d18dd+002 — 2026-08-12

**The 1–5 scale runs best-first, and is a new set of colours.** 1 is now the best night and 5 the
worst, throughout: 白い熊's own 体感 rating, the published 実睡眠 and 夜間心拍 bands, and the
within-person step every other graded value uses. The cut points did not move — 7 h is still 7 h,
50 bpm still 50 bpm — only the numbers printed on them. **The ratings already on file are re-numbered
once** by `6 − n`, behind a run-once flag: the store holds bare integers with no scale marker in
them, so a rating written before the flip would otherwise have gone on meaning its own opposite, and
feeding the baseline and the adverse count that way.

The colours were settled over five rounds of rendered strips, with 白い熊 choosing the anchors and
every candidate measured before it was drawn: **yellow `#FFFF00`, emerald `#00D084`, blue `#1E5AFF`,
red `#FF0000`, dark red `#A00000`**. What the measurements ruled out is worth recording — pure green
`#00FF00` cannot sit beside pure yellow (ΔE 3.5 under deuteranopia), the whole middle of the orange
family is indistinguishable from a pure red, and violet cannot sit beside blue. 4 and 5 are
deliberately one family getting worse rather than two hues, so the bad end is read by lightness,
which no colour deficiency touches. Fills are solid with a paired ink instead of a 30 %-alpha wash
inside a ring, and nothing on the row is outlined any more.

**The scale legend is the same pill the table draws**, five of them stretched with the ⓘ to fill the
line, weighted by what each has to hold rather than into equal fifths.

**The reference-band panel is structured instead of prose.** Each rung of 実睡眠 and 夜間心拍 is now
its own coloured box, the exact cut points that land a night on it, and why that cut point is where
it is — inside a rounded yellow frame, at the info typography the rest of 「健康」 uses. 皮膚温 and
体感 keep their explanations of why they have no reference band at all.

## 0.2.86.2026-08-11.g9b9d18dd+001 — 2026-08-12

**Rebased onto upstream 0.2.86**, an audit-driven release: a deep multi-pass audit filed sixty
findings and upstream shipped all of them, plus one critical defect the audit itself missed. That
defect never reached this fork — upstream's `TaskRunner` compiled its array-reference regex with bare
closing braces, which desktop `java.util.regex` accepts and Android's ICU engine rejects, and because
it sits in a companion initializer the result was an `ExceptionInInitializerError` that stopped
*every* task from running on a real device. This fork keeps that helper at file level and had already
escaped the braces, so builds from 2026-08-10 on ran tasks normally throughout.

**Automations no longer fire on unrelated events.** A pulse advanced whenever any event reached an
EVENT context, whether or not that context was watching for it. Every EVENT context is subscribed to
every bridge, so a profile whose expression was already true for another reason activated on
unrelated traffic — `EVENT(nfc) OR STATE(wifi=Home)` ran on every notification while on that network
— and two OR'd EVENT leaves turned one physical event into two runs. Only an event a context
actually matches advances its sequence now. The per-invocation event snapshot the fork threads
through `ContextMatchUpdate.vars` is unchanged.

**A cooldown survives disabling its profile.** The persisted deadline was pruned against the
*enabled* profiles, so switching a profile off mid-cooldown deleted it while the in-memory
reservation stood; whether the cooldown still applied then depended on whether the engine happened
to restart before the profile came back on. Pruning is against the profiles that still exist.

**Widgets.** A widget or shortcut run is admitted by the engine's live admission controller instead
of a private in-memory one, so it respects the saturated-profile and circuit-breaker limits the
in-app Run button already documents as mandatory; a second tap while the same task is still running
is refused rather than starting a concurrent run with real side effects; and renaming or deleting a
task now asks the widgets to re-read it, instead of leaving a stale label and a tap that can only
answer "Task not found".

Upstream also finishes `TaskRunActivity` before the run so a long widget task cannot leave the
launcher under an invisible, touch-consuming window. **That one is deliberately not taken here.**
This fork passes `visibleActivity = true` precisely because the tap opened a real window, and that
is what lets a widget task play audio, dispatch a media key or change the volume on Android 17+,
which restrict those to a visible app. 話す時計 and the volume tasks depend on it; finishing first
would make the claim false. The reasoning is recorded at the call site.

**Smaller fixes taken:** `ping` resolves its target before demanding local-network access, so
pinging a public host no longer fails closed on Android 17 for a permission it never needed;
Wake-on-LAN now enforces the private-address premise its permanent capability gate rests on;
`sound.play` accepts only file and content URIs, so a remote sound can no longer bypass the
private-network policy the HTTP action enforces; the Tasker XML importer accepts `<v>` as well as
`val`/`value`, so a file this app exported and re-imported no longer drops every variable; the
foreground-service notification uses the app's own monochrome mark and sage accent rather than a
platform holo drawable; the action and context editors ignore a stray tap on the scrim, which had no
undo because nothing was saved yet; and the engine scope carries an exception handler, so a database
that misses its readiness deadline on a cold boot fails that launch instead of killing the process
into a watchdog crash loop. The fork's `SupervisorJob` and `Dispatchers.Main` are unchanged — the
engine drives scene overlays and the edge bar through `WindowManager`.

**Not applicable to this fork**, and recorded here so the gap is not mistaken for an oversight:
upstream's project-delete secret re-encryption (this fork never moves variables between projects),
its variable-mutation-lock/transaction ordering fix and the `LockedMutations` refactor around it
(the fork owns a different storage layer with a different DAO), the run-log SQL paging and
failed-load state, the resource-backed `UiMessage` architecture, and the JSON-paste import dialog.
The files upstream added for those — `UiMessages.kt`, `InlineNotice.kt`, `UiErrorMessageTest.kt` —
are removed; the fork defines its own `InlineNotice`.

`CHANGELOG.md`'s embedded copy of upstream's changelog is refreshed to upstream's current file. It
had gone stale at 0.2.82, which is why this file conflicted at all: the anchor the arrangement above
depends on no longer matched.

## 0.2.85.2026-08-11.g6c6f1aab+003 — 2026-08-11

**A volume key pressed while the phone is ringing now reaches the phone.** The grabber consumed a
single tap whenever the screen was on and re-injected it only when the screen was off — and a
ringing call lights the screen, so the one moment the key most needs to reach the system was exactly
the moment it was swallowed. Neither the framework nor the dialer ever learned it had been pressed,
and the volume panel opened over the call screen instead. A ringing flag now sits beside the
screen-state flag in the grabber, pushed over the same privileged path, and a short tap is
re-injected whenever either says so. The panel is suppressed for that same press at the source, so
`物理鍵 音量下単` never matches and nothing opens over the call. Long, double and triple presses are
untouched and stay ours.

The ringing state is read from the phone-state broadcast, seeded whenever the grabber binds so a
rebind mid-call cannot miss it, and falls back to the audio mode where the Phone permission is not
granted. One cost is unchanged: the re-injected press is synthesised through `input keyevent`, which
is asynchronous, so it lands a beat later than a real press.

**Rebased onto upstream 0.2.85**, whose own release fixed the build broken by its staged module
split, added a true-black AMOLED theme and an opt-in Material You, bounded the exported broadcast
target's database work, and put profile execution slots under one lock for every automation mode.
Four of its additions are deliberately not taken here — the API-36 AppFunctions prototype, the
release-update check, the automation-invariant screen, and the module split itself — each because it
contradicts a bridge, a version scheme or a build arrangement this fork already owns. The reasons are
recorded in the commits and in `settings.gradle.kts`.

## 0.2.84.2026-08-11.g9b75aac5+018 — 2026-08-11

**Only an Activity may now claim to have come to the front.** `TYPE_WINDOW_STATE_CHANGED` is fired by
anything that adds or replaces a window inside somebody else's screen — an app widget on the
launcher's desktop, a popup, a toast, and this app's own scene and bubble overlays — and every one of
them carries **its own** package, not the package of whatever is actually on screen. The
accessibility service took that at face value, so on a widget-dense desktop `%APP_PACKAGE` flipped to
a random widget's package within seconds of arriving at the home screen. Sampled every five seconds
against a launcher that held the only application window on the display, it read a calculator, then
the launcher, then this app itself, then the system settings.

**Everything keyed on the foreground app was therefore reading the wrong app, intermittently.** The
kanji clock's blacklist — the list of apps it must stay off — compared the launcher's entry against
whichever widget had spoken last, missed, and drew the clock strip across the one desktop it was
configured to avoid. It looked like a blacklist being ignored; it was a blacklist being asked the
wrong question, which is why it held for other apps and failed only where the widgets live. 回転's
per-app rotation modes and 通知明滅's foreground kill read the same signal and were wrong in the same
moments.

**The test is the event's class, not its package.** A real switch names an Activity that the package
itself declares; a widget or an overlay names a plain View class, which no manifest declares as an
activity. That answer is a manifest fact for as long as the app is installed, so it is cached per
class, and a rejection is logged once per class — the desktop's widgets would otherwise flood the log
with the same line every minute.

Measured on the device rather than argued: four minutes on the launcher with `%APP_PACKAGE` steady,
where it had previously flipped inside five seconds, and eight of eight samples agreeing with the
system's own resumed activity across a file manager, a notepad, a dictionary, the settings app and
home.

## 0.2.84.2026-08-11.g9b75aac5+017 — 2026-08-11

**The app can now find a band whose address it does not already know.** A sync is addressed by MAC
and needs no scan, so there was no way to *discover* a band at all: `健康の設定 -- [727][01]` simply
held the address, typed in once. That is fine until the band is replaced or factory-reset — the
address changes, every sync afterwards fails silently, and nothing on the phone can say what the new
one is. The new `band.scan` action listens for eight seconds with **no scan filter**, because
filtering on the band's own `fff0` service is the obvious shortcut and a trap: a band that keeps its
service UUID out of the advertisement would look exactly like an empty room. It then connects to the
strongest candidates and checks for `fff0`/`fff6`/`fff7` — the same gate `BandGattClient.open`
already puts a sync through, reused rather than re-implemented, and the only conclusive test there
is. It stops at the first device that answers.

**The verdict is never presented as more than it is.** `confirmed` means something answered on the
band's own characteristics. `likely` means it advertises `fff0`, or this model's name. `possible`
means the name merely looked plausible — and hands back no address at all. Every line of evidence is
printed beside the verdict, because that address is about to be typed into a setting every later sync
trusts. The scan writes no setting itself: the address comes back in a variable and 白い熊 decides
whether it goes into `01`.

**The band's advertised name was unknown to this repo until it was measured.** Nothing in `core/band`
ever needed it, since a sync connects by MAC. It is `Hume Band V2 A13A`, and those last four
characters are the last two octets of `D5:A7:06:DC:A1:3A` — so the prefix is stable across units and
the suffix identifies the unit. A replacement band can therefore be recognised by name before
anything connects to it, which is exactly the case the feature exists for.

**One window does the searching and the reporting.** It began as the batch progress panel handing
over to a summary dialog, which was wrong three ways at once: the panel blacked out the whole screen,
it never listed the devices it had already heard, and the dialog replaced the list at the moment it
became worth reading. The window is now a scene — mid-screen over a scrim, 560×640, filling up device
by device as they are heard and re-ranked on every tick, because a device's evidence changes as more
of its packets arrive (the name usually turns up in the scan *response*, a packet after the one that
first announced it). When the scan ends, that same window becomes the report in place. **中止** stops
the radio without closing the window; **閉じる** does both, so dismissing it can never leave the radio
listening behind it.

**The progress panel's running row turns.** A static `▶` beside a step that takes twenty seconds is
indistinguishable from a wedged one. The spinner runs on its own clock rather than on panel updates,
because the case that needs it is a task blocked inside a single long action — where by definition
nothing is arriving to redraw the row. Every long task that raises the panel gets it, 保存復元's
backup runs included.

**A build-time guard for a failure that only ever appeared on the phone.** Registering an action in
`ActionCatalog` is not enough to make it usable: it also has to be classified in
`AutomationSensitivityRegistry`, or every bundle containing it is refused at import as an "unknown
unclassified action", and it needs a capability entry or it is refused as "unsupported". `band.scan`
shipped, installed, ran, and passed the whole JVM suite before the transfer bridge rejected the first
bundle that used it. Three assertions now fail the build instead.

## 0.2.84.2026-08-11.g9b75aac5+013 — 2026-08-11

**Upstream sync: 2 commits, 18 files. Upstream did not move its own version literals**, so the pin
alone advances: `.g5c01f064` → `.g9b75aac5`, same base date. The build counter therefore keeps
running — `+012` → `+013`, `versionCode 860013` — because `versionCode` is the only thing an installer
compares.

**What landed from upstream.** The Home Assistant webhook action takes the Companion apps'
`message`/`data` notification envelope directly instead of only a hand-written JSON payload: fill the
two new fields and the action assembles `{"message": …, "data": {…}}` itself, refusing the pair if a
raw payload is also set. A `message` beginning `command_` is checked against the ~35 documented
Companion commands (`command_broadcast_intent`, `command_flashlight`, `command_dnd`, the `kiosk_*`
family, …), so a typo fails at parse time rather than posting a webhook that quietly does nothing.
`AutomationTargetContract` gained Home Assistant's field names (`message`, `data`,
`intent_package_name`, `intent_action`, `intent_extras`) as aliases beside the namespaced extras, so
an HA `command_broadcast_intent` can reach the automation receiver in HA's own vocabulary.

**The push bridge now speaks ntfy natively.** `PushContextEvents` accepts ntfy's unprefixed extra
names (`topic`, `id`, `title`, `message`, `message_bytes`) alongside the `com.opentasker.extra.*`
ones and listens on `io.heckel.ntfy.USER_ACTION` and `…MESSAGE_RECEIVED`, so an ntfy notification's
own `broadcast` action can drive an `event=push` context with no relay app in between. The
per-install token stays mandatory, the unauthenticated ntfy action is deliberately not a manifest
entry point, and the forwarded `base_url` / `time` / `tags` / `priority` / `attachment_*` metadata is
sanitized and length-capped before it reaches the event's variables.

**Upstream's new webhook fields arrived as resource ids the fork does not have.** Both new
`ActionField`s were declared with `R.string.catalog_action_home_assistant_webhook_field_*`; the fork
keeps action labels and hints as inline strings, so the metadata block conflicted. The fields are
re-added in the fork's own style with upstream's wording rather than dropped — `HomeAssistantWebhookAction`
merged cleanly on its own, so taking the conflict as a deletion would have left the parser able to
read `message`/`data` and the editor unable to offer them: a feature present in the engine and
unreachable from the UI.

**Release-truth provenance, adopted as schema only.** Upstream's gate now requires an annotated tag
per changelog release from v0.2.58 onward, matching `releaseTagCommit` and an ancestor of HEAD.
`tools/release-truth.json` takes the two new keys so the manifest matches the schema, but keeps the
fork's capability counts (172 actions, bundle schema 5, Room 27); the gate itself hangs only off
`verifyFdroidMetadata` and `localQualityGate`, neither of which `buildFork` runs, and the fork ships
no F-Droid metadata to verify. The upstream test asserting those keys stays retired here.

## 0.2.84.2026-08-11.g5c01f064+012 — 2026-08-11

**Upstream sync: 11 commits, 71 files. Upstream did not move its own version literals**, so the pin
alone advances: `.2026-08-11.g08847560` → `.2026-08-11.g5c01f064`. The build counter therefore keeps
running — `+011` → `+012`, `versionCode 860012` — because `versionCode` is the only thing an installer
compares, and resetting `N` while `appVersionCode` stands still would make the sync a downgrade.

**What landed from upstream.** Elevated actions now run through a versioned Shizuku AIDL user service
that rechecks exact argv inside the privileged process and unbinds on teardown; the fork takes the
service and its `reboot` path, which previously just refused. UnifiedPush registration became a real
distributor-neutral connector — discovery, SDK-versioned identity registration, RFC 8291 decryption,
endpoint persistence and delivery acknowledgement — with ntfy's standard JSON reaching `event=push`
and the legacy token broadcast still accepted. Scene-canvas elements announce their type, label,
position, size and selection state with custom select/nudge/resize actions, user-facing enum and error
copy moved behind resources, and the locale gate now rejects an empty locale directory by name instead
of skipping it.

**The action and context pickers gained search — on the fork's own labels.** Upstream's search filters
a localized triple it builds by resolving three `@StringRes` ids per item. The fork keeps names,
descriptions and categories as inline strings on `ActionMetadata` itself — some of them Japanese, and
far more actions than upstream ships — so the filter runs straight over the metadata instead, matching
display name, description or stable id (`file.read` finds the action as readily as "Read file" does).
Both catalogues are built once inside `remember` rather than rebuilt on every keystroke.

**Upstream deleted two sealed members the fork still uses, and git applied it cleanly.** Making
action and context removal immediate-and-undoable let upstream drop `DeleteTarget.ActionTarget` and
`ContextTarget`. The fork never touched those lines, so the deletion was not a conflict — it simply
landed, in a tree whose `ActiveAutomationUi` still routes both removals through the confirmation
dialog. Both members are restored with their exhaustive `when` branches. A clean merge is not evidence
that nothing was lost.

**The fork's own privileged actions stand.** Upstream rerouted airplane mode, mobile data, screen-off,
wake and screenshot through its new user service. The fork's implementations are the tested ones and
each is deliberately different: screen-off prefers the accessibility global action so it sleeps the
screen without locking the device, the airplane toggle keeps its best-effort `AIRPLANE_MODE` broadcast
because that broadcast is system-only and its failure used to fail an action whose setting had already
applied, mobile data uses `svc data` and needs no phone-state permission to read its own state, and
the screenshot stores the path it wrote. Four upstream UX changes are **declined** for now, each
entangled with a screen the fork has rewritten: undoable deletions, the new *Settings* destination
split out of Setup, the back-to-Profiles handler, and the IO-backed setup ViewModel.

**The suite says what the fork actually is.** Upstream swapped its "genuinely unsupported" exemplar
from `reboot` to `app.kill`, its polarity being the opposite of ours — the fork drives `app.kill`
through Shizuku, and keeps `reboot` unsupported because shell access is not enough for it and it wants
device-owner privilege. Three share/bundle capability tests are reverted to `reboot` with that reason
recorded inline. `UiEnumLabels` learned the fork's `PROGRESS` and `METEOR` scene element types and
reads action names from the metadata; the picker-search test was rewritten for the fork's shape, and
the two tests covering declined features were dropped. 1391 tests pass.

## 0.2.84.2026-08-11.g08847560+011 — 2026-08-11

**The 体感 rating was a night out of step, and 運動と回復 could not show it either way.**

**Upstream sync: 2 commits, both security.** MQTT TLS built its socket without a hostname, which
silently disables certificate hostname verification — any broker with a valid chain for *any* host
was accepted, credentials and payload included. The TLS layer now keeps the hostname as the logical
peer while the TCP connection stays pinned to the SSRF-vetted address, with `HTTPS` endpoint
identification and SNI set explicitly. And the exported Locale condition receiver checked its grant
only on the variable branch, so any app could ask "is profile 17 active" and read the answer off the
ordered-broadcast result code; the grant is now keyed per binding and checked before Room is touched.
The fork's own `deleteVariable` had lost that revocation at an earlier sync — `revokeAllForVariable`
had zero callers — so a grant outlived the variable it named.

**Ratings now attach to the night they describe, and the old ones were re-keyed.** The fix of
`+029` changed what a `yyyyMMdd` key *means* — from the day the answer was typed on to the start date
of the night it describes — and moved nothing already on file, so every stored rating read a night
late. On the morning of the 11th the answer typed on the 10th appeared as last night's, with no empty
slot for the new one. The one-time shift is calendar arithmetic and injective, flag-guarded because
the store cannot tell the two schemes apart by inspection and a second run would walk the history
backwards in silence. The read-back had drifted from the write too: `?.let {} ?: rating(today)` yields
null for "no recovery" and "no rating" alike, so an unrated night fell through to a key nothing writes
any more. Both sides go through one function now, and the row names the night instead of claiming
"Today" — which was wrong every single morning.

**運動と回復 shows what is stored.** It showed nothing: every banded value was reachable only through
the per-session cards, which render one per *marked* session, so with none marked the page was an
empty note, a bar grid and three anonymous dots — and a dot triple says the same thing for a night
rated 3 and a night never rated. The table is now driven by the union of the band's nights and the
stored ratings, because a rating whose date has no sleep session was counted in the baseline and
displayed nowhere at all.

**Heart rate and sleep are graded against published ranges, not 白い熊's own median.** A within-person
scale cannot call a six-hour habit short — six hours *is* that person's usual. Sleep uses the NSF
consensus with the AASM line breaking the tie inside "may be appropriate", so short and long are
deliberately asymmetric; heart rate uses Jensen's resting decades, with the caveat printed on screen
that those are daytime rates and a sleeping heart rate runs below them. Skin temperature gets no
absolute band and will not: the wrist sensor tracks the room at r = 0.961, so a threshold would be
grading the bedroom.

**One 1–5 colour vocabulary**, chosen by search against `PaletteCheck` rather than by eye — worst
adjacent pair ΔE 9.9 for a red-green reader against a target of 8, 16.3 in full colour against a floor
of 15. The band roles are not reused: `BAND_WARN` sits within a few ΔE of this theme's yellow ink,
which is why an amber value beside a yellow one read as one state twice. Step 1 is dark blood with a
pale ring rather than more red, because red and orange separate only by hue at chip size.

Column headings appear once instead of four labels a night, dates carry the year and weekday, week
rules run at Sun/Mon and Fri/Sat, and the way in from the 回復 card is a full-width pill with its own
counts — as a caption it was the smallest thing on a long card, and the whole record sat behind it.

**Tests: 1383**, 26 new — the migration's calendar arithmetic across month, year and leap boundaries;
every published band boundary; the deliberate short-versus-long asymmetry; monotonicity across the
heart-rate range; the palette clearing every hard gate; and a rating with no night still reaching the
table, which is the hole the whole session started in.

## 0.2.82.2026-08-10.ga481b77a+035 — 2026-08-10

**Recovery tasks and held-run replay — the last two things the 0.2.82 sync left stored but inert.**

**A failed task can now hand off to a recovery task.** The missing link started further back than
expected: the fork's `TaskRunner` produced no structured error at all, so there was nothing to hand
anyone. It now records the *first* unhandled failure — task, action id, index, type, message —
because a later failure from a `continueOnError` action further down would misname the cause.

On a failed run carrying such an error, the engine tries the profile's own recovery task, then the
global one. It runs **once**, cannot trigger its own recovery, and never falls back to the task that
just failed — that would re-run the failure with its own error as input. The failure arrives as
ordinary task-local variables, so the recovery task can branch on what broke instead of parsing a log
line. The admission lease is released first: a profile capped at one active run would otherwise
refuse the very task meant to diagnose it. What the recovery did is folded into the failed run's own
log entry. The profile editor gains a **Recovery task** picker now that it is enforced.

**A refused run is now a held run you can replay.** Under `overflowPolicy = LOG`, an admission
refusal writes a HELD row carrying a redacted, size-capped snapshot of what would have run, and the
Run Log offers **Replay** beside it. Replaying consumes the row first, and only a consume that
actually changed a row proceeds — the update is `WHERE id = :id AND held = 1`, so two taps cannot
both win and run the work twice. A row whose payload failed to encode is never marked held: a Replay
button that cannot work is worse than none.

**Tests: 1332.** The fallback selection order is extracted into a pure `fallbackCandidateIds` so the
decision is testable without a database — profile beats global, the same id is not tried twice under
two names, a task is never its own recovery. Three more pin the structured error itself: an unhandled
failure names the action that ended the run and the action after it does not execute; a failure
caught by `flow.catch` leaves nothing to recover from; a succeeding run carries no error.

Nothing here activates until a recovery task or a concurrency cap is set — with neither, the fallback
branch is skipped and no row is ever marked held.

## 0.2.82.2026-08-10.ga481b77a+034 — 2026-08-10

**Profile arbitration is enforced, and settable.** The 0.2.82 sync brought upstream's profile policy
into the database and left the engine ignoring it. This wires it in — and adds the editor it turned
out to be missing entirely.

**The editor first, because there wasn't one.** The fork had no profile-policy UI at all: the
`priority` field in the profile dialog is the *task* priority, a different, older thing. So none of
these values could be set, which would have made enforcing them dead code. The profile dialog now
carries an **Arbitration** section — priority, grace period, lifetime (Always / Until a date / Once,
with a date field), optional max-concurrent and burst caps, and whether a refused run is logged or
dropped quietly — each validated against the same bounds the engine normalises to.

**The engine.** `AutomationService` keeps the matched set and arbitrates on it. While a profile
matches it suppresses any matching profile of *strictly* lower priority — their runs are skipped and
logged naming the suppressor — and when it stops matching, exactly those profiles that nothing else
still outranks are released and activated. One-shot profiles are consumed inside a transaction, so
two contexts matching in the same instant cannot both win the single run; an expired profile is
disabled rather than re-evaluated for ever. A profile's own `maxActiveExecutions` and `burstLimit`
now reach the admission controller — they were being dropped, so only the global limits ever
applied — and `overflowPolicy` decides whether a refused run leaves a Run Log entry.

Grace periods and lifetime suppression needed no work here: they were already live in
`ProfileMatcherImpl`, which merged cleanly during the sync.

**The exit task is owed on admission, not on dispatch.** The first cut of this gated the exit task on
whether the enter side actually dispatched — which silently breaks a profile carrying *only* an exit
task, an ordinary way to write one. (Upstream gates it that way too.) The rule is now: a profile that
passed the lifetime and priority checks owes its exit task whether or not it had an enter task to
run, while one that was outranked never acted and has nothing to undo.

The release decision moved into `ProfileLifecyclePolicy.released(before, remaining)` so it can be
tested at all — the engine calling it is an Android Service. Four tests cover the release chain
(High → Middle → Low frees them one at a time, not all at once), that equal priorities never suppress
each other, that a profile which merely stopped matching is not "released", and that a disabled
profile outranks nothing.

**Nothing changes until a priority is set.** Every existing profile sits at 0, equal priorities never
suppress, and the caps are blank. Arbitrating equal priorities by database id would make every
profile mutually exclusive with every other one by default, which is why it does not.

**Still not wired:** `fallbackTaskId` remains stored and unenforced, and is deliberately absent from
the editor rather than offered as a control that does nothing. It and held-run replay both need
upstream's reworked execution helper (structured errors, ledger states, the journal), which is its
own job.

## 0.2.82.2026-08-10.ga481b77a+033 — 2026-08-10

**Upstream sync: 50 commits, 247 files.** The largest batch this fork has taken. Upstream did not
move its own version literals, so the pin alone advances: `.2026-08-08.gbd01eebb` →
`.2026-08-10.ga481b77a`. The build counter keeps running — see below.

**What landed from upstream.** Profiles gain priority, activation/deactivation grace periods, and
never/date/once lifetimes, plus per-profile admission limits and a fallback task — all stored, all
editable. Run logs gain the held/replay columns and an execution journal that survives process
death. `flow.try` now classifies every action for retry safety and requires the whole try body to
be safe before it retries, so a body of send-message-then-fetch-URL no longer re-sends the message.
`%FLOW_ERROR_CAUGHT` is finally `true` inside a `flow.catch`. `%count-1` expands `%count` again
instead of collapsing the whole token to empty. Cleartext MQTT must resolve every address to a
private one and connects to the address it vetted; jsoup moves to 1.23.1 for GHSA-pmhh-3w7g-xqp8.
Toolchain: Gradle 9.6.1, AGP 9.3.1, Kotlin 2.4.10.

**Fixed: the app died before its first frame on a regex desktop Java accepts and Android does not.**
The array-reference pattern ported for the `foreach` fix ended in a bare `}}`. Android's regex engine
is ICU, which reads `{` and `}` as interval-quantifier syntax and rejects a stray brace —
`Pattern.compile` threw at class-init and took the process down with *"Syntax error in regexp pattern
near index 42"*. Desktop Java is lenient and compiles the same pattern without complaint, which is
why it passed every test here and failed on every launch there. Upstream's own copy of the literal
leaves the braces bare too.

`RegexIcuCompatibilityTest` now reads every `Regex("…")` literal in the main sources, strips escaped
braces and legitimate `{m,n}` quantifiers, and fails on whatever brace survives. It reads the source
rather than executing it, because the JVM these tests run on is the very engine that cannot see the
problem. Verified against the real defect: restoring the bare `}}` turns the suite red.

**Fixed: the first build of this sync crashed on start for anyone who already had the app.** Three
of the migrated profile columns — `maxActiveExecutions`, `burstLimit`, `fallbackTaskId` — were added
by `ALTER TABLE` without a `DEFAULT NULL`, while their entities declare
`@ColumnInfo(defaultValue = "NULL")`. Room compares the two when it OPENS an existing database and
refuses the whole upgrade over the difference, so the app died before its first frame. Upstream never
meets this because it declares those additions as generated `AutoMigration`s, which emit the defaults
for it; the fork registers every migration by hand and has to write them out.

Nothing catches this on a clean machine: a fresh install creates schema 27 outright and never runs a
migration, so the build, the install and all 1319 tests passed. `scripts/check-room-migration.py` now
builds the previous schema in SQLite, applies our migrations, and diffs the result against what Room
expects — the same comparison Room makes at open time, without needing a device. It reports this exact
fault when the `DEFAULT NULL` is removed again.

**The build counter no longer resets on a sync, and the build refuses to regress.** The tail was
being reset to 1 on every sync, including one where upstream never moved its own `appVersionCode` —
which is the normal case for a fork that rebases onto every upstream commit. An installer compares
`versionCode` and nothing else, and `versionCode = appVersionCode * 10000 + N`, so the reset sent it
*backwards*: 840030 installed, 840002 offered, refused as a downgrade. The fresh date and sha in the
version name are cosmetic; nothing compares them. `BUILD_NUMBER` now runs monotonically and resets
only when `appVersionCode` itself moves, and `buildFork` records `LAST_BUILT_VERSION_CODE` and fails
rather than produce a code at or below it — so the next time this is got wrong it surfaces at build
time instead of on the phone. (白い熊, 2026-08-10.)

**A `foreach` over an array reference works again.** The editor writes an array slot as
`{{ array.xs }}`, and the fork's runner was reading that text as if it were the array's name — so
the loop found nothing and ran zero times. It resolves the reference to the name now, as
`text.join` does.

**Every fork action is now a declared action.** Upstream replaced its hand-maintained registration
list with one catalogue that owns each action's identity, category, retry contract and factory, and
rejects any action that has no declaration. All 96 of the fork's own actions are declared there —
so 「文字認識」, the band, the scenes, the share relays and the rest are first-class rather than
tolerated, and the release action count (172) is derived from the catalogue instead of asserted.

**The database chain absorbs upstream's five new versions at its own end.** Upstream's v11–v15 mean
entirely different things from the fork's, so they are renumbered 23–27 rather than merged by
number, exactly as its v6–v10 were before them. Schema 27 on this build; a 22 upgrades in place.

**What this build deliberately does not take.** Upstream's profile priority/lifetime/admission
policy is stored and editable but **not yet enforced by the engine** — the fork's `AutomationService`
is its own (wakelock, alarm-resurrect, per-invocation event variables, context-source gating), and
wiring upstream's arbitration into it is a separate job rather than a merge. Direct Boot ships
without its setup toggle, so it stays off. The action editor keeps the fork's inline labels rather
than upstream's string resources, so typed output chips are absent. Bundle export still writes
argument values verbatim — the workspace mirror has to round-trip exactly, and upstream's new
redaction would replace them with `REDACTED`.

## 0.2.82.2026-08-08.gbd01eebb+030 — 2026-08-10

**Two inks, and the split carries meaning.** The secondary text was grey, which read as *disabled*
rather than as *secondary*, and left headings distinguished from prose by weight alone (白い熊).

So: **yellow is the data** — headings, labels, values, anything the band measured. **Light blue is the
explanation** — the usual ranges, the provenance, the caveats, the arithmetic behind a number. A
glance now sorts the screen into what the band said and what we are saying about it, which is the
distinction this whole window is built around.

Blue against yellow is also the one pair that survives every common colour-vision deficiency, so the
split stays legible to anyone. And headings keep two further cues besides colour: they are larger and
bolder, and sub-headings now carry a leading bar — so the hierarchy still reads in greyscale. Colour
reinforces the structure here; it never carries it alone.

## 0.2.82.2026-08-08.gbd01eebb+029 — 2026-08-10

**Four reported faults, and a visual pass over the whole 「健康」 page.**

**The morning rating attached to the wrong night.** 白い熊 rated 2 on the 10th and the card kept
showing Normal. The rating was filed under the calendar day it was typed on, while the marker looks a
night's rating up by the night's own START date — and a night begun at 23:xx on the 9th is never the
10th. So every morning's answer was filed against a night that had not happened yet and the card
showed the previous day's for ever. Ratings now attach to the night they describe, and are read back
by the same key.

**Peak 30-minute cadence read 8 steps/min at 07:57.** True of the four minutes on record and absurd
as a statement about anybody. It is a daily figure and it is meaningless before the day has happened,
so it now uses the most recent day carrying at least 30 minutes of walking, and prints which day that
is. 白い熊's now reads 133 against a population norm of 71.

**7h 40m against 8h 07m was not stale data.** Both are last night: 135 + 254 + 71 deep/light/REM is
7h 40m asleep, plus 27 minutes awake makes the 8h 07m session the 睡眠 card headlines. The 回復 marker
is now labelled **Time asleep** and says the difference out loud, rather than leaving the reader to
subtract two numbers on different cards. Nocturnal heart rate was never stale — it comes from the
same night.

**The health index wrapped at 100.** The score column was a 28 dp guess and three digits did not fit;
it now measures itself, like the label column beside it.

**The look.** Every section is a bordered group with a big, bold, underlined header and an accent dot;
body text is larger and yellow; sub-headings are visibly heavier than prose; value pills are outlined
rather than flat. The sleep stages become a proper table — stage, minutes right-aligned, share, and a
total rule under it. It all lives in one file, `SectionChrome.kt`, because the failure mode of "make
it nicer" is eight cards that are each nice and collectively inconsistent.

## 0.2.82.2026-08-08.gbd01eebb+027 — 2026-08-09

**`運動と回復` — the session register: a five-week grid and a paired list.** Reached from
`See every session ▸` under the load block.

The **grid** is five weeks ending today, Monday first. Each day carries a bar whose height is that
day's session load and a row of three dots showing how many markers were outside your usual range on
the night that *started* that day. Reading down a column answers the question the 回復 card cannot:
whether the bad nights follow the training.

The **list** pairs every marked session with the night after it — duration, MET-minutes, peak heart
rate inside the window, then that night's nocturnal heart rate with its delta, sleep, and how you
felt. The pairing runs **forward** because that is the direction the measured effect runs: training
raises the *following* night's heart rate, by up to 15 % when it ends near bedtime and by nothing once
four hours separate them.

Each night is banded against **only the nights before it**, never a baseline that contains it or the
months that came after — so the register shows what a night looked like at the time rather than
against today's numbers.

**One aggregate, and no more.** Median nocturnal heart rate on nights after a session against nights
after none, with both sample sizes printed, and it stays hidden until there are four of each. No
correlation coefficient, no trend line, no verdict about whether the training is working: with a
handful of sessions those are noise wearing the clothes of insight, and that is the failure mode of
every training app there is.

It will look almost empty for a fortnight. That is the honest state of a register with one session in
it.

## 0.2.82.2026-08-08.gbd01eebb+026 — 2026-08-09

**`運動記録（後から） -- [727]` — mark a session you forgot to bookend, by drawing it on the chart.**

A new screen reached by `band.session mode=pick`: the heart-rate chart, a long-press-and-drag to mark
when you trained, ±5-minute arrows on each end, and a **Record session** button. **Nothing reaches the
store until that button is pressed** (白い熊's instruction) — the drag proposes and the arrows correct.
A finger on a six-hour chart resolves to about a minute per pixel at best, and a workout's edges are
exactly where that matters: the score is `(METs − 1) × minutes`, so ten minutes of slop is a fifth of
a fifty-minute session.

The chart is the same one the detail screen draws — the curve over the SpO₂-coincident spot readings,
the periodic series as hollow dots — which is deliberate here: a lift shows in the curve and is absent
from the dots, so the shape you are hunting for is the gap between them. On 2026-08-09 that gap sits
at 16:10.

The 5-to-240-minute rule is enforced twice: the button is disabled outside it, and the model refuses
it anyway, because the store is the thing that must never take a one-minute "workout".

`SpanSelectionState` gains `set(start, end)` for the arrows, and `DetailHeader`/`SpanChips` stop being
file-private now that two screens share them.

## 0.2.82.2026-08-08.gbd01eebb+025 — 2026-08-09

**A sleep score with published weights, peak cadence, regime detection, and a self-rating you can
withdraw.**

**Sleep score on Apple's 50/30/20.** Duration 50 points, bedtime consistency over the last 13 nights
30, interruptions 20 — the only sleep-score composition any manufacturer actually publishes. Stages
are excluded, which is Apple's own choice despite having the best-validated staging in the
independent literature (κ 0.68 against 0.20–0.53 for everyone else). What Apple does *not* publish is
the curve inside each term; ours are stated on the card rather than hidden. 白い熊's first reading is
**71 · OK — duration 50/50, consistency 7/30, interruptions 14/20, 140 min from the usual bedtime**,
which corroborates the regularity index of 57 exactly: the same finding at a different time scale.

The clock is treated as **circular**, so 23:50 and 00:10 are twenty minutes apart rather than
twenty-three hours and forty. On a linear clock every night that straddles midnight would have scored
zero for consistency.

**Peak 30-minute cadence.** The mean of the day's thirty highest step-count minutes — not the best
consecutive half hour, which is a different and unvalidated quantity. It is one of very few intensity
measures that survived adjustment for total volume (mortality HR 0.67, 0.56–0.83 in 47 471 adults),
where "minutes above 100 steps/min" did not (HR 0.86, ns). 白い熊 reads **113 against a population
norm of 71**.

**Travel and altitude are detected and said out loud, never silently corrected.** A rolling baseline
has one characteristic way of lying: it absorbs a step change and then reports the return to normal as
the anomaly. After long-haul travel, sleep duration re-converges in about two days while timing has
not returned within fifteen (1.5 M nights, 64 847 trips) — so the algorithm declares recovery while
the person is still displaced. At altitude, resting heart rate rises and oxygen falls, which reads as
overtraining indefinitely although it is adaptation. Both now produce an amber note qualifying the
card. Freezing or re-basing the baseline would be inventing an adjustment nobody has published.

**The self-rating can now be withdrawn.** Tapping the value already selected removes it. Previously a
stray tap became permanent data 白い熊 had not authored — found exactly that way, by a stray tap
during testing.

## 0.2.82.2026-08-08.gbd01eebb+024 — 2026-08-09

**Sleep regularity, and a way to record training the band cannot see.**

**回復 gains the Sleep Regularity Index.** In 60 977 UK Biobank participants, sleep regularity
predicted mortality *more strongly than sleep duration did* — 20–48 % lower all-cause risk across the
four more regular quintiles, surviving adjustment for duration. It is computed the published way
(compare every minute's sleep/wake state with the same minute 24 h later; `SRI = 200 × agreement −
100`), not by the cheaper bedtime-variance approximation most apps use, and it needs nothing but the
sleep/wake distinction — which consumer wearables get right at 91–96 % sensitivity, unlike the stage
labels. 白い熊's first reading is **57, irregular**: onsets ranging 20:51 to 23:42 across the recorded
nights. It sits beside the markers rather than in the counting rule, because it is a property of the
fortnight, not of last night.

**New `Mark Training Session` action, and a `運動記録 -- [727]` task to run it.** Strength work is
close to invisible to this hardware, and the evidence is 白い熊's own 20-minute lifting session on
2026-08-09: spot heart rate read **82, 93, 90 bpm** — the 71st, 95th and 91st percentile of an
ordinary waking day — while the periodic series read **62 and 70**, at or below resting. Steps ran
17–36/min, so "no steps" is the wrong test, and skin temperature did not move at all (36.0 °C either
side). Automatic detection was attempted and abandoned: a threshold tight enough to exclude ordinary
life catches one of those three readings, and a loose one found **76 "sessions" in ten days**, one of
them three hours long. Three samples is not enough information.

So the window is marked by hand — one tap to start, one to end, toggling — and inside it the
heart-rate channel becomes legitimate. The over-crediting that disqualified it as an all-day metric
was purely an artefact of integrating across 144 buckets of ordinary life; across a bounded workout
there are no transients to mistake. Marked-session load is reported separately from the walking
figure so the part that needed a tap is visible, and the card now states that marked strength work
still reads about **18 % low**, because heart rate falls between sets and the ten-minute grid samples
that trough as often as the effort.

A session under 5 minutes or over 4 hours is discarded rather than recorded — the first found the
honest way, by a test double-tap logging a one-second "workout".

## 0.2.82.2026-08-08.gbd01eebb+022 — 2026-08-09

**New 回復 section, second on the dashboard, under 健康指数.** Four literature-research agents were
dispatched at 白い熊's instruction and came back converging hard, including on things that cut against
the feature as first framed. What shipped is what the evidence supports, with 白い熊 choosing the
framing knowing what it cost.

**Three markers, counted — not scored.** Nocturnal heart rate over the Sleep4h window, time asleep,
and a one-tap daily self-rating; the headline says how many are outside your usual range and names
them. That shape is deliberate: **no commercial readiness score has ever been validated against an
outcome** — not Garmin Body Battery, not Polar Nightly Recharge, not Fitbit Daily Readiness, and the
one positive study of WHOOP Recovery was written by six WHOOP employees. The only composite shape
with published support is a **count** (≥2 of 3 elevated → 92 % PPV for overreaching, against ≥85 %
for each criterion alone). A weighted score would need coefficients no study has produced and would
hide which marker fired.

**Every threshold is a conjunction**: a marker fires only when the change is both unusual for you
(beyond 1.5 robust SD of your last 28 nights) *and* large enough that the literature calls it
meaningful — 5 bpm, 30 minutes, one step of five. Either test alone misbehaves, and 白い熊's own
nights prove it: eight nights at a 3.4 % coefficient of variation, which is the published
same-condition *noise floor*, so a z-score alone would fire on the sensor.

**The self-rating is in because it beats the sensors.** Across 56 studies subjective measures tracked
training load with "superior sensitivity and consistency" to objective ones; in a 3-arm RCT a daily
questionnaire beat HRV-guided training on both outcomes; through a two-week overload block perceived
strain rose sharply while every nightly sensor metric stayed flat. One tap, and it is the third leg
of the published counting rule.

**Deliberately excluded, each on its own evidence:** deep/REM percentages (consumer staging agrees
with sleep labs at κ 0.20–0.53, and no study links stage proportions to next-day readiness — Apple,
with the best staging in the field, excludes stages from its own sleep score); SpO₂ (measurement
error about twice the whole day–night swing); nadir timing; ACWR (its own field has called for its
dismissal, and for a recreational wearer it is a flat line at 0.99). Skin temperature is shown but
never counted, only ever upward, and only when sustained two nights — a wrist sensor at night
correlates with the bedroom at r = 0.961.

**Load is measured from walking cadence, not heart rate.** The recommended metric made a heart-rate
channel primary; run against 白い熊's ten days it produced 13 240 MET-min/week against a 500–1 000
public-health band, because holding one 10-minute spot reading across the bucket turns every
transient into ten minutes of exercise, 144 times a day. The cadence channel lands at 567 with no
tuning. The card states the cost on screen: cycling, carrying and strength work leave no step
signature, so the figure is a floor, not a total.

**And it says what it cannot see**, on the detail screen: no HRV, no way to tell alcohol from a hard
late session from illness (all three raise nocturnal heart rate by the same 3–9 bpm), and a
short-history ladder that shows absolute differences until 14 nights rather than pretending to a
dispersion estimate it does not have.

## 0.2.82.2026-08-08.gbd01eebb+021 — 2026-08-09

**The heart-rate curve swaps to the spot readings.** `+019`/`+020` gave the bold curve to the
periodic series and the hollow dots to the ten-minute readings taken with blood oxygen. That was the
wrong way round: the curve should carry the series that can be believed, and during any activity
that is the spot reading. Now the **spot readings carry the curve** and the periodic series is drawn
as hollow dots around and under it. At rest the dots sit on the line, because there both are right;
when they fall away below it, that is the periodic series losing the pulse to wrist motion.

The cost is a sparser curve — six samples an hour rather than twenty-four, breaking wherever the spot
series pauses for more than half an hour. The threshold needs no new constant: it is already the
larger of the nominal cadence and the observed median, so a ten-minutely series gets a ten-minutely
threshold on its own. Every reading is still drawn; the info sheet, the caveat and the legend swap
with it.

**The health-index labels stop wrapping.** The label column was a per-language constant — 116 dp for
English — and two of the five labels did not fit, so "Resting heart rate" and "Heart-rate stability"
broke to two lines, those rows stood taller than the other three, and the bars were unevenly spaced
down the card. The column now measures the actual labels at the actual type style and takes the
widest, so it is exactly wide enough in any language at any font scale, and the rows refuse to wrap
at all.

## 0.2.82.2026-08-08.gbd01eebb+020 — 2026-08-09

**Corrects what the `i` sheet says about the two heart-rate series.** `+019` described the periodic
series as "a slow baseline", which was still the wrong picture. Measured against each reading's own
quiet baseline — the median of the still periodic readings in the previous half hour — for readings
taken with 60 or more steps in the surrounding minute:

| | n | median | vs own quiet baseline |
| --- | --- | --- | --- |
| periodic, walking | 41 | 64 bpm | **−4.0 bpm, 59 % below resting** |
| spot, walking | 29 | 86 bpm | **+18.0 bpm, 97 % above** |

It does not hold a baseline while you walk — it drifts slightly *down*, and a heart rate cannot fall
during brisk walking. Nor is it frozen or derived: consecutive periodic samples repeat exactly only
6 % of the time while walking (13 % at rest), so it is live and varying. It is a genuine low-power
measurement that loses the pulse under wrist motion, and its failure mode is to read a little low
rather than to report nothing.

Both series are real measurements, and at rest they agree to 1 bpm — so the line is your heart rate
while you are still, and under-reads once you move. The info sheet and the caveat now say exactly
that, in both languages: **at rest, believe the line; once moving, believe the dots.** No behaviour
change.

## 0.2.82.2026-08-08.gbd01eebb+019 — 2026-08-09

**The two heart-rate populations are not one measurement with an offset.** They were written up as
the same thing read with a "+7.46 bpm bias". Comparing each SpO₂-coincident reading against the
periodic readings either side of it, across ten days, says otherwise:

| when | median gap | over +15 bpm |
| --- | --- | --- |
| asleep and still | **+1.0 bpm** | **0 %** |
| awake, not moving | +3.5 bpm | 7.8 % |
| 21–100 steps nearby | +10.5 bpm | 27.5 % |
| over 100 steps nearby | **+22.0 bpm** | 72.5 % |

A calibration offset would survive sleep; this one vanishes. What is left is exertion — and the
periodic series is the one that fails to show it. Walking at 130 steps/min it reads a median of
**58 bpm**, below its own resting median of 66, while the spot reading reads 89 (and is not a
cadence-lock artefact: it sits 42 bpm *below* the step rate, where an artefact locks on to it). The
spot readings own the day's maximum on 9 days in 10.

**So heart rate is now a curve over the periodic series with the spot readings hollow on top.** The
line is drawn exactly as body temperature is — PCHIP with a gradient fill, in the heart-rate blue —
and every spot reading sits on it as a hollow dot at the value and moment it was taken. Both marks on
the dashboard card and the full-screen detail; nothing aggregated, averaged or decimated. **The peaks
are on the dots, not on the line**, and the `i` sheet and the legend now say so.

Two chunks behind it, because a tint and a break mean different things: the pooled series still owns
the footer counts, the rejections and the gap shading — a shaded stretch means the band recorded
*nothing* — while the curve gets its own series, built from the pooled chunk's retained points and
re-segmented at the periodic cadence. So the line breaks where the periodic series really stops, a
stretch carrying only spot readings gets a break and no shading, and a rejected reading can return as
neither a dot nor a knot in the curve.

This replaces the scatter shipped in `+018` earlier the same day, which replaced the hourly capsule:
an hour of heart rate is 12 to 30 readings, and a capsule showed two of them and hid the rest, so the
chart read as though the band measures once an hour. The `53–105 bpm` headline, the slew gate, the ✕
marks, the footer counts and the day table are unchanged throughout.

## 0.2.82.2026-08-08.gbd01eebb+018 — 2026-08-09

**The band archive was silently losing rows; now it cannot.** Rows are committed to the database as
each stream lands, but the JSONL flush sat on the success path alone — so a sync that landed rows and
then threw took its lines with it, and the banked lines were dropped and leaked. On 白い熊's archive,
syncs 28 and 41 were missing entirely, taking **27 heart-rate rows** of 2026-08-08: the day table read
452 where the file held 425, with no warning anywhere.

Two fixes. The flush is now **unconditional** — success, timeout, exception, failed connect — with a
`finally` that clears the bank, and a failed sync writes a census with `ok:false` instead of leaving
nothing but a hole in the id sequence. And every sync now runs `BandArchiveRepair`: any sync id in the
database with no census line in the monthly files gets its rows re-emitted, closed by a `repair`
marker written last. It is bounded by the oldest archive file present, costs a `startsWith` scan, and
finds nothing to do in the normal case.

## 0.2.82.2026-08-08.gbd01eebb+001 — 2026-08-09

**Rebased onto upstream `bd01eebb`.** Upstream did not bump its own version — still 0.2.82 — so this
sync moves the base pin and nothing else. Two upstream commits, neither of which changes what the app
does here.

Upstream gave the Tasker XML importer the instrumentation coverage it never had: six tests running the
real importer on Android's own parser. The point is sharper than the count. The JVM suite could not
observe the doctype defect at all — desktop Xerces accepts the Apache secure-parsing feature URI that
Android's Expat-backed factories throw for — so the fix in 0.2.82 shipped with every unit test green
and every on-device import still broken. Reverting the fix fails four of the six, including the plain
export carrying no doctype at all.

Upstream also moved release signing off the machine-global `~/.android/debug.keystore`, which the SDK
regenerated on 2026-08-01 and destroyed the key that signed v0.2.79 in the process. A repo-owned
`app/dev_keystore.jks` takes over, reached through a new `selfhost` signing config, and upstream's
users have to uninstall once. **This fork is unaffected.** Our releases are signed from the gitignored
`keystore.properties`, so the `release` config still wins and `selfhost` is dead code in our tree — no
signature break, no uninstall, a normal in-place update.

## 0.2.82.2026-08-07.g37770efc+008 — 2026-08-08

**Rebased onto upstream 0.2.82.** Two upstream fixes, both for things that could never have worked:
`ACCESS_NOTIFICATION_POLICY` was never declared, so the app never appeared on the Do Not Disturb access
page and `dnd.set` / `zen.rule.set` / `zen.rule.clear` were dead on every device; and Tasker XML import
failed on-device for everyone, because Android's Expat parser rejects the Apache secure-parsing feature
URI the importer treated as mandatory. Doctypes carrying entities or external DTD references are still
refused, so the XXE protection survives.

**「文字認識」 no longer ships its models, and no longer needs setting up.**

The ~100 MB of ONNX weights left the APK, taking it from 129.3 MB to 13.8 MB — they never change, and no
build is ever deleted from the phone, so twenty builds was 2.5 GB of identical weights. The floor now is
ONNX Runtime's own native library, not the models. The character dictionaries still ship, all 93 KB:
each has to match its model exactly, so bundling them removes a whole class of mismatch.

That left a setup step, and the first attempt at it failed in the most ordinary way — the window opened,
recognised nothing, and explained itself in a status line under an empty box, which reads as "nothing
was found" rather than "you have something to do". So: the weights are now **discovered**, by expected
filename under the conventional folder and then /sdcard/tmp, with a hand-picked path always winning; and
a missing model gets a panel that names the file, the folder and a button to the settings. A picked
document is normally read in place rather than copied, since the app can resolve the URI back to a real
path.

The window gains 画像を選ぶ and can open with no image at all, which is what lets a task put 文字認識 on
a launcher shortcut — new project **文字認識 [362]**, with `文字認識 -- [362]` to open it and
`文字認識の設定 -- [362][01]` declaring where the weights live, so that decision rides the workspace
export and survives a re-flash while the value still lands app-side for the native loader.

**Per-line confidence, measured rather than assumed.** The recognition graphs already end in a softmax
and the decoder was applying a second one, pinning every confidence at about 1/18385 — invisible in the
text, because argmax survives any monotonic transform, and only exposed once the number was displayed.
With that fixed, the honest finding is that a line's MEAN confidence barely discriminates (worst correct
0.918 against worst wrong 0.932); the marker reads the least sure single character instead, one band, at
a threshold picked for recall.

**Detection knobs** — long side, binarisation, box score, unclip — are settings now, each with a note
saying which way it goes wrong, reachable from the review window: 検出設定 lands on those rows, Back
returns to the screenshot, 再認識 re-detects.

**Two wallpaper actions**, ported from Tasker. `wallpaper.set` gains `where` (the lock screen is
unreachable otherwise — `setBitmap` with no flags touches only the home screen) and `shared`.
`wallpaper.live` is new and turns 26 AutoInput actions into one: shell holds SET_WALLPAPER_COMPONENT, so
a Shizuku UserService sets the live wallpaper outright in under half a second, with the system preview
as the fallback when Shizuku is absent.

**Fixes.** A pass-through overlay no longer swallows every tap — since Android 12 an untrusted overlay
above 0.8 opacity blocks touches to the app underneath regardless of FLAG_NOT_TOUCHABLE, which killed
every tap on screen while 通知明滅 was lit. CJK section headings no longer clip to a single glyph
(`IntrinsicSize.Min` treats every CJK character as a break point). The 「健康」 day tables are legible,
and a chart span can be long-pressed and totalled. The release-truth gates were unsatisfiable — two of
them demanded contradictory README text — and now pass.

## 0.2.81.2026-08-02.g97059d7b+039 — 2026-08-08

**「文字認識」 — share a screenshot, get its text back, entirely on the device.**

PP-OCRv5 detection and recognition on ONNX Runtime, no network at any point. Japanese and English
come from one model, so the everyday case never picks a language; German, Czech and Polish ride a
Latin recogniser and Russian an East Slavic one, each a chip that re-reads the cached crops without
re-detecting. The review window pairs the screenshot — every detected line boxed — with a three-line
text field and one button that copies and closes; tapping a box on the image moves the caret to that
line. Vertical Japanese is handled as vertical: tall crops are rotated upright and columns emitted
right-to-left. Both recognition tiers ship, the accurate 81 MB model by default and a ~2.5× faster
16 MB one behind a switch in the appearance settings, with a per-action `model` override. Tasks reach
the same engine through the new `ocr.recognize` action.

Measured on a corpus with hand-written ground truth: 0.00 % character error on Japanese, English,
German and Russian, 5.6 % Czech, 6.9 % Polish. Detection runs at a 1600 px long side rather than
PP-OCR's 960 default, which halves the error on a full-width phone screenshot; the errors that
disappear are exactly the small text. On the Mate XT a small cut-out takes ~2 s and a full-width
screenshot ~5 s on the accurate model.

Three things had to be got right and were wrong first, each of which fails silently rather than
loudly. Box dilation must expand along the box's own axes — a text line is extremely elongated, so
pushing corners out from the centre barely raises the height and crops the line to its x-height band,
which decapitates every ascender and diacritic ('ä' reads as 'a', thin Latin lines as nothing at
all). Recognition must not cap crop width at the 320 px in the training-time shape, which compresses
a full-width line four- to six-fold; CJK survives that and Latin and Cyrillic do not. And vertical
columns read right-to-left — the vertical sample recognised perfectly and still scored 67 % error on
order alone. Together those took the corpus from 32.11 % to 1.32 %.

The ~100 MB of ONNX weights are not in git: a Gradle task fetches them once per machine, pinned to
immutable revisions and verified by SHA-256, into a gitignored assets directory. ONNX Runtime needs
R8 keep rules — its native layer resolves Java classes by name, so minification does not fail at
build or link time, it aborts the process on the first inference.

**A pass-through overlay no longer swallows every tap.**

`FLAG_NOT_TOUCHABLE` stops a window receiving touches and says nothing about it obscuring them. Since
Android 12 the system drops a touch to the app underneath when an untrusted overlay covers it above
`maximum_obscuring_opacity_for_touch` — 0.8 by default. The 通知明滅 frame is fullscreen at window
alpha 1.0, so while any notification was lit, every tap anywhere on the screen was discarded before
it reached the app. Pass-through overlays now borrow the accessibility service's trusted overlay type,
which is exempt, so they keep full opacity and still let taps through; without the service they fall
back to sitting exactly at the opacity limit. This also fixes the 音楽 fullscreen edge-light, and the
kanji clock strip and 電池線, which silently killed taps within their own band across the top.

**Mark a stretch of a 健康 chart and total it.**

Long-press and drag on a full-screen chart shades a span and reports it underneath. Steps are summed;
every other metric reports mean and range, since summing a heart rate is not a quantity. Totals come
from the samples, never the drawn curve — the curve is an interpolation and summing it would invent
steps nobody took — and a span that catches nothing says so rather than showing a confident zero. The
span persists after the finger lifts so it survives a pinch and a pan; a long-press that never moves
clears it.

**The 健康 day tables are legible.**

Both day-by-day tables were sized as if space were scarce, on a screen where they occupy about a
third of the width. The per-metric table broke `2026-08-08` across two lines at a 104 dp date column;
the dashboard table was set in the smallest type on the page and its 52 dp column rendered `Rest HR`
and `Sleep` as `Rest HRSleep`. Columns are now wide enough for their own headings, dashboard rows are
19 sp, and every cell is a single line by construction.

Also: the release-truth contract records the capability counts it actually checks (it claimed 74
registered actions against an actual 168, and bundle schema 2 against 5).

## 0.2.81.2026-08-02.g97059d7b+024 — 2026-08-08

**The band's own charge, at the top of 「健康」.**

It was already being read — `readBattery` fires on every sync and `stampDevice` writes it to the
`band_syncs` row — and then nothing ever showed it. It now sits beside the 同期 button: the
percentage, a short bar coloured by the reserved status roles (good / warning / critical), and the
figure always beside the colour so the state never rests on hue alone.

**The age is printed with it, and that is the point.** The band only answers a battery query while a
sync is connected, so this is a snapshot and never a live reading. "76 %" with no timestamp would let
a figure from yesterday read as current, which is worse than showing nothing — so it says
`just now` / `3 h ago` / `2 d ago` underneath. Before the first sync it says the charge is unknown
rather than rendering an absent value as 0 %.

`BandStatus.batteryPct` takes the freshest reading from **any** recent attempt, successful or not:
the band is asked immediately after connecting, so a sync that later failed part-way through still
read a perfectly good level, and discarding it would age the number for nothing.

Verified against the on-device archive — the last five syncs recorded 52, 52, 51, 50, 50 %.

## 0.2.81.2026-08-02.g97059d7b+023 — 2026-08-08

**The permission block told the truth about the wrong thing.**

白い熊 kept being prompted that tasks need Accessibility while Accessibility was plainly enabled.
Both halves were true. `dumpsys accessibility` on the Mate XT:

```
Bound services:   {Service[label=白い熊 考直, …]}
Enabled services: {…kojiki…, shiroikuma.jiyusagyoban/…ShiroiKumaAccessibilityService}
Crashed services: {shiroikuma.jiyusagyoban/…ShiroiKumaAccessibilityService}
```

Enabled, crashed, not bound. The toggle is the user's wish; the binding is whether Android is
actually running it — and once a service lands in `Crashed services` the framework never re-binds it,
so the toggle sits there reading "on" over a dead service. The app was right to block. Three things
around that were wrong, and all three are fixed.

### It said "enable it in System Settings" to somebody who already had

`CapabilityState.blockedDetail` now recognises enabled-but-not-running and says what is actually
happening, with what to do: turn it off and on again. The app already knew how to tell the two apart
(`isEnabledInSettings` vs the live binding); the dialog simply never asked.

### Tapping OK did not stop it coming back

The quiet window only started if the user tapped "Open … settings". Now **showing** the dialog quiets
its requirements, and going to settings *shortens* that window rather than lengthening it — somebody
actively fixing a permission deserves an honest answer when they come back, somebody who tapped OK
does not want to hear about it again for ten minutes. The direction is counter-intuitive enough to be
worth a test.

### Every blocked task hung for two minutes

The pre-flight awaited the dialog with a 120 s timeout, on a task it had *already decided could not
run*. Measured in the log: `相撲字時計⇨描画 -- [672][036][17]` failed at `120030ms` and `起床舞判定`
at `120022ms`, both entirely spent sitting in that modal. The dialog is now fire-and-forget; the task
fails immediately.

### Also: no more paying 3 s per task to wait for a rebind that is not coming

`awaitConnected` polls for the transient EMUI unbind→rebind gap, which is right — but a *crashed*
service looks identical from inside the app and never comes back, so every blocked task paid the full
timeout. It now pays that wait once and backs off for a minute; a real rebind clears the backoff
through `onServiceConnected`, so the transient case still recovers within a second.

## 0.2.81.2026-08-02.g97059d7b+022 — 2026-08-07

**Steps join 健康指数 at 20 %.** Five components now, not four.

The dose–response evidence for daily step count is among the better literatures in wearable health —
all-cause mortality falls steeply from roughly 2 500 to 7 000 steps a day and flattens after — so it
earns its place. The 20 % came out of the other four in proportion (each × 0.8), rounded to whole
percent so the printed weights sum to exactly 100 rather than 99: resting heart rate 26, stability
11, blood oxygen 17, sleep 26, steps 20.

The ramp is **3 000 steps = 0, 7 500 = 100, no bonus above** — the steps card's own band-ladder
edges, not the 2 500 / 8 000 the literature suggests in isolation. The invariant that index
breakpoints ARE card breakpoints is what stops a card reading "Standard" beside a component scoring
15, and it is worth more than 500 steps of precision.

Two things this forced, both worth stating:

- **Zero steps is a measurement.** Everywhere else in the index an absent value means the band did
  not measure and is reported missing; a day of not walking is a real and rather informative
  reading. An empty series is missing, a series of zeroes scores zero, and a test holds the two
  apart.
- **A day now needs half the index's weight before the table gives it a number.** Steps score on
  their own, so a day where the band recorded nothing but a short walk would have landed a
  renormalised 0 in a column beside days scored from all five — arithmetically correct and
  unreadable. Below the line the row shows a dash and keeps its raw figures.

Steps are also the one **behaviour** among five physiological measures, so a long walk lifts the
index while nothing in the body's own numbers has moved. That is deliberate, it is now said plainly
in the info panel, and a test asserts it so nobody later files it as a bug.

## 0.2.81.2026-08-02.g97059d7b+021 — 2026-08-07

**Four changes 白い熊 asked for after living with the charts for a day.**

### The info panels are readable now

The `i` sheets and the 健康指数 page are two screens of prose that were being drawn with the same
recessive grey 12 sp the app uses for chart captions. Body text is now 16 sp in the theme accent, set
solid — line height equal to font size — with headings at 22 sp, bold and underlined. It lives in one
place (`InfoType`), used by the index page and all eight metric sheets, because typography spread
across ten call sites reliably stops matching.

### Card order

歩数 → 睡眠 → 体温 → 心拍 → 血圧 → 血中酸素 → バンド状態指数, as one explicit list. It is not the
order of `MetricSpecs.ALL` — that is a decoding table whose order is about record layouts, and sleep
and blood pressure are not entries in it at all, so nothing else could interleave the three kinds of
card.

### One date format

`2026-08-07`, everywhere: the day table, the crosshair readout, and the time axis, which used to say
`8/7`. Three formats for one kind of thing is three chances to misread which day you are looking at,
and the year stops being optional the moment the archive crosses one. A full ISO date is wide for an
axis, so the tick ladder now offers at most five labels and the renderer still drops any that would
collide — fewer date ticks, none ambiguous.

### Day-by-day history under every chart

The sleep screen printed one undated breakdown — the most recent night — and every other metric
printed none, so "how did I sleep on Tuesday" could only be answered by zooming a hypnogram and
reading an axis. Now every full-screen chart carries a table underneath.

Sleep gets a row per night: the date, `22:41 → 08:33`, the duration, and all four stages with minutes
and percentage. **Every recorded session**, not just the latest and not just the longest of each day
— that rule belongs to the summary table, where one row shows one number; a history that hid a real
nap would be the screen pretending it did not happen.

The others get date, median, low–high, and the sample count. The count is not decoration: a median
built from four readings and one from four hundred are different claims. Blood pressure gets no table
— a dumbbell day is two series, and those numbers live inside a ±10 mmHg clamp, so tabulating them
would dress up a non-measurement.

Histories are built from the **raw** series, before the outlier filter. The table reports what the
band recorded; the chart's ✕ marks are where the two disagree.

## 0.2.81.2026-08-02.g97059d7b+020 — 2026-08-06

**The crosshair only existed on the dashboard.** 白い熊 opened 歩数 full-screen, tapped a bar, and
nothing happened — correctly, because `MetricDetailScreen` never wired it up. The full-screen views
got the pinch/pan modifier and no crosshair at all.

They have one now, and it takes the gesture the screen actually had spare: **tap to plant it, tap it
again to clear**. It stays put, so you can put it on a spike and then pinch and pan around it — which
is what that screen is for. The dashboard keeps long-press-and-drag, because a tap there already
means "open this metric".

With the line planted, the full-screen headline reads **that instant** instead of the 24-hour
summary, and a line under the plot says when — or `no reading there` when the crosshair is parked in
a stretch the band did not measure. 睡眠 reads out the stage. Before the first tap that line is the
hint that the gesture exists at all; an undiscoverable gesture is the same as no gesture, which is
exactly how this shipped.

`readoutPoints` now lives on `MetricChart`, so the preview card, the plot and the full-screen readout
cannot disagree about what the crosshair is pointing at — including for capsule and bar metrics,
which have no line to sample.

Five new instrumented tests, run on the Mate XT in the same modifier order the screen uses: a tap
plants it, a second tap in the same place clears it, a tap elsewhere moves it, and neither pan nor
pinch is lost to it. All 11 gesture tests green.

## 0.2.81.2026-08-02.g97059d7b+018 — 2026-08-06

**The last three 「健康」 backlog items, built together.**

### A crosshair through every chart at once

Long-press any plot and drag: one vertical line runs through **every** card, and each one reads out
its own value at that instant instead of its window summary. Heart rate shows the reading at 03:12,
睡眠 shows the stage you were in, 血中酸素 shows the dip — the cross-reading that was previously only
possible by opening each card separately and lining the time axes up by eye.

It is long-press rather than touch because the cards live in a scrolling list and the detail charts
already claim pinch and horizontal drag; `detectDragGesturesAfterLongPress` takes the pointer only
after the finger has been still, so a scroll flick and a pinch both still reach their usual handlers.

Two consequences worth stating. Sleep gave up its own night-spanning viewport and joined the shared
clock — cross-reading is impossible if each chart is on a different one. And the readout **refuses
across a gap**: park the line in the middle of a four-hour hole and it says nothing rather than
printing the value from either edge, which would state a reading for a time the band was not
measuring.

### A day-by-day table

Deliberately a table, not a chart. The plots answer "what happened today"; this answers "**was
Tuesday better than Monday**", and a reader comparing two days wants two numbers side by side rather
than two points to measure against an axis. Columns: 健康指数, resting heart rate, sleep with its
deep/REM split, steps, and the SpO₂ low.

A night belongs to the day it **started** — Tuesday's sleep is the night you went to bed on Tuesday
— matching the band's own noon-to-noon chunking. The longest session of a day is the one shown, so a
nap never displaces the actual night, and a day that would be all dashes gets no row at all.

### Thirty-five chart knobs, with a live preview and a colour check

Everything the charts used to hard-code is now on the UI page beside the rest of the appearance
settings: preview and full-screen heights, card spacing, axis and headline text, line width, dot
size, capsule / bar / dumbbell widths, sleep block height, corner radius, grid / fill / glow / gap
opacities, four "what gets drawn" switches, the opening time span, the line shape (smooth, straight,
or held-until-the-next-reading), and eleven series colours.

The preview runs **the app's real renderers** over made-up data, so it cannot drift from what it
claims to preview, and it works on a device that has never synced the band.

Two things came out of doing it. The mark weights are now **dp rather than raw pixels**, which fixes
a quiet density bug — the old `STROKE = 2f` was two device pixels, so on a 3× screen the line was a
third of its intended weight and got thinner the better the display. And the colour validation
that had only ever run on a laptop now **runs on the phone**: `PaletteCheck` is a faithful Kotlin
port of the data-viz validator — same OKLab conversion, same Machado–Oliveira–Fernandes CVD
transforms, same thresholds — reporting live on whatever has been picked. It is advisory, never a
block, with a one-tap restore beside it. Hume's violet REM beside a blue stage measures ΔE 1.9 under
protanopia and is now a **failing unit test** rather than a paragraph of prose.

## 0.2.81.2026-08-02.g97059d7b+017 — 2026-08-06

**Three of the band's six HRV-record fields turned out not to be measurements.**

白い熊 noticed the Health Index scoring HRV 15/100 while the HRV card beside it read "Standard", and
asked whether that was inconsistent. It was — and chasing it down, with three research agents and a
forensic pass over 2 131 records, found something larger.

### `hrv` is not HRV

It is a device state index. Two binary firmware flags — whether the band thinks you are asleep, and
whether the optical read succeeded — explain **74 % of its variance**; adding real step data adds 0.2
points. It correlates **positively** with heart rate (+0.383 pooled, +0.179 asleep) where every real
variability metric is negative. It carries **no sleep-stage information at all** (deep 21.0, light
21.0, REM 20.5). It switches at the sleep boundary within one or two records where heart rate ramps
over forty minutes. And it is near-random within a state where the same record's heart rate holds an
autocorrelation of +0.59.

It is not motion artefact either — the hypothesis both the literature and I favoured. Awake-but-
stationary (no steps for 15 minutes, median 48) looks like awake-and-moving (54), not asleep (21).

The records come in **two kinds**: 1 644 carrying a heart rate and blood pressure (values 15–94) and
487 where that whole triple failed (50–99), never partially. The apparent 15–99 range was those two
populations pooled.

So: **removed from 健康指数**, its 25 % redistributed across the four survivors, with nothing
substituted — there is no other field here that measures autonomic tone. The chart survives as
**Band State Index**, split by record type, with no band ladder and no unit.

### Blood pressure is generated inside a ±10 mmHg clamp

Across 1 644 records systolic occupies **every integer from 110 to 129 and never leaves it**;
diastolic every integer from 60 to 79. That is 120 ± 10 and 70 ± 10 — the calibration window this
class of SDK clamps to. Six days of ordinary life does not keep real systolic pressure inside a
twenty-point box. They carry no memory either: lag-1 autocorrelation −0.015 and −0.020 against 1.13
for independent draws.

Kept at 白い熊's request, chipped **"not a measurement"**, with the evidence and the FDA's September
2025 communication in its info sheet.

### "Vascular age" / "stress" is a lookup on the same byte

Reconstructed exactly: type B is `⌊hrv/2⌋` plus 20 or 45, **487 of 487**; type A is 43…47 when
`hrv ≤ 45` and 10…14 when `hrv ≥ 46`, 1 632 of 1 644. Residual entropy 1.94 bits ≈ log₂5 — the spread
is a uniform dither. Zero independent information, so the chart is gone. The decoder and archive are
untouched so the finding stays checkable.

The firmware maps *high* `hrv` → *low* stress, treating it as HRV in the conventional
"higher = more relaxed" sense — while the data show it is highest when awake and active.

### Also

The Health Index gains an `i` — "How to read it" and "What to aim for" — and a ringed accent `i` now
marks every screen that has an explanation behind it. Line-metric headlines are the 24-hour median
rather than the latest reading, and the index reads the same window on the same band ladders, with a
test asserting the two can never drift apart again.

## 0.2.81.2026-08-02.g97059d7b+009 — 2026-08-06

**「健康」 is a real dashboard now, and the scaffolding is gone.**

One page opened from `グラフ -- [727]`: the last sync time and a 同期 button with live feedback, then
eight full-width cards. Tap any card for a full-screen view that opens on the last 24 hours and
pinch-zooms and pans across the whole history. The numbers sit **above** each plot rather than beside
it, which is a third of the plot width Hume spends on two lines of text.

`MetricLineChart.kt`, `BandChartsSection.kt` and `BandScreen.kt` are deleted. The pipeline they sat on
— filters, segmentation, LTTB, PCHIP, viewport, ticks — was always the asset and is untouched.

### Four new renderers

Hourly **capsules** (heart rate, SpO₂) spanning each hour's real min–max; blood-pressure **dumbbells**
with systolic and diastolic on **one** mmHg axis; a sleep **hypnogram** stepped between the raw stage
codes with no interpolation, because there is no value between "deep" and "REM"; and step **bars**,
where a zero-height bar is a real measurement rather than a gap.

### 健康指数 — a score that can be wrong

Hume's Health Score draws on resting heart rate, HRV, heart-rate stability, SpO₂ and sleep quality —
all of which we measure — but its weights are withheld and part of it needs a Body Pod. Its
neighbours are worse: the vendor's own consumer report calls "Life Added: 1.9 days" a *model-based
estimate, not the result of a controlled clinical study*, and notes there is *no universal clinical
standard for wearable biological age estimation*. Metabolic Momentum, Capacity, Strain, Recovery and
Pace of Aging are all dropped.

In their place, ours: 0–100 from five components, every breakpoint and weight a constant in
`HealthIndex.kt` and printed in the info panel beside each component's contribution today. **It
refuses rather than guesses** — a component with no data is named as missing and the index says it is
partial, never scored as zero. That distinction is what stops a night the band did not record from
reading as a bad night.

### `vascular` and `stress` are the same byte

Found while researching stress: HRV-record offsets `[10]` and `[12]` are **identical in 2038 of 2038
samples**, and in both golden frames. One number, two names. It also does not behave like stress —
asleep it is pinned at ~45 (850 of 872 samples in 40–49) and awake it scatters 10–99, the opposite of
what a stress measure does.

So one series is drawn, called **バンド指標** rather than ストレス, and its info panel says exactly
that. Real HRV stress indices are validated science (Baevsky's Stress Index: normal 80–150, rising
1.5–2× under mild stress) but they need beat-to-beat RR intervals **this band never sends** — the
panel says that too, rather than implying our number is one of them.

### Two chart bugs the dashboard exposed

The heart-rate card first drew **52 gaps** where there are 4: the gap analysis ran on the split
periodic series while the capsules were drawn from the pooled one. And running Hampel over the pooled
series flagged **102 real readings** as outliers, because the +7.46 bpm second population looks
exactly like a sawtooth of them. Gap analysis now follows the series it is drawn over, and capsules
skip Hampel entirely — an envelope's ends are two real readings, not a curve fitted through them.

### Colour is computed, not chosen

Every palette was run through the data-viz validator against this app's own near-black surface. The
obvious hypnogram colours fail outright: **violet REM against blue light-sleep measures ΔE 1.9 under
protanopia and 9.8 with normal colour vision**. Two sleep stages nobody can tell apart is not a
stylistic quibble, so the stages use the one ordering of the documented slots that clears every gate.
Hume's rainbow ramps are not reproduced either — a rainbow has no perceptual order, so a reader cannot
tell which end means "more".

1 009 unit tests and 6 instrumented gesture tests, all green.

## 0.2.81.2026-08-02.g97059d7b+004 — 2026-08-06

**The band was quietly throwing data away, and now it cannot do so unnoticed.**

Four questions had been carried as unknown since the 「健康」 work began. All four are now settled by
measurement against a week of real data — ten syncs, 16 242 archived records, 2026-07-31 → 08-06 —
and two of the answers contradict what was written down.

### The band ignores the date you ask for

It returns its **entire ring buffer** on every stream of every sync. Sync 8 asked for records from
2026-08-05 07:41 and was handed heart rate from 2026-08-01 18:59. That makes the oldest record it
returns a direct reading of its buffer floor, free, on every sync — which is the whole detector.

Watching that floor gives three numbers per stream: **headroom** (how long a sync may be missed),
**floor advance** (the band evicted something) and **lost window** (it evicted something *we had
never read*). The last is the only honest loss figure, and it is exact —
`oldest(now) − newest(previous read)`. On the existing archive it reproduces the two real HRV holes,
13.4 h and 2.1 h, and reads zero everywhere else. Both are now assertions in `BandCensusTest`, taken
from the archive's own timestamps.

Measured capacities: heart rate **2048 records** (saturated — a power of two) ≈ 4.6 days; **HRV about
21 hours** and rolling since day one; SpO₂, temperature, steps and sleep have not overflowed once in
six days. HRV is the binding constraint, and 15.5 h of HRV, stress and blood pressure had already
been lost to it before this was understood.

### Every "lost records" number the app ever printed was fake

Loss used to be `expected − inserted`, with `expected` from a nominal cadence. Heart rate is
documented at 120 s and really runs at a 240 s median, so it ran 2× high; `detail` was listed at 60 s
when one detail record is a **ten-minute** bucket, so it ran 10× high. One sync reported "detail lost
1913" having lost precisely nothing.

Fixing the constants would not have saved it: the band skips slots constantly — the periodic
heart-rate series fills only 51–77 % of its own nominal slots overnight while demonstrably on the
wrist — so any cadence-based expectation manufactures loss out of a band that simply did not measure.
It is gone, replaced by the floor reading. Old census rows still decode; the retired fields are just
unknown keys now.

The claim that the buffer was "about three days deep" was never a measurement either. The first sync
asked for three days, because the fallback is three days, and got three days.

### 自動同期 — sync every four hours, and speak only when something is wrong

A new profile and task in 「健康」 fire at 00:00, 04:00, 08:00, 12:00, 16:00 and 20:00 — six times a
day against HRV's ~21 h, a 5.4× margin that still holds if the band quadruples its HRV rate. The cost
is a few seconds of BLE each time.

It is silent on success. It warns in exactly two cases: a sync that **could not go through** while
enough of the shallowest buffer has been consumed (threshold `Band_WarnAtPct`, default 60 %, editable
in 健康の設定), or a lost window above zero — which should never happen, and if it does means the
four-hour cadence itself is too slow. There is deliberately no routine nudge; a warning that shows
every day is not a warning.

`band.sync` now publishes `BAND_Ok`, `HeadroomHours`, `HeadroomStream`, `AgeHours`, `LastSuccess`,
`LostHours`, `LostStreams` and `PressurePct` on **every** path including failure, sourced from the
database — because the run that most needs to explain itself is the one that could not connect.

「健康」 also gains the standard 71/01/37 trio in an `起動無効` group — `健康 ⇨ 起動 -- [727][71]` loads
the settings and enables the profile, `⇨ 無効 -- [727][37]` disables it — wired into
`起動完了`'s two chains as `r7_` so it starts and stops with every other project. This matters more
than housekeeping: **a profile always imports disabled no matter what the bundle says**, so
`自動同期` was inert from import until the 71 task first ran it.

The 「健康」 window's staleness banner is fixed too. It used to warn whenever the oldest held record
was under 24 h old, which HRV satisfies permanently, so it was on every single time and therefore
said nothing.

### One notification is one frame — measured, not assumed

Records-per-notification lands exactly on `floor(244 / stride)` for four independent strides at once:
24 for heart rate and SpO₂, 22 for temperature, 16 for HRV, 9 for detail. Sleep, whose 130-byte frames
are the largest and the only ones that could plausibly fragment, came back at **exactly 255 records in
255 frames**. Every stream in all nine working syncs ended on its terminator, never on an idle
timeout, which frame-counted paging could not manage if our notification count diverged from the
band's. The census now records the longest and shortest notification per stream, so the rule stays
self-monitoring rather than merely once-checked.

### The heart-rate gaps are the band, not us

The ~47 gaps across six days were suspected of being a pipeline defect. They are not. Every one has
other sensor streams alive inside it — SpO₂ in 47 of 47, plus temperature, HRV and steps — so the band
was worn and recording and simply did not write a heart-rate sample. Hume's own hourly capsules for
2026-08-04 agree with our decode to the bpm (its headline 58–91, our pooled range 58–91) and show no
data we lack. The overnight stretch nobody had checked is checked: 51–77 % slot fill on every one of
six nights, none anomalous.

Sleep stage `4` is likewise settled: 2 970 stage-minutes over six nights, codes `{1, 2, 3, 5}` only,
zero occurrences — and Hume's own sleep screen shows exactly four stages.

## 0.2.81.2026-08-02.g97059d7b+003 — 2026-08-06

**Launching an app by intent action works again.**

Upstream 0.2.81 rebuilt `intent.launch` behind a bounded dispatch policy. Its final rule refused any
activity whose class name the task had not typed out by hand — even after the policy had already
resolved the action against the named package, confirmed the result lived in that package, and
confirmed it was exported. Naming an app and an action, which is how Android has always been asked to
take a photo, became an error: *"target component was not found or is not exported."*

That took out the 物理鍵 project's double-press camera the moment `+002` landed. `カメラ起動` asks
`com.huawei.camera` for `android.media.action.STILL_IMAGE_CAMERA`; both the screen-on camera and the
screen-off secure camera failed at the same line.

The fork drops that last hurdle and nothing else. A dispatch now fails exactly when nothing in the
named package handles the action — which is what the error message claimed all along. Everything the
rule was standing in front of still stands: the resolved component must live in the package the task
named, it must be exported, broadcasts and services still demand an explicit class, and every bound
argument upstream added — allowlisted flags, allowlisted URI schemes, no `file://`, capped extras —
is untouched.

Pinning the class in the task would have worked too, and was rejected: on this firmware
`STILL_IMAGE_CAMERA` resolves to `com.huawei.camera/.controller.VoiceAssistantActivity`, a
vendor-internal name that a firmware update can rename out from under a saved task. Resolving at
dispatch time follows the phone instead. The fork's own **Send Intent** (`intent.send`) never went
through this policy and was never affected.

## 0.2.81.2026-08-02.g97059d7b+002 — 2026-08-03

**Rebased onto upstream `97059d7b` (0.2.81)** — 62 upstream commits, the largest sync so far:
231 files, +18 455 / −1 585. What the fork took, kept, and refused:

### Taken from upstream

Eleven new actions are registered and given editor entries, ported from upstream's `@StringRes`
catalog into the fork's inline-label format: progress notifications (`notify.progress`), contact
lookup, Android 15+ Zen rules (`zen.rule.set` / `zen.rule.clear`), app archive/unarchive, shortcut
publishing, `state.temporary`, `ime.info`, a Home Assistant webhook, and `mqtt.publish`.

**Try / Catch / End Try** now appear in the editor. `TaskRunner` already implemented the frames and
the bounded exponential retry; the blocks were unreachable only because they had no metadata entry.

Upstream's **matcher pulse continuity** is adopted inside the fork's matcher: the pulse sequence now
comes from the observer, so it survives matcher rebuilds and suppresses replayed deliveries — while
the fork's per-invocation `%NOTIF_*` variable snapshot is preserved alongside it.

The **four-slot configurable Quick Settings tiles** replace the fork's single tile, with the fork's
engine-stopped gate re-applied so a stopped engine shows the tile as unavailable rather than
dispatching a run that would be dropped.

Also taken: the new triggers (SMS/MMS, Advanced Protection, Bluetooth security, screen recording,
USB, companion presence, all-Bluetooth-disconnected, received-share, UnifiedPush), wider Tasker XML
mappings, HTML/CSS-selector `data.read`, offline bundle text import, and the Kotlin 2.4.10 /
Compose BOM 2026.06 / Room 2.8 toolchain bump.

### Refused, deliberately

**SQLCipher whole-database encryption is not adopted** (白い熊, 2026-08-03). The app sandbox and
Android's file-based encryption already protect the live file; encryption would have added a native
library to an app that has none, slowed a DB-chatty engine, made backups restorable only to the
install that wrote them, and introduced a per-install Keystore key that fails closed. The read-only
opener upstream's backup review depends on survives in `DatabaseSecurity`; `DatabaseKeyStore` is gone.

Also refused: upstream's `@StringRes` action catalog (the fork's 177 entries stay inline-string),
the demand-counted calendar/sun bus (the fork's per-second tick drives the kanji clock, the 電池線
battery line, 話す時計 and the blink port), the adaptive navigation shell, and the nested ALL/ANY/NOT
context authoring UI — `Profile.contextExpression` exists so upstream's read paths compile, but it is
never set, so contexts keep combining with implicit AND exactly as before.

### Collisions resolved

`clipboard.get`, `clipboard.set` and `ime.set` exist on both sides. The fork's actions keep those ids
because saved tasks reference them; upstream's duplicates are not registered.

Projects were invented independently on both sides. The fork's model wins — the workspace mirror,
every bundle and the 71/01/37 trio convention rest on it — so upstream's 8→9 projects migration is
not replayed.

### Schema 21 → 22

`edit_history` gains `nextJson` and `isUndone` (upstream v10, renumbered onto the end of the fork
chain) for durable undo/redo. Upstream's v9 has no counterpart here: the fork had projects first.

## 0.2.79.2026-08-02.g915979d9+036 — 2026-08-03

**「健康」 — the Hume Band's history, pulled over BLE, archived, and drawn honestly.**
A new project reads the band's stored health data — heart rate, HRV, SpO₂, temperature, sleep and
steps — into the workspace, keeps an append-only archive of every record it has ever seen, measures
how much of the band's own memory it can still reach, and draws it all in its own window.

### Talking to the band

`band.sync` connects, drains every stream and disconnects; the link is never held open. The band
requires no pairing and no authentication, which is its design and not ours. Two details are the
difference between working and silently wrong: the MTU must be raised to 247, because sleep frames
are 130 bytes and the default 23-byte ATT MTU truncates them without an error, and CONTINUE paging
must carry a **zero** date rather than the original start date, which otherwise restarts the stream
forever.

The dedupe key is **the band's own wall clock**, never epoch millis. At a daylight-saving fall-back
the same wall-clock hour happens twice, and an epoch key would store that hour's records a second
time.

The firmware defines a mode that erases the band's stored history. It is not merely unused here — a
source-guard test fails the build if the opcode, the words "erase"/"factoryReset"/"clearBand", or an
`Int`-taking frame builder ever appear in the band package. There is no way to name a raw mode byte,
so the destructive command cannot be expressed.

A sync that finds nothing is a **success**, not a failure; a sync that starts while one is already
running **skips**. A stream that times out is recorded and the sync moves on, because the band's ring
buffer is the real risk and banking six streams beats abandoning the run over one.

### The census — the part that measures what cannot be looked up

The band's buffers are small and overwrite their oldest records silently, and their true depth is
documented nowhere. So it is measured: a gap that came back with no loss proves the buffer is **at
least** that deep, and a gap that did lose records proves it is **at most** that deep. The two bounds
converge from opposite sides over days of ordinary use. A stream that errored is excluded entirely —
counting it as "no loss" would inflate the lower bound with a sync that never read anything.

### The archive

Every new record is appended to a monthly JSONL file, one line each, never rewritten. The database is
what the app queries and is pruned on a schedule; the archive is the record and is not.

### 「健康」, in its own window

Not a tab. `band.charts` opens a fullscreen window, so a task — and therefore a launcher shortcut —
leads straight to the data without going through an app about automation.

The charts follow one rule, in 白い熊's words: *as close to the actual measurements as possible.*
Nothing drawn is a value that was not measured.

- **No averaging.** Decimation is Largest-Triangle-Three-Buckets, which *selects real samples* and
  preserves the visual envelope. Its buckets are anchored to absolute time, so the selection does not
  crawl while panning.
- **Filters flag; they never replace or delete.** The textbook outlier filter substitutes a window
  median, which would draw a number that never occurred. A flagged sample stays, is shown as a ✕ at
  its real value, and is counted in the footer.
- **Smoothing is monotone cubic (PCHIP)**, chosen for a guarantee rather than for looks: the minimum
  and maximum of the drawn curve equal those of the retained samples. An overshooting spline would
  draw an SpO₂ of 101 %. That guarantee is a unit test.
- **Every chart carries its own accounting** — samples, rejected, gaps, no-reading — tappable to
  reveal exactly what was dropped. That is a feature, not debug output: it is what makes filtering
  trustworthy at all.

### Two things the band does that no document mentions

The `hr` stream carries **two different measurement populations** — a periodic series and an extra
reading taken at each SpO₂ measurement, running **+7.46 bpm** higher. Merged, they make a sawtooth
that consumes the outlier filter's entire rejection budget. They are told apart by an exact timestamp
join with the SpO₂ stream; the obvious heuristic, reading the seconds field, misclassifies a quarter
of them.

And the **gap threshold is measured, not assumed.** The periodic heart-rate series is nominally
sampled every 120 seconds; it really runs at 240. Believing the nominal figure declared 231 of 848
intervals to be gaps and shredded the chart into 235 fragments.

The full protocol, every record layout, and the reason behind each filtering decision are written up
in `docs/hume-band-protocol.md`.

### Also

`band.sync` publishes live progress into variables as it runs, so a scene bound to those names
animates with no polling — and the window shows a spinner and a seconds counter from the instant the
button is pressed, because connecting takes seconds and a still progress bar is indistinguishable
from nothing happening.

## 0.2.79.2026-08-02.g915979d9+031 — 2026-08-03

**接続 keeps a history — and the engine grew four capabilities to let a workspace build one.**
Every speed run now records where it happened and what it measured; the history is browsable,
each row opens its spot on the map, and a place can be named once and read back on every run
there. None of that needed 接続-specific code in the app: what it needed was four general
primitives that any project can use.

### A position, without Play Services

`location.get` reads a fix through the framework `LocationManager`, matching the FOSS geofence
source this app already ships. It accepts a cached fix when one is fresh enough (`max_age_ms`),
because a phone that has not moved has nothing new to say and waking GPS for it costs time and
battery; otherwise it waits `timeout_ms` for an update and, failing that, **falls back to the
newest stale fix rather than failing the task**. It publishes the fix's **age** alongside it,
which matters more than it sounds: on this device, indoors, GPS does not lock and the network
provider does not answer, so the position is routinely hours old. A coordinate worth keeping is
not automatically a coordinate worth trusting, and the age is what lets the caller tell.

It carries a new **`Location` capability requirement**, so it gets the same red status pill,
Settings deep-link and pre-flight block as every other permission-bearing action.

### Scene pages can act

The `WEB` scene element renders arbitrary HTML and scrolls by touch, but it had no
`WebViewClient` — so a link could be shown and never followed. It now has a link bridge:

- `task://run?task=<name>&<var>=<value>…` sets each extra parameter as a global, then runs that
  task — the same contract a scene button has, plus arguments.
- Any other scheme (`geo:`, `tel:`, `https:`) is handed to Android as a VIEW intent.

That is what makes a **scrollable list of unknown length** possible in a scene at all: elements
are laid out at fixed coordinates, so a list has no natural home among them, but an HTML page
does — and now its rows can do something when tapped.

### Files where the user can see them

File actions resolve every path inside the app's private `user_files`, and an absolute path is
not rejected but **folded into the sandbox**, so writing to `/sdcard/…` quietly succeeded and
produced a file nothing else could reach. `shared=true` on read/write/append/mkdir resolves
against the user's own storage instead, keeping every protection the sandbox has — lexical
containment, the symlink component scan, no-follow open — and granting nothing the app did not
already hold for its backups.

Two sharp edges were filed down in passing: `/sdcard` is a symlink to `/storage/emulated/0`, so
matching only the canonical root produced a very real doubled `/sdcard/sdcard/…` tree; and
`file.read` reported a missing file with the same message as a sandbox escape, which sends you
hunting the wrong bug.

### A dialog can tell "clear this" from "never mind"

`dialog.input` stored an empty string for both a cancelled dialog and one confirmed with the
field cleared, so a task could not implement deletion: the two outcomes were indistinguishable.
It now also writes **`<store>_ok`** — true when confirmed, false when cancelled. An answer
deliberately left empty is a decision, and the engine now says so.

### 接続's history

Built entirely in the workspace on those four: each run appends one JSON object to
`接続履歴.jsonl` in 白い熊's backup tree, with its position, the reverse-geocoded place name
(OpenStreetMap Nominatim, after the run — a geocoder request during a measurement would be
measured), the fix's age, and all three legs. The list is an HTML page in a scene; a row's
coordinates open it in 白い熊 地図, and the pill beside the place name writes `接続地点名.jsonl`,
keyed by coordinates rounded to ~11 m, so naming a place names every run there — past and
future. Both files are append-only and newest-wins, so renaming costs one line and clearing the
name writes an empty value that reads back as no name.

## 0.2.79.2026-08-02.g915979d9+025 — 2026-08-02

**接続 — measuring real throughput on each SIM.** 白い熊's speed varies by location, and the phone
carries two SIMs (slot 0 T-Mobile, slot 1 O₂). This release is the engine behind a workspace project
that measures download, upload and latency per SIM and over WiFi, shows it live, and reports it. It
spans builds `+005`–`+025`; the measurement was wrong for most of them, and the corrections are the
most interesting part of the story.

### Speed testing, shaped like Ookla's

`net.speedtest` pins one transport with `ConnectivityManager.requestNetwork` and runs the transfer on
that network. Each leg is bounded by the **clock**, not by bytes: `seconds` (default 10) decides, and
`max_mb` is only a runaway guard. A byte cap that binds first ends the leg inside TCP slow-start —
a 5 MB cap finished in 0.28 s and produced a single sample. Eight parallel streams by default, because
one TCP stream is bounded by `window / RTT` and under-reports a fast link. The first `ramp_ms` (2 s) is
excluded from the headline average and kept separately in `%SPD_*Raw`.

Endpoints are discovered at run time from Ookla's server list, ordered by distance from the client IP,
so "pick a nearby server" is answered by the source of truth rather than guessed. Those servers
307-redirect `http`→`https` and `HttpURLConnection` silently refuses cross-protocol redirects, so the
download follows hops by hand and the upload pre-resolves its final URL with a zero-length probe — a
body already streaming cannot be replayed at a new location. `%SPD_*Fallback` is non-empty whenever a
figure came from a fallback endpoint and is therefore not comparable with the others; a throttled
mirror silently carried three early runs and made them look like 白い熊's link.

Cloudflare's `/__down` is deliberately absent: it answers 403 to non-browser clients. It backs their
web speed test and was never a public API, and sending browser headers to get past that would be
impersonating one against an endpoint free to start refusing again.

### Switching the data SIM without root

`sim.data.set` and `sim.list` address SIMs **by slot, never by subscription id** — this phone carries
five subIds for two physical SIMs, stale entries from earlier insertions, so a hardcoded subId breaks
on re-insertion. The switch goes through a Shizuku UserService calling `ISub.setDefaultDataSubId`;
shell holds `MODIFY_PHONE_STATE`, and Shizuku runs as shell. `cmd phone` has no data-sub subcommand,
and `settings put global multi_sim_data_call` only mirrors the choice rather than driving it.

Shizuku UserServices are instantiated **by name**, so they need R8 keep rules. Without one,
`bindUserService` returns a null binder and the only symptom is a message about the privileged
telephony bridge failing to start.

### Cancelling a run now actually stops it

The cancel button was reached through a scene tap, and it did nothing useful. Two faults, either of
which was enough on its own:

- The transfer's stream loop checks the cancel flag on every buffer — but the fallback beneath it,
  `if (!served) runStream(…)`, exists to guarantee one stream when the deadline has already passed and
  it fired on **cancel** too. All eight workers therefore opened a connection and ran a full stream
  *after* the tap. A cancel during download also rolled straight on into the upload leg's URL
  resolution and connection setup. Measured tap-to-stop fell from ~12 s to **194 ms**.
- `接続 -- 中止` restored the SIM before WiFi, unguarded. Cancelling with no run in flight handed
  `sim.data.set` an empty slot; the action failed, the task aborted on it, and the WiFi restore —
  sitting after it — never ran. The cancel button could leave the phone with WiFi off, which is the
  one state that costs a chat its route back to the device. WiFi is restored first now, and every
  step between "WiFi off" and that restore is non-fatal.

### What the upload was really measuring

白い熊 noticed uploads starting near the download's closing figure and falling away, then continuing to
fall for several seconds after the progress bar reached 100 %. That instinct was right, and it turned
out to be three separate faults:

- **The measured window ran until the workers returned.** Past the deadline an upload worker still
  flushes its socket buffer, closes the stream and waits for the server's HTTP response — seconds in
  which no bytes are counted while the clock advances. On a 10 s leg a 5 s tail understates the result
  by a third, which was the whole of the upload's long-standing gap against Ookla. The window now ends
  at the last counted byte.
- **The leg did not stop at the deadline either** — 12 s of draining after a 10 s leg, sitting at zero.
  Nothing measurable happens there, so the connection is dropped instead.
- **Bytes counted as sent when `write()` returned**, i.e. on entering the kernel's socket buffer rather
  than on reaching the wire, so whatever was still buffered counted as delivered. Throughput now comes
  from the kernel's own per-UID counters, which advance only when bytes leave the interface.

`%SPD_Cur` was also being set to the same cumulative mean as `%SPD_Avg`, so the live headline could only
ever decay — exactly the behaviour that looked like bleed from the previous leg. It is a true
instantaneous rate now.

Against a same-hour Ookla reference on T-Mobile (192 / 58.4 Mb/s) the fork reads 163.82 / 66.39: −15 %
and +14 %, in opposite directions, which is variance between two runs rather than bias. Upload had been
−64 %. Part of the residual is honest accounting — the kernel counters include TCP/IP headers, which
Ookla's payload figure does not.

### Latency is a round trip again

`%SPD_*Ms` is time-to-first-byte: DNS, TCP, TLS and the server composing a response. It read 250–320 ms
against Ookla's ~27 ms, and the two were never comparable — hence its 初byte label. `net.speedtest` now
also measures the **TCP handshake** to the server the leg is about to use, five samples, before the
transfer while the link is idle; measuring under load would report bufferbloat instead. SYN to SYN-ACK
is one round trip, which is the quantity Ookla reports. Published as `%SPD_Ping` with min, jitter and
loss beside it. Measured: Wi-Fi 5.92 ms, T-Mobile 22.72 ms, O₂ 30.89 ms — against 83 / 284 / 273 of
初byte on the same run.

It is deliberately **not** `/system/bin/ping`: a subprocess does not inherit `bindProcessToNetwork`, so
on a cellular leg it would time whatever the system default route is rather than the SIM under test.

### Scenes: shape colours, and a direction that reads at a glance

`RECTANGLE` and `OVAL` read their fill straight from the raw config map while every other element type
goes through the expander, so a colour given as a `%variable` stayed a literal string, `sceneColor()`
returned null, and the shape drew **nothing** — while a literal-coloured sibling in the same icon
rendered fine, which made it read as a layout bug. Fixed, and it repairs variable-coloured shapes
across the whole workspace, not only in 接続.

`net.speedtest` also publishes `%SPD_Arrow` — `↓` while downloading, `↑` while uploading, and empty the
moment a run ends or is cancelled, so an overlay can never show a direction with no transfer behind it.
A scene cannot branch on a variable and the phase only exists while the action runs, so this had to come
from the engine.

### Per-network binding, and why WiFi has to be switched off

`requestNetwork(TRANSPORT_CELLULAR)` succeeds on this device and a cellular network does come up while
WiFi stays connected — but using it fails with `EPERM` when binding the socket, confirmed both
per-connection and process-wide. Both code paths are kept, process-binding preferred, so this works
unchanged on a device that permits either; but on 白い熊's phone a SIM can only be measured while it is
the default route. The workspace therefore saves WiFi state, switches it off, and restores it.

## 0.2.79.2026-08-02.g915979d9+004 — 2026-08-02

**Rebased onto upstream `915979d9`** — ten upstream commits that never bumped upstream's own version,
which is exactly why the version string changed shape this release (see below).

### The version now names the upstream commit we sit on

`<upstream version>.<base commit date>.g<8-char base sha>+<NNN>`. Upstream sat on `0.2.79` for this
whole ten-commit stretch, so the bare literal said nothing about how current the fork was. The pin is
`git merge-base HEAD master` — the upstream commit our patches sit on, not our own HEAD and not
`master`'s tip — plus that commit's own committer date so builds sort chronologically. `+N` is
zero-padded to three digits in the name only; `versionCode` keeps the plain integer
(`appVersionCode * 10000 + N`) and upstream's literals are read back, never edited.

`BUILD_NUMBER` resets to `1` on **every** sync, including one where only the sha moves. When upstream
ships commits without bumping `appVersionCode` that makes the new `versionCode` lower than the
installed one, so deliveries now use `adb install -r -d`.

Implementation note: the pin is computed with `providers.exec`, not a raw `ProcessBuilder` — Gradle's
configuration cache refuses an external process started at configuration time.

### Skipped and cancelled runs are no longer reported as failures

Upstream's new admission controller applies each task's collision policy at the shared execution
boundary, so a scene slider that fires repeatedly during a drag now records genuine *Skipped* runs.
Those are stored with `success = false` — correct for the record, but three UI surfaces read that raw
flag and called them failures: the Run Log's red "Last failure" banner, the workspace card's
`recentFailure`, and the Monitor tab's per-task failure count (whose own hint reads "red = at least
one run failed"). All three now classify through `RunLogEntry.outcome()`, which already distinguished
`Failed` / `Skipped` / `Cancelled`. Skipped runs stay fully visible as their own state.

### The top bar shows the installed version

The full version string sits to the right of 白い熊 自由作業盤, bottom-aligned and at 66% of the name's
size (taken from the ambient text style, not hardcoded), so a glance says which build is running. The
name yields width first, so the version is never the part that gets ellipsized.

### Upstream designs deliberately not adopted

Four collisions, each with the corresponding upstream contract test retired and commented:

- **Bundle format** — upstream added a schema-1→2 migration and task-id remapping; the fork's format
  is id-free and name-based, so `OpenTaskerBundle.kt` stayed ours.
- **Typed action fields** — upstream reworked `ActionField` into `@StringRes` labels plus
  `FieldType.TASK/APP/FILE` with validation rules. The fork's inline-string catalog cannot be
  expressed in it; the orphaned `ActionFieldPolicy.kt` was removed.
- **The visual redesign** — upstream's sage/graphite palette against our black-and-yellow. `Theme.kt`,
  the screens and the launcher icons stayed ours. Upstream's retuned `DesignSystem` spacing and radii
  *were* taken, so the UI is slightly denser than before.
- **Run-log pagination and export UI** — needs upstream's ViewModel, which we kept fork-side.

### Worth recording: our scene gestures never used upstream's broken path

Upstream fixed scene tap/long-press bindings that built raw `RUN_TASK` intents without
`PROTOCOL_VERSION=2` and were rejected before enqueue. That fix is inert here: `scene.show` routes to
the fork's `SceneOverlayManager`, whose gesture handler calls `executeAndLogTask(…, source = "Scene")`
directly in-process — no intent, no receiver. Upstream's `SceneOverlayService.fireRunTask` is not
reached. Verified on-device: a scene button tap ran its task and logged `Source: Other: Scene`.

Also taken from upstream: the Android Keystore GCM-IV fix in the secret codec, feedback-loop risk
analysis, and a corrupt-task guard on widget/shortcut taps.

## 0.2.79+1 — 2026-07-31

**Rebased onto upstream OpenTasker 0.2.79.** The first build of the new line. Two upstream designs
collided with fork designs and the fork's were kept; everything else upstream shipped came across.

- **Setup clarity**: the checklist now separates engine baseline, enabled-automation requirements, optional integrations, and reliability guidance. Permission rows are derived from enabled profiles and reachable task actions, so an empty workspace no longer reports unrelated automation blockers.

- **Execution identity**: profile, manual, widget, shortcut, notification, Locale, Scene, and external runs now share a bounded structured envelope and idempotent command ledger. Run Log entries persist one execution ID, producer, causal parent, and redaction-safe terminal reason; active execution state and external dispatch preserve the same identity across admission, cancellation, and terminal projection.

- **Diagnostics**: engine health now aggregates timestamped Loading/Ready/Stale/Error evidence instead of treating one old observation as current. Heartbeat freshness, matcher failures, standby throttling, exact-alarm fallback, watchdog failures, scheduler constraints, advanced-protection warnings, and active/pending executions expose concrete reasons in Diagnostics and the redacted report.

- **Context observation**: calendar and sun event pulses now use one demand-counted hot bus shared by engine matchers and the visible Context Inspector. Calendar queries start only when a calendar event is requested, and the Inspector releases its collectors when it leaves the screen while showing Loading/Ready/Stale/Error observation health and age.

- **Localization coverage**: secondary navigation, workspace notices, ViewModel messages, Context Inspector, Run Log, Diagnostics, and Flow graph copy now resolve through Android resources, with source-contract tests preventing new hardcoded visible English.

- **Locale compatibility**: host component discovery and broadcast transport are injectable for a deterministic synthetic setting/condition plugin fixture. Instrumentation coverage now exercises configuration, fire/query dispatch, request-query events, result codes, and bundle-argument redaction without depending on a third-party plugin installation.

- **Home Assistant bridge**: added a bounded outbound webhook action using the existing HTTP/LAN policy. HTTPS is the default, webhook URLs and JSON payloads are redacted, payloads are capped at 16 KB, and only transient failures receive capped exponential retry.

- **MQTT bridge**: added `mqtt.publish` with an in-app MQTT 3.1.1 QoS 0/1 client, platform TLS, retained messages, bounded payloads/timeouts, optional credentials, and private-LAN gating for cleartext. No new client dependency is required for F-Droid.

- **Push trigger spike**: added an authenticated `event=push` bridge for a de-googled UnifiedPush distributor, with a per-install Setup token, bounded payloads, duplicate suppression, and redacted event metadata.

- **Tasker migration**: expanded XML import/export mappings for safe notification, variable, speech/vibration, volume/brightness/timeout, torch/media, app/URL, screenshot, and structured flow actions. Unsupported actions remain explicit, and lossy notification/volume fields are listed in the migration report.

- **Profile sharing**: added an editable local community-share preview for workspace and imported bundles. The preview accepts bounded screenshot attachments with local thumbnails, renders trust and safety findings, exposes the computed bundle import plan, and hands off to the existing variable-conflict review before any Room write.

- **Preflight runner**: added side-effect-free task/profile previews with bounded synthetic event variables, flow branch decisions, expanded arguments, setup gaps, intended effects, and explicit blockers for unsupported actions. The review surface never invokes runtime actions or persists variables.

- **Intent dispatch**: generalized `intent.launch` into bounded activity, explicit broadcast, and explicit service delivery with URI/MIME support, allowlisted flags, capped primitive extras, ordered-broadcast result capture, and exported-target checks. Unsafe URI schemes, parcelable-style extras, ambiguous or non-exported external targets, and unapproved implicit broadcast/service dispatch fail closed.

- **Local projects**: added a first-class Room-backed workspace boundary with atomic Default-project migration, project-scoped runtime variables, shared filtering across automation surfaces, project-preserving bundle import/export, cross-project reference warnings, and explicit variable-safe reassignment before deletion.

- **Structured data**: `data.read` now supports bounded HTML parsing with CSS selectors and normalized element text. The jsoup dependency is pinned, checksum-verified, MIT-licensed, and performs no network I/O in the action.

- **Received Share trigger**: OpenTasker now appears in Android's Sharesheet for bounded text, URLs, MIME-typed content, and single or multiple file/content URIs. Share filters can match MIME, text, URI, and multiplicity; sanitized `share_*` variables reach the selected task, while oversized and arbitrary Parcelable extras fail closed.

- **Nested context logic**: profiles can now persist and edit recursive ALL/ANY/NOT expressions over their existing context leaves. Legacy implicit-AND profiles remain unchanged, the Inspector explains the evaluated tree, OpenTasker bundles preserve grouping, and Tasker XML export reports its unavoidable flattening.

- **Flow validation**: added a complex graph fixture covering multiple contexts, conditional branch labels, subflow markers, missing-task repair targets, continuation semantics, and screen-reader summaries. The Flow surface keeps zoom/pan and picker-backed add commands, while direct drag/drop persistence remains deferred until those editor paths have broader UI coverage.

- **Release trust**: a generated `tools/release-truth.json` manifest now owns version/code, Android SDK, dependency, capability-count, bundle/Room schema, and immutable artifact-commit claims. The local quality gate validates the manifest against shipped source, README, and F-Droid metadata with configuration-cache-safe verification.

- **Execution authoring**: profile editing can now select or clear an exit task; task editing exposes the previously stored collision policy; action editing exposes conditions and continue-after-failure; and task cards provide accessible move-up/down controls backed by a transactional history snapshot. Task collision admission now runs at the shared execution boundary for profile, manual, nested, widget/shortcut, notification, and external requests: Abort new logs a skipped run, Abort existing cancels the active coroutine tree, Wait serializes requests, and Run both permits overlap. Profile re-trigger mode remains the earlier profile-specific decision, while the referenced task's collision policy is the global last-mile rule.
### What the fork kept
The **action catalog stays inline-string** — our 158 entries with the `COLOR`, `WIDGET_LAYOUT` and
`APP_PACKAGE` field types. Upstream converted its 69 entries to `@StringRes`; adopting that would have
meant rewriting every fork action into string resources for a translation that will never exist.

The **bundle format stays schema 5, id-free and name-based**. Upstream is still on id-bearing schema 2,
and 0.2.79 added a rewriter that remaps task-to-task ids on import — a bug name-based linking does not
have. Keeping ours also keeps `scene.show`, notification buttons and sub-task steps resolving by name
across re-imports.

### What came from upstream
**External intents are protocol v2 and asynchronous.** `RUN_TASK` no longer holds the broadcast open
for a task that may run for half an hour: the receiver validates, hands the run to the foreground
service, and replies `ACCEPTED` with an execution id the caller polls via `QUERY_EXECUTION`. Callers
must declare `PROTOCOL_VERSION=2`. The fork's shutdown gate sits ahead of that handshake, so a stopped
app answers 「is stopped」 rather than a version complaint the caller cannot act on; `QUERY_STATUS`
stays ungated and still reports `STOPPED`.

**Stored action arguments are redacted wherever they are displayed** — the task list and flow graph
were joining raw arguments into their subtitles, so an `authorization` header or request body typed
into an action appeared on screen and in screenshots. Nine credential-bearing fields now declare their
sensitivity explicitly (`http.request` authorization/headers/query/body, `http.post` data, `sms.send`
message, `script.termux.run` stdin), with `headers_var` and `body_file` marked structural so the
name heuristic stops over-masking them. One canonical `<redacted>` placeholder replaces the copy the
task runner kept.

**A run can be cancelled**, and a cancelled run is its own outcome in the run log — distinct from
Skipped, which means the run never started. Upstream's execution registry replaces the fork's
equivalent, which was written the same week and did the same job.

Also inherited: reference-safe task deletion and rename, per-step variable-write records, the
"scheduled jobs blocked by" diagnostic, `WRITE_SETTINGS` finally declared (so Set brightness and screen
timeout can actually be granted), and `app.kill` marked Unsupported rather than advertising a
force-stop it never had the privilege to perform.

### Known gaps from the merge
Upstream's **restore review is unwired** — its manager API is present, but the fork's ViewModel still
stages a selected database immediately instead of showing the review-and-confirm step. And nothing now
forces an explicit capability entry per action; unknown ids still fail closed, but the fork's 96
unclassified actions rely on the shipped-action default.

## 0.2.78+54 — 2026-07-31

**The app can be shut down, and it stays shut down.**

### Exit app fully
The top-bar ⋮ menu gains 「Exit app fully」 and 「Restart engine」. Exit runs the tasks listed under
Monitor ⇨ Run on exit — the mirror of Run on start, so the app never has to know a project name — then
raises a report of everything **still** live, and only tears down once that is confirmed. The report
comes first on purpose: a dialog shown after the app is gone cannot be read, and its whole value is
naming what should already have stopped and had not. It is written to the run log too, so it survives
the dialog.

Stopping the engine is not enough on its own to keep this app down. The per-minute exact alarm
resurrects it, and the accessibility and notification-listener services are bound by the system, so the
process returns within seconds however it is killed. Exit therefore sets a **persisted flag**, and every
way back in — the resurrect alarm, boot, the quick-settings tile, widget and shortcut taps, notification
buttons, sister-app token intents, the adb bridge's `RUN_TASK` — declines while it is set, writing a
`停止中 — refused …` row to the run log rather than failing invisibly. Export, import and status queries
are deliberately **not** gated: they start nothing.

The process itself does not die, and cannot be made to. The accessibility service goes dormant instead —
never `disableSelf()`, which would drop the grant and cost a trip through system settings — and the
notification listener `requestUnbind()`s, which keeps its grant and rebinds silently when the app is
opened again. Opening the app lifts the stop; so does a reboot, unless the new 「Start engine on boot」
switch is off.

### Live now
Monitor gains an honest list of everything the app is holding open — in-flight tasks, scenes, bubbles,
the progress panel, the engine — each row stoppable on the spot. It is the same inventory the shutdown
report draws from, deliberately: the moment you want to look at something that should not be running is
usually not the moment you want to exit.

### Bubbles outlived the engine that owned them
Freeze and flash bubbles were never torn down when the engine stopped. Their collectors died with its
scope, but the windows belong to the WindowManager and stayed on screen — with `started` still true, so
a restart never re-subscribed them. Both now stop properly, which is also why a restart re-establishes
the whole overlay layer.

### One privileged process leaked per install
Shizuku keys a UserService by (component, **version**), and the 物理鍵 key grabber passes the app's
versionCode so each build gets fresh code instead of a stale process holding the previous APK's
`libevgrab.so`. The cost was that after an update the old version could no longer be named, so it was
never unbound: five `shell`-owned `:keygrab` processes were alive after a single morning of builds.
Every version ever bound is now recorded and swept, with a one-off window of recent build numbers to
clear an existing backlog.

### The permission dialog's settings buttons did nothing
Four separate faults, all of them old. `DialogActivity` is declared with an empty `taskAffinity` and
`excludeFromRecents`, so launching a settings page backgrounded its own task, and the destroy that
followed reported a `Cancelled` the user never chose; a per-minute profile then re-raised the modal on
top of Settings within the minute, which is what made the button look broken. The Shizuku button pointed
at upstream's `moe.shizuku.privileged.api`, which is not the fork installed here, so it silently fell
through to a web page — and the missing `<queries>` pin would have hidden the fork anyway on Android 11+.
Every failure was swallowed by a bare `runCatching {}`.

Now: the pill settles deliberately after a successful launch, a three-minute quiet window per requirement
keeps the modal from stacking on the page it just opened (the task stays blocked and still logs), Shizuku
resolves fork-first with both ids pinned, and anything that will not open says so. The setup guide URL is
our own `shiroikuma-shizuku` page rather than upstream's, which describes a different app and a different
APK. The manifest contract test now asserts the whole manager list, since it was only ever checking the
id that was not the problem.

### Also
- `SET_STARTUP_TASKS` on the adb bridge sets run-on-start / run-on-exit / start-on-boot **by task name**,
  so the dev loop configures them instead of handing 白い熊 device steps.
- `QUERY_STATUS` answers a new `STOPPED` boolean, ungated, so a caller can ask before firing something
  that would be refused.
- The stop flag is cached in memory: it is read from `onAccessibilityEvent`, which the framework calls on
  the main thread for every window-state change on the device, and disk I/O does not belong there.
- `hand-off-backup-automation.md` is now `sister-app-contract-backup-automation-hand-off.md`, with a header saying
  plainly that it is implemented **by a sister app** and is not outstanding work here.

## 0.2.78+47 — 2026-07-28

**The progress highlight lands on the category the app is actually writing.**

### The number was read one row too low
A backup of 白い熊 Handy RSS drew 「UI fonts」 as the running item while the counter beneath it read
「区分 4/9 — Downloaded images 883/3680」. The contract said `current` **counted what was finished**, so
the relay activated `current + 1` — but no app in the family was ever written that way: Handy RSS,
白い熊 音楽, 空中線 and 応用管理 all send the **position of the category they are writing**, paired with
that category's own name in `text`. The contract line was the error, and it has been corrected: a number
that survives the `index_total` guard is the 1-based position of the item being written now. Every app
that sends numbers only — around fifteen of them — was drawn one row low; all of them are fixed by the
same change. (An app that sends `item` was never affected: the id addresses the row directly.)

### A row the marker has left keeps a ✓, not a ▶
Activating an item ticked off the **pending** rows above it and left previously-active ones alone, so
each row the marker passed through kept its ▶ and a nine-row pane could claim four categories were
running at once. Rows above the marker are now finished, whatever they were — except a failure or a skip,
which is a verdict rather than a leftover.

## 0.2.78+46 — 2026-07-28

**The backup window becomes an ordinary window, gains a destination, and learns to stop.**

### The panel is an Activity now, not a system overlay
It floated over every app and answered to none of Android's gestures: Home did not put it away, it never
appeared in recents, and during a backup that can run for an hour there was no way to set it aside and
use the phone. It is now `ProgressPanelActivity` — **Home backgrounds it and the run carries on, recents
lists it, tapping it there resumes exactly where it was**, and Back backgrounds rather than abandons.
`singleTask` with its own task affinity, so it is a separate entry from the workspace UI and can never
stack a second copy. Nothing about a run depended on the window: it is driven by the task and the app's
broadcasts, and the panel only renders the state flow — so being backgrounded, folded or rotated changes
nothing. The panel no longer needs "Display over other apps" (bubbles and scenes still do).

### A destination you can change for one run (個別保存)
A tappable pill above the list shows where this run will write. Tapping it turns the panel into a
**folder browser** — sub-folders, 「‥ 上へ」, 「ここに保存」 — and the choice lands in `%BR_RunDir`:
**the configured export directory and 01 are never touched**, and the override is cleared every time the
plan opens, so it cannot leak into a later run. The pill tracks the folder being walked and says which
of the three states it is in (`保存先` / `選択中` / `保存先（今回のみ）`). 保存中核 writes to
`%BR_Dir` unless the pill overrode it; the repair sweep follows the same resolution.

### 中止 actually stops the app
It used to stop 自由作業盤 *listening* — the app carried on to the end, renamed its part-file into place
and delivered a backup that had been cancelled. 保存中核 now fires **`CANCEL_EXPORT`** at the app, which
deletes its partial and answers `ERROR:cancelled`. The wire contract gained the action, including the
requirement that it be reachable from the **exported receiver**: a stop path on a non-exported service
cannot be triggered by the app that started the export, which is exactly why Jami's three working stop
buttons were useless to the batch.

### Progress-panel fixes
- **The highlight only moves down.** An app may revisit a category — Jami loops over accounts writing
  each one's chat texts then its files — and following that faithfully made the marker jump between rows
  during one apparent phase, which reads as a fault. Counters still update; the marker does not go back.
- **The item pane lists what is actually being exported.** It was built from the saved selection while
  the export ran the plan's per-run choice, so a category ticked in the plan was written but never shown.
- **Folder-browser rows take taps.** The shared row renderer only attached a click handler to rows that
  could unfold, which a folder entry cannot.

## 0.2.78+41 — 2026-07-28

**Two counters, and a highlight that points at the right thing.** The batch's progress pane was
reading one number as two different things, and an app with a corpus made that visible.

### The bug
An app reports real counts as it works — but *what* it counts changes with the step: categories while
it walks them, files or messages while it writes one of them. The relay read that number as a row
index, so when 白い熊 GNU Jami exported its chat corpus and reported 「ファイル 1234/8942」, the panel
tried to tick row 1234 and highlight row 1235 of a **nine-row** list. Nothing ticked, and a four-digit
count sat under a row that was never the thing being written.

### The contract gains three optional extras
- **`item`** — the category id being written *right now*. The panel highlights that row and ticks off
  everything above it, with no arithmetic. This is the fix; everything else is fallback.
- **`bytes` / `bytes_total`** — the second counter.

All additive: an app that sends none behaves exactly as before.

### This side
- `progress.item` gains **`key`** (address a row by category id) and **`index_total`** — a number is
  honoured as a position only when the app's own total equals the number of rows on the pane, which is
  precisely the case where the count really is a walk through the categories. Any other shape moves no
  highlight, so a corpus count can no longer point at nothing.
- Activating an item marks the still-pending items above it done — an export walks its items in order.
- **Both counters on one line**: 「ファイル 1234/8942 · 512 MB / 4.2 GB」, byte sizes formatted as
  everywhere else in the panel.
- **Sub-options are no longer dropped from the item pane.** `progress.row` used to keep top-level rows
  only; selected sub-options now appear indented under their group, so an app's parts (Jami's
  `chat_texts` / `chat_files`) are visible as the rows they are.

## 0.2.78+40 — 2026-07-28

**Picking a couple of apps, and deciding once what each app backs up.** Two entries either side of
「保存」: one that opens the same plan with nothing chosen, and one that edits every app's saved item
selection in a single window.

### 個別保存 — the plan, opened empty (`backup.plan` gains `preselect`)
- The same window and the same behaviour as 「保存」, but **no app is ticked**. Tick one or two, press
  保存開始. Backing up a single app no longer means opening the roster and deselecting thirty-two.
- The items inside are unchanged: ticking an app brings its saved selection with it, already ticked,
  and the run still writes only `%BR_RunApps` / `%BR_Run_<App>`, so saved defaults survive untouched.
- `preselect` = `saved` (the default, what 「保存」 uses) or `none`.
- Pressing the button with nothing ticked used to do nothing, silently; it now says so.

### 保存項目一括選択 — the whole roster's items in one window (`backup.edititems`)
- **A sweep, then an editor, in the same window.** Every app is asked for its current
  `LIST_CATEGORIES` — one progress row each, 中止 available, frozen apps thawed and re-frozen — which
  refreshes `%BR_Cat_<App>` so newly added items and changed labels appear. The window then becomes
  the editor: each app unfolds to its items, ticked as its saved selection has them.
- **保存 writes both places**: `%BR_Items_<App>` for every ticked app, and the matching line in
  「保存復元の設定 -- [979][01]」, so the choice outlives a restart. It becomes the default every later
  backup starts from.
- **An app's own tick means "save this app"** — unticking one leaves its saved selection exactly as it
  was, so editing a single app never disturbs the rest.
- 保存中核 gains `%BR_Mode=list`: fetch the list, re-freeze, return — no dialog, no export.

### The progress panel
- `progress.show` gains **No item pane** (`single`): a run whose steps have nothing to list under them
  drops the lower pane entirely and gives the step list the whole window, instead of drawing an empty
  frame under a stray header.

### The export contract, in this app too
- This app's own `LIST_CATEGORIES` now sends the fourth field — `id⇥label⇥parent⇥on|off` — like the
  sister apps it collects. Nothing here is large-derived-and-re-creatable, so every category is `on`.
- An absent `items` extra now means **this app's default set** rather than "everything", which is what
  the contract has always specified; the two coincide here only because nothing is opt-out.

## 0.2.78+38 — 2026-07-28

**The backup batch becomes one window.** 保存復元 used to be two lines of text on a floating panel
and a wall-of-text summary dialog; a frozen app cost ten silent minutes; a failure could only be read,
not acted on. The run now opens as a plan, becomes a live two-pane progress view, and ends as a report
you can repair from — all in the same window.

### The progress panel (new)
- **Two auto-following panes** — the run's steps on top, the current step's items below. The active
  row is parked `(lines-1)/2` down, so finished work stays visible above it and what is coming stays
  visible below; a hand-scroll suspends the follow for 5 s so you can look ahead without being yanked
  back. Finished rows are ticked and dimmed, failures washed red, the running row highlighted.
- **Real counters, never a percentage** — 「アプリ 7/33」 in the header and the app's own live line
  (「書籍 1234/8942」) indented under the item it belongs to.
- **中止 stops within a second**, not at the end of the current wait: pressing it aborts the pending
  `intent.send` reply as well as skipping the rest, then goes straight to the report.
- **Fold-out rows** — a finished app opens to the items it exported and the path it wrote.
- Actions: `progress.show` / `progress.row` / `progress.item` / `progress.finish` / `progress.hide`.
  Addressing a panel that is not showing is a silent no-op, never a task failure.

### The plan (new — `backup.plan`)
- 「保存」 no longer starts anything. It opens the roster as a tick-list: every app selected, each
  unfolding to its own items **with the app's labels and sub-option indentation**, ticked as that
  app's saved selection has them. Select/deselect-all for the apps, and for the items inside each app;
  a group item carries its sub-options with it.
- The app's line folds it open; only its checkbox selects it. An item's line selects the item.
- The choice is published to `%BR_RunApps` / `%BR_Run_<App>` and 「保存実行」 runs it — the saved
  `%BR_Items_<App>` are never overwritten, so narrowing one run (or adding an item the saved selection
  leaves out) is free.
- `backup.runitems` resolves what an app should export now: the per-run choice, else the saved
  selection, else empty — which the contract reads as the app's own defaults.

### The report + repairs
- At the end the item pane folds away, the button becomes OK, and the list stays browsable with live
  ✓/✗ counts. A failed row opens to the **full** error text plus the repair that fits it:
  **「全ファイルアクセスを許可」** (opens that app's All-files-access page), **「停止して起動管理へ」**
  (force-stops a wedged/starved app and opens Huawei's アプリ起動管理 — it does *not* re-run, because
  nothing changes until that setting does), and **「保存し直す」** for the app alone, plus
  「失敗をすべて保存し直す」 for the lot.
- Every retry first **sweeps that app's unreadable archives** — a killed export leaves a ZIP with no
  end-of-central-directory record that is indistinguishable from a real backup until you try to
  restore it.

### 保存整理 — pruning (new — `backup.prune`)
- The backup directory as a tick-list: one row per app, archives newest-first, everything but the
  newest pre-ticked, per-app 「(11/12) · 554.8/605.2 MB」 and grand totals of both count and size.
  Single files toggle by hand; nothing is deleted until 「削除」; the same window then reports what went.

### Frozen apps, and not waiting on the dead
- **`app.frozen`** (a plain PackageManager read) plus thaw → export → **re-freeze exactly what was
  frozen**, on every exit path including failure and 中止. A `pm disable-user` app cannot receive
  broadcasts at all, so a frozen target previously sat out the whole 600 s timeout in silence.
- A **`LIST_CATEGORIES` pre-flight** doubles as a liveness probe: a dead or unimplemented app fails in
  20 s instead of 600.
- **`intent.send` gained a watchdog** that judges **progress, not noise**: each progress broadcast is
  fingerprinted, and an app whose reports stop *changing* is given up on — which also catches an app
  that heartbeats while hung. Reported apart as 応答途絶 (nothing arrived) vs 作業停止 (arrived,
  unchanged).

### Item picker
- `backup.categories` parses a `LIST_CATEGORIES` reply natively (the optional fourth `on`/`off` field
  is positional, which a chain of regexes cannot take apart safely), replacing eleven `var.replace`
  steps in the core task.
- The picker is now drawn from **the app's own defaults every time** — opening it is not an existing
  choice, the choice is what you make in it — and it stores the whole catalogue (ids, labels,
  parent/child structure, defaults) in `%BR_Cat_<App>`, which is what lets the plan window show proper
  labels and indentation.
- `param:mode` is gone from all 33 wrapper tasks (it made a hand-run wrapper warn about a missing
  template value); mode travels in `%BR_Mode`.

### Contract (`sister-app-contract-backup-automation-hand-off.md`)
Generalised — no app-specific incidents — and hardened with what this run taught, with the self-test
checklist replaced by "verification happens in 自由作業盤":
- **Never export from a receiver.** `goAsync()` does not extend the broadcast window (~10 s foreground,
  ~60 s background); overrun it and the system ANRs and kills the app mid-export. Foreground service,
  `startForeground()` within 5 s, wakelock.
- **A heartbeat is a promise, not a shield** — bound every blocking step (per-file timeout,
  skip-and-continue with the skips counted in the reply, an overall ceiling that replies `ERROR:`).
- **Write archives atomically** (`<name>.part` → rename), and delete the partial on every failure path.
- **Never persist an in-progress flag**, and never let one outlive its export.
- **Check `isExternalStorageManager()`** and reply exactly `ERROR:no-storage-access` — that string is
  what arms the grant button; a raw `EACCES` can only be read.
- **A fourth `LIST_CATEGORIES` field** declares each item's default (`on`/`off`, absent = `on`), so an
  app can mark large, derived, re-creatable data opt-out; `items` absent now means the app's defaults.
- An export that runs for minutes needs the OEM to allow it — a foreground service is not enough on
  EMUI, which force-releases the wakelock and starves the process.

### Fixes
- `DELETE_ITEMS` can target Unfiled items (it required a real project).
- The retired 保存進捗盤 scene is gone; the panel replaces it.

## 0.2.78+11 — 2026-07-25

**Self-registering backup roster.** Adding a sister app to the one-tap backup used to mean three
manual steps behind one tap: pick the app, then hand-add its two settings rows, then discover the
per-app wrapper task was missing when the item picker died on `sub-task not found`. Picking the app
is now the whole job — three new task-editing actions let a task build out its own configuration.

### Actions
- **Add Action** (`task.addaction`, Tasks) — insert an action into ANOTHER task, but only if it isn't
  there yet. Identity is *(action type + `name` arg)* — the pair `task.editaction` matches on — so
  re-running never duplicates a row. Placement (`at`): `end`, `start`, a 0-based index, or **`sorted`**
  — with `sortPattern`, a regex over the `name` arg whose first capture group is the sort key. A
  sorted insert appends after the last matching action and then stable-sorts that whole region, so a
  new entry lands in its alphabetical slot, equal keys keep the order they were added in, and actions
  outside the region never move. Args are written **verbatim** — deliberately not expanded a second
  time — so a label built with the literal-`%` trick lands in the target task as a literal
  `%BR_Token_<App>` rather than that variable's value. Optional `store` reports `added` / `exists`.
- **Task Exists** (`task.exists`, Tasks) — store `true`/`false` for whether a task of this name exists,
  optionally scoped to one project, so a task can generate a missing sub-task instead of failing on it.
- **Sort Group Tasks** (`tasks.sort`, Tasks) — put one Tasks-tab group back in alphabetical order,
  positioned below the project's ungrouped tasks, for groups that grow a generated task per app.

### Engine
- The group-ordering rule that `tasks.launchers` applied to its generated group moves into a shared
  `sortGroupTasksAlphabetically()`, so the launcher generator and `tasks.sort` order groups identically.

### Workspace (保存復元 project)
- **『保存対象選択』** now finishes the job for every app it picks: each one's `%BR_Token_<App>` /
  `%BR_Items_<App>` pair is added to the `[979][01]` settings task if absent (whole Token/Items block
  re-sorted by app name), and any app whose `保存 ⇨ <pkg>` wrapper is missing is handed to
  『保存作成』 to be generated on the spot. A closing dialog names the apps still awaiting a pasted
  token. The existence check defaults to *exists*, so a failed lookup can never trigger a regeneration
  that would overwrite a wrapper's hand-written label.
- **『保存作成』** ends by sorting the 保存タスク group, so a freshly generated wrapper sits with its
  neighbours instead of at the bottom.

## 0.2.78+8 — 2026-07-25

One-tap backup of **every** 白い熊 app: this build is the app-side half of a cross-app export
contract, plus the pickers, timeouts, and file naming the new **保存復元** workspace project needs.

### The sister-app state-export contract
- **`StateExportReceiver`** (exported, token-gated) answers two new actions:
  - `shiroikuma.jiyusagyoban.action.EXPORT_STATE` — runs the full category-ZIP export headlessly
    (no UI). String extras: `token`, `path` (absolute directory; **overrides** the configured SAF
    directory), `items` (comma list of category ids; absent = everything), `progress_action`, plus
    the reply trio `reply_action` / `reply_package` / `reply_id`. Replies
    `OK:<path>|<bytes>|<human size>|<n> categories` or `ERROR:<reason>`.
  - `shiroikuma.jiyusagyoban.action.LIST_CATEGORIES` — replies `OK:` + one `id<TAB>label` line per
    exportable category, so a caller can offer a live item picker.
- **Replies ride a fresh broadcast** back to the caller (`FLAG_INCLUDE_STOPPED_PACKAGES`), single-fire
  guarded by an `AtomicBoolean`, sent from `goAsync()` + an IO dispatcher. EMUI severs both live
  binders and the ordered-broadcast result between third-party apps, so this is the only channel that
  works — the same shape renrakusaki's contacts backup proved.
- **Progress broadcasts** while exporting: `app`, `text` (numbers-first display line), and structured
  `current` / `total` (long) + `unit`. `SettingsBackup.export` takes an optional per-category
  `onProgress` callback that feeds them.
- **`AutomationAuth`** — `automation_enabled` (default off) + `automation_token` (24 random bytes,
  hex, generated lazily, compared constant-time with `MessageDigest.isEqual`). Device-local: its
  prefs file is deliberately **not** in the export map, so the token never travels in a backup.
- **UI**: a master switch and a tap-to-copy token row (with Regenerate) appended to the **Export /
  Import** section of the 白い熊 自由作業盤 UI page — same placement in every sister app.

### Export file naming — the family convention
- Backups are now named **`shiroikuma-jiyusagyoban_<yyyy-MM-dd_HH-mm-ss>.zip`** — English app name
  plus datetime, **no version, no `-export` infix** — from both the automation path and the UI page,
  so every sister app's backups sort and read alike in one shared directory.
- The "Last export" query accepts the legacy `白い熊 自由作業盤-…` prefix too, so older backups stay
  recognised.

### Actions
- **Pick From List → Variable** (`dialog.pickmulti`, Alert) — checkbox multi-select over arbitrary
  items, with a bold **全選択** master toggle above a divider, optional display labels, and optional
  parent ids: sub-options indent under their parent and follow its toggle. Current values pre-ticked;
  cancel leaves the variable untouched.
- **Pick One App → Variable** (`app.pick`, App) — the icon-tile app grid in one-tap mode, optionally
  restricted to a package list (e.g. only the apps in a backup target list).
- **Pick Apps → Variable** (`app.pickmulti`) gains **`include_self`**, so a backup-target list can
  include 自由作業盤 itself; an own package already in the selection is now always shown.
- **Send Intent** (`intent.send`) — receiver-mode `result_timeout` raised from 120 s to **600 s**: a
  sister-app export legitimately runs for minutes.

### Engine
- Per-action budgets: `intent.send` gets 660 s (its 600 s ceiling plus slack) and `dialog.*` /
  `app.pickmulti` get 600 s, so a blocking reply or a picker left open is no longer killed at 60 s.

### Fixes
- **`var.split` with `delete_base` destroyed the array it had just created** — `unset()` clears the
  array store as well, so `flow.foreach` over a freshly split list saw zero items and silently
  skipped the whole loop. The scalar is now removed *before* the array is stored.

## 0.2.78+3 — 2026-07-25

The UI page grows a full app-state Export/Import (Kōjiki-style category ZIP) and takes on the kxkb
look; the Presets section moves to the bottom.

### Export / Import — everything settable, as one ZIP
- **First section at the top of the 白い熊 自由作業盤 UI page**: a settable export directory (SAF
  tree picker, persisted device-locally, never itself exported), shown **red while unset, yellow once
  set**, with a latest-export line beneath it (newest `白い熊 自由作業盤-*.zip` in the directory,
  re-queried on page open and after every pick/export).
- **The Export/Import panel** (black box, 2 dp yellow border): directory box + last-export line,
  "Select all" + seven category checkboxes, and an ArcaneChat-style pill button row — Cancel alone on
  the left, Import / Export grouped on the right.
- **Categories** — "Workspace programming" (projects · tasks · profiles · scenes · variables — the
  standard full JSON export as `workspace.json`) first, then UI theme (colours + font files),
  Widgets, Bubbles, App settings (sort · projects · logs · picker), Share tiles, Task icons.
- **Format** (`SettingsBackup`): a ZIP of plain per-category JSON files (type-tagged
  SharedPreferences dumps that merge on import — never clear), real font/icon files under `fonts/` /
  `icons/`, and a `manifest.json`. Runtime state and security grants (Locale tokens, Termux
  allowlist) are deliberately excluded.
- **The "+" → Import JSON… flow accepts the whole ZIP**: it detects the archive and imports its
  `workspace.json` exactly as if the plain full-export JSON had been picked.
- **Dialogs and the auto-close chain**: success dialogs are black-yellow with a yellow border. After
  export, OK closes the info dialog, the panel, and the UI page; after import, "Later" closes the
  whole chain and "Restart now" relaunches the app. Failures ("Export failed…", "No categories
  selected.") leave the panel open.

### UI page restyle (kxkb look) + Presets to the bottom
- All section headings are 20 sp medium accent, **underlined only as wide as the heading text**,
  sections separated by thin hairline spacers; rows follow the kxkb 16→32 dp indent cascade.
- The Presets section (Reset to black & yellow) now sits at the very bottom, like Kōjiki's trailing
  Reset row.
- Long-pressing into the UI page (top-bar ⋮ or the Setup tab) now confirms with a short vibration.

## 0.2.78+1 — 2026-07-25

Upstream resync: the fork rebased onto OpenTasker **0.2.78** (from 0.2.76; 31 upstream commits across
v0.2.77 "roadmap drain" + v0.2.78 + unreleased work). All fork features carry over unchanged;
`BUILD_NUMBER` restarts at 1 on the new base (versionCode 800001).

### Adopted from upstream
- **Geofence-exit contexts** — Location conditions gain a "Match when outside" toggle (fire when NOT
  at a place, dwell measured outside the radius); exposed in the fork's context editor as a checkbox.
- **QUEUED-mode fix** — retriggers arriving while a task runs now queue instead of being dropped as
  "cooldown active"; the cooldown is reserved only when a fresh run actually starts (merged with the
  fork's per-run event-variable snapshots, which are preserved).
- **Notification-button tasks run in the foreground service** — not the receiver's ~10 s window, so
  long tasks (e.g. `flow.wait`) complete reliably; collision-free PendingIntent request codes.
- **`download` via the shared `http.request` transport** — same-origin redirects, atomic fsync'd
  writes, 50 MB cap, LAN-permission gate; no parallel OkHttp path.
- **Tasker import `Wait` fix** — the five time fields are read by argument index, fixing imported
  waits mis-scaled by up to 1000×.
- **UI/security polish** — opaque selected-chip fill in both themes, intent-filter enforcement on the
  exported trigger receivers, `FileActions` symlink/TOCTOU hardening, app-standby-bucket and
  Advanced-Protection-Mode diagnostics readers, density-correct flow connectors.

### Kept fork-side (upstream's counterparts intentionally not taken)
- The fork's rewritten variable engine (`VariableStore`: project-scoped globals, `childScope`,
  persistent-global cache), name-first `OpenTaskerBundle` format, and `task.run` sub-task machinery
  supersede upstream's versions — upstream's sub-task-scoping fix addresses a leak the fork's
  isolated child scopes never had.
- Upstream's new import-time field-limit enforcement stays out: it would only endanger the fork's
  hand-authored bundles.
- The scene editor stays the fork's monolithic `SceneLibraryScreen`; upstream's split scene modules
  and secondary Diagnostics screen remain dropped.

## 0.2.76+31 — 2026-07-23

A 通知明滅 alert-quality pair: the notification tone and the vibration now fire **together** (like a
normal phone message alert), and Jami's internal auto-recovery notifications are silenced by their
notification **channel** — display only, no tone, no vibration, no edge light.

### `sound.play` — background playback (`wait=false`)
- New `wait` arg on `sound.play`: `true` (default) keeps the old behavior — the task blocks until
  playback finishes; **`false` starts playback and returns immediately**, the player releasing itself
  on completion/error. Exposed in the action editor as a dropdown.
- Why: 通知明滅点灯 played the Jami substitute tone to the **end** before reaching its vibrate
  action — tone-then-buzz instead of the phone's simultaneous tone+buzz. With `wait=false` the tone,
  the `%Tsuchi_Vib_Pattern` vibration, and the edge light all start together.

### `%NOTIF_CHANNEL` — the notification event exposes the channel id
- The notification trigger now threads the posting app's **notification-channel id** to the enter
  task as `%NOTIF_CHANNEL` (per-invocation, alongside `%NOTIF_PACKAGE`/`%NOTIF_TITLE`/…, and as
  `channel` in the event metadata) — the locale-proof way to tell an app's housekeeping channels
  from its real message/call channels.

### 通知明滅 workspace wiring (bundle `通知明滅点灯-v2`)
- 通知明滅点灯 plays the Jami tone with `wait=false` (simultaneous tone + vibration + edge light).
- The Jami watchdog filter now stops on `%NOTIF_PACKAGE == shiroikuma.jami &&
  %NOTIF_CHANNEL == shiroikuma_watchdog` — covering **all** the connection watchdog's notifications
  (auto-recoveries, error storms, network warnings) in every locale — with the old exact-title match
  (「白い熊 Jami 自動回復」) kept as fallback. These notifications keep their shade entry but get no
  tone, vibration, or edge light. (The watchdog channel's own system-default sound is silenced
  device-side: 通知明滅 ⇨ Jami 消音 opens Jami's notification settings to mute the 自動回復 channel.)

## 0.2.76+30 — 2026-07-23

Two headline features since +5 — per-app share-sheet tiles (each its own on-device-generated relay
APK), and a backup-guarded system language switch built on a new EMUI-proof cross-app reply channel —
plus a batch of system-wide editor fixes.

### 共有アプリ工房 — per-app share targets via on-device relay-APK generation
- EMUI's share sheet renders **one tile per package**, so the fork's earlier ACTION_SEND
  entry points (sharing shortcuts, activity aliases) all collapsed under the single 自由作業盤 tile.
  The only way to a separate tile is a separate installed package — so each target now gets its own
  tiny **relay APK, generated + signed + installed entirely on the phone** (no PC rebuild).
- On-device APK engine (`core/share/relay/`): a fixed relay stub (`classes.dex` + `resources.arsc` +
  binary-manifest template in `assets/relay/`) is specialised per target by rebuilding only the
  manifest **string pool** (package/label/target — `RelayManifestTemplate`), swapping the icon PNG,
  and assembling a hand-rolled **STORED + 4-byte-aligned zip** (`RelayApkBuilder`). Signed via
  **apksig** with an on-device software RSA key + self-signed X.509 cert (`RelayKeystore` /
  `RelayCertBuilder` — no BouncyCastle, nothing secret ships), installed over a **Shizuku streaming
  `pm install` session** (`RelayInstaller`). The relay (`RelayActivity`) forwards to the exported
  `ShareForwardActivity`, which **unfreezes the target** (Shizuku `pm enable`), forwards the content,
  and drops a re-freeze bubble.
- **共有アプリ工房** screen (`share.relays` action → `ShareAppsActivity`): add a frozen-inclusive app,
  edit its tile name (prefilled) + icon, Generate / Regenerate / Reinstall / Remove, Shizuku-gated
  with a copy-streams fallback; `ShareRelayStore` tracks each target (relay package, state, signing
  fingerprint). New icon sources: the target's **other activity icons**, installed **icon packs**
  (`appfilter`/`drawable.xml` parsing), and curated **framework drawables**.

### System language switch (白い熊 雷起動盤) — backup-guarded
- **`system.set_locale`** — persistent, root-less ja⇄en switch (`CHANGE_CONFIGURATION` +
  `WRITE_SETTINGS`, hidden `updatePersistentConfiguration`). **Reorders** the existing `LocaleList`
  (target first, keeps every other installed language) rather than replacing it — a naive
  `LocaleList(target)` replace dropped English from the system.
- **`system.get_locale`** — current locale tag (+ language-only) into variables, for the toggle and
  the already-set guard.
- Registered in the runtime + editor-metadata registries; `system.set_locale` mapped in the
  capability registry (blocking, Write Settings) and surfaced on the **Setup tab** (Modify system
  settings + adb-only Change configuration checks).
- Guard: a locale change on EMUI once recreated `contacts2.db` empty (all contacts lost), so the
  switch first backs up contacts via `白い熊 連絡先` (`shiroikuma.renrakusaki` `BACKUP_CONTACTS`) and
  proceeds **only** on an `OK:` reply — otherwise vibrate + modal + refuse. Immediate on-tap flash +
  persistent "backing up…" notification cover the wait.

### Send Intent — `reply_via=receiver`, a binder-free cross-app reply channel
- EMUI severs the ordered-broadcast result channel between third-party apps **and** drops a broadcast
  carrying a live Binder (`ResultReceiver` *or* `PendingIntent`) into another app's manifest receiver.
  New mode: pass only plain string extras (`reply_action` / `reply_package` / random `reply_id`),
  sent **ordered** with `FLAG_INCLUDE_STOPPED_PACKAGES`; the target broadcasts the result back to our
  **exported `IntentReplyReceiver`**, correlated by id (`IntentReplyBridge`). `shiroikuma.renrakusaki`
  added to `<queries>`.

### System-wide editor & reliability fixes
- **Run Task** action editor now has a **Parameters** section (add / edit / delete `param:*`) that
  merges the named parameters back on Save — previously Save rebuilt args from the visible fields and
  **silently wiped** every parameter.
- **Set Variable** value (and any field opting into `pathPicker`) gains a **folder icon** that opens
  the system directory/file picker and fills a real filesystem path — no more typing paths by hand.
- **Edit Task** dialog gets the yellow border used by the other editors; `dialog.text` can now drop
  its Cancel button (OK-only acknowledgment).
- Accessibility pre-flight tolerates the EMUI **unbind→rebind transient** (`awaitConnected`): a task
  firing during a configuration change (e.g. the locale switch itself) is no longer spuriously blocked
  with a "permission required" dialog.

## 0.2.76+5 — 2026-07-22

The flash-bubble release: 通知明滅 gets a semi-凍結融解 icon layer — while an app's notification
is edge-flashing, its icon shows down the Desktop's LEFT edge (the mirror of the freeze bubbles on
the right), with a single kill-all 全消灯 icon pinned below the stack. Tap and long-tap behaviors
are UI-settable.

### Flash bubbles — left-edge Desktop icons for flashing apps
- `FlashBubbleStore` + `FlashBubbleOverlayManager` (`core/bubbles/`): one draggable
  `TYPE_APPLICATION_OVERLAY` window per flashing app — its launcher icon + ⚡ badge + label —
  anchored **top+left** and shown **only while the default home launcher (雷起動盤) is
  foreground**, exactly like the freeze bubbles (which stay on the right; the stacks never mix).
  Styling (icon size / corner / label size / weight / font) is shared with the existing Freeze
  bubbles settings. Positions persist across restarts, rotation, and fold changes.
- **Kill-all icon**: while flashing is ongoing, a single 全消灯 bubble (the app's own icon + ✕
  badge) sits below the lowest app bubble; each newly flashing app inserts above it and pushes it
  back to the bottom. Tap = run the kill-all task (same function as tapping the flash-ongoing
  notification) and hide itself — **the per-app icons deliberately stay**; long-tap = hide it
  without killing anything; drag to move.
- **UI-settable gestures** (Settings → UI customization → *Flash bubbles (通知明滅)*): tap and
  long-tap each pick from *Open app + kill flash* / *Kill flash only* / *Open app only* /
  *Dismiss icon only* (defaults: tap = open + kill, long-tap = kill without opening). The
  per-app kill task (default `通知明滅消灯`) and kill-all task (default `通知明滅全消灯`) are
  also settable, so the layer stays generic. "Kill flash" runs the kill task with the bubble's
  package injected as the **per-invocation `%APP_PACKAGE`** (the event-locals mechanism), so the
  same workspace task serves the foreground profile and a bubble gesture — including dismissing
  the app's notification and dropping the ongoing notification when it was the last flasher.
- Five new bridge actions (System category) — the workspace's handle on the layer, since the
  flashing state lives in workspace variables the app can't see: `bubble.flash_add` (package +
  optional label; dedup, stacks below, pushes the kill icon down), `bubble.flash_remove`,
  `bubble.flash_clear` (bubbles + kill icon — the 無効 path), `bubble.flashkill_show`,
  `bubble.flashkill_hide`. Registered in the sensitivity catalog (local-only) and capability
  map (overlay-permission notes on the two showing actions).

### 通知明滅 workspace wiring (bundle)
- `通知明滅点灯` adds the app's bubble + shows the kill-all icon right before the ongoing
  notification; `通知明滅消灯` removes that app's bubble and hides the kill-all icon when the
  last flash dies; `通知明滅全消灯` hides only the kill-all icon (app icons stay, per spec);
  `通知明滅 ⇨ 無効 [37]` clears the whole layer. Task notes document the icon behavior.

## 0.2.76+4 — 2026-07-20

The hands-off-reload release: the adb bridge can now RUN a task, so the dev loop fires a
project's 71 reload itself right after every settings import (白い熊: "You should be running 71
yourself in update-situations like this - always"). Plus a 通知明滅 naming normalization and the
companion-side half of protected-contact picture masking.

### `RUN_TASK` bridge action
- `WorkspaceTransferReceiver` gains `shiroikuma.jiyusagyoban.action.RUN_TASK` — run a task by
  name over adb: `--es …extra.TASK '<task name>'` plus optional `--es …extra.PROJECT '<project>'`
  to disambiguate (name-first, case-insensitive; an ambiguous name errors out instead of picking
  one). Executes through `executeAndLogTask` exactly like a manual run and answers success +
  duration in the ordered-broadcast result. Same explicit-component + protocol-extra gate as the
  other bridge actions.

### 通知明滅 variable normalization (workspace)
- Every ALLCAPS variable renamed to the project's proper form: `TSUCHI_C_/F_/T_/B_<pkg>` →
  `Tsuchi_C_/F_/T_/B_<pkg>`, `TSUCHI_HIDE_*` → `Tsuchi_Hide_*`, `TSUCHI_TONE_FILE_*` →
  `Tsuchi_Tone_File_*` — across 71/01/37, 点灯, 再描画, 消灯, 全消灯, and both 保護試験 tasks
  (including the literal probe string in the unset-detection). Scope is unchanged: these names
  all contain lowercase package parts, so they were already project-globals. New-name rows were
  seeded with current values in the same bundle; the 35 old ALLCAPS rows were swept via
  `DELETE_ITEMS`; 71 was re-run headlessly over the new `RUN_TASK` action.

### Protected-contact pictures — companion side (workspace)
- Jami's file-transfer notifications ("Picture from <name>" + avatar + photo preview) bypass the
  protected-contact masking that text messages already get. The fix lands in shiroikuma-jami
  (handed off as `hand-off-protected-picture-notifications.md` in that repo); this side is ready:
  `通知明滅の設定 [01]` defines `%Tsuchi_Hide_Body_Pic` (新着写真。) and `通知明滅 ⇨ 起動 [71]`
  now pushes it as the `protected_body_picture` extra on the existing `SET_PROTECTED_CONTACTS`
  broadcast (current Jami builds ignore the unknown extra harmlessly).

## 0.2.76+3 — 2026-07-20

The quiet-mode release: 通知明滅 now behaves like a real notification channel — the system-bar
vibrate/silent tile mutes its tone, and every lighting notification also buzzes with a
message-style vibration pattern (settable in the 01 設定 task), which itself respects silent mode.

### `sound.play` volume streams (+2)
- New optional `stream` arg: `media` (default — nothing else changes), `notification`, `ring`,
  `alarm`, `system`, implemented via `AudioAttributes` (sonification content type), with a dropdown
  in the action editor. Sounds on notification/ring/system follow the ringer mode, so the
  vibrate/silent tile mutes them at the OS level — no ringer checks needed in tasks; media and
  alarm keep playing regardless. The `volume` arg composes with any stream.
- The 通知明滅 per-app tone (`通知明滅点灯`'s `sound.play`) now rides `stream: notification` — it
  previously played on the media stream and sailed straight through quiet mode. Its loudness now
  follows the notification volume slider. (Workspace bundle; 話す時計 and all other sounds stay on
  media by design.)

### Incoming-message vibration for 通知明滅 (+3)
- `vibrate` gains a `pattern` arg — comma-separated ms alternating OFF,ON starting with an initial
  delay (the Android waveform convention), e.g. `0,150,100,150` = buzz–pause–buzz. Segments and the
  total are bounded to the existing 10 s cap; `millis` stays for one-shots.
- `state.get` gains a `ringer` key → `normal` / `vibrate` / `silent` — the raw vibrator ignores the
  ringer, so tasks gate themselves.
- Workspace: `通知明滅点灯` vibrates `%Tsuchi_Vib_Pattern` right after the app-foreground stop (no
  buzz while that app is open in front), gated on `ringer != silent`. The pattern is defined and
  documented in `通知明滅の設定 [01]` (白い熊's tuned value: a triple buzz
  `0,150,100,150,100,150`). Net behavior: normal = tone + buzz, vibrate = buzz only,
  silent = light only.

### 通知明滅: 白い熊 Jami 自動回復 exclusion (workspace, same day)
- The `白い熊 Jami 自動回復` notification (the Jami connection watchdog's auto-recovery report)
  no longer fires the tone, edge light, or wakedance — an early-stop guard in `通知明滅点灯`
  matches its exact package + title before the tone plays or the unread flags are set.
- `通知明滅試験` gained stage 0: a simulated 自動回復 notification that must produce no reaction,
  so the exclusion is testable on demand.

## 0.2.76+1 — 2026-07-20

The upstream 0.2.76 resync release: the fork rebases onto upstream's v0.2.76 "deep audit" release
(10 commits, 56 files), the new upstream schema bump is renumbered onto the fork chain, and
upstream's enter/exit-task engine split is fused with the fork's per-event snapshot queue. No
workspace (task/profile/scene) changes ride along — this is a pure engine/app release.

### Upstream v0.2.76 — deep audit fixes (2026-07-17, merged 2026-07-20)

- **Engine**: exit tasks now run on their own job slot and never consume the profile cooldown, so a cooldown, SINGLE-mode in-flight enter task, or RESTART can no longer silently drop the exit task. Closed a QUEUED lost-task race where a retrigger could be enqueued into a queue whose consumer had already decided to exit.
- **Engine**: plugin conditions no longer flap: the shared Locale plugin poll source multiplexes every subscription, so the matcher now holds state for results addressed to a different plugin/bundle instead of driving every plugin context true→false→true each 30 s cycle. The internal `sun_tick` minute pulse can no longer satisfy a generic/blank-filter EVENT context (previously firing imported event profiles every minute); blank-event/blank-filter specs fail closed.
- **Contexts**: all-day calendar events match on the local day instead of the raw midnight-UTC bounds (they were shifted by the zone offset). The Context Inspector is now read-only and no longer resets the engine's persisted location dwell timers, and its match explanations honor OR groups like the engine. Serialized the two-thread state-source merge and synchronized camera/mic AppOps start/stop against a watcher leak.
- **Data**: added indexes on `run_logs(timestamp)` and `edit_history(entityType, entityId)` (schema v8, migrated + instrumented).
- **Actions**: `download` runs on OkHttp with a policy-DNS hook so the cleartext private-LAN rule and the API 37 `ACCESS_LOCAL_NETWORK` gate are enforced against the addresses actually connected to (closing a DNS-rebinding TOCTOU), fails on non-2xx instead of saving a redirect stub over a good file, and fsyncs before the atomic rename. `tile.set` fails honestly and is capability-gated Unsupported instead of reporting a no-op Success. `screen.timeout` rejects the "0 = never" value that actually turns the screen off immediately. `flow.wait` at its 30-minute maximum no longer always times out; `sound.play`/`tts.speak` get a 10-minute budget and TTS queue failures fail fast. `datetime.*` zone typos fail closed; `data.read` CSV supports RFC 4180 quoted fields. Added missing editor fields for ping, download, sound.play, and media.mute.
- **UI**: fixed a Diagnostics crash from duplicate log keys (now keyed on a monotonic sequence) and stopped its polling while backgrounded. The one-time NFC write is disarmed on dialog close, expires after 60 s, and runs its tag I/O off the main thread. `deleteVariable` reports real success/failure instead of an optimistic toast; undo no longer reports false success; `updateTask`/`updateProfile` are transactional. Editing an unknown action type shows a message instead of a dead tap. The context editor blocks saving garbled TIME windows and out-of-range coordinates. New profiles default to disabled, the enter-task selection no longer resets mid-edit, and backup state loads off the main thread.
- **Theming**: scene warning text follows the applied theme's luminance (was near-invisible in Light-app-on-dark-system), the Locale plugin edit activity honors the persisted theme, run-log detail lines no longer render twice, and the scene overlay is clamped on screen so it can't be dragged fully offscreen. Removed dead duplicate helpers.

### Fork-side resync work (+1)

- **Database renumbering**: upstream's v8 (the `run_logs(timestamp)` and `edit_history(entityType,
  entityId)` indexes) is renumbered onto the fork chain as **migration 19→20** — same scheme as the
  previous resync (the fork chain occupies 5..17; upstream's 6/7/8 land as 18/19/20). Schema
  `20.json` exported; an installed device migrates in place by just adding the two indexes.
- **Engine fusion**: upstream's enter/exit job-slot split is merged INTO the fork's per-invocation
  event-snapshot dispatch (+106) rather than replacing it — `dispatchTask` now carries both
  `eventVars` and `isExit`, exit tasks run on the collision-free `-profileId` slot without consuming
  the cooldown, and the QUEUED enqueue/drain decision sits under one lock while each queued run still
  carries its own `%NOTIF_*` snapshot (notification bursts keep their per-event values).
- **Adopted from upstream into fork-owned files**: transactional `updateTask`/`updateProfile`
  (the fork's task data-loss guard, write tracing, and icon-file cleanup are retained; upstream's
  corrupt-record-overwrite throw is deliberately NOT adopted — corrupt rows keep surfacing via the
  decode-issues banner instead of hard-blocking every save), honest `tile.set` failure + an
  Unsupported capability pill (nothing in the workspace uses it), real success/failure feedback on
  variable delete, the profile editor refusing to save a dangling enter-task binding, and the new
  editor fields — ping (timeout, result variable), download (timeout, size limit), sound.play
  (volume), media.mute (stream).
- **Kept fork-side where upstream diverged**: the ThemePrefs-driven `OpenTaskerTheme` (upstream's new
  Locale-plugin theme code re-pointed at it), the rewritten scene library and the removed Diagnostics
  destination, plain-string action metadata/capabilities (upstream moved to string resources), and
  name-first task resolution in profile dispatch.
- **Repairs**: restored the `plural` helper in `ActiveAutomationLists` that upstream's dead-code
  sweep deleted out from under the fork's still-live call sites.
- **Verified no-ops for the fork**: the new scene-overlay clamp applies only to drag gestures —
  programmatically edge-placed fork scenes (電池線, 通知明滅枠, the 音楽 buttons) are unaffected.
  `BUILD_NUMBER` reset for the 0.2.76 line (versionCode 780001).

## 0.2.75+203 — 2026-07-19

The workspace-health release: the app now tells you — truthfully, live, and from the top level — which
tasks cannot run and why, instead of hiding a permanently-wrong "Unsupported" badge inside a task card
while the task silently failed in 0 ms. Plus overlay quality-of-life for the 音楽端灯 buttons and a
%variable cache-coherence fix.

### Workspace health marks & truthful capability badges (+201..+203)

- **`wake` un-broken.** Upstream capabilities-mapped `wake` through its "elevated power backend" —
  which upstream never ships (`hasPrivilegedTransport()` is hardcoded `false`), so the action was
  *permanently* Unsupported, and the task pre-flight **hard-failed any task containing a wake at
  0 ms** (the セキュアカメラ / Freeze-bubble wakes). The fork's real `WakeAction` runs
  `input keyevent 224` through ShizukuShell — so the capability is now a plain Shizuku-gated one,
  exactly like `shell.run`. (`reboot`/`lock` stay Unsupported: their upstream implementations are
  stubs that always fail.)
- **Live action pill.** The capability pill on an action row now reflects reality: **hidden** when
  the requirement is actually met (a standing "Needs setup" on a working action was a lie), **red +
  what's missing** ("Needs setup — Shizuku not installed") when it isn't — and **tapping it
  deep-links** to the settings screen / app that grants the requirement. Shizuku is verified
  **binder-up + access-granted** (new `CapabilityState.isMetLive`), not upstream's
  "manager app is installed". Everything re-evaluates on every app resume.
- **Red ❗ propagation.** A task that cannot run right now — an Unsupported action, or a blocking
  permission that is live-unmet (the exact pre-flight/0 ms condition) — gets a red ❗ on its **task
  row**, on its **project filter chip** (All/Unfiled included), and on the **Tasks icon in the bottom
  nav bar**. **Profiles inherit** the mark from the task they run (enter *and* exit task, resolved
  name-first with id fallback exactly like the engine) → profile rows, Profiles-tab chips, and the
  **Profiles nav icon**. All startup breakage is visible from the top level.
- **Setup tab: Task health card.** Setup now opens with a health card driven by the *same* checks as
  the marks — red, listing each blocked task and exactly what it's missing, with a "Show in Tasks"
  jump; a green "all tasks can run" one-liner otherwise. Marks and Setup can no longer disagree.
- **Setup contradictions fixed.** The "Shizuku power mode" card used to show a **green check** while
  its body said *"disabled by the persisted kill switch … blocked until the backend is implemented"*.
  Replaced by a real **Shizuku** card: green only when Shizuku is running *and* granted; distinct
  states for not-installed / installed-but-not-running / running-but-not-granted — the last with a
  **one-tap Grant** that pops Shizuku's own permission dialog. The **Termux script bridge** card had
  the same disease (green on mere installation, body claiming the feature is unimplemented — it is
  implemented in this fork): it now green-checks only when dispatch is really ready (installed +
  ≥ 0.109 + RUN_COMMAND granted) and offers a **direct RUN_COMMAND runtime-permission request**.

### Overlay QoL trio (+198..+200)

- **`scene.show` numeric `vAlign`** (0..1): positions the scene's vertical **center** at that
  fraction of the screen height, proportionally correct across fold states — `%Ongaku_Btny` now
  drives the 音楽 良/削除 buttons' height as one knob.
- **`keepScreenOn` arg** on `scene.show`: the overlay holds `FLAG_KEEP_SCREEN_ON` while shown —
  EMUI let the screen time out over the player's own keep-awake flag whenever an overlay sat on top.
- **Gradle configuration cache** enabled — `buildFork` made CC-safe (project values captured at
  configuration time); warm re-runs configure in ~0.6 s.

### %variable cache coherence (+196..+197)

- **`PersistentGlobalScope.refreshFromDb()`** re-warms the %var cache after a bundle import and
  after `DELETE_ITEMS` variable deletions — direct DAO writes had made imported variables invisible
  to scene expansion until a process restart (the 音楽端灯 fade knobs rendered as tiny black
  fallbacks).
- **BUTTON scene-element `textColor`** is now `v()`-expanded live like every other element, so
  `%Ongaku_Btncolor` drives the 良/削除 fade continuously.


## 0.2.75+195 — 2026-07-16

The 白い熊 音楽 migration release: the `音楽端灯` project moves from PowerAmp to the 白い熊 音楽 sister
app, the audio-reactive meteors move natively INTO that app, and the fork rebases onto 38 new upstream
commits (see the next section for everything that merge brought in).

### 音楽端灯 → 白い熊 音楽 (shiroikuma.ongaku)
- **Player contract**: the workspace now listens to `shiroikuma.ongaku.STATUS_CHANGED` /
  `TRACK_CHANGED` broadcasts (extras: `paused`, `path`, `title`, `artist`, `favorite` → `%INTENT_*`
  variables) and drives the player through its token-gated `AutomationActivity`
  (`op` + `token`: `TOGGLE_FAVORITE`, `DELETE_CURRENT`, `PLAY_PLAYLIST` with `playlist` + `track`,
  transport ops). PowerAmp support was removed entirely — tasks, profiles, scenes and 28 tuning
  variables — not kept as legacy.
- **良 (favorite) button**: toggles the current track's favorite in the player; flashes the coming
  state; self-corrects from the re-broadcast.
- **削除 (delete) button**: now shows a **confirmation dialog** (song title + artist + human path;
  削除 / やめる) before firing — and the overlay buttons **hide instantly** when the dialog opens
  (they float above dialogs; previously they lingered 2–3 s over it). Deletion happens inside the
  player (skip → SAF delete → library row) instead of the old `NEXT` + raw `shell rm`.
- **Button scenes tightened to 220×220 dp** — the old 300 dp-tall windows had an invisible tappable
  band below the glyph that sat exactly over the player's pause button on the folded panel.
- **Play Tenet / Play Lifting**: rewired to open the player and start the named playlist —
  `Play Tenet` starts at the track "Freeport" via the `track` extra.

### Meteors moved natively into 白い熊 音楽 — stack removed here (+193)
- The audio-reactive edge meteors now render **inside the player**, beat-locked from its own decoder
  tap — sample-accurate beats, working under Android Auto / Bluetooth offload, alive exactly while
  music plays. The full renderer + beat-grid spec (all tuned values) was handed off to that repo.
- Removed from this app: `MusicPulseSource` (the output-mix `Visualizer` beat source — **no
  Visualizer remains, so audio offload is never blocked by this app**), the `EdgeMeteors` GPU
  renderer, the `OngakuPulse` WebView JS bridge (+ its R8 keep rules), and the `music.viz.test`
  diagnostic action. `SceneElementType.METEOR` survives as a decode tombstone so archived exports
  still restore (such an element renders nothing).
- The short-lived **Android Auto silence fallback** (+191: `Bridge.silentMs()`, meteors falling back
  to the non-reactive animation when A2DP-offload kept the output mix silent) shipped and was then
  superseded by the native move within the same release window.

### DELETE_ITEMS bridge action (+192)
- `WorkspaceTransferReceiver` gains `shiroikuma.jiyusagyoban.action.DELETE_ITEMS`: headless deletion
  of named workspace items over adb — a JSON manifest (`projectName` + `tasks` / `profiles` /
  `scenes` / `variables` name lists), resolved by (project, name). A shown scene is hidden first,
  item notes are cleaned up, and variables are swept from both the project and super buckets.
  Bundle import can only add/overwrite; this completes the headless dev cycle with removal.

### App picker overhaul (+194, +195)
- The multi-select app picker (Make Launcher Tasks, app-multiselect fields) is **near-fullscreen**
  (97% × 94% — still a dialog, not a page).
- Each tile shows the **package id under the label** — and since search always matched ids as well
  as names, id-only hits are finally self-explanatory. The search hint says so.
- **Icons 72 dp** (50% bigger), re-rasterized at true pixel size; the grid's cell width tracks the
  icon size.
- A ⚙ panel exposes **persistent sizing knobs**: icon dp (32–160), label sp (7–28, default 14,
  **bold** by default with a Bold toggle), id sp (6–20), and **Pad↕ / Pad↔** grid + tile padding
  (0–32 dp; vertical default tightened 12 → 4 dp).

### Upstream resync (0.2.75/77, d4a99f5 — 38 commits)
- `custom` was flattened and rebased onto the new upstream tip; every fork customization survived.
  Fork-critical calls made during the merge: upstream's two new DB migrations renumbered onto the
  fork chain (17→18 `variables.isSecret`, 18→19 `profiles.requiresRiskAcknowledgement`, final
  version 19); upstream's ASCII-only variable-name policy NOT adopted in the store (it would have
  silently killed Japanese-named variables); upstream's secret-variable name-pattern backfill
  dropped (it would have irreversibly encrypted working `Pkey_*` globals); all ~60 fork action ids
  registered in upstream's new sensitivity catalog so its fail-closed "unknown action" gate never
  blocks fork tasks; the fork's name-first bundle format, scene pipeline, engine doze-hardening and
  battery `EXTRA_PLUGGED` semantics kept over upstream's variants.
- Everything upstream added in that span — the text/regex, date-time and structured-data action
  packs, the full `http.request` action, off-main-thread task execution, live profile
  reconciliation, the token-gated Locale receiver, encrypted secret variables, engine diagnostics,
  fail-closed corrupt-payload storage and the rest — is itemized in the next section.

## Upstream unreleased work merged on the 0.2.75/77 resync (2026-07-15)

- **Diagnostics**: added a secondary Diagnostics destination with live engine heartbeat, active foreground-service types, app-standby bucket, exact-alarm delivery, last matcher failure, WorkManager watchdog stop reason, bounded process logs, and redacted crash previews. Shared diagnostic reports now include that health snapshot, up to 100 ring-buffer entries, and bounded crash excerpts; Authorization/Bearer credentials are redacted in addition to existing secret patterns.
- **Background reliability**: time/day contexts now consume AlarmManager wake pulses in addition to an aligned in-process minute clock, so a Doze wake reaches the matcher instead of only producing a log line. Inexact fallback alarms use `setAndAllowWhileIdle`; a persisted service heartbeat and 15-minute WorkManager watchdog re-arm dropped ticks, and foreground-service timeout leaves a recovery alarm armed before shutdown.
- **Variable reliability**: global write-back now compares each run against its hydrated snapshot under a process-wide mutation coordinator and publishes accepted rows as one Room batch. Concurrent runs merge disjoint globals without loss; stale same-global writers preserve the first committed value and add an explicit conflict note to the run log instead of silently clobbering it.
- **Variables**: unified variable-name normalization across runtime writes, `var.persist`, the Variable vault, durable storage, and Tasker XML imports. Any uppercase letter now consistently identifies a global; all-lowercase names stay task-local, explicit lowercase persistence targets are promoted instead of silently disappearing, invalid targets fail visibly, and root-local event values cannot leak into durable snapshots.
- **Networking**: replaced the split HTTP GET/POST editor actions with one cancellable `http.request` transport on OkHttp 5.4.0. It supports GET/HEAD/POST/PUT/PATCH/DELETE/OPTIONS, bounded structured query/header/auth input, inline or file bodies, status/header/body variables, atomic response files, per-stage timeouts, and explicit no-redirect/same-origin redirect policy. TLS bypasses and cross-origin redirects fail closed, cleartext remains private-LAN-only, header traces redact credentials, and stored GET/POST IDs remain hidden compatibility aliases.
- **Release/docs**: expanded the release-truth contract from README-only checks to source-derived capability and version checks across architecture, dependency, F-Droid, scenes, visual flow, Shizuku, Termux, and Locale documentation. The gate excludes explicitly historical dependency logs and includes a deterministic stale-document failure example.
- **Backup reliability**: encrypted `.otbackup` exports now use chunked format v2, authenticating each bounded 64 KiB frame plus an explicit terminal frame before validated restore staging is atomically published; v1 backups remain restorable. Wrong passphrases, corruption, truncation, cancellation, write failures, and interrupted staging clean temporary plaintext without replacing an existing pending restore, while startup restore keeps its pending journal through same-directory atomic database replacement.
- **Battery/reliability**: production Wi-Fi, connectivity, app-usage, shake, camera/mic, package, and Bluetooth context monitors now start only while an enabled profile depends on them and stop after the final dependent profile is disabled or deleted. Profile edits reconcile reference counts without duplicate registrations, and an explicit subscription barrier prevents a newly activated pulse source from firing before its matcher is listening. Camera/mic AppOps pulses are now also wired into event-context matching.
- **Security**: every built-in action now has an explicit data-access, external-transmission, device-control, destructive, or local-only classification. Bundle schema v2 carries a computed task/profile power manifest and flags potential data-to-external chains; unknown actions fail before import or task side effects. Imported profiles persist a review-required state, stay outside the engine registry, and require an in-app acknowledgement before their first enable.
- **Security**: global variables can now be explicitly stored as Android Keystore-backed AES-256-GCM secrets. Secret provenance survives legacy/template expansion and derived writes, redacts nonsensitive argument fields, action logs, traces, and failures, and keeps values out of ordinary OpenTasker/Tasker exports. Cross-device or key-loss restores fail closed with a deliberate re-entry flow.
- **Maintainability**: split the scene library's list/cards, interactive canvas, element dialogs, and overlay controls into focused Compose modules; the public screen is now a 160-line coordinator protected by source-boundary, localization, accessibility, and scene behavior tests.
- **Security**: Termux scripts now require a Setup-managed SHA-256 allowlist and a matching Termux-side preflight hash before every run. The app declares and requests `RUN_COMMAND`, requires Termux 0.109+ result support, receives results through a non-exported one-shot callback, bounds arguments/stdin/timeouts/stdout/stderr/pending commands/rate-limit state, redacts captured content from logs, and can map stdout, stderr, exit code, and original lengths to variables.
- **Data safety**: completed the fail-closed stored-payload boundary across manual, widget, notification, external-intent, export, inspector, and widget-configuration paths; corrupt rows stay untouched for database recovery and skipped runs now record the reason. Edit-history pruning is also entity-scoped, so trimming one task can no longer delete another task, profile, or scene history.
- **Scenes**: overlay rendering now uses the editor's authored scene projection and exact element bounds, supports overlapping elements and bounded local-image decoding from persistable content URIs, and reads both legacy slider `progress` and current `value` deterministically.
- **Reliability**: notification action buttons now bind to immutable task IDs through a task picker. Renames preserve bindings, deleted tasks fail visibly, and legacy name bindings migrate only when the name is unique; duplicates never select an arbitrary task.
- **Scenes**: multi-selected elements now move as one rigid, edge-clamped mutation with one transactional undo snapshot; resize gestures use independent horizontal and vertical canvas scales and stay within scene bounds.
- **Onboarding**: first-run template onboarding now completes only after an explicit skip or successful install and resumes after dismissal or recreation. Runtime permission results update Setup immediately, repeated denial routes to app settings, and grant/revocation resets recovery state.
- **Accessibility**: scene overlays now use a 48dp close target, expose screen-reader move actions, and retain a proper touch click path. Profile switches, task/profile actions, nested action/context controls, run-log filters, and expression details now expose specific names and authored state without duplicate decorative icon announcements.
- **Platform**: Android 17 audio hardening is now eligibility-aware instead of disabling every audio action. Visible task launches and while-in-use-eligible automation services attempt sound, TTS, volume, ringer, mute, and media-key operations; boot/background runs fail before side effects with recovery guidance, while exact-alarm access is honored only for alarm-stream changes.
- **Security**: Shizuku permission can no longer promote elevated capabilities or route commands through an ordinary app-UID `ProcessBuilder`. The kill switch is persisted and defaults on, Setup distinguishes stopped/permission/unavailable/disabled states, and every elevated action remains `Unsupported` until a privileged user-service transport exists.
- **Security**: OpenTasker JSON and Tasker XML imports now enforce shared entity/action/context/scene/string budgets, plus streaming token/node and nesting preflights before model or DOM allocation. Named violations fail before the Room transaction.
- **Release**: added one local quality/release gate covering blocking lint, the JVM test floor, Room schema drift, Android-test compilation, resolved dependency/repository/checksum policy, a CycloneDX SBOM with OSV advisory results, configuration-cache reuse, and Play/F-Droid release assemblies. Enabling permission lint also caught and fixed the missing manifest permission for the shipped vibrate action.
- **i18n**: moved action/context catalogs, setup and backup copy, capability diagnostics, widget plurals, and scene-overlay labels to Android resources; seeded Spanish setup translations, enabled `en-XA`/`ar-XB` debug pseudolocales, and expanded localization guards.
- **Reliability**: Wake-on-LAN now rejects MAC addresses with mixed `:`/`-` separators (e.g. `AA:BB-CC:...`); a consistent separator is required.
- **Actions**: added a text/regex action pack: **Match Text** (`text.match`, captures become an array), **Replace Text** (`text.replace`, `$1` group refs), **Split Text** (`text.split`, literal or regex), **Join Text** (`text.join`), and **Substring** (`text.substring`). Regex uses the linear-time RE2 engine with bounded pattern/input sizes, so patterns can't hang the runner.
- **Actions**: added date-time actions: **Format Date/Time** (`datetime.format`), **Parse Date/Time** (`datetime.parse`), and **Add to Date/Time** (`datetime.add`). Convert between epoch milliseconds and formatted strings with optional time zones, and do calendar-aware date arithmetic (seconds through years), all deterministic and offline. Fixed units are exact zone-independent deltas; months/years honor calendar length.
- **Actions**: added a **Read Data** action (`data.read`) that parses JSON, CSV, or XML into variables entirely on-device: ideal for turning HTTP responses and file contents into usable automation data. Supports JSON path selectors (`items[0].name`), CSV column/cell selection, and XML element paths (`root/item/name`), sets an array plus a `%var_count`, is size-bounded, hardened against XML external entities, and fails closed on malformed input or an unresolved selector.
- **Security**: the external-automation broadcast target now bounds the number of supplied variable extras (64) in addition to the existing per-value length cap, name validation, and signature permission.
- **Interoperability**: OpenTasker bundle import now tolerates hand-edited JSON: `//` comments, trailing commas, and case-insensitive enum values decode cleanly, while unknown keys and oversized bundles are still rejected. Export output is unchanged.
- **Reliability**: task execution now runs off the main thread. Every run path (manual, profile trigger, widget/shortcut, notification action, Locale/external) executes actions on `Dispatchers.IO`, and the automation service's matching/dispatch runs on `Dispatchers.Default`. Previously blocking actions (HTTP GET/POST, download, ping, Wake-on-LAN, file I/O) launched from the main thread threw `NetworkOnMainThreadException` and failed silently. Debug builds now install StrictMode to flag any accidental main-thread disk/network I/O.
- **Privacy**: SMS recipient numbers are now masked in run logs (e.g. `***6789`) instead of stored in full: run-log redaction does not otherwise scrub phone numbers.
- **Reliability**: hardened smaller action/import edge cases: the Termux script action no longer passes a spurious empty argument when `arguments` is blank or double-spaced; `file.list` reports a clean "invalid file name pattern" failure instead of leaking a raw Java exception for a bad glob; and OpenTasker bundle import no longer counts updated variables as newly inserted.
- **Reliability**: hardened the variable engine. A `var.set` targeting a huge array index (e.g. `%X[2000000000]`, reachable from an imported/shared profile) no longer tries to grow a multi-billion-entry list: out-of-range writes fail closed. Array storage now evicts the genuinely least-recently-used array at its cap instead of an arbitrary one, and is synchronized for concurrent tasks. Ternary conditions whose test contains parentheses (e.g. `(%A(+1) > 5) ? a : b`) are now parsed correctly instead of silently falling through.
- **Reliability**: event/notification text matching with `regex=true` now uses the linear-time RE2 engine (as variable regex already does) instead of the JDK backtracking engine, so a pathological user pattern can no longer hang the matcher on an incoming event.
- **Correctness**: battery-level triggers now normalize `EXTRA_LEVEL` against `EXTRA_SCALE`. On devices that report a non-100 scale (some report 255), `battery_level` thresholds previously never/always matched.
- **Security**: the exported Locale fire receiver now requires a revocable execution grant. Any app could previously broadcast a chosen task id to the receiver and have OpenTasker run it. Configuring the plugin now issues a high-entropy token bound to the selected task; the receiver dispatches only when the incoming bundle carries a token that is still stored and bound to that exact task, so forged, missing, mutated, revoked, and deleted-task grants are rejected without dispatch. Grants are revoked automatically when their task is deleted.
- **Networking**: cleartext HTTP to LAN/private hosts now actually works. The network-security config previously listed private ranges as `<domain>` hostnames (Android has no CIDR support there), which silently blocked every literal LAN IP. Cleartext is now gated solely by the runtime policy: HTTPS stays the default, `allow_http` is an explicit opt-in, and any host not resolving to a loopback/link-local/site-local/IPv6-ULA address is rejected before a connection opens. IPv6 Unique Local Addresses (`fc00::/7`), previously misclassified as public, are now recognized.
- **Variables**: global (`%UPPERCASE`) variables and `var.persist` values are now genuinely durable. Every execution path (manual run, profile trigger, widget/shortcut, notification action, Locale/external intent) hydrates persisted globals before running and commits any globals changed during the run to the database before reporting success, so they survive across runs and process restarts. Local (lowercase) variables still never escape their invocation, and the Variables vault now reflects real global state.
- **Reliability**: the running automation engine now reconciles itself from the profiles table. Creating, editing, enabling, disabling, or deleting a profile rebuilds matchers and plugin subscriptions live, without needing a service restart, while leaving any in-flight task run untouched. Purely cosmetic edits (name, group) no longer thrash the engine.
- **Data safety**: corrupt stored automation payloads now fail closed. Task, profile, and scene rows whose JSON no longer decodes are surfaced with the exact record and field, cannot be executed (profiles skip them with a run-log note and `task.run` refuses corrupt sub-tasks), and cannot be overwritten by the normal editors (the raw bytes are preserved for undo/backup recovery). Scene edits now also snapshot to edit history, and stored payloads decode through a shared codec that tolerates unknown additive fields.
- **Release**: refreshed the draft F-Droid metadata pin and local fdroidserver lint/build evidence for `0.2.75`/`77`.
- **Release**: added the Kotlin/Gradle dependency verification hashes needed by clean fdroidserver source checkouts.
- **Reliability**: hardened database backup creation so local backups wait for a complete WAL checkpoint, publish only schema-validated copies, clean up failed temporary files, and keep backup UI state from getting stuck after failures.
- **Testing**: added Compose instrumentation coverage for setup onboarding, task/profile editor validation, action/context required-field validation, scene creation, and incompatible import review states.
- **Accessibility**: added repeatable source gates for setup, profile/task editors, action/context editors, scenes, destructive dialogs, and run-log states; converted remaining app-shell and setup semantic labels to string resources.
- **i18n**: completed the core active automation, editor, flow, scene, and premium-state string-resource extraction pass; added a JVM source guard for hardcoded Compose strings and valid Weblate locale targets.
- **Reliability**: routed remaining direct platform log calls through `AppLogger` and added a source-level regression guard so `android.util.Log` stays isolated to the logging wrapper.
- **Maintainability**: finished the active-automation shell split into owned view-model, list, editor, action, and context modules while keeping `ActiveAutomationUi.kt` under 1,500 lines.
- **Release**: synced draft F-Droid metadata and the PowerShell release verifier with the current `0.2.75`/`77` Gradle release contract.
- **Docs**: added a release-truth contract test so README release values and shipped-feature claims stay aligned with Gradle metadata and current backend docs.

## v0.2.75 - 2026-06-19

Scene editor finishing pass and visual flow editor authoring.

- **Feature**: scene overlay launch via `SYSTEM_ALERT_WINDOW`: each scene card shows a "Show" button (when overlay permission is granted) that displays the scene as a draggable floating window with dark-themed element views and tap-to-run-task bindings.
- **Feature**: scene element multi-select: drag-starting an element selects it (highlighted border); when multiple elements are selected, dragging one applies the delta to all selected elements as a group.
- **Feature**: alignment guides on scene canvas: elements snap to canvas edges, center lines, and other element edges/centers during drag. Dashed guide lines render during the gesture with a 6dp threshold.
- **Feature**: flow canvas pinch-zoom (0.5x-2.5x) and pan gestures for the lane overview.
- **Feature**: flow edge routing: vertical connectors between lanes and horizontal connectors between nodes drawn as Canvas lines with endpoint dots.
- **Feature**: branch and subflow markers: action nodes with sub-task references show a Subflow pill; conditional actions show a Branch pill with the if-condition text.

## v0.2.74 - 2026-06-19

i18n bootstrap, engine v3, dependency upgrade, encrypted backup, Shizuku/Termux backends, and Locale interop.

- **i18n**: expanded `strings.xml` from 49 to 170+ string resources covering all major UI surfaces. Converted ImportReviewDialogs, VariablesScreen, RunLogScreenContent, ContextInspectorScreen, and SceneLibraryScreen to use `stringResource()`. Created locale skeleton directories for 13 languages. Added contributor translation workflow docs to README.
- **Feature**: `var.set` now supports dotted and bracketed path syntax (`config.theme`, `items[0]`, `Data.user.profile.name`) for nested JSON writes via `VariableStore.setAtPath()`. Array indices auto-grow with empty-string padding.
- **Feature**: Run-Log expression traces now render in an expandable debugger surface with per-expression arg name, scope source, monospace expression→value mapping, and warning highlights.
- **Feature**: encrypted database backup/restore using AES-256-GCM with PBKDF2-derived keys (600k iterations). `.otbackup` file format with 4-byte magic, salt, IV, and authenticated ciphertext.
- **Feature**: Shizuku elevated backend with real API 13.1.5 integration. Checks Shizuku service state (ping, permission), exposes Ready/PermissionNeeded/Disabled/ManagerInstalled states. ShizukuShellRunner validates commands against a strict allowlist. Kill-switch toggle. ActionCapabilities dynamically promotes elevated actions when Shizuku is active.
- **Feature**: Termux RUN_COMMAND dispatch with executable path, arguments, working directory, and background execution. SHA-256 script hash pinning for allowlist verification. 1-second per-script frequency cap. Output-to-variable mapping via capture prefix.
- **Feature**: Tasker XML export for the mappable action subset (notify, wait, log, var.set). Exports Time, Day, Application, State, and Event contexts. Reports skipped actions and unmappable contexts.
- **Feature**: Locale plugin target bridge: OpenTasker now appears as a Locale-compatible setting plugin for Tasker/MacroDroid. Edit activity shows task picker; fire receiver dispatches tasks through the existing automation pipeline.
- **Feature**: scene element resize handles on the canvas preview. Drag the bottom-right handle to resize elements within scene bounds.
- **Dependencies**: upgraded Compose BOM from 2026.04.01 to 2026.05.00 with updated dependency verification checksums.
- **Style**: adopted DesignSystem spacing and radius tokens across 5 major UI screen files.

## v0.2.73 - 2026-06-17

Hardening, test coverage, and expression engine improvements.

- **Security**: applied Android 17+ `ACCESS_LOCAL_NETWORK` permission guard to Ping and Wake-on-LAN actions; all LAN socket actions now enforce the same gate.
- **Security**: extended the Android 17+ local-network guard to HTTPS requests targeting private, loopback, or link-local hosts so URL-backed LAN actions cannot bypass Setup permission state.
- **Reliability**: added Room schema v5 drift gate: CI now fails if any schema version file is missing; added migration tests for 2→3, 4→5, and full 1→5 path.
- **Supply chain**: enabled Gradle dependency verification with SHA-256 checksums for all resolved artifacts.
- **Feature**: added `var.persist` action to promote local variables to global scope across task invocations.
- **Testing**: broadened action guard coverage for file, settings, app, and notification-channel operations; expanded retention policy boundary tests.
- **i18n**: centralized common UI strings (navigation, dialogs, setup, empty states) in `strings.xml`.
- **Docs**: updated Setup permission copy to list all guarded network actions.
- **Safety**: `AutomationService.onDestroy()` now snapshots job collections before cancelling to prevent `ConcurrentModificationException` during service teardown.
- **Safety**: `reloadProfiles()` cleans up stale queued tasks for deleted/disabled profiles, preventing memory accumulation.
- **Safety**: `ArrayStore` now caps at 500 entries to prevent unbounded growth from `%var(split:...)` operations within a single task run.
- **Safety**: `OpenTaskerBundleCodec.decode()` now rejects JSON payloads larger than 16 MB to prevent OOM from malicious imports.
- **Safety**: capped `file.write` and `file.append` payloads at the existing 1 MB file-action boundary and fail before creating or expanding files beyond that limit.
- **Safety**: bounded imported database restore staging to 100 MB and remove temporary files if the import stream fails or exceeds the limit.
- **Safety**: `WiFiNetworkMonitor` and `ConnectivityMonitor` handle null `ConnectivityManager` gracefully instead of crashing on devices where the system service is unavailable.
- **Reliability**: serialized persisted Location dwell-state read/modify/write operations so concurrent matchers cannot lose inside-since updates.
- **Reliability**: cleaned up LocationManager listener registration on provider-set changes and partial registration failures to avoid duplicate callback chains.
- **Safety**: surfaced corrupted profile/task JSON as visible UI warnings while keeping safe fallback domain objects.
- **Safety**: hardened database backup validation with current schema-shape checks, required-table row-count reads, and a consumed WAL checkpoint before copy.
- **Maintainability**: split run-log rendering and import-review dialogs out of `ActiveAutomationUi.kt`, with source tests guarding the screen ownership boundary.
- **Reliability**: made `flow.wait`, `vibrate`, and `screen.timeout` fail clearly on missing, malformed, or out-of-range durations instead of silently defaulting or clamping.
- **Fix**: implemented deterministic `file.list` filename glob filtering and added the missing action editor field for `pattern`.
- **Security**: tightened import validation by rejecting oversized/DOCTYPE Tasker XML before parsing and blocking OpenTasker bundles with duplicate task IDs or variable names.
- **UX**: bounded long Tasker/OpenTasker import review dialogs so warnings and mapped-action lists stay scrollable on compact screens.
- **Reliability**: replaced API 33-only service receiver registration with AndroidX compatibility calls and gated camera/mic active watchers to Android 11+ APIs.
- **Safety**: made downloads write to a temporary file and replace the destination only after a complete bounded copy succeeds.
- **Performance**: reduced scene-canvas drag recomposition overhead by using primitive float state and lambda offsets.
- **UX**: polished first-run onboarding, labeled create actions, the widget task picker, and the home-screen widget treatment so setup and secondary flows feel more guided and intentional.
- **Reliability**: made widget and launcher-shortcut task runs close with clear feedback even when task execution throws, avoiding stranded translucent runner activities.
- **Reliability**: guaranteed external automation broadcast pending-results finish even if ordered-result publication fails.
- **Cleanup**: removed duplicate `ArrayStore.joinWith` method (identical to `join`).

## v0.2.72 - 2026-06-16

Setup and secondary-state polish pass.

- **Setup**: replaced the theme button grid with an accessible radio-style selector that exposes selected/not-selected state and avoids no-op selected buttons.
- **Backup**: tightened backup/restore copy, added a calm state banner, and changed secondary backup actions into compact side-by-side controls so the card scans better on compact screens.
- **Permissions**: normalized setup action button shape for a more consistent control language.
- **Flow/Scenes/Inspector**: upgraded sparse empty states into framed, explanatory surfaces with status cues and clearer next-step copy.
- **Docs**: bumped app metadata and README/roadmap state for v0.2.72.

## v0.2.71 - 2026-06-16

Premium UX polish pass.

- **Navigation**: promoted Run Log into the primary bottom navigation, clarified destination labels, and tightened selected-state geometry for more stable compact-screen behavior.
- **Theme**: synced the navigation bar color with the AMOLED/light/high-contrast theme selection so edge-to-edge chrome feels intentional.
- **Profiles/Tasks**: made status and secondary action rows horizontally safe on compact screens, added filtered no-match notices, and kept long mode/group/collision labels from crowding primary content.
- **Run Log**: moved outcome and duration chips below the run header so diagnostics keep readable width with long task names and trace detail.
- **Variables**: upgraded the Variables tab into a summary-driven variable vault with metrics, clear search, polished empty states, consistent cards, and explicit sensitive-value masking labels.
- **Design system**: added reusable screen spacing and opacity tokens to reduce hardcoded visual decisions across Compose surfaces.

## v0.2.69 - 2026-06-16

Locale condition plugin context UX (N7).

- **Feature**: added `ContextType.PLUGIN` for Locale/Tasker condition plugins as first-class profile context predicates; users can pick a condition plugin, configure it, and have profiles activate/deactivate based on the plugin's satisfied/unsatisfied state.
- **Feature**: added `LocalePluginConditionContextSource` that polls subscribed condition plugins every 30 seconds with last-known-state caching through the existing `LocalePluginConditionStateCache`.
- **Feature**: added Plugin context row in the context picker with package, config JSON, description, and timeout fields.
- **Feature**: Context Inspector shows plugin condition source health, config summary (package + blurb), and match state.
- **Engine**: `AutomationService` registers plugin subscriptions when enabled profiles are loaded and clears them on destroy.
- **Tests**: added evaluator tests for plugin matching, package/bundle validation, inversion, and inspector config summary.

## v0.2.68 - 2026-06-16

Safety and correctness patch.

- **Safety**: replaced legacy Java/Kotlin regex worker threads in variable `%regex` and `%replace` operators with RE2/J linear-time matching, eliminating leaked `regex-eval` threads from pathological user-authored patterns.
- **Safety**: unsupported advanced regex syntax now fails closed for variable regex operations instead of attempting cancellable backtracking.
- **Correctness**: fixed `torch.set` toggle semantics by reading the current torch state through `CameraManager.TorchCallback`; if Android cannot report the state, toggle now fails honestly and tells users to use explicit `on`/`off`.
- **Correctness**: torch actions now select a camera that actually reports flash availability instead of using the first camera id.

## v0.2.67 - 2026-06-15

Deep engineering, security, and UX audit pass.

- **Thread safety**: made `ArrayStore` concurrent-safe with `ConcurrentHashMap` to prevent `ConcurrentModificationException` when tasks run in parallel automation mode.
- **Thread safety**: upgraded `VariableStore` local scope maps to `ConcurrentHashMap` to prevent race conditions between concurrent coroutines reading/writing the same scope.
- **Thread safety**: marked `WiFiNetworkMonitor.lastState` and `ConnectivityMonitor.lastState` as `@Volatile` since `NetworkCallback` methods fire on binder threads.
- **Thread safety**: marked `CameraMicContextEvents` camera/mic callback fields as `@Volatile` to prevent races between `start()` and `stop()` on different threads.
- **Resource leak**: added `CameraMicContextEvents.stop()` call in `AutomationService.onDestroy()` to unregister `AppOpsManager` watchers that were previously leaked.
- **Data corruption**: fixed HTTP response `readBounded` to collect bytes into `ByteArrayOutputStream` before UTF-8 decode, preventing multi-byte character corruption when a character straddles an 8KB read boundary.
- **Correctness**: fixed `BrightnessAction` auto mode to set `SCREEN_BRIGHTNESS_MODE` to automatic instead of writing `-1` to the brightness value. Manual brightness values now explicitly set the mode to manual first.
- **Correctness**: fixed `ScreenTimeoutAction` to clamp the timeout value to 0 to 30 minutes, preventing `Long`-to-`Int` truncation on large values.
- **Correctness**: fixed `SunEventCalculator` DST offset to use the offset at the approximate event time instead of noon, preventing sunrise/sunset times from being off by 1 hour on DST transition days.
- **Correctness**: seeded `battery_level` and `charging` in `StateContextSourceImpl.seedInitialState()` from the sticky `ACTION_BATTERY_CHANGED` broadcast so battery-based profile conditions evaluate correctly immediately after service start.
- **Crash fix**: `FlowGraphCard` now uses `firstOrNull()` instead of `first()` for the profile node, preventing `NoSuchElementException` if graph data is corrupted.
- **Crash fix**: TTS `SayAction` now guards continuation resume with `AtomicBoolean` to prevent double-resume if TTS callbacks race.
- **Safety**: capped vibration duration to 10 seconds to prevent extended uncontrolled vibration.
- **Safety**: capped queued task depth per profile to 50 in QUEUED automation mode, preventing unbounded memory growth from rapid triggers.
- **Safety**: changed database backup WAL checkpoint from `FULL` to `TRUNCATE` for safer backup consistency.
- **Safety**: fixed notification button `PendingIntent` request codes to use hash-based IDs instead of `notifId * 10 + i`, preventing integer overflow for large notification IDs.
- **Memory**: `ShakeDetector` now uses `applicationContext` to prevent potential `Service`/`Activity` context leak.
- **UX**: fixed `disabledAlpha` modifier to use `Modifier.alpha()` instead of a semi-transparent black overlay, which broke disabled element appearance in light theme.
- **UX**: warning color in scene validation now uses warm amber/peach instead of green (tertiary), which was confusing since green implies success.
- **UX**: added `contentDescription` to navigation bar icons for screen reader accessibility.
- **Design system**: added `Radii.xxl` (18dp) token and `SemanticColor.warningDark`/`warningLight` to the design system. Replaced ~11 hardcoded `RoundedCornerShape(18.dp)` instances across all screens with the design token.

## v0.2.63 - 2026-06-15

Release-polish pass.

- Added IME padding to the main Compose scaffold so focused forms have safer keyboard behavior.
- Reduced bottom-navigation crowding by showing labels only for the selected destination.
- Added confirmation before deleting global variables and preserved variable search/edit/delete dialog state across recreation.
- Made widget task rows explicit button-role targets with minimum row height and long-text ellipsis.
- Added button roles to clickable flow-graph nodes.
- Preserved task/profile/action editor drafts with saveable state across configuration changes.

## v0.2.62 - 2026-06-15

Action editor compatibility and UI polish.

- Aligned dynamic action form metadata with runtime argument keys for brightness, screenshots, file read/write/append/list, and HTTP GET/POST actions.
- Kept legacy saved-action keys working (`level`, `filename`, `variable`, `content`, and `body`) so older automations still prefill and execute correctly after the metadata correction.
- Replaced full-round badge geometry with bounded 8dp corners and removed the unused full-round radius token.
- Changed action/template/context picker lists from fixed heights to adaptive max-height constraints for better small landscape and split-screen behavior.
- Made checkbox action fields full-row switch targets with explicit switch role and on/off state descriptions.
- Added regression coverage for metadata field keys and legacy HTTP POST body handling.

## v0.2.61 - 2026-06-14

Security hardening, platform readiness, and new actions/functions.

- **Target SDK 36**: raised `targetSdk` from 35 to 36 for Android 16 platform compliance.
- **HTTP POST body bound**: POST bodies are now capped at 1 MB and use fixed-length streaming mode before the network connection opens.
- **Regex match timeout**: user-authored regex operations in variable expansion now have a 2-second wall-clock timeout to prevent ReDoS.
- **Network Security Config**: added platform-level scoping that blocks public-host cleartext while permitting LAN/private-range HTTP (forward-compat with Android 17 `usesCleartextTraffic` deprecation).
- **android:allowBackup=false**: explicitly declared for privacy-first posture.
- **Android 17 audio gating**: `sound.play` and `tts.speak` now fail honestly on Android 17+ when background audio requires a media FGS type the engine does not hold; capability registry updated.
- **Hilt shrinker cleanup**: removed stale `Hilt_OpenTaskerApp` and `dagger.hilt.android.HiltAndroidApp` keep rules from proguard-rules.pro.
- **Theme toggle**: added DataStore-backed System/Dark/Light theme preference with a toggle card in the Setup screen; wired into MainActivity and widget config.
- **Wake-on-LAN action** (`wol`): sends a magic packet to wake devices on the local network with MAC validation, configurable broadcast IP/port, and unit tests.
- **Date template function**: added `{{ value | date:'pattern' }}` for epoch-millis formatting with bounded patterns, Locale.ROOT output, and fail-closed rejection of invalid patterns or non-numeric input.
- **Registry-metadata parity test**: bidirectional contract test ensuring every runtime action has UI metadata and vice versa.
- **Action guard tests**: new `ActionGuardsTest` covering POST body cap, URI scheme allowlist, wait duration cap, HTTP policy, ping host validation, missing-argument failures, and WoL packet construction.

## Unreleased

- Fixed State context matching so battery, charging, headphones, and screen facts persist across partial broadcasts instead of replacing one another.
- Added State context aliases and fail-closed numeric predicate handling for malformed thresholds.
- Added `lintDebug` to the normal GitHub Actions build workflow.
- Fixed Event context matching so repeated identical one-shot events can retrigger profiles while level contexts keep activation/deactivation semantics.
- Fixed boot Event context truthfulness by routing manifest boot starts through `AutomationService` into a replay-safe `event=boot_completed` pulse, and removed unsupported SMS-received trigger advertising from the active event source.
- Removed the legacy parallel automation engine, second `automation.db` Room database, legacy Hilt provider module, dead minimal activity, shell-capable legacy action, and dead battery/geofence manifest receivers. Active app, WiFi, and time monitors now publish into core context bridges; rebuilt APKs shrank from 22,321,836 to 21,799,321 bytes (debug) and 2,107,361 to 2,041,684 bytes (release unsigned).
- Added configurable Run Log retention with short, standard, and extended presets. The standard default keeps 30 days or 1,000 entries, prunes on service/UI startup and hourly after inserts, and includes DAO pruning coverage.
- Added Setup-tab database backup and restore controls. Backups checkpoint and export the active Room database through Android's document picker; imported backups are validated, staged for the next startup, applied before Room opens, and roll back to the previous database if restore fails.
- Added Profiles-tab OpenTasker JSON bundle export/import. Exports use Android's document picker, imports preview schema/version/counts/warnings/capability requirements before confirmation, and imported profiles are always disabled for review.
- Added a Play distribution manifest policy gate that omits SMS and phone-state permissions, hides SMS setup, and marks the SMS action unsupported while keeping standard/F-Droid SMS behavior intact.

## v0.2.59 - 2026-05-05

Dependency modernization, visual flow, scene editor, and navigation polish.

- Added typed graph-node targets to the pure automation flow model so profile, context, task, action, and missing-reference nodes can route back to existing editors.
- Made Flow tab nodes selectable and wired them into the current profile/task/action/context edit dialogs, with stale-target feedback if the underlying Room data changes.
- Added first-class conditional action metadata to the flow graph so conditional steps render with `if ...` edge labels and compact conditional markers instead of being hidden inside generic action details.
- Added a compact, horizontally scrollable Flow lane overview for profile/context/enter/exit lanes as the first read-only canvas interaction before drag/drop editing.
- Added deterministic Flow graph accessibility summaries and node labels, then wired them into Compose semantics for screen readers and UI automation.
- Added Flow-tab mutation shortcuts for adding contexts to a graph profile and adding steps to enter/exit task lanes through the existing context and action pickers.
- Added Scene-tab element creation/editing for button, text, slider, and image controls, with tap and long-press task binding pickers plus removable element rows.
- Replaced the Scene card text-only preview with a scaled canvas projection that renders element positions and sizes against the scene dimensions.
- Added drag-to-move editing on the scaled Scene canvas, converting preview offsets back to bounded scene dp coordinates before updating Room.
- Shortened bottom navigation labels from `Inspector` to `Inspect` and `Run Log` to `Log` so compact navigation items align consistently.
- Upgraded Hilt/Dagger from `2.46` to the intermediate `2.52` line while leaving Kotlin, KSP, AGP, Room, and runtime startup wiring unchanged.
- Verified the Hilt batch with debug Kotlin/unit tests, debug androidTest compile, debug APK/lint, and the F-Droid release profile.
- Upgraded Room from `2.6.1` to `2.8.4` on the existing `androidx.room` artifact line after the Kotlin/KSP/compiler batch; Room 3.0 remains a separate future migration because it uses the new `androidx.room3` group.
- Verified the Room batch with connected migration instrumentation tests on `SM-S938B`.
- Upgraded WorkManager from `2.9.1` to `2.11.2`; no active workers are registered yet, so this batch is dependency/build compatibility only and passed the standard dependency gate.
- Upgraded the stable Compose/AndroidX UI dependency set within the current API 35 / AGP 8.7 constraints: Compose BOM `2025.07.00` and Activity Compose `1.10.1`; newer Activity/Navigation lines are deferred because they require API 36 and AGP 8.9.1, while Compose BOM `2025.08.01+`, Hilt Navigation Compose `1.3.0`, and Lifecycle `2.9.x+` are deferred because they resolve Lifecycle lint checks that need a newer AGP/Kotlin analysis stack.
- Upgraded the runtime-support dependency subset to Core KTX `1.18.0`, DataStore `1.2.1`, Coroutines `1.10.2`, Kotlinx Serialization JSON `1.11.0`, and Gson `2.14.0`.
- Upgraded the compiler alignment set to Kotlin/Compose plugin `2.3.21` and KSP `2.3.7`, migrating Gradle configuration from deprecated `kotlinOptions` to `compilerOptions`.
- Resolved the earlier Kotlin `2.3.21`/KSP `2.3.7` blocker by moving Hilt/Dagger from `2.52` to `2.59.2` after the AGP 9 batch.
- Upgraded the Android build toolchain to Gradle wrapper `8.13`, AGP `8.13.2`, compile SDK `36`, and Build Tools `36.0.0`, while keeping target SDK `35`.
- Verified the AGP/API 36 batch with debug Kotlin/unit tests, debug androidTest compile, debug APK/lint, F-Droid release profile with metadata checks, and install/start smoke on `SM-S938B`; the previous release R8 Kotlin metadata warnings are gone.
- Upgraded the API 36-unblocked AndroidX stable dependency set: Core KTX `1.18.0`, Compose BOM `2026.04.01`, Activity Compose `1.13.0`, Lifecycle `2.10.0`, Navigation Compose `2.9.8`, and Hilt Navigation Compose `1.3.0`.
- Verified the AndroidX follow-up with debug Kotlin/unit tests, debug androidTest compile, debug APK/lint, F-Droid release profile with metadata checks, and install/start smoke on `SM-S938B`.
- Upgraded the AGP 9 compatibility stack to Gradle wrapper `9.4.1`, AGP `9.2.1`, Hilt/Dagger `2.59.2`, Kotlin/Compose plugin `2.3.21`, KSP `2.3.7`, and Kotlinx Serialization JSON `1.11.0`.
- Added temporary AGP 9 compatibility flags for the explicit Kotlin plugin path: `android.builtInKotlin=false` and `android.newDsl=false`; these keep the build green now but must be removed before AGP 10 by migrating to built-in Kotlin and Android Components/new DSL APIs.
- Verified the AGP 9 stack with debug Kotlin/unit tests, debug androidTest compile, debug APK/lint, F-Droid release profile with metadata checks, and install/start smoke on `SM-S938B`.
- Migrated AGP 9 to built-in Kotlin and the new DSL by removing the explicit `org.jetbrains.kotlin.android` plugin, deleting the temporary AGP 9 opt-out flags, and replacing the deprecated androidTest asset source-set mutation.
- Verified the built-in Kotlin/new DSL migration with debug Kotlin/unit tests, debug androidTest compile, debug APK/lint, F-Droid release profile with metadata checks, and install/start smoke on `SM-S938B`.
- Reviewed Room 3 and deferred migration because the new `androidx.room3:room3-*` artifact group is alpha-only (`3.0.0-alpha03`) and would touch both persisted databases plus migration tests.

## v0.2.58 - 2026-05-05

Tasker XML import UI and F-Droid release verification.

- Added a user-facing Tasker XML import flow to the Profiles screen using Android's document picker.
- The preview reads selected XML with a bounded 4 MB limit, parses it through the existing secure Tasker importer, and shows source counts, import counts, mapped/unsupported actions, migration warnings, and capability review notes.
- Confirmed imports now reuse the existing Room-backed OpenTasker bundle repository and create imported Tasker profiles disabled by default for review.
- Added a pure `TaskerImportPlanner` for preview summaries and disabled-by-default confirmed bundles with JVM coverage.
- Synced the draft F-Droid metadata to version `0.2.58` / code `60` and pinned it to release source commit `40d0daef29b4ab9b6ee9bc6fc395722bb58fd9c9`.
- Added `:app:verifyFdroidMetadata` plus CI/release workflow coverage so F-Droid metadata version fields, commit pinning, Gradle properties, preassemble hooks, changelog URL, and unsigned APK output stay in sync.
- Added `tools/verify-fdroid-release.ps1` for release-tag checks, F-Droid lint/build execution, and signature-agnostic APK payload comparison against a signed upstream APK.
- Verified local `fdroid lint` and WSL fdroidserver 2.4.4 `fdroid build --no-tarball com.opentasker.app:60` with Java 17 and Android SDK 35.

## 0.2.75+189 — 2026-07-12

The **cool-running release**: the 音楽端灯 meteors move from a WebView canvas to a **native METEOR
scene element** — same dance, roughly **a third of the CPU** during music playback (~195 % → ~60 %,
measured) — plus a headless **adb workspace-transfer bridge** (broadcast-driven export/import) that
powers a fully automated build-test cycle, physically **rounded screen corners** with their own knob,
and a 電池線 fix that stops the charging flame at 100 % and turns the line blue.

### 音楽端灯 — native METEOR element (the heat fix)
- **Why:** the phone heated up badly while playing music. Systematic measurement (live `top`
  sampling per variant, thread-level breakdown) traced the load to **WebView's per-frame canvas
  machinery, not the meteor math**:
  - the real meteor page cost **~185–195 % CPU** sustained (app process + WebView renderer);
  - a bare full-screen canvas drawing ONE line at 60 fps already cost **~60 %**;
  - four edge-strip canvases cost **more** (~110 %) — per-layer commit overhead, not pixels;
  - an rAF loop with **no** canvas drawing cost ~0 % — the commit path itself was the furnace.
- **New scene element `METEOR`** (`scenes/EdgeMeteors.kt` + a `SceneActivity` renderer branch):
  a 1:1 native port of the meteor page — perimeter ribbons in a rounded-rect band, layered glow,
  comet-taper core, white-hot head star, per-ribbon twinkle, hue drift, and the full **音楽反応 v3
  tempo-locked** behaviour (beat-grid pump, auto-gain-normalised dynamics, onset fallback) — drawn
  by the app's **own RenderThread** like the 電池線 charging fire, reading
  **`MusicPulseSource.Bridge` natively** (no JS bridge, no WebView renderer process at all).
- **Three rendering pathologies found and eliminated on the way** (each measured, each ~190 %+):
  - `BlurMaskFilter` Gaussian glow — CPU-rasterized per blurred path on a hardware canvas (~225 %);
  - wide anti-aliased **stroked paths** (even 3-point ones) — HWUI software-rasterizes every stroke
    into a mask texture on its `hwuiTask` threads each frame;
  - the band's **even-odd ring `clipPath`** — a full-window coverage mask rasterized every frame;
    this was the invariant cost across ALL variants, the original WebView page included.
- **Final architecture — GPU-native primitives only**: every ribbon is split at the screen corners
  it crosses into 1–3 **axis-aligned capsules** (`drawRoundRect`); the glow is concentric widening
  capsules with a Gaussian-ish alpha falloff; the core taper is a per-run axis-aligned
  `LinearGradient`; the band's inner hole is punched by **one `PorterDuff.CLEAR` round-rect**
  instead of a clip. Result: `hwuiTask` raster threads at **0.0 %**, RenderThread ~21 %,
  **~60 % total at 60 fps / ~50 % at 45 fps** (vs ~195 %), dance visually intact.
- **Physically rounded screen corners** (白い熊's design): four **opaque-black corner masks** drawn
  over the band — ribbons run into the corner squarely underneath and emerge from behind the curve.
  The mask path is static and HWUI-cached (rebuilt only on size/radius change), so it is free.
  Its radius is an independent live knob **`%Ongaku_Corner`** (default 18; `0` = square corners,
  `32` = the band's own rounding) in `音楽端灯の設定 [01]`.
- **All knobs are now %var-live**: the METEOR config maps every `%Ongaku_*` variable through the
  scene engine's live expansion, so palette, speeds, glow, fps, reactive tuning — everything —
  applies **instantly without re-showing the scene** (the WebView read them once at page load).
- **The FPS cap became a true linear heat dial**: a capped-out frame is skipped before the sim
  step — no state write, no recompose, no draw, no commit — so `%Ongaku_Maxfps` now scales cost
  almost proportionally. Default retuned **60 → 45** (visually smooth, measurably cooler);
  the dead interim `Ongaku_Glowres` knob was removed from 設定.
- Invisible ribbons (fade-in/fade-out ends of life) skip all drawing; `METEOR` is editable in the
  scene editor (element-type list, defaults, size).
- Screen-off gating as before: the element leaves composition when the display sleeps — the frame
  loop stops dead, nothing computes in the dark.

### Workspace-transfer bridge — headless export/import over adb
- **New `WorkspaceTransferReceiver`** (`core/transfer/`), an exported ordered-broadcast bridge
  gated by the shared protocol extra (same convention as the widget bridges):
  - **`shiroikuma.jiyusagyoban.action.EXPORT_WORKSPACE`** — writes a full workspace export
    (tasks, profiles, scenes, variables, templates, projects, groups, item metadata) as an
    OpenTaskerBundle JSON to `/sdcard/tmp/白い熊 自由作業盤.<yyyy-MM-dd_HH-mm-ss>.json` (or an
    explicit `extra.PATH`), answering with the written path and item counts;
  - **`shiroikuma.jiyusagyoban.action.IMPORT_BUNDLE`** — imports the bundle JSON at `extra.PATH`
    (a bare filename resolves against `/sdcard/tmp`) with the standard strategies (merge projects,
    overwrite same-name items in place), answering with a human-readable import summary and any
    validation warnings; failures return the error message in the broadcast result.
- Powers the new **fully automated dev cycle**: baseline export → mirror sync → build →
  `adb install -r` → push bundles → headless import → test → final export → archive — no manual
  file picking anywhere.

### 電池線 — stop the charging flame at 100 %, full-charge line goes blue (workspace-side)
- `denchi.update` gained a gate: at **100 % battery `%Charging` is forced to `false`**, so the
  charging fire stops while the plug stays in (it previously burned forever on a full battery,
  since EXTRA_PLUGGED-based charging detection stays true).
- **`%Denchi_Full`** (the 100 % line colour) changed green → **blue `#0000FF`**; label updated.
- Both tasks re-shipped fully literate (labels on every action + task notes).

### Packaging & docs
- Dev-workflow overhaul recorded in `CLAUDE.md` and the repo skills (`build-apk`,
  `workspace-mirror`): wireless adb (direct or via the `skhw` ssh tunnel), automatic
  `adb install -r`, `/sdcard/tmp` keeps only the current APK, end-of-cycle archives the final
  export and APK to the on-phone backup tree.
- Version tail: builds `+182` – `+189`; `versionCode = 770189`.

## 0.2.75+181 — 2026-07-11

The **music-reactive release**: the 音楽端灯 edge-light meteors now **dance to the actual music** —
tempo-locked to a beat grid the engine derives live from the device's output mix — plus a
narrow-screen (folded-cover) layout mode, a fix for the 物理鍵 grabber silently dead since the
variable-demotion campaign, and a Visualizer feasibility diagnostic.

### 音楽端灯 — 音楽反応: tempo-locked, audio-reactive meteors
- New engine component **`MusicPulseSource`** (`core/media`): taps the device **output mix** via
  `Visualizer` on audio session 0 with the **push capture listener** at the device max rate
  (~20 Hz) and distills it into small live signals:
  - **level** — smoothed loudness 0..1 (fast attack, slow release);
  - **beat** — a decaying 0..1 impulse on bass onsets (low-FFT-bin flux over a ~2 s running
    average, with a **180 ms refractory** so one drum hit is one onset);
  - a **beat grid** — tempo + phase + confidence, from inter-onset-interval clustering **folded
    into the 60–180 BPM band** (half/double-time hits agree), modal cluster ±8 %, gentle period
    tracking, and **PLL-style anchor nudging** toward on-beat onsets; confidence fades out ~2 s
    after onsets stop (quiet outros, pauses).
- **Nothing is recorded** — the Visualizer yields transient 8-bit visualization snapshots only.
- The bridge is injected into WEB scene elements as **`window.OngakuPulse`**
  (`level()/beat()/bpm()/beatPhase()/tempoConf()`), polled from the page's rAF loop (R8 keep rule
  for the `@JavascriptInterface` methods).
- **Ref-counted lifecycle**: the Visualizer exists only while a reactive scene element is visible
  AND the screen is on AND the knob is on — the scene's `musicPulse` config is live-%var-expanded
  (`%Ongaku_Reactive`), so flipping the knob to `0` releases the capture completely.
- The meteor canvas gained a reactive branch (scene bundle):
  - with a confident tempo, the whole flow **pumps precisely ON each grid beat** —
    `exp(-beatPhase × sharpness)`: sharp attack at the beat instant, decaying to the next
    (metronomic, immune to missed/extra onsets); ribbons **flash** and head stars **swell** on
    the same grid;
  - the **baseline speed follows the music's dynamics, auto-gain normalised** against the track's
    own rolling min/max (~8 s window) — mastering compression holds raw RMS nearly constant, which
    froze speed in the first iteration; normalisation restores the full slow↔fast swing;
  - low tempo confidence falls back to per-onset surges with a gentle drift; `Ongaku_Reactive=0`
    reverts to the original random walk exactly.
- **Five knobs, recipe-documented** in `音楽端灯の設定 [01]`: `%Ongaku_Reactive` (master),
  `%Ongaku_Reactgain` (dynamics→speed sensitivity), `%Ongaku_Reactpulse` (beat flash),
  `%Ongaku_Reactkick` (pump depth), `%Ongaku_Reactsharp` (pump shape: 2 = swell … 10 = jab). All
  nine tuning labels (incl. `Speedmin/Speedmax/Twinkle/Headglow`) were rewritten as **cross-linked
  recipes** — every label states its reactive-mode role and names partner knobs with concrete
  setting ideas (EDM jab, ballad breathing, flash-only, no-stall floor …).

### `music.viz.test` — Visualizer feasibility diagnostic
- New Media action: taps `Visualizer(0)` for N seconds (play music!) and reports frames received,
  live-frame share, peak RMS and peak bass energy, ending in a clear ✅/🔴 verdict — this decided
  the reactive pipeline was buildable on the Mate XT before any of it was written.
- Handles two verified EMUI quirks: a fresh `Visualizer(0)` can arrive **already enabled** (resize
  then throws "wrong state 2" — disable → resize best-effort → re-enable), and **polled**
  `getWaveForm()` is throttled to ~4 Hz (hence the push listener in the real pipeline).
- Wired into the capability pre-flight (Microphone, blocking); manifest gains
  `MODIFY_AUDIO_SETTINGS`; ships with a `視覚化試験` task in the 音楽端灯 project.

### 物理鍵 — grabber dead since the variable demotion (fix)
- The 2026-07-05 demotion campaign renamed the `%PKEY_*` super-globals to project-scoped
  `%Pkey_*` and rewrote every task — but the engine's `ShizukuKeyEventListener` still read the
  deleted ALL-CAPS names from the super-global bucket, so `enabled()` was permanently false and
  the volume-key grabber (double-press → camera etc.) had been silently dead since that day.
  It now resolves the MixedCase project-globals via `snapshotAll()` (the listener runs outside any
  task, so it can't know the owning project's id), keeping the legacy ALL-CAPS names as fallback.
- Same class of fix for the edge-bar long-swipe threshold: `SceneActivity` read the demoted
  `%LONGSWIPE_DP` and silently fell back to the default — now `%Longswipe_Dp` first.
- A full audit of all 40 demoted names found no other live code readers; stale prose mentions in
  18 item notes were refreshed on-device via a minimal notes bundle.

### Narrow screen — compact layout on the folded cover panel
- Under **480 dp** window width (the folded Mate XT cover, ~336 dp; semi/unfolded stay regular),
  the list layouts switch to a compact mode:
  - the per-level **group indent shrinks 56 → 14 dp** (the old indent ate ~17 % of the panel);
  - list side gutters 16 → 6 dp; task-card inner padding 16 → 10 dp;
  - action rows **reflow: each argument on its own full-width line** — the key pill plus a value
    that takes the whole rest of the row and **wraps to 2 lines** before ellipsising, so
    `%Ongaku_*`-length names read in full instead of "Ong…".

### Workspace content (bundles, not APK)
- **Battery 割 display**: the short battery form (`%ST_BattShort` — the `batt-fold` widget and the
  相撲字時計 overlays) now renders round tens as 九割/八割/…/一割 instead of 九〇/八〇 (non-round
  values like 八五 and 100 = 全 unchanged; same character width, so no layout shifts).
- The 18 pre-demotion variable names still mentioned in task/scene **notes** were freshened to the
  current `%MixedCase` names (and the 画面操作 01 note's "super-global" claim corrected to
  project-global).

## 0.2.75+175 — 2026-07-09

The **living-overlay release**: a native **charging-fire animation** on the battery line, a rewritten
**buttery-smooth music edge-light** canvas, strict **screen-off gating** so no overlay ever computes
behind a dark screen, a full set of **documented tuning variables** in the projects' `[01]` settings
tasks, a **task-target bridge** for sister launchers, and an action-row fix so variable names always
render in full.

### 電池線 — charging fire (native scene renderer)
- While charging (and only with the screen on), **two fire-comets glide in from both ends of the
  battery line, meet in the middle** with a red-orange collision bloom, and slide back out — a
  seamless, breathing loop (cosine-eased turnarounds, so it never jumps or disappears).
- Each comet has a **blood-red → hot orange-red gradient body** (soft-blurred capsule) and a red head
  glow — no white anywhere in the flame.
- **Red star-cross glints** twinkle at each flame tip: tiny `+`-shaped strokes flashing in and out on
  fast per-glint cycles — a genuine red sparkle instead of a solid dot.
- An **ember burst** sprays red sparks in all directions from each tip (bright red-orange at birth,
  cooling to deep crimson), arcing down under gravity into the scene's below-line head-room.
- A decaying **heat field** tints the bar deep red where a comet just passed — a lingering
  "residual fire" trail (~1.3 s time-constant) that cools back to the line's own colour.
- The visible bar itself stays a thin strip (`barThickness` config, default 3 dp) at the top of the
  now-taller scene; the line keeps its state colours (base / low-battery red / full green) at all
  times, and the whole overlay stays fully tap-through.
- **Fully variable-tunable** via the scene config → `電池線の設定 [01]`: `%Denchi_Cycle` (seconds per
  converge-and-return breath), `%Denchi_Hibana` (ember count), `%Denchi_Kirameki` (glint count),
  `%Denchi_Nokoribi` (heat-trail linger seconds; `0` disables the trail loop entirely).
- The effect exists in composition **only while `charging && screen-on`** — unplugging or blanking
  the screen stops the animation clock dead (zero off-screen CPU).

### 音楽端灯 — smooth, rich, heat-controlled edge-light (scene canvas)
- The WebView canvas hot loop was rewritten **allocation-free**: no per-frame arrays (the perimeter
  mapper writes globals), per-ribbon colours resolved once at spawn, in-place particle compaction,
  and the ribbon core drawn as **one gradient stroke** instead of 24 per-segment strokes — roughly
  **9× fewer draw calls per frame**. This eliminated the GC-pause stutter ("choppy, interrupted").
- Runs at the **full display refresh rate** with a settable cap: `%Ongaku_Maxfps`
  (`0` = uncapped, `60` = default, `30` = power-saver) — the overheating control.
- **New eye-candy knobs**, all injected as canvas variables: `%Ongaku_Headglow` (a near-white head
  star melting into the ribbon colour — shooting-star tips), `%Ongaku_Twinkle` (per-ribbon shimmer
  depth), `%Ongaku_Huedrift` (deg/s — a ribbon's colour slowly walks the colour wheel as it orbits).
- Palette reworked: the original bright multicolour set **plus blood-reds** (`#ff0000`, `#c00000`,
  `#ff2a00`) interleaved, so ~1 in 4 meteors runs red among the bright ones.

### Screen-off gating (engine)
- New opt-in WEB-element config **`pauseWhenScreenOff`**: when the display turns off, the native
  renderer calls `WebView.onPause()` *and* `window.__scenePlay(false)` (a JS hook the page defines),
  freezing both the compositor and the rAF loop; both resume on screen-on. **Opt-in by design** so
  通知明滅's over-lockscreen wakedance scenes — which must draw while the screen is off — are
  untouched.
- The battery-line comet effect leaves composition entirely on screen-off (same guarantee, native).

### Settings-task workflow
- Both projects' `[01]` settings tasks now carry the **complete knob set with a documentation label
  on every action** — the task doubles as the manual. Re-running the project's `⇨ 起動 [71]` task
  (which runs `[01]`) idempotently applies any settings change; a live scene reloads with the new
  values automatically.

### Task-target bridge (sister-launcher integration)
- New **`GET_TASK_TARGET_PACKAGE`** ordered-broadcast receiver: a sister launcher holding one of our
  run-task shortcuts can ask *which app the task ultimately opens* (by task name or id) and point its
  "app info" / "uninstall" menu entries at that app instead of at us. Newer shortcuts additionally
  bake the target package into the shortcut intent's extras.

### UI fixes
- **Action rows: variable names always render in full.** The arg renderer's hard 160 dp cap on
  non-last values (the `var.set` *name*) truncated most real-world names on a wide screen; names now
  take their natural width, with a 3:1 weight backstop so the value keeps ≥~25% of the row and a
  pathological name ellipsises at ~75% instead of pushing the value off.

## 0.2.75+164 — 2026-07-05

A large feature release over 0.2.75+127: the **相撲字時計** fold-aware over-lockscreen clock, a **task & action UI overhaul**, a full **Variables-tab redesign** with an in-app **dead-globals analyzer** and hard guards against scope leaks, a new **Edit Action** action, tap-through **permission deep-links**, and a switch to **event-local** notification/broadcast variables.

### 相撲字時計 — fold-aware overlay clock
- A new over-lockscreen overlay clock rendered in **相撲字 (sumo-script)** style, ported from the Tasker 時間と日付 project and driven entirely by the app. Three layouts — **folded / semi-folded / unfolded** — swap automatically with the device's fold state.
- **`%FOLD` via the HALL sensor**: a `fold` event context reads the hinge/HALL sensor and publishes the fold state, so the clock (and any task) can branch on `%FOLD`.
- The wide (semi/unfolded) layout **centres the time itself** on screen, with 午前/午後 and the weekday placed relative to it (center-anchored scene positioning, `xc`).
- Scenes are **touch-through** — the overlay passes taps to whatever is beneath it.
- An **app-multiselect picker** dialog chooses which apps hide the clock; the selection is committed to the blacklist variable *and* written back into the 設定 task so it survives the next startup.
- Bundles are **id-free / name-based** (zero ids; everything referenced by unique name), so a re-import can't dangle a profile→task link.

### Task & action UI overhaul
- Redesigned **action rows** with UI-settable styling.
- **Per-task and per-action menus** with **clipboards** — copy/cut/paste actions between tasks and duplicate tasks.
- Removed the olive accent throughout (**olive-free theme**).

### Variables tab — redesign
- Variable **name in blue, value bold**, both at action-view sizes — colours and sizes independently **UI-settable** (defaulting to parity with the action editor). Name and value share **one line**; the folded view is a single line.
- **Row padding** defaults to 2px and is settable.
- A yellow **magnifying-glass** icon sits to the right of the search bar.
- **Foldable scope sections** (Global, Project-global, …) with larger underlined headings, a fold triangle to the right of each heading, slight indentation, and a **live count** in parentheses.
- **Project-filter pills** in the top bar scope the list (and the project-global counts) to the selected project; a pill expands with a wrap-around rounded border around its members when unfolded.

### Dead-globals analyzer + scope guards
- A **"Clean up dead globals"** analyzer folds into the Variables tab. It classifies every persisted global and lists — per category, expandable — exactly what will be deleted and where:
  - **Shadow-copies** — a super-global duplicating a live project-global (with the twin project named).
  - **Orphans** — globals referenced by no task, profile, scene, or widget template.
  - **Dangling project-globals** — rows whose `projectId` points to a deleted/re-created project (previously invisible to both the analyzer and the Var tab).
- Deletion is **cache-consistent** (the in-memory global cache updates in lockstep with the DB).
- **Hard guards against the root cause** of scope leaks:
  - Deleting a project now **cascades to its variables** (they can't re-home to a dead project id).
  - Startup **sweeps dangling** project-globals before warming the cache.
  - `set()` redirects a MixedCase name written at projectId 0 to **task-local**, and import **skips** MixedCase-at-0 — so a project-scoped name can never land in the super-global bucket.

### New action
- **Edit Action** (`task.editaction`) — programmatically edit another task's action: locate it by index or by `matchType`/`matchName`, set one arg, and persist. Used by the clock's blacklist picker to keep its 設定 task in sync.

### Engine & permissions
- **Tap-through permission deep-links**: the permission block/warning dialog shows an **"Open &lt;permission&gt; settings →"** pill per missing permission, deep-linking straight to the correct System settings page (via `CapabilityState.settingsIntent`), on the shared dialog host and the task pre-flight block.
- **Event-local notification/broadcast variables**: `%NOTIF_*` (notification listener) and `%INTENT_*` (broadcast receiver — e.g. Poweramp's ~30 `TRACK_CHANGED` extras) are **no longer persisted as super-globals**. They're threaded per-invocation to the triggered enter task via the event's `vars`, and a startup sweep clears any stale copies — keeping the global namespace to genuine app/engine state.

## 0.2.75+127 — 2026-07-03

A point release over 0.2.75+122 — one targeted fix.

### Fixes
- **Huawei Mate XT foldable**: restored the folded-portrait wakedance fold-compensation the upstream reconcile had dropped. On the folded cover panel held in portrait, EMUI reserves a 105px top system-bar strip and confines the over-lockscreen wakedance Activity below it, clipping the 通知明滅 black mask + edge-light. The fix pulls that window up 105px so the blink covers the full panel again — applied **only** in that one state (folded landscape, semi-folded, unfolded, and the screen-on overlay blink are all untouched).

## 0.2.75+122 — 2026-07-03

A large update over 0.2.75+36: cross-app **protected contacts**, a **drag-reorder** pass across the app, a **Review Import** overhaul, **critical data-loss hardening**, task-card & group-header **styling controls**, a **Termux keyboard** trick, and a resync onto the latest OpenTasker.

### Protected contacts (cross-app privacy)
- Companion feature with the sister apps (白い熊 GNU Jami, 白い熊 Arcane Chat): for a marked contact, the messenger posts a **content-free notification** (a fixed “着信あり：新着伝言。” body) instead of the sender name / message text, so lock-screen and Android-Auto read-outs stay private. A per-package marker keeps it opt-in per messenger.
- 自由作業盤 pushes the protected-contact list to each messenger over an ordered broadcast, and can **read it back** (a `GET_PROTECTED_CONTACTS` query channel) to verify state.
- A **保護試験** test group (per-messenger checks + a cumulative check) confirms each messenger's stored list with a 🟢/🔴 dialog.

### Review Import
- Importing a JSON bundle now opens a near-full-screen **Review import**: per-category counts (“Tasks: N”, with “N exists” flagged), a **folder tree** (project → type → group → items) showing exactly where each item lands (and marking projects/groups that will be created), a **global conflict strategy** with per-item overrides (Overwrite / Overwrite + backup / Keep both), and Cancel/Import.
- Review typography (per-text sizes, a readable sky-blue conflict colour, row padding) is UI-settable.
- **An import never downgrades a Manual-sorted tab** — a partial import no longer silently re-sorts untouched groups.

### Drag-reorder & projects
- **Tasks, the Projects tab, and the top project-tabs** all support drag-to-reorder (the Projects tab's up/down arrows are gone; a long-press on a project tab gives a grab haptic).
- **Projects tab**: tap a project to make it active; the current project is clearly highlighted (accent border + tint).

### Task list & group-header styling
- Icon-less task cards stay **compact** and honour the padding settings; the empty “add icon” placeholder is small and visually subdued.
- Shrunk the ⋮ menu buttons so they no longer inflate rows/headers — **“Padding between cards”** and **“Padding inside group headers”** are now actually respected.
- **Group-header background** is a settable ARGB, with a settable **header border** (thin yellow by default).
- The **task-icon-size** slider now works; the **advanced full-screen, category-foldable action picker** is restored and default-on; an **app-picker** (choose from installed apps) is on app.kill / app.launch / intent.launch / intent.send / notify.dismiss.


### Reliability & engine
- **Critical data-loss fix**: hardened task-action persistence against a strict-decode landmine that could blank a task's whole action list after an app update (tolerant storage codec + an overwrite guard + write logging).
- **Battery**: removed the engine's permanent partial wake-lock, gated the shake / orientation / app-usage sensors to run only when a profile needs them, and stopped eager high-accuracy GPS.
- Generic **Send Intent** gained ordered-broadcast **result capture** (`result_var`).

### More
- **Termux keyboard**: an edge-bar up-swipe re-focuses Termux to bring its IME back (for mosh/emacs sessions where a screen tap won't).
- Themed black/yellow **snackbar & flash** everywhere; **oval-bar borders** (settable width + colour) on the volume/brightness panels; the **Variables** tab's folded rows now show each variable's value.
- The open tab + active project **persist across app exit**.

### Upstream
- Resynced onto **OpenTasker 0.2.75 / code 77**, including upstream's hardened database-backup publishing (WAL-checkpointed, schema-validated backups).

## 0.2.75+36 — 2026-06-27

**Pure-black, yellow-framed popups everywhere**, a task **icon from a song's album art**, and a **redesigned launcher shortcut picker** — now a tall floating dialog whose tasks are organised into bordered folder-boxes, with its own UI-customization controls.

### Menus & dialogs
- **All popup menus and dialogs are now true black with a yellow border**, matching the cards and search box — no more the lifted, brownish Material surface. The theme's `surfaceContainer*` roles are pinned to pure black, and a shared `ThemedDropdownMenu` (black container + 1.5 dp yellow border) backs **every** dropdown: the `+` FAB menu, the project switcher, the scene / widget / sort / font menus, and the action-clipboard menu. Standalone dialogs (task icon, etc.) carry the same yellow rounded frame.

### Task icons
- **New "Audio" icon source** in the task icon picker (App / Picture / Emoji / **Audio** / Clear): pick an **mp3 / ogg / flac / m4a** and the task takes its **embedded album art** as the icon — extracted with `MediaMetadataRetriever`, centre-cropped and snapshotted to a PNG like the other sources. A toast tells you if the file has no embedded artwork.

### Launcher shortcut picker (add-to-home-screen → 白い熊 自由作業盤)
- **Now a floating dialog**, not a fullscreen page: a tall + wide (94 % × 90 %) card with a **yellow rounded frame** over a dimmed scrim. Dismiss by tapping outside or the bottom **Cancel** button (black background, yellow rounded border).
- **Tasks are organised by group.** Each project, unfolded, shows its groups as **bordered rounded folder-boxes** — a folded group is visibly a closed box, so its siblings below can no longer be mistaken for its contents — then the project's ungrouped tasks. Groups **nest**, order is preserved, expanded group contents are indented deeper, and the old misleading play-arrow on task rows is gone.
- **New UI-customization → Shortcut picker section:** font size, row spacing, indent per level, group-box roundness, group-box border, and font — all applied live.

## 0.2.75+31 — 2026-06-26

**Move actions around freely** — long-press to multi-select and **clone / copy / cut / delete / paste** actions within and **between** tasks — plus a workspace-wide shift to **name-based linking**: scenes, scene-element task links, and `task.run` all resolve by **name** (not fragile ids), imports **overwrite in place**, and item names are now **unique within a project**. And `sound.play` can read tones anywhere in shared storage.

### Task editor — action multi-select & clipboard
- **Long-press an action** in a task to select it (multi-select by long-pressing / tapping more rows; selected rows are highlighted with a ✓). The long-press menu acts on the **whole selection**: **Clone** (duplicate in place), **Copy**, **Cut**, **Delete**.
- **Paste before / Paste after** the long-pressed action (shown once something has been copied/cut). An app-wide **`ActionClipboard`** holds the copied/cut actions, so you can **move actions between tasks**, not just within one.
- The drag handle keeps its own long-press reorder; a plain tap still expands a row (or toggles its selection while selecting).

### Link everything by name (no more broken links on re-import)
- **`scene.show` / `scene.hide`** resolve a scene by **`(project, name)`** — the scene in the calling task's project wins, then any-project by name (deterministic by position then id), then a numeric id only as a legacy fallback. `VariableStore.projectId` is exposed so the action knows the caller's project.
- **Scene element task links** — tap, long-press, and the edge-gesture handlers — now carry a **task name** (`tapTaskName` / `longPressTaskName`, JSON-only, no migration) and resolve **name-first** at run time *and* on import. A re-imported or recreated task no longer silently drops a slider/button's action: the editor stores the name on pick, **export back-fills** names from ids, and **import re-binds** by name → the bundle id map → the raw id.
- **`task.run`** resolves **name-first** (exact, then case-insensitive), with the numeric id only as a legacy fallback — matching the scene/profile resolvers.

### Import — overwrite in place
- **Profiles and scenes now overwrite *in place*** on import (reuse the existing row id, matched by name), just like tasks already did — so a re-import **keeps each item's id, group membership, and notes** instead of deleting + re-inserting and orphaning them. A profile overwrite preserves its enabled state.
- The **default conflict strategy is now Overwrite** (in place), and the conflict dialog leads with it. The "missing tap task" import warning no longer misfires when a scene element carries a name to re-bind against.

### Name uniqueness
- The **task / profile / scene editors block a duplicate name within the same project**, and the **project editor blocks a duplicate project name** — Save is disabled with an inline error (widget templates already did this).
- Enforced at the DB level by **UNIQUE indices** on `(projectId, name)` for tasks/profiles/scenes and `(name)` for projects (**DB schema v16 → v17**, `MIGRATION_16_17`). The migration **self-heals** first — any pre-existing collision is renamed `"<name> (<id>)"` so the index build can never fail; SQLite treats Unfiled (null-project) rows as distinct, so the editor's UI check covers those.

### Sound
- **`sound.play` — all-files access.** A new **All-files capability** (`Environment.isExternalStorageManager()` / `MANAGE_EXTERNAL_STORAGE` on API 30+, `READ_EXTERNAL_STORAGE` below) lets `sound.play` read custom tones **anywhere in shared storage** (e.g. the 通知明滅 Jami notification tone), surfaced as a capability pill on the action and a new **"All files access"** row on the Setup tab with a deep-link to grant it.

## 0.2.75+25 — 2026-06-25

**Freeze bubbles** — a native port of the Tasker 凍結 融解 re-freeze workflow — plus a tiled app picker, app-icon launcher tasks, an inline freeze toggle + tappable task icon, fully styleable bubbles, and every numeric UI-customization setting converted to a slider.

### Freeze bubbles
- **Per-task "Freeze bubble" flag** (DB **v16**, `MIGRATION_15_16`). Running a flagged task queues a re-freeze bubble for the app it launches/unfreezes (package read from its `app.launch` / `app.unfreeze` action). Toggle it in the task editor **or inline on the expanded task card**; **Make Launcher Tasks enables it by default**.
- **Desktop-gated overlay** — bubbles render as draggable `TYPE_APPLICATION_OVERLAY` windows shown **only while the default home launcher is foreground** (auto-detected), hidden everywhere else. Each shows the app's icon + a ❄ badge + label.
- **Tap a bubble → freeze the app** (`app.freeze` via Shizuku) and remove it; **long-tap → dismiss only**. Bubbles are **draggable**, **persist across reboots** (`FreezeBubbleStore`), de-dupe per app, and **re-clamp on rotation / fold** keeping their position relative to the top-right edge.
- **Fully styleable** under *UI customization → Freeze bubbles*: icon size, icon roundness, label size, label weight, and label font — with a **live preview**.
- The Setup tab's **Overlay access** row now notes freeze bubbles.

### Launcher tasks & icons
- The **Make Launcher Tasks** app picker is now a **yellow-bordered grid of app-icon tiles** (icon + name, multi-select with a check badge), replacing the plain text list — shared with every app-package field.
- Generated unfreeze-then-launch tasks now **default their icon to the selected app's icon**.
- A task's **icon is tappable in the list** — opens the icon picker (App / Picture / Emoji / Clear) without opening the editor; tasks with no icon show an "add icon" affordance when expanded. The picker is a shared component (`TaskIconEditorRow` / `TaskIconPickerDialog`) used by both the card and the editor.

### UI customization
- **Every numeric setting is now a slider** (was +/− steppers): Borders → Border width; Typography → Text size; Flash / toast → Border width, Corner radius, Text size; plus the freeze-bubble sizes. The flash and bubble sections keep their live previews.

### Infrastructure
- New `FreezeBubbleStore` (SharedPreferences) + `FreezeBubbleOverlayManager`, started from `AutomationService`; bubble enqueue hooked into `executeAndLogTask` (covers every run path). `TaskIconStore` gains a context-free `saveFromApp(pkg)` for non-UI callers.

## 0.2.75+18 — 2026-06-23

**Home-screen shortcuts that run a task directly**, each with a **persisted custom icon** (from an app, a picture, or an emoji), a **launcher shortcut picker**, a global **icon-size** control, and **cross-device icon transfer** in exports.

### Task shortcuts
- **Launcher "create shortcut" picker** — a new `CreateTaskShortcutActivity` registers for the system `CREATE_SHORTCUT` flow, so long-pressing the home screen → *Shortcuts* → **白い熊 自由作業盤** opens a **foldable projects → tasks picker** (all projects folded by default); choosing a task drops a home-screen shortcut that runs it.
- The in-app **Pin to home screen** path now uses the task's custom icon (previously always the app icon).
- **`TaskRunActivity` is now exported**, so a third-party launcher (e.g. 白い熊 雷起動盤 / raikidoban) that fires the raw shortcut intent itself can start the task — fixes the launcher's "this shortcut isn't associated with a valid app". Shortcuts carry the task **id + name**, so they survive a task re-import.

### Per-task icon
- Assign a task's icon in its editor from three sources: an **installed app's icon**, a **picture** (photo picker), or an **emoji / glyph** (new `EmojiPickerDialog` — type or tap a quick-pick, with a live preview). The chosen icon is **snapshotted to a PNG** in app storage (`TaskIconStore`) at pick time, so it keeps displaying even if the source picture is deleted or the source app is frozen, and is **baked as a bitmap** into shortcuts so it survives in the launcher regardless of the app's state.
- The icon shows in the **editor preview**, next to the task in the **task list** (folded and unfolded), and on its **shortcut**; no icon set → the app's launcher icon.
- **Global task-icon size** — a new **slider with a live preview** under *UI customization → Task list* (`ThemePrefs.taskIconSizeDp`, 16–96 dp) sizes every task's icon on its card.
- The **app picker** dialog was rebuilt as a **yellow-bordered grid of app-icon tiles** (icon + name), replacing the plain text list — used here and by every app-package field.

### Import / export
- Task icons now **travel across devices**: an export embeds each icon as base64 (`Task.iconData`); import **re-materializes** it into local storage (reusing the existing local file on a same-device re-import). The bundle schema stays **v4** — the field is additive, so older builds ignore it — and `iconData` is never written to the database.

### Schema
- **DB v15** — new `tasks.iconPath` column (the saved icon's path) with a `14 → 15` migration; existing data is untouched on update.

## 0.2.75+11 — 2026-06-23

Re-based the **entire fork onto upstream OpenTasker 0.2.75**, and added **Turn Screen Off**, **Freeze / Unfreeze App** + a **multi-select launcher-task generator**, a **capability-aware action editor**, and the screen-off **通知明滅 wakedance**.

### Re-synced onto upstream 0.2.75
- Rebased the whole fork delta from upstream **0.2.68 → 0.2.75**, keeping every customization (~31 file overlaps resolved by hand). The full pre-resync history is preserved in `backup/custom-0.2.68-pre-resync`.
- Inherited upstream's intervening work: **Locale plugin** interop (both *condition* contexts and a *setting* target), **encrypted DB backup** (AES-256-GCM), a real **Shizuku** elevated backend + **Termux** script dispatch, scene **multi-select / alignment guides / resize**, a **visual flow editor** (zoom, edge routing, branch & subflow markers), `var.persist`, dotted/bracketed `var.set` JSON paths, **RE2/J** linear-time regex, a **Run-Log expression debugger**, and a large batch of concurrency / teardown / schema-drift hardening, plus i18n scaffolding.
- Our **DB schema stays at v14** — no migration when you update; existing data is untouched. Upstream's redundant per-item `group` tag is dropped in favour of our richer project grouping. Gradle dependency-verification is disabled (it only fights local builds).

### New actions
- **Turn Screen Off** (`screen.off`) — accessibility `GLOBAL_ACTION_LOCK_SCREEN` first (no Shizuku needed), Shizuku `KEYCODE_SLEEP` fallback; no longer greyed out.
- **Freeze App** (`app.freeze`) / **Unfreeze App** (`app.unfreeze`) — disable/enable any app through Shizuku (`pm disable-user` / `pm enable`).
- **Make Launcher Tasks** (`tasks.launchers`) — a **multi-select app picker** (all installed user apps, *including frozen ones*, searchable) that writes one **unfreeze-then-launch** task per chosen app into a named project group, **re-sorted alphabetically on every run**, skipping duplicates; the group is auto-created beneath the generator task.

### The 通知明滅 screen-off wakedance
- When a notification arrives **screen-off**, the device now **wakes over the lockscreen** and rotates through every unread app (colour + sender + preview) before sleeping, repeating on a sub-minute timer. Beats EMUI's ~2 s teardown via a `SCREEN_BRIGHT` wakelock, draw-before-wake, an **opaque show-when-locked `WakedanceActivity`**, and a clean self-sleep — no lockscreen or wallpaper flash.
- New engine primitives: a **`sec_tick`** sub-minute event trigger; `state.get screen=on/off`; `wake` / `screen.off` via Shizuku key events.

### Capability-aware action editor
- Each action now shows a **live status pill** — **red** with a one-tap **deep-link to the exact Settings screen** when its permission/service isn't set up, **yellow** (FYI) when it is — evaluated against the **same checks the Setup tab uses** (accessibility, Shizuku, modify-settings, overlay, Do-Not-Disturb, notifications). Consistent across the action picker, the in-task list, and the config dialog.
- New **`APP_PACKAGE`** field type — type a package name / `%variable`, or pick from an installed-apps list.

### Battery, scenes & recomposition
- **Charging detection = `EXTRA_PLUGGED` only** — Huawei lingers `isCharging`/status after unplug, so charging state now follows the plug (covers wireless, drops instantly). The **電池線** battery line turns **solid red while charging**.
- **Per-variable scene recomposition** (`derivedStateOf`) — a scene element re-renders only when *its own* expanded values change, not on every global write, cutting idle overlay CPU.

### Profiles & engine
- Profiles now link their **enter/exit task by NAME** (DB **v14** + migration) with the id as fallback, so re-importing a task — which re-ids it — no longer orphans the profile (“Missing task #N”).
- The **Monitor** tab aggregates engine task-activity and a widget-pull log.

### Docs
- **README** fully rewritten: a two-line title (白い熊 自由作業盤 / ShiroiKuma Jiyūsagyōban), the *Jiyūsagyōban* gloss, the full **Triggers** + **115-action** tables, and fork-vs-upstream feature sections.

## 0.2.68+107 — 2026-06-21

The **通知明滅 notification edge-light** port, a **self-healing always-on engine** with a live **Monitor tab**, new **notification / broadcast / orientation / app-foreground triggers**, the **music edge-light** & a full **edge-gesture** system, **item grouping** across every tab, and reliability fixes for OEM battery management.

### 通知明滅 — notification edge-lights (new project port)
- A notification from a configured app **frames the whole screen in that app's colour** as a permanent edge light; several lit apps share **one frame that cycles** through their colours and titles (~2 s each). Built entirely from tasks + a full-screen tap-through WebView scene, with per-app colours and an `%TSUCHI_*` slot model rebuilt into the cycle list.
- **Three off-paths:** a persistent **“all-off”** control notification (tap → clear every light, keep the apps' own notifications); and **entering an app** (via its notification or the launcher) → that app's light off and its notification dismissed, while the others keep glowing. Ongoing/persistent notifications never light; a notification arriving while you're already in the app doesn't light it; per-app gates (e.g. blink only on missed calls).

### Triggers (new)
- **Notification trigger** — an `EVENT` context (`event=notification`, optional `package` allowlist) fires a profile when a matching app posts a notification.
- **Broadcast (Intent Received) trigger** (`7c7c343`) — fire on any system/app broadcast action, with **typed intent extras** parsed into variables; profiles now **reload live** as you edit them.
- **Device-orientation trigger** (`8060ddc`) — an `EVENT` source for portrait / landscape / reverse changes, exposed as `%DEVICE_ORIENTATION`; orientation is named by the **on-screen** orientation, not the device-natural angle (`4e17243`), fixing foldables.
- **App-to-foreground trigger** (`8060ddc`) — fires when an app comes to the foreground (`%APP_PACKAGE`), fed from the accessibility service so it works where OEM UsageStats is dead (`3bcec99`). Powers the **Previous/Next App** switcher (`bd45920`, `9037117`).

### Notifications
- **`%NOTIF_*` super-globals** (`8bc12c7`) — a posting notification's package, title and body, plus its **ongoing flag** (`%NOTIF_ONGOING`, `4001fb3`), exposed for tasks to read.
- **Per-invocation event vars** (`3a3715e`) — each event now carries its own `%NOTIF_*` snapshot, threaded through the matcher and the **task queue** to the fired task and injected as locals that shadow the shared globals, so a **burst from different apps never mixes up** colours/titles under a QUEUED profile.
- **`notify.show tap_task`** (`c7737de`) — run a task when a notification body is tapped (works while collapsed).
- **Dismiss Notifications** (`notify.dismiss`, `7e3ead6`) — cancel another app's clearable notifications **by package**, via the notification-listener service.
- **`scene.show` expands `%vars`** in element configs at show time (`23f4611`) — so an overlay reflects live globals (the edge-light colour/title).

### Engine & reliability
- **Survives OEM battery management** (`d695587`) — the foreground service holds a partial **wakelock** and a Doze-proof **minute alarm resurrects** it if the process is reaped.
- **Survives coroutine death** (`d181881`) — the engine scope uses a `SupervisorJob` so one failed trigger can't cascade and freeze the rest; a **heartbeat** stamps the per-minute tick and **re-arms** the engine within ~2.5 min if it ever stalls.
- **Auto-run on start** (`d181881`) — pick tasks (e.g. a master “start everything”) to run automatically on every fresh engine start, so overlays/state return after an app update or reboot without manual intervention.

### Monitor tab (new)
- A left-most **Monitor** tab (`fff63ed`) showing engine status / uptime / seconds-since-last-tick, the **overlays actually on screen**, each enabled profile's **real activity** (a trigger firing ≠ its overlay being drawn), and a **history** of every start / re-arm / resurrect — refreshing every second.
- The **“Run on start”** picker (`fff63ed`, `5921666`) — a bordered dialog that groups tasks by project, folds per project, and keeps each project's **manual task order**; every monitor section folds.

### Scenes & edge overlays
- **Music edge-light** (`ec036a2`) — a WebView scene element, a full-screen overlay mode, edge HUDs and custom fonts.
- **Edge-gesture system** — fraction-height edge strips and invisible swipe-only sliders (`291f8f4`); a full edge-bar gesture set with **per-third placement** (`a01678d`); **short/long swipe** + a bottom edge bar, headings honouring fonts (`21959fd`); a **bottom edge bar via an accessibility overlay** that captures the flush gesture-nav area (`ebde11f`); edge-swipe **direction detection** + task-id remap on import (`eb4d91b`).
- **Live sliders, edge-centred panels, tap-outside-close, drag-to-keep-alive** (`45512c4`); a **font picker** in element style (`956db2b`).
- **Battery line charge sweep** now **ping-pongs** (left↔right) instead of snapping back (`d0831ae`).

### Actions
- **Take Screenshot** (`nav.screenshot`, `a2a489d`) — system screenshot via accessibility.
- **Previous App / Next App** (`bd45920`) — switch using the accessibility foreground history.
- **Percent volume / brightness** + **editable dropdown** fields (`446a5da`).
- **Hybrid Back / Recents** (`1380db3`) — accessibility first, Shizuku fallback, with an accessibility-setup row.

### Items, grouping & navigation
- **Grouping on all five tabs** (`c2fcbaa`) with direct **New group / New subgroup**, **nested subgroups** and **foldable per-item notes** (`a5431af`); **drag** rows into groups (`acce065`) or **out** to an *Ungrouped* zone (`e1257d9`); a new group **inherits the item's project** (`326e873`).
- **Project sort toggle, group-delete cascade, collapsed-task quick-run** (`901ee01`); fixed folded-nav covering the screen, **last-tab memory**, and **swipe between tabs** (`e30a42a`); a **Settings link stays** on already-granted permissions (`a68f269`).

### Import / export
- **Overwrite-in-place** (`b0d69cb`) — re-importing a task keeps its id, so profiles and scenes stay linked (no more “Missing task”).
- **Export everything** from the project menu + **timestamped** default filenames (`1340cde`).

## 0.2.68+16 — 2026-06-17

A **battery line** (電池線): a thin bar over the status bar showing charge, built from a new scene element and a full-width overlay mode.

### Scenes
- **Progress-bar element** (`PROGRESS`) — a new scene element type: a horizontal fill bar whose `value` (0–100), `fillColor` and `trackColor` are variable-bound and **re-render live**. A truthy `charging` flag draws a **red sweeping glow** along the fill — advanced by a delay-driven state loop so it animates inside the system-overlay window (where an infinite-transition frame clock doesn't reliably tick) — over a static red tint. It's a first-class element in the editor (palette entry, default size 220 × 12).
- **Full-width overlay** — `scene.show fullWidth=true` shows a non-modal overlay that spans the whole screen width and lays out **over the status bar**, flush to the top edge (`FLAG_LAYOUT_IN_SCREEN | FLAG_LAYOUT_NO_LIMITS`). Scene-card elements sized `widthDp`/`heightDp ≤ 0` fill the card, so a single element can span the entire bar.

### Actions
- **Get Device State** (`state.get`) — charging detection hardened: it now also consults the live `BatteryManager.isCharging`, not only the sticky battery intent's `plugged` / `status`, so charge state is reliable across OEMs.

### 電池線 (battery line)
- These compose into a battery line: a full-width **3 dp** bar at the very top whose length tracks battery %, coloured **amber** normally, **red** ≤ 20 %, **green** at 100 %, with the red charging glow while plugged in — refreshed every minute and updated **instantly** on plug-in/out via a `charging=true` state trigger.

### Docs
- Recorded 白い熊's version-controlled Tasker reference projects directory in `CLAUDE.md` (the porting source for the kanji clock, battery line, etc.).

## 0.2.68+10 — 2026-06-17

Live home-screen widgets and widget UX, on top of the 0.2.68+3 widget/clock system.

### Actions
- **Get Device State** (`state.get`) — read battery % (zero-padded), charging, WiFi-enabled and airplane-mode into variables; no permissions needed. Drives the live status widgets.
- **Toggle Airplane Mode** (`airplane.toggle`) — fixed: the `AIRPLANE_MODE` broadcast is system-only and fails from the Shizuku shell, which previously failed the whole action even though the setting applied. The broadcast is now best-effort, so success tracks the setting write (and dependent widgets update).

### Home-screen widgets & the kanji clock
- **Live status widgets** — WiFi (無線 / 無線無し), Airplane (機内 / 機内無し) and Battery (八割三分 / 全, with a charging line) read real device state every minute; tapping the WiFi or Airplane widget toggles it through Shizuku and the kanji flips instantly.
- **Tap task bound by name** — a widget's tap task is stored by **name** and resolved at tap time, so it survives bundle re-imports (no re-pointing). The widget config now offers a **task picker** dropdown instead of a typed task name.
- **Themed tap feedback** — widget taps give an immediate **vibration** plus a black-and-yellow **Flash** confirmation anchored at the bottom of the screen (a system toast can't be recoloured on a modern targetSdk); failures still surface.
- **Legible preview thumbnails** — template thumbnails render at a canvas scaled to the template's largest font, with `%vars` expanded against the live globals, then scaled down — so big-screen clock templates read as mini widgets instead of a narrow wrapped strip.
- **Wider one-line widgets** — the rendered-bitmap cap was raised 1440 → 2880 px and the one-line time templates set `maxLines = 1`, so a wide one-line widget renders at full width instead of wrapping.

### Theme
- **Serif / Minchō font** — `font: "serif"` (also `明朝` / `mincho`) renders CJK in the built-in serif family (= 明朝 / Minchō), so widgets can use Minchō without importing a font; `"sans"` / `"gothic"` fall back to sans-serif.

### Infrastructure
- Declared the **VIBRATE** permission (widget-tap haptics).

## 0.2.68+3 — 2026-06-16

Rebased onto **OpenTasker 0.2.68** (up from 0.2.60), with a large round of new fork features on top.

### Scenes — a floating-overlay UI builder
- Build interactive overlays from elements and show them with **Show Scene** (`scene.show`) / **Hide Scene** (`scene.hide`) — as a foreground panel or, with “display over other apps”, a **system-wide overlay** that floats over any app and works from background triggers.
- **Element types**: Text, Button, Edit Text, Slider (horizontal & vertical), **Number picker** (− / + stepper), Checkbox, Toggle, Spinner, Image, Rectangle, Oval.
- **Inputs write variables**: sliders, steppers, checkboxes, toggles, spinners and text fields set a `%var` (case-scoped) and run a per-element tap task; shown scenes **re-render live** when a bound variable changes.
- **Styling**: per-element text/label colour, size, bold, alignment, background and border; **panel styling** (background, corner radius, modal scrim, border) with black/yellow theme defaults.
- **`scene.show` options**: position (top/center/bottom), modal vs tap-through HUD, auto-dismiss timeout, dismiss-on-outside — plus **per-scene defaults** so a scene remembers how it likes to show.
- **Editor**: drag-to-move and **drag-to-resize** on a live canvas, a **live styling preview**, element **duplicate** and **z-order** (bring forward / send back), and a project-aware library.

### Home-screen widgets & a template library
- **Set Widget** (`widget.set`) renders a styled bitmap widget from a layout (text / columns / rows, fonts, colours, padding) with a visual **layout editor** — RGBA colour pickers, ± number steppers, per-field sliders, a resizable preview, and **Tasker Widget V2 import**.
- A **Template Library** (new “Widgets” tab) of named layouts referenced by name — edit once, every widget using it updates. File & clipboard import/export; templates also travel inside JSON bundles.
- **Pull / placeholder model**: bind a placed widget to a template, and **Refresh Widgets** (`widget.refresh`) re-renders them all from current variables — no per-widget wiring. Plus a `SET_WIDGET_NAME` broadcast receiver.
- **Fonts**: import `.ttf` / `.otf`, delete from the picker, UTF-8 names preserved.

### Kanji clock (時間と日付)
- A modular, fully app-driven port of the Tasker 勘亭流 kanji clock/date: calc tasks compose spoken-kanji time and date into `%DT_*` variables, two widget templates (clock & date), and a per-minute refresh.
- New **every-minute “clock tick”** EVENT trigger (`event=minute`) to drive it.

### Variables
- **Persistent, project-scoped globals** with case-based scoping: `%ALLCAPS` → app-wide super-global, `%MixedCase` → project-global, `%lowercase` → task-local. Globals now **survive across runs and reboots**. The Vars tab shows super-globals plus the selected project’s globals.

### UI & navigation
- **Uniform top bar** — the project selector now appears on every tab.
- **Name search** on every list tab (Profiles, Tasks, Scenes, Vars, Widgets): a pinned, case-insensitive filter.
- **Multi-select** with batch delete / move-to-project across Profiles, Tasks, Scenes, Vars and Widgets.
- **Help tab** — concepts, variable scoping, the bundle schema and an auto-generated action reference, in collapsible sections.
- **Unified import/export** — one JSON-bundle engine with a per-tab “+” menu (New / Import / Export), a persistent import-result dialog and clearer conflict prompts.
- Foldable cards on every list tab; a horizontally-scrollable bottom navigation.

### Infrastructure
- **Room DB v10**; export **bundle schema v4** (widget templates; per-scene styling & defaults; project-scoped variables).
- CI build workflows disabled (local builds only).

## 0.2.60+35 — 2026-06-15

The action catalogue grew from a few dozen built-ins to **~100**. New built-in actions, grouped:

### Actions — Variables & Arrays (pure logic, no permissions)
- **Variable Clear** (`var.clear`) — unset a variable (and any array of the same name).
- **Variable Split** (`var.split`) — split a value into an array (custom delimiter; empty = per character).
- **Variable Join** (`var.join`) — join an array back into a single value.
- **Variable Search Replace** (`var.replace`) — regex replace; optionally capture matches to an array; ignore-case / multi-line.
- **Variable Convert** (`var.convert`) — upper / lower / trim / length / reverse / capitalize / URL-encode/decode / Base64-encode/decode / MD5 / SHA-1 / SHA-256.
- **Variable Add** (`var.add`) — add a number to a numeric variable, with wrap-around and round.
- **Parse/Format DateTime** (`datetime`) — now / epoch-seconds / epoch-millis / formatted input → a formatted output string.
- **Array Set / Push / Pop / Clear** (`array.set` / `array.push` / `array.pop` / `array.clear`).
- **Array Process** (`array.process`) — sort / sort-desc / numeric / reverse / shuffle / unique / squash.
- **Arrays Merge** (`array.merge`) — concatenate several arrays into one.

### Actions — Dialogs
- **Input Dialog** (`dialog.input`), **List Dialog** (`dialog.list`), **Text Dialog** (`dialog.text`).
- Backed by a transparent host activity + a `CompletableDeferred` result bridge, so the task **suspends until the user answers**; themed black-and-yellow, with an optional close-after timeout, and they cancel cleanly (the task never hangs).

### Actions — Interface gestures (new opt-in `AccessibilityService`)
- **Back** (`nav.back`), **Recents** (`nav.recents`), **Notifications Panel** (`panel.notifications`), **Quick Settings** (`panel.quicksettings`), **Power Dialog** (`nav.power`), **Lock Screen** (`screen.lock`, Android 9+). Global-action only — no screen content is read.

### Actions — Platform
- **Flash** (`flash`) — reworked into a styled overlay window: per-flash text / background / border colours, nine anchor positions with X/Y dp offsets, an **HTML** toggle, and defaults from the UI; falls back to a plain toast without overlay permission.
- **Comment** (`flow.comment`) — a labelled no-op for documenting a task.
- **Set Clipboard** (`clipboard.set`), **Get Clipboard** (`clipboard.get`).
- **Compose Email** (`email.compose`), **Set Wallpaper** (`wallpaper.set`).
- **Open File** (`file.open`) — via a new `FileProvider` over the app sandbox.
- **Move File** (`file.move`), **Create Directory** (`file.mkdir`).
- **List Apps** (`apps.list`), **Keyboard Picker** (`ime.pick`), **Wi-Fi Settings** (`wifi.settings`).
- **Place Call** (`call.place`) — `CALL_PHONE`, else opens the dialer.
- **Profile Status** (`profile.toggle`) — enable / disable / toggle a profile by name.
- **Get Setting** (`setting.get`), **Set Setting** (`setting.put`) — read any of System/Secure/Global; write System via Write-Settings (Secure/Global via Shizuku).
- **Auto Brightness** (`brightness.auto`).
- **Set Volume** (`volume.set`) — per-stream (music / ring / alarm / notification / call / system).

### Actions — Elevated tier (via Shizuku)
- **Run Shell** (`shell.run`) — runs `sh -c <cmd>` with ADB/root privileges; stores `%stdout` / `%stderr` / `%exit`; optional ignore-exit-code.
- Rerouted through Shizuku (now functional, previously stubbed): **Toggle Wi-Fi** (Android 10+), **Toggle Airplane Mode**, **Toggle Mobile Data**, **Take Screenshot** (`screencap`), **Secure/Global Set Setting**.
- New: **Location Mode** (`location.mode`), **Set Keyboard** (`ime.set`).

### Actions — Flagship & flow
- **Send Intent** (`intent.send`) — the reason the fork exists: fire an arbitrary intent (action, category, MIME, data, three `key:value` extras, target package/class, broadcast / activity / service).
- **Named task parameters** — Run Task passes `param:<name>`; sub-task reads `{{ param.name }}` / `%@name`.
- **Return Values** (`task.return`) — return named values to the caller (`%prefix_name`, `%prefix_ok`, `%prefix_error`).
- **Fail** (`flow.fail`) — signal a task error.

### Features
- **Projects** — Tasker-style grouping of profiles/tasks/scenes: data model, DB migration, top-bar switcher, management UI, move-between-projects, per-project filtering, Unfiled catch-all.
- **Per-tab sorting** — Alphabetical or Manual per tab (Profiles / Tasks / Scenes), with long-press **drag-and-drop** reorder; persisted and round-tripped through export/import.
- **白い熊 自由作業盤 UI customization page** — colours (background / text / accent / surface / border), border width, font (incl. imported `.ttf`/`.otf`) and text scale, live; plus a configurable **Flash / toast** section (colours, border width, corner radius, text size, weight) with a live preview.
- **JSON export/import** — versioned bundles (**schema v3**): export all / a project / hand-picked items; per-item, per-project and selective export; conflict prompt (overwrite vs keep-both) and unique-name handling on import; preserves each item's manual **position** and the tab's **sort method**.
- **Editor & workflow** — advanced full-screen, searchable, category-folded **action picker**; **foldable task list**; **full-screen action editor**; **RGBA colour-picker** fields (4 sliders + preview); **drag-to-reorder actions**; task-name picker for Run Task; continue-on-error toggle.

### Changed
- Renamed all user-facing **“OpenTasker” → “白い熊 自由作業盤”** (top bar, export/import dialogs, the home-screen widget, permission prompts, OEM battery-guidance, notifications/channels, NFC/file/backup messages, Shizuku/Termux setup text). Code identifiers, logcat tags, notification-channel IDs and the upstream URL were left intact.
- **Black-and-yellow** as the default theme; pure `#FFFF00` throughout; a yellow border on every dialog; fixed the Material3 1.4 button-label colour so labels render full-strength.
- Capability badges updated: the elevated actions moved from **Unsupported → Requires setup (Shizuku)**.

### Infrastructure
- `applicationId` `shiroikuma.jiyusagyoban`; black-yellow launcher icon; signed release; **side-by-side** install with upstream.
- Added: an `AccessibilityService`, a `FileProvider`, and **Shizuku** (`dev.rikka.shizuku:api` + `:provider`).
- **Room DB v6** — `position` columns on profiles/tasks/scenes; **export bundle schema v3**.

---

# Changelog

## v1.0.0 - 2026-11-26

### Changed

- The app has a new name, RuleDeck, and a new icon. Its app id is new too, `com.sysadmindoc.ruledeck`, and Android sees that as a different app, so RuleDeck installs next to an older build rather than over it. To move your setup across, tap Export under Backup and restore in the old app's Settings, then Import that file in RuleDeck, stage the restore and reopen the app. A `.otbackup` snapshot from the old app works as well. Check your profiles, then uninstall the old copy. Secret variable values stay locked to the old app, so the Variables screen asks for each one again.
- Apps and scripts that drive RuleDeck from outside need the new names. Intent actions, extras and the automation permission start with `com.sysadmindoc.ruledeck` now in place of the old package name, and the target package is `com.sysadmindoc.ruledeck`. [docs/EXTERNAL_INTENTS.md](docs/EXTERNAL_INTENTS.md) lists every one.
- Termux scripts go in `~/.termux/ruledeck/` now. Move each script there, then update its path in the Run Termux script step and under Approved Termux scripts in Setup.
- Encrypted backups and automatic snapshots save as `.rdbackup`. A `.otbackup` from an older build still opens, since restore goes by what's inside the file.
- If you build from source, the signing variables are `RULEDECK_RELEASE_KEYSTORE`, `RULEDECK_RELEASE_KEYSTORE_PASSWORD`, `RULEDECK_RELEASE_KEY_ALIAS` and `RULEDECK_RELEASE_KEY_PASSWORD`, and the Gradle properties are `-PruleDeckDistribution` and `-PruleDeckSignFdroid`.

### Removed

- XML project import and export. Bundles and MacroDroid backups are the ways in now, and bundles are the way out. A step that an XML import left as a placeholder shows up as an unknown action after a restore. It never ran before either, so delete it or swap in a real step.
- Password-protected MacroDroid exports (`.emdr`) aren't opened any more. Picking one says so and asks for an export saved with the password left blank. Plain `.mdr` backups and single `.macro` shares import the same as before.

### Fixed

- The restore review names the file you picked. It used to show an id from the file picker there, like `msf:9705`.
- `tools/smoke-old-api.ps1` upgrades from the previous release's standard APK again. Since v0.2.96 a release also carries an F-Droid APK, and the download took whichever file sorted first by name, which was the F-Droid one.

## v0.2.97 - 2026-11-22

### Added

- Two calendar actions. Add Calendar Event puts an event on the calendar you name, timed or all day, with an optional description and location, and saves the new event's id in `%event_id`. Find Calendar Events reads what's coming up in a window (the next day unless you say otherwise) into `%event_count`, `%event_titles`, `%event_starts` and more, 10 events by default and never more than 50. Titles and locations stay hidden in the run log, the way a contact's details do. Adding needs the new Calendar editing row in Setup, and finding uses Calendar access. A found all-day event's end is its last day, so passing its start and end back to Add Calendar Event covers the same days. Times have to fall in the years 1 to 9999.
- Profiles, Tasks, Variables and Scenes each have a sort button beside the search field. Pick Name, or Last edited to see what you changed most recently at the top. Making something counts as an edit, and so do installing a template, saving a variable and an undo or redo. Restoring a backup starts Last edited over. Anything you have never edited in the app stays below in its usual order. Profiles and Tasks already list by name, so their menu offers just Name and Last edited. Each list remembers its own choice, and nothing moves until you pick one.
- Settings has a New profiles start on switch. Turn it on and a profile you make in the editor is on when you save it. It stays off until you flip it, and templates, imports and copies still start off. Another new row opens Android's page for the engine notification, the one that stays up while automations run, so you can change its importance or sound.
- New `work_profile` state for profiles, which reads `available`, `paused` or `none`. It follows Android's work profile broadcasts, so pausing work apps turns a `work_profile = paused` profile on and resuming turns it off, and the State presets include Work profile paused. The Inspector says when a device doesn't support work profiles, and on Android 15 it says Private Space can't be read, because Android shows it only to the home screen app.
- An Event context's editor now has a Variables this trigger provides section listing what the task it starts can read, with a line on what each one holds, for share, SMS, notification, incoming call and broadcast events. The action editor's variable chips follow the same list. A task that a share profile starts is offered `share_text` and the other share names but nothing from SMS or calls, and a task that only runs on exit or as a fallback gets no event chips. A task no profile uses yet still sees them all, and so does a task another task runs (it can read its caller's event fields) or one started by an Event context with no event picked. Broadcast fields are offered as chips for the first time.
- Task and profile cards say Running while a task runs. The task's own card shows it, also while another task runs it as a sub-task, and so does every profile that runs it on enter, on exit or as its fallback. It goes away when the run finishes or you cancel it. TalkBack reads it with the card's status line.
- Read Setting reads one Android setting by name into a variable. A setting that isn't there reads as empty, and a name Android hides from apps fails the step with a message. A Custom Setting step that only reads (Read Setting To with no value) imports as Read Setting and exports back the same way. One that writes and then reads still imports as a placeholder.
- An Array Push or Pop whose Position is a sum like `%i+1` or `%i-1` imports now. The sum is worked out when the step runs and only its whole part counts, and the step stops when `%i` isn't set. A sum that divides by 0 still imports as a placeholder. Exported back out, the Position is the same sum again.
- An array step that names its array through another variable imports now and runs on that array. With `%list` holding `fruits`, an Array Push to `%%list` pushes onto `%fruits`. Array Set, Push, Pop, Clear and Process and Variable Split and Join all take it. When `%list` isn't set, the step fails instead of guessing.
- Variable Clear removes one field or list item from a variable that holds JSON, like `%json.key` or `%json.list[0]`. It fails the step when the variable is unset or isn't JSON, or the field or item isn't there. An imported Variable Clear of a JSON path (`%json.key`, `%json[key]`, `%json.list(2)`) now comes in as one instead of a placeholder, and goes back out in the same path syntax. A Variable Clear of one array element, `%arr(2)`, imports too. It clears `%arr2` and leaves the other elements where they are. Variable Clear can also clear an element picked as the step runs. `%arr(>)` clears the first one set (`%arr0` counts), `%arr(<)` the last, and `%arr(%idx)` the one `%idx` holds. Steps like that import now instead of staying placeholders.
- `%arr(1,3)` reads the elements it lists, in that order, and `%arr(+;+1,3)` joins just those. An element that isn't set is left out, as in every other array read here. The parts Split Text keeps don't take a list yet, so `%parts(1,3)` doesn't read parts 1 and 3.
- Array searches work. `%arr(#?pattern)` reads the numbers of the elements that match a pattern and `%arr($?pattern)` reads their values, joined by whatever sits between the `$` and the `?`, so `%arr($, ?*at)` gives `cat, bat`. A search that finds nothing reads 0, even on a plain variable with no elements, and `%arr(+;+$?pattern)` joins what it finds with `;`. A number search (`#?`) also finds `%arr0`. The parts Split Text keeps don't search yet.
- A Multiple Variables Set action sets several variables in one step. List the names one per line or split by commas, give the values in the same order, and each name gets the value in its place. A name past the last value is unset. With no values at all and the names on separate lines, each name can carry its own value after the Values splitter (a comma unless you set another), like `%count,0`, and that value is filled in like any other. A single line is split into names at its commas first. Keep existing leaves a variable that already has a value alone. Either list can have its own splitter, and a name built from another variable, like `%item%n`, is filled in first. Each name the step gives a value shows up as a variable chip in the steps after it and on its Flow card. A name that isn't a variable fails the step after the others are set, and Preflight shows that before you run it. Preflight only warns when the name is built from other variables, like `%item%n` or `%Title(lower)`, since they can change before the step runs. A secret written after its name, like `%api_token,abc` on its own line, stays hidden in previews and exports. The run log hides the value given to any name that looks like a secret, including one filled in from another variable, like `%cache_%slot`. When a name is built from a secret variable, like `%cache_%Pin`, its change line hides the value and the step's line in the app log only counts the names. An imported Multiple Variables Set comes in as this step and exports back out. A common Sunrise/Sunset example uses it to copy `%ss_sunrise` and `%ss_sunset` into `%Sunrise` and `%Sunset`, so that example's Time profile gets its times now. Do Maths comes over for a number, a variable or a simple sum like `%x+1`. Anything harder, or a value written after its name, is set as written, and the import says so. An export notes a `{{ }}` template, since that doesn't carry over. Structure Output isn't needed here, since any variable holding JSON can already be read by path. A Do Maths or Keep Existing switch taken from a variable stays a placeholder.
- Airplane mode can switch without Shizuku now. Make OpenTasker the digital assistant app (Setup has a row for it that opens Android's Default apps screen), and Set Airplane Mode turns it on, off or toggles it through Android's own voice command for airplane mode, with the screen off or locked too. Shizuku still goes first when it's running. Being the assistant app means a long press on home or power opens OpenTasker, and you can switch back in the same screen. Android stops talking to the assistant app after OpenTasker is force stopped, so Setup says when that's happened, and picking another assistant and then OpenTasker again brings it back.
- A Get Location step reads where the phone is into `%location_lat`, `%location_lon`, `%location_accuracy` and `%location_age`, or under a name you pick in place of `location`. It waits for a fresh fix (30 seconds unless you set a timeout, two minutes at most), and a fix Android had kept from more than 30 seconds earlier doesn't count. Last known only takes what the phone already has without starting anything. Accuracy makes it hold out for a closer fix. It needs location access, and Background location when a profile runs it. The coordinates stay out of the run log and previews.
- `%arr(+=)` reads every element of an array joined by what follows the `+`, so `%arr(+, )` gives `alpha, beta, cat`. `%arr(+>+2:4)` joins only elements 2 to 4, and `%arr(*)` reads one element at random. Both used to read empty. They work on the arrays Split Text and the array actions keep too, where a form starting with `+` or a lone `*` used to be taken as the text to join with.
- MacroDroid If, Else If, Else and End If now import as real If blocks when they check variables. True or false, a number that's equal, not equal, above or below a value, and text that equals or contains a value all come across, along with MacroDroid's Check case setting. Several conditions joined by And or Or work too, and Break from loop leaves the loop around it. An If that checks something else still imports as a placeholder, and its Else and End If go with it.

### Changed

- Simplified Chinese now covers the 152 strings that were still showing in English, among them the calendar, location, VPN, hotspot and Shizuku script actions, the incoming call trigger, Run Task inputs and the newer Setup rows.
- OpenTasker asks Android for your Wi-Fi network's name only while an enabled profile compares one. Android counts every name it hands over as a location access, and it hands one over each time the signal changes, so a phone whose profiles only check whether Wi-Fi is connected no longer shows OpenTasker using location in the privacy dashboard. For a profile that's off, the Inspector says why the name isn't there.
- The app's wording is more even. Buttons and dialog titles use sentence case, like Create task and Add step, and catalog actions read Toggle Flashlight and Force Stop App. Buttons say turn on and turn off (Turn off power mode) where some said enable and disable, and fields with units name them in parentheses, like Cooldown (seconds) and Radius (meters). The run log, the Inspector and Do Not Disturb go by those names everywhere, in place of Run Log, Context inspector, DND and Zen rule, and engine terms in Setup and the action list became plain words. Separators are a middle dot or an arrow, and an ellipsis is one character. Spelling is American everywhere, so a stopped run reads Canceled. When copying, deleting or moving something fails, the message says what wasn't done and points to Diagnostics, where it used to say only "Operation failed". The run log names each step by its action's name and each running task by what started it, and a template's number field reads like "Whole number from 0 to 100".
- Preflight plays Variable Split and Join and the array actions (Push, Pop, Clear, Process) on its own copy of the variables, so a later step's `%arr(2)` or `%arr(#)` shows what the run would leave there. A Push or Pop whose position came out empty changes nothing, since the run stops it.
- The Play build profile is gone, since this app isn't heading to Google Play. Building with `-PopenTaskerDistribution=play` now stops and says so, and the standard and F-Droid builds keep their SMS and phone-state permissions as before.
- Report a problem now asks for both diagnostic exports, the Diagnostics report (engine health, permissions and any crash log) and, for a problem with a run, the run log's JSON export. Each screen also says in one line what its export holds and that secrets are hidden. The run log's Share button sends the Diagnostics report, which wasn't obvious before.
- Bluetooth nearby can now find a paired phone that isn't advertising, which most phones don't do with the screen off. Every other scan cycle (every third while Bluetooth audio is playing) it asks up to three paired devices from the profile's list to answer, which brings up a short link the scan already counts as a sighting. A paired device that only speaks Bluetooth Low Energy, or one that's already connected, is left alone, and no cycle that runs a full discovery scan asks.
- Send Intent can name a component whose class sits outside the app's package name, which is common when an app's id differs from its code's (AutoJs6 is `org.autojs.autojs6` with `org.autojs.autojs` classes). A Send Intent like that imports now. Written as `package/class`, the package part has to match the step's app. Inside OpenTasker itself, a step can still name only classes under `com.opentasker.app`, as before.
- Importing a task that jumps back over a Wait with a Goto (a poll) now says that a run here stops after 100,000 steps. When the waits are plain numbers it also gives a rough time, so a one-second poll over three steps reads about 9 hours.
- Flow's context cards read like the Inspector now, so a battery check shows as `battery level <= 20` instead of `key=battery_level, operator=<=, value=20`. Sun and day contexts name the moment and the days. A field with a password or token in its name stays hidden. A long state name is cut short the same way a long value is, and a line break in one doesn't split the card.
- A long run log costs less to keep open. Its task filter used to read the whole log again after every run while the screen was up, and startup read it once for each run that was cut off. The database (now version 16) indexes runs by task and by run, so both have far less to read.
- An encrypted backup in the old v1 format now restores only up to 8 MB. That format gets decrypted in one piece, so a big one could run the phone out of memory partway through. A bigger one says it's the old format and names the limit. Backups from current versions use the newer format and can still be as large as before.

### Fixed

- A home screen shortcut to a task kept the task's old name after a rename, and after the task was deleted it stayed live and only said the task was gone when tapped. A shortcut made with Pin now takes the task's new name. One that an earlier version had already left with an old name keeps it, since it can't be told apart from a label you picked. When the task is deleted it turns gray, and it works again if the delete is undone. After a restore, a shortcut whose number now belongs to a different task turns gray too, so it can't run that task, and so does one from an earlier version whose label isn't its task's name. A shortcut in the app icon's long-press list goes away with its task. One published with a label you picked keeps that label, also one published by an earlier version, and comes back after an undo the same way.
- With two tasks whose names differ only in case, like Foo and foo, deleting, renaming or copying one could clear or repoint a step that runs the other. A step or notification button that names one of them exactly now stays with that task, and Preflight previews the task a run would call. Renaming a task by changing just the case of its name also keeps the steps and buttons that name it working.
- A snapshot folder that wouldn't delete old snapshots kept filling up with full snapshots, because the refused delete failed the run and every retry wrote another one. A run that saves its snapshot now counts as done, even when the folder can't be checked for old ones, and Setup says how many old snapshots the folder kept so you can delete them there. One old snapshot that disappears or won't delete no longer reads as the whole folder being lost.
- Setting the phone's clock back could silence a profile with a cooldown for as long as the clock moved, a day back meant about a day of "on cooldown", and shortening a cooldown kept the old, longer one running. A cooldown now never has more than one of its current windows left. Shake triggers had the same problem with the clock and now time their one-second gap from the sensor. So did the Activity context's steps per minute and its change to stationary, which now count time since the phone started.
- Copy and Share on the Diagnostics screen built the report on the main thread. Its reads of engine health, settings and crash logs can stall, and the screen froze while they did. The report is built in the background now, as Refresh already does.
- Clear in the run log filters only reset the date. The status, task and search stayed as they were. Clear now resets all four.
- A task whose name is a number, like "2025", wasn't protected when you deleted it, and renaming it left every Perform Task or Stop Task step that named it pointing at nothing. Those steps run a task by its id when one has that number, and by its name otherwise. Delete, rename and import now read them the same way, so an imported call to a task named "1" keeps reaching it instead of whatever task already has id 1.
- Deleting a task could clear or retarget a notification button bound to a different task, when the button still carried the deleted task's name from before buttons were bound by id. Now only the binding the button uses counts, and an old name has to match exactly, as it does when the button is tapped.
- A media state context that names an app never matched. The playing app's package always came back empty, because OpenTasker asked Android for media sessions the way only system apps may. It now asks through its notification listener, so with notification access on, the app that's playing shows up.
- Picking "All-day busy" on a calendar context and then another preset, like "15 before", kept the all-day filter. The context then only fired before all-day events and never for a meeting. Every calendar preset now sets that filter itself.
- A profile's cooldown started even when its run never did. If the run was refused for too many runs at once, a burst, or a paused profile, was skipped because the task was already running, or was canceled before it began, every trigger for the rest of the cooldown said "on cooldown" though nothing had run, and that lasted across restarts. A run that doesn't start gives the cooldown back now.
- After deleting a project, undoing an earlier edit to one of its tasks, profiles or scenes put the item back in the deleted project, where no list showed it, and undoing the project deletion then failed. Undo and redo now leave items in the project they're in, and a deleted item whose project is gone comes back in Default.
- In the scene editor, dragging an element you'd already touched could undo the move you'd just made to another one, and dragging a selected element could unselect it. Each drag now works from the scene as it is. Dragging also picked up every element you'd dragged before and moved them all. Now a drag moves just that element, unless it's part of a selection. Tap elements to select several, then drag one of them to move the group. With a screen reader, the select action works the same way, so an element can come back out of the group.
- Picking a shorter run log retention could delete held runs, the ones you can still replay, without showing the review first, because the review only counted ordinary entries. It counts held runs now and says how many would go.
- In Diagnostics, a scheduled job's "Earlier run stopped by Android" line no longer starts with a stray space.
- Diagnostics reads in Simplified Chinese all the way down now. Time alarms, app standby, the service types, blocked scheduled jobs, why the app last closed and the health evidence lines were still in English and in the engine's own terms, so they're plain words in both languages. The shared report stays in English, so a bug report reads the same from any phone.
- A Wi-Fi name pattern written as a predicate, like `wifi~Home*`, never started Wi-Fi watching, so its profile couldn't turn on. It does now.
- The Inspector reads in plain words. Its summary says "2 need attention", a reading says "Matched: No" and lists values as "Foreground: com.example.mail" instead of `foreground=`, and empty values are left out. A source that needs setup or is still waiting shows just that one status, and once a source has a reading the second pill says whether it's fresh or stale. Show details lists a context's settings as "Package: com.example.mail" and spells out how the contexts combine, like "All of (Context 1 matches, Context 2 doesn't match)", and the profile list shows settings the same way. A profile whose contexts don't hold right now reads "Not matching", and "Blocked" is kept for one that Android or a pause won't let run. A context the rule turns around reads "not (Context 3 doesn't match)", and when a rule holds while some contexts are off, the summary says enough of them match instead of claiming they all do. When a rule doesn't hold, the summary names the context stopping it, which can be one that matches when the rule needs it not to. Screen readers hear each status once now, since the icon beside the pill no longer repeats it.
- Counts read right for one. A profile card says 1 context, a task says 1 action, and the same goes for the screen headers, the import and export messages, the run log, scenes and backups, in English and Chinese. Before, they said "1 context(s)" or even "1 global variables". Step errors, import warnings and run log notes follow suit, so a step fails with "invalid variable name" for one bad name and a long run log ends with "1 more action". Search results, loop notes in the run log, JSON path errors and backup checks say 1 item, 1 action or 1 table too, and so does the in-app log on the Diagnostics screen, with lines like "set 1 variable" or "1 access point". A task's delete dialog now shows the task's name in quotes, which Android had been stripping.
- An imported Get Location step's note now points at the Get Location step, where it used to say there wasn't one. Get Screen Info's note no longer says OpenTasker can't be the assistant app. Preview leaves the variables a placeholder's note names as written instead of filling them in, and it doesn't check a placeholder's Run only if either, so the step shows as blocked instead of skipped.
- Screen readers now hear what a row's buttons act on. A variable's delete button names the variable, a step's menu names the step, and a scene's buttons name the scene or the element they edit, delete or move. A watched setting's and a project's buttons name theirs too. Info icons beside a message aren't read out anymore, and the Inspector's summary shows an error icon instead of a check when sources need attention. The day buttons in a Day context and the Quick Settings tile's task and icon choices say whether they're selected, where before only their color showed it.
- A restore that failed after its database was already in place, and couldn't put the old one back, could lose its Undo at the next start, and Setup then offered the one from before. The app writes it again now, including when the restore's journal couldn't be finished before the record was written. A restore over no database tries twice to clear an older restore's Undo, so Setup can't offer to go back to that copy. A restore record saved with the wrong type fails that restore cleanly and is cleared, so the next restore works and Setup's backup card no longer trips over it.
- Three Settings rows now say what they do. Release update checks explains that it sends nothing about you or your phone and never downloads anything, Pre-unlock time triggers says what runs before your first unlock, and Global failure fallback says when its task runs. The text was in the app all along but never shown.
- Encrypted snapshots from Settings can be restored now. Pick one under Import and the app asks for the snapshot passphrase, then shows the same review as any other backup before you stage it. A wrong passphrase lets you try again. Until now the restore picker only took a plain database file, so a snapshot couldn't be restored from the app at all.
- Array Push and Pop failed on a Position holding a number with a fraction, like 2.5. They count it by its whole part now.
- A backup restore that failed after the restored database was already in place, with no way to put the old one back, kept the plugin condition grants made for the old database. They're cleared now, as after a restore that works, and if that write fails the next start clears them.
- If the app stopped while a restore review was open, the copy it was reviewing stayed in the app's storage, and for an encrypted snapshot that copy is decrypted. The next start removes it now.
- The messages about a missing or unset snapshot folder said to pick one in Setup. Snapshots are set up under Settings, and the messages say so now.
- If the app stopped in the moment just after a restore put its database in place, before it cleared the plugin condition grants made for the old database, those grants stayed. A restore now keeps its record until the grants are cleared on disk, so the next start finishes the job.
- An imported Custom Setting that flips a setting (its value is `=:=toggle=:=`) used to write that text into the setting itself. Write Setting now flips it. It reads the setting and writes 1 over 0 or 0 over 1, and fails without writing when the setting holds anything else. An Auto Brightness or Display AutoRotate set to Toggle imports now too, the same way.
- Every event profile used to open its own receiver for Locale plugin query requests, one that other apps can send to. Now the whole app shares one, and it only listens while a profile that can react to those requests is running.
- Stopping a profile while its orientation, proximity or activity sensor was still starting could leave the sensor running with nothing reading it. Stopping now waits for that start to finish and then turns the sensor off.
- Tapping Cancel on a restore review while Stage was still saving could wipe the restore it was staging. Backup steps now run one after another, and the Setup card stays busy until the last one is done.
- If the point a restore can be undone to couldn't be saved, the restore used to report success anyway, with nothing for Undo to go back to. Now it puts the old database back, leaves Undo as it was, and logs the restore as failed.
- The copy of the database a restore is staged from was only deleted, so the plaintext of a portable backup could stay readable on the phone's storage. It's overwritten before it's deleted now, after the restore, when you cancel a staged restore, when you decline a backup you inspected, and when a backup fails its checks.
- Two tasks changing the same global array at once, say one popping an element while another pushes one, can't leave a gap in it anymore. The first to finish saves the whole array, and the other's changes to it count as not saved, the same way two tasks setting one global already worked.
- Array forms trim what's inside the parentheses differently. A control character around `%arr(2)` is dropped now, and a no-break space isn't, where it used to be the other way around.
- The `{{ array.found }}` chip that Variable Split, the array actions and Replace Text offer now fills in with their elements (`%found1`, `%found2` and so on) in any field. It only worked in Join Text and For Each before, and came out empty everywhere else. A secret element still marks the value as secret.
- When a saved secret can't be read back (after a restore, or a lost Keystore key), the app log now says how many need entering again instead of naming them. A name built from a secret, like `%Cache_%Pin`, held the PIN. The Variables screen still marks each one. A secret saved by an older version that can't be encrypted on upgrade isn't named in the log either.
- A list position in a variable path, like `%items[1]`, is only the digits 0 to 9 now, with spaces around them if you like. Set Variable and Variable Clear used to read `%items[+1]` as item 1 too, and an XML export then wrote it out as a field named `+1`.
- When a run's global variables can't be saved, or another run saved them first, the run log and app log count a secret global instead of naming it. A name built from a secret, like `%Cache_%Pin`, put the PIN in both logs.
- `%arr(+sep+range)` is pickier about what counts as a range. `%arr(+;+2)` is still element 2, but `%arr(+;+12)` and `%arr(+x+:)` now join with `;+12` and `x+:`, instead of reading element 12 or every element. The digits it looks for are any script's, as on a phone, and a vertical tab or form feed in the separator stops it the same way a carriage return does.
- `%found(#)` reads 0 when `%found` is set but has no elements, and so do `(#<)` and `(#>)`. After Split Text into `%found` and then an Array Clear, or a Replace Text that found nothing, it used to read the first part. On a list Split Text kept, `(#>)` and `(#<)` read 1 and the count, the numbers Array Push and Pop use for it.
- Array Push, Array Pop and Array Process now work on a list Split Text or Match Text kept. They read it as elements 1, 2, 3 and so on, and what they leave is what Join Text, For Each and `%parts(#)` read next. Before, they changed only numbered elements, so Join Text and For Each kept reading the old list. A task run from another one can change its caller's list this way too, and a list too long to number (more than 10,000 items, or a name so long the element names would pass 64 characters) fails the step and stays as it was.
- A huge range on a Split Text or Match Text array, like `%parts(0:2000000000)`, now reads the parts that exist straight away. It used to count through every number in the range first, which held the step up for seconds.
- An imported Search Replace works a little differently now. If the variable isn't set, the step fails and leaves the matches array alone. The variable only changes when something matched, and a result with nothing left unsets it. A Replace With that names a group the search doesn't have, like `$9`, is logged and the variable stays as it was. Before, an unset variable was searched as empty text and written back, and a missing group failed the step. Replace Text has a new Edit the output variable in place switch for this, and the import turns it on. Tasks imported earlier keep the old behavior until they're imported again.
- Always On Display works on Samsung phones. One UI ignores the setting the step used to change and keeps its own, so the step now flips Samsung's switch through Shizuku and checks it afterward, the way it already did on other phones.
- A MacroDroid loop that imports as a placeholder, like Iterate dictionary, no longer leaves its End Loop behind with nothing to close, which stopped the whole task from running. Its End Loop and any Break inside it are placeholders now too.
- MacroDroid local variables stay local when imported. MacroDroid marks them in a field the importer didn't read, so most of them came in as globals.
- Setup no longer asks a profile for grants it doesn't use because of a word inside a state's name or value. A headphones check used to ask for phone access, since "headphones" holds "phone", and a Wi-Fi network named "Phone Hotspot" pulled in phone and activity access too. Each state now asks for what its own key needs, and a context with no key is read by whole words.
- A value typed for a variable named like a secret, such as `%api_token` in Set Variable, no longer shows in the run log's list of changed variables or in the app log. The editor already hid it. A path into a variable, like `config.api_key`, counts too. A `{{ }}` value for one stays out of the step's args and template lines as well, even when the name is filled in from another variable or the template warns about what you typed. In Multiple Variables Set that includes a name filled in from a variable an earlier name in the list just set. Preflight's view of a step hides these values too, along with any template warning that quotes one. Persist hides the value it copies from `%api_token` or saves under a name like `Token`, and any other step that writes a variable it names, like Variable Convert on `%api_token`, hides the new value too. So do the numbered pieces Variable Split makes of `%api_token`, like `%api_token1`.
- A Get Sunrise/Sunset Times step with a typed latitude and longitude no longer shows Needs setup, since it never asks for your location. A typed coordinate that's out of range, like a latitude of 91, fails the step right away and says which one. It used to wait for a location fix first when the other coordinate was left blank.
- A space typed as the splitter or joiner in Split Text, Join Text, Variable Split or Variable Join now stays when you save the step. Saving used to drop it. Join Text then went back to commas and Variable Join to no joiner at all, while Variable Split split on any run of spaces and new lines. Split Text splits on a single space now, where it used to say there was no delimiter.
- Opening the app on the Light theme no longer flashes a black screen first. The main screen drew one frame in the AMOLED theme while it read your saved theme, and now it waits for it, like the setup screens already did.
- Set Variable's line in the app log names the variable the same way however you typed it, so `%color` shows as `$color` like Persist's line does, where it used to read `$%color`.
- A secret read inside a template, like `{{ %Token }}`, no longer shows up in the run log's template warnings or in Preflight. The secret's value was filled in before the template ran, so a warning such as "Missing template value" quoted it. That covers HTTP headers and query lines, Send Intent extras and plugin settings too, a name read with text after a hyphen like `%Token-x`, a changed read like `%Token(upper)` or an item of a secret array, and braces closed by another variable. A secret read outside the braces keeps its warnings. In Preflight, a variable that Set Variable or Multiple Variables Set fills in from a secret is treated as secret too, as runs already did.
- Set Variable on a path written with `%`, like `%config.theme`, `%Config.user.name` or `%items[0]`, works the same as the bare `config.theme` now. It used to fail as an invalid path whether or not `%config` was set. A key read from a variable, as in `%config.%key`, still fills in, and spaces around a path are ignored the way they are around a plain name. Preflight now plays a path write too, so a later step there sees what it wrote.
- Multiple Variables Set and Set Variable no longer print a secret as a variable's name in the run's change list. A name built from a secret, like `%cache_%Pin` setting `cache_1234`, is only counted now, as Multiple Variables Set's app log line already did, and Set Variable's app log line leaves that name out too. So is a word written without its `%` in a names list that looks like it holds a secret, since that may be a value typed on the names line. Other names written with `%` still show, with secret values hidden.
- A Companion device profile can fire now. Android only reports a paired device coming into range or leaving for devices the app asks it to watch, and OpenTasker never asked. It does when you pair a device in Setup, and for devices you paired earlier, the next time the app starts.

## v0.2.96 - 2026-11-12

### Added

- Replace Text has three new options. First match only replaces just the first match. Store matches in array empties the array you name, say `%found`, and puts each match in `%found1`, `%found2` and so on. Only find matches leaves the text alone, so the step just collects them. An imported Search Replace with Store Matches In Array, One Match Only or Replace Matches off now imports as this step, where those used to be placeholders or lose the array with a note. A step that fails still empties the array, whether the pattern is bad or blank or there are too many matches. A list Split Text kept under the same name goes too, so Join Text and For Each read the matches and not the old list. A Search Replace still comes in as a placeholder that says why when any of its switches comes from a variable. Ignore Case and Multi-Line from a variable used to come in switched off. It's also a placeholder when its Replace With reads an element of the array it fills, like `[%found1]`.
- A Variable Clear action unsets a variable, so it reads as never set again. Turn on Pattern matching and it clears every variable whose name matches, like `%item*` for a whole array or `%stdout/%stderr` for a list, globals included unless Local variables only is on. The list a step like Split Text keeps under a cleared name goes too, so `%parts(#)` reads 0 after clearing `%parts`. Leave the name empty to clear every local variable, and turn on Clear all variables to clear every global too, saved ones included. The name is read as written, so `%which` clears `%which` itself and not the variable it names. In a task run by another one, only that task's own copy goes, and the task that ran it keeps its value. A global it clears stays gone after the run. An imported Variable Clear comes in as this step now, where clearing a pattern or everything used to be a placeholder, and exports write it back. A Variable Clear with Local Variables Only and no pattern used to be a placeholder for a global like `%Kept`. The import clears it now, since that switch only counts with a pattern.
- A task run by another one can hand a value back. Give Stop a value, and the Run Task step that ran it stores that value in the variable named in its new "Store the returned value in" field. Only the task that ran it directly gets the value, a secret stays secret, and a task that ends without a value leaves the variable as it was. Turn on "Clear it before the task runs" and the variable is emptied once the task is found, so a task that returns nothing leaves it unset instead. Only the asking task's own copy is cleared, so a task further up keeps its value of that name. When the name is an array element like %item1, changing %item afterward leaves the outer task's array alone too. An imported Reset Return Variable turns it on, and exports write it back. A name there that isn't a variable, or one that comes out empty, fails the step before the task runs. The preview hands the value back too, but not when the run would fail the task it ran. Return and Perform Task's Return Value Variable now import this way instead of with a note, and exports write them back. Return's Local Variable Passthrough doesn't come over, and neither do Perform Task's Limit Passthrough To and Allow Overwrite Variables. The import notes each one.
- Play Sound, Say and Beep can play on the Ringer or Notifications stream as well as Music and Alarm. They use the ringer or notification volume and go quiet when the phone is on vibrate or silent, and Do Not Disturb can silence them too. A Play Ringtone step usually plays on Notification, and an import keeps it there now, along with Ringer, where both used to come over on Music with a note. Exports write them back.
- A Stop Task step stops another task while it runs. An imported Stop with a task named comes over as this step, where it used to be a placeholder, and exports write it back as Stop. Naming the task it's in ends that run right there, like a plain Stop, and its other copies stop too. A task that isn't running is fine, the step just moves on. When the stopped task was running as another task's sub-task, that step fails and says what stopped it. A run of the same task that's still waiting for its turn isn't stopped and starts once the slot frees up. The preview warns when the task can't be found and ends where a run would, and a step that names no task stays out of an XML export, since it would read back as a plain Stop.
- New Resume Sound, Play/Pause, Rewind and Fast Forward steps send those media keys to the app that's playing or played last. Media Control's Play, Toggle Pause, Rewind and Fast Forward commands import as these steps, and they export back out as Media Control.
- Notify Sound imports as a notification with its title and text. Its sound, icon, number, priority and repeat settings don't come over, and the import says so.
- Delete File imports as the delete file step, and the delete file step exports back out as Delete File. Like Read File and Write File, its path is looked up inside OpenTasker's own folder. Shredding and Use Root don't come over, and the import says so when they were set.
- Turn On imports as the wake step, which turns the screen on through Shizuku. Its Block Time doesn't come over, and the import says so. The wake step exports back out as Turn On with the default Block Time.
- Stay On imports as a settings write to Android's stay on while plugged in setting, keeping the same mix of AC, USB and wireless power the step picked. A global setting needs secure settings access, which you grant once from a computer, and import review calls it out like every other settings write.
- Reboot imports as the reboot step when it's set to Normal, and the reboot step exports back out as Reboot. Recovery, Bootloader and Shutdown stay placeholders that name the mode, since this step only restarts the phone. It runs through Shizuku, and import review calls it out before the profile can be turned on.
- Array Set imports as Variable Split, which has a new Values field. Given Values, it splits that text instead of the variable's own value and clears the old items first, the way Array Set does, and with no splitter it splits on spaces and new lines. A Variable Split with Values exports back out as Array Set.
- Auto Brightness and Display AutoRotate import as the settings write step, switching the matching system settings. Off and on come over. Toggle stays a placeholder, since that step writes the value it's given and can't flip what's there. A Set value taken from a variable stays a placeholder too. Both need Modify system settings, which you grant from Setup, and import review calls them out like every other settings write. The brightness step here turns Auto Brightness off to set a level, so an imported Display Brightness now says that.
- Get Clipboard imports as the clipboard read step, filling `%cl_text`. The HTML text, URI, image URI, MIME types and extras it also fills don't come over, and the import says so. On Android 10 and newer this app can only read the clipboard while it's open and in front, so a step that runs in the background fails with that reason. The clipboard read step exports back out as Get Clipboard too, with a warning when it reads into a name other than `%cl_text`, since Get Clipboard always fills that one.
- Sound Mode imports as the ringer step now, and the ringer step exports back out as Sound Mode with Ignore DND ticked. Every mode carries over as it is. With Ignore DND off, this app doesn't put Do Not Disturb back the way it was after changing the mode, so the import says Do Not Disturb may change along with it. A mode taken from a variable stays a placeholder, since that variable holds a number and this step wants the mode's name.
- Variable Subtract imports as a real step now. Like Variable Add, it rounds a value like 2.5 to a whole number first and counts from 0 when the variable isn't set, and one that subtracts another variable or wraps around stays a placeholder that says so.
- A Text Length action counts the characters in some text and stores the number. Test Variable, whose one type is Length, now imports as this step instead of a placeholder, and exports back out as Test Variable. The count is taken after variables are filled in, so a `%name` that was never set counts as the 5 characters it's written with, and so does one a Variable Clear unset.
- A Set Wallpaper action changes the home screen, the lock screen or both to an image you pick with Browse. Two new templates put it on the At sunrise and At sunset presets, so the wallpaper can switch between a day image and a night image. They work from the latitude and longitude you type in and don't need location access.
- Sun contexts can wait for twilight. The presets add civil, nautical and astronomical dawn and dusk, and the new Sun elevation setting takes any angle in degrees, like -4 for the blue hour. The Inspector and profile cards name the twilight. Far enough north in summer the sun never gets that low, and the context just doesn't fire that day.
- Profiles can react to Health Connect. State contexts read steps and exercise minutes since midnight, the latest heart rate and sleep from sessions that ended in the last 24 hours, with presets like 10,000 steps today. A night that a watch and a phone app both logged counts once, minus the time the watch saw you awake. OpenTasker checks them in the background every 15 minutes, or less often if you set it on the context, and it only reads. Setup has a Read Health Connect row, which says so plainly on a phone that can't have Health Connect. When Health Connect refuses a reading, or reads fail twice in a row, the context stays off, inverted or not, and the Inspector says why.
- Locale plugin actions and the Plugin context have a `Set up in the plugin` button. It opens the plugin's own settings screen, hands back what you saved last time, and fills in the config JSON and description for you. It finds settings screens that skip Android's default category too, like the Termux plugin's, and says why when it can't open one. A value that's still a variable, like `{"int":"%count"}`, reaches that screen as text rather than emptying the whole form.
- XML imports bring over eight more actions: Variable Add, Variable Clear, Variable Section, Variable Search Replace, Interrupt Mode, Return, Send Intent and In-Call Volume. Search Replace and Variable Add were among the most common placeholders in real exports. Anything one of them can't do here, like clearing one key of a JSON variable or sending an intent to a `file://` URI, stays a placeholder that says why, and so does a Variable Add that wraps around. A Search Replace whose pattern anchors on `$` comes in with a warning, unless Multi-Line or an inline `(?m)` already covers that `$`, since an imported pattern's `$` was written to also match just before a final line break and OpenTasker's only matches at the very end, so a pattern for the last number in a command's output can come up empty. Going the other way, an XML export now writes every volume stream as its matching volume action, where only media volume used to make it across.
- XML exports carry HTTP requests as an HTTP Request action, the older HTTP Get and HTTP Post actions included. They used to be left out of the file. Headers, query and body go out redacted like every sensitive value in an export, so you fill them in again after importing the file. The export also says what the format can't hold, like a request that should only go over Wi-Fi, or a response variable other than `%http_data`.
- Arrays work. Variable Split, Variable Join, Array Push, Array Pop, Array Clear and Array Process come over from imports as real steps, and they keep the items in `%arr1`, `%arr2` and so on. Array Process has all 14 operations. Its number sorts go by the first number in each item, so `b5`, `a3c` and `1x` come out as `1x`, `a3c`, `b5`, and items with no number go last. Steps read them too: `%arr(#)` counts the items, `%arr(<)` is the last one, `%arr(2:4)` joins a range with commas and `%arr(%i)` reads the item at `%i`. A For loop over the array's name goes through its items. Variable Split was the most common placeholder left in real exports, and across the exports we test against the placeholders went from 989 to 799. An array named through another variable, like `%%list`, still comes in as a placeholder. If a Push or Pop takes its position from a variable that isn't set, the step stops with an error instead of using the first item without saying so (Preflight warns about it, and marks the step blocked when it's a global like `%Pos` that nothing in your tasks could set first), and `%arr(%i)` is empty while `%i` isn't set (so is `%arr(%a:%b)` while either end is unset). When a step pops or clears a global array like `%Log`, the removed items stay gone after the task ends. Exports write all six back as the same actions.
- A Time context's start or end can be a global, like `%Sunrise` to `%Sunset`. That's how the usual sunrise and sunset profiles work: one task saves the times in globals, and the Time context reads them. The window moves once the task that changes the global finishes, since that's when OpenTasker saves globals. A global can hold a time like `6.42` or `18:05`, or seconds since 1970, of which only the hour and minute count. When it holds anything else the context stays off. An inverted one stays off then too, since an unset `%Sunrise` doesn't make "not daytime" true. If the globals can't be read for a moment, the context keeps the times it read last and tries again shortly, waiting longer while the failures keep coming. XML imports and exports keep these windows, and the Inspector checks them against the globals' current values, shows the times it read and names any global that holds none. The editor and the Inspector flag a local like `%sunrise` and a bound that isn't a variable name at all (`%1x`), each with its own note. A simulation takes such a start as 6:00 and an end as 18:00, and says so.
- Variable Convert comes over from imports as a real step, with all 32 conversions. That covers bytes to kilobytes, megabytes or gigabytes, seconds to a date and a date back to seconds, Celsius and Fahrenheit, inches, feet, pounds and miles, URL and Base64 encoding, binary and hex, MD5 and SHA-1, case changes, HTML to text and JSON encoding. They round so that 1572864 bytes is `1.5` megabytes. The result can replace the variable's value or go into another variable, and it stays hidden when the value it came from is a secret. A value the conversion can't read stops the step with an error. `12.30 am` reads as half past midnight. A Convert of an array item like `%list(2)` stays a placeholder, and so does one whose conversion is picked by a variable. That leaves 2 of the 30 Variable Convert steps in the exports we test against as placeholders. Exports write it back as the same action.
- A Beep action plays a tone at the pitch, length and loudness you set, on the music, alarm, ringer or notification stream. An imported Beep comes over sounding the same, so a frequency of 1852 arrives here as 463 Hz, and exports multiply it back. A Beep set to wait for Do At Time comes in beeping right away, with a note saying so. One whose stream comes from a variable beeps on Music, and the import note names that variable. An export warns about a Beep pitch outside the 0 to 10000 Hz it can play.
- Go To and Anchor actions. Go To jumps to a step number, which can come from a variable like `%step`, or to the first step with a given label, and the label wins when both are set. Anchor does nothing, so it's a place to hang a label. With a condition on it, a Go To back up the task makes a loop. Jumping out of a For or a Try ends it, and jumping back onto a For starts it over from its first item. A Go To that can't land (no step with that label, a number past the end, a variable that's empty, or a jump into the middle of a For or Try that isn't running) stops the task with an error saying which. Its Jump to choice can also send it to the top of the For Each it's in, which moves on to the next item, out of that loop, or to the End If of the If it's in. Those act on the innermost loop or If around the step and win over a number or label, and one with no loop or If around it stops the task. Preflight follows the jump and blocks the same ones, except that it stops following, with a note, when the target is a variable it has no value for yet. XML imports bring over every kind of Goto, along with Anchor and each step's label, so a labeled Goto still finds its spot. Exports write them back and fix the numbers for steps the export leaves out, with a warning when a jump lands on one of those. An Anchor saved with the name it shows keeps that as its label, so a Go To to `Anchor` finds it. A step number or label that comes from a secret stays hidden in the error and in Preflight.
- For Each can loop over a list of values instead of an array: plain values like `apple,pear`, ranges like `1:10`, `4:0` or `0:8:2`, a variable like `%fruit`, a range with a variable end like `1:%arr(#)`, and array parts like `%arr()` or `%arr(2:4)`. Variables are filled in and then the list is split on commas, so a variable holding `a,b` gives two items, while a whole `%arr()` keeps each of its items as they are (and gives nothing when there's no such array). The variable chips work here too, and they add their reference as one more item after a comma. The list is read once, when the loop starts. A named array wins over the values, and a range counting in steps of 0 or with a number over 15 digits stops the task with an error. A loop variable made from a secret stays hidden in the Run Log and in Preflight, which loops over the same items. The editor asks for an array or values when a For Each has neither. XML imports bring For over a range or a written-out list across as these values, where they used to need a whole array, so a task imported before this with a For like that needs importing again. Exports write the values back, with a chip's array or variable written as `%names()` or `%count`, and warn about any other `{{ }}` part since an exported For won't fill it in.
- A step can be turned off without deleting it. Its menu on the task screen has Turn off and Turn on, and a step that's off is dimmed with a line saying runs skip it. A run passes over it and the Run Log says why, Preflight shows it as skipped, and it keeps its number, so a Go To by number still lands where it did. An imported step that was switched off comes over switched off, where it used to run. A switched-off Stop used to end the task early, and a switched-off step this app can't do kept the whole task from running and its profile from being turned on. An If, Else or End If that's off no longer opens or closes a block, so the steps inside it run every time. Setup, lint and an imported profile's review leave out what only a step that's off would need, and it doesn't keep a Try from retrying. Run this action still runs a step that's off, since you asked for it. Exports mark those steps off too.
- Profile Status action. It turns a profile on or off by name, or flips it, and the name can come from a variable. A name matches exactly first and then ignoring case, and two profiles with the same name make it stop with an error instead of picking one. It won't turn on a profile the app itself wouldn't turn on from the profile list. That covers one still waiting for its review, one whose tasks call each other in a loop, one that would fight an active profile of the same priority over a setting, and one that changes system settings before OpenTasker is allowed to. An imported profile's review lists the action under device control. An imported Profile Status comes over as this action, where it used to be a placeholder, and exports write it back. A Set field held in a variable still comes over as a placeholder.
- Imported plugin steps come over as plugin steps. That covers 176 steps from 25 plugins in the exports we test against, AutoInput, Kustom and Auto.js among them. Each one keeps its settings with their types, its description and how long the step waits for the plugin to finish. A setting OpenTasker can't send (a nested bundle, say, or a number that isn't finite, or one past the size limit) leaves the step a placeholder that names it. So does the Keyboard action, which isn't a plugin.
- Plugin steps wait for the plugin to finish and get back what it sets. The Termux plugin's `%stdout` and `%stderr` land in the task, and a plugin that reports a failure fails the step with its `%errmsg` and puts its code in `%err`. Plugins that refused to run without this work now. The timeout field is how long to wait, from 0 (send it and go on) up to 30 minutes, and a plugin that asks for a longer wait on its settings screen fills it in. A step left at 5 seconds that runs a longer Termux command now fails with a timeout instead of passing before the command finished, so give those a longer timeout.
- Built-in variables fill in. Among the clock ones, `%TIME` is `09.05` and `%DATE` is `7-4-25` in the US, and `%TIMES`, `%TIMEMS`, `%DAYW` and `%DAYM` work too. The device ones are `%BATT`, `%SCREEN`, `%BRIGHT`, `%DTOUT`, `%UPS`, `%SDK`, `%DEVID`, `%DEVMAN`, `%DEVMOD` and `%DEVPROD`, plus each stream's volume level in `%VOLA`, `%VOLC`, `%VOLD`, `%VOLM`, `%VOLN`, `%VOLR` and `%VOLS`. With location permission, `%LOC` and `%LOCN` give the GPS and network providers' last fix as `latitude,longitude`. `%PACTIVE`, `%PENABLED` and `%TRUN` list the active profiles, the enabled ones and the running tasks between commas (`,Home,Car,`), and stay unset when the list is empty. `%TRUN` includes a task another task runs once it's allowed to start, and renaming a profile shows up in the lists right away. A profile held back by a higher priority one that you then edit leaves `%PACTIVE` until it matches again. An unnamed profile or task gets a name on import, so it shows up in those lists. Conditions, `{{ TIME }}` templates and the preview read them, and a Variable Split of `%TIME` on `.` gives the hour and the minute. OpenTasker has always let a task set one of these, so a value you set under one of their names still wins until you set it to nothing, and Preflight warns about the step that sets it. Built-ins this app doesn't fill in yet, like `%LIGHT` and `%LOCSPD`, stay as written, and an XML import names them for each task that reads one, unless a step in that task sets it first, the way HTTP Request sets `%HTTPD`. In the 48 exports we test against, 79 of 562 tasks read a built-in. Of those, 63 only read ones that fill in now, 9 get the import note, and the other 7 set the built-in they read themselves.
- A Get Sunrise/Sunset Times action fills `%ss_sunrise`, `%ss_sunset`, `%ss_solar_noon` and the civil, nautical and astronomical dawn and dusk, each in seconds like `%TIMES`, plus `%ss_sunlight_duration` in minutes and `%ss_day_or_night`. Give it sun elevations, one per line or split by commas, and `%ss_custom_morning` and `%ss_custom_evening` list when the sun passes each one. Leave the latitude or longitude blank and it uses the phone's location, which needs location access, and leave the time blank for today. A variable prefix other than `ss` renames every output. An imported Get Sunrise/Sunset Times comes in as this action and exports back out, with a warning when the prefix isn't `ss`, since the exported action always fills `%ss_`.

### Changed

- Deleting a task, profile, scene or variable happens on the first tap now, with Undo in the message that pops up. There's no "Delete task?" dialog first. A task that a profile, another task or a scene still uses still opens the dialog that asks whether to point those at another task or clear them, and deleting a project still asks where its items should go.
- Undo in that message just puts things back, and so does the Undo you get after removing a step, a context or a scene element, or turning a step off or on. The "Review what actually changed" dialog still comes up for Undo and Redo picked from the menu on a task, profile or scene.
- A quick double tap on Delete in the scene list, a scene's elements, a profile's contexts, the variable list or "Settings to warn about", or on Revoke under "Locale execution grants", takes out one item now. Before, the second tap also took the row that slid up into its place.
- If whatever used a task stops using it while the "point those at another task or clear them" dialog is open, the task still gets deleted. It used to close the dialog and leave the task there.
- An imported step that stays a placeholder on purpose now says why in its import note. Scene steps say scenes aren't imported. Java steps say imported code doesn't run here. The others name what's missing, like the JavaScript engine or the camera. Run Shell points to saving the command as a script you approve and running it with Run Shizuku Script. Button and Back Button say there's no step that presses those keys, Wait Until says the wait step only waits a set time, and Ask Permissions points to Setup. Lots more now name what's missing too, like Popup, Menu, Call, Set Alarm and SQL Query. Get Location points to the location condition, and List Files says the list files step here puts file names in one variable rather than an array of paths. Simple Match/Regex and Parse/Format DateTime name the variables they'd fill. Get Battery Info points to %BATT, and Turn Off points to the screen off and lock steps.
- A variable with no value now stays as written. `Battery %BATT` used to come out as `Battery ` and now reads `Battery %BATT` until something sets it, and a link with `%C3%A9` in it keeps its escapes instead of losing them. Is Set and Isn't Set still ask whether there's a value, so they work as before. Comparisons change, though. `%par1 ~ %*` is true when a task was called without `%par1`, which is how imported tasks check for that, and a Perform Task that passes an unset `%where` hands on `%where`. `%a != %b` is now true while both are unset, and `%x ~ *` matches an unset `%x`. If one of your tasks counted on getting a blank, an Is Set check does that job. `{{ }}` templates still come out empty when there's no value. An Array Push or Pop position written as an unset variable still stops the step with the same message, and so does a Go To with nothing else to jump to (one that also has a step number goes to that step). The preview of a task that calls another now gives the called task its inputs, so a `%par1` check there comes out the way it does in a run. Built-in variables this app doesn't fill in yet, like `%LIGHT`, show as written too. Across the 48 exports we test against, 176 of 562 tasks read a local variable that no earlier step in the task sets (plugins and profile events set some of those), 52 read `%par1` or `%par2`, 71 read a built-in variable or global that nothing in the export sets, and at least 90 conditions use Is Set or Isn't Set.
- Matches and Doesn't Match conditions (`~` and `!~`) follow a fuller set of pattern rules. A `/` separates choices, so `%SSID ~ home/work` matches either one. A `+` stands for one or more characters, a `!` at the very start turns the answer around (`%app ~ !*chrome*`), and a pattern with no capital letter ignores case, so `%WIFI ~ on` matches `On` too. Before this, `*` was the only special character and case always counted. A `/` meant as a real slash, like in a folder path, now splits the pattern in two, and an empty pattern matches nothing. Of the 173 Matches and Doesn't Match conditions that come over from the 48 exports we test against, 69 have an all-lowercase pattern and none uses `/` or `+`. Imported Matches Regex and Doesn't Match Regex now come over as their own `~R` and `!~R` conditions, where they used to become a plain `~` with a note, and a `~` pattern that starts with `~R` is a regex too. A regex only has to match part of the value. One that uses lookahead or a backreference never matches here, and the import says so. All 16 regex conditions that come over from those exports run as they are, and exports write them back the same way.
- Room moves to 2.8.5, WorkManager to 2.12.0, the Compose BOM to 2026.09.00, core-ktx to 1.19.1 and androidx.transition to 1.7.2. Macrobenchmark and the baseline-profile plugin drop the last pre-release in the graph for 1.5.0, JaCoCo moves to 0.8.16, and Bouncy Castle, which only the tests use, goes to 1.86. The APK no longer packages `work-runtime-ktx`, an empty artifact since WorkManager 2.9.0 moved its Kotlin extensions into `work-runtime`.
- androidx.tracing moves from 1.3.0 to 2.0.5. Nothing here calls it directly, but WorkManager, Activity, core and Startup do, and every 1.3.0 call they make is still there in 2.0.5. It brings androidx.collection 1.6.0 along with it.
- SQLCipher moves from 4.18.0 to 4.20.0, which puts the encrypted database on SQLite 3.54.1.
- The Android Gradle Plugin moves from 9.3.2 to 9.5.1.
- The Gradle wrapper moves from 9.7.1 to 9.9.1. That picks up Gradle's fixes for three high-severity advisories on the build machine, two where the daemon could deserialize untrusted data (GHSA-xwqc-3h47-hg64, GHSA-mvvg-497x-hmj8) and one where Gradle kept using a repository after its TLS handshake failed (GHSA-j5m7-59rp-24f5).
- Releases are set up for F-Droid's reproducible builds (#29). Each one now attaches `OpenTasker-v<version>-fdroid.apk`, the F-Droid build signed with the same key as the regular APK. F-Droid can rebuild it from source, check that its copy matches byte for byte and ship our signed file, so moving between F-Droid, GitHub and Obtainium won't take an uninstall.
- Release APKs no longer carry the Git commit they were built from or Google's encrypted dependency list. Native libraries go in exactly as their libraries ship them instead of being stripped by whatever NDK the build machine has, and the release baseline profile is now part of the source. Any one of these made a build from source come out different from ours.
- The public keys that sign our dependencies now live in `gradle/verification-keyring.keys`. A fresh machine used to download them from public keyservers, which don't reliably have them (Error Prone's never came back), and the build stopped before compiling anything.

### Security

- Other apps can't fake an NFC tap anymore. Tags now come in through an entry only Android's NFC service is allowed to open, and OpenTasker ignores a tag handed to it any other way. Before this, any installed app could fire your NFC profiles or finish an armed tag write without a tag. Turning the phone or reopening OpenTasker from Recents also no longer runs the last tag's profile a second time.
- OpenTasker remembers the signing key of Termux and of each Locale plugin the first time it sends them anything, and stops sending to one that's been reinstalled under the same name with a different key. Before this, an app swapped in under Termux's package name would have received your approved script commands. Setup lists an app whose key changed with a Re-approve button for when you meant to switch builds, and Diagnostics lists every pinned app. Apps you already use get pinned on their next run, so nothing changes for one that stays the same, and a key rotated the official Android way keeps working.
- A Locale plugin condition set to one of a profile's contexts stops answering when Undo, Redo or a backup restore puts a different context in that spot. It used to go on answering for whichever context landed there. Saving a profile already ended those conditions, all of them at once, and now it only ends the ones whose context moved, changed or went away, so adding a context at the end leaves the rest working.
- Send Intent's extras can't be added to by a variable anymore. The field was filled in as one block of text and then split into lines, so a notification title holding a line break could add an extra you never wrote, like `evil=bool:true`. Each line you wrote now fills in on its own, and if a variable puts a line break into one, the step stops and says so. Preflight blocks that step too.
- HTTP Request's headers and query get the same protection. A variable with a line break in it could add a header the step never had, like an `Authorization` line, or an extra query parameter. Now the step stops instead, in a run and in Preflight. The older HTTP Get and HTTP Post steps are covered as well, and so is Download, which sends its headers and query the same way.
- A plugin step's settings can't be changed by a variable anymore. They were filled in as one block of JSON, so a variable holding a quote could break the settings or add one the step never had. Each value now fills in on its own, as plain text, so one that happens to start like a condition, `(a) ? b : c`, goes out as written. A value written without quotes, like `{"count": %COUNT}`, gets a number, true or false when the variable holds one, and plain text otherwise. The plugin API's own entries, like the list of variables a plugin sets, never get filled in. A plugin that names the settings it wants filled in, through `VARIABLE_REPLACE_KEYS`, only gets those, and setting names stay as you wrote them. Preflight fills them in the same way. Settings that only turn into JSON once a variable fills in, like a whole set of settings kept in one variable, don't get filled in anymore, and Preflight says so. A plugin step whose settings nest thousands of levels deep now stops with a message instead of crashing.
- JSON nested thousands of levels deep can't crash a task anymore. A template reading a JSON path, `%json.path`, Set Variable writing into one, Read Data, Home Assistant Webhook, UnifiedPush messages and the update check now count how deep it goes first and refuse it past a limit real data never gets near. Set Variable into a path of a variable like that fails and leaves the variable alone instead of replacing it. A MacroDroid or OpenTasker import with a value right after a closing bracket, like `[0][0]`, is refused before it's read, since that shape got past the depth limit, and so is a MacroDroid import that tried to hide its depth behind `//`.
- A Locale plugin's answer can't get OpenTasker to build one of its own classes anymore. The variables a plugin sends back and the settings it saves are read so only Android's own types can load. A variable OpenTasker can't read is named in the run log and the plugin's result stands. On Android 13 and newer the rest of its variables still come through, while older versions read them all at once and drop the whole set. A plugin setup that hands back a setting OpenTasker can't read is refused. Before, one value like that turned the plugin's OK into a failure with nothing returned, and a value nested deep enough could crash the app.
- The same goes for the other places another app hands OpenTasker data, like a broadcast or push your profile listens for, a share, a Locale condition check or plugin query, a Locale host firing a task, the automation commands and Termux's script results. Their extras are read so only Android's own types can load, and a real sender never needs more than that. On Android 13 and newer only the extra that can't be read is lost. When that's the shared text or file itself, or a value inside a Locale plugin's settings, the share or query is ignored. Older versions read every extra at once, so there a broadcast still fires without its extras and the rest are ignored. A Termux result that can't be read now times out like one that never came, where before it could crash the app.
- A Locale condition on a variable now answers only the comparison you set up. The saved settings live in the host app, and one that rewrote them could change the operator or the expected value and work out what the variable holds, one guess at a time.
- Local database backups and crash logs stay out of device-to-device transfers. A backup is sealed with a key that never leaves the old phone, so the copy could never open, and a crash log is written before redaction.
- Logs and exports hide more credentials. Only a bare `password=` or `token:` was caught, so `api_key=`, `access_token:`, `client_secret=` and the quoted fields of a JSON reply reached exported run logs in the clear.
- A value can't change what a condition asks anymore. An If or a loop that compared `%sms_body` had the message pasted in before the condition was read, so a text reading `true ||` could turn false into true, and one that named another variable could read it. Conditions are split into their parts first now and each side is filled in after that, and the run preview agrees with the real run on these. Two small changes come with it: `%empty != word` is true when the variable is empty, and a variable on its own works as a ternary's condition.

### Fixed

- Join Text with its array written as `%parts` joins that array now. The name used to be filled in first, so after Split Text it looked for an array named after the first part, and after a Variable Split one named after the split text, and joined nothing. If a task picked the array through another variable, with `%which` holding `parts`, write `{{ which }}` instead.
- Variable Split and Array Clear drop a list Split Text kept under the same name. It used to hide the new elements, so after Split Text into `%parts` and a Variable Split of `%parts`, Join Text and For Each still saw the old parts.
- A step set to carry on after an error, inside a Try with no Catch, no longer makes the End Try fail. The Try now stays open until its End Try, so the steps after it run. The same goes for a step like that inside a Catch, when the Try around it has no Catch of its own.
- The task preview now fills in %FLOW_ERROR_CAUGHT like a run. It reads "true" once a Catch takes a failure and "false" after a failure nothing catches, so a step that checks it shows the right branch.
- The task preview now follows Try and Catch the way a run does. It used to play the Catch steps even when nothing in the Try failed, and after a step that would fail it kept going through the rest of the Try instead of moving to Catch. A failure inside the Catch steps, or inside a Try that has no Catch, now shows up as one the task doesn't get past.
- A task that got stopped just as it finished, by the stop button, an Abort existing run or a Stop Task step, could lose its Run Log entry and the globals it changed, and stay unfinished in the execution journal. A stop that comes too late now leaves the finished run alone, and it's logged like any other. A stop that reaches the task while it's still working through its steps ends it the same as before.
- An XML export could write a Perform Task or Stop that names its task by number, like `12`, and the file then pointed at a task called 12. A step names its task by number once the task it calls is renamed, or once the task it called was deleted and its steps were pointed at another one. Exports now write that task's name. A number that doesn't match a task in the export stays as it is, and the export warns about it and names the task the step is in. An XML import also keeps a call to a task named with a number, like `5`, on that task, where it could land on whichever task had that number as its id.
- A plugin condition in a profile was asked without the description its setup saved, so a plugin that tells its conditions apart by that text, like primitive FTPd's server running check, never answered. It's sent now. A plugin that asks to be checked again is also asked as soon as any check already under way is done, where its profile used to wait for the next 30 second poll, and one that keeps asking is checked at most once a second. primitive FTPd names its settings screen under a different key in that request than most plugins use, and that key is read too, so its profile catches up right after the server starts or stops.
- The clipboard read step came back empty instead of failing when OpenTasker was on screen but another window had the focus, like the other app in split screen or the pulled-down notification shade. Android only shares the clipboard with the focused app, so when it comes back empty and no OpenTasker screen has the focus, the step now fails and says so. It fails the same way while one of OpenTasker's own dialogs is open, since an empty clipboard and a hidden one look alike from there.
- A Variable Add imported from now on rounds a value like 2.5 to a whole number before it adds. It used to add to the decimal as it was, so 2.5 plus 1 came out 3.5 instead of 4. Tasks imported earlier keep adding to the decimal until they're imported again.
- The `round` template function stopped a whole task when the value was the text "NaN". It leaves the value empty now, like the other number functions do, and so does a value too big to be a number, like Infinity, which used to come out as 9223372036854775807. The older `%x(/round)` form left the whole text it was in unfilled when the value was NaN, other variables included. It gives back NaN now, the way `%x(+1)` does.
- An "If" or "Run only if" that used Is Even or Is Odd was dropped on import. Now those come in as `is_even` and `is_odd`, which also work in conditions you write yourself, and export writes them back out. A value that's empty or isn't a number is neither, and 2.5 counts as odd. The value has to be a plain number already, the same as the other number checks, so `%ind+1` or an unset variable is neither.
- An imported "If" or "Run only if" with several conditions joined by And or Or came in as just its first condition. Now the conditions come in together, grouped by precedence (Or2 and And2 bind tighter than Or and And), and exporting writes them back out with their joiners. The import stops reading a list at a missing joiner or condition number, with a note. A list that uses Xor, or a condition that can't be joined here without changing its meaning (one holding && or ||, a {{ }} template or a bracket it doesn't close), is dropped with a note, and that step runs without a condition until you give it one. Export also reads a comparison the way tasks run it, so `%x ~ (a == b)` keeps `(a == b)` as its pattern instead of being split at the `==`.
- An imported condition keeps its right side whole. A regex holding `&&`, like `x&&y`, comes in wrapped in a `(?:...)` group so it stays one regex, and so does one with spaces at its start or end, which keeps them. If that group takes it past 256 characters, the import says it never matches here. A Matches or regex check holding another comparison sign, like `%html ~ *<b>*`, used to be read as two comparisons and never held. Now everything after the match sign is its pattern. A pattern or text this app would read as two conditions, like `yes||no`, or one holding a `{{ }}` template, is dropped with a note instead of coming in as a different check. A condition with nothing on its right comes in as the check it settles to, so Not Equals, Doesn't Match and Doesn't Match Regex always hold and the rest never do. Spaces at either end of a text comparison's right side are trimmed with a note, since this app doesn't compare them.
- Matches with a pattern that's just the word for on or off in the phone's language, like `Ein` in German or `On` in English, now also matches the value `on` or `off`. Only the exact word counts, so `ein` or `Ein/Aus` don't.
- An imported Wifi Connected context with a network name pattern, like `home/work` or `!Office`, now comes in as that pattern and matches the whole name, instead of turning the profile off. A name with no capital, like `home`, matches any case. A Notification event's title and text come in as patterns too, matched against the whole title or text, and both go back out as the same text. The state editor's operator field takes `~` for a Wi-Fi name pattern, and the trigger simulator tries one with a name it matches. While Android is hiding the network's name, a name or pattern doesn't hold and neither does its Not, so `!Office` can't turn on while you might be on Office. A name with spaces at its start or end stays out with a note, since the whole name counts. The check for two profiles fighting over a setting knows a pattern like `+5` can match more than one network, so it still warns when the other profile is on one called 15. It also knows a network's name means connected, so profiles on `connected` and on `Home` get the warning, and profiles on `disconnected` and on `Home` don't. A name or title holding a variable, and a notification's subtext, messages, other text or category, still turn the profile off with a note.
- A profile with an exit task and no enter task never ran at all. Now nothing runs when its contexts match, and the exit task runs once when they stop matching. The profile editor has a None choice for the enter task. Profiles that only have an exit task come in from an import that way instead of being skipped, and go back out the same way. A one-shot profile like this is used up when its exit task runs. An event can't stop matching, so a profile with an event context and no enter task now gets a blocking warning instead of saving and never running.
- Conditions in an export from an older version, which numbered its comparisons differently, now import as the comparison they were. One of the 48 exports we test against is that old, and 62 of its conditions come over. Its less-than checks used to come in as Matches and its greater-than checks as Doesn't Match, its Matches and Doesn't Match as equals and not equals, its equals as a pattern match, and its regex checks didn't come in at all.
- Saving a change to any profile, or starting the engine again while it was already running, ran the enter task of each profile that was already on a second time. That doesn't happen anymore. A profile you didn't edit carries on exactly as it was, and so does one where you only changed its name, tasks, priority, cooldown or run limits. If you changed when it matches (say its contexts or grace period), it stays on until its contexts have been read again, then turns off and runs its exit task if they no longer match, like a Time window moved away from now. Before, it stayed on with no exit task until it matched and stopped matching again. A context that can't be read yet, like a location still waiting for a fix, keeps it on for 3 minutes at most. An edit that makes it wait for an event turns it off right away and runs its exit task.
- A step that set a variable to nothing, like a plugin returning an empty `%stderr`, showed that change as a raw `Var:` line in the run's summary instead of in the step's Variables set box. A template that came out empty did the same with a `Template:` line. Both stay with their step now.
- A NOT group in a profile's context logic no longer turns the profile on when the context under it has no value yet. That covers a Time bound read from a `%Sunrise` that isn't set and a Health reading Android refused, along with a state the app hasn't read since the profile was turned on. Those count as unknown now, so NOT of them stays off, the way a single inverted context already did. A profile like that which was already on turns off while the value is missing and comes back on once it's read again. The profile inspector shows them as unknown, and Simulate says why the profile stays off.
- A Locale host checking whether one of your profile's contexts is satisfied heard "no" while that context had no value yet, or after its source stopped. A host condition that's inverted turned on from that. It hears "unknown" now, the answer the Locale condition API has for it, and a context that's really false still answers "no". Asking whether a whole profile is active works the same way. A new profile, or any profile right after the engine starts, answers "unknown" until its contexts have been read, then "no" if they leave it off. A profile waiting for an event answers "no" right away.
- The profile inspector could show a profile as on while it was really off, or the other way around. A source that stopped or lost a permission counted as false there, while the profile itself keeps using the last value that source sent. And a plugin condition took another plugin's answer, or the same plugin's answer for a different setting, as its own. The inspector now works each context out the way profiles do, and says so when a stopped source's last value still counts or when the latest plugin answer was meant for something else.
- A plugin step showed "Needs setup" forever, even with its plugin installed and set up, and tapping it did nothing. The pill now shows only while the plugin isn't installed, or when an update gives it two receivers of the same kind, since the step can't tell which one to send to.
- Turning a profile on with OpenTasker's `SET_PROFILE_ENABLED` broadcast, from a Send Intent step for example, gets the same checks as turning it on in the app. It used to only stop an import still waiting for its review, so a profile whose tasks call each other in a loop could be switched on that way without the review the app asks for. The broadcast also changes only whether the profile is on. It used to save the whole profile as it read it, so an edit saved in the same moment could be lost, and a profile deleted in the same moment came back.
- Tasks with more than ten steps import in the right order. The XML file sorts a task's steps as text, so step 11 comes right after step 2 in the file, and the import kept that order. A long task came in scrambled, with step 11 running right after step 2. That hit 21 of the 48 real exports we test against.
- An XML import says when a Say, Play Ringtone or Music Play step used a stream this app doesn't have, where it used to come over on Music without a word. The note names the variable when the stream came from one.
- A sunset or twilight context fires once a night when dusk comes after midnight. Far west in a time zone in early summer, nautical dusk slides past 00:00, and it used to be read as that same morning. So the profile fired twice a few minutes apart and then ran every later night at the next night's minute. Each crossing now lands on the date it really happens, and a window or offset that runs past midnight keeps belonging to the night it started.
- A step that names its variable like `%Mode`, the way imports do, sets Mode every time. Once Mode held a value, the next run wrote to a variable named after that value instead, so an imported counter or Set Variable stopped changing after its first run. Preflight shows the same variable a run would set. Send Intent's result variable takes `%res` the same way, where it used to stop the step with an invalid name. A result variable no run could keep, like a bare `%` or `_res`, stops the step and says so, where it used to send the broadcast with nowhere to put the answer.
- Plugin settings now reach the plugin with their real types. Every value used to go out as text, so a plugin that reads a number or a switch (the Termux plugin checks for a number version code) saw nothing and ignored the request. Plain JSON values are still sent as text, and a value like `{"int":3}` or `{"boolean":true}` goes out as that type.
- Some plugins, like the Termux one, find their settings where they look for them. OpenTasker only sent them inside the plugin's settings bundle, but the Termux plugin reads which script to run straight off the request, so it logged that the executable was empty and ran nothing. OpenTasker now sends the settings both ways.
- XML exports now write contexts in the format's own fields, so the file can be read back. Day and App contexts use them, and so do Power, Headset Plugged, Display State, Battery Level, Wifi Connected, Device Boot and Notification. Anything the format can't hold exactly is left out, and the export names it along with its settings. Its Day has no Invert switch, so "not Monday" goes out as the other six days, and an inverted time window stays out. A profile that fires on either of two contexts gets a warning too, because an exported profile needs all of them. Files that use those states and events now import too.
- Profiles keep their on/off switch through XML import and export. A profile switched off in the file used to come in switched on, and an export never marked a profile off, so one you'd turned off here, or one that lost a context the format can't hold, came out running. Exports now mark those profiles off, and imports read that mark. A profile set to switch itself off after a few more runs comes in on, with a note that its run limit stayed behind.
- An XML export leaves out a profile that would have no context left, like one that only runs outside a time window, and names it in the warnings. A profile like that made the whole file fail to load ("no Profile found"). The profile count in the export message no longer includes it.
- The Needs setup pill on a task's action goes away once the permission it waits on is granted, and it's checked again each time you come back to the app. It used to stay on every action of that kind, granted or not. Notification actions wait on the Notifications permission, Wi-Fi scan on location (all the time, since profiles scan in the background) and Nearby Wi-Fi, Bluetooth toggle on Android 12 on Bluetooth connect, and Write Setting on Write Settings or the secure settings grant depending on its table. An SMS trigger now asks Setup for Receive SMS rather than Send SMS. Volume actions on Android 17 and actions no grant can settle (scripts, a VPN app) keep their pill.
- An OpenTasker bundle's Capability review says Ready for an action whose permission is already granted, the same way a task's actions do. It used to say Needs setup on Show Notification with notifications allowed.
- The Run Log picks up a new run on its own while you're on the first page. It used to keep showing old entries until you tapped Refresh. Once you've scrolled further back the list stays put, so nothing moves under you.
- The Run Log names a step you never gave a label after its action, like Show Notification, the way Tasks does. It used to title it with the action's id, `notify.show`.
- Flow does the same, so an unlabeled step reads "Step 1: Set Brightness" instead of "Step 1: brightness.set", and TalkBack hears that name too.
- Setup explains why a Bluetooth device nearby context asks for Bluetooth connect: a paired device that's already connected, like a car or headphones, often doesn't show up in a scan.
- The Inspector and profile cards show a state check the way it reads, like "Bluetooth device nearby = Car", where they used to show "key=bt_near, operator==, value=Car".
- An import that's over the size limit says it would add too many tasks, profiles, variables and scenes. It used to say "entities".
- Import JSON opens the bundle's import review. It used to open "Review community share" first, with share fields like the slug and screenshots that mean nothing to someone importing a file. Anything the share check would block (an action that can't run here) still blocks the import.
- When an imported file can't be opened, the reason stays on screen until you dismiss it or something else needs the spot, like the next message or a deleted task's Undo. If the Undo comes up before the reason ever showed, the reason follows it. A damaged or cut-off XML or MacroDroid file says so, and the catch-all message points to Diagnostics, where the details are logged.
- Pasting something too long for the paste box now says the end was cut off and points to the file import, instead of sending the cut text on to fail as damaged.
- A paste over about 16,000 characters shows as a character count with a Clear button instead of filling the paste box, since laying out a big export in the box could take more than a minute. Review import still reads all of it.
- Preflight's missing setup line now reads the live grants, so it stops listing what Setup already shows as done.
- Preflight names a variable that Persist Variable made global the way a run does, so `mode` becomes `Mode` there too. It used to become `MODE`, and a later step reading `%Mode` showed it empty. A global name that comes out blank stops the run, and Preflight no longer shows the variable as set there.
- Tapping an action's Needs setup pill opens Setup on the access it's missing. Setup only lists access for enabled profiles, so a task you run by hand used to point at a row you couldn't find.
- A state context set to charging stays on while the phone is plugged in but the battery isn't taking charge, like when a battery protection limit holds it at 85%. It used to switch off there.
- Play Sound opens a file with a # or ? in its name. The path used to stop there, so the sound never played.
- On Android 17, Setup's Shizuku row explains that the original Shizuku may not start there, names the thedjchi fork that supports it, and says to turn wireless debugging back on after a reboot, since OpenTasker can't. The README says the same.
- A failed NFC tag write says what to do next, like holding the tag still and trying again, or checking Diagnostics when the tag keeps refusing. It used to show the tag's raw exception, such as IOException. The widget's run messages, the Locale plugin's task and condition pickers, and the names OpenTasker gives share drafts and workspace exports can now be translated too, and they come in Chinese.
- On Android 16 and later, Setup shows a Read NFC tags row when you have an NFC profile and Android isn't handing tags to OpenTasker. Its button opens the system page to allow it. Without that, scanning a tag did nothing and nothing said why. The Inspector and diagnostics report say so too.
- A diagnostics report lists special access (exact alarms, display over other apps, modify system settings, usage access, installing apps and Do Not Disturb) the way Settings has it. It used to read the install-time flag, so exact alarms showed as denied while they worked and Do Not Disturb always showed as granted. A permission the phone doesn't know, from a newer Android or an app that isn't installed, now says it isn't defined instead of denied, and other apps' permissions keep their full names.
- App triggers keep running when usage access was granted with `adb shell pm grant`. OpenTasker used to count only the Settings switch, so it paused app triggers and Setup listed usage access as missing while Android was serving the data.
- The Locale condition picker no longer freezes for up to 30 seconds when it's opened right after a backup restore. If the database still isn't back by then, the condition and task pickers close instead of crashing.
- After Split Text or Match Text, `%parts(#)` counts the parts again and `%parts(2)` or `%parts(%i)` reads one of them. Both actions also set `%parts` to the first part, and that made every one of those forms give the first part instead. A range like `%parts(0:1)` joins those parts with commas, and an index held in a variable with a stray space still reads its part. These arrays count from 0, so `%parts(1)` is the second part (that's what lets Match Text's `%var(1)` be the first group). Writing the variable as `%parts` in the step's field now stores the same array as `parts`, where it used to keep it somewhere `%parts(#)` couldn't see. And once a Variable Split has made `%parts1`, `%parts2` and so on, those win even after the split deletes `%parts` itself.
- A task run with no parameters doesn't see its caller's `%par1` and `%par2` as its own `%par` array anymore. `%par(#)` there used to count the caller's parameters, and an Array Pop on `%par` would take them away from the caller.
- A trigger simulation no longer calls its events pinned. It builds each one from the context itself, but its notice, its per-context results and its summary all said pinned.
- Some sensor contexts show a value before anything has been measured: Activity starts at "stationary", Speed at 0, Tethering at off below Android 16, and Bluetooth Near with nobody nearby. A profile you edited while it was on could read that as real and turn off and back on, running its exit and enter tasks, and a profile you just turned on could run its enter task off it. Those first values no longer count until the sensor reports. Activity and Tethering settle within about 30 seconds and Speed with the first fix after the source starts, or about a minute after that when the phone isn't moving. With no fix at all, as with only GPS on and the phone indoors, Speed waits until one comes in. Bluetooth Near counts a device as away only after about 6 minutes of scanning, so a new "not near" profile takes that long to turn on. A Bluetooth scan that fails as it starts doesn't count toward those 6 minutes, and Speed doesn't read the silence from a location provider you just turned off as standing still. A sensor that starts over, as when Bluetooth comes back on or the location providers change, can't flip a profile with its stand-in either, so the profile keeps its state until the sensor reports again, for up to 3 minutes (8 with Bluetooth Near), going by time since the phone started so a clock change doesn't shorten it. After that the context counts as unknown, so a sensor that never reports again, like a Bluetooth scan that keeps failing, can't hold a profile on for good, and its stand-in can't turn one on either. The same wait now covers any new profile with an inverted context, so "not in Maps" waits until an app has been seen, and a Locale host asking about a context that hasn't been read hears unknown.
- A backslash before a variable escapes it. `\%name` in any field is written as the text %name, `\%%name` puts a percent sign before the value (just the percent sign while it's unset), and `\\%name` puts one backslash before it. That last one holds in a regex or a JSON body too, so to keep two backslashes right before a variable there, write three. The backslash used to stay in front of the filled-in value, so an imported Search Replace that wrote `\%found1` stayed a placeholder, and one with `\%` in it came with a warning. In `<`, `>`, `<=`, `>=`, Is Even and Is Odd an unset or empty variable now counts as 0, so `%count < 5` is true before `%count` is set. An imported Variable Set with Do Maths on does the same. Those comparisons also read a number by these rules: spaces don't count, `0x1F` is hexadecimal, a trailing `f` or `d` is fine, and both sides are rounded to 10 decimal places, so `0.30000000000000004` is no longer more than `0.3`. `NaN` and `Infinity` aren't numbers there, and neither is an exponent with a sign, like `1e+5`. Every kind of space is dropped, a no-break space on a scraped value or a line separator in the middle included, while a zero width space still keeps a value from being a number.
- An imported condition that uses the maths Equals or Not Equals now compares numbers, so `5.0` equals `5` and an unset variable counts as 0. It used to come in as a text compare. With no math equals here, it's written as a pair of checks, `(%x <= 5 && %x >= 5)` or `(%x < 5 || %x > 5)`, and an XML export writes that pair back as the maths Equals or Not Equals, unless a side holds `&&`, `||` or a `{{ }}` template, which the exported math can't read. A Not Equals with nothing on its right side always holds, while one with only spaces there never does, and neither does an Equals with a blank right side. A lone Equals or Not Equals guard with `&&`, `||`, a `{{ }}` template or an unmatched bracket in a side can't be written as a pair, so it's dropped with a note.
- An App context that watches several apps, which an import can bring in, can be opened and saved. The editor used to reject the comma-separated list as an invalid app.
- A scene element that can't be drawn now says something like "Image unavailable" on the overlay. It used to show a raw [IMAGE] tag.
- The scene image field no longer shows a repair error while it's still checking the picture.
- The Locale condition editor now opens right under the variable you tap, keeps what you typed when you rotate, says why it can't save, and Clear really does clear the selection.
- The widget, Quick Settings and Locale setup screens show a spinner while they load. They used to claim you had no tasks for a moment, and Setup's script count did the same.
- The widget, Quick Settings and Locale setup screens wait for your saved theme before they draw, so they no longer flash the wrong one.
- The Quick Settings tile setup screen makes room for the keyboard. With a long task list the whole screen used to slide up, taking the title off the top and leaving the field you were typing in partly under the keyboard, and Save tile stayed out of reach until you closed it.
- Removing device admin from Setup now waits until Android has finished before updating the row, and tells you if it didn't work.
- Screen readers now hear the right label on search clear buttons, the watched setting switches and the secret variable switch, and scene errors show a warning icon, so they no longer depend on color alone.
- Watch a setting turns off at the 64 rule limit and says why. A 65th rule used to vanish as soon as you saved it.
- Project name errors now say what's wrong (empty, too long or already taken) in place of a generic failure.
- New scenes show the allowed width and height, and a size outside that range is flagged. It used to change when you saved, without a word.
- The header counts on Variables and Scenes now match the selected project, like the list under them.
- A stray tap outside the template, scene element, context logic or watched setting forms no longer throws away what you typed, and context logic survives rotating the phone.
- A template that can't be installed keeps its form open with what you entered, and tapping Install twice no longer adds it twice.
- Saving a profile that could set off its own trigger now tells you it was left off and why. It used to say the profile was saved and then switch it off without saying why.
- The cooldown field says the limit is 3600 seconds and flags a bigger number while you type, not after you tap Save.
- Tapping Save twice on a new task, profile or project no longer creates two of them.
- Opening a variable or scene from search only happens once now. The editor used to pop back open whenever the list changed, and a scene hidden by the search box was never found.
- Watched settings brought in by a bundle import now show up right away, and editing the list afterwards can't wipe them.
- A Say action that gets interrupted now ends right away. It used to hold its task for up to 10 minutes.
- A sub-task cut off by the step that started it now reports the limit that really ran out, not the budget of whatever it happened to be doing.
- A scene showing an image from another app no longer freezes OpenTasker while that image loads.
- XML export now tells you what it couldn't carry over, like secret variables it left out or a State comparison the format has no place for. Inverted contexts stay inverted in the file.
- XML imports now read Day and App contexts correctly and keep each context's Invert switch. A profile that loses a context it needs comes in turned off, with a warning, so it can't run more often than it did where it came from.
- Incoming call events no longer miss the next call after the last profile watching for them gets switched off mid-ring, and the known contact check now finds work profile contacts.
- A Quick Settings tile whose task was deleted now shows that it needs a task and opens setup. Tapping it used to flip the tile and run nothing.
- A home screen widget goes back to its task when you undo deleting that task. It used to stay stuck on the missing label until you set it up again.
- Profiles that depend on the phone being locked now notice a delayed lock. With a lock timeout set, the phone kept counting as unlocked after the screen came back on at the lock screen.
- An all-day calendar event keeps matching until your day ends. West of UTC its stored end passes hours before local midnight, so in New York it dropped out of the calendar query at about 7 or 8 in the evening and a Calendar profile ended early.
- Scene buttons and Locale plugin fires start their tasks again. Both send a broadcast that only apps holding OpenTasker's automation permission may receive, and OpenTasker declared that permission without asking for it, so Android dropped the app's own broadcast.
- Scene buttons, the home screen widget and the Quick Settings tile no longer write two errors to the system log every time they run a task. OpenTasker tried to hand back a result that only a Locale plugin host waits for, and Android complains when nobody asked for one.
- A run started from outside OpenTasker isn't marked failed when its request arrives twice at the same moment. The second copy got past the duplicate check, was refused further down, and that refusal overwrote the status of the run that was still going.
- Connect or Disconnect VPN no longer takes credit for a tunnel it can't vouch for. When a VPN was already up and you asked WireGuard or Tailscale to connect, the run log said that tunnel had come up. It now says a VPN was already connected and that it can't confirm it's the one you named. Disconnecting when nothing was up says there was nothing to bring down.
- Run Termux Script, Run Shizuku Script, Lookup Contact and the Home Assistant webhook get the time they're allowed. The engine stopped the first three at 60 seconds and the webhook at 120, so a script with a two-minute limit, a contact picker left open for a minute or a webhook on its last retry was reported as a timeout the action itself never hit.
- The local release gate no longer runs its device tests on every phone and emulator adb can see. It uses the one attached device, or the one you name with `-Serial`, and stops before building when there are several and none is named.
- The local release gate finishes again. Since the release certificate check went in on September 30, the release staging step couldn't be saved to Gradle's configuration cache, so every gate run failed after all its checks had passed.
- The local release gate sets its own Gradle memory. It compiles Kotlin, runs lint and drives the device tests in one Gradle process, and a smaller class-metadata limit in a user-level `gradle.properties` (which beats the project's) made it run out three tests in.
- The device test for Lock Device turns the screen back on when it's done. Locking also puts the screen to sleep, and on a device without a PIN every screen test that ran after it started on a dark screen and failed.
- The device test that compiles the app's regexes on Android's engine passes again, and the credential redaction patterns now have device tests of their own. The test's pattern list took the first line of a pattern split across several lines for the whole thing, so it failed on a fragment, and the redaction patterns, which are built from shared pieces, never reached it at all.
- The app now ships Guava 33.7.2. Health Connect support had brought in Guava 32.0.0, which has a published advisory (GHSA-xxph-c9ww-hj94) about some of its collections allocating huge arrays when they read crafted serialized data.
- The release gate's dependency check finds a jar that a library's module file serves from another version's folder, the way Guava's Android build points at its JVM jar. It used to report that jar's upstream evidence as missing and stop the gate.

## v0.2.95 - 2026-11-07

### Added

- OpenTasker speaks Simplified Chinese, a full translation contributed by coolLitterBear (#24). Pick it under Android's per-app language setting, or it follows your phone.
- Run Task has an Inputs section. Each input becomes a variable in the task it runs, so a shared "Weather" task can read `{{ city }}` from whichever task called it. A lowercase name stays inside that task and a capitalized one sets a global. The engine already passed these along, but until now the only way to add one was to edit an exported bundle by hand.
- An incoming call can start a task while the phone rings. The task gets `{{ event.incoming_number }}` and `{{ event.incoming_known_contact }}`, and the profile can match strangers only or part of a number. Reading the number takes a new Call log permission, which Setup asks for. A hidden caller, or one nobody could check, never counts as a stranger.
- Two new templates search an unknown caller's number on a site you choose (#19): `Search incoming phone numbers` puts a Search button on a notification, and `Search incoming phone numbers automatically` opens the search right away. Both take an address like `https://duckduckgo.com/?q={number}`.
- Notification buttons can open a web address, with the same allowed links as Open URL. Tapping one works from the background without any extra permission.
- A new `urlencode` template filter makes a value safe to put in a web address.
- A new Bluetooth device nearby context turns a profile on when a device you name is close by, even if it never connects (#25). You can use its name or address, and the Inspector lists what's around. Pairing a phone once lets Android recognize it after its address changes.
- A new Connect or Disconnect VPN action turns a WireGuard or Tailscale tunnel on or off, and two new templates use it to drop the VPN on your home Wi-Fi and bring it back when you leave (#16). Neither app says anything when it ignores a request, so the action watches for the VPN to change and tells you what to check when it doesn't. Templates can now carry an exit task, which is what makes the "bring it back" half work.
- A new Toggle Wi-Fi Hotspot action turns the phone's hotspot on or off through Shizuku on Android 11 and newer. It only reports success once Android says the hotspot changed, and when it can't, the run log says why, whether that's a carrier's plan check or a phone without tethering. The WiFi Tether action in XML files now imports to it and exports from it.
- Play Sound and Say have an Audio stream choice, Music or Alarm. On Android 17 a task started in the background can't be heard on Music, and Android lets it through on Alarm once exact-alarm access is granted in Setup. Alarm follows the alarm volume, so it's opt-in. The alarm stream comes across on import and export.
- Each Shizuku action's Setup note now says what it can do to your phone, like dropping every connection or restarting without asking.
- A new Run Shizuku Script action runs your own shell script as the Android shell user, so it can do what `rish` or adb can (#15). Approve the script's path and SHA-256 under More > Settings first. OpenTasker reads the file once, checks the hash and runs those same bytes, so swapping the file after the check gets you nothing. Output goes into the same capped variables as a Termux script, and the Shizuku kill switch stops this too.
- The README now says OpenTasker doesn't use an accessibility service, so Android's Advanced Protection limit on those services doesn't touch it. It also got a cleanup pass for wording.

### Security

- Text from outside the phone can't run as a template anymore. A variable filled by a text message, a web response or a broadcast could hold `{{ API_TOKEN }}`, and forwarding it through `%sms_body` read that as an expression, so the secret's real value went out with the message and a condition could be steered the same way. What a variable holds now stays plain words, and templates you type into an action work as before.
- The build moves to Kotlin 2.4.20 and KSP 2.3.12. Kotlin 2.4.20 fixes CVE-2026-53914, where the compiler could be fed a tampered build cache. OpenTasker has only ever built with a local cache, so no released APK was exposed, and now a build from source isn't either.

### Fixed

- A Termux script that works when you type it can fail from OpenTasker, because Termux starts these runs with a plain PATH and doesn't read `.bashrc` or `.profile`. A `rish` you added to your PATH comes back as not found (#15). The run log now says that when a script exits with code 127, and every failed script's entry says where its error output went. The `Approved Termux scripts` card mentions it too.
- The file actions' sandbox now refuses a symlink whose target is missing. The check asked whether the path existed first, and that follows the link, so a dangling one slipped past it until the write itself.
- When Shizuku was ready, the only control on its Setup row was an arrow labelled `Review app settings`, and tapping it turned power mode off. The row now has a `Disable power mode` button that says what it does.
- XML import read several actions wrong, which real exports made obvious. For had its variable and its list swapped, Display Timeout read hours as minutes, and Launch App could take the Data field as the package. A variable or a sum in a number field (Perform Task's priority, Wait, volume) got dropped, the Toggle choice on the on/off actions was lost, and HTTP Request read its method from the wrong list. It also understands Lock, Kill App, Send SMS, Custom Setting, Bluetooth, Airplane Mode, Read File, Music Play, Media Control and the older HTTP Get and HTTP Post, which used to arrive as placeholders. Imported profiles still start disabled and wait for your review.
- XML export now writes what the format expects. The Log action used to go out as code 905, which the format reads as Location Mode, so it's reported as skipped instead. Playing a file, the media keys, on/off actions, Display Timeout, Wait and app fields all use the right layouts now, and Wi-Fi, Bluetooth, Airplane Mode, Lock, Kill App, Custom Setting, Send SMS, Read File, Write File and Set Clipboard export too. If you re-import an XML file an older OpenTasker exported, check any For and Display Timeout actions, because those were written the old wrong way.
- Bluetooth connect and disconnect triggers couldn't fire on Android 12 and older. The permissions Android 11 and older ask for weren't declared, and the way the receiver was registered shut out the Bluetooth app's own broadcasts on anything below Android 13.
- A task started by a text message can read it (#27). The profile could match on the sender or the words, then the task got none of it. It now gets `{{ event.sms_sender }}`, `{{ event.sms_body }}`, `{{ event.sms_kind }}`, `{{ event.sms_message_count }}` and `{{ event.sms_subscription_id }}`, and a Notification trigger hands over `{{ event.notification_package }}`, `{{ event.notification_title }}` and `{{ event.notification_body }}`. All of them show up as chips in the action editor. An HTTP Request forwards the real text, while the run log and any held trigger keep a placeholder for who wrote and what they said. Only the phone's own telephony service can deliver a text to OpenTasker now, so another app can't start one of these tasks with a fake message.
- MacroDroid backups import (#30). The token limit that protects imports was hit by any whole-app `.mdr` of more than about 1.5 MB, and a password-protected `.emdr` was read as broken JSON. A MacroDroid file now gets a limit that fits a real backup, while what it converts into stays under the ordinary limits, and an `.emdr` asks for its export password and opens. When any import goes over a limit, the message names that limit. MacroDroid's `Fill Clipboard` action now comes across as `clipboard.set`, and if its text holds magic text the review says that part won't be filled in.
- Shizuku and its forks can reach OpenTasker (#22, #26, #31). OpenTasker never declared the small provider Shizuku uses to hand an app its connection, so Setup said Shizuku wasn't running even with the service up, and no elevated action could work. Setup also insisted on the stock Shizuku manager app, which shut out Sui and the forks, so a running service now counts however it got there. `Open Shizuku` opens Shizuku instead of its App info page, and Setup tells you when the permission was granted or refused. An elevated action that can't reach Shizuku, or finds power mode off, now tells you what to do about it in the run log.
- OpenTasker's Shizuku helper process now ends when it should. Shizuku asks it to stop when OpenTasker closes, updates or has power mode turned off, but the helper was listening for the wrong signal, so each one stayed running as the shell user until Shizuku restarted, and every restart added another. A script still running at that moment gets stopped with it. Helpers left by older versions go away the next time Shizuku restarts.
- The airplane mode action now turns the radios off. It used to write the setting and report success, which moved the switch on screen and left the modem and Wi-Fi on. It goes through Android's own airplane mode command now, and on a version without that command (Android 8) the run log says the change didn't happen.
- Setup and Settings no longer crash the app as they open on Android 8 to 12 phones that can pair companion devices, which includes Galaxy phones (#20, #21, #23). If one of Setup's checks fails on a particular phone, even because that phone's Android build lacks the call it makes, its row now says "Couldn't check" and the rest of the screen carries on. The same goes for the list of paired devices.
- A time trigger that can't be delivered no longer wakes the phone every five seconds to retry. Recovery now waits 5 seconds, then 30, then 5 minutes, and after that leaves it to the engine's own watchdog.
- On Android 17, a Temporary State action that changed the volume or the ringer now puts it back afterwards. The restore ran without the automation service's permission to change audio in the background, so Android refused it and the phone stayed at the temporary level.
- The home screen widget, the launch screen and the notification accent use the app's current colors. They were still on the old sage palette.
- Flow shows what a State context watches. Every one read `key=<redacted>`, because the field that names the state looked like a secret to the display filter.
- The import review counts what it is importing. A bundle of three profiles and three tasks read "across 6 profiles", and now says 3 profiles and 3 tasks.
- Picking a project no longer hides a profile whose task lives in another project behind the first-run screen, and the header counts match the list under them.
- Three removals no longer happen silently. Deleting a watched setting in the Inspector or revoking a Locale grant in Settings shows what was removed, with Undo. Removing a companion device names it and says how to add it back, or says so if Android refused. Undo puts back only what's still missing when you tap it, so a watched setting added in between isn't lost, and a grant whose task was deleted stays gone.
- Variable, scene and project-name editors stay open until the save is accepted. A refused save, like a duplicate name or a secret the keystore wouldn't take, used to close the dialog and lose what you typed. Move up is off on the first project and Move down on the last, where they used to report a move that never happened. A double tap on Save makes one scene, not two, and moving projects quickly can no longer leave two of them sharing a place in the list. The next move tidies up any that already do.
- The context editor says which field is wrong. A time like 25:00 or a latitude out of range greyed out Save with nothing marked.
- Setup and Diagnostics no longer flash "Ready" or a red "Needs attention" for a moment before they have checked anything.
- The Inspector no longer flashes "Context inspector unavailable" as it opens. It waits for your profiles to load and says there are none only when that's true.
- Diagnostics says so when its health check fails or hasn't answered after 15 seconds, and offers Retry. It used to read "Loading" forever.
- Stopping an import or a preflight no longer reports it as failed. Stop used to show an error and write one to the log for something you asked for.
- Times in the run log, the Inspector and Diagnostics follow your phone's date order and 12- or 24-hour clock instead of always reading like 2026-09-26 18:40:00.
- A backup taken while tasks are running is a clean copy. It used to copy the database file while other writes could still land in it, so a busy moment could leave a backup that failed its integrity check or mixed two points in time without saying so.
- Play Sound on the Alarm stream was muted on Android 17 when a trigger started it in the background, even with exact-alarm access, and the run log still said it played. Android only honors that access once its audio server has refreshed its record of it, and a media player never asks it to. Play Sound now requests audio focus first, which does.
- The actions that open an app, a link, the home screen or an activity intent logged success when Android had silently blocked them in the background. They now log a failure that names the setting that fixes it, Overlay access in Setup. The contact picker and the app archive confirmation stop right away for the same reason, where they used to wait on a screen that never opened. A home screen widget or shortcut tap can still open them without that setting. A Quick Settings tile tap needs it, even though Android's docs list tiles as allowed.
- A Quick Settings tile with no task went dead once you backed out of its setup screen, because Android ignores taps on a tile marked unavailable. It now stays tappable and says `Tap to choose a task`.
- The Reboot action handed Android the word `false` as its reboot reason, so the phone recorded `reboot,false` as why it restarted. It now restarts with no reason given.
- A restore keeps the database it replaced, including whatever the app wrote just before it closed, and Setup offers to roll back to it. That copy and the file from a restore that failed were missing from every list and count, so they sat at full size until app data was cleared.
- At a large font size or in a short window, dialogs cut off whatever didn't fit with no way to reach it. The task editor's `Run both` and `Wait` choices were out of reach, and so was the app picker's search box. Dialog bodies scroll now, and the action number badges in a task grow with the text instead of clipping it.
- In a short window at a large font, the keyboard covered every match in the app picker while you typed. The keyboard's search key now puts it away and scrolls down to the matches.
- Sharing something to OpenTasker no longer takes the app down if Android refuses to start its engine at that moment. The share stays queued and the engine picks it up the next time it runs.
- Every task started from another app wrote a warning with a stack trace to the system log, because the receiver read the protocol version number as if it were text. It now reads only the variable extras.
- On a tablet or another wide screen, the header covered the top of the side navigation, so there was no way to open Profiles or Tasks. The navigation starts below the header now.
- Setup called Screen recording Ready on phones older than Android 15, where that trigger can't fire at all. The row is gone there. Setup now shows a card naming each enabled profile that waits on something a newer Android added: camera or microphone use before Android 11, a broadcast from one named app before 14, screen recording before 15, and Advanced Protection or Bluetooth key changes before 16. The Inspector says the same on that profile's card. Those profiles used to sit there never firing, with nothing in the run log to say why.
- TalkBack read every bottom tab twice ("Tasks, Tasks"), and the More menu, the Create variable, Create Scene and Add Element buttons and a few card headers did the same. Each Re-trigger behavior choice in the profile editor said its own name twice, on screen as well, and now says what it does. Each screen's title got read a second time from the icon beside it. The Profiles search box announced itself as "Search variables" and the Tasks one as "Search task or message". The Run Log search box has a label now, its filter button says Show filters instead of Expand, and the script allowlist cards count approved scripts instead of reading "0 action(s)".
- After a template sent you to Setup, the "Finish setting up your new automation" banner stayed for the rest of the session and kept saying the template needed access, even with every item on the screen marked Ready. It goes away once nothing the template needs is still pending.
- The Flow screen's summary showed a check mark next to its issue count. It shows a warning sign when there are issues now, and TalkBack no longer reads "Flow" from that icon.

### Changed

- Setup now lists Display over other apps for any enabled profile that opens an app, a link, the home screen or an intent, since without it Android drops those from the background and says nothing.
- The Install section of the README lists the release signing certificate in the form AppVerifier reads, and a release build now refuses to publish an APK signed with any other key.
- Text throughout the app drops its long dashes. Ranges read "1 to 5", and separators use a dot.
- Before a release is tagged, `tools/smoke-old-api.ps1` installs it over the previous release on Android 8 and Android 10 emulators set up like a Galaxy phone and opens every screen. Any crash stops the release. This is the check that would have caught #20.
- The main screen's view model hands the Run Log and the Setup card's backups to two classes of their own, and a test holds it under 2,000 lines. Nothing changes on screen. It was two lines short of its size limit, so the next feature on any screen would have failed the build.
- The launch screen says what it's waiting for, like restoring a backup or encrypting an older database, instead of only spinning.
- The external intents guide no longer tells Home Assistant Companion users to send `RUN_TASK`. Only apps signed with OpenTasker's own key may send it, so Android refused Companion without a word. The guide now shows the token-checked `PUSH_EVENT` route with a `push` profile, says where Android 17 records a refused broadcast, and covers the engine having to be on.
- The performance benchmarks also time the automation engine's start, from the service coming up to its first load of your profiles, next to cold start and the first trip to Tasks. The Baseline Profile shipped with this release was regenerated from the current code.
- A running backup shows a progress bar under its button. So does a preflight rerun, and its Close button turns into Stop until the run finishes. Reading an automation file fills its bar in two steps instead of looping. Backups still can't be stopped partway, because a stopped Export would leave a broken file where you asked for the backup.

## v0.2.94

### Security

- A Quick Settings tile no longer runs its task straight from the lock screen.
  Anyone holding your phone could tap one and run whatever it was bound to, which
  might send a message or run a script. The tap now waits for you to unlock and
  then runs, so nothing is lost except the shortcut for someone who should not
  have it. Devices with no lock set are unaffected.
- Exporting a bundle no longer writes a secret you typed into a "Run only if"
  guard or an action label. Only action arguments were cleaned, so a guard like
  `%Pin == 4321` carried the value into the exported file, the paste text, and a
  shared profile. The whole guard is replaced rather than just the secret inside
  it, so an action that was guarded before export cannot come back unguarded,
  and the export warns you that something needs re-entering.
- Another app can no longer stop OpenTasker by sending it a malformed push or
  Locale message. Both of those entry points are open to any app by design, and
  reading a value the sending app deliberately made unreadable took the whole
  automation service down with it. Such a message is now discarded and noted.
- Secret variable values and the backup passphrase now use the password keyboard.
  They were masked on screen but typed as ordinary text, so the keyboard's
  autocorrect and personal dictionary could learn them and offer them as a
  suggestion in another app later.
- Updated jsoup to 1.23.2, which fixes a denial of service in its XML parser
  (CVE-2026-75140). OpenTasker only ever fed that library HTML, so nothing here
  could reach the affected code, and a build check keeps it that way.
- A release build that is meant to be signed now fails when the signing
  variables are missing, instead of quietly producing an unsigned APK. Staging
  a release asset also verifies the APK really carries a signature, so an
  unsigned build cannot reach a release page under the published filename.

### Fixed

- Wi-Fi profiles that match a network name work again. On Android 12 and later the name always read as "Unknown", even with every location permission granted, because Android only hands it to an app that asks for it in a particular way. Turning Wi-Fi off also went unnoticed until OpenTasker restarted, so a "connected" profile never ended. Both are fixed, and when Android genuinely withholds the name (Location turned off, or location not allowed all the time) the Inspector now says which one instead of showing "Unknown". A profile that matches a network name now lists precise and background location in Setup, since it can't work without them, and once you fix what was hiding the name it comes back within seconds instead of at the next reconnect (#17).
- The location button in Setup works on Android 12 and later. It asked for precise location on its own, which Android ignores, so tapping it did nothing and location could only be granted from the system settings. It now asks the way Android expects, and it counts only precise location as ready, because approximate location can't read a Wi-Fi name or hold a small geofence.
- A secret typed with different capitalisation than the one you stored is now
  removed from exports too. Matching was case-sensitive, so a secret saved as
  `sk-live-abc123` and written into an action, a "Run only if" guard or a label
  as `sk-Live-ABC123` went out in the clear in the exported bundle, the paste
  text, a shared profile and the diagnostic report. It is the same credential
  either way.
- Read data from HTML no longer accepts the selectors that can hang a task.
  `:matches()` and its variants, plus `[attr~=regex]`, are matched by a regular
  expression engine that certain patterns send into a search that runs for
  minutes, and nothing could interrupt it once started, so the task sat there
  rather than failing. Those five selectors are now refused up front with a
  message naming the one you used and what to use instead. Every other selector
  is unchanged, including the `^=`, `$=` and `*=` attribute matches and
  `:contains()`.
- Cards that open and close a section now tell a screen reader what they are
  and whether the section is already open. Seven of them, across Setup, the run
  log, the Inspector, the scene library and both automation lists, previously
  said only "double tap to activate", with the same words whether the next tap
  opened or closed. Finishing a backup, an import or a preflight is also spoken
  now instead of changing silently on screen.
- The "all Bluetooth devices disconnected" and "some connected" triggers recover
  after you turn your Bluetooth profiles off and on again. OpenTasker stops
  listening while none are enabled, so anything that disconnected in the meantime
  went unnoticed, and both triggers then stayed wrong until the app restarted.
- Starting a task set to "abort existing" no longer cancels an unrelated task
  that happened to be running it as a step. The two shared an identity, so the
  caller was stopped and its run log said it had been replaced, when nothing had
  replaced it. The step now fails on its own and the calling task carries on.
  "Abort new" had the mirror image of the same bug: a task could refuse to start
  because another task was running it as a step.
- Global variables set by a run that was cancelled or that failed are now saved.
  Only a run that finished normally saved them, so a profile set to restart on
  every trigger lost the values on every restart but the last, and the run log
  still showed the write that had been thrown away.
- Setup counts what it shows you. The progress line counted by section while the
  rows were marked required or optional by a different rule, so a fresh install
  read "1 of 3 ready" above four rows marked Required. The sentence under it no
  longer cuts off mid-word either.
- Tapping a notification button, or triggering a task from another app, now
  starts the automation engine properly when OpenTasker was not already running.
  It used to run that one task and then sit there looking healthy while no
  trigger worked, until the next minute tick woke it up.
- The Inspector no longer says a profile is "Blocked" when nothing is being
  refused. Those findings now read "Conflicts", which is what they are for a
  profile that already exists and already runs. The word is kept for the imported
  profile review, which genuinely withholds the enable button, and now says
  "Blocks enabling" so it names what it stops.
- A Wi-Fi profile no longer goes deaf after an unrelated edit. Wi-Fi and
  internet state shared one slot, so a matcher rebuilt by any profile change saw
  only whichever of the two had spoken last. A profile on "connected to Home"
  could stop matching until the next time you actually joined or left a network,
  and because OpenTasker still believed it was active, the exit task did not run
  when you did leave.
- Asking for a run while one is already going now says so. Run task, Run this
  action, and replaying a held run all refused a second request silently, so a
  tap did nothing with no explanation, for up to five minutes if the earlier run
  was waiting its turn. The overflow menu also shows "Running…" instead of
  offering an option that would be ignored.
- Lock device works. It has been in the action list for a long time while always
  failing, because Android only lets an app lock the screen through a device
  admin and OpenTasker had none. Setup now has a Lock screen admin row that turns
  one on. It asks for the single force-lock permission, so it cannot wipe your
  device, set a password policy, or read anything, and the same row turns it back
  off. Worth knowing before you turn it on: Android will not let you uninstall an
  app while its device admin is active.
- An HTTP Request restricted to Wi-Fi is no longer refused on a Wi-Fi network
  that has no route to the internet. A router with its uplink down, a captive
  portal, or a plain local network between two devices all counted as "offline"
  before, which blocked exactly the local-network requests the restriction was
  meant to allow. When some other restriction does refuse a request, the message
  now says the connection has no internet access instead of leaving you to guess.
- The notification shown while a scene overlay is on screen now uses the
  OpenTasker glyph. It was still showing Android's stock compass icon, which
  made it look like it came from another app. The home screen widget was doing
  the same thing with Android's media-play triangle.
- A backup that fails while being written no longer leaves two hidden SQLite
  side files behind. One pair was orphaned per failed backup, and nothing ever
  cleaned them up because the backup list cannot see them.
- A scheduled snapshot whose upload does not finish now says so in the log if
  the partial file could not be removed from your folder, instead of leaving it
  there silently.
- Leaving the Setup screen mid-backup no longer leaves the backup card stuck on
  "Working".
- The run log can be cleared on demand from the retention card. Pinned runs and
  held runs waiting to be replayed are kept, and it asks first because a purge
  cannot be undone.
- Variables and Flow no longer flash their empty state for a moment on a cold
  start before stored data arrives, which read as data loss.
- The Variables tab's empty state offers a "New variable" button and explains
  what variables are for instead of naming action IDs.
- Dismissing the first-launch template dialog no longer counts as finishing
  onboarding, so backing out of it does not hide the flow forever.
- The F-Droid metadata gate no longer fails on a stale store-screenshot version
  stamp. The v0.2.93 bump left it recording the previous release's code.

### Added

- The XML importer now understands three more actions. HTTP Request
  arrives as an HTTP Request here, keeping the method, address, headers, body and
  timeout; Set Clipboard and Write File arrive as themselves. A Write File set to
  append becomes an append rather than a write, so importing one can no longer
  wipe the file it was meant to add a line to. Anything the import cannot carry
  across, such as query parameters or an attached file, is named in the import
  review instead of being dropped quietly or put in the wrong box.
- **Write Setting**, a new action that changes one Android setting by name.
  The Global and Secure tables need access that no app can
  ask for and no settings screen offers: you grant it once from a computer, and a new
  Setup row hands you the exact command, with the MIUI caveat noted. The System table
  uses the Modify system settings access you may already have. Whatever you write is read
  back afterwards, so a value Android quietly ignores is reported as a failure instead of
  a success, and without the access the action refuses with the command in the message.
  Settings that control what other apps are allowed to do are refused outright, whatever
  the table: accessibility services, notification access, the keyboard, the package
  verifier, installs from unknown sources and USB debugging among them. That access is
  granted once and then stays, so a profile you import later must not be able to reach
  those through it.
- A profile can now trigger on a broadcast another app sends. Name the intent
  action, and OpenTasker listens for that one action while the profile is
  enabled and stops the moment you disable it. Extras come through as bounded
  text, so a task can read `broadcast_extra_msg` the way it reads any other
  variable, and anything too big or too complex to carry safely is dropped with
  a note rather than half-copied. You can also filter on an extra's name or
  value. Filtering on the sender is offered but rarely useful: Android only
  names the sender when the sending app opts in to sharing its identity, and
  almost nothing does, so the editor says as much where you type it.
- The HTTP Request action can be restricted to a kind of connection: Wi-Fi,
  mobile data, or anything unmetered. A restricted request is refused before
  anything is sent, with a message naming what the connection actually is, and
  the task preview says so too. It used to take a flow-control branch on a
  connectivity variable, which raced the request it was guarding.
- The overflow menu on any action in a task now offers "Run this action". It
  runs that one action on its own, so tuning an HTTP call or a variable no
  longer means running everything above it first. The run appears in the run log
  under its own name. Flow-control markers are not offered, because an "if"
  without its "end if" is not a smaller task.
- Settings has an About section with the version and build you're running, plus links to the source code and its licence. The release notes are a tap away too, and "Report a problem" opens a new issue with your build and device already filled in.
- The Diagnostics screen can copy its redacted report to the clipboard. Sharing
  it opened a chooser, which is awkward when what you want is to paste it into a
  bug report.
- A running import, export, or preview can be stopped. The review dialog's
  button becomes Stop while work is in progress and says which step it is on,
  instead of going grey and refusing to close.
- Installing a starter template that needs a permission now opens Setup showing
  just the grants that template is waiting on, instead of leaving the new
  automation to fail on its first run with nothing explaining why.
- Settings has a "Run onboarding again" action that reopens the starter
  templates.

### Changed

- Reworded the parts of the interface that were written in the engine's own
  vocabulary. Run limits, protected device settings, direct boot, templates, and
  the background job names now say what they do. "Burst start limit" is "Limit
  rapid repeats", "Admission overflow" is "When the limit is reached", and three
  screens that said an action would "fail closed" now say it refuses to run.
- Taps now play the standard Android click sound, which arrived with the Compose
  update underneath. If you have touch sounds turned off in your phone's Sound
  settings, you will not hear them; OpenTasker follows that setting rather than
  overriding it.
- Dropped the Navigation Compose library. The app has always moved between its
  top-level screens on its own, so the library was being packaged and listed in
  the bill of materials without a single line of code using it.
- Updated SQLCipher to 4.18.0, which carries SQLite 3.53.4. This also moves
  androidx.sqlite to 2.7.0 underneath Room.
- Updated OkHttp to 5.5.0, which stops the hostname verifier accepting hosts
  that fail IP canonicalisation and applies HTTP/1 timeouts while a request body
  is still being flushed. Both sit under the HTTP Request and Home Assistant
  actions. This also moves Okio to 3.18.1.
- Every text file is now stored with LF endings, so a small edit to the
  changelog diffs as a small edit.
- The install instructions and the store changelog now explain that v0.2.93 is
  signed with a new key, will not install over v0.2.92 or earlier, and needs a
  backup exported before the old copy is uninstalled.
- The contributor guide now says plainly that the full local release gate can't run on a clone, because it packages a signed release, and names the commands that can. Lint now checks the storage module too (Room, SQLCipher, the Keystore key, backup and restore), which it had never looked at, and the JVM test floor counts the core modules' own tests. Each module's suite also has to report passing tests of its own, so deleting or skipping one fails the build however many other tests there are.

## v0.2.93

### Security

- The development signing key is no longer stored in this repository. Standard
  release builds now use an external local signing identity, while F-Droid builds
  remain unsigned for F-Droid to sign.
- v0.2.93 uses a new signing identity because the old key was publicly available.
  Anyone who installed v0.2.92 must uninstall it before installing this release.

## v0.2.92

### Changed

- New app icon: adaptive, themed (monochrome) and legacy variants regenerated from the 2026-08 icon set.

## v0.2.91

OpenTasker has a new launcher identity and a tighter, quieter interface built for dense automation work.

### Added

- A new OT launcher mark with adaptive foreground, monochrome themed-icon support, density-specific legacy icons, a notification glyph, Play Store artwork, and a launch screen that stays crisp across Android launcher masks.

### Changed

- The app shell and every main destination now share one navy, cyan, and AMOLED design system. Headers, project scope, navigation, cards, fields, controls, spacing, and status treatments use the same compact visual language.
- Profiles opens directly on its search and automation rows. Run Log keeps every export action visible on a phone. Scenes uses a bottom create action, while Inspector shows one selected profile and its context sources before deeper diagnostics.
- Setup, Variables, Flow, Diagnostics, and Settings were rebuilt around flatter surfaces, smaller radii, clearer status color, and less repeated copy.
- Updated kotlinx-collections-immutable to 0.5.2, which corrects wrong results from bulk add, remove and retain operations on persistent hash sets and maps when a collision node meets a single element.

### Fixed

- A failed Termux script now says which step failed instead of blaming the hash. The old wording covered a missing result, a Termux error, and a genuine mismatch with one sentence, so a correct hash still read as wrong. The five causes now report separately: no result came back (with the allow-external-apps setting named, since that is the usual cause), Termux reported an error (with its own message and code), the check exited non-zero (with the code and the script path, which covers a missing script or a missing sha256sum), the output held no readable hash, and a real mismatch that prints both the approved hash and the one Termux computed. The run log records the Termux error code alongside the exit code, and script output stays redacted throughout.
- Termux scripts could never run. Termux reports "no internal error" as `Activity.RESULT_OK`, which is -1, and OpenTasker treated any value other than 0 as a failure, so the hash check that runs before every script was thrown away before the hash was even compared. The script then failed with "Termux could not verify the approved script hash" even when the SHA-256 the user entered was correct. A result carrying -1 or 0 now counts as success, a result Termux never delivered is tracked separately from one that arrived reporting an error, and the same check on the execution step was fixed with it.

## v0.2.90

Imported "Run only if" guards now hold on flow-control actions at runtime, and they survive an XML export.

### Fixed

- The engine skipped its generic run-only-if check for flow-control actions, because those dispatch before the guard evaluation every ordinary action goes through. An imported "Stop If" therefore stopped its task unconditionally even though the guard survived import intact. An unmet guard now skips the control action instead: Stop falls through to the next action, For and Try skip their whole block, End For exits the loop, an If applies a guard that differs from its own test alongside that test, and a guarded Else runs as an Else If. A guard the importer copied into an If's own test field still evaluates once, and the dry-run preview simulates the same rules the engine enforces.
- XML export writes an action's run-only-if guard back as a ConditionList element, so a guarded action survives an export and re-import instead of coming back unconditional. A guard that cannot fit the single lhs/op/rhs shape (boolean chains, template expressions) is dropped with a warning rather than exported wrong, and a guard containing a secret value is omitted like every other sensitive field.

## v0.2.89

XML imports now keep their "Run only if" guards. The importer fix was contributed by felalex.

### Fixed

- The XML importer reads the ConditionList element that real exports attach to a guarded action. Guards used to vanish on import, so a guarded action came in unconditional and an If action's own test degraded to the literal "true" with no warning. In one real backup that touched 118 of 210 actions. The importer now covers the full known operator set (string and numeric comparisons plus Is Set and Not Set), writes the parsed condition into flow.if's editor field so it doesn't open blank, and reports a lossy warning for a multi-condition list or an unknown operator instead of staying silent.
- Imported Matches and Doesn't Match conditions evaluate through the same linear-time RE2 path and length bounds as every other runtime-built pattern, so a wildcard-heavy imported guard can't stall task execution. The condition parser also requires whitespace around the new ~ and !~ operators, keeping a literal tilde inside a value from breaking an unrelated comparison.
- A regex Matches guard (ops 4 and 5) has no regex condition operator to land on, so it imports as a plain wildcard match. That approximation now shows up as a lossy import warning rather than being applied silently.

## v0.2.88

OpenTasker now imports MacroDroid backups and makes variable or project deletion reversible. This release also adds Wi-Fi scanning and always-on display control, with reliability fixes across scheduling, plugins, imports, storage, and diagnostics.

### Fixed

- Sunrise and sunset windows fire once per occurrence instead of once a minute. The matcher now stamps a stable `eventId` on the matched window so later ticks in the same window are treated as the same pulse. An exact-minute sun context still fires on its minute.
- Locale plugin setting broadcasts fail closed when the plugin's receiver requires a permission OpenTasker does not hold. Android drops those broadcasts with no exception, and the action used to log Success anyway. Condition queries use the same delivery check. The send path still uses the one-argument `sendBroadcast(intent)` after that check; the two-argument overload would have required the plugin to hold OpenTasker's permission instead of the other way around.
- A sunrise or sunset window that wraps midnight still counts as one occurrence. Identity uses the date of the window start, so ticks after 00:00 do not start a second pulse.
- Enabling or running a profile that uses `brightness.set` or `screen.timeout` now stops at Setup when Modify system settings is missing, instead of logging a Failure row that looked like an engine bug.
- Wake and reboot no longer read arguments their editors cannot offer. Leftover `duration_sec` and `mode` values were logged or rejected as if the UI supported them.
- Imported blueprint input keys that collide with the template dialog's section-header keys are rejected, and the dialog namespaces its own row keys so Compose cannot crash on a duplicate.
- The Context Inspector empty-state pill, diagnostic share sheet, document-open errors, Run Log source labels, and import-review "N more" line resolve through string resources. `LocalizationSourceTest` now flags `label = "..."`, share-sheet subjects, and chooser titles.
- The Setup theme menu exposes radio-button semantics for the selected mode.
- The Variables summary no longer shows empty-state copy when variables already exist. A non-secret value typed in the editor survives rotation without putting secrets into saved instance state.
- Locale plugin actions no longer report Success for outcomes they never observed. A condition query whose plugin timed out or answered `RESULT_CONDITION_UNKNOWN` used to produce a green run-log row, because the unknown state fell through the same branch as a genuine "no". Unknown now fails the action, and the run-log trace distinguishes it from an unsatisfied condition. The reported state is still written to the result variable first, so an automation using continue-on-error can branch on it.
- A `timeoutMs` that isn't a whole number of milliseconds now fails a Locale plugin action instead of silently reverting to the five second default.
- A dispatched Locale setting says in the run log that delivery is unconfirmed. The Locale protocol has no acknowledgement for `FIRE_SETTING`, so nothing about the plugin acting on it was ever observed.
- Reordering an action from its overflow menu now announces which action moves. The menu items had been left with only "Move up" and "Move down" after the workspace redesign, so a screen reader gave no way to tell one row's controls from another's.
- The Run Log export buttons are reachable on narrow devices. They sit in a lazily composed row, so on a phone the ones past the right edge were never composed.
- Migrating a pre-v9 database no longer leaves a residual column default on the profiles table, which Room's schema identity check rejected.

### Security

- XML import, the XML budget preflight, and `data.read` XML parsing share one best-effort factory hardener, so a later copy cannot quietly go fatal on Android's Expat factory again.
- `org.bouncycastle` moves from 1.79 to 1.85, clearing CVE-2025-14813 (Critical), CVE-2026-5588 and CVE-2026-0636. It is a test-only dependency, so nothing reached the APK, but the advisory was live against the repository.
- SQLCipher moves from 4.15.0 to 4.17.0, picking up SQLite 3.53.3 and a fix for mlock warning-log spam on Android.

### Changed

- Macrobenchmark and the baseline-profile plugin move from `1.5.0-alpha07` to `1.5.0-rc01`, and the Compose screenshot plugin from `0.0.1-alpha15` to `0.0.1-alpha16`. Neither reaches the release runtime classpath; they are the build tooling the earlier dependency pass deliberately left alone.
- Losing the Android Keystore master key now fails with a named `DatabaseKeyUnavailableException` instead of a bare error. It is still terminal, and deliberately so: the SQLCipher key exists only inside that wrapped blob, so a Keystore reset or a restore onto another device leaves the encrypted database unreadable. Naming the failure is what lets a caller tell it apart from something worth retrying.

- The `core` modules own their sources. They used to point their source sets at files under `app/`, so the app and each module compiled the same classes and the module dependencies had to be `compileOnly` to stop R8 rejecting the duplicates. Model, logging, storage and the engine primitives now live in their own directories and the app depends on them for real. The release APK holds exactly the same classes it did before the move.
- Scenes declare only the four element types that actually draw: button, text, slider and image. The other twelve (edit text, checkbox, toggle, number picker, spinner, map, web, menu, video, oval, rectangle, doodle) were pickable in name only. The editor never offered them and the overlay drew a grey "unsupported" label, so they were removed rather than handed to translators. A scene saved with one of them still loads: the element becomes a text element, keeps its position, size, caption and task bindings, and writes the fallback the next time the scene is saved. Element types written in another case, as a hand-edited bundle may do, still resolve to the type they name rather than falling back.
- The workspace view model and app shell were split below their line ceilings. Undo/redo restore, the Modify-system-settings admission check, and the navigation chrome each moved into their own file, and the source gates that used to require a symbol to live in a named file now scan the screens package instead. Behaviour is unchanged; the point is that the next feature no longer has to start with an unrelated extraction.
- Package-archive API 35 calls keep a method-scoped NewApi suppress instead of silencing the whole helper object.
- The UnifiedPush connector moves off the `3.3.4-rc1` release candidate to `3.3.4` stable, which shipped since the pin was made. No pre-release artifact remains on the release runtime classpath.
- `androidx.tracing` 1.2.0 to 1.3.0 and `androidx.core` 1.18.0 to 1.19.0.

### Added

- Variable and project deletion now offer Undo from the success snackbar. Variable history keeps secret values encrypted, and project restore moves only the captured members while re-encrypting secrets for their restored project.
- MacroDroid full backups (`.mdr`) and single-macro shares (`.macro`) can be imported through the existing review flow. Every imported profile starts disabled. The review reports mapped actions, unsupported placeholders, trigger conversions, constraints, and lossy fields before Room is touched, and the same JSON, token, depth, entity, action, context, and string budgets used by OpenTasker bundles apply.
- A `wifi.scan` action that lists nearby access points into variables, which is the missing half of working out roughly where a device is without Play Services. It is deliberately honest about what Android allows: scans are rate-limited and `getScanResults` returns the last cached scan either way, so the action reports whether a fresh scan was even accepted and how old the newest result is, rather than implying it just looked. Results are count-capped and each field length-bounded, BSSIDs are treated as sensitive, and the run log records a count rather than the list of networks a device can see.
- An always-on display action, so "turn AOD on while a notification is showing" can be automated. It writes the secure setting through the existing Shizuku transport with a pinned argv, and then reads the value back: plenty of OEM builds accept the write and ignore it, and this reports that as a failure instead of a green run-log row. A device that has no such setting at all says so rather than pretending.
- The paste box accepts XML, not only OpenTasker JSON. Paste a task or profile in and it opens the same review the document picker does: disabled by default, with the mapped, unsupported and lossy report. JSON paste is unchanged, and an oversize or DOCTYPE-carrying paste is still refused before anything reaches the database.
- Diagnostics lists every scheduled worker with how its last run ended and when. Android 16 ties WorkManager quotas to the app standby bucket, so a user who rarely opens OpenTasker can drop into `rare` or `restricted` and have automations stop with nothing to look at. Each worker now records its own outcome, and a stop the platform decided ("out of run quota for the standby bucket", "app standby bucket") reads differently from a normal finish and from a failure. A stop is also kept separately from the latest outcome, so a later run finishing normally cannot erase it. The same rows go into the diagnostic export.
- An Install section in the README, with an Obtainium badge that adds this repository as a source in one tap. It also says plainly that the `v0.3.0`, `v0.4.1` and `v0.4.2` releases are dead: they predate the current signing key, carry versionCode 1, and cannot be upgraded in place.
- An instrumented test compiles every regex literal declared in production source against Android's ICU engine. `:app:generateRegexCorpus` extracts the patterns into an androidTest asset, and the test fails on any the device rejects. Three shipped defects came from patterns that compile on a desktop JVM and do not on Android, and a JVM suite structurally cannot see them.
- `CONTRIBUTING.md`, with the build and test commands, a map of the package layout, and the source guards that fail a build before review.
- `docs/EXTERNAL_INTENTS.md` is now tracked, so the README's only documentation link resolves on github.com instead of 404ing. `:app:verifyDocumentationTruth` fails when the README links to a path that is missing or untracked.
- Store listing icon and feature graphic at the Fastlane paths IzzyOnDroid reads, rendered from the shipped adaptive icon by `tools/render-store-assets.py`. `:app:verifyFdroidMetadata` now fails when either is missing or the wrong size.
- `:app:verifyReleaseAssetName` stages the signed APK under its published name, `OpenTasker-v<versionName>.apk`, and fails if the staged file is still AGP's default `app-release.apk` or disagrees with the recorded release version.

## v0.2.87

OpenTasker's ten main workspaces now share a compact, true-black visual system designed for faster scanning and fewer competing controls.

### Changed

- Reworked Profiles, Tasks, Variables, Flow, Scenes, Inspector, Setup, Run Log, Diagnostics, and Settings around a consistent page hierarchy.
- Promoted project scope, readiness, search, and the primary page action while moving secondary commands into contextual menus.
- Standardized the five-item bottom navigation and kept advanced workspaces in a concise More menu.
- Tightened cards, permission rows, action sequences, backup controls, fallback settings, and Termux configuration to match the new density.
- Made AMOLED black the safe default for first launch and unknown stored theme values.

### Design

- Added a complete page-by-page visual reference set and side-by-side emulator comparisons.
- Verified every destination on a Pixel 7 API 35 emulator and recorded the remaining minor parity notes.

### Added

- Scheduled configuration snapshots can now be written as encrypted `.otbackup` v2 archives to a user-selected Storage Access Framework folder. OpenTasker retains the folder grant, applies count-and-age retention only to its own archives, and reports lost access in Setup; the user-held passphrase remains required after reinstall or on another device.

### Fixed

- Speed contexts now unregister a partially registered location listener when a later provider rejects registration, preventing repeated GPS listeners and continuous battery drain.
- `screen.off` now sends Android's non-toggling sleep key instead of the power toggle, so repeating it cannot wake an already-dark display.
- Removed the exported AppFunctions service, metadata, and dormant policy prototype; the feature had no user approval path and therefore could never run, but still exposed a platform-bound component.

### Changed

- The release coverage gate now protects the production `VariableExpander` path at a 70% instruction floor instead of measuring an unreachable resilience shim, which has been removed.

## v0.2.86

Audit-driven release: a deep multi-pass audit filed 60 findings, and this ships all of them plus a critical defect the audit itself missed.

### Fixed: critical

- **Selecting any guided template crashed immediately.** The automation feature module genuinely owns its Compose input field, but `:app` declared it `compileOnly`, so the APK referenced two classes that were never packaged. The module is now a runtime dependency, both debug and minified release APKs contain the classes, and an on-device Compose test opens the template slot dialog.
- **Tasks could not run on any real device.** `TaskRunner` compiled a regex with unescaped closing braces in a class initializer. Desktop `java.util.regex` accepts that; Android's ICU engine rejects it, so the initializer threw on first use and every task execution failed: not only ones using array references. Present since 2026-08-10 and invisible to 1255 green JVM tests. Found by the new end-to-end instrumented test.
- **Deleting a project destroyed every secret variable it held.** Variables were moved by copying the stored row to the new project, but a secret's envelope authenticates its project id, so each relocated secret failed verification and decoded as empty and unavailable with no way back. Secrets are now decrypted and re-encrypted under the destination, and a secret that cannot be decrypted aborts the move rather than being relocated as dead ciphertext.
- **The database could freeze permanently.** The variable mutation lock and Room's write transaction were acquired in both orders: bundle import, variable rename and delete took the transaction first, the engine's commit path took the lock first: so the two could interleave and hold the single write connection until the process died. Lock order is now always mutation lock, then transaction.
- **Automations fired on unrelated events.** A pulse advanced whenever any event reached an EVENT context, whether or not the context was watching for it, so a profile whose expression was already true for another reason activated on unrelated traffic: `EVENT(nfc) OR STATE(wifi=Home)` ran on every notification while on that network, and two OR'd EVENT leaves turned one physical event into two runs.
- **NFC taps stacked a new copy of the app.** Manifest NFC dispatch starts a new activity unless the target is `singleTop`, so `onNewIntent` never ran and the armed tag-write editor stayed buried while its result went to an instance the user could no longer see.

### Fixed: data and execution

- A scheduled download to a fixed path replaced the good file with the 404 or 503 error body before the status was checked.
- `clipboard.get` turned Android's background-read denial into an empty string and reported success, silently feeding blank data to whatever came next.
- `sound.play` streamed arbitrary remote URLs, bypassing the private-network and cleartext policy the HTTP action enforces in code.
- `app.archive`/`app.unarchive` advertised themselves as supported but could never succeed: Android's confirmation response was treated as a terminal failure.
- The `unlocked` device state latched true after the first unlock for the rest of the service's life.
- Calendar automations ran once a minute for the whole event; a 60-minute meeting ran its task about 60 times.
- `data.read` with `format=xml` failed on every device: the same parser-parity defect as the XML import bug, in the one parser that never got the fix.
- XML export then re-import dropped every variable.
- Widget and shortcut runs ignored the concurrency limits and circuit breakers the in-app Run button respects, and a second tap started a concurrent run.
- Wake-on-LAN could target any public address; `ping` demanded local-network permission even for public hosts; a broker could make the MQTT client allocate up to 256 MB.
- A persisted cooldown was deleted when a profile was merely disabled.

### Fixed: interface

- A refused save no longer discards the whole form, and now says why: automation lint, duplicate names, and reference guards state their reason instead of "Operation failed".
- Cold start no longer blocks the main thread waiting for the database: the launch after staging a restore could freeze for up to 30 seconds.
- The Run Log keeps its entries while reloading, reports a failed load as a failure rather than "no runs match", and debounces search.
- Task widgets refresh after a rename or delete instead of showing a stale label and a run that cannot succeed.
- A widget task no longer leaves an invisible overlay covering the launcher for the duration of the run.
- Large editors ignore a stray tap on the scrim, the context-logic editor survives background writes, and the elapsed counter on a running task advances.
- Status bar icons are visible in the widget, quick-settings and Locale editors in light theme; light mode no longer flashes black on launch; warning text meets contrast; notifications use the app's own icon and accent.
- AMOLED card and section borders are visible again, disabled action-picker entries look disabled, and search announces its result to screen readers.
- Duplicated automations are named "Name (copy)" rather than "Name(copy)"; export and retention messages are proper plurals; and one term is used per concept throughout.

### Changed

- Packaging verification now parses every `classes*.dex` entry in both debug and release APKs and fails when an `Lcom/opentasker/` type is referenced but absent. The detector is wired into the local quality gate and was fault-tested against the missing automation-feature dependency.
- Verification: the Room schema gate now detects real drift rather than checking that files exist, the decoder fuzz harness can surface unexpected exceptions instead of swallowing them, the baseline profile must be recaptured for the release it ships in, capability counts are checked against the compiled runtime, and the JVM test floor no longer counts skipped tests.
- Performance: one shared Locale-plugin poll replaces one per context (previously N x N broadcasts per interval), and media polling only runs for contexts that read media state.

## v0.2.85

- Fixed the release build, which had failed since the staged module split: the core/* modules compile sources that still live under `app/`, so every shared class was compiled twice and R8 rejected the duplicate types. `:app` holds the only copy that ships and the module jars are no longer merged into the APK.
- The action editor now says where to satisfy a setup-gated action, not just what is missing: elevated device actions point at the Setup tab and Shizuku rather than leaving the manifest looking like the answer.
- Added an **AMOLED black** theme that uses true `#000000` surfaces, so an OLED panel can actually switch pixels off: the existing dark scheme is `#101211` and is unchanged, now named for what it is. Body text keeps 18.6:1 and secondary text 9.3:1 on black.
- Added an opt-in **Material You** theme on Android 12+, which follows the system light/dark setting and is not offered on older releases where it would do nothing.
- Profile and task lists reserve room for the floating action button, so the last row is no longer permanently covered, and empty states scroll: at large font scale their last action could previously sit off-screen with no way to reach it.
- Undo and Redo on profile, task, and scene cards are now disabled when there is nothing to undo or redo, and announce why to a screen reader, instead of being permanently live and answering with a snackbar. A setup item with no available action shows status text rather than a button that only reported the item was already ready.
- Profiles, Tasks, and Scenes now show a loading state until Room delivers its first snapshot, instead of flashing the first-run "Build your first automation" screen at every cold start for users who already have data.
- Profile execution slots now decide and store under one lock for every automation mode, not only QUEUED, so a second dispatch path reaching the same slot cannot start a SINGLE profile twice or leave a superseded RESTART job running untracked. The queue consumer takes the same lock order, and the invariant is covered by concurrency tests.
- The exported automation broadcast target now answers status and name-lookup requests with bounded `COUNT(*)` and indexed name queries instead of loading the whole profile and task tables inside the `goAsync()` window, and reuses one supervisor scope rather than creating one per broadcast. Name matching moved into SQLite's `COLLATE NOCASE`, which folds ASCII only: two names differing solely in the case of a non-ASCII letter are now distinct.
- Added an opt-in, coverage-guided JVM fuzz task for bundle, XML, template-expression, and structured-data decoders, with a checked-in seed and regression corpus kept out of release dependency graphs.
- Added headless Compose screenshot regression coverage for primary screens and shared states across system, light, dark, and high-contrast themes, 1×/2× font scales, and an RTL pseudolocale; reference validation is part of the local quality gate.
- Automation lint now reports shadowed, unreachable, and action/revert rules, and supports bounded device-state invariants with localized diagnostics, a reusable predicate editor, and optional bundle import/export.
- Added an opt-in, non-F-Droid release update check that reports newer GitHub releases without downloading or installing them.
- Added a disabled-by-default, API-36-only AppFunctions prototype that can submit only user-approved task IDs through the existing signature-protected execution boundary.
- Follow-up audit covered scene editing/runtime, legacy context producers, search/grouping/share dialogs, and widget/quick-settings configuration; no new defect was found, with large-font and inert-history-control follow-ups remaining tracked separately.
-Home Assistant Companion `message`/`data` notification envelopes are now first-class webhook inputs, and ntfy's documented push field names are accepted by the token-authenticated push bridge so a `broadcast` action can trigger OpenTasker without a relay app.
-Release truth now records the annotated release tag and sync target; the verification gate checks every versioned changelog release from v0.2.58 onward, rejects lightweight or mismatched tags, and requires the current release to be tagged before publishing its manifest.
-Scene canvas elements now announce their localized type, label, position, size, and selection state; screen-reader users can select, nudge, and resize them through custom actions, while the resize handle keeps a labeled 48dp target and the visible canvas text includes the element type.
- Action and context pickers now have clearable search across localized names, descriptions, and stable IDs; empty queries show a clear no-match state, and localized catalogs are rebuilt only when the configuration changes.
- Back navigation now returns from secondary destinations to Profiles and exits only from the start screen; app-wide settings have a dedicated primary destination separate from the permission checklist, with navigation state retained across recreation.
- Dismissing the first-run starter-template picker now completes onboarding, including Back/scrim dismissal and cancelling the template details step; the template browser remains available from the workspace.
- User-facing automation labels, setup requirements, capability levels, share trust, diagnostics levels, and scene element types now resolve through localized resources; unknown action IDs and operation failures use safe generic copy while raw details remain in diagnostics logs.
- Compose instrumentation now runs the Accessibility Test Framework across the primary UI flows, with regression fixtures for unlabeled controls and undersized touch targets.
- Locale verification now examines every existing locale directory, rejects empty directories by name, reports how many it examined, and documents that the current release ships English only.
- Shizuku now binds a versioned AIDL user service for the six allowlisted elevated actions, rechecks exact argv in the privileged process, keeps the persisted kill switch and fail-closed behavior, and unbinds the service during application teardown.
- UnifiedPush registration now uses the official connector service for distributor discovery, SDK-versioned identity registration, RFC 8291 decryption, endpoint persistence, failure status, and delivery acknowledgement; ntfy's standard JSON reaches `event=push`, while the bounded/redacted legacy broadcast remains compatible.
- Setup permission, preference, companion, push-token, and grant snapshots now load through an IO-backed ViewModel, so returning from system settings refreshes without blocking composition.
- Profile, task, and scene deletion now snapshots the complete entity for snackbar Undo/Redo, while action, context, and scene-element removal is immediate and undoable without a confirmation dialog.
- Exported Locale condition queries now require revocable grants bound to the selected profile, context, or variable; unauthorized queries return unknown before database access, and the receiver reuses a bounded scope.
- MQTT TLS publishes now pin the vetted TCP address while preserving the broker hostname for HTTPS endpoint verification and SNI; a mismatched certificate is rejected before credentials or payloads are sent.
- Success feedback now remains resource-backed from the call site through snackbar collection, so profile toggles and editor removals cannot fall through an English literal map and appear as errors; variable and scene messages retain their arguments until the active locale resolves them.
- Split model, common logging, storage, engine state, and automation blueprint input presentation into dependency-directed `core/*` and `feature/*` modules, with source-boundary contracts and an interim screen-size ceiling enforced by tests.
- Converted starter templates into versioned, serializable automation blueprints with typed selectors, collapsible input sections, bounded bundle validation, local installation tracking, and review-only update diffs that never overwrite instantiated profiles.
- New lint findings, lifecycle suppression reasons, admission decisions, duplicate names, semantic-diff labels and enum values, and run-status words now resolve through resource-backed presentation adapters, so localized screens no longer inherit English-only copy from the core engine.
- The WorkManager 2.12 metrics evaluation records the beta-only API's incremental stop-count, runtime, and retry evidence, its experimental dependency cost, and the stable-release trigger; OpenTasker remains on 2.11.2 until that trigger is met.
- The pinned build tuple is refreshed to Gradle 9.7.0, KSP 2.3.11, and Compose BOM 2026.06.01, with wrapper, checksum, release-truth, and documentation contracts updated together.
- The repository now carries the English F-Droid store listing, four current phone screenshots, and a versioned changelog; the release gate verifies the listing and screenshot capture version.
- The JSON bundle format document describes schema v2 rather than v1, including what importing a v1 bundle does and which versions are accepted. It had claimed v1 since the v2 migration shipped.
- The bundle's supported import range is published in `tools/release-truth.json` and checked against the codec and the format document, so narrowing or widening what OpenTasker will import can no longer happen without updating the published contract.
- Two checked-in bundle fixtures pin the compatibility contract: a v1 document and exactly the v2 document the codec produces from it.

## v0.2.84

- Upgrading a database created before OpenTasker encrypted its storage no longer discards it. The conversion copied the new empty file onto itself instead of reading the old one, leaving a database with no tables; the app then refused to open it. The migration now verifies it carried the tables across before publishing the result.
- Exported backups restore on a different device and after a reinstall. Both export paths wrote the on-disk ciphertext, which is keyed to a randomly generated key that is destroyed with the app's data and never transferred, so every exported `.otbackup` was unopenable in exactly the situations backups exist for. Exports now carry a portable copy inside the passphrase-encrypted envelope, and the staging copy is shredded afterwards. First-class secret values still stay on the device that created them.
- Startup recovery no longer marks a just-started execution as interrupted. Recovery runs alongside engine startup, so a boot-triggered run that reached the journal first was reported as interrupted, written to the run log twice, and then blocked from recording its real result.
- Applying a staged restore and converting a legacy database now happen off the main thread, so a large database cannot stall app start or exhaust the boot broadcast's time budget.
- The exported Locale condition receiver answers a variable comparison only for a variable the user explicitly exposed. It is exported without a permission by contract, and its bundle is supplied by the caller, so any app could previously name any non-secret variable and read its contents a comparison at a time from the result code. Choosing a variable in the condition editor now mints a read grant bound to that variable. Conditions configured before this change report unknown until the variable is re-selected.
- Simulating a trigger from the profile editor now simulates what is on screen and leaves the editor open behind it. It previously closed the editor, discarded the pending edits, and reported the values from the last save.
- Testing a synthetic event from the context editor keeps the editor open, so a fully configured context is no longer lost the moment its simulation is dismissed.
- A simulation dialog survives rotation instead of vanishing.
- Nodes changed by an undo or redo stay highlighted on the Flow tab after the review dialog closes. The highlight was tied to the dialog that covered Flow, so the dialog's own "highlighted in Flow" note pointed at something no one could ever see.
- `verifyDocumentationTruth` now checks the CHANGELOG and release-truth files it already declared as inputs, so a release with no matching changelog section fails instead of passing silently.
- The F-Droid release verifier's tag check accepts the repository's documented two-commit release flow, so it no longer has to be skipped on every release. An always-true assertion in the F-Droid readiness check is gone.
- Changed nodes on the flow canvas carry the same "Changed" pill as the list, and a screen reader now hears that a node changed along with the variables it produces. The canvas previously marked a change with border colour alone.
- The home-screen widget follows the app's palette and the light/dark setting instead of shipping the retired purple-on-navy colours in permanent dark.
- One name for the simulation feature, "Profile lifetime" instead of "Automation lifetime" beside the other profile settings, and real plurals in place of "(s)" in the diff, lint, and admission summaries.
- The locale completeness gate no longer counts non-locale resource folders such as values-night as untranslated languages.
- XML export is reachable: the workspace card has an Export XML button. The exporter shipped with no caller at all, so the changelog announced a feature nobody could run and its redaction path never ran outside tests.
- A JSON export now redacts an action argument that contains a literal copy of a secret variable's value, matching what the XML exporter already did. `docs/OPEN_JSON_BUNDLE.md` describes what export redaction does and does not cover.
- Secret variables are encrypted with the project bound into the authenticated data, so an envelope can no longer be moved between two same-named secrets in different projects and still decrypt. Existing secrets keep working and are rewritten in the new format the next time they are saved.
- Opening the trigger simulation no longer reads preferences on the UI thread, and long diff or import lists render only the rows on screen.
- Execution journal progress writes are rate-bounded instead of one database update per action, which a long flow could repeat tens of thousands of times in a single run.
- The import boundary corpus covers the DOCTYPE internal-subset scanner, the share-intent payload boundary, and the secret-variable refusal in the Locale condition receiver.
- Setup can turn on automatic local snapshots: a scheduled local database snapshot with a bounded count and age, a status line showing the last result and disk use, and a retention choice. Snapshots never leave the device and are never applied automatically - restoring one still goes through the existing review.
- Backups no longer leave orphaned `-wal`/`-shm` files beside them, and deleting or pruning a backup takes its sidecars with it.
- Two tasks in Wait mode that run each other no longer deadlock the engine. Each held a per-task lock for its whole run and acquired them in opposite orders, and because a sub-task returns before the per-action timeout nothing bounded the wait; the stuck runs then held admission leases until the engine's global cap wedged.

## v0.2.83

- The pre-unlock time trigger setting is now a single toggleable row, so a screen reader announces its name along with its state instead of an unnamed on/off switch.
- Trigger lint findings name their severity in text, and the profile editor's option groups expose radio-button selection state, so neither depends on colour alone.
- The trigger simulation dialog's cooldown and admission copy comes from string resources, with a proper plural for the countdown.
- The localization gate scans every file in the screens package instead of a hand-written list, which had let new dialogs ship uncovered.
- Run now and Replay ignore repeat taps while a run is in flight.
- Cleartext MQTT now requires every address a host resolves to be private, and connects to the address it vetted. Accepting a host because any one record was private, then letting the socket re-resolve the name, could send the connect packet and its credentials to a public address.
- `url.open` rejects a URI with no scheme instead of passing it through the scheme allowlist unchecked.
- Pasting something that is not an OpenTasker bundle now explains that in plain language instead of showing the JSON parser's own message and echoing the pasted text back.
- Out-of-range profile priority and grace period now show an error naming the valid range. Both fields accepted more digits than they allow, so a value like 500 quietly disabled Save with nothing on screen explaining why.
- An expired profile reports the date it expired rather than a raw millisecond timestamp.
- A kept run-log entry is labelled "Kept" instead of repeating the "Unkeep" button's own label.
- Diagnostics shows profile names instead of raw database ids.
- Dialogs and dropdown menus now use the app's own surfaces in all three themes. The surfaceContainer roles were never defined, so Material's purple-tinted baseline showed through on every editor dialog - lavender against the light theme's cream, and purple-grey against the dark theme's graphite.
- `flow.try` retries now require every action in the try body to be retry-safe, not just the one that failed. A retry restarts the whole body, so a body such as send-message then fetch-URL re-sent the message on each attempt.
- `%FLOW_ERROR_CAUGHT` is now `true` inside a `flow.catch` handler; it was always `false` because the catch marker that records it was skipped.
- Text such as `%count-1` expands the `%count` variable again and keeps the rest. Allowing hyphens in variable names had made the whole token scan as one undefined name and collapse to an empty string; a variable that really is named with a hyphen still wins.
- Re-delivering an external command whose id has aged out of the dedupe ledger is acknowledged as a duplicate delivery instead of reported as a failed execution.
- A global fallback task that no longer exists is cleared on load rather than left dangling.
- Held run-log entries and the execution journal are now bounded. Held rows were skipped by retention so a pending replay survived, but nothing else ever removed them - one entry per admission rejection, each up to 16 KB - and the journal was only trimmed at process start, so it grew for as long as the foreground service stayed up.
- Replaying a held entry consumes it, so the Replay action can no longer run the same held execution repeatedly.
- Manual runs and held replays are now admitted by the engine's live admission controller instead of a separate in-memory one, so they respect a saturated profile and an open circuit breaker. A failure during a manual run now reports an error instead of crashing.
- The F-Droid distribution builds unsigned again, restoring the `app-release-unsigned.apk` artifact its build recipe and the reproducibility harness both name; adding the repo-owned signing fallback had silently renamed it to `app-release.apk`. The metadata gate now derives the expected artifact path from the signing decision and refuses to run against a non-F-Droid distribution instead of reporting a pass.
- Device orientation now follows the Android sensor convention: a normally held phone reports `portrait` rather than `portrait_upside_down`, and the landscape sub-values are no longer swapped.
- Tethering state now reports the union of Wi-Fi hotspot and interface tethering and publishes an initial value on registration. Any delivery of the legacy tethering broadcast previously latched the state to on, so it stayed on after tethering stopped, and a `tethering=false` predicate could never match.
- A state context whose predicate cannot be parsed no longer starts GPS, telephony receivers, and every sensor for a context that can never match.
- Step cadence is published in buckets, so walking no longer re-evaluates every profile on each step.
- Roaming and phone-call state presets are hidden on distributions that do not declare the Phone permission, where their Setup row cannot exist.
- The new roaming, call-state, and tethering receivers register as not-exported, matching every other dynamic receiver in the app.
- Project rows in Manage projects no longer break the project name across two lines; rename is now an icon button matching the reorder and delete controls, leaving the name room to render in full.
- Duplicating a profile now keeps its review requirement. An imported profile awaiting risk review could previously be duplicated into a copy that enabled without ever showing the risk disclosure.
- Fresh installs now start with the Default project. It was only ever created by the schema 8 to 9 migration, so a new install had no project row and the first project the user created silently took the reserved default id, becoming an undeletable workspace that owned every existing task and profile.
- Missed-trigger detection no longer reports healthy minute ticks as missed. The ledger's persisted state is now the single state of record shared by the service scheduler, the tick receiver, and the watchdog, and a tick is only counted as dropped once the following tick is also overdue.
- Profiles now only yield to a *strictly* higher-priority profile. Equal-priority profiles run concurrently, so a long-lived matched profile no longer suppresses every other matching profile through a profile-ID tie-break; when a higher-priority profile deactivates, every profile it was outranking is released.
- Causal loop protection now ends when the parent execution finishes and no longer treats a profile's own exit task as a loop back into itself, so exit tasks and ordinary re-triggers within 30 seconds are no longer skipped as "Causal profile cycle stopped".
- The `state.temporary` action now captures the current setting before applying a reversible change; it previously read the target action id out of the target's own arguments and failed every invocation with "current state is unavailable".
- The local release gate now reports observed JVM tests separately from the configured release floor, and the README uses explicit threshold-versus-observed wording instead of duplicating a suite count.
- Admitted executions now persist a bounded journal with source/lineage and last known step, reconcile process-death interruptions into one visible Interrupted run-log outcome, and never retry interrupted work automatically.
- Import boundaries now share a deterministic hostile-input corpus covering OpenTasker JSON, XML, external intents, Locale bundles, and Termux payloads; variable and condition contracts fail closed with bounded diagnostics.
- Exported diagnostics, run logs, OpenTasker bundles, and XML exports now share field-aware redaction for action metadata, secret-derived templates, credentials, URLs, and query values, with explicit secret re-entry warnings.
- State contexts now cover orientation, proximity, physical activity, speed, roaming, tethering, and phone-call state through demand-gated platform sensors and callbacks; Setup exposes Activity Recognition, location, and Phone access only when needed, and unsupported or ungranted sources fail closed with Inspector guidance.
- OpenTasker now exposes a Locale condition-plugin target for profile-active, context-satisfied, and non-secret variable comparisons; edit/query bundles are typed and bounded, live matcher state returns satisfied/unsatisfied/unknown, and malformed or secret-bearing inputs fail closed.
- Debug builds now detect Android 17 implicit URI grants; configurable URI dispatch rejects missing explicit read/write grants, and the Sharesheet receiver checks content-URI readability off the main thread with visible failure feedback.
- Built-in actions now use one typed declaration catalogue for runtime factories, categories, retry safety, capability resolution, editor metadata binding, and release-truth counts; adding an action without a canonical declaration is rejected by the action base contract.
- The build toolchain now uses Gradle 9.6.1 and AGP 9.3.1; Kotlin 2.4.10 remains on the stable line with local-cache-only guidance for its build-cache advisory, and the release graph rejects Netty/grpc-netty components.
- jsoup is upgraded to 1.23.1, the patched release for [GHSA-pmhh-3w7g-xqp8](https://github.com/advisories/GHSA-pmhh-3w7g-xqp8); the release SBOM now reports no unapproved OSV advisories.
- Undo/redo and OpenTasker bundle import review now show typed semantic diffs for profiles, contexts, tasks, actions, scenes, and variables with sensitive values masked; changed Flow nodes are highlighted during review.
- Profiles, tasks, and scenes can now be duplicated from their overflow menus with collision-safe names, fresh nested IDs, disabled profile copies, remapped self-bindings, and undo/redo support.
- Add an opt-in Direct Boot path for the app-owned minute time trigger: a device-protected DataStore arms one bounded pending pulse before first unlock, while profiles, tasks, Room, secrets, and all other trigger families remain post-unlock only; Setup now discloses the exact scope.
- Diagnostics now reports API 36 pending-job reason history and API 37 aggregate pending durations where available, labels expanded WorkManager stop reasons including abandoned timeouts, and explains standby buckets as delivery consequences with explicit unavailable states on older Android versions.
- Active tasks now request Android 16+ promoted ongoing notifications with short status text when eligible; the standard foreground notification remains the fallback when promotion is unavailable, denied, or unsupported.
- Action rows, flow nodes, and preflight cards now render localized one-line parameter summaries through a shared redaction-aware formatter; every built-in action is covered by a summary completeness guard.
- Action metadata now declares typed outputs; action-editor text fields offer compatible outputs from earlier steps, event data, and globals as variable chips that persist as ordinary `{{ }}` templates, with array references preserved for loop/join inputs and flow nodes showing produced names.
- Unhandled task failures can now run a per-profile or global fallback task with bounded structured error variables, terminal diagnostics, and non-recursive recovery; retry state is cleared when an action eventually succeeds.
- Profiles can now override active and burst execution admission limits within bounded ranges, choose logged/held or silent overflow behavior, and surface structured rejection counts plus circuit-breaker trip state in Diagnostics and shared reports.
- Profiles now support deterministic priority arbitration, symmetric activation/deactivation grace periods, and never/date/once lifetimes with expiry and one-shot persistence; the editor, profile cards, Inspector, bundle codec, and XML mapping expose the policy and explain suppressions.
- Undo/redo now validates every Task, Profile, and Scene snapshot before the Room write; malformed or wrong-entity history fails closed and leaves the current record untouched.
- Release truth now derives and verifies SDK/toolchain, capability, bundle, Room schema, README, and F-Droid artifact claims from shipped sources; the generator also derives engine-handled actions from FlowControl and subtask execution.
- `flow.try` now classifies all built-in actions for retry safety, previews retryable and non-retryable actions in the editor, and records skipped-retry reasons in the run log.
- Dependency verification now requires signatures, explicit trusted keys, and independently checked upstream provenance for every checksum; Gradle-generated origins and blanket trust are rejected by the local release gate.
- Profile-triggered executions now carry causal parent/depth metadata; repeated profile chains stop with named CAUSAL_LOOP terminal reasons in Run Log, Diagnostics, and the Context Inspector.
- Diagnostics now pairs stale engine heartbeats with Android 11+ historical process-exit reasons, timestamps, and downtime gaps, with an explicit unsupported-platform state below API 30.
- Scheduled triggers now persist expected fire times; the watchdog records overdue delivery once with delay, standby bucket, and battery/exact-alarm remediation in the Run Log.
- Admission-rejected executions are now retained as HELD rows with bounded redacted trigger data and the rejecting policy; Run Log offers linked manual replay, and held or user-starred rows are exempt from retention pruning.
- Profile editors and the Context Inspector can now simulate triggers with pinned synthetic events for every context family, showing predicate, expression, cooldown, and admission decisions without running a task or writing production run-log state.
- Automation lint now reports missing reversals, repeated state triggers, conflicting setting writers, and inter-profile loops during saves, imports, flow inspection, and Context Inspector review; equal-priority writer conflicts block while other findings remain actionable warnings.
- Variable renames now rewrite legacy and template references across action arguments, conditions, profile context bindings, and scenes atomically; referenced variables cannot be deleted without showing their dependent sites.
- The local quality gate now emits a JaCoCo debug report, enforces per-area instruction floors for scheduling, resilience, receivers, and UI utilities, and ratchets the JVM test floor to 1,049 passing tests; the newly covered areas include exact-alarm decisions, graceful degradation, time-event routing, notification message formatting, side-effect-free trigger simulation, automation lint, and profile lifecycle policy.
- Locale packaging now uses AGP's generated per-app language configuration with an explicit `en-US` default; incomplete locale placeholders are removed, and the release gate rejects alternate locales below the documented 80% translated-string threshold.
- Record the current evaluation decisions to wait on Glance and Navigation3 stability, and to keep unrestricted accessibility automation out of the product.

## v0.2.82

- Declare `ACCESS_NOTIFICATION_POLICY` so OpenTasker appears on the Do Not Disturb / Modes access settings page and DND access can actually be granted; `dnd.set`, `zen.rule.set`, and `zen.rule.clear` were dead on every device without it. Adds a manifest contract test. (#4)
- Fix XML import failing on-device with "disallow doctype decl": Android's Expat-backed parsers reject the Apache secure-parsing feature URI the importer treated as mandatory, so every import failed regardless of file content. The feature is now best-effort, benign DOCTYPE prologs in real exports are stripped in text before parsing, and doctypes with entities or external DTD references are still rejected (XXE-safe). (#5)
- Cover the importer with instrumentation tests that run on Android's own XML parser. The JVM
  suite cannot see this class of defect at all: desktop Xerces accepts the feature URI Android
  rejects: so #5 shipped with every unit test green. The new tests were checked against the
  pre-fix importer: four of six fail there, including the plain no-doctype import, with the same
  message users saw.
- Sign published APKs with a signing key kept in the repository instead of the machine-global
  Android debug keystore. That file is regenerated by the SDK tooling, and the key that signed
  v0.2.79 was lost that way. **Upgrading in place over v0.2.79 or earlier will fail with a
  signature mismatch: uninstall the old build first.** This is a one-time break; the new key is
  checked in, so future releases upgrade normally.

## v0.2.81

- Add an explicit Android predictive-back callback bridge with a legacy-compatible root-screen fallback and lifecycle-safe teardown.
- Add adaptive navigation regression coverage for compact/medium/expanded widths, large-font scaling, resize/fold state restoration, and accessible navigation semantics.

## v0.2.80

- Add a build-gated `event=sms_received` SMS/MMS trigger with sanitized sender/body metadata, sender/body filters, Android 17 OTP-delay disclosure, and Play-artifact exclusion.
- Add Android 16 Advanced Protection live detection, diagnostics/setup banners, and `event=advanced_protection` enabled/disabled transitions with reflection-safe callback teardown.

- Add Android 16 Bluetooth `bluetooth_key_missing` and `bluetooth_encryption_change` event contexts with device/security metadata, editor presets, permission setup copy, and low-SDK no-op gating.

- Add owned Android 15+ Zen rule set/clear actions with grayscale, dim-wallpaper, and night-mode effects, plus transient DND fallback on older Android versions.

- **App archive actions**: added SDK-gated `app.archive` and `app.unarchive` actions with bounded PackageInstaller status handling, package validation, explicit self-archive refusal, and fail-closed permission/installer errors.

- **Screen-recording trigger**: added Android 15/API 35-gated visibility callbacks, visible/not-visible editor presets, and setup guidance for `event=screen_recording` without capturing screen contents.

- **Bluetooth aggregate trigger**: added a tracked final-disconnect transition as `event=bluetooth_all_disconnected`, an editor preset, and multi-device sequence tests.

- **Offline bundle import**: added bounded clipboard/QR-text JSON import that reuses the existing disabled-by-default review before any database write, with malformed and oversized input rejection.

- **Companion presence trigger**: added user-confirmed CompanionDeviceManager association and revocation setup, OS-managed presence callbacks, and `event=companion_presence` present/absent matching without a scan loop.

- **Matcher pulse continuity**: profile matcher rebuilds now carry event-pulse sequence state across edits and suppress replayed push/share/boot deliveries per context slot, preventing reconcile-time drops and duplicate runs.

- **Room migrations and writes**: additive schema transitions now use Room 2.8 auto-migrations backed by the exported schema history, while semantic rewrites remain explicit; profile and variable writes use `@Upsert` to remove insert/update races.

- **Performance evidence**: added a validated baseline-profile artifact and a separate Macrobenchmark module covering cold start and first navigation, with explicit API 35+ device-run commands and no hosted-CI requirement.

- **Documentation truth**: the local quality gate now checks current README release claims and reports stale version, schema, and capability claims in historical research snapshots without treating those snapshots as current product documentation.

- **USB trigger**: tasks can now react to filtered USB/input-device attach and detach events with sanitized device identity metadata.

- **Shortcut publishing**: tasks can publish dynamic launcher shortcuts or request pinned shortcuts with bounded labels, stable IDs, and explicit task bindings.

- **Progress notifications**: added an Android 16 `Notification.ProgressStyle` action with ordered segments and a standard progress-bar fallback on older releases.

- **Adaptive shell**: medium and expanded windows now use a scrollable navigation rail with every destination visible, while compact windows keep bottom navigation; the layout switches from live window width so rotation and resize preserve the selected screen.

- **Scene authoring safety**: image drafts no longer save placeholder sources; picker-selected images must decode before save, invalid imports are rejected, accessibility descriptions/decorative state flow into overlays, and shared slider/image config validation is enforced by editor, import, diagnostics, and runtime.

- **Failure recovery**: added structured Try/Catch/End Try flow blocks with bounded exponential retry for explicitly idempotent actions, redacted `FLOW_ERROR_*` handler variables, and honest validation of retry bounds and block nesting.

- **Monitor and editor coverage**: callback monitor registration now has explicit retryable lifecycle semantics, AppUsage permission loss is covered as a pause/resume policy, shake debounce and exact-alarm fallback are locked down, and Compose task-editor drafts are tested across saved-instance restoration.

- **Build toolchain**: synchronized Kotlin 2.4.10, KSP 2.3.10, Compose BOM 2026.06.00, Lifecycle 2.11.0, Coroutines 1.11.0, and stable immutable collections 0.5.1. Gradle remains pinned at 9.4.1, with refreshed SHA-256 verification metadata for the complete resolved graph.

- **Foreground precision**: application contexts can now constrain a package to an exact or bounded glob Activity component. UsageStats class names flow through the Context Inspector, while missing OEM component data is shown as unavailable and never degrades a configured component match to package-only.

- **Database privacy**: OpenTasker now encrypts the complete Room database with the F-Droid-compatible SQLCipher Community Edition. A random database key is wrapped by Android Keystore, existing plaintext files migrate atomically before Room opens, managed backup validation understands encrypted files, and incorrect keys fail closed.

- **Native release safety**: the local release gate now inspects every packaged ELF library and fails if any PT_LOAD segment is below 16 KB alignment. The current SQLCipher, DataStore, and Compose native payloads pass the audit.

- **Predictive back**: audited the target-37 activity and Compose surfaces. The manifest is opted into `OnBackInvokedCallback`, `MainActivity` has no legacy `onBackPressed()` override, and dialogs consistently use Compose `onDismissRequest`, preserving both gesture and 3-button dismissal paths through AndroidX.

- **Media context**: added a level-triggered `media_active` state with optional active-package matching. It observes local audio playback and accessible media sessions, emits stop transitions, and fails closed when notification-listener access is unavailable.

- **Keyboard actions**: added `ime.info` for current/enabled input-method variables and `ime.set` for enabled-target validation plus the system picker. Android does not allow a normal app to silently choose another keyboard, so that limitation is reported explicitly.

- **Temporary state**: added a bounded `state.temporary` action for brightness, volume, ringer mode, and DND. It captures the prior value, applies the requested setting, and uses a replaceable unique WorkManager job to restore it after a duration, including after process death.

- **Edit history**: task, profile, and scene edits now keep a bounded five-step undo/redo stack. Undo moves one revision at a time without discarding newer history, redo restores newer revisions, and saving after an undo starts a new branch. Scene edits are snapshotted with the full scene so dimensions and names recover as well as elements.

- **Global search**: added a live cross-project search for profiles, tasks, actions, variables, and scenes. Results include task/profile/scene references and deep-link into the matching editor or library surface without indexing secret variable values.

- **Personal-data actions**: added bounded clipboard get/set actions and a contacts lookup action. Clipboard and contact outputs are marked sensitive and never written to run-log messages; unattended contact lookup requires an explicit Setup grant, while Android 17+ picker mode uses a field-scoped selection with a timeout.

- **Quick Settings tiles**: added four active per-task tile slots with long-press configuration, persistent task/label/subtitle/icon/state settings, direct task dispatch, slot-aware tile events, and a functional `tile.set` action.

- **Visual system**: the command-center shell now uses a calmer sage/graphite palette, larger readable type, tighter spacing tokens, compact headers, border-light navigation, and text-led status indicators. Profile/task summaries and action/context rows rely on grouping and hairline rhythm instead of nested outlined boxes. The nine-page redesign reference is preserved at `design/mockups/opentasker-command-center-v2.png`.

- **Execution reliability**: service-owned task runs now pass through a persisted admission controller with global and per-profile active limits, burst windows, and a circuit breaker. Rejected runs are recorded as skipped with an explainable reason, while accepted leases are released safely even when cancellation unwinds the coroutine tree.
- **Execution safety**: statically provable `task.run` cycles are surfaced during imported-profile review, and newly created or edited enabled profiles are held disabled until the feedback-loop risk is explicitly reviewed.

- **Setup clarity**: the checklist now separates engine baseline, enabled-automation requirements, optional integrations, and reliability guidance. Permission rows are derived from enabled profiles and reachable task actions, so an empty workspace no longer reports unrelated automation blockers.

- **Execution identity**: profile, manual, widget, shortcut, notification, Locale, Scene, and external runs now share a bounded structured envelope and idempotent command ledger. Run Log entries persist one execution ID, producer, causal parent, and redaction-safe terminal reason; active execution state and external dispatch preserve the same identity across admission, cancellation, and terminal projection.

- **Diagnostics**: engine health now aggregates timestamped Loading/Ready/Stale/Error evidence instead of treating one old observation as current. Heartbeat freshness, matcher failures, standby throttling, exact-alarm fallback, watchdog failures, scheduler constraints, advanced-protection warnings, and active/pending executions expose concrete reasons in Diagnostics and the redacted report.

- **Context observation**: calendar and sun event pulses now use one demand-counted hot bus shared by engine matchers and the visible Context Inspector. Calendar queries start only when a calendar event is requested, and the Inspector releases its collectors when it leaves the screen while showing Loading/Ready/Stale/Error observation health and age.

- **Localization coverage**: secondary navigation, workspace notices, ViewModel messages, Context Inspector, Run Log, Diagnostics, and Flow graph copy now resolve through Android resources, with source-contract tests preventing new hardcoded visible English.

- **Locale compatibility**: host component discovery and broadcast transport are injectable for a deterministic synthetic setting/condition plugin fixture. Instrumentation coverage now exercises configuration, fire/query dispatch, request-query events, result codes, and bundle-argument redaction without depending on a third-party plugin installation.

- **Home Assistant bridge**: added a bounded outbound webhook action using the existing HTTP/LAN policy. HTTPS is the default, webhook URLs and JSON payloads are redacted, payloads are capped at 16 KB, and only transient failures receive capped exponential retry.

- **MQTT bridge**: added `mqtt.publish` with an in-app MQTT 3.1.1 QoS 0/1 client, platform TLS, retained messages, bounded payloads/timeouts, optional credentials, and private-LAN gating for cleartext. No new client dependency is required for F-Droid.

- **Push trigger spike**: added an authenticated `event=push` bridge for a de-googled UnifiedPush distributor, with a per-install Setup token, bounded payloads, duplicate suppression, and redacted event metadata.

- **XML migration**: expanded XML import/export mappings for safe notification, variable, speech/vibration, volume/brightness/timeout, torch/media, app/URL, screenshot, and structured flow actions. Unsupported actions remain explicit, and lossy notification/volume fields are listed in the migration report.

- **Profile sharing**: added an editable local community-share preview for workspace and imported bundles. The preview accepts bounded screenshot attachments with local thumbnails, renders trust and safety findings, exposes the computed bundle import plan, and hands off to the existing variable-conflict review before any Room write.

- **Preflight runner**: added side-effect-free task/profile previews with bounded synthetic event variables, flow branch decisions, expanded arguments, setup gaps, intended effects, and explicit blockers for unsupported actions. The review surface never invokes runtime actions or persists variables.

- **Intent dispatch**: generalized `intent.launch` into bounded activity, explicit broadcast, and explicit service delivery with URI/MIME support, allowlisted flags, capped primitive extras, ordered-broadcast result capture, and exported-target checks. Unsafe URI schemes, parcelable-style extras, ambiguous or non-exported external targets, and unapproved implicit broadcast/service dispatch fail closed.

- **Local projects**: added a first-class Room-backed workspace boundary with atomic Default-project migration, project-scoped runtime variables, shared filtering across automation surfaces, project-preserving bundle import/export, cross-project reference warnings, and explicit variable-safe reassignment before deletion.

- **Structured data**: `data.read` now supports bounded HTML parsing with CSS selectors and normalized element text. The jsoup dependency is pinned, checksum-verified, MIT-licensed, and performs no network I/O in the action.

- **Received Share trigger**: OpenTasker now appears in Android's Sharesheet for bounded text, URLs, MIME-typed content, and single or multiple file/content URIs. Share filters can match MIME, text, URI, and multiplicity; sanitized `share_*` variables reach the selected task, while oversized and arbitrary Parcelable extras fail closed.

- **Nested context logic**: profiles can now persist and edit recursive ALL/ANY/NOT expressions over their existing context leaves. Legacy implicit-AND profiles remain unchanged, the Inspector explains the evaluated tree, OpenTasker bundles preserve grouping, and XML export reports its unavoidable flattening.

- **Flow validation**: added a complex graph fixture covering multiple contexts, conditional branch labels, subflow markers, missing-task repair targets, continuation semantics, and screen-reader summaries. The Flow surface keeps zoom/pan and picker-backed add commands, while direct drag/drop persistence remains deferred until those editor paths have broader UI coverage.

- **Release trust**: a generated `tools/release-truth.json` manifest now owns version/code, Android SDK, dependency, capability-count, bundle/Room schema, and immutable artifact-commit claims. The local quality gate validates the manifest against shipped source, README, and F-Droid metadata with configuration-cache-safe verification.

- **Execution authoring**: profile editing can now select or clear an exit task; task editing exposes the previously stored collision policy; action editing exposes conditions and continue-after-failure; and task cards provide accessible move-up/down controls backed by a transactional history snapshot. Task collision admission now runs at the shared execution boundary for profile, manual, nested, widget/shortcut, notification, and external requests: Abort new logs a skipped run, Abort existing cancels the active coroutine tree, Wait serializes requests, and Run both permits overlap. Profile re-trigger mode remains the earlier profile-specific decision, while the referenced task's collision policy is the global last-mile rule.

- **App authoring**: application, notification, app-launch/kill, intent-launch, and Locale plugin package fields now share a searchable installed-app picker. Results show icon, label, and package from Android's scoped package visibility, Application contexts can reuse the latest package observed by the Inspector, and validated manual entry remains available without requesting `QUERY_ALL_PACKAGES`.

- **Build supply chain**: the Gradle 9.4.1 binary distribution is now pinned with Gradle's published SHA-256, and the stale 8.13-era executable wrapper JAR has been regenerated from 9.4.1. The local release gate verifies the configured version/URL, distribution pin, and checked-in JAR against independent expected hashes before it invokes Gradle, records both hashes in its report, and has a release-truth contract that fails if the property, gate pin, or binary drifts. The documented wrapper-upgrade procedure treats the URL, distribution hash, JAR, JAR hash, scripts, and test as one rollback-friendly change. The gate's Room-schema Git check also resolves a mapped drive to its canonical share and supplies that exact safe-directory identity, so it works from the repository's supported `Z:\` location without weakening Git ownership checks globally.

- **Bundle data integrity**: schema-1 OpenTasker exports now pass through an explicit, deterministic schema-1→2 migration with a checked-in golden fixture, while future schemas fail before domain decoding. Import review enumerates every same-name variable and requires an explicit keep, deterministic rename, or replace decision; safe programmatic imports preserve existing values by default, and replacing an existing secret changes its value without declassifying it. Task IDs are remapped across profile enter/exit links, scene gestures, `task.run`, and notification buttons inside one Room transaction, with rollback tests covering a conflict failure after task insertion. The first on-device secret replacement test also exposed and fixed Android Keystore rejecting the secret codec's caller-supplied GCM IV; encryption now lets the Keystore generate the nonce and stores it in the authenticated envelope.

- **External task dispatch**: Locale setting-plugin fires and scene tap/long-press bindings now construct `RUN_TASK` requests through one explicit protocol-v2 builder instead of duplicating raw intent strings. Both paths had omitted `PROTOCOL_VERSION=2`, so the hardened external receiver rejected them before enqueue. The shared builder validates task IDs and variable names, bounds values/counts, preserves a canonical source label into the run log, and is protected by a source contract that rejects new raw internal `RUN_TASK` producers; unknown or legacy external protocol versions remain fail-closed.

## v0.2.79

- **Backup & restore**: selecting a database to restore now opens a review instead of staging it immediately. Selection previously replaced the pending-restart journal outright, so a user could not inspect the candidate, could not tell it apart from a restore staged earlier, and had no way to back out. The review reports the source, size, schema version, compatibility, and profile/task/scene/variable/run-log counts, names the staged restore it would replace, and stages nothing until Stage is pressed. Setup gained a "Cancel staged restore" action that removes only the validated pending journal: backups, the live database, and the pre-restore snapshot are untouched: and the pending banner now describes what is actually queued (including a staged file that has since become unreadable).

- **Run logs**: the Run Log now shows what the engine is running *right now*: task, origin, current step, and elapsed time: with a Cancel button for each. Previously the service tracked its jobs privately and the UI showed only completed runs, so a runaway automation (a long wait, a hung request, an accidental loop) was invisible and unstoppable short of force-stopping the app. Cancel unwinds the whole run including nested "run sub-task" steps and any bounded blocking action suspended inside it, and records a terminal **Cancelled** outcome: a distinct state from Skipped, which means the run never started.

- **External intents (breaking, protocol v2)**: `RUN_TASK` is now asynchronous. It previously held the broadcast open with `goAsync()` until the whole task finished and returned its terminal success: but Android expects broadcast work to complete in roughly 10 seconds while an OpenTasker task can wait up to 30 minutes, so the reply reported an outcome that had not happened yet and the system could kill the receiver mid-run with no run-log entry. The receiver now authenticates, validates, hands the run to the foreground engine service, and replies immediately with `ACCEPTED` plus an execution ID; callers poll terminal status with the new `com.opentasker.action.QUERY_EXECUTION`. Results are retained for the 64 most recent executions and survive a process restart, and a run that was in flight when the engine died resolves to `FAILED` rather than leaving a caller polling forever. Callers must declare `com.opentasker.extra.PROTOCOL_VERSION=2`; a request without it is refused with an explicit error naming the required extra rather than being silently reinterpreted. `SET_PROFILE_ENABLED` and `QUERY_STATUS` are unchanged. See `docs/EXTERNAL_INTENTS.md`.

- **Run logs**: each step now records the variables it actually set. Traces previously showed only the values that went *into* an action, so a finished run never answered "what did this task write?". Every step captures its task, global, and array deltas (added vs. updated; a rewrite of the same value is not recorded), and the Run Log renders them in an expandable per-step inspector next to the existing expression debugger. Secret-derived values are redacted at the serialization boundary, so the raw value never reaches the stored log.

- **Engine**: the automation-mode dispatch rules (SINGLE suppression, RESTART preemption, the QUEUED cap, exit tasks never consuming cooldown) and cooldown reservation are now pure, directly tested components that the foreground service delegates to, instead of logic reachable only through a running service. Cooldown check-and-reserve is locked against the check-then-write race where two contexts matching the same profile in the same instant both start a run.

- **Actions**: the capability contract is now total and fails closed. An action that was registered but never classified used to report itself as "Ready" by default; every action now needs an explicit contract entry, and an unreviewed one is Unsupported. `app.kill` is marked Unsupported (force-stopping another app has always been impossible without privileged access, but it advertised itself as working and failed only at run time). `screen.timeout` is correctly gated on Write Settings, which the app now actually declares: `WRITE_SETTINGS` was missing from the manifest, so `Settings.System.canWrite()` could never become true and both it and Set brightness were permanently broken while claiming to be one grant away. Setup gained a "Modify system settings" row with a working deep link. Wake-on-LAN is gated on local network access on Android 17+. The README's action counts are now derived from the registry and verified (they had drifted to 58/59 against an actual 60).

- **Data integrity**: deleting or renaming a task is now reference-safe. Deletion previously checked only a profile's enter/exit task columns, so a task referenced by another task's "run sub-task" step, a notification button, or a scene tap/long-press gesture could be deleted out from under them; a rename silently broke every reference that named the task. Deleting a referenced task now lists every dependent object and requires an explicit choice: reassign them all to another task, or clear the optional ones: applied in a single transaction (a profile's enter task cannot be cleared, so only reassignment is offered when one is present). A rename pins name-based references to the task's stable id first. The same rewriter also fixes OpenTasker bundle import, which never remapped task-to-task references inside imported actions: an imported "run sub-task" step pointed at whatever local task happened to own the exporter's id.

- **Security**: stored action arguments are now redacted everywhere they are displayed, not just in runtime traces. The task list and the flow graph previously joined raw arguments into their subtitle, so an HTTP `authorization` header, request `body`, or query string typed into an action appeared on screen, in screenshots, and in accessibility semantics. A single shared formatter (`ActionArgumentSensitivity`) now decides what is masked, driven by an explicit `sensitive` flag on the action's registered field metadata and backed by an argument-name heuristic so unregistered actions and forward-compatible keys fail closed. `var.set` masks its value when the variable it writes is itself named like a secret, and a source guard prevents any new surface from rendering raw arguments.

- **Diagnostics**: the engine-health panel now shows a "Scheduled jobs blocked by" row that reports, in plain language, why the app's deferrable jobs (watchdog, log pruning) are still pending: app standby bucket, no connectivity, not charging, out of run quota, device thermal/power state, and so on: using Android 14+ `JobScheduler.getPendingJobReason`. It answers the common "why hasn't my scheduled automation fired" question; below Android 14 or when nothing is blocking, it reads "Nothing blocking".
- **Security**: secret/taint flags on global and array variables are now monotonic: once a variable is marked sensitive it stays sensitive for the life of the run. A concurrent plain write from another parallel profile run can no longer race the flag off and leak the value into a later log or trace (the flag is set before the value is published and never cleared by a subsequent write).
- **Run logs**: an action that fails while consuming a secret-derived argument now records its real error class and location (e.g. `threw: request failed for <redacted>`) instead of the opaque blanket "details redacted" message. The raw secret value is scrubbed from the message and the throwable cause is dropped, so failures stay debuggable without leaking the secret.

## v0.2.78

- **Diagnostics**: the engine-health panel now flags a throttled app-standby bucket (`RARE`/`RESTRICTED`) with an explicit warning pointing to the battery-optimization exemption, and the overall health indicator treats any throttled bucket (not just `RESTRICTED`) as unhealthy.
- **Contexts**: Location conditions gain a "Match when outside" toggle for geofence-exit automations ("fire when NOT at a place"), with dwell measured outside the radius. Existing inside-only geofences are unchanged, and the FOSS evaluator, matcher, and dwell tracker all honor the mode through the shared evaluator.
- **UI**: selected filter chips and rows now use an opaque composited fill (`selectedContainerColor`) instead of a translucent alpha-on-alpha wash, so the selection reads as a distinct solid fill in both the AMOLED and light themes rather than being distinguishable only by its border.
- **Security**: the exported external-trigger receivers (`AutomationTargetReceiver`, `LocaleSettingFireReceiver`) now declare `android:intentMatchingFlags="enforceIntentFilter"` so incoming intents must match their declared filters (blocking mismatched-action redirection), and debug builds enable StrictMode `detectUnsafeIntentLaunch()`.
- **Networking**: the ACCESS_LOCAL_NETWORK (Android 17+) policy is now a pure, unit-tested function covering the below-37 no-op, granted, and denied/revoked paths; LAN actions continue to fail closed with a clear "grant it in Setup" message.
- **XML import**: the `Wait` action now reads its five fixed time fields (ms/seconds/minutes/hours/days) by their argument index instead of a dense list, fixing imported waits that were mis-scaled by up to 1000× when zero fields were omitted from the export.
- **Diagnostics**: detects Android 16 Advanced Protection Mode (API 36+, read defensively via reflection so it fails closed and is a no-op below 36) and surfaces its state plus a graceful-degradation note in the engine-health panel: OpenTasker's triggers keep working since it uses no Accessibility service, but privileged extensions may be limited while it is on.

## v0.2.77

### Roadmap drain (correctness, security, and consolidation)

- **Engine**: sub-task (`task.run`) input variables are now scoped to the child invocation, so lowercase inputs no longer leak into the parent task's later actions. QUEUED-mode retriggers arriving while a task is running now queue instead of being dropped as "cooldown active": the cooldown is reserved only when a fresh run actually starts. Notification-button taps run inside the foreground `AutomationService` instead of the receiver's ~10 s `goAsync` window, so long tasks (e.g. `flow.wait` up to 30 min) complete and log reliably.
- **Actions**: the `download` action now delegates to the shared `HttpRequestAction` transport (same-origin redirects, atomic fsync'd writes, the 50 MB cap, cleartext-private DNS, and the LAN-permission gate) instead of a parallel OkHttp path; downloads land in the shared `user_files` sandbox so `file.*` actions can read them. `FileActions` reads/writes with no-follow (`O_NOFOLLOW`) semantics and rejects symlinked path components, closing a TOCTOU sandbox-escape window. Notification-button PendingIntents use a collision-free request-code allocator so a newer notification can no longer overwrite an older button's intent.
- **Import/validation**: `InputValidation` field limits (name length, task priority, non-empty actions, blank action type, profile name/cooldown) are now enforced at the OpenTasker bundle import boundary and on profile save, instead of being an unenforced module.
- **Scenes**: a scene slider bound to a task now fires it on release with the value exposed as a variable; task-firing overlay controls (button and bound slider) drop obscured touches (`filterTouchesWhenObscured`) as a tapjacking guard. The multi-selection is reconciled when the element list changes and is preserved while dragging a selected member. The resize handle and Run Log expression-debugger expand control now meet the 48 dp touch-target minimum.
- **UI/polish**: flow-canvas connectors are drawn in density-correct dp (were raw px, misaligned at density ≠ 1×) and the sub-task badge keys off a structural node flag rather than an English literal. Removed the dead `PremiumComponents` module and the deprecated edge-to-edge status/navigation bar color setters.

## v0.2.76

### Deep audit fixes (2026-07-17)

- **Engine**: exit tasks now run on their own job slot and never consume the profile cooldown, so a cooldown, SINGLE-mode in-flight enter task, or RESTART can no longer silently drop the exit task. Closed a QUEUED lost-task race where a retrigger could be enqueued into a queue whose consumer had already decided to exit.
- **Engine**: plugin conditions no longer flap: the shared Locale plugin poll source multiplexes every subscription, so the matcher now holds state for results addressed to a different plugin/bundle instead of driving every plugin context true→false→true each 30 s cycle. The internal `sun_tick` minute pulse can no longer satisfy a generic/blank-filter EVENT context (previously firing imported event profiles every minute); blank-event/blank-filter specs fail closed.
- **Contexts**: all-day calendar events match on the local day instead of the raw midnight-UTC bounds (they were shifted by the zone offset). The Context Inspector is now read-only and no longer resets the engine's persisted location dwell timers, and its match explanations honor OR groups like the engine. Serialized the two-thread state-source merge and synchronized camera/mic AppOps start/stop against a watcher leak.
- **Data**: added indexes on `run_logs(timestamp)` and `edit_history(entityType, entityId)` (schema v8, migrated + instrumented).
- **Actions**: `download` runs on OkHttp with a policy-DNS hook so the cleartext private-LAN rule and the API 37 `ACCESS_LOCAL_NETWORK` gate are enforced against the addresses actually connected to (closing a DNS-rebinding TOCTOU), fails on non-2xx instead of saving a redirect stub over a good file, and fsyncs before the atomic rename. `tile.set` fails honestly and is capability-gated Unsupported instead of reporting a no-op Success. `screen.timeout` rejects the "0 = never" value that actually turns the screen off immediately. `flow.wait` at its 30-minute maximum no longer always times out; `sound.play`/`tts.speak` get a 10-minute budget and TTS queue failures fail fast. `datetime.*` zone typos fail closed; `data.read` CSV supports RFC 4180 quoted fields. Added missing editor fields for ping, download, sound.play, and media.mute.
- **UI**: fixed a Diagnostics crash from duplicate log keys (now keyed on a monotonic sequence) and stopped its polling while backgrounded. The one-time NFC write is disarmed on dialog close, expires after 60 s, and runs its tag I/O off the main thread. `deleteVariable` reports real success/failure instead of an optimistic toast; undo no longer reports false success; `updateTask`/`updateProfile` are transactional. Editing an unknown action type shows a message instead of a dead tap. The context editor blocks saving garbled TIME windows and out-of-range coordinates. New profiles default to disabled, the enter-task selection no longer resets mid-edit, and backup state loads off the main thread.
- **Theming**: scene warning text follows the applied theme's luminance (was near-invisible in Light-app-on-dark-system), the Locale plugin edit activity honors the persisted theme, run-log detail lines no longer render twice, and the scene overlay is clamped on screen so it can't be dragged fully offscreen. Removed dead duplicate helpers.

### Prior unreleased work

- **Diagnostics**: added a secondary Diagnostics destination with live engine heartbeat, active foreground-service types, app-standby bucket, exact-alarm delivery, last matcher failure, WorkManager watchdog stop reason, bounded process logs, and redacted crash previews. Shared diagnostic reports now include that health snapshot, up to 100 ring-buffer entries, and bounded crash excerpts; Authorization/Bearer credentials are redacted in addition to existing secret patterns.
- **Background reliability**: time/day contexts now consume AlarmManager wake pulses in addition to an aligned in-process minute clock, so a Doze wake reaches the matcher instead of only producing a log line. Inexact fallback alarms use `setAndAllowWhileIdle`; a persisted service heartbeat and 15-minute WorkManager watchdog re-arm dropped ticks, and foreground-service timeout leaves a recovery alarm armed before shutdown.
- **Variable reliability**: global write-back now compares each run against its hydrated snapshot under a process-wide mutation coordinator and publishes accepted rows as one Room batch. Concurrent runs merge disjoint globals without loss; stale same-global writers preserve the first committed value and add an explicit conflict note to the run log instead of silently clobbering it.
- **Variables**: unified variable-name normalization across runtime writes, `var.persist`, the Variable vault, durable storage, and XML imports. Any uppercase letter now consistently identifies a global; all-lowercase names stay task-local, explicit lowercase persistence targets are promoted instead of silently disappearing, invalid targets fail visibly, and root-local event values cannot leak into durable snapshots.
- **Networking**: replaced the split HTTP GET/POST editor actions with one cancellable `http.request` transport on OkHttp 5.4.0. It supports GET/HEAD/POST/PUT/PATCH/DELETE/OPTIONS, bounded structured query/header/auth input, inline or file bodies, status/header/body variables, atomic response files, per-stage timeouts, and explicit no-redirect/same-origin redirect policy. TLS bypasses and cross-origin redirects fail closed, cleartext remains private-LAN-only, header traces redact credentials, and stored GET/POST IDs remain hidden compatibility aliases.
- **Release/docs**: expanded the release-truth contract from README-only checks to source-derived capability and version checks across architecture, dependency, F-Droid, scenes, visual flow, Shizuku, Termux, and Locale documentation. The gate excludes explicitly historical dependency logs and includes a deterministic stale-document failure example.
- **Backup reliability**: encrypted `.otbackup` exports now use chunked format v2, authenticating each bounded 64 KiB frame plus an explicit terminal frame before validated restore staging is atomically published; v1 backups remain restorable. Wrong passphrases, corruption, truncation, cancellation, write failures, and interrupted staging clean temporary plaintext without replacing an existing pending restore, while startup restore keeps its pending journal through same-directory atomic database replacement.
- **Battery/reliability**: production Wi-Fi, connectivity, app-usage, shake, camera/mic, package, and Bluetooth context monitors now start only while an enabled profile depends on them and stop after the final dependent profile is disabled or deleted. Profile edits reconcile reference counts without duplicate registrations, and an explicit subscription barrier prevents a newly activated pulse source from firing before its matcher is listening. Camera/mic AppOps pulses are now also wired into event-context matching.
- **Security**: every built-in action now has an explicit data-access, external-transmission, device-control, destructive, or local-only classification. Bundle schema v2 carries a computed task/profile power manifest and flags potential data-to-external chains; unknown actions fail before import or task side effects. Imported profiles persist a review-required state, stay outside the engine registry, and require an in-app acknowledgement before their first enable.
- **Security**: global variables can now be explicitly stored as Android Keystore-backed AES-256-GCM secrets. Secret provenance survives legacy/template expansion and derived writes, redacts nonsensitive argument fields, action logs, traces, and failures, and keeps values out of ordinary OpenTasker/XML exports. Cross-device or key-loss restores fail closed with a deliberate re-entry flow.
- **Maintainability**: split the scene library's list/cards, interactive canvas, element dialogs, and overlay controls into focused Compose modules; the public screen is now a 160-line coordinator protected by source-boundary, localization, accessibility, and scene behavior tests.
- **Security**: Termux scripts now require a Setup-managed SHA-256 allowlist and a matching Termux-side preflight hash before every run. The app declares and requests `RUN_COMMAND`, requires Termux 0.109+ result support, receives results through a non-exported one-shot callback, bounds arguments/stdin/timeouts/stdout/stderr/pending commands/rate-limit state, redacts captured content from logs, and can map stdout, stderr, exit code, and original lengths to variables.
- **Data safety**: completed the fail-closed stored-payload boundary across manual, widget, notification, external-intent, export, inspector, and widget-configuration paths; corrupt rows stay untouched for database recovery and skipped runs now record the reason. Edit-history pruning is also entity-scoped, so trimming one task can no longer delete another task, profile, or scene history.
- **Scenes**: overlay rendering now uses the editor's authored scene projection and exact element bounds, supports overlapping elements and bounded local-image decoding from persistable content URIs, and reads both legacy slider `progress` and current `value` deterministically.
- **Reliability**: notification action buttons now bind to immutable task IDs through a task picker. Renames preserve bindings, deleted tasks fail visibly, and legacy name bindings migrate only when the name is unique; duplicates never select an arbitrary task.
- **Scenes**: multi-selected elements now move as one rigid, edge-clamped mutation with one transactional undo snapshot; resize gestures use independent horizontal and vertical canvas scales and stay within scene bounds.
- **Onboarding**: first-run template onboarding now completes only after an explicit skip or successful install and resumes after dismissal or recreation. Runtime permission results update Setup immediately, repeated denial routes to app settings, and grant/revocation resets recovery state.
- **Accessibility**: scene overlays now use a 48dp close target, expose screen-reader move actions, and retain a proper touch click path. Profile switches, task/profile actions, nested action/context controls, run-log filters, and expression details now expose specific names and authored state without duplicate decorative icon announcements.
- **Platform**: Android 17 audio hardening is now eligibility-aware instead of disabling every audio action. Visible task launches and while-in-use-eligible automation services attempt sound, TTS, volume, ringer, mute, and media-key operations; boot/background runs fail before side effects with recovery guidance, while exact-alarm access is honored only for alarm-stream changes.
- **Security**: Shizuku permission can no longer promote elevated capabilities or route commands through an ordinary app-UID `ProcessBuilder`. The kill switch is persisted and defaults on, Setup distinguishes stopped/permission/unavailable/disabled states, and every elevated action remains `Unsupported` until a privileged user-service transport exists.
- **Security**: OpenTasker JSON and XML imports now enforce shared entity/action/context/scene/string budgets, plus streaming token/node and nesting preflights before model or DOM allocation. Named violations fail before the Room transaction.
- **Release**: added one local quality/release gate covering blocking lint, the JVM test floor, Room schema drift, Android-test compilation, resolved dependency/repository/checksum policy, a CycloneDX SBOM with OSV advisory results, configuration-cache reuse, and Play/F-Droid release assemblies. Enabling permission lint also caught and fixed the missing manifest permission for the shipped vibrate action.
- **i18n**: moved action/context catalogs, setup and backup copy, capability diagnostics, widget plurals, and scene-overlay labels to Android resources; seeded Spanish setup translations, enabled `en-XA`/`ar-XB` debug pseudolocales, and expanded localization guards.
- **Reliability**: Wake-on-LAN now rejects MAC addresses with mixed `:`/`-` separators (e.g. `AA:BB-CC:...`); a consistent separator is required.
- **Actions**: added a text/regex action pack: **Match Text** (`text.match`, captures become an array), **Replace Text** (`text.replace`, `$1` group refs), **Split Text** (`text.split`, literal or regex), **Join Text** (`text.join`), and **Substring** (`text.substring`). Regex uses the linear-time RE2 engine with bounded pattern/input sizes, so patterns can't hang the runner.
- **Actions**: added date-time actions: **Format Date/Time** (`datetime.format`), **Parse Date/Time** (`datetime.parse`), and **Add to Date/Time** (`datetime.add`). Convert between epoch milliseconds and formatted strings with optional time zones, and do calendar-aware date arithmetic (seconds through years), all deterministic and offline. Fixed units are exact zone-independent deltas; months/years honor calendar length.
- **Actions**: added a **Read Data** action (`data.read`) that parses JSON, CSV, or XML into variables entirely on-device: ideal for turning HTTP responses and file contents into usable automation data. Supports JSON path selectors (`items[0].name`), CSV column/cell selection, and XML element paths (`root/item/name`), sets an array plus a `%var_count`, is size-bounded, hardened against XML external entities, and fails closed on malformed input or an unresolved selector.
- **Security**: the external-automation broadcast target now bounds the number of supplied variable extras (64) in addition to the existing per-value length cap, name validation, and signature permission.
- **Interoperability**: OpenTasker bundle import now tolerates hand-edited JSON: `//` comments, trailing commas, and case-insensitive enum values decode cleanly, while unknown keys and oversized bundles are still rejected. Export output is unchanged.
- **Reliability**: task execution now runs off the main thread. Every run path (manual, profile trigger, widget/shortcut, notification action, Locale/external) executes actions on `Dispatchers.IO`, and the automation service's matching/dispatch runs on `Dispatchers.Default`. Previously blocking actions (HTTP GET/POST, download, ping, Wake-on-LAN, file I/O) launched from the main thread threw `NetworkOnMainThreadException` and failed silently. Debug builds now install StrictMode to flag any accidental main-thread disk/network I/O.
- **Privacy**: SMS recipient numbers are now masked in run logs (e.g. `***6789`) instead of stored in full: run-log redaction does not otherwise scrub phone numbers.
- **Reliability**: hardened smaller action/import edge cases: the Termux script action no longer passes a spurious empty argument when `arguments` is blank or double-spaced; `file.list` reports a clean "invalid file name pattern" failure instead of leaking a raw Java exception for a bad glob; and OpenTasker bundle import no longer counts updated variables as newly inserted.
- **Reliability**: hardened the variable engine. A `var.set` targeting a huge array index (e.g. `%X[2000000000]`, reachable from an imported/shared profile) no longer tries to grow a multi-billion-entry list: out-of-range writes fail closed. Array storage now evicts the genuinely least-recently-used array at its cap instead of an arbitrary one, and is synchronized for concurrent tasks. Ternary conditions whose test contains parentheses (e.g. `(%A(+1) > 5) ? a : b`) are now parsed correctly instead of silently falling through.
- **Reliability**: event/notification text matching with `regex=true` now uses the linear-time RE2 engine (as variable regex already does) instead of the JDK backtracking engine, so a pathological user pattern can no longer hang the matcher on an incoming event.
- **Correctness**: battery-level triggers now normalize `EXTRA_LEVEL` against `EXTRA_SCALE`. On devices that report a non-100 scale (some report 255), `battery_level` thresholds previously never/always matched.
- **Security**: the exported Locale fire receiver now requires a revocable execution grant. Any app could previously broadcast a chosen task id to the receiver and have OpenTasker run it. Configuring the plugin now issues a high-entropy token bound to the selected task; the receiver dispatches only when the incoming bundle carries a token that is still stored and bound to that exact task, so forged, missing, mutated, revoked, and deleted-task grants are rejected without dispatch. Grants are revoked automatically when their task is deleted.
- **Networking**: cleartext HTTP to LAN/private hosts now actually works. The network-security config previously listed private ranges as `<domain>` hostnames (Android has no CIDR support there), which silently blocked every literal LAN IP. Cleartext is now gated solely by the runtime policy: HTTPS stays the default, `allow_http` is an explicit opt-in, and any host not resolving to a loopback/link-local/site-local/IPv6-ULA address is rejected before a connection opens. IPv6 Unique Local Addresses (`fc00::/7`), previously misclassified as public, are now recognized.
- **Variables**: global (`%UPPERCASE`) variables and `var.persist` values are now genuinely durable. Every execution path (manual run, profile trigger, widget/shortcut, notification action, Locale/external intent) hydrates persisted globals before running and commits any globals changed during the run to the database before reporting success, so they survive across runs and process restarts. Local (lowercase) variables still never escape their invocation, and the Variables vault now reflects real global state.
- **Reliability**: the running automation engine now reconciles itself from the profiles table. Creating, editing, enabling, disabling, or deleting a profile rebuilds matchers and plugin subscriptions live, without needing a service restart, while leaving any in-flight task run untouched. Purely cosmetic edits (name, group) no longer thrash the engine.
- **Data safety**: corrupt stored automation payloads now fail closed. Task, profile, and scene rows whose JSON no longer decodes are surfaced with the exact record and field, cannot be executed (profiles skip them with a run-log note and `task.run` refuses corrupt sub-tasks), and cannot be overwritten by the normal editors (the raw bytes are preserved for undo/backup recovery). Scene edits now also snapshot to edit history, and stored payloads decode through a shared codec that tolerates unknown additive fields.
- **Release**: refreshed the draft F-Droid metadata pin and local fdroidserver lint/build evidence for `0.2.75`/`77`.
- **Release**: added the Kotlin/Gradle dependency verification hashes needed by clean fdroidserver source checkouts.
- **Reliability**: hardened database backup creation so local backups wait for a complete WAL checkpoint, publish only schema-validated copies, clean up failed temporary files, and keep backup UI state from getting stuck after failures.
- **Testing**: added Compose instrumentation coverage for setup onboarding, task/profile editor validation, action/context required-field validation, scene creation, and incompatible import review states.
- **Accessibility**: added repeatable source gates for setup, profile/task editors, action/context editors, scenes, destructive dialogs, and run-log states; converted remaining app-shell and setup semantic labels to string resources.
- **i18n**: completed the core active automation, editor, flow, scene, and premium-state string-resource extraction pass; added a JVM source guard for hardcoded Compose strings and valid Weblate locale targets.
- **Reliability**: routed remaining direct platform log calls through `AppLogger` and added a source-level regression guard so `android.util.Log` stays isolated to the logging wrapper.
- **Maintainability**: finished the active-automation shell split into owned view-model, list, editor, action, and context modules while keeping `ActiveAutomationUi.kt` under 1,500 lines.
- **Release**: synced draft F-Droid metadata and the PowerShell release verifier with the current `0.2.75`/`77` Gradle release contract.
- **Docs**: added a release-truth contract test so README release values and shipped-feature claims stay aligned with Gradle metadata and current backend docs.

## v0.2.75 - 2026-06-19

Scene editor finishing pass and visual flow editor authoring.

- **Feature**: scene overlay launch via `SYSTEM_ALERT_WINDOW`: each scene card shows a "Show" button (when overlay permission is granted) that displays the scene as a draggable floating window with dark-themed element views and tap-to-run-task bindings.
- **Feature**: scene element multi-select: drag-starting an element selects it (highlighted border); when multiple elements are selected, dragging one applies the delta to all selected elements as a group.
- **Feature**: alignment guides on scene canvas: elements snap to canvas edges, center lines, and other element edges/centers during drag. Dashed guide lines render during the gesture with a 6dp threshold.
- **Feature**: flow canvas pinch-zoom (0.5x-2.5x) and pan gestures for the lane overview.
- **Feature**: flow edge routing: vertical connectors between lanes and horizontal connectors between nodes drawn as Canvas lines with endpoint dots.
- **Feature**: branch and subflow markers: action nodes with sub-task references show a Subflow pill; conditional actions show a Branch pill with the if-condition text.

## v0.2.74 - 2026-06-19

i18n bootstrap, engine v3, dependency upgrade, encrypted backup, Shizuku/Termux backends, and Locale interop.

- **i18n**: expanded `strings.xml` from 49 to 170+ string resources covering all major UI surfaces. Converted ImportReviewDialogs, VariablesScreen, RunLogScreenContent, ContextInspectorScreen, and SceneLibraryScreen to use `stringResource()`. Created locale skeleton directories for 13 languages. Added contributor translation workflow docs to README.
- **Feature**: `var.set` now supports dotted and bracketed path syntax (`config.theme`, `items[0]`, `Data.user.profile.name`) for nested JSON writes via `VariableStore.setAtPath()`. Array indices auto-grow with empty-string padding.
- **Feature**: Run-Log expression traces now render in an expandable debugger surface with per-expression arg name, scope source, monospace expression→value mapping, and warning highlights.
- **Feature**: encrypted database backup/restore using AES-256-GCM with PBKDF2-derived keys (600k iterations). `.otbackup` file format with 4-byte magic, salt, IV, and authenticated ciphertext.
- **Feature**: Shizuku elevated backend with real API 13.1.5 integration. Checks Shizuku service state (ping, permission), exposes Ready/PermissionNeeded/Disabled/ManagerInstalled states. ShizukuShellRunner validates commands against a strict allowlist. Kill-switch toggle. ActionCapabilities dynamically promotes elevated actions when Shizuku is active.
- **Feature**: Termux RUN_COMMAND dispatch with executable path, arguments, working directory, and background execution. SHA-256 script hash pinning for allowlist verification. 1-second per-script frequency cap. Output-to-variable mapping via capture prefix.
- **Feature**: XML export for the mappable action subset (notify, wait, log, var.set). Exports Time, Day, Application, State, and Event contexts. Reports skipped actions and unmappable contexts.
- **Feature**: Locale plugin target bridge: OpenTasker now appears as a Locale-compatible setting plugin for Locale hosts like MacroDroid. Edit activity shows task picker; fire receiver dispatches tasks through the existing automation pipeline.
- **Feature**: scene element resize handles on the canvas preview. Drag the bottom-right handle to resize elements within scene bounds.
- **Dependencies**: upgraded Compose BOM from 2026.04.01 to 2026.05.00 with updated dependency verification checksums.
- **Style**: adopted DesignSystem spacing and radius tokens across 5 major UI screen files.

## v0.2.73 - 2026-06-17

Hardening, test coverage, and expression engine improvements.

- **Security**: applied Android 17+ `ACCESS_LOCAL_NETWORK` permission guard to Ping and Wake-on-LAN actions; all LAN socket actions now enforce the same gate.
- **Security**: extended the Android 17+ local-network guard to HTTPS requests targeting private, loopback, or link-local hosts so URL-backed LAN actions cannot bypass Setup permission state.
- **Reliability**: added Room schema v5 drift gate: CI now fails if any schema version file is missing; added migration tests for 2→3, 4→5, and full 1→5 path.
- **Supply chain**: enabled Gradle dependency verification with SHA-256 checksums for all resolved artifacts.
- **Feature**: added `var.persist` action to promote local variables to global scope across task invocations.
- **Testing**: broadened action guard coverage for file, settings, app, and notification-channel operations; expanded retention policy boundary tests.
- **i18n**: centralized common UI strings (navigation, dialogs, setup, empty states) in `strings.xml`.
- **Docs**: updated Setup permission copy to list all guarded network actions.
- **Safety**: `AutomationService.onDestroy()` now snapshots job collections before cancelling to prevent `ConcurrentModificationException` during service teardown.
- **Safety**: `reloadProfiles()` cleans up stale queued tasks for deleted/disabled profiles, preventing memory accumulation.
- **Safety**: `ArrayStore` now caps at 500 entries to prevent unbounded growth from `%var(split:...)` operations within a single task run.
- **Safety**: `OpenTaskerBundleCodec.decode()` now rejects JSON payloads larger than 16 MB to prevent OOM from malicious imports.
- **Safety**: capped `file.write` and `file.append` payloads at the existing 1 MB file-action boundary and fail before creating or expanding files beyond that limit.
- **Safety**: bounded imported database restore staging to 100 MB and remove temporary files if the import stream fails or exceeds the limit.
- **Safety**: `WiFiNetworkMonitor` and `ConnectivityMonitor` handle null `ConnectivityManager` gracefully instead of crashing on devices where the system service is unavailable.
- **Reliability**: serialized persisted Location dwell-state read/modify/write operations so concurrent matchers cannot lose inside-since updates.
- **Reliability**: cleaned up LocationManager listener registration on provider-set changes and partial registration failures to avoid duplicate callback chains.
- **Safety**: surfaced corrupted profile/task JSON as visible UI warnings while keeping safe fallback domain objects.
- **Safety**: hardened database backup validation with current schema-shape checks, required-table row-count reads, and a consumed WAL checkpoint before copy.
- **Maintainability**: split run-log rendering and import-review dialogs out of `ActiveAutomationUi.kt`, with source tests guarding the screen ownership boundary.
- **Reliability**: made `flow.wait`, `vibrate`, and `screen.timeout` fail clearly on missing, malformed, or out-of-range durations instead of silently defaulting or clamping.
- **Fix**: implemented deterministic `file.list` filename glob filtering and added the missing action editor field for `pattern`.
- **Security**: tightened import validation by rejecting oversized/DOCTYPE XML before parsing and blocking OpenTasker bundles with duplicate task IDs or variable names.
- **UX**: bounded long XML/OpenTasker import review dialogs so warnings and mapped-action lists stay scrollable on compact screens.
- **Reliability**: replaced API 33-only service receiver registration with AndroidX compatibility calls and gated camera/mic active watchers to Android 11+ APIs.
- **Safety**: made downloads write to a temporary file and replace the destination only after a complete bounded copy succeeds.
- **Performance**: reduced scene-canvas drag recomposition overhead by using primitive float state and lambda offsets.
- **UX**: polished first-run onboarding, labeled create actions, the widget task picker, and the home-screen widget treatment so setup and secondary flows feel more guided and intentional.
- **Reliability**: made widget and launcher-shortcut task runs close with clear feedback even when task execution throws, avoiding stranded translucent runner activities.
- **Reliability**: guaranteed external automation broadcast pending-results finish even if ordered-result publication fails.
- **Cleanup**: removed duplicate `ArrayStore.joinWith` method (identical to `join`).

## v0.2.72 - 2026-06-16

Setup and secondary-state polish pass.

- **Setup**: replaced the theme button grid with an accessible radio-style selector that exposes selected/not-selected state and avoids no-op selected buttons.
- **Backup**: tightened backup/restore copy, added a calm state banner, and changed secondary backup actions into compact side-by-side controls so the card scans better on compact screens.
- **Permissions**: normalized setup action button shape for a more consistent control language.
- **Flow/Scenes/Inspector**: upgraded sparse empty states into framed, explanatory surfaces with status cues and clearer next-step copy.
- **Docs**: bumped app metadata and README/roadmap state for v0.2.72.

## v0.2.71 - 2026-06-16

Premium UX polish pass.

- **Navigation**: promoted Run Log into the primary bottom navigation, clarified destination labels, and tightened selected-state geometry for more stable compact-screen behavior.
- **Theme**: synced the navigation bar color with the AMOLED/light/high-contrast theme selection so edge-to-edge chrome feels intentional.
- **Profiles/Tasks**: made status and secondary action rows horizontally safe on compact screens, added filtered no-match notices, and kept long mode/group/collision labels from crowding primary content.
- **Run Log**: moved outcome and duration chips below the run header so diagnostics keep readable width with long task names and trace detail.
- **Variables**: upgraded the Variables tab into a summary-driven variable vault with metrics, clear search, polished empty states, consistent cards, and explicit sensitive-value masking labels.
- **Design system**: added reusable screen spacing and opacity tokens to reduce hardcoded visual decisions across Compose surfaces.

## v0.2.70 - 2026-06-16

Profile organization and diagnostic sharing.

- **Profile groups**: profiles carry an optional group, set from a new editor field, shown as a pill badge on profile cards and offered as filter chips in the profile list once any group exists. Room migration v4→v5 adds the column, and the field carries through JSON export/import.
- **Diagnostic share**: the Run Log summary card can share a redacted diagnostic bundle: app version, device info, recent run logs, and permission state: through the Android share sheet, with regression coverage for the redaction.
- **Action guard coverage**: missing-argument validation tests for `ReadFile`, `WriteFile`, `PlaySound`, `LaunchApp`, `SetVariable`, and `SayAction`'s text length cap, plus the expanded `OpenUrl` scheme allowlist (`tel`, `mailto`, `geo`, `data`, `blob`).
- **Supply chain**: pinned the then-current GitHub Actions from mutable `v4` tags to full commit SHAs.

## v0.2.69 - 2026-06-16

Locale condition plugin context UX (N7).

- **Feature**: added `ContextType.PLUGIN` for Locale condition plugins as first-class profile context predicates; users can pick a condition plugin, configure it, and have profiles activate/deactivate based on the plugin's satisfied/unsatisfied state.
- **Feature**: added `LocalePluginConditionContextSource` that polls subscribed condition plugins every 30 seconds with last-known-state caching through the existing `LocalePluginConditionStateCache`.
- **Feature**: added Plugin context row in the context picker with package, config JSON, description, and timeout fields.
- **Feature**: Context Inspector shows plugin condition source health, config summary (package + blurb), and match state.
- **Engine**: `AutomationService` registers plugin subscriptions when enabled profiles are loaded and clears them on destroy.
- **Tests**: added evaluator tests for plugin matching, package/bundle validation, inversion, and inspector config summary.

## v0.2.68 - 2026-06-16

Safety and correctness patch.

- **Safety**: replaced legacy Java/Kotlin regex worker threads in variable `%regex` and `%replace` operators with RE2/J linear-time matching, eliminating leaked `regex-eval` threads from pathological user-authored patterns.
- **Safety**: unsupported advanced regex syntax now fails closed for variable regex operations instead of attempting cancellable backtracking.
- **Correctness**: fixed `torch.set` toggle semantics by reading the current torch state through `CameraManager.TorchCallback`; if Android cannot report the state, toggle now fails honestly and tells users to use explicit `on`/`off`.
- **Correctness**: torch actions now select a camera that actually reports flash availability instead of using the first camera id.

## v0.2.67 - 2026-06-15

Deep engineering, security, and UX audit pass.

- **Thread safety**: made `ArrayStore` concurrent-safe with `ConcurrentHashMap` to prevent `ConcurrentModificationException` when tasks run in parallel automation mode.
- **Thread safety**: upgraded `VariableStore` local scope maps to `ConcurrentHashMap` to prevent race conditions between concurrent coroutines reading/writing the same scope.
- **Thread safety**: marked `WiFiNetworkMonitor.lastState` and `ConnectivityMonitor.lastState` as `@Volatile` since `NetworkCallback` methods fire on binder threads.
- **Thread safety**: marked `CameraMicContextEvents` camera/mic callback fields as `@Volatile` to prevent races between `start()` and `stop()` on different threads.
- **Resource leak**: added `CameraMicContextEvents.stop()` call in `AutomationService.onDestroy()` to unregister `AppOpsManager` watchers that were previously leaked.
- **Data corruption**: fixed HTTP response `readBounded` to collect bytes into `ByteArrayOutputStream` before UTF-8 decode, preventing multi-byte character corruption when a character straddles an 8KB read boundary.
- **Correctness**: fixed `BrightnessAction` auto mode to set `SCREEN_BRIGHTNESS_MODE` to automatic instead of writing `-1` to the brightness value. Manual brightness values now explicitly set the mode to manual first.
- **Correctness**: fixed `ScreenTimeoutAction` to clamp the timeout value to 0 to 30 minutes, preventing `Long`-to-`Int` truncation on large values.
- **Correctness**: fixed `SunEventCalculator` DST offset to use the offset at the approximate event time instead of noon, preventing sunrise/sunset times from being off by 1 hour on DST transition days.
- **Correctness**: seeded `battery_level` and `charging` in `StateContextSourceImpl.seedInitialState()` from the sticky `ACTION_BATTERY_CHANGED` broadcast so battery-based profile conditions evaluate correctly immediately after service start.
- **Crash fix**: `FlowGraphCard` now uses `firstOrNull()` instead of `first()` for the profile node, preventing `NoSuchElementException` if graph data is corrupted.
- **Crash fix**: TTS `SayAction` now guards continuation resume with `AtomicBoolean` to prevent double-resume if TTS callbacks race.
- **Safety**: capped vibration duration to 10 seconds to prevent extended uncontrolled vibration.
- **Safety**: capped queued task depth per profile to 50 in QUEUED automation mode, preventing unbounded memory growth from rapid triggers.
- **Safety**: changed database backup WAL checkpoint from `FULL` to `TRUNCATE` for safer backup consistency.
- **Safety**: fixed notification button `PendingIntent` request codes to use hash-based IDs instead of `notifId * 10 + i`, preventing integer overflow for large notification IDs.
- **Memory**: `ShakeDetector` now uses `applicationContext` to prevent potential `Service`/`Activity` context leak.
- **UX**: fixed `disabledAlpha` modifier to use `Modifier.alpha()` instead of a semi-transparent black overlay, which broke disabled element appearance in light theme.
- **UX**: warning color in scene validation now uses warm amber/peach instead of green (tertiary), which was confusing since green implies success.
- **UX**: added `contentDescription` to navigation bar icons for screen reader accessibility.
- **Design system**: added `Radii.xxl` (18dp) token and `SemanticColor.warningDark`/`warningLight` to the design system. Replaced ~11 hardcoded `RoundedCornerShape(18.dp)` instances across all screens with the design token.

## v0.2.66 - 2026-06-15

Shell navigation and scene control polish.

- Reworked the app shell's navigation surface and the scene library's control layout and state handling.

## v0.2.65 - 2026-06-15

Scene editor state and destructive affordances.

- Clarified scene editor state transitions and destructive-action affordances; aligned the Variables surface with the same treatment.

## v0.2.64 - 2026-06-15

Form state and accessibility polish.

- Improved form state handling and accessibility across the active automation shell and the scene library, and fixed compact-width navigation layout.

## v0.2.63 - 2026-06-15

Release-polish pass.

- Added IME padding to the main Compose scaffold so focused forms have safer keyboard behavior.
- Reduced bottom-navigation crowding by showing labels only for the selected destination.
- Added confirmation before deleting global variables and preserved variable search/edit/delete dialog state across recreation.
- Made widget task rows explicit button-role targets with minimum row height and long-text ellipsis.
- Added button roles to clickable flow-graph nodes.
- Preserved task/profile/action editor drafts with saveable state across configuration changes.

## v0.2.62 - 2026-06-15

Action editor compatibility and UI polish.

- Aligned dynamic action form metadata with runtime argument keys for brightness, screenshots, file read/write/append/list, and HTTP GET/POST actions.
- Kept legacy saved-action keys working (`level`, `filename`, `variable`, `content`, and `body`) so older automations still prefill and execute correctly after the metadata correction.
- Replaced full-round badge geometry with bounded 8dp corners and removed the unused full-round radius token.
- Changed action/template/context picker lists from fixed heights to adaptive max-height constraints for better small landscape and split-screen behavior.
- Made checkbox action fields full-row switch targets with explicit switch role and on/off state descriptions.
- Added regression coverage for metadata field keys and legacy HTTP POST body handling.

## v0.2.61 - 2026-06-14

Security hardening, platform readiness, and new actions/functions.

- **Target SDK 36**: raised `targetSdk` from 35 to 36 for Android 16 platform compliance.
- **HTTP POST body bound**: POST bodies are now capped at 1 MB and use fixed-length streaming mode before the network connection opens.
- **Regex match timeout**: user-authored regex operations in variable expansion now have a 2-second wall-clock timeout to prevent ReDoS.
- **Network Security Config**: added platform-level scoping that blocks public-host cleartext while permitting LAN/private-range HTTP (forward-compat with Android 17 `usesCleartextTraffic` deprecation).
- **android:allowBackup=false**: explicitly declared for privacy-first posture.
- **Android 17 audio gating**: `sound.play` and `tts.speak` now fail honestly on Android 17+ when background audio requires a media FGS type the engine does not hold; capability registry updated.
- **Hilt shrinker cleanup**: removed stale `Hilt_OpenTaskerApp` and `dagger.hilt.android.HiltAndroidApp` keep rules from proguard-rules.pro.
- **Theme toggle**: added DataStore-backed System/Dark/Light theme preference with a toggle card in the Setup screen; wired into MainActivity and widget config.
- **Wake-on-LAN action** (`wol`): sends a magic packet to wake devices on the local network with MAC validation, configurable broadcast IP/port, and unit tests.
- **Date template function**: added `{{ value | date:'pattern' }}` for epoch-millis formatting with bounded patterns, Locale.ROOT output, and fail-closed rejection of invalid patterns or non-numeric input.
- **Registry-metadata parity test**: bidirectional contract test ensuring every runtime action has UI metadata and vice versa.
- **Action guard tests**: new `ActionGuardsTest` covering POST body cap, URI scheme allowlist, wait duration cap, HTTP policy, ping host validation, missing-argument failures, and WoL packet construction.

## v0.2.60 - 2026-06-14

- Fixed State context matching so battery, charging, headphones, and screen facts persist across partial broadcasts instead of replacing one another.
- Added State context aliases and fail-closed numeric predicate handling for malformed thresholds.
- Added `lintDebug` to the normal GitHub Actions build workflow.
- Fixed Event context matching so repeated identical one-shot events can retrigger profiles while level contexts keep activation/deactivation semantics.
- Fixed boot Event context truthfulness by routing manifest boot starts through `AutomationService` into a replay-safe `event=boot_completed` pulse, and removed unsupported SMS-received trigger advertising from the active event source.
- Removed the legacy parallel automation engine, second `automation.db` Room database, legacy Hilt provider module, dead minimal activity, shell-capable legacy action, and dead battery/geofence manifest receivers. Active app, WiFi, and time monitors now publish into core context bridges; rebuilt APKs shrank from 22,321,836 to 21,799,321 bytes (debug) and 2,107,361 to 2,041,684 bytes (release unsigned).
- Added configurable Run Log retention with short, standard, and extended presets. The standard default keeps 30 days or 1,000 entries, prunes on service/UI startup and hourly after inserts, and includes DAO pruning coverage.
- Added Setup-tab database backup and restore controls. Backups checkpoint and export the active Room database through Android's document picker; imported backups are validated, staged for the next startup, applied before Room opens, and roll back to the previous database if restore fails.
- Added Profiles-tab OpenTasker JSON bundle export/import. Exports use Android's document picker, imports preview schema/version/counts/warnings/capability requirements before confirmation, and imported profiles are always disabled for review.
- Added a Play distribution manifest policy gate that omits SMS and phone-state permissions, hides SMS setup, and marks the SMS action unsupported while keeping standard/F-Droid SMS behavior intact.

## v0.2.59 - 2026-05-05

Dependency modernization, visual flow, scene editor, and navigation polish.

- Added typed graph-node targets to the pure automation flow model so profile, context, task, action, and missing-reference nodes can route back to existing editors.
- Made Flow tab nodes selectable and wired them into the current profile/task/action/context edit dialogs, with stale-target feedback if the underlying Room data changes.
- Added first-class conditional action metadata to the flow graph so conditional steps render with `if ...` edge labels and compact conditional markers instead of being hidden inside generic action details.
- Added a compact, horizontally scrollable Flow lane overview for profile/context/enter/exit lanes as the first read-only canvas interaction before drag/drop editing.
- Added deterministic Flow graph accessibility summaries and node labels, then wired them into Compose semantics for screen readers and UI automation.
- Added Flow-tab mutation shortcuts for adding contexts to a graph profile and adding steps to enter/exit task lanes through the existing context and action pickers.
- Added Scene-tab element creation/editing for button, text, slider, and image controls, with tap and long-press task binding pickers plus removable element rows.
- Replaced the Scene card text-only preview with a scaled canvas projection that renders element positions and sizes against the scene dimensions.
- Added drag-to-move editing on the scaled Scene canvas, converting preview offsets back to bounded scene dp coordinates before updating Room.
- Shortened bottom navigation labels from `Inspector` to `Inspect` and `Run Log` to `Log` so compact navigation items align consistently.
- Upgraded Hilt/Dagger from `2.46` to the intermediate `2.52` line while leaving Kotlin, KSP, AGP, Room, and runtime startup wiring unchanged.
- Verified the Hilt batch with debug Kotlin/unit tests, debug androidTest compile, debug APK/lint, and the F-Droid release profile.
- Upgraded Room from `2.6.1` to `2.8.4` on the existing `androidx.room` artifact line after the Kotlin/KSP/compiler batch; Room 3.0 remains a separate future migration because it uses the new `androidx.room3` group.
- Verified the Room batch with connected migration instrumentation tests on `SM-S938B`.
- Upgraded WorkManager from `2.9.1` to `2.11.2`; no active workers are registered yet, so this batch is dependency/build compatibility only and passed the standard dependency gate.
- Upgraded the stable Compose/AndroidX UI dependency set within the current API 35 / AGP 8.7 constraints: Compose BOM `2025.07.00` and Activity Compose `1.10.1`; newer Activity/Navigation lines are deferred because they require API 36 and AGP 8.9.1, while Compose BOM `2025.08.01+`, Hilt Navigation Compose `1.3.0`, and Lifecycle `2.9.x+` are deferred because they resolve Lifecycle lint checks that need a newer AGP/Kotlin analysis stack.
- Upgraded the runtime-support dependency subset to Core KTX `1.18.0`, DataStore `1.2.1`, Coroutines `1.10.2`, Kotlinx Serialization JSON `1.11.0`, and Gson `2.14.0`.
- Upgraded the compiler alignment set to Kotlin/Compose plugin `2.3.21` and KSP `2.3.7`, migrating Gradle configuration from deprecated `kotlinOptions` to `compilerOptions`.
- Resolved the earlier Kotlin `2.3.21`/KSP `2.3.7` blocker by moving Hilt/Dagger from `2.52` to `2.59.2` after the AGP 9 batch.
- Upgraded the Android build toolchain to Gradle wrapper `8.13`, AGP `8.13.2`, compile SDK `36`, and Build Tools `36.0.0`, while keeping target SDK `35`.
- Verified the AGP/API 36 batch with debug Kotlin/unit tests, debug androidTest compile, debug APK/lint, F-Droid release profile with metadata checks, and install/start smoke on `SM-S938B`; the previous release R8 Kotlin metadata warnings are gone.
- Upgraded the API 36-unblocked AndroidX stable dependency set: Core KTX `1.18.0`, Compose BOM `2026.04.01`, Activity Compose `1.13.0`, Lifecycle `2.10.0`, Navigation Compose `2.9.8`, and Hilt Navigation Compose `1.3.0`.
- Verified the AndroidX follow-up with debug Kotlin/unit tests, debug androidTest compile, debug APK/lint, F-Droid release profile with metadata checks, and install/start smoke on `SM-S938B`.
- Upgraded the AGP 9 compatibility stack to Gradle wrapper `9.4.1`, AGP `9.2.1`, Hilt/Dagger `2.59.2`, Kotlin/Compose plugin `2.3.21`, KSP `2.3.7`, and Kotlinx Serialization JSON `1.11.0`.
- Added temporary AGP 9 compatibility flags for the explicit Kotlin plugin path: `android.builtInKotlin=false` and `android.newDsl=false`; these keep the build green now but must be removed before AGP 10 by migrating to built-in Kotlin and Android Components/new DSL APIs.
- Verified the AGP 9 stack with debug Kotlin/unit tests, debug androidTest compile, debug APK/lint, F-Droid release profile with metadata checks, and install/start smoke on `SM-S938B`.
- Migrated AGP 9 to built-in Kotlin and the new DSL by removing the explicit `org.jetbrains.kotlin.android` plugin, deleting the temporary AGP 9 opt-out flags, and replacing the deprecated androidTest asset source-set mutation.
- Verified the built-in Kotlin/new DSL migration with debug Kotlin/unit tests, debug androidTest compile, debug APK/lint, F-Droid release profile with metadata checks, and install/start smoke on `SM-S938B`.
- Reviewed Room 3 and deferred migration because the new `androidx.room3:room3-*` artifact group is alpha-only (`3.0.0-alpha03`) and would touch both persisted databases plus migration tests.

## v0.2.58 - 2026-05-05

XML import UI and F-Droid release verification.

- Added a user-facing XML import flow to the Profiles screen using Android's document picker.
- The preview reads selected XML with a bounded 4 MB limit, parses it through the existing secure XML importer, and shows source counts, import counts, mapped/unsupported actions, migration warnings, and capability review notes.
- Confirmed imports now reuse the existing Room-backed OpenTasker bundle repository and create imported profiles disabled by default for review.
- Added a pure import planner for preview summaries and disabled-by-default confirmed bundles with JVM coverage.
- Synced the draft F-Droid metadata to version `0.2.58` / code `60` and pinned it to release source commit `40d0daef29b4ab9b6ee9bc6fc395722bb58fd9c9`.
- Added `:app:verifyFdroidMetadata` plus CI/release workflow coverage so F-Droid metadata version fields, commit pinning, Gradle properties, preassemble hooks, changelog URL, and unsigned APK output stay in sync.
- Added `tools/verify-fdroid-release.ps1` for release-tag checks, F-Droid lint/build execution, and signature-agnostic APK payload comparison against a signed upstream APK.
- Verified local `fdroid lint` and WSL fdroidserver 2.4.4 `fdroid build --no-tarball com.opentasker.app:60` with Java 17 and Android SDK 35.

## v0.2.57 - 2026-05-05

Calendar and sun device smoke evidence.

- Added `tools/collect-calendar-sun-evidence.ps1` to capture adb calendar/sun smoke evidence.
- The harness launches OpenTasker, optionally grants Calendar access, captures package/service/provider evidence, and can require Calendar permission, CalendarProvider access, and foreground `AutomationService` state.
- Verified the debug app on API 36 device `SM-S938B` with evidence `build/device-evidence/calendar-sun/20260505-152622`.
- The smoke run confirmed `READ_CALENDAR` was granted, CalendarProvider calendar and instance queries succeeded, and `AutomationService` was foreground after app launch.
- Patched the new adb evidence scripts for Windows PowerShell 5.1 process-argument compatibility.

## v0.2.56 - 2026-05-05

Calendar and sun context presets.

- Added reusable Event context presets for during-meeting, before-meeting, all-day busy, at sunrise/sunset, and offset sunrise/sunset windows.
- Added preset controls to the Event context editor when `event=calendar`, `event=sunrise`, or `event=sunset` is selected.
- Presets preserve unrelated filters such as calendar allowlists while replacing the state/window fields they own.
- Added JVM coverage for calendar preset coverage, sun offset windows, and preset application behavior.

## v0.2.55 - 2026-05-05

NFC write-helper flow.

- Added an NFC tag write session that arms a one-time NDEF text-record write and consumes the next scanned tag while armed.
- Supports writable and formattable NDEF tags with size/read-only failure messages surfaced through the write session.
- Added an NFC write helper card to the Event context editor when `event=nfc` is selected.
- MainActivity now gives armed writes priority over normal NFC trigger publication.
- Added JVM coverage for NFC write-label normalization and payload-size estimation.

## v0.2.54 - 2026-05-05

Locale plugin validation harness.

- Added `tools/validate-locale-plugin.ps1` to capture adb evidence for an installed Locale-compatible plugin package.
- The harness records package path, `dumpsys package`, resolver command output, contract-action checks, and a structured `summary.json`.
- Supports required setting/condition contract checks and an optional synthetic `REQUEST_QUERY` broadcast to OpenTasker.
- Documented the harness as the repeatable sample-plugin validation path for X3 follow-up testing.

## v0.2.53 - 2026-05-05

Locale request-query event handling.

- Added a foreground-runtime listener for Locale `ACTION_REQUEST_QUERY` broadcasts from condition plugins.
- Emits sanitized `event=locale_request_query` context events with the requested condition activity class and deterministic bundle JSON.
- Rejects blank or malformed activity class names and reuses primitive-only bundle sanitization for request-query payloads.
- Added package visibility for `REQUEST_QUERY` and JVM coverage for request-query event construction.

## v0.2.52 - 2026-05-05

Locale plugin configuration result handling.

- Added explicit edit-setting and edit-condition intent resolution for Locale-compatible plugin configuration activities.
- Fails closed when a plugin package exposes no matching configuration activity or multiple ambiguous activities.
- Added guarded configuration result parsing that accepts only primitive bundle values and emits deterministic JSON plus bounded blurb text.
- Reused the same string-only bundle safety policy for plugin-returned configuration data, rejecting null, nested, parcelable, and arbitrary object values.
- Added JVM coverage for deterministic bundle JSON encoding and primitive-only configuration result sanitization.

## v0.2.51 - 2026-05-05

Locale condition unknown-state handling.

- Added a bounded in-memory last-known-state cache for Locale condition plugin query results.
- Resolves `RESULT_CONDITION_UNKNOWN` to the last known state for the same plugin package and guarded bundle.
- Treats unknown condition results without history as unsatisfied instead of exposing an ambiguous success path.
- Added JVM coverage for last-known fallback, no-history behavior, and bundle-scoped cache keys.

## v0.2.50 - 2026-05-05

Locale condition plugin query baseline.

- Added `plugin.locale.query` to issue explicit `QUERY_CONDITION` ordered broadcasts to Locale-compatible condition plugin receivers.
- Added guarded parsing for Locale condition result codes: satisfied, unsatisfied, unknown, and unrecognized-result fail-closed handling.
- Hardened Locale setting execution to resolve a single explicit receiver component before dispatch instead of broadcasting to an entire package.
- Extended Locale plugin discovery metadata with setting/condition receiver permissions for future disclosure UI.
- Added package-visibility queries for Locale execution receivers and JVM coverage for condition result-code mapping.

## v0.2.49 - 2026-05-05

Day schedule polish.

- Added a shared `DaySchedule` parser for day contexts with canonical weekday order, weekday/weekend/daily aliases, numeric day tokens, and inclusive day ranges such as `MON-FRI`.
- Updated Day context matching to use the shared parser so imported, typed, and UI-created schedules evaluate consistently.
- Replaced raw Day context editing with quick presets, individual day toggles, canonical save output, and validation that blocks invalid day schedules before saving.
- Improved profile and inspector summaries so Day contexts show human-readable labels such as `Weekdays`, `Weekends`, or `Every day`.
- Added JVM coverage for day aliases, wrapped ranges, numeric tokens, and ContextMatchEvaluator day matching.

## v0.2.48 - 2026-05-05

Post-reconnect unplugged evidence checks.

- Extended `tools/collect-location-evidence.ps1` with `-RequireRecentUnpluggedHistory`, `-MinimumUnpluggedHistorySeconds`, and `-MaximumUnpluggedHistoryAgeMinutes` for workflows where USB ADB is unavailable while the phone is unplugged.
- Added recent unplugged interval parsing from `dumpsys battery` power and battery-change history so post-reconnect runs can fail closed on duration.
- Captured post-reconnect API 36 evidence `build/device-evidence/location/20260505-125057`; the device history showed a recent unplugged interval from `2026-05-05T12:48:23.598` to `2026-05-05T12:50:14.389`, about 111 seconds, which was below the 600-second roadmap threshold.
- Captured follow-up API 36 evidence `build/device-evidence/location/20260505-143254`; the recent unplugged interval from `2026-05-05T14:21:53.052` to `2026-05-05T14:32:08.107` lasted 615.055 seconds and satisfied the 600-second post-reconnect history gate with GPS/network provider cadence evidence present.

## v0.2.47 - 2026-05-05

Location durability evidence gates.

- Extended `tools/collect-location-evidence.ps1` with structured battery parsing for plug state, charge counter, current, voltage, and sample deltas.
- Added `-RequireUnpluggedSample` so future battery evidence fails closed if the device is connected to USB/AC/wireless/dock power before or after the sample.
- Added `-RequireProviderCadenceEvidence` so Location evidence can assert that `dumpsys location` contains expected OpenTasker GPS/network cadence registrations or historical aggregates.
- Verified the new collector gates on connected API 36 device `SM-S938B` with evidence `build/device-evidence/location/20260505-120448`; the run correctly detected USB power and GPS/network cadence, so it is tooling evidence only, not an unplugged battery reliability claim.

## v0.2.46 - 2026-05-05

Background Location delivery evidence.

- Verified the installed/enabled `Location evidence log` template on connected API 36 device `SM-S938B` with the app sent home.
- Used a shell-owned GPS test provider to deliver the template coordinates while `AutomationService` stayed foreground with `specialUse|location`.
- Captured Room evidence under `build/device-evidence/location/20260505-085413` showing a successful `Location evidence log Task` run log after evidence collection started.
- Extended `tools/collect-location-evidence.ps1` so `-RequireRunLogMessagePattern` can match the recent run-log message, task name, or the triggered task's action JSON.

## v0.2.45 - 2026-05-05

Location event evidence assertions.

- Extended `tools/collect-location-evidence.ps1` to snapshot the debug app's Room database through `run-as`.
- Writes `room-summary.json` with profile, task, and recent run-log counts/details when local Python/SQLite support is available.
- Added optional `-RequireRunLogMessagePattern` and `-RequireLogcatPattern` checks so a background Location run can fail closed unless execution evidence is present.
- Kept database capture non-fatal for non-debug or non-`run-as` builds while preserving foreground-service validation.

## v0.2.44 - 2026-05-05

Location evidence template.

- Added a disabled-by-default `Location evidence log` profile template for configuring a test radius with latitude, longitude, radius, max-accuracy, and dwell slots.
- The template installs as a normal Location context plus a log action, so future device smoke work can verify actual Location event delivery without manual context construction.
- Kept the template setup-required with explicit foreground/background location and device Location prerequisites.
- Added JVM coverage for the template catalog entry and generated Location context config.

## v0.2.43 - 2026-05-05

Location device evidence harness.

- Added `tools/collect-location-evidence.ps1` to collect adb-backed foreground-service, permission, location, logcat, and battery snapshots for Location/geofence verification.
- The harness writes timestamped JSON summaries and raw evidence files under ignored `build/device-evidence/location/`.
- Supports optional permission grants and an app-to-home sample to verify the foreground automation service remains active while the app is backgrounded.
- Verified the harness against connected API 36 device `SM-S938B`; a 10-second home/background sample kept `AutomationService` foreground with `specialUse|location` and recorded battery snapshots.

## v0.2.42 - 2026-05-05

Foreground service launch repair.

- Started `AutomationService` from `MainActivity` using `ContextCompat.startForegroundService`.
- Kept boot receiver startup intact while ensuring app launch also activates the automation engine.
- Logged foreground-service startup failures from the activity path.
- Added a JVM source contract test for the activity-to-service startup path.
- Verified on a connected API 36 device that app launch starts the foreground service with the `specialUse|location` type after foreground/background location permissions and device location are enabled.

## v0.2.41 - 2026-05-05

Location policy disclosures.

- Added shared Android location policy disclosure copy for Setup and Context Inspector.
- Explains that Android 11+ background location is granted from app settings instead of the foreground permission dialog.
- Explains that approximate foreground access limits background precision.
- Adds Android 14+ foreground-service location gating copy when foreground and background location prerequisites are ready.
- Added JVM coverage for the location disclosure policy text.

## v0.2.40 - 2026-05-05

Geofence cadence tuning.

- Added a balanced location provider request policy for the FOSS `LocationManager` source.
- Requests GPS updates less aggressively than network updates to reduce baseline location polling pressure.
- Added cadence metadata to the waiting-for-location setup event for inspector/debug visibility.
- Extended location setup rechecks from 30 seconds to 60 seconds.
- Added JVM coverage for cadence defaults and validation.

## v0.2.39 - 2026-05-05

Geofence dwell cleanup.

- Added profile-scoped persisted dwell-state cleanup for deleted profiles.
- Cleared a profile's persisted Location dwell keys when its context list changes, preventing removed or reindexed geofences from retaining stale timers.
- Routed the active automation view model through the application context so profile edits can maintain location dwell storage.
- Kept enable/disable and profile metadata edits from resetting dwell timers when contexts are unchanged.

## v0.2.38 - 2026-05-05

Context Inspector dwell detail.

- Added per-profile Location observation enrichment in the Context Inspector using the same persisted dwell state as runtime matching.
- Added location check rows that show inside, outside, accuracy-blocked, or unknown dwell status with elapsed time against configured dwell duration.
- Kept source cards raw while profile check rows display geofence-specific dwell metadata for the selected profile/context.
- Added regression coverage for transformed Location observations during profile inspection.

## v0.2.37 - 2026-05-05

Persisted geofence dwell state.

- Added profile/context-scoped Location dwell keys with config hashes so edited geofences do not reuse stale inside-since state.
- Added a pure dwell-state tracker that preserves `insideSinceEpochMs` across accurate inside samples and clears it when a sample leaves the radius.
- Persisted dwell state in app-local preferences so dwell timers can survive process restarts.
- Wired ProfileMatcher to enrich Location context events with persisted dwell metadata before FOSS geofence evaluation.
- Added regression coverage for first-entry persistence, dwell carry-forward, outside clearing, low-accuracy preservation, and stable key hashing.

## v0.2.36 - 2026-05-05

Live FOSS location source baseline.

- Added a registered `location` context source backed by Android `LocationManager`, with GPS/network providers and last-known-fix seeding.
- Added fail-closed source events for missing permissions, disabled providers, unavailable services, and source errors.
- Declared the Android 14+ location foreground-service contract while keeping background geofence reliability gated behind background location and device verification.
- Updated Setup and Context Inspector copy for foreground, approximate, precise, and background location states.
- Added regression coverage for location event metadata, runtime source registration, and manifest foreground-service location declarations.

## v0.2.35 - 2026-05-05

Template regex policy.

- Made regex-like template functions (`match`, `matches`, `regex`, and `replace`) explicitly unsupported.
- Preserved fail-closed behavior by keeping the original template token when regex-like functions are used.
- Kept existing bounded legacy `%var(regex:...)` behavior separate from the new template engine.
- Added regression coverage for explicit regex-template rejection.

## v0.2.34 - 2026-05-05

Template condition expansion.

- Added bounded `{{ ... }}` expansion to action conditions before legacy predicate evaluation.
- Preserved legacy `%var` condition behavior and applied template expansion only when a condition contains template tokens.
- Made template condition warnings fail closed by skipping the action instead of running on an unsafe or unknown expression.
- Added regression coverage for template conditions, JSON path conditions, and warning-based condition skips.

## v0.2.33 - 2026-05-05

Per-expression template diagnostics.

- Persisted bounded per-expression template trace lines beneath action trace summaries.
- Parsed template trace lines back into structured run-log diagnostics with argument name, source scope, expression, value, and optional warning.
- Rendered individual template expressions in Run Log trace rows, including source scope and redacted values for sensitive arguments.
- Added regression coverage for persisted template trace lines, sensitive expression redaction, and structured parsing.

## v0.2.32 - 2026-05-05

Template run-log diagnostics.

- Parsed template expansion details out of action trace messages into structured run-log diagnostics.
- Added per-step expanded argument summaries and template warning counts to the Run Log UI.
- Preserved ordinary parenthesized failure messages while recognizing generated template detail suffixes.
- Added regression coverage for parsing expanded argument details, warning counts, and normal parenthesized messages.

## v0.2.31 - 2026-05-05

Runtime template argument expansion.

- Wired action argument expansion through the bounded `TemplateExpressionEngine` after legacy `%var` expansion.
- Added `VariableStore` template snapshots for task-local, event, global, and array scopes.
- Added sanitized expanded-argument summaries, template warnings, and per-argument expansion traces to `ActionExecutionTrace`.
- Redacted sensitive argument names such as tokens, keys, secrets, cookies, and passwords from run-log summaries.
- Added regression coverage for runtime template expansion, event scope lookup, array lookup, warning propagation, and summary redaction.

## v0.2.30 - 2026-05-05

Template expression engine baseline.

- Added a pure `TemplateExpressionEngine` for bounded `{{ ... }}` template expansion.
- Added task/event/global scope precedence, explicit scope prefixes, array indexing/count/join support, and JSON path reads from scoped values.
- Added safe string and math pipe functions with traces and warnings for debugging expansion behavior.
- Added fail-closed limits for template length, expression count, function chains, resolved value size, output size, and unknown functions.
- Documented the template expression baseline and added regression coverage for scope, defaults, string/math transforms, JSON paths, arrays, and expansion limits.

## v0.2.29 - 2026-05-05

FOSS geofence evaluator baseline.

- Added a pure `FossGeofenceEvaluator` with Haversine distance, radius checks, optional max accuracy, and dwell-time evaluation.
- Wired active Location context matching through the FOSS evaluator without adding Play Services dependencies.
- Added Location editor fields for max accuracy and dwell seconds.
- Reused the same evaluator for the older geofence trigger distance path and added regression coverage for radius, accuracy, dwell, and active context matching.

## v0.2.28 - 2026-05-05

Profile sharing manifest baseline.

- Added a pure profile-share manifest model for OpenTasker bundles with stable slugs, counts, trust state, and submission metadata.
- Added safety findings for unsupported/setup-required actions, schema warnings, lossy import warnings, and missing screenshots.
- Added GitHub Discussions submission markdown generation without adding network publishing or verified-template claims.
- Documented the sharing baseline and added unit coverage for manifest counts, blockers, slug validation, and submission text.

## v0.2.27 - 2026-05-05

Termux script readiness baseline.

- Added a gated `script.termux.run` action with metadata and a runtime failure path that does not execute scripts.
- Added Termux and Termux plugin package visibility and optional setup status detection.
- Added Setup checklist copy for the Termux script bridge while excluding it from required readiness progress.
- Documented the non-executing scripting baseline and added tests for package constants, manifest queries, and capability gating.

## v0.2.26 - 2026-05-05

Shizuku readiness baseline.

- Added package visibility and runtime status detection for the Shizuku manager without linking the Shizuku API.
- Added an optional Setup checklist row for Shizuku power mode that is excluded from required readiness progress.
- Added elevated-action hints for Shizuku candidates while keeping restricted actions blocked.
- Documented the safe readiness scope and added tests for status, action hints, and manifest package visibility.

## v0.2.25 - 2026-05-05

Scene library baseline.

- Added a Room-backed Scenes tab that lists persisted scenes and supports safe scene creation/deletion.
- Added scene validation for positive dimensions, empty scenes, element bounds, and missing tap/long-press task bindings.
- Added scene cards with canvas summaries, element/binding previews, overlay-permission readiness status, and validation messages.
- Documented the scene baseline and updated roadmap/version metadata for L2.
- Added unit coverage for scene validation warnings, geometry errors, missing task references, and valid bounded elements.

## v0.2.24 - 2026-05-05

Visual flow baseline.

- Added a pure automation flow graph model that maps profiles to contexts, enter/exit tasks, actions, edges, and warnings.
- Added an optional Flow tab that renders read-only per-profile graphs from the active Room data without replacing the list/form editor.
- Added graph warnings for missing tasks, empty contexts, and empty task lanes.
- Documented the visual flow baseline and updated roadmap/version metadata for L1.
- Added unit coverage for enter chains, exit chains, missing task references, and empty-context warnings.

## v0.2.23 - 2026-05-05

Dependency modernization baseline.

- Added a Gradle version catalog for Android, Kotlin, Compose, Room, WorkManager, Coroutines, Hilt, Gson, and test dependency versions.
- Converted root and app Gradle plugin/dependency declarations to catalog aliases without changing dependency versions.
- Documented the staged dependency modernization order, risk rules, and verification gates for future upgrade batches.
- Updated F-Droid draft metadata and version metadata for the centralized dependency baseline.

## v0.2.22 - 2026-05-05

F-Droid readiness baseline.

- Added an `openTaskerDistribution=fdroid` Gradle profile without changing existing Android variant names.
- Pinned Android build tools to `35.0.0` and exposed `BuildConfig.DISTRIBUTION`.
- Added `verifyFdroidReadiness` to block common proprietary dependency families from the F-Droid profile.
- Added CI coverage for the F-Droid release profile.
- Added F-Droid readiness docs and a draft fdroiddata metadata file for `com.opentasker.app`.

## v0.2.21 - 2026-05-05

XML import baseline.

- Added a secure XML parser that converts common task/profile/variable structures into an OpenTasker JSON bundle.
- Added a migration report model with mapped actions, unsupported action placeholders, skipped profile/context warnings, variable counts, and scene exclusions.
- Added an explicit unsupported imported action runtime failure path and capability metadata.
- Documented the supported import surface and updated roadmap/README/version metadata for X10.
- Added regression tests for action mapping, unsupported action preservation, profile skipping, variable import, scene warnings, and Wait conversion.

## v0.2.20 - 2026-05-05

Calendar and sun trigger baseline.

- Added a local CalendarProvider event bridge that emits redacted `event=calendar` metadata for busy current or upcoming events.
- Added sunrise/sunset matching with user-provided latitude/longitude, offset minutes, and bounded trigger windows.
- Added Calendar access onboarding, Event context editor fields for calendar/sun filters, and Inspector setup copy.
- Promoted the meeting-mode calendar template from planned to setup-required installation.
- Updated roadmap/docs/version metadata and regression tests for calendar filtering, sun calculations, and template installation.

## v0.2.19 - 2026-05-05

NFC tag trigger baseline.

- Added an NFC event bridge that accepts tag/tech/NDEF discovery intents and emits `event=nfc` context events with normalized tag IDs.
- Routed cold-start and foreground NFC intents through `MainActivity` into the existing Event context source.
- Added NFC tag ID filtering to Event contexts and exposed an NFC tag ID field in the context editor.
- Promoted the nightstand NFC sleep template from planned to setup-required installation.
- Updated inspector/setup copy, roadmap/docs/version metadata, and regression tests for NFC matching and template installation.

## v0.2.18 - 2026-05-05

Notification listener trigger baseline.

- Added a `NotificationListenerService` event bridge that emits `event=notification` context events without logging notification text.
- Merged notification events into the existing Event context source for profile matching and context inspection.
- Added package allowlists, title/body filters, bounded regex matching, and fail-closed invalid-regex behavior for Event contexts.
- Expanded the context editor for notification event filters and updated docs/version metadata for the X7 baseline.

## v0.2.17 - 2026-05-05

Context inspector baseline.

- Added an Inspector tab with live registered context-source health, latest observed values, setup status, and source errors.
- Added per-profile match explanations that show whether enabled profiles currently match and which context blocks activation.
- Added a reusable context-inspection model with tests for source health, missing events, all-context matching, and inverted contexts.
- Updated roadmap, project notes, README metadata, and app version metadata for the X6 baseline.

## v0.2.16: 2026-05-04

Automation mode baseline.

- Added per-profile automation modes: single, restart, queued, and parallel.
- Added a Room v1-to-v2 migration that persists `automationMode` on profiles.
- Added profile editor mode selection and profile cards showing the current mode.
- Updated `AutomationService` dispatch so re-triggers can be skipped, restarted, queued, or run in parallel.
- Added unit coverage for profile entity automation-mode round trips and legacy fallback.

## v0.2.15: 2026-05-04

External automation target baseline.

- Added a permission-scoped exported receiver for documented external automation intents.
- Added external actions to run tasks, enable/disable profiles, query automation status, and pass task variables.
- Persisted external task runs to the Room run log with action trace summaries.
- Added manifest permission strings and security documentation for external callers.
- Added unit coverage for external variable-name validation and documented variable extra names.

## v0.2.14: 2026-05-04

Locale plugin host baseline.

- Added Locale-compatible setting plugin dispatch through a new `plugin.locale.fire` action.
- Added explicit package validation, string-only JSON bundle decoding, bundle size limits, blurb handling, and timeout wrapping.
- Added plugin discovery metadata for Locale edit-setting/edit-condition packages and requested permission disclosure.
- Added manifest package visibility queries for Locale-compatible plugin discovery.
- Documented the supported plugin host surface and added parser/trust-boundary unit tests.

## v0.2.13: 2026-05-04

Open JSON bundle baseline.

- Added schema-versioned OpenTasker JSON bundle models for profiles, tasks, actions, contexts, variables, scenes, and metadata.
- Added deterministic export ordering and capability requirement metadata for setup-required or unsupported actions.
- Added import planning/reporting with warnings for unsupported actions and lossy missing-reference handling.
- Added Room-backed export/import repository logic with task ID remapping, variable upsert, profile remapping, and scene element link remapping.
- Documented the v1 JSON bundle format and added unit coverage for sorting, capability metadata, validation, and JSON round trips.

## v0.2.12: 2026-05-04

Profile template baseline.

- Added an on-device profile template catalog with eight roadmap-backed starter patterns.
- Added slot substitution for template names, context configs, and action arguments.
- Added a Compose template picker and slot form that installs templates as disabled profiles with starter tasks.
- Gated planned calendar, NFC, and external-intent templates so they are visible but cannot create broken profiles yet.
- Added unit coverage for catalog completeness, unsupported-action gating, slot expansion, and planned-template blocking.

## v0.2.11: 2026-05-04

Public documentation truthfulness pass.

- Corrected README action counts and active runtime-context claims to match the compiled APK.
- Clarified that plugin hosting, XML import/export, day schedules, and location/geofence runtime support are planned or still being hardened rather than shipped.
- Updated architecture docs to describe the current foreground-service trigger monitors and action capability gates.
- Removed stale audit/checkpoint documents that overclaimed completion against older source snapshots.

## v0.2.10: 2026-05-04

Regression-test hardening pass.

- Hardened cron step/range parsing so malformed expressions fail closed instead of throwing.
- Added tests for malformed cron steps and valid minute/hour cron matching.
- Added tests for variable scope shadowing and missing-variable expansion.
- Updated README/roadmap metadata for the expanded regression coverage.

## v0.2.9: 2026-05-04

Run log tracing baseline.

- Added action execution traces with index, label, action type, duration, status, and message.
- Persisted summarized action traces in task run-log messages.
- Expanded run-log cards to show multi-line action trace summaries.
- Added unit coverage for trace summary formatting.

## v0.2.8: 2026-05-04

Capability gating baseline.

- Added a central action capability registry for supported, setup-required, and unsupported actions.
- Annotated task action rows and action picker cards with setup/unsupported status.
- Disabled unsupported privileged or unimplemented actions in the add-action flow.
- Added warning copy in action configuration dialogs for actions that require setup.
- Added unit coverage for capability gating defaults.

## v0.2.7: 2026-05-04

Runtime registry and stub-failure hardening pass.

- Registered built-in action implementations and context sources during app startup.
- Aligned runtime action IDs with the action metadata IDs saved by the Compose editor.
- Replaced success-shaped action stubs with real behavior where practical and explicit unsupported failures where Android requires privileged access.
- Implemented notification, intent launch, SMS send, volume, media-key, HTTP POST, and HTTPS download execution paths.
- Removed unused placeholder context source files and stopped silently swallowing application-context polling errors.
- Added unit coverage to ensure every UI action metadata ID has a runtime action implementation.

## v0.2.6: 2026-05-04

App-open trigger hardening pass.

- Removed the unused plain background `AppOpenService` and its manifest entry.
- Added a foreground-service-owned `AppUsageMonitor` that polls `UsageStatsManager` only when usage access is granted.
- Added opened/closed `AppEvent` dispatch when the foreground package changes.
- Shared usage-access detection between setup UI and the app-open monitor.
- Added focused unit coverage for foreground package selection.
- Updated README/roadmap metadata for app-open monitoring.

## v0.2.5: 2026-05-04

WiFi trigger hardening pass.

- Replaced the manifest `CONNECTIVITY_CHANGE` receiver with a lifecycle-owned `ConnectivityManager.NetworkCallback`.
- Added WiFi event dispatch from the foreground automation service with duplicate-state suppression.
- Added Android 13 nearby WiFi devices permission metadata and setup checklist coverage.
- Added SSID normalization tests for quoted and unknown platform values.
- Updated README/roadmap metadata for platform-safe WiFi monitoring.

## v0.2.4: 2026-05-04

Exact alarm hardening pass.

- Removed `USE_EXACT_ALARM` so OpenTasker no longer declares the alarm-clock/calendar-only permission.
- Added an app-owned time tick scheduler that uses exact `AlarmManager` delivery when allowed and inexact `setWindow()` fallback when exact alarms are denied.
- Replaced the manifest `TIME_TICK` dependency with an internal scheduled receiver and exact-alarm permission-change rescheduling.
- Added focused unit coverage for minute-boundary scheduling.
- Updated setup text and README/roadmap metadata for exact-alarm fallback behavior.

## v0.2.3: 2026-05-04

Permission onboarding pass.

- Added a Setup tab with live status for Android runtime permissions and special access gates.
- Added direct request/open-settings actions for notifications, exact alarms, battery optimization, usage access, notification access, overlay access, foreground/background location, Bluetooth, SMS, and DND access.
- Added Bluetooth scan permission metadata for Android 12+ Bluetooth setup.
- Updated README/version metadata for the setup checklist.

## v0.2.2: 2026-05-04

Active UI reintegration pass.

- Replaced the launcher-only status screen with a live Compose management UI.
- Added profile creation, editing, enable/disable toggling, deletion, and context attachment backed by Room.
- Added task creation, editing, deletion, and action add/edit/delete flows driven by the action metadata registry.
- Restored run-log browsing inside the active APK.
- Registered built-in action metadata during app startup so dynamic action forms are populated.
- Updated README/version metadata to reflect the active UI state.

## v0.2.1: 2026-05-04

Production hardening pass.

- Fixed Windows and Linux Gradle bootstrap scripts so builds work from paths containing `--`.
- Aligned app version metadata and README badge to the shipped APK version.
- Re-enabled release minification and resource shrinking while keeping unsigned release builds possible without local secrets.
- Consolidated release CI and added a push/PR build workflow.
- Removed tracked local build artifacts and machine-specific configuration from the repository.
- Replaced broken Hilt runtime entrypoints with the active non-Hilt application singleton wiring.
- Hardened shell, intent, file, network, notification, settings, geofence, receiver, backup, and JSON parsing paths.
- Added Room schema export and focused validation unit tests.
- Improved shared Compose component semantics and light-theme error contrast.

## v0.2.0: 2026-05-04

Full UI layer with database integration and action editor.

- **Database integration:** Room DAOs with StateFlow live updates for profiles and tasks
- **Profile CRUD:** Create, edit, delete profiles with persistence
- **Task CRUD:** Create, edit, delete tasks with action lists
- **Action editor:** Dynamic form generation for registered action definitions based on metadata registry
- **Context picker:** Multi-select context families with predicate configuration (app, time, day, location, state, event)
- **Action metadata system:** Comprehensive metadata for all built-in actions with field types and validation
- **Task list screen:** Dedicated view to browse and manage all tasks
- **Profile enable/disable toggle:** Toggle profiles on/off with database update
- **Gradle 8.9 toolchain:** Updated from 8.7 for AGP 8.7.2 compatibility
- **Lint baseline:** Suppressed MissingPermission and CoarseFineLocation warnings

## v0.1.0: 2026-05-03

Initial scaffold.

- Project skeleton: Kotlin 2.0 + Jetpack Compose + Material 3
- Core data model: Profile / Context / Task / Action / Scene / Variable
- AMOLED-black default theme
- Architecture document (`docs/ARCHITECTURE.md`)
- Roadmap (`ROADMAP.md`) tracking the planned feature surface
- MIT license, shields.io badges
