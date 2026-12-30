package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PhotoCatLightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = OnTerracottaContainer,
    secondary = WarmCocoa,
    onSecondary = Color.White,
    secondaryContainer = OatSurfaceHigh,
    onSecondaryContainer = EspressoInk,
    tertiary = SageTertiary,
    onTertiary = Color.White,
    tertiaryContainer = SageContainer,
    onTertiaryContainer = OnSageContainer,
    background = CreamBackground,
    onBackground = EspressoInk,
    surface = CreamBackground,
    onSurface = EspressoInk,
    surfaceVariant = OatSurface,
    onSurfaceVariant = WarmCocoa,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8F3EC),
    surfaceContainer = OatSurface,
    surfaceContainerHigh = OatSurfaceHigh,
    surfaceContainerHighest = Color(0xFFE3D8C9),
    outline = SoftHairline,
    outlineVariant = Color(0xFFE6DDD2)
)

private val PhotoCatDarkColorScheme = darkColorScheme(
    primary = ApricotPrimary,
    onPrimary = Color(0xFF3E1504),
    primaryContainer = ApricotContainer,
    onPrimaryContainer = OnApricotContainer,
    secondary = MutedSand,
    onSecondary = Color(0xFF281F18),
    secondaryContainer = NightCocoaHigh,
    onSecondaryContainer = WarmIvory,
    tertiary = EucalyptusTertiary,
    onTertiary = Color(0xFF102A1D),
    tertiaryContainer = EucalyptusContainer,
    onTertiaryContainer = OnEucalyptusContainer,
    background = NightEspresso,
    onBackground = WarmIvory,
    surface = NightEspresso,
    onSurface = WarmIvory,
    surfaceVariant = NightCocoa,
    onSurfaceVariant = MutedSand,
    surfaceContainerLowest = Color(0xFF0E0B09),
    surfaceContainerLow = Color(0xFF191512),
    surfaceContainer = NightCocoa,
    surfaceContainerHigh = NightCocoaHigh,
    surfaceContainerHighest = Color(0xFF352D26),
    outline = NightHairline,
    outlineVariant = Color(0xFF2C241E)
)

val PhotoCatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PhotoCatTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PhotoCatDarkColorScheme else PhotoCatLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PhotoCatTypography,
        shapes = PhotoCatShapes,
        content = content
    )
}
