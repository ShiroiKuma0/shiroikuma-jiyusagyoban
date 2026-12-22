# Literate bundles — comment everything useful, nothing pointless

白い熊's rule (2026-06-29): **anything you produce in JSON must arrive already commented, descriptively
and usefully** — so a task reads like a literate-programming document. This is not a later polish step;
an uncommented bundle is incomplete.

## The two anti-goals (hold both at once)
1. **Document what isn't self-evident** — purpose, units, defaults, ranges/floors, side effects, “needs X
   permission”, why-this-value. The reader should understand the task *from reading it*, without asking.
2. **Never comment for the sake of it.** No labels that just restate the action name/args. If a comment
   wouldn't tell the reader anything they can't see, **omit it** — visual flooding is a failure too.
   Repetitive boilerplate (a run of identical `profile.toggle` / `flow.if` / `flow.endif`) gets **one**
   summarizing label on the first, the rest bare.

## Where comments live (OpenTasker schema)
- **`ActionSpec.label`** (the editor's "Action label", shown first) — the per-action comment. Set it only
  where it aids legibility (the substantive action, a non-obvious value, a permission requirement).
- **`itemMeta` `note` (+ `noteExpanded: true`)** — the per-task note. **Every task gets one**: a one-line
  literate summary of what the task does / its trigger.
- **`Project.description`** — one line on the project's purpose.
- **Variables have no description field** → document each variable **in full on its `var.set` action label**
  at the point it's defined (usually the `…の設定`/`[01]` task): name — meaning, default, range/floor (with
  the *source* of any bound, e.g. “floor 40 = ViewConfiguration.getDoubleTapMinTime”), effect. The task's
  `note` then **points to those action labels** as the single source of truth — don't duplicate the prose.

## Bilingual (Japanese + English) — required
白い熊 (2026-06-29): every comment is **Japanese first, then its English translation on the line(s)
below**, separated by a blank line. Yes, this doubles the length — that's intentional (白い熊 uses it as
a language-learning exercise). Applies to every `label`, `note`, and `description`. Keep the two halves a
faithful parallel (same content, not a paraphrase). Format:

```
<日本語の説明>

<English translation>
```

(In a JSON string that's `"…日本語…\n\nEnglish…"`.) Skip the English only when the Japanese is itself a
bare identifier/value with nothing to translate.

## Style
- Comment in Japanese (白い熊's tasks are Japanese), each with the English translation beneath (above rule).
- Keep labels to a tight sentence or two. Put the authoritative detail in one place; reference it elsewhere.
- When folding into an **existing** task whose style is bare (e.g. `起動完了`'s unlabeled blocks), stay
  consistent: update the **task note** instead of labeling only your inserted lines (which would look odd).
- In the generator, make `label`/`note` first-class (e.g. `act(type, label=None, **args)`,
  `im(id, gid, pos, note=None)`) so commenting is the default path, not an afterthought.

## Ship every item in its group (never orphan it)
白い熊 (2026-07-01): when a bundle carries a task/profile/scene that lives in a **group**, the bundle MUST
carry that group so import files the item into its group — not into "Unfiled". (e.g. the 71/01/37 trio
belongs in 起動無効; a bundle shipping task 71 alone dropped it to Unfiled.)

Two parts, **both required**:
- **`groups[]`** — an `ItemGroupSpec` for each group an included item belongs to (`id` [bundle-local],
  `tab`, `projectId`, `name`, `position`, `expanded`, `parentGroupId`). Import MERGES groups by
  (tab, project, name), so shipping an existing group re-uses it in place (no duplicate, fold state kept).
- **`itemMeta[]`** — for each item, its `groupId` set to that group's bundle-local id (alongside the note).
  **Critical trap:** import UPSERTS itemMeta, so it CLOBBERS `groupId`. Every item already needs an
  itemMeta row for its note (above) — and an itemMeta emitted **without** a `groupId` sets the item's group
  to null → it jumps to Unfiled on import. So whenever you emit a note, set that item's `groupId` too.

Source the group + membership from the workspace mirror (`_globals/groups.json` + `_globals/item-meta.json`);
if the mirror is stale for the item, infer the group by name within its project (match the on-device group).
See [[trio-group-convention]].

## Reference everything by NAME, never by id (hard rule)

白い熊 (2026-07-04): a bundle references every item **by its unique name**, never by a numeric id — and
the export format is being changed to emit **no ids at all**. Rules when authoring:

- **Never rely on a numeric id matching the device.** Ids in a bundle are Room primary keys that leak
  from storage; on import they're bundle-local and remapped. Setting `projectId: 15` and *hoping* the
  device's project is #15 silently drops every item to **Unfiled** (this happened on the 相撲字時計 scenes).
- **Always ship `projects[]`** for any project your items belong to, so `projectId`→project **name**
  resolves against the on-device project of that name. The item→project link is name-resolved, not numeric.
- **Link by name fields:** profile→task via `enterTaskName`/`exitTaskName`; scene-element tasks via
  `tapTaskName`/`longPressTaskName`; `scene.show`/`scene.hide` by scene name. The numeric twins
  (`enterTaskId`, `tapTaskId`, …) are legacy fallbacks — don't depend on them.
- After the **id-free format** lands (export writes zero ids, import resolves purely by name), treat any
  id you emit in a bundle as a bug. See [[reference-by-name-not-id]] and [[bundle-required-fields]]
  (its "every task needs a unique numeric id" note is superseded once the id-free format ships).

## Ship the minimal update set for reimport — not the whole project (hard rule)

白い熊 (2026-07-05): when a change touches only part of a project, ship **only the items that changed**,
never the whole-project bundle by default. Re-importing 154 tasks to fix one scene's `xc` is waste and
noise. But "minimal" means the **smallest set that reimports cleanly and dangles nothing** — not blindly
one item:

- **Scene(s) only** → ship just the changed scenes. Safe alone: scenes are referenced by NAME
  (`scene.show`/`scene.hide` resolve `(project,name)`), so overwriting one dangles nothing. (This was the
  相撲字時計 time-centre fix — a 6 KB `scenes:[semi,unfolded]` patch, not the 36 KB project.)
- **Task(s)** → ship the task **plus any profile whose `enterTaskName`/`exitTaskName` points at it**;
  re-importing a task alone re-IDs it and dangles the profile link ([[task-overwrite-breaks-profile-link]]).
- **Grouped item** → still ship its `groups[]` + the item's `itemMeta` with `groupId` (the group rule
  above), else it jumps to Unfiled.
- **Always** ship `projects[]` (name resolution) + the required top-level fields (`schemaVersion`,
  `appVersion`, `exportedAtEpochMs`) — [[bundle-required-fields]].

Give the generator a flag that emits the minimal slice (e.g. `gen_sumo_clock.py --scenes-only`) so the
narrow patch is reproducible, not hand-carved. The full-project bundle is only the fallback — a first
install, or a cross-cutting change that really touches everything.

See the memories [[literate-bundles-rule]], [[minimal-reimport-set]], [[reference-by-name-not-id]] and
[[clear-import-instructions]]; the bundle format itself is `docs/bundle-schema.md`.

## Every project has a guide task, and it is kept current (hard rule)

Each project carries one task named `<project> -- [<base number>][000]` — 「通知履歴 -- [06][447][000]」,
「健康 -- [727][000]」; the base number is that of the project's own 71/01/37 trio (白い熊, 2026-12-22),
and a project without a numbered task keeps the plain `<project> -- [000]` (白い熊, 2026-12-10: with tens of tasks per
project, looking something up had become hard). It shows one full-size dialog — a scrolling guide in
markup, in English, with a row of chips, foldable sections whose open state is remembered
(`{fold:info-<project>}`), and one button, **Close**. The app pins a task named
`<its project> -- […][000]` (`NameFollowers.isGuideOf`) above every group of its project's task list, so it needs no group.

**Whenever a project gains or changes a function, its guide is updated in the same change** — a new
task to run, a new setting, something that now runs by itself, a new failure and its remedy. A bundle
that adds a function without touching the guide is not finished.

**A guide may also be in Czech — and then both languages are kept current together** (白い熊,
2026-12-10; 健康 first). Its Czech text is `.scratch/info/cs/<project>.md`. The dialog then also
carries `text_cs` and `ok_cs` („Zavřít“), and **the app shows them when its own language is Czech** —
the guide has no language setting of its own (白い熊: “it should follow the app's lang”). The Czech
text remembers its open sections under `{fold:info-<project>-cs}`. Every action takes texts in
another language the same way — see “A text in another language” below. **A
change to such a project updates the English AND the Czech text in the same change, and one build
ships both** — never one language now and the other later. `pull`, `check` and `build` handle both
files; `build` notes a 「name」 that occurs in one language only. The same structure line for line in
both files keeps them easy to compare.

- The text of each guide is `.scratch/info/<project>.md`; how to write one is
  `docs/project-guides-format.md`. Write what to do, by situation (“In a new place: run …, it does
  …”), not how it works. No secrets: no token, account ID, address or phone number.
- **The phone is the source of the guide texts** (白い熊, 2026-12-10). A rename in the app rewrites
  the names in the guides there (app +071), and 白い熊 may edit a guide by hand. So the order is
  always: fresh export → `python3 .scratch/build-info-tasks-bundle.py pull <export>` → edit
  `.scratch/info/<project>.md` → `… build <export> <out.json> [project …]` → import. `build` refuses
  a guide that changed on the phone since the last pull, and it runs `check`: every 「name」 must be
  a task, profile or scene of the export, or be passed with `--new "name"` (shipped in the same
  cycle). The generator writes every `%` of the text as `%%`, so no variable is expanded in a guide.
- **Renames follow by themselves — never fix a name by hand in two places.** Renaming a task in the
  app rewrites every step that names it (`task`, `*_task`), scene gestures, and 「name」 in every
  dialog that carries `links`; renaming a project renames its guide task, the `links` field, the
  title and the fold name. A reference is left alone where another task still carries the old name.
  Code: `core/references/NameFollowers.kt`. A new action field that holds a task's name must be
  called `task` or end in `_task`, or it will not follow.
- **Every task the reader may run is written 「exact task name」, and it is a link** (白い熊,
  2026-12-10; app +070). The dialog's `links` field names the project; a tap on a task of that project
  — or of exactly one project anywhere — asks “Run this task?” and runs it, with the guide still open
  underneath. So: quote the exact name, quote it wherever a step says to run it, and never put a
  profile's or a scene's name where the reader should tap. The generator sets `links` by itself.
  Any other markup dialog that tells the reader to run tasks (a long set-up sheet) sets `links` too.
- A set-up procedure that is very long stays in its own task (as `携帯の設定情報 -- [71][016]` does);
  the guide then has a short section that says to run that task.
- A new project gets its guide with its first bundle.

## A text in another language

**Any argument of any action may have a language variant, `<key>_<lang>`** (白い熊, 2026-12-11) —
`text_ja` beside `text`, `title_cs` beside `title`, `param:greeting_ja` beside `param:greeting`.
`<lang>` is a language the app can be set to: `ja`, `cs` (and `en`, for a task whose base text is
not English).

- **When it is used:** the app's own language is `<lang>` and the variant is not blank. It then takes
  the place of `<key>` for that run — flashes, dialogs, notifications, menus, whatever the action
  shows. A variant without its base key works too.
- **The base text stays the fallback:** in every other language, and for a blank variant, the action
  gets `<key>` exactly as before. A task with no variants behaves as it always did.
- **Variables work as usual.** The choice is made before `%variables` and `{{ … }}` are filled in, so
  a variant holds them like any other value.
- **The action never sees the variant keys** — they are taken out once the choice is made, so a
  `text_ja` cannot turn into a sub-task parameter or an intent extra.
- **What is not a variant:** a key that merely ends in two letters (`delay_ms`, `task_id`, `copy_to`),
  and any key the action itself declares as a field. Only the app's languages count.
- **Not localised:** an action's `label` (the note in the editor), and the arguments the flow steps
  read themselves (`flow.if` conditions, `flow.goto` targets, a `flow.stop` return value).
- **In the editor:** a variant an action already carries is shown directly under its field
  (“Text — 日本語”); **Texts in other languages** at the end of the form opens the empty ones. A
  variant left blank is not stored.
- A task rename follows into the variants too (`task_ja`, `text_cs` with its 「name」 links).

The rule lives in `core/engine/ArgLanguage.kt`; the runner applies it in `TaskRunner.expandArgs`.

**Scene elements take variants the same way.** A key of an element's `config` may have a variant —
`text_ja` beside `text`, `label_cs` beside `label`, also `content_description_ja`, `html_ja`,
`options_ja` or a gesture key (`swipeUp_ja` names the task to run while the app is in Japanese).
The scene is drawn with the variant of the app's language wherever an element is drawn: the scene
window and the edge overlays, the classic overlay, and the names of elements in a `scene.gestures`
sheet (there in the sheet's own language). The variant is chosen first and its `%variables` are
filled in afterwards, so a variant stays as live as the text it replaces. No config key that any
element type reads ends in `_en`, `_ja` or `_cs`, so there is nothing to tell apart; should one
appear, it goes into `SceneLanguage.DECLARED_KEYS`, and `SceneLanguageTest` fails until it does.
In the element editor the text's variants are shown under its field (“Text — 日本語”), **Texts in
other languages** opens the empty ones, and a blank one is not stored. A task rename follows into a
gesture key's variant. The code is `core/scenes/SceneLanguage.kt`.

## A project exported in another language

A project that has a recipe variable `Export_<lang>` is also handed to another phone in that
language. For such a project every new or reworded shown text ships with its `_<lang>` variant, and
every new item with its name and note in the recipe, in the same bundle. See `docs/project-export.md`.
