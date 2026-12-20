package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DeviceStatus
import com.example.model.IconPackStyle
import com.example.ui.theme.LumaAmber
import com.example.ui.theme.LumaBlue
import com.example.ui.theme.LumaMint
import com.example.ui.theme.LumaOrange
import com.example.ui.theme.LumaSky
import com.example.ui.theme.LumaViolet

@Composable
fun ControlCenterOverlay(
    status: DeviceStatus,
    currentIconStyle: IconPackStyle,
    onSelectIconStyle: (IconPackStyle) -> Unit,
    onToggleFlashlight: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Int) -> Unit,
    onOpenWifi: () -> Unit,
    onOpenBluetooth: () -> Unit,
    onOpenAirplane: () -> Unit,
    onOpenSound: () -> Unit,
    onOpenDisplay: () -> Unit,
    onOpenBattery: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenSystemSettings: () -> Unit,
    onSetDefaultHome: () -> Unit,
    onDismiss: () -> Unit,
) {
    val cardColor = Color(0x9E192032)
    val cardBorder = Color.White.copy(alpha = 0.16f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xC2070B16))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.control_center_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (status.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                            contentDescription = null,
                            tint = if (status.batteryPercent <= 20) Color(0xFFFF453A) else LumaMint,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${status.batteryPercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("cc_close_btn"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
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

            // Row 1: Connectivity Cluster + Live Sliders
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 2x2 Connectivity Squircle Tile
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(GlassCardSquircleShape)
                        .background(cardColor)
                        .border(0.85.dp, cardBorder, GlassCardSquircleShape)
                        .padding(16.dp),
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            RoundControlTile(
                                icon = Icons.Rounded.AirplanemodeActive,
                                active = status.isAirplaneOn,
                                activeColor = LumaOrange,
                                contentDescription = stringResource(R.string.airplane),
                                onClick = onOpenAirplane,
                            )
                            RoundControlTile(
                                icon = Icons.Rounded.Wifi,
                                active = status.isWifiEnabled,
                                activeColor = LumaBlue,
                                contentDescription = stringResource(R.string.wifi),
                                onClick = onOpenWifi,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            RoundControlTile(
                                icon = Icons.Rounded.Bluetooth,
                                active = status.isBluetoothOn,
                                activeColor = LumaBlue,
                                contentDescription = stringResource(R.string.bluetooth),
                                onClick = onOpenBluetooth,
                            )
                            RoundControlTile(
                                icon = if (status.ringerMode == 2) Icons.AutoMirrored.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                                active = status.ringerMode != 2,
                                activeColor = LumaViolet,
                                contentDescription = stringResource(R.string.sound),
                                onClick = onOpenSound,
                            )
                        }
                    }
                }

                // Vertical Brightness & Volume Glass Sliders
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    VerticalGlassSlider(
                        value = status.screenBrightness,
                        icon = Icons.Rounded.BrightnessHigh,
                        label = stringResource(R.string.brightness),
                        onValueChange = onBrightnessChange,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("cc_brightness_slider"),
                    )
                    VerticalGlassSlider(
                        value = status.musicVolume.toFloat() / status.maxMusicVolume.coerceAtLeast(1),
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        label = stringResource(R.string.volume),
                        onValueChange = { frac ->
                            val newVol = (frac * status.maxMusicVolume).toInt()
                            onVolumeChange(newVol)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .testTag("cc_volume_slider"),
                    )
                }
            }

            // Row 2: Live Icon Pack Switcher Card right in Control Center
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(GlassCardSquircleShape)
                    .background(cardColor)
                    .border(0.85.dp, cardBorder, GlassCardSquircleShape)
                    .padding(14.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Palette,
                        contentDescription = null,
                        tint = LumaSky,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.icon_pack_section),
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    IconPackStyle.entries.forEach { style ->
                        val selected = style == currentIconStyle
                        val bg by animateColorAsState(
                            targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.1f),
                            label = "cc_style_bg",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(MiniSquircleShape)
                                .background(bg)
                                .clickable { onSelectIconStyle(style) }
                                .testTag("cc_style_${style.name}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = style.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) Color(0xFF0F172A) else Color.White,
                            )
                        }
                    }
                }
            }

            // Row 3: Real Action Tiles Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SquareActionTile(
                    icon = if (status.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    label = stringResource(R.string.flashlight),
                    active = status.isTorchOn,
                    activeColor = LumaAmber,
                    onClick = onToggleFlashlight,
                    modifier = Modifier.weight(1f).testTag("cc_flashlight_btn"),
                )
                SquareActionTile(
                    icon = Icons.Rounded.DarkMode,
                    label = stringResource(R.string.display),
                    active = false,
                    activeColor = LumaViolet,
                    onClick = onOpenDisplay,
                    modifier = Modifier.weight(1f),
                )
                SquareActionTile(
                    icon = Icons.Rounded.BatteryStd,
                    label = stringResource(R.string.battery),
                    active = false,
                    activeColor = LumaMint,
                    onClick = onOpenBattery,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SquareActionTile(
                    icon = Icons.Rounded.Tune,
                    label = "Luma",
                    active = false,
                    activeColor = LumaSky,
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f).testTag("cc_luma_settings_btn"),
                )
                SquareActionTile(
                    icon = Icons.Rounded.Home,
                    label = "Default",
                    active = status.isDefaultLauncher,
                    activeColor = LumaMint,
                    onClick = onSetDefaultHome,
                    modifier = Modifier.weight(1f),
                )
                SquareActionTile(
                    icon = Icons.Rounded.Settings,
                    label = "System",
                    active = false,
                    activeColor = LumaBlue,
                    onClick = onOpenSystemSettings,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun RoundControlTile(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val bg by animateColorAsState(
        targetValue = if (active) activeColor else Color.White.copy(alpha = 0.16f),
        label = "round_ctrl_bg",
    )
    Box(
        modifier = Modifier
            .size(58.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun VerticalGlassSlider(
    value: Float,
    icon: ImageVector,
    label: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val clamped = value.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .clip(GlassCardSquircleShape)
            .background(Color(0x9E192032))
            .border(0.85.dp, Color.White.copy(alpha = 0.16f), GlassCardSquircleShape)
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, _ ->
                    change.consume()
                    val fraction = 1f - (change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                    onValueChange(fraction)
                }
            },
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(clamped)
                .background(Color.White.copy(alpha = 0.92f)),
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (clamped > 0.24f) Color(0xFF0F172A) else Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun SquareActionTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    activeColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bg by animateColorAsState(
        targetValue = if (active) Color.White.copy(alpha = 0.92f) else Color(0x9E192032),
        label = "sq_tile_bg",
    )
    Column(
        modifier = modifier
            .height(82.dp)
            .clip(GlassCardSquircleShape)
            .background(bg)
            .border(0.85.dp, Color.White.copy(alpha = 0.16f), GlassCardSquircleShape)
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) activeColor else Color.White,
            modifier = Modifier.size(24.dp),
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) Color(0xFF0F172A) else Color.White.copy(alpha = 0.85f),
            maxLines = 1,
        )
    }
}
