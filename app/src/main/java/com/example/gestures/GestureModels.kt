package com.example.gestures

enum class LauncherGesture(
    val id: String,
    val title: String,
    val description: String,
    val glyph: String
) {
    SWIPE_UP_ONE_FINGER("swipe_up_1", "Swipe Up (1-Finger)", "Single finger swipe upwards on home screen", "↑"),
    SWIPE_DOWN_ONE_FINGER("swipe_down_1", "Swipe Down (1-Finger)", "Single finger swipe downwards on home screen", "↓"),
    SWIPE_UP_TWO_FINGERS("swipe_up_2", "Swipe Up (2-Fingers)", "Two fingers swiped upward simultaneously", "⇈"),
    SWIPE_DOWN_TWO_FINGERS("swipe_down_2", "Swipe Down (2-Fingers)", "Two fingers swiped downward simultaneously", "⇊"),
    DOUBLE_TAP("double_tap", "Double Tap", "Rapid double tap on empty screen space", "◉◉"),
    DRAW_CIRCLE("draw_circle", "Draw Circle (Shape)", "Draw a circular tactical shape gesture", "◯"),
    PINCH_IN("pinch_in", "Pinch In (2-Fingers)", "Pinch two fingers together inward", "><")
}

enum class GestureActionType(
    val title: String,
    val description: String
) {
    OPEN_MYRA("Launch MYRA AI Assistant", "Activates voice and AI companion interface"),
    OPEN_APP_DRAWER("Open Application Drawer", "Browse all installed phone apps"),
    OPEN_TERMINAL("Open TWH Cyber Terminal", "Access root-style terminal & Termux"),
    OPEN_RADAR("Open Cyber Radar", "Activate 360° spatial spectrum scanner"),
    OPEN_WIFI_SCANNER("Open Wi-Fi Scanner", "Discover nearby 802.11 APs & telemetry"),
    OPEN_BT_SCANNER("Open Bluetooth Scanner", "Discover nearby BLE & RF devices"),
    OPEN_SETTINGS("Open Launcher Settings", "Access cyber configuration console"),
    TOGGLE_FLASHLIGHT("Toggle Tactical Flashlight", "Turn camera torch on or off"),
    OPEN_QUICK_SETTINGS("Open System Notifications", "Expand phone quick settings shade"),
    LAUNCH_CUSTOM_APP("Launch Custom Application", "Directly launch a chosen installed app"),
    NONE("Disabled (No Action)", "Do nothing when gesture is performed")
}

data class GestureConfig(
    val gesture: LauncherGesture,
    val actionType: GestureActionType,
    val customAppPackage: String = "",
    val customAppLabel: String = ""
)
