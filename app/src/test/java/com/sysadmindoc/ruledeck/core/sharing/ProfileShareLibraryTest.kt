package com.sysadmindoc.ruledeck.core.sharing

import com.sysadmindoc.ruledeck.core.capabilities.CapabilityLevel
import com.sysadmindoc.ruledeck.core.model.ActionSpec
import com.sysadmindoc.ruledeck.core.model.ContextSpec
import com.sysadmindoc.ruledeck.core.model.ContextType
import com.sysadmindoc.ruledeck.core.model.Profile
import com.sysadmindoc.ruledeck.core.model.Task
import com.sysadmindoc.ruledeck.core.transfer.RuleDeckBundleCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileShareLibraryTest {
    @Test
    fun manifestSummarizesBundleAndSafetyFindings() {
        val bundle = RuleDeckBundleCodec.build(
            appVersion = "0.2.28",
            exportedAtEpochMs = 123L,
            profiles = listOf(
                Profile(
                    id = 1,
                    name = "Shared",
                    enterTaskId = 1,
                    contexts = listOf(ContextSpec(ContextType.EVENT, config = mapOf("event" to "nfc"))),
                )
            ),
            tasks = listOf(
                Task(
                    id = 1,
                    name = "Shared task",
                    actions = listOf(
                        ActionSpec(type = "notify.show"),
                        ActionSpec(type = "script.termux.run"),
                        // The unsupported exemplar is `tile.set`, not upstream's `app.kill`: the
                        // fork drives app.kill through Shizuku (so it is addable), and since
                        // 2026-11-29 reboot as well.
                        ActionSpec(type = "tile.set"),
                        ActionSpec(type = "log"),
                    ),
                )
            ),
        )

        val manifest = ProfileShareLibrary.buildManifest(
            ProfileShareDraft(
                slug = "nfc-checkin",
                title = "NFC Check-in",
                summary = "Log and notify from an NFC tag.",
                author = "RuleDeck",
                screenshots = listOf("nfc-checkin.png"),
                bundle = bundle,
            )
        )

        assertEquals("nfc-checkin", manifest.slug)
        assertEquals(1, manifest.profileCount)
        assertEquals(1, manifest.taskCount)
        assertEquals(4, manifest.actionCount)
        assertEquals(1, manifest.contextCount)
        assertEquals(1, manifest.screenshotCount)
        assertEquals(ShareTrustLevel.CommunityUnverified, manifest.trustLevel)
        assertTrue(manifest.hasBlockingFindings)

        val requirements = manifest.capabilityRequirements.associateBy { it.actionId }
        assertEquals(CapabilityLevel.RequiresSetup, requirements.getValue("notify.show").level)
        assertEquals(CapabilityLevel.RequiresSetup, requirements.getValue("script.termux.run").level)
        assertEquals(CapabilityLevel.Unsupported, requirements.getValue("tile.set").level)
        assertTrue(manifest.findings.any { it.message.contains("tile.set") && it.severity == ShareFindingSeverity.Blocker })
    }

    @Test
    fun safeBundleWithoutUnsupportedActionsHasNoBlockers() {
        val bundle = RuleDeckBundleCodec.build(
            appVersion = "0.2.28",
            exportedAtEpochMs = 123L,
            profiles = listOf(Profile(id = 1, name = "Safe", enterTaskId = 1, contexts = listOf(ContextSpec(ContextType.TIME)))),
            tasks = listOf(Task(id = 1, name = "Safe task", actions = listOf(ActionSpec(type = "log")))),
        )

        val manifest = ProfileShareLibrary.buildManifest(
            ProfileShareDraft(
                slug = "safe-log",
                title = "Safe Log",
                summary = "A local-only log pattern.",
                screenshots = listOf("safe-log.png"),
                bundle = bundle,
            )
        )

        assertFalse(manifest.hasBlockingFindings)
        assertTrue(manifest.capabilityRequirements.isEmpty())
    }

    @Test
    fun invalidSlugIsRejected() {
        val bundle = RuleDeckBundleCodec.build(
            appVersion = "0.2.28",
            exportedAtEpochMs = 123L,
            profiles = emptyList(),
            tasks = emptyList(),
        )

        val error = runCatching {
            ProfileShareLibrary.buildManifest(
                ProfileShareDraft(
                    slug = "Bad Slug",
                    title = "Bad",
                    summary = "Invalid slug.",
                    bundle = bundle,
                )
            )
        }.exceptionOrNull()

        assertTrue(error is IllegalArgumentException)
    }

    @Test
    fun submissionMarkdownIncludesCountsAndSafetyFindings() {
        val bundle = RuleDeckBundleCodec.build(
            appVersion = "0.2.28",
            exportedAtEpochMs = 123L,
            profiles = emptyList(),
            tasks = emptyList(),
        )
        val manifest = ProfileShareLibrary.buildManifest(
            ProfileShareDraft(
                slug = "empty-draft",
                title = "Empty Draft",
                summary = "A placeholder share draft.",
                bundle = bundle,
            )
        )

        val markdown = ProfileShareLibrary.submissionMarkdown(manifest)

        assertTrue(markdown.contains("GitHub Discussions"))
        assertTrue(markdown.contains("https://github.com/SysAdminDoc/RuleDeck/discussions"))
        assertTrue(markdown.contains("Profiles: 0"))
        assertTrue(markdown.contains("No screenshots"))
    }
}
