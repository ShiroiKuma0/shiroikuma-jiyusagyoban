package com.sysadmindoc.ruledeck.core.inbox

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.StrictMode
import com.sysadmindoc.ruledeck.core.logging.AppLogger
import java.io.File

/** The Android half of the calls: where the answer is written, and how a call and a recording are sent. */
object InboxEmacs {
    /** What Emacs broadcasts when a call is done and the section is written. */
    const val RESULT_ACTION = "shiroikuma.emacs.action.INBOX_RESULT"
    /**
     * What Emacs broadcasts when a memo was filed or its text changed — by the player's “Save”, or by
     * the first transcription. It is sent after the file is saved, so a list asked for then is right.
     */
    const val MEMO_ACTION = "shiroikuma.emacs.action.VOICE_MEMO_RESULT"
    const val EXTRA_ID = "id"
    const val EXTRA_STATUS = "status"
    const val EXTRA_CODE = "code"
    const val EXTRA_REASON = "reason"

    private const val EMACS = "shiroikuma.emacs"
    private const val EMACS_OPEN = "org.gnu.emacs.EmacsOpenActivity"
    private const val MPV = "shiroikuma.mpvkakucho"
    private const val MPV_PLAYER = "app.marlboroadvance.mpvex.ui.player.PlayerActivity"

    /**
     * Where Emacs writes the section: this app's media directory, which all-files access reaches
     * (it does not reach `Android/data`). Made here, before the first call. Never a “.log”.
     */
    fun outFile(context: Context): File? {
        val media = context.externalMediaDirs.firstOrNull { it != null } ?: return null
        val dir = File(media, "emacs")
        dir.mkdirs()
        return File(dir, "inbox.json")
    }

    /**
     * Send one call. Emacs is started for it when it is not running, stays in the background and
     * shows nothing. False when Emacs is not there to take it.
     */
    fun send(context: Context, address: String, token: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(address))
            .setComponent(ComponentName(EMACS, EMACS_OPEN))
            .putExtra("shiroikuma.emacs.extra.BACKGROUND", true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_NO_ANIMATION)
        if (token.isNotBlank()) intent.putExtra("token", token.trim())
        context.applicationContext.startActivity(intent)
        true
    }.getOrDefault(false)

    /**
     * Play a memo's recording in 白い熊 MPV 拡張, exactly as the play link in Emacs does: its
     * “Save” then hands a corrected text to the task that files it.
     *
     * The address stays `file://`: the player takes the recording's path from it, and that path is
     * what names the entry when the text comes back — a `content://` address would play and lose it.
     * Android refuses such an address from an app (FileUriExposedException; Emacs starts the player
     * through `am`, where nothing checks), so the check is lifted for this one start, which goes to
     * one named activity, and put back at once. Both apps read shared storage by themselves.
     */
    fun play(context: Context, path: String): Boolean = runCatching {
        val intent = Intent(Intent.ACTION_VIEW)
            .setComponent(ComponentName(MPV, MPV_PLAYER))
            .setDataAndType(Uri.parse("file://" + Uri.encode(path, "/")), "audio/x-wav")
            .putExtra("shiroikuma.mpvkakucho.extra.TRANSCRIPT_REPLY", true)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val policy = StrictMode.getVmPolicy()
        StrictMode.setVmPolicy(StrictMode.VmPolicy.LAX)
        try {
            context.startActivity(intent)
        } finally {
            StrictMode.setVmPolicy(policy)
        }
        true
    }.onFailure { AppLogger.error("Inbox", "the player did not start: $path", it) }.getOrDefault(false)
}
