package com.sysadmindoc.ruledeck.core.notifications

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.util.LruCache
import androidx.core.graphics.drawable.toBitmap
import com.sysadmindoc.ruledeck.RuleDeckApp_NoHilt

/**
 * An app's icon and colour for the notifications monitor, kept between its updates — the monitor
 * is rewritten at every arrival and must not read the icon and 600 variables each time.
 */
internal object AppLooks {
    private const val ICON_PX = 72
    private const val COLOURS_FOR_MS = 60_000L
    private val icons = LruCache<String, Bitmap>(40)
    private val iconColours = HashMap<String, Int?>()

    @Volatile
    private var named: Map<String, Int> = emptyMap()

    @Volatile
    private var namedAt = 0L

    fun icon(context: Context, pkg: String): Bitmap? {
        icons.get(pkg)?.let { return it }
        val bitmap = runCatching { context.packageManager.getApplicationIcon(pkg).toBitmap(ICON_PX, ICON_PX) }.getOrNull() ?: return null
        icons.put(pkg, bitmap)
        return bitmap
    }

    /** 通知明滅's colours by variable name (`Tsuchi_C_<package with _ for .>`), read at most once a minute. */
    suspend fun colours(): Map<String, Int> {
        val now = System.currentTimeMillis()
        if (now - namedAt < COLOURS_FOR_MS) return named
        named = runCatching {
            RuleDeckApp_NoHilt.awaitDb().variableDao().getAll()
                .filter { it.name.startsWith("Tsuchi_C_") && !it.isSecret }
                .mapNotNull { v -> runCatching { Color.parseColor(v.value.trim()) }.getOrNull()?.let { v.name to it } }
                .toMap()
        }.getOrDefault(named)
        namedAt = now
        return named
    }

    /** The app's colour: 通知明滅's where it has one, else the main hue of its icon, else none. */
    fun colour(context: Context, pkg: String, named: Map<String, Int>): Int? {
        named["Tsuchi_C_" + pkg.replace('.', '_')]?.let { return it }
        synchronized(iconColours) {
            if (pkg in iconColours) return iconColours[pkg]
            val found = icon(context, pkg)?.let { mainHue(it) }
            iconColours[pkg] = found
            return found
        }
    }

    /** A bright colour of the hue the icon mostly shows; null for a grey icon. */
    fun mainHue(icon: Bitmap): Int? {
        val small = Bitmap.createScaledBitmap(icon, 24, 24, true)
        val bins = FloatArray(24)
        val hsv = FloatArray(3)
        for (y in 0 until small.height) {
            for (x in 0 until small.width) {
                val p = small.getPixel(x, y)
                if (Color.alpha(p) < 128) continue
                Color.colorToHSV(p, hsv)
                if (hsv[1] < 0.3f || hsv[2] < 0.25f) continue
                bins[(hsv[0] / 15f).toInt().coerceIn(0, 23)] += hsv[1] * hsv[2]
            }
        }
        val best = bins.indices.maxByOrNull { bins[it] } ?: return null
        if (bins[best] <= 0f) return null
        return Color.HSVToColor(floatArrayOf(best * 15f + 7.5f, 0.85f, 1f))
    }
}
