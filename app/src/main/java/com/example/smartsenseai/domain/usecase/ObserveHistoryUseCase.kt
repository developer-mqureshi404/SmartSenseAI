package com.example.smartsenseai.domain.usecase

import com.example.smartsenseai.domain.model.ChartPoint
import com.example.smartsenseai.domain.model.SensorHistory
import com.example.smartsenseai.domain.repository.HistoryRepository
import com.example.smartsenseai.utils.toFormattedDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ObserveHistoryUseCase @Inject constructor(
    private val repository: HistoryRepository
) {
    /** Raw history list for a sensor. */
    fun forSensor(sensorId: String): Flow<List<SensorHistory>> =
        repository.observeHistoryForSensor(sensorId)

    /** Last N readings across all sensors. */
    fun recent(limit: Int = 100): Flow<List<SensorHistory>> =
        repository.observeRecent(limit)

    /** Converts history into chart-ready (x, y) points. */
    fun asChartPoints(sensorId: String, since: Long): Flow<List<ChartPoint>> =
        repository.observeHistorySince(sensorId, since).map { history ->
            val origin = history.firstOrNull()?.timestamp ?: return@map emptyList()
            history.mapIndexed { index, entry ->
                ChartPoint(
                    x = ((entry.timestamp - origin) / 60_000f),
                    y = entry.value.toFloat(),
                    label = entry.timestamp.toFormattedDate("HH:mm")
                )
            }
        }
}
