package com.example.smartsenseai.domain.model

data class Sensor(
    val id: String,
    val name: String,
    val type: SensorType,
    val value: Double,
    val unit: String,
    val status: SensorStatus,
    val location: String,
    val timestamp: Long
)

enum class SensorType(val value: String, val displayName: String) {
    TEMPERATURE("temperature", "Temperature"),
    HUMIDITY("humidity", "Humidity"),
    DISTANCE("distance", "Distance"),
    GAS("gas", "Gas / Smoke"),
    UNKNOWN("unknown", "Unknown");

    companion object {
        fun fromString(value: String) =
            entries.find { it.value == value.lowercase() } ?: UNKNOWN
    }
}

enum class SensorStatus(val value: String) {
    ACTIVE("active"),
    INACTIVE("inactive"),
    WARNING("warning"),
    ERROR("error"),
    UNKNOWN("unknown");

    companion object {
        fun fromString(value: String) =
            entries.find { it.value == value.lowercase() } ?: UNKNOWN
    }
}
