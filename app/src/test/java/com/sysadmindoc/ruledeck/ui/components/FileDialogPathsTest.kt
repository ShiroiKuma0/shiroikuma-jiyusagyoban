package com.sysadmindoc.ruledeck.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FileDialogPathsTest {
    private fun entry(name: String, directory: Boolean, modified: Long = 0) = FileDialogEntry("/sdcard/$name", name, directory, modified, 0)

    @Test
    fun `the phone's own storage is the root of what lies in it`() {
        assertEquals("/sdcard", FileDialogPaths.rootOf("/sdcard"))
        assertEquals("/sdcard", FileDialogPaths.rootOf("/sdcard/〇/[06][742] 切抜"))
        assertEquals("/storage/emulated/0", FileDialogPaths.rootOf("/storage/emulated/0/tmp"))
        assertEquals("/storage/emulated/10", FileDialogPaths.rootOf("/storage/emulated/10"))
        assertTrue(FileDialogPaths.isInternal("/sdcard"))
        assertTrue(FileDialogPaths.isInternal("/storage/emulated/0"))
    }

    @Test
    fun `another volume is a root of its own and anything else starts at the top`() {
        assertEquals("/storage/1A2B-3C4D", FileDialogPaths.rootOf("/storage/1A2B-3C4D/DCIM"))
        assertFalse(FileDialogPaths.isInternal("/storage/1A2B-3C4D"))
        assertEquals("/", FileDialogPaths.rootOf("/data/local/tmp"))
        assertEquals("/", FileDialogPaths.rootOf("/sdcardx/a"))
        assertEquals("/", FileDialogPaths.rootOf("/storage/emulated"))
    }

    @Test
    fun `the steps lead from the root to the directory, each with its own path`() {
        assertEquals(
            listOf("" to "/sdcard", "〇" to "/sdcard/〇", "[06][742] 切抜" to "/sdcard/〇/[06][742] 切抜"),
            FileDialogPaths.steps("/sdcard/〇/[06][742] 切抜"),
        )
        assertEquals(listOf("" to "/sdcard"), FileDialogPaths.steps("/sdcard"))
        assertEquals(listOf("" to "/", "data" to "/data", "local" to "/data/local"), FileDialogPaths.steps("/data/local"))
    }

    @Test
    fun `a size is written in the unit that keeps it short`() {
        assertEquals("0 B", FileDialogPaths.size(0))
        assertEquals("1023 B", FileDialogPaths.size(1023))
        assertEquals("1.00 KB", FileDialogPaths.size(1024))
        assertEquals("17.24 MB", FileDialogPaths.size(18_080_356))
        assertEquals("58.60 GB", FileDialogPaths.size(62_921_271_050))
        assertEquals("1.01 TB", FileDialogPaths.size(1_110_506_944_701))
    }

    @Test
    fun `directories come first, hidden ones only when asked for, and the search narrows`() {
        val all = listOf(entry("b.txt", false, 5), entry("Zeta", true, 1), entry(".hidden", true, 9), entry("alpha", true, 2), entry("A.txt", false, 7))
        assertEquals(listOf("alpha", "Zeta", "A.txt", "b.txt"), FileDialogPaths.shown(all, hidden = false, order = FileDialogOrder.NAME, filter = null).map { it.name })
        assertEquals(listOf(".hidden", "alpha", "Zeta", "A.txt", "b.txt"), FileDialogPaths.shown(all, hidden = true, order = FileDialogOrder.NAME, filter = null).map { it.name })
        assertEquals(listOf("alpha", "Zeta", "A.txt", "b.txt"), FileDialogPaths.shown(all, hidden = false, order = FileDialogOrder.NEWEST, filter = " ").map { it.name })
        assertEquals(listOf("A.txt", "b.txt"), FileDialogPaths.shown(all, hidden = false, order = FileDialogOrder.NEWEST, filter = "TXT").map { it.name })
    }

    @Test
    fun `a file is held back only when its kind is known and not asked for`() {
        assertTrue(FileDialogPaths.fits("image/png", listOf("image/*")))
        assertTrue(FileDialogPaths.fits("text/html", listOf("text/html", "application/json")))
        assertFalse(FileDialogPaths.fits("application/zip", listOf("image/*")))
        assertFalse(FileDialogPaths.fits("imagery/x", listOf("image/*")))
        // A kind the phone does not know, and a place that takes everything.
        assertTrue(FileDialogPaths.fits(null, listOf("image/*")))
        assertTrue(FileDialogPaths.fits("application/zip", listOf("text/html", "*/*")))
        assertTrue(FileDialogPaths.fits("font/ttf", listOf("application/zip", "application/octet-stream")))
        assertTrue(FileDialogPaths.fits("application/zip", emptyList()))
    }

    @Test
    fun `the name of a file is something in one piece`() {
        assertTrue(FileDialogPaths.isName("backup 2026-12-31.zip"))
        assertFalse(FileDialogPaths.isName("  "))
        assertFalse(FileDialogPaths.isName("a/b.zip"))
        assertFalse(FileDialogPaths.isName(".."))
    }

    @Test
    fun `the list is ordered by size and by kind, directories first`() {
        fun entry(name: String, directory: Boolean, size: Long) = FileDialogEntry("/x/$name", name, directory, 0, size)
        val all = listOf(entry("b.txt", false, 5), entry("a.jpg", false, 900), entry("zeta", true, 0), entry("c.JPG", false, 20), entry("alpha", true, 0), entry("plain", false, 1))
        assertEquals(listOf("alpha", "zeta", "a.jpg", "c.JPG", "b.txt", "plain"), FileDialogPaths.shown(all, hidden = false, order = FileDialogOrder.SIZE, filter = null).map { it.name })
        assertEquals(listOf("alpha", "zeta", "plain", "a.jpg", "c.JPG", "b.txt"), FileDialogPaths.shown(all, hidden = false, order = FileDialogOrder.KIND, filter = null).map { it.name })
    }

    @Test
    fun `a typed path is made plain`() {
        assertEquals("/sdcard/tmp", FileDialogPaths.typed("  /sdcard/tmp/ \n"))
        assertEquals("/sdcard/tmp/a b.txt", FileDialogPaths.typed("file:///sdcard/tmp/a b.txt"))
        assertEquals("/", FileDialogPaths.typed("/"))
    }

    @Test
    fun `the look is kept apart for directories, saving, pictures and other files`() {
        assertEquals("directory", FileDialogPaths.group(FileDialogForm.DIRECTORY, pictures = true))
        assertEquals("save", FileDialogPaths.group(FileDialogForm.SAVE, pictures = false))
        assertEquals("pictures", FileDialogPaths.group(FileDialogForm.OPEN_SEVERAL, pictures = true))
        assertEquals("open", FileDialogPaths.group(FileDialogForm.OPEN, pictures = false))
        assertTrue(FileDialogPaths.pictures(listOf("image/*", "video/mp4")))
        assertFalse(FileDialogPaths.pictures(listOf("image/*", "application/pdf")))
        assertFalse(FileDialogPaths.pictures(emptyList()))
    }

    @Test
    fun `the directories used last keep the newest first, each once, six at most`() {
        assertEquals(listOf("/b", "/a", "/c"), FileDialogPaths.used(listOf("/a", "/b", "/c"), "/b"))
        assertEquals(listOf("/n", "/1", "/2", "/3", "/4", "/5"), FileDialogPaths.used(listOf("/1", "/2", "/3", "/4", "/5", "/6"), "/n"))
    }

    @Test
    fun `a file has the icon of its kind`() {
        assertEquals(kindIcon("a.PNG"), kindIcon("b.jpg"))
        assertEquals(kindIcon("notes"), kindIcon("x.unknownkind"))
        assertTrue(kindIcon("a.apk") != kindIcon("a.zip"))
    }
}
