# Workspace mirror — version-controlled mirror of the 白い熊 自由作業盤 app workspace

A git repo holds an **exploded** copy of the entire app workspace — one JSON file per
task / profile / scene / widget-template, grouped by project — so Claude can consult, diff, and modify
the current content and keep an ongoing record. It's the OpenTasker analogue of the Tasker mirror at
`~/〇/[666] 私資料/[666][1074] tasker/`.

## The directory

**`~/〇/[666] 私資料/[666][60792] 白い熊 自由作業盤`** — quote it (spaces + brackets). Use `git -C "$DIR"`
rather than `cd` (the spaces/brackets + sandbox make `cd` painful). Full layout + conventions live in that
repo's own `README.md`. In short:

- `<project>/_project.json`, `<project>/{tasks,profiles,scenes}/<name>.json`, `<project>/variables.json`
- `_widgets/<name>.json` — **global** widget templates (the app keys them by name, not by project)
- `_orphans/{tasks,profiles,scenes}/…` — Unfiled items (no projectId)
- `_globals/{bundle,variables,groups,item-meta}.json` — top-level meta + UI metadata
- `scripts/explode.py` — the exploder (full-export JSON → this tree)
- `data/` — **everything else the app keeps** (2026-10-13): 健康 ratings/notes/measurements/workouts/
  map cutouts/band settings and pairing, 言語島 islands/sentences/history/audio, fonts, icons, the
  satellite capture. Built by `scripts/explode-data.py` from the backup ZIP; `scripts/implode.py`
  rebuilds an importable ZIP from any commit. Layout in the repo README. The repo never gets a remote.

Filenames are only handles (`/`→`／`, empty→`_anon-<id>`); the authoritative name is the JSON `"name"`.
Each per-item file is the bundle's object **verbatim**.

## The broadcast bridge — headless export / import over adb (2026-07-12, +182)

`WorkspaceTransferReceiver` (`core/transfer/`) lets adb drive export and import without the UI. Ordered
broadcasts; `result=-1` (RESULT_OK) = success, `result=1` = failure with the message in `data=`. All adb
calls UNSANDBOXED.

**Since +017 (2026-11-24) the bridge is gated — send every command through `scripts/bridge.py`.**
A phone on which 白い熊 approved the PC's key refuses a raw `am broadcast` with
`ERROR:this phone accepts signed commands only`. The script signs (ECDSA P-256, key in
`~/.config/shiroikuma-jiyusagyoban/bridge-key.pem`, in no repository), adds the counter, and quotes the
` -- [NNN]` names correctly; it also works unchanged on a phone that asks for no signature.

```bash
python3 scripts/bridge.py info <target>                    # id, enabled, signed, key, waiting
python3 scripts/bridge.py send <target> EXPORT_WORKSPACE
python3 scripts/bridge.py send <target> IMPORT_BUNDLE --path x_<stamp>.json --local /path/on/pc/x_<stamp>.json
python3 scripts/bridge.py send <target> RUN_TASK --task '運動（Huawei） -- [727]' --project 健康
python3 scripts/bridge.py send <target> DELETE_ITEMS --path del_<stamp>.json --local /path/on/pc/del_<stamp>.json
python3 scripts/bridge.py offer <target>                   # new phone: 白い熊 approves the fingerprint in Settings → Export / Import
```

`<target>` is an adb serial (`RFCX61K7H3X`, `192.168.1.87:5555`, `skhw:15555`) or `ssh:skhw`.
**Nothing of ours stays in `/sdcard/tmp`** (白い熊, 2026-11-01, again 2026-12-27): with `--local` the script
removes the pushed file as soon as the phone has read it, and `EXPORT_WORKSPACE --fetch <file on the PC>`
fetches an export and removes it there. Only APKs stay.

`--local` is compulsory for a command that reads a file once the phone wants signatures: the file's
SHA-256 is signed, so push the very file you name. The switch “Allow control over adb” (same settings
section, on by default) closes the bridge entirely — the answer is then `ERROR:control over adb is
switched off`. The raw commands below show what each action takes; they still work on an unsigned phone.

```bash
# EXPORT the whole workspace → /sdcard/tmp/白い熊 自由作業盤.<stamp>.json (path echoed in data=)
adb shell "am broadcast -n shiroikuma.jiyusagyoban/com.opentasker.core.transfer.WorkspaceTransferReceiver \
  -a shiroikuma.jiyusagyoban.action.EXPORT_WORKSPACE --ei shiroikuma.jiyusagyoban.extra.PROTOCOL 1"

# EXPORT EVERYTHING — the full category backup ZIP (workspace + all app data) → /sdcard/tmp/<name>.zip.
# Written as <name>.zip.part and renamed when complete; data= is "<path>|<bytes>". A long export may
# answer "still running" — then wait for the .zip (never the .part) before pulling.
adb shell "am broadcast -n shiroikuma.jiyusagyoban/com.opentasker.core.transfer.WorkspaceTransferReceiver \
  -a shiroikuma.jiyusagyoban.action.EXPORT_DATA --ei shiroikuma.jiyusagyoban.extra.PROTOCOL 1 \
  --es shiroikuma.jiyusagyoban.extra.PATH shiroikuma-jiyusagyoban_$(date +%Y-%m-%d_%H-%M-%S).zip"

# IMPORT a bundle JSON (bare filename resolves against /sdcard/tmp; overwrite-in-place, merge projects)
adb shell "am broadcast -n shiroikuma.jiyusagyoban/com.opentasker.core.transfer.WorkspaceTransferReceiver \
  -a shiroikuma.jiyusagyoban.action.IMPORT_BUNDLE --ei shiroikuma.jiyusagyoban.extra.PROTOCOL 1 \
  --es shiroikuma.jiyusagyoban.extra.PATH '<file>.json'"

# RUN a task by NAME (PROJECT optional — required when the name is not unique). This is how the 71
# reload task gets run after a settings import, and how a scene is put on screen to be inspected.
adb shell "am broadcast -n shiroikuma.jiyusagyoban/com.opentasker.core.transfer.WorkspaceTransferReceiver \
  -a shiroikuma.jiyusagyoban.action.RUN_TASK --ei shiroikuma.jiyusagyoban.extra.PROTOCOL 1 \
  --es shiroikuma.jiyusagyoban.extra.TASK '<task name>' \
  --es shiroikuma.jiyusagyoban.extra.PROJECT '<project name>'"
```

**Quote the whole `am` line for the DEVICE shell, not just for bash.** `adb shell a b c` joins its
arguments with spaces and hands the result to the phone's shell, so one level of quoting is lost —
and every task name in this workspace ends in ` -- [NNN]`, which `am` then reads as its own `--`
separator followed by a package name. The reply is `result=1, data="no such task: <name without the
suffix>"` and the intent dump shows `pkg=[727]`, which reads as a renamed task rather than as
mangled quoting (2026-09-03). Pass the whole command as ONE double-quoted argument with the task
name single-quoted inside it:

```bash
adb shell "am broadcast -a shiroikuma.jiyusagyoban.action.RUN_TASK \
  -n shiroikuma.jiyusagyoban/com.opentasker.core.transfer.WorkspaceTransferReceiver \
  --ei shiroikuma.jiyusagyoban.extra.PROTOCOL 1 \
  --es shiroikuma.jiyusagyoban.extra.TASK '運動（Huawei） -- [727]'"
```

**Every extra is namespaced and the PROTOCOL one is mandatory.** `--es task …` (the bare name) is not
read, and a call without `--ei …extra.PROTOCOL 1` is dropped by the receiver's first line — in both
cases `am` prints a bare `result=0` with no `data=`, which looks exactly like a dead bridge rather than
a malformed call (cost half an hour, 2026-09-02). A reply that reaches the receiver always carries a
`data=` message, success or failure.

So the standard dev cycle is fully hands-off:
1. **Cycle start:** EXPORT_WORKSPACE → `adb pull` into `.scratch/` → explode + commit (baseline below).
2. **During development:** push each bundle to `/sdcard/tmp/` (timestamped filename) → IMPORT_BUNDLE →
   tell 白い熊 what to test. Imported intermediates may be deleted from `/sdcard/tmp/` afterwards —
   only the latest matters (2026-07-12 rule).
3. **On acceptance:** EXPORT_WORKSPACE → pull → explode + commit the mirror; then archive on-phone —
   `adb shell mv` (MOVE, never cp — nothing stays behind in `/sdcard/tmp/`, 白い熊 2026-07-12) the
   final export to `/sdcard/〇/[979] バックアップ/[979][60792] 白い熊 自由作業盤/` and the final APK to
   `/sdcard/〇/[979] バックアップ/`; clean the cycle's remaining leftovers out of `/sdcard/tmp/`
   (quote those paths — spaces + brackets). After a completed cycle `/sdcard/tmp/` holds NONE of our
   files.

## When to use

### “Export all” — workspace AND data (since 2026-10-13, +045)
EXPORT_DATA → `adb pull` the ZIP into `.scratch/` → `adb shell rm` the phone copy → one script
explodes both halves (it calls `explode.py` on the ZIP's `workspace.json`) → commit:
```bash
D="$HOME/〇/[666] 私資料/[666][60792] 白い熊 自由作業盤"
python3 "$D/scripts/explode-data.py" .scratch/shiroikuma-jiyusagyoban_<stamp>.zip
git -C "$D" add -A
git -C "$D" -c user.name="白い熊" commit -m "Sync export <appVersion> (<YYYY-MM-DD>)"
```
One ZIP, so the workspace and the data are the same moment. `gnss/almanac/` (a downloaded cache) is
left out of git on purpose. To prove a restore path: `python3 "$D/scripts/implode.py" out.zip --verify
<the pulled zip>` must report 0 problems.

### Workspace-only export (broadcast bridge, or 白い熊 hands one over)
Get the export (EXPORT_WORKSPACE + `adb pull` as above, or 白い熊's manual `Setup → Export` into
`~/tmp/`). Re-explode + commit:
```bash
D="$HOME/〇/[666] 私資料/[666][60792] 白い熊 自由作業盤"
python3 "$D/scripts/explode.py" <export.json>   # or no arg: newest ~/tmp export
git -C "$D" add -A
git -C "$D" -c user.name="白い熊" commit -m "Sync export <appVersion> (<YYYY-MM-DD>)"
```
`explode.py` **wipes & rewrites** the tree (everything but `.git/`, `scripts/`, `data/` and the dotfiles/docs),
so items deleted in the app show up as removed files in `git diff`.

### Claude shipped a bundle → 白い熊 OKs it → sync the mirror (REQUIRED workflow)
Whenever you hand 白い熊 a JSON bundle, you **explicitly request confirmation** that it imported / works
(don't move on without asking). **The moment 白い熊 OKs it**, update the mirror to match and commit —
write the bundle's changed objects **verbatim** into the matching per-item files
(`<project>/{tasks,profiles,scenes}/<name>.json`, plus any new profile / scene / variable / `_globals`
entry), then commit. This keeps the mirror current between full exports — e.g. after shipping
`batt-power.v2.json`, update `時間と日付/tasks/時間と日付 ⇨ 起動 ….json` and add the new
`電池ウィジェット・電源` profile + `dt.batt.refresh` task files, then commit. (A periodic full
`Setup → Export` + `explode.py` reconciles the whole snapshot — ids, item-meta, groups, orphans, the
`tapTaskName` backfill — so prefer that when many items moved.)

### Consulting / modifying current content
Read the per-item JSON directly (e.g. `通知明滅/tasks/通知明滅点灯.json`) to see exactly what's
configured — no need to ask 白い熊 to screenshot. To ship an edit back to the phone, wrap the changed
objects in an `OpenTaskerBundle` (`schemaVersion` + `appVersion` + **`exportedAtEpochMs`** + the arrays —
see the `bundle-required-fields` memory) and push the bundle to `/sdcard/tmp/`.

## Rules
- The phone's Room DB is the source of truth; the mirror reflects the **last export**. After 白い熊 edits
  things in the app, get a fresh export before trusting the mirror for those items.
- **This mirror is LOCAL-only — it has NO github/remote, and never will.** It is *our* private version
  control; it just lives on disk. So "pushing" the mirror only ever means a local `git commit`.
- **Sync the mirror the moment 白い熊 OKs a shipped bundle** (the workflow above) and commit it then.
- **On 白い熊's “Push”, commit + push BOTH repos:** the code repo (`custom` →
  `git push --force-with-lease origin custom`; `master` fast-forwards) AND this mirror (a local
  `commit` only — no push). Don't push the mirror anywhere; don't skip it either.
- **No Claude attribution** in commits (global rule).
- `git`/`scp` run **unsandboxed** (`dangerouslyDisableSandbox: true`).
