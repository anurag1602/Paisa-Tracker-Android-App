package com.example.domain.model

import java.time.Instant

data class ImpulseItem(
    val id: String,
    val title: String,
    val amount: Double,
    val addedAt: Instant,
    val unlocksAt: Instant,
    val purchased: Boolean = false,
    val skipped: Boolean = false
) {
    val isUnlocked: Boolean get() = Instant.now().isAfter(unlocksAt) || Instant.now() == unlocksAt
    val msRemaining: Long get() = maxOf(0L, unlocksAt.toEpochMilli() - Instant.now().toEpochMilli())
}
