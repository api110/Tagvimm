package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

enum class AppThemeMode(val titleFa: String) {
    NAVY_GOLD("سرمه‌ای و طلایی (شبانه)"),
    IVORY_GOLD("عاجی و طلایی (روشن)"),
    SYSTEM("هماهنگ با سیستم")
}

@Immutable
data class NavayeExtendedColors(
    val isDark: Boolean,
    val backgroundStart: Color,
    val backgroundEnd: Color,
    val glassSurface: Color,
    val glassSurfaceElevated: Color,
    val glassBorder: Color,
    val goldAccent: Color,
    val goldSoftGlow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val navBarBackground: Color
)

val LocalNavayeColors = staticCompositionLocalOf {
    NavayeExtendedColors(
        isDark = true,
        backgroundStart = MidnightNavy,
        backgroundEnd = RoyalNavy,
        glassSurface = GlassNavy,
        glassSurfaceElevated = GlassNavyLight,
        glassBorder = GoldBorder,
        goldAccent = LuminousGold,
        goldSoftGlow = SoftGoldGlow,
        textPrimary = StarlightWhite,
        textSecondary = SoftSilver,
        navBarBackground = Color(0xE60B1528)
    )
}

private val NavyGoldColorScheme = darkColorScheme(
    primary = PureGold,
    onPrimary = MidnightNavy,
    primaryContainer = ElevatedNavy,
    onPrimaryContainer = LuminousGold,
    secondary = SerenityTeal,
    onSecondary = MidnightNavy,
    secondaryContainer = RoyalNavy,
    onSecondaryContainer = StarlightWhite,
    tertiary = RoseHeart,
    onTertiary = MidnightNavy,
    background = MidnightNavy,
    onBackground = StarlightWhite,
    surface = DeepNavy,
    onSurface = StarlightWhite,
    surfaceVariant = RoyalNavy,
    onSurfaceVariant = SoftSilver,
    outline = GoldBorder,
    outlineVariant = Color(0x33CBD5E1)
)

private val IvoryGoldColorScheme = lightColorScheme(
    primary = LightGoldPrimary,
    onPrimary = Color.White,
    primaryContainer = LightGoldContainer,
    onPrimaryContainer = DeepInkText,
    secondary = RoyalNavy,
    onSecondary = Color.White,
    secondaryContainer = SoftSandCard,
    onSecondaryContainer = DeepInkText,
    tertiary = RoseHeart,
    onTertiary = Color.White,
    background = IvoryBackground,
    onBackground = DeepInkText,
    surface = WarmCreamSurface,
    onSurface = DeepInkText,
    surfaceVariant = SoftSandCard,
    onSurfaceVariant = SlateInkSecondary,
    outline = Color(0x66B7791F),
    outlineVariant = Color(0x33475569)
)

val NavayeShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NavayeArameshTheme(
    themeMode: AppThemeMode = AppThemeMode.NAVY_GOLD,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.NAVY_GOLD -> true
        AppThemeMode.IVORY_GOLD -> false
        AppThemeMode.SYSTEM -> systemDark
    }

    val colorScheme = if (useDark) NavyGoldColorScheme else IvoryGoldColorScheme
    val extendedColors = if (useDark) {
        NavayeExtendedColors(
            isDark = true,
            backgroundStart = MidnightNavy,
            backgroundEnd = RoyalNavy,
            glassSurface = GlassNavy,
            glassSurfaceElevated = GlassNavyLight,
            glassBorder = GoldBorder,
            goldAccent = LuminousGold,
            goldSoftGlow = SoftGoldGlow,
            textPrimary = StarlightWhite,
            textSecondary = SoftSilver,
            navBarBackground = Color(0xEB0A1428)
        )
    } else {
        NavayeExtendedColors(
            isDark = false,
            backgroundStart = IvoryBackground,
            backgroundEnd = Color(0xFFF3E9D7),
            glassSurface = Color(0xE6FFFDF8),
            glassSurfaceElevated = Color(0xF5FFFFFF),
            glassBorder = Color(0x66C9922A),
            goldAccent = LightGoldPrimary,
            goldSoftGlow = Color(0x33D97706),
            textPrimary = DeepInkText,
            textSecondary = SlateInkSecondary,
            navBarBackground = Color(0xF2FFFDF8)
        )
    }

    CompositionLocalProvider(
        LocalNavayeColors provides extendedColors,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = NavayeTypography,
            shapes = NavayeShapes,
            content = content
        )
    }
}
