package com.photoiq.ai.presentation.home

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.CenterFocusStrong
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Landscape
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.photoiq.ai.R
import com.photoiq.ai.core.components.CreatorCreditFooter
import com.photoiq.ai.core.components.PhotoIQBrandMark
import com.photoiq.ai.core.components.ViewfinderBracketsOverlay
import com.photoiq.ai.core.theme.HeroScriptStyle
import com.photoiq.ai.core.theme.LocalPhotoIQColors
import com.photoiq.ai.data.repository.PhotographyCatalog
import com.photoiq.ai.domain.model.LocalGalleryPhoto
import com.photoiq.ai.domain.model.PhotographyMode
import com.photoiq.ai.domain.model.PhotographyTip

@Composable
fun HomeScreen(
    recentShots: List<LocalGalleryPhoto>,
    hasMediaPermission: Boolean,
    dailyTip: PhotographyTip,
    unreadTipBadge: Boolean,
    onRequestMediaPermission: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenAskAi: () -> Unit,
    onOpenPoseDirector: () -> Unit,
    onOpenSceneGuide: () -> Unit,
    onOpenStudio: () -> Unit,
    onOpenGallery: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMode: (PhotographyMode) -> Unit,
    onOpenPhoto: (String) -> Unit,
    onTipInteracted: () -> Unit
) {
    val colors = LocalPhotoIQColors.current
    var tipDialogOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        // HERO + OVERLAY HEADER (Matches reference image layout)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(312.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.photo_hero_sunset),
                contentDescription = "Photographer capturing golden hour mountains",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // Cinematic left & bottom dark fade for crisp typography contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                colors.background.copy(alpha = 0.90f),
                                colors.background.copy(alpha = 0.45f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                colors.background.copy(alpha = 0.72f),
                                Color.Transparent,
                                colors.background
                            )
                        )
                    )
            )

            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                PhotoIQBrandMark(size = 34.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "PhotoIQ ",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "AI",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.purple,
                            fontStyle = FontStyle.Italic,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Your Personal AI Photography Assistant",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.80f)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                        .clickable {
                            onTipInteracted()
                            tipDialogOpen = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = "Photography Tip Notification",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                    if (unreadTipBadge) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .offset(x = 7.dp, y = (-7).dp)
                                .clip(CircleShape)
                                .background(colors.danger)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.45f))
                        .border(0.5.dp, Color.White.copy(alpha = 0.16f), CircleShape)
                        .clickable(onClick = onOpenSettings),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // Hero Headline with viewfinder corner brackets
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 22.dp)
                    .width(248.dp)
            ) {
                ViewfinderBracketsOverlay(
                    modifier = Modifier.matchParentSize(),
                    color = Color.White.copy(alpha = 0.55f),
                    strokeWidth = 1.2.dp,
                    bracketLength = 12.dp
                )
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                    Text(
                        text = "Capture",
                        style = HeroScriptStyle,
                        color = Color.White
                    )
                    Text(
                        text = "Better Photos",
                        style = HeroScriptStyle.copy(textDecoration = TextDecoration.Underline),
                        color = colors.purple
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "AI-powered guidance for angles, poses, composition and more.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        // MAIN ACTION CARDS: AI Camera & Ask AI
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PrimaryHeroActionCard(
                modifier = Modifier.weight(1f),
                title = "AI Camera",
                subtitle = "Open camera & capture stunning photos",
                icon = Icons.Outlined.PhotoCamera,
                imageRes = R.drawable.photo_ai_camera_lens,
                accentColor = colors.purple,
                gradientStart = Color(0xFF28154D),
                gradientEnd = Color(0xFF0E1120),
                onClick = onOpenCamera
            )
            PrimaryHeroActionCard(
                modifier = Modifier.weight(1f),
                title = "Ask AI",
                subtitle = "Get photography suggestions anytime",
                icon = Icons.Rounded.AutoAwesome,
                imageRes = R.drawable.photo_ask_ai_bot,
                accentColor = colors.blue,
                gradientStart = Color(0xFF0E294D),
                gradientEnd = Color(0xFF0B1324),
                onClick = onOpenAskAi
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4 FEATURE CARDS: Pose Director, Scene Guide, Photo Studio, Gallery
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FeatureTileCard(
                modifier = Modifier.weight(1f),
                title = "Pose\nDirector",
                icon = Icons.Outlined.CenterFocusStrong,
                imageRes = R.drawable.photo_portrait,
                showBrackets = true,
                onClick = onOpenPoseDirector
            )
            FeatureTileCard(
                modifier = Modifier.weight(1f),
                title = "Scene\nGuide",
                icon = Icons.Outlined.PhotoLibrary,
                imageRes = R.drawable.photo_landscape,
                onClick = onOpenSceneGuide
            )
            FeatureTileCard(
                modifier = Modifier.weight(1f),
                title = "Photo\nStudio",
                icon = Icons.Outlined.Tune,
                imageRes = R.drawable.photo_studio_split,
                onClick = onOpenStudio
            )
            FeatureTileCard(
                modifier = Modifier.weight(1f),
                title = "Gallery",
                icon = Icons.Outlined.PhotoLibrary,
                imageRes = R.drawable.photo_moon,
                onClick = onOpenGallery
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // TODAY'S PHOTOGRAPHY TIP CARD (with 3x3 Rule of Thirds Grid visual)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            colors.surface,
                            Color(0xFF28201E),
                            Color(0xFF42311A)
                        )
                    )
                )
                .border(0.8.dp, colors.gold.copy(alpha = 0.28f), RoundedCornerShape(18.dp))
                .clickable {
                    onTipInteracted()
                    tipDialogOpen = true
                }
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1.15f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = colors.gold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Today's Photography Tip",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.gold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = dailyTip.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = dailyTip.summary,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.80f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(0.6.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Learn More",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(0.95f)
                        .height(112.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.photo_tip_rule_thirds),
                        contentDescription = "Rule of Thirds example",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    ViewfinderBracketsOverlay(
                        modifier = Modifier.padding(4.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        strokeWidth = 1.3.dp,
                        bracketLength = 10.dp,
                        showRuleOfThirds = true
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // EXPLORE BY MODE
        SectionTitleRow(
            title = "Explore by Mode",
            actionLabel = "View All",
            onAction = onOpenSceneGuide
        )

        val modeThumbnails = remember {
            listOf(
                Triple(PhotographyMode.PORTRAIT, R.drawable.photo_portrait, Icons.Rounded.Person),
                Triple(PhotographyMode.LANDSCAPE, R.drawable.photo_landscape, Icons.Rounded.Landscape),
                Triple(PhotographyMode.NIGHT, R.drawable.photo_night_city, Icons.Rounded.NightsStay),
                Triple(PhotographyMode.MOON, R.drawable.photo_moon, Icons.Rounded.DarkMode),
                Triple(PhotographyMode.FOOD, R.drawable.photo_food, Icons.Rounded.Restaurant),
                Triple(PhotographyMode.TRAVEL, R.drawable.photo_temple_travel, Icons.Rounded.Explore),
                Triple(PhotographyMode.NATURE, R.drawable.photo_flower_macro, Icons.Rounded.LocalFlorist),
                Triple(PhotographyMode.WILDLIFE, R.drawable.photo_wildlife_bird, Icons.Rounded.Pets)
            )
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(modeThumbnails, key = { it.first.id }) { (mode, resId, icon) ->
                ModeThumbCard(
                    title = mode.title,
                    imageRes = resId,
                    icon = icon,
                    onClick = { onOpenMode(mode) }
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // RECENT SHOTS (Real local MediaStore photos only — never fabricates user shots)
        SectionTitleRow(
            title = "Recent Shots",
            icon = Icons.Outlined.PhotoLibrary,
            actionLabel = "View All",
            onAction = onOpenGallery
        )

        if (recentShots.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(recentShots.take(12), key = { it.id }) { shot ->
                    Box(
                        modifier = Modifier
                            .size(width = 104.dp, height = 88.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(0.6.dp, colors.border, RoundedCornerShape(14.dp))
                            .clickable { onOpenPhoto(shot.uriString) }
                    ) {
                        AsyncImage(
                            model = shot.uriString,
                            contentDescription = shot.displayName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(colors.surface)
                    .border(0.8.dp, colors.border, RoundedCornerShape(16.dp))
                    .clickable {
                        if (!hasMediaPermission) onRequestMediaPermission() else onOpenCamera()
                    }
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.purple.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (hasMediaPermission) Icons.Rounded.CameraAlt else Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = colors.purple
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (hasMediaPermission) "No recent shots yet" else "Connect your local gallery",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary
                        )
                        Text(
                            text = if (hasMediaPermission) {
                                "Tap to open AI Camera and capture your first shot."
                            } else {
                                "Grant photo read permission to show your real device shots here."
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        CreatorCreditFooter()
        Spacer(modifier = Modifier.height(14.dp))
    }

    if (tipDialogOpen) {
        AlertDialog(
            onDismissRequest = { tipDialogOpen = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = dailyTip.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = dailyTip.detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Text(
                        text = "Try in AI Camera: ${dailyTip.exampleInstruction}",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.gold
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    tipDialogOpen = false
                    onOpenCamera()
                }) {
                    Text("Open AI Camera", color = colors.purple)
                }
            },
            dismissButton = {
                TextButton(onClick = { tipDialogOpen = false }) {
                    Text("Close", color = colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun PrimaryHeroActionCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: ImageVector,
    @DrawableRes imageRes: Int,
    accentColor: Color,
    gradientStart: Color,
    gradientEnd: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(132.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.linearGradient(listOf(gradientStart, gradientEnd)))
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .fillMaxWidth(0.62f)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            gradientStart.copy(alpha = 0.96f),
                            gradientStart.copy(alpha = 0.72f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.80f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(8.dp)
                .size(28.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.88f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun FeatureTileCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    @DrawableRes imageRes: Int,
    showBrackets: Boolean = false,
    onClick: () -> Unit
) {
    val colors = LocalPhotoIQColors.current
    Box(
        modifier = modifier
            .height(106.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(0.8.dp, colors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.82f)
                        )
                    )
                )
        )
        if (showBrackets) {
            ViewfinderBracketsOverlay(
                modifier = Modifier.padding(10.dp),
                color = Color.White.copy(alpha = 0.72f),
                strokeWidth = 1.dp,
                bracketLength = 7.dp
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
private fun ModeThumbCard(
    title: String,
    @DrawableRes imageRes: Int,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val colors = LocalPhotoIQColors.current
    Box(
        modifier = Modifier
            .size(width = 96.dp, height = 92.dp)
            .clip(RoundedCornerShape(14.dp))
            .border(0.8.dp, colors.border, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.84f)
                        )
                    )
                )
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 7.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun SectionTitleRow(
    title: String,
    icon: ImageVector? = null,
    actionLabel: String,
    onAction: () -> Unit
) {
    val colors = LocalPhotoIQColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Row(
            modifier = Modifier.clickable(onClick = onAction),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = colors.textSecondary
            )
            Spacer(modifier = Modifier.width(3.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = colors.textSecondary,
                modifier = Modifier.size(13.dp)
            )
        }
    }
}
