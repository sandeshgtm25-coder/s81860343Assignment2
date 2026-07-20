package com.example.myevents.ui.login

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.snackbar.Snackbar
import com.example.myevents.databinding.ActivityLoginBinding
import com.example.myevents.ui.dashboard.DashboardActivity
import com.example.myevents.utils.Constants
import com.example.myevents.utils.PreferencesManager
import com.example.myevents.viewmodel.LoginUiState
import com.example.myevents.viewmodel.LoginViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    @Inject
    lateinit var preferencesManager: PreferencesManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Already signed in from a previous run: skip the login screen entirely.
        if (preferencesManager.isLoggedIn()) {
            goToDashboard(preferencesManager.getKeypass())
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefillLastLogin()
        observeValidation()
        observeState()

        binding.btnLogin.setOnClickListener {
            val firstName = binding.etFirstName.text.toString()
            val studentId = binding.etStudentId.text.toString()
            viewModel.login(firstName, studentId)
        }
    }

    private fun goToDashboard(keypass: String) {
        startActivity(
            Intent(this, DashboardActivity::class.java).apply {
                putExtra(Constants.EXTRA_KEYPASS, keypass)
            }
        )
        finish()
    }

    private fun prefillLastLogin() {
        binding.etFirstName.setText(preferencesManager.getLastFirstName())
        binding.etStudentId.setText(preferencesManager.getLastStudentId())
    }

    private fun observeValidation() {
        viewModel.validationState.observe(this) { validation ->
            binding.tilFirstName.error = validation.firstNameError
            binding.tilStudentId.error = validation.studentIdError
        }
    }

    private fun observeState() {
        viewModel.state.observe(this) { state ->
            binding.loginProgress.visibility = if (state is LoginUiState.Loading) View.VISIBLE else View.GONE
            binding.btnLogin.isEnabled = state !is LoginUiState.Loading

            when (state) {
                is LoginUiState.Success -> {
                    preferencesManager.saveLastLogin(
                        binding.etFirstName.text.toString().trim(),
                        binding.etStudentId.text.toString().trim()
                    )
                    preferencesManager.saveKeypass(state.keypass)
                    goToDashboard(state.keypass)
                }
                is LoginUiState.Error -> {
                    Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG).show()
                }
                else -> Unit
            }
        }
    }
}
