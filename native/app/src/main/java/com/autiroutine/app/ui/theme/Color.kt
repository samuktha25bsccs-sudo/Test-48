package com.autiroutine.app.ui.theme

import androidx.compose.ui.graphics.Color

data class AppPalette(
    val background: Color,
    val surface: Color,
    val surfaceAlt: Color,
    val primary: Color,
    val primaryDark: Color,
    val lavender: Color,
    val mint: Color,
    val yellow: Color,
    val text: Color,
    val textSoft: Color,
    val border: Color,
    val success: Color,
    val warning: Color,
    val error: Color
)

val PastelLight = AppPalette(
    background = Color(0xFFF7FAFF),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFF1F6FF),
    primary = Color(0xFFDCEEFF),
    primaryDark = Color(0xFF3B7DD8),
    lavender = Color(0xFFE8DEFF),
    mint = Color(0xFFD8F5E8),
    yellow = Color(0xFFFFF3C4),
    text = Color(0xFF1E293B),
    textSoft = Color(0xFF54657C),
    border = Color(0xFFD7E3F4),
    success = Color(0xFF2D9B76),
    warning = Color(0xFFD98A2B),
    error = Color(0xFFD6455B)
)

val CalmDark = AppPalette(
    background = Color(0xFF152033),
    surface = Color(0xFF1F2D44),
    surfaceAlt = Color(0xFF273854),
    primary = Color(0xFF2B4C7E),
    primaryDark = Color(0xFF8FC4FF),
    lavender = Color(0xFF4A3E75),
    mint = Color(0xFF245E4E),
    yellow = Color(0xFF6B5829),
    text = Color(0xFFF1F5FC),
    textSoft = Color(0xFFC2D0E5),
    border = Color(0xFF3A4E6E),
    success = Color(0xFF6EE0B4),
    warning = Color(0xFFFFCE7A),
    error = Color(0xFFFF8E9D)
)

val HighContrast = AppPalette(
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceAlt = Color(0xFFF2F2F2),
    primary = Color(0xFFB9DCFF),
    primaryDark = Color(0xFF004A99),
    lavender = Color(0xFFD9C2FF),
    mint = Color(0xFFB6F0D6),
    yellow = Color(0xFFFFE680),
    text = Color(0xFF000000),
    textSoft = Color(0xFF1A1A1A),
    border = Color(0xFF000000),
    success = Color(0xFF005C3B),
    warning = Color(0xFF8A4B00),
    error = Color(0xFFB00020)
)
