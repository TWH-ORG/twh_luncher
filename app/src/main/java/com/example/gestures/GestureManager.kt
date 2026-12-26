package com.example.gestures

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.geometry.Offset
import com.example.data.AppRepository
import com.example.data.LauncherPreferences
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.sqrt

class GestureManager(
    private val context: Context,
    private val prefs: LauncherPreferences
) {
    fun getGestureConfig(gesture: LauncherGesture): GestureConfig {
        val actionName = prefs.getGestureAction(gesture.id)
        val action = if (actionName.isNotBlank()) {
            try {
                GestureActionType.valueOf(actionName)
            } catch (e: Exception) {
                getDefaultAction(gesture)
            }
        } else {
            getDefaultAction(gesture)
        }

        val pkg = prefs.getGesturePackage(gesture.id)
        val label = prefs.getGestureAppLabel(gesture.id)

        return GestureConfig(
            gesture = gesture,
            actionType = action,
            customAppPackage = pkg,
            customAppLabel = label
        )
    }

    fun saveGestureConfig(config: GestureConfig) {
        prefs.setGestureAction(config.gesture.id, config.actionType.name)
        prefs.setGesturePackage(config.gesture.id, config.customAppPackage)
        prefs.setGestureAppLabel(config.gesture.id, config.customAppLabel)
    }

    fun getAllConfigs(): List<GestureConfig> {
        return LauncherGesture.values().map { getGestureConfig(it) }
    }

    fun resetAllGestures() {
        LauncherGesture.values().forEach { g ->
            val def = getDefaultAction(g)
            saveGestureConfig(GestureConfig(g, def))
        }
    }

    private fun getDefaultAction(gesture: LauncherGesture): GestureActionType {
        return when (gesture) {
            LauncherGesture.SWIPE_UP_ONE_FINGER -> GestureActionType.OPEN_APP_DRAWER
            LauncherGesture.SWIPE_DOWN_ONE_FINGER -> GestureActionType.OPEN_QUICK_SETTINGS
            LauncherGesture.SWIPE_UP_TWO_FINGERS -> GestureActionType.OPEN_MYRA
            LauncherGesture.SWIPE_DOWN_TWO_FINGERS -> GestureActionType.OPEN_TERMINAL
            LauncherGesture.DOUBLE_TAP -> GestureActionType.TOGGLE_FLASHLIGHT
            LauncherGesture.DRAW_CIRCLE -> GestureActionType.OPEN_RADAR
            LauncherGesture.PINCH_IN -> GestureActionType.OPEN_SETTINGS
        }
    }

    fun expandNotificationShade() {
        try {
            val statusBarService = context.getSystemService("statusbar")
            val statusBarManager = Class.forName("android.app.StatusBarManager")
            val method = statusBarManager.getMethod("expandNotificationsPanel")
            method.invoke(statusBarService)
        } catch (e: Exception) {
            try {
                val statusBarService = context.getSystemService("statusbar")
                val statusBarManager = Class.forName("android.app.StatusBarManager")
                val method = statusBarManager.getMethod("expandSettingsPanel")
                method.invoke(statusBarService)
            } catch (ex: Exception) {
                val intent = Intent(Settings.ACTION_SETTINGS).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        }
    }

    companion object {
        /**
         * Robust geometric algorithm to detect if a sequence of points forms a drawn circle.
         */
        fun isCircle(points: List<Offset>, minPoints: Int = 18): Boolean {
            if (points.size < minPoints) return false

            var minX = Float.MAX_VALUE
            var maxX = Float.MIN_VALUE
            var minY = Float.MAX_VALUE
            var maxY = Float.MIN_VALUE

            for (p in points) {
                if (p.x < minX) minX = p.x
                if (p.x > maxX) maxX = p.x
                if (p.y < minY) minY = p.y
                if (p.y > maxY) maxY = p.y
            }

            val width = maxX - minX
            val height = maxY - minY

            // Must have sufficient size (at least ~70px diameter)
            if (width < 70f || height < 70f) return false

            // Aspect ratio must be close to a circle (between 0.5 and 2.0)
            val aspectRatio = width / height
            if (aspectRatio < 0.5f || aspectRatio > 2.0f) return false

            // Bounding box center
            val centerX = (minX + maxX) / 2f
            val centerY = (minY + maxY) / 2f

            // Start and end points must be relatively close (loop closure)
            val start = points.first()
            val end = points.last()
            val closureDist = hypot(end.x - start.x, end.y - start.y)
            val avgDiameter = (width + height) / 2f
            if (closureDist > avgDiameter * 0.50f) return false

            // Check distance of each point to the center (radial variance)
            val radii = points.map { p -> hypot(p.x - centerX, p.y - centerY) }
            val avgRadius = radii.average().toFloat()
            if (avgRadius <= 0f) return false

            val variance = radii.map { r -> (r - avgRadius) * (r - avgRadius) }.average()
            val stdDev = sqrt(variance).toFloat()

            // For a decent hand-drawn circle, standard deviation / avgRadius is under ~0.38
            val relativeDeviation = stdDev / avgRadius
            if (relativeDeviation > 0.38f) return false

            // Verify angular coverage (sweep covers roughly a full 360 degrees)
            var totalAngleDelta = 0.0
            for (i in 0 until points.size - 1) {
                val a1 = atan2((points[i].y - centerY).toDouble(), (points[i].x - centerX).toDouble())
                val a2 = atan2((points[i + 1].y - centerY).toDouble(), (points[i + 1].x - centerX).toDouble())
                var diff = a2 - a1
                while (diff < -Math.PI) diff += 2 * Math.PI
                while (diff > Math.PI) diff -= 2 * Math.PI
                totalAngleDelta += diff
            }

            // Total angle swept should be roughly 2*PI (at least 4.5 radians or ~260 degrees)
            return Math.abs(totalAngleDelta) > 4.5
        }
    }
}
