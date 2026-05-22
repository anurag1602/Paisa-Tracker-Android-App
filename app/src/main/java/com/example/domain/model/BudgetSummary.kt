package com.example.domain.model

data class BudgetSummary(
    val salary: Double,
    val totalSpent: Double,             // Strictly Bank / UPI (non-cash) expenses
    val totalCashSpent: Double = 0.0,   // Cash-based expenses
    val remaining: Double = salary - totalSpent,
    val pct: Double = if (salary > 0) maxOf(0.0, minOf(100.0, (remaining / salary) * 100.0)) else 100.0,
    val expenseCount: Int,              // Bank / UPI expense count
    val cashExpenseCount: Int = 0,      // Cash expense count
    val dailyBurnRate: Double,          // totalSpent / days elapsed
    val projectedMonthEnd: Double,      // dailyBurnRate * daysInMonth
    val noSpendStreak: Int,
    val monthlyBudget: Double = salary
) {
    val grandTotalSpent: Double get() = totalSpent + totalCashSpent
}
