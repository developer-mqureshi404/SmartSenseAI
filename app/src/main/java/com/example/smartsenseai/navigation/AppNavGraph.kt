package com.example.smartsenseai.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.smartsenseai.presentation.ai.AiScreen
import com.example.smartsenseai.presentation.alerts.AlertsScreen
import com.example.smartsenseai.presentation.analytics.AnalyticsScreen
import com.example.smartsenseai.presentation.dashboard.DashboardScreen
import com.example.smartsenseai.presentation.history.HistoryScreen
import com.example.smartsenseai.presentation.recommendations.RecommendationsScreen
import com.example.smartsenseai.presentation.sensors.SensorDetailScreen
import com.example.smartsenseai.presentation.sensors.SensorsScreen
import com.example.smartsenseai.presentation.settings.SettingsScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = { BottomBar(navController) }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                DashboardScreen(navController = navController)
            }
            composable(Screen.Sensors.route) {
                SensorsScreen(navController = navController)
            }
            composable(
                route = Screen.SensorDetail.route,
                arguments = listOf(navArgument("sensorId") { type = NavType.StringType })
            ) { back ->
                SensorDetailScreen(
                    sensorId = back.arguments?.getString("sensorId") ?: "",
                    navController = navController
                )
            }
            composable(
                route = Screen.History.route,
                arguments = listOf(navArgument("sensorId") { type = NavType.StringType })
            ) { back ->
                HistoryScreen(
                    sensorId = back.arguments?.getString("sensorId") ?: ""
                )
            }
            composable(Screen.Analytics.route) { AnalyticsScreen() }
            composable(Screen.Alerts.route)    { AlertsScreen() }
            composable(Screen.Ai.route)        { AiScreen() }
            composable(Screen.Recommendations.route) { RecommendationsScreen() }
            composable(Screen.Settings.route)  { SettingsScreen() }
        }
    }
}
