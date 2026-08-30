package com.woof.weatherfocus.core.settings

import java.util.Locale
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LanguageSettingTest {
    private lateinit var originalDefault: Locale

    @Before
    fun saveLocale() {
        originalDefault = Locale.getDefault()
    }

    @After
    fun restoreLocale() {
        Locale.setDefault(originalDefault)
    }

    @Test
    fun `simplified chinese maps to zh-hans`() {
        assertEquals("zh-hans", LanguageSetting.SimplifiedChinese.qweatherLang())
    }

    @Test
    fun `english maps to en`() {
        assertEquals("en", LanguageSetting.English.qweatherLang())
    }

    @Test
    fun `follow system resolves from current locale`() {
        Locale.setDefault(Locale.SIMPLIFIED_CHINESE)
        assertEquals("zh-hans", LanguageSetting.FollowSystem.qweatherLang())
        Locale.setDefault(Locale.ENGLISH)
        assertEquals("en", LanguageSetting.FollowSystem.qweatherLang())
    }

    @Test
    fun `locale mapping matches setting`() {
        assertEquals(Locale.SIMPLIFIED_CHINESE, LanguageSetting.SimplifiedChinese.locale())
        assertEquals(Locale.ENGLISH, LanguageSetting.English.locale())
        assertEquals(null, LanguageSetting.FollowSystem.locale())
    }
}
