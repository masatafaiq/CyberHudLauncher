package com.cyberhud.launcher

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.cyberhud.launcher.data.AppInfo
import com.cyberhud.launcher.data.HudThemeMode
import com.cyberhud.launcher.data.LauncherRepository
import com.cyberhud.launcher.data.SystemTelemetry
import com.cyberhud.launcher.ui.LauncherScreen
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private lateinit var repository: LauncherRepository

    private var installedApps by mutableStateOf<List<AppInfo>>(emptyList())
    private var favoritePackages by mutableStateOf<Set<String>>(emptySet())
    private var telemetry by mutableStateOf(SystemTelemetry(100, false, 0f, 0f, 0))
    private var currentTheme by mutableStateOf(HudThemeMode.CYBER_CYAN)
    private var isDefaultLauncher by mutableStateOf(false)
    private var isDrawerOpen by mutableStateOf(false)

    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            refreshApps()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        repository = LauncherRepository(this)
        currentTheme = repository.getSavedTheme()
        refreshApps()
        refreshStatus()

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        registerReceiver(packageReceiver, filter)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (isDrawerOpen) {
                    isDrawerOpen = false
                }
                // On a home launcher, back press on home screen is a no-op
            }
        })

        setContent {
            LaunchedEffect(Unit) {
                while (true) {
                    telemetry = repository.getSystemTelemetry()
                    delay(5000L)
                }
            }

            LauncherScreen(
                apps = installedApps,
                favoritePackages = favoritePackages,
                telemetry = telemetry,
                theme = currentTheme,
                isDefaultLauncher = isDefaultLauncher,
                isDrawerOpen = isDrawerOpen,
                onOpenDrawer = { isDrawerOpen = true },
                onCloseDrawer = { isDrawerOpen = false },
                onLaunchApp = { app ->
                    isDrawerOpen = false
                    repository.launchApp(app)
                },
                onToggleFavorite = { app ->
                    val updated = favoritePackages.toMutableSet()
                    if (updated.contains(app.packageName)) {
                        updated.remove(app.packageName)
                    } else {
                        updated.add(app.packageName)
                    }
                    favoritePackages = updated
                    repository.saveFavoritePackages(updated)
                },
                onOpenAppInfo = { app ->
                    repository.openAppInfo(app.packageName)
                },
                onUninstallApp = { app ->
                    repository.uninstallApp(app.packageName)
                },
                onCycleTheme = {
                    val modes = HudThemeMode.entries
                    val next = modes[(modes.indexOf(currentTheme) + 1) % modes.size]
                    currentTheme = next
                    repository.saveTheme(next)
                },
                onOpenHomeSettings = {
                    repository.openHomeSettings()
                }
            )
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Pressing the Home button while drawer is open returns to the Home HUD
        if (intent.action == Intent.ACTION_MAIN && intent.hasCategory(Intent.CATEGORY_HOME)) {
            isDrawerOpen = false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        runCatching { unregisterReceiver(packageReceiver) }
    }

    private fun refreshApps() {
        val loaded = repository.loadInstalledApps()
        installedApps = loaded
        favoritePackages = repository.getFavoritePackages(loaded)
    }

    private fun refreshStatus() {
        telemetry = repository.getSystemTelemetry()
        isDefaultLauncher = repository.isDefaultLauncher()
    }
}
