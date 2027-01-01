package com.sysadmindoc.ruledeck.core.automation

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Binder
import java.security.MessageDigest

/**
 * Who is allowed through the automation door, and how that is decided.
 *
 * ## Why not a token
 *
 * The token this replaces was a 48-character secret 白い熊 pasted from one app's settings into
 * another's. It cannot survive a wipe, which is fatal for the case the whole family now exists to
 * serve: 応用管理 restoring apps and their data onto a clean phone, where nothing is configured yet.
 *
 * ## Why not a `shiroikuma.*` prefix
 *
 * Because that is not an identity. What makes [android.content.ContentProvider.getCallingPackage]
 * worth anything is that a package name **cannot be taken while the real package is installed** —
 * package names are not a namespace anyone owns, so any sideloaded app may call itself
 * `shiroikuma.evil` and pass a prefix test. Since the caller supplies the file descriptor an export
 * is written into, a prefix check would hand such an app the complete data of every sister app in
 * turn: strictly weaker than the token it replaces (応用管理, 2026-09-04, catching this in review).
 *
 * ## What is actually checked, in order
 *
 * 1. **An exact name** from [CALLERS]. Two callers exist and both are known here; a third is a
 *    one-line change.
 * 2. **The uid agrees.** `getCallingPackage()` reflects the caller's declared attribution, and
 *    packages sharing a uid are not distinguished by it, so it is confirmed against the uid the
 *    kernel reports.
 * 3. **The signing certificate matches a pinned hash.** This is the one that closes the real gap:
 *    *whichever caller package is absent from the device is a name anyone can take*, and the
 *    clean-phone case this contract exists for is precisely a device where not everything is
 *    installed yet — the moment the assumption is weakest is the moment it is most needed
 *    (白い熊, 2026-09-04, choosing to pin).
 */
object AutomationCallers {

    /**
     * The apps allowed to drive this one's data door.
     *
     * 応用管理 backs up and restores; 自由作業盤 runs the 保存復元 batch. Nothing else has any
     * business exporting another app's data, and an entry added here is a deliberate act.
     */
    private val CALLERS = mapOf(
        "shiroikuma.oyokanri" to "9c585f4d118cb97ff653f949a8872875548403b9083ce6b9baa2e8f0c55ac6cc",
        "shiroikuma.jiyusagyoban" to "efd0d352192651593a92288ecdc64fc87262ec8648c24ed8f51a5587d46ac602",
        // 白い熊 kxkb hands reviewed walk-capture sentences to 言語島 (`gengoshima_intake` only in
        // practice; docs/sister-app-contract-kxkb-gengoshima.md). Pin from its release key.
        "shiroikuma.kxkb" to "346ab2a36c617138f6259688aba61feb8a84f9fdf2d207b2636b07ddb2688acb",
        // 白い熊 時間 opens EMUI's 起動マネージャー at itself, and nothing else ([scopeRefusal]).
        // Pin read from its signed 0.0.0+010 APK (2026-12-12).
        JIKAN to "ac6ba976ac2102d68935f8ae14ae1469a841f8bfcfcaaceddaf856d274dbec49",
        // 白い熊 車 runs a task from a car key, and lists the tasks to choose from
        // (docs/sister-app-contract-run-task.md). Pin read from its signed +004 APK (2026-12-22).
        KURUMA to "210cd0c4622b038396dc3b3cb389a3cccd17bcf3c89d8d119da90bb888b5394f",
        // 白い熊 MPV 拡張 hands a corrected transcription to ONE task, and nothing else
        // ([scopeRefusal]). Pin read from its signed 2.0.0+005 APK (2026-12-22).
        MPV to "f878d2fdec9a152c88cc138f35962f877f49cfc9422a117ed98efcb3f547c8ba",
        // 白い熊 記事 says where the grip of its scroll bar is, and hands a sideways swipe on it back —
        // nothing else ([scopeRefusal]; docs/sister-app-contract-edge-gap.md). Pin read from its
        // signed +015 and +016 APKs (2026-12-31).
        KIJI to "a131b6a83f50979e46439bbc9ad8df7f8c9c9f2b53c008235aa16d91c85d967c",
    )

    const val KXKB = "shiroikuma.kxkb"
    const val JIKAN = "shiroikuma.jikan"
    const val KURUMA = "shiroikuma.kuruma"
    const val MPV = "shiroikuma.mpvkakucho"
    const val KIJI = "shiroikuma.kiji"
    const val METHOD_EDGE_GAP = "edge_gap"
    const val METHOD_EDGE_SWIPE = "edge_swipe"
    const val METHOD_LIST_TASKS = "list_tasks"

    /** The one task MPV 拡張 may run: the corrected transcription of a voice memo. */
    const val MPV_TASK = "音声覚書 転写更新 -- [20][877]"
    const val MPV_PROJECT = "音声覚書"
    const val METHOD_INTAKE = "gengoshima_intake"
    const val METHOD_RUN_TASK = "run_task"

    /** The one task 時間 may run, about itself only. */
    const val JIKAN_TASK = "起動マネージャーを開く"
    const val JIKAN_PROJECT = "アプリ起動"

    /**
     * What an identified caller may ask for: null when [method] is within its scope, otherwise the
     * refusal. 応用管理 and this app itself have the whole door. kxkb has one method. 時間 has one
     * method, for one task, about one package — its own; it must never reach the export or restore
     * half of this door, nor run any other task, nor point that task at another app.
     */
    fun scopeRefusal(caller: String?, method: String, task: String?, project: String?, targetPackage: String?): String? =
        when (caller) {
            KXKB -> if (method == METHOD_INTAKE) null else "ERROR:caller not allowed for $method"
            JIKAN -> when {
                method != METHOD_RUN_TASK -> "ERROR:caller not allowed for $method"
                task?.trim() != JIKAN_TASK -> "ERROR:caller not allowed for task: ${task.orEmpty()}"
                !project.isNullOrBlank() && project.trim() != JIKAN_PROJECT ->
                    "ERROR:caller not allowed for project: $project"
                targetPackage != JIKAN -> "ERROR:caller may only name itself as target"
                else -> null
            }
            // 車: any task, and their list — never the export or restore half of the door.
            KURUMA -> if (method == METHOD_RUN_TASK || method == METHOD_LIST_TASKS) null
                else "ERROR:caller not allowed for $method"
            MPV -> when {
                method != METHOD_RUN_TASK -> "ERROR:caller not allowed for $method"
                task?.trim() != MPV_TASK -> "ERROR:not_allowed"
                !project.isNullOrBlank() && project.trim() != MPV_PROJECT -> "ERROR:not_allowed"
                else -> null
            }
            // An app with a scroll bar grip: the two calls about it, never the data or a task.
            KIJI -> if (method == METHOD_EDGE_GAP || method == METHOD_EDGE_SWIPE) null
                else "ERROR:caller not allowed for $method"
            else -> null
        }

    /**
     * Where those hashes come from, so the next person can re-derive them rather than trust them.
     *
     * ```
     * apksigner verify --print-certs <the app's signed release APK> | grep 'SHA-256 digest'
     * ```
     *
     * Every app in the family has **its own keystore** — 42 of them under `~/.android-keystores/` —
     * so there is no shared signing key to compare against and each caller must be pinned by name.
     * That is also why a `protectionLevel="signature"` permission was never an option here.
     *
     * **If a caller's key is ever rotated, its APK stops being able to call and the fix is here.**
     * That is the intended failure: a signing key changing without anyone noticing is exactly what
     * a pin exists to catch.
     */
    // Documentation, not code — detekt's UnusedPrivateProperty flags it, and three repos whose
    // detekt runs at maxIssues 0 had to patch this file to build. The suppression lives here so a
    // verbatim copy lints clean everywhere. Inlining it into the KDoc above is equally fine.
    @Suppress("UnusedPrivateProperty")
    private const val HOW_TO_DERIVE_PINS = "apksigner verify --print-certs <apk>"

    /**
     * Why the check answers a STRING and not a boolean.
     *
     * A refusal that says only "no" is a refusal nobody can debug from the other side of an IPC
     * boundary. Each of these is a different mistake with a different fix, and the caller shows
     * them to 白い熊 verbatim.
     */
    sealed interface Verdict {
        object Allowed : Verdict
        data class Refused(val why: String) : Verdict
    }

    // Six returns, which trips detekt's ReturnCount (limit 4) in any repo running at maxIssues 0 —
    // the second lint hit in this family file after UnusedPrivateProperty. Suppressed here so a
    // verbatim copy lints clean everywhere rather than each port patching it. Collapsing the guards
    // into one expression would be the wrong fix: each `return` is a distinct refusal with its own
    // ERROR: line, and merging them costs the caller the reason. (shiroikuma-kabukahyoji.)
    fun verify(context: Context, declared: String?): Verdict = verify(context, declared, Binder.getCallingUid())

    /**
     * The same check against a uid the system vouched for some other way than an incoming binder
     * call. A broadcast receiver has no calling uid below API 34 — [Binder.getCallingUid] there is
     * this app's own — so [SisterTaskReceiver] takes it from a `PendingIntent` the caller created,
     * whose creator the system records and the caller cannot forge.
     */
    @Suppress("ReturnCount")
    fun verify(context: Context, declared: String?, uid: Int): Verdict {
        val name = declared?.takeIf { it.isNotEmpty() }
            ?: return Verdict.Refused("ERROR:caller unknown")
        val pin = CALLERS[name] ?: return Verdict.Refused("ERROR:caller not permitted: $name")

        // The kernel's answer, not the caller's. A package may declare an attribution it does not
        // own; the uid cannot be borrowed.
        val real = runCatching {
            context.packageManager.getPackagesForUid(uid)
        }.getOrNull().orEmpty()
        if (name !in real) return Verdict.Refused("ERROR:caller uid mismatch: $name")

        val signature = signingSha256(context, name)
            ?: return Verdict.Refused("ERROR:caller signature unreadable: $name")
        // Constant-time, like the token compare it replaces — the value is a public hash, but the
        // habit is worth keeping and costs nothing.
        if (!MessageDigest.isEqual(signature.toByteArray(), pin.toByteArray())) {
            return Verdict.Refused("ERROR:caller signature mismatch: $name")
        }
        return Verdict.Allowed
    }

    /**
     * The SHA-256 of the caller's current signing certificate, lower-case hex.
     *
     * `signingInfo` rather than the deprecated `signatures`: a rotated key reports its whole history
     * and we want the certificate actually in force. An app with more than one current signer is
     * refused by returning null — our apps have exactly one, and "several signers, one of which
     * matches" is not a question this needs to answer.
     */
    private fun signingSha256(context: Context, pkg: String): String? = runCatching {
        val pm = context.packageManager
        // `signingInfo` and GET_SIGNING_CERTIFICATES are API 28, and this app's minSdk is 26. On a
        // 26–27 device the flag is accepted and `signingInfo` comes back null, so WITHOUT this
        // branch the door would refuse every caller — a total failure that never appears on 白い熊's
        // phone (API 31) and would only surface on an older one. The deprecated array is the
        // correct answer there, not a compromise: before key rotation existed, `signatures` WAS the
        // signing certificate.
        val certs: Array<out android.content.pm.Signature>? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES)
                    .signingInfo?.apkContentsSigners
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES).signatures
            }
        // Exactly one signer, or we decline to guess. "Several signers, one of which matches" is a
        // question about key rotation that nothing in this family needs to answer — every app here
        // has one key and has never rotated it.
        val only = certs?.singleOrNull() ?: return null
        MessageDigest.getInstance("SHA-256").digest(only.toByteArray())
            .joinToString("") { "%02x".format(it) }
    }.getOrNull()
}
