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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

private val ScholarLightColorScheme = lightColorScheme(
    primary = SapphirePrimary,
    onPrimary = OnSapphirePrimary,
    primaryContainer = SapphireContainer,
    onPrimaryContainer = OnSapphireContainer,
    secondary = TealSecondary,
    onSecondary = OnTealSecondary,
    secondaryContainer = TealContainer,
    onSecondaryContainer = OnTealContainer,
    tertiary = AmberTertiary,
    onTertiary = OnAmberTertiary,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    background = AlabasterBackground,
    onBackground = SlateInkOnBackground,
    surface = WarmSurface,
    onSurface = SlateInkOnBackground,
    surfaceVariant = SurfaceVariantCream,
    onSurfaceVariant = MutedSlateOnSurfaceVariant,
    outline = SubtleOutline,
    error = ErrorRed,
    errorContainer = ErrorContainerLight
)

private val ScholarDarkColorScheme = darkColorScheme(
    primary = SapphirePrimaryDark,
    onPrimary = OnSapphirePrimaryDark,
    primaryContainer = SapphireContainerDark,
    onPrimaryContainer = OnSapphireContainerDark,
    secondary = TealSecondaryDark,
    onSecondary = OnTealSecondaryDark,
    secondaryContainer = TealContainerDark,
    onSecondaryContainer = OnTealContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = OnAmberTertiaryDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    background = MidnightBackground,
    onBackground = CreamInkOnBackgroundDark,
    surface = MidnightSurface,
    onSurface = CreamInkOnBackgroundDark,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = MutedSilverOnSurfaceVariantDark,
    outline = SubtleOutlineDark
)

val ScholarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun ScholarAITheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ScholarDarkColorScheme
        else -> ScholarLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ScholarTypography,
        shapes = ScholarShapes,
        content = content
    )
}
