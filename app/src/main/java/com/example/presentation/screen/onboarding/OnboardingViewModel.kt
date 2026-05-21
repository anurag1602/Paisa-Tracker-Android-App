package com.example.presentation.screen.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.UserPreferencesDataStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class OnboardingUiState(
    val username: String = "",
    val budgetInput: String = "",
    val isBudgetValid: Boolean = false,
    val isSaved: Boolean = false
)

class OnboardingViewModel(private val preferences: UserPreferencesDataStore) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    init {
        loadUsername()
    }

    private fun loadUsername() {
        viewModelScope.launch {
            val name = preferences.usernameFlow.first() ?: "Operator"
            _uiState.value = _uiState.value.copy(username = name)
        }
    }

    fun onBudgetChange(newInput: String) {
        val sanitized = newInput.filter { it.isDigit() }
        val budgetVal = sanitized.toDoubleOrNull() ?: 0.0
        _uiState.value = _uiState.value.copy(
            budgetInput = sanitized,
            isBudgetValid = budgetVal > 0.0
        )
    }

    fun onDeployBudget() {
        val budgetVal = _uiState.value.budgetInput.toDoubleOrNull() ?: 0.0
        if (budgetVal > 0.0) {
            viewModelScope.launch {
                preferences.saveMonthlyBudget(budgetVal)
                _uiState.value = _uiState.value.copy(isSaved = true)
            }
        }
    }

    class Factory(private val preferences: UserPreferencesDataStore) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OnboardingViewModel(preferences) as T
        }
    }
}
