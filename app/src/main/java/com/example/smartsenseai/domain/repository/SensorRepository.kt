package com.example.smartsenseai.domain.repository

import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.utils.Result
import kotlinx.coroutines.flow.Flow

interface SensorRepository {
    fun observeSensors(): Flow<List<Sensor>>
    suspend fun getSensorById(id: String): Result<Sensor>
    suspend fun syncSensors(): Result<Unit>
}
