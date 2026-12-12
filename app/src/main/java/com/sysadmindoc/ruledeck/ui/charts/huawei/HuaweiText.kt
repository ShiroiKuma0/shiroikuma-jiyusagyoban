package com.sysadmindoc.ruledeck.ui.charts.huawei

import com.sysadmindoc.ruledeck.core.huawei.HealthTaskNames
import com.sysadmindoc.ruledeck.core.huawei.named
import com.sysadmindoc.ruledeck.ui.charts.Loc

/**
 * Every string the Huawei report shows, in both languages.
 *
 * Reuses `Loc`, `BandLanguage` and `LocalBandLanguage` from the Hume side unchanged — none of that
 * machinery was ever device-specific, and `Loc`'s lack of a single-argument constructor is what
 * makes a missing translation a compile error rather than a blank on screen.
 *
 * **It does NOT reuse `BandText`, and the duplication is deliberate.** That object is 213 entries
 * describing recovery, sleep stages, felt ratings and index components this report does not have.
 * Extracting a shared subset would mean editing the one file 白い熊 asked to leave untouched while
 * both bands run in parallel; copying forty pairs is far cheaper than churning the Hume report. When
 * the Huawei side becomes primary this object is the survivor and `BandText` shrinks.
 *
 * `Loc` is `(en, ja)` — **English first**. Both are `String`, so a swapped pair compiles and renders
 * every sheet in the wrong language; twenty of them were inverted when the spec table was written.
 * `HuaweiStringsTest` checks for CJK in the English slot.
 */
object HuaweiText {

    // --- window chrome -------------------------------------------------------------------------
    val title = Loc("Health (Huawei)", "健康（Huawei）", "Zdraví (Huawei)")
    val back = Loc("Back", "戻る", "Zpět")
    /** For the ⓘ beside a button, read out by a screen reader. */
    val info = Loc("info", "情報", "informace")

    // --- the headings of a metric's info sheet --------------------------------------------------
    val infoWhat = Loc("What it is", "これは何か", "Co to je")
    val infoHow = Loc("How it is measured", "どう測っているか", "Jak se měří")
    val infoRead = Loc("How to read it", "どう読むか", "Jak to číst")
    val infoCaveat = Loc("What we do not know", "分かっていないこと", "Co nevíme")

    // --- 機能訓練 ------------------------------------------------------------------------------
    val rehabTitle = Loc("Rehab", "機能訓練", "Rehabilitace")
    val rehabSummary = Loc(
        "Done on %d of the last %d days",
        "直近 %2\$d 日のうち %1\$d 日",
        "Splněno %d z posledních %d dnů",
    )
    val rehabHint = Loc(
        "Tap any day to tick it off, or to take the tick back.",
        "どの日でも押せば付けられる。押し直せば取り消せる。",
        "Klepnutím na kterýkoli den jej odškrtnete, dalším klepnutím odškrtnutí zrušíte.",
    )
    val rehabLegend = Loc(
        "A yellow square is a day the exercises were done. Everything else is simply a day with no "
            + "record — a gap is not a failure, it is a gap.",
        "黄色の升はした日。それ以外は記録の無い日というだけで、空きは失敗ではなく空きである。",
        "Žlutý čtverec je den, kdy byla cvičení provedena. Vše ostatní je prostě den bez záznamu — "
            + "mezera není selhání, je to mezera.",
    )
    val rehabOpen = Loc("Every day on record", "すべての記録", "Všechny zaznamenané dny")
    val rehabDone = Loc("Done", "した", "Splněno")
    val rehabNotDone = Loc("Not done", "していない", "Nesplněno")

    // --- the about card ------------------------------------------------------------------------
    val facesTitle = Loc("Watch faces", "文字盤", "Ciferníky")
    val facesInstall = Loc("Install", "入れる", "Nainstalovat")
    val facesNoPreview = Loc("no picture", "画像なし", "bez obrázku")
    val facesRead = Loc("Read the watch", "時計を読む", "Načíst hodinky")
    val facesBandTitle = Loc("On the watch", "時計の中", "V hodinkách")
    val facesOnBand = Loc("✓ on the watch", "✓ 時計に有り", "✓ v hodinkách")
    val facesDelete = Loc("Remove", "外す", "Odebrat")

    val facesActivate = Loc("Show on watch", "盤面にする", "Zobrazit na hodinkách")
    val facesActivating = Loc("bringing it to the front…", "前に出しています…", "přenáší se do popředí…")
    val walksOpen = Loc("Open", "開く", "Otevřít")
    /**
     * What a cell says while the area's base map is being fetched.
     *
     * It used to read "No map cached for this area yet", which states a fact and asks 白い熊 to do
     * something about it — and was read, correctly, as the feature being broken (白い熊,
     * 2026-09-04). The screen knows what is missing and who to ask, so it asks; this says so.
     */
    val walksAskingMap = Loc(
        "Asking 白い熊 地図 for this area…",
        "白い熊 地図 にこの辺りの地図を頼んでいます…",
        "Žádám 白い熊 地図 o mapu této oblasti…",
    )
    val walksGetMap = Loc("Get the map for this area", "この辺りの地図を取る", "Získat mapu této oblasti")
    val walksMapShared = Loc(
        "Drawn over a shared map — one map serves every walk in the area.",
        "共有の地図に重ねて描いています。同じ辺りの運動は一枚で足ります。",
        "Vykresleno přes sdílenou mapu — jedna mapa slouží všem procházkám v oblasti.",
    )
    val walksZoomOpen = Loc("Tap the map to zoom in", "地図を軽く叩くと拡大します", "Klepnutím na mapu ji přiblížíte")
    /** Shown when the band recorded materially less of the walk than it says the walk was. */
    val walksRoutePartial = Loc(
        "Part of this walk was never recorded — the route shows %1\$s of %2\$s.",
        "この運動は一部しか記録されていません。経路は %2\$s のうち %1\$s です。",
        "Část této procházky nebyla vůbec zaznamenána — trasa ukazuje %1\$s z %2\$s.",
    )
    val walksFirstFixLate = Loc(
        "GPS did not fix until %s into the walk.",
        "GPS が測位できたのは開始 %s 後でした。",
        "GPS určilo polohu až %s po začátku procházky.",
    )
    val walksFirstFix = Loc("first fix %s in", "初測位 開始%s後", "první poloha po %s")
    /** The grid cell has no room for a sentence — one word, and the detail explains it. */
    val walksPartialShort = Loc("partial route", "経路 一部", "neúplná trasa")
    val walksZoomClose = Loc("Close", "閉じる", "Zavřít")
    val walksZoomHint = Loc(
        "Pinch to zoom · drag to move · double tap to fill or fit",
        "つまんで拡大・引いて移動・二度叩きで全体と拡大を切り替え",
        "Sevřením přiblížíte · přetažením posunete · dvojím klepnutím vyplníte nebo přizpůsobíte",
    )
    val walksZoomFetching = Loc(
        "Asking 白い熊 地図 for a sharper map of this walk…",
        "白い熊 地図 にこの運動の詳しい地図を頼んでいます…",
        "Žádám 白い熊 地図 o ostřejší mapu této procházky…",
    )

    val facesFullTitle = Loc("The watch is full", "時計が一杯", "Hodinky jsou plné")
    val facesFullBody = Loc(
        "Every slot is taken, so one face has to go before this one can be installed. Removing a face from the watch does not lose it — the library keeps its copy and it can be installed again.",
        "空きがないので、入れる前に一つ外す必要がある。時計から外しても失われない — 控えはこの一覧に残るので、いつでも入れ直せる。",
        "Všechna místa jsou obsazená, takže před instalací tohoto ciferníku musí jeden odejít. "
            + "Odebráním z hodinek se ciferník neztratí — knihovna si ponechává jeho kopii "
            + "a lze ho nainstalovat znovu.",
    )
    val facesFullPick = Loc("Which face should go?", "どれを外す？", "Který ciferník má odejít?")
    val facesFullConfirm = Loc("Remove and install", "外して入れる", "Odebrat a nainstalovat")
    val facesCancel = Loc("Cancel", "やめる", "Zrušit")
    val facesUnknownFace = Loc("not in this library", "控えなし", "není v této knihovně")
    val facesShowing = Loc("showing now", "表示中", "právě zobrazen")
    // The one-line results of the faces window, each after the face's name and a dash.
    val facesCouldNotOpen = Loc("could not open %s", "%s を開けなかった", "%s se nepodařilo otevřít")
    val facesRemoved = Loc("removed", "外した", "odebrán")
    val facesStillOnWatch = Loc("still on the watch", "まだ時計に残っている", "stále v hodinkách")
    val facesNowShowing = Loc("showing", "表示中", "zobrazen")
    val facesKeptOld = Loc(
        "the watch kept the face it had; install it again to change the screen",
        "時計は元の文字盤のまま。画面を替えるには入れ直すこと",
        "hodinky si ponechaly dosavadní ciferník; chcete-li obrazovku změnit, nainstalujte ho znovu",
    )
    val facesUnknownOnBand = Loc("not in this library", "この庫に無い", "není v této knihovně")
    val facesCountUnit = Loc("faces", "文字盤", "ciferníků")
    val facesCountMine = Loc("in this library", "この庫の分", "v této knihovně")
    val facesCountOther = Loc("from elsewhere", "他から", "odjinud")
    val facesFree = Loc("free space", "空き", "volné místo")

    // ── naming the faces this library has no copy of ──────────────────────────────────────────
    val facesIdentify = Loc("Name the watch's own faces", "時計側の面に名前を", "Pojmenovat vlastní ciferníky hodinek")
    val facesIdentifyTitle = Loc("Which face is on the watch?", "今どの面か", "Který ciferník je na hodinkách?")
    val facesIdentifyHow = Loc(
        "Swipe through the faces on the watch. Whichever one it lands on is read back here — give " +
            "it a name and it stops being a bare number when the watch is full.",
        "時計で面を切り替えてください。今出ている面がここに出ます。名前を付ければ、" +
            "一杯になったときに数字だけで選ばずに済みます。",
        "Projděte přejetím ciferníky na hodinkách. Ten, na kterém se zastavíte, se zobrazí zde — " +
            "pojmenujte ho a až budou hodinky plné, nebude to už jen holé číslo.",
    )
    val facesIdentifyWaiting = Loc("Reading the watch…", "時計を読んでいます…", "Načítám hodinky…")
    val facesIdentifyNone = Loc(
        "The watch does not say which face is showing.",
        "今の面が分かりません。",
        "Hodinky neuvádějí, který ciferník je zobrazen.",
    )
    val facesIdentifyName = Loc("Name for this face", "この面の名前", "Název tohoto ciferníku")
    val facesIdentifySave = Loc("Save the name", "名前を付ける", "Uložit název")
    val facesIdentifySaved = Loc("Saved", "保存しました", "Uloženo")
    val facesIdentifySavedAs = Loc("Saved as", "名前", "Uloženo jako")
    val facesIdentifyForget = Loc("Remove the name", "名前を消す", "Odebrat název")
    val facesIdentifyDone = Loc("Done", "終わり", "Hotovo")
    val facesIdentifyInLibrary = Loc("already in this library", "この庫にある", "už je v této knihovně")
    val facesKeep = Loc("named — keep", "名前あり — 残す", "pojmenován — ponechat")
    val facesStrangersNote = Loc(
        "Installed from somewhere else, so this library has no copy. Removing one is final — it " +
            "cannot be put back from here.",
        "他所から入った面で、この庫に控えがありません。消したら戻せません。",
        "Nainstalováno odjinud, takže tato knihovna nemá kopii. Odebrání je konečné — odsud " +
            "ho nelze vrátit.",
    )
    val facesRemoveConfirmTitle = Loc("Remove this face?", "この面を消しますか", "Odebrat tento ciferník?")
    val facesRemoveConfirmBody = Loc(
        "This library has no copy of it, so it cannot be reinstalled from here. Only the watch's " +
            "own source could bring it back.",
        "この庫に控えがないので、ここからは入れ直せません。",
        "Tato knihovna nemá jeho kopii, takže ho odsud nelze znovu nainstalovat. Vrátit ho může " +
            "jen původní zdroj hodinek.",
    )
    val facesRemoveConfirmYes = Loc("Remove it", "消す", "Odebrat")
    val facesRemoveCancel = Loc("Keep it", "やめる", "Ponechat")
    val facesBandNever = Loc(
        "The watch has not been read yet. Reading it takes a few seconds and needs the watch nearby.",
        "まだ時計を読んでいない。読むには数秒かかり、時計が近くに要る。",
        "Hodinky zatím nebyly načteny. Načtení trvá několik sekund a hodinky musí být nablízku.",
    )
    val facesEmpty = Loc(
        "No faces in this directory yet. Faces are captured from Huawei Health — they cannot be " +
            "made here.",
        "この場所にはまだ文字盤が無い。文字盤は Huawei Health から捕獲するもので、ここでは作れない。",
        "V tomto adresáři zatím nejsou žádné ciferníky. Ciferníky se zachytávají z Huawei Health — " +
            "zde je vytvořit nelze.",
    )
    val facesBusy = Loc(
        "The watch takes one at a time.",
        "時計は一度に一つしか受け取らない。",
        "Hodinky přijímají jen jeden najednou.",
    )

    // --- バンドの時計 ---------------------------------------------------------------------------
    val clockTitle = Loc("Watch clock", "時計の時刻", "Čas hodinek")
    val clockWhy = Loc(
        "Stands the watch's clock wherever a face needs looking at. Nothing is harmed: every "
            + "connection announces the phone's time, so the real one comes back by itself.",
        "文字盤を見たい時刻に時計の時刻を合わせる。壊れるものではない — 接続のたびに電話の時刻が"
            + "伝わるので、本当の時刻はひとりでに戻る。",
        "Nastaví hodinky na čas, ve kterém si chcete ciferník prohlédnout. Nic se tím nepoškodí: "
            + "každé připojení předá čas telefonu, takže se skutečný čas vrátí sám.",
    )
    val clockUseNow = Loc("The phone's time", "電話の時刻", "Čas telefonu")
    val clockDate = Loc("Date", "日付", "Datum")
    val clockChange = Loc("Change", "変える", "Změnit")
    val clockOnTheHour = Loc("On the hour", "丁度", "Celá hodina")
    val clockHalfPast = Loc("Half past", "半", "Půl")
    val clockSeconds = Loc("The seconds are sent as zero.", "秒は 〇 で送る。", "Sekundy se odesílají jako nula.")
    val clockSet = Loc("Set the watch's clock", "時計の時刻を合わせる", "Nastavit čas hodinek")
    val clockSetting = Loc("Setting…", "合わせている…", "Nastavuji…")
    val clockFailed = Loc("The watch did not answer.", "時計が答えなかった。", "Hodinky neodpověděly.")
    val clockPick = Loc("Use this day", "この日にする", "Použít tento den")
    val clockCancel = Loc("Cancel", "やめる", "Zrušit")
    val clockMidnight = Loc(
        "A jump across midnight can disturb the watch's own daily counters, so prefer the smallest "
            + "move that answers the question.",
        "日をまたぐ移動は、時計が持つその日の集計を乱すことがある。用の足りる範囲で、いちばん"
            + "小さく動かすこと。",
        "Skok přes půlnoc může narušit denní počítadla hodinek, proto dejte přednost co nejmenšímu "
            + "posunu, který stačí.",
    )

    val sleepTitle = Loc("Last night", "昨夜の睡眠", "Minulá noc")
    /**
     * The PAGE, which is not one night.
     *
     * The card on the front page shows last night and is titled so. This screen draws every
     * night on record, so borrowing that title labelled a month of sleep as a single night —
     * 白い熊 caught it, 2026-08-23.
     */
    val sleepPageTitle = Loc("Sleep", "睡眠", "Spánek")
    /** Used instead of [sleepTitle] once the newest night is no longer last night. */
    val sleepOlderNight = Loc("Most recent night", "直近の睡眠", "Poslední zaznamenaná noc")
    val sleepStale = Loc("nights ago", "夜前", "nocí zpět")
    val sleepNone = Loc(
        "No night stored yet — sleep arrives with the next sync.",
        "まだ夜の記録がありません。次の同期で入ります。",
        "Zatím není uložena žádná noc — spánek přijde s příští synchronizací.",
    )
    val sleepWhy = Loc(
        "Read from Huawei's own sleep file, not from per-minute samples. The file stores the " +
            "stage blocks and no totals at all, so these figures are added up here the same way " +
            "Huawei's own app adds them up.",
        "Huawei の睡眠ファイルから読んでいる（分ごとの記録ではない）。ファイルは区間だけを持っていて" +
            "合計は一切持たない。だからこの合計は Huawei 純正アプリと同じくこちらで足している。",
        "Načteno z vlastního souboru spánku Huawei, ne z minutových vzorků. Soubor ukládá jen " +
            "úseky fází a žádné součty, proto se tyto hodnoty sčítají zde stejně, jako je sčítá " +
            "vlastní aplikace Huawei.",
    )
    val sleepDeep = Loc("Deep", "深い", "Hluboký")
    val sleepLight = Loc("Light", "浅い", "Lehký")
    val sleepRem = Loc("REM", "レム", "REM")
    val sleepAwake = Loc("Awake", "覚醒", "Bdění")
    val sleepNap = Loc("Nap", "昼寝", "Zdřímnutí")
    val sleepAsleep = Loc("Asleep", "睡眠", "Spánek")
    val sleepBed = Loc("Bed time", "就寝", "Ulehnutí")
    val sleepWoke = Loc("Woke", "起床", "Probuzení")
    val sleepOutside = Loc(
        "Awake outside the recorded span is drawn, not counted.",
        "区間の外側の覚醒は描くだけで数えない。",
        "Bdění mimo zaznamenaný úsek se vykresluje, ale nezapočítává.",
    )
    val sleepMisaligned = Loc(
        "This night's blocks do not line up with the recorded bed and wake times — read the " +
            "shape with care.",
        "この夜は区間が記録された就寝・起床時刻と合わない。形は慎重に読むこと。",
        "Úseky této noci nesouhlasí se zaznamenanými časy ulehnutí a probuzení — průběh " +
            "čtěte opatrně.",
    )

    val sleepEveryNight = Loc("Every night on record", "記録された夜すべて", "Všechny zaznamenané noci")
    val sleepEveryNightNote = Loc(
        "Newest first. Each row is one night from one device — nights before Huawei arrived are the " +
            "Hume band's and say so.",
        "新しい順。各行は一台の機器の一夜 — Huawei が無かった頃の夜は Hume のもので、そう書いてある。",
        "Nejnovější nahoře. Každý řádek je jedna noc z jednoho zařízení — noci z doby před Huawei " +
            "pocházejí z náramku Hume a je to u nich uvedeno.",
    )
    val sleepStages = Loc(
        "deep %d min · light %d min · REM %d min · awake %d min",
        "深い %d 分 ／ 浅い %d 分 ／ REM %d 分 ／ 覚醒 %d 分",
        "hluboký %d min · lehký %d min · REM %d min · bdění %d min",
    )
    val sleepFromHume = Loc("— the Hume band's night", "— Hume の夜", "— noc z náramku Hume")

    // 「運動」 — the walks grid.
    val walksTitle = Loc("Walks", "運動", "Procházky")
    val walksAbout = Loc(
        "Walks recorded by the watch (the Band 11 Pro before it), with their GPS tracks. A walk is not part of the ordinary sync " +
            "— it has to be asked for, so ask when you have recorded one.",
        "時計（以前は Band 11 Pro）が記録した運動と、その GPS の軌跡。運動はふつうの同期には乗らない — " +
            "取りに行く必要があるので、記録した日に押す。",
        "Procházky zaznamenané hodinkami (dříve náramkem Band 11 Pro) i s jejich trasami GPS. " +
            "Procházka není součástí běžné synchronizace — je třeba si o ni říct, takže to " +
            "udělejte, když nějakou zaznamenáte.",
    )
    val walksDownload = Loc("Ask the watch for new walks", "新しい運動を取りに行く", "Vyžádat z hodinek nové procházky")
    val walksEmpty = Loc(
        "No walks yet. Record one with the watch's own Workout app — outdoors, and give it a minute " +
            "to find satellites before you set off.",
        "まだ何も無い。時計の運動アプリで記録を — 屋外で、歩き出す前に一分ほど衛星を待つこと。",
        "Zatím žádné procházky. Zaznamenejte ji vlastní aplikací Cvičení v hodinkách — venku, " +
            "a než vyrazíte, dejte jí minutu na nalezení satelitů.",
    )
    /**
     * The walk that came home without a route.
     *
     * It read "no map yet" until 2026-09-14, which was wrong twice over. The missing thing is the
     * ROUTE, not the map under it — 地図's ground is drawn from coordinates we do not have — and
     * "yet" promises a picture that is never coming: there is no file on the band to fetch and no
     * amount of asking produces one.
     *
     * The walk of 2026-09-13 is what settled it. The band's own list flags workout 46 `track=false`
     * while every other walk in that fortnight is `track=true`, and its summary is an ordinary
     * walk's in every other respect — three heart-rate blocks, a pace block, 1610 m, 2167 steps.
     * A walk it recorded without ever getting a fix (白い熊, 2026-09-14).
     */
    val walksNoFix = Loc(
        "no route — it never got a GPS fix",
        "経路なし — 衛星を捕まえられなかった",
        "bez trasy — GPS nikdy neurčilo polohu",
    )
    /**
     * Fixes on file that would not come back: the row counts points, and rebuilding them from the
     * stored bytes failed.
     *
     * A different fault from [walksNoFix] and it must not borrow its words. The band DID record a
     * route here, so blaming the satellites would send 白い熊 looking at the sky for something that
     * went wrong on this side.
     */
    val walksTrackUnreadable = Loc(
        "route stored, but it would not read",
        "経路は在るが、読めなかった",
        "trasa je uložena, ale nešla načíst",
    )
    val walksSend = Loc("Send to 地図", "地図へ送る", "Odeslat do 地図")
    val walksFixes = Loc("fixes", "点", "bodů")
    val walksNoneFound = Loc(
        "The watch had no new walks.",
        "時計に新しい運動は無かった。",
        "Hodinky neměly žádné nové procházky.",
    )
    val walksOpenIn = Loc("Open in 地図", "地図で開く", "Otevřít v 地図")
    val walksRedraw = Loc("Draw the map again", "地図を描き直す", "Vykreslit mapu znovu")
    val walksChizuFigures = Loc("地図's own reading of the route", "地図が読んだ経路", "Trasa, jak ji změřil 地図")
    val walksMoving = Loc("moving", "移動", "v pohybu")
    /** The band's own figure, which is time-with-the-recorder-running, not wall clock. */
    val walksActive = Loc("active", "実動", "aktivně")
    val walksSteps = Loc("steps", "歩", "kroků")
    val walksCalories = Loc("kcal", "kcal", "kcal")
    val walksClimb = Loc("climb", "上り", "stoupání")
    val walksBandFigures = Loc("The device's own figures", "機器自身の集計", "Vlastní údaje zařízení")

    // 「機能訓練」 — the band's Free exercise, which is what 白い熊 records rehab under.
    val rehabAbout = Loc(
        "The rehab sessions Huawei recorded, under its own Free exercise. No route and no map — " +
            "what is here is the clock, the energy, and the heart rate it took every five " +
            "seconds. The calendar of which days were done is filled from these.",
        "Huawei が「フリー運動」として記録した機能訓練。経路も地図も無い。あるのは時刻と消費、" +
            "そして五秒ごとに測った心拍。やった日の暦はこれで埋まる。",
        "Rehabilitační cvičení, která Huawei zaznamenal jako své Volné cvičení. Bez trasy a bez " +
            "mapy — je tu čas, energie a tepová frekvence měřená každých pět sekund. Z nich se " +
            "plní kalendář splněných dnů.",
    )
    val rehabEmpty = Loc(
        "No rehab sessions yet. Record one on the watch with Free exercise — it needs no satellites, " +
            "so it works indoors.",
        "機能訓練の記録はまだ無い。時計の「フリー運動」で記録する。衛星は要らないので室内でも動く。",
        "Zatím žádná rehabilitační cvičení. Zaznamenejte je na hodinkách jako Volné cvičení — " +
            "nepotřebuje satelity, takže funguje i v interiéru.",
    )
    val rehabCalendar = Loc("Calendar", "暦", "Kalendář")

    /**
     * What one pull actually fetches, said on every window that offers the button.
     *
     * The band is asked for a WINDOW OF TIME, not for a kind — it has no filter to send and a lift
     * costs the same round trips as a walk — so every pull brings back all three and files each
     * where it belongs. That was true from the first day and said nowhere, which is why 白い熊 asked
     * whether lifting was pulling rehab as well (2026-09-11): it was, and so is this window, and the
     * only thing missing was the sentence saying so.
     */
    val pullAllKinds = Loc(
        "One pull fetches every kind — walks, lifting and rehab together — because the watch is " +
            "asked for a stretch of time rather than for a sport. Whatever arrives is filed in its " +
            "own window; this one then reports its share.",
        "取得は一度で全種類を取ってくる。散歩も、重量挙げも、機能訓練も一緒に。" +
            "時計には期間を訊くのであって、種目を訊くのではないから。" +
            "届いたものはそれぞれの窓に仕舞われ、この窓はこの窓の分を報告する。",
        "Jedno stažení přinese všechny druhy — procházky, posilování i rehabilitace najednou — protože " +
            "se hodinek ptáme na časový úsek, ne na sport. Co dorazí, uloží se do svého okna; " +
            "toto okno pak hlásí svůj podíl.",
    )

    /** Heads the tail that names what the other two windows just received. */
    val pullAlso = Loc("also", "他に", "také")
    val windowsTitle = Loc("What Huawei recorded", "Huawei が記録したもの", "Co Huawei zaznamenal")
    val noHeart = Loc("no heart rate recorded", "心拍の記録が無い", "tepová frekvence nezaznamenána")
    val calendarTapNote = Loc(
        "Tap a filled day to open that session.",
        "埋まっている日を押すと、その日の記録が開く。",
        "Klepnutím na vyplněný den otevřete daný záznam.",
    )
    /**
     * What tapping an EMPTY day does, which is different on 機能訓練 and has to say so.
     *
     * Every calendar can be written on now (白い熊, 2026-09-11): a day with no session is the day
     * most worth a sentence, because the thing worth recording is why there was none. 機能訓練 opens
     * its tick as well, since a day done without the band still has to be markable by hand.
     */
    private val calendarEmptyRehab = Loc(
        "Tap an empty day to tick it off by hand, or to write about it.",
        "空いている日を押せば、手で印を付けられる。書き留めることもできる。",
        "Klepnutím na prázdný den jej ručně odškrtnete nebo k němu připíšete poznámku.",
    )
    private val calendarEmptyOther = Loc(
        "Tap an empty day to write about it — why there was none, or what happened instead.",
        "空いている日を押せば、その日について書き留められる。無かった理由でも、代わりに何をしたかでも。",
        "Klepnutím na prázdný den k němu připíšete poznámku — proč žádný záznam nebyl, nebo co " +
            "se dělo místo toho.",
    )

    fun calendarEmptyNote(kind: com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind) =
        if (kind == com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.REHAB) calendarEmptyRehab
        else calendarEmptyOther

    private val calendarAboutRehab = Loc(
        "Filled from the sessions Huawei recorded. A day done without the watch can still be " +
            "marked by hand — tap an empty one.",
        "Huawei が記録した分で埋まる。時計を付けずにやった日は、空いている日を押せば手で印を付けられる。",
        "Plní se z cvičení, která Huawei zaznamenal. Den odcvičený bez hodinek lze označit " +
            "ručně — klepněte na prázdný den.",
    )
    private val calendarAboutRecorded = Loc(
        "Filled from what Huawei recorded.",
        "Huawei が記録した分で埋まる。",
        "Plní se z toho, co Huawei zaznamenal.",
    )

    fun calendarAbout(kind: com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind) =
        if (kind == com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.REHAB) calendarAboutRehab
        else calendarAboutRecorded

    /**
     * One place where a window's words are decided, rather than a conditional at each of them.
     *
     * With two kinds an `if` at every call site was tolerable. With three it is the shape that
     * quietly leaves one of them reading "Walks" because a branch was missed.
     */
    fun titleFor(kind: com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind) = when (kind) {
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.WALK -> walksTitle
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.STRENGTH -> liftTitle
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.REHAB -> rehabTitle
    }

    fun aboutFor(kind: com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind) = when (kind) {
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.WALK -> walksAbout
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.STRENGTH -> liftAbout
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.REHAB -> rehabAbout
    }

    fun emptyFor(kind: com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind) = when (kind) {
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.WALK -> walksEmpty
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.STRENGTH -> liftEmpty
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.REHAB -> rehabEmpty
    }

    fun downloadFor(kind: com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind) =
        if (kind == com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.WALK) walksDownload
        else liftDownload

    fun noneFoundFor(kind: com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind) =
        if (kind == com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.WALK) walksNoneFound
        else liftNoneFound

    /**
     * Blue for a walk, red for lifting, **yellow for 機能訓練**.
     *
     * The yellow is not a new choice. 機能訓練 has been the annotation ink everywhere it appears
     * since the calendar was built — the card, the page, the tiles — so a window titled 機能訓練 in
     * heart-rate red was the odd one out rather than the consistent one (白い熊, 2026-09-04: *"make
     * it yellow — the name and the pill"*).
     *
     * Never the only thing separating the three — the title says which window this is — because
     * 白い熊 is red-green colour blind and a screen that could only be told apart by its accent
     * would be a screen they cannot tell apart.
     */
    fun accentFor(kind: com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind) = when (kind) {
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.WALK ->
            com.sysadmindoc.ruledeck.ui.charts.ChartPalette.STEPS
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.STRENGTH ->
            com.sysadmindoc.ruledeck.ui.charts.ChartPalette.HEART_RATE
        com.sysadmindoc.ruledeck.core.huawei.HuaweiWorkoutStore.Kind.REHAB ->
            com.sysadmindoc.ruledeck.ui.charts.ANNOTATION_INK
    }

    // 「重量挙げ」 — lifting, and the effort figures both it and the walks now carry.
    val liftTitle = Loc("Lifting", "重量挙げ", "Posilování")
    val liftAbout = Loc(
        "The strength sessions Huawei recorded. No route and no map — a lift has neither — so " +
            "what is here is the clock, the energy, and the heart rate it took every five " +
            "seconds while you worked.",
        "Huawei が記録した筋トレ。経路も地図も無い — 重量挙げには無いもの — ので、ここにあるのは" +
            "時刻と消費、そして五秒ごとに測った心拍。",
        "Silová cvičení, která Huawei zaznamenal. Bez trasy a bez mapy — posilování nemá ani " +
            "jedno — takže je tu čas, energie a tepová frekvence měřená každých pět sekund během " +
            "cvičení.",
    )
    val liftEmpty = Loc(
        "No lifting sessions yet. Start one on the watch's own Workout app; it needs no satellites, " +
            "so it records anywhere.",
        "筋トレの記録はまだ無い。時計の運動アプリで始める。衛星は要らないので、どこでも記録される。",
        "Zatím žádná silová cvičení. Spusťte je vlastní aplikací Cvičení v hodinkách; nepotřebuje " +
            "satelity, takže zaznamenává kdekoli.",
    )
    val liftDownload = Loc(
        "Ask the watch for new sessions",
        "新しい記録を取りに行く",
        "Vyžádat z hodinek nová cvičení",
    )
    val liftNoneFound = Loc(
        "The watch had no new sessions.",
        "時計に新しい記録は無かった。",
        "Hodinky neměly žádná nová cvičení.",
    )

    val effortTitle = Loc("Heart rate", "心拍", "Tepová frekvence")
    val effortMean = Loc("mean", "平均", "průměr")
    val effortFromBand = Loc(
        "the device's own reading, taken while the workout ran",
        "運動中に機器自身が測った値",
        "vlastní měření zařízení, pořízené během cvičení",
    )
    val effortRecovery = Loc("recovery", "回復", "zotavení")
    val effortRecoveryNote = Loc(
        "How far the heart fell once the work stopped — twenty-five readings the device takes after " +
            "the workout ends. It does not say how far apart they are, so neither do we.",
        "動きを止めた後に心拍がどこまで下がったか — 運動終了後に機器が取る二十五回の計測。" +
            "その間隔は機器が言わないので、こちらも言わない。",
        "Jak daleko tep klesl po skončení zátěže — dvacet pět měření, která zařízení pořídí po " +
            "skončení cvičení. Neuvádí, jaký je mezi nimi odstup, a tak ho neuvádíme ani my.",
    )
    val effortSplits = Loc("Per kilometre", "1キロごと", "Po kilometrech")
    val walksExportTitle = Loc("Export", "書き出し", "Export")
    val chizuNoDetail = Loc(
        "白い熊 地図 has no map data for this area — only its world basemap, which at this zoom is " +
            "an empty picture. Nothing was cached.",
        "白い熊 地図 にこの辺りの地図が入っていない — 世界地図だけで、この倍率では白紙。" +
            "何も保存していない。",
        "白い熊 地図 nemá pro tuto oblast mapová data — jen svou podkladovou mapu světa, která je " +
            "při tomto přiblížení prázdný obrázek. Nic nebylo uloženo.",
    )
    val chizuNothingDrawn = Loc(
        "白い熊 地図 answered but drew nothing — the picture would have been solid black. " +
            "Nothing was cached; try again.",
        "白い熊 地図 は答えたが何も描かれなかった — 真っ黒な絵になるところだった。" +
            "何も保存していない。もう一度。",
        "白い熊 地図 odpověděl, ale nic nevykreslil — obrázek by byl celý černý. " +
            "Nic nebylo uloženo; zkuste to znovu.",
    )
    val chizuNeedsRebuild = Loc(
        "白い熊 地図 has not been rebuilt for the new hand-over yet. Nothing was sent and nothing " +
            "was lost — opening a walk already in 地図 still works.",
        "白い熊 地図 がまだ新しい受け渡しに対応していない。何も送られず、何も失われていない — " +
            "すでに 地図 にある散歩を開くのは今でも動く。",
        "白い熊 地図 ještě nebyl sestaven pro nové předávání. Nic nebylo odesláno a nic se " +
            "neztratilo — otevření procházky, která už v 地図 je, stále funguje.",
    )
    // The short outcome lines of a hand-over to 白い熊 地図 (HuaweiChizu), shown on the walk's card.
    val chizuNoTrack = Loc(
        "no track to send for this workout",
        "この運動には送る軌跡が無い",
        "toto cvičení nemá žádnou trasu k odeslání",
    )
    val chizuNoToken = Loc(
        "no 地図 token — set %Huawei_ChizuToken",
        "地図 のトークンが無い — %Huawei_ChizuToken を設定すること",
        "chybí token pro 地図 — nastavte %Huawei_ChizuToken",
    )
    val chizuStageTrackFailed = Loc(
        "could not stage the track for 地図",
        "地図 に渡す軌跡を用意できなかった",
        "trasu se nepodařilo připravit pro 地図",
    )
    val chizuStageMapFailed = Loc(
        "could not stage the map for 地図",
        "地図 に渡す地図の置き場を用意できなかった",
        "mapu se nepodařilo připravit pro 地図",
    )
    val chizuNoAnswer = Loc("地図 did not answer", "地図 から返事が無かった", "地図 neodpověděl")
    val chizuSent = Loc("sent to 地図", "地図 に送った", "odesláno do 地図")
    val chizuNoMapWritten = Loc(
        "地図 answered but wrote no map",
        "地図 は答えたが地図を書き出さなかった",
        "地図 odpověděl, ale žádnou mapu nezapsal",
    )
    val chizuMapCached = Loc(
        "map cached for this area",
        "この辺りの地図を保存した",
        "mapa této oblasti uložena",
    )
    val chizuNotSentYet = Loc("not sent to 地図 yet", "まだ 地図 に送っていない", "zatím neodesláno do 地図")
    val chizuOpened = Loc("opened 地図", "地図 を開いた", "地図 otevřen")
    val chizuOpenFailed = Loc("could not open 地図", "地図 を開けなかった", "地図 se nepodařilo otevřít")
    val chizuNotInstalled = Loc(
        "白い熊 地図 is not installed",
        "白い熊 地図 が入っていない",
        "白い熊 地図 není nainstalován",
    )
    /** Says different words from [chizuOpened] on purpose: which path ran is visible on the card. */
    val chizuOpenedOldPath = Loc(
        "opened 地図 — old path, install 地図 5.4.0+024",
        "地図 を開いた — 古い経路。地図 5.4.0+024 を入れること",
        "地図 otevřen — starou cestou, nainstalujte 地図 5.4.0+024",
    )
    val walksNoUsablePoints = Loc(
        "this walk has no usable points",
        "この散歩には使える地点が無い",
        "tato procházka nemá žádné použitelné body",
    )
    // Compact durations — `0h 29m`, `19m 5s`, `45s`, `1.5h` — on the walk, sleep and coverage lines.
    val compactHoursMinutes = Loc("%dh %dm", "%d時間%d分", "%d h %d min")
    val compactMinutesSeconds = Loc("%dm %ds", "%d分%d秒", "%d min %d s")
    val compactMinutes = Loc("%dm", "%d分", "%d min")
    val compactSeconds = Loc("%ds", "%d秒", "%d s")
    val compactHoursDecimal = Loc("%.1fh", "%.1f時間", "%.1f h")
    // Durations on a workout's page, as the watch prints them.
    val minutes = Loc("%d min", "%d分", "%d min")
    val hours = Loc("%d h", "%d時間", "%d h")
    val hoursMinutes = Loc("%d h %d min", "%d時間%d分", "%d h %d min")
    /** The fallback when a failure carries no message of its own. */
    val failed = Loc("failed", "失敗", "selhalo")
    /** A window needs a directory that was never chosen; `%s` is the task that chooses it. */
    val noDirectory = Loc(
        "No directory chosen yet — run “%s” first.",
        "保存先がまだ選ばれていません — 先に「%s」を実行してください。",
        "Adresář ještě není zvolen — nejprve spusťte úlohu „%s“.",
    )
    val walksExportFailed = Loc("could not write the file", "書き出せなかった", "soubor se nepodařilo zapsat")
    /** Said plainly: this one is OURS, averaged from the synced samples, not the band's own number. */
    val walksHeartFromSamples = Loc(
        "mean heart rate over this window, averaged from the synced samples — not the device's own figure",
        "同期した標本から求めたこの区間の平均心拍 — 機器が出す数値そのものではない",
        "průměrná tepová frekvence v tomto úseku, zprůměrovaná ze synchronizovaných vzorků — " +
            "ne vlastní údaj zařízení",
    )
    val walksHeart = Loc("mean HR", "平均心拍", "prům. TF")
    /** First fix to last, stops included. */
    val walksSpan = Loc("span", "通し", "celkem")
    /** 地図's active time — the figure that stands directly against the band's own. */
    val walksAgainstBand = Loc("vs the device", "機器比", "vs. zařízení")
    val walksNoRegion = Loc(
        "This is the route on a blank ground: 地図 has no offline map covering this walk, so there " +
            "was nothing to draw underneath. Download the region in 地図, then press Draw the map " +
            "again — the walk itself does not need re-sending.",
        "経路だけで下地が無い。この散歩を覆う地図を 地図 が持っていないので、下に描くものが無かった。" +
            "地図 でその地域を落としてから「地図を描き直す」を押せばよい。散歩そのものを送り直す必要はない。",
        "Toto je trasa na prázdném podkladu: 地図 nemá offline mapu pokrývající tuto procházku, " +
            "takže nebylo co vykreslit pod ni. Stáhněte oblast v 地図 a pak klepněte na " +
            "„Vykreslit mapu znovu“ — samotnou procházku není třeba odesílat znovu.",
    )
    val walksNoMapLong = Loc(
        "No map yet. 白い熊 地図 draws it: send the track over and it keeps it as one of its own " +
            "tracks, then hands back a picture which is stored here.",
        "地図はまだ無い。描くのは白い熊 地図 — 軌跡を送るとあちらの軌跡として保存され、" +
            "絵が返ってきて、それをここに置く。",
        "Mapa zatím není. Vykresluje ji 白い熊 地図: odešlete mu trasu, on si ji uloží mezi " +
            "své trasy a vrátí obrázek, který se uloží zde.",
    )
    val walksFilesTitle = Loc("Files", "書類", "Soubory")
    val walksSharedNote = Loc(
        "The map comes from 白い熊 地図. It keeps the track; this keeps a copy of the picture, so the " +
            "grid draws without asking another app anything.",
        "地図は白い熊 地図が描いたもの。軌跡はあちらに、絵の写しはこちらに置く — " +
            "一覧を出すのに毎回よそへ問い合わせなくて済むように。",
        "Mapa pochází z 白い熊 地図. Ten uchovává trasu; zde se uchovává kopie obrázku, takže se " +
            "mřížka vykreslí, aniž by se musela na cokoli ptát jiné aplikace.",
    )

    val registerTitle = Loc("Every night and session", "あらゆる夜と運動", "Všechny noci a cvičení")
    val registerSummary = Loc(
        "%d nights on record · %d rated",
        "記録された夜 %d ／ 評価済み %d",
        "zaznamenaných nocí: %d · hodnocených: %d",
    )
    /** Both numbers must come from ONE list of nights — see the note in HuaweiMorningCard. */
    val humeNights = Loc(
        "%d of those %d are the Hume band's — the nights before Huawei arrived. No night is " +
            "built from both.",
        "その %d 夜（全 %d 夜）は Hume のもの — Huawei がまだ無かった頃。両方から作った夜は一つも無い。",
        "%d z těchto %d pochází z náramku Hume — noci z doby před Huawei. Žádná noc není " +
            "sestavena z obou.",
    )

    // 「今朝の体感」 — the one thing on this screen that does not exist unless 白い熊 answers it.
    val morningTitle = Loc("This morning", "今朝の体感", "Dnešní ráno")
    val morningAsk = Loc(
        "How do you feel this morning? Nothing on this page can be filled in later — by evening the " +
            "question is unanswerable and the day stays blank.",
        "今朝の調子は？ あとから埋めることはできない — 夕方には答えようがなく、その日は空のまま残る。",
        "Jak se dnes ráno cítíte? Nic na této stránce nelze vyplnit později — večer už na otázku " +
            "nelze odpovědět a den zůstane prázdný.",
    )
    val morningAnswered = Loc("%s — recorded as %d", "%s — %d で記録済み", "%s — zaznamenáno jako %d")
    val morningScale = Loc("1 is best, 5 is worst.", "1 が最良、5 が最悪。", "1 je nejlepší, 5 nejhorší.")

    val aboutTitle = Loc("About this report", "この画面について", "O této zprávě")
    val aboutBody = Loc(
        "This is the Huawei record — the HUAWEI Band 11 Pro until 2026-10-17, the HUAWEI WATCH D3 "
            + "since. The Hume band it once ran beside was retired on 2026-12-11; its recorded "
            + "nights are kept, in separate tables, and are never averaged together with these.\n\n"
            + "There is no health index and no recovery here yet. Both need sleep, which Huawei "
            + "does not deliver to us yet, and both are scored against baselines built from the "
            + "Hume band's nights — a number computed that way would look comparable and would not "
            + "be.\n\n"
            + "The gate values on every chart below are placeholders, not measurements. The "
            + "coverage card is what replaces them.",
        "Huawei の画面 — 2026-10-17 までは HUAWEI Band 11 Pro、それ以降は HUAWEI WATCH D3。"
            + "以前並べて使っていた Hume バンドは 2026-12-11 に退役した。"
            + "その記録は別の表に残してあり、こちらと平均して混ぜることはしない。\n\n"
            + "健康指数と回復はまだ無い。どちらも睡眠が要るが Huawei からはまだ取れておらず、"
            + "しかも基準値は Hume の夜から作られている — その基準で出した数字は、"
            + "比べられるように見えて比べられない。\n\n"
            + "下のグラフの判定値はどれも仮のもので、実測ではない。カバー率の card がそれを置き換える。",
        "Toto je záznam Huawei — do 2026-10-17 náramek HUAWEI Band 11 Pro, od té doby HUAWEI "
            + "WATCH D3. Náramek Hume, který se dříve používal souběžně, byl 2026-12-11 vyřazen; "
            + "jeho záznamy zůstávají uložené v oddělených tabulkách a s těmito se nikdy neprůměrují.\n\n"
            + "Index zdraví ani zotavení tu zatím nejsou. Obojí potřebuje spánek, který nám Huawei "
            + "zatím nedodává, a obojí se hodnotí vůči výchozím úrovním sestaveným z nocí náramku "
            + "Hume — číslo spočítané takto by vypadalo srovnatelně, a přitom by srovnatelné "
            + "nebylo.\n\n"
            + "Prahové hodnoty u všech grafů níže jsou zástupné, ne naměřené. Nahradí je karta "
            + "pokrytí.",
    )

    // --- sync header ---------------------------------------------------------------------------
    val syncNow = Loc("Sync now", "いま同期", "Synchronizovat")
    val syncing = Loc("Syncing…", "同期中…", "Synchronizuji…")
    val pairFirst = Loc("Pair the watch first", "先に時計と接続", "Nejprve spárujte hodinky")
    val neverSynced = Loc("never synced", "まだ一度も同期していません", "dosud nesynchronizováno")
    val lastSync = Loc("Last sync", "最後の同期", "Poslední synchronizace")
    val battery = Loc("Battery", "電池", "Baterie")
    val firmware = Loc("Firmware", "ファーム", "Firmware")
    val ago = Loc("%s h ago", "%s 時間前", "před %s h")
    val syncCount = Loc("%d syncs on record", "同期の記録 %d 件", "zaznamenaných synchronizací: %d")

    val phaseStarting = Loc("starting", "開始", "spouštím")
    val phaseConnecting = Loc("connecting", "接続中", "připojuji")
    val phaseHandshake = Loc("handshake", "認証中", "ověřuji spojení")
    val phaseDevice = Loc("reading the watch", "時計を読み取り中", "načítám hodinky")
    val phaseCounting = Loc("counting records", "件数を確認中", "počítám záznamy")
    val phaseReading = Loc("reading records", "記録を取得中", "načítám záznamy")
    val phaseWriting = Loc("writing", "書き込み中", "zapisuji")
    val phaseServing = Loc("answering the watch", "時計に応答中", "odpovídám hodinkám")
    val phaseDone = Loc("done", "完了", "hotovo")
    val phaseSatellite = Loc("satellite data", "衛星データ", "satelitní data")
    val phaseSleep = Loc("sleep and beats", "睡眠と心拍", "spánek a tepy")
    val phaseDictionary = Loc(
        "blood pressure, temperature, daily summary",
        "血圧・皮膚温・一日のまとめ",
        "krevní tlak, teplota, denní souhrn",
    )
    val phaseEcg = Loc("ECG", "心電図", "EKG")
    val phasePairing = Loc("pairing", "ペアリング中", "páruji")
    val phaseConfiguring = Loc("configuring", "設定中", "nastavuji")
    val phaseListing = Loc("listing workouts", "運動の一覧を取得中", "načítám seznam cvičení")
    val phaseWorkouts = Loc("fetching workouts", "運動を取得中", "stahuji cvičení")

    /**
     * Worded as a FLOOR and as ONE sync's reach. It is the deepest the watch has answered from in a
     * single sync, never a promise of its buffer — and never the history we hold, which is
     * [historyHeld]. "At least 24.2 h of history observed" read as the latter beside 104 nights.
     */
    val observedDepth = Loc(
        "Watch answered from up to %s h back in one sync",
        "1 回の同期で時計が遡って答えたのは最大 %s 時間前まで",
        "Hodinky v jedné synchronizaci odpověděly až %s h zpětně",
    )
    /** What is stored here, oldest sample to newest: grows with every sync, past the watch's own buffer. */
    val historyHeld = Loc(
        "History held: %s days, since %s",
        "保存している履歴: %s 日分（%s から）",
        "Uložená historie: %s d, od %s",
    )
    val observedDepthUnmeasured = Loc(
        "History depth not measured yet",
        "履歴の深さはまだ測っていません",
        "Hloubka historie zatím nebyla změřena",
    )
    val missingRecords = Loc(
        "⚠ the watch refused %d record(s) on the last sync",
        "⚠ 前回の同期で時計が %d 件の記録を返しませんでした",
        "⚠ hodinky při poslední synchronizaci odmítly záznamy (počet: %d)",
    )

    // --- coverage card -------------------------------------------------------------------------
    val coverageTitle = Loc("Coverage", "カバー率", "Pokrytí")
    val coverageWhy = Loc(
        "How much Huawei actually recorded, and how far apart the readings were. These "
            + "measurements are what will replace the placeholder gate values on the charts.",
        "Huawei が実際にどれだけ記録し、その間隔がどれだけ空いたか。"
            + "ここで測った値が、グラフの仮の判定値を置き換える。",
        "Kolik toho Huawei skutečně zaznamenal a jak daleko od sebe měření byla. Právě tato "
            + "měření nahradí zástupné prahové hodnoty v grafech.",
    )
    val covSamples = Loc("readings", "件数", "měření")
    val covSpan = Loc("span", "範囲", "rozsah")
    val covCadence = Loc("interval", "間隔", "interval")
    val covP90 = Loc("p90", "p90", "p90")
    val covLongest = Loc("longest gap", "最長の空き", "nejdelší mezera")
    val covDensity = Loc("density", "密度", "hustota")
    val covNothing = Loc("nothing recorded", "記録なし", "nic nezaznamenáno")
    val covNeedMore = Loc(
        "needs at least two readings",
        "二件以上ないと測れません",
        "potřebuje alespoň dvě měření",
    )
    val covDensityNote = Loc(
        "Density is how close the count came to what the observed interval implies — the nearest "
            + "thing to an answer for \"is this device catching what the other one catches\".",
        "密度は、観測した間隔から期待される件数にどれだけ届いたか。"
            + "「この機器はもう一台が拾っているものを拾えているか」に一番近い答え。",
        "Hustota udává, jak blízko se počet přiblížil tomu, co plyne z pozorovaného intervalu — "
            + "nejbližší odpověď na otázku „zachytává toto zařízení to, co zachytává to druhé“.",
    )

    // --- diagnostics card ----------------------------------------------------------------------
    val diagnosticsTitle = Loc("Diagnostics", "診断", "Diagnostika")
    val diagnosticsWhy = Loc(
        "Numbers the device returns whose meaning is not established. Kept rather than dropped, so a "
            + "firmware change shows up in the data instead of vanishing.",
        "機器が返すが、意味の確かめられていない数値。捨てずに残してあるのは、"
            + "ファームが変わったときにデータに現れるようにするため。",
        "Čísla, která zařízení vrací a jejichž význam není ověřen. Uchovávají se místo zahození, "
            + "aby se změna firmwaru v datech projevila, a ne aby zmizela.",
    )
    val rawUnitsWarning = Loc(
        "Not kilocalories and not metres — the conversion is unknown, so these are not presented "
            + "as calories or distance.",
        "キロカロリーでもメートルでもない。換算がまだ分からないので、"
            + "「カロリー」「距離」としては出さない。",
        "Nejsou to kilokalorie ani metry — převod není znám, proto se neuvádějí jako kalorie "
            + "ani vzdálenost.",
    )
    val unknownFields = Loc("Undecoded fields", "未解読のフィールド", "Nedekódovaná pole")
    val unknownFieldRow = Loc("bit 0x%s · %d readings", "ビット 0x%s ・ %d 件", "bit 0x%s · měření: %d")
    val noUnknownFields = Loc("none seen", "検出なし", "žádná nezjištěna")

    // --- charts --------------------------------------------------------------------------------
    val provisional = Loc(
        "provisional — no filter applied",
        "仮設定 — 異常値の除外なし",
        "předběžné — bez filtrování",
    )
    val noData = Loc("no readings yet", "まだ記録がありません", "zatím žádná měření")
    val notImplemented = Loc(
        "HRV and sleep are not read from Huawei yet.",
        "心拍変動と睡眠は、Huawei からまだ読み出していません。",
        "HRV a spánek se z Huawei zatím nenačítají.",
    )

    // --- days ----------------------------------------------------------------------------------
    val daysTitle = Loc("By day", "日ごと", "Po dnech")
    val dayColumnSteps = Loc("steps", "歩数", "kroky")
    val dayColumnHr = Loc("heart rate", "心拍", "tepová frekvence")
    val dayColumnSpo2 = Loc("blood oxygen", "血中酸素", "okysličení krve")

    // --- failures ------------------------------------------------------------------------------
    val notPaired get() = notPairedRaw.named(HealthTaskNames.PAIR)
    private val notPairedRaw = Loc(
        "The watch is not paired with this phone. Run 時計接続（D3）.",
        "このスマホと時計が接続されていません。「時計接続（D3）」を実行してください。",
        "Hodinky nejsou s tímto telefonem spárovány. Spusťte 時計接続（D3）.",
    )
    val syncFailed = Loc("Sync failed: %s", "同期できませんでした: %s", "Synchronizace selhala: %s")

}

/** “No directory chosen yet — run … first”, naming the task as this phone calls it. */
fun noDirectorySaid(lang: com.sysadmindoc.ruledeck.ui.charts.BandLanguage): String =
    HuaweiText.noDirectory[lang].format(
        com.sysadmindoc.ruledeck.core.huawei.HealthTaskNames.shown(com.sysadmindoc.ruledeck.core.huawei.HealthTaskNames.DIRECTORIES),
    )
