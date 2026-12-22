package io.github.jqssun.airplay.ui.theme

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class ThemeTest {

    private fun contrast(a: Color, b: Color): Float {
        val (low, high) = listOf(a.luminance(), b.luminance()).sorted()
        return (high + 0.05f) / (low + 0.05f)
    }

    @Test
    fun `every accent is readable in every theme`() {
        val steps = listOf("00", "55", "AA", "FF")
        val accents = steps.flatMap { r -> steps.flatMap { g -> steps.map { b -> "#$r$g$b" } } }
        val themes = mapOf("white" to (false to false), "night" to (true to false), "black" to (true to true))
        for ((theme, flags) in themes) for (accent in accents) with(appColors(flags.first, flags.second, accent)) {
            mapOf(
                "accent on background" to contrast(primary, background),
                "label on accent" to contrast(onPrimary, primary),
                "text" to contrast(onSurface, surface),
                "description" to contrast(onSurfaceVariant, surface),
                "text on the open group" to contrast(onSurface, secondaryContainer),
                "text on a raised surface" to contrast(onSurfaceVariant, surfaceContainerHigh),
            ).forEach { (pair, c) -> assertTrue("$theme $accent $pair: $c", c >= 4.5f) }
            assertTrue("$theme $accent switch: ${contrast(primary, surfaceContainerHighest)}", contrast(primary, surfaceContainerHighest) >= 3f)
        }
        for (accent in accents) assertTrue("$accent music", contrast(Color.White, accentField(accent)) >= 4.5f)
    }

    @Test
    fun `white is white and black is off`() {
        assertEquals(Color.White, appColors(dark = false, black = false, accent = "#E53935").background)
        assertEquals(Color.Black, appColors(dark = true, black = true, accent = "#E53935").background)
    }
}
