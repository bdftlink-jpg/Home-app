package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppEntry
import com.example.model.IconPackStyle
import com.example.model.IconTint

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchPillAndDock(
    dockApps: List<AppEntry>,
    pageCount: Int,
    currentPage: Int,
    iconStyle: IconPackStyle,
    iconTint: IconTint,
    isLightWallpaper: Boolean,
    isEditMode: Boolean,
    jiggleEnabled: Boolean,
    onSelectPage: (Int) -> Unit,
    onSearchClick: () -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onAppLongClick: (AppEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    val pillBg = if (isLightWallpaper) Color.White.copy(alpha = 0.62f) else Color.White.copy(alpha = 0.18f)
    val pillBorder = if (isLightWallpaper) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.24f)
    val pillText = if (isLightWallpaper) Color(0xFF0F172A) else Color.White

    val dockBrush = if (isLightWallpaper) {
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.66f), Color.White.copy(alpha = 0.44f)))
    } else {
        Brush.verticalGradient(listOf(Color(0x9920263A), Color(0x88121728)))
    }
    val dockBorder = if (isLightWallpaper) Color.White.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.22f)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Page dots / Search Pill directly above the dock
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(pillBg)
                .border(0.75.dp, pillBorder, RoundedCornerShape(50))
                .clickable(onClick = onSearchClick)
                .padding(horizontal = 12.dp, vertical = 7.dp)
                .testTag("home_search_pill"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.cd_search),
                tint = pillText.copy(alpha = 0.9f),
                modifier = Modifier.size(14.dp),
            )
            if (currentPage == pageCount - 1) {
                Text(
                    text = stringResource(R.string.search_pill),
                    style = MaterialTheme.typography.labelSmall,
                    color = pillText,
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    for (page in 0 until pageCount) {
                        val isLibrary = page == pageCount - 1
                        val isActive = page == currentPage
                        if (isLibrary) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = "App Library",
                                tint = pillText.copy(alpha = if (isActive) 1f else 0.45f),
                                modifier = Modifier
                                    .size(12.dp)
                                    .clickable { onSelectPage(page) },
                            )
                        } else {
                            val dotWidth by animateDpAsState(
                                targetValue = if (isActive) 14.dp else 6.dp,
                                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                                label = "dot_w",
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (isActive) pillText else pillText.copy(alpha = 0.38f),
                                label = "dot_color",
                            )
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(dotWidth)
                                    .clip(CircleShape)
                                    .background(dotColor)
                                    .clickable { onSelectPage(page) },
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Floating Frosted Glass Dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(SquircleShape(smoothness = 5.0f))
                .background(dockBrush)
                .border(0.9.dp, dockBorder, SquircleShape(smoothness = 5.0f))
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("home_glass_dock"),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dockApps.forEachIndexed { index, app ->
                    val interactionSource = remember { MutableInteractionSource() }
                    val pressed by interactionSource.collectIsPressedAsState()
                    val scale by animateFloatAsState(
                        targetValue = if (pressed) 0.86f else 1f,
                        animationSpec = spring(dampingRatio = 0.55f, stiffness = Spring.StiffnessMedium),
                        label = "dock_scale",
                    )

                    Box(
                        modifier = Modifier
                            .scale(scale)
                            .jiggleModifier(
                                enabled = isEditMode && jiggleEnabled,
                                seed = index + 17,
                            )
                            .combinedClickable(
                                interactionSource = interactionSource,
                                indication = null,
                                onClick = { onAppClick(app) },
                                onLongClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onAppLongClick(app)
                                },
                            )
                            .testTag("dock_app_${app.packageName}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        IosAppIcon(
                            entry = app,
                            style = iconStyle,
                            tint = iconTint,
                            size = 58.dp,
                            elevation = 8.dp,
                        )
                    }
                }
            }
        }
    }
}
