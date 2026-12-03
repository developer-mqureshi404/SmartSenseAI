package com.example.smartsenseai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensor_history")
data class SensorHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sensorId: String,
    val sensorName: String,
    val type: String,
    val value: Double,
    val unit: String,
    val timestamp: Long
)
