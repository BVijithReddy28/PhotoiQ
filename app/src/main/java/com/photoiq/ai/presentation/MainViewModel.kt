package com.photoiq.ai.presentation

import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.photoiq.ai.data.local.datastore.PreferencesManager
import com.photoiq.ai.data.repository.LocationRepository
import com.photoiq.ai.data.repository.PhotographyCatalog
import com.photoiq.ai.data.repository.PhotoIQRepository
import com.photoiq.ai.domain.model.AiPhotographyGuidance
import com.photoiq.ai.domain.model.AskAiMessage
import com.photoiq.ai.domain.model.CameraCapabilities
import com.photoiq.ai.domain.model.ExifMetadata
import com.photoiq.ai.domain.model.LocalGalleryPhoto
import com.photoiq.ai.domain.model.PhotoAnalysisMetrics
import com.photoiq.ai.domain.model.PhotographyMode
import com.photoiq.ai.domain.model.PhotographyTip
import com.photoiq.ai.domain.model.SolarGoldenHourInfo
import com.photoiq.ai.domain.model.StudioAdjustments
import com.photoiq.ai.domain.model.ThemeMode
import com.photoiq.ai.domain.model.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PhotoIQUiState(
    val galleryPhotos: List<LocalGalleryPhoto> = emptyList(),
    val hasMediaPermission: Boolean = false,
    val isLoadingGallery: Boolean = false,
    val selectedPhotoUri: String? = null,
    val selectedPhotoExif: ExifMetadata? = null,
    val studioMetrics: PhotoAnalysisMetrics? = null,
    val isAnalyzingStudio: Boolean = false,
    val studioAdjustments: StudioAdjustments = StudioAdjustments(),
    val studioSaveMessage: String? = null,
    val cameraCapabilities: CameraCapabilities = CameraCapabilities(),
    val liveCameraMetrics: PhotoAnalysisMetrics? = null,
    val activeCameraMode: PhotographyMode? = null,
    val askAiMessages: List<AskAiMessage> = emptyList(),
    val isAskingAi: Boolean = false,
    val pendingAskAiImageUri: String? = null,
    val pendingAskAiQuestion: String? = null,
    val showCloudConsentDialog: Boolean = false,
    val goldenHourInfo: SolarGoldenHourInfo? = null,
    val unreadTipBadge: Boolean = true,
    val currentTipIndex: Int = 0
)

@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val repository: PhotoIQRepository,
    private val preferencesManager: PreferencesManager,
    private val locationRepository: LocationRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesManager.preferencesFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = UserPreferences()
    )

    val aiHistory = repository.observeAiHistory().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _uiState = MutableStateFlow(PhotoIQUiState())
    val uiState: StateFlow<PhotoIQUiState> = _uiState.asStateFlow()

    init {
        refreshMediaPermissionAndLoad()
    }

    fun hasReadMediaPermission(): Boolean {
        val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            android.Manifest.permission.READ_MEDIA_IMAGES
        } else {
            android.Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
    }

    fun refreshMediaPermissionAndLoad() {
        val granted = hasReadMediaPermission()
        _uiState.update { it.copy(hasMediaPermission = granted) }
        if (granted) {
            loadGallery()
        }
    }

    fun loadGallery() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingGallery = true) }
            val photos = repository.loadGalleryPhotos(limit = 180)
            _uiState.update {
                it.copy(
                    galleryPhotos = photos,
                    isLoadingGallery = false,
                    hasMediaPermission = hasReadMediaPermission()
                )
            }
        }
    }

    fun selectPhotoForViewerOrStudio(uriString: String) {
        _uiState.update {
            it.copy(
                selectedPhotoUri = uriString,
                studioAdjustments = StudioAdjustments(),
                studioSaveMessage = null
            )
        }
        viewModelScope.launch {
            val uri = Uri.parse(uriString)
            val exif = repository.readExif(uri)
            _uiState.update { it.copy(selectedPhotoExif = exif, isAnalyzingStudio = true) }
            val metrics = repository.analyzePhoto(uri)
            _uiState.update { it.copy(studioMetrics = metrics, isAnalyzingStudio = false) }
        }
    }

    fun updateStudioAdjustments(adjustments: StudioAdjustments) {
        _uiState.update { it.copy(studioAdjustments = adjustments, studioSaveMessage = null) }
    }

    fun saveStudioEditedCopy() {
        val uriStr = _uiState.value.selectedPhotoUri ?: return
        val adj = _uiState.value.studioAdjustments
        viewModelScope.launch {
            _uiState.update { it.copy(isAnalyzingStudio = true, studioSaveMessage = null) }
            val saved = repository.saveEditedCopy(Uri.parse(uriStr), adj)
            _uiState.update {
                it.copy(
                    isAnalyzingStudio = false,
                    studioSaveMessage = if (saved != null) {
                        "Saved edited copy to Pictures/PhotoIQ Studio"
                    } else {
                        "Could not export edited copy."
                    }
                )
            }
            if (saved != null) loadGallery()
        }
    }

    fun updateCameraCapabilities(caps: CameraCapabilities) {
        _uiState.update { it.copy(cameraCapabilities = caps) }
    }

    fun updateLiveCameraMetrics(metrics: PhotoAnalysisMetrics) {
        _uiState.update { it.copy(liveCameraMetrics = metrics) }
    }

    fun setActiveCameraMode(mode: PhotographyMode?) {
        _uiState.update { it.copy(activeCameraMode = mode) }
    }

    fun prepareAskAiWithPhoto(uriString: String?) {
        _uiState.update { it.copy(pendingAskAiImageUri = uriString) }
    }

    fun submitAskAiQuestion(
        question: String,
        imageUriString: String? = _uiState.value.pendingAskAiImageUri,
        modeHint: PhotographyMode? = _uiState.value.activeCameraMode
    ) {
        val trimmed = question.trim()
        if (trimmed.isBlank()) return

        val prefs = preferences.value
        if (imageUriString != null && !prefs.cloudAiConsentGranted) {
            _uiState.update {
                it.copy(
                    pendingAskAiImageUri = imageUriString,
                    pendingAskAiQuestion = trimmed,
                    showCloudConsentDialog = true
                )
            }
            return
        }

        executeAskAi(trimmed, imageUriString, modeHint, allowCloud = prefs.cloudAiConsentGranted)
    }

    fun resolveCloudConsent(granted: Boolean) {
        viewModelScope.launch {
            preferencesManager.setCloudAiConsent(granted)
            val q = _uiState.value.pendingAskAiQuestion
            val img = _uiState.value.pendingAskAiImageUri
            _uiState.update { it.copy(showCloudConsentDialog = false, pendingAskAiQuestion = null) }
            if (q != null) {
                executeAskAi(q, img, _uiState.value.activeCameraMode, allowCloud = granted)
            }
        }
    }

    private fun executeAskAi(
        question: String,
        imageUriString: String?,
        modeHint: PhotographyMode?,
        allowCloud: Boolean
    ) {
        val userMsg = AskAiMessage(
            id = "u_${System.currentTimeMillis()}",
            isUser = true,
            text = question
        )
        _uiState.update {
            it.copy(
                askAiMessages = it.askAiMessages + userMsg,
                isAskingAi = true
            )
        }

        viewModelScope.launch {
            val locCtx = _uiState.value.goldenHourInfo?.let {
                "Sunrise ${it.sunriseLocal}, Sunset ${it.sunsetLocal}, Golden Hour ${it.eveningGoldenHour}"
            }
            val result = repository.askPhotographyAssistant(
                question = question,
                imageUri = imageUriString?.let { Uri.parse(it) },
                modeHint = modeHint,
                locationContext = locCtx,
                history = _uiState.value.askAiMessages,
                allowCloudUpload = allowCloud
            )

            val guidance: AiPhotographyGuidance = result.getOrElse {
                PhotographyCatalog.buildOfflineGuidance(question, modeHint, _uiState.value.liveCameraMetrics)
            }
            val botMsg = AskAiMessage(
                id = "a_${System.currentTimeMillis()}",
                isUser = false,
                text = guidance.sceneUnderstanding,
                structuredGuidance = guidance
            )
            _uiState.update {
                it.copy(
                    askAiMessages = it.askAiMessages + botMsg,
                    isAskingAi = false
                )
            }
        }
    }

    fun clearAskAiSession() {
        _uiState.update { it.copy(askAiMessages = emptyList(), pendingAskAiImageUri = null) }
    }

    fun refreshGoldenHourIfEnabled() {
        viewModelScope.launch {
            if (preferences.value.locationContextEnabled && locationRepository.hasLocationPermission()) {
                val info = locationRepository.getOneTimeGoldenHourInfo()
                _uiState.update { it.copy(goldenHourInfo = info) }
            }
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { preferencesManager.setThemeMode(mode) }
    }

    fun setCloudConsent(granted: Boolean) {
        viewModelScope.launch { preferencesManager.setCloudAiConsent(granted) }
    }

    fun setLocationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.setLocationEnabled(enabled)
            if (enabled) {
                val info = locationRepository.getOneTimeGoldenHourInfo()
                _uiState.update { it.copy(goldenHourInfo = info) }
            } else {
                _uiState.update { it.copy(goldenHourInfo = null) }
            }
        }
    }

    fun setGridDefault(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setGridDefault(enabled) }
    }

    fun setLevelDefault(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setLevelDefault(enabled) }
    }

    fun setBackendBaseUrl(url: String) {
        viewModelScope.launch { preferencesManager.setBackendBaseUrl(url) }
    }

    fun setLanguageCode(code: String) {
        viewModelScope.launch { preferencesManager.setLanguageCode(code) }
    }

    fun setVoiceInputEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.setVoiceInputEnabled(enabled) }
    }

    fun clearAnalysisCache() {
        viewModelScope.launch { repository.clearAnalysisCache() }
    }

    fun cycleDailyTip() {
        _uiState.update {
            it.copy(
                currentTipIndex = (it.currentTipIndex + 1) % PhotographyCatalog.dailyTips.size,
                unreadTipBadge = false
            )
        }
    }

    fun markTipRead() {
        _uiState.update { it.copy(unreadTipBadge = false) }
    }

    fun currentTip(): PhotographyTip =
        PhotographyCatalog.dailyTips[_uiState.value.currentTipIndex % PhotographyCatalog.dailyTips.size]

    fun createDeleteRequestIntent(uris: List<Uri>) = repository.createDeleteRequestIntent(uris)

    fun deletePreAndroid11(uri: Uri, onDone: () -> Unit) {
        viewModelScope.launch {
            if (repository.deletePreAndroid11(uri)) {
                loadGallery()
                onDone()
            }
        }
    }
}
