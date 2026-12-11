package com.sysadmindoc.ruledeck.core.references

import com.sysadmindoc.ruledeck.core.model.ActionSpec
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
}
