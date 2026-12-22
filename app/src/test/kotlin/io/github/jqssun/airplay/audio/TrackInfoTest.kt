package io.github.jqssun.airplay.audio

import org.junit.Assert.assertEquals
import org.junit.Test

class TrackInfoTest {

    @Test
    fun `a cover belongs to the album, and to the title when there is no album`() {
        val a = TrackInfo(title = "One", album = "First")
        assertEquals(
            listOf(true, false, true, false),
            listOf(
                a.sharesCoverWith(TrackInfo(title = "Two", album = "First")),
                a.sharesCoverWith(TrackInfo(title = "One", album = "Second")),
                TrackInfo(title = "One").sharesCoverWith(TrackInfo(title = "One")),
                TrackInfo(title = "One").sharesCoverWith(TrackInfo(title = "Two")),
            )
        )
    }

    @Test
    fun `an album that arrives after the cover does not make a new track`() {
        val early = TrackInfo(title = "Two")
        assertEquals(
            listOf(true, false),
            listOf(
                early.sharesCoverWith(TrackInfo(title = "Two", album = "Second")),
                TrackInfo(title = "One", album = "First").sharesCoverWith(early),
            )
        )
    }
}
