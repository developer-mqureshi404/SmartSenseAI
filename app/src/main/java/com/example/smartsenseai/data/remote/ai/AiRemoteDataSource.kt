package com.example.smartsenseai.data.remote.ai

import com.example.smartsenseai.data.repository.ThemePreferenceRepository
import com.example.smartsenseai.domain.model.ChatMessage
import com.example.smartsenseai.domain.model.GeminiModel
import com.example.smartsenseai.domain.model.Sensor
import com.example.smartsenseai.utils.Constants
import com.example.smartsenseai.utils.Result
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class AiRemoteDataSource @Inject constructor(
    private val geminiApiService: GeminiApiService,
    private val themeRepo: ThemePreferenceRepository
) {

    private suspend fun activeModel(): String =
        themeRepo.selectedModel.first().id

    /**
     * Sends a user message to Gemini with:
     * - Full conversation history (so Gemini remembers context)
     * - Live sensor data injected as a system instruction
     */
    suspend fun chat(
        userMessage: String,
        sensorContext: List<Sensor>,
        history: List<ChatMessage> = emptyList()
    ): Result<String> = safeApiCall {

        val systemInstruction = GeminiContent(
            role = "user",
            parts = listOf(GeminiPart(buildSystemPrompt(sensorContext)))
        )

        // Build conversation history in Gemini format
        // Gemini alternates: user → model → user → model ...
        val historyContents = history.map { msg ->
            GeminiContent(
                role = if (msg.isFromUser) "user" else "model",
                parts = listOf(GeminiPart(msg.content))
            )
        }

        val contents = historyContents + GeminiContent(
            role = "user",
            parts = listOf(GeminiPart(userMessage))
        )

        val response = geminiApiService.generateContent(
            model = activeModel(),
            apiKey = Constants.GEMINI_API_KEY,
            request = GeminiRequest(
                contents = contents,
                systemInstruction = systemInstruction,
                generationConfig = GeminiGenerationConfig(
                    temperature = 0.7,
                    maxOutputTokens = 1024
                )
            )
        )

        extractText(response)
    }

    /**
     * Asks Gemini to analyze sensor data and return predictive insights.
     */
    suspend fun getInsights(sensors: List<Sensor>): Result<String> = safeApiCall {
        val prompt = buildInsightPrompt(sensors)

        val response = geminiApiService.generateContent(
            model = activeModel(),
            apiKey = Constants.GEMINI_API_KEY,
            request = GeminiRequest(
                contents = listOf(
                    GeminiContent(
                        role = "user",
                        parts = listOf(GeminiPart(prompt))
                    )
                ),
                generationConfig = GeminiGenerationConfig(temperature = 0.4)
            )
        )

        extractText(response)
    }

    // ── Helpers ─────────────────────────────────────────────────────────────

    private fun extractText(response: GeminiResponse): String {
        return response.candidates
            ?.firstOrNull()
            ?.content
            ?.parts
            ?.firstOrNull()
            ?.text
            ?: throw Exception("No response from Gemini. Check your API key.")
    }

    private fun buildSystemPrompt(sensors: List<Sensor>): String {
        val sensorSummary = if (sensors.isEmpty()) {
            "No sensors connected yet."
        } else {
            sensors.joinToString("\n") {
                "• ${it.name} (${it.type.displayName}): ${it.value} ${it.unit} — Status: ${it.status.value} — Location: ${it.location}"
            }
        }
        return """
            You are SmartSenseAI, an intelligent IoT assistant embedded in an Android app.
            You monitor real-time sensor data from an ESP32 microcontroller.
            
            Current live sensor readings:
            $sensorSummary
            
            Your responsibilities:
            - Answer questions about sensor readings clearly and concisely
            - Detect anomalies or dangerous readings
            - Give actionable recommendations
            - Explain sensor data in simple terms
            - Keep answers short (2-4 sentences unless asked for more)
        """.trimIndent()
    }

    private fun buildInsightPrompt(sensors: List<Sensor>): String {
        if (sensors.isEmpty()) {
            return "No sensor data available yet. Return a friendly message asking the user to connect their ESP32 sensors."
        }
        val data = sensors.joinToString("\n") {
            "- ${it.name}: ${it.value} ${it.unit} (${it.type.displayName})"
        }
        return """
            Analyze this IoT sensor data and provide exactly 3 predictive insights or alerts.
            Format each insight as: TITLE | DESCRIPTION | SEVERITY (low/medium/high/critical)
            
            Sensor data:
            $data
        """.trimIndent()
    }

    private suspend fun <T> safeApiCall(block: suspend () -> T): Result<T> = try {
        Result.Success(block())
    } catch (e: Exception) {
        Result.Error(e)
    }
}
