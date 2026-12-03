package com.example.smartsenseai.presentation.alerts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartsenseai.domain.model.Alert
import com.example.smartsenseai.domain.model.AlertSeverity
import com.example.smartsenseai.presentation.theme.SeverityCritical
import com.example.smartsenseai.presentation.theme.SeverityHigh
import com.example.smartsenseai.presentation.theme.SeverityLow
import com.example.smartsenseai.presentation.theme.SeverityMedium
import com.example.smartsenseai.utils.toFormattedDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlertsScreen(viewModel: AlertsViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Alerts") },
                actions = {
                    TextButton(onClick = viewModel::clearAll) { Text("Clear All") }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> Box(
                Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            state.alerts.isEmpty() -> Box(
                Modifier.fillMaxSize(), contentAlignment = Alignment.Center
            ) { Text("No alerts", style = MaterialTheme.typography.bodyLarge) }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.alerts, key = { it.id }) { alert ->
                    AlertCard(alert = alert, onMarkRead = { viewModel.markAsRead(alert.id) })
                }
            }
        }
    }
}

@Composable
private fun AlertCard(alert: Alert, onMarkRead: () -> Unit) {
    val severityColor = when (alert.severity) {
        AlertSeverity.LOW -> SeverityLow
        AlertSeverity.MEDIUM -> SeverityMedium
        AlertSeverity.HIGH -> SeverityHigh
        AlertSeverity.CRITICAL -> SeverityCritical
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(2.dp, severityColor),
        colors = CardDefaults.cardColors(
            containerColor = if (alert.isRead)
                MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(alert.sensorName, style = MaterialTheme.typography.titleMedium)
                Text(
                    alert.severity.value.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = severityColor
                )
            }
            Text(
                alert.message,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    alert.timestamp.toFormattedDate(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (!alert.isRead) {
                    TextButton(onClick = onMarkRead) { Text("Mark read") }
                }
            }
        }
    }
}
