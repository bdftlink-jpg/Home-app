package com.example.ui.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AppEntry
import com.example.model.IconPackStyle
import com.example.model.IconTint
import com.example.model.LauncherSettings
import com.example.model.WallpaperOption
import com.example.ui.theme.LumaBlue
import com.example.ui.theme.LumaCoral
import com.example.ui.theme.LumaMint
import com.example.ui.theme.LumaSky

@Composable
fun SettingsOverlay(
    settings: LauncherSettings,
    isDefaultLauncher: Boolean,
    previewApps: List<AppEntry>,
    hiddenApps: List<AppEntry>,
    onSelectIconStyle: (IconPackStyle) -> Unit,
    onSelectTint: (IconTint) -> Unit,
    onSelectWallpaper: (WallpaperOption, String?) -> Unit,
    onGridColumnsChange: (Int) -> Unit,
    onIconScaleChange: (Float) -> Unit,
    onToggleLabels: () -> Unit,
    onToggleBadges: () -> Unit,
    onToggleParallax: () -> Unit,
    onToggleJiggle: () -> Unit,
    onUnhideApp: (String) -> Unit,
    onSetDefaultHome: () -> Unit,
    onResetLayout: () -> Unit,
    onDismiss: () -> Unit,
) {
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onSelectWallpaper(WallpaperOption.CUSTOM, uri.toString())
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xEB0B1020)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White,
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_close_btn"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Default Home Banner
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(GlassCardSquircleShape)
                            .background(
                                if (isDefaultLauncher) Color(0x3330D158) else Color(0x400A84FF),
                            )
                            .border(
                                0.9.dp,
                                if (isDefaultLauncher) LumaMint.copy(alpha = 0.55f) else LumaSky.copy(alpha = 0.55f),
                                GlassCardSquircleShape,
                            )
                            .clickable(onClick = onSetDefaultHome)
                            .padding(16.dp)
                            .testTag("settings_default_home_card"),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(MiniSquircleShape)
                                .background(if (isDefaultLauncher) LumaMint else LumaBlue),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = if (isDefaultLauncher) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.default_launcher_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                            Text(
                                text = stringResource(
                                    if (isDefaultLauncher) R.string.default_launcher_active else R.string.default_launcher_inactive,
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.78f),
                            )
                        }
                    }
                }

                // Icon Pack Section with live preview
                item {
                    SectionCard(title = stringResource(R.string.icon_pack_section)) {
                        // Live Preview Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(Color(0xFF0E1425))
                                .padding(vertical = 14.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                        ) {
                            previewApps.take(4).forEach { app ->
                                IosAppIcon(app, settings.iconStyle, settings.iconTint, 50.dp, elevation = 4.dp)
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            IconPackStyle.entries.forEach { style ->
                                val selected = style == settings.iconStyle
                                val bg by animateColorAsState(
                                    targetValue = if (selected) LumaBlue else Color.White.copy(alpha = 0.08f),
                                    label = "style_bg",
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(bg)
                                        .border(
                                            0.8.dp,
                                            if (selected) LumaSky else Color.White.copy(alpha = 0.12f),
                                            RoundedCornerShape(16.dp),
                                        )
                                        .clickable { onSelectIconStyle(style) }
                                        .padding(vertical = 12.dp, horizontal = 6.dp)
                                        .testTag("settings_icon_style_${style.name}"),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = style.label,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                    )
                                    Text(
                                        text = style.subtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.72f),
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Tint Color",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            IconTint.entries.forEach { tint ->
                                val selected = settings.iconStyle == IconPackStyle.TINTED_FROST && settings.iconTint == tint
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(tint.color)
                                        .border(
                                            width = if (selected) 2.5.dp else 0.dp,
                                            color = if (selected) Color.White else Color.Transparent,
                                            shape = CircleShape,
                                        )
                                        .clickable { onSelectTint(tint) }
                                        .testTag("settings_tint_${tint.name}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (selected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = tint.label,
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Wallpaper Gallery Section
                item {
                    SectionCard(title = stringResource(R.string.wallpaper_section)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            WallpaperThumb(
                                label = stringResource(R.string.wallpaper_aurora),
                                selected = settings.wallpaper == WallpaperOption.AURORA,
                                onClick = { onSelectWallpaper(WallpaperOption.AURORA, null) },
                                modifier = Modifier.weight(1f).testTag("wallpaper_aurora"),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.img_wallpaper_aurora),
                                    contentDescription = "Aurora wallpaper",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            WallpaperThumb(
                                label = stringResource(R.string.wallpaper_dusk),
                                selected = settings.wallpaper == WallpaperOption.DUSK,
                                onClick = { onSelectWallpaper(WallpaperOption.DUSK, null) },
                                modifier = Modifier.weight(1f).testTag("wallpaper_dusk"),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.img_wallpaper_dusk),
                                    contentDescription = "Amber Dusk wallpaper",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            WallpaperThumb(
                                label = stringResource(R.string.wallpaper_frost),
                                selected = settings.wallpaper == WallpaperOption.FROST,
                                onClick = { onSelectWallpaper(WallpaperOption.FROST, null) },
                                modifier = Modifier.weight(1f).testTag("wallpaper_frost"),
                            ) {
                                Image(
                                    painter = painterResource(R.drawable.img_wallpaper_frost),
                                    contentDescription = "Frost Glass wallpaper",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize(),
                                )
                            }
                            WallpaperThumb(
                                label = stringResource(R.string.wallpaper_pick_photo),
                                selected = settings.wallpaper == WallpaperOption.CUSTOM,
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                    )
                                },
                                modifier = Modifier.weight(1f).testTag("wallpaper_pick_custom"),
                            ) {
                                if (settings.customWallpaperUri != null) {
                                    AsyncImage(
                                        model = settings.customWallpaperUri,
                                        contentDescription = "Custom wallpaper",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(Color(0xFF20283E)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AddPhotoAlternate,
                                            contentDescription = "Pick photo",
                                            tint = LumaSky,
                                            modifier = Modifier.size(26.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Layout & Motion Section
                item {
                    SectionCard(title = stringResource(R.string.layout_section)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.label_grid_columns),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(4, 5).forEach { cols ->
                                    val selected = settings.gridColumns == cols
                                    Box(
                                        modifier = Modifier
                                            .size(width = 52.dp, height = 40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) LumaBlue else Color.White.copy(alpha = 0.1f))
                                            .clickable { onGridColumnsChange(cols) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "$cols",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = stringResource(R.string.label_icon_size),
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White,
                            )
                            Text(
                                text = "${(settings.iconScale * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = LumaSky,
                            )
                        }
                        Slider(
                            value = settings.iconScale,
                            onValueChange = onIconScaleChange,
                            valueRange = 0.84f..1.14f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = LumaBlue,
                                inactiveTrackColor = Color.White.copy(alpha = 0.18f),
                            ),
                        )

                        SettingDivider()
                        ToggleRow(stringResource(R.string.label_show_labels), settings.showLabels, onToggleLabels)
                        SettingDivider()
                        ToggleRow(stringResource(R.string.label_show_badges), settings.showBadges, onToggleBadges)
                        SettingDivider()
                        ToggleRow(stringResource(R.string.label_parallax), settings.wallpaperParallax, onToggleParallax)
                        SettingDivider()
                        ToggleRow(stringResource(R.string.label_jiggle), settings.jiggleEnabled, onToggleJiggle)
                    }
                }

                // Hidden Apps Section
                if (hiddenApps.isNotEmpty()) {
                    item {
                        SectionCard(title = stringResource(R.string.hidden_apps_section)) {
                            hiddenApps.forEachIndexed { idx, app ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    IosAppIcon(app, settings.iconStyle, settings.iconTint, 40.dp, elevation = 2.dp)
                                    Spacer(Modifier.width(12.dp))
                                    Text(
                                        text = app.label,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = Color.White,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White.copy(alpha = 0.12f))
                                            .clickable { onUnhideApp(app.packageName) }
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Icon(Icons.Rounded.Restore, null, tint = LumaMint, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Restore", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                    }
                                }
                                if (idx < hiddenApps.lastIndex) SettingDivider()
                            }
                        }
                    }
                }

                // Reset Layout Action
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0x28FF453A))
                            .border(0.8.dp, LumaCoral.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                            .clickable(onClick = onResetLayout)
                            .padding(horizontal = 16.dp, vertical = 15.dp)
                            .testTag("settings_reset_layout_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = LumaCoral,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.reset_layout),
                            style = MaterialTheme.typography.titleMedium,
                            color = LumaCoral,
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(GlassCardSquircleShape)
            .background(Color(0xFF171E30))
            .border(0.8.dp, Color.White.copy(alpha = 0.12f), GlassCardSquircleShape)
            .padding(16.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White.copy(alpha = 0.9f),
        )
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun WallpaperThumb(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(98.dp)
                .clip(MiniSquircleShape)
                .border(
                    width = if (selected) 2.5.dp else 0.8.dp,
                    color = if (selected) LumaSky else Color.White.copy(alpha = 0.18f),
                    shape = MiniSquircleShape,
                )
                .clickable(onClick = onClick),
        ) {
            content()
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(LumaSky),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Check, null, tint = Color(0xFF0F172A), modifier = Modifier.size(13.dp))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) Color.White else Color.White.copy(alpha = 0.68f),
            maxLines = 1,
        )
    }
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clickable(onClick = onToggle),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.White,
        )
        Switch(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = LumaMint,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color.White.copy(alpha = 0.2f),
            ),
        )
    }
}

@Composable
private fun SettingDivider() {
    HorizontalDivider(color = Color.White.copy(alpha = 0.1f), thickness = 0.6.dp)
}
