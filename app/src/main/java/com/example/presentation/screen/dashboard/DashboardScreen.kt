package com.example.presentation.screen.dashboard

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Expense
import com.example.domain.model.ExpenseCategory
import com.example.domain.model.SpendingMood
import com.example.presentation.components.BudgetProgressBar
import com.example.presentation.components.EmptyState
import com.example.presentation.components.ExpenseListItem
import com.example.presentation.components.MetricCard
import com.example.presentation.components.OracleBanner
import com.example.presentation.components.StreakBadge
import com.example.presentation.utils.CurrencyFormatter
import com.example.ui.theme.PaisaColors
import com.example.presentation.screen.login.IndianMoneyPulseLogo
import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onNavigateToSettings: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Bottom Sheet State for Logging Expenses
    var showBottomSheet by remember { mutableStateOf(false) }

    // Floating local notifications or errors
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // Authentication passcode gate
    if (state.showPasscodeGate && state.passcodePin != null) {
        PasscodeGateScreen(
            state.passcodePin ?: "",
            onSuccess = { viewModel.bypassAuth() }
        )
    } else {
        Scaffold(
            modifier = modifier
                .fillMaxSize()
                .background(PaisaColors.BackgroundPrimary),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showBottomSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.Black,
                    shape = CircleShape,
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Quick Add Transaction"
                    )
                }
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
                val accentColor = MaterialTheme.colorScheme.primary
                
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(PaisaColors.BackgroundPrimary)
                        .padding(innerPadding)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header Row Section
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "OP_SESSION_LIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Hey, ${state.username} 👋",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = PaisaColors.TextPrimary
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StreakBadge(streak = state.streak)
                                IconButton(
                                    onClick = onNavigateToSettings,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(PaisaColors.BackgroundCard)
                                        .size(36.dp)
                                        .border(1.dp, PaisaColors.BorderSubtle, CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Settings Icon",
                                        tint = PaisaColors.TextPrimary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Sassy oracle banner message
                    state.oracleMessage?.let { oracle ->
                        item {
                            OracleBanner(oracleMessage = oracle)
                        }
                    }

                    // Metrics Dashboard Cards
                    state.budgetSummary?.let { summary ->
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    MetricCard(
                                        title = "Total Budget",
                                        value = summary.salary,
                                        subtitle = "Monthly Threshold",
                                        accentColor = PaisaColors.Cyan,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricCard(
                                        title = "Spent Log",
                                        value = summary.totalSpent,
                                        subtitle = "${summary.expenseCount} entries archived",
                                        accentColor = PaisaColors.Danger,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                MetricCard(
                                    title = "Remaining Balance",
                                    value = summary.remaining,
                                    subtitle = "Burn rate: ₹${summary.dailyBurnRate.toInt()}/day",
                                    accentColor = if (summary.remaining > (summary.salary * 0.2)) PaisaColors.NeonGreen else PaisaColors.Danger
                                )
                            }
                        }

                        // Progress Linear Gauge
                        item {
                            BudgetProgressBar(
                                summary = summary,
                                accentColor = accentColor
                            )
                        }
                    }

                    // Recent logs overview list
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "RECENT MEMORY REGISTRY",
                                style = MaterialTheme.typography.labelSmall,
                                color = PaisaColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "VIEW REGISTRY →",
                                style = MaterialTheme.typography.labelSmall,
                                color = accentColor,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onNavigateToHistory() }
                            )
                        }
                    }

                    if (state.recentExpenses.isEmpty()) {
                        item {
                            EmptyState(message = "Session memory empty. Tap the '+' action FAB to execute a transaction logger.")
                        }
                    } else {
                        items(state.recentExpenses, key = { it.id }) { expense ->
                            ExpenseListItem(
                                expense = expense,
                                onDelete = {
                                    viewModel.deleteExpense(expense)
                                    // Trigger SnackBar with Undo action
                                    coroutineScope.launch {
                                        val result = snackbarHostState.showSnackbar(
                                            message = "${expense.title} purged from database.",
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

        // Add Transaction Modal Bottom Sheet
        if (showBottomSheet) {
            AddExpenseBottomSheet(
                onDismiss = { showBottomSheet = false },
                onAddExpense = { title, amt, cat, date, mood, splits, recurring, recDay, isCash ->
                    viewModel.logExpense(
                        title = title,
                        amount = amt,
                        category = cat,
                        date = date,
                        mood = mood,
                        receiptPath = null,
                        isRecurring = recurring,
                        recurringDay = recDay,
                        splits = splits,
                        isCash = isCash
                    )
                    showBottomSheet = false
                }
            )
        }
    }
}

// SECURE PASSCODE GATE MODAL
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasscodeGateScreen(
    correctPin: String,
    onSuccess: () -> Unit
) {
    var codeInput by remember { mutableStateOf("") }
    var loginError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PaisaColors.BackgroundPrimary)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        IndianMoneyPulseLogo()
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "FINANCIAL SECURITY GATED",
            style = MaterialTheme.typography.labelSmall,
            color = PaisaColors.Danger,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
        Text(
            text = "Enter Device PIN to Deploy Interface",
            style = MaterialTheme.typography.bodyMedium,
            color = PaisaColors.TextPrimary,
            modifier = Modifier.padding(vertical = 12.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = codeInput,
            onValueChange = { input ->
                val digits = input.filter { it.isDigit() }.take(4)
                codeInput = digits
                if (digits.length == 4) {
                    if (digits == correctPin) {
                        onSuccess()
                    } else {
                        loginError = true
                        codeInput = ""
                    }
                }
            },
            singleLine = true,
            modifier = Modifier.width(180.dp),
            textStyle = MaterialTheme.typography.displayMedium.copy(
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (loginError) PaisaColors.Danger else PaisaColors.Cyan,
                unfocusedBorderColor = PaintBorderColor()
            ),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        if (loginError) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "ACCESS DEVIATION: PIN INVALID",
                color = PaisaColors.Danger,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
fun PaintBorderColor(): Color {
    return PaisaColors.TextDark
}

// ADD TRANSACTION BOTTOM SHEET VIEW
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseBottomSheet(
    onDismiss: () -> Unit,
    onAddExpense: (
        title: String,
        amount: Double,
        category: ExpenseCategory,
        date: LocalDate,
        mood: SpendingMood?,
        splits: Int,
        isRecurring: Boolean,
        recurringDay: Int?,
        isCash: Boolean
    ) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var selectedMood by remember { mutableStateOf<SpendingMood?>(null) }
    
    var isCash by remember { mutableStateOf(false) }

    // Splitting states
    var splitWithOthers by remember { mutableStateOf(false) }
    var splitCount by remember { mutableIntStateOf(1) }

    // Recurring states
    var isRecurring by remember { mutableStateOf(false) }

    val isInputValid = title.isNotBlank() && (amountText.toDoubleOrNull() ?: 0.0) > 0.0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = PaisaColors.BackgroundCard,
        dragHandle = { BottomSheetDefaults.DragHandle(color = PaisaColors.TextMuted) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "LOG NEW TRANSACTION",
                style = MaterialTheme.typography.titleMedium,
                color = PaisaColors.Cyan,
                fontWeight = FontWeight.Bold
            )

            // Date Picker trigger box
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0F1224))
                    .clickable {
                        val calendar = Calendar.getInstance()
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TRANSACTION DATE",
                    style = MaterialTheme.typography.labelSmall,
                    color = PaisaColors.TextSecondary
                )
                Text(
                    text = selectedDate.format(DateTimeFormatter.ofPattern("dd MMM YYYY")),
                    style = MaterialTheme.typography.labelSmall,
                    color = PaisaColors.Cyan,
                    fontWeight = FontWeight.Bold
                )
            }

            // Input fields
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                modifier = Modifier.fillMaxWidth(),
                prefix = { Text("₹ ", color = PaisaColors.Cyan) },
                label = { Text("Transaction Amount", color = PaisaColors.TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PaisaColors.Cyan,
                    unfocusedBorderColor = PaisaColors.TextDark,
                    cursorColor = PaisaColors.Cyan
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            // Payment Interface Segmented Switch
            Text(
                text = "PAYMENT INTERFACE SOURCE",
                style = MaterialTheme.typography.labelSmall,
                color = PaisaColors.TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Bank/UPI
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (!isCash) PaisaColors.Cyan.copy(alpha = 0.15f) else PaisaColors.BackgroundCard2)
                        .clickable { isCash = false }
                        .border(
                            width = 1.dp,
                            color = if (!isCash) PaisaColors.Cyan else PaisaColors.BorderSubtle,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("⚡", fontSize = 14.sp)
                        Text(
                            text = "BANK / UPI",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (!isCash) Color.White else PaisaColors.TextSecondary,
                            fontWeight = if (!isCash) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }

                // CASH
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isCash) PaisaColors.Amber.copy(alpha = 0.15f) else PaisaColors.BackgroundCard2)
                        .clickable { isCash = true }
                        .border(
                            width = 1.dp,
                            color = if (isCash) PaisaColors.Amber else PaisaColors.BorderSubtle,
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💵", fontSize = 14.sp)
                        Text(
                            text = "HARD CASH",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCash) Color.White else PaisaColors.TextSecondary,
                            fontWeight = if (isCash) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Merchant / Description Details", color = PaisaColors.TextMuted) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PaisaColors.Cyan,
                    unfocusedBorderColor = PaisaColors.TextDark,
                    cursorColor = PaisaColors.Cyan
                ),
                singleLine = true
            )

            // Category Horizontal picker chip rows
            Text(
                text = "SELECT CATEGORY",
                style = MaterialTheme.typography.labelSmall,
                color = PaisaColors.TextSecondary
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ExpenseCategory.values().forEach { category ->
                    val isSelected = selectedCategory == category
                    val chipColor = if (isSelected) Color(category.colour) else PaisaColors.BackgroundCard2
                    val border = if (isSelected) BorderStroke(1.dp, Color(category.colour)) else BorderStroke(1.dp, PaisaColors.BorderSubtle)
                    
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(chipColor)
                            .clickable { selectedCategory = category }
                            .border(border, RoundedCornerShape(10.dp))
                            .padding(horizontal = 14.dp, vertical = 8.dp)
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

            // Spending emotion / mood assessment
            Text(
                text = "HOW DO YOU FEEL ABOUT THIS PURCHASE?",
                style = MaterialTheme.typography.labelSmall,
                color = PaisaColors.TextSecondary
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpendingMood.values().forEach { mood ->
                    val isSelected = selectedMood == mood
                    val moodTextMap = when (mood) {
                        SpendingMood.GOOD -> "😊 Good"
                        SpendingMood.NEUTRAL -> "😐 Neutral"
                        SpendingMood.REGRET -> "😬 Regret"
                    }
                    val moodColor = when (mood) {
                        SpendingMood.GOOD -> PaisaColors.NeonGreen
                        SpendingMood.NEUTRAL -> PaisaColors.TextSecondary
                        SpendingMood.REGRET -> PaisaColors.Danger
                    }
                    val chipBackground = if (isSelected) moodColor.copy(alpha = 0.25f) else PaisaColors.BackgroundCard2

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(chipBackground)
                            .clickable { selectedMood = if (isSelected) null else mood }
                            .border(
                                width = 1.dp,
                                color = if (isSelected) moodColor else PaisaColors.BorderSubtle,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = moodTextMap,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) Color.White else PaisaColors.TextSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            // Group expense / split feature toggle with auto calculations
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "👥 Split Transaction?",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PaisaColors.TextSecondary
                    )
                }
                Switch(
                    checked = splitWithOthers,
                    onCheckedChange = { splitWithOthers = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = PaisaColors.Cyan)
                )
            }

            if (splitWithOthers) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Number of operators in shares:",
                        style = MaterialTheme.typography.bodySmall,
                        color = PaisaColors.TextMuted
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(onClick = { if (splitCount > 1) splitCount-- }) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease count", tint = PaisaColors.TextPrimary)
                        }
                        Text(
                            text = "$splitCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = PaisaColors.TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(onClick = { if (splitCount < 10) splitCount++ }) {
                            Icon(Icons.Default.Add, contentDescription = "Increase count", tint = PaisaColors.TextPrimary)
                        }
                    }
                }

                // Auto division calculation message
                val doubleAmt = amountText.toDoubleOrNull() ?: 0.0
                if (doubleAmt > 0.0) {
                    val share = doubleAmt / splitCount
                    Text(
                        text = "Your computational split share will log as ₹${share.toInt()} of ₹${doubleAmt.toInt()}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PaisaColors.NeonGreen,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Recurring items toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🔄 This repeats monthly",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PaisaColors.TextSecondary
                )
                Switch(
                    checked = isRecurring,
                    onCheckedChange = { isRecurring = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = PaisaColors.Cyan)
                )
            }

            // Execute logging CTA button
            Spacer(modifier = Modifier.height(6.dp))
            Button(
                onClick = {
                    val amt = amountText.toDoubleOrNull() ?: 0.0
                    onAddExpense(
                        title,
                        amt,
                        selectedCategory,
                        selectedDate,
                        selectedMood,
                        if (splitWithOthers) splitCount else 1,
                        isRecurring,
                        if (isRecurring) selectedDate.dayOfMonth else null,
                        isCash
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(8.dp)),
                enabled = isInputValid,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PaisaColors.Cyan,
                    disabledContainerColor = PaisaColors.TextDark
                )
            ) {
                Text(
                    text = "[ EXECUTE TRANSACTION ]",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isInputValid) Color.Black else PaisaColors.TextSecondary,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
