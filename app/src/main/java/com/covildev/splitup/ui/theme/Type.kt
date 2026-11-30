package com.covildev.splitup.ui.theme

import androidx.compose.material3.Typography as MaterialTypography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val SplitUpFontFamily = FontFamily.SansSerif

private fun TextStyle.withSplitUpFont() = copy(fontFamily = SplitUpFontFamily)

private val BaseTypography = MaterialTypography()

val Typography = MaterialTypography(
    displayLarge = BaseTypography.displayLarge.withSplitUpFont(),
    displayMedium = BaseTypography.displayMedium.withSplitUpFont(),
    displaySmall = BaseTypography.displaySmall.withSplitUpFont(),
    headlineLarge = BaseTypography.headlineLarge.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold
    ),
    headlineMedium = BaseTypography.headlineMedium.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold
    ),
    headlineSmall = BaseTypography.headlineSmall.withSplitUpFont(),
    titleLarge = BaseTypography.titleLarge.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleMedium = BaseTypography.titleMedium.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmall = BaseTypography.titleSmall.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyLarge = BaseTypography.bodyLarge.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal
    ),
    bodyMedium = BaseTypography.bodyMedium.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal
    ),
    bodySmall = BaseTypography.bodySmall.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal
    ),
    labelLarge = BaseTypography.labelLarge.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium
    ),
    labelMedium = BaseTypography.labelMedium.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = BaseTypography.labelSmall.copy(
        fontFamily = SplitUpFontFamily,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
)

fun TextStyle.tabular(): TextStyle = copy(fontFeatureSettings = "tnum")
