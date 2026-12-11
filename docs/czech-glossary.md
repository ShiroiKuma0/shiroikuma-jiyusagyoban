# Czech for 白い熊 自由作業盤 — glossary and style (binding for every translator)

The app is 白い熊 自由作業盤, an Android automation app in the style of Tasker. Its owner is
白い熊 (never translate or transliterate that name). We are adding a FULL, PROPER Czech
translation: natural Czech as a native Czech software translator would write it — not word for
word, not machine-flavoured, no anglicism where an ordinary Czech word exists.

## Register
- Buttons, menu items, actions, toggles: infinitive — „Uložit“, „Spustit úlohu“, „Zrušit“.
- Messages, hints, descriptions, instructions: polite plural (vykání) — „Klepněte…“, „Zkontrolujte…“.
- Headings and labels: nominal — „Nastavení oznámení“.
- Keep the length close to the English where it is a short label (buttons, chips, column heads).

## Typography
- Czech quotation marks „…“ (and ‚…‘ inside). Never "…" or “…” in Czech text — except where the
  English uses quotes around a literal that is machine text (a variable name, a path): keep that
  literal exactly, and use „…“ around it only if the English quoted it.
- Ellipsis …, en dash – for ranges, em dash — for breaks (as in the English).
- Decimal separators come from the code (locale-formatted); do not change format specifiers.

## Never translate, keep exactly
- Every placeholder: %s %d %1$s %2$d %.1f %% {0} {index} {fold:…} {icon:…|…}, ${…} — same set,
  you MAY reorder positional ones (%1$s, %2$s) for Czech word order.
- Escapes: \n \t \\ \' \" and XML entities (&lt; &amp; …), CDATA, HTML tags (<b>, <i>, <u>, <br/>).
- Japanese text in the English source (project names like 健康, 物理鍵, task names, 白い熊 …),
  app names (白い熊 GNU Jami, 白い熊 音声, Tasker, Shizuku, Termux, Huawei Health, WireGuard…),
  package names, variable names (%Foo), file names, paths, code, units in code (ms, KB),
  intent actions, keyboard keys, regexes, JSON.
- Product names of protocols and standards: HRV, RMSSD, SDNN, PPG, SpO₂, BLE, GNSS, AGNSS, ESH…

## Terms (use exactly these, consistently)
| English | Czech |
| --- | --- |
| task | úloha |
| profile | profil |
| scene | scéna |
| variable (global / local) | proměnná (globální / místní) |
| project | projekt |
| action | akce |
| event | událost |
| state | stav |
| condition | podmínka |
| context (of a profile) | kontext |
| trigger | spouštěč |
| group | skupina |
| widget | widget |
| (pinned) shortcut | zástupce |
| bundle (import file) | balíček |
| workspace | pracovní prostor |
| export / import | export / import; Exportovat / Importovat |
| backup / restore | záloha / obnovení; Zálohovat / Obnovit |
| Run Log | Protokol spuštění |
| run (a task) | spustit; a run = běh / spuštění |
| enabled / disabled | zapnuto / vypnuto (zapnout / vypnout) |
| settings | nastavení |
| directory | adresář — NEVER „složka“ (hard rule of the owner) |
| file | soubor |
| permission | oprávnění |
| accessibility service | služba přístupnosti |
| notification / notification access | oznámení / přístup k oznámením |
| notification listener | posluchač oznámení |
| “Display over other apps” | „Zobrazení přes ostatní aplikace“ |
| device admin | správce zařízení |
| Write Settings | „Úprava nastavení systému“ |
| battery optimization | optimalizace baterie |
| Flash (the short overlay message) | Hlášení (the action name: „Hlášení“) |
| overlay | překryvná vrstva (short: překryv) |
| dialog | dialog |
| button | tlačítko |
| switch / toggle | přepínač |
| pill (the outlined button) | tlačítko |
| tap / long press / swipe / drag | klepnutí, klepnout / dlouhé stisknutí, podržet / přejetí, přejet / přetáhnout |
| screen / lock screen / home screen | obrazovka / zamykací obrazovka / plocha |
| the Desktop (白い熊's launcher) | Plocha (capitalised) |
| launcher | spouštěč aplikací |
| app | aplikace |
| package | balíček aplikace (or keep the package name) |
| token / automation token | token / automatizační token |
| default | výchozí |
| delete / remove | smazat / odebrat |
| Cancel / OK / Close / Save / Done / Back | Zrušit / OK / Zavřít / Uložit / Hotovo / Zpět |
| Yes / No | Ano / Ne |
| search | hledat; search field = vyhledávání |
| colour / theme / accent | barva / motiv / zvýrazňující barva |
| watch / band | hodinky / náramek |
| sync | synchronizace; Synchronizovat |
| heart rate / resting heart rate | tepová frekvence / klidová tepová frekvence |
| bpm | tepů/min |
| HRV | HRV (variabilita srdeční frekvence) |
| blood oxygen, SpO₂ | okysličení krve, SpO₂ |
| blood pressure | krevní tlak |
| sleep / deep / light / REM / awake / nap | spánek / hluboký / lehký / REM / bdění / zdřímnutí |
| night / bedtime / waking | noc / ulehnutí / probuzení |
| stress | stres |
| workout | cvičení |
| steps | kroky |
| grade (1–5) | stupeň (hodnocení) |
| baseline | výchozí úroveň |
| recovery | zotavení |
| health index | index zdraví |
| deviation strip | pás odchylek |
| card (UI card) | karta |
| chart | graf |
| h / min / s / d (units) | h / min / s / d |

## What not to do
- Do not add, drop or merge entries. One Czech entry per English entry, in the same order.
- Do not translate keys, names (`name="…"`) or the `= English` lines.
- Do not invent facts; if the English is cryptic, translate it as closely as natural Czech allows.
- The Japanese translation (path given in your brief) may help you understand an ambiguous English
  string; translate from the ENGLISH.
