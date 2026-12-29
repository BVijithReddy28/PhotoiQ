package com.photoiq.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.photoiq.ai.core.components.BottomNavTab
import com.photoiq.ai.core.components.PhotoIQBottomBar
import com.photoiq.ai.core.theme.PhotoIQTheme
import com.photoiq.ai.domain.model.PhotographyMode
import com.photoiq.ai.presentation.MainViewModel
import com.photoiq.ai.presentation.askai.AskAiScreen
import com.photoiq.ai.presentation.camera.CameraScreen
import com.photoiq.ai.presentation.gallery.GalleryScreen
import com.photoiq.ai.presentation.home.HomeScreen
import com.photoiq.ai.presentation.poses.PoseDirectorScreen
import com.photoiq.ai.presentation.scenes.SceneGuideScreen
import com.photoiq.ai.presentation.settings.SettingsScreen
import com.photoiq.ai.presentation.splash.BrandSplashOverlay
import com.photoiq.ai.presentation.studio.StudioScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PhotoIQRoot()
        }
    }
}

private object Routes {
    const val HOME = "home"
    const val CAMERA = "camera"
    const val STUDIO = "studio"
    const val GALLERY = "gallery"
    const val SETTINGS = "settings"
    const val ASK_AI = "ask_ai"
    const val POSES = "poses"
    const val SCENES = "scenes"
}

@Composable
fun PhotoIQRoot(viewModel: MainViewModel = hiltViewModel()) {
    val prefs by viewModel.preferences.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showBrandSplash by remember { mutableStateOf(true) }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    LaunchedEffect(prefs.locationContextEnabled) {
        if (prefs.locationContextEnabled) {
            viewModel.refreshGoldenHourIfEnabled()
        }
    }

    PhotoIQTheme(themeMode = prefs.themeMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            val showBottomBar = currentRoute in setOf(
                Routes.HOME,
                Routes.STUDIO,
                Routes.GALLERY,
                Routes.SETTINGS
            )

            Scaffold(
                bottomBar = {
                    if (showBottomBar) {
                        PhotoIQBottomBar(
                            currentRoute = currentRoute,
                            onNavigate = { tab: BottomNavTab ->
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME,
                    modifier = Modifier.padding(
                        bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp
                    )
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            recentShots = uiState.galleryPhotos,
                            hasMediaPermission = uiState.hasMediaPermission,
                            dailyTip = viewModel.currentTip(),
                            unreadTipBadge = uiState.unreadTipBadge,
                            onRequestMediaPermission = { navController.navigate(Routes.GALLERY) },
                            onOpenCamera = {
                                viewModel.setActiveCameraMode(null)
                                navController.navigate(Routes.CAMERA)
                            },
                            onOpenAskAi = { navController.navigate(Routes.ASK_AI) },
                            onOpenPoseDirector = { navController.navigate(Routes.POSES) },
                            onOpenSceneGuide = { navController.navigate(Routes.SCENES) },
                            onOpenStudio = { navController.navigate(Routes.STUDIO) },
                            onOpenGallery = { navController.navigate(Routes.GALLERY) },
                            onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                            onOpenMode = { mode ->
                                viewModel.setActiveCameraMode(mode)
                                navController.navigate(Routes.SCENES)
                            },
                            onOpenPhoto = { uri ->
                                viewModel.selectPhotoForViewerOrStudio(uri)
                                navController.navigate(Routes.GALLERY)
                            },
                            onTipInteracted = { viewModel.markTipRead() }
                        )
                    }

                    composable(Routes.CAMERA) {
                        CameraScreen(
                            activeMode = uiState.activeCameraMode,
                            gridDefault = prefs.gridOverlayDefault,
                            levelDefault = prefs.levelIndicatorDefault,
                            lastCapturedUri = uiState.galleryPhotos.firstOrNull()?.uriString,
                            liveMetrics = uiState.liveCameraMetrics,
                            onCapabilitiesUpdated = viewModel::updateCameraCapabilities,
                            onLiveMetricsUpdated = viewModel::updateLiveCameraMetrics,
                            onPhotoCaptured = { uri ->
                                viewModel.loadGallery()
                                viewModel.selectPhotoForViewerOrStudio(uri)
                            },
                            onAskAiWithFrame = { tempUri ->
                                viewModel.prepareAskAiWithPhoto(tempUri)
                                navController.navigate(Routes.ASK_AI)
                            },
                            onOpenGallery = { navController.navigate(Routes.GALLERY) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.STUDIO) {
                        StudioScreen(
                            selectedPhotoUri = uiState.selectedPhotoUri,
                            metrics = uiState.studioMetrics,
                            isAnalyzing = uiState.isAnalyzingStudio,
                            adjustments = uiState.studioAdjustments,
                            saveMessage = uiState.studioSaveMessage,
                            onPickPhoto = viewModel::selectPhotoForViewerOrStudio,
                            onOpenGalleryPicker = { navController.navigate(Routes.GALLERY) },
                            onUpdateAdjustments = viewModel::updateStudioAdjustments,
                            onSaveEditedCopy = viewModel::saveStudioEditedCopy,
                            onRequestAiCritic = { uri ->
                                viewModel.prepareAskAiWithPhoto(uri)
                                viewModel.submitAskAiQuestion(
                                    question = "Give a constructive Photo Critic review of this photograph: strengths, weaknesses, composition, lighting, and practical editing suggestions.",
                                    imageUriString = uri
                                )
                                navController.navigate(Routes.ASK_AI)
                            }
                        )
                    }

                    composable(Routes.GALLERY) {
                        GalleryScreen(
                            photos = uiState.galleryPhotos,
                            hasPermission = uiState.hasMediaPermission,
                            isLoading = uiState.isLoadingGallery,
                            selectedPhotoUri = uiState.selectedPhotoUri,
                            selectedExif = uiState.selectedPhotoExif,
                            onPermissionChanged = viewModel::refreshMediaPermissionAndLoad,
                            onRefresh = viewModel::loadGallery,
                            onSelectPhoto = viewModel::selectPhotoForViewerOrStudio,
                            onOpenInStudio = { uri ->
                                viewModel.selectPhotoForViewerOrStudio(uri)
                                navController.navigate(Routes.STUDIO)
                            },
                            onSendToAskAi = { uri ->
                                viewModel.prepareAskAiWithPhoto(uri)
                                navController.navigate(Routes.ASK_AI)
                            },
                            onRequestDeleteIntent = viewModel::createDeleteRequestIntent,
                            onDeletePreAndroid11 = viewModel::deletePreAndroid11
                        )
                    }

                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            preferences = prefs,
                            goldenHourInfo = uiState.goldenHourInfo,
                            onThemeChange = viewModel::setThemeMode,
                            onCloudConsentChange = viewModel::setCloudConsent,
                            onLocationToggle = viewModel::setLocationEnabled,
                            onGridDefaultChange = viewModel::setGridDefault,
                            onLevelDefaultChange = viewModel::setLevelDefault,
                            onBackendUrlChange = viewModel::setBackendBaseUrl,
                            onLanguageChange = viewModel::setLanguageCode,
                            onVoiceInputChange = viewModel::setVoiceInputEnabled,
                            onClearCache = viewModel::clearAnalysisCache
                        )
                    }

                    composable(Routes.ASK_AI) {
                        AskAiScreen(
                            attachedImageUri = uiState.pendingAskAiImageUri,
                            messages = uiState.askAiMessages,
                            isLoading = uiState.isAskingAi,
                            cloudConsentGranted = prefs.cloudAiConsentGranted,
                            voiceInputEnabled = prefs.voiceInputEnabled,
                            showConsentDialog = uiState.showCloudConsentDialog,
                            onSubmitQuestion = { q -> viewModel.submitAskAiQuestion(q) },
                            onResolveConsent = viewModel::resolveCloudConsent,
                            onClearSession = viewModel::clearAskAiSession,
                            onPickPhotoFromGallery = { navController.navigate(Routes.GALLERY) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.POSES) {
                        PoseDirectorScreen(
                            onTryInCamera = {
                                viewModel.setActiveCameraMode(PhotographyMode.PORTRAIT)
                                navController.navigate(Routes.CAMERA)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.SCENES) {
                        SceneGuideScreen(
                            initialMode = uiState.activeCameraMode,
                            cameraCapabilities = uiState.cameraCapabilities,
                            goldenHourInfo = uiState.goldenHourInfo,
                            onLaunchCameraMode = { mode ->
                                viewModel.setActiveCameraMode(mode)
                                navController.navigate(Routes.CAMERA)
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }

            if (showBrandSplash) {
                BrandSplashOverlay(onFinished = { showBrandSplash = false })
            }
        }
    }
}
