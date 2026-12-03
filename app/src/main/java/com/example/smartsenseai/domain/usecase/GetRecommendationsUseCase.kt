package com.example.smartsenseai.domain.usecase

import com.example.smartsenseai.domain.model.AiInsight
import com.example.smartsenseai.domain.model.Recommendation
import com.example.smartsenseai.domain.model.RecommendationPriority
import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.domain.model.SensorStatus
import com.example.smartsenseai.domain.model.SensorType
import com.example.smartsenseai.domain.repository.AiRepository
import com.example.smartsenseai.domain.repository.SensorRepository
import com.example.smartsenseai.utils.Result
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject

class GetRecommendationsUseCase @Inject constructor(
    private val sensorRepository: SensorRepository,
    private val aiRepository: AiRepository
) {
    suspend operator fun invoke(): Result<List<Recommendation>> {
        return try {
            val sensors = sensorRepository.observeSensors().first()
            val recommendations = mutableListOf<Recommendation>()

            // Rule-based recommendations from live sensor data
            recommendations += buildRuleBasedRecommendations(sensors)

            // AI-generated recommendations
            when (val aiResult = aiRepository.getInsights()) {
                is Result.Success -> recommendations += aiResult.data.map { it.toRecommendation() }
                else -> Unit
            }

            Result.Success(recommendations.sortedByDescending { it.priority.ordinal })
        } catch (e: Exception) {
            Result.Error(e)
        }
    }

    private fun buildRuleBasedRecommendations(sensors: List<Sensor>): List<Recommendation> {
        val recs = mutableListOf<Recommendation>()
        val now = System.currentTimeMillis()

        sensors.forEach { sensor ->
            when (sensor.type) {
                SensorType.TEMPERATURE -> {
                    when {
                        sensor.value > 35 -> recs += Recommendation(
                            id = UUID.randomUUID().toString(),
                            title = "High Temperature Detected",
                            description = "${sensor.name} reads ${sensor.value}°C. This exceeds safe limits.",
                            action = "Increase ventilation or check cooling system",
                            priority = RecommendationPriority.HIGH,
                            relatedSensorId = sensor.id,
                            timestamp = now
                        )
                        sensor.value < 10 -> recs += Recommendation(
                            id = UUID.randomUUID().toString(),
                            title = "Low Temperature Alert",
                            description = "${sensor.name} reads ${sensor.value}°C. Risk of freezing.",
                            action = "Check heating system",
                            priority = RecommendationPriority.MEDIUM,
                            relatedSensorId = sensor.id,
                            timestamp = now
                        )
                    }
                }
                SensorType.HUMIDITY -> {
                    when {
                        sensor.value > 80 -> recs += Recommendation(
                            id = UUID.randomUUID().toString(),
                            title = "High Humidity Warning",
                            description = "${sensor.name} reads ${sensor.value}%. Risk of mold growth.",
                            action = "Run dehumidifier or open windows",
                            priority = RecommendationPriority.MEDIUM,
                            relatedSensorId = sensor.id,
                            timestamp = now
                        )
                        sensor.value < 20 -> recs += Recommendation(
                            id = UUID.randomUUID().toString(),
                            title = "Low Humidity Warning",
                            description = "${sensor.name} reads ${sensor.value}%. Air is too dry.",
                            action = "Use a humidifier",
                            priority = RecommendationPriority.LOW,
                            relatedSensorId = sensor.id,
                            timestamp = now
                        )
                    }
                }
                SensorType.GAS -> {
                    if (sensor.value > 300) recs += Recommendation(
                        id = UUID.randomUUID().toString(),
                        title = "⚠️ Dangerous Gas Level",
                        description = "${sensor.name} reads ${sensor.value} ppm. Possible gas leak.",
                        action = "Evacuate area and ventilate immediately",
                        priority = RecommendationPriority.HIGH,
                        relatedSensorId = sensor.id,
                        timestamp = now
                    )
                }
                else -> {
                    if (sensor.status == SensorStatus.ERROR) recs += Recommendation(
                        id = UUID.randomUUID().toString(),
                        title = "Sensor Error",
                        description = "${sensor.name} is reporting an error.",
                        action = "Check sensor connection",
                        priority = RecommendationPriority.MEDIUM,
                        relatedSensorId = sensor.id,
                        timestamp = now
                    )
                }
            }
        }
        return recs
    }

    private fun AiInsight.toRecommendation() = Recommendation(
        id = id,
        title = title,
        description = description,
        action = "Review AI analysis",
        priority = RecommendationPriority.MEDIUM,
        relatedSensorId = null,
        timestamp = timestamp
    )
}
