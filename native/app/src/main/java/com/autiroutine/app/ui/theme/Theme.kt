package com.autiroutine.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalAppPalette = staticCompositionLocalOf { PastelLight }

object AppTheme {
    val colors: AppPalette
        @Composable get() = LocalAppPalette.current
}

@Composable
fun AutiroutineTheme(
    themeName: String = "light",
    highContrast: Boolean = false,
    largeText: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = when {
        highContrast || themeName == "high_contrast" -> HighContrast
        themeName == "dark" || themeName == "calm_dark" -> CalmDark
        themeName == "lavender" -> SoftLavender
        themeName == "mint" -> MintBreeze
        themeName == "pink" -> SoftPink
        themeName == "yellow" -> SunnyYellow
        else -> PastelLight
    }
    val scheme = if (palette == CalmDark) {
        darkColorScheme(
            primary = palette.primaryDark,
            secondary = palette.mint,
            tertiary = palette.lavender,
            background = palette.background,
            surface = palette.surface,
            onPrimary = Color.White,
            onBackground = palette.text,
            onSurface = palette.text,
            error = palette.error
        )
    } else {
        lightColorScheme(
            primary = palette.primaryDark,
            secondary = palette.mint,
            tertiary = palette.lavender,
            background = palette.background,
            surface = palette.surface,
            onPrimary = Color.White,
            onBackground = palette.text,
            onSurface = palette.text,
            error = palette.error
        )
    }
    val typography = if (largeText) AppTypographyLarge else AppTypography
    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(colorScheme = scheme, typography = typography, content = content)
    }
}
