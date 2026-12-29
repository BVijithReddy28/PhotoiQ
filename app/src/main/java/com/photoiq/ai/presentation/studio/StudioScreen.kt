package com.photoiq.ai.presentation.studio

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.photoiq.ai.core.theme.LocalPhotoIQColors
import com.photoiq.ai.data.local.media.MediaStoreRepository
import com.photoiq.ai.domain.model.PhotoAnalysisMetrics
import com.photoiq.ai.domain.model.StudioAdjustments

@Composable
fun StudioScreen(
    selectedPhotoUri: String?,
    metrics: PhotoAnalysisMetrics?,
    isAnalyzing: Boolean,
    adjustments: StudioAdjustments,
    saveMessage: String?,
    onPickPhoto: (String) -> Unit,
    onOpenGalleryPicker: () -> Unit,
    onUpdateAdjustments: (StudioAdjustments) -> Unit,
    onSaveEditedCopy: () -> Unit,
    onRequestAiCritic: (String) -> Unit
) {
    val colors = LocalPhotoIQColors.current

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPickPhoto(uri.toString())
    }

    val previewMatrix = remember(adjustments) {
        val androidCm = MediaStoreRepository.buildAdjustmentColorMatrix(adjustments)
        ColorMatrix(androidCm.array)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("PhotoIQ Studio", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                Text("On-device quality analysis, AI Critic & non-destructive edits", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            }
            Button(
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceVariant)
            ) {
                Icon(Icons.Rounded.PhotoLibrary, contentDescription = null, tint = colors.purple, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Pick Photo", color = colors.textPrimary)
            }
        }

        if (selectedPhotoUri == null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surface)
                    .border(0.8.dp, colors.border, RoundedCornerShape(18.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.purple, modifier = Modifier.size(38.dp))
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Select a Photograph to Analyze & Edit", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Inspect sharpness, exposure, noise, contrast, and Rule-of-Thirds composition locally, or request an AI Photo Critic.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.purple)
                        ) {
                            Text("System Photo Picker")
                        }
                        Button(
                            onClick = onOpenGalleryPicker,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceVariant)
                        ) {
                            Text("Browse Gallery", color = colors.textPrimary)
                        }
                    }
                }
            }
        } else {
            // Live Adjusted Image Preview
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.Black)
                    .border(0.8.dp, colors.border, RoundedCornerShape(18.dp))
            ) {
                AsyncImage(
                    model = selectedPhotoUri,
                    contentDescription = "Studio preview",
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.colorMatrix(previewMatrix),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer { rotationZ = adjustments.straightenDeg }
                )
                if (isAnalyzing) {
                    CircularProgressIndicator(
                        color = colors.purple,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            // Action Row: AI Photo Critic + Save Real Copy
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onRequestAiCritic(selectedPhotoUri) },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.blueDeep)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("AI Photo Critic")
                }
                Button(
                    onClick = onSaveEditedCopy,
                    enabled = !isAnalyzing,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = colors.purpleDeep)
                ) {
                    Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Copy")
                }
            }

            saveMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.success
                )
            }

            // Measured Quality Breakdown
            metrics?.let { m ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surface)
                        .border(0.8.dp, colors.border, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Measured Quality Analysis", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text(
                            text = "${m.overallScore}/100",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (m.overallScore >= 72) colors.success else colors.gold,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricPill("Sharpness", "${m.sharpnessScore}", colors.purple)
                        MetricPill("Exposure", "${m.exposureBalanceScore}", colors.blue)
                        MetricPill("Contrast", "${m.contrastScore}", colors.gold)
                        MetricPill("Composition", "${m.compositionScore}", colors.success)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricPill("Blur Index", "${m.blurScore}", colors.textSecondary)
                        MetricPill("Noise Est.", "${m.noiseEstimateScore}", colors.textSecondary)
                        MetricPill("Color Bal.", "${m.colorBalanceScore}", colors.textSecondary)
                        MetricPill("Brightness", "${m.brightnessScore}", colors.textSecondary)
                    }

                    if (m.suggestions.isNotEmpty()) {
                        Text("Suggested Adjustments (Preview Only Until Saved):", style = MaterialTheme.typography.labelMedium, color = colors.gold)
                        m.suggestions.forEach { s ->
                            Text("• $s", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                    }
                }
            }

            // Live Non-Destructive Sliders
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .border(0.8.dp, colors.border, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Manual Adjustments", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Row(
                        modifier = Modifier.clickable { onUpdateAdjustments(StudioAdjustments()) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset", tint = colors.purple, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Reset", style = MaterialTheme.typography.labelMedium, color = colors.purple)
                    }
                }

                AdjustmentSlider("Exposure", adjustments.exposure, -0.8f..0.8f) {
                    onUpdateAdjustments(adjustments.copy(exposure = it))
                }
                AdjustmentSlider("Contrast", adjustments.contrast, 0.6f..1.6f) {
                    onUpdateAdjustments(adjustments.copy(contrast = it))
                }
                AdjustmentSlider("Saturation", adjustments.saturation, 0.0f..1.8f) {
                    onUpdateAdjustments(adjustments.copy(saturation = it))
                }
                AdjustmentSlider("Warmth", adjustments.warmth, -0.5f..0.5f) {
                    onUpdateAdjustments(adjustments.copy(warmth = it))
                }
                AdjustmentSlider("Shadows Lift", adjustments.shadowsLift, 0f..0.5f) {
                    onUpdateAdjustments(adjustments.copy(shadowsLift = it))
                }
                AdjustmentSlider("Highlights Trim", adjustments.highlightsTrim, 0f..0.5f) {
                    onUpdateAdjustments(adjustments.copy(highlightsTrim = it))
                }
                AdjustmentSlider("Straighten (°)", adjustments.straightenDeg, -15f..15f) {
                    onUpdateAdjustments(adjustments.copy(straightenDeg = it))
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun MetricPill(label: String, value: String, accent: Color) {
    val colors = LocalPhotoIQColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = accent, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textMuted)
    }
}

@Composable
private fun AdjustmentSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit
) {
    val colors = LocalPhotoIQColors.current
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            Text("%.2f".format(value), style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
        }
        Slider(
            value = value,
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = colors.purple, activeTrackColor = colors.purple)
        )
    }
}
