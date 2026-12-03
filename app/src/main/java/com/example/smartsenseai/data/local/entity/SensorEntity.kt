package com.example.smartsenseai.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sensors")
data class SensorEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String,
    val value: Double,
    val unit: String,
    val status: String,
    val location: String,
    val timestamp: Long
)
