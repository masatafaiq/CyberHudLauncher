package com.cyberhud.launcher.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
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
    onLaunchApp: (AppInfo) -> Unit,
    onToggleFavorite: (AppInfo) -> Unit,
    onOpenAppInfo: (AppInfo) -> Unit,
    onUninstallApp: (AppInfo) -> Unit,
    onCycleTheme: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenDeviceSettings: () -> Unit
) {
    var activeFilter by remember { mutableStateOf(DrawerFilter.ALL) }
    var showSearch by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var focusedAppLabel by remember { mutableStateOf<String?>(null) }
    var selectedAppForMenu by remember { mutableStateOf<AppInfo?>(null) }

    val favoriteApps = remember(apps, favoritePackages) {
        apps.filter { favoritePackages.contains(it.packageName) }
    }

    val filteredApps = remember(apps, favoritePackages, activeFilter, searchQuery) {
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

    val gameCount = remember(apps) { apps.count { it.isGame } }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        CyberHudBackground(theme = theme)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 20.dp)
        ) {
            // Top TV Telemetry & Clock Header
            TvTopHudBar(
                telemetry = telemetry,
                theme = theme,
                totalApps = apps.size,
                gameCount = gameCount,
                isDefaultLauncher = isDefaultLauncher,
                onCycleTheme = onCycleTheme,
                onOpenHomeSettings = onOpenHomeSettings,
                onOpenDeviceSettings = onOpenDeviceSettings
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Pinned Tactical Dock (Horizontal TV Row)
            if (favoriteApps.isNotEmpty() && !showSearch) {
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
                        fontSize = 13.sp,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "${favoriteApps.size} PINNED",
                        color = Color.White.copy(alpha = 0.55f),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)
                ) {
                    items(favoriteApps, key = { "fav_${it.componentName.flattenToString()}" }) { app ->
                        TvDockCard(
                            app = app,
                            theme = theme,
                            onFocus = { focusedAppLabel = app.label },
                            onClick = { onLaunchApp(app) },
                            onMenuAction = { selectedAppForMenu = app }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Filter Bar + Search Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "// MATRIX [${filteredApps.size}]",
                    color = theme.primary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 1.5.sp
                )

                Spacer(modifier = Modifier.width(6.dp))

                DrawerFilter.entries.forEach { filter ->
                    val selected = activeFilter == filter
                    val accent = if (filter == DrawerFilter.GAMES) theme.secondary else theme.primary
                    HudFocusableButton(
                        label = filter.label,
                        icon = if (filter == DrawerFilter.GAMES) Icons.Default.SportsEsports else null,
                        accentColor = accent,
                        isSelected = selected,
                        surfaceColor = theme.surface,
                        onClick = { activeFilter = filter }
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                HudFocusableButton(
                    label = if (showSearch) "CLOSE SEARCH" else "SEARCH",
                    icon = if (showSearch) Icons.Default.Close else Icons.Default.Search,
                    accentColor = theme.primary,
                    isSelected = showSearch,
                    surfaceColor = theme.surface,
                    onClick = {
                        showSearch = !showSearch
                        if (!showSearch) searchQuery = ""
                    }
                )
            }

            AnimatedVisibility(visible = showSearch) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                        .clip(ChamferedTechShape(8.dp))
                        .background(theme.surface)
                        .border(1.5.dp, theme.primary.copy(alpha = 0.7f), ChamferedTechShape(8.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = theme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "TYPE APP NAME TO FILTER...",
                                color = Color.White.copy(alpha = 0.45f),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                color = Color.White,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            ),
                            cursorBrush = SolidColor(theme.primary),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Main TV App Matrix Grid
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 148.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredApps, key = { it.componentName.flattenToString() }) { app ->
                    val isPinned = favoritePackages.contains(app.packageName)
                    TvGridAppCard(
                        app = app,
                        isPinned = isPinned,
                        theme = theme,
                        onFocus = { focusedAppLabel = app.label },
                        onClick = { onLaunchApp(app) },
                        onMenuAction = { selectedAppForMenu = app }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Remote Status Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ChamferedTechShape(6.dp))
                    .background(theme.surface.copy(alpha = 0.72f))
                    .border(1.dp, theme.primary.copy(alpha = 0.25f), ChamferedTechShape(6.dp))
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (focusedAppLabel != null) "TARGET // ${focusedAppLabel!!.uppercase()}" else "CYBERHUD // READY",
                    color = theme.primary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "OK: LAUNCH   •   HOLD OK / MENU: PIN & OPTIONS",
                    color = Color.White.copy(alpha = 0.65f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }
        }

        // D-Pad Navigable Tactical Action Dialog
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
                        fontSize = 17.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = app.packageName,
                            color = Color.White.copy(alpha = 0.55f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp
                        )
                        HudFocusableButton(
                            label = if (isPinned) "UNPIN FROM DOCK" else "PIN TO TACTICAL DOCK",
                            icon = Icons.Default.PushPin,
                            accentColor = theme.primary,
                            isSelected = false,
                            surfaceColor = Color.Black.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onToggleFavorite(app)
                                selectedAppForMenu = null
                            }
                        )
                        HudFocusableButton(
                            label = "SYSTEM INFO",
                            icon = Icons.Default.Info,
                            accentColor = Color.White,
                            isSelected = false,
                            surfaceColor = Color.Black.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onOpenAppInfo(app)
                                selectedAppForMenu = null
                            }
                        )
                        HudFocusableButton(
                            label = "UNINSTALL APP",
                            icon = Icons.Default.Delete,
                            accentColor = theme.secondary,
                            isSelected = false,
                            surfaceColor = Color.Black.copy(alpha = 0.4f),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                onUninstallApp(app)
                                selectedAppForMenu = null
                            }
                        )
                    }
                },
                confirmButton = {
                    HudFocusableButton(
                        label = "CLOSE",
                        icon = null,
                        accentColor = theme.primary,
                        isSelected = false,
                        surfaceColor = Color.Black.copy(alpha = 0.4f),
                        onClick = { selectedAppForMenu = null }
                    )
                }
            )
        }
    }
}

@Composable
private fun TvTopHudBar(
    telemetry: SystemTelemetry,
    theme: HudThemeMode,
    totalApps: Int,
    gameCount: Int,
    isDefaultLauncher: Boolean,
    onCycleTheme: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenDeviceSettings: () -> Unit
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
        SimpleDateFormat("EEE, dd MMM", Locale.getDefault()).format(Date(now)).uppercase()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(ChamferedTechShape(10.dp))
            .background(theme.surface.copy(alpha = 0.78f))
            .border(1.dp, theme.primary.copy(alpha = 0.4f), ChamferedTechShape(10.dp))
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: Brand + Clock
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Tv,
                contentDescription = null,
                tint = theme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = "CYBERHUD // TV OS",
                    color = theme.primary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "$dateStr  •  $totalApps APPS  •  $gameCount GAMES",
                    color = Color.White.copy(alpha = 0.65f),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp
                )
            }
            Spacer(modifier = Modifier.width(22.dp))
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = timeStr,
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp
                )
                Text(
                    text = ":$secStr",
                    color = theme.secondary,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
                )
            }
        }

        // Right: Telemetry + Controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Memory,
                    contentDescription = "RAM",
                    tint = theme.primary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = String.format(
                        Locale.US,
                        "RAM %.1f/%.1fG",
                        telemetry.usedRamGb,
                        telemetry.totalRamGb
                    ),
                    color = Color.White,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp
                )
            }

            if (!isDefaultLauncher) {
                HudFocusableButton(
                    label = "SET DEFAULT",
                    icon = null,
                    accentColor = theme.secondary,
                    isSelected = true,
                    surfaceColor = theme.surface,
                    onClick = onOpenHomeSettings
                )
            }

            HudFocusableButton(
                label = theme.displayName,
                icon = Icons.Default.Palette,
                accentColor = theme.primary,
                isSelected = false,
                surfaceColor = Color.Black.copy(alpha = 0.35f),
                onClick = onCycleTheme
            )

            HudFocusableButton(
                label = "SETTINGS",
                icon = Icons.Default.Settings,
                accentColor = Color.White,
                isSelected = false,
                surfaceColor = Color.Black.copy(alpha = 0.35f),
                onClick = onOpenDeviceSettings
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TvDockCard(
    app: AppInfo,
    theme: HudThemeMode,
    onFocus: () -> Unit,
    onClick: () -> Unit,
    onMenuAction: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.07f else 1f,
        animationSpec = tween(150),
        label = "dock_scale"
    )
    val borderColor = if (isFocused) theme.primary else theme.primary.copy(alpha = 0.32f)

    Column(
        modifier = Modifier
            .width(168.dp)
            .scale(scale)
            .clip(ChamferedTechShape(10.dp))
            .background(
                if (isFocused) theme.primary.copy(alpha = 0.2f) else theme.surface.copy(alpha = 0.82f)
            )
            .border(if (isFocused) 2.dp else 1.dp, borderColor, ChamferedTechShape(10.dp))
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocus()
            }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.Menu) {
                    onMenuAction()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(
                onClick = onClick,
                onLongClick = onMenuAction
            )
            .focusable()
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.35f)),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
            )
            if (app.isGame) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(theme.secondary)
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = app.label,
            color = if (isFocused) Color.White else Color.White.copy(alpha = 0.88f),
            fontFamily = FontFamily.Monospace,
            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TvGridAppCard(
    app: AppInfo,
    isPinned: Boolean,
    theme: HudThemeMode,
    onFocus: () -> Unit,
    onClick: () -> Unit,
    onMenuAction: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.06f else 1f,
        animationSpec = tween(150),
        label = "grid_scale"
    )
    val borderColor = when {
        isFocused -> theme.primary
        isPinned -> theme.primary.copy(alpha = 0.45f)
        else -> Color.White.copy(alpha = 0.14f)
    }

    Column(
        modifier = Modifier
            .scale(scale)
            .clip(ChamferedTechShape(8.dp))
            .background(
                if (isFocused) theme.primary.copy(alpha = 0.18f) else theme.surface.copy(alpha = 0.68f)
            )
            .border(if (isFocused) 2.dp else 1.dp, borderColor, ChamferedTechShape(8.dp))
            .onFocusChanged {
                isFocused = it.isFocused
                if (it.isFocused) onFocus()
            }
            .onKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp && event.key == Key.Menu) {
                    onMenuAction()
                    true
                } else {
                    false
                }
            }
            .combinedClickable(
                onClick = onClick,
                onLongClick = onMenuAction
            )
            .focusable()
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            contentAlignment = Alignment.Center
        ) {
            Image(
                bitmap = app.icon,
                contentDescription = app.label,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
            )
            if (app.isGame) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(theme.secondary)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = app.label,
            color = if (isFocused) Color.White else Color.White.copy(alpha = 0.85f),
            fontFamily = FontFamily.Monospace,
            fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Normal,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HudFocusableButton(
    label: String,
    icon: ImageVector?,
    accentColor: Color,
    isSelected: Boolean,
    surfaceColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isFocused) 1.05f else 1f,
        animationSpec = tween(120),
        label = "btn_scale"
    )
    val bgColor = when {
        isFocused -> accentColor.copy(alpha = 0.28f)
        isSelected -> accentColor.copy(alpha = 0.16f)
        else -> surfaceColor
    }
    val borderColor = when {
        isFocused -> accentColor
        isSelected -> accentColor.copy(alpha = 0.7f)
        else -> Color.White.copy(alpha = 0.2f)
    }

    Row(
        modifier = modifier
            .scale(scale)
            .clip(ChamferedTechShape(6.dp))
            .background(bgColor)
            .border(if (isFocused) 2.dp else 1.dp, borderColor, ChamferedTechShape(6.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .combinedClickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isFocused || isSelected) accentColor else Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            color = if (isFocused || isSelected) Color.White else Color.White.copy(alpha = 0.85f),
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1
        )
    }
}
