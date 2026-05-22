package com.example.data.local.dao

import androidx.room.*
import com.example.data.local.entity.ExpenseEntity
import kotlinx.coroutines.flow.Flow

data class CategoryTotal(
    val category: String,
    val total: Double
)

data class MonthlyTotal(
    val monthKey: String,
    val total: Double
)

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses WHERE monthKey = :monthKey ORDER BY date DESC, createdAt DESC")
    fun getExpensesByMonth(monthKey: String): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses ORDER BY date DESC, createdAt DESC")
    fun getAllExpensesFlow(): Flow<List<ExpenseEntity>>

    @Query("SELECT SUM(amount) FROM expenses WHERE monthKey = :monthKey")
    fun getTotalByMonth(monthKey: String): Flow<Double?>

    @Query("SELECT category, SUM(amount) as total FROM expenses WHERE monthKey = :monthKey GROUP BY category")
    fun getCategoryBreakdownByMonth(monthKey: String): Flow<List<CategoryTotal>>

    @Query("SELECT DISTINCT date FROM expenses WHERE category NOT IN ('BILLS', 'HEALTH', 'GROCERIES') ORDER BY date DESC")
    suspend fun getNonEssentialSpendingDates(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: ExpenseEntity)

    @Delete
    suspend fun delete(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM expenses WHERE id = :id")
    suspend fun getById(id: String): ExpenseEntity?

    @Query("SELECT val FROM (SELECT monthKey, SUM(amount) as val FROM expenses GROUP BY monthKey ORDER BY monthKey DESC LIMIT 6) ORDER BY monthKey ASC")
    fun getLast6MonthsTotals(): Flow<List<Double>>

    @Query("SELECT monthKey, SUM(amount) as total FROM expenses GROUP BY monthKey ORDER BY monthKey DESC LIMIT 6")
    fun getLast6MonthsTotalsWithNames(): Flow<List<MonthlyTotal>>

    @Query("SELECT * FROM expenses WHERE isRecurring = 1")
    suspend fun getRecurringExpenses(): List<ExpenseEntity>

    @Query("DELETE FROM expenses")
    suspend fun deleteAllExpenses()
}
