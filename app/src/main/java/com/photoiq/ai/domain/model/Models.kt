package com.photoiq.ai.domain.model

import androidx.annotation.DrawableRes

enum class ThemeMode {
    DARK, LIGHT, SYSTEM
}

enum class PhotographyMode(
    val id: String,
    val title: String,
    val subtitle: String
) {
    PORTRAIT("portrait", "Portrait", "Flattering angles, eye-level focus & natural skin light"),
    LANDSCAPE("landscape", "Landscape", "Horizon alignment, leading lines & foreground depth"),
    NIGHT("night", "Night", "Low-light stability, highlight control & shutter discipline"),
    MOON("moon", "Moon", "Lunar exposure discipline, zoom limits & tripod stability"),
    FOOD("food", "Food", "45° & overhead angles, directional side light & color warmth"),
    TRAVEL("travel", "Travel", "Architecture symmetry, scale & golden-hour storytelling"),
    NATURE("nature", "Nature", "Soft diffused light, macro focus & foliage separation"),
    WILDLIFE("wildlife", "Wildlife", "Subject patience, fast shutter & clean eye contact")
}

data class PhotographyTip(
    val id: String,
    val title: String,
    val summary: String,
    val detail: String,
    val exampleInstruction: String
)

data class PhotoAnalysisMetrics(
    val sharpnessScore: Int,         // 0..100 (Laplacian edge variance)
    val blurScore: Int,              // 0..100 (100 - sharpness)
    val brightnessScore: Int,        // 0..100
    val exposureBalanceScore: Int,   // 0..100
    val contrastScore: Int,          // 0..100
    val noiseEstimateScore: Int,     // 0..100 (lower is cleaner; higher = grain/noise)
    val colorBalanceScore: Int,      // 0..100
    val compositionScore: Int,       // 0..100 (Rule-of-Thirds subject energy balance)
    val overallScore: Int,           // 0..100
    val clippedHighlightsPct: Float,
    val crushedShadowsPct: Float,
    val liveGuidanceHints: List<String>,
    val suggestions: List<String>
)

data class AiPhotographyGuidance(
    val sceneUnderstanding: String,
    val recommendedCameraAngle: String,
    val composition: String,
    val lighting: String,
    val subjectPosition: String,
    val background: String,
    val poseSuggestions: String,
    val photographyStyle: String,
    val additionalTips: List<String>,
    val confidenceNote: String,
    val source: AiSource
)

enum class AiSource {
    ON_DEVICE,
    GEMINI_HYBRID
}

data class AskAiMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val structuredGuidance: AiPhotographyGuidance? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

data class CameraCapabilities(
    val hasBackCamera: Boolean = true,
    val hasFrontCamera: Boolean = true,
    val hasFlashUnit: Boolean = false,
    val minZoomRatio: Float = 1.0f,
    val maxZoomRatio: Float = 1.0f,
    val exposureCompRange: IntRange = 0..0,
    val exposureCompStep: Float = 0f,
    val supportedResolutions: List<String> = emptyList()
)

data class LocalGalleryPhoto(
    val id: Long,
    val uriString: String,
    val displayName: String,
    val dateTakenMs: Long,
    val width: Int,
    val height: Int,
    val sizeBytes: Long,
    val bucketName: String
)

data class ExifMetadata(
    val cameraMakeModel: String?,
    val aperture: String?,
    val exposureTime: String?,
    val iso: String?,
    val focalLength: String?,
    val dateTaken: String?,
    val dimensions: String?
)

data class PoseGuideItem(
    val id: String,
    val category: String,
    val title: String,
    val summary: String,
    val steps: List<String>,
    val cameraAngleTip: String,
    @DrawableRes val previewDrawable: Int
)

data class SceneGuideProfile(
    val mode: PhotographyMode,
    val bestAngle: String,
    val framing: String,
    val lighting: String,
    val subjectDistance: String,
    val composition: String,
    val recommendedSettings: String,
    @DrawableRes val previewDrawable: Int
)

data class StudioAdjustments(
    val exposure: Float = 0f,      // -1.0 .. +1.0
    val contrast: Float = 1f,      // 0.6 .. 1.6
    val saturation: Float = 1f,    // 0.0 .. 1.8
    val warmth: Float = 0f,        // -0.5 .. +0.5
    val shadowsLift: Float = 0f,   // 0.0 .. 0.5
    val highlightsTrim: Float = 0f,// 0.0 .. 0.5
    val straightenDeg: Float = 0f  // -15 .. +15
)

data class SolarGoldenHourInfo(
    val sunriseLocal: String,
    val sunsetLocal: String,
    val morningGoldenHour: String,
    val eveningGoldenHour: String,
    val latitude: Double,
    val longitude: Double
)

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val cloudAiConsentGranted: Boolean = false,
    val locationContextEnabled: Boolean = false,
    val gridOverlayDefault: Boolean = true,
    val levelIndicatorDefault: Boolean = true,
    val backendBaseUrl: String = "",
    val languageCode: String = "en",
    val voiceInputEnabled: Boolean = true
)
