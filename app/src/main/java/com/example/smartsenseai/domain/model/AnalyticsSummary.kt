package com.example.smartsenseai.domain.model

data class AnalyticsSummary(
    val totalSensors: Int,
    val activeSensors: Int,
    val alertCount: Int,
    val averageTemperature: Double,
    val averageHumidity: Double,
    val lastUpdated: Long
)
