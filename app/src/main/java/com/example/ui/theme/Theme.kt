package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RzDarkColorScheme = darkColorScheme(
    primary = CryoCyan,
    onPrimary = OnCryoCyan,
    primaryContainer = CryoCyanContainer,
    onPrimaryContainer = OnCryoCyanContainer,
    secondary = BrushedSilver,
    onSecondary = OnSilver,
    secondaryContainer = SilverContainer,
    onSecondaryContainer = TextPrimary,
    tertiary = SafeMint,
    onTertiary = ObsidianVoid,
    tertiaryContainer = SafeMintContainer,
    onTertiaryContainer = SafeMint,
    background = ObsidianCanvas,
    onBackground = TextPrimary,
    surface = SteelSurface,
    onSurface = TextPrimary,
    surfaceVariant = SteelSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = SteelSurfaceLow,
    surfaceContainer = SteelSurface,
    surfaceContainerHigh = SteelSurfaceHigh,
    surfaceContainerHighest = SteelSurfaceElevated,
    outline = ChromeBorder,
    outlineVariant = ChromeBorderSubtle,
    error = AlertCrimson,
    onError = ObsidianVoid,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = AlertCrimson,
)

private val RzShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RzSensiTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = RzDarkColorScheme,
        typography = RzTypography,
        shapes = RzShapes,
        content = content,
    )
}
