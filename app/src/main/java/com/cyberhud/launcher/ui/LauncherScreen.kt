package com.cyberhud.launcher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.BatteryStd
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.cyberhud.launcher.data.AppInfo
import com.cyberhud.launcher.data.DrawerFilter
import com.cyberhud.launcher.data.HudThemeMode
import com.cyberhud.launcher.data.SystemTelemetry
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LauncherScreen(
    apps: List<AppInfo>,
    favoritePackages: Set<String>,
    telemetry: SystemTelemetry,
    theme: HudThemeMode,
    isDefaultLauncher: Boolean,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onCloseDrawer: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onToggleFavorite: (AppInfo) -> Unit,
    onOpenAppInfo: (AppInfo) -> Unit,
    onUninstallApp: (AppInfo) -> Unit,
    onCycleTheme: () -> Unit,
    onOpenHomeSettings: () -> Unit
) {
    var selectedAppForMenu by remember { mutableStateOf<AppInfo?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        CyberHudBackground(theme = theme)

        // Home HUD Layer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .pointerInput(isDrawerOpen) {
                    if (!isDrawerOpen) {
                        var dragSum = 0f
                        detectVerticalDragGestures(
                            onDragStart = { dragSum = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                dragSum += dragAmount
                                if (dragSum < -85f) {
                                    onOpenDrawer()
                                }
                            }
                        )
                    }
                }
        ) {
            HomeHudContent(
                apps = apps,
                favoritePackages = favoritePackages,
                telemetry = telemetry,
                theme = theme,
                isDefaultLauncher = isDefaultLauncher,
                onOpenDrawer = onOpenDrawer,
                onLaunchApp = onLaunchApp,
                onLongPressApp = { selectedAppForMenu = it },
                onCycleTheme = onCycleTheme,
                onOpenHomeSettings = onOpenHomeSettings
            )
        }

        // App Drawer Overlay
        AnimatedVisibility(
            visible = isDrawerOpen,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
        ) {
            AppDrawerOverlay(
                apps = apps,
                favoritePackages = favoritePackages,
                theme = theme,
                onClose = onCloseDrawer,
                onLaunchApp = onLaunchApp,
                onLongPressApp = { selectedAppForMenu = it }
            )
        }

        // Long-press tactical action dialog
        selectedAppForMenu?.let { app ->
            val isPinned = favoritePackages.contains(app.packageName)
            AlertDialog(
                onDismissRequest = { selectedAppForMenu = null },
                containerColor = theme.surface,
                titleContentColor = theme.primary,
                textContentColor = Color.White,
                title = {
                    Text(
                        text = app.label.uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = app.packageName,
                            color = Color.White.copy(alpha = 0.55f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        ActionMenuRow(
                            icon = Icons.Default.PushPin,
                            label = if (isPinned) "UNPIN FROM HUD" else "PIN TO HUD",
                            tint = theme.primary,
                            onClick = {
                                onToggleFavorite(app)
                                selectedAppForMenu = null
                            }
                        )
                        ActionMenuRow(
                            icon = Icons.Default.Info,
                            label = "SYSTEM INFO",
                            tint = Color.White,
                            onClick = {
                                onOpenAppInfo(app)
                                selectedAppForMenu = null
                            }
                        )
                        ActionMenuRow(
                            icon = Icons.Default.Delete,
                            label = "UNINSTALL MODULE",
                            tint = theme.secondary,
                            onClick = {
                                onUninstallApp(app)
                                selectedAppForMenu = null
                            }
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { selectedAppForMenu = null }) {
                        Text("CLOSE", color = theme.primary, fontFamily = FontFamily.Monospace)
                    }
                }
            )
        }
    }
}

@Composable
private fun ActionMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ChamferedTechShape(6.dp))
            .background(Color.Black.copy(alpha = 0.35f))
            .border(1.dp, tint.copy(alpha = 0.35f), ChamferedTechShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            color = Color.White,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun HomeHudContent(
    apps: List<AppInfo>,
    favoritePackages: Set<String>,
    telemetry: SystemTelemetry,
    theme: HudThemeMode,
    isDefaultLauncher: Boolean,
    onOpenDrawer: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressApp: (AppInfo) -> Unit,
    onCycleTheme: () -> Unit,
    onOpenHomeSettings: () -> Unit
) {
    val favoriteApps = remember(apps, favoritePackages) {
        apps.filter { favoritePackages.contains(it.packageName) }.take(6)
    }
    val gameCount = remember(apps) { apps.count { it.isGame } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Telemetry Bar
        TelemetryBar(
            telemetry = telemetry,
            theme = theme,
            onCycleTheme = onCycleTheme
        )

        if (!isDefaultLauncher) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ChamferedTechShape(8.dp))
                    .background(theme.secondary.copy(alpha = 0.14f))
                    .border(1.dp, theme.secondary.copy(alpha = 0.6f), ChamferedTechShape(8.dp))
                    .clickable(onClick = onOpenHomeSettings)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "TAP TO SET AS DEFAULT LAUNCHER",
                    color = theme.secondary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
                Text(
                    text = "CONFIG >",
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(0.9f))

        // Centerpiece HUD Clock
        HudClockPanel(theme = theme, totalApps = apps.size, gameCount = gameCount)

        Spacer(modifier = Modifier.weight(1f))

        // Pinned Quick-Launch Section
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "// TACTICAL DOCK",
                    color = theme.primary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "${favoriteApps.size} PINNED",
                    color = Color.White.copy(alpha = 0.55f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (favoriteApps.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(ChamferedTechShape(10.dp))
                        .background(theme.surface.copy(alpha = 0.5f))
                        .border(1.dp, theme.primary.copy(alpha = 0.25f), ChamferedTechShape(10.dp))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "LONG-PRESS ANY APP IN DRAWER TO PIN",
                        color = Color.White.copy(alpha = 0.65f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }
            } else {
                val rows = favoriteApps.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEach { rowApps ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowApps.forEach { app ->
                                FavoriteTechCard(
                                    app = app,
                                    theme = theme,
                                    modifier = Modifier.weight(1f),
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onLongPressApp(app) }
                                )
                            }
                            repeat(3 - rowApps.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Bottom App Matrix Trigger
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ChamferedTechShape(12.dp))
                .background(theme.primary.copy(alpha = 0.14f))
                .border(1.5.dp, theme.primary.copy(alpha = 0.75f), ChamferedTechShape(12.dp))
                .clickable(onClick = onOpenDrawer)
                .padding(vertical = 13.dp, horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Apps,
                contentDescription = "App Matrix",
                tint = theme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "APPS // MATRIX",
                color = Color.White,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = null,
                tint = theme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun TelemetryBar(
    telemetry: SystemTelemetry,
    theme: HudThemeMode,
    onCycleTheme: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ChamferedTechShape(8.dp))
            .background(theme.surface.copy(alpha = 0.72f))
            .border(1.dp, theme.primary.copy(alpha = 0.35f), ChamferedTechShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Battery Telemetry
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = if (telemetry.isCharging) Icons.Default.BatteryChargingFull else Icons.Default.BatteryStd,
                contentDescription = "Battery",
                tint = if (telemetry.batteryPercent <= 20) theme.secondary else theme.primary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "PWR ${telemetry.batteryPercent}%",
                color = Color.White,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }

        // RAM Telemetry
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Memory,
                contentDescription = "RAM",
                tint = theme.primary,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = String.format(
                    Locale.US,
                    "MEM %.1f/%.1fG",
                    telemetry.usedRamGb,
                    telemetry.totalRamGb
                ),
                color = Color.White.copy(alpha = 0.9f),
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp
            )
        }

        // Theme Switcher
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(theme.primary.copy(alpha = 0.16f))
                .clickable(onClick = onCycleTheme)
                .padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Palette,
                contentDescription = "Theme",
                tint = theme.primary,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "HUD",
                color = theme.primary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
    }
}

@Composable
private fun HudClockPanel(
    theme: HudThemeMode,
    totalApps: Int,
    gameCount: Int
) {
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val timeStr = remember(now) { SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(now)) }
    val secStr = remember(now) { SimpleDateFormat("ss", Locale.getDefault()).format(Date(now)) }
    val dateStr = remember(now) {
        SimpleDateFormat("EEE // dd MMM yyyy", Locale.getDefault()).format(Date(now)).uppercase()
    }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "CYBERHUD // OS LINK ACTIVE",
            color = theme.primary.copy(alpha = 0.85f),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            letterSpacing = 2.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = timeStr,
                color = Color.White,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 58.sp,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = ":$secStr",
                color = theme.secondary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                modifier = Modifier.padding(bottom = 10.dp)
            )
        }
        Text(
            text = dateStr,
            color = Color.White.copy(alpha = 0.72f),
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            letterSpacing = 1.5.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HudStatusBadge(text = "$totalApps MODULES", color = theme.primary)
            HudStatusBadge(text = "$gameCount GAMES", color = theme.secondary)
        }
    }
}

@Composable
private fun HudStatusBadge(text: String, color: Color) {
    Box(
        modifier = Modifier
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(
            text = text,
            color = color,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FavoriteTechCard(
    app: AppInfo,
    theme: HudThemeMode,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(ChamferedTechShape(10.dp))
            .background(theme.surface.copy(alpha = 0.78f))
            .border(1.dp, theme.primary.copy(alpha = 0.4f), ChamferedTechShape(10.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            if (app.isGame) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(theme.secondary)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            color = Color.White,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AppDrawerOverlay(
    apps: List<AppInfo>,
    favoritePackages: Set<String>,
    theme: HudThemeMode,
    onClose: () -> Unit,
    onLaunchApp: (AppInfo) -> Unit,
    onLongPressApp: (AppInfo) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var activeFilter by remember { mutableStateOf(DrawerFilter.ALL) }

    val filteredApps = remember(apps, favoritePackages, searchQuery, activeFilter) {
        apps.filter { app ->
            val matchesFilter = when (activeFilter) {
                DrawerFilter.ALL -> true
                DrawerFilter.GAMES -> app.isGame
                DrawerFilter.FAVORITES -> favoritePackages.contains(app.packageName)
            }
            val matchesSearch = searchQuery.isBlank() ||
                app.label.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.bgDeep.copy(alpha = 0.96f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Drawer Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "// SYSTEM MATRIX [${filteredApps.size}]",
                color = theme.primary,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                letterSpacing = 1.5.sp
            )
            IconButton(onClick = onClose) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Drawer",
                    tint = theme.secondary
                )
            }
        }

        // Search Input
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ChamferedTechShape(8.dp))
                .background(theme.surface)
                .border(1.dp, theme.primary.copy(alpha = 0.5f), ChamferedTechShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = theme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "SEARCH // MODULE NAME...",
                        color = Color.White.copy(alpha = 0.4f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(
                        color = Color.White,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp
                    ),
                    cursorBrush = SolidColor(theme.primary),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (searchQuery.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear",
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { searchQuery = "" }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Chips
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            DrawerFilter.entries.forEach { filter ->
                val selected = activeFilter == filter
                val chipColor = if (filter == DrawerFilter.GAMES) theme.secondary else theme.primary
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(ChamferedTechShape(6.dp))
                        .background(if (selected) chipColor.copy(alpha = 0.22f) else theme.surface)
                        .border(
                            1.dp,
                            if (selected) chipColor else Color.White.copy(alpha = 0.18f),
                            ChamferedTechShape(6.dp)
                        )
                        .clickable { activeFilter = filter }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (filter == DrawerFilter.GAMES) {
                        Icon(
                            imageVector = Icons.Default.SportsEsports,
                            contentDescription = null,
                            tint = if (selected) chipColor else Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    Text(
                        text = filter.label,
                        color = if (selected) chipColor else Color.White.copy(alpha = 0.7f),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Apps Grid
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            contentPadding = PaddingValues(bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(filteredApps, key = { it.componentName.flattenToString() }) { app ->
                val isPinned = favoritePackages.contains(app.packageName)
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .combinedClickable(
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) }
                        )
                        .padding(vertical = 6.dp, horizontal = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box {
                        Image(
                            bitmap = app.icon,
                            contentDescription = app.label,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .border(
                                    1.dp,
                                    if (isPinned) theme.primary else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(12.dp)
                                )
                        )
                        if (app.isGame) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(theme.secondary)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = app.label,
                        color = Color.White.copy(alpha = 0.92f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                        lineHeight = 13.sp
                    )
                }
            }
        }
    }
}
