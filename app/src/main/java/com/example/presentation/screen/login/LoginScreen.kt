package com.example.presentation.screen.login

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.PaisaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToOnboarding: () -> Unit,
    onNavigateToDashboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.navigateTo) {
        state.navigateTo?.let { route ->
            if (route == "onboarding") {
                onNavigateToOnboarding()
            } else if (route == "dashboard") {
                onNavigateToDashboard()
            }
            viewModel.navigationReset()
        }
    }

    if (state.isLoading) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(PaisaColors.BackgroundPrimary),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PaisaColors.Cyan)
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(PaisaColors.BackgroundPrimary)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Spacer Top
            Spacer(modifier = Modifier.height(12.dp))

            // Pulse Logo Canvas & Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                // Interactive pulsing Canvas logo
                IndianMoneyPulseLogo()

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "PAISA TRACKER",
                    style = MaterialTheme.typography.displayLarge.copy(
                        shadow = Shadow(
                            color = PaisaColors.Cyan.copy(alpha = 0.5f),
                            blurRadius = 12f
                        ),
                        fontSize = 30.sp
                    ),
                    color = PaisaColors.TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "because your money deserves better than a notepad file",
                    style = MaterialTheme.typography.bodySmall,
                    color = PaisaColors.TextMuted,
                    textAlign = TextAlign.Center,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            // Input Fields
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "> IDENTIFY OPERATOR",
                    style = MaterialTheme.typography.labelSmall,
                    color = PaisaColors.TextSecondary,
                    fontWeight = FontWeight.Bold
                )

                OutlinedTextField(
                    value = state.name,
                    onValueChange = { viewModel.onNameChange(it) },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Operator Code Name", color = PaisaColors.TextMuted) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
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
                        keyboardType = KeyboardType.Text,
                        imeAction = ImeAction.Go
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = {
                            if (state.isNameValid) viewModel.onInitializeSession()
                        }
                    )
                )
            }

            // Execute CTA Session Init
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { viewModel.onInitializeSession() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    enabled = state.isNameValid,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PaisaColors.Cyan,
                        disabledContainerColor = PaisaColors.TextDark
                    )
                ) {
                    Text(
                        text = "[ INITIALIZE SESSION ]",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (state.isNameValid) Color.Black else PaisaColors.TextSecondary
                        )
                    )
                }

                Text(
                    text = "no signup • no server • 100% on your device",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                    color = PaisaColors.TextMuted
                )
            }
        }
    }
}

@Composable
fun IndianMoneyPulseLogo() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulseLogo")
    
    val sizePulse by infiniteTransition.animateFloat(
        initialValue = 80f,
        targetValue = 110f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val shadowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shadowAlpha"
    )

    Box(
        modifier = Modifier
            .size(120.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            
            // Outer dynamic glow rings
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(PaisaColors.Cyan.copy(alpha = shadowAlpha), Color.Transparent),
                    center = center,
                    radius = sizePulse
                ),
                radius = sizePulse,
                center = center
            )

            // Dynamic sharp cyan ring
            drawCircle(
                color = PaisaColors.Cyan.copy(alpha = 0.2f),
                radius = 45f,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
            )
        }

        // Font centered rupee icon
        Text(
            text = "₹",
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold,
                shadow = Shadow(
                    color = PaisaColors.Cyan,
                    blurRadius = 14f
                )
            ),
            color = PaisaColors.Cyan
        )
    }
}
