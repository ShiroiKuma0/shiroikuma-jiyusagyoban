# Contract — transcription of a recording: 白い熊 kxkb ⇄ 自由作業盤, 白い熊 MPV 拡張

**Draft of 2026-12-22**, put together by the 自由作業盤 chat from the answers of the Kxkb and
MPV Kakuchō chats. Not approved by 白い熊 yet; nobody builds from it before that. Part of the
project 音声覚書 (plan: `~/.claude/plans/butsuriken-voice-memo-plan.md`).

A recording made by 白い熊 自由作業盤 (a voice memo) is transcribed by kxkb’s recogniser, stored in
kxkb’s voice corpus, and corrected word by word in 白い熊 MPV 拡張. Every correction teaches kxkb
exactly as its own review does.

All calls are `ContentResolver.call()` on kxkb’s automation door, authority
`shiroikuma.kxkb.automation`, contract v2. The caller is identified by exact package, uid and pinned
signing certificate; a token only when `automation_require_token` is on. Every answer is a `Bundle`
whose `result` is `OK…` or `ERR:<reason>`, returned, never thrown. (`ERR:` holds for the four
`voice_*` methods of this contract only; kxkb's older methods keep `ERROR:`. A caller treats any
`result` that does not start with `OK` as an error.)

Callers: `shiroikuma.jiyusagyoban` (already pinned) and `shiroikuma.mpvkakucho`, SHA-256
`f878d2fdec9a152c88cc138f35962f877f49cfc9422a117ed98efcb3f547c8ba`, both for all four methods.

## 1. `voice_transcribe` — start, or find again

Extras: `path` (String, absolute) **or** `fd` (ParcelFileDescriptor); `name` (String, optional, for
display); `language` (String, optional — since 1.3.2+000: a code forces that language; absent, empty or `auto` = detection, see section 10).

The audio is a 16 kHz mono 16-bit PCM WAV; since 1.3.2+000 also FLAC and Opus in Ogg (section 10).

Answer, at once: `result`, `utterance` (String — the id of the utterance and of the job), `state`
= `queued` | `decoding` | `done` | `failed`.

- The same file gives the same utterance, with the corrections made so far — never a fresh
  decoding. Identity: path + size + mtime, with the SHA-256 of the content as the fallback; with an
  `fd`, the content hash alone.
- The utterance enters the voice corpus as unreviewed. **kxkb copies the audio into its corpus
  directory at once** (the memo’s file may be deleted from Emacs at any time).
- Decoding runs at about real time or slower, under a foreground notification of kxkb’s.

Errors: `ERR:locked` (before the first unlock), `ERR:no_model`, `ERR:unreadable`, `ERR:format`.

## 2. `voice_status` — progress and result

Extras: `utterance`.

Answer: `result`, `state`, `progress` (Int 0–100), and once `done`: `text` (String, as it stands
now), `revision` (Int, rises with every correction), `language`, `reviewed` (Boolean), `words` and
`pieces` (each a String holding a JSON array).

A word: `id` (String, stable for the life of the utterance; a split gives two new ids, a merge one;
untouched words keep theirs), `i` (place in the list), `text` (as it stands now), `recognized` (as
the recogniser gave it), `mark` = `none` | `low_confidence` | `unknown_word` | `replaced` |
`corrected`, `confidence` (0–1 or null), `alternatives` (array of strings), `piece` (index),
`start_ms`, `end_ms` (from the start of the file; words sorted, never overlapping), `timing`.

A piece: `start_ms`, `end_ms` — exact. A long recording is cut at pauses into pieces of at most 28 s.

`timing` says how far a word’s times can be trusted:

- `estimated` — spread inside its piece in proportion to the words’ lengths. The recogniser gives
  no word times.
- `set` — a boundary 白い熊 set while correcting (section 3); kept through later operations.
- `exact` — reserved for true word timing, which the Kxkb chat develops beside this (first step:
  phrase marks, so that the pieces become a few seconds long). The contract does not change when it
  arrives.

Error: `ERR:unknown_utterance`.

## 3. `voice_correct` — one operation on the words

Extras: `utterance`, `revision` (must be the current one), `op`, and:

| `op` | further extras | what kxkb records |
| --- | --- | --- |
| `replace` | `word`, `text` | a correction, recognised word → text; unchanged text is a confirmation |
| `split` | `word`, `text` (the two words, a space between), `boundary_ms` (optional) | a correction of the run “ab” → “a b” |
| `merge` | `words` (two ids), `text` (optional — default: the two joined) | a correction of the run “a b” → “ab” |
| `insert` | `after` (word id; absent = at the start), `text`, `boundary_ms` (optional) | no correction; the word counts as vocabulary on acceptance |
| `delete` | `word` | nothing — the text changes, kxkb does not learn from it in this version |
| `accept` | `word` | a confirmation of that word |

`boundary_ms` is the playhead position, as a proposal: kxkb clamps it into the word’s span (split)
or the gap between the neighbours (insert), and marks the words it bounds `timing` = `set`.

Answer, every time: `result`, `revision`, `text`, and the whole `words` list. **kxkb owns the
text** — spacing, punctuation, Japanese without spaces; a caller never rebuilds it.

Errors: `ERR:stale` (with the current `revision`, `text` and `words`), `ERR:unknown_word`,
`ERR:unknown_utterance`.

## 4. `voice_accept` — the whole utterance

Extras: `utterance`. Records the acceptance; `reviewed` becomes true. Answer as in section 3.

## 4a. Types on the wire

- `fd`: a `ParcelFileDescriptor`, `putParcelable("fd", …)`. The caller closes its copy when the call
  returns, so kxkb duplicates it or copies the audio inside the call. `path` is sent whenever the
  caller has a real path; `fd` only for a `content://` launch. `name` is the file's name.
- `revision`, `progress`, `boundary_ms`: Int. `words` of a `merge`: a String array, the two ids in
  text order. `after` of an `insert`: absent for an insertion before the first word.
- `words` and `pieces` in an answer: Strings holding JSON. A `result` that does not start with `OK`
  is an error. MPV 拡張 asks `voice_status` once a second.

## 5. Second step — the alternatives on kxkb’s candidate bar

A text field in MPV 拡張 that corrects one word carries
`privateImeOptions` = `shiroikuma.kxkb.voice=<utterance>:<word id>`. kxkb then shows that word’s
alternatives on its candidate bar and records nothing itself — the result still comes through
`voice_correct`. It saves typing; the learning does not depend on it.

## 6. Who calls what

- 自由作業盤, after a memo is saved and “transcribe at once” is on: `voice_transcribe` with `path`,
  then `voice_status` until `done`, then the text to Emacs as the uncorrected transcription.
- MPV 拡張, on “Transcribe”: `voice_transcribe` (`path` for a `file://` launch, else `fd`),
  `voice_status`, then `voice_correct` per operation and `voice_accept` on “Save”.

## 7. What kxkb answers beyond the text above (from the Kxkb chat, 2026-12-22)

All additive; nothing in sections 1–4a is contradicted.

- **Every answer that names an utterance** carries `utterance`, `state` and `progress` (Int) — also
  `voice_correct` and `voice_accept`. A `failed` utterance also carries `error` (String, free text).
- **Further refusals of `voice_correct`:** `ERR:not_done` (not decoded yet), `ERR:not_adjacent`
  (a merge of two words that are not neighbours), `ERR:bad_text` (empty text; a replace, merge or
  insert text holding a space; a split text that is not exactly two words), `ERR:unknown_op`. With
  `ERR:stale`, `ERR:not_done`, `ERR:not_adjacent`, `ERR:bad_text` and `ERR:unknown_word` the answer
  still carries the current `revision`, `text` and `words`.
- **Caller refusals** (not pinned, signature mismatch) keep the door's old wording
  `ERROR:caller …`; `ERR:locked` is as above.
- **`voice_accept`** raises `revision` by one. A word accepted or confirmed gets the mark `none`;
  `replaced` and `corrected` stay as they are.
- **`alternatives`:** for a `replaced` word the first alternative is what the recogniser heard (one
  tap puts it back); otherwise an earlier correction of that recognition, if any; often empty.
- **insert:** the new word has `recognized` = "" and the mark `corrected`. Where the neighbours
  leave less than 300 ms it takes up to a third of each neighbour's span, so one insert may move
  two neighbours' times — always read the whole `words` again.
- **split** without `boundary_ms` divides the span by the two lengths and keeps the word's
  `timing`; with it both halves are `set`. **merge:** the `timing` of the two if equal, else
  `estimated`.
- **Japanese:** the recogniser gives no word boundaries, so a Japanese piece is ONE word (the whole
  piece) in this version; `text` joins words without spaces.
- **`language` absent** = kxkb's dictation language at the moment the decode starts; if that is
  “auto”, the language the engine detects in the first piece.
- **A recording with no speech** ends `done` with an empty `text`, `words` “[]” and `pieces` “[]”.
  自由作業盤 then files no transcription.
- **Pins:** 白い熊 MPV 拡張 is pinned for the four `voice_*` methods only, not for export or import.
- **Known limit:** while a piece is being decoded the keyboard's mic key does not start a dictation
  (one engine); a dictation already running is waited out by the job.

## 8. Announced for the kxkb build after 1.3.0+001 (from the Kxkb chat, 2026-12-22)

Nothing on the wire changes type.

- **Pieces become phrases.** A memo is decoded with Whisper's timestamps on; `pieces` are then the
  phrases it marked (about 3–7 s each), no longer the cuts of up to 28 s. Word `timing` stays
  `estimated` — spread inside the now short piece; `exact` remains reserved (this model export gives
  no word-level times). Where the decode with marks gives nothing, the plain decode is used and
  that stretch is one piece of up to 28 s. A memo already `done` under 1.3.0+001 keeps its old
  pieces; one still decoding is decoded again from the start.
- **`alternatives` are whole replacement texts.** For a word marked `low_confidence` or
  `unknown_word`, up to five — taught corpus words close to it, then the dictionary's close words —
  each carrying the word's own punctuation and capital (“Helo,” offers “Hello,”). Send one back
  unchanged as the `text` of a `replace`. For a `replaced` word the first alternative is still what
  the recogniser heard.
- **Section 5 is in.** A field of `shiroikuma.mpvkakucho` (or `shiroikuma.jiyusagyoban`; other
  packages are ignored) whose `privateImeOptions` contains `shiroikuma.kxkb.voice=<utterance>:<word id>`
  — alone or as one of several comma-separated options — gets that word's `alternatives` on kxkb's
  candidate bar. A tap REPLACES the whole content of the field (select all + commit), so the field
  holds just that one word. kxkb records nothing; the result still comes through `voice_correct`.
  A word without alternatives leaves the bar as usual.

## 9. In kxkb 1.3.1+001 — `find_only`

Approved by 白い熊 on 2026-12-22; built as kxkb 1.3.1+001, version code 640423. Not yet tested on
the wire — the first call from MPV 拡張 is the test.

- **`voice_transcribe` with `find_only` (Boolean, `putBoolean("find_only", true)`) only looks.**
  The other extras are as in section 1 (`path` or `fd`; `name` and `language` are ignored). Where
  the file already has an utterance — by the same identity as section 1: path + size + mtime, else
  the SHA-256 of the content — the answer is the usual one: `result` = `OK`, `utterance`, `state`,
  `progress`, and when `done` also `text`, `revision`, `language`, `reviewed`, `words`, `pieces`.
  Where it has none: `ERR:unknown_utterance`.
- **Nothing is started and nothing is kept:** no copy into the corpus, no corpus row, no decode,
  no notification. So a caller may ask about any sound file it opens. One exception, as with
  `voice_status`: an utterance that an earlier call left `queued` or `decoding` under a dead
  process is taken up again by being asked about.
- It needs no model: `ERR:no_model` and `ERR:format` never come with `find_only`.
  `ERR:unreadable` and `ERR:locked` do.
- **Cost:** with a `path` that is known, a lookup. Otherwise kxkb reads the whole file once to
  hash it, inside the call — about a second per few hundred megabytes; a caller that opens large
  files asks off its main thread.
- **`fd`:** kxkb reads a descriptor from its first byte and puts it back there afterwards (also
  without `find_only`), so the same descriptor can be sent again for the real `voice_transcribe`.
  A descriptor that cannot seek (a pipe) is consumed by the question.
- **An older kxkb ignores the extra and decodes.** A caller sends `find_only` only when kxkb's
  version code is at least 640423.

Not in the contract (2026-12-22): there is no way to force a new decode — the same file is the
same utterance, by design, since a new decode would throw away the corrections. A Japanese memo
of one short sentence is one phrase and therefore one word (sections 7 and 8); splitting Japanese
into words inside kxkb, and an optional “decode again”, are proposals put to 白い熊 in the Kxkb
chat and are built only on their word.

## 10. In kxkb 1.3.2+000 (version code 640424) — language, formats, word times, Japanese, decode again

Ordered by 白い熊 through the hub on 2026-12-22; wording from the Kxkb chat. Where it differs from
sections 1, 7 and 8, this section holds. The whole path inside the installed app is untested: the
first calls from 白い熊 MPV 拡張 and 白い熊 自由作業盤 are the test.

- **The audio** is a WAV, a FLAC or Opus in an Ogg. Any rate and channel count; kxkb brings it to
  16 kHz mono and keeps that as the corpus recording. kxkb goes by the content, not the file
  extension, and accepts any other sound the phone can decode, without promise. All times in
  `words` and `pieces` are times of the decoded sound from its first sample. `ERR:format` at once
  where the file holds no sound; a file that has sound but fails to decode ends as `state` =
  `failed`, `error` = `format`.
- **Extras of `voice_transcribe`:** `find_only` (Boolean), `again` (Boolean). `language` (String,
  optional): a Whisper code (`cs`, `en`, `ja`, `ru`, …) forces that language; absent, empty or
  `auto` = detection.
- **Answers.** Every answer that names an utterance also carries `languages` (String holding a
  JSON array of objects `code`, `name` — the languages the keyboard has layouts for, each named in
  its own language; what a caller offers for “decode again as …”). Once `done`, an utterance whose
  language was DETECTED carries `language_confidence` (Float, `getFloat`, 0–1: the detected
  language's share among the candidates); absent where the language was given.
- **Language.** Absent, empty or `auto`: kxkb's recogniser detects the language on the FIRST
  piece, choosing only among the languages the keyboard has layouts for, and decodes the whole
  memo in it. `language` in every answer is the detected code once the first piece is decoded
  (`auto` before that; never `auto` when `done`). The layout the keyboard is on plays no part. A
  code Whisper does not know is treated as `auto`.
- **Japanese.** A Japanese phrase is cut into words where the writing shows a content word
  beginning: kanji, katakana, Latin letters or digits after hiragana; after を; after 、。 and the
  like. Punctuation and particles stay with the word before them (これも / 試してみます;
  これは / 3rd / 試合です; 彼は / 「行く」と / 言った。). Not cut: a run in hiragana alone, a kanji
  compound, お/ご before its word, one kana between two kanji unless it is a particle (取り扱い
  stays, 私の / 本 is cut). `text` joins the words without spaces. A phrase that an earlier
  correction replaced as a whole stays one word.
- **Word times** are `estimated`, but laid on the speech: kxkb's detector judges every 30 ms
  frame; the words of a piece are spread over its stretches of speech only (a silence under 150 ms
  is not a pause, speech under 120 ms standing alone is not speech), and where a pause lies within
  0.35 s of speaking time of a word boundary, the word before ends where the speech stops and the
  next begins where it starts again. So words need not touch: between two words there may be a
  gap, and the first word of a piece may begin after the piece's start. A phrase mark within 0.5 s
  of a pause is moved onto it. No word-level times exist: the decoder's own time marks were
  measured and found unrelated to the sound; real word times need a new export of the model.
- **Decode again.** `voice_transcribe` with `again` = true decodes a file that already has an
  utterance once more, from the start. `language` as above (absent = detection). The utterance
  keeps its id and its recording. Its words, its pieces and `reviewed` are discarded; `revision`
  rises by one and goes on from there, word ids are never reused, so a caller holding the old
  words gets `ERR:stale`. The answer is `OK` with `state` = `queued`; the caller polls
  `voice_status` as after a first call. What the corrections made so far taught kxkb stays taught;
  only the memo's own text is lost — the caller says so before sending it. Allowed when the
  utterance is `done` or `failed`; otherwise `ERR:not_done` (with the utterance, its `state` and
  `progress`). A file with no utterance is simply transcribed. With `find_only` as well,
  `find_only` wins.
- **Older builds.** A kxkb before version code 640424 ignores `again`; `language` = `auto` works
  there already (among all of Whisper's languages); FLAC and Ogg Opus are `ERR:format` there.
- **Measured (three short English memos):** FLAC through the phone's decoder is identical to the
  WAV to the bit. Opus at 32 kbit/s gave the same words as FLAC; Czech and Japanese speech and
  自由作業盤's own encoder are untested, so FLAC is the default until more memos agree.
- **Every recording begins with a 140 ms thump** of the microphone starting (energy at 0–30 Hz);
  kxkb no longer takes it for speech.

## 11. In kxkb 1.3.2+001 (version code 640425) — `reviewed` follows the text

`reviewed` is true from a `voice_accept` until the text is next changed: a `replace` with a new
text, a `split`, `merge`, `insert` or `delete` sets it back to false; a confirmation (`replace`
with the same text, `accept` of a word) does not. `again` sets it false. Before 640425 only
`again` cleared it, so a caller could not tell a memo corrected after its confirmation from one
that stands as confirmed. (Ordered by 白い熊 through the hub on 2026-12-22.)

## 12. In kxkb 1.3.3+000 (version code 640426) — `voice_forget`, and `name` / `path` in every answer

From the Kxkb chat, 2026-12-22. Checked on the device the same day: fifteen test memos forgotten,
the fifteen real memos answered `find_only` identically before and after.

**`voice_forget` — the keyboard forgets a memo.** For the pinned voice callers only.

- Extras in: `utterance` (String, required).
- Answer: `result` = `OK` and `utterance` (the id that was given). No other field — nothing of the
  memo is left to describe.
- Effect: the memo's entry, the audio the keyboard kept for it, and — where the memo was corrected
  or accepted — its row in the voice corpus with what it taught are deleted. The caller's own file
  is not touched. The same file offered again through `voice_transcribe` is a new memo with a new
  utterance and is decoded afresh.
- Refusals: `ERR:unknown_utterance` (no such memo, also after a successful `voice_forget` — a
  caller may treat it as “already gone”); `ERR:not_done` (the memo is being decoded or waits its
  turn: ask again when `voice_status` says done or failed); `ERR:unreadable` (the entry could not
  be deleted; nothing was removed); `ERR:locked` and the caller refusals as for the other voice
  methods.
- It cannot be undone.

**`name` and `path` in the answers of `voice_transcribe`, `voice_status`, `voice_correct` and
`voice_accept`.** `name` (String, always): the name the caller gave, otherwise the file's own name.
`path` (String, only for a memo that came by path): where the file lay. They say what the memo was
made from, in every state, so that a caller can tell its memos apart before it acts on one.

**Availability.** An older kxkb answers `voice_forget` with an error from the door's fallback —
treat every result not beginning with `OK` as an error, as always.
