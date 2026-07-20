package com.example.myevents.model

import java.io.Serializable

/**
 * Response body returned by GET /dashboard/{keypass}.
 *
 * The NIT3213 API returns a dynamic set of entities whose property names
 * depend on the topic assigned to the logged in keypass (e.g. "events",
 * "movies", "restaurants"). Because the property names are not fixed, each
 * entity is parsed into a generic key/value map rather than a rigid class.
 */
data class DashboardResponse(
    val entities: List<Map<String, Any?>> = emptyList(),
    val entityTotal: Int = 0
)

/**
 * A single dashboard entity represented as an ordered map of its raw
 * property names to string values. Using LinkedHashMap preserves the order
 * returned by the API so the UI can render fields consistently.
 *
 * [id] is a stable identifier used purely for DiffUtil comparisons.
 */
data class EntityItem(
    val id: String,
    val values: LinkedHashMap<String, String>
) : Serializable {

    /** The description property, if present, used only on the Details screen. */
    val description: String
        get() = values.entries.firstOrNull { it.key.equals("description", ignoreCase = true) }?.value.orEmpty()

    /** The imageUrl property, if present — a photo to load for this entity instead of a local placeholder. */
    val imageUrl: String?
        get() = values.entries.firstOrNull { it.key.equals("imageUrl", ignoreCase = true) }
            ?.value
            ?.takeIf { it.isNotBlank() }

    /** All properties except "description" and "imageUrl" (media, not display text), for the Dashboard list item. */
    fun summaryEntries(): List<Map.Entry<String, String>> =
        values.entries.filterNot { NON_TEXT_KEYS.contains(it.key.lowercase()) }

    /** All properties except "imageUrl", including "description", used on the Details screen. */
    fun allEntries(): List<Map.Entry<String, String>> =
        values.entries.filterNot { it.key.equals("imageUrl", ignoreCase = true) }

    /** Best-effort display title for the item, falling back to the first available value. */
    fun displayTitle(): String {
        val match = titleEntry()
        return match?.value ?: summaryEntries().firstOrNull()?.value ?: "Item"
    }

    /** The key backing [displayTitle], so callers can exclude it from a "remaining fields" list. */
    fun titleKey(): String? = titleEntry()?.key ?: summaryEntries().firstOrNull()?.key

    private fun titleEntry(): Map.Entry<String, String>? {
        val preferredKeys = listOf("name", "title", "eventName")
        for (key in preferredKeys) {
            values.entries.firstOrNull { it.key.equals(key, ignoreCase = true) }?.let { return it }
        }
        return null
    }

    companion object {
        private const val serialVersionUID = 1L
        private val NON_TEXT_KEYS = setOf("description", "imageurl")
    }
}

/** Converts the raw API/JSON entity maps into [EntityItem]s, shared by the live and bundled-asset data paths. */
fun DashboardResponse.toEntityItems(): List<EntityItem> =
    entities.mapIndexed { index, raw ->
        val converted = linkedMapOf<String, String>()
        raw.forEach { (key, value) ->
            // Gson parses JSON numbers as Double; render whole values
            // as plain integers instead of scientific notation (1.452E9).
            converted[key] = when {
                value is Double && value % 1.0 == 0.0 -> value.toLong().toString()
                else -> value?.toString().orEmpty()
            }
        }
        EntityItem(id = "entity_$index", values = converted)
    }
