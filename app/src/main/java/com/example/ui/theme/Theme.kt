package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = SlateNavyPrimary,
    onPrimary = CrispWhite,
    primaryContainer = SlateNavySoft,
    onPrimaryContainer = MidnightNavy,
    secondary = TealAction,
    onSecondary = CrispWhite,
    secondaryContainer = TealActionTint,
    onSecondaryContainer = MidnightNavy,
    tertiary = IndigoAction,
    onTertiary = CrispWhite,
    tertiaryContainer = IndigoActionTint,
    onTertiaryContainer = MidnightNavy,
    background = MistBackground,
    onBackground = NavyInk,
    surface = CrispWhite,
    onSurface = NavyInk,
    surfaceVariant = SoftGrayPill,
    onSurfaceVariant = SlateSecondaryInk,
    outline = InputBorderSlate,
    outlineVariant = ColorTokens.SubtleDivider,
    error = RoseDanger,
    onError = CrispWhite,
    errorContainer = RoseDangerTint,
    onErrorContainer = RoseDanger,
)

private val DarkColorScheme = darkColorScheme(
    primary = SlateNavySoft,
    onPrimary = MidnightNavy,
    primaryContainer = DarkSurfaceElevated,
    onPrimaryContainer = DarkOnSurface,
    secondary = OnlineEmerald,
    onSecondary = MidnightNavy,
    secondaryContainer = DarkSurfaceElevated,
    onSecondaryContainer = DarkOnSurface,
    tertiary = IndigoAction,
    onTertiary = CrispWhite,
    background = DarkCanvas,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkMutedInk,
    outline = DarkBorder,
    error = RoseDanger,
    onError = CrispWhite,
)

private object ColorTokens {
    val SubtleDivider = androidx.compose.ui.graphics.Color(0xFFE9EEF5)
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun MessageStudioTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
