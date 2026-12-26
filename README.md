# TWH LAUNCHER – ANDROID CYBER SECURITY SMART LAUNCHER

**Brand:** TWH ORG – The World Hackers Organisation  
**Tagline:** "Your Phone. Your Command. Your Intelligence."  
**AI Assistant:** MYRA

---

## ⚡ Overview

**TWH LAUNCHER** is a futuristic, cyberpunk, cyber-security-themed native Android launcher crafted with Kotlin and Jetpack Compose. Built with real system hardware telemetry, an integrated AI companion named **MYRA**, an animated circular cyber radar, Wi-Fi and Bluetooth discovery tools, an interactive cyber terminal with direct Termux integration, and five selectable neon themes.

---

## 🎨 5 Premium Color Themes

1. **RED HACKER:** Tactical black background, glowing neon red borders, and alert telemetry (`#FF003C`).
2. **BLUE CYBER:** Deep navy, electric cyan, and holographic blue data paths (`#00E5FF`).
3. **GREEN MATRIX:** Phosphor terminal green on deep black background (`#00FF66`).
4. **PURPLE QUANTUM:** Quantum dark violet and ultraviolet neon arcs (`#BD00FF`).
5. **GOLD PREMIUM:** Executive dark obsidian and cyber gold luxury circuitry (`#FFD700`).

All five themes instantly transform every screen: Home Screen, Application Drawer, Mini & Full Radar, TWH Terminal, MYRA AI Assistant, Wi-Fi/Bluetooth Scanners, and Settings.

---

## 🚀 Key Features

### 1. Cyber Security Home Screen
- **Giant Digital HUD Clock:** Toggle 12h/24h military time, glowing seconds, date, and "FIREWALL: ACTIVE" status.
- **Circular Animated Cyber Radar Widget:** Spinning 360° radar sweep cone with target ping blips (tap to open full radar).
- **Real Hardware Telemetry Gauges:**
  - Real RAM usage (`ActivityManager.MemoryInfo`) with usage percentage ring.
  - Real Battery percentage, health status, voltage (mV), and charging source (`BatteryManager`).
  - Real Internal Storage available vs. total GB (`StatFs`).
  - Active network connection type, Wi-Fi SSID, and local IPv4 address.
- **Cyber Search Bar:** Instant app filter, quick terminal shortcut, and voice activation button.
- **Favorites Dock:** Pinned applications with custom icon rendering.
- **Central MYRA Orb:** Pulsing holographic AI button for instant voice or text assistance.
- **Animated Circuit Background:** Procedural Canvas-rendered circuit board traces, matrix grid dots, and scanlines.
- **Customizable Gesture Controls:**
  - Full multitouch & shape recognition on home screen:
    - **Swipe Up (1-Finger):** Open App Drawer (default, customizable)
    - **Swipe Down (1-Finger):** Open Quick Settings / Notifications (customizable)
    - **Swipe Up (2-Fingers):** Launch MYRA AI Assistant (customizable)
    - **Swipe Down (2-Fingers):** Open TWH Terminal (customizable)
    - **Double Tap:** Toggle Tactical Flashlight (customizable)
    - **Draw Circle (Shape):** Open Cyber Radar (customizable)
    - **Pinch In (2-Fingers):** Open Launcher Settings (customizable)
  - Interactive **Tactical Gesture Calibration Pad** in Settings to practice gestures and verify real-time recognition.
  - Custom app launcher binding for each gesture (allows directly opening user-selected installed apps).
  - Glowing holographic HUD notification banner displaying detected gesture and assigned action in real time.

### 2. MYRA AI – Built-in Cyber Assistant
- **First-Time Setup Dialog:** Full-screen modal on first launch with "ACCEPT & SETUP" or "CANCEL".
- **Zero Hardcoded Secrets:** User enters their Gemini API key (or uses the AI Studio Secrets panel fallback).
- **Key Manager:** Includes Show/Hide API key, Save API key, and real live "TEST CONNECTION" button.
- **Speech & Voice:** Integrated Android `TextToSpeech` and `SpeechRecognizer` with customizable speech speed.
- **Dynamic Voice Visualizer:** 16-channel audio waveform equalizer animating during speech and listening.
- **Smart Phone Commands:**
  - *"MYRA, open Chrome"* / *"open Termux"* / *"open YouTube"*
  - *"MYRA, change theme to red / blue / green / purple / gold"*
  - *"MYRA, turn on flashlight"* / *"turn off flashlight"*
  - *"MYRA, show battery percentage"*
  - *"MYRA, open Wi-Fi"* / *"open Bluetooth"* / *"open radar"* / *"open terminal"*

### 3. Built-in Terminal – TWH Terminal
- Classic monospace cybersecurity terminal with prompt `twh@cyber-core:~#` and blinking cursor.
- Interactive built-in commands: `help`, `sysinfo`, `theme <name>`, `hash <text>`, `scan-wifi`, `scan-bt`, `radar`, `torch`, `myra <query>`, `termux`, `clear`.
- **Termux Integration:** Detects if `com.termux` is installed. Offers a one-tap "LAUNCH TERMUX" session or an "INSTALL TERMUX" button linking to F-Droid/GitHub.

### 4. Cyber Radar (Simulated & Spectrum Scanner)
- Full 360° animated radar sweep with angular crosshairs and range rings (100m, 500m, 1km, 5km).
- Target tracking with bearings, distance in meters, signal dBm, and frequency (2.4 / 5.8 GHz).
- Clearly labeled **DEMO RADAR** badge for visual demonstration.

### 5. Wi-Fi & Bluetooth Scanners
- **Wi-Fi Scanner:** Real Wi-Fi network telemetry, SSID, BSSID, RSSI dBm signal meter, frequency, and channel capabilities.
- **Bluetooth Scanner:** Real Android discovery for nearby Bluetooth and BLE devices with MAC addresses and system pairing shortcut.

### 6. Application Drawer
- Search filter by title or package name.
- Category tabs: `ALL`, `USER`, `SYSTEM`, `TOOLS / CYBER`, `FAVORITES`.
- Long-press menu: Open, Pin/Unpin from Favorites, View System App Info, or Uninstall via Android package manager.

### 7. TWH Wallpaper Studio & 4K Cyber Security Wallpaper System
- **Default 4K TWH ORG Wallpaper:** Ultra-dark cyber security background with the giant digital globe, glowing TWH ORG emblem, hooded hacker with dual-monitor terminal workstation, and neon circuit-board traces (`twh_org_default_wallpaper.jpg`).
- **9 Selectable Wallpaper Modes:**
  1. `DEFAULT TWH`: Official TWH ORG cyber security globe & hacker artwork.
  2. `CUSTOM IMAGE`: Personal photo imported from Android Photo Picker / Gallery (`PickVisualMedia`).
  3. `LIVE CYBERPUNK`: Procedural animated neon grid and glowing circuit vectors.
  4. `ANIMATED GLOBE`: Pulsing planetary grid HUD wireframe with orbit radar rings.
  5. `RED HACKER`: Red neon cyber matrix wallpaper.
  6. `BLUE CYBER`: Electric cyan & navy deep cyber wallpaper.
  7. `GREEN MATRIX`: Monospace matrix code waterfall wallpaper.
  8. `PURPLE QUANTUM`: Ultraviolet quantum matrix glow wallpaper.
  9. `GOLD PREMIUM`: Luxury executive cyber gold circuitry wallpaper.
- **Display Calibration & Filter Controls:**
  - **Dark Overlay (0% - 80%):** Guarantees high-contrast readability for HUD clock, widgets, and app titles.
  - **Live Gaussian Blur (0dp - 25dp):** Depth of field defocus behind transparent widgets.
  - **Brightness & Contrast Calibration:** Real-time Compose ColorMatrix filter adjustment.
  - **Scaling Modes:** `CROP` (Fill), `FIT` (Contain), and `STRETCH` (Fill Bounds).
  - **Parallax Scrolling:** Dynamic multi-axis gyroscopic offset simulation.
  - **Animated Cyber Particles:** Floating energy embers drifting across the HUD.
  - **Theme Synchronization:** Wallpaper accent glow automatically matches the active cyber theme without replacing custom imagery.
- **Android System Wallpaper Dispatch:**
  - One-tap buttons to set wallpaper as **Home Screen**, **Lock Screen**, or **Both** via Android `WallpaperManager`.

---

## 🛠️ Building the Project

### Prerequisites
- Android Studio Ladybug / Meerkat (or newer)
- Android SDK 36 (Minimum SDK: 24, Target SDK: 36)
- JDK 11 or JDK 17
- Gradle 8+

### Build Commands

To build the debug APK:
```bash
gradle :app:assembleDebug
```
The output APK will be located at:
`app/build/outputs/apk/debug/app-debug.apk`

To build the release bundle:
```bash
gradle :app:bundleRelease
```

To run unit and Robolectric tests:
```bash
gradle :app:testDebugUnitTest
```

---

## 🔒 Security & Privacy Notice
TWH Launcher respects user privacy. No audio is recorded in the background without explicit user activation, all permissions are optional, and user API keys are stored solely on the local device.
