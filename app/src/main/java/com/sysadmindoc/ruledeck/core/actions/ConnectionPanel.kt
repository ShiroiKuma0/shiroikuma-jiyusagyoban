package com.sysadmindoc.ruledeck.core.actions

import android.bluetooth.BluetoothManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.net.wifi.WifiManager
import android.os.PersistableBundle
import android.os.SystemClock
import android.provider.Settings
import android.text.InputType
import android.telephony.TelephonyManager
import android.text.TextUtils
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.graphics.PathParser
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.google.zxing.qrcode.encoder.Encoder
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.connection.AccessPoint
import com.sysadmindoc.ruledeck.core.connection.ConnectionBridge
import com.sysadmindoc.ruledeck.core.connection.PairedDevice
import com.sysadmindoc.ruledeck.core.connection.SavedNetwork
import com.sysadmindoc.ruledeck.core.connection.WifiBand
import com.sysadmindoc.ruledeck.core.connection.WifiBandKeeper
import com.sysadmindoc.ruledeck.core.connection.WifiSecurity
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import com.sysadmindoc.ruledeck.core.shizuku.ShizukuShell
import com.sysadmindoc.ruledeck.core.telephony.DataSimSwitch
import com.sysadmindoc.ruledeck.i18n.tr
import com.sysadmindoc.ruledeck.ui.theme.ThemeStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * `Connection Panel` — the connection switches in one place, for going on and off the mobile network
 * without leaving a trace of Wi-Fi or Bluetooth behind (白い熊, 2026-11-27).
 *
 * Two tiles for Wi-Fi and Bluetooth, one wide tile for airplane mode, two for SIM1 and SIM2, one wide
 * tile for mobile data, a boxed record of what was done, and Close. A yellow frame is on, a blue one
 * off, a muted yellow one cannot be used right now; the icons keep their own colours and dim when off.
 *
 * What a tile does beyond its one switch:
 *  - **Airplane mode on** first switches both SIMs off, then airplane mode on, then brings Bluetooth
 *    and Wi-Fi back when they were on — the phone itself takes Bluetooth down with airplane mode, and
 *    leaving `bluetooth` out of `airplane_mode_radios` is not honoured on the Mate XT.
 *  - The SIM tiles are the SIM management page's switches (Huawei's telephony service, through
 *    Shizuku), and are unavailable in airplane mode. Mobile data is unavailable with no SIM on.
 *
 * The Wi-Fi tile names the network the phone is connected to and the Bluetooth tile the connected
 * devices. **A long press on either opens its list in the panel's place** (白い熊, 2026-12-03): the
 * saved networks, those in range first, or the paired devices. A tap on a row connects to it — for a
 * connected Bluetooth device, disconnects it — through [ConnectionBridge]; one pill below opens the
 * system's own Wi-Fi or Bluetooth page for everything else (a new network, a password, a new
 * pairing), and Back returns to the switches.
 *
 * The panel stays until Close is tapped: a tap beside it does nothing. Every action flashes its result
 * and writes a line to the record, and the record is still there the next time the panel opens.
 */
class ConnectionPanelAction : Action {
    override val id = "connection.panel"
    override val category = ActionCategory.SETTINGS

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        if (!Settings.canDrawOverlays(ctx.app)) {
            return ActionResult.Failure("the connection panel needs the “display over other apps” permission")
        }
        val d = ConnectionPanel.Colours()
        val colours = ConnectionPanel.Colours(
            wifi = parseColorOr(args["wifi_color"], d.wifi),
            bluetooth = parseColorOr(args["bluetooth_color"], d.bluetooth),
            airplane = parseColorOr(args["airplane_color"], d.airplane),
            sim1 = parseColorOr(args["sim1_color"], d.sim1),
            sim2 = parseColorOr(args["sim2_color"], d.sim2),
            data = parseColorOr(args["data_color"], d.data),
        )
        withContext(Dispatchers.Main) { ConnectionPanel.show(ctx.app, colours) }
        ctx.logger("Connection panel shown")
        return ActionResult.Success
    }
}

internal object ConnectionPanel {
    /** The icons' own colours; the defaults are the ones 白い熊 picked on 2026-11-27. */
    data class Colours(
        val wifi: Int = 0xFF304FFE.toInt(),
        val bluetooth: Int = 0xFF2979FF.toInt(),
        val airplane: Int = 0xFFFFFF00.toInt(),
        val sim1: Int = 0xFF78C8FF.toInt(),
        val sim2: Int = 0xFFC8141E.toInt(),
        val data: Int = 0xFFFF3D3D.toInt(),
    )

    /** What the tiles show. A SIM is null when its switch cannot be read. */
    private data class State(
        val wifi: Boolean = false,
        val bluetooth: Boolean = false,
        val airplane: Boolean = false,
        val sim: List<Boolean?> = listOf(null, null),
        val data: Boolean = false,
        val wifiName: String = "",
        val bluetoothNames: List<String> = emptyList(),
        val wifiBand: String = "",
    )

    /**
     * One row of a list. A network: key = its id when it is saved ([known]), else "new:" and its name;
     * [points] are its access points in range. A device: key = its address, [known] = paired. A
     * [heading] row only titles what follows, and a row with an [action] is a button of the list.
     */
    private data class Entry(
        val key: String,
        val name: String,
        val detail: String,
        val active: Boolean,
        val muted: Boolean,
        val known: Boolean = true,
        val security: WifiSecurity = WifiSecurity.OPEN,
        val points: List<AccessPoint> = emptyList(),
        val band: WifiBand = WifiBand.UNKNOWN,
        val heading: Boolean = false,
        val action: String = "",
    )

    private enum class Kind { WIFI, BLUETOOTH, AIRPLANE, SIM1, SIM2, DATA }

    private class Tile(val frame: LinearLayout, val icon: StrokeIcon, val name: TextView, val sub: TextView?, val status: TextView)

    private const val OFF_FRAME = 0xFF468CFF.toInt()
    private const val MUTED_FRAME = 0xFF8C8C00.toInt()
    private const val FORGET_COLOUR = 0xFFFF3D3D.toInt()
    private const val DIMMED = 0.42f
    private const val RECORD_LINES = 200
    private const val RECORD_FILE = "connection-record.txt"
    private const val SIM_NAMES = "connection_panel"

    private var root: View? = null
    private var scope: CoroutineScope? = null
    private val tiles = HashMap<Kind, Tile>()
    private var recordView: TextView? = null
    private var recordScroll: ScrollView? = null
    private var state = State()
    private var colours = Colours()
    private val busy = Mutex()
    private val record = ArrayList<String>()
    private var recordLoaded = false

    // The names on the two tiles cost a shell command or a binder call, so they are read at most
    // every two seconds, however often the switches themselves are read.
    private const val NAMES_EVERY_MS = 2_000L
    private var namesAt = 0L
    private var wifiName = ""
    private var wifiBandLabel = ""
    private var bluetoothNames = emptyList<String>()

    // The list a long press opens in the panel's place: which one, what it shows, and its views.
    private var picker: Kind? = null
    private var entries: List<Entry>? = null

    /** The saved network a long press on its row opened: what can be done with it, in the list's place. */
    private var detail: Entry? = null
    private var forgetArmed = false
    private var titleView: TextView? = null
    private var mainBox: View? = null
    private var pickerBox: View? = null
    private var pickerList: LinearLayout? = null
    private var settingsPill: TextView? = null

    // The password page needs the keyboard, so the window takes the focus while it is open.
    private var windowParams: WindowManager.LayoutParams? = null
    private var passwordField: EditText? = null
    private var pickerJob: Job? = null

    /** Main thread. A second call while the panel is open only brings the new colours in. */
    fun show(context: Context, colours: Colours) {
        val app = context.applicationContext
        this.colours = colours
        if (root != null) {
            render(app)
            return
        }
        loadRecord(app)
        if (!build(app)) return
        val s = CoroutineScope(SupervisorJob() + Dispatchers.Main)
        scope = s
        s.launch {
            // The state is read again every few seconds: a switch made in the system's own panel, or
            // a SIM that takes its time, must show here without a tap.
            while (isActive) {
                if (!busy.isLocked) {
                    state = readState(app)
                    render(app)
                    reloadPicker(app)
                }
                delay(2_500)
            }
        }
    }

    private fun close(context: Context) {
        scope?.cancel()
        scope = null
        pickerJob = null
        passwordField = null
        windowParams = null
        ConnectionBridge.stopSearch(context)
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        root?.let { runCatching { wm.removeView(it) } }
        root = null
        tiles.clear()
        recordView = null
        recordScroll = null
        picker = null
        entries = null
        detail = null
        titleView = null
        mainBox = null
        pickerBox = null
        pickerList = null
        settingsPill = null
        namesAt = 0L
    }

    // --- reading -------------------------------------------------------------------------------

    private suspend fun readState(context: Context): State = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val wifi = runCatching { (context.getSystemService(Context.WIFI_SERVICE) as WifiManager).isWifiEnabled }
            .getOrElse { Settings.Global.getInt(resolver, "wifi_on", 0) != 0 }
        val bluetooth = runCatching { context.getSystemService(BluetoothManager::class.java)!!.adapter!!.isEnabled }
            .getOrElse { Settings.Global.getInt(resolver, "bluetooth_on", 0) != 0 }
        val airplane = Settings.Global.getInt(resolver, Settings.Global.AIRPLANE_MODE_ON, 0) != 0
        val telephony = context.getSystemService(TelephonyManager::class.java)
        val sims = (0..1).map { slot ->
            DataSimSwitch.slotEnabled(context, slot)
                // Without Shizuku the switch itself cannot be read; a card that is READY is on.
                ?: runCatching { telephony?.getSimState(slot) }.getOrNull()?.let {
                    when (it) {
                        TelephonyManager.SIM_STATE_READY -> true
                        TelephonyManager.SIM_STATE_ABSENT -> null
                        else -> false
                    }
                }
        }
        @Suppress("MissingPermission")
        val data = runCatching { telephony!!.isDataEnabled }
            .getOrElse { Settings.Global.getInt(resolver, "mobile_data", 0) != 0 }
        rememberSimNames(context)
        val now = SystemClock.elapsedRealtime()
        if (namesAt == 0L || now - namesAt >= NAMES_EVERY_MS) {
            wifiName = if (wifi) ConnectionBridge.wifiName(context) else ""
            // The band stands on the tile's status line ("On · 5 GHz"): beside the name it was cut off.
            wifiBandLabel = if (wifi && wifiName.isNotEmpty()) ConnectionBridge.wifiBand(context).label else ""
            bluetoothNames = if (bluetooth) {
                ConnectionBridge.pairedDevices(context).orEmpty().filter { it.connected }.map { it.name }.sorted()
            } else {
                emptyList()
            }
            namesAt = SystemClock.elapsedRealtime()
        }
        State(wifi, bluetooth, airplane, sims, data, wifiName, bluetoothNames, wifiBandLabel)
    }

    /** A SIM that is switched off is no longer listed, so its name is kept from when it was on. */
    private fun rememberSimNames(context: Context) {
        val live = DataSimSwitch.slots(context)
        if (live.isEmpty()) return
        val prefs = context.getSharedPreferences(SIM_NAMES, Context.MODE_PRIVATE)
        val edit = prefs.edit()
        live.forEach { if (it.carrier.isNotBlank()) edit.putString("sim${it.slotIndex}", it.carrier) }
        edit.apply()
    }

    private fun simName(context: Context, slot: Int): String =
        context.getSharedPreferences(SIM_NAMES, Context.MODE_PRIVATE).getString("sim$slot", "").orEmpty()

    // --- acting --------------------------------------------------------------------------------

    private fun tapped(context: Context, kind: Kind) {
        val s = scope ?: return
        if (!busy.tryLock()) {
            flash(context, tr("Still working — wait a moment."))
            return
        }
        s.launch {
            try {
                act(context, kind)
            } catch (t: Throwable) {
                note(context, "✗ ${t.message ?: t.javaClass.simpleName}")
            } finally {
                // Unlocked first: when the panel was closed meanwhile the reading below is cancelled,
                // and a lock left behind would block every later tap.
                busy.unlock()
                state = readState(context)
                render(context)
            }
        }
    }

    private suspend fun act(context: Context, kind: Kind) {
        state = readState(context)
        if (!ShizukuShell.available()) {
            if (ShizukuShell.isRunning()) ShizukuShell.requestPermission()
            note(context, "✗ " + tr("Shizuku is not running or has not granted access."))
            return
        }
        when (kind) {
            Kind.WIFI -> switch(context, "Wi-Fi", !state.wifi, "svc wifi") { it.wifi }
            Kind.BLUETOOTH -> switch(context, "Bluetooth", !state.bluetooth, "svc bluetooth") { it.bluetooth }
            Kind.DATA -> {
                if (state.sim.none { it == true }) {
                    flash(context, tr("Switch a SIM on first."))
                    return
                }
                switch(context, tr("Mobile data"), !state.data, "svc data") { it.data }
            }
            Kind.SIM1, Kind.SIM2 -> {
                val slot = if (kind == Kind.SIM1) 0 else 1
                if (state.airplane) {
                    flash(context, tr("Switch airplane mode off first."))
                    return
                }
                switchSim(context, slot, state.sim[slot] != true)
            }
            Kind.AIRPLANE -> if (state.airplane) airplaneOff(context) else airplaneOn(context)
        }
    }

    /** One `svc … enable|disable` switch, read back until it shows. */
    private suspend fun switch(context: Context, name: String, on: Boolean, command: String, read: (State) -> Boolean): Boolean {
        shell("$command ${if (on) "enable" else "disable"}")
        val done = await(context, 8_000) { read(it) == on }
        report(context, name, on, done)
        return done
    }

    private suspend fun switchSim(context: Context, slot: Int, on: Boolean): Boolean {
        // The answer of the call is not the result: switching on throws and works all the same.
        DataSimSwitch.setSlotEnabled(context, slot, on)
        val done = await(context, 12_000) { it.sim[slot] == on }
        report(context, "SIM${slot + 1}", on, done)
        return done
    }

    private suspend fun airplaneOn(context: Context) {
        val wifiWasOn = state.wifi
        val bluetoothWasOn = state.bluetooth
        for (slot in 0..1) {
            if (state.sim[slot] == true && !switchSim(context, slot, false)) return
        }
        shell("cmd connectivity airplane-mode enable")
        val done = await(context, 8_000) { it.airplane }
        report(context, tr("Airplane mode"), true, done)
        if (!done) return
        // The phone takes Bluetooth down a moment after airplane mode comes on; asking too early is
        // undone by that, so wait for it to settle and ask again while it stays off.
        delay(1_500)
        restore(context, "Bluetooth", bluetoothWasOn, "svc bluetooth") { it.bluetooth }
        restore(context, "Wi-Fi", wifiWasOn, "svc wifi") { it.wifi }
    }

    private suspend fun airplaneOff(context: Context) {
        val wifiWasOn = state.wifi
        val bluetoothWasOn = state.bluetooth
        shell("cmd connectivity airplane-mode disable")
        val done = await(context, 8_000) { !it.airplane }
        report(context, tr("Airplane mode"), false, done)
        if (!done) return
        delay(1_000)
        restore(context, "Bluetooth", bluetoothWasOn, "svc bluetooth") { it.bluetooth }
        restore(context, "Wi-Fi", wifiWasOn, "svc wifi") { it.wifi }
    }

    /** After airplane mode changed: what was on is on again, and the record says which way it went. */
    private suspend fun restore(context: Context, name: String, wasOn: Boolean, command: String, read: (State) -> Boolean) {
        if (!wasOn) return
        state = readState(context)
        if (read(state)) {
            note(context, tr("%1\$s kept on.", name), flash = false)
            return
        }
        repeat(3) {
            shell("$command enable")
            if (await(context, 6_000) { read(it) }) {
                note(context, "✓ " + tr("%1\$s switched back on.", name))
                return
            }
        }
        note(context, "✗ " + tr("%1\$s could not be switched back on.", name))
    }

    private suspend fun shell(command: String) = withContext(Dispatchers.IO) {
        runCatching { ShizukuShell.exec(command) }
    }

    /** Reads the state every half second until [reached] or [timeoutMs] is over; the tiles follow. */
    private suspend fun await(context: Context, timeoutMs: Long, reached: (State) -> Boolean): Boolean {
        val end = System.currentTimeMillis() + timeoutMs
        while (true) {
            state = readState(context)
            render(context)
            if (reached(state)) return true
            if (System.currentTimeMillis() >= end) return false
            delay(500)
        }
    }

    private fun report(context: Context, name: String, on: Boolean, done: Boolean) {
        val text = when {
            done && on -> "✓ " + tr("%1\$s switched on.", name)
            done -> "✓ " + tr("%1\$s switched off.", name)
            on -> "✗ " + tr("%1\$s could not be switched on.", name)
            else -> "✗ " + tr("%1\$s could not be switched off.", name)
        }
        note(context, text)
    }

    // --- the lists -----------------------------------------------------------------------------

    private fun pickerTitle(kind: Kind) = if (kind == Kind.WIFI) tr("Wi-Fi networks") else tr("Bluetooth devices")

    /** Main thread. Puts the list of [kind] in the place of the switches. */
    private fun openPicker(context: Context, kind: Kind) {
        val list = pickerList ?: return
        picker = kind
        entries = null
        detail = null
        titleView?.text = pickerTitle(kind)
        settingsPill?.text = if (kind == Kind.WIFI) tr("Wi-Fi settings") else tr("Bluetooth settings")
        mainBox?.visibility = View.GONE
        pickerBox?.visibility = View.VISIBLE
        list.removeAllViews()
        list.addView(line(context, tr("Loading…")))
        reloadPicker(context)
        pickerJob?.cancel()
        pickerJob = scope?.launch {
            if (kind == Kind.WIFI) {
                // What is in range is as old as the last scan: ask for a new one now and every
                // quarter of a minute while the list is open, and look when it has had time to come back.
                while (isActive && picker == Kind.WIFI) {
                    withContext(Dispatchers.IO) { ConnectionBridge.startScan() }
                    delay(4_000)
                    reloadPicker(context)
                    delay(11_000)
                }
            } else if (state.bluetooth) {
                // One search, as the system's page makes on opening; "Search again" makes another.
                withContext(Dispatchers.IO) { ConnectionBridge.startSearch(context) }
                reloadPicker(context)
            }
        }
    }

    /** Back: from a network's own page to the list, from the list to the switches. */
    private fun back(context: Context) {
        if (detail != null) closeDetail(context) else closePicker(context)
    }

    private fun closeDetail(context: Context) {
        val kind = picker ?: return
        detail = null
        entries = null
        focusable(context, false)
        titleView?.text = pickerTitle(kind)
        pickerList?.let {
            it.removeAllViews()
            it.addView(line(context, tr("Loading…")))
        }
        reloadPicker(context)
    }

    /** The pill rule for a menu: every action an outlined pill across the whole width. */
    private fun actionPill(context: Context, label: String, thick: Boolean, colour: Int, onTap: (TextView) -> Unit): TextView =
        TextView(context).apply {
            val density = context.resources.displayMetrics.density
            fun dp(v: Int) = (v * density).toInt()
            text = label
            setTextColor(colour)
            textSize = 14f
            typeface = if (thick) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            setPadding(dp(16), dp(11), dp(16), dp(11))
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                cornerRadius = dp(100).toFloat()
                setStroke(if (thick) dp(3) else maxOf(1, (1.25f * density).toInt()), colour)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { bottomMargin = dp(8) }
            setOnClickListener { onTap(this) }
        }

    /** Main thread. A saved network's own page: connect or disconnect, its bands, its password, and forget. */
    private fun openDetail(context: Context, entry: Entry) {
        val box = pickerList ?: return
        val accent = ThemeStore.state.value.flashBorder
        detail = entry
        forgetArmed = false
        titleView?.text = entry.name
        box.removeAllViews()
        (box.parent as? ScrollView)?.scrollTo(0, 0)
        box.addView(
            actionPill(context, if (entry.active) tr("Disconnect") else tr("Connect"), true, accent) {
                busily(context) {
                    if (entry.active) leaveNetwork(context, entry) else joinNetwork(context, entry)
                    closeDetail(context)
                }
            },
        )
        // One pill per band the network is heard on. The band in use is named, the other is the way
        // over; a network heard on one band only has nothing to choose.
        val bands = entry.points.map { it.band }.filter { it != WifiBand.UNKNOWN }.distinct().sortedBy { it.ordinal }
        if (bands.size > 1 || (bands.size == 1 && entry.active && entry.band != WifiBand.UNKNOWN && entry.band != bands[0])) {
            bands.forEach { band ->
                val level = entry.points.filter { it.band == band }.maxOf { it.level }
                if (entry.active && entry.band == band) {
                    box.addView(line(context, tr("In use: %1\$s", band.label) + "  " + bars(level)))
                } else {
                    box.addView(
                        actionPill(context, tr("Use %1\$s", band.label) + "  " + bars(level), false, accent) {
                            busily(context) {
                                // A band chosen by hand is a hold; the automatic choice ends.
                                WifiBandKeeper.setAuto(context, entry.name, false)
                                switchBand(context, entry, band)
                                closeDetail(context)
                            }
                        },
                    )
                }
            }
        }
        // The choice between the bands can be left to the keeper: 5 GHz while it is usable,
        // 2.4 GHz only when 5 GHz has really faded, and back when it returns.
        val auto = WifiBandKeeper.isAuto(context, entry.name)
        if (auto) {
            box.addView(line(context, tr("Automatic: 5 GHz while it is usable, 2.4 GHz only when 5 GHz fades.")))
        } else if (bands.size > 1) {
            box.addView(
                actionPill(context, tr("Automatic (prefer 5 GHz)"), false, accent) {
                    WifiBandKeeper.setAuto(context, entry.name, true)
                    note(context, "✓ " + tr("%1\$s: the band is chosen automatically, 5 GHz preferred.", entry.name))
                    closeDetail(context)
                },
            )
        }
        // Tied to one access point (a band was chosen here) → say so, and offer the way back.
        val holdAt = box.childCount
        scope?.launch {
            val pinned = ConnectionBridge.wifiPinned(context, entry.key.toIntOrNull() ?: return@launch)
            if (pinned.isEmpty() || detail != entry || pickerList !== box) return@launch
            val band = entry.points.firstOrNull { it.bssid.equals(pinned, ignoreCase = true) }?.band?.label.orEmpty()
            val at = minOf(holdAt, box.childCount)
            box.addView(
                line(
                    context,
                    when {
                        auto -> tr("Now on %1\$s.", band.ifEmpty { "?" })
                        band.isEmpty() -> tr("Held on one access point.")
                        else -> tr("Held on %1\$s — the phone does not change the band by itself.", band)
                    },
                ),
                at,
            )
            box.addView(
                actionPill(context, tr("Let the phone choose the band"), false, accent) {
                    busily(context) {
                        WifiBandKeeper.setAuto(context, entry.name, false)
                        val failure = withContext(Dispatchers.IO) { ConnectionBridge.wifiRelease(context, entry.key.toInt()) }
                        if (failure == null) {
                            WifiBandKeeper.setHeld(context, entry.name, false)
                            note(context, "✓ " + tr("%1\$s: the phone chooses the band again.", entry.name))
                        } else {
                            failed(context, tr("Could not free %1\$s.", entry.name), failure)
                        }
                        closeDetail(context)
                    }
                },
                at + 1,
            )
        }
        addPasswordPill(context, box, entry, accent)
        // Forgetting throws the password away, so it takes a second tap.
        box.addView(
            actionPill(context, tr("Forget this network"), false, FORGET_COLOUR) { pill ->
                if (!forgetArmed) {
                    forgetArmed = true
                    pill.text = tr("Tap again to forget %1\$s.", entry.name)
                } else {
                    busily(context) {
                        val gone = withContext(Dispatchers.IO) { ConnectionBridge.wifiForget(entry.key.toInt()) }
                        note(context, if (gone) "✓ " + tr("%1\$s forgotten.", entry.name) else "✗ " + tr("Could not forget %1\$s.", entry.name))
                        closeDetail(context)
                    }
                }
            },
        )
    }

    /**
     * "Show password" on a saved network's page: the password in large type, a pill that copies it,
     * and the code another device's camera reads to join. All of it goes when the pill is tapped
     * again or the page closes, and none of it is written to the record.
     */
    private fun addPasswordPill(context: Context, box: LinearLayout, entry: Entry, accent: Int) {
        val id = entry.key.toIntOrNull() ?: return
        val density = context.resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()
        val shown = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            )
        }
        var loading = false
        box.addView(
            actionPill(context, tr("Show password"), false, accent) { pill ->
                if (shown.visibility == View.VISIBLE) {
                    shown.removeAllViews()
                    shown.visibility = View.GONE
                    pill.text = tr("Show password")
                    return@actionPill
                }
                if (loading) return@actionPill
                loading = true
                scope?.launch {
                    val secret = withContext(Dispatchers.IO) { ConnectionBridge.wifiPassword(context, id) }
                    loading = false
                    if (detail != entry || pickerList !== box) return@launch
                    when {
                        secret.failure != null -> {
                            failed(context, tr("Could not read the password of %1\$s.", entry.name), secret.failure)
                            return@launch
                        }
                        secret.kind == "EAP" -> shown.addView(line(context, tr("This network has no password of its own.")))
                        secret.kind == "nopass" -> shown.addView(line(context, tr("This network is open — it has no password.")))
                        else -> {
                            shown.addView(
                                TextView(context).apply {
                                    text = secret.password
                                    setTextColor(accent)
                                    textSize = 22f
                                    typeface = Typeface.MONOSPACE
                                    setPadding(dp(16), dp(6), dp(16), dp(12))
                                },
                            )
                            shown.addView(
                                actionPill(context, tr("Copy"), false, accent) {
                                    val clip = ClipData.newPlainText(entry.name, secret.password).apply {
                                        // Keeps it out of the clipboard preview where the system knows the mark (13 on).
                                        description.extras = PersistableBundle().apply { putBoolean("android.content.extra.IS_SENSITIVE", true) }
                                    }
                                    val copied = runCatching {
                                        (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(clip)
                                    }.isSuccess
                                    flash(context, if (copied) "✓ " + tr("Password copied.") else "✗ " + tr("Could not copy the password."))
                                },
                            )
                        }
                    }
                    ConnectionBridge.wifiQrText(entry.name, secret)?.let { text ->
                        // As large as the page allows, up to 300 dp: a code read across a table wants size.
                        val room = minOf(dp(300), (if (box.width > 0) box.width else dp(300)) - dp(24))
                        val code = withContext(Dispatchers.Default) { runCatching { qrBitmap(text, room) }.getOrNull() }
                        if (code != null && detail == entry && pickerList === box) {
                            shown.addView(line(context, tr("Scan with another device to join:")))
                            shown.addView(
                                ImageView(context).apply {
                                    // Black on white with its quiet zone: the one place the theme gives way, because cameras read nothing else reliably.
                                    setImageBitmap(code)
                                    scaleType = ImageView.ScaleType.FIT_XY
                                    layoutParams = LinearLayout.LayoutParams(code.width, code.height).apply {
                                        gravity = Gravity.CENTER_HORIZONTAL
                                        bottomMargin = dp(12)
                                    }
                                },
                            )
                        }
                    }
                    shown.visibility = View.VISIBLE
                    pill.text = tr("Hide password")
                }
            },
        )
        box.addView(shown)
    }

    /**
     * Drawn at its final size, a whole number of pixels per module, with four modules of white around
     * it — a small bitmap stretched by the view came out blurred (白い熊's phone, +064).
     */
    private fun qrBitmap(text: String, room: Int): Bitmap {
        val matrix = Encoder.encode(text, ErrorCorrectionLevel.M, mapOf(EncodeHintType.CHARACTER_SET to "UTF-8")).matrix
        val quiet = 4
        val cell = maxOf(2, room / (matrix.width + 2 * quiet))
        val side = cell * (matrix.width + 2 * quiet)
        val bitmap = Bitmap.createBitmap(side, side, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(Color.WHITE)
        val canvas = Canvas(bitmap)
        val black = Paint().apply { color = Color.BLACK }
        for (y in 0 until matrix.height) {
            for (x in 0 until matrix.width) {
                if (matrix.get(x, y).toInt() == 1) {
                    val left = ((x + quiet) * cell).toFloat()
                    val top = ((y + quiet) * cell).toFloat()
                    canvas.drawRect(left, top, left + cell, top + cell, black)
                }
            }
        }
        return bitmap
    }

    /** A list that is as tall as what it holds, up to [maxHeight]; only what exceeds that scrolls. */
    private class BoundedScrollView(context: Context, private val maxHeight: Int) : ScrollView(context) {
        override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
            super.onMeasure(widthMeasureSpec, View.MeasureSpec.makeMeasureSpec(maxHeight, View.MeasureSpec.AT_MOST))
        }
    }

    /** Main thread. The page that asks for the password of a network the phone has not saved. */
    private fun openPassword(context: Context, entry: Entry) {
        val box = pickerList ?: return
        val density = context.resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()
        val accent = ThemeStore.state.value.flashBorder
        detail = entry
        titleView?.text = entry.name
        box.removeAllViews()
        box.addView(line(context, tr("Password")))
        val field = EditText(context).apply {
            setTextColor(accent)
            setHintTextColor(MUTED_FRAME)
            textSize = 15f
            isSingleLine = true
            // Shown as typed: a Wi-Fi password is long, and nobody reads over this screen's shoulder
            // more easily than over the system's own "show password".
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            imeOptions = EditorInfo.IME_ACTION_DONE or EditorInfo.IME_FLAG_NO_EXTRACT_UI
            setPadding(dp(14), dp(10), dp(14), dp(10))
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = dp(12).toFloat()
                setStroke(dp(1), accent)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { bottomMargin = dp(10) }
            // With the focus the window also gets the Back key.
            setOnKeyListener { _, code, event ->
                if (code == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                    back(context)
                    true
                } else {
                    false
                }
            }
        }
        fun submit() {
            val password = field.text?.toString().orEmpty()
            if (password.length < 8) {
                flash(context, tr("A Wi-Fi password has at least 8 characters."))
                return
            }
            busily(context) {
                focusable(context, false)
                joinNew(context, entry, password)
                closeDetail(context)
            }
        }
        field.setOnEditorActionListener { _, _, _ ->
            submit()
            true
        }
        box.addView(field)
        box.addView(actionPill(context, tr("Connect"), true, accent) { submit() })
        passwordField = field
        focusable(context, true)
        field.post {
            field.requestFocus()
            (context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.showSoftInput(field, 0)
        }
    }

    /** The overlay never takes the focus (the keys stay with the app under it) except for typing a password. */
    private fun focusable(context: Context, on: Boolean) {
        val view = root ?: return
        val params = windowParams ?: return
        val flags = if (on) {
            params.flags and WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE.inv()
        } else {
            params.flags or WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
        }
        if (!on) {
            passwordField?.let {
                (context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager)?.hideSoftInputFromWindow(it.windowToken, 0)
            }
            passwordField = null
        }
        if (flags == params.flags) return
        params.flags = flags
        runCatching { (context.getSystemService(Context.WINDOW_SERVICE) as WindowManager).updateViewLayout(view, params) }
    }

    private fun closePicker(context: Context) {
        pickerJob?.cancel()
        pickerJob = null
        if (picker == Kind.BLUETOOTH) ConnectionBridge.stopSearch(context)
        focusable(context, false)
        picker = null
        entries = null
        detail = null
        titleView?.text = tr("Connections")
        pickerBox?.visibility = View.GONE
        mainBox?.visibility = View.VISIBLE
        recordScroll?.postDelayed({ recordScroll?.fullScroll(View.FOCUS_DOWN) }, 150)
    }

    /** Reads the open list again and redraws it only when it changed, so that it keeps its place. */
    private fun reloadPicker(context: Context) {
        val kind = picker ?: return
        if (detail != null) return
        scope?.launch {
            val fresh = loadEntries(context, kind)
            if (picker == kind && detail == null && fresh != entries) {
                entries = fresh
                drawEntries(context, kind, fresh)
            }
        }
    }

    private fun heading(text: String) = Entry(key = "", name = text, detail = "", active = false, muted = true, heading = true)

    /** "2.4 · 5 GHz": the bands a network is heard on. */
    private fun bandsOf(points: List<AccessPoint>): String {
        val bands = points.map { it.band }.filter { it != WifiBand.UNKNOWN }.distinct().sortedBy { it.ordinal }
        return if (bands.isEmpty()) "" else bands.joinToString(" · ") { it.label.removeSuffix(" GHz") } + " GHz"
    }

    private fun details(vararg parts: String): String = parts.filter { it.isNotEmpty() }.joinToString("  ")

    /**
     * The lists, laid out as the system's own pages are: what is connected, then what is in range —
     * saved or new, locked or open, strongest first — and last what is saved but out of range.
     */
    private suspend fun loadEntries(context: Context, kind: Kind): List<Entry> = withContext(Dispatchers.IO) {
        if (kind == Kind.WIFI) {
            if (!state.wifi) return@withContext emptyList()
            val now = ConnectionBridge.wifiNow()
            val bySsid = ConnectionBridge.accessPoints(context).groupBy { it.ssid }
            val saved = ConnectionBridge.savedNetworks().orEmpty()
            val savedNames = saved.map { it.ssid }.toSet()
            val out = ArrayList<Entry>()
            fun savedEntry(network: SavedNetwork, active: Boolean): Entry {
                val points = bySsid[network.ssid].orEmpty()
                val best = points.maxOfOrNull { it.level }
                val band = if (active) WifiBand.of(now?.frequency ?: 0) else WifiBand.UNKNOWN
                val detail = if (active) {
                    // The strength of the access point in use, where the band tells which one it is.
                    val level = points.filter { it.band == band }.maxOfOrNull { it.level } ?: best
                    details(tr("Connected"), band.label, level?.let(::bars).orEmpty())
                } else {
                    details(tr("Saved"), bandsOf(points), best?.let(::bars).orEmpty())
                }
                return Entry(
                    key = network.id.toString(), name = network.ssid, detail = detail, active = active,
                    // Out of range — but only where the scan answered at all.
                    muted = !active && best == null && bySsid.isNotEmpty(),
                    known = true, security = points.firstOrNull()?.security ?: WifiSecurity.OPEN, points = points, band = band,
                )
            }
            val connected = saved.firstOrNull { now != null && (now.networkId == it.id || now.ssid == it.ssid) }
            connected?.let { out += savedEntry(it, true) }
            val others = saved.filter { it != connected }
            val inRange = others.filter { bySsid.containsKey(it.ssid) }.map { savedEntry(it, false) } +
                bySsid.filterKeys { it !in savedNames }.map { (ssid, points) ->
                    val security = points.maxByOrNull { it.level }!!.security
                    Entry(
                        key = "new:$ssid", name = ssid,
                        detail = details(if (security == WifiSecurity.OPEN || security == WifiSecurity.OWE) tr("Open") else "🔒", bandsOf(points), bars(points.maxOf { it.level })),
                        active = false, muted = false, known = false, security = security, points = points,
                    )
                }
            if (inRange.isNotEmpty()) {
                out += heading(tr("In range"))
                out += inRange.sortedWith(compareByDescending<Entry> { e -> e.points.maxOf { it.level } }.thenBy { it.name.lowercase() })
            }
            val away = others.filter { !bySsid.containsKey(it.ssid) }.sortedBy { it.ssid.lowercase() }
            if (away.isNotEmpty()) {
                out += heading(if (bySsid.isEmpty()) tr("Saved") else tr("Saved, not in range"))
                out += away.map { savedEntry(it, false) }
            }
            out
        } else {
            if (!state.bluetooth) return@withContext emptyList()
            val paired = ConnectionBridge.pairedDevices(context).orEmpty()
            val found = ConnectionBridge.foundDevices()
            val heard = found.map { it.address }.toSet()
            val known = paired.map { it.address }.toSet()
            val out = ArrayList<Entry>()
            out += paired
                .sortedWith(compareByDescending<PairedDevice> { it.connected }.thenBy { it.name.lowercase() })
                .map {
                    val detail = when {
                        it.connected -> tr("Connected")
                        it.address in heard -> tr("In range")
                        else -> ""
                    }
                    Entry(it.address, it.name, detail, it.connected, muted = false)
                }
            val searching = ConnectionBridge.searching
            out += heading(if (searching) tr("Available devices") + " — " + tr("Searching…") else tr("Available devices"))
            // A device that tells no name is of no use in a list; the system's page leaves it out too.
            out += found.filter { it.address !in known && !it.paired && it.name.isNotEmpty() }
                .sortedBy { it.name.lowercase() }
                .map { Entry(it.address, it.name, tr("Tap to pair"), active = false, muted = false, known = false) }
            if (!searching) out += Entry(key = "", name = tr("Search again"), detail = "", active = false, muted = false, action = "search")
            out
        }
    }

    /** The strength of a network as one to four rising bars. */
    private fun bars(level: Int): String = when {
        level >= -55 -> "▂▄▆█"
        level >= -67 -> "▂▄▆"
        level >= -78 -> "▂▄"
        else -> "▂"
    }

    private fun line(context: Context, text: String): TextView = TextView(context).apply {
        this.text = text
        setTextColor(MUTED_FRAME)
        textSize = 13f
        val pad = (10 * context.resources.displayMetrics.density).toInt()
        setPadding(pad, pad, pad, pad)
    }

    private fun drawEntries(context: Context, kind: Kind, list: List<Entry>) {
        val box = pickerList ?: return
        val density = context.resources.displayMetrics.density
        fun dp(v: Int) = (v * density).toInt()
        val accent = ThemeStore.state.value.flashBorder
        box.removeAllViews()
        if (list.isEmpty()) {
            box.addView(
                line(
                    context,
                    when {
                        kind == Kind.BLUETOOTH -> tr("Switch Bluetooth on first.")
                        !state.wifi -> tr("Switch Wi-Fi on first.")
                        !ShizukuShell.available() -> tr("Shizuku is not running or has not granted access.")
                        else -> tr("No networks found.")
                    },
                ),
            )
            return
        }
        list.forEach { entry ->
            if (entry.heading) {
                box.addView(
                    TextView(context).apply {
                        text = entry.name
                        setTextColor(MUTED_FRAME)
                        textSize = 12f
                        typeface = Typeface.DEFAULT_BOLD
                        setPadding(dp(6), dp(8), dp(6), dp(6))
                    },
                )
                return@forEach
            }
            if (entry.action.isNotEmpty()) {
                box.addView(
                    actionPill(context, entry.name, false, accent) {
                        scope?.launch {
                            withContext(Dispatchers.IO) { ConnectionBridge.startSearch(context) }
                            reloadPicker(context)
                        }
                    },
                )
                return@forEach
            }
            val colour = if (entry.muted) MUTED_FRAME else accent
            val name = TextView(context).apply {
                text = entry.name
                setTextColor(colour)
                textSize = 14f
                typeface = if (entry.active) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                maxLines = 1
                ellipsize = TextUtils.TruncateAt.END
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val detail = TextView(context).apply {
                text = entry.detail
                setTextColor(colour)
                textSize = 11f
                maxLines = 1
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT,
                ).apply { marginStart = dp(8) }
            }
            // The pill rule: outlined, never filled, across the whole width; the thick frame marks
            // the one that is connected.
            box.addView(
                LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(dp(16), dp(10), dp(16), dp(10))
                    background = GradientDrawable().apply {
                        setColor(Color.TRANSPARENT)
                        cornerRadius = dp(100).toFloat()
                        setStroke(if (entry.active) dp(3) else maxOf(1, (1.25f * density).toInt()), colour)
                    }
                    layoutParams = LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
                    ).apply { bottomMargin = dp(6) }
                    addView(name)
                    addView(detail)
                    setOnClickListener { entryTapped(context, kind, entry) }
                    if (kind == Kind.WIFI && entry.known) {
                        setOnLongClickListener {
                            openDetail(context, entry)
                            true
                        }
                    }
                },
            )
        }
    }

    private fun entryTapped(context: Context, kind: Kind, entry: Entry) {
        when {
            kind == Kind.BLUETOOTH && entry.known -> busily(context) { toggleDevice(context, entry) }
            kind == Kind.BLUETOOTH -> busily(context) { pairDevice(context, entry) }
            // The connected network's tap opens its page: there is nothing to join, but there may be a band to change.
            entry.active -> openDetail(context, entry)
            entry.known -> busily(context) { joinNetwork(context, entry) }
            entry.security == WifiSecurity.OTHER -> flash(context, tr("This kind of network is set up in the system's Wi-Fi settings."))
            entry.security.needsPassword -> openPassword(context, entry)
            else -> busily(context) { joinNew(context, entry, "") }
        }
    }

    /** One thing at a time: runs [work] unless something is still running, and reads everything again after it. */
    private fun busily(context: Context, work: suspend () -> Unit) {
        val s = scope ?: return
        if (!busy.tryLock()) {
            flash(context, tr("Still working — wait a moment."))
            return
        }
        s.launch {
            try {
                state = readState(context)
                work()
            } catch (t: CancellationException) {
                throw t
            } catch (t: Throwable) {
                note(context, "✗ ${t.message ?: t.javaClass.simpleName}")
            } finally {
                // Unlocked first: when the work closed the panel (the way to the system's page, a
                // pairing) the reading below is cancelled, and a lock left behind would block every
                // later tap.
                busy.unlock()
                namesAt = 0L
                state = readState(context)
                render(context)
                reloadPicker(context)
            }
        }
    }

    private suspend fun joinNetwork(context: Context, entry: Entry) {
        if (!state.wifi) {
            flash(context, tr("Switch Wi-Fi on first."))
            return
        }
        if (entry.active) {
            flash(context, tr("Already connected to %1\$s.", entry.name))
            return
        }
        flash(context, tr("Connecting to %1\$s…", entry.name))
        val failure = withContext(Dispatchers.IO) { ConnectionBridge.wifiConnect(context, entry.key.toInt()) }
        val done = failure == null && awaitThat(20_000) { ConnectionBridge.wifiNow()?.ssid == entry.name }
        if (done) note(context, "✓ " + tr("Connected to %1\$s.", entry.name)) else failed(context, tr("Could not connect to %1\$s.", entry.name), failure)
    }

    /** A network the phone has not saved: the system saves it and connects, as from its own page. */
    private suspend fun joinNew(context: Context, entry: Entry, password: String) {
        flash(context, tr("Connecting to %1\$s…", entry.name))
        val failure = withContext(Dispatchers.IO) { ConnectionBridge.wifiJoinNew(entry.name, entry.security, password, null) }
        val done = failure == null && awaitThat(25_000) { ConnectionBridge.wifiNow()?.ssid == entry.name }
        when {
            done -> note(context, "✓ " + tr("Connected to %1\$s.", entry.name))
            // Saved, but no connection came of it: with a password that is nearly always the password.
            failure == null && entry.security.needsPassword ->
                failed(context, tr("Could not connect to %1\$s — check the password. The network is saved; forget it to type the password again.", entry.name), null)
            else -> failed(context, tr("Could not connect to %1\$s.", entry.name), failure)
        }
    }

    /**
     * Onto the other band of a saved network: connect through that band's strongest access point,
     * then free the network again so that the phone may roam as before.
     */
    private suspend fun switchBand(context: Context, entry: Entry, band: WifiBand) {
        val target = entry.points.filter { it.band == band }.maxByOrNull { it.level } ?: return
        val id = entry.key.toInt()
        flash(context, tr("Switching %1\$s to %2\$s…", entry.name, band.label))
        // The system ignores a request to connect to the network it is already on, whatever access
        // point the request names (seen on the Mate XT, 2026-12-05: accepted, and nothing happened).
        // So the phone leaves the network first — a few seconds without Wi-Fi.
        val t0 = System.currentTimeMillis()
        if (entry.active) {
            // Tie the saved network to the target first: still tied to the old access point, it is
            // rejoined there within a second and the join below is ignored (seen 2026-12-06).
            withContext(Dispatchers.IO) { ConnectionBridge.wifiConnectAt(context, id, target.bssid) }
            withContext(Dispatchers.IO) { ConnectionBridge.wifiDisconnect(context) }
            awaitThat(6_000) {
                val now = ConnectionBridge.wifiNow()
                now?.ssid != entry.name || WifiBand.of(now.frequency) == band
            }
        }
        val t1 = System.currentTimeMillis()
        val failure = withContext(Dispatchers.IO) { ConnectionBridge.wifiConnectAt(context, id, target.bssid) }
        val done = failure == null && awaitThat(25_000) {
            val now = ConnectionBridge.wifiNow()
            now?.ssid == entry.name && WifiBand.of(now.frequency) == band
        }
        val t2 = System.currentTimeMillis()
        // Reached → the network STAYS tied to that access point (白い熊, 2026-12-06: left free, the
        // phone went back to the stronger 2.4 GHz within minutes). “Let the phone choose the band” on
        // the network's page frees it. Not reached → freed at once, so that it can connect at all.
        var release: String? = null
        if (!done) {
            release = withContext(Dispatchers.IO) { ConnectionBridge.wifiRelease(context, id) }
            if (release != null) {
                delay(1_500)
                release = withContext(Dispatchers.IO) { ConnectionBridge.wifiRelease(context, id) }
            }
        }
        val t3 = System.currentTimeMillis()
        // The record keeps how long each step took (not flashed): leaving, joining, freeing.
        note(context, "· ${band.label}: ${(t1 - t0) / 1000} s + ${(t2 - t1) / 1000} s + ${(t3 - t2) / 1000} s", flash = false)
        if (!done) {
            // Never leave the phone without its network: back onto it by whichever access point answers.
            withContext(Dispatchers.IO) { ConnectionBridge.wifiConnect(context, id) }
            awaitThat(20_000) { ConnectionBridge.wifiNow()?.ssid == entry.name }
        }
        // The keeper watches a hold: one on which the Wi-Fi keeps falling is removed again.
        WifiBandKeeper.setHeld(context, entry.name, done)
        if (done) {
            note(context, "✓ " + tr("%1\$s is held on %2\$s now.", entry.name, band.label))
        } else {
            failed(context, tr("Could not switch %1\$s to %2\$s.", entry.name, band.label), failure)
        }
        if (failure == null && release != null) {
            note(context, "⚠ " + tr("%1\$s stays tied to one access point. Forget it and join it again if it will not connect elsewhere.", entry.name) + " — $release")
        }
    }

    private suspend fun leaveNetwork(context: Context, entry: Entry) {
        flash(context, tr("Disconnecting from %1\$s…", entry.name))
        val failure = withContext(Dispatchers.IO) { ConnectionBridge.wifiDisconnect(context) }
        val done = failure == null && awaitThat(10_000) { ConnectionBridge.wifiNow()?.ssid != entry.name }
        if (done) note(context, "✓ " + tr("Disconnected from %1\$s.", entry.name)) else failed(context, tr("Could not disconnect from %1\$s.", entry.name), failure)
    }

    /** A failure: the plain sentence is flashed, and the record keeps the technical reason with it. */
    private fun failed(context: Context, text: String, reason: String?) {
        note(context, "✗ " + text + reason?.let { " — $it" }.orEmpty(), flash = false)
        flash(context, "✗ $text")
    }

    /** A device the search found: the system pairs, and asks what it has to ask on its own prompt. */
    private suspend fun pairDevice(context: Context, entry: Entry) {
        val failure = withContext(Dispatchers.IO) { ConnectionBridge.pair(context, entry.key) }
        if (failure != null) {
            failed(context, tr("Could not pair with %1\$s.", entry.name), failure)
            return
        }
        note(context, tr("Pairing with %1\$s — answer the system's prompt.", entry.name))
        // The prompt would open under this panel, so the panel makes way for it.
        close(context)
    }

    private suspend fun toggleDevice(context: Context, entry: Entry) {
        if (!state.bluetooth) {
            flash(context, tr("Switch Bluetooth on first."))
            return
        }
        val connect = !entry.active
        if (!connect) {
            // Disconnecting is the system's alone: the shell user may drop the call profile, never the
            // music one (it needs the privileged Bluetooth permission), so the device would stay
            // connected (seen on the Mate XT, 2026-12-03). The system's page does it in one tap.
            openSettings(context)
            return
        }
        flash(context, tr("Connecting to %1\$s…", entry.name))
        val failure = withContext(Dispatchers.IO) { ConnectionBridge.bluetoothConnect(context, entry.key, connect) }
        val done = failure == null && awaitThat(12_000) {
            ConnectionBridge.pairedDevices(context)?.firstOrNull { it.address == entry.key }?.connected == connect
        }
        when {
            done && connect -> note(context, "✓ " + tr("Connected to %1\$s.", entry.name))
            done -> note(context, "✓ " + tr("Disconnected from %1\$s.", entry.name))
            connect -> failed(context, tr("Could not connect to %1\$s.", entry.name), failure)
            else -> failed(context, tr("Could not disconnect from %1\$s.", entry.name), failure)
        }
    }

    /** Asks [reached] once a second, off the main thread, until it says yes or [timeoutMs] is over. */
    private suspend fun awaitThat(timeoutMs: Long, reached: suspend () -> Boolean): Boolean {
        val end = System.currentTimeMillis() + timeoutMs
        while (true) {
            if (withContext(Dispatchers.IO) { runCatching { reached() }.getOrDefault(false) }) return true
            if (System.currentTimeMillis() >= end) return false
            delay(1_000)
        }
    }

    /** The system's own Wi-Fi or Bluetooth page, for what the list cannot do. The panel makes way for it. */
    private fun openSettings(context: Context) {
        val action = if (picker == Kind.BLUETOOTH) Settings.ACTION_BLUETOOTH_SETTINGS else Settings.ACTION_WIFI_SETTINGS
        close(context)
        runCatching { context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
            .onFailure { flash(context, "✗ ${it.message ?: it.javaClass.simpleName}") }
    }

    // --- the record ----------------------------------------------------------------------------

    /** A line from outside the panel (the band keeper): into the record, and flashed. Any thread. */
    fun tell(context: Context, text: String) {
        android.os.Handler(android.os.Looper.getMainLooper()).post {
            runCatching {
                loadRecord(context.applicationContext)
                note(context.applicationContext, text)
            }
        }
    }

    private fun note(context: Context, text: String, flash: Boolean = true) {
        val line = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date()) + "  " + text
        record += line
        while (record.size > RECORD_LINES) record.removeAt(0)
        showRecord()
        val all = record.joinToString("\n")
        Thread { runCatching { File(context.filesDir, RECORD_FILE).writeText(all) } }.start()
        if (flash) flash(context, text)
    }

    private fun loadRecord(context: Context) {
        if (recordLoaded) return
        recordLoaded = true
        runCatching {
            File(context.filesDir, RECORD_FILE).takeIf { it.isFile }?.readLines()?.takeLast(RECORD_LINES)?.let(record::addAll)
        }
    }

    private fun showRecord() {
        // A line noted while a list covers the switches is laid out only when the switches return,
        // and a scroll asked for before that goes to the OLD end: the record seemed to run one entry
        // behind (seen 2026-12-05). So the scroll follows every new layout of the text.
        val view = recordView ?: return
        if (view.getTag() != "follows") {
            view.setTag("follows")
            view.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
                recordScroll?.post { recordScroll?.fullScroll(View.FOCUS_DOWN) }
            }
        }
        view.text = record.joinToString("\n")
        recordScroll?.post { recordScroll?.fullScroll(View.FOCUS_DOWN) }
    }

    private fun flash(context: Context, text: String) {
        val prefs = ThemeStore.state.value
        FlashOverlay.show(
            context = context,
            text = text,
            backgroundColor = prefs.flashBackground,
            textColor = prefs.flashText,
            borderColor = prefs.flashBorder,
            borderWidthDp = prefs.flashBorderWidthDp,
            cornerRadiusDp = prefs.flashCornerRadiusDp,
            textSizeSp = prefs.flashTextSizeSp,
            fontWeight = prefs.flashFontWeight,
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL,
            xDp = 0,
            yDp = 48,
            longDuration = false,
        )
    }

    // --- drawing -------------------------------------------------------------------------------

    private fun render(context: Context) {
        if (root == null) return
        val accent = ThemeStore.state.value.flashBorder
        val anySim = state.sim.any { it == true }
        fun paint(kind: Kind, on: Boolean, available: Boolean, own: Int, sub: String? = null, extra: String = "") {
            val tile = tiles[kind] ?: return
            val frame = when {
                !available -> MUTED_FRAME
                on -> accent
                else -> OFF_FRAME
            }
            val density = context.resources.displayMetrics.density
            tile.frame.background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = 14 * density
                setStroke(((if (on && available) 3f else 1.5f) * density).toInt(), frame)
            }
            tile.icon.color = if (on && available) own else dim(own)
            tile.icon.invalidateSelf()
            tile.name.setTextColor(frame)
            tile.name.typeface = if (on && available) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            tile.sub?.let {
                it.setTextColor(frame)
                it.text = sub.orEmpty()
                it.visibility = if (sub.isNullOrEmpty()) View.GONE else View.VISIBLE
            }
            tile.status.setTextColor(frame)
            tile.status.text = when {
                !available -> tr("Unavailable")
                on -> if (extra.isEmpty()) tr("On") else tr("On") + " · " + extra
                else -> tr("Off")
            }
        }
        paint(Kind.WIFI, state.wifi, true, colours.wifi, state.wifiName, state.wifiBand)
        val devices = state.bluetoothNames
        paint(
            Kind.BLUETOOTH, state.bluetooth, true, colours.bluetooth,
            if (devices.size > 1) "${devices.first()} +${devices.size - 1}" else devices.firstOrNull(),
        )
        paint(Kind.AIRPLANE, state.airplane, true, colours.airplane)
        paint(Kind.SIM1, state.sim[0] == true, !state.airplane && state.sim[0] != null, colours.sim1, simName(context, 0))
        paint(Kind.SIM2, state.sim[1] == true, !state.airplane && state.sim[1] != null, colours.sim2, simName(context, 1))
        paint(Kind.DATA, state.data && anySim, anySim, colours.data)
    }

    private fun dim(color: Int): Int = Color.rgb(
        (Color.red(color) * DIMMED).toInt(),
        (Color.green(color) * DIMMED).toInt(),
        (Color.blue(color) * DIMMED).toInt(),
    )

    private fun build(context: Context): Boolean {
        val metrics = context.resources.displayMetrics
        val density = metrics.density
        fun dp(v: Int) = (v * density).toInt()
        val accent = ThemeStore.state.value.flashBorder

        fun tile(kind: Kind, label: String, paths: List<String>, withSub: Boolean): LinearLayout {
            val icon = StrokeIcon(paths)
            val image = ImageView(context).apply {
                setImageDrawable(icon)
                layoutParams = LinearLayout.LayoutParams(dp(40), dp(40)).apply { marginEnd = dp(10) }
            }
            val name = TextView(context).apply {
                text = label
                textSize = 15f
                maxLines = 1
            }
            val sub = if (withSub) {
                TextView(context).apply { textSize = 11f; maxLines = 1; ellipsize = TextUtils.TruncateAt.END }
            } else {
                null
            }
            val status = TextView(context).apply { textSize = 11f; maxLines = 1 }
            val texts = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                addView(name)
                sub?.let(::addView)
                addView(status)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val frame = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(dp(12), dp(6), dp(8), dp(6))
                minimumHeight = dp(62)
                addView(image)
                addView(texts)
                setOnClickListener { tapped(context, kind) }
                if (kind == Kind.WIFI || kind == Kind.BLUETOOTH) {
                    setOnLongClickListener {
                        openPicker(context, kind)
                        true
                    }
                }
            }
            tiles[kind] = Tile(frame, icon, name, sub, status)
            return frame
        }

        fun row(vararg views: View): LinearLayout = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { bottomMargin = dp(8) }
            views.forEachIndexed { index, view ->
                addView(view, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (index > 0) marginStart = dp(8)
                })
            }
        }

        val title = TextView(context).apply {
            text = tr("Connections")
            setTextColor(accent)
            textSize = 18f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(2), 0, 0, dp(10))
        }
        val recordText = TextView(context).apply {
            setTextColor(accent)
            textSize = 11f
            typeface = Typeface.MONOSPACE
        }
        val scroller = ScrollView(context).apply {
            addView(recordText)
            setPadding(dp(10), dp(8), dp(10), dp(8))
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = dp(10).toFloat()
                setStroke(dp(1), accent)
            }
            layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dp(118)).apply {
                bottomMargin = dp(12)
            }
        }
        // The pill rule: outlined, never filled; the panel's one action, so the frame is thick.
        val closeButton = TextView(context).apply {
            text = tr("Close")
            setTextColor(accent)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(28), dp(9), dp(28), dp(9))
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                cornerRadius = dp(100).toFloat()
                setStroke(dp(3), accent)
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT,
            ).apply { gravity = Gravity.CENTER_HORIZONTAL }
            setOnClickListener { close(context) }
        }
        fun pill(label: String, thick: Boolean, onTap: () -> Unit): TextView = TextView(context).apply {
            text = label
            setTextColor(accent)
            textSize = 14f
            typeface = if (thick) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
            gravity = Gravity.CENTER
            maxLines = 1
            setPadding(dp(20), dp(9), dp(20), dp(9))
            background = GradientDrawable().apply {
                setColor(Color.TRANSPARENT)
                cornerRadius = dp(100).toFloat()
                setStroke(if (thick) dp(3) else maxOf(1, (1.25f * density).toInt()), accent)
            }
            setOnClickListener { onTap() }
        }
        val main = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            addView(row(tile(Kind.WIFI, "Wi-Fi", ICON_WIFI, true), tile(Kind.BLUETOOTH, "Bluetooth", ICON_BLUETOOTH, true)))
            addView(row(tile(Kind.AIRPLANE, tr("Airplane mode"), ICON_PLANE, false)))
            addView(row(tile(Kind.SIM1, "SIM1", ICON_SIM, true), tile(Kind.SIM2, "SIM2", ICON_SIM, true)))
            addView(row(tile(Kind.DATA, tr("Mobile data"), ICON_DATA, false)))
            addView(scroller)
            addView(closeButton)
        }
        // The list a long press on Wi-Fi or Bluetooth opens: its rows, then the way to the system's
        // own page (a thin frame) and the way back (the list's main action, a thick one).
        val rows = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val toSettings = pill("", false) { openSettings(context) }
        val listBox = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
            addView(
                // As tall as its rows, up to what the screen permits (白い熊, 2026-12-09: no reason not to
                // show more) — the screen less the title, the two pills under the list and a margin.
                // What still does not fit is SHOWN to continue: a standing scroll bar and a fading lower
                // edge. Without them a cut-off last row read as a broken page (白い熊's phone, 2026-12-06).
                BoundedScrollView(context, maxOf(dp(200), metrics.heightPixels * 9 / 10 - dp(170))).apply {
                    addView(rows)
                    isScrollbarFadingEnabled = false
                    isVerticalScrollBarEnabled = true
                    isVerticalFadingEdgeEnabled = true
                    setFadingEdgeLength(dp(28))
                },
                LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = dp(12)
                },
            )
            addView(
                LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                    addView(toSettings)
                    addView(
                        pill(tr("Back"), true) { back(context) },
                        LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT,
                        ).apply { marginStart = dp(10) },
                    )
                },
            )
        }
        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(14), dp(14), dp(14), dp(14))
            background = GradientDrawable().apply {
                setColor(Color.BLACK)
                cornerRadius = dp(22).toFloat()
                setStroke(dp(2), accent)
            }
            // A tap on the panel itself, between two tiles, is taken here and does nothing.
            isClickable = true
            addView(title)
            addView(main)
            addView(listBox)
        }
        // The whole screen is ours while the panel is open: a tap beside it lands on this dimmed
        // layer and is swallowed, so nothing closes the panel but its own button.
        val width = minOf(metrics.widthPixels - dp(24), dp(520))
        val scrim = FrameLayout(context).apply {
            setBackgroundColor(0x99000000.toInt())
            isClickable = true
            addView(panel, FrameLayout.LayoutParams(width, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER))
        }
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT,
        )
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        return try {
            wm.addView(scrim, params)
            root = scrim
            windowParams = params
            recordView = recordText
            recordScroll = scroller
            titleView = title
            mainBox = main
            pickerBox = listBox
            pickerList = rows
            settingsPill = toSettings
            showRecord()
            render(context)
            true
        } catch (_: Exception) {
            tiles.clear()
            false
        }
    }

    /**
     * One of the panel's line icons, drawn from its 24 × 24 outline in whatever colour the tile
     * wants. The outlines are Tabler Icons (MIT licence): wifi, bluetooth, plane, device-sim,
     * mobiledata.
     */
    private class StrokeIcon(pathData: List<String>) : Drawable() {
        var color: Int = Color.WHITE
        private val paths: List<Path> = pathData.map { PathParser.createPathFromPathData(it) }
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }

        override fun draw(canvas: Canvas) {
            val scale = minOf(bounds.width(), bounds.height()) / 24f
            paint.color = color
            canvas.save()
            canvas.translate(bounds.left.toFloat(), bounds.top.toFloat())
            canvas.scale(scale, scale)
            paths.forEach { canvas.drawPath(it, paint) }
            canvas.restore()
        }

        override fun setAlpha(alpha: Int) = Unit
        override fun setColorFilter(colorFilter: ColorFilter?) = Unit
        @Deprecated("Deprecated in Java")
        override fun getOpacity(): Int = PixelFormat.TRANSLUCENT
    }

    private val ICON_WIFI = listOf(
        "M12 18l.01 0",
        "M9.172 15.172a4 4 0 0 1 5.656 0",
        "M6.343 12.343a8 8 0 0 1 11.314 0",
        "M3.515 9.515c4.686 -4.687 12.284 -4.687 17 0",
    )
    private val ICON_BLUETOOTH = listOf("M7 8l10 8l-5 4l0 -16l5 4l-10 8")
    private val ICON_PLANE = listOf(
        "M16 10h4a2 2 0 0 1 0 4h-4l-4 7h-3l2 -7h-4l-2 2h-3l2 -4l-2 -4h3l2 2h4l-2 -7h3l4 7",
    )
    private val ICON_SIM = listOf(
        "M6 3h8.5l4.5 4.5v12.5a1 1 0 0 1 -1 1h-12a1 1 0 0 1 -1 -1v-16a1 1 0 0 1 1 -1",
        "M9 11h3v6",
        "M15 17v.01",
        "M15 14v.01",
        "M15 11v.01",
        "M9 14v.01",
        "M9 17v.01",
    )
    private val ICON_DATA = listOf("M16 12v-8", "M8 20v-8", "M13 7l3 -3l3 3", "M5 17l3 3l3 -3")
}
