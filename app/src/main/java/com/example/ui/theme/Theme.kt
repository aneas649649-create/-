package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val CinemaDarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = ObsidianNight,
    primaryContainer = SoftGoldContainer,
    onPrimaryContainer = ChampagneGold,
    secondary = AnimeCrimson,
    onSecondary = TextPrimary,
    secondaryContainer = AnimeCrimsonContainer,
    onSecondaryContainer = AnimeCrimson,
    tertiary = TealAura,
    onTertiary = ObsidianNight,
    tertiaryContainer = TealAuraContainer,
    onTertiaryContainer = TealAura,
    background = ObsidianNight,
    onBackground = TextPrimary,
    surface = MidnightSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianNight,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = ElevatedSurface,
    surfaceContainerHigh = CardSurface,
    outline = GlassBorder,
    outlineVariant = GlassBorder.copy(alpha = 0.5f),
    error = ErrorCoral,
    onError = ObsidianNight,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorCoral
)

val CinemaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CinemaPlusTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = CinemaDarkColorScheme,
            typography = CinemaTypography,
            shapes = CinemaShapes,
            content = content
        )
    }
}
