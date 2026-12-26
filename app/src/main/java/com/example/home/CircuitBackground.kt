package com.example.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.LocalCyberTheme

@Composable
fun CircuitBackground(modifier: Modifier = Modifier) {
    val theme = LocalCyberTheme.current

    val infiniteTransition = rememberInfiniteTransition()
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.05f,
        targetValue = 0.20f,
        animationSpec = infiniteRepeatable(
            animation = tween(3500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    val scanlineY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // 1. Subtle radial gradient centered near top HUD
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        theme.primaryNeon.copy(alpha = pulseAlpha * 0.4f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.25f),
                    radius = w * 0.85f
                )
            )

            // 2. Matrix Grid Dots
            val gridStep = 48f
            var x = gridStep
            while (x < w) {
                var y = gridStep
                while (y < h) {
                    drawCircle(
                        color = theme.borderNeon.copy(alpha = 0.06f),
                        radius = 1.2f,
                        center = Offset(x, y)
                    )
                    y += gridStep
                }
                x += gridStep
            }

            // 3. Cyber Circuit Traces
            val traceColor = theme.primaryNeon.copy(alpha = pulseAlpha)
            val stroke = Stroke(width = 1.5f, cap = StrokeCap.Round)

            // Left circuit trace
            val pathLeft = Path().apply {
                moveTo(w * 0.08f, h * 0.12f)
                lineTo(w * 0.08f, h * 0.35f)
                lineTo(w * 0.18f, h * 0.42f)
                lineTo(w * 0.18f, h * 0.65f)
                lineTo(w * 0.12f, h * 0.70f)
            }
            drawPath(pathLeft, color = traceColor, style = stroke)
            drawCircle(traceColor, radius = 3.5f, center = Offset(w * 0.08f, h * 0.12f))
            drawCircle(traceColor, radius = 3f, center = Offset(w * 0.12f, h * 0.70f))

            // Right circuit trace
            val pathRight = Path().apply {
                moveTo(w * 0.92f, h * 0.18f)
                lineTo(w * 0.92f, h * 0.40f)
                lineTo(w * 0.82f, h * 0.48f)
                lineTo(w * 0.82f, h * 0.75f)
                lineTo(w * 0.88f, h * 0.80f)
            }
            drawPath(pathRight, color = traceColor, style = stroke)
            drawCircle(traceColor, radius = 3.5f, center = Offset(w * 0.92f, h * 0.18f))
            drawCircle(traceColor, radius = 3f, center = Offset(w * 0.88f, h * 0.80f))

            // Center diagonal branches
            val pathCenter = Path().apply {
                moveTo(w * 0.35f, h * 0.05f)
                lineTo(w * 0.42f, h * 0.10f)
                lineTo(w * 0.58f, h * 0.10f)
                lineTo(w * 0.65f, h * 0.05f)
            }
            drawPath(pathCenter, color = traceColor.copy(alpha = pulseAlpha * 0.7f), style = stroke)

            // 4. Subtle scanning horizontal line
            val curScanY = h * scanlineY
            drawLine(
                brush = Brush.horizontalGradient(
                    listOf(
                        Color.Transparent,
                        theme.secondaryNeon.copy(alpha = 0.08f),
                        theme.primaryNeon.copy(alpha = 0.15f),
                        theme.secondaryNeon.copy(alpha = 0.08f),
                        Color.Transparent
                    )
                ),
                start = Offset(0f, curScanY),
                end = Offset(w, curScanY),
                strokeWidth = 2f
            )
        }
    }
}
