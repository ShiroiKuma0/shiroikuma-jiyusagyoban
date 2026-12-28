package com.sysadmindoc.ruledeck.automation.sensor

import android.content.Context
import android.graphics.Point
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.HandlerThread
import android.os.SystemClock
import android.view.Surface
import android.view.WindowManager
import com.sysadmindoc.ruledeck.core.contexts.OrientationContextEvents
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import com.sysadmindoc.ruledeck.standby.StandbyHold
import kotlin.math.atan2
import kotlin.math.roundToInt

/**
 * Watches device orientation and fires an "orientation" event when it settles into a new quadrant
 * (portrait / landscape / reverse-portrait / reverse-landscape). Emits only on a quadrant change.
 * Registered for the lifetime of the automation service, like the shake detector.
 *
 * The angle is relative to the device's NATURAL orientation, so on a landscape-natural device (a
 * tablet, or an unfolded foldable) angle 0 is landscape — naming it "portrait" would be backwards.
 * We detect the natural orientation from the real display size (so it also tracks a foldable
 * folding/unfolding) and shift the quadrant accordingly. Driven by the physical sensor, so it fires
 * even when auto-rotate is locked.
 *
 * The accelerometer is read here, on a thread of its own, and no longer through the platform's
 * `OrientationEventListener`, which can only report on the main thread. Android gives every listener
 * of a sensor the readings at the fastest rate ANY app asks for: with a game in front that reads the
 * accelerometer fifty times a second, this listener — which asks for five — got all fifty, and on
 * this phone each costs about 0.6 ms (measured 2026-12-28: a quarter of the main thread's time).
 * The angle is computed exactly as the platform's listener does, see [degreesOf].
 *
 * Under the always-on clock nothing turns with the phone, and the sensor is not listened to
 * ([StandbyHold]): its readings took half a percent of a core for a covered screen (measured
 * 2026-12-28). When the clock leaves the listening starts again, and a phone that was turned
 * meanwhile reports its new direction with the first reading.
 */
class OrientationDetector(context: Context) {

    private val appContext = context.applicationContext
    private val sensors = appContext.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer = sensors?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var thread: HandlerThread? = null
    private var standby: AutoCloseable? = null

    // Everything below is touched on the sensor thread only.
    private var last: String? = null
    private var lastDegrees = UNKNOWN

    // Which way the screen is built is asked of the display, across to the system: once when the
    // direction changes and once a second besides (the phone may have been unfolded meanwhile), not
    // at every reading of the sensor.
    private var lastQuadrant = -1
    private var natural = false
    private var naturalAt = 0L

    private val listener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            val degrees = degreesOf(event.values[0], event.values[1], event.values[2])
            if (degrees == lastDegrees) return
            lastDegrees = degrees
            onOrientationChanged(degrees)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
    }

    private fun onOrientationChanged(orientation: Int) {
        if (orientation == UNKNOWN) return
        val quadrant = quadrantOf(orientation)                 // 0 = device's natural posture
        val now = SystemClock.elapsedRealtime()
        if (quadrant != lastQuadrant || now - naturalAt >= NATURAL_MS) {
            natural = naturalIsLandscape()
            naturalAt = now
            lastQuadrant = quadrant
        }
        val name = nameOf(quadrant, natural)
        if (name == last) return
        last = name
        AppLogger.info(TAG, "Orientation -> $name")
        OrientationContextEvents.publish(name)
    }

    /** True when the device's natural orientation (rotation 0) is landscape — tablets, unfolded foldables. */
    @Suppress("DEPRECATION")
    private fun naturalIsLandscape(): Boolean {
        val display = (appContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager).defaultDisplay
        val size = Point().also { display.getRealSize(it) }
        val rotated = display.rotation == Surface.ROTATION_90 || display.rotation == Surface.ROTATION_270
        val naturalWidth = if (rotated) size.y else size.x   // un-rotate to the rotation-0 dimensions
        val naturalHeight = if (rotated) size.x else size.y
        return naturalWidth > naturalHeight
    }

    @Synchronized
    fun start() {
        val manager = sensors
        val sensor = accelerometer
        if (manager == null || sensor == null) {
            AppLogger.warn(TAG, "Orientation cannot be detected on this device")
            return
        }
        if (thread != null) return
        val own = HandlerThread("orientation").apply { start() }
        thread = own
        standby = StandbyHold.listen(::onStandby)
        if (StandbyHold.up || listen(own)) {
            AppLogger.info(TAG, "Orientation detector started")
        } else {
            standby?.close()
            standby = null
            thread = null
            own.quitSafely()
            AppLogger.warn(TAG, "Orientation cannot be detected on this device")
        }
    }

    // The rate the platform's listener asked for: five readings a second.
    private fun listen(own: HandlerThread): Boolean =
        sensors?.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_NORMAL, Handler(own.looper)) == true

    /** The always-on clock has come ([up]) or left. */
    @Synchronized
    private fun onStandby(up: Boolean) {
        val own = thread ?: return
        sensors?.unregisterListener(listener)
        if (up) return
        // The first reading is judged anew: the direction may have changed under the clock.
        Handler(own.looper).post { lastDegrees = UNKNOWN }
        listen(own)
    }

    @Synchronized
    fun stop() {
        standby?.close()
        standby = null
        sensors?.unregisterListener(listener)
        thread?.quitSafely()
        thread = null
        AppLogger.info(TAG, "Orientation detector stopped")
    }

    companion object {
        private const val NATURAL_MS = 1_000L
        private const val TAG = "RuleDeck"
        internal const val UNKNOWN = -1

        /**
         * The angle the device is turned by, 0 to 359, from one reading of the accelerometer, or
         * [UNKNOWN] while it lies too flat to tell — the arithmetic of the platform's
         * `OrientationEventListener`, kept to the letter.
         */
        internal fun degreesOf(x: Float, y: Float, z: Float): Int {
            val gx = -x
            val gy = -y
            val gz = -z
            // The angle is not to be trusted while most of the weight lies on the screen's axis.
            if ((gx * gx + gy * gy) * 4 < gz * gz) return UNKNOWN
            val angle = atan2(-gy.toDouble(), gx.toDouble()).toFloat() * 57.29577957855f
            var degrees = 90 - angle.roundToInt()
            while (degrees >= 360) degrees -= 360
            while (degrees < 0) degrees += 360
            return degrees
        }

        internal fun quadrantOf(degrees: Int): Int = ((degrees + 45) / 90) % 4

        internal fun nameOf(quadrant: Int, naturalIsLandscape: Boolean): String = if (naturalIsLandscape) {
            when (quadrant) {                                  // natural = landscape (tablet / unfolded foldable)
                0 -> "landscape"
                1 -> "portrait"
                2 -> "reverse-landscape"
                else -> "reverse-portrait"
            }
        } else {
            when (quadrant) {                                  // natural = portrait (phone / folded)
                0 -> "portrait"
                1 -> "landscape"
                2 -> "reverse-portrait"
                else -> "reverse-landscape"
            }
        }
    }
}
