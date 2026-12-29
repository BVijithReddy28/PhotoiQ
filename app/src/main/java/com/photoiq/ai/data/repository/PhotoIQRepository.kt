package com.photoiq.ai.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.util.Base64
import com.photoiq.ai.ai.LocalImageAnalyzer
import com.photoiq.ai.data.local.datastore.PreferencesManager
import com.photoiq.ai.data.local.db.AiGuidanceDao
import com.photoiq.ai.data.local.db.AiGuidanceHistoryEntity
import com.photoiq.ai.data.local.db.PhotoAnalysisDao
import com.photoiq.ai.data.local.db.PhotoAnalysisEntity
import com.photoiq.ai.data.local.media.MediaStoreRepository
import com.photoiq.ai.data.remote.AskAiRequestDto
import com.photoiq.ai.data.remote.HistoryTurnDto
import com.photoiq.ai.data.remote.PhotoIQApi
import com.photoiq.ai.domain.model.AiPhotographyGuidance
import com.photoiq.ai.domain.model.AiSource
import com.photoiq.ai.domain.model.AskAiMessage
import com.photoiq.ai.domain.model.ExifMetadata
import com.photoiq.ai.domain.model.LocalGalleryPhoto
import com.photoiq.ai.domain.model.PhotoAnalysisMetrics
import com.photoiq.ai.domain.model.PhotographyMode
import com.photoiq.ai.domain.model.StudioAdjustments
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PhotoIQRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val mediaStoreRepository: MediaStoreRepository,
    private val localImageAnalyzer: LocalImageAnalyzer,
    private val photoAnalysisDao: PhotoAnalysisDao,
    private val aiGuidanceDao: AiGuidanceDao,
    private val preferencesManager: PreferencesManager,
    private val okHttpClient: OkHttpClient,
    private val json: Json
) {

    fun observeAiHistory(): Flow<List<AiGuidanceHistoryEntity>> = aiGuidanceDao.observeHistory()

    suspend fun loadGalleryPhotos(limit: Int = 200): List<LocalGalleryPhoto> =
        mediaStoreRepository.loadLocalPhotos(limit)

    suspend fun readExif(uri: Uri): ExifMetadata = mediaStoreRepository.readExifMetadata(uri)

    suspend fun analyzePhoto(uri: Uri, forceRefresh: Boolean = false): PhotoAnalysisMetrics? {
        val key = uri.toString()
        if (!forceRefresh) {
            val cached = photoAnalysisDao.getByUri(key)
            if (cached != null) {
                return PhotoAnalysisMetrics(
                    sharpnessScore = cached.sharpnessScore,
                    blurScore = cached.blurScore,
                    brightnessScore = cached.brightnessScore,
                    exposureBalanceScore = cached.exposureBalanceScore,
                    contrastScore = cached.contrastScore,
                    noiseEstimateScore = cached.noiseEstimateScore,
                    colorBalanceScore = cached.colorBalanceScore,
                    compositionScore = cached.compositionScore,
                    overallScore = cached.overallScore,
                    clippedHighlightsPct = 0f,
                    crushedShadowsPct = 0f,
                    liveGuidanceHints = cached.summaryHints.split("|").filter { it.isNotBlank() },
                    suggestions = emptyList()
                )
            }
        }

        val bitmap = mediaStoreRepository.decodeScaledBitmap(uri, maxEdge = 320) ?: return null
        val metrics = localImageAnalyzer.analyzeBitmap(bitmap)
        photoAnalysisDao.upsert(
            PhotoAnalysisEntity(
                uriString = key,
                sharpnessScore = metrics.sharpnessScore,
                blurScore = metrics.blurScore,
                brightnessScore = metrics.brightnessScore,
                exposureBalanceScore = metrics.exposureBalanceScore,
                contrastScore = metrics.contrastScore,
                noiseEstimateScore = metrics.noiseEstimateScore,
                colorBalanceScore = metrics.colorBalanceScore,
                compositionScore = metrics.compositionScore,
                overallScore = metrics.overallScore,
                summaryHints = metrics.liveGuidanceHints.joinToString("|"),
                analyzedAtMs = System.currentTimeMillis()
            )
        )
        return metrics
    }

    suspend fun saveEditedCopy(uri: Uri, adjustments: StudioAdjustments): Uri? =
        mediaStoreRepository.saveEditedCopy(uri, adjustments)

    fun createDeleteRequestIntent(uris: List<Uri>) = mediaStoreRepository.createDeleteRequestIntent(uris)

    suspend fun deletePreAndroid11(uri: Uri): Boolean = mediaStoreRepository.deletePreAndroid11(uri)

    fun isNetworkConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    suspend fun askPhotographyAssistant(
        question: String,
        imageUri: Uri?,
        modeHint: PhotographyMode?,
        locationContext: String?,
        history: List<AskAiMessage>,
        allowCloudUpload: Boolean
    ): Result<AiPhotographyGuidance> {
        val prefs = preferencesManager.preferencesFlow.first()
        val localMetrics = if (imageUri != null) analyzePhoto(imageUri, forceRefresh = true) else null

        if (!allowCloudUpload || !prefs.cloudAiConsentGranted) {
            val offline = PhotographyCatalog.buildOfflineGuidance(question, modeHint, localMetrics)
            saveHistory(question, offline)
            return Result.success(offline)
        }

        if (!isNetworkConnected()) {
            val offline = PhotographyCatalog.buildOfflineGuidance(question, modeHint, localMetrics).copy(
                confidenceNote = "Device appears offline. Showing on-device pixel analysis and photography guidance."
            )
            saveHistory(question, offline)
            return Result.success(offline)
        }

        return runCatching {
            val previewBytes = if (imageUri != null) {
                mediaStoreRepository.encodeJpegPreview(imageUri, maxEdge = 1024, quality = 80)
            } else null
            val b64 = previewBytes?.let { Base64.encodeToString(it, Base64.NO_WRAP) }

            val metricsSummary = localMetrics?.let {
                "Sharpness=${it.sharpnessScore}/100, ExposureBalance=${it.exposureBalanceScore}/100, " +
                    "Contrast=${it.contrastScore}/100, Brightness=${it.brightnessScore}/100, " +
                    "ClippedHighlights=${it.clippedHighlightsPct.toInt()}%, Composition=${it.compositionScore}/100"
            }

            val baseUrl = prefs.backendBaseUrl.let { if (it.endsWith("/")) it else "$it/" }
            val api = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(okHttpClient)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(PhotoIQApi::class.java)

            val response = api.requestPhotographyGuidance(
                AskAiRequestDto(
                    question = question,
                    modeHint = modeHint?.title,
                    imageBase64 = b64,
                    mimeType = if (b64 != null) "image/jpeg" else null,
                    localMetricsSummary = metricsSummary,
                    locationContext = locationContext,
                    conversationHistory = history.takeLast(6).map {
                        HistoryTurnDto(
                            role = if (it.isUser) "user" else "assistant",
                            text = it.text
                        )
                    }
                )
            )

            val g = response.guidance
            val guidance = if (g != null) {
                AiPhotographyGuidance(
                    sceneUnderstanding = g.sceneUnderstanding,
                    recommendedCameraAngle = g.recommendedCameraAngle,
                    composition = g.composition,
                    lighting = g.lighting,
                    subjectPosition = g.subjectPosition,
                    background = g.background,
                    poseSuggestions = g.poseSuggestions,
                    photographyStyle = g.photographyStyle,
                    additionalTips = g.additionalTips,
                    confidenceNote = g.confidenceNote,
                    source = AiSource.GEMINI_HYBRID
                )
            } else {
                AiPhotographyGuidance(
                    sceneUnderstanding = response.answerText,
                    recommendedCameraAngle = "See guidance summary above.",
                    composition = "Frame with balanced foreground and clean edges.",
                    lighting = "Use directional natural light where possible.",
                    subjectPosition = "Place focal point near a Rule-of-Thirds intersection.",
                    background = "Minimize bright distractions behind the subject.",
                    poseSuggestions = "Keep posture natural and relaxed.",
                    photographyStyle = modeHint?.title ?: "Natural Editorial",
                    additionalTips = emptyList(),
                    confidenceNote = "Cloud AI response (${response.model ?: "Gemini"})",
                    source = AiSource.GEMINI_HYBRID
                )
            }
            saveHistory(question, guidance)
            guidance
        }.recoverCatching { err ->
            val fallback = PhotographyCatalog.buildOfflineGuidance(question, modeHint, localMetrics).copy(
                confidenceNote = "Cloud proxy unavailable (${err.message ?: "connection error"}). Showing verified on-device guidance."
            )
            saveHistory(question, fallback)
            fallback
        }
    }

    private suspend fun saveHistory(prompt: String, guidance: AiPhotographyGuidance) {
        aiGuidanceDao.insert(
            AiGuidanceHistoryEntity(
                prompt = prompt,
                sceneUnderstanding = guidance.sceneUnderstanding,
                recommendedAngle = guidance.recommendedCameraAngle,
                compositionTip = guidance.composition,
                lightingTip = guidance.lighting,
                source = guidance.source.name,
                createdAtMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun clearAnalysisCache() {
        photoAnalysisDao.clearAll()
        aiGuidanceDao.clearHistory()
    }
}
