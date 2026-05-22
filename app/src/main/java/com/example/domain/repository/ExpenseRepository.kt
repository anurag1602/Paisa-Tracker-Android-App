package com.example.domain.repository

import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface ExpenseRepository {
    fun getExpensesByMonth(monthKey: String): Flow<List<Expense>>
    fun getAllExpensesFlow(): Flow<List<Expense>>
    fun getTotalByMonth(monthKey: String): Flow<Double>
    fun getCategoryBreakdownByMonth(monthKey: String): Flow<Map<ExpenseCategory, Double>>
    suspend fun getNonEssentialSpendingDates(): List<LocalDate>
    suspend fun insertExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)
    suspend fun deleteExpenseById(id: String)
    suspend fun getExpenseById(id: String): Expense?
    fun getLast6MonthsTotals(): Flow<List<Double>>
    fun getLast6MonthsTotalsWithNames(): Flow<List<Pair<String, Double>>>
    suspend fun getRecurringExpenses(): List<Expense>
    suspend fun deleteAllExpenses()
}
