package com.example.presentation.utils

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object CurrencyFormatter {
    private val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply {
        maximumFractionDigits = 0
        currency = Currency.getInstance("INR")
    }

    fun format(amount: Double): String {
        return try {
            formatter.format(amount)
        } catch (e: Exception) {
            "₹${amount.toInt()}"
        }
    }

    fun formatCompact(amount: Double): String {
        return when {
            amount >= 10_000_000 -> "₹${String.format("%.1f", amount / 10_000_000)}Cr"
            amount >= 100_000 -> "₹${String.format("%.1f", amount / 100_000)}L"
            amount >= 1_000 -> "₹${String.format("%.1f", amount / 1_000)}K"
            else -> format(amount)
        }
    }

    fun formatWithDescription(amount: Double): String {
        val formatted = format(amount)
        val description = when {
            amount == 0.0 -> "zero rupees"
            amount >= 10_000_000 -> "${amount / 10_000_000} crores"
            amount >= 100_000 -> "${amount / 100_000} lakhs"
            else -> "$amount rupees"
        }
        return "$formatted ($description)"
    }
}
