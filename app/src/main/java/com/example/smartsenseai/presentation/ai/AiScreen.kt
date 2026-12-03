package com.example.smartsenseai.presentation.ai

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.smartsenseai.domain.model.AiInsight
import com.example.smartsenseai.domain.model.AlertSeverity
import com.example.smartsenseai.domain.model.ChatMessage
import com.example.smartsenseai.presentation.theme.SeverityCritical
import com.example.smartsenseai.presentation.theme.SeverityHigh
import com.example.smartsenseai.presentation.theme.SeverityLow
import com.example.smartsenseai.presentation.theme.SeverityMedium

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiScreen(viewModel: AiViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Chat", "Insights", "Smart Analysis")

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AutoAwesome, null,
                            tint = MaterialTheme.colorScheme.primary)
                        Text("AI Assistant")
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::refresh) {
                        Icon(Icons.Default.Refresh, "Refresh")
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            ScrollableTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title) })
                }
            }

            when (selectedTab) {
                0 -> ChatTab(state, viewModel)
                1 -> InsightsTab(state)
                2 -> SmartAnalysisTab(state)
            }
        }
    }
}

// ── Chat Tab ─────────────────────────────────────────────────────────────────

@Composable
private fun ChatTab(state: AiUiState, viewModel: AiViewModel) {
    val listState = rememberLazyListState()
    LaunchedEffect(state.chatMessages.size) {
        if (state.chatMessages.isNotEmpty())
            listState.animateScrollToItem(state.chatMessages.lastIndex)
    }

    Column(modifier = Modifier.fillMaxSize().imePadding()) {

        // Welcome banner when no messages
        if (state.chatMessages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.AutoAwesome, null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.primary)
                    Text("SmartSense AI Assistant",
                        style = MaterialTheme.typography.titleLarge)
                    Text("Ask me anything about your sensors.\nI can analyze readings, detect anomalies, and give recommendations.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    // Quick prompts
                    SuggestedPrompts(viewModel)
                }
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }
            items(state.chatMessages) { msg -> ChatBubble(msg) }
            item { Spacer(Modifier.height(4.dp)) }
        }

        if (state.isSendingMessage) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        // Input row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = state.inputText,
                onValueChange = viewModel::onInputChanged,
                placeholder = { Text("Ask about your sensors…") },
                modifier = Modifier.weight(1f),
                maxLines = 4,
                shape = RoundedCornerShape(24.dp)
            )
            IconButton(
                onClick = viewModel::sendChat,
                enabled = state.inputText.isNotBlank() && !state.isSendingMessage
            ) {
                Icon(Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = if (state.inputText.isNotBlank())
                        MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun SuggestedPrompts(viewModel: AiViewModel) {
    val prompts = listOf(
        "What is the current temperature?",
        "Are there any anomalies?",
        "Is gas level safe?",
        "Give me a summary of all sensors"
    )
    Column(verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.padding(top = 8.dp)) {
        prompts.forEach { prompt ->
            androidx.compose.material3.SuggestionChip(
                onClick = {
                    viewModel.onInputChanged(prompt)
                    viewModel.sendChat()
                },
                label = { Text(prompt, style = MaterialTheme.typography.labelMedium) }
            )
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    val isUser = message.isFromUser
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        if (!isUser) {
            Icon(Icons.Default.AutoAwesome, null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(20.dp)
                    .padding(end = 4.dp)
                    .align(Alignment.Bottom))
        }
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .background(
                    color = if (isUser) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(
                        topStart = 16.dp, topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                )
                .padding(12.dp)
        ) {
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyMedium,
                color = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ── Insights Tab ─────────────────────────────────────────────────────────────

@Composable
private fun InsightsTab(state: AiUiState) {
    if (state.isLoadingInsights) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    } else if (state.insights.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No insights available", style = MaterialTheme.typography.bodyLarge)
        }
    } else {
        LazyColumn(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(state.insights) { insight -> InsightCard(insight) }
        }
    }
}

@Composable
private fun InsightCard(insight: AiInsight) {
    val color = when (insight.severity) {
        AlertSeverity.LOW -> SeverityLow
        AlertSeverity.MEDIUM -> SeverityMedium
        AlertSeverity.HIGH -> SeverityHigh
        AlertSeverity.CRITICAL -> SeverityCritical
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = androidx.compose.foundation.BorderStroke(1.dp, color),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text(insight.title, style = MaterialTheme.typography.titleMedium)
                Text("${(insight.confidence * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall, color = color)
            }
            Text(insight.description, style = MaterialTheme.typography.bodyMedium)
            LinearProgressIndicator(
                progress = { insight.confidence },
                modifier = Modifier.fillMaxWidth(),
                color = color
            )
        }
    }
}

// ── Smart Analysis Tab ───────────────────────────────────────────────────────

@Composable
private fun SmartAnalysisTab(state: AiUiState) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Predictive Analysis", style = MaterialTheme.typography.titleLarge)
        }
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.AutoAwesome, null,
                            tint = MaterialTheme.colorScheme.primary)
                        Text("AI Summary", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        if (state.insights.isNotEmpty())
                            state.insights.first().description
                        else "Connect sensors and the AI will analyze your data automatically.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        if (state.insights.isNotEmpty()) {
            item {
                Text("All Insights", style = MaterialTheme.typography.titleMedium)
            }
            items(state.insights) { insight ->
                InsightCard(insight)
            }
        }
    }
}
