package com.photoiq.ai.presentation.camera

import android.Manifest
import android.content.ContentValues
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import android.util.Size
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Exposure
import androidx.compose.material.icons.rounded.FlashAuto
import androidx.compose.material.icons.rounded.FlashOff
import androidx.compose.material.icons.rounded.FlashOn
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.photoiq.ai.ai.LocalImageAnalyzer
import com.photoiq.ai.camera.LevelSensor
import com.photoiq.ai.core.components.ViewfinderBracketsOverlay
import com.photoiq.ai.core.theme.LocalPhotoIQColors
import com.photoiq.ai.domain.model.CameraCapabilities
import com.photoiq.ai.domain.model.PhotoAnalysisMetrics
import com.photoiq.ai.domain.model.PhotographyMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun CameraScreen(
    activeMode: PhotographyMode?,
    gridDefault: Boolean,
    levelDefault: Boolean,
    lastCapturedUri: String?,
    liveMetrics: PhotoAnalysisMetrics?,
    onCapabilitiesUpdated: (CameraCapabilities) -> Unit,
    onLiveMetricsUpdated: (PhotoAnalysisMetrics) -> Unit,
    onPhotoCaptured: (String) -> Unit,
    onAskAiWithFrame: (String) -> Unit,
    onOpenGallery: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = LocalPhotoIQColors.current
    val scope = rememberCoroutineScope()

    var hasCameraPerm by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPerm = granted
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPerm) {
            permLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    if (!hasCameraPerm) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Camera Permission Needed",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "PhotoIQ AI uses CameraX locally to display a live viewfinder, check framing and sharpness, and capture photos only when you tap the shutter.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = { permLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.purple)
                ) {
                    Text("Grant Camera Access")
                }
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceVariant)
                ) {
                    Text("Open Android App Settings", color = colors.textPrimary)
                }
            }
        }
        return
    }

    val levelSensor = remember(context) { LevelSensor(context) }
    var rollDeg by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(levelSensor) {
        levelSensor.observeRollDegrees().collect { rollDeg = it }
    }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_OFF) }
    var showGrid by remember { mutableStateOf(gridDefault) }
    var showLevel by remember { mutableStateOf(levelDefault) }
    var timerSec by remember { mutableIntStateOf(0) }
    var countdownRemaining by remember { mutableIntStateOf(0) }
    var resolutionPreset by remember { mutableIntStateOf(0) } // 0=Auto Max, 1=1080p, 2=4:3 Balanced
    var showExposureControls by remember { mutableStateOf(false) }

    var camera by remember { mutableStateOf<Camera?>(null) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var zoomRatio by remember { mutableFloatStateOf(1.0f) }
    var minZoom by remember { mutableFloatStateOf(1.0f) }
    var maxZoom by remember { mutableFloatStateOf(1.0f) }
    var hasFlash by remember { mutableStateOf(false) }
    var exposureRange by remember { mutableStateOf(0..0) }
    var exposureIndex by remember { mutableIntStateOf(0) }
    var focusTapOffset by remember { mutableStateOf<Offset?>(null) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val previewView = remember { PreviewView(context) }
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }
    val localAnalyzer = remember { LocalImageAnalyzer() }

    DisposableEffect(Unit) {
        onDispose { analyzerExecutor.shutdown() }
    }

    LaunchedEffect(lensFacing, flashMode, resolutionPreset) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val hasBack = runCatching { provider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) }.getOrDefault(true)
            val hasFront = runCatching { provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) }.getOrDefault(false)

            val selector = CameraSelector.Builder().requireLensFacing(lensFacing).build()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            val resSelector = when (resolutionPreset) {
                1 -> ResolutionSelector.Builder()
                    .setResolutionStrategy(ResolutionStrategy(Size(1920, 1080), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
                    .build()
                2 -> ResolutionSelector.Builder()
                    .setResolutionStrategy(ResolutionStrategy(Size(2560, 1920), ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
                    .build()
                else -> ResolutionSelector.Builder()
                    .setResolutionStrategy(ResolutionStrategy.HIGHEST_AVAILABLE_STRATEGY)
                    .build()
            }

            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setFlashMode(flashMode)
                .setResolutionSelector(resSelector)
                .build()

            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
                .apply {
                    var lastAnalyzedMs = 0L
                    setAnalyzer(analyzerExecutor) { proxy ->
                        val now = System.currentTimeMillis()
                        if (now - lastAnalyzedMs >= 950L) {
                            lastAnalyzedMs = now
                            runCatching {
                                val bmp = proxy.toBitmap()
                                val metrics = localAnalyzer.analyzeBitmap(bmp)
                                onLiveMetricsUpdated(metrics)
                            }
                        }
                        proxy.close()
                    }
                }

            runCatching {
                provider.unbindAll()
                val boundCamera = provider.bindToLifecycle(
                    lifecycleOwner,
                    selector,
                    preview,
                    capture,
                    analysis
                )
                camera = boundCamera
                imageCapture = capture

                val info = boundCamera.cameraInfo
                val zoomState = info.zoomState.value
                minZoom = zoomState?.minZoomRatio ?: 1.0f
                maxZoom = zoomState?.maxZoomRatio ?: 1.0f
                zoomRatio = zoomState?.zoomRatio ?: 1.0f
                hasFlash = info.hasFlashUnit()

                val expState = info.exposureState
                exposureRange = if (expState.isExposureCompensationSupported) {
                    expState.exposureCompensationRange.lower..expState.exposureCompensationRange.upper
                } else 0..0
                exposureIndex = expState.exposureCompensationIndex

                onCapabilitiesUpdated(
                    CameraCapabilities(
                        hasBackCamera = hasBack,
                        hasFrontCamera = hasFront,
                        hasFlashUnit = hasFlash,
                        minZoomRatio = minZoom,
                        maxZoomRatio = maxZoom,
                        exposureCompRange = exposureRange,
                        exposureCompStep = expState.exposureCompensationStep.toFloat(),
                        supportedResolutions = listOf("Max Sensor", "1080p HD", "4:3 Balanced")
                    )
                )
            }.onFailure { err ->
                statusBanner = "Camera error: ${err.message}"
            }
        }, ContextCompat.getMainExecutor(context))
    }

    fun captureToMediaStore() {
        val cap = imageCapture ?: return
        val filename = "PhotoIQ_${System.currentTimeMillis()}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PhotoIQ")
            }
        }
        val outputOptions = ImageCapture.OutputFileOptions.Builder(
            context.contentResolver,
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            values
        ).build()

        cap.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    val savedUri = output.savedUri?.toString()
                    statusBanner = "Saved to Gallery"
                    if (savedUri != null) onPhotoCaptured(savedUri)
                }

                override fun onError(exception: ImageCaptureException) {
                    statusBanner = "Capture failed: ${exception.message}"
                }
            }
        )
    }

    fun captureTempForAskAi() {
        val cap = imageCapture ?: return
        val tempFile = File(context.cacheDir, "askai_preview_${System.currentTimeMillis()}.jpg")
        val outputOptions = ImageCapture.OutputFileOptions.Builder(tempFile).build()
        cap.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    onAskAiWithFrame(Uri.fromFile(tempFile).toString())
                }

                override fun onError(exception: ImageCaptureException) {
                    statusBanner = "Could not snapshot scene: ${exception.message}"
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Real CameraX PreviewView + Tap-to-Focus
        AndroidView(
            factory = {
                previewView.apply {
                    scaleType = PreviewView.ScaleType.FILL_CENTER
                    setOnTouchListener { v, event ->
                        if (event.action == MotionEvent.ACTION_UP) {
                            val point = meteringPointFactory.createPoint(event.x, event.y)
                            val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
                                .setAutoCancelDuration(3, TimeUnit.SECONDS)
                                .build()
                            camera?.cameraControl?.startFocusAndMetering(action)
                            focusTapOffset = Offset(event.x, event.y)
                            v.performClick()
                        }
                        true
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Grid Overlay
        if (showGrid) {
            ViewfinderBracketsOverlay(
                modifier = Modifier.fillMaxSize().padding(16.dp),
                color = Color.White.copy(alpha = 0.42f),
                strokeWidth = 1.dp,
                bracketLength = 16.dp,
                showRuleOfThirds = true
            )
        }

        // Tap-to-focus ring
        focusTapOffset?.let { pt ->
            Box(
                modifier = Modifier
                    .offset { IntOffset((pt.x - 32f).roundToInt(), (pt.y - 32f).roundToInt()) }
                    .size(64.dp)
                    .border(1.5.dp, colors.gold, CircleShape)
            )
            LaunchedEffect(pt) {
                delay(1200)
                focusTapOffset = null
            }
        }

        // Horizon Level Indicator
        if (showLevel) {
            val isLevel = abs(rollDeg) <= 1.5f
            Row(
                modifier = Modifier
                    .align(Alignment.Center)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.52f))
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Canvas(modifier = Modifier.size(width = 36.dp, height = 10.dp)) {
                    drawLine(
                        color = if (isLevel) colors.success else Color.White.copy(alpha = 0.7f),
                        start = Offset(0f, size.height / 2f),
                        end = Offset(size.width, size.height / 2f),
                        strokeWidth = 2.dp.toPx()
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isLevel) "LEVEL" else "${rollDeg}°",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isLevel) colors.success else Color.White
                )
            }
        }

        // Top Camera Toolbar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp).clickable(onClick = onBack)
                )

                if (hasFlash) {
                    Icon(
                        imageVector = when (flashMode) {
                            ImageCapture.FLASH_MODE_ON -> Icons.Rounded.FlashOn
                            ImageCapture.FLASH_MODE_AUTO -> Icons.Rounded.FlashAuto
                            else -> Icons.Rounded.FlashOff
                        },
                        contentDescription = "Flash",
                        tint = if (flashMode == ImageCapture.FLASH_MODE_OFF) Color.White else colors.gold,
                        modifier = Modifier.size(22.dp).clickable {
                            flashMode = when (flashMode) {
                                ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_AUTO
                                ImageCapture.FLASH_MODE_AUTO -> ImageCapture.FLASH_MODE_ON
                                else -> ImageCapture.FLASH_MODE_OFF
                            }
                        }
                    )
                }

                Icon(
                    imageVector = Icons.Rounded.GridOn,
                    contentDescription = "Grid",
                    tint = if (showGrid) colors.purple else Color.White,
                    modifier = Modifier.size(22.dp).clickable { showGrid = !showGrid }
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        timerSec = when (timerSec) {
                            0 -> 3
                            3 -> 10
                            else -> 0
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Timer",
                        tint = if (timerSec > 0) colors.gold else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                    if (timerSec > 0) {
                        Text(
                            text = "${timerSec}s",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.gold
                        )
                    }
                }

                if (exposureRange.first < exposureRange.last) {
                    Icon(
                        imageVector = Icons.Rounded.Exposure,
                        contentDescription = "Exposure",
                        tint = if (showExposureControls) colors.gold else Color.White,
                        modifier = Modifier.size(22.dp).clickable { showExposureControls = !showExposureControls }
                    )
                }

                Text(
                    text = when (resolutionPreset) {
                        1 -> "HD"
                        2 -> "4:3"
                        else -> "MAX"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.blue,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable { resolutionPreset = (resolutionPreset + 1) % 3 }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }

            // Live On-Device AI Guidance Pill
            Spacer(modifier = Modifier.height(8.dp))
            liveMetrics?.let { m ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.58f))
                        .border(0.6.dp, colors.purple.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeMode?.let { "${it.title} Guidance" } ?: "On-Device Live Coach",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.purple,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = m.liveGuidanceHints.firstOrNull() ?: "Steady frame",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 2
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Q ${m.overallScore}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (m.overallScore >= 70) colors.success else colors.gold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Countdown Overlay
        if (countdownRemaining > 0) {
            Text(
                text = "$countdownRemaining",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 68.sp),
                color = colors.gold,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Bottom Camera Controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            statusBanner?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.gold,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            }

            AnimatedVisibility(visible = showExposureControls && exposureRange.first < exposureRange.last) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("EV", style = MaterialTheme.typography.labelMedium, color = Color.White)
                    Slider(
                        value = exposureIndex.toFloat(),
                        onValueChange = { v ->
                            val idx = v.roundToInt().coerceIn(exposureRange.first, exposureRange.last)
                            exposureIndex = idx
                            camera?.cameraControl?.setExposureCompensationIndex(idx)
                        },
                        valueRange = exposureRange.first.toFloat()..exposureRange.last.toFloat(),
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        colors = SliderDefaults.colors(thumbColor = colors.gold, activeTrackColor = colors.gold)
                    )
                    Text("$exposureIndex", style = MaterialTheme.typography.labelMedium, color = colors.gold)
                }
            }

            // Zoom Controls (bounded strictly to device supported zoom range)
            if (maxZoom > minZoom) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "%.1f×".format(zoomRatio),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.blue,
                        fontWeight = FontWeight.Bold
                    )
                    Slider(
                        value = zoomRatio,
                        onValueChange = { z ->
                            zoomRatio = z
                            camera?.cameraControl?.setZoomRatio(z)
                        },
                        valueRange = minZoom..maxZoom.coerceAtMost(10f),
                        modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                        colors = SliderDefaults.colors(thumbColor = colors.blue, activeTrackColor = colors.blue)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Gallery Thumbnail Shortcut
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(colors.surfaceVariant)
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenGallery),
                    contentAlignment = Alignment.Center
                ) {
                    if (lastCapturedUri != null) {
                        AsyncImage(
                            model = lastCapturedUri,
                            contentDescription = "Latest photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(Icons.Rounded.PhotoLibrary, contentDescription = "Gallery", tint = Color.White)
                    }
                }

                // Manual Ask AI Trigger (Never uploads automatically!)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.blueDeep.copy(alpha = 0.90f))
                        .border(1.dp, colors.blue, RoundedCornerShape(50))
                        .clickable { captureTempForAskAi() }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Ask AI",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ask AI",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }

                // Shutter Button
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(3.dp, Color.White, CircleShape)
                        .padding(5.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable {
                            if (timerSec == 0) {
                                captureToMediaStore()
                            } else if (countdownRemaining == 0) {
                                scope.launch {
                                    for (s in timerSec downTo 1) {
                                        countdownRemaining = s
                                        delay(1000)
                                    }
                                    countdownRemaining = 0
                                    captureToMediaStore()
                                }
                            }
                        }
                )

                // Switch Front / Back Lens
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .clickable {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                CameraSelector.LENS_FACING_FRONT
                            } else {
                                CameraSelector.LENS_FACING_BACK
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cameraswitch,
                        contentDescription = "Switch Camera",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
