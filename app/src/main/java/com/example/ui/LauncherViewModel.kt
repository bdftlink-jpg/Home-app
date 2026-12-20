package com.example.ui

import android.app.Application
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DeviceStatusController
import com.example.data.InstalledAppsRepository
import com.example.data.LauncherPreferencesRepository
import com.example.model.ActiveOverlay
import com.example.model.AppCategory
import com.example.model.AppEntry
import com.example.model.FolderModel
import com.example.model.HomeSlot
import com.example.model.IconPackStyle
import com.example.model.IconTint
import com.example.model.LUMA_SETTINGS_PACKAGE
import com.example.model.LauncherSettings
import com.example.model.LauncherUiState
import com.example.model.WallpaperOption
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appsRepo = InstalledAppsRepository(application)
    private val prefsRepo = LauncherPreferencesRepository(application)
    private val deviceController = DeviceStatusController(application)

    private val _uiState = MutableStateFlow(
        LauncherUiState(
            settings = prefsRepo.loadSettings(),
            hiddenPackages = prefsRepo.loadHiddenPackages(),
            deviceStatus = deviceController.snapshot(0.72f),
        ),
    )
    val uiState: StateFlow<LauncherUiState> = _uiState.asStateFlow()

    init {
        refreshApps()
    }

    fun refreshApps() {
        viewModelScope.launch {
            val loaded = appsRepo.loadLaunchableApps()
            val installedSet = loaded.map { it.packageName }.toSet()
            val hidden = prefsRepo.loadHiddenPackages().intersect(installedSet)

            val savedDock = prefsRepo.loadDockPackages()
                ?.filter { it in installedSet && it !in hidden }
                ?.distinct()
                ?.take(4)

            val dock = if (!savedDock.isNullOrEmpty()) {
                savedDock
            } else {
                buildDefaultDock(loaded, hidden).also { prefsRepo.saveDockPackages(it) }
            }

            val savedFolders = prefsRepo.loadFolders()
                ?.map { folder ->
                    folder.copy(packageNames = folder.packageNames.filter { it in installedSet && it !in hidden })
                }
                ?.filter { it.packageNames.isNotEmpty() }

            val folders: List<FolderModel>
            val homeSlots: List<HomeSlot>

            val savedSlots = prefsRepo.loadHomeSlots()
            if (savedSlots != null && savedFolders != null) {
                folders = savedFolders
                val folderIds = folders.map { it.id }.toSet()
                val folderedPkgs = folders.flatMap { it.packageNames }.toSet()

                val validExisting = savedSlots.filter { slot ->
                    when (slot) {
                        is HomeSlot.AppSlot ->
                            slot.packageName in installedSet &&
                                slot.packageName !in hidden &&
                                slot.packageName !in dock &&
                                slot.packageName !in folderedPkgs
                        is HomeSlot.FolderSlot -> slot.folderId in folderIds
                    }
                }
                val alreadyPlacedPkgs = validExisting
                    .filterIsInstance<HomeSlot.AppSlot>()
                    .map { it.packageName }
                    .toSet()

                val newlyInstalled = loaded
                    .map { it.packageName }
                    .filter {
                        it !in dock &&
                            it !in hidden &&
                            it !in folderedPkgs &&
                            it !in alreadyPlacedPkgs
                    }
                    .map { HomeSlot.AppSlot(it) }

                homeSlots = validExisting + newlyInstalled
            } else {
                val generated = buildSmartDefaultLayout(loaded, dock, hidden)
                folders = generated.first
                homeSlots = generated.second
                prefsRepo.saveFolders(folders)
                prefsRepo.saveHomeSlots(homeSlots)
            }

            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    allApps = loaded,
                    dockPackages = dock,
                    folders = folders,
                    homeSlots = homeSlots,
                    hiddenPackages = hidden,
                    deviceStatus = deviceController.snapshot(state.deviceStatus.screenBrightness),
                )
            }
        }
    }

    fun refreshDeviceStatus() {
        _uiState.update { state ->
            state.copy(
                deviceStatus = deviceController.snapshot(state.deviceStatus.screenBrightness),
            )
        }
    }

    fun onAppClick(entry: AppEntry) {
        if (_uiState.value.isEditMode) return
        if (entry.packageName == LUMA_SETTINGS_PACKAGE) {
            openOverlay(ActiveOverlay.Settings)
            return
        }
        val launched = appsRepo.launchApp(entry)
        if (!launched) {
            showToast("Unable to open ${entry.label}")
        } else if (_uiState.value.activeOverlay != ActiveOverlay.None) {
            closeOverlay()
        }
    }

    fun openOverlay(overlay: ActiveOverlay) {
        if (overlay == ActiveOverlay.ControlCenter || overlay == ActiveOverlay.Settings) {
            refreshDeviceStatus()
        }
        _uiState.update {
            it.copy(
                activeOverlay = overlay,
                searchQuery = if (overlay == ActiveOverlay.Spotlight) "" else it.searchQuery,
            )
        }
    }

    fun closeOverlay() {
        _uiState.update { it.copy(activeOverlay = ActiveOverlay.None, searchQuery = "") }
    }

    fun setEditMode(enabled: Boolean) {
        _uiState.update {
            it.copy(
                isEditMode = enabled,
                activeOverlay = if (enabled) ActiveOverlay.None else it.activeOverlay,
            )
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun updateLibrarySearchQuery(query: String) {
        _uiState.update { it.copy(librarySearchQuery = query) }
    }

    fun updateIconStyle(style: IconPackStyle) {
        updateSettings { it.copy(iconStyle = style) }
    }

    fun updateIconTint(tint: IconTint) {
        updateSettings { it.copy(iconTint = tint, iconStyle = IconPackStyle.TINTED_FROST) }
    }

    fun updateWallpaper(option: WallpaperOption, customUri: String? = null) {
        updateSettings {
            it.copy(
                wallpaper = option,
                customWallpaperUri = if (option == WallpaperOption.CUSTOM) customUri ?: it.customWallpaperUri else it.customWallpaperUri,
            )
        }
    }

    fun updateGridColumns(columns: Int) {
        updateSettings { it.copy(gridColumns = columns.coerceIn(4, 5)) }
    }

    fun updateIconScale(scale: Float) {
        updateSettings { it.copy(iconScale = scale.coerceIn(0.84f, 1.14f)) }
    }

    fun toggleShowLabels() = updateSettings { it.copy(showLabels = !it.showLabels) }
    fun toggleShowBadges() = updateSettings { it.copy(showBadges = !it.showBadges) }
    fun toggleParallax() = updateSettings { it.copy(wallpaperParallax = !it.wallpaperParallax) }
    fun toggleJiggle() = updateSettings { it.copy(jiggleEnabled = !it.jiggleEnabled) }

    fun toggleFlashlight() {
        val ok = deviceController.toggleFlashlight()
        if (!ok) {
            showToast("Flashlight unavailable on this device")
        }
        refreshDeviceStatus()
    }

    fun setMusicVolume(volume: Int) {
        deviceController.setMusicVolume(volume)
        _uiState.update { state ->
            state.copy(deviceStatus = state.deviceStatus.copy(musicVolume = volume.coerceIn(0, state.deviceStatus.maxMusicVolume)))
        }
    }

    fun setScreenBrightness(fraction: Float) {
        val clamped = fraction.coerceIn(0.08f, 1f)
        _uiState.update { state ->
            state.copy(deviceStatus = state.deviceStatus.copy(screenBrightness = clamped))
        }
    }

    fun openDefaultHomePicker() {
        deviceController.openDefaultHomePicker()
    }

    fun openSystemAction(action: String) {
        deviceController.openSystemAction(action)
    }

    fun openAppInfo(packageName: String) {
        closeOverlay()
        appsRepo.openAppInfo(packageName)
    }

    fun requestUninstall(packageName: String) {
        closeOverlay()
        appsRepo.requestUninstall(packageName)
    }

    fun togglePinToDock(packageName: String) {
        val state = _uiState.value
        val currentDock = state.dockPackages.toMutableList()
        val currentSlots = state.homeSlots.toMutableList()

        if (packageName in currentDock) {
            currentDock.remove(packageName)
            if (currentSlots.none { it is HomeSlot.AppSlot && it.packageName == packageName }) {
                currentSlots.add(0, HomeSlot.AppSlot(packageName))
            }
            showToast("Removed from Dock")
        } else {
            if (currentDock.size >= 4) {
                val displaced = currentDock.removeAt(currentDock.lastIndex)
                if (currentSlots.none { it is HomeSlot.AppSlot && it.packageName == displaced }) {
                    currentSlots.add(0, HomeSlot.AppSlot(displaced))
                }
            }
            currentDock.add(packageName)
            currentSlots.removeAll { it is HomeSlot.AppSlot && it.packageName == packageName }
            showToast("Pinned to Dock")
        }

        prefsRepo.saveDockPackages(currentDock)
        prefsRepo.saveHomeSlots(currentSlots)
        _uiState.update {
            it.copy(
                dockPackages = currentDock,
                homeSlots = currentSlots,
                activeOverlay = ActiveOverlay.None,
            )
        }
    }

    fun hideApp(packageName: String) {
        if (packageName == LUMA_SETTINGS_PACKAGE) {
            showToast("Luma Settings cannot be hidden")
            return
        }
        val state = _uiState.value
        val newHidden = state.hiddenPackages + packageName
        val newDock = state.dockPackages.filterNot { it == packageName }
        val newFolders = state.folders
            .map { f -> f.copy(packageNames = f.packageNames.filterNot { it == packageName }) }
            .filter { it.packageNames.isNotEmpty() }
        val validFolderIds = newFolders.map { it.id }.toSet()
        val newSlots = state.homeSlots.filterNot {
            (it is HomeSlot.AppSlot && it.packageName == packageName) ||
                (it is HomeSlot.FolderSlot && it.folderId !in validFolderIds)
        }

        prefsRepo.saveHiddenPackages(newHidden)
        prefsRepo.saveDockPackages(newDock)
        prefsRepo.saveFolders(newFolders)
        prefsRepo.saveHomeSlots(newSlots)

        _uiState.update {
            it.copy(
                hiddenPackages = newHidden,
                dockPackages = newDock,
                folders = newFolders,
                homeSlots = newSlots,
                activeOverlay = ActiveOverlay.None,
                toastMessage = "Hidden. Restore anytime in Luma Settings",
            )
        }
    }

    fun unhideApp(packageName: String) {
        val state = _uiState.value
        val newHidden = state.hiddenPackages - packageName
        val newSlots = state.homeSlots + HomeSlot.AppSlot(packageName)
        prefsRepo.saveHiddenPackages(newHidden)
        prefsRepo.saveHomeSlots(newSlots)
        _uiState.update {
            it.copy(
                hiddenPackages = newHidden,
                homeSlots = newSlots,
                toastMessage = "App restored to Home Screen",
            )
        }
    }

    fun moveSlot(slotKey: String, delta: Int) {
        val slots = _uiState.value.homeSlots.toMutableList()
        val idx = slots.indexOfFirst { it.stableKey == slotKey }
        if (idx == -1) return
        val target = (idx + delta).coerceIn(0, slots.lastIndex)
        if (target == idx) return
        val item = slots.removeAt(idx)
        slots.add(target, item)
        prefsRepo.saveHomeSlots(slots)
        _uiState.update { it.copy(homeSlots = slots, activeOverlay = ActiveOverlay.None) }
    }

    fun moveAppToFolder(packageName: String, folderId: String?) {
        val state = _uiState.value
        val newSlots = state.homeSlots.toMutableList()
        val newFolders = state.folders.toMutableList()
        val newDock = state.dockPackages.filterNot { it == packageName }

        newSlots.removeAll { it is HomeSlot.AppSlot && it.packageName == packageName }

        if (folderId == null) {
            val id = "folder_${UUID.randomUUID().toString().take(8)}"
            val appEntry = state.allApps.firstOrNull { it.packageName == packageName }
            val name = appEntry?.category?.title ?: "Folder"
            newFolders.add(FolderModel(id = id, name = name, packageNames = listOf(packageName)))
            newSlots.add(HomeSlot.FolderSlot(id))
            showToast("Created $name folder")
        } else {
            val idx = newFolders.indexOfFirst { it.id == folderId }
            if (idx != -1) {
                val target = newFolders[idx]
                if (packageName !in target.packageNames) {
                    newFolders[idx] = target.copy(packageNames = target.packageNames + packageName)
                }
                showToast("Added to ${target.name}")
            }
        }

        prefsRepo.saveDockPackages(newDock)
        prefsRepo.saveFolders(newFolders)
        prefsRepo.saveHomeSlots(newSlots)
        _uiState.update {
            it.copy(
                dockPackages = newDock,
                folders = newFolders,
                homeSlots = newSlots,
                activeOverlay = ActiveOverlay.None,
            )
        }
    }

    fun removeAppFromFolder(folderId: String, packageName: String) {
        val state = _uiState.value
        val newFolders = state.folders.mapNotNull { folder ->
            if (folder.id != folderId) {
                folder
            } else {
                val remaining = folder.packageNames.filterNot { it == packageName }
                if (remaining.isEmpty()) null else folder.copy(packageNames = remaining)
            }
        }
        val validIds = newFolders.map { it.id }.toSet()
        val newSlots = state.homeSlots
            .filterNot { it is HomeSlot.FolderSlot && it.folderId !in validIds }
            .toMutableList()
        if (newSlots.none { it is HomeSlot.AppSlot && it.packageName == packageName }) {
            newSlots.add(HomeSlot.AppSlot(packageName))
        }

        prefsRepo.saveFolders(newFolders)
        prefsRepo.saveHomeSlots(newSlots)
        _uiState.update {
            it.copy(
                folders = newFolders,
                homeSlots = newSlots,
                activeOverlay = if (folderId in validIds) it.activeOverlay else ActiveOverlay.None,
            )
        }
    }

    fun renameFolder(folderId: String, newName: String) {
        val trimmed = newName.trim().ifEmpty { "Folder" }
        val newFolders = _uiState.value.folders.map {
            if (it.id == folderId) it.copy(name = trimmed) else it
        }
        prefsRepo.saveFolders(newFolders)
        _uiState.update { it.copy(folders = newFolders) }
    }

    fun resetLayout() {
        prefsRepo.clearLayout()
        refreshApps()
        closeOverlay()
        showToast("Home layout restored")
    }

    fun openQuickSettingsConnectivity() = deviceController.openSystemAction(Settings.ACTION_WIFI_SETTINGS)
    fun openBluetoothSettings() = deviceController.openSystemAction(Settings.ACTION_BLUETOOTH_SETTINGS)
    fun openAirplaneSettings() = deviceController.openSystemAction(Settings.ACTION_AIRPLANE_MODE_SETTINGS)
    fun openSoundSettings() = deviceController.openSystemAction(Settings.ACTION_SOUND_SETTINGS)
    fun openDisplaySettings() = deviceController.openSystemAction(Settings.ACTION_DISPLAY_SETTINGS)
    fun openBatterySettings() = deviceController.openSystemAction(Settings.ACTION_BATTERY_SAVER_SETTINGS)
    fun openSystemSettings() = deviceController.openSystemAction(Settings.ACTION_SETTINGS)

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    private fun updateSettings(transform: (LauncherSettings) -> LauncherSettings) {
        val next = transform(_uiState.value.settings)
        prefsRepo.saveSettings(next)
        _uiState.update { it.copy(settings = next) }
    }

    private fun buildDefaultDock(apps: List<AppEntry>, hidden: Set<String>): List<String> {
        val candidates = apps.filter { it.packageName !in hidden && !it.isInternal }
        val priorities = listOf(
            listOf("dialer", "phone", "telecom"),
            listOf("messaging", "mms", "sms", "messages"),
            listOf("chrome", "browser", "firefox"),
            listOf("camera"),
        )
        val picked = mutableListOf<String>()
        for (keywords in priorities) {
            val match = candidates.firstOrNull { app ->
                app.packageName !in picked &&
                    keywords.any { kw -> "${app.packageName} ${app.label}".lowercase().contains(kw) }
            }
            if (match != null) picked.add(match.packageName)
        }
        for (app in candidates) {
            if (picked.size >= 4) break
            if (app.packageName !in picked) picked.add(app.packageName)
        }
        return picked
    }

    private fun buildSmartDefaultLayout(
        apps: List<AppEntry>,
        dock: List<String>,
        hidden: Set<String>,
    ): Pair<List<FolderModel>, List<HomeSlot>> {
        val dockSet = dock.toSet()
        val remaining = apps.filter { it.packageName !in dockSet && it.packageName !in hidden }

        val folders = mutableListOf<FolderModel>()
        val usedInFolders = mutableSetOf<String>()

        val utilityApps = remaining.filter {
            !it.isInternal && it.category == AppCategory.UTILITIES
        }
        if (utilityApps.size >= 3) {
            val chosen = utilityApps.take(6).map { it.packageName }
            folders.add(FolderModel(id = "folder_essentials", name = "Utilities", packageNames = chosen))
            usedInFolders.addAll(chosen)
        }

        val mediaApps = remaining.filter {
            !it.isInternal && it.packageName !in usedInFolders && it.category == AppCategory.MEDIA
        }
        if (mediaApps.size >= 3) {
            val chosen = mediaApps.take(6).map { it.packageName }
            folders.add(FolderModel(id = "folder_media", name = "Media", packageNames = chosen))
            usedInFolders.addAll(chosen)
        }

        val slots = mutableListOf<HomeSlot>()
        // Prioritize Luma Settings right on page 0 for effortless icon pack switching
        remaining.firstOrNull { it.packageName == LUMA_SETTINGS_PACKAGE }?.let {
            slots.add(HomeSlot.AppSlot(it.packageName))
        }
        // Individual apps first (popular categories first)
        val priorityOrder = listOf(
            AppCategory.COMMUNICATION,
            AppCategory.MEDIA,
            AppCategory.PRODUCTIVITY,
            AppCategory.SYSTEM,
            AppCategory.SOCIAL,
            AppCategory.UTILITIES,
            AppCategory.GAMES,
            AppCategory.OTHER,
        )
        val sortedApps = remaining
            .filter { !it.isInternal && it.packageName !in usedInFolders }
            .sortedBy { priorityOrder.indexOf(it.category).takeIf { i -> i >= 0 } ?: 99 }

        sortedApps.forEach { slots.add(HomeSlot.AppSlot(it.packageName)) }
        folders.forEach { slots.add(HomeSlot.FolderSlot(it.id)) }

        return folders to slots
    }
}
