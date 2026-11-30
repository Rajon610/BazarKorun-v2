package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemePreset
import com.example.data.model.StoreSettings

private val LightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = MintContainer,
    onPrimaryContainer = OnMintContainer,
    secondary = MangoAccent,
    onSecondary = PureWhite,
    secondaryContainer = MangoContainer,
    onSecondaryContainer = OnMangoContainer,
    background = PremiumPageBackground,
    onBackground = SlateInk,
    surface = PureWhite,
    onSurface = SlateInk,
    surfaceVariant = Color(0xFFF1F5F2),
    onSurfaceVariant = SlateMuted,
    outline = PremiumCardBorder,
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
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

fun parseHexColorOrNull(raw: String): Color? {
    val clean = raw.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return null
    val parsed = clean.toLongOrNull(16) ?: return null
    val argb = if (clean.length == 6) (0xFF000000L or parsed) else parsed
    return Color(argb.toInt())
}

@Composable
fun BazarKorunTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    storeSettings: StoreSettings? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = if (storeSettings == null) {
        if (darkTheme) DarkColors else LightColors
    } else {
        val preset = AppThemePreset.fromKey(storeSettings.themePreset)
        val useDark = when (storeSettings.darkThemeMode.lowercase()) {
            "dark" -> true
            "light" -> false
            else -> darkTheme
        }
        val primary = parseHexColorOrNull(storeSettings.primaryColorHex)
            ?: parseHexColorOrNull(preset.primaryHex)
            ?: if (useDark) DarkMintPrimary else EmeraldPrimary
        val secondary = parseHexColorOrNull(storeSettings.secondaryColorHex)
            ?: parseHexColorOrNull(preset.secondaryHex)
            ?: if (useDark) Color(0xFFFB923C) else MangoAccent

        val defaultLightBg = parseHexColorOrNull(preset.backgroundLightHex) ?: MintSurface
        val defaultLightSurface = parseHexColorOrNull(preset.surfaceLightHex) ?: PureWhite
        val customBg = parseHexColorOrNull(storeSettings.backgroundColorHex)
        val customSurface = parseHexColorOrNull(storeSettings.surfaceColorHex)

        val resolvedBg = when {
            useDark && customBg != null && customBg.luminance() < 0.35f -> customBg
            useDark -> if (preset == AppThemePreset.MIDNIGHT_GOLD) BinanceObsidian else DarkSurface
            customBg != null && customBg.luminance() >= 0.35f -> customBg
            else -> defaultLightBg
        }
        val resolvedSurface = when {
            useDark && customSurface != null && customSurface.luminance() < 0.35f -> customSurface
            useDark -> if (preset == AppThemePreset.MIDNIGHT_GOLD) BinanceCharcoal else DarkSurfaceElevated
            customSurface != null && customSurface.luminance() >= 0.35f -> customSurface
            else -> defaultLightSurface
        }

        val onPrimary = if (primary.luminance() > 0.5f) Color(0xFF0B0E11) else PureWhite
        val onSecondary = if (secondary.luminance() > 0.5f) Color(0xFF0B0E11) else PureWhite
        val onBg = if (resolvedBg.luminance() > 0.45f) SlateInk else BinanceTextPrimary
        val onSurface = if (resolvedSurface.luminance() > 0.45f) SlateInk else BinanceTextPrimary

        if (useDark) {
            darkColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = lerp(resolvedSurface, primary, 0.28f),
                onPrimaryContainer = BinanceTextPrimary,
                secondary = secondary,
                onSecondary = onSecondary,
                secondaryContainer = lerp(resolvedSurface, secondary, 0.28f),
                onSecondaryContainer = BinanceTextPrimary,
                background = resolvedBg,
                onBackground = onBg,
                surface = resolvedSurface,
                onSurface = onSurface,
                surfaceVariant = lerp(resolvedSurface, primary, 0.14f),
                onSurfaceVariant = BinanceTextMuted,
                outline = lerp(resolvedSurface, Color.White, 0.18f),
                error = Color(0xFFF87171),
                errorContainer = Color(0xFF7F1D1D),
                onErrorContainer = Color(0xFFFEE2E2)
            )
        } else {
            lightColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = lerp(PureWhite, primary, 0.16f),
                onPrimaryContainer = lerp(SlateInk, primary, 0.45f),
                secondary = secondary,
                onSecondary = onSecondary,
                secondaryContainer = lerp(PureWhite, secondary, 0.16f),
                onSecondaryContainer = lerp(SlateInk, secondary, 0.45f),
                background = resolvedBg,
                onBackground = onBg,
                surface = resolvedSurface,
                onSurface = onSurface,
                surfaceVariant = lerp(resolvedBg, primary, 0.08f),
                onSurfaceVariant = SlateMuted,
                outline = lerp(resolvedBg, SlateInk, 0.15f),
                error = ErrorCrimson,
                errorContainer = ErrorSoft,
                onErrorContainer = ErrorCrimson
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = BazarTypography,
        shapes = BazarShapes,
        content = content
    )
}

data class ProfilePalette(
    val isDark: Boolean,
    val pageBg: Color,
    val cardBg: Color,
    val cardAltBg: Color,
    val headerGradientStart: Color,
    val headerGradientEnd: Color,
    val accent: Color,
    val secondaryAccent: Color,
    val textPrimary: Color,
    val textMuted: Color,
    val divider: Color,
    val buttonContentOnAccent: Color
)

@Composable
fun resolveProfilePalette(storeSettings: StoreSettings): ProfilePalette {
    val mode = storeSettings.profileThemeMode.trim().lowercase()
    val scheme = MaterialTheme.colorScheme
    val appIsDark = scheme.background.luminance() < 0.35f

    if (mode == "custom") {
        val bg = parseHexColorOrNull(storeSettings.profileBgColorHex) ?: scheme.background
        val card = parseHexColorOrNull(storeSettings.profileCardColorHex) ?: scheme.surface
        val isDark = card.luminance() < 0.35f
        val accent = parseHexColorOrNull(storeSettings.profileAccentColorHex)
            ?: if (isDark) BinanceGold else scheme.primary
        val cardAlt = if (isDark) lerp(card, Color.White, 0.06f) else lerp(card, accent, 0.07f)
        val textPrimary = if (card.luminance() > 0.45f) SlateInk else BinanceTextPrimary
        val textMuted = if (card.luminance() > 0.45f) SlateMuted else BinanceTextMuted
        val divider = if (isDark) lerp(card, Color.White, 0.16f) else lerp(card, SlateInk, 0.16f)
        val secondary = if (isDark) BinanceEmerald else scheme.secondary
        val onAccent = if (accent.luminance() > 0.5f) Color(0xFF0B0E11) else PureWhite
        return ProfilePalette(
            isDark = isDark,
            pageBg = bg,
            cardBg = card,
            cardAltBg = cardAlt,
            headerGradientStart = bg,
            headerGradientEnd = cardAlt,
            accent = accent,
            secondaryAccent = secondary,
            textPrimary = textPrimary,
            textMuted = textMuted,
            divider = divider,
            buttonContentOnAccent = onAccent
        )
    }

    val useDark = when (mode) {
        "dark" -> true
        "light" -> false
        else -> appIsDark
    }

    return if (useDark) {
        ProfilePalette(
            isDark = true,
            pageBg = BinanceObsidian,
            cardBg = BinanceCharcoal,
            cardAltBg = BinanceCardAlt,
            headerGradientStart = BinanceObsidian,
            headerGradientEnd = BinanceCardAlt,
            accent = BinanceGold,
            secondaryAccent = BinanceEmerald,
            textPrimary = BinanceTextPrimary,
            textMuted = BinanceTextMuted,
            divider = BinanceDivider,
            buttonContentOnAccent = BinanceObsidian
        )
    } else {
        ProfilePalette(
            isDark = false,
            pageBg = scheme.background,
            cardBg = scheme.surface,
            cardAltBg = lerp(scheme.surface, scheme.primary, 0.06f),
            headerGradientStart = scheme.surface,
            headerGradientEnd = lerp(scheme.surface, scheme.primary, 0.09f),
            accent = scheme.primary,
            secondaryAccent = scheme.secondary,
            textPrimary = scheme.onSurface,
            textMuted = scheme.onSurfaceVariant,
            divider = scheme.outline.copy(alpha = 0.25f),
            buttonContentOnAccent = scheme.onPrimary
        )
    }
}

