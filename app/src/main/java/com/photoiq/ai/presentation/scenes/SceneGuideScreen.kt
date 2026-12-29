package com.photoiq.ai.presentation.scenes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.photoiq.ai.core.theme.LocalPhotoIQColors
import com.photoiq.ai.data.repository.PhotographyCatalog
import com.photoiq.ai.domain.model.CameraCapabilities
import com.photoiq.ai.domain.model.PhotographyMode
import com.photoiq.ai.domain.model.SolarGoldenHourInfo

@Composable
fun SceneGuideScreen(
    initialMode: PhotographyMode?,
    cameraCapabilities: CameraCapabilities,
    goldenHourInfo: SolarGoldenHourInfo?,
    onLaunchCameraMode: (PhotographyMode) -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalPhotoIQColors.current
    var selectedMode by remember(initialMode) {
        mutableStateOf(initialMode ?: PhotographyMode.MOON)
    }

    val activeProfile = remember(selectedMode) {
        PhotographyCatalog.sceneGuides.firstOrNull { it.mode == selectedMode }
            ?: PhotographyCatalog.sceneGuides.first()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = colors.textPrimary,
                modifier = Modifier.size(24.dp).clickable(onClick = onBack)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Scene & Mode Guide", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                Text("Tailored framing, lighting & hardware-checked guidance", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(PhotographyCatalog.sceneGuides, key = { it.mode.id }) { profile ->
                val active = profile.mode == selectedMode
                Text(
                    text = profile.mode.title,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) Color.White else colors.textSecondary,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (active) colors.purpleDeep else colors.surface)
                        .border(0.8.dp, if (active) colors.purple else colors.border, RoundedCornerShape(50))
                        .clickable { selectedMode = profile.mode }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .border(0.8.dp, colors.border, RoundedCornerShape(18.dp))
                ) {
                    Image(
                        painter = painterResource(id = activeProfile.previewDrawable),
                        contentDescription = activeProfile.mode.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.84f))))
                    )
                    Column(
                        modifier = Modifier.align(Alignment.BottomStart).padding(16.dp)
                    ) {
                        Text(activeProfile.mode.title + " Mode", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Text(activeProfile.mode.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.82f))
                    }
                }
            }

            if (goldenHourInfo != null && (selectedMode == PhotographyMode.LANDSCAPE || selectedMode == PhotographyMode.PORTRAIT || selectedMode == PhotographyMode.TRAVEL || selectedMode == PhotographyMode.NIGHT)) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.gold.copy(alpha = 0.14f))
                            .border(0.8.dp, colors.gold.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.WbSunny, contentDescription = null, tint = colors.gold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("Local Golden Hour & Sunset", style = MaterialTheme.typography.labelLarge, color = colors.gold)
                            Text(
                                "Sunrise ${goldenHourInfo.sunriseLocal} • Sunset ${goldenHourInfo.sunsetLocal}\nGolden Hour: ${goldenHourInfo.eveningGoldenHour}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }

            if (selectedMode == PhotographyMode.MOON || selectedMode == PhotographyMode.NIGHT) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.blue.copy(alpha = 0.10f))
                            .border(0.8.dp, colors.blue.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text("Verified Device Camera Capabilities", style = MaterialTheme.typography.labelLarge, color = colors.blue)
                        Text(
                            "Max Zoom Ratio: %.1f× • Exposure Range: %s • Flash Unit: %s".format(
                                cameraCapabilities.maxZoomRatio,
                                if (cameraCapabilities.exposureCompRange.first < cameraCapabilities.exposureCompRange.last) {
                                    "${cameraCapabilities.exposureCompRange.first}..+${cameraCapabilities.exposureCompRange.last} EV steps"
                                } else "Default Auto",
                                if (cameraCapabilities.hasFlashUnit) "Available" else "Not detected"
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }
                }
            }

            item {
                GuideDetailCard("Best Angle", activeProfile.bestAngle)
            }
            item {
                GuideDetailCard("Framing & Composition", "${activeProfile.framing}\n\n${activeProfile.composition}")
            }
            item {
                GuideDetailCard("Lighting & Subject Distance", "${activeProfile.lighting}\n\nDistance: ${activeProfile.subjectDistance}")
            }
            item {
                GuideDetailCard("Recommended Camera Action", activeProfile.recommendedSettings)
            }
            item {
                Button(
                    onClick = { onLaunchCameraMode(selectedMode) },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.purpleDeep),
                    modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                ) {
                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Open AI Camera in ${activeProfile.mode.title} Mode")
                }
            }
        }
    }
}

@Composable
private fun GuideDetailCard(title: String, body: String) {
    val colors = LocalPhotoIQColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.surface)
            .border(0.8.dp, colors.border, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = colors.purple, fontWeight = FontWeight.Bold)
        Text(body, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
    }
}
