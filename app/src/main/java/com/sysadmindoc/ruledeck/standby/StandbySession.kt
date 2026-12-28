package com.sysadmindoc.ruledeck.standby

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.SystemClock
import com.sysadmindoc.ruledeck.core.engine.variables.PersistentGlobalScope
import java.time.LocalDateTime
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * One showing of 常時表示, from the window coming up to its leaving: everything that changes the
 * picture or the panel while the clock is up.
 *
 *  - the minute: new texts, a new place, a row in the wear record;
 *  - the light sensor: one of five brightness steps, for the window's backlight and the yellow;
 *  - the accelerometer: movement (lights a dark panel, arms the fingerprint reader) and lying
 *    face down; the proximity sensor: a pocket;
 *  - the unread notifications of 通知明滅 (`%Tsuchi_Lit`), read when a variable is written;
 *  - [StandbyModeController], which makes "lit or dark, reader armed or not" out of all of it.
 *
 * Runs on the main thread, except for the sensors: their readings are judged on a thread of their
 * own, and only what changes something — a movement, a turn, a cover, another brightness step —
 * is handed over. (On this phone every listener gets its readings at the fastest rate any app has
 * asked for, whatever rate it asked for itself.) The phone is awake the whole time (the window's
 * wakelock), so a plain Handler keeps time.
 */
class StandbySession(
    private val activity: StandbyActivity,
    private val view: StandbyClockView,
    config: StandbyConfig,
) {
    /** The settings in force; replaced by [reconfigure] when `standby.config` runs while the clock is up. */
    private var config: StandbyConfig = config

    private val context: Context = activity.applicationContext
    private val handler = Handler(Looper.getMainLooper())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var noticeWatch: Job? = null
    private val sensors = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private var controller = StandbyModeController(config)

    /** Fed on the sensors' thread; replaced, ready fed, by [reconfigure]. */
    @Volatile private var brightness = StandbyBrightness(config.lux)
    private var record = if (config.record) StandbyRecord(context) else null

    // The light every area has received (StandbyDose): the picture now standing, the weight it is
    // shown with, and for how long it has been lit so far.
    private var dose: StandbyDose? = null
    private var doseCoverage: ByteArray? = null
    private var doseWeight = 0f
    private var doseSince = 0L
    private var doseLitMs = 0L

    /** The backlight of the five steps: the settings' own, or what 暗 and 明 have made of them. */
    private val levels: MutableList<Float> =
        (StandbyConfig.loadTuned(context, config.backlight) ?: config.backlight).toMutableList()

    private val startedAt = SystemClock.elapsedRealtime()
    private var running = false
    private var covered = false

    // What the mode controller is fed with.
    private var lastMoveMs = 0L
    private var lastTouchMs = 0L
    private var lastDoubleTapMs = 0L
    private var unreadSinceMs = 0L
    private var faceDown = false
    private var pocket = false
    private var charging = false
    private var battery = 100

    // What is in force now.
    private var lit = true
    // The lock has just started the reader, and for the first seconds it is left on.
    private var readerOn = true
    private val graceUntil = System.currentTimeMillis() + config.armSec * 1000L
    private var mode = config.mode

    // Written on the main thread, read on the sensors' as well.
    @Volatile private var step = 0
    // Written on the sensors' thread.
    @Volatile private var lux = Float.NaN
    private var boostUntil = 0L
    private var touchUntil = 0L

    // The notifications.
    private var notices: List<StandbyClockView.Notice> = emptyList()
    private var noticeKey = ""
    private var flashStart = 0L
    // Until when the frame flashes: a while after the newest notification, then the box alone.
    private var frameUntil = 0L

    // ---- the sensors -------------------------------------------------------------------------------

    private val motion = StandbyMotion()
    private var motionThread: HandlerThread? = null

    /** Read on the accelerometer's thread. */
    @Volatile private var threshold = config.knock

    private val accelerometer = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val values = event.values
            // The first moments belong to the hand that has just locked the phone and put it down.
            val settled = SystemClock.elapsedRealtime() - startedAt >= SETTLE_MS
            val what = motion.feed(event.timestamp, values[0], values[1], values[2], threshold, settled)
            if (what == 0) return
            val down = motion.faceDown
            handler.post {
                if (!running) return@post
                if (what and StandbyMotion.MOVED != 0) {
                    lastMoveMs = System.currentTimeMillis()
                    evaluate("move")
                }
                if (what and StandbyMotion.TURNED != 0 && down != faceDown) {
                    faceDown = down
                    evaluate(if (down) "face down" else "face up")
                }
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private val proximity = object : SensorEventListener {
        private var seen = false

        override fun onSensorChanged(event: SensorEvent) {
            val near = event.values[0] < minOf(event.sensor.maximumRange, 5f)
            if (near == seen) return
            seen = near
            handler.post {
                if (!running || near == pocket) return@post
                pocket = near
                evaluate(if (near) "covered" else "uncovered")
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    /**
     * Every light sensor is listened to, and the one that keeps talking is believed: folded, the Mate
     * XT's first light sensor hands out one stale value and then stays silent, while another one
     * (`als_…`) is the live one.
     */
    private val lightCounts = HashMap<Sensor, Int>()
    private val light = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val count = (lightCounts[event.sensor] ?: 0) + 1
            lightCounts[event.sensor] = count
            val most = lightCounts.values.max()
            if (count < most && !(most == 1 && event.sensor.name.startsWith("als", ignoreCase = true))) return
            val reading = event.values[0]
            lux = reading
            val next = brightness.step(reading)
            if (next == step) return
            handler.post {
                if (!running || next == step) return@post
                step = next
                if (lit) applyBrightness()
            }
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private val power = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) = readBattery(intent)
    }

    private fun readBattery(intent: Intent?) {
        intent ?: return
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val percent = if (level >= 0 && scale > 0) level * 100 / scale else battery
        // EXTRA_PLUGGED alone: Huawei keeps "charging" up for a while after the cable is gone.
        val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) != 0
        val changed = plugged != charging
        val redraw = percent != battery
        battery = percent
        charging = plugged
        if (!running) return
        if (changed) evaluate(if (plugged) "charger" else "off the charger")
        if (redraw || changed) picture(if (changed) "charger" else "battery")
    }

    // ---- start and stop ----------------------------------------------------------------------------

    fun start() {
        if (running) return
        // The phone was in the hand a moment ago: without this the dark modes switched the panel
        // off at the first decision and a movement lit it again at once (seen 2026-12-24, 22:40).
        lastMoveMs = System.currentTimeMillis()
        // Read before the session runs: the first reading only fills the battery in. The first
        // picture is the one below — not a picture of its own for the battery.
        readBattery(context.registerReceiver(power, IntentFilter(Intent.ACTION_BATTERY_CHANGED)))
        running = true
        // One thread for all three sensors; the main thread hears of a change only.
        val thread = HandlerThread("standby-motion").apply { start() }
        motionThread = thread
        val onThread = Handler(thread.looper)
        sensors.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensors.registerListener(accelerometer, it, StandbyMotion.PERIOD_US, onThread)
        }
        sensors.getDefaultSensor(Sensor.TYPE_PROXIMITY)?.let {
            sensors.registerListener(proximity, it, SensorManager.SENSOR_DELAY_NORMAL, onThread)
        }
        sensors.getSensorList(Sensor.TYPE_LIGHT).forEach {
            sensors.registerListener(light, it, SensorManager.SENSOR_DELAY_NORMAL, onThread)
        }
        note("up", "reader ${if (readerOn) "on" else "off"}, bridge ${if (StandbyBridge.ready) "ready" else "absent"}")
        picture("start")
        applyBrightness()
        // The first decision waits until the window has woken the screen: a panel switched dark
        // before that would be lit again by the wake itself.
        handler.postDelayed({ evaluate("start") }, FIRST_DECISION_MS)
        handler.postDelayed(minute, untilNextMinute())
        watchNotices()
        handler.postDelayed(lockWatch, LOCK_WATCH_FAST_MS)
    }

    // ---- the unlock --------------------------------------------------------------------------------

    private val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? android.app.KeyguardManager
    private var wasLocked = false

    /**
     * Asks the system itself whether the phone is still locked, instead of waiting for USER_PRESENT
     * alone: a finger can open the phone behind our window without that broadcast ever coming. Only
     * a phone that was seen locked can be seen unlocked — “Show now” runs on an open phone.
     *
     * Four times a second while the reader listens, since that is when a finger can open the phone;
     * with the reader off only now and then, as a net under the broadcast.
     */
    private val lockWatch = object : Runnable {
        override fun run() {
            if (!running) return
            val locked = runCatching { keyguard?.isKeyguardLocked }.getOrNull()
            if (locked == true) wasLocked = true
            if (locked == false && wasLocked) {
                StandbyController.unlockSeen()
                return
            }
            val readerLive = readerOn || config.reader != StandbyConfig.READER_ARMED
            handler.postDelayed(this, if (readerLive) LOCK_WATCH_FAST_MS else LOCK_WATCH_SLOW_MS)
        }
    }

    fun stop(reason: String) {
        if (!running) return
        running = false
        handler.removeCallbacksAndMessages(null)
        sensors.unregisterListener(accelerometer)
        motionThread?.quitSafely()
        motionThread = null
        sensors.unregisterListener(proximity)
        sensors.unregisterListener(light)
        runCatching { context.unregisterReceiver(power) }
        noticeWatch?.cancel()
        scope.cancel()
        settleDose()
        dose?.save()
        note("gone", reason)
    }

    /** What the picture now standing has given so far goes into the sums; the count starts again. */
    private fun settleDose() {
        val now = SystemClock.elapsedRealtime()
        val coverage = doseCoverage
        if (coverage != null) {
            val ms = doseLitMs + if (lit) now - doseSince else 0L
            // A picture never stands longer than a move and a minute: a longer span is a sleep.
            val most = (config.shiftMin.coerceAtLeast(1) + 1) * 60_000L
            dose?.add(coverage, ms.coerceIn(0L, most) / 60_000f, doseWeight)
        }
        doseLitMs = 0L
        doseSince = now
    }

    /** A new picture stands: the old one is settled, and the new one counted from now. */
    private fun snapshotDose() {
        if (view.mapWanted || view.width <= 0 || view.height <= 0) return
        val columns = (view.width + StandbyDose.CELL - 1) / StandbyDose.CELL
        val rows = (view.height + StandbyDose.CELL - 1) / StandbyDose.CELL
        settleDose()
        var sums = dose
        if (sums == null || sums.columns != columns || sums.rows != rows) {
            // Another screen — the phone was folded or unfolded: it has sums of its own.
            sums?.save()
            sums = StandbyDose.open(context, view.width, view.height)
            dose = sums
        }
        doseCoverage = view.coverage(StandbyDose.CELL)?.takeIf { it.size == columns * rows }
    }

    /**
     * New settings while the clock is up (`standby.config`): taken where the clock stands, without
     * its leaving — the mode, the times, the brightness steps, the look. Only the first seconds
     * with the reader on ([graceUntil]) stay as they began.
     */
    fun reconfigure(next: StandbyConfig) {
        if (!running || next == config) return
        // A reader that is off now and is to stay on from here: switched on by the old rule first —
        // under the new one nothing would touch it any more.
        if (next.reader != StandbyConfig.READER_ARMED) setReader(true, "settings")
        config = next
        threshold = next.knock
        controller = StandbyModeController(next)
        // Fed here with the reading in force, and only then handed to the sensors' thread.
        val steps = StandbyBrightness(next.lux)
        val reading = lux
        if (!reading.isNaN()) step = steps.step(reading)
        brightness = steps
        record = if (next.record) record ?: StandbyRecord(context) else null
        levels.clear()
        levels += StandbyConfig.loadTuned(context, next.backlight) ?: next.backlight
        picture("settings")
        if (lit) applyBrightness()
        evaluate("settings")
        note("settings", "taken while up")
    }

    /**
     * A touch on the lit panel: arms the reader and changes nothing on the screen — a finger that
     * only brushes the clock must not light it up (白い熊, 2026-12-26). It never leaves the clock.
     */
    fun onTouch() {
        lastTouchMs = System.currentTimeMillis()
        evaluate("touch")
    }

    /** A double tap on the lit panel: keeps a blinking clock lit, and makes the clock bright. */
    fun onDoubleTap() {
        lastDoubleTapMs = System.currentTimeMillis()
        // The clock is made bright for a while: at the room's own step a notification in a dark
        // colour is hard to read (白い熊, 2026-12-24).
        if (config.touchBacklight > 0) {
            val fresh = SystemClock.elapsedRealtime() >= touchUntil
            touchUntil = SystemClock.elapsedRealtime() + config.touchSec * 1000L
            handler.removeCallbacks(dimAgain)
            handler.postDelayed(dimAgain, config.touchSec * 1000L + 50L)
            if (lit) applyBrightness()
            if (fresh) note("double tap", "bright for ${config.touchSec} s")
        }
        evaluate("double tap")
    }

    private val dimAgain = Runnable { if (running && lit) applyBrightness() }

    /**
     * 暗 (−1) or 明 (+1) in the small box: the backlight of the step in force goes one notch down
     * or up — a fifth of its value — and stays there. Nothing else happens: no bright spell, no
     * arming. Every change is written down with the light it was made in.
     */
    fun onLevel(direction: Int) {
        val index = step.coerceIn(0, levels.size - 1)
        val old = levels[index]
        val moved = if (direction < 0) minOf(old * 0.8f, old - 0.1f) else maxOf(old * 1.25f, old + 0.1f)
        val next = Math.round(moved.coerceIn(0.5f, 100f) * 10f) / 10f
        if (next == old) return
        levels[index] = next
        StandbyConfig.saveTuned(context, config.backlight, levels)
        touchUntil = 0L
        handler.removeCallbacks(dimAgain)
        if (lit) applyBrightness()
        note("level", "step ${index + 1}: $old → $next %")
    }

    /**
     * Something else stands in front of the clock (a call, an alarm) or has left again. Whatever it
     * is must be seen, so the panel is lit while the clock is not in front.
     */
    fun onCovered(now: Boolean) {
        if (covered == now) return
        covered = now
        evaluate(if (now) "covered by another window" else "in front again")
    }

    // ---- lit or dark, reader on or off -------------------------------------------------------------

    private val again = Runnable { evaluate("time") }

    private fun evaluate(reason: String) {
        if (!running) return
        handler.removeCallbacks(again)
        val now = System.currentTimeMillis()
        val time = LocalDateTime.now()
        val out = controller.evaluate(
            StandbyModeController.Inputs(
                nowMs = now, minuteOfDay = time.hour * 60 + time.minute, lastMoveMs = lastMoveMs,
                lastTouchMs = lastTouchMs, lastDoubleTapMs = lastDoubleTapMs, unreadSinceMs = unreadSinceMs, faceDown = faceDown,
                covered = pocket, charging = charging,
            ),
        )
        mode = out.mode
        // Dark needs the bridge; and nothing is ever dark behind somebody else's window.
        setLit(out.lit || covered || !StandbyBridge.ready, reason)
        // Right after the clock has come up the reader stays on: the phone was in the hand a moment ago.
        setReader(out.readerArmed || now < graceUntil, reason)
        val next = if (now < graceUntil) minOf(out.nextChangeMs, graceUntil + 20L) else out.nextChangeMs
        if (next != Long.MAX_VALUE) {
            handler.postDelayed(again, (next - now).coerceIn(50L, 3_600_000L))
        }
    }

    private fun setLit(want: Boolean, reason: String) {
        if (want == lit) return
        // The light record counts lit time only.
        val now = SystemClock.elapsedRealtime()
        if (want) doseSince = now else doseLitMs += now - doseSince
        lit = want
        if (want) {
            view.blank = false
            picture("lit")
            applyBrightness()
            StandbyBridge.panel(true)
        } else {
            StandbyBridge.panel(false) { worked ->
                // A panel that would not go dark keeps its picture.
                if (worked && running && !lit) { view.blank = true; view.invalidate() }
            }
        }
        note(if (want) "lit" else "dark", reason)
    }

    private fun setReader(want: Boolean, reason: String) {
        if (config.reader != StandbyConfig.READER_ARMED || !StandbyBridge.ready || want == readerOn) return
        readerOn = want
        // The blink is a sleep and a wake a moment apart; the controller must not take it for the
        // power key.
        StandbyController.expectBlink(config.armBlinkMs.toLong())
        StandbyBridge.reader(want, config.armBlinkMs, config.armWrite == StandbyConfig.WRITE_BEFORE) { worked, answer ->
            StandbyController.expectBlink()
            if (running) note(if (worked) "reader" else "reader failed", "${if (want) "on" else "off"}: $answer")
            // What the fingerprint service itself says, once the wake has settled.
            if (running && worked) handler.postDelayed({
                StandbyBridge.listening { heard -> if (running) note("listening", "$heard; wanted ${if (want) "yes" else "no"}") }
            }, LISTEN_CHECK_MS)
            // A watch on the slow beat is brought to the fast one.
            if (want) { handler.removeCallbacks(lockWatch); handler.postDelayed(lockWatch, LOCK_WATCH_FAST_MS) }
            // The blink's wake lights the panel by the ordinary way, and may do so a moment after
            // the bridge has put it dark again: a dark clock is made dark once more.
            if (!lit) handler.postDelayed({ if (running && !lit) StandbyBridge.panel(false) }, 600)
        }
        note(
            if (want) "arm" else "disarm",
            "$reason; up ${(SystemClock.elapsedRealtime() - startedAt) / 1000} s; locked ${keyguard?.isKeyguardLocked}/${keyguard?.isDeviceLocked}",
        )
    }

    // ---- the picture -------------------------------------------------------------------------------

    private val minute = object : Runnable {
        override fun run() {
            if (!running) return
            picture("minute")
            handler.postDelayed(this, untilNextMinute())
        }
    }

    private fun untilNextMinute(): Long = 60_000L - System.currentTimeMillis() % 60_000L + 40L

    private fun picture(reason: String) {
        val now = System.currentTimeMillis()
        val minutes = (now + java.util.TimeZone.getDefault().getOffset(now)) / 60_000L
        view.config = config
        view.texts = StandbyKanji.texts(LocalDateTime.now(), battery)
        view.charging = charging
        view.move = minutes / config.shiftMin.coerceAtLeast(1)
        view.place = StandbyShift.place(config.shift, view.move, minutes / 60L)
        view.blank = !lit
        view.invalidate()
        if (lit) noteDrawn(reason, 0)
    }

    /**
     * The wear record's row for a picture — written after the draw, so that it holds what was really
     * drawn. Right after the window has come up nothing is laid out yet: asked again a few times.
     */
    private fun noteDrawn(reason: String, tries: Int) {
        // One row per picture that stands: a picture replaced before its row was written — the
        // start, then a notification a moment later, while the window is still being laid out —
        // leaves its row to the one that replaced it. (Until 1.6.0+010 each wrote its own, and the
        // same picture stood in the record two or three times within a second.)
        drawNote?.let(handler::removeCallbacks)
        val row = Runnable {
            drawNote = null
            if (!running || !lit) return@Runnable
            if (view.width > 0 && view.drawn.isNotEmpty()) {
                if (record != null) note("draw", StandbyRecord.lines(view.drawn) + if (reason == "minute") "" else "  ($reason)")
                snapshotDose()
            } else if (tries < 6) {
                noteDrawn(reason, tries + 1)
            }
        }
        drawNote = row
        handler.postDelayed(row, if (tries == 0) 120L else 500L)
    }

    /** The row still to be written for the picture now standing. */
    private var drawNote: Runnable? = null

    private fun applyBrightness() {
        val boosted = if (SystemClock.elapsedRealtime() < boostUntil) minOf(step + 1, levels.size - 1) else step
        val index = boosted.coerceIn(0, levels.size - 1)
        val touched = SystemClock.elapsedRealtime() < touchUntil
        val backlight = when {
            // The wear map is looked at, not lived with: bright enough to read.
            view.mapWanted -> maxOf(levels[index], MAP_BACKLIGHT)
            touched -> maxOf(levels[index], config.touchBacklight.toFloat())
            else -> levels[index]
        }
        // The box shows the level of the step in force, not a passing bright spell.
        val shown = levels[step.coerceIn(0, levels.size - 1)]
        if (shown != view.level) {
            view.level = shown
            view.invalidate()
        }
        activity.setBacklight(backlight / 100f)
        val strength = if (touched) 1f else config.text[index.coerceAtMost(config.text.size - 1)] / 100f
        // The light record: what stood so far is counted with the old weight, the rest with the new.
        val weight = backlight * strength
        if (weight != doseWeight) {
            settleDose()
            doseWeight = weight
        }
        if (strength != view.strength) {
            view.strength = strength
            view.invalidate()
        }
    }

    private fun note(event: String, detail: String) {
        val index = step.coerceIn(0, levels.size - 1)
        record?.write(
            event, "${view.width}x${view.height}", mode, lit, step, if (lux.isNaN()) -1f else lux,
            levels[index], view.strength, detail,
        )
    }

    // ---- the notifications of 通知明滅 ----------------------------------------------------------------

    /**
     * `%Tsuchi_Lit` is read when a variable has been written, and no more than a few times a second
     * — not every three seconds around the clock, as it was until 1.7.6+000. The one variable is
     * read by its name; the table of all of them is not built for it.
     */
    private fun watchNotices() {
        noticeWatch = scope.launch {
            var last: String? = null
            PersistentGlobalScope.revision.collect {
                val raw = PersistentGlobalScope.anyByName(NOTICES).orEmpty()
                if (raw != last) {
                    last = raw
                    handler.post { if (running) unread(raw) }
                }
                delay(NOTICE_GAP_MS)
            }
        }
    }

    private fun unread(raw: String) {
        if (raw == noticeKey) return
        val before = notices
        noticeKey = raw
        notices = parse(raw)
        val fresh = notices.firstOrNull { it !in before }
        if (notices.isEmpty()) {
            unreadSinceMs = 0L
            handler.removeCallbacks(flash)
            // Nothing before and nothing now — the first reading of an empty list: the picture stands.
            if (before.isEmpty()) return
            view.notice = null
            view.frameOn = false
            picture("read")
        } else {
            if (fresh != null) {
                unreadSinceMs = System.currentTimeMillis()
                // On arrival one brightness step up for a few seconds, the newcomer first.
                boostUntil = SystemClock.elapsedRealtime() + BOOST_MS
                frameUntil = if (config.frameSec <= 0) Long.MAX_VALUE else SystemClock.elapsedRealtime() + config.frameSec * 1000L
                notices = listOf(fresh) + notices.filter { it != fresh }
                handler.postDelayed({ if (running && lit) applyBrightness() }, BOOST_MS + 50)
            }
            flashStart = SystemClock.elapsedRealtime()
            handler.removeCallbacks(flash)
            flash.run()
            if (lit) {
                applyBrightness()
                if (fresh != null) picture("notification")
            }
        }
        evaluate(if (fresh != null) "notification" else "notifications changed")
    }

    /**
     * The frame flashes once in two seconds; every third flash the next unread app takes its turn.
     * Once the frame has stopped flashing the timer keeps the turns only, and with one unread app
     * it ends ([flashBeatMs]).
     */
    private val flash = object : Runnable {
        override fun run() {
            if (!running || notices.isEmpty()) return
            val elapsed = SystemClock.elapsedRealtime() - flashStart
            val flashing = SystemClock.elapsedRealtime() < frameUntil
            val tick = elapsed / FLASH_MS
            val notice = notices[((tick / FLASH_TURN) % notices.size).toInt()]
            val on = flashing && tick % 2 == 0L
            if (notice != view.notice || on != view.frameOn) {
                view.notice = notice
                view.frameOn = on
                if (lit) view.invalidate()
            }
            flashBeatMs(elapsed, flashing, notices.size)?.let { handler.postDelayed(this, it) }
        }
    }

    private companion object {
        const val SETTLE_MS = 1_500L
        const val FIRST_DECISION_MS = 1_200L
        const val NOTICES = "Tsuchi_Lit"
        const val NOTICE_GAP_MS = 300L
        const val LOCK_WATCH_FAST_MS = 250L
        private const val MAP_BACKLIGHT = 40f
        const val LOCK_WATCH_SLOW_MS = 5_000L
        const val LISTEN_CHECK_MS = 500L
        const val BOOST_MS = 8_000L

        /** `%Tsuchi_Lit`: one line per unread app, `package=:=#RRGGBB=:=title=:=body`. */
        fun parse(raw: String): List<StandbyClockView.Notice> = raw.lineSequence().mapNotNull { line ->
            val parts = line.split("=:=")
            if (parts.size < 2 || parts[0].isBlank() || parts[0].startsWith("%")) return@mapNotNull null
            val color = runCatching { Color.parseColor(parts[1].trim()) }.getOrDefault(Color.YELLOW)
            StandbyClockView.Notice(
                packageName = parts[0].trim(), color = color,
                title = parts.getOrElse(2) { "" }.takeUnless { it.startsWith("%") }.orEmpty(),
                body = parts.drop(3).joinToString("=:=").takeUnless { it.startsWith("%") }.orEmpty(),
            )
        }.toList()
    }
}

/** Half a flash of the notification frame: on for this long, off for this long. */
internal const val FLASH_MS = 1_000L

/** After this many half flashes the next unread app takes its turn in the box. */
internal const val FLASH_TURN = 6

/**
 * When the flash timer of the clock is wanted next, [elapsedMs] after the newest notification —
 * or null when it is not wanted again: every half flash while the frame is [flashing]; after that
 * only when the next app takes its turn; and with one app in the box not at all.
 */
internal fun flashBeatMs(elapsedMs: Long, flashing: Boolean, apps: Int): Long? {
    val beat = when {
        flashing -> FLASH_MS
        apps > 1 -> FLASH_MS * FLASH_TURN
        else -> return null
    }
    return beat - elapsedMs % beat + 5
}
