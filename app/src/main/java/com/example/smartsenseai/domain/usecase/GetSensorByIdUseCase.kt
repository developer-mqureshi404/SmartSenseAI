package com.example.smartsenseai.domain.usecase

import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.domain.repository.SensorRepository
import com.example.smartsenseai.utils.Result
import javax.inject.Inject

class GetSensorByIdUseCase @Inject constructor(
    private val repository: SensorRepository
) {
    suspend operator fun invoke(id: String): Result<Sensor> = repository.getSensorById(id)
}
