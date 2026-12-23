# Contract — the 受信箱 window: 自由作業盤 ⇄ Emacs init

**Draft of 2026-12-23**, by the 自由作業盤 chat. 白い熊 ordered the window on 2026-12-23: 受信箱 shown
in 自由作業盤's own interface, with play, edit and delete, every change made **through Emacs** —
started in the background when it is not running — so that the Org file is always as Emacs itself
would have written it.

自由作業盤 never reads or writes the Org file. It asks Emacs for the section, draws it, and sends
each change back as one call. Emacs answers every call with the section as it stands afterwards.

## 1. The protocol `shiroikuma-inbox`

Sent as the other background calls are: `VIEW` of an `org-protocol://` link to `shiroikuma.emacs` /
`org.gnu.emacs.EmacsOpenActivity`, boolean extra `shiroikuma.emacs.extra.BACKGROUND` = true, string
extra `token` when Emacs's “Use authorization token?” is on. Emacs shows nothing and does not come
to the front. Values are percent-encoded UTF-8; a literal `+` is sent as `%2B`.

Common to every `op`:

| parameter | |
| --- | --- |
| `reply=<digits>` | the number the answer carries |
| `out=<absolute path>` | where Emacs writes the section as JSON (section 2), after the op |
| `heading=<section>` | optional; absent: 受信箱 |
| `file=<absolute path of the Org file>` | optional; absent: `org-default-notes-file` |

### 1.1. `op=list`

`org-protocol://shiroikuma-inbox?op=list&out=<path>&reply=<digits>`

Writes the section to `out`. The entries are the ones 「受信箱 ⇨ 一覧」 shows: the headings directly
below the section's heading, TODO or not, without DONE ones and without the “Archive” subtree, in
the order of the file. Entries of the first memo form are rewritten first, as `shiroikuma-list`
does.

### 1.2. `op=edit`

`…?op=edit&key=<key>&title=<text>&text=<text>&out=<path>&reply=<digits>`

`key` is the entry's key from the last list. `title` and `text` are each optional; an absent one
is left alone, an empty one (`text=`) empties it.

- `title` replaces the heading's text. TODO keyword, priority and tags stay.
- `text` replaces the entry's text:
  - in a voice memo, the body of the transcription sublevel — exactly as `shiroikuma-voice-memo`
    `op=transcript&state=corrected` does (the sublevel becomes “転写”, is added when there is none;
    the heading follows the first words only when `title` is absent and the heading was not
    changed by hand);
  - in any other entry, its own body: what stands between the metadata (planning line, drawers,
    the “Entered on” line) and the first sublevel. Lines are indented as Emacs's capture indents
    them, so that no line can start a heading.
- The buffer is saved.

### 1.3. `op=delete`

`…?op=delete&key=<key>&out=<path>&reply=<digits>`

Removes the entry with its sublevels and saves. For a voice memo the recording is deleted too, as
`voicememo-delete:` does. **No dialog in Emacs** — 自由作業盤 has asked already, with its own
danger dialog.

### 1.3.1. `op=delete-audio`

`…?op=delete-audio&key=<key>&out=<path>&reply=<digits>` (白い熊, 2026-12-24: the toggle “Delete the
entry” of the dialog, switched off.)

Deletes a voice memo's recording and keeps the entry, which becomes an ordinary one: heading, TODO,
tags and “Entered on” stay; the `VOICE_MEMO` property, the play link and the “削除” sublevel go;
the transcription's text moves into the entry's own body, and its sublevel goes. The entry is
changed and saved first, the recording deleted last; a recording already gone is no error. An entry
that is no memo gives `error`. A name of its own, so that an init without it refuses the call
instead of deleting the entry.

### 1.4. The key

An entry has no ID of its own, and none is to be written into the file for this. The key is made
by Emacs and is opaque to 自由作業盤: for a voice memo the value of `VOICE_MEMO`; otherwise a hash
of the entry's subtree as it stands in the buffer (two equal entries are told apart by their order).
A key that matches no entry — the file changed since the list — gives code `stale`, changes
nothing, and still writes the fresh section to `out`.

### 1.5. The reply

One broadcast `shiroikuma.emacs.action.INBOX_RESULT` to `shiroikuma.jiyusagyoban`, sent by Termux's
`am` as `VOICE_MEMO_RESULT` is. String extras: `id` (the `reply` number), `op`, `status`
(`ok` | `error`), `out` (the path written, absent when nothing was written), and on an error `code`
(`stale`, `no-section`, `no-file`, `no-key`, `error`) and `reason` (one line for a reader).
The broadcast is sent **after** `out` is complete.

## 2. The section as JSON

Written to a temporary name beside `out` and renamed onto it, so that a reader never sees half a
file. UTF-8, no BOM.

```json
{
  "file": "/sdcard/…/todo.org",
  "heading": "受信箱",
  "entries": [
    {
      "key": "…",
      "level": 2,
      "todo": "",
      "title": "Zavolat do servisu kvůli zimním…",
      "tags": ["受信箱", "音声覚書"],
      "entered": 1798034731,
      "audio": "/sdcard/…/memo_2026-12-23_14-05-31.wav",
      "transcript": "corrected",
      "text": "Zavolat do servisu kvůli zimním pneumatikám, nejlépe ve čtvrtek dopoledne.",
      "links": [{"url": "https://…", "label": "…"}],
      "children": [
        {"level": 3, "todo": "", "title": "転写", "tags": [], "text": "…", "links": [], "children": []}
      ]
    }
  ]
}
```

- `todo`: the keyword, or `""`.
- `title`: the heading without stars, keyword, priority and tags; links in it reduced to their
  label.
- `tags`: the entry's own tags, not the inherited ones.
- `entered`: epoch seconds of the “Entered on” line; `0` when there is none.
- `audio`: the `VOICE_MEMO` path; `""` for an entry that is no memo.
- `transcript`: `uncorrected` | `corrected` | `""` (a memo without a text yet, or no memo).
- `text`: what `op=edit` `text=` would replace — for a memo the transcription's body, otherwise the
  entry's own body — without the indentation, without drawers, without the “Entered on” line and
  without the 再生 / 削除 links.
- `links`: every link of the entry's own body, in order, other than `voicememo-play:` /
  `voicememo-delete:`; `label` is the description, or the address when there is none. A bare
  address in the text counts.
- `children`: the sublevels in order, each with the same fields less `key`, `entered`, `audio` and
  `transcript`. The “削除” sublevel of a memo is left out. The transcription sublevel **is**
  listed, so that the outline view can draw it.

## 3. Where `out` is

`/sdcard/Android/media/shiroikuma.jiyusagyoban/emacs/inbox.json` — 自由作業盤's own media
directory, which it creates before the first call. All-files access reaches `Android/media` (it
does not reach `Android/data`). The name does not end in “.log”.

## 4. What 自由作業盤 does itself

- **Play.** The recording is opened in 白い熊 MPV 拡張 exactly as `voicememo-play:` opens it
  (`sister-app-contract-emacs-voice-memo.md`, section 3), `TRANSCRIPT_REPLY` included. The address must stay `file://`: MPV 拡張 takes the path
  from it, and the path names the entry when a corrected text comes back. Android's check against
  such addresses is lifted for that one start.
- **A memo's text changes elsewhere** — “Save” in the player, or the first transcription. While the
  window exists it listens to `VOICE_MEMO_RESULT` (`sister-app-contract-emacs-voice-memo.md`) and
  asks for the list again: Emacs sends it after saving the file, so MPV 拡張 has nothing to send.
- **Open a link.** `VIEW` of the address.
- **Delete.** Its own danger dialog, then `op=delete`.
- **Emacs not running.** The first call starts it in the background; the window says so until the
  answer comes (a cold start may take up to 120 s).

## 5. Agreed with the Emacs init chat (2026-12-23)

- A call without `key` gives `no-key`; a key that matches nothing gives `stale`.
- `title=` empty, or with a line break, is refused with code `error`; the heading is left alone.
- `text=` empty on a memo empties the transcription's body and keeps the sublevel.
- `op=list` of a section that is not there writes `entries: []` and answers `error` / `no-section`.
- Emacs creates the directory of `out` when it is missing; the temporary name ends in “.tmp”.
- `op=delete` of a memo whose recording is already gone removes the entry and answers `ok`.
- The key of an entry that is no memo changes with every edit, and deleting one of two equal
  entries shifts the other's key: 自由作業盤 takes its keys from the latest answer only.

## 6. Who does what

| | |
| --- | --- |
| 自由作業盤 | the window, the calls, the receiver of `INBOX_RESULT` |
| Emacs init | the protocol `shiroikuma-inbox`, the JSON, the reply |
