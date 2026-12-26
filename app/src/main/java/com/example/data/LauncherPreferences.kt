package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.BuildConfig
import com.example.ui.theme.CyberThemeType

class LauncherPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("twh_launcher_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_THEME = "key_theme_type"
        private const val KEY_GEMINI_KEY = "key_gemini_api_key"
        private const val KEY_MYRA_ENABLED = "key_myra_enabled"
        private const val KEY_FIRST_RUN_DONE = "key_first_run_done"
        private const val KEY_SPEECH_SPEED = "key_speech_speed"
        private const val KEY_VOICE_FEEDBACK = "key_voice_feedback"
        private const val KEY_GLOW_INTENSITY = "key_glow_intensity"
        private const val KEY_GRID_COLUMNS = "key_grid_columns"
        private const val KEY_ICON_SIZE_DP = "key_icon_size_dp"
        private const val KEY_24_HOUR_CLOCK = "key_24_hour_clock"
        private const val KEY_SHOW_CIRCUITS = "key_show_circuits"
        private const val KEY_FAVORITE_APPS = "key_favorite_apps"
        private const val KEY_HIDDEN_APPS = "key_hidden_apps"
        private const val KEY_WAKE_WORD_ENABLED = "key_wake_word_enabled"
    }

    var themeType: CyberThemeType
        get() {
            val name = prefs.getString(KEY_THEME, CyberThemeType.RED_HACKER.name)
            return try {
                CyberThemeType.valueOf(name ?: CyberThemeType.RED_HACKER.name)
            } catch (e: Exception) {
                CyberThemeType.RED_HACKER
            }
        }
        set(value) {
            prefs.edit().putString(KEY_THEME, value.name).apply()
        }

    var geminiApiKey: String
        get() {
            val stored = prefs.getString(KEY_GEMINI_KEY, "") ?: ""
            if (stored.isNotBlank()) return stored
            // Check BuildConfig fallback if configured via Secrets
            return try {
                val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
                val key = field.get(null) as? String
                if (!key.isNullOrBlank() && !key.contains("MY_GEMINI_API_KEY")) key else ""
            } catch (e: Exception) {
                ""
            }
        }
        set(value) {
            prefs.edit().putString(KEY_GEMINI_KEY, value.trim()).apply()
        }

    var isMyraEnabled: Boolean
        get() = prefs.getBoolean(KEY_MYRA_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_MYRA_ENABLED, value).apply()

    var isFirstRunDone: Boolean
        get() = prefs.getBoolean(KEY_FIRST_RUN_DONE, false)
        set(value) = prefs.edit().putBoolean(KEY_FIRST_RUN_DONE, value).apply()

    var speechSpeed: Float
        get() = prefs.getFloat(KEY_SPEECH_SPEED, 1.0f)
        set(value) = prefs.edit().putFloat(KEY_SPEECH_SPEED, value).apply()

    var isVoiceFeedbackEnabled: Boolean
        get() = prefs.getBoolean(KEY_VOICE_FEEDBACK, true)
        set(value) = prefs.edit().putBoolean(KEY_VOICE_FEEDBACK, value).apply()

    var glowIntensity: String
        get() = prefs.getString(KEY_GLOW_INTENSITY, "HIGH") ?: "HIGH"
        set(value) = prefs.edit().putString(KEY_GLOW_INTENSITY, value).apply()

    var gridColumns: Int
        get() = prefs.getInt(KEY_GRID_COLUMNS, 4)
        set(value) = prefs.edit().putInt(KEY_GRID_COLUMNS, value).apply()

    var iconSizeDp: Int
        get() = prefs.getInt(KEY_ICON_SIZE_DP, 54)
        set(value) = prefs.edit().putInt(KEY_ICON_SIZE_DP, value).apply()

    var is24HourClock: Boolean
        get() = prefs.getBoolean(KEY_24_HOUR_CLOCK, true)
        set(value) = prefs.edit().putBoolean(KEY_24_HOUR_CLOCK, value).apply()

    var showCircuitsBackground: Boolean
        get() = prefs.getBoolean(KEY_SHOW_CIRCUITS, true)
        set(value) = prefs.edit().putBoolean(KEY_SHOW_CIRCUITS, value).apply()

    var isWakeWordEnabled: Boolean
        get() = prefs.getBoolean(KEY_WAKE_WORD_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_WAKE_WORD_ENABLED, value).apply()

    fun getFavoriteApps(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITE_APPS, emptySet()) ?: emptySet()
    }

    fun setFavoriteApps(packages: Set<String>) {
        prefs.edit().putStringSet(KEY_FAVORITE_APPS, packages).apply()
    }

    fun toggleFavorite(packageName: String) {
        val current = getFavoriteApps().toMutableSet()
        if (current.contains(packageName)) {
            current.remove(packageName)
        } else {
            current.add(packageName)
        }
        setFavoriteApps(current)
    }

    fun getHiddenApps(): Set<String> {
        return prefs.getStringSet(KEY_HIDDEN_APPS, emptySet()) ?: emptySet()
    }

    fun setHiddenApps(packages: Set<String>) {
        prefs.edit().putStringSet(KEY_HIDDEN_APPS, packages).apply()
    }

    fun toggleHidden(packageName: String) {
        val current = getHiddenApps().toMutableSet()
        if (current.contains(packageName)) {
            current.remove(packageName)
        } else {
            current.add(packageName)
        }
        setHiddenApps(current)
    }

    fun getGestureAction(gestureId: String): String {
        return prefs.getString("gesture_action_$gestureId", "") ?: ""
    }

    fun setGestureAction(gestureId: String, actionName: String) {
        prefs.edit().putString("gesture_action_$gestureId", actionName).apply()
    }

    fun getGesturePackage(gestureId: String): String {
        return prefs.getString("gesture_pkg_$gestureId", "") ?: ""
    }

    fun setGesturePackage(gestureId: String, packageName: String) {
        prefs.edit().putString("gesture_pkg_$gestureId", packageName).apply()
    }

    fun getGestureAppLabel(gestureId: String): String {
        return prefs.getString("gesture_label_$gestureId", "") ?: ""
    }

    fun setGestureAppLabel(gestureId: String, label: String) {
        prefs.edit().putString("gesture_label_$gestureId", label).apply()
    }

    var wallpaperType: com.example.wallpaper.WallpaperType
        get() {
            val name = prefs.getString("wp_type", com.example.wallpaper.WallpaperType.DEFAULT_TWH.name)
            return try {
                com.example.wallpaper.WallpaperType.valueOf(name ?: com.example.wallpaper.WallpaperType.DEFAULT_TWH.name)
            } catch (e: Exception) {
                com.example.wallpaper.WallpaperType.DEFAULT_TWH
            }
        }
        set(value) = prefs.edit().putString("wp_type", value.name).apply()

    var wallpaperCustomUri: String?
        get() = prefs.getString("wp_custom_uri", null)
        set(value) = prefs.edit().putString("wp_custom_uri", value).apply()

    var wallpaperBlurRadius: Float
        get() = prefs.getFloat("wp_blur_radius", 0f)
        set(value) = prefs.edit().putFloat("wp_blur_radius", value).apply()

    var wallpaperBrightness: Float
        get() = prefs.getFloat("wp_brightness", 0f)
        set(value) = prefs.edit().putFloat("wp_brightness", value).apply()

    var wallpaperContrast: Float
        get() = prefs.getFloat("wp_contrast", 1.0f)
        set(value) = prefs.edit().putFloat("wp_contrast", value).apply()

    var wallpaperDarkOverlay: Int
        get() = prefs.getInt("wp_dark_overlay", 25)
        set(value) = prefs.edit().putInt("wp_dark_overlay", value).apply()

    var wallpaperParallax: Boolean
        get() = prefs.getBoolean("wp_parallax", true)
        set(value) = prefs.edit().putBoolean("wp_parallax", value).apply()

    var wallpaperParticles: Boolean
        get() = prefs.getBoolean("wp_particles", true)
        set(value) = prefs.edit().putBoolean("wp_particles", value).apply()

    var wallpaperScaleMode: com.example.wallpaper.WallpaperScaleMode
        get() {
            val name = prefs.getString("wp_scale_mode", com.example.wallpaper.WallpaperScaleMode.CROP.name)
            return try {
                com.example.wallpaper.WallpaperScaleMode.valueOf(name ?: com.example.wallpaper.WallpaperScaleMode.CROP.name)
            } catch (e: Exception) {
                com.example.wallpaper.WallpaperScaleMode.CROP
            }
        }
        set(value) = prefs.edit().putString("wp_scale_mode", value.name).apply()

    fun resetAllSettings() {
        prefs.edit().clear().apply()
    }
}
