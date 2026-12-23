package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InstalledApp
import com.example.data.LauncherTab
import com.example.data.SystemTelemetry
import com.example.system.JalaliDateConverter
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StatusConnected
import java.util.Calendar

@Composable
fun LauncherTopBar(
    currentTab: LauncherTab,
    nowMillis: Long,
    use24Hour: Boolean,
    telemetry: SystemTelemetry,
    isEditMode: Boolean,
    glassAlpha: Float,
    onCycleOrientation: () -> Unit,
    onToggleEditMode: () -> Unit,
    onOpenWidgetGallery: () -> Unit,
    modifier: Modifier = Modifier
) {
    val calendar = remember(nowMillis / 30000L) {
        Calendar.getInstance().apply { timeInMillis = nowMillis }
    }
    val timeText = remember(calendar, use24Hour) {
        val h = if (use24Hour) calendar.get(Calendar.HOUR_OF_DAY) else {
            val raw = calendar.get(Calendar.HOUR)
            if (raw == 0) 12 else raw
        }
        val m = calendar.get(Calendar.MINUTE)
        "%02d:%02d".format(h, m)
    }
    val jalaliShort = remember(calendar) { JalaliDateConverter.fromCalendar(calendar).formattedShort }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassAlpha.coerceIn(0.55f, 0.96f)),
        tonalElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val showDate = maxWidth >= 460.dp
            val showBrandDivider = maxWidth >= 400.dp

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Right (Start in RTL): Brand + Live mini clock & status
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Text(
                        text = if (currentTab == LauncherTab.DASHBOARD) "شتاب" else currentTab.titleFa,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (showBrandDivider) {
                        Box(
                            modifier = Modifier
                                .height(16.dp)
                                .width(1.dp)
                                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                        )
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                    if (showDate) {
                        Text(
                            text = jalaliShort,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Left (End in RTL): Telemetry pills + Rotate + Dashboard Edit/Add controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Icon(
                        imageVector = if (telemetry.isConnected) Icons.Rounded.Wifi else Icons.Rounded.WifiOff,
                        contentDescription = telemetry.networkLabel,
                        tint = if (telemetry.isConnected) StatusConnected else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(2.dp))
                    Icon(
                        imageVector = if (telemetry.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = "باتری",
                        tint = if (telemetry.isCharging) StatusConnected else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    if (showDate) {
                        Text(
                            text = "${telemetry.batteryPercent}%",
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                IconButton(
                    onClick = onCycleOrientation,
                    modifier = Modifier.testTag("cycle_orientation_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ScreenRotation,
                        contentDescription = "تغییر جهت صفحه",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }

                if (currentTab == LauncherTab.DASHBOARD) {
                    Spacer(Modifier.width(4.dp))
                    IconButton(
                        onClick = onOpenWidgetGallery,
                        modifier = Modifier.testTag("add_widget_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "افزودن ویجت",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onToggleEditMode,
                        modifier = Modifier.testTag("edit_mode_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isEditMode) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isEditMode) Icons.Rounded.Check else Icons.Rounded.Edit,
                                contentDescription = if (isEditMode) "اتمام ویرایش" else "ویرایش چیدمان",
                                tint = if (isEditMode) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
}

@Composable
fun FloatingBottomDock(
    currentTab: LauncherTab,
    pinnedApps: List<InstalledApp>,
    glassAlpha: Float,
    iconShape: com.example.data.AppIconShape = com.example.data.AppIconShape.ROUNDED_SQUARE,
    iconSizeDp: Int = 52,
    onSelectTab: (LauncherTab) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val glassFill = Brush.verticalGradient(
        colors = listOf(
            if (isDark) Color(0xFF15293B).copy(alpha = (glassAlpha * 0.84f).coerceIn(0.68f, 0.90f))
            else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            if (isDark) Color(0xFF0A1624).copy(alpha = (glassAlpha * 0.92f).coerceIn(0.76f, 0.94f))
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.94f)
        )
    )
    val borderBrush = Brush.horizontalGradient(
        colors = listOf(
            primary.copy(alpha = if (isDark) 0.24f else 0.16f),
            Color(0xFF7CA4C0).copy(alpha = if (isDark) 0.36f else 0.22f),
            primary.copy(alpha = if (isDark) 0.24f else 0.16f)
        )
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderBrush)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(glassFill)
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DockNavItem(
                    tab = LauncherTab.DASHBOARD,
                    selected = currentTab == LauncherTab.DASHBOARD,
                    isVerticalRail = false,
                    onClick = { onSelectTab(LauncherTab.DASHBOARD) }
                )
                DockNavItem(
                    tab = LauncherTab.APPS,
                    selected = currentTab == LauncherTab.APPS,
                    isVerticalRail = false,
                    onClick = { onSelectTab(LauncherTab.APPS) }
                )
                DockNavItem(
                    tab = LauncherTab.SETTINGS,
                    selected = currentTab == LauncherTab.SETTINGS,
                    isVerticalRail = false,
                    onClick = { onSelectTab(LauncherTab.SETTINGS) }
                )
            }

            if (pinnedApps.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .height(34.dp)
                        .width(1.dp)
                        .background(Color.White.copy(alpha = 0.16f))
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    pinnedApps.take(3).forEach { app ->
                        DockAppShortcut(
                            app = app,
                            iconShape = iconShape,
                            iconSizeDp = iconSizeDp,
                            onClick = { onLaunchApp(app) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LandscapeSideRail(
    currentTab: LauncherTab,
    pinnedApps: List<InstalledApp>,
    isEditMode: Boolean,
    glassAlpha: Float,
    iconShape: com.example.data.AppIconShape = com.example.data.AppIconShape.ROUNDED_SQUARE,
    iconSizeDp: Int = 52,
    onSelectTab: (LauncherTab) -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenWidgetGallery: () -> Unit,
    onToggleEditMode: () -> Unit,
    onCycleOrientation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val railFillBrush = Brush.verticalGradient(
        colors = listOf(
            if (isDark) Color(0xFF142738).copy(alpha = (glassAlpha * 0.86f).coerceIn(0.68f, 0.90f))
            else MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
            if (isDark) Color(0xFF0A1623).copy(alpha = (glassAlpha * 0.92f).coerceIn(0.76f, 0.95f))
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.94f)
        )
    )
    val railBorderBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF8FB4CE).copy(alpha = if (isDark) 0.36f else 0.24f),
            primary.copy(alpha = if (isDark) 0.24f else 0.16f),
            Color(0xFF6B8EA8).copy(alpha = if (isDark) 0.28f else 0.20f)
        )
    )

    Surface(
        modifier = modifier
            .fillMaxHeight()
            .navigationBarsPadding()
            .padding(start = 8.dp, top = 8.dp, bottom = 8.dp, end = 2.dp)
            .width(78.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, railBorderBrush)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(railFillBrush)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top section: 3 icon + label tabs matching the screenshot 1:1
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DockNavItem(
                    tab = LauncherTab.DASHBOARD,
                    selected = currentTab == LauncherTab.DASHBOARD,
                    isVerticalRail = true,
                    onClick = { onSelectTab(LauncherTab.DASHBOARD) }
                )
                DockNavItem(
                    tab = LauncherTab.APPS,
                    selected = currentTab == LauncherTab.APPS,
                    isVerticalRail = true,
                    onClick = { onSelectTab(LauncherTab.APPS) }
                )
                DockNavItem(
                    tab = LauncherTab.SETTINGS,
                    selected = currentTab == LauncherTab.SETTINGS,
                    isVerticalRail = true,
                    onClick = { onSelectTab(LauncherTab.SETTINGS) }
                )
            }

            // Middle / bottom section: subtle divider + pinned app icons + compact utility actions
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (pinnedApps.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .width(38.dp)
                            .height(1.dp)
                            .background(Color.White.copy(alpha = 0.16f))
                    )
                    Spacer(Modifier.height(2.dp))
                    pinnedApps.take(3).forEach { app ->
                        DockAppShortcut(
                            app = app,
                            iconShape = iconShape,
                            iconSizeDp = iconSizeDp,
                            onClick = { onLaunchApp(app) }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(1.dp)
                        .background(Color.White.copy(alpha = 0.12f))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onOpenWidgetGallery,
                        modifier = Modifier.testTag("add_widget_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "افزودن ویجت",
                            tint = Color(0xFF9EB4C8).copy(alpha = 0.80f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onToggleEditMode,
                        modifier = Modifier
                            .drawBehind {
                                if (isEditMode) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(primary.copy(alpha = 0.42f), Color.Transparent),
                                            radius = size.maxDimension * 0.56f
                                        )
                                    )
                                }
                            }
                            .testTag("edit_mode_button")
                    ) {
                        Icon(
                            imageVector = if (isEditMode) Icons.Rounded.Check else Icons.Rounded.Edit,
                            contentDescription = if (isEditMode) "اتمام ویرایش" else "ویرایش چیدمان",
                            tint = if (isEditMode) primary else Color(0xFF9EB4C8).copy(alpha = 0.78f),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onCycleOrientation,
                    modifier = Modifier.testTag("cycle_orientation_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ScreenRotation,
                        contentDescription = "تغییر جهت صفحه",
                        tint = Color(0xFF9EB4C8).copy(alpha = 0.78f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DockNavItem(
    tab: LauncherTab,
    selected: Boolean,
    isVerticalRail: Boolean,
    onClick: () -> Unit
) {
    val icon = when (tab) {
        LauncherTab.DASHBOARD -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
        LauncherTab.APPS -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
        LauncherTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
    }
    val label = when (tab) {
        LauncherTab.DASHBOARD -> "داشبورد"
        LauncherTab.APPS -> "برنامه‌ها"
        LauncherTab.SETTINGS -> "تنظیمات"
    }
    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val inactiveTint = if (isDark) Color(0xFFB4C6D8).copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant
    val tint = if (selected) primary else inactiveTint

    Box(
        modifier = Modifier
            .then(
                if (isVerticalRail) {
                    Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                } else {
                    Modifier.size(width = 68.dp, height = 56.dp)
                }
            )
            .clickable(onClick = onClick)
            .testTag("nav_${tab.name.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            if (isVerticalRail) {
                // Glowing electric-cyan vertical edge indicator bar facing content (End edge in RTL)
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(3.8.dp)
                        .height(40.dp)
                        .drawBehind {
                            drawRoundRect(
                                color = primary.copy(alpha = 0.48f),
                                topLeft = Offset(-3.dp.toPx(), -2.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(size.width + 5.dp.toPx(), size.height + 4.dp.toPx()),
                                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                            )
                        }
                        .clip(RoundedCornerShape(topStart = 4.dp, bottomStart = 4.dp))
                        .background(primary)
                )
            } else {
                // Glowing horizontal cyan indicator bar along top edge in portrait dock
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .width(36.dp)
                        .height(3.2.dp)
                        .drawBehind {
                            drawRoundRect(
                                color = primary.copy(alpha = 0.46f),
                                topLeft = Offset(-2.dp.toPx(), -1.dp.toPx()),
                                size = androidx.compose.ui.geometry.Size(size.width + 4.dp.toPx(), size.height + 4.dp.toPx()),
                                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
                            )
                        }
                        .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                        .background(primary)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .drawBehind {
                        if (selected) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        primary.copy(alpha = if (isDark) 0.40f else 0.20f),
                                        primary.copy(alpha = if (isDark) 0.12f else 0.05f),
                                        Color.Transparent
                                    ),
                                    radius = size.maxDimension * 0.85f
                                )
                            )
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(if (selected) 28.dp else 25.dp)
                )
            }
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                ),
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DockAppShortcut(
    app: InstalledApp,
    iconShape: com.example.data.AppIconShape,
    iconSizeDp: Int,
    onClick: () -> Unit
) {
    val imgBitmap = remember(app.icon) { app.icon?.asImageBitmap() }
    val resolvedShape = remember(iconShape) { iconShape.toShape() }
    val iconSize = (iconSizeDp * 0.78f).coerceIn(30f, 44f).dp
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("dock_app_${app.packageName}"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(iconSize)
                .clip(resolvedShape)
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                .border(0.8.dp, Color.White.copy(alpha = 0.18f), resolvedShape),
            contentAlignment = Alignment.Center
        ) {
            if (imgBitmap != null) {
                Image(
                    bitmap = imgBitmap,
                    contentDescription = app.label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = app.label.take(1),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
