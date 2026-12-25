package com.sysadmindoc.ruledeck.standby

import android.content.ComponentName
import android.content.Context
import android.content.ServiceConnection
import android.os.Binder
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import com.sysadmindoc.ruledeck.BuildConfig
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.core.shizuku.ShizukuShell
import rikka.shizuku.Shizuku
import java.util.concurrent.Executors

/**
 * The app's end of [IStandbyBridge]: binds the privileged process through Shizuku and keeps it
 * bound while 常時表示 is enabled, so that a panel switch or a reader switch is one binder call.
 *
 * Every call runs on one worker thread, in the order it was asked for — a panel switch takes about
 * 0.3 s and must never hold the main thread, and "dark" followed by "lit" must arrive in that order.
 * Without Shizuku nothing here works; [ready] says so, and the layer then stays lit with the reader
 * on, which needs neither.
 */
object StandbyBridge {
    private const val TAG = "StandbyBridge"
    private val worker = Executors.newSingleThreadExecutor { Thread(it, "standby-bridge").apply { isDaemon = true } }
    private val main = Handler(Looper.getMainLooper())

    /** Our own binder, handed to the service: its death there means the app is gone. */
    private val token = Binder()

    @Volatile
    private var service: IStandbyBridge? = null

    @Volatile
    private var wanted = false
    private var binding = false

    /** Runs once, on the main thread, each time the service has just been bound. */
    @Volatile
    var onBound: (() -> Unit)? = null

    val ready: Boolean
        get() = service?.asBinder()?.pingBinder() == true

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            binding = false
            val bound = binder?.takeIf { it.pingBinder() }?.let(IStandbyBridge.Stub::asInterface)
            service = bound
            if (bound != null) {
                worker.execute { runCatching { bound.watch(token) } }
                onBound?.invoke()
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            binding = false
        }
    }

    private val shizukuUp = Shizuku.OnBinderReceivedListener { main.post { if (wanted) bind() } }

    private fun args(): Shizuku.UserServiceArgs =
        Shizuku.UserServiceArgs(ComponentName(BuildConfig.APPLICATION_ID, StandbyBridgeService::class.java.name))
            .daemon(false)
            .processNameSuffix("standby")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)

    /** Keep the service bound from now on; binds as soon as Shizuku is there. Main thread. */
    fun want(@Suppress("UNUSED_PARAMETER") context: Context) {
        if (!wanted) {
            wanted = true
            runCatching { Shizuku.addBinderReceivedListenerSticky(shizukuUp) }
        }
        bind()
    }

    private fun bind() {
        if (ready || binding) return
        if (!ShizukuShell.serviceRunning() || !ShizukuShell.serviceGranted()) return
        binding = true
        runCatching { Shizuku.bindUserService(args(), connection) }
            .onFailure {
                binding = false
                AppLogger.warn(TAG, "bindUserService failed: ${it.message}")
            }
    }

    /** The layer is switched off: leave the phone as it should be and let the process go. Main thread. */
    fun release() {
        if (!wanted) return
        wanted = false
        runCatching { Shizuku.removeBinderReceivedListener(shizukuUp) }
        val bound = service
        service = null
        worker.execute {
            runCatching { bound?.restore() }
            main.post { runCatching { Shizuku.unbindUserService(args(), connection, true) } }
        }
    }

    /** Panel on or off, the phone staying awake. [done] gets whether it worked, on the main thread. */
    fun panel(on: Boolean, done: ((Boolean) -> Unit)? = null) = call("panel($on)", done) { it.panel(on) }

    /** Fingerprint unlock on or off; with [blink] EMUI is made to read it at once. */
    fun reader(on: Boolean, blinkMs: Int, writeFirst: Boolean, done: ((Boolean, String) -> Unit)? = null) {
        val bound = service
        if (bound == null) {
            done?.let { main.post { it(false, "no bridge") } }
            return
        }
        worker.execute {
            val answer = runCatching { bound.reader(on, blinkMs, writeFirst) }
                .getOrElse { "${it.javaClass.simpleName}: ${it.message}" }
            val worked = answer.startsWith("ok")
            if (!worked) AppLogger.warn(TAG, "reader($on, $blinkMs, $writeFirst): $answer")
            done?.let { main.post { it(worked, answer) } }
        }
    }

    /** Whether the lock screen listens for a finger: "yes", "no" or the problem, on the main thread. */
    fun listening(done: (String) -> Unit) {
        val bound = service
        if (bound == null) {
            main.post { done("no bridge") }
            return
        }
        worker.execute {
            val answer = runCatching { bound.listening() }.getOrElse { "${it.javaClass.simpleName}: ${it.message}" }
            main.post { done(answer) }
        }
    }

    /** Panel lit, fingerprint on. */
    fun restore(done: ((Boolean) -> Unit)? = null) = call("restore", done) { it.restore() }

    private fun call(what: String, done: ((Boolean) -> Unit)?, run: (IStandbyBridge) -> String) {
        val bound = service
        if (bound == null) {
            done?.let { main.post { it(false) } }
            return
        }
        worker.execute {
            val problem = runCatching { run(bound) }.getOrElse { "${it.javaClass.simpleName}: ${it.message}" }
            if (problem.isNotEmpty()) AppLogger.warn(TAG, "$what: $problem")
            done?.let { main.post { it(problem.isEmpty()) } }
        }
    }
}
