package com.example

import androidx.compose.ui.geometry.Offset
import com.example.gestures.GestureActionType
import com.example.gestures.GestureManager
import com.example.gestures.LauncherGesture
import com.example.ui.theme.CyberThemeType
import com.example.ui.theme.getCyberThemeColors
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.cos
import kotlin.math.sin

class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun testFiveCyberThemes() {
    assertEquals(5, CyberThemeType.values().size)
    for (type in CyberThemeType.values()) {
      val colors = getCyberThemeColors(type)
      assertNotNull(colors)
      assertEquals(type, colors.type)
    }
  }

  @Test
  fun testGesturesDefined() {
    assertEquals(7, LauncherGesture.values().size)
    val ids = LauncherGesture.values().map { it.id }.toSet()
    assertEquals(7, ids.size)

    assertTrue(GestureActionType.values().contains(GestureActionType.OPEN_MYRA))
    assertTrue(GestureActionType.values().contains(GestureActionType.OPEN_APP_DRAWER))
    assertTrue(GestureActionType.values().contains(GestureActionType.OPEN_TERMINAL))
    assertTrue(GestureActionType.values().contains(GestureActionType.OPEN_RADAR))
    assertTrue(GestureActionType.values().contains(GestureActionType.OPEN_QUICK_SETTINGS))
    assertTrue(GestureActionType.values().contains(GestureActionType.LAUNCH_CUSTOM_APP))
  }

  @Test
  fun testCircleRecognitionAlgorithm() {
    // Generate synthetic circular points
    val circlePoints = mutableListOf<Offset>()
    val centerX = 200f
    val centerY = 200f
    val radius = 100f
    for (i in 0..30) {
      val angle = (i / 30.0) * 2 * Math.PI
      circlePoints.add(
        Offset(
          (centerX + radius * cos(angle)).toFloat(),
          (centerY + radius * sin(angle)).toFloat()
        )
      )
    }
    assertTrue("Should detect circular shape", GestureManager.isCircle(circlePoints))

    // Straight line should NOT be detected as circle
    val linePoints = (0..30).map { i -> Offset(100f + i * 5f, 100f + i * 5f) }
    assertFalse("Should reject straight line", GestureManager.isCircle(linePoints))
  }

  @Test
  fun testNineWallpaperModes() {
    val types = com.example.wallpaper.WallpaperType.values()
    assertEquals(9, types.size)
    assertEquals(com.example.wallpaper.WallpaperType.DEFAULT_TWH, types[0])
    assertTrue(types.contains(com.example.wallpaper.WallpaperType.CUSTOM_IMAGE))
    assertTrue(types.contains(com.example.wallpaper.WallpaperType.LIVE_CYBERPUNK))
    assertTrue(types.contains(com.example.wallpaper.WallpaperType.ANIMATED_GLOBE))
    assertTrue(types.contains(com.example.wallpaper.WallpaperType.RED_HACKER))
    assertTrue(types.contains(com.example.wallpaper.WallpaperType.BLUE_CYBER))
    assertTrue(types.contains(com.example.wallpaper.WallpaperType.GREEN_MATRIX))
    assertTrue(types.contains(com.example.wallpaper.WallpaperType.PURPLE_QUANTUM))
    assertTrue(types.contains(com.example.wallpaper.WallpaperType.GOLD_PREMIUM))

    val scaleModes = com.example.wallpaper.WallpaperScaleMode.values()
    assertEquals(3, scaleModes.size)
  }
}
