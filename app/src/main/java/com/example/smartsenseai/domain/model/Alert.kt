package com.example.smartsenseai.domain.model

data class Alert(
    val id: String,
    val sensorId: String,
    val sensorName: String,
    val message: String,
    val severity: AlertSeverity,
    val timestamp: Long,
    val isRead: Boolean = false
)

enum class AlertSeverity(val value: String) {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high"),
    CRITICAL("critical");

    companion object {
        fun fromString(value: String) =
            entries.find { it.value == value.lowercase() } ?: LOW
    }
}
