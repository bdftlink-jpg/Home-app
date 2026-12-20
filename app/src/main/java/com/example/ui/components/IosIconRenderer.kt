package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NoteAlt
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.AppEntry
import com.example.model.IconPackStyle
import com.example.model.IconTint
import com.example.model.LUMA_SETTINGS_PACKAGE

private data class CuratedIconSpec(
    val vector: ImageVector,
    val startColor: Color,
    val endColor: Color,
    val glyphTint: Color = Color.White,
)

/**
 * Curated iOS-inspired icon overrides for popular Android system and everyday apps.
 * Falls back cleanly to squircle-masked adaptive/original icons for any other installed app.
 */
private fun resolveCuratedSpec(entry: AppEntry): CuratedIconSpec? {
    if (entry.packageName == LUMA_SETTINGS_PACKAGE) {
        return CuratedIconSpec(
            vector = Icons.Rounded.Tune,
            startColor = Color(0xFF4F46E5),
            endColor = Color(0xFF06B6D4),
        )
    }

    val key = "${entry.packageName} ${entry.label}".lowercase()
    return when {
        key.containsAny("dialer", "telecom", "com.android.phone") || entry.label.equals("Phone", true) ->
            CuratedIconSpec(Icons.Rounded.Call, Color(0xFF5CE072), Color(0xFF1DB954))

        key.containsAny("messaging", "mms", "sms", "messages") ->
            CuratedIconSpec(Icons.Rounded.ChatBubble, Color(0xFF63E67D), Color(0xFF28CD41))

        key.containsAny("camera") ->
            CuratedIconSpec(Icons.Rounded.CameraAlt, Color(0xFFE5E7EB), Color(0xFF6B7280), Color(0xFF111827))

        key.containsAny("gallery", "photos", "com.google.android.apps.photos") ->
            CuratedIconSpec(Icons.Rounded.PhotoLibrary, Color(0xFFFF6B6B), Color(0xFFFFD93D))

        key.containsAny("chrome", "browser", "firefox", "brave", "opera") ->
            CuratedIconSpec(Icons.Rounded.Explore, Color(0xFF38BDF8), Color(0xFF0A84FF))

        key.containsAny("settings") && !key.contains("luma") ->
            CuratedIconSpec(Icons.Rounded.Settings, Color(0xFF94A3B8), Color(0xFF334155))

        key.containsAny("deskclock", "clock", "alarm") ->
            CuratedIconSpec(Icons.Rounded.Schedule, Color(0xFF1E293B), Color(0xFF020617), Color(0xFFFF9F0A))

        key.containsAny("calendar") ->
            CuratedIconSpec(Icons.Rounded.CalendarMonth, Color(0xFFFF5E57), Color(0xFFD92D20))

        key.containsAny("maps", "navigation") ->
            CuratedIconSpec(Icons.Rounded.LocationOn, Color(0xFF34D399), Color(0xFF059669))

        key.containsAny("music", "spotify", "audio") ->
            CuratedIconSpec(Icons.Rounded.MusicNote, Color(0xFFFF4F79), Color(0xFFFF1744))

        key.containsAny("youtube", "video", "vlc", "netflix") ->
            CuratedIconSpec(Icons.Rounded.PlayArrow, Color(0xFFFF453A), Color(0xFFB91C1C))

        key.containsAny("documentsui", "files", "filemanager") ->
            CuratedIconSpec(Icons.Rounded.Folder, Color(0xFF60A5FA), Color(0xFF1D4ED8))

        key.containsAny("calculator") ->
            CuratedIconSpec(Icons.Rounded.Calculate, Color(0xFFFFB340), Color(0xFFFF7A00))

        key.containsAny("gmail", "email", "mail", "outlook") ->
            CuratedIconSpec(Icons.Rounded.Email, Color(0xFF38BDF8), Color(0xFF2563EB))

        key.containsAny("keep", "notes", "note") ->
            CuratedIconSpec(Icons.Rounded.NoteAlt, Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFF1F2937))

        key.containsAny("weather") ->
            CuratedIconSpec(Icons.Rounded.WbSunny, Color(0xFF38BDF8), Color(0xFF0284C7), Color(0xFFFFD60A))

        key.containsAny("vending", "play store", "store") ->
            CuratedIconSpec(Icons.Rounded.ShoppingBag, Color(0xFF22D3EE), Color(0xFF2563EB))

        key.containsAny("contacts") ->
            CuratedIconSpec(Icons.Rounded.Contacts, Color(0xFFA78BFA), Color(0xFF6D28D9))

        key.containsAny("recorder", "soundrecorder", "voice") ->
            CuratedIconSpec(Icons.Rounded.Mic, Color(0xFFFB7185), Color(0xFFE11D48))

        key.containsAny("download") ->
            CuratedIconSpec(Icons.Rounded.Download, Color(0xFF60A5FA), Color(0xFF4F46E5))

        key.containsAny("drive", "cloud") ->
            CuratedIconSpec(Icons.Rounded.Cloud, Color(0xFF34D399), Color(0xFF0EA5E9))

        key.containsAny("meet", "duo", "videocam") ->
            CuratedIconSpec(Icons.Rounded.Videocam, Color(0xFF2DD4BF), Color(0xFF0284C7))

        key.containsAny("gemini", "assistant") ->
            CuratedIconSpec(Icons.Rounded.AutoAwesome, Color(0xFF818CF8), Color(0xFFC084FC))

        else -> null
    }
}

private fun String.containsAny(vararg needles: String): Boolean = needles.any { contains(it) }

@Composable
fun IosAppIcon(
    entry: AppEntry,
    style: IconPackStyle,
    tint: IconTint,
    size: Dp,
    modifier: Modifier = Modifier,
    elevation: Dp = 6.dp,
) {
    val curated = remember(entry.packageName, entry.label) { resolveCuratedSpec(entry) }

    val borderBrush = remember(style, tint) {
        when (style) {
            IconPackStyle.CLASSIC -> Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.08f)),
            )
            IconPackStyle.DARK_GLASS -> Brush.linearGradient(
                listOf(Color.White.copy(alpha = 0.24f), Color.White.copy(alpha = 0.04f)),
            )
            IconPackStyle.TINTED_FROST -> Brush.linearGradient(
                listOf(tint.color.copy(alpha = 0.65f), tint.color.copy(alpha = 0.18f)),
            )
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = elevation,
                shape = IconSquircleShape,
                ambientColor = Color.Black.copy(alpha = 0.42f),
                spotColor = Color.Black.copy(alpha = 0.42f),
            )
            .clip(IconSquircleShape)
            .drawWithContent {
                drawContent()
                // Crisp specular top sheen mimicking glossy mobile OS glass icons
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (style == IconPackStyle.DARK_GLASS) 0.10f else 0.22f),
                            Color.Transparent,
                        ),
                        start = Offset(0f, 0f),
                        end = Offset(0f, this.size.height * 0.52f),
                    ),
                )
            }
            .border(width = 0.75.dp, brush = borderBrush, shape = IconSquircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (curated != null) {
            CuratedIconContent(spec = curated, style = style, tint = tint, size = size)
        } else {
            OriginalAppIconContent(entry = entry, style = style, tint = tint)
        }
    }
}

@Composable
private fun CuratedIconContent(
    spec: CuratedIconSpec,
    style: IconPackStyle,
    tint: IconTint,
    size: Dp,
) {
    val bgBrush = when (style) {
        IconPackStyle.CLASSIC -> Brush.linearGradient(
            colors = listOf(spec.startColor, spec.endColor),
            start = Offset(0f, 0f),
            end = Offset(0f, 180f),
        )
        IconPackStyle.DARK_GLASS -> Brush.linearGradient(
            colors = listOf(Color(0xFF232836), Color(0xFF0E121B)),
            start = Offset(0f, 0f),
            end = Offset(0f, 180f),
        )
        IconPackStyle.TINTED_FROST -> Brush.linearGradient(
            colors = listOf(Color(0xFF1E2430), Color(0xFF111622)),
            start = Offset(0f, 0f),
            end = Offset(0f, 180f),
        )
    }

    val iconColor = when (style) {
        IconPackStyle.CLASSIC -> spec.glyphTint
        IconPackStyle.DARK_GLASS -> if (spec.glyphTint == Color.White) spec.startColor else spec.glyphTint
        IconPackStyle.TINTED_FROST -> tint.color
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgBrush),
        contentAlignment = Alignment.Center,
    ) {
        if (style == IconPackStyle.TINTED_FROST) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(tint.color.copy(alpha = 0.14f)),
            )
        }
        Icon(
            imageVector = spec.vector,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(size * 0.56f),
        )
    }
}

@Composable
private fun OriginalAppIconContent(
    entry: AppEntry,
    style: IconPackStyle,
    tint: IconTint,
) {
    val bitmap = remember(entry.packageName, entry.iconDrawable) {
        entry.iconDrawable?.toSafeBitmap(160)
    }

    val bgColor = when (style) {
        IconPackStyle.CLASSIC -> Color.White
        IconPackStyle.DARK_GLASS -> Color(0xFF151924)
        IconPackStyle.TINTED_FROST -> Color(0xFF161C28)
    }

    val colorFilter = remember(style, tint) {
        when (style) {
            IconPackStyle.CLASSIC -> null
            IconPackStyle.DARK_GLASS -> {
                val matrix = ColorMatrix().apply { setToSaturation(0.92f) }
                ColorFilter.colorMatrix(matrix)
            }
            IconPackStyle.TINTED_FROST -> {
                val r = tint.color.red
                val g = tint.color.green
                val b = tint.color.blue
                val matrix = ColorMatrix(
                    floatArrayOf(
                        r * 0.35f, r * 0.55f, r * 0.15f, 0f, r * 40f,
                        g * 0.35f, g * 0.55f, g * 0.15f, 0f, g * 40f,
                        b * 0.35f, b * 0.55f, b * 0.15f, 0f, b * 40f,
                        0f, 0f, 0f, 1f, 0f,
                    ),
                )
                ColorFilter.colorMatrix(matrix)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor),
        contentAlignment = Alignment.Center,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = colorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (style == IconPackStyle.CLASSIC) 0.dp else 5.dp)
                    .clip(IconSquircleShape),
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = if (style == IconPackStyle.TINTED_FROST) tint.color else Color(0xFF38BDF8),
                modifier = Modifier.fillMaxSize(0.5f),
            )
        }
    }
}

private fun Drawable.toSafeBitmap(targetPx: Int): Bitmap? {
    return runCatching {
        val w = if (intrinsicWidth > 0) intrinsicWidth.coerceAtMost(targetPx) else targetPx
        val h = if (intrinsicHeight > 0) intrinsicHeight.coerceAtMost(targetPx) else targetPx
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        bmp
    }.getOrNull()
}
