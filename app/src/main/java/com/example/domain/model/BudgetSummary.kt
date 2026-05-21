package com.example.domain.model

data class BudgetSummary(
    val salary: Double,
    val totalSpent: Double,
    val remaining: Double = salary - totalSpent,
    val pct: Double = if (salary > 0) maxOf(0.0, minOf(100.0, (remaining / salary) * 100.0)) else 100.0,
    val expenseCount: Int,
    val dailyBurnRate: Double,          // totalSpent / days elapsed
    val projectedMonthEnd: Double,      // dailyBurnRate * daysInMonth
    val noSpendStreak: Int,
    val monthlyBudget: Double = salary
)
