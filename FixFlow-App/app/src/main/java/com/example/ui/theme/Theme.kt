package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FixFlowLightColorScheme = lightColorScheme(
    primary = FixFlowPrimary,
    onPrimary = FixFlowOnPrimary,
    primaryContainer = FixFlowPrimaryContainer,
    onPrimaryContainer = FixFlowOnPrimaryContainer,
    secondary = FixFlowSecondary,
    onSecondary = FixFlowOnSecondary,
    secondaryContainer = FixFlowSecondaryContainer,
    onSecondaryContainer = FixFlowOnSecondaryContainer,
    background = FixFlowBackground,
    onBackground = FixFlowOnBackground,
    surface = FixFlowSurface,
    onSurface = FixFlowOnSurface,
    surfaceVariant = FixFlowSurfaceContainerLow,
    onSurfaceVariant = FixFlowOnSurfaceVariant,
    surfaceContainerLowest = FixFlowSurfaceContainerLowest,
    surfaceContainerLow = FixFlowSurfaceContainerLow,
    surfaceContainer = FixFlowSurfaceContainer,
    surfaceContainerHigh = FixFlowSurfaceContainerHigh,
    outline = FixFlowOutline,
    outlineVariant = FixFlowOutlineVariant,
    error = FixFlowError,
    onError = FixFlowOnError,
    errorContainer = FixFlowErrorContainer,
    onErrorContainer = FixFlowOnErrorContainer,
)

val FixFlowShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun FixFlowTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = FixFlowLightColorScheme,
        typography = FixFlowTypography,
        shapes = FixFlowShapes,
        content = content,
    )
}
