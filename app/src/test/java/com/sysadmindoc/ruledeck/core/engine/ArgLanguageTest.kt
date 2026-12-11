package com.sysadmindoc.ruledeck.core.engine

import android.content.ContextWrapper
import com.sysadmindoc.ruledeck.core.actions.ActionMetadataRegistry
import com.sysadmindoc.ruledeck.core.actions.registerActionMetadata
import com.sysadmindoc.ruledeck.core.model.ActionSpec
import com.sysadmindoc.ruledeck.core.model.Task
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.Files
import java.nio.file.Path
import java.util.Locale
import kotlin.io.path.readText

class ArgLanguageTest {

    @Test
    fun theVariantWinsWhenTheLanguageMatches() {
        val args = mapOf("title" to "Hello", "title_ja" to "こんにちは", "text" to "Body")
        assertEquals(mapOf("title" to "こんにちは", "text" to "Body"), localizedArgs(args, "ja"))
    }

    @Test
    fun aBlankVariantCountsAsNone() {
        val args = mapOf("title" to "Hello", "title_ja" to "  ")
        assertEquals(mapOf("title" to "Hello"), localizedArgs(args, "ja"))
        // Also without a base key: nothing is created from a blank.
        assertEquals(emptyMap<String, String>(), localizedArgs(mapOf("title_ja" to ""), "ja"))
    }

    @Test
    fun anotherLanguageIsNotUsedAndItsKeyIsTakenOut() {
        val args = mapOf("title" to "Hello", "title_ja" to "こんにちは", "title_cs" to "Dobrý den")
        assertEquals(mapOf("title" to "Hello"), localizedArgs(args, "de"))
        assertEquals(mapOf("title" to "Dobrý den"), localizedArgs(args, "cs"))
    }

    @Test
    fun aVariantWithoutItsBaseKeyCreatesIt() {
        assertEquals(mapOf("text" to "本文"), localizedArgs(mapOf("text_ja" to "本文"), "ja"))
        // In another language there is no base to fall back to, and the key is left as written.
        assertEquals(mapOf("text_ja" to "本文"), localizedArgs(mapOf("text_ja" to "本文"), "cs"))
    }

    @Test
    fun englishIsALanguageLikeTheOthers() {
        val args = mapOf("text" to "本文", "text_en" to "Body")
        assertEquals(mapOf("text" to "Body"), localizedArgs(args, "en"))
        assertEquals(mapOf("text" to "本文"), localizedArgs(args, "ja"))
    }

    @Test
    fun valuesAreNotTouched() {
        val args = mapOf("text" to "%greeting {{ user }}", "text_ja" to "%aisatsu {{ user }} %%")
        assertEquals("%aisatsu {{ user }} %%", localizedArgs(args, "ja").getValue("text"))
        assertEquals("%greeting {{ user }}", localizedArgs(args, "en").getValue("text"))
    }

    @Test
    fun keysThatOnlyEndInTwoLettersAreOrdinaryKeys() {
        val args = mapOf(
            "delay" to "1", "delay_ms" to "250", "task" to "a", "task_id" to "7", "copy" to "x", "copy_to" to "/sdcard",
            "low" to "1", "low_hr" to "40", "max" to "1", "max_mb" to "5", "text" to "t", "text_scale" to "1.5",
            "text_JA" to "upper", "text_j" to "short", "_ja" to "no base", "text-ja" to "hyphen",
        )
        assertSame(args, localizedArgs(args, "ja"))
        listOf("delay_ms", "task_id", "copy_to", "low_hr", "max_mb", "text_scale", "text_JA", "_ja", "ja", "text_de").forEach {
            assertFalse(it, ArgLanguage.isLanguageVariant(it))
        }
        assertEquals(ArgLanguage.Variant("text", "ja"), ArgLanguage.variantOf("text_ja"))
        assertEquals(ArgLanguage.Variant("param:greeting", "cs"), ArgLanguage.variantOf("param:greeting_cs"))
    }

    @Test
    fun aDeclaredFieldIsNeverAVariant() {
        val args = mapOf("mode" to "a", "mode_cs" to "b")
        assertSame(args, localizedArgs(args, "cs", declaredKeys = setOf("mode", "mode_cs")))
        assertNull(ArgLanguage.variantOf("mode_cs", setOf("mode_cs")))
        assertEquals(mapOf("mode" to "b"), localizedArgs(args, "cs", declaredKeys = setOf("mode")))
    }

    /** No action of the catalogue declares a field that would be read as a language variant. */
    @Test
    fun theCatalogueDeclaresNoFieldThatLooksLikeAVariant() {
        registerActionMetadata()
        val colliding = ActionMetadataRegistry.all().flatMap { action ->
            action.fields.filter { ArgLanguage.isLanguageVariant(it.key) }.map { "${action.id}: ${it.key}" }
        }
        assertEquals(emptyList<String>(), colliding)
    }

    /** [ArgLanguage.LANGUAGES] is the build's own list. */
    @Test
    fun theLanguagesAreTheOnesTheBuildShips() {
        val root = listOf(Path.of("."), Path.of("app")).first { Files.isRegularFile(it.resolve("build.gradle.kts")) && Files.isDirectory(it.resolve("src/main")) }
        val line = root.resolve("build.gradle.kts").readText().lines().single { "localeFilters" in it && "listOf" in it }
        val shipped = Regex("\"([a-z]+)\"").findAll(line).map { it.groupValues[1] }.toSet()
        assertEquals(shipped, ArgLanguage.LANGUAGES)
    }

    @Test
    fun theRunnerHandsTheActionTheTextOfTheAppsLanguage() = runBlocking {
        var seen: Map<String, String> = emptyMap()
        ActionRegistry.register(
            object : Action {
                override val id = "test.arglanguage.show"
                override val category = ActionCategory.FLOW

                override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
                    seen = args
                    return ActionResult.Success
                }
            }
        )
        val task = Task(
            name = "Languages",
            actions = listOf(
                ActionSpec(
                    type = "test.arglanguage.show",
                    args = mapOf("text" to "Hello %who", "text_ja" to "%who さん、こんにちは", "text_cs" to "Dobrý den, %who", "delay_ms" to "5"),
                )
            ),
        )
        val before = Locale.getDefault()
        try {
            Locale.setDefault(Locale.JAPANESE)
            val variables = VariableStore().apply { set("who", "熊") }
            assertTrue(TaskRunner(ActionContext(ContextWrapper(null), variables)).run(task).success)
            assertEquals(mapOf("text" to "熊 さん、こんにちは", "delay_ms" to "5"), seen)

            Locale.setDefault(Locale.GERMAN)
            assertTrue(TaskRunner(ActionContext(ContextWrapper(null), variables)).run(task).success)
            assertEquals(mapOf("text" to "Hello 熊", "delay_ms" to "5"), seen)
        } finally {
            Locale.setDefault(before)
        }
    }
}
