package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "impulse_items")
data class ImpulseItemEntity(
    @PrimaryKey val id: String,
    val title: String,
    val amount: Double,
    val addedAt: Long,         // epoch millis
    val unlocksAt: Long,       // epoch millis
    val purchased: Int = 0,    // SQLite boolean
    val skipped: Int = 0       // SQLite boolean
)
