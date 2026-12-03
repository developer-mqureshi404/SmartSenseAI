package com.example.smartsenseai.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    // Bottom nav screens
    data object Dashboard       : Screen("dashboard")
    data object Sensors         : Screen("sensors")
    data object Analytics       : Screen("analytics")
    data object Alerts          : Screen("alerts")
    data object Ai              : Screen("ai")
    data object Recommendations : Screen("recommendations")
    data object Settings        : Screen("settings")

    // Non-nav screens
    data object SensorDetail : Screen("sensor_detail/{sensorId}") {
        fun createRoute(sensorId: String) = "sensor_detail/$sensorId"
    }
    data object History : Screen("history/{sensorId}") {
        fun createRoute(sensorId: String) = "history/$sensorId"
    }
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard,       "Dashboard",  Icons.Default.Dashboard),
    BottomNavItem(Screen.Sensors,         "Sensors",    Icons.Default.Sensors),
    BottomNavItem(Screen.Analytics,       "Analytics",  Icons.Default.Analytics),
    BottomNavItem(Screen.Alerts,          "Alerts",     Icons.Default.Notifications),
    BottomNavItem(Screen.Ai,              "AI",         Icons.Default.AutoAwesome),
    BottomNavItem(Screen.Recommendations, "Tips",       Icons.Default.Lightbulb),
    BottomNavItem(Screen.Settings,        "Settings",   Icons.Default.Settings),
)
