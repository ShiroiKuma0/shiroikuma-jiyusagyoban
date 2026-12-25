package com.sysadmindoc.ruledeck.standby

import android.content.Context
import org.json.JSONObject

/**
 * Every setting of 常時表示, the always-on clock layer. The project's task 「常時表示の設定 -- [666][01]」
 * holds them as `Joji_*` variables and hands them over with the action `standby.config`; the layer
 * keeps its own copy in preferences, so that it comes up at screen-off without any task running.
 *
 * The keys of [fromArgs] are the argument names of `standby.config`. A key that is absent keeps the
 * value it had; a value that cannot be read keeps it too.
 */
data class StandbyConfig(
    /** The project's main switch: with it off the layer never comes up by itself. */
    val enabled: Boolean = false,
    /** [MODE_ALWAYS], [MODE_BLINK] (dark and lit in turns) or [MODE_DARK] (lit only on an event). */
    val mode: String = MODE_ALWAYS,
    /** [MODE_BLINK], and [MODE_DARK] while a notification is unread: seconds dark, seconds lit. */
    val darkSec: Int = 5,
    val litSec: Int = 5,
    /** How long the panel stays lit after a movement, a knock or a touch. */
    val moveLitSec: Int = 30,
    /** How long a new notification keeps the panel lit before dark and lit take turns. */
    val notifLitSec: Int = 60,
    /** The deviation of the accelerometer from its slow mean, in m/s², that counts as a movement. */
    val knock: Float = 0.5f,
    /** Follow the phone's rotation; off = always upright in portrait. */
    val rotate: Boolean = false,
    /**
     * Burn-in protection: [SHIFT_PARTS] (every part on its own, anywhere on the screen — the
     * default since 白い熊's decision of 2026-12-25), [SHIFT_BLOCK] (the whole picture moves),
     * [SHIFT_GROUPS] or [SHIFT_OFF].
     */
    val shift: String = SHIFT_PARTS,
    /** Minutes between two moves. */
    val shiftMin: Int = 1,
    /** The width of the time as a share of the screen's width, in percent — with [SHIFT_PARTS] its largest. */
    val timeWidth: Int = 100,
    /** [STYLE_FILLED] or [STYLE_OUTLINE] (traced: a fifth of the light, the default). */
    val style: String = STYLE_OUTLINE,
    val showDate: Boolean = true,
    val showBattery: Boolean = true,
    /** The four borders between the five brightness steps, in lux, rising. */
    val lux: List<Float> = listOf(10f, 50f, 300f, 2000f),
    /** The window's backlight in each of the five steps, in percent of the full backlight. */
    val backlight: List<Float> = listOf(1f, 2f, 4f, 15f, 60f),
    /** How strongly the yellow is drawn in each of the five steps, in percent. */
    val text: List<Float> = listOf(45f, 70f, 100f, 100f, 100f),
    /** The width of the flashing notification frame, in dp. */
    val frame: Int = 12,
    /** For how many seconds after a new notification the frame flashes — 0 = as long as it is unread. */
    val frameSec: Int = 60,
    /** The size of the notification's box under the clock, in percent of the largest. */
    val noticeSize: Int = 50,
    /** A touch on the lit clock raises the backlight to this many percent — 0 = a touch changes nothing. */
    val touchBacklight: Int = 40,
    /** … for this many seconds. */
    val touchSec: Int = 10,
    /** The brightness control: 暗 and 明 change the backlight of the step in force. */
    val levelBox: Boolean = true,
    /** Rules. */
    val faceDown: Boolean = true,
    val pocket: Boolean = true,
    val chargerLit: Boolean = true,
    val night: Boolean = false,
    /** The night window, minutes of the day. */
    val nightFrom: Int = 23 * 60,
    val nightTo: Int = 6 * 60,
    val nightMode: String = MODE_DARK,
    /** The fingerprint reader while the layer is up: [READER_ARMED] (by a movement) or [READER_ON]. */
    val reader: String = READER_ARMED,
    val armSec: Int = 10,
    /**
     * How the reader is switched while the clock is up — by an off-and-on of the screen that makes
     * EMUI read its switch: how long the screen stays off, in ms …
     */
    val armBlinkMs: Int = 150,
    /** … and when the switch is written: [WRITE_BEFORE] the off-and-on, or [WRITE_ASLEEP], in its middle. */
    val armWrite: String = WRITE_BEFORE,
    /** Write down every minute what was drawn and where (the wear record). */
    val record: Boolean = false,
) {
    fun toJson(): String = JSONObject().apply {
        put("enabled", enabled); put("mode", mode); put("dark_sec", darkSec); put("lit_sec", litSec)
        put("move_lit_sec", moveLitSec); put("notif_lit_sec", notifLitSec); put("knock", knock.toDouble())
        put("rotate", rotate); put("shift", shift); put("shift_min", shiftMin); put("time_width", timeWidth)
        put("style", style); put("show_date", showDate); put("show_battery", showBattery)
        put("lux", lux.joinToString(",")); put("backlight", backlight.joinToString(","))
        put("text", text.joinToString(",")); put("frame", frame); put("frame_sec", frameSec)
        put("notice_size", noticeSize); put("touch_backlight", touchBacklight)
        put("touch_sec", touchSec); put("level_box", levelBox); put("face_down", faceDown)
        put("pocket", pocket); put("charger_lit", chargerLit); put("night", night)
        put("night_from", minutesToClock(nightFrom)); put("night_to", minutesToClock(nightTo))
        put("night_mode", nightMode); put("reader", reader); put("arm_sec", armSec)
        put("arm_blink_ms", armBlinkMs); put("arm_write", armWrite); put("record", record)
    }.toString()

    companion object {
        const val MODE_ALWAYS = "always"
        const val MODE_BLINK = "blink"
        const val MODE_DARK = "dark"
        const val SHIFT_OFF = "off"
        const val SHIFT_BLOCK = "block"
        const val SHIFT_GROUPS = "groups"
        const val SHIFT_PARTS = "parts"
        const val STYLE_FILLED = "filled"
        const val STYLE_OUTLINE = "outline"
        const val READER_ARMED = "armed"
        const val READER_ON = "on"
        const val WRITE_BEFORE = "before"
        const val WRITE_ASLEEP = "asleep"

        /** The argument names of `standby.config`, in the order the editor shows them. */
        val KEYS = listOf(
            "enabled", "mode", "dark_sec", "lit_sec", "move_lit_sec", "notif_lit_sec", "knock", "rotate",
            "shift", "shift_min", "time_width", "style", "show_date", "show_battery", "lux", "backlight",
            "text", "frame", "frame_sec", "notice_size", "touch_backlight", "touch_sec", "level_box", "face_down", "pocket", "charger_lit", "night", "night_from", "night_to",
            "night_mode", "reader", "arm_sec", "arm_blink_ms", "arm_write", "record",
        )

        private const val PREFS = "standby"
        private const val KEY = "config"

        /** [base] with every readable value of [args] laid over it. */
        fun fromArgs(args: Map<String, String>, base: StandbyConfig = StandbyConfig()): StandbyConfig {
            fun text(key: String): String? = args[key]?.trim()?.takeIf { it.isNotEmpty() && !it.startsWith("%") }
            fun flag(key: String, old: Boolean): Boolean = when (text(key)?.lowercase()) {
                null -> old
                "1", "true", "on", "yes" -> true
                "0", "false", "off", "no" -> false
                else -> old
            }
            fun int(key: String, old: Int, range: IntRange): Int =
                text(key)?.toDoubleOrNull()?.toInt()?.coerceIn(range) ?: old
            fun float(key: String, old: Float, low: Float, high: Float): Float =
                text(key)?.replace(',', '.')?.toFloatOrNull()?.coerceIn(low, high) ?: old
            fun choice(key: String, old: String, vararg allowed: String): String =
                text(key)?.lowercase()?.takeIf { it in allowed } ?: old
            fun list(key: String, old: List<Float>, size: Int, low: Float, high: Float): List<Float> {
                val parts = text(key)?.split(',', ';', ' ')?.filter { it.isNotBlank() } ?: return old
                val values = parts.map { it.toFloatOrNull() ?: return old }
                return if (values.size == size) values.map { it.coerceIn(low, high) } else old
            }
            fun clock(key: String, old: Int): Int = text(key)?.let(::clockToMinutes) ?: old
            return base.copy(
                enabled = flag("enabled", base.enabled),
                mode = choice("mode", base.mode, MODE_ALWAYS, MODE_BLINK, MODE_DARK),
                darkSec = int("dark_sec", base.darkSec, 1..3600),
                litSec = int("lit_sec", base.litSec, 1..3600),
                moveLitSec = int("move_lit_sec", base.moveLitSec, 1..3600),
                notifLitSec = int("notif_lit_sec", base.notifLitSec, 0..3600),
                knock = float("knock", base.knock, 0.05f, 20f),
                rotate = flag("rotate", base.rotate),
                shift = choice("shift", base.shift, SHIFT_OFF, SHIFT_BLOCK, SHIFT_GROUPS, SHIFT_PARTS),
                shiftMin = int("shift_min", base.shiftMin, 1..120),
                timeWidth = int("time_width", base.timeWidth, 30..100),
                style = choice("style", base.style, STYLE_FILLED, STYLE_OUTLINE),
                showDate = flag("show_date", base.showDate),
                showBattery = flag("show_battery", base.showBattery),
                lux = list("lux", base.lux, 4, 0f, 200_000f).sorted(),
                backlight = list("backlight", base.backlight, 5, 0f, 100f),
                text = list("text", base.text, 5, 5f, 100f),
                frame = int("frame", base.frame, 0..80),
                frameSec = int("frame_sec", base.frameSec, 0..86_400),
                noticeSize = int("notice_size", base.noticeSize, 20..100),
                touchBacklight = int("touch_backlight", base.touchBacklight, 0..100),
                touchSec = int("touch_sec", base.touchSec, 1..600),
                levelBox = flag("level_box", base.levelBox),
                faceDown = flag("face_down", base.faceDown),
                pocket = flag("pocket", base.pocket),
                chargerLit = flag("charger_lit", base.chargerLit),
                night = flag("night", base.night),
                nightFrom = clock("night_from", base.nightFrom),
                nightTo = clock("night_to", base.nightTo),
                nightMode = choice("night_mode", base.nightMode, MODE_ALWAYS, MODE_BLINK, MODE_DARK),
                reader = choice("reader", base.reader, READER_ARMED, READER_ON),
                armSec = int("arm_sec", base.armSec, 2..600),
                armBlinkMs = int("arm_blink_ms", base.armBlinkMs, 0..3000),
                armWrite = choice("arm_write", base.armWrite, WRITE_BEFORE, WRITE_ASLEEP),
                record = flag("record", base.record),
            )
        }

        fun fromJson(json: String?): StandbyConfig {
            if (json.isNullOrBlank()) return StandbyConfig()
            val o = runCatching { JSONObject(json) }.getOrNull() ?: return StandbyConfig()
            val args = HashMap<String, String>()
            for (key in o.keys()) args[key] = o.opt(key)?.toString() ?: continue
            return fromArgs(args)
        }

        fun load(context: Context): StandbyConfig =
            fromJson(context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null))

        fun save(context: Context, config: StandbyConfig) {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY, config.toJson()).apply()
        }

        private const val TUNED = "tuned"

        /**
         * The backlight levels as 白い熊 set them on the clock itself with 暗 and 明 — kept beside
         * the settings, and valid for as long as the settings' own levels are [base]: a change in
         * 「常時表示の設定 -- [666][01]」 starts from its numbers again.
         */
        fun loadTuned(context: Context, base: List<Float>): List<Float>? {
            val stored = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getString(TUNED, null) ?: return null
            val parts = stored.split('|')
            if (parts.size != 2 || parts[0] != base.joinToString(",")) return null
            val values = parts[1].split(',').map { it.toFloatOrNull() ?: return null }
            return values.takeIf { it.size == base.size }
        }

        fun saveTuned(context: Context, base: List<Float>, values: List<Float>) {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(TUNED, base.joinToString(",") + "|" + values.joinToString(",")).apply()
        }

        /** "23:00" → 1380; null when it is no time of day. */
        fun clockToMinutes(text: String): Int? {
            val parts = text.trim().split(':', '.', '：')
            if (parts.size != 2) return null
            val h = parts[0].trim().toIntOrNull() ?: return null
            val m = parts[1].trim().toIntOrNull() ?: return null
            return if (h in 0..23 && m in 0..59) h * 60 + m else null
        }

        fun minutesToClock(minutes: Int): String = "%02d:%02d".format(minutes / 60 % 24, minutes % 60)
    }
}
