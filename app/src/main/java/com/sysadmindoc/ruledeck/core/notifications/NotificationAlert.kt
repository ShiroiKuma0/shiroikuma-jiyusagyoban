package com.sysadmindoc.ruledeck.core.notifications

/** What the system says about one arriving notification, as far as its sound is concerned. */
data class AlertFacts(
    /** The channel's importance as the ranking reports it (`NotificationManager.IMPORTANCE_*`). */
    val importance: Int,
    /** The channel has a sound set. */
    val channelSound: Boolean,
    /** The channel vibrates. */
    val channelVibrates: Boolean,
    /** The notification passes the current do-not-disturb filter. */
    val passesDoNotDisturb: Boolean,
    /** It replaces a notification of the same key that is still in the panel. */
    val isUpdate: Boolean,
    /** `FLAG_ONLY_ALERT_ONCE` — an update of it stays silent. */
    val onlyAlertOnce: Boolean,
    /** Its group hands the alert to another member (a child under `GROUP_ALERT_SUMMARY`, …). */
    val mutedByGroup: Boolean,
    /** `AudioManager.RINGER_MODE_*`: 0 silent, 1 vibrate, 2 normal. */
    val ringerMode: Int,
)

object NotificationAlert {
    const val IMPORTANCE_DEFAULT = 3
    const val RINGER_SILENT = 0
    const val RINGER_VIBRATE = 1

    /**
     * Whether a notification was ALLOWED to make itself heard — by sound, or by vibration when the
     * phone is on vibrate. This is what the system's rules say, not a measurement of the speaker: a
     * channel whose sound file is silence still counts as sounded.
     */
    fun alerted(f: AlertFacts): Boolean {
        if (f.importance < IMPORTANCE_DEFAULT) return false
        if (!f.passesDoNotDisturb) return false
        if (f.mutedByGroup) return false
        if (f.isUpdate && f.onlyAlertOnce) return false
        return when (f.ringerMode) {
            RINGER_SILENT -> false
            RINGER_VIBRATE -> f.channelVibrates
            else -> f.channelSound || f.channelVibrates
        }
    }

    /**
     * A notification arrives whose key is already in the panel. Quietly, it is the same
     * notification going on — a progress step, a counter, an edit — and its row is brought up to
     * date. When it alerts again it is a new arrival: 白い熊 heard something, and the history must
     * show a line for it.
     */
    fun isNewArrival(alreadyInPanel: Boolean, sounded: Boolean): Boolean = !alreadyInPanel || sounded

    /**
     * The moment before which an entry is too old to keep: [days] whole days before [nowMs]. An
     * entry that arrived exactly then is kept. Fewer than one day is taken as one — the history is
     * never emptied by a wrong setting.
     */
    fun pruneBefore(nowMs: Long, days: Int): Long = nowMs - days.coerceAtLeast(1) * 24L * 60 * 60 * 1000
}
