package com.example.presentation.screen.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.domain.repository.ExpenseRepository
import com.example.domain.repository.ImpulseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class CategoryBreakdownItem(
    val category: ExpenseCategory,
    val amount: Double,
    val percentage: Double
)

data class MonthTotalItem(
    val monthName: String,
    val total: Double
)

data class AnalyticsUiState(
    val selectedMonthKey: String = LocalDate.now().toString().substring(0, 7),
    val monthBreakdown: List<CategoryBreakdownItem> = emptyList(),
    val last6MonthsTotals: List<MonthTotalItem> = emptyList(),
    val currentMonthTotal: Double = 0.0,
    val totalSavedVault: Double = 0.0,
    val insights: List<String> = emptyList(),
    val loading: Boolean = true
)

@OptIn(ExperimentalCoroutinesApi::class)
class AnalyticsViewModel(
    private val expenseRepository: ExpenseRepository,
    private val impulseRepository: ImpulseRepository
) : ViewModel() {

    private val _selectedMonthKey = MutableStateFlow(LocalDate.now().toString().substring(0, 7))
    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        observeAnalytics()
    }

    private fun observeAnalytics() {
        viewModelScope.launch {
            combine(
                _selectedMonthKey,
                impulseRepository.getTotalSaved(),
                expenseRepository.getAllExpensesFlow()
            ) { month, totalSaved, allExpenses ->
                Triple(month, totalSaved, allExpenses)
            }
            .flatMapLatest { (month, totalSaved, allExpenses) ->
                expenseRepository.getCategoryBreakdownByMonth(month).map { breakdownMap ->
                    val totalSpentCurrentMonth = breakdownMap.values.sum()
                    
                    // Format category breakdown
                    val breakdownItems = breakdownMap.map { (cat, amt) ->
                        CategoryBreakdownItem(
                            category = cat,
                            amount = amt,
                            percentage = if (totalSpentCurrentMonth > 0.0) (amt / totalSpentCurrentMonth) * 100.0 else 0.0
                        )
                    }.sortedByDescending { it.amount }

                    // Determine last 6 months totals
                    val monthTotalsMap = allExpenses
                        .groupBy { it.date.toString().substring(0, 7) }
                        .mapValues { (_, list) -> list.sumOf { it.amount } }

                    val last6Months = mutableListOf<MonthTotalItem>()
                    var targetMonth = LocalDate.now()
                    for (i in 0 until 6) {
                        val key = targetMonth.toString().substring(0, 7)
                        val mName = when (targetMonth.monthValue) {
                            1 -> "Jan"
                            2 -> "Feb"
                            3 -> "Mar"
                            4 -> "Apr"
                            5 -> "May"
                            6 -> "Jun"
                            7 -> "Jul"
                            8 -> "Aug"
                            9 -> "Sep"
                            10 -> "Oct"
                            11 -> "Nov"
                            else -> "Dec"
                        } + " '${key.substring(2, 4)}"
                        last6Months.add(MonthTotalItem(mName, monthTotalsMap[key] ?: 0.0))
                        targetMonth = targetMonth.minusMonths(1)
                    }

                    // Generate actionable fintech insights
                    val insightsList = generateInsights(breakdownItems, totalSpentCurrentMonth, totalSaved, allExpenses, month)

                    _uiState.update {
                        it.copy(
                            selectedMonthKey = month,
                            monthBreakdown = breakdownItems,
                            last6MonthsTotals = last6Months.reversed(), // Chronological order
                            currentMonthTotal = totalSpentCurrentMonth,
                            totalSavedVault = totalSaved,
                            insights = insightsList,
                            loading = false
                        )
                    }
                }
            }.collect()
        }
    }

    fun selectMonth(monthKey: String) {
        _selectedMonthKey.value = monthKey
    }

    private fun generateInsights(
        breakdown: List<CategoryBreakdownItem>,
        totalSpent: Double,
        totalSaved: Double,
        allExpenses: List<Expense>,
        selectedMonth: String
    ): List<String> {
        val list = mutableListOf<String>()

        if (totalSpent == 0.0) {
            list.add("You haven't logged any expenses yet this month. Zero spending is the ultimate financial state! 🧘‍♂️")
            return list
        }

        // Insight 1: Largest category
        val topCategory = breakdown.firstOrNull()
        if (topCategory != null) {
            val roundedPct = topCategory.percentage.toInt()
            list.add("Your heaviest category is ${topCategory.category.emoji} ${topCategory.category.name} at ₹${topCategory.amount.toInt()} ($roundedPct% of this month).")
            
            if (topCategory.category == ExpenseCategory.FOOD || topCategory.category == ExpenseCategory.SHOPPING) {
                list.add("Consider locking future unessential purchases in the Impulse Vault to curb down ${topCategory.category.name}! 🧊")
            }
        }

        // Insight 2: Burn rate
        val today = LocalDate.now()
        val daysElapsed = if (selectedMonth == today.toString().substring(0, 7)) today.dayOfMonth else today.lengthOfMonth()
        val dailyAverage = totalSpent / daysElapsed
        list.add("You've spent ₹${dailyAverage.toInt()}/day on average across the elapsed $daysElapsed days.")

        // Insight 3: Impulse saves
        if (totalSaved > 0.0) {
            list.add("Absolute BEAST! You have saved a massive ₹${totalSaved.toInt()} by dodging non-essential urges in the Impulse Vault! 💰")
        }

        // Insight 4: Essential vs non-essential breakdown
        val essentialSum = breakdown.filter { it.category.isEssential }.sumOf { it.amount }
        val nonEssentialSum = totalSpent - essentialSum
        val essentialPct = if (totalSpent > 0.0) (essentialSum / totalSpent * 100).toInt() else 0
        list.add("Your budget composition is $essentialPct% on Essentials (Bills, Groceries, Health) and ${100 - essentialPct}% on Leisure/Other.")

        return list
    }

    class Factory(
        private val expenseRepository: ExpenseRepository,
        private val impulseRepository: ImpulseRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AnalyticsViewModel(expenseRepository, impulseRepository) as T
        }
    }
}
