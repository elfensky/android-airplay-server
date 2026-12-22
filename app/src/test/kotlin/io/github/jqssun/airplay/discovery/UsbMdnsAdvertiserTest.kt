package io.github.jqssun.airplay.discovery

import org.junit.Assert.assertEquals
import org.junit.Test

class UsbMdnsAdvertiserTest {
    @Test
    fun `a name is cut to its byte limit at a character boundary`() {
        assertEquals("TV", _clip("TV", 63))
        assertEquals("a".repeat(63), _clip("a".repeat(70), 63))
        assertEquals("é".repeat(31), _clip("é".repeat(32), 63))
        assertEquals("😀".repeat(15), _clip("😀".repeat(16), 63))
    }
}
