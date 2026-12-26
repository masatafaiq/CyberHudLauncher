package com.cyberhud.launcher.data

import android.app.ActivityManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap

class LauncherRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("cyber_hud_tv_prefs", Context.MODE_PRIVATE)

    fun loadInstalledApps(): List<AppInfo> {
        val pm = context.packageManager
        val leanbackIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER)
        }
        val standardIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val leanbackInfos = queryActivities(pm, leanbackIntent)
        val standardInfos = queryActivities(pm, standardIntent)

        val myPackage = context.packageName
        val mergedByPackage = linkedMapOf<String, ResolveInfo>()

        // Prefer Leanback (TV-optimized) entry if an app has both
        for (info in leanbackInfos) {
            val pkg = info.activityInfo.packageName
            if (pkg != myPackage && !mergedByPackage.containsKey(pkg)) {
                mergedByPackage[pkg] = info
            }
        }
        for (info in standardInfos) {
            val pkg = info.activityInfo.packageName
            if (pkg != myPackage && !mergedByPackage.containsKey(pkg)) {
                mergedByPackage[pkg] = info
            }
        }

        return mergedByPackage.values
            .map { info ->
                val pkg = info.activityInfo.packageName
                val label = info.loadLabel(pm).toString()
                val component = ComponentName(pkg, info.activityInfo.name)
                val drawable = info.activityInfo.loadBanner(pm)
                    ?: pm.getApplicationBanner(info.activityInfo.applicationInfo)
                    ?: info.loadIcon(pm)
                val iconBitmap = drawableToImageBitmap(drawable)
                val isGame = isAppGame(info.activityInfo.applicationInfo, pkg)
                AppInfo(
                    label = label,
                    packageName = pkg,
                    componentName = component,
                    icon = iconBitmap,
                    isGame = isGame
                )
            }
            .sortedBy { it.label.lowercase() }
    }

    private fun queryActivities(pm: PackageManager, intent: Intent): List<ResolveInfo> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0L))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }
    }

    private fun isAppGame(appInfo: ApplicationInfo, packageName: String): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            appInfo.category == ApplicationInfo.CATEGORY_GAME
        ) {
            return true
        }
        @Suppress("DEPRECATION")
        if ((appInfo.flags and ApplicationInfo.FLAG_IS_GAME) != 0) {
            return true
        }
        val lower = packageName.lowercase()
        return lower.contains("game") ||
            lower.contains("retroarch") ||
            lower.contains("emulat") ||
            lower.contains("geforce") ||
            lower.contains("xbox") ||
            lower.contains("steam") ||
            lower.contains("minecraft") ||
            lower.contains("roblox") ||
            lower.contains("asphalt")
    }

    private fun drawableToImageBitmap(drawable: Drawable): ImageBitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return drawable.bitmap.asImageBitmap()
        }
        val width = drawable.intrinsicWidth.takeIf { it > 0 } ?: 160
        val height = drawable.intrinsicHeight.takeIf { it > 0 } ?: 160
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }

    fun getFavoritePackages(allApps: List<AppInfo>): Set<String> {
        if (!prefs.contains(KEY_FAVORITES)) {
            val defaults = allApps.filter { app ->
                val p = app.packageName.lowercase()
                p.contains("youtube") ||
                    p.contains("netflix") ||
                    p.contains("shahid") ||
                    p.contains("disney") ||
                    p.contains("prime") ||
                    p.contains("plex") ||
                    p.contains("kodi") ||
                    p.contains("vending") ||
                    p.contains("settings") ||
                    app.isGame
            }.take(6).map { it.packageName }.toSet()

            val seeded = defaults.ifEmpty { allApps.take(6).map { it.packageName }.toSet() }
            saveFavoritePackages(seeded)
            return seeded
        }
        return prefs.getStringSet(KEY_FAVORITES, emptySet()) ?: emptySet()
    }

    fun saveFavoritePackages(packages: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITES, packages).apply()
    }

    fun getSavedTheme(): HudThemeMode {
        val name = prefs.getString(KEY_THEME, HudThemeMode.CYBER_CYAN.name)
        return HudThemeMode.entries.firstOrNull { it.name == name } ?: HudThemeMode.CYBER_CYAN
    }

    fun saveTheme(theme: HudThemeMode) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }

    fun getSystemTelemetry(): SystemTelemetry {
        val batteryIntent = context.registerReceiver(
            null,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        )
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL

        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am.getMemoryInfo(memInfo)

        val totalGb = memInfo.totalMem / (1024f * 1024f * 1024f)
        val availGb = memInfo.availMem / (1024f * 1024f * 1024f)
        val usedGb = (totalGb - availGb).coerceAtLeast(0f)
        val ramPct = if (memInfo.totalMem > 0) {
            (((memInfo.totalMem - memInfo.availMem) * 100L) / memInfo.totalMem).toInt()
        } else 0

        return SystemTelemetry(
            batteryPercent = batteryPct,
            isCharging = isCharging,
            usedRamGb = usedGb,
            totalRamGb = totalGb,
            ramPercent = ramPct
        )
    }

    fun launchApp(app: AppInfo) {
        val launchIntent = context.packageManager.getLeanbackLaunchIntentForPackage(app.packageName)
            ?: Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = app.componentName
            }
        launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        runCatching {
            context.startActivity(launchIntent)
        }
    }

    fun openAppInfo(packageName: String) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.parse("package:$packageName")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun uninstallApp(packageName: String) {
        val intent = Intent(Intent.ACTION_DELETE).apply {
            data = Uri.parse("package:$packageName")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun isDefaultLauncher(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
        }
        val resolveInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.packageManager.resolveActivity(
                intent,
                PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
            )
        } else {
            @Suppress("DEPRECATION")
            context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        }
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun openHomeSettings() {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun openDeviceSettings() {
        val intent = Intent(Settings.ACTION_SETTINGS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    companion object {
        private const val KEY_FAVORITES = "tv_favorite_packages"
        private const val KEY_THEME = "tv_hud_theme_mode"
    }
}
