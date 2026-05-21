package com.example.presentation.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Onboarding : Screen("onboarding")
    object Dashboard : Screen("dashboard")
    object History : Screen("history")
    object Vault : Screen("vault")
    object Analytics : Screen("analytics")
    object Settings : Screen("settings")
}
