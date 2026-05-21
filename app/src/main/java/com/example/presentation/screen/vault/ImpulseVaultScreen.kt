package com.example.presentation.screen.vault

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.ImpulseItem
import com.example.presentation.components.CardStroke
import com.example.presentation.components.CountdownTimer
import com.example.presentation.components.EmptyState
import com.example.presentation.components.MoneySavedAnimation
import com.example.presentation.utils.CurrencyFormatter
import com.example.ui.theme.PaisaColors
import java.time.Instant
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImpulseVaultScreen(
    viewModel: VaultViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    var insertTitle by remember { mutableStateOf("") }
    var insertAmountText by remember { mutableStateOf("") }
    var fastBypassTestMode by remember { mutableStateOf(false) }

    val isInputValid = insertTitle.isNotBlank() && (insertAmountText.toDoubleOrNull() ?: 0.0) > 0.0

    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(PaisaColors.BackgroundPrimary),
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            "IMPULSE VAULT",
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
                                contentDescription = "Back icon",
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
                // Info banner explaining psychological friction
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard2),
                        border = CardStroke(1.dp, PaisaColors.BorderDefault)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = "Friction Info",
                                tint = PaisaColors.Travel,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "VAULT_TACTICS_CORE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PaisaColors.Travel,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "Lock discretionary triggers in the vault. Cool down for 24 hours. Most buying impulses disappear in 1 day. Check back inside memory to skip & save or execute.",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 16.sp),
                                    color = PaisaColors.TextSecondary
                                )
                            }
                        }
                    }
                }

                // Add to Vault Widget Form Box
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard),
                        border = CardStroke(1.dp, PaisaColors.BorderSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "LOCK BUYING IMPULSES",
                                style = MaterialTheme.typography.labelSmall,
                                color = PaisaColors.TextSecondary,
                                fontWeight = FontWeight.Bold
                            )

                            OutlinedTextField(
                                value = insertTitle,
                                onValueChange = { insertTitle = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = { Text("What do you 'need'? 🤔", color = PaisaColors.TextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PaisaColors.Travel,
                                    unfocusedBorderColor = PaisaColors.TextDark,
                                    cursorColor = PaisaColors.Travel
                                ),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = insertAmountText,
                                onValueChange = { insertAmountText = it.filter { ch -> ch.isDigit() || ch == '.' } },
                                modifier = Modifier.fillMaxWidth(),
                                prefix = { Text("₹ ", color = PaisaColors.Travel) },
                                placeholder = { Text("Estimated Purchase Cost", color = PaisaColors.TextMuted) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PaisaColors.Travel,
                                    unfocusedBorderColor = PaisaColors.TextDark,
                                    cursorColor = PaisaColors.Travel
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                            )

                            // Developer testing fast-bypass cooldown toggle
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "⚡ Speed Cooldown Bypass",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = PaisaColors.TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Locks item for 10 seconds instead of 24 hours to test unlocks",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                                        color = PaisaColors.TextMuted
                                    )
                                }
                                Switch(
                                    checked = fastBypassTestMode,
                                    onCheckedChange = { fastBypassTestMode = it },
                                    colors = SwitchDefaults.colors(checkedThumbColor = PaisaColors.Travel)
                                )
                            }

                            Button(
                                onClick = {
                                    val amt = insertAmountText.toDoubleOrNull() ?: 0.0
                                    viewModel.lockItem(insertTitle, amt, fastBypassTestMode)
                                    insertTitle = ""
                                    insertAmountText = ""
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                enabled = isInputValid,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PaisaColors.Travel,
                                    disabledContainerColor = PaisaColors.TextDark
                                )
                            ) {
                                Text(
                                    text = "[ DEPLOY TO COOLDOWN VAULT ]",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isInputValid) Color.White else PaisaColors.TextSecondary
                                )
                            }
                        }
                    }
                }

                // Active vaulted list section headers
                item {
                    Text(
                        text = "CURRENTLY SECURED IMPULSES",
                        style = MaterialTheme.typography.labelSmall,
                        color = PaisaColors.TextSecondary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                if (state.activeItems.isEmpty()) {
                    item {
                        EmptyState(message = "Vault empty. High financial discipline registers! Maintain locking when discretionary items trigger.")
                    }
                } else {
                    items(state.activeItems, key = { it.id }) { item ->
                        ImpulseCardItem(
                            item = item,
                            onPurchase = { viewModel.purchaseItem(item) },
                            onSkip = { viewModel.skipItem(item) }
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(30.dp))
                }
            }
        }

        // Fullscreen confetti celebratory animations overlay
        if (state.showSavedOverlay) {
            MoneySavedAnimation(
                amount = state.lastOverlayAmount,
                onDismiss = { viewModel.dismissSavedOverlay() }
            )
        }
    }
}

// VAULT ITEM INDIVIDUAL PROGRESS CARD WIDGET
@Composable
fun ImpulseCardItem(
    item: ImpulseItem,
    onPurchase: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = PaisaColors.BackgroundCard2),
        border = CardStroke(1.dp, PaisaColors.BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = PaisaColors.TextPrimary
                    )
                    Text(
                        text = "Locked at ${item.formattedLockedDate()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = PaisaColors.TextMuted
                    )
                }
                
                Text(
                    text = CurrencyFormatter.format(item.amount),
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Monospace),
                    color = PaisaColors.Amber
                )
            }

            // Countdown linear tracker
            CountdownTimer(item = item)

            // Dynamic decision button trigger row
            if (item.isUnlocked) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "// 24h elapsed. Do you still want this?",
                        style = MaterialTheme.typography.labelSmall,
                        color = PaisaColors.TextSecondary,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onSkip,
                            modifier = Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(6.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = PaisaColors.NeonGreen)
                        ) {
                            Text(
                                "SKIP & SAVE! 💰",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.Black
                            )
                        }

                        Button(
                            onClick = onPurchase,
                            modifier = Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(6.dp)),
                            colors = ButtonDefaults.buttonColors(containerColor = PaisaColors.Amber)
                        ) {
                            Text(
                                "MARK BOUGHT 🛍️",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.Black
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSkip,
                        modifier = Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(6.dp)),
                        colors = ButtonDefaults.buttonColors(containerColor = PaisaColors.NeonGreen)
                    ) {
                        Text(
                            "SKIP & SAVE 💰",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.Black
                        )
                    }

                    // Toggling buy is strictly physically hardcoded disabled in lock phase
                    Button(
                        onClick = {},
                        modifier = Modifier.weight(1f).height(38.dp).clip(RoundedCornerShape(6.dp)),
                        enabled = false,
                        colors = ButtonDefaults.buttonColors(
                            disabledContainerColor = PaisaColors.TextDark,
                            disabledContentColor = PaisaColors.TextSecondary
                        )
                    ) {
                        Text(
                            "LOCKED 🔒",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

private fun ImpulseItem.formattedLockedDate(): String {
    val localTime = java.time.LocalDateTime.ofInstant(addedAt, java.time.ZoneId.systemDefault())
    return localTime.format(DateTimeFormatter.ofPattern("dd MMM, hh:mm a"))
}

@Composable
fun PaisaColors.BackgroundSecondaryColor(): Color {
    return PaisaColors.BackgroundCard2
}
