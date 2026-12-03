package com.example.smartsenseai.presentation.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.smartsenseai.data.remote.mqtt.MqttConfig
import com.example.smartsenseai.navigation.Screen
import com.example.smartsenseai.presentation.components.AiPredictionCard
import com.example.smartsenseai.presentation.components.AlertSummaryCard
import com.example.smartsenseai.presentation.components.ErrorMessage
import com.example.smartsenseai.presentation.components.GasCard
import com.example.smartsenseai.presentation.components.HumidityCard
import com.example.smartsenseai.presentation.components.MotionCard
import com.example.smartsenseai.presentation.components.SensorCard
import com.example.smartsenseai.presentation.components.TemperatureCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    navController: NavController,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // App icon bubble
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF4FC3F7), Color(0xFF1976D2))
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Column {
                            Text(
                                "SmartSenseAI",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Live Monitoring",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    // Live indicator dot
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(Color(0xFF43A047), CircleShape)
                    )
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            state.error != null -> ErrorMessage(
                message = state.error!!,
                onRetry = viewModel::refresh
            )

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // ── Demo mode banner ────────────────────────────────────────
                val isFakeMode = MqttConfig.BROKER_URL.contains("your-broker")
                if (isFakeMode) {
                    item { DemoModeBanner() }
                }

                // ── Summary banner ──────────────────────────────────────────
                item {
                    Spacer(Modifier.height(4.dp))
                    SummaryBanner(state)
                }

                // ── Section header ──────────────────────────────────────────
                item {
                    SectionHeader("Live Readings")
                }

                // ── Row 1: Temperature + Humidity ───────────────────────────
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TemperatureCard(
                            value = state.temperature,
                            modifier = Modifier.weight(1f)
                        )
                        HumidityCard(
                            value = state.humidity,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ── Row 2: Gas + Motion ─────────────────────────────────────
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        GasCard(
                            value = state.gas,
                            statusLabel = state.gasStatus,
                            modifier = Modifier.weight(1f)
                        )
                        MotionCard(
                            detected = state.motionDetected,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ── Row 3: AI Prediction + Alerts ───────────────────────────
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        AiPredictionCard(
                            prediction = state.aiPrediction,
                            modifier = Modifier.weight(1f)
                        )
                        AlertSummaryCard(
                            alertCount = state.alertCount,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // ── All sensors ─────────────────────────────────────────────
                item {
                    SectionHeader("All Sensors")
                }

                if (state.sensors.isEmpty()) {
                    item { EmptySensorsCard() }
                } else {
                    items(state.sensors, key = { it.id }) { sensor ->
                        SensorCard(
                            sensor = sensor,
                            onClick = {
                                navController.navigate(Screen.SensorDetail.createRoute(sensor.id))
                            }
                        )
                    }
                }

                item { Spacer(Modifier.height(20.dp)) }
            }
        }
    }
}

// ── Summary banner ─────────────────────────────────────────────────────────

@Composable
private fun SummaryBanner(state: DashboardUiState) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF1A237E), Color(0xFF283593), Color(0xFF1976D2))
                )
            )
            .padding(20.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = "System Status",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.75f),
                letterSpacing = 1.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BannerStat(
                    label = "Total",
                    value = "${state.summary?.totalSensors ?: 0}",
                    color = Color(0xFF90CAF9)
                )
                BannerStat(
                    label = "Active",
                    value = "${state.summary?.activeSensors ?: 0}",
                    color = Color(0xFFA5D6A7)
                )
                BannerStat(
                    label = "Alerts",
                    value = "${state.alertCount}",
                    color = if (state.alertCount > 0) Color(0xFFEF9A9A) else Color(0xFFA5D6A7)
                )
                BannerStat(
                    label = "Temp avg",
                    value = "${state.summary?.averageTemperature?.let { "%.1f°".format(it) } ?: "--"}",
                    color = Color(0xFFFFCC80)
                )
            }
        }
    }
}

@Composable
private fun BannerStat(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.6f)
        )
    }
}

// ── Section header ─────────────────────────────────────────────────────────

@Composable
private fun SectionHeader(title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(4.dp, 18.dp)
                .background(
                    MaterialTheme.colorScheme.primary,
                    RoundedCornerShape(2.dp)
                )
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ── Demo mode banner ───────────────────────────────────────────────────────

@Composable
private fun DemoModeBanner() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFFFF3E0))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("🧪", fontSize = 18.sp)
        Column {
            Text(
                text = "Demo Mode — Fake Data",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE65100)
            )
            Text(
                text = "Simulated sensor readings update every 3 seconds",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFBF360C)
            )
        }
    }
}

// ── Empty sensors placeholder ──────────────────────────────────────────────

@Composable
private fun EmptySensorsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("📡", fontSize = 40.sp)
            Text(
                "No sensors connected",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                "Connect your ESP32 and configure MQTT to see live data",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
