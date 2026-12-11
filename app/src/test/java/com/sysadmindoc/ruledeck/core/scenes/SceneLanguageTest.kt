package com.sysadmindoc.ruledeck.core.scenes

import com.sysadmindoc.ruledeck.core.engine.ArgLanguage
import com.sysadmindoc.ruledeck.core.model.SceneElement
import com.sysadmindoc.ruledeck.core.model.SceneElementType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.readText

/** A text in another language, for scene elements — `text_ja` beside `text` (see [SceneLanguage]). */
class SceneLanguageTest {

    private val moduleRoot: Path = listOf(Path.of("."), Path.of("app")).first { Files.isDirectory(it.resolve("src/main")) }

    private val config = mapOf(
        "text" to "Battery %BATT%%",
        "text_ja" to "電池 %BATT%%",
        "text_cs" to "Baterie %BATT%%",
        "textSize" to "%SC_Size",
        "bgColor" to "#000000",
    )

    @Test
    fun theVariantWinsInItsLanguage() {
        assertEquals(
            mapOf("text" to "電池 %BATT%%", "textSize" to "%SC_Size", "bgColor" to "#000000"),
            SceneLanguage.config(config, "ja"),
        )
        assertEquals("Baterie %BATT%%", SceneLanguage.config(config, "cs")["text"])
    }

    @Test
    fun englishShowsTheBaseTextAndNoVariantKeyIsLeft() {
        assertEquals(
            mapOf("text" to "Battery %BATT%%", "textSize" to "%SC_Size", "bgColor" to "#000000"),
            SceneLanguage.config(config, "en"),
        )
    }

    @Test
    fun variablesAreLeftForTheRendererToFillIn() {
        // The choice is made on the raw config; nothing is expanded here, in the base or the variant.
        val shown = SceneLanguage.config(config, "ja")
        assertEquals("電池 %BATT%%", shown["text"])
        assertEquals("%SC_Size", shown["textSize"])
    }

    @Test
    fun aConfigWithoutVariantsIsHandedBackAsItIs() {
        val plain = mapOf("label" to "Go", "swipeUp" to "音量 上", "min" to "0")
        assertSame(plain, SceneLanguage.config(plain, "ja"))
    }

    @Test
    fun aBlankVariantFallsBackToTheBaseText() {
        assertEquals(mapOf("label" to "Go"), SceneLanguage.config(mapOf("label" to "Go", "label_ja" to " "), "ja"))
    }

    @Test
    fun aGestureKeyAndTheSliderLabelFollowTheLanguage() {
        val element = SceneElement(
            1, SceneElementType.SLIDER, 0, 0, 100, 40,
            mutableMapOf("label" to "Volume", "label_ja" to "音量", "min" to "0", "max" to "10", "value" to "3", "swipeUp" to "Up", "swipeUp_ja" to "上へ"),
        )
        assertEquals("上へ", element.localizedConfig("ja")["swipeUp"])
        assertEquals("Up", element.localizedConfig("en")["swipeUp"])
        assertEquals("音量", element.localizedConfig("ja")["label"])
    }

    /**
     * The collision list: every config key a scene renderer or the scene editor reads that ends in
     * `_en`, `_ja` or `_cs` would be mistaken for a variant unless [SceneLanguage.DECLARED_KEYS]
     * names it. Today there is none.
     */
    @Test
    fun noConfigKeyAnyElementReadsLooksLikeAVariant() {
        val readers = listOf(
            "com/opentasker/scenes/SceneActivity.kt",
            "com/opentasker/core/scenes/SceneOverlayService.kt",
            "com/sysadmindoc/ruledeck/core/scenes/SceneOverlayLayout.kt",
            "com/sysadmindoc/ruledeck/core/scenes/SceneValidation.kt",
            "com/sysadmindoc/ruledeck/core/scenes/SceneElementDrafts.kt",
            "com/sysadmindoc/ruledeck/core/actions/SceneActions.kt",
            "com/sysadmindoc/ruledeck/ui/screens/SceneLibraryScreen.kt",
        )
        val literal = Regex(""""([A-Za-z0-9_:]+_(?:en|ja|cs))"""")
        val found = readers.flatMap { file ->
            literal.findAll(moduleRoot.resolve("src/main/java/$file").readText()).map { it.groupValues[1] }.toList()
        }.filter { ArgLanguage.variantOf(it) != null }.toSet()
        assertEquals(SceneLanguage.DECLARED_KEYS, found)
        assertEquals("none", SceneLanguage.DECLARED_KEYS.joinToString().ifEmpty { "none" })
    }

    // --- the element editor ---------------------------------------------------------------------

    @Test
    fun theEditorKeepsTheVariantsItShowsAndThoseItDoesNot() {
        val previous = mapOf(
            "label" to "Volume", "label_ja" to "音量", "label_cs" to "Hlasitost",
            "min" to "0", "max" to "10", "value" to "3", "value_ja" to "5", "textSize_ja" to "20",
        )
        val form = mapOf("label" to "Loudness", "min" to "0", "max" to "10", "value" to "3")
        assertEquals(mapOf("ja" to "音量", "cs" to "Hlasitost"), SceneLanguage.textVariants(previous, "label"))
        val saved = SceneLanguage.withVariants(form, "label", edited = mapOf("ja" to "音の大きさ", "cs" to "  "), previous = previous)
        assertEquals(
            // `label_cs` was cleared in the form and is gone; `value_ja` belongs to a key the form
            // still writes and survives; `textSize_ja` has no base key left and goes with it.
            form + mapOf("value_ja" to "5", "label_ja" to "音の大きさ"),
            saved,
        )
    }

    @Test
    fun anElementWithoutATextTakesNoTextVariant() {
        assertEquals(null, SceneLanguage.textKey(SceneElementType.IMAGE))
        val form = mapOf("source" to "content://x")
        assertEquals(form, SceneLanguage.withVariants(form, null, edited = mapOf("ja" to "絵"), previous = emptyMap()))
        assertEquals("text", SceneLanguage.textKey(SceneElementType.TEXT))
        assertEquals("label", SceneLanguage.textKey(SceneElementType.BUTTON))
    }
}
