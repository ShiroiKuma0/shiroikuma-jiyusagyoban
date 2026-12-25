package com.sysadmindoc.ruledeck.core.contexts

import com.sysadmindoc.ruledeck.core.model.ContextSpec
import com.sysadmindoc.ruledeck.core.model.ContextType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The “file” event: one spelling per directory, name patterns, one report per change, the matcher. */
class FileContextEventsTest {
    private fun event(dir: String, name: String) = ContextEvent(
        type = "event",
        matched = true,
        metadata = mapOf("event" to "file", "dir" to dir, "name" to name, "path" to "$dir/$name", "change" to "written"),
    )

    private fun spec(vararg config: Pair<String, String>) =
        ContextSpec(type = ContextType.EVENT, config = mapOf("event" to "file", *config))

    @Test
    fun everySpellingOfSharedStorageIsOneDirectory() {
        val real = "/storage/emulated/0/Pictures/Screenshots"
        assertEquals(real, FileContextEvents.normalise("/sdcard/Pictures/Screenshots"))
        assertEquals(real, FileContextEvents.normalise("/sdcard/Pictures/Screenshots/"))
        assertEquals(real, FileContextEvents.normalise(" /storage/self/primary/Pictures/Screenshots "))
        assertEquals(real, FileContextEvents.normalise(real))
        assertEquals("/storage/emulated/0", FileContextEvents.normalise("/sdcard"))
        // A directory that merely starts with the same letters is not the link.
        assertEquals("/sdcard2/x", FileContextEvents.normalise("/sdcard2/x"))
    }

    @Test
    fun aPatternMatchesTheWholeNameAndCaseCounts() {
        assertTrue(FileContextEvents.nameMatches("Screenshot_20261225_111318_shiroikuma.mpvkakucho.jpg", "Screenshot_*"))
        assertTrue(FileContextEvents.nameMatches("SVID_20261225_174059_1.mp4", "Screenshot_*, SVID_*"))
        assertTrue(FileContextEvents.nameMatches("IMG_20261225_124656.jpg", "IMG_????????_??????.jpg"))
        assertFalse(FileContextEvents.nameMatches("000_2026-12-25_11-13-18.jpg", "Screenshot_*, SVID_*"))
        assertFalse(FileContextEvents.nameMatches(".pending-1798-Screenshot_20261225_111318.jpg", "Screenshot_*"))
        assertFalse(FileContextEvents.nameMatches("screenshot_1.jpg", "Screenshot_*"))
        assertTrue(FileContextEvents.nameMatches("anything.bin", ""))
        assertTrue(FileContextEvents.nameMatches("a*b", "a*b"))
        assertTrue(FileContextEvents.nameMatches("axxb", "a*b"))
        assertFalse(FileContextEvents.nameMatches("axxbc", "a*b"))
    }

    @Test
    fun theSameFileSeenByBothSourcesIsReportedOnce() {
        val path = "/storage/emulated/0/Pictures/Screenshots/test-${System.nanoTime()}.jpg"
        assertTrue(FileContextEvents.firstReport(path, 10_000))
        assertFalse(FileContextEvents.firstReport(path, 10_300))
        // A later change of the same file — a scrolling screenshot taking the first one's place — counts again.
        assertTrue(FileContextEvents.firstReport(path, 10_000 + FileContextEvents.REPEAT_MS))
        assertTrue(FileContextEvents.firstReport("$path.other", 10_300))
    }

    @Test
    fun aProfileHearsOnlyItsOwnDirectory() {
        val shots = "/storage/emulated/0/Pictures/Screenshots"
        val arrived = event(shots, "Screenshot_20261225_111318_shiroikuma.mpvkakucho.jpg")
        assertTrue(ContextMatchEvaluator.matches(spec("dir" to "/sdcard/Pictures/Screenshots"), arrived))
        assertTrue(ContextMatchEvaluator.matches(spec("dir" to "/sdcard/Pictures/Screenshots/", "name" to "Screenshot_*, SVID_*"), arrived))
        assertFalse(ContextMatchEvaluator.matches(spec("dir" to "/sdcard/DCIM/Camera"), arrived))
        assertFalse(ContextMatchEvaluator.matches(spec("dir" to "/sdcard/Pictures/Screenshots", "name" to "SVID_*"), arrived))
        // Without a directory the context watches nothing, so it never matches another profile's files.
        assertFalse(ContextMatchEvaluator.matches(spec(), arrived))
    }

    @Test
    fun theNameMayBeARegex() {
        val arrived = event("/storage/emulated/0/Pictures/Screenshots", "SVID_20261225_174059_1.mp4")
        val dir = "dir" to "/sdcard/Pictures/Screenshots"
        assertTrue(ContextMatchEvaluator.matches(spec(dir, "name" to "^(Screenshot|SVID)_\\d{8}_\\d{6}", "regex" to "true"), arrived))
        assertFalse(ContextMatchEvaluator.matches(spec(dir, "name" to "^Screenshot_\\d{8}", "regex" to "true"), arrived))
    }

    @Test
    fun anotherEventIsNotAFile() {
        val other = ContextEvent(type = "event", matched = true, metadata = mapOf("event" to "fold", "fold" to "folded"))
        assertFalse(ContextMatchEvaluator.matches(spec("dir" to "/sdcard/Pictures/Screenshots"), other))
    }
}
