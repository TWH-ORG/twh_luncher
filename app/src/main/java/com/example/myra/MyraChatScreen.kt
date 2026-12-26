package com.example.myra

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.LocalCyberTheme

@Composable
fun MyraChatDialog(
    myraEngine: MyraEngine,
    onDismiss: () -> Unit
) {
    val cyberTheme = LocalCyberTheme.current
    val messages by myraEngine.messages.collectAsState()
    val isListening by myraEngine.isListening.collectAsState()
    val isSpeaking by myraEngine.isSpeaking.collectAsState()
    val isLoadingAi by myraEngine.isLoadingAi.collectAsState()
    val amplitudes by myraEngine.audioAmplitudes.collectAsState()

    var inputQuery by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Dialog(
        onDismissRequest = {
            myraEngine.stopSpeaking()
            myraEngine.stopVoiceRecognition()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                cyberTheme.cardSurfaceVariant,
                                cyberTheme.backgroundDark
                            )
                        )
                    )
                    .border(1.5.dp, cyberTheme.borderNeon, RoundedCornerShape(18.dp))
                    .padding(16.dp)
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(cyberTheme.primaryNeon.copy(alpha = 0.2f))
                                .border(1.dp, cyberTheme.primaryNeon, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = null,
                                tint = cyberTheme.primaryNeon,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "MYRA AI COMPANION",
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                color = cyberTheme.primaryNeon,
                                fontWeight = FontWeight.Bold
                            )
                            val statusText = when {
                                isListening -> "● LISTENING..."
                                isLoadingAi -> "● NEURAL PROCESSING..."
                                isSpeaking -> "● TRANSMITTING AUDIO..."
                                else -> "● SECURE LINK ACTIVE"
                            }
                            Text(
                                text = statusText,
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = if (isListening || isLoadingAi) cyberTheme.warningColor else cyberTheme.successColor
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            myraEngine.stopSpeaking()
                            myraEngine.stopVoiceRecognition()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("close_myra_dialog")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = cyberTheme.textSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Voice Visualizer HUD Waveform
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(cyberTheme.cardSurface)
                        .border(1.dp, cyberTheme.borderNeon.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        amplitudes.forEach { amp ->
                            val h = (amp * 48).coerceIn(4f, 48f).dp
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(h)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                cyberTheme.primaryNeon,
                                                cyberTheme.accentGlow
                                            )
                                        )
                                    )
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Quick Command Suggestions Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chips = listOf(
                        "Change theme to Red",
                        "Change theme to Blue",
                        "Change theme to Matrix",
                        "Open Terminal",
                        "Open Radar",
                        "Open Wi-Fi",
                        "Open Bluetooth",
                        "Battery Status",
                        "Toggle Flashlight"
                    )
                    chips.forEach { chipText ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(cyberTheme.cardSurface)
                                .border(1.dp, cyberTheme.borderNeon.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .clickable { myraEngine.processInput(chipText) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = chipText,
                                style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                color = cyberTheme.textPrimary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Chat Messages List with TWH ORG Watermark
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    com.example.ui.components.TwhBrandWatermark(
                        modifier = Modifier.align(Alignment.BottomCenter),
                        heightDp = 100,
                        alpha = 0.40f
                    )

                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                    items(messages, key = { it.id }) { msg ->
                        val isUser = msg.sender == "USER"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.85f)
                                    .clip(
                                        RoundedCornerShape(
                                            topStart = 12.dp,
                                            topEnd = 12.dp,
                                            bottomStart = if (isUser) 12.dp else 2.dp,
                                            bottomEnd = if (isUser) 2.dp else 12.dp
                                        )
                                    )
                                    .background(
                                        if (isUser) cyberTheme.primaryNeon.copy(alpha = 0.2f)
                                        else cyberTheme.cardSurface
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (isUser) cyberTheme.primaryNeon else cyberTheme.borderNeon.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = if (isUser) "OPERATOR" else "MYRA AI",
                                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                            color = if (isUser) cyberTheme.primaryNeon else cyberTheme.accentGlow,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (!isUser) {
                                            Icon(
                                                imageVector = Icons.Default.VolumeUp,
                                                contentDescription = "Read Aloud",
                                                tint = cyberTheme.textSecondary,
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clickable { myraEngine.speak(msg.text) }
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = msg.text,
                                        style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                                        color = cyberTheme.textPrimary
                                    )
                                }
                            }
                        }
                    }

                    if (isLoadingAi) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = cyberTheme.primaryNeon,
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "MYRA neural core generating response...",
                                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                                    color = cyberTheme.textSecondary
                                )
                        }
                    }
                }
            }

                Spacer(modifier = Modifier.height(10.dp))

                // Bottom Input & Voice Trigger
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pulsing Microphone Button
                    val infiniteTransition = rememberInfiniteTransition()
                    val pulseScale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = if (isListening) 1.25f else 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(600),
                            repeatMode = RepeatMode.Reverse
                        )
                    )

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(
                                if (isListening) cyberTheme.alertRed else cyberTheme.primaryNeon
                            )
                            .clickable {
                                if (isListening) {
                                    myraEngine.stopVoiceRecognition()
                                } else {
                                    myraEngine.startVoiceRecognition {
                                        // Error handled in engine state
                                    }
                                }
                            }
                            .testTag("myra_mic_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isListening) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "Voice Input",
                            tint = Color.Black
                        )
                    }

                    // Text Field
                    OutlinedTextField(
                        value = inputQuery,
                        onValueChange = { inputQuery = it },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("myra_text_input"),
                        placeholder = {
                            Text(
                                "Ask MYRA or command...",
                                color = cyberTheme.textSecondary.copy(alpha = 0.6f),
                                fontSize = 13.sp
                            )
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = cyberTheme.primaryNeon,
                            unfocusedBorderColor = cyberTheme.borderNeon.copy(alpha = 0.5f),
                            focusedTextColor = cyberTheme.textPrimary,
                            unfocusedTextColor = cyberTheme.textPrimary
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            if (inputQuery.isNotBlank()) {
                                myraEngine.processInput(inputQuery)
                                inputQuery = ""
                            }
                        })
                    )

                    // Send Button
                    IconButton(
                        onClick = {
                            if (inputQuery.isNotBlank()) {
                                myraEngine.processInput(inputQuery)
                                inputQuery = ""
                            }
                        },
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(cyberTheme.cardSurface)
                            .border(1.dp, cyberTheme.borderNeon, CircleShape)
                            .testTag("myra_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send",
                            tint = cyberTheme.primaryNeon,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
}
