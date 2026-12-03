package com.example.smartsenseai.domain.model

data class AiInsight(
    val id: String,
    val title: String,
    val description: String,
    val severity: AlertSeverity,
    val confidence: Float,
    val timestamp: Long
)

data class ChatMessage(
    val id: String,
    val content: String,
    val isFromUser: Boolean,
    val timestamp: Long
)
