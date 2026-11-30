package com.covildev.splitup.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
data class SplitUpExtendedColors(
    val isDark: Boolean,
    val surfaceCard: Color,
    val surfaceCardBorder: Color,
    val surfaceCardElevated: Color,
    val surfaceSelfCard: Color,
    val drawerSurface: Color,
    val floatingNavSurface: Color,
    val floatingNavBorder: Color,
    val bottomScrim: Color,
    val primaryTextOnSurface: Color,
    val groupTagBackground: Color,
    val groupTagText: Color
)

private val DarkExtendedColors = SplitUpExtendedColors(
    isDark = true,
    surfaceCard = DarkSurfaceCard,
    surfaceCardBorder = DarkOutline,
    surfaceCardElevated = DarkSurfaceCardElevated,
    surfaceSelfCard = DarkSurfaceSelfCard,
    drawerSurface = DarkDrawerSurface,
    floatingNavSurface = DarkFloatingNavSurface,
    floatingNavBorder = DarkFloatingNavBorder,
    bottomScrim = DarkBottomScrim,
    primaryTextOnSurface = DarkPrimaryTextOnSurface,
    groupTagBackground = DarkFloatingNavSurface,
    groupTagText = DarkPrimaryTextOnSurface
)

private val LightExtendedColors = SplitUpExtendedColors(
    isDark = false,
    surfaceCard = LightSurfaceCard,
    surfaceCardBorder = LightCardBorder,
    surfaceCardElevated = LightSurfaceCardElevated,
    surfaceSelfCard = LightSurfaceSelfCard,
    drawerSurface = LightDrawerSurface,
    floatingNavSurface = LightFloatingNavSurface,
    floatingNavBorder = LightFloatingNavBorder,
    bottomScrim = LightBottomScrim,
    primaryTextOnSurface = LightPrimaryTextOnSurface,
    groupTagBackground = LightSurfaceSelfCard,
    groupTagText = LightPrimaryTextOnSurface
)

val LocalSplitUpColors = staticCompositionLocalOf { DarkExtendedColors }

object SplitUpThemeDefaults {
    val colors: SplitUpExtendedColors
        @Composable
        get() = LocalSplitUpColors.current
}

private val DarkColorScheme = darkColorScheme(
    primary = PurpleAction,
    onPrimary = DarkOnSurface,
    primaryContainer = Color(0xFF4A3FB3),
    onPrimaryContainer = DarkOnSurface,

    secondary = DarkPrimaryTextOnSurface,
    onSecondary = DarkBackground,
    secondaryContainer = DarkFloatingNavSurface,
    onSecondaryContainer = DarkOnSurface,

    tertiary = DarkPrimaryTextOnSurface,
    onTertiary = DarkBackground,
    tertiaryContainer = DarkSurfaceSelfCard,
    onTertiaryContainer = DarkOnSurface,

    background = DarkBackground,
    onBackground = DarkOnSurface,

    surface = DarkSurfaceCard,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceCardElevated,
    onSurfaceVariant = DarkOnSurfaceVariant,

    outline = DarkOutline,
    outlineVariant = DarkOutline.copy(alpha = 0.7f),

    error = DarkError,
    onError = Color(0xFF2B0A10),
    errorContainer = Color(0xFF4B1F2A),
    onErrorContainer = DarkOnSurface,

    surfaceTint = Color.Transparent,

    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkDrawerSurface,
    surfaceContainer = DarkSurfaceCard,
    surfaceContainerHigh = DarkSurfaceCardElevated,
    surfaceContainerHighest = DarkFloatingNavSurface,
    surfaceDim = DarkBackground,
    surfaceBright = DarkFloatingNavSurface
)

private val LightColorScheme = lightColorScheme(
    primary = PurpleAction,
    onPrimary = Color(0xFFFCFEFF),
    primaryContainer = LightSurfaceSelfCard,
    onPrimaryContainer = LightPrimaryTextOnSurface,

    secondary = LightPrimaryTextOnSurface,
    onSecondary = Color(0xFFFCFEFF),
    secondaryContainer = LightSurfaceCardElevated,
    onSecondaryContainer = LightOnSurface,

    tertiary = LightPrimaryTextOnSurface,
    onTertiary = Color(0xFFFCFEFF),
    tertiaryContainer = LightSurfaceSelfCard,
    onTertiaryContainer = LightOnSurface,

    background = LightBackground,
    onBackground = LightOnSurface,

    surface = LightSurfaceCard,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceCardElevated,
    onSurfaceVariant = LightOnSurfaceVariant,

    outline = LightOutline,
    outlineVariant = LightCardBorder,

    error = LightError,
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE5E9),
    onErrorContainer = Color(0xFF6B0F20),

    surfaceTint = Color.Transparent,

    surfaceContainerLowest = LightSurfaceCard,
    surfaceContainerLow = LightBackground,
    surfaceContainer = LightSurfaceCard,
    surfaceContainerHigh = LightSurfaceCardElevated,
    surfaceContainerHighest = LightSurfaceCardElevated,
    surfaceDim = LightBackground,
    surfaceBright = LightSurfaceCard
)

@Composable
fun SplitUpTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            // Status bar sits on #5B4CCE TopAppBar -> always light icons
            insetsController.isAppearanceLightStatusBars = false
            // Navigation bar sits on bottom scrim -> dark icons in light theme, light icons in dark theme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalSplitUpColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
