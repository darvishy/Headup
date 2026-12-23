package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.data.GpsStatus
import com.example.data.GpsTelemetry
import com.example.data.InstalledApp
import com.example.system.JalaliDateConverter
import com.example.system.WidgetHostManager
import com.example.ui.TripTimerState
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.StatusConnected

@Composable
fun GoogleMapsNavWidgetContent(
    gps: GpsTelemetry,
    onOpenMaps: () -> Unit,
    onNavigateQuery: (String) -> Unit
) {
    var showSearchDialog by remember { mutableStateOf(false) }
    var destinationDraft by remember { mutableStateOf("") }
    val primaryColor = MaterialTheme.colorScheme.primary
    val routeCyan = primaryColor

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A192B), Color(0xFF050D18))
                )
            )
    ) {
        // Dark OLED blueprint street map & glowing cyan navigation route path matching showcase
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val gridColor = primaryColor.copy(alpha = 0.08f)
            val blockColor = Color(0xFF102438).copy(alpha = 0.38f)

            // Subtle city block rectangles for authentic dark cockpit map texture
            drawRect(blockColor, topLeft = Offset(w * 0.08f, h * 0.14f), size = androidx.compose.ui.geometry.Size(w * 0.22f, h * 0.18f))
            drawRect(blockColor, topLeft = Offset(w * 0.38f, h * 0.22f), size = androidx.compose.ui.geometry.Size(w * 0.20f, h * 0.22f))
            drawRect(blockColor, topLeft = Offset(w * 0.66f, h * 0.50f), size = androidx.compose.ui.geometry.Size(w * 0.24f, h * 0.20f))

            // Crisp angled subtle city street lines
            drawLine(gridColor, Offset(w * 0.08f, 0f), Offset(w * 0.35f, h), strokeWidth = 1.6.dp.toPx())
            drawLine(gridColor, Offset(w * 0.58f, 0f), Offset(w * 0.85f, h), strokeWidth = 1.6.dp.toPx())
            drawLine(gridColor, Offset(0f, h * 0.30f), Offset(w, h * 0.16f), strokeWidth = 1.6.dp.toPx())
            drawLine(gridColor, Offset(0f, h * 0.64f), Offset(w, h * 0.50f), strokeWidth = 1.6.dp.toPx())
            drawLine(gridColor, Offset(0f, h * 0.84f), Offset(w, h * 0.72f), strokeWidth = 1.2.dp.toPx())

            // Active glowing electric-cyan navigation route path
            val routePath = Path().apply {
                moveTo(w * 0.20f, h * 0.78f)
                cubicTo(w * 0.25f, h * 0.54f, w * 0.62f, h * 0.52f, w * 0.74f, h * 0.22f)
            }
            drawPath(
                path = routePath,
                color = routeCyan.copy(alpha = 0.20f),
                style = Stroke(width = 16.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = routePath,
                color = routeCyan.copy(alpha = 0.42f),
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )
            drawPath(
                path = routePath,
                color = routeCyan,
                style = Stroke(width = 3.6.dp.toPx(), cap = StrokeCap.Round)
            )
            // Start & destination glowing dots
            drawCircle(color = routeCyan.copy(alpha = 0.35f), radius = 10.dp.toPx(), center = Offset(w * 0.20f, h * 0.78f))
            drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = Offset(w * 0.20f, h * 0.78f))
            drawCircle(color = routeCyan.copy(alpha = 0.32f), radius = 10.dp.toPx(), center = Offset(w * 0.74f, h * 0.22f))
            drawCircle(color = routeCyan, radius = 5.dp.toPx(), center = Offset(w * 0.74f, h * 0.22f))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: Google Maps badge + Compass heading
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(routeCyan.copy(alpha = 0.18f))
                            .border(1.dp, routeCyan.copy(alpha = 0.45f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Navigation,
                            contentDescription = "گوگل مپ",
                            tint = routeCyan,
                            modifier = Modifier
                                .size(16.dp)
                                .graphicsLayer {
                                    rotationZ = if (gps.status == GpsStatus.ACTIVE) gps.headingDegrees else 0f
                                }
                        )
                    }
                    Text(
                        text = "گوگل مپ",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1
                    )
                }

                if (gps.status == GpsStatus.ACTIVE) {
                    Text(
                        text = JalaliDateConverter.cardinalDirectionFa(gps.headingDegrees),
                        style = MaterialTheme.typography.labelSmall,
                        color = routeCyan,
                        maxLines = 1
                    )
                }
            }

            // Destination search pill launching Google Maps turn-by-turn navigation
            Surface(
                onClick = { showSearchDialog = true },
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF0A192A).copy(alpha = 0.88f),
                border = androidx.compose.foundation.BorderStroke(1.dp, routeCyan.copy(alpha = 0.42f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("gmaps_search_button")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = routeCyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "جستجوی مقصد...",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Quick 1-tap navigation tiles for drivers
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NavQuickChip(
                        icon = Icons.Rounded.LocalGasStation,
                        label = "بنزین",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateQuery("پمپ بنزین") }
                    )
                    NavQuickChip(
                        icon = Icons.Rounded.LocalParking,
                        label = "پارکینگ",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateQuery("پارکینگ") }
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NavQuickChip(
                        icon = Icons.Rounded.Restaurant,
                        label = "غذا",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateQuery("رستوران") }
                    )
                    NavQuickChip(
                        icon = Icons.Rounded.Map,
                        label = "باز کردن",
                        highlight = true,
                        modifier = Modifier.weight(1f).testTag("gmaps_open_button"),
                        onClick = onOpenMaps
                    )
                }
            }
        }
    }

    if (showSearchDialog) {
        AlertDialog(
            onDismissRequest = { showSearchDialog = false },
            title = { Text("مسیریابی با گوگل مپ") },
            text = {
                OutlinedTextField(
                    value = destinationDraft,
                    onValueChange = { destinationDraft = it },
                    placeholder = { Text("مثلاً: میدان آزادی، فرودگاه...") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (destinationDraft.isNotBlank()) {
                            onNavigateQuery(destinationDraft)
                            destinationDraft = ""
                        } else {
                            onOpenMaps()
                        }
                        showSearchDialog = false
                    }
                ) {
                    Text("شروع مسیر")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSearchDialog = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
private fun NavQuickChip(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    highlight: Boolean = false,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (highlight) StatusConnected.copy(alpha = 0.22f) else Color(0xFF0E1B2B).copy(alpha = 0.82f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (highlight) StatusConnected else Color.White.copy(alpha = 0.9f),
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.size(3.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) StatusConnected else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun QuickTogglesWidgetContent(
    onWifi: () -> Unit,
    onBluetooth: () -> Unit,
    onDisplay: () -> Unit,
    onSound: () -> Unit,
    onSettings: () -> Unit,
    onRefreshApps: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "کنترل‌های سریع",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface
        )

        Column(
            modifier = Modifier.fillMaxWidth().weight(1f).padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickTile(Icons.Rounded.Wifi, "وای‌فای", Modifier.weight(1f), onWifi)
                QuickTile(Icons.Rounded.Bluetooth, "بلوتوث", Modifier.weight(1f), onBluetooth)
            }
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickTile(Icons.Rounded.Brightness6, "نور صفحه", Modifier.weight(1f), onDisplay)
                QuickTile(Icons.Rounded.VolumeUp, "صدا", Modifier.weight(1f), onSound)
            }
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickTile(Icons.Rounded.Settings, "تنظیمات", Modifier.weight(1f), onSettings)
                QuickTile(Icons.Rounded.Refresh, "بازخوانی", Modifier.weight(1f), onRefreshApps)
            }
        }
    }
}

@Composable
private fun QuickTile(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxSize(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(Modifier.size(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun FavoritesGridWidgetContent(
    apps: List<InstalledApp>,
    iconShape: com.example.data.AppIconShape = com.example.data.AppIconShape.ROUNDED_SQUARE,
    iconSizeDp: Int = 52,
    onLaunchApp: (InstalledApp) -> Unit,
    onOpenAllApps: () -> Unit
) {
    val resolvedShape = remember(iconShape) { iconShape.toShape() }
    val iconSize = (iconSizeDp * 0.92f).coerceIn(28f, 80f).dp
    val labelFontSize = androidx.compose.ui.unit.TextUnit(
        (iconSizeDp * 0.20f).coerceIn(9.5f, 13f),
        androidx.compose.ui.unit.TextUnitType.Sp
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "میانبر برنامه‌های سریع",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            TextButton(onClick = onOpenAllApps) {
                Text("همه برنامه‌ها", style = MaterialTheme.typography.labelLarge)
            }
        }

        if (apps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "هنوز برنامه‌ای پین نشده است — از بخش برنامه‌ها پین کنید",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items(apps.take(10), key = { it.uniqueKey }) { app ->
                    val bmp = remember(app.icon) { app.icon?.asImageBitmap() }
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onLaunchApp(app) }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(iconSize)
                                .clip(resolvedShape)
                                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.80f))
                                .border(1.1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.42f), resolvedShape),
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
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = app.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = labelFontSize),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TripTimerWidgetContent(
    state: TripTimerState,
    onToggle: () -> Unit,
    onReset: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "کرنومتر سفر",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Text(
            text = JalaliDateConverter.formatDuration(state.elapsedMs),
            style = MaterialTheme.typography.displayMedium.copy(
                fontSize = 30.sp,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onToggle,
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f).testTag("trip_timer_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (state.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(4.dp))
                    Text(
                        text = if (state.isRunning) "توقف" else "شروع",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            IconButton(
                onClick = onReset,
                modifier = Modifier.testTag("trip_timer_reset")
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = "صفر کردن",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun QuickNoteWidgetContent(
    noteText: String,
    onSaveNote: (String) -> Unit
) {
    var showEditor by remember { mutableStateOf(false) }
    var draft by remember(noteText) { mutableStateOf(noteText) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                draft = noteText
                showEditor = true
            }
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EditNote,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "یادداشت سریع",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Text(
            text = noteText.ifBlank { "برای ثبت محل پارک یا یادداشت ضربه بزنید..." },
            style = MaterialTheme.typography.bodyMedium,
            color = if (noteText.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(top = 8.dp)
        )
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            title = { Text("ویرایش یادداشت داشبورد") },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("مثلاً: پارکینگ طبقه ۲، ستون B") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveNote(draft.trim())
                        showEditor = false
                    }
                ) {
                    Text("ذخیره")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) {
                    Text("انصراف")
                }
            }
        )
    }
}

@Composable
fun AndroidSystemWidgetContent(
    appWidgetId: Int,
    label: String,
    widgetHostManager: WidgetHostManager
) {
    val hostView = remember(appWidgetId) {
        widgetHostManager.createHostView(appWidgetId)
    }

    if (hostView != null) {
        AndroidView(
            factory = { hostView },
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        )
    } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.Widgets,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "ویجت «$label» در دسترس نیست",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "احتمالاً برنامه اصلی حذف یا مجوز ویجت لغو شده است.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
