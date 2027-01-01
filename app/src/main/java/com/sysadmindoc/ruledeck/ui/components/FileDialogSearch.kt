package com.sysadmindoc.ruledeck.ui.components

import com.sysadmindoc.ruledeck.core.files.NameFacts
import com.sysadmindoc.ruledeck.core.files.TagCounts
import com.sysadmindoc.ruledeck.core.files.TagName
import com.sysadmindoc.ruledeck.core.files.TagQuery
import com.sysadmindoc.ruledeck.core.files.TagTyping
import com.sysadmindoc.ruledeck.core.shot.ShotTag
import com.sysadmindoc.ruledeck.core.shot.ShotTagList
import com.sysadmindoc.ruledeck.core.shot.ShotTags
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import java.util.BitSet
import java.util.Locale

/*
 * The search of the file dialog (black-yellow skill, “File dialog”, part “The search”; 白い熊, 2026-12-31):
 * the names in the open directory and in all directories below it, by a part of the name, by tags, or by
 * a regular expression.
 *
 * The tree is walked ONCE per search and its names are kept in memory — a name and the number of its
 * directory, nothing is written anywhere; every further key and chip filters that list, and results
 * appear while the walk is still running. This is how 白い熊 書類管理 does it (`filelist/SkSearchSession.kt`),
 * and the rules of a name and of a query are its rules too: `core/files/NameSearch.kt`.
 *
 * Nothing in this file draws; the panel is in `FileDialog.kt`.
 */

/** How what is typed is read. */
internal enum class FileSearchWay { NAME, TAGS, REGEX }

/** The kinds of file a search can be narrowed to; every entry is of exactly one. */
internal enum class FileSearchKind {
    PICTURES, VIDEOS, AUDIO, DOCUMENTS, ARCHIVES, APPS, DIRECTORIES, OTHER;

    val chip: String get() = FileSearchChip.KIND + name

    companion object {
        fun of(name: String, isDirectory: Boolean): FileSearchKind = if (isDirectory) DIRECTORIES else when (FileDialogPaths.ending(name)) {
            "jpg", "jpeg", "png", "gif", "webp", "bmp", "heic", "heif", "avif", "svg" -> PICTURES
            "mp4", "mkv", "webm", "mov", "avi", "3gp", "m4v" -> VIDEOS
            "mp3", "flac", "ogg", "opus", "m4a", "wav", "aac", "wma" -> AUDIO
            "apk", "apks", "xapk" -> APPS
            "zip", "7z", "rar", "tar", "gz", "xz", "bz2", "zst" -> ARCHIVES
            "pdf", "epub", "mobi", "azw3", "djvu", "doc", "docx", "odt", "rtf", "xls", "xlsx", "ods", "ppt", "pptx", "odp",
            "txt", "md", "org", "json", "xml", "html", "htm", "csv", "tsv", "yaml", "yml", "ini", "conf", "srt" -> DOCUMENTS
            else -> OTHER
        }
    }
}

/** The names of the filters, as they are kept in the state of a search. */
internal object FileSearchChip {
    const val KIND = "k:"
    const val TAG = "t:"
    const val UNTAGGED = "u"
}

/** What is looked for: the text as typed, how it is read, the filters that are on, and the order of what is found. */
internal data class FileSearchSpec(val query: String, val regex: Boolean, val chips: Set<String>, val order: FileDialogOrder) {
    /** Nothing typed and nothing chosen: the directory is shown as it is. */
    val idle: Boolean get() = query.isBlank() && chips.isEmpty()
}

/** One directory of the results: where it is, how it is named from the searched directory, and what was found in it. */
internal class FileSearchGroup(val path: String, val name: String, val entries: List<FileDialogEntry>)

/** A tag as the tag help offers it: the form written into names, another word that finds it, how many names carry it. */
internal class FileSearchTag(val name: String, val also: String, val count: Int)

/**
 * What a search has found so far, counted. The kinds are counted before a kind is chosen (they are the
 * shares of the bar); codes, years and tags of what is left, the most used first. [allCodes], [allYears]
 * and [allTags] are those of every name in the searched directory and below, for the tag help.
 */
internal class FileSearchFound(
    val groups: List<FileSearchGroup> = emptyList(),
    val found: Int = 0,
    /** How many of [found] are in [groups]; fewer when there are too many to list. */
    val listed: Int = 0,
    /** The names walked so far. */
    val total: Int = 0,
    val done: Boolean = false,
    /** A query that cannot be read (a broken regular expression). */
    val error: String? = null,
    val kinds: List<Pair<FileSearchKind, Int>> = emptyList(),
    val codes: List<Pair<String, Int>> = emptyList(),
    val years: List<Pair<String, Int>> = emptyList(),
    val tags: List<Pair<String, Int>> = emptyList(),
    val untagged: Int = 0,
    val allCodes: List<Pair<String, Int>> = emptyList(),
    val allYears: List<Pair<String, Int>> = emptyList(),
    val allTags: List<Pair<String, Int>> = emptyList(),
)

/** One search of a directory tree: walk once, filter many times. */
internal class FileSearch(private val root: File, private val hidden: Boolean) {
    private val lock = Any()

    // The walked tree, appended to by the walk under the lock.
    private val directories = ArrayList<String>()
    private val names = ArrayList<String>()
    private var parents = IntArray(1024)
    private val isDirectory = BitSet()
    private var walked = false

    // The tags of every name walked, counted as the names come in.
    private val countLock = Any()
    private var counted = 0
    private val all = TagCounts()

    /**
     * Reads the tree below the directory, level by level, so that what is near comes first. Blocks; meant
     * for a thread of its own. [active] is asked between directories and ends the walk when it says no.
     */
    fun walk(active: () -> Boolean = { true }) {
        val queue = ArrayDeque<File>()
        queue += root
        var count = 0
        while (queue.isNotEmpty() && active() && count < MOST_NAMES) {
            val directory = queue.removeFirst()
            val kept = (directory.listFiles() ?: continue).filter { hidden || !it.name.startsWith(".") }
            if (kept.isEmpty()) continue
            val below = BooleanArray(kept.size) { kept[it].isDirectory }
            synchronized(lock) {
                val number = directories.size
                directories += directory.path
                kept.forEachIndexed { at, file ->
                    if (names.size == parents.size) parents = parents.copyOf(parents.size * 2)
                    parents[names.size] = number
                    if (below[at]) isDirectory.set(names.size)
                    names += file.name
                }
            }
            count += kept.size
            kept.forEachIndexed { at, file -> if (below[at]) queue += file }
        }
        synchronized(lock) { walked = true }
    }

    /**
     * What [spec] finds, again and again while the walk goes on, and a last time when it has ended.
     * [list] is the tag list, through which a word finds its tag.
     */
    fun results(spec: FileSearchSpec, list: List<ShotTag>): Flow<FileSearchFound> = flow {
        val run = Run(spec, list)
        while (true) {
            // Asked before the names are read: what comes in between is caught by the next round.
            val done = synchronized(lock) { walked }
            emit(run.advance(done))
            if (done) break
            delay(ROUND_MILLIS)
        }
    }.flowOn(Dispatchers.IO)

    private class Hit(val directory: Int, val name: String, val isDirectory: Boolean)

    /** One query over the names: it keeps what it found and goes on where it stopped. */
    private inner class Run(private val spec: FileSearchSpec, list: List<ShotTag>) {
        private val query = TagQuery.parse(spec.query, spec.regex, list)
        private val tagChips = spec.chips.filter { it.startsWith(FileSearchChip.TAG) }.map { ShotTags.fold(it.substring(FileSearchChip.TAG.length)) }
        private val kindChips = spec.chips.filter { it.startsWith(FileSearchChip.KIND) }.toSet()
        private val untaggedChip = FileSearchChip.UNTAGGED in spec.chips
        private var scanned = 0
        private val found = ArrayList<Hit>()
        private val counts = TagCounts()
        private val kindCounts = IntArray(FileSearchKind.entries.size)
        // Date and size are read for what is listed only, and once.
        private val entries = HashMap<String, FileDialogEntry>()

        suspend fun advance(done: Boolean): FileSearchFound {
            val newNames: List<String>
            val newParents: IntArray
            val newKinds: BooleanArray
            val allDirectories: List<String>
            synchronized(lock) {
                newNames = names.subList(scanned, names.size).toList()
                newParents = parents.copyOfRange(scanned, names.size)
                newKinds = BooleanArray(newNames.size) { isDirectory.get(scanned + it) }
                allDirectories = directories.toList()
            }
            count(scanned, newNames)
            if (!spec.idle) for (index in newNames.indices) {
                if (index and 0x3FF == 0) currentCoroutineContext().ensureActive()
                val name = newNames[index]
                if (!query.matchesName(name)) continue
                val facts = NameFacts(name)
                if (untaggedChip && facts.parts.tags.isNotEmpty()) continue
                if (!tagChips.all { facts.hasTag(it) }) continue
                val kind = FileSearchKind.of(name, newKinds[index])
                // Counted before the kind narrows: the shares of the kinds.
                ++kindCounts[kind.ordinal]
                if (kindChips.isNotEmpty() && kind.chip !in kindChips) continue
                found += Hit(newParents[index], name, newKinds[index])
                counts.add(facts.parts, true)
            }
            scanned += newNames.size
            currentCoroutineContext().ensureActive()
            val listed = found.take(MOST_LISTED)
            val groups = listed.groupBy { it.directory }.map { (number, hits) ->
                val path = allDirectories[number]
                val read = hits.map { hit ->
                    val full = "$path/${hit.name}"
                    entries.getOrPut(full) {
                        val file = File(full)
                        FileDialogEntry(full, hit.name, hit.isDirectory, file.lastModified(), if (hit.isDirectory) 0 else file.length())
                    }
                }
                FileSearchGroup(path, groupName(path), FileDialogPaths.shown(read, hidden = true, spec.order, null))
            }.sortedWith(compareBy<FileSearchGroup> { it.path != root.path }.thenBy(String.CASE_INSENSITIVE_ORDER) { it.path })
            val (allCodes, allYears, allTags) = synchronized(countLock) {
                Triple(TagCounts.sorted(all.codes), TagCounts.sorted(all.years), TagCounts.sorted(all.words))
            }
            return FileSearchFound(
                groups, found.size, listed.size, scanned, done, query.error,
                FileSearchKind.entries.map { it to kindCounts[it.ordinal] }.filter { it.second > 0 },
                TagCounts.sorted(counts.codes), TagCounts.sorted(counts.years), TagCounts.sorted(counts.words), counts.untagged,
                allCodes, allYears, allTags,
            )
        }
    }

    // The names from [from] on, if no search before this one has counted them yet.
    private fun count(from: Int, newNames: List<String>) = synchronized(countLock) {
        for (index in (counted - from).coerceAtLeast(0) until newNames.size) {
            val name = newNames[index]
            if (name.contains(ShotTags.SEPARATOR)) all.add(TagName.split(name), true)
        }
        counted = maxOf(counted, from + newNames.size)
    }

    /** The searched directory by its own name, one below it as the way there: “/ Documents / 相撲”. */
    private fun groupName(path: String): String =
        if (path == root.path) root.name.ifEmpty { "/" }
        else "/ " + path.removePrefix(root.path).trim('/').split('/').joinToString(" / ")

    companion object {
        private const val ROUND_MILLIS = 300L

        /** Past this the walk stops: a tree that large is a loop, or nothing one searches by hand. */
        const val MOST_NAMES = 1_000_000

        /** As many finds are listed; the count says how many there are. */
        const val MOST_LISTED = 3000
    }
}

/**
 * What the tag help offers and what the panel of all tags shows. How a query is typed — the word at its end,
 * one tag more or less — is in `TagTyping`, with the other rules of a search.
 */
internal object FileSearchText {
    /** How [text] is read: as a regular expression when that is switched on, by tags when it has its “ -- ”, else as a part of the name. */
    fun way(text: String, regex: Boolean): FileSearchWay = when {
        regex -> FileSearchWay.REGEX
        TagQuery.divider(text) != null -> FileSearchWay.TAGS
        else -> FileSearchWay.NAME
    }

    /**
     * What the tag help offers for the word being typed at the end of [text]: the tags that begin with it —
     * by the form written into names or by another word of the tag list — the most used first; with nothing
     * typed, the most used ones that the search does not ask for yet. A tag of the list that no name
     * carries comes after those that are carried.
     */
    fun suggestions(text: String, found: FileSearchFound, list: List<ShotTag>): List<FileSearchTag> {
        val word = ShotTags.fold(TagTyping.word(text))
        // “227” offers “[227]”, “2019” offers “(2019)”.
        fun begins(tag: String): Boolean = ShotTags.fold(tag).let { it.startsWith(word) || it.trimStart('[', '(').startsWith(word) }
        val also = list.associateBy { it.name }
        val counted = (found.allCodes + found.allYears + found.allTags).sortedByDescending { it.second }
        val names = counted.mapTo(HashSet()) { it.first }
        val candidates = counted + list.filter { it.name !in names }.map { it.name to 0 }
        val terms = TagTyping.terms(text)
        return candidates.asSequence()
            .filter { (tag, _) -> if (word.isEmpty()) tag !in terms else begins(tag) || also[tag]?.also.orEmpty().any { ShotTags.fold(it).startsWith(word) } }
            .take(SUGGESTIONS_MOST)
            .map { (tag, count) -> FileSearchTag(tag, also[tag]?.also?.firstOrNull().orEmpty(), count) }
            .toList()
    }

    /** What a line of the panel of all tags is. */
    enum class Line { CHOSEN, GROUP, TAGS, CODES, YEARS, UNLISTED }

    /**
     * One line of the panel of all tags: what it is, its heading where the tag list gives one, and its tags.
     * [raw] tags are terms as they stand in the field, “-” and “|” included.
     */
    class Section(val line: Line, val heading: String, val tags: List<FileSearchTag>, val raw: Boolean = false)

    /**
     * The panel of all tags: the chosen ones as they are written in the field, the groups of the tag list,
     * then codes, years and the tags that are not in the list. The number of a tag is how many names in the
     * searched directory and below carry it. Without a tag list there are no groups: every tag found stands
     * under “Tags”.
     */
    fun panel(text: String, found: FileSearchFound, list: List<ShotTag>): List<Section> {
        val listed = list.associateBy { it.name }
        val counts = (found.allCodes + found.allYears + found.allTags).toMap()
        fun tag(name: String) = FileSearchTag(name, listed[name]?.also?.firstOrNull().orEmpty(), counts[name] ?: 0)
        fun most(tags: List<Pair<String, Int>>) = tags.map { it.first }.filter { it !in listed }.take(TAGS_MOST).map(::tag)
        val out = ArrayList<Section>()
        out += Section(Line.CHOSEN, "", TagTyping.terms(text).map(::tag), raw = true)
        list.groupBy { it.group }.forEach { (group, tags) -> out += Section(if (group.isEmpty()) Line.TAGS else Line.GROUP, group, tags.map { tag(it.name) }) }
        out += Section(Line.CODES, "", most(found.allCodes))
        out += Section(Line.YEARS, "", most(found.allYears))
        out += Section(if (list.isEmpty()) Line.TAGS else Line.UNLISTED, "", most(found.allTags))
        return out.filter { it.tags.isNotEmpty() }
    }

    private const val SUGGESTIONS_MOST = 20
    private const val TAGS_MOST = 150
}

/** The tag list: an Org file whose path is a setting of the UI page. 白い熊 書類管理 reads the same file, so both apps find the same tags. */
internal object FileTagList {
    private var cached: List<ShotTag> = emptyList()
    private var cachedOf = ""

    /** The tags of the list at [path]; read again when the file has changed. Empty without a file. Reads the disk. */
    @Synchronized
    fun tags(path: String): List<ShotTag> {
        if (path.isBlank()) return emptyList()
        val file = File(path)
        val state = "$path|${file.length()}|${file.lastModified()}"
        if (state != cachedOf) {
            cached = runCatching { ShotTagList.parse(file.readText()) }.getOrDefault(emptyList())
            cachedOf = state
        }
        return cached
    }

    /** A number as it is shown: “4,218”. */
    fun count(number: Int): String = String.format(Locale.ROOT, "%,d", number)
}

/** The path of a file chosen as the tag list; null where the choice has no path, or was given up. */
fun tagListPathOf(uri: android.net.Uri?): String? = FileDialogPaths.pathOf(uri, isTree = false)
