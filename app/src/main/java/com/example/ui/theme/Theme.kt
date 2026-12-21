package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.AccentPalette
import com.example.data.ThemeMode

private val LauncherShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun ShetabLauncherTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    accentPalette: AccentPalette = AccentPalette.CYAN,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDark) {
        buildDarkScheme(accentPalette)
    } else {
        buildLightScheme(accentPalette)
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LauncherTypography,
        shapes = LauncherShapes,
        content = content
    )
}

private fun buildDarkScheme(accent: AccentPalette): ColorScheme {
    val (primary, secondary, container, onPrimary) = when (accent) {
        AccentPalette.CYAN -> Quad(CyanPrimaryDark, CyanSecondaryDark, CyanContainerDark, Color(0xFF002026))
        AccentPalette.AMBER -> Quad(AmberPrimaryDark, AmberSecondaryDark, AmberContainerDark, Color(0xFF2B1900))
        AccentPalette.EMERALD -> Quad(EmeraldPrimaryDark, EmeraldSecondaryDark, EmeraldContainerDark, Color(0xFF002110))
        AccentPalette.VIOLET -> Quad(VioletPrimaryDark, VioletSecondaryDark, VioletContainerDark, Color(0xFF1A0D3D))
    }
    return darkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = container,
        onPrimaryContainer = primary,
        secondary = secondary,
        onSecondary = ObsidianBase,
        secondaryContainer = ObsidianSurfaceHighest,
        onSecondaryContainer = ObsidianTextPrimary,
        tertiary = StatusConnected,
        background = ObsidianBase,
        onBackground = ObsidianTextPrimary,
        surface = ObsidianSurface,
        onSurface = ObsidianTextPrimary,
        surfaceVariant = ObsidianSurfaceHigh,
        onSurfaceVariant = ObsidianTextSecondary,
        surfaceContainerLowest = ObsidianBase,
        surfaceContainerLow = ObsidianSurface,
        surfaceContainer = ObsidianSurfaceHigh,
        surfaceContainerHigh = ObsidianSurfaceHighest,
        outline = ObsidianOutline,
        outlineVariant = ObsidianOutline.copy(alpha = 0.55f),
        error = StatusDanger,
        onError = Color.White
    )
}

private fun buildLightScheme(accent: AccentPalette): ColorScheme {
    val (primary, secondary, container) = when (accent) {
        AccentPalette.CYAN -> Triple(CyanPrimaryLight, CyanSecondaryDark, CyanContainerLight)
        AccentPalette.AMBER -> Triple(AmberPrimaryLight, AmberPrimaryDark, AmberContainerLight)
        AccentPalette.EMERALD -> Triple(EmeraldPrimaryLight, EmeraldPrimaryDark, EmeraldContainerLight)
        AccentPalette.VIOLET -> Triple(VioletPrimaryLight, VioletPrimaryDark, VioletContainerLight)
    }
    return lightColorScheme(
        primary = primary,
        onPrimary = Color.White,
        primaryContainer = container,
        onPrimaryContainer = primary,
        secondary = secondary,
        onSecondary = Color.White,
        secondaryContainer = DaylightSurfaceHigh,
        onSecondaryContainer = DaylightTextPrimary,
        tertiary = EmeraldPrimaryLight,
        background = DaylightBase,
        onBackground = DaylightTextPrimary,
        surface = DaylightSurface,
        onSurface = DaylightTextPrimary,
        surfaceVariant = DaylightSurfaceHigh,
        onSurfaceVariant = DaylightTextSecondary,
        surfaceContainerLowest = DaylightSurface,
        surfaceContainerLow = DaylightBase,
        surfaceContainer = DaylightSurfaceHigh,
        surfaceContainerHigh = DaylightSurfaceHighest,
        outline = DaylightOutline,
        outlineVariant = DaylightOutline.copy(alpha = 0.6f),
        error = StatusDanger,
        onError = Color.White
    )
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
