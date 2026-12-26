package com.example.home

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppItem
import com.example.data.AppRepository
import com.example.data.LauncherPreferences
import com.example.data.SystemTelemetryHelper
import com.example.myra.MyraEngine
import com.example.ui.theme.LocalCyberTheme
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    prefs: LauncherPreferences,
    telemetry: SystemTelemetryHelper,
    myraEngine: MyraEngine,
    onOpenAppDrawer: () -> Unit,
    onOpenTerminal: () -> Unit,
    onOpenRadar: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMyra: () -> Unit,
    onOpenPermissions: () -> Unit,
    onOpenWallpaperStudio: () -> Unit
) {
    val context = LocalContext.current
    val theme = LocalCyberTheme.current
    val scope = rememberCoroutineScope()

    val battery by telemetry.batteryState.collectAsState()
    val isTorchOn by telemetry.isTorchOn.collectAsState()
    val isSpeaking by myraEngine.isSpeaking.collectAsState()

    var memTelemetry by remember { mutableStateOf(telemetry.getMemoryTelemetry()) }
    var storTelemetry by remember { mutableStateOf(telemetry.getStorageTelemetry()) }
    var netTelemetry by remember { mutableStateOf(telemetry.getNetworkTelemetry()) }

    var favoriteApps by remember { mutableStateOf<List<AppItem>>(emptyList()) }
    var searchInput by remember { mutableStateOf("") }
    val gestureManager = remember { com.example.gestures.GestureManager(context, prefs) }

    LaunchedEffect(Unit) {
        scope.launch {
            val all = AppRepository.getInstalledApps(context, prefs.getFavoriteApps(), prefs.getHiddenApps())
            favoriteApps = all.filter { it.isFavorite }.take(5)
            // If favorites empty, pick common first apps
            if (favoriteApps.isEmpty()) {
                favoriteApps = all.take(5)
            }
        }
        memTelemetry = telemetry.getMemoryTelemetry()
        storTelemetry = telemetry.getStorageTelemetry()
        netTelemetry = telemetry.getNetworkTelemetry()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // TWH ORG Branded Wallpaper System (Visible behind clock, widgets & dock)
        com.example.wallpaper.TwhWallpaperView(prefs = prefs)

        // Optional translucent circuit board overlay
        if (prefs.showCircuitsBackground) {
            CircuitBackground()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            // Top HUD Bar: Brand, Quick Flashlight & Settings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(theme.primaryNeon.copy(alpha = 0.2f))
                            .border(1.dp, theme.primaryNeon, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "TWH Security",
                            tint = theme.primaryNeon,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "TWH LAUNCHER",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                            color = theme.primaryNeon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "THE WORLD HACKERS ORGANISATION",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = theme.textSecondary,
                            fontSize = 8.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Flashlight Quick Toggle
                    IconButton(
                        onClick = { telemetry.toggleFlashlight() },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isTorchOn) theme.primaryNeon else theme.cardSurface)
                            .border(1.dp, theme.borderNeon.copy(alpha = 0.4f), CircleShape)
                            .testTag("home_torch_toggle")
                    ) {
                        Icon(
                            imageVector = if (isTorchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                            contentDescription = "Torch",
                            tint = if (isTorchOn) Color.Black else theme.primaryNeon,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    // Wallpaper Studio Quick Shortcut
                    IconButton(
                        onClick = onOpenWallpaperStudio,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(theme.cardSurface)
                            .border(1.dp, theme.borderNeon.copy(alpha = 0.4f), CircleShape)
                            .testTag("home_wallpaper_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = "Wallpaper Studio",
                            tint = theme.primaryNeon,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Settings Shortcut
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(theme.cardSurface)
                            .border(1.dp, theme.borderNeon.copy(alpha = 0.4f), CircleShape)
                            .testTag("home_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = theme.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Scrollable Home HUD Section
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Giant Digital Clock Widget
                CyberClockWidget(is24Hour = prefs.is24HourClock)

                // Center HUD: Mini Circular Radar Widget & Hardware Rings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Circular Animated Radar
                    MiniRadarWidget(onClick = onOpenRadar)

                    Spacer(modifier = Modifier.width(10.dp))

                    // Telemetry Rings
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TelemetryRingGauge(
                                title = "RAM LOAD",
                                valueStr = "${memTelemetry.usedGb}G / ${memTelemetry.totalGb}G",
                                percent = memTelemetry.usagePercent,
                                color = theme.primaryNeon,
                                modifier = Modifier.weight(1f)
                            )
                            TelemetryRingGauge(
                                title = "BATTERY",
                                valueStr = "${battery.voltageMv} mV",
                                percent = battery.level,
                                color = if (battery.isCharging) theme.successColor else theme.secondaryNeon,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Storage bar
                        TelemetryRingGauge(
                            title = "STORAGE FREE",
                            valueStr = "${storTelemetry.availableGb}G / ${storTelemetry.totalGb}G",
                            percent = storTelemetry.usagePercent,
                            color = theme.accentGlow,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Active Network Telemetry Ticker
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.cardSurface.copy(alpha = 0.85f))
                        .border(1.dp, theme.borderNeon.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                        .clickable { onOpenWifi() }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = null,
                            tint = theme.primaryNeon,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${netTelemetry.type}: ${netTelemetry.ssid}",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "IP: ${netTelemetry.ipAddress}",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary,
                        fontSize = 10.sp
                    )
                }

                // Cyber Search Bar
                CyberSearchBar(
                    query = searchInput,
                    onQueryChange = {
                        searchInput = it
                        if (it.isNotBlank()) onOpenAppDrawer()
                    },
                    onMicClick = onOpenMyra,
                    onTerminalClick = onOpenTerminal
                )

                // Pinned Favorite Apps Row
                if (favoriteApps.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(theme.cardSurface.copy(alpha = 0.8f))
                            .border(1.dp, theme.borderNeon.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        favoriteApps.forEach { app ->
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { AppRepository.launchApp(context, app.packageName) }
                                    .padding(4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(theme.cardSurfaceVariant)
                                        .border(1.dp, theme.borderNeon.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (app.icon != null) {
                                        val bmp = remember(app.packageName) { drawableToBitmap(app.icon) }
                                        if (bmp != null) {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = app.label,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = app.label,
                                    color = theme.textPrimary,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(54.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Command Dock with Center MYRA AI Floating Orb
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                // Terminal Shortcut
                IconButton(
                    onClick = onOpenTerminal,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(theme.cardSurface)
                        .border(1.dp, theme.borderNeon.copy(alpha = 0.5f), CircleShape)
                        .testTag("home_bottom_terminal")
                ) {
                    Icon(
                        imageVector = Icons.Default.Terminal,
                        contentDescription = "Terminal",
                        tint = theme.terminalGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Radar Shortcut
                IconButton(
                    onClick = onOpenRadar,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(theme.cardSurface)
                        .border(1.dp, theme.borderNeon.copy(alpha = 0.5f), CircleShape)
                        .testTag("home_bottom_radar")
                ) {
                    Icon(
                        imageVector = Icons.Default.Radar,
                        contentDescription = "Radar",
                        tint = theme.primaryNeon,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Central MYRA AI Orb Button
                val infiniteTransition = rememberInfiniteTransition()
                val pulseScale by infiniteTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = if (isSpeaking) 1.15f else 1.05f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1000),
                        repeatMode = RepeatMode.Reverse
                    )
                )

                Box(
                    modifier = Modifier
                        .size(66.dp)
                        .scale(pulseScale)
                        .clip(CircleShape)
                        .background(theme.primaryNeon)
                        .border(2.5.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                        .clickable { onOpenMyra() }
                        .testTag("home_myra_assistant_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "MYRA Assistant",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = "MYRA",
                            color = Color.Black,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Bluetooth Discovery Shortcut
                IconButton(
                    onClick = onOpenBluetooth,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(theme.cardSurface)
                        .border(1.dp, theme.borderNeon.copy(alpha = 0.5f), CircleShape)
                        .testTag("home_bottom_bluetooth")
                ) {
                    Icon(
                        imageVector = Icons.Default.Bluetooth,
                        contentDescription = "Bluetooth",
                        tint = theme.secondaryNeon,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // App Drawer Button
                IconButton(
                    onClick = onOpenAppDrawer,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(theme.cardSurface)
                        .border(1.dp, theme.borderNeon.copy(alpha = 0.5f), CircleShape)
                        .testTag("home_bottom_drawer")
                ) {
                    Icon(
                        imageVector = Icons.Default.Apps,
                        contentDescription = "App Drawer",
                        tint = theme.primaryNeon,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        // Gesture Detection Overlay & Tactical HUD Notification
        com.example.gestures.HomeGestureOverlay(
            gestureManager = gestureManager,
            telemetry = telemetry,
            onOpenAppDrawer = onOpenAppDrawer,
            onOpenTerminal = onOpenTerminal,
            onOpenRadar = onOpenRadar,
            onOpenWifi = onOpenWifi,
            onOpenBluetooth = onOpenBluetooth,
            onOpenSettings = onOpenSettings,
            onOpenMyra = onOpenMyra
        )
    }
}

private fun drawableToBitmap(drawable: Drawable): Bitmap? {
    return try {
        val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
        val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bitmap
    } catch (e: Exception) {
        null
    }
}
