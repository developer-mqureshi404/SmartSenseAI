package com.example.smartsenseai.data.remote.fake

import com.example.smartsenseai.data.local.dao.AlertDao
import com.example.smartsenseai.data.local.entity.AlertEntity
import com.example.smartsenseai.data.remote.mqtt.MqttConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Seeds a few realistic alerts into the DB on first launch
 * when MQTT is not configured (demo / fake mode).
 */
@Singleton
class FakeAlertSeeder @Inject constructor(
    private val alertDao: AlertDao
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    fun seedIfNeeded() {
        if (!MqttConfig.BROKER_URL.contains("your-broker")) return

        scope.launch {
            val fakeAlerts = listOf(
                AlertEntity(
                    id         = UUID.randomUUID().toString(),
                    sensorId   = "fake-gas-01",
                    sensorName = "Kitchen Gas Sensor",
                    message    = "Gas level spiked to 265 ppm — above safe threshold of 200 ppm.",
                    severity   = "high",
                    timestamp  = System.currentTimeMillis() - 3_600_000,
                    isRead     = false
                ),
                AlertEntity(
                    id         = UUID.randomUUID().toString(),
                    sensorId   = "fake-temp-01",
                    sensorName = "Living Room Temp",
                    message    = "Temperature reached 36.2 °C. Ventilation recommended.",
                    severity   = "medium",
                    timestamp  = System.currentTimeMillis() - 7_200_000,
                    isRead     = false
                ),
                AlertEntity(
                    id         = UUID.randomUUID().toString(),
                    sensorId   = "fake-hum-02",
                    sensorName = "Bathroom Humidity",
                    message    = "Humidity at 84% — risk of mold. Run dehumidifier.",
                    severity   = "medium",
                    timestamp  = System.currentTimeMillis() - 10_800_000,
                    isRead     = true
                ),
                AlertEntity(
                    id         = UUID.randomUUID().toString(),
                    sensorId   = "fake-dist-01",
                    sensorName = "Entry Motion Sensor",
                    message    = "Motion detected at entry at 02:14 AM.",
                    severity   = "low",
                    timestamp  = System.currentTimeMillis() - 86_400_000,
                    isRead     = true
                )
            )
            fakeAlerts.forEach { alertDao.insert(it) }
        }
    }
}
