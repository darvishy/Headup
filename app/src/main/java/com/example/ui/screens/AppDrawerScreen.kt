package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SortByAlpha
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppFilter
import com.example.data.AppIconShape
import com.example.data.AppSort
import com.example.data.InstalledApp
import com.example.ui.theme.StatusWarning

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AppDrawerScreen(
    apps: List<InstalledApp>,
    isLoading: Boolean,
    searchQuery: String,
    activeFilter: AppFilter,
    activeSort: AppSort,
    columns: Int,
    iconShape: AppIconShape = AppIconShape.ROUNDED_SQUARE,
    iconSizeDp: Int = 52,
    glassAlpha: Float,
    bottomContentPadding: Dp,
    onBack: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectFilter: (AppFilter) -> Unit,
    onToggleSort: () -> Unit,
    onRefreshApps: () -> Unit,
    onLaunchApp: (InstalledApp) -> Unit,
    onTogglePin: (InstalledApp) -> Unit,
    onToggleFavorite: (InstalledApp) -> Unit,
    onOpenAppInfo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)

    var selectedAppForMenu by remember { mutableStateOf<InstalledApp?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(Modifier.height(10.dp))

        // Single-row sleek pill search bar + glowing cyan filter chips matching the showcase drawer
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val isWide = maxWidth >= 560.dp

            if (isWide) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    FrostedPillSearchBar(
                        searchQuery = searchQuery,
                        glassAlpha = glassAlpha,
                        onSearchChange = onSearchChange,
                        modifier = Modifier.weight(1f)
                    )
                    FilterPillsRow(
                        activeFilter = activeFilter,
                        onSelectFilter = onSelectFilter
                    )
                    DrawerUtilityButtons(
                        activeSort = activeSort,
                        onToggleSort = onToggleSort,
                        onRefreshApps = onRefreshApps
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FrostedPillSearchBar(
                            searchQuery = searchQuery,
                            glassAlpha = glassAlpha,
                            onSearchChange = onSearchChange,
                            modifier = Modifier.weight(1f)
                        )
                        DrawerUtilityButtons(
                            activeSort = activeSort,
                            onToggleSort = onToggleSort,
                            onRefreshApps = onRefreshApps
                        )
                    }
                    FilterPillsRow(
                        activeFilter = activeFilter,
                        onSelectFilter = onSelectFilter,
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        when {
            isLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
            apps.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.72f),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = if (searchQuery.isNotBlank()) "برنامه‌ای با این نام یافت نشد" else "در این بخش برنامه‌ای نیست",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "برای پین یا نشان‌گذاری، روی هر برنامه نگه دارید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            else -> {
                val safeColumns = columns.coerceIn(3, 7)
                LazyVerticalGrid(
                    columns = GridCells.Fixed(safeColumns),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 6.dp,
                        bottom = bottomContentPadding + 8.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(if (safeColumns >= 6) 8.dp else 14.dp),
                    verticalArrangement = Arrangement.spacedBy(if (safeColumns >= 6) 10.dp else 18.dp)
                ) {
                    items(apps, key = { it.uniqueKey }) { app ->
                        AppDrawerItemCard(
                            app = app,
                            iconShape = iconShape,
                            iconSizeDp = iconSizeDp,
                            glassAlpha = glassAlpha,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { selectedAppForMenu = app }
                        )
                    }
                }
            }
        }
    }

    selectedAppForMenu?.let { app ->
        ModalBottomSheet(
            onDismissRequest = { selectedAppForMenu = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))

                AppMenuActionRow(
                    icon = Icons.Rounded.PushPin,
                    label = if (app.isPinned) "برداشتن از داک سریع" else "پین کردن به داک سریع",
                    onClick = {
                        onTogglePin(app)
                        selectedAppForMenu = null
                    }
                )
                AppMenuActionRow(
                    icon = if (app.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    label = if (app.isFavorite) "حذف از نشان‌شده‌ها" else "افزودن به نشان‌شده‌ها",
                    onClick = {
                        onToggleFavorite(app)
                        selectedAppForMenu = null
                    }
                )
                AppMenuActionRow(
                    icon = Icons.Rounded.Info,
                    label = "اطلاعات برنامه در تنظیمات",
                    onClick = {
                        onOpenAppInfo(app.packageName)
                        selectedAppForMenu = null
                    }
                )
            }
        }
    }
}

@Composable
private fun FrostedPillSearchBar(
    searchQuery: String,
    glassAlpha: Float,
    onSearchChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f
    val borderBrush = Brush.horizontalGradient(
        colors = listOf(
            if (isDark) Color(0xFF9BB4C8).copy(alpha = 0.52f) else primary.copy(alpha = 0.35f),
            primary.copy(alpha = if (isDark) 0.32f else 0.20f),
            if (isDark) Color(0xFF9BB4C8).copy(alpha = 0.45f) else primary.copy(alpha = 0.28f)
        )
    )
    val fillColor = if (isDark) {
        Color(0xFF1A2C3E).copy(alpha = (glassAlpha * 0.72f).coerceIn(0.48f, 0.78f))
    } else {
        MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = fillColor,
        border = BorderStroke(1.dp, borderBrush),
        modifier = modifier.heightIn(min = 48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "جستجوی برنامه‌ها...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_search_input")
                )
            }

            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { onSearchChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "پاک کردن جستجو",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else {
                Box(
                    modifier = Modifier.size(48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "جستجو",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FilterPillsRow(
    activeFilter: AppFilter,
    onSelectFilter: (AppFilter) -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AppFilter.entries.forEach { filter ->
            val isSelected = activeFilter == filter
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .heightIn(min = 48.dp)
                    .clickable { onSelectFilter(filter) }
                    .testTag("app_filter_${filter.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (isSelected) {
                        primary.copy(alpha = if (isDark) 0.24f else 0.16f)
                    } else {
                        if (isDark) Color(0xFF152536).copy(alpha = 0.62f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            primary
                        } else {
                            if (isDark) Color(0xFF8FA9BF).copy(alpha = 0.42f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                        }
                    ),
                    modifier = Modifier.drawBehind {
                        if (isSelected && isDark) {
                            drawRoundRect(
                                color = primary.copy(alpha = 0.20f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.height / 2f, size.height / 2f)
                            )
                        }
                    }
                ) {
                    Text(
                        text = filter.labelFa,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.90f),
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawerUtilityButtons(
    activeSort: AppSort,
    onToggleSort: () -> Unit,
    onRefreshApps: () -> Unit
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onToggleSort,
            modifier = Modifier.testTag("app_sort_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.SortByAlpha,
                contentDescription = activeSort.labelFa,
                tint = if (activeSort == AppSort.MOST_USED) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)
                },
                modifier = Modifier.size(20.dp)
            )
        }
        IconButton(
            onClick = onRefreshApps,
            modifier = Modifier.testTag("app_refresh_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = "به‌روزرسانی لیست برنامه‌ها",
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AppMenuActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppDrawerItemCard(
    app: InstalledApp,
    iconShape: AppIconShape,
    iconSizeDp: Int,
    glassAlpha: Float,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val bmp = remember(app.icon) { app.icon?.asImageBitmap() }
    val resolvedShape = remember(iconShape) { iconShape.toShape() }
    val labelGap = (iconSizeDp * 0.14f).coerceIn(6f, 12f).dp
    val labelFontSize = (iconSizeDp * 0.22f).coerceIn(11f, 14.5f).sp

    val primary = MaterialTheme.colorScheme.primary
    val isDark = MaterialTheme.colorScheme.background.red < 0.5f

    val tileBorderBrush = Brush.verticalGradient(
        colors = listOf(
            if (app.isPinned) primary.copy(alpha = 0.92f) else primary.copy(alpha = if (isDark) 0.70f else 0.45f),
            if (app.isPinned) primary.copy(alpha = 0.75f) else primary.copy(alpha = if (isDark) 0.42f else 0.25f),
            if (app.isPinned) primary.copy(alpha = 0.88f) else primary.copy(alpha = if (isDark) 0.62f else 0.38f)
        )
    )
    val tilePlateBrush = Brush.verticalGradient(
        colors = listOf(
            if (isDark) Color(0xFF2D485F).copy(alpha = (glassAlpha * 0.82f).coerceIn(0.55f, 0.85f))
            else MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
            if (isDark) Color(0xFF162839).copy(alpha = (glassAlpha * 0.86f).coerceIn(0.60f, 0.88f))
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.86f)
        )
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 4.dp)
            .testTag("drawer_app_${app.packageName}")
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            // Scale cleanly and visibly across the entire 32..88dp slider range while yielding bold cockpit tiles
            val targetSize = (iconSizeDp * 1.18f).dp
            val clampedIconSize = targetSize.coerceIn(
                minimumValue = 30.dp,
                maximumValue = (maxWidth - 10.dp).coerceAtLeast(30.dp)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(clampedIconSize),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawBehind {
                                if (isDark) {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                primary.copy(alpha = if (app.isPinned) 0.30f else 0.16f),
                                                Color.Transparent
                                            ),
                                            radius = size.maxDimension * 0.72f
                                        )
                                    )
                                }
                            }
                            .clip(resolvedShape)
                            .background(tilePlateBrush)
                            .border(
                                width = if (app.isPinned) 1.7.dp else 1.25.dp,
                                brush = tileBorderBrush,
                                shape = resolvedShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (bmp != null) {
                            Image(
                                bitmap = bmp,
                                contentDescription = app.label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = app.label.take(1),
                                style = MaterialTheme.typography.titleLarge,
                                color = primary
                            )
                        }
                    }

                    if (app.isPinned || app.isFavorite) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(4.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (app.isPinned) primary else StatusWarning)
                                .border(1.dp, Color(0xFF06101B), CircleShape)
                        )
                    }
                }
                Spacer(Modifier.height(labelGap))
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = labelFontSize,
                        fontWeight = FontWeight.Medium,
                        shadow = if (isDark) {
                            Shadow(
                                color = Color.Black.copy(alpha = 0.80f),
                                offset = Offset(0f, 1.5f),
                                blurRadius = 4f
                            )
                        } else {
                            null
                        }
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}
