package com.example.smartsenseai.domain.model

data class SensorHistory(
    val id: String,
    val sensorId: String,
    val sensorName: String,
    val type: SensorType,
    val value: Double,
    val unit: String,
    val timestamp: Long
)

data class ChartPoint(
    val x: Float,       // time offset in minutes from first reading
    val y: Float,       // sensor value
    val label: String   // formatted time label
)
