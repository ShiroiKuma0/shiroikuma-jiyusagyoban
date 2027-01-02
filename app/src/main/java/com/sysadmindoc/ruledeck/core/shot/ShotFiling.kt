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
    /** The day a picture diary showed, `2019-08-14`, and which of that day's pictures (from 1), or empty. */
    val date: String = "",
    val page: String = "",
)

/**
 * The rules that choose the category directory, one per line, the first that fits wins:
 *
 *     [06][742][607][00] 書籍の一節 = kind:book, app:org.example.reader*
 *     [06][742][332] 読み物 = kind:page, site:*.wikipedia.org
 *     [06][742][021] その他 = *
 *
 * The name before “=” is the directory; what is shown and kept in the picture is that name without its
 * codes ([plain]).
 *
 * A condition is `app:`, `site:`, `kind:`, `title:`, `text:` or `code:` with `*` for any characters;
 * `title:` and `text:` are found anywhere.
 */
class ShotRules private constructor(private val rules: List<Pair<String, List<(ShotFacts) -> Boolean>>>) {

    fun category(facts: ShotFacts): String = rules.firstOrNull { rule -> rule.second.any { it(facts) } }?.first ?: ""

    /** Every line that fits, in their order: the tags of a picture are read this way. */
    fun all(facts: ShotFacts): List<String> = rules.filter { rule -> rule.second.any { it(facts) } }.map { it.first }.distinct()

    /** The names of all lines, in their order: the directories a picture can be moved into. */
    val names: List<String> get() = rules.map { it.first }.distinct()

    companion object {
        val DEFAULT = """
            [06][742][227][719] 日本語の言葉 = kind:entry, app:shiroikuma.jisho
            [06][742][607][00] 書籍の一節 = kind:book
            [06][742][60] 地図 = app:shiroikuma.chizu, app:*.maps, site:mapy.*, site:maps.*
            [06][742][414] やり取り = app:shiroikuma.jami, app:shiroikuma.messeji, app:shiroikuma.simplex, app:shiroikuma.arcanechat, app:shiroikuma.fairemail
            [06][742][17][193] 動画の一場面 = kind:video
            [06][742][263] あの日の一枚 = kind:day
            [06][742][332] 読み物 = kind:page, kind:article
            [06][742][314] 読み取り = code:*
            [06][742][021] その他 = *
        """.trimIndent()

        /** A directory's name without the codes before it: `[06][742][332] 読み物` → `読み物`. */
        fun plain(name: String): String = name.replace(CODES, "").trim().ifEmpty { name.trim() }

        private val CODES = Regex("""^(\[[^\]]*\]\s*)+""")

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
