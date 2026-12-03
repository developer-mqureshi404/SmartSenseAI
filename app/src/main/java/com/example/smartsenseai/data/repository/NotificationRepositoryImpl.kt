package com.example.smartsenseai.data.repository

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.smartsenseai.domain.model.Alert
import com.example.smartsenseai.domain.model.AlertSeverity
import com.example.smartsenseai.domain.repository.NotificationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : NotificationRepository {

    companion object {
        const val CHANNEL_ALERTS   = "smartsense_alerts"
        const val CHANNEL_INSIGHTS = "smartsense_insights"
        private var notifId = 1000
    }

    init {
        createChannels()
    }

    private fun createChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ALERTS,
                    "Sensor Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply { description = "Critical sensor alerts from SmartSenseAI" }
            )
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_INSIGHTS,
                    "AI Insights",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply { description = "Smart recommendations and AI insights" }
            )
        }
    }

    override fun postAlertNotification(alert: Alert) {
        val priority = when (alert.severity) {
            AlertSeverity.CRITICAL, AlertSeverity.HIGH -> NotificationCompat.PRIORITY_HIGH
            else -> NotificationCompat.PRIORITY_DEFAULT
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("⚠️ ${alert.sensorName} Alert")
            .setContentText(alert.message)
            .setPriority(priority)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId++, notification)
        } catch (_: SecurityException) { /* POST_NOTIFICATIONS not granted */ }
    }

    override fun postInsightNotification(title: String, body: String) {
        val notification = NotificationCompat.Builder(context, CHANNEL_INSIGHTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId++, notification)
        } catch (_: SecurityException) { }
    }

    override fun cancelAll() {
        NotificationManagerCompat.from(context).cancelAll()
    }
}
