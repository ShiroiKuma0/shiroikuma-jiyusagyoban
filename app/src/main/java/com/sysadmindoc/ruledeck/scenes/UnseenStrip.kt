package com.sysadmindoc.ruledeck.scenes

import com.sysadmindoc.ruledeck.core.model.Scene
import com.sysadmindoc.ruledeck.core.model.SceneElementType

/**
 * Whether an edge strip paints nothing, so that its window can be given the opacity 0.
 *
 * A window is a layer for the compositor whether anything is drawn in it or not. On 白い熊's phone
 * the display hardware composes up to eight layers by itself; with more the graphics processor
 * redraws the whole screen for every frame any app posts. The nine touch strips of 画面操作 took the
 * home screen from five layers to fourteen, which cost about 14 % of a processor core while the
 * wallpaper moved (measured 2026-12-28). A window of opacity 0 is no layer, and a strip has nothing
 * to show: it only takes swipes.
 *
 * A strip paints nothing when its panel and every element in it are clear: buttons with an empty
 * label, a ground of opacity 0 and no frame. What a button does on a swipe is not painted and does
 * not count. The colours are read through [expand], so the debug colour of 「辺デバッグ表示」 makes the
 * strips layers again for as long as it is on.
 */
internal object UnseenStrip {
    fun paintsNothing(scene: Scene, expand: (String) -> String): Boolean {
        if (!isClear(scene.bgColor?.let(expand))) return false
        if (scene.borderWidth > 0 && !isClear(scene.borderColor?.let(expand))) return false
        return scene.elements.all { element ->
            // A button without a label of its own shows the word "Button", and one without a ground
            // of its own shows the theme's frame: both must be set, the one empty and the other clear.
            element.type == SceneElementType.BUTTON &&
                element.config["label"]?.let { expand(it).isBlank() } == true &&
                isClear(element.config["bgColor"]?.let(expand)) &&
                element.config.none { (key, raw) ->
                    (key in PAINTED || key.startsWith("border", ignoreCase = true)) && expand(raw).isNotBlank()
                }
        }
    }

    /** Settings of a button, beside label, ground and frame, that put something on the screen. */
    private val PAINTED = setOf("icon", "image", "text")

    /** "#00RRGGBB" in any case, with or without the "#". An unset colour is the theme's, never clear. */
    fun isClear(colour: String?): Boolean {
        val hex = colour?.trim()?.removePrefix("#") ?: return false
        return hex.length == 8 && hex.startsWith("00") && hex.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }
    }
}
