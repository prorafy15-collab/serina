package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SerinaDarkColorScheme = darkColorScheme(
    primary = RoyalYellow,
    onPrimary = ObsidianBlack,
    primaryContainer = GoldContainer,
    onPrimaryContainer = BrightGold,
    secondary = BrightGold,
    onSecondary = ObsidianBlack,
    secondaryContainer = ElevatedGraphite,
    onSecondaryContainer = SoftWhite,
    tertiary = MutedGold,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = IvoryWhite,
    surface = RichCharcoal,
    onSurface = IvoryWhite,
    surfaceVariant = RoyalSurface,
    onSurfaceVariant = WarmGray,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = RichCharcoal,
    surfaceContainer = RoyalSurface,
    surfaceContainerHigh = ElevatedGraphite,
    surfaceContainerHighest = SurfaceHighest,
    outline = GoldBorder,
    outlineVariant = SubtleBorder,
    error = StatusRed,
    onError = IvoryWhite,
    errorContainer = StatusRedBg,
    onErrorContainer = StatusRed
)

val SerinaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SerinaRestaurantTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SerinaDarkColorScheme,
        typography = SerinaTypography,
        shapes = SerinaShapes,
        content = content
    )
}
