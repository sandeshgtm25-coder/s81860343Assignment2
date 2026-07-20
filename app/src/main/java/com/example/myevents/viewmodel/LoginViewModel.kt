package com.example.myevents.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myevents.repository.DashboardRepository
import com.example.myevents.utils.isValidFirstName
import com.example.myevents.utils.isValidStudentId
import com.example.myevents.utils.toReadableMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Represents the full lifecycle of the login flow shown to the user. */
sealed class LoginUiState {
    data object Idle : LoginUiState()
    data object Loading : LoginUiState()
    data class Success(val keypass: String) : LoginUiState()
    data class Error(val message: String) : LoginUiState()
}

/** Field-level validation errors shown next to each input. */
data class LoginValidationState(
    val firstNameError: String? = null,
    val studentIdError: String? = null
) {
    val isValid: Boolean get() = firstNameError == null && studentIdError == null
}

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: DashboardRepository
) : ViewModel() {

    private val _state = MutableLiveData<LoginUiState>(LoginUiState.Idle)
    val state: LiveData<LoginUiState> = _state

    private val _validationState = MutableLiveData(LoginValidationState())
    val validationState: LiveData<LoginValidationState> = _validationState

    /**
     * Validates the inputs and, if valid, calls the repository to authenticate.
     * Publishes [LoginUiState.Loading] before the call and either
     * [LoginUiState.Success] or [LoginUiState.Error] once it completes.
     */
    fun login(firstName: String, studentId: String) {
        val firstNameError = if (!firstName.isValidFirstName()) "First name cannot be empty" else null
        val studentIdError = when {
            studentId.isBlank() -> "Student ID cannot be empty"
            !studentId.isValidStudentId() -> "Student ID must match format s1234567"
            else -> null
        }
        _validationState.value = LoginValidationState(firstNameError, studentIdError)

        if (firstNameError != null || studentIdError != null) {
            return
        }

        viewModelScope.launch {
            _state.value = LoginUiState.Loading
            // API contract: username is the student ID, password is the first name.
            repository.login(username = studentId.trim(), password = firstName.trim())
                .onSuccess { keypass -> _state.value = LoginUiState.Success(keypass) }
                .onFailure { error -> _state.value = LoginUiState.Error(error.toReadableMessage()) }
        }
    }
}
