package com.example.presentation.screen.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.domain.repository.ExpenseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class HistoryUiState(
    val groupedExpenses: Map<LocalDate, List<Expense>> = emptyMap(),
    val searchQuery: String = "",
    val selectedCategory: ExpenseCategory? = null,
    val selectedMonthKey: String = LocalDate.now().toString().substring(0, 7),
    val monthKeysList: List<String> = emptyList(),
    val totalInSelection: Double = 0.0,
    val loading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModel(private val repository: ExpenseRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategory = MutableStateFlow<ExpenseCategory?>(null)
    private val _selectedMonthKey = MutableStateFlow(LocalDate.now().toString().substring(0, 7))

    private val _uiState = MutableStateFlow(HistoryUiState())
    val uiState: StateFlow<HistoryUiState> = _uiState.asStateFlow()

    private var recentlyDeleted: Expense? = null

    init {
        loadMonthKeys()
        observeHistory()
    }

    private fun loadMonthKeys() {
        viewModelScope.launch {
            repository.getAllExpensesFlow().collect { all ->
                val keys = all.map { it.date.toString().substring(0, 7) }.distinct().sortedDescending()
                // Default to include current month if list is empty
                val finalKeys = if (keys.isEmpty()) listOf(LocalDate.now().toString().substring(0, 7)) else keys
                _uiState.update { it.copy(monthKeysList = finalKeys) }
            }
        }
    }

    private fun observeHistory() {
        viewModelScope.launch {
            combine(
                _selectedMonthKey,
                _searchQuery,
                _selectedCategory
            ) { month, query, category ->
                Triple(month, query, category)
            }.flatMapLatest { (month, query, category) ->
                repository.getExpensesByMonth(month).map { expenses ->
                    // Filter matching entries
                    val filtered = expenses.filter { item ->
                        val matchesQuery = item.title.contains(query, ignoreCase = true)
                        val matchesCategory = (category == null || item.category == category)
                        matchesQuery && matchesCategory
                    }

                    // Group by LocalDate and calculate selection total
                    val grouped = filtered.groupBy { it.date }
                    val total = filtered.sumOf { it.amount }

                    _uiState.update {
                        it.copy(
                            groupedExpenses = grouped,
                            searchQuery = query,
                            selectedCategory = category,
                            selectedMonthKey = month,
                            totalInSelection = total,
                            loading = false
                        )
                    }
                }
            }.collect()
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelect(category: ExpenseCategory?) {
        _selectedCategory.value = category
    }

    fun onMonthSelect(monthKey: String) {
        _selectedMonthKey.value = monthKey
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            recentlyDeleted = expense
            repository.deleteExpense(expense)
        }
    }

    fun undoDelete() {
        val deleted = recentlyDeleted ?: return
        viewModelScope.launch {
            repository.insertExpense(deleted)
            recentlyDeleted = null
        }
    }

    class Factory(private val repository: ExpenseRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HistoryViewModel(repository) as T
        }
    }
}
