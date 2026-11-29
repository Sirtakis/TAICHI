package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = DarkJade,
    onPrimary = OnDarkJade,
    primaryContainer = DarkJadeContainer,
    onPrimaryContainer = OnDarkJadeContainer,
    secondary = DarkSage,
    onSecondary = OnDarkSage,
    secondaryContainer = DarkSageContainer,
    onSecondaryContainer = OnDarkSageContainer,
    tertiary = DarkTerracotta,
    onTertiary = OnDarkTerracotta,
    tertiaryContainer = DarkTerracottaContainer,
    onTertiaryContainer = OnDarkTerracottaContainer,
    background = NightInk,
    onBackground = WarmCreamText,
    surface = NightSurface,
    onSurface = WarmCreamText,
    surfaceVariant = NightCard,
    onSurfaceVariant = MutedSageText,
    surfaceContainerLowest = NightInk,
    surfaceContainerLow = NightSurface,
    surfaceContainer = NightCard,
    surfaceContainerHigh = NightElevated,
    outline = NightOutline,
    outlineVariant = NightOutline.copy(alpha = 0.5f),
)

private val LightColorScheme = lightColorScheme(
    primary = JadeForest,
    onPrimary = OnJadeForest,
    primaryContainer = JadeContainer,
    onPrimaryContainer = OnJadeContainer,
    secondary = BambooSage,
    onSecondary = OnBambooSage,
    secondaryContainer = SageContainer,
    onSecondaryContainer = OnSageContainer,
    tertiary = TerracottaSeal,
    onTertiary = OnTerracottaSeal,
    tertiaryContainer = TerracottaContainer,
    onTertiaryContainer = OnTerracottaContainer,
    background = RicePaper,
    onBackground = CharcoalInk,
    surface = RicePaper,
    onSurface = CharcoalInk,
    surfaceVariant = WarmParchment,
    onSurfaceVariant = StoneSlate,
    surfaceContainerLowest = SurfaceCard,
    surfaceContainerLow = RicePaper,
    surfaceContainer = WarmParchment,
    surfaceContainerHigh = SurfaceMuted,
    outline = HairlineStone,
    outlineVariant = HairlineStone.copy(alpha = 0.6f),
)

private val TaiChiShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun TaiChiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TaiChiTypography,
        shapes = TaiChiShapes,
        content = content,
    )
}
