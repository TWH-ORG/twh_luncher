package com.example.appdrawer

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppCategory
import com.example.data.AppItem
import com.example.data.AppRepository
import com.example.data.LauncherPreferences
import com.example.ui.theme.LocalCyberTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AppDrawerScreen(
    prefs: LauncherPreferences,
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }
    val context = LocalContext.current
    val theme = LocalCyberTheme.current
    val scope = rememberCoroutineScope()

    var allApps by remember { mutableStateOf<List<AppItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(AppCategory.ALL) }
    var showHidden by remember { mutableStateOf(false) }

    var selectedAppForActions by remember { mutableStateOf<AppItem?>(null) }
    val sheetState = rememberModalBottomSheetState()

    fun reloadApps() {
        isLoading = true
        scope.launch {
            val favs = prefs.getFavoriteApps()
            val hidden = prefs.getHiddenApps()
            allApps = AppRepository.getInstalledApps(context, favs, hidden)
            isLoading = false
        }
    }

    LaunchedEffect(Unit) {
        reloadApps()
    }

    val filteredApps = remember(allApps, searchQuery, selectedCategory, showHidden) {
        allApps.filter { app ->
            val matchesSearch = app.label.contains(searchQuery, ignoreCase = true) ||
                    app.packageName.contains(searchQuery, ignoreCase = true)
            val matchesCategory = when (selectedCategory) {
                AppCategory.ALL -> true
                AppCategory.FAVORITES -> app.isFavorite
                AppCategory.USER -> !app.isSystemApp
                AppCategory.SYSTEM -> app.isSystemApp
                AppCategory.TOOLS -> app.category == AppCategory.TOOLS
            }
            val matchesHidden = showHidden || !app.isHidden
            matchesSearch && matchesCategory && matchesHidden
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.backgroundDark)
    ) {
        com.example.ui.components.TwhBrandWatermark(
            modifier = Modifier.align(Alignment.BottomCenter),
            heightDp = 130,
            alpha = 0.65f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 36.dp, start = 16.dp, end = 16.dp, bottom = 10.dp)
        ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("app_drawer_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = theme.primaryNeon
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text(
                        text = "APPLICATION DRAWER",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = theme.primaryNeon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${filteredApps.size} APPS INSTALLED",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary
                    )
                }
            }

            IconButton(onClick = { showHidden = !showHidden }) {
                Icon(
                    imageVector = if (showHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = "Toggle Hidden Apps",
                    tint = if (showHidden) theme.warningColor else theme.textSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("drawer_search_input"),
            placeholder = { Text("Filter applications...", color = theme.textSecondary.copy(alpha = 0.5f)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = theme.primaryNeon) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = theme.primaryNeon,
                unfocusedBorderColor = theme.borderNeon.copy(alpha = 0.4f),
                focusedTextColor = theme.textPrimary,
                unfocusedTextColor = theme.textPrimary
            ),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppCategory.values().forEach { cat ->
                val isSelected = selectedCategory == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isSelected) theme.primaryNeon else theme.cardSurface)
                        .border(1.dp, if (isSelected) theme.primaryNeon else theme.borderNeon.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .combinedClickable(onClick = { selectedCategory = cat })
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = cat.title,
                        color = if (isSelected) Color.Black else theme.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Apps Grid
        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = theme.primaryNeon)
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(prefs.gridColumns),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredApps, key = { it.packageName }) { app ->
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .combinedClickable(
                                onClick = { AppRepository.launchApp(context, app.packageName) },
                                onLongClick = { selectedAppForActions = app }
                            )
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // App Icon Box
                        Box(
                            modifier = Modifier
                                .size(prefs.iconSizeDp.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(theme.cardSurface)
                                .border(1.dp, theme.borderNeon.copy(alpha = 0.3f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (app.icon != null) {
                                val bmp = remember(app.packageName) { drawableToBitmap(app.icon) }
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = app.label,
                                        modifier = Modifier.size((prefs.iconSizeDp - 14).dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = app.label,
                            style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                            color = theme.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }
    }
    }

    // Long Press Actions Bottom Sheet
    selectedAppForActions?.let { app ->
        ModalBottomSheet(
            onDismissRequest = { selectedAppForActions = null },
            sheetState = sheetState,
            containerColor = theme.backgroundDark
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = app.label,
                    style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                    color = theme.primaryNeon,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = app.packageName,
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = theme.textSecondary
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Actions List
                Button(
                    onClick = {
                        AppRepository.launchApp(context, app.packageName)
                        selectedAppForActions = null
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.primaryNeon, contentColor = Color.Black)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("OPEN APPLICATION", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Favorite Toggle
                Button(
                    onClick = {
                        prefs.toggleFavorite(app.packageName)
                        reloadApps()
                        selectedAppForActions = null
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.cardSurface, contentColor = theme.textPrimary)
                ) {
                    Icon(
                        imageVector = if (app.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = theme.primaryNeon,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (app.isFavorite) "REMOVE FROM FAVORITES" else "PIN TO FAVORITES")
                }

                Spacer(modifier = Modifier.height(10.dp))

                // App Info Shortcut
                Button(
                    onClick = {
                        AppRepository.openAppInfo(context, app.packageName)
                        selectedAppForActions = null
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.cardSurface, contentColor = theme.textPrimary)
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = theme.accentGlow, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("SYSTEM APP INFO")
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Uninstall Shortcut
                Button(
                    onClick = {
                        AppRepository.requestUninstall(context, app.packageName)
                        selectedAppForActions = null
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = theme.alertRed.copy(alpha = 0.2f), contentColor = theme.alertRed)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = theme.alertRed, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("UNINSTALL APPLICATION", fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

private fun drawableToBitmap(drawable: Drawable): Bitmap? {
    return try {
        val width = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else 96
        val height = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else 96
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        bitmap
    } catch (e: Exception) {
        null
    }
}
