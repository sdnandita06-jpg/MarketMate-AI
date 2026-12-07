package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhite,
    primaryContainer = MintAccent,
    onPrimaryContainer = NavySecondary,
    secondary = NavySecondary,
    onSecondary = PureWhite,
    secondaryContainer = NavyContainer,
    onSecondaryContainer = NavySecondary,
    tertiary = EmeraldLight,
    onTertiary = PureWhite,
    tertiaryContainer = MintSurface,
    onTertiaryContainer = EmeraldDark,
    background = SoftOffWhite,
    onBackground = TextPrimary,
    surface = PureWhite,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFF1F5F4),
    onSurfaceVariant = TextSecondary,
    outline = SlateBorder,
    outlineVariant = Color(0xFFEDF2F0),
    error = ErrorRed,
    onError = PureWhite,
    errorContainer = ErrorContainer,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldLight,
    onPrimary = NavySecondary,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = MintAccent,
    secondary = Color(0xFF93C5FD),
    onSecondary = NavySecondary,
    secondaryContainer = NavyLight,
    onSecondaryContainer = PureWhite,
    background = Color(0xFF0B161E),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF13222D),
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = Color(0xFF1C303E),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF2B4253),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A)
)

val MarketMateShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MarketMateTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = MarketMateShapes,
        content = content
    )
}
