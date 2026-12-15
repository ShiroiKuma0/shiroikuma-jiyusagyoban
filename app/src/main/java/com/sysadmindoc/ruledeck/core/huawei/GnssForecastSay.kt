package com.sysadmindoc.ruledeck.core.huawei

import com.sysadmindoc.ruledeck.ui.charts.Loc

/**
 * What the satellite-forecast reminder says — its notifications, the dialog a tap opens and the
 * days-and-hours label the panel prints — in the three languages of the 「健康」 windows.
 *
 * Until 2026-12-11 every one of these was written twice in one string, Japanese and then English,
 * whatever the health language was. Each is one [Loc] now, and the reminder picks the language at
 * the moment it builds a notification.
 *
 * Names stay as they are in every language: the tasks 「衛星 生成」 and the panel's button
 * 「概略暦を探し続ける」 are what 白い熊 has to find on the screen, and “Band 11 Pro” is the maker's.
 * They are kept apart from [HuaweiSay], whose Japanese may hold no Latin word at all.
 */
object GnssSay {

    // --- how long, in the unit the watch's own screen uses: days and hours ----------------------

    val hours = Loc("%d h", "%d 時間", "%d h")
    val days = Loc("%d d", "%d 日", "%d d")
    val daysHours = Loc("%d d %d h", "%d 日 %d 時間", "%d d %d h")
    val left = Loc("%s left", "残り %s", "zbývá %s")
    val ranOut = Loc("OUT for %s", "切れてから %s", "vypršelo před %s")

    // --- the window: titles ---------------------------------------------------------------------

    val armedTitle = Loc(
        "Satellite: the watch's forecast — %s",
        "衛星：時計の予測暦 %s",
        "Satelity: předpověď v hodinkách — %s",
    )
    val remindTitle = Loc("Satellite: forecast — %s", "衛星：予測暦 %s", "Satelity: předpověď — %s")
    val endedTitle = Loc(
        "Satellite: the forecast has ENDED",
        "衛星：予測暦が切れました",
        "Satelity: předpověď VYPRŠELA",
    )

    // --- the window: the text of the notification -----------------------------------------------

    /** UTC end, the same instant on the phone's clock, what is left. */
    val statusAlive get() = statusAliveRaw.named(HealthTaskNames.BUILD)
    private val statusAliveRaw = Loc(
        "The watch's forecast runs to %1\$s UTC (%2\$s) — %3\$s. Rebuild with 「衛星 生成」 before then.",
        "時計の予測暦は %1\$s UTC（%2\$s）まで。%3\$s。切れる前に「衛星 生成」を。",
        "Předpověď v hodinkách platí do %1\$s UTC (%2\$s) — %3\$s. Do té doby ji znovu sestavte úlohou „衛星 生成“.",
    )
    val statusDead get() = statusDeadRaw.named(HealthTaskNames.BUILD)
    private val statusDeadRaw = Loc(
        "The forecast ENDED %1\$s UTC (%2\$s). Run 「衛星 生成」 before you walk.",
        "予測暦は %1\$s UTC（%2\$s）で切れました。歩く前に「衛星 生成」を。",
        "Předpověď VYPRŠELA %1\$s UTC (%2\$s). Než vyrazíte, spusťte úlohu „衛星 生成“.",
    )
    /** What the watch's screen will claim, and the hours it counts from receipt. */
    val statusBandClaims = Loc(
        "The watch's own screen likely says “%1\$s” — the Band 11 Pro counted %2\$d h from the moment " +
            "it TOOK the set, not the window the data has.",
        "時計自身の画面はおそらく「%1\$s」と言います — Band 11 Pro は受け取った時刻から %2\$d 時間を" +
            "数えていたためで、資料そのものの窓ではありません。",
        "Na obrazovce hodinek bude nejspíš „%1\$s“ — Band 11 Pro počítal %2\$d h od okamžiku, kdy sadu " +
            "PŘEVZAL, ne podle okna, které data skutečně pokrývají.",
    )

    // --- the window: the dialog a tap opens (markup) --------------------------------------------

    val dialogTitle = Loc("Satellite forecast", "衛星の予測暦", "Satelitní předpověď")
    val dialogClose = Loc("Close", "閉じる", "Zavřít")
    val markupHeadAlive = Loc("The watch's forecast", "時計の予測暦", "Předpověď v hodinkách")
    val markupHeadDead = Loc("The forecast has run out", "予測暦は切れています", "Předpověď vypršela")
    val markupUntil = Loc("to %1\$s UTC — %2\$s", "%1\$s UTC まで — %2\$s", "do %1\$s UTC — %2\$s")
    val markupBandClaims = Loc(
        "The watch's screen likely says **%s**",
        "時計の画面はおそらく **%s**",
        "Na obrazovce hodinek bude nejspíš **%s**",
    )
    /** The hours the watch counts, and the UTC moment it took the set. */
    val markupBandWhy = Loc(
        "The Band 11 Pro counted **%1\$d h from when it TOOK the set** (%2\$s UTC), not the window the " +
            "data has — so it over-claimed by exactly the delay between building a set and handing it over.",
        "Band 11 Pro は **受け取った時刻から %1\$d 時間** を数えていました — %2\$s UTC から。" +
            "資料そのものの窓ではないので、作ってから渡すまでの間だけ長く出ていました。",
        "Band 11 Pro počítal **%1\$d h od chvíle, kdy sadu PŘEVZAL** (%2\$s UTC), ne podle okna, které " +
            "data pokrývají — nadsadil tedy přesně o prodlevu mezi sestavením sady a jejím předáním.",
    )
    val markupDoAlive get() = markupDoAliveRaw.named(HealthTaskNames.BUILD)
    private val markupDoAliveRaw = Loc(
        "Rebuild with 「衛星 生成」 before it runs out",
        "切れる前に「衛星 生成」を",
        "Než vyprší, spusťte úlohu „衛星 生成“",
    )
    val markupDoDead get() = markupDoDeadRaw.named(HealthTaskNames.BUILD)
    private val markupDoDeadRaw = Loc("Run 「衛星 生成」 now", "いま「衛星 生成」を", "Spusťte úlohu „衛星 生成“ hned")

    // --- a build or a hand-over that did not happen ---------------------------------------------

    val buildFailedTitle = Loc(
        "Satellite: the set could not be rebuilt",
        "衛星：一式を作り直せませんでした",
        "Satelity: sadu se nepodařilo znovu sestavit",
    )
    /** The engine's own reason, then the hours the watch counts. */
    val buildFailedText = Loc(
        "%1\$s\n\nThe set was NOT rebuilt — the watch still wears the previous one, and its own screen " +
            "may still look healthy (the Band 11 Pro went on counting %2\$d h from when it TOOK that one).",
        "%1\$s\n\n時計は前の一式を着けたままです。期限が切れていても、時計の画面はまだ有効に" +
            "見えるかもしれません（Band 11 Pro は「受け取ってから %2\$d 時間」を数え続けました）。",
        "%1\$s\n\nSada NEBYLA znovu sestavena — hodinky dál používají tu předchozí a jejich obrazovka " +
            "může stále vypadat v pořádku (Band 11 Pro dál počítal %2\$d h od chvíle, kdy ji PŘEVZAL).",
    )
    val refusedTitle = Loc(
        "Satellite: nothing was handed to the watch",
        "衛星：時計には渡していません",
        "Satelity: hodinkám nebylo nic předáno",
    )
    val refusedText get() = refusedTextRaw.named(HealthTaskNames.BUILD)
    private val refusedTextRaw = Loc(
        "%s\n\nNothing was handed to the watch — an old set is not passed off as a new one. " +
            "It still wears the previous forecast. Run 「衛星 生成」 again.",
        "%s\n\n古い一式を新しいふりをして渡すことはしません。時計は前のものを着けたままです。\n" +
            "「衛星 生成」をやり直してください。",
        "%s\n\nHodinkám nebylo nic předáno — stará sada se nevydává za novou. " +
            "Dál používají předchozí předpověď. Spusťte úlohu „衛星 生成“ znovu.",
    )

    // --- the search for a newer almanac ---------------------------------------------------------

    /** IT SEARCHES, AND IT SAYS HOW OFTEN — never “waiting” (白い熊, 2026-09-25). */
    val watchingTitle = Loc(
        "Satellite: searching for an almanac (every %d min)",
        "衛星：概略暦を探しています（%d 分ごと）",
        "Satelity: hledá se almanach (každých %d min)",
    )
    /** The vintage on board, the cadence in minutes, the limit in hours. */
    val watchingText = Loc(
        "SEARCHING in the background: the publisher is checked every %2\$d minutes for something " +
            "newer than %1\$s, for up to %3\$d h, and you are told the moment one appears. " +
            "Stop it with the button below.",
        "いま積んでいるのは %1\$s の概略暦です。\n" +
            "背景で %2\$d 分ごとに発行元を見に行き、新しいものが出た時点で知らせます" +
            "（最長 %3\$d 時間、その後は自分で止まります）。\n" +
            "やめるときは下の「探索をやめる」。",
        "HLEDÁ SE na pozadí: každých %2\$d minut se u vydavatele ověřuje, zda nevyšlo něco novějšího " +
            "než %1\$s, nejdéle %3\$d h, a jakmile se to objeví, dozvíte se to. " +
            "Hledání zastavíte tlačítkem níže.",
    )
    val stopSearching = Loc("Stop searching", "探索をやめる", "Zastavit hledání")
    val stoppedTitle = Loc(
        "Satellite: the almanac search has stopped",
        "衛星：概略暦の探索をやめました",
        "Satelity: hledání almanachu bylo zastaveno",
    )
    val stoppedText = Loc(
        "The search has stopped. Start it again from the panel whenever you want it.",
        "もう探しません。必要になったら画面からまた始められます。",
        "Hledání skončilo. Kdykoli budete chtít, spustíte je znovu z panelu.",
    )
    val arrivedTitle = Loc(
        "Satellite: a newer almanac is out (%s)",
        "衛星：新しい概略暦が出ました（%s）",
        "Satelity: vyšel novější almanach (%s)",
    )
    /** The vintage on board, the newer one, the task a tap runs. */
    val arrivedText = Loc(
        "A newer almanac is published: %1\$s → %2\$s. Rebuild now and the watch will search the " +
            "right sky.\nTapping this runs 「%3\$s」.",
        "%1\$s → %2\$s。いま作り直せば、時計は正しい空を探します。\nこの通知を押すと「%3\$s」が走ります。",
        "Vyšel novější almanach: %1\$s → %2\$s. Sestavte sadu znovu a hodinky budou hledat na správné " +
            "obloze.\nKlepnutím na toto oznámení spustíte úlohu „%3\$s“.",
    )
    val gaveUpTitle = Loc(
        "Satellite: no newer almanac appeared",
        "衛星：新しい概略暦は出ませんでした",
        "Satelity: novější almanach nevyšel",
    )
    /** The hours searched, the vintage on board. */
    val gaveUpText = Loc(
        "Nothing newer than %2\$s appeared in %1\$d h; the search has stopped.",
        "%1\$d 時間待ちましたが、%2\$s より新しいものは出ていません。監視をやめます。",
        "Za %1\$d h nevyšlo nic novějšího než %2\$s; hledání skončilo.",
    )
    val staleTitle = Loc(
        "Satellite: the set was built on a stale almanac",
        "衛星：概略暦が古いまま作りました",
        "Satelity: sada byla sestavena ze zastaralého almanachu",
    )
    /** The engine's own line about the almanac, the cadence in minutes, the publication expected next. */
    val staleText = Loc(
        "%1\$s\nThe set was built on a stale almanac. It decides which satellites to look for and " +
            "roughly where, so the fix will be slow. Galileo almanacs come out on Tuesdays and " +
            "Fridays; the next is expected on %3\$s. The button 「概略暦を探し続ける」 below starts a " +
            "search: the publisher is checked every %2\$d minutes in the background until a current " +
            "one appears.\nTapping this notification opens the satellite window.",
        "%1\$s\n概略暦は「どの衛星をどのあたりで探すか」を決めるので、測位は遅くなります。\n" +
            "Galileo の概略暦は火曜と金曜に出ます。次は %3\$s の見込みです。\n" +
            "下の「概略暦を探し続ける」を押すと、背景で %2\$d 分ごとに発行元を見に行き、" +
            "出た時点で知らせます。\nこの通知を押すと衛星の画面が開きます。",
        "%1\$s\nSada byla sestavena ze zastaralého almanachu. Ten určuje, které satelity se mají hledat " +
            "a zhruba kde, takže určení polohy bude pomalé. Almanach Galileo vychází v úterý a v pátek; " +
            "další se čeká %3\$s. Tlačítko „概略暦を探し続ける“ níže spustí " +
            "hledání: vydavatel se bude na pozadí ověřovat každých %2\$d minut, dokud nevyjde aktuální." +
            "\nKlepnutím na toto oznámení otevřete okno satelitů.",
    )
    /** The stale notification's own button. A name, the same in every language — it is the panel's. */
    val keepSearching = Loc("概略暦を探し続ける", "概略暦を探し続ける", "概略暦を探し続ける")
    /** Puts the stale notification away without starting anything. */
    val dismiss = Loc("Dismiss", "閉じる", "Zavřít")
}
