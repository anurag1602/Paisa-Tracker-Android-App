package com.example.presentation.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.BudgetSummary
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.domain.model.ImpulseItem
import com.example.domain.model.SpendingMood
import com.example.domain.usecase.OracleMessage
import com.example.presentation.utils.CurrencyFormatter
import com.example.ui.theme.PaisaColors
import kotlinx.coroutines.delay
import java.time.format.DateTimeFormatter
import kotlin.random.Random

// STREAK BADGE WITH CYBER GLOW
@Composable
fun StreakBadge(
    streak: Int,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color.Black)
            .border(
                width = 1.dp,
                color = if (streak > 0) PaisaColors.Amber.copy(alpha = alpha) else PaisaColors.TextMuted,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (streak > 0) "🔥 $streak DAYS CLEAN" else "💤 NO STREAK",
            color = if (streak > 0) PaisaColors.Amber else PaisaColors.TextSecondary,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                shadow = if (streak > 0) Shadow(
                    color = PaisaColors.Amber,
                    offset = Offset(0f, 0f),
                    blurRadius = 8f
                ) else null
            )
        )
    }
}

// METRIC CARD WITH LIVE GRAPHICS
@Composable
fun MetricCard(
    title: String,
    value: Double,
    subtitle: String,
    accentColor: Color,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var animatedValue by remember { mutableStateOf(0.0) }
    
    // Count up animation
    LaunchedEffect(value) {
        val startVal = animatedValue
        val diff = value - startVal
        val duration = 800L
        val steps = 20
        for (i in 1..steps) {
            delay(duration / steps)
            animatedValue = startVal + (diff * (i.toDouble() / steps))
        }
        animatedValue = value
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(110.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        colors = CardDefaults.cardColors(
            containerColor = PaisaColors.BackgroundCard
        ),
        border = CardStroke(1.dp, accentColor.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = PaisaColors.TextSecondary
                )
                // Small indicator dot
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }

            Text(
                text = CurrencyFormatter.format(animatedValue),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 22.sp,
                    shadow = Shadow(
                        color = accentColor.copy(alpha = 0.2f),
                        blurRadius = 6f
                    )
                ),
                color = PaisaColors.TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = PaisaColors.TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// BUDGET PROGRESS BAR
@Composable
fun BudgetProgressBar(
    summary: BudgetSummary,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    val consumedPercentage = if (summary.salary > 0.0) {
        minOf(100.0, ((summary.salary - summary.remaining) / summary.salary) * 100.0)
    } else {
        0.0
    }

    val animatedProgress by animateFloatAsState(
        targetValue = (consumedPercentage / 100.0).toFloat(),
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "progress"
    )

    val progressColor = when {
        consumedPercentage > 85.0 -> PaisaColors.Danger
        consumedPercentage > 50.0 -> PaisaColors.Amber
        else -> PaisaColors.NeonGreen
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "BUDGET DEPLETION",
                style = MaterialTheme.typography.labelSmall,
                color = PaisaColors.TextSecondary
            )
            Text(
                text = "${consumedPercentage.toInt()}% CONSUMED",
                style = MaterialTheme.typography.labelSmall,
                color = progressColor,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Cyber themed progress bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color(0xFF0F1224))
                .border(1.dp, accentColor.copy(alpha = 0.1f), RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = animatedProgress)
                    .clip(RoundedCornerShape(3.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(progressColor.copy(alpha = 0.6f), progressColor)
                        )
                    )
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        if (summary.salary > 0.0) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Bank Spent: ₹${CurrencyFormatter.formatCompact(summary.totalSpent)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PaisaColors.TextMuted
                )
                Text(
                    text = "Bank Left: ₹${CurrencyFormatter.formatCompact(summary.remaining)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PaisaColors.TextSecondary
                )
            }
        }

        // Beautiful Cash spent badge indicator row
        if (summary.totalCashSpent > 0.0) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(PaisaColors.Amber.copy(alpha = 0.08f))
                    .border(1.dp, PaisaColors.Amber.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("💵", fontSize = 12.sp)
                    Text(
                        text = "Separate Pocket Cash Spent",
                        style = MaterialTheme.typography.bodySmall,
                        color = PaisaColors.Amber,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "₹${CurrencyFormatter.format(summary.totalCashSpent)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = PaisaColors.Amber,
                    fontWeight = FontWeight.Bold,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                )
            }
        }
    }
}

// SASSY ORACLE BANNER WITH TYPEWRITER EFFECT
@Composable
fun OracleBanner(
    oracleMessage: OracleMessage,
    modifier: Modifier = Modifier
) {
    var typedText by remember { mutableStateOf("") }

    LaunchedEffect(oracleMessage.quote) {
        typedText = ""
        val fullQuote = oracleMessage.quote
        for (i in 1..fullQuote.length) {
            typedText = fullQuote.substring(0, i)
            delay(15L) // Typewriter speed
        }
    }

    val containerBorderGlow = oracleMessage.indicatorColor.copy(alpha = 0.15f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(PaisaColors.BackgroundCard2)
            .border(1.dp, containerBorderGlow, RoundedCornerShape(12.dp))
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Heartbeat status dot
            val infiniteTransition = rememberInfiniteTransition(label = "heartbeat")
            val dotAlpha by infiniteTransition.animateFloat(
                initialValue = 0.3f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(800, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "beat"
            )

            Box(
                modifier = Modifier
                    .size(8.dp)
                    .offset(y = 5.dp)
                    .clip(CircleShape)
                    .background(oracleMessage.indicatorColor.copy(alpha = dotAlpha))
                    .border(1.dp, oracleMessage.indicatorColor, CircleShape)
            )

            Column {
                Text(
                    text = "ORACLE_COMMENTARY [v3.5]",
                    style = MaterialTheme.typography.labelSmall,
                    color = oracleMessage.indicatorColor,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = typedText,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 18.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace
                    ),
                    color = PaisaColors.TextPrimary
                )
            }
        }
    }
}

// EXPENSE LIST ITEM WITH MOOD SUPPORT & DELETE INDICATOR
@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ExpenseListItem(
    expense: Expense,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = PaisaColors.BackgroundCard2
        ),
        shape = RoundedCornerShape(10.dp),
        border = CardStroke(1.dp, PaisaColors.BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // Category emoji circular frame
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0F1224)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = expense.category.emoji,
                        fontSize = 20.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = expense.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                            color = PaisaColors.TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (expense.isRecurring) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "🔄",
                                fontSize = 11.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = expense.category.name,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = PaisaColors.TextSecondary
                        )

                        // ⚡ UPI OR 💵 CASH Badge
                        if (expense.isCash) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(PaisaColors.Amber.copy(alpha = 0.15f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "💵 CASH",
                                    fontSize = 9.sp,
                                    color = PaisaColors.Amber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(PaisaColors.Cyan.copy(alpha = 0.15f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "⚡ UPI/BANK",
                                    fontSize = 9.sp,
                                    color = PaisaColors.Cyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        expense.mood?.let { mood ->
                            val moodEmoji = when (mood) {
                                SpendingMood.GOOD -> "😊 Good"
                                SpendingMood.NEUTRAL -> "😐 Neutral"
                                SpendingMood.REGRET -> "😬 Regret"
                            }
                            val moodColor = when (mood) {
                                SpendingMood.GOOD -> PaisaColors.NeonGreen
                                SpendingMood.NEUTRAL -> PaisaColors.TextSecondary
                                SpendingMood.REGRET -> PaisaColors.Danger
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(moodColor.copy(alpha = 0.1f))
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = moodEmoji,
                                    fontSize = 10.sp,
                                    color = moodColor,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "-${CurrencyFormatter.format(expense.amount)}",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = PaisaColors.TextPrimary
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete expense",
                        tint = PaisaColors.TextMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// EMPTY STATE GIDGET
@Composable
fun EmptyState(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "📡",
            fontSize = 44.sp,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            ),
            color = PaisaColors.TextSecondary
        )
    }
}

// IMPULSE COOLDOWN TIMER GRAPHIC
@Composable
fun CountdownTimer(
    item: ImpulseItem,
    modifier: Modifier = Modifier
) {
    var msRemaining by remember(item.id) { mutableLongStateOf(item.msRemaining) }

    LaunchedEffect(item.id) {
        while (msRemaining > 0) {
            delay(1000L)
            msRemaining = item.msRemaining
        }
    }

    val pctRemaining = if (item.msRemaining > 0) {
        (msRemaining.toFloat() / (24f * 60f * 60f * 1000f)) * 100f
    } else {
        0f
    }

    val timerColour by animateColorAsState(
        targetValue = when {
            pctRemaining > 66f -> PaisaColors.Travel       // purple
            pctRemaining > 33f -> Color(0xFFF97316)        // orange
            else -> PaisaColors.Danger                      // red
        },
        animationSpec = tween(500),
        label = "timerColor"
    )

    if (msRemaining <= 0) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = modifier
                .clip(RoundedCornerShape(6.dp))
                .background(PaisaColors.NeonGreen.copy(alpha = 0.1f))
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(PaisaColors.NeonGreen)
            )
            Text(
                text = "COOLDOWN COMPLETED (UNLOCKED!)",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = PaisaColors.NeonGreen
            )
        }
    } else {
        Column(modifier = modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = timerColour,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "COOLDOWN ACTIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = timerColour
                    )
                }

                Text(
                    text = formatCountdown(msRemaining),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    ),
                    color = timerColour
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Cooldown progress linear bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF0F1224))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(fraction = pctRemaining / 100f)
                        .clip(RoundedCornerShape(2.dp))
                        .background(timerColour)
                )
            }
        }
    }
}

private fun formatCountdown(ms: Long): String {
    val hours = ms / 3_600_000
    val minutes = (ms % 3_600_000) / 60_000
    val seconds = (ms % 60_000) / 1_000
    return "%02d:%02d:%02d".format(hours, minutes, seconds)
}

// CANVAS DRAWN MONEY SAVED ANIMATION OVERLAY
@Composable
fun MoneySavedAnimation(
    amount: Double,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var animateStart by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        animateStart = true
        delay(2500) // Display 2.5 seconds, then dismiss
        onDismiss()
    }

    val scaleScale by animateFloatAsState(
        targetValue = if (animateStart) 1f else 0.5f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "scale"
    )

    val fadeAlpha by animateFloatAsState(
        targetValue = if (animateStart) 0.95f else 0f,
        animationSpec = tween(500),
        label = "alpha"
    )

    // Particles simulation running in Canvas
    val density = LocalDensity.current
    val particles = remember(density) {
        val dpScaleFactor = with(density) { 1.dp.toPx() }
        List(40) {
            Particle(
                x = Random.nextFloat(),
                y = Random.nextFloat() * -0.5f, // start slightly off-screen
                speed = Random.nextFloat() * 3f + 1f,
                scale = Random.nextFloat() * (8f * dpScaleFactor) + 4f,
                color = when (Random.nextInt(3)) {
                    0 -> PaisaColors.NeonGreen
                    1 -> PaisaColors.Amber
                    else -> PaisaColors.Cyan
                }
            )
        }
    }

    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(animateStart) {
        while (true) {
            delay(16L) // ~60fps
            tick++
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = fadeAlpha))
            .clickable(enabled = false) {}, // absorb clicks
        contentAlignment = Alignment.Center
    ) {
        // Raining particles canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            particles.forEach { p ->
                // Update position
                p.y += p.speed * 0.005f
                if (p.y > 1f) {
                    p.y = 0f
                    p.x = Random.nextFloat()
                }

                // Draw circles or small leaves simulating confetti
                drawCircle(
                    color = p.color,
                    radius = p.scale,
                    center = Offset(p.x * width, p.y * height)
                )
            }
        }

        // Concentrated trophy modal card
        Card(
            modifier = Modifier
                .padding(24.dp)
                .wrapContentSize(),
            colors = CardDefaults.cardColors(
                containerColor = PaisaColors.BackgroundCard
            ),
            shape = RoundedCornerShape(20.dp),
            border = CardStroke(2.dp, PaisaColors.NeonGreen)
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "💰",
                    fontSize = 52.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "MONEY SAVED!",
                    style = MaterialTheme.typography.displayMedium,
                    color = PaisaColors.NeonGreen,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "You successfully skipped non-essential impulses and saved",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PaisaColors.TextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = CurrencyFormatter.format(amount),
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(
                            color = PaisaColors.NeonGreen.copy(alpha = 0.4f),
                            blurRadius = 12f
                        ),
                        fontSize = 32.sp
                    ),
                    color = PaisaColors.TextPrimary,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "They say wealth is what you choose not to buy.",
                    style = MaterialTheme.typography.labelSmall,
                    color = PaisaColors.TextMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private class Particle(
    var x: Float,
    var y: Float,
    val speed: Float,
    val scale: Float,
    val color: Color
)

@Composable
fun dpToPx(): Float {
    return with(LocalDensity.current) { 1.dp.toPx() }
}

// Utility styling for dynamic card borders
@Composable
fun CardStroke(width: Dp, color: Color): BorderStroke {
    return BorderStroke(width, color)
}
