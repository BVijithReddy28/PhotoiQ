package com.photoiq.ai.core.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.photoiq.ai.core.theme.LocalPhotoIQColors

@Composable
fun PhotoIQBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp
) {
    val colors = LocalPhotoIQColors.current
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val strokeW = w * 0.085f
        val gradient = Brush.linearGradient(
            colors = listOf(colors.gold, colors.purple),
            start = Offset(0f, 0f),
            end = Offset(w, h)
        )

        // Camera body outline
        drawRoundRect(
            brush = gradient,
            topLeft = Offset(w * 0.08f, h * 0.25f),
            size = Size(w * 0.84f, h * 0.62f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = Stroke(width = strokeW)
        )

        // Viewfinder top prism
        val topPath = Path().apply {
            moveTo(w * 0.30f, h * 0.25f)
            lineTo(w * 0.37f, h * 0.14f)
            lineTo(w * 0.60f, h * 0.14f)
            lineTo(w * 0.67f, h * 0.25f)
        }
        drawPath(
            path = topPath,
            brush = gradient,
            style = Stroke(width = strokeW, cap = StrokeCap.Round)
        )

        // Lens circle
        drawCircle(
            brush = gradient,
            radius = w * 0.17f,
            center = Offset(w * 0.50f, h * 0.56f),
            style = Stroke(width = strokeW)
        )

        // Top-right 4-point AI sparkle
        val sx = w * 0.82f
        val sy = h * 0.18f
        val sr = w * 0.12f
        val sparkle = Path().apply {
            moveTo(sx, sy - sr)
            lineTo(sx + sr * 0.28f, sy - sr * 0.28f)
            lineTo(sx + sr, sy)
            lineTo(sx + sr * 0.28f, sy + sr * 0.28f)
            lineTo(sx, sy + sr)
            lineTo(sx - sr * 0.28f, sy + sr * 0.28f)
            lineTo(sx - sr, sy)
            lineTo(sx - sr * 0.28f, sy - sr * 0.28f)
            close()
        }
        drawPath(path = sparkle, color = colors.gold)
    }
}

@Composable
fun ViewfinderBracketsOverlay(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.85f),
    strokeWidth: Dp = 1.5.dp,
    bracketLength: Dp = 14.dp,
    showRuleOfThirds: Boolean = false
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val len = bracketLength.toPx()
        val sw = strokeWidth.toPx()

        if (showRuleOfThirds) {
            val gridColor = Color.White.copy(alpha = 0.62f)
            drawLine(gridColor, Offset(w / 3f, 0f), Offset(w / 3f, h), strokeWidth = 1.dp.toPx())
            drawLine(gridColor, Offset(2f * w / 3f, 0f), Offset(2f * w / 3f, h), strokeWidth = 1.dp.toPx())
            drawLine(gridColor, Offset(0f, h / 3f), Offset(w, h / 3f), strokeWidth = 1.dp.toPx())
            drawLine(gridColor, Offset(0f, 2f * h / 3f), Offset(w, 2f * h / 3f), strokeWidth = 1.dp.toPx())
        }

        // Top-left
        drawLine(color, Offset(0f, 0f), Offset(len, 0f), sw)
        drawLine(color, Offset(0f, 0f), Offset(0f, len), sw)
        // Top-right
        drawLine(color, Offset(w - len, 0f), Offset(w, 0f), sw)
        drawLine(color, Offset(w, 0f), Offset(w, len), sw)
        // Bottom-left
        drawLine(color, Offset(0f, h), Offset(len, h), sw)
        drawLine(color, Offset(0f, h - len), Offset(0f, h), sw)
        // Bottom-right
        drawLine(color, Offset(w - len, h), Offset(w, h), sw)
        drawLine(color, Offset(w, h - len), Offset(w, h), sw)
    }
}

@Composable
fun CreatorCreditFooter(
    modifier: Modifier = Modifier
) {
    val colors = LocalPhotoIQColors.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Designed & Developed by B. Vijith Reddy",
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 11.sp,
                letterSpacing = 0.35.sp,
                fontWeight = FontWeight.Medium
            ),
            color = colors.textMuted
        )
    }
}

enum class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    CAMERA("camera", "AI Camera", Icons.Rounded.PhotoCamera, Icons.Outlined.PhotoCamera),
    STUDIO("studio", "Studio", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    GALLERY("gallery", "Gallery", Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary),
    SETTINGS("settings", "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
}

@Composable
fun PhotoIQBottomBar(
    currentRoute: String?,
    onNavigate: (BottomNavTab) -> Unit
) {
    val colors = LocalPhotoIQColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(colors.backgroundElevated.copy(alpha = 0.97f))
            .border(width = 0.5.dp, color = colors.border)
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            val tint = if (selected) colors.purple else colors.textSecondary
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onNavigate(tab) }
                    .padding(vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = tint,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                Box(
                    modifier = Modifier
                        .width(22.dp)
                        .height(2.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) colors.purple else Color.Transparent)
                )
            }
        }
    }
}
