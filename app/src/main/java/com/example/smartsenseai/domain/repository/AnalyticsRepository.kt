package com.example.smartsenseai.domain.repository

import com.example.smartsenseai.domain.model.AnalyticsSummary
import com.example.smartsenseai.utils.Result

interface AnalyticsRepository {
    suspend fun getSummary(): Result<AnalyticsSummary>
}
