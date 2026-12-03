package com.example.smartsenseai.data.repository

import com.example.smartsenseai.domain.model.AnalyticsSummary
import com.example.smartsenseai.domain.model.SensorStatus
import com.example.smartsenseai.domain.model.SensorType
import com.example.smartsenseai.domain.repository.AnalyticsRepository
import com.example.smartsenseai.domain.repository.SensorRepository
import com.example.smartsenseai.utils.Result
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalyticsRepositoryImpl @Inject constructor(
    private val sensorRepository: SensorRepository
) : AnalyticsRepository {

    override suspend fun getSummary(): Result<AnalyticsSummary> = try {
        val sensors = sensorRepository.observeSensors().first()
        val active = sensors.count { it.status == SensorStatus.ACTIVE }
        val alerts = sensors.count {
            it.status == SensorStatus.WARNING || it.status == SensorStatus.ERROR
        }
        val avgTemp = sensors
            .filter { it.type == SensorType.TEMPERATURE }
            .map { it.value }
            .average()
            .takeIf { !it.isNaN() } ?: 0.0
        val avgHum = sensors
            .filter { it.type == SensorType.HUMIDITY }
            .map { it.value }
            .average()
            .takeIf { !it.isNaN() } ?: 0.0

        Result.Success(
            AnalyticsSummary(
                totalSensors = sensors.size,
                activeSensors = active,
                alertCount = alerts,
                averageTemperature = avgTemp,
                averageHumidity = avgHum,
                lastUpdated = System.currentTimeMillis()
            )
        )
    } catch (e: Exception) {
        Result.Error(e)
    }
}
