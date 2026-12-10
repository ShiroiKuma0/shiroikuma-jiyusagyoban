package com.sysadmindoc.ruledeck.core.actions

import android.content.pm.PackageManager
import android.content.res.Configuration
import android.content.res.Resources
import android.os.LocaleList
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import java.util.Locale

// ---------------------------------------------------------------------------------------------
// System-locale actions (白い熊: locale-switch task, 2026-07-23). The 2026-07-22 ja switch wiped
// contacts2.db (EMUI's contacts provider corrupts mid-rebuild on locale change), so locale flips
// are driven by a task that backs contacts up first — these actions are its read/write halves.
// ---------------------------------------------------------------------------------------------

/**
 * The system's own first language, read from the system's GLOBAL configuration — the one
 * [SetLocaleAction] writes. `Resources.getSystem()` is this process's view of it, and a process
 * with a language of its own (the app-language setting, `i18n/AppLanguage.kt`) is handed that
 * language first: with the app set to English the toggle read "en" whatever the phone spoke, and
 * "switched to Japanese" every time (白い熊, 2026-12-10). The process view is only the fallback.
 */
private fun currentSystemLocale(): Locale = runCatching {
    val am = Class.forName("android.app.ActivityManager").getMethod("getService").invoke(null)!!
    val config = am.javaClass.getMethod("getConfiguration").invoke(am) as Configuration
    config.locales[0]
}.getOrNull() ?: Resources.getSystem().configuration.locales[0]

/**
 * `Get Locale` — store the current system locale into variables.
 *
 * Args:
 *   - "var":          variable for the full BCP-47 tag, e.g. "ja-CZ" (required).
 *   - "language_var": optional variable for just the language code, e.g. "ja" —
 *                     the toggle/already-set checks compare this, ignoring region.
 */
class GetLocaleAction : Action {
    override val id = "system.get_locale"
    override val category = ActionCategory.SETTINGS

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val varName = args["var"]?.trim()?.ifBlank { null }
            ?: return ActionResult.Failure("missing var")
        val locale = currentSystemLocale()
        ctx.variables.set(varName, locale.toLanguageTag())
        args["language_var"]?.trim()?.ifBlank { null }?.let { ctx.variables.set(it, locale.language) }
        ctx.logger("Get locale: ${locale.toLanguageTag()} → %$varName")
        return ActionResult.Success
    }
}

/**
 * The system's locale list after the user picks [target]'s language in Settings: the entry of that
 * language which the list already holds goes first, unchanged (the list's "en-JP" stays "en-JP",
 * whatever region the request named), and the rest follow in their old order. Before 2026-11-29 the
 * requested tag itself was put in front, so a task asking for "en-CZ" on a phone holding "en-JP"
 * ADDED a third entry instead of choosing the second.
 */
internal fun promoteLocale(existing: List<Locale>, target: Locale): List<Locale> {
    val held = existing.firstOrNull { it.language == target.language }
    val first = held ?: target
    return listOf(first) + existing.filter { it !== held && it.toLanguageTag() != first.toLanguageTag() }
}

/**
 * `Set Locale` — change the system locale, persistently, without root.
 *
 * It does what tapping a language in Settings → 言語と地域 does (白い熊, 2026-11-29): the entry of
 * that LANGUAGE which the system's list already holds moves to the top, exactly as it stands —
 * region included — and every other entry keeps its order. Nothing is added and nothing removed.
 * Only a language the list does not hold yet is put in front as the tag given. ([promoteLocale])
 *
 * Args:
 *   - "locale":     a language or BCP-47 tag ("en", "en-JP"), or two comma-separated ones ("ja,en")
 *                   meaning toggle: set the first whose language differs from the current one.
 *   - "result_var": optional variable that receives the tag actually set.
 *
 * Mechanism (EMUI 12 / Android 12 — no LocaleManager): requires CHANGE_CONFIGURATION, whose
 * "development" protection flag makes it adb-grantable once, surviving reboots:
 *   adb shell pm grant shiroikuma.jiyusagyoban android.permission.CHANGE_CONFIGURATION
 * Then IActivityManager.updatePersistentConfiguration (greylisted, reflection) with a
 * Configuration carrying the new LocaleList and userSetLocale=true — the classic MoreLocale
 * path; persists via persist.sys.locale / Settings.System.
 */
class SetLocaleAction : Action {
    override val id = "system.set_locale"
    override val category = ActionCategory.SETTINGS

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val spec = args["locale"]?.trim()?.ifBlank { null }
            ?: return ActionResult.Failure("missing locale (a BCP-47 tag, or \"tagA,tagB\" to toggle)")
        val candidates = spec.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        if (candidates.isEmpty()) return ActionResult.Failure("missing locale")
        val parsed = candidates.map { tag ->
            val loc = Locale.forLanguageTag(tag)
            if (loc.language.isEmpty()) return ActionResult.Failure("invalid locale tag: $tag")
            loc
        }

        val current = currentSystemLocale()
        // Single tag → set it. A pair → toggle: the first entry whose language isn't current.
        val target = parsed.firstOrNull { it.language != current.language }
        if (target == null) {
            // e.g. toggle pair "ja,ja" — nothing to change to.
            return ActionResult.Failure("no candidate in \"$spec\" differs from the current locale (${current.toLanguageTag()})")
        }

        if (ctx.app.checkSelfPermission(android.Manifest.permission.CHANGE_CONFIGURATION) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return ActionResult.Failure(
                "CHANGE_CONFIGURATION not granted — run once over adb: " +
                    "pm grant ${ctx.app.packageName} android.permission.CHANGE_CONFIGURATION",
            )
        }
        // updatePersistentConfiguration additionally enforces the WRITE_SETTINGS appop
        // (seen live on EMUI 12, run log 2026-07-23).
        if (!android.provider.Settings.System.canWrite(ctx.app)) {
            return ActionResult.Failure(
                "WRITE_SETTINGS not granted — run once over adb: " +
                    "appops set ${ctx.app.packageName} WRITE_SETTINGS allow " +
                    "(or enable \"modify system settings\" for the app)",
            )
        }

        return try {
            // IActivityManager (hidden): getConfiguration → set locales → updatePersistentConfiguration.
            val am = Class.forName("android.app.ActivityManager").getMethod("getService").invoke(null)
                ?: return ActionResult.Failure("ActivityManager.getService() returned null")
            val config = am.javaClass.getMethod("getConfiguration").invoke(am) as Configuration
            // Reorder the EXISTING locale list so the target is primary; keep every other installed
            // language. Replacing the list with LocaleList(target) alone dropped the other language
            // from the system (EMUI removed English from 言語と地域 on the ja switch, 白い熊 2026-07-23).
            val existing = config.locales
            val ordered = promoteLocale((0 until existing.size()).map { existing[it] }, target)
            val chosen = ordered.first()
            config.setLocales(LocaleList(*ordered.toTypedArray()))
            // userSetLocale=true marks the change as user-chosen so the framework persists it.
            runCatching { Configuration::class.java.getField("userSetLocale").setBoolean(config, true) }
            am.javaClass.getMethod("updatePersistentConfiguration", Configuration::class.java).invoke(am, config)
            args["result_var"]?.trim()?.ifBlank { null }?.let { ctx.variables.set(it, chosen.toLanguageTag()) }
            ctx.logger("Set locale: ${current.toLanguageTag()} → ${chosen.toLanguageTag()}")
            ActionResult.Success
        } catch (e: Exception) {
            // A hidden-API block surfaces as NoSuchMethodException — name it so the fallback
            // (HiddenApiBypass / Shizuku user-service) can be decided from the run log.
            ActionResult.Failure("set locale failed: ${e.cause?.message ?: e.message ?: e.javaClass.simpleName}")
        }
    }
}
