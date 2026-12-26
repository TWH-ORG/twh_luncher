package com.example.gestures

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TouchApp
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppItem
import com.example.data.AppRepository
import com.example.data.LauncherPreferences
import com.example.ui.theme.LocalCyberTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GestureSettingsSection(
    prefs: LauncherPreferences,
    gestureManager: GestureManager
) {
    val context = LocalContext.current
    val theme = LocalCyberTheme.current
    val scope = rememberCoroutineScope()

    var configs by remember { mutableStateOf(gestureManager.getAllConfigs()) }
    var selectedGestureForEdit by remember { mutableStateOf<GestureConfig?>(null) }
    var showAppPickerForGesture by remember { mutableStateOf<GestureConfig?>(null) }
    var installedApps by remember { mutableStateOf<List<AppItem>>(emptyList()) }

    fun refreshConfigs() {
        configs = gestureManager.getAllConfigs()
    }

    LaunchedEffect(Unit) {
        scope.launch {
            installedApps = AppRepository.getInstalledApps(context, prefs.getFavoriteApps(), prefs.getHiddenApps())
        }
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "CUSTOMIZABLE GESTURE CONTROLS",
                    style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                    color = theme.primaryNeon,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = "Configure custom swipe, multi-finger, and shape gestures on Home",
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary,
                    fontSize = 10.sp
                )
            }

            OutlinedButton(
                onClick = {
                    gestureManager.resetAllGestures()
                    refreshConfigs()
                },
                shape = RoundedCornerShape(6.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, theme.borderNeon.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp).testTag("reset_gestures_button")
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null, tint = theme.textSecondary, modifier = Modifier.size(12.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("RESET", color = theme.textSecondary, fontSize = 9.sp)
            }
        }

        // List of configurable gestures
        configs.forEach { config ->
            val gesture = config.gesture
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(theme.cardSurfaceVariant)
                    .border(1.dp, theme.borderNeon.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .clickable { selectedGestureForEdit = config }
                    .padding(12.dp)
                    .testTag("gesture_item_${gesture.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(theme.primaryNeon.copy(alpha = 0.15f))
                            .border(1.dp, theme.primaryNeon, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = gesture.glyph,
                            color = theme.primaryNeon,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = gesture.title,
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = gesture.description,
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = theme.textSecondary,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Assigned Action Badge
                val actionLabel = if (config.actionType == GestureActionType.LAUNCH_CUSTOM_APP && config.customAppLabel.isNotBlank()) {
                    "Open ${config.customAppLabel}"
                } else {
                    config.actionType.title
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (config.actionType == GestureActionType.NONE) theme.cardSurface
                            else theme.primaryNeon.copy(alpha = 0.2f)
                        )
                        .border(
                            1.dp,
                            if (config.actionType == GestureActionType.NONE) theme.borderNeon.copy(alpha = 0.2f)
                            else theme.primaryNeon,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = actionLabel,
                        color = if (config.actionType == GestureActionType.NONE) theme.textSecondary else theme.primaryNeon,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Interactive Calibration & Test Pad
        GestureInteractiveTestPad(
            configs = configs,
            onGestureRecognized = { recognizedGesture ->
                // Feedback shown inside test pad
            }
        )
    }

    // Action Picker Dialog
    selectedGestureForEdit?.let { config ->
        Dialog(
            onDismissRequest = { selectedGestureForEdit = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.cardSurface)
                        .border(1.5.dp, theme.borderNeon, RoundedCornerShape(16.dp))
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "ASSIGN ACTION",
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                color = theme.primaryNeon,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = config.gesture.title,
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = theme.textSecondary
                            )
                        }
                        IconButton(onClick = { selectedGestureForEdit = null }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = theme.textSecondary)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    LazyColumn(
                        modifier = Modifier.height(380.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(GestureActionType.values()) { action ->
                            val isSelected = config.actionType == action
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) theme.cardSurfaceVariant else theme.backgroundDark)
                                    .border(
                                        1.dp,
                                        if (isSelected) theme.primaryNeon else theme.borderNeon.copy(alpha = 0.25f),
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        if (action == GestureActionType.LAUNCH_CUSTOM_APP) {
                                            selectedGestureForEdit = null
                                            showAppPickerForGesture = config
                                        } else {
                                            val updated = config.copy(
                                                actionType = action,
                                                customAppPackage = "",
                                                customAppLabel = ""
                                            )
                                            gestureManager.saveGestureConfig(updated)
                                            refreshConfigs()
                                            selectedGestureForEdit = null
                                        }
                                    }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = action.title,
                                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                        color = if (isSelected) theme.primaryNeon else theme.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = action.description,
                                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                        color = theme.textSecondary,
                                        fontSize = 10.sp
                                    )
                                }

                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = theme.primaryNeon,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Installed App Picker Dialog (when user selects Launch Specific App)
    showAppPickerForGesture?.let { config ->
        Dialog(
            onDismissRequest = { showAppPickerForGesture = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.92f))
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(theme.cardSurface)
                        .border(1.5.dp, theme.borderNeon, RoundedCornerShape(16.dp))
                        .padding(18.dp)
                ) {
                    Text(
                        text = "SELECT APPLICATION",
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        color = theme.primaryNeon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Choose an application to launch with ${config.gesture.title}",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(
                        modifier = Modifier.height(360.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(installedApps) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(theme.backgroundDark)
                                    .border(1.dp, theme.borderNeon.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .clickable {
                                        val updated = config.copy(
                                            actionType = GestureActionType.LAUNCH_CUSTOM_APP,
                                            customAppPackage = app.packageName,
                                            customAppLabel = app.label
                                        )
                                        gestureManager.saveGestureConfig(updated)
                                        refreshConfigs()
                                        showAppPickerForGesture = null
                                    }
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = app.label,
                                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                                    color = theme.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.weight(1f))
                                Text(
                                    text = app.packageName,
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    color = theme.textSecondary.copy(alpha = 0.6f),
                                    fontSize = 9.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedButton(
                        onClick = { showAppPickerForGesture = null },
                        modifier = Modifier.fillMaxWidth().height(42.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, theme.borderNeon)
                    ) {
                        Text("CANCEL", color = theme.textSecondary, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun GestureInteractiveTestPad(
    configs: List<GestureConfig>,
    onGestureRecognized: (LauncherGesture) -> Unit
) {
    val theme = LocalCyberTheme.current
    val scope = rememberCoroutineScope()

    var drawnPoints = remember { mutableStateListOf<Offset>() }
    var detectedFeedback by remember { mutableStateOf<String?>(null) }
    var dragStartY by remember { mutableStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF03070E))
            .border(1.2.dp, theme.borderNeon, RoundedCornerShape(12.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        detectedFeedback = "DETECTED: [DOUBLE TAP] -> ${configs.find { it.gesture == LauncherGesture.DOUBLE_TAP }?.actionType?.title ?: "Action"}"
                        onGestureRecognized(LauncherGesture.DOUBLE_TAP)
                        scope.launch {
                            delay(2500)
                            detectedFeedback = null
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragStart = { offset ->
                        dragStartY = offset.y
                        drawnPoints.clear()
                        drawnPoints.add(offset)
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        drawnPoints.add(change.position)
                    },
                    onDragEnd = {
                        // Check if points form circle
                        if (GestureManager.isCircle(drawnPoints)) {
                            val action = configs.find { it.gesture == LauncherGesture.DRAW_CIRCLE }?.actionType?.title ?: "Action"
                            detectedFeedback = "DETECTED: [DRAW CIRCLE] -> $action"
                            onGestureRecognized(LauncherGesture.DRAW_CIRCLE)
                        } else if (drawnPoints.size > 2) {
                            val totalDeltaY = drawnPoints.last().y - dragStartY
                            if (totalDeltaY < -100f) {
                                val action = configs.find { it.gesture == LauncherGesture.SWIPE_UP_ONE_FINGER }?.actionType?.title ?: "Action"
                                detectedFeedback = "DETECTED: [SWIPE UP 1-FINGER] -> $action"
                                onGestureRecognized(LauncherGesture.SWIPE_UP_ONE_FINGER)
                            } else if (totalDeltaY > 100f) {
                                val action = configs.find { it.gesture == LauncherGesture.SWIPE_DOWN_ONE_FINGER }?.actionType?.title ?: "Action"
                                detectedFeedback = "DETECTED: [SWIPE DOWN 1-FINGER] -> $action"
                                onGestureRecognized(LauncherGesture.SWIPE_DOWN_ONE_FINGER)
                            }
                        }
                        scope.launch {
                            delay(1200)
                            drawnPoints.clear()
                        }
                        scope.launch {
                            delay(3000)
                            detectedFeedback = null
                        }
                    }
                )
            }
            .padding(10.dp)
            .testTag("gesture_test_pad")
    ) {
        // Background Matrix Grid inside calibration pad
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (drawnPoints.size > 1) {
                val path = Path().apply {
                    moveTo(drawnPoints.first().x, drawnPoints.first().y)
                    for (i in 1 until drawnPoints.size) {
                        lineTo(drawnPoints[i].x, drawnPoints[i].y)
                    }
                }
                drawPath(
                    path = path,
                    color = theme.primaryNeon,
                    style = Stroke(width = 4f, cap = StrokeCap.Round)
                )
                drawPath(
                    path = path,
                    color = theme.accentGlow.copy(alpha = 0.4f),
                    style = Stroke(width = 10f, cap = StrokeCap.Round)
                )
            }
        }

        // Overlay Instructions / Detection Readout
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "TACTICAL GESTURE CALIBRATION PAD",
                    color = theme.primaryNeon,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "TOUCH SENSOR ONLINE",
                    color = theme.successColor,
                    fontSize = 9.sp
                )
            }

            if (detectedFeedback != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(theme.primaryNeon.copy(alpha = 0.25f))
                        .border(1.dp, theme.primaryNeon, RoundedCornerShape(6.dp))
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = detectedFeedback ?: "",
                        color = theme.primaryNeon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = "Draw a circle (◯), double tap (◉◉), or swipe up/down with your finger to test detection and visual feedback.",
                    color = theme.textSecondary.copy(alpha = 0.7f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Text(
                text = "CLEAR BUFFER AUTOMATIC ON RELEASE",
                color = theme.textSecondary.copy(alpha = 0.5f),
                fontSize = 8.sp
            )
        }
    }
}
