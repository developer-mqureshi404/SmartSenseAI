package com.example.smartsenseai.domain.model

data class Recommendation(
    val id: String,
    val title: String,
    val description: String,
    val action: String,          // short CTA e.g. "Open window", "Check sensor"
    val priority: RecommendationPriority,
    val relatedSensorId: String?,
    val timestamp: Long
)

enum class RecommendationPriority(val value: String) {
    LOW("low"),
    MEDIUM("medium"),
    HIGH("high");

    companion object {
        fun fromString(v: String) = entries.find { it.value == v } ?: LOW
    }
}
