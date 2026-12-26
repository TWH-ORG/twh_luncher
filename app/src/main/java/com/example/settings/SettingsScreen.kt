package com.example.settings

import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherPreferences
import com.example.data.SystemTelemetryHelper
import com.example.myra.GeminiApiClient
import com.example.myra.MyraEngine
import com.example.ui.theme.CyberThemeType
import com.example.ui.theme.LocalCyberTheme
import com.example.ui.theme.getCyberThemeColors
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    prefs: LauncherPreferences,
    telemetry: SystemTelemetryHelper,
    myraEngine: MyraEngine,
    onNavigateBack: () -> Unit,
    onThemeChanged: (CyberThemeType) -> Unit,
    onOpenWallpaperStudio: () -> Unit
) {
    BackHandler { onNavigateBack() }
    val context = LocalContext.current
    val currentTheme = LocalCyberTheme.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Category Tabs: 0: Appearance, 1: Home, 2: Gestures, 3: MYRA AI, 4: Security, 5: System
    var selectedCategoryIndex by remember { mutableStateOf(0) }
    val categoryTitles = listOf("APPEARANCE", "HOME SCREEN", "GESTURES", "MYRA AI", "SECURITY", "SYSTEM")
    val gestureManager = remember { com.example.gestures.GestureManager(context, prefs) }

    // State bindings
    var currentThemeType by remember { mutableStateOf(prefs.themeType) }
    var circuitsBgEnabled by remember { mutableStateOf(prefs.showCircuitsBackground) }
    var gridCols by remember { mutableStateOf(prefs.gridColumns) }
    var iconSize by remember { mutableStateOf(prefs.iconSizeDp) }
    var glowIntensity by remember { mutableStateOf(prefs.glowIntensity) }
    var is24hClock by remember { mutableStateOf(prefs.is24HourClock) }
    var myraEnabled by remember { mutableStateOf(prefs.isMyraEnabled) }
    var wakeWordEnabled by remember { mutableStateOf(prefs.isWakeWordEnabled) }
    var voiceFeedback by remember { mutableStateOf(prefs.isVoiceFeedbackEnabled) }
    var speechRate by remember { mutableFloatStateOf(prefs.speechSpeed) }
    var apiKeyText by remember { mutableStateOf(prefs.geminiApiKey) }
    var showApiKey by remember { mutableStateOf(false) }
    var testApiStatus by remember { mutableStateOf<String?>(null) }
    var isTestingApi by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(currentTheme.backgroundDark)
    ) {
        com.example.ui.components.TwhBrandWatermark(
            modifier = Modifier.align(Alignment.BottomCenter),
            heightDp = 130,
            alpha = 0.55f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 36.dp, start = 16.dp, end = 16.dp, bottom = 12.dp)
        ) {
        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("settings_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = currentTheme.primaryNeon
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "CYBER SETTINGS",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = currentTheme.primaryNeon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "TWH ORG COMMAND CONSOLE",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = currentTheme.textSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(currentTheme.primaryNeon.copy(alpha = 0.15f))
                    .border(1.dp, currentTheme.primaryNeon, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = currentTheme.type.name,
                    color = currentTheme.primaryNeon,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Futuristic Horizontal Scrollable Tab Navigation
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categoryTitles.forEachIndexed { index, title ->
                val isSelected = selectedCategoryIndex == index
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) currentTheme.primaryNeon else currentTheme.cardSurface)
                        .border(
                            1.dp,
                            if (isSelected) currentTheme.primaryNeon else currentTheme.borderNeon.copy(alpha = 0.3f),
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedCategoryIndex = index }
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) Color.Black else currentTheme.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Content Area by Category
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when (selectedCategoryIndex) {
                // A. APPEARANCE
                0 -> {
                    SettingsSectionCard(title = "FIVE CYBER SECURITY THEMES") {
                        Text(
                            text = "Select a tactical theme. Changes the entire launcher palette, radar, widgets, and HUD.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = currentTheme.textSecondary
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        CyberThemeType.values().forEach { themeType ->
                            val isSel = currentThemeType == themeType
                            val sampleColors = getCyberThemeColors(themeType)

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isSel) currentTheme.cardSurfaceVariant else currentTheme.cardSurface)
                                    .border(
                                        width = 1.5.dp,
                                        color = if (isSel) sampleColors.primaryNeon else sampleColors.borderNeon.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        currentThemeType = themeType
                                        prefs.themeType = themeType
                                        onThemeChanged(themeType)
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(sampleColors.primaryNeon)
                                            .border(1.dp, Color.White, CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = themeType.displayName,
                                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                            color = currentTheme.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = themeType.description,
                                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                            color = currentTheme.textSecondary,
                                            fontSize = 10.sp
                                        )
                                    }
                                }

                                if (isSel) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(sampleColors.primaryNeon)
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Text("ACTIVE", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    SettingsSectionCard(title = "TWH WALLPAPER STUDIO (4K)") {
                        Text(
                            text = "Configure official TWH ORG cyber globe wallpapers, custom photos, live matrix rain, blur, brightness, contrast, and parallax depth effects.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = currentTheme.textSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "CURRENT: ${prefs.wallpaperType.title.uppercase()}",
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = currentTheme.primaryNeon,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = onOpenWallpaperStudio,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("open_wallpaper_studio_button"),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = currentTheme.primaryNeon,
                                contentColor = Color.Black
                            )
                        ) {
                            Icon(Icons.Default.ColorLens, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("LAUNCH TWH WALLPAPER STUDIO", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }

                    SettingsSectionCard(title = "VISUAL EFFECTS & DENSITY") {
                        // Circuits background
                        SettingsToggleRow(
                            label = "Animated Circuit Background",
                            description = "Render glowing digital circuits & matrix grid",
                            checked = circuitsBgEnabled,
                            onCheckedChange = {
                                circuitsBgEnabled = it
                                prefs.showCircuitsBackground = it
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Glow intensity
                        Text("GLOW INTENSITY: $glowIntensity", color = currentTheme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("LOW", "MEDIUM", "HIGH").forEach { level ->
                                val isChosen = glowIntensity == level
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isChosen) currentTheme.primaryNeon else currentTheme.cardSurface)
                                        .border(1.dp, currentTheme.borderNeon, RoundedCornerShape(6.dp))
                                        .clickable {
                                            glowIntensity = level
                                            prefs.glowIntensity = level
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(level, color = if (isChosen) Color.Black else currentTheme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Grid Columns
                        Text("APP DRAWER GRID: $gridCols COLUMNS", color = currentTheme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(4, 5).forEach { cols ->
                                val isChosen = gridCols == cols
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isChosen) currentTheme.primaryNeon else currentTheme.cardSurface)
                                        .border(1.dp, currentTheme.borderNeon, RoundedCornerShape(6.dp))
                                        .clickable {
                                            gridCols = cols
                                            prefs.gridColumns = cols
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("$cols x GRID", color = if (isChosen) Color.Black else currentTheme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Icon Size
                        Text("ICON SIZE: ${iconSize}dp", color = currentTheme.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(48, 54, 62).forEach { sz ->
                                val isChosen = iconSize == sz
                                val label = when (sz) {
                                    48 -> "COMPACT"
                                    54 -> "STANDARD"
                                    else -> "LARGE"
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(if (isChosen) currentTheme.primaryNeon else currentTheme.cardSurface)
                                        .border(1.dp, currentTheme.borderNeon, RoundedCornerShape(6.dp))
                                        .clickable {
                                            iconSize = sz
                                            prefs.iconSizeDp = sz
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = if (isChosen) Color.Black else currentTheme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // B. HOME SCREEN
                1 -> {
                    SettingsSectionCard(title = "CLOCK & HUD CONFIGURATION") {
                        SettingsToggleRow(
                            label = "24-Hour Military Format",
                            description = "Display time in 24-hour cyberpunk format (e.g. 23:45:12)",
                            checked = is24hClock,
                            onCheckedChange = {
                                is24hClock = it
                                prefs.is24HourClock = it
                            }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "HUD Widgets are arranged ergonomically for one-handed cyber access: Top Clock HUD, Center Telemetry & Radar, and Bottom Dock.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodySmall,
                            color = currentTheme.textSecondary
                        )
                    }
                }

                // C. GESTURES
                2 -> {
                    com.example.gestures.GestureSettingsSection(
                        prefs = prefs,
                        gestureManager = gestureManager
                    )
                }

                // D. MYRA AI SETTINGS
                3 -> {
                    SettingsSectionCard(title = "MYRA CYBER AI ASSISTANT") {
                        SettingsToggleRow(
                            label = "Enable MYRA AI",
                            description = "Activate voice companion and phone controls",
                            checked = myraEnabled,
                            onCheckedChange = {
                                myraEnabled = it
                                prefs.isMyraEnabled = it
                            }
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        SettingsToggleRow(
                            label = "Voice Feedback & TTS",
                            description = "MYRA speaks responses aloud using speech synthesis",
                            checked = voiceFeedback,
                            onCheckedChange = {
                                voiceFeedback = it
                                prefs.isVoiceFeedbackEnabled = it
                            }
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "SPEECH RATE: ${"%.1f".format(speechRate)}x",
                            color = currentTheme.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Slider(
                            value = speechRate,
                            onValueChange = {
                                speechRate = it
                                prefs.speechSpeed = it
                            },
                            valueRange = 0.8f..1.5f,
                            colors = SliderDefaults.colors(
                                thumbColor = currentTheme.primaryNeon,
                                activeTrackColor = currentTheme.primaryNeon
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "GEMINI API KEY CONFIGURATION",
                            color = currentTheme.primaryNeon,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = apiKeyText,
                            onValueChange = {
                                apiKeyText = it
                                testApiStatus = null
                            },
                            modifier = Modifier.fillMaxWidth().testTag("settings_gemini_api_key"),
                            label = { Text("Gemini API Key", color = currentTheme.textSecondary) },
                            singleLine = true,
                            visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showApiKey = !showApiKey }) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = null,
                                        tint = currentTheme.primaryNeon
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = currentTheme.primaryNeon,
                                unfocusedBorderColor = currentTheme.borderNeon.copy(alpha = 0.4f),
                                focusedTextColor = currentTheme.textPrimary,
                                unfocusedTextColor = currentTheme.textPrimary
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        testApiStatus?.let { status ->
                            Text(
                                text = status,
                                color = if (status.contains("verified", ignoreCase = true)) currentTheme.successColor else currentTheme.alertRed,
                                fontSize = 11.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    isTestingApi = true
                                    testApiStatus = null
                                    scope.launch {
                                        val res = GeminiApiClient().testConnection(apiKeyText.trim())
                                        isTestingApi = false
                                        res.onSuccess {
                                            testApiStatus = "Connection verified! Gemini 2.5 Flash active."
                                        }.onFailure { err ->
                                            testApiStatus = "Connection failed: ${err.localizedMessage}"
                                        }
                                    }
                                },
                                enabled = !isTestingApi && apiKeyText.isNotBlank(),
                                modifier = Modifier.weight(1f).height(44.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.primaryNeon)
                            ) {
                                if (isTestingApi) {
                                    CircularProgressIndicator(color = currentTheme.primaryNeon, modifier = Modifier.size(16.dp))
                                } else {
                                    Text("TEST KEY", color = currentTheme.primaryNeon, fontSize = 11.sp)
                                }
                            }

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    prefs.geminiApiKey = apiKeyText.trim()
                                    Toast.makeText(context, "API Key saved securely", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.weight(1f).height(44.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primaryNeon, contentColor = Color.Black)
                            ) {
                                Text("SAVE KEY", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        OutlinedButton(
                            onClick = {
                                myraEngine.clearHistory()
                                Toast.makeText(context, "Conversation memory reset", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth().height(42.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.borderNeon.copy(alpha = 0.5f))
                        ) {
                            Text("CLEAR CONVERSATION HISTORY", color = currentTheme.textSecondary, fontSize = 11.sp)
                        }
                    }
                }

                // E. SECURITY DASHBOARD
                4 -> {
                    val sec = telemetry.getSecurityTelemetry()
                    val mem = telemetry.getMemoryTelemetry()
                    val stor = telemetry.getStorageTelemetry()
                    val net = telemetry.getNetworkTelemetry()
                    val bat = telemetry.batteryState.value

                    SettingsSectionCard(title = "DEVICE & SYSTEM HARDWARE TELEMETRY") {
                        SecurityDataRow("DEVICE MODEL", sec.deviceModel)
                        SecurityDataRow("ANDROID VERSION", sec.androidVersion)
                        SecurityDataRow("SECURITY PATCH", sec.securityPatch)
                        SecurityDataRow("KERNEL", sec.kernelInfo)
                        SecurityDataRow("SELINUX STATUS", sec.selinuxMode)
                        SecurityDataRow("CPU ARCHITECTURE", "${sec.cpuAbi} (${sec.cpuCores} CORES)")
                    }

                    SettingsSectionCard(title = "RESOURCE ALLOCATION & NETWORK") {
                        SecurityDataRow("RAM USAGE", "${mem.usedGb} GB / ${mem.totalGb} GB (${mem.usagePercent}%)")
                        SecurityDataRow("INTERNAL STORAGE", "${stor.usedGb} GB / ${stor.totalGb} GB (${stor.usagePercent}%)")
                        SecurityDataRow("BATTERY", "${bat.level}% | ${bat.health} | ${bat.voltageMv} mV")
                        SecurityDataRow("NETWORK TYPE", net.type)
                        SecurityDataRow("WI-FI SSID", net.ssid)
                        SecurityDataRow("LOCAL IP", net.ipAddress)
                        SecurityDataRow("LINK SPEED", "${net.linkSpeedMbps} Mbps")
                    }
                }

                // F. SYSTEM & ADVANCED
                5 -> {
                    SettingsSectionCard(title = "ANDROID SYSTEM INTEGRATION") {
                        Button(
                            onClick = {
                                val intent = Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    // Fallback to home settings
                                    try {
                                        context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                                    } catch (ex: Exception) {
                                        Toast.makeText(context, "Open system settings to select TWH Launcher as Default.", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = currentTheme.primaryNeon, contentColor = Color.Black)
                        ) {
                            Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SET AS DEFAULT LAUNCHER", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = {
                                val intent = Intent(Settings.ACTION_SETTINGS).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                context.startActivity(intent)
                            },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, currentTheme.borderNeon)
                        ) {
                            Icon(Icons.Default.OpenInNew, contentDescription = null, tint = currentTheme.primaryNeon, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ANDROID SYSTEM SETTINGS", color = currentTheme.primaryNeon, fontSize = 11.sp)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                prefs.resetAllSettings()
                                onThemeChanged(CyberThemeType.RED_HACKER)
                                Toast.makeText(context, "Launcher reset to initial cyber defaults", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.fillMaxWidth().height(44.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = currentTheme.alertRed.copy(alpha = 0.2f), contentColor = currentTheme.alertRed)
                        ) {
                            Text("RESET LAUNCHER SETTINGS", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit
) {
    val theme = LocalCyberTheme.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(theme.cardSurface)
            .border(1.dp, theme.borderNeon.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(16.dp)
    ) {
        Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
            color = theme.primaryNeon,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun SettingsToggleRow(
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val theme = LocalCyberTheme.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                color = theme.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
            Text(
                text = description,
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = theme.textSecondary,
                fontSize = 10.sp
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = theme.primaryNeon,
                checkedTrackColor = theme.primaryNeon.copy(alpha = 0.4f),
                uncheckedThumbColor = theme.textSecondary,
                uncheckedTrackColor = theme.cardSurfaceVariant
            )
        )
    }
}

@Composable
private fun SecurityDataRow(label: String, value: String) {
    val theme = LocalCyberTheme.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = theme.textSecondary,
            fontSize = 10.sp
        )
        Text(
            text = value,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            color = theme.textPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}
