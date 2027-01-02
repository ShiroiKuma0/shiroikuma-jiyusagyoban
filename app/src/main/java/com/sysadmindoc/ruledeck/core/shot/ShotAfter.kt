package com.sysadmindoc.ruledeck.core.shot

import com.sysadmindoc.ruledeck.core.engine.RunTrace
import java.io.File

/**
 * What can still be done with a picture once it is filed: the bar that says where it went offers to
 * delete it, to write anew what its name shows, and to move it into another category (白い熊, 2027-01-02).
 */
object ShotAfter {
    fun delete(files: List<File>) {
        files.forEach { check(!it.exists() || it.delete()) { "cannot delete ${it.path}" } }
        RunTrace.line("filed picture: deleted ${files.joinToString { it.name }}")
    }

    /** What the name of [file] shows, between the date-time and the tags. */
    fun subject(file: File): ShotNameParts = ShotNameParts.of(file.nameWithoutExtension)

    /**
     * Gives each of [files] [subject] as what its name shows; date-time and tags stay. The parts of a
     * long page keep their numbers, which stand after the tags. Returns the files under their new names.
     */
    fun rename(files: List<File>, subject: String, quotesFile: String = ""): List<File> = files.map { file ->
        val directory = file.parentFile ?: error("no directory for ${file.path}")
        val name = ShotNameParts.of(file.nameWithoutExtension).with(subject)
        if (name == file.nameWithoutExtension) file else place(file, ShotEnricher.free(directory, name, file.extension), quotesFile)
    }.also { RunTrace.line("filed picture: renamed to ${it.joinToString { f -> f.name }}") }

    /** Moves [files] into the directory [category] below [root]. */
    fun move(files: List<File>, root: File, category: String, quotesFile: String = ""): List<File> {
        val directory = File(root, category).apply { mkdirs() }
        check(directory.isDirectory) { "cannot make the directory $directory" }
        return files.map { file ->
            if (file.parentFile?.canonicalPath == directory.canonicalPath) file
            else place(file, ShotEnricher.free(directory, file.nameWithoutExtension, file.extension), quotesFile)
        }.also { RunTrace.line("filed picture: moved to ${directory.name}") }
    }

    private fun place(file: File, target: File, quotesFile: String): File {
        val at = file.lastModified()
        check(file.renameTo(target)) { "cannot move ${file.name} to ${target.path}" }
        target.setLastModified(at)
        // A quote in the Org file links to its picture; a fault there costs nothing but that link.
        if (quotesFile.isNotBlank()) runCatching { ShotQuotes.moved(File(quotesFile), file.path, target.path) }
            .onFailure { RunTrace.line("quotes: the link to ${target.name} was not followed: ${it.message}") }
        return target
    }
}
