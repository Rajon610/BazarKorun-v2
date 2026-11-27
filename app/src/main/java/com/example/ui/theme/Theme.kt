package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = MintContainer,
    onPrimaryContainer = OnMintContainer,
    secondary = MangoAccent,
    onSecondary = PureWhite,
    secondaryContainer = MangoContainer,
    onSecondaryContainer = OnMangoContainer,
    background = MintSurface,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = Color(0xFFECF5EE),
    onSurfaceVariant = SlateMuted,
    outline = SoftBorder,
    error = ErrorCrimson,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorCrimson
)

private val DarkColors = darkColorScheme(
    primary = DarkMintPrimary,
    onPrimary = Color(0xFF052E16),
    primaryContainer = DarkMintContainer,
    onPrimaryContainer = DarkOnSurface,
    secondary = Color(0xFFFB923C),
    onSecondary = Color(0xFF431407),
    secondaryContainer = Color(0xFF7C2D12),
    onSecondaryContainer = Color(0xFFFFEDD5),
    background = DarkSurface,
    onBackground = DarkOnSurface,
    surface = DarkSurfaceElevated,
    onSurface = DarkOnSurface,
    surfaceVariant = Color(0xFF1B3022),
    onSurfaceVariant = Color(0xFFA7F3D0),
    outline = Color(0xFF284532),
    error = Color(0xFFF87171),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val BazarShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BazarKorunTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = BazarTypography,
        shapes = BazarShapes,
        content = content
    )
}
