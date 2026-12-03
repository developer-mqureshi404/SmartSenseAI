package com.example.smartsenseai.data.remote.mqtt

object MqttConfig {
    // Replace with your HiveMQ Cloud or Mosquitto broker details
    const val BROKER_URL = "ssl://your-broker.hivemq.cloud:8883"
    const val CLIENT_ID = "SmartSenseAI-Android"
    const val USERNAME = "your_mqtt_username"
    const val PASSWORD = "your_mqtt_password"

    // Topics — matches ESP32 publish topics
    const val TOPIC_TEMPERATURE = "smartsense/sensors/temperature"
    const val TOPIC_HUMIDITY    = "smartsense/sensors/humidity"
    const val TOPIC_DISTANCE    = "smartsense/sensors/distance"
    const val TOPIC_GAS         = "smartsense/sensors/gas"
    const val TOPIC_ALL_SENSORS = "smartsense/sensors/#"
}
