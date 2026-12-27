package com.sysadmindoc.ruledeck.core.shot

import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import javax.imageio.ImageIO

class ShotRealScreensTest {
    @Test fun look() {
        val dir = File(System.getenv("SHOT_SAMPLES") ?: ""); assumeTrue(dir.isDirectory)
        for (n in listOf("epub_open", "pdf_open", "pdf_fold", "epub2_open", "epub19_fold", "kiji_open", "kiji_fold", "kako_open3", "kako4_fold")) {
            val words = ShotWords.parse(File(dir, "wp_$n.txt").readLines().first { it.startsWith("words=") }.removePrefix("words="))
            val im = ImageIO.read(File(dir, "wp_$n.png")); val px = im.getRGB(0, 0, im.width, im.height, null, 0, im.width)
            val g = ShotGray.of(px, im.width, im.height)
            val t = System.nanoTime(); val s = ShotSnap.snap(words, g); val ms = (System.nanoTime() - t) / 1000000
            println("SHOT $n words=${words.size} ground=${g.ground} cut=${ShotSnap.cutShare(words, g)} misses=${ShotSnap.misses(words, g)} moved=${words.indices.count { words[it] != s[it] }} cutAfter=${ShotSnap.cutShare(s, g)} ms=$ms")
            val u = ShotWords.units(words); val seen = HashSet<Int>()
            println("   joined=${u.count { it.lead.isEmpty() }} :: " + ShotWords.fullText(u).replace("\n", " ¶ ").take(420))
            val at = u.size / 2; val m = ShotMark.of(u, ShotWords.sentenceAt(u, at)); println("   line=${m.line}")
            ShotMarker.paint(px, im.width, im.height, m.shotRects()).forEach { p -> if (p.rect.width > 0) im.setRGB(p.rect.left, p.rect.top, p.rect.width, p.rect.height, p.pixels, 0, p.rect.width) }
            val c = m.shotRects(); val y = maxOf(0, c.first().top - 120); ImageIO.write(im.getSubimage(0, y, im.width, minOf(im.height - y, c.last().bottom - c.first().top + 240)), "png", File(dir, "mk_$n.png"))
            if (System.getenv("SHOT_SENTENCES") != null) for (i in u.indices step 25) { val r = ShotWords.sentenceAt(u, i); if (seen.add(r.first)) println("   · ${ShotWords.text(u, r)}  [${ShotWords.lines(u, r).size} lines]") }
        }
    }
}
