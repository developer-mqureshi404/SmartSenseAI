package com.example.smartsenseai.data.remote.mqtt

import android.content.Context
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken
import org.eclipse.paho.client.mqttv3.MqttCallback
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttConnectOptions
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence
import javax.inject.Inject
import javax.inject.Singleton

data class SensorMqttPayload(
    val id: String = "",
    val name: String = "",
    val type: String = "",
    val value: Double = 0.0,
    val unit: String = "",
    val location: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Singleton
class MqttDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val gson = Gson()
    private var mqttClient: MqttClient? = null

    /** Returns a cold Flow of sensor payloads received over MQTT. */
    fun observeSensorUpdates(): Flow<SensorMqttPayload> = callbackFlow {
        if (MqttConfig.BROKER_URL.contains("your-broker")) {
            awaitClose {}
            return@callbackFlow
        }

        val client = MqttClient(
            MqttConfig.BROKER_URL,
            MqttConfig.CLIENT_ID,
            MemoryPersistence()
        )

        val options = MqttConnectOptions().apply {
            userName = MqttConfig.USERNAME
            password = MqttConfig.PASSWORD.toCharArray()
            isCleanSession = true
            isAutomaticReconnect = true
            connectionTimeout = 30
            keepAliveInterval = 60
        }

        client.setCallback(object : MqttCallback {
            override fun connectionLost(cause: Throwable?) { /* reconnects automatically */ }

            override fun messageArrived(topic: String, message: MqttMessage) {
                try {
                    val payload = gson.fromJson(
                        String(message.payload),
                        SensorMqttPayload::class.java
                    )
                    trySend(payload)
                } catch (e: Exception) {
                    // Malformed payload — skip
                }
            }

            override fun deliveryComplete(token: IMqttDeliveryToken?) {}
        })

        try {
            client.connect(options)
            client.subscribe(MqttConfig.TOPIC_ALL_SENSORS, 1)
            mqttClient = client
        } catch (e: Exception) {
            // Gracefully handle connection failure when broker credentials are placeholders or network is unavailable
        }

        awaitClose {
            runCatching { client.unsubscribe(MqttConfig.TOPIC_ALL_SENSORS) }
            runCatching { client.disconnect() }
            runCatching { client.close() }
        }
    }

    fun disconnect() {
        runCatching { mqttClient?.disconnect() }
        runCatching { mqttClient?.close() }
    }
}
