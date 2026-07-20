package com.example.myevents.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.myevents.R
import com.example.myevents.adapter.EntityAdapter
import com.example.myevents.databinding.ActivityDashboardBinding
import com.example.myevents.ui.details.DetailsActivity
import com.example.myevents.ui.login.LoginActivity
import com.example.myevents.utils.Constants
import com.example.myevents.utils.PreferencesManager
import com.example.myevents.viewmodel.DashboardUiState
import com.example.myevents.viewmodel.DashboardViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var adapter: EntityAdapter

    @Inject
    lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Prefer the persisted session keypass; fall back to the launch intent.
        val keypass = preferencesManager.getKeypass()
            .ifEmpty { intent.getStringExtra(Constants.EXTRA_KEYPASS).orEmpty() }

        binding.btnLogout.setOnClickListener { logout() }
        bindGreeting()

        adapter = EntityAdapter { entity ->
            startActivity(
                Intent(this, DetailsActivity::class.java).apply {
                    putExtra(Constants.EXTRA_ENTITY, entity)
                }
            )
        }
        binding.recyclerEntities.adapter = adapter

        binding.btnRetry.setOnClickListener { viewModel.loadDashboard(keypass) }

        observeState()

        if (savedInstanceState == null) {
            viewModel.loadDashboard(keypass)
        }
    }

    private fun bindGreeting() {
        val firstName = preferencesManager.getLastFirstName().trim().ifEmpty { "there" }
        val timeOfDayRes = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> R.string.dashboard_greeting_morning
            in 12..17 -> R.string.dashboard_greeting_afternoon
            else -> R.string.dashboard_greeting_evening
        }
        binding.tvGreeting.text =
            getString(R.string.dashboard_greeting_format, getString(timeOfDayRes), firstName)
        binding.imgAvatar.text = firstName.take(1).uppercase(Locale.getDefault())
    }

    private fun logout() {
        preferencesManager.clearSession()
        startActivity(
            Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
        finish()
    }

    private fun observeState() {
        viewModel.state.observe(this) { state ->
            binding.dashboardProgress.visibility = if (state is DashboardUiState.Loading) View.VISIBLE else View.GONE
            binding.btnRetry.visibility = if (state is DashboardUiState.Error) View.VISIBLE else View.GONE
            binding.tvDashboardStatus.visibility =
                if (state is DashboardUiState.Error || (state is DashboardUiState.Success && state.entities.isEmpty())) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

            when (state) {
                is DashboardUiState.Error -> binding.tvDashboardStatus.text = state.message
                is DashboardUiState.Success -> {
                    adapter.submitList(state.entities)
                    binding.tvEntityCount.text = resources.getQuantityString(
                        R.plurals.dashboard_item_count_curated,
                        state.entities.size,
                        state.entities.size
                    )
                    if (state.entities.isEmpty()) {
                        binding.tvDashboardStatus.text = getString(R.string.dashboard_empty)
                    }
                }
                else -> Unit
            }
        }
    }
}
