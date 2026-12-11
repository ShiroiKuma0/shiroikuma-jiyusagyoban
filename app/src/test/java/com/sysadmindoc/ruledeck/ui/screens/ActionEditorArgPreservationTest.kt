package com.sysadmindoc.ruledeck.ui.screens

import com.sysadmindoc.ruledeck.core.engine.SUB_TASK_ACTION_ID
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * The action editor rebuilds `args` from its visible fields, so an arg no field declares is dropped by
 * the act of opening an action and pressing Save — silently, and destructively for the actions whose
 * behaviour hinges on it. [preservedActionArgs] is what carries those across.
 */
class ActionEditorArgPreservationTest {

    @Test
    fun keepsArgsNoFieldDeclares() {
        val preserved = preservedActionArgs(
            actionId = "scene.show",
            fieldKeys = listOf("scene", "position"),
            existing = mapOf("scene" to "音楽良", "position" to "left", "inset" to "%Ongaku_Btngoodx"),
        )

        assertEquals(mapOf("inset" to "%Ongaku_Btngoodx"), preserved)
    }

    @Test
    fun dropsFieldKeysSoTheFormOwnsThem() {
        // A field the user cleared must stay cleared rather than being restored from the old args.
        val preserved = preservedActionArgs(
            actionId = "scene.hide",
            fieldKeys = listOf("scene"),
            existing = mapOf("scene" to "音楽削"),
        )

        assertEquals(emptyMap<String, String>(), preserved)
    }

    @Test
    fun dropsTheLegacySpellingAFieldReadsThrough() {
        // The form seeded "brightness" from the old "level"; keeping "level" too would shadow the edit.
        val preserved = preservedActionArgs(
            actionId = "brightness.set",
            fieldKeys = listOf("brightness"),
            existing = mapOf("level" to "40", "unrelated" to "keep"),
        )

        assertEquals(mapOf("unrelated" to "keep"), preserved)
    }

    @Test
    fun leavesRunTaskParametersToTheirOwnEditor() {
        // Deleting a parameter in the Run Task section must not be undone by the rescue.
        val preserved = preservedActionArgs(
            actionId = SUB_TASK_ACTION_ID,
            fieldKeys = listOf("task"),
            existing = mapOf("task" to "音楽操作表示", "param:mode" to "quiet", "priority" to "5"),
        )

        assertEquals(mapOf("priority" to "5"), preserved)
    }

    @Test
    fun keepsDynamicReturnPayloads() {
        // task.return's ret:<name> keys have no field at all — they are the whole point of the action.
        val preserved = preservedActionArgs(
            actionId = "task.return",
            fieldKeys = listOf("value"),
            existing = mapOf("ret:line" to "%line", "ret:bytes" to "%bytes"),
        )

        assertEquals(mapOf("ret:line" to "%line", "ret:bytes" to "%bytes"), preserved)
    }

    // --- Texts in other languages (`text_ja` under `text`) ---

    private val dialog = com.sysadmindoc.ruledeck.core.actions.ActionMetadata(
        id = "test.dialog", name = "Dialog", description = "", category = "Alert",
        fields = listOf(
            com.sysadmindoc.ruledeck.core.actions.ActionField("text", "Text", com.sysadmindoc.ruledeck.core.actions.FieldType.MULTILINE),
            com.sysadmindoc.ruledeck.core.actions.ActionField("ok", "OK label"),
            com.sysadmindoc.ruledeck.core.actions.ActionField("timeout", "Close after (s)", com.sysadmindoc.ruledeck.core.actions.FieldType.NUMBER),
            com.sysadmindoc.ruledeck.core.actions.ActionField("dir", "Directory", pathPicker = true),
        ),
    )

    @Test
    fun aStoredTextInAnotherLanguageIsShownUnderItsField() {
        val rows = actionFormRows(dialog, shown = setOf("text", "ok", "timeout", "dir", "text_cs"), revealAll = false)
        assertEquals(listOf("text", "text_cs", "ok", "timeout", "dir"), rows.map { it.first.key })
        assertEquals(listOf(null, "cs", null, null, null), rows.map { it.second })
    }

    @Test
    fun revealingAddsJapaneseAndCzechToTheFreeTextFieldsOnly() {
        val rows = actionFormRows(dialog, shown = emptySet(), revealAll = true)
        assertEquals(listOf("text", "text_ja", "text_cs", "ok", "ok_ja", "ok_cs", "timeout", "dir"), rows.map { it.first.key })
    }

    @Test
    fun aClearedTextInAnotherLanguageIsNotKeptAndOtherVariantsAre() {
        val preserved = preservedActionArgs(
            actionId = "test.dialog",
            fieldKeys = dialog.fields.map { it.key } + languageVariantKeys(dialog),
            existing = mapOf("text" to "Hello", "text_cs" to "Dobrý den", "ok_ja" to "閉じる", "timeout_ja" to "5", "size" to "full"),
        )
        // The form owns the free-text variants; a variant of a number field, like any unknown arg, is carried over.
        assertEquals(mapOf("timeout_ja" to "5", "size" to "full"), preserved)
    }
}
