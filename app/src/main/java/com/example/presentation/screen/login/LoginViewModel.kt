package com.example.presentation.screen.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.UserPreferencesDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class LoginUiState(
    val name: String = "",
    val isNameValid: Boolean = false,
    val isLoading: Boolean = true,
    val navigateTo: String? = null
)

class LoginViewModel(private val preferences: UserPreferencesDataStore) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    init {
        checkSessionState()
    }

    private fun checkSessionState() {
        viewModelScope.launch {
            val username = preferences.usernameFlow.first()
            val budget = preferences.monthlyBudgetFlow.first()

            if (!username.isNullOrBlank()) {
                if (budget > 0.0) {
                    _uiState.value = LoginUiState(isLoading = false, navigateTo = "dashboard")
                } else {
                    _uiState.value = LoginUiState(isLoading = false, navigateTo = "onboarding")
                }
            } else {
                _uiState.value = LoginUiState(isLoading = false)
            }
        }
    }

    fun onNameChange(newName: String) {
        val trimmed = newName.trim()
        _uiState.value = _uiState.value.copy(
            name = newName,
            isNameValid = trimmed.length >= 2
        )
    }

    fun onInitializeSession() {
        val name = _uiState.value.name.trim()
        if (name.length >= 2) {
            viewModelScope.launch {
                preferences.saveUsername(name)
                _uiState.value = _uiState.value.copy(navigateTo = "onboarding")
            }
        }
    }

    fun navigationReset() {
        _uiState.value = _uiState.value.copy(navigateTo = null)
    }

    class Factory(private val preferences: UserPreferencesDataStore) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LoginViewModel(preferences) as T
        }
    }
}
