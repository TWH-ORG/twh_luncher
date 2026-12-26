package com.example.wallpaper

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LauncherPreferences
import com.example.ui.theme.CyberThemeType
import com.example.ui.theme.LocalCyberTheme
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

data class CyberParticle(
    var x: Float,
    var y: Float,
    val speed: Float,
    val size: Float,
    val alpha: Float
)

@Composable
fun TwhWallpaperView(
    prefs: LauncherPreferences,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cyberTheme = LocalCyberTheme.current

    val wallpaperType = prefs.wallpaperType
    val customUri = prefs.wallpaperCustomUri
    val blurRadius = prefs.wallpaperBlurRadius
    val brightness = prefs.wallpaperBrightness
    val contrast = prefs.wallpaperContrast
    val darkOverlay = prefs.wallpaperDarkOverlay
    val parallaxEnabled = prefs.wallpaperParallax
    val particlesEnabled = prefs.wallpaperParticles
    val scaleMode = prefs.wallpaperScaleMode

    // Parallax animation
    val infiniteTransition = rememberInfiniteTransition()
    val parallaxOffset by infiniteTransition.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(
            animation = tween(9000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Color matrix for procedural canvases and canvas filters
    val colorMatrix = remember(brightness, contrast) {
        val scale = contrast
        val translate = (1f - scale) / 2f * 255f + (brightness * 255f)
        ColorMatrix(
            floatArrayOf(
                scale, 0f, 0f, 0f, translate,
                0f, scale, 0f, 0f, translate,
                0f, 0f, scale, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
    }

    // Color filter for image rendering (null if standard values for max raw fidelity)
    val colorFilter = remember(brightness, contrast, colorMatrix) {
        if (brightness == 0f && contrast == 1.0f) {
            null
        } else {
            ColorFilter.colorMatrix(colorMatrix)
        }
    }

    val contentScale = when (scaleMode) {
        WallpaperScaleMode.CROP -> ContentScale.Crop
        WallpaperScaleMode.FIT -> ContentScale.Fit
        WallpaperScaleMode.STRETCH -> ContentScale.FillBounds
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        // Base Wallpaper Layer with optional Parallax
        val parallaxModifier = if (parallaxEnabled) {
            Modifier
                .fillMaxSize()
                .scale(1.06f)
                .offset { IntOffset(x = parallaxOffset.toInt(), y = (parallaxOffset * 0.4f).toInt()) }
        } else {
            Modifier.fillMaxSize()
        }

        val blurModifier = if (blurRadius > 0.5f) {
            parallaxModifier.blur(blurRadius.dp)
        } else {
            parallaxModifier
        }

        when (wallpaperType) {
            WallpaperType.DEFAULT_TWH -> {
                Image(
                    painter = painterResource(id = R.drawable.twh_org_default_wallpaper),
                    contentDescription = "TWH ORG Official Wallpaper",
                    modifier = blurModifier,
                    contentScale = contentScale,
                    colorFilter = colorFilter
                )
            }

            WallpaperType.CUSTOM_IMAGE -> {
                if (!customUri.isNullOrBlank()) {
                    AsyncImage(
                        model = customUri,
                        contentDescription = "Custom Wallpaper",
                        modifier = blurModifier,
                        contentScale = contentScale,
                        colorFilter = colorFilter
                    )
                } else {
                    // Fallback to default
                    Image(
                        painter = painterResource(id = R.drawable.twh_org_default_wallpaper),
                        contentDescription = "TWH ORG Official Wallpaper",
                        modifier = blurModifier,
                        contentScale = contentScale,
                        colorFilter = colorFilter
                    )
                }
            }

            WallpaperType.LIVE_CYBERPUNK -> {
                LiveCyberpunkWallpaperCanvas(colorMatrix = colorMatrix)
            }

            WallpaperType.ANIMATED_GLOBE -> {
                AnimatedDigitalGlobeCanvas(colorMatrix = colorMatrix)
            }

            WallpaperType.GREEN_MATRIX -> {
                MatrixRainWallpaperCanvas()
            }

            WallpaperType.RED_HACKER -> {
                ThemedProceduralWallpaper(
                    primaryColor = Color(0xFFFF003C),
                    secondaryColor = Color(0xFFFF3366),
                    bgColor = Color(0xFF070204)
                )
            }

            WallpaperType.BLUE_CYBER -> {
                ThemedProceduralWallpaper(
                    primaryColor = Color(0xFF00E5FF),
                    secondaryColor = Color(0xFF0077FE),
                    bgColor = Color(0xFF030914)
                )
            }

            WallpaperType.PURPLE_QUANTUM -> {
                ThemedProceduralWallpaper(
                    primaryColor = Color(0xFFBD00FF),
                    secondaryColor = Color(0xFF8A2BE2),
                    bgColor = Color(0xFF090212)
                )
            }

            WallpaperType.GOLD_PREMIUM -> {
                ThemedProceduralWallpaper(
                    primaryColor = Color(0xFFFFD700),
                    secondaryColor = Color(0xFFFF9E00),
                    bgColor = Color(0xFF0A0802)
                )
            }
        }

        // Theme Synchronization Tint Filter:
        // Automatically adapts ambient cyber glow to the currently selected launcher theme
        val themeTint = when (cyberTheme.type) {
            CyberThemeType.RED_HACKER -> Color(0xFFFF003C).copy(alpha = 0.08f)
            CyberThemeType.BLUE_CYBER -> Color(0xFF00E5FF).copy(alpha = 0.08f)
            CyberThemeType.GREEN_MATRIX -> Color(0xFF00FF66).copy(alpha = 0.08f)
            CyberThemeType.PURPLE_QUANTUM -> Color(0xFFBD00FF).copy(alpha = 0.08f)
            CyberThemeType.GOLD_PREMIUM -> Color(0xFFFFD700).copy(alpha = 0.08f)
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(themeTint)
        )

        // Dark Overlay for Clock & Widget Readability (Adjustable 0% to 80%)
        val overlayAlpha = (darkOverlay.coerceIn(0, 80) / 100f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = overlayAlpha))
        )

        // Floating Animated Cyber Particles
        if (particlesEnabled) {
            FloatingCyberParticlesCanvas(particleColor = cyberTheme.primaryNeon)
        }
    }
}

@Composable
private fun LiveCyberpunkWallpaperCanvas(colorMatrix: ColorMatrix) {
    val theme = LocalCyberTheme.current
    val infiniteTransition = rememberInfiniteTransition()
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Canvas(modifier = Modifier.fillMaxSize().background(Color(0xFF05070B))) {
        val w = size.width
        val h = size.height

        // Radial glow center
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(theme.primaryNeon.copy(alpha = pulse * 0.3f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.4f),
                radius = w * 0.6f
            )
        )

        // Geometric circuit paths
        val stroke = Stroke(width = 2.5f, cap = StrokeCap.Round)
        val p1 = Path().apply {
            moveTo(w * 0.1f, 0f)
            lineTo(w * 0.1f, h * 0.3f)
            lineTo(w * 0.3f, h * 0.42f)
            lineTo(w * 0.3f, h * 0.75f)
            lineTo(w * 0.2f, h * 0.85f)
            lineTo(w * 0.2f, h)
        }
        drawPath(p1, color = theme.primaryNeon.copy(alpha = pulse), style = stroke)

        val p2 = Path().apply {
            moveTo(w * 0.9f, 0f)
            lineTo(w * 0.9f, h * 0.35f)
            lineTo(w * 0.7f, h * 0.48f)
            lineTo(w * 0.7f, h * 0.78f)
            lineTo(w * 0.85f, h * 0.88f)
            lineTo(w * 0.85f, h)
        }
        drawPath(p2, color = theme.secondaryNeon.copy(alpha = pulse), style = stroke)

        // Center Cyber Emblem Rings
        val center = Offset(w * 0.5f, h * 0.4f)
        drawCircle(theme.borderNeon.copy(alpha = 0.4f), radius = w * 0.28f, center = center, style = Stroke(1.5f))
        drawCircle(theme.primaryNeon.copy(alpha = 0.6f), radius = w * 0.16f, center = center, style = Stroke(2f))
    }
}

@Composable
private fun AnimatedDigitalGlobeCanvas(colorMatrix: ColorMatrix) {
    val theme = LocalCyberTheme.current
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Canvas(modifier = Modifier.fillMaxSize().background(Color(0xFF040609))) {
        val w = size.width
        val h = size.height
        val center = Offset(w * 0.5f, h * 0.38f)
        val globeRadius = w * 0.34f

        // Deep blue & red background aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(theme.primaryNeon.copy(alpha = 0.25f), Color.Transparent),
                center = center,
                radius = globeRadius * 1.6f
            )
        )

        // Concentric Longitude & Latitude rings
        val radAngle = Math.toRadians(rotation.toDouble())
        val ellipseWidth = (globeRadius * cos(radAngle)).toFloat().coerceAtLeast(10f)

        drawCircle(color = theme.borderNeon.copy(alpha = 0.5f), radius = globeRadius, center = center, style = Stroke(2f))
        drawCircle(color = theme.borderNeon.copy(alpha = 0.25f), radius = globeRadius * 0.66f, center = center, style = Stroke(1.2f))
        drawCircle(color = theme.borderNeon.copy(alpha = 0.15f), radius = globeRadius * 0.33f, center = center, style = Stroke(1.2f))

        // Equator & meridians
        drawLine(
            color = theme.borderNeon.copy(alpha = 0.35f),
            start = Offset(center.x - globeRadius, center.y),
            end = Offset(center.x + globeRadius, center.y),
            strokeWidth = 1.2f
        )
        drawLine(
            color = theme.borderNeon.copy(alpha = 0.35f),
            start = Offset(center.x, center.y - globeRadius),
            end = Offset(center.x, center.y + globeRadius),
            strokeWidth = 1.2f
        )

        // Orbiting satellites / beacon nodes
        for (i in 0..4) {
            val satAngle = Math.toRadians((rotation + i * 72.0) % 360.0)
            val orbitR = globeRadius * 1.25f
            val sx = (center.x + orbitR * cos(satAngle)).toFloat()
            val sy = (center.y + (orbitR * 0.35f) * sin(satAngle)).toFloat()
            drawCircle(theme.primaryNeon, radius = 3.5f, center = Offset(sx, sy))
        }
    }
}

@Composable
private fun MatrixRainWallpaperCanvas() {
    val rainDrops = remember {
        List(24) { i ->
            floatArrayOf((i * 45f) % 1080f, Random.nextFloat() * 1920f, 6f + Random.nextFloat() * 8f)
        }
    }

    var tick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(40)
            tick++
        }
    }

    Canvas(modifier = Modifier.fillMaxSize().background(Color(0xFF020703))) {
        val h = size.height
        for (drop in rainDrops) {
            drop[1] += drop[2]
            if (drop[1] > h) drop[1] = 0f

            val x = drop[0]
            val y = drop[1]

            // Draw fading green trail
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0xFF00FF66).copy(alpha = 0.7f), Color.White)
                ),
                start = Offset(x, (y - 120f).coerceAtLeast(0f)),
                end = Offset(x, y),
                strokeWidth = 2.5f
            )
        }
    }
}

@Composable
private fun ThemedProceduralWallpaper(
    primaryColor: Color,
    secondaryColor: Color,
    bgColor: Color
) {
    Canvas(modifier = Modifier.fillMaxSize().background(bgColor)) {
        val w = size.width
        val h = size.height

        // Ambient radial light
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor.copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.3f),
                radius = w * 0.75f
            )
        )

        // Tech grid lines
        val step = 60f
        var x = step
        while (x < w) {
            drawLine(
                color = primaryColor.copy(alpha = 0.05f),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = 1f
            )
            x += step
        }
        var y = step
        while (y < h) {
            drawLine(
                color = primaryColor.copy(alpha = 0.05f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1f
            )
            y += step
        }
    }
}

@Composable
private fun FloatingCyberParticlesCanvas(particleColor: Color) {
    val particles = remember {
        List(28) {
            CyberParticle(
                x = Random.nextFloat(),
                y = Random.nextFloat(),
                speed = 0.0008f + Random.nextFloat() * 0.0018f,
                size = 1.5f + Random.nextFloat() * 2.5f,
                alpha = 0.25f + Random.nextFloat() * 0.65f
            )
        }
    }

    var animTick by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(50)
            animTick++
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        for (p in particles) {
            p.y -= p.speed
            if (p.y < 0f) {
                p.y = 1f
                p.x = Random.nextFloat()
            }

            drawCircle(
                color = particleColor.copy(alpha = p.alpha),
                radius = p.size,
                center = Offset(p.x * w, p.y * h)
            )
        }
    }
}
