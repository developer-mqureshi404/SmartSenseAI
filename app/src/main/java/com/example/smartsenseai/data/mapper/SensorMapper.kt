package com.example.smartsenseai.data.mapper

import com.example.smartsenseai.data.local.entity.SensorEntity
import com.example.smartsenseai.data.remote.mqtt.SensorMqttPayload
import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.domain.model.SensorStatus
import com.example.smartsenseai.domain.model.SensorType

// Entity -> Domain
fun SensorEntity.toDomain() = Sensor(
    id = id,
    name = name,
    type = SensorType.fromString(type),
    value = value,
    unit = unit,
    status = SensorStatus.fromString(status),
    location = location,
    timestamp = timestamp
)

// Domain -> Entity
fun Sensor.toEntity() = SensorEntity(
    id = id,
    name = name,
    type = type.value,
    value = value,
    unit = unit,
    status = status.value,
    location = location,
    timestamp = timestamp
)

// MQTT Payload -> Entity
fun SensorMqttPayload.toEntity() = SensorEntity(
    id = id,
    name = name,
    type = type,
    value = value,
    unit = unit,
    status = "active",
    location = location,
    timestamp = timestamp
)
