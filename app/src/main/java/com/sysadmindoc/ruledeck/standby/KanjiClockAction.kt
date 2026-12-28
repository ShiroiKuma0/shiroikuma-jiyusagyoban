package com.sysadmindoc.ruledeck.standby

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import java.time.LocalDateTime

/**
 * `datetime.kanji` — stores the texts of the kanji clock for this minute: the eighteen variables
 * `%DT_…` and `%ST_Batt…` of the project 「時間と日付」, as [StandbyKanji.variables] names them.
 *
 * It takes the place of the tasks `dt.calc.time`, `dt.calc.date` and `dt.batt` with their helper
 * `dt.numkanji`: some 215 interpreted steps a minute, of which most rewrote a value that had not
 * changed. Time and battery are read as those tasks read them — the phone's own clock and zone,
 * the charge from the battery's standing broadcast, "charging" as "a charger is connected".
 */
class KanjiClockAction : Action {
    override val id = "datetime.kanji"
    override val category = ActionCategory.VARIABLE

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val battery = ctx.app.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else 0
        val charging = (battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        val values = StandbyKanji.variables(LocalDateTime.now(), percent, charging)
        values.forEach { (name, value) -> ctx.variables.set(name, value) }
        ctx.logger("Kanji clock → ${values["DT_Timen"]}, ${values["DT_Daten"]}, ${values["ST_Batt"]}")
        return ActionResult.Success
    }
}
