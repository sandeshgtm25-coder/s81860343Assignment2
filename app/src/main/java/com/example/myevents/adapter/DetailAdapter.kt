package com.example.myevents.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myevents.databinding.ItemDetailBinding
import com.example.myevents.utils.toDisplayLabel

/**
 * Renders every property (including "description") of a single entity as a
 * Material Card row on the Details screen.
 */
class DetailAdapter(
    private val entries: List<Map.Entry<String, String>>
) : RecyclerView.Adapter<DetailAdapter.DetailViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DetailViewHolder {
        val binding = ItemDetailBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DetailViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DetailViewHolder, position: Int) {
        holder.bind(entries[position])
    }

    override fun getItemCount(): Int = entries.size

    class DetailViewHolder(private val binding: ItemDetailBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(entry: Map.Entry<String, String>) {
            binding.tvDetailLabel.text = entry.key.toDisplayLabel()
            binding.tvDetailValue.text = entry.value.ifBlank { "—" }
        }
    }
}
