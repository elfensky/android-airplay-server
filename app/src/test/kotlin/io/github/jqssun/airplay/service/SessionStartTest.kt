package io.github.jqssun.airplay.service

import android.app.Application
import android.media.AudioManager
import android.opengl.EGL14
import android.opengl.EGLSurface
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import org.robolectric.util.ReflectionHelpers
import org.robolectric.util.ReflectionHelpers.ClassParameter

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class SessionStartTest {

    private val service by lazy {
        // Robolectric has no EGL, and the renderer reads this constant
        EGL14.EGL_NO_SURFACE = ReflectionHelpers.callConstructor(EGLSurface::class.java, ClassParameter.from(Long::class.java, 0L))
        Robolectric.buildService(AirPlayService::class.java).create().get()
    }

    private fun opened() = shadowOf(service).run { ShadowLooper.idleMainLooper(); nextStartedActivity }

    private fun focus() = shadowOf(service.getSystemService(AudioManager::class.java)).lastAudioFocusRequest

    @Test
    fun `a bare connection does not open the app and is not a session that ends`() {
        service.onConnectionInit()
        assertNull(opened())
        assertNull(focus())
        service.onConnectionDestroy()
        assertNull(opened())
        assertEquals(0L, service.endedSession.value)
    }

    @Test
    fun `each start signal opens the app once for each session`() {
        val signals = listOf<() -> Unit>(
            { service.onAudioFormat(2, 352, false) }, { service.onMirrorRunning(true) },
            { service.onVideoSessionPoll() }, { service.onVideoPlay("http://10.0.0.2/a.m3u8", 0f) }, { service.onDisplayPin("1234") }
        )
        signals.forEachIndexed { i, signal ->
            service.onConnectionInit()
            signal()
            val session = i + 1L
            assertEquals(session, opened()!!.getLongExtra(AirPlayService.EXTRA_LAUNCHED_FOR_SESSION, 0L))
            assertNotNull(focus())
            signal(); service.onConnectionInit()
            assertNull(opened())
            service.onConnectionDestroy()
            assertEquals(session - 1, service.endedSession.value)
            service.onConnectionDestroy()
            assertEquals(session, service.endedSession.value)
        }
    }

    @Test
    fun `a signal that comes after the last connection closed opens nothing`() {
        service.onVideoSessionPoll()
        assertNull(opened())
    }
}
