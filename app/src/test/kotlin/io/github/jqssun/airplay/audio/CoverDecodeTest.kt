package io.github.jqssun.airplay.audio

import android.graphics.Bitmap
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = android.app.Application::class)
class CoverDecodeTest {

    private fun jpeg(w: Int, h: Int) = ByteArrayOutputStream()
        .also { Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565).compress(Bitmap.CompressFormat.JPEG, 50, it) }.toByteArray()

    @Test
    fun `a cover that Android cannot draw gets smaller, a normal one stays, and no image is no cover`() {
        val sizes = listOf(600 to 600, 6000 to 6000, 200 to 9000)
            .map { (w, h) -> TrackInfo.decodeCover(jpeg(w, h))!!.let { it.width to it.height } }
        assertEquals(listOf(600 to 600, 1500 to 1500, 25 to 1125), sizes)
        assertNull(TrackInfo.decodeCover(ByteArray(100)))
    }
}
