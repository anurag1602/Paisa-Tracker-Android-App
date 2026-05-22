package com.example.presentation.screen.settings

import android.app.TimePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presentation.components.CardStroke
import com.example.ui.theme.PaisaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    var editName by remember { mutableStateOf("") }
    var editBudget by remember { mutableStateOf("") }

    // Alert dialog states
    var showEraseDialog by remember { mutableStateOf(false) }
    var showPinSetupDialog by remember { mutableStateOf(false) }
    var registerPinInput by remember { mutableStateOf("") }

    // Sync initial state once loaded
    LaunchedEffect(state.username, state.monthlyBudget) {
        if (state.username.isNotEmpty()) {
            editName = state.username
            editBudget = state.monthlyBudget.toInt().toString()
        }
    }

    LaunchedEffect(state.dataCleared) {
        if (state.dataCleared) {
            Toast.makeText(context, "All memory repositories destroyed.", Toast.LENGTH_SHORT).show()
            onNavigateToLogin()
        }
    }

    val selectJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            viewModel.importExpensesFromJson(
                context = context,
                uri = uri,
                onSuccess = { count ->
                    Toast.makeText(context, "Successfully migrated $count expenses!", Toast.LENGTH_LONG).show()
                },
                onError = { error ->
                    Toast.makeText(context, "Migration Error: $error", Toast.LENGTH_LONG).show()
                }
            )
        }
    }

    val accentColor = MaterialTheme.colorScheme.primary

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(PaisaColors.BackgroundPrimary),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "SYSTEM CONTROL PANEL",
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(PaisaColors.BackgroundPrimary)
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile & Budget Inputs
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
                    border = CardStroke(1.dp, PaisaColors.BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = null, tint = accentColor)
                            Text(
                                text = "OPERATOR PROFILE",
                                style = MaterialTheme.typography.labelSmall,
                                color = PaisaColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedTextField(
                            value = editName,
                            onValueChange = {
                                editName = it
                                viewModel.updateUsername(it)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("Code Name Override", color = PaisaColors.TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = PaisaColors.BorderSubtle
                            ),
                            singleLine = true
                        )

                        OutlinedTextField(
                            value = editBudget,
                            onValueChange = {
                                val cleanDigits = it.filter { ch -> ch.isDigit() }
                                editBudget = cleanDigits
                                val cleanVal = cleanDigits.toDoubleOrNull() ?: 0.0
                                if (cleanVal > 0.0) {
                                    viewModel.updateBudget(cleanVal)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            prefix = { Text("₹ ", color = accentColor) },
                            label = { Text("Monthly Threshold update", color = PaisaColors.TextMuted) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accentColor,
                                unfocusedBorderColor = PaisaColors.BorderSubtle
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                    }
                }
            }

            // Theme Custom Accent selector
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
                    border = CardStroke(1.dp, PaisaColors.BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Palette, contentDescription = null, tint = accentColor)
                            Text(
                                text = "CYBER GLOW THEME VARIATIONS",
                                style = MaterialTheme.typography.labelSmall,
                                color = PaisaColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("Amber", "Cyan", "Purple", "Green").forEach { themeName ->
                                val isSelected = state.selectedAccent == themeName
                                val btnColor = when (themeName) {
                                    "Cyan" -> PaisaColors.Cyan
                                    "Purple" -> Color(0xFF8B5CF6)
                                    "Green" -> PaisaColors.NeonGreen
                                    else -> PaisaColors.Amber
                                }
                                val bg = if (isSelected) btnColor.copy(alpha = 0.2f) else PaisaColors.BackgroundCard2
                                val borderGlow = if (isSelected) btnColor else PaisaColors.BorderSubtle

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(bg)
                                        .clickable { viewModel.updateAccent(themeName) }
                                        .border(CardStroke(1.dp, borderGlow), RoundedCornerShape(8.dp))
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = themeName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isSelected) Color.White else PaisaColors.TextSecondary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Notifications schedule reminders settings
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
                    border = CardStroke(1.dp, PaisaColors.BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Notifications, contentDescription = null, tint = accentColor)
                            Text(
                                text = "SCHEDULING NOTIFICATIONS",
                                style = MaterialTheme.typography.labelSmall,
                                color = PaisaColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Daily Logger Reminder Prompt",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PaisaColors.TextPrimary
                            )
                            Switch(
                                checked = state.dailyReminderEnabled,
                                onCheckedChange = { viewModel.setReminderEnabled(it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                            )
                        }

                        if (state.dailyReminderEnabled) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(PaisaColors.BackgroundCard2)
                                    .clickable {
                                        TimePickerDialog(
                                            context,
                                            { _, hourOfDay, minute ->
                                                viewModel.setReminderTime(hourOfDay, minute)
                                            },
                                            state.reminderHour,
                                            state.reminderMinute,
                                            true
                                        ).show()
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "REMINDER SCHEDULE TIME",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PaisaColors.TextSecondary
                                )
                                Text(
                                    text = "%02d:%02d".format(state.reminderHour, state.reminderMinute),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = accentColor
                                )
                            }
                        }
                    }
                }
            }

            // Biometric / PIN Lock Settings Row
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
                    border = CardStroke(1.dp, PaisaColors.BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = accentColor)
                            Text(
                                text = "ACCESSIBILITY LOCK GATES",
                                style = MaterialTheme.typography.labelSmall,
                                color = PaisaColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        val hasPin = !state.passcodePin.isNullOrBlank()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Device PIN Lock Protection",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PaisaColors.TextPrimary
                                )
                                if (hasPin) {
                                    Text(
                                        text = "🔒 Protection ACTIVE",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = PaisaColors.NeonGreen
                                    )
                                }
                            }
                            
                            Switch(
                                checked = hasPin,
                                onCheckedChange = { toggle ->
                                    if (toggle) {
                                        showPinSetupDialog = true
                                    } else {
                                        viewModel.setPasscodePin(null)
                                    }
                                },
                                colors = SwitchDefaults.colors(checkedThumbColor = accentColor)
                            )
                        }
                    }
                }
            }

            // Native Data Export sharing logic block
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
                    border = CardStroke(1.dp, PaisaColors.BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = accentColor)
                            Text(
                                text = "EXPORT LOGS METRICS",
                                style = MaterialTheme.typography.labelSmall,
                                color = PaisaColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Export local database contents natively as a raw structured CSV sheet to share or audit.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PaisaColors.TextMuted,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        Button(
                            onClick = { viewModel.exportToCsv(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "GENERATE CSV ARCHIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }

            // JSON Import block for web app migrations
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
                    border = CardStroke(1.dp, PaisaColors.BorderSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Upload, contentDescription = null, tint = accentColor)
                            Text(
                                text = "IMPORT WEB EXPENSES",
                                style = MaterialTheme.typography.labelSmall,
                                color = PaisaColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Migrate your expenses from the web app instantly. Select a exported JSON file containing expense lists.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PaisaColors.TextMuted,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )

                        Button(
                            onClick = { selectJsonLauncher.launch("application/json") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Upload, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "CHOOSE JSON EXPORT FILE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.Black
                                )
                            }
                        }
                    }
                }
            }

            // Dangerous hard system erasure settings
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
                    border = CardStroke(1.dp, PaisaColors.Danger.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = PaisaColors.Danger)
                            Text(
                                text = "DANGER DESTRUCTION MATRIX",
                                style = MaterialTheme.typography.labelSmall,
                                color = PaisaColors.Danger,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Text(
                            text = "Irreversibly wipe all session descriptors, monthly parameters, budget logs, and impulse secured lockers from device storage.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PaisaColors.TextMuted
                        )

                        Button(
                            onClick = { showEraseDialog = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = PaisaColors.Danger)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "ERASE LIFE MATRIX DATA",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }

    // Set Up Security PIN Modal Dialog
    if (showPinSetupDialog) {
        AlertDialog(
            onDismissRequest = { showPinSetupDialog = false },
            containerColor = PaisaColors.BackgroundCard,
            title = {
                Text(
                    text = "REGISTER SECURITY PIN",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = PaisaColors.TextPrimary,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Establish a numeric 4-digit lockout code gate PIN.",
                        fontSize = 12.sp,
                        color = PaisaColors.TextSecondary
                    )
                    OutlinedTextField(
                        value = registerPinInput,
                        onValueChange = { input ->
                            registerPinInput = input.filter { it.isDigit() }.take(4)
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = PaisaColors.BorderSubtle
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (registerPinInput.length == 4) {
                            viewModel.setPasscodePin(registerPinInput)
                            showPinSetupDialog = false
                            registerPinInput = ""
                        }
                    },
                    enabled = registerPinInput.length == 4
                ) {
                    Text("DEPLOY LOCK", color = accentColor)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showPinSetupDialog = false
                    registerPinInput = ""
                }) {
                    Text("CANCEL", color = PaisaColors.TextMuted)
                }
            }
        )
    }

    // Erase confirmation alert Dialog
    if (showEraseDialog) {
        AlertDialog(
            onDismissRequest = { showEraseDialog = false },
            containerColor = PaisaColors.BackgroundCard,
            title = {
                Text(
                    text = "HARD DATA DESTRUCT DETECTED",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    color = PaisaColors.Danger,
                    fontSize = 16.sp
                )
            },
            text = {
                Text(
                    text = "Are you absolutely state-certain? This operation deletes both databases and preferences blocks. There is absolutely NO backup.",
                    fontSize = 13.sp,
                    color = PaisaColors.TextPrimary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearAllData()
                    showEraseDialog = false
                }) {
                    Text("EXECUTE DESTRUCTION", color = PaisaColors.Danger, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEraseDialog = false }) {
                    Text("DISMISS", color = PaisaColors.TextSecondary)
                }
            }
        )
    }
}

// Border Stroke builder imports inside layout helpers
@Composable
fun PaisaColors.BorderDefault(): Color {
    return PaisaColors.BorderSubtle
}

@Composable
fun PaisaColors.BorderSubtleColor(): Color {
    return PaisaColors.BorderSubtle
}

val PaisaColors.BorderSubtle: Color get() = Color(0xFF1E293B)
val PaisaColors.BorderDefault: Color get() = Color(0xFF334155)
