package com.sysadmindoc.ruledeck.core.tunnel

/**
 * How long to wait before the next dial. Decided by what happened to the last one, not by how long
 * it ran — the rules the Termux script `sshd.sh` arrived at on 2026-11-25, taken over as they were:
 *
 * - the PC had accepted the forwards, however briefly: a genuine drop — redial after 2 s;
 * - the PC accepted the login but refused the forwards: the dead session before still holds the
 *   ports and lets go within seconds — every second, eight times;
 * - Android cut the dial off while the VPN was still settling: the same;
 * - it never came up: every 5 s for the first 2 minutes since the tunnel was last up (or since the
 *   start), then every 15 s up to 10 minutes, then every 60 s, so that a phone that is offline for
 *   hours does not wake its radio every few seconds.
 */
internal object TunnelRedial {
    const val QUICK_TRIES = 8

    enum class End { DROPPED, FORWARD_REFUSED, ABORTED, UNREACHABLE }

    fun classify(wasUp: Boolean, message: String): End = when {
        wasUp -> End.DROPPED
        message.contains("remote port forwarding failed", ignoreCase = true) -> End.FORWARD_REFUSED
        message.contains("Software caused connection abort", ignoreCase = true) -> End.ABORTED
        else -> End.UNREACHABLE
    }

    /**
     * @param quickTries how many FORWARD_REFUSED / ABORTED ends came in a row before this one
     * @param sinceUpMs  time since the tunnel was last up, or since the supervisor started
     */
    fun pauseMs(end: End, quickTries: Int, sinceUpMs: Long): Long = when {
        end == End.DROPPED -> 2_000
        (end == End.FORWARD_REFUSED || end == End.ABORTED) && quickTries < QUICK_TRIES -> 1_000
        sinceUpMs < 120_000 -> 5_000
        sinceUpMs < 600_000 -> 15_000
        else -> 60_000
    }

    fun describe(end: End): String = when (end) {
        End.DROPPED -> "dropped"
        End.FORWARD_REFUSED -> "the PC refused the forwards (the session before still holds the ports)"
        End.ABORTED -> "cut off while the network was settling"
        End.UNREACHABLE -> "unreachable"
    }
}
