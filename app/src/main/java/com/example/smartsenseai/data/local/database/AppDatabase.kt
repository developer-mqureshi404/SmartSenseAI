package com.example.smartsenseai.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.smartsenseai.data.local.dao.AlertDao
import com.example.smartsenseai.data.local.dao.SensorDao
import com.example.smartsenseai.data.local.dao.SensorHistoryDao
import com.example.smartsenseai.data.local.entity.AlertEntity
import com.example.smartsenseai.data.local.entity.SensorEntity
import com.example.smartsenseai.data.local.entity.SensorHistoryEntity

@Database(
    entities = [
        SensorEntity::class,
        AlertEntity::class,
        SensorHistoryEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sensorDao(): SensorDao
    abstract fun alertDao(): AlertDao
    abstract fun sensorHistoryDao(): SensorHistoryDao
}
