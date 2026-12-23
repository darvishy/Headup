package com.example.ui.components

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
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Edit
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
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassAlpha.coerceIn(0.68f, 0.96f)),
        tonalElevation = 6.dp,
        shadowElevation = 10.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Core navigation buttons
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DockNavItem(
                    tab = LauncherTab.DASHBOARD,
                    selected = currentTab == LauncherTab.DASHBOARD,
                    onClick = { onSelectTab(LauncherTab.DASHBOARD) }
                )
                DockNavItem(
                    tab = LauncherTab.APPS,
                    selected = currentTab == LauncherTab.APPS,
                    onClick = { onSelectTab(LauncherTab.APPS) }
                )
                DockNavItem(
                    tab = LauncherTab.SETTINGS,
                    selected = currentTab == LauncherTab.SETTINGS,
                    onClick = { onSelectTab(LauncherTab.SETTINGS) }
                )
            }

            if (pinnedApps.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .width(1.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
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
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .width(66.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = glassAlpha.coerceIn(0.68f, 0.96f)),
        tonalElevation = 6.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DockNavItem(
                    tab = LauncherTab.DASHBOARD,
                    selected = currentTab == LauncherTab.DASHBOARD,
                    onClick = { onSelectTab(LauncherTab.DASHBOARD) },
                    showLabel = true
                )
                DockNavItem(
                    tab = LauncherTab.APPS,
                    selected = currentTab == LauncherTab.APPS,
                    onClick = { onSelectTab(LauncherTab.APPS) },
                    showLabel = true
                )
                DockNavItem(
                    tab = LauncherTab.SETTINGS,
                    selected = currentTab == LauncherTab.SETTINGS,
                    onClick = { onSelectTab(LauncherTab.SETTINGS) },
                    showLabel = true
                )
            }

            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
            )

            // Quick launcher actions moved cleanly from the removed top bar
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

            if (pinnedApps.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(1.dp)
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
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
private fun DockNavItem(
    tab: LauncherTab,
    selected: Boolean,
    onClick: () -> Unit,
    showLabel: Boolean = false
) {
    val icon = when (tab) {
        LauncherTab.DASHBOARD -> if (selected) Icons.Rounded.Dashboard else Icons.Outlined.Dashboard
        LauncherTab.APPS -> if (selected) Icons.Rounded.Apps else Icons.Outlined.Apps
        LauncherTab.SETTINGS -> if (selected) Icons.Rounded.Settings else Icons.Outlined.Settings
    }
    val bgColor = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
    val tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .testTag("nav_${tab.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = tab.titleFa,
            tint = tint,
            modifier = Modifier.size(22.dp)
        )
        if (showLabel) {
            Spacer(Modifier.height(2.dp))
            Text(
                text = tab.titleFa,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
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
    val iconSize = (iconSizeDp * 0.62f).coerceIn(22f, 46f).dp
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
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), resolvedShape),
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
