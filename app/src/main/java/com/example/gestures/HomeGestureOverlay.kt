package com.example.gestures

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerId
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppRepository
import com.example.data.SystemTelemetryHelper
import com.example.ui.theme.LocalCyberTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot

@Composable
fun HomeGestureOverlay(
    gestureManager: GestureManager,
    telemetry: SystemTelemetryHelper,
    onOpenAppDrawer: () -> Unit,
    onOpenTerminal: () -> Unit,
    onOpenRadar: () -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenMyra: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val theme = LocalCyberTheme.current
    val scope = rememberCoroutineScope()

    val drawnPath = remember { mutableStateListOf<Offset>() }
    var activeGestureHud by remember { mutableStateOf<String?>(null) }
    var activeGestureTitle by remember { mutableStateOf<String?>(null) }

    var lastTapTime by remember { mutableLongStateOf(0L) }
    var lastTapPos by remember { mutableStateOf(Offset.Zero) }

    fun executeGesture(gesture: LauncherGesture) {
        val config = gestureManager.getGestureConfig(gesture)
        if (config.actionType == GestureActionType.NONE) return

        val actionDesc = if (config.actionType == GestureActionType.LAUNCH_CUSTOM_APP && config.customAppLabel.isNotBlank()) {
            "LAUNCHING ${config.customAppLabel.uppercase()}"
        } else {
            config.actionType.title.uppercase()
        }

        activeGestureTitle = gesture.title.uppercase()
        activeGestureHud = actionDesc

        scope.launch {
            delay(2400)
            activeGestureHud = null
            activeGestureTitle = null
        }

        // Execute action
        when (config.actionType) {
            GestureActionType.OPEN_MYRA -> onOpenMyra()
            GestureActionType.OPEN_APP_DRAWER -> onOpenAppDrawer()
            GestureActionType.OPEN_TERMINAL -> onOpenTerminal()
            GestureActionType.OPEN_RADAR -> onOpenRadar()
            GestureActionType.OPEN_WIFI_SCANNER -> onOpenWifi()
            GestureActionType.OPEN_BT_SCANNER -> onOpenBluetooth()
            GestureActionType.OPEN_SETTINGS -> onOpenSettings()
            GestureActionType.TOGGLE_FLASHLIGHT -> telemetry.toggleFlashlight()
            GestureActionType.OPEN_QUICK_SETTINGS -> gestureManager.expandNotificationShade()
            GestureActionType.LAUNCH_CUSTOM_APP -> {
                if (config.customAppPackage.isNotBlank()) {
                    AppRepository.launchApp(context, config.customAppPackage)
                }
            }
            GestureActionType.NONE -> {}
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event: PointerEvent = awaitPointerEvent()
                        val pointers = event.changes
                        val pressedPointers = pointers.filter { it.pressed }

                        if (pressedPointers.isEmpty()) {
                            // Touch released: Evaluate gesture
                            if (drawnPath.size > 2) {
                                val first = drawnPath.first()
                                val last = drawnPath.last()
                                val deltaY = last.y - first.y
                                val deltaX = last.x - first.x
                                val dist = hypot(deltaX, deltaY)

                                if (GestureManager.isCircle(drawnPath)) {
                                    executeGesture(LauncherGesture.DRAW_CIRCLE)
                                } else if (dist > 140f && abs(deltaY) > abs(deltaX) * 1.3f) {
                                    if (deltaY < 0) {
                                        executeGesture(LauncherGesture.SWIPE_UP_ONE_FINGER)
                                    } else {
                                        executeGesture(LauncherGesture.SWIPE_DOWN_ONE_FINGER)
                                    }
                                } else if (dist < 20f && drawnPath.size < 6) {
                                    // Potential single or double tap
                                    val now = System.currentTimeMillis()
                                    if (now - lastTapTime < 350L && hypot(last.x - lastTapPos.x, last.y - lastTapPos.y) < 50f) {
                                        executeGesture(LauncherGesture.DOUBLE_TAP)
                                        lastTapTime = 0L
                                    } else {
                                        lastTapTime = now
                                        lastTapPos = last
                                    }
                                }
                            }

                            scope.launch {
                                delay(200)
                                drawnPath.clear()
                            }
                        } else if (pressedPointers.size == 1) {
                            // Single finger tracking
                            val pt = pressedPointers[0].position
                            drawnPath.add(pt)
                        } else if (pressedPointers.size == 2) {
                            // Two-finger multi-touch tracking
                            val p0 = pressedPointers[0]
                            val p1 = pressedPointers[1]
                            val distCurrent = hypot(p0.position.x - p1.position.x, p0.position.y - p1.position.y)
                            val prev0 = p0.previousPosition
                            val prev1 = p1.previousPosition
                            val distPrev = hypot(prev0.x - prev1.x, prev0.y - prev1.y)

                            // Check Pinch In
                            if (distPrev > 0f && distPrev - distCurrent > 90f) {
                                executeGesture(LauncherGesture.PINCH_IN)
                                drawnPath.clear()
                            } else {
                                val dY0 = p0.position.y - prev0.y
                                val dY1 = p1.position.y - prev1.y
                                if (dY0 < -35f && dY1 < -35f) {
                                    executeGesture(LauncherGesture.SWIPE_UP_TWO_FINGERS)
                                    drawnPath.clear()
                                } else if (dY0 > 35f && dY1 > 35f) {
                                    executeGesture(LauncherGesture.SWIPE_DOWN_TWO_FINGERS)
                                    drawnPath.clear()
                                }
                            }
                        }
                    }
                }
            }
    ) {
        // Neon gesture tracer line on canvas
        if (drawnPath.size > 1) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val path = Path().apply {
                    moveTo(drawnPath.first().x, drawnPath.first().y)
                    for (i in 1 until drawnPath.size) {
                        lineTo(drawnPath[i].x, drawnPath[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = theme.accentGlow.copy(alpha = 0.35f),
                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                )
                drawPath(
                    path = path,
                    color = theme.primaryNeon,
                    style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                )
            }
        }

        // Holographic Tactical Gesture Recognition Banner
        AnimatedVisibility(
            visible = activeGestureHud != null,
            enter = fadeIn() + slideInVertically { -it },
            exit = fadeOut() + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 16.dp, start = 20.dp, end = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                theme.cardSurfaceVariant,
                                theme.cardSurface,
                                theme.cardSurfaceVariant
                            )
                        )
                    )
                    .border(1.5.dp, theme.primaryNeon, RoundedCornerShape(12.dp))
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(theme.primaryNeon.copy(alpha = 0.2f))
                            .border(1.dp, theme.primaryNeon, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = null,
                            tint = theme.primaryNeon,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "GESTURE: ${activeGestureTitle ?: "RECOGNIZED"}",
                            color = theme.primaryNeon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = activeGestureHud ?: "",
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}
