package com.example.smartsenseai.domain.repository

import com.example.smartsenseai.domain.model.AiInsight
import com.example.smartsenseai.domain.model.ChatMessage
import com.example.smartsenseai.utils.Result
import kotlinx.coroutines.flow.Flow

interface AiRepository {
    suspend fun getInsights(): Result<List<AiInsight>>
    fun observeChatHistory(): Flow<List<ChatMessage>>
    suspend fun sendMessage(userMessage: String): Result<ChatMessage>
}
