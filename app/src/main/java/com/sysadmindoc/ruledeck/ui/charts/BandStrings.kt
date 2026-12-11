package com.sysadmindoc.ruledeck.ui.charts

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 「健康」 in three languages.
 *
 * The window is opened from a task, so the language is a setting in `健康の設定 -- [727][01]` like
 * every other 健康 setting — `%Band_Language`, `en-US`, `ja-JP` or `cs-CZ` (Czech since 2026-12-10).
 *
 * ## Why a pair type rather than Android resources
 *
 * `strings.xml` would tie the display language to the **device** locale, and this has to follow a
 * workspace variable instead: 白い熊 reads these tables in English on a Japanese phone. Resource
 * qualifiers cannot express "this one screen, in the language a task chose".
 *
 * The type also makes a missing translation a **compile error** rather than a silent fallback to
 * another language. There is no shorter constructor and no default, so a string cannot be added
 * without all three languages.
 */
enum class BandLanguage(val tag: String) {
    EN("en-US"),
    JA("ja-JP"),
    CS("cs-CZ"),
    ;

    companion object {
        val DEFAULT = EN

        /**
         * Parse a tag, tolerantly.
         *
         * `en`, `en-US`, `en_us` and `English` all mean English; `cs`, `cs-CZ`, `cz` and `Čeština`
         * mean Czech. An unrecognised value falls back to
         * [DEFAULT] rather than failing: a typo in the settings task must not stop the window opening.
         */
        fun parse(raw: String?): BandLanguage {
            val v = raw?.trim()?.lowercase()?.replace('_', '-').orEmpty()
            return when {
                v.isEmpty() -> DEFAULT
                v.startsWith("ja") || v.startsWith("jp") || v.startsWith("日本") -> JA
                v.startsWith("cs") || v.startsWith("cz") || v.startsWith("če") -> CS
                v.startsWith("en") -> EN
                else -> DEFAULT
            }
        }
    }
}

/** One string in all three languages. All are required — that is the point of the type. */
data class Loc(val en: String, val ja: String, val cs: String) {
    operator fun get(lang: BandLanguage): String = when (lang) {
        BandLanguage.EN -> en
        BandLanguage.JA -> ja
        BandLanguage.CS -> cs
    }
}

/** The language the 「健康」 window is currently displaying in. */
val LocalBandLanguage = staticCompositionLocalOf { BandLanguage.DEFAULT }

/**
 * Every piece of chrome outside the metric table.
 *
 * Metric names, band rungs and info sheets live on their own rows in [MetricSpecs]; this is the
 * furniture around them.
 */
object BandText {
    val lastSync = Loc("Last sync", "最終同期", "Poslední synchronizace")
    val neverSynced = Loc("Not synced yet", "まだ同期していません", "Zatím nesynchronizováno")
    val syncNow = Loc("Sync", "同期", "Synchronizovat")
    val headroom = Loc(
        "%.0f h of headroom (%s is the shallowest)",
        "余裕 %.0f 時間（%s がいちばん浅い）",
        "Rezerva %.0f h (nejmenší má %s)",
    )
    val lostWarning = Loc(
        "⚠ %.1f h of %s was overwritten before it could be read",
        "⚠ %s の %.1f 時間が読む前に上書きされました",
        "⚠ %.1f h dat „%s“ bylo přepsáno dříve, než je šlo přečíst",
    )
    val noData = Loc(
        "No data yet — run a sync.",
        "まだデータがありません。同期してください。",
        "Zatím žádná data — spusťte synchronizaci.",
    )
    // --- the band's own charge, in the sync header ------------------------------------------------
    val bandBattery = Loc("Band", "バンド", "Náramek")
    val bandBatteryUnknown = Loc(
        "Band charge unknown — sync to read it",
        "バンドの残量は未取得 — 同期すると読めます",
        "Nabití náramku neznámé — zjistíte ho synchronizací",
    )
    /** The charge always travels with its age; a bare percentage could be hours old. */
    val bandBatteryFresh = Loc("just now", "たった今", "právě teď")
    val bandBatteryAgeHours = Loc("%.0f h ago", "%.0f 時間前", "před %.0f h")
    val bandBatteryAgeDays = Loc("%.0f d ago", "%.0f 日前", "před %.0f d")
    val noReadings = Loc("No readings", "測定なし", "Žádná měření")
    val guide = Loc("Guide", "目安", "Orientačně")
    val andAbove = Loc("%d and above", "%d 以上", "%d a více")
    val upTo = Loc("up to %d", "〜 %d", "do %d")

    // sync phases
    val phaseStarting = Loc("Starting…", "開始しています…", "Spouštění…")
    val phaseConnecting = Loc("Connecting to the band…", "バンドに接続しています…", "Připojování k náramku…")
    val phaseDevice = Loc("Reading device info…", "端末情報を読んでいます…", "Čtení údajů o zařízení…")
    val phaseReading = Loc("Reading", "読み取り中", "Čtení")
    val phaseDone = Loc("Done", "完了", "Hotovo")
    val seconds = Loc("%ds", "%d秒", "%d s")
    val recordsOf = Loc("%d of %d records", "%d / %d 件", "%d z %d záznamů")

    // spans
    val span1h = Loc("1 h", "1時間", "1 h")
    val span6h = Loc("6 h", "6時間", "6 h")
    val span24h = Loc("24 h", "24時間", "24 h")
    val span3d = Loc("3 d", "3日", "3 d")
    val spanAll = Loc("All", "全部", "Vše")

    // info sheet headings
    val infoWhat = Loc("What this is", "これは何か", "Co to je")
    val infoHow = Loc("How it is measured", "どう測っているか", "Jak se měří")
    val infoRead = Loc("Reading the chart", "グラフの読み方", "Jak číst graf")
    val infoCaveat = Loc("What is not known", "わかっていないこと", "Co není známo")

    // footer
    // ---- 回復 --------------------------------------------------------------------------------
    val recoveryTitle = Loc("Recovery", "回復", "Zotavení")
    // Counts of what the rows' own grades say — a 4 or a 5 — since 2026-10-25, not of the within-person
    // band, which read "Nothing unusual" above a 10-hour night graded a 4 in the same card.
    val recoveryAllUsual = Loc("Nothing graded bad", "悪い評価はなし", "Nic není hodnoceno špatně")
    val recoveryOneOff = Loc("One reading is graded bad", "1つが悪い評価", "Jedna hodnota je hodnocena špatně")
    val recoveryTwoOff = Loc("%d readings are graded bad", "%d つが悪い評価", "Špatně hodnocených hodnot: %d")
    val recoveryCollecting = Loc(
        "Collecting — %d of 5 nights needed before there is anything to compare against",
        "収集中 — 比較できるようになるまで、あと %d／5 夜",
        "Sběr dat — %d z 5 nocí potřebných k tomu, aby bylo s čím srovnávat",
    )
    val recoveryProvisional = Loc(
        "Provisional: %d nights. Compared on absolute differences until 14.",
        "暫定値：%d 夜。14 夜になるまでは差の絶対値で比べている。",
        "Předběžné: %d nocí. Do 14 nocí se srovnává podle absolutních rozdílů.",
    )
    val markerNocturnalHr = Loc("Nocturnal heart rate", "夜間心拍", "Noční tepová frekvence")
    val markerSleep = Loc("Time asleep", "実睡眠", "Doba spánku")
    val markerFelt = Loc("How you woke", "目覚め", "Jak jste se probudili")
    val markerTemperature = Loc("Skin temperature", "皮膚温", "Teplota kůže")
    val markerBedtimeHr = Loc("Going-to-bed heart rate", "就寝時心拍", "Tepová frekvence při ulehnutí")
    val markerRespiration = Loc("Breathing rate", "呼吸数", "Dechová frekvence")
    val markerHrSwing = Loc("Night's HR swing", "夜間心拍の振れ", "Noční rozkmit tepové frekvence")
    val markerBpSystolic = Loc("Blood pressure, systolic", "血圧（収縮期）", "Krevní tlak, systolický")
    val markerBpDiastolic = Loc("Blood pressure, diastolic", "血圧（拡張期）", "Krevní tlak, diastolický")
    val markerRestingHr = Loc("Resting heart rate (watch)", "安静時心拍（時計）", "Klidová tepová frekvence (hodinky)")
    val markerSpo2 = Loc("Blood oxygen, night", "夜間の血中酸素", "Okysličení krve, noc")
    val markerPwv = Loc("Arterial stiffness", "動脈硬化度", "Tuhost tepen")
    val markerSteps = Loc("Steps, the day before", "前日の歩数", "Kroky, předchozí den")
    /** Under the chart: what it is, in as few words as it takes. One series needs no legend. */
    val curveCaption = Loc("Heart rate through the night", "一晩の心拍の推移", "Tepová frekvence během noci")

    // The per-night small multiples on the swing's page (白い熊, 2026-09-26: "a click-through
    // history featuring the graphs for past days, so we can quickly visually compare").
    val nightCurvesTitle = Loc("Each night on its own", "一夜ずつ", "Každá noc zvlášť")
    val nightCurvesNote = Loc(
        "The last %d nights, newest first, all on ONE scale in bpm — so a level carries from one "
            + "chart to the next. The bar on the left scores how far that night's fall came short "
            + "of your usual one, exactly as the report does.",
        "直近 %d 夜、新しい順。目盛りは bpm で全て共通なので、ある高さが次の図でも同じ高さを指す。"
            + "左の帯は、その夜の下がり幅が平常よりどれだけ足りなかったかを、報告と同じ尺度で示す。",
        "Posledních %d nocí, nejnovější první, všechny na JEDNÉ stupnici v tepech/min — stejná výška "
            + "tedy znamená totéž v každém grafu. Pruh vlevo hodnotí, o kolik pokles té noci zaostal "
            + "za vaším obvyklým, přesně jako v hlášení.",
    )
    val nightCurvesDrop = Loc("%d → %d, a fall of %d bpm", "%d → %d、下がり幅 %d bpm", "%d → %d, pokles o %d tepů/min")
    val nightCurvesBed = Loc("bed", "就床", "ulehnutí")
    val nightCurvesWoke = Loc("woke", "起床", "probuzení")

    // The commentary. Facts the chart already shows, said once in words — never an interpretation;
    // see HrCurveShape for why nothing here calls a night good or bad.
    val curveShape = Loc(
        "Lowest %s, %d bpm between its highest and lowest, %s.",
        "最低は%s、最高と最低の差は %d bpm、%s。",
        "Minimum %s, mezi maximem a minimem %d tepů/min, %s.",
    )
    val curveNadirEarly = Loc("early in the night", "夜の早い時間", "na začátku noci")
    val curveNadirMiddle = Loc("around the middle of the night", "夜半ごろ", "kolem půlnoci")
    val curveNadirLate = Loc("late in the night", "夜の遅い時間", "pozdě v noci")
    val curveEndRising = Loc("and climbing again by morning", "朝に向けて再び上がっている", "a k ránu opět stoupá")
    val curveEndLow = Loc(
        "and still near its floor at waking",
        "起床時もまだ底に近い",
        "a při probuzení stále blízko minima",
    )
    val curveEndFalling = Loc("and still falling when you woke", "起床時もまだ下がり続けていた", "a při probuzení stále klesala")
    /** When the curve is too flat for the position of its low point to mean anything. */
    val curvesTitle = Loc("The last few nights, overlaid", "直近数夜の重ね描き", "Posledních několik nocí přes sebe")
    // "below where it started" was wrong: a night can end ABOVE its bed-time level and the flat
    // night of 2026-09-12 does exactly that, so the label contradicted its own chart.
    val curvesNote = Loc(
        "%d nights, each drawn as change from where it started, bed to waking. " +
            "Last night is the bold line.",
        "%d 夜分。各夜を就寝時からの変化として、就寝から起床まで描いている。濃い線が昨夜。",
        "%d nocí, každá vykreslená jako změna od výchozí hodnoty, od ulehnutí do probuzení. " +
            "Poslední noc je tučná čára.",
    )

    // The marker history page, behind every row of the strip.
    val markerNights = Loc("%d nights on record", "記録は %d 夜", "Zaznamenaných nocí: %d")
    val markerEveryNight = Loc("Every night", "すべての夜", "Všechny noci")
    val markerBest = Loc("Your best nights", "最も良かった夜", "Vaše nejlepší noci")
    val markerAllNights = Loc("Night by night", "夜ごとの記録", "Noc po noci")
    val markerChartNote = Loc(
        "The shaded band is your usual range; the dashed line is your baseline. Last night is marked.",
        "帯は平常の範囲、破線は基準値。最後の点が昨夜。",
        "Stínovaný pás je váš obvyklý rozsah, přerušovaná čára vaše výchozí úroveň. Poslední noc je vyznačena.",
    )

    // The curve's descent, against 白い熊's own usual one — the "from where" 白い熊 asked for.
    val curveDescent = Loc(
        "Usually you fall from %s to %s — a drop of %s. Last night: %s to %s, a drop of %s.",
        "普段は %s から %s まで下がる — 下げ幅 %s。昨夜は %s から %s、下げ幅 %s。",
        "Obvykle klesáte z %s na %s — pokles o %s. Poslední noc: z %s na %s, pokles o %s.",
    )
    val curveDescentShallow = Loc(
        "That is %s less than usual.",
        "いつもより %s 浅い。",
        "To je o %s méně než obvykle.",
    )
    val curveDescentDeeper = Loc(
        "That is %s more than usual.",
        "いつもより %s 深い。",
        "To je o %s více než obvykle.",
    )
    /** The best nights' descent, for something to aim the comparison at. */
    val curveBestDescent = Loc(
        "On your three deepest-dropping nights it fell from %s to %s.",
        "下げ幅が最も大きかった三夜では %s から %s まで下がっていた。",
        "Ve třech nocích s největším poklesem klesla z %s na %s.",
    )

    val curveFlat = Loc(
        "Almost flat — only %d bpm between its highest and lowest all night.",
        "ほぼ平坦 — 一晩を通じて最高と最低の差はわずか %d bpm。",
        "Téměř plochá — mezi maximem a minimem za celou noc jen %d tepů/min.",
    )
    /** The consecutive-night HF run. A statement of fact; the caveat follows it. */
    val hrvRun = Loc(
        "Heart-rate variability has run above your usual for %d nights.",
        "心拍変動が平常を上回って %d 夜続いている。",
        "Variabilita srdeční frekvence je nad vaší obvyklou úrovní už %d nocí po sobě.",
    )
    val hrvRunCaveat = Loc(
        "Seen once before in the record — and it caught up with how you felt rather than " +
            "getting there first. Worth watching, not worth acting on.",
        "記録中で一度きりの並び — しかも体感より先ではなく、後から追いついた。" +
            "見ておく価値はあるが、これで動くほどではない。",
        "V záznamu se to objevilo jen jednou — a tehdy to vaše pocity nepředběhlo, ale dohnalo. " +
            "Stojí za sledování, ne za jednání.",
    )
    val bandUnknown = Loc("—", "—", "—")
    val usualRange = Loc("usual %s–%s", "平常 %s〜%s", "obvykle %s–%s")
    val recoveryLateEffort = Loc(
        "You were still moving %d min before you fell asleep — that raises nocturnal heart rate on its own, and it costs nothing once there are 4 h in between.",
        "寝つく %d 分前まで動いていた。それだけで夜間心拍は上がる。間が4時間あれば影響は出ない。",
        "Ještě %d min před usnutím jste byli v pohybu — to samo o sobě zvyšuje noční tepovou frekvenci; "
            + "při odstupu 4 h už to nevadí.",
    )
    val recoveryIllness = Loc(
        "Heart rate up and sleep short together — the pattern that tracks illness. Worth watching, not a diagnosis.",
        "心拍が上がり睡眠が短い — 体調不良と相関するパターン。診断ではないが、注意する価値はある。",
        "Zvýšená tepová frekvence a zároveň krátký spánek — vzorec, který provází nemoc. "
            + "Stojí za sledování, není to diagnóza.",
    )
    // A score is a MORNING thing — made on waking, about the night just ended — so the morning is what
    // it is named by. "Night of" was ambiguous exactly where it mattered: the night of the 15th could
    // be the one that ended that morning or the one that began that evening, and with a bedtime either
    // side of midnight it was silently sometimes one and sometimes the other.
    val recoveryAskToday = Loc(
        "This morning — how did you wake?",
        "今朝の目覚めは？",
        "Dnes ráno — jak jste se probudili?",
    )
    val recoveryAsk = Loc("Morning of %s — how did you wake?", "%s の朝：目覚めは？", "Ráno %s — jak jste se probudili?")
    val recoveryAskDone = Loc("Morning of %s: %s", "%s の朝：%s", "Ráno %s: %s")
    /** The morning, then the night it appraises: 「8月16日（日）の朝 ・ 15→16 の夜」. */
    val morningOfNight = Loc("%s · the night %s", "%s ・ %s の夜", "%s · noc %s")
    // Printed only when the two mornings differ. The card names no morning on its own, so an older
    // night's numbers read as last night's unless something says otherwise — and the rating row below
    // names a DIFFERENT morning, which without this would look like the card contradicting itself.
    val recoveryNightMissing = Loc(
        "The band recorded no night ending %s, so the markers above are the morning of %s.",
        "%s に明けた夜は記録なし。上の指標は %s の朝のもの。",
        "Náramek nezaznamenal žádnou noc končící %s, ukazatele výše proto patří k ránu %s.",
    )
    // Named by meaning, never by step number: the scale flipped on 2026-08-12 and a constant called
    // `feltScale1` holding "Wrecked" would have had to be renamed or, worse, left lying.
    val feltGreat = Loc("Great", "絶好調", "Výborně")
    val feltGood = Loc("Good", "良い", "Dobře")
    val feltNormal = Loc("Normal", "普通", "Normálně")
    val feltBelowPar = Loc("Below par", "いまひとつ", "Nic moc")
    val feltWrecked = Loc("Wrecked", "最悪", "Zničeně")
    val loadTitle = Loc("Load, 7 d vs 28 d", "負荷 7日/28日", "Zátěž, 7 d vs 28 d")
    val loadWeekly = Loc("%d MET-min this week", "今週 %d MET分", "%d MET-min tento týden")
    val loadDetraining = Loc("below your usual", "いつもより少ない", "pod vaší obvyklou úrovní")
    val loadMaintaining = Loc("maintaining", "維持", "udržování")
    val loadProductive = Loc("building", "積み上げ中", "budování")
    val loadOverreaching = Loc("a sharp step up", "急な増加", "prudký nárůst")
    val loadSessions = Loc("%d marked session(s)", "記録した運動 %d 件", "Označená cvičení: %d")
    val loadSessionOpen = Loc(
        "a session is open — mark its end",
        "運動が開始のまま — 終了を記録して",
        "cvičení je otevřené — označte jeho konec",
    )
    val loadFromSessions = Loc("of which %d from sessions", "うち %d は運動から", "z toho %d z cvičení")
    // ---- 運動と回復（記録簿）------------------------------------------------------------------
    val registerTitle = Loc("Training and recovery", "運動と回復", "Trénink a zotavení")
    val registerOpen = Loc("Every night and session", "夜と運動の記録をすべて", "Všechny noci a cvičení")
    val registerOpenCounts = Loc(
        "%d nights on record · %d rated",
        "記録 %d 晩 ・ 評価 %d 件",
        "Zaznamenaných nocí: %d · hodnocených: %d",
    )
    val registerEmpty = Loc(
        "No sessions marked yet. Mark one with 運動記録, and the night that follows it will appear here beside it.",
        "まだ運動が記録されていない。運動記録で記録すれば、その次の夜がここに並んで出る。",
        "Zatím není označené žádné cvičení. Označte ho úlohou 運動記録 a noc, která po něm následuje, "
            + "se zobrazí zde vedle něj.",
    )
    val registerLegend = Loc(
        "Each tile is a morning: how you woke that day, after the day before it — filled in that score's own colour from the scale below, 1 the best and 5 the worst. The date sits in the box top-left, the body weight on the chip along the foot. A yellow date and a thick yellow frame mark today, and mark nothing else.",
        "各タイルは朝 — その日どう目覚めたか、前の日を経て。下の尺度と同じ色で塗る（1 が最良、5 が最悪）。日付は左上の箱に、体重は下の札に。黄色の日付と太い黄色の枠は今日、それ以外の意味はない。",
        "Každá dlaždice je jedno ráno: jak jste se ten den probudili po dni předchozím — vyplněná barvou "
            + "daného hodnocení podle stupnice níže, 1 nejlepší a 5 nejhorší. Datum je v rámečku vlevo "
            + "nahoře, tělesná hmotnost na štítku dole. Žluté datum a silný žlutý rámeček označují dnešek "
            + "a nic jiného.",
    )
    // ---- 過去の夜を評価する ----------------------------------------------------------------------
    //
    // The card can only ever rate LAST night, because that is the only night it is about. Every other
    // night 白い熊 has lived through is on this screen, so this is where a missed one is filled in and
    // a mistaken one corrected. The hint is printed on both cards, in the same words, because the
    // gesture is invisible until someone says it exists.
    val registerRateHint = Loc(
        "Tap any morning — a tile above, or a date in the table — to score it, or to change a score already given.",
        "どの朝でも押せる。上のタイルでも、表の日付でも、押せばその朝の目覚めを付けられる。付け直しも同じ。",
        "Klepněte na kterékoli ráno — dlaždici výše nebo datum v tabulce — a ohodnoťte ho, "
            + "nebo změňte už zadané hodnocení.",
    )
    /** Under the table's rate hint, where its values open their own pages (2026-11-04). */
    val registerCellHint = Loc(
        "Tap a value to open that column’s history; Woke opens the score, the weight that morning’s weighing.",
        "値を押すとその列の推移が開く。目覚めは評価、体重はその朝の体重の入力が開く。",
        "Klepnutím na hodnotu otevřete historii daného sloupce; Probuzení otevře hodnocení, "
            + "hmotnost vážení z toho rána.",
    )
    val rateClearHint = Loc(
        "Tapping the number already chosen removes the score — a morning can always go back to unscored.",
        "すでに選ばれている数字をもう一度押すと取り消す。いつでも未記入に戻せる。",
        "Klepnutím na již zvolené číslo hodnocení odeberete — ráno lze vždy vrátit mezi nehodnocená.",
    )
    val rateLateNote = Loc(
        "A morning filled in late counts exactly like one answered on the day: same store, same baseline, same counting rule.",
        "あとから付けた評価も、その朝に付けたものとまったく同じに扱う。保存先も、比較の基準も、数え方も同じ。",
        "Ráno ohodnocené dodatečně se počítá úplně stejně jako to ohodnocené v daný den: stejné úložiště, "
            + "stejná výchozí úroveň, stejné pravidlo počítání.",
    )
    val rateClose = Loc("Close", "閉じる", "Zavřít")
    // ---- 夜ごとの記録 --------------------------------------------------------------------------
    // The grid can only show a count, and a count is not a reading. These print what is stored.
    val registerNightsTitle = Loc(
        "Every night and every rating — %d lines, %d rated",
        "夜と評価のすべて — %d 行、うち %d 件は評価あり",
        "Všechny noci a všechna hodnocení — řádků: %d, hodnocených: %d",
    )
    val registerNightsNote = Loc(
        "Newest first. 体感 is the number you tapped. Night HR, the low, 実睡眠, HRV and blood oxygen are graded against published ranges — tap the i above for the cut points and their sources. 皮膚温, deep, deep+REM, bed HR, the swing and breathing are graded against your own recent nights, because no absolute band fits them. These are the same grades as everywhere else in 健康. A dash is a value the band never recorded; a row of dashes is a rating with no night beside it.",
        "新しい順。体感は押した数字そのもの。夜間心拍・最低心拍・実睡眠・心拍変動・血中酸素は公表された範囲で採点する — 区切りと出典は上の i を押せば出る。皮膚温・深い睡眠・深＋レム・就床心拍・振れ・呼吸数は自分自身の直近の夜と比べる。当てはまる絶対的な基準がないため。健康のほかの画面と同じ採点である。ダッシュはバンドが記録しなかった値、全部ダッシュの行は夜のない評価。",
        "Nejnovější první. 体感 je číslo, na které jste klepli. Noční TF, minimum, 実睡眠, HRV a okysličení "
            + "krve se hodnotí podle publikovaných rozsahů — hranice a jejich zdroje zobrazíte klepnutím "
            + "na i výše. 皮膚温, hluboký spánek, hluboký+REM, TF při ulehnutí, rozkmit a dýchání se hodnotí "
            + "podle vašich vlastních nedávných nocí, protože na ně žádné absolutní pásmo nesedí. Jde "
            + "o stejné stupně jako všude jinde v 健康. Pomlčka je hodnota, kterou náramek nezaznamenal; "
            + "řádek samých pomlček je hodnocení bez noci.",
    )
    // ---- the reference bands, behind the i ------------------------------------------------------
    //
    // Structured rather than prose (白い熊, 2026-08-12: "make the info texts less a stream of text and
    // more visually structured info"). Each band is a coloured box carrying its step, then the exact
    // cut points that land a night in it, then why that cut point is where it is. The panel draws
    // these; nothing here formats itself.
    val bandsTitle = Loc("The bands, and where they come from", "この区切りと、その出典", "Pásma a jejich původ")

    /** A section of the panel: the metric, and the source line under its ladder. */
    val bandsSleepTitle = Loc("実睡眠 — Time asleep", "実睡眠", "実睡眠 — Doba spánku")
    val bandsHrTitle = Loc("夜間心拍 — Night HR", "夜間心拍", "夜間心拍 — Noční TF")
    val bandsTempTitle = Loc("皮膚温 — Skin temperature", "皮膚温", "皮膚温 — Teplota kůže")
    val bandsFeltTitle = Loc("体感 — How you felt", "体感", "体感 — Jak jste se cítili")

    // --- 実睡眠, rung by rung. The times are the actual cut points in RecoveryReference.
    val bandsSleep1 = Loc("7h00 – 9h00", "7時間00分 〜 9時間00分", "7:00 h – 9:00 h")
    val bandsSleep1Why = Loc(
        "The National Sleep Foundation's recommended window for adults 26–64 (Hirshkowitz 2015), and the only band the AASM's \"7 or more hours on a regular basis\" (Watson 2015) fully endorses.",
        "全米睡眠財団が成人（26〜64歳）に推奨する範囲（Hirshkowitz 2015）。AASM の「日常的に7時間以上」（Watson 2015）を完全に満たすのはこの帯だけ。",
        "Rozmezí doporučené americkou National Sleep Foundation pro dospělé ve věku 26–64 let "
            + "(Hirshkowitz 2015) a jediné pásmo, které plně odpovídá doporučení AASM „pravidelně 7 "
            + "a více hodin“ (Watson 2015).",
    )
    val bandsSleep2 = Loc("9h00 – 10h00", "9時間00分 〜 10時間00分", "9:00 h – 10:00 h")
    val bandsSleep2Why = Loc(
        "\"May be appropriate\" in the NSF categories. Long, but it is the side of the recommendation with no evidence against it — which is why it ranks above 6–7 h rather than level with it.",
        "NSF の区分では「適切な場合もある」。長いが、推奨から外れる側としては不利な証拠がない方。だから 6〜7 時間と同列ではなく、その上に置く。",
        "V kategoriích NSF „může být vhodné“. Dlouhé, ale je to ta strana doporučení, proti které "
            + "nesvědčí žádné důkazy — proto stojí nad 6–7 h, a ne na stejné úrovni.",
    )
    val bandsSleep3 = Loc("6h00 – 7h00", "6時間00分 〜 7時間00分", "6:00 h – 7:00 h")
    val bandsSleep3Why = Loc(
        "The same NSF category as 9–10 h, but below the AASM line. Short and long are NOT symmetric here: falling short of the recommendation is the side with the evidence behind it.",
        "9〜10 時間と同じ NSF 区分だが、AASM の線を下回る。短い側と長い側は対称ではない。推奨に届かない側こそ証拠のある側だから。",
        "Stejná kategorie NSF jako 9–10 h, ale pod hranicí AASM. Krátký a dlouhý spánek tu NEJSOU "
            + "symetrické: za nedosažením doporučení stojí důkazy.",
    )
    val bandsSleep4 = Loc(
        "5h00 – 6h00, or 10h00 – 11h00",
        "5時間00分〜6時間00分、または 10時間00分〜11時間00分",
        "5:00 h – 6:00 h nebo 10:00 h – 11:00 h",
    )
    val bandsSleep4Why = Loc(
        "One hour further out on either side. Outside every category the consensus is willing to call appropriate.",
        "どちらの側にもさらに一時間外。合意が「適切」と呼ぶ区分からは完全に外れている。",
        "O hodinu dál na obou stranách. Mimo všechny kategorie, které konsenzus označuje za vhodné.",
    )
    val bandsSleep5 = Loc("under 5h00, or over 11h00", "5時間00分未満、または 11時間00分超", "pod 5:00 h nebo nad 11:00 h")
    val bandsSleep5Why = Loc(
        "\"Not recommended\" by the NSF at either end.",
        "NSF がどちらの端についても「非推奨」とする範囲。",
        "Na obou koncích podle NSF „nedoporučeno“.",
    )

    // --- 夜間心拍, one step per decade.
    val bandsHr1 = Loc("under 50 bpm", "50 bpm 未満", "pod 50 tepů/min")
    val bandsHr2 = Loc("50 – 59 bpm", "50 〜 59 bpm", "50 – 59 tepů/min")
    val bandsHr3 = Loc("60 – 69 bpm", "60 〜 69 bpm", "60 – 69 tepů/min")
    val bandsHr4 = Loc("70 – 79 bpm", "70 〜 79 bpm", "70 – 79 tepů/min")
    val bandsHr5 = Loc("80 bpm and over", "80 bpm 以上", "80 tepů/min a více")
    val bandsHrWhy = Loc(
        "The resting-heart-rate decades of Jensen 2013 (16-year follow-up), across which mortality rises monotonically — one step per decade, because that is how the risk itself steps. Aune 2017 puts the slope at about 9 % higher all-cause mortality per 10 bpm.",
        "Jensen 2013（16年追跡）の安静時心拍の十年区分。死亡率はこの区切りに沿って単調に上がるので、一区分＝一段階にしてある。Aune 2017 によれば 10 bpm ごとに全死因死亡が約 9 % 増える。",
        "Desítková pásma klidové tepové frekvence podle Jensen 2013 (16leté sledování), napříč nimiž "
            + "úmrtnost monotónně roste — jeden stupeň na desítku, protože právě tak stoupá i samotné "
            + "riziko. Aune 2017 udává sklon zhruba o 9 % vyšší celkové úmrtnosti na každých 10 tepů/min.",
    )
    val bandsHrCaveat = Loc(
        "Worth knowing: those are DAYTIME resting rates, and a sleeping heart rate runs below its owner's daytime resting. Applied to a nocturnal value these bands are generous, not harsh.",
        "注意：これらは「日中の」安静時心拍で、睡眠中の心拍は日中の安静時より低い。夜間の値に当てると、厳しいどころか甘い。",
        "Dobré vědět: jde o DENNÍ klidové hodnoty a tepová frekvence ve spánku je nižší než denní "
            + "klidová frekvence téhož člověka. U noční hodnoty jsou tato pásma tedy shovívavá, ne přísná.",
    )

    // --- the two that are not graded against anybody else.
    val bandsTempNoBand = Loc("no reference band, deliberately", "基準帯は意図的に置かない", "záměrně bez referenčního pásma")
    val bandsTempWhy = Loc(
        "The wrist sensor correlates with the room at r = 0.961 (Sato 2024) and the ambient term is several times the physiological one, so an absolute threshold would be grading your bedroom. This column stays a comparison against your own nights — 3 is inside your usual range, 4 and 5 above it, 2 and 1 below it. Only a warmer night is ever treated as a sign: a cool night is coloured, never counted.",
        "手首のセンサーは室温と r = 0.961 で相関し（Sato 2024）、環境の項が生理的な項の数倍ある。絶対値で切れば寝室を採点することになる。この列だけは自分自身の夜との比較のまま。3 は平常の範囲内、4 と 5 はその上、2 と 1 はその下。兆しとして扱うのは暖かい夜だけで、涼しい夜は色を付けるが数えない。",
        "Senzor na zápěstí koreluje s teplotou místnosti s r = 0,961 (Sato 2024) a vliv okolí je "
            + "několikanásobně větší než fyziologický, takže absolutní práh by hodnotil vaši ložnici. "
            + "Tento sloupec zůstává srovnáním s vašimi vlastními nocemi — 3 je v obvyklém rozsahu, "
            + "4 a 5 nad ním, 2 a 1 pod ním. Za signál se považuje jen teplejší noc: chladnější noc "
            + "se obarví, ale nikdy nezapočítá.",
    )
    val bandsFeltWhy = Loc(
        "The number you tapped. Nothing to convert, and nothing to compare it against — it is already the scale.",
        "押した数字そのもの。変換するものも、比べる相手もない。これ自体が尺度だから。",
        "Číslo, na které jste klepli. Není co převádět ani s čím srovnávat — samo už je stupnicí.",
    )
    val bandsRingNote = Loc(
        "These are the grades everywhere in 健康: the deviation strip, the 回復 card and the health index "
            + "colour and word the same number the same way. Where \"usual …\" is printed beside a "
            + "reading, that is your own recent range — a fact about your nights, not the grade.",
        "これが健康のどこでも同じ採点である。平常との差、回復のカード、健康指数は、同じ数字を同じ色と言葉で"
            + "示す。読み値の横の「平常 …」は自分の直近の範囲で、夜についての事実であって採点ではない。",
        "Tyto stupně platí v 健康 všude: pás odchylek, karta 回復 i index zdraví vyjadřují stejné číslo "
            + "stejnou barvou a stejným slovem. Kde je vedle hodnoty uvedeno „obvykle …“, jde o váš "
            + "vlastní nedávný rozsah — fakt o vašich nocích, ne stupeň.",
    )
    // Column headings, printed once. The values under them keep their own colour. Prefixed because
    // the day-table further down already owns the bare col* names for a different set of columns.
    // --- the ⓘ panel's entries for the graded columns (five from 2026-09-03, eight from 09-26) --
    val bandsLowTitle = Loc("Lowest HR", "最低心拍", "Nejnižší TF")
    val bandsLowWhy = Loc(
        "The lowest per-minute rate recorded between falling asleep and waking — the floor of the "
            + "night, where Night HR is its level over four hours after onset. Two questions, two "
            + "numbers.",
        "寝入ってから起きるまでに記録された毎分の最低値 — 夜の底であり、夜間心拍は寝入って四時間の水準である。"
            + "問いが二つ、数字も二つ。",
        "Nejnižší minutová hodnota zaznamenaná mezi usnutím a probuzením — dno noci, zatímco noční TF "
            + "je její úroveň během čtyř hodin po usnutí. Dvě otázky, dvě čísla.",
    )
    val bandsLowCaveat = Loc(
        "It rides the SAME published decades as Night HR, deliberately unshifted — inventing a "
            + "\"sleeping floor\" ladder by subtracting a few beats would be a scale nobody measured. "
            + "So a blue low is a WEAKER claim than a blue Night HR: a floor necessarily sits below "
            + "a level, and the two columns are not to be read as agreeing or disagreeing.",
        "夜間心拍と同じ公表された十年区分に乗せてある。数拍引いた「睡眠時の底」の尺度を作れば、誰も測っていない"
            + "物差しになるからである。よって青の最低心拍は青の夜間心拍より弱い主張である。底は必ず水準の下にあり、"
            + "二つの欄は一致・不一致として読むものではない。",
        "Používá STEJNÁ publikovaná desítková pásma jako noční TF, záměrně neposunutá — vymyslet "
            + "stupnici „spánkového dna“ odečtením několika tepů by znamenalo stupnici, kterou nikdo "
            + "nezměřil. Modré minimum je proto SLABŠÍ tvrzení než modrá noční TF: dno nutně leží pod "
            + "úrovní a oba sloupce se nemají číst jako shodné či neshodné.",
    )
    val bandsSpo2Title = Loc("SpO₂", "血中酸素", "SpO₂")
    val bandsSpo2Why = Loc(
        "The clinical room-air ranges: 96 % and above is normal, 95 % borderline, 91–93 % low, "
            + "below 91 % hypoxaemia. The median of what the band recorded inside the sleep window.",
        "臨床の室内気の範囲。96 % 以上が正常、95 % が境界、91–93 % が低い、91 % 未満が低酸素。"
            + "睡眠時間帯にバンドが記録した値の中央値である。",
        "Klinické rozsahy při dýchání vzduchu: 96 % a více je normální, 95 % hraniční, 91–93 % "
            + "nízké, pod 91 % hypoxémie. Medián hodnot, které náramek zaznamenal v době spánku.",
    )
    val bandsSpo2Caveat = Loc(
        "A wrist oximeter's error is about TWICE the day–night swing it is measuring, which is why "
            + "blood oxygen is excluded from the recovery count and always will be. The colour says "
            + "where the READING sits on the clinical ladder — not how sure anyone should be that the "
            + "reading is the truth.",
        "手首の酸素計の誤差は、測っている昼夜差のおよそ二倍ある。血中酸素が回復の数え上げから外されている理由で"
            + "あり、今後も外れ続ける。色が言うのは読み値が臨床の尺度のどこに乗るかであって、その読み値が真実だと"
            + "どれだけ確信してよいかではない。",
        "Chyba oxymetru na zápěstí je zhruba DVOJNÁSOBKEM rozdílu mezi dnem a nocí, který měří — "
            + "proto je okysličení krve z počítání zotavení vyloučeno a vždy bude. Barva říká, kde na "
            + "klinické stupnici leží NAMĚŘENÁ HODNOTA — ne jak jistě lze věřit, že je pravdivá.",
    )
    val bandsWithinTitle = Loc(
        "Deep · Deep+REM · Bed HR · HR swing · Breaths",
        "深い・深＋レム・就床心拍・心拍の振れ・呼吸数",
        "Hluboký · Hluboký+REM · TF při ulehnutí · Rozkmit TF · Dechy",
    )
    val bandsWithinWhy = Loc(
        "These are banded against YOUR OWN preceding nights, not against a population range, "
            + "because no published ladder fits them. This band's \"deep\" is not polysomnography's "
            + "N3 — these nights run 30–40 % of sleep where the literature is 13–23 % — so an absolute "
            + "ladder would score every night ever recorded as extreme. No published ladder exists for "
            + "a wrist band's bedtime rate, for the spread of a binned night curve, or for an estimated "
            + "respiratory rate either. 3 is inside your usual range, 4 and 5 outside it on the worse "
            + "side, 2 and 1 on the better side.",
        "これらは公表された範囲ではなく、自分自身の直前の夜に対して段を付けてある。当てはまる公表尺度が無いから"
            + "である。このバンドの「深い」は睡眠ポリグラフの N3 ではない — ここでの夜は睡眠の 30〜40 % を占め、"
            + "文献は 13〜23 % である — ので、絶対尺度に掛ければ記録した全ての夜が極端と出る。手首のバンドの"
            + "就床時心拍にも、区分けした夜の曲線の振れ幅にも、推定呼吸数にも、当てはまる公表尺度は無い。"
            + "3 は平常の範囲内、4 と 5 は悪い側の外、2 と 1 は良い側の外。",
        "Tyto hodnoty se zařazují do pásem podle VAŠICH VLASTNÍCH předchozích nocí, ne podle rozsahu "
            + "v populaci, protože žádná publikovaná stupnice na ně nesedí. „Hluboký“ spánek tohoto "
            + "náramku není N3 z polysomnografie — tyto noci ho mají 30–40 % spánku, kdežto literatura "
            + "uvádí 13–23 % — takže absolutní stupnice by každou zaznamenanou noc označila za extrémní. "
            + "Publikovaná stupnice neexistuje ani pro TF při ulehnutí měřenou náramkem, ani pro rozptyl "
            + "noční křivky rozdělené do intervalů, ani pro odhadovanou dechovou frekvenci. 3 je "
            + "v obvyklém rozsahu, 4 a 5 mimo něj na horší straně, 2 a 1 na lepší.",
    )
    val bandsBpTitle = Loc("Blood pressure (morning)", "血圧（朝）", "Krevní tlak (ráno)")
    val bandsBpWhy = Loc(
        "The first cuff reading of the morning after the night, graded on the ESH 2018 office "
            + "categories. The worse of the two pressures decides: 118/86 is a 3.",
        "夜明けの最初の測定値を ESH 2018 の診察室血圧の区分で評価する。二つの値のうち悪い方で決まる — "
            + "118/86 は 3。",
        "První měření tlakoměrem s manžetou ráno po noci, hodnocené podle ordinačních kategorií "
            + "ESH 2018. Rozhoduje horší z obou tlaků: 118/86 je 3.",
    )
    val bandsHrvTitle = Loc("HRV (RMSSD)", "心拍変動（RMSSD）", "HRV (RMSSD)")
    val bandsHrvWhy = Loc(
        "On the health index's own edges since 2026-10-25: 45 ms or more is the best end and 15 ms the "
            + "worst, so about 41 ms and above is a 1, 36–40 a 2, 32–35 a 3, 27–31 a 4 and below that a 5. "
            + "It was graded against your own nights, and those run from 20 to 60 ms, so anything from "
            + "20 to 40 read as usual. It is a wide adult range, not an age norm — RMSSD falls with age — "
            + "so read a run of nights rather than one.",
        "2026-10-25 から健康指数と同じ境界で採点する：45 ms 以上が最良、15 ms が最悪で、およそ 41 ms 以上が 1、"
            + "36〜40 が 2、32〜35 が 3、27〜31 が 4、それ未満が 5。以前は自分の夜と比べていたが、その夜が 20〜60 ms "
            + "に散らばるため、20〜40 は何でも平常と出ていた。年齢基準ではなく成人の広い範囲であり（RMSSD は"
            + "年齢と共に下がる）、一晩ではなく数晩の並びで読むこと。",
        "Od 2026-10-25 podle stejných hranic jako index zdraví: 45 ms a více je nejlepší konec a 15 ms "
            + "nejhorší, takže zhruba 41 ms a výše je 1, 36–40 je 2, 32–35 je 3, 27–31 je 4 a méně je 5. "
            + "Dříve se hodnotilo podle vašich vlastních nocí, které se pohybují od 20 do 60 ms, takže "
            + "cokoli mezi 20 a 40 vycházelo jako obvyklé. Jde o široký rozsah pro dospělé, ne o normu "
            + "podle věku — RMSSD s věkem klesá — proto čtěte řadu nocí, ne jednu.",
    )
    val bandsNotCounted = Loc(
        "Every column counts. A 4 or a 5 anywhere in a row is a reading graded bad, and the row's "
            + "count — like the 回復 headline for last night — is how many there are.",
        "どの列も数える。行のどこかの 4 か 5 は悪い評価の読み値であり、行の数 — 昨夜の回復の見出しも同じ — は"
            + "その個数である。",
        "Počítá se každý sloupec. 4 nebo 5 kdekoli v řádku je špatně hodnocená hodnota a počet "
            + "v řádku — stejně jako nadpis 回復 pro poslední noc — udává, kolik jich je.",
    )

    val regColDate = Loc("Date", "日付", "Datum")
    // The FIRST reading column since 2026-10-25, when 白い熊 began taking it every morning: the
    // first cuff reading within the morning window after the night, as "128/82".
    val regColBp = Loc("BP", "血圧", "TK")
    val regColFelt = Loc("Woke", "目覚め", "Probuzení")
    val regColHr = Loc("Night HR", "夜間心拍", "Noční TF")
    val regColSleep = Loc("Asleep", "実睡眠", "Spánek")
    /** Awake after first falling asleep — WASO, the broken-night cell (2026-11-08). */
    val regColWaso = Loc("Awake in night", "夜中の覚醒", "Bdění v noci")
    // Dropped from the night table on 2026-09-03, when the Band 11 Pro measured no temperature, and
    // back as the FIRST column on 2026-10-18 with the Watch D3's skin sensor (白い熊). A skin
    // temperature, so it says so: 体温 would read as a body temperature, which a wrist cannot give.
    val regColTemp = Loc("Skin °C", "皮膚温 ℃", "Kůže °C")
    val regColDeep = Loc("Deep", "深い", "Hluboký")
    val regColDeepRem = Loc("Deep+REM", "深＋レム", "Hluboký+REM")
    val regColLowHr = Loc("Low HR", "最低心拍", "Min. TF")
    val regColHrv = Loc("HRV", "心拍変動", "HRV")
    val regColSpo2 = Loc("SpO₂", "血中酸素", "SpO₂")
    val regColWeight = Loc("Weight", "体重", "Hmotnost")
    /** The night score's column — see [NightScore]. */
    val regColScore = Loc("Score", "点数", "Skóre")
    /** The table's Low HR as a history page of its own (2026-11-03). */
    val markerLowestHr = Loc("Lowest heart rate", "最低心拍", "Nejnižší tepová frekvence")

    // ---- 夜の点数 — the night score (2026-11-03) ------------------------------------------
    val scoreTrendTitle = Loc("Night score", "夜の点数", "Skóre noci")
    val scoreTrendSub = Loc(
        "The last %d nights · the line is the 7-night median.",
        "直近 %d 夜 ・ 線は 7 夜の中央値。",
        "Posledních %d nocí · čára je medián 7 nocí.",
    )
    val scoreLatest = Loc("Last night %s", "昨夜 %s", "Poslední noc %s")
    val sleepHeld = Loc(
        "Last night is not in yet. At the %s sync the watch had not closed the night, and until it " +
            "does it hands over no sleep at all. Sync again once you have been up for about half an hour.",
        "昨夜の記録はまだ届いていません。%s の同期の時点で時計が夜を閉じておらず、閉じるまで睡眠は一切渡されません。" +
            "起きてから30分ほど後にもう一度同期してください。",
        "Poslední noc zatím nedorazila. Při synchronizaci v %s hodinky noc ještě neuzavřely, a dokud " +
            "to neudělají, nepředají žádný spánek. Synchronizujte znovu asi půl hodiny po vstávání.",
    )
    val scoreWeightsOpen = Loc("Score weights", "点数の重み", "Váhy skóre")
    val scorePartialMark = Loc(
        "* partial — some cells were empty; the score is over the rest. ! a broken night, or one held " +
            "down by illness signs. Tap a score for its parts and the reason.",
        "* 一部 — 空の欄があり、残りで計算。! 途切れた夜、または体調不良の兆しで抑えた夜。点数を押すと内訳と理由。",
        "* částečné — některá pole byla prázdná, skóre je ze zbytku. ! přerušovaná noc nebo noc " +
            "stlačená známkami nemoci. Klepnutím na skóre zobrazíte jeho složení a důvod.",
    )
    val scorePartialWhich = Loc(
        "* Partial: no reading for %s — the score is over the other cells.",
        "* 一部: %s の値が無い — 残りの欄で計算。",
        "* Částečné: chybí hodnota pro %s — skóre je z ostatních polí.",
    )
    val scoreCappedWhy = Loc(
        "! Held down by illness signs (%s): a night with these is no better than 4, below par — at most %d.",
        "! 体調不良の兆し（%s）で抑えた: これがある夜は 4（不調）より良くならない — 最高 %d。",
        "! Stlačeno známkami nemoci (%s): noc s nimi není lepší než 4, nic moc — nejvýše %d.",
    )
    val scoreBrokenWhy = Loc(
        "! Broken night: %s awake after first falling asleep%s.",
        "! 途切れた夜: 入眠後 %s 覚醒%s。",
        "! Přerušovaná noc: %s bdění po prvním usnutí%s.",
    )
    val scoreBrokenUp = Loc(", the longest spell up %s–%s", "、最も長く起きていたのは %s〜%s", ", nejdelší bdění %s–%s")
    val scoreCatchUp = Loc(
        " %s of catch-up sleep after it counts in the total, not in the time-asleep grade.",
        " その後の寝足し %s は合計に入るが、睡眠時間の評価には入らない。",
        " %s doháněného spánku poté se počítá do celku, ne do hodnocení doby spánku.",
    )
    val scoreBreakdownTitle = Loc("Night score — %s", "夜の点数 — %s", "Skóre noci — %s")
    val scoreBreakdownNone = Loc(
        "Too few cells were measured for a score: %d %% of the weight, %d %% needed.",
        "点数を出すには測定が足りません：重みの %d %%、必要なのは %d %%。",
        "Pro skóre bylo změřeno příliš málo polí: %d %% váhy, potřeba je %d %%.",
    )
    val scoreBreakdownHow = Loc(
        "Each cell's step is worth points — 1 = 100, 2 = 75, 3 = 50, 4 = 25, 5 = 0 — and the score is their weighted mean. Empty cells are left out and the rest renormalised.",
        "各欄の段階を点に — 1 = 100、2 = 75、3 = 50、4 = 25、5 = 0 — その加重平均が点数。空の欄は除き、残りで正規化。",
        "Stupeň každého pole má hodnotu v bodech — 1 = 100, 2 = 75, 3 = 50, 4 = 25, 5 = 0 — a skóre "
            + "je jejich vážený průměr. Prázdná pole se vynechají a zbytek se přenormuje.",
    )
    val scoreMissing = Loc("not measured", "測定なし", "neměřeno")
    val scoreAdds = Loc("%s × %d %% = %.1f", "%s × %d %% = %.1f", "%s × %d %% = %.1f")
    val scoreClose = Loc("Close", "閉じる", "Zavřít")
    val scoreWeightsTitle = Loc("Night score weights", "夜の点数の重み", "Váhy skóre noci")
    val scoreWeightsIntro = Loc(
        "The score is a summary you tune, not a verdict. No weighted readiness score has been validated anywhere; the count of markers outside usual (≥ 2 of 3) stays the alarm on the 回復 card. How you woke is not a component — it is what the score is checked against below.",
        "点数は調整する要約で、判定ではありません。重み付きの回復スコアで検証済みのものはどこにもなく、警報は回復カードの「平常外の指標の数（3 つ中 2 つ以上）」のまま。目覚めは成分ではなく、下で点数を照らし合わせる相手です。",
        "Skóre je souhrn, který si ladíte, ne verdikt. Žádné vážené skóre připravenosti nebylo nikde "
            + "ověřeno; poplachem na kartě 回復 zůstává počet ukazatelů mimo obvyklý rozsah (≥ 2 ze 3). "
            + "Jak jste se probudili, není součástí skóre — je to to, s čím se skóre níže porovnává.",
    )
    val scoreFit = Loc(
        "Against how you woke: ρ = %.2f (95 %% %.2f – %.2f), %d nights.",
        "目覚めとの相関：ρ = %.2f（95 %% %.2f〜%.2f）、%d 夜。",
        "Proti probuzení: ρ = %.2f (95 %% %.2f – %.2f), nocí: %d.",
    )
    val scoreFitNone = Loc(
        "Against how you woke: needs %d rated, scored nights.",
        "目覚めとの相関：評価済みで点数のある夜が %d 必要。",
        "Proti probuzení: potřeba %d hodnocených nocí se skóre.",
    )
    val scoreFitHelp = Loc(
        "ρ is Spearman's rank correlation: 1 would mean every better-scored night was one you woke better from, 0 no relation. It moves live with the sliders.",
        "ρ はスピアマンの順位相関：1 なら点数の高い夜ほど必ずよく目覚めた、0 なら無関係。スライダーと連動。",
        "ρ je Spearmanův koeficient pořadové korelace: 1 by znamenalo, že po každé lépe hodnocené noci "
            + "jste se probudili lépe, 0 žádný vztah. Mění se živě s posuvníky.",
    )
    val scorePartFit = Loc("alone vs woke ρ %.2f (%d)", "単独で目覚めと ρ %.2f（%d）", "samo vs probuzení ρ %.2f (%d)")
    val scoreWeightShare = Loc("weight %d → %d %%", "重み %d → %d %%", "váha %d → %d %%")
    val scoreDefaultIs = Loc("default %d", "既定 %d", "výchozí %d")
    val scoreGraph = Loc("Graph", "グラフ", "Graf")
    val scoreDefaults = Loc("Back to defaults", "既定に戻す", "Obnovit výchozí")
    val scoreSuggest = Loc("Suggest from my ratings", "自分の評価から提案", "Navrhnout podle mých hodnocení")
    val scoreSuggestNone = Loc(
        "No suggestion yet: no cell correlates positively with your ratings over enough nights.",
        "提案なし：十分な夜数で評価と正に相関する欄がありません。",
        "Zatím žádný návrh: žádné pole nekoreluje kladně s vašimi hodnoceními v dostatečném počtu nocí.",
    )
    val scoreSuggestTitle = Loc("Proposed weights", "提案された重み", "Navržené váhy")
    val scoreSuggestBody = Loc(
        "Half the defaults, half each cell's own correlation with how you woke — shrunk toward the defaults on purpose, because %d nights against 13 weights would otherwise fit the noise. With these the score would track your ratings at ρ = %s (now %s).",
        "既定の半分と、各欄の目覚めとの相関の半分。%d 夜で 13 の重みを自由に当てはめると雑音に合わせてしまうので、意図的に既定へ寄せています。これで点数と評価の相関は ρ = %s（現在 %s）。",
        "Napůl výchozí hodnoty, napůl vlastní korelace každého pole s tím, jak jste se probudili — záměrně "
            + "přitaženo k výchozím hodnotám, protože %d nocí na 13 vah by jinak vedlo k proložení šumu. "
            + "S nimi by skóre sledovalo vaše hodnocení s ρ = %s (nyní %s).",
    )
    val scoreApply = Loc("Apply", "適用", "Použít")
    val scoreCancel = Loc("Cancel", "キャンセル", "Zrušit")
    val scoreNoGraph = Loc("no page of its own yet", "専用ページはまだなし", "zatím bez vlastní stránky")
    val scoreOnCard = Loc("Night score", "夜の点数", "Skóre noci")

    // Added 2026-09-26: 白い熊, on the table — "it lacks the going-to-bed-hr, hr-through-the-night:
    // it must have all the metrics, so it's more descriptive." Every quantity the strip and the
    // 回復 card show is now a column, so the register is the whole night rather than most of it.
    // Temperature stays out, and stays out for the reason above: this band has no sensor for it.
    val regColBedHr = Loc("Bed HR", "就床心拍", "TF ulehnutí")
    val regColSwing = Loc("HR swing", "心拍の振れ", "Rozkmit TF")
    val regColResp = Loc("Breaths", "呼吸数", "Dechy")
    /** The SHAPE, not a number — the only column that draws rather than prints. */
    val regColCurve = Loc("Night curve", "夜の曲線", "Noční křivka")

    /**
     * The night table's headings, in the order the columns are drawn.
     *
     * A list rather than a dozen call sites, because the header row and the value row have to stay
     * the same length and the same order, and two hand-maintained sequences drift the first time one
     * is edited.
     *
     * **The order follows the night, not the sensor.** Going to bed, through the night, waking:
     * bed HR and the swing sit beside the nocturnal rate they belong with, breathing beside the
     * other whole-night quantities. Reading left to right is reading the night in order.
     *
     * **Every label is short on purpose.** The columns share ONE width and each heading gets ONE
     * line (白い熊, 2026-09-03), so `How you woke` became `Woke`, `Lowest HR` became `Low HR`, and
     * `HRV (RMSSD)` became `HRV` — RMSSD is named in the ⓘ panel, which is where a unit belongs when
     * the column cannot spell it.
     */
    val registerColumns = listOf(
        regColDate, regColScore, regColBp, regColTemp, regColFelt, regColHr, regColBedHr, regColSwing, regColCurve, regColSleep,
        regColWaso, regColDeep, regColDeepRem, regColLowHr, regColHrv, regColResp, regColSpo2, regColWeight,
    )
    // ---- 変化 — the deviation strip (2026-09-12) -------------------------------------------
    //
    // Added after an episode that every counted marker and both published flags walked past while
    // it was plainly legible in the numbers. The strip prints numbers rather than verdicts, which is
    // the file header's own conclusion: an explicit numeric range cost almost nothing in trust
    // across five experiments where a verbal hedge cost a lot.
    val deviationTitle = Loc("Against your own normal", "平常との差", "Proti vašemu normálu")
    val deviationSubtitle = Loc(
        "Last night beside the median of the %d before it.",
        "昨夜と、その前 %d 夜の中央値との比較。",
        "Poslední noc vedle mediánu %d nocí před ní.",
    )
    val deviationBaseline = Loc("usual %s", "平常 %s", "obvykle %s")
    /** Under the skin-temperature bars: the yellow of the first nights is not the legend's 1. */
    val markerTempCollectingNote = Loc(
        "Yellow bars with no grade behind them are the first nights, before there was a baseline to "
            + "compare against — as in the night table. They are not “well below usual”.",
        "最初の夜の黄色い棒は、比べる平常がまだ無かった夜で、夜の表と同じ。「平常よりかなり低い」ではない。",
        "Žluté sloupce bez stupně jsou první noci, kdy ještě nebyla výchozí úroveň ke srovnání — "
            + "stejně jako v tabulce nocí. Neznamenají „hodně pod obvyklou úrovní“.",
    )
    /** Skin temperature's first nights, when there is a value and no baseline yet. */
    val tempCollecting = Loc(
        "no baseline yet — night %d of %d",
        "平常はまだ — %d / %d 夜目",
        "zatím bez výchozí úrovně — noc %d z %d",
    )
    val deviationNoBaseline = Loc(
        "Not enough nights yet to say what your normal is.",
        "平常を言うにはまだ夜が足りない。",
        "Zatím není dost nocí, aby šlo říct, co je u vás normální.",
    )
    /** The header of the flag, when the conjunction fires. Deliberately a question, not a verdict. */
    val sicknessTitle = Loc("A long night after a quiet evening", "静かな夜からの長い睡眠", "Dlouhá noc po klidném večeru")
    val sicknessBody = Loc(
        "You slept %s longer than usual and went to bed %s below your usual level. " +
            "Those two together are worth noticing — this is the shape fatigue and an oncoming " +
            "illness both take, and nothing here can tell them apart.",
        "いつもより %s 長く眠り、就寝時の心拍は平常より %s 低かった。" +
            "この二つが重なるのは見ておく価値がある — 疲労も病気の始まりも同じ形をとるので、" +
            "ここではどちらとも言えない。",
        "Spali jste o %s déle než obvykle a tepovou frekvenci při ulehnutí jste měli o %s nižší. " +
            "Obojí dohromady stojí za povšimnutí — takto se projevuje únava i začínající nemoc " +
            "a nic zde je nedokáže rozlišit.",
    )
    /** Said once, where the flag is drawn: this one has never been checked against a real illness. */
    val sicknessUnproven = Loc(
        "Physiology, not a validation study — no published threshold exists for this pair.",
        "検証研究ではなく生理学に基づく — この組み合わせに公表された閾値はない。",
        "Fyziologie, ne validační studie — pro tuto dvojici neexistuje žádný publikovaný práh.",
    )
    val respirationNone = Loc(
        "No breathing rate: the band records the intervals it is derived from only some nights.",
        "呼吸数なし：導出元の拍間隔をバンドが記録しない夜がある。",
        "Bez dechové frekvence: intervaly, ze kterých se odvozuje, náramek zaznamenává jen některé noci.",
    )

    val registerNightsEmpty = Loc(
        "No nights recorded yet. A sleep session has to sync from the band before anything appears here.",
        "まだ夜の記録がない。バンドから睡眠が同期されるまでここには何も出ない。",
        "Zatím nejsou zaznamenány žádné noci. Než se tu něco objeví, musí se z náramku synchronizovat spánek.",
    )
    /** The same note before there is a baseline to quote a threshold from. */
    val registerNightsNotePlain = Loc(
        "Newest first. 体感 is the number you tapped. Heart rate, the low, sleep, HRV and blood oxygen are graded on published ranges; the other measured columns against your own recent nights — 3 inside your usual range, 4 and 5 outside it on the worse side, 2 and 1 on the better. These are the same grades as everywhere else in 健康. A dash is a value the band never recorded; a row of dashes is a rating with no night beside it. Grey means there is no baseline yet to judge against.",
        "新しい順。体感はあなたが押した数字そのもの。心拍・最低心拍・睡眠・心拍変動・血中酸素は公表された範囲で採点し、ほかの測定値は自分自身の直近の夜と比べる：3 は平常の範囲内、4 と 5 は悪い側の外、2 と 1 は良い側の外。健康のほかの画面と同じ採点である。ダッシュはバンドが記録しなかった値、全部ダッシュの行は夜のない評価。灰色はまだ比べる基準がない値。",
        "Nejnovější první. 体感 je číslo, na které jste klepli. Tepová frekvence, minimum, spánek, HRV "
            + "a okysličení krve se hodnotí podle publikovaných rozsahů, ostatní měřené sloupce podle "
            + "vašich vlastních nedávných nocí — 3 v obvyklém rozsahu, 4 a 5 mimo něj na horší straně, "
            + "2 a 1 na lepší. Jde o stejné stupně jako všude jinde v 健康. Pomlčka je hodnota, kterou "
            + "náramek nezaznamenal; řádek samých pomlček je hodnocení bez noci. Šedá znamená, že zatím "
            + "chybí výchozí úroveň, podle které by šlo hodnotit.",
    )
    val registerNightUnrated = Loc("not rated", "未評価", "nehodnoceno")
    val registerSession = Loc("%s · %d min · %d MET-min", "%s ・ %d 分 ・ %d MET分", "%s · %d min · %d MET-min")
    val registerPeak = Loc("peak %d bpm", "最高 %d bpm", "maximum %d tepů/min")
    val registerNoNight = Loc(
        "→ no night recorded after it yet",
        "→ その後の夜はまだ記録されていない",
        "→ noc po něm zatím nezaznamenána",
    )
    val registerContrast = Loc(
        "Nocturnal heart rate: %d after a session (%d nights) against %d after none (%d nights)",
        "夜間心拍：運動した日の夜は %d（%d 晩）、しなかった日の夜は %d（%d 晩）",
        "Noční tepová frekvence: %d po cvičení (%d nocí) oproti %d bez cvičení (%d nocí)",
    )
    val registerContrastNote = Loc(
        "A within-person comparison of medians, nothing more. No correlation is computed and none should be read into it.",
        "同一人物内での中央値の比較にすぎない。相関は計算していないし、読み取るべきでもない。",
        "Jen srovnání mediánů u téhož člověka, nic víc. Žádná korelace se nepočítá a žádnou "
            + "do toho nevkládejte.",
    )
    val registerContrastWaiting = Loc(
        "The comparison of nights after a session against nights after none appears once there are %d of each.",
        "運動した夜としなかった夜の比較は、両方が %d 晩たまってから出る。",
        "Srovnání nocí po cvičení s nocemi bez cvičení se zobrazí, jakmile bude od každých %d.",
    )

    // ---- あとから運動を記録 ----------------------------------------------------------------------
    val markSessionTitle = Loc("Mark a past session", "あとから運動を記録", "Označit minulé cvičení")
    val markSessionHint = Loc(
        "Long-press and drag across the chart to mark when you trained. Nothing is recorded until you press the button — adjust the ends first.",
        "グラフを長押ししてなぞり、運動していた時間帯を囲む。ボタンを押すまで何も記録されない。先に端を調整すること。",
        "Podržte graf a přetáhněte přes něj, abyste označili, kdy jste cvičili. Dokud nestisknete "
            + "tlačítko, nic se nezaznamená — nejdřív upravte okraje.",
    )
    val markSessionSpan = Loc("%s → %s · %d min", "%s → %s ・ %d 分", "%s → %s · %d min")
    val markSessionNothing = Loc("Nothing marked yet", "まだ選んでいない", "Zatím nic neoznačeno")
    val markSessionStart = Loc("Start", "開始", "Začátek")
    val markSessionEnd = Loc("End", "終了", "Konec")
    val markSessionSubmit = Loc("Record session", "この区間を記録", "Zaznamenat cvičení")
    val markSessionClear = Loc("Clear", "取消", "Vymazat")
    val markSessionDone = Loc(
        "Recorded. It is in 回復 after the next sync.",
        "記録した。次の同期のあと 回復 に出る。",
        "Zaznamenáno. V 回復 se objeví po příští synchronizaci.",
    )
    val markSessionRejected = Loc(
        "Not recorded — a session must be 5 to 240 minutes.",
        "記録しなかった — 運動は 5〜240 分でなければならない。",
        "Nezaznamenáno — cvičení musí trvat 5 až 240 minut.",
    )

    val sleepScoreTitle = Loc("Sleep score", "睡眠スコア", "Skóre spánku")
    val sleepScoreParts = Loc(
        "duration %d/50 · consistency %d/30 · interruptions %d/20",
        "長さ %d/50 ・ 規則性 %d/30 ・ 中断 %d/20",
        "délka %d/50 · pravidelnost %d/30 · přerušení %d/20",
    )
    val sleepScoreNote = Loc(
        "Apple's published weights, stages deliberately excluded. The point split is theirs; the curve inside each part is ours.",
        "Apple が公表している配点で、睡眠段階は意図的に除外。配点は向こうのもの、各項目の曲線はこちらのもの。",
        "Váhy zveřejněné společností Apple, spánkové fáze záměrně vynechány. Rozdělení bodů je jejich, "
            + "křivka uvnitř každé části naše.",
    )
    val scoreVeryLow = Loc("very low", "とても低い", "velmi nízké")
    val scoreLow = Loc("low", "低い", "nízké")
    val scoreOk = Loc("OK", "まずまず", "ucházející")
    val scoreHigh = Loc("high", "高い", "vysoké")
    val scoreVeryHigh = Loc("very high", "とても高い", "velmi vysoké")
    val onsetDrift = Loc(
        "%d min from your usual bedtime",
        "いつもの就寝時刻から %d 分ずれ",
        "%d min od vaší obvyklé doby ulehnutí",
    )
    val peakCadence = Loc("Peak 30-min cadence", "最も速い30分の歩調", "Nejvyšší 30minutová kadence")
    val peakCadenceNote = Loc(
        "%s · %d steps/min, against a population norm of 71. The one intensity measure that predicts outcomes independently of how much you walked. A day needs 30 minutes of walking in it before this means anything, so early in the morning it shows the last day that had them.",
        "%s ・ 毎分 %d 歩（一般的な目安は 71）。総歩数とは独立に結果を予測できる、数少ない強度の指標。歩いた時間が 30 分たまるまで意味を持たないので、朝のうちは直近のそういう日を出す。",
        "%s · %d kroků/min, populační norma je 71. Jediné měřítko intenzity, které předpovídá zdravotní "
            + "výsledky nezávisle na tom, kolik jste nachodili. Smysl má až po 30 minutách chůze za den, "
            + "takže brzy ráno ukazuje poslední den, který je měl.",
    )
    val sleepAwakeNote = Loc(
        "Time actually asleep. The 睡眠 card below shows the whole session — the difference is the %d min you were awake in it.",
        "実際に眠っていた時間。下の 睡眠 カードは区間全体を出しているので、その差が途中で起きていた %d 分。",
        "Skutečná doba spánku. Karta 睡眠 níže ukazuje celý úsek — rozdíl tvoří %d min, kdy jste "
            + "v něm byli vzhůru.",
    )
    val regimeTravel = Loc(
        "You changed time zone %d day(s) ago. Sleep duration re-converges in about two days but timing takes over two weeks, so the comparisons above are still catching up.",
        "%d 日前に時間帯が変わっている。睡眠時間は二日ほどで戻るが、時刻のずれは二週間以上残る。上の比較はまだ追いついていない。",
        "Před %d d jste změnili časové pásmo. Délka spánku se vrátí zhruba za dva dny, načasování ale "
            + "trvá přes dva týdny, takže srovnání výše to ještě dohánějí.",
    )
    val regimeAltitude = Loc(
        "Blood oxygen has sat %.1f points low for %d nights — the altitude signature. A raised heart rate at altitude is adaptation, not poor recovery.",
        "血中酸素が %.1f ポイント低い状態が %d 晩続いている — 高地の兆候。高地で心拍が上がるのは適応であって、回復不良ではない。",
        "Okysličení krve je o %.1f bodu nižší už %d nocí — typický znak nadmořské výšky. Zvýšená "
            + "tepová frekvence ve výšce je aklimatizace, ne špatné zotavení.",
    )
    val sriTitle = Loc("Sleep regularity", "睡眠の規則性", "Pravidelnost spánku")
    val sriIrregular = Loc("irregular", "不規則", "nepravidelný")
    val sriMiddling = Loc("middling", "ふつう", "průměrný")
    val sriRegular = Loc("regular", "規則的", "pravidelný")
    val sriVeryRegular = Loc("very regular", "とても規則的", "velmi pravidelný")
    val sriNote = Loc(
        "How closely you sleep and wake at the same clock times, 0–100. In 60 977 people this predicted mortality more strongly than how long they slept.",
        "毎日ほぼ同じ時刻に寝て起きているか、0〜100 で。60 977 人の調査では、睡眠時間より強く死亡率を予測した指標。",
        "Nakolik usínáte a probouzíte se ve stejné časy, 0–100. U 60 977 lidí předpovídal tento "
            + "ukazatel úmrtnost silněji než délka spánku.",
    )
    val loadFloorNote = Loc(
        "Walking cadence, plus the heart rate inside sessions you marked. Anything unmarked and stepless — cycling, carrying, lifting — is invisible, and marked strength work still reads about 18 % low because heart rate falls between sets. A floor, not a total.",
        "歩行ケイデンスと、記録した運動の中の心拍から。記録していない歩行なしの活動 — 自転車・荷物運び・筋トレ — は見えない。記録した筋トレでもセット間で心拍が下がるぶん約 18 % 低めに出る。合計ではなく下限。",
        "Kadence chůze a k tomu tepová frekvence v označených cvičeních. Cokoli neoznačeného a bez "
            + "kroků — kolo, nošení, posilování — je neviditelné a i označený silový trénink vychází "
            + "asi o 18 % níž, protože tepová frekvence mezi sériemi klesá. Spodní hranice, ne součet.",
    )

    // scatter legend — which dot is the periodic series and which came with an SpO₂ reading
    val markPeriodic = Loc("periodic", "定期測定", "pravidelné")
    val markCoincident = Loc("with blood oxygen", "血中酸素と同時", "s okysličením krve")

    val samples = Loc("%d samples", "%d 件", "Vzorků: %d")
    val rejected = Loc("%d rejected", "%d 件除外", "Vyřazeno: %d")
    val gaps = Loc("%d gaps", "%d 箇所の欠測", "Mezer: %d")
    val noReadingCount = Loc("%d no-reading", "%d 件未測定", "Bez hodnoty: %d")

    // health index
    val indexTitle = Loc("Health Index", "健康指数", "Index zdraví")
    val indexPartial = Loc("Partial", "一部のみ", "Částečný")
    val indexOutOf = Loc("/ 100 · %s", "/ 100 · %s", "/ 100 · %s")
    val indexWeight = Loc("weight %d%%", "重み %d%%", "váha %d %%")
    val indexMissing = Loc("Not measured — %s", "測定なし — %s", "Neměřeno — %s")
    val indexContribution = Loc(
        "measured %.1f %s → %d points → contributes %.1f",
        "実測 %.1f %s → %d 点 → 寄与 %.1f",
        "naměřeno %.1f %s → %d bodů → příspěvek %.1f",
    )
    val indexContributionText = Loc(
        "measured %s → %d points → contributes %.1f",
        "実測 %s → %d 点 → 寄与 %.1f",
        "naměřeno %s → %d bodů → příspěvek %.1f",
    )
    val indexTargets = Loc("What to aim for", "何を目指すか", "K čemu směřovat")
    val indexHowRead = Loc("How to read it", "この数字の読み方", "Jak to číst")
    val indexPartialNote = Loc(
        "The components with no data (%s) are not counted as zero; the index is computed from the " +
            "ones that were measured.",
        "測れていない項目（%s）は 0 点として数えず、測れた項目だけで計算しています。",
        "Části bez dat (%s) se nepočítají jako nula; index se počítá z těch, které byly " +
            "změřeny.",
    )

    // blood pressure
    val bloodPressure = Loc("Blood Pressure", "血圧", "Krevní tlak")
    val systolic = Loc("Systolic", "収縮期", "Systolický")
    val diastolic = Loc("Diastolic", "拡張期", "Diastolický")
    val bpRanges = Loc("Systolic %s · Diastolic %s", "収縮期 %s ／ 拡張期 %s", "Systolický %s · Diastolický %s")

    // sleep
    val sleep = Loc("Sleep", "睡眠", "Spánek")
    val sleepDuration = Loc("%dh %02dm", "%d時間%d分", "%d h %02d min")
    val sleepStageHeader = Loc("Stage", "段階", "Fáze")
    val sleepMinutesHeader = Loc("Minutes", "分", "Minuty")
    val sleepShareHeader = Loc("Share", "割合", "Podíl")
    val sleepTotalRow = Loc("Total", "合計", "Celkem")
    val sleepBreakdown = Loc(
        "Deep %dm · Light %dm · REM %dm · Awake %dm",
        "深い %d分 ／ 浅い %d分 ／ REM %d分 ／ 覚醒 %d分",
        "Hluboký %d min · Lehký %d min · REM %d min · Bdění %d min",
    )
    val noSleepRecord = Loc("No record", "記録なし", "Žádný záznam")
    val awakeAtCrosshair = Loc("not asleep then", "その時は寝ていない", "v tu dobu bez spánku")
    val crosshairHint = Loc(
        "Tap the chart to read a moment; tap it again to clear.",
        "グラフをタップするとその時点の値。もう一度タップで解除。",
        "Klepnutím na graf zobrazíte hodnotu v daném okamžiku; dalším klepnutím ji skryjete.",
    )
    val nothingHere = Loc("no reading there", "その時点の測定なし", "zde žádné měření")
    // --- a long-press-dragged stretch of time, and what it adds up to -----------------------------
    val spanHint = Loc(
        "Long-press and drag across the chart to total a stretch.",
        "長押しして横になぞると、その区間を合計します。",
        "Podržte graf a přetáhněte přes něj, chcete-li sečíst úsek.",
    )
    val spanTotal = Loc("total", "合計", "součet")
    val spanMean = Loc("mean", "平均", "průměr")
    val spanEmpty = Loc("nothing measured in that stretch", "その区間の測定なし", "v tomto úseku nic nenaměřeno")
    val spanSamples = Loc("%d samples", "%d 件", "Vzorků: %d")
    // --- the day-by-day history under each full-screen chart ------------------------------------
    val history = Loc("Day by day", "日ごとの記録", "Den po dni")
    val historyNote = Loc(
        "Every calendar day the archive holds, newest first. The sample count is part of the reading: a median built from four readings is not the same claim as one built from four hundred.",
        "書庫にある日をすべて、新しい順に。測定数も読みの一部です — 四回の中央値と四百回の中央値は同じ主張ではありません。",
        "Všechny kalendářní dny v archivu, nejnovější první. Počet vzorků je součástí údaje: medián "
            + "ze čtyř měření netvrdí totéž co medián ze čtyř set.",
    )
    val nightsNote = Loc(
        "Every night the band recorded, newest first, with when it began and ended as well as how long it lasted.",
        "バンドが記録した夜をすべて、新しい順に。長さだけでなく、いつ始まりいつ終わったかも。",
        "Všechny noci, které náramek zaznamenal, nejnovější první — kdy začaly a skončily i jak "
            + "dlouho trvaly.",
    )
    val colDate = Loc("Date", "日付", "Datum")
    val colRange = Loc("Low–high", "最小〜最大", "Min.–max.")
    val colMedian = Loc("Median", "中央値", "Medián")
    val colTotal = Loc("Total", "合計", "Celkem")
    val colSamples = Loc("n", "測定数", "n")
    val colWhen = Loc("From → to", "就寝〜起床", "Od → do")
    val colDuration = Loc("Slept", "睡眠", "Spánek")
    val noHistory = Loc("Nothing recorded yet.", "まだ記録がありません。", "Zatím nic nezaznamenáno.")

    // daily summary table
    val byDay = Loc("Day by day", "日ごと", "Den po dni")
    val byDayNote = Loc(
        "One row per calendar day. A night counts toward the day it started on. Resting heart rate " +
            "and blood oxygen are 5th percentiles; a dash means that day had nothing to measure.",
        "一日ごとに一行。夜は、寝はじめた日のぶんとして数えます。安静時心拍と血中酸素は" +
            "第5パーセンタイル。ダッシュはその日に測れたものがなかったという意味です。",
        "Jeden řádek na kalendářní den. Noc se počítá ke dni, kdy začala. Klidová tepová frekvence " +
            "a okysličení krve jsou 5. percentily; pomlčka znamená, že ten den nebylo co měřit.",
    )
    val colDay = Loc("Day", "日", "Den")
    val colIndex = Loc("Index", "指数", "Index")
    val colResting = Loc("Rest HR", "安静心拍", "Klid. TF")
    val colSleep = Loc("Sleep", "睡眠", "Spánek")
    val colSteps = Loc("Steps", "歩数", "Kroky")
    val colSpo2 = Loc("SpO₂", "血中酸素", "SpO₂")
    val deepRemShort = Loc("deep %d · REM %d", "深 %d ／ REM %d", "hluboký %d · REM %d")

    /** Shown on a card whose numbers do not behave like measurements. Tap for the evidence. */
    val notAMeasurement = Loc("not a measurement", "測定値ではない", "nejde o měření")

    /**
     * BLE stream keys, in words.
     *
     * The headroom line and the loss warning name whichever stream is closest to overflowing, and
     * until now they printed the raw protocol key. `hrv` sitting next to a card that is no longer
     * called HRV read as a contradiction, so the streams are named for what a reader would lose.
     *
     * The `hrv` stream is the 0x56 record — six fields, of which only the band state index is still
     * drawn — so it is named for that rather than for the vendor's label.
     */
    private val streamNames: Map<String, Loc> = mapOf(
        "hr" to Loc("heart rate", "心拍", "tepová frekvence"),
        "hrv" to Loc("band state", "バンド状態", "stav náramku"),
        "spo2" to Loc("blood oxygen", "血中酸素", "okysličení krve"),
        "temp" to Loc("body temperature", "体温", "tělesná teplota"),
        "detail" to Loc("steps", "歩数", "kroky"),
        "sleep" to Loc("sleep", "睡眠", "spánek"),
        "daily" to Loc("daily totals", "日次合計", "denní součty"),
    )

    /** Unknown keys pass through unchanged — a firmware update lighting up a new stream should be
     *  visible as itself rather than silently renamed to something wrong. */
    fun stream(key: String, lang: BandLanguage): String = streamNames[key]?.get(lang) ?: key

    fun streams(keys: List<String>, lang: BandLanguage): String =
        keys.joinToString(if (lang == BandLanguage.JA) "・" else ", ") { stream(it, lang) }

    // band state index — the two record types
    val readOk = Loc("read succeeded", "測定成功", "měření úspěšné")
    val readFailed = Loc("read failed", "測定失敗", "měření selhalo")
}
