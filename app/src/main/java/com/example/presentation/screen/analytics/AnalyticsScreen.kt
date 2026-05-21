package com.example.presentation.screen.analytics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ExpenseCategory
import com.example.presentation.components.EmptyState
import com.example.presentation.utils.CurrencyFormatter
import com.example.ui.theme.PaisaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    viewModel: AnalyticsViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(PaisaColors.BackgroundPrimary),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "DNA INTELLIGENCE",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        ),
                        color = PaisaColors.TextPrimary
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back back",
                            tint = PaisaColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PaisaColors.BackgroundPrimary
                )
            )
        }
    ) { innerPadding ->
        if (state.loading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PaisaColors.BackgroundPrimary),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PaisaColors.BackgroundPrimary)
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Section: Donut Share Chart
                item {
                    Text(
                        text = "SPENDING CATEGORY BREAKDOWN",
                        style = MaterialTheme.typography.labelSmall,
                        color = PaisaColors.TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (state.monthBreakdown.isEmpty()) {
                        EmptyState(message = "No data registered inside current selection month frame to render donut segmentation.")
                    } else {
                        DonutChartCard(breakdownList = state.monthBreakdown)
                    }
                }

                // Section: Segmented Financial DNA Bars
                if (state.monthBreakdown.isNotEmpty()) {
                    item {
                        Text(
                            text = "FINANCIAL DNA METRICS",
                            style = MaterialTheme.typography.labelSmall,
                            color = PaisaColors.TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FinancialDnaWidget(breakdownList = state.monthBreakdown)
                    }
                }

                // Section: 6 Months Trend Column Bars Chart
                item {
                    Text(
                        text = "6-MONTH COMPARISON TREND",
                        style = MaterialTheme.typography.labelSmall,
                        color = PaisaColors.TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MonthlyTrendChartCard(trendList = state.last6MonthsTotals)
                }

                // Section: AI Generated actionable Insights text list
                item {
                    Text(
                        text = "INTELLIGENCE REPORT & DECISIONS",
                        style = MaterialTheme.typography.labelSmall,
                        color = PaisaColors.TextSecondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(state.insights) { insight ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard2),
                        border = BorderStroke(1.dp, PaisaColors.BorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "🧠",
                                fontSize = 24.sp
                            )
                            Text(
                                text = insight,
                                style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                                color = PaisaColors.TextPrimary
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }
    }
}

// NATIVE CUSTOM DONUT COMPOSABLE VISUAL CHART CARD
@Composable
fun DonutChartCard(
    breakdownList: List<CategoryBreakdownItem>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
        border = BorderStroke(1.dp, PaisaColors.BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Draw circle segments on Canvas
            Box(
                modifier = Modifier
                    .size(160.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 32.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val sizeRect = Size(diameter, diameter)
                    val offset = strokeWidth / 2f
                    val rectOffset = Offset(offset, offset)
                    
                    var startAngle = -90f
                    breakdownList.forEach { item ->
                        val sweep = (item.percentage.toFloat() / 100f) * 360f
                        drawArc(
                            color = Color(item.category.colour),
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = rectOffset,
                            size = sizeRect,
                            style = Stroke(width = strokeWidth)
                        )
                        startAngle += sweep
                    }
                }

                // Internal text for total summation center gauge
                val totalSpentSum = breakdownList.sumOf { it.amount }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "TOTAL SPENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = PaisaColors.TextSecondary,
                        fontSize = 9.sp
                    )
                    Text(
                        text = CurrencyFormatter.formatCompact(totalSpentSum),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = PaisaColors.TextPrimary
                    )
                }
            }

            // Bottom dynamic segmented Legend list
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                breakdownList.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(Color(item.category.colour))
                            )
                            Text(
                                text = "${item.category.emoji} ${item.category.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = PaisaColors.TextPrimary
                            )
                        }

                        Text(
                            text = "${CurrencyFormatter.format(item.amount)} (${item.percentage.toInt()}%)",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = PaisaColors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}

// STYLISH SEGMENTED COMPARATIVE VERTICAL BARS CHART
@Composable
fun MonthlyTrendChartCard(
    trendList: List<MonthTotalItem>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
        border = BorderStroke(1.dp, PaisaColors.BorderSubtle)
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val maxSpentSum = trendList.maxOfOrNull { it.total } ?: 1.0
            val maxChartVal = maxOf(maxSpentSum, 5000.0)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                trendList.forEach { item ->
                    val fraction = if (maxChartVal > 0.0) (item.total / maxChartVal).toFloat() else 0f
                    // Ensure subtle visibility for tiny entries
                    val constrainedFraction = maxOf(0.04f, fraction)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        Text(
                            text = CurrencyFormatter.formatCompact(item.total),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = PaisaColors.TextSecondary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxHeight(constrainedFraction)
                                .width(12.dp)
                                .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                .background(MaterialTheme.colorScheme.primary)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = item.monthName,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                            color = PaisaColors.TextMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

// TACTICAL SEGMENTED DNA VERTICAL COMPRESSION BARS
@Composable
fun FinancialDnaWidget(
    breakdownList: List<CategoryBreakdownItem>,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
        border = BorderStroke(1.dp, PaisaColors.BorderSubtle)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            breakdownList.take(5).forEach { item ->
                // Linear DNA segments
                val segmentCount = (item.percentage.toFloat() / 10f).toInt().coerceIn(1, 10)
                
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${item.percentage.toInt()}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = Color(item.category.colour),
                        fontWeight = FontWeight.Bold
                    )
                    
                    // Segmented compression stack
                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        for (i in 10 downTo 1) {
                            val activeVal = i <= segmentCount
                            val colorSeg = if (activeVal) Color(item.category.colour) else PaisaColors.TextDark
                            val glowMod = if (activeVal && i == segmentCount) {
                                Modifier.border(1.dp, Color(item.category.colour), RoundedCornerShape(2.dp))
                            } else Modifier

                            Box(
                                modifier = Modifier
                                    .size(width = 24.dp, height = 4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(colorSeg)
                                    .then(glowMod)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = item.category.emoji,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
