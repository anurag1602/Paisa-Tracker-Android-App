package com.example.domain.usecase

import com.example.domain.repository.ExpenseRepository
import java.time.LocalDate

class GetNoSpendStreakUseCase(
    private val expenseRepository: ExpenseRepository
) {
    suspend operator fun invoke(): Int {
        val nonEssentialDates = expenseRepository.getNonEssentialSpendingDates().toSet()
        var streak = 0
        var checkDate = LocalDate.now()

        // Scan backward for up to 365 days
        for (i in 0 until 365) {
            if (checkDate in nonEssentialDates) {
                // If they spent non-essential today, check if there was secondary spend before.
                // If it's today, streak is 0. Otherwise, the streak ended on checkDate.
                break
            }
            streak++
            checkDate = checkDate.minusDays(1)
        }
        return streak
    }
}
