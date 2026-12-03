package com.example.smartsenseai.domain.usecase

import com.example.smartsenseai.domain.model.AnalyticsSummary
import com.example.smartsenseai.domain.repository.AnalyticsRepository
import com.example.smartsenseai.utils.Result
import javax.inject.Inject

class GetAnalyticsSummaryUseCase @Inject constructor(
    private val repository: AnalyticsRepository
) {
    suspend operator fun invoke(): Result<AnalyticsSummary> = repository.getSummary()
}
