package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ChiBiLightColorScheme = lightColorScheme(
    primary = StrawberryCoral,
    onPrimary = Color.White,
    primaryContainer = PastelRoseSurface,
    onPrimaryContainer = CocoaInk,
    secondary = MintMeadow,
    onSecondary = Color.White,
    secondaryContainer = PastelMintSurface,
    onSecondaryContainer = CocoaInk,
    tertiary = SkyElephantBlue,
    onTertiary = Color.White,
    tertiaryContainer = SkyElephantSoft,
    onTertiaryContainer = CocoaInk,
    background = CreamSkyBg,
    onBackground = CocoaInk,
    surface = WarmWhiteCard,
    onSurface = CocoaInk,
    surfaceVariant = SoftPeachSurface,
    onSurfaceVariant = CocoaMuted,
    outline = SoftGridBorder,
    error = GentleErrorBorder,
    onError = Color.White,
    errorContainer = GentleErrorBg,
    onErrorContainer = CocoaInk
)

val ChiBiShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun ChiBiSudokuTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ChiBiLightColorScheme,
        typography = ChiBiTypography,
        shapes = ChiBiShapes,
        content = content
    )
}
