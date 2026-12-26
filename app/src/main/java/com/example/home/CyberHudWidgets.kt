package com.example.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Wifi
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatteryTelemetry
import com.example.data.MemoryTelemetry
import com.example.data.NetworkTelemetry
import com.example.data.StorageTelemetry
import com.example.ui.theme.LocalCyberTheme
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CyberClockWidget(
    is24Hour: Boolean = true,
    modifier: Modifier = Modifier
) {
    val theme = LocalCyberTheme.current
    var currentTime by remember { mutableStateOf("") }
    var currentSeconds by remember { mutableStateOf("") }
    var currentDate by remember { mutableStateOf("") }

    LaunchedEffect(is24Hour) {
        while (true) {
            val now = Date()
            val timeFormat = if (is24Hour) SimpleDateFormat("HH:mm", Locale.getDefault())
                             else SimpleDateFormat("hh:mm", Locale.getDefault())
            val secFormat = SimpleDateFormat("ss", Locale.getDefault())
            val amPmFormat = SimpleDateFormat("a", Locale.getDefault())
            val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())

            val timeStr = timeFormat.format(now)
            val secStr = secFormat.format(now) + if (!is24Hour) " " + amPmFormat.format(now) else ""
            currentTime = timeStr
            currentSeconds = secStr
            currentDate = dateFormat.format(now).uppercase()

            delay(1000)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(theme.cardSurface.copy(alpha = 0.85f))
            .border(1.dp, theme.borderNeon.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            .padding(vertical = 12.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Ticker top status bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(theme.primaryNeon)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TWH SECURE CORE",
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = theme.primaryNeon,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "FIREWALL: ACTIVE",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = theme.successColor
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Time Display
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (currentTime.isNotBlank()) currentTime else "12:00",
                style = androidx.compose.material3.MaterialTheme.typography.displayLarge,
                color = theme.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 50.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = ":$currentSeconds",
                style = androidx.compose.material3.MaterialTheme.typography.headlineMedium,
                color = theme.primaryNeon,
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }

        Text(
            text = currentDate,
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
            color = theme.textSecondary,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun MiniRadarWidget(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val theme = LocalCyberTheme.current

    val infiniteTransition = rememberInfiniteTransition()
    val sweepRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val pingPulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = modifier
            .size(130.dp)
            .clip(CircleShape)
            .background(theme.cardSurface.copy(alpha = 0.9f))
            .border(1.5.dp, theme.borderNeon, CircleShape)
            .clickable { onClick() }
            .testTag("mini_radar_widget"),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.width / 2f

            // Concentric Radar Rings
            drawCircle(theme.borderNeon.copy(alpha = 0.35f), radius = radius * 0.35f, center = center, style = Stroke(1.2f))
            drawCircle(theme.borderNeon.copy(alpha = 0.5f), radius = radius * 0.70f, center = center, style = Stroke(1.2f))
            drawCircle(theme.borderNeon.copy(alpha = 0.8f), radius = radius, center = center, style = Stroke(1.5f))

            // Crosshairs
            drawLine(
                color = theme.borderNeon.copy(alpha = 0.4f),
                start = Offset(center.x, 0f),
                end = Offset(center.x, size.height),
                strokeWidth = 1f
            )
            drawLine(
                color = theme.borderNeon.copy(alpha = 0.4f),
                start = Offset(0f, center.y),
                end = Offset(size.width, center.y),
                strokeWidth = 1f
            )

            // Radar Sweep Wedge
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        theme.radarSweepColor.copy(alpha = 0.45f)
                    ),
                    center = center
                ),
                startAngle = sweepRotation - 50f,
                sweepAngle = 50f,
                useCenter = true
            )

            // Detected Target Blips
            val blipAngleRad1 = Math.toRadians((sweepRotation + 60.0) % 360)
            val blipDist1 = radius * 0.55f
            val b1 = Offset(
                (center.x + blipDist1 * cos(blipAngleRad1)).toFloat(),
                (center.y + blipDist1 * sin(blipAngleRad1)).toFloat()
            )
            drawCircle(theme.primaryNeon.copy(alpha = pingPulse), radius = 3.5f, center = b1)

            val blipAngleRad2 = Math.toRadians(140.0)
            val blipDist2 = radius * 0.78f
            val b2 = Offset(
                (center.x + blipDist2 * cos(blipAngleRad2)).toFloat(),
                (center.y + blipDist2 * sin(blipAngleRad2)).toFloat()
            )
            drawCircle(theme.secondaryNeon.copy(alpha = pingPulse), radius = 3f, center = b2)
        }

        // Center Cyber Core Emblem
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(theme.primaryNeon.copy(alpha = 0.2f))
                .border(1.dp, theme.primaryNeon, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(theme.primaryNeon)
            )
        }
    }
}

@Composable
fun TelemetryRingGauge(
    title: String,
    valueStr: String,
    percent: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val theme = LocalCyberTheme.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(theme.cardSurface.copy(alpha = 0.85f))
            .border(1.dp, theme.borderNeon.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = theme.textSecondary,
            fontSize = 10.sp
        )
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeW = 4.5f
                val diameter = size.minDimension - strokeW
                val arcSize = Size(diameter, diameter)
                val topLeft = Offset(strokeW / 2, strokeW / 2)

                // Track
                drawArc(
                    color = color.copy(alpha = 0.2f),
                    startAngle = 135f,
                    sweepAngle = 270f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(strokeW, cap = StrokeCap.Round)
                )

                // Value Arc
                val sweep = (percent.coerceIn(0, 100) / 100f) * 270f
                drawArc(
                    color = color,
                    startAngle = 135f,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(strokeW, cap = StrokeCap.Round)
                )
            }

            Text(
                text = "$percent%",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = theme.textPrimary,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = valueStr,
            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
            color = theme.textPrimary,
            fontSize = 9.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun CyberSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onMicClick: () -> Unit,
    onTerminalClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = LocalCyberTheme.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(theme.cardSurface.copy(alpha = 0.9f))
            .border(1.dp, theme.borderNeon, RoundedCornerShape(25.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = theme.primaryNeon,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .weight(1f)
                .clickable { /* Tap to search */ }
        ) {
            androidx.compose.foundation.text.BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = theme.textPrimary,
                    fontSize = 14.sp,
                    fontFamily = androidx.compose.material3.MaterialTheme.typography.bodyMedium.fontFamily
                ),
                decorationBox = { innerTextField ->
                    if (query.isEmpty()) {
                        Text(
                            text = "COMMAND / APP SEARCH...",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = theme.textSecondary.copy(alpha = 0.5f),
                            fontSize = 13.sp
                        )
                    }
                    innerTextField()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("home_search_input")
            )
        }

        // Terminal Shortcut
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(theme.cardSurfaceVariant)
                .clickable { onTerminalClick() }
                .testTag("search_terminal_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Terminal,
                contentDescription = "Terminal",
                tint = theme.terminalGreen,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Mic Button
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(theme.primaryNeon.copy(alpha = 0.25f))
                .border(1.dp, theme.primaryNeon, CircleShape)
                .clickable { onMicClick() }
                .testTag("search_mic_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "MYRA Voice",
                tint = theme.primaryNeon,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
