package com.example.smartsenseai.domain.usecase

import com.example.smartsenseai.domain.model.Alert
import com.example.smartsenseai.domain.repository.AlertRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAlertsUseCase @Inject constructor(
    private val repository: AlertRepository
) {
    operator fun invoke(): Flow<List<Alert>> = repository.observeAlerts()
}
