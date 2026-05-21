package com.example.domain.usecase

import androidx.compose.ui.graphics.Color

data class OracleMessage(
    val quote: String,
    val indicatorColor: Color,
    val severityLevel: Int // 1 (Legend) to 8 (Left the chat)
)

class GetOracleMessageUseCase {
    operator fun invoke(remainingPct: Double): OracleMessage {
        return when {
            remainingPct > 80.0 -> OracleMessage(
                quote = "Financial LEGEND status activated. SIPs? Index funds? Are you Zerodha's golden child? 🤑",
                indicatorColor = Color(0xFF00FF87), // Neon Green
                severityLevel = 1
            )
            remainingPct in 65.0..80.0 -> OracleMessage(
                quote = "Surprisingly responsible! Your CA would almost be proud of you. Almost. 😌",
                indicatorColor = Color(0xFF10B981), // Emerald Green
                severityLevel = 2
            )
            remainingPct in 50.0..64.99 -> OracleMessage(
                quote = "Schrödinger's Budget™ — simultaneously fine and not fine. We observe and we worry. 😐",
                indicatorColor = Color(0xFF00F5FF), // Cyan
                severityLevel = 3
            )
            remainingPct in 35.0..49.99 -> OracleMessage(
                quote = "Halfway through the money. How far into the month are we? That math better be mathing. 🤔",
                indicatorColor = Color(0xFFF59E0B), // Amber
                severityLevel = 4
            )
            remainingPct in 20.0..34.99 -> OracleMessage(
                quote = "Your wallet is SWEATING. Tell your friends you're on a 'spiritual fast' this weekend. 😅",
                indicatorColor = Color(0xFFF97316), // Orange / Warm Orange
                severityLevel = 5
            )
            remainingPct in 10.0..19.99 -> OracleMessage(
                quote = "Dangerously close to broke. Rice at home. Atta at home. Dignity? Also at home. 😬",
                indicatorColor = Color(0xFFFF2D55), // Pinkish Danger Red
                severityLevel = 6
            )
            remainingPct in 0.01..9.99 -> OracleMessage(
                quote = "MAYDAY MAYDAY. Step away from Swiggy. I repeat, step AWAY from Swiggy. 🚨",
                indicatorColor = Color(0xFFFF2D55), // Red Neon
                severityLevel = 7
            )
            else -> OracleMessage(
                quote = "Budget has LEFT THE CHAT. Your wallet needs CPR and a priest. ☠️",
                indicatorColor = Color(0xFFFF2D55), // Pure Red
                severityLevel = 8
            )
        }
    }
}
