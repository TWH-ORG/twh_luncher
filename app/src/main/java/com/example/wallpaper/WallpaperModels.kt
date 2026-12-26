package com.example.wallpaper

enum class WallpaperType(val title: String, val subtitle: String) {
    DEFAULT_TWH("Default TWH ORG", "Official Cyber Globe & Hooded Hacker 4K"),
    CUSTOM_IMAGE("Custom Image", "Personal photo from Gallery"),
    LIVE_CYBERPUNK("Live Cyberpunk", "Interactive pulsing circuit traces & nodes"),
    ANIMATED_GLOBE("Animated Digital Globe", "Rotating 3D wireframe cyber world"),
    RED_HACKER("Red Hacker", "Tactical red neon cybernetic matrix"),
    BLUE_CYBER("Blue Cyber", "Electric blue cyber data stream"),
    GREEN_MATRIX("Green Matrix", "Falling digital phosphor code rain"),
    PURPLE_QUANTUM("Purple Quantum", "Ultraviolet quantum energy lattice"),
    GOLD_PREMIUM("Gold Premium", "Futuristic gold & amber luxury circuitry")
}

enum class WallpaperScaleMode(val label: String) {
    CROP("Fill & Crop (Center)"),
    FIT("Fit Screen"),
    STRETCH("Full Stretch")
}

data class WallpaperSettings(
    val type: WallpaperType = WallpaperType.DEFAULT_TWH,
    val customImageUri: String? = null,
    val blurRadiusDp: Float = 0f,
    val brightness: Float = 0f, // -0.5f to 0.5f
    val contrast: Float = 1.0f, // 0.5f to 1.5f
    val darkOverlayPercent: Int = 20, // 0 to 80%
    val parallaxEnabled: Boolean = true,
    val animatedParticles: Boolean = true,
    val neonGlowIntensity: String = "HIGH", // "LOW", "MEDIUM", "HIGH"
    val scaleMode: WallpaperScaleMode = WallpaperScaleMode.CROP
)
