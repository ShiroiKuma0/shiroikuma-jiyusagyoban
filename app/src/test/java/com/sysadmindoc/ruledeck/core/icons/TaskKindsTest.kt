package com.sysadmindoc.ruledeck.core.icons

import com.sysadmindoc.ruledeck.core.model.ActionSpec
import com.sysadmindoc.ruledeck.core.model.Profile
import com.sysadmindoc.ruledeck.core.model.Task
import org.junit.Assert.assertEquals
import org.junit.Test

class TaskKindsTest {
    private fun task(id: Long, name: String, kind: String = "", runs: String? = null) =
        Task(id = id, name = name, kind = kind, actions = runs?.let { listOf(ActionSpec(type = "task.run", args = mapOf("task" to it))) } ?: emptyList())

    private val tasks = listOf(
        task(1, "GNU Emacs ⇨ 起動 -- [370][71]"),
        task(2, "GNU Emacsの設定 -- [370][01]"),
        task(3, "GNU Emacs ⇨ 無効 -- [370][37]"),
        task(4, "GNU Emacs -- [370][000]"),
        task(5, "買って ⇨ 一覧", runs = "買って ⇨ 店の一覧"),
        task(6, "買って ⇨ 店の一覧"),
        task(7, "受信箱 ⇨ 共有から"),
        task(8, "記入 ⇨ 返事"),
        task(9, "Org ⇨ 記入"),
    )
    private val profiles = listOf(
        Profile(id = 1, name = "by id", enterTaskId = 7),
        Profile(id = 2, name = "by name", enterTaskId = 0, enterTaskName = "記入 ⇨ 返事"),
    )

    @Test
    fun theNumberAtTheEndNamesTheTrioAndTheGuide() {
        val kinds = TaskKinds.of(tasks, profiles)
        assertEquals(TaskKind.START, kinds[1])
        assertEquals(TaskKind.SETTINGS, kinds[2])
        assertEquals(TaskKind.HALT, kinds[3])
        assertEquals(TaskKind.GUIDE, kinds[4])
    }

    @Test
    fun aTaskRunByAProfileOrAnotherTaskServices() {
        val kinds = TaskKinds.of(tasks, profiles)
        assertEquals(TaskKind.HAND, kinds[5])
        assertEquals(TaskKind.SERVICE, kinds[6])
        assertEquals(TaskKind.SERVICE, kinds[7])
        assertEquals(TaskKind.SERVICE, kinds[8])
        assertEquals(TaskKind.HAND, kinds[9])
    }

    @Test
    fun theWordGivenGoesFirst() {
        val said = tasks.map { if (it.id == 7L) it.copy(kind = TaskKinds.SAID_HAND) else if (it.id == 9L) it.copy(kind = TaskKinds.SAID_SERVICE) else if (it.id == 1L) it.copy(kind = TaskKinds.SAID_HAND) else it }
        val kinds = TaskKinds.of(said, profiles)
        assertEquals(TaskKind.HAND, kinds[7])
        assertEquals(TaskKind.SERVICE, kinds[9])
        assertEquals(TaskKind.HAND, kinds[1])
    }

    @Test
    fun aNumberInTheMiddleSaysNothing() {
        assertEquals(null, TaskKinds.byNumber("[71] 何か"))
        assertEquals(null, TaskKinds.byNumber("買って ⇨ 一覧"))
        assertEquals(TaskKind.GUIDE, TaskKinds.byNumber("健康 -- [000]"))
    }
}
