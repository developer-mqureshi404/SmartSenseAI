package com.example.smartsenseai.data.mapper

import com.example.smartsenseai.data.local.entity.SensorHistoryEntity
import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.domain.model.SensorHistory
import com.example.smartsenseai.domain.model.SensorType

fun SensorHistoryEntity.toDomain() = SensorHistory(
    id = id.toString(),
    sensorId = sensorId,
    sensorName = sensorName,
    type = SensorType.fromString(type),
    value = value,
    unit = unit,
    timestamp = timestamp
)

fun Sensor.toHistoryEntity() = SensorHistoryEntity(
    sensorId = id,
    sensorName = name,
    type = type.value,
    value = value,
    unit = unit,
    timestamp = timestamp
)
