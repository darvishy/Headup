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

            // Crisp readability scrim so widget text pops in both dark and daylight themes
            val scrimColor = if (isDark) {
                Color(0xFF04070D).copy(alpha = 0.42f)
            } else {
                Color(0xFFF3F6FA).copy(alpha = 0.78f)
            }
            Box(modifier = Modifier.fillMaxSize().background(scrimColor))
        }
    }
}
