package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R

/**
 * Renders the official TWH ORG hooded hacker and logo watermark as a futuristic
 * bottom footer for launcher panels (matching the reference UI).
 */
@Composable
fun TwhBrandWatermark(
    modifier: Modifier = Modifier,
    heightDp: Int = 110,
    alpha: Float = 0.50f
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Image(
            painter = painterResource(id = R.drawable.twh_org_default_wallpaper),
            contentDescription = "TWH ORG Watermark",
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.dp),
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            alpha = alpha
        )
        // Top gradient fade to blend softly with the content above
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heightDp.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xBB05070B)
                        )
                    )
                )
        )
    }
}
