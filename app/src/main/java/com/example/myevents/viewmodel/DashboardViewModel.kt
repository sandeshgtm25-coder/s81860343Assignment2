package com.example.myevents.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myevents.model.EntityItem
import com.example.myevents.repository.DashboardRepository
import com.example.myevents.utils.toReadableMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class DashboardUiState {
    data object Loading : DashboardUiState()
    data class Success(val entities: List<EntityItem>) : DashboardUiState()
    data class Error(val message: String) : DashboardUiState()
}

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val repository: DashboardRepository
) : ViewModel() {

    private val _state = MutableLiveData<DashboardUiState>()
    val state: LiveData<DashboardUiState> = _state

    fun loadDashboard(keypass: String) {
        if (keypass.isBlank()) {
            _state.value = DashboardUiState.Error("Missing keypass. Please log in again.")
            return
        }
        viewModelScope.launch {
            _state.value = DashboardUiState.Loading
            repository.getDashboard(keypass)
                .onSuccess { entities -> _state.value = DashboardUiState.Success(entities) }
                .onFailure { error -> _state.value = DashboardUiState.Error(error.toReadableMessage()) }
        }
    }
}
