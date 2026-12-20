package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import com.example.model.AppCategory
import com.example.model.AppEntry
import com.example.model.LUMA_SETTINGS_PACKAGE
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class InstalledAppsRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager

    suspend fun loadLaunchableApps(): List<AppEntry> = withContext(Dispatchers.IO) {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        val myPkg = context.packageName
        val seenPackages = mutableSetOf<String>()
        val result = mutableListOf<AppEntry>()

        for (info in resolveInfos) {
            val activityInfo = info.activityInfo ?: continue
            val pkg = activityInfo.packageName
            if (pkg == myPkg || !seenPackages.add(pkg)) continue

            val label = info.loadLabel(pm)?.toString()?.trim().orEmpty().ifEmpty { pkg }
            val drawable = runCatching { info.loadIcon(pm) }.getOrNull()
            val appInfo = activityInfo.applicationInfo
            val isSystem = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            val category = classifyApp(pkg, label, appInfo)

            result.add(
                AppEntry(
                    packageName = pkg,
                    activityName = activityInfo.name,
                    label = label,
                    category = category,
                    iconDrawable = drawable,
                    isSystemApp = isSystem,
                ),
            )
        }

        // Add Luma Settings internal app icon so users can easily customize anytime
        result.add(
            AppEntry(
                packageName = LUMA_SETTINGS_PACKAGE,
                activityName = "Settings",
                label = "Luma",
                category = AppCategory.SYSTEM,
                iconDrawable = null,
                isSystemApp = true,
                isInternal = true,
            ),
        )

        result.sortedBy { it.label.lowercase() }
    }

    fun launchApp(entry: AppEntry): Boolean {
        if (entry.isInternal) return false
        return runCatching {
            val explicit = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(entry.packageName, entry.activityName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
            }
            if (explicit.resolveActivity(pm) != null) {
                context.startActivity(explicit)
                true
            } else {
                val fallback = pm.getLaunchIntentForPackage(entry.packageName)
                if (fallback != null) {
                    fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                    true
                } else {
                    false
                }
            }
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        if (packageName == LUMA_SETTINGS_PACKAGE) return
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun requestUninstall(packageName: String) {
        if (packageName == LUMA_SETTINGS_PACKAGE) return
        runCatching {
            val intent = Intent(Intent.ACTION_DELETE).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun classifyApp(
        pkg: String,
        label: String,
        appInfo: ApplicationInfo,
    ): AppCategory {
        val lower = "$pkg $label".lowercase()
        return when {
            lower.containsAny(
                "dialer", "phone", "telecom", "call", "messaging", "mms", "sms",
                "whatsapp", "telegram", "signal", "messenger", "viber", "imo", "discord", "contacts",
            ) -> AppCategory.COMMUNICATION

            lower.containsAny(
                "instagram", "facebook", "twitter", "x.", "tiktok", "snapchat",
                "reddit", "threads", "linkedin", "pinterest",
            ) -> AppCategory.SOCIAL

            lower.containsAny(
                "camera", "gallery", "photos", "youtube", "music", "spotify",
                "netflix", "video", "vlc", "media", "recorder", "sound", "podcast", "twitch",
            ) -> AppCategory.MEDIA

            lower.containsAny(
                "gmail", "mail", "email", "outlook", "calendar", "docs", "sheets",
                "slides", "drive", "note", "keep", "tasks", "todo", "office", "notion", "pdf",
            ) -> AppCategory.PRODUCTIVITY

            lower.containsAny(
                "chrome", "browser", "firefox", "opera", "brave", "calculator",
                "clock", "alarm", "weather", "maps", "navigation", "files", "documentsui",
                "downloads", "compass", "translate", "search",
            ) -> AppCategory.UTILITIES

            lower.containsAny("settings", "vending", "play store", "security", "systemui", "sim", "toolkit") ->
                AppCategory.SYSTEM

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> when (appInfo.category) {
                ApplicationInfo.CATEGORY_GAME -> AppCategory.GAMES
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE,
                -> AppCategory.MEDIA
                ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> AppCategory.PRODUCTIVITY
                ApplicationInfo.CATEGORY_MAPS -> AppCategory.UTILITIES
                else -> AppCategory.OTHER
            }

            else -> AppCategory.OTHER
        }
    }

    private fun String.containsAny(vararg needles: String): Boolean = needles.any { contains(it) }
}
