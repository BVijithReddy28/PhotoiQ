package com.photoiq.ai.presentation.settings

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.photoiq.ai.BuildConfig
import com.photoiq.ai.core.components.PhotoIQBrandMark
import com.photoiq.ai.core.theme.LocalPhotoIQColors
import com.photoiq.ai.domain.model.SolarGoldenHourInfo
import com.photoiq.ai.domain.model.ThemeMode
import com.photoiq.ai.domain.model.UserPreferences

@Composable
fun SettingsScreen(
    preferences: UserPreferences,
    goldenHourInfo: SolarGoldenHourInfo?,
    onThemeChange: (ThemeMode) -> Unit,
    onCloudConsentChange: (Boolean) -> Unit,
    onLocationToggle: (Boolean) -> Unit,
    onGridDefaultChange: (Boolean) -> Unit,
    onLevelDefaultChange: (Boolean) -> Unit,
    onBackendUrlChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onVoiceInputChange: (Boolean) -> Unit,
    onClearCache: () -> Unit
) {
    val colors = LocalPhotoIQColors.current
    val context = LocalContext.current

    var backendUrlDraft by remember(preferences.backendBaseUrl) {
        mutableStateOf(preferences.backendBaseUrl)
    }
    var showLicensesDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        onLocationToggle(granted)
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
        Text("Settings", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)

        // Appearance
        SettingsSectionCard(title = "Appearance") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    val active = preferences.themeMode == mode
                    Text(
                        text = mode.name.lowercase().replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) Color.White else colors.textSecondary,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (active) colors.purpleDeep else colors.surfaceVariant)
                            .clickable { onThemeChange(mode) }
                            .padding(vertical = 10.dp)
                            .let { it },
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        // Camera Defaults
        SettingsSectionCard(title = "Camera Settings") {
            ToggleRow("Show 3×3 Rule-of-Thirds Grid", preferences.gridOverlayDefault, onGridDefaultChange)
            ToggleRow("Show Horizon Level Indicator", preferences.levelIndicatorDefault, onLevelDefaultChange)
        }

        // Privacy & Hybrid AI
        SettingsSectionCard(title = "AI Preferences & Privacy") {
            ToggleRow(
                "Allow Cloud Gemini Image Analysis (Manual Trigger Only)",
                preferences.cloudAiConsentGranted,
                onCloudConsentChange
            )
            Text(
                "PhotoIQ AI never uploads camera frames automatically. When enabled, a resized preview is sent only when you tap Ask AI or AI Photo Critic.",
                style = MaterialTheme.typography.labelSmall,
                color = colors.textMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = backendUrlDraft,
                onValueChange = { backendUrlDraft = it },
                label = { Text("Secure Proxy URL") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onBackendUrlChange(backendUrlDraft) },
                colors = ButtonDefaults.buttonColors(containerColor = colors.surfaceVariant)
            ) {
                Text("Save Backend URL", color = colors.textPrimary)
            }
            ToggleRow("Voice Input in Ask AI", preferences.voiceInputEnabled, onVoiceInputChange)
        }

        // Optional Location
        SettingsSectionCard(title = "Optional Location (Golden Hour)") {
            ToggleRow(
                "Compute Local Sunrise, Sunset & Golden Hour",
                preferences.locationContextEnabled,
                onToggle = { enable ->
                    if (enable) {
                        locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    } else {
                        onLocationToggle(false)
                    }
                }
            )
            if (goldenHourInfo != null) {
                Text(
                    "Sunrise: ${goldenHourInfo.sunriseLocal} • Sunset: ${goldenHourInfo.sunsetLocal} • Evening Golden Hour: ${goldenHourInfo.eveningGoldenHour}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.gold
                )
            } else {
                Text(
                    "Location is strictly optional and never tracked in the background.",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textMuted
                )
            }
        }

        // Language & Storage
        SettingsSectionCard(title = "Language & Local Storage") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("en" to "English", "te" to "Telugu", "hi" to "Hindi").forEach { (code, name) ->
                    val active = preferences.languageCode == code
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) Color.White else colors.textSecondary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (active) colors.blueDeep else colors.surfaceVariant)
                            .clickable { onLanguageChange(code) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }
            TextButton(onClick = onClearCache) {
                Text("Clear Local Room Analysis Cache", color = colors.danger)
            }
        }

        // About PhotoIQ AI (with subtle, refined Creator Credit)
        SettingsSectionCard(title = "About PhotoIQ AI") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { showAboutDialog = true }
            ) {
                PhotoIQBrandMark(size = 44.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("PhotoIQ AI", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                    Text("Your Personal AI Photography Assistant", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    Text("Version ${BuildConfig.VERSION_NAME} • 100% Free, No Ads", style = MaterialTheme.typography.labelSmall, color = colors.blue)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = BuildConfig.CREATOR_CREDIT,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                        color = colors.textMuted
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TextButton(onClick = { showLicensesDialog = true }) {
                    Text("Open-Source Licenses", color = colors.purple)
                }
                TextButton(onClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:?subject=PhotoIQ%20AI%20Feedback")
                    }
                    runCatching { context.startActivity(intent) }
                }) {
                    Text("Send Feedback", color = colors.blue)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            containerColor = colors.surface,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PhotoIQBrandMark(size = 32.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("PhotoIQ AI", color = colors.textPrimary)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Your Personal AI Photography Assistant", style = MaterialTheme.typography.titleMedium, color = colors.purple)
                    Text(BuildConfig.CREATOR_CREDIT, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary, fontWeight = FontWeight.Medium)
                    Text(
                        "Local-first CameraX, on-device Laplacian sharpness & exposure analysis, Room caching, and optional explicit-consent Gemini AI guidance. Completely free with zero ads or paywalls.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", color = colors.purple)
                }
            }
        )
    }

    if (showLicensesDialog) {
        AlertDialog(
            onDismissRequest = { showLicensesDialog = false },
            containerColor = colors.surface,
            title = { Text("Open-Source Licenses", color = colors.textPrimary) },
            text = {
                Text(
                    "Built with Jetpack Compose, AndroidX CameraX, Hilt, Room, DataStore, Coil, Retrofit, OkHttp, and Kotlinx Serialization (Apache License 2.0).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { showLicensesDialog = false }) {
                    Text("OK", color = colors.purple)
                }
            }
        )
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val colors = LocalPhotoIQColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.surface)
            .border(0.8.dp, colors.border, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = colors.purple, fontWeight = FontWeight.Bold)
        content()
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val colors = LocalPhotoIQColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary,
            modifier = Modifier.weight(1f).padding(end = 10.dp)
        )
        Switch(checked = checked, onCheckedChange = onToggle)
    }
}
