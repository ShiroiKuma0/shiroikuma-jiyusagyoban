package com.sysadmindoc.ruledeck.core.references

import com.sysadmindoc.ruledeck.core.model.ActionSpec
import com.sysadmindoc.ruledeck.core.model.Scene
import com.sysadmindoc.ruledeck.core.model.SceneElement
import com.sysadmindoc.ruledeck.core.model.SceneElementType
import com.sysadmindoc.ruledeck.core.model.Task
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NameFollowersTest {
    private fun run(name: String) = ActionSpec(type = "task.run", args = mapOf("task" to name))
    private fun guide(project: String, text: String) =
        ActionSpec(type = "dialog.text", args = mapOf("title" to project, "links" to project, "markup" to "true", "text" to text))

    private val names = mapOf(1L to "健康", 2L to "回転")

    @Test
    fun aRenameIsFollowedByCallsNotifyTapsAndTheGuide() {
        val tasks = listOf(
            Task(id = 1, name = "同期 新", projectId = 1, actions = listOf(run("同期 新"))),
            Task(id = 2, name = "自動", projectId = 1, actions = listOf(
                run("同期"),
                ActionSpec(type = "notify.show", args = mapOf("tap_task" to "同期", "title" to "同期", "button1_task" to "他")),
            )),
            Task(id = 3, name = "健康 -- [000]", projectId = 1, actions = listOf(
                guide("健康", "Run 「同期」. Then 「同期」 again, not 「同期 全部」. `%%Var`").let {
                    it.copy(args = it.args + ("text_cs" to "Spusťte 「同期」."))
                },
            )),
            Task(id = 4, name = "別", projectId = 2, actions = listOf(run("同期"))),
        )
        val out = NameFollowers.taskRenamed(1, 1, "同期", "同期 新", tasks, projectNames = names)
        val by = out.tasks.associateBy { it.id }
        assertEquals("同期 新", by.getValue(2).actions[0].args["task"])
        assertEquals("同期 新", by.getValue(2).actions[1].args["tap_task"])
        // A title that merely equals the name is wording, not a reference.
        assertEquals("同期", by.getValue(2).actions[1].args["title"])
        assertEquals("他", by.getValue(2).actions[1].args["button1_task"])
        assertEquals("Run 「同期 新」. Then 「同期 新」 again, not 「同期 全部」. `%%Var`", by.getValue(3).actions[0].args["text"])
        // The name was unique in the workspace, so the neighbour's call meant this task too.
        assertEquals("同期 新", by.getValue(4).actions[0].args["task"])
        assertEquals("Spusťte 「同期 新」.", by.getValue(3).actions[0].args["text_cs"])
        assertEquals(6, out.places)
        assertTrue(1L !in by)
    }

    @Test
    fun aSheetBuiltFromVariablesFollowsToo() {
        val tasks = listOf(
            Task(id = 1, name = "新", projectId = 1),
            Task(id = 2, name = "案内", projectId = 1, actions = listOf(
                ActionSpec(type = "var.set", args = mapOf("name" to "sec", "value" to "run 「旧」")),
                ActionSpec(type = "dialog.text", args = mapOf("links" to "健康", "text" to "%out")),
            )),
            Task(id = 3, name = "他", projectId = 1, actions = listOf(ActionSpec(type = "var.set", args = mapOf("name" to "x", "value" to "「旧」")))),
        )
        val out = NameFollowers.taskRenamed(1, 1, "旧", "新", tasks, projectNames = names)
        assertEquals(listOf(2L), out.tasks.map { it.id })
        assertEquals("run 「新」", out.tasks.single().actions[0].args["value"])
    }

    @Test
    fun aNameAnotherTaskStillCarriesIsLeftAloneOutsideTheProject() {
        val tasks = listOf(
            Task(id = 1, name = "新", projectId = 1),
            Task(id = 2, name = "呼ぶ", projectId = 1, actions = listOf(run("試験"))),
            Task(id = 3, name = "試験", projectId = 2),
            Task(id = 4, name = "呼ぶ", projectId = 2, actions = listOf(run("試験"))),
            Task(id = 5, name = "回転 -- [000]", projectId = 2, actions = listOf(guide("回転", "「試験」"))),
        )
        val out = NameFollowers.taskRenamed(1, 1, "試験", "新", tasks, projectNames = names)
        assertEquals(listOf(2L), out.tasks.map { it.id })
        assertEquals(1, out.places)
    }

    @Test
    fun aProjectRenameCarriesItsGuideAlong() {
        val tasks = listOf(
            Task(
                id = 1, name = "健康 -- [000]", projectId = 1,
                actions = listOf(
                    guide("健康", "intro\n{index}\n{fold:info-健康}\n## A\n「同期」").let {
                        it.copy(args = it.args + ("text_cs" to "úvod\n{index}\n{fold:info-健康-cs}\n## A\n「同期」"))
                    },
                ),
            ),
            Task(id = 2, name = "開く", projectId = 1, actions = listOf(run("健康 -- [000]"))),
            Task(id = 3, name = "回転 -- [000]", projectId = 2, actions = listOf(guide("回転", "{fold:info-回転}"))),
        )
        val out = NameFollowers.projectRenamed(1, "健康", "体", tasks, projectNames = names)
        val by = out.tasks.associateBy { it.id }
        assertEquals("体 -- [000]", by.getValue(1).name)
        assertEquals("体", by.getValue(1).actions[0].args["links"])
        assertEquals("体", by.getValue(1).actions[0].args["title"])
        assertTrue("{fold:info-体}" in by.getValue(1).actions[0].args.getValue("text"))
        // The Czech text of the same guide keeps its own fold memory, under the new name.
        assertTrue("{fold:info-体-cs}" in by.getValue(1).actions[0].args.getValue("text_cs"))
        assertEquals("体 -- [000]", by.getValue(2).actions[0].args["task"])
        assertTrue(3L !in by)
    }

    @Test
    fun aTextInAnotherLanguageFollowsLikeItsBaseKey() {
        val tasks = listOf(
            Task(id = 1, name = "新", projectId = 1),
            Task(id = 2, name = "自動", projectId = 1, actions = listOf(
                ActionSpec(type = "task.run", args = mapOf("task" to "他", "task_ja" to "旧")),
                ActionSpec(type = "notify.show", args = mapOf("tap_task_cs" to "旧", "delay_ms" to "旧", "title_ja" to "旧")),
                ActionSpec(type = "var.set", args = mapOf("name" to "sec", "value" to "x", "value_ja" to "実行 「旧」")),
                ActionSpec(type = "dialog.text", args = mapOf("links_ja" to "健康", "text_ja" to "「旧」 を実行")),
            )),
        )
        val out = NameFollowers.taskRenamed(1, 1, "旧", "新", tasks, projectNames = names)
        val actions = out.tasks.single().actions
        assertEquals("他", actions[0].args["task"])
        assertEquals("新", actions[0].args["task_ja"])
        assertEquals("新", actions[1].args["tap_task_cs"])
        // Neither a key that only ends in two letters nor a title is a reference.
        assertEquals("旧", actions[1].args["delay_ms"])
        assertEquals("旧", actions[1].args["title_ja"])
        assertEquals("実行 「新」", actions[2].args["value_ja"])
        assertEquals("「新」 を実行", actions[3].args["text_ja"])
        assertEquals(4, out.places)
    }

    @Test
    fun aProjectRenameReachesTheLinksAndTitlesOfEveryLanguage() {
        val tasks = listOf(
            Task(id = 3, name = "案内", projectId = 1, actions = listOf(
                ActionSpec(type = "dialog.text", args = mapOf(
                    "title" to "Health", "title_ja" to "健康", "links_ja" to "健康",
                    "text" to "{fold:info-健康}", "text_ja" to "{fold:info-健康-ja}",
                )),
            )),
        )
        val out = NameFollowers.projectRenamed(1, "健康", "体調", tasks, projectNames = mapOf(1L to "体調"))
        val args = out.tasks.single().actions.single().args
        assertEquals("体調", args["links_ja"])
        assertEquals("体調", args["title_ja"])
        assertEquals("Health", args["title"])
        assertEquals("{fold:info-体調}", args["text"])
        assertEquals("{fold:info-体調-ja}", args["text_ja"])
    }

    /** A gesture key in another language (`swipeUp_ja`, see SceneLanguage) names a task just the same. */
    @Test
    fun aSceneGestureInAnotherLanguageFollowsARename() {
        val tasks = listOf(Task(id = 1, name = "音量 上げる", projectId = 1))
        val scene = Scene(
            id = 9, name = "右辺", widthDp = 40, heightDp = 400, projectId = 1,
            elements = listOf(
                SceneElement(
                    1, SceneElementType.BUTTON, 0, 0, 40, 400,
                    mutableMapOf("label" to "音量 上", "label_ja" to "音量 上", "swipeUp" to "Volume up", "swipeUp_ja" to "音量 上"),
                ),
            ),
        )
        val out = NameFollowers.taskRenamed(1, 1, "音量 上", "音量 上げる", tasks, listOf(scene))
        val config = out.scenes.single().elements.single().config
        assertEquals("音量 上げる", config["swipeUp_ja"])
        assertEquals("Volume up", config["swipeUp"])
        // A text is not a task reference: the label keeps its wording in every language.
        assertEquals("音量 上", config["label"])
        assertEquals("音量 上", config["label_ja"])
        assertEquals(1, out.places)
    }

    // ---- the recipes of an export in another language follow a rename ---------------------------

    private val recipe = """
        {
          // names by present name
          "project": "Zdraví",
          "names": {"tasks": {"同期": "Synchronizovat", "他": "Jiné"}, "scenes": {"画面": "Obrazovka"}, "groups": {"同期": "Skupina"}},
          "notes": {"tasks": {"同期": "Poznámka"}, "groups": {"同期": "O skupině"}},
          "drop": ["同期", "棚卸し"],
          "future": {"kept": true},
          "shipped": ["Synchronizovat"],
        }
    """.trimIndent()

    private fun recipes(vararg rows: Triple<Long, String, String>) =
        rows.map { NameFollowers.RecipeVariable(it.first, it.second, it.third) }

    @Test
    fun aRenamedTaskIsFollowedByTheKeysOfTheRecipe() {
        val out = NameFollowers.recipesFollow(
            "tasks", 1, "同期", "同期 新",
            recipes(Triple(1L, "Export_cs", recipe), Triple(2L, "Export_cs", recipe), Triple(1L, "Other", recipe)),
        )
        // Only the recipe of the task's own project, and only a variable that is a recipe.
        assertEquals(listOf(1L to "Export_cs"), out.map { it.projectId to it.name })
        val parsed = com.sysadmindoc.ruledeck.core.transfer.ExportRecipe.parse(out.single().value).getOrThrow()
        assertEquals(mapOf("同期 新" to "Synchronizovat", "他" to "Jiné"), parsed.names.tasks)
        assertEquals(listOf("同期 新", "他"), parsed.names.tasks.keys.toList())
        assertEquals(mapOf("同期 新" to "Poznámka"), parsed.notes.tasks)
        assertEquals(listOf("同期 新", "棚卸し"), parsed.drop)
        // A group of the same name is another thing, and so is what was shipped under the new name.
        assertEquals(mapOf("同期" to "Skupina"), parsed.names.groups)
        assertEquals(listOf("Synchronizovat"), parsed.shipped)
        // What the app does not know stays.
        assertTrue("\"future\"" in out.single().value)
    }

    @Test
    fun groupsScenesAndProfilesFollowInTheirOwnTables() {
        val group = NameFollowers.recipesFollow("groups", 1, "同期", "同期の群", recipes(Triple(1L, "Export_cs", recipe))).single()
        val parsed = com.sysadmindoc.ruledeck.core.transfer.ExportRecipe.parse(group.value).getOrThrow()
        assertEquals(mapOf("同期の群" to "Skupina"), parsed.names.groups)
        assertEquals(mapOf("同期の群" to "O skupině"), parsed.notes.groups)
        // A group is never in `drop`, and the task of that name keeps its entries.
        assertEquals(listOf("同期", "棚卸し"), parsed.drop)
        assertEquals("Synchronizovat", parsed.names.tasks["同期"])

        val scene = NameFollowers.recipesFollow("scenes", 1, "画面", "画面 二", recipes(Triple(1L, "Export_cs", recipe))).single()
        assertEquals(mapOf("画面 二" to "Obrazovka"), com.sysadmindoc.ruledeck.core.transfer.ExportRecipe.parse(scene.value).getOrThrow().names.scenes)
    }

    @Test
    fun aRecipeThatDoesNotNameTheItemIsLeftAlone() {
        assertEquals(emptyList<NameFollowers.RecipeVariable>(), NameFollowers.recipesFollow("tasks", 1, "無い", "新", recipes(Triple(1L, "Export_cs", recipe))))
        assertEquals(emptyList<NameFollowers.RecipeVariable>(), NameFollowers.recipesFollow("tasks", null, "同期", "新", recipes(Triple(1L, "Export_cs", recipe))))
        assertEquals(emptyList<NameFollowers.RecipeVariable>(), NameFollowers.recipesFollow("tasks", 1, "同期", "新", recipes(Triple(1L, "Export_cs", "not json"))))
    }

    @Test
    fun theRewrittenRecipeIsStable() {
        val once = NameFollowers.recipesFollow("tasks", 1, "同期", "A", recipes(Triple(1L, "Export_cs", recipe))).single().value
        val back = NameFollowers.recipesFollow("tasks", 1, "A", "同期", recipes(Triple(1L, "Export_cs", once))).single().value
        val again = NameFollowers.recipesFollow("tasks", 1, "同期", "A", recipes(Triple(1L, "Export_cs", back))).single().value
        assertEquals(once, again)
    }
}
