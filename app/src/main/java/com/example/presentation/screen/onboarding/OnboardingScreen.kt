package com.example.presentation.screen.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presentation.utils.CurrencyFormatter
import com.example.ui.theme.PaisaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel,
    onNavigateToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            onNavigateToDashboard()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PaisaColors.BackgroundPrimary)
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Onboarding Title Context
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "SYSTEM BOOTSTRAP",
                style = MaterialTheme.typography.labelSmall,
                color = PaisaColors.Cyan,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Welcome, ${state.username.uppercase()}!",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 24.sp,
                    shadow = Shadow(
                        color = PaisaColors.Cyan.copy(alpha = 0.3f),
                        blurRadius = 8f
                    )
                ),
                color = PaisaColors.TextPrimary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "To deploy the financial defense system, configure your standard monthly budget threshold.",
                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                color = PaisaColors.TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
        }

        // Budget Amount Configuration Input Box
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.budgetInput,
                onValueChange = { viewModel.onBudgetChange(it) },
                modifier = Modifier.fillMaxWidth(),
                prefix = {
                    Text(
                        "₹ ",
                        style = MaterialTheme.typography.titleMedium,
                        color = PaisaColors.Cyan
                    )
                },
                label = { Text("MONTHLY BASE BUDGET", color = PaisaColors.TextMuted) },
                textStyle = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Monospace,
                    color = PaisaColors.TextPrimary
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PaisaColors.Cyan,
                    unfocusedBorderColor = PaisaColors.TextDark,
                    cursorColor = PaisaColors.Cyan
                ),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (state.isBudgetValid) viewModel.onDeployBudget()
                    }
                )
            )

            // Dynamic live INR formatted preview
            if (state.budgetInput.isNotEmpty()) {
                val numeric = state.budgetInput.toDoubleOrNull() ?: 0.0
                Text(
                    text = "= ${CurrencyFormatter.format(numeric)} / MONTH",
                    style = MaterialTheme.typography.labelSmall,
                    color = PaisaColors.NeonGreen,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            } else {
                Text(
                    text = "Enter numeric value in Indian Rupees",
                    style = MaterialTheme.typography.bodySmall,
                    color = PaisaColors.TextMuted
                )
            }
        }

        // Submit Button
        Button(
            onClick = { viewModel.onDeployBudget() },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(8.dp)),
            enabled = state.isBudgetValid,
            colors = ButtonDefaults.buttonColors(
                containerColor = PaisaColors.Cyan,
                disabledContainerColor = PaisaColors.TextDark
            )
        ) {
            Text(
                text = "[ DEPLOY BUDGET ENGINE ]",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = if (state.isBudgetValid) Color.Black else PaisaColors.TextSecondary
                )
            )
        }
    }
}
