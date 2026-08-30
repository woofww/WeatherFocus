package com.woof.weatherfocus.data.weather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CitySearchRepositoryTest {
    @Test
    fun `valid raw maps to result with subtitle`() {
        val raw = CitySearchRaw(
            id = "101020100",
            name = "上海",
            lat = "31.2304",
            lon = "121.4737",
            admin2 = "上海市",
            admin1 = "上海市",
            country = "中国",
        )
        val result = raw.toCitySearchResultOrNull()
        assertEquals("101020100", result?.id)
        assertEquals(31.2304, result?.latitude)
        assertEquals(121.4737, result?.longitude)
        assertEquals("上海市 · 中国", result?.subtitle())
    }

    @Test
    fun `missing id or coordinates yields null`() {
        assertNull(CitySearchRaw("", "上海", "31.23", "121.47", null, null, "中国").toCitySearchResultOrNull())
        assertNull(CitySearchRaw("101020100", "", "31.23", "121.47", null, null, "中国").toCitySearchResultOrNull())
        assertNull(CitySearchRaw("101020100", "上海", "not-a-number", "121.47", null, null, "中国").toCitySearchResultOrNull())
        assertNull(CitySearchRaw("101020100", "上海", "31.23", null, null, null, "中国").toCitySearchResultOrNull())
    }

    @Test
    fun `partial administrative fields are tolerated`() {
        val result = CitySearchRaw("101010100", "Beijing", "39.9042", "116.4074", null, "北京市", "China")
            .toCitySearchResultOrNull()
        assertEquals("Beijing", result?.name)
        assertEquals("北京市 · China", result?.subtitle())
    }

    @Test
    fun `query shorter than two characters is rejected`() {
        assertTrue(!isValidCityQuery(""))
        assertTrue(!isValidCityQuery("a"))
        assertTrue(isValidCityQuery("ab"))
        assertTrue(isValidCityQuery("  北京  "))
    }
}
