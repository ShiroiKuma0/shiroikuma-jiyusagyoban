package com.sysadmindoc.ruledeck.core.huawei.pgnss

import com.sysadmindoc.ruledeck.ProductionSources
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The build must not be able to report success over a store it never rewrote.
 *
 * On 2026-09-06 白い熊's band was still being served a predicted set built on **2026-09-02**, whose
 * 72-hour window had expired 37 hours earlier — through repeated runs whose panel read "Download
 * done, Building the set done". Two consecutive runs produced byte-identical files, the broadcast
 * file included, while the run's own log showed the orbit products downloading correctly.
 *
 * The shape of the fault is in the write path: all six files are assembled in memory and written at
 * the END, so anything that throws before that loop leaves the PREVIOUS set on disk and writes
 * nothing — and the only thing that said so was a variable nobody reads.
 *
 * These are source gates rather than behaviour tests because reproducing the fault needs a real
 * five-day orbit product, a phone-sized fit and several minutes; what has to hold is a property of
 * the code, and it is cheap to state directly.
 */
class PgnssStoreWriteTest {

    @Test
    fun `the build reads its own output back before calling it built`() {
        val body = ProductionSources.block(
            "com/sysadmindoc/ruledeck/core/huawei/pgnss/PredictedSet.kt",
            "val written = LinkedHashMap<String, File>()",
            "return PgnssBuildResult(",
        )
        assertTrue(
            "the write loop must re-read the files it wrote",
            body.contains("reads back stamped"),
        )
        assertTrue(
            "and compare them against the window this run planned",
            body.contains("plan.stamps.first()") && body.contains("throw IOException("),
        )
    }

    @Test
    fun `every exit records whether the set was rebuilt`() {
        val src = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/HuaweiPgnssAction.kt")
        // Success writes the summary; both failure paths write why not. A panel that goes green
        // while the store keeps a four-day-old set is the exact thing being prevented.
        assertTrue("success must record the result", src.contains("PgnssResult\", plain(result.summary))"))
        assertTrue(
            "a cancel must say the set was NOT rebuilt",
            src.contains("NOT REBUILT — cancelled at step"),
        )
        assertTrue(
            "and so must any other failure, carrying its reason",
            src.contains("NOT REBUILT — \$why"),
        )
    }

    @Test
    fun `a copied set carries the window it was built for, and nothing is copied unasked`() {
        val src = ProductionSources.read("com/sysadmindoc/ruledeck/core/actions/HuaweiPgnssAction.kt")
        // The copy runs even on a cancelled run, so a folder of files proves nothing on its own —
        // it looked identical for a set four days dead and one built minutes ago.
        assertTrue("the copy must write a note beside the bytes", src.contains("built.txt"))
        assertTrue("naming the window the files carry", src.contains("window starts"))
        // And it is OFF unless a folder is given. It was defaulted on for exactly one evening, to
        // make a broken set gradeable; diagnostic machinery that outlives its diagnosis is litter
        // in the one folder 白い熊 actually looks at (白い熊, 2026-09-07).
        assertFalse(
            "no default destination — an empty argument must mean do not copy",
            src.contains("DEFAULT_COPY_TO"),
        )
    }

    @Test
    fun `a broadcast file with no ionosphere block does not stop the build`() {
        // The nav files are read in `validate` now, not in `buildExtra` — which is the same fix
        // told twice: the refusal below used to fire AFTER the ten minutes of fitting.
        val body = ProductionSources.block(
            "com/sysadmindoc/ruledeck/core/huawei/pgnss/PredictedSet.kt",
            "private fun readBroadcastNav(",
            "// ── BeiDou ",
        )
        // The header used to be read from brdcNav.first() alone. Today's BRDC is still being
        // written while this runs, so a partial one has no IONOSPHERIC CORR block, the parse threw,
        // and the build died BEFORE its write loop — leaving the previous set on disk and the panel
        // reading "Build done". Four days of 白い熊's walks were served a set from 2026-09-02.
        assertTrue(
            "the header must be searched for across every downloaded day",
            body.contains("for ((file, _) in usable)") && body.contains("if (header == null)"),
        )
        assertTrue(
            "a missing block in one file must not throw out of the loop",
            body.contains("runCatching { Almanac.parseRinexHeader(text) }"),
        )
        assertTrue(
            "and only a total absence is fatal, naming the files",
            body.contains("none of the") && body.contains("ionospheric correction"),
        )
        assertTrue(
            "using a fallback day is worth saying out loud",
            body.contains("today's broadcast file carries none yet"),
        )
    }

    @Test
    fun `the broadcast navigation fetch tries more than one product`() {
        val body = ProductionSources.block(
            "com/sysadmindoc/ruledeck/core/huawei/pgnss/Fetch.kt",
            "fun fetchBrdcNav(",
            "// \u2500\u2500 transport",
        )
        // BRDC00WRD_R stopped carrying IONOSPHERIC CORR entirely — its header is one LEAP SECONDS
        // line — so the only source of GPS Klobuchar disappeared and the build died on it for four
        // days. BRDC00IGS_R has GPSA, GPSB and GPUT; it is a daily published after the day closes,
        // so today 404s and today falls back. A single hard-coded product is the fault itself.
        //
        // The products used to be a list walked against one host. They are a list of SOURCES now,
        // each naming its own product, because the second fault was the same shape one level up:
        // on 2026-09-14 one host's gateway went sour and six builds died although three other data
        // centres were serving the file. Each source carries its own name and path because they are
        // not one product under different roofs — ROB publishes BRDC00GOP_R, GOP BRDC01GOP_R.
        // Matched on the collection, not on the loop's exact syntax: the loop gained an index when
        // the alternatives became single-shot and only the last source kept its retries, and a test
        // that breaks on `withIndex` is testing the spelling rather than the invariant.
        assertTrue("it must walk the list of sources", Regex("""for \(.*BRDC_SOURCES""").containsMatchIn(body))
        assertTrue(
            "one source declining must not end the attempt",
            body.contains("catch (e: IOException)"),
        )
        val src = ProductionSources.read("com/sysadmindoc/ruledeck/core/huawei/pgnss/Fetch.kt")
        // Both products still asked for, and the one with the ionosphere asked for FIRST.
        assertTrue("BRDC00IGS_R is still fetched", src.contains("BRDC00IGS_R_"))
        assertTrue("BRDC00WRD_R is still fetched", src.contains("BRDC00WRD_R_"))
        assertTrue(
            "IGS first, because it is the one with the ionosphere",
            src.indexOf("BRDC00IGS_R_") < src.indexOf("BRDC00WRD_R_"),
        )
        // And the same-day gap has a second answer, which is the only independent one that exists.
        assertTrue("the hourly station fallback must stay", src.contains("fun fetchHourlyNav("))
    }
}
