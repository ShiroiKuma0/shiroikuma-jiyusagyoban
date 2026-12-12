# A project exported in another language

A project can be handed to another phone in another language: other names, the texts of that
language, none of this phone's private values. The file is a normal bundle; the other phone imports
it, and later imports a newer one over it. First use: 「健康」 → „Zdraví“ (Czech), 2026-12-12.

## Where everything lives

| what | where |
| --- | --- |
| the shown texts in the language | `<key>_<lang>` variants beside each text (tasks and scene elements) |
| names, notes, what is left out, the settings | the project variable `Export_<lang>` — the recipe, JSON |
| the converter | `core/transfer/LocalizedProjectExport.kt` (pure), `LocalizedProjectExportRun.kt` |
| the entry points | Projects screen → the project's export icon → “Export in another language…”; the action `project.export` with `language` |
| the output | the directory chosen in the dialog, the last one being offered: `<Project>_<lang>_<stamp>.json` and a note `….txt` |

Everything is inside the workspace, so an update needs no PC. Nothing is ever written to a “〇”
directory.

## The recipe

```json
{"project": "Zdraví", "description": "…",
 "names":  {"tasks": {"<source name>": "<new name>"}, "profiles": {}, "scenes": {}, "groups": {}},
 "notes":  {"tasks": {"<source name>": "<note>"}, "profiles": {}, "scenes": {}, "groups": {}},
 "drop":   ["<source name of an item that is left out>"],
 "settings": {"blank": ["<variable>"], "set": {"<variable>": "<value>"}},
 "keep":   ["<variable whose value the other phone keeps on a later import>"],
 "private": ["<variable whose PRESENT value must not occur anywhere in the result>"],
 "allowNames": ["<Japanese that may stay, e.g. an app's name>"],
 "external": ["<a task of another project that may be called>"],
 "aliasVariable": "Huawei_TaskNames",
 "shipped": ["written by the app: what the last export held"]}
```

- A rename of a task, profile, scene or group in the app is followed into the recipe's keys.
- `blank` and `set` variables are marked `keep_on_import` as well; an import then keeps the value
  the receiving phone has (`core/transfer/ImportKeeps.kt`).
- `aliasVariable` is the one variable shipped: `source name<TAB>new name` per line. The app's own
  code calls tasks of 健康 by their Japanese names and finds the renamed ones through it
  (`core/huawei/HealthTaskNames.kt`).
- A name that was shipped never changes: the other phone finds its items by name.

## What stops the export (nothing is written)

An item without a name in the recipe; two items with the same new name; a reference to an item that
is dropped or outside the project (unless in `external`); the present value of a `private` variable
in the result; a Bluetooth address; a path under “`/sdcard/〇`”. Listed but not stopping: a missing
note, a text with variants but none in the language, Japanese left in a text, a private value too
short to look for.

What it does besides: the variant of the language becomes the text and all variant keys go; step
labels and comments go (`step_notes=keep` keeps them); names are rewritten in arguments, in quoted
names 「…」 and „…“ (full and short form), in `task://` links of a page and in fold keys.

## Working on it from the PC

```bash
# the export, run on the PC against a workspace export — no phone needed
DRYRUN_EXPORT=<export.json> DRYRUN_PROJECT=健康 DRYRUN_LANG=cs DRYRUN_OUT=<dir> \
  ./gradlew :app:testDebugUnitTest --rerun-tasks --tests '*LocalizedExportDryRunTest'
# → <dir>/report.txt and, when nothing stops it, <dir>/bundle.json.
# DRYRUN_RECIPE=<file> uses that recipe instead of the project's own variable;
# DRYRUN_DECODE=<an exported file> proves that the importer accepts it.
```

For 健康 the Czech content is generated, never typed into the phone:

| file | holds |
| --- | --- |
| `.scratch/cs-variants/健康.json` | the Czech of every shown task text, keyed by task, step and the original text |
| `.scratch/export-cs/names.json` | the names (frozen) |
| `.scratch/export-cs/content.py` | notes, what is dropped, settings, the Czech of the two panels |
| `.scratch/export-cs/build-cs-bundle.py <export> <out>` | one bundle with all of it and the recipe; idempotent |
| `.scratch/export-cs/overlay.py` | the export as it would be after importing bundles, for a dry run |
| `.scratch/info/cs/健康.md` | the Czech guide — written for the phone that RECEIVES the project, so it names no dropped task |

After a change to 健康: fresh export → `build-cs-bundle.py` (a refused row means the text changed —
translate it again) → dry run → import → export on the phone (「チェコ語版 書き出し -- [727]」 or the
Projects screen).

## Directories

No directory is preset, in the code or in the exported project (白い熊, 2026-12-12). The four of 健康
— `%Huawei_WalkDir` (workout files), `%Huawei_BpDir` (the blood-pressure file), `%Huawei_FaceDir`
(the face library), `%Huawei_DiagDir` (what the diagnostic tasks write) — are chosen on the phone itself with 「保存先を選ぶ -- [727]」 („Zdraví: vybrat
adresáře“), which opens the directory picker. They are plain persistent variables, set by no step
of the settings task, so loading the settings never overwrites a choice and an export ships none.
The code reads them through `core/huawei/HealthDirectories.kt`; a window that needs one that was
not chosen names the task (`HuaweiText.noDirectory`). A directory is created by the first file
saved into it, never on import or set-up. `HealthDirectoriesTest` fails the build when a path of
one phone's own storage, or a fixed save directory, returns to the health code.

A new directory setting follows the same pattern: a variable, an entry in that task, no default.

## Limits

- The alias path (board tile → renamed task) cannot be tried on a phone that also holds 健康, where
  the exact name wins; it is covered by `HealthTaskNamesTest`.
- If the other phone renames a task, the next import creates it again under the shipped name.
- An import replaces the description of an existing project when the bundle brings a non-blank one
  (since +085) — a bundle built from an old export carries the old description back.
- The names of the watch's own menus in the Czech panel texts were translated, not read off a watch.
