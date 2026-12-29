package com.sysadmindoc.ruledeck.core.shot

import java.net.URI
import java.text.SimpleDateFormat
import java.util.Locale

/** What the system's name of a screenshot says: `Screenshot_20261227_171940_shiroikuma.kako.jpg`. */
data class ShotFileName(val at: Long, val app: String?) {
    companion object {
        private val PATTERN = Regex("""^[^\d]*(\d{8})_(\d{6})(?:_(.+?))?\.[A-Za-z]+$""")
        private val PACKAGE = Regex("""^[A-Za-z][\w]*(\.[A-Za-z][\w]*)+$""")

        fun parse(name: String): ShotFileName? {
            val match = PATTERN.matchEntire(name) ?: return null
            val at = runCatching {
                SimpleDateFormat("yyyyMMddHHmmss", Locale.US).apply { isLenient = false }.parse(match.groupValues[1] + match.groupValues[2])
            }.getOrNull() ?: return null
            return ShotFileName(at.time, match.groupValues[3].takeIf { PACKAGE.matches(it) })
        }
    }
}

/** What the rules decide by. */
data class ShotFacts(
    val app: String = "",
    val site: String = "",
    val kind: String = ShotContext.NONE,
    val title: String = "",
    val text: String = "",
    val codes: List<String> = emptyList(),
    val author: String = "",
    /** The language of the book or page, as its app named it (`en`, `ja` …), or empty. */
    val language: String = "",
    /** The reading of a dictionary entry. */
    val reading: String = "",
    /** What kind of entry: a word, or [ShotContext.KANJI]. */
    val detail: String = "",
)

/**
 * The rules that choose the category directory, one per line, the first that fits wins:
 *
 *     本 = kind:book, app:org.example.reader*
 *     網 = kind:page, site:*.wikipedia.org
 *     他 = *
 *
 * A condition is `app:`, `site:`, `kind:`, `title:`, `text:` or `code:` with `*` for any characters;
 * `title:` and `text:` are found anywhere.
 */
class ShotRules private constructor(private val rules: List<Pair<String, List<(ShotFacts) -> Boolean>>>) {

    fun category(facts: ShotFacts): String = rules.firstOrNull { rule -> rule.second.any { it(facts) } }?.first ?: ""

    /** Every line that fits, in their order: the tags of a picture are read this way. */
    fun all(facts: ShotFacts): List<String> = rules.filter { rule -> rule.second.any { it(facts) } }.map { it.first }.distinct()

    companion object {
        val DEFAULT = """
            辞書 = kind:entry, app:shiroikuma.jisho
            本 = kind:book
            地図 = app:shiroikuma.chizu, app:*.maps, site:mapy.*, site:maps.*
            会話 = app:shiroikuma.jami, app:shiroikuma.messeji, app:shiroikuma.simplex, app:shiroikuma.arcanechat, app:shiroikuma.fairemail
            動画 = kind:video
            網 = kind:page, kind:article
            符号 = code:*
            他 = *
        """.trimIndent()

        /** The tags every filed picture gets, and those of pages and articles (白い熊, 2026-12-29). */
        val DEFAULT_TAGS = """
            [06][277] = *
            [76] = kind:page, kind:article
        """.trimIndent()

        /** @return the rules, and the lines that could not be read */
        fun parse(text: String): Pair<ShotRules, List<String>> {
            val bad = ArrayList<String>()
            val rules = text.lines().map { it.trim() }.filter { it.isNotEmpty() && !it.startsWith("#") }.mapNotNull { line ->
                val name = safeName(line.substringBefore('=', "").trim(), 40)
                val conditions = line.substringAfter('=', "").split(',').map { it.trim() }.filter { it.isNotEmpty() }.map(::condition)
                if (name.isEmpty() || conditions.isEmpty() || conditions.any { it == null }) {
                    bad += line
                    null
                } else name to conditions.filterNotNull()
            }
            return ShotRules(rules) to bad
        }

        private fun condition(text: String): ((ShotFacts) -> Boolean)? {
            if (text == "*") return { true }
            val value = text.substringAfter(':', "").trim()
            if (value.isEmpty()) return null
            val whole = glob(value)
            return when (text.substringBefore(':').trim().lowercase()) {
                "app" -> { f -> whole.matches(f.app) }
                "site" -> { f -> f.site.isNotEmpty() && whole.matches(f.site) }
                "kind" -> { f -> whole.matches(f.kind) }
                "code" -> { f -> f.codes.any(whole::matches) }
                "title" -> { f -> whole.containsMatchIn(f.title) }
                "text" -> { f -> whole.containsMatchIn(f.text) }
                else -> null
            }
        }

        private fun glob(pattern: String): Regex =
            Regex(pattern.split('*').joinToString(".*") { Regex.escape(it) }, setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
    }
}

/** A list of packages, `*` allowed, separated by spaces, commas or lines. */
fun shotAppListed(list: String, app: String?): Boolean = app != null &&
    list.split(' ', ',', '\n').map { it.trim() }.filter { it.isNotEmpty() }.any { entry ->
        Regex(entry.split('*').joinToString(".*") { Regex.escape(it) }).matches(app)
    }

/**
 * The site of a web address. A link in an app's own scheme has none: the word after `://` there is a
 * command of that app (`shiroikuma-simplex://chat?…`, `jami-view://conversation/…`), not a place.
 */
fun siteOf(url: String): String =
    if (!url.startsWith("http://", ignoreCase = true) && !url.startsWith("https://", ignoreCase = true)) ""
    else runCatching { URI(url.substringBefore('#').substringBefore('?')).host }.getOrNull()?.lowercase()?.removePrefix("www.").orEmpty()

/** Without what a file name cannot hold or a shell trips over. */
fun safeName(text: String, length: Int): String =
    text.map { if (it.isISOControl() || it in "/\\:*?\"<>|\u0000") ' ' else it }.joinToString("")
        .replace(Regex("\\s+"), " ").trim().trimStart('.').take(length).trim().trimEnd('.')
