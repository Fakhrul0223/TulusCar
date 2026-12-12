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

private val TulusLightColorScheme = lightColorScheme(
    primary = DeepNavy,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE6F5),
    onPrimaryContainer = DeepNavyDark,
    secondary = VerifiedTeal,
    onSecondary = Color.White,
    secondaryContainer = VerifiedTealLight,
    onSecondaryContainer = VerifiedTealDark,
    tertiary = WarmAmber,
    onTertiary = Color.White,
    tertiaryContainer = WarmAmberBg,
    onTertiaryContainer = WarmAmberDark,
    error = AlertRed,
    onError = Color.White,
    errorContainer = AlertRedBg,
    onErrorContainer = AlertRedDark,
    background = CrispBackground,
    onBackground = SlateText,
    surface = CardWhite,
    onSurface = SlateText,
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = SlateMuted,
    outline = SlateBorder
)

private val TulusDarkColorScheme = darkColorScheme(
    primary = Color(0xFF93C5FD),
    onPrimary = DeepNavyDark,
    primaryContainer = DeepNavy,
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF042F2E),
    secondaryContainer = VerifiedTealDark,
    onSecondaryContainer = Color(0xFFCCFBF1),
    tertiary = WarmAmber,
    onTertiary = Color(0xFF451A03),
    error = AlertRed,
    onError = Color.White,
    background = DarkSurface,
    onBackground = Color(0xFFF8FAFC),
    surface = DarkCard,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF334155),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = DarkBorder
)

val TulusShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun TulusCarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Use intentional TulusCar brand palette (Deep Navy + Verified Emerald Teal)
    val colorScheme = if (darkTheme) TulusDarkColorScheme else TulusLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = TulusTypography,
        shapes = TulusShapes,
        content = content
    )
}
