package com.photoiq.ai.core.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.photoiq.ai.domain.model.ThemeMode

@Immutable
data class PhotoIQColors(
    val isDark: Boolean,
    val background: Color,
    val backgroundElevated: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val border: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,
    val purple: Color,
    val purpleDeep: Color,
    val blue: Color,
    val blueDeep: Color,
    val gold: Color,
    val success: Color,
    val danger: Color
)

private val DarkExtendedColors = PhotoIQColors(
    isDark = true,
    background = DarkBackground,
    backgroundElevated = DarkBackgroundElevated,
    surface = DarkSurface,
    surfaceVariant = DarkSurfaceVariant,
    border = DarkBorder,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    textMuted = DarkTextMuted,
    purple = PurpleAccent,
    purpleDeep = PurpleDeep,
    blue = BlueAccent,
    blueDeep = BlueDeep,
    gold = GoldAccent,
    success = EmeraldSuccess,
    danger = CoralDanger
)

private val LightExtendedColors = PhotoIQColors(
    isDark = false,
    background = LightBackground,
    backgroundElevated = LightBackgroundElevated,
    surface = LightSurface,
    surfaceVariant = LightSurfaceVariant,
    border = LightBorder,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    textMuted = LightTextMuted,
    purple = LightPurpleAccent,
    purpleDeep = PurpleDeep,
    blue = LightBlueAccent,
    blueDeep = BlueDeep,
    gold = LightGoldAccent,
    success = EmeraldSuccess,
    danger = CoralDanger
)

val LocalPhotoIQColors = staticCompositionLocalOf { DarkExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = PurpleAccent,
    onPrimary = Color(0xFF140726),
    secondary = BlueAccent,
    onSecondary = Color(0xFF031A26),
    tertiary = GoldAccent,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    error = CoralDanger
)

private val LightColorScheme = lightColorScheme(
    primary = LightPurpleAccent,
    onPrimary = Color.White,
    secondary = LightBlueAccent,
    onSecondary = Color.White,
    tertiary = LightGoldAccent,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    error = CoralDanger
)

val PhotoIQShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PhotoIQTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> systemDark
    }

    val colorScheme = if (useDark) DarkColorScheme else LightColorScheme
    val extended = if (useDark) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalPhotoIQColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PhotoIQTypography,
            shapes = PhotoIQShapes,
            content = content
        )
    }
}
