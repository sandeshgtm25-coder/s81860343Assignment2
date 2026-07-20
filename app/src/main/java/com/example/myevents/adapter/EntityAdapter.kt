package com.example.myevents.adapter

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.graphics.ColorUtils
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.example.myevents.R
import com.example.myevents.databinding.ItemEntityBinding
import com.example.myevents.model.EntityItem
import com.example.myevents.utils.EventImageResolver
import com.example.myevents.utils.toDisplayLabel

/**
 * RecyclerView.ListAdapter backed by DiffUtil so list updates are animated
 * and only changed rows are rebound. Each card shows a photo, the entity's
 * title overlaid on it, and every other property (except "description") as
 * compact metadata chips.
 */
class EntityAdapter(
    private val onItemClick: (EntityItem) -> Unit
) : ListAdapter<EntityItem, EntityAdapter.EntityViewHolder>(DiffCallback) {

    private val accentColors = intArrayOf(
        R.color.accent_music,
        R.color.accent_food,
        R.color.accent_arts,
        R.color.accent_sports
    )

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EntityViewHolder {
        val binding = ItemEntityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EntityViewHolder(binding, onItemClick)
    }

    override fun onBindViewHolder(holder: EntityViewHolder, position: Int) {
        val colorRes = accentColors[position % accentColors.size]
        val imageRes = EventImageResolver.imageForPosition(holder.itemView.context, position)
        holder.bind(getItem(position), position + 1, colorRes, imageRes)
    }

    class EntityViewHolder(
        private val binding: ItemEntityBinding,
        private val onItemClick: (EntityItem) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: EntityItem, displayIndex: Int, accentColorRes: Int, imageRes: Int) {
            val context = binding.root.context
            val titleKey = item.titleKey()

            val networkImageUrl = item.imageUrl
            if (networkImageUrl != null) {
                binding.imgEntity.load(networkImageUrl) {
                    crossfade(true)
                    placeholder(R.drawable.event_placeholder)
                    error(R.drawable.event_placeholder)
                }
            } else {
                binding.imgEntity.setImageResource(imageRes)
            }
            binding.tvEntityTitle.text = item.displayTitle()
            binding.tvIndexBadge.text = "%02d".format(displayIndex)

            val accentColor = ContextCompat.getColor(context, accentColorRes)
            binding.tvIndexBadge.backgroundTintList =
                ColorStateList.valueOf(ColorUtils.setAlphaComponent(accentColor, 230))

            bindMetaChips(item, titleKey)

            binding.root.setOnClickListener { onItemClick(item) }
        }

        private fun bindMetaChips(item: EntityItem, titleKey: String?) {
            val chipGroup = binding.chipGroupMeta
            chipGroup.removeAllViews()

            val metaEntries = item.summaryEntries().filterNot { it.key.equals(titleKey, ignoreCase = true) }
            val visible = metaEntries.take(MAX_VISIBLE_CHIPS)
            val overflow = metaEntries.size - visible.size

            visible.forEach { entry ->
                chipGroup.addView(inflateChip(chipGroup).apply {
                    text = "${entry.key.toDisplayLabel()}: ${entry.value}"
                })
            }
            if (overflow > 0) {
                chipGroup.addView(inflateChip(chipGroup).apply {
                    text = "+$overflow more"
                })
            }
        }

        private fun inflateChip(parent: ChipGroup): Chip {
            return LayoutInflater.from(parent.context)
                .inflate(R.layout.item_chip_meta, parent, false) as Chip
        }
    }

    private companion object {
        const val MAX_VISIBLE_CHIPS = 3
    }

    private object DiffCallback : DiffUtil.ItemCallback<EntityItem>() {
        override fun areItemsTheSame(oldItem: EntityItem, newItem: EntityItem): Boolean =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: EntityItem, newItem: EntityItem): Boolean =
            oldItem == newItem
    }
}
