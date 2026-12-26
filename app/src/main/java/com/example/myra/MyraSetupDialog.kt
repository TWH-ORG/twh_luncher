package com.example.myra

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.LauncherPreferences
import com.example.ui.theme.LocalCyberTheme
import kotlinx.coroutines.launch

@Composable
fun MyraWelcomeAndSetupDialog(
    prefs: LauncherPreferences,
    onDismiss: () -> Unit
) {
    var stage by remember { mutableStateOf(1) } // 1: Welcome Intro, 2: Key Configuration
    var apiKeyInput by remember { mutableStateOf(prefs.geminiApiKey) }
    var showKey by remember { mutableStateOf(false) }
    var testStatus by remember { mutableStateOf<String?>(null) }
    var isTesting by remember { mutableStateOf(false) }
    var isSuccess by remember { mutableStateOf(false) }

    val cyberTheme = LocalCyberTheme.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val client = remember { GeminiApiClient() }

    Dialog(
        onDismissRequest = {
            prefs.isFirstRunDone = true
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.92f))
                .padding(20.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                cyberTheme.cardSurfaceVariant,
                                cyberTheme.backgroundDark
                            )
                        )
                    )
                    .border(
                        width = 1.5.dp,
                        color = cyberTheme.borderNeon,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Badge
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .background(cyberTheme.primaryNeon.copy(alpha = 0.15f))
                            .border(1.5.dp, cyberTheme.primaryNeon, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Memory,
                            contentDescription = "MYRA AI Core",
                            tint = cyberTheme.primaryNeon,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "WELCOME TO TWH LAUNCHER",
                        style = androidx.compose.material3.MaterialTheme.typography.headlineLarge,
                        color = cyberTheme.primaryNeon,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "Meet MYRA – Your Personal AI Assistant",
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        color = cyberTheme.textSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    if (stage == 1) {
                        // Intro Stage
                        Text(
                            text = "MYRA can help you control supported phone functions, launch applications, manage launcher settings and answer your questions using voice commands.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyLarge,
                            color = cyberTheme.textPrimary,
                            textAlign = TextAlign.Center,
                            lineHeight = 22.sp
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Cyber features bullet points
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(cyberTheme.cardSurface)
                                .border(1.dp, cyberTheme.borderNeon.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CyberBulletItem("Natural voice & conversational chat in Hindi/English/Hinglish")
                            CyberBulletItem("Voice controls: open apps, adjust themes, toggle flashlight")
                            CyberBulletItem("Real hardware diagnostics & cyber security telemetry")
                            CyberBulletItem("Zero hardcoded secrets – powered securely by your Gemini key")
                        }

                        Spacer(modifier = Modifier.height(28.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    prefs.isFirstRunDone = true
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("setup_cancel_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, cyberTheme.textSecondary)
                            ) {
                                Text(
                                    text = "CANCEL",
                                    color = cyberTheme.textSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Button(
                                onClick = {
                                    stage = 2
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("setup_accept_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cyberTheme.primaryNeon,
                                    contentColor = Color.Black
                                )
                            ) {
                                Text(
                                    text = "ACCEPT & SETUP",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Text(
                            text = "You can always configure MYRA later in Settings.",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = cyberTheme.textSecondary.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    } else {
                        // Configuration Stage
                        Text(
                            text = "Configure your Gemini API key below. You can obtain a free key from Google AI Studio. Your key is stored locally on this device.",
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = cyberTheme.textSecondary,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = apiKeyInput,
                            onValueChange = {
                                apiKeyInput = it
                                testStatus = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("api_key_input"),
                            label = { Text("Gemini API Key", color = cyberTheme.textSecondary) },
                            singleLine = true,
                            visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showKey = !showKey }) {
                                    Icon(
                                        imageVector = if (showKey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                        contentDescription = "Toggle Key Visibility",
                                        tint = cyberTheme.primaryNeon
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = cyberTheme.primaryNeon,
                                unfocusedBorderColor = cyberTheme.borderNeon.copy(alpha = 0.5f),
                                focusedTextColor = cyberTheme.textPrimary,
                                unfocusedTextColor = cyberTheme.textPrimary
                            ),
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Test Status result
                        testStatus?.let { msg ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSuccess) cyberTheme.successColor.copy(alpha = 0.15f)
                                        else cyberTheme.alertRed.copy(alpha = 0.15f)
                                    )
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isSuccess) Icons.Default.CheckCircle else Icons.Default.Warning,
                                    contentDescription = null,
                                    tint = if (isSuccess) cyberTheme.successColor else cyberTheme.alertRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = msg,
                                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                                    color = if (isSuccess) cyberTheme.successColor else cyberTheme.alertRed
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        // Action Buttons: Test Connection & Save
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    isTesting = true
                                    testStatus = null
                                    scope.launch {
                                        val result = client.testConnection(apiKeyInput.trim())
                                        isTesting = false
                                        result.onSuccess {
                                            isSuccess = true
                                            testStatus = "Connection verified! MYRA AI is ready."
                                        }.onFailure { err ->
                                            isSuccess = false
                                            testStatus = "Test failed: ${err.localizedMessage ?: "Invalid key"}"
                                        }
                                    }
                                },
                                enabled = !isTesting && apiKeyInput.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("test_connection_button"),
                                shape = RoundedCornerShape(10.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, cyberTheme.primaryNeon)
                            ) {
                                if (isTesting) {
                                    CircularProgressIndicator(
                                        color = cyberTheme.primaryNeon,
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(
                                        text = "TEST CONNECTION",
                                        color = cyberTheme.primaryNeon,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Button(
                                onClick = {
                                    focusManager.clearFocus()
                                    prefs.geminiApiKey = apiKeyInput.trim()
                                    prefs.isFirstRunDone = true
                                    prefs.isMyraEnabled = true
                                    onDismiss()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("save_api_key_button"),
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cyberTheme.primaryNeon,
                                    contentColor = Color.Black
                                )
                            ) {
                                Text(
                                    text = "SAVE & FINISH",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedButton(
                            onClick = {
                                prefs.isFirstRunDone = true
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("skip_for_now_button"),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, cyberTheme.cardSurfaceVariant)
                        ) {
                            Text(
                                text = "SKIP FOR NOW (USE LAUNCHER OFFLINE)",
                                color = cyberTheme.textSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CyberBulletItem(text: String) {
    val cyberTheme = LocalCyberTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(cyberTheme.primaryNeon)
        )
        Text(
            text = text,
            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
            color = cyberTheme.textSecondary
        )
    }
}
