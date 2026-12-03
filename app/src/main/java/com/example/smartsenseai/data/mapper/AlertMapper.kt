package com.example.smartsenseai.data.mapper

import com.example.smartsenseai.data.local.entity.AlertEntity
import com.example.smartsenseai.domain.model.Alert
import com.example.smartsenseai.domain.model.AlertSeverity

fun AlertEntity.toDomain() = Alert(
    id = id,
    sensorId = sensorId,
    sensorName = sensorName,
    message = message,
    severity = AlertSeverity.fromString(severity),
    timestamp = timestamp,
    isRead = isRead
)

fun Alert.toEntity() = AlertEntity(
    id = id,
    sensorId = sensorId,
    sensorName = sensorName,
    message = message,
    severity = severity.value,
    timestamp = timestamp,
    isRead = isRead
)
