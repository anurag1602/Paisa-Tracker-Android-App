package com.example.data.repository

import com.example.data.local.dao.ExpenseDao
import com.example.data.local.entity.ExpenseEntity
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.domain.model.SpendingMood
import com.example.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate

class ExpenseRepositoryImpl(private val expenseDao: ExpenseDao) : ExpenseRepository {

    override fun getExpensesByMonth(monthKey: String): Flow<List<Expense>> {
        return expenseDao.getExpensesByMonth(monthKey).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getAllExpensesFlow(): Flow<List<Expense>> {
        return expenseDao.getAllExpensesFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getTotalByMonth(monthKey: String): Flow<Double> {
        return expenseDao.getTotalByMonth(monthKey).map { it ?: 0.0 }
    }

    override fun getCategoryBreakdownByMonth(monthKey: String): Flow<Map<ExpenseCategory, Double>> {
        return expenseDao.getCategoryBreakdownByMonth(monthKey).map { breakdownList ->
            val result = mutableMapOf<ExpenseCategory, Double>()
            breakdownList.forEach { categoryTotal ->
                val category = try {
                    ExpenseCategory.valueOf(categoryTotal.category)
                } catch (e: Exception) {
                    ExpenseCategory.OTHER
                }
                result[category] = categoryTotal.total
            }
            result
        }
    }

    override suspend fun getNonEssentialSpendingDates(): List<LocalDate> {
        return expenseDao.getNonEssentialSpendingDates().map { dateString ->
            LocalDate.parse(dateString)
        }
    }

    override suspend fun insertExpense(expense: Expense) {
        expenseDao.insert(expense.toEntity())
    }

    override suspend fun deleteExpense(expense: Expense) {
        expenseDao.delete(expense.toEntity())
    }

    override suspend fun deleteExpenseById(id: String) {
        expenseDao.deleteById(id)
    }

    override suspend fun getExpenseById(id: String): Expense? {
        return expenseDao.getById(id)?.toDomain()
    }

    override fun getLast6MonthsTotals(): Flow<List<Double>> {
        return expenseDao.getLast6MonthsTotals()
    }

    override fun getLast6MonthsTotalsWithNames(): Flow<List<Pair<String, Double>>> {
        return expenseDao.getLast6MonthsTotalsWithNames().map { list ->
            list.map { it.monthKey to it.total }
        }
    }

    override suspend fun getRecurringExpenses(): List<Expense> {
        return expenseDao.getRecurringExpenses().map { it.toDomain() }
    }

    override suspend fun deleteAllExpenses() {
        expenseDao.deleteAllExpenses()
    }

    private fun ExpenseEntity.toDomain(): Expense {
        return Expense(
            id = id,
            date = LocalDate.parse(date),
            amount = amount,
            title = title,
            category = try { ExpenseCategory.valueOf(category) } catch (e: Exception) { ExpenseCategory.OTHER },
            billable = billable == 1,
            mood = mood?.let { try { SpendingMood.valueOf(it) } catch (e: Exception) { null } },
            receiptPath = receiptPath,
            isRecurring = isRecurring == 1,
            recurringDayOfMonth = recurringDayOfMonth,
            splitCount = splitCount,
            upiRef = upiRef,
            createdAt = Instant.ofEpochMilli(createdAt),
            isCash = isCash == 1
        )
    }

    private fun Expense.toEntity(): ExpenseEntity {
        return ExpenseEntity(
            id = id,
            date = date.toString(),
            amount = amount,
            title = title,
            category = category.name,
            billable = if (billable) 1 else 0,
            mood = mood?.name,
            receiptPath = receiptPath,
            isRecurring = if (isRecurring) 1 else 0,
            recurringDayOfMonth = recurringDayOfMonth,
            splitCount = splitCount,
            upiRef = upiRef,
            monthKey = date.toString().substring(0, 7), // "YYYY-MM"
            createdAt = createdAt.toEpochMilli(),
            isCash = if (isCash) 1 else 0
        )
    }
}
