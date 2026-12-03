package com.example.smartsenseai.domain.usecase

import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.domain.repository.SensorRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSensorsUseCase @Inject constructor(
    private val repository: SensorRepository
) {
    operator fun invoke(): Flow<List<Sensor>> = repository.observeSensors()
}
