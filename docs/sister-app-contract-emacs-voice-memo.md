# Contract — the voice memo in 受信箱: 自由作業盤 ⇄ Emacs init ⇄ 白い熊 MPV 拡張

**Draft of 2026-12-22**, put together by the 自由作業盤 chat from the answers of the Emacs.el, Emacs
and MPV Kakuchō chats. Not approved by 白い熊 yet; nobody builds from it before that. Part of the
project 音声覚書 (plan: `~/.claude/plans/butsuriken-voice-memo-plan.md`).

白い熊 自由作業盤 files a recorded memo as an entry in 受信箱, in the background. kxkb’s
transcription is added under it a moment later; a corrected text from 白い熊 MPV 拡張 replaces it.
The entry plays the recording in MPV 拡張 and deletes it, both by links.

## 1. The protocol `shiroikuma-voice-memo`

Sent as the background capture is: `VIEW` of an `org-protocol://` link to `shiroikuma.emacs` /
`org.gnu.emacs.EmacsOpenActivity`, boolean extra `shiroikuma.emacs.extra.BACKGROUND` = true, string
extra `token` when Emacs’s “Use authorization token?” is on. Links are delivered one at a time in
the order sent; a cold start of Emacs may take up to 120 s. Values are percent-encoded; a literal
`+` is sent as `%2B`.

### 1.1. `op=file`

`org-protocol://shiroikuma-voice-memo?op=file&audio=<path>&time=<epoch seconds>&reply=<digits>`

Files the entry under the heading 受信箱 of the todo file, saves, shows nothing. `audio` is the key
of the entry: stored verbatim, and every later call sends the identical string. `time` is the
moment of the recording (absent: now). An entry with that `audio` already there: nothing is added,
code `exists`.

### 1.2. `op=transcript`

`…?op=transcript&audio=<path>&state=uncorrected|corrected&text=<text>&reply=<digits>`

Finds the entry by `audio` and replaces its transcription sublevel, or adds one. A corrected text
replaces the uncorrected one, never stands beside it; an uncorrected text never overwrites a
corrected one (code `superseded`). The first words of the text are appended to the entry’s heading.
Body lines are indented by two spaces, so that no line can start a heading.

The entry is searched in the agenda files. One that 白い熊 refiled elsewhere, or whose property was
edited, gives `not-found`.

### 1.3. The reply

One broadcast `shiroikuma.emacs.action.VOICE_MEMO_RESULT` to `shiroikuma.jiyusagyoban`, sent by
Termux’s `am` as `CAPTURE_RESULT` is. String extras: `id` (the `reply` number), `op`, `audio`,
`status` (`ok` | `error`), and on an error `code` (`not-found`, `exists`, `superseded`, `no-audio`,
`no-text`, `error`) and `reason` (one line for a reader). Tasks branch on `code`, never on `reason`.

## 2. The entry

```
** TODO 音声覚書 2026-12-22 火 14:05 — koupit mléko …                :受信箱:音声覚書:
   :PROPERTIES:
   :VOICE_MEMO: /sdcard/tmp/memo_2026-12-22_14-05-31.wav
   :END:
  Entered on [2026-12-22 Tue 14:05]
  [[voicememo-play:/sdcard/tmp/memo_2026-12-22_14-05-31.wav][再生]]
*** 未修正の転写
  the text, as kxkb wrote it
*** 削除
  [[voicememo-delete:/sdcard/tmp/memo_2026-12-22_14-05-31.wav][削除]]
```

- `TODO` and the tag 受信箱, so that it shows in “受信箱 ⇨ 一覧”; the tag 音声覚書 lists the memos by
  themselves.
- The transcription sublevel is “未修正の転写”, and “転写” once corrected. The handler knows it by a
  property of its own (`VOICE_MEMO_TRANSCRIPT` = `uncorrected` | `corrected`), not by its title.
- The delete link has a last sublevel of its own, “削除” — as far from the play link as the entry
  allows, and it does not move when the transcription is replaced.

## 3. The play link — `voicememo-play:`

On the phone:

```
am start -n shiroikuma.mpvkakucho/app.marlboroadvance.mpvex.ui.player.PlayerActivity \
  -a android.intent.action.VIEW -d file://<path> -t audio/x-wav \
  --ez shiroikuma.mpvkakucho.extra.TRANSCRIPT_REPLY true
```

The extra is a yes / no only. `PlayerActivity` is exported, so the intent never names a task: on
“Save”, MPV 拡張 hands the corrected text to the one task fixed in
`sister-app-contract-run-task.md`, section 3.

On the PC: mpv, if the file is at that path; otherwise a message that the recording is on the phone.

**The two links are drawn as buttons** (白い熊, 2026-12-22; Emacs on Android has no glyph for ▶ or
✕, and the font is not to change): by link type, in the look of the toolbar row — 再生 with yellow
text and a yellow frame, 削除 with red text and a red frame. The descriptions are the plain words;
an entry filed earlier with “▶ 再生” / “✕ 録音と項目を削除” shows the same buttons.

## 4. The delete link — `voicememo-delete:`

Inside Emacs, all of it: a confirmation by
`(x-popup-dialog t (list "音声覚書を削除 — <date and time>" '("取消" . nil) (cons (propertize "削除" 'shiroikuma-destructive t) t)))`,
then the audio file is deleted (Emacs holds all-files access), the whole entry removed with its
sublevels, and the file saved. 取消 is the safe default: it is listed first, so that it carries the
thick frame of the main action, and 削除 — the unsafe choice — is never the preferred button and
never the one on the right (白い熊, 2026-12-22). The text property `shiroikuma-destructive` on a
label marks the button as destructive: 白い熊 GNU Emacs from build +004 draws it with a red frame
and red text, always thin; older builds and the PC ignore the property. Return values are unchanged.

The dialog is Emacs’s own, **restyled to the house look by the Emacs fork** (`EmacsDialog`, one
hook; every other Emacs dialog gets the look too). Until that build the same call shows upstream’s
look; the link works either way.

On the PC: `y-or-n-p`; with the file absent, the question is whether to remove the entry only.

Deleting does not tell kxkb: its copy of the audio and the utterance stay in the voice corpus.

## 5. Who does what

| | |
| --- | --- |
| 自由作業盤 | sends `op=file` when a memo is saved, `op=transcript` (uncorrected) when kxkb is done, `op=transcript` (corrected) when MPV 拡張 hands a text over; receives `VOICE_MEMO_RESULT` |
| Emacs init | the protocol, the entry, the two link types, the reply |
| Emacs fork | the restyle of `EmacsDialog` — nothing else |
| MPV 拡張 | reads `TRANSCRIPT_REPLY` |

## Since the init 7258535 (2026-12-22) — the heading, the section, `file=` and `heading=`

白い熊, 2026-12-22: a memo is not a TODO item, and its heading carries neither “音声覚書” nor the
date once it has a text. What is said above about the heading and about finding the memos by
their TODO state is replaced by this section; everything else stands.

- **The entry.** On `op=file`: `** 音声覚書  :受信箱:音声覚書:` — no TODO, no date — then the
  drawer, “Entered on”, the play link, and `*** 削除` with its link. The two tags are these
  whatever the section is called. On `op=transcript` the heading becomes the first words of the
  text, 40 characters at most, tags kept; a corrected text replaces the heading made from the
  uncorrected one; a heading changed by hand is left alone. A memo whose text never arrives keeps
  “音声覚書”.
- **Entries of the first form** (`TODO 音声覚書 <date> — <words>`) are rewritten once, by
  themselves, when their file is next filed to, transcribed into with `file=`, or listed by
  `heading=`.
- **`shiroikuma-voice-memo`, `op=file`:** `file=<absolute path of the Org file>` and
  `heading=<section>`, both percent-encoded UTF-8 and both optional. Absent: Emacs's
  `org-default-notes-file` and 受信箱. A section that is not in the file is made at its end as a
  top-level heading; a file that does not exist is created when its directory exists.
- **`shiroikuma-voice-memo`, `op=transcript`:** `file=` only (the same value). The entry is found
  by the recording's path, in that file first and then in the agenda files.
- **`shiroikuma-list`:** `heading=<section>` in place of `tag=`, and `file=<Org file>`. It shows
  the headings directly below the section's heading, TODO or not, without DONE ones and the
  “Archive” subtree, in the file itself. `tag=` is unchanged for the other lists.
  「受信箱 ⇨ 一覧」 sends `org-protocol://shiroikuma-list?heading=%E5%8F%97%E4%BF%A1%E7%AE%B1&keyboard=off&show=file&view=on`.
- **`shiroikuma-count`:** a match entry `heading:<section>` counts the entries of that section;
  ordinary match strings may stand beside it, joined by `¦` as before. `file=` applies to every
  entry of the call. A section that is not there counts 0.
- **Replies** are unchanged; a file that cannot be written comes back as code `error` with the
  reason. Play and delete need no `file=`.
- **In 自由作業盤:** the settings `%Om_OrgFile` (empty = absent) and `%Om_Section` (受信箱) of
  「音声覚書の設定 -- [20][877][01]」 are sent with every memo. 「受信箱 ⇨ 一覧」 belongs to the
  project GNU Emacs and always opens 受信箱 in Emacs's default file.
- **The file view** (finger view on): the drawers are not shown, 再生 stands on the “Entered on”
  line and 削除 on its heading line, both at the right edge and one text line high, 削除 in
  `#FF6A5E`; the path of the recording is shown on a line below “Entered on”. Display only.
- **Since the init 04b5c38** (2026-12-22): the tags of an entry are not shown in the finger view;
  削除 stands on the transcription heading (on the “*** 削除” heading of a memo without one), and
  the “*** 削除” sublevel itself is not shown; a rule of one pixel in `#FFFF00` closes each memo.
  Everything the view draws sits on a real line of the file — a drawn line without a position of
  its own stalled the finger scroll (found and repaired the same day).
