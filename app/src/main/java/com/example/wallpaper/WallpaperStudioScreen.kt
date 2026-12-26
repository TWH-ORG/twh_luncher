package com.example.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.LauncherPreferences
import com.example.ui.theme.LocalCyberTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun WallpaperStudioScreen(
    prefs: LauncherPreferences,
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }
    val context = LocalContext.current
    val theme = LocalCyberTheme.current
    val scope = rememberCoroutineScope()

    var selectedType by remember { mutableStateOf(prefs.wallpaperType) }
    var customUri by remember { mutableStateOf(prefs.wallpaperCustomUri) }
    var blurVal by remember { mutableFloatStateOf(prefs.wallpaperBlurRadius) }
    var brightnessVal by remember { mutableFloatStateOf(prefs.wallpaperBrightness) }
    var contrastVal by remember { mutableFloatStateOf(prefs.wallpaperContrast) }
    var darkOverlayVal by remember { mutableIntStateOf(prefs.wallpaperDarkOverlay) }
    var parallaxVal by remember { mutableStateOf(prefs.wallpaperParallax) }
    var particlesVal by remember { mutableStateOf(prefs.wallpaperParticles) }
    var scaleModeVal by remember { mutableStateOf(prefs.wallpaperScaleMode) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val uriStr = uri.toString()
            customUri = uriStr
            selectedType = WallpaperType.CUSTOM_IMAGE
            prefs.wallpaperCustomUri = uriStr
            prefs.wallpaperType = WallpaperType.CUSTOM_IMAGE
            Toast.makeText(context, "Custom wallpaper selected", Toast.LENGTH_SHORT).show()
        }
    }

    fun applySystemWallpaper(flag: Int, targetName: String) {
        scope.launch {
            val success = withContext(Dispatchers.IO) {
                try {
                    val wm = WallpaperManager.getInstance(context)
                    val bmp = if (selectedType == WallpaperType.CUSTOM_IMAGE && !customUri.isNullOrBlank()) {
                        val stream = context.contentResolver.openInputStream(Uri.parse(customUri))
                        BitmapFactory.decodeStream(stream)
                    } else {
                        BitmapFactory.decodeResource(context.resources, R.drawable.twh_org_default_wallpaper)
                    }
                    if (bmp != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            wm.setBitmap(bmp, null, true, flag)
                        } else {
                            wm.setBitmap(bmp)
                        }
                        true
                    } else false
                } catch (e: Exception) {
                    false
                }
            }

            if (success) {
                Toast.makeText(context, "$targetName wallpaper applied successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Applied to Launcher Home screen", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.backgroundDark)
            .padding(top = 36.dp, start = 16.dp, end = 16.dp, bottom = 12.dp)
    ) {
        // Top App Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("wallpaper_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = theme.primaryNeon
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "TWH WALLPAPER STUDIO",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = theme.primaryNeon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "4K CYBER SECURITY THEME SYSTEM",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(theme.primaryNeon.copy(alpha = 0.2f))
                    .border(1.dp, theme.primaryNeon, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "ACTIVE",
                    color = theme.primaryNeon,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Live Preview Card with Mocked Home Screen Overlays
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.5.dp, theme.borderNeon, RoundedCornerShape(16.dp))
            ) {
                // Background Preview
                when (selectedType) {
                    WallpaperType.DEFAULT_TWH -> {
                        Image(
                            painter = painterResource(id = R.drawable.twh_org_default_wallpaper),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    WallpaperType.CUSTOM_IMAGE -> {
                        if (!customUri.isNullOrBlank()) {
                            AsyncImage(
                                model = customUri,
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.twh_org_default_wallpaper),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(theme.cardSurfaceVariant, theme.backgroundDark)
                                    )
                                )
                        )
                    }
                }

                // Dark overlay preview
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = darkOverlayVal / 100f))
                )

                // Mock Clock & Status on Preview
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "23:45",
                            color = Color.White,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = androidx.compose.material3.MaterialTheme.typography.displayLarge.fontFamily
                        )
                        Text(
                            text = "WEDNESDAY, 05 NOV • NEW DELHI 28°C",
                            color = theme.textSecondary,
                            fontSize = 9.sp
                        )
                    }

                    // TWH ORG Badge on Preview
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .border(1.dp, theme.primaryNeon, RoundedCornerShape(6.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = selectedType.title.uppercase(),
                            color = theme.primaryNeon,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Carousel of 9 Wallpapers
            Text(
                text = "WALLPAPER SELECTION (9 MODES)",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                color = theme.primaryNeon,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                WallpaperType.values().forEach { type ->
                    val isChosen = selectedType == type
                    Column(
                        modifier = Modifier
                            .width(105.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isChosen) theme.cardSurfaceVariant else theme.cardSurface)
                            .border(
                                1.5.dp,
                                if (isChosen) theme.primaryNeon else theme.borderNeon.copy(alpha = 0.3f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                selectedType = type
                                prefs.wallpaperType = type
                            }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black),
                            contentAlignment = Alignment.Center
                        ) {
                            if (type == WallpaperType.DEFAULT_TWH) {
                                Image(
                                    painter = painterResource(id = R.drawable.twh_org_default_wallpaper),
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = if (type == WallpaperType.CUSTOM_IMAGE) Icons.Default.AddPhotoAlternate else Icons.Default.Image,
                                    contentDescription = null,
                                    tint = if (isChosen) theme.primaryNeon else theme.textSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = type.title,
                            color = if (isChosen) theme.primaryNeon else theme.textPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }

            // Gallery Import Button
            Button(
                onClick = {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("import_gallery_wallpaper_button"),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = theme.cardSurfaceVariant,
                    contentColor = theme.primaryNeon
                )
            ) {
                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("IMPORT CUSTOM PHOTO FROM GALLERY", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }

            // Customization Sliders & Switches
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(theme.cardSurface)
                    .border(1.dp, theme.borderNeon.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "DISPLAY CALIBRATION & FILTERS",
                    color = theme.primaryNeon,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )

                // Dark Overlay Slider
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("DARK OVERLAY (READABILITY)", color = theme.textPrimary, fontSize = 11.sp)
                        Text("$darkOverlayVal%", color = theme.primaryNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = darkOverlayVal.toFloat(),
                        onValueChange = {
                            darkOverlayVal = it.toInt()
                            prefs.wallpaperDarkOverlay = it.toInt()
                        },
                        valueRange = 0f..80f,
                        colors = SliderDefaults.colors(thumbColor = theme.primaryNeon, activeTrackColor = theme.primaryNeon)
                    )
                }

                // Blur Intensity Slider
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("BLUR INTENSITY", color = theme.textPrimary, fontSize = 11.sp)
                        Text("${"%.1f".format(blurVal)} dp", color = theme.primaryNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = blurVal,
                        onValueChange = {
                            blurVal = it
                            prefs.wallpaperBlurRadius = it
                        },
                        valueRange = 0f..25f,
                        colors = SliderDefaults.colors(thumbColor = theme.primaryNeon, activeTrackColor = theme.primaryNeon)
                    )
                }

                // Brightness Slider
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("BRIGHTNESS ADJUSTMENT", color = theme.textPrimary, fontSize = 11.sp)
                        Text("${"%.2f".format(brightnessVal)}", color = theme.primaryNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = brightnessVal,
                        onValueChange = {
                            brightnessVal = it
                            prefs.wallpaperBrightness = it
                        },
                        valueRange = -0.5f..0.5f,
                        colors = SliderDefaults.colors(thumbColor = theme.primaryNeon, activeTrackColor = theme.primaryNeon)
                    )
                }

                // Contrast Slider
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("CONTRAST ADJUSTMENT", color = theme.textPrimary, fontSize = 11.sp)
                        Text("${"%.2f".format(contrastVal)}", color = theme.primaryNeon, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Slider(
                        value = contrastVal,
                        onValueChange = {
                            contrastVal = it
                            prefs.wallpaperContrast = it
                        },
                        valueRange = 0.5f..1.5f,
                        colors = SliderDefaults.colors(thumbColor = theme.primaryNeon, activeTrackColor = theme.primaryNeon)
                    )
                }

                // Parallax Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("PARALLAX MOTION EFFECT", color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Subtle reactive depth motion on swipe", color = theme.textSecondary, fontSize = 9.sp)
                    }
                    Switch(
                        checked = parallaxVal,
                        onCheckedChange = {
                            parallaxVal = it
                            prefs.wallpaperParallax = it
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = theme.primaryNeon, checkedTrackColor = theme.primaryNeon.copy(alpha = 0.4f))
                    )
                }

                // Animated Particles Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("ANIMATED CYBER PARTICLES", color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Floating holographic energy embers", color = theme.textSecondary, fontSize = 9.sp)
                    }
                    Switch(
                        checked = particlesVal,
                        onCheckedChange = {
                            particlesVal = it
                            prefs.wallpaperParticles = it
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = theme.primaryNeon, checkedTrackColor = theme.primaryNeon.copy(alpha = 0.4f))
                    )
                }

                // Wallpaper Scaling Mode
                Text("WALLPAPER SCALING", color = theme.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    WallpaperScaleMode.values().forEach { mode ->
                        val isChosen = scaleModeVal == mode
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (isChosen) theme.primaryNeon else theme.cardSurfaceVariant)
                                .border(1.dp, theme.borderNeon, RoundedCornerShape(6.dp))
                                .clickable {
                                    scaleModeVal = mode
                                    prefs.wallpaperScaleMode = mode
                                }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(mode.name, color = if (isChosen) Color.Black else theme.textPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Apply System Wallpaper Buttons
            Text(
                text = "SYSTEM WALLPAPER APPLICATION",
                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                color = theme.primaryNeon,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Apply Home Screen
                Button(
                    onClick = {
                        applySystemWallpaper(WallpaperManager.FLAG_SYSTEM, "Home Screen")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("apply_home_wallpaper_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primaryNeon, contentColor = Color.Black)
                ) {
                    Text("SET HOME", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                // Apply Lock Screen
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            applySystemWallpaper(WallpaperManager.FLAG_LOCK, "Lock Screen")
                        } else {
                            applySystemWallpaper(WallpaperManager.FLAG_SYSTEM, "System")
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("apply_lock_wallpaper_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.secondaryNeon, contentColor = Color.Black)
                ) {
                    Text("SET LOCK", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                // Apply Both
                Button(
                    onClick = {
                        val bothFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                            WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                        } else {
                            WallpaperManager.FLAG_SYSTEM
                        }
                        applySystemWallpaper(bothFlag, "Home & Lock")
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .testTag("apply_both_wallpaper_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.cardSurfaceVariant, contentColor = theme.textPrimary)
                ) {
                    Text("SET BOTH", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}
