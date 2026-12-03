package com.example.smartsenseai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey val id: String,
    val sensorId: String,
    val sensorName: String,
    val message: String,
    val severity: String,
    val timestamp: Long,
    val isRead: Boolean = false
)
