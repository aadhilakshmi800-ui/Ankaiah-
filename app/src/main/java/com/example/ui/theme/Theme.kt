package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val NextGenDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = DeepObsidian,
    primaryContainer = DeepBlueContainer,
    onPrimaryContainer = CrispWhite,
    secondary = NeonPurple,
    onSecondary = CrispWhite,
    secondaryContainer = DeepPurpleContainer,
    onSecondaryContainer = VividViolet,
    tertiary = CyberEmerald,
    onTertiary = DeepObsidian,
    background = DeepObsidian,
    onBackground = CrispWhite,
    surface = MidnightNavy,
    onSurface = CrispWhite,
    surfaceVariant = ElevatedNavy,
    onSurfaceVariant = CoolSlate,
    surfaceContainerLow = MidnightNavy,
    surfaceContainer = ElevatedNavy,
    surfaceContainerHigh = GlassNavySurface,
    outline = BorderGlow,
    outlineVariant = MutedSlate,
    error = CrimsonAlert,
    onError = CrispWhite
)

val NextGenShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun NextGenAITheme(
    content: @Composable () -> Unit
) {
    // NextGen AI is purposefully designed as a dark futuristic hub (deep black & midnight navy with neon blue/purple gradients).
    MaterialTheme(
        colorScheme = NextGenDarkColorScheme,
        typography = NextGenTypography,
        shapes = NextGenShapes,
        content = content
    )
}
