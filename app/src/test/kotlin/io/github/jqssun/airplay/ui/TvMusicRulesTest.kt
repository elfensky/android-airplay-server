package io.github.jqssun.airplay.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import io.github.jqssun.airplay.Prefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TvMusicRulesTest {

    private fun shows(
        tv: Boolean = true, audioOnly: Boolean = true, connected: Boolean = true,
        mirroring: Boolean = false, video: Boolean = false, hasTrack: Boolean = true,
    ) = showsTvMusic(tv, audioOnly, connected, mirroring, video, hasTrack)

    @Test
    fun `only sound with a track on a TV opens the music screen`() {
        assertTrue(shows())
        assertFalse("phone", shows(tv = false))
        assertFalse("mirroring", shows(mirroring = true))
        assertFalse("AirPlay video", shows(video = true))
        assertFalse("no sender", shows(connected = false))
        // the service also reports audio-only when mirroring stops and nothing plays
        assertFalse("no title and no cover", shows(hasTrack = false))
    }

    @Test
    fun `the cover changes side with each track and every ten minutes`() {
        val minute = 60_000L
        assertEquals(
            listOf(false, false, true, false, true, false),
            listOf(
                coverOnRight(Prefs.SWAP, 0, 0), coverOnRight(Prefs.SWAP, 0, 9 * minute), coverOnRight(Prefs.SWAP, 0, 10 * minute),
                coverOnRight(Prefs.SWAP, 0, 20 * minute), coverOnRight(Prefs.SWAP, 1, 0), coverOnRight(Prefs.SWAP, 1, 10 * minute),
            )
        )
    }

    @Test
    fun `white text stays readable on the colour of any cover`() {
        val covers = mapOf(
            "white" to intArrayOf(0xFFFFFFFF.toInt()),
            "yellow" to intArrayOf(0xFFFFEE00.toInt()),
            "black" to intArrayOf(0xFF000000.toInt()),
            "mixed" to IntArray(300) { if (it % 3 == 0) 0xFFE2562F.toInt() else 0xFF9A9A9A.toInt() },
        )
        covers.forEach { (name, pixels) ->
            val contrast = 1.05f / (coverColor(pixels).luminance() + 0.05f)
            assertTrue("$name: $contrast", contrast >= 4.5f)
        }
    }

    @Test
    fun `a strong colour wins over a larger grey area`() {
        val pixels = IntArray(300) { if (it % 3 == 0) Color(0xFFE2562F).toArgb() else Color(0xFF9A9A9A).toArgb() }
        val c = coverColor(pixels)
        assertTrue("$c", c.red > 2 * c.blue)
    }

    @Test
    fun `a Japanese title counts double`() {
        assertEquals(listOf(5, 4, 7), listOf("Hello", "夜に", "Yoru 夜").map(::titleWidth))
    }

    @Test
    fun `a fixed side does not change with the track or the time`() {
        assertEquals(Prefs.LEFT, Prefs.COVER_SIDE.def)
        assertEquals(
            listOf(false, false, true, true),
            listOf(Prefs.LEFT, Prefs.RIGHT).flatMap { listOf(coverOnRight(it, 0, 0), coverOnRight(it, 1, 10 * 60_000L)) }
        )
    }
}
