package com.example

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.model.ActiveOverlay
import com.example.model.HomeSlot
import com.example.model.WallpaperOption
import com.example.ui.LauncherViewModel
import com.example.ui.components.AppContextMenuOverlay
import com.example.ui.components.ControlCenterOverlay
import com.example.ui.components.ExpandedCategoryOverlay
import com.example.ui.components.ExpandedFolderOverlay
import com.example.ui.components.HomePagerContent
import com.example.ui.components.SearchPillAndDock
import com.example.ui.components.SettingsOverlay
import com.example.ui.components.SpotlightOverlay
import com.example.ui.theme.LumaHomeTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            LumaHomeTheme(darkTheme = true) {
                LumaLauncherRoot(
                    onApplyBrightness = { brightness ->
                        val lp = window.attributes
                        lp.screenBrightness = brightness
                        window.attributes = lp
                    },
                    onUpdateSystemBarTheme = { isLightBackdrop ->
                        enableEdgeToEdge(
                            statusBarStyle = if (isLightBackdrop) {
                                SystemBarStyle.light(
                                    android.graphics.Color.TRANSPARENT,
                                    android.graphics.Color.TRANSPARENT,
                                )
                            } else {
                                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                            },
                            navigationBarStyle = if (isLightBackdrop) {
                                SystemBarStyle.light(
                                    android.graphics.Color.TRANSPARENT,
                                    android.graphics.Color.TRANSPARENT,
                                )
                            } else {
                                SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                            },
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun LumaLauncherRoot(
    onApplyBrightness: (Float) -> Unit,
    onUpdateSystemBarTheme: (Boolean) -> Unit,
    viewModel: LauncherViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isLightWallpaper = state.settings.wallpaper.isLightBackdrop &&
        state.activeOverlay == ActiveOverlay.None

    LaunchedEffect(isLightWallpaper) {
        onUpdateSystemBarTheme(isLightWallpaper)
    }

    // Listen for real app installs/uninstalls so the launcher updates live
    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                viewModel.refreshApps()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addAction(Intent.ACTION_PACKAGE_CHANGED)
            addDataScheme("package")
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_EXPORTED,
        )
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    // Auto-clear transient toast banner
    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2600L)
            viewModel.clearToast()
        }
    }

    // Partition home slots into pages (Page 0 fits 2 rows below widgets, later pages fit full grid)
    val appByPackage = remember(state.allApps) {
        state.allApps.associateBy { it.packageName }
    }
    val folderById = remember(state.folders) {
        state.folders.associateBy { it.id }
    }
    val visibleApps = remember(state.allApps, state.hiddenPackages) {
        state.allApps.filter { it.packageName !in state.hiddenPackages }
    }
    val dockApps = remember(state.dockPackages, appByPackage) {
        state.dockPackages.mapNotNull { appByPackage[it] }
    }
    val hiddenApps = remember(state.allApps, state.hiddenPackages) {
        state.allApps.filter { it.packageName in state.hiddenPackages }
    }

    val pages = remember(state.homeSlots, state.settings.gridColumns) {
        val cols = state.settings.gridColumns
        val firstPageCapacity = cols * 3 // Widgets + 3 rows of squircle icons
        val otherPageCapacity = cols * 5
        val slots = state.homeSlots
        if (slots.isEmpty()) {
            listOf(emptyList())
        } else {
            val result = mutableListOf<List<HomeSlot>>()
            result.add(slots.take(firstPageCapacity))
            var idx = firstPageCapacity
            while (idx < slots.size) {
                result.add(slots.drop(idx).take(otherPageCapacity))
                idx += otherPageCapacity
            }
            result
        }
    }

    val totalPageCount = pages.size + 1 // +1 for App Library
    val pagerState = rememberPagerState(initialPage = 0) { totalPageCount }

    // Keep back button graceful inside the launcher
    BackHandler(enabled = state.activeOverlay != ActiveOverlay.None || state.isEditMode || pagerState.currentPage != 0) {
        when {
            state.activeOverlay != ActiveOverlay.None -> viewModel.closeOverlay()
            state.isEditMode -> viewModel.setEditMode(false)
            pagerState.currentPage != 0 -> scope.launch { pagerState.animateScrollToPage(0) }
        }
    }

    val hasOverlay = state.activeOverlay != ActiveOverlay.None
    val wallpaperScale by animateFloatAsState(
        targetValue = if (hasOverlay) 1.09f else if (state.isEditMode) 0.98f else 1.03f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "wp_scale",
    )
    val wallpaperBlur by animateDpAsState(
        targetValue = if (hasOverlay) 22.dp else 0.dp,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "wp_blur",
    )
    val homeContentScale by animateFloatAsState(
        targetValue = if (hasOverlay) 0.94f else 1f,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow),
        label = "home_scale",
    )
    val parallaxOffset = if (state.settings.wallpaperParallax && totalPageCount > 1) {
        val progress = (pagerState.currentPage + pagerState.currentPageOffsetFraction) / (totalPageCount - 1).coerceAtLeast(1)
        (0.5f - progress) * 44f
    } else {
        0f
    }

    var dragAccum by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B16)),
    ) {
        // Full-bleed Wallpaper Layer with Parallax & Overlay Blur
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = wallpaperScale
                    scaleY = wallpaperScale
                    translationX = parallaxOffset
                }
                .blur(wallpaperBlur),
        ) {
            when (state.settings.wallpaper) {
                WallpaperOption.AURORA -> Image(
                    painter = painterResource(R.drawable.img_wallpaper_aurora),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                WallpaperOption.DUSK -> Image(
                    painter = painterResource(R.drawable.img_wallpaper_dusk),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                WallpaperOption.FROST -> Image(
                    painter = painterResource(R.drawable.img_wallpaper_frost),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                WallpaperOption.CUSTOM -> {
                    if (state.settings.customWallpaperUri != null) {
                        AsyncImage(
                            model = state.settings.customWallpaperUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Image(
                            painter = painterResource(R.drawable.img_wallpaper_aurora),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }

            // Subtle readability scrim at top & bottom edges
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = if (state.settings.wallpaper.isLightBackdrop) {
                                listOf(
                                    Color.White.copy(alpha = 0.22f),
                                    Color.Transparent,
                                    Color.White.copy(alpha = 0.16f),
                                )
                            } else {
                                listOf(
                                    Color.Black.copy(alpha = 0.34f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.36f),
                                )
                            },
                        ),
                    ),
            )
        }

        // Main Interactive Home Surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = homeContentScale
                    scaleY = homeContentScale
                }
                .pointerInput(hasOverlay, state.isEditMode) {
                    if (!hasOverlay && !state.isEditMode) {
                        detectVerticalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onDragEnd = {
                                if (dragAccum > 130f) {
                                    viewModel.openOverlay(ActiveOverlay.Spotlight)
                                }
                                dragAccum = 0f
                            },
                            onVerticalDrag = { _, dragAmount ->
                                dragAccum += dragAmount
                            },
                        )
                    }
                },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding(),
            ) {
                // Top action strip (Edit mode bar OR subtle Control Center grabber)
                if (state.isEditMode) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.22f))
                                .border(0.8.dp, Color.White.copy(alpha = 0.32f), RoundedCornerShape(50))
                                .clickable { viewModel.openOverlay(ActiveOverlay.Settings) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                                .testTag("edit_customize_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.customize),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = Color.White,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.92f))
                                .clickable { viewModel.setEditMode(false) }
                                .padding(horizontal = 18.dp, vertical = 8.dp)
                                .testTag("edit_done_btn"),
                        ) {
                            Text(
                                text = stringResource(R.string.done),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF0F172A),
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (state.settings.wallpaper.isLightBackdrop) {
                                        Color.White.copy(alpha = 0.56f)
                                    } else {
                                        Color.White.copy(alpha = 0.14f)
                                    },
                                )
                                .border(
                                    0.7.dp,
                                    if (state.settings.wallpaper.isLightBackdrop) {
                                        Color.White.copy(alpha = 0.85f)
                                    } else {
                                        Color.White.copy(alpha = 0.22f)
                                    },
                                    RoundedCornerShape(50),
                                )
                                .clickable { viewModel.openOverlay(ActiveOverlay.ControlCenter) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("top_control_center_pill"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Widgets,
                                contentDescription = stringResource(R.string.cd_control_center),
                                tint = if (state.settings.wallpaper.isLightBackdrop) Color(0xFF0F172A) else Color.White,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Control",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (state.settings.wallpaper.isLightBackdrop) Color(0xFF0F172A) else Color.White,
                            )
                        }
                    }
                }

                // Multi-page Pager + App Library
                HomePagerContent(
                    pagerState = pagerState,
                    pages = pages,
                    appByPackage = appByPackage,
                    folderById = folderById,
                    allVisibleApps = visibleApps,
                    settings = state.settings,
                    deviceStatus = state.deviceStatus,
                    isLightWallpaper = state.settings.wallpaper.isLightBackdrop,
                    isEditMode = state.isEditMode,
                    librarySearchQuery = state.librarySearchQuery,
                    onLibrarySearchChange = viewModel::updateLibrarySearchQuery,
                    onAppClick = viewModel::onAppClick,
                    onAppLongClick = { app ->
                        viewModel.openOverlay(
                            ActiveOverlay.AppContextMenu(app.packageName, fromDock = false),
                        )
                    },
                    onFolderClick = { folder ->
                        viewModel.openOverlay(ActiveOverlay.ExpandedFolder(folder.id))
                    },
                    onCategoryClick = { category ->
                        viewModel.openOverlay(ActiveOverlay.ExpandedCategory(category))
                    },
                    onRemoveApp = viewModel::hideApp,
                    onToggleFlashlight = viewModel::toggleFlashlight,
                    onOpenControlCenter = { viewModel.openOverlay(ActiveOverlay.ControlCenter) },
                    onOpenSettings = { viewModel.openOverlay(ActiveOverlay.Settings) },
                    onJumpToLibrary = {
                        scope.launch { pagerState.animateScrollToPage(totalPageCount - 1) }
                    },
                    onBackgroundLongPress = { viewModel.setEditMode(!state.isEditMode) },
                    modifier = Modifier.weight(1f),
                )
            }

            // Bottom Floating Search Pill & Frosted Glass Dock
            SearchPillAndDock(
                dockApps = dockApps,
                pageCount = totalPageCount,
                currentPage = pagerState.currentPage,
                iconStyle = state.settings.iconStyle,
                iconTint = state.settings.iconTint,
                isLightWallpaper = state.settings.wallpaper.isLightBackdrop,
                isEditMode = state.isEditMode,
                jiggleEnabled = state.settings.jiggleEnabled,
                onSelectPage = { page ->
                    scope.launch { pagerState.animateScrollToPage(page) }
                },
                onSearchClick = { viewModel.openOverlay(ActiveOverlay.Spotlight) },
                onAppClick = viewModel::onAppClick,
                onAppLongClick = { app ->
                    viewModel.openOverlay(
                        ActiveOverlay.AppContextMenu(app.packageName, fromDock = true),
                    )
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }

        // Spotlight Search Overlay
        AnimatedVisibility(
            visible = state.activeOverlay == ActiveOverlay.Spotlight,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it / 6 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it / 6 }),
        ) {
            SpotlightOverlay(
                query = state.searchQuery,
                allApps = visibleApps,
                iconStyle = state.settings.iconStyle,
                iconTint = state.settings.iconTint,
                onQueryChange = viewModel::updateSearchQuery,
                onAppClick = viewModel::onAppClick,
                onToggleFlashlight = viewModel::toggleFlashlight,
                onOpenSettings = { viewModel.openOverlay(ActiveOverlay.Settings) },
                onOpenSystemSettings = viewModel::openSystemSettings,
                onSetDefaultHome = viewModel::openDefaultHomePicker,
                onDismiss = viewModel::closeOverlay,
            )
        }

        // Control Center Overlay
        AnimatedVisibility(
            visible = state.activeOverlay == ActiveOverlay.ControlCenter,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
        ) {
            ControlCenterOverlay(
                status = state.deviceStatus,
                currentIconStyle = state.settings.iconStyle,
                onSelectIconStyle = viewModel::updateIconStyle,
                onToggleFlashlight = viewModel::toggleFlashlight,
                onBrightnessChange = { frac ->
                    viewModel.setScreenBrightness(frac)
                    onApplyBrightness(frac)
                },
                onVolumeChange = viewModel::setMusicVolume,
                onOpenWifi = viewModel::openQuickSettingsConnectivity,
                onOpenBluetooth = viewModel::openBluetoothSettings,
                onOpenAirplane = viewModel::openAirplaneSettings,
                onOpenSound = viewModel::openSoundSettings,
                onOpenDisplay = viewModel::openDisplaySettings,
                onOpenBattery = viewModel::openBatterySettings,
                onOpenSettings = { viewModel.openOverlay(ActiveOverlay.Settings) },
                onOpenSystemSettings = viewModel::openSystemSettings,
                onSetDefaultHome = viewModel::openDefaultHomePicker,
                onDismiss = viewModel::closeOverlay,
            )
        }

        // Luma Settings Overlay
        AnimatedVisibility(
            visible = state.activeOverlay == ActiveOverlay.Settings,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it / 5 }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 5 }),
        ) {
            SettingsOverlay(
                settings = state.settings,
                isDefaultLauncher = state.deviceStatus.isDefaultLauncher,
                previewApps = if (dockApps.size >= 4) dockApps else visibleApps.take(4),
                hiddenApps = hiddenApps,
                onSelectIconStyle = viewModel::updateIconStyle,
                onSelectTint = viewModel::updateIconTint,
                onSelectWallpaper = viewModel::updateWallpaper,
                onGridColumnsChange = viewModel::updateGridColumns,
                onIconScaleChange = viewModel::updateIconScale,
                onToggleLabels = viewModel::toggleShowLabels,
                onToggleBadges = viewModel::toggleShowBadges,
                onToggleParallax = viewModel::toggleParallax,
                onToggleJiggle = viewModel::toggleJiggle,
                onUnhideApp = viewModel::unhideApp,
                onSetDefaultHome = viewModel::openDefaultHomePicker,
                onResetLayout = viewModel::resetLayout,
                onDismiss = viewModel::closeOverlay,
            )
        }

        // Expanded Folder Modal
        val activeFolder = (state.activeOverlay as? ActiveOverlay.ExpandedFolder)?.let { folderById[it.folderId] }
        AnimatedVisibility(
            visible = activeFolder != null,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut() + scaleOut(targetScale = 0.85f),
        ) {
            if (activeFolder != null) {
                ExpandedFolderOverlay(
                    folder = activeFolder,
                    apps = activeFolder.packageNames.mapNotNull { appByPackage[it] },
                    style = state.settings.iconStyle,
                    tint = state.settings.iconTint,
                    onAppClick = viewModel::onAppClick,
                    onRemoveFromFolder = { pkg -> viewModel.removeAppFromFolder(activeFolder.id, pkg) },
                    onRenameFolder = { newName -> viewModel.renameFolder(activeFolder.id, newName) },
                    onDismiss = viewModel::closeOverlay,
                )
            }
        }

        // Expanded App Library Category Modal
        val activeCategory = (state.activeOverlay as? ActiveOverlay.ExpandedCategory)?.category
        AnimatedVisibility(
            visible = activeCategory != null,
            enter = fadeIn() + scaleIn(initialScale = 0.86f),
            exit = fadeOut() + scaleOut(targetScale = 0.86f),
        ) {
            if (activeCategory != null) {
                ExpandedCategoryOverlay(
                    category = activeCategory,
                    apps = visibleApps.filter { it.category == activeCategory },
                    style = state.settings.iconStyle,
                    tint = state.settings.iconTint,
                    onAppClick = viewModel::onAppClick,
                    onDismiss = viewModel::closeOverlay,
                )
            }
        }

        // App Long-Press Context Menu
        val menuState = state.activeOverlay as? ActiveOverlay.AppContextMenu
        val menuApp = menuState?.let { appByPackage[it.packageName] }
        AnimatedVisibility(
            visible = menuApp != null && menuState != null,
            enter = fadeIn() + scaleIn(initialScale = 0.90f),
            exit = fadeOut() + scaleOut(targetScale = 0.90f),
        ) {
            if (menuApp != null && menuState != null) {
                AppContextMenuOverlay(
                    app = menuApp,
                    isInDock = menuState.fromDock,
                    folders = state.folders,
                    style = state.settings.iconStyle,
                    tint = state.settings.iconTint,
                    onOpen = { viewModel.onAppClick(menuApp) },
                    onToggleDock = { viewModel.togglePinToDock(menuApp.packageName) },
                    onMoveLeft = { viewModel.moveSlot("app:${menuApp.packageName}", -1) },
                    onMoveRight = { viewModel.moveSlot("app:${menuApp.packageName}", +1) },
                    onMoveToFolder = { folderId -> viewModel.moveAppToFolder(menuApp.packageName, folderId) },
                    onEnterEditMode = { viewModel.setEditMode(true) },
                    onAppInfo = { viewModel.openAppInfo(menuApp.packageName) },
                    onHide = { viewModel.hideApp(menuApp.packageName) },
                    onUninstall = { viewModel.requestUninstall(menuApp.packageName) },
                    onDismiss = viewModel::closeOverlay,
                )
            }
        }

        // Floating Toast Feedback Pill
        AnimatedVisibility(
            visible = state.toastMessage != null,
            enter = fadeIn() + slideInVertically(initialOffsetY = { -it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { -it }),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 56.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xE61E2435))
                    .border(0.8.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(50))
                    .padding(horizontal = 18.dp, vertical = 10.dp),
            ) {
                Text(
                    text = state.toastMessage.orEmpty(),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                )
            }
        }
    }
}
