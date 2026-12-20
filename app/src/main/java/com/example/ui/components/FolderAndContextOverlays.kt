package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppCategory
import com.example.model.AppEntry
import com.example.model.FolderModel
import com.example.model.IconPackStyle
import com.example.model.IconTint
import com.example.model.LUMA_SETTINGS_PACKAGE
import com.example.ui.theme.LumaCoral
import com.example.ui.theme.LumaSky

@Composable
fun ExpandedFolderOverlay(
    folder: FolderModel,
    apps: List<AppEntry>,
    style: IconPackStyle,
    tint: IconTint,
    onAppClick: (AppEntry) -> Unit,
    onRemoveFromFolder: (String) -> Unit,
    onRenameFolder: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var nameDraft by remember(folder.id, folder.name) { mutableStateOf(folder.name) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA6070B16))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {
                    if (nameDraft.trim() != folder.name) onRenameFolder(nameDraft)
                    onDismiss()
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.86f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BasicTextField(
                value = nameDraft,
                onValueChange = {
                    nameDraft = it
                    if (it.isNotBlank()) onRenameFolder(it)
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.headlineSmall.copy(
                    color = Color.White,
                    textAlign = TextAlign.Center,
                ),
                cursorBrush = SolidColor(LumaSky),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp)
                    .testTag("folder_name_input"),
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 210.dp, max = 380.dp)
                    .clip(SquircleShape(smoothness = 5.4f))
                    .background(Color(0xB81E263B))
                    .border(0.9.dp, Color.White.copy(alpha = 0.24f), SquircleShape(smoothness = 5.4f))
                    .padding(20.dp),
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        Column(
                            modifier = Modifier.clickable { onAppClick(app) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box {
                                IosAppIcon(app, style, tint, 60.dp, elevation = 4.dp)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 5.dp, y = (-5).dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xCC0F172A))
                                        .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                                        .clickable { onRemoveFromFolder(app.packageName) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Remove,
                                        contentDescription = "Remove from folder",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.5.sp),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandedCategoryOverlay(
    category: AppCategory,
    apps: List<AppEntry>,
    style: IconPackStyle,
    tint: IconTint,
    onAppClick: (AppEntry) -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA6070B16))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = category.title,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                modifier = Modifier.padding(bottom = 18.dp),
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 200.dp, max = 440.dp)
                    .clip(SquircleShape(smoothness = 5.4f))
                    .background(Color(0xB81E263B))
                    .border(0.9.dp, Color.White.copy(alpha = 0.22f), SquircleShape(smoothness = 5.4f))
                    .padding(20.dp),
            ) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(apps, key = { it.packageName }) { app ->
                        Column(
                            modifier = Modifier.clickable { onAppClick(app) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            IosAppIcon(app, style, tint, 54.dp, elevation = 4.dp)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppContextMenuOverlay(
    app: AppEntry,
    isInDock: Boolean,
    folders: List<FolderModel>,
    style: IconPackStyle,
    tint: IconTint,
    onOpen: () -> Unit,
    onToggleDock: () -> Unit,
    onMoveLeft: () -> Unit,
    onMoveRight: () -> Unit,
    onMoveToFolder: (String?) -> Unit,
    onEnterEditMode: () -> Unit,
    onAppInfo: () -> Unit,
    onHide: () -> Unit,
    onUninstall: () -> Unit,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xB3060A14))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .width(268.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            IosAppIcon(app, style, tint, 68.dp, elevation = 12.dp)
            Spacer(Modifier.height(8.dp))
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                color = Color.White,
            )
            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color(0xE01C2234))
                    .border(0.85.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(22.dp)),
            ) {
                ContextMenuItem(stringResource(R.string.action_open), Icons.AutoMirrored.Rounded.OpenInNew, Color.White, onOpen)
                MenuDivider()
                ContextMenuItem(
                    if (isInDock) stringResource(R.string.action_unpin_dock) else stringResource(R.string.action_pin_dock),
                    Icons.Rounded.PushPin,
                    Color.White,
                    onToggleDock,
                )
                if (!isInDock) {
                    MenuDivider()
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable(onClick = onMoveLeft)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Left", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        }
                        Box(
                            modifier = Modifier
                                .width(0.6.dp)
                                .height(48.dp)
                                .background(Color.White.copy(alpha = 0.14f)),
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clickable(onClick = onMoveRight)
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Text("Right", style = MaterialTheme.typography.bodyMedium, color = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
                if (app.packageName != LUMA_SETTINGS_PACKAGE) {
                    MenuDivider()
                    val firstFolder = folders.firstOrNull()
                    if (firstFolder != null) {
                        ContextMenuItem(
                            "Add to ${firstFolder.name}",
                            Icons.Rounded.Folder,
                            Color.White,
                            onClick = { onMoveToFolder(firstFolder.id) },
                        )
                        MenuDivider()
                    }
                    ContextMenuItem(
                        "New Folder",
                        Icons.Rounded.CreateNewFolder,
                        Color.White,
                        onClick = { onMoveToFolder(null) },
                    )
                }
                MenuDivider()
                ContextMenuItem(stringResource(R.string.action_edit_home), Icons.Rounded.Edit, Color.White, onEnterEditMode)
                if (app.packageName != LUMA_SETTINGS_PACKAGE) {
                    MenuDivider()
                    ContextMenuItem(stringResource(R.string.action_info), Icons.Rounded.Info, Color.White, onAppInfo)
                    MenuDivider()
                    ContextMenuItem(stringResource(R.string.action_hide), Icons.Rounded.VisibilityOff, Color.White, onHide)
                    if (!app.isSystemApp) {
                        MenuDivider()
                        ContextMenuItem(stringResource(R.string.action_uninstall), Icons.Rounded.DeleteOutline, LumaCoral, onUninstall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ContextMenuItem(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = tint,
        )
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint.copy(alpha = 0.85f),
            modifier = Modifier.size(19.dp),
        )
    }
}

@Composable
private fun MenuDivider() {
    HorizontalDivider(color = Color.White.copy(alpha = 0.12f), thickness = 0.6.dp)
}
