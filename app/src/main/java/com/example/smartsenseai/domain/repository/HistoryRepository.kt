package com.example.smartsenseai.domain.repository

import com.example.smartsenseai.domain.model.SensorHistory
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observeHistoryForSensor(sensorId: String): Flow<List<SensorHistory>>
    fun observeRecent(limit: Int = 100): Flow<List<SensorHistory>>
    fun observeHistorySince(sensorId: String, since: Long): Flow<List<SensorHistory>>
    suspend fun pruneOldData(keepDays: Int = 7)
}
