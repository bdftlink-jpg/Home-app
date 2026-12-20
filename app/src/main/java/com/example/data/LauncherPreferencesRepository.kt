package com.example.data

import android.content.Context
import com.example.model.FolderModel
import com.example.model.HomeSlot
import com.example.model.IconPackStyle
import com.example.model.IconTint
import com.example.model.LauncherSettings
import com.example.model.WallpaperOption
import org.json.JSONArray
import org.json.JSONObject

class LauncherPreferencesRepository(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadSettings(): LauncherSettings {
        val style = runCatching {
            IconPackStyle.valueOf(prefs.getString(KEY_ICON_STYLE, IconPackStyle.CLASSIC.name)!!)
        }.getOrDefault(IconPackStyle.CLASSIC)
        val tint = runCatching {
            IconTint.valueOf(prefs.getString(KEY_ICON_TINT, IconTint.SKY.name)!!)
        }.getOrDefault(IconTint.SKY)
        val wallpaper = runCatching {
            WallpaperOption.valueOf(prefs.getString(KEY_WALLPAPER, WallpaperOption.AURORA.name)!!)
        }.getOrDefault(WallpaperOption.AURORA)

        return LauncherSettings(
            iconStyle = style,
            iconTint = tint,
            wallpaper = wallpaper,
            customWallpaperUri = prefs.getString(KEY_CUSTOM_WALLPAPER_URI, null),
            gridColumns = prefs.getInt(KEY_GRID_COLUMNS, 4).coerceIn(4, 5),
            iconScale = prefs.getFloat(KEY_ICON_SCALE, 1.0f).coerceIn(0.84f, 1.14f),
            showLabels = prefs.getBoolean(KEY_SHOW_LABELS, true),
            showBadges = prefs.getBoolean(KEY_SHOW_BADGES, false),
            wallpaperParallax = prefs.getBoolean(KEY_PARALLAX, true),
            jiggleEnabled = prefs.getBoolean(KEY_JIGGLE, true),
        )
    }

    fun saveSettings(settings: LauncherSettings) {
        prefs.edit()
            .putString(KEY_ICON_STYLE, settings.iconStyle.name)
            .putString(KEY_ICON_TINT, settings.iconTint.name)
            .putString(KEY_WALLPAPER, settings.wallpaper.name)
            .putString(KEY_CUSTOM_WALLPAPER_URI, settings.customWallpaperUri)
            .putInt(KEY_GRID_COLUMNS, settings.gridColumns)
            .putFloat(KEY_ICON_SCALE, settings.iconScale)
            .putBoolean(KEY_SHOW_LABELS, settings.showLabels)
            .putBoolean(KEY_SHOW_BADGES, settings.showBadges)
            .putBoolean(KEY_PARALLAX, settings.wallpaperParallax)
            .putBoolean(KEY_JIGGLE, settings.jiggleEnabled)
            .apply()
    }

    fun loadDockPackages(): List<String>? {
        val raw = prefs.getString(KEY_DOCK, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { arr.getString(it) }
        }.getOrNull()
    }

    fun saveDockPackages(packages: List<String>) {
        val arr = JSONArray()
        packages.forEach { arr.put(it) }
        prefs.edit().putString(KEY_DOCK, arr.toString()).apply()
    }

    fun loadHiddenPackages(): Set<String> {
        val raw = prefs.getString(KEY_HIDDEN, null) ?: return emptySet()
        return runCatching {
            val arr = JSONArray(raw)
            buildSet {
                for (i in 0 until arr.length()) add(arr.getString(i))
            }
        }.getOrDefault(emptySet())
    }

    fun saveHiddenPackages(packages: Set<String>) {
        val arr = JSONArray()
        packages.forEach { arr.put(it) }
        prefs.edit().putString(KEY_HIDDEN, arr.toString()).apply()
    }

    fun loadFolders(): List<FolderModel>? {
        val raw = prefs.getString(KEY_FOLDERS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val pkgArr = obj.getJSONArray("packages")
                FolderModel(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    packageNames = List(pkgArr.length()) { j -> pkgArr.getString(j) },
                )
            }
        }.getOrNull()
    }

    fun saveFolders(folders: List<FolderModel>) {
        val arr = JSONArray()
        for (folder in folders) {
            val obj = JSONObject().apply {
                put("id", folder.id)
                put("name", folder.name)
                put("packages", JSONArray(folder.packageNames))
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_FOLDERS, arr.toString()).apply()
    }

    fun loadHomeSlots(): List<HomeSlot>? {
        val raw = prefs.getString(KEY_HOME_SLOTS, null) ?: return null
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    when (obj.getString("type")) {
                        "app" -> add(HomeSlot.AppSlot(obj.getString("id")))
                        "folder" -> add(HomeSlot.FolderSlot(obj.getString("id")))
                    }
                }
            }
        }.getOrNull()
    }

    fun saveHomeSlots(slots: List<HomeSlot>) {
        val arr = JSONArray()
        for (slot in slots) {
            val obj = JSONObject()
            when (slot) {
                is HomeSlot.AppSlot -> {
                    obj.put("type", "app")
                    obj.put("id", slot.packageName)
                }
                is HomeSlot.FolderSlot -> {
                    obj.put("type", "folder")
                    obj.put("id", slot.folderId)
                }
            }
            arr.put(obj)
        }
        prefs.edit().putString(KEY_HOME_SLOTS, arr.toString()).apply()
    }

    fun clearLayout() {
        prefs.edit()
            .remove(KEY_DOCK)
            .remove(KEY_HOME_SLOTS)
            .remove(KEY_FOLDERS)
            .remove(KEY_HIDDEN)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "luma_launcher_prefs"
        private const val KEY_ICON_STYLE = "icon_style"
        private const val KEY_ICON_TINT = "icon_tint"
        private const val KEY_WALLPAPER = "wallpaper"
        private const val KEY_CUSTOM_WALLPAPER_URI = "custom_wallpaper_uri"
        private const val KEY_GRID_COLUMNS = "grid_columns"
        private const val KEY_ICON_SCALE = "icon_scale"
        private const val KEY_SHOW_LABELS = "show_labels"
        private const val KEY_SHOW_BADGES = "show_badges"
        private const val KEY_PARALLAX = "parallax"
        private const val KEY_JIGGLE = "jiggle"
        private const val KEY_DOCK = "dock_packages"
        private const val KEY_HIDDEN = "hidden_packages"
        private const val KEY_FOLDERS = "folders"
        private const val KEY_HOME_SLOTS = "home_slots"
    }
}
