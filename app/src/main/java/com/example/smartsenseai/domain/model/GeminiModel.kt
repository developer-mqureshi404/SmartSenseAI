package com.example.smartsenseai.domain.model

/**
 * All currently available Gemini models via the Gemini API.
 * Source: https://ai.google.dev/gemini-api/docs/models/gemini
 */
enum class GeminiModel(
    val id: String,
    val displayName: String,
    val description: String,
    val speed: ModelSpeed,
    val intelligence: ModelIntelligence,
    val isFree: Boolean = true
) {
    GEMINI_2_0_FLASH(
        id = "gemini-2.0-flash",
        displayName = "Gemini 2.0 Flash",
        description = "Latest model. Next-gen speed & multimodal generation.",
        speed = ModelSpeed.FASTEST,
        intelligence = ModelIntelligence.HIGH
    ),
    GEMINI_1_5_FLASH(
        id = "gemini-1.5-flash",
        displayName = "Gemini 1.5 Flash",
        description = "Fast and versatile. Best for most IoT tasks.",
        speed = ModelSpeed.FAST,
        intelligence = ModelIntelligence.MEDIUM
    ),
    GEMINI_1_5_FLASH_8B(
        id = "gemini-1.5-flash-8b",
        displayName = "Gemini 1.5 Flash 8B",
        description = "Lightweight model. Best for high-volume simple tasks.",
        speed = ModelSpeed.FASTEST,
        intelligence = ModelIntelligence.LOW
    ),
    GEMINI_1_5_PRO(
        id = "gemini-1.5-pro",
        displayName = "Gemini 1.5 Pro",
        description = "Most intelligent. Best for complex sensor analysis.",
        speed = ModelSpeed.SLOW,
        intelligence = ModelIntelligence.HIGHEST
    );

    companion object {
        val default = GEMINI_2_0_FLASH

        fun fromId(id: String): GeminiModel =
            entries.find { it.id == id } ?: default
    }
}

enum class ModelSpeed(val label: String) {
    FASTEST("⚡ Fastest"),
    FAST("🚀 Fast"),
    SLOW("🧠 Thorough")
}

enum class ModelIntelligence(val label: String) {
    LOW("Basic"),
    MEDIUM("Smart"),
    HIGH("Very Smart"),
    HIGHEST("Most Powerful")
}
