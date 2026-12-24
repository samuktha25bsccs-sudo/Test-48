package com.autiroutine.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private fun buildTypography(scale: Float) = Typography(
    displayLarge = TextStyle(fontSize = (34 * scale).sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif),
    headlineLarge = TextStyle(fontSize = (28 * scale).sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif),
    headlineMedium = TextStyle(fontSize = (23 * scale).sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif),
    titleLarge = TextStyle(fontSize = (20 * scale).sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.SansSerif),
    titleMedium = TextStyle(fontSize = (17 * scale).sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.SansSerif),
    bodyLarge = TextStyle(fontSize = (16 * scale).sp, fontFamily = FontFamily.SansSerif),
    bodyMedium = TextStyle(fontSize = (14 * scale).sp, fontFamily = FontFamily.SansSerif),
    bodySmall = TextStyle(fontSize = (12 * scale).sp, fontFamily = FontFamily.SansSerif),
    labelLarge = TextStyle(fontSize = (15 * scale).sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.SansSerif)
)

val AppTypography = buildTypography(1f)
val AppTypographyLarge = buildTypography(1.18f)
