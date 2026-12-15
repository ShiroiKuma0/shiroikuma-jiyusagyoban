package com.sysadmindoc.ruledeck.core.huawei

import com.sysadmindoc.ruledeck.core.engine.ArgLanguage
import com.sysadmindoc.ruledeck.core.engine.VariableStore
import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.Loc
import java.util.Locale

/**
 * What the app writes into the variables the two satellite panels show — the pages of
 * 「衛星予測 画面」 and 「衛星送信 画面」 (健康).
 *
 * ## One language on a panel, and which one
 *
 * A panel's page is a scene element with `html`, `html_ja` and `html_cs`, and the app picks the
 * variant of the APP's language ([ArgLanguage.appLanguage], through `SceneLanguage`). So the values
 * written for it are decided by that same test, [language], and by nothing else:
 *
 * - app in Japanese → Japanese;
 * - app in Czech → Czech (since 2026-12-11, when the pages got their Czech column);
 * - app in English, or in anything else → English.
 *
 * This is NOT the language of the 「健康」 windows (`CzechDisplay.shown(HuaweiSettings.language(…))`,
 * which follows `%Huawei_Language` and turns Czech with the app): an English app with the health
 * windows set to Japanese shows the English page, and gets English values.
 *
 * ## Shown, or matched
 *
 * A variable that anything compares, parses or writes to a file keeps its English value, word for
 * word — `%HUAWEI_PgnssAlert` (the serve and the page match it), `%HUAWEI_PgnssFailed`,
 * `%HUAWEI_PgnssResult` and `%HUAWEI_GnssSummary` (「衛星 診断」 writes them to its report). Each of
 * those has a DISPLAY TWIN, the same name with [SHOWN] appended, written in the panel's language at
 * the same moment and cleared at the same moment — [set]. The page shows the twin and falls back to
 * the original when the twin is empty, so an old page with a new app and a new page with an old app
 * both work.
 *
 * A variable that is only shown — the phase, the detail, the clocks, the almanac line — is written
 * in the panel's language directly.
 *
 * The Czech of every [Loc] is required by the type and by the tests.
 */
object PanelSay {

    /** Appended to a variable's name for its display twin: `PgnssAlert` → `PgnssAlertShown`. */
    const val SHOWN = "Shown"

    /** The language the satellite panels show: the app's, where a page exists in it, else English. */
    fun language(appLanguage: String = ArgLanguage.appLanguage()): BandLanguage = when (appLanguage) {
        "ja" -> BandLanguage.JA
        "cs" -> BandLanguage.CS
        else -> BandLanguage.EN
    }

    /**
     * [loc] as a panel shows it now. Remembered with its other languages ([PanelTexts]), so that a
     * later change of the app's language rewrites it in place.
     */
    fun shown(loc: Loc): String {
        PanelTexts.remember(loc)
        return loc[language()]
    }

    /**
     * Write a matched variable and its display twin together: [name] gets the English, word for
     * word what it always held, and `[name]Shown` the same text in the panel's language. An empty
     * [loc] clears both.
     */
    fun set(variables: VariableStore, name: String, loc: Loc) {
        variables.set(name, loc.en)
        variables.set(name + SHOWN, shown(loc))
    }

    /**
     * `tr()` for a phase a panel shows: its translation from the app's tables when the panel is
     * not English, and the English literal otherwise — also in an app whose language has no page,
     * where plain `tr()` could put a translated phase on the English page.
     */
    fun tr(text: String, vararg args: Any?): String = shown(trLoc(text, *args))

    /** [text] from the app's tables in all three languages, formatted with [args]. */
    fun trLoc(text: String, vararg args: Any?): Loc {
        val en = if (args.isEmpty()) text else runCatching { String.format(Locale.ROOT, text, *args) }.getOrDefault(text)
        fun inLanguage(language: String) =
            com.sysadmindoc.ruledeck.i18n.Translations.translate(null, text, args, inLanguage = language)
        return Loc(en, inLanguage("ja"), inLanguage("cs"))
    }

    // --- clocks: elapsed, time left, how long the build has been quiet --------------------------

    val seconds = Loc("%ds", "%d 秒", "%d s")
    val minutesSeconds = Loc("%dm %ds", "%d 分 %d 秒", "%d min %d s")
    val hoursMinutes = Loc("%dh %dm", "%d 時間 %d 分", "%d h %d min")

    /** `3m 4s` · `3 分 4 秒` — the two largest units, as the panel has always printed a duration. */
    fun duration(sec: Long): Loc = when {
        sec >= 3600 -> hoursMinutes.of(sec / 3600, (sec % 3600) / 60)
        sec >= 60 -> minutesSeconds.of(sec / 60, sec % 60)
        else -> seconds.of(sec)
    }

    // --- the phase and the detail under the running step ----------------------------------------

    val taking = Loc(
        "The watch is taking the files",
        "時計がファイルを受け取っています",
        "Hodinky přebírají soubory",
    )
    val transferred = Loc("Transferred", "受け取り完了", "Předáno")
    val staging = Loc("Staging", "準備中", "Příprava")
    val offering = Loc("Offering %d file(s)", "%d 件を提示中", "Nabízí se souborů: %d")
    val nothingTaken = Loc("Nothing taken", "何も受け取りませんでした", "Nic nebylo převzato")

    /** The number of files, their size in KB. */
    val filesReady = Loc("%1\$d file(s) ready · %2\$d KB", "%1\$d 件を用意 · %2\$d KB", "Připraveno souborů: %1\$d · %2\$d KB")

    // --- the almanac line: one constellation's age, and how far out it puts a satellite ---------

    val almanacAge = Loc("%1\$s %2\$dd", "%1\$s %2\$d 日", "%1\$s %2\$d d")
    val almanacAgeKm = Loc("%1\$s %2\$dd/%3\$s km", "%1\$s %2\$d 日/%3\$s km", "%1\$s %2\$d d/%3\$s km")

    // --- a step that failed: which, and why ------------------------------------------------------

    /** The four steps, as a failure names them; the Japanese is what the workspace calls them. */
    val steps = listOf(
        Loc("Download", "資料を落とす", "Stahování"),
        Loc("Build", "組み立て", "Sestavení"),
        Loc("On the watch", "時計で操作", "Na hodinkách"),
        Loc("Transferred", "受け取り完了", "Předáno"),
    )

    /** The step, the reason. */
    val failedAt = Loc("%1\$s: %2\$s", "%1\$s: %2\$s", "%1\$s: %2\$s")
    val whyBattery = Loc(
        "the battery is at %d %% and this is several minutes of every core — " +
            "charge it, or tick “Run it anyway”",
        "電池が %d %% です。数分間すべてのコアを使うので、充電するか「それでも実行」に印を付けてください",
        "baterie je na %d %% a tohle zabere několik minut na všech jádrech — " +
            "nabijte ji, nebo zaškrtněte „Přesto spustit“",
    )
    val whyCancelled = Loc("cancelled", "中止しました", "zrušeno")

    /** The minutes waited, the phase the build was in. */
    val whyGaveUp = Loc(
        "gave up after %1\$d minutes — %2\$s",
        "%1\$d 分で打ち切りました — %2\$s",
        "vzdáno po %1\$d minutách — %2\$s",
    )
    val noProgress = Loc("no progress", "進行なし", "žádný postup")
    val whyOnlyBroadcast = Loc(
        "it took only the broadcast file and never asked for the forecast — " +
            "press Update on the watch while this is open",
        "放送暦のファイルだけを受け取り、予測暦は求めてきませんでした — " +
            "この画面を開いたまま、時計で「更新」を押してください",
        "převzaly jen soubor s vysílanými efemeridami a o předpověď nepožádaly — " +
            "dokud je toto okno otevřené, stiskněte na hodinkách „Update“",
    )
    val whyTookNothing = Loc(
        "the watch took nothing",
        "時計は何も受け取りませんでした",
        "hodinky nepřevzaly nic",
    )

    // --- the result of a hand-over: one line, pieces joined by “ · ” ----------------------------

    val watchAsked = Loc("watch asked", "時計が求めました", "hodinky požádaly")

    /** What the watch named as its source. */
    val watchAskedFor = Loc("watch asked for %s", "時計が %s を求めました", "hodinky požádaly o %s")
    val watchDidNotAsk = Loc("watch did not ask", "時計は求めませんでした", "hodinky nepožádaly")

    /** The number of files offered, their size in bytes. */
    val offered = Loc(
        " · offered %1\$d file(s), %2\$d B",
        " · %1\$d 件（%2\$d B）を提示",
        " · nabídnuto souborů: %1\$d, %2\$d B",
    )
    val fromOwnStore = Loc(
        " (%d from the app's own store)",
        "（うち %d 件はアプリ自身の保管分）",
        " (%d z vlastního úložiště aplikace)",
    )
    val tookNothing = Loc(
        " · the watch took NOTHING",
        " · 時計は何も受け取りませんでした",
        " · hodinky nepřevzaly NIC",
    )

    /** The files taken, their size in bytes. */
    val tookFiles = Loc(" · it took %1\$s (%2\$d B)", " · 受け取り: %1\$s（%2\$d B）", " · převzaly %1\$s (%2\$d B)")

    // --- the banner: why the watch was not handed a current forecast -----------------------------

    /**
     * How a failed build opens its alert. The English is [marker] — `HuaweiGnssAction.NOT_REBUILT`,
     * which the serve matches — so the matched text cannot drift from the constant.
     */
    fun notRebuilt(marker: String) = Loc(marker, "一式は作り直していません", "SADA NEBYLA ZNOVU SESTAVENA")

    /** [notRebuilt], the step the run was cancelled at. */
    val alertCancelled = Loc(
        "%1\$s — cancelled at step %2\$d. The watch still holds whatever it had before, which may be " +
            "out of date.",
        "%1\$s — 手順 %2\$d で中止しました。時計は前のものを持ったままで、古くなっているかもしれません。",
        "%1\$s — zrušeno v kroku %2\$d. Hodinky mají stále to, co měly předtím, a to může být zastaralé.",
    )

    /** [notRebuilt], the reason the build gave. */
    val alertFailed = Loc(
        "%1\$s — %2\$s. The watch still holds the previous set, which may be out of date. " +
            "Nothing new has been handed over.",
        "%1\$s — %2\$s。時計は前の一式を持ったままで、古くなっているかもしれません。" +
            "新しいものは何も渡していません。",
        "%1\$s — %2\$s. Hodinky mají stále předchozí sadu, která může být zastaralá. " +
            "Nic nového jim nebylo předáno.",
    )

    /** A constellation, the age of its almanac in days. */
    val almanacDaysOld = Loc("%1\$s %2\$d days old", "%1\$s は %2\$d 日前のもの", "%1\$s je %2\$d d starý")

    /** The stale constellations, the cadence of the search in minutes, the publication expected next. */
    val alertAlmanacStale = Loc(
        "THE ALMANAC IS STALE — %1\$s: a publication that was due is missing. It says which " +
            "satellites to look for and roughly where, so the fix will be slow. Galileo almanacs come " +
            "out on Tuesdays and Fridays; the next is expected on %3\$s. Press 概略暦を探し続ける on the " +
            "panel and the publisher is checked every %2\$d min in the background, telling you the " +
            "moment a current one appears so you can rebuild.",
        "概略暦が古くなっています — %1\$s。出るはずの版が出ていません。どの衛星をどのあたりで探すかを" +
            "決めるものなので、測位は遅くなります。Galileo の概略暦は火曜と金曜に出ます。次は %3\$s の" +
            "見込みです。画面の「概略暦を探し続ける」を押すと、背景で %2\$d 分ごとに発行元を見に行き、" +
            "新しいものが出た時点で知らせるので、そこで作り直せます。",
        "ALMANACH JE ZASTARALÝ — %1\$s: chybí vydání, které mělo vyjít. Určuje, které satelity se mají " +
            "hledat a zhruba kde, takže určení polohy bude pomalé. Almanach Galileo vychází v úterý a v " +
            "pátek; další se čeká %3\$s. Klepněte na panelu na „概略暦を探し続ける“ a vydavatel se bude " +
            "na pozadí ověřovat každých %2\$d min. Jakmile vyjde aktuální, dozvíte se to a můžete sadu " +
            "sestavit znovu.",
    )
    val almanacWrong = Loc("THE ALMANAC IS WRONG", "概略暦が間違っています", "ALMANACH JE CHYBNÝ")
    val almanacOff = Loc("THE ALMANAC IS OFF", "概略暦がずれています", "ALMANACH JE NEPŘESNÝ")

    /** [almanacWrong] or [almanacOff], the measured complaint. */
    val alertAlmanacBad = Loc(
        "%1\$s — %2\$s. It says which satellites to look for and roughly where, so the fix will be " +
            "slow even though the file is current. Rebuilding may pick up a corrected one; the " +
            "watch's own search is what this costs.",
        "%1\$s — %2\$s。どの衛星をどのあたりで探すかを決めるものなので、ファイルが新しくても測位は" +
            "遅くなります。作り直せば直ったものが入るかもしれません。その間、時計は自力で探すことに" +
            "なります。",
        "%1\$s — %2\$s. Určuje, které satelity se mají hledat a zhruba kde, takže určení polohy bude " +
            "pomalé, přestože je soubor aktuální. Při novém sestavení se může načíst opravený; " +
            "do té doby musí hodinky hledat samy.",
    )

    /** The files that are past their window. */
    val alertNotGiven = Loc(
        "THE WATCH WAS NOT GIVEN THE FORECAST — every file in the set is out of date (%s). Nothing " +
            "was handed over: a dead set stops the watch asking for the broadcast ephemeris it can " +
            "still use, which is worse than giving it nothing. Run 衛星更新 again to build a current one.",
        "時計に予測暦を渡していません — 一式のどのファイルも期限が切れています（%s）。何も渡しません" +
            "でした。切れた一式を渡すと、時計はまだ使える放送暦を求めなくなり、何も渡さないより悪く" +
            "なるためです。「衛星更新」をもう一度実行して、新しい一式を作ってください。",
        "HODINKY PŘEDPOVĚĎ NEDOSTALY — všechny soubory sady jsou prošlé (%s). Nic nebylo předáno: " +
            "prošlá sada způsobí, že hodinky přestanou žádat o vysílané efemeridy, které ještě mohou " +
            "využít, a to je horší než jim nedat nic. Spusťte znovu „衛星更新“ a sestavte aktuální sadu.",
    )

    /** The hours the set on the phone has left, the hours the run wanted. */
    val alertTooOld get() = alertTooOldRaw.named(HealthTaskNames.BUILD)
    private val alertTooOldRaw = Loc(
        "THE SET ON THE PHONE HAS ONLY %1\$d h LEFT, and this run wanted at least %2\$d. Nothing " +
            "was handed over. Rebuild with 衛星 生成.",
        "電話にある一式は残り %1\$d 時間しかありません（この実行には %2\$d 時間以上が必要）。" +
            "何も渡していません。「衛星 生成」で作り直してください。",
        "SADĚ V TELEFONU ZBÝVÁ JEN %1\$d h a tento běh vyžadoval alespoň %2\$d. Nic nebylo předáno. " +
            "Sestavte ji znovu úlohou „衛星 生成“.",
    )

    /** The hours since the watch's forecast ran out. */
    val alertRanOut = Loc(
        "THE WATCH'S FORECAST RAN OUT %d h AGO — it has been fixing the slow way since. " +
            "Press 更新 on the watch while this is open.",
        "時計の予測暦は %d 時間前に切れました — それ以来、測位に時間がかかっています。" +
            "この画面を開いたまま、時計で「更新」を押してください。",
        "PŘEDPOVĚĎ V HODINKÁCH VYPRŠELA PŘED %d h — od té doby určují polohu pomalu. " +
            "Dokud je toto okno otevřené, stiskněte na hodinkách „更新“.",
    )

    /** The hours the watch's forecast has left. */
    val alertRunningOut = Loc(
        "The watch's forecast has %d h left. Press 更新 on the watch while this is open.",
        "時計の予測暦は残り %d 時間。この画面を開いたまま、時計で「更新」を押してください。",
        "Předpovědi v hodinkách zbývá %d h. Dokud je toto okno otevřené, stiskněte na hodinkách „更新“.",
    )
}
