package com.example.smartsenseai.domain.repository

import com.example.smartsenseai.domain.model.Alert

interface NotificationRepository {
    fun postAlertNotification(alert: Alert)
    fun postInsightNotification(title: String, body: String)
    fun cancelAll()
}
