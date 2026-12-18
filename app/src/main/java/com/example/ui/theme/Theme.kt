package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MayaDarkColorScheme = darkColorScheme(
    primary = MayaCyan,
    onPrimary = MayaBgVoid,
    primaryContainer = MayaSurfaceElevated,
    onPrimaryContainer = MayaCyan,
    secondary = MayaPink,
    onSecondary = MayaBgVoid,
    secondaryContainer = MayaSurfaceGlass,
    onSecondaryContainer = MayaPink,
    tertiary = MayaNeonGreen,
    onTertiary = MayaBgVoid,
    background = MayaBgVoid,
    onBackground = MayaTextPrimary,
    surface = MayaBgDeep,
    onSurface = MayaTextPrimary,
    surfaceVariant = MayaSurfaceGlass,
    onSurfaceVariant = MayaTextSecondary,
    outline = MayaOutline,
    error = MayaRed,
    onError = MayaTextPrimary
)

private val MayaShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun MayaAiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MayaDarkColorScheme,
        typography = MayaTypography,
        shapes = MayaShapes,
        content = content
    )
}
