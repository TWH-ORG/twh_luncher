package com.example.radar

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalCyberTheme
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class RadarTarget(
    val id: String,
    val callsign: String,
    val distanceMeters: Int,
    val bearingDegrees: Int,
    val signalDbm: Int,
    val frequencyGhz: Float,
    val status: String
)

@Composable
fun CyberRadarScreen(
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }
    val theme = LocalCyberTheme.current

    var isScanning by remember { mutableStateOf(true) }
    var scanProgress by remember { mutableStateOf(0.75f) }
    var selectedTarget by remember { mutableStateOf<RadarTarget?>(null) }
    val targets = remember {
        mutableStateListOf(
            RadarTarget("T-01", "CYBER_NODE_ALPHA", 140, 45, -58, 2.412f, "TRACKED"),
            RadarTarget("T-02", "QUANTUM_BEACON_X", 320, 130, -72, 5.180f, "STANDBY"),
            RadarTarget("T-03", "TELEMETRY_SAT_RELAY", 680, 220, -84, 5.745f, "ACTIVE"),
            RadarTarget("T-04", "SECURE_GATEWAY_NODE", 1100, 310, -91, 2.462f, "LOCKED")
        )
    }

    LaunchedEffect(isScanning) {
        if (isScanning) {
            while (true) {
                delay(3000)
                scanProgress = (scanProgress + 0.1f)
                if (scanProgress > 1f) scanProgress = 0.2f
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition()
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    val pingPulse by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.backgroundDark)
            .padding(top = 36.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.testTag("radar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = theme.primaryNeon
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "CYBER RADAR HUD",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = theme.primaryNeon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "360° SPATIAL SPECTRUM SCANNER",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary
                    )
                }
            }

            // Demo Radar Mode Badge
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(theme.warningColor.copy(alpha = 0.2f))
                    .border(1.dp, theme.warningColor, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "DEMO RADAR",
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = theme.warningColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Big Animated Radar Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(290.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(theme.cardSurface)
                .border(1.dp, theme.borderNeon.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.minDimension / 2f

                // Distance Rings (100m, 500m, 1km, 5km)
                val steps = listOf(0.25f, 0.50f, 0.75f, 1.0f)
                steps.forEach { fraction ->
                    drawCircle(
                        color = theme.borderNeon.copy(alpha = 0.35f),
                        radius = maxRadius * fraction,
                        center = center,
                        style = Stroke(1.2f)
                    )
                }

                // Crosshairs
                drawLine(
                    color = theme.borderNeon.copy(alpha = 0.4f),
                    start = Offset(center.x, center.y - maxRadius),
                    end = Offset(center.x, center.y + maxRadius),
                    strokeWidth = 1f
                )
                drawLine(
                    color = theme.borderNeon.copy(alpha = 0.4f),
                    start = Offset(center.x - maxRadius, center.y),
                    end = Offset(center.x + maxRadius, center.y),
                    strokeWidth = 1f
                )

                // Diagonal guide lines
                val diagOffset = maxRadius * 0.707f
                drawLine(
                    color = theme.borderNeon.copy(alpha = 0.2f),
                    start = Offset(center.x - diagOffset, center.y - diagOffset),
                    end = Offset(center.x + diagOffset, center.y + diagOffset),
                    strokeWidth = 1f
                )
                drawLine(
                    color = theme.borderNeon.copy(alpha = 0.2f),
                    start = Offset(center.x - diagOffset, center.y + diagOffset),
                    end = Offset(center.x + diagOffset, center.y - diagOffset),
                    strokeWidth = 1f
                )

                // Radar Sweep Cone
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            theme.radarSweepColor.copy(alpha = 0.45f)
                        ),
                        center = center
                    ),
                    startAngle = sweepAngle - 60f,
                    sweepAngle = 60f,
                    useCenter = true
                )

                // Render Targets on Radar
                targets.forEach { target ->
                    val normDist = (target.distanceMeters / 1200f).coerceIn(0.15f, 0.95f)
                    val rad = Math.toRadians(target.bearingDegrees.toDouble())
                    val tx = center.x + (maxRadius * normDist * sin(rad)).toFloat()
                    val ty = center.y - (maxRadius * normDist * cos(rad)).toFloat()

                    val targetColor = if (selectedTarget?.id == target.id) theme.accentGlow else theme.primaryNeon
                    drawCircle(
                        color = targetColor.copy(alpha = pingPulse),
                        radius = 5.5f,
                        center = Offset(tx, ty)
                    )
                    drawCircle(
                        color = targetColor.copy(alpha = 0.3f),
                        radius = 12f * pingPulse,
                        center = Offset(tx, ty),
                        style = Stroke(1f)
                    )
                }
            }

            // Bearing Degrees readout overlay
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("000° NORTH", color = theme.textSecondary, fontSize = 9.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("270° WEST", color = theme.textSecondary, fontSize = 9.sp)
                    Text("090° EAST", color = theme.textSecondary, fontSize = 9.sp)
                }
                Text("180° SOUTH", color = theme.textSecondary, fontSize = 9.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Telemetry Scan Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Sensors,
                    contentDescription = null,
                    tint = theme.primaryNeon,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SPECTRUM: 2.4 - 5.8 GHz",
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = theme.textPrimary
                )
            }
            Text(
                text = "${targets.size} TARGETS IN RANGE",
                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                color = theme.successColor,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        LinearProgressIndicator(
            progress = { scanProgress.coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = theme.primaryNeon,
            trackColor = theme.cardSurfaceVariant
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Target Details / List
        Text(
            text = "DETECTED SIGNALS & TELEMETRY BEACONS",
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
            color = theme.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(targets) { target ->
                val isSel = selectedTarget?.id == target.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSel) theme.cardSurfaceVariant else theme.cardSurface)
                        .border(
                            width = 1.dp,
                            color = if (isSel) theme.primaryNeon else theme.borderNeon.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(10.dp)
                        )
                        .clickable { selectedTarget = target }
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = target.callsign,
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                color = theme.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(theme.primaryNeon.copy(alpha = 0.15f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = target.status,
                                    color = theme.primaryNeon,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "BEARING: ${target.bearingDegrees}° | DIST: ${target.distanceMeters}m | FREQ: ${target.frequencyGhz} GHz",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = theme.textSecondary
                        )
                    }

                    Text(
                        text = "${target.signalDbm} dBm",
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        color = if (target.signalDbm > -65) theme.successColor else theme.warningColor,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Refresh Scan Button
        Button(
            onClick = {
                // Generate a new simulated target in demo mode
                val randBearing = Random.nextInt(0, 360)
                val randDist = Random.nextInt(80, 1400)
                targets.add(
                    RadarTarget(
                        id = "T-0${targets.size + 1}",
                        callsign = "BEACON_${Random.nextInt(100, 999)}",
                        distanceMeters = randDist,
                        bearingDegrees = randBearing,
                        signalDbm = Random.nextInt(-95, -50),
                        frequencyGhz = 2.4f + (Random.nextInt(0, 30) / 10f),
                        status = "DETECTED"
                    )
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("radar_ping_button"),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = theme.primaryNeon,
                contentColor = Color.Black
            )
        ) {
            Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("EXECUTE FULL SPECTRUM PING", fontWeight = FontWeight.Bold)
        }
    }
}
