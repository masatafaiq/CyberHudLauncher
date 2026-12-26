package com.cyberhud.launcher.data

import android.content.ComponentName
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap

data class AppInfo(
    val label: String,
    val packageName: String,
    val componentName: ComponentName,
    val icon: ImageBitmap,
    val isGame: Boolean
)

data class SystemTelemetry(
    val batteryPercent: Int,
    val isCharging: Boolean,
    val usedRamGb: Float,
    val totalRamGb: Float,
    val ramPercent: Int
)

enum class HudThemeMode(
    val displayName: String,
    val primary: Color,
    val secondary: Color,
    val bgDeep: Color,
    val surface: Color
) {
    CYBER_CYAN(
        displayName = "CYBER CYAN",
        primary = Color(0xFF00F0FF),
        secondary = Color(0xFFFF2A85),
        bgDeep = Color(0xFF060913),
        surface = Color(0xFF0D1426)
    ),
    CRIMSON_OPS(
        displayName = "CRIMSON OPS",
        primary = Color(0xFFFF3355),
        secondary = Color(0xFFFFB800),
        bgDeep = Color(0xFF100609),
        surface = Color(0xFF1E0B11)
    ),
    MATRIX_GREEN(
        displayName = "MATRIX OPS",
        primary = Color(0xFF00FF88),
        secondary = Color(0xFF00D4FF),
        bgDeep = Color(0xFF050F0A),
        surface = Color(0xFF0A1D14)
    ),
    PLASMA_PURPLE(
        displayName = "PLASMA CORE",
        primary = Color(0xFFB84DFF),
        secondary = Color(0xFF00F0FF),
        bgDeep = Color(0xFF0B0614),
        surface = Color(0xFF160B29)
    )
}

enum class DrawerFilter(val label: String) {
    ALL("ALL SYSTEMS"),
    GAMES("GAMES"),
    FAVORITES("PINNED")
}
