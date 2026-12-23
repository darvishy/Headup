package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppIconShape
import com.example.data.VehicleColor
import com.example.data.VehicleModel
import com.example.system.InstalledIconPack
import com.example.ui.components.rememberPaintedVehicleBitmap
import kotlin.math.roundToInt

/**
 * Shared frosted dark-navy cockpit panel matching the electric-cyan showcase design.
 */
@Composable
internal fun CockpitGlassCard(
    glassAlpha: Float,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            primary.copy(alpha = if (isDark) 0.58f else 0.30f),
            primary.copy(alpha = if (isDark) 0.24f else 0.14f),
            primary.copy(alpha = if (isDark) 0.42f else 0.20f)
        )
    )
    val surfaceTop = if (isDark) Color(0xFF0E2239) else MaterialTheme.colorScheme.surface
    val surfaceBottom = if (isDark) Color(0xFF071321) else MaterialTheme.colorScheme.surfaceVariant
    val resolvedAlpha = glassAlpha.coerceIn(0.68f, 0.94f)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderBrush),
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                if (isDark) {
                    drawRoundRect(
                        color = primary.copy(alpha = 0.08f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx(), 20.dp.toPx())
                    )
                }
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            surfaceTop.copy(alpha = resolvedAlpha),
                            surfaceBottom.copy(alpha = (resolvedAlpha + 0.04f).coerceAtMost(0.96f))
                        )
                    )
                )
                .padding(contentPadding)
        ) {
            content()
        }
    }
}

/**
 * Card 1: Wide vehicle preview carousel with glowing cyan selected frame,
 * bottom-end check badge, and centered metallic paint swatches beneath each car.
 */
@Composable
internal fun VehiclePreviewShowcaseCard(
    selectedVehicle: VehicleModel,
    selectedVehicleColor: VehicleColor,
    glassAlpha: Float,
    onSelectVehicle: (VehicleModel) -> Unit,
    onSelectVehicleColor: (VehicleColor) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    CockpitGlassCard(glassAlpha = glassAlpha) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "پیش‌نمایش و انتخاب خودرو",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = primary.copy(alpha = 0.14f),
                border = BorderStroke(0.8.dp, primary.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "${selectedVehicle.shortNameFa} • ${selectedVehicleColor.labelFa}",
                    style = MaterialTheme.typography.labelSmall,
                    color = primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(horizontal = 4.dp)
        ) {
            items(VehicleModel.entries, key = { it.name }) { car ->
                val isSelected = car == selectedVehicle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.width(228.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .drawBehind {
                                if (isSelected) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                primary.copy(alpha = 0.28f),
                                                Color.Transparent
                                            ),
                                            radius = size.maxDimension * 0.65f
                                        )
                                    )
                                }
                            }
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isSelected) {
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            primary.copy(alpha = 0.24f),
                                            primary.copy(alpha = 0.08f)
                                        )
                                    )
                                } else {
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Transparent
                                        )
                                    )
                                }
                            )
                            .then(
                                if (isSelected) {
                                    Modifier.border(2.dp, primary, RoundedCornerShape(14.dp))
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { onSelectVehicle(car) }
                            .testTag("vehicle_option_${car.name.lowercase()}")
                    ) {
                        val paintedThumb = rememberPaintedVehicleBitmap(
                            resId = car.lightsOnDrawableRes,
                            color = selectedVehicleColor,
                            thumbnail = true
                        )
                        val imgModifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                            .graphicsLayer {
                                scaleX = if (car.mirrorHorizontally) -1.0f else 1.0f
                            }
                        val cd = "${car.displayNameFa} رنگ ${selectedVehicleColor.labelFa}"
                        if (paintedThumb != null) {
                            Image(
                                bitmap = paintedThumb,
                                contentDescription = cd,
                                contentScale = ContentScale.Fit,
                                alignment = Alignment.BottomCenter,
                                modifier = imgModifier
                            )
                        } else {
                            Image(
                                painter = painterResource(id = car.lightsOnDrawableRes),
                                contentDescription = cd,
                                contentScale = ContentScale.Fit,
                                alignment = Alignment.BottomCenter,
                                modifier = imgModifier
                            )
                        }

                        // Subtle vehicle name badge on top-start
                        Text(
                            text = car.shortNameFa,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "انتخاب شده",
                                    tint = onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // 3 glossy metallic circular paint swatches centered below each car
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        VehicleColor.entries.forEach { colorOption ->
                            val isActiveSwatch = isSelected && colorOption == selectedVehicleColor
                            val tag = if (isSelected) {
                                "vehicle_color_${colorOption.name.lowercase()}"
                            } else {
                                "vehicle_color_${car.name.lowercase()}_${colorOption.name.lowercase()}"
                            }
                            MetallicColorSwatchButton(
                                colorOption = colorOption,
                                selected = isActiveSwatch,
                                contentDescription = "${car.shortNameFa} رنگ ${colorOption.labelFa}",
                                testTag = tag,
                                onClick = {
                                    if (!isSelected) onSelectVehicle(car)
                                    onSelectVehicleColor(colorOption)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetallicColorSwatchButton(
    colorOption: VehicleColor,
    selected: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val metallicBrush = remember(colorOption) {
        when (colorOption) {
            VehicleColor.SILVER -> Brush.linearGradient(
                colors = listOf(Color(0xFF6B7785), Color(0xFFEBF2F7), Color(0xFF8392A3), Color(0xFFC5D0DC)),
                start = Offset(0f, 0f),
                end = Offset(80f, 80f)
            )
            VehicleColor.BLACK -> Brush.linearGradient(
                colors = listOf(Color(0xFF0A0D12), Color(0xFF2F3744), Color(0xFF080B10), Color(0xFF1D2430)),
                start = Offset(0f, 0f),
                end = Offset(80f, 80f)
            )
            VehicleColor.WHITE -> Brush.linearGradient(
                colors = listOf(Color(0xFFD8E0E8), Color(0xFFFFFFFF), Color(0xFFE5ECF2), Color(0xFFFFFFFF)),
                start = Offset(0f, 0f),
                end = Offset(80f, 80f)
            )
        }
    }

    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .size(48.dp)
            .clip(CircleShape)
            .semantics { this.contentDescription = contentDescription }
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(if (selected) 31.dp else 27.dp)
                .clip(CircleShape)
                .then(
                    if (selected) {
                        Modifier
                            .border(2.dp, primary, CircleShape)
                            .padding(3.dp)
                    } else {
                        Modifier
                            .border(1.dp, Color(colorOption.borderHex).copy(alpha = 0.55f), CircleShape)
                            .padding(1.dp)
                    }
                )
                .clip(CircleShape)
                .background(metallicBrush)
                .drawBehind {
                    if (selected) {
                        drawCircle(color = primary.copy(alpha = 0.25f), radius = size.maxDimension * 0.72f)
                    }
                }
        )
    }
}

/**
 * Card 2: All 8 launcher icon shapes laid out in one symmetrical horizontal row
 * with glowing electric-cyan borders and active filled glow.
 */
@Composable
internal fun IconShapeShowcaseCard(
    selectedIconShape: AppIconShape,
    glassAlpha: Float,
    onSelectIconShape: (AppIconShape) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    CockpitGlassCard(glassAlpha = glassAlpha) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "شکل آیکون",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = selectedIconShape.labelFa,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = primary
            )
        }
        Spacer(Modifier.height(10.dp))

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useScroll = maxWidth < 600.dp
            val rowModifier = if (useScroll) {
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxWidth()
            }

            Row(
                modifier = rowModifier,
                horizontalArrangement = if (useScroll) Arrangement.spacedBy(8.dp) else Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppIconShape.entries.forEach { option ->
                    val isSelected = option == selectedIconShape
                    val shape = remember(option) { option.toShape() }
                    val itemModifier = if (useScroll) {
                        Modifier.width(74.dp)
                    } else {
                        Modifier.weight(1f)
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = itemModifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectIconShape(option) }
                            .padding(vertical = 4.dp)
                            .testTag("icon_shape_${option.name.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .drawBehind {
                                    if (isSelected) {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    primary.copy(alpha = 0.48f),
                                                    primary.copy(alpha = 0.12f),
                                                    Color.Transparent
                                                ),
                                                radius = size.maxDimension * 0.78f
                                            )
                                        )
                                    } else {
                                        drawCircle(
                                            brush = Brush.radialGradient(
                                                colors = listOf(
                                                    primary.copy(alpha = 0.16f),
                                                    Color.Transparent
                                                ),
                                                radius = size.maxDimension * 0.65f
                                            )
                                        )
                                    }
                                }
                                .clip(shape)
                                .background(
                                    if (isSelected) {
                                        primary
                                    } else {
                                        Color(0xFF0A1D31).copy(alpha = 0.85f)
                                    }
                                )
                                .border(
                                    width = if (isSelected) 0.dp else 1.8.dp,
                                    color = if (isSelected) Color.Transparent else primary.copy(alpha = 0.88f),
                                    shape = shape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "آ",
                                fontSize = 21.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) onPrimary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = option.labelFa,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                            color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Card 3: Horizontal split icon-size slider with glowing cyan orb thumb,
 * live percentage readout, quick presets on wide screens, and small→large preview.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun IconSizeShowcaseCard(
    selectedIconSizeDp: Int,
    selectedIconShape: AppIconShape,
    glassAlpha: Float,
    onChangeIconSizeDp: (Int) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val clampedDp = selectedIconSizeDp.coerceIn(32, 88)
    val percent = ((clampedDp / 52f) * 100f).roundToInt()
    val previewShape = remember(selectedIconShape) { selectedIconShape.toShape() }
    val interactionSource = remember { MutableInteractionSource() }

    CockpitGlassCard(glassAlpha = glassAlpha) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 560.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Wide slider column
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "اندازه آیکون",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$percent%  •  $clampedDp dp",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = primary
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        GlowingCyanSlider(
                            value = clampedDp.toFloat(),
                            onValueChange = { onChangeIconSizeDp(it.roundToInt()) },
                            interactionSource = interactionSource
                        )
                        // Subtle compact preset pills preserving testTags
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                36 to "کوچک",
                                52 to "متوسط",
                                68 to "بزرگ",
                                84 to "خیلی بزرگ"
                            ).forEach { (sizeVal, label) ->
                                val isPresetActive = clampedDp in (sizeVal - 4)..(sizeVal + 4)
                                Box(
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .heightIn(min = 48.dp)
                                        .clickable { onChangeIconSizeDp(sizeVal) }
                                        .testTag("icon_size_preset_$sizeVal"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isPresetActive) primary.copy(alpha = 0.22f) else Color.Transparent,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isPresetActive) primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                        )
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isPresetActive) primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Hairline vertical divider
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(64.dp)
                            .background(primary.copy(alpha = 0.28f))
                    )

                    // Live Small → Large preview
                    IconSizeLivePreviewStrip(
                        clampedDp = clampedDp,
                        percent = percent,
                        previewShape = previewShape
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "اندازه آیکون",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$percent%  •  $clampedDp dp",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = primary
                        )
                    }
                    GlowingCyanSlider(
                        value = clampedDp.toFloat(),
                        onValueChange = { onChangeIconSizeDp(it.roundToInt()) },
                        interactionSource = interactionSource
                    )
                    IconSizeLivePreviewStrip(
                        clampedDp = clampedDp,
                        percent = percent,
                        previewShape = previewShape,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GlowingCyanSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    interactionSource: MutableInteractionSource
) {
    val primary = MaterialTheme.colorScheme.primary
    Slider(
        value = value.coerceIn(32f, 88f),
        onValueChange = onValueChange,
        valueRange = 32f..88f,
        interactionSource = interactionSource,
        thumb = {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.65f), Color.Transparent),
                                radius = size.maxDimension * 0.95f
                            )
                        )
                    }
                    .clip(CircleShape)
                    .background(Color(0xFFD8FCFF))
                    .border(2.dp, primary, CircleShape)
            )
        },
        track = { sliderState ->
            SliderDefaults.Track(
                sliderState = sliderState,
                colors = SliderDefaults.colors(
                    activeTrackColor = primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.42f)
                ),
                modifier = Modifier.height(6.dp)
            )
        },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("icon_size_slider")
    )
}

@Composable
private fun IconSizeLivePreviewStrip(
    clampedDp: Int,
    percent: Int,
    previewShape: androidx.compose.ui.graphics.Shape,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    // Scale 32..88dp smoothly into a sleek 32..58dp frame so height stays compact while resizing visibly
    val fraction = ((clampedDp - 32f) / (88f - 32f)).coerceIn(0f, 1f)
    val dynamicSize = (32f + fraction * 26f).dp
    val dynamicFontSp = (13f + fraction * 11f).sp

    Row(
        modifier = modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(previewShape)
                    .background(Color(0xFF0B1F34))
                    .border(1.2.dp, primary.copy(alpha = 0.72f), previewShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "آ",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(Modifier.height(3.dp))
            Text(
                text = "60%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = primary,
            modifier = Modifier.size(18.dp)
        )

        Box(
            modifier = Modifier.size(60.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(dynamicSize)
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(primary.copy(alpha = 0.30f), Color.Transparent),
                                radius = size.maxDimension * 0.78f
                            )
                        )
                    }
                    .clip(previewShape)
                    .background(Color(0xFF0D2840))
                    .border(1.6.dp, primary, previewShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "آ",
                    fontSize = dynamicFontSp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Text(
            text = "$percent%",
            style = MaterialTheme.typography.labelSmall,
            color = primary,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Card 4: Wide horizontal rectangular icon pack cards with 3 mini icon previews,
 * pack name on bottom-start, top-end cyan check badge, and refresh button.
 */
@Composable
internal fun IconPacksShowcaseCard(
    installedIconPacks: List<InstalledIconPack>,
    selectedIconPackPackage: String?,
    selectedIconShape: AppIconShape,
    glassAlpha: Float,
    onSelectIconPack: (String?) -> Unit,
    onRefreshIconPacks: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val activePackLabel = selectedIconPackPackage?.let { pkg ->
        installedIconPacks.firstOrNull { it.packageName == pkg }?.label
    } ?: "پیش‌فرض سیستم"

    CockpitGlassCard(
        glassAlpha = glassAlpha,
        contentPadding = PaddingValues(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "آیکن پک‌ها",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = activePackLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = onRefreshIconPacks,
                modifier = Modifier.testTag("refresh_icon_packs_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "جستجوی مجدد آیکن پک‌های نصب‌شده",
                    tint = primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(end = 10.dp)
        ) {
            item(key = "default_icon_pack") {
                WideIconPackCard(
                    label = "پیش‌فرض سیستم",
                    previewBitmap = null,
                    iconShape = selectedIconShape,
                    selected = selectedIconPackPackage.isNullOrBlank(),
                    testTag = "icon_pack_default",
                    onClick = { onSelectIconPack(null) }
                )
            }
            items(installedIconPacks, key = { it.packageName }) { pack ->
                WideIconPackCard(
                    label = pack.label,
                    previewBitmap = pack.previewIcon,
                    iconShape = selectedIconShape,
                    selected = selectedIconPackPackage == pack.packageName,
                    testTag = "icon_pack_${pack.packageName}",
                    onClick = { onSelectIconPack(pack.packageName) }
                )
            }
        }

        if (installedIconPacks.isEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "پس از نصب هر آیکن پک سازگار با لانچرهای اندروید (Nova / ADW / Apex / Lawnchair)، دکمه بروزرسانی بالا را بزنید.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .padding(end = 10.dp)
                    .testTag("icon_packs_empty_hint")
            )
        }
    }
}

@Composable
private fun WideIconPackCard(
    label: String,
    previewBitmap: Bitmap?,
    iconShape: AppIconShape,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val shape = remember(iconShape) { iconShape.toShape() }
    val imageBitmap = remember(previewBitmap) { previewBitmap?.asImageBitmap() }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) {
            primary.copy(alpha = 0.16f)
        } else {
            Color(0xFF0A1B2E).copy(alpha = 0.55f)
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) {
                primary
            } else {
                MaterialTheme.colorScheme.outline.copy(alpha = 0.42f)
            }
        ),
        modifier = Modifier
            .width(220.dp)
            .height(78.dp)
            .testTag(testTag)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(7.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "فعال",
                        tint = onPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Row of 3 mini preview icons matching showcase cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (imageBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(shape)
                                .background(primary.copy(alpha = 0.14f))
                                .border(1.dp, primary.copy(alpha = 0.55f), shape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Apps,
                                contentDescription = null,
                                tint = primary.copy(alpha = 0.85f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(shape)
                                .border(1.2.dp, primary.copy(alpha = if (selected) 0.9f else 0.45f), shape),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(shape)
                                .background(primary.copy(alpha = 0.14f))
                                .border(1.dp, primary.copy(alpha = 0.55f), shape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Navigation,
                                contentDescription = null,
                                tint = primary.copy(alpha = 0.85f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    } else {
                        val previewGlyphs = listOf(
                            Icons.Rounded.Apps,
                            Icons.Rounded.Navigation,
                            Icons.Rounded.MusicNote
                        )
                        previewGlyphs.forEachIndexed { idx, icon ->
                            if (idx > 0) Spacer(Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(shape)
                                    .background(if (selected) Color(0xFF0A2438) else Color(0xFF0C1C2E))
                                    .border(
                                        width = 1.2.dp,
                                        color = if (selected) primary.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                                        shape = shape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = if (selected) primary else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
