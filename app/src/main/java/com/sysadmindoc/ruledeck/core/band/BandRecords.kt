package com.sysadmindoc.ruledeck.core.band

/**
 * Per-stream record parsers. Pure Kotlin, no Android — these are the part that has to be right, and
 * the golden frames in BandRecordsTest are real bytes off 白い熊's band.
 *
 * Records tile from offset 0 at the stream's stride, and **each record repeats a 3-byte prefix**
 * (opcode, sequence index, 0x00) — so every field offset below is *within a record*, not within the
 * frame.
 *
 * Every record is validated by its BCD date field. A slice whose nibbles are not valid BCD, or which
 * is all 0x00 / 0xFF, is discarded rather than invented. That is what makes it safe to slice records
 * out of a frame *before* checking for the stream terminator: if a terminator ever does carry real
 * records we keep them, and if it is a pure sentinel every slice fails validation.
 */

/** The metric names used in band_samples, the JSONL and the census. */
object BandMetric {
    const val HEART_RATE = "hr"
    const val HRV = "hrv"
    const val VASCULAR = "vascular"
    const val HRV_HEART_RATE = "hrv_hr"
    const val STRESS = "stress"
    const val SYSTOLIC = "sbp"
    const val DIASTOLIC = "dbp"
    const val TEMPERATURE = "temp"
    const val SPO2 = "spo2"
    const val STEPS_MINUTE = "steps_min"
    const val STEPS_BUCKET = "steps_10m"
    const val CALORIES_BUCKET = "kcal_10m"
    const val DISTANCE_BUCKET = "dist_10m"
}
