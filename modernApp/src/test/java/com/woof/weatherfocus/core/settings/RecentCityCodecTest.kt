package com.woof.weatherfocus.core.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentCityCodecTest {
    @Test
    fun `ids containing commas round trip`() {
        val ids = listOf("139.69,35.69", "101020100", "103.82,1.35", "151.21,-33.87")
        assertEquals(ids, RecentCityCodec.decode(RecentCityCodec.encode(ids)))
    }

    @Test
    fun `blank raw decodes to empty list`() {
        assertTrue(RecentCityCodec.decode(null).isEmpty())
        assertTrue(RecentCityCodec.decode("").isEmpty())
        assertTrue(RecentCityCodec.decode("   ").isEmpty())
    }

    @Test
    fun `plain ids round trip`() {
        val ids = listOf("101020100", "101010100", "101280101")
        assertEquals(ids, RecentCityCodec.decode(RecentCityCodec.encode(ids)))
    }
}
