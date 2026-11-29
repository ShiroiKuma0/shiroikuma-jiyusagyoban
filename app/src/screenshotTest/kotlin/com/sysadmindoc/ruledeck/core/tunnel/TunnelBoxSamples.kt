package com.sysadmindoc.ruledeck.core.tunnel

/** The tunnel's boxed texts with fixed values, for the dialog previews (the texts are internal to their package). */
object TunnelBoxSamples {
    const val NOON = 1_795_953_600_000L

    fun masterUp(): String = TunnelBox.status(
        wanted = true, link = SshTunnel.Link.UP, sinceMs = NOON - 4_000L, untilMs = 0L,
        to = "sktunnel@10.9.0.2:22",
        ports = listOf(Triple("ssh", "127.0.0.1:8022", true), Triple("adb", "127.0.0.1:5555", false)),
    )

    fun slaveUp(): String = TunnelBox.status(
        wanted = true, link = SshTunnel.Link.UP, sinceMs = NOON - 2_000L, untilMs = NOON + 1_800_000L,
        to = "sktunnel@10.9.0.2:22",
        ports = listOf(Triple("ssh", "127.0.0.1:8022", true)),
    )

    fun sessions(): String = TunnelBox.sessions("12:01:40  ssh  …\n12:00:31  ssh  48 s")
}
