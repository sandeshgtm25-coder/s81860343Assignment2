package com.example.myevents.utils

import android.content.Context
import com.example.myevents.R
import com.example.myevents.model.EntityItem

/**
 * Resolves the decorative photo shown for each dashboard entity.
 *
 * Drop files named event_1.jpg .. event_8.jpg into res/drawable and they are
 * picked up automatically (looked up by name via [Context.getResources] so no
 * code change is needed). Falls back to a single gradient placeholder when
 * none are present. The same entity always maps to the same photo — on the
 * Dashboard and on its Details screen — by keying off the numeric suffix of
 * [EntityItem.id] (see DashboardRepositoryImpl, which mints ids as "entity_0",
 * "entity_1", ...).
 */
object EventImageResolver {

    private const val MAX_EVENT_IMAGES = 8

    private var cached: List<Int>? = null

    private fun resolve(context: Context): List<Int> {
        cached?.let { return it }
        val found = (1..MAX_EVENT_IMAGES).mapNotNull { index ->
            context.resources
                .getIdentifier("event_$index", "drawable", context.packageName)
                .takeIf { it != 0 }
        }
        return found.ifEmpty { listOf(R.drawable.event_placeholder) }.also { cached = it }
    }

    /** Image for a card at [position] in the currently displayed list. */
    fun imageForPosition(context: Context, position: Int): Int {
        val images = resolve(context)
        return images[position % images.size]
    }

    /** Same photo the entity was shown with on the Dashboard, resolved from its stable id. */
    fun imageForEntity(context: Context, entity: EntityItem): Int {
        val images = resolve(context)
        val index = entity.id.substringAfterLast('_').toIntOrNull() ?: 0
        return images[index % images.size]
    }
}
