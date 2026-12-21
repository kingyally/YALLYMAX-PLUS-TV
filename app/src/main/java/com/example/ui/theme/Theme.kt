package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val CinemaColorScheme = darkColorScheme(
    primary = CinemaRed,
    onPrimary = Color.White,
    primaryContainer = CinemaRedBright,
    onPrimaryContainer = Color.White,
    secondary = CinemaGold,
    onSecondary = Color.Black,
    secondaryContainer = CinemaCard,
    onSecondaryContainer = CinemaGold,
    tertiary = CinemaCyan,
    onTertiary = Color.Black,
    background = CinemaBlack,
    onBackground = TextPrimary,
    surface = CinemaDark,
    onSurface = TextPrimary,
    surfaceVariant = CinemaCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = CinemaBlack,
    surfaceContainerLow = CinemaDark,
    surfaceContainer = CinemaSurface,
    surfaceContainerHigh = CinemaCard,
    surfaceContainerHighest = Color(0xFF282D40),
    outline = CinemaBorder,
    outlineVariant = CinemaBorder.copy(alpha = 0.55f),
    error = CinemaRedBright,
    onError = Color.White
)

private val CinemaShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun SinemaTheme(
    darkTheme: Boolean = true, // Immersive cinema dark theme
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CinemaColorScheme,
        typography = Typography,
        shapes = CinemaShapes,
        content = content
    )
}
