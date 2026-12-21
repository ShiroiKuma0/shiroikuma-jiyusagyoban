package com.sysadmindoc.ruledeck.ui.notifications

import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color

/** The colour an app has in 通知履歴. */
object AppColour {
    /** A colour as 通知明滅 writes it (`#RRGGBB`, `#AARRGGBB`); null for anything else. */
    fun parse(value: String): Color? = runCatching { Color(android.graphics.Color.parseColor(value.trim())) }.getOrNull()

    /**
     * A bright colour for an app that has none of its own: the hue its icon mostly shows, at full
     * strength, so that it reads on black like the colours 白い熊 chose by hand. Grey icons give null.
     */
    fun ofIcon(icon: Bitmap): Color? = com.sysadmindoc.ruledeck.core.notifications.AppLooks.mainHue(icon)?.let { Color(it) }
}
