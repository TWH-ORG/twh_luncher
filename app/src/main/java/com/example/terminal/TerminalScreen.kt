package com.example.terminal

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LauncherPreferences
import com.example.data.SystemTelemetryHelper
import com.example.myra.MyraEngine
import com.example.ui.theme.CyberThemeType
import com.example.ui.theme.LocalCyberTheme
import com.example.ui.theme.ShareTechMonoFontFamily
import kotlinx.coroutines.launch
import java.security.MessageDigest

data class TerminalLine(
    val text: String,
    val colorType: TerminalColorType = TerminalColorType.GREEN
)

enum class TerminalColorType {
    GREEN, RED, BLUE, WHITE, YELLOW
}

@Composable
fun TerminalScreen(
    prefs: LauncherPreferences,
    telemetry: SystemTelemetryHelper,
    myraEngine: MyraEngine,
    onNavigateBack: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenRadar: () -> Unit
) {
    BackHandler { onNavigateBack() }
    val context = LocalContext.current
    val theme = LocalCyberTheme.current
    val scope = rememberCoroutineScope()

    val termuxPackage = "com.termux"
    val isTermuxInstalled = remember {
        try {
            context.packageManager.getPackageInfo(termuxPackage, 0)
            true
        } catch (e: Exception) {
            false
        }
    }

    val terminalLines = remember {
        mutableStateListOf(
            TerminalLine("=== TWH CYBER TERMINAL v3.8 ===", TerminalColorType.BLUE),
            TerminalLine("BRAND: TWH ORG (The World Hackers Organisation)", TerminalColorType.WHITE),
            TerminalLine("SYSTEM STATUS: ONLINE | FIREWALL: ENFORCING", TerminalColorType.GREEN),
            TerminalLine("Type 'help' for command list. Full Linux shell powered via Termux.", TerminalColorType.YELLOW)
        )
    }

    var commandInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(terminalLines.size) {
        if (terminalLines.isNotEmpty()) {
            listState.animateScrollToItem(terminalLines.size - 1)
        }
    }

    val infiniteTransition = rememberInfiniteTransition()
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    fun executeCommand(rawCmd: String) {
        val cmd = rawCmd.trim()
        if (cmd.isEmpty()) return

        terminalLines.add(TerminalLine("twh@cyber-core:~# $cmd", TerminalColorType.WHITE))

        val parts = cmd.split(" ")
        val root = parts[0].lowercase()

        when (root) {
            "help" -> {
                terminalLines.add(TerminalLine("--- TWH BUILT-IN COMMANDS ---", TerminalColorType.BLUE))
                terminalLines.add(TerminalLine("help             - Show this help manual", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("sysinfo          - Display device & hardware telemetry", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("theme <name>     - Set theme: red, blue, green, purple, gold", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("hash <text>      - Compute SHA-256 and MD5 hash of text", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("scan-wifi        - Launch Wi-Fi scanner interface", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("scan-bt          - Launch Bluetooth discovery console", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("radar            - Open Cyber Radar screen", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("myra <query>     - Query MYRA Cyber AI assistant", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("torch            - Toggle device flashlight", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("termux           - Launch official Termux Linux session", TerminalColorType.YELLOW))
                terminalLines.add(TerminalLine("clear            - Wipe terminal buffer", TerminalColorType.GREEN))
            }

            "clear" -> {
                terminalLines.clear()
            }

            "sysinfo" -> {
                val mem = telemetry.getMemoryTelemetry()
                val stor = telemetry.getStorageTelemetry()
                val bat = telemetry.batteryState.value
                val sec = telemetry.getSecurityTelemetry()
                val net = telemetry.getNetworkTelemetry()

                terminalLines.add(TerminalLine("DEVICE: ${sec.deviceModel}", TerminalColorType.BLUE))
                terminalLines.add(TerminalLine("OS: ${sec.androidVersion} | KERNEL: ${sec.kernelInfo}", TerminalColorType.WHITE))
                terminalLines.add(TerminalLine("SELINUX: ${sec.selinuxMode} | CPU CORES: ${sec.cpuCores}", TerminalColorType.WHITE))
                terminalLines.add(TerminalLine("RAM: ${mem.usedGb}GB / ${mem.totalGb}GB (${mem.usagePercent}%)", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("STORAGE: ${stor.usedGb}GB / ${stor.totalGb}GB (${stor.usagePercent}%)", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("BATTERY: ${bat.level}% (${bat.health}, ${bat.voltageMv}mV)", TerminalColorType.GREEN))
                terminalLines.add(TerminalLine("NET: ${net.type} | SSID: ${net.ssid} | IP: ${net.ipAddress}", TerminalColorType.GREEN))
            }

            "theme" -> {
                if (parts.size > 1) {
                    val target = parts[1].lowercase()
                    val newTheme = when {
                        target.contains("red") -> CyberThemeType.RED_HACKER
                        target.contains("blue") -> CyberThemeType.BLUE_CYBER
                        target.contains("green") || target.contains("matrix") -> CyberThemeType.GREEN_MATRIX
                        target.contains("purple") -> CyberThemeType.PURPLE_QUANTUM
                        target.contains("gold") -> CyberThemeType.GOLD_PREMIUM
                        else -> null
                    }
                    if (newTheme != null) {
                        prefs.themeType = newTheme
                        terminalLines.add(TerminalLine("Theme successfully applied: ${newTheme.displayName}", TerminalColorType.GREEN))
                    } else {
                        terminalLines.add(TerminalLine("Unknown theme. Use: red, blue, green, purple, gold", TerminalColorType.RED))
                    }
                } else {
                    terminalLines.add(TerminalLine("Current theme: ${prefs.themeType.displayName}", TerminalColorType.WHITE))
                }
            }

            "hash" -> {
                if (parts.size > 1) {
                    val input = cmd.substringAfter("hash").trim()
                    val sha256 = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
                        .joinToString("") { "%02x".format(it) }
                    val md5 = MessageDigest.getInstance("MD5").digest(input.toByteArray())
                        .joinToString("") { "%02x".format(it) }
                    terminalLines.add(TerminalLine("SHA-256: $sha256", TerminalColorType.GREEN))
                    terminalLines.add(TerminalLine("MD5:     $md5", TerminalColorType.BLUE))
                } else {
                    terminalLines.add(TerminalLine("Usage: hash <string_to_hash>", TerminalColorType.RED))
                }
            }

            "torch" -> {
                val state = telemetry.toggleFlashlight()
                terminalLines.add(TerminalLine("Flashlight state toggled: ${if (state) "ON" else "OFF"}", TerminalColorType.GREEN))
            }

            "scan-wifi" -> {
                terminalLines.add(TerminalLine("Opening Wi-Fi scanner module...", TerminalColorType.BLUE))
                onOpenWifi()
            }

            "scan-bt" -> {
                terminalLines.add(TerminalLine("Opening Bluetooth discovery module...", TerminalColorType.BLUE))
                onOpenBluetooth()
            }

            "radar" -> {
                terminalLines.add(TerminalLine("Launching Cyber Radar HUD...", TerminalColorType.BLUE))
                onOpenRadar()
            }

            "myra" -> {
                val q = cmd.substringAfter("myra").trim()
                if (q.isNotEmpty()) {
                    terminalLines.add(TerminalLine("Dispatching query to MYRA AI Core: '$q'...", TerminalColorType.YELLOW))
                    myraEngine.processInput(q)
                } else {
                    terminalLines.add(TerminalLine("Usage: myra <your question or command>", TerminalColorType.RED))
                }
            }

            "termux" -> {
                if (isTermuxInstalled) {
                    val intent = context.packageManager.getLaunchIntentForPackage(termuxPackage)
                    if (intent != null) {
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(intent)
                        terminalLines.add(TerminalLine("Launching native Termux Linux session...", TerminalColorType.GREEN))
                    }
                } else {
                    terminalLines.add(TerminalLine("Termux is not installed. Tap 'INSTALL TERMUX' button above.", TerminalColorType.RED))
                }
            }

            else -> {
                terminalLines.add(TerminalLine("command not found: $cmd. Type 'help' for available commands.", TerminalColorType.RED))
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF040608))
    ) {
        com.example.ui.components.TwhBrandWatermark(
            modifier = Modifier.align(Alignment.BottomCenter),
            heightDp = 120,
            alpha = 0.50f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 36.dp, start = 14.dp, end = 14.dp, bottom = 14.dp)
        ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("terminal_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = theme.terminalGreen
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "TWH CYBER TERMINAL",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = theme.terminalGreen,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ROOT SHELL ACCESS & TERMUX INTEGRATION",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary
                    )
                }
            }

            Row {
                IconButton(onClick = {
                    val textAll = terminalLines.joinToString("\n") { it.text }
                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                    cb?.setPrimaryClip(ClipData.newPlainText("TWH Terminal Log", textAll))
                    Toast.makeText(context, "Terminal log copied", Toast.LENGTH_SHORT).show()
                }) {
                    Icon(Icons.Default.ContentCopy, contentDescription = "Copy Log", tint = theme.textSecondary)
                }
                IconButton(onClick = { terminalLines.clear() }) {
                    Icon(Icons.Default.Delete, contentDescription = "Clear", tint = theme.textSecondary)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Termux Real Integration Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(theme.cardSurface)
                .border(1.dp, if (isTermuxInstalled) theme.successColor.copy(alpha = 0.5f) else theme.warningColor.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isTermuxInstalled) "TERMUX INTEGRATION: ACTIVE" else "TERMUX: NOT DETECTED",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = if (isTermuxInstalled) theme.successColor else theme.warningColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = if (isTermuxInstalled) "Native Linux CLI environment installed and available."
                           else "Install Termux from F-Droid/GitHub for full bash and Linux tools.",
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary,
                    fontSize = 10.sp
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isTermuxInstalled) {
                Button(
                    onClick = {
                        val launchIntent = context.packageManager.getLaunchIntentForPackage(termuxPackage)
                        if (launchIntent != null) {
                            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(launchIntent)
                        }
                    },
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = theme.terminalGreen,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier.testTag("launch_termux_button")
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("LAUNCH TERMUX", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            } else {
                OutlinedButton(
                    onClick = {
                        // Open official Termux on F-Droid / GitHub
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://f-droid.org/packages/com.termux/")).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    },
                    shape = RoundedCornerShape(6.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, theme.warningColor),
                    modifier = Modifier.testTag("install_termux_button")
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null, tint = theme.warningColor, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("INSTALL TERMUX", color = theme.warningColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Autocompletion Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val chips = listOf("help", "sysinfo", "scan-wifi", "scan-bt", "radar", "torch", "theme red", "hash test", "clear", "termux")
            chips.forEach { chip ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF10171E))
                        .border(1.dp, theme.terminalGreen.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                        .clickable { executeCommand(chip) }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(chip, color = theme.terminalGreen, fontSize = 11.sp, fontFamily = ShareTechMonoFontFamily)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Terminal Console Buffer
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black)
                .border(1.5.dp, theme.terminalGreen.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(12.dp)
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(terminalLines) { line ->
                    val color = when (line.colorType) {
                        TerminalColorType.GREEN -> theme.terminalGreen
                        TerminalColorType.RED -> Color(0xFFFF3366)
                        TerminalColorType.BLUE -> Color(0xFF00E5FF)
                        TerminalColorType.WHITE -> Color(0xFFEEEEEE)
                        TerminalColorType.YELLOW -> Color(0xFFFFD600)
                    }
                    Text(
                        text = line.text,
                        color = color,
                        fontSize = 12.sp,
                        fontFamily = ShareTechMonoFontFamily,
                        lineHeight = 16.sp
                    )
                }

                // Interactive Command Prompt Line
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "twh@cyber-core:~# ",
                            color = theme.primaryNeon,
                            fontSize = 12.sp,
                            fontFamily = ShareTechMonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                        BasicTextField(
                            value = commandInput,
                            onValueChange = { commandInput = it },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("terminal_input_field"),
                            textStyle = TextStyle(
                                color = theme.terminalGreen,
                                fontSize = 12.sp,
                                fontFamily = ShareTechMonoFontFamily
                            ),
                            cursorBrush = SolidColor(theme.terminalGreen),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = {
                                executeCommand(commandInput)
                                commandInput = ""
                            }),
                            decorationBox = { innerTextField ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    innerTextField()
                                    // Blinking cursor
                                    Box(
                                        modifier = Modifier
                                            .width(6.dp)
                                            .height(14.dp)
                                            .background(theme.terminalGreen.copy(alpha = cursorAlpha))
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
    }
}
