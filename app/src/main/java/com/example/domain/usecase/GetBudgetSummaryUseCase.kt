package com.example.domain.usecase

import com.example.domain.model.BudgetSummary
import com.example.domain.repository.ExpenseRepository
import com.example.data.preferences.UserPreferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate

class GetBudgetSummaryUseCase(
    private val expenseRepository: ExpenseRepository,
    private val userPreferencesDataStore: UserPreferencesDataStore
) {
    operator fun invoke(monthKey: String, streak: Int): Flow<BudgetSummary> {
        val budgetFlow = userPreferencesDataStore.monthlyBudgetFlow
        val expensesFlow = expenseRepository.getExpensesByMonth(monthKey)

        return combine(budgetFlow, expensesFlow) { budget, expenses ->
            val bankExpenses = expenses.filter { !it.isCash }
            val cashExpenses = expenses.filter { it.isCash }

            val totalSpent = bankExpenses.sumOf { it.amount }
            val totalCashSpent = cashExpenses.sumOf { it.amount }

            val expenseCount = bankExpenses.size
            val cashExpenseCount = cashExpenses.size

            val today = LocalDate.now()
            val dayOfMonth = today.dayOfMonth
            val totalDays = today.lengthOfMonth()

            val dailyBurnRate = if (dayOfMonth > 0) totalSpent / dayOfMonth else 0.0
            val projectedMonthEnd = dailyBurnRate * totalDays

            BudgetSummary(
                salary = budget,
                totalSpent = totalSpent,
                totalCashSpent = totalCashSpent,
                expenseCount = expenseCount,
                cashExpenseCount = cashExpenseCount,
                dailyBurnRate = dailyBurnRate,
                projectedMonthEnd = projectedMonthEnd,
                noSpendStreak = streak,
                monthlyBudget = budget
            )
        }
    }
}
