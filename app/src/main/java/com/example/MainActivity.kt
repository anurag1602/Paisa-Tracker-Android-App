package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.presentation.navigation.Screen
import com.example.presentation.screen.analytics.AnalyticsScreen
import com.example.presentation.screen.analytics.AnalyticsViewModel
import com.example.presentation.screen.dashboard.DashboardScreen
import com.example.presentation.screen.dashboard.DashboardViewModel
import com.example.presentation.screen.history.HistoryScreen
import com.example.presentation.screen.history.HistoryViewModel
import com.example.presentation.screen.login.LoginScreen
import com.example.presentation.screen.login.LoginViewModel
import com.example.presentation.screen.onboarding.OnboardingScreen
import com.example.presentation.screen.onboarding.OnboardingViewModel
import com.example.presentation.screen.settings.SettingsScreen
import com.example.presentation.screen.settings.SettingsViewModel
import com.example.presentation.screen.vault.ImpulseVaultScreen
import com.example.presentation.screen.vault.VaultViewModel
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PaisaColors

class MainActivity : ComponentActivity() {

    private val requestSmsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { _ ->
        // Handle result silently or with system actions
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as PaisaTrackerApp).container

        setContent {
            // Retrieve dynamic theme live accent preference from DataStore
            val themeAccent by appContainer.userPreferencesDataStore.accentColorFlow
                .collectAsState(initial = "Cyan")

            MyApplicationTheme(accentColor = themeAccent) {
                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // Request SMS permissions automatically when we navigationally hit the DashboardScreen
                val context = LocalContext.current
                LaunchedEffect(currentRoute) {
                    if (currentRoute == Screen.Dashboard.route) {
                        val receiveSmsPermission = Manifest.permission.RECEIVE_SMS
                        val hasSmsPermission = ContextCompat.checkSelfPermission(
                            context,
                            receiveSmsPermission
                        ) == PackageManager.PERMISSION_GRANTED

                        if (!hasSmsPermission) {
                            requestSmsPermissionLauncher.launch(receiveSmsPermission)
                        }
                    }
                }

                // Main Layout content
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        // Display bottom floating dock ONLY on dashboard, vault, and analytics screens
                        if (currentRoute in listOf(
                                Screen.Dashboard.route,
                                Screen.Vault.route,
                                Screen.Analytics.route
                            )
                        ) {
                            FloatingNavigationDock(
                                currentRoute = currentRoute ?: Screen.Dashboard.route,
                                onNavigate = { route ->
                                    navController.navigate(route) {
                                        popUpTo(Screen.Dashboard.route) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            )
                        }
                    },
                    contentWindowInsets = WindowInsets.navigationBars // let scaffold handle dynamic navigation bars
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Login.route,
                        modifier = Modifier.padding(bottom = if (currentRoute in listOf(
                                Screen.Dashboard.route,
                                Screen.Vault.route,
                                Screen.Analytics.route
                            )) 70.dp else 0.dp) // accommodate floating bar offset
                    ) {
                        // LOGIN SCREEN
                        composable(Screen.Login.route) {
                            val loginVm: LoginViewModel = viewModel(
                                factory = LoginViewModel.Factory(appContainer.userPreferencesDataStore)
                            )
                            LoginScreen(
                                viewModel = loginVm,
                                onNavigateToOnboarding = {
                                    navController.navigate(Screen.Onboarding.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                },
                                onNavigateToDashboard = {
                                    navController.navigate(Screen.Dashboard.route) {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // ONBOARDING SCREEN
                        composable(Screen.Onboarding.route) {
                            val onboardingVm: OnboardingViewModel = viewModel(
                                factory = OnboardingViewModel.Factory(appContainer.userPreferencesDataStore)
                            )
                            OnboardingScreen(
                                viewModel = onboardingVm,
                                onNavigateToDashboard = {
                                    navController.navigate(Screen.Dashboard.route) {
                                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        // DASHBOARD SCREEN
                        composable(Screen.Dashboard.route) {
                            val dashboardVm: DashboardViewModel = viewModel(
                                factory = DashboardViewModel.Factory(
                                    appContainer.expenseRepository,
                                    appContainer.userPreferencesDataStore,
                                    appContainer.getBudgetSummaryUseCase,
                                    appContainer.getNoSpendStreakUseCase,
                                    appContainer.getOracleMessageUseCase
                                )
                            )
                            DashboardScreen(
                                viewModel = dashboardVm,
                                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                                onNavigateToHistory = { navController.navigate(Screen.History.route) }
                            )
                        }

                        // IMPULSE VAULT SCREEN
                        composable(Screen.Vault.route) {
                            val vaultVm: VaultViewModel = viewModel(
                                factory = VaultViewModel.Factory(
                                    appContainer.impulseRepository,
                                    appContainer.expenseRepository
                                )
                            )
                            ImpulseVaultScreen(
                                viewModel = vaultVm,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // ANALYTICS SCREEN
                        composable(Screen.Analytics.route) {
                            val analyticsVm: AnalyticsViewModel = viewModel(
                                factory = AnalyticsViewModel.Factory(
                                    appContainer.expenseRepository,
                                    appContainer.impulseRepository
                                )
                            )
                            AnalyticsScreen(
                                viewModel = analyticsVm,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // HISTORY SCREEN
                        composable(Screen.History.route) {
                            val historyVm: HistoryViewModel = viewModel(
                                factory = HistoryViewModel.Factory(appContainer.expenseRepository)
                            )
                            HistoryScreen(
                                viewModel = historyVm,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }

                        // SETTINGS SCREEN
                        composable(Screen.Settings.route) {
                            val settingsVm: SettingsViewModel = viewModel(
                                factory = SettingsViewModel.Factory(
                                    appContainer.userPreferencesDataStore,
                                    appContainer.expenseRepository,
                                    appContainer.impulseRepository
                                )
                            )
                            SettingsScreen(
                                viewModel = settingsVm,
                                onNavigateBack = { navController.popBackStack() },
                                onNavigateToLogin = {
                                    navController.navigate(Screen.Login.route) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

// FLOATING NAVIGATION DOCK
@Composable
fun FloatingNavigationDock(
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val accentColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0D1022))
                .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(24.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Nav Item dashboard
            DockItem(
                isActive = currentRoute == Screen.Dashboard.route,
                icon = Icons.Default.Home,
                label = "OPERATOR",
                accentColor = accentColor,
                onClick = { onNavigate(Screen.Dashboard.route) }
            )

            // Nav Item Impulse Cooldown Vault
            DockItem(
                isActive = currentRoute == Screen.Vault.route,
                icon = Icons.Default.Lock,
                label = "VAULT",
                accentColor = accentColor,
                onClick = { onNavigate(Screen.Vault.route) }
            )

            // Nav Item DNA Intelligence
            DockItem(
                isActive = currentRoute == Screen.Analytics.route,
                icon = Icons.Default.Info,
                label = "DNA",
                accentColor = accentColor,
                onClick = { onNavigate(Screen.Analytics.route) }
            )
        }
    }
}

@Composable
fun RowScope.DockItem(
    isActive: Boolean,
    icon: ImageVector,
    label: String,
    accentColor: Color,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isActive) accentColor else PaisaColors.TextSecondary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
                fontFamily = FontFamily.Monospace
            ),
            color = if (isActive) accentColor else PaisaColors.TextSecondary
        )
    }
}
