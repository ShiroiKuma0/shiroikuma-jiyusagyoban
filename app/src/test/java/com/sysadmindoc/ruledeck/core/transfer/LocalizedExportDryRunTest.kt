package com.sysadmindoc.ruledeck.core.transfer

import com.sysadmindoc.ruledeck.core.actions.registerActionMetadata
import java.io.File
import kotlinx.serialization.json.Json
import org.junit.Assume.assumeTrue
import org.junit.Test

/**
 * The export in another language, run on the PC against a workspace export — the way to write and
 * check a recipe without the phone. Skipped unless asked for:
 *
 *     DRYRUN_EXPORT=<workspace export.json> DRYRUN_PROJECT=健康 DRYRUN_LANG=cs \
 *     DRYRUN_OUT=<directory> [DRYRUN_RECIPE=<recipe.json>] ./gradlew :app:testDebugUnitTest \
 *         --tests '*LocalizedExportDryRunTest'
 *
 * The recipe is `DRYRUN_RECIPE`, or else the project's own `Export_<lang>` variable in the export.
 * Writes `report.txt` and, when nothing stops the export, `bundle.json` into `DRYRUN_OUT`.
 */
class LocalizedExportDryRunTest {
    private val lenient = Json { ignoreUnknownKeys = true; isLenient = true }

    /**
     * `DRYRUN_DECODE=<an exported bundle>`: the file is read the way an import reads it, and what it
     * holds is written to `DRYRUN_OUT/decoded.txt`. Fails when the importer would refuse the file.
     */
    @Test fun `an exported file is importable`() {
        val path = System.getenv("DRYRUN_DECODE")
        assumeTrue("not asked for", !path.isNullOrBlank())
        val bundle = RuleDeckBundleCodec.decode(File(path!!).readText())
        val disabled = bundle.profiles.count { !it.enabled }
        File(File(System.getenv("DRYRUN_OUT").orEmpty()).also { it.mkdirs() }, "decoded.txt").writeText(
            "projects=${bundle.projects.map { it.name }} tasks=${bundle.tasks.size} profiles=${bundle.profiles.size} " +
                "(disabled in the file: $disabled) scenes=${bundle.scenes.size} variables=${bundle.variables.size}\n",
        )
    }

    @Test fun `dry run`() {
        val exportPath = System.getenv("DRYRUN_EXPORT")
        assumeTrue("not asked for", !exportPath.isNullOrBlank())
        val project = System.getenv("DRYRUN_PROJECT").orEmpty()
        val language = System.getenv("DRYRUN_LANG").orEmpty()
        val out = File(System.getenv("DRYRUN_OUT").orEmpty()).also { it.mkdirs() }
        registerActionMetadata()

        val all = lenient.decodeFromString(BundleFile.serializer(), File(exportPath!!).readText())
        val source = all.copy(
            projects = all.projects.filter { it.name == project },
            tasks = all.tasks.filter { it.projectName == project },
            profiles = all.profiles.filter { it.projectName == project },
            scenes = all.scenes.filter { it.projectName == project },
            groups = all.groups.filter { it.projectName == project },
            itemMeta = all.itemMeta.filter { it.projectName == project },
            variables = emptyList(),
            templates = emptyList(),
        )
        val values = all.variables.filter { it.projectName == null }.associate { it.name to it.value } +
            all.variables.filter { it.projectName == project }.associate { it.name to it.value }
        val recipeText = System.getenv("DRYRUN_RECIPE")?.takeIf { it.isNotBlank() }?.let { File(it).readText() }
            ?: values[ExportRecipe.variableName(language)]
            ?: error("no recipe: neither DRYRUN_RECIPE nor %${ExportRecipe.variableName(language)}")
        val recipe = ExportRecipe.parse(recipeText).getOrThrow()

        val result = LocalizedProjectExport.convert(source, recipe, language, values)
        val r = result.report
        File(out, "report.txt").writeText(buildString {
            appendLine("ok=${r.ok} tasks=${r.tasks} profiles=${r.profiles} scenes=${r.scenes} groups=${r.groups} settingsKept=${r.settingsKept}")
            fun section(title: String, lines: List<String>) {
                appendLine("== $title (${lines.size})"); lines.forEach { appendLine("  $it") }
            }
            section("other", r.other); section("missingNames", r.missingNames); section("duplicateNames", r.duplicateNames)
            section("dangling", r.dangling); section("leaks", r.leaks); section("tooShortToCheck", r.tooShortToCheck)
            section("missingNotes", r.missingNotes); section("staleRecipeEntries", r.staleRecipeEntries)
            section("dropped", r.dropped); section("removed", r.removed)
            section("untranslated", r.untranslated.map { "${it.item} | ${it.key} | ${it.sample}" })
            section("remainingJapanese", r.remainingJapanese.map { "${it.item} | ${it.key} | ${it.sample}" })
        })
        File(out, "bundle.json").let { f -> result.bundle?.let { f.writeText(LocalizedProjectExport.encode(it)) } ?: f.delete() }
    }
}
