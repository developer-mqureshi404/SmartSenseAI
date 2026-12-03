package com.example.smartsenseai.domain.usecase

import com.example.smartsenseai.domain.model.AiInsight
import com.example.smartsenseai.domain.repository.AiRepository
import com.example.smartsenseai.utils.Result
import javax.inject.Inject

class GetAiInsightsUseCase @Inject constructor(
    private val repository: AiRepository
) {
    suspend operator fun invoke(): Result<List<AiInsight>> = repository.getInsights()
}
