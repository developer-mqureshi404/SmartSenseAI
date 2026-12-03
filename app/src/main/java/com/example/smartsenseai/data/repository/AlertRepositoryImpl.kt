package com.example.smartsenseai.data.repository

import com.example.smartsenseai.data.local.dao.AlertDao
import com.example.smartsenseai.data.local.entity.AlertEntity
import com.example.smartsenseai.data.mapper.toDomain
import com.example.smartsenseai.domain.model.Alert
import com.example.smartsenseai.domain.repository.AlertRepository
import com.example.smartsenseai.domain.repository.NotificationRepository
import com.example.smartsenseai.utils.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertRepositoryImpl @Inject constructor(
    private val alertDao: AlertDao,
    private val notificationRepository: NotificationRepository
) : AlertRepository {

    override fun observeAlerts(): Flow<List<Alert>> =
        alertDao.observeAll().map { it.map { e -> e.toDomain() } }

    override suspend fun markAsRead(alertId: String): Result<Unit> = try {
        alertDao.markAsRead(alertId)
        Result.Success(Unit)
    } catch (e: Exception) { Result.Error(e) }

    override suspend fun clearAll(): Result<Unit> = try {
        alertDao.deleteAll()
        Result.Success(Unit)
    } catch (e: Exception) { Result.Error(e) }

    /** Call this when a new alert is generated (e.g. from sensor threshold logic). */
    suspend fun addAlert(alert: Alert) {
        alertDao.insert(
            AlertEntity(
                id = alert.id,
                sensorId = alert.sensorId,
                sensorName = alert.sensorName,
                message = alert.message,
                severity = alert.severity.value,
                timestamp = alert.timestamp,
                isRead = false
            )
        )
        notificationRepository.postAlertNotification(alert)
    }
}
