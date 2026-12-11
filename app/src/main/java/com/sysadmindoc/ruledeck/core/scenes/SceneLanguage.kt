package com.sysadmindoc.ruledeck.core.scenes

import com.sysadmindoc.ruledeck.core.engine.ArgLanguage
import com.sysadmindoc.ruledeck.core.engine.localizedArgs
import com.sysadmindoc.ruledeck.core.model.SceneElement

/**
 * A text in another language, for scene elements: a config key `<key>_<language>` (`text_ja`,
 * `label_cs`) beside `<key>` is used in its place when the app is shown in that language — the same
 * rule, and the same code, as for the arguments of an action ([ArgLanguage], [localizedArgs]).
 *
 * Every reader that DRAWS an element goes through [config]; what is stored, exported, searched,
 * compared and renamed stays the raw map. The variant is chosen first and its `%variables` are
 * filled in afterwards, so a variant is as live as the text it replaces.
 */
object SceneLanguage {

    /**
     * Config keys an element type reads that end in `_en`, `_ja` or `_cs` and are therefore NOT
     * variants. None today — `SceneLanguageTest` reads the renderers and fails when one appears
     * without being listed here.
     */
    val DECLARED_KEYS: Set<String> = emptySet()

    /** [config] as an element is to be drawn when the app is shown in [language]. */
    fun config(config: Map<String, String>, language: String = ArgLanguage.appLanguage()): Map<String, String> =
        localizedArgs(config, language, DECLARED_KEYS)

    /** The config key holding the text the element shows, which the element editor edits. */
    fun textKey(type: com.sysadmindoc.ruledeck.core.model.SceneElementType): String? = when (type) {
        com.sysadmindoc.ruledeck.core.model.SceneElementType.TEXT -> "text"
        com.sysadmindoc.ruledeck.core.model.SceneElementType.BUTTON,
        com.sysadmindoc.ruledeck.core.model.SceneElementType.SLIDER -> "label"
        else -> null
    }

    /** The texts in other languages [config] carries for [textKey]: language → text, blanks left out. */
    fun textVariants(config: Map<String, String>, textKey: String?): Map<String, String> {
        if (textKey == null) return emptyMap()
        val out = LinkedHashMap<String, String>()
        for (language in ArgLanguage.LANGUAGES) {
            val key = ArgLanguage.variantKey(textKey, language)
            if (key in DECLARED_KEYS) continue
            config[key]?.takeIf { it.isNotBlank() }?.let { out[language] = it }
        }
        return out
    }

    /**
     * What the element editor saves: [config] as the form built it, plus the texts in other
     * languages. [edited] (language → text) are the variants of [textKey] as the form shows them — a
     * blank one is not saved. The variants of any other key the new config still has are carried
     * over from [previous] untouched, because the form does not show them and must not drop them.
     */
    fun withVariants(
        config: Map<String, String>,
        textKey: String?,
        edited: Map<String, String>,
        previous: Map<String, String>,
    ): Map<String, String> {
        val out = LinkedHashMap(config)
        for ((key, value) in previous) {
            val variant = ArgLanguage.variantOf(key, DECLARED_KEYS) ?: continue
            if (variant.base != textKey && variant.base in config && value.isNotBlank()) out[key] = value
        }
        if (textKey != null && textKey in config) {
            for ((language, text) in edited) {
                val key = ArgLanguage.variantKey(textKey, language)
                if (language in ArgLanguage.LANGUAGES && key !in DECLARED_KEYS && text.isNotBlank()) out[key] = text
            }
        }
        return out
    }
}

/** This element's config as it is to be drawn in the app's language — see [SceneLanguage]. */
fun SceneElement.localizedConfig(language: String = ArgLanguage.appLanguage()): Map<String, String> =
    SceneLanguage.config(config, language)
