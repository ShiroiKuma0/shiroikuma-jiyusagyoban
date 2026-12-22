# How to write a project guide (“<project> -- [base number][000]”)

A guide is ONE markup text, shown by the task “<project> -- [base number][000]” (plain “[000]” where the project has no number) in a nearly page-size dialog. It tells
白い熊 (the one user of this phone) how the project is USED — not how it is built. 白い熊 has 22 projects and
hundreds of tasks and loses orientation; the guide is what 白い熊 opens when thinking “what did I run for
that again?”.

## Where the facts come from

The workspace mirror: `~/〇/[666] 私資料/[666][60792] 白い熊 自由作業盤/<project>/` (quote the path — it has
spaces and brackets):

- `tasks/*.json` — one task per file. `actions[]` with `type`, `args`, `label`. The first action is often
  a `flow.comment` whose `args.text` explains the task (Japanese, then English). Labels explain steps.
- `profiles/*.json` — what triggers what, and when.
- `scenes/*.json` — overlays the project draws.
- `variables.json` — the project's live variables.
- `_project.json`; and `../_globals/item-meta.json` (notes per task: `note`), `../_globals/groups.json`.

Read the notes and the first comments of EVERY task and profile of your project before writing. Read the
actions where the notes do not say what running the task does. Never guess: what you cannot establish
from the files, leave out, and list it under “Open questions” in your final report to me (not in the guide).

## What a guide contains

Organise by what 白い熊 wants to DO, not by the list of tasks. Typical sections (use only those that apply,
and add others the project calls for):

1. What this project is — two or three lines before the first section.
2. First set-up — what to run once, in order, and what must be granted or switched on (profiles arrive
   disabled after an import; the settings task is `…の設定 -- […][01]`; start is `… ⇨ 起動 -- […][71]`,
   stop is `… ⇨ 無効 -- […][37]`).
3. Daily use — “To do X, run 「task name」. It does Y.” One bullet per thing 白い熊 can do.
4. When something changes — a new place, a new device, a new app, a new SIM…: what to run.
5. Settings — the settings in the 01 task that matter, each in one line: name, what it changes.
6. What runs by itself — the profiles: when each fires and what it does.
7. When it goes wrong — the symptoms the files document, and what to run or check.
8. Tasks you never run by hand — helpers, named so that 白い熊 knows to leave them alone (one compact line
   or a short list; do not explain each).

Rules:

- **English only.** Task, profile, scene and variable names are quoted exactly as they are, Japanese
  included, in corner brackets: 「天気送信（Huawei） -- [727]」. Variables as `%Name` in back quotes.
- Say what 白い熊 must DO and will SEE. Short sentences, a full stop at the end of each.
- Never the word “folder” — it is a “directory”.
- No secrets and nothing private: no tokens, keys, phone numbers, account ids, addresses, device serials
  or MAC addresses, personal names. Refer to the setting that holds it instead.
- Do not invent a task name. Every name you quote must exist in the mirror, character for character.
- Do not describe history (“this used to…”), only how it is now.
- Length: as long as the project needs. A three-task project gets fifteen lines; a hundred-task project
  gets grouped sections, not a hundred bullets — describe families of similar tasks once.

## The markup

```
# Title line                      (do NOT write one — the dialog has its own title)
intro text before the first section — always shown
{index}                           one line: a row of chips, one per ## section
{fold:info-<project>}             one line: sections fold, and the folds are remembered
## {icon:NAME|COLOUR} Section     a foldable section with an icon
### Sub-heading
#### Sub-sub-heading
- bullet
  - two leading spaces = one step further in
plain line = body text
**bold**   *italic*   __underline__   `literal, for names of variables, commands, files`
::: Box title
lines inside a rounded box (no nesting)
:::
::: {color:COLOUR} Box title      the same box with its frame and (larger) title in COLOUR
{badge:TEXT|#fill|#ink|#border}   a badge inside a line
{act:ICON|COLOUR|VALUE}           an action icon in an outlined circle, inside a line
{act:ICON|COLOUR|VALUE|LABEL}     the same as an outlined pill with a label (ICON may be left out)
{end}…                            at the start of a line: the line stands at the right end
---                               a rule; closes the outline
```

An `{act:…}` is for a dialog that a task shows and acts on, not for a guide: a tap closes the dialog and
puts VALUE into the variable named by `action_var` of `dialog.text`; the task does what VALUE says and
shows the text again (`flow.anchor` / `flow.goto`). In a text without `action_var` the icons are inert.
GNU Emacs's 「店 ⇨ 管理」 is the model (`.scratch/emacs/shops.py`). VALUE and LABEL must not hold `|` or `}`.

Indentation follows the headings by itself; do not indent with spaces except the two-space “one step
further”. Inside back quotes nothing is read as markup. Outside back quotes a lone `*` or `_` pair may
be read as italic/underline — put such text in back quotes.

Number the steps of a procedure inside its section as `**1.**`, `**2.**`, `**2.1.**` (bold, in the bullet).

Icons (NAME): power, reboot, screen, warning, delete, lock, question, info, tunnel, key, root, phone,
signal, sessions, state, apps, master, sim, groups, settings, test, call, add, run, update, workspace,
network, computer, language, edit, wifi, wifi_off, list, close, palette, place, refresh, expand,
collapse, cart.

Colours (COLOUR): base, controls, words, frame, reach, flash, section_warning, connect (green),
message (blue), share (orange), block (rose), view (accent), warning, delete (red).

Suggested: first set-up `settings|controls`; daily use `run|base`; something changes `add|reach`;
what runs by itself `state|frame`; trouble `warning|section_warning`; helpers `workspace|words`;
what it is / overview `info|view`.

## The file you write

`/home/shiroikuma/git/shiroikuma-jiyusagyoban/.scratch/info/<project>.md` — the markup text and nothing
else (no code fence, no front matter). First lines: the intro, then `{index}`, then
`{fold:info-<project>}`, then the sections. `<project>` is the project's name exactly as its mirror
directory is named.

## Task names are links

A task written 「exact task name」 in a body line can be tapped: the app asks “Run this task?” and runs
it, and the guide stays open underneath. Only tasks become links — of the guide's own project, or of
exactly one project anywhere. Headings and text in `code` are never links. Write the name exactly, and
quote it at every step that says to run it.

## A guide in Czech too

A project whose guide also has `.scratch/info/cs/<project>.md` (健康, since 2026-12-10) is written
twice, and **both files change together**. The Czech file follows the English one section by section
and line by line: the same headings in the same order, the same lists, every 「name」 and every
`code` unchanged, Czech prose in vykání („Spusťte…“), Czech quotation marks „…“. Its fold line is
`{fold:info-<project>-cs}` (each language remembers its own open sections). The terms are those of
the app's Czech translation (úloha, profil, scéna, proměnná, adresář — never „složka“).

