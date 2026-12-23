package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.data.WallpaperOption

@Composable
fun WallpaperBackground(
    wallpaperOption: WallpaperOption,
    customBitmap: Bitmap?,
    performanceMode: Boolean,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    Box(modifier = modifier.fillMaxSize().background(colorScheme.background)) {
        if (!performanceMode) {
            when {
                wallpaperOption == WallpaperOption.CUSTOM && customBitmap != null -> {
                    val img = remember(customBitmap) { customBitmap.asImageBitmap() }
                    Image(
                        bitmap = img,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                wallpaperOption.drawableRes != null -> {
                    Image(
                        painter = painterResource(id = wallpaperOption.drawableRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        colorScheme.primary.copy(alpha = if (isDark) 0.14f else 0.08f),
                                        colorScheme.background
                                    )
                                )
                            )
                    )
                }
            }

            // Deep cockpit atmospheric scrim with subtle luminous horizon glow so glass bevel cards pop
            val scrimBrush = if (isDark) {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF030710).copy(alpha = 0.56f),
                        Color(0xFF040A15).copy(alpha = 0.36f),
                        Color(0xFF02060D).copy(alpha = 0.62f)
                    )
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF3F6FA).copy(alpha = 0.78f),
                        Color(0xFFF3F6FA).copy(alpha = 0.72f),
                        Color(0xFFEAF0F7).copy(alpha = 0.84f)
                    )
                )
            }
            Box(modifier = Modifier.fillMaxSize().background(scrimBrush))
            if (isDark) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    colorScheme.primary.copy(alpha = 0.14f),
                                    Color.Transparent
                                ),
                                radius = 980f
                            )
                        )
                )
            }
        }
    }
}
