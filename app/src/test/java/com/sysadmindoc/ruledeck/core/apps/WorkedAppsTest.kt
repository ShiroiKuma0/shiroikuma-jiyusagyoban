package com.sysadmindoc.ruledeck.core.apps

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class WorkedAppsTest {
    private val files = "shiroikuma.shoruikanri"
    private val fileList = "me.zhanghai.android.files.filelist.FileListActivity"
    private val apps = "shiroikuma.oyokanri"
    private val scan = "io.github.muntashirakon.AppManager.scanner.vt.VtReportActivity"
    private val installer = "io.github.muntashirakon.AppManager.apk.installer.PackageInstallerActivity"
    private val appList = "io.github.muntashirakon.AppManager.main.MainActivity"
    private val browser = "shiroikuma.kako"
    private val fresh = "org.example.fresh"
    private val mail = "shiroikuma.mail"
    private val links = "shiroikuma.renketsujoka"
    private val linkDialog = "com.trianguloy.urlchecker.dialogs.MainDialog"
    private val linkSettings = "com.trianguloy.urlchecker.activities.MainActivity"

    @Before fun start() = WorkedApps.reset()

    private fun open(pkg: String, screen: String? = null) {
        screen?.let { WorkedApps.sawScreen(pkg, it) }
        WorkedApps.inFront(pkg)
    }

    @Test fun `apps are listed most recent first, the one in front first`() {
        open(browser, "a.Main")
        open(files, fileList)
        open(fresh, "b.Main")
        assertEquals(listOf(fresh, files, browser), WorkedApps.history())
    }

    @Test fun `after an install from the file manager the app before the new one is the file manager`() {
        open(browser, "a.Main")
        open(files, fileList)
        open(apps, scan)
        open(fresh, "b.Main")
        assertEquals(listOf(fresh, files, browser), WorkedApps.history())
    }

    @Test fun `the install dialog after the scan is passed through as well`() {
        // As recorded on the phone on 2026-12-29 at 23:06: the scan, the install dialog, “Open”.
        open(browser, "a.Main")
        open(files, fileList)
        open(apps, scan)
        WorkedApps.sawScreen(apps, installer)
        open(fresh, "b.Main")
        assertEquals(listOf(fresh, files, browser), WorkedApps.history())
    }

    @Test fun `the install dialog alone is passed through`() {
        open(browser, "a.Main")
        open(apps, installer)
        open(fresh, "b.Main")
        assertEquals(listOf(fresh, browser), WorkedApps.history())
    }

    @Test fun `an install started inside the app manager leaves it a previous app`() {
        open(files, fileList)
        open(apps, appList)
        WorkedApps.sawScreen(apps, installer)
        open(fresh, "b.Main")
        assertEquals(listOf(fresh, apps, files), WorkedApps.history())
    }

    @Test fun `after a link from a mail the app before the browser is the mail`() {
        open(files, fileList)
        open(mail, "c.Main")
        open(links, linkDialog)
        open(browser, "a.Main")
        assertEquals(listOf(browser, mail, files), WorkedApps.history())
    }

    @Test fun `the link cleaner opened for itself counts, with a link checked in it too`() {
        open(mail, "c.Main")
        open(links, linkSettings)
        WorkedApps.sawScreen(links, linkDialog)
        open(browser, "a.Main")
        assertEquals(listOf(browser, links, mail), WorkedApps.history())
    }

    @Test fun `the app passed through is named once, for the trace`() {
        open(files, fileList)
        assertEquals(null, WorkedApps.inFront(apps.also { WorkedApps.sawScreen(it, scan) }))
        assertEquals(apps, WorkedApps.inFront(fresh))
        assertEquals(null, WorkedApps.inFront(files))
    }

    @Test fun `a scan does not move the app manager from where it stood`() {
        open(apps, appList)
        open(browser, "a.Main")
        open(files, fileList)
        open(apps, scan)
        open(fresh, "b.Main")
        assertEquals(listOf(fresh, files, browser, apps), WorkedApps.history())
    }

    @Test fun `the scan screen itself is where the gesture starts from`() {
        open(browser, "a.Main")
        open(files, fileList)
        open(apps, scan)
        assertEquals(listOf(apps, files, browser), WorkedApps.history())
    }

    @Test fun `the app manager opened for itself counts, with a scan in it too`() {
        open(files, fileList)
        open(apps, appList)
        WorkedApps.sawScreen(apps, scan)
        open(fresh, "b.Main")
        assertEquals(listOf(fresh, apps, files), WorkedApps.history())
    }

    @Test fun `a stay of which no screen was named counts`() {
        open(files, fileList)
        open(apps)
        open(fresh, "b.Main")
        assertEquals(listOf(fresh, apps, files), WorkedApps.history())
    }

    @Test fun `a screen named before its app has the focus belongs to that stay`() {
        open(files, fileList)
        WorkedApps.sawScreen(apps, scan)
        WorkedApps.inFront(files)
        WorkedApps.inFront(apps)
        open(fresh, "b.Main")
        assertEquals(listOf(fresh, files), WorkedApps.history())
    }

    @Test fun `one stay is one entry, however often the front is reported`() {
        open(files, fileList)
        repeat(3) { WorkedApps.inFront(files) }
        open(fresh, "b.Main")
        open(files, fileList)
        assertEquals(listOf(files, fresh), WorkedApps.history())
    }
}
