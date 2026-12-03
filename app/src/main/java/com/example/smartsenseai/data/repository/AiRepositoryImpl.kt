package com.example.smartsenseai.data.repository

import com.example.smartsenseai.data.remote.ai.AiRemoteDataSource
import com.example.smartsenseai.domain.model.AiInsight
import com.example.smartsenseai.domain.model.AlertSeverity
import com.example.smartsenseai.domain.model.ChatMessage
import com.example.smartsenseai.domain.repository.AiRepository
import com.example.smartsenseai.domain.repository.SensorRepository
import com.example.smartsenseai.utils.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiRepositoryImpl @Inject constructor(
    private val aiRemoteDataSource: AiRemoteDataSource,
    private val sensorRepository: SensorRepository
) : AiRepository {

    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(emptyList())

    // ── Insights ─────────────────────────────────────────────────────────────

    override suspend fun getInsights(): Result<List<AiInsight>> {
        val sensors = sensorRepository.observeSensors().first()
        return when (val result = aiRemoteDataSource.getInsights(sensors)) {
            is Result.Success -> Result.Success(parseInsights(result.data))
            is Result.Error   -> Result.Error(result.exception)
            is Result.Loading -> Result.Loading
        }
    }

    /**
     * Parses Gemini's structured response:
     * "TITLE | DESCRIPTION | SEVERITY"  (one per line)
     */
    private fun parseInsights(raw: String): List<AiInsight> {
        val now = System.currentTimeMillis()
        return raw.lines()
            .filter { it.contains("|") }
            .mapNotNull { line ->
                val parts = line.split("|").map { it.trim() }
                if (parts.size >= 3) {
                    AiInsight(
                        id          = UUID.randomUUID().toString(),
                        title       = parts[0].removePrefix("-").trim(),
                        description = parts[1],
                        severity    = AlertSeverity.fromString(parts[2]),
                        confidence  = severityToConfidence(parts[2]),
                        timestamp   = now
                    )
                } else null
            }
            .ifEmpty {
                // Fallback: return the whole response as a single insight
                listOf(
                    AiInsight(
                        id          = UUID.randomUUID().toString(),
                        title       = "AI Analysis",
                        description = raw,
                        severity    = AlertSeverity.MEDIUM,
                        confidence  = 0.75f,
                        timestamp   = now
                    )
                )
            }
    }

    private fun severityToConfidence(severity: String): Float = when (severity.lowercase()) {
        "critical" -> 0.95f
        "high"     -> 0.85f
        "medium"   -> 0.70f
        else       -> 0.55f
    }

    // ── Chat ─────────────────────────────────────────────────────────────────

    override fun observeChatHistory(): Flow<List<ChatMessage>> = _chatHistory.asStateFlow()

    override suspend fun sendMessage(userMessage: String): Result<ChatMessage> {
        // 1. Append user message immediately so it shows in UI
        val userMsg = ChatMessage(
            id         = UUID.randomUUID().toString(),
            content    = userMessage,
            isFromUser = true,
            timestamp  = System.currentTimeMillis()
        )
        _chatHistory.value = _chatHistory.value + userMsg

        // 2. Build sensor context + call Gemini with full history
        val sensors = sensorRepository.observeSensors().first()
        return when (val result = aiRemoteDataSource.chat(
            userMessage   = userMessage,
            sensorContext = sensors,
            history       = _chatHistory.value.dropLast(1) // exclude the message we just added
        )) {
            is Result.Success -> {
                val aiMsg = ChatMessage(
                    id         = UUID.randomUUID().toString(),
                    content    = result.data,
                    isFromUser = false,
                    timestamp  = System.currentTimeMillis()
                )
                _chatHistory.value = _chatHistory.value + aiMsg
                Result.Success(aiMsg)
            }
            is Result.Error -> {
                // Add error message to chat so user sees it inline
                val errMsg = ChatMessage(
                    id         = UUID.randomUUID().toString(),
                    content    = "⚠️ ${result.message}",
                    isFromUser = false,
                    timestamp  = System.currentTimeMillis()
                )
                _chatHistory.value = _chatHistory.value + errMsg
                Result.Error(result.exception)
            }
            is Result.Loading -> Result.Loading
        }
    }
}
