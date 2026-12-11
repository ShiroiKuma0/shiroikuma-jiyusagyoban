package com.sysadmindoc.ruledeck.core.engine

import com.sysadmindoc.ruledeck.core.actions.ActionMetadataRegistry
import java.util.Locale

/**
 * A text in another language: any argument of any action may have a variant `<key>_<language>`
 * (`text_ja`, `title_cs`), used in place of `<key>` when the app is shown in that language (白い熊,
 * 2026-12-11). The base value stays for every other language, so a task written in English keeps
 * working untouched and gains Japanese or Czech one argument at a time.
 *
 * ## What counts as a variant
 *
 * A key `K_xx` is a language variant only when all of this holds:
 * - `xx` is exactly two lowercase ASCII letters and one of [LANGUAGES] — the languages the app can be
 *   set to. So `delay_ms`, `task_id`, `copy_to`, `low_hr` and `max_mb` are ordinary keys;
 * - `K` is not empty;
 * - `K_xx` is not itself a field the action declares in its metadata. A declared field always means
 *   what its action says it means.
 */
object ArgLanguage {

    /**
     * The languages the app can be set to — `localeFilters` in `app/build.gradle.kts`, which is also
     * what the language picker lists. `ArgLanguageTest` fails when the two drift apart.
     */
    val LANGUAGES: Set<String> = linkedSetOf("en", "ja", "cs")

    /** A variant key taken apart. */
    data class Variant(val base: String, val language: String)

    /** The language the app is shown in — the same source `tr()` and the dialogs read. */
    fun appLanguage(): String = Locale.getDefault().language

    fun variantKey(base: String, language: String): String = "${base}_$language"

    /** [key] taken apart when it is a language variant, else null. */
    fun variantOf(key: String, declaredKeys: Set<String> = emptySet()): Variant? {
        val length = key.length
        if (length < 4 || key[length - 3] != '_') return null
        val a = key[length - 2]
        val b = key[length - 1]
        if (a !in 'a'..'z' || b !in 'a'..'z') return null
        val language = key.substring(length - 2)
        if (language !in LANGUAGES || key in declaredKeys) return null
        return Variant(key.substring(0, length - 3), language)
    }

    fun isLanguageVariant(key: String, declaredKeys: Set<String> = emptySet()): Boolean =
        variantOf(key, declaredKeys) != null

    /** [key] itself, or the key it is a variant of. */
    fun baseKey(key: String, declaredKeys: Set<String> = emptySet()): String =
        variantOf(key, declaredKeys)?.base ?: key

    /** The argument keys the action [actionType] declares — none for an action without metadata. */
    fun declaredKeys(actionType: String): Set<String> =
        ActionMetadataRegistry.get(actionType)?.fields?.mapTo(HashSet()) { it.key }.orEmpty()

    /** [localizedArgs] for a step of type [actionType], in the app's language. */
    fun forAction(actionType: String, args: Map<String, String>): Map<String, String> {
        // Most steps carry no variant at all: do not even look the metadata up for those.
        if (args.keys.none { variantOf(it) != null }) return args
        return localizedArgs(args, appLanguage(), declaredKeys(actionType))
    }
}

/**
 * [args] as the action is to see them when the app is shown in [language].
 *
 * - A variant in [language] that is not blank becomes the value of its base key — also when the
 *   arguments carry no base key at all, which is then created.
 * - A blank variant counts as none, and a variant in another language is not used.
 * - The variant keys themselves are taken out: several actions read every argument they are given
 *   (`task.run` hands unknown ones to the called task, `net.download` passes all of them on), and a
 *   stray `text_ja` must not become a parameter. One exception keeps an ordinary key that only looks
 *   like a variant alive: a key in ANOTHER language whose base key is absent stays as it is.
 *
 * Values are not touched — a variant holds `%variables` like any other value, and they are filled in
 * afterwards. Pure; returns [args] itself when it holds no variant.
 */
fun localizedArgs(
    args: Map<String, String>,
    language: String,
    declaredKeys: Set<String> = emptySet(),
): Map<String, String> {
    if (args.keys.none { ArgLanguage.variantOf(it, declaredKeys) != null }) return args
    val out = LinkedHashMap<String, String>(args.size)
    val chosen = LinkedHashMap<String, String>()
    for ((key, value) in args) {
        val variant = ArgLanguage.variantOf(key, declaredKeys)
        when {
            variant == null -> out[key] = value
            variant.language == language -> if (value.isNotBlank()) chosen[variant.base] = value
            variant.base !in args -> out[key] = value
        }
    }
    out.putAll(chosen)
    return out
}
