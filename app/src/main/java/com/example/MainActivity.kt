package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.appdrawer.AppDrawerScreen
import com.example.bluetooth.BluetoothScannerScreen
import com.example.data.LauncherPreferences
import com.example.data.SystemTelemetryHelper
import com.example.home.HomeScreen
import com.example.myra.MyraChatDialog
import com.example.myra.MyraCommandAction
import com.example.myra.MyraEngine
import com.example.myra.MyraWelcomeAndSetupDialog
import com.example.permissions.PermissionWizardDialog
import com.example.radar.CyberRadarScreen
import com.example.settings.SettingsScreen
import com.example.terminal.TerminalScreen
import com.example.ui.theme.CyberThemeType
import com.example.ui.theme.MyApplicationTheme
import com.example.wifi.WifiScannerScreen

enum class LauncherScreen {
    HOME,
    APP_DRAWER,
    TERMINAL,
    RADAR,
    WIFI_SCANNER,
    BLUETOOTH_SCANNER,
    SETTINGS,
    WALLPAPER_STUDIO
}

class MainActivity : ComponentActivity() {

    private lateinit var prefs: LauncherPreferences
    private lateinit var telemetry: SystemTelemetryHelper
    private lateinit var myraEngine: MyraEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        prefs = LauncherPreferences(this)
        telemetry = SystemTelemetryHelper(this)
        myraEngine = MyraEngine(this, prefs, telemetry)

        setContent {
            var currentTheme by remember { mutableStateOf(prefs.themeType) }
            var currentScreen by remember { mutableStateOf(LauncherScreen.HOME) }

            var showWelcomeSetup by remember { mutableStateOf(!prefs.isFirstRunDone) }
            var showMyraChat by remember { mutableStateOf(false) }
            var showPermissionWizard by remember { mutableStateOf(false) }

            // Handle MYRA voice commands that affect navigation or themes
            DisposableEffect(Unit) {
                myraEngine.onCommandTriggered = { action ->
                    when (action) {
                        is MyraCommandAction.ChangeTheme -> {
                            currentTheme = action.theme
                        }
                        is MyraCommandAction.OpenSettings -> {
                            currentScreen = LauncherScreen.SETTINGS
                            showMyraChat = false
                        }
                        is MyraCommandAction.OpenWifi -> {
                            currentScreen = LauncherScreen.WIFI_SCANNER
                            showMyraChat = false
                        }
                        is MyraCommandAction.OpenBluetooth -> {
                            currentScreen = LauncherScreen.BLUETOOTH_SCANNER
                            showMyraChat = false
                        }
                        is MyraCommandAction.OpenTerminal -> {
                            currentScreen = LauncherScreen.TERMINAL
                            showMyraChat = false
                        }
                        is MyraCommandAction.OpenRadar -> {
                            currentScreen = LauncherScreen.RADAR
                            showMyraChat = false
                        }
                        is MyraCommandAction.OpenAppDrawer -> {
                            currentScreen = LauncherScreen.APP_DRAWER
                            showMyraChat = false
                        }
                        is MyraCommandAction.OpenWallpaperStudio -> {
                            currentScreen = LauncherScreen.WALLPAPER_STUDIO
                            showMyraChat = false
                        }
                        else -> {}
                    }
                }
                onDispose {}
            }

            MyApplicationTheme(themeType = currentTheme) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    when (currentScreen) {
                        LauncherScreen.HOME -> {
                            HomeScreen(
                                prefs = prefs,
                                telemetry = telemetry,
                                myraEngine = myraEngine,
                                onOpenAppDrawer = { currentScreen = LauncherScreen.APP_DRAWER },
                                onOpenTerminal = { currentScreen = LauncherScreen.TERMINAL },
                                onOpenRadar = { currentScreen = LauncherScreen.RADAR },
                                onOpenWifi = { currentScreen = LauncherScreen.WIFI_SCANNER },
                                onOpenBluetooth = { currentScreen = LauncherScreen.BLUETOOTH_SCANNER },
                                onOpenSettings = { currentScreen = LauncherScreen.SETTINGS },
                                onOpenMyra = { showMyraChat = true },
                                onOpenPermissions = { showPermissionWizard = true },
                                onOpenWallpaperStudio = { currentScreen = LauncherScreen.WALLPAPER_STUDIO }
                            )
                        }

                        LauncherScreen.APP_DRAWER -> {
                            AppDrawerScreen(
                                prefs = prefs,
                                onNavigateBack = { currentScreen = LauncherScreen.HOME }
                            )
                        }

                        LauncherScreen.TERMINAL -> {
                            TerminalScreen(
                                prefs = prefs,
                                telemetry = telemetry,
                                myraEngine = myraEngine,
                                onNavigateBack = { currentScreen = LauncherScreen.HOME },
                                onOpenWifi = { currentScreen = LauncherScreen.WIFI_SCANNER },
                                onOpenBluetooth = { currentScreen = LauncherScreen.BLUETOOTH_SCANNER },
                                onOpenRadar = { currentScreen = LauncherScreen.RADAR }
                            )
                        }

                        LauncherScreen.RADAR -> {
                            CyberRadarScreen(
                                onNavigateBack = { currentScreen = LauncherScreen.HOME }
                            )
                        }

                        LauncherScreen.WIFI_SCANNER -> {
                            WifiScannerScreen(
                                telemetry = telemetry,
                                onNavigateBack = { currentScreen = LauncherScreen.HOME }
                            )
                        }

                        LauncherScreen.BLUETOOTH_SCANNER -> {
                            BluetoothScannerScreen(
                                onNavigateBack = { currentScreen = LauncherScreen.HOME }
                            )
                        }

                        LauncherScreen.SETTINGS -> {
                            SettingsScreen(
                                prefs = prefs,
                                telemetry = telemetry,
                                myraEngine = myraEngine,
                                onNavigateBack = { currentScreen = LauncherScreen.HOME },
                                onThemeChanged = { newTheme ->
                                    currentTheme = newTheme
                                },
                                onOpenWallpaperStudio = { currentScreen = LauncherScreen.WALLPAPER_STUDIO }
                            )
                        }

                        LauncherScreen.WALLPAPER_STUDIO -> {
                            com.example.wallpaper.WallpaperStudioScreen(
                                prefs = prefs,
                                onNavigateBack = { currentScreen = LauncherScreen.HOME }
                            )
                        }
                    }

                    // First-Time Welcome & Setup Dialog
                    if (showWelcomeSetup) {
                        MyraWelcomeAndSetupDialog(
                            prefs = prefs,
                            onDismiss = { showWelcomeSetup = false }
                        )
                    }

                    // Floating MYRA AI Assistant Chat & Voice Dialog
                    if (showMyraChat) {
                        MyraChatDialog(
                            myraEngine = myraEngine,
                            onDismiss = { showMyraChat = false }
                        )
                    }

                    // Permission Wizard
                    if (showPermissionWizard) {
                        PermissionWizardDialog(
                            onDismiss = { showPermissionWizard = false }
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        telemetry.unregister()
        myraEngine.release()
    }
}
