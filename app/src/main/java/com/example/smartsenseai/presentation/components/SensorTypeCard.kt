package com.example.smartsenseai.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// ── Core modern card ───────────────────────────────────────────────────────

@Composable
fun SensorTypeCard(
    title: String,
    value: String,
    unit: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    iconTint: Color = Color.White,
    statusLabel: String = "",
    statusOk: Boolean = true,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(gradientColors),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {

                // Top row: title + icon bubble
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.5.sp
                    )
                    // Icon in a frosted circle
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Value + unit
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    if (unit.isNotBlank()) {
                        Text(
                            text = unit,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.75f),
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                // Status pill badge
                if (statusLabel.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(50.dp),
                        color = if (statusOk) Color.White.copy(alpha = 0.22f)
                        else Color(0xFFFF5252).copy(alpha = 0.35f)
                    ) {
                        Text(
                            text = statusLabel,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

// ── Sensor type cards with individual gradients ────────────────────────────

@Composable
fun TemperatureCard(value: String, modifier: Modifier = Modifier) =
    SensorTypeCard(
        title = "Temperature",
        value = value,
        unit = "°C",
        icon = Icons.Default.DeviceThermostat,
        gradientColors = listOf(Color(0xFFFF6B35), Color(0xFFFF3D71)),
        statusLabel = when {
            value == "--" -> "No data"
            value.toDoubleOrNull()?.let { it > 35 } == true -> "⚠ Too Hot"
            value.toDoubleOrNull()?.let { it < 10 } == true -> "⚠ Too Cold"
            else -> "Normal"
        },
        statusOk = value.toDoubleOrNull()?.let { it in 10.0..35.0 } ?: false,
        modifier = modifier
    )

@Composable
fun HumidityCard(value: String, modifier: Modifier = Modifier) =
    SensorTypeCard(
        title = "Humidity",
        value = value,
        unit = "%",
        icon = Icons.Default.WaterDrop,
        gradientColors = listOf(Color(0xFF2196F3), Color(0xFF0D47A1)),
        statusLabel = when {
            value == "--" -> "No data"
            value.toDoubleOrNull()?.let { it > 80 } == true -> "⚠ Too Humid"
            value.toDoubleOrNull()?.let { it < 20 } == true -> "⚠ Too Dry"
            else -> "Comfortable"
        },
        statusOk = value.toDoubleOrNull()?.let { it in 20.0..80.0 } ?: false,
        modifier = modifier
    )

@Composable
fun GasCard(value: String, statusLabel: String = "", modifier: Modifier = Modifier) {
    val level = value.toDoubleOrNull() ?: 0.0
    SensorTypeCard(
        title = "Gas / Smoke",
        value = value,
        unit = "ppm",
        icon = Icons.Default.Air,
        gradientColors = if (level > 300)
            listOf(Color(0xFFD32F2F), Color(0xFFB71C1C))
        else
            listOf(Color(0xFF388E3C), Color(0xFF1B5E20)),
        statusLabel = when {
            value == "--"  -> "No data"
            level > 300    -> "⚠ DANGER"
            level > 150    -> "Elevated"
            else           -> "Safe"
        },
        statusOk = level <= 150,
        modifier = modifier
    )
}

@Composable
fun MotionCard(detected: Boolean, modifier: Modifier = Modifier) =
    SensorTypeCard(
        title = "Motion",
        value = if (detected) "Detected" else "Clear",
        unit = "",
        icon = Icons.Default.DirectionsRun,
        gradientColors = if (detected)
            listOf(Color(0xFFF57C00), Color(0xFFE65100))
        else
            listOf(Color(0xFF546E7A), Color(0xFF37474F)),
        statusLabel = if (detected) "Active" else "No motion",
        statusOk = !detected,
        modifier = modifier
    )

@Composable
fun AiPredictionCard(prediction: String, modifier: Modifier = Modifier) =
    SensorTypeCard(
        title = "AI Prediction",
        value = if (prediction.length > 20) prediction.take(20) + "…" else prediction,
        unit = "",
        icon = Icons.Default.AutoAwesome,
        gradientColors = listOf(Color(0xFF7B1FA2), Color(0xFF4A148C)),
        statusLabel = "Gemini",
        modifier = modifier
    )

@Composable
fun AlertSummaryCard(alertCount: Int, modifier: Modifier = Modifier) =
    SensorTypeCard(
        title = "Active Alerts",
        value = "$alertCount",
        unit = "",
        icon = Icons.Default.NotificationsActive,
        gradientColors = if (alertCount > 0)
            listOf(Color(0xFFE53935), Color(0xFFC62828))
        else
            listOf(Color(0xFF00897B), Color(0xFF004D40)),
        statusLabel = if (alertCount > 0) "$alertCount unread" else "All clear",
        statusOk = alertCount == 0,
        modifier = modifier
    )
