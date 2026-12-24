package com.finpulse.app.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.finpulse.app.ui.screens.*

sealed class BottomItem(val route: String, val title: String) {
    object Home : BottomItem("home", "Главная")
    object Transactions : BottomItem("transactions", "Операции")
    object Budgets : BottomItem("budgets", "Бюджеты")
    object Analytics : BottomItem("analytics", "Аналитика")
    object Settings : BottomItem("settings", "Настройки")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomBarNavHost() {
    val navController = rememberNavController()
    val items = listOf(
        BottomItem.Home,
        BottomItem.Transactions,
        BottomItem.Budgets,
        BottomItem.Analytics,
        BottomItem.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination
                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Text(item.title.take(1)) },
                        label = { Text(item.title) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = BottomItem.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(BottomItem.Home.route) { HomeScreen() }
            composable(BottomItem.Transactions.route) { TransactionsScreen() }
            composable(BottomItem.Budgets.route) { BudgetsScreen() }
            composable(BottomItem.Analytics.route) { AnalyticsScreen() }
            composable(BottomItem.Settings.route) { SettingsScreen() }
        }
    }
}