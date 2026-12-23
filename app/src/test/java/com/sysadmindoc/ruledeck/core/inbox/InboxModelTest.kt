package com.sysadmindoc.ruledeck.core.inbox

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.time.ZoneId

class InboxModelTest {
    private val zone = ZoneId.of("Europe/Prague")

    private val json = """
        {"file": "/sdcard/org/todo.org", "heading": "受信箱", "entries": [
          {"key": "k1", "level": 2, "todo": "TODO", "title": "Ask Petr", "tags": [], "entered": 0,
           "audio": "", "transcript": "", "text": "", "links": [], "children": []},
          {"key": "/sdcard/tmp/m.wav", "level": 2, "todo": "", "title": "Zavolat do servisu", "tags": ["受信箱", "音声覚書"],
           "entered": 1798034731, "audio": "/sdcard/tmp/m.wav", "transcript": "corrected", "text": "Zavolat do servisu.",
           "links": [], "children": [
             {"level": 3, "todo": "", "title": "転写", "tags": [], "text": "Zavolat do servisu.", "links": [], "children": []},
             {"level": 3, "todo": "", "title": "Poznámka", "tags": [], "text": "x", "links": [], "children": []}]},
          {"key": "k3", "level": 2, "title": "Org 9.8", "entered": 1798020000,
           "links": [{"url": "https://orgmode.org/Changes.html", "label": ""}]},
          {"key": "k4", "level": 2, "title": "初場所", "entered": 1798030000, "text": "The banzuke."}
        ]}
    """.trimIndent()

    @Test
    fun `the section is read, and a missing field is empty`() {
        val section = InboxModel.parse(json)!!
        assertEquals("受信箱", section.heading)
        assertEquals(4, section.entries.size)
        val link = section.entries[2]
        assertEquals("", link.todo)
        assertEquals("https://orgmode.org/Changes.html", link.links.single().label)
    }

    @Test
    fun `what is not the section is nothing`() {
        assertNull(InboxModel.parse("[]"))
        assertNull(InboxModel.parse("not json"))
        assertNotNull(InboxModel.parse("{}"))
    }

    @Test
    fun `the kind follows what the entry holds`() {
        val kinds = InboxModel.parse(json)!!.entries.map { it.kind }
        assertEquals(listOf(InboxKind.NOTE, InboxKind.MEMO, InboxKind.LINK, InboxKind.TEXT), kinds)
    }

    @Test
    fun `a memo's transcription is not listed twice`() {
        val memo = InboxModel.parse(json)!!.entries[1]
        assertEquals(listOf("Poznámka"), memo.ownChildren.map { it.title })
        assertEquals(2, memo.children.size)
    }

    @Test
    fun `rows are newest first under their day, the undated last`() {
        val items = InboxModel.items(InboxModel.parse(json)!!.entries, zone)
        val titles = items.map { if (it is InboxItem.Entry) it.entry.title else "#" + (it as InboxItem.Day).day }
        assertEquals(listOf("#2026-12-23", "Zavolat do servisu", "初場所", "Org 9.8", "#null", "Ask Petr"), titles)
    }

    @Test
    fun `the search looks into sublevels and links`() {
        val entries = InboxModel.parse(json)!!.entries
        assertTrue(InboxModel.matches(entries[1], "poznámka"))
        assertTrue(InboxModel.matches(entries[2], "orgmode"))
        assertTrue(InboxModel.matches(entries[0], "  "))
        assertEquals(false, InboxModel.matches(entries[0], "servis"))
    }

    @Test
    fun `a length is minutes and seconds`() {
        assertEquals("", InboxModel.clock(0))
        assertEquals("0:09", InboxModel.clock(9_200))
        assertEquals("1:05", InboxModel.clock(65_000))
    }

    @Test
    fun `a call carries its values percent-encoded`() {
        val list = InboxCalls.address(InboxCalls.OP_LIST, "17", "/sdcard/Android/media/x/emacs/inbox.json")
        assertEquals("org-protocol://shiroikuma-inbox?op=list&out=%2Fsdcard%2FAndroid%2Fmedia%2Fx%2Femacs%2Finbox.json&reply=17", list)
        val edit = InboxCalls.address(InboxCalls.OP_EDIT, "18", "/o", heading = "受信箱", key = "k 1", title = "a+b c", text = "")
        assertEquals(
            "org-protocol://shiroikuma-inbox?op=edit&key=k%201&title=a%2Bb%20c&text=&heading=%E5%8F%97%E4%BF%A1%E7%AE%B1&out=%2Fo&reply=18",
            edit,
        )
        // A part that is left alone is not named at all.
        assertEquals(false, InboxCalls.address(InboxCalls.OP_EDIT, "19", "/o", key = "k", text = "x").contains("title="))
    }

    @Test
    fun `slices of a decoded recording become bars, the loudest being one`() {
        assertEquals(emptyList<Float>(), MemoWaves.bars(emptyList()))
        assertEquals(listOf(0.5f, 1f, 0f), MemoWaves.bars(listOf(0.2f, 0.4f, 0f)))
        val long = MemoWaves.bars(List(1000) { if (it == 999) 0.8f else 0.4f })
        assertEquals(MemoWaves.BARS, long.size)
        assertEquals(1f, long.last(), 0.001f)
        assertEquals(0.5f, long.first(), 0.001f)
        assertEquals(listOf(0f, 0f), MemoWaves.bars(listOf(0f, 0f)))
    }

    @Test
    fun `a recording gives its length and its loudness`() {
        val rate = 16_000
        val frames = rate * 2
        val data = ByteArray(frames * 2)
        // Silence in the first half, a square wave at half volume in the second.
        for (i in frames / 2 until frames) {
            val v = if (i % 2 == 0) 16384 else -16384
            data[2 * i] = (v and 0xFF).toByte(); data[2 * i + 1] = (v shr 8).toByte()
        }
        fun le(v: Int, n: Int) = ByteArray(n) { (v shr (8 * it)).toByte() }
        val file = File.createTempFile("memo", ".wav")
        try {
            file.writeBytes(
                "RIFF".toByteArray() + le(36 + data.size, 4) + "WAVE".toByteArray() +
                    "fmt ".toByteArray() + le(16, 4) + le(1, 2) + le(1, 2) + le(rate, 4) + le(rate * 2, 4) + le(2, 2) + le(16, 2) +
                    "data".toByteArray() + le(data.size, 4) + data,
            )
            val wave = MemoWaves.wav(file)!!
            assertEquals(2000L, wave.millis)
            assertEquals(MemoWaves.BARS, wave.peaks.size)
            assertEquals(0f, wave.peaks.first(), 0.001f)
            assertEquals(1f, wave.peaks.last(), 0.001f)
        } finally {
            file.delete()
        }
    }
}
