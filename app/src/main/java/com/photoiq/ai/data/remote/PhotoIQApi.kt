package com.photoiq.ai.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Serializable
data class AskAiRequestDto(
    val question: String,
    val modeHint: String? = null,
    val imageBase64: String? = null,
    val mimeType: String? = "image/jpeg",
    val localMetricsSummary: String? = null,
    val locationContext: String? = null,
    val conversationHistory: List<HistoryTurnDto> = emptyList()
)

@Serializable
data class HistoryTurnDto(
    val role: String, // "user" | "assistant"
    val text: String
)

@Serializable
data class StructuredGuidanceDto(
    val sceneUnderstanding: String,
    val recommendedCameraAngle: String,
    val composition: String,
    val lighting: String,
    val subjectPosition: String,
    val background: String,
    val poseSuggestions: String,
    val photographyStyle: String,
    val additionalTips: List<String> = emptyList(),
    val confidenceNote: String
)

@Serializable
data class AskAiResponseDto(
    val ok: Boolean,
    val model: String? = null,
    val answerText: String,
    val guidance: StructuredGuidanceDto? = null,
    val error: String? = null
)

@Serializable
data class HealthDto(
    val ok: Boolean,
    val model: String? = null
)

interface PhotoIQApi {
    @GET("health")
    suspend fun health(): HealthDto

    @POST("api/v1/photography-guidance")
    suspend fun requestPhotographyGuidance(@Body request: AskAiRequestDto): AskAiResponseDto
}
