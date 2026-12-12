package com.sysadmindoc.ruledeck.core.transfer

import com.sysadmindoc.ruledeck.core.actions.registerActionMetadata
import com.sysadmindoc.ruledeck.core.huawei.HealthTaskNames
import com.sysadmindoc.ruledeck.core.model.SceneElementType
import java.net.URLEncoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** A project exported in another language: every step of the conversion, and every check that stops it. */
class LocalizedProjectExportTest {

    private val project = "健康"
    private val sync = "同期（Huawei） -- [727]"
    private val settings = "健康の設定 -- [727][01]"
    private val build = "衛星 生成 -- [727]"
    private val census = "時計棚卸し（D3） -- [727]"
    private val guide = "健康 -- [000]"
    private val panel = "衛星予測 画面"

    private fun enc(name: String) = URLEncoder.encode(name, "UTF-8").replace("+", "%20")

    private fun step(type: String, vararg args: Pair<String, String>, label: String? = null) =
        ActionDto(type = type, label = label, args = linkedMapOf(*args))

    private fun task(name: String, vararg actions: ActionDto) =
        TaskDto(name = name, projectName = project, actions = actions.toList())

    private fun source(
        tasks: List<TaskDto> = defaultTasks(),
        scenes: List<SceneDto> = listOf(defaultScene()),
        profiles: List<ProfileDto> = listOf(ProfileDto(name = "自動同期（Huawei） -- [727]", enterTaskName = sync, projectName = project)),
        groups: List<GroupDto> = listOf(
            GroupDto(tab = "tasks", projectName = project, name = "同期", note = "同期のまとめ"),
            GroupDto(tab = "tasks", projectName = project, name = "診断", note = "", parentGroupName = "同期"),
            GroupDto(tab = "tasks", projectName = project, name = "空の群"),
        ),
        itemMeta: List<ItemMetaDto> = listOf(
            ItemMetaDto(tab = "tasks", projectName = project, itemName = sync, note = "時計と同期する。", groupName = "同期"),
            ItemMetaDto(tab = "tasks", projectName = project, itemName = census, note = "棚卸し", groupName = "診断"),
            ItemMetaDto(tab = "tasks", projectName = project, itemName = build, note = "", groupName = "診断"),
        ),
    ) = BundleFile(
        appVersion = "1.0.0+test",
        exportedAtEpochMs = 1_765_000_000_000,
        metadata = BundleMetadata(name = "健康 2026-12-11", warnings = listOf("古い警告")),
        projects = listOf(ProjectDto(name = project, color = 0xFFFF00, description = "Hume の説明")),
        tasks = tasks,
        profiles = profiles,
        scenes = scenes,
        groups = groups,
        itemMeta = itemMeta,
    )

    private fun defaultTasks() = listOf(
        task(
            sync,
            step("flow.comment", "text" to "ここで同期する"),
            step("task.run", "task" to settings, label = "設定を読む"),
            step("flash", "text" to "Syncing", "text_ja" to "同期中", "text_cs" to "Synchronizuji"),
            step("notify.show", "title" to "Sync", "title_cs" to "Synchronizace", "text" to "Run 「衛星 生成」 next", "text_cs" to "Potom spusťte „衛星 生成“", "tap_task" to build),
            step("scene.show", "scene" to panel),
            step("profile.toggle", "profile" to "自動同期（Huawei） -- [727]"),
        ),
        task(
            settings,
            step("var.set", "name" to "Huawei_Address", "value" to "AA:BB:CC:11:22:33"),
            step("var.set", "name" to "%Huawei_AccountId", "value" to "1234567890123"),
            step("var.set", "name" to "Huawei_Language", "value" to "ja-JP", "value_cs" to "x"),
            step("var.set", "name" to "Huawei_Lookback", "value" to "48"),
            step("var.set", "name" to "Huawei_Timeout", "value" to "180"),
        ),
        task(build, step("flash", "text" to "Building", "text_cs" to "Sestavuji")),
        task(census, step("flash", "text" to "Census")),
        task(
            guide,
            step(
                "dialog.text",
                "title" to project, "links" to project, "markup" to "true",
                "text" to "{fold:info-健康}\nRun 「$sync」.",
                "text_ja" to "{fold:info-健康-ja}\n「$sync」を実行。",
                "text_cs" to "{fold:info-健康-cs}\nSpusťte 「$sync」, potom 「同期（Huawei）」 a nakonec „$build“. Projekt 「健康」.",
            ),
        ),
    )

    private fun defaultScene() = SceneDto(
        name = panel, projectName = project, widthDp = 300, heightDp = 400,
        elements = listOf(
            SceneElementDto(SceneElementType.TEXT, 0, 0, 100, 20, config = linkedMapOf("text" to "Satellite update", "text_ja" to "衛星予測の更新", "text_cs" to "Aktualizace satelitů")),
            SceneElementDto(
                SceneElementType.WEB, 0, 20, 100, 200,
                config = linkedMapOf(
                    "html" to "<a href=\"task://run?task=${enc(build)}\">Build</a>",
                    "html_ja" to "<a href=\"task://run?task=${enc(build)}\">生成</a>",
                    "html_cs" to "<a id=g href=\"task://run?task=${enc(build)}&mode=1\">Sestavit</a>" +
                        "<a href='task://run?task=${enc(build).lowercase()}'>x</a>" +
                        "<a href=\"task://run?task=${build.replace(" ", "+").replace("[", "%5B").replace("]", "%5D")}\">y</a>" +
                        "/* `task://run?task=` is the bridge */",
                    "swipeUp" to sync,
                ),
            ),
            SceneElementDto(SceneElementType.BUTTON, 0, 220, 100, 40, config = linkedMapOf("label" to "Close", "label_ja" to "閉じる", "label_cs" to "Zavřít"), tapTaskName = build, longPressTaskName = sync),
        ),
    )

    private fun recipe(
        names: Map<String, String> = mapOf(
            sync to "Synchronizovat hodinky",
            settings to "Nastavení Zdraví",
            build to "Sestavit předpověď",
        ),
        drop: List<String> = listOf(census),
        private: List<String> = listOf("Huawei_Address", "Huawei_AccountId", "Huawei_Pin"),
        shipped: List<String> = emptyList(),
        notes: Map<String, String> = mapOf(sync to "Synchronizuje hodinky.", build to "Sestaví předpověď."),
    ) = ExportRecipe(
        project = "Zdraví",
        description = "Zdravotní data z hodinek.",
        names = ExportRecipe.Names(
            tasks = names,
            profiles = mapOf("自動同期（Huawei） -- [727]" to "Automatická synchronizace"),
            scenes = mapOf(panel to "Panel satelitů"),
            groups = mapOf("同期" to "Synchronizace", "診断" to "Diagnostika"),
        ),
        notes = ExportRecipe.Names(tasks = notes, groups = mapOf("同期" to "Vše kolem synchronizace.")),
        drop = drop,
        settings = ExportRecipe.Settings(blank = listOf("Huawei_Address", "%Huawei_AccountId"), set = mapOf("Huawei_Language" to "cs-CZ")),
        keep = listOf("Huawei_Lookback"),
        private = private,
        aliasVariable = "Huawei_TaskNames",
        shipped = shipped,
    )

    private val present = mapOf(
        "Huawei_Address" to "AA:BB:CC:11:22:33",
        "Huawei_AccountId" to "1234567890123",
        "Huawei_Pin" to "42",
    )

    private fun convert(
        source: BundleFile = source(),
        recipe: ExportRecipe = recipe(),
        options: LocalizedProjectExport.Options = LocalizedProjectExport.Options(),
        variables: Map<String, String> = present,
    ) = LocalizedProjectExport.convert(source, recipe, "cs", variables, options)

    private fun ok(result: LocalizedProjectExport.Result = convert()): BundleFile {
        assertTrue("the export failed: ${result.report}", result.report.ok)
        return result.bundle!!
    }

    private fun BundleFile.task(name: String) = tasks.first { it.name == name }

    // ---- 1. what is exported ------------------------------------------------------------------

    @Test
    fun `dropped tasks are left out with their notes, and groups nothing sits in any more`() {
        val result = convert()
        val out = ok(result)
        assertEquals(
            listOf("Synchronizovat hodinky", "Nastavení Zdraví", "Sestavit předpověď", "Zdraví -- [000]"),
            out.tasks.map { it.name },
        )
        assertEquals(listOf(census), result.report.dropped)
        assertTrue(out.itemMeta.none { "棚卸し" in it.itemName || it.note == "棚卸し" })
        // 「診断」 still holds the build; 「空の群」 holds nothing and needs no name.
        assertEquals(listOf("Synchronizace", "Diagnostika"), out.groups.map { it.name })
        assertEquals("Synchronizace", out.groups[1].parentGroupName)
        assertEquals(4, result.report.tasks)
        assertEquals(1, result.report.profiles)
        assertEquals(1, result.report.scenes)
    }

    @Test
    fun `a reference to a dropped task stops the export`() {
        val result = convert(recipe = recipe(drop = listOf(census, build)))
        assertNull(result.bundle)
        assertFalse(result.report.ok)
        val dangling = result.report.dangling.joinToString("\n")
        assertTrue(dangling, "“tap_task” → $build (dropped)" in dangling)
        assertTrue(dangling, "tap task → $build (dropped)" in dangling)
        assertTrue("the link in the page: $dangling", "“html” → $build (dropped)" in dangling)
    }

    @Test
    fun `a reference to a task outside the project stops the export unless the recipe allows it`() {
        val tasks = defaultTasks() + task("他 -- [727]", step("task.run", "task" to "白い熊 天気 更新"), step("task.run", "task" to "%Which"))
        val names = recipe().names.tasks + ("他 -- [727]" to "Jiné")
        val stopped = convert(source(tasks = tasks), recipe(names = names))
        assertEquals(listOf("task “他 -- [727]” step 1 (task.run) “task” → 白い熊 天気 更新 (not part of the export)"), stopped.report.dangling)
        val allowed = convert(source(tasks = tasks), recipe(names = names).copy(external = listOf("白い熊 天気 更新"), allowNames = listOf("白い熊 天気 更新")))
        assertEquals("白い熊 天気 更新", ok(allowed).task("Jiné").actions[0].args["task"])
    }

    // ---- 2. the language ----------------------------------------------------------------------

    @Test
    fun `the text of the language becomes the text and every variant is removed`() {
        val out = ok()
        val flash = out.task("Synchronizovat hodinky").actions.first { it.type == "flash" }
        assertEquals(mapOf("text" to "Synchronizuji"), flash.args)
        val allKeys = out.tasks.flatMap { t -> t.actions.flatMap { it.args.keys } } + out.scenes.flatMap { s -> s.elements.flatMap { it.config.keys } }
        assertEquals(emptyList<String>(), allKeys.filter { it.endsWith("_cs") || it.endsWith("_ja") || it.endsWith("_en") })
        val elements = out.scenes.single().elements
        assertEquals("Aktualizace satelitů", elements[0].config["text"])
        assertEquals("Zavřít", elements[2].config["label"])
        assertTrue(elements[1].config.getValue("html").startsWith("<a id=g href="))
        // A text without the language keeps its base.
        assertEquals("Census", ok(convert(recipe = recipe(drop = emptyList(), names = recipe().names.tasks + (census to "Inventura")))).task("Inventura").actions.single().args["text"])
    }

    @Test
    fun `a variant-only key goes too, and a declared key that looks like one stays`() {
        val args = mapOf("text" to "a", "text_cs" to "b", "note_ja" to "only Japanese", "max_cs" to "7")
        assertEquals(mapOf("text" to "b", "max_cs" to "7"), LocalizedProjectExport.promotedArgs(args, "cs", declaredKeys = setOf("max_cs")))
        // A blank text of the language is none.
        assertEquals(mapOf("text" to "a"), LocalizedProjectExport.promotedArgs(mapOf("text" to "a", "text_cs" to " "), "cs", emptySet()))
        // The language's text with no base key creates it.
        assertEquals(mapOf("title" to "T"), LocalizedProjectExport.promotedArgs(mapOf("title_cs" to "T"), "cs", emptySet()))
    }

    @Test
    fun `a text with other languages but not this one is listed`() {
        val tasks = defaultTasks() + task("他 -- [727]", step("flash", "text" to "Only two", "text_ja" to "二つだけ"))
        val result = convert(source(tasks = tasks), recipe(names = recipe().names.tasks + ("他 -- [727]" to "Jiné")))
        assertTrue(result.report.ok)
        assertEquals(listOf("task “他 -- [727]” step 1 (flash)" to "text"), result.report.untranslated.map { it.item to it.key })
    }

    // ---- 3. step notes ------------------------------------------------------------------------

    @Test
    fun `labels are cleared and comment steps removed — unless asked to stay`() {
        val without = ok().task("Synchronizovat hodinky")
        assertTrue(without.actions.none { it.type == "flow.comment" })
        assertTrue(without.actions.all { it.label == null })
        val kept = ok(convert(options = LocalizedProjectExport.Options(removeStepNotes = false))).task("Synchronizovat hodinky")
        assertEquals("flow.comment", kept.actions[0].type)
        assertEquals("設定を読む", kept.actions[1].label)
    }

    // ---- 4. names -----------------------------------------------------------------------------

    @Test
    fun `a name is rewritten wherever it is used as a name`() {
        val out = ok()
        assertEquals(listOf("Zdraví"), out.projects.map { it.name })
        assertEquals("Zdravotní data z hodinek.", out.projects.single().description)
        assertEquals(0xFFFF00, out.projects.single().color)
        assertTrue((out.tasks.map { it.projectName } + out.scenes.map { it.projectName } + out.profiles.map { it.projectName } + out.groups.map { it.projectName } + out.itemMeta.map { it.projectName }).all { it == "Zdraví" })
        val s = out.task("Synchronizovat hodinky").actions
        assertEquals("Nastavení Zdraví", s.first { it.type == "task.run" }.args["task"])
        assertEquals("Sestavit předpověď", s.first { it.type == "notify.show" }.args["tap_task"])
        assertEquals("Panel satelitů", s.first { it.type == "scene.show" }.args["scene"])
        assertEquals("Automatická synchronizace", s.first { it.type == "profile.toggle" }.args["profile"])
        // A title that merely equals a word is wording.
        assertEquals("Synchronizace", s.first { it.type == "notify.show" }.args["title"])
        val profile = out.profiles.single()
        assertEquals("Automatická synchronizace", profile.name)
        assertEquals("Synchronizovat hodinky", profile.enterTaskName)
        assertEquals("", profile.exitTaskName)
        val scene = out.scenes.single()
        assertEquals("Panel satelitů", scene.name)
        assertEquals("Sestavit předpověď", scene.elements[2].tapTaskName)
        assertEquals("Synchronizovat hodinky", scene.elements[2].longPressTaskName)
        assertEquals("Synchronizovat hodinky", scene.elements[1].config["swipeUp"])
        val meta = out.itemMeta.first { it.itemName == "Synchronizovat hodinky" }
        assertEquals("Synchronizace", meta.groupName)
    }

    @Test
    fun `links in a page are rewritten whatever way the name was encoded`() {
        val html = ok().scenes.single().elements[1].config.getValue("html")
        val new = enc("Sestavit předpověď")
        assertEquals(
            "<a id=g href=\"task://run?task=$new&mode=1\">Sestavit</a>" +
                "<a href='task://run?task=$new'>x</a>" +
                "<a href=\"task://run?task=$new\">y</a>" +
                "/* `task://run?task=` is the bridge */",
            html,
        )
        assertTrue("Sestavit%20p%C5%99edpov%C4%9B%C4%8F" in html)
    }

    @Test
    fun `quoted names follow in full and in short, and the guide follows the project`() {
        val out = ok()
        val guideTask = out.task("Zdraví -- [000]")
        val dialog = guideTask.actions.single().args
        assertEquals("Zdraví", dialog["title"])
        assertEquals("Zdraví", dialog["links"])
        assertEquals(
            "{fold:info-Zdraví-cs}\nSpusťte 「Synchronizovat hodinky」, potom 「Synchronizovat hodinky」 a nakonec „Sestavit předpověď“. Projekt 「Zdraví」.",
            dialog["text"],
        )
        // „…“ with the short form, in a notification.
        assertEquals("Potom spusťte „Sestavit předpověď“", out.task("Synchronizovat hodinky").actions.first { it.type == "notify.show" }.args["text"])
    }

    @Test
    fun `one name never clobbers part of another, and a new name is not renamed again`() {
        val tasks = listOf(
            task("同期", step("flash", "text" to "「同期」「同期 全部」「全部」")),
            task("同期 全部", step("task.run", "task" to "同期")),
            task("全部", step("task.run", "task" to "同期 全部")),
        )
        // 「同期」 becomes 「全部」, and 「全部」 becomes something else: one pass, no chain.
        val names = mapOf("同期" to "全部", "同期 全部" to "Vše", "全部" to "Zbytek")
        val result = LocalizedProjectExport.convert(
            source(tasks = tasks, scenes = emptyList(), profiles = emptyList(), groups = emptyList(), itemMeta = emptyList()),
            ExportRecipe(project = "P", description = "d", names = ExportRecipe.Names(tasks = names)),
            "cs",
        )
        val out = ok(result)
        assertEquals("「全部」「Vše」「Zbytek」", out.task("全部").actions.single().args["text"])
        assertEquals("全部", out.task("Vše").actions.single().args["task"])
        assertEquals("Vše", out.task("Zbytek").actions.single().args["task"])
    }

    @Test
    fun `notes come from the recipe, and a note it lacks is listed`() {
        val result = convert()
        val out = ok(result)
        assertEquals("Synchronizuje hodinky.", out.itemMeta.first { it.itemName == "Synchronizovat hodinky" }.note)
        assertEquals("Sestaví předpověď.", out.itemMeta.first { it.itemName == "Sestavit předpověď" }.note)
        assertEquals("Vše kolem synchronizace.", out.groups.first { it.name == "Synchronizace" }.note)
        assertEquals(emptyList<String>(), result.report.missingNotes)
        // A note the recipe has for an item that had none here is added.
        val added = ok(convert(recipe = recipe(notes = recipe().notes.tasks + (settings to "Zde se nastavuje vše."))))
        assertEquals("Zde se nastavuje vše.", added.itemMeta.first { it.itemName == "Nastavení Zdraví" }.note)
        // The source has a note, the recipe none: blank, and said.
        val lacking = convert(recipe = recipe(notes = emptyMap()))
        assertEquals(listOf("tasks: $sync"), lacking.report.missingNotes)
        assertEquals("", lacking.bundle!!.itemMeta.first { it.itemName == "Synchronizovat hodinky" }.note)
        assertTrue(lacking.report.ok)
    }

    // ---- 5. settings --------------------------------------------------------------------------

    @Test
    fun `settings are blanked or set, and marked to keep their value on import`() {
        val result = convert()
        val steps = ok(result).task("Nastavení Zdraví").actions.associate { it.args.getValue("name").removePrefix("%") to it.args }
        assertEquals("", steps.getValue("Huawei_Address")["value"])
        assertEquals("true", steps.getValue("Huawei_Address")[ImportKeeps.FLAG])
        assertEquals("", steps.getValue("Huawei_AccountId")["value"])
        assertEquals("true", steps.getValue("Huawei_AccountId")[ImportKeeps.FLAG])
        // Set by the recipe, over the language's own variant.
        assertEquals(mapOf("name" to "Huawei_Language", "value" to "cs-CZ", ImportKeeps.FLAG to "true"), steps.getValue("Huawei_Language"))
        // Kept without a change of value.
        assertEquals("48", steps.getValue("Huawei_Lookback")["value"])
        assertEquals("true", steps.getValue("Huawei_Lookback")[ImportKeeps.FLAG])
        // Not named by the recipe: untouched.
        assertEquals(mapOf("name" to "Huawei_Timeout", "value" to "180"), steps.getValue("Huawei_Timeout"))
        assertEquals(4, result.report.settingsKept)
    }

    // ---- 6. the one variable ------------------------------------------------------------------

    @Test
    fun `the alias map is the only variable, and the app reads it`() {
        val variable = ok().variables.single()
        assertEquals("Huawei_TaskNames", variable.name)
        assertEquals("Zdraví", variable.projectName)
        assertEquals(
            mapOf(
                sync to "Synchronizovat hodinky",
                settings to "Nastavení Zdraví",
                build to "Sestavit předpověď",
                guide to "Zdraví -- [000]",
            ),
            HealthTaskNames.parse(variable.value),
        )
        assertEquals(HealthTaskNames.ALIAS_VARIABLE, variable.name)
        // A recipe without one ships no variable at all.
        assertEquals(emptyList<VariableDto>(), ok(convert(recipe = recipe().copy(aliasVariable = ""))).variables)
    }

    // ---- 7. checks ----------------------------------------------------------------------------

    @Test
    fun `an item without a name in the recipe stops the export`() {
        val result = convert(recipe = recipe(names = recipe().names.tasks - build).copy(names = recipe().names.copy(tasks = recipe().names.tasks - build, scenes = emptyMap())))
        assertNull(result.bundle)
        assertEquals(listOf("tasks: $build", "scenes: $panel"), result.report.missingNames)
    }

    @Test
    fun `two items with one new name stop the export`() {
        val result = convert(recipe = recipe(names = recipe().names.tasks + (build to "synchronizovat HODINKY")))
        assertNull(result.bundle)
        assertEquals(1, result.report.duplicateNames.size)
        assertTrue(result.report.duplicateNames.single().startsWith("tasks: "))
    }

    @Test
    fun `the present value of a private variable anywhere in the output stops the export`() {
        // Inside a page, where no rule of the recipe reaches.
        val scene = defaultScene().let { s ->
            s.copy(elements = s.elements + SceneElementDto(SceneElementType.WEB, 0, 0, 1, 1, config = mapOf("html" to "<i>account 1234567890123</i>")))
        }
        val result = convert(source(scenes = listOf(scene)))
        assertNull(result.bundle)
        assertEquals(listOf("the present value of %Huawei_AccountId"), result.report.leaks)
        // The value itself is never in the report.
        assertFalse("1234567890123" in result.report.toString())
        // A value under four characters is not searched for, and that is said.
        assertEquals(listOf("Huawei_Pin"), result.report.tooShortToCheck)
    }

    @Test
    fun `a Bluetooth address or a path of the owner's storage stops the export`() {
        val withMac = defaultTasks() + task("他 -- [727]", step("huawei.sync", "address" to "a4-aa-fe-34-29-0f"))
        val names = recipe().names.tasks + ("他 -- [727]" to "Jiné")
        val mac = convert(source(tasks = withMac), recipe(names = names, private = emptyList()))
        assertNull(mac.bundle)
        assertEquals(listOf("a Bluetooth address, in 1 place"), mac.report.leaks)
        val withPath = defaultTasks() + task("他 -- [727]", step("file.write", "path" to "/sdcard/〇/[979] バックアップ/x.txt"))
        val path = convert(source(tasks = withPath), recipe(names = names))
        assertEquals(listOf("a path under /sdcard/〇"), path.report.leaks)
        // A time, a version and a hash are no address.
        val harmless = defaultTasks() + task("他 -- [727]", step("flash", "text" to "12:34:56 v1.2.3 0a:1b:2c:3d:4e:5f:60"))
        assertTrue(convert(source(tasks = harmless), recipe(names = names)).report.ok)
    }

    @Test
    fun `kana and kanji left in a text are listed, outside the names the recipe allows`() {
        val tasks = defaultTasks() + task(
            "他 -- [727]",
            step("flash", "text" to "Otevřete 白い熊 天気"),
            step("flash", "text" to "Stiskněte 更新 na hodinkách", "text_cs" to ""),
        )
        val names = recipe().names.tasks + ("他 -- [727]" to "Jiné")
        val result = convert(source(tasks = tasks), recipe(names = names).copy(allowNames = listOf("白い熊 天気")))
        assertTrue(result.report.ok)
        assertEquals(
            listOf(Triple("task “Jiné” step 2 (flash)", "text", "Stiskněte 更新 na hodinkách")),
            result.report.remainingJapanese.map { Triple(it.item, it.key, it.sample) },
        )
        // The default project is clean: nothing Japanese is left.
        assertEquals(emptyList<LocalizedProjectExport.Remaining>(), convert().report.remainingJapanese)
    }

    @Test
    fun `what was shipped before and is gone now is to be deleted by hand`() {
        val result = convert(recipe = recipe(shipped = listOf("Synchronizovat hodinky", "Inventura hodinek", "Starý panel")))
        assertEquals(listOf("Inventura hodinek", "Starý panel"), result.report.removed)
        assertEquals(
            listOf("Synchronizovat hodinky", "Nastavení Zdraví", "Sestavit předpověď", "Zdraví -- [000]", "Automatická synchronizace", "Panel satelitů"),
            result.report.shipped,
        )
    }

    @Test
    fun `recipe entries for items that are gone are listed`() {
        val result = convert(recipe = recipe(names = recipe().names.tasks + ("もう無い" to "Pryč"), drop = listOf(census, "消えた")))
        assertTrue(result.report.ok)
        assertEquals(listOf("names.tasks: もう無い", "drop: 消えた"), result.report.staleRecipeEntries)
    }

    @Test
    fun `without a project name, or with two projects, nothing is exported`() {
        assertEquals(listOf("the recipe names no project (“project”)"), convert(recipe = recipe().copy(project = " ")).report.other)
        val two = source().let { it.copy(projects = it.projects + ProjectDto("回転")) }
        assertNull(convert(two).bundle)
    }

    // ---- the whole -----------------------------------------------------------------------------

    @Test
    fun `the same input gives the same bytes`() {
        val first = LocalizedProjectExport.encode(ok())
        val second = LocalizedProjectExport.encode(ok())
        assertEquals(first, second)
        assertTrue(first.startsWith("{"))
        assertFalse("古い警告" in first)
    }

    @Test
    fun `what is exported is a bundle the app imports`() {
        registerActionMetadata()
        val text = LocalizedProjectExport.encode(ok())
        val decoded = RuleDeckBundleCodec.decode(text)
        val plan = RuleDeckBundleCodec.validate(decoded)
        assertTrue(plan.warnings.toString(), plan.canImport)
        assertEquals(emptyList<String>(), plan.lossyWarnings)
        assertEquals(4, decoded.tasks.size)
        assertEquals("Zdraví", decoded.projects.single().name)
        // The profile and the scene found their tasks by name.
        val taskIds = decoded.tasks.associate { it.name to it.id }
        assertEquals(taskIds["Synchronizovat hodinky"], decoded.profiles.single().enterTaskId)
        assertEquals(taskIds["Sestavit předpověď"], decoded.scenes.single().elements[2].tapTaskId)
        // The alias variable is the new project's own.
        assertEquals(decoded.projects.single().id, decoded.variables.single().projectId)
    }

    // ---- the recipe ---------------------------------------------------------------------------

    @Test
    fun `a recipe is read leniently, and a text that is none fails`() {
        val parsed = ExportRecipe.parse(
            """
            {
              // comments and a trailing comma are fine
              "project": "Zdraví",
              "names": {"tasks": {"同期": "Synchronizovat"}},
              "settings": {"blank": ["Huawei_Address"], "set": {"Huawei_Language": "cs-CZ"}},
              "private": ["Huawei_Address"],
              "aliasVariable": "Huawei_TaskNames",
              "somethingNew": [1, 2, 3],
            }
            """.trimIndent(),
        ).getOrThrow()
        assertEquals("Zdraví", parsed.project)
        assertEquals(mapOf("同期" to "Synchronizovat"), parsed.names.tasks)
        assertEquals(listOf("Huawei_Address"), parsed.settings.blank)
        assertEquals(emptyList<String>(), parsed.shipped)
        assertTrue(ExportRecipe.parse("not a recipe").isFailure)
        assertTrue(ExportRecipe.parse("").isFailure)
        assertEquals("cs", ExportRecipe.languageOf("Export_cs"))
        assertEquals("Export_cs", ExportRecipe.variableName("cs"))
        assertNull(ExportRecipe.languageOf("Export_"))
        assertNull(ExportRecipe.languageOf("Exported"))
        assertNull(ExportRecipe.languageOf("Export_cs_old"))
    }

    @Test
    fun `the shipped list is written back without disturbing the rest`() {
        val text = """{"project": "Zdraví", "somethingNew": {"a": 1}, "shipped": ["old"], "names": {"tasks": {"同期": "S"}}}"""
        val once = ExportRecipe.withShipped(text, listOf("S", "Panel"))
        assertNotNull(once)
        val parsed = ExportRecipe.parse(once!!).getOrThrow()
        assertEquals(listOf("S", "Panel"), parsed.shipped)
        assertEquals(mapOf("同期" to "S"), parsed.names.tasks)
        assertTrue("\"somethingNew\"" in once)
        // Written the same way every time.
        assertEquals(once, ExportRecipe.withShipped(once, listOf("S", "Panel")))
        assertNull(ExportRecipe.withShipped("not json", listOf("S")))
    }

    // ---- the note and the result --------------------------------------------------------------

    @Test
    fun `the note is written in the language of whoever imports it`() {
        val report = convert(recipe = recipe(shipped = listOf("Inventura hodinek"))).report
        val note = LocalizedProjectExportRun.noteText(report, "Zdraví_cs_2026-12-11_10-00-00.json", Say("cs"))
        assertTrue(note, note.startsWith("„Zdraví“ — projekt pro 白い熊 自由作業盤\nSoubor: Zdraví_cs_2026-12-11_10-00-00.json\n"))
        assertTrue(note, "„Importovat JSON…“" in note)
        assertTrue(note, "„Do stávajícího“" in note)
        assertTrue(note, "Spusťte úlohu „Zdraví -- [000]“" in note)
        assertTrue(note, note.trimEnd().endsWith("Už nejsou součástí projektu — smažte je ručně:\n- Inventura hodinek"))
        val english = LocalizedProjectExportRun.noteText(report, "f.json", Say("en"))
        assertTrue(english.startsWith("“Zdraví” — a project for 白い熊 自由作業盤"))
        assertEquals("Zdraví_cs_2026-12-11_10-00-00", LocalizedProjectExportRun.fileStem("Zdraví", "cs", "2026-12-11_10-00-00"))
        assertEquals("a_b_cs_s", LocalizedProjectExportRun.fileStem("a/b", "cs", "s"))
    }

    @Test
    fun `what the export came to is said, failures first`() {
        val failed = convert(recipe = recipe(drop = listOf(census, build)))
        val lines = LocalizedProjectExportRun.describe(LocalizedProjectExportRun.Outcome(failed.report), Say("en"))
        assertEquals("Nothing was written.", lines.first())
        assertTrue("Names something that is not exported" in lines)
        assertTrue(lines.any { it.startsWith("· ") && "(dropped)" in it })
        val fine = convert(recipe = recipe(shipped = listOf("Starý panel")))
        val said = LocalizedProjectExportRun.describe(
            LocalizedProjectExportRun.Outcome(fine.report, java.io.File("/sdcard/tmp/Zdraví_cs_x.json"), java.io.File("/sdcard/tmp/Zdraví_cs_x.txt")),
            Say("en"),
        )
        assertEquals("Written: /sdcard/tmp/Zdraví_cs_x.json", said[0])
        assertEquals("Note: /sdcard/tmp/Zdraví_cs_x.txt", said[1])
        assertTrue("“Zdraví”: 4 tasks, 1 profiles, 1 scenes" in said)
        assertTrue("4 settings keep their value on import" in said)
        assertTrue(said.containsAll(listOf("To delete by hand on the other phone", "· Starý panel")))
    }
}
