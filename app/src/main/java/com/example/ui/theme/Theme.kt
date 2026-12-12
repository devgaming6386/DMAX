package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

enum class AppThemeMode {
    DARK,
    AMOLED,
    LIGHT,
    SYSTEM
}

private val ObsidianDarkScheme = darkColorScheme(
    primary = AmberGold,
    onPrimary = Color(0xFF281800),
    primaryContainer = AmberContainerDark,
    onPrimaryContainer = Color(0xFFFFDDA0),
    secondary = ElectricCyan,
    onSecondary = Color(0xFF002A33),
    secondaryContainer = CyanContainerDark,
    onSecondaryContainer = Color(0xFFA6F4FF),
    tertiary = CoralRose,
    onTertiary = Color.White,
    tertiaryContainer = CoralContainerDark,
    onTertiaryContainer = Color(0xFFFFD9DF),
    background = ObsidianBg,
    onBackground = DarkOnSurface,
    surface = ObsidianSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = Color(0xFF0F1320),
    surfaceContainer = ObsidianSurface,
    surfaceContainerHigh = ObsidianSurfaceVariant,
    surfaceContainerHighest = Color(0xFF272F4B),
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF232A42)
)

private val AmoledDarkScheme = ObsidianDarkScheme.copy(
    background = AmoledBg,
    surface = AmoledSurface,
    surfaceVariant = AmoledSurfaceVariant,
    surfaceContainerLow = AmoledBg,
    surfaceContainer = AmoledSurface,
    surfaceContainerHigh = AmoledSurfaceVariant,
    surfaceContainerHighest = Color(0xFF1D2233)
)

private val CinemaLightScheme = lightColorScheme(
    primary = AmberGoldDeep,
    onPrimary = Color.White,
    primaryContainer = AmberContainerLight,
    onPrimaryContainer = Color(0xFF3E2200),
    secondary = CyanDeep,
    onSecondary = Color.White,
    secondaryContainer = CyanContainerLight,
    onSecondaryContainer = Color(0xFF00323D),
    tertiary = CoralRose,
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = Color(0xFFF0F4FA),
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = Color(0xFFDCE4F2),
    outline = LightOutline,
    outlineVariant = Color(0xFFE0E6F2)
)

val DevaMaxShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DevaMaxTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = when (themeMode) {
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (useDark) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        themeMode == AppThemeMode.AMOLED -> AmoledDarkScheme
        useDark -> ObsidianDarkScheme
        else -> CinemaLightScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DevaMaxTypography,
        shapes = DevaMaxShapes,
        content = content
    )
}
