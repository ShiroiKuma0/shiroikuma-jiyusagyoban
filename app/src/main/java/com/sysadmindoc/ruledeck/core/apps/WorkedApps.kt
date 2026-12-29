package com.sysadmindoc.ruledeck.core.apps

/**
 * The apps 白い熊 worked in, most recent first — what “previous app” steps through.
 *
 * It is not the list of apps that were in front. A tap on an APK in 白い熊 書類管理 puts the scan
 * screen of 白い熊 応用管理 in front, then its install dialog, then the new app; counted by
 * the front alone, the app before the new one was 応用管理, and the gesture went there instead of
 * back to 書類管理 (白い熊, 2026-12-29). Such a screen is passed through, not worked in.
 *
 * So a stay in front counts only when it has ended, and only when the app showed a screen of its
 * own that is not one of [PASSING]. A stay of which no screen was named counts, as before: a
 * window that gains the focus does not always name its Activity.
 *
 * The app in front right now always stands first, whatever it shows: the gesture starts from it.
 */
object WorkedApps {
    /**
     * The in-between screens, as `package/Activity class`: shown by one app on the way from
     * another to a third, never a place to return to.
     */
    val PASSING: Set<String> = setOf(
        // The VirusTotal scan before an install — started by 書類管理, 火狐 and others with
        // `shiroikuma.oyokanri.action.VT_SCAN`, inside the task of the app that asked.
        "shiroikuma.oyokanri/io.github.muntashirakon.AppManager.scanner.vt.VtReportActivity",
        // The install dialog the scan hands over to, with “Open” at its end — a screen of 応用管理
        // again, in a task of its own. With the scan screen alone in this list the stay had shown two
        // screens, one of them not in it, so it counted, and the gesture went from the app just
        // opened back to 応用管理 (白い熊, 2026-12-29, the same evening).
        "shiroikuma.oyokanri/io.github.muntashirakon.AppManager.apk.installer.PackageInstallerActivity",
        // The link dialog of 白い熊 連結浄化: every link opened in another app — a mail, a message —
        // goes through it to be cleaned, and on to the browser. Counted, the app before the browser
        // was 連結浄化, and the gesture went there instead of back to the mail (白い熊, 2026-12-29).
        // Its settings and its other screens are Activities of their own, so 連結浄化 opened for
        // itself still counts.
        "shiroikuma.renketsujoka/com.trianguloy.urlchecker.dialogs.MainDialog",
    )

    private const val CAP = 30
    private val worked = ArrayList<String>()
    private val seen = HashMap<String, MutableSet<String>>()
    private var front: String? = null

    fun isPassing(pkg: String, className: String): Boolean = "$pkg/$className" in PASSING

    /** [pkg] has shown [className], an Activity of its own — in front, or about to be. */
    @Synchronized
    fun sawScreen(pkg: String, className: String) {
        seen.getOrPut(pkg) { HashSet() } += className
    }

    /**
     * [pkg] is the app in front. The stay of the one before it ends here.
     *
     * @return the app before it when that one was only passed through, else null — for the trace
     */
    @Synchronized
    fun inFront(pkg: String): String? {
        val before = front
        if (before == pkg) return null
        front = pkg
        return before?.takeUnless { leave(it) }
    }

    /** @return whether the stay counted */
    private fun leave(pkg: String): Boolean {
        val screens = seen.remove(pkg).orEmpty()
        if (screens.isNotEmpty() && screens.all { isPassing(pkg, it) }) return false
        worked.remove(pkg)
        worked.add(0, pkg)
        while (worked.size > CAP) worked.removeAt(worked.lastIndex)
        return true
    }

    /** The app in front, then the apps worked in before it, most recent first. */
    @Synchronized
    fun history(): List<String> = listOfNotNull(front) + worked.filter { it != front }

    /** For tests: as after a start of the app. */
    @Synchronized
    fun reset() {
        worked.clear()
        seen.clear()
        front = null
    }
}
