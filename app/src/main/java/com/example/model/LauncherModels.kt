package com.example.model

import android.graphics.drawable.Drawable
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.TintAmber
import com.example.ui.theme.TintAurora
import com.example.ui.theme.TintCoral
import com.example.ui.theme.TintMint
import com.example.ui.theme.TintSky
import com.example.ui.theme.TintViolet

const val LUMA_SETTINGS_PACKAGE = "internal.luma.settings"

enum class AppCategory(val title: String) {
    SOCIAL("Social"),
    COMMUNICATION("Connect"),
    MEDIA("Media & Photo"),
    PRODUCTIVITY("Productivity"),
    UTILITIES("Utilities"),
    GAMES("Games"),
    SYSTEM("System"),
    OTHER("Recently Added"),
}

enum class IconPackStyle(val label: String, val subtitle: String) {
    CLASSIC("Vibrant", "Rich glossy gradients"),
    DARK_GLASS("Dark", "Obsidian night icons"),
    TINTED_FROST("Tinted", "Monochrome frost glass"),
}

enum class IconTint(val label: String, val color: Color) {
    SKY("Sky", TintSky),
    AURORA("Aurora", TintAurora),
    CORAL("Coral", TintCoral),
    MINT("Mint", TintMint),
    AMBER("Amber", TintAmber),
    VIOLET("Violet", TintViolet),
}

enum class WallpaperOption(val label: String, val isLightBackdrop: Boolean) {
    AURORA("Aurora", false),
    DUSK("Amber Dusk", false),
    FROST("Frost Glass", true),
    CUSTOM("Custom Photo", false),
}

data class AppEntry(
    val packageName: String,
    val activityName: String,
    val label: String,
    val category: AppCategory,
    val iconDrawable: Drawable?,
    val isSystemApp: Boolean,
    val isInternal: Boolean = false,
)

data class FolderModel(
    val id: String,
    val name: String,
    val packageNames: List<String>,
)

sealed interface HomeSlot {
    val stableKey: String

    data class AppSlot(val packageName: String) : HomeSlot {
        override val stableKey: String = "app:$packageName"
    }

    data class FolderSlot(val folderId: String) : HomeSlot {
        override val stableKey: String = "folder:$folderId"
    }
}

data class LauncherSettings(
    val iconStyle: IconPackStyle = IconPackStyle.CLASSIC,
    val iconTint: IconTint = IconTint.SKY,
    val wallpaper: WallpaperOption = WallpaperOption.AURORA,
    val customWallpaperUri: String? = null,
    val gridColumns: Int = 4,
    val iconScale: Float = 1.0f,
    val showLabels: Boolean = true,
    val showBadges: Boolean = false,
    val wallpaperParallax: Boolean = true,
    val jiggleEnabled: Boolean = true,
)

data class DeviceStatus(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isWifiEnabled: Boolean = true,
    val isBluetoothOn: Boolean = false,
    val isAirplaneOn: Boolean = false,
    val ringerMode: Int = 2, // AudioManager.RINGER_MODE_NORMAL
    val nextAlarmText: String? = null,
    val isTorchOn: Boolean = false,
    val torchAvailable: Boolean = true,
    val musicVolume: Int = 8,
    val maxMusicVolume: Int = 15,
    val screenBrightness: Float = 0.72f,
    val isDefaultLauncher: Boolean = false,
)

sealed interface ActiveOverlay {
    data object None : ActiveOverlay
    data object Spotlight : ActiveOverlay
    data object ControlCenter : ActiveOverlay
    data object Settings : ActiveOverlay
    data class ExpandedFolder(val folderId: String) : ActiveOverlay
    data class ExpandedCategory(val category: AppCategory) : ActiveOverlay
    data class AppContextMenu(val packageName: String, val fromDock: Boolean) : ActiveOverlay
}

data class LauncherUiState(
    val isLoading: Boolean = true,
    val allApps: List<AppEntry> = emptyList(),
    val dockPackages: List<String> = emptyList(),
    val homeSlots: List<HomeSlot> = emptyList(),
    val folders: List<FolderModel> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val settings: LauncherSettings = LauncherSettings(),
    val deviceStatus: DeviceStatus = DeviceStatus(),
    val isEditMode: Boolean = false,
    val activeOverlay: ActiveOverlay = ActiveOverlay.None,
    val searchQuery: String = "",
    val librarySearchQuery: String = "",
    val toastMessage: String? = null,
)
