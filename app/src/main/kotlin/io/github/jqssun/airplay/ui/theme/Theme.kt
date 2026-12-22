package io.github.jqssun.airplay.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.toColorInt
import io.github.jqssun.airplay.Prefs

/**
 * Shades of one colour. A tone is a lightness from 0 (black) to 100 (white): two tones that are 50 apart
 * always have enough contrast for text (WCAG 4.5:1), whatever the colour is.
 */
private class Shades(accent: String) {
    private val hct = FloatArray(3).also { ColorUtils.colorToM3HCT(accent.toColorInt(), it) }
    val tone get() = hct[2]
    fun accent(tone: Float) = Color(ColorUtils.M3HCTToColor(hct[0], hct[1], tone))
    /** Grey with a trace of the accent. */
    fun grey(tone: Float) = Color(ColorUtils.M3HCTToColor(hct[0], minOf(hct[1], 4f), tone))
}

internal fun appColors(dark: Boolean, black: Boolean, accent: String): ColorScheme = with(Shades(accent)) {
    if (dark) {
        // the accent keeps its own tone, unless it is too dark to read
        val main = accent(tone.coerceAtLeast(65f))
        val onMain = accent(10f)
        // black: these pixels are off on an OLED screen
        val field = if (black) Color.Black else grey(10f)
        val raised = grey(if (black) 12f else 17f)
        darkColorScheme(
            primary = main, onPrimary = onMain,
            primaryContainer = accent(30f), onPrimaryContainer = accent(90f),
            secondary = main, onSecondary = onMain,
            secondaryContainer = accent(30f), onSecondaryContainer = accent(90f),
            tertiary = main, onTertiary = onMain,
            background = field, onBackground = Color.White,
            surface = field, onSurface = Color.White,
            surfaceVariant = raised, onSurfaceVariant = grey(80f),
            surfaceContainerLowest = if (black) Color.Black else grey(6f), surfaceContainerLow = raised,
            surfaceContainer = raised, surfaceContainerHigh = raised, surfaceContainerHighest = grey(24f),
            outline = grey(60f), outlineVariant = grey(30f),
        )
    } else {
        val main = accent(tone.coerceAtMost(45f))
        val raised = grey(94f)
        lightColorScheme(
            primary = main, onPrimary = Color.White,
            primaryContainer = accent(88f), onPrimaryContainer = accent(10f),
            secondary = main, onSecondary = Color.White,
            secondaryContainer = accent(88f), onSecondaryContainer = accent(10f),
            tertiary = main, onTertiary = Color.White,
            background = Color.White, onBackground = grey(10f),
            surface = Color.White, onSurface = grey(10f),
            surfaceVariant = raised, onSurfaceVariant = grey(35f),
            surfaceContainerLowest = grey(96f), surfaceContainerLow = raised,
            surfaceContainer = raised, surfaceContainerHigh = raised, surfaceContainerHighest = grey(90f),
            outline = grey(50f), outlineVariant = grey(80f),
        )
    }
}

/** The accent, dark enough to fill a music screen behind white text. */
internal fun accentField(accent: String): Color = Shades(accent).accent(27f)

@Composable
fun AirPlayTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    black: Boolean = false,
    accent: String = Prefs.ACCENT.def,
    content: @Composable () -> Unit
) = MaterialTheme(colorScheme = remember(darkTheme, black, accent) { appColors(darkTheme, black, accent) }, content = content)

/** For controls on a video or a cover: white, or black on a light cover, because the accent can vanish on a picture. */
@Composable
internal fun PictureTheme(dark: Boolean = true, content: @Composable () -> Unit) =
    AirPlayTheme(darkTheme = dark, accent = if (dark) "#FFFFFF" else "#000000", content = content)
