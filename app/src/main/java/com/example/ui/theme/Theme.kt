package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LumaDarkColorScheme = darkColorScheme(
    primary = LumaBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1A2B4C),
    onPrimaryContainer = LumaSky,
    secondary = LumaIndigo,
    onSecondary = Color.White,
    tertiary = LumaMint,
    background = DeepNightBg,
    onBackground = TextOnDarkPrimary,
    surface = SheetDarkSurface,
    onSurface = TextOnDarkPrimary,
    surfaceVariant = SheetDarkCard,
    onSurfaceVariant = TextOnDarkSecondary,
    outline = DarkGlassBorder,
)

private val LumaLightColorScheme = lightColorScheme(
    primary = LumaBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCEBFF),
    onPrimaryContainer = Color(0xFF0A3970),
    secondary = LumaIndigo,
    onSecondary = Color.White,
    tertiary = LumaMint,
    background = SheetLightSurface,
    onBackground = TextOnLightPrimary,
    surface = SheetLightSurface,
    onSurface = TextOnLightPrimary,
    surfaceVariant = SheetLightCard,
    onSurfaceVariant = TextOnLightSecondary,
    outline = Color(0x220F172A),
)

@Composable
fun LumaHomeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) LumaDarkColorScheme else LumaLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
