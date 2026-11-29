package com.sysadmindoc.ruledeck.core.tunnel

import com.sysadmindoc.ruledeck.core.actions.truthy
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// The task-side of [SshTunnel]: the reverse tunnel to the PC that this app holds itself.
// Each action stores one text in a variable, so that a task can show it or match on it.

private fun store(ctx: ActionContext, args: Map<String, String>, default: String, value: String) {
    ctx.variables.set(args["var"]?.trim()?.takeIf { it.isNotEmpty() } ?: default, value)
}

/**
 * `Open SSH Tunnel` — log in to the PC and have it listen on ports that lead back to this phone.
 *
 * Args: "host", "port" (default 22), "user", "host_key" (the PC's host key, pinned — lines
 * `ssh-ed25519 AAAA…`), "forwards" (one per line: `name pc-address:port phone-address:port`),
 * "minutes" (blank or 0 = no end: the tunnel stays until it is closed), "this_boot" (true = not
 * opened again after a reboot), "var" (default `tunnel`).
 *
 * The wish is stored: the app opens the tunnel again by itself whenever its process starts, until
 * `Close SSH Tunnel` runs — or, with "minutes", until that time is over, when the app closes the
 * tunnel itself. Running it again with the same settings changes nothing but the end.
 */
class TunnelOpenAction : Action {
    override val id = "ssh.tunnel.open"
    override val category = ActionCategory.NET

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val host = args["host"]?.trim().orEmpty()
        val user = args["user"]?.trim().orEmpty()
        val hostKey = args["host_key"]?.trim().orEmpty()
        if (host.isEmpty()) return ActionResult.Failure("missing host")
        if (user.isEmpty()) return ActionResult.Failure("missing user")
        if (hostKey.lines().none { it.trim().split(Regex("\\s+")).size >= 2 }) {
            return ActionResult.Failure("missing host key — the PC's key is pinned, as “ssh-ed25519 AAAA…”")
        }
        val port = args["port"]?.trim()?.ifEmpty { null }?.let { it.toIntOrNull()?.takeIf { p -> p in 1..65535 } ?: return ActionResult.Failure("port is not a port number") } ?: 22
        val forwards = TunnelForward.parseAll(args["forwards"].orEmpty())
            ?: return ActionResult.Failure("forwards: one per line, “name pc-address:port phone-address:port”")
        val minutes = args["minutes"]?.trim().orEmpty().let { raw ->
            if (raw.isEmpty()) 0 else raw.toIntOrNull()?.takeIf { it in 0..SshTunnel.MAX_LIMIT_MINUTES }
                ?: return ActionResult.Failure("minutes: a whole number from 0 (no end) to ${SshTunnel.MAX_LIMIT_MINUTES}")
        }
        val until = if (minutes > 0) System.currentTimeMillis() + minutes * 60_000L else 0L
        val said = withContext(Dispatchers.IO) {
            SshTunnel.open(ctx.app, TunnelConfig(host, port, user, hostKey, forwards), until, truthy(args["this_boot"]))
        }
        store(ctx, args, "tunnel", said)
        ctx.logger("Open SSH Tunnel: $said")
        return ActionResult.Success
    }
}

/** `Close SSH Tunnel` — the kill switch: closes the tunnel, and it stays closed until it is opened again. Args: "var". */
class TunnelCloseAction : Action {
    override val id = "ssh.tunnel.close"
    override val category = ActionCategory.NET

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val said = withContext(Dispatchers.IO) { SshTunnel.close(ctx.app) }
        store(ctx, args, "tunnel", said)
        ctx.logger("Close SSH Tunnel: $said")
        return ActionResult.Success
    }
}

/** `Redial SSH Tunnel` — dial again at once, after a change of network. A tunnel that is up is left alone. Args: "var". */
class TunnelKickAction : Action {
    override val id = "ssh.tunnel.kick"
    override val category = ActionCategory.NET

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        store(ctx, args, "tunnel", SshTunnel.kick())
        return ActionResult.Success
    }
}

/**
 * `SSH Tunnel Status` — the state as lines: `wanted:`, `tunnel:` (up / dialling / down), `since:`,
 * `to:`, and `local <name>:` (up / down) for every forward's port on this phone.
 * Args: "probe" (default true), "trace_lines" (default 0), "format" (`box` = formatted text in
 * titled boxes for a dialog, in the phone's language — for reading, not for matching), "var"
 * (default `tunnel`).
 */
class TunnelStatusAction : Action {
    override val id = "ssh.tunnel.status"
    override val category = ActionCategory.NET

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val probe = args["probe"]?.trim().isNullOrEmpty() || truthy(args["probe"])
        val lines = args["trace_lines"]?.trim()?.toIntOrNull()?.coerceIn(0, 200) ?: 0
        val box = args["format"]?.trim().equals("box", ignoreCase = true)
        store(ctx, args, "tunnel", withContext(Dispatchers.IO) { SshTunnel.status(ctx.app, probe, lines, box) })
        return ActionResult.Success
    }
}

/**
 * `SSH Tunnel Key` — this phone's public key, as a line for the PC's `authorized_keys`. The key is
 * made on first use; its private half never leaves the app.
 * Args: "comment" (default `jiyusagyoban-tunnel`), "var" (default `tunnel_key`), "fingerprint_var".
 */
class TunnelKeyAction : Action {
    override val id = "ssh.tunnel.key"
    override val category = ActionCategory.NET

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val comment = args["comment"]?.trim()?.replace(Regex("\\s+"), "-")?.ifEmpty { null } ?: "jiyusagyoban-tunnel"
        val (line, print) = withContext(Dispatchers.IO) {
            SshTunnel.publicKeyLine(ctx.app, comment) to SshTunnel.fingerprint(ctx.app)
        }
        store(ctx, args, "tunnel_key", line)
        args["fingerprint_var"]?.trim()?.takeIf { it.isNotEmpty() }?.let { ctx.variables.set(it, print) }
        return ActionResult.Success
    }
}

/**
 * `SSH Tunnel Sessions` — what came through the tunnel, from the session notes.
 *
 * Args: "mode" — `list` (default): one line per session, newest first, with how long it lasted;
 * `watch`: `LAST=` the time of the last note, `N=` the sessions opened after "since" (epoch
 * seconds) and inside the hours "from"–"to" (`HH:mm`), then those sessions. "limit", "var"
 * (default `tunnel_sessions`). In `list`: "since_open" (true = only what came through since the
 * tunnel was last opened, the tunnel's own lines left out — also right after it was closed) and
 * "format" (`box` = one titled box for a dialog).
 */
class TunnelSessionsAction : Action {
    override val id = "ssh.tunnel.sessions"
    override val category = ActionCategory.NET

    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val notes = SshTunnel.notes(ctx.app)
        val limit = args["limit"]?.trim()?.toIntOrNull()?.coerceIn(1, 500)
        val text = withContext(Dispatchers.IO) {
            if (args["mode"]?.trim().equals("watch", ignoreCase = true)) {
                notes.watch(
                    sinceEpoch = args["since"]?.trim()?.toLongOrNull() ?: 0L,
                    from = args["from"]?.trim().orEmpty(), to = args["to"]?.trim().orEmpty(),
                    limit = limit ?: 12,
                )
            } else {
                val rows = if (truthy(args["since_open"])) {
                    notes.list(limit ?: 40, sinceEpoch = SshTunnel.openedAtMs(ctx.app) / 1000, sessionsOnly = true)
                } else {
                    notes.list(limit ?: 40)
                }
                if (args["format"]?.trim().equals("box", ignoreCase = true)) TunnelBox.sessions(rows) else rows
            }
        }
        store(ctx, args, "tunnel_sessions", text)
        return ActionResult.Success
    }
}
