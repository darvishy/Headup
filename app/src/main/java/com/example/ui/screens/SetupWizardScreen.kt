package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AccentPalette
import com.example.data.GpsStatus
import com.example.data.GpsTelemetry
import com.example.data.HeadlightMode
import com.example.data.LauncherSettingsEntity
import com.example.data.OrientationMode
import com.example.data.ThemeMode
import com.example.data.VehicleColor
import com.example.data.VehicleModel
import com.example.system.PersianVoiceStatus
import com.example.ui.components.rememberPaintedVehicleBitmap
import com.example.ui.theme.AmberPrimaryDark
import com.example.ui.theme.CyanPrimaryDark
import com.example.ui.theme.EmeraldPrimaryDark
import com.example.ui.theme.StatusConnected
import com.example.ui.theme.VioletPrimaryDark

private const val TOTAL_WIZARD_STEPS = 4

/**
 * Full-screen interactive first-launch Setup Wizard for Shetab Launcher.
 * Guides the driver through display/theme, vehicle & body paint, GPS/voice alerts,
 * and concludes with developer attribution plus the mandatory material/intellectual
 * copyright and legal/sharia notice before entering the dashboard.
 */
@Composable
fun SetupWizardScreen(
    settings: LauncherSettingsEntity,
    gpsTelemetry: GpsTelemetry,
    selectedVehicle: VehicleModel,
    selectedVehicleColor: VehicleColor,
    persianVoiceStatus: PersianVoiceStatus,
    speedAlertsEnabled: Boolean,
    onSelectOrientationMode: (OrientationMode) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectAccent: (AccentPalette) -> Unit,
    onSetDefaultHome: () -> Unit,
    onSelectVehicle: (VehicleModel) -> Unit,
    onSelectVehicleColor: (VehicleColor) -> Unit,
    onSelectHeadlightMode: (HeadlightMode) -> Unit,
    onRequestLocationPermission: () -> Unit,
    onToggleWelcomeVoice: (Boolean) -> Unit,
    onToggleSpeedAlerts: (Boolean) -> Unit,
    onInstallPersianVoice: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var currentStep by rememberSaveable { mutableIntStateOf(0) }

    // Intercept back press inside wizard to move to the previous step safely
    BackHandler(enabled = true) {
        if (currentStep > 0) {
            currentStep--
        }
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val bgTop = Color(0xFF040914)
    val bgBottom = Color(0xFF081224)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgTop, bgBottom, Color(0xFF04070E))
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Subtle ambient cockpit glow at the top edge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.20f),
                            Color.Transparent
                        ),
                        radius = 720f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 780.dp)
                .align(Alignment.Center)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top step header + animated progress pills
            WizardHeader(
                currentStep = currentStep,
                totalSteps = TOTAL_WIZARD_STEPS
            )

            // Main scrollable step content with smooth slide/fade transition
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    val forward = targetState > initialState
                    val slideIn = slideInHorizontally(animationSpec = tween(260)) { full ->
                        if (forward) -full / 5 else full / 5
                    } + fadeIn(tween(240))
                    val slideOut = slideOutHorizontally(animationSpec = tween(220)) { full ->
                        if (forward) full / 5 else -full / 5
                    } + fadeOut(tween(180))
                    slideIn togetherWith slideOut
                },
                label = "setup_wizard_step",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 10.dp)
            ) { step ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (step) {
                        0 -> WelcomeAndThemeStep(
                            settings = settings,
                            onSelectOrientationMode = onSelectOrientationMode,
                            onSelectThemeMode = onSelectThemeMode,
                            onSelectAccent = onSelectAccent,
                            onSetDefaultHome = onSetDefaultHome
                        )
                        1 -> VehicleAndPaintStep(
                            selectedVehicle = selectedVehicle,
                            selectedVehicleColor = selectedVehicleColor,
                            headlightMode = settings.headlightModeEnum(),
                            onSelectVehicle = onSelectVehicle,
                            onSelectVehicleColor = onSelectVehicleColor,
                            onSelectHeadlightMode = onSelectHeadlightMode
                        )
                        2 -> GpsAndVoiceStep(
                            gpsTelemetry = gpsTelemetry,
                            welcomeVoiceEnabled = settings.welcomeVoiceEnabled,
                            speedAlertsEnabled = speedAlertsEnabled,
                            persianVoiceStatus = persianVoiceStatus,
                            onRequestLocationPermission = onRequestLocationPermission,
                            onToggleWelcomeVoice = onToggleWelcomeVoice,
                            onToggleSpeedAlerts = onToggleSpeedAlerts,
                            onInstallPersianVoice = onInstallPersianVoice
                        )
                        else -> DeveloperAndLegalStep()
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }

            // Bottom navigation row
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentStep > 0) {
                        OutlinedButton(
                            onClick = { currentStep-- },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("wizard_prev_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.wizard_prev))
                        }
                    } else {
                        Spacer(Modifier.width(4.dp))
                    }

                    val isLastStep = currentStep == TOTAL_WIZARD_STEPS - 1
                    Button(
                        onClick = {
                            if (isLastStep) {
                                onComplete()
                            } else {
                                currentStep++
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryColor,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag(if (isLastStep) "wizard_finish_button" else "wizard_next_button")
                    ) {
                        if (isLastStep) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.wizard_finish),
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = stringResource(R.string.wizard_next),
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WizardHeader(
    currentStep: Int,
    totalSteps: Int
) {
    val (titleRes, subtitleRes, icon) = when (currentStep) {
        0 -> Triple(R.string.wizard_step_welcome_title, R.string.wizard_step_welcome_subtitle, Icons.Rounded.Speed)
        1 -> Triple(R.string.wizard_step_vehicle_title, R.string.wizard_step_vehicle_subtitle, Icons.Rounded.DirectionsCar)
        2 -> Triple(R.string.wizard_step_voice_title, R.string.wizard_step_voice_subtitle, Icons.Rounded.RecordVoiceOver)
        else -> Triple(R.string.wizard_step_legal_title, R.string.wizard_step_legal_subtitle, Icons.Rounded.Gavel)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = stringResource(titleRes),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(subtitleRes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
            ) {
                Text(
                    text = "${currentStep + 1} / $totalSteps",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        // Animated progress dots / pills
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(totalSteps) { index ->
                val isActive = index == currentStep
                val isDone = index < currentStep
                val barColor by animateColorAsState(
                    targetValue = when {
                        isActive -> MaterialTheme.colorScheme.primary
                        isDone -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    },
                    animationSpec = tween(220),
                    label = "wizard_dot_color"
                )
                val barWeight = if (isActive) 2.2f else 1f
                val barHeight by animateDpAsState(
                    targetValue = if (isActive) 7.dp else 5.dp,
                    animationSpec = tween(220),
                    label = "wizard_dot_height"
                )
                Box(
                    modifier = Modifier
                        .weight(barWeight)
                        .height(barHeight)
                        .clip(RoundedCornerShape(50))
                        .background(barColor)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WelcomeAndThemeStep(
    settings: LauncherSettingsEntity,
    onSelectOrientationMode: (OrientationMode) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectAccent: (AccentPalette) -> Unit,
    onSetDefaultHome: () -> Unit
) {
    WizardCard {
        WizardSectionTitle(Icons.Rounded.ScreenRotation, "جهت نمایش مانیتور")
        Spacer(Modifier.height(6.dp))
        Text(
            text = "برای مانیتورهای افقی خودرو گزینه «افقی» پیشنهاد می‌شود.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OrientationMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.orientationEnum() == mode,
                    onClick = { onSelectOrientationMode(mode) },
                    label = { Text(mode.labelFa) },
                    modifier = Modifier.testTag("wizard_orientation_${mode.name.lowercase()}")
                )
            }
        }
    }

    WizardCard {
        WizardSectionTitle(Icons.Rounded.Palette, "پوسته و رنگ تاکیدی")
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = settings.themeModeEnum() == mode,
                    onClick = { onSelectThemeMode(mode) },
                    label = { Text(mode.labelFa) },
                    modifier = Modifier.testTag("wizard_theme_${mode.name.lowercase()}")
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AccentPalette.entries.forEach { accent ->
                val color = when (accent) {
                    AccentPalette.CYAN -> CyanPrimaryDark
                    AccentPalette.AMBER -> AmberPrimaryDark
                    AccentPalette.EMERALD -> EmeraldPrimaryDark
                    AccentPalette.VIOLET -> VioletPrimaryDark
                }
                val selected = settings.accentEnum() == accent
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectAccent(accent) }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("wizard_accent_${accent.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(
                                width = if (selected) 3.dp else 0.dp,
                                color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = accent.labelFa,
                                tint = Color(0xFF061018),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = accent.labelFa,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    WizardCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Home, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Column {
                    Text(
                        text = "لانچر پیش‌فرض دستگاه",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "در صورت تمایل می‌توانید شتاب را به عنوان صفحه اصلی انتخاب کنید",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            OutlinedButton(
                onClick = onSetDefaultHome,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("wizard_set_home_button")
            ) {
                Text("تنظیم")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VehicleAndPaintStep(
    selectedVehicle: VehicleModel,
    selectedVehicleColor: VehicleColor,
    headlightMode: HeadlightMode,
    onSelectVehicle: (VehicleModel) -> Unit,
    onSelectVehicleColor: (VehicleColor) -> Unit,
    onSelectHeadlightMode: (HeadlightMode) -> Unit
) {
    WizardCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            WizardSectionTitle(Icons.Rounded.DirectionsCar, "مدل خودرو")
            Text(
                text = "${selectedVehicle.shortNameFa} • ${selectedVehicleColor.labelFa}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
        }
        Spacer(Modifier.height(10.dp))
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(VehicleModel.entries, key = { it.name }) { car ->
                val isSelected = car == selectedVehicle
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        Color(0xFF0A101A)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        }
                    ),
                    modifier = Modifier
                        .width(150.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectVehicle(car) }
                        .testTag("wizard_vehicle_${car.name.lowercase()}")
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(80.dp)
                                .background(Color(0xFF060A12))
                        ) {
                            val paintedThumb = rememberPaintedVehicleBitmap(
                                resId = car.lightsOnDrawableRes,
                                color = selectedVehicleColor,
                                thumbnail = true
                            )
                            val thumbModifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = if (car.mirrorHorizontally) -1.0f else 1.0f
                                }
                            val thumbCd = "${car.displayNameFa} رنگ ${selectedVehicleColor.labelFa}"
                            if (paintedThumb != null) {
                                Image(
                                    bitmap = paintedThumb,
                                    contentDescription = thumbCd,
                                    contentScale = ContentScale.Crop,
                                    alignment = Alignment.BottomCenter,
                                    modifier = thumbModifier
                                )
                            } else {
                                Image(
                                    painter = painterResource(id = car.lightsOnDrawableRes),
                                    contentDescription = thumbCd,
                                    contentScale = ContentScale.Crop,
                                    alignment = Alignment.BottomCenter,
                                    modifier = thumbModifier
                                )
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(6.dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "انتخاب شده",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Text(
                                text = car.shortNameFa,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = car.manufacturerFa,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = "رنگ بدنه خودرو",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            VehicleColor.entries.forEach { colorOption ->
                val isColorSelected = colorOption == selectedVehicleColor
                Surface(
                    onClick = { onSelectVehicleColor(colorOption) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isColorSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    },
                    border = BorderStroke(
                        width = if (isColorSelected) 1.8.dp else 1.dp,
                        color = if (isColorSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                        }
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("wizard_color_${colorOption.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(colorOption.swatchHex))
                                .border(1.5.dp, Color(colorOption.borderHex), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isColorSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = if (colorOption == VehicleColor.BLACK) Color.White else Color(0xFF0A1220),
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = colorOption.labelFa,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isColorSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isColorSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }

    WizardCard {
        WizardSectionTitle(Icons.Rounded.Lightbulb, "حالت چراغ‌های ویجت خودرو")
        Spacer(Modifier.height(6.dp))
        Text(
            text = "در حالت «خودکار»، چراغ‌ها همگام با سیم چراغ کوچک مانیتور (ILL) روشن و خاموش می‌شوند.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(10.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HeadlightMode.entries.forEach { mode ->
                FilterChip(
                    selected = headlightMode == mode,
                    onClick = { onSelectHeadlightMode(mode) },
                    label = { Text(mode.labelFa) },
                    modifier = Modifier.testTag("wizard_headlight_${mode.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
private fun GpsAndVoiceStep(
    gpsTelemetry: GpsTelemetry,
    welcomeVoiceEnabled: Boolean,
    speedAlertsEnabled: Boolean,
    persianVoiceStatus: PersianVoiceStatus,
    onRequestLocationPermission: () -> Unit,
    onToggleWelcomeVoice: (Boolean) -> Unit,
    onToggleSpeedAlerts: (Boolean) -> Unit,
    onInstallPersianVoice: () -> Unit
) {
    WizardCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (gpsTelemetry.status == GpsStatus.ACTIVE || gpsTelemetry.status == GpsStatus.SEARCHING) {
                                StatusConnected.copy(alpha = 0.2f)
                            } else {
                                MaterialTheme.colorScheme.primaryContainer
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GpsFixed,
                        contentDescription = null,
                        tint = if (gpsTelemetry.status == GpsStatus.ACTIVE || gpsTelemetry.status == GpsStatus.SEARCHING) {
                            StatusConnected
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
                }
                Column {
                    Text(
                        text = "دسترسی مکان (GPS)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = when (gpsTelemetry.status) {
                            GpsStatus.ACTIVE -> "فعال و متصل به ماهواره"
                            GpsStatus.SEARCHING -> "مجوز داده شد • در حال جستجوی سیگنال"
                            GpsStatus.PROVIDER_DISABLED -> "مکان‌یاب دستگاه خاموش است"
                            GpsStatus.PERMISSION_REQUIRED -> "برای سرعت‌سنج زنده و هواشناسی دقیق نیاز است"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (gpsTelemetry.status == GpsStatus.PERMISSION_REQUIRED) {
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = onRequestLocationPermission,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("wizard_request_gps_button")
                ) {
                    Text("فعال‌سازی")
                }
            }
        }
    }

    WizardCard {
        WizardSectionTitle(Icons.Rounded.RecordVoiceOver, "دستیار صوتی و هشدار سرعت")
        Spacer(Modifier.height(10.dp))
        WizardToggleRow(
            title = "پیام خوشامدگویی هنگام شروع",
            subtitle = "زنگ سه‌نُت فرودگاهی و اعلام تاریخ، ساعت، هوا و دما",
            checked = welcomeVoiceEnabled,
            onCheckedChange = onToggleWelcomeVoice,
            testTag = "wizard_welcome_voice_switch"
        )
        Spacer(Modifier.height(10.dp))
        WizardToggleRow(
            title = "هشدار صوتی سرعت غیرمجاز",
            subtitle = "۱۱۰: بپا جریمه نشی  •  ۱۴۰: الله یارت  •  ۱۶۰: حیف جوونیته",
            checked = speedAlertsEnabled,
            onCheckedChange = onToggleSpeedAlerts,
            testTag = "wizard_speed_alerts_switch"
        )
        Spacer(Modifier.height(12.dp))
        val badgeColor = when (persianVoiceStatus) {
            PersianVoiceStatus.READY -> EmeraldPrimaryDark
            PersianVoiceStatus.MISSING_DATA -> AmberPrimaryDark
            PersianVoiceStatus.ENGINE_UNAVAILABLE -> MaterialTheme.colorScheme.error
            PersianVoiceStatus.CHECKING -> MaterialTheme.colorScheme.onSurfaceVariant
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = badgeColor.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.5f))
            ) {
                Text(
                    text = "صدای فارسی: ${persianVoiceStatus.labelFa}",
                    style = MaterialTheme.typography.labelSmall,
                    color = badgeColor,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            if (persianVoiceStatus != PersianVoiceStatus.READY) {
                OutlinedButton(
                    onClick = onInstallPersianVoice,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("wizard_install_tts_button")
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("نصب صدای فارسی")
                }
            }
        }
    }
}

@Composable
private fun DeveloperAndLegalStep() {
    val context = LocalContext.current
    val developerName = stringResource(R.string.developer_name)
    val developerEmail = stringResource(R.string.developer_email)
    val emailCopiedMsg = stringResource(R.string.developer_email_copied)

    WizardCard {
        WizardSectionTitle(Icons.Rounded.Person, stringResource(R.string.settings_about_developer_title))
        Spacer(Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.developer_name_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = developerName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    runCatching {
                        val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:$developerEmail")
                        }
                        context.startActivity(mailIntent)
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Email,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.developer_email_label),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = developerEmail,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = {
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        clipboard?.setPrimaryClip(ClipData.newPlainText("developer_email", developerEmail))
                        Toast.makeText(context, emailCopiedMsg, Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.developer_email_copy_desc),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }

    // Prominent Copyright & Legal/Sharia Rights Card
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = AmberPrimaryDark.copy(alpha = 0.12f),
        border = BorderStroke(1.5.dp, AmberPrimaryDark.copy(alpha = 0.55f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wizard_copyright_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(AmberPrimaryDark.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Gavel,
                        contentDescription = null,
                        tint = AmberPrimaryDark,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = stringResource(R.string.copyright_notice_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AmberPrimaryDark
                )
            }
            Text(
                text = stringResource(R.string.copyright_notice_body),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = MaterialTheme.typography.bodyLarge.lineHeight,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Start
            )
        }
    }
}

@Composable
private fun WizardCard(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}

@Composable
private fun WizardSectionTitle(icon: ImageVector, title: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun WizardToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
