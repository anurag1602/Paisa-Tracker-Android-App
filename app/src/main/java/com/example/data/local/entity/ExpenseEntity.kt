package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expenses",
    indices = [Index("date"), Index("category"), Index("monthKey")]
)
data class ExpenseEntity(
    @PrimaryKey val id: String,
    val date: String,                   // ISO date: "YYYY-MM-DD"
    val amount: Double,
    val title: String,
    val category: String,              // Enum name
    val billable: Int = 1,             // 0/1 for SQLite boolean
    val mood: String? = null,          // Spend mood e.g. GOOD, NEUTRAL, REGRET
    val receiptPath: String? = null,
    val isRecurring: Int = 0,          // 0/1 boolean
    val recurringDayOfMonth: Int? = null,
    val splitCount: Int = 1,
    val upiRef: String? = null,
    val monthKey: String,              // Format: "YYYY-MM"
    val createdAt: Long,                // Timestamps
    val isCash: Int = 0                 // Added for Cash tracking
)
