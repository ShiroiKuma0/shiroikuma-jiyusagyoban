# CLAUDE.md — guide for Claude Code in this repo

**shiroikuma-jiyusagyoban** — 白い熊's fork of [RuleDeck](https://github.com/SysAdminDoc/RuleDeck)
(called OpenTasker until its 1.0.0), a FOSS, Tasker-style Android automation app (native Kotlin +
Jetpack Compose, Room, WorkManager; no native code). Renamed to install side-by-side with upstream. The
fork began by adding a **generic "Send Intent" action** so tasks can fire arbitrary Android intents —
specifically the token-gated automation intents exposed by the sister apps (e.g. `白い熊 GNU Jami` /
`shiroikuma.jami`'s send-message / place-call / open-conversation intents); it now carries 白い熊's
whole automation workspace.

This repo (`ShiroiKuma0/shiroikuma-jiyusagyoban`) is a fork. We track upstream
(`SysAdminDoc/RuleDeck`) on `master` and layer our customizations on `custom`.

## Sync, commit, release

Sync, commit and release are the global skills “up”, “c” and “p”, with this repository's sheet
`~/.claude/skills/up/repos/shiroikuma-jiyusagyoban.md` (build command, delivery, extra steps, what
must survive a sync). The fork's history is `CHANGELOG-shiroikuma.md`; `CHANGELOG.md` is upstream's.

## Tasker reference projects (for porting)

白い熊's full Tasker setup lives **version-controlled, one XML per entity**, at
`~/〇/[666] 私資料/[666][1074] tasker/` — each `<project>/` has `tasks/*.tsk.xml`,
`profiles/*.prf.xml`, `scenes/*.scn.xml`, `_project.xml`. This is the source when porting a Tasker
project into the app (e.g. `時間   日付` → the kanji clock; `電池線` → the battery line). The path
has spaces and literal `[...]`, so quote it: `"$HOME/〇/[666] 私資料/[666][1074] tasker"`. Tasker action
codes are decoded via that dir's `.claude/skills/tasker-action-codes/references/action_codes.md`.

## Workspace mirror (our app's current content)

A version-controlled **exploded** mirror of the whole 白い熊 自由作業盤 workspace lives at
`~/〇/[666] 私資料/[666][60792] 白い熊 自由作業盤` — one JSON per task/profile/scene/widget-template,
grouped by project (`<project>/{tasks,profiles,scenes}/`, `_widgets/`, `_orphans/`, `_globals/`). Consult
the per-item JSON directly instead of asking 白い熊 to screenshot. Since 2026-10-13 it also holds the app's
internal data under `data/` (健康, 言語島, maps, fonts, icons, the satellite capture): “export all” is the
`EXPORT_DATA` backup ZIP → `scripts/explode-data.py` (both halves) → commit; `scripts/implode.py` rebuilds an
importable ZIP from any commit. The repo has no remote, ever. Canonical procedure: **`docs/workspace-mirror.md`**.

## Fork workflow — READ THIS FIRST

### Git remotes & branches
- `origin` → `git@github.com:ShiroiKuma0/shiroikuma-jiyusagyoban` (push here).
- `upstream` → `https://github.com/SysAdminDoc/RuleDeck` (fetch only) — the address upstream itself
  declared at the rename. **Unreachable since about 2026-11-27**; see “Upstream went dark” below.
- `master` — mirrors upstream, **fast-forward only**, no fork work.
- `custom` — all our work; rebased onto `master` on each upstream sync.

### Our customizations (install identity + build)
| What | Value | Where |
| --- | --- | --- |
| applicationId | `shiroikuma.jiyusagyoban` | `app/build.gradle.kts` → `defaultConfig` |
| namespace (R/BuildConfig pkg) | `com.sysadmindoc.ruledeck` (upstream's, since the 1.0.0 rename) | `app/build.gradle.kts` |
| App label | `白い熊 自由作業盤` | `app_name` in `app/src/main/res/values/strings.xml` |
| App icon | black-yellow (yellow foreground + black background) | `app/src/main/res/mipmap/*`, `values/colors.xml` |
| Version | `versionName = "<OWN_VERSION>+NNN"` (our own, e.g. `1.1.0+000`), `versionCode = FORK_VERSION_CODE` | `app/build.gradle.kts` fork blocks, `gradle.properties` |
| Signing | gitignored `keystore.properties` → `~/.android-keystores/shiroikuma-jiyusagyoban.jks` (alias `sagyoban`) | `app/build.gradle.kts` |

### Versioning & APK naming
- **The version is our own since 2026-12-14** (白い熊: “Let's bump to 1.1.0+000”): `<X.Y.Z>+<NNN>`,
  first build `1.1.0+000`. Upstream has been private since 2026-11-27, so the upstream pin
  (`1.0.0+2026-11-26.20-07.g734d4dbe+NNN`, last build `+093`) left the name. `1.1.0` sorts after
  every pinned name.
- **Before every build, propose the step and wait** (白い熊, 2026-12-14). When 白い熊 tells you to
  build something, first say which the next build should be, with the reason, and build only after
  the confirmation:
  - `+001` — the counter alone: a fix, a refinement, a rebuild of the same thing;
  - `0.0.1+000` — the third number: a new, self-contained piece of functionality;
  - `0.1.0+000` — the second number: a new area of the app, or a change one has to relearn;
  - `1.0.0+000` — the first number: a break — data, format or contract no longer compatible.
  A raised number sets every number to its right to 0 and the counter to `+000`.
- `gradle.properties` holds the NEXT build: `OWN_VERSION` (the three numbers, changed by hand on a
  confirmed step, together with `BUILD_NUMBER=0`), `BUILD_NUMBER` (the `+NNN`, zero-padded in the
  name only; `buildFork` raises it by one) and `FORK_VERSION_CODE` (the versionCode — a plain
  number, one higher with every build, never reset, computed from nothing; it started at 1000063 on
  2026-12-08, and went on unchanged across the change of scheme).
- Upstream's own literals in `app/build.gradle.kts`, `appVersionName` (`1.0.0`) / `appVersionCode`
  (`100`), stay as upstream wrote them and are **never hand-edited**; they are no longer in our name.
- **If upstream returns:** empty `OWN_VERSION`, and the pinned name is back —
  `<upstream>+<base date>.<HH-MM>.g<sha8>+NNN`, the pin being `git merge-base HEAD master` shortened
  to 8 characters with that commit's committer date and time in UTC (`%ct` epoch →
  `yyyy-MM-dd.HH-mm`; never `--date=format:`), the counter starting again at `+000` on every new
  pin (`LAST_BUILT_PIN`). The code for it is kept in the fork blocks.
- `adb install -r -d` (`-d` allows a version-code downgrade) is only for a *deliberate* rollback to an
  older APK. Never `adb uninstall` — that wipes the workspace database.
- APK: `shiroikuma-jiyusagyoban_<versionName>_arm64-v8a.apk`, copied to `~/tmp/`. The versionName
  never contains `_` (not legal in a Debian version; the electron-builder sister forks build
  `.deb`/`.rpm` from this same string) or `~` (`git check-ref-format` rejects it, so it could not be
  the release tag).

### Build commands
```bash
# Our build: signed release → ~/tmp + bump BUILD_NUMBER (use this)
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew buildFork < /dev/null
# Release APK only (no copy / no bump)
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew assembleRelease
```
Distribution profiles (`-PruleDeckDistribution=standard|fdroid|play`) are upstream's; we ship the
default **`standard`**.

### Seeing the UI without the phone — Compose screenshot previews
```bash
# Render every @PreviewTest preview to app/src/screenshotTestDebug/reference/ (and .../outputs/…/rendered/)
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew updateDebugScreenshotTest < /dev/null
# Compare the current render against those committed references instead of overwriting them
JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew validateDebugScreenshotTest < /dev/null
```
Previews live in `app/src/screenshotTest/kotlin/…`. This is how a layout gets LOOKED at from this end:
白い熊's phone is normally locked, so `adb shell screencap` returns black or the keyguard and no
screenshot of the running app is possible.

- **Every preview needs `@PreviewTest` (`com.android.tools.screenshot.PreviewTest`) as well as
  `@Preview`.** The engine discovers methods carrying `@PreviewTest`; `@Preview` alone is invisible to
  it and the task dies with *"There are test sources present … did not discover any tests"*, which
  reads like a broken source set rather than a missing annotation. Nothing in this toolchain generates
  the annotation — searched: it exists only in `screenshot-validation-api`, and neither the Gradle
  plugin, the Compose compiler plugin, KSP, nor `compose-preview-detector` emits it. (Diagnosed
  2026-08-17; the plugin version is not the cause — alpha15 and alpha16 behave identically.)
- **Upstream's own `ComposeScreenshotPreviews.kt` was deleted from the fork**, with its 44 reference
  PNGs. It was written against upstream's screen signatures, which this fork has changed
  (`OpenTaskerTheme(darkTheme=/amoled=/highContrast=)`, `ProfilesScreen`'s added `groupOps`/
  `projectFilter`/`projects`/`onReorderProjects`, `DiagnosticsScreen` removed outright), so it could
  not compile and took the whole source set down with it. On a sync, **keep our deletion** — same call
  as the snapshot-schedule UI.

### Toolchain
- JDK **21** at `/usr/lib/jvm/java-21-openjdk-amd64` (the host default `java` is JDK 11; Gradle 9.x
  aborts on it — always set `JAVA_HOME`).
- Android SDK at `~/android-sdk`; `compileSdk 36`, `targetSdk 35`, `minSdk 26`,
  `buildToolsVersion 36.0.0`. Gradle wrapper 9.4.1.

## Architecture (upstream RuleDeck)
- Compose UI; `MainActivity`. Engine in `app/src/main/java/com/sysadmindoc/ruledeck/core/` (and, for the files that declare a manifest component or a worker, `…/com/opentasker/core/` — see the next section) — `engine/Action.kt`
  defines the trivial `Action` interface (`id`, `category`, `suspend run(ctx, args: Map<String,String>)`)
  plus `ActionRegistry`. `actions/*Actions.kt` hold the built-ins; `actions/ActionMetadata.kt` drives the
  editor form fields. Persistence via Room.
- **Our feature work** (the "Send Intent" action) goes under `actions/` (impl + registration in the
  built-in bootstrap + an `ActionMetadata` entry), plus a `<queries>` entry in `AndroidManifest.xml` so
  the explicit intent to `shiroikuma.jami` resolves on Android 11+.

## Upstream went dark (found 2026-11-28)
One day after the rename to RuleDeck the upstream repository disappeared from public GitHub: both
`SysAdminDoc/OpenTasker` and `SysAdminDoc/RuleDeck` answer “Not Found” (a mere rename would
redirect), GitHub no longer lists this repository as a fork (parent “none”), and the other forks were
re-rooted onto the oldest surviving one, `vaimalaviya1233/OpenTasker`. The author's account is alive.

**The author made it private on purpose** (established 2026-12-07) — it was not deleted and not moved:
- On 2026-11-27 at 16:52 UTC the author filed three removal requests, in their own words “I've made
  the repo private”: `offa/android-foss#827`, `timschneeb/awesome-shizuku#206` and
  `ImranR98/apps.obtainium.imranr.dev#2053`. Six minutes later the commit `d11a1f9b` (“Remove RuleDeck
  from the profile”) took the project out of the profile repository `SysAdminDoc/SysAdminDoc`.
- No reason was given. A question in `offa/android-foss#827` (2026-12-02), asking whether it returns
  under another name, stood unanswered on 2026-12-07 — that thread is the place to look for news.
- No new name and no new home, as of 2026-12-07: nothing among the account's public repositories, no
  project on GitLab, Bitbucket or SourceHut, no package on F-Droid or IzzyOnDroid, and a GitHub code
  search for `com.sysadmindoc.ruledeck` finds only this repository. A Codeberg account `SysAdminDoc`
  was registered on 2026-11-25, the day before the rename, and holds no repository — the one other
  place worth a look. (Codeberg's repository search refused the query that day; not searched.)
- GitHub now lists this repository as the parent of `forktnet/opentasker`.

- Our `master` holds the last public upstream state: `734d4dbe` (“record the v1.0.0 release tag”,
  2026-11-26 20:07 UTC). Two surviving forks named RuleDeck stand at exactly that commit, so nothing
  was missed.
- **A failed `git fetch upstream` (“could not read Username”) therefore means “still gone”, not a
  broken set-up.** Check with `gh api repos/SysAdminDoc/RuleDeck`; if it answers, sync as usual.
- **Never rebase onto a third-party fork as if it were upstream.** `dhyankrishna24/RuleDeck` is ahead
  of `734d4dbe`, but by that person's own redesign, not by upstream's work. A different source for
  upstream is 白い熊's decision.
- Until upstream returns the fork continues on its own, **under a version of its own since
  2026-12-14** (`1.1.0+000` onwards — see “Versioning & APK naming”). `master` stays at `734d4dbe`.

## Upstream is RuleDeck now — which names follow it and which never do (1.0.0, 2026-11-26)
Upstream renamed OpenTasker → RuleDeck in one commit (`15667b5f8`): packages `com.opentasker…` →
`com.sysadmindoc.ruledeck…`, and every stored name with them. That is right for a new app id. This
fork keeps its app id and is **updated in place**, so (白い熊's decision, 2026-11-26):

- **Follows upstream:** packages, class names, the namespace, build tooling, Gradle property names,
  wording. Later syncs then merge normally.
- **Never follows:** what Android or another app has stored. (1) Every component the manifest
  declares and every WorkManager worker keeps its old class name — its source file stays under
  `com/opentasker/…` and the manifest names it in full. Renamed, the 21 home-screen widgets, the
  pinned shortcuts, the accessibility service, the notification listener and the device admin would
  be lost on each phone, and `scripts/bridge.py` would address nobody. (2) Stored text values —
  `opentasker.db`, settings file names, intent actions and extras, permissions, channel ids,
  `~/.termux/tasker` — keep their old spelling.
- The two lists are `scripts/stored-names/components.txt` and `literals.txt`. After a sync that
  brings renamed names in: `python3 scripts/keep-stored-names.py` (idempotent; `--report` to look).
  `scripts/apply-upstream-rename.py` was the one-time mechanical half and is not run again.
- **A new manifest component or worker of ours may live in the new package** — only what a phone
  already holds is pinned. Never move a listed one.
- **Check after every sync, before installing:** the new APK's manifest against the installed one,
  component by component (`aapt2 dump xmltree`), and a workspace export before and after the update —
  they must be equal apart from live variables.
- The Tasker XML importer is gone (upstream removed it; 白い熊's decision was to drop it too).

## 言語島 (gengoshima) — the Japanese language-islands suite
The suite in project `日本語 -- [227]`: 白い熊's English sentences in topic islands, translated by
Claude, voiced by 白い熊 音声, played in Listen / Shadow / Recall, kept in step with 白い熊 暗記 and
studied in 白い熊の辞書. **Design record: `docs/gengoshima.md`** — architecture, decisions, the [227][01]
variables, file layout, device facts, verification, open items. Code: `core/gengoshima/`,
`ui/gengoshima/`, `core/onse/`, `core/claude/`; Room v34. The three cross-app contracts:
- 白い熊 音声 (`shiroikuma.onse`) render: `~/git/shiroikuma-onse/docs/sister-app-contract-onse-render.md`
- 白い熊 暗記 (`shiroikuma.anki`) islands sync: `~/git/shiroikuma-anki/docs/sister-app-contract-anki-islands.md`
- 白い熊の辞書 (`shiroikuma.jisho`): intent `shiroikuma.jisho.intent.action.STUDY_AUDIO` (extras `path`, `title`)

The task bundle is generated by `.scratch/build-gengoshima-bundle.py`, which carries the live
settings (the API key above all) over from a fresh export — a settings re-import replaces the task.

## Hard rules
- **Never tell 白い熊 to build a task by hand.** Whenever 白い熊 needs a task (test task, example,
  repro, a widget-driver task, etc.), export it as an importable **JSON bundle** (`OpenTaskerBundle`
  schema — `schemaVersion`/`tasks[]/actions[]` with `type` + `args`) and `adb push` it to
  `/sdcard/tmp/` for 白い熊 to import. Never a tabular spec or "add these actions" instructions.
- **Version every pushed JSON uniquely with a full datetime.** Each bundle/JSON `adb push`ed to the
  phone must carry a `yyyy-MM-dd_HH-mm-ss` stamp (our format — `date +%Y-%m-%d_%H-%M-%S`, to the
  SECOND) in its FILENAME, e.g. `volume-panel-reorder_2026-06-26_12-56-22.json`. Date-only (or a
  `b`/`(2)` suffix) is **not** enough — a same-day re-push must get a fresh stamp so it never collides
  and 白い熊 always knows which is current. State the exact current filename in the handover.
  (See the `version-pushed-files` memory.)
- **NEVER delete an APK from the phone.** No `rm` of a superseded
  `shiroikuma-jiyusagyoban_*.apk` in `/sdcard/tmp/`, no "prune older copies", no tidying — push the
  new one and leave every earlier one where it is. The unique full-datetime/version filename is what
  tells 白い熊 which is current; deleting is never needed for that and throws away a build they may
  still want to roll back to. (白い熊, 2026-08-02 — reinstates the never-prune rule for APKs and
  supersedes the 2026-07-12 "keep only the LATEST copy" note. Matches the global `adb-push` /
  `after-build` standing rule of 2026-07-25.) Imported JSON bundles are unaffected: those may still
  be tidied once imported.
- **Always ask 白い熊 to confirm a shipped bundle, then sync the mirror.** Whenever you hand over a JSON
  bundle, explicitly **request confirmation** that it imported / works. The moment 白い熊 OKs it, update
  the workspace mirror (`~/〇/[666] 私資料/[666][60792] …`) to match and **commit it** — see
  `docs/workspace-mirror.md`.
- **Always run `adb` with `dangerouslyDisableSandbox: true`** (the sandbox blocks adb's server
  socket, so `adb devices` shows empty). Every `adb` invocation goes through the unsandboxed path.
- **Dev cycle (2026-07-12).** The app exposes a broadcast bridge (`WorkspaceTransferReceiver`) for
  headless workspace transfer — `EXPORT_WORKSPACE` writes a full export to `/sdcard/tmp/`,
  `IMPORT_BUNDLE` imports a JSON from there (see `docs/workspace-mirror.md` for the exact
  commands). Before starting new task/profile/scene work: export all → explode into the mirror →
  commit (baseline). During development: build → install → import bundles via the bridge → 白い熊
  tests. On acceptance: export all → sync + commit the mirror → **move** (not copy) the final export
  to `/sdcard/〇/[979] バックアップ/[979][60792] 白い熊 自由作業盤/` and the final APK to
  `/sdcard/〇/[979] バックアップ/` → clean `/sdcard/tmp/` of the cycle's remaining intermediates
  (after a completed cycle it holds none of our files).
- **A Room schema bump must be replayed before it ships:** `python3 scripts/check-room-migration.py`
  (`--all` replays EVERY exported version forward to the current one, which is the check that
  actually covers an installed database — the default span only checks the newest hop).
  Room validates the live database against its exported JSON at OPEN time, so a mismatch as small as a
  missing `DEFAULT NULL` throws rather than opening — and only on a device holding the old database. A
  clean build, a fresh install and the full JVM suite can all pass while every existing install crashes
  on start. Upstream never hits this because it declares column additions as generated
  `AutoMigration`s; the fork registers every migration by hand, so any column whose entity carries
  `@ColumnInfo(defaultValue = …)` must spell the `DEFAULT` out in its own `ALTER TABLE`.
- **Every project has a guide task, `<project> -- [<base number>][000]` (e.g. 「通知履歴 -- [06][447][000]」;
  plain `[000]` where a project has no number), and new functionality updates it in the
  same change.** A full-size markup dialog in English: what to run in which situation, the settings,
  what runs by itself, what to do when it goes wrong. Texts in `.scratch/info/<project>.md`,
  generator `.scratch/build-info-tasks-bundle.py`; the rule and the format are in
  `docs/literate-bundles.md` (“Every project has a guide task”) and `docs/project-guides-format.md`.
  (白い熊, 2026-12-10.) **Every guide also has a Japanese text (`.scratch/info/ja/<project>.md`,
  since 2026-12-11), and 健康 a Czech one (`.scratch/info/cs/`): all of a guide's languages are
  updated in the same change**; the dialog carries `text_ja` / `text_cs`, shown when the app's
  language is that one.
- **What a task shows is Japanese when the app is in Japanese** (白い熊, 2026-12-11). Any action
  argument `K` may have a variant `K_ja` (or `K_cs`), used in place of `K` when the app's language is
  that one; scene element texts likewise. A new or reworded flash, dialog, notification or scene
  label that is not pure Japanese ships with its `_ja` variant in the same bundle. Never a variant
  for a value the task compares, stores or sends (a menu item compared by its text, a message, a
  variable's value). Translations: `.scratch/ja-variants/<project>.json`, applied to a fresh export
  by `.scratch/apply-ja-variants.py`; the rule is in `docs/literate-bundles.md` (“A text in another
  language”).
- **The app is translated into Japanese AND Czech** (Czech since 2026-12-10). Every string added or
  reworded gets both translations in the same change — `values-ja`/`values-cs`, `i18n/ja`/`i18n/cs`,
  and the third argument of every `Loc(en, ja, cs)` in the 健康 window. `TranslationCoverageTest`
  (one class per language) fails a build that misses one. Czech terms: úloha, profil, scéna,
  proměnná, projekt, akce, adresář (never „složka“).
- **健康 is also exported in Czech as „Zdraví“ for another phone** (白い熊, 2026-12-12). A new or
  reworded shown text in 健康 ships with its `_cs` variant, and a new task, profile or scene with
  its Czech name and note in the recipe `%Export_cs` (or in its `drop`) — in the same change;
  otherwise the next export stops. A shipped name never changes. The conversion runs in the app,
  the Czech lives inside the workspace, the output goes to the directory chosen last and never to
  a “〇” directory. Procedure, files and the PC dry run: `docs/project-export.md`.
- `keystore.properties` and `*.jks` are gitignored — never commit them.
