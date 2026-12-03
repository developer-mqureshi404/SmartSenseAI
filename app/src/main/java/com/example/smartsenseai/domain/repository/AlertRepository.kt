package com.example.smartsenseai.domain.repository

import com.example.smartsenseai.domain.model.Alert
import com.example.smartsenseai.utils.Result
import kotlinx.coroutines.flow.Flow

interface AlertRepository {
    fun observeAlerts(): Flow<List<Alert>>
    suspend fun markAsRead(alertId: String): Result<Unit>
    suspend fun clearAll(): Result<Unit>
}
