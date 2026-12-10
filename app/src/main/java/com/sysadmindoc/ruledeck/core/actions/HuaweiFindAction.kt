package com.sysadmindoc.ruledeck.core.actions

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import com.sysadmindoc.ruledeck.core.connection.ConnectionBridge
import com.sysadmindoc.ruledeck.core.engine.Action
import com.sysadmindoc.ruledeck.core.engine.ActionCategory
import com.sysadmindoc.ruledeck.core.engine.ActionContext
import com.sysadmindoc.ruledeck.core.engine.ActionResult
import kotlinx.coroutines.delay

/**
 * `Find Huawei watches` — the Huawei watches and bands near this phone, each with the Bluetooth
 * address that `huawei.pair` needs.
 *
 * It exists for the day a NEW watch is set up (白い熊, 2026-12-10: a second Watch D3 on another
 * phone). Until then the address was something one had to already know — the pairing task carried
 * the first watch's as a literal, and Android's own Bluetooth page shows names, never addresses.
 *
 * **Only a watch on its pairing screen is found** — a new one, or one released through its own
 * Settings → Disconnect. A watch that belongs to a phone does not announce itself. Watches already
 * paired with THIS phone are listed too, from the system's list, so the task has something to show
 * when it is run on a phone whose watch is working.
 *
 * **The address offered is the Classic one.** A Watch D3 has two: Classic (BR/EDR), on which it
 * pairs, and a BLE one that refuses the pairing (measured 2026-10-17). A device the search reports
 * as BLE-only is therefore left out rather than offered as a trap.
 *
 * Writes one line per device to [store]: `address⇥name⇥paired` (paired = 1 or 0), and the number of
 * lines to `<store>_count`.
 */
class HuaweiFindAction : Action {
    override val id = "huawei.find"
    override val category = ActionCategory.SYSTEM

    @SuppressLint("MissingPermission")
    override suspend fun run(ctx: ActionContext, args: Map<String, String>): ActionResult {
        val store = args["store"]?.trim()?.removePrefix("%")?.ifEmpty { null } ?: "HUAWEI_Found"
        val seconds = (args["seconds"]?.trim()?.toIntOrNull() ?: 12).coerceIn(4, 30)
        val adapter = ctx.app.getSystemService(BluetoothManager::class.java)?.adapter
            ?: return fail(ctx, store, "no Bluetooth adapter")
        if (!runCatching { adapter.isEnabled }.getOrDefault(false)) return fail(ctx, store, "Bluetooth is off")

        val started = ConnectionBridge.startSearch(ctx.app)
        if (started) {
            // The search ends by itself after about twelve seconds; stop waiting as soon as it has.
            var waited = 0
            while (waited < seconds * 1000 && ConnectionBridge.searching) { delay(250); waited += 250 }
        }
        val devices = LinkedHashMap<String, Pair<String, Boolean>>()
        ConnectionBridge.foundDevices().forEach { d ->
            if (looksHuawei(d.name) && !isBleOnly(ctx.app, d.address)) devices[d.address.uppercase()] = d.name to d.paired
        }
        ConnectionBridge.stopSearch(ctx.app)
        runCatching { adapter.bondedDevices.orEmpty() }.getOrDefault(emptySet()).forEach { d ->
            val name = runCatching { d.name }.getOrNull().orEmpty()
            if (looksHuawei(name)) devices[d.address.uppercase()] = name to true
        }

        val lines = devices.entries.joinToString("\n") { (address, d) ->
            listOf(address, d.first.replace('\t', ' ').replace('\n', ' '), if (d.second) "1" else "0").joinToString("\t")
        }
        ctx.variables.set(store, lines)
        ctx.variables.set("${store}_count", devices.size.toString())
        ctx.logger("Huawei find: ${devices.size} device(s)" + if (started) "" else " — the search could not be started; paired ones only")
        return ActionResult.Success
    }

    private fun looksHuawei(name: String): Boolean =
        name.contains("HUAWEI WATCH", ignoreCase = true) || name.contains("HUAWEI Band", ignoreCase = true)

    @SuppressLint("MissingPermission")
    private fun isBleOnly(context: Context, address: String): Boolean = runCatching {
        context.getSystemService(BluetoothManager::class.java)?.adapter
            ?.getRemoteDevice(address)?.type == BluetoothDevice.DEVICE_TYPE_LE
    }.getOrDefault(false)

    private fun fail(ctx: ActionContext, store: String, why: String): ActionResult {
        ctx.variables.set(store, "")
        ctx.variables.set("${store}_count", "0")
        return ActionResult.Failure(why)
    }
}
