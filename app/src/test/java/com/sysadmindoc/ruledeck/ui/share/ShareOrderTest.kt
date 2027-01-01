package com.sysadmindoc.ruledeck.ui.share

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The order of the share dialog's pills: what a new destination and a drag do to it. */
class ShareOrderTest {
    @Test fun `a new direct target stands first`() {
        assertEquals(listOf("link:x", "a", "b"), ShareTargets.moved(listOf("a", "b"), null, "link:x"))
    }

    @Test fun `another destination takes the place of the old one`() {
        assertEquals(listOf("a", "link:new", "b"), ShareTargets.moved(listOf("a", "link:old", "b"), "link:old", "link:new"))
        assertEquals(listOf("a", "link:x"), ShareTargets.moved(listOf("a", "link:x"), "link:x", "link:x"))
    }

    @Test fun `apps that do not take this share stay behind the one they followed`() {
        // kept: a, pdf-only, b, c — shown now, after a drag: c, a, b
        assertEquals(listOf("c", "a", "pdf", "b"), ShareTargets.merged(listOf("a", "pdf", "b", "c"), listOf("c", "a", "b")))
        // what stood before every shown one stays in front
        assertEquals(listOf("pdf", "b", "a"), ShareTargets.merged(listOf("pdf", "a", "b"), listOf("b", "a")))
        assertEquals(listOf("a", "b"), ShareTargets.merged(emptyList(), listOf("a", "b")))
    }

    @Test fun `an edit counts only when something differs`() {
        assertFalse(ShareEdit(null, null, null, null, frame = true, text = true).changed)
        assertTrue(ShareEdit("Mine", null, null, null, frame = false, text = false).changed)
        assertTrue(ShareEdit(null, null, SharePicture("x", ofApp = true), null, frame = false, text = false).changed)
    }

    @Test fun `a colour is read as six digits only`() {
        assertEquals(0xFF3399FF.toInt(), readHex("#3399ff"))
        assertEquals(0xFF000000.toInt(), readHex("000000"))
        assertEquals(null, readHex("#39f"))
        assertEquals(null, readHex("#3399fg"))
    }

    @Test fun `the list of apps is searched by name or app ID, and narrowed to the sister apps`() {
        val all = listOf(ShareApp("shiroikuma.jami", "白い熊 GNU Jami", null), ShareApp("com.android.bluetooth", "Bluetooth", null), ShareApp("shiroikuma.kiji", "白い熊 記事", null))
        assertEquals(listOf("shiroikuma.jami"), ShareApps.found(all, " jami ", false).map { it.id })
        assertEquals(listOf("com.android.bluetooth"), ShareApps.found(all, "ANDROID", false).map { it.id })
        assertEquals(listOf("shiroikuma.jami", "shiroikuma.kiji"), ShareApps.found(all, "", true).map { it.id })
        assertEquals(3, ShareApps.found(all, "", false).size)
    }
}
