package io.github.jqssun.airplay.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** One colour to the edges, as on the music screen. */
internal val FIELD = Color(0xFF1F4746)
private val FIELD_DEEP = Color(0xFF183837)
private val FIELD_RAISED = Color(0xFF2C5453)
private val PAPER = Color(0xFFE3EEEB)
private val INK = Color(0xFF12302F)

private val Dark = darkColorScheme(
    primary = Color.White, onPrimary = FIELD,
    primaryContainer = Color(0xFF3D6665), onPrimaryContainer = Color.White,
    secondary = Color.White, onSecondary = FIELD,
    secondaryContainer = Color(0xFF3D6665), onSecondaryContainer = Color.White,
    tertiary = Color.White, onTertiary = FIELD,
    background = FIELD, onBackground = Color.White,
    surface = FIELD, onSurface = Color.White,
    surfaceVariant = FIELD_RAISED, onSurfaceVariant = Color(0xFFCAD6D5),
    surfaceContainerLowest = FIELD_DEEP, surfaceContainerLow = FIELD_DEEP,
    surfaceContainer = FIELD_RAISED, surfaceContainerHigh = FIELD_RAISED, surfaceContainerHighest = Color(0xFF3D6665),
    outline = Color(0xFF8FB0AE), outlineVariant = Color(0xFF3D6665),
)

private val Light = lightColorScheme(
    primary = FIELD, onPrimary = Color.White,
    primaryContainer = Color(0xFFB9D1CC), onPrimaryContainer = INK,
    secondary = FIELD, onSecondary = Color.White,
    secondaryContainer = Color(0xFFB9D1CC), onSecondaryContainer = INK,
    tertiary = FIELD, onTertiary = Color.White,
    background = PAPER, onBackground = INK,
    surface = PAPER, onSurface = INK,
    surfaceVariant = Color(0xFFD2E1DD), onSurfaceVariant = Color(0xFF3B5654),
    surfaceContainerLowest = Color(0xFFD2E1DD), surfaceContainerLow = Color(0xFFD2E1DD),
    surfaceContainer = Color(0xFFD2E1DD), surfaceContainerHigh = Color(0xFFD2E1DD), surfaceContainerHighest = Color(0xFFB9D1CC),
    outline = Color(0xFF55716E), outlineVariant = Color(0xFFB9D1CC),
)

@Composable
fun AirPlayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) = MaterialTheme(colorScheme = if (darkTheme) Dark else Light, content = content)
