# Enriched screenshots — picture, link and highlights in one file

Since 1.7.0+000 (2026-12-27). A screenshot knows the page or the place in the book it shows, can
have sentences highlighted, and files itself by category. The tasks are in the project
自動改名 (`[617]`); its guide says how it is used, this file how it is built.

## Two kinds of screenshot

The pills “To PC” and “Keep” decide, nothing else does.

| | sent to the PC, or kept | for reference |
| --- | --- | --- |
| name | `000_2026-12-27_14-30-05_<package>.jpg` | `2026-12-27_14-30-05 <site, book or app> -- [06][277].webp` |
| place | `Pictures/Screenshots` | `<%Kaimei_RefDir>/<directory of the category>/` |
| content | the untouched JPEG, or with what was drawn into it | WebP with link, title and highlights |

The name is the lock: sending and keeping rename to `000_…` at the tap, filing takes only files still
named `Screenshot_…`. “Keep” (「自動改名 残す」, since 1.8.0+000) is the sending task without the hand-over.

## The name of a filed screenshot (since 1.8.0+000)

`ShotNaming.name` builds it; 白い熊's decisions of 2026-12-29.

- Without a quote: `<date-time> <subject> -- <tags>`. With one:
  `<date-time>; <quote in marks>; <subject> -- <tags>` — “; ” stands only where it separates something.
- The subject of a book is `<title>; <author>`: the title without its subtitle (`ShotNaming.mainTitle`),
  of each author the last name (`lastNames`; a name in Kanji or Kana stays whole). Of a dictionary
  entry it is `食べる【たべる】`, of a Kanji `熊【漢字】`; of a page its site; else the app's label.
- The quote is the first highlight of the yellow marker, in the marks of the language the app named,
  or, without one, of the script: “…” English, „…“ Czech and German, 「…」 Japanese, «…» French and
  Russian — both without inner spaces.
- A name holds at most 255 **bytes**; 9 are left for the extension and a counter. The tags are never
  cut. A title is cut at 60 bytes, authors at 48, any other subject at 90, each at a word; the quote
  gets whatever is left and is cut last.
- What a name cannot hold (`/ \ : * ? " < > |`) becomes its full-width twin; “ -- ” inside a text
  becomes “ – ”, so that it stands once, before the tags.
- Tags (`ShotTags.order`): those in `[ ]`, then those in `( )`, then words by the alphabet, case
  ignored; separated by spaces. Brackets without a space between them are one code. `tag_rules`
  (`%Kaimei_RefTags`) gives the first ones — every line that fits, unlike the category rules, of
  which the first wins: `[06][277]` always, `[76]` for pages and articles. The window adds those
  chosen from the tag list.
- The tag list (`tags_file`) is an Org file: `- 哲学 :: philosophy` — the first word is the written
  form, the words after `::` find it too (`ShotTag.fits`, case and Latin diacritics ignored),
  headlines group the chips. The window only reads it.
- A picture filed before 1.8.0+000 keeps its name.

## The steps

1. 「右下スクショ」 (画面操作): `screen.context`, then `nav.screenshot`. The question to the app and the
   picture run side by side, so the picture never waits. `ShotStore` keeps each answer for 24 hours.
2. 「自動改名 送るボタン」 runs `shot.pills`, which shows the pills beside the thumbnail. They are plain views
   on a thread of their own (`ShotPills`), not a scene: a scene is drawn on the main thread and came
   seconds late whenever that was busy. `ShotThumbnail` decides from one look after the other: they come
   when the thumbnail lies still, never without it, and go when its words give way to a scrollshot.
3. 「自動改名 印す」 opens `shot.highlight` (`ShotHighlightActivity`). The window files the picture itself
   when it closes, and holds a claim on the file meanwhile, so that step 4 leaves it alone. “To PC”
   there draws into the screenshot itself (`ShotEnricher.redraw`, JPEG 95) and runs the task named in
   `send_task` with `%shot_path`; that task gives it its `000_` name. With `mode=share`
   (「自動改名 共有」, since 1.8.0+000) the same window ends in a list of the apps that take a picture
   (`ShotShareDialog`): `ShotEnricher.share` writes the drawn and cut picture as a plain JPEG without
   XMP into `cache/shot-share/` (handed over through the FileProvider, removed after a day), files the
   screenshot under its proper name into the directory named in the window if “Save” is on, and
   otherwise gives the screenshot up. “Save name as 000_…” (1.8.0+001; a second copy in 1.8.0+000)
   changes only the name of that saved file, to the `000_…` one of a kept screenshot, and switches
   “Save” on. Cancel and Back file as usual.
4. 「自動改名 画面」 runs `image.enrich` over the directory, once the thumbnail, a scrollshot or the editor
   is gone. Until 1.8.8+001 the file also had to be older than `%Kaimei_SendSeconds` + 4 seconds, and
   the task looked every three seconds: the bar came 6 to 8 seconds after the pills had gone (measured
   2027-01-02: screenshot 15:37:25.6, pills gone 28.8, bar 34.8). Now `hold_pills` makes the action
   itself leave a picture alone while pills stand (`ShotPills.showing`) and for 20 seconds after one
   was tapped (`ShotStore.hold` — its task renames or claims the picture meanwhile); the task looks
   every 0.3 s, twice 0.4 s apart once the window is gone, and again after half a second while a
   picture waits.

`ShotEnricher.file` does the filing: decode, match the answer by time and app, read QR codes, choose the category, draw the marker, encode, write the
XMP into a `.part` file, read that back and compare, rename, and only then move or delete the
original. On any fault the original stays where it is.

**An original is deleted only when `%Kaimei_RefOriginals` is the word `delete`.** Empty is refused: a
setting that was not loaded must never cost a picture.

**The text of the screen is not kept** (白い熊, 2026-12-27, since 1.7.3+000): the link leads to it. Only what was
highlighted is, with the paragraph round it. The words an app gave still serve the rule `text:`, which therefore
holds only for 火狐, 記事, 書籍閲覧 and pictures that went through the window.

## The categories and their directories (since 1.8.8+000)

白い熊 gave the categories their full names and codes on 2027-01-02; the parent is `[06][742] 切り抜き`.
The name before “=” in `%Kaimei_RefRules` is the directory; `ShotRules.plain` takes the codes off for
what is shown in the bar and kept in `sk:category` and `dc:subject`.

| directory | until 1.8.7 | what goes there |
| --- | --- | --- |
| `[06][742][227][719] 日本語の言葉` | 辞書 | `kind:entry`, 辞書 |
| `[06][742][607][00] 書籍の一節` | 本 | `kind:book` |
| `[06][742][60] 地図` | 地図 | maps |
| `[06][742][414] やり取り` | 会話 | chats and mail |
| `[06][742][17][193] 動画の一場面` | 動画 | `kind:video` |
| `[06][742][263] あの日の一枚` | — | `kind:day`, a day of 百万瞬間 |
| `[06][742][332] 読み物` | 網 | `kind:page`, `kind:article` |
| `[06][742][314] 読み取り` | 符号 | `code:*` |
| `[06][742][021] その他` | 他 | the rest |

The bundle generator renames the lines of rules that still carry an old name and adds the line of the
day; a line 白い熊 added keeps its name. Pictures filed before keep the old word in `sk:category`.

## A day of 百万瞬間 (since 1.8.8+000)

Kind `day`: `date` (`yyyy-MM-dd`), `title` (the caption), `page` (from 1). `ShotNaming.day` names the
picture by that day, without a time — `2019-08-14 白い熊 百万瞬間 -- [06][277]`, the caption in place of
the app's label, `2019-08-14_2 …` for a second picture of the day (白い熊, 2027-01-02). The moment of the
screenshot stays in `xmp:CreateDate` and as the file's date.

`ShotDay.fetch` asks the app for the picture itself (provider method `day_picture`: `fd`, `date`,
`page`) and `ShotEnricher` files that in place of the screenshot — unless something was drawn or cut in
the window, which was done to the screenshot. Without an answer the screenshot is filed, and the run
trace says why (“day picture: …”).

百万瞬間 0.4.1+000 has both methods (its report of 2027-01-02). Without `page` the screen showed a page
of the book, a composition of the day's photos, and `day_picture` gives that page drawn large (JPEG,
longer side 4000 px); with `page` = N one photo was open, and the bytes are that photo's own file —
HEIC is possible, and a photo turned by hand has only its EXIF orientation changed. So the enricher
turns the pixels upright and then keeps no EXIF (since 1.8.8+001), and a photo too large to decode
that is not a JPEG is left for the screenshot. Page 1 and the composed page both name themselves
`2019-08-14`; the second gets `_2` after the tags and nothing is overwritten. The link is
`shiroikuma-hyakumanshunkan://day?date=2019-08-14[&page=2]`.

## The bar after a filing (since 1.8.8+000)

`scenes/ShotNotice`: after every filing — `ShotEnricher.file`, `filePages`, and `share` with “Save” —
a bar at the bottom of the screen shows a thumbnail, “Filed in 切り抜き › 読み物” and the name, with
Delete (red), Rename (light blue, the name's role), Move (heavy blue, the directory's role) and OK
(the main pill). On a wide screen it begins where a bar of 420 dp in the middle would begin and
runs to 8 dp before the right edge; on the folded one it fills the width (白い熊, 2027-01-02, after the
first sight of it on two panels). It goes after `notice_seconds` (`%Kaimei_NoticeSeconds`, 6; 0 = no bar, and then the
flash of `show` speaks again), at OK, or at a swipe down. Variant 1.3 of the preview of 2027-01-02;
a long name loses its end.

- Plain views in a `TYPE_ACCESSIBILITY_OVERLAY` window on the main thread, not touch-modal: the app
  below stays usable. Only while a name is written is it focusable, with `SOFT_INPUT_ADJUST_RESIZE`
  and the keyboard's insets fitted, so that it stands above the keyboard.
- It waits while the screenshot app is on screen (up to 90 s) and `screen.context` hides it: a window
  that comes up over a running scrollshot lies in its next frame and ends it.
- `ShotAfter` does the work: `delete`; `rename` — `ShotNameParts` takes a name apart into prefix
  (date-time or day), what it shows, and the tail (tags, and the number of a part), and only the
  middle is written anew; `move` into another directory of the rules. A taken name gets `_2`, and the
  links in the quotes file follow the picture (`ShotQuotes.moved`).
- Preview: `ui/shot/ShotNoticePreviews.kt`. **Not yet seen on the phone** as of 1.8.8+000: the
  keyboard over the rename field and the place of the bar on the three shapes of the screen.

## The whole page (since 1.7.4+000)

「自動改名 全体」 runs `shot.page`. It asks the app in the screenshot's name for `page_picture`
(`ShotPage.fetch`, only 火狐 162.0.2+007 and later has it) and hands over a descriptor of a file in the cache.
In: `fd`, `from` (first row), `load_lazy`. Out: `result`, `private`, `url`, `title`, `width`, `height`, `next` (0 at the
end), `lazy_missing`, `changed`, `debug`. 火狐 gives up after 60 s. A JPEG ends at 65500 rows, so a longer page comes
in parts; five are taken at most.

`ShotEnricher.filePages` files the parts like any picture, with address and title from this answer; the
screenshot is given up only after the last one. Until then the action holds a claim on it, and files it itself if
anything fails. **Highlighting it (since 1.7.5+000).** With `words_fd`, a second descriptor, 火狐 writes the words of the whole page in
the form of `screen_state`, their places in pixels of the file; `view` says which part was on the screen. While the
page is being filed, `ShotPills.offerMark` shows “Highlight” where it stood beside the thumbnail, and a tap opens
`ShotHighlightActivity.openPage`. `ShotPageWork` holds file, words and the filing meanwhile, in this process only.
Save calls `ShotEnricher.markPage`, which draws into the browser's untouched picture and replaces the filed file,
under the same name, id and date. The window holds the page as one bitmap (565 above 25 million pixels) and cuts
pieces of 1024 rows out of it; a page in several parts is not offered.

What each part took stands in the run trace (“whole page: …”). The drawing happens in the
browser's engine: buttons, flashes and the thumbnail are never in it.

## The marker and the pen

`ShotMarker` turns the letters under a swipe black; `ShotPen` draws a free line with a black edge. The
window and the saved file use the same two functions, so they look the same. A line that turns by at
least 300° seen from its middle is a ring (`ShotPen.goesRound`); the words whose middles lie inside it
go into `sk:highlights` after the marked ones, their places into `sk:highlightPlaces`. The link leads
to the first marked passage, or without one to the longest run of at least three words in a ring.

## The window since 1.8.0+000

- **Two markers.** `ShotMark.kind` is `quote` (yellow) or `lookup` (`lookup_colour`, `#40C4FF`).
  Only quotes go into the name, the quotes file and the link; both are painted and both are kept in
  `sk:highlights`, their kinds in `sk:highlightKinds`.
- **Corner marks**, always shown. `ShotDrawing.crop` is the kept part in pixels of the picture; null
  is all of it. A highlight no part of which lies inside is dropped (`keptMarks`), places are shifted
  into the cut picture. A cut is a step of “Undo”.
- **A note** (`ShotDrawing.note` → `sk:note`) and **tags** (`ShotDrawing.tags` → the name and
  `dc:subject`).
- **The quotes file** (`quotes_file`, `ShotQuotes`): one headline per book (`Title — Author`, both in
  full) or site; below it one entry per quote — `** <date> <chapter>`, a quote block, the note, and
  `[[link][Open]] · [[file:<relative path>][Picture]]`. The file is rewritten whole through a `.part`
  file. Nothing is written for an app in `skip`.
- **A book highlight** (`ShotBooks`): for kind `book`, each quote and lookup is also sent to
  `content://shiroikuma.shosekietsuran.automation`, method `add_highlight`, with `link` (the link of
  that highlight), `colour` (`#RRGGBB`), `kind`, `note`. The answer is `result` = `OK…` and
  `highlight_id`, kept in `sk:bookHighlights`. An app without the method is asked once per process.

## What an app has to answer

Provider method `screen_state` at the authority `<package>.automation`; the caller is checked by the
app. 火狐, 記事 and 書籍閲覧 have it. A flat bundle:

- `result` — `OK` or `ERROR:<why>`; an error means no link.
- `kind` (`page`, `article`, `book`, `place`; since 1.8.8+000 `day`), `url`, `title`, `author`, `private`. For a `place` on a map
  the `url` is `geo:<lat>,<lon>?z=<zoom>`; any other form is refused, and the app asked opens it again.
- Since 1.8.0+000 also `entry` (a dictionary entry), `video` and `conversation`. Their `url` is whatever
  opens that entry, that position or that conversation again in the app asked — any scheme but
  `file`, `content`, `javascript`, `intent`, `data` and `android-app`; `sk:openWith` is that app. A
  conversation gives no message text.
- Since 1.8.0+000 `language` (BCP 47, for the quotation marks), and for an entry `reading`,
  `entry_kind` (`word` or `kanji`) and, where the word was opened from a sentence, `from_link`,
  `from_title`, `from_text`, `from_app` — kept as JSON in `sk:from`.
- For a book `book_id`, `type`, `file`, `chapter`, `chapter_title`, `cfi`, `block_index`,
  `char_offset`, `page` (from 0), `progress`.
- `words` — JSON `[[text, left, top, right, bottom, block], …]` in pixels of the screen.
- `blocks` — JSON, for each block its own place: `[cfi, block_index, char_offset, chapter]` or `[page]`.

Words are used only when they fit the picture's size (`ShotContext.fits`). In a private tab neither
link nor text is kept. Words of a scanned book lie beside the print: `ShotSnap` notices it (more than
a quarter of the word edges cut through ink) and moves them onto the printed words.

## The XMP

Namespace `sk` = `http://shiroikuma/ns/shot/1.0/`, everything written as elements.

| field | content |
| --- | --- |
| `sk:version` | `1` |
| `sk:link`, `dc:source` | the link |
| `sk:openWith` | the package that opens it |
| `dc:title`, `sk:author`, `sk:chapter` | page, article or book |
| `sk:appPackage`, `sk:appLabel` | the app on the screenshot |
| `sk:category`, `dc:subject` | category, tags |
| `sk:kind` | `page`, `article`, `book`, `place`, or none |
| `xmp:CreateDate`, `xmpMM:DocumentID` | when it was taken (with offset), a lasting id |
| `sk:highlights`, `sk:highlightPlaces` | the highlighted texts and their places (JSON), in one order |
| `sk:highlightParagraphs` | the paragraph each highlight stands in, in the same order; of a very long one 1500 characters on each side. Since 1.7.3+000 |
| `sk:text`, `sk:textSource` | the whole text, `app` or `ocr`: only in pictures filed before 1.7.3+000 |
| `sk:codes` | what QR codes and barcodes say |
| `sk:place` | the place in the book (JSON) |
| `sk:note` | 白い熊's remark. Since 1.8.0+000, as are the five below |
| `sk:highlightKinds` | `quote` or `lookup` for each highlight, in the same order |
| `sk:bookHighlights` | the id the book gave each highlight; `-` where it gave none |
| `sk:from` | where a dictionary entry was opened from (JSON: `link`, `title`, `text`, `app`) |
| `sk:language`, `sk:reading` | the language of the text; the reading of an entry |
| `sk:playing` | the video or music at that moment (JSON: `app`, `label`, `title`, `artist`, `album`, `position`, `duration` in ms) |

A picture longer than 16,383 px cannot be a WebP. It stays a JPEG with the XMP in one APP1 segment,
without the paragraphs if they do not fit into its 64 KB.

## Links

- Page and article: the address with `#:~:text=<highlight>`; 火狐 goes to the sentence and marks it.
- Book: `shiroikuma-shosekietsuran://open?book=&type=&file=&title=&chapter=&cfi=&block=&offset=&page=&progress=&quote=&line=`.
  `line` is the first line of the highlight that holds at least three whole words.

### What names a video and a conversation (since 1.8.0+002)

A video and a conversation are named by their title; without one, by the site of a web address, else by
the app. `siteOf` gives a site for `http` and `https` only: in 1.8.0+000 and +001 the word after `://`
of an app's own link passed for the site, so a conversation was named “chat” or “conversation” and a
video of 自由動画 “youtu.be”.

A video is filed in the category 動画 (`動画 = kind:video`, before the line of the pages; 白い熊,
2026-12-29, since 1.8.0+003). The bundle generator adds the line to rules that lack it.

### The links of the sister apps (as built on 2026-12-29)

Each is opened with `Intent(ACTION_VIEW, url).setPackage(<sk:openWith>)`; none needs a token to open.
`screen_state` itself passes the provider's usual caller check, and needs the token only where 白い熊
switched “require token” on — this app sends none, so there the answer is an error and the picture has
no link.

| app | kind | link |
| --- | --- | --- |
| 白い熊 辞書 1.10.1+000 | `entry` | `shiroikuma-jisho://entry?term=<headword>&reading=<reading>&kind=<word\|kanji>&language=<code>` |
| 白い熊 GNU Jami …g444aae0e+001 | `conversation` | `jami-view://conversation/<account>/<conversation>` |
| 白い熊 Simplex 7.1.10+001 | `conversation` | `shiroikuma-simplex://chat?user=<profile>&chat=<chat id>` |
| 白い熊 ArcaneChat 2.69.0+003 | `conversation` | `shiroikuma-arcanechat://conversation/<profile>/<chat>` |
| 白い熊 メッセージ 1.10.3+009 | `conversation` | `shiroikuma-messeji://conversation?thread=<thread id>` |
| 白い熊 FairEmail 1.2345+002 | `conversation` | `mid:<Message-ID>`, else `message://shiroikuma.fairemail/<row id>` |
| 白い熊 自由動画 …+002 | `video` | `https://youtu.be/<id>?t=<seconds>` |
| 白い熊 mpv拡張 3.0.5+000 | `video` | `shiroikuma-mpvkakucho://open?file=<path>&t=<seconds>`, or `?url=<stream>&t=` |

辞書 never sends `from_link` (it has no link to a sentence of a book or video inside it), so `sk:from`
holds `text`, `title` and `app` alone; since 1.8.0+001 it is kept without a link (1.8.0+000 dropped it).

A hidden profile or incognito chat (Simplex), a protected contact (ArcaneChat; Jami, there as `ERROR:private` with `private=true`) and a private or
encrypted message (FairEmail) answer `private=true`. The ids of ArcaneChat and メッセージ are those of
one installation and do not survive a restore onto a wiped phone. 白い熊 Matrix is the live wallpaper
and has no conversations.

## Reading text must stay behind the screen

Text recognition runs only for the highlight window, where the app gives no words (until 1.7.3 for every such
picture). Left alone it kept the working memory of
each new line width: on the phone 2.3 GB of native memory (2026-12-27), and the main thread stood still for
5 seconds at a time. Measured on the PC with the same models, four pictures: 1623 MB kept, 369 MB with the
arena shrunk after the last run over a picture (`OcrModels.lastRun`), at the same speed. Without any arena it
is 219 MB and nearly twice as slow. The threads run at nice 9.

Nor may the main thread ask another app's window for its content (`AccessibilityWindowInfo.getRoot`): that
waits up to 5 seconds for a busy app. The service does it on the thread `app-in-front`, once per window.

## Where the code is

- `core/shot/` — without Android where possible: `ShotWords`, `ShotSnap`, `ShotMarker`, `ShotXmp`,
  `ShotContainer`, `ShotContext`, `ShotFiling`, `ShotMarks`, `ShotPen` (all but its `paint`), `ShotNaming`
  (with `ShotTags`, `ShotTagList`), `ShotQuotes`; with it `ShotOcr`, `ShotStore`, `ShotEnricher`, `ShotBooks`.
- `core/actions/ShotActions.kt`, `ui/shot/`, `scenes/ShotPills.kt`. The run trace says when the pills came and why they went.
- `scene.show` has `yMiddle` (y is the middle of the card), and a scene picture may be
  `builtin:marker` or `builtin:to-pc`.
- `ui/shot/ShotDialogs.kt` — the tag chips, the list of share targets, and the app's own directory
  browser (a path, one step up, the directories below; no system picker).
- Tests: `core/shot/` (`ShotCoreTest`, `ShotNamingTest`), `RenameTaskConditionsTest`; previews:
  `ui/shot/ShotHighlightPreviews.kt`, `ShotPillPreviews.kt`.

## Long scrollshots (2026-12-27)

- Huawei’s scrollshot first looks for what can be scrolled by visiting every element of the page through the
  accessibility interface (`ViewAnalysisService.h()`, recursive, without a limit). On the Gutenberg page of a
  whole book that took 11 to 17 s before the first frame, six times out of six, also with no task of ours
  running. The timing on a short page has not been measured. After that a frame takes about 1.4 s.
- `ShotEnricher` never holds a picture of more than 25 million pixels, or longer than 16383, as a whole: the
  file stays a JPEG and only gets its data. (Its text was once read piece by piece: 30000 pixels kept four
  cores busy for three and a half minutes. Nobody needs it.)
- `ShotThumbnail` takes the thumbnail for gone only after 1.2 s without “Scrollshot”: the word also vanishes
  for about 0.2 s when the thumbnail lands.
