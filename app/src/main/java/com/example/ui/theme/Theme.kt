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
import androidx.compose.ui.unit.dp

@Immutable
data class NutritionColorTokens(
    val protein: Color,
    val proteinContainer: Color,
    val carbs: Color,
    val carbsContainer: Color,
    val fat: Color,
    val fatContainer: Color,
    val water: Color,
    val waterContainer: Color
)

private val LightNutritionColors = NutritionColorTokens(
    protein = ProteinLight,
    proteinContainer = ProteinContainerLight,
    carbs = CarbsLight,
    carbsContainer = CarbsContainerLight,
    fat = FatLight,
    fatContainer = FatContainerLight,
    water = WaterLight,
    waterContainer = WaterContainerLight
)

private val DarkNutritionColors = NutritionColorTokens(
    protein = ProteinDark,
    proteinContainer = ProteinContainerDark,
    carbs = CarbsDark,
    carbsContainer = CarbsContainerDark,
    fat = FatDark,
    fatContainer = FatContainerDark,
    water = WaterDark,
    waterContainer = WaterContainerDark
)

val LocalNutritionColors = staticCompositionLocalOf { LightNutritionColors }

private val LightColorScheme = lightColorScheme(
    primary = BotanicalSage,
    onPrimary = OnBotanicalSage,
    primaryContainer = SoftSageContainer,
    onPrimaryContainer = OnSoftSageContainer,
    secondary = TerracottaClay,
    onSecondary = OnTerracottaClay,
    secondaryContainer = ApricotTint,
    onSecondaryContainer = OnApricotTint,
    tertiary = HarvestGold,
    onTertiary = OnHarvestGold,
    tertiaryContainer = WarmHoneyTint,
    onTertiaryContainer = OnWarmHoneyTint,
    background = AlabasterCanvas,
    onBackground = EspressoInk,
    surface = PureSunlitCard,
    onSurface = EspressoInk,
    surfaceVariant = SoftLinenSurface,
    onSurfaceVariant = OliveSlateText,
    surfaceContainerLowest = PureSunlitCard,
    surfaceContainerLow = AlabasterCanvas,
    surfaceContainer = SoftLinenSurface,
    surfaceContainerHigh = WarmOatContainer,
    outline = StoneDivider,
    outlineVariant = WarmOatContainer,
    error = ErrorCrimson,
    onError = OnErrorCrimson,
    errorContainer = ErrorBlush,
    onErrorContainer = OnErrorBlush
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = OnDarkSagePrimary,
    primaryContainer = DarkSageContainer,
    onPrimaryContainer = OnDarkSageContainer,
    secondary = DarkTerracotta,
    onSecondary = OnDarkTerracotta,
    secondaryContainer = DarkTerracottaContainer,
    onSecondaryContainer = OnDarkTerracottaContainer,
    tertiary = DarkHoney,
    onTertiary = OnDarkHoney,
    tertiaryContainer = DarkHoneyContainer,
    onTertiaryContainer = OnDarkHoneyContainer,
    background = DarkCanvas,
    onBackground = DarkCreamInk,
    surface = DarkSurfaceCard,
    onSurface = DarkCreamInk,
    surfaceVariant = DarkElevatedSurface,
    onSurfaceVariant = DarkMutedSageText,
    surfaceContainerLowest = DarkCanvas,
    surfaceContainerLow = DarkSurfaceCard,
    surfaceContainer = DarkElevatedSurface,
    surfaceContainerHigh = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkElevatedSurface,
    error = Color(0xFFF28B82),
    onError = Color(0xFF5A0E0A),
    errorContainer = Color(0xFF6B1E1A),
    onErrorContainer = Color(0xFFFFDAD6)
)

val DailyPlateShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun DailyPlateTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val nutritionColors = if (darkTheme) DarkNutritionColors else LightNutritionColors

    CompositionLocalProvider(LocalNutritionColors provides nutritionColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = DailyPlateTypography,
            shapes = DailyPlateShapes,
            content = content
        )
    }
}
