package com.sysadmindoc.ruledeck.standby

import kotlin.math.exp
import kotlin.math.sqrt

/**
 * What the accelerometer says about the phone under the clock: that it was moved, and whether it
 * lies face down.
 *
 * It reads no clock of its own: the time between two readings comes from their time stamps, so the
 * same movement is judged alike however often the sensor reports.
 *
 * The session asks for a reading every [PERIOD_US] — five a second, the slowest the Master's
 * accelerometer gives. Until 1.7.5+000 it was 200 a second, to feel a knock on a dark panel, and
 * on the main thread: the sensor does not batch, EMUI looks the display up for every reading, and
 * the clock cost a quarter of a core in the app and as much again in the system's sensor path
 * (measured 2026-12-27 and 2026-12-28). 白い熊, 2026-12-28: no knock is needed — a lit panel feels
 * the finger, and picking the phone up may be noticed slowly.
 *
 * Not safe for several threads: fed by the one thread the sensor reports on.
 */
class StandbyMotion {
    private var mean: FloatArray? = null
    private var gravityZ = 0f
    private var lastNs = 0L
    private var lastMoveNs = 0L
    private var moved = false

    /**
     * Whether the phone lies face down, by the slow part of the reading across the screen — once
     * it has lain so for [TURN_SETTLE_NS]. A phone that is being unfolded, or turned in the hand,
     * passes the border several times within a second, and every turn darkens or lights the panel
     * and blinks the fingerprint reader: on 2026-12-28 at 14:11:26 twelve turns in three seconds
     * blinked the reader eighteen times.
     */
    var faceDown = false
        private set

    /** Since when the reading has stood on the other side than [faceDown]; [NOT_TURNING] while it does not. */
    private var turningSinceNs = NOT_TURNING

    /**
     * One reading. Returns [MOVED], [TURNED], both or 0.
     *
     * @param threshold how far a reading must stand off the slow mean, in m/s²
     * @param settled false in the first moments, which belong to the hand that has just put the
     *   phone down: the means are followed, and nothing is reported
     */
    fun feed(timeNs: Long, x: Float, y: Float, z: Float, threshold: Float, settled: Boolean): Int {
        val slow = mean ?: floatArrayOf(x, y, z).also { mean = it; gravityZ = z; lastNs = timeNs }
        // A gap — the sensor asked anew, or a clock that jumped — counts as one slow step.
        val seconds = ((timeNs - lastNs) / 1e9f).let { if (it <= 0f) PERIOD_US / 1e6f else it.coerceAtMost(LONGEST_STEP_S) }
        lastNs = timeNs
        val dx = x - slow[0]
        val dy = y - slow[1]
        val dz = z - slow[2]
        val follow = 1f - exp(-seconds / MEAN_S)
        slow[0] += follow * dx
        slow[1] += follow * dy
        slow[2] += follow * dz
        gravityZ += (1f - exp(-seconds / GRAVITY_S)) * (z - gravityZ)
        if (!settled) return 0
        var what = 0
        if (sqrt(dx * dx + dy * dy + dz * dz) >= threshold && (!moved || timeNs - lastMoveNs >= MOVE_REPEAT_NS)) {
            moved = true
            lastMoveNs = timeNs
            what = what or MOVED
        }
        val down = gravityZ < FACE_DOWN_Z
        when {
            down == faceDown -> turningSinceNs = NOT_TURNING
            turningSinceNs == NOT_TURNING -> turningSinceNs = timeNs
            timeNs - turningSinceNs >= TURN_SETTLE_NS -> {
                faceDown = down
                turningSinceNs = NOT_TURNING
                what = what or TURNED
            }
        }
        return what
    }

    companion object {
        const val MOVED = 1
        const val TURNED = 2

        /** Five readings a second. */
        const val PERIOD_US = 200_000

        // The means were stepped by 0.05 and 0.02 per reading when there were 200 readings a second;
        // these are the same means told in time.
        private const val MEAN_S = 0.0975f
        private const val GRAVITY_S = 0.2475f
        private const val LONGEST_STEP_S = 0.5f
        private const val MOVE_REPEAT_NS = 500_000_000L
        private const val FACE_DOWN_Z = -7.5f

        /** How long the phone must lie the other way round before that is taken for a turn. */
        private const val TURN_SETTLE_NS = 1_000_000_000L
        private const val NOT_TURNING = Long.MIN_VALUE
    }
}
