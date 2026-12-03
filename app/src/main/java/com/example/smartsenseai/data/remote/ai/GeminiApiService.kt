package com.example.smartsenseai.data.remote.ai

import com.google.gson.annotations.SerializedName
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

// ── Request models ─────────────────────────────────────────────────────────

data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null,
    val generationConfig: GeminiGenerationConfig = GeminiGenerationConfig()
)

data class GeminiContent(
    val role: String,            // "user" | "model"
    val parts: List<GeminiPart>
)

data class GeminiPart(
    val text: String
)

data class GeminiGenerationConfig(
    val temperature: Double = 0.7,
    val maxOutputTokens: Int = 1024,
    val topP: Double = 0.95
)

// ── Response models ────────────────────────────────────────────────────────

data class GeminiResponse(
    val candidates: List<GeminiCandidate>?,
    val promptFeedback: GeminiPromptFeedback?
)

data class GeminiCandidate(
    val content: GeminiContent,
    val finishReason: String?,
    val index: Int
)

data class GeminiPromptFeedback(
    val blockReason: String?
)

// ── API interface ──────────────────────────────────────────────────────────

interface GeminiApiService {

    /**
     * POST https://generativelanguage.googleapis.com/v1beta/models/{model}:generateContent?key={apiKey}
     */
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}
