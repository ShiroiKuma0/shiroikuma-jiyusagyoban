package com.sysadmindoc.ruledeck.core.huawei

import com.sysadmindoc.ruledeck.ui.charts.BandLanguage
import com.sysadmindoc.ruledeck.ui.charts.Loc
import java.util.Locale

/*
 * What the Huawei sync SAYS — its status lines, its summary and its failure reasons — in the three
 * languages of the 「健康」 windows.
 *
 * The engine has no Context and no language, and must not get one: a line is produced once, during
 * a sync, and the window that shows it may change its language afterwards. So the engine hands over
 * a [Loc] with its arguments already formatted in, and the window picks the language when it draws.
 *
 * Everything that is NOT a window keeps the English: the `huawei_syncs` row, the run log, a trace
 * file, an action's result and every `%variable` read `.en`, which is word for word what this
 * engine said before it had three languages. Tasks compare those strings; they must not move.
 */

/** A text that is the same in every language: a foreign exception's message, a file name, a trace. */
fun plain(text: String): Loc = Loc(text, text, text)

/** No text at all. */
val NO_LOC: Loc = Loc("", "", "")

val Loc.isBlank: Boolean get() = en.isBlank()

/**
 * This pattern with [args] filled in, language by language. An argument that is itself a [Loc] is
 * filled in in the language of the slot it lands in; numbers and names are the same in all three.
 */
fun Loc.of(vararg args: Any?): Loc {
    fun fill(pattern: String, lang: BandLanguage): String =
        String.format(Locale.ROOT, pattern, *args.map { if (it is Loc) it[lang] else it }.toTypedArray())
    return Loc(fill(en, BandLanguage.EN), fill(ja, BandLanguage.JA), fill(cs, BandLanguage.CS))
}

operator fun Loc.plus(other: Loc): Loc = Loc(en + other.en, ja + other.ja, cs + other.cs)

operator fun Loc.plus(same: String): Loc = Loc(en + same, ja + same, cs + same)

fun Iterable<Loc>.joinLoc(separator: String): Loc = Loc(
    joinToString(separator) { it.en },
    joinToString(separator) { it.ja },
    joinToString(separator) { it.cs },
)

/** Something that failed and can say why in the window's language. */
interface HuaweiLocalized {
    val loc: Loc
}

/**
 * A failure of ours, worded in all three languages. Its `message` is the English, so a log line, a
 * task's failure text and `%HUAWEI_Summary` read exactly what they always did.
 */
class HuaweiSaidException(override val loc: Loc, cause: Throwable? = null) :
    IllegalStateException(loc.en, cause), HuaweiLocalized

/** Why this failed, in all three languages when it is ours; a foreign exception keeps its own words. */
fun Throwable.saidOrNull(): Loc? = (this as? HuaweiLocalized)?.loc ?: message?.let(::plain)

/** As [saidOrNull], and the class name for an exception that carries no message at all. */
fun Throwable.said(): Loc = saidOrNull() ?: plain(this::class.java.simpleName)

/** What a window shows instead of `exceptionOrNull()?.message`. */
fun Throwable.shown(lang: BandLanguage): String? = saidOrNull()?.get(lang)

/** Every line the sync can say. The English of each is the wording it has always had. */
object HuaweiSay {

    // --- a session that could not be opened, or was lost ----------------------------------------

    val notBound = Loc(
        "not bound — pair the watch first",
        "未登録です — 先に時計をペアリングしてください",
        "není spárováno — nejprve hodinky spárujte",
    )
    val noToken = Loc(
        "no stored token — pair the watch first",
        "保存された認証鍵がありません — 先に時計をペアリングしてください",
        "chybí uložený token — nejprve hodinky spárujte",
    )
    val busy = Loc("a sync is already running", "同期はすでに実行中です", "synchronizace už běží")
    val huaweiBusy = Loc(
        "a Huawei sync is already running",
        "Huawei の同期はすでに実行中です",
        "synchronizace Huawei už běží",
    )
    val stalled = Loc(
        "the watch stopped answering — gave up after %ds and hung up",
        "時計が応答しなくなりました — %d秒で打ち切り、接続を切りました",
        "hodinky přestaly odpovídat — po %d s bylo čekání ukončeno a spojení zavěšeno",
    )
    val resultRefused = Loc(
        "service %s command %s -> %s",
        "区分 %s・命令 %s → 結果 %s",
        "služba %s, příkaz %s → výsledek %s",
    )
    val noReply = Loc("no reply to %s/%s", "%s/%s に応答なし", "žádná odpověď na %s/%s")
    val fileIncomplete = Loc(
        "%1\$s: %2\$d of %3\$d bytes never arrived after %4\$d round(s)",
        "%1\$s: %4\$d 回試しても %3\$d バイト中 %2\$d バイトが届きませんでした",
        "%1\$s: %2\$d z %3\$d bajtů nedorazilo ani po %4\$d kolech",
    )
    val fileOffered = Loc(
        " (watch offered chunk %d, max %d, mode %d)",
        "（時計の提示: 一塊 %d、最大 %d、方式 %d）",
        " (hodinky nabídly blok %d, maximum %d, režim %d)",
    )
    val noNonce = Loc(
        "LinkParams carried no nonce",
        "接続条件に使い捨て乱数がありませんでした",
        "LinkParams neobsahovaly jednorázové číslo",
    )
    val noPinPayload = Loc("no PIN payload", "暗証番号の中身がありません", "chybí data PIN")
    val noPinIv = Loc("no PIN IV", "暗証番号の初期化値がありません", "chybí inicializační vektor pro PIN")
    val noAuthToken = Loc(
        "HiChain bind produced no auth token",
        "HiChain の登録で認証鍵が得られませんでした",
        "vazba HiChain nevydala ověřovací token",
    )
    val noSessionKey = Loc(
        "HiChain auth produced no session key",
        "HiChain の認証で通信鍵が得られませんでした",
        "ověření HiChain nevydalo klíč relace",
    )
    val notConnected = Loc("not connected", "接続していません", "není připojeno")

    // --- Bluetooth: pairing and opening the channel ---------------------------------------------

    val noAdapter = Loc("no Bluetooth adapter", "Bluetooth がありません", "chybí adaptér Bluetooth")
    val bluetoothOff = Loc("Bluetooth is off", "Bluetooth が切になっています", "Bluetooth je vypnutý")
    val badAddress = Loc("bad address %s", "機器の番号が不正です: %s", "neplatná adresa %s")
    val notPaired = Loc(
        "watch is not paired — pair it first, accepting the request on the watch",
        "時計がペアリングされていません — 先にペアリングし、時計側で要求を承認してください",
        "hodinky nejsou spárované — nejprve je spárujte a žádost na hodinkách potvrďte",
    )
    val wouldNotPair = Loc(
        "the phone would not start pairing",
        "電話がペアリングを始められませんでした",
        "telefon párování nezahájil",
    )
    val pairingRefused = Loc("pairing was refused", "ペアリングが拒否されました", "párování bylo odmítnuto")
    val pairingNoAnswer = Loc(
        "no answer — accept the request on the watch, then on the phone",
        "応答なし — 時計で要求を承認し、次に電話で承認してください",
        "žádná odpověď — potvrďte žádost na hodinkách a potom v telefonu",
    )
    val bondAlready = Loc("already paired", "ペアリング済み", "už spárováno")
    val bondRequesting = Loc("requesting", "要求中", "odesílám žádost")
    val bondPaired = Loc("paired", "ペアリング完了", "spárováno")
    val bondPairing = Loc("pairing", "ペアリング中", "páruji")

    // --- the steps of a sync --------------------------------------------------------------------

    val acceptOnWatch = Loc(
        "accept on the watch, then on the phone",
        "時計で承認し、次に電話で承認してください",
        "potvrďte na hodinkách, potom v telefonu",
    )
    val pairingForgotten get() = pairingForgottenRaw.named(HealthTaskNames.PAIR)
    private val pairingForgottenRaw = Loc(
        "the watch no longer recognises this pairing — it was reset or " +
            "connected to something else. Run 時計接続（D3） to re-bind.",
        "時計がこのペアリングを認識しなくなりました — 初期化されたか、別の機器に接続されました。" +
            "時計接続（D3）を実行して登録し直してください。",
        "hodinky toto spárování už neznají — byly obnoveny do výchozího stavu nebo připojeny " +
            "k něčemu jinému. Spusťte 時計接続（D3） a spárujte je znovu.",
    )
    val rebinding = Loc(
        "re-binding — the watch forgot this phone",
        "登録し直しています — 時計がこの電話を忘れていました",
        "páruji znovu — hodinky tento telefon zapomněly",
    )
    val healthReconnect = Loc("Health's reconnect", "Health 式の再接続", "opětovné připojení po vzoru Health")
    val stillTalking = Loc(
        "the watch is still talking — staying on the line",
        "時計がまだ話しています — 接続を保ちます",
        "hodinky stále komunikují — zůstávám na spojení",
    )

    // --- the summary of a sync ------------------------------------------------------------------

    val paired = Loc(
        "paired and provisioned — answered %d requests",
        "ペアリングと初期設定が完了 — 要求 %d 件に応答",
        "spárováno a nastaveno — zodpovězeno požadavků: %d",
    )
    val samples = Loc(
        "%1\$d samples from %2\$d/%3\$d records",
        "記録 %2\$d/%3\$d 件から標本 %1\$d 件",
        "vzorků: %1\$d, ze záznamů: %2\$d/%3\$d",
    )
    val sleepFailed = Loc("sleep: %s", "睡眠: %s", "spánek: %s")
    val sleepSegments = Loc("%d sleep segments", "睡眠区間 %d 件", "úseky spánku: %d")
    val sleepHeld = Loc(
        HuaweiSleepHeld.NOTE,
        "睡眠は保留 — 時計がまだ夜を閉じていません",
        "spánek zadržen — hodinky noc ještě neuzavřely",
    )
    val noNight = Loc(
        "no night in the last %d days",
        "直近 %d 日に夜の記録なし",
        "žádná noc za poslední dny (%d)",
    )
    val rrWindows = Loc("%d RR windows", "RR 区間 %d 件", "okna RR: %d")
    val beatRecords = Loc("%d beat records", "拍動記録 %d 件", "záznamy tepů: %d")
    val reconnect = Loc(
        "reconnect %d/%d answered, %s",
        "再接続 %d/%d 応答、%s",
        "opětovné připojení: zodpovězeno %d/%d, %s",
    )
    val reconnectFailed = Loc("reconnect: %s", "再接続: %s", "opětovné připojení: %s")
    val featureNotSent = Loc("not sent", "未送信", "neodesláno")
    val featureMissing = Loc("asset missing", "同梱の資料なし", "přibalený soubor chybí")
    val fileRefused = Loc("%s refused (%d)", "%s は拒否（%d）", "%s odmítnuto (%d)")
    val fileTaken = Loc("%s taken (%d B)", "%s 受領（%d B）", "%s přijato (%d B)")
    val fileLinkClosed = Loc("%s: the link closed", "%s: 接続が切れました", "%s: spojení se uzavřelo")
    val fileNeverAsked = Loc(
        "%s: the watch never asked for it",
        "%s: 時計が要求しませんでした",
        "%s: hodinky si jej nevyžádaly",
    )
    val fileUnconfirmed = Loc(
        "%s: %d B sent, never confirmed",
        "%s: %d B 送信、確認なし",
        "%s: odesláno %d B, bez potvrzení",
    )
    val dictionary = Loc(
        "%d dictionary values (%d records; %d/%d classes answered%s)",
        "辞書の値 %d 件（記録 %d 件、分類 %d/%d が応答%s）",
        "hodnoty slovníku: %d (záznamů: %d; odpovědělo tříd: %d/%d%s)",
    )
    val dictionarySilent = Loc(
        "; the watch sent nothing on 0x34",
        "、時計は 0x34 で何も送らず",
        "; hodinky na 0x34 nic neposlaly",
    )
    val dictionaryHeard = Loc("; heard %s", "、受信 %s", "; zachyceno %s")
    val dictionaryFailed = Loc("dictionary: %s", "辞書: %s", "slovník: %s")
    val ecgFailed = Loc("ecg: %s", "心電図: %s", "EKG: %s")
    val ecgRecordings = Loc("%d ECG recordings", "心電図 %d 件", "záznamy EKG: %d")
    val satelliteFailed = Loc("satellite: %s", "衛星: %s", "satelity: %s")
    val satellite = Loc("satellite %s", "衛星 %s", "satelity: %s")
    val gnssBroadcast = Loc("broadcast", "放送暦", "vysílaná data")
    val gnssForecast = Loc("forecast", "予報暦", "předpověď")
    val gnssOther = Loc("other", "その他", "jiné")
    val gnssDeclined = Loc("%s declined", "%s は辞退", "%s: odmítnuto")
    val gnssNotTaken = Loc("%s not taken", "%s は受け取られず", "%s: nepřevzato")
    val gnssTaken = Loc("%s taken (%d KB)", "%s 受領（%d KB）", "%s: převzato (%d KB)")
    val gnssForecastHeld = Loc(
        "forecast held for the next build",
        "予報暦は次の生成まで保留",
        "předpověď podržena do příštího sestavení",
    )
    val gnssBroadcastDownloaded = Loc("broadcast downloaded", "放送暦を取得", "vysílaná data stažena")
    val gnssBroadcastKept = Loc(
        "broadcast kept, %d min old (download: %s)",
        "放送暦は手持ちを使用、%d 分前のもの（取得: %s）",
        "použita uložená vysílaná data, stará %d min (stažení: %s)",
    )
    val gnssNotRtcm = Loc("not RTCM", "RTCM ではない", "není RTCM")
    val gnssForecastTo = Loc("forecast to %s UTC", "予報暦は %s UTC まで", "předpověď do %s UTC")
    val gnssWentQuiet = Loc("the watch went quiet", "時計が黙りました", "hodinky se odmlčely")
    val gnssNotOffered = Loc(
        "asked for %s, not offered",
        "%s を要求されたが提示外",
        "vyžádán soubor %s, který nebyl nabídnut",
    )
    val probe = Loc(
        "of %d: refused [%s] · returned [%s]",
        "%d 件中: 拒否 [%s] · 取得 [%s]",
        "z %d: odmítnuto [%s] · vráceno [%s]",
    )
    val refusedRecords = Loc(
        "the watch refused %d record(s)",
        "時計が記録 %d 件を拒否しました",
        "hodinky odmítly záznamy: %d",
    )
    val uncleanSession = Loc(
        "\n\nThe previous watch session (opened %s) never closed — this app was " +
            "killed while holding the link, which is what leaves the watch refusing every later " +
            "connection. If it refuses now, restart the watch.",
        "\n\n前回の時計との接続（%s に開始）は閉じられませんでした — 接続を握ったままこのアプリが強制終了され、" +
            "そのために時計が以後の接続をすべて拒否します。今も拒否されるなら、時計を再起動してください。",
        "\n\nPředchozí relace s hodinkami (zahájená %s) nebyla nikdy ukončena — aplikace byla " +
            "ukončena, když držela spojení, a proto hodinky odmítají každé další připojení. " +
            "Pokud odmítají i nyní, restartujte je.",
    )
    val timedOutAfter = Loc("timed out after %ds", "%d秒で時間切れ", "časový limit vypršel po %d s")
    val cancelled = Loc("cancelled", "中止", "zrušeno")

    // --- watch faces ----------------------------------------------------------------------------

    val faceBadName = Loc(
        "%s is not <assetId>_<version>",
        "%s は「番号_版」の形の名前ではありません",
        "%s nemá tvar <assetId>_<version>",
    )
    val faceNoRecord = Loc(
        "missing %s beside the face — capture it with the file",
        "文字盤の横に %s がありません — 文字盤と一緒に取得してください",
        "vedle ciferníku chybí %s — pořiďte jej spolu se souborem",
    )
    val faceStillThere = Loc(
        "%s is still on the watch — nothing was installed",
        "%s がまだ時計に残っています — 何も入れていません",
        "%s je stále v hodinkách — nic se nenainstalovalo",
    )
    val faceShelf = Loc(" · %d faces, %d free", " · 文字盤 %d 枚、空き %d", " · ciferníků: %d, volno: %d")
    val faceNoMore = Loc(
        " — it takes no more faces until one is removed",
        " — 一つ外すまでこれ以上入りません",
        " — dokud některý neodeberete, další nepřijmou",
    )
    val faceOnWrist = Loc("%s already on the wrist", "%s はすでに表示中です", "%s už je zobrazen na zápěstí")
    val faceNowShowing = Loc(
        "%s was already on the watch — now showing",
        "%s はすでに時計にありました — 表示に切り替えました",
        "%s už v hodinkách byl — nyní je zobrazen",
    )
    val faceWouldNotShow = Loc(
        "%s is already on the watch, but it would not come to the front",
        "%s はすでに時計にありますが、前に出せませんでした",
        "%s už v hodinkách je, ale do popředí se jej přenést nepodařilo",
    )
    val faceNoRoom = Loc(
        "the watch has no room for %s — %d faces and no free slot",
        "時計に %s を入れる空きがありません — 文字盤 %d 枚で空き枠なし",
        "v hodinkách není pro %s místo — ciferníků: %d a žádná volná pozice",
    )
    val faceRefused = Loc(
        "the watch refused %s (error %d)",
        "時計が %s を拒否しました（拒否番号 %d）",
        "hodinky odmítly %s (chyba %d)",
    )
    val faceLinkClosed = Loc(
        "the link to the watch closed",
        "時計との接続が切れました",
        "spojení s hodinkami se uzavřelo",
    )
    val faceTookNothing = Loc(
        "the watch asked for %s and then took nothing",
        "時計は %s を要求した後、何も受け取りませんでした",
        "hodinky si vyžádaly %s a pak nic nepřevzaly",
    )
    val faceNeverAsked = Loc(
        "the watch never asked for %s",
        "時計が %s を要求しませんでした",
        "hodinky si %s nevyžádaly",
    )
    val faceInstalled = Loc("%s installed", "%s を入れました", "%s nainstalován")
    val faceStoppedAnswering = Loc(
        "the watch stopped answering %1\$ds ago, part way through %2\$s",
        "%2\$s の途中、%1\$d秒前から時計が応答しません",
        "hodinky přestaly odpovídat před %1\$d s, uprostřed přenosu %2\$s",
    )
    val faceTimedOut = Loc("timed out", "時間切れ", "časový limit vypršel")
}
