package com.example.data

import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppItem(
    val label: String,
    val packageName: String,
    val activityName: String,
    val icon: Drawable?,
    val isFavorite: Boolean = false,
    val isHidden: Boolean = false,
    val isSystemApp: Boolean = false,
    val category: AppCategory = AppCategory.USER
)

enum class AppCategory(val title: String) {
    ALL("ALL"),
    USER("USER"),
    SYSTEM("SYSTEM"),
    TOOLS("TOOLS / CYBER"),
    FAVORITES("FAVORITES")
}

object AppRepository {
    suspend fun getInstalledApps(
        context: Context,
        favoritePackages: Set<String>,
        hiddenPackages: Set<String>
    ): List<AppItem> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        val resolveInfos = try {
            pm.queryIntentActivities(intent, 0)
        } catch (e: Exception) {
            emptyList()
        }

        val appList = mutableListOf<AppItem>()
        for (resolveInfo in resolveInfos) {
            val pkg = resolveInfo.activityInfo.packageName
            val label = try {
                resolveInfo.loadLabel(pm).toString()
            } catch (e: Exception) {
                pkg
            }
            val activityName = resolveInfo.activityInfo.name
            val icon = try {
                resolveInfo.loadIcon(pm)
            } catch (e: Exception) {
                null
            }

            val appInfo = try {
                pm.getApplicationInfo(pkg, 0)
            } catch (e: Exception) {
                null
            }

            val isSystem = (appInfo != null) &&
                    ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0 ||
                     (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0)

            val isFavorite = favoritePackages.contains(pkg)
            val isHidden = hiddenPackages.contains(pkg)

            val category = when {
                isFavorite -> AppCategory.FAVORITES
                pkg.contains("termux", ignoreCase = true) ||
                pkg.contains("security", ignoreCase = true) ||
                pkg.contains("settings", ignoreCase = true) ||
                pkg.contains("terminal", ignoreCase = true) ||
                pkg.contains("network", ignoreCase = true) ||
                label.contains("Termux", ignoreCase = true) ||
                label.contains("Settings", ignoreCase = true) -> AppCategory.TOOLS
                isSystem -> AppCategory.SYSTEM
                else -> AppCategory.USER
            }

            appList.add(
                AppItem(
                    label = label,
                    packageName = pkg,
                    activityName = activityName,
                    icon = icon,
                    isFavorite = isFavorite,
                    isHidden = isHidden,
                    isSystemApp = isSystem,
                    category = category
                )
            )
        }

        appList.sortedBy { it.label.lowercase() }
    }

    fun launchApp(context: Context, packageName: String): Boolean {
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        try {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback
        }
    }

    fun requestUninstall(context: Context, packageName: String) {
        try {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.parse("package:$packageName")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // Ignored
        }
    }
}
