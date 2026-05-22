package com.example.presentation.screen.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.preferences.UserPreferencesDataStore
import com.example.domain.model.BudgetSummary
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.domain.model.SpendingMood
import com.example.domain.repository.ExpenseRepository
import com.example.domain.usecase.GetBudgetSummaryUseCase
import com.example.domain.usecase.GetNoSpendStreakUseCase
import com.example.domain.usecase.GetOracleMessageUseCase
import com.example.domain.usecase.OracleMessage
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

data class DashboardUiState(
    val username: String = "",
    val accentColor: String = "Amber",
    val biometricEnabled: Boolean = false,
    val passcodePin: String? = null,
    val isBiometricAuthenticated: Boolean = false,
    val selectedMonthKey: String = LocalDate.now().toString().substring(0, 7),
    val budgetSummary: BudgetSummary? = null,
    val oracleMessage: OracleMessage? = null,
    val recentExpenses: List<Expense> = emptyList(),
    val streak: Int = 0,
    val showPasscodeGate: Boolean = false,
    val loading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class DashboardViewModel(
    private val expenseRepository: ExpenseRepository,
    private val preferences: UserPreferencesDataStore,
    private val getBudgetSummaryUseCase: GetBudgetSummaryUseCase,
    private val getNoSpendStreakUseCase: GetNoSpendStreakUseCase,
    private val getOracleMessageUseCase: GetOracleMessageUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private val currentMonthKeyFlow = MutableStateFlow(LocalDate.now().toString().substring(0, 7))

    private var recentlyDeletedExpense: Expense? = null

    init {
        loadBaseSettings()
        observeDashboardData()
    }

    private fun loadBaseSettings() {
        viewModelScope.launch {
            val username = preferences.usernameFlow.first() ?: "Operator"
            val accent = preferences.accentColorFlow.first()
            val hasBiometric = preferences.biometricEnabledFlow.first()
            val pin = preferences.passcodePinFlow.first()

            _uiState.update {
                it.copy(
                    username = username,
                    accentColor = accent,
                    biometricEnabled = hasBiometric,
                    passcodePin = pin,
                    showPasscodeGate = !pin.isNullOrBlank()
                )
            }
        }
    }

    private fun observeDashboardData() {
        viewModelScope.launch {
            // Recalculate streak reactively
            val streak = getNoSpendStreakUseCase()
            _uiState.update { it.copy(streak = streak) }

            combine(
                currentMonthKeyFlow,
                preferences.usernameFlow.map { it ?: "Operator" },
                preferences.accentColorFlow
            ) { monthKey, username, accent ->
                Triple(monthKey, username, accent)
            }
            .flatMapLatest { (monthKey, username, accent) ->
                // Generate metrics summary
                getBudgetSummaryUseCase(monthKey, _uiState.value.streak).map { summary ->
                    val oracle = getOracleMessageUseCase(summary.pct)
                    _uiState.update {
                        it.copy(
                            selectedMonthKey = monthKey,
                            username = username,
                            accentColor = accent,
                            budgetSummary = summary,
                            oracleMessage = oracle,
                            loading = false
                        )
                    }
                }
            }.collect()
        }

        // Live track recent expenses
        viewModelScope.launch {
            currentMonthKeyFlow.flatMapLatest { month ->
                expenseRepository.getExpensesByMonth(month)
            }.collect { list ->
                _uiState.update {
                    it.copy(recentExpenses = list.take(5))
                }
            }
        }
    }

    fun enterPasscode(pin: String): Boolean {
        val actual = _uiState.value.passcodePin
        return if (pin == actual) {
            _uiState.update { it.copy(showPasscodeGate = false, isBiometricAuthenticated = true) }
            true
        } else {
            false
        }
    }

    fun bypassAuth() {
        _uiState.update { it.copy(showPasscodeGate = false, isBiometricAuthenticated = true) }
    }

    fun changeMonth(monthKey: String) {
        currentMonthKeyFlow.value = monthKey
        _uiState.update { it.copy(selectedMonthKey = monthKey) }
    }

    fun logExpense(
        title: String,
        amount: Double,
        category: ExpenseCategory,
        date: LocalDate,
        mood: SpendingMood?,
        receiptPath: String?,
        isRecurring: Boolean = false,
        recurringDay: Int? = null,
        splits: Int = 1,
        isCash: Boolean = false
    ) {
        viewModelScope.launch {
            val actualAmount = if (splits > 1) amount / splits else amount
            val expense = Expense(
                id = UUID.randomUUID().toString(),
                date = date,
                amount = actualAmount,
                title = title + (if (splits > 1) " (Your Share of ${amount.toInt()})" else ""),
                category = category,
                billable = true,
                mood = mood,
                receiptPath = receiptPath,
                isRecurring = isRecurring,
                recurringDayOfMonth = recurringDay,
                splitCount = splits,
                createdAt = Instant.now(),
                isCash = isCash
            )
            expenseRepository.insertExpense(expense)
            
            // Recalculate streak
            val streakVal = getNoSpendStreakUseCase()
            _uiState.update { it.copy(streak = streakVal) }
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            recentlyDeletedExpense = expense
            expenseRepository.deleteExpense(expense)
            val streakVal = getNoSpendStreakUseCase()
            _uiState.update { it.copy(streak = streakVal) }
        }
    }

    fun undoDelete() {
        val deleted = recentlyDeletedExpense ?: return
        viewModelScope.launch {
            expenseRepository.insertExpense(deleted)
            recentlyDeletedExpense = null
            val streakVal = getNoSpendStreakUseCase()
            _uiState.update { it.copy(streak = streakVal) }
        }
    }

    class Factory(
        private val expenseRepository: ExpenseRepository,
        private val preferences: UserPreferencesDataStore,
        private val getBudgetSummaryUseCase: GetBudgetSummaryUseCase,
        private val getNoSpendStreakUseCase: GetNoSpendStreakUseCase,
        private val getOracleMessageUseCase: GetOracleMessageUseCase
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(
                expenseRepository,
                preferences,
                getBudgetSummaryUseCase,
                getNoSpendStreakUseCase,
                getOracleMessageUseCase
            ) as T
        }
    }
}
