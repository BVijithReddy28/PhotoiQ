package com.photoiq.ai.presentation.askai

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.photoiq.ai.core.theme.LocalPhotoIQColors
import com.photoiq.ai.domain.model.AiPhotographyGuidance
import com.photoiq.ai.domain.model.AiSource
import com.photoiq.ai.domain.model.AskAiMessage

private val QUICK_QUESTIONS = listOf(
    "Which angle is better for this scene?",
    "How should I position the subject?",
    "How can I capture this in a cinematic style?",
    "What should I change before taking the photo?"
)

@Composable
fun AskAiScreen(
    attachedImageUri: String?,
    messages: List<AskAiMessage>,
    isLoading: Boolean,
    cloudConsentGranted: Boolean,
    voiceInputEnabled: Boolean,
    showConsentDialog: Boolean,
    onSubmitQuestion: (String) -> Unit,
    onResolveConsent: (Boolean) -> Unit,
    onClearSession: () -> Unit,
    onPickPhotoFromGallery: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalPhotoIQColors.current
    var inputText by remember { mutableStateOf("") }

    val voiceLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { res ->
        if (res.resultCode == Activity.RESULT_OK) {
            val spoken = res.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                inputText = spoken
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .imePadding()
    ) {
        // Header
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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ask PhotoIQ AI",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Text(
                    text = if (cloudConsentGranted) "Hybrid Mode (Local CV + Gemini Consent)" else "Local-Only Mode (Tap to enable Cloud AI)",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (cloudConsentGranted) colors.blue else colors.gold
                )
            }
            if (messages.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.DeleteSweep,
                    contentDescription = "Clear Chat",
                    tint = colors.textSecondary,
                    modifier = Modifier.size(22.dp).clickable(onClick = onClearSession)
                )
            }
        }

        // Attached Scene Preview Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(colors.surface)
                .border(0.8.dp, colors.border, RoundedCornerShape(14.dp))
                .clickable(onClick = onPickPhotoFromGallery)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (attachedImageUri != null) {
                AsyncImage(
                    model = attachedImageUri,
                    contentDescription = "Selected scene",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Scene Attached", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                    Text(
                        "Only sent to Gemini when you ask & grant consent.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            } else {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.blue)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Attach a Photo (Optional)", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                    Text(
                        "Pick a shot from Gallery or capture from AI Camera for scene-specific feedback.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Follow-up Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(QUICK_QUESTIONS) { q ->
                Text(
                    text = q,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.blue,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(colors.blue.copy(alpha = 0.12f))
                        .border(0.6.dp, colors.blue.copy(alpha = 0.35f), RoundedCornerShape(50))
                        .clickable { onSubmitQuestion(q) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }

        // Chat / Guidance Feed
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surface)
                            .border(0.8.dp, colors.border, RoundedCornerShape(16.dp))
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Manual Privacy-First Photography Assistant",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary
                            )
                            Text(
                                text = "Ask about portraits, couples, traditional outfits, moon & night shots, temples, food, or lighting. PhotoIQ combines local pixel metrics with optional Gemini guidance.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { msg ->
                if (msg.isUser) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(colors.purpleDeep)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(text = msg.text, style = MaterialTheme.typography.bodyMedium, color = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                } else if (msg.structuredGuidance != null) {
                    StructuredGuidanceCard(guidance = msg.structuredGuidance)
                }
            }

            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = colors.blue, strokeWidth = 2.dp)
                        Text("Analyzing scene & composing recommendations...", style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    }
                }
            }
        }

        // Composer
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.backgroundElevated)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask about angle, lighting, pose...") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.blue,
                    unfocusedBorderColor = colors.border,
                    focusedTextColor = colors.textPrimary,
                    unfocusedTextColor = colors.textPrimary
                )
            )
            if (voiceInputEnabled) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceVariant)
                        .clickable {
                            runCatching {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask PhotoIQ AI")
                                }
                                voiceLauncher.launch(intent)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Voice Input", tint = colors.textPrimary)
                }
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(colors.blue)
                    .clickable(enabled = inputText.isNotBlank() && !isLoading) {
                        val q = inputText
                        inputText = ""
                        onSubmitQuestion(q)
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = androidx.compose.ui.graphics.Color.Black)
            }
        }
    }

    if (showConsentDialog) {
        AlertDialog(
            onDismissRequest = { onResolveConsent(false) },
            containerColor = colors.surface,
            icon = { Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.blue) },
            title = {
                Text("Cloud AI Image Consent", color = colors.textPrimary)
            },
            text = {
                Text(
                    "To provide detailed Gemini scene guidance, PhotoIQ AI will send a single resized preview of this photo to your configured secure backend proxy. You can also stay Local-Only using on-device pixel analysis.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = { onResolveConsent(true) }) {
                    Text("Allow & Analyze", color = colors.blue, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { onResolveConsent(false) }) {
                    Text("Use Local-Only", color = colors.gold)
                }
            }
        )
    }
}

@Composable
private fun StructuredGuidanceCard(guidance: AiPhotographyGuidance) {
    val colors = LocalPhotoIQColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surface)
            .border(0.8.dp, if (guidance.source == AiSource.GEMINI_HYBRID) colors.blue.copy(alpha = 0.45f) else colors.gold.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (guidance.source == AiSource.GEMINI_HYBRID) "HYBRID GEMINI + LOCAL ANALYSIS" else "ON-DEVICE LOCAL ANALYSIS",
            style = MaterialTheme.typography.labelSmall,
            color = if (guidance.source == AiSource.GEMINI_HYBRID) colors.blue else colors.gold,
            fontWeight = FontWeight.Bold
        )
        GuidanceSection("Scene Understanding", guidance.sceneUnderstanding)
        GuidanceSection("Recommended Camera Angle", guidance.recommendedCameraAngle)
        GuidanceSection("Composition", guidance.composition)
        GuidanceSection("Lighting", guidance.lighting)
        GuidanceSection("Subject Position", guidance.subjectPosition)
        GuidanceSection("Background", guidance.background)
        GuidanceSection("Pose Suggestions", guidance.poseSuggestions)
        GuidanceSection("Photography Style", guidance.photographyStyle)
        if (guidance.additionalTips.isNotEmpty()) {
            GuidanceSection("Additional Tips", guidance.additionalTips.joinToString("\n• ", prefix = "• "))
        }
        Text(
            text = guidance.confidenceNote,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textMuted
        )
    }
}

@Composable
private fun GuidanceSection(label: String, body: String) {
    val colors = LocalPhotoIQColors.current
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.purple,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = body,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textPrimary
        )
    }
}
