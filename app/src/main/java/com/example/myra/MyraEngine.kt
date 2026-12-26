package com.example.myra

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import com.example.data.AppRepository
import com.example.data.LauncherPreferences
import com.example.data.SystemTelemetryHelper
import com.example.ui.theme.CyberThemeType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.util.Locale

data class MyraChatMessage(
    val id: String = System.currentTimeMillis().toString(),
    val sender: String, // "USER" or "MYRA"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isCommandExecution: Boolean = false
)

sealed class MyraCommandAction {
    data class ChangeTheme(val theme: CyberThemeType) : MyraCommandAction()
    data class LaunchApp(val packageName: String, val appName: String) : MyraCommandAction()
    object ToggleFlashlight : MyraCommandAction()
    object OpenSettings : MyraCommandAction()
    object OpenWifi : MyraCommandAction()
    object OpenBluetooth : MyraCommandAction()
    object OpenTerminal : MyraCommandAction()
    object OpenRadar : MyraCommandAction()
    object OpenAppDrawer : MyraCommandAction()
    object OpenWallpaperStudio : MyraCommandAction()
    object None : MyraCommandAction()
}

class MyraEngine(
    private val context: Context,
    private val prefs: LauncherPreferences,
    private val telemetry: SystemTelemetryHelper
) : TextToSpeech.OnInitListener {

    private val scope = CoroutineScope(Dispatchers.Main + Job())
    private val geminiClient = GeminiApiClient()

    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    private var speechRecognizer: SpeechRecognizer? = null

    private val _messages = MutableStateFlow<List<MyraChatMessage>>(
        listOf(
            MyraChatMessage(
                sender = "MYRA",
                text = "TWH Cyber Core online. Yes sir, how can I help you today?"
            )
        )
    )
    val messages: StateFlow<List<MyraChatMessage>> = _messages

    private val _isListening = MutableStateFlow(false)
    val isListening: StateFlow<Boolean> = _isListening

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking

    private val _isLoadingAi = MutableStateFlow(false)
    val isLoadingAi: StateFlow<Boolean> = _isLoadingAi

    private val _audioAmplitudes = MutableStateFlow(List(16) { 0.2f })
    val audioAmplitudes: StateFlow<List<Float>> = _audioAmplitudes

    var onCommandTriggered: ((MyraCommandAction) -> Unit)? = null

    init {
        try {
            tts = TextToSpeech(context.applicationContext, this)
        } catch (e: Exception) {
            // TTS init error
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            tts?.language = Locale.ENGLISH
            tts?.setSpeechRate(prefs.speechSpeed)
            tts?.setPitch(1.05f)
            isTtsReady = true
        }
    }

    fun speak(text: String) {
        if (!prefs.isVoiceFeedbackEnabled || !isTtsReady) return
        _isSpeaking.value = true
        startVisualizerAnimation()

        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "MYRA_SPEECH_ID")

        scope.launch {
            val estimatedDurationMs = (text.length * 70L).coerceIn(1200L, 8000L)
            delay(estimatedDurationMs)
            _isSpeaking.value = false
        }
    }

    fun stopSpeaking() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun processInput(input: String) {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return

        // Add user message
        addMessage("USER", trimmed)

        // Check local command matches first
        val localCommand = detectCommand(trimmed)
        if (localCommand != null) {
            executeLocalCommand(localCommand, trimmed)
            return
        }

        // Send to Gemini AI
        val apiKey = prefs.geminiApiKey
        if (apiKey.isBlank()) {
            val reply = "Yes sir, I am online. To unlock complete conversational AI intelligence, please configure your Gemini API Key in MYRA Settings."
            addMessage("MYRA", reply)
            speak(reply)
            return
        }

        _isLoadingAi.value = true
        startVisualizerAnimation()

        scope.launch {
            val history = _messages.value.takeLast(6).map {
                (if (it.sender == "USER") "user" else "model") to it.text
            }

            val result = geminiClient.askMyra(apiKey, trimmed, history)
            _isLoadingAi.value = false

            result.onSuccess { responseText ->
                addMessage("MYRA", responseText)
                speak(responseText)
            }.onFailure { error ->
                val fallback = "Yes sir. Network response: ${error.localizedMessage ?: "Connection error"}. Switching to local telemetry."
                addMessage("MYRA", fallback)
                speak(fallback)
            }
        }
    }

    private fun detectCommand(text: String): String? {
        val clean = text.lowercase().replace("myra", "").trim()
        val keywords = listOf(
            "open", "launch", "change theme", "theme to", "flashlight",
            "torch", "battery", "wifi", "wi-fi", "bluetooth", "terminal",
            "radar", "settings", "apps", "drawer", "wallpaper"
        )
        return if (keywords.any { clean.contains(it) }) clean else null
    }

    private fun executeLocalCommand(command: String, originalText: String) {
        val clean = command.lowercase()
        when {
            clean.contains("change theme") || clean.contains("theme to") -> {
                val theme = when {
                    clean.contains("red") -> CyberThemeType.RED_HACKER
                    clean.contains("blue") -> CyberThemeType.BLUE_CYBER
                    clean.contains("green") || clean.contains("matrix") -> CyberThemeType.GREEN_MATRIX
                    clean.contains("purple") || clean.contains("quantum") -> CyberThemeType.PURPLE_QUANTUM
                    clean.contains("gold") || clean.contains("yellow") -> CyberThemeType.GOLD_PREMIUM
                    else -> CyberThemeType.RED_HACKER
                }
                prefs.themeType = theme
                onCommandTriggered?.invoke(MyraCommandAction.ChangeTheme(theme))
                val reply = "Yes sir, switching system visual theme to ${theme.displayName}."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }

            clean.contains("flashlight") || clean.contains("torch") -> {
                val isOn = telemetry.toggleFlashlight()
                onCommandTriggered?.invoke(MyraCommandAction.ToggleFlashlight)
                val reply = if (isOn) "Yes sir, flashlight activated." else "Flashlight turned off, sir."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }

            clean.contains("battery") -> {
                val bat = telemetry.batteryState.value
                val reply = "Yes sir, battery level is currently at ${bat.level} percent. Status: ${if (bat.isCharging) "Charging via " + bat.chargingSource else "Operating on battery"}. Voltage: ${bat.voltageMv} mV."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }

            clean.contains("open wifi") || clean.contains("wi-fi") -> {
                onCommandTriggered?.invoke(MyraCommandAction.OpenWifi)
                val reply = "Yes sir, initializing cyber Wi-Fi scanner."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }

            clean.contains("open bluetooth") || clean.contains("bluetooth") -> {
                onCommandTriggered?.invoke(MyraCommandAction.OpenBluetooth)
                val reply = "Yes sir, opening Bluetooth discovery console."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }

            clean.contains("open terminal") || clean.contains("terminal") -> {
                onCommandTriggered?.invoke(MyraCommandAction.OpenTerminal)
                val reply = "Yes sir, accessing TWH cyber terminal."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }

            clean.contains("open radar") || clean.contains("radar") -> {
                onCommandTriggered?.invoke(MyraCommandAction.OpenRadar)
                val reply = "Yes sir, activating cyber radar telemetry."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }

            clean.contains("open settings") || clean.contains("settings") -> {
                onCommandTriggered?.invoke(MyraCommandAction.OpenSettings)
                val reply = "Yes sir, loading launcher security settings."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }

            clean.contains("open apps") || clean.contains("drawer") -> {
                onCommandTriggered?.invoke(MyraCommandAction.OpenAppDrawer)
                val reply = "Yes sir, opening application drawer."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }

            clean.contains("wallpaper") -> {
                onCommandTriggered?.invoke(MyraCommandAction.OpenWallpaperStudio)
                val reply = "Yes sir, opening TWH Wallpaper Studio."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }

            clean.startsWith("open ") || clean.startsWith("launch ") -> {
                val targetAppName = clean.replace("open ", "").replace("launch ", "").trim()
                scope.launch {
                    val apps = AppRepository.getInstalledApps(context, prefs.getFavoriteApps(), prefs.getHiddenApps())
                    val match = apps.firstOrNull {
                        it.label.contains(targetAppName, ignoreCase = true) ||
                        it.packageName.contains(targetAppName, ignoreCase = true)
                    }

                    if (match != null) {
                        AppRepository.launchApp(context, match.packageName)
                        onCommandTriggered?.invoke(MyraCommandAction.LaunchApp(match.packageName, match.label))
                        val reply = "Yes sir, launching ${match.label}."
                        addMessage("MYRA", reply, isCommand = true)
                        speak(reply)
                    } else {
                        val reply = "Sir, application '$targetAppName' was not found on this device."
                        addMessage("MYRA", reply, isCommand = true)
                        speak(reply)
                    }
                }
            }

            else -> {
                val reply = "Command acknowledged, sir."
                addMessage("MYRA", reply, isCommand = true)
                speak(reply)
            }
        }
    }

    fun startVoiceRecognition(onError: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            onError("Speech recognition service not available on this device.")
            return
        }

        try {
            speechRecognizer?.destroy()
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context).apply {
                setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) {
                        _isListening.value = true
                        startVisualizerAnimation()
                    }

                    override fun onBeginningOfSpeech() {}

                    override fun onRmsChanged(rmsdB: Float) {
                        val normalized = ((rmsdB + 2f) / 12f).coerceIn(0.1f, 1f)
                        _audioAmplitudes.value = List(16) { i ->
                            (normalized * ((i % 4 + 1) / 4f)).coerceIn(0.1f, 1f)
                        }
                    }

                    override fun onBufferReceived(buffer: ByteArray?) {}

                    override fun onEndOfSpeech() {
                        _isListening.value = false
                    }

                    override fun onError(error: Int) {
                        _isListening.value = false
                        val errorMsg = when (error) {
                            SpeechRecognizer.ERROR_NO_MATCH -> "No speech recognized."
                            SpeechRecognizer.ERROR_NETWORK -> "Network error in speech recognizer."
                            SpeechRecognizer.ERROR_AUDIO -> "Audio recording error."
                            else -> "Voice recognition ended (code $error)."
                        }
                        onError(errorMsg)
                    }

                    override fun onResults(results: Bundle?) {
                        _isListening.value = false
                        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        if (!matches.isNullOrEmpty()) {
                            val recognizedText = matches[0]
                            processInput(recognizedText)
                        }
                    }

                    override fun onPartialResults(partialResults: Bundle?) {}
                    override fun onEvent(eventType: Int, params: Bundle?) {}
                })
            }

            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Listening for MYRA command...")
            }
            speechRecognizer?.startListening(intent)
        } catch (e: Exception) {
            _isListening.value = false
            onError(e.localizedMessage ?: "Failed to start speech recognition.")
        }
    }

    fun stopVoiceRecognition() {
        speechRecognizer?.stopListening()
        _isListening.value = false
    }

    private fun startVisualizerAnimation() {
        scope.launch {
            var counter = 0
            while (_isListening.value || _isSpeaking.value || _isLoadingAi.value) {
                _audioAmplitudes.value = List(16) { idx ->
                    val wave = Math.sin((counter + idx * 0.5)).toFloat()
                    ((wave + 1f) / 2f * 0.8f + 0.15f).coerceIn(0.1f, 1f)
                }
                counter++
                delay(80)
            }
            _audioAmplitudes.value = List(16) { 0.2f }
        }
    }

    private fun addMessage(sender: String, text: String, isCommand: Boolean = false) {
        val msg = MyraChatMessage(
            sender = sender,
            text = text,
            isCommandExecution = isCommand
        )
        _messages.value = _messages.value + msg
    }

    fun clearHistory() {
        _messages.value = listOf(
            MyraChatMessage(
                sender = "MYRA",
                text = "History cleared. TWH Cyber Assistant MYRA ready."
            )
        )
    }

    fun release() {
        tts?.stop()
        tts?.shutdown()
        speechRecognizer?.destroy()
    }
}
