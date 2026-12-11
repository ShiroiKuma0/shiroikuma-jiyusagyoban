package com.sysadmindoc.ruledeck.ui.charts.compare

import com.sysadmindoc.ruledeck.ui.charts.Loc

/** Every string 「バンド比較」 shows, in both languages. `Loc` is (en, ja) — English first. */
object CompareText {

    val title = Loc("Two devices, side by side", "二台を並べて", "Dvě zařízení vedle sebe")

    val about = Loc(
        "Huawei on top, the Hume band below, on one shared time axis and one shared " +
            "scale. The device is shown by which track a reading is on and whether its mark is filled " +
            "— never by colour, which belongs to the metric.",
        "上が Huawei、下が Hume。時間軸も目盛りも共通。" +
            "どちらの機器かは**段**と**印の塗り**で示す — 色は指標のものなので、機器には使わない。",
            "Huawei nahoře, náramek Hume dole, na jedné společné časové ose a jednom společném měřítku. " +
                "Zařízení se pozná podle stopy, na které hodnota leží, a podle toho, zda je její značka " +
                "vyplněná — nikdy podle barvy, ta patří metrice.",
    )

    val neverPooled = Loc(
        "The two are never averaged together. The only figure derived from both is a signed " +
            "difference, and a minute that only one device recorded stays a minute only one device " +
            "recorded — it is counted, not hidden.",
        "二台を平均することはしない。両方から作る数は符号つきの差だけ。" +
            "片方しか測っていない分はそのまま片方のものとして数える — 消さない。",
            "Obě zařízení se nikdy neprůměrují dohromady. Jediný údaj odvozený z obou je rozdíl se " +
                "znaménkem a minuta, kterou zaznamenalo jen jedno zařízení, zůstává minutou jen jednoho " +
                "zařízení — započítá se, neskryje se.",
    )

    val loading = Loc("Reading both tables…", "両方の記録を読んでいる…", "Načítání obou tabulek…")

    val noData = Loc(
        "Neither device has anything in this window.",
        "この範囲はどちらの機器にも記録が無い。",
        "V tomto okně nemá žádné zařízení nic.",
    )
}
