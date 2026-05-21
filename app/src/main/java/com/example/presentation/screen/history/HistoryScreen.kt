package com.example.presentation.screen.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ExpenseCategory
import com.example.presentation.components.EmptyState
import com.example.presentation.components.ExpenseListItem
import com.example.presentation.utils.CurrencyFormatter
import com.example.ui.theme.PaisaColors
import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    viewModel: HistoryViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(PaisaColors.BackgroundPrimary),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "MEMORY REGISTRY",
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
                            contentDescription = "Navigate back",
                            tint = PaisaColors.TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PaisaColors.BackgroundPrimary
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PaisaColors.BackgroundPrimary)
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Search field
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = { viewModel.onSearchQueryChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search logs description...", color = PaisaColors.TextMuted) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search icon",
                            tint = PaisaColors.TextSecondary
                        )
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear",
                                    tint = PaisaColors.TextSecondary
                                )
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = PaisaColors.TextDark,
                        cursorColor = MaterialTheme.colorScheme.primary
                    ),
                    singleLine = true
                )

                // Selected selection summation banner card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard2),
                    border = CardStroke(1.dp, PaisaColors.BorderSubtle)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "SELECTION SUMMATION",
                                style = MaterialTheme.typography.labelSmall,
                                color = PaisaColors.TextSecondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = state.selectedMonthKey,
                                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Text(
                            text = "-${CurrencyFormatter.format(state.totalInSelection)}",
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 20.sp,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold
                            ),
                            color = PaisaColors.Danger
                        )
                    }
                }

                // Month Filter horizontal scrollable chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    state.monthKeysList.forEach { monthKey ->
                        val isSelected = state.selectedMonthKey == monthKey
                        val bg = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f) else PaisaColors.BackgroundCard
                        val border = if (isSelected) MaterialTheme.colorScheme.primary else PaisaColors.BorderSubtle
                        val fontColor = if (isSelected) MaterialTheme.colorScheme.primary else PaisaColors.TextSecondary

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(bg)
                                .clickable { viewModel.onMonthSelect(monthKey) }
                                .border(BorderStroke(1.dp, border), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = monthKey,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = fontColor
                            )
                        }
                    }
                }

                // Category selection horizontal filtering
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // "ALL" Category Chip filter
                    val isAllSelected = state.selectedCategory == null
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isAllSelected) PaisaColors.Cyan.copy(alpha = 0.15f) else PaisaColors.BackgroundCard)
                            .clickable { viewModel.onCategorySelect(null) }
                            .border(
                                BorderStroke(1.dp, if (isAllSelected) PaisaColors.Cyan else PaisaColors.BorderSubtle),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "📦 ALL REGISTER",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isAllSelected) PaisaColors.Cyan else PaisaColors.TextSecondary,
                            fontWeight = if (isAllSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }

                    ExpenseCategory.values().forEach { category ->
                        val isSelected = state.selectedCategory == category
                        val catColor = Color(category.colour)
                        val chipBg = if (isSelected) catColor.copy(alpha = 0.15f) else PaisaColors.BackgroundCard
                        val border = if (isSelected) catColor else PaisaColors.BorderSubtle

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(chipBg)
                                .clickable { viewModel.onCategorySelect(category) }
                                .border(BorderStroke(1.dp, border), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "${category.emoji} ${category.name}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) Color.White else PaisaColors.TextSecondary,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }

                // Grouped Lazy Column Chronological View
                if (state.groupedExpenses.isEmpty()) {
                    EmptyState(message = "No matching expenses logged in selection frame database archive.")
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        state.groupedExpenses.forEach { (date, dayExpenses) ->
                            val fullDateTitle = date.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy"))
                            val dayTotal = dayExpenses.sumOf { it.amount }

                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 10.dp, bottom = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = fullDateTitle.uppercase(),
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = PaisaColors.TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "₹${dayTotal.toInt()}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = PaisaColors.TextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            items(dayExpenses, key = { it.id }) { expense ->
                                ExpenseListItem(
                                    expense = expense,
                                    onDelete = {
                                        viewModel.deleteExpense(expense)
                                        // SnackBar UNDO activation
                                        coroutineScope.launch {
                                            val result = snackbarHostState.showSnackbar(
                                                message = "${expense.title} purged.",
                                                actionLabel = "UNDO",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                viewModel.undoDelete()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                        
                        item {
                            Spacer(modifier = Modifier.height(30.dp))
                        }
                    }
                }
            }
        }
    }
}

// Utility styling imports inside helper compose
@Composable
fun CardStroke(width: androidx.compose.ui.unit.Dp, color: Color): androidx.compose.foundation.BorderStroke {
    return androidx.compose.foundation.BorderStroke(width, color)
}
