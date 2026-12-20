package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DeviceStatus
import com.example.ui.theme.LumaAmber
import com.example.ui.theme.LumaBlue
import com.example.ui.theme.LumaMint
import com.example.ui.theme.LumaSky
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun SmartHomeWidgets(
    deviceStatus: DeviceStatus,
    installedAppsCount: Int,
    isLightWallpaper: Boolean,
    onToggleFlashlight: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAppLibrary: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timeText = remember(nowMillis) {
        SimpleDateFormat("h:mm", Locale.getDefault()).format(Date(nowMillis))
    }
    val amPmText = remember(nowMillis) {
        SimpleDateFormat("a", Locale.getDefault()).format(Date(nowMillis))
    }
    val dayOfWeek = remember(nowMillis) {
        SimpleDateFormat("EEEE", Locale.getDefault()).format(Date(nowMillis))
    }
    val dateShort = remember(nowMillis) {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(nowMillis))
    }

    val cardBg = if (isLightWallpaper) {
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.64f), Color.White.copy(alpha = 0.42f)))
    } else {
        Brush.linearGradient(listOf(Color(0x8C171E30), Color(0x66101524)))
    }
    val cardBorder = if (isLightWallpaper) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.18f)
    val primaryText = if (isLightWallpaper) Color(0xFF0F172A) else Color.White
    val secondaryText = if (isLightWallpaper) Color(0xFF475569) else Color.White.copy(alpha = 0.72f)

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Left Widget: Live Glass Clock & Battery Ring
        Box(
            modifier = Modifier
                .weight(1.18f)
                .height(142.dp)
                .clip(GlassCardSquircleShape)
                .background(cardBg)
                .border(0.85.dp, cardBorder, GlassCardSquircleShape)
                .clickable(onClick = onOpenControlCenter)
                .padding(16.dp)
                .testTag("widget_clock_battery"),
        ) {
            Column(
                modifier = Modifier.align(Alignment.TopStart),
            ) {
                Text(
                    text = dayOfWeek.uppercase(Locale.getDefault()),
                    style = MaterialTheme.typography.labelSmall.copy(
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = if (isLightWallpaper) LumaBlue else LumaSky,
                )
                Spacer(Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 40.sp,
                            lineHeight = 42.sp,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = primaryText,
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = amPmText,
                        style = MaterialTheme.typography.labelMedium,
                        color = secondaryText,
                        modifier = Modifier.padding(bottom = 7.dp),
                    )
                }
                Text(
                    text = dateShort,
                    style = MaterialTheme.typography.bodyMedium,
                    color = secondaryText,
                )
            }

            // Bottom row: Live Battery Pill + Next Alarm if available
            Row(
                modifier = Modifier.align(Alignment.BottomStart),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BatteryMiniRing(
                    percent = deviceStatus.batteryPercent,
                    isCharging = deviceStatus.isCharging,
                    textColor = primaryText,
                )
                if (deviceStatus.nextAlarmText != null) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.White.copy(alpha = if (isLightWallpaper) 0.5f else 0.12f))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Alarm,
                            contentDescription = null,
                            tint = LumaAmber,
                            modifier = Modifier.size(12.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = deviceStatus.nextAlarmText,
                            style = MaterialTheme.typography.labelSmall,
                            color = primaryText,
                        )
                    }
                }
            }
        }

        // Right Widget: Quick Glass Deck (Flashlight, Controls, Luma, Library)
        Column(
            modifier = Modifier
                .weight(0.82f)
                .height(142.dp)
                .clip(GlassCardSquircleShape)
                .background(cardBg)
                .border(0.85.dp, cardBorder, GlassCardSquircleShape)
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Quick",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = secondaryText,
                )
                Text(
                    text = "$installedAppsCount apps",
                    style = MaterialTheme.typography.labelSmall,
                    color = secondaryText,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickDeckButton(
                    icon = if (deviceStatus.isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                    active = deviceStatus.isTorchOn,
                    activeColor = LumaAmber,
                    isLightWallpaper = isLightWallpaper,
                    contentDescription = "Toggle flashlight",
                    onClick = onToggleFlashlight,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("widget_flashlight_btn"),
                )
                QuickDeckButton(
                    icon = Icons.Rounded.Widgets,
                    active = false,
                    activeColor = LumaBlue,
                    isLightWallpaper = isLightWallpaper,
                    contentDescription = "Open control center",
                    onClick = onOpenControlCenter,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("widget_cc_btn"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickDeckButton(
                    icon = Icons.Rounded.Tune,
                    active = false,
                    activeColor = LumaSky,
                    isLightWallpaper = isLightWallpaper,
                    contentDescription = "Open Luma settings",
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("widget_settings_btn"),
                )
                QuickDeckButton(
                    icon = Icons.Rounded.GridView,
                    active = false,
                    activeColor = LumaMint,
                    isLightWallpaper = isLightWallpaper,
                    contentDescription = "Open app library",
                    onClick = onOpenAppLibrary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("widget_library_btn"),
                )
            }
        }
    }
}

@Composable
private fun BatteryMiniRing(
    percent: Int,
    isCharging: Boolean,
    textColor: Color,
) {
    val ringColor = when {
        isCharging -> LumaMint
        percent <= 20 -> Color(0xFFFF453A)
        else -> LumaMint
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(24.dp), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(24.dp)) {
                drawArc(
                    color = ringColor.copy(alpha = 0.25f),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = (percent / 100f) * 360f,
                    useCenter = false,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                )
            }
            if (isCharging) {
                Icon(
                    imageVector = Icons.Rounded.BatteryChargingFull,
                    contentDescription = null,
                    tint = ringColor,
                    modifier = Modifier.size(12.dp),
                )
            }
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = "$percent%",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = textColor,
        )
    }
}

@Composable
private fun QuickDeckButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    active: Boolean,
    activeColor: Color,
    isLightWallpaper: Boolean,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
        label = "quick_btn_scale",
    )
    val bgColor by animateColorAsState(
        targetValue = when {
            active -> activeColor
            isLightWallpaper -> Color(0x220F172A)
            else -> Color.White.copy(alpha = 0.14f)
        },
        label = "quick_btn_bg",
    )
    val iconTint = when {
        active -> Color(0xFF0F172A)
        isLightWallpaper -> Color(0xFF0F172A)
        else -> Color.White
    }

    Box(
        modifier = modifier
            .height(44.dp)
            .scale(scale)
            .clip(MiniSquircleShape)
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = iconTint,
            modifier = Modifier.size(20.dp),
        )
    }
}
