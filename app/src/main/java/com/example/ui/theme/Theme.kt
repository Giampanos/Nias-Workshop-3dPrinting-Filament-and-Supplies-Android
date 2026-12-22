package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NiasDarkColorScheme = darkColorScheme(
    primary = MintPrimary,
    onPrimary = MintOnPrimary,
    primaryContainer = MintContainer,
    onPrimaryContainer = MintPrimary,
    secondary = CyanLogo,
    onSecondary = ObsidianVoid,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = CyanLogo,
    tertiary = AmberWarning,
    onTertiary = ObsidianVoid,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberWarning,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianRaised,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianSidebar,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianInput,
    surfaceContainerHighest = ObsidianRaised,
    outline = ObsidianBorderStrong,
    outlineVariant = ObsidianBorder,
    error = CoralDanger,
    onError = ObsidianVoid,
    errorContainer = CoralContainer,
    onErrorContainer = CoralDanger,
)

// Crisp industrial/workshop corners matching the sharp Windows desktop aesthetic
val NiasShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(3.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp),
    extraLarge = RoundedCornerShape(8.dp),
)

@Composable
fun NiasWorkshopTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = NiasDarkColorScheme,
        typography = Typography,
        shapes = NiasShapes,
        content = content,
    )
}
