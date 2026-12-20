package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppEntry
import com.example.model.DeviceStatus
import com.example.model.FolderModel
import com.example.model.HomeSlot
import com.example.model.IconPackStyle
import com.example.model.IconTint
import com.example.model.LauncherSettings

fun Modifier.jiggleModifier(enabled: Boolean, seed: Int): Modifier = composed {
    if (!enabled) return@composed this
    val transition = rememberInfiniteTransition(label = "jiggle")
    val duration = 115 + (seed % 4) * 14
    val angle by transition.animateFloat(
        initialValue = -1.9f,
        targetValue = 1.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = duration, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "jiggle_angle",
    )
    val signedAngle = if (seed % 2 == 0) angle else -angle
    this.graphicsLayer {
        rotationZ = signedAngle
    }
}

@Composable
fun HomePagerContent(
    pagerState: PagerState,
    pages: List<List<HomeSlot>>,
    appByPackage: Map<String, AppEntry>,
    folderById: Map<String, FolderModel>,
    allVisibleApps: List<AppEntry>,
    settings: LauncherSettings,
    deviceStatus: DeviceStatus,
    isLightWallpaper: Boolean,
    isEditMode: Boolean,
    librarySearchQuery: String,
    onLibrarySearchChange: (String) -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onFolderClick: (FolderModel) -> Unit,
    onCategoryClick: (AppCategory) -> Unit,
    onRemoveApp: (String) -> Unit,
    onToggleFlashlight: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit,
    onJumpToLibrary: () -> Unit,
    onBackgroundLongPress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val labelColor = if (isLightWallpaper) Color(0xFF0F172A) else Color.White
    val iconSize = (58.dp * settings.iconScale).coerceIn(48.dp, 68.dp)

    HorizontalPager(
        state = pagerState,
        modifier = modifier.fillMaxSize(),
    ) { pageIndex ->
        if (pageIndex < pages.size) {
            val slots = pages[pageIndex]
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .combinedClickableNoRipple(
                        onLongClick = onBackgroundLongPress,
                    )
                    .padding(horizontal = 16.dp),
            ) {
                if (pageIndex == 0) {
                    SmartHomeWidgets(
                        deviceStatus = deviceStatus,
                        installedAppsCount = allVisibleApps.size,
                        isLightWallpaper = isLightWallpaper,
                        onToggleFlashlight = onToggleFlashlight,
                        onOpenControlCenter = onOpenControlCenter,
                        onOpenSettings = onOpenSettings,
                        onOpenAppLibrary = onJumpToLibrary,
                    )
                    Spacer(Modifier.height(20.dp))
                } else {
                    Spacer(Modifier.height(8.dp))
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(settings.gridColumns),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    userScrollEnabled = false,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(items = slots, key = { it.stableKey }) { slot ->
                        when (slot) {
                            is HomeSlot.AppSlot -> {
                                val entry = appByPackage[slot.packageName]
                                if (entry != null) {
                                    HomeAppTile(
                                        entry = entry,
                                        style = settings.iconStyle,
                                        tint = settings.iconTint,
                                        iconSize = iconSize,
                                        showLabel = settings.showLabels,
                                        showBadge = settings.showBadges && !entry.isInternal && (entry.packageName.hashCode() % 7 == 0),
                                        labelColor = labelColor,
                                        isEditMode = isEditMode,
                                        jiggleEnabled = settings.jiggleEnabled,
                                        seed = slot.packageName.hashCode(),
                                        onClick = { onAppClick(entry) },
                                        onLongClick = { onAppLongClick(entry) },
                                        onRemoveClick = { onRemoveApp(entry.packageName) },
                                    )
                                }
                            }
                            is HomeSlot.FolderSlot -> {
                                val folder = folderById[slot.folderId]
                                if (folder != null) {
                                    val folderApps = folder.packageNames.mapNotNull { appByPackage[it] }
                                    FolderTile(
                                        folder = folder,
                                        apps = folderApps,
                                        style = settings.iconStyle,
                                        tint = settings.iconTint,
                                        size = iconSize,
                                        showLabel = settings.showLabels,
                                        labelColor = labelColor,
                                        isLightWallpaper = isLightWallpaper,
                                        isEditMode = isEditMode,
                                        jiggleEnabled = settings.jiggleEnabled,
                                        onClick = { onFolderClick(folder) },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            AppLibraryPage(
                apps = allVisibleApps,
                query = librarySearchQuery,
                onQueryChange = onLibrarySearchChange,
                style = settings.iconStyle,
                tint = settings.iconTint,
                isLightWallpaper = isLightWallpaper,
                onAppClick = onAppClick,
                onAppLongClick = onAppLongClick,
                onCategoryClick = onCategoryClick,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
private fun Modifier.combinedClickableNoRipple(
    onLongClick: () -> Unit,
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    this.combinedClickable(
        interactionSource = interactionSource,
        indication = null,
        onClick = {},
        onLongClick = onLongClick,
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeAppTile(
    entry: AppEntry,
    style: IconPackStyle,
    tint: IconTint,
    iconSize: Dp,
    showLabel: Boolean,
    showBadge: Boolean,
    labelColor: Color,
    isEditMode: Boolean,
    jiggleEnabled: Boolean,
    seed: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onRemoveClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.87f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "app_tile_scale",
    )

    Column(
        modifier = modifier
            .scale(scale)
            .jiggleModifier(enabled = isEditMode && jiggleEnabled, seed = kotlin.math.abs(seed))
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onLongClick()
                },
            )
            .testTag("home_app_${entry.packageName}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(contentAlignment = Alignment.Center) {
            IosAppIcon(
                entry = entry,
                style = style,
                tint = tint,
                size = iconSize,
            )

            if (showBadge && !isEditMode) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 3.dp, y = (-3).dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF453A))
                        .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape),
                )
            }

            if (isEditMode && !entry.isInternal) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-6).dp, y = (-6).dp)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE5E7EB))
                        .border(1.dp, Color.White, CircleShape)
                        .clickable(onClick = onRemoveClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = stringResource(R.string.cd_remove_app),
                        tint = Color(0xFF111827),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }

        if (showLabel) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = entry.label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
fun FolderTile(
    folder: FolderModel,
    apps: List<AppEntry>,
    style: IconPackStyle,
    tint: IconTint,
    size: Dp,
    showLabel: Boolean,
    labelColor: Color,
    isLightWallpaper: Boolean,
    isEditMode: Boolean,
    jiggleEnabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "folder_scale",
    )
    val bgColor = if (isLightWallpaper) Color.White.copy(alpha = 0.56f) else Color.White.copy(alpha = 0.18f)
    val borderColor = if (isLightWallpaper) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.25f)

    Column(
        modifier = modifier
            .scale(scale)
            .jiggleModifier(enabled = isEditMode && jiggleEnabled, seed = folder.id.hashCode())
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .testTag("home_folder_${folder.id}"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .clip(IconSquircleShape)
                .background(bgColor)
                .border(0.85.dp, borderColor, IconSquircleShape)
                .padding(7.dp),
        ) {
            val preview = apps.take(4)
            val miniSize = (size - 20.dp) / 2
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    preview.getOrNull(0)?.let {
                        IosAppIcon(it, style, tint, miniSize, elevation = 1.dp)
                    }
                    preview.getOrNull(1)?.let {
                        IosAppIcon(it, style, tint, miniSize, elevation = 1.dp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    preview.getOrNull(2)?.let {
                        IosAppIcon(it, style, tint, miniSize, elevation = 1.dp)
                    }
                    preview.getOrNull(3)?.let {
                        IosAppIcon(it, style, tint, miniSize, elevation = 1.dp)
                    }
                }
            }
        }
        if (showLabel) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = folder.name,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun AppLibraryPage(
    apps: List<AppEntry>,
    query: String,
    onQueryChange: (String) -> Unit,
    style: IconPackStyle,
    tint: IconTint,
    isLightWallpaper: Boolean,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    onCategoryClick: (AppCategory) -> Unit,
) {
    val primaryText = if (isLightWallpaper) Color(0xFF0F172A) else Color.White
    val secondaryText = if (isLightWallpaper) Color(0xFF475569) else Color.White.copy(alpha = 0.72f)
    val glassBg = if (isLightWallpaper) Color.White.copy(alpha = 0.62f) else Color(0x80151B2E)
    val glassBorder = if (isLightWallpaper) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.18f)

    val filtered = remember(apps, query) {
        if (query.isBlank()) apps else apps.filter { it.label.contains(query, ignoreCase = true) }
    }
    val grouped = remember(apps) {
        AppCategory.entries
            .mapNotNull { cat ->
                val list = apps.filter { it.category == cat }
                if (list.isEmpty()) null else cat to list
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        Text(
            text = stringResource(R.string.app_library_title),
            style = MaterialTheme.typography.headlineSmall,
            color = primaryText,
        )
        Spacer(Modifier.height(10.dp))

        // Frosted Library Search Field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(glassBg)
                .border(0.8.dp, glassBorder, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = secondaryText,
                modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.app_library_title),
                        style = MaterialTheme.typography.bodyLarge,
                        color = secondaryText,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = primaryText),
                    cursorBrush = SolidColor(primaryText),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("library_search_input"),
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear search",
                    tint = secondaryText,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onQueryChange("") },
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (query.isNotBlank()) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 140.dp),
            ) {
                items(filtered.size, key = { filtered[it].packageName }) { idx ->
                    val app = filtered[idx]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(glassBg)
                            .clickable { onAppClick(app) }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        IosAppIcon(app, style, tint, 44.dp, elevation = 3.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.label, style = MaterialTheme.typography.titleMedium, color = primaryText)
                            Text(app.category.title, style = MaterialTheme.typography.labelSmall, color = secondaryText)
                        }
                    }
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 140.dp),
            ) {
                items(grouped, key = { it.first.name }) { (category, catApps) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(152.dp)
                                .clip(GlassCardSquircleShape)
                                .background(glassBg)
                                .border(0.85.dp, glassBorder, GlassCardSquircleShape)
                                .clickable { onCategoryClick(category) }
                                .padding(14.dp)
                                .testTag("library_cat_${category.name}"),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    catApps.getOrNull(0)?.let { app ->
                                        Box(
                                            modifier = Modifier.clickable { onAppClick(app) },
                                        ) {
                                            IosAppIcon(app, style, tint, 54.dp, elevation = 4.dp)
                                        }
                                    }
                                    catApps.getOrNull(1)?.let { app ->
                                        Box(
                                            modifier = Modifier.clickable { onAppClick(app) },
                                        ) {
                                            IosAppIcon(app, style, tint, 54.dp, elevation = 4.dp)
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    catApps.getOrNull(2)?.let { app ->
                                        Box(
                                            modifier = Modifier.clickable { onAppClick(app) },
                                        ) {
                                            IosAppIcon(app, style, tint, 54.dp, elevation = 4.dp)
                                        }
                                    }
                                    if (catApps.size > 3) {
                                        // Mini 2x2 cluster opens full category modal
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .clickable { onCategoryClick(category) },
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    catApps.getOrNull(3)?.let { IosAppIcon(it, style, tint, 24.dp, elevation = 1.dp) }
                                                    catApps.getOrNull(4)?.let { IosAppIcon(it, style, tint, 24.dp, elevation = 1.dp) }
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    catApps.getOrNull(5)?.let { IosAppIcon(it, style, tint, 24.dp, elevation = 1.dp) }
                                                    catApps.getOrNull(6)?.let { IosAppIcon(it, style, tint, 24.dp, elevation = 1.dp) }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                            color = primaryText,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
