package com.example.smartsenseai.data.remote.fake

import com.example.smartsenseai.data.remote.mqtt.SensorMqttPayload
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sin
import kotlin.random.Random

/**
 * Generates realistic fake sensor readings when no real MQTT sensors are connected.
 * Values drift naturally over time using sine waves + small random noise.
 */
@Singleton
class FakeDataSource @Inject constructor() {

    // Update interval per sensor in milliseconds
    private val intervalMs = 3_000L

    // Tick counter drives the sine-wave drift
    private var tick = 0

    fun observeFakeSensors(): Flow<SensorMqttPayload> = flow {
        while (true) {
            tick++
            fakeSensors(tick).forEach { payload -> emit(payload) }
            delay(intervalMs)
        }
    }

    private fun fakeSensors(tick: Int): List<SensorMqttPayload> {
        val now = System.currentTimeMillis()

        // Temperature: 22–28 °C with slow sine drift + noise
        val temperature = 25.0 +
                3.0 * sin(tick * 0.08) +
                Random.nextDouble(-0.3, 0.3)

        // Humidity: 45–65 % with medium drift
        val humidity = 55.0 +
                10.0 * sin(tick * 0.05 + 1.0) +
                Random.nextDouble(-0.5, 0.5)

        // Gas (MQ-2): 80–130 ppm normal, occasional spike to 250
        val gasBase = 100.0 + 30.0 * sin(tick * 0.12 + 2.0)
        val gas = if (tick % 40 == 0)
            Random.nextDouble(220.0, 280.0)   // occasional spike
        else
            gasBase + Random.nextDouble(-5.0, 5.0)

        // Distance (HC-SR04): 20–120 cm, motion detected when < 50 cm
        val distance = 70.0 +
                50.0 * sin(tick * 0.15 + 0.5) +
                Random.nextDouble(-2.0, 2.0)

        return listOf(
            SensorMqttPayload(
                id        = "fake-temp-01",
                name      = "Living Room Temp",
                type      = "temperature",
                value     = temperature.round(1),
                unit      = "°C",
                location  = "Living Room",
                timestamp = now
            ),
            SensorMqttPayload(
                id        = "fake-hum-01",
                name      = "Living Room Humidity",
                type      = "humidity",
                value     = humidity.round(1),
                unit      = "%",
                location  = "Living Room",
                timestamp = now
            ),
            SensorMqttPayload(
                id        = "fake-gas-01",
                name      = "Kitchen Gas Sensor",
                type      = "gas",
                value     = gas.round(1),
                unit      = "ppm",
                location  = "Kitchen",
                timestamp = now
            ),
            SensorMqttPayload(
                id        = "fake-dist-01",
                name      = "Entry Motion Sensor",
                type      = "distance",
                value     = distance.round(1),
                unit      = "cm",
                location  = "Entry",
                timestamp = now
            ),
            SensorMqttPayload(
                id        = "fake-temp-02",
                name      = "Bedroom Temp",
                type      = "temperature",
                value     = (temperature - 2.0 + Random.nextDouble(-0.5, 0.5)).round(1),
                unit      = "°C",
                location  = "Bedroom",
                timestamp = now
            ),
            SensorMqttPayload(
                id        = "fake-hum-02",
                name      = "Bathroom Humidity",
                type      = "humidity",
                value     = (humidity + 15.0 + Random.nextDouble(-1.0, 1.0)).round(1),
                unit      = "%",
                location  = "Bathroom",
                timestamp = now
            )
        )
    }

    private fun Double.round(decimals: Int): Double {
        val factor = Math.pow(10.0, decimals.toDouble())
        return Math.round(this * factor) / factor
    }
}
