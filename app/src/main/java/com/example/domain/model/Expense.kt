package com.example.domain.model

import java.time.Instant
import java.time.LocalDate

data class Expense(
    val id: String,                    // UUID
    val date: LocalDate,
    val amount: Double,
    val title: String,
    val category: ExpenseCategory,
    val billable: Boolean = true,
    val mood: SpendingMood? = null,
    val receiptPath: String? = null,
    val isRecurring: Boolean = false,
    val recurringDayOfMonth: Int? = null,
    val splitCount: Int = 1,           // 1 = not split
    val upiRef: String? = null,        // from SMS import
    val createdAt: Instant,
    val isCash: Boolean = false       // Added for Cash tracking
)

enum class ExpenseCategory(val emoji: String, val colour: Long) {
    FOOD("🍛", 0xFFF97316),
    TRAVEL("🚗", 0xFF8B5CF6),
    BILLS("📋", 0xFF64748B),
    SHOPPING("🛍️", 0xFFEC4899),
    ENTERTAINMENT("🎬", 0xFFA855F7),
    HEALTH("💊", 0xFF10B981),
    GROCERIES("🛒", 0xFF22C55E),
    OTHER("📦", 0xFF64748B);

    val isEssential get() = this in setOf(BILLS, HEALTH, GROCERIES)
}

enum class SpendingMood {
    GOOD, NEUTRAL, REGRET
}
