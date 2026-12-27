# Enriched screenshots — picture, link and highlights in one file

Since 1.7.0+000 (2026-12-27). A screenshot knows the page or the place in the book it shows, can
have sentences highlighted, and files itself by category. The tasks are in the project
自動改名 (`[617]`); its guide says how it is used, this file how it is built.

## Two kinds of screenshot

The pill “To PC” decides, nothing else does.

| | sent to the PC | for reference |
| --- | --- | --- |
| name | `000_2026-12-27_14-30-05_<package>.jpg` | `2026-12-27_14-30-05_<site, book or app>.webp` |
| place | `Pictures/Screenshots` | `<%Kaimei_RefDir>/<category>/` |
| content | the untouched JPEG, or with what was drawn into it | WebP with link, title and highlights |

The name is the lock: sending renames to `000_…` at the tap, filing takes only files still named
`Screenshot_…`.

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
   `send_task` with `%shot_path`; that task gives it its `000_` name.
4. 「自動改名 画面」 runs `image.enrich` over the directory, once the thumbnail, a scrollshot or the editor
   is gone and the file is older than `%Kaimei_SendSeconds` + 4 seconds.

`ShotEnricher.file` does the filing: decode, match the answer by time and app, read QR codes, choose the category, draw the marker, encode, write the
XMP into a `.part` file, read that back and compare, rename, and only then move or delete the
original. On any fault the original stays where it is.

**An original is deleted only when `%Kaimei_RefOriginals` is the word `delete`.** Empty is refused: a
setting that was not loaded must never cost a picture.

**The text of the screen is not kept** (白い熊, 2026-12-27, since 1.7.3+000): the link leads to it. Only what was
highlighted is, with the paragraph round it. The words an app gave still serve the rule `text:`, which therefore
holds only for 火狐, 記事, 書籍閲覧 and pictures that went through the window.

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

## What an app has to answer

Provider method `screen_state` at the authority `<package>.automation`; the caller is checked by the
app. 火狐, 記事 and 書籍閲覧 have it. A flat bundle:

- `result` — `OK` or `ERROR:<why>`; an error means no link.
- `kind` (`page`, `article`, `book`, `place`), `url`, `title`, `author`, `private`. For a `place` on a map
  the `url` is `geo:<lat>,<lon>?z=<zoom>`; any other form is refused, and the app asked opens it again.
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
| `sk:playing` | the video or music at that moment (JSON: `app`, `label`, `title`, `artist`, `album`, `position`, `duration` in ms) |

A picture longer than 16,383 px cannot be a WebP. It stays a JPEG with the XMP in one APP1 segment,
without the paragraphs if they do not fit into its 64 KB.

## Links

- Page and article: the address with `#:~:text=<highlight>`; 火狐 goes to the sentence and marks it.
- Book: `shiroikuma-shosekietsuran://open?book=&type=&file=&title=&chapter=&cfi=&block=&offset=&page=&progress=&quote=&line=`.
  `line` is the first line of the highlight that holds at least three whole words.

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
  `ShotContainer`, `ShotContext`, `ShotFiling`, `ShotMarks`, `ShotPen` (all but its `paint`); with it `ShotOcr`, `ShotStore`, `ShotEnricher`.
- `core/actions/ShotActions.kt`, `ui/shot/`, `scenes/ShotPills.kt`. The run trace says when the pills came and why they went.
- `scene.show` has `yMiddle` (y is the middle of the card), and a scene picture may be
  `builtin:marker` or `builtin:to-pc`.
- Tests: `core/shot/`, `RenameTaskConditionsTest`; previews: `ui/shot/ShotHighlightPreviews.kt`.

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
