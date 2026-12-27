package com.aistudio.chartmaster.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

private val BeyondDarkColorScheme = darkColorScheme(
    primary = BullishEmerald,
    onPrimary = VoidCanvas,
    primaryContainer = BullishContainer,
    onPrimaryContainer = BullishEmeraldLight,
    secondary = SmartMoneyCyanLight,
    onSecondary = VoidCanvas,
    secondaryContainer = SmartMoneyContainer,
    onSecondaryContainer = SmartMoneyCyanLight,
    tertiary = StructureAmber,
    onTertiary = VoidCanvas,
    tertiaryContainer = StructureContainer,
    onTertiaryContainer = StructureAmberLight,
    error = BearishCoral,
    onError = VoidCanvas,
    errorContainer = BearishContainer,
    onErrorContainer = BearishCoralLight,
    background = VoidCanvas,
    onBackground = TextPrimary,
    surface = SurfaceElevated,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = VoidCanvas,
    surfaceContainerLow = VoidCanvas,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceHigh,
    surfaceContainerHighest = SurfaceHighest,
    outline = HairlineStrong,
    outlineVariant = HairlineBorder
)

private val BeyondLightColorScheme = lightColorScheme(
    primary = BullishEmeraldDark,
    onPrimary = LightSurface,
    primaryContainer = BullishContainerLight,
    onPrimaryContainer = BullishEmeraldDark,
    secondary = SmartMoneyCyan,
    onSecondary = LightSurface,
    secondaryContainer = SmartMoneyContainerLight,
    onSecondaryContainer = SmartMoneyCyan,
    tertiary = StructureAmberDark,
    onTertiary = LightSurface,
    tertiaryContainer = StructureContainerLight,
    onTertiaryContainer = StructureAmberDark,
    error = BearishCoralDark,
    onError = LightSurface,
    errorContainer = BearishContainerLight,
    onErrorContainer = BearishCoralDark,
    background = LightCanvas,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceHigh,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightCanvas,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceHigh,
    surfaceContainerHighest = LightSurfaceHighest,
    outline = LightHairlineStrong,
    outlineVariant = LightHairline
)

val BeyondShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(22.dp)
)

@Composable
fun BeyondTheCandlesTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (useDark) BeyondDarkColorScheme else BeyondLightColorScheme,
        typography = ChartMasterTypography,
        shapes = BeyondShapes,
        content = content
    )
}
