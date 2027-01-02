<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="120" alt="白い熊 自由作業盤"/>

# 白い熊 自由作業盤
## ShiroiKuma Jiyūsagyōban

**A FOSS, Tasker-style Android automation app** — a fork of [RuleDeck](https://github.com/SysAdminDoc/RuleDeck) (called OpenTasker until its 1.0.0) with major additions.

**📥 Latest release: [`1.8.8+004`](https://github.com/ShiroiKuma0/shiroikuma-jiyusagyoban/releases/latest)** — [all releases & APK downloads »](https://github.com/ShiroiKuma0/shiroikuma-jiyusagyoban/releases)

[![version](https://img.shields.io/badge/version-1.8.8%2B004-blue.svg)](https://github.com/ShiroiKuma0/shiroikuma-jiyusagyoban/releases/latest)
[![license](https://img.shields.io/badge/license-GPLv3-blue.svg)](LICENSE)

> The version is the fork's own since 2026-12-14: `<three numbers>+<build>`, from `1.1.0+000`.
> Upstream took its repository private on 2026-11-27, so the earlier names, which carried the
> upstream commit the fork was rebased on (`1.0.0+2026-11-26.20-07.g734d4dbe+093` was the last),
> had nothing left to say. The fork stands on upstream's last public commit, `734d4dbe`.

</div>

“自由作業盤” *Jiyūsagyōban* means: **“FREE (as in Freedom) task launcher”**!

It is a native **Kotlin + Jetpack Compose** automation engine — profiles bind **triggers** to **tasks**, tasks run **actions**, all persisted in Room, no Hilt, no native code. Built on RuleDeck and extended into a markedly more capable tool than RuleDeck — and, in everyday use, than Tasker itself. It installs **side-by-side** with upstream (application id `shiroikuma.jiyusagyoban`), so both can coexist.

> A fork of [RuleDeck](https://github.com/SysAdminDoc/RuleDeck) with major additions: a generic **Send Intent** action, cross-app **protected contacts** (content-free notifications for private senders), a screen-off **notification wakedance**, **app freeze/unfreeze + launcher-task generation**, a fully app-driven **kanji clock**, **projects + foldable groups + scoped variables**, full **drag-to-reorder** (tasks, projects, project-tabs), a **Review Import** workflow, a **capability-aware action editor**, **home-screen task shortcuts with custom icons**, **Desktop re-freeze bubbles whose every gesture is a workspace task**, home-screen **widgets + a template library**, **living scene overlays** (a charging fire on the battery line, a **natively-rendered, music-reactive, tempo-locked** music edge-light — all screen-off gated), **per-app share-sheet tiles** (each generated as its own signed relay APK, on-device), a **backup-guarded system language switch**, a full **Hume Band V2 health decoder + 「健康」 charts**, a complete **HUAWEI** stack spoken over RFCOMM with **no Huawei account** — first the Band 11 Pro, now the **Watch D3**: history, sleep including daytime naps, walks with GPS and the watch's own after-walk screens, **cuff blood pressure, ECG, skin temperature, arterial stiffness and pulse-wave arrhythmia checks**, watch faces, weather, language, and satellite data served **whenever the watch asks** — plus a twin-track **「機器比較」** that never pools two devices (with a **回復** card that counts rather than scores, a 1–5 colour scale measured against red-green colour blindness before it was drawn, **a written note on every morning and every walk**, and **機能訓練** — the rehab exercises ticked off a calendar a day at a time), **「文字認識」 offline OCR** (share a screenshot, get its text — PP-OCRv5 on-device, six languages, no network, models supplied rather than shipped), **live-wallpaper switching without the picker** (Shizuku sets the component outright), a **full app-state Export/Import** (everything settable as one category ZIP — including every health rating, note, rehab tick and band reading, with a gate that fails the build if a new store is not in it), **one-tap backup of every sister app** (a plan → run → report window: pick apps and items, watch two live panes, repair what failed without leaving it), a headless **adb automation bridge** (workspace export/import and full app-data backup broadcasts), **Huawei split screen and floating window from an edge flick** with no Huawei Home, **remapped physical volume keys** (short / long / double / triple / hold-to-repeat, working screen-off — either key opens the camera on a double press and video on a triple, and a hold zooms), **per-SIM speed testing** (real throughput and a real round-trip ping on each SIM and over WiFi, with root-free data-SIM switching), **disable any action or task without deleting it** (flow control included), an **Undo bar** behind every deletion down to a whole project, sub-minute triggers, and a black-and-yellow theme.

---

## What it adds over RuleDeck

### 🎯 Send Intent — fire any Android intent
The reason this fork exists. A generic action that fires arbitrary **explicit or implicit intents** (action, data URI, MIME type, string/int/bool extras, target component, flags) — including the automation intents exposed by the sister apps (a token is optional there since v2, and one sent to an app that does not ask for it is ignored) (e.g. `白い熊 GNU Jami` / `shiroikuma.jami`: send-message, place-call, open-conversation; `白い熊 音楽` / `shiroikuma.ongaku`: favorite-track, delete-track, play-playlist). `<queries>` manifest entries make the explicit targets resolve on Android 11+.

### 📨 「携帯」 — the SIMs stay home, the texts still arrive
Carry a phone with no SIM and leave the SIM cards in phones at home: a task bundle turns those home phones into SMS relays over Jami, and the carried phone shows every text in 白い熊 Messēji as an ordinary SMS on a per-SIM pseudo-line — threads, contacts, notifications, search, replies and pictures included. The app's part is generic: **Call Provider** talks to Jami's and Messēji's caller-verified automation providers, **SIM Status** and **Run USSD** report on the cards, a **Form Dialog** holds the per-phone settings, and a **run trace** file records every task run and collision decision, because the phone keeps no app logs.

### 🖼️ Wallpapers, without the picker
Switching to a **live wallpaper** is guarded by a `signature|privileged` permission, so the only route an app has is the system preview screen and a confirming tap — which is why the Tasker original drove that screen with AutoInput across six taps, complete with an `If`/`Else` on the system locale because the button's label follows the system language. Shell holds that permission, so with Shizuku the `wallpaper.live` action sets the component outright: under half a second, no picker, no locale branch. Without Shizuku it opens the preview and says so rather than claiming success. `wallpaper.set` covers the still side, including the **lock screen** — which the API leaves alone unless you ask for it by name.

### 🇯🇵 日本語 — the whole app, not just upstream's half
The app speaks Japanese on a Japanese phone, completely: upstream's 3,082 string resources, and — the larger half — everything this fork wrote itself. That second half is the unusual part. The fork's screens and its **entire action catalogue** (every action's name, description, field labels and hints) carry their English in the code, and the fork is rebased onto every upstream commit, so turning thousands of literals into resource ids would fight every sync. Instead the fork's own text is translated **by its English**: the literal is the key, a table maps it to its Japanese, and it is translated where it is *shown* — never where it is stored or compared, so nothing saved in a task, a variable or an export ever holds a translation. English shows exactly what it always showed. The action picker's search matches both languages, so `通知` finds the action as readily as `notify`.

**Your own tasks speak the app's language too.** Any text of any action — a flash, a dialog, a notification, the value of a variable that is shown later — and any label of a scene element can carry a variant beside it: `text_ja` beside `text`, `title_cs` beside `title`. When the app is in that language the variant is shown; otherwise the main text, exactly as before. Both editors show the variants under their fields. A whole workspace written in English, or bilingual by hand, so becomes Japanese on a Japanese phone without a second copy of any task — and a project's guide task holds all its languages in one dialog.

A build cannot ship a gap: a test compares the key sets on every run — every resource key, every wrapped literal, the whole catalogue and every colour role must have its Japanese, with the same placeholders. A directory is ディレクトリ, never the other word.

### 🇨🇿 Čeština — the whole app as well
Since 2026-12-10 the app is translated into Czech in full, by the same means: upstream's string resources, the fork's own tables keyed by their English, and a third language in every text of the 「健康」 windows. The same test runs once per language, so a string that lacks its Czech fails the build exactly as one that lacks its Japanese. The 「健康」 windows follow suit: Czech while the app is in Czech, otherwise their own English-or-Japanese setting.

### 📦 A project for another phone, in another language
A whole project can be handed to someone else's phone in their language. A project that carries a recipe is written under other names, with that language's texts, and **without anything private of the phone it comes from** — no watch address, no account, no token, no place, no path. The export refuses to write a file in which one of those would remain. The other phone imports it, and later imports a newer one over it: what was entered there is kept. First use: 「健康」, the Huawei watch project, exported in Czech as „Zdraví“. Nothing in it is preset — the directories it saves into are chosen on the receiving phone with the directory picker, and are created only when the first file is saved.


### 🈖 Icons and signs that say what a thing is
A task's icon carries a small round badge for what the task is for — it starts its project, halts it, holds its settings, is run by a profile, or is the guide — and the app tells that by itself. A project's icon may be a picture, and an icon is copied from one task or project to another in two taps. Where an “i” stood there is the boxed **解** in the Sumō hand, and the states have characters of their own (任, 断, 略, 留, 否, 待, 報); a long press on any of them opens a dialog that explains it, with the word and its furigana.

### 🧭 The Run Log, filtered at a glance
At the top of the Run Log: a search with the count “found / total”, a **share bar** of the six run outcomes — succeeded, failed, skipped, held, cancelled, interrupted, each as wide as its share and in its own colour, a tap shows only those — and a row with what is on. Unfolded, every state and every task is a chip; hold a chip and it buzzes once and can be **dragged** within its line, or carried up into the row to **pin** it there. Every colour and measure of the head is set on the UI page.

### 💬 A dialog never gets lost
A task's dialog left behind the launcher posts a notification that brings it back, and running the task again brings it forward — no more waiting task with no way back to it.

---

### 🔔 「通知履歴」 — what just sounded?
On a phone whose notification panel mixes everything, a sound is easily lost among the permanent entries. The fork **records every arriving notification** and shows it three ways. A **notifications monitor** stays in the panel under the Ensō and lists the last arrivals — each with its app's icon, the time, the app's name in its own colour, and 鳴 where it was allowed to sound. A **history window** lists everything newest first as cards in the apps' colours, with filter pills, a search field, a line under what arrived since the last look, and a tap that still does what the notification's tap did. And a **content provider** hands a launcher the count as a picture — the Ensō at zero, the number in kanji over it otherwise — which 白い熊 雷起動盤 shows as an icon on the desktop. Kept 30 days, adjustable; in the backup; nothing leaves the phone. **The recording itself is done by tasks**: a project of the workspace holds two profiles — one on every arrival, one on every removal — and the tasks that decide what is left out, write the row and judge a notification posted again; every setting is a line of the project's settings task, edited through a form of switches, sliders and pills that a task shows.

### 🗂️ A main screen of tabs — every project one touch away
Each project is a **house tab** with its own icon and count, in up to six lines across the screen — round shoulders, a slant at the right that ends exactly where the next tab begins, and one bright line that runs along the bottom and around the tab in front; no two lines cross. Scroll the list and the lines leave with it until only the line of the project in front remains; swipe that line sideways and the tabs **flow through the lines as words through a paragraph**. A long press carries a tab to a new place, floating under the finger while the others make room, or opens its menu: **pick an icon** from 67, or one character of your own, in any colour. The areas — profiles, tasks, variables, scenes and the rest — **hang as tabs from the bottom edge**. Search and sort are two icons in the header, and the search field appears only when wanted.

### 🎙️ 「音声覚書」 — hold a key, speak, find it in Emacs
A **long press of volume-down** records a voice memo — with the screen off, in a pocket, or from a key on the car's steering wheel. Two beeps say that it listens, three — at the very instant of the short press that ends it — that it is done. It **ends by itself when you stop talking**: silence is told from a voice by pitch as well as loudness, so road noise does not hold it open, and a press with nothing said leaves no file behind. The memo is filed in the 受信箱 of 白い熊 GNU Emacs with a link that plays it and, below, its transcription by 白い熊 kxkb in whichever of your languages you spoke; correcting the text in 白い熊 MPV 拡張 replaces it and teaches the recogniser. In the car, the bar of 白い熊 車 shows a red microphone for as long as it records. FLAC by default, WAV or Ogg Opus by a setting; every setting is a line of the project's settings task.

### 📥 「受信箱」 — the Emacs inbox, without opening Emacs
The inbox of an Org file as a **full-page window**: a line per entry under bold day headings, or every record whole in a frame of its own colour. The lines are **tight** — as high as their letters — and **two fingers resize the letters**; the size is kept. Voice memos show their **waveform**, play at a tap, and say whether their text is corrected; every entry can be edited or deleted in place, and a memo's recording can go while its text stays. The app never touches the file: **白い熊 GNU Emacs makes every change itself**, started in the background when it is not running, so the Org file is always as Emacs would have written it.

### 🏷️ 「自動改名」 — what the phone names, renamed by itself
The camera calls a photo `IMG_20261225_124656.jpg`, a screenshot is `Screenshot_20261225_111318_….jpg`. Here the camera's files **lose their prefix** a few seconds after the camera is left, and screenshots and screen videos become **`000_2026-12-25_11-13-18_…`** — never overwriting, never touching a file that is still being written, and never while a scrollshot is running, which would otherwise leave its first picture behind. After a screenshot or a screen recording, **a send button stands beside the system's thumbnail**: one tap renames the file and sends it to the PC, with no share sheet in between. Underneath are three things any task can use: a trigger for **a file arriving in a directory**, an action that **finds a label or a window on screen** without touching it, and scenes that can be **placed at a pixel**.

**A screenshot knows where it came from.** 白い熊 火狐, 記事 and 書籍閲覧 hand over the link of the page, and two pills stand beside the thumbnail: **“Highlight”** and **“To PC”**. In the highlight window a tap marks a sentence with a yellow marker, a pen draws a ring round anything, and what is marked is saved with the picture as text, together with the paragraph it stands in. In 白い熊 火狐 a third pill takes **the whole page**, from its top to its end. A screenshot that is not sent to the PC files itself as a small WebP named by date; the original is deleted only once the new file has been read back and checked.

**And its name says what it shows.** A screenshot with a highlight is named by the quote, in the quotation marks of its language, with the title and the author — `2026-12-29_14-30-05; “quote”; Walden; Thoreau -- [06][277].webp` — and after “ -- ” come the tags, chosen from a list and never typed. Four corner marks **cut the picture**, a line takes **a note**, and a second, blue marker is for what is to be looked up later. Two more pills stand beside the thumbnail: **“Keep”** leaves the screenshot where it is, **“Share”** hands it to any app through a share dialog of our own. Every quote is **collected in one Org file** under its book or site, and a highlight in a screenshot of 白い熊 書籍閲覧 becomes **a highlight in the book itself**. An entry of 白い熊 辞書, a playing video and a conversation are remembered with a link that opens them again.

**And a bar says where it went.** As soon as the pills are gone, a bar at the bottom shows the picture, its category and its name — `切り抜き › 読み物` — with **“Delete”**, **“Rename”**, **“Move”** and **“OK”**; it goes by itself after six seconds. The categories carry full names and codes (`[06][742][332] 読み物`, `[06][742][607][00] 書籍の一節`, …), and a screenshot of a day in 白い熊 百万瞬間 is named by that day and filed with the original picture.

### 🌃 「常時表示」 — an always-on clock of our own
The phone's always-on display shows what its maker decided. This one shows **the time and the date in kanji and the battery**, in a black window over the lock screen, with a layout for each fold state — and under the clock **the unread notification** that 通知明滅 holds, in its app's colour, with the edge of the screen flashing for a minute. Lit always, dark and lit in turns, or **dark until a notification, a movement or a knock**: dark is “panel off, phone awake”, switched through Shizuku, so the clock is back without waking anything. The **fingerprint reader rests** while the phone lies still and is armed by picking it up. The backlight follows the light of the room in five steps, and 暗 / 明 on the clock tune a step. Against burn-in **every part takes a new place, order and size each minute** and the glyphs are traced, not filled — and because that is a guess until it is measured, the layer sums the light each area of the screen has received and **draws the wear as a map**. Every setting is a line of the project's settings task, edited in a form that shows the clock live at its top.

### 🪶 Light on the phone
An automation app runs all day, so what it costs at rest is what counts. **One clock drives the whole engine** — every event condition used to run a loop of its own — and an event goes only to the conditions that name it. A variable written again as it stands is no change, compiled patterns are kept, and a widget whose content did not change is not drawn again. **Under the always-on clock everything rests**: a state `standby` lets a profile say “not while the clock is up”, the overlays stand still, and the orientation listener sleeps. The edge strips that take the swipes are **no compositor layers** any more: on the home screen the layers fell from 14 to 5 and the compositor's share from about a fifth of a processor core to 6–9 %. A tap on a home-screen shortcut no longer counts as “this app came to the front”, and the run trace says which reader reported every change of app.

### 🛒 A dialog you act in
A formatted dialog can carry **action icons and pills**: `{act:edit|accent|rename:Novo}` is a pencil in an outlined circle, and a tap hands `rename:Novo` back to the task, which acts and shows the dialog again. With boxes in a colour of their own, badges and a right-aligned icon row, a task builds a real management screen out of one text — the shop dialog of the GNU Emacs project lists every shop as a card in its colour, with its Wi-Fi networks as removable pills, its count of items to buy, and icons to rename it, record its networks, pick its colour or delete it. A form field of several pills (`multi`) takes more than one choice at once.

### 🔍 「文字認識」 — share a screenshot, get its text

Cut out any part of the screen, share it, and the text comes back — **entirely on the device, with no network**. PP-OCRv5 detection and recognition run on ONNX Runtime against models baked into the APK: **Japanese and English in one model** (so the everyday case never picks a language), plus German, Czech and Polish on a Latin recogniser and Russian on an East Slavic one, each a chip that re-reads the same image without re-detecting it.

The window is built for checking, not just reading. The screenshot on top with every detected line boxed, a three-line field under it holding the text, and one button that copies and closes. **Tap a box on the image and the caret jumps to that line** — the loop between "that character looks wrong" and fixing it is a single gesture. Vertical Japanese is read as vertical: tall crops are turned upright and the columns are emitted right-to-left, because the recogniser was flawless on a vertical sample and still scored 67 % character error purely from the order.

Accuracy is measured, not asserted: **0.00 % character error on Japanese, English, German and Russian**, 5.6 % Czech and 6.9 % Polish, on a corpus with hand-written ground truth. Detection runs at a 1600 px long side instead of PP-OCR's 960 default, which halves the error on a full-width phone screenshot — and the errors it removes are exactly the small text. Both recognition tiers ship: the accurate 81 MB model by default, a 16 MB one that is ~2.5× faster behind a switch in settings, and a per-action override for tasks. The same engine is available to automation as `ocr.recognize`.


---

### 🏝️ 「言語島」 — language islands, spoken on a walk

Mikel Hyperpolyglot's method, built in: your own English sentences grouped into topic **islands**, translated by Claude into natural spoken Japanese (each island a continuous monologue, translated with what came before it as context), voiced by 白い熊 音声, and practised in a big-screen player — **Listen, Shadow, Recall** — that runs over the lock screen and the car mount. 白い熊 暗記 gets every sentence as a card, kept in step both ways.

**New sentences come from walking and talking.** With the screen off, a vol-down **triple** press arms capture mode (two long buzzes) and each single press then marks where a sentence starts and ends — the volume never moves, and every step is a vibration (one to start, two to save, three to finish), so nothing ever needs a look. With the screen on and the camera open, the same press stays the shutter. Each sentence is a raw 16 kHz recording handed to **白い熊 kxkb**, which transcribes it at home with offline Whisper; correcting a misheard word there teaches the keyboard exactly as dictation does. The reviewed sentences come back into a **未分類** inbox, where Claude proposes an island for each — tap one to change it, select many to move them together, file them all with one press.

**English or Czech.** Each sentence carries its language from the review — a Czech one is translated cs→ja and voiced with a Czech 音声 voice, and 暗記 tags it. An island whose topic is written in Japanese keeps that as its Japanese name; only an English topic is named by Claude.

**An editor where every sentence can be heard and fixed on its own.** Each card plays both recordings, edits the English or the Japanese separately, and shows its state as a coloured border and a word. Tap a Japanese word to set its furigana — the voice follows — or to cut it in two or join it with the next; a sentence split by hand is never re-split by a later run. One pill finishes a sentence (translate, split, voice, 暗記), and the ⋯ menu can stop after the split so the words can be checked before voicing.

**Every word one the dictionary knows.** Claude's split is checked against your own vocabulary and 白い熊の辞書: your terms stay whole wherever they stand, and a compound no dictionary lists (破綻懸念先) is cut into the words 辞書 does hold (破綻 · 懸念 · 先), each with its own furigana and its own tap. Your terms are underlined in the player and in the examples on a term's page, where every word is a tap too — your entry for your own term, 辞書 for any other — and where your term won over a longer dictionary word, that word is one tap away under the entry.

**One board for all of it**: every 言語島 task as a drawn picture tile, in the order of the work — review the walk, file it, write by hand, translate, the big play tile, then practice and upkeep — and every tile can be dragged where it suits.

---

### ⌚ 「健康（Huawei）」 — a HUAWEI Watch D3 (and before it a Band 11 Pro) with no Huawei account and no Huawei software

**The HUAWEI WATCH D3 took over from the Band 11 Pro on 2026-10-17**, and everything below that was learned on the Band carries over: the same RFCOMM channel, framing, HiChain3 and commands for heart rate, SpO2, sleep, language, weather, faces and the daily sync. What the D3 adds lives in a **P2P data dictionary** that answered nothing — every query acknowledged, none served — until the sync **replayed Huawei Health's whole reconnect**, about thirty commands in Health's order including its country feature file; the first run after that brought 1 771 values with all 30 classes answering. From it come **cuff blood pressure** (systolic/diastolic dumbbells and every reading listed), **skin temperature** every minute, **arterial stiffness**, and the watch's **pulse-wave arrhythmia checks** — about every ten minutes through the night, counted per day exactly as the watch's own screen counts them, a not-normal check told apart by shape and word, never colour. The **ECG** comes off as the watch's own 500 Hz trace with its verdict, drawn in 5-second rows on a 0.2-second grid. Walks gain altitude in every sample and the watch's own zones, loads and recovery time, shown as the watch's after-walk screens. And **the sync answers the watch's satellite asks the way Health does**: the watch asks within seconds of a companion connecting, only for what has gone stale, and names it — fresh broadcast ephemeris is downloaded at that moment, the 3-day forecast built on the phone each night is handed over when the watch wants one, and the ionosphere ask is declined as Health declines it. The transfer token turned out to be the SHA-256 of the device's Bluetooth address. Health's account step is part of that replay; the Huawei account ID it carries is handed over from a settings task, kept only in the app's private settings, and was purged from this repository's history.


The band is spoken to directly, from a protocol worked out by watching Huawei Health talk to it and then reimplementing the whole conversation: Bluetooth **Classic RFCOMM on channel 16** (not BLE — the service is invisible to a normal scan and only `sdptool records` shows it), Huawei's `0x5A` framing with CRC16-XMODEM, the **HiChain3 bind and auth handshake**, and an AES-GCM session on top. A factory-reset band reaches a working watch face in about fifteen seconds with **no account, no cloud and no vendor app** — the phone is the companion.

**The two bands’ data is never pooled.** *(The Hume band’s sync, its report and the 「バンド比較」 comparison window were retired on 2026-12-11; its recorded data is kept. The rest of this paragraph describes the comparison as it was.)* Separate tables, separate syncs, separate reports; 「バンド比較」 put them on one time axis with the Band 11 solid above and the Hume hollow below, because two devices' metrics are not interchangeable and averaging across them would destroy the only thing the comparison is for. Device is encoded four times — track position, mark fill, row label, rail tick — and none of them is colour, so it survives greyscale and colour blindness alike. **Bland–Altman is refused by name**: its x-axis is the mean of the two devices, which is exactly the number that must not exist here.

**45 watch faces captured and installable — and one written from scratch.** The captured ones are lifted from Health's own downloads, verified against the digest the phone sent the band, and archived one ZIP per face with its preview. A grid on the phone installs any of them, reads back what the band is holding, and removes one. That last part cost a face: `0x27/0x03` tag 3 is **01 = install, 02 = DELETE**, and there is no activate command at all — the version that "activated" a face was deleting the one it had just sent.

**The band does not check the signature**, and that was measured rather than assumed: a face with one byte flipped deep inside it installs exactly as its pristine control does, digest be damned. So faces can be *made*. **相撲字時計** is ours — a clock in **勘亭流**, the brush lettering of sumo banners, painted glyph by glyph into a donor face's slots, whose minute line reads **丁度** on the hour and **半** at half past. Getting those two readings needed the line rebuilt: a slot picks the image matching its value and a tile covers what is under it, so the row is a decision list, and a centred reading makes 丁度 an exclusive-or of the two digits — which no decision list computes. 「バンドの時計」 stands the band's clock at any date and minute, so a face is looked at without waiting an hour for it.

**Walks come off the band as real GPS tracks**, decoded from a format every published description gets wrong (the header is 33 bytes, not 32 — see below for why), and handed to **白い熊 地図** — which stores the route, renders a map of it offscreen and hands back two pictures we keep. A grid of walks, each with the band's own distance and 地図's independent reading beside it, because two readings of one route are how a decoder that is subtly wrong gets caught.

**One byte in every 976 that the band writes is not data, and knowing that changed three files.** The byte at each offset that is a multiple of 976 holds that flash page's own index — 976 is also the chunk size the file service serves. It **overwrites** a byte rather than inserting one, which was tested rather than assumed: stripping those bytes back out turns a track to noise, while reading the file exactly as it arrived leaves 99.6 % of its records on the file's own one-second cadence. Three of them land in the step field of every walk and read as gaps of 1025 s, 18 s and 4865 s — an hour and thirty-eight minutes of standing still that never happened, which is why a 29-minute walk decoded as 2 h 08 m for a week. With the stamps understood, every walk's span lands on the band's own duration within a second or two, the sleep reader recovers a stamped duration from the night's own arithmetic instead of losing the night, and the per-beat RR file reads **267 records against 264**, its quality column coming back as exactly {100, 50, 0}. It is the band's stamp and not our transfer's: `rrisqi_data.bin` comes through the identical code path and carries none. It also settles the GPS header that "every published description gets wrong" — byte 0 is page 0's index, landing on a header byte that is zero anyway.

**It serves the band its own satellite data, with no Huawei account anywhere.** `huawei.gnss` is the one place where the band drives and the phone answers: it raises a request, names what it wants, and pulls over a second service in an order we do not choose. Broadcast ephemeris comes from an open Huawei endpoint — no token, no signature — is unpacked from gzip and served on demand; asked while an Outdoor Walk was starting, the band took our own 7403-byte RTCM file 39 seconds after the watch opened. The band asks for **two different things**: its Update button wants the *predicted* set, signed with a credential Huawei issues at runtime to Health's own package and certificate; when it actually needs a fix it asks for broadcast ephemeris instead, which can be refreshed freely and forever. Huawei's predicted endpoint is therefore closed to us — so `scripts/pgnss-build.py` **builds the predicted set instead**, fitting CODE's free five-day orbit prediction to Kepler element sets against the band's own propagator and writing the EEV2 layout byte-for-byte. Verified against the precise orbit at **GPS median 0.03 m, Galileo 0.03 m**. With a set alive the band fixes in about **8 s**; forty-one minutes after one expired, with fresh broadcast ephemeris served the moment it asked, the same walk took **582 s** — and on a set that had quietly gone four days stale, **1135 s**, which is why a wholly expired set is now refused rather than handed over: the band takes one, marks its data current, and stops asking for the broadcast file it could still use. The build **reads its own output back** before calling itself done, records `NOT REBUILT — <reason>` on any run that did not really rebuild, and raises a magenta banner on the panel whenever nothing reached the band — because the failure that cost those four days was a build that threw on a header line while the panel still read “done”. **And the file that actually decides the fix is the almanac, not the ephemeris.** The predicted set graded at 0.11 m while the band took two minutes to find itself: the almanac says *which* satellites to look for and roughly where, and the ephemeris only matters once one has been found. Ours was carrying Huawei's captured BeiDou records forward without the Earth-rotation term — `ωe·604800 = 44.1027 rad` is not a multiple of 2π, so it folds to **6.904° per week** of gap to a packaged capture, and five satellites walked east a little further every Sunday until the geostationaries were 27.6° off station, which is 20 000 km. Corrected, the same walk fixed in **8 s** on a set generated end to end, with only QZSS still Huawei's. The geostationaries are now checked against their **published station longitudes** — no orbit product, no fixture, no network — and a build that puts one off its station is **refused rather than written**, because a set the band accepts and then searches the wrong sky with is worse than none. **And what decays across a window is the CLOCK, not the orbit.** Graded against CODE's own final observed orbits over a whole 72-hour window, our shipped orbits go from 0.3–0.4 m at the start to **1.0–1.5 m at the end** — metre-class for three days, for the three constellations CODE supplies. The clocks over the same span go from 1–9 m to **5–27 m median**, with Galileo's 95th percentile at 132 m on day three, growing monotonically in every six-hour bucket the way a straight line's error does. That is not ours to fit away: the clock is a line through the product's own clock, so the error is CODE's prediction error, and nothing free predicts clocks better across three days. It is bounded by rebuilding, not by better arithmetic — which is also why the orbit-model work this project kept circling was dropped: it was aimed at a decay the measurement says is not there. **And a satellite that will not encode is dropped rather than fatal**: `NaN > 50` is false, so a non-finite fit once walked through every bound and killed the build in the encoder, three times in one morning. **And the last thing to learn was that none of that matters if the band never receives it.** A set built on 2026-09-18 was perfect — every almanac in it published that same day — and the transfer after it moved **zero bytes**, so the band went on wearing a set whose window had closed the previous afternoon and fixed the slow way for four days while the phone reported itself in perfect health. Every record this feature kept was about the phone: what it built, what it offered. What the band *accepted*, and until when that forecast is good, was written nowhere. Now `served-log.txt` keeps one line per transfer — a failure as loudly as a success — `band-holds.txt` remembers the window the band actually took, and the panel warns about **the band's** forecast rather than the phone's. Run the same transfer again with the same bytes and the band asks within 6 seconds and fixes in **8**. **And the phone now says how long that forecast is good for, out loud, in days and hours** — the moment the band accepts a set, with two exact alarms behind it, twelve hours before the end and at it; tapping the notification opens the whole thing full-screen. The band's own countdown is **not** our window: it counts 72 hours from the moment it *took* the set, measured to the minute, so it over-claims by exactly the delay between building a set and handing one over — under two hours in a single run, a whole day when a set built on Thursday reaches the band on Friday. Both numbers are printed side by side with the reason they differ. And **a build that fails no longer passes for a fresh set**: the run that lost four days died on a DNS lookup, walked on to the transfer anyway, handed the band the previous set and announced success. The serve refuses while a build failure is standing, never overwrites that failure with silence, and takes a freshness bar from the caller — a run that has just built a set holds 72 hours, so materially less means the build did not happen. **And the almanac is measured in kilometres now, not dated in days.** An age was always a proxy for the thing that matters, and on 2026-09-25 the proxy failed: a build shipped a Galileo almanac published three days earlier whose worst satellite sat **2 227 km** from where that same set's own ephemeris put it, against 96 km for a current one — the band searched the wrong sky and there was no fix before the walk, with everything needed to say so already on the phone and nothing measuring it. Each Keplerian almanac is now propagated with **the receiver's own broadcast formula** and differenced against **CODE's precise orbit** at the start, middle and end of the window, scored on the worst; a healthy two-day-old almanac measures **2 km** for GPS and **52 km** for Galileo, so the scale separates cleanly from the failure. The distance sits beside the age on the panel, in the summary, and in **every `built-log.txt` line** — the line actually read after a bad walk — and a *current* almanac that places badly raises its own alert, which the age gate would have waved through. GLONASS keeps the bare age rather than borrowing a number: its almanac is not Keplerian, and a figure produced by pretending otherwise would be worse than none. **And when the publisher has simply not published yet, the phone keeps looking.** A daily source and a build at half past seven is a race nobody should have to run by hand, so the panel offers — only while the almanac is actually stale — a background search that checks every 30 minutes for up to 24 hours and says the moment something newer appears, with the rebuild one tap from the news. It does not rebuild by itself: a build is ten minutes of radio and then wants 白い熊 at the band. Its first name, 「新しい概略暦を待つ」, read as sit-and-do-nothing and was the opposite of what it does, so every string it owns names the cadence and its ongoing notification carries a **stop button** — a search that can only be called off from a panel three taps away is one nobody can call off.

**Weather reaches the band because the forecast is part of the push.** The band treats the current-weather push and the forecast as **one record** — send an invalid forecast and it discards the reading with it, silently, having already answered the push with a success code. And the forecast is refused unless it carries **exactly 24 hourly entries and at least 8 daily ones**. This app had always sent one of each, so every forecast it ever produced was thrown away and the reading went with it, while the task reported success. The band's reply is now read and a refusal (`115001`) fails the task loudly. The condition icons were mapped by pushing sweeps that printed each code as its own temperature and photographing the result — which also overturned two of its own earlier readings: the band has **no sleet or hail icon at all**, and both words now fall to the nearest real family with the code saying so.

**One page drives the whole band.** 「健康 -- [727]」 opens a native board of sixteen cards — sync, the report, walks, watch faces, satellites, weather, sensors, language, pairing, diagnostics — each a picture over a yellow button, in the order the band is actually used. A card hands its task over and closes, because a launcher that stays in front of what it launched is in the way; sync is the exception and opens a dialog — idle until a pill is pressed (an ordinary sync, walks and lifting, a full sync, or just the sync state), then its live phase lines run inside a yellow-framed portal over a step bar and an overall bar, so fifty seconds of reading the watch is never a frozen 0 %.

**Every night gets a score, and the score shows its working.** The night table's first column is a 0–100 for each night: every graded cell of the row turned into points by its own colour step and weighted, so a score never disagrees with the colours beside it, and a night missing cells is marked partial — or refused outright below half the weight — rather than guessed. The weights are 白い熊's: a page of sliders, one per cell, each with its default and the evidence behind it, a link to that cell's own history, and a way back to the defaults. What keeps that from being taste is the line at the top — the score's **rank correlation with how 白い熊 actually woke**, with its 95 % interval and the number of nights, moving live as a slider is dragged. A *suggest* pill proposes weights from those ratings, deliberately shrunk halfway to the defaults because eighty nights against thirteen weights would otherwise fit the noise. How you woke is never a component: it is what the score is checked against. And the 回復 card still **counts** markers outside usual rather than trusting the score, because the count is the only composite with published operating points.

**The band's language can be set, and cannot be read — both of which took finding out.** The band has no language menu: the companion owns the setting and pushes it, which is why a trip to another phone left this one in English. Pushing it turns out to work only *immediately after the companion announces itself* — sent on its own, the band returns its ordinary success code and changes nothing, which is a failure that reports itself as a success. And it cannot be asked what language it is in: the locale service has no read, and a sweep of **all 127 product-info tags returns 34 fields with no language among them**. So the dialog says what this phone last set, says plainly that the band has no way to answer, and offers **both languages side by side** — the only correct shape, since "switch to the other one" would have to know which one it is in.

**And it is honest about what it does not know.** Every Huawei filter and gate ships **off** — a Hampel filter pointed at an uncharacterised signal manufactures rejections, and drawing ✕ marks on day one would be inventing evidence. `rrisqi_data.bin` holds ten float fields per window, and **seven of the ten are now named** — it is a standard HRV panel: the SD of heart rate, the RR range, RMSSD, the mean RR interval that reproduces Health's heart rate at 2.15 bpm RMSE, the Poincaré SD1/SD2 ratio, and HF and LF power. Each was claimed only on a **scale-free fit whose constant came out at 1**, never on a correlation — on data this collinear a correlation proves nothing, which is how two earlier readings of the remaining fields came to be wrong and were withdrawn. The last three stay unnamed with their ranges recorded.

---

### 🩺 「健康」 — a Hume Band V2 the vendor app cannot match
> **Retired on 2026-12-11.** The Hume band is no longer used: its sync (`band.sync`), its search (`band.scan`), its report window (`band.charts`), the language pill and the two-band comparison (`band.compare`) were removed. Everything it recorded is kept: the `band_*` tables and the settings stay in the database and in every backup, the JSONL archive stays on disk where it was written, and the nights before the Huawei watch still appear in 「健康（Huawei）」. What follows describes the feature as it was.

The band's whole history, decoded from its own BLE protocol and kept in a database you own. A `band.sync` action pulls heart rate, HRV, blood oxygen, temperature, sleep, steps, calories and distance over GATT; an auto-sync profile runs every four hours; and an append-only JSONL archive means nothing is ever silently overwritten. The buffer depth is **measured, not assumed** — the band ignores the date you ask for and returns its whole ring buffer, so the oldest record it hands back *is* the floor, and the app warns only when a sync could not go through and the headroom is genuinely running out.

「健康」 opens as its own fullscreen window from a task. A sync header with live per-stream progress and **the band's own charge** (printed with the age of the reading, because the band only answers while a sync is connected), a **健康指数** whose every breakpoint and weight is printed on screen, then full-width cards — 歩数, 睡眠, 体温, 心拍, 血圧, 血中酸素, バンド状態指数 — each tapping through to a full-screen view that opens on 24 hours and pinch-zooms across the entire archive. **Long-press any card and one crosshair reads every chart at the same instant** ("heart rate spiked at 03:12 — was I in REM, and did my oxygen dip?"), and it refuses to answer inside a gap rather than inventing a reading. **Long-press and drag across a chart to mark a stretch of time and total it** — steps are summed, because "how many did that walk come to" is the question a step chart provokes and the fixed 1h/6h/24h chips cannot answer it; every other metric reports mean and range instead, since the sum of a heart rate is not a quantity. Underneath each chart, a day-by-day table; under sleep, every recorded night with its extent, duration and four stages.

Four renderers do the drawing — hourly **capsules** spanning each hour's real min and max, blood-pressure **dumbbells** on one shared mmHg axis, a **hypnogram** stepped between raw stage codes with nothing interpolated, and step **bars** where a zero-height bar is a real measurement. The pipeline never averages: outliers are **flagged, never replaced**, and the ✕ marks stay reachable so the chart can prove what it dropped. **Thirty-five chart knobs** (heights, mark weights, opacities, line shape, eleven series colours) live beside the rest of the appearance settings with a live preview that runs the real renderers — and an on-device port of the colour-blindness and contrast validator that says so when a palette stops being readable.

**Read it in either language, and switch without leaving it.** Every title, band ladder and info sheet in 「健康」 follows a setting that is independent of the device locale, so the tables can be read in English on a Japanese phone. A **日本語／英語** pill on every page of the report — the sync line, 運動と回復, and each individual page from 睡眠 to 健康指数 — flips it in place. It does not write the preference behind the setting's back: it rewrites the value in `健康の設定 -- [727][01]`, saves that task and **runs** it, so the task, the global and the window can never disagree — and the task is found by the variable it defines rather than by its name, so renaming it does not break the pill.

**And it can find a band it has never met.** A sync connects by MAC alone — no pairing, no authentication — so a replaced or factory-reset band changes its address and every sync afterwards fails silently, with nothing on the phone able to say what the new address is. `band.scan` listens for eight seconds with **no scan filter** (filtering on the band's `fff0` service is the obvious shortcut and a trap: a band that keeps its service UUID out of the advertisement would look exactly like an empty room), then connects to the strongest candidates and checks for `fff0`/`fff6`/`fff7` — the same gate a sync passes through, and the only conclusive test there is. It all happens in **one window**: devices appear one by one as they are heard, ranked so the band cannot end up eighth, and when the scan finishes that same window becomes the report rather than handing over to a dialog. **中止** stops the radio without closing it, for when what you wanted is already on screen. Only *confirmed* is presented as a fact, the evidence is printed beside every verdict, and nothing writes the address into a setting — an automation that silently re-pointed a health archive at a passing wristband would be a bad idea.

And it is honest about the hardware. Forensic analysis of 2 131 records established that **four of the band's fields are not measurements**: the byte labelled HRV is a device state index (74 % of its variance fixed by two firmware flags, positively correlated with heart rate, carrying no sleep-stage information), blood pressure is generated inside a ±10 mmHg clamp, and "stress"/"vascular age" are a lookup on the same byte. They are drawn where they are still interesting, labelled for what they are, and kept out of the index — with the evidence in the info panel rather than a shrug.

### 🌙 回復 — last night against your own normal, and a scale one reader can actually read
No readiness percentage, deliberately. Not one commercial readiness composite has ever been validated against an outcome — the single positive study of WHOOP Recovery was written by six WHOOP employees — and randomised *sham* "you slept badly" feedback measurably degrades how people appraise their day (d = 0.55–0.79). The only composite shape with published support is a **count**: ≥2 of 3 criteria elevated reached 92 % positive predictive value for detecting overreaching, against ≥85 % for each alone. So the card counts how many markers are outside **your** usual range, names them, and prints every marker's number beside its usual band — because across five experiments with 5 780 participants an explicit numeric range cost almost nothing in trust where a verbal hedge cost a great deal.

Behind it, 運動と回復 keeps every night and every rating: a calendar of the last month and a half, and a table of the lot. The calendar is a **fixed window that scrolls** — seven Monday-aligned weeks in a card of fixed height, opening at the bottom on today — so the screen below it stops moving as the weeks accumulate, and every month opens with a yellow rule carrying its name. In Japanese that name is the **imperial year in kanji numerals** — 令和八年 八月, 元年 for the first year of an era — the same rendering the sister calendar fork prints. Because the rule carries the year, the lines beneath it no longer have to, which is exactly the width the date column needed on a folded panel. The measured columns are graded twice over and never conflated — 実睡眠 and 夜間心拍 against **published reference ranges** (the NSF/AASM sleep consensus; Jensen's resting-rate decades), 皮膚温 against **your own nights only**, because a wrist sensor correlates with the room at r = 0.961 and an absolute threshold would be grading your bedroom. Tap the ⓘ and every rung is there: the exact cut points that land a night on it, and the paper that put them there. **Every night there is editable** — a tile or a table line opens a picker that names the night in full and files the 1–5 against it, so a morning away from the phone is a hole that can still be filled and a step tapped wrong can be corrected. A rating entered three weeks late counts exactly like one entered that morning; a night with nothing measured on it still has a tile to tap.

**The 1–5 scale itself was measured before it was drawn.** 白い熊 is red-green colour-blind, so a ladder separated by hue is a ladder they cannot read — and the first attempt was exactly that. The replacement runs **1 = best … 5 = worst** in yellow, blue, emerald, orange-red and dark red, chosen over six rounds against an on-device port of the Machado–Oliveira–Fernandes CVD transforms, with every candidate's separation computed before anything was rendered. What that ruled out is recorded in the source, because it is the part that would otherwise be re-proposed: pure green cannot sit beside pure yellow (ΔE 3.5 under deuteranopia), violet cannot sit beside blue, and a light red collides with the *green*, not the red. The worst two steps are one colour getting darker rather than two hues, so the bad end is read by lightness — which no colour deficiency touches — and the 健康指数's component bars are banded on the index's own cut points in the same five colours, so a bar, a table cell and a calendar tile saying the same thing look the same.

### 📝 A note on every day, and 機能訓練

A 1–5 says a night was bad; it cannot say **why**, and by the time the reason matters — a month
later, reading a run of 4s in the grid — it is gone. So every morning takes a written note beside its
rating, reachable from the report, from any calendar tile and from any table line, and every walk,
lift and rehab session takes one too — a walk along with a **stop count** in a black pill with a
yellow number, answerable in one tap from the grid itself rather than by opening the session. Each
calendar writes its own note file, keyed by the day, because all of them are keyed alike and one
shared file would have "why I did not walk" overwrite "why I did not lift"; every one of them is
named in the backup, so a note survives a restore. **A day with nothing on it can be written on** —
the day with no walk in it is the one worth explaining — and the tile then carries the same mark a
session's own note gives it, in its top-right corner, beside the session count in its top-left. That
mark brings its own **black ground and yellow ring**, the same livery as the stop pill: a bare glyph
took its contrast from whichever of the five scale colours it happened to land on, which made it a
thing to hunt for on the good days and invisible on the best ones. Blank saves delete, one pill
either way — the pattern comes over unchanged from 白い熊 応用管理 and
白い熊 考直, because a control learned once should not have to be learned again.

**機能訓練** sits directly under the morning rating, because both are things only 白い熊 can answer
and both are worth nothing if the day passes unanswered. It is a tick per calendar day on a
calendar, not a counter: what matters about rehab is the **run**, and a number cannot show a gap.
The card is a two-week cut-out of exactly the calendar its own page draws — one record, sliced twice,
so the two can never disagree — and the appearance was chosen from ten rendered options rather than
argued about: every day a filled cell, the done ones bright, the weekend given real air either side
of its rule. There is deliberately **no red**; a missed day is a gap, not an error.

### 🌙 The night table, and what a colour is allowed to mean

Fourteen columns now — date, **skin temperature**, how you woke, night HR,
**going-to-bed HR**, **the night's HR swing**, **the night's curve**, asleep, **deep**,
**deep+REM**, **lowest HR**, **HRV (RMSSD)**, **breathing** and **SpO₂** — in one horizontal scroll,
every cell one line, sized against the device's real font scale rather than the default. Skin
temperature left the table while the Band 11 Pro, which had no sensor, was the band, and came back
**first** with the Watch D3: graded 1–5 against your own nights only, yellow for the first five
nights while there is no baseline yet, and only ever a sign when it is warmer.

**One of those columns draws instead of printing.** A swing in bpm is not
heart-rate-through-the-night: 14 bpm that fell early and 14 bpm that rose at four in the morning are
the same number and different nights, which is why the report draws a curve rather than printing the
swing. So the table carries the curve itself, one small line per row, scored by its **descent** —
how far that night's fall came short of the usual one — and deliberately **not** by the swing beside
it, because a swing cannot tell a fall from a rise. The first version was coloured by the swing and
drew a night that never fell in ordinary blue while the report's own bar for the same night was dark
red; two numbers for one quantity is the failure this project trips over most, and the two screens
now share one function.

**HRV is the reason the Huawei experiment happened.** The Hume band reported an "HRV" that turned out
to be a device-state index and never sent a beat-to-beat interval in its life; this band records a
~56-second analysis window every few minutes, and its RMSSD is checked against the band's own
per-beat series. Only the windows Huawei Health itself would publish are used.

Every column carries a colour, and **not all against the same thing** — the ⓘ panel says which is
which. The low and the blood oxygen ride published ladders, with their caveats stated where they can
be read: a sleeping floor necessarily sits below a daytime resting rate, and a wrist oximeter's error
is about twice the swing it measures. Deep, deep+REM and RMSSD are banded **within-person**, because
no published ladder fits them — this band's "deep" runs 30–40 % of sleep where the literature's N3 is
13–23 %, so an absolute scale would call every night ever recorded extreme. And none of the five is
**counted**: the headline still counts three markers, and a colour says where a value sits, never
that the night was adverse.

### 🔔 通知明滅 — the notification wakedance
A per-app coloured **edge-light** for incoming notifications. Screen-on, a frame blinks in the app's colour. **Screen-off, it wakes the device *over the lockscreen* and rotates through every unread app** (colour + sender + preview), then sleeps — repeating on a sub-minute timer. It survives EMUI's aggressive service-reaping with a `SCREEN_BRIGHT` wakelock, draw-before-wake, an opaque show-when-locked Activity, and a clean self-sleep. Powered by new engine primitives: a **`sec_tick`** sub-minute trigger, `state.get screen`, and `wake` / `screen.off`.

### ❄️ Freeze / Unfreeze + the launcher-task generator
**Freeze App** and **Unfreeze App** apply and lift the strongest lock the phone has. Where [白い熊 雫](https://github.com/ShiroiKuma0/shiroikuma-shizuku) is the Device Owner and delegates package access, a freeze is a real **device-policy suspension** — filed under the owner's admin, so no shell command can undo it — and needs no Shizuku at all; otherwise it falls back to `pm disable-user`, and the run log names the gates that landed. A freeze applies the same **four gates** 白い熊 応用管理 does — force-stop, the policy suspension, `pm disable-user`, and the policy **hide** — so an app re-frozen from a bubble is exactly as held as it was found. Unfreeze clears all four, **unhiding first**: a hidden package reads as *not installed* to every lookup, which is what a thaw has to fix before it can do anything else. Success is reported only from a fresh read of the package, never from an exit code, and a defrost that fails names the missing power — the delegation, or Shizuku — rather than saying a lock is still held. `shiroikuma.shizuku`, `shiroikuma.oyokanri` and this app itself are refused outright. The **Make Launcher Tasks** action pops a **near-fullscreen multi-select grid of app-icon tiles** (all installed user apps, *including frozen ones*) — each tile shows the **package id under a bold label**, search matches **name or id**, and a ⚙ panel makes icon size, both text sizes, bold, and grid padding **settable and persistent** — and, on OK, writes one **unfreeze-then-launch** task per chosen app into a project group — re-sorted alphabetically on every run, with no duplicates. Each generated task takes the app's own icon, and whether it drops a re-freeze bubble is the roster's call, not the generator's. **An app is identified by its package, never by its label** — four of the Rovio games installed here answer to `Angry Birds`, so a name-based duplicate check skipped every one after the first and reported success having created nothing, with a UNIQUE (project, name) index waiting behind it. A name already taken in the project is qualified with the package instead, and the grid opens with every app that already has a task **pre-ticked and listed first** — a reading, not a switch: leaving a tick on creates nothing twice, and taking one off deletes nothing. **The new tasks land on the clipboard**, and [白い熊 雷起動盤](https://github.com/ShiroiKuma0/shiroikuma-raikidoban)'s 「貼り付け」 add item turns them straight into launcher shortcuts — icon, name and all — without opening the shortcut picker; **Copy Launcher Shortcut** does the same for any launcher task made earlier, one tap in the same grid.

### 🫧 Freeze bubbles — re-freeze from the Desktop, on terms the workspace sets
A port of the Tasker 凍結 融解 idea that has since been turned inside out. Running a launcher task drops a small **draggable bubble**, shown **only while your home launcher (the Desktop) is in the foreground** — nowhere else, so nothing intrudes while you work. **Tap to freeze and dismiss, long-tap to just dismiss, ↗ to reopen.** Bubbles survive reboots, keep their position relative to the top-right edge across rotation and fold, and are styleable (icon size, roundness, label size/weight/font) with a live preview.

**What a bubble DOES is not in the app.** Each gesture resolves a **named workspace task** — `凍結泡 ⇨ 凍結`, `⇨ 捨てる`, `⇨ 起動` — run with the app's package, label and freeze set as per-invocation variables, and a per-app `<App> ⇦ 凍結` task overrides the first of them. The *existence* of that task is the whole override: nothing to enable, nothing to list, and it is readable in the workspace rather than compiled in. Each gesture keeps a built-in fallback, so a renamed task degrades instead of turning a bubble into a control that retires itself and does nothing.

**What a bubble freezes is read off the task that thawed it** — every package, not just the first. A launcher that thaws a banking app's companion before the app itself re-freezes both, and the pair can never drift from the launch behaviour it mirrors. **Which apps get a bubble** is an ordinary setting, `%Toketsu_Bubbles`, published by the project's 01 task and ticked in a picker that writes back to it. `bubble.freeze_add` / `_remove` / `_clear` let a task queue or retire one directly. The three apps that keep the automation running can never get a bubble, guarded in the single place every producer passes through.

### ⚡ Flash bubbles — the flashing apps, one tap away
The 通知明滅 layer's Desktop face. While an app's notification is edge-flashing, its **icon appears down the LEFT edge of your home launcher** (the freeze bubbles' mirror — the two stacks never mix), with a single **全消灯 kill-all icon** pinned below the stack; each newly flashing app slots in above it and pushes it back to the bottom. **Tap** an icon to open the app and kill its flash; **long-tap** to kill the flash — and dismiss the app's notification — without opening it; both gestures are **settable** (open + kill / kill only / open only / dismiss only), as are the kill tasks themselves, so the layer stays generic. The kill-all icon's tap does exactly what tapping the flash-ongoing notification does — and deliberately leaves the per-app icons standing, so you still see what demanded attention. Driven from tasks via five `bubble.*` actions; the per-app kill runs the workspace's own 消灯 task with the bubble's package injected per-invocation.

### 🔗 Home-screen task shortcuts + custom icons
Drop any task onto the home screen as a **one-tap shortcut**. Long-press the launcher → *Shortcuts* → **白い熊 自由作業盤** opens a **floating picker dialog** (a tall, yellow-framed card over a dimmed home screen): each project unfolds into its **groups as bordered folder-boxes** — so a folded group reads as a closed box, never as a parent of the loose tasks below — then its ungrouped tasks, with order preserved and a *Cancel* button at the bottom. Pick a task and it lands as a shortcut that runs it directly — or use the in-task **Pin to home screen**. Give each task its own **icon** from an **installed app**, a **picture**, an **emoji**, or a **song's embedded album art** (pick an mp3/ogg/flac/m4a) — each *snapshotted to a PNG* the moment you pick it, so it keeps showing even if the source is deleted or its app is frozen. The icon appears on the task card (folded and unfolded) and is **baked into the shortcut**; tasks with no icon fall back to the app icon. **Tap a task's icon in the list** to change it without opening the editor. Icons even **travel inside JSON exports**, re-materializing on another device. The picker's font, spacing, indent, icon size and folder-box look are all tunable under *UI customization → Shortcut picker* — and the three that matter at arm's length are also **settable from a task**: `SHORTCUT_PICKER_ITEM_SP`, `SHORTCUT_PICKER_ICON_DP` and `SHORTCUT_PICKER_PAD_DP`, published by any 01 settings task. The icon has its own size at last; it used to be the font size plus six, so asking for a bigger icon meant asking for bigger type.

### 🕐 The kanji clock (時間と日付) + 相撲字時計
A fully app-driven port of 白い熊's Tasker spoken-kanji clock: calc tasks compose the time and date into variables, **勘亭流-font** home-screen widgets render them, a **per-minute trigger** refreshes them, and live WiFi / Airplane / Battery widgets read device state (with Shizuku toggles). Its companion **相撲字時計** is a **fold-aware over-lockscreen overlay clock** in **相撲字 (sumo-script)** style: **folded / semi-folded / unfolded** layouts swap automatically with the device's fold state (published as **`%FOLD`** by a HALL-sensor `fold` context), the time is centre-anchored on the wide layouts, and the overlay is **touch-through**. An **app-multiselect picker** chooses which apps hide it.

### 🗂️ Projects, scoped variables & foldable groups
Case-based **variable scoping that survives reboots** — `%ALLCAPS` super-global, `%MixedCase` project-global, `%lowercase` task-local — plus **projects** that file profiles, tasks, scenes and widgets, and **foldable, nestable groups** with drag-and-drop on every tab, per-tab search, and per-tab sorting. The **Variables tab** styles each var like the action editor (blue name, bold value, one line, all sizes/colours settable), folds into **per-scope sections** with live counts and **project-filter pills**, and carries a **"Clean up dead globals"** analyzer that finds and sweeps shadow-copies, orphans, and **dangling** project-globals (rows left behind by a deleted project) — with hard guards that keep a project-scoped name from ever leaking into the global bucket.

### ⚙️ A capability-aware action editor + workspace health marks
Every action carries a **live status pill**: red, with a one-tap **deep-link to the exact Settings screen**, when its required permission/service isn't set up; hidden when it is — checked against the *same* state the Setup tab uses (accessibility, Shizuku — verified **binder-up and granted**, not merely installed — modify-settings, overlay, Do-Not-Disturb, notifications), re-evaluated every time the app resumes. Any task that **cannot run right now** (an unsupported action, or a blocking permission that's really missing) gets a **red ❗ that propagates all the way up**: task row → project filter chips → the Tasks icon in the nav bar — and profiles inherit the mark from the task they run, up to the Profiles nav icon. The **Setup tab opens with a Task-health card** listing every blocked task and exactly what it's missing (one-tap jump to Tasks), so startup breakage is visible from the top level without opening anything. An **app-package** field type lets you type a package / `%variable` *or* pick from an installed-apps list. Build action lists fast: **long-press to multi-select** actions, then **clone / copy / cut / delete** them — with **paste before / after** and an **app-wide clipboard** that moves actions **between** tasks. **Every argument an action reads has a field** — Show Scene's nine placement knobs (edge inset, vertical centre, the strip fractions, fullscreen / full-width / over-lockscreen) were previously reachable only by hand-writing a bundle's JSON — and **an argument no form declares now survives a save** instead of being dropped by the act of opening the action, which used to turn a targeted Hide Scene into "dismiss every scene".

### 🛑 An exit that actually exits — and a live inventory of what's running
An automation app is the hardest kind to switch off: stopping the engine achieves nothing when a
Doze-exempt per-minute alarm resurrects it, and the accessibility and notification-listener services are
bound by the *system*, so the process returns within seconds however it is killed. **Exit app fully**
(top-bar ⋮) does it properly. It runs your own teardown tasks — a **Run on exit** list mirroring **Run on
start**, so the app never has to know a project name — then shows you **everything still live** and only
tears down once you confirm. The report comes *before* the shutdown on purpose: a dialog raised after the
app is gone can't be read, and its whole value is naming what should already have stopped. It lands in
the run log too.

Then a **persisted stop flag** holds the line: the resurrect alarm, boot, the quick-settings tile, widget
and shortcut taps, notification buttons, sister-app token intents and the adb bridge all *decline* while
it's set — each writing a `停止中 — refused …` row, so a refused trigger stays debuggable instead of
silently missing. The accessibility service goes **dormant rather than disabled** (disabling would drop
the grant and cost a trip through system settings) and the notification listener unbinds while *keeping*
its grant, rebinding silently on next open. Widgets keep rendering from persisted globals throughout — a
stopped app can be woken to **draw**, never to **run**. Opening the app lifts it; so does a reboot, unless
**Start engine on boot** is off.

The same inventory powers a **Live now** section on the Monitor tab — in-flight tasks, scene overlays,
bubbles, the progress panel, the engine itself, each row stoppable on the spot. Because the moment you
want to look at something that shouldn't be running is rarely the moment you want to quit.

### 🔗 Robust by-name linking & imports
Everything links by **name**, not by fragile ids: `scene.show`/`scene.hide` resolve a scene by **`(project, name)`**, and a scene's button/slider/gesture actions resolve their task **by name** too — so re-importing a bundle or recreating a task never silently breaks a link. Imports **overwrite in place** (a re-import keeps each item's id, group and notes), and item names are **unique within a project** (enforced in the editors and at the DB level).

### 🔥 Living overlays — the charging fire
Scene overlays that are genuinely alive, and free when you can't see them. The **battery line** bursts into a **charging fire**: two red comets glide in from the ends, collide mid-line in a bloom, and breathe back out — red star-glints twinkling at the tips, embers spraying and raining below the line, and a lingering "residual fire" trail where a comet just passed. Everything is strictly **screen-off gated**: overlays stop computing the instant the display goes dark (opt-in per scene, so over-lockscreen effects keep working).

A panel can also **follow the fold**: *Stretch to screen width* gives a tap-through card the full width of whichever screen the Mate XT is showing, re-sized as it folds and unfolds, and shrinks it to fit when the screen is shorter than the scene. HTML panels take new variable values **in place** instead of reloading, so a panel showing a running job stays exactly where it was scrolled.

### 🎵 白い熊 音楽 — the music-player pairing
The `音楽端灯` project pairs the workspace with the **白い熊 音楽** player (`shiroikuma.ongaku`, the Felicity fork) through a clean two-way contract: the player broadcasts **play-state and track changes** (title, artist, path, favorite) into `%INTENT_*` variables, and overlay **良 / 削除 buttons** — shown only while the player is foreground and playing — fire its **automation intents**: toggle-favorite, and a **confirmed delete** (song title + artist in the dialog) that lets the player itself skip, SAF-delete the file, and clean its library. Named **play-playlist tasks** (start playlist X, optionally at track Y) work from home-screen shortcuts. The audio-reactive **edge meteors that used to live here now render natively inside 白い熊 音楽** — beat-locked from the player's own decoder tap (sample-accurate, works under Android Auto and Bluetooth offload) — so this app no longer holds an audio `Visualizer` at all, and playback audio offload is never blocked.

### 🧩 共有アプリ工房 — per-app share-sheet tiles
EMUI's share sheet renders **one tile per package**, so every share entry point this app exposed collapsed under its single tile. The workaround: give each share target **its own installed package** — a tiny **relay APK generated, signed, and installed entirely on the phone**, no PC rebuild. A fixed relay stub (dex + `resources.arsc` + a binary-manifest template in assets) is specialised per target by rebuilding the manifest string pool, swapping the icon, and assembling a hand-rolled aligned zip, then **apksig-signed with an on-device software key** and installed over a Shizuku streaming session. The relay forwards the share to the app, which **unfreezes the target**, hands off the content, and drops a re-freeze bubble. Manage targets in **共有アプリ工房** (add a frozen-inclusive app, set its tile name + icon, Generate / Reinstall / Remove); icons can come from another app's activity icons, an **installed icon pack**, or curated framework drawables.

### 🌐 System language switch — backup-guarded
A one-tap **ja ⇄ en system-locale toggle** (root-less, via `CHANGE_CONFIGURATION` + hidden `updatePersistentConfiguration`) that **reorders** the locale list so every other installed language survives — a naive replace once dropped English. Because a locale change on EMUI once **recreated `contacts2.db` empty and wiped every contact**, the switch is **guarded**: it first backs up all contacts via the sister app `白い熊 連絡先` and proceeds **only** if it gets an `OK:` back — otherwise it buzzes, shows a modal, and refuses to switch. The verify round-trip uses a new **`reply_via=receiver`** Send Intent mode: a **binder-free cross-app reply channel** (plain string extras out, a correlated reply broadcast back to an exported receiver) that works where EMUI drops broadcasts carrying a live `ResultReceiver`/`PendingIntent`. On-tap it shows an immediate flash and a persistent "backing up…" notification through the wait.

### 🪟 Split screen and floating window — Huawei's gestures, without Huawei Home
Huawei's swipe-up-left (split screen) and swipe-up-right (floating window) live inside Huawei Home and vanish with any other launcher. The edge bars bring them back: flick **↖** or **↗** from the bottom centre — a short flick is enough — and `window.mode` moves the app you are looking at into the left half or a floating window through Shizuku, **its task kept as it was**. For a split, the app chooser then opens **in the right half itself**, and the app you pick fills it; a chooser that gets hidden cancels at once rather than locking the gesture.

---

### 💾 Full app-state Export/Import — one ZIP, everything settable
The UI page opens with a Kōjiki-style **Export/Import** section: a settable **export directory** (red until set, then yellow, with a live "Last export:" line queried on page open) and a category panel — **Workspace programming** (projects · tasks · profiles · scenes · variables, as the standard full JSON), UI theme + font files, widgets, bubbles, app settings, share tiles, and task icons — each an independent **plain-JSON entry in one ZIP** that merges on import (never wipes). ArcaneChat-style pill buttons, black-yellow result dialogs that **close the whole chain** on success, a **Restart now / Later** choice after import — and the ordinary "+" → Import JSON… flow **accepts the ZIP itself**, importing its workspace entry like the plain export.

### 🗄️ One-tap backup of **every** sister app (保存復元)
The same export runs **headlessly, for every 白い熊 app at once** — and the whole job now lives in one
window that carries it from choosing to reporting.

**It opens as a plan, not a launch.** Every app in the roster is a ticked row; unfold one and its own
items are listed with the app's labels and sub-option indentation, ticked as that app's saved
selection has them. Deselect a whole app, drop a single item, or add one the saved selection leaves
out — with select/deselect-all at both levels. The choice applies to *this run only*; the saved
per-app selections are never touched.

**「個別保存」 opens that same plan with nothing chosen** — for the times you want one or two apps and
not the roster. Tick them, press 保存開始; their items come already ticked from what each app has saved.
A pill above the list shows where the run will write, and tapping it turns the panel into a folder
browser: whatever you pick holds **for that run only**, leaving the configured export directory alone.

**Then the same window becomes the run.** Two auto-following panes — the apps on top, the current
app's items below — with the running row parked five lines down so finished work stays in view,
finished rows ticked and dimmed, and real counts throughout (「アプリ 7/33」, and the app's own
「書籍 1234/8942」 or 「512 MB / 4.2 GB」 — never a percentage), relayed by broadcast while it works.
Which row lights up comes from the app itself — the category id it names as it writes it — so the
marker and the counter under it are always the same thing, and every row the run has passed is ticked.
**中止** stops it within a second — it abandons the reply it was waiting on *and* tells the app to stop,
so the export deletes its half-written archive instead of finishing a backup you cancelled. The whole
window is an ordinary Activity: Home puts it aside while the run continues, and recents brings it back.

**And then the report — in that same window.** Rows stay browsable; open one for its items and the
path it wrote. Open a failed one for the **whole** error and the repair that fits it: grant the app
All-files access, **stop an app the OEM is starving and jump to アプリ起動管理**, or **re-run just
that app** — which first sweeps the half-written archive a killed export leaves behind. Repairs
update the row and the tally in place, so a run that half-failed is finished from the report instead
of started over.

Robustness the batch learned the hard way: a **frozen** app is thawed, exported, and re-frozen
(a `pm disable-user` app cannot receive broadcasts at all, and used to cost the full 600 s timeout in
silence); a `LIST_CATEGORIES` pre-flight fails a dead app in 20 s; and the watchdog judges **progress,
not noise** — an app whose reports stop *changing* is given up on, which catches one that heartbeats
while hung. Every request passes the target app's own gate: automation is **on by default**, and a
24-byte token is **opt-in** behind a second switch — sent tokens are ignored rather than refused by an
app that does not ask for one, so turning the requirement off never breaks a caller mid-batch. The
token, when used, is compared in constant time and never travels in any backup.

**「保存項目一括選択」 — deciding once what each app backs up.** A sweep asks every app in the roster
what it can export right now (frozen ones thawed and re-frozen, 中止 available, one progress row each),
so new items and changed labels appear; the same window then becomes an editor with every app's saved
selection ticked. 保存 writes each ticked app's choice back into both the variable and the `[979][01]`
config task, making it the default every later backup starts from — and unticking an app leaves its
saved selection alone, so one app is edited without disturbing the rest.

**保存整理 — the housekeeping half.** The backup directory as a tick-list: one row per app with its
archives newest-first, everything but the newest pre-ticked, per-app and grand totals of both count
and size, and single files toggled by hand. Nothing is deleted until the button, and the same window
then reports what went.

**Adding an app to the roster is one tap.** Ticking it in the app picker is the entire setup: the
workspace writes that app's two settings rows into its own `[979][01]` config task, generates the
per-app wrapper task, and files both alphabetically — because a task can now **edit and extend other
tasks**. `task.addaction` inserts an action into another task only if it isn't already there
(identity = action type + `name` arg) and, in `sorted` mode, re-sorts the whole matched block by a
regex-captured key; `task.exists` lets a task check for a sub-task before calling it; `tasks.sort`
alphabetises a group that grows a generated task per app. **Since automation v2 there is nothing left
to paste** — the token is opt-in and off by default, so a newly ticked app is reachable immediately.

**And the backup now reaches app data, not just settings.** Every sister app exposes a
`ContentProvider` door — `describe` / `export` / `import` / `cancel` — whose caller is checked by
**exact package name, a uid cross-check, and a pinned signing certificate**; a prefix is not an
identity, so no prefix is accepted. The archive crosses as a **file descriptor the caller opens**,
never a path: a descriptor is a capability that expires when it is closed, the callee never resolves
a filesystem location, and the automation route needs no storage permission at all — which is the
point, because on a freshly wiped phone all-files access has not been granted yet and a path-based
export would fail on the very device the restore is for. **Import exists only on that door**, never
as a broadcast, since an ungated exported receiver that overwrites app data would let anything on the
phone wipe any sister app.

### 📶 接続 — what each SIM is actually doing
Speed varies by where you are, and this phone carries two SIMs. **Speed Test** measures real download
and upload throughput over **one chosen transport** — it pins its own network, so the leg runs on the SIM
you asked for. Shaped like Ookla's: the **clock** is the limiter rather than a byte count (a size cap that
binds first ends the leg inside TCP slow-start and under-reports a fast link), **eight parallel streams**
because a single TCP stream is bounded by `window / RTT`, the first two seconds excluded from the headline
as ramp, and the nearest server **discovered at run time** from Ookla's own distance-ordered list. Live
figures publish into `%SPD_*` as it runs — instantaneous rate, average, peak, percent and a direction
glyph — so a scene animates without polling.

Throughput is read from the **kernel's per-UID counters**, which advance only when bytes leave the
interface: counting a `write()` as sent measures the socket buffer, not the network, and overstated every
upload. The measurement window closes at the last counted byte rather than when the workers return, and
the leg stops at its deadline instead of draining afterwards — a leg used to run 12 s past its 10 s with
nothing moving, quietly dragging the average down. **Cancel Speed Test** stops a run in under 200 ms.

Latency is a **real round trip** — the TCP handshake to the server the leg will use, taken before the
transfer while the link is idle, since measuring under load reports bufferbloat instead. **Set Data SIM**
and **List SIMs** move mobile data between slots **without root** (through Shizuku), addressing SIMs by
**slot rather than subscription id**, because a phone accumulates stale subIds and a hardcoded one breaks
the day a SIM is re-seated.

Every run is **kept**: where it happened, what it measured, and the fix's age — because indoors a phone
often cannot get a fresh position, and a coordinate worth keeping is not automatically one worth trusting.
The history is a **scrollable HTML page inside a scene** whose rows act: the coordinates open that spot in
**白い熊 地図**, and a pill beside the place name lets a place be **named once and read back on every run
there**. It is written to your own tree as append-only JSON lines, so renaming costs a line and clearing
the name costs a line, and nothing already recorded is ever rewritten.

### 📊 Monitor, widgets & theme
A **Monitor** tab aggregates engine task-activity and widget pulls. A styled-bitmap **home-screen widget engine** with a visual layout editor (Tasker Widget V2 import) and a **named-template library**. A black-and-yellow **AMOLED theme** + a kxkb-styled UI-customization page (text-wide underlined headings), unified JSON import/export, multi-select, and an in-app Help/Docs tab.

### ⌨️ Physical volume keys, remapped
A Shizuku **UserService** loads a native evdev grabber straight from the APK — no binary copied to
`/data/local/tmp`, nothing exec'd — `EVIOCGRAB`s the volume nodes and classifies **short, long,
double and triple** presses, so each one can drive a task. It reads below the framework's input
policy, so it works with the **screen off**, and it grabs only simple volume nodes: touchscreens,
keyboards and the power button are left alone by construction.

Presses this fork does not claim are handed straight back, so system volume behaves exactly as
before — including **while a call is ringing**, where the ring lights the screen and the tap would
otherwise have been swallowed just when the dialer needed it. Where grabbing is impossible it falls
back to detect-only, which sees the keys without consuming them.

---

### 📄 A sheet of what runs what — generated, so it cannot go stale

Two bindings in this workspace are invisible by construction. An **edge bar** is a transparent strip whose entire content is its gesture config, and that config has no editor field at all. A **physical-key map** is not a table anywhere — it is spread across one profile per gesture, several of them further qualified by a device state, so reading it means opening eight profiles one at a time.

`scene.gestures` and `key.bindings` read those same rows back out and lay them on a near-fullscreen page: side, then bar, then gesture → task; or key, then a rounded box for **screen on** and one for **screen off**, then press → task. Each press is written once: where one press runs different tasks in different situations, every task is led by *when* it runs, the catch-all reads "otherwise", and where there is none the sheet says "otherwise → nothing" ("Vol-Down press: 言語島 文 *if capturing*, 録音停止 *if recording*, 下・単押し otherwise"). A switched-off profile is marked. Because the sheet is generated from the rows the gesture detector reads, it cannot disagree with what your finger actually does — and a bar with nothing bound is skipped rather than printed empty.

Showing it made `dialog.text` into a page rather than a paragraph: a `size` that drops the platform's fixed dialog width, **headings, bold, underline, rules, bullets and titled boxes**, an indent cascade taken from the headings themselves so an outline needs no counted spaces, and a `text_scale` for reading at arm's length. The look — accent section headers ruled to the width of their own text, a hairline between sections, an accent rail down each indented block — is the appearance page's own, so a generated sheet looks like the rest of the app. One `lang` argument switches every word the sheet supplies between Japanese and English (your own scene, task and profile names are never touched), so the same map can be read either way on a phone that never changes language.

---

### ✋ Hold a group header and drag it

Groups could be created, nested, renamed and folded — but never reordered: their order came from a `position` written once at creation, and nothing afterwards could change it. Now a **long press vibrates and lifts the header**, and dragging drops it among its siblings, with an accent line showing where it will land.

The long press was already spoken for by group multi-select, so the two split on whether you move: **hold-and-release still selects, hold-and-drag reorders.** Crossing the middle of a sibling's *header* is what lands you after it, so passing a large expanded group takes one gesture rather than a scroll past all of its children. Re-parenting stays on the menu, where the target is named — guessing "nest this, or just passing over it?" from a position between a parent and its first child is how a layout quietly gets lost.

---

## Triggers (contexts)

- **7 context families** — application, time, day, location, state, event and plugin
  (`core/model/ContextSpec.kt`). Counted from the enum by `verifyReleaseTruth`, not by hand.

A profile is active while **all** its contexts match. Seven families:

| Family | Fires on |
| --- | --- |
| **Application** | a watched app comes to the foreground (via the accessibility service) |
| **Time** | a clock window (from–to) |
| **Day** | a weekly schedule |
| **Location** | a FOSS geofence (enter / dwell) |
| **State** | device state — battery level, **charging (plugged-in)**, **screen on/off**, WiFi, airplane, … |
| **Event** | one-shot triggers (below) |
| **Plugin** | a Locale/Tasker **condition plugin**'s satisfied/unsatisfied state (polled) |

**Event triggers:** boot · notification posted · NFC tag · calendar event · **app changed** (foreground) · **device orientation / fold** · shake · **sunrise / sunset** · **per-minute tick** · **per-second (sub-minute) tick** · system broadcast · camera / microphone in use · Bluetooth · package added/removed · Quick-Settings tile · **hardware key** (volume, short/long/double/triple) · **a file arriving in a directory** (written or moved in; by name pattern).

---

## Actions

### Actions (223 registered + 10 engine-handled)

**223 built-in actions** in the registry, plus 10 the engine handles itself (the flow-control
constructs — `flow.if`, `flow.foreach`, `flow.try` and friends — which the runner interprets rather
than dispatching). Counted from `core/actions/ActionCatalog.kt`, not by hand: `verifyReleaseTruth`
recomputes both figures from source and fails the build if this line drifts.

> Bold = added or materially extended in this fork.

**App (32)** — **Send Intent** *(＋ `reply_via=receiver` binder-free reply channel, waits up to 600 s)* · **Call Provider** *(`ContentResolver.call` on a sister app’s automation provider — typed extras, `|`-split String[] arrays, URI grants, the result Bundle flattened into variables and arrays, a returned descriptor copied to a file)* · **Launch Intent** · Launch App · **Freeze App** · **Unfreeze App** · **Make Launcher Tasks** · **Pick Freeze Bubbles** *(tick which launcher tasks pop a re-freeze bubble; the ones already on are pre-ticked and first)* · **Copy Launcher Shortcut** *(one tap on a launcher task's app copies it for 白い熊 雷起動盤's 「貼り付け」)* · **Backup Through The Door** *(§2a provider export onto a descriptor we open — no storage permission in the app)* · **Generate Share Relays** · **Pick Apps → Variable** *(icon-tile grid, pre-ticked)* · **Pick One App → Variable** *(one-tap, restrictable; `window=split_right` opens it in the right half of a split)* · **Window Mode** *(Huawei floating window / split-screen halves via Shizuku, task kept)* · Kill App · Go Home · Next App · Previous App · Open URL · Send SMS · Call · Compose Email · List Apps · Take Screenshot · Archive App · Unarchive App · Publish Shortcut

**System (37)** — **SIM Status** *(per slot: operator, service state, signal, roaming, the card’s number and name, switched off or not)* · **Run USSD** *(the reply text into a variable)* · **Tap by Label** *(press a control in another app by the words on it — several candidate labels, because the caption follows the phone's language)* · **Find on screen** *(where a label or an app's window is, without touching it — edges, size, text; the list of all windows)* · **Huawei watch GNSS** *(serve the watch its satellite assistance data, watch-driven)* · **Get Location** *(framework LocationManager, no Play Services; publishes the fix's age)* · **Set Data SIM** *(root-free, by slot, via Shizuku)* · **List SIMs** · **Turn Screen Off** · **Wake Device** · **Run Shell** (Shizuku) · **Show Scene** · **Hide Scene** · **Set Widget** · **Refresh Widgets** · **Flash Bubble Add / Remove / Clear** · **Flash Kill Icon Show / Hide** · Flash · Vibrate · Reboot Device · Lock Device · Set / Get Clipboard · Set Wallpaper · Set / Pick Keyboard · Profile Status · Log Message

**Settings (26)** — Toggle WiFi · Toggle Bluetooth · Toggle Mobile Data · Toggle Airplane Mode · Toggle Torch · Set / Auto Brightness · Set Volume · Get Volume · Set Ringer Mode · Set Do Not Disturb · Set Screen Timeout · Location Mode · Set Tile State · **Get Locale** · **Set Locale** *(reorders the list — keeps other languages)* · **Get Device State** (battery / charging-plugged / WiFi / airplane → vars) · Get / Put Setting · WiFi Settings · Set Zen Rule · Clear Zen Rule · Temporary State *(applies a setting and restores it after a duration, surviving process death)* · Get Keyboard Info

**Variable (25)** — Set Variable · **Persist Variable** · Variable Clear · **Variable Split** · Variable Join · Variable Add · Variable Convert · Variable Search Replace · Parse/Format DateTime · Read Data *(JSON/CSV/XML → vars, path selectors)* · Format / Parse / Add Date-Time · Match / Replace / Split / Join / Substring Text *(linear-time RE2 regex)* · Array Set / Push / Pop / Clear / Process · Arrays Merge · Lookup Contact

**Health (14)** — **Sync Huawei watch** · **Huawei watch board** *(the 健康 page every watch action is driven from)* · **Pair / Unpair Huawei watch** · **Huawei watch clock** *(stand the band's clock at any date and minute, from a task or from a dialog with a calendar and a dial — the switch inside it is the reset)* · **Huawei watch workouts** *(GPS tracks, handed to 白い熊 地図)* · **Huawei watch weather** *(current push ＋ the 24-hour / 8-day forecast the band demands as one record)* · **Huawei watch language** · **Huawei watch recording settings** · **Install Huawei watch face** · **Pull Huawei watch files** · **Probe Huawei watch** · **Show Huawei Charts** · **Mark Training Session**

**Text (3)** — **Recognise Text (OCR)** *(PP-OCRv5 on-device, six languages, no network)* · **Article to HTML (OCR)** · **Set OCR Models**

**Flow (14)** — If · Else · End If · For Each · End For · Run Task · Return Values · Stop · Fail · Wait · Comment · Try · Catch · End Try *(bounded exponential retry, `FLOW_ERROR_*` handler variables)*

**File (10)** *(＋ `shared` — resolve in your own storage instead of the app sandbox)* — **Copy From URI** *(a granted content URI into a local file)* · Read · Write · Append · Move · Delete · List Files · Create Directory · Open File

**Interface (8)** — Back · Recents · Lock Screen · Notifications Panel · Quick Settings · Power Dialog · Take Screenshot *(accessibility global actions)*

**Media (9)** — Play / Stop / Pause Sound · Next / Previous Track · Mute

**Network (10)** — **Speed Test** *(per-transport throughput, wire-measured, with a real TCP-handshake ping)* · **Cancel Speed Test** · HTTP Request *(any method, headers, body, timeouts, response capture)* · HTTP GET · HTTP POST · Download File · Ping Host · Wake-on-LAN · Home Assistant Webhook · MQTT Publish

**Notification (5)** — Show Notification *(tap-task + 3 action buttons)* · Cancel Notification · **Dismiss App Notifications** *(by package)* · Say (Text-to-Speech) · Progress Notification

**Alert (9)** — **Busy Dialog Show / Hide** *(a panel with a turning wheel over whatever is on screen while a task waits; keyed, takes no touches, goes away by itself after its timeout)* · **Form Dialog** *(labelled text, colour, badge and choice fields in one dialog, each prefilled from its variable and written only on OK; choices from arrays in a pill picker)* · Input Dialog · List Dialog · **Text Dialog** *(＋ near-fullscreen `size`, a `markup` body with headings/bold/underline and a heading-driven indent, and `text_scale`)* · **Pick From List → Variable** *(checkbox multi-select with a 全選択 master toggle and indented sub-options)* · **List Scene Gestures** *(which gesture on which scene runs which task)* · **List Key Bindings** *(which physical-key press runs which task, with its conditions)*

**Tasks (4)** — **Add Action to Task** *(idempotent, optionally re-sorting the matched block)* · **Task Exists** · **Sort Tasks** · **Edit Action**

**Plugin (2)** — Locale Plugin Setting · Locale Plugin Condition

**Script (1)** — Run Termux Script &nbsp;·&nbsp; **Import (2)** — Unsupported Tasker Action · Unsupported MacroDroid Action

A **Shizuku-powered elevated tier** unlocks shell, airplane mode, screenshot, location mode, app freeze/unfreeze and more; **Termux** runs hash-pinned scripts.

---

## Also inherited from RuleDeck

So the full surface this builds on is visible: a floating-overlay **Scene** system (11 element types, input→variable binding, a system-wide overlay), a **visual flow editor** (pinch-zoom, edge routing, branch markers), **encrypted DB backup** (AES-256-GCM), **Locale/Tasker plugin** interop (both setting *and* condition), a **Run-Log expression debugger**, dotted/bracketed `var.set` JSON paths, RE2/J linear-time regex, and the full seven-context trigger engine — all retained and carried forward onto upstream **0.2.94**.

---

## Build & install

Installs alongside upstream (id `shiroikuma.jiyusagyoban`, label 白い熊 自由作業盤). Pure Kotlin/Compose, JDK 21:

```bash
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew assembleRelease
```

`minSdk 26`, `targetSdk 37`. Grab a signed APK from the [releases page](https://github.com/ShiroiKuma0/shiroikuma-jiyusagyoban/releases).

## Built on RuleDeck

A fork of [RuleDeck](https://github.com/SysAdminDoc/RuleDeck) by SysAdminDoc. Upstream's repository has been private since 2026-11-27: `master` holds its last public state (`734d4dbe`, the 1.0.0 release), and `custom` carries this fork's work on top of it, which now continues on its own.

## License

MIT — inherited from RuleDeck.
