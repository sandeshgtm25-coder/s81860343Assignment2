package com.example.myevents.ui.details

import android.os.Build
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.core.content.ContextCompat
import coil.load
import com.example.myevents.R
import com.example.myevents.adapter.DetailAdapter
import com.example.myevents.databinding.ActivityDetailsBinding
import com.example.myevents.model.EntityItem
import com.example.myevents.utils.Constants
import com.example.myevents.utils.EventImageResolver
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val entity = extractEntity()
        bindHero(entity)
        bindDescription(entity)
        bindFieldList(entity)
    }

    private fun bindHero(entity: EntityItem?) {
        val networkImageUrl = entity?.imageUrl
        if (networkImageUrl != null) {
            binding.imgHero.load(networkImageUrl) {
                crossfade(true)
                placeholder(R.drawable.event_placeholder)
                error(R.drawable.event_placeholder)
            }
        } else {
            binding.imgHero.setImageResource(
                entity?.let { EventImageResolver.imageForEntity(this, it) }
                    ?: R.drawable.event_placeholder
            )
        }
        binding.tvHeroTitle.text = entity?.displayTitle() ?: getString(R.string.details_title)

        val titleKey = entity?.titleKey()
        val subtitle = entity?.summaryEntries()
            ?.filterNot { it.key.equals(titleKey, ignoreCase = true) }
            ?.take(2)
            ?.joinToString(" • ") { it.value }
            .orEmpty()
        binding.tvHeroSubtitle.text = subtitle
        binding.tvHeroSubtitle.visibility = if (subtitle.isBlank()) View.GONE else View.VISIBLE
    }

    private fun bindDescription(entity: EntityItem?) {
        val description = entity?.description.orEmpty()
        binding.cardDescription.visibility = if (description.isBlank()) View.GONE else View.VISIBLE
        binding.tvDescription.text = description
    }

    private fun bindFieldList(entity: EntityItem?) {
        val titleKey = entity?.titleKey()
        val remaining = entity?.allEntries()
            ?.filterNot { it.key.equals(titleKey, ignoreCase = true) }
            ?.filterNot { it.key.equals("description", ignoreCase = true) }
            .orEmpty()

        binding.recyclerDetails.layoutManager = LinearLayoutManager(this)
        binding.recyclerDetails.adapter = DetailAdapter(remaining)

        val divider = DividerItemDecoration(this, DividerItemDecoration.VERTICAL).apply {
            ContextCompat.getDrawable(this@DetailsActivity, R.drawable.divider_row)?.let(::setDrawable)
        }
        binding.recyclerDetails.addItemDecoration(divider)
    }

    @Suppress("DEPRECATION")
    private fun extractEntity(): EntityItem? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent.getSerializableExtra(Constants.EXTRA_ENTITY, EntityItem::class.java)
        } else {
            intent.getSerializableExtra(Constants.EXTRA_ENTITY) as? EntityItem
        }
    }
}
