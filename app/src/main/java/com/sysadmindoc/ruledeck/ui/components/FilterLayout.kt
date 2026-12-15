package com.sysadmindoc.ruledeck.ui.components

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * The order of a filter head's groups and chips, and its pins — per screen, kept in the UI
 * settings (`ThemePrefs.filterLayout`) so that it travels in the UI page's export, and wiped by
 * Maintenance → “Reset filter order” (black-yellow skill, “Filters”, “Dragging”).
 *
 * Stored as JSON: `{"<screen>": {"g": [group keys], "i": {"<group>": [item keys]}, "p": [pinned item keys]}}`.
 * Keys that no longer exist are ignored, new ones follow in their built-in order, so a stored
 * layout never hides a filter that was added later. Fixed: an item marked fixed (“All”) stays
 * first in its group, and the group [LAST_GROUP] (“Sort by”) stays last.
 */
object FilterLayout {

    /** The key of the group that always stays last. */
    const val LAST_GROUP = "sort"

    data class Screen(
        val groups: List<String> = emptyList(),
        val items: Map<String, List<String>> = emptyMap(),
        val pins: List<String> = emptyList(),
    )

    fun read(encoded: String, screen: String): Screen = runCatching {
        if (encoded.isBlank()) return Screen()
        val o = Json.parseToJsonElement(encoded).jsonObject[screen]?.jsonObject ?: return Screen()
        fun list(e: JsonElement?) = (e as? JsonArray)?.map { it.jsonPrimitive.content }.orEmpty()
        val items = (o["i"] as? JsonObject)?.mapValues { (_, v) -> list(v) }.orEmpty()
        Screen(list(o["g"]), items, list(o["p"]))
    }.getOrDefault(Screen())

    fun write(encoded: String, screen: String, layout: Screen): String {
        val root = runCatching { Json.parseToJsonElement(encoded).jsonObject }.getOrDefault(JsonObject(emptyMap()))
        fun arr(l: List<String>) = JsonArray(l.map { JsonPrimitive(it) })
        val o = JsonObject(
            mapOf(
                "g" to arr(layout.groups),
                "i" to JsonObject(layout.items.mapValues { (_, v) -> arr(v) }),
                "p" to arr(layout.pins),
            ),
        )
        return JsonObject(root + (screen to o)).toString()
    }

    /** [keys] in the stored [order]: known ones first as stored, the rest in their own order. */
    fun <T> arrange(items: List<T>, order: List<String>, key: (T) -> String, fixedFirst: (T) -> Boolean = { false }, fixedLast: (T) -> Boolean = { false }): List<T> {
        val byKey = items.associateBy(key)
        val head = items.filter(fixedFirst)
        val tail = items.filter(fixedLast)
        val free = items.filter { !fixedFirst(it) && !fixedLast(it) }
        val stored = order.mapNotNull { byKey[it] }.filter { it in free }.distinct()
        return head + stored + free.filter { it !in stored } + tail
    }

    /** [list] with [key] moved to [index] (counted in the list without it). */
    fun moved(list: List<String>, key: String, index: Int): List<String> {
        val rest = list.filter { it != key }
        val at = index.coerceIn(0, rest.size)
        return rest.subList(0, at) + key + rest.subList(at, rest.size)
    }
}
