package io.github.jqssun.airplay.renderer

import androidx.media3.common.PlaybackParameters
import androidx.media3.exoplayer.audio.AudioSink
import org.junit.Assert.assertEquals
import org.junit.Test
import java.lang.reflect.Proxy

class OffsetAudioSinkTest {
    @Test
    fun `the offset moves a known position only`() {
        var position = 500_000L
        var speed = 1f
        val sink = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(AudioSink::class.java)) { _, method, _ ->
            if (method.name == "getPlaybackParameters") PlaybackParameters(speed) else position
        } as AudioSink
        val offset = OffsetAudioSink(sink) { 120_000L }
        assertEquals(380_000L, offset.getCurrentPositionUs(false))
        speed = 2f
        assertEquals(260_000L, offset.getCurrentPositionUs(false))
        position = AudioSink.CURRENT_POSITION_NOT_SET
        assertEquals(AudioSink.CURRENT_POSITION_NOT_SET, offset.getCurrentPositionUs(false))
    }
}
