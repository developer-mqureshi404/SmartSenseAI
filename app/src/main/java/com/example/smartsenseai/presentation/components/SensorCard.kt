package com.example.smartsenseai.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeviceThermostat
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Sensors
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.domain.model.SensorStatus
import com.example.smartsenseai.domain.model.SensorType
import com.example.smartsenseai.presentation.theme.StatusActive
import com.example.smartsenseai.presentation.theme.StatusError
import com.example.smartsenseai.presentation.theme.StatusInactive
import com.example.smartsenseai.presentation.theme.StatusWarning
import com.example.smartsenseai.utils.format
import com.example.smartsenseai.utils.toFormattedDate

@Composable
fun SensorCard(
    sensor: Sensor,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (iconGradient, icon) = sensorStyle(sensor.type)
    val statusColor = sensor.status.toColor()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Gradient icon box
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(iconGradient)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = sensor.type.displayName,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Name + location
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = sensor.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = sensor.location,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = sensor.timestamp.toFormattedDate(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }

            // Value + status
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${sensor.value.format()} ${sensor.unit}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                // Status pill
                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = statusColor.copy(alpha = 0.15f),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .background(statusColor, CircleShape)
                        )
                        Text(
                            text = sensor.status.value.replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

private fun sensorStyle(type: SensorType): Pair<List<Color>, androidx.compose.ui.graphics.vector.ImageVector> =
    when (type) {
        SensorType.TEMPERATURE -> Pair(
            listOf(Color(0xFFFF6B35), Color(0xFFFF3D71)), Icons.Default.DeviceThermostat
        )
        SensorType.HUMIDITY -> Pair(
            listOf(Color(0xFF2196F3), Color(0xFF0D47A1)), Icons.Default.WaterDrop
        )
        SensorType.GAS -> Pair(
            listOf(Color(0xFF388E3C), Color(0xFF1B5E20)), Icons.Default.Air
        )
        SensorType.DISTANCE -> Pair(
            listOf(Color(0xFFF57C00), Color(0xFFE65100)), Icons.Default.DirectionsRun
        )
        else -> Pair(
            listOf(Color(0xFF546E7A), Color(0xFF37474F)), Icons.Default.Sensors
        )
    }

@Composable
private fun SensorStatus.toColor() = when (this) {
    SensorStatus.ACTIVE   -> StatusActive
    SensorStatus.WARNING  -> StatusWarning
    SensorStatus.ERROR    -> StatusError
    else                  -> StatusInactive
}
