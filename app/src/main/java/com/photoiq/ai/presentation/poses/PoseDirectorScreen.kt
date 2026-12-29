package com.photoiq.ai.presentation.poses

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.photoiq.ai.core.components.ViewfinderBracketsOverlay
import com.photoiq.ai.core.theme.LocalPhotoIQColors
import com.photoiq.ai.data.repository.PhotographyCatalog

@Composable
fun PoseDirectorScreen(
    onTryInCamera: () -> Unit,
    onBack: () -> Unit
) {
    val colors = LocalPhotoIQColors.current
    val allCategories = remember {
        listOf("All") + PhotographyCatalog.poseGuides.map { it.category }.distinct()
    }
    var selectedCategory by remember { mutableStateOf("All") }

    val filteredPoses = remember(selectedCategory) {
        if (selectedCategory == "All") PhotographyCatalog.poseGuides
        else PhotographyCatalog.poseGuides.filter { it.category == selectedCategory }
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
                Text("Pose Director", style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                Text("Choose your desired style — inclusive natural pose guidance", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(allCategories) { cat ->
                val active = cat == selectedCategory
                Text(
                    text = cat,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active) androidx.compose.ui.graphics.Color.White else colors.textSecondary,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (active) colors.purpleDeep else colors.surface)
                        .border(0.8.dp, if (active) colors.purple else colors.border, RoundedCornerShape(50))
                        .clickable { selectedCategory = cat }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(filteredPoses, key = { it.id }) { pose ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.surface)
                        .border(0.8.dp, colors.border, RoundedCornerShape(18.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            Image(
                                painter = painterResource(id = pose.previewDrawable),
                                contentDescription = pose.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            ViewfinderBracketsOverlay(
                                modifier = Modifier.padding(6.dp),
                                color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.8f),
                                bracketLength = 8.dp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pose.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = colors.purple, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(pose.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(pose.summary, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        }
                    }

                    pose.steps.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textPrimary
                        )
                    }

                    Text(
                        text = "Camera Angle: ${pose.cameraAngleTip}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.gold
                    )

                    Button(
                        onClick = onTryInCamera,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.purpleDeep),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Practice in AI Camera")
                    }
                }
            }
        }
    }
}
