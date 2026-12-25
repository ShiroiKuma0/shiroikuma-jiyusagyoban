package com.sysadmindoc.ruledeck.standby

import android.os.IBinder
import android.os.SystemClock
import java.lang.reflect.Method

/**
 * The privileged half of 常時表示: see [IStandbyBridge]. Runs in a Shizuku-spawned process as shell,
 * with no Android context — everything goes through hidden framework classes by reflection, the way
 * the test helpers of 2026-12-24 proved it on the Mate XT (`.scratch/aod-measure/probe/`).
 *
 * What was measured there and decides the code here:
 *  - the setting is written through `cmd settings put` (20–40 ms); a content resolver inside such a
 *    process gets it killed on this phone;
 *  - EMUI reads `fp_keyguard_enable` only when the lock screen changes state, so a switch that must
 *    take effect now is wrapped in a sleep and a wake, 23–35 ms apart — no blink is seen;
 *  - Android's own `biometric_keyguard_enabled` is ignored by EMUI and never touched.
 */
class StandbyBridgeService : IStandbyBridge.Stub {

    // Shizuku instantiates the service by a no-arg (or Context) constructor.
    @Suppress("unused")
    constructor() : super()

    private val lock = Any()

    @Volatile
    private var panelOff = false

    @Volatile
    private var readerOff = false

    override fun destroy() {
        restore()
        System.exit(0)
    }

    override fun watch(client: IBinder?) {
        // The app holds the screen on and the panel dark; if it dies in that state nobody would light
        // the panel again. A death recipient is the one sign that reaches this process.
        runCatching { client?.linkToDeath({ restore() }, 0) }
    }

    override fun panel(on: Boolean): String = synchronized(lock) {
        attempt {
            // Asleep, the panel is Android's: lighting it here would light a sleeping phone. The
            // next wake lights it by itself.
            if (!on || awake()) setPanel(on)
            panelOff = !on
        }
    }

    /**
     * The fingerprint switch. With [blinkMs] of 0 or more the screen goes off and on again, staying
     * off that long — the one thing that makes EMUI read the switch — and the switch is written
     * before that ([writeFirst]) or while the screen is off. A negative [blinkMs] only writes.
     * Answers "ok" and how long it took, or what went wrong.
     */
    override fun reader(on: Boolean, blinkMs: Int, writeFirst: Boolean): String = synchronized(lock) {
        val began = SystemClock.uptimeMillis()
        val problem = attempt {
            if (blinkMs >= 0) {
                val wasDark = panelOff
                var written = if (writeFirst) put(on) else true
                sleep()
                val asleep = SystemClock.uptimeMillis()
                if (!writeFirst) written = put(on)
                val rest = blinkMs - (SystemClock.uptimeMillis() - asleep)
                if (rest > 0) Thread.sleep(rest)
                wake()
                // The wake lights the panel through the ordinary path; a dark layer stays dark.
                if (wasDark && awake()) setPanel(false)
                check(written) { "the setting was not written" }
            } else {
                check(put(on)) { "the setting was not written" }
            }
            readerOff = !on
        }
        if (problem.isEmpty()) "ok ${SystemClock.uptimeMillis() - began} ms" else problem
    }

    /**
     * The fingerprint service names its operation in force: with the lock screen listening it is a
     * `FingerprintAuthenticationClient`, otherwise none (read on the Mate XT, 2026-12-24 22:14).
     */
    override fun listening(): String = try {
        val process = Runtime.getRuntime().exec(arrayOf("dumpsys", "fingerprint"))
        val text = process.inputStream.bufferedReader().use { it.readText() }
        process.waitFor()
        val line = text.lineSequence().firstOrNull { it.contains("Current operation") }
        when {
            line == null -> "no state"
            line.contains("AuthenticationClient") -> "yes"
            else -> "no"
        }
    } catch (t: Throwable) {
        "${t.javaClass.simpleName}: ${t.message ?: "no detail"}"
    }

    override fun restore(): String = synchronized(lock) {
        val panel = attempt { if (panelOff && awake()) setPanel(true); panelOff = false }
        val reader = attempt { check(put(true)) { "the setting was not written" }; readerOff = false }
        listOf(panel, reader).filter { it.isNotEmpty() }.joinToString("; ")
    }

    private inline fun attempt(call: () -> Unit): String = try {
        call()
        ""
    } catch (t: Throwable) {
        val cause = t.cause ?: t
        "${cause.javaClass.simpleName}: ${cause.message ?: "no detail"}"
    }

    // ---- the panel ---------------------------------------------------------------------------------

    private fun setPanel(on: Boolean) {
        val control = Class.forName("android.view.SurfaceControl")
        val ids = control.getMethod("getPhysicalDisplayIds").invoke(null) as LongArray
        check(ids.isNotEmpty()) { "no physical display" }
        val token = control.getMethod("getPhysicalDisplayToken", Long::class.javaPrimitiveType)
            .invoke(null, ids[0]) as? IBinder ?: error("no display token")
        control.getMethod("setDisplayPowerMode", IBinder::class.java, Int::class.javaPrimitiveType)
            .invoke(null, token, if (on) POWER_MODE_NORMAL else POWER_MODE_OFF)
    }

    // ---- the fingerprint switch --------------------------------------------------------------------

    private fun put(on: Boolean): Boolean {
        val process = Runtime.getRuntime()
            .exec(arrayOf("cmd", "settings", "put", "secure", READER_SETTING, if (on) "1" else "0"))
        return process.waitFor() == 0
    }

    private val power: Any by lazy {
        val binder = Class.forName("android.os.ServiceManager")
            .getMethod("getService", String::class.java)
            .invoke(null, "power") as IBinder
        Class.forName("android.os.IPowerManager\$Stub")
            .getMethod("asInterface", IBinder::class.java)
            .invoke(null, binder)!!
    }

    private fun awake(): Boolean = power.javaClass.getMethod("isInteractive").invoke(power) as Boolean

    private fun sleep() {
        val method = power.javaClass.methods.first { it.name == "goToSleep" }
        method.invoke(power, *arguments(method, reason = GO_TO_SLEEP_REASON_SLEEP_BUTTON))
        // The wake must find the phone asleep, or it does nothing and the lock screen sees no change.
        val interactive = power.javaClass.getMethod("isInteractive")
        val end = SystemClock.uptimeMillis() + SLEEP_WAIT_MS
        while (interactive.invoke(power) as Boolean && SystemClock.uptimeMillis() < end) Thread.sleep(2)
    }

    private fun wake() {
        val method = power.javaClass.methods.first { it.name == "wakeUp" }
        method.invoke(power, *arguments(method, reason = WAKE_REASON_APPLICATION))
    }

    /** The arguments of `goToSleep` / `wakeUp`, whose lists differ from one Android to the next. */
    private fun arguments(method: Method, reason: Int): Array<Any?> {
        var strings = 0
        var ints = 0
        return method.parameterTypes.map { type ->
            when (type) {
                Long::class.javaPrimitiveType -> SystemClock.uptimeMillis()
                Int::class.javaPrimitiveType -> if (ints++ == 0) reason else 0
                String::class.java -> if (strings++ == 0) "standby:reader" else SHELL_PACKAGE
                else -> null
            }
        }.toTypedArray()
    }

    private companion object {
        const val READER_SETTING = "fp_keyguard_enable"
        const val SHELL_PACKAGE = "com.android.shell"
        const val POWER_MODE_OFF = 0
        const val POWER_MODE_NORMAL = 2
        const val GO_TO_SLEEP_REASON_SLEEP_BUTTON = 6
        const val WAKE_REASON_APPLICATION = 2
        const val SLEEP_WAIT_MS = 400L
    }
}
