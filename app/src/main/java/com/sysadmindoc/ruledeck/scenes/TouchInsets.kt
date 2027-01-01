package com.sysadmindoc.ruledeck.scenes

import android.graphics.Region
import android.view.View
import android.view.ViewTreeObserver
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import java.lang.reflect.Field
import java.lang.reflect.Method
import java.lang.reflect.Proxy

/**
 * Lets a window say which pieces of itself take touches, so that a touch on the rest reaches the app
 * below — the way the system's own windows cut holes into themselves.
 *
 * The public call for it, `AttachedSurfaceControl.setTouchableRegion`, came with Android 13. 白い熊's
 * Mate XT does not have it (looked up in the phone's own framework, 2026-12-31: that interface holds
 * `applyTransactionOnDraw` and `buildReparentTransaction` only). What it has is the older listener
 * every window is asked through, `ViewTreeObserver.OnComputeInternalInsetsListener`. That one is not
 * part of the public interface, so it is reached by name here, and [open] answers null wherever the
 * platform does not let an app reach it — the caller then splits the strip into two windows instead.
 */
internal class TouchInsets private constructor(
    private val listenerType: Class<*>,
    private val add: Method,
    private val region: Field,
    private val setTouchableInsets: Method,
) {
    /**
     * From now on [view]'s window asks [pieces] at every layout pass: a list is the pieces that take
     * touches, in the window's own pixels; null is the whole window. False when it could not be set up.
     */
    fun hook(view: View, pieces: () -> List<Box>?, onFault: () -> Unit): Boolean = runCatching {
        var faulted = false
        val listener = Proxy.newProxyInstance(listenerType.classLoader, arrayOf(listenerType)) { proxy, method, args ->
            when (method.name) {
                "onComputeInternalInsets" -> {
                    // Nothing may be thrown from here: it runs inside the window's layout pass.
                    if (!faulted) runCatching {
                        val list = pieces() ?: return@runCatching
                        val info = args!![0]
                        val touchable = region.get(info) as Region
                        touchable.setEmpty()
                        list.forEach { touchable.op(it.left, it.top, it.right, it.bottom, Region.Op.UNION) }
                        setTouchableInsets.invoke(info, TOUCHABLE_INSETS_REGION)
                    }.onFailure {
                        faulted = true
                        AppLogger.warn(TAG, "touch insets: the listener failed, the strip is split instead", it)
                        say("the listener failed", it)
                        onFault()
                    }
                    null
                }
                "hashCode" -> System.identityHashCode(proxy)
                "equals" -> proxy === args?.getOrNull(0)
                "toString" -> "TouchInsets listener"
                else -> null
            }
        }
        add.invoke(view.viewTreeObserver, listener)
        true
    }.onFailure {
        AppLogger.warn(TAG, "touch insets: could not hook the window", it)
        say("the window could not be hooked", it)
    }.getOrDefault(false)

    companion object {
        private const val TAG = "SceneOverlay"

        /** `ViewTreeObserver.InternalInsetsInfo.TOUCHABLE_INSETS_REGION`. */
        private const val TOUCHABLE_INSETS_REGION = 3

        /** Null where the platform keeps these names from an app. */
        fun open(): TouchInsets? = runCatching {
            val listener = Class.forName("android.view.ViewTreeObserver\$OnComputeInternalInsetsListener")
            val info = Class.forName("android.view.ViewTreeObserver\$InternalInsetsInfo")
            TouchInsets(
                listenerType = listener,
                add = ViewTreeObserver::class.java.getMethod("addOnComputeInternalInsetsListener", listener),
                region = info.getField("touchableRegion"),
                setTouchableInsets = info.getMethod("setTouchableInsets", Int::class.javaPrimitiveType),
            )
        }.onFailure {
            AppLogger.warn(TAG, "touch insets: not reachable on this platform, a strip is split instead", it)
            say("not reachable on this platform", it)
        }.getOrNull()

        /** The app's own log does not reach a file on 白い熊's phone; the run trace does. */
        private fun say(what: String, why: Throwable) {
            val cause = why.cause ?: why
            com.sysadmindoc.ruledeck.core.engine.RunTrace.line("edge gap: touch insets — $what: ${cause.javaClass.simpleName}: ${cause.message}")
        }
    }
}
