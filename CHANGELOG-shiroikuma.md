# Changelog — 白い熊 自由作業盤

The fork's own releases, newest first. Up to `1.0.0+2026-11-26.20-07.g734d4dbe+093` a version names the
upstream commit the release is built on; from `1.1.0+000` the version is the fork's own.
[RuleDeck](https://github.com/SysAdminDoc/RuleDeck)'s own changelog (the project was called
OpenTasker until its 1.0.0) is upstream's `CHANGELOG.md`, kept as upstream wrote it.

## 1.8.8+004 — 2027-01-02

### 白い熊 自由作業盤

##### Screenshots: yellow on the blue pills (1.8.8+004)

- **The blue pills “To PC” and “Share” beside the thumbnail have their word and icon in yellow**; they
  were white.

## 1.8.8+003 — 2027-01-02

### 白い熊 自由作業盤

The pill “Keep” says what it does, and tells where the picture stays.

##### Screenshots: the pill “000_…” (1.8.8+003)

- **The pill “Keep” beside the thumbnail now says “000_…”**, the prefix the picture gets, in every
  language (`keep_label` of the action; the task passes `%Kaimei_ShotNew…`).
- **After a tap on it a flash shows the directory and the new file name.**

## 1.8.8+002 — 2027-01-02

### 白い熊 自由作業盤

The bar after a filing comes at once, and is as wide as the screen allows.

##### Screenshots: the bar after a filing (1.8.8+002)

- **The bar comes as soon as the pills are gone.** A screenshot used to be filed only when it was nine
  seconds old, and the task looked every three seconds, so the bar came 6 to 8 seconds after the pills
  had gone. Now the picture is filed the moment its pills are gone untouched.
- A tap on a pill still wins: the picture is left to that pill's task. Nothing is filed while the
  thumbnail, a scrollshot or the editor is on the screen, as before.
- **On a wide screen the bar runs almost to the right edge**, from where it began before; on the
  folded screen it fills the width as it did.

## 1.8.8+001 — 2027-01-02

### 白い熊 自由作業盤

Two faults in the filing of a day of 百万瞬間, found before the first such picture was filed.

##### Screenshots: a day of 百万瞬間 (1.8.8+001)

- **A photo that lies on its side in its file is filed upright.** A photo turned by hand in 百万瞬間
  keeps its pixels and only gets a note of how to turn it; the pixels are now turned before filing.
- **A very large photo that is not a JPEG no longer stops the filing**: the screenshot is filed in its
  place. (A large JPEG is kept as the file it is, as before.)
- 百万瞬間 0.4.1+000 answers both methods: a page of the book is handed over drawn large, a single
  photo as its own file.

## 1.8.8+000 — 2027-01-02

### 白い熊 自由作業盤

A filed screenshot now says where it went, and can be deleted, renamed or moved from there. The
categories have their full names, and a day of 百万瞬間 has one of its own.

##### Screenshots: the bar after a filing (1.8.8+000)

- **After every filing a bar comes up at the bottom of the screen**: a small copy of the picture, the
  category it went into, and its name. It asks for nothing and goes after `%Kaimei_NoticeSeconds`
  seconds (6); the line along its top runs out with that time. A swipe down sends it away.
- **“Delete”** (red) removes the filed picture — for a screenshot that was never meant to be kept.
- **“Rename”** (light blue) opens a field with what the name shows; the date and time before it and the
  tags after it stay. A long name in the bar loses its end.
- **“Move”** (heavy blue) lists the categories; the one the picture is in has the thick frame.
- **“OK”** closes the bar at once.
- A quote's link in the Org file follows a picture that is renamed or moved.
- The bar never comes up while a screenshot is being taken, and goes before the next one.
- With the bar on, the flash “Filed: …” of `%Kaimei_RefShow` is silent; with `%Kaimei_NoticeSeconds` 0
  it speaks as before.

##### Screenshots: the categories have their full names (1.8.8+000)

- The parent is `[06][742] 切り抜き`, and the categories are `[06][742][227][719] 日本語の言葉` (was 辞書),
  `[06][742][607][00] 書籍の一節` (本), `[06][742][60] 地図`, `[06][742][414] やり取り` (会話),
  `[06][742][17][193] 動画の一場面` (動画), `[06][742][332] 読み物` (網), `[06][742][314] 読み取り` (符号)
  and `[06][742][021] その他` (他).
- The bar and the picture's data show a category by its word, without the codes.
- Pictures filed before keep the old word in their data; their files move with their directories.

##### Screenshots: a day of 百万瞬間 (1.8.8+000)

- **A new category, `[06][742][263] あの日の一枚`**, for a day looked at again in 百万瞬間.
- **The name is that day, without a time**: `2019-08-14 白い熊 百万瞬間 -- [06][277].webp`, with the day's
  caption in place of the app's name where it has one, and `2019-08-14_2 …` for a second picture.
- **The picture itself is filed, not the screenshot**, where 百万瞬間 hands it over — unless something was
  marked, drawn or cut in the highlight window.
- This needs a 百万瞬間 that tells its day; the contract has gone to its chat. Until then its
  screenshots are filed like any other app's.

## 1.8.7+004 — 2027-01-01

### 白い熊 自由作業盤

The GLONASS almanac no longer depends on one of the IAC's receiving stations.

##### Satellite data: the GLONASS almanac (1.8.7+004)

- **The almanac is taken from whichever station series has the newest day.** The IAC's directory holds
  one series per receiving station, and only `MCCT` was read. In 2026 `NKRG` had ten days `MCCT` lacked
  (2026-09-24, 10-01 to 10-05, 10-16 to 10-19). On one day the order is `MCCT`, `NKRG`, `MCCJ`, then any
  other.
- **The two live series carry the same almanac.** Compared for 2026-11-27 and 2027-01-01: the reception
  stamp differs, and a few values by one step of their last digit. `MCCJ` stopped on 2026-11-27 and
  stays in the list in case it returns.
- **A listed file that does not come is followed by the next candidate**, three at most; then the cache
  stands in, as before.
- **The build's notes name the series** when the almanac came from another one than `MCCT`.
- **The age of a cached almanac is read for every series**, not only for `MCCT`.
- The same server holds all series, so this helps on a day one station published nothing, not when the
  server is out of reach.

## 1.8.7+003 — 2027-01-01

### 白い熊 自由作業盤

The GLONASS almanac arrives again through the phone's VPN, and the scheduled satellite build keeps to
three cores. `1.8.7+001` and `1.8.7+002` were built the same day and have no release of their own; their
changes are in this one.

##### Satellite data: FTP (1.8.7+002, 1.8.7+003)

- **The data connection goes to the address the server names in its reply** (+003). The GLONASS almanac
  had come from the cache for five days although the IAC's three servers all answered. The phone's VPN
  answers the name `ftp.glonass-iac.ru` with a stand-in address and picks one of the real servers anew
  for every connection, so the login reached one server and the data connection another, two times in
  three, and hung there. Only as a second try does the data connection go to the session's own address.
- **Every address of a host is asked** (+002), one after another, with 15 seconds for each where a name
  has several; the greeting counts as part of the test. The address that answered is asked first the
  next time and a silent one last. A host with one address keeps its 60 seconds.
- **A directory listing that failed says so** (+003), with its reason. Before, it read as “no IAC GLONASS
  almanac available for 2027 or 2026”.
- **A failure names host and address**: “ftp.glonass-iac.ru at 100.82.200.63: Read timed out”.
- This holds for every FTP source of the satellite build: the IAC, IGN, BKG, Wuhan, ROB and GOP.

##### Satellite data: the load of the scheduled build (1.8.7+003)

- **The action “Huawei watch predicted ephemeris” takes a field “Cores to use”** (`workers`). Empty, it
  uses all cores but two, as before; a number limits the arithmetic to that many. Translated into
  Japanese and Czech.
- **「衛星 予定生成 -- [727]」 sets `workers=3`.** At six busy cores the scheduled build ran the CPU to
  79–85 °C and raised 応用管理's heavy-load warning. Measured with three: three busy threads, and a whole
  run of 4 min 56 s against 4 min 34 s on all cores. A build started from the panel keeps all cores.
- **The guide 「健康 -- [727][000]」** says so in English, Japanese and Czech.

## 1.8.7+001 — 2027-01-01

### 白い熊 自由作業盤

The satellite forecast no longer depends on one server for a file that never changes.

##### Satellite data (1.8.7+001)

- **The gravity model can no longer stop a build.** On 2026-12-31 ICGEM (`icgem.gfz-potsdam.de`) went
  down, and 48 scheduled builds in a row ended in “Read timed out”, each after 8 minutes 10 seconds.
  EGM96 was downloaded anew on every run, from that one host, with nothing behind it — while every
  orbit, almanac and navigation file was served.
- **A kept copy is used without asking any host**, but only when its SHA-256 is the pinned one. A copy
  that is not the file is deleted and fetched again.
- **A second source:** a byte-identical copy in a public data repository, pinned to one commit and
  accepted only with the same SHA-256.
- **EGM96 to degree 36 is inside the app** (61 KB). The build reads degree 12, so the excerpt gives it
  the same numbers as the whole file; this line cannot fail.
- **The order of a run:** the kept copy, ICGEM, the second source, the excerpt in the app. The build's
  notes say which one was used and why.
- **ICGEM is asked once, not three times**, and its model table only when ICGEM answered with something
  else than the file. A dead ICGEM costs one timeout instead of four.
- **A failed download names its file and its host** — “EGM96.gfc from icgem.gfz-potsdam.de: Read timed
  out” — for every download of the satellite build, where the notification said only “Read timed out”.

## 1.8.7+000 — 2027-01-01

### 白い熊 自由作業盤

“Previous app” and “next app” treat apps that look like one app as one.

##### Previous and next app (1.8.7)

- **Apps that look like one app count as one.** 白い熊 連絡先, 白い熊 電話 and 白い熊 臨電話 carry the same
  bottom toolbar; a tap on a tab there opens another of the three, and it looks like staying in one app.
  Counted one by one, “previous app” went from 連絡先 back to 臨電話. Now the three hold one place in the
  list, and the gesture leaves them all for the app before them.
- **Coming back opens the member that was in front last**, not a fixed one.
- **The actions “Previous App” and “Next App” take a field “Apps that count as one”** (`families`): the
  package names of one family separated by commas, families by semicolons. Empty, every app counts by
  itself, as before. The field is translated into Japanese and Czech.
- **The folding holds for every source of the list:** the accessibility service's history of apps worked
  in, and both fallbacks from Android's usage statistics.
- **画面操作 sets the families in its settings task** 「画面操作の設定 -- [732][01]」 as `%App_Families`, and
  「前app」 and 「次app」 pass it on; the guide 「画面操作 -- [732][000]」 describes it in English and
  Japanese. Without the setting a build behaves as 1.8.6+000 did.

## 1.8.6+000 — 2027-01-01

### 白い熊 自由作業盤

The window 受信箱 in a tight look, with letters that two fingers resize, and a tap on the top edge strip
that answers at once. It holds the builds 1.8.5+004 and 1.8.6+000.

##### 受信箱 (1.8.6)

- **Every line is as high as its letters.** All measures of the window follow one letter size; the pills
  are exactly as high as a line, and icons and the waveform grow and shrink with it.
- **Two fingers on the list resize the letters**, from 12 sp to 40 sp. The window opens at 20 sp, the size
  holds for both views and across restarts, and it travels in an export with the app's settings.
- **Outline: every record stands in a thin frame in the colour of its kind**, 3 dp from the next. An icon
  by kind replaces the Org stars; tag and date stand on the heading line, and so do “Edit” and “Delete” of
  an open record. “Play” stands under the heading beside the waveform. The note's own text is bold.
- **Rows: a day is a bold underlined heading** with a calendar icon and the weekday in the app's language,
  in place of the filled pill, with 12 dp above every day but the first. Every row has “Delete”, and a
  memo also “Play”. The open entry is framed, not filled.
- **A memo's transcription state is a sign on the heading line:** a green tick “corrected”, an orange
  pencil “uncorrected”, a dim hourglass “awaiting text”. The subheading that carried it is no longer
  shown, and the text stands right under the waveform.
- **Pills carry coloured icons**, by what they do. On a screen narrower than 600 dp the pills and the
  state keep their icons and lose their words.
- **The delete pill behind a heading is drawn only while the heading is pushed aside.** At rest its frame
  showed along the edge of the line.

##### Edge strips (1.8.5+004)

- **A tap on a strip can vibrate at once.** A scene element takes the setting `haptic`, in milliseconds
  (1 to 200; “1” stands for 25); the vibration comes when the finger lifts, before the task runs.
- **The top edge of 画面操作 has no double tap any more.** With one bound, every single tap waited a third
  of a second before the screen went off. The tap that turns the screen off now vibrates.

## 1.8.5+003 — 2027-01-01

### 白い熊 自由作業盤

Icons that say what a task is, signs in place of the “i”, a share dialog and a file dialog of the app's
own, a record of the sounds that call for attention, and strips on the top edge. It holds every build
from 1.8.1+000 to 1.8.5+003.

##### Icons of projects and tasks (1.8.5)

- **A project's icon may be a picture.** “Change icon” offers “App icon…” and “Picture…”. The picture is
  drawn in its own colours wherever the project's icon shows, and travels in an export.
- **An icon is taken over in two taps.** “Copy icon” and “Paste icon” in a task's menu; with several tasks
  marked, all of them get it, also from a paint-roller button in the bar of the marked tasks. The icon
  chooser of a task has “Paste icon” and a row “Icons in use”, the project's own first.
- **“Icon for all tasks…”** in the menu of a project tab: the project's icon, the copied one, the icon of
  an app, or a picture, for every task of the project.
- **The menu of a project tab** also has “Copy icon” and “Paste icon” for the project's own icon.
- **The menu of a held tab opens again.** The tap handler took the lifting of the finger for itself, so a
  tab that was held and let go without a move showed nothing.
- **Project icons are 40 dp on the Projects screen** (24 dp before); the rows are no higher for it.

##### What a task is for (1.8.5)

- **The app tells the kind of a task by itself:** `[71]` starts its project, `[37]` halts it, `[01]` holds
  its settings, `[000]` is the guide, and a task that a profile or another task runs is a service. The
  switch “Run by hand” in the task editor overrides it. Room schema 44 (`tasks.kind`).
- **A round badge at the lower right of the icon** says the kind: a triangle, a square, sliders, a gear,
  the boxed 解. The icon under it keeps its full colour, and the badge lies inside the icon's own square.
- **The shortcut picker lists the tasks run by hand first.**
- **A launcher shortcut shows the task's icon** with the badge of this app at its lower right.

##### Signs (1.8.5)

- **The boxed 解 in the Sumō hand stands where an “i” stood** — info icons, info pills, the `{icon:info}`
  of a guide. It is drawn, never the typed character.
- **States have signs of their own:** 任 optional, 断 interrupted, 略 skipped, 留 held, 否 not matching,
  待 waiting, 報 notice. The run record shows one sign per state, on the filter pill and on the row.
- **A long press on a sign or on a task badge explains it:** the dialog “Signs” shows the pressed one on
  top, with its word and furigana (省略 under しょうりゃく) and what it means in that place, then all the
  others and the task badges. The same dialog is the first button on the Help screen.

##### Edge strips (1.8.1, 1.8.5)

- **A third-wide strip can sit at the top edge**, as it could at the bottom. 画面操作 uses it for a tap
  that turns the screen off.
- **A gap for the scroll bar grip of another app.** An app says where its grip lies at the screen's edge,
  and the side strip leaves that piece to it, while that app is in front
  (`docs/sister-app-contract-edge-gap.md`).
- **A side strip with no gesture bound takes no touches.**

##### Previous and next app (1.8.5+003)

- **The switch no longer sticks to the app in front.** After a start of the app the history held one app;
  the first swipe made a list of that app alone and went on switching to the app itself until a swipe was
  made elsewhere. The list is renewed while it holds fewer than two apps, and a switch to the app already
  in front is never made.

##### The sounds that call for attention (1.8.2)

- **The event `sound`:** the app hears notification sounds, ringtones and alarms, whoever plays them, and
  names the app the sound was played for where Shizuku or root can read the audio service's report. The
  project 通知履歴 writes them down.

##### One file dialog (1.8.3, 1.8.4)

- **Choosing a directory, opening a file and saving one show the same panel**, in the form of 白い熊
  書類管理's dialog: path, storages and the directories used last, five looks, four orders, hidden files,
  a grip at the list's right edge.
- **Search** by name, by tags or by a regular expression.
- **Without the access to all files** Android's own picker is asked instead, so that the action never
  fails.

##### The share dialog (1.8.4)

- **Sharing opens the app's own dialog** in place of the system's sheet: apps and direct targets as pills,
  each with an editor behind a long press (name, icon, colour, order).

##### Bridge

- **`SET_ICONS`**: sets the icon of a project, of its tasks or of both, from an app's icon or a picture.

##### Translations

- Every new string is in Japanese and Czech.

## 1.8.0+009 — 2026-12-30

### 白い熊 自由作業盤

The tabs are drawn anew, in the form of 白い熊 書類管理: no two lines cross any more.

##### House tabs

- **No “x” where two tabs touch.** The slope of a tab ended 16 dp after it and the round foot of the
  next began 6.6 dp before its own, so the two outlines crossed just above the border line. On the
  small tabs of this app it was easy to miss; it was there at every joint.
- **The new form.** A tab is three sides: up its left side, along its top, and down a slant that ends
  on the border line exactly where the next tab begins. The corners are round, 8 dp; a tab behind has
  no feet. The border line of a line of tabs runs around the shown tab and on.
- **Clean joints by drawing, not by room.** A tab behind ends at the line around the shown tab, and
  nothing is drawn beyond the border line. No space between tabs grew for it — it shrank: the slant is
  10 dp and is the whole space between two tabs (16 dp before), and the first tab stands at the edge
  of the screen (6 dp in before). A line of tabs holds more than it did.
- **Heights.** The shown tab is 38 dp and a tab behind 34 dp high (37 and 33 before). The line of
  project tabs stays 40 dp.
- **The tabs behind are quieter.** Their frame, and the border line of a line without the shown tab,
  have 39 % of the ink, label and count 70 % (65 % and 82 % before); the icon keeps its 88 %. One
  stroke of 1.5 dp for the shown tab and the tabs behind (1.8 and 1.2 dp before) — the strength of
  the ink tells them apart.
- **Everywhere the house tabs are.** The project tabs of the main screen in their lines, the area
  tabs that hang from the bottom edge — the same form mirrored — and the tab bar of the project icon
  picker. In the bottom bar the shown tab is 38 dp too (41 before); the bar itself stays 44 dp.
- Lines, folding, the marks for more tabs and carrying a tab to a new place are as they were.
- The four reference pictures of the tabs are rendered anew, and a fifth shows the hanging bar with
  its shown tab in view.
- `1.8.0+008`, built the same day and not released, had the new form with the old heights and the
  old strength of the tabs behind.

## 1.8.0+007 — 2026-12-30

### 白い熊 自由作業盤

The two buttons of the transfer dialog changed places, and Cancel is red.

##### Transfer dialog

- **Cancel comes first.** In the dialog a transfer shows while it runs (「PC へ送る」), the row now reads
  Cancel on the left and “Continue in the background” on the right.
- **The same order on the folded screen.** Where the two pills do not fit side by side they stack at
  full width, Cancel on top and “Continue in the background” at the bottom — the pill under the thumb
  is then the harmless one.
- **Cancel is red.** It stops the transfer and takes the half-written file away from the PC, so its
  frame and label take the theme's colour for what deletes; thin and unfilled, as every regular pill.
  The colour follows the role “Delete” of the UI settings. “Cancelling…” stays at half strength.
- `1.8.0+006`, built the same day and not released, had the red Cancel and the new order in the row
  only.

## 1.8.0+005 — 2026-12-29

### 白い熊 自由作業盤

One more in-between screen for the “previous app” gesture of `1.8.0+003`.

##### Previous app

- **The link dialog of 白い熊 連結浄化 is passed through as well.** A link opened in a mail or a message
  goes through 連結浄化 to be cleaned, and on to the browser. Counted as a stay, 連結浄化 was the app
  before the browser, and the swipe went there instead of back to the mail. Its link dialog is in the
  list of in-between screens now, beside the scan screen and the install dialog of 白い熊 応用管理; the
  phone's usage record names it as the only screen of such a stay, in a task of its own.
- 連結浄化 opened for itself still counts as a previous app, also when a link was checked in it during
  that stay: its own screens were shown.
- Two tests hold the two cases.

## 1.8.0+004 — 2026-12-29

### 白い熊 自由作業盤

One correction of the “previous app” gesture of `1.8.0+003`.

##### Previous app

- **The install dialog of 白い熊 応用管理 is passed through as well.** `1.8.0+003` took the scan screen for
  the only screen between 白い熊 書類管理 and a newly installed app, and the installer for the system's.
  It is 応用管理's own: after the scan its install dialog comes up, in a task of its own, with “Open” at
  its end. The stay had thus shown two screens, one of them not in the list of in-between screens, so it
  counted — and after “Open” the swipe went from the new app back to 応用管理 instead of to 書類管理. The
  install dialog is in the list now, beside the scan screen.
- The install dialog alone is passed through too: an install started from 白い熊 火狐 or from a share
  leads back to the app it came from.
- An install started inside 応用管理 itself still leaves 応用管理 a previous app: its own list was shown
  in that stay.
- Three tests hold the three cases; the first replays the sequence the phone recorded.

## 1.8.0+003 — 2026-12-29

### 白い熊 自由作業盤

Builds `1.8.0+000` to `1.8.0+002` were not released; this section covers them all, build by build,
newest first. In short: round two of the screenshots of 「自動改名」 — a name that says what the picture
shows, tags after “ -- ”, a cut, a note, two more pills (“Keep” and “Share”), quotes collected in an
Org file and written into the book, and links that open a dictionary entry, a video or a conversation
again — and a “previous app” gesture that goes back to the app one worked in.

#### 1.8.0+003 — 2026-12-29

##### Previous app

- **An app that was only passed through is not the previous app.** A tap on an APK in 白い熊 書類管理 puts
  the scan screen of 白い熊 応用管理 in front, then the system's installer, then the new app. Counted by the
  front alone, the app before the new one was 応用管理, and the swipe went there instead of back to 書類管理.
  “Previous app” and “Next app” now step through the apps worked in: a stay in front counts once it has
  ended, and only when the app showed a screen of its own that is not an in-between screen. The list of
  those starts with the scan screen. 応用管理 opened for itself counts as before, also with a scan in it,
  and a scan does not move it from where it stood in the order.
- The app in front always stands first, whatever it shows: the gesture starts from it.
- The run trace writes `passed through <package> — not a previous app` each time.
- `%APP_PACKAGE`, the pills of a screenshot and the bubbles still follow the app that is in front; only
  the order the gesture steps through has changed.

##### 「自動改名」

- **A playing video is filed in a category of its own, 動画.** The built-in rules have the line
  `動画 = kind:video`, before the line of the pages; before, a video fitted no line and went to 他. The
  bundle adds the line to rules that lack it.
- The guide and the description of `%Kaimei_RefRules` name all the kinds a rule may ask for: page,
  article, book, place, entry, video, conversation.

#### 1.8.0+002 — 2026-12-29

- **A video and a conversation are named by their title.** In `1.8.0+000` and `1.8.0+001` the word after
  `://` of an app's own link passed for the site, and the site came before the title: a screenshot of
  白い熊 Simplex was named “chat”, one of 白い熊 メッセージ, 白い熊 GNU Jami or 白い熊 ArcaneChat
  “conversation”, one of 白い熊 mpv拡張 “open” and one of 白い熊 自由動画 “youtu.be”. A site is now read
  from an `http` or `https` address only, and a video and a conversation take their title first — the
  contact, the video's name — then the site, then the app.

#### 1.8.0+001 — 2026-12-29

- **“Save name as 000_…” in place of “Also keep as 000_…”.** When a screenshot is shared, the second
  switch no longer makes a second copy. It changes the name under which “Save” files the picture: `000_…`,
  as a kept screenshot is named, in the directory of “Save”. Switching it on switches “Save” on; switching
  “Save” off switches it off.
- **The sentence a dictionary entry was opened from is kept without a link.** 白い熊 辞書 has no link to
  the sentence of a book or video; the sentence and its title were dropped with it. They are kept now
  whenever either is there.
- 白い熊 Matrix is the live wallpaper and no messaging app: it is out of the built-in rule of 会話, and the
  bundle takes it out of rules that hold it.

#### 1.8.0+000 — 2026-12-29

##### The name of a filed screenshot

- **A screenshot with a quote is named by it:**
  `2026-12-29_14-30-05; “quote”; Walden; Thoreau -- [06][277].webp`. The parts are joined by “; ”. The
  quote stands in the quotation marks of its language — “…” English, „…“ Czech and German, 「…」 Japanese,
  «…» French and Russian, without inner spaces — which the app in front tells, where it knows it.
- **A screenshot without a quote** has a space after the date-time and then what it shows:
  `2026-12-29_14-30-05 地図 -- [06][277].webp`.
- **A name never exceeds 255 bytes.** The part after “ -- ” is kept whole. A book's title loses its
  subtitle, the author is the last name only, a long title is cut at a word after 60 bytes, and the quote
  is cut last.
- **An entry of 白い熊 辞書** is named `… 食べる【たべる】` or `… 熊【漢字】` and filed in a category 辞書.

##### Tags

- **Every filed screenshot carries `[06][277]`, and pages of 白い熊 火狐 and articles of 白い熊 記事 `[76]`
  after it.** The rules are a setting of their own, `tag_rules`: `tag = condition, condition`, with the
  conditions of the category rules; every line that fits gives its tag.
- **Tags are chosen, never typed.** A pill “Tags” in the highlight window shows the tags of the tag list
  as chips; the line above them narrows the list, and a word of the list's second column finds its tag
  (`- 相撲 :: Sumō sumo` — “sumo” finds “相撲”). The list is an Org file with one tag per list item.
- **Their order in the name is fixed:** tags in `[ ]`, then those in `( )`, then words by the alphabet;
  brackets without a space between them are one code.

##### The highlight window

- **Four corner marks cut the picture.** They are always shown, with “Text” and with “Pen”. What lies
  outside turns dark and is cut away on saving; left alone, the whole screenshot is kept. “Undo” takes a
  cut back too.
- **A note line.** The note is saved in the picture, goes into the quotes file below the quote and becomes
  the note of the highlight in the book.
- **A second marker, “Look up”,** in light blue (`#40C4FF`, settable): for what is to be looked up later.
  It is saved in the picture as such and stays out of the name and out of the quotes file.
- The window makes room for the keyboard instead of being covered by it.

##### The pills beside the thumbnail

- **“Keep”,** white: the screenshot is renamed to `000_…` at once and stays an untouched JPEG in the
  screenshot directory. It is neither filed nor sent.
- **“Share”,** blue, below “To PC”: the highlight window opens, and “Share” there ends in a share dialog
  of our own — the apps that take a picture, the one used last first. By itself nothing of the screenshot
  stays on the phone after the hand-over. A switch “Save” files it as well, under its proper name, in
  `/sdcard/tmp` or in a directory chosen with our own directory picker for that picture only.
- “Highlight” and “To PC” keep the places they have always had; the new pills stand below them.

##### Quotes and books

- **Quotes collect in one Org file.** Every yellow highlight is written under the headline of its book,
  “Title — Author”, or of its site: date and chapter, the quote, the note, a link that opens the place and
  a link to the picture.
- **A highlight in a book is a highlight in the book too.** A screenshot of 白い熊 書籍閲覧 with highlights
  adds them to the book itself through its `add_highlight`, in the same colour and with the note. A
  reader that does not know the method is asked once and then left alone until the app is restarted.

##### What the sister apps tell

- **Three more kinds: an entry, a video, a conversation.** 白い熊 辞書 tells its entry, 白い熊 自由動画 and
  白い熊 mpv拡張 the video and its position, 白い熊 GNU Jami, 白い熊 Simplex, 白い熊 ArcaneChat,
  白い熊 メッセージ and 白い熊 FairEmail the conversation or message. Each gives a link in its own scheme,
  which the picture keeps together with the app that opens it; a contact that is protected answers
  “private”, and such a screenshot keeps no link and no title.
- The picture's data gained the note, the kind of each highlight, the highlights written into the book,
  what an entry was opened from, the language, a reading, and the app that opens the link.
- The links of all sister apps, as built on 2026-12-29, are listed in `docs/enriched-screenshots.md`.

##### For tasks

- `shot.pills`: `share_task`, `keep_task`, `share_colour`, `keep_colour`.
- `shot.highlight` and `image.enrich`: `tag_rules`, `tags_file`, `quotes_file`, `lookup_colour`;
  `shot.highlight` also `mode` (the word `share`), `share_directory` and `keep_prefix`.
- Every new text is in Japanese and Czech.

## 1.7.6+005 — 2026-12-28

### 白い熊 自由作業盤

Builds `1.7.0+000` to `1.7.6+004` were not released; this section covers them all, build by build,
newest first. In short: screenshots that know where they came from, with a highlight window and the
whole page of 白い熊 火狐 (`1.7.0` – `1.7.5+000`), and an app that is light on the phone — one clock
for the whole engine, events only where they are named, rest under the always-on clock, edge strips
that are no compositor layers (`1.7.5+001` – `1.7.6+005`).

#### 1.7.6+005 — 2026-12-28

##### The run trace

- **The trace is open before the first change of app is reported.** The trace file was opened by the first task
  run. A change of app reported before that, right after a start of the process, left no `front …` line (seen
  2026-12-28, 18:28). Both readers of the app in front now open it themselves: the accessibility service when it
  connects, and the usage reader when it starts.
- **A reload says which profiles it built anew.** A line `reload: N kept, M rebuilt: 'name' (conditions)` is
  written whenever a change of the profile table makes the engine rebuild a profile's matcher; a reload that keeps
  everything writes nothing. On 2026-12-28 a condition added by an import was in the database and not in force,
  and nothing said whether the reload had rebuilt that profile.

##### The engine

- **The `text.*` steps keep their compiled patterns.** `text.match`, `text.replace` and `text.split` compiled their
  pattern anew on every run, as `var.replace` and the `~R` conditions did until `1.7.6+000`. The newest 256 are
  kept; a pattern that does not compile is remembered as such.

#### 1.7.6+004 — 2026-12-28

##### The app in front

- **The screen of a shortcut tap is skipped by all three readers.** `1.7.6+003` taught one reader of the app in
  front — the focused window — that the see-through screen behind a shortcut or widget tap is not this app coming
  to the front. Two more read it: the system's usage record, which names the screen resumed last, and a window
  event taken by its class name when no application window holds the focus. Both still reported the tap's screen
  when the task behind it locks the phone: after each of three taps on such a shortcut, 0.4 s later (2026-12-28,
  17:14). Both now know the screen by its name.
- **The run trace names who reported an app in front.** Every reported change writes a line `front <package> by
  windows` or `front <package> by usage <screen>`. Which of the readers had spoken could only be reasoned out
  before. A package name and a class name of a screen; nothing of what the screen shows.

#### 1.7.6+003 — 2026-12-28

##### The app in front

- **A tap on a shortcut or a widget is not “this app came to the front”.** The see-through screen behind such a tap
  is a window of this app and holds the focus while the task runs, so the app in front changed twice with every
  tap: to this app, and back to where the tap came from. Each change ran every task that follows the app in front,
  and `%APP_PACKAGE` named this app to a task that asked where it was started. Seven of nine shortcut taps were
  followed by such a change within half a second (2026-12-28) — among them the shortcut that locks the phone, whose
  change arrived just before the always-on clock, so the profiles held back under the clock ran once more. While
  such a screen is up, this app no longer passes for the app in front (`widget/TapScreens.kt`).

#### 1.7.6+002 — 2026-12-28

##### 常時表示 — under the clock

- **The orientation listener rests under the clock.** With `1.7.6+001` more than half of what the app still took
  under the clock was sensor readings, and the engine's orientation listener (回転) took 0.5–0.7 % of a core for a
  covered screen. It stops listening when the clock comes up and starts again when it leaves; a phone that was
  turned meanwhile reports its new direction with the first reading.
- **A turn counts after one second.** “Face down” and “face up” are taken once the phone has lain that way for a
  second. Unfolding the phone under the clock passed the border twelve times in three seconds (2026-12-28,
  14:11:26), and every pass darkened or lit the panel and blinked the fingerprint reader — eighteen blinks. A phone
  laid face down goes dark about a second later than before.

#### 1.7.6+001 — 2026-12-28

The second build of the plan “light on the system”: under the always-on clock the app rests as it does with the
screen off. The screen counts as on there, so everything that draws for the home screen went on drawing behind it.

##### 常時表示 — under the clock

- **The overlays stand still.** The clock strip, the battery line and the edge strips were only made invisible while
  the clock stood: each hidden scene went on expanding its texts at every write of a variable and running its
  animations frame by frame. Each overlay is now stopped while the clock is up and started again when it leaves;
  what changed meanwhile is drawn then.
- **`widget.refresh` waits.** However often it is asked for under the clock, the widgets are drawn once, when the
  clock leaves.
- **The clock's sensors are judged off the main thread.** Proximity and light share the accelerometer's thread; the
  main thread hears of a cover or of another brightness step, not of every reading.
- **`%Tsuchi_Lit` is read when a variable has been written**, at most about three times a second and by its name
  alone — it was read every three seconds around the clock, through the table of all variables.
- **The flash timer ends.** After the frame's flashing it went on ticking every second for as long as a
  notification was unread. It now keeps the turns of several unread apps only (every six seconds), and stops with
  one.
- **The lock is asked every five seconds while the fingerprint reader is off** (it was every second); four times a
  second while the reader listens, as before.

##### ウィジェット

- **A widget's text is expanded from the table of variables that the scenes share.** Each widget copied all of them
  — over a thousand — at each refresh.

#### 1.7.6+000 — 2026-12-28

The first build of the plan “light on the system”: the engine does its standing work once, and only where it is
wanted. Nothing in the workspace changes with this build; the projects follow as bundles.

##### エンジン — load

- **One clock for the whole engine.** Every event condition of every profile ran a loop of its own that woke once a
  second to see whether the minute had changed: sixty loops, for thirteen conditions that wait for a minute and one
  that waits for a second. One loop serves them all now. It sleeps to the next full minute, ticks every second only
  while a condition wants seconds, and the minute alarm wakes it at once. After a wake-up that no alarm announced,
  the minute's tick can be up to five seconds late (it was one).
- **An event goes only to the conditions that name it.** Each event condition listened to all twenty-four sources
  and dropped what it had not asked for — 1 368 listeners, and every broadcast and key press handed to all sixty
  conditions. A condition now listens to the one source of its event. One without an event name, with a name the
  table does not know, or an inverted one, hears everything as before.
- **The calendar is asked only for a calendar condition** — it was asked every minute by every event condition, with
  no calendar profile in the workspace.
- **A state condition registers only the broadcasts its own key comes from.** Thirteen conditions woke on every
  change of the battery's reading; two of them test the battery.
- **A value written again as it stands is no change**: no scene expands its texts again, and nothing goes to the
  database. A burst of writes to one variable is stored once.
- **Compiled patterns are kept** for `~R` conditions and `var.replace`, which compiled theirs on every run.
- **A step copies the project's variables only when it has a `{{ }}` expression** (25 of 10 389 steps) — the copy
  was made for every step of every task.
- **`widget.refresh` leaves a widget alone whose content, size and tap did not change.** A font added or removed
  draws all of them again.
- **The app in front is asked when the windows change**, as the accessibility service reports it, and otherwise
  every thirty seconds — it was every two seconds, around the clock. Without the service it stays at two seconds.
- Smaller: the key listener reads its one switch without copying every variable; the Wi-Fi band keeper starts no
  shell while the screen is off and Wi-Fi is connected; the stall watch sleeps while it is switched off.

##### エンジン — faults

- **A busy moment no longer drops task runs.** Upstream's limit of 32 task starts in ten seconds, app-wide, is 200:
  on 2026-12-28 at 12:59:36 there were 41 (sixteen from one app re-posting its notification, four tasks for every
  change of the app in front), and the runs refused were the two that take 音楽's 良 and 削 buttons down — they
  stayed over the next app for eight minutes. **An exit task is never refused as one start too many.**
- **The watchdog no longer “recovers” a running engine.** The heartbeat it read was written by nothing, so every
  run of it replaced the minute alarm by a recovery alarm five seconds ahead.

##### New for tasks and profiles

- **State `standby`** — `true` while the always-on clock is up. The screen counts as on under the clock, so this is
  what tells “under the clock” from “in use”: a profile whose task only redraws something carries “not `standby`”.
- **Step `datetime.kanji`** (“Kanji Clock Texts”) — stores the eighteen variables `%DT_…` and `%ST_Batt…` of
  「時間と日付」 for this minute, in place of some 215 interpreted steps.
- **Setting `when` of an event condition** (“Only when”) — a comparison of stored variables, as in a task's If
  (`%Tsuchi_N > 0`). While it is false the condition does not listen for its event at all.
- **Notification filters** `ongoing` and `summary` (each `true` or `false`) and `packageNot` (“Package blocklist”,
  for any event that names an app).

#### 1.7.5+006 — 2026-12-28

##### 画面操作

- **The edge strips no longer make the graphics processor redraw the screen** — a trial. A window is a layer for the
  compositor even when nothing is drawn in it, and past eight layers the display hardware of the phone stops composing
  by itself: the nine strips took the home screen from five layers to fourteen, about 14 % of a processor core while
  anything on screen moved (measured 2026-12-28; found by the 白い熊 Matrix chat). A strip that paints nothing now has
  a window of opacity 0, which is no layer. The swipes are unchanged; 「辺デバッグ表示」 gives the strips their colour
  and their layers back while it is on. (1.7.5+005 did this for the four strips without a gesture only: it took
  the gestures bound to the other five for something painted.)

##### 常時表示

- The setting `hz` of 1.7.5+004 is gone again: the panel takes the request and stays at 60 or 90 Hz (measured
  2026-12-28 — in fourteen days it never ran at 30).

#### 1.7.5+004 — 2026-12-28

##### 常時表示

- **The clock can ask the screen for a slower refresh rate** — a trial. New setting `hz` of `standby.config`: 30, 60
  or 90, or 0 for the system's own choice (60 under the clock). The lit panel is the largest part of what the clock
  costs (about 71 of 121 mA, measured 2026-12-28), and what is drawn on it makes no measurable difference; the
  refresh rate is the one thing left to try. Off by default — nothing changes until it is set.

#### 1.7.5+003 — 2026-12-28

##### 白い熊 自由作業盤

- **The tick of every second goes only to the profile that waits for it.** It went to every event condition of
  every profile — sixty on 白い熊's phone, one of which uses it — and each carried it to the main thread to drop it
  there: about a third of that thread's time with the phone lying still. What fires, and when, is unchanged.
- **The orientation listener reads the sensor on a thread of its own.** Android gives every listener the readings
  at the fastest rate any app asks for, so a game in front that reads the accelerometer fast sent its whole stream
  through this app's main thread. The directions reported are the same.

#### 1.7.5+002 — 2026-12-28

##### 白い熊 自由作業盤

- **A written variable no longer makes every scene copy all variables.** Each text of each element on screen took
  its own copy of the whole table at every write; now one table is built per change and shared. Nothing looks
  different — it only costs less, most of all while a task sets many variables.
- The app's list of variables is read again only while the app is on the screen.
- The orientation listener asks the display which way it is built once a second, not at every reading.

#### 1.7.5+001 — 2026-12-28

##### 白い熊 自由作業盤

- **常時表示 no longer costs a quarter of a core.** The clock read the accelerometer 200 times a second, to feel
  a knock, and each reading is expensive on EMUI. It now reads it five times a second, off the main thread.
  A knock no longer lights the clock or switches the fingerprint reader on: a touch or picking the phone up does.
- Whole page: words that 火狐 reports as unreadable are ignored, and the reading place is written to the trace.

#### 1.7.5+000 — 2026-12-28

##### 白い熊 自由作業盤

- **A whole page can be highlighted.** Once it is drawn, a button “Highlight” is offered for a few seconds; the window
  opens at the place where one was reading. The picture is filed at once, whether the button is tapped or not, and
  the marks go into the filed picture on Save. The words come from 火狐 itself; nothing is read out of the picture.
- The highlight window shows long pictures: it cuts them into pieces as they come into view, and has a bar at the
  right edge for moving them. It needs far less memory for ordinary screenshots too.
- A whole page is no longer searched for QR codes.

#### 1.7.4+000 — 2026-12-27

##### 白い熊 自由作業盤

- **“Whole page” beside the screenshot thumbnail, in 白い熊 火狐**: the browser draws the page from its top to its
  end by itself, with the images further down, without scrolling and without joining frames. The picture is filed
  with link and title in place of the screenshot; a very long page comes in parts, five at most. If it cannot be
  done, the screenshot itself is filed and a flash says why. Needs 火狐 162.0.2+007.
- New action `Whole page of a screenshot` (`shot.page`); `Buttons beside the screenshot` has `page_task`,
  `page_apps` and `page_colour`.

#### 1.7.3+000 — 2026-12-27

##### 白い熊 自由作業盤

- **A filed screenshot no longer carries the whole text of its screen**, and nothing is read out of the picture for
  it: the link leads to the text. Kept are link, app, title, author, the place in the book or on the map, and the
  highlights. Pictures filed before keep their text.
- **Each highlight brings the paragraph it stands in** (`sk:highlightParagraphs`).
- **Text is read out of a picture only for the highlight window**, where the app gives no words. The later reading
  of long scrollshots on the charger (1.7.2+003) is gone again.
- A ring drawn with the pen takes its words from the window, also those moved onto the print of a scanned book.
- `File screenshots` has lost its field “Read the text where no app gives it”.

#### 1.7.2+003 — 2026-12-27

##### 白い熊 自由作業盤

- **“Highlight” and “To PC” no longer wait for the thumbnail to land.** They come as soon as it is in sight, at the
  place where it came to rest the last time, and move only if it lands elsewhere. The first screenshot in each
  shape of the screen still waits, because the place is not known yet.
- **The text of a very long scrollshot is read later**, while the phone is charging and locked or its screen is off,
  and not while it is warm. The picture itself is filed at once with its link and title. Reading one of 30000
  pixels kept four cores busy for three and a half minutes.

#### 1.7.2+002 — 2026-12-27

##### 白い熊 自由作業盤

- **“Highlight” and “To PC” no longer give up while the thumbnail is still settling.** Its words vanish for a
  moment when it lands, and that was taken for its end.
- **A very long scrollshot is filed.** It was loaded as a whole and did not fit into the app’s memory
  (2048 × 30106 pixels = 235 MB); now it is read piece by piece and steps aside for the next screenshot. It
  stays a JPEG of its full size, because WebP ends at 16383 pixels. Codes are not looked for in it.
- **A picture that cannot be filed is reported once** and left alone for six hours. Before, every further
  screenshot tried it again. One that is still being read is no longer started a second time.
- The message “not filed” waits until a running scrollshot is over, instead of lying over its next frame.

#### 1.7.2+001 — 2026-12-27

##### 白い熊 自由作業盤

- **“Highlight” and “To PC” come as soon as the thumbnail lies still**, in 地図 and 音楽 too. They were
  drawn by the same thread as everything else and waited for it, up to many seconds. They now have a thread
  of their own, never come once the thumbnail has gone, and leave when a scrollshot starts.
- **Reading the text of a screenshot gives its memory back** and stays behind whatever is being drawn.
  Before, it kept more with every picture, until the whole app stood still for seconds at a time.
- **An app that is busy no longer holds up everything of ours** while it is asked whether it is in front.
- **The highlight window has a new look**: a line under the hint, a pull-up panel with round corners at
  the bottom, and coloured icons on every button. The colours are in the section “Screenshots” of the UI
  page. The viewer of 書類管理 has the same panel.
- The colours of the two pills are settings: `%Kaimei_MarkPill` and `%Kaimei_SendPill`.
- New action “Buttons beside the screenshot” (`shot.pills`). `%Kaimei_LastPills` records when they came, or
  why not.
- The record “Main thread stalls” says of every pause of 1.5 seconds or more whether the app worked, waited
  for a processor core or slept, how fast and how warm the processor was, and which scenes were laid out.

#### 1.7.2+000 — 2026-12-27

##### 白い熊 自由作業盤

- **“Highlight” and “To PC” are bigger, further apart and filled**: “Highlight” yellow, “To PC” blue. A
  touch between them does nothing; before, it closed both.
- **A screenshot remembers what was playing**: title, artist and position of the video or music, from any
  player that tells the system. The app on the picture comes before one playing behind it. Not in private
  tabs and not in the apps of `%Kaimei_RefSkip`.
- **A screenshot of a map can carry a link to its spot**, once 白い熊 地図 answers for it.
- **A line sets the picture apart from the buttons** in the highlight window.
- Scenes: a built-in picture takes a colour (`tint`), and a rectangle can swallow touches (`holdTaps`).

#### 1.7.1+001 — 2026-12-27

##### 白い熊 自由作業盤

- **The highlight window starts with “Text” in every app.** Only a picture in which no text is found
  starts with the pen. While the text is still being read, the pen can be chosen already.

#### 1.7.1+000 — 2026-12-27

##### 白い熊 自由作業盤

- **A pen in the highlight window.** Besides marking text one can draw freely, a ring round something
  for instance. “Text” and “Pen” change the tool, “Undo” takes the last line or highlight back. The pen
  is yellow with a thin black edge; colour and thickness are the settings `%Kaimei_PenColour` and
  `%Kaimei_PenWidth`.
- **“Highlight” is offered in every app.** Outside 火狐, 記事 and 書籍閲覧 the window starts with the pen
  and is ready at once, while the words are still being read out of the picture.
- **What stands inside a ring is saved as highlighted text**, and a page's link leads to it when the
  ring holds at least three words in a row.
- **“To PC” in the window** sends the screenshot as drawn, as an ordinary `000_…` JPEG.

#### 1.7.0+001 — 2026-12-27

##### 白い熊 自由作業盤

- **A highlight is not lost any more when you take your time.** The automatic filing took the picture
  away under the open window, because the two knew it by different names of the same directory.
- **Part of a sentence can be marked.** The highlight touched last has a round end on each side to
  drag, and a finger drawn inside a highlight keeps only the words drawn over.
- **The side strips work in 考直 too.** That app hides other apps' overlays while it is in front, and
  the strips on the left and right edge went with them: no screenshot swipe, no Back, no volume and
  brightness panel. They, both panels and the pills beside the thumbnail are now shown through the
  accessibility service, as the bottom strips were already.
- **The originals of filed screenshots are deleted** once the new file has been read back and checked;
  the setting `%Kaimei_RefOriginals` is `delete`.
- `scripts/bridge.py` removes what it sent to `/sdcard/tmp` as soon as it has been read, and
  `EXPORT_WORKSPACE --fetch` fetches an export and removes it from the phone.

#### 1.7.0+000 — 2026-12-27

##### 白い熊 自由作業盤

- **A screenshot knows where it came from.** The swipe at the bottom right asks 火狐, 記事 or 書籍閲覧
  which page, article or place in a book is on the screen. Link, title and the text are written into
  the picture itself (XMP), so they survive copying and moving. 書類管理 shows them and opens the link.
- **Two pills beside the thumbnail, “Highlight” and “To PC”,** in place of the round send button.
- **Highlight a sentence with a yellow marker.** A tap marks the sentence, a finger drawn over the
  text exactly those words, a tap on a highlight takes it away, two fingers zoom. The highlighted text
  is saved in the picture too, and the link leads to that sentence.
- **Screenshots that are not sent to the PC file themselves** as small WebP files, named by date and
  site, book or app, in one directory per category: 本, 網, 地図, 会話, 符号, 他. Directory, categories,
  quality and the apps without link and text are lines of the settings task.
- **The original is never lost by accident.** It is moved to its own directory; it is deleted only
  where the setting says `delete`, and only after the new file has been read back and compared.
- **Text is read out of the picture where no app gives it**: other apps, scrollshots, pictures taken
  with the keys. QR codes and barcodes are read too.
- **「端末へ送る」 names screenshots `000_<date>…`** also when they are sent from the screenshot editor
  or shared from 書類管理.
- New actions “Remember what is on screen”, “File screenshots” and “Highlight in a screenshot”;
  “Show scene” can place a scene by its middle; scene pictures can be the two built-in ones.
- All of it in English, Japanese and Czech; the guides of 自動改名, 画面操作 and 隧道 in English and
  Japanese. How it is built: `docs/enriched-screenshots.md`.

## 1.6.1+001 — 2026-12-26

### 白い熊 自由作業盤

- **常時表示 — only a double tap lights the clock up.** A single tap on the always-on clock used to
  raise the backlight to 40 % for ten seconds, so a finger that merely brushed the screen lit it
  up. Now two taps in the same place do that, and a single tap leaves the picture and its
  brightness as they are. The two settings stay, `touch_backlight` (0 = a double tap does not
  brighten either) and `touch_sec`.
- **In the modes `blink` and `dark` a double tap keeps the clock lit** for `move_lit_sec`, where any
  touch did before. A movement or a knock does so as it did.
- **A single tap still switches the fingerprint reader on** for its settable time, so touching the
  screen and then laying a finger on the power key opens the phone as before.
- **暗 and 明 keep answering to one tap.** Two taps on them are two notches, never a double tap.
- The settings' descriptions in the app say so in English, Japanese and Czech, and the project's
  settings, form and guide in English and Japanese.

## 1.6.1+000 — 2026-12-25

### 白い熊 自由作業盤

- **自動改名 — files the phone names by itself are renamed by themselves.** Photos and videos from
  the camera lose their prefix a few seconds after the camera is left: `IMG_20261225_124656.jpg`
  becomes `20261225_124656.jpg`. Screenshots and screen videos get `000_` and a dashed date:
  `Screenshot_20261225_111318_shiroikuma.mpvkakucho.jpg` becomes
  `000_2026-12-25_11-13-18_shiroikuma.mpvkakucho.jpg`, `SVID_20261225_174059_1.mp4` becomes
  `000_2026-12-25_17-40-59_1.mp4`. Files that were there before are renamed along.
- **Nothing is overwritten and nothing unfinished is touched.** A file whose new name exists
  already is kept back, with a message. A file that changed or appeared within the last seconds
  waits for the next pass — the camera gives a video its final name only after closing it. No
  screenshot is renamed while the system's thumbnail, a scrollshot or the screenshot editor is on
  screen: a scrollshot deletes the picture it began with and saves its result under a new name, so
  a rename in between would leave the first picture behind.
- **A send button beside the thumbnail.** After a screenshot, and after a screen recording is
  stopped, a round button with the icon of the share tile 「端末へ送る」 stands to the right of the
  system's thumbnail, at the height of its middle. One tap renames that file at once and sends it
  to the PC — no share sheet, no searching for the tile. The button leaves after a few seconds or
  at a touch beside it.
- **New trigger: a file arrives in a directory.** The event `file` fires when a file in the
  directory `dir` was written and closed or moved into it; `name` narrows by the file's name
  (`Screenshot_*`, several separated by commas, or a regular expression). The task gets
  `%FILE_PATH`, `%FILE_NAME`, `%FILE_DIR` and `%FILE_CHANGE`. Shared storage hides from a plain
  watch what the system saves through its media index, so that index is observed as well, and one
  file seen by both is reported once. Only the directories of enabled profiles are watched.
- **New action `ui.find` — “Find on screen”.** It says where a label is, or the first window of an
  app, without touching it: found or not, the four edges, width and height, the text and the app,
  under a prefix of the task's choice. Several candidate labels may be given, because a caption
  follows the phone's language; it can wait for the label, and it can store the list of all
  windows. It needs the accessibility service.
- **`scene.show` takes a place in pixels** (`x`, `y` — the left and the top edge) for a scene that
  is not modal, so a scene can be put beside something another app shows.
- **A finger resting on the screen no longer blocks a gesture on an overlay.** Overlays that are
  not modal split touches now; the right-bottom swipe of 画面操作 that takes a screenshot works
  while another finger holds something down.
- **「端末へ送る」 can be called by another task**, which hands it the files in the parameters
  `share_paths` and `share_count`; from the share tile it works as before.
- **Project 自動改名 [617]:** the guide 「自動改名 -- [617][000]」 in English and Japanese, the
  settings 「自動改名の設定 -- [617][01]」 (directories, prefixes, the new prefix, the settling time,
  the flashes, the button's time, distance and height), 「自動改名 ⇨ 起動 -- [617][71]」 and
  「自動改名 ⇨ 無効 -- [617][37]」, the tasks 「自動改名 写真 -- [617]」 and 「自動改名 画面 -- [617]」
  that may also be run by hand, five profiles and the scene 「自動改名・送る」. The last pass of each
  kind is kept in `%Kaimei_Last`, `%Kaimei_LastShot` and `%Kaimei_LastSend`.
- The trigger, the action and the new fields are in English, Japanese and Czech, and the trigger's
  matching and the tasks' loop conditions are covered by unit tests.

## 1.6.0+011 — 2026-12-25

### 白い熊 自由作業盤

Builds `1.6.0+000` to `1.6.0+010` were not released; this section covers them all.

- **常時表示 — an always-on clock of our own, in place of the phone's.** While the project is
  switched on, a black window comes up over the lock screen at every screen-off and shows the time
  and the date in kanji and the battery, with 充電中 under it on the charger. It has a layout for
  each fold state — folded, half unfolded and fully unfolded, the two unfolded ones in two columns
  — and can turn with the phone.
- **Three modes.** `always` is lit all the time; `blink` is dark and lit in turns (5 s and 5 s by
  default); `dark` is lit only by a notification, a movement or a knock. A movement, a knock or a
  touch keeps the clock lit for a settable time, a new notification for another, and the strength
  a knock needs is a setting (0.5 m/s² answers to a light tap).
- **Dark means “panel off, phone awake”.** A Shizuku user service switches the panel alone, so
  lighting the clock again costs no wake of the phone. Without Shizuku the layer stays lit, with
  the reader on.
- **The fingerprint reader rests while the phone lies still.** In the mode `armed` the reader is off
  on the layer and switched on for a settable time by a movement, a knock or a touch — through an
  off-and-on of the screen too short to see; `on` leaves it listening. The clock closes when the
  phone is unlocked behind it: it asks the lock screen itself, because EMUI does not always
  announce that unlock.
- **Rules.** Dark while face down, dark in a pocket, steadily lit on the charger, and another mode
  at night between two times of day (off by default).
- **The backlight follows the light of the room** in five steps, with the borders in lux, the
  backlight and the strength of the yellow of each step as settings. A small control on the clock,
  暗 · the step · 明, tunes the current step, and a touch on the lit clock makes it brighter for a
  while.
- **An unread notification stands under the clock**, read from 通知明滅: sender and text in a rounded
  border in the app's colour, and the edge of the screen flashing for a minute after it arrives.
  The colours of 通知明滅 are dark on purpose, so each is raised to full strength here, and a colour
  the eye reads weakly (red, blue) is drawn heavy — bold text, a doubled border, the sender traced
  in a thick line.
- **Against burn-in, nothing stays where it was.** By default every part — time, date, battery,
  brightness control, notification — takes a new place, order and size each minute, anywhere on the
  screen, and the glyphs are traced instead of filled. The older ways remain as settings: the whole
  picture moving, three groups moving separately, or nothing moving; filled glyphs; the width of the
  time.
- **The wear is measured, not guessed.** The layer sums the light every area of the screen has
  received (lit minutes × backlight × strength) and draws it as a map: the pill “Wear map” in the
  settings form, or `standby.show` with `map=1`. A wear record, off by default, writes down every
  minute what was drawn and where, as a `.tsv` file per day.
- **The overlays step aside.** The clock strip, the battery line and the notification frame stay
  switched on in their own projects and are only hidden while the layer stands.
- **Actions** `standby.config` (hands the settings over; a clock that is up takes them at once),
  `standby.show` (shows the layer for a few seconds, whatever the screen does) and `standby.hide`.
- **`dialog.form` learnt the rows a settings page needs:** `number` (− and +, or typed; `min`, `max`,
  `step`, `unit`, `decimals`), `time` (a 24-hour picker, `HH:mm`) and `preview` (a live view that
  stays pinned at the top while the form scrolls — here the clock as the settings would draw it).
  Every row may carry an icon, and a section a colour that the icons of its rows take too. `key`
  may stand for `var`.
- **Project 常時表示 [666]:** the guide 「常時表示 -- [666][000]」, the settings 「常時表示の設定 --
  [666][01]」 with their form 「常時表示の設定管理 -- [666][01][724]」, 「常時表示 ⇨ 起動 -- [666][71]」
  and 「常時表示 ⇨ 無効 -- [666][37]」. Every setting is a line of the settings task.
- The actions, the form and the wear map are in English, Japanese and Czech. The layouts are
  rendered as screenshot previews, and the placement, the brightness steps, the modes, the kanji and
  the colours are covered by unit tests.

## 1.5.2+003 — 2026-12-24

### 白い熊 自由作業盤

Builds `1.5.2+000` to `1.5.2+002` were not released; this section covers them all.

- **The 受信箱 of 白い熊 GNU Emacs in a window of our own.** The new action `org.inbox` opens the
  inbox section of the Org file full-page, in one of two views: `rows`, one line per entry, newest
  first and grouped by day, with a search, where a tap opens the entry; and `outline`, the headings,
  sublevels and tags as Org draws them. A pill in the header changes between them.
- **Play, edit and delete each entry there.** A voice memo shows its waveform and length (FLAC and
  WAV) and plays in 白い熊 MPV 拡張. An entry's heading and text are edited in a sheet. A deletion is
  asked about first, with Cancel as the main button. In the outline the pills stand on the entry
  itself.
- **Every change is made by Emacs.** The app never reads or writes the Org file: it asks Emacs over
  the new protocol `shiroikuma-inbox`, and Emacs, started in the background when it is not running,
  makes the change, saves, and answers with the section as it now stands. An entry that changed in
  the meantime is refused, and the list is refreshed. The contract is
  docs/sister-app-contract-emacs-inbox.md; the Emacs init must carry its side.
- **Delete only the recording.** The question before deleting a voice memo has the toggle “Delete
  the entry”, on each time it opens. Switched off, only the audio file is deleted, and the entry
  stays in the inbox with its transcription as its own text.
- **A text saved in the player appears at once.** The window listens for the message Emacs sends
  after it has filed a memo or its corrected transcription, and asks for the list again, also while
  the player is still in front.
- **Tasks:** 「受信箱 ⇨ 閲覧」 and 「受信箱 ⇨ 閲覧（アウトライン）」 in the project GNU Emacs, beside
  「受信箱 ⇨ 一覧」, which still shows the list in Emacs itself. The guide of the project describes
  them. The window, its messages and the guide are in English and Japanese, the window in Czech too.

## 1.5.1+003 — 2026-12-23

### 白い熊 自由作業盤

- **The music comes back at the save, not after the encoding.** When a voice memo is ended by its
  key, the second press saves the file, and the file was encoded before the car received
  `car_mark` `done`. The music stayed paused for about two seconds on a 33 s memo, and longer on a
  longer one. On that path the end beeps have already sounded at the first press, so `done` now
  goes out as the recording closes, before the encoding. A notification tap is left out, as its
  end beeps still follow; its task sends `done` as before.

## 1.5.1+002 — 2026-12-23

### 白い熊 自由作業盤

Builds `1.5.1+000` and `1.5.1+001` were not released; this section covers them all.

- **A voice memo no longer ends while the voice is still speaking.** The silence gate let its noise
  floor climb during speech: a steady voice lifted the floor until its own peaks no longer counted
  as voice, and a memo ended about 15 s in, four seconds after the last counted word. The floor now
  rises only on frames that do not sound like a voice. Two saved memos (12.9 s and 16.3 s) were
  replayed through the gate: the longer one now runs to its end. The gate tests now feed a steady
  engine as unpitched, as real engine noise is.
- **The music comes back at once after a voice memo’s end beeps.** The car (白い熊 車) used to wait
  five seconds after any recording ended, as it could not know when the end sign was over. The
  memo now sends a new state of its mark, `car_mark` `done`, once per memo: after the last of the
  three end beeps, whatever ended the memo — the key, the dialog’s “Save”, a notification tap,
  silence, the longest duration, storage, an error or a cancel (then right after `off`). The task
  of the memo sends it through the new action `audio.memo.mark_done`. The contract is in
  docs/sister-app-contract-run-task.md (“The `done` state”). A car without `done` keeps its own
  five-second wait.
- **Bundle:** the 音声覚書 bundle carries `audio.memo.mark_done` at each end path, and is imported as
  usual.

## 1.5.0+004 — 2026-12-23

### 白い熊 自由作業盤

- **The count on the Ensō leaves the Ensō to be seen.** The icon of 通知履歴 drew the number of
  waiting notifications as large as the icon allowed; a single kanji such as 五 then covered the
  opening and the frayed end of the brush stroke, and what was left read as a dull disc. Every
  count now has one size — a full kanji stands 38 % of the icon tall, measured on 五 in the font
  of the icon — so it sits in the opening, as a two-character count already did. A long count is
  still limited to 68 % of the icon's width. The pictures kept for the icon are drawn anew.

## 1.5.0+003 — 2026-12-22

### 白い熊 自由作業盤

Builds `1.5.0+000` to `1.5.0+002` were not released; this section covers them all.

- **The main screen is rebuilt.** One header line: the app's name, and at its right the counts of
  the list on screen (with their words where the screen is wide enough). The second header line is
  gone.
- **One tab per project, in lines.** The project filter chips are house tabs with round shoulders,
  as in 白い熊 書類管理: icon, name and count, the active one wrapped by the bright border line. They
  stand in up to six lines, each as wide as the screen, every tab whole. Scrolling the list moves
  the lines out of view — the ones above the active project first — until that one line is left.
- **The tabs flow through the lines.** When the lines in view cannot hold all projects, a sideways
  swipe moves them as words move through a paragraph: the first line in view slides under the
  finger, a tab that finds room at the end of the line above travels up to it, and the last line
  takes new tabs at its right end. Every line below the first always begins at the screen edge.
  A ‹ at the top left and a › at the bottom right say that more tabs lie beyond that end.
- **A tab is carried by a long press.** It floats under the finger while the others make room, and
  the projects take the new order. A hold without a move opens the tab's menu: “Change icon…” and
  “Manage projects”.
- **The areas hang at the bottom.** The bottom bar is a line of hanging house tabs — icon and name
  side by side, each area with an icon of its own — scrolling sideways, with the same marks at its
  ends. The health marks stay; a long press on Setup still opens the UI page.
- **An icon for every project.** Chosen from the project's name — a clock for 時間と日付, a key for
  物理鍵, a microphone for 音声覚書 — while a general project keeps the directory icon. “Change icon…”
  offers 67 icons, one character of your own as the icon, the seven house colours and a colour
  picker with sliders and a hex field. The icon is stored with the project (Room 43, column
  `projects.icon`) and travels in export, import and backup. The area プロジェクト shows the icons
  and offers the same change.
- **Search and sort are two icons in the header.** The large search field that stood above every
  list is gone. A tap on the magnifier opens a one-line field above the list; ✕ or Back empties and
  closes it, and it stays while a search text is set. The sort control is the icon beside it. Each
  wears a ring while a search is set, or while the list is shown in another order than its own.
- **The tabs behind are easy to read.** Label, frame and icon of an inactive tab stand at 82 %,
  65 % and 88 % of the ink.
- **The run button of a task is green**, in a thin ring.
- **Voice memos: the end is signalled at the press.** With the screen off the key seemed ignored:
  saving took up to ten seconds, and the task that sounds the three beeps then waited for a
  sleeping processor. Now the recorder takes no more sound from the instant of the press
  (`audio.memo.stop` with the new field `cut_only`), two vibrations and three beeps follow at once,
  and the file is saved while they sound. The phone is kept awake from the press until the memo is
  filed. A memo that ends by silence is signalled once its file is saved.
- **Memos stay FLAC.** Fifteen memos were transcribed by 白い熊 kxkb from FLAC and from Ogg Opus at
  32 kbit/s: Ogg took about two seconds longer per memo and lost a word or two in about a third of
  them, for a saving of half a megabyte per minute. `Om_Format` still offers both.
- **Contract with 白い熊 kxkb 1.3.3+000:** the method `voice_forget` and the fields `name` and
  `path` in every voice answer are recorded in
  `docs/sister-app-contract-kxkb-voice-transcribe.md`.

## 1.4.3+003 — 2026-12-22

### 白い熊 自由作業盤

Builds `1.4.1+000` to `1.4.3+002` were not released; this section covers them all.

- **Voice memos — the project 音声覚書 (`[20][877]`).** A long press of volume-down records a memo,
  a short press ends it, and the recording is filed in the 受信箱 of 白い熊 GNU Emacs with a link
  that plays it in 白い熊 MPV 拡張 and, below it, the transcription by 白い熊 kxkb. With the screen
  on a note dialog opens over the recording; with the screen off, and from a car key, it records
  blind. Two beeps and a vibration at the start, three beeps and two vibrations at every end.
- **Three actions for it:** `audio.memo.start` (directory, file name prefix, format, silence, longest
  duration, the task run when it ends by itself), `audio.memo.stop` and `audio.memo.cancel`. The
  recorder writes 16 kHz mono and holds a microphone foreground service; a tap on the “recording”
  notification ends a memo as it would end by itself. `state.get` answers `memo`, and the state
  `memo_recording` is published for profiles.
- **A memo ends on silence, and the silence is told from a voice.** Loudness alone would let road
  noise hold a memo open, so a frame counts as voice only when it is pitched as well. Four seconds
  without a voice end the memo; before the first word it waits six seconds more. A memo in which
  no voice was heard is dropped by the recorder itself — no file is left — and its end task is told
  so.
- **The recording holds only the memo.** The beep action now returns when its sound has actually
  been played, not when the mixer has taken the samples, so the start beeps no longer reach the
  recording; and the first 0.2 s — the thump of the opening microphone — are neither written nor
  heard by the voice detection, which therefore ignores nothing after them.
- **FLAC and Ogg Opus.** `format` = `wav`, `flac` (lossless, about half the size) or `ogg` (Opus,
  about an eighth). The memo is encoded after the recording; the WAV is kept if the encoding fails.
- **A note dialog.** `dialog.input` with `size` = `full` is a note of many lines that takes nearly
  the whole screen, with its own labels for both buttons, a task run at the first typed character
  and a `tag`; the new action `dialog.dismiss` closes a dialog by its tag from another task.
- **Sister apps run tasks.** 白い熊 車 may run any task and ask for their list (`list_tasks`:
  project, task and the groups it sits in, in the order of the app's own list) — that is how a car
  key starts a memo. 白い熊 MPV 拡張 may run exactly one task, the one that takes a corrected
  transcription. Each caller is pinned by its signing certificate. A task that does not exist is
  answered with the fixed text `ERROR:no_task`.
- **A microphone in the car's bar.** While any memo records, 自由作業盤 tells 白い熊 車
  (`car_mark`), which shows a red microphone in its bar; the mark is renewed every four minutes and
  taken down at every end.
- **Contracts:** `docs/sister-app-contract-run-task.md`, `-kxkb-voice-transcribe.md` and
  `-emacs-voice-memo.md`.

## 1.4.0+001 — 2026-12-22

### 白い熊 自由作業盤

- **The history's entries take two rows instead of four** (+001), so that about twice as many fit:
  the app, 鳴, the title and the time above, the text and the state below, the icon beside both. A
  title that only repeats the app's name is left out.
- **The notification history is recorded by tasks.** The app no longer decides what enters the
  history: the workspace project 通知履歴 (`[06][447]`) does. A profile on every arriving
  notification runs the task that writes the row; a second profile, on the new event
  `notification_removed`, marks the row opened or dismissed. What is left out — permanent
  notifications, group summaries, hidden apps and channels — and the days kept, the monitor and the
  font of the icon's number are settings of the project's 01 task, `%Rireki_*`. The rule for a
  notification posted again while it is still in the panel is a task of its own.
- **The arrival event says more:** `%NOTIF_ALERTED`, `%NOTIF_UPDATE`, `%NOTIF_SUMMARY`,
  `%NOTIF_SERVICE`, `%NOTIF_TIME`, `%NOTIF_APP`; the removal event carries `%NOTIF_REASON`
  (`opened` / `dismissed`), `%NOTIF_KEY`, `%NOTIF_PACKAGE`, `%NOTIF_CHANNEL`.
- **Six actions for the history:** `notify.history.find`, `.record`, `.update`, `.mark`, `.clear`
  and `.config`.
- **The settings page of the history is gone from the UI settings.** Its place is taken by a form a
  task shows; the gear of the window and its “hide this app / channel” run tasks of the project.
  The old settings are moved into the 01 task by a task that is run once.
- **The form dialog (`dialog.form`) has four more kinds of field:** a switch, a slider with a unit
  (`{n} days`), a font — with “Add font…” as the last entry of its picker — and an action pill,
  which closes the form and tells the task which pill it was (`%<prefix>_action`). A field may
  carry a description.
- **A guide is named with its project's base number:** 「通知履歴 -- [06][447][000]」,
  「健康 -- [727][000]」. The app pins and finds it as before, follows a renamed project, and the
  Czech export keeps its shipped name. The guides of eighteen projects were renamed; a project
  without a number keeps the plain `[000]`.

## 1.3.0+005 — 2026-12-21

### 白い熊 自由作業盤

- **A notification history.** Every arriving notification is recorded — the app, its channel, the
  title, the text and the time — so that one can see what just sounded. Permanent notifications,
  the app's own, group summaries and mere progress updates are left out; a notification of an app
  marked protected is kept without its text. A notification that was allowed to sound or vibrate
  carries 鳴: the verdict of the system's own rules (importance, channel, alert-once, group alert
  behaviour, do not disturb, the ringer mode), not a measurement of the speaker. Room 41 → 42,
  table `notification_history`.
- **The window** (`NotificationHistoryActivity`, also the action
  `shiroikuma.jiyusagyoban.action.NOTIFICATION_HISTORY`): the arrivals newest first as cards in
  their app's colour — the colour 通知明滅 holds for the app, else the main hue of its icon — with
  the icon, the app, 鳴, the time, the title, the text and where the notification is now (in the
  panel, opened, dismissed). Day headings, a dashed line under what arrived since the last look,
  filter pills with counts (all, sounded, each app), a search field. A tap does what a tap on the
  notification did; a long press dismisses it from the panel, hides its app or its channel from
  the history, opens the app's notification settings or deletes the entry. An empty history shows
  the Ensō.
- **The notifications monitor.** A permanent, silent notification with a layout of its own: the
  Ensō, and one row per arrival — the app's icon, the time, the app's name in its colour, the text
  and 鳴. Folded it shows the latest arrival, unfolded the last five. It is rewritten only when
  what it shows has changed.
- **A count for a launcher.** The read-only provider `shiroikuma.jiyusagyoban.notificationcount`
  gives the number of arrivals since the window was last opened (`…/count`: the number, its kanji
  form, the time) and a 768 × 768 picture for it (`…/icon`): the Ensō alone at zero, the kanji
  number over the dimmed Ensō otherwise, 百 from 100 on. 白い熊 雷起動盤 14.4.0 shows it as an item
  on the desktop. The number's font is chosen in the settings; no font ships with the app.
  Contract: `docs/notification-history.md`, `docs/EXTERNAL_INTENTS.md`.
- **The action `notify.history`** opens the window from a task.
- **Settings** in a section “Notification history” of the UI settings: open the history, record
  arriving notifications, the notifications monitor, the days kept (30), the font of the icon's
  number with a font import of its own, the hidden apps and channels, delete the whole history.
  The gear in the window opens that section.
- **Backup.** The history and its settings are a category of the backup ZIP.
- **The UI settings page: a pill and its heading carry one name**, and both follow the app's
  language. All 37 sections were checked and renamed where the two differed (“Marks” and “Check
  boxes and radio buttons” are now “Check boxes”; “Fonts” and “Typography” are now “App font”),
  and Japanese names no longer stand in the English page. A test holds the rule.
- The rows of the section “App font” say what each one changes.
- Japanese and Czech for every new and reworded text.
- Seven tests of the storage module, which still expected upstream's new file names and paths
  where the fork keeps the stored ones, are corrected; the module's 53 tests pass.

In the workspace: the task 「通知履歴」 in the project 通知明滅 opens the window, and the project's
guide describes the history, the monitor and the icon on the desktop.

## 1.2.0+000 — 2026-12-21

### 白い熊 自由作業盤

- **A dialog a task can act in.** In a formatted `dialog.text`, `{act:ICON|COLOUR|VALUE}` draws an
  icon in an outlined circle and `{act:ICON|COLOUR|VALUE|LABEL}` an outlined pill with a label. A
  tap closes the dialog and puts VALUE into the variable named by the new argument `action_var`;
  the task does what was tapped and shows the text again. `store` then reads “action”. Without
  `action_var` the icons are inert. Icons and pills are never filled, as everywhere in the app.
- **Coloured boxes.** `::: {color:COLOUR} title` draws the box's frame and its title in that
  colour, the title one size larger — a card with a name. A box title may now carry a badge.
- **A line at the right end.** `{end}` at the start of a line of a formatted text puts the line at
  the right — the place for a row of action icons.
- **Eleven more icons** for formatted texts and action icons: `edit`, `wifi`, `wifi_off`, `list`,
  `close`, `palette`, `place`, `refresh`, `expand`, `collapse`, `cart`.
- A bullet that carries an action icon stands at the icon's mid-height.
- **`dialog.form`: a field of several pills** (1.1.2+004). The field type `multi` shows its
  options as pills of which any number can be on; the value is the chosen ones joined by
  `separator` (a comma unless given), in the options' order. Options come as for `choice`, from a
  list or from an array.
- Japanese and Czech for the new texts of the action editor.
- `docs/project-guides-format.md` describes the new markup; a screenshot preview renders a dialog
  built with it.

Built on these, in the workspace: the project GNU Emacs — Org capture and lists in 白い熊 GNU Emacs
from a task, a quick capture that names several shops at once, shops recognised by their Wi-Fi
with a notification and an edge light on arrival, and 「店 ⇨ 管理」, the shop dialog with its
action icons.

## 1.1.2+003 — 2026-12-19

### 白い熊 自由作業盤

- **“PC へ送る”: the figures stand still and only the files scroll.** With seven files the card in
  flight used to scroll the ring, the amount, the speed graph, the four tiles and the route line
  out of sight. They now stay above the list (1.1.2+002). Only where the screen is too low for the
  information and two cards — the folded screen turned on its side — does everything scroll as one.
- **The list follows the transfer.** It moves to the first file that is not through yet, so the
  finished ones leave upwards and the ones to come show under it. Before, it moved only to a file
  it had seen in flight, and small files are through between two progress reports.
- **The unfolded screen holds four cards where one fitted.** The ring stands at the left, the
  amount and the graph beside it, the tiles two by two at the right, instead of everything stacked
  under a ring in the middle.
- The line with the number of files under the title is gone when several files are sent — the
  figure beside the ring says the same. A single file still shows its name there.
- A file name in a card takes one line and is cut in the middle, so the beginning and the
  extension stay readable.

## 1.1.2+001 — 2026-12-17

### 白い熊 自由作業盤

- **言語島: only words written in kanji alone are sent to 辞書 to be cut.** 1.1.2+000 also joined a
  word with kana in it to its neighbours, so 破綻懸念先 + に対して came back as 破綻 · 懸念 · 先に · 対して
  and 割り引いて as 割り引 · いて. The 12 sentences cut that way are found on the first start and sent
  back to Claude for a fresh split at the next 「訳して音声を作る」 — their text, audio and own readings
  stay.
- **The examples on a term's page underline your other terms**, a phrase of several words in one
  line; the term of the page itself stays bold.
- **Every word of those examples is a tap**: your own term opens your entry, any other word opens
  白い熊の辞書 (Back there returns to the entry); a long press offers to file the word, as in the
  player.
- The 日本語 guide (English and Japanese) describes both.

## 1.1.2+000 — 2026-12-17

### 白い熊 自由作業盤

- **言語島: the word split is checked against your vocabulary and 白い熊の辞書.** Claude kept
  compounds such as 破綻懸念先 or 所管先与信枠総額 whole, so a tap sent 辞書 a word it had no entry for.
  Each run of kanji words is now sent to 辞書's new lookup method `segment` (辞書 1.9.1 and later)
  together with your filed terms: your terms stay whole first, wherever one stands; the rest is cut
  into the longest words 辞書 holds — 破綻 · 懸念 · 先 — each with its own furigana, reading taken
  from the whole word's (先 = さき, not せん), and its own tap. A word 辞書 does not know stays as it is.
- The check runs after every translation and re-split, and by itself when a 言語島 window opens and
  辞書 or your terms have changed since — which is how the existing islands were checked. Sentences
  whose words you split by hand, and words with a reading of your own, are never sent. With an older
  辞書 nothing changes.
- **Your terms are underlined in the player**, a phrase of several words in one line, two phrases
  side by side kept apart.
- **“Longer in 辞書” under a term's entry**: where your term won the split over a longer word 辞書
  holds (filed 融資 inside 融資管理部 → 融資管理), those words as pills that open 辞書 on them.
- Japanese and Czech for the new texts; the 日本語 guide (English and Japanese) describes the check
  and the underline.

## 1.1.1+001 — 2026-12-15

### 白い熊 自由作業盤

- **The Run Log's filters can be rearranged and pinned.** Held and carried, a chip in the
  fold-under moves within its line, the others making room under the finger; the lines themselves
  move by their names. Carried up into the filter row, a filter is pinned there and stays in view
  while nothing is on; carried back down, it is unpinned. Held and let go, a chip says what it does.
  “All” and “Any task” stay first. Order and pins are kept per screen and travel in the UI export.
- **UI page → Maintenance → “Reset filter order”** puts every screen's filters back in their
  built-in order and takes the pins out.
- **UI page → Filters** now also holds the head's measures: the frames of a filter that is on and
  off, the strength of the glow, the heights of the share bar and of its chosen segment, the
  brightness of the segments not chosen, the size of the badge, the height of a chip.

## 1.1.1+000 — 2026-12-15

### 白い熊 自由作業盤

- **The Run Log has the black-yellow filter head.** At the top of the screen: the search field with
  the count (“1 / 100”) and a small ✕ that clears every filter; under it the share bar of the
  outcomes — succeeded, failed, skipped, held, cancelled, interrupted, each as wide as its share and
  in its own colour; a tap on a segment shows only those runs, held it shows the name and count;
  then the filter row with what is on as tokens, and the fold button with the number of filters
  that are on. Unfolded, in place above the runs: “State” with counts and “Task”, one line each or
  all chips at once, and “Clear”. Open state and size are remembered. The card “Find runs” is gone.
  Held and cancelled runs, before only under “All”, can now be filtered too.
- **UI page → Filters**: a new section with the colours of the filter head and of the six run
  states.
- **A dialog left behind the launcher can be found again.** A task's dialog lives in a window that
  is not in the recent apps, so after the Home gesture nothing led back to it, while its task went
  on waiting and a second run of it was refused. Now a hidden dialog posts “A dialog is waiting for
  your answer — 「<task>」 waits”; a tap brings it back. Running the same task again brings it
  forward too. (Stopping a running task was already possible: Monitor → “Live now”, ✕.)
- **The almanac alert tells the truth about the schedule.** GSSC publishes the Galileo almanac on
  Tuesdays and Fridays, not daily — measured over six weeks of its files. Three or four days old is
  the ordinary gap and no longer raises the alert; it comes only when a publication that was due is
  missing (GPS: older than a day), or when the distance check finds the almanac far off. The alert
  and its notification name the schedule and the date the next one is expected. GLONASS, published
  irregularly, is judged by distance only.
- **The almanac search lasts until the end of the publication after the next one** (at most a
  week), not 24 hours — a skipped publication, as in November, outlasted it.

## 1.1.0+004 — 2026-12-15

### 白い熊 自由作業盤

- **The satellite windows follow a change of the app's language.** Their texts — the alert, the
  phase, the detail, the clocks, the almanac line — are written when something happens, in the
  language the app has then; after a switch to English the English page went on showing the
  Japanese alert of the last build. Every such text is now remembered in all three languages, and a
  change of the app's language (or an engine start after one) rewrites the panels' variables in
  the new one. A variable that something matches keeps its English word for word; only its shown
  twin changes.
- **The satellite notifications speak the app's language**, no longer the language of the 健康
  windows (“`%Huawei_Language`”), so window and notification never disagree. The notification that
  is up is written again, quietly, when the language changes.
- **New diagnostic: “Main thread stalls”** (UI page → Diagnostics, off by default). When the main
  thread stands still for 4 seconds, the record gets its stack and the screen in front, every
  10 seconds while it lasts, and the whole length when it moves again — the cause of an “isn't
  responding” dialog, which EMUI keeps nowhere. File: “`diag/jiyusagyoban-stalls_<day>.txt`”.

## 1.1.0+003 — 2026-12-14

### 白い熊 自由作業盤

- **A running almanac search survives an app update and a reboot.** An update takes every
  notification of the app down, and a reboot takes the alarm as well: the search went on claiming
  to run, with its stop button gone or with nothing left that would check again. Found when the
  update to 1.1.0+002 removed the notification of a search started two hours earlier. A started
  search now remembers what it searches for, its limit and the task to run; when the engine starts
  it gets its alarm and its notification back.
- The restored search keeps the limit it was given — it is not started afresh — and the
  notification is posted only when none of the satellite notifications is up, so a restart of the
  engine does not ring again.
- Stopping the search, an almanac arriving and giving up each forget it. A test holds all of this.

## 1.1.0+002 — 2026-12-14

### 白い熊 自由作業盤

- **The notification “the set was built on a stale almanac” can act.** It told the reader to press
  「概略暦を探し続ける」 “on the panel” — a button in the satellite window, which is closed by the
  time anyone reads a notification, and the notification itself did nothing when pressed. It now
  carries that button: it starts the same background search (the publisher is checked every
  30 minutes, for up to 24 hours) and the notification is replaced by the “searching” one with its
  stop button.
- A second button, “Dismiss”, puts the notification away without starting anything — it is
  ongoing and had no other way out.
- A tap on the notification opens the satellite window (「衛星予測（Huawei） -- [727]」, found
  through the task-name aliases in an exported project).
- The text says what the button below does, in English, Japanese and Czech; no language sends the
  reader to another window any more.
- A test holds the two buttons, the tap, the wording and the two new intent actions of the
  almanac watch's receiver.
- Workspace, not the app: the guide 「健康 -- [000]」 names the notification's buttons in its three
  languages.

## 1.1.0+001 — 2026-12-14

### 白い熊 自由作業盤

- **A single press of volume-down works again after the app was restarted.** The profile
  「物理鍵 音量下単」 holds two inverted conditions — not recording, not in 言語島 walk capture.
  Neither value existed until the first recording and the first capture after a start, and a
  condition on a value that was never read counts as unknown, which keeps its inverted form off
  as well. So after every restart the volume-down single press ran nothing — no volume panel, no
  per-app key, no muting of the Hik-Connect doorbell — while volume-up, which has no such
  condition, worked. Found on a doorbell ring that only volume-up could mute. The app now knows
  from its first moment that it is neither recording nor capturing (`recording=false`,
  `gengoshima_capture=false`); both end with the process, so that is always true at a start.
- Any other profile with an inverted `recording` or `gengoshima_capture` condition is repaired by
  the same change.
- A test holds it: a fresh process already reads both values.
- Workspace, not the app: the doorbell mute in 物理鍵 no longer writes its probe line to
  `diag/hik-vibration.txt`; the guide 「物理鍵 -- [000]」 lost the matching hint in both languages.

### Upstream RuleDeck

Nothing new: upstream has been private since 2026-11-27. The fork stands on its last public
commit, `734d4dbe`, which `master` keeps.

## 1.1.0+000 — 2026-12-14

### 白い熊 自由作業盤

- **The fork has a version of its own.** From this build the name is three numbers of ours and
  the build counter — `1.1.0+000` — in place of the upstream commit the fork was rebased on
  (`1.0.0+2026-11-26.20-07.g734d4dbe+093` was the last of those). Upstream took its repository
  private on 2026-11-27 and has not come back, so that pin had stood still since and said nothing
  any more.
- `1.1.0`, not `1.0.0`: the app has long left upstream's 1.0.0 behind, and the new names sort
  after every earlier one.
- The version code goes on as before (this build: 1000094), so the build installs over
  `…g734d4dbe+093` like any other update.
- Nothing else is changed: the app is the one of `…g734d4dbe+093`.
- For the build: `gradle.properties` has `OWN_VERSION`; emptying it brings the pinned name back,
  should upstream return. Which number a build raises — the counter alone, or the third, second
  or first number — is decided before each build.

### Upstream RuleDeck

Nothing new, and nothing expected: upstream has been private since 2026-11-27. The fork stands on
its last public commit, `734d4dbe` (“record the v1.0.0 release tag”, 2026-11-26), which `master`
keeps.

## 1.0.0+2026-11-26.20-07.g734d4dbe+093 — 2026-12-14

### 白い熊 自由作業盤

- **The transfer dialog is drawn, not written.** The window that 「端末へ送る」 shows while files
  travel was four lines of yellow figures and two thin bars. It now has:
  - a **ring** for the share that is through, with the percentage in large digits inside it, a
    glowing arc and a bright head, and the amount beneath;
  - a **speed graph** of the last minute and a half, with the average across it as a dashed line;
  - four **tiles with icons**: speed, time left, time gone, start;
  - a **route strip**: the phone at one end, the PC at the other, the way named in the middle —
    a Wi-Fi sign for the short way, a shield for the hub — and dots that travel along it while
    bytes move and stand still when none have come for four seconds;
  - a **card per file**, with a sheet that carries the file's extension, and the mark of its
    state at the right.
- **States have colours, and never colours alone.** Done is green with a tick, failed is red with
  a warning triangle, waiting is amber and dim with a dashed clock, and the file in flight has a
  thick yellow frame, a ring that fills, and its own bar — dim to bright, with a sheen running
  over it.
- **The dialog ends under the last file.** It used to be nearly as high as the screen whatever it
  held, so three files left the lower half empty. It is now as high as its content; what does not
  fit scrolls as one, and the percentage then appears beside the title.
- **A narrow screen gets a compact head**: the ring at the left, the amount and the graph beside
  it, the tiles two by two — so that the cards begin on the first screen of the folded phone.
- **A finished state.** A transfer that has gone through turns the dialog into a green tick with
  how many files, how much and in what time, for two seconds or until a tap.
- **Files that did not arrive are marked in red.** When the long way has failed too,
  「端末へ送る」 compares each file's size with what reached the PC and reports the short ones.
  A failure on the short way still sends everything again through the hub first.
- New arguments of the actions: `route` on “Transfer Dialog — Show” and “— Update” (three words:
  from, way, to — `phone direct pc`), and `file_failed` on “— Update”. Translated into Japanese
  and Czech with every new word of the dialog.
- Nothing in the dialog blurs; gradients are made once per size, and what moves is redrawn about
  thirty times a second.
- Four screenshot previews render the real panel (unfolded, folded, one file through the hub,
  finished), because the phone's screen cannot be read from the PC.
- The guide 「隧道 -- [000]」 describes the dialog and the red files, in English and Japanese.

### Upstream RuleDeck

Nothing new: upstream has been private since 2026-11-27, and the base is still `734d4dbe`.

## 1.0.0+2026-11-26.20-07.g734d4dbe+092 — 2026-12-13

### 白い熊 自由作業盤

- **How hot the phone must be for the charging flame to rest is a setting.** 電池線 has
  `%Denchi_Netsu` in 「電池線の設定 -- [126][01]」: the thermal status from which the flame is not
  drawn and the line is plain red — 1 light, 2 moderate, 3 severe, 4 critical, 0 never. It is 3
  where nothing is set. Build +089 rested the flame from status 1, and the Mate XT reports 2 at
  a casing temperature of 37 °C, which is every ordinary charge: the flame was hardly ever seen.
  The scene 「電池線」 passes the setting to the line as `hotStatus`.
- **The flame's paints and its two glows are made once**, not anew for every frame.
- The frame rate stays at about 20 a second. 15 a second (build +091) measured no cheaper and was
  given up.
- Measured on the charger: the app takes about 29 % of a processor core with the flame running,
  against 50–60 % before +089, and 5–8 % on its main thread while the flame rests.
- The guide 「電池線 -- [000]」 names the setting, in English and Japanese.

### Upstream RuleDeck

Nothing new: upstream has been private since 2026-11-27, and the base is still `734d4dbe`.

## 1.0.0+2026-11-26.20-07.g734d4dbe+089 — 2026-12-13

### 白い熊 自由作業盤

- **The charging flame of 電池線 no longer keeps the phone busy.** It drew a new frame at every
  screen refresh for as long as the phone was on the charger with the screen on — half a processor
  core in the app, and a compositor that never came to rest. It now draws about 20 frames a second
  (24 on a 120 Hz screen) from one clock of its own, and nothing is scheduled between two frames.
- **A warm phone gets a red line in place of the flame.** While the phone reports thermal
  throttling, the flame is not drawn at all and the line is plain red, so it still says that the
  phone is charging. The flame returns two minutes after the phone has cooled.
- **No flame at 100 %, decided by the line itself.** The update task already switched the flame
  off at a full battery; the line now also does so by its own value, between two updates.
- The guide 「電池線 -- [000]」 explains the red line, in English and Japanese.

### Upstream RuleDeck

Nothing new: upstream has been private since 2026-11-27, and the base is still `734d4dbe`.

## 1.0.0+2026-11-26.20-07.g734d4dbe+088 — 2026-12-12

### 白い熊 自由作業盤

- **A project can be exported in another language.** On the Projects screen the export icon of a
  project that has a recipe (a project variable `Export_<language>`) offers “Export in another
  language…”: the project is written under other names, with the texts of that language and
  without this phone's private values, into the directory chosen there — the last one is offered.
  A note for the receiving phone is written beside it. The export stops, and writes nothing, when
  an item has no name in the recipe, when a task calls one that is left out, or when a private
  value, a Bluetooth address or a path of this phone's own storage would be in the result. The
  action “Export project” takes `language` and does the same from a task. 健康 has its first
  recipe: Czech, as „Zdraví“. Details: `docs/project-export.md`.
- **An import can keep a setting.** A “Set variable” step marked `keep_on_import` keeps the value
  of the step it replaces, so an updated project does not overwrite what was entered on the
  receiving phone. The import says how many settings were kept.
- **An import corrects a project's description.** A bundle that brings a description for a project
  that exists replaces the old one; a blank one changes nothing.
- **健康's tasks are found under other names too.** The board, the sync dialog, the planned
  satellite rebuild and the “pairing lost” notification find their tasks through the variable
  `Huawei_TaskNames` when the Japanese name is not there — which is what a project exported under
  other names needs.
- **No watch address is built in any more.** A phone that never paired a watch says so and names
  the task to run; a phone that has one keeps it.
- **The directories of 健康 are chosen on the phone, never preset.** The new task 「保存先を選ぶ -- [727]」
  asks which one — workout files, the blood-pressure file, the library of watch faces, diagnostic
  files — and opens the directory picker; the choice is kept in `%Huawei_WalkDir`, `%Huawei_BpDir`,
  `%Huawei_FaceDir`, `%Huawei_DiagDir`. The diagnostic tasks (the watch probe, the sleep-file pull,
  the satellite records) write into the last of these instead of a fixed directory.
  None has a default. A workout's track (GPX) and heart-rate file, and the blood-pressure file,
  are written into the chosen directory, which the first save creates; when none was chosen the
  window says so and names the task. The face library and the face on the board's card are empty
  until a library is chosen. The settings task no longer sets a directory, and the windows open
  without one in their step. The one-time move of the old workout archive renames it where it
  stands. No path of one phone's own storage is left in the health code, and a test keeps it so.
- **The satellite panels follow a Czech app**, like the health windows.
- **白い熊 時間 may open 起動マネージャー at itself** through the automation door: one task, with
  itself as the target, and nothing else — no export, no restore, no other task.
- **A widget template can show the values of 白い熊 時間.** A template that names a variable
  `%JIKAN_…` gets it from 時間's read-only values at every render, like the clock's `%DT_…`:
  the key `time_ja` is `%JIKAN_TIME_JA`, `world_1_time` is `%JIKAN_WORLD_1_TIME`,
  `alarm_next` is `%JIKAN_ALARM_NEXT`. When 時間 is not installed, does not know the key or
  does not answer within a second and a half, the variable comes out empty. Only widget
  templates read them; tasks and scenes do not.

## 1.0.0+2026-11-26.20-07.g734d4dbe+082 — 2026-12-11

Built on upstream `734d4dbe` — **1.0.0**, as `+071`. The database stays at version 41. Version
code 1000082. Builds `+079` to `+081` were the steps towards this one and were not released.

### 白い熊 自由作業盤

- **A text of a task can have a Japanese and a Czech variant.** Any argument of any action may be
  given again under its name with `_ja` or `_cs` appended — `text_ja` beside `text`, `title_ja`
  beside `title`, `value_ja` beside the value of “Set variable”. When the app's language is that
  one, the variant is used in place of the main text; in every other language nothing changes.
  The choice is made before variables are filled in, so a variant may use `%variables` like the
  main text. The action editor shows a stored variant under its field (“Text — 日本語”), and a
  pill, “Texts in other languages”, reveals the empty ones; a variant left blank is not saved.
  A rename of a task is followed into the variants. The two fields “Text in Czech” and “OK label
  in Czech” of “Text dialog” are replaced by this: a dialog that used them keeps working.
- **Scene elements take the same variants.** The text of a Text element, the label of a Button
  or a Slider and the page of a Web element may have a `_ja` or `_cs` twin, chosen by the app's
  language. The element editor shows and edits them for texts and labels.
- **The fork's own screens are Japanese and Czech throughout.** About 520 places that were
  English in every language now follow the app's language: the 言語島 screens, the
  text-recognition window, the article reader, the backup panel, notifications, the rows of the
  run log, and the lint messages.
- **English shows English only.** 97 texts, most of them in 言語島, were written with a Japanese
  and an English half in one string (“取り込む / Import”), so the English app showed both. Each
  is plain English now, with its Japanese and Czech in the tables.
- **The satellite reminder speaks one language.** The notification about the watch's forecast
  running out — its titles, its texts, “Close”, “Stop searching”, the time left — was bilingual
  by hand. It now follows the language of the 「健康」 windows, Czech included, and so do
  `%HUAWEI_GnssBandLeft` and `%HUAWEI_GnssBandClaims`.
- **What the app writes into the satellite panels follows the app's language.** Phases, details,
  durations and the almanac line are Japanese when the app is Japanese and English otherwise.
  The alert, the failure reason and the result line, which tasks and the page compare, keep
  their English text and gain a display copy beside it: `%HUAWEI_PgnssAlertShown`,
  `%HUAWEI_PgnssFailedShown`, `%HUAWEI_PgnssResultShown`, `%HUAWEI_GnssSummaryShown`. Logs stay
  English.
- **Titles in 「健康」 that mixed languages are clean.** Four sleep titles and several notes had a
  Japanese word in their English and Czech text (“実睡眠 — Time asleep”); each language now
  reads in itself. A test keeps Japanese out of the English and Czech texts of the health
  windows, proper names apart.
- **New action “WiFi bands supported”** (`wifi.bands`). It asks Android which Wi-Fi bands and
  standards this firmware uses and writes true, false or unknown into `%wifi_24`, `%wifi_5`,
  `%wifi_6`, `%wifi_60`, `%wifi_ax` and `%wifi_be`. False means that the firmware never uses that
  band, whatever the chip can do. It needs no permission and changes nothing.
- **“Info” in a form dialog is translated.** The description of the information icon was a bare
  English word for screen readers.

## 1.0.0+2026-11-26.20-07.g734d4dbe+078 — 2026-12-11

Built on upstream `734d4dbe` — **1.0.0**, as `+071`. The database stays at version 41. Version
code 1000078. Builds `+072` to `+077` were the steps towards this one and were not released.

### 白い熊 自由作業盤

- **The whole app in Czech.** Czech joins Japanese as a full translation: upstream's string
  resources, the fork's own text tables, the whole action catalogue, and every text of the 「健康」
  windows. Czech is in the app's language picker, with its flag. The test that guards the
  Japanese translation now runs once per language, so a string missing either one fails the
  build. A directory is „adresář“.
- **“Text dialog” can hold a Czech text beside the main one.** Two new fields, “Text in Czech” and
  “OK label in Czech”, are shown instead of the text and the button label when the app's language
  is Czech; left blank, the dialog behaves as before. A project's guide task can so carry both
  languages in one dialog. A task named as 「name」 runs on a tap in either text, and a rename of a
  task or a project is followed in both.
- **The 「健康」 windows follow the app's language for Czech.** While the app is in Czech every
  health window opens in Czech. In any other language they keep their own setting, English or
  Japanese, as before.
- **In Japanese, 「健康」 is Japanese throughout.** Texts that stayed English whatever the setting
  now follow it: the watch-face window's messages, the 白い熊 地図 messages on the walks page, the
  headings of a metric's information card, durations (「1時間5分」 instead of “1 h 5 min”), and the
  sync's progress lines, final summary and failure reasons. The weekdays in the walks list and
  the workout calendar and the date on the sleep card follow the language as well; they used to
  be Japanese in every language. What a task can read — `%HUAWEI_Summary`, action results — and
  the logs stay English.
- **The Hume band is retired.** It is no longer used. Removed: the actions “Sync Band”
  (`band.sync`), “Find Band” (`band.scan`), “Show Band Charts” (`band.charts`) with the report
  window and its language pill, and “Compare the two bands” (`band.compare`), together with the
  Bluetooth engine behind them. **The recorded Hume data is kept** — its tables and settings stay in the app and
  in the backup, and the old nights still appear, marked as the Hume band's. Everything the
  Huawei windows share stays: day notes, the recovery and rehab logs, and “Mark Training
  Session”, which loses only its `pick` mode (it opened the Hume chart).
- **A backup from before the retirement still restores.** A bundle that contains an action this
  build does not know is refused whole. The four retired actions are excepted: such a bundle
  imports with a warning, and the step fails with “unknown action” if it is ever run.
- **The information texts of the Huawei metrics no longer compare with the Hume band.** Steps,
  heart rate, resting heart rate and the raw units say what holds for the watch alone.
- **The action editor stays above the keyboard.** The editor fills the page, and the keyboard
  used to slide over its lower half, so a text box down there could not be seen while typing.
  The editor now shrinks to the space above the keyboard and keeps the cursor in view.
- Four Huawei pages — 運動と回復, the night-score weights, 機能訓練 and the workout calendar — no
  longer show a 「日本語／英語」 pill in their header. It did nothing there.
- Every new text is translated into Japanese and Czech.

### Upstream RuleDeck

Nothing new: upstream has been private since 2026-11-27, and the base stays at `734d4dbe`.

## 1.0.0+2026-11-26.20-07.g734d4dbe+071 — 2026-12-10

Built on upstream `734d4dbe` — **1.0.0**, as `+068`. The database stays at version 41. Version
code 1000071. Builds `+069` and `+070` were the steps towards this one and were not released.

### 白い熊 自由作業盤

- **Every project can carry a guide, and its task sits on top.** A task whose name ends in
  “`-- [000]`” — by convention “`<project> -- [000]`” — is listed above every group of its
  project's task list, wherever its position would otherwise put it. It is meant for one full-size
  “Text dialog” in formatted text that says what to run in which situation, which settings exist,
  what runs by itself and what to do when something goes wrong.
- **A formatted text remembers which sections were left open.** `{fold}` alone on a line already
  made the `##` sections of a formatted text fold. Written `{fold:name}`, the dialog also
  remembers under that name which sections were open when it closed, and opens them again the
  next time.
- **A task named in a formatted text runs on a tap.** “Text dialog” has a new field, “Run tasks
  from the text”, which takes a project's name. Every task of that project written as
  「task name」 in the body — and every task whose name is unique in the whole workspace — is then
  drawn as a link. A tap asks “Run this task?”; on “Run” the task runs, and whatever it shows
  opens above the dialog, which stays where it was: same place, same sections open. Names of
  profiles and scenes, headings and text in `code` are never links.
- **A rename is followed by everything that names the task.** Renaming a task — in the list or in
  the editor — used to change the task's own name and nothing else: every step that ran it by
  name, every notification that named it as its tap task and every scene gesture kept the old
  name and stopped working. Now they follow: action fields that hold a task's name (`task` and
  every field ending in `_task`), scene gestures, and 「name」 in every dialog that has “Run tasks
  from the text” set. After a rename from the list the message says how many places now use the
  new name. A reference is left alone where another task still carries the old name, because it
  may mean that one. Task names inside free text — a flash, a variable's value — are not touched.
- **A project rename carries its guide along.** The task “`<project> -- [000]`”, the title and the
  “Run tasks from the text” field of its dialog, and the name its open sections are remembered
  under all take the project's new name.
- **New action “Find Huawei watches”.** It searches for about twelve seconds and lists the Huawei
  watches and bands near the phone, each with the Bluetooth address “Pair Huawei watch” needs —
  one line per device: address, name, and whether it is already paired with this phone. Only a
  watch on its pairing screen is found (a new one, or one released through its own Settings →
  Disconnect); watches paired with this phone are added from the system's list. A device the
  search reports as Bluetooth LE only is left out, because a Watch D3 refuses the pairing on that
  address. It changes nothing on the phone or on a watch. Until now a watch's address had to be
  known beforehand, which made a second watch impossible to set up.
- Every new text is translated into Japanese.

### Upstream RuleDeck

Nothing new: upstream has been private since 2026-11-27, and the base stays at `734d4dbe`.

## 1.0.0+2026-11-26.20-07.g734d4dbe+068 — 2026-12-10

Built on upstream `734d4dbe` — **1.0.0**, as `+067`. The database stays at version 41. Version
code 1000068.

### 白い熊 自由作業盤

- **“Get Locale” and “Set Locale” read the phone's language, not the app's own.** Both actions
  took the current language from the app's own view of the system, and since the app has a
  language setting of its own (“App language”), that view puts the app's language first. With the
  app set to English, “Get Locale” answered `en` whatever language the phone was in: the task
  `言語切替` took its “to Japanese” branch every time and reported a switch to Japanese even when
  the phone was already in Japanese, and could not switch back to English. Both actions now ask
  the system's global configuration — the one “Set Locale” writes — so the toggle alternates, and
  “Set Locale”'s check for “already in that language” compares with the phone's real language.
  The tasks themselves are unchanged; nothing has to be imported again.

### Upstream RuleDeck

Nothing new: upstream has been private since 2026-11-27, and the base stays at `734d4dbe`.

## 1.0.0+2026-11-26.20-07.g734d4dbe+067 — 2026-12-09

Built on upstream `734d4dbe` — **1.0.0**, as `+065`. The database stays at version 41. Version
code 1000067. Build `+066` was the first attempt at the same fix and was not released.

### 白い熊 自由作業盤

- **The transfer dialog's pills fit a narrow screen.** On the folded screen “Continue in the
  background” took the whole row and “Cancel” was left with little more than its own padding: its
  label wrapped to a letter per line and the pill showed as a tall, empty oval. The two pills now
  stay in one row where both fit at their natural width, and stack at full width where they do
  not — “Continue in the background” on top, “Cancel” below, flush with it on both sides. The
  choice is made at every layout, so it follows an unfolded or turned screen and the change of
  label to “Cancelling…”.
- **A pill in the transfer dialog is always one line high.** A label too long for its pill ends in
  an ellipsis inside the pill; the pill itself is never wrapped and never cut off.

### Upstream RuleDeck

Nothing new: upstream has been private since 2026-11-27, and the base stays at `734d4dbe`.

## 1.0.0+2026-11-26.20-07.g734d4dbe+065 — 2026-12-09

Built on upstream `734d4dbe` — **1.0.0**, as `+063`. The database stays at version 41. Version
code 1000065. Build `+064` held the password page only and was not released.

### 白い熊 自由作業盤

- **The connection panel shows the password of a saved Wi-Fi network.** The page a long press on a
  saved network opens has a new pill, “Show password”: the password in large type, a “Copy” pill,
  and the QR code another device scans to join the network. It works for every saved network,
  whether its password was typed in the panel or in the system's own Wi-Fi page; an open network
  shows its code without a password, and a network without a password of its own (EAP) says so. A
  second tap, or leaving the page, hides it again, and the password is never written to the
  panel's record. Needs Shizuku, as connecting does. The QR code is drawn with ZXing's encoder
  (`com.google.zxing:core` 3.5.4, new dependency).
- **The connection panel's lists use the screen.** The list of networks or devices, and a
  network's own page, are as tall as what they hold — up to nine tenths of the screen — instead of
  stopping at a fixed height with room to spare; the panel is also wider where the screen is (up
  to 520 dp, from 400).

### Upstream RuleDeck

Nothing new: upstream has been private since 2026-11-27, and the base stays at `734d4dbe`.

## 1.0.0+2026-11-26.20-07.g734d4dbe+063 — 2026-12-08

Built on upstream `734d4dbe` — **1.0.0**, as `+061`. The database stays at version 41. The first
build whose version code is the plain `FORK_VERSION_CODE`: 1000063.

### 白い熊 自由作業盤

- **The transfer dialog fills the screen and can run in the background.** It is nearly as large as
  the screen and lists every file with its full name, its own amount, percentage and bar, and
  whether it is done or waiting; under the overall bar it shows how many files are through, the
  time gone, the average speed and when the transfer began. “Continue in the background” takes it
  away and leaves a notification with the same bar and figures; a tap on the notification brings the
  dialog back exactly as far as the transfer has got. The transfer itself never notices either step.
  With notifications switched off for the app, the dialog stays rather than vanish for good.
- **Versioning follows the shared fork rules.** The version code is a plain number,
  `FORK_VERSION_CODE` in `gradle.properties`, one higher with every build and never reset; it is no
  longer worked out from upstream's code and the counter. The counter `+NNN` therefore starts again
  at `+000` whenever the base moves to a new upstream commit. `buildFork` refuses to overwrite an APK
  that exists already.
- **This file is the fork's own changelog**; upstream's `CHANGELOG.md` is upstream's text again.
- **“Send to PC” no longer flashes its progress questions.** Every 1.5 s the task asked the PC how
  much had arrived, and each answer (“|544607|544607,0,0,0,0”) was flashed at the bottom of the
  screen; every shell step of the task is quiet now (task bundle `okuru-progress_2026-12-08_01-24-26.json`).
- **Under the hood:** the repository's own Claude skills are retired — the workspace-mirror and
  literate-bundles notes became `docs/workspace-mirror.md` and `docs/literate-bundles.md`; sync, commit
  and release follow the shared fork rules. `.claude/settings.json` is no longer tracked.

### Upstream RuleDeck

Nothing new: upstream has been private since 2026-11-27, and the base stays at `734d4dbe`.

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
