package com.sysadmindoc.ruledeck.core.huawei.pgnss

import java.io.File
import java.io.IOException
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * EGM96 must never stop a build.
 *
 * On 2026-12-31 ICGEM went down and forty-eight scheduled builds in a row died on this one file,
 * which has not changed since 1998. These tests run with EVERY host dead, which is the state that
 * day was in, and ask that a gravity field comes out anyway — and that a failure says which file
 * and which host it was, where the notification read only "Read timed out".
 */
class Egm96SupplyTest {

    @get:Rule val temp = TemporaryFolder()

    /** No host answers: every call dies the way a dead network does. */
    private val dead: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(Interceptor { throw IOException("Read timed out") })
        .build()

    @Test
    fun `with every host dead the excerpt in the app is the gravity field`() {
        val got = PgnssFetcher(temp.newFolder(), dead, temp.newFolder("store")).fetchEgm96()
        assertEquals("EGM96-deg36.gfc", got.name)
        val field = Egm96.read(got, PgnssConstants.NMAX_DEFAULT)
        // -J2, the number everybody knows; what the build itself checks before it integrates.
        assertEquals(-1.0826e-3, field.c(2, 0), 1e-7)
    }

    @Test
    fun `the excerpt gives the same numbers as the file it was cut from`() {
        val excerpt = PgnssFetcher::class.java.getResourceAsStream(PgnssFetcher.EGM96_BUNDLED)
        assertNotNull(excerpt)
        val ours = Egm96.read(excerpt!!, PgnssConstants.NMAX_DEFAULT)
        val reference = Egm96.read(
            javaClass.getResourceAsStream("/pgnss/egm96-deg12.gfc")!!,
            PgnssConstants.NMAX_DEFAULT,
        )
        assertTrue(ours.c.contentEquals(reference.c))
        assertTrue(ours.s.contentEquals(reference.s))
    }

    @Test
    fun `the excerpt reaches degree 36 and is complete to there`() {
        val records = PgnssFetcher::class.java.getResourceAsStream(PgnssFetcher.EGM96_BUNDLED)!!
            .bufferedReader().useLines { lines -> lines.count { it.startsWith("gfc") } }
        // (0,0), then every order of every degree from 2 to 36: 1 + (37 * 38 / 2 - 3).
        assertEquals(701, records)
    }

    @Test
    fun `a kept copy that is not the file is deleted and not used`() {
        val store = temp.newFolder("store")
        val kept = File(store, PgnssFetcher.EGM96_KEPT).apply { writeText("gfc 2 0 truncated") }
        val got = PgnssFetcher(temp.newFolder(), dead, store).fetchEgm96()
        assertFalse(kept.exists())
        assertEquals("EGM96-deg36.gfc", got.name)
    }

    @Test
    fun `a failed download names its file and its host`() {
        try {
            PgnssFetcher(temp.newFolder(), dead)
                .fetch("EGM96.gfc", "https://icgem.gfz-potsdam.de/getmodel/x", PgnssFetcher::looksLikeGfc, attempts = 1)
            fail("a dead host must not produce a file")
        } catch (e: IOException) {
            assertEquals("EGM96.gfc from icgem.gfz-potsdam.de: Read timed out", e.message)
        }
    }
}
