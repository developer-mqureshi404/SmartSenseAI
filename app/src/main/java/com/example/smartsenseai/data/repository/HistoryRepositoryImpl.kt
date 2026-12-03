package com.example.smartsenseai.data.repository

import com.example.smartsenseai.data.local.dao.SensorHistoryDao
import com.example.smartsenseai.data.mapper.toDomain
import com.example.smartsenseai.domain.model.SensorHistory
import com.example.smartsenseai.domain.repository.HistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val historyDao: SensorHistoryDao
) : HistoryRepository {

    override fun observeHistoryForSensor(sensorId: String): Flow<List<SensorHistory>> =
        historyDao.observeHistoryForSensor(sensorId).map { it.map { e -> e.toDomain() } }

    override fun observeRecent(limit: Int): Flow<List<SensorHistory>> =
        historyDao.observeRecent(limit).map { it.map { e -> e.toDomain() } }

    override fun observeHistorySince(sensorId: String, since: Long): Flow<List<SensorHistory>> =
        historyDao.observeHistorySince(sensorId, since).map { it.map { e -> e.toDomain() } }

    override suspend fun pruneOldData(keepDays: Int) {
        val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(keepDays.toLong())
        historyDao.deleteOlderThan(cutoff)
    }
}
