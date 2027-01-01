package com.opentasker.core.accessibility

import android.accessibilityservice.AccessibilityService
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.provider.Settings
import android.text.TextUtils
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import android.view.inputmethod.InputMethodManager
import com.sysadmindoc.ruledeck.core.contexts.AppForegroundChangedContextEvents
import com.sysadmindoc.ruledeck.core.engine.EngineShutdown
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.scenes.SceneOverlayManager
import kotlinx.coroutines.delay

/**
 * Minimal accessibility service. We use it only for [performGlobalAction] (Back, Recents, the
 * notification/quick-settings panels, the power dialog, lock screen) — the framework's only way for
 * a non-privileged app to drive those system gestures. The connected instance is held statically so
 * built-in actions can dispatch a global action when the user has enabled the service in Android
 * Settings. No window content is read.
 */
class ShiroiKumaAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        // The trace is otherwise opened by the first task run; a change of app reported before that,
        // right after a start of the process, left no line (seen 2026-12-28).
        com.sysadmindoc.ruledeck.core.engine.RunTrace.attach(this)
        instance = this
        rebindGaveUpAt = 0L
        // Windows we host died with the previous binding — see [SceneOverlayManager.onAccessibilityServiceGone].
        SceneOverlayManager.onAccessibilityServiceConnected()
    }

    override fun onUnbind(intent: Intent?): Boolean {
        instance = null
        SceneOverlayManager.onAccessibilityServiceGone()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        val wasCurrent = instance === this
        if (wasCurrent) {
            instance = null
            // Idempotent: onUnbind usually ran first and left nothing hosted. Killed outright, it didn't.
            SceneOverlayManager.onAccessibilityServiceGone()
        }
        super.onDestroy()
    }

    // Maintain a foreground-app history from window-state changes — accurate for ALL apps (UsageStats
    // misses some, e.g. emacs). Only a real launchable app entering through an Activity of its own is
    // recorded; widgets, overlays, IME and dialogs are skipped.
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Dormant, not disabled, while the app is stopped. disableSelf() would work, but it drops the
        // accessibility grant — 白い熊 would have to re-enable the service by hand in system settings —
        // so the service stays bound and simply stops feeding the engine.
        if (EngineShutdown.isStopped(this)) return
        val kind = event?.eventType ?: return
        if (kind != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && kind != AccessibilityEvent.TYPE_WINDOWS_CHANGED) return
        // Copied, because the system recycles the event; and off the main thread, because asking a window
        // for its package waits for the app that owns it — up to five seconds when that app is busy, in
        // which nothing of ours could be drawn or touched (白い熊, 2026-12-27: buttons far too late).
        // The usage-stats reader asks the system now, in place of asking every two seconds.
        com.sysadmindoc.ruledeck.automation.app.AppUsageMonitor.poke()
        val change = Change(kind, event.packageName?.toString(), event.className?.toString(), event.windowId)
        synchronized(changes) { changes += change }
        lookups.post(::noteForeground)
    }

    private class Change(val kind: Int, val pkg: String?, val className: String?, val windowId: Int)

    private val changes = ArrayList<Change>()

    /** Takes everything that has come in meanwhile together: a busy app is waited for once, not once per event. */
    private fun noteForeground() {
        val now = synchronized(changes) { changes.toList().also { changes.clear() } }
        if (now.isEmpty()) return
        // The screens the apps have shown, for the history that “previous app” steps through: a stay in
        // front that showed nothing but an in-between screen is not an app 白い熊 worked in (WorkedApps).
        now.forEach {
            if (it.kind == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && it.pkg != null && it.className != null && isActivityOf(it.pkg, it.className)) {
                com.sysadmindoc.ruledeck.core.apps.WorkedApps.sawScreen(it.pkg, it.className)
            }
        }
        // Fork: the app in front is the one whose APPLICATION window holds the focus. Asked of the window
        // list itself, so a widget, popup, toast or overlay (which fire events under their own package)
        // cannot pass for it, and a return to the launcher counts even when it fires no Activity-named
        // event — the miss that left %APP_PACKAGE on Messēji over the home screen, so 通知明滅 treated
        // Messēji as "in front" and swallowed its edge flash (2026-11-01).
        focusedAppPackage()?.let { front ->
            // Before the filters of the history: a gap in the side strips stands only while the app
            // that asked for it holds the focus, whatever kind of app has it now.
            SceneOverlayManager.appInFront(front)
            recordForeground(front)
            return
        }
        now.forEach { if (it.kind == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED && it.pkg != null) noteActivity(it.pkg, it.className, it.windowId) }
    }

    private fun noteActivity(pkg: String, className: String?, windowId: Int) {
        // A window-state change is NOT proof that `pkg` came to the front. Anything that adds or replaces
        // a window inside somebody else's screen fires one tagged with its OWN package: an app widget on
        // the launcher's desktop, a popup, a toast — and our own scene / bubble overlays. On 白い熊's
        // widget-dense 雷起動盤 desktop %APP_PACKAGE therefore flipped within seconds of landing on the
        // home screen (observed: mahojutan, com.android.settings, and jiyusagyoban itself) while
        // raikidoban held the only application window, so every per-app rule keyed on it read the wrong
        // app — the 相撲字時計 blacklist never matched raikidoban and the clock stayed up over it.
        // A real switch names an Activity of `pkg`; a widget or an overlay names a plain View class.
        if (!isActivityOf(pkg, className)) return
        // The screen of a shortcut or widget tap, named by an event that is read after it has gone.
        if (com.sysadmindoc.ruledeck.widget.TapScreens.isTapScreen(pkg, className, packageName)) return
        // Record only real APPLICATION windows — never the IME (keyboard), system tools (screenshot), or
        // overlays. Prefer the window type; if it can't be read, at least exclude IME packages.
        val type = runCatching { windows.firstOrNull { it.id == windowId }?.type }.getOrNull()
        if (type != null && type != AccessibilityWindowInfo.TYPE_APPLICATION) return
        if (type == null && isIme(pkg)) return
        SceneOverlayManager.appInFront(pkg)
        recordForeground(pkg)
    }

    /** The package of the focused APPLICATION window, or null when none has the focus (shade, IME, …). */
    private fun focusedAppPackage(): String? = runCatching {
        windows.firstOrNull { it.type == AccessibilityWindowInfo.TYPE_APPLICATION && it.isFocused }?.let(::packageOf)
    }.getOrNull()?.takeIf { it.isNotBlank() && !isIme(it) }

    private fun recordForeground(pkg: String) {
        // The see-through screen of a shortcut or widget tap is ours and focused, but nobody opened this
        // app: what is in front is still what the tap came from (TapScreens has the measurement).
        if (!com.sysadmindoc.ruledeck.widget.TapScreens.passesForFront(pkg, packageName)) return
        val isApp = launchable.getOrPut(pkg) { packageManager.getLaunchIntentForPackage(pkg) != null }
        if (!isApp) return
        com.sysadmindoc.ruledeck.core.apps.WorkedApps.inFront(pkg)?.let {
            com.sysadmindoc.ruledeck.core.engine.RunTrace.line("passed through $it — not a previous app")
        }
        val changed: Boolean
        synchronized(mru) {
            changed = mru.firstOrNull() != pkg
            mru.remove(pkg)
            mru.add(0, pkg)
            while (mru.size > MRU_CAP) mru.removeAt(mru.lastIndex)
        }
        // Feed the app_foreground EVENT trigger (sets %APP_PACKAGE). Accessibility is reliable on EMUI
        // where UsageStats yields nothing; publish() dedups so the UsageStats poll can't double-fire.
        if (changed) AppForegroundChangedContextEvents.publish(pkg, "windows")
    }

    /**
     * True when [className] is an Activity (or activity-alias) that [pkg] itself declares — the mark of a
     * real app switch. A widget, popup or overlay window names a View class instead, which no manifest
     * declares as an activity, so the lookup fails and the event is ignored. The answer is a manifest
     * fact for as long as the app is installed, so it is cached per class; a package this app cannot see
     * would answer "no" to everything, which is why the manifest holds QUERY_ALL_PACKAGES.
     */
    private fun isActivityOf(pkg: String, className: String?): Boolean {
        if (className.isNullOrBlank()) return false
        return activityCache.getOrPut("$pkg/$className") {
            val declared = runCatching {
                packageManager.getActivityInfo(ComponentName(pkg, className), 0)
            }.isSuccess
            // Once per class, not per event — the desktop's widgets would otherwise flood the log.
            if (!declared) AppLogger.debug(TAG, "foreground: ignoring $pkg/$className — not an activity")
            declared
        }
    }

    private fun isIme(pkg: String): Boolean = imeCache.getOrPut(pkg) {
        (getSystemService(InputMethodManager::class.java)?.enabledInputMethodList ?: emptyList())
            .any { it.packageName == pkg }
    }

    override fun onInterrupt() { /* global actions only */ }

    companion object {
        @Volatile
        private var instance: ShiroiKumaAccessibilityService? = null

        private const val TAG = "RuleDeck"
        private const val MRU_CAP = 30
        private val mru = ArrayList<String>() // most-recent-first foreground apps (incl. our own when opened)
        private val launchable = java.util.concurrent.ConcurrentHashMap<String, Boolean>()
        private val imeCache = java.util.concurrent.ConcurrentHashMap<String, Boolean>()
        private val activityCache = java.util.concurrent.ConcurrentHashMap<String, Boolean>()

        /** Asks windows whose they are, one after the other, so that the app in front is always the last one asked. */
        private val lookups by lazy {
            android.os.Handler(android.os.HandlerThread("app-in-front").apply { start() }.looper)
        }

        /** The app behind each window id. An id is never used again, and its app never changes. */
        private val windowPackages = object : LinkedHashMap<Int, String>(64, 0.75f, true) {
            override fun removeEldestEntry(eldest: MutableMap.MutableEntry<Int, String>?) = size > 64
        }

        /** Asks the app that owns [w] only the first time; null when it does not answer. */
        private fun packageOf(w: AccessibilityWindowInfo): String? {
            synchronized(windowPackages) { windowPackages[w.id] }?.let { return it }
            val name = runCatching { w.root?.packageName?.toString() }.getOrNull()?.takeIf { it.isNotBlank() } ?: return null
            synchronized(windowPackages) { windowPackages[w.id] = name }
            return name
        }

        /** Foreground-app history, most-recent-first — captures every real app the user switches to. */
        val recentApps: List<String> get() = synchronized(mru) { mru.toList() }

        /**
         * The app in front, then the apps 白い熊 worked in before it — [recentApps] without the apps that
         * were only passed through (the scan before an install). What “previous app” steps through.
         */
        val workedApps: List<String> get() = com.sysadmindoc.ruledeck.core.apps.WorkedApps.history()

        /** True when the user has enabled and the system has bound the service. */
        val isConnected: Boolean get() = instance != null

        /**
         * Click the first visible node whose text or description matches one of [candidates].
         *
         * By TEXT rather than by coordinate, and that is the whole point. The Mate XT reports a
         * different geometry folded and unfolded, so a tap at a remembered x/y lands somewhere else
         * on the other panel — see the `mate-xt-folded-screen` notes. A label is the same label in
         * both states.
         *
         * Several candidates because the label is whatever language the phone is in: the camera's
         * mode tabs read 写真 / ビデオ here and Photo / Video elsewhere, and a binding should not
         * break when the locale switches.
         *
         * Walks up from the match to the nearest clickable ancestor: a tab's caption is usually a
         * TextView inside the clickable row, so clicking the exact node that holds the text does
         * nothing at all.
         *
         * @return the label actually clicked, or null when nothing matched in time.
         */
        fun clickByLabel(
            candidates: List<String>,
            packageName: String? = null,
            timeoutMs: Long = 3_000,
            skipFields: Boolean = false,
        ): String? {
            val want = candidates.map { it.trim() }.filter { it.isNotEmpty() }
            if (want.isEmpty()) return null
            val deadline = System.currentTimeMillis() + timeoutMs
            while (System.currentTimeMillis() < deadline) {
                val svc = instance
                val roots = buildList {
                    svc?.rootInActiveWindow?.let { add(it) }
                    // The secure camera sits in its own window over the keyguard, so the "active"
                    // window is not always the one being looked for.
                    svc?.windows?.forEach { w -> w.root?.let { add(it) } }
                }
                for (root in roots) {
                    if (packageName != null && root.packageName?.toString() != packageName) continue
                    findAndClick(root, want, skipFields)?.let { return it }
                }
                Thread.sleep(120)
            }
            return null
        }

        private fun findAndClick(node: AccessibilityNodeInfo?, want: List<String>, skipFields: Boolean): String? {
            if (node == null) return null
            val label = (node.text?.toString() ?: node.contentDescription?.toString())?.trim()
            // [skipFields]: a text field's content is what was typed, not a label. Right after
            // typing an app's name into a search box, the box holds the same words as the result
            // row below it — and comes first in the tree.
            if (label != null && !(skipFields && node.isEditable) && want.any { it.equals(label, ignoreCase = true) }) {
                var target: AccessibilityNodeInfo? = node
                while (target != null && !target.isClickable) target = target.parent
                if (target != null && target.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return label
            }
            for (i in 0 until node.childCount) {
                findAndClick(node.getChild(i), want, skipFields)?.let { return it }
            }
            return null
        }

        /** What [find] saw: the words on the node (empty for a whole window), its app, its place on screen. */
        data class Found(val label: String, val packageName: String, val bounds: android.graphics.Rect)

        /**
         * Where something is on screen, without touching it.
         *
         * With [candidates]: the first node whose text or description is one of them — in any
         * window, or only in windows of [packageName]. Without candidates: the first window of
         * [packageName] itself. The bounds are screen pixels, as the system reports them.
         *
         * Looks once when [timeoutMs] is 0, else again every 120 ms until it turns up.
         * Made for placing an overlay beside a system control (the screenshot thumbnail, 自動改名):
         * the Mate XT's three fold states put it somewhere else each time, and a remembered x/y
         * would be right in one of them.
         */
        fun find(candidates: List<String>, packageName: String? = null, timeoutMs: Long = 0): Found? {
            val want = candidates.map { it.trim() }.filter { it.isNotEmpty() }
            if (want.isEmpty() && packageName.isNullOrEmpty()) return null
            val deadline = System.currentTimeMillis() + timeoutMs
            while (true) {
                val svc = instance ?: return null
                val wins = runCatching { svc.windows }.getOrNull().orEmpty()
                for (w in wins) {
                    if (!packageName.isNullOrEmpty()) {
                        // Our own overlays answer on our main thread, a busy app late or never: neither
                        // is asked for its content when its window cannot be the one looked for.
                        if (w.type == AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY && packageName != svc.packageName) continue
                        if (packageOf(w) != packageName) continue
                    }
                    val root = runCatching { w.root }.getOrNull() ?: continue
                    val pkg = root.packageName?.toString().orEmpty()
                    if (want.isEmpty()) {
                        return Found("", pkg, android.graphics.Rect().also { w.getBoundsInScreen(it) })
                    }
                    findNode(root, want)?.let { node ->
                        val label = (node.text?.toString() ?: node.contentDescription?.toString()).orEmpty().trim()
                        return Found(label, pkg, android.graphics.Rect().also { node.getBoundsInScreen(it) })
                    }
                }
                if (System.currentTimeMillis() >= deadline) return null
                Thread.sleep(120)
            }
        }

        /** One window of an app as [windowsOf] found it. */
        class AppWindow(val id: Int, val bounds: android.graphics.Rect, private val window: AccessibilityWindowInfo) {
            /** The place of the first visible node with one of these [labels]. */
            fun place(labels: List<String>): android.graphics.Rect? {
                val node = findNode(runCatching { window.root }.getOrNull(), labels)?.takeIf { it.isVisibleToUser } ?: return null
                return android.graphics.Rect().also { node.getBoundsInScreen(it) }
            }
        }

        /** The system windows of [packageName] — a thumbnail, not a screen of that app; null without the service. */
        fun windowsOf(packageName: String): List<AppWindow>? {
            val svc = instance ?: return null
            return runCatching { svc.windows }.getOrNull().orEmpty()
                .filter { it.type == AccessibilityWindowInfo.TYPE_SYSTEM && packageOf(it) == packageName }
                .map { w -> AppWindow(w.id, android.graphics.Rect().also { w.getBoundsInScreen(it) }, w) }
        }

        private fun findNode(node: AccessibilityNodeInfo?, want: List<String>): AccessibilityNodeInfo? {
            if (node == null) return null
            val label = (node.text?.toString() ?: node.contentDescription?.toString())?.trim()
            if (label != null && want.any { it.equals(label, ignoreCase = true) }) return node
            for (i in 0 until node.childCount) {
                findNode(node.getChild(i), want)?.let { return it }
            }
            return null
        }

        /**
         * Every window the service can see, front to back, one per line:
         * `package|type|title|left,top,right,bottom`. Type is application / system / input /
         * overlay / split. A window the system does not let the service into has an empty package.
         */
        fun windowList(): List<String> {
            val svc = instance ?: return emptyList()
            return runCatching { svc.windows }.getOrNull().orEmpty().map { w ->
                val pkg = runCatching { w.root?.packageName?.toString() }.getOrNull().orEmpty()
                val type = when (w.type) {
                    AccessibilityWindowInfo.TYPE_APPLICATION -> "application"
                    AccessibilityWindowInfo.TYPE_INPUT_METHOD -> "input"
                    AccessibilityWindowInfo.TYPE_SYSTEM -> "system"
                    AccessibilityWindowInfo.TYPE_ACCESSIBILITY_OVERLAY -> "overlay"
                    AccessibilityWindowInfo.TYPE_SPLIT_SCREEN_DIVIDER -> "split"
                    else -> w.type.toString()
                }
                val b = android.graphics.Rect().also { w.getBoundsInScreen(it) }
                val title = w.title?.toString().orEmpty().replace('|', ' ').replace('\n', ' ')
                "$pkg|$type|$title|${b.left},${b.top},${b.right},${b.bottom}"
            }
        }

        /**
         * Type [text] into a text field of the app in front — the focused one when it is a text
         * field, else the first in the tree. Returns the field's hint or label (for the run log),
         * or null when no field turned up within [timeoutMs].
         *
         * By ACTION_SET_TEXT, not key events: `input text` cannot type Japanese, and an app's name
         * often is Japanese.
         */
        fun typeIntoField(text: String, packageName: String? = null, timeoutMs: Long = 3_000): String? {
            val deadline = System.currentTimeMillis() + timeoutMs
            while (System.currentTimeMillis() < deadline) {
                val svc = instance
                val roots = buildList {
                    svc?.rootInActiveWindow?.let { add(it) }
                    svc?.windows?.forEach { w -> w.root?.let { add(it) } }
                }
                for (root in roots) {
                    if (packageName != null && root.packageName?.toString() != packageName) continue
                    val field = root.findFocus(AccessibilityNodeInfo.FOCUS_INPUT)?.takeIf { it.isEditable }
                        ?: firstEditable(root)
                        ?: continue
                    field.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
                    val args = android.os.Bundle().apply {
                        putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, text)
                    }
                    if (field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)) {
                        return (field.hintText ?: field.viewIdResourceName ?: "text field").toString()
                    }
                }
                Thread.sleep(120)
            }
            return null
        }

        private fun firstEditable(node: AccessibilityNodeInfo?): AccessibilityNodeInfo? {
            if (node == null) return null
            if (node.isEditable && node.isVisibleToUser) return node
            for (i in 0 until node.childCount) firstEditable(node.getChild(i))?.let { return it }
            return null
        }

        /**
         * True when the service is ENABLED in system settings, regardless of whether it is bound right
         * now. The system toggle and the live [isConnected] binding are two different states: EMUI tears
         * the service down and rebinds it across a configuration change (a locale switch) or a
         * memory-pressure reap, so the toggle can read on while [instance] is momentarily null.
         */
        fun isEnabledInSettings(context: Context): Boolean {
            val flat = Settings.Secure.getString(
                context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ) ?: return false
            val me = ComponentName(context, ShiroiKumaAccessibilityService::class.java)
            val splitter = TextUtils.SimpleStringSplitter(':').apply { setString(flat) }
            return splitter.any { ComponentName.unflattenFromString(it) == me }
        }

        /**
         * Await the live binding, tolerating the transient unbind→rebind gap.
         *
         * Returns true at once when already bound, and false at once when the toggle is off — that is
         * genuinely not enabled, and the caller should block honestly rather than stall.
         *
         * The interesting case is **toggle on, nothing bound**, which is two different situations that
         * look identical from inside the app:
         *
         * 1. The transient unbind→rebind gap. EMUI drops the binding across a configuration change or a
         *    memory-pressure reap and puts it back a second or two later. Waiting is exactly right.
         * 2. The framework has marked the service **crashed**. `dumpsys accessibility` then shows it
         *    under `Crashed services` and *not* under `Bound services`, and Android will never re-bind
         *    it on its own — the user has to toggle it off and on. Waiting is futile, forever.
         *
         * Observed on 白い熊's Mate XT on 2026-08-08: state 2, ten minutes after a boot. Every blocked
         * task paid the full [timeoutMs] before failing, on a workspace whose tasks fire by the second.
         *
         * Since the two cannot be told apart, this pays the wait **once** and then backs off for
         * [REBIND_BACKOFF_MS]. A real rebind clears the backoff through [onServiceConnected], so case 1
         * still recovers within a second of the service coming back.
         */
        suspend fun awaitConnected(context: Context, timeoutMs: Long = 3000L): Boolean {
            if (isConnected) return true
            if (!isEnabledInSettings(context)) return false
            val now = SystemClock.elapsedRealtime()
            if (rebindGaveUpAt != 0L && now - rebindGaveUpAt < REBIND_BACKOFF_MS) return false
            val deadline = now + timeoutMs
            while (SystemClock.elapsedRealtime() < deadline) {
                delay(POLL_INTERVAL_MS)
                if (isConnected) return true
            }
            rebindGaveUpAt = SystemClock.elapsedRealtime()
            return false
        }

        /**
         * True when the user has switched the service ON but nothing is bound — the state that makes
         * "enable it in Settings" the wrong thing to tell somebody, because they already have.
         */
        fun isEnabledButNotRunning(context: Context): Boolean =
            !isConnected && isEnabledInSettings(context)

        /** When the last rebind wait gave up, so the next caller does not pay for it again. */
        @Volatile
        private var rebindGaveUpAt = 0L

        /** How long to believe "it is not coming back" before paying for another wait. */
        private const val REBIND_BACKOFF_MS = 60_000L

        private const val POLL_INTERVAL_MS = 100L

        /** The connected service (an AccessibilityService Context), for adding a TYPE_ACCESSIBILITY_OVERLAY. */
        val service: AccessibilityService? get() = instance

        /** Dispatch a GLOBAL_ACTION_* via the connected service; false if not enabled or it failed. */
        fun perform(globalAction: Int): Boolean = instance?.performGlobalAction(globalAction) ?: false
    }
}
